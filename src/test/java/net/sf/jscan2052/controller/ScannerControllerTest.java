package net.sf.jscan2052.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.Executor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.sf.jscan2052.controller.ScannerController.SearchDirection;
import net.sf.jscan2052.model.ActivityLog;
import net.sf.jscan2052.model.AppSettings;
import net.sf.jscan2052.model.MonitorMode;
import net.sf.jscan2052.model.ScannerState;
import net.sf.jscan2052.model.scan2052.Bank;
import net.sf.jscan2052.model.scan2052.FakeScannerLink;
import net.sf.jscan2052.model.scan2052.Key;

class ScannerControllerTest {

    /** Runs tasks inline: the test thread plays both the I/O and the UI thread. */
    private static final Executor DIRECT = Runnable::run;

    private final FakeScannerLink link = new FakeScannerLink();
    private final ScannerState state = new ScannerState();
    private final ActivityLog log = new ActivityLog(Clock.fixed(Instant.parse("2026-12-15T20:00:00Z"), ZoneOffset.UTC));
    private final List<String> sounds = new ArrayList<>();
    private ScannerController controller;

    @BeforeEach
    void connect() {
        controller = new ScannerController(state, log, DIRECT, DIRECT, settings -> link,
                Duration.ofMillis(100), Duration.ZERO, sounds::add);
        controller.connect(new AppSettings("/dev/cu.fake", 19200, "beep.aiff"));
        link.clearSent();
    }

    @Test
    void connectPutsTheScannerInAKnownState() {
        FakeScannerLink fresh = new FakeScannerLink();
        ScannerState s = new ScannerState();
        new ScannerController(s, log, DIRECT, DIRECT, settings -> fresh, Duration.ofMillis(100), Duration.ZERO, sounds::add)
                .connect(new AppSettings("/dev/cu.fake", 19200, "beep.aiff"));
        assertEquals(List.of("KEY00", "SB ABCDEFGHIJKLMNOPQRST", "QUF"), fresh.sent());
        assertTrue(s.isConnected());
        assertTrue(s.isScanning());
        assertEquals(EnumSet.allOf(Bank.class), s.getActiveBanks());
        assertEquals(List.of("beep.aiff", "beep.aiff"), sounds);
    }

    @Test
    void failedConnectReportsAndStaysDisconnected() {
        ScannerState s = new ScannerState();
        new ScannerController(s, log, DIRECT, DIRECT, settings -> new FakeScannerLink().silent(),
                Duration.ofMillis(50), Duration.ZERO, sounds::add)
                .connect(new AppSettings("/dev/cu.fake", 19200, ""));
        assertFalse(s.isConnected());
        assertTrue(s.getStatus().startsWith("Not connected: No response"), s.getStatus());
    }

    @Test
    void digitsToggleBanksWhileScanningAndShiftSelectsElevenToTwenty() {
        controller.pressDigit(3);
        assertEquals("SB ABDEFGHIJKLMNOPQRST", link.sent().getLast());
        assertFalse(state.getActiveBanks().contains(Bank.C));

        controller.pressKey(Key.SHIFT);
        assertTrue(state.isShifted());
        controller.pressDigit(3);
        assertEquals("SB ABDEFGHIJKLNOPQRST", link.sent().getLast());

        controller.pressDigit(3);
        assertEquals("SB ABDEFGHIJKLMNOPQRST", link.sent().getLast());
        assertEquals(3, link.sent().size(), "Shift in scan mode must not reach the scanner");
    }

    @Test
    void theLastBankCannotBeDeselected() {
        for (int digit = 0; digit <= 9; digit++) {
            controller.pressDigit(digit);
        }
        controller.pressKey(Key.SHIFT);
        for (int digit = 0; digit <= 9; digit++) {
            controller.pressDigit(digit);
        }
        // Shifted presses run 0 (T), then 1..9 (K..S): S is the last one standing.
        assertEquals(EnumSet.of(Bank.S), state.getActiveBanks());
        assertTrue(log.entries().getLast().contains("at least one must stay on"));
    }

