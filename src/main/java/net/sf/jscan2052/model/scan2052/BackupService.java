/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.io.IOException;
import java.io.Writer;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Backs up and restores scanner memory as one raw protocol line per entry,
 * the format the 2007 version wrote, so old backup files still restore:
 * <pre>
 *   C001 F04625000 ...   channel (from PM###)
 *   SS01234500           search-skip frequency (from SS##)
 *   PC A123              bank priority channel (from PC n)
 * </pre>
 * Empty channels are not written. Scanner errors on single entries are
 * counted and reported, and the run continues; link failures abort it.
 */
public final class BackupService {

    public static final int CHANNELS = 1000;
    /** Search-skip slots 00 to 50, as the 2007 code read them. */
    public static final int SKIP_SLOTS = 51;
    /** Priority channels exist for banks A to J, as the 2007 code read them. */
    public static final String PRIORITY_BANKS = "ABCDEFGHIJ";

    private static final Pattern SKIP_LINE = Pattern.compile("SS\\d{8}");
    /** A search-skip slot holding no frequency; not worth saving or replaying. */
    private static final String EMPTY_SKIP = "SS00000000";
    private static final Pattern PRIORITY_LINE = Pattern.compile("PC\\s+[A-J]\\d{3}");

    /** Progress callbacks, on the calling thread. */
    public interface Listener {
        void progress(int done, int total);

        void message(String text);
    }

    /** Outcome counts. */
    public record Summary(int saved, int skipped, int failed) {
    }

    public Summary backup(Device2052 device, Writer out, Listener listener) throws IOException {
        int total = CHANNELS + SKIP_SLOTS + PRIORITY_BANKS.length();
        int done = 0;
        int saved = 0;
        int skipped = 0;
        int failed = 0;

        for (int channel = 0; channel < CHANNELS; channel++) {
            try {
                ChannelRecord record = device.readChannel(channel);
                if (record.isEmpty()) {
                    skipped++;
                } else {
                    writeLine(out, record.raw());
                    listener.message(record.raw());
                    saved++;
                }
            } catch (ScannerCommandException e) {
                listener.message(String.format("Channel %03d: %s", channel, e.getMessage()));
                failed++;
            }
            listener.progress(++done, total);
        }

        for (int slot = 0; slot < SKIP_SLOTS; slot++) {
            try {
                String line = device.command(String.format("SS%02d", slot));
                if (SKIP_LINE.matcher(line).matches() && !line.equals(EMPTY_SKIP)) {
                    writeLine(out, line);
                    listener.message(line);
                    saved++;
                } else {
                    skipped++;
                }
            } catch (ScannerCommandException e) {
                listener.message(String.format("Search skip %02d: %s", slot, e.getMessage()));
                failed++;
            }
            listener.progress(++done, total);
        }

        for (char bank : PRIORITY_BANKS.toCharArray()) {
            try {
                String line = device.command("PC " + bank);
                if (PRIORITY_LINE.matcher(line).matches()) {
                    writeLine(out, line);
                    listener.message(line);
                    saved++;
                } else {
                    listener.message("Priority channel " + bank + ": unexpected response '" + line + "'");
                    failed++;
                }
            } catch (ScannerCommandException e) {
                listener.message("Priority channel " + bank + ": " + e.getMessage());
                failed++;
            }
            listener.progress(++done, total);
        }
        out.flush();
        return new Summary(saved, skipped, failed);
    }

    public Summary restore(Device2052 device, List<String> lines, Listener listener) throws IOException {
        int saved = 0;
        int skipped = 0;
        int failed = 0;
        int done = 0;
        for (String raw : lines) {
            String line = raw.strip();
            Optional<RestoreStep> step = restoreStep(line);
            if (step.isEmpty()) {
                if (!line.isEmpty()) {
                    listener.message("Skipped unrecognised line: " + line);
                }
                skipped++;
            } else {
                try {
                    String response = device.command(step.get().command());
                    if (response.equals(step.get().expectedResponse())) {
                        listener.message(line + " ... ok");
                        saved++;
                    } else {
                        listener.message(line + " ... FAILED (scanner answered '" + response + "')");
                        failed++;
                    }
                } catch (ScannerCommandException e) {
                    listener.message(line + " ... FAILED (" + e.response() + ")");
                    failed++;
                }
            }
            listener.progress(++done, lines.size());
        }
        return new Summary(saved, skipped, failed);
    }

    /** The command that restores one backup line, and the response that confirms it. */
    private record RestoreStep(String command, String expectedResponse) {
    }

    private static Optional<RestoreStep> restoreStep(String line) {
        Optional<ChannelRecord> record = ChannelRecord.parse(line);
        if (record.isPresent()) {
            ChannelRecord r = record.get();
            // The scanner echoes the full channel line when a write succeeds.
            return Optional.of(new RestoreStep(
                    String.format("PM%03d %s", r.channel(), r.frequency().toWire()), line));
        }
        if (SKIP_LINE.matcher(line).matches()) {
            // From the 2007 code: the scanner acknowledges SS######## with "ON".
            return Optional.of(new RestoreStep(line, "ON"));
        }
        if (PRIORITY_LINE.matcher(line).matches()) {
            return Optional.of(new RestoreStep(line, line));
        }
        return Optional.empty();
    }

    private static void writeLine(Writer out, String line) throws IOException {
        out.write(line);
        out.write(System.lineSeparator());
    }
}
