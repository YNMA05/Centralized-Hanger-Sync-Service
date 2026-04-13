// $Id: EmpProd.java,v 1.4 2006/01/19 00:56:06 Singapore Machinery Exp $
//CLIENT GUI MODIFY ON 2012/09/13 &14
/*********************************************************
 * Created by Singapore Machinery
 * Date: 15 April 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 *********************************************************/
package com.smartmrt.production;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.sql.*;  //import all the JDBC classes
import java.text.SimpleDateFormat;
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class EmpProd extends JFrame
        implements ActionListener, WindowListener {
    JFrame MainFrame;
    
    static int tableWidth = 750;
    static int tableHeight = 300;
    
    JRadioButton viewByDesignJRB;
    JRadioButton combineColorSizeJRB, combineColorJRB, combineSizeJRB, sepColorSizeJRB;
    ButtonGroup radioGrp;
    
    JCheckBox combineDateJCB;
    JCheckBox combineShiftJCB;
    JCheckBox combineStationJCB;
    
    Vector colNameVec = new Vector();
    Vector empProdVec = new Vector();  // used the store the actual display Vector in the EmpProdTable
    Vector empProdTmpVec = new Vector(); //Temporary store the data from database
    
    JTextField EmpIDTxt, EmpNameTxt, OpCodeTxt, OpDescTxt, StdRateTxt;
    JTable EmpProdTable;
    MyTableModel EmpProdTableModel;
    
    JTextField totalNormTxt, totalOTTxt, grandTotalTxt;
    String designCodeValue ;

    JScrollPane EmpProdTableSclPane;
    JButton closeButton;
    JButton EditButton;
    JButton EmpInspButton;
    
    float StdProdRatePerHour = 0;
    
    Vector designCodeVec; //store the list of designCode selected to calculate the opEff
    Vector MONOColSize_Vec;       //corresponding MO with the design (see above)
    Vector prodDateVec; //store the date list for which is support to calculate
    String shiftNum;
    
    // ------ database query ---------
    String m_production = "SELECT P.MONo AS MONO, P.DesignCode AS DSNCODE, P.DesignColor AS DSNCOLOR, "
                         +"C.RGB AS RGB, P.DesignSize AS DSNSIZE "+
                          "FROM  Production P, Color_DB C WHERE "+
                          "P.MONO like ? AND P.Designcolor like ? AND P.designsize like ? AND  P.DesignColor=C.Color "+
                          "ORDER BY P.MONo, P.DesignColor, P.DesignSize ";
    
    String dsncode_production = "SELECT P.MONo AS MONO, P.DesignCode AS DSNCODE, P.DesignColor AS DSNCOLOR, "
                           + "C.RGB AS RGB, P.DesignSize AS DSNSIZE "+
                          "FROM  Production P, Color_DB C WHERE "+
                          "P.DesignCode like ? AND  P.DesignColor=C.Color "+
                          "ORDER BY P.MONo, P.DesignColor, P.DesignSize ";
            
   String viewEmpProdQuery ="SELECT E.CurWkDate, E.Shift, E.StationID, "+
            "P.MONo, P.DesignCode, P.DesignColor, C.RGB, P.DesignSize, E.PieceCnt "+
            "FROM CLIENTDB.DBO.PREV_EWL E INNER JOIN ONLINEBTREKDB.DBO.Production P ON E.ProdID=P.ProdID "
           + "INNER JOIN ONLINEBTREKDB.DBO.Color_DB C ON P.DesignColor=C.Color "+
            "AND E.CurWkDate >= ? AND E.CurWkDate < ? AND E.ProdLine=? AND "+
            "E.Shift like ? AND E.OpCode=? AND E.EmpID=? AND " +
            "P.MONO like ? AND P.Designcolor like ? AND P.designsize like ? AND "+
            "E.PieceCnt > 0 "+
            "ORDER BY E.CurWkDate, E.Shift, E.StationID, P.MONo, P.DesignColor, P.DesignSize";
    
   String viewEmpProdQueryByDesign = "SELECT E.CurWkDate, E.Shift, E.StationID, "+
            "P.MONo, P.DesignCode, P.DesignColor, C.RGB, P.DesignSize, E.PieceCnt "+
            "FROM CLIENTDB.DBO.PREV_EWL E INNER JOIN ONLINEBTREKDB.DBO.Production P ON E.ProdID=P.ProdID "
          + "INNER JOIN ONLINEBTREKDB.DBO.Color_DB C ON P.DesignColor=C.Color "+
            "WHERE E.CurWkDate >= ? AND E.CurWkDate < ? AND E.ProdLine=? AND "+
            "E.Shift like ? AND E.OpCode=? AND E.EmpID=? AND E.DesignCode=? AND "+
            "E.PieceCnt > 0 "+
            "ORDER BY E.CurWkDate, E.Shift, E.StationID, P.MONo, P.DesignColor, P.DesignSize";
   String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE, OrderQtty FROM BKProduction WHERE DESIGNSIZE=? ";
    
    static PreparedStatement psViewEmpProdQuery;
    static PreparedStatement psViewEmpProdQueryByDesign;
    static PreparedStatement psm_production,psdsncode_production;
    static PreparedStatement psbkProd;
    //constructor
    
    public EmpProd(){
        super(BTrek.getRBString("EPSFrameTitle"));
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        MainFrame = this;
        
        initVar();
        createContent();
        pack();
        
        int frameWidth = MainFrame.getWidth();
        int frameHeight = MainFrame.getHeight();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                frameWidth,
                frameHeight);
    }
    
    /********************************************************
     * initialise local variables
     ********************************************************/
    private void initVar(){
        colNameVec.add(BTrek.getRBString("TCDate"));
        colNameVec.add(BTrek.getRBString("TCWSShift"));
        colNameVec.add(BTrek.getRBString("TCELStn"));
        colNameVec.add(BTrek.getRBString("TCMONo"));
        colNameVec.add(BTrek.getRBString("TCMODesign"));
        colNameVec.add(BTrek.getRBString("TDsnColor"));
        colNameVec.add(" ");
       // colNameVec.add(BTrek.getRBString("TCCSDBSize"));
        colNameVec.add(BTrek.getRBString("TArticleSize"));
        colNameVec.add(BTrek.getRBString("SDBCodeShort"));
        colNameVec.add(BTrek.getRBString("SsizeDBCodeShort"));
        colNameVec.add(BTrek.getRBString("TCProdNormAmt"));
        colNameVec.add(BTrek.getRBString("TCProdOTAmt"));
        colNameVec.add(BTrek.getRBString("TCProdTotalAmt"));
        
        //execute the prestatement
        try{
            psViewEmpProdQuery = BTrek.getDB().getPreStat(viewEmpProdQuery);
            psViewEmpProdQueryByDesign = BTrek.getDB().getPreStat(viewEmpProdQueryByDesign);
            psm_production = BTrek.getMasterDB().getPreStat(m_production);
            psdsncode_production=BTrek.getMasterDB().getPreStat(dsncode_production);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,ex2, BTrek.getRBString("Message"), 1);
        }
    }
    /**********************************************************************
     * main function call of this class that creates the GUI interface for
     * main code database access
     **********************************************************************/
    private void createContent(){
        // --------- building OpCode display ---------------
        EmpIDTxt = new JTextField();
        EmpIDTxt.setEditable(false);
        
        EmpNameTxt = new JTextField();
        EmpNameTxt.setEditable(false);
        
        OpCodeTxt = new JTextField();
        OpCodeTxt.setEditable(false);
        
        OpDescTxt = new JTextField();
        OpDescTxt.setEditable(false);
        
        StdRateTxt = new JTextField();
        StdRateTxt.setEditable(false);
        StdRateTxt.setHorizontalAlignment(JTextField.RIGHT);
        
        totalNormTxt = new JTextField();
        totalNormTxt.setEditable(false);
        totalNormTxt.setHorizontalAlignment(JTextField.RIGHT);
        
        totalOTTxt = new JTextField();
        totalOTTxt.setEditable(false);
        totalOTTxt.setHorizontalAlignment(JTextField.RIGHT);
        
        grandTotalTxt = new JTextField();
        grandTotalTxt.setEditable(false);
        grandTotalTxt.setHorizontalAlignment(JTextField.RIGHT);
        
        FormLayout OpLayout = new FormLayout("P, 2dlu, 60dlu, 1dlu, 100dlu, 5dlu, "+
                "P, 2dlu, 40dlu, 5dlu, P, 2dlu, 40dlu",
                "P, 1dlu, P");
        PanelBuilder OpBuilder = new PanelBuilder(OpLayout);
        CellConstraints cc = new CellConstraints();
        OpBuilder.addLabel(BTrek.getRBString("ELEmpIDNName"), cc.xy(1,1));
        OpBuilder.add(EmpIDTxt, cc.xy(3,1));
        OpBuilder.add(EmpNameTxt, cc.xy(5,1));
        OpBuilder.addLabel(BTrek.getRBString("ODBOpCodeNDesc"), cc.xy(1,3));
        OpBuilder.add(OpCodeTxt, cc.xy(3,3));
        OpBuilder.add(OpDescTxt, cc.xy(5,3));
        OpBuilder.addLabel(BTrek.getRBString("ProdTotalNTAmt"), cc.xy(7,1));
        OpBuilder.add(totalNormTxt, cc.xy(9,1));
        OpBuilder.addLabel(BTrek.getRBString("ProdTotalOTAmt"), cc.xy(7,3));
        OpBuilder.add(totalOTTxt, cc.xy(9,3));
        OpBuilder.addLabel(BTrek.getRBString("ProdGrandTotal"), cc.xy(11,3));
        OpBuilder.add(grandTotalTxt, cc.xy(13,3));
        OpBuilder.getPanel().setBackground(new Color(220,215,200));
        OpBuilder.getPanel().setBorder(new EmptyBorder(5,5,5,5));
        // --------- building Material part table ---------------
        EmpProdTable = new JTable();
        EmpProdTableSclPane = new JScrollPane(EmpProdTable);
        EmpProdTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        EmpProdTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        EmpProdTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                Color.LIGHT_GRAY));
        EmpProdTableSclPane.getViewport().setBackground(Color.WHITE);
        // ----------- create the view option pane ---------------
        viewByDesignJRB = new JRadioButton(BTrek.getRBString("ProdGrpDesign"));
        viewByDesignJRB.addActionListener(this);
        viewByDesignJRB.setEnabled(false);
        combineColorSizeJRB = new JRadioButton(BTrek.getRBString("ProdGrpMO"));
        combineColorSizeJRB.addActionListener(this);
        combineColorSizeJRB.setEnabled(false);
        combineColorJRB = new JRadioButton(BTrek.getRBString("ProdGrpColor"));
        combineColorJRB.addActionListener(this);
        combineColorJRB.setEnabled(false);
        combineSizeJRB = new JRadioButton(BTrek.getRBString("ProdGrpSize"));
        combineSizeJRB.addActionListener(this);
        combineColorJRB.setEnabled(false);
        sepColorSizeJRB = new JRadioButton(BTrek.getRBString("ProdAllCS"));
        sepColorSizeJRB.addActionListener(this);
        combineDateJCB = new JCheckBox(BTrek.getRBString("EPSCombDate"));
        combineDateJCB.addActionListener(this);
        combineShiftJCB = new JCheckBox(BTrek.getRBString("EPSCombShift"));
        combineShiftJCB.addActionListener(this);
        combineStationJCB = new JCheckBox(BTrek.getRBString("EPSCombStn"));
        combineStationJCB.addActionListener(this);
        radioGrp = new ButtonGroup();
        radioGrp.add(viewByDesignJRB);
        radioGrp.add(combineColorSizeJRB);
        radioGrp.add(combineColorJRB);
        radioGrp.add(combineSizeJRB);
        radioGrp.add(sepColorSizeJRB);
        sepColorSizeJRB.setSelected(true);
        EmpInspButton = new JButton(BTrek.getRBString("SubMEmpInsp"));
        EmpInspButton.addActionListener(this);
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        FormLayout prodForm = new FormLayout("5dlu, P, 5dlu",
                "3dlu, P, 0dlu, P, 0dlu, P, 0dlu, P, C:7dlu, P, 3dlu, P, 0dlu, "+
                "P, 0dlu, P, 0dlu, P, 0dlu, P, 5dlu "+
                "10dlu:G,P,15dlu,P,15dlu P, 3dlu"
                );
        PanelBuilder prodBuilder = new PanelBuilder(prodForm);
        prodBuilder.addSeparator(BTrek.getRBString("ProdViewOption"), cc.xy(2,2));
        prodBuilder.add(combineDateJCB, cc.xy(2,4));
        prodBuilder.add(combineShiftJCB, cc.xy(2,6));
        prodBuilder.add(combineStationJCB, cc.xy(2,8));
        prodBuilder.addSeparator("",cc.xy(2,8));
        prodBuilder.add(viewByDesignJRB, cc.xy(2,10));
        prodBuilder.addLabel("<HTML><Strong>"+BTrek.getRBString("ProdGrpWMO")+"</Strong></HTML>", cc.xy(2,12));
        prodBuilder.add(combineColorSizeJRB, cc.xy(2,14));
        prodBuilder.add(combineColorJRB, cc.xy(2,16));
        prodBuilder.add(combineSizeJRB, cc.xy(2,18));
        prodBuilder.add(sepColorSizeJRB, cc.xy(2,20));
        prodBuilder.add(EmpInspButton, cc.xy(2,25));
        prodBuilder.add(closeButton, cc.xy(2,27));
        prodBuilder.getPanel().setBorder(new MatteBorder(0,1,0,0,
                Color.LIGHT_GRAY));
        
        FormLayout noteForm = new FormLayout("10dlu,P,10dlu","5dlu,P,5dlu");
        PanelBuilder noteBuilder = new PanelBuilder(noteForm);
        noteBuilder.getPanel().setBackground(new Color(220,215,200));
        // ---------- assemble all component ----------------
        FormLayout EmpProdLayout = new FormLayout("F:P:G,P",
                "P,F:P:G,P");
        PanelBuilder EmpProdBuilder = new PanelBuilder(EmpProdLayout);
        EmpProdBuilder.add(OpBuilder.getPanel(), cc.xy(1,1));
        EmpProdBuilder.add(EmpProdTableSclPane, cc.xy(1,2));
        EmpProdBuilder.add(noteBuilder.getPanel(), cc.xy(1,3));
        EmpProdBuilder.add(prodBuilder.getPanel(), cc.xywh(2,1,1,3));
        Container contentPane = MainFrame.getContentPane();
        contentPane.add(EmpProdBuilder.getPanel());
    }
    
    // retrive data from database
    private void displayTable(){
        empProdTmpVec.clear();
        try{
            java.util.Date startDate = null;
            java.util.Date endDate = null;
            GregorianCalendar calTmp = new GregorianCalendar();
            String MONOValue="", COLORValue="", SIZEValue="";
            Vector resultSet=null;
            
            for(int k = 0; k < prodDateVec.size(); k++){
                Vector curRow = (Vector)prodDateVec.elementAt(k);
                startDate = (java.util.Date)curRow.elementAt(0);
                endDate = (java.util.Date)curRow.elementAt(1);
                
                calTmp.setTime(endDate);
                calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
                endDate = calTmp.getTime();
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year eg.2013
                String mm= d.substring(5, 7); 
                String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                
                if(designCodeVec.size() == 0){
                    psViewEmpProdQuery.setDate(1, new java.sql.Date(startDate.getTime())); //Start Date
                    psViewEmpProdQuery.setDate(2, new java.sql.Date(endDate.getTime())); //End Date
                    
                    for(int i=0; i < MONOColSize_Vec.size(); i++)
                    {
                        MONOValue = ((Vector)MONOColSize_Vec.elementAt(i)).elementAt(0).toString();
                        COLORValue = ((Vector)MONOColSize_Vec.elementAt(i)).elementAt(1).toString();
                        SIZEValue = ((Vector)MONOColSize_Vec.elementAt(i)).elementAt(2).toString();
                        String  prodid = MONOValue+COLORValue+SIZEValue;
                        
                         if(designCodeVec.size() == 0)
                         {
                             resultSet = BTrek.get_empdata().viewbycolor_size_empProSummary(filename, startDate,endDate, 
                             MONOValue,COLORValue,SIZEValue,OpCodeTxt.getText(),EmpIDTxt.getText());
                         }
                        //add all new rows in resultSet to empProdTmpVec
                        for(int m=0; m < resultSet.size(); m++){
                            psbkProd.setString(1, ((Vector)resultSet.elementAt(m)).elementAt(7).toString());
                            Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                            Vector getsize = new Vector();
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(0).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(1).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(2).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(3).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(4).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(5).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(6).toString());
                            getsize.add(((Vector)bkprod.elementAt(0)).elementAt(0).toString());
                            getsize.add(((Vector)bkprod.elementAt(0)).elementAt(1).toString());
                            getsize.add(((Vector)bkprod.elementAt(0)).elementAt(2).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(8).toString());
                            empProdTmpVec.add(getsize);
                           //empProdTmpVec.add(resultSet.elementAt(m));
                        }
                    }
                } 
                else
                {
                    psViewEmpProdQueryByDesign.setDate(1, new java.sql.Date(startDate.getTime())); //Start Date
                    psViewEmpProdQueryByDesign.setDate(2, new java.sql.Date(endDate.getTime())); //End Date
                    
                    for(int i=0; i < designCodeVec.size(); i++){
                        designCodeValue = designCodeVec.elementAt(i).toString();
                        psViewEmpProdQueryByDesign.setString(7, designCodeValue);  //designCode
                        resultSet = BTrek.get_empdata().viewbydesigncode_empProSummary(filename, startDate,endDate, 
                                MONOValue,COLORValue,SIZEValue,designCodeValue,OpCodeTxt.getText(),EmpIDTxt.getText());
//                        //add all new rows in resultSet to empProdTmpVec
                        for(int m=0; m < resultSet.size(); m++){
                            psbkProd.setString(1, ((Vector)resultSet.elementAt(m)).elementAt(7).toString());
                            Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                            Vector getsize = new Vector();
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(0).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(1).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(2).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(3).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(4).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(5).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(6).toString());
                            getsize.add(((Vector)bkprod.elementAt(0)).elementAt(0).toString());
                            getsize.add(((Vector)bkprod.elementAt(0)).elementAt(1).toString());
                            getsize.add(((Vector)bkprod.elementAt(0)).elementAt(2).toString());
                            getsize.add(((Vector)resultSet.elementAt(m)).elementAt(8).toString());
                            empProdTmpVec.add(getsize);
                        }
                    }
                }
            }
            //sort and combine data of normal and overtime shift into single-row data
            empProdTmpVec = combine_Norm_OT_Data(empProdTmpVec,MONOValue , COLORValue, SIZEValue);
            //display the table according to the option chosen
            displayTableByOption();
            //calculate total production in normal shift, overtime and overall production
            // do it here so that it only calculation once (without having to do it again if view option is selected)
            int totalNorm = 0;
            int totalOT = 0;
            int grandTotal = 0;
            for(int i=0; i < EmpProdTable.getRowCount(); i++){
                totalNorm += ((Integer)EmpProdTable.getValueAt(i, 10)).intValue();
                totalOT += ((Integer)EmpProdTable.getValueAt(i, 11)).intValue();
                grandTotal += ((Integer)EmpProdTable.getValueAt(i, 12)).intValue();
            }
            totalNormTxt.setText(String.valueOf(totalNorm));
            totalOTTxt.setText(String.valueOf(totalOT));
            grandTotalTxt.setText(String.valueOf(grandTotal));
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(MainFrame, "EmpProd: displayTable()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
        //debugging
    }
    
    private Vector combine_Norm_OT_Data(Vector inputData,String monovalue, String colorvalue,
        String sizevalue){
        Vector outputData = new Vector();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        // foundFlag is true if the overtime or normal data has found the similar entry to combine
        boolean foundFlag = false;
        String prodid = monovalue+colorvalue+sizevalue;
        
        try{
            for(int i=0; i < inputData.size(); i++){
                Vector ipRowVec=(Vector)inputData.elementAt(i);
               
                java.util.Date ipWkDate = (java.util.Date)(simpleDateFormat.parse(ipRowVec.elementAt(0).toString()));
                int ipShift = Integer.parseInt(ipRowVec.elementAt(1).toString());
                int ipSt = Integer.parseInt(ipRowVec.elementAt(2).toString());
                String ipMONo = ipRowVec.elementAt(3).toString();
                String ipDesignCode = ipRowVec.elementAt(4).toString();
                String ipColor =ipRowVec.elementAt(5).toString();
                int ipRGB =Integer.parseInt(ipRowVec.elementAt(6).toString());
                String ipSize =ipRowVec.elementAt(7).toString();
                String ipsetid=ipRowVec.elementAt(8).toString();
                String ipsetsizeid=ipRowVec.elementAt(9).toString();
                Integer pcsCnt = new Integer(ipRowVec.elementAt(10).toString());
                
                int ipShiftNum = ipShift;
                if(ipShift >= 100){
                    ipShiftNum = ipShift/100;
                }
                foundFlag = false;
                for(int j=0; j < outputData.size(); j++){
                    //condition for similar entry
                    Vector opRowVec = (Vector)outputData.elementAt(j);
                    java.util.Date opWkDate = (java.util.Date)opRowVec.elementAt(0);
                    int opShift = Integer.parseInt(opRowVec.elementAt(1).toString());
                    int opSt = Integer.parseInt(opRowVec.elementAt(2).toString());
                    String opMONo = opRowVec.elementAt(3).toString();
                    String opColor = opRowVec.elementAt(5).toString();
                    String opSize = opRowVec.elementAt(7).toString();
                    String opsetid = opRowVec.elementAt(8).toString();
                    String opsetSize = opRowVec.elementAt(9).toString();
                    
                    int opShiftNum = opShift;
                    //Found entry to combine
                    if(ipWkDate.compareTo(opWkDate) == 0 &&
                            ipShiftNum == opShiftNum &&
                            ipSt == opSt &&
                            ipMONo.equals(opMONo) &&
                            ipColor.equals(opColor) &&
                            ipSize.equals(opSize) ){
                        foundFlag = true;
                        //combine data
                        if(ipShift >= 100){ //combine at the OT entry
                            opRowVec.setElementAt(new Integer(ipRowVec.elementAt(10).toString()),11);
                        } else{ //combine at Normal entry
                            opRowVec.setElementAt(new Integer(ipRowVec.elementAt(10).toString()),10);
                        }
                    }
                }
                //if not found, insert the new entry into the outputRow
                if(!foundFlag)
                {
                    Vector newRow = new Vector();
                    newRow.add(new java.sql.Date(ipWkDate.getTime()));
                    newRow.add(new Integer(ipShiftNum));
                    newRow.add(new Integer(ipSt));
                    newRow.add(ipMONo);
                    newRow.add(ipDesignCode);
                    newRow.add(ipColor);
                    newRow.add(new Color(ipRGB));
                    newRow.add(ipSize);
                    newRow.add(ipsetid);
                    newRow.add(ipsetsizeid);
                    if(ipShift >= 100){ //overTime
                        newRow.add(new Integer(0)); //put zero at the normal piece count position
                        newRow.add(pcsCnt);
                    } else{ //normal
                        newRow.add(pcsCnt);
                        newRow.add(new Integer(0)); //put zero at the overtime piece count position
                    }
                    outputData.add(newRow);
                }
            }
            //loop through the output vector and calculate total piececnt for each shift (including the overtime)
            for(int p=0; p < outputData.size(); p++){
                Vector opRow = (Vector)outputData.elementAt(p);
                int totalPcsCnt =
                        Integer.parseInt(opRow.elementAt(10).toString()) + //normal pieceCnt
                        Integer.parseInt(opRow.elementAt(11).toString());  //OverTime pieceCnt
                opRow.add(new Integer(totalPcsCnt));
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame, "EmpProd: combine_Norm_OT_Data()\n"+ex, BTrek.getRBString("Message"), 1);
        }
        inputData = null; //release the Vector
        return outputData;
    }
    
    //sort and combine data according to view option
    private void displayTableByOption(){
        Vector tmpVec = (Vector)empProdTmpVec.clone();
        empProdVec.clear();
        
        if(viewByDesignJRB.isSelected()){
            empProdVec = grpDesign(tmpVec);
        } else if(combineColorSizeJRB.isSelected()){
            empProdVec = combineColorSize(tmpVec);
        } else if(combineColorJRB.isSelected()){
            empProdVec = combineColor(tmpVec);
        } else if(combineSizeJRB.isSelected()){
            empProdVec = combineSize(tmpVec);
        } else{
            empProdVec = tmpVec;
        }
        if(combineDateJCB.isSelected()){
            empProdVec = combineDate(empProdVec);
        }
        if(combineShiftJCB.isSelected()){
            empProdVec = combineShift(empProdVec);
        }
        if(combineStationJCB.isSelected()){
            empProdVec = combineStation(empProdVec);
        }
        contructTable();
    }
    /**********************
     * functions that sort and combine according to the option selected
     **********************/
    
    private Vector combineDate(Vector inputData){
        Vector outputData = new Vector();
        boolean foundFlag = false;
        try{
            for(int i=0; i < inputData.size(); i++){
                Vector ipRowVec = (Vector)inputData.elementAt(i);
                int ipShift = Integer.parseInt(ipRowVec.elementAt(1).toString());
                int ipSt = Integer.parseInt(ipRowVec.elementAt(2).toString());
                String ipMONo = ipRowVec.elementAt(3).toString();
                String ipDesignCode = ipRowVec.elementAt(4).toString();
                String ipColor = ipRowVec.elementAt(5).toString();
                Color ipRGB = (Color)ipRowVec.elementAt(6);
                String ipSize = ipRowVec.elementAt(7).toString();
                String ipsetid=ipRowVec.elementAt(8).toString();
                String ipsetsizeid=ipRowVec.elementAt(9).toString();
                int ipNormPcsCnt = ((Integer)ipRowVec.elementAt(10)).intValue();
                int ipOTPcsCnt = ((Integer)ipRowVec.elementAt(11)).intValue();
                int ipTotalPcsCnt = ((Integer)ipRowVec.elementAt(12)).intValue();
                
                foundFlag = false;
                
                for(int j=0; j < outputData.size(); j++){
                    //condition for similar entry
                    Vector opRowVec = (Vector)outputData.elementAt(j);
                    int opShift = Integer.parseInt(opRowVec.elementAt(1).toString());
                    int opSt = Integer.parseInt(opRowVec.elementAt(2).toString());
                    String opMONo = opRowVec.elementAt(3).toString();
                    String opDesignCode = opRowVec.elementAt(4).toString();
                    String opColor = opRowVec.elementAt(5).toString();
                    String opSize = opRowVec.elementAt(7).toString();
                    //Found entry to combine
                    if( ipShift == opShift &&
                            ipSt == opSt &&
                            ipMONo.equals(opMONo) &&
                            ipDesignCode.equals(opDesignCode) &&
                            ipColor.equals(opColor) &&
                            ipSize.equals(opSize) ){
                        
                        foundFlag = true;
                        //combine data
                        int opNormPcsCnt = ((Integer)opRowVec.elementAt(10)).intValue();
                        int opOTPcsCnt = ((Integer)opRowVec.elementAt(11)).intValue();
                        int opTotalPcsCnt = ((Integer)opRowVec.elementAt(12)).intValue();
                        
                        opRowVec.setElementAt(new Integer(ipNormPcsCnt+opNormPcsCnt),10);
                        opRowVec.setElementAt(new Integer(ipOTPcsCnt+opOTPcsCnt), 11);
                        opRowVec.setElementAt(new Integer(ipTotalPcsCnt+opTotalPcsCnt), 12);
                    }
                }
                //if not found, insert the new entry into the outputRow
                if(!foundFlag){
                    Vector newRow = new Vector();
                    newRow.add(" - ");
                    newRow.add(new Integer(ipShift));
                    newRow.add(new Integer(ipSt));
                    newRow.add(ipMONo);
                    newRow.add(ipDesignCode);
                    newRow.add(ipColor);
                    newRow.add(ipRGB);
                    newRow.add(ipSize);
                    newRow.add(ipsetid);
                    newRow.add(ipsetsizeid);
                    newRow.add(new Integer(ipNormPcsCnt));
                    newRow.add(new Integer(ipOTPcsCnt));
                    newRow.add(new Integer(ipTotalPcsCnt));
                    outputData.add(newRow);
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame, "EmpProd: combineDate()\n"+ex, BTrek.getRBString("Message"), 1);
        }
        return outputData;
    }
    
    private Vector combineShift(Vector inputData){
        Vector outputData = new Vector();
        boolean foundFlag = false;
        try{
            for(int i=0; i < inputData.size(); i++){
                Vector ipRowVec = (Vector)inputData.elementAt(i);
                String ipWkDate;
                if(combineDateJCB.isSelected()){
                    ipWkDate = ipRowVec.elementAt(0).toString();
                } else{
                    ipWkDate = String.valueOf(((java.util.Date)ipRowVec.elementAt(0)).getTime());
                }
                int ipSt = Integer.parseInt(ipRowVec.elementAt(2).toString());
                String ipMONo = ipRowVec.elementAt(3).toString();
                String ipDesignCode = ipRowVec.elementAt(4).toString();
                String ipColor = ipRowVec.elementAt(5).toString();
                Color ipRGB = (Color)ipRowVec.elementAt(6);
                String ipSize = ipRowVec.elementAt(7).toString();
                String ipsetid=ipRowVec.elementAt(8).toString();
                String ipsetsizeid=ipRowVec.elementAt(9).toString();
                int ipNormPcsCnt = ((Integer)ipRowVec.elementAt(10)).intValue();
                int ipOTPcsCnt = ((Integer)ipRowVec.elementAt(11)).intValue();
                int ipTotalPcsCnt = ((Integer)ipRowVec.elementAt(12)).intValue();
                
                foundFlag = false;
                
                for(int j=0; j < outputData.size(); j++){
                    //condition for similar entry
                    Vector opRowVec = (Vector)outputData.elementAt(j);
                    String opWkDate;
                    if(combineDateJCB.isSelected()){
                        opWkDate = opRowVec.elementAt(0).toString();
                    } else{
                        opWkDate = String.valueOf(((java.util.Date)opRowVec.elementAt(0)).getTime());
                    }
                    int opSt = Integer.parseInt(opRowVec.elementAt(2).toString());
                    String opMONo = opRowVec.elementAt(3).toString();
                    String opDesignCode = opRowVec.elementAt(4).toString();
                    String opColor = opRowVec.elementAt(5).toString();
                    String opSize = opRowVec.elementAt(7).toString();
                    //Found entry to combine
                    if( ipWkDate.equals(opWkDate) &&
                            ipSt == opSt &&
                            ipMONo.equals(opMONo) &&
                            ipDesignCode.equals(opDesignCode) &&
                            ipColor.equals(opColor) &&
                            ipSize.equals(opSize) ){
                        foundFlag = true;
                        //combine data
                        int opNormPcsCnt = ((Integer)opRowVec.elementAt(10)).intValue();
                        int opOTPcsCnt = ((Integer)opRowVec.elementAt(11)).intValue();
                        int opTotalPcsCnt = ((Integer)opRowVec.elementAt(12)).intValue();
                        
                        opRowVec.setElementAt(new Integer(ipNormPcsCnt+opNormPcsCnt), 10);
                        opRowVec.setElementAt(new Integer(ipOTPcsCnt+opOTPcsCnt), 11);
                        opRowVec.setElementAt(new Integer(ipTotalPcsCnt+opTotalPcsCnt), 12);
                    }
                }
                //if not found, insert the new entry into the outputRow
                if(!foundFlag){
                    Vector newRow = new Vector();
                    newRow.add(ipRowVec.elementAt(0));
                    newRow.add(" - ");
                    newRow.add(new Integer(ipSt));
                    newRow.add(ipMONo);
                    newRow.add(ipDesignCode);
                    newRow.add(ipColor);
                    newRow.add(ipRGB);
                    newRow.add(ipSize);
                    newRow.add(ipsetid);
                    newRow.add(ipsetsizeid);
                    newRow.add(new Integer(ipNormPcsCnt));
                    newRow.add(new Integer(ipOTPcsCnt));
                    newRow.add(new Integer(ipTotalPcsCnt));
                    
                    outputData.add(newRow);
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame, "EmpProd: combineShift()\n"+ex, BTrek.getRBString("Message"), 1);
        }
        return outputData;
    }
    
    private Vector combineStation(Vector inputData){
        Vector outputData = new Vector();
        boolean foundFlag = false;
        try{
            for(int i=0; i < inputData.size(); i++){
                Vector ipRowVec = (Vector)inputData.elementAt(i);
                
                String ipWkDate;
                if(combineDateJCB.isSelected()){
                    ipWkDate = ipRowVec.elementAt(0).toString();
                } else{
                    ipWkDate = String.valueOf(((java.util.Date)ipRowVec.elementAt(0)).getTime());
                }
                String ipShift = ipRowVec.elementAt(1).toString();
                String ipMONo = ipRowVec.elementAt(3).toString();
                String ipDesignCode = ipRowVec.elementAt(4).toString();
                String ipColor = ipRowVec.elementAt(5).toString();
                Color ipRGB = (Color)ipRowVec.elementAt(6);
                String ipSize = ipRowVec.elementAt(7).toString();
                String ipsetid=ipRowVec.elementAt(8).toString();
                String ipsetsizeid=ipRowVec.elementAt(9).toString();
                int ipNormPcsCnt = ((Integer)ipRowVec.elementAt(10)).intValue();
                int ipOTPcsCnt = ((Integer)ipRowVec.elementAt(11)).intValue();
                int ipTotalPcsCnt = ((Integer)ipRowVec.elementAt(12)).intValue();
                foundFlag = false;
                
                for(int j=0; j < outputData.size(); j++){
                    //condition for similar entry
                    Vector opRowVec = (Vector)outputData.elementAt(j);
                    String opWkDate;
                    if(combineDateJCB.isSelected()){
                        opWkDate = opRowVec.elementAt(0).toString();
                    } else{
                        opWkDate = String.valueOf(((java.util.Date)opRowVec.elementAt(0)).getTime());
                    }
                    String opShift = opRowVec.elementAt(1).toString();
                    String opMONo = opRowVec.elementAt(3).toString();
                    String opDesignCode = opRowVec.elementAt(4).toString();
                    String opColor = opRowVec.elementAt(5).toString();
                    String opSize = opRowVec.elementAt(7).toString();
                    
                    //Found entry to combine
                    if( ipWkDate.equals(opWkDate) &&
                            ipShift.equals(opShift)&&
                            ipMONo.equals(opMONo) &&
                            ipDesignCode.equals(opDesignCode) &&
                            ipColor.equals(opColor) &&
                            ipSize.equals(opSize) ){

                        foundFlag = true;
                        //combine data
                        int opNormPcsCnt = ((Integer)opRowVec.elementAt(10)).intValue();
                        int opOTPcsCnt = ((Integer)opRowVec.elementAt(11)).intValue();
                        int opTotalPcsCnt = ((Integer)opRowVec.elementAt(12)).intValue();
                        opRowVec.setElementAt(new Integer(ipNormPcsCnt+opNormPcsCnt), 10);
                        opRowVec.setElementAt(new Integer(ipOTPcsCnt+opOTPcsCnt), 11);
                        opRowVec.setElementAt(new Integer(ipTotalPcsCnt+opTotalPcsCnt), 12);
                    }
                }
                //if not found, insert the new entry into the outputRow
                if(!foundFlag){
                    Vector newRow = new Vector();
                    newRow.add(ipRowVec.elementAt(0));
                    newRow.add(ipRowVec.elementAt(1));
                    newRow.add(" - ");
                    newRow.add(ipMONo);
                    newRow.add(ipDesignCode);
                    newRow.add(ipColor);
                    newRow.add(ipRGB);
                    newRow.add(ipSize);
                    newRow.add(new Integer(ipNormPcsCnt));
                    newRow.add(new Integer(ipOTPcsCnt));
                    newRow.add(new Integer(ipTotalPcsCnt));
                    outputData.add(newRow);
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame, "EmpProd: combineStation()\n"+ex, BTrek.getRBString("Message"), 1);
        }
        return outputData;
    }
    
    private Vector grpDesign(Vector inputData){
        Vector outputData = new Vector();
        boolean foundFlag = false;
        
        try{
            for(int i=0; i < inputData.size(); i++){
                Vector ipRowVec = (Vector)inputData.elementAt(i);
                java.util.Date ipWkDate = (java.util.Date)ipRowVec.elementAt(0);
                int ipShift = Integer.parseInt(ipRowVec.elementAt(1).toString());
                int ipSt = Integer.parseInt(ipRowVec.elementAt(2).toString());
                String ipDesignCode = ipRowVec.elementAt(4).toString();
                int ipNormPcsCnt = ((Integer)ipRowVec.elementAt(8)).intValue();
                int ipOTPcsCnt = ((Integer)ipRowVec.elementAt(9)).intValue();
                int ipTotalPcsCnt = ((Integer)ipRowVec.elementAt(10)).intValue();
                foundFlag = false;
                for(int j=0; j < outputData.size(); j++){
                    //condition for similar entry
                    Vector opRowVec = (Vector)outputData.elementAt(j);
                    java.util.Date opWkDate = (java.util.Date)opRowVec.elementAt(0);
                    int opShift = Integer.parseInt(opRowVec.elementAt(1).toString());
                    int opSt = Integer.parseInt(opRowVec.elementAt(2).toString());
                    String opDesignCode = opRowVec.elementAt(4).toString();
                    //Found entry to combine
                    if( ipWkDate.compareTo(opWkDate) == 0 &&
                            ipShift == opShift &&
                            ipSt == opSt &&
                            ipDesignCode.equals(opDesignCode) ) {
                        
                        foundFlag = true;
                        //combine data
                        int opNormPcsCnt = ((Integer)opRowVec.elementAt(8)).intValue();
                        int opOTPcsCnt = ((Integer)opRowVec.elementAt(9)).intValue();
                        int opTotalPcsCnt = ((Integer)opRowVec.elementAt(10)).intValue();
                        opRowVec.setElementAt(new Integer(ipNormPcsCnt+opNormPcsCnt), 8);
                        opRowVec.setElementAt(new Integer(ipOTPcsCnt+opOTPcsCnt), 9);
                        opRowVec.setElementAt(new Integer(ipTotalPcsCnt+opTotalPcsCnt), 10);
                    }
                }
                //if not found, insert the new entry into the outputRow
                if(!foundFlag){
                    Vector newRow = new Vector();
                    newRow.add(new java.sql.Date(ipWkDate.getTime()));
                    newRow.add(new Integer(ipShift));
                    newRow.add(new Integer(ipSt));
                    newRow.add(" - ");
                    newRow.add(ipDesignCode);
                    newRow.add(" - ");
                    newRow.add(Color.WHITE);
                    newRow.add(" - ");
                    newRow.add(new Integer(ipNormPcsCnt));
                    newRow.add(new Integer(ipOTPcsCnt));
                    newRow.add(new Integer(ipTotalPcsCnt));
                    
                    outputData.add(newRow);
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame, "EmpProd: grpDesign()\n"+ex, BTrek.getRBString("Message"), 1);
        }
        return outputData;
    }
    private Vector combineColorSize(Vector inputData){
        Vector outputData = new Vector();
        boolean foundFlag = false;
        try{
            for(int i=0; i < inputData.size(); i++){
                Vector ipRowVec = (Vector)inputData.elementAt(i);
                
                java.util.Date ipWkDate = (java.util.Date)ipRowVec.elementAt(0);
                int ipShift = Integer.parseInt(ipRowVec.elementAt(1).toString());
                int ipSt = Integer.parseInt(ipRowVec.elementAt(2).toString());
                String ipMONo = ipRowVec.elementAt(3).toString();
                String ipDesignCode = ipRowVec.elementAt(4).toString();
                int ipNormPcsCnt = ((Integer)ipRowVec.elementAt(8)).intValue();
                int ipOTPcsCnt = ((Integer)ipRowVec.elementAt(9)).intValue();
                int ipTotalPcsCnt = ((Integer)ipRowVec.elementAt(10)).intValue();
                
                foundFlag = false;
                for(int j=0; j < outputData.size(); j++){
                    //condition for similar entry
                    Vector opRowVec = (Vector)outputData.elementAt(j);
                    java.util.Date opWkDate = (java.util.Date)opRowVec.elementAt(0);
                    int opShift = Integer.parseInt(opRowVec.elementAt(1).toString());
                    int opSt = Integer.parseInt(opRowVec.elementAt(2).toString());
                    String opMONo = opRowVec.elementAt(3).toString();
                    
                    //Found entry to combine
                    if( ipWkDate.compareTo(opWkDate) == 0 &&
                            ipShift == opShift &&
                            ipSt == opSt &&
                            ipMONo.equals(opMONo) ){
                        
                        foundFlag = true;
                        //combine data
                        int opNormPcsCnt = ((Integer)opRowVec.elementAt(8)).intValue();
                        int opOTPcsCnt = ((Integer)opRowVec.elementAt(9)).intValue();
                        int opTotalPcsCnt = ((Integer)opRowVec.elementAt(10)).intValue();
                        
                        opRowVec.setElementAt(new Integer(ipNormPcsCnt+opNormPcsCnt), 8);
                        opRowVec.setElementAt(new Integer(ipOTPcsCnt+opOTPcsCnt), 9);
                        opRowVec.setElementAt(new Integer(ipTotalPcsCnt+opTotalPcsCnt), 10);
                    }
                }
                //if not found, insert the new entry into the outputRow
                if(!foundFlag){
                    Vector newRow = new Vector();
                    newRow.add(ipWkDate);
                    newRow.add(new Integer(ipShift));
                    newRow.add(new Integer(ipSt));
                    newRow.add(ipMONo);
                    newRow.add(ipDesignCode);
                    newRow.add(" - ");
                    newRow.add(Color.WHITE);
                    newRow.add(" - ");
                    newRow.add(new Integer(ipNormPcsCnt));
                    newRow.add(new Integer(ipOTPcsCnt));
                    newRow.add(new Integer(ipTotalPcsCnt));
                    
                    outputData.add(newRow);
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame, "EmpProd: combineColorSize()\n"+ex, BTrek.getRBString("Message"), 1);
        }
        return outputData;
    }
    
    private Vector combineSize(Vector inputData){
        Vector outputData = new Vector();
        boolean foundFlag = false;
        try{
            for(int i=0; i < inputData.size(); i++){
                Vector ipRowVec = (Vector)inputData.elementAt(i);
                
                java.util.Date ipWkDate = (java.util.Date)ipRowVec.elementAt(0);
                int ipShift = Integer.parseInt(ipRowVec.elementAt(1).toString());
                int ipSt = Integer.parseInt(ipRowVec.elementAt(2).toString());
                String ipMONo = ipRowVec.elementAt(3).toString();
                String ipDesignCode = ipRowVec.elementAt(4).toString();
                String ipSize = ipRowVec.elementAt(7).toString();
                String ipsetid=ipRowVec.elementAt(8).toString();
                String ipsetsizeid=ipRowVec.elementAt(9).toString();
                int ipNormPcsCnt = ((Integer)ipRowVec.elementAt(10)).intValue();
                int ipOTPcsCnt = ((Integer)ipRowVec.elementAt(11)).intValue();
                int ipTotalPcsCnt = ((Integer)ipRowVec.elementAt(12)).intValue();
                
                foundFlag = false;
                for(int j=0; j < outputData.size(); j++){
                    //condition for similar entry
                    Vector opRowVec = (Vector)outputData.elementAt(j);
                    
                    java.util.Date opWkDate = (java.util.Date)opRowVec.elementAt(0);
                    int opShift = Integer.parseInt(opRowVec.elementAt(1).toString());
                    int opSt = Integer.parseInt(opRowVec.elementAt(2).toString());
                    String opMONo = opRowVec.elementAt(3).toString();
                    String opSize = opRowVec.elementAt(7).toString();
                    //Found entry to combine
                    if( ipWkDate.compareTo(opWkDate) == 0 &&
                            ipShift == opShift &&
                            ipSt == opSt &&
                            ipMONo.equals(opMONo) &&
                            ipSize.equals(opSize)  ){
                        foundFlag = true;
                        //combine data
                        int opNormPcsCnt = ((Integer)opRowVec.elementAt(10)).intValue();
                        int opOTPcsCnt = ((Integer)opRowVec.elementAt(11)).intValue();
                        int opTotalPcsCnt = ((Integer)opRowVec.elementAt(12)).intValue();
                        
                        opRowVec.setElementAt(new Integer(ipNormPcsCnt+opNormPcsCnt),10);
                        opRowVec.setElementAt(new Integer(ipOTPcsCnt+opOTPcsCnt), 11);
                        opRowVec.setElementAt(new Integer(ipTotalPcsCnt+opTotalPcsCnt), 12);
                    }
                }
                //if not found, insert the new entry into the outputRow
                if(!foundFlag){
                    Vector newRow = new Vector();
                    newRow.add(ipWkDate);
                    newRow.add(new Integer(ipShift));
                    newRow.add(new Integer(ipSt));
                    newRow.add(ipMONo);
                    newRow.add(ipDesignCode);
                    newRow.add(" - ");
                    newRow.add(Color.WHITE);
                    newRow.add(ipSize);
                    newRow.add(ipsetid);
                    newRow.add(ipsetsizeid);
                    newRow.add(new Integer(ipNormPcsCnt));
                    newRow.add(new Integer(ipOTPcsCnt));
                    newRow.add(new Integer(ipTotalPcsCnt));
                    outputData.add(newRow);
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame, "EmpProd: combineDate()\n"+ex, BTrek.getRBString("Message"), 1);
        }
        return outputData;
    }
    
    private Vector combineColor(Vector inputData){
        Vector outputData = new Vector();
        boolean foundFlag = false;
        try{
            for(int i=0; i < inputData.size(); i++){
                Vector ipRowVec = (Vector)inputData.elementAt(i);
                
                java.util.Date ipWkDate = (java.util.Date)ipRowVec.elementAt(0);
                int ipShift = Integer.parseInt(ipRowVec.elementAt(1).toString());
                int ipSt = Integer.parseInt(ipRowVec.elementAt(2).toString());
                String ipMONo = ipRowVec.elementAt(3).toString();
                String ipDesignCode = ipRowVec.elementAt(4).toString();
                String ipColor = ipRowVec.elementAt(5).toString();
                Color ipRGB = (Color)ipRowVec.elementAt(6);
                int ipNormPcsCnt = ((Integer)ipRowVec.elementAt(8)).intValue();
                int ipOTPcsCnt = ((Integer)ipRowVec.elementAt(9)).intValue();
                int ipTotalPcsCnt = ((Integer)ipRowVec.elementAt(10)).intValue();
                
                foundFlag = false;
                
                for(int j=0; j < outputData.size(); j++){
                    //condition for similar entry
                    Vector opRowVec = (Vector)outputData.elementAt(j);
                    java.util.Date opWkDate = (java.util.Date)opRowVec.elementAt(0);
                    int opShift = Integer.parseInt(opRowVec.elementAt(1).toString());
                    int opSt = Integer.parseInt(opRowVec.elementAt(2).toString());
                    String opMONo = opRowVec.elementAt(3).toString();
                    String opColor = opRowVec.elementAt(5).toString();
                    
                    //Found entry to combine
                    if( ipWkDate.compareTo(opWkDate) == 0 &&
                            ipShift == opShift &&
                            ipSt == opSt &&
                            ipMONo.equals(opMONo) &&
                            ipColor.equals(opColor) ){
                        
                        foundFlag = true;
                        //combine data
                        int opNormPcsCnt = ((Integer)opRowVec.elementAt(8)).intValue();
                        int opOTPcsCnt = ((Integer)opRowVec.elementAt(9)).intValue();
                        int opTotalPcsCnt = ((Integer)opRowVec.elementAt(10)).intValue();
                        
                        opRowVec.setElementAt(new Integer(ipNormPcsCnt+opNormPcsCnt), 8);
                        opRowVec.setElementAt(new Integer(ipOTPcsCnt+opOTPcsCnt), 9);
                        opRowVec.setElementAt(new Integer(ipTotalPcsCnt+opTotalPcsCnt), 10);
                    }
                }
                //if not found, insert the new entry into the outputRow
                if(!foundFlag){
                    Vector newRow = new Vector();
                    newRow.add(ipWkDate);
                    newRow.add(new Integer(ipShift));
                    newRow.add(new Integer(ipSt));
                    newRow.add(ipMONo);
                    newRow.add(ipDesignCode);
                    newRow.add(ipColor);
                    newRow.add(ipRGB);
                    newRow.add(" - ");
                    newRow.add(new Integer(ipNormPcsCnt));
                    newRow.add(new Integer(ipOTPcsCnt));
                    newRow.add(new Integer(ipTotalPcsCnt));
                    
                    outputData.add(newRow);
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame, "EmpProd: combineDate()\n"+ex, BTrek.getRBString("Message"), 1);
        }
        return outputData;
    }
    
    //construct new table after according
    private void contructTable(){
        EmpProdTableModel = new MyTableModel(empProdVec, colNameVec);
        EmpProdTable.setModel(EmpProdTableModel);
        EmpProdTable.getTableHeader().setReorderingAllowed(false);
        
        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();
        String curMOValue = "";
        String nextMOValue = "";
        int MOCol = 3;
        for(int i=0; i < EmpProdTable.getRowCount(); i++){
            curMOValue = EmpProdTable.getValueAt(i, MOCol).toString();
            if(i == (EmpProdTable.getRowCount()-1)){
                nextMOValue = "";
            } else{
                nextMOValue = EmpProdTable.getValueAt(i+1, MOCol).toString();
            }
            if(!curMOValue.equals(nextMOValue)){
                altPosVec.add(new Integer(i));
            }
        }
        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(0));
        centerColVec.add(new Integer(1));
        centerColVec.add(new Integer(2));
        centerColVec.add(new Integer(7));
        centerColVec.add(new Integer(9));
        
        boolean RGBFlag = false;
        // check if to set the color RGB palette on or off
        if(sepColorSizeJRB.isSelected() || combineColorJRB.isSelected()){
            RGBFlag = true;
        }
        
        EmpProdTable.setDefaultRenderer(String.class,
                new ProdTableCellRenderer(altPosVec, centerColVec,
                EmpProdTable, RGBFlag,
                null));
        EmpProdTable.setDefaultRenderer(Integer.class,
                new ProdTableCellRenderer(altPosVec, centerColVec,
                EmpProdTable, RGBFlag,
                null));
        EmpProdTable.setDefaultRenderer(Float.class,
                new ProdTableCellRenderer(altPosVec, centerColVec,
                EmpProdTable, RGBFlag,
                null));
        EmpProdTable.setDefaultRenderer(Color.class,
                new ProdTableCellRenderer(altPosVec, centerColVec,
                EmpProdTable, RGBFlag,
                null));
        EmpProdTable.setDefaultRenderer(Boolean.class,
                new ProdTableCellRenderer(altPosVec, centerColVec,
                EmpProdTable, RGBFlag,
                null));
        EmpProdTable.setDefaultRenderer(java.util.Date.class,
                new ProdTableCellRenderer(altPosVec, centerColVec,
                EmpProdTable, RGBFlag,
                null));
        EmpProdTable.setDefaultRenderer(java.sql.Date.class,
                new ProdTableCellRenderer(altPosVec, centerColVec,
                EmpProdTable, RGBFlag,
                null));
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {70,20,20,70,70,60,10,60,50,50,50,50,50};
        for(int i=0; i < widthSize.length; i++){
            //System.out.println("inside if statement");
            column = EmpProdTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == closeButton){
            closeFrame();
        } else if(source == viewByDesignJRB ||
                source == combineColorSizeJRB ||
                source == combineColorJRB ||
                source == combineSizeJRB ||
                source == sepColorSizeJRB ||
                source == combineDateJCB ||
                source == combineShiftJCB ||
                source == combineStationJCB){
            
            displayTableByOption();
            // turn on Edit button if sepColorSizeJRB is selected and there is edit permission
        } else if(source == EmpInspButton){
            int selRow = EmpProdTable.getSelectedRow();
            
            java.util.Date DateValue = (java.util.Date)EmpProdTable.getValueAt(selRow,0);
            String stationValue = EmpProdTable.getValueAt(selRow,2).toString();
            //JOptionPane.showMessageDialog(null, EmpIDTxt.getText() +"+"+ DateValue+ "+ "+EmpProdTable.getValueAt(selRow, 1).toString(), "Prod", JOptionPane.INFORMATION_MESSAGE); // Yuha 29 01 24 
            BTrek.getEmpInsp().setProdid(EmpProdTable.getValueAt(selRow,3).toString(), EmpProdTable.getValueAt(selRow,5).toString(),
                    EmpProdTable.getValueAt(selRow,7).toString(), (EmpProdTable.getValueAt(selRow,1).toString()), EmpProdTable.getValueAt(selRow,2).toString(),
                    EmpProdTable.getValueAt(selRow,8).toString(),EmpProdTable.getValueAt(selRow,9).toString(),EmpProdTable.getValueAt(selRow,4).toString());
            BTrek.getEmpInsp().searchEmpByDate_empinspect(EmpIDTxt.getText(), DateValue, EmpProdTable.getValueAt(selRow, 1).toString());	
        } 
        if(source == EditButton){
            //check if there is a selection made
            int selRow = EmpProdTable.getSelectedRow();
            if(selRow >= 0){
                // launch the edit record frame accordingly depending of the date
                java.sql.Date selDate = (java.sql.Date)EmpProdTable.getValueAt(selRow, 0);
                //System.out.println("selDate: "+selDate+" / "+selDate.getTime());
                //System.out.println("curDate: "+BTrek.getWorkShift().getCurWkDate()+" / "+BTrek.getWorkShift().getCurWkDate().getTime());
                
                if(selDate.equals(BTrek.getWorkShift().getCurWkDate())){
                    // if curwkdate, open the current production edit
                    String empWkDataQuery = "SELECT E.Shift, E.StationID, "+
                            "P.MONo, P.DesignCode, P.DesignColor, P.DesignSize, E.OpCode, "+
                            "E.PieceCnt, E.BundleCnt, E.WorkDuration, E.PieceRate, E.SAM, "+
                            "E.NormalRate, E.OverTimeRate, E.PercentDev, E.DailyBonus, E.EWkLogID, E.CurWkDate "+
                            "FROM CLIENTDB.DBO.EWL E inner join ONLINEBTREKDB.DBO.Production P "+
                            "WHERE E.ProdLine=? AND E.CurWkDate = ? AND E.EmpID=? AND "+
                            "E.Shift=? AND E.ProdID=? AND E.StationID=? AND E.OpCode=? AND "+
                            "E.ProdID=P.ProdID ";
                    try{
                        PreparedStatement psEmpWkDataQuery = BTrek.getDB().getPreStat(empWkDataQuery);
                        int shiftValue = Integer.parseInt(EmpProdTable.getValueAt(selRow,1).toString());
                        int normalCnt = Integer.parseInt(EmpProdTable.getValueAt(selRow,8).toString());
                        String stationValue = EmpProdTable.getValueAt(selRow,2).toString();
                        String ProdIDValue = EmpProdTable.getValueAt(selRow,3).toString() +  //MONo
                                EmpProdTable.getValueAt(selRow,5).toString() +  //Color
                                EmpProdTable.getValueAt(selRow,7).toString();   //Size
                        //if there is no normal count, we allow to edit OT record, else edit normal record only
                        if(normalCnt == 0){
                            shiftValue = shiftValue * 100;
                        }
                        
                        psEmpWkDataQuery.setString(1,BTrek.getProductionLine()); //ProdLine
                        psEmpWkDataQuery.setDate(2,selDate);   //CurWkDate
                        psEmpWkDataQuery.setString(3,EmpIDTxt.getText()); //EmpID
                        psEmpWkDataQuery.setInt(4,shiftValue); //Shift
                        psEmpWkDataQuery.setString(5,ProdIDValue); //ProdID
                        psEmpWkDataQuery.setString(6,stationValue);  //Station
                        psEmpWkDataQuery.setString(7,OpCodeTxt.getText());  //Opcode
                        
                        //retrive data
                        Vector EWKVec = BTrek.getDB().preQueryToVector(psEmpWkDataQuery);
                        //sort data
                        EWKVec = BTrek.getCurProdEdit().parseRowInput(EWKVec,ProdIDValue);
                        
                        if(EWKVec.size() > 0){
                            String empSkillQuery = "SELECT SkillLevel from EMP where EMPID="+EmpIDTxt.getText();
                            Vector skillVec = BTrek.getMasterDB().queryToVector(empSkillQuery);
                            
                            SimpleDateFormat DFormatter = new SimpleDateFormat();
                            String dateFormat = "dd/MM/yyyy";
                            DFormatter.applyPattern(dateFormat);
                            
                            java.util.Date selDateValue = new java.util.Date(selDate.getTime());
                            String selDateInStr = DFormatter.format(selDateValue);
                            
                            if(skillVec.size() > 0){
                                BTrek.getCurProdEdit().getCurProdEditor().setExtEditFlag(true); //to indicate refresh all after save
                                BTrek.getCurProdEdit().getCurProdEditor().setEditData(
                                        EmpIDTxt.getText(), EmpNameTxt.getText(),
                                        (skillVec.elementAt(0).toString()), selDateInStr,
                                        selDateValue,
                                        String.valueOf(shiftValue), (Vector)EWKVec.elementAt(0));
                            }
                        }
                    } catch (Exception ex){
                        System.out.println(ex);
                    }
                } else{
                    // if prev date, open the prev production edit
                    String empWkDataQuery = "SELECT E.Shift, E.StationID, "+
                            " E.Shift, E.StationID, E.Shift, E.StationID, E.OpCode, "+
                            "E.PieceCnt, E.BundleCnt, E.WorkDuration, E.PieceRate, E.SAM, "+
                            "E.NormalRate, E.OverTimeRate, E.PercentDev, E.DailyBonus, E.EWkLogID, E.CurWkDate "+
                            "FROM PREV_EWL E "+
                            "WHERE E.ProdLine=? AND E.CurWkDate = ? AND E.EmpID=? AND "+
                            "E.Shift=? AND E.ProdID=? AND E.StationID=? AND E.OpCode=? ";
                    
                     String emp_prodution="SELECT P.MONo AS MONO, P.DesignCode AS DSNCODE, "
                                        + "P.DesignColor AS DSNCOLOR, P.DesignSize AS DSNSIZE "+
                                           " FROM Production P,Color_DB C "+
                                           " WHERE P.ProdID =?  AND  P.DesignColor=C.Color ";
                    try{
                        PreparedStatement psemp_prodution = BTrek.getMasterDB().getPreStat(emp_prodution);
                        PreparedStatement psEmpWkDataQuery = BTrek.getDB().getPreStat(empWkDataQuery);
                        int shiftValue = Integer.parseInt(EmpProdTable.getValueAt(selRow,1).toString());
                        int normalCnt = Integer.parseInt(EmpProdTable.getValueAt(selRow,8).toString());
                        String stationValue = EmpProdTable.getValueAt(selRow,2).toString();
                        String ProdIDValue = EmpProdTable.getValueAt(selRow,3).toString() +  //MONo
                                EmpProdTable.getValueAt(selRow,5).toString() +  //Color
                                EmpProdTable.getValueAt(selRow,7).toString();   //Size
                        //if there is no normal count, we allow to edit OT record, else edit normal record only
                        if(normalCnt == 0){
                            shiftValue = shiftValue * 100;
                        }
                        psEmpWkDataQuery.setString(1,BTrek.getProductionLine()); //ProdLine
                        psEmpWkDataQuery.setDate(2,selDate);   //CurWkDate
                        psEmpWkDataQuery.setString(3,EmpIDTxt.getText()); //EmpID
                        psEmpWkDataQuery.setInt(4,shiftValue); //Shift
                        psEmpWkDataQuery.setString(5,ProdIDValue); //ProdID
                        psEmpWkDataQuery.setString(6,stationValue);  //Station
                        psEmpWkDataQuery.setString(7,OpCodeTxt.getText());  //Opcode
                        //retrive data
                        Vector EWKVec = BTrek.getDB().preQueryToVector(psEmpWkDataQuery);
                        //sort data
                        EWKVec = BTrek.getCurProdEdit().parseRowInput(EWKVec,ProdIDValue);
                        if(EWKVec.size() > 0){
                            String empSkillQuery = "SELECT SkillLevel from EMP where EMPID="+EmpIDTxt.getText();
                            Vector skillVec = BTrek.getMasterDB().queryToVector(empSkillQuery);
                            
                            SimpleDateFormat DFormatter = new SimpleDateFormat();
                            String dateFormat = "dd/MM/yyyy";
                            DFormatter.applyPattern(dateFormat);
                            
                            java.util.Date selDateValue = new java.util.Date(selDate.getTime());
                            String selDateInStr = DFormatter.format(selDateValue);
                            
                            if(skillVec.size() > 0){
                                BTrek.getProdEdit().getProdEditor().setExtEditFlag(true); //to indicate refresh all after save
                                BTrek.getProdEdit().getProdEditor().setEditData(
                                        EmpIDTxt.getText(), EmpNameTxt.getText(),
                                        (skillVec.elementAt(0).toString()), selDateInStr,
                                        selDateValue,
                                        String.valueOf(shiftValue), (Vector)EWKVec.elementAt(0));
                            }
                        }
                    } catch (Exception ex){
                        System.out.println(ex);
                    }
                }
            }
        }
    }
    
    public void updateAllDisplay(){
        //once successful
        //refresh the previous production
        EWLUTIL.updCurEWL();
        //refresh EmpProdTable
        displayTable();
        //refresh OpProdSummary
        BTrek.getOpProdSummary().retrieveNRefresh();
        //refresh ProThruPut
        BTrek.getProdThruPut().displayThruPut();
    }
    /*************************
     * util function
     *************************/
    private String showDateTime(java.util.Date dateInput){
        GregorianCalendar date = new GregorianCalendar();
        date.setTime(dateInput);
        return (date.get(Calendar.DAY_OF_MONTH)+"/"+
                String.valueOf(date.get(Calendar.MONTH)+1)+"/"+
                date.get(Calendar.YEAR)+" "+
                date.get(Calendar.HOUR_OF_DAY)+":"+
                date.get(Calendar.MINUTE));
    }
    /********************
     * CLOSING FUNCTION
     ********************/
    private void closeFrame(){
        MainFrame.setVisible(false);
    }
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame(){
        displayTable();
        //call the generic show()
        MainFrame.show();
        if(MainFrame.getState() == Frame.ICONIFIED){
            MainFrame.setState(Frame.NORMAL);
        }
        MainFrame.toFront();
    }
    
    public void setData(String EmpID, String EmpName,
            String OpCode, String OpDesc,
            Vector designCode, Vector prodID,
            Vector prodDate, String shift, String prodStatus,
            float StdProdRate){
        
        float stdRate = StdProdRate;
        stdRate = Math.round(stdRate*10)/10; //round to one decimal place
        
        StdProdRatePerHour = StdProdRate;
        EmpIDTxt.setText(EmpID);
        EmpNameTxt.setText(EmpName);
        OpCodeTxt.setText(OpCode);
        OpDescTxt.setText(OpDesc);
        StdRateTxt.setText(String.valueOf(stdRate));
        designCodeVec = designCode;
        MONOColSize_Vec = prodID;
        prodDateVec = prodDate;
        shiftNum = shift;
    }
    /**********************
     * Create InternalFrameEventListener
     **********************/
    public void windowOpened(WindowEvent e){
        //Called just after the listened-to internal frame has been shown for the first time.
        //System.out.println("IF opened");
    }
    
    public void windowClosing(WindowEvent e){
        //Called before it is closed
        //System.out.println("IF closing");
        closeFrame();
    }
    
    public void windowClosed(WindowEvent e){
        //Called just after the listened-to internal frame has been disposed of.
        //System.out.println("IF closed");
    }
    public void windowIconified(WindowEvent e){
        //System.out.println("IF iconified");
        
    }
    public void windowDeiconified(WindowEvent e){
        //Called just after the listened-to internal frame is iconified or deiconified, respectively.
        //System.out.println("IF deiconfied");
    }
    public void windowActivated(WindowEvent e){
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(EmpProd.class.getName()).log(Level.SEVERE, null, ex);
        }
              
            setIconImage(icon);
        //System.out.println("IF actived");
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}

