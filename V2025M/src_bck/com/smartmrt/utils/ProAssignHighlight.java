// $Id: ProAssignHighlight.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $
/*********************************************************
 * Created by SU SU
 * Date: Sep 26 2012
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

public class ProAssignHighlight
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
    Vector altColorPos_empty;
    boolean flag,flag_empty;
    static java.util.Date utilDate = new java.util.Date();
    static java.sql.Date sqlDate = new java.sql.Date(0);
    static Integer dummyInt = new Integer(0);
    static Float dummyFloat = new Float(0);
    static Boolean dummyBoolean = new Boolean(true);

    JCheckBox ownChkBox = new JCheckBox();
    JFormattedTextField ownFTxt;
    boolean turnOnRGB = true;

    static DateFormat formatter = new SimpleDateFormat ("dd/MM/yyyy"); 

    public ProAssignHighlight(Vector altColorPosition, Vector altColorPosition_empty,Vector centerCol, 
            JTable curTable,boolean flag_alt,boolean flag_alt_empty){
        altColorPos = altColorPosition;
        ownTable = curTable;
        centerColVec = centerCol;
        altColorPos_empty = altColorPosition_empty;
        flag = flag_alt;
        flag_empty = flag_alt_empty;
        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(1);
        digitFormat.setMinimumFractionDigits(1);

        ownFTxt = new JFormattedTextField(digitFormat);
        ownFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ownFTxt.setHorizontalAlignment(JTextField.RIGHT);

        designHighLightRow = null;

        
    }

    public ProAssignHighlight(Vector altColorPosition, Vector centerCol, JTable curTable, boolean RGBFlag){
        altColorPos = altColorPosition;
        ownTable = curTable;
        centerColVec = centerCol;
        turnOnRGB = RGBFlag;

        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(1);
        digitFormat.setMinimumFractionDigits(1);

        ownFTxt = new JFormattedTextField(digitFormat);
        ownFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ownFTxt.setHorizontalAlignment(JTextField.RIGHT);

        designHighLightRow = null;

    }

    public ProAssignHighlight(Vector altColorPosition, Vector centerCol, JTable curTable, boolean RGBFlag,
                                 Vector designForHighLight){
        altColorPos = altColorPosition;
        ownTable = curTable;
        centerColVec = centerCol;
        turnOnRGB = RGBFlag;

        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(1);
        digitFormat.setMinimumFractionDigits(1);

        ownFTxt = new JFormattedTextField(digitFormat);
        ownFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ownFTxt.setHorizontalAlignment(JTextField.RIGHT);

        designHighLightRow = designForHighLight;

    }

    public ProAssignHighlight(Vector altColorPosition, Vector centerCol, JTable curTable, boolean RGBFlag,
                                 Vector designForHighLight, int floatDecPlace){
        altColorPos = altColorPosition;
        ownTable = curTable;
        centerColVec = centerCol;
        turnOnRGB = RGBFlag;

        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(floatDecPlace);
        digitFormat.setMinimumFractionDigits(floatDecPlace);

        ownFTxt = new JFormattedTextField(digitFormat);
        ownFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ownFTxt.setHorizontalAlignment(JTextField.RIGHT);

        designHighLightRow = designForHighLight;
    }

    public Component getTableCellRendererComponent(JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        Component cell =
            super.getTableCellRendererComponent(table,value,isSelected, hasFocus,
                                                row, column);
        if(value.getClass().getName().equals(WHITECOLOR.getClass().getName())){
            if(turnOnRGB){
                this.setBackground((Color)value);
                if (isSelected) {
                    this.setBorder(BorderFactory.createMatteBorder(2,2,2,2,
                                   table.getSelectionBackground()));
                    
                    
                }
                else {
                    //check the range it row fall into
                    for(int i = 0; i < altColorPos.size(); i++){
                        int altPos = ((Integer)altColorPos.elementAt(i)).intValue();

                        //if(row <= altPos){
                            //int colorMode = i%2;

                            //if(colorMode == 0){
                                this.setBorder(BorderFactory.createMatteBorder(2,2,2,2,
                                               Color.WHITE));
                                if(designHighLightRow != null){
                                    for(int k=0; k < designHighLightRow.size(); k++){
                                        if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                            this.setBorder(BorderFactory.createMatteBorder(2,2,2,2,
                                                           HIGHLIGHT_A));
                                        }
                                    }
                                }
                           // }
//                            else{
//                                this.setBorder(BorderFactory.createMatteBorder(2,2,2,2,
//                                               VERYLIGHTGRAY));
//                                if(designHighLightRow != null){
//                                    for(int k=0; k < designHighLightRow.size(); k++){
//                                        if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
//                                            this.setBorder(BorderFactory.createMatteBorder(2,2,2,2,
//                                                           HIGHLIGHT_B));
//                                        }
//                                    }
//                                }
//                            }
                            break;
                       // }

                    }
                    
                
                    
                }
            }
            else{
                if (isSelected) {
                    this.setBackground(table.getSelectionBackground());
                    
                    
                }
                else {
                    //check the range it row fall into
                    for(int i = 0; i < altColorPos.size(); i++){
                        int altPos = ((Integer)altColorPos.elementAt(i)).intValue();

                        //if(row <= altPos){
                         //   int colorMode = i%2;

                           // if(colorMode == 0)
                        {
                                this.setBackground(WHITECOLOR);
                                if(designHighLightRow != null){
                                    for(int k=0; k < designHighLightRow.size(); k++){
                                        if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                            this.setBackground(HIGHLIGHT_A);
                                        }
                                    }
                                }
                            }
                         /*   else{
                                this.setBackground(VERYLIGHTGRAY);
                                if(designHighLightRow != null){
                                    for(int k=0; k < designHighLightRow.size(); k++){
                                        if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                            this.setBackground(HIGHLIGHT_B);
                                        }
                                    }
                                }
                            }
                            break;
                        }*/

                    }
                    
                    
                   
                    
                }
            }
        }
        else if(value.getClass().getName().equals(dummyBoolean.getClass().getName())){
            if(!isSelected){
                //check the range it row fall into
                for(int i = 0; i < altColorPos.size(); i++){
                    int altPos = ((Integer)altColorPos.elementAt(i)).intValue();

//                    if(row <= altPos){
//                        int colorMode = i%2;
//
//                        if(colorMode == 0)
                    {
                            ownChkBox.setBackground(WHITECOLOR);
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        ownChkBox.setBackground(HIGHLIGHT_A);
                                    }
                                }
                            }
                        }
                      /*  else{
                            ownChkBox.setBackground(VERYLIGHTGRAY);
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        ownChkBox.setBackground(HIGHLIGHT_B);
                                    }
                                }
                            }
                        }
                        break;
                    }*/

                }
            }
            else{
                ownChkBox.setBackground(table.getSelectionBackground());
                
               
            }
            ownChkBox.setForeground(Color.BLACK);
            ownChkBox.setHorizontalAlignment(CENTER);

            return ownChkBox;
        }
        else if(value.getClass().getName().equals(dummyFloat.getClass().getName())){
            if(!isSelected){
                //check the range it row fall into
                for(int i = 0; i < altColorPos.size(); i++){
                    int altPos = ((Integer)altColorPos.elementAt(i)).intValue();

//                    if(row <= altPos){
//                        int colorMode = i%2;
//
//                        if(colorMode == 0)
                    {
                            ownFTxt.setBackground(WHITECOLOR);
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        ownFTxt.setBackground(HIGHLIGHT_A);
                                    }
                                }
                            }
                        }
                        /*else{
                            ownFTxt.setBackground(VERYLIGHTGRAY);
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        ownFTxt.setBackground(HIGHLIGHT_B);
                                    }
                                }
                            }
                        }
                        break;
                    }*/

                }
                ownFTxt.setForeground(Color.BLACK);
            }
            else{
                ownFTxt.setBackground(table.getSelectionBackground());
                ownFTxt.setForeground(table.getSelectionForeground());
            }
            return ownFTxt;
        }
        else{
            if(!isSelected){
                for(int i = 0; i < altColorPos.size(); i++){
                    int altPos = ((Integer)altColorPos.elementAt(i)).intValue();
                    //String alltpos = ((String)altColorPos.elementAt(i)).toString();
                  //  if(row <= altPos){
                     //   int colorMode = i%2;
                  // if(value.equals("Loading..."))
                   //{
                    
                    if(value.equals("3322")||(value.equals("Loading...")))// if(altPos==altPos)// 
                        {
                            cell.setBackground(Color.CYAN);
                           // System.out.println("checkingflag: " +altPos +", whitecolor "+ column);
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        this.setBackground(HIGHLIGHT_A);
                                    }
                                }
                            }
                        }
                        else{
                            cell.setBackground(VERYLIGHTGRAY);
                         //   System.out.println("checkingflag: " +altPos +", light  ");
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        this.setBackground(HIGHLIGHT_B);
                                    }
                                }
                            }
                        }
