package net.sf.jscan2052.ui.main;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JTextArea;

import net.sf.jscan2052.ui.AbstractJScan2052Panel;

/**
 * MainPanel.java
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
 
public class MainPanel extends AbstractJScan2052Panel {
	
public MainPanel() {

	JTextArea bankTextArea = getBankTextArea();
	setLayout(null);
	add(getjTrunkButton(), null);
	add(getjHoldButton(), null);
	add(getjLimitButton(), null);
	add(getjScanButton(), null);
	add(getJSvcButton(), null);
	add(getJDelayButton(), null);
	add(getJManButton(), null);
	add(getJShiftButton(), null);
	add(getJSearchButton(), null);
	add(getJSkipButton(), null);
	add(getJDataButton(), null);
	add(getJSpeedButton(), null);
	add(getNewBankButton(430, 100, "1", "A", "K", 1, bankTextArea), null);
	add(getNewBankButton(470, 100, "2", "B", "L", 2, bankTextArea), null);
	add(getNewBankButton(510, 100, "3", "C", "M", 3, bankTextArea), null);
	add(getNewBankButton(430, 130, "4", "D", "N", 4, bankTextArea), null);
	add(getNewBankButton(470, 130, "5", "E", "O", 5, bankTextArea), null);
	add(getNewBankButton(510, 130, "6", "F", "P", 6, bankTextArea), null);
	add(getNewBankButton(430, 160, "7", "G", "Q", 7, bankTextArea), null);
	add(getNewBankButton(470, 160, "8", "H", "R", 8, bankTextArea), null);
	add(getNewBankButton(510, 160, "9", "I", "S", 9, bankTextArea), null);
	add(getNewBankButton(470, 190, "0", "J", "T", 10, bankTextArea), null);
	add(getJDecimalButton(), null);
	add(getJEnterButton(), null);
	add(bankTextArea, null);

	getDevice().setCurrentlyScanning(true);
}

private JTextArea getBankTextArea() {
	JTextArea bankText = new JTextArea();
	bankText = new JTextArea(null, "BANK 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20", 1, 55);
	bankText.setEditable(false);
	bankText.setFont(getLargeRegularFont());
	bankText.setBounds(new Rectangle(15, 15, 300, 15));
	return bankText;
}

private JButton getJDelayButton() {
	JButton jDelayButton = getNewStandardButton(215, 185, getJScan2052Property("delayString"));
	jDelayButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println(stringResbundle.getString("delayString"));
				getDevice().sendDelayCommand();
	      }
	    });
	return jDelayButton;
}

/**
 * This method initializes jManButton	
 * 	
 * @return javax.swing.JButton	
 */
private JButton getJManButton() {
	JButton jManButton = getNewStandardButton(280, 150, getJScan2052Property("manualString"));
	jManButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println(stringResbundle.getString("manualString"));
				getDevice().sendManualCommand();
				getDevice().setCurrentlyScanning(false);
	      }
	    });
	return jManButton;
}

/**
 * This method initializes jShiftButton	
 * 	
 * @return javax.swing.JButton	
 */
private JButton getJShiftButton() {
	JButton jShiftButton = getNewStandardButton(280, 185, getJScan2052Property("shiftString"));
	jShiftButton.addActionListener(new ShiftButtonAction(jShiftButton));
	return jShiftButton;
}

/**
 * This method initializes jSearchButton	
 * 	
 * @return javax.swing.JButton	
 */
private JButton getJSearchButton() {
	JButton jSearchButton = getNewStandardButton(150, 150, getJScan2052Property("searchString"));
	jSearchButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println(stringResbundle.getString("searchString"));
				getDevice().sendSearchCommand();
	      }
	    });
	return jSearchButton;
}

/**
 * This method initializes jSkipButton	
 * 	
 * @return javax.swing.JButton	
 */
private JButton getJSkipButton() {
	JButton jSkipButton = getNewStandardButton(150, 185, getJScan2052Property("skipString"));
	jSkipButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println(stringResbundle.getString("skipString"));
				getDevice().sendSkipCommand();
	      }
	    });
	return jSkipButton;
}

/**
 * This method initializes jDataButton	
 * 	
 * @return javax.swing.JButton	
 */
private JButton getJDataButton() {
	JButton jDataButton = getNewStandardButton(85, 185, getJScan2052Property("dataString"));
	jDataButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println(stringResbundle.getString("dataString"));
				getDevice().sendDataCommand();
	      }
	    });
	return jDataButton;
}

private JButton getJSpeedButton() {
	JButton jSpeedButton = getNewStandardButton(85, 150, getJScan2052Property("speedString"));
	jSpeedButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println(stringResbundle.getString("speedString"));
				getDevice().sendSpeedCommand();
	      }
	    });
	return jSpeedButton;
}

/**
 * This method initializes jButton	
 * 	
 * @return javax.swing.JButton	
 */
