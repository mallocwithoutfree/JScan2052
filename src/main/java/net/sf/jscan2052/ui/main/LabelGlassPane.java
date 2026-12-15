package net.sf.jscan2052.ui.main;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JComponent;
import javax.swing.JFrame;

//
//  LabelGlassPane.java
//  JScan2052
//
//  Graphics overlay Hack derived from Joshua Marinacci's LabelGlassPane
//  http://weblogs.java.net/blog/joshy/archive/2003/09/swing_hack_3_ov.html
//

public class LabelGlassPane extends JComponent {
	private Graphics2D g2;
	
    public LabelGlassPane(JFrame frame) {
      this.frame = frame;
    }
    public JFrame frame;
	
	// Is this called by setVisible(true) ?
    public void paint(Graphics g) {
		g2 = (Graphics2D) g;
		g2.setColor(new Color(5,5,5,255));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                           RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                           RenderingHints.VALUE_RENDER_QUALITY);
		rPaint(g2);
    }
    
	private void rPaint(Graphics2D g) {
		String sDualTrunk = new String("DUAL TRUNKING");
		String sChannels = new String("1000 Channels");
    	g.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 12));
		g.setColor(Color.red);
		g.drawString(sDualTrunk,445,75);
    	g.setFont(new Font("Arial", Font.BOLD, 14));
		g.setColor(Color.black);
		g.drawString(sChannels, 445, 90);
    }
}