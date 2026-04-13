


/*********************************************************
 * Created by susu
 * Date: Apr 20, 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 *********************************************************/

package com.smartmrt.utils;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.*;
import java.awt.Component;
import java.awt.Color;
import com.smartmrt.BTrek;

public class HighlightProAssign extends JLabel
    implements TableCellRenderer {


    public Component getTableCellRendererComponent(
        JTable table, Object value,
        boolean isSelected, boolean hasFocus,
        int row, int column) {

        this.setHorizontalAlignment(SwingConstants.CENTER);
        //String workerIconPath = BTrek.getIconPath()+"16x16/worker.png";
        //ImageIcon workerIcon = new ImageIcon(workerIconPath);

        this.setOpaque(true); //MUST do this for background to show up.


        if(((String)value).trim().equals("Loading..."))
        {
            //this.setIcon(workerIcon);
            this.setBackground(Color.red);
        }

        else if(((String)value).trim().equals("N"))
        {
            this.setBackground(Color.GREEN);
            //this.setIcon(null);
        }
     
        if(isSelected)
        {
            this.setBackground(table.getSelectionBackground());
        }
        else
        {
            this.setBackground(Color.WHITE);
        }

        this.setForeground(Color.BLACK);
        return this;
    }
}