private JButton getjScanButton() {
	JButton jScanButton = getNewLargeButton(345, 180, getJScan2052Property("scanString"));
	jScanButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
	    	  	//System.out.println(stringResbundle.getString("scanString") + " On");
				getDevice().sendScanCommand();
				getDevice().setCurrentlyScanning(true);
	      }
		});
	return jScanButton;
}

private JButton getjLimitButton() {
	JButton jLimitButton = getNewLargeButton(10, 180, getJScan2052Property("limitString"));
	jLimitButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
	    	  	//System.out.println(stringResbundle.getString("limitString"));
				getDevice().sendLimitCommand();
	    	  }
		});
	return jLimitButton;
}

private JButton getjTrunkButton() {
	JButton jTrunkButton = getNewLargeButton(345, 145, getJScan2052Property("trunkString"));
	jTrunkButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println(stringResbundle.getString("trunkString"));
				getDevice().sendTrunkCommand();
	      }
	    });
	return jTrunkButton;
}

private JButton getjHoldButton() {
	JButton jHoldButton = getNewLargeButton(10, 145, getJScan2052Property("holdString"));
	jHoldButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println(getJScan2025Property("holdString"));
				getDevice().sendHoldCommand();
	      }
	});
	return jHoldButton;
}

/**
 * This method initializes jSvcButton	
 * 	
 * @return javax.swing.JButton	
 */
private JButton getJSvcButton() {
		JButton jSvcButton = getNewStandardButton(215, 150, getJScan2052Property("svcString"));
		jSvcButton.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e) {
					getTrafficMonitor().monitorOff();
					getTrafficLabel().setBackground(Color.white);
					getTrafficMonitor().setSearchFlag(false);
					//System.out.println(getJScan2025Property("svcString"));
					getDevice().sendSvcCommand();
			}
		});
	return jSvcButton;
}

private JButton getNewBankButton(int xPos, int yPos, String label, String unshiftedScanBank, String shiftedScanBank, int channel, JTextArea aTextArea) {
	JButton jbutton = getNewSmallButton(xPos, yPos, label);
	jbutton.addActionListener(new BankButtonAction(unshiftedScanBank, shiftedScanBank, label, channel, aTextArea));
	return jbutton;
}

private JButton getJEnterButton() {
	JButton jEnterButton = getNewSmallButton(510, 190, "E");
	jEnterButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println("E");
				getDevice().sendEnterCommand();
	      }
		});
	return jEnterButton;
}

private JButton getJDecimalButton() {
	JButton jDecimalButton = getNewSmallButton(430, 190, ".");
	jDecimalButton.addActionListener(new ActionListener() {
	      public void actionPerformed(ActionEvent e) {
				getTrafficMonitor().monitorOff();
				getTrafficLabel().setBackground(Color.white);
				getTrafficMonitor().setSearchFlag(false);
				//System.out.println(".");
				getDevice().sendDecimalCommand();
	      }
		});
	return jDecimalButton;
}

private class ShiftButtonAction implements ActionListener {
	
	private Color initialColor = null;
	private JButton jShiftButton = null;

	public ShiftButtonAction(JButton aJButton) {
		// Capture the initial button color, so that when we color it for "shifted"
		// we know what color to set it back to when it is "unshifted". The initial color varies
		// between looks and feels.
		this.initialColor = aJButton.getBackground();
		this.jShiftButton = aJButton;
	}
	
	public void actionPerformed(ActionEvent actionEvent) {
		getTrafficMonitor().monitorOff();
		getTrafficLabel().setBackground(Color.white);
		getTrafficMonitor().setSearchFlag(false);
		if (getDevice().isCurrentlyScanning()) {
			if (getDevice().isCurrentlyShifted()) {
				getDevice().setCurrentlyShifted(false);
				this.jShiftButton.setBackground(initialColor);
				this.jShiftButton.setContentAreaFilled(false);
				this.jShiftButton.setOpaque(true);
			} else {
				getDevice().setCurrentlyShifted(true);
				//jShiftButton.setBackground(Color.red);
				this.jShiftButton.setContentAreaFilled(false);
				this.jShiftButton.setOpaque(true);
			}
		} else {
			//System.out.println(stringResbundle.getString("shiftString"));
			getDevice().sendShiftCommand();
		}
	}
}

private class BankButtonAction implements ActionListener {
	
	private String unshiftedScanBank = null;
	private String shiftedScanBank   = null;
	private String channelString	 = null;
	private int    channel;
	private JTextArea bankText		 = null;
	
	public BankButtonAction(String unshiftedScanBank, String shiftedScanBank, String channelString, int channel, JTextArea textArea) {
		this.unshiftedScanBank = unshiftedScanBank;
		this.shiftedScanBank   = shiftedScanBank;
		this.channelString     = channelString;
		this.channel           = channel;
		this.bankText		   = textArea;
	}
	
