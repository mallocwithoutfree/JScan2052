/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A channel line as the scanner returns it for {@code MA} and {@code PM}:
 * {@code C### F######## ...}. The manual does not document this format; it is
 * taken from the 2007 code, which ran against real hardware.
 *
 * @param channel   channel number, 0 to 999
 * @param frequency the stored frequency, {@link Frequency#NONE} when unprogrammed
 * @param raw       the full line as received, kept for byte-exact backups
 */
public record ChannelRecord(int channel, Frequency frequency, String raw) {

    private static final Pattern LINE = Pattern.compile("C(\\d{3})\\s*F(\\d{8}).*");

    public static Optional<ChannelRecord> parse(String line) {
        if (line == null) {
            return Optional.empty();
        }
        Matcher m = LINE.matcher(line);
        if (!m.matches()) {
            return Optional.empty();
        }
        return Optional.of(new ChannelRecord(
                Integer.parseInt(m.group(1)), Frequency.parseWire(m.group(2)), line));
    }

    public boolean isEmpty() {
        return frequency.equals(Frequency.NONE);
    }

    @Override
    public String toString() {
        return String.format("Channel %03d, Frequency %s", channel, frequency);
    }
}
