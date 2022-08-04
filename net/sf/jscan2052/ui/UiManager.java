package net.sf.jscan2052.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Rectangle;

import javax.swing.JTextArea;

public class UiManager {

	public static final UiManager SINGLETON = new UiManager();

	//private Font smallRegularFont = new Font("Verdana", Font.PLAIN, 8);
	//private Font largeRegularFont = new Font("Verdana", Font.PLAIN, 10);
	//private Font smallBoldFont = new Font("Verdana", Font.BOLD, 8);
	private Font largeBoldFont = new Font("Verdana", Font.BOLD, 12);
	
	private JTextArea trafficLabel = null;
	private JTextArea printArea    = null;
	
private UiManager() {
	super();
}

public JTextArea getTrafficLabel() {
	if (this.trafficLabel == null) {
		this.trafficLabel = new JTextArea("Traffic");
		this.trafficLabel.setEditable(false);
		this.trafficLabel.setBounds(new Rectangle(215, 150, 45, 17));
		this.trafficLabel.setForeground(Color.black);
		this.trafficLabel.setBackground(Color.white);
		this.trafficLabel.setFont(getLargeBoldFont());
	}
	return this.trafficLabel;
}

public JTextArea getPrintArea() {
	if (this.printArea == null) {
		this.printArea = new JTextArea();
		this.printArea.setEditable(false);
		this.printArea.setBounds(new Rectangle(15, 180, 520, 270));
		this.printArea.setForeground(Color.black);
		this.printArea.setBackground(Color.white);
		this.printArea.setFont(getLargeBoldFont());
	}
	return this.printArea;
}

public Font getLargeBoldFont() {
	return this.largeBoldFont;
}

}