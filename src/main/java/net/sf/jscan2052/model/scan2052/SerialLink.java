/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * A line-oriented link to the scanner. Implementations own their reader
 * thread and deliver every received line, in order, to the line sink.
 */
public interface SerialLink extends AutoCloseable {

    /**
     * Opens the link and starts delivering lines. Called at most once.
     *
     * @param lineSink    receives each complete line, without its terminator
     * @param failureSink receives the error if the link fails after opening
     */
    void open(Consumer<String> lineSink, Consumer<IOException> failureSink) throws IOException;

    /** Sends one command line; the implementation appends the terminator. */
    void writeLine(String line) throws IOException;

    /** Human-readable name of the endpoint, for status messages. */
    String describe();

    /** Closes the link and stops its reader. Idempotent. */
    @Override
    void close();
}
