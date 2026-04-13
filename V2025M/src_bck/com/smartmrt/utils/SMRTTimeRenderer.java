// $Id: SMRTTimeRenderer.java,v 1.4 2006/01/19 00:56:09 Singapore Machinery Exp $

/***************************************************************
 * Created by Singapore Machinery 
 * Date: 28 Nov 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 ***************************************************************/

package com.smartmrt.utils;

import javax.swing.table.DefaultTableCellRenderer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.lang.String;
import javax.swing.SwingConstants;

/*************
 * Use to create TimeRenderer for JTable to display proper DateFormat
 *************/

public class SMRTTimeRenderer extends DefaultTableCellRenderer {
    static SimpleDateFormat formatter;
    static DefaultTableCellRenderer dtcr;

    public SMRTTimeRenderer() {
        super();
        formatter = new SimpleDateFormat ("HH:mm:ss");
    }

    public SMRTTimeRenderer(int HoriAlignment){
        super();
        this.setHorizontalAlignment(HoriAlignment);
        formatter = new SimpleDateFormat ("HH:mm:ss");
    }

    public SMRTTimeRenderer(SimpleDateFormat newFormat, int HoriAlignment){
        super();
        this.setHorizontalAlignment(HoriAlignment);
        formatter = newFormat;

    }

    public void setValue(Object value) {
        if (formatter == null) {
            System.out.println("Error DateFormat Null - need to set a new formatter");
        }

        if(value == null){
            //System.out.println("Null Object");
            setText(new String(""));
        }
        else if(value.toString().equals("")){
            setText(new String(""));
        }
        else{
            //System.out.println("formating object:"+value.toString());
            setText(formatter.format(value));
        }
    }
}

