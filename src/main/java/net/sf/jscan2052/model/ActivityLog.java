/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model;

import java.time.Clock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Timestamped log of activity: logged transmissions, search hits, errors.
 * Confined to the Swing event thread, like {@link ScannerState}.
 */
public final class ActivityLog {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Clock clock;
    private final List<Consumer<String>> listeners = new ArrayList<>();
    private final List<String> entries = new ArrayList<>();

    public ActivityLog(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void addListener(Consumer<String> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void append(String message) {
        String entry = LocalTime.now(clock).truncatedTo(ChronoUnit.SECONDS).format(TIME) + "  " + message;
        entries.add(entry);
        for (Consumer<String> listener : listeners) {
            listener.accept(entry);
        }
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
