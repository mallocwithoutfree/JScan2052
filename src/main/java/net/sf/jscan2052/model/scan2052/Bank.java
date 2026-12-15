/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.util.Set;
import java.util.stream.Collectors;

/** The 20 scan banks. The protocol names them by letter: A is bank 1, T is bank 20. */
public enum Bank {
    A, B, C, D, E, F, G, H, I, J, K, L, M, N, O, P, Q, R, S, T;

    /** Bank number as printed on the front panel, 1 to 20. */
    public int number() {
        return ordinal() + 1;
    }

    public char letter() {
        return name().charAt(0);
    }

    public static Bank forNumber(int number) {
        if (number < 1 || number > values().length) {
            throw new IllegalArgumentException("No bank " + number);
        }
        return values()[number - 1];
    }

    /**
     * The bank a keypad digit selects in scan mode: 1-9 are banks 1-9 and 0 is
     * bank 10; with Shift, the same keys select banks 11-20.
     */
    public static Bank forKeypadDigit(int digit, boolean shifted) {
        if (digit < 0 || digit > 9) {
            throw new IllegalArgumentException("Not a keypad digit: " + digit);
        }
        int number = (digit == 0) ? 10 : digit;
        if (shifted) {
            number += 10;
        }
        return forNumber(number);
    }

    /** The letters for an {@code SB} command, in bank order. */
    public static String selectionCode(Set<Bank> banks) {
        return banks.stream()
                .sorted()
                .map(Bank::name)
                .collect(Collectors.joining());
    }
}
