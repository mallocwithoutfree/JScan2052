package net.sf.jscan2052.ui.main;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import net.sf.jscan2052.ui.AbstractJScan2052Panel;

/**
 * BackupPanel.java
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

public class BackupPanel extends AbstractJScan2052Panel	{
	
	private JButton backupButton = null;
	private JButton restoreButton = null;
	private Font smallRegularFont = new Font("Verdana", Font.PLAIN, 8);
	private String outStr = null;
	private JTextArea jPrintArea = null;
	private JScrollPane jScrollPane = null;
	private int x = 0;
	private String prtStr = "";
	private JProgressBar progressBar = null;
	private BackupRunnable br = new BackupRunnable();
	private RestoreRunnable rr = new RestoreRunnable();
	private String strPattern = "C\\d{3}\\s*F\\d{8}.*";
	
public BackupPanel() {
	setLayout(null);
	add(getBackupButton(), null);
	add(getRestoreButton(), null);
	add(getJScrollPane(), null);
	add(getJProgressBar(), null);
}

private JProgressBar getJProgressBar() {
	if (progressBar == null) {
		progressBar = new JProgressBar(0, 1000);
		progressBar.setBounds(new Rectangle(200, 420, 130, 35));
	}
	return progressBar;
}

private JTextArea getJPrintArea() {
	if (jPrintArea == null) {
		jPrintArea = new JTextArea();
		jPrintArea.setBounds(new Rectangle(15, 100, 520, 270));
	}
	return jPrintArea;
}

private JScrollPane getJScrollPane() {
	if (jScrollPane == null) {
		jScrollPane = new JScrollPane(getJPrintArea());
		jScrollPane.setBounds(new Rectangle(15, 100, 520, 270));
	}
	return jScrollPane;
}

private JButton getBackupButton() {
	if (backupButton == null) {
		backupButton = new JButton("Backup");
		backupButton.setFont(smallRegularFont);
		backupButton.setBounds(new Rectangle(185, 60, 80, 35));
		backupButton.setEnabled(true);
		backupButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				getBackupButton().setEnabled(false);
				getRestoreButton().setEnabled(false);
				Thread backupThread = new Thread(br, "backupThread");
				backupThread.start();
			}
		});
	}
	return backupButton;
}

private JButton getRestoreButton() {
	if (restoreButton == null) {
		restoreButton = new JButton("Restore");
		restoreButton.setFont(smallRegularFont);
		restoreButton.setBounds(new Rectangle(285, 60, 80, 35));
		restoreButton.setEnabled(true);
		restoreButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				getBackupButton().setEnabled(false);
				getRestoreButton().setEnabled(false);
				Thread restoreThread = new Thread(rr, "restoreThread");
				restoreThread.start();
			}
		});
	}
	return restoreButton;
}


class BackupRunnable extends JComponent implements Runnable {

	public BackupRunnable() {
	}

	public void run() {
		runBackup();
	}

	public void runBackup() {
		prtStr = "";
		BufferedWriter bfwOut = null;

		getTrafficMonitor().monitorOff();
		getDevice().setSquelchMonitorOff();

		BackupFileChooser bfc = new BackupFileChooser();
		File outputFile = bfc.getFile();
		jPrintArea.setText("");			
		jPrintArea.setCaretPosition(jPrintArea.getDocument().getLength());

		if (outputFile != null) {
			try {
				bfwOut = new BufferedWriter(new FileWriter(outputFile));
			} catch (IOException iex) {}
			progressBar.setMaximum(1000);
			for (x=0; x < 1000; x++) {
				try {
					progressBar.setValue(x);
					progressBar.setStringPainted(true);
					if (x < 10) {
						outStr = "00" + new Integer(x).toString();
					} else if ((x < 100) && ( x > 9)) {
						outStr = "0" + new Integer(x).toString();							
					} else { // ((x > 100) && (x < 1000))
						outStr = new Integer(x).toString();
					}
					String prtStr = getDevice().sendStringToDevice("PM" + outStr);
					if (prtStr.matches("C\\d{3}\\s+F00000000.*")) {
						jPrintArea.append("Channel " + prtStr.substring(1,4) + " is empty\n");
						jPrintArea.setCaretPosition(jPrintArea.getDocument().getLength());
					} else {
						jPrintArea.append(prtStr + "\n");
						jPrintArea.setCaretPosition(jPrintArea.getDocument().getLength());

						bfwOut.write(prtStr);
						bfwOut.newLine();
						bfwOut.flush();
					}
				} catch	(IOException ioe) {
					System.err.println("Failed to save backup file...");
					ioe.printStackTrace();
				}
				repaint();
			}
			
			progressBar.setMaximum(50);
			for (x=0; x <= 50; x++) {
				try {
					progressBar.setValue(x);
					if (x < 10) {
						outStr = "0" + new Integer(x).toString();
					} else {
						outStr = new Integer(x).toString();
					}
					String prtStr = getDevice().sendStringToDevice("SS" + outStr);
					if (prtStr.matches("SS\\d{8}")) {
						jPrintArea.append(prtStr + "\n");
						jPrintArea.setCaretPosition(jPrintArea.getDocument().getLength());

						bfwOut.write(prtStr);
						bfwOut.newLine();
						bfwOut.flush();
					}
					repaint();
				} catch (IOException ioe) {
					System.err.println("Failed to save backup file...");
					ioe.printStackTrace();
				}
			}

			progressBar.setMaximum(9);
			char[] alphaChars = new String("ABCDEFGHIJ").toCharArray();
			
			for (x=0; x<=9; x++) {
				try {
					progressBar.setValue(x);
					String prtStr = getDevice().sendStringToDevice("PC " + alphaChars[x]);
					jPrintArea.append(prtStr + "\n");
					jPrintArea.setCaretPosition(jPrintArea.getDocument().getLength());

					bfwOut.write(prtStr);
					bfwOut.newLine();
					bfwOut.flush();
					repaint();
				} catch (IOException ioe) {
					System.err.println("Failed to save backup file...");
					ioe.printStackTrace();
				}
			}

			try {
				bfwOut.close();
			} catch (IOException ioex) {}
			JOptionPane.showMessageDialog(null, "Backup Complete!");
		}
		getBackupButton().setEnabled(true);
		getRestoreButton().setEnabled(true);
	}
}

class RestoreRunnable extends JComponent implements Runnable {

	public RestoreRunnable() {
	}

	public void run() {
		runBackup();
	}
	
	private int count(String fileName) { 
		int numLines = 0;
		try {
			BufferedReader in = new BufferedReader(new FileReader(fileName));
			while(in.readLine() != null) {
				numLines++;
			}
			in.close();
			return numLines;
		} catch (IOException e) {
			return 0;
		}
	}

	public void runBackup() {
		prtStr = "";
		BufferedReader bfwIn = null;

		getTrafficMonitor().monitorOff();
		getDevice().setSquelchMonitorOff();

		RestoreFileChooser rfc = new RestoreFileChooser();
		File inputFile = rfc.getFile();
		jPrintArea.setText("");
		jPrintArea.setCaretPosition(jPrintArea.getDocument().getLength());

		if (inputFile != null) {
			int lineCount = count(inputFile.toString());
			progressBar.setMaximum(lineCount);
			try {
				bfwIn = new BufferedReader(new FileReader(inputFile));
			} catch (IOException iex) {}
			for (x=1; x <= lineCount; x++) {
				try {
					progressBar.setValue(x);
					progressBar.setStringPainted(true);
					if (x < 10) {
						outStr = "00" + new Integer(x).toString();
					} else if ((x < 100) && ( x > 9)) {
						outStr = "0" + new Integer(x).toString();							
					} else { // ((x > 100) && (x < 1000))
						outStr = new Integer(x).toString();
					}

					prtStr = bfwIn.readLine();
					// Here we need to write the config to the scanner
					// and ensure that each line is confirmed by the scanner.
				    // Check for channel and freq in the returned string

					// Find all the matches.
					if (prtStr.matches(strPattern)) {
						getJPrintArea().append(prtStr + "...");
						getJPrintArea().setCaretPosition(jPrintArea.getDocument().getLength());
						String retStr = getDevice().sendStringToDevice("PM" + prtStr.substring(1,4) + " " + prtStr.substring(6,14));
						if (retStr.equals(prtStr)) {
							getJPrintArea().append("success\n");
						} else {
							getJPrintArea().append("failed\n");
						}
					} else if (prtStr.matches("^SS\\d{8}")) {
						getJPrintArea().append(prtStr + "...");
						getJPrintArea().setCaretPosition(jPrintArea.getDocument().getLength());
						String retStr = getDevice().sendStringToDevice(prtStr);
						if (retStr.equals("ON")) {
							getJPrintArea().append("success\n");
						} else {
							getJPrintArea().append("failed\n");
						}
					} else if (prtStr.matches("^PC\\s+[A-J]\\d{3}")) {
						getJPrintArea().append(prtStr + "...");
						getJPrintArea().setCaretPosition(jPrintArea.getDocument().getLength());
						String retStr = getDevice().sendStringToDevice(prtStr);
						if (retStr.equals(prtStr)) {
							getJPrintArea().append("success\n");
						} else {
							getJPrintArea().append("failed\n");
						}
					}
				} catch	(IOException ioe) {
					System.err.println("Failed to open restore file...");
					ioe.printStackTrace();
				}
				repaint();
			}
			try {
				bfwIn.close();
			} catch (IOException ioex) {}
			JOptionPane.showMessageDialog(null, "Restore Complete!");
		}
		getBackupButton().setEnabled(true);
		getRestoreButton().setEnabled(true);
	}
}

}