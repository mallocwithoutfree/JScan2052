/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.ui;

import java.util.ResourceBundle;

/** UI text from {@code JScan2052Strings.properties}. */
public final class Strings {

    private static final ResourceBundle BUNDLE = ResourceBundle.getBundle("JScan2052Strings");

    private Strings() {
    }

    public static String get(String key) {
        return BUNDLE.getString(key);
    }
}
