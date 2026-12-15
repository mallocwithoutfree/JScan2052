/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.io.IOException;
import java.util.Objects;
import java.util.Set;

/**
 * Typed PRO-2052 command set. Command syntax is from the manual (pp.47-51).
 * Response formats are not in the manual; they come from the 2007 code.
 *
 * <p>Every method blocks for one round trip and must not be called on the
 * Swing event thread.
 */
public final class Device2052 {

    /** Responses the scanner uses to reject a command. */
    private static final Set<String> ERROR_RESPONSES = Set.of("ERR", "NG", "ORER");

    private final ScannerConnection connection;

    public Device2052(ScannerConnection connection) {
        this.connection = Objects.requireNonNull(connection, "connection");
    }

    public String describe() {
        return connection.describe();
    }

    public void press(Key key) throws IOException {
        command(key.command());
    }

    /** {@code KEY02 #}: a digit key. */
    public void pressDigit(int digit) throws IOException {
        if (digit < 0 || digit > 9) {
            throw new IllegalArgumentException("Not a digit: " + digit);
        }
        command("KEY02 " + digit);
    }

    /** {@code SB x}: selects which banks are scanned. */
    public void selectBanks(Set<Bank> banks) throws IOException {
        if (banks.isEmpty()) {
            throw new IllegalArgumentException("At least one bank must be selected");
        }
        command("SB " + Bank.selectionCode(banks));
    }

    /** {@code QUN} / {@code QUF}: Squelch Monitor, which makes the scanner send {@code +} and {@code -}. */
    public void setSquelchMonitor(boolean on) throws IOException {
        command(on ? "QUN" : "QUF");
    }

    /** {@code MA}: the current channel. */
    public ChannelRecord currentChannel() throws IOException {
        return channel("MA");
    }

    /** {@code MA###}: goes to a channel; only an error response fails. */
    public void selectChannel(int channel) throws IOException {
        command("MA" + channelDigits(channel));
    }

    /** {@code MA###}: goes to a channel and returns it. */
    public ChannelRecord goToChannel(int channel) throws IOException {
        return channel("MA" + channelDigits(channel));
    }

    /** {@code PM###}: reads a channel's stored frequency. */
    public ChannelRecord readChannel(int channel) throws IOException {
        return channel("PM" + channelDigits(channel));
    }

    /** {@code PM### ########}: stores a frequency in a channel; returns the scanner's echo. */
    public String writeChannel(int channel, Frequency frequency) throws IOException {
        return command("PM" + channelDigits(channel) + " " + frequency.toWire());
    }

    /** {@code LL########} and {@code LU########}: limit-search range. */
    public void setSearchLimits(Frequency lower, Frequency upper) throws IOException {
        command("LL" + lower.toWire());
        command("LU" + upper.toWire());
    }

    /**
     * Sends a raw command line and returns the response. Used for backup and
     * restore, which replay lines verbatim. Error responses throw.
     */
    public String command(String line) throws IOException {
        String response = connection.request(line);
        if (ERROR_RESPONSES.contains(response)) {
            throw new ScannerCommandException(line, response);
        }
        return response;
    }

    private ChannelRecord channel(String command) throws IOException {
        String response = command(command);
        return ChannelRecord.parse(response)
                .orElseThrow(() -> new ScannerCommandException(command, response));
    }

    private static String channelDigits(int channel) {
        if (channel < 0 || channel > 999) {
            throw new IllegalArgumentException("Channel out of range: " + channel);
        }
        return String.format("%03d", channel);
    }
}
