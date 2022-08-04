package net.sf.jscan2052.ui.main;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import net.sf.jscan2052.model.ModelService;
import net.sf.jscan2052.ui.about.AboutBox;
import net.sf.jscan2052.ui.preferences.PrefPane;

/**
 * JScan2052.java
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

public class JScan2052 extends JFrame {

	private JTabbedPane jTabbedPane = null;
	private JPanel jMainControlPanel = null;
	private JPanel jFreqLogPanel = null;
	private JPanel jBackupPanel = null;
	private static LabelGlassPane glass = null;

	private static final int FRONT_PANEL_PANE = 0;
	private static final int FREQ_LOG_PANE = 1;
	private static final int BACKUP_PANEL_PANE = 2;
	
	protected AboutBox aboutBox;
	protected PrefPane prefs = new PrefPane();
	protected JMenu fileMenu; 
	private Container cp = null;

public JScan2052 () {
	super("");

    try {
        UIManager.setLookAndFeel(
			UIManager.getSystemLookAndFeelClassName());
			//"com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
    } catch (Exception e) { }

	JMenuBar mb = new JMenuBar();
	JMenu helpMenu = new JMenu (ModelService.SINGLETON.getJScan2052Properties().getString("helpString"));
	JMenu fileMenu = new JMenu(ModelService.SINGLETON.getJScan2052Properties().getString("fileString"));


	JMenuItem prefsItem = new JMenuItem(ModelService.SINGLETON.getJScan2052Properties().getString("prefsString"));
	prefsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_MASK));
	fileMenu.add(prefsItem);
	prefsItem.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent event) {
			preferences(event);
		}
	});
	
	JMenuItem exitItem = new JMenuItem(ModelService.SINGLETON.getJScan2052Properties().getString("exitString"));
	exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_MASK));
	fileMenu.add(exitItem);
	exitItem.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent event) {
			System.exit(0);
		}
	});

	JMenuItem aboutItem = new JMenuItem(ModelService.SINGLETON.getJScan2052Properties().getString("aboutString"));
	aboutItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_MASK));
	helpMenu.add(aboutItem);
			
	aboutItem.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent event) {
			if (aboutBox == null) {
				aboutBox = new AboutBox();
			}
			about(event);
		}
	});
	
	mb.add(fileMenu, BorderLayout.NORTH);
	mb.add(helpMenu, BorderLayout.NORTH);
	setJMenuBar(mb);

	cp = getContentPane();
	cp.add(getJTabbedPane());
	setSize(new Dimension(570, 330));
	setTitle("JScan 2052");
	
	// Start scanning and set everything to a known state
	//System.out.println(stringResbundle.getString("scanString") + " On");
	ModelService.SINGLETON.getDevice2052();
}

public void about(ActionEvent e) {
	aboutBox.setResizable(false);
	aboutBox.setVisible(true);
	aboutBox.show();
}

public void preferences(ActionEvent e) {
	prefs.setResizable(false);
	prefs.setVisible(true);
	prefs.show();
}

public void quit(ActionEvent e) {	
	System.exit(0);
}

/**
 * This method initializes jTabbedPane	
 * 	
 * @return javax.swing.JTabbedPane	
 */
private JTabbedPane getJTabbedPane() {
	if (jTabbedPane == null) {
		jTabbedPane = new JTabbedPane();
		jTabbedPane.setSize(new Dimension(570, 330));
		jTabbedPane.addTab(ModelService.SINGLETON.getJScan2052Properties().getString("mainString"), getJMainControlPanel());
		jTabbedPane.addTab(ModelService.SINGLETON.getJScan2052Properties().getString("freqLogString"), getJFreqLogPanel());
	    jTabbedPane.addTab(ModelService.SINGLETON.getJScan2052Properties().getString("backupString"), getJBackupPanel());
		jTabbedPane.addChangeListener(new ChangeListener() {
			// This method is called whenever the selected tab changes
			public void stateChanged(ChangeEvent evt) {
				JTabbedPane pane = (JTabbedPane) evt.getSource();
				// Get current tab
				int sel = pane.getSelectedIndex();
				
				switch(sel) {
					case FRONT_PANEL_PANE:
						glass.setVisible(true);
						setSize(570, 330);
						pane.setSize(570, 330);
						break;
					case FREQ_LOG_PANE:
						glass.setVisible(true);	
						setSize(570, 550);
						pane.setSize(570, 550);
						break;
					case BACKUP_PANEL_PANE:
						glass.setVisible(false);
						setSize(570, 550);
						pane.setSize(570, 550);
						break;
				} // end of switch(event.getEventType())
			}
		});
	}
	return jTabbedPane;
}

/**
 * This method initializes jMainControlPanel	
 * 	
 * @return javax.swing.JPanel	
 */
public JPanel getJMainControlPanel() {
	if (jMainControlPanel == null) {
		jMainControlPanel = new MainPanel();
	}
	return jMainControlPanel;
}

public JPanel getJFreqLogPanel() {
	if (jFreqLogPanel == null) {
		jFreqLogPanel = new FreqPanel();
	}
	return jFreqLogPanel;
}

public JPanel getJBackupPanel() {
	if (jBackupPanel == null) {
		jBackupPanel = new BackupPanel();
	}
	return jBackupPanel;
}

public static void main(String args[]) {
	JScan2052 jsmw = new JScan2052();
	glass = new LabelGlassPane(jsmw);
	jsmw.setResizable(false);
	jsmw.setGlassPane(glass);
	jsmw.setVisible(true);
	glass.setVisible(true);
}
}