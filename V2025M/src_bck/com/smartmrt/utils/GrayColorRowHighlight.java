// $Id: RedRowRenderer.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $

/***************************************************************
 * * Created by SU SU
 * Date: Sep 27 2012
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
import java.awt.Font;

/*************
 * Use to create DateRender for JTable to display proper DateFormate
 *************/

public class GrayColorRowHighlight extends DefaultTableCellRenderer {

    Vector redRowVec;
    JTextField sampleTxt = new JTextField();
Font b;
    public GrayColorRowHighlight (Vector redRow){
        super();
        redRowVec = redRow;
    }

    public GrayColorRowHighlight (Vector redRow, int alignment) {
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
        Color drak_bule = new Color(210,105,30);
        Font b=new Font("TimesRoman",Font.BOLD + Font.ITALIC,14);
       // Component cellb = super.getTableCellRendererComponent(table,row,column);
		if(isSelected){		
		    if(rowExist(row)){
                      //  cell.setBackground(Color.red);
		      //  cell.setForeground(drak_bule);
                      //  cell.setFont(b);
                      //  cell.setBackground(Color.YELLOW); 
		    }
		    else{
		        cell.setForeground(sampleTxt.getForeground());
                      //  cell.setBackground(Color.WHITE);
		    }
		}
		else{
		    if(rowExist(row)){
//		        cell.setForeground(drak_bule);
//                        cell.setFont(b);
                        cell.setBackground(new Color(220,220,220)); 
		    }
		    else{
		       cell.setForeground(sampleTxt.getForeground());
                        cell.setBackground(Color.WHITE);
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
