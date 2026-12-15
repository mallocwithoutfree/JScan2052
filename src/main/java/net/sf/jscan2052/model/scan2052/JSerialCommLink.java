/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.io.IOException;
import java.lang.System.Logger.Level;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortInvalidPortException;

/**
 * {@link SerialLink} over a local serial port, using jSerialComm (replaces
 * javax.comm / RXTX, which no longer exist for current macOS).
 *
 * <p>Line settings are fixed by the scanner (manual p.46): 8 data bits, no
 * parity, 1 stop bit, no flow control, CR line terminator. Only the bit rate
 * is configurable on the scanner, so it is the only parameter here.
 */
public final class JSerialCommLink implements SerialLink {

    /** Bit rates the PRO-2052 supports. */
    public static final List<Integer> SUPPORTED_BAUD_RATES = List.of(2400, 4800, 9600, 19200);

    private static final System.Logger LOG = System.getLogger(JSerialCommLink.class.getName());
    private static final int READ_TIMEOUT_MS = 200;
    private static final byte[] TERMINATOR = {'\r'};

    private final String portPath;
    private final int baudRate;
    private final Object writeLock = new Object();
    private SerialPort port;
    private Thread reader;
    private volatile boolean closed;

    public JSerialCommLink(String portPath, int baudRate) {
        this.portPath = Objects.requireNonNull(portPath, "portPath");
        if (!SUPPORTED_BAUD_RATES.contains(baudRate)) {
            throw new IllegalArgumentException("Unsupported bit rate " + baudRate + "; use one of " + SUPPORTED_BAUD_RATES);
        }
        this.baudRate = baudRate;
    }

    /**
     * Serial ports present now, by system path. On macOS, prefer the
     * {@code /dev/cu.*} node: opening {@code /dev/tty.*} blocks until the
     * device raises DCD, which USB adapters may never do.
     */
    public static List<String> availablePorts() {
        return Arrays.stream(SerialPort.getCommPorts())
                .map(SerialPort::getSystemPortPath)
                .filter(path -> !path.startsWith("/dev/tty."))
                .sorted()
                .toList();
    }

    @Override
    public void open(Consumer<String> lineSink, Consumer<IOException> failureSink) throws IOException {
        Objects.requireNonNull(lineSink, "lineSink");
        Objects.requireNonNull(failureSink, "failureSink");
        if (port != null) {
            throw new IllegalStateException("Link already opened");
        }
        SerialPort candidate;
        try {
            candidate = SerialPort.getCommPort(portPath);
        } catch (SerialPortInvalidPortException e) {
            throw new IOException("No serial port " + portPath, e);
        }
        candidate.setComPortParameters(baudRate, 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
        candidate.setFlowControl(SerialPort.FLOW_CONTROL_DISABLED);
        candidate.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, READ_TIMEOUT_MS, 0);
        if (!candidate.openPort()) {
            throw new IOException("Cannot open " + portPath + " (error " + candidate.getLastErrorCode()
                    + "). Check the port exists and no other program is using it.");
        }
        port = candidate;
        reader = Thread.ofPlatform()
                .name("scanner-reader")
                .daemon(true)
                .start(() -> readLoop(lineSink, failureSink));
    }

    private void readLoop(Consumer<String> lineSink, Consumer<IOException> failureSink) {
        LineAssembler assembler = new LineAssembler();
        byte[] buffer = new byte[256];
        while (!closed) {
            int n = port.readBytes(buffer, buffer.length);
            if (n < 0) {
                if (!closed) {
                    failureSink.accept(new IOException("Read failed on " + portPath
                            + " (error " + port.getLastErrorCode() + "); was the cable unplugged?"));
                }
                return;
            }
            for (String line : assembler.feed(buffer, n)) {
                try {
                    lineSink.accept(line);
                } catch (RuntimeException e) {
                    // A handler bug must not kill the only reader and leave the link silently dead.
                    LOG.log(Level.ERROR, "Handler failed for line '" + line + "'", e);
                }
            }
        }
    }

    @Override
    public void writeLine(String line) throws IOException {
        if (port == null || closed) {
            throw new IOException("Port " + portPath + " is not open");
        }
        byte[] body = line.getBytes(StandardCharsets.US_ASCII);
        synchronized (writeLock) {
            writeFully(body);
            writeFully(TERMINATOR);
        }
    }

    private void writeFully(byte[] bytes) throws IOException {
        int written = port.writeBytes(bytes, bytes.length);
        if (written != bytes.length) {
            throw new IOException("Write to " + portPath + " failed (wrote " + written + " of " + bytes.length
                    + " bytes, error " + port.getLastErrorCode() + ")");
        }
    }

    @Override
    public String describe() {
        return portPath + " @ " + baudRate + " bps";
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        if (port != null) {
            port.closePort();
        }
        if (reader != null) {
            try {
                reader.join(READ_TIMEOUT_MS * 5L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
