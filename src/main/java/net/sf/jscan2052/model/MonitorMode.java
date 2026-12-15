/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model;

/** What the app does when the scanner reports squelch opening. */
public enum MonitorMode {
    /** Squelch Monitor off: no {@code +}/{@code -} traffic. */
    OFF,
    /** Log the channel and frequency of each transmission. */
    MONITOR,
    /** Limit search running: capture each hit through the scratch channel, then resume. */
    SEARCH
}