//                    if(!value.equals("")){
//                                cell.setBackground(Color.yellow);
//                            }
                        break;
                    //}

                //}     
                }
                
                
    /*      boolean checkingflag=false;
          int altPos = 0,altPos_empty=0;
          for(int ii = 0; ii < altColorPos_empty.size(); ii++){
                altPos_empty = ((Integer)altColorPos_empty.elementAt(ii)).intValue();
//                //check the range it row fall into
                for(int i = 0; i < altColorPos.size(); i++){
                     altPos = ((Integer)altColorPos.elementAt(i)).intValue();
                     if(altPos_empty == altPos){
                         checkingflag=true;
                          cell.setBackground(Color.CYAN);
//                        if(value.equals("Loading....")){
//                             cell.setBackground(Color.blue);
//                        }
                          System.out.println("checkingflag: " +checkingflag);
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        this.setBackground(HIGHLIGHT_A);
                                    }
                                }
                            }
                            //break;
                     }
                
                }
                if(!checkingflag){
                    cell.setBackground(VERYLIGHTGRAY);
                    System.out.println("checkingflag: " +checkingflag +","+ altPos_empty);
                    if(designHighLightRow != null){
                        for(int k=0; k < designHighLightRow.size(); k++){
                            if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                this.setBackground(HIGHLIGHT_B);
                            }
                        }
                    }
                   
                }
                checkingflag=false;
               // break;
          }*/
                cell.setForeground(Color.BLACK);
            }   
        }

        
        
        /*            
        //set for start stop loading
        if(!isSelected){		
		    if(rowExist(row)){
		        cell.setBackground(Color.ORANGE);
		    }
		    else{
		        cell.setBackground(Color.GREEN);
		    }
                }
		else{
		    if(rowExist(row)){
		        cell.setBackground(Color.YELLOW);
		    }
		    else{
		        cell.setBackground(Color.PINK);
		    }			
		}
 */
        

        //set the alignment

        if(centerColVec != null){
            boolean foundFlag = false;
            for(int i=0; i < centerColVec.size(); i++){
                int centerCol = ((Integer)centerColVec.elementAt(i)).intValue();
                if(centerCol == column){
                    this.setHorizontalAlignment(CENTER);
                    foundFlag = true;
                    break;
                }
            }
            if(!foundFlag){
                if(value.getClass().getName().equals(dummyInt.getClass().getName()) || (value.getClass().getName().equals(dummyFloat.getClass().getName()))){
                    this.setHorizontalAlignment(RIGHT);
                }
                else{
                    this.setHorizontalAlignment(LEFT);
                }
            }

        }
        else{
            if((value.getClass().getName().equals(dummyInt.getClass().getName())) || (value.getClass().getName().equals(dummyFloat.getClass().getName()))){
                this.setHorizontalAlignment(RIGHT);
            }
            else{
                this.setHorizontalAlignment(LEFT);
            }
        }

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
