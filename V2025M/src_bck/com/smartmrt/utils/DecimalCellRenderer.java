// $Id: DecimalCellRenderer.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 20, 2004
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

public class DecimalCellRenderer
    extends DefaultTableCellRenderer {

    JFormattedTextField ownFTxt;
    static Float dummyFloat = new Float(0);


    public DecimalCellRenderer(int decimalPlace){
        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(decimalPlace);
        digitFormat.setMinimumFractionDigits(decimalPlace);

        ownFTxt = new JFormattedTextField(digitFormat);
        ownFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ownFTxt.setHorizontalAlignment(JTextField.RIGHT);
    }

    public Component getTableCellRendererComponent(JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        if(value.getClass().getName().equals(dummyFloat.getClass().getName())){
            //System.out.println("Float found!");
            ownFTxt.setValue(value);
            if(!isSelected){
                ownFTxt.setBackground(Color.WHITE);
                ownFTxt.setForeground(Color.BLACK);
            }
            else{
                ownFTxt.setBackground(table.getSelectionBackground());
                ownFTxt.setForeground(table.getSelectionForeground());
            }
            return ownFTxt;
        }

        return super.getTableCellRendererComponent(table,value,isSelected, hasFocus,
                row, column);
    }

    public void setValue(Object value) {

        //System.out.println("Float Value found!");
        ownFTxt.setValue(value);

    }
}