	public void actionPerformed(ActionEvent actionEvent) {
		getTrafficMonitor().monitorOff();
		getTrafficLabel().setBackground(Color.white);
		getTrafficMonitor().setSearchFlag(false);
		if (getDevice().isCurrentlyScanning()) {
			String scanBanks;
			if (getDevice().isCurrentlyShifted()) {
				scanBanks = getDevice().toggleScanBank(this.shiftedScanBank);
				toggleBankText(this.channel + 10, getDevice().getScanBankHashTable().get(this.shiftedScanBank).toString());
			} else {
				scanBanks = getDevice().toggleScanBank(this.unshiftedScanBank);
				toggleBankText(this.channel, getDevice().getScanBankHashTable().get(this.unshiftedScanBank).toString());
			}
			getDevice().sendStringToDevice(getJScan2052Property("scanBankCommand") + " " + scanBanks);
		} else {
			getDevice().sendStringToDevice(getJScan2052Property("channelCommand") + " " + this.channelString);
		}
	}
	
	public void toggleBankText(int channelNum, String currentState) {
			switch (channelNum) {
				case 1:
					if (currentState.equals("1")) {
						bankText.replaceRange("1", 5, 6);
					} else {
						bankText.replaceRange(" ", 5, 6);
					}
					break;
				case 2:
					if (currentState.equals("1")) {
						bankText.replaceRange("2", 7, 8);
					} else {
						bankText.replaceRange(" ", 7, 8);
					}
					break;
				case 3:
					if (currentState.equals("1")) {
						bankText.replaceRange("3", 9, 10);
					} else {
						bankText.replaceRange(" ", 9, 10);
					}
					break;
				case 4:
					if (currentState.equals("1")) {
						bankText.replaceRange("4", 11, 12);
					} else {
						bankText.replaceRange(" ", 11, 12);
					}
					break;
				case 5:
					if (currentState.equals("1")) {
						bankText.replaceRange("5", 13, 14);
					} else {
						bankText.replaceRange(" ", 13, 14);
					}
					break;
				case 6:
					if (currentState.equals("1")) {
						bankText.replaceRange("6", 15, 16);
					} else {
						bankText.replaceRange(" ", 15, 16);
					}
					break;
				case 7:
					if (currentState.equals("1")) {
						bankText.replaceRange("7", 17, 18);
					} else {
						bankText.replaceRange(" ", 17, 18);
					}
					break;
				case 8:
					if (currentState.equals("1")) {
						bankText.replaceRange("8", 19, 20);
					} else {
						bankText.replaceRange(" ", 19, 20);
					}
					break;
				case 9:
					if (currentState.equals("1")) {
						bankText.replaceRange("9", 21, 22);
					} else {
						bankText.replaceRange(" ", 21, 22);
					}
					break;
				case 10:
					if (currentState.equals("1")) {
						bankText.replaceRange("10", 23, 25);
					} else {
						bankText.replaceRange("  ", 23, 25);
					}
					break;
				case 11:
					if (currentState.equals("1")) {
						bankText.replaceRange("11", 26, 28);
					} else {
						bankText.replaceRange("  ", 26, 28);
					}
					break;
				case 12:
					if (currentState.equals("1")) {
						bankText.replaceRange("12", 29, 31);
					} else {
						bankText.replaceRange("  ", 29, 31);
					}
					break;
				case 13:
					if (currentState.equals("1")) {
						bankText.replaceRange("13", 32, 34);
					} else {
						bankText.replaceRange("  ", 32, 34);
					}
					break;
				case 14:
					if (currentState.equals("1")) {
						bankText.replaceRange("14", 35, 37);
					} else {
						bankText.replaceRange("  ", 35, 37);
					}
					break;
				case 15:
					if (currentState.equals("1")) {
						bankText.replaceRange("15", 38, 40);
					} else {
						bankText.replaceRange("  ", 38, 40);
					}
					break;
				case 16:
					if (currentState.equals("1")) {
						bankText.replaceRange("16", 41, 43);
					} else {
						bankText.replaceRange("  ", 41, 43);
					}
					break;
				case 17:
					if (currentState.equals("1")) {
						bankText.replaceRange("17", 44, 46);
					} else {
						bankText.replaceRange("  ", 44, 46);
					}
					break;
				case 18:
					if (currentState.equals("1")) {
						bankText.replaceRange("18", 47, 49);
					} else {
						bankText.replaceRange("  ", 47, 49);
					}
					break;
				case 19:
					if (currentState.equals("1")) {
						bankText.replaceRange("19", 50, 52);
					} else {
						bankText.replaceRange("  ", 50, 52);
					}
					break;
				case 20:
					if (currentState.equals("1")) {
						bankText.replaceRange("20", 53, 55);
					} else {
						bankText.replaceRange("  ", 53, 55);
					}
					break;
			}
	}
}

}