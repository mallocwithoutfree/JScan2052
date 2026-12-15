package net.sf.jscan2052.model.scan2052;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.StringWriter;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BackupServiceTest {

    private final BackupService service = new BackupService();
    private final List<String> messages = new ArrayList<>();
    private final BackupService.Listener listener = new BackupService.Listener() {
        @Override
        public void progress(int done, int total) {
        }

        @Override
        public void message(String text) {
            messages.add(text);
        }
    };
    private FakeScannerLink link;
    private Device2052 device;

    @BeforeEach
    void setUp() throws IOException {
        link = new FakeScannerLink().fallback(BackupServiceTest::emptyScanner);
        ScannerConnection connection = new ScannerConnection(link, Duration.ofMillis(100), new ScannerEventListener() {
        });
        connection.open();
        device = new Device2052(connection);
    }

    /** An unprogrammed scanner, as the 2007 code saw one. */
    private static String emptyScanner(String command) {
        if (command.startsWith("PM") && command.length() == 5) {
            return "C" + command.substring(2) + " F00000000";
        }
        if (command.startsWith("PC ")) {
            return "PC " + command.charAt(3) + "000";
        }
        return "OK";
    }

    @Test
    void backupWritesProgrammedEntriesOnlyInTheLegacyFormat() throws IOException {
        link.respond("PM001", "C001 F04625000")
                .respond("PM500", "C500 F01550000")
                .respond("SS03", "SS01625000")
                .respond("SS04", "SS00000000")
                .respond("PM777", "ERR");
        StringWriter out = new StringWriter();

        BackupService.Summary summary = service.backup(device, out, listener);

        List<String> lines = out.toString().lines().toList();
        assertEquals("C001 F04625000", lines.get(0));
        assertEquals("C500 F01550000", lines.get(1));
        assertEquals("SS01625000", lines.get(2));
        assertEquals("PC A000", lines.get(3));
        assertEquals(2 + 1 + 10, lines.size());
        assertEquals(new BackupService.Summary(13, 997 + 50, 1), summary);
    }

    @Test
    void restoreReplaysA2007BackupFile() throws IOException {
        link.respond("PM001 04625000", "C001 F04625000")
                .respond("SS01625000", "ON")
                .respond("PC A123", "PC A123")
                .respond("PM002 01550000", "NG");
        List<String> file = List.of("C001 F04625000", "SS01625000", "PC A123", "C002 F01550000", "", "junk");

        BackupService.Summary summary = service.restore(device, file, listener);

        assertEquals(List.of("PM001 04625000", "SS01625000", "PC A123", "PM002 01550000"), link.sent());
        assertEquals(new BackupService.Summary(3, 2, 1), summary);
        assertEquals("Skipped unrecognised line: junk", messages.getLast());
    }

    @Test
    void lostLinkAbortsTheBackup() {
        link.silent();
        assertThrows(IOException.class, () -> service.backup(device, new StringWriter(), listener));
        assertEquals(1, link.sent().size());
    }
}
