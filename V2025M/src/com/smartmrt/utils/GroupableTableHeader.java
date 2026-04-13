/*
 * (swing1.1beta3)
 *
 */

package com.smartmrt.utils;

import java.util.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;



/**
  * GroupableTableHeader
  *
  * @version 1.0 10/20/98
  * @author Nobuo Tamemasa
  */

public class GroupableTableHeader extends JTableHeader {
    private static final String uiClassID = "GroupableTableHeaderUI";
    protected Vector columnGroups = null;


    public GroupableTableHeader(TableColumnModel model) {
        super(model);
        setUI(new GroupableTableHeaderUI());
        setReorderingAllowed(false);
    }

    public void setReorderingAllowed(boolean b) {
        reorderingAllowed = false;
    }

    public void addColumnGroup(ColumnGroup g) {
        if (columnGroups == null) {
            columnGroups = new Vector();
        }
        columnGroups.addElement(g);
    }

    public Enumeration getColumnGroups(TableColumn col) {
        if (columnGroups == null) return null;
        Enumeration enumValue = columnGroups.elements();
        while (enumValue.hasMoreElements()) {
            ColumnGroup cGroup = (ColumnGroup)enumValue.nextElement();
            Vector v_ret = (Vector)cGroup.getColumnGroups(col,new Vector());
            if (v_ret != null) {
                return v_ret.elements();
            }
        }
        return null;
    }

    public void setColumnMargin() {
        if (columnGroups == null) return;
        /*
        int columnMargin = getColumnModel().getColumnMargin();

        Enumeration enumValue = columnGroups.elements();
        while (enumValue.hasMoreElements()) {
          ColumnGroup cGroup = (ColumnGroup)enumValue.nextElement();
          cGroup.setColumnMargin(columnMargin);
        }
        */
    }

}