    @Test
    void outsideScanModeDigitsAndShiftAreSentAsKeys() {
        controller.pressKey(Key.MANUAL);
        assertFalse(state.isScanning());
        controller.pressDigit(5);
        controller.pressKey(Key.SHIFT);
        assertEquals(List.of("KEY01", "KEY02 5", "KEY14"), link.sent());
    }

    @Test
    void leavingScanModeClearsShift() {
        controller.pressKey(Key.SHIFT);
        controller.pressKey(Key.SEARCH);
        assertFalse(state.isShifted());
        assertFalse(state.isScanning());
    }

    @Test
    void searchSetsLimitsAndCapturesEachHitThroughTheScratchChannel() {
        link.respond("MA999", "C999 F04512500");
        controller.startSearch(SearchDirection.UP, 430, 470);
        assertEquals(List.of("QUF", "MA999", "LL04300000", "LU04700000", "KEY09", "KEY07", "KEY09", "QUN"),
                link.sent());
        assertEquals(MonitorMode.SEARCH, state.getMonitorMode());

        link.clearSent();
        link.emit("+");
        assertTrue(state.isTraffic());
        assertEquals(List.of("KEY04", "MA999", "PM999 00000000", "KEY09"), link.sent());
        assertTrue(log.entries().getLast().endsWith("Found active frequency: 451.2500 MHz"), log.entries().getLast());

        link.emit("-");
        assertFalse(state.isTraffic());
    }

    @Test
    void searchDownUsesTheLimitKeyAsTheDownArrow() {
        controller.startSearch(SearchDirection.DOWN, 430, 470);
        assertEquals("KEY08", link.sent().get(5));
    }

    @Test
    void rejectedLimitAbortsTheSearch() {
        link.respond("LL00290000", "ERR");
        controller.startSearch(SearchDirection.UP, 29, 30);
        assertFalse(link.sent().contains("KEY09"));
        assertEquals(MonitorMode.OFF, state.getMonitorMode());
        assertTrue(log.entries().getLast().contains("cannot receive at that limit"), log.entries().getLast());
    }

    @Test
    void invertedLimitsSendNothing() {
        controller.startSearch(SearchDirection.UP, 470, 430);
        assertTrue(link.sent().isEmpty());
    }

    @Test
    void anyKeyDuringSearchStopsSearchLoggingFirst() {
        controller.startSearch(SearchDirection.UP, 430, 470);
        link.clearSent();
        controller.pressKey(Key.HOLD);
        assertEquals(List.of("QUF", "KEY07"), link.sent());
        assertEquals(MonitorMode.OFF, state.getMonitorMode());
    }

    @Test
    void monitorLogsTheChannelThatOpenedAndSurvivesKeyPresses() {
        link.respond("MA", "C010 F01550000");
        controller.startMonitor();
        controller.pressKey(Key.HOLD);
        assertEquals(MonitorMode.MONITOR, state.getMonitorMode());
        link.clearSent();
        link.emit("+");
        assertEquals(List.of("MA"), link.sent());
        assertTrue(log.entries().getLast().endsWith("Channel 010, Frequency 155.0000 MHz"));
    }

    @Test
    void lostConnectionIsReflectedInState() {
        controller.startMonitor();
        link.fail(new IOException("unplugged"));
        assertFalse(state.isConnected());
        assertEquals(MonitorMode.OFF, state.getMonitorMode());
        controller.pressKey(Key.SCAN);
        assertTrue(log.entries().getLast().contains("unplugged"), log.entries().getLast());
    }

    @Test
    void commandsWithoutAConnectionAreReportedNotSent() {
        controller.disconnect();
        assertTrue(link.isClosed());
        controller.pressKey(Key.SCAN);
        assertTrue(log.entries().getLast().contains("not connected"));
    }
}
