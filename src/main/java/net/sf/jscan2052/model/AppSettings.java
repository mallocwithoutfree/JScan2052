/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model;

import java.util.Objects;
import java.util.ResourceBundle;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import net.sf.jscan2052.model.scan2052.JSerialCommLink;

/**
 * User settings. Defaults come from {@code SerialPort.properties}; the user's
 * choices are stored with {@link Preferences}.
 *
 * @param portPath   serial device, e.g. {@code /dev/cu.usbserial-A1B2C3}
 * @param baudRate   must match the rate set on the scanner
 * @param alertSound sound played on connect; blank for none
 */
public record AppSettings(String portPath, int baudRate, String alertSound) {

    private static final String PORT = "port";
    private static final String BAUD = "baudRate";
    private static final String SOUND = "alertSound";

    public AppSettings {
        Objects.requireNonNull(portPath, "portPath");
        Objects.requireNonNull(alertSound, "alertSound");
        if (!JSerialCommLink.SUPPORTED_BAUD_RATES.contains(baudRate)) {
            throw new IllegalArgumentException("Unsupported bit rate: " + baudRate);
        }
    }

    public static AppSettings defaults() {
        ResourceBundle bundle = ResourceBundle.getBundle("SerialPort");
        return new AppSettings(
                bundle.getString("defaultPort"),
                Integer.parseInt(bundle.getString("baudRate")),
                bundle.getString("defaultSound"));
    }

    /** Loads saved settings, falling back to defaults for anything missing or invalid. */
    public static AppSettings load(Preferences prefs) {
        AppSettings defaults = defaults();
        int baud = prefs.getInt(BAUD, defaults.baudRate());
        if (!JSerialCommLink.SUPPORTED_BAUD_RATES.contains(baud)) {
            baud = defaults.baudRate();
        }
        return new AppSettings(
                prefs.get(PORT, defaults.portPath()),
                baud,
                prefs.get(SOUND, defaults.alertSound()));
    }

    public void save(Preferences prefs) throws BackingStoreException {
        prefs.put(PORT, portPath);
        prefs.putInt(BAUD, baudRate);
        prefs.put(SOUND, alertSound);
        prefs.flush();
    }
}
