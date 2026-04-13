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
import java.lang.String;
import javax.swing.SwingConstants;
import java.util.Vector;
import java.awt.Component;
import java.awt.Color;


/*************
 * Use to create DateRender for JTable to display proper DateFormate
 *************/

public class LastRowGreyRenderer extends DefaultTableCellRenderer {

    Vector lastRowVec;
    JTextField sampleTxt = new JTextField();

    public LastRowGreyRenderer(Vector lastRow){
        super();
        lastRowVec = lastRow;
    }

    public LastRowGreyRenderer(Vector lastRow, int alignment) {
        super();
        this.setHorizontalAlignment(alignment);
        lastRowVec = lastRow;

    }

    public Component getTableCellRendererComponent(JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        Component cell =
            super.getTableCellRendererComponent(table,value,isSelected, hasFocus, row, column);
		if(!isSelected){		
		    if(rowExist(row)){
		        cell.setBackground(Color.LIGHT_GRAY); 
		    }
		    else{
                        cell.setBackground(Color.WHITE);
                        cell.setForeground(sampleTxt.getForeground());
		    }
		}
        
		else{
		    if(rowExist(row)){
		        cell.setForeground(Color.YELLOW);
		    }
		    else{
		        cell.setForeground(Color.WHITE);
		    }			
		}
        return cell;

    }

    private boolean rowExist(int row){

        try{
            for(int i=0; i < lastRowVec.size(); i++){
                int curValue = Integer.parseInt(lastRowVec.elementAt(i).toString());
                if(curValue == row){
                    return true;
                }
            }
        } catch (Exception ex){
            System.out.println("LastRowGreyRenderer: "+ex);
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
