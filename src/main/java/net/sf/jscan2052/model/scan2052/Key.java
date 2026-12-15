/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

/**
 * Front-panel keys, from the KEY table in the PRO-2052 manual (p.47).
 * Digit keys ({@code KEY02 #}) are sent by {@link Device2052#pressDigit(int)}.
 */
public enum Key {
    SCAN("KEY00", "scanString"),
    MANUAL("KEY01", "manualString"),
    DECIMAL("KEY03", "decimalString"),
    ENTER("KEY04", "enterString"),
    SPEED("KEY05", "speedString"),
    SKIP("KEY06", "skipString"),
    /** Hold, and the up arrow while searching. */
    HOLD("KEY07", "holdString"),
    /** Limit, and the down arrow while searching. */
    LIMIT("KEY08", "limitString"),
    SEARCH("KEY09", "searchString"),
    SVC("KEY10", "svcString"),
    DATA("KEY11", "dataString"),
    DELAY("KEY12", "delayString"),
    TRUNK("KEY13", "trunkString"),
    SHIFT("KEY14", "shiftString");

    private final String command;
    private final String labelKey;

    Key(String command, String labelKey) {
        this.command = command;
        this.labelKey = labelKey;
    }

    public String command() {
        return command;
    }

    /** Resource-bundle key for the button label. */
    public String labelKey() {
        return labelKey;
    }

    /** True for keys that take the scanner out of scan mode into another mode. */
    public boolean leavesScanMode() {
        return switch (this) {
            case MANUAL, SEARCH, LIMIT, SVC -> true;
            default -> false;
        };
    }
}
