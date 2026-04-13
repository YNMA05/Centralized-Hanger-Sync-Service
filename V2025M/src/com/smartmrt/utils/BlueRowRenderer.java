// $Id: RedRowRenderer.java,v 1.4 2006/06/20 11:32:08 Singapore Machinery Exp $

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
import java.awt.Font;
import java.text.NumberFormat;
import javax.swing.BorderFactory;
import javax.swing.JFormattedTextField;

/*************
 * Use to create DateRender for JTable to display proper DateFormate
 *************/

public class BlueRowRenderer extends DefaultTableCellRenderer {

    Vector redRowVec;
    Vector highlightRowVec;
    JTextField sampleTxt = new JTextField();
    int highlightRow;
    boolean highlightflag;

    public BlueRowRenderer(Vector redRow,Vector hRow){
        super();
        redRowVec = redRow;
        highlightRowVec=hRow;
    }

    public BlueRowRenderer(Vector redRow,Vector hRow, int alignment) {
        super();
        this.setHorizontalAlignment(alignment);
        redRowVec = redRow;
        highlightRowVec=hRow;
//        highlightRow = HRow;
//        highlightflag = flag;
    }

    public Component getTableCellRendererComponent(JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        Component cell =
            super.getTableCellRendererComponent(table,value,isSelected, hasFocus, row, column);
        // Color drak_bule = new Color(210,105,30);
        //Font b=new Font("TimesRoman",Font.BOLD + Font.ITALIC,14);
		if(!isSelected){
                    if(rowExist(row)){ 
                   // if( row ==10){
                        cell.setForeground(Color.BLUE);
                         cell.setBackground(Color.WHITE); 
                    }
                    else if(HrowExist(row)){ 
                   //  else if((row == 2 )){ 
                        cell.setBackground(Color.YELLOW); 
		        cell.setForeground(Color.BLACK);
		    }
		    else{
                         cell.setBackground(Color.WHITE); 
		        cell.setForeground(sampleTxt.getForeground());
//                         cell.setForeground(Color.ORANGE);
                       //  cell.setForeground(Color.BLUE);
		    }
		}
		else{
		    if(rowExist(row)){
                      //  cell.setBackground(Color.BLUE); 
		        //cell.setForeground(Color.YELLOW);
                         cell.setForeground(Color.BLUE);
		    }
		    else{
//                        cell.setBackground(Color.BLUE); 
		        //cell.setForeground(Color.WHITE);
                         cell.setForeground(Color.BLUE);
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
    
    private boolean HrowExist(int row){

        try{
            for(int i=0; i < highlightRowVec.size(); i++){
                int curValue = Integer.parseInt(highlightRowVec.elementAt(i).toString());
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
