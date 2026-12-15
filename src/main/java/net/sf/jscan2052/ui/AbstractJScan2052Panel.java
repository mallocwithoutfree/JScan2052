package net.sf.jscan2052.ui;

import java.awt.Font;
import java.awt.Rectangle;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import net.sf.jscan2052.model.ModelService;
import net.sf.jscan2052.model.scan2052.Device2052;
import net.sf.jscan2052.model.scan2052.TrafficMonitor;

public abstract class AbstractJScan2052Panel extends JPanel {

	private Font smallRegularFont = new Font("Verdana", Font.PLAIN, 8);
	private Font largeRegularFont = new Font("Verdana", Font.PLAIN, 10);


public Device2052 getDevice() {
	return ModelService.SINGLETON.getDevice2052();
}

public String getJScan2052Property(String aPropertyString) {
	return ModelService.SINGLETON.getJScan2052Properties().getString(aPropertyString);
}

public String getSerialPortProperty(String aPropertyString) {
	return ModelService.SINGLETON.getSerialPortProperties().getString(aPropertyString);
}

protected JButton getNewSmallButton(int xPos, int yPos, String label) {
	JButton jButton = new JButton();
	jButton.setFont(getSmallRegularFont());
	jButton.setText(label);
	jButton.setBounds(new Rectangle(xPos, yPos, 35, 25));
	return jButton;
}

protected JButton getNewStandardButton(int xPos, int yPos, String label) {
	JButton jButton = new JButton();
	jButton.setFont(getSmallRegularFont());
	jButton.setText(label);
	jButton.setBounds(new Rectangle(xPos, yPos, 65, 25));
	return jButton;
}

protected JButton getNewLargeButton(int xPos, int yPos, String label) {
	JButton jButton = new JButton();
	jButton.setFont(getLargeRegularFont());
	jButton.setText(label);
	jButton.setBounds(new Rectangle(xPos, yPos, 75, 35));
	return jButton;
}

protected Font getLargeRegularFont() {
	return this.largeRegularFont;
}

protected Font getSmallRegularFont() {
	return this.smallRegularFont;
}

protected JTextArea getTrafficLabel() {
	return UiManager.SINGLETON.getTrafficLabel();
}

protected JTextArea getPrintArea() {
	return UiManager.SINGLETON.getPrintArea();
}

protected TrafficMonitor getTrafficMonitor() {
	return ModelService.SINGLETON.getTrafficMonitor();
}

}