

// $Id: excessProdReport.java,v 1.4 2012/08/01 10:34:08 Singapore Machinery Exp $
/*********************************************************
 * Created by Su Su
 * Date: Aug 01, 2012
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software
 *********************************************************/

package com.smartmrt.utils;

import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.sql.*;  //import all the JDBC classes
import java.util.Vector;
import javax.swing.SwingConstants;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import javax.swing.JFormattedTextField;
import javax.swing.JTextField;
import java.text.NumberFormat;

public class excessProdReport
 extends DefaultTableCellRenderer {

    JTable ownTable;

    static Color WHITECOLOR = new Color(255,255,0);//Color.YELLOW;
    static Color VERYLIGHTGRAY = Color.WHITE;//new Color(250,250,205);
    static Color HIGHLIGHT_A = new Color(219,241,253);
   // static Color HIGHLIGHT_B = new Color(238,238,0);
    static Color HIGHLIGHT_B = new Color(189,232,255);
    
    Vector altColorPos;
    Vector centerColVec;
    Vector designHighLightRow;
    Vector yellowRowVec;
    
    static java.util.Date utilDate = new java.util.Date();
    static java.sql.Date sqlDate = new java.sql.Date(0);
    static Integer dummyInt = new Integer(0);
    static Float dummyFloat = new Float(0);
    static Boolean dummyBoolean = new Boolean(true);

    JCheckBox ownChkBox = new JCheckBox();
    JFormattedTextField ownFTxt;
    boolean turnOnRGB = true;

    static DateFormat formatter = new SimpleDateFormat ("dd/MM/yyyy"); 

 /*   public excessProdReport(Vector altColorPosition, Vector centerCol, JTable curTable){
        altColorPos = altColorPosition;
        ownTable = curTable;
        centerColVec = centerCol;

        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(1);
        digitFormat.setMinimumFractionDigits(1);

        ownFTxt = new JFormattedTextField(digitFormat);
        ownFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ownFTxt.setHorizontalAlignment(JTextField.RIGHT);

        designHighLightRow = null;
    }
*/
    public Component getTableCellRendererComponent(JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

       Component cell =
            super.getTableCellRendererComponent(table,value,isSelected, hasFocus,
                                                row, column);
            float strtoint =Float.valueOf((String)value); //certain column 
           // boolean flagexcess = false;
            //for(int i=0;i<altColorPos.size();i++){
            //    float rowexcess = ((Float)altColorPos.elementAt(i)).floatValue();
           // if(rowexcess<0)
            
               // tc.setCellRenderer((TableCellRenderer)colRenderer);
            if(strtoint<0)//column
            {
                this.setForeground(Color.BLACK);
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                this.setBackground(Color.YELLOW);
             //   flagexcess=true;
                
            }else{
                
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                this.setForeground(Color.BLACK);
                this.setBackground(Color.WHITE);
               // flagexcess=false;
            }
            
           
             
                  
           // }
        return cell;
    }
    
    
/*    
    private boolean rowExist(int row){

        try{
            for(int i=0; i < yellowRowVec.size(); i++){
                int curValue = Integer.parseInt(yellowRowVec.elementAt(i).toString());
                System.out.println ("CurValue: "+ curValue);
                if(curValue == row){
                    return true;
                }
                
            }
        } catch (Exception ex){
            System.out.println("YellowRowRenderer: "+ex);
        }

        return false;

    }
*/
    
    
    public void setValue(Object value) {

        if(value == null){
            //System.out.println("Null Object");
            setText(new String(""));
        }
        else if(value.toString().equals("")){
            setText(new String(""));
        }
        else if(value.getClass().getName().equals(sqlDate.getClass().getName()) ||
                value.getClass().getName().equals(utilDate.getClass().getName())){
            //System.out.println("formating object:"+value.toString());
            setText(formatter.format(value));
        }
        else if(value.getClass().getName().equals(WHITECOLOR.getClass().getName())){
            setText("");
        }
        else if(value.getClass().getName().equals(dummyBoolean.getClass().getName())){
            ownChkBox.setSelected(((Boolean)value).booleanValue());
        }
        else if(value.getClass().getName().equals(dummyFloat.getClass().getName())){
            ownFTxt.setValue(value);
        }
        else{
            setText(value.toString());
        }
    }
}

