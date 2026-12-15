/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.util.regex.Pattern;

/**
 * A PRO-2052 frequency. On the wire it is eight digits in units of 100 Hz:
 * {@code 04625000} is 462.5000 MHz.
 *
 * @param hundredHertz the frequency in units of 100 Hz, 0 to 99,999,999
 */
public record Frequency(int hundredHertz) {

    /** The value the scanner stores in an unprogrammed channel. */
    public static final Frequency NONE = new Frequency(0);

    private static final int UNITS_PER_MHZ = 10_000;
    private static final int MAX_UNITS = 99_999_999;
    private static final Pattern WIRE = Pattern.compile("\\d{8}");

    public Frequency {
        if (hundredHertz < 0 || hundredHertz > MAX_UNITS) {
            throw new IllegalArgumentException("Frequency out of range: " + hundredHertz);
        }
    }

    /** Parses the eight-digit wire form. */
    public static Frequency parseWire(String digits) {
        if (digits == null || !WIRE.matcher(digits).matches()) {
            throw new IllegalArgumentException("Expected 8 digits, got: " + digits);
        }
        return new Frequency(Integer.parseInt(digits));
    }

    /** A whole-megahertz frequency, as the search-limit spinners produce. */
    public static Frequency ofMegahertz(int megahertz) {
        if (megahertz < 0 || megahertz > MAX_UNITS / UNITS_PER_MHZ) {
            throw new IllegalArgumentException("Megahertz out of range: " + megahertz);
        }
        return new Frequency(megahertz * UNITS_PER_MHZ);
    }

    public String toWire() {
        return String.format("%08d", hundredHertz);
    }

    @Override
    public String toString() {
        return String.format("%d.%04d MHz", hundredHertz / UNITS_PER_MHZ, hundredHertz % UNITS_PER_MHZ);
    }
}
