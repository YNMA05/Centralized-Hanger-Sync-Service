// $Id: EmpPayroll.java,v 1.5 2006/01/24 01:31:00 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 15 April 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 *********************************************************/

package com.smartmrt.payroll;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.sql.*;  //import all the JDBC classes
import java.text.SimpleDateFormat;
import java.text.NumberFormat;
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.io.IOException;
import java.text.ParseException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import java.text.SimpleDateFormat;
import java.util.Date;

public class EmpPayroll extends JFrame
            implements ActionListener, WindowListener
{
    JFrame MainFrame;

    static int tableWidth = 990;
    static int tableHeight = 250;

    Vector colNameVec = new Vector();
    Vector empDPVec = new Vector();; //Temporary store the data from database

    JTextField EmpIDTxt, EmpNameTxt;
    JTextField startDateTxt, endDateTxt, skillLevelTxt;
    JTextField totalDayTxt;
    JTextField shiftTxt;

    JTextField normTotalAmtTxt, OTTotalAmtTxt;
    JTextField normTotalWageTxt, OTTotalWageTxt, normTotalTimeTxt, OTTotalTimeTxt, GrandTotalWageTxt, dailyBonusTotalTxt;

    JTextField avgEffTxt, avgPayPerHrTxt, bundleCntTxt;;

    JTable empPayrollTable;
    MyTableModel empPayrollTableModel;

    JScrollPane empPayrollTableSclPane;
    JButton closeButton;
    JButton printButton;
    JButton inspEmpButton;
    static SimpleDateFormat formatter = new SimpleDateFormat ("HH:mm a");
    static SimpleDateFormat loadTimeFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    private GregorianCalendar calVar1 = new GregorianCalendar();
    private GregorianCalendar calVar = new GregorianCalendar();
    private SimpleDateFormat txtdate = new SimpleDateFormat("yyyyMMdd");
    private SimpleDateFormat preseledateformatter= new SimpleDateFormat("yyyy-MM-dd");
    float StdProdRatePerHour = 0;

    int grandAmt = 0;
    float grandTime = 0;
    
    String startTime= new String();
    String endTime=new String();

    Vector dateRangeVec;  //keep track of the date range selection for the wage

    // ------ database query ---------
    
    String viewEmpPayrollQuery = "SELECT CAST(E.CurWkDate AS DATETIME), E.Shift, E.StationID, "+
                                 "E.ProdID, E.StationID, E.Shift, E.StationID, E.OpCode, "+
                                 "E.PieceCnt, E.BundleCnt, CAST(CAST(E.WorkDuration AS FLOAT)/60 AS FLOAT), "+
                                 "CAST(E.StartWorkTime AS DATETIME), CAST(E.EndWorkTime AS DATETIME), "+
                                 "E.PieceRate, E.SAM, "+
                                 "E.PercentDev, E.NormalRate, E.OverTimeRate, E.DailyBonus, E.EditFlag  "+
                                 "FROM CLIENTDB.dbo.PREV_EWL E where  "+
                                " E.CurWkDate >= ? AND E.CurWkDate < ? AND E.ProdLine=? AND "+
                                 "E.EmpID=? AND "+
                                 "E.PieceCnt > 0 AND "+
                                 " E.Shift like ?  "+
                                 "ORDER BY E.CurWkDate, E.DesignCode, E.OpCode, E.Shift";
    
     String empWkInfoQuery_record = "SELECT CAST(MIN(BundleLogin) AS DATETIME) AS DATETIME , CAST(MAX(BundleLogin) AS DATETIME) FROM BundleRecord " +
                                " WHERE PRODUCTIONLINE=? AND CURWKDATE = ? AND EmpID=? AND SHIFT LIKE ?  ";
    
    String viewprod = "SELECT MONo, DesignCode, DesignColor, DesignSize "
                     + "FROM Production WHERE ProdID=? ";
    
    String viewSkillQuery = "SELECT SkillLevel FROM Emp WHERE EmpID=?";
    
    String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE, OrderQtty FROM BKProduction WHERE DESIGNSIZE=? ";
    
    String ShiftND = "SELECT E_ROLLOVER, O_ROLLOVER FROM [ONLINE_LOCALDB].[dbo].[WORKSHIFT] WHERE SHIFT LIKE ? AND E_ROLLOVER = 'Y' OR O_ROLLOVER = 'Y' ";  //Yuha 02 05 24 Check shift next day

    static PreparedStatement psViewEmpPayrollQuery;
    static PreparedStatement psViewSkillQuery;
    static PreparedStatement psviewprod;
    static PreparedStatement psempWkInfoQuery_record;
    static PreparedStatement psbkProd;
    static PreparedStatement psShiftND; //Yuha 02 05 24
    //printing
    static Vector headertext;

    //constructor

    public EmpPayroll(){
        super(BTrek.getRBString("PRLFrameTitle"));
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
        colNameVec.add(BTrek.getRBString("TCPRLWkDate"));
        colNameVec.add(BTrek.getRBString("TCWSShift"));
        colNameVec.add(BTrek.getRBString("TCEDEOTS"));
        colNameVec.add(BTrek.getRBString("TCELStn"));
        colNameVec.add(BTrek.getRBString("TCMONo"));
        colNameVec.add(BTrek.getRBString("TCMODesign"));
        colNameVec.add(BTrek.getRBString("TCCSDBColor"));
        colNameVec.add("Size(SetID,SetSize,Art_Size,Article)");
        colNameVec.add(BTrek.getRBString("TCODBOpCode"));
        colNameVec.add(BTrek.getRBString("TCEDEAmt"));
        colNameVec.add(BTrek.getRBString("TCBundleCntS"));
        colNameVec.add(BTrek.getRBString("TCProdTime"));
        colNameVec.add(BTrek.getRBString("TCPDBPcsRate"));
        colNameVec.add(BTrek.getRBString("TCPDBTimeRate"));
        colNameVec.add(BTrek.getRBString("TCPDBSklRate"));
        colNameVec.add(BTrek.getRBString("TCPDBPayRate"));
        colNameVec.add(BTrek.getRBString("TCProdUnitHr"));
        colNameVec.add(BTrek.getRBString("TCOEFAvgEff"));
        colNameVec.add(BTrek.getRBString("TCProdWage"));
        colNameVec.add(BTrek.getRBString("TCPRLBonus"));
        
        colNameVec.add(BTrek.getRBString("TCEDEEditFlag"));
        //execute the prestatement
        try{
            psViewEmpPayrollQuery = BTrek.getDB().getPreStat(viewEmpPayrollQuery);
            psViewSkillQuery = BTrek.getMasterDB().getPreStat(viewSkillQuery);
            psviewprod = BTrek.getMasterDB().getPreStat(viewprod);
            psempWkInfoQuery_record= BTrek.getMasterDB().getPreStat(empWkInfoQuery_record);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);
            psShiftND = BTrek.getMasterDB().getPreStat(ShiftND);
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

        startDateTxt = new JTextField();
        startDateTxt.setEditable(false);
        startDateTxt.setHorizontalAlignment(JTextField.CENTER);

        endDateTxt = new JTextField();
        endDateTxt.setEditable(false);
        endDateTxt.setHorizontalAlignment(JTextField.CENTER);

        skillLevelTxt = new JTextField();
        skillLevelTxt.setEditable(false);

        totalDayTxt = new JTextField();
        totalDayTxt.setEditable(false);

        shiftTxt = new JTextField();
        shiftTxt.setEditable(false);

        FormLayout EmpInfoLayout = new FormLayout("10dlu, R:65dlu, 4dlu, 80dlu, 2dlu, 10dlu, "+
                                   "R:P, 4dlu, 80dlu, 12dlu, "+
                                   "R:P, 4dlu, 40dlu, 12dlu, "+
                                   "R:P, 4dlu, 20dlu, 10dlu",
                                   "5dlu:G, P, 3dlu, P, 3dlu, P,1dlu");
        PanelBuilder EmpInfoBuilder = new PanelBuilder(EmpInfoLayout);
        CellConstraints cc = new CellConstraints();
        EmpInfoBuilder.addLabel(BTrek.getRBString("ELEmpIDNName"), cc.xy(2,2));
        EmpInfoBuilder.add(EmpIDTxt, cc.xy(4,2));
        EmpInfoBuilder.add(EmpNameTxt, cc.xywh(6,2,4,1));
        EmpInfoBuilder.addLabel(BTrek.getRBString("SklStartDate"), cc.xy(2,4));
        EmpInfoBuilder.add(startDateTxt, cc.xy(4,4));
        EmpInfoBuilder.addLabel(BTrek.getRBString("SklEndDate"), cc.xy(7,4));
        EmpInfoBuilder.add(endDateTxt, cc.xy(9,4));
        EmpInfoBuilder.addLabel(BTrek.getRBString("PCShift"), cc.xy(11,4));
        EmpInfoBuilder.add(shiftTxt, cc.xy(13,4));
        EmpInfoBuilder.addLabel(BTrek.getRBString("EDBSkillLvl"), cc.xy(15,2));
        EmpInfoBuilder.add(skillLevelTxt, cc.xy(17,2));
        EmpInfoBuilder.addLabel(BTrek.getRBString("PRLTotalPayDate"), cc.xy(15,4));
        EmpInfoBuilder.add(totalDayTxt, cc.xy(17,4));
        EmpInfoBuilder.getPanel().setBackground(new Color(220,215,200));
        // ----------------- create the total performance summary panel ----------
        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(3);
        digitFormat.setMinimumFractionDigits(3);

        normTotalAmtTxt = new JTextField();
        OTTotalAmtTxt = new JTextField();

        normTotalTimeTxt = new JTextField();
        OTTotalTimeTxt = new JTextField();
        normTotalWageTxt = new JTextField();
        OTTotalWageTxt = new JTextField();
        GrandTotalWageTxt = new JTextField();
        dailyBonusTotalTxt = new JTextField();
        bundleCntTxt = new JTextField();
        avgEffTxt = new JTextField();
        avgPayPerHrTxt = new JTextField();

        normTotalAmtTxt.setEditable(false);
        OTTotalAmtTxt.setEditable(false);
        normTotalTimeTxt.setEditable(false);
        OTTotalTimeTxt.setEditable(false);
        normTotalWageTxt.setEditable(false);
        OTTotalWageTxt.setEditable(false);
        GrandTotalWageTxt.setEditable(false);
        dailyBonusTotalTxt.setEditable(false);
        bundleCntTxt.setEditable(false);
        avgEffTxt.setEditable(false);
        avgPayPerHrTxt.setEditable(false);

        normTotalAmtTxt.setHorizontalAlignment(JTextField.RIGHT);
        OTTotalAmtTxt.setHorizontalAlignment(JTextField.RIGHT);
        normTotalTimeTxt.setHorizontalAlignment(JTextField.RIGHT);
        OTTotalTimeTxt.setHorizontalAlignment(JTextField.RIGHT);
        normTotalWageTxt.setHorizontalAlignment(JTextField.RIGHT);
        OTTotalWageTxt.setHorizontalAlignment(JTextField.RIGHT);
        GrandTotalWageTxt.setHorizontalAlignment(JTextField.RIGHT);
        dailyBonusTotalTxt.setHorizontalAlignment(JTextField.RIGHT);
        bundleCntTxt.setHorizontalAlignment(JTextField.RIGHT);

        GrandTotalWageTxt.setFont(GrandTotalWageTxt.getFont().deriveFont(Font.BOLD));

        FormLayout perfForm = new FormLayout("10dlu, R:65dlu, 4dlu, 60dlu, 10dlu, "+
                                             "70dlu, 2dlu, P, 10dlu, 60dlu, 10dlu, 60dlu, 10dlu, 70dlu, 10dlu, 60dlu, 10dlu",
                                             "1dlu, P, 2dlu, P, 3dlu, P, 5dlu"
                                            );
        
        PanelBuilder perfBuilder = new PanelBuilder(perfForm);
        perfBuilder.addLabel(BTrek.getRBString("WSNormT")+":", cc.xy(2,4));
        perfBuilder.addLabel(BTrek.getRBString("WSOverT")+":", cc.xy(2,6));

        perfBuilder.addLabel(BTrek.getRBString("ProdTotalProdL"), cc.xy(4,2));
        perfBuilder.add(normTotalAmtTxt, cc.xy(4,4));
        perfBuilder.add(OTTotalAmtTxt, cc.xy(4,6));

        perfBuilder.addLabel(BTrek.getRBString("ProdTotalTimePayrollL"), cc.xy(6,2));
        perfBuilder.add(normTotalTimeTxt, cc.xy(6,4));
        perfBuilder.add(OTTotalTimeTxt, cc.xy(6,6));
        perfBuilder.addLabel(BTrek.getRBString("TimeMin"), cc.xy(8,4));
        perfBuilder.addLabel(BTrek.getRBString("TimeMin"), cc.xy(8,6));

        perfBuilder.addLabel(BTrek.getRBString("ProdWage"), cc.xy(10,2));
        perfBuilder.add(normTotalWageTxt, cc.xy(10,4));
        perfBuilder.add(OTTotalWageTxt, cc.xy(10,6));

        perfBuilder.addLabel(BTrek.getRBString("PDBDayBonus"), cc.xy(12,2));
        perfBuilder.add(dailyBonusTotalTxt, cc.xy(12,4));

        perfBuilder.addLabel("<HTML><STRONG>"+BTrek.getRBString("ProdTotalWageL")+"</STRONG></HTML>", cc.xy(14,2));
        perfBuilder.add(GrandTotalWageTxt, cc.xy(14,4));

        perfBuilder.getPanel().setBackground(new Color(220,215,200));
        perfBuilder.getPanel().setBorder(new MatteBorder(1,0,0,0,
                                         Color.LIGHT_GRAY));

        //----------------------------------- Avg Eff%, Avg Wage/Hr and BundleCount Panel -----

        FormLayout avgNBundleForm = new FormLayout("10dlu, R:65dlu, 4dlu, 40dlu, 2dlu, P, 10dlu,"+
                                             "P, 4dlu, 40dlu, 10dlu, "+
                                             "P, 4dlu, 40dlu, 10dlu",
                                             "5dlu, P, 5dlu"
                                            );
        PanelBuilder avgNBundleBuilder = new PanelBuilder(avgNBundleForm);
        avgNBundleBuilder.addLabel(BTrek.getRBString("OEFAvgEff"), cc.xy(2,2));
        avgNBundleBuilder.add(avgEffTxt, cc.xy(4,2));
        avgNBundleBuilder.addLabel("%", cc.xy(6,2));

        avgNBundleBuilder.addLabel(BTrek.getRBString("PRLWagePerHour"), cc.xy(8,2));
        avgNBundleBuilder.add(avgPayPerHrTxt, cc.xy(10,2));
        avgNBundleBuilder.addLabel(BTrek.getRBString("BundleCnt"), cc.xy(12,2));
        avgNBundleBuilder.add(bundleCntTxt, cc.xy(14,2));

        avgNBundleBuilder.getPanel().setBackground(new Color(220,215,200));
        avgNBundleBuilder.getPanel().setBorder(new MatteBorder(1,0,0,0,
                                         Color.LIGHT_GRAY));
        
        // --------- building Material part table ---------------

        empPayrollTable = new JTable();
        empPayrollTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        empPayrollTableSclPane = new JScrollPane(empPayrollTable);
        empPayrollTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        empPayrollTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        empPayrollTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                         Color.LIGHT_GRAY));
        empPayrollTableSclPane.getViewport().setBackground(Color.WHITE);

        // ----------------- note Bar -----------------------------

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);

        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);
        
        inspEmpButton = new JButton(BTrek.getRBString("SubMEmpInsp"));
        inspEmpButton.addActionListener(this);

        FormLayout noteForm = new FormLayout("5dlu,P,P:G,20dlu,10dlu, 50dlu ,10dlu","5dlu,P,5dlu");
        PanelBuilder noteBuilder = new PanelBuilder(noteForm);
	noteBuilder.add(inspEmpButton, cc.xy(2,2));
        noteBuilder.add(printButton, cc.xy(4,2));
        noteBuilder.add(closeButton, cc.xy(6,2));
        noteBuilder.getPanel().setBackground(new Color(220,215,200));

        // ---------- assemble all component ----------------
        FormLayout EmpPayrollLayout = new FormLayout("F:P:G,P",
                                      "P,P,P,F:P:G,P");
        PanelBuilder EmpPayrollBuilder = new PanelBuilder(EmpPayrollLayout);
        EmpPayrollBuilder.add(EmpInfoBuilder.getPanel(), cc.xy(1,1));
        EmpPayrollBuilder.add(perfBuilder.getPanel(), cc.xy(1,2));
        EmpPayrollBuilder.add(avgNBundleBuilder.getPanel(), cc.xy(1,3));
        EmpPayrollBuilder.add(empPayrollTableSclPane, cc.xywh(1,4,2,1));
        EmpPayrollBuilder.add(noteBuilder.getPanel(), cc.xywh(1,5,2,1));

        Container contentPane = MainFrame.getContentPane();
        contentPane.add(EmpPayrollBuilder.getPanel());
    }

    // retrive data from database
    private void displayTable(){
        empDPVec.clear();
        try{
            psViewSkillQuery.setString(1, EmpIDTxt.getText());
            Vector skillValue = BTrek.getMasterDB().preQueryToVector(psViewSkillQuery);
            if(skillValue.size() > 0){
                skillLevelTxt.setText(skillValue.elementAt(0).toString());
            }
            else{
                skillLevelTxt.setText("");
            }
            java.util.Date startDate = null;
            java.util.Date endDate = null;
            GregorianCalendar calTmp = new GregorianCalendar();
            String shiftNum = shiftTxt.getText();
            String shift_number="";
            if(shiftNum.equals(BTrek.getRBString("AllShift"))){
                shiftNum = "%";
                shift_number = "%";
            }
            else{
                 shift_number = shiftNum;
                shiftNum = shiftNum + '%';
            }
            psViewEmpPayrollQuery.setString(3, BTrek.getProductionLine());
            psViewEmpPayrollQuery.setString(4, EmpIDTxt.getText());
            psViewEmpPayrollQuery.setString(5, shiftNum);
            for(int i=0; i < dateRangeVec.size(); i++){
                Vector curRow = (Vector)dateRangeVec.elementAt(i);
                System.out.println(curRow);
                startDate = (java.util.Date)curRow.elementAt(0);
                endDate = (java.util.Date)curRow.elementAt(1);
                calTmp.setTime(endDate);
                calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
                endDate = calTmp.getTime();
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year eg.2013
                String mm= d.substring(5, 7); 
                String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                psViewEmpPayrollQuery.setDate(1, new java.sql.Date(startDate.getTime()));
                psViewEmpPayrollQuery.setDate(2, new java.sql.Date(endDate.getTime()));

                Vector tmpData = BTrek.get_empdata().Emp_payroll(filename, startDate, endDate,EmpIDTxt.getText(),shift_number);
                tmpData = SMCUtility.setNullToZero(9, tmpData); //set BundleCnt field to zero if it is null
                 
                for(int j=0; j < tmpData.size(); j++){
                    
                    empDPVec.add(tmpData.elementAt(j)); //adding data of different days to empDPVec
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
            JOptionPane.showMessageDialog(null,"NewProd: displayProd()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
        sortNCalcRawData(empDPVec);
        contructTable();
    }
    // ----- parse the raw data from SQL Query, calculate and create new data fields
    // ----- in preparation for table display and put back into the same vector
    public void sortNCalcRawData(Vector empDPVec)
    {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        //sort the entries and calculate respective piece rate of the person (consider the skill and shift (ie OT))
        java.util.Date prevWkDate = new java.util.Date(0);
       // String bundleCntValue="";
       //  float timeValue=0;
       //  String element11="";
        for(int i=0; i < empDPVec.size(); i++){
            
            try {
                Vector empDPRow = (Vector)empDPVec.elementAt(i);
                java.util.Date wkDate = (java.util.Date)(simpleDateFormat.parse(empDPRow.elementAt(0).toString()));
                int shiftNum = Integer.parseInt(empDPRow.elementAt(1).toString());
                String prodid = empDPRow.elementAt(3).toString();
                float amtValue = Float.parseFloat(empDPRow.elementAt(8).toString());
                float bundleCntValue = Float.parseFloat(empDPRow.elementAt(9).toString());
                float timeValue = Float.parseFloat(empDPRow.elementAt(10).toString());
                float pcsRateValue = Float.parseFloat(empDPRow.elementAt(13).toString());
                float SAMValue = Float.parseFloat(empDPRow.elementAt(14).toString());
                float skillRateValue = Float.parseFloat(empDPRow.elementAt(15).toString());
                float normalRateValue = Float.parseFloat(empDPRow.elementAt(16).toString());
                float OTRateValue = Float.parseFloat(empDPRow.elementAt(17).toString());
                float dailyBonusValue = Float.parseFloat(empDPRow.elementAt(18).toString());

               // String edit = empDPRow.lastElement().toString();
                 String edit = empDPRow.elementAt(19).toString();
                float stProdRatePerHour = 60/SAMValue;
                float prodRatePerHour = (amtValue * 60)/timeValue; //timeWork is in minute

                float avgEff = (prodRatePerHour*100)/stProdRatePerHour;
                avgEff = ((float)Math.round(avgEff*10))/10; //round off to 1 decimal place
                String mono="",dsncode="",dsncolor="",dsnsize="";
                         
                float payRateValue;
                float timeRateValue;
                
                //empDPRow.setElementAt(empDPRow.elementAt(8).toString(), 10);
                //empDPRow.setElementAt(empDPRow.elementAt(3).toString(), 9);
                empDPRow.setElementAt(empDPRow.elementAt(23).toString(), 3);
                empDPRow.setElementAt(empDPRow.elementAt(20).toString(), 4);
                empDPRow.setElementAt(empDPRow.elementAt(24).toString(), 5);
                empDPRow.setElementAt(empDPRow.elementAt(25).toString(), 6);
                //empDPRow.setElementAt(empDPRow.elementAt(26).toString(), 7);
               // empDPRow.setElementAt(empDPRow.elementAt(27).toString(), 8);
               // empDPRow.setElementAt(bundleCntValue, 11);
                
                //get the actual pieceRate according to type of shift (normal or OT) and skillLevel
                if(shiftNum >= 100){ //OT
                      payRateValue = pcsRateValue * skillRateValue * OTRateValue;
                      timeRateValue = OTRateValue;
                }
                else{ //Normal
                      payRateValue = pcsRateValue * skillRateValue * normalRateValue;
                      timeRateValue = normalRateValue;
                }

                int rowSize = empDPRow.size();
                //clean up the vector
                for(int j=11; j < rowSize; j++){
                    empDPRow.removeElementAt(11);
                }
                
                //insert the overTime indicator
                if(shiftNum >= 100){
                    shiftNum = shiftNum/100;
                    empDPRow.setElementAt(new Integer(shiftNum), 1);
                    empDPRow.insertElementAt(new Boolean(true), 2);
                }
                else{
                    empDPRow.insertElementAt(new Boolean(false), 2);
                }
                //empDPRow.add(timeValue);
                empDPRow.add((BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(pcsRateValue))));
                empDPRow.add(new Float(timeRateValue));
                empDPRow.add(new Float(skillRateValue));
                empDPRow.add((BTrek.getDecimalConvert().PayRateDecimal(String.valueOf(payRateValue))));
                empDPRow.add(new Float(prodRatePerHour));
                empDPRow.add((BTrek.getDecimalConvert().MoneyDecimal(String.valueOf(avgEff))));

                if(BTrek.getWageCalcCode().equals("EXACT")){
                    float exactWage = amtValue * payRateValue;
                    empDPRow.add((BTrek.getDecimalConvert().DecimalLimit(String.valueOf(exactWage), 0)));
                }
                else{
                    empDPRow.add(new Float(0));
                }
                if(wkDate.compareTo(prevWkDate) == 0){
                    empDPRow.add(new Float(0));  //don't add the daily Bonus if the date is the same
                }
                else{
                    empDPRow.add(new Float(dailyBonusValue));
                }
                prevWkDate = wkDate;
                //insert the EditFlag indicator
                if(edit.trim().equals("Y")){
                    empDPRow.insertElementAt(new Boolean(true), empDPRow.size());
                }
                else{
                    empDPRow.insertElementAt(new Boolean(false), empDPRow.size());
               }
            } catch (ParseException ex) {
                Logger.getLogger(EmpPayroll.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        //calculate the Avg Wage for shift and OverTime
        if(!BTrek.getWageCalcCode().equals("EXACT")){
            //find and accumulate total time and amt of each work date and opcode
            Vector dateOpVec = new Vector();
            boolean dateOpFoundFlag = false;
            for(int i=0; i < empDPVec.size(); i++){
                Vector empDPRow = (Vector)empDPVec.elementAt(i);

                java.util.Date dateSearch = (java.util.Date)empDPRow.elementAt(0);
                String opCodeSearch = empDPRow.elementAt(8).toString();

                dateOpFoundFlag = false;
                for(int j=0; j < dateOpVec.size(); j++){
                    Vector curRow = (Vector)dateOpVec.elementAt(j);
                    java.util.Date curDate = (java.util.Date)curRow.elementAt(0);
                    String curOpCode = curRow.elementAt(1).toString();

                    if( (dateSearch.compareTo(curDate) == 0) &&
                            (opCodeSearch.equals(curOpCode)) ){
                        dateOpFoundFlag = true;
                        //add the totalAmt and totalTime
                        int totalAmt = Integer.parseInt(curRow.elementAt(2).toString());
                        int totalBundleCnt = Integer.parseInt(curRow.elementAt(3).toString());
                        float totalTime = Float.parseFloat(curRow.elementAt(4).toString());
                     
                        totalAmt += Integer.parseInt(empDPRow.elementAt(9).toString());
                        totalBundleCnt += Integer.parseInt(empDPRow.elementAt(10).toString());
                        totalTime += Float.parseFloat(empDPRow.elementAt(11).toString());
                    }
                }
                if(!dateOpFoundFlag){
                    Vector newRow = new Vector();
                    newRow.add(dateSearch);
                    newRow.add(opCodeSearch);
                    newRow.add(empDPRow.elementAt(9));
                    newRow.add(empDPRow.elementAt(10));
                    newRow.add(empDPRow.elementAt(11));
                    dateOpVec.add(newRow);
                }
            }
            //calculate the avg wage
            for(int i=0; i < empDPVec.size(); i++){
                Vector empDPRow = (Vector)empDPVec.elementAt(i);
                java.util.Date dateSearch = (java.util.Date)empDPRow.elementAt(0);
                String opCodeSearch = empDPRow.elementAt(8).toString();
                float timeSearch = Float.parseFloat(empDPRow.elementAt(11).toString());
                float payRateSearch = Float.parseFloat(empDPRow.elementAt(17).toString());

                for(int j=0; j < dateOpVec.size(); j++){
                    Vector curRow = (Vector)dateOpVec.elementAt(j);
                    java.util.Date curDate = (java.util.Date)curRow.elementAt(0);
                    String curOpCode = curRow.elementAt(1).toString();

                    if( (dateSearch.compareTo(curDate) == 0) &&
                            (opCodeSearch.equals(curOpCode)) ){
                        //add the totalAmt and totalTime
                        float totalAmt = Float.parseFloat(curRow.elementAt(2).toString());
                        float totalTime = Float.parseFloat(curRow.elementAt(4).toString());
                        
                        float newAmt = (totalAmt * timeSearch)/totalTime;
                        float avgWage = newAmt * payRateSearch;
                        //set the new wage
                        empDPRow.setElementAt(new Float(avgWage), 19);
                    }
                }
            }
        }
    }


    //construct new table after according
    private void contructTable(){
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        //for debugging
        empPayrollTableModel = new MyTableModel(empDPVec, colNameVec);
        empPayrollTable.setModel(empPayrollTableModel);
        empPayrollTable.getTableHeader().setReorderingAllowed(false);
        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();
        java.util.Date curDateValue = new java.util.Date(0);
        java.util.Date nextDateValue = new java.util.Date(0);

        int dateCol = 0;
        int timeCol = 11;
        for(int i=0; i < empPayrollTable.getRowCount(); i++){
            try {
                            curDateValue = (java.util.Date)(simpleDateFormat.parse(empPayrollTable.getValueAt(i, dateCol).toString()));
                            if(i == (empPayrollTable.getRowCount()-1)){
                                nextDateValue = new java.util.Date(0);
                            }
                            else{
                                nextDateValue = (java.util.Date)(simpleDateFormat.parse(empPayrollTable.getValueAt(i+1, dateCol).toString()));
                            }

                            if(curDateValue.compareTo(nextDateValue) != 0){
                                altPosVec.add(new Integer(i));
                            }
                            //round the time off to 1 decimal place
                            int timeRound = Math.round(Float.parseFloat(empPayrollTable.getValueAt(i,timeCol).toString()) * 10);
                            float afterRound = ((float)timeRound)/10;
                            empPayrollTable.setValueAt(new Float(afterRound), i, timeCol);
            }
            catch (ParseException ex) {
                Logger.getLogger(EmpPayroll.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(0));
        centerColVec.add(new Integer(1));
        centerColVec.add(new Integer(3));
        centerColVec.add(new Integer(6));
        centerColVec.add(new Integer(7));
       centerColVec.add(new Integer(12));
        centerColVec.add(new Integer(13));

        Vector designHighLightRowVec = new Vector();
        //Limit Decimal Places
        String detectdec = "1.123456789";
        String decafter1 = BTrek.getDecimalConvert().MoneyDecimal(detectdec);
        String decafter2 = BTrek.getDecimalConvert().SAMDecimal(detectdec);
        String decafter3 = BTrek.getDecimalConvert().PieceRateDecimal(detectdec);

        int MoneyTimeLength = decafter1.length() - 2;
        int SAMLength = decafter2.length() - 2;
        int PcsRateLength = decafter3.length() - 2;

        empPayrollTable.setDefaultRenderer(java.sql.Timestamp.class,
                                           new EmpPayrollCellRenderer(altPosVec, centerColVec,
                                                                      empPayrollTable, false,
                                                                      designHighLightRowVec, MoneyTimeLength, SAMLength, PcsRateLength));
        
        empPayrollTable.setDefaultRenderer(java.util.Date.class,
                                           new EmpPayrollCellRenderer(altPosVec, centerColVec,
                                                                      empPayrollTable, false,
                                                                      designHighLightRowVec, MoneyTimeLength, SAMLength, PcsRateLength));

        empPayrollTable.setDefaultRenderer(String.class,
                                           new EmpPayrollCellRenderer(altPosVec, centerColVec,
                                                                      empPayrollTable, false,
                                                                      designHighLightRowVec, MoneyTimeLength, SAMLength, PcsRateLength));
        empPayrollTable.setDefaultRenderer(Integer.class,
                                           new EmpPayrollCellRenderer(altPosVec, centerColVec,
                                                                      empPayrollTable, false,
                                                                      designHighLightRowVec, MoneyTimeLength, SAMLength, PcsRateLength));
        empPayrollTable.setDefaultRenderer(Float.class,
                                           new EmpPayrollCellRenderer(altPosVec, centerColVec,
                                                                      empPayrollTable, false,
                                                                      designHighLightRowVec, MoneyTimeLength, SAMLength, PcsRateLength));
        empPayrollTable.setDefaultRenderer(Boolean.class,
                                           new EmpPayrollCellRenderer(altPosVec, centerColVec,
                                                                      empPayrollTable, false,
                                                                      designHighLightRowVec, MoneyTimeLength, SAMLength, PcsRateLength));
        //adjust the column width
        TableColumn column = null;
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
         int [] widthSize = {85,33,30,30,70,70,70,160,75,45,50,60,70,70,70,70,60,60,65,30,30};
        for(int i=0; i < widthSize.length; i++){
            column = empPayrollTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            
            if((i == 12)||(i == 15)||(i == 17)||(i == 18)){
                cell = new DefaultTableCellRenderer();
                cell.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)cell);
            }
        }
        //calculate
        calcTotalValue();
    }
    // calculate total value of different categories
    private void calcTotalValue(){
        try{
            int normTotalAmt = 0;
            int OTTotalAmt = 0;
            float normTotalTime = 0;
            float OTTotalTime = 0;
            float normTotalWage = 0;
            float OTTotalWage = 0;
            float dailyBonusTotal = 0;
            float grandTotalWage = 0;
            int totalBundleCnt = 0;
            float totalAvgEff = 0;
            float AvgWagePerHr = 0;

            for(int i=0; i < empPayrollTable.getRowCount(); i++){
                //set time to 1 decimal place
                float timeValue = Float.parseFloat(empPayrollTable.getValueAt(i,11).toString());
                empPayrollTable.setValueAt(String.valueOf(timeValue), i,11);

                if(((Boolean)empPayrollTable.getValueAt(i,2)).booleanValue()){ //OverTime shift
                    OTTotalAmt += Integer.parseInt(empPayrollTable.getValueAt(i,9).toString()); //Amt
                    OTTotalTime += Float.parseFloat(empPayrollTable.getValueAt(i,11).toString()); //Time
                    OTTotalWage += Float.parseFloat(empPayrollTable.getValueAt(i,18).toString()); //Wage
                }
                else{ //normal shift
                    normTotalAmt += Integer.parseInt(empPayrollTable.getValueAt(i,9).toString()); //Amt
                    normTotalTime += Float.parseFloat(empPayrollTable.getValueAt(i,11).toString()); //Time
                    normTotalWage += Float.parseFloat(empPayrollTable.getValueAt(i,18).toString()); //Wage
                }
                dailyBonusTotal += Float.parseFloat(empPayrollTable.getValueAt(i,19).toString()); //dailyBonus
                totalBundleCnt += Integer.parseInt(empPayrollTable.getValueAt(i,10).toString()); //bundleCnt
                totalAvgEff += Float.parseFloat(empPayrollTable.getValueAt(i,17).toString()); // totalAvgEff
            }

            totalAvgEff = totalAvgEff/(float)empPayrollTable.getRowCount();

            float totalWageWithoutBonus = OTTotalWage + normTotalWage;
            grandAmt = OTTotalAmt + normTotalAmt;
            grandTime = OTTotalTime + normTotalTime;
            AvgWagePerHr = (totalWageWithoutBonus * 60)/grandTime;
            grandTotalWage = normTotalWage + OTTotalWage + dailyBonusTotal;

            normTotalAmtTxt.setText(String.valueOf(normTotalAmt));
            OTTotalAmtTxt.setText(String.valueOf(OTTotalAmt));

            normTotalTimeTxt.setText( BTrek.getDecimalConvert().DecimalLimit(normTotalTime,1) );
            OTTotalTimeTxt.setText( BTrek.getDecimalConvert().DecimalLimit(OTTotalTime,1) );
            normTotalWageTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(normTotalWage) );
            OTTotalWageTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(OTTotalWage) );
            dailyBonusTotalTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(dailyBonusTotal) );
            bundleCntTxt.setText(String.valueOf(totalBundleCnt));
            GrandTotalWageTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(grandTotalWage) );

            avgEffTxt.setText(BTrek.getDecimalConvert().DecimalLimit(totalAvgEff,1));
            avgPayPerHrTxt.setText(BTrek.getDecimalConvert().MoneyDecimal(AvgWagePerHr));
        } catch (Exception ex){
            JOptionPane.showMessageDialog(MainFrame,"EmpPayroll: calcTotalValue()\n"+ex, BTrek.getRBString("Message"), 1);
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
        }
        else if(source == printButton){
            PrintSMRT.printEmpPayroll();
        }
        else if(source == inspEmpButton){
        	if(dateRangeVec.size() == 1)
                    {
                    try {
                        Vector curRow = (Vector)dateRangeVec.elementAt(0);
                        int selRow = empPayrollTable.getSelectedRow();
                        java.util.Date pre_selDate = (java.util.Date)preseledateformatter.parse(empPayrollTable.getValueAt(selRow, 0).toString());
                        java.util.Date selDate = (java.util.Date)pre_selDate;
                        if(selRow<0){
                            BTrek.getEmpInsp().allstnstatus_flag = true;}
                        else{
                            String shift;
                            shift = (empPayrollTable.getValueAt(selRow, 1).toString());
                            if(Boolean.parseBoolean(empPayrollTable.getValueAt(selRow, 2).toString())){
                                shift = shift+"00";
                            }
                            BTrek.getEmpInsp().selectshift_flag = true;
//                            BTrek.getEmpInsp().setProdid(empPayrollTable.getValueAt(selRow, 4).toString(), empPayrollTable.getValueAt(selRow, 6).toString(), empPayrollTable.getValueAt(selRow, 7).toString(), shift, empPayrollTable.getValueAt(selRow, 3).toString());
                        }
                        BTrek.getEmpInsp().searchEmpByDate_empinspect(EmpIDTxt.getText(), selDate,empPayrollTable.getValueAt(selRow, 1).toString());
                        BTrek.getEmpInsp().selectshift_flag = false;
                    } catch (ParseException ex) {
                        Logger.getLogger(EmpPayroll.class.getName()).log(Level.SEVERE, null, ex);
                    }
        	}
                /*{
                String shift;
                    try {
                        Vector curRow = (Vector)dateRangeVec.elementAt(0);
                        int selRow = empPayrollTable.getSelectedRow();
                        java.util.Date pre_selDate = (java.util.Date)preseledateformatter.parse(empPayrollTable.getValueAt(selRow, 0).toString());                        
                        //JOptionPane.showMessageDialog(null,empPayrollTable.getValueAt(selRow, 0).toString() ,"pre_selDate", JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                        java.util.Date selDate = (java.util.Date)pre_selDate; //Yuha 01 02 2024
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String dateString = empPayrollTable.getValueAt(selRow, 0).toString();
                        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        Date date = inputFormat.parse(dateString);
                        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String formattedDate = outputFormat.format(date);
                        Date dateAfter = dateFormat.parse(formattedDate);
                        //Yuha  01 02 2024
                         // JOptionPane.showMessageDialog(null,formattedDate ,"formattedDate", JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                    
                        
                        if(selRow<0){
                            BTrek.getEmpInsp().allstnstatus_flag = true;}
                        else{
                            shift = (empPayrollTable.getValueAt(selRow, 1).toString());
                            if(Boolean.parseBoolean(empPayrollTable.getValueAt(selRow, 0).toString())){
                                shift = shift+"00";
                            }
                            BTrek.getEmpInsp().selectshift_flag = true;
//                            BTrek.getEmpInsp().setProdid(empPayrollTable.getValueAt(selRow, 4).toString(), empPayrollTable.getValueAt(selRow, 6).toString(), empPayrollTable.getValueAt(selRow, 7).toString(), shift, empPayrollTable.getValueAt(selRow, 3).toString());
                        }
                        //JOptionPane.showMessageDialog(null,shift, "shift", JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                        //JOptionPane.showMessageDialog(null,pre_selDate ,"pre_selDate1", JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                    
                        //JOptionPane.showMessageDialog(null,selRow, "selRow", JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                        //JOptionPane.showMessageDialog(null,selDate  ,"selDate ", JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                        //BTrek.getEmpInsp().setProdid(empPayrollTable.getValueAt(selRow,3).toString(), EmpProdTable.getValueAt(selRow,5).toString(),
                        //EmpProdTable.getValueAt(selRow,7).toString(), (EmpProdTable.getValueAt(selRow,1).toString()), EmpProdTable.getValueAt(selRow,2).toString(),
                        //EmpProdTable.getValueAt(selRow,8).toString(),EmpProdTable.getValueAt(selRow,9).toString(),EmpProdTable.getValueAt(selRow,4).toString());
                        //BTrek.getEmpInsp().setProdid(empPayrollTable.getValueAt(selRow, 4).toString(), empPayrollTable.getValueAt(selRow, 6).toString(), empPayrollTable.getValueAt(selRow, 7).toString(), shift, empPayrollTable.getValueAt(selRow, 3).toString());
                        BTrek.getEmpInsp().searchEmpByDate_empinspect(EmpIDTxt.getText(), dateAfter, empPayrollTable.getValueAt(selRow, 1).toString()); //Yuha 01 02 seldate -> dateAfter
                        BTrek.getEmpInsp().selectshift_flag = false;  // Yuha 01 02 false - > true
                    } catch (ParseException ex) {
                        Logger.getLogger(EmpPayroll.class.getName()).log(Level.SEVERE, null, ex);
                    }
        	}
                    */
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
        if(dateRangeVec.size() == 1){
        	inspEmpButton.setEnabled(true);
        }
        else{
        	inspEmpButton.setEnabled(false);
        }
    }

    public void setData(String EmpID, String EmpName, Vector dateRange, String startDate, String endDate, String totalDay, String shift)
    {
        EmpIDTxt.setText(EmpID);
        EmpNameTxt.setText(EmpName);
        dateRangeVec = dateRange;
        startDateTxt.setText(startDate);
        endDateTxt.setText(endDate);
        totalDayTxt.setText(totalDay);
        shiftTxt.setText(shift);
    }

    public void silentRefresh(){
        displayTable();
    }

    public String getTotalDateNShift(){
        return BTrek.getRBString("PRLTotalPayDate") + ": " + totalDayTxt.getText() +
               "   " + BTrek.getRBString("From") + " " + startDateTxt.getText() +
               " " + BTrek.getRBString("To") + " " + endDateTxt.getText() +
               "   " + BTrek.getRBString("PCShift") + ": " + shiftTxt.getText();
    }

    public String getEmpNameNSkill(){
        return BTrek.getRBString("ELEmpIDNName") + ": " + EmpIDTxt.getText() + "  " + EmpNameTxt.getText() +
               "   " + BTrek.getRBString("EDBSkillLvl") + ": " + skillLevelTxt.getText() + " ";
    }

    public String getAvgEffNWagePerHr(){
        return BTrek.getRBString("OEFAvgEff") + ": " + avgEffTxt.getText() + "%"+
               "   " + BTrek.getRBString("PRLWagePerHour") + ": " + avgPayPerHrTxt.getText() +
               "   " + BTrek.getRBString("BundleCnt") + ": " +bundleCntTxt.getText() + " ";
    }

    public String getNormAmt(){
        return normTotalAmtTxt.getText();
    }

    public String getOTAmt(){
        return OTTotalAmtTxt.getText();
    }

    public String getGrandAmt(){
        return String.valueOf(grandAmt);
    }

    public String getNormTime(){
        return normTotalTimeTxt.getText();
    }

    public String getOTTime(){
        return OTTotalTimeTxt.getText();
    }

    public String getGrandTime(){
        return BTrek.getDecimalConvert().DecimalLimit(grandTime,1);
    }

    public String getNormWage(){
        return normTotalWageTxt.getText();
    }

    public String getOTWage(){
        return OTTotalWageTxt.getText();
    }

    public String getGrandWage(){
        return GrandTotalWageTxt.getText();
    }

    public String getBonus(){
        return dailyBonusTotalTxt.getText();
    }

    public Vector getTableData(){
        Vector curTable = empPayrollTableModel.getAllData();
        Vector printTable = new Vector();
        
        for(int i=0; i < curTable.size(); i++){
            Vector curRow = (Vector)(curTable.elementAt(i));
            Vector newRow = new Vector();
            for(int j=0; j < curRow.size(); j++){
                 if(!((j==21))){
                 	if((j==2) || (j==20)){  //OT and Edit Flag
                 		if(((Boolean)curRow.elementAt(j)).booleanValue()){
                 			newRow.add("Y");
                 		}
                 		else{
                 			newRow.add("-");
                 		}
                 	}
                    else if(j==12){ //PieceRate //14
                        newRow.add(BTrek.getDecimalConvert().PieceRateDecimal(curRow.elementAt(j).toString()));
                    }
                    else if(j==13){ //TimeRate //15
                        newRow.add(BTrek.getDecimalConvert().DecimalLimit(curRow.elementAt(j).toString(),2));
                    }
                    else if(j==14){ //SkillRate //16
                        newRow.add(BTrek.getDecimalConvert().DecimalLimit(curRow.elementAt(j).toString(),2));
                    }    
                    else if(j==15){ //PayRate //17
                        newRow.add(BTrek.getDecimalConvert().PayRateDecimal(curRow.elementAt(j).toString()));
                    }
                    else if(j==16){ //Unit per Hr //18
                        newRow.add(BTrek.getDecimalConvert().DecimalLimit(curRow.elementAt(j).toString(),2));
                    }
                    else if(j==17){ //AvgEff //19
                        newRow.add(BTrek.getDecimalConvert().DecimalLimit(curRow.elementAt(j).toString(),0));
                    }
                    else if(j==18){ //Wage //20
                        newRow.add(BTrek.getDecimalConvert().DecimalLimit(curRow.elementAt(j).toString(),4));
                    }
                    else{
                        newRow.add(curRow.elementAt(j));
                    }
                 }
            }
            printTable.add(newRow);
        }
        return printTable;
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
            Logger.getLogger(EmpPayroll.class.getName()).log(Level.SEVERE, null, ex);
        }     
        setIconImage(icon);
        //System.out.println("IF actived");
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}

