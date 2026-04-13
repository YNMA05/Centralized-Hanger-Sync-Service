// $Id: EDP.java,v 1.4 2006/01/19 00:56:06 Singapore Machinery Exp $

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
import javax.swing.event.*;
import java.util.*;
import java.sql.*;  //import all the JDBC classes
import java.text.SimpleDateFormat;
import java.text.NumberFormat;
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class EDP extends JFrame
            implements ActionListener, WindowListener
{
    JFrame MainFrame;
    static int tableWidth = 700;
    static int tableHeight = 150;
    Vector colNameVec = new Vector();
    Vector colNameBKVec = new Vector();
    Vector empDPVec,bkVec; //Temporary store the data from database
    String GMono, GSize, GColor, GDesignCode;
    static String CurShift;
    JTextField EmpIDTxt, EmpNameTxt, loginTxt, logoutTxt;
    JTextField startTimeTxt, endTimeTxt, skillLevelTxt, dailyBonusTxt;
    JTextField normTotalAmtTxt, OTTotalAmtTxt;
    JFormattedTextField normTotalWageTxt, OTTotalWageTxt, GrandTotalWageTxt, normTotalTimeTxt, OTTotalTimeTxt;;
    JTable EDPTable,BreakTable;
    MyTableModel EDPTableModel,EDPBKTableModel;
    float TotalworkingHR =0;
    JScrollPane EDPTableSclPane,BKTableSclPane;
    JButton closeButton;
    JButton inspEmpButton;
    String Prodidvalue;
    static SimpleDateFormat formatter = new SimpleDateFormat ("HH:mm a");
    java.text.SimpleDateFormat Tformatter = new java.text.SimpleDateFormat ("HH:mm:ss");

    float StdProdRatePerHour = 0;

    // ------ database query ---------
      String viewEDPQuery ="SELECT  E.Shift,  E.StationID, "+
                          "P.MONo, E.DesignCode, P.DesignColor, P.ARTICLESIZE, P.SETID, P.SETSIZE, E.OpCode,"+
                          "E.PieceCnt, CAST(CAST(E.WorkDuration AS FLOAT)/60 AS FLOAT), "+
                          "E.PieceRate, E.SAM, "+
                          "E.PercentDev, E.NormalRate, E.OverTimeRate "+
                          "FROM ["+BTrek.getDB().getLocalIP()+"]."+BTrek.getDB().getdbname()+".dbo.EWL E inner join ["
                            +BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.PRODUCTION P  ON "+
                          "E.CurWkDate=? AND E.ProdLine COLLATE database_default =? AND "+
                          "E.EmpID COLLATE database_default =? AND P.MONo COLLATE database_default like ? AND P.DesignColor COLLATE database_default like ? AND P.DesignSize COLLATE database_default like ? AND "+
                          "E.DESIGNCODE COLLATE database_default like ? AND E.SHIFT LIKE ? AND E.EndWorkTime is not NULL AND WorkDuration > 0 "+
                          " and E.ProdID COLLATE database_default = P.ProdID AND E.DesignCode COLLATE database_default =P.DesignCode "+
                          "ORDER BY LEFT(E.Shift ,1), P.MONo, E.DesignCode, P.DesignColor, P.DesignSize, E.OpCode";

    String empWkInfoQuery = "SELECT MAX(DailyBonus), "+
                            "CAST(MIN(StartWorkTime) AS DATETIME), CAST(MAX(EndWorkTime) AS DATETIME) , MAX(SkillLevel)FROM EWL "+
                            "WHERE ProdLine=? AND CurWkDate=? AND "+
                            "EmpID=? AND "+
                            "EndWorkTime is not NULL AND WorkDuration > 0";
    
    String empWkInfoQuery_record = "SELECT CAST(MIN(HANGERLOGIN) AS DATETIME) AS DATETIME , CAST(MAX(HANGERLOGIN) AS DATETIME) FROM HANGERRECORD " +
                                " WHERE PRODUCTIONLINE=? AND CURWKDATE = ? AND EmpID=? AND SHIFT LIKE ? AND HANGERLOGIN > ? AND STATIONID LIKE ? " ;

    String comparetime_record = "SELECT CAST(MIN(HANGERLOGIN) AS DATETIME) AS DATETIME FROM HANGERRECORD " +
                                " WHERE PRODUCTIONLINE=? AND CURWKDATE = ? AND EmpID=? AND SHIFT LIKE ? AND STATIONID LIKE ? ";
    
    String empLogInOutQuery = "SELECT CAST(LoginTime AS DATETIME), CAST(LogoutTime AS DATETIME), "+
                              " LoginStatus FROM Station  "+
                              "WHERE ProdLine=?  AND EmpID=? AND SHIFT LIKE ? ";
       
   String Emp_IN_OUT_logintime = " SELECT MAX(WORKDATE) AS DATETIME FROM EMP_IN_OUT E WHERE E.PRODLINE=? "+
                                    "AND E.SHIFT LIKE ? AND E.STATUS='Login' AND E.DTSTAMP=? "+
                                   " AND E.EMPID = ? AND E.STATIONID LIKE ? ";
   
   String Emp_IN_OUT_Minlogintime = " SELECT MIN(WORKDATE) AS DATETIME FROM EMP_IN_OUT E WHERE E.PRODLINE=? "+
                                    "AND E.SHIFT LIKE ? AND E.STATUS='Login' AND E.DTSTAMP=? "+
                                   " AND E.EMPID = ? AND E.STATIONID LIKE ? ";
    
     String Emp_IN_OUT_logouttime = " SELECT MAX(DTSTAMP) AS DATETIME FROM EMP_IN_OUT E , ["+BTrek.getMasterDB().getMasterIP()+"].ONLINE_GLOBALDB.dbo.EMP P WHERE E.PRODLINE=? "+
                                    "AND E.SHIFT LIKE ? AND E.STATUS COLLATE database_default ='Logout' AND E.WORKDATE=? "+
                                   " AND E.EMPID COLLATE database_default = ? AND E.DTSTAMP > ? AND E.EMPID COLLATE database_default =P.EMPID AND E.STATIONID COLLATE database_default LIKE ? AND P.LOGINSTATUS COLLATE database_default LIKE ? ";
    
    String noworkingHr="SELECT DESCRIPTION, STARTTIME, STOPTIME, BDURATION FROM NOWDURATION WHERE PRODLINE=? AND EMPID=? AND WKDATE= ? ";
    static PreparedStatement psEmp_IN_OUT_logintime,psEmp_IN_OUT_logouttime, psEmp_IN_OUT_Minlogintime;
    static PreparedStatement psViewEDPQuery;
    static PreparedStatement psEmpWkInfoQuery;
    static PreparedStatement psEmpLogInOutQuery;
    static PreparedStatement psnoworkingHr;
    static PreparedStatement psempWkInfoQuery_record,pscomparetime_record;
    //constructor

    public EDP(){
        super(BTrek.getRBString("EDPFrameTitle"));
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        MainFrame = this;
        initVar(); //Yuha comment 29 01 24
        createContent();
        pack();
        int frameWidth = MainFrame.getWidth();
        int frameHeight = MainFrame.getHeight();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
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
        colNameVec.add(BTrek.getRBString("TCWSShift"));
        colNameVec.add(BTrek.getRBString("TCELStn"));
        colNameVec.add(BTrek.getRBString("TCMONo"));
        colNameVec.add(BTrek.getRBString("TCMODesign"));
        colNameVec.add(BTrek.getRBString("TDsnColor"));
       // colNameVec.add(BTrek.getRBString("TCCSDBSize"));
        colNameVec.add(BTrek.getRBString("TArticleSize"));
        colNameVec.add(BTrek.getRBString("SDBCodeShort"));
        colNameVec.add(BTrek.getRBString("SsizeDBCodeShort"));
        
        colNameVec.add(BTrek.getRBString("TCODBOpCode"));
        colNameVec.add(BTrek.getRBString("TCProdNormAmt"));
        colNameVec.add(BTrek.getRBString("TCProdTime"));
        colNameVec.add(BTrek.getRBString("TCPDBPayRate"));
        colNameVec.add(BTrek.getRBString("TCProdUnitHr"));
        colNameVec.add(BTrek.getRBString("TCProdOTAmt"));
        colNameVec.add(BTrek.getRBString("TCProdTime"));
        colNameVec.add(BTrek.getRBString("TCPDBPayRate"));
        colNameVec.add(BTrek.getRBString("TCProdUnitHr"));
        colNameVec.add(BTrek.getRBString("TCOEFAvgEff"));
        colNameVec.add(BTrek.getRBString("TCProdTotalWage"));
        colNameBKVec.add(BTrek.getRBString("TCProdBKDes"));
        colNameBKVec.add(BTrek.getRBString("WSStartTS"));
        colNameBKVec.add(BTrek.getRBString("WSEndTS"));
        colNameBKVec.add(BTrek.getRBString("TCProdTime"));
        //execute the prestatement
        try{
            psViewEDPQuery = BTrek.getDB().getPreStat(viewEDPQuery);
            psEmpWkInfoQuery = BTrek.getDB().getPreStat(empWkInfoQuery);
            psEmpLogInOutQuery = BTrek.getDB().getPreStat(empLogInOutQuery);
            psnoworkingHr = BTrek.getDB().getPreStat(noworkingHr);
            pscomparetime_record = BTrek.getDB().getPreStat(comparetime_record);
            psempWkInfoQuery_record = BTrek.getDB().getPreStat(empWkInfoQuery_record);
            psEmp_IN_OUT_logintime = BTrek.getDB().getPreStat(Emp_IN_OUT_logintime); 
            psEmp_IN_OUT_logouttime = BTrek.getDB().getPreStat(Emp_IN_OUT_logouttime);           
            psEmp_IN_OUT_Minlogintime = BTrek.getDB().getPreStat(Emp_IN_OUT_Minlogintime);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    /**********************************************************************
     * main function call of this class that creates the GUI interface for
     * main code database access
     **********************************************************************/
    private void createContent (){
        // --------- building EmpInfo display ---------------
        EmpIDTxt = new JTextField();
        EmpIDTxt.setEditable(false);
        EmpNameTxt = new JTextField();
        EmpNameTxt.setEditable(false);
        loginTxt = new JTextField();
        loginTxt.setEditable(false);
        loginTxt.setHorizontalAlignment(JTextField.CENTER);
        logoutTxt = new JTextField();
        logoutTxt.setEditable(false);
        logoutTxt.setHorizontalAlignment(JTextField.CENTER);
        startTimeTxt = new JTextField();
        startTimeTxt.setEditable(false);
        startTimeTxt.setHorizontalAlignment(JTextField.CENTER);
        endTimeTxt = new JTextField();
        endTimeTxt.setEditable(false);
        endTimeTxt.setHorizontalAlignment(JTextField.CENTER);
        skillLevelTxt = new JTextField();
        skillLevelTxt.setEditable(false);
        skillLevelTxt.setHorizontalAlignment(JTextField.RIGHT);
        dailyBonusTxt = new JTextField();
        dailyBonusTxt.setEditable(false);
        dailyBonusTxt.setHorizontalAlignment(JTextField.RIGHT);
        FormLayout EmpInfoLayout = new FormLayout("5dlu, R:60dlu, 2dlu, 60dlu, 1dlu, 5dlu, "+
                                   "R:P, 2dlu, 60dlu, 5dlu, "+
                                   "R:P, 2dlu, 20dlu, 30dlu, 5dlu",
                                   "3dlu:G, P, 1dlu, P, 1dlu, P,3dlu:G");
        PanelBuilder EmpInfoBuilder = new PanelBuilder(EmpInfoLayout);
        CellConstraints cc = new CellConstraints();
        EmpInfoBuilder.addLabel(BTrek.getRBString("ELEmpIDNName"), cc.xy(2,2));
        EmpInfoBuilder.add(EmpIDTxt, cc.xy(4,2));
        EmpInfoBuilder.add(EmpNameTxt, cc.xywh(6,2,4,1));
        EmpInfoBuilder.addLabel(BTrek.getRBString("ELLogin"), cc.xy(2,4));
        EmpInfoBuilder.add(loginTxt, cc.xy(4,4));
        EmpInfoBuilder.addLabel(BTrek.getRBString("WSStartT"), cc.xy(7,4));
        EmpInfoBuilder.add(startTimeTxt, cc.xy(9,4));
        EmpInfoBuilder.addLabel(BTrek.getRBString("EDBSkillLvl"), cc.xy(11,4));
        EmpInfoBuilder.add(skillLevelTxt, cc.xy(13,4));
        EmpInfoBuilder.addLabel(BTrek.getRBString("ELLogout"), cc.xy(2,6));
        EmpInfoBuilder.add(logoutTxt, cc.xy(4,6));
        EmpInfoBuilder.addLabel(BTrek.getRBString("WSEndT"), cc.xy(7,6));
        EmpInfoBuilder.add(endTimeTxt, cc.xy(9,6));
        EmpInfoBuilder.addLabel(BTrek.getRBString("PDBDayBonus"), cc.xy(11,6));
        EmpInfoBuilder.add(dailyBonusTxt, cc.xywh(13,6,2,1));
        EmpInfoBuilder.getPanel().setBackground(new Color(220,215,200));
        // ----------------- create the total performance summary panel ----------
        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(3);
        digitFormat.setMinimumFractionDigits(3);
        normTotalAmtTxt = new JTextField();
        OTTotalAmtTxt = new JTextField();
        normTotalTimeTxt = new JFormattedTextField(digitFormat);
        OTTotalTimeTxt = new JFormattedTextField(digitFormat);
        normTotalWageTxt = new JFormattedTextField(digitFormat);
        OTTotalWageTxt = new JFormattedTextField(digitFormat);
        GrandTotalWageTxt = new JFormattedTextField(digitFormat);
        normTotalAmtTxt.setEditable(false);
        OTTotalAmtTxt.setEditable(false);
        normTotalTimeTxt.setEditable(false);
        OTTotalTimeTxt.setEditable(false);
        normTotalWageTxt.setEditable(false);
        OTTotalWageTxt.setEditable(false);
        GrandTotalWageTxt.setEditable(false);
        normTotalAmtTxt.setHorizontalAlignment(JTextField.RIGHT);
        OTTotalAmtTxt.setHorizontalAlignment(JTextField.RIGHT);
        normTotalTimeTxt.setHorizontalAlignment(JTextField.RIGHT);
        OTTotalTimeTxt.setHorizontalAlignment(JTextField.RIGHT);
        normTotalWageTxt.setHorizontalAlignment(JTextField.RIGHT);
        OTTotalWageTxt.setHorizontalAlignment(JTextField.RIGHT);
        GrandTotalWageTxt.setHorizontalAlignment(JTextField.RIGHT);
        GrandTotalWageTxt.setFont(GrandTotalWageTxt.getFont().deriveFont(Font.BOLD));
        FormLayout perfForm = new FormLayout("5dlu, R:60dlu, 4dlu, 60dlu, 5dlu, "+
                                             "70dlu, 2dlu, P, 5dlu, 60dlu, 5dlu, 70dlu",
                                             "3dlu, P, 0dlu, P, 1dlu, P, 3dlu"
                                            );
        PanelBuilder perfBuilder = new PanelBuilder(perfForm);
        perfBuilder.addLabel(BTrek.getRBString("WSNormT")+":", cc.xy(2,4));
        perfBuilder.addLabel(BTrek.getRBString("WSOverT")+":", cc.xy(2,6));
        perfBuilder.addLabel(BTrek.getRBString("ProdTotalProdL"), cc.xy(4,2));
        perfBuilder.add(normTotalAmtTxt, cc.xy(4,4));
        perfBuilder.add(OTTotalAmtTxt, cc.xy(4,6));
        perfBuilder.addLabel(BTrek.getRBString("ProdTotalTimeL"), cc.xy(6,2));
        perfBuilder.add(normTotalTimeTxt, cc.xy(6,4));
        perfBuilder.add(OTTotalTimeTxt, cc.xy(6,6));
        perfBuilder.addLabel(BTrek.getRBString("TimeMin"), cc.xy(8,4));
        perfBuilder.addLabel(BTrek.getRBString("TimeMin"), cc.xy(8,6));
        perfBuilder.addLabel(BTrek.getRBString("ProdTotalWageL"), cc.xy(10,2));
        perfBuilder.add(normTotalWageTxt, cc.xy(10,4));
        perfBuilder.add(OTTotalWageTxt, cc.xy(10,6));
        perfBuilder.addLabel("<HTML><STRONG>"+BTrek.getRBString("ProdFinalWageL")+"</STRONG></HTML>", cc.xy(12,2));
        perfBuilder.add(GrandTotalWageTxt, cc.xy(12,4));
        perfBuilder.getPanel().setBackground(new Color(220,215,200));
        perfBuilder.getPanel().setBorder(new MatteBorder(1,0,0,0,
                                         Color.LIGHT_GRAY));
        // --------- building Material part table ---------------
        EDPTable = new JTable();
        EDPTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        EDPTableSclPane = new JScrollPane(EDPTable);
        EDPTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        EDPTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        EDPTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                  Color.LIGHT_GRAY));
        EDPTableSclPane.getViewport().setBackground(Color.WHITE);
        //set tab traversal
        EDPTable = (JTable)(SMCUtility.setTabTraversal((Component)EDPTable));
        //set table single selectionMode
        EDPTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel rowSM = EDPTable.getSelectionModel();
        rowSM.addListSelectionListener(new ListSelectionListener() {
                                           public void valueChanged(ListSelectionEvent e) {
                                               if (e.getValueIsAdjusting()){
                                                   return;
                                               }
                                               ListSelectionModel lsm = (ListSelectionModel)e.getSource();
                                               if (lsm.isSelectionEmpty()) {
                                               }
                                               else{
                                                   int selectedRow = lsm.getMinSelectionIndex();
                                                    selectTable(EDPTable.getValueAt(selectedRow,1).toString(),EDPTable.getValueAt(selectedRow,0).toString());
                                               }
                                           }
                                       });
        BreakTable = new JTable();
        BreakTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        BKTableSclPane = new JScrollPane(BreakTable);
        BKTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        BKTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        BKTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                  Color.LIGHT_GRAY));
        BKTableSclPane.getViewport().setBackground(Color.LIGHT_GRAY);
        // ----------------- note Bar -----------------------------
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        inspEmpButton = new JButton(BTrek.getRBString("SubMEmpInsp"));
        inspEmpButton.addActionListener(this);
        FormLayout noteForm = new FormLayout("5dlu,P,P:G,50dlu,5dlu","3dlu,P,5dlu");
        PanelBuilder noteBuilder = new PanelBuilder(noteForm);
        noteBuilder.add(inspEmpButton, cc.xy(2,2));
        noteBuilder.add(closeButton, cc.xy(4,2));
        noteBuilder.getPanel().setBackground(new Color(220,215,200));
        // ---------- assemble all component ----------------
        FormLayout EDPLayout = new FormLayout("F:P:G,P",
                                              "P,P,F:P:G,F:P:G,P");
        PanelBuilder EDPBuilder = new PanelBuilder(EDPLayout);
        EDPBuilder.add(EmpInfoBuilder.getPanel(), cc.xy(1,1));
        EDPBuilder.add(perfBuilder.getPanel(), cc.xy(1,2));
        EDPBuilder.add(EDPTableSclPane, cc.xywh(1,3,2,1));
        EDPBuilder.add(BKTableSclPane, cc.xywh(1,4,2,1));
        EDPBuilder.add(noteBuilder.getPanel(), cc.xywh(1,5,2,1));
        Container contentPane = MainFrame.getContentPane();
        contentPane.add(EDPBuilder.getPanel());
    }

    // retrive data from database
    private void displayTable(){
        try{
            psViewEDPQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
            psViewEDPQuery.setString(2, BTrek.getProductionLine());
            psViewEDPQuery.setString(3, EmpIDTxt.getText());
            psViewEDPQuery.setString(4, GMono);
            psViewEDPQuery.setString(5, GColor);
            psViewEDPQuery.setString(6, GSize);
            psViewEDPQuery.setString(7, GDesignCode);
            psViewEDPQuery.setString(8, CurShift);
            empDPVec = BTrek.getDB().preQueryToVector(psViewEDPQuery);
            psnoworkingHr.setDate(3, BTrek.getWorkShift().getCurWkDate());
            psnoworkingHr.setString(2, EmpIDTxt.getText());
            psnoworkingHr.setString(1, BTrek.getProductionLine());
            bkVec = BTrek.getDB().preQueryToVector(psnoworkingHr);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayProd()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
        sortNCalcRawData();
        contructTable();
    }

    // ----- parse the raw data from SQL Query, calculate and create new data fields
    // ----- in preparation for table display and put back into the same vector
    private void sortNCalcRawData(){
        try{
            // ---- raw data column data ----
            // --- as the raw data is sort with the normal shift first,
            //     create display entry for the normal shift, with corresponding OT fields empty
            // --- when the OT entry is found, then search through the earlier normal shift entry row
            //     and insert into the corresponding OT fields
            Vector tmpVec = empDPVec; //keep raw data vec in temporary vector
            empDPVec = new Vector();  //create new vector for the empDPVec as a return parameter
            Vector curRow = null;
            for(int i=0; i < tmpVec.size(); i++){
                curRow = (Vector)tmpVec.elementAt(i);
                int shiftNum = Integer.parseInt(curRow.elementAt(0).toString());
                if(shiftNum < 100){ //normal shift	    
                    Vector newRow = new Vector();
                    int normAmtProd = Integer.parseInt(curRow.elementAt(9).toString());
                    float normTimeWork = Float.parseFloat(curRow.elementAt(10).toString());
                    float normPayRate = Float.parseFloat(curRow.elementAt(11).toString());
                    float SAM = Float.parseFloat(curRow.elementAt(12).toString());
                    float skillRate = Float.parseFloat(curRow.elementAt(13).toString());
                    float normRate = Float.parseFloat(curRow.elementAt(14).toString());
                    float normProdRatePerHour = (normAmtProd * 60)/normTimeWork; //timeWork is in minute
                  //  normProdRatePerHour=normProdRatePerHour/60;
                    normProdRatePerHour = Math.round(normProdRatePerHour*10)/10;  //round to 1 decimal place
                    normPayRate = normPayRate*skillRate*normRate; //incoperate the skill and normal payrate
                    float stProdRatePerHour = 60/SAM;
                    float normAvgEff = (normProdRatePerHour*100)/stProdRatePerHour;
                    normAvgEff = Math.round(normAvgEff*10)/10; //round off to 1 decimal place
                    float normWage = normPayRate * (float)normAmtProd;
                    // insert the production information
                    for(int k=0; k < 9; k++){  //stop at index 6 -- OpCode
                        newRow.add(curRow.elementAt(k));
                    }
                    if(TotalworkingHR>0)
                        normTimeWork=normTimeWork-TotalworkingHR;
                    newRow.add(new Integer(normAmtProd));  //Norm Amt
                    newRow.add(new Float(normTimeWork)); //Time (min)
                    newRow.add(BTrek.getDecimalConvert().PieceRateDecimal(normPayRate));
                    newRow.add(BTrek.getDecimalConvert().MoneyDecimal(normProdRatePerHour));//new Float(normProdRatePerHour)); //Unit/Hr
                    // -- empty OT
                    newRow.add(new Integer(0));   //OT Amt
                    newRow.add(new Float(0));     //Time (min)
                    newRow.add(new Float(0));     //PayRate
                    newRow.add(new Float(0));     //Unit/Hr
//                    newRow.add(BTrek.getDecimalConvert().DecimalLimit(normAvgEff,0));
                    newRow.add(BTrek.getDecimalConvert().MoneyDecimal(normAvgEff));
                    newRow.add(new Float(normWage));       //Total Wage earn
                    newRow.add(new Float(normWage));       //Hidden Field - NormWage
                    newRow.add(new Float(0));              //Hidden Field - OTWage
                    empDPVec.add(newRow); //add new entry
                }
                else { //overTime
                    // search for the normal shift of the same production and OpCode,
                    // if cannot find then insert a new entry
                    String combinesize="";
                    if(curRow.elementAt(6).toString().equals("")&&curRow.elementAt(7).toString().equals(""))
                        combinesize= curRow.elementAt(5).toString();
                    else
                        combinesize= curRow.elementAt(6).toString()+curRow.elementAt(7).toString()+curRow.elementAt(5).toString()+curRow.elementAt(3).toString();
                        String OTCheckKey =
                        String.valueOf(shiftNum/100)+  //Shift
                        curRow.elementAt(1).toString() +  //Station
                        curRow.elementAt(2).toString() +  //MONo
                        curRow.elementAt(4).toString() +  //Color
                        combinesize+// curRow.elementAt(5).toString() +  //Size
                        curRow.elementAt(6).toString();   //OpCode
                    boolean foundFlag = false;
                    int OTAmtProd = Integer.parseInt(curRow.elementAt(9).toString());
                    float OTTimeWork = Float.parseFloat(curRow.elementAt(10).toString());
                    float OTPayRate = Float.parseFloat(curRow.elementAt(11).toString());
                    float SAM = Float.parseFloat(curRow.elementAt(12).toString());
                    float skillRate = Float.parseFloat(curRow.elementAt(13).toString());
                    float OTRate = Float.parseFloat(curRow.elementAt(15).toString());
                    OTPayRate = OTPayRate*skillRate*OTRate; //incooperate the skill and normal payrate
                    float OTProdRatePerHour = (OTAmtProd * 60)/OTTimeWork; //timeWork is in minute
                  //  OTProdRatePerHour=OTProdRatePerHour/60;
                    OTProdRatePerHour = Math.round(OTProdRatePerHour*10)/10;  //round to 1 decimal place
                    float stProdRatePerHour = 60/SAM;
                    float OTAvgEff = (OTProdRatePerHour*100)/stProdRatePerHour;
                    OTAvgEff = Math.round(OTAvgEff*10)/10; //round off to 1 decimal place
                    float OTWage = OTPayRate * (float)OTAmtProd;
                    for(int m=0; m < empDPVec.size(); m++){
                        Vector rawDataRow = (Vector)empDPVec.elementAt(m);
                        String combinesizeraw="";
                        if(rawDataRow.elementAt(6).toString().equals("")&&rawDataRow.elementAt(7).toString().equals(""))
                            combinesizeraw= rawDataRow.elementAt(5).toString();
                        else
                            combinesizeraw= rawDataRow.elementAt(6).toString()+rawDataRow.elementAt(7).toString()+rawDataRow.elementAt(5).toString()+rawDataRow.elementAt(3).toString();
                        String NormCheckKey =
                            rawDataRow.elementAt(0).toString() +  //Shift
                            rawDataRow.elementAt(1).toString() +  //Station
                            rawDataRow.elementAt(2).toString() +  //MONo
                            rawDataRow.elementAt(4).toString() +  //Color
                           combinesizeraw+// rawDataRow.elementAt(5).toString() +  //Size
                            rawDataRow.elementAt(6).toString();   //OpCode
                        if(OTCheckKey.equals(NormCheckKey)){  //emerge the OT value
                            foundFlag = true;
                            //System.out.println("************* key match ************* ");
                            rawDataRow.setElementAt(new Integer(OTAmtProd), 13);  //OT Amt
                            rawDataRow.setElementAt(new Float(OTTimeWork), 14); //Time (min)
                            rawDataRow.setElementAt(new Float(OTPayRate), 15);    //PayRate
                            rawDataRow.setElementAt(new Float(OTProdRatePerHour) ,16); //Unit/Hr
                            //calculate avg Eff% and the total wage earn
                            float normAvgEff = Float.parseFloat(rawDataRow.elementAt(17).toString());
                            //new average
                            float avgEff = (OTAvgEff+normAvgEff)/2;
                            avgEff = Math.round(avgEff*10)/10; //round off to 1 decimal place
                            rawDataRow.setElementAt(new Float(avgEff),17);
                            //calculate total wage
                            int normAmtProd = Integer.parseInt(rawDataRow.elementAt(9).toString());
                            float normTimeWork = Float.parseFloat(rawDataRow.elementAt(10).toString());
                            float normPayRate = Float.parseFloat(rawDataRow.elementAt(11).toString());
                            float totalPay = 0;
                            if(BTrek.getWageCalcCode().equals("EXACT")){
                                totalPay = ((float)normAmtProd * normPayRate) +
                                           ((float)OTAmtProd * OTPayRate);
                                rawDataRow.setElementAt(new Float(OTWage),20);
                            }
                            else{
                                float avgCombineProdRate =
                                    ((float)(normAmtProd + OTAmtProd))/((float)(normTimeWork+OTTimeWork));
                                float newNormAmtProd = avgCombineProdRate * ((float)(normTimeWork));
                                float newOTAmtProd = avgCombineProdRate * ((float)(OTTimeWork));

                                totalPay = (newNormAmtProd * normPayRate) +
                                           (newOTAmtProd * OTPayRate);
                                rawDataRow.setElementAt(new Float(newNormAmtProd*normPayRate),19);
                                rawDataRow.setElementAt(new Float(newOTAmtProd*OTPayRate),20);
                            }
                            rawDataRow.setElementAt(new Float(totalPay),18);
                            break; //stop searching, as it has found the entry to merge
                        }
                    }

                    if(!foundFlag){ //if not found, add new OT entry
                        // insert the production information
                        Vector newRow = new Vector();
                        for(int k=0; k < 9; k++){  //stop at index 6 -- OpCode
                        	if(k==0){
                        		newRow.add(String.valueOf(shiftNum/100)); //shift
                        	}
                        	else{
	                            newRow.add(curRow.elementAt(k));
                        	}
                        }
                        // -- empty Normal Shift
                        newRow.add(new Integer(0));   //normal Amt
                        newRow.add(new Float(0));   //Time (min)
                        newRow.add(new Float(0));     //PayRate
                        newRow.add(new Float(0));     //Unit/Hr
                        newRow.add(new Integer(OTAmtProd));  //OT Amt
                        newRow.add(new Float(OTTimeWork)); //Time (min)
                        newRow.add(BTrek.getDecimalConvert().MoneyDecimal(OTPayRate));
                       // newRow.add(new Float(OTProdRatePerHour)); //Unit/Hr
                        //newRow.add(BTrek.getDecimalConvert().DecimalLimit(OTAvgEff,0));
                        newRow.add(BTrek.getDecimalConvert().MoneyDecimal(OTProdRatePerHour)); //Unit/Hr
                        newRow.add(BTrek.getDecimalConvert().MoneyDecimal(OTAvgEff));
                        newRow.add(new Float(OTWage));       //Total Wage earn
                        newRow.add(new Float(0));       //Hidden Field - NormWage
                        newRow.add(new Float(OTWage));  //Hidden Field - OTWage
                        empDPVec.add(newRow); //add new entry
                    }
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame,"EDP: sortNCalcRawData()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    //construct new table after according
    private void contructTable(){
        java.util.Date curDateValue = new java.util.Date(0);
        java.util.Date nextDateValue = new java.util.Date(0);
        EDPBKTableModel=new MyTableModel(bkVec,colNameBKVec);
        BreakTable.setModel(EDPBKTableModel);
        BreakTable.setDefaultRenderer(java.sql.Timestamp.class,new RedRowRenderer(bkVec) );
        BreakTable.getTableHeader().setReorderingAllowed(false);
        TableColumn columnbk = null;
        int [] widthSize_bk = {100,150,150,80};
        for(int i=0; i < widthSize_bk.length; i++){
            columnbk = BreakTable.getColumnModel().getColumn(i);
            columnbk.setPreferredWidth(widthSize_bk[i]); //sport column is bigger
            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                columnbk.setCellRenderer((TableCellRenderer)colRenderer);
            
            }
        }
        EDPTableModel = new MyTableModel(empDPVec, colNameVec);
        EDPTable.setModel(EDPTableModel);
        EDPTable.getTableHeader().setReorderingAllowed(false);
        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();
        String curMOValue = "";
        String nextMOValue = "";
        int MOCol = 2;
        for(int i=0; i < EDPTable.getRowCount(); i++){
            curMOValue = EDPTable.getValueAt(i, MOCol).toString();
            if(i == (EDPTable.getRowCount()-1)){
                nextMOValue = "";
            }
            else{
                nextMOValue = EDPTable.getValueAt(i+1, MOCol).toString();
            }

            if(!curMOValue.equals(nextMOValue)){
                altPosVec.add(new Integer(i));
            }
        }
        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(0));
        centerColVec.add(new Integer(1));
        centerColVec.add(new Integer(4));
        centerColVec.add(new Integer(5));
        Vector designHighLightRowVec = new Vector();
        //find the highDesignRow
        EDPTable.setDefaultRenderer(String.class,
                                    new EDPRenderer(altPosVec, centerColVec,
                                                    EDPTable,
                                                    designHighLightRowVec));
        EDPTable.setDefaultRenderer(Integer.class,
                                    new EDPRenderer(altPosVec, centerColVec,
                                                    EDPTable,
                                                    designHighLightRowVec));
        EDPTable.setDefaultRenderer(Float.class,
                                    new EDPRenderer(altPosVec, centerColVec,
                                                    EDPTable,
                                                    designHighLightRowVec));
        EDPTable.setDefaultRenderer(Color.class,
                                    new EDPRenderer(altPosVec, centerColVec,
                                                    EDPTable,
                                                    designHighLightRowVec));
        EDPTable.setDefaultRenderer(Boolean.class,
                                    new EDPRenderer(altPosVec, centerColVec,
                                                    EDPTable,
                                                    designHighLightRowVec));
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {33,30,75,75,75,75,75,70,75,60,60,55,50,60,60,55,50,60,65};
        for(int i=0; i < widthSize.length; i++){
            column = EDPTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            if(i==10 || i==11 || i==14 || i==15 || i==18){
                column.setCellRenderer(new EDPRenderer(altPosVec, centerColVec,
                                                       EDPTable,
                                                       designHighLightRowVec,3));
            }
        }
        //calculate
        retriveLogInfoNCalcTotalValue();
    }
    // retrive login information and calculate total value of different categories
   private void retriveLogInfoNCalcTotalValue(){
        //get login info
        Vector logVec = null;
        Vector WkInfoVec = null;
        Vector WkInfoVec_record = null;
        java.util.Date login = new java.util.Date();
        String login_datetime = "";
        String stationID="";
        try{
            int normTotalAmt = 0;
            float normTotalTime = 0;
            float normTotalWage = 0;
            int OTTotalAmt = 0;
            float OTTotalTime = 0;
            float OTTotalWage = 0;
            float grandTotalWage = 0;
            //calculate the total value for different categories
            for(int i=0; i < EDPTable.getRowCount(); i++){
                normTotalAmt += ((Integer)EDPTable.getValueAt(i,9)).intValue();
                normTotalTime += ((Float)EDPTable.getValueAt(i,10)).floatValue();
                normTotalWage += ((Float)((MyTableModel)EDPTable.getModel()).getValueAt(i,19)).floatValue();
                OTTotalAmt += ((Integer)EDPTable.getValueAt(i,13)).intValue();
                OTTotalTime += ((Float)EDPTable.getValueAt(i,14)).floatValue();
                OTTotalWage += ((Float)((MyTableModel)EDPTable.getModel()).getValueAt(i,20)).floatValue();
                stationID= ((String)((MyTableModel)EDPTable.getModel()).getValueAt(i,1)).toString();
            }
              if(CurShift == "%"){  
                psEmp_IN_OUT_Minlogintime.setString(1, BTrek.getProductionLine());
                psEmp_IN_OUT_Minlogintime.setString(2, CurShift);
                psEmp_IN_OUT_Minlogintime.setDate(3, BTrek.getWorkShift().getCurWkDate());
                psEmp_IN_OUT_Minlogintime.setString(4, EmpIDTxt.getText());
                psEmp_IN_OUT_Minlogintime.setString(5, stationID);
                ResultSet rs_Minlogin=psEmp_IN_OUT_Minlogintime.executeQuery();
                while(rs_Minlogin.next()){
               login_datetime = rs_Minlogin.getString("DATETIME");
               login=rs_Minlogin.getTime("DATETIME");
            }rs_Minlogin.close();
            }else{
            psEmp_IN_OUT_Minlogintime.setString(1, BTrek.getProductionLine());
            psEmp_IN_OUT_Minlogintime.setString(2, CurShift);
            psEmp_IN_OUT_Minlogintime.setDate(3, BTrek.getWorkShift().getCurWkDate());
            psEmp_IN_OUT_Minlogintime.setString(4, EmpIDTxt.getText());
            psEmp_IN_OUT_Minlogintime.setString(5, stationID);
            ResultSet rs_login=psEmp_IN_OUT_Minlogintime.executeQuery();
            while(rs_login.next()){
               login_datetime = rs_login.getString("DATETIME");
               login=rs_login.getTime("DATETIME");
            }rs_login.close();
            }
            if(login == null){
                loginTxt.setText("");
            }else{loginTxt.setText(formatter.format(login));}
            psEmp_IN_OUT_logouttime.setString(1, BTrek.getProductionLine());
            psEmp_IN_OUT_logouttime.setString(2, CurShift);
            psEmp_IN_OUT_logouttime.setDate(3, BTrek.getWorkShift().getCurWkDate());
            psEmp_IN_OUT_logouttime.setString(4, EmpIDTxt.getText());
            psEmp_IN_OUT_logouttime.setString(5, login_datetime);
            psEmp_IN_OUT_logouttime.setString(6, stationID);
            psEmp_IN_OUT_logouttime.setString(7, "N");
            ResultSet rs_logout=psEmp_IN_OUT_logouttime.executeQuery();
            java.util.Date logout = new java.util.Date();
            while(rs_logout.next()){
               logout=rs_logout.getTime("DATETIME");
            }rs_logout.close();
            if(logout == null){
                logoutTxt.setText("");
            }else{logoutTxt.setText(formatter.format(logout));}
            psEmpLogInOutQuery.setString(1, BTrek.getProductionLine());
            psEmpLogInOutQuery.setString(2, EmpIDTxt.getText());
            psEmpLogInOutQuery.setString(3, CurShift);
            logVec = BTrek.getDB().preQueryToVector(psEmpLogInOutQuery);
            psEmpWkInfoQuery.setString(1, BTrek.getProductionLine());
            psEmpWkInfoQuery.setDate(2, BTrek.getWorkShift().getCurWkDate());
            psEmpWkInfoQuery.setString(3, EmpIDTxt.getText());
            WkInfoVec = BTrek.getDB().preQueryToVector(psEmpWkInfoQuery);
            pscomparetime_record.setString(1, BTrek.getProductionLine());
            pscomparetime_record.setDate(2, BTrek.getWorkShift().getCurWkDate());
            pscomparetime_record.setString(3, EmpIDTxt.getText());
            pscomparetime_record.setString(4, CurShift);
            pscomparetime_record.setString(5, stationID);
            java.util.Date T_compareHr = new java.util.Date();
            ResultSet rs_compare=pscomparetime_record.executeQuery();
            while(rs_compare.next()){
               T_compareHr=rs_compare.getTime("DATETIME");
            }rs_compare.close();
            psempWkInfoQuery_record.setString(1, BTrek.getProductionLine());
            psempWkInfoQuery_record.setDate(2, BTrek.getWorkShift().getCurWkDate());
            psempWkInfoQuery_record.setString(3, EmpIDTxt.getText());
            psempWkInfoQuery_record.setString(4, CurShift);
            psempWkInfoQuery_record.setString(5, login_datetime);
            psempWkInfoQuery_record.setString(6, stationID);
            java.util.Date bundlelogin = new java.util.Date();
            ResultSet rs_bundlelogin=psempWkInfoQuery_record.executeQuery();
            while(rs_bundlelogin.next()){//this is for totalworking time
                 bundlelogin=rs_bundlelogin.getTime("DATETIME");
            }rs_bundlelogin.close();
            WkInfoVec_record = BTrek.getMasterDB().preQueryToVector(psempWkInfoQuery_record);
            if(WkInfoVec_record != null){
                if(WkInfoVec_record.size() > 0){
                    Vector rowVec = (Vector)WkInfoVec_record.elementAt(0);
                    if(rowVec.elementAt(0) != null){
                        startTimeTxt.setText(formatter.format(rowVec.elementAt(0)));
                        endTimeTxt.setText(formatter.format(rowVec.elementAt(1)));
                    }else{
                        startTimeTxt.setText("");
                        endTimeTxt.setText("");
                    }
                }
            }
            bundlelogin = Tformatter.parse(Tformatter.format(bundlelogin));
            T_compareHr = Tformatter.parse(Tformatter.format(T_compareHr));
            float login1=((bundlelogin.getHours()*60)+bundlelogin.getMinutes());
            float T_compareHr1=((T_compareHr.getHours()*60)+T_compareHr.getMinutes());
            if(login!=null){
                if(login1>T_compareHr1) 
                    TotalworkingHR = login1-T_compareHr1;
            }
            if(WkInfoVec != null){
                if(WkInfoVec.size() > 0){
                    Vector rowVec = (Vector)WkInfoVec.elementAt(0);
                    dailyBonusTxt.setText(rowVec.elementAt(0).toString());
                    skillLevelTxt.setText(rowVec.elementAt(3).toString());
                }
            }
            float dailyBonusValue = Float.parseFloat(dailyBonusTxt.getText());
            grandTotalWage = normTotalWage + OTTotalWage + dailyBonusValue;
            if(TotalworkingHR>0){
               if(login1>T_compareHr1) 
                    normTotalTime=normTotalTime-TotalworkingHR;
            }
            normTotalAmtTxt.setText(String.valueOf(normTotalAmt));
            OTTotalAmtTxt.setText(String.valueOf(OTTotalAmt));
            normTotalTimeTxt.setValue(new Float(normTotalTime));
            OTTotalTimeTxt.setValue(new Float(OTTotalTime));
            normTotalWageTxt.setValue(new Float(normTotalWage));
            OTTotalWageTxt.setValue(new Float(OTTotalWage));
            GrandTotalWageTxt.setValue(new Float(grandTotalWage));
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(MainFrame,"EDP: retriveLogInfoNCalcTotalValue()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    }

    public void selectTable(String stationID,String sel_curshift){
        //get login info
        Vector logVec = null;
        Vector WkInfoVec = null;
        Vector WkInfoVec_record = null;
        java.util.Date login = new java.util.Date();
        String login_datetime = "";
        try{
            if(sel_curshift == "%"){  
                psEmp_IN_OUT_Minlogintime.setString(1, BTrek.getProductionLine());
                psEmp_IN_OUT_Minlogintime.setString(2, sel_curshift);
                psEmp_IN_OUT_Minlogintime.setDate(3, BTrek.getWorkShift().getCurWkDate());
                psEmp_IN_OUT_Minlogintime.setString(4, EmpIDTxt.getText());
                psEmp_IN_OUT_Minlogintime.setString(5, stationID);
                ResultSet rs_Minlogin=psEmp_IN_OUT_Minlogintime.executeQuery();
                while(rs_Minlogin.next()){
                login_datetime = rs_Minlogin.getString("DATETIME");
                login=rs_Minlogin.getTime("DATETIME");
            }rs_Minlogin.close();
            }else{
                sel_curshift = sel_curshift+"%";
                psEmp_IN_OUT_logintime.setString(1, BTrek.getProductionLine());
                psEmp_IN_OUT_logintime.setString(2, sel_curshift);
                psEmp_IN_OUT_logintime.setDate(3, BTrek.getWorkShift().getCurWkDate());
                psEmp_IN_OUT_logintime.setString(4, EmpIDTxt.getText());
                psEmp_IN_OUT_logintime.setString(5, stationID);
                ResultSet rs_login=psEmp_IN_OUT_logintime.executeQuery();
                while(rs_login.next()){
                   login_datetime = rs_login.getString("DATETIME");
                   login=rs_login.getTime("DATETIME");
                }rs_login.close();
            }
            if(login == null){
                loginTxt.setText("");
            }else{loginTxt.setText(formatter.format(login));}
            psEmp_IN_OUT_logouttime.setString(1, BTrek.getProductionLine());
            psEmp_IN_OUT_logouttime.setString(2, sel_curshift);
            psEmp_IN_OUT_logouttime.setDate(3, BTrek.getWorkShift().getCurWkDate());
            psEmp_IN_OUT_logouttime.setString(4, EmpIDTxt.getText());
            psEmp_IN_OUT_logouttime.setString(5, login_datetime);
            psEmp_IN_OUT_logouttime.setString(6, stationID);
            psEmp_IN_OUT_logouttime.setString(7, "%");
            ResultSet rs_logout=psEmp_IN_OUT_logouttime.executeQuery();
            java.util.Date logout = new java.util.Date();
            while(rs_logout.next()){
               logout=rs_logout.getTime("DATETIME");
            }rs_logout.close();
            if(logout == null){
                logoutTxt.setText("");
            }else{logoutTxt.setText(formatter.format(logout));}
            psEmpLogInOutQuery.setString(1, BTrek.getProductionLine());
            psEmpLogInOutQuery.setString(2, EmpIDTxt.getText());
            psEmpLogInOutQuery.setString(3, sel_curshift);
            logVec = BTrek.getDB().preQueryToVector(psEmpLogInOutQuery);
            psEmpWkInfoQuery.setString(1, BTrek.getProductionLine());
            psEmpWkInfoQuery.setDate(2, BTrek.getWorkShift().getCurWkDate());
            psEmpWkInfoQuery.setString(3, EmpIDTxt.getText());
            WkInfoVec = BTrek.getDB().preQueryToVector(psEmpWkInfoQuery);
            psempWkInfoQuery_record.setString(1, BTrek.getProductionLine());
            psempWkInfoQuery_record.setDate(2, BTrek.getWorkShift().getCurWkDate());
            psempWkInfoQuery_record.setString(3, EmpIDTxt.getText());
            psempWkInfoQuery_record.setString(4, sel_curshift);
            psempWkInfoQuery_record.setString(5, login_datetime);
            psempWkInfoQuery_record.setString(6, stationID);
            WkInfoVec_record = BTrek.getMasterDB().preQueryToVector(psempWkInfoQuery_record);
            if(WkInfoVec_record != null){
                if(WkInfoVec_record.size() > 0){
                    Vector rowVec = (Vector)WkInfoVec_record.elementAt(0);
                    if(rowVec.elementAt(0) != null){
                        startTimeTxt.setText(formatter.format(rowVec.elementAt(0)));
                        endTimeTxt.setText(formatter.format(rowVec.elementAt(1)));
                    }else{
                        startTimeTxt.setText("");
                        endTimeTxt.setText("");
                    }
                }
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(MainFrame,"EDP: selectTable()\n"+ex2, BTrek.getRBString("Message"), 1);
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
        }else if(source == inspEmpButton){
            java.util.Date selDate = (java.util.Date)BTrek.getWorkShift().getCurWkDate();
            int selRow= EDPTable.getSelectedRow();
            if(selRow<0){
                if(EDPTable.getRowCount()>=1){
                BTrek.getEmpInsp().setProdid(EDPTable.getValueAt(0, 2).toString(), EDPTable.getValueAt(0, 4).toString(),
                                              EDPTable.getValueAt(0, 5).toString(), "%"
                                              , "%",EDPTable.getValueAt(0, 6).toString(),EDPTable.getValueAt(0, 7).toString(),EDPTable.getValueAt(0, 3).toString());
                }
            }
            else{
                BTrek.getEmpInsp().setProdid(EDPTable.getValueAt(selRow, 2).toString(), EDPTable.getValueAt(selRow, 4).toString(),
                                              EDPTable.getValueAt(selRow, 5).toString(),(EDPTable.getValueAt(selRow, 0).toString( ))
                                              , EDPTable.getValueAt(selRow, 1).toString(),EDPTable.getValueAt(0, 6).toString(),EDPTable.getValueAt(0, 7).toString(),EDPTable.getValueAt(0, 3).toString());
            }       
            BTrek.getEmpInsp().searchEmpByDate(EmpIDTxt.getText(), selDate);
        }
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

    public void setData(String EmpID, String EmpName,String prodid, String Mono, String Size, String Color, String DesignCode,String setid,String setsizeid,String dsn){
        EmpIDTxt.setText(EmpID);
        EmpNameTxt.setText(EmpName);
        Prodidvalue=prodid;
        if(Mono.equals(" - "))
            Mono="%";
        if(Size.equals(" - "))
            Size="%";
        if(Color.equals(" - "))
            Color="%";
         if(DesignCode.equals(" - "))
            DesignCode="%";
        GMono = Mono;
        String combinesize="";
        if(setid.equals("")&&setsizeid.equals(""))
            combinesize= Size;
        else
            combinesize= setid+setsizeid+Size+DesignCode+dsn;
        GSize = combinesize;//Size ;
        GColor = Color ;
        GDesignCode = DesignCode;
    }
    
    public static void setShift(String shift){
        CurShift = shift;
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
            Logger.getLogger(EDP.class.getName()).log(Level.SEVERE, null, ex);
        }
              
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}

