package net.sf.jscan2052.model.scan2052;

//import gnu.io.CommPortIdentifier;
//import gnu.io.PortInUseException;
//import gnu.io.SerialPort;
//import gnu.io.UnsupportedCommOperationException;
import javax.comm.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Enumeration;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * JSerialPort.java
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

public class JSerialPort {
    private OutputStream outputStream = null;
    private InputStream inputStream = null;
	private SerialPort serialPort = null;
	private ResourceBundle resbundle = ResourceBundle.getBundle ("SerialPort", Locale.getDefault());
	
	private String result = null;
	
	private int intBaudRate = Integer.parseInt(resbundle.getString("baudRate"));
	private int intParity = Integer.parseInt(resbundle.getString("parity"));
	private int intDataBits = Integer.parseInt(resbundle.getString("dataBits"));
	private int intStopBits = Integer.parseInt(resbundle.getString("stopBits"));
	private int intFlowControl = Integer.parseInt(resbundle.getString("flowControl"));

public JSerialPort (String strSerialPort) {
	serialPort = getSerialPort(strSerialPort);
	try {
		inputStream = serialPort.getInputStream();
		outputStream = serialPort.getOutputStream();
	} catch (IOException ioe) {
		ioe.printStackTrace();
	}
}

public void sendTextToPort (String messageString) {
	PrintStream printStream = new PrintStream(outputStream, true);
	printStream.flush();
	printStream.print(messageString);
	printStream.print("\r");
	printStream.flush();
	printStream.close();
}

public String readIncoming() {
	try {
		BufferedReader bufRead = new BufferedReader(new InputStreamReader(inputStream));
		result = bufRead.readLine();
		bufRead.close();
	} catch (final IOException e) {
		System.err.println("Can't read from input");
	}
	return result;
}

public SerialPort getSerialPort() {
	return this.serialPort;
}

private SerialPort getSerialPort(String defaultPort) {
	if (serialPort == null) {
		Enumeration	      portList;
		CommPortIdentifier portId;
		boolean portFound = false;
		portList = CommPortIdentifier.getPortIdentifiers();

		while (portList.hasMoreElements()) {
			portId = (CommPortIdentifier) portList.nextElement();
			//System.out.println(portId.getName());
			if (portId.getPortType() == CommPortIdentifier.PORT_SERIAL) {
				if (portId.getName().equals(defaultPort)) {
					//System.out.println("Found port " + defaultPort);
					portFound = true;
					try {
						serialPort = (SerialPort) portId.open("JScan2052", 2000);
					} catch (PortInUseException e1) {
						System.err.println("Can't open port.");
						e1.printStackTrace();
						JOptionPane.showMessageDialog(null, "Failed to open port. Please stop any application that may be using it.");
						System.exit(255);
					} 
					try {
						outputStream = new PrintStream(serialPort.getOutputStream(), true);
					} catch (IOException e) {
						System.err.println("Can't open output stream.");
						e.printStackTrace();
						System.exit(255);
					}
			
					try {
						inputStream = serialPort.getInputStream();
					} catch (Exception e){
						System.err.println("Can't open input stream.");
						e.printStackTrace();
						System.exit(255);
					}

					try {
						serialPort.setSerialPortParams(intBaudRate, intDataBits, intStopBits, intParity);
						serialPort.setFlowControlMode(intFlowControl);
					} catch (UnsupportedCommOperationException e1) {}

					if (!portFound) {
						System.err.println("port " + defaultPort + " not found.");
						System.exit(255);
					}
				}
			}
		}		
	}
	return serialPort;
}
}