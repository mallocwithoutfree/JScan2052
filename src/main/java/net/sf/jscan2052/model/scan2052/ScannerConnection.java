/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Request/response session over a {@link SerialLink}.
 *
 * <p>The 2007 code opened a fresh reader for every response and let the
 * squelch monitor read from the same stream on another thread, so lines were
 * lost or delivered to the wrong caller. Here a single reader thread (the
 * link's) classifies every line: {@code +} and {@code -} always go to the
 * {@link ScannerEventListener}; any other line answers the one outstanding
 * request, or is reported as unsolicited if none is outstanding.
 *
 * <p>Requests are serialised: at most one command is on the wire at a time.
 * Every command is assumed to produce exactly one response line, as the 2007
 * code assumed.
 */
public final class ScannerConnection implements AutoCloseable {

    private sealed interface Incoming permits Line, Failure {
    }

    private record Line(String text) implements Incoming {
    }

    private record Failure(IOException cause) implements Incoming {
    }

    private final SerialLink link;
    private final Duration timeout;
    private final ScannerEventListener listener;
    private final ReentrantLock requestLock = new ReentrantLock();
    private final BlockingQueue<Incoming> responses = new LinkedBlockingQueue<>();
    private volatile boolean awaitingResponse;
    private volatile IOException failure;
    /** Set when a request timed out: its reply may still be on the way. Guarded by requestLock. */
    private boolean replyMayBeLate;

    public ScannerConnection(SerialLink link, Duration timeout, ScannerEventListener listener) {
        this.link = Objects.requireNonNull(link, "link");
        this.timeout = Objects.requireNonNull(timeout, "timeout");
        this.listener = Objects.requireNonNull(listener, "listener");
    }

    public void open() throws IOException {
        link.open(this::onLine, this::onFailure);
    }

    public String describe() {
        return link.describe();
    }

    /**
     * Sends a command and waits for its response line.
     *
     * @throws IOException if the link has failed, the write fails, or no
     *                     response arrives within the timeout
     */
    public String request(String command) throws IOException {
        requestLock.lock();
        try {
            if (replyMayBeLate) {
                // The protocol has no request ids. Give a late reply to the timed-out
                // command one more timeout to arrive and be discarded as unsolicited,
                // so it cannot be taken as this command's answer.
                Thread.sleep(timeout);
                replyMayBeLate = false;
            }
            responses.clear();
            IOException failed = failure;
            if (failed != null) {
                throw new IOException("Connection lost: " + failed.getMessage(), failed);
            }
            awaitingResponse = true;
            link.writeLine(command);
            Incoming incoming = responses.poll(timeout.toMillis(), TimeUnit.MILLISECONDS);
            return switch (incoming) {
                case null -> {
                    replyMayBeLate = true;
                    throw new IOException(
                            "No response to '" + command + "' within " + timeout.toMillis() + " ms");
                }
                case Line line -> line.text();
                case Failure f -> throw new IOException("Connection lost: " + f.cause().getMessage(), f.cause());
            };
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            InterruptedIOException ioe = new InterruptedIOException("Interrupted waiting for '" + command + "'");
            ioe.initCause(e);
            throw ioe;
        } finally {
            awaitingResponse = false;
            requestLock.unlock();
        }
    }

    private void onLine(String line) {
        switch (line) {
            case "+" -> listener.squelchOpened();
            case "-" -> listener.squelchClosed();
            default -> {
                if (awaitingResponse) {
                    responses.offer(new Line(line));
                } else {
                    listener.unsolicitedLine(line);
                }
            }
        }
    }

    private void onFailure(IOException cause) {
        failure = cause;
        responses.offer(new Failure(cause));
        listener.connectionLost(cause);
    }

    @Override
    public void close() {
        link.close();
    }
}
