package net.sf.jscan2052.model.scan2052;
//import gnu.io.SerialPort;
//import gnu.io.SerialPortEvent;
//import gnu.io.SerialPortEventListener;
import javax.comm.*;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.JTextArea;

import net.sf.jscan2052.model.ModelService;
import net.sf.jscan2052.ui.UiManager;

/**
 * trafficMonitor.java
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
 
 // This should probably be a static class, since there can only be one event listener at a time.

public class TrafficMonitor implements SerialPortEventListener {

	private static  String result;
	private static  boolean blnCurrentlySearching = false;
	private static  Calendar currentTime=Calendar.getInstance();
    private static Date currentDate1 = null;
	private static ResourceBundle stringResbundle = ResourceBundle.getBundle ("JScan2052Strings", Locale.getDefault());
	private String strPattern = "C\\d{3}\\s*F\\d{8}.*";
	
public void setSearchFlag(boolean srchFlag) {
		blnCurrentlySearching = srchFlag;
}

public void monitorOn() {
	SerialPort serialPort = ModelService.SINGLETON.getSerialPort().getSerialPort();
	try {
		serialPort.addEventListener(this);
		serialPort.notifyOnDataAvailable(true);
		//System.out.println("Added event listener");
	} catch	(Exception e) {
		System.err.println("Error setting event listener");
		System.err.println(e.toString());
	}
}

public void monitorOff() {
	SerialPort serialPort = ModelService.SINGLETON.getSerialPort().getSerialPort();
	try {
		serialPort.removeEventListener();
		blnCurrentlySearching = false;
		//System.out.println("Removed event listener");
	} catch	(Exception e) {
		System.err.println("Error removing event listener");
		System.err.println(e.toString());
	}
}

public void serialEvent(SerialPortEvent event) {
	SerialPort lSerialPort = (SerialPort)event.getSource();
	switch(event.getEventType()) {
		case SerialPortEvent.OE:
		case SerialPortEvent.BI:
		case SerialPortEvent.FE:
		case SerialPortEvent.PE:
		case SerialPortEvent.CD:
		case SerialPortEvent.CTS:
		case SerialPortEvent.DSR:
		case SerialPortEvent.RI:
		case SerialPortEvent.OUTPUT_BUFFER_EMPTY:
			//System.out.println("Output buffer empty");
			break;
		case SerialPortEvent.DATA_AVAILABLE:
			try {
				BufferedReader bufRead = new BufferedReader(new InputStreamReader(lSerialPort.getInputStream()));
				while (lSerialPort.getInputStream().available() != 0) {
					result = bufRead.readLine();
					if (result.equals("+")) {
						currentDate1 = currentTime.getTime();
						getTrafficLabel().setBackground(Color.red);
						Thread.sleep(150);
						
						if (blnCurrentlySearching == true) {
							ModelService.SINGLETON.getSerialPort().sendTextToPort("KEY04");
							bufRead.readLine();
							ModelService.SINGLETON.getSerialPort().sendTextToPort("MA" + stringResbundle.getString("emptyChannel"));
							String tmpStr = bufRead.readLine();
							if (tmpStr.matches(strPattern)) {
								getPrintArea().append("Found active frequency: " + tmpStr.substring(6,10) + "." + tmpStr.substring(10,15) + " MHz\n");
							}
							ModelService.SINGLETON.getSerialPort().sendTextToPort("PM" + stringResbundle.getString("emptyChannel") + " 00000000");
							bufRead.readLine();
							ModelService.SINGLETON.getSerialPort().sendTextToPort("KEY09");
							bufRead.readLine();
							getPrintArea().setCaretPosition(getPrintArea().getDocument().getLength());
 						} else {
							ModelService.SINGLETON.getSerialPort().sendTextToPort("MA");
							String tmpStr = bufRead.readLine();
							getPrintArea().append("Channel " + tmpStr.substring(1,4) + ", Frequency " + tmpStr.substring(6,10) + "." + tmpStr.substring(10,15) + " MHz\n");
							getPrintArea().setCaretPosition(getPrintArea().getDocument().getLength());
						}
					} else if (result.equals("-")) {
						getTrafficLabel().setBackground(Color.white);
					} else if (result.equals("NG")) {
						getTrafficLabel().setBackground(Color.white);
					} else if (result.equals("OK")) {
						getTrafficLabel().setBackground(Color.white);
					} else if (result.equals("ORER")) {
						getTrafficLabel().setBackground(Color.white);
					} else if (result.equals("ERR")) {
						getTrafficLabel().setBackground(Color.white);
					} else {
						getPrintArea().append(result + "\n");
					}
					bufRead.close();
				}					
			} catch(Exception ioe) {};
			break;
	} // end of switch(event.getEventType())
}

private JTextArea getTrafficLabel() {
	return UiManager.SINGLETON.getTrafficLabel();
}

private JTextArea getPrintArea() {
	return UiManager.SINGLETON.getPrintArea();
}

}