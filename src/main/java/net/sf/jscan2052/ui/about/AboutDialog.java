/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.ui.about;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import net.sf.jscan2052.ui.Strings;

/** Name, version, credits and licence. */
public final class AboutDialog extends JDialog {

    public AboutDialog(Frame owner) {
        super(owner, Strings.get("aboutString"), true);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBorder(BorderFactory.createEmptyBorder(16, 24, 8, 24));
        JLabel name = centered(Strings.get("frameConstructor"));
        name.setFont(name.getFont().deriveFont(Font.BOLD, name.getFont().getSize2D() + 4f));
        text.add(name);
        text.add(centered("Version " + Strings.get("appVersion")));
        text.add(Box.createVerticalStrut(12));
        text.add(centered(Strings.get("credits")));
        text.add(centered("Java " + System.getProperty("java.version")));
        text.add(Box.createVerticalStrut(12));
        text.add(centered("<html><div style='width:280px;text-align:center'>"
                + Strings.get("copyright") + "</div></html>"));

        JButton ok = new JButton("OK");
        ok.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(ok);

        getContentPane().add(text, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static JLabel centered(String text) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }
}
