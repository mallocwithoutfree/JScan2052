/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.ui.main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.UIManager;

import net.sf.jscan2052.controller.ScannerController;
import net.sf.jscan2052.model.ScannerState;
import net.sf.jscan2052.model.scan2052.Bank;
import net.sf.jscan2052.model.scan2052.Key;
import net.sf.jscan2052.ui.Strings;

/**
 * The scanner's front panel: bank display, function keys and keypad.
 * In scan mode the digit keys toggle banks 1-10, or 11-20 with Shift.
 */
final class MainPanel extends JPanel {

    /** Function keys in front-panel order, two rows of six. */
    private static final Key[][] FUNCTION_ROWS = {
            {Key.HOLD, Key.SPEED, Key.SEARCH, Key.SVC, Key.MANUAL, Key.TRUNK},
            {Key.LIMIT, Key.DATA, Key.SKIP, Key.DELAY, Key.SHIFT, Key.SCAN},
    };

    private final ScannerState state;
    private final ScannerController controller;
    private final List<AbstractButton> keys = new ArrayList<>();
    private final Map<Bank, JLabel> bankLabels = new EnumMap<>(Bank.class);
    private final JLabel shiftIndicator = new JLabel("SFT");
    private JToggleButton shiftButton;

    MainPanel(ScannerState state, ScannerController controller) {
        super(new BorderLayout(16, 12));
        this.state = state;
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(header(), BorderLayout.NORTH);
        add(pinnedToTop(functionKeys()), BorderLayout.CENTER);
        add(pinnedToTop(keypad()), BorderLayout.EAST);

        state.addListener(e -> refresh());
        refresh();
    }

    /** Keeps grids at their preferred height instead of stretching to fill the tab. */
    private static JPanel pinnedToTop(JPanel content) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(content, BorderLayout.NORTH);
        return holder;
    }

    private JPanel header() {
        JPanel banks = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JLabel title = new JLabel("BANK");
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        banks.add(title);
        for (Bank bank : Bank.values()) {
            JLabel label = new JLabel(Integer.toString(bank.number()));
            bankLabels.put(bank, label);
            banks.add(label);
        }
        // The scanner shows SFT on its display while shifted; so does this.
        shiftIndicator.setFont(shiftIndicator.getFont().deriveFont(Font.BOLD));
        shiftIndicator.setForeground(Color.RED);
        banks.add(shiftIndicator);

        // Faceplate text; was painted by LabelGlassPane at fixed coordinates.
        JPanel faceplate = new JPanel();
        faceplate.setLayout(new BoxLayout(faceplate, BoxLayout.Y_AXIS));
        JLabel trunking = new JLabel("DUAL TRUNKING");
        trunking.setFont(trunking.getFont().deriveFont(Font.BOLD | Font.ITALIC));
        trunking.setForeground(Color.RED);
        JLabel channels = new JLabel("1000 Channels");
        channels.setFont(channels.getFont().deriveFont(Font.BOLD, channels.getFont().getSize2D() + 2f));
        faceplate.add(trunking);
        faceplate.add(channels);

        JPanel header = new JPanel(new BorderLayout());
        header.add(banks, BorderLayout.CENTER);
        header.add(faceplate, BorderLayout.EAST);
        return header;
    }

    private JPanel functionKeys() {
        JPanel grid = new JPanel(new GridLayout(FUNCTION_ROWS.length, FUNCTION_ROWS[0].length, 4, 4));
        for (Key[] row : FUNCTION_ROWS) {
            for (Key key : row) {
                if (key == Key.SHIFT) {
                    shiftButton = new JToggleButton(Strings.get(key.labelKey()));
                    shiftButton.addActionListener(e -> {
                        controller.pressKey(Key.SHIFT);
                        // Show the model, not the click; the model updates when the press is processed.
                        shiftButton.setSelected(state.isShifted());
                    });
                    grid.add(register(shiftButton));
                } else {
                    JButton button = new JButton(Strings.get(key.labelKey()));
                    button.addActionListener(e -> controller.pressKey(key));
                    grid.add(register(button));
                }
            }
        }
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.add(grid);
        return wrapper;
    }

    private JPanel keypad() {
        JPanel pad = new JPanel(new GridLayout(4, 3, 4, 4));
        for (int digit : new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9}) {
            pad.add(digitButton(digit));
        }
        JButton decimal = new JButton(Strings.get(Key.DECIMAL.labelKey()));
        decimal.addActionListener(e -> controller.pressKey(Key.DECIMAL));
        pad.add(register(decimal));
        pad.add(digitButton(0));
        JButton enter = new JButton(Strings.get(Key.ENTER.labelKey()));
        enter.addActionListener(e -> controller.pressKey(Key.ENTER));
        pad.add(register(enter));
        return pad;
    }

    private JButton digitButton(int digit) {
        JButton button = new JButton(Integer.toString(digit));
        button.addActionListener(e -> controller.pressDigit(digit));
        return (JButton) register(button);
    }

    private AbstractButton register(AbstractButton button) {
        button.putClientProperty("JComponent.sizeVariant", "small");
        button.setFocusable(false);
        keys.add(button);
        return button;
    }

    private void refresh() {
        boolean ready = state.isConnected() && !state.isBusy();
        for (AbstractButton key : keys) {
            key.setEnabled(ready);
        }
        shiftButton.setSelected(state.isShifted());
        shiftIndicator.setVisible(state.isShifted());

        Color off = UIManager.getColor("Label.disabledForeground");
        if (off == null) {
            off = Color.LIGHT_GRAY;
        }
        Color on = UIManager.getColor("Label.foreground");
        for (Map.Entry<Bank, JLabel> entry : bankLabels.entrySet()) {
            boolean active = state.getActiveBanks().contains(entry.getKey());
            JLabel label = entry.getValue();
            label.setForeground(active ? on : off);
            label.setFont(label.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN));
        }
    }
}
