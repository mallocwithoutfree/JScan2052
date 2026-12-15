package net.sf.jscan2052.ui.main;
import java.awt.Color;
import java.awt.Container;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerModel;
import javax.swing.SpinnerNumberModel;

import net.sf.jscan2052.ui.AbstractJScan2052Panel;

/**
 * FreqPanel.java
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

public class FreqPanel extends AbstractJScan2052Panel {

	private JButton downSearchButton = null;
	private JButton upSearchButton = null;
	private JButton monitorButton = null;
	private JButton monitorOffButton = null;
	private JButton stopSearchButton = null;
	private JSpinner lowerLimitSpinner = null;
	private JSpinner upperLimitSpinner = null;
	private JScrollPane jScrollPane = null;

public FreqPanel() {
	setLayout(null);
	add(getLowerLimitSpinner(this));
	add(getUpperLimitSpinner(this));
	add(getUpSearchButton());
	add(getDownSearchButton());
	add(getTrafficLabel(), null);
	add(getJScrollPane(), null);
	add(getMonitorButton(), null);
	add(getMonitorOffButton(), null);
	add(getStopSearchButton(), null);
}

public JButton getDownSearchButton() {
	if (downSearchButton == null) {
			downSearchButton = new JButton("Search Down");
			downSearchButton.setFont(getSmallRegularFont());
			downSearchButton.setBounds(new Rectangle(205, 88, 75, 35));
			
			downSearchButton.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					String lowStr=lowerLimitSpinner.getValue().toString();
					int lowerLimit=Integer.valueOf(lowStr).intValue();
					String upStr=upperLimitSpinner.getValue().toString();
					int upperLimit=Integer.valueOf(upStr).intValue();
					
					String padStr = "0000";
					String spL = padStr + lowStr;
					String spU = padStr + upStr;
					boolean limitError = false;
					
					lowStr = spL.substring(spL.length() - 4, spL.length());
					upStr = spU.substring(spU.length() - 4, spU.length());

					getTrafficMonitor().monitorOff();
					getTrafficLabel().setBackground(Color.white);
					getDevice().setSquelchMonitorOff();
					if (lowerLimit < upperLimit) {
						getDevice().sendStringToDevice(getJScan2052Property("channelStatusCommand") + "999");
						String returnString = getDevice().sendStringToDevice("LL" + lowStr + "0000");
						if (returnString.matches("ERR")) {
							JOptionPane.showMessageDialog(null, "Error in lower limit.\nCheck to make sure you haven't entered a frequency that the scanner is legally incapable of listening on.");
							limitError = true;
						}						

						returnString = getDevice().sendStringToDevice("LU" + upStr + "0000");
						if (returnString.matches("ERR")) {
							JOptionPane.showMessageDialog(null, "Error in upper limit.\nCheck to make sure you haven't entered a frequency that the scanner is legally incapable of listening on.");
							limitError = true;
						}

						if (limitError == false) {
							getDevice().sendSearchCommand();
							getDevice().sendLimitCommand();
							getDevice().sendSearchCommand();
							
							getDevice().setSquelchMonitorOn();
							getTrafficMonitor().setSearchFlag(true);
							getTrafficMonitor().monitorOn();
							monitorButton.setEnabled(false);
							monitorOffButton.setEnabled(false);
							stopSearchButton.setEnabled(true);
						}
					}
				}
			});
	}
	return downSearchButton;
}

public JButton getUpSearchButton() {
	if (upSearchButton == null) {
			upSearchButton = new JButton("Search Up");
			upSearchButton.setFont(getSmallRegularFont());
			upSearchButton.setBounds(new Rectangle(205, 33, 75, 35));
			
			upSearchButton.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					String lowStr=lowerLimitSpinner.getValue().toString();
					int lowerLimit=Integer.valueOf(lowStr).intValue();
					String upStr=upperLimitSpinner.getValue().toString();
					int upperLimit=Integer.valueOf(upStr).intValue();
					
					String padStr = "0000";
					String spL = padStr + lowStr;
					String spU = padStr + upStr;
					boolean limitError = false;
					
					lowStr = spL.substring(spL.length() - 4, spL.length());
					upStr = spU.substring(spU.length() - 4, spU.length());

					getTrafficMonitor().monitorOff();
					getTrafficLabel().setBackground(Color.white);
					getDevice().setSquelchMonitorOff();
					if (lowerLimit < upperLimit) {
						getDevice().sendStringToDevice(getJScan2052Property("channelStatusCommand") + "999");

						String returnString = getDevice().sendStringToDevice("LL" + lowStr + "0000");
						if (returnString.matches("ERR")) {
							JOptionPane.showMessageDialog(null, "Error in lower limit.\nCheck to make sure you haven't entered a frequency that the scanner is legally incapable of listening on.");
							limitError = true;
						}						
						
						returnString = getDevice().sendStringToDevice("LU" + upStr + "0000");
						if (returnString.matches("ERR")) {
							JOptionPane.showMessageDialog(null, "Error in upper limit.\nCheck to make sure you haven't entered a frequency that the scanner is legally incapable of listening on.");
							limitError = true;
						}

						if (limitError == false) {
							getDevice().sendSearchCommand();
							getDevice().sendHoldCommand();
							getDevice().sendSearchCommand();
						
							getDevice().setSquelchMonitorOn();
							getTrafficMonitor().setSearchFlag(true);
							getTrafficMonitor().monitorOn();
							monitorButton.setEnabled(false);
							monitorOffButton.setEnabled(false);
							stopSearchButton.setEnabled(true);
						}
					}
				}
			});
	}
	return upSearchButton;
}

public JButton getStopSearchButton() {
	if (stopSearchButton == null) {
			stopSearchButton = new JButton("Stop Search");
			stopSearchButton.setFont(getSmallRegularFont());
			stopSearchButton.setBounds(new Rectangle(300, 63, 80, 35));
			stopSearchButton.setEnabled(false);
			stopSearchButton.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					getTrafficMonitor().monitorOff();
					getTrafficLabel().setBackground(Color.white);
					getDevice().setSquelchMonitorOff();
					getDevice().sendManualCommand();
					getTrafficMonitor().setSearchFlag(false);
					monitorButton.setEnabled(true);
				}
			});
	}
	return stopSearchButton;
}

public JSpinner getLowerLimitSpinner (Container c) {
	if (lowerLimitSpinner == null) {
		// Create a number spinner that only handles values in the range [0,100]
		int min = 29;
		int max = 1300;
		int step = 10;
		int initValue = 430;
		
		SpinnerModel model = new SpinnerNumberModel(initValue, min, max, step);
		lowerLimitSpinner = new JSpinner(model);
		JLabel l = new JLabel("Lower Search Limit (MHz)");
		l.setBounds(new Rectangle(15, 70, 165, 25));
		l.setLabelFor(lowerLimitSpinner);

		c.add(l);
		lowerLimitSpinner.setBounds(new Rectangle(15, 95, 175, 25));
		c.add(lowerLimitSpinner);
	}
	return lowerLimitSpinner;
	// SCANNER COMMAND FOR UPPER LIMIT SCAN IS LL########
}

public JSpinner getUpperLimitSpinner (Container c) {
	if (upperLimitSpinner == null) {
		// Create a number spinner that only handles values in the range [0,100]
		int min = 29;
		int max = 1300;
		int step = 10;
		int initValue = 470;
		
		SpinnerModel model = new SpinnerNumberModel(initValue, min, max, step);
		upperLimitSpinner = new JSpinner(model);
		JLabel l = new JLabel("Upper Search Limit (MHz)");
		l.setBounds(new Rectangle(15, 0, 165, 55));
		l.setLabelFor(upperLimitSpinner);

		c.add(l);
		upperLimitSpinner.setBounds(new Rectangle(15, 40, 175, 25));
		c.add(upperLimitSpinner);
	}
	return upperLimitSpinner;
	// SCANNER COMMAND FOR UPPER LIMIT SCAN IS LU########
}

private JButton getMonitorButton() {
	if (monitorButton == null) {
		monitorButton = new JButton();
		monitorButton.setFont(getSmallRegularFont());
		monitorButton.setText("Monitor On");
		monitorButton.setBounds(new Rectangle(300, 150, 75, 25));
		monitorButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				upSearchButton.setEnabled(false);
				downSearchButton.setEnabled(false);
				monitorOffButton.setEnabled(true);
				monitorButton.setEnabled(false);
				getDevice().setSquelchMonitorOn();
				getTrafficMonitor().monitorOn();
				getTrafficMonitor().setSearchFlag(false);
			}
		});
	}
	return monitorButton;
}

private JButton getMonitorOffButton() {
	if (monitorOffButton == null) {
		monitorOffButton = new JButton();
		monitorOffButton.setFont(getSmallRegularFont());
		monitorOffButton.setText("Monitor Off");
		monitorOffButton.setEnabled(false);
		monitorOffButton.setBounds(new Rectangle(380, 150, 75, 25));
		monitorOffButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				getTrafficLabel().setBackground(Color.white);
				upSearchButton.setEnabled(true);
				downSearchButton.setEnabled(true);
				monitorOffButton.setEnabled(false);
				monitorButton.setEnabled(true);
				getTrafficMonitor().monitorOff();
				getTrafficMonitor().setSearchFlag(false);
				getDevice().setSquelchMonitorOff();
			}
		});
	}
	return monitorOffButton;
}

public JScrollPane getJScrollPane() {
	if (jScrollPane == null) {
		jScrollPane = new JScrollPane(getPrintArea());
		jScrollPane.setBounds(new Rectangle(15, 180, 520, 270));
	}
	return jScrollPane;
}

}