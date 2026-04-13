// $Id: ColorTableCellRenderer.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $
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

// subclass that is used to change the background of the cell in the JTable

public class ColorTableCellRenderer
    extends DefaultTableCellRenderer {

    JLabel dummyLabel = new JLabel();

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
            cell.setBackground(new Color(221,216,190));
            cell.setForeground(Color.BLACK);
        }

        else if( (table.getRowCount() - 1) == row ) {
            //Font boldFont = new Font(((Font)cell.getFont()).getFontName(),
            //Font.BOLD, ((Font)cell.getFont()).getSize());
            //cell.setFont(boldFont);
            cell.setBackground(dummyLabel.getBackground());
            //cell.setForeground(Color.WHITE);
        }
        else if( (table.getColumnCount()-1) == column ){
            cell.setBackground(new Color(150,150,150));
            cell.setForeground(Color.WHITE);
        }
        else{
            cell.setBackground(new Color(200,200,200));
            cell.setForeground(Color.BLACK);
        }

        this.setHorizontalAlignment(SwingConstants.CENTER);

        return cell;
    }
}

