// $Id: RedRowRenderer.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $

/***************************************************************
 * Created by Singapore Machinery 
 * Date: 12 Dec 2005
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 ***************************************************************/

package com.smartmrt.utils;

import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import java.util.Vector;
import java.awt.Component;
import java.awt.Color;
import java.text.NumberFormat;
import javax.swing.BorderFactory;
import javax.swing.JFormattedTextField;

/*************
 * Use to create DateRender for JTable to display proper DateFormate
 *************/

public class YellowRowRenderer extends DefaultTableCellRenderer {

    Vector redRowVec;
    JTextField sampleTxt = new JTextField();

    public YellowRowRenderer(Vector redRow){
        super();
        redRowVec = redRow;
    }

    public YellowRowRenderer(Vector redRow, int alignment) {
        super();
        this.setHorizontalAlignment(alignment);
        redRowVec = redRow;
    }

    public Component getTableCellRendererComponent(JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        Component cell =
            super.getTableCellRendererComponent(table,value,isSelected, hasFocus, row, column);
       // Component cellb = super.getTableCellRendererComponent(table,row,column);
		if(!isSelected){		
		    if(rowExist(row)){
		        cell.setForeground(Color.ORANGE);
                      //  cell.setBackground(Color.YELLOW);
		    }
		    else{
		        cell.setForeground(sampleTxt.getForeground());
                        //cell.setForeground(Color.ORANGE);
		    }
		}
		else{
		    if(rowExist(row)){
		        cell.setForeground(Color.ORANGE);
                        //cell.setBackground(Color.YELLOW);
		    }
		    else{
		        cell.setForeground(Color.WHITE);
                        //cell.setForeground(Color.ORANGE);
		    }			
		}
        return cell;

    }
    

    private boolean rowExist(int row){

        try{
            for(int i=0; i < redRowVec.size(); i++){
                int curValue = Integer.parseInt(redRowVec.elementAt(i).toString());
                if(curValue == row){
                    return true;
                }
            }
        } catch (Exception ex){
            System.out.println("RedRowRenderer: "+ex);
        }

        return false;

    }

    //    public void setValue(Object value) {
    //		if(value == null){
    //		    //System.out.println("Null Object");
    //		    setText(new String(""));
    //		}
    //		else if(value.toString().equals("")){
    //		    setText(new String(""));
    //		}
    //		else{
    //		    //System.out.println("formating object:"+value.toString());
    //		    setText(formatter.format(value));
    //		}
    //    }
}
