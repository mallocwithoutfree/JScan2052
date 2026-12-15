/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

import net.sf.jscan2052.model.scan2052.Bank;

/**
 * What the views show. Observable through property-change events.
 *
 * <p>Confined to the Swing event thread: the controller posts every change
 * there, so views never need to synchronise or re-dispatch.
 */
public final class ScannerState {

    public static final String CONNECTED = "connected";
    public static final String STATUS = "status";
    public static final String SCANNING = "scanning";
    public static final String SHIFTED = "shifted";
    public static final String ACTIVE_BANKS = "activeBanks";
    public static final String MONITOR_MODE = "monitorMode";
    public static final String TRAFFIC = "traffic";
    public static final String BUSY = "busy";

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private boolean connected;
    private String status = "Not connected";
    private boolean scanning;
    private boolean shifted;
    private Set<Bank> activeBanks = Collections.unmodifiableSet(EnumSet.allOf(Bank.class));
    private MonitorMode monitorMode = MonitorMode.OFF;
    private boolean traffic;
    private boolean busy;

    public void addListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void addListener(String property, PropertyChangeListener listener) {
        changes.addPropertyChangeListener(property, listener);
    }

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        boolean old = this.connected;
        this.connected = connected;
        changes.firePropertyChange(CONNECTED, old, connected);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        String old = this.status;
        this.status = Objects.requireNonNull(status, "status");
        changes.firePropertyChange(STATUS, old, status);
    }

    /** True while the scanner is in scan mode, where digit keys toggle banks. */
    public boolean isScanning() {
        return scanning;
    }

    public void setScanning(boolean scanning) {
        boolean old = this.scanning;
        this.scanning = scanning;
        changes.firePropertyChange(SCANNING, old, scanning);
    }

    /** True when the keypad addresses banks 11-20. Local to the app; the scanner is not told. */
    public boolean isShifted() {
        return shifted;
    }

    public void setShifted(boolean shifted) {
        boolean old = this.shifted;
        this.shifted = shifted;
        changes.firePropertyChange(SHIFTED, old, shifted);
    }

    public Set<Bank> getActiveBanks() {
        return activeBanks;
    }

    public void setActiveBanks(Set<Bank> banks) {
        Set<Bank> old = this.activeBanks;
        this.activeBanks = Collections.unmodifiableSet(banks.isEmpty() ? EnumSet.noneOf(Bank.class) : EnumSet.copyOf(banks));
        changes.firePropertyChange(ACTIVE_BANKS, old, this.activeBanks);
    }

    public MonitorMode getMonitorMode() {
        return monitorMode;
    }

    public void setMonitorMode(MonitorMode mode) {
        MonitorMode old = this.monitorMode;
        this.monitorMode = Objects.requireNonNull(mode, "mode");
        changes.firePropertyChange(MONITOR_MODE, old, mode);
    }

    /** True while squelch is open. */
    public boolean isTraffic() {
        return traffic;
    }

    public void setTraffic(boolean traffic) {
        boolean old = this.traffic;
        this.traffic = traffic;
        changes.firePropertyChange(TRAFFIC, old, traffic);
    }

    /** True while a long operation (backup, restore) owns the scanner. */
    public boolean isBusy() {
        return busy;
    }

    public void setBusy(boolean busy) {
        boolean old = this.busy;
        this.busy = busy;
        changes.firePropertyChange(BUSY, old, busy);
    }
}
