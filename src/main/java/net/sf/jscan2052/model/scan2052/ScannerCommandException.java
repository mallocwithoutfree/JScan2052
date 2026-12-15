/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.io.IOException;

/** The scanner answered a command with an error, or with a line we cannot use. */
public class ScannerCommandException extends IOException {

    private final String command;
    private final String response;

    public ScannerCommandException(String command, String response) {
        super("Scanner answered '" + response + "' to '" + command + "'");
        this.command = command;
        this.response = response;
    }

    public String command() {
        return command;
    }

    public String response() {
        return response;
    }
}
