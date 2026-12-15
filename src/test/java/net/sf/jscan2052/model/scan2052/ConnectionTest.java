package net.sf.jscan2052.model.scan2052;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConnectionTest {

    private final List<String> events = new ArrayList<>();
    private FakeScannerLink link;
    private ScannerConnection connection;
    private Device2052 device;

    @BeforeEach
    void setUp() throws IOException {
        link = new FakeScannerLink();
        connection = new ScannerConnection(link, Duration.ofMillis(100), new ScannerEventListener() {
            @Override
            public void squelchOpened() {
                events.add("open");
            }

            @Override
            public void squelchClosed() {
                events.add("close");
            }

            @Override
            public void unsolicitedLine(String line) {
                events.add("unsolicited:" + line);
            }

            @Override
            public void connectionLost(IOException cause) {
                events.add("lost");
            }
        });
        connection.open();
        device = new Device2052(connection);
    }

    @Test
    void lineAssemblerSplitsOnCrLfAndCrlfAndKeepsPartialLines() {
        LineAssembler a = new LineAssembler();
        byte[] first = "OK\rC001 F04".getBytes(StandardCharsets.US_ASCII);
        assertEquals(List.of("OK"), a.feed(first, first.length));
        byte[] second = "625000\r\n+\n".getBytes(StandardCharsets.US_ASCII);
        assertEquals(List.of("C001 F04625000", "+"), a.feed(second, second.length));
    }

    @Test
    void requestReturnsTheResponseLine() throws IOException {
        link.respond("MA", "C010 F01550000");
        assertEquals("C010 F01550000", connection.request("MA"));
    }

    @Test
    void squelchLinesNeverAnswerARequest() throws IOException {
        // "+" arrives first, then the real answer: the 2007 code returned "+" here.
        link.fallback(command -> {
            link.emit("+");
            return "C010 F01550000";
        });
        assertEquals("C010 F01550000", connection.request("MA"));
        assertEquals(List.of("open"), events);
    }

    @Test
    void linesWithNoRequestOutstandingAreUnsolicited() {
        link.emit("HELLO");
        link.emit("-");
        assertEquals(List.of("unsolicited:HELLO", "close"), events);
    }

    @Test
    void missingResponseTimesOut() {
        link.silent();
        IOException e = assertThrows(IOException.class, () -> connection.request("MA"));
        assertTrue(e.getMessage().contains("No response"), e.getMessage());
    }

    @Test
    void aLateReplyToATimedOutCommandDoesNotAnswerTheNextOne() throws Exception {
        link.silent();
        assertThrows(IOException.class, () -> connection.request("KEY00"));
        // KEY00's reply turns up 30 ms after the timeout; the next command's own
        // reply comes 20 ms after it is written.
        link.answering().fallback(command -> {
            Thread.ofVirtual().start(() -> {
                sleep(20);
                link.emit("reply to " + command);
            });
            return null;
        });
        Thread.ofVirtual().start(() -> {
            sleep(30);
            link.emit("OK");
        });
        assertEquals("reply to MA", connection.request("MA"));
        assertEquals(List.of("unsolicited:OK"), events);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    void linkFailureFailsLaterRequestsAndNotifies() {
        link.fail(new IOException("unplugged"));
        assertEquals(List.of("lost"), events);
        IOException e = assertThrows(IOException.class, () -> connection.request("MA"));
        assertTrue(e.getMessage().contains("unplugged"), e.getMessage());
    }

    @Test
    void deviceCommandsUseTheManualSyntax() throws IOException {
        link.respond("PM007", "C007 F04625000").respond("MA999", "C999 F00000000");
        device.press(Key.SEARCH);
        device.pressDigit(5);
        device.selectBanks(EnumSet.of(Bank.G, Bank.C));
        device.setSquelchMonitor(true);
        assertEquals(7, device.readChannel(7).channel());
        assertTrue(device.goToChannel(999).isEmpty());
        device.writeChannel(999, Frequency.NONE);
        device.setSearchLimits(Frequency.ofMegahertz(430), Frequency.ofMegahertz(470));
        assertEquals(List.of("KEY09", "KEY02 5", "SB CG", "QUN", "PM007", "MA999",
                "PM999 00000000", "LL04300000", "LU04700000"), link.sent());
    }

    @Test
    void errorResponsesThrowWithTheCommandAndResponse() {
        link.respond("LL00290000", "ERR");
        ScannerCommandException e = assertThrows(ScannerCommandException.class,
                () -> device.setSearchLimits(Frequency.ofMegahertz(29), Frequency.ofMegahertz(30)));
        assertEquals("LL00290000", e.command());
        assertEquals("ERR", e.response());
    }

    @Test
    void unparseableChannelResponseThrows() {
        link.respond("MA", "OK");
        assertThrows(ScannerCommandException.class, () -> device.currentChannel());
    }

    @Test
    void selectingNoBanksIsRejectedBeforeSending() {
        assertThrows(IllegalArgumentException.class, () -> device.selectBanks(EnumSet.noneOf(Bank.class)));
        assertTrue(link.sent().isEmpty());
    }
}
