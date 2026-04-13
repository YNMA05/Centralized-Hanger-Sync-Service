// $Id: DateEditor.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $

/**
 * created by Singapore Machinery P. to allow date editing in the JTable
 *
 **/
package com.smartmrt.utils;

import java.sql.*;
import java.util.*;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DateEditor extends AbstractCellEditor
            implements TableCellEditor,
    ActionListener {
    java.sql.Date curDate;
    DateChooserEditor dateChooserComp;
    JColorChooser colorChooser;
    protected static final String EDIT = "edit";

    public DateEditor() {
        dateChooserComp = new DateChooserEditor();
        dateChooserComp.setActionCommand(EDIT);
        dateChooserComp.addActionListener(this);

    }

    public void actionPerformed(ActionEvent e) {

        //System.out.println("Event Occur: ");

        if(EDIT.equals(e.getActionCommand())){
            dateChooserComp.setDate(new java.util.Date(curDate.getTime()));
        }
        else{
            curDate = new java.sql.Date(dateChooserComp.getDate().getTime());
            fireEditingStopped();
            //System.out.println("stopEditing");
        }
    }

    //Implement the one CellEditor method that AbstractCellEditor doesn't.
    public Object getCellEditorValue() {
        return curDate;
    }

    //Implement the one method defined by TableCellEditor.
    public Component getTableCellEditorComponent(JTable table,
            Object value,
            boolean isSelected,
            int row,
            int column) {
        try {
            String date_str = value.toString();
            SimpleDateFormat formatter = new SimpleDateFormat ("yyyy-MM-dd");
            java.util.Date dateNow = formatter.parse(date_str); 
            java.sql.Date newDate = new java.sql.Date(dateNow.getTime());
            curDate = newDate;
            //System.out.print("date : "+curDate);
        } catch (ParseException ex) {
            Logger.getLogger(DateEditor.class.getName()).log(Level.SEVERE, null, ex);
        }
        return dateChooserComp;
    }
}
