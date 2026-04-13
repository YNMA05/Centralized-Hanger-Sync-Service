// $Id: SMRTDateTimeRenderer.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $

/***************************************************************
 * Created by Singapore Machinery 
 * Date: 28 Nov 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 ***************************************************************/

package com.smartmrt.utils;

import javax.swing.table.DefaultTableCellRenderer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.lang.String;
import javax.swing.SwingConstants;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.util.Vector;
import java.awt.Component;
import java.awt.Color;


/*************
 * Use to create DateTimeRender for JTable to display proper DateFormat
 *************/

public class SMRTDateTimeRenderer extends DefaultTableCellRenderer {
    static SimpleDateFormat formatter;
    static DefaultTableCellRenderer dtcr;

    Vector redRowVec = null;
    JTextField sampleTxt = new JTextField();

    public SMRTDateTimeRenderer() {
        super();
        this.setHorizontalAlignment(SwingConstants.CENTER);
        formatter = new SimpleDateFormat ("dd/MM/yyyy HH:mm:ss");
    }

    public SMRTDateTimeRenderer(int HoriAlignment){
        super();
        this.setHorizontalAlignment(HoriAlignment);
        formatter = new SimpleDateFormat ("dd/MM/yyyy HH:mm:ss");
    }


    public SMRTDateTimeRenderer(Vector redRow){
        super();
        this.setHorizontalAlignment(SwingConstants.CENTER);
        formatter = new SimpleDateFormat ("dd/MM/yyyy HH:mm:ss");
        redRowVec = redRow;
    }

    public SMRTDateTimeRenderer(Vector redRow, int HoriAlignment){
        super();
        this.setHorizontalAlignment(HoriAlignment);
        formatter = new SimpleDateFormat ("dd/MM/yyyy HH:mm:ss");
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

        if(redRowVec != null){
			if(!isSelected){		
			    if(rowExist(row)){
			        cell.setForeground(Color.RED);
                                //cell.setForeground(Color.WHITE);
			    }
			    else{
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


    public void setValue(Object value) {
        if (formatter == null) {
            System.out.println("Error DateTimeFormat Null - need to set a new formatter");
        }

        if(value == null){
            //System.out.println("Null Object");
            setText(new String(""));
        }
        else if(value.toString().equals("")){
            setText(new String(""));
        }
        else{
            //System.out.println("formating object:"+value.toString());
            setText(formatter.format(value));
        }
    }
}

