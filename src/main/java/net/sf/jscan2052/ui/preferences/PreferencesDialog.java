package net.sf.jscan2052.ui.preferences;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * PrefPane.java
 * JScan2052
 *
 * Copyright (c) 2007 mallocwithoutfree.
 * 
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA  02110-1301  USA
 */

public class PrefPane extends JFrame {
    protected JButton okButton;
    protected JLabel prefsText;

public PrefPane() {
	super();

    this.getContentPane().setLayout(new BorderLayout(10, 10));
    prefsText = new JLabel ("JScan2052 Preferences...");
    JPanel textPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    textPanel.add(prefsText);
    this.getContentPane().add (textPanel, BorderLayout.NORTH);
	
    okButton = new JButton("OK");
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    buttonPanel.add (okButton);
    okButton.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent newEvent) {
			setVisible(false);
		}	
	});
    this.getContentPane().add(buttonPanel, BorderLayout.SOUTH);
	setSize(390, 129);
	setLocation(20, 40);
}
}