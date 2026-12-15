/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Splits a byte stream into lines. The manual specifies CR-only line endings;
 * CR, LF and CRLF are all accepted, and blank lines are dropped.
 * Not thread-safe: one reader thread owns an instance.
 */
final class LineAssembler {

    private static final int MAX_LINE = 4096;

    private final StringBuilder pending = new StringBuilder();

    /** Feeds bytes and returns the lines they complete. */
    List<String> feed(byte[] buffer, int length) {
        List<String> lines = new ArrayList<>();
        String text = new String(buffer, 0, length, StandardCharsets.US_ASCII);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\r' || c == '\n') {
                if (!pending.isEmpty()) {
                    lines.add(pending.toString());
                    pending.setLength(0);
                }
            } else if (pending.length() < MAX_LINE) {
                pending.append(c);
            }
        }
        return lines;
    }
}
