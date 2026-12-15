/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.ui.main;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import net.sf.jscan2052.model.ScannerState;
import net.sf.jscan2052.ui.Strings;

/** Connection status and the traffic (squelch open) indicator, visible on every tab. */
final class StatusBar extends JPanel {

    private static final Color TRAFFIC_ON = new Color(0xD0, 0x20, 0x20);

    private final JLabel status = new JLabel();
    private final JLabel traffic = new JLabel(Strings.get("trafficString"), SwingConstants.CENTER);

    StatusBar(ScannerState state) {
        super(new BorderLayout(8, 0));
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        traffic.setOpaque(true);
        traffic.setBorder(BorderFactory.createEmptyBorder(1, 8, 1, 8));
        add(status, BorderLayout.CENTER);
        add(traffic, BorderLayout.EAST);

        state.addListener(ScannerState.STATUS, e -> status.setText(state.getStatus()));
        state.addListener(ScannerState.TRAFFIC, e -> showTraffic(state.isTraffic()));
        status.setText(state.getStatus());
        showTraffic(state.isTraffic());
    }

    private void showTraffic(boolean on) {
        if (on) {
            traffic.setBackground(TRAFFIC_ON);
            traffic.setForeground(Color.WHITE);
        } else {
            traffic.setBackground(getBackground());
            traffic.setForeground(Color.GRAY);
        }
    }
}
