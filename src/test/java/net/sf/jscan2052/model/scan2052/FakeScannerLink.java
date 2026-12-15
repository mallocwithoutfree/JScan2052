package net.sf.jscan2052.model.scan2052;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Scripted scanner for tests. Answers each command with a canned response
 * (default "OK"), and can push unsolicited lines such as "+" and "-".
 * Responses are delivered synchronously from {@link #writeLine}, which is
 * the worst case for request/response matching.
 */
public final class FakeScannerLink implements SerialLink {

    private final Map<String, String> responses = new HashMap<>();
    private final List<String> sent = Collections.synchronizedList(new ArrayList<>());
    private Function<String, String> fallback = command -> "OK";
    private Consumer<String> lineSink;
    private Consumer<IOException> failureSink;
    private boolean closed;
    private boolean silent;

    public FakeScannerLink respond(String command, String response) {
        responses.put(command, response);
        return this;
    }

    public FakeScannerLink fallback(Function<String, String> responder) {
        this.fallback = responder;
        return this;
    }

    /** Stops answering, to exercise timeouts. */
    public FakeScannerLink silent() {
        this.silent = true;
        return this;
    }

    public FakeScannerLink answering() {
        this.silent = false;
        return this;
    }

    public void emit(String line) {
        lineSink.accept(line);
    }

    public void fail(IOException cause) {
        failureSink.accept(cause);
    }

    public List<String> sent() {
        synchronized (sent) {
            return List.copyOf(sent);
        }
    }

    public void clearSent() {
        sent.clear();
    }

    public boolean isClosed() {
        return closed;
    }

    @Override
    public void open(Consumer<String> lineSink, Consumer<IOException> failureSink) {
        this.lineSink = lineSink;
        this.failureSink = failureSink;
    }

    @Override
    public void writeLine(String line) throws IOException {
        if (closed) {
            throw new IOException("closed");
        }
        sent.add(line);
        if (silent) {
            return;
        }
        String response = responses.containsKey(line) ? responses.get(line) : fallback.apply(line);
        if (response != null) {
            lineSink.accept(response);
        }
    }

    @Override
    public String describe() {
        return "fake";
    }

    @Override
    public void close() {
        closed = true;
    }
}
