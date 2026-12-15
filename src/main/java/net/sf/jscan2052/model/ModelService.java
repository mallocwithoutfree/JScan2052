package net.sf.jscan2052.model;

import java.util.Locale;
import java.util.ResourceBundle;

import net.sf.jscan2052.model.scan2052.Device2052;
import net.sf.jscan2052.model.scan2052.JSerialPort;
import net.sf.jscan2052.model.scan2052.TrafficMonitor;

public class ModelService {
	
	public static final ModelService SINGLETON = new ModelService();
	
	private JSerialPort jserialport = null;
	private Device2052  device2052  = null;
	private ResourceBundle serialPortProperties = ResourceBundle.getBundle ("SerialPort", Locale.getDefault());
	private ResourceBundle jScan2052Properties  = ResourceBundle.getBundle ("JScan2052Strings", Locale.getDefault());
	private String defaultPortString = null;
	
	private TrafficMonitor trafficMonitor = null;
	
private ModelService() {
	super();
}

public JSerialPort getSerialPort() {
	if (this.jserialport == null) {
		setJserialport(new JSerialPort(getDefaultPortString()));
	}
	return this.jserialport;
}

private void setJserialport(JSerialPort port) {
	this.jserialport = port;
}

public ResourceBundle getJScan2052Properties() {
	return this.jScan2052Properties;
}

public ResourceBundle getSerialPortProperties() {
	return this.serialPortProperties;
}

public String getDefaultPortString() {
	if (this.defaultPortString == null) {
		setDefaultPortString(getSerialPortProperties().getString("defaultPort"));
	}
	return this.defaultPortString;
}

public void setDefaultPortString(String aPortString) {
	this.defaultPortString = aPortString;
}

public Device2052 getDevice2052() {
	if (this.device2052 == null) {
		this.device2052 = new Device2052();
		this.device2052.init();
	}
	return this.device2052;
}

public TrafficMonitor getTrafficMonitor() {
	if (this.trafficMonitor == null) {
		this.trafficMonitor = new TrafficMonitor();
	}
	return this.trafficMonitor;
}

}