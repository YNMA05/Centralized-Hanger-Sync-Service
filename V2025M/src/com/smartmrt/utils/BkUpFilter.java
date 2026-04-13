package com.smartmrt.utils;

import java.io.*;
import javax.swing.*;
import javax.swing.filechooser.*;

/* ImageFilter.java is a 1.4 example used by FileChooserDemo2.java. */
public class BkUpFilter implements FilenameFilter {
    public boolean accept(File dir, String name) {
        boolean matchFlag = false;
        if(name.startsWith("BTREKML_") && name.endsWith(".gbk")){
            matchFlag = true;
        }
        return matchFlag;
    }
}
