/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.ui.main;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;

import net.sf.jscan2052.controller.ScannerController;
import net.sf.jscan2052.controller.ScannerController.SearchDirection;
import net.sf.jscan2052.model.ActivityLog;
import net.sf.jscan2052.model.MonitorMode;
import net.sf.jscan2052.model.ScannerState;
import net.sf.jscan2052.ui.Strings;

/**
 * Limit search with hit logging, and transmission monitoring. Both write to
 * the activity log shown here.
 */
final class FreqPanel extends JPanel {

    /** PRO-2052 coverage, whole MHz. */
    private static final int MIN_MHZ = 29;
    private static final int MAX_MHZ = 1300;
    private static final int STEP_MHZ = 10;

    private final ScannerState state;
    private final JSpinner upper = new JSpinner(new SpinnerNumberModel(470, MIN_MHZ, MAX_MHZ, STEP_MHZ));
    private final JSpinner lower = new JSpinner(new SpinnerNumberModel(430, MIN_MHZ, MAX_MHZ, STEP_MHZ));
    private final JButton searchUp = new JButton(Strings.get("searchUpString"));
    private final JButton searchDown = new JButton(Strings.get("searchDownString"));
    private final JButton stopSearch = new JButton(Strings.get("stopSearchString"));
    private final JButton monitorOn = new JButton(Strings.get("monitorOnString"));
    private final JButton monitorOff = new JButton(Strings.get("monitorOffString"));

    FreqPanel(ScannerState state, ActivityLog log, ScannerController controller) {
        super(new BorderLayout(0, 12));
        this.state = state;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        searchUp.addActionListener(e -> controller.startSearch(SearchDirection.UP, mhz(lower), mhz(upper)));
        searchDown.addActionListener(e -> controller.startSearch(SearchDirection.DOWN, mhz(lower), mhz(upper)));
        stopSearch.addActionListener(e -> controller.stopSearch());
        monitorOn.addActionListener(e -> controller.startMonitor());
        monitorOff.addActionListener(e -> controller.stopMonitor());

        add(controls(), BorderLayout.NORTH);
        add(logView(log), BorderLayout.CENTER);

        state.addListener(e -> refresh());
        refresh();
    }

    private JPanel controls() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 0, 2, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridy = 0;
        c.gridx = 0;
        p.add(new JLabel(Strings.get("upperLimitString")), c);
        c.gridx = 1;
        p.add(upper, c);
        c.gridx = 2;
        p.add(searchUp, c);
        c.gridx = 4;
        p.add(monitorOn, c);

        c.gridy = 1;
        c.gridx = 0;
        p.add(new JLabel(Strings.get("lowerLimitString")), c);
        c.gridx = 1;
        p.add(lower, c);
        c.gridx = 2;
        p.add(searchDown, c);
        c.gridx = 3;
        p.add(stopSearch, c);
        c.gridx = 4;
        p.add(monitorOff, c);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(p, BorderLayout.WEST);
        return wrapper;
    }

    private static JScrollPane logView(ActivityLog log) {
        JTextArea area = new JTextArea(16, 60);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, area.getFont().getSize()));
        for (String entry : log.entries()) {
            area.append(entry + "\n");
        }
        log.addListener(entry -> {
            area.append(entry + "\n");
            area.setCaretPosition(area.getDocument().getLength());
        });
        return new JScrollPane(area);
    }

    private static int mhz(JSpinner spinner) {
        return ((Number) spinner.getValue()).intValue();
    }

    private void refresh() {
        boolean ready = state.isConnected() && !state.isBusy();
        MonitorMode mode = state.getMonitorMode();
        searchUp.setEnabled(ready && mode == MonitorMode.OFF);
        searchDown.setEnabled(ready && mode == MonitorMode.OFF);
        monitorOn.setEnabled(ready && mode == MonitorMode.OFF);
        stopSearch.setEnabled(ready && mode == MonitorMode.SEARCH);
        monitorOff.setEnabled(ready && mode == MonitorMode.MONITOR);
    }
}
