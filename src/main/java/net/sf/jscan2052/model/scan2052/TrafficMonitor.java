/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.io.IOException;
import java.time.Duration;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import net.sf.jscan2052.model.ActivityLog;
import net.sf.jscan2052.model.MonitorMode;
import net.sf.jscan2052.model.ScannerState;

/**
 * Reacts to squelch traffic. In {@link MonitorMode#MONITOR} it logs the
 * channel that opened. In {@link MonitorMode#SEARCH} it captures the hit the
 * way the 2007 version did: press E to store the search frequency in the
 * scratch channel, read it back, clear the channel, and resume the search.
 *
 * <p>Events arrive on the link's reader thread. Follow-up commands run on the
 * I/O executor (the same one the controller uses, so commands never
 * interleave), and state changes are posted to the UI executor.
 */
public final class TrafficMonitor implements ScannerEventListener {

    /** Channel overwritten during search logging. Anything stored there is lost. */
    public static final int SCRATCH_CHANNEL = 999;

    /** Bare acknowledgements that are not worth logging when they arrive late. */
    private static final Set<String> ACKNOWLEDGEMENTS = Set.of("OK", "NG", "ERR", "ORER");

    private final Supplier<Device2052> device;
    private final Executor io;
    private final Executor ui;
    private final ScannerState state;
    private final ActivityLog log;
    private final Duration settleDelay;
    private final AtomicBoolean hitInProgress = new AtomicBoolean();
    private volatile MonitorMode mode = MonitorMode.OFF;

    /**
     * @param settleDelay pause after squelch opens before pressing E; the 2007
     *                    code waited 150 ms
     */
    public TrafficMonitor(Supplier<Device2052> device, Executor io, Executor ui,
                          ScannerState state, ActivityLog log, Duration settleDelay) {
        this.device = Objects.requireNonNull(device, "device");
        this.io = Objects.requireNonNull(io, "io");
        this.ui = Objects.requireNonNull(ui, "ui");
        this.state = Objects.requireNonNull(state, "state");
        this.log = Objects.requireNonNull(log, "log");
        this.settleDelay = Objects.requireNonNull(settleDelay, "settleDelay");
    }

    public MonitorMode mode() {
        return mode;
    }

    /** Records the mode the scanner is now in. Call after the QUN/QUF command succeeded. */
    public void setMode(MonitorMode newMode) {
        mode = Objects.requireNonNull(newMode, "newMode");
        ui.execute(() -> {
            state.setMonitorMode(newMode);
            if (newMode == MonitorMode.OFF) {
                state.setTraffic(false);
            }
        });
    }

    @Override
    public void squelchOpened() {
        ui.execute(() -> state.setTraffic(true));
        MonitorMode current = mode;
        if (current != MonitorMode.OFF && hitInProgress.compareAndSet(false, true)) {
            io.execute(() -> handleHit(current));
        }
    }

    @Override
    public void squelchClosed() {
        ui.execute(() -> state.setTraffic(false));
    }

    @Override
    public void unsolicitedLine(String line) {
        if (!ACKNOWLEDGEMENTS.contains(line)) {
            ui.execute(() -> log.append("Scanner: " + line));
        }
    }

    @Override
    public void connectionLost(IOException cause) {
        mode = MonitorMode.OFF;
        ui.execute(() -> {
            state.setConnected(false);
            state.setStatus("Connection lost: " + cause.getMessage());
            state.setMonitorMode(MonitorMode.OFF);
            state.setTraffic(false);
            log.append("Connection lost: " + cause.getMessage());
        });
    }

    private void handleHit(MonitorMode hitMode) {
        try {
            if (hitMode == MonitorMode.SEARCH) {
                captureSearchHit();
            } else {
                ChannelRecord current = device.get().currentChannel();
                ui.execute(() -> log.append(current.toString()));
            }
        } catch (IOException e) {
            ui.execute(() -> log.append("Could not log transmission: " + e.getMessage()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            hitInProgress.set(false);
        }
    }

    private void captureSearchHit() throws IOException, InterruptedException {
        Thread.sleep(settleDelay);
        if (mode != MonitorMode.SEARCH) {
            return;
        }
        Device2052 d = device.get();
        d.press(Key.ENTER);
        ChannelRecord found = d.goToChannel(SCRATCH_CHANNEL);
        if (!found.isEmpty()) {
            ui.execute(() -> log.append("Found active frequency: " + found.frequency()));
        }
        d.writeChannel(SCRATCH_CHANNEL, Frequency.NONE);
        d.press(Key.SEARCH);
    }
}
