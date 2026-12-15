/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.ui.main;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.System.Logger.Level;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.WindowConstants;

import net.sf.jscan2052.controller.ScannerController;
import net.sf.jscan2052.model.ActivityLog;
import net.sf.jscan2052.model.AppSettings;
import net.sf.jscan2052.model.ScannerState;
import net.sf.jscan2052.model.scan2052.AudioPlayer;
import net.sf.jscan2052.model.scan2052.JSerialCommLink;
import net.sf.jscan2052.ui.Strings;
import net.sf.jscan2052.ui.about.AboutDialog;
import net.sf.jscan2052.ui.preferences.PreferencesDialog;

/** Main window and application entry point. Wires model, controller and views. */
public final class JScan2052 extends JFrame {

    private static final System.Logger LOG = System.getLogger(JScan2052.class.getName());
    private static final Preferences PREFS = Preferences.userNodeForPackage(JScan2052.class);
    private static final Duration RESPONSE_TIMEOUT = Duration.ofMillis(1500);
    private static final Duration SETTLE_DELAY = Duration.ofMillis(150);

    private final ExecutorService io = Executors.newSingleThreadExecutor(
            runnable -> Thread.ofPlatform().name("scanner-io").daemon(true).unstarted(runnable));
    private final ScannerController controller;
    private AppSettings settings;

    private JScan2052(AppSettings settings) {
        super(Strings.get("frameConstructor"));
        this.settings = settings;
        ScannerState state = new ScannerState();
        ActivityLog log = new ActivityLog(Clock.systemDefaultZone());
        controller = new ScannerController(state, log, io, SwingUtilities::invokeLater,
                s -> new JSerialCommLink(s.portPath(), s.baudRate()),
                RESPONSE_TIMEOUT, SETTLE_DELAY, AudioPlayer::play);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab(Strings.get("mainString"), new MainPanel(state, controller));
        tabs.addTab(Strings.get("freqLogString"), new FreqPanel(state, log, controller));
        tabs.addTab(Strings.get("backupString"), new BackupPanel(state, controller));
        getContentPane().add(tabs, BorderLayout.CENTER);
        getContentPane().add(new StatusBar(state), BorderLayout.SOUTH);
        installMenus();

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                quit();
            }
        });
        pack();
        setMinimumSize(getSize());
        setLocationByPlatform(true);
    }

    /**
     * On macOS, About, Preferences and Quit go in the application menu; other
     * platforms get them in File and Help.
     */
    private void installMenus() {
        Desktop desktop = Desktop.isDesktopSupported() ? Desktop.getDesktop() : null;
        boolean appMenu = desktop != null && desktop.isSupported(Desktop.Action.APP_PREFERENCES);
        if (appMenu) {
            desktop.setAboutHandler(e -> showAbout());
            desktop.setPreferencesHandler(e -> showPreferences());
            desktop.setQuitHandler((e, response) -> {
                quit();
                response.performQuit();
            });
            return;
        }
        int shortcut = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        JMenu file = new JMenu(Strings.get("fileString"));
        JMenuItem prefs = new JMenuItem(Strings.get("prefsString"));
        prefs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_COMMA, shortcut));
        prefs.addActionListener(e -> showPreferences());
        file.add(prefs);
        file.addSeparator();
        JMenuItem exit = new JMenuItem(Strings.get("exitString"));
        exit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, shortcut));
        exit.addActionListener(e -> quit());
        file.add(exit);

        JMenu help = new JMenu(Strings.get("helpString"));
        JMenuItem about = new JMenuItem(Strings.get("aboutString"));
        about.addActionListener(e -> showAbout());
        help.add(about);

        JMenuBar bar = new JMenuBar();
        bar.add(file);
        bar.add(help);
        setJMenuBar(bar);
    }

    private void showAbout() {
        new AboutDialog(this).setVisible(true);
    }

    private void showPreferences() {
        new PreferencesDialog(this, settings, chosen -> {
            settings = chosen;
            try {
                chosen.save(PREFS);
            } catch (BackingStoreException e) {
                LOG.log(Level.WARNING, "Could not save preferences", e);
                JOptionPane.showMessageDialog(this, "Settings apply now but could not be saved: "
                        + e.getMessage(), getTitle(), JOptionPane.WARNING_MESSAGE);
            }
            controller.connect(chosen);
        }).setVisible(true);
    }

    private void quit() {
        controller.close();
        io.shutdown();
        try {
            if (!io.awaitTermination(2, TimeUnit.SECONDS)) {
                LOG.log(Level.WARNING, "Scanner I/O did not stop within 2 s");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "JScan2052");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
                LOG.log(Level.WARNING, "System look and feel unavailable; using the default", e);
            }
            AppSettings settings = AppSettings.load(PREFS);
            JScan2052 frame = new JScan2052(settings);
            frame.setVisible(true);
            frame.controller.connect(settings);
        });
    }
}
