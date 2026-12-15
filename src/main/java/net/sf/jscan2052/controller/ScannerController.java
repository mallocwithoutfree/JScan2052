/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.controller;

import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.System.Logger.Level;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import net.sf.jscan2052.model.ActivityLog;
import net.sf.jscan2052.model.AppSettings;
import net.sf.jscan2052.model.MonitorMode;
import net.sf.jscan2052.model.ScannerState;
import net.sf.jscan2052.model.scan2052.BackupService;
import net.sf.jscan2052.model.scan2052.Bank;
import net.sf.jscan2052.model.scan2052.Device2052;
import net.sf.jscan2052.model.scan2052.Frequency;
import net.sf.jscan2052.model.scan2052.Key;
import net.sf.jscan2052.model.scan2052.ScannerCommandException;
import net.sf.jscan2052.model.scan2052.ScannerConnection;
import net.sf.jscan2052.model.scan2052.ScannerEventListener;
import net.sf.jscan2052.model.scan2052.SerialLink;
import net.sf.jscan2052.model.scan2052.TrafficMonitor;

/**
 * Turns user actions into scanner commands.
 *
 * <p>Public methods are called on the Swing event thread and return at once.
 * All scanner I/O runs in order on the single I/O executor; results reach
 * {@link ScannerState} and {@link ActivityLog} through the UI executor.
 * Fields marked io-confined are touched only on the I/O executor.
 */
public final class ScannerController {

    private static final System.Logger LOG = System.getLogger(ScannerController.class.getName());

    /** Direction of a limit search: the arrow keys share Hold (up) and Limit (down). */
    public enum SearchDirection {
        UP(Key.HOLD),
        DOWN(Key.LIMIT);

        private final Key arrow;

        SearchDirection(Key arrow) {
            this.arrow = arrow;
        }
    }

    /** Creates the link for a connection attempt. */
    @FunctionalInterface
    public interface LinkFactory {
        SerialLink create(AppSettings settings);
    }

    @FunctionalInterface
    private interface DeviceTask {
        void run(Device2052 device) throws IOException;
    }

    private final ScannerState state;
    private final ActivityLog log;
    private final Executor io;
    private final Executor ui;
    private final LinkFactory linkFactory;
    private final Duration responseTimeout;
    private final Consumer<String> soundPlayer;
    private final TrafficMonitor traffic;
    private final BackupService backups = new BackupService();

    // io-confined
    private ScannerConnection connection;
    private volatile Device2052 device;
    private boolean scanning;
    /** Keypad addresses banks 11-20. io-confined so a Shift press is seen by the digit queued after it. */
    private boolean shifted;
    private Set<Bank> banks = EnumSet.allOf(Bank.class);

    public ScannerController(ScannerState state, ActivityLog log, Executor io, Executor ui,
                             LinkFactory linkFactory, Duration responseTimeout, Duration settleDelay,
                             Consumer<String> soundPlayer) {
        this.state = Objects.requireNonNull(state, "state");
        this.log = Objects.requireNonNull(log, "log");
        this.io = Objects.requireNonNull(io, "io");
        this.ui = Objects.requireNonNull(ui, "ui");
        this.linkFactory = Objects.requireNonNull(linkFactory, "linkFactory");
        this.responseTimeout = Objects.requireNonNull(responseTimeout, "responseTimeout");
        this.soundPlayer = Objects.requireNonNull(soundPlayer, "soundPlayer");
        this.traffic = new TrafficMonitor(() -> device, io, ui, state, log, settleDelay);
    }

    /** Opens the port and puts the scanner in a known state: scanning all banks, Squelch Monitor off. */
    public void connect(AppSettings settings) {
        io.execute(() -> {
            closeConnection();
            ScannerConnection candidate = null;
            try {
                ConnectionListener listener = new ConnectionListener();
                candidate = new ScannerConnection(linkFactory.create(settings), responseTimeout, listener);
                listener.owner = candidate;
                candidate.open();
                Device2052 d = new Device2052(candidate);
                d.press(Key.SCAN);
                d.selectBanks(EnumSet.allOf(Bank.class));
                d.setSquelchMonitor(false);
                connection = candidate;
                device = d;
                banks = EnumSet.allOf(Bank.class);
                shifted = false;
                traffic.setMode(MonitorMode.OFF);
                setScanning(true);
                Set<Bank> all = EnumSet.copyOf(banks);
                String description = candidate.describe();
                ui.execute(() -> {
                    state.setShifted(false);
                    state.setActiveBanks(all);
                    state.setConnected(true);
                    state.setStatus("Connected: " + description);
                    log.append("Connected to " + description);
                });
                soundPlayer.accept(settings.alertSound());
            } catch (IOException | RuntimeException e) {
                if (candidate != null) {
                    candidate.close();
                }
                LOG.log(Level.WARNING, "Connect failed", e);
                String message = e.getMessage();
                ui.execute(() -> {
                    state.setConnected(false);
                    state.setStatus("Not connected: " + message);
                    log.append("Could not connect: " + message);
                });
            }
        });
    }

