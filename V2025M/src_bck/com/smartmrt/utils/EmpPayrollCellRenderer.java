// $Id: EmpPayrollCellRenderer.java,v 1.5 2006/01/24 01:32:18 Singapore Machinery Exp $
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

public class EmpPayrollCellRenderer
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
    static java.sql.Timestamp sqlTimestamp = new java.sql.Timestamp(0);
    static Integer dummyInt = new Integer(0);
    static Float dummyFloat = new Float(0);
    static Boolean dummyBoolean = new Boolean(true);

    JCheckBox ownChkBox = new JCheckBox();
    JFormattedTextField MoneyFTxt;
    JFormattedTextField SAMFTxt;
    JFormattedTextField PcsRateFTxt;
    JFormattedTextField AvgEffFTxt;

    boolean turnOnRGB = true;

    static DateFormat formatter = new SimpleDateFormat ("dd/MM/yyyy");
    static SimpleDateFormat startEndFormatter = new SimpleDateFormat ("dd/MM/yyyy HH:mm:ss");

    public EmpPayrollCellRenderer(Vector altColorPosition, Vector centerCol, JTable curTable, boolean RGBFlag,
                                  Vector designForHighLight, int MoneyDecPlace, int SAMDecPlace, int PcsRateDecPlace){
        //float 1 for the money and time related
        //float 2 for the production rate and eff% related

        altColorPos = altColorPosition;
        ownTable = curTable;
        centerColVec = centerCol;
        turnOnRGB = RGBFlag;

        NumberFormat moneyFormat = NumberFormat.getNumberInstance();
        moneyFormat.setMaximumFractionDigits(MoneyDecPlace);
        moneyFormat.setMinimumFractionDigits(MoneyDecPlace);

        NumberFormat SAMFormat = NumberFormat.getNumberInstance();
        SAMFormat.setMaximumFractionDigits(SAMDecPlace);
        SAMFormat.setMinimumFractionDigits(SAMDecPlace);

        NumberFormat PcsRateFormat = NumberFormat.getNumberInstance();
        PcsRateFormat.setMaximumFractionDigits(PcsRateDecPlace);
        PcsRateFormat.setMinimumFractionDigits(PcsRateDecPlace);

        NumberFormat AvgEffFormat = NumberFormat.getNumberInstance();
        AvgEffFormat.setMaximumFractionDigits(1);
        AvgEffFormat.setMinimumFractionDigits(1);

        MoneyFTxt = new JFormattedTextField(moneyFormat);
        MoneyFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        MoneyFTxt.setHorizontalAlignment(JTextField.RIGHT);

        SAMFTxt = new JFormattedTextField(SAMFormat);
        SAMFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        SAMFTxt.setHorizontalAlignment(JTextField.RIGHT);

        PcsRateFTxt = new JFormattedTextField(PcsRateFormat);
        PcsRateFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        PcsRateFTxt.setHorizontalAlignment(JTextField.RIGHT);

        AvgEffFTxt = new JFormattedTextField(AvgEffFormat);
        AvgEffFTxt.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        AvgEffFTxt.setHorizontalAlignment(JTextField.RIGHT);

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

                        if(row <= altPos){
                            int colorMode = i%2;

                            if(colorMode == 0){
                                this.setBorder(BorderFactory.createMatteBorder(2,2,2,2,
                                               WHITECOLOR));
                                if(designHighLightRow != null){
                                    for(int k=0; k < designHighLightRow.size(); k++){
                                        if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                            this.setBorder(BorderFactory.createMatteBorder(2,2,2,2,
                                                           HIGHLIGHT_A));
                                        }
                                    }
                                }
                            }
                            else{
                                this.setBorder(BorderFactory.createMatteBorder(2,2,2,2,
                                               VERYLIGHTGRAY));
                                if(designHighLightRow != null){
                                    for(int k=0; k < designHighLightRow.size(); k++){
                                        if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                            this.setBorder(BorderFactory.createMatteBorder(2,2,2,2,
                                                           HIGHLIGHT_B));
                                        }
                                    }
                                }
                            }
                            break;
                        }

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

                        if(row <= altPos){
                            int colorMode = i%2;

                            if(colorMode == 0){
                                this.setBackground(WHITECOLOR);
                                if(designHighLightRow != null){
                                    for(int k=0; k < designHighLightRow.size(); k++){
                                        if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                            this.setBackground(HIGHLIGHT_A);
                                        }
                                    }
                                }
                            }
                            else{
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
                        }

                    }
                }
            }
        }
        else if(value.getClass().getName().equals(dummyBoolean.getClass().getName())){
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
                            MoneyFTxt.setBackground(WHITECOLOR);
                            SAMFTxt.setBackground(WHITECOLOR);
                            PcsRateFTxt.setBackground(WHITECOLOR);
                            AvgEffFTxt.setBackground(WHITECOLOR);

                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        MoneyFTxt.setBackground(HIGHLIGHT_A);
                                        SAMFTxt.setBackground(HIGHLIGHT_A);
                                        PcsRateFTxt.setBackground(HIGHLIGHT_A);
                                        AvgEffFTxt.setBackground(HIGHLIGHT_A);
                                    }
                                }
                            }
                        }
                        else{
                            MoneyFTxt.setBackground(VERYLIGHTGRAY);
                            SAMFTxt.setBackground(VERYLIGHTGRAY);
                            PcsRateFTxt.setBackground(VERYLIGHTGRAY);
                            AvgEffFTxt.setBackground(VERYLIGHTGRAY);

                            if(designHighLightRow != null){
                                for(int k=0; k < designHighLightRow.size(); k++){
                                    if(((Integer)designHighLightRow.elementAt(k)).intValue() == row){
                                        MoneyFTxt.setBackground(HIGHLIGHT_B);
                                        SAMFTxt.setBackground(HIGHLIGHT_B);
                                        PcsRateFTxt.setBackground(HIGHLIGHT_B);
                                        AvgEffFTxt.setBackground(HIGHLIGHT_B);
                                    }
                                }
                            }
                        }
                        break;
                    }

                }
                MoneyFTxt.setForeground(Color.BLACK);
                SAMFTxt.setForeground(Color.BLACK);
                PcsRateFTxt.setForeground(Color.BLACK);
                AvgEffFTxt.setForeground(Color.BLACK);
            }
            else{
                MoneyFTxt.setBackground(table.getSelectionBackground());
                MoneyFTxt.setForeground(table.getSelectionForeground());
                SAMFTxt.setBackground(table.getSelectionBackground());
                SAMFTxt.setForeground(table.getSelectionForeground());
                PcsRateFTxt.setBackground(table.getSelectionBackground());
                PcsRateFTxt.setForeground(table.getSelectionForeground());
                AvgEffFTxt.setBackground(table.getSelectionBackground());
                AvgEffFTxt.setForeground(table.getSelectionForeground());
            }

            Component rtnComp = null;
            if(column == 14 || column == 17 || column == 20){
                rtnComp = PcsRateFTxt; //pcsRate
                
            }
            /*
            else if(column == 16){
                rtnComp = SAMFTxt;
            }
            */
            else if(column == 19){
                rtnComp = AvgEffFTxt;
            }

            else{
                rtnComp = MoneyFTxt; //money decimal
            }

            return rtnComp;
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
                else if(column == 11){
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
            else if(column == 11){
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
        else if(value.getClass().getName().equals(sqlTimestamp.getClass().getName())){
            //System.out.println("formating object:"+value.toString());
            setText(startEndFormatter.format(value));
        }
        else if(value.getClass().getName().equals(WHITECOLOR.getClass().getName())){
            setText("");
        }
        else if(value.getClass().getName().equals(dummyBoolean.getClass().getName())){
            ownChkBox.setSelected(((Boolean)value).booleanValue());
        }
        else if(value.getClass().getName().equals(dummyFloat.getClass().getName())){
            MoneyFTxt.setValue(value);
            SAMFTxt.setValue(value);
            PcsRateFTxt.setValue(value);
            AvgEffFTxt.setValue(value);
        }
        else{
            setText(value.toString());
        }
    }
}
