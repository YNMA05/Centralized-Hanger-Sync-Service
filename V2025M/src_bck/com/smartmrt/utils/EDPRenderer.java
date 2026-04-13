// $Id: EDPRenderer.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $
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
import javax.swing.JFormattedTextField;
import javax.swing.JTextField;
import java.text.NumberFormat;

public class EDPRenderer
    extends DefaultTableCellRenderer {

    JTable ownTable;

    static Color WHITECOLOR = Color.WHITE;
    static Color WHITECOLOR2 = new Color(240,240,240);
    static Color VERYLIGHTGRAY = new Color(250,250,205);
    static Color VERYLIGHTGRAY2 = new Color(235,235,135);
    static Color HIGHLIGHT_A = new Color(219,241,253);
    static Color HIGHLIGHT_A2 = new Color(209,231,243);
    static Color HIGHLIGHT_B = new Color(189,232,255);
    static Color HIGHLIGHT_B2 = new Color(179,222,245);

    Vector altColorPos;
    Vector centerColVec;
    Vector designHighLightRow;

    static Integer dummyInt = new Integer(0);
    static Float dummyFloat = new Float(0);

    JFormattedTextField ownFTxt;

    public EDPRenderer(Vector altColorPosition, Vector centerCol, JTable curTable){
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

    public EDPRenderer(Vector altColorPosition, Vector centerCol, JTable curTable,
                       Vector designForHighLight){
        altColorPos = altColorPosition;
        ownTable = curTable;
        centerColVec = centerCol;

        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(1);
        digitFormat.setMinimumFractionDigits(1);

        ownFTxt = new JFormattedTextField(digitFormat);
        ownFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ownFTxt.setHorizontalAlignment(JTextField.RIGHT);

        designHighLightRow = designForHighLight;
    }

    public EDPRenderer(Vector altColorPosition, Vector centerCol, JTable curTable,
                       Vector designForHighLight, int floatDecPlace){
        altColorPos = altColorPosition;
        ownTable = curTable;
        centerColVec = centerCol;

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


        if(value.getClass().getName().equals(dummyFloat.getClass().getName())){
            if(!isSelected){
                //check the range it row fall into
                for(int i = 0; i < altColorPos.size(); i++){
                    int altPos = ((Integer)altColorPos.elementAt(i)).intValue();

                    if(row <= altPos){
                        int colorMode = i%2;

                        if(colorMode == 0){
                            ownFTxt.setBackground(WHITECOLOR);
                            if( (column >=7 && column <=10) ||
                                    (column >=15)){
                                ownFTxt.setBackground(WHITECOLOR2);
                            }
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        ownFTxt.setBackground(HIGHLIGHT_A);
                                        if( (column >=7 && column <=10) ||
                                                (column >=15)){
                                            ownFTxt.setBackground(HIGHLIGHT_A2);
                                        }

                                    }
                                }
                            }
                        }
                        else{
                            ownFTxt.setBackground(VERYLIGHTGRAY);
                            if( (column >=7 && column <=10) ||
                                    (column >=15)){
                                ownFTxt.setBackground(VERYLIGHTGRAY2);
                            }
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        ownFTxt.setBackground(HIGHLIGHT_B);
                                        if( (column >=7 && column <=10) ||
                                                (column >=15)){
                                            ownFTxt.setBackground(HIGHLIGHT_B2);
                                        }
                                    }
                                }
                            }
                        }
                        break;
                    }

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
                //check the range it row fall into
                for(int i = 0; i < altColorPos.size(); i++){
                    int altPos = ((Integer)altColorPos.elementAt(i)).intValue();

                    if(row <= altPos){
                        int colorMode = i%2;

                        if(colorMode == 0){
                            cell.setBackground(WHITECOLOR);
                            if( (column >=7 && column <=10) ||
                                    (column >=15)){
                                cell.setBackground(WHITECOLOR2);
                            }
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        this.setBackground(HIGHLIGHT_A);
                                        if( (column >=7 && column <=10) ||
                                                (column >=15)){
                                            this.setBackground(HIGHLIGHT_A2);
                                        }
                                    }
                                }
                            }
                        }
                        else{
                            cell.setBackground(VERYLIGHTGRAY);
                            if( (column >=7 && column <=10) ||
                                    (column >=15)){
                                cell.setBackground(VERYLIGHTGRAY2);
                            }
                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        this.setBackground(HIGHLIGHT_B);
                                        if( (column >=7 && column <=10) ||
                                                (column >=15)){
                                            this.setBackground(HIGHLIGHT_B2);
                                        }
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
        else if(value.getClass().getName().equals(dummyFloat.getClass().getName())){
            ownFTxt.setValue(value);
        }
        else{
            setText(value.toString());
        }
    }
}