    public void disconnect() {
        io.execute(() -> {
            closeConnection();
            ui.execute(() -> {
                state.setConnected(false);
                state.setStatus("Not connected");
            });
        });
    }

    /** A front-panel key other than the digits. */
    public void pressKey(Key key) {
        if (key == Key.SHIFT) {
            run("Shift", d -> {
                if (scanning) {
                    // In scan mode Shift only selects which banks the keypad toggles.
                    shifted = !shifted;
                    boolean now = shifted;
                    ui.execute(() -> state.setShifted(now));
                } else {
                    d.press(Key.SHIFT);
                }
            });
            return;
        }
        run(key.name(), d -> {
            stopSearchLogging(d);
            d.press(key);
            if (key == Key.SCAN) {
                setScanning(true);
            } else if (key.leavesScanMode()) {
                setScanning(false);
            }
        });
    }

    /** A digit key: toggles a bank in scan mode, otherwise sends the digit. */
    public void pressDigit(int digit) {
        run("Key " + digit, d -> {
            stopSearchLogging(d);
            if (scanning) {
                toggleBank(d, Bank.forKeypadDigit(digit, shifted));
            } else {
                d.pressDigit(digit);
            }
        });
    }

    public void startMonitor() {
        run("Monitor on", d -> {
            d.setSquelchMonitor(true);
            traffic.setMode(MonitorMode.MONITOR);
            post("Monitoring: each transmission is logged");
        });
    }

    public void stopMonitor() {
        run("Monitor off", d -> {
            d.setSquelchMonitor(false);
            traffic.setMode(MonitorMode.OFF);
        });
    }

    /**
     * Starts a limit search between two whole-megahertz limits and logs each
     * hit. Channel {@value TrafficMonitor#SCRATCH_CHANNEL} is overwritten.
     */
    public void startSearch(SearchDirection direction, int lowerMhz, int upperMhz) {
        if (lowerMhz >= upperMhz) {
            log.append("Search not started: the lower limit must be below the upper limit");
            return;
        }
        Frequency lower = Frequency.ofMegahertz(lowerMhz);
        Frequency upper = Frequency.ofMegahertz(upperMhz);
        run("Search", d -> {
            d.setSquelchMonitor(false);
            traffic.setMode(MonitorMode.OFF);
            d.selectChannel(TrafficMonitor.SCRATCH_CHANNEL);
            try {
                d.setSearchLimits(lower, upper);
            } catch (ScannerCommandException e) {
                throw new ScannerCommandException(e.command(), e.response()
                        + "; the scanner cannot receive at that limit");
            }
            d.press(Key.SEARCH);
            d.press(direction.arrow);
            d.press(Key.SEARCH);
            d.setSquelchMonitor(true);
            setScanning(false);
            traffic.setMode(MonitorMode.SEARCH);
            post("Searching " + lower + " to " + upper + "; hits are logged (channel "
                    + TrafficMonitor.SCRATCH_CHANNEL + " is used as scratch)");
        });
    }

    public void stopSearch() {
        run("Stop search", d -> {
            d.setSquelchMonitor(false);
            traffic.setMode(MonitorMode.OFF);
            d.press(Key.MANUAL);
            setScanning(false);
        });
    }

    /** Writes every programmed channel, search skip and priority channel to a file. */
    public void backup(Path file, BackupService.Listener listener) {
        BackupService.Listener uiListener = onUi(listener);
        runLong("Backup", uiListener, d -> {
            // Write beside the target and move into place only when complete, so an
            // aborted run never replaces a good backup with a partial one.
            Path target = file.toAbsolutePath();
            Path partial = Files.createTempFile(target.getParent(), ".jscan2052-", ".partial");
            try {
                BackupService.Summary s;
                try (BufferedWriter out = Files.newBufferedWriter(partial, StandardCharsets.US_ASCII)) {
                    s = backups.backup(d, out, uiListener);
                }
                Files.move(partial, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                report(uiListener, "Backup to " + file.getFileName() + " complete: " + s.saved() + " saved, "
                        + s.skipped() + " empty, " + s.failed() + " failed");
            } finally {
                Files.deleteIfExists(partial);
            }
        });
    }

    /** Replays a backup file into the scanner. */
    public void restore(Path file, BackupService.Listener listener) {
        BackupService.Listener uiListener = onUi(listener);
        runLong("Restore", uiListener, d -> {
            List<String> lines = Files.readAllLines(file, StandardCharsets.ISO_8859_1);
            BackupService.Summary s = backups.restore(d, lines, uiListener);
            report(uiListener, "Restore from " + file.getFileName() + " complete: " + s.saved() + " restored, "
                    + s.skipped() + " skipped, " + s.failed() + " failed");
        });
    }

    /** Closes the port. The caller owns, and shuts down, the I/O executor. */
    public void close() {
        io.execute(this::closeConnection);
    }

    private void toggleBank(Device2052 d, Bank bank) throws IOException {
        Set<Bank> next = EnumSet.copyOf(banks);
        if (!next.remove(bank)) {
            next.add(bank);
        }
        if (next.isEmpty()) {
            post("Bank " + bank.number() + " is the only bank selected; at least one must stay on");
            return;
        }
        d.selectBanks(next);
        banks = next;
        Set<Bank> snapshot = EnumSet.copyOf(next);
        ui.execute(() -> state.setActiveBanks(snapshot));
    }

    /** Any key press ends search logging: the 2007 behaviour, and E/Search presses would collide. */
    private void stopSearchLogging(Device2052 d) throws IOException {
        if (traffic.mode() == MonitorMode.SEARCH) {
            d.setSquelchMonitor(false);
            traffic.setMode(MonitorMode.OFF);
            post("Search logging stopped");
        }
    }

    private void setScanning(boolean value) {
        scanning = value;
        if (!value) {
            shifted = false;
        }
        ui.execute(() -> {
            state.setScanning(value);
            if (!value) {
                state.setShifted(false);
            }
        });
    }

    private void closeConnection() {
        if (connection != null) {
            connection.close();
            connection = null;
        }
        device = null;
        traffic.setMode(MonitorMode.OFF);
    }

    /** A backup or restore: owns the scanner for its duration and reports failure to its own view too. */
    private void runLong(String action, BackupService.Listener uiListener, DeviceTask task) {
        run(action, d -> {
            ui.execute(() -> state.setBusy(true));
            try {
                if (traffic.mode() != MonitorMode.OFF) {
                    d.setSquelchMonitor(false);
                    traffic.setMode(MonitorMode.OFF);
                }
                task.run(d);
            } catch (IOException e) {
                uiListener.message(action + " failed: " + e.getMessage());
                throw e;
            } finally {
                ui.execute(() -> state.setBusy(false));
            }
        });
    }

    private void report(BackupService.Listener uiListener, String message) {
        uiListener.message(message);
        post(message);
    }

    private void run(String action, DeviceTask task) {
        io.execute(() -> {
            Device2052 d = device;
            if (d == null) {
                post(action + ": not connected to a scanner");
                return;
            }
            try {
                task.run(d);
            } catch (IOException e) {
                post(action + " failed: " + e.getMessage());
            } catch (RuntimeException e) {
                LOG.log(Level.ERROR, action + " failed", e);
                post(action + " failed: " + e);
            }
        });
    }

    private void post(String message) {
        ui.execute(() -> log.append(message));
    }

    /**
     * Forwards scanner events to the traffic monitor; when the link fails, also
     * closes it, unless a newer connection has replaced it in the meantime.
     */
    private final class ConnectionListener implements ScannerEventListener {
        private volatile ScannerConnection owner;

        @Override
        public void squelchOpened() {
            traffic.squelchOpened();
        }

        @Override
        public void squelchClosed() {
            traffic.squelchClosed();
        }

        @Override
        public void unsolicitedLine(String line) {
            traffic.unsolicitedLine(line);
        }

        @Override
        public void connectionLost(IOException cause) {
            traffic.connectionLost(cause);
            io.execute(() -> {
                if (connection != null && connection == owner) {
                    closeConnection();
                }
            });
        }
    }

    private BackupService.Listener onUi(BackupService.Listener listener) {
        return new BackupService.Listener() {
            @Override
            public void progress(int done, int total) {
                ui.execute(() -> listener.progress(done, total));
            }

            @Override
            public void message(String text) {
                ui.execute(() -> listener.message(text));
            }
        };
    }
}
