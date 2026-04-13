/*
 * StatusRenderer.java
 *
 * Created on January 18, 2010, 1:56 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package com.smartmrt.utils;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.*;
import java.awt.Component;
import java.awt.Color;
import com.smartmrt.BTrek;


/**
 *
 * @author SMC
 */
public class StatusRenderer extends JLabel
    implements TableCellRenderer{
    
    /** Creates a new instance of StatusRenderer */
    public Component getTableCellRendererComponent(
        JTable table, Object value,
        boolean isSelected, boolean hasFocus,
        int row, int column) {
        
        this.setHorizontalAlignment(SwingConstants.CENTER);
        String removeIconPath = BTrek.getIconPath()+"16x16/";
        ImageIcon removeIcon;
        this.setOpaque(true); //MUST do this for background to show up.

        if(((String)value).trim().equals("F"))
        {
            
            //String full = "F";
//            removeIconPath = removeIconPath+"check.gif";
            removeIconPath = removeIconPath+"fullload.png";//upallblue.png
            removeIcon = new ImageIcon(removeIconPath);
            this.setIcon(removeIcon);
        }
        else 
            if(((String)value).trim().equals("H"))
        {
            
//            removeIconPath = removeIconPath+"cross.gif";
            removeIconPath = removeIconPath+"Halfoad.png";//downallblue.png
            removeIcon = new ImageIcon(removeIconPath);
            this.setIcon(removeIcon);
        }
        else if(((String)value).trim().equals("X")) 
        {
            this.setIcon(null);
        }

        if(isSelected){
            this.setBackground(table.getSelectionBackground());
        }
        else{
            this.setBackground(Color.WHITE);
        }
        this.setForeground(Color.BLACK);
        return this;
        
        
/*
        this.setHorizontalAlignment(SwingConstants.CENTER);
        this.setOpaque(true); //MUST do this for background to show up.
        
        String iconPath = BTrek.getIconPath()+"16x16/";
        ImageIcon icon;

        if(((String)value).trim().equals("Y"))
        {
//            iconPath = iconPath+"upallblue.png";
            iconPath = iconPath+"upallblue.png";
            icon = new ImageIcon(iconPath);
            this.setIcon(icon);
        }

        else if(((String)value).trim().equals("N"))
        {
            iconPath = iconPath+"downallblue.png";
            icon = new ImageIcon(iconPath);
            this.setIcon(icon);
        }
        else if(((String)value).trim().equals("X"))
        {
            this.setIcon(null);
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
 */
    }
    
}
