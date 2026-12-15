/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.io.IOException;

/**
 * Output the scanner sends without being asked. Called on the link's reader
 * thread: implementations must not block and must not call back into the
 * connection.
 */
public interface ScannerEventListener {

    /** {@code +}: squelch opened (only sent while Squelch Monitor is on, {@code QUN}). */
    default void squelchOpened() {
    }

    /** {@code -}: squelch closed. */
    default void squelchClosed() {
    }

    /** Any other line that arrived while no command was waiting for a response. */
    default void unsolicitedLine(String line) {
    }

    /** The link failed; the connection is unusable. */
    default void connectionLost(IOException cause) {
    }
}
