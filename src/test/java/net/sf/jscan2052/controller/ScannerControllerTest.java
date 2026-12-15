package net.sf.jscan2052.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.Executor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import net.sf.jscan2052.controller.ScannerController.SearchDirection;
import net.sf.jscan2052.model.ActivityLog;
import net.sf.jscan2052.model.AppSettings;
import net.sf.jscan2052.model.MonitorMode;
import net.sf.jscan2052.model.ScannerState;
import net.sf.jscan2052.model.scan2052.BackupService;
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
        assertTrue(log.entries().stream().anyMatch(e -> e.contains("Connection lost: unplugged")));
        controller.pressKey(Key.SCAN);
        assertTrue(log.entries().getLast().contains("not connected"), log.entries().getLast());
    }

    @Test
    void aFailedCaptureStillClearsTheScratchChannelAndResumesTheSearch() {
        link.respond("KEY04", "NG");
        controller.startSearch(SearchDirection.UP, 430, 470);
        link.clearSent();
        link.emit("+");
        assertEquals(List.of("KEY04", "PM999 00000000", "KEY09"), link.sent());
        assertEquals(MonitorMode.SEARCH, state.getMonitorMode());
    }

    @Test
    void aFailedResumeEndsSearchModeAndSaysSo() {
        link.respond("MA999", "C999 F04512500");
        controller.startSearch(SearchDirection.UP, 430, 470);
        link.respond("PM999 00000000", "ERR");
        link.emit("+");
        assertEquals(MonitorMode.OFF, state.getMonitorMode());
        assertTrue(log.entries().stream().anyMatch(e -> e.contains("Search stopped")), log.entries().toString());
    }

    @Test
    void shiftIsSeenByADigitQueuedRightBehindIt() {
        QueuedExecutor io = new QueuedExecutor();
        FakeScannerLink fresh = new FakeScannerLink();
        ScannerController c = new ScannerController(new ScannerState(), log, io, DIRECT, settings -> fresh,
                Duration.ofMillis(100), Duration.ZERO, sounds::add);
        c.connect(new AppSettings("/dev/cu.fake", 19200, ""));
        io.runAll();
        c.pressKey(Key.SHIFT);
        c.pressDigit(3);
        io.runAll();
        assertEquals("SB ABCDEFGHIJKLNOPQRST", fresh.sent().getLast());
    }

    @Test
    void aLostLinkIsClosed() {
        link.fail(new IOException("unplugged"));
        assertTrue(link.isClosed());
    }

    @Test
    void aHitQueuedAfterCloseIsDropped() {
        QueuedExecutor io = new QueuedExecutor();
        FakeScannerLink fresh = new FakeScannerLink();
        ScannerController c = new ScannerController(new ScannerState(), log, io, DIRECT, settings -> fresh,
                Duration.ofMillis(100), Duration.ZERO, sounds::add);
        c.connect(new AppSettings("/dev/cu.fake", 19200, ""));
        c.startMonitor();
        io.runAll();
        fresh.clearSent();
        c.close();
        fresh.emit("+");
        io.runAll();
        assertTrue(fresh.sent().isEmpty(), fresh.sent().toString());
    }

    @Test
    void anAbortedBackupLeavesThePreviousFileIntact(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("backup.txt");
        Files.writeString(file, "C001 F04625000\n");
        link.respond("PM005", null).fallback(command -> command.startsWith("PM")
                ? "C" + command.substring(2) + " F00000000" : "OK");
        controller.backup(file, NO_PROGRESS);
        assertEquals("C001 F04625000\n", Files.readString(file));
        assertTrue(log.entries().getLast().contains("Backup failed"), log.entries().getLast());
        try (var leftovers = Files.list(dir)) {
            assertEquals(1, leftovers.count(), "partial file must be removed");
        }
    }

    @Test
    void aCompletedBackupReplacesTheFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("backup.txt");
        Files.writeString(file, "old\n");
        link.fallback(command -> {
            if (command.startsWith("PM")) {
                return command.equals("PM001") ? "C001 F04625000" : "C" + command.substring(2) + " F00000000";
            }
            if (command.startsWith("PC ")) {
                return "PC " + command.charAt(3) + "000";
            }
            return "OK";
        });
        controller.backup(file, NO_PROGRESS);
        assertTrue(Files.readString(file).startsWith("C001 F04625000"), Files.readString(file));
    }

    private static final BackupService.Listener NO_PROGRESS = new BackupService.Listener() {
        @Override
        public void progress(int done, int total) {
        }

        @Override
        public void message(String text) {
        }
    };

    /** Holds tasks until the test runs them, to model a busy I/O thread. */
    private static final class QueuedExecutor implements Executor {
        private final Deque<Runnable> tasks = new ArrayDeque<>();

        @Override
        public void execute(Runnable task) {
            tasks.add(task);
        }

        void runAll() {
            while (!tasks.isEmpty()) {
                tasks.poll().run();
            }
        }
    }

    @Test
    void commandsWithoutAConnectionAreReportedNotSent() {
        controller.disconnect();
        assertTrue(link.isClosed());
        controller.pressKey(Key.SCAN);
        assertTrue(log.entries().getLast().contains("not connected"));
    }
}
