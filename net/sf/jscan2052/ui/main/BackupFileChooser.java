package net.sf.jscan2052.ui.main;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JPanel;

//
//  BackupFileChooser.java
//  JScan2052
//
//  Created by mallocwithoutfree on 1/18/07.
//  Copyright 2007 __MyCompanyName__. All rights reserved.
//

public class BackupFileChooser extends JPanel {
	public File getFile() {
	    File retFile = null;
		JFileChooser chooser = new JFileChooser();
		// Note: source for ExampleFileFilter can be found in FileChooserDemo,
		// under the demo/jfc directory in the Java 2 SDK, Standard Edition.
		JSFileFilter filter = new JSFileFilter();
		chooser.setFileFilter(filter);

		int returnVal = chooser.showSaveDialog(this);
		
		switch (returnVal) {
			case JFileChooser.APPROVE_OPTION:
				retFile = chooser.getSelectedFile();
				break;
			case JFileChooser.CANCEL_OPTION:
				break;
			case JFileChooser.ERROR_OPTION:
				System.err.println("Error selecting backup file");
				break;
		}
		return retFile;
	}
}