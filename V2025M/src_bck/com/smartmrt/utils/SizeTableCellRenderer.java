// $Id: SizeTableCellRenderer.java,v 1.4 2006/01/19 00:56:09 Singapore Machinery Exp $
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

public class SizeTableCellRenderer
    extends DefaultTableCellRenderer {

    public Component getTableCellRendererComponent(
        JTable table,
        Object value,
        boolean isSelected,
        boolean hasFocus,
        int row,
        int column) {

        Component cell =
            super.getTableCellRendererComponent(table,value,isSelected, hasFocus,
                                                row, column);

        if( (table.getRowCount()-1) == row &&
                (table.getColumnCount()-1) == column){
            cell.setBackground(Color.GRAY);
            cell.setForeground(Color.WHITE);
        }

        else if( (table.getRowCount() - 1) == row ) {
            cell.setBackground(new Color(200,200,200));
            cell.setForeground(Color.BLACK);
        }

        else if( (table.getColumnCount() - 1) == column ) {
            cell.setBackground(new Color(200,200,200));
            cell.setForeground(Color.BLACK);
        }

        else{
            cell.setBackground(Color.WHITE);
            cell.setForeground(Color.BLACK);
        }

        this.setHorizontalAlignment(SwingConstants.RIGHT);

        return cell;
    }

    public void setValue(Object value) {
        if(value == null){
            //System.out.println("Null Object");
            setText(new String(""));
        }
        //hide the value zero for simple viewing
        else if(value.toString().equals("0")){
            setText(new String(""));
        }
        else{
            setText(value.toString());
        }
    }
}
