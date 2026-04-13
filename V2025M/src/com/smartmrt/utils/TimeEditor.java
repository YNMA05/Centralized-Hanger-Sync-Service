// $Id: TimeEditor.java,v 1.4 2006/01/19 00:56:09 Singapore Machinery Exp $

/**
 * created by Singapore Machinery P. to allow time editing in the JTable
 *
 **/
package com.smartmrt.utils;

import java.sql.*;
import java.util.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;

public class TimeEditor extends AbstractCellEditor
    implements TableCellEditor {

    JSpinner timeSpinner;
    GregorianCalendar calendar = new GregorianCalendar(1970,0,1,0,0);
    java.util.Date defaultDate = calendar.getTime();

    // Initializes the spinner.
    public TimeEditor() {

        SpinnerDateModel timeModel = new SpinnerDateModel(defaultDate,
                                     null,
                                     null,
                                     Calendar.MINUTE);
        timeSpinner= new JSpinner(timeModel);
        timeSpinner.setEditor(new JSpinner.DateEditor(timeSpinner, "hh:mm a"));
        JTextField timeText  = ((JSpinner.DefaultEditor)timeSpinner.getEditor()).getTextField();
        timeText.setHorizontalAlignment(JTextField.CENTER);
    }

    // Prepares the spinner component and returns it.
    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        timeSpinner.setValue(value);
        return timeSpinner;
    }

    // Enables the editor only for double-clicks.
    public boolean isCellEditable(EventObject evt) {
        if (evt instanceof MouseEvent) {
            return ((MouseEvent)evt).getClickCount() >= 2;
        }
        return true;
    }

    // Returns the spinners current value.
    public Object getCellEditorValue() {
        return timeSpinner.getValue();
    }
}
