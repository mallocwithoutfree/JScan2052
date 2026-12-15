package net.sf.jscan2052.model.scan2052;

import java.util.Enumeration;
import java.util.Hashtable;

import net.sf.jscan2052.model.ModelService;

public class Device2052 {
	
	private boolean currentlyScanning = false;
	private boolean currentlyShifted  = false;
	private Hashtable scanBankHashTable = null;

public void init() {
	getSerialPort().sendTextToPort(getJScan2052Property("scanCommand"));
	getSerialPort().readIncoming();
	getSerialPort().sendTextToPort(getJScan2052Property("scanBankCommand")  + " ABCDEFGHIJKLMNOPQRST");
	getSerialPort().readIncoming();
	getSerialPort().sendTextToPort(getJScan2052Property("squelchMonOffString"));
	getSerialPort().readIncoming();
	
	AudioPlayer ap = new AudioPlayer();
	ap.play(ModelService.SINGLETON.getSerialPortProperties().getString("defaultSound"));
}

public String toggleScanBank(String bankStr) {
	String scanBankCode = new String();
	String hashKey = new String();
	String hashBoolVal = new String();
	if (getScanBankHashTable().get(bankStr).equals("1")) {
		getScanBankHashTable().put(bankStr, "0");
	} else {
		getScanBankHashTable().put(bankStr, "1");
	}
	Enumeration enumer = scanBankHashTable.keys();
	while( enumer.hasMoreElements() ){
		hashKey = (String) enumer.nextElement();
		hashBoolVal = (String) scanBankHashTable.get(hashKey);
		if (hashBoolVal.equals("1")) {
			scanBankCode = scanBankCode + hashKey;
		}
	}
	return scanBankCode;
}

public String sendSearchCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("searchCommand"));
	return getSerialPort().readIncoming();
}

public String sendHoldCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("holdCommand"));
	return getSerialPort().readIncoming();
}

public String sendManualCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("manualCommand"));
	return getSerialPort().readIncoming();
}

public String sendLimitCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("limitCommand"));
	return getSerialPort().readIncoming();
}

public String sendDelayCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("delayCommand"));
	return getSerialPort().readIncoming();
}

public String sendShiftCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("shiftCommand"));
	return getSerialPort().readIncoming();
}

public String sendSkipCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("skipCommand"));
	return getSerialPort().readIncoming();
}

public String sendDataCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("dataCommand"));
	return getSerialPort().readIncoming();
}

public String sendSpeedCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("speedCommand"));
	return getSerialPort().readIncoming();
}

public String sendScanCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("scanCommand"));
	return getSerialPort().readIncoming();
}

public String sendTrunkCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("trunkCommand"));
	return getSerialPort().readIncoming();
}

public String sendSvcCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("svcCommand"));
	return getSerialPort().readIncoming();
}

public String sendEnterCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("enterCommand"));
	return getSerialPort().readIncoming();
}

public String sendDecimalCommand() {
	getSerialPort().sendTextToPort(getJScan2052Property("decimalCommand"));
	return getSerialPort().readIncoming();
}

public String setSquelchMonitorOff() {
	getSerialPort().sendTextToPort(getJScan2052Property("squelchMonOffString"));
	return getSerialPort().readIncoming();
}

public String setSquelchMonitorOn() {
	getSerialPort().sendTextToPort(getJScan2052Property("squelchMonOnString"));
	return getSerialPort().readIncoming();
}

public String sendStringToDevice(String aCommandString) {
	getSerialPort().sendTextToPort(aCommandString);
	return getSerialPort().readIncoming();
}

private String getJScan2052Property(String aPropertyString) {
	return ModelService.SINGLETON.getJScan2052Properties().getString(aPropertyString);
}

private JSerialPort getSerialPort() {
	return ModelService.SINGLETON.getSerialPort();
}

public boolean isCurrentlyScanning() {
	return this.currentlyScanning;
}

public void setCurrentlyScanning(boolean b) {
	this.currentlyScanning = b;
}

public boolean isCurrentlyShifted() {
	return this.currentlyShifted;
}

public void setCurrentlyShifted(boolean b) {
	this.currentlyShifted = b;
}

public Hashtable getScanBankHashTable() {
	if (this.scanBankHashTable == null) {
		this.scanBankHashTable = new Hashtable();
		this.scanBankHashTable.put("A", "1");
		this.scanBankHashTable.put("B", "1");
		this.scanBankHashTable.put("C", "1");
		this.scanBankHashTable.put("D", "1");
		this.scanBankHashTable.put("E", "1");
		this.scanBankHashTable.put("F", "1");
		this.scanBankHashTable.put("G", "1");
		this.scanBankHashTable.put("H", "1");
		this.scanBankHashTable.put("I", "1");
		this.scanBankHashTable.put("J", "1");
		this.scanBankHashTable.put("K", "1");
		this.scanBankHashTable.put("L", "1");
		this.scanBankHashTable.put("M", "1");
		this.scanBankHashTable.put("N", "1");
		this.scanBankHashTable.put("O", "1");
		this.scanBankHashTable.put("P", "1");
		this.scanBankHashTable.put("Q", "1");
		this.scanBankHashTable.put("R", "1");
		this.scanBankHashTable.put("S", "1");
		this.scanBankHashTable.put("T", "1");
	}
	return this.scanBankHashTable;
}

}