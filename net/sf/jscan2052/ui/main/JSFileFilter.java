package net.sf.jscan2052.ui.main;
import java.io.File;

import javax.swing.filechooser.FileFilter;

//
//  JSFileFilter.java
//  JScan2052
//
//  Created by mallocwithoutfree on 1/18/07.
//  Copyright 2007 __MyCompanyName__. All rights reserved.
//

public class JSFileFilter extends FileFilter {
  public boolean accept(File f) 
  {
    if (f.isDirectory()) 
      return true;
  
    String extension = getExtension(f);
    //check to see if the extension is equal to "txt"
	if (extension.equals("txt")) 
	{
       return true; 
	}
	
    return false;
  }
    
  public String getDescription() 
  {
      return "Text files";
  }

  private String getExtension(File f) 
  {
	String s = f.getName();
	int i = s.lastIndexOf('.');
	if (i > 0 &&  i < s.length() - 1) 
	{
		return s.substring(i+1).toLowerCase();
    } else {
		return "";
	}
  }
}