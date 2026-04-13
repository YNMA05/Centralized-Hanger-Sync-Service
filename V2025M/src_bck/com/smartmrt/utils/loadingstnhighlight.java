

// $Id: loadingstnhighlight.java,v 1.4 2012/08/01 10:34:08 Singapore Machinery Exp $
/*********************************************************
 * Created by Su Su
 * Date: Aug 01, 2012
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software
 *********************************************************/

package com.smartmrt.utils;

import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.sql.*;  //import all the JDBC classes
import java.util.Vector;
import javax.swing.SwingConstants;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import javax.swing.JFormattedTextField;
import javax.swing.JTextField;
import java.text.NumberFormat;

public class loadingstnhighlight
 extends DefaultTableCellRenderer {
    public Component getTableCellRendererComponent(JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

       Component cell =
            super.getTableCellRendererComponent(table,value,isSelected, hasFocus,
                                                row, column);
      
                if((!((String)value).equals("")))//||(Integer.parseInt((String)value)<0))
                {
                    this.setForeground(Color.BLACK);
                    this.setBackground(Color.YELLOW);
                }else{
                     this.setBackground(Color.WHITE);
                     
                }
               
        return cell;
    }
    
 
}

