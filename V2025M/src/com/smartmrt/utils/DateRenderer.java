// $Id: DateRenderer.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $

/***************************************************************
 * Created by Singapore Machinery 
 * Date: 28 Nov 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 ***************************************************************/

package com.smartmrt.utils;

import javax.swing.table.DefaultTableCellRenderer;
import java.text.DateFormat;
import java.lang.String;
import javax.swing.SwingConstants;

/*************
 * Use to create DateRender for JTable to display proper DateFormate
 *************/

public class DateRenderer extends DefaultTableCellRenderer {
    static DateFormat formatter;
    static DefaultTableCellRenderer dtcr;

    public DateRenderer() {
        super();
        this.setHorizontalAlignment(RIGHT);
    }

    public void setValue(Object value) {
        if (formatter==null) {
            //System.out.println("DateFormat Null - set new formatter");
            formatter = DateFormat.getDateInstance(DateFormat.MEDIUM);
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

