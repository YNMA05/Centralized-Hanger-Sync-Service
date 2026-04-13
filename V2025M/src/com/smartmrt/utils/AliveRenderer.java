
/*********************************************************
 * Created by Singapore Machinery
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

public class AliveRenderer extends JLabel
    implements TableCellRenderer {


    public Component getTableCellRendererComponent(
        JTable table, Object value,
        boolean isSelected, boolean hasFocus,
        int row, int column) {

        this.setHorizontalAlignment(SwingConstants.CENTER);
        this.setOpaque(true); //MUST do this for background to show up.

        String removeIconPath = BTrek.getIconPath()+"16x16/downallblue.png";
        ImageIcon removeIcon;
        removeIcon = new ImageIcon(removeIconPath);
        if(((String)value).trim().equals("Y"))
        {
//            removeIconPath = removeIconPath+"check.gif";
            //removeIconPath = removeIconPath+"upallblue.png";
            //removeIcon = new ImageIcon(removeIconPath);
            this.setIcon(null);
        }
        else if(((String)value).trim().equals("N"))
        {
//            removeIconPath = removeIconPath+"cross.gif";
            //removeIconPath = removeIconPath+"downallblue.png";
            //removeIcon = new ImageIcon(removeIconPath);
            this.setIcon(removeIcon);
        }
        else
        {
            this.setBackground(Color.BLACK);//WHITE);
        }

        if(isSelected){
            this.setBackground(table.getSelectionBackground());
        }
        else{
            this.setBackground(Color.WHITE);
        }
        this.setForeground(Color.BLACK);
        return this;
    }
}


