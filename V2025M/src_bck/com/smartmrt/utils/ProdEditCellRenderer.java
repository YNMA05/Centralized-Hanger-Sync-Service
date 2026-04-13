// $Id: ProdEditCellRenderer.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 20, 2004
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

public class ProdEditCellRenderer
    extends DefaultTableCellRenderer {

    JTable ownTable;

    static Color WHITECOLOR = Color.WHITE;
    static Color VERYLIGHTGRAY = new Color(250,250,205);
    static Color HIGHLIGHT_A = new Color(219,241,253);
    static Color HIGHLIGHT_B = new Color(189,232,255);

    Vector altColorPos;
    Vector centerColVec;
    Vector designHighLightRow;

    static java.util.Date utilDate = new java.util.Date();
    static java.sql.Date sqlDate = new java.sql.Date(0);
    static Integer dummyInt = new Integer(0);
    static Float dummyFloat = new Float(0);
    static Boolean dummyBoolean = new Boolean(true);

    JCheckBox ownChkBox = new JCheckBox();
    JFormattedTextField ownFTxt;
    JFormattedTextField ownFTxt2;
    boolean turnOnRGB = true;

    static DateFormat formatter = new SimpleDateFormat ("dd/MM/yyyy");


    public ProdEditCellRenderer(Vector altColorPosition, Vector centerCol, JTable curTable, boolean RGBFlag,
                                Vector designForHighLight, int floatDecPlace, int floatDecPlace2){
        //float 1 for the money and time related
        //float 2 for the production rate and eff% related

        altColorPos = altColorPosition;
        ownTable = curTable;
        centerColVec = centerCol;
        turnOnRGB = RGBFlag;

        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(floatDecPlace);
        digitFormat.setMinimumFractionDigits(floatDecPlace);

        NumberFormat digitFormat2 = NumberFormat.getNumberInstance();
        digitFormat2.setMaximumFractionDigits(floatDecPlace2);
        digitFormat2.setMinimumFractionDigits(floatDecPlace2);

        ownFTxt = new JFormattedTextField(digitFormat);
        ownFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ownFTxt.setHorizontalAlignment(JTextField.RIGHT);

        ownFTxt2 = new JFormattedTextField(digitFormat2);
        ownFTxt2.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ownFTxt2.setHorizontalAlignment(JTextField.RIGHT);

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

        if(value.getClass().getName().equals(dummyBoolean.getClass().getName())){
            if(!isSelected){
                //check the range it row fall into
                for(int i = 0; i < altColorPos.size(); i++){
                    int altPos = ((Integer)altColorPos.elementAt(i)).intValue();

                    if(row <= altPos){
                        int colorMode = i%2;

                        if(colorMode == 0){
                            ownChkBox.setBackground(WHITECOLOR);
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        ownChkBox.setBackground(HIGHLIGHT_A);
                                    }
                                }
                            }
                        }
                        else{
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
                    }

                }

                if(altColorPos.size() == 0){
                    ownChkBox.setBackground(WHITECOLOR);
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

                    if(row <= altPos){
                        int colorMode = i%2;

                        if(colorMode == 0){
                            ownFTxt.setBackground(WHITECOLOR);
                            ownFTxt2.setBackground(WHITECOLOR);
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        ownFTxt.setBackground(HIGHLIGHT_A);
                                        ownFTxt2.setBackground(HIGHLIGHT_A);
                                    }
                                }
                            }
                        }
                        else{
                            ownFTxt.setBackground(VERYLIGHTGRAY);
                            ownFTxt2.setBackground(VERYLIGHTGRAY);
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        ownFTxt.setBackground(HIGHLIGHT_B);
                                        ownFTxt2.setBackground(HIGHLIGHT_B);
                                    }
                                }
                            }
                        }
                        break;
                    }

                }
                ownFTxt.setForeground(Color.BLACK);
                ownFTxt2.setForeground(Color.BLACK);
                if(altColorPos.size() == 0){
                    ownFTxt.setBackground(WHITECOLOR);
                    ownFTxt2.setBackground(WHITECOLOR);
                }
            }
            else{
                ownFTxt.setBackground(table.getSelectionBackground());
                ownFTxt.setForeground(table.getSelectionForeground());
                ownFTxt2.setBackground(table.getSelectionBackground());
                ownFTxt2.setForeground(table.getSelectionForeground());
            }
            return ( ((column == 14) || (column == 15))? ownFTxt2: ownFTxt );
        }
        else{
            if(!isSelected){
                //check the range it row fall into
                for(int i = 0; i < altColorPos.size(); i++){
                    int altPos = ((Integer)altColorPos.elementAt(i)).intValue();

                    if(row <= altPos){
                        int colorMode = i%2;

                        if(colorMode == 0){
                            cell.setBackground(WHITECOLOR);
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
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        this.setBackground(HIGHLIGHT_B);
                                    }
                                }
                            }
                        }
                        break;
                    }

                }
                cell.setForeground(Color.BLACK);
            }
        }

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
                if(value.getClass().getName().equals(dummyInt.getClass().getName())){
                    this.setHorizontalAlignment(RIGHT);
                }
                else{
                    this.setHorizontalAlignment(LEFT);
                }
            }

        }
        else{
            if(value.getClass().getName().equals(dummyInt.getClass().getName())){
                this.setHorizontalAlignment(RIGHT);
            }
            else{
                this.setHorizontalAlignment(LEFT);
            }
        }

        return cell;
    }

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
            ownFTxt2.setValue(value);
        }
        else{
            setText(value.toString());
        }
    }
}
