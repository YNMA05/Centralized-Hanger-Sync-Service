// $Id: EmpDataEditor.java,v 1.5 2006/03/15 07:54:01 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 28 Sep 2004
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
import java.util.Set.*;
import java.text.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;


public class EmpDataEditor extends JFrame
            implements ListSelectionListener, ActionListener, WindowListener
{
    //internal field
    boolean extEditFlag = false;

    // ******** GUI variable
    JFrame editorFrame;

    // --- info panel
    JTextField empIDTxt, empNameTxt, skillTxt, shiftTxt, dateTxt;
    JCheckBox OTCBox;

    // -- table panel
    JTable designTable, opTable;
    JScrollPane designSclPane, opSclPane;
    JCheckBox designSeqCBox;

    static int tableWidth = 500;
    static int tableHeight = 50;
    static int dividerPos = 250;

    // --- edit panel
    JButton saveButton, cancelButton, calcTotalButton;
    JTextField stationTxt, MONoTxt, designTxt, qtyTxt,setIDTxt,setsizeTxt;
    JTextField opCodeTxt, pcsRateTxt, SAMTxt;
    JTextField wkDurTxt, shiftRateTxt, skillRateTxt, totalPayTxt, bundleCntTxt;

    JComboBox colorCB, sizeCB;
    JSpinner startTimeSN, endTimeSN;

    GregorianCalendar calendar = new GregorianCalendar(1970,0,1,0,0);
    java.util.Date defaultDate;
    java.util.Date inputDate; //store input date

    //follow the Calender convention, 1-Sunday, 2-Monday, ... 7-Saturday
    public static String [] DAY_OF_WEEK = {"HOLIDAY","SUN","MON","TUE","WED",
                                           "THU","FRI","SAT"};

    // -- edit/new status
    boolean EDIT_FLAG = false;
    String EWkLogIDValue;

    // -- database variable
    Vector designColName;
    Vector designRowData;

    Vector opColName;
    Vector opRowData;

    String normRate;
    String OTRate;
    
    private SimpleDateFormat returnDateFormatter = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss.0");

    static String designQuery = "SELECT CAST(M.MODate AS DATETIME), M.MONo, BK.DesignNo, BK.DesignDesc,BK.DESIGNCOLOR,BK.ARTICLESIZE,BK.SETID,BK.SETSIZE\n" +
                                "FROM MO M,MOQUANTITY MQ,BKPRODUCTION BK\n" +
                                "WHERE M.MONo IN (SELECT DISTINCT(MONo) FROM Production) \n" +
                                "AND M.MONO=MQ.MONO AND MQ.MONO=BK.MONO AND MQ.DESIGNCOLOR=BK.DESIGNCOLOR AND M.MONO=BK.MONO\n" +
                                "AND MQ.ARTICLESIZE=BK.ARTICLESIZE AND MQ.SETID=BK.SETID AND MQ.SETSIZE=BK.SETSIZE\n" +
                                "ORDER BY MQ.MONo, MQ.ARTICLEID,MQ.DESIGNCOLOR";

    static String opQuery = "SELECT OpCode, Description, PieceRate, SAM FROM Operation";
    static String opSeqQuery = "SELECT O.OpCode, O.Description, O.PieceRate, O.SAM "+
                               "FROM Operation O, DesignSeq D "+
                               "WHERE O.OpCode=D.OpCode AND D.DesignCode=? "+
                               "ORDER BY D.SeqNo";

    static String wkTimeQuery = "SELECT CAST(R.BundleLogin AS DATETIME), "+
                                "CAST(E.EndWorkTime AS DATETIME) FROM CLIENTDB.dbo.PREV_EWL E "
                                + "inner join ONLINEBTREKDB.dbo.BundleRecord R ON E.EWkLogID=?";

    static String allColorQuery = "SELECT Color FROM Color_DB";
    static String allSizeQuery = "SELECT Sizes FROM Size_DB";

    static String designColorQuery = "SELECT DISTINCT(DesignColor) FROM Production WHERE MONo=?";
    static String designSizeQuery = "SELECT DISTINCT(ARTICLESIZE) FROM Production WHERE MONo=? AND DesignColor=?";

    static String skillRateQuery = "SELECT Percentdev FROM SkillPay WHERE SkillLevel=?";
    static String shiftRateQuery = "SELECT Normal, Overtime FROM PayCat WHERE DayOfWeek=? AND Shift=?";

    static String updEWLQuery = "UPDATE PREV_EWL SET PieceCnt=?, PieceRate=?, SAM=?, "+
                                "StartWorkTime=?, EndWorkTime=?, WorkDuration=?, NormalRate=?, OverTimeRate=?, PercentDev=?, EditFlag='Y', BundleCnt=? "+
                                "WHERE EWKLogID=?";

    
    static String empInfoQuery = "SELECT E.FirstName, E.LastName, S.DailyBonus "+
                                 "FROM Emp E, SkillPay S WHERE E.EmpID=? AND E.SkillLevel=S.SkillLevel";
                                 
    
    static String chkExistQuery = "Select count(*) from PREV_EWL WHERE "+
    						"PRODLINE=? AND CURWKDATE=? AND SHIFT=? AND EMPID=? AND "+
    						"PRODID=? AND OPCODE=? AND STATIONID=?";
    						
    static String insEWLQuery = "INSERT INTO EWL (CurWkDate, EmpID, EmpFName, EmpLName, "+
                                "ProdLine, Shift, ProdID, OpCode, OpDesc, "+
                                "StartWorkTime, EndWorkTime, PieceCnt, PieceRate, SAM, StationID, "+
                                "SkillLevel, PercentDev, DailyBonus,"+
                                "NormalRate, OverTimeRate, DesignCode, WorkDuration, EditFlag, BundleCnt,Section) VALUES "+
                                "(?,?,?,?,"+
                                "?,?,?,?,?,"+
                                "?,?,?,?,?,?,"+
                                "?,?,?,"+
                                "?,?,?,?,'Y',?,'0')";

	static String findEwkIDQuery = "Select EWKLOGID from EWL WHERE "+
    						"PRODLINE=? AND CURWKDATE=? AND SHIFT=? AND EMPID=? AND "+
    						"PRODID=? AND OPCODE=? AND STATIONID=?";

	static String copyEWLQuery = "INSERT INTO PREV_EWL "+
    	"(EWKLOGID,CURWKDATE,EMPID,EMPFNAME,EMPLNAME,PRODLINE,SHIFT,"+
    	"PRODID,OPCODE,OPDESC,SECTION,STARTWORKTIME,ENDWORKTIME,"+
    	"PIECECNT,PIECERATE,BUNDLECNT,LASTBUNDLEPPB,SAM,STATIONID,"+
    	"SKILLLEVEL,PERCENTDEV,DAILYBONUS,NORMALRATE,OVERTIMERATE,"+
    	"DESIGNCODE,WORKDURATION,EDITFLAG,MONO,DESIGNCOLOR,DESIGNSIZE) "+
        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ";
    	
    	String sel_Ewl="SELECT EWKLOGID,CURWKDATE,EMPID,EMPFNAME,EMPLNAME,PRODLINE,SHIFT,"+
    	"PRODID,OPCODE,OPDESC,SECTION,STARTWORKTIME,ENDWORKTIME,"+
    	"PIECECNT,PIECERATE,BUNDLECNT,LASTBUNDLEPPB,SAM,STATIONID,"+
    	"SKILLLEVEL,PERCENTDEV,DAILYBONUS,NORMALRATE,OVERTIMERATE,"+
    	"DESIGNCODE,WORKDURATION,EDITFLAG "+
    	"FROM EWL "+
    	"WHERE EWKLOGID=?";
        String sel_prod = "SELECT MONO,DESIGNCOLOR,DESIGNSIZE FROM PRODUCTION WHERE PRODID = ? ";
        
        static String copyEWLQuery_record = "INSERT INTO PREV_EWL_Record "+
    	"(EWKLOGID,CURWKDATE,EMPID,EMPFNAME,EMPLNAME,PRODLINE,SHIFT,"+
    	"PRODID,OPCODE,OPDESC,SECTION,STARTWORKTIME,ENDWORKTIME,"+
    	"PIECECNT,PIECERATE,BUNDLECNT,LASTBUNDLEPPB,SAM,STATIONID,"+
    	"SKILLLEVEL,PERCENTDEV,DAILYBONUS,NORMALRATE,OVERTIMERATE,"+
    	"DESIGNCODE,WORKDURATION,EDITFLAG) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ";
    	
    	static String selEWLQuery_record ="SELECT EWKLOGID,CURWKDATE,EMPID,EMPFNAME,EMPLNAME,PRODLINE,SHIFT,"+
    	"PRODID,OPCODE,OPDESC,SECTION,STARTWORKTIME,ENDWORKTIME,"+
    	"PIECECNT,PIECERATE,BUNDLECNT,LASTBUNDLEPPB,SAM,STATIONID,"+
    	"SKILLLEVEL,PERCENTDEV,DAILYBONUS,NORMALRATE,OVERTIMERATE,"+
    	"DESIGNCODE,WORKDURATION,EDITFLAG "+
    	"FROM EWL "+
    	"WHERE EWKLOGID=?";
    	
    static String delEWLQuery = "DELETE FROM EWL WHERE EWKLOGID=?";
    static PreparedStatement psDesignQuery;
    static PreparedStatement psOpQuery;
    static PreparedStatement psOpSeqQuery;
    static PreparedStatement psWkTimeQuery;
    static PreparedStatement psAllColorQuery;
    static PreparedStatement psAllSizeQuery;
    static PreparedStatement psDesignColorQuery;
    static PreparedStatement psDesignSizeQuery;
    static PreparedStatement psSkillRateQuery;
    static PreparedStatement psShiftRateQuery;
    static PreparedStatement psUpdEWLQuery;
    static PreparedStatement psEmpInfoQuery;
    static PreparedStatement psChkExistQuery;
    static PreparedStatement psInsEWLQuery;
    static PreparedStatement psFindEwkIDQuery;
    static PreparedStatement psCopyEWLQuery;
    static PreparedStatement psDelEWLQuery;
    static PreparedStatement pscopyEWLQuery_record;
    static PreparedStatement psselEWLQuery_record;
    static PreparedStatement pssel_Ewl;
    static PreparedStatement pssel_prod;

    //constructor
    public EmpDataEditor(){
        super(BTrek.getRBString("EDEFrameTitle"));

        editorFrame = this;
        this.addWindowListener(this);

        designColName = new Vector();
        designColName.add(BTrek.getRBString("TCMODate"));
        designColName.add(BTrek.getRBString("TCMONo"));
        designColName.add(BTrek.getRBString("TCMODesign"));
        designColName.add(BTrek.getRBString("TCMODesignDescS"));
        designColName.add(BTrek.getRBString("TDsnColor"));
        designColName.add(BTrek.getRBString("TArticleSize"));
        designColName.add(BTrek.getRBString("SDBCodeShort"));
        designColName.add(BTrek.getRBString("SsizeDBCodeShort"));

        opColName = new Vector();
        opColName.add(BTrek.getRBString("TCODBOpCode"));
        opColName.add(BTrek.getRBString("TCODBDesc"));
        opColName.add(BTrek.getRBString("TCODBPcsRate"));
        opColName.add(BTrek.getRBString("TCODBSAM"));

        defaultDate = calendar.getTime();

        initPreparedStatement();
        createContent();
        pack();

        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psDesignQuery = BTrek.getMasterDB().getPreStat(designQuery);
            psOpQuery = BTrek.getMasterDB().getPreStat(opQuery);
            psOpSeqQuery = BTrek.getMasterDB().getPreStat(opSeqQuery);
            psWkTimeQuery = BTrek.getDB().getPreStat(wkTimeQuery);

            psAllColorQuery = BTrek.getMasterDB().getPreStat(allColorQuery);
            psAllSizeQuery = BTrek.getMasterDB().getPreStat(allSizeQuery);
            psDesignColorQuery = BTrek.getMasterDB().getPreStat(designColorQuery);
            psDesignSizeQuery = BTrek.getMasterDB().getPreStat(designSizeQuery);

            psSkillRateQuery = BTrek.getMasterDB().getPreStat(skillRateQuery);
            psShiftRateQuery = BTrek.getMasterDB().getPreStat(shiftRateQuery);

            psUpdEWLQuery = BTrek.getDB().getPreStat(updEWLQuery);

            psEmpInfoQuery = BTrek.getMasterDB().getPreStat(empInfoQuery);
            
            psChkExistQuery = BTrek.getDB().getPreStat(chkExistQuery);
            psInsEWLQuery = BTrek.getDB().getPreStat(insEWLQuery);
            psFindEwkIDQuery = BTrek.getDB().getPreStat(findEwkIDQuery);
            psCopyEWLQuery = BTrek.getDB().getPreStat(copyEWLQuery);
            
            pssel_prod = BTrek.getMasterDB().getPreStat(sel_prod);
            psDelEWLQuery = BTrek.getDB().getPreStat(delEWLQuery);
            pscopyEWLQuery_record = BTrek.getMasterDB().getPreStat(copyEWLQuery_record);
            psselEWLQuery_record = BTrek.getDB().getPreStat(selEWLQuery_record);
            pssel_Ewl = BTrek.getDB().getPreStat(sel_Ewl);
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    /**********************************************************************
     * main function call of this class that creates the GUI interface for
     * main code database access
     **********************************************************************/
    private void createContent (){
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = editorFrame.getContentPane();
        FormLayout layout = new FormLayout("F:P:G,P","P,F:P:G");
        PanelBuilder builder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();
        builder.add(createInfoPanel(), cc.xywh(1,1,2,1));
        builder.add(createDesignOpPanel(), cc.xy(1,2));
        builder.add(createEditFormPanel(), cc.xy(2,2));
        contentPane.add(builder.getPanel(), BorderLayout.CENTER);
    }

    /***************************************************
     * Creating dataInfoPanel
     ***************************************************/
    private JPanel createInfoPanel(){
        empIDTxt = new JTextField();
        empNameTxt = new JTextField();
        skillTxt = new JTextField();
        shiftTxt = new JTextField();
        dateTxt = new JTextField();
        dateTxt.setHorizontalAlignment(JTextField.CENTER);
        OTCBox = new JCheckBox("("+BTrek.getRBString("EDEOT")+")");
        OTCBox.addActionListener(this);
        OTCBox.setOpaque(false);
        empIDTxt.setEditable(false);
        empNameTxt.setEditable(false);
        skillTxt.setEditable(false);
        shiftTxt.setEditable(false);
        dateTxt.setEditable(false);
        OTCBox.setEnabled(false);

        FormLayout infoForm = new FormLayout("10dlu, R:P, 4dlu, 80dlu, "+ //EmpID and Date
                                             "3dlu, 15dlu, P, 4dlu, 30dlu, 4dlu, P, 10dlu,"+ //EmpName and Shift
                                             "P, 4dlu, 30dlu, 10dlu",     //Skill Level
                                             "5dlu, P, 3dlu, P, 5dlu"   //2 rows
                                            );
        PanelBuilder infoBuilder = new PanelBuilder(infoForm);
        CellConstraints cc = new CellConstraints();
        infoBuilder.addLabel(BTrek.getRBString("ELEmpIDNName"), cc.xy(2,2));
        infoBuilder.add(empIDTxt, cc.xy(4,2));
        infoBuilder.add(empNameTxt, cc.xywh(6,2,6,1));
        infoBuilder.addLabel(BTrek.getRBString("EDBSkillLvl"), cc.xy(13,2));
        infoBuilder.add(skillTxt, cc.xy(15, 2));

        infoBuilder.addLabel(BTrek.getRBString("Date"), cc.xy(2,4));
        infoBuilder.add(dateTxt, cc.xy(4,4));
        infoBuilder.addLabel(BTrek.getRBString("WSShift"), cc.xy(7,4));
        infoBuilder.add(shiftTxt, cc.xy(9,4));
        infoBuilder.add(OTCBox, cc.xy(11,4));
        infoBuilder.getPanel().setBackground(new Color(220,215,200));
        return infoBuilder.getPanel();
    }

    /*********************************************************
     * Creating design and Oplist table
     *********************************************************/
    private JPanel createDesignOpPanel(){
        designTable = new JTable();
        designTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        designTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        designTable.getSelectionModel().addListSelectionListener(this);

        designSclPane = new JScrollPane(designTable);
        designSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        designSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        designSclPane.setBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY));
        designSclPane.getViewport().setBackground(Color.WHITE);

        opTable = new JTable();
        opTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        opTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        opTable.getSelectionModel().addListSelectionListener(this);

        opSclPane = new JScrollPane(opTable);
        opSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        opSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        opSclPane.setBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY));
        opSclPane.getViewport().setBackground(Color.WHITE);

        designSeqCBox = new JCheckBox(BTrek.getRBString("EDEOpSeqInDesign"));
        designSeqCBox.addActionListener(this);

        FormLayout designForm = new FormLayout("5dlu, P:G, 5dlu",
                                               "3dlu, P, 2dlu, F:P:G"
                                              );
        PanelBuilder designBuilder = new PanelBuilder(designForm);
        CellConstraints cc = new CellConstraints();
        designBuilder.addTitle(BTrek.getRBString("EDEMODesignTitle"), cc.xy(2,2));
        designBuilder.add(designSclPane, cc.xywh(1,4,3,1));

        FormLayout opcodeForm = new FormLayout("5dlu, P:G, 5dlu",
                                               "3dlu, P, 2dlu, F:P:G"
                                              );
        PanelBuilder opcodeBuilder = new PanelBuilder(opcodeForm);
        opcodeBuilder.addTitle(BTrek.getRBString("ODBOpCodeL"), cc.xy(2,2));
        opcodeBuilder.add(opSclPane, cc.xywh(1,4,3,1));

        JSplitPane splPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splPane.setDividerLocation(dividerPos);
        splPane.setTopComponent(designBuilder.getPanel());
        splPane.setBottomComponent(opcodeBuilder.getPanel());

        JPanel designSeqPane = new JPanel(new BorderLayout());
        designSeqPane.add(designSeqCBox);
        designSeqPane.setBorder(new EmptyBorder(7,5,7,5));

        JPanel tablePane = new JPanel(new BorderLayout());
        tablePane.add(splPane, BorderLayout.CENTER);
        tablePane.add(designSeqPane, BorderLayout.SOUTH);
        tablePane.setBorder(new MatteBorder(1,0,1,1,Color.LIGHT_GRAY));

        return tablePane;
    }

    private void DebugLog(String strMsg) { //added by fiza 161121 //Edit by Yuha 16 01 2026
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
try {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");

        LocalDateTime now = LocalDateTime.now();
        String strDate = dtf.format(now);
        String strDateTime = dtf2.format(now);

        // Log folder
        String logDir = "D:\\V20Logs";
        Path logPath = Paths.get(logDir);

        // Create folder if not exist
        Files.createDirectories(logPath);

        // Log file per day
        String fileName = "DebugLog_" + strDate + ".txt";
        Path filePath = logPath.resolve(fileName);

        String fullMsg = strDateTime + "    " + strMsg + System.lineSeparator();

        Files.write(
            filePath,
            fullMsg.getBytes(),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );

    } catch (IOException e) {
        e.printStackTrace();
    }

    } //added by fiza 161121
    /*********************************************************
     * Creating edit form panel
     *********************************************************/
    private JPanel createEditFormPanel(){
        saveButton = new JButton(BTrek.getRBString("SaveButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));

        String imagePath = BTrek.getIconPath()+"16x16/Calculator.png";
        ImageIcon icon = new ImageIcon(imagePath);
        calcTotalButton = new JButton(icon);
        calcTotalButton.setMargin(new Insets(0,0,0,0));

        saveButton.addActionListener(this);
        cancelButton.addActionListener(this);
        calcTotalButton.addActionListener(this);

        stationTxt = SMCUtility.createIntegerTextField();
        MONoTxt = new JTextField();
        designTxt = new JTextField();
        qtyTxt = SMCUtility.createIntegerTextField();
        opCodeTxt = new JTextField();
        pcsRateTxt = new JTextField();
        SAMTxt = new JTextField();
        MONoTxt.setEditable(false);
        designTxt.setEditable(false);
        opCodeTxt.setEditable(false);
        setIDTxt = new JTextField(8);
        setIDTxt.setEditable(false);
        setsizeTxt = new JTextField(8);
        setsizeTxt.setEditable(false);
        wkDurTxt = new JTextField();
        shiftRateTxt = SMCUtility.createFloatTextField();
        skillRateTxt = SMCUtility.createFloatTextField();
        totalPayTxt = new JTextField();
        totalPayTxt.setEditable(false);
        bundleCntTxt = SMCUtility.createIntegerTextField();

        SpinnerDateModel sTimeModel = new SpinnerDateModel(defaultDate,
                                      null,
                                      null,
                                      Calendar.MINUTE);
        SpinnerDateModel eTimeModel = new SpinnerDateModel(defaultDate,
                                      null,
                                      null,
                                      Calendar.MINUTE);

        startTimeSN= new JSpinner(sTimeModel);
        startTimeSN.setEditor(new JSpinner.DateEditor(startTimeSN, "dd/MM/yy hh:mm:ss a"));
        JFormattedTextField stf = ((JSpinner.DateEditor)startTimeSN.getEditor()).getTextField();
        stf.setHorizontalAlignment(JFormattedTextField.CENTER);

        endTimeSN= new JSpinner(eTimeModel);
        endTimeSN.setEditor(new JSpinner.DateEditor(endTimeSN, "dd/MM/yy hh:mm:ss a"));
        JFormattedTextField etf = ((JSpinner.DateEditor)endTimeSN.getEditor()).getTextField();
        etf.setHorizontalAlignment(JFormattedTextField.CENTER);


        Vector testing = new Vector();
        colorCB = new JComboBox();
        sizeCB = new JComboBox();
		colorCB.addActionListener(this);
		
        SMCUtility.CheckTextFieldForComma(pcsRateTxt);
        SMCUtility.CheckTextFieldForComma(SAMTxt);
        SMCUtility.CheckTextFieldForComma(wkDurTxt);
        
        FormLayout editForm = new FormLayout("5dlu, R:P, 4dlu, 100dlu, 4dlu, P, 5dlu",
                                             //station, separator
                                             "5dlu, P, 2dlu, P, 2dlu, "+
                                             //MONo,design,color,size.qty
                                             "P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu,  P, 1dlu, P, 1dlu,P, 3dlu, "+
                                             //opcode,pcsRate,SAM, separator
                                             "P, 1dlu, P, 1dlu, P, 2dlu, P, 2dlu, "+
                                             //startTime, endTime, workStation, separator
                                             "P, 1dlu, P, 1dlu, P, 2dlu, P, 2dlu, "+
                                             //shiftRate, skillRate, separator
                                             "P, 1dlu, P, 2dlu, P, 2dlu, "+
                                             //total pay
                                             "P, 2dlu, P, 5dlu"
                                            );
        PanelBuilder editBuilder = new PanelBuilder(editForm);
        CellConstraints cc = new CellConstraints();
        editBuilder.addLabel(BTrek.getRBString("ELStation"),cc.xy(2,2));
        editBuilder.add(stationTxt, cc.xy(4,2));
        editBuilder.addSeparator("", cc.xywh(2,4,5,1));

        editBuilder.addLabel(BTrek.getRBString("MONo"),cc.xy(2,6));
        editBuilder.add(MONoTxt, cc.xy(4,6));
        editBuilder.addLabel(BTrek.getRBString("MODesign"),cc.xy(2,8));
        editBuilder.add(designTxt, cc.xy(4,8));
        editBuilder.addLabel(BTrek.getRBString("TDsnColor"),cc.xy(2,10));
        editBuilder.add(colorCB, cc.xy(4,10));
        editBuilder.addLabel(BTrek.getRBString("TArticleSize"),cc.xy(2,12));
        editBuilder.add(sizeCB, cc.xy(4,12));
        
        editBuilder.addLabel(BTrek.getRBString("SDBCodeShort"), cc.xy(2,14));
        editBuilder.add(setIDTxt, cc.xy(4,14));
        editBuilder.addLabel(BTrek.getRBString("SsizeDBCodeShort"), cc.xy(2,16));
        editBuilder.add(setsizeTxt, cc.xy(4,16));
        
        editBuilder.addLabel(BTrek.getRBString("ProdQtyL"),cc.xy(2,18));
        editBuilder.add(qtyTxt, cc.xy(4,18));
        editBuilder.addLabel(BTrek.getRBString("BundleCnt"),cc.xy(2,20));
        editBuilder.add(bundleCntTxt, cc.xy(4,20));

        editBuilder.addLabel(BTrek.getRBString("ODBOpCode"),cc.xy(2,22));
        editBuilder.add(opCodeTxt, cc.xy(4,22));
        editBuilder.addLabel(BTrek.getRBString("ODBPcsRateL"),cc.xy(2,24));
        editBuilder.add(pcsRateTxt, cc.xy(4,24));
        editBuilder.addLabel(BTrek.getRBString("ODBSAM"),cc.xy(2,26));
        editBuilder.add(SAMTxt, cc.xy(4,26));
        editBuilder.addSeparator("", cc.xywh(2,28,5,1));

        editBuilder.addLabel(BTrek.getRBString("WSStartT"),cc.xy(2,30));
        editBuilder.add(startTimeSN, cc.xy(4,30));
        editBuilder.addLabel(BTrek.getRBString("WSEndT"),cc.xy(2,32));
        editBuilder.add(endTimeSN, cc.xy(4,32));
        editBuilder.addLabel(BTrek.getRBString("WSDuration"),cc.xy(2,34));
        editBuilder.add(wkDurTxt, cc.xy(4,34));
        editBuilder.addLabel(BTrek.getRBString("TimeMin"),cc.xy(6,34));
        editBuilder.addSeparator("", cc.xywh(2,36,5,1));

        editBuilder.addLabel(BTrek.getRBString("PDBShiftRateL"),cc.xy(2,38));
        editBuilder.add(shiftRateTxt, cc.xy(4,38));
        editBuilder.addLabel(BTrek.getRBString("PDBSklRate"),cc.xy(2,40));
        editBuilder.add(skillRateTxt, cc.xy(4,40));
        editBuilder.addSeparator("", cc.xywh(2,42,5,1));

        editBuilder.addLabel(BTrek.getRBString("ProdTotalWageL"),cc.xy(2,44));
        editBuilder.add(totalPayTxt, cc.xy(4,44));
        editBuilder.add(calcTotalButton, cc.xy(6,44));
        editBuilder.addLabel(BTrek.getRBString("EDEShowCalc"), cc.xy(4,46));
        editBuilder.getPanel().setBorder(new MatteBorder(1,0,1,0, Color.LIGHT_GRAY));

        // --------- build button pane -----------------
        JPanel buttonPane = ButtonBarFactory.buildRightAlignedBar(saveButton, cancelButton);
        buttonPane.setBorder(new EmptyBorder(5,5,5,5));
        buttonPane.setBackground(new Color(220,215,200));

        // -------- join all the panel to form edit pane --------
        JPanel editPane = new JPanel(new BorderLayout());
        editPane.add(editBuilder.getPanel(), BorderLayout.CENTER);
        editPane.add(buttonPane, BorderLayout.SOUTH);

        return editPane;
    }
    /*******************************************************************
     *  Internal Functions/Procedures
     *
     *  1) Display Function and Configuration Functions on the
     *     display components6
     *  2) ACTION functions for the table selection and buttions
     *  3) Other util functions ie createCloseButtons, enableEditForm
     *******************************************************************/

    private void setFormEditMode(boolean editMode){
        EDIT_FLAG = editMode;

        stationTxt.setEditable(!editMode);
        colorCB.setEnabled(!editMode);
        sizeCB.setEnabled(!editMode);
        colorCB.setForeground(Color.BLACK);
        sizeCB.setForeground(Color.BLACK);
        OTCBox.setEnabled(!editMode);
    }


    /************************************************
     * execute SQL query to fetch all data from main
     * database and display it in the table
     ************************************************/
    private void displayDesign(){

        try{
            designRowData = BTrek.getMasterDB().preQueryToVector(psDesignQuery);
            MyTableModel newTable = new MyTableModel(designRowData, designColName);
            TableSorter sorter = new TableSorter(newTable);
            designTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(designTable);
            designTable.getTableHeader().setReorderingAllowed(false);

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {80,90,90,200,90,90};
        for(int i=0; i < widthSize.length; i++){
            column = designTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger

            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }

    }

    private void displayOp(){
        try{
            int selRow = designTable.getSelectedRow();
            if((selRow >=0) &&
                    (designSeqCBox.isSelected())){
                psOpSeqQuery.setString(1, designTable.getValueAt(selRow,2).toString());
                opRowData = BTrek.getMasterDB().preQueryToVector(psOpSeqQuery);
            }
            else{
                opRowData = BTrek.getMasterDB().preQueryToVector(psOpQuery);
            }
            for(int i=0;i<opRowData.size();i++)
            {
                Vector dataRow = (Vector)opRowData.elementAt(i);
                String PcsRateString = dataRow.elementAt(2).toString();
                String SAMString = dataRow.elementAt(3).toString();
                PcsRateString = BTrek.getDecimalConvert().PieceRateDecimal(PcsRateString);
                SAMString = BTrek.getDecimalConvert().SAMDecimal(SAMString);
                dataRow.setElementAt(PcsRateString,2);
                dataRow.setElementAt(SAMString,3);
            }
            MyTableModel newTable = new MyTableModel(opRowData, opColName);
            TableSorter sorter = new TableSorter(newTable);
            opTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(opTable);
            opTable.getTableHeader().setReorderingAllowed(false);

            TableColumnModel tcm = opTable.getColumnModel();
            TableColumn tc = tcm.getColumn(2);
            DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
            colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
            tc.setCellRenderer((TableCellRenderer)colRenderer);

            tcm = opTable.getColumnModel();
            tc = tcm.getColumn(3);
            colRenderer = new DefaultTableCellRenderer();
            colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
            tc.setCellRenderer((TableCellRenderer)colRenderer);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {100,200,80,80};
        for(int i=0; i < widthSize.length; i++){
            column = opTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }

    private void refreshColorCB(){
        try{
            Vector colorVec;
            if(!MONoTxt.getText().equals("")){
                psDesignColorQuery.setString(1, MONoTxt.getText());
                colorVec = BTrek.getMasterDB().preQueryToVector(psDesignColorQuery);
            }
            else{
                colorVec = new Vector();
            }
            DefaultComboBoxModel colorModel = new DefaultComboBoxModel(colorVec);
            colorCB.setModel(colorModel);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, "EmpDataEditor: refreshColorCB()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    }

    private void refreshSizeCB(){
        try{
            Vector sizeVec;
            if(!MONoTxt.getText().equals("")){
                psDesignSizeQuery.setString(1, MONoTxt.getText());
                psDesignSizeQuery.setString(2, colorCB.getSelectedItem().toString());                
                sizeVec = BTrek.getMasterDB().preQueryToVector(psDesignSizeQuery);
            }
            else{
                sizeVec = new Vector();
            }
            DefaultComboBoxModel sizeModel = new DefaultComboBoxModel(sizeVec);
            sizeCB.setModel(sizeModel);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, "EmpDataEditor: refreshSizeCB()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    }

    private void saveAction(){
        DebugLog("EmpDataEditor.java(saveAction), 1\n");
        String confirmTxt = (EDIT_FLAG ? BTrek.getRBString("EDEUpdateMsg")
                             : BTrek.getRBString("EDEAddMsg"));
        
        String confirmTitle = BTrek.getRBString("DelConfirmTitle");
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;

        int selectedValue = -1;

        if(formInputValid()){
            selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                            optionType, msgType);
        }
        if(selectedValue == 0){
            try{
                java.sql.Date curWkDate = new java.sql.Date(calendar.getTime().getTime());
                String empID = empIDTxt.getText();
                psEmpInfoQuery.setString(1, empID);
                Vector empInfoVec = BTrek.getMasterDB().preQueryToVector(psEmpInfoQuery);

                String empFName = "";
                String empLName = "";
                float dailyBonus = 0;

                if(empInfoVec.size() >= 0){
                    Vector rowData = (Vector)empInfoVec.elementAt(0);
                    empFName = rowData.elementAt(0).toString();
                    empLName = rowData.elementAt(1).toString();
                    dailyBonus = Float.parseFloat(rowData.elementAt(2).toString());
                }

                int shift = Integer.parseInt(shiftTxt.getText());
                if(OTCBox.isSelected()){
                    shift = shift * 100;
                }
                String combinesize="";
                if(setIDTxt.getText().toString().equals("")&&setsizeTxt.getText().toString().equals(""))
                    combinesize=sizeCB.getSelectedItem().toString();
                else
                    combinesize=setIDTxt.getText().toString()+setsizeTxt.getText().toString()+sizeCB.getSelectedItem().toString()+designTxt.getText().toString();
                String prodID = MONoTxt.getText() +
                                colorCB.getSelectedItem().toString() +
                                combinesize;//sizeCB.getSelectedItem().toString();

                String opCode = opCodeTxt.getText();
                int opSelRow = opTable.getSelectedRow();

                String opDesc = "";
                if(opSelRow >= 0){
                    opDesc = opTable.getValueAt(opSelRow,1).toString();
                }
                String stationID = stationTxt.getText();
                String skillLevel = skillTxt.getText();
                String designCode = designTxt.getText();
                int pieceCnt = Integer.parseInt(qtyTxt.getText());
                float pieceRate = Float.parseFloat(pcsRateTxt.getText());
                float SAM = Float.parseFloat(SAMTxt.getText());
                String datestr = returnDateFormatter.format(startTimeSN.getValue());
                String dateendstr = returnDateFormatter.format(endTimeSN.getValue());
                int wkDuration = Math.round((Float.parseFloat(wkDurTxt.getText()) * 60));
                float normRate = Float.parseFloat(shiftRateTxt.getText()); //set to be the same as OT
                float OTRate = Float.parseFloat(shiftRateTxt.getText());   //set to be the same as norm
                float skillRate = Float.parseFloat(skillRateTxt.getText());
                int bundleCnt = Integer.parseInt(bundleCntTxt.getText());
                if(EDIT_FLAG){
                    if(pieceCnt > 0){
	                   psUpdEWLQuery.setInt(1,pieceCnt); //PieceCnt
                           SimpleDateFormat txtdate = new SimpleDateFormat("dd/MM/yyyy");
                           GregorianCalendar calVar = new GregorianCalendar();
                           java.util.Date date = txtdate.parse(dateTxt.getText());
                           calVar.setTime(date);
                           java.sql.Date startDate = new java.sql.Date(calVar.getTimeInMillis());
                           String d = new java.sql.Date(startDate.getTime()).toString();
                           String y= d.substring(0, 4);   //get year eg.2013
                           String mm= d.substring(5, 7); 
                           String dd = d.substring(8, 10);
                           BTrek.get_empdata().Extra_Edit_pcs("SMARTMRT", "SMC_Report_Payroll", y, mm, dd, EWkLogIDValue, String.valueOf(pieceCnt), 
                                   String.valueOf(pieceRate), String.valueOf(SAM), datestr, dateendstr, String.valueOf(wkDuration), String.valueOf(normRate),
                                   String.valueOf(OTRate), String.valueOf(skillRate), String.valueOf(bundleCnt),prodID,opCode, String.valueOf(shift),empID);

	                    if(extEditFlag){ //call refresh all display to update their table after save
	                    	BTrek.getOpProdSummary().getEmpProd().updateAllDisplay();
	                    }
	                    else{
		                    //close editor and refresh the Production view
		                    BTrek.getProdEdit().viewProdEditAction();
		                    BTrek.getProdEdit().refreshCalendar();
	                    }

	                    closeFrame();
			    ExportEWL.ExportByDate(new java.sql.Date(inputDate.getTime()));	                    
                    }
                    else{
                    	JOptionPane.showMessageDialog(null, BTrek.getRBString("useDelFunc"), BTrek.getRBString("Message"), 1);                    	
                    }
                } 
                else{
                    //System.out.println("Add Record");
                    //when add new record in PREV_EWL
                    //(1) check if same record exist, if so quit
                    //(2) if not exist, insert in EWL table first (to obtain the correct EWkLogID)
                    //(3) copy new entry in PREV_EWL and delete from EWL table 
                    String prod_mono="",prod_color="",prod_size="";
                    pssel_prod.setString(1, prodID);
                    Vector Vec_curRow =BTrek.getMasterDB().preQueryToVector(pssel_prod);
                    for(int ii=0; ii < Vec_curRow.size();ii++){
                         Vector prod_curRow = (Vector)Vec_curRow.elementAt(ii);
                         prod_mono = prod_curRow.elementAt(0).toString();
                         prod_color= prod_curRow.elementAt(1).toString();
                         prod_size= prod_curRow.elementAt(2).toString();
                    }
                    Vector second_curRow = EWLUTIL.Vec_array(prod_color, prod_mono, prod_size, designCode);
                    String color = "",qty="",desc="";
                    for(int ji=0; ji < second_curRow.size(); ji++){
                        Vector curRow = (Vector)second_curRow.elementAt(ji);
                        color = curRow.elementAt(0).toString();
                        qty = curRow.elementAt(1).toString();
                        desc = curRow.elementAt(2).toString();
                    }
                    
                    SimpleDateFormat txtdate = new SimpleDateFormat("dd/MM/yyyy");
                    GregorianCalendar calVar = new GregorianCalendar();
                    java.util.Date date = txtdate.parse(dateTxt.getText());
                    calVar.setTime(date);

                   java.sql.Date startDate = new java.sql.Date(calVar.getTimeInMillis());
                   String d = new java.sql.Date(startDate.getTime()).toString();
                   String y= d.substring(0, 4);   //get year eg.2013
                   String mm= d.substring(5, 7); 
                   String dd = d.substring(8, 10);
                   Vector add_newRow=new Vector();
                 //  add_newRow.add("1");//0
                   add_newRow.add(curWkDate+" 00:00:00.0");//1
                   add_newRow.add(empID);//2
                   add_newRow.add(empFName);//3
                   add_newRow.add(empLName);//4
                   add_newRow.add(BTrek.getProductionLine());//5
                   add_newRow.add(shift);//6
                   add_newRow.add(prodID);//7
                   add_newRow.add(opCode);//8
                   add_newRow.add(opDesc);//9
                   add_newRow.add(0);//10
                   add_newRow.add(datestr);//11
                   add_newRow.add(dateendstr);//12
                   add_newRow.add(pieceCnt);//13
                   add_newRow.add(0);//13  inpiececnt
                   add_newRow.add(pieceRate);//14
                   add_newRow.add(bundleCnt);//15
                   add_newRow.add(1);//16
                   add_newRow.add(SAM);//17
                   add_newRow.add(stationID);//18
                   add_newRow.add(skillLevel);//19
                   add_newRow.add(skillRate);//20
                   add_newRow.add(dailyBonus);//21
                   add_newRow.add(normRate);//22
                   add_newRow.add(OTRate);//23
                   add_newRow.add(designCode);//24
                   add_newRow.add(wkDuration);//25
                   add_newRow.add("N");//26
                   add_newRow.add(prod_mono);//27
                   add_newRow.add(prod_color);//28
                   add_newRow.add(prod_size);//29
                   add_newRow.add(color);//30
                   add_newRow.add(qty);//31
                   add_newRow.add(desc);//32
                   BTrek.get_empdata().Extra_Edit_NewRecord("SMARTMRT", "SMC_Report_Payroll", y, mm, dd, add_newRow);
                    //(1) check if same record exist, if so quit
                   psChkExistQuery.setString(1,BTrek.getProductionLine()); //productionline
                   
                    //close editor and refresh the Production view
                   BTrek.getProdEdit().viewProdEditAction();
                   BTrek.getProdEdit().refreshCalendar();
	            //        }

                   closeFrame();
                }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(editorFrame, "EmpDataEditor: saveAction()\n:"+ex2, BTrek.getRBString("Message"), 1);
            }
        }
    }

    private void calcTotalWage(){
        try{
            float pcsCnt = Float.parseFloat(qtyTxt.getText());
            float pcsRate = Float.parseFloat(pcsRateTxt.getText());
            float shiftRate = Float.parseFloat(shiftRateTxt.getText());
            float skillRate = Float.parseFloat(skillRateTxt.getText());
            float totalPay = pcsCnt * pcsRate * shiftRate * skillRate;
            String totalpayString = BTrek.getDecimalConvert().MoneyDecimal(totalPay);
            totalPayTxt.setText(totalpayString);
        } catch (Exception ex){
            totalPayTxt.setText("");
        }
    }
    
    private void calcWorkDuration(){
    	try{
			if((!SAMTxt.getText().trim().equals("")) && (!qtyTxt.getText().trim().equals(""))){
				float SAM = Float.parseFloat(SAMTxt.getText().trim());
				float qty = Float.parseFloat(qtyTxt.getText().trim());
				qty = SAM * qty;
				wkDurTxt.setText(String.valueOf(qty));
			}							
    	} catch (Exception ex){
    		System.out.println(ex);
    	}
    }

    // form input validation
    private boolean formInputValid(){
        boolean validFlag = true;
        if(stationTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("ELErrNoStn"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(MONoTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("MOErrNoMONum"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(designTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("DDBErrSelMsg"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(qtyTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("EDEErrNoQty"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(bundleCntTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("EDEErrNoBundleCnt"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(opCodeTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrNoOpCode"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(pcsRateTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrNoPcsRate"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(SAMTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrNoSAM"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(wkDurTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("EDEErrNoWkDur"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(shiftRateTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("EDEErrNoShiftRate"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        else if(skillRateTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("PDBErrNoSklRatio"), BTrek.getRBString("Message"), 1);
            validFlag = false;
        }
        return validFlag;
    }

    /********************************************
     * ListSelectionListenter -- CurProd Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        if(le.getValueIsAdjusting()) {
            return;
        }
        if(lsm.isSelectionEmpty()) {
            if(lsm == designTable.getSelectionModel()){
                MONoTxt.setText("");
                designTxt.setText("");
                displayOp();
                refreshColorCB();
                refreshSizeCB();
            }
            if(lsm == opTable.getSelectionModel()){
                opCodeTxt.setText("");
                pcsRateTxt.setText("");
                SAMTxt.setText("");
            }
        }
        else {
            if(lsm == designTable.getSelectionModel()){
                int selRow = designTable.getSelectedRow();
                MONoTxt.setText(designTable.getValueAt(selRow, 1).toString());
                designTxt.setText(designTable.getValueAt(selRow,2).toString());
                displayOp();
                refreshColorCB();
                refreshSizeCB();
                sizeCB.setSelectedItem(designTable.getValueAt(selRow,5).toString());
                setIDTxt.setText(designTable.getValueAt(selRow,6).toString());
                setsizeTxt.setText(designTable.getValueAt(selRow,7).toString());
            }
            if(lsm == opTable.getSelectionModel()){
                int selRow = opTable.getSelectedRow();
                opCodeTxt.setText(opTable.getValueAt(selRow, 0).toString());
                String pcsRateString = BTrek.getDecimalConvert().PieceRateDecimal(opTable.getValueAt(selRow, 2).toString());
                pcsRateTxt.setText(pcsRateString);
                String SAMString = BTrek.getDecimalConvert().SAMDecimal(opTable.getValueAt(selRow, 3).toString());
                SAMTxt.setText(opTable.getValueAt(selRow, 3).toString());
                calcWorkDuration();
            }
        }
    }

    /********************************************
     * ActionListenter
     *
     ********************************************/

    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == cancelButton){
            closeFrame();
        }
        else if(source == saveButton){
            saveAction();
        }
        else if(source == designSeqCBox){
            displayOp();
        }
        else if(source == OTCBox){
            if(OTCBox.isSelected()){
                shiftRateTxt.setText(OTRate);
            }
            else{
                shiftRateTxt.setText(normRate);
            }
        }
        else if(source == calcTotalButton){
            calcTotalWage();
        }
        else if(source == colorCB){
        	refreshSizeCB();
        }
    }
    public void setNewData(String empID, String empName, String skill, String date, java.util.Date dateValue, String shift)
    {
        showFrame(); //refresh table first
	inputDate = dateValue;
        calendar.setTime(dateValue);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        empIDTxt.setText(empID);
        empNameTxt.setText(empName);
        skillTxt.setText(skill);
        shiftTxt.setText(shift);
        dateTxt.setText(date);
        setFormEditMode(false);

        calendar.setTime(dateValue);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        startTimeSN.setValue(calendar.getTime());
        endTimeSN.setValue(calendar.getTime());

        designTable.setEnabled(true);
        opTable.setEnabled(true);

        OTCBox.setSelected(false);
        stationTxt.setText("");
        MONoTxt.setText("");
        designTxt.setText("");
        opCodeTxt.setText("");
        qtyTxt.setText("");
        bundleCntTxt.setText("");
        pcsRateTxt.setText("");
        SAMTxt.setText("");
        wkDurTxt.setText("");
        shiftRateTxt.setText("");
        skillRateTxt.setText("");
        totalPayTxt.setText("");

        try{
            psSkillRateQuery.setString(1, skill);
            Vector skillRateVec = BTrek.getMasterDB().preQueryToVector(psSkillRateQuery);
            if(skillRateVec.size() > 0){
                skillRateTxt.setText(skillRateVec.elementAt(0).toString());
            }
            else{
                skillRateTxt.setText("");
            }
            psShiftRateQuery.setString(1, DAY_OF_WEEK[calendar.get(Calendar.DAY_OF_WEEK)]);
            if(shift.trim().equals("All")){shift = "-1";}
            psShiftRateQuery.setString(2, shift);
            Vector shiftRateVec = BTrek.getMasterDB().preQueryToVector(psShiftRateQuery);
            if(shiftRateVec.size() > 0){
                normRate = ((Vector)shiftRateVec.elementAt(0)).elementAt(0).toString();
                OTRate = ((Vector)shiftRateVec.elementAt(0)).elementAt(1).toString();
            }
            else{
                normRate = "";
                OTRate = "";
            }
            if(OTCBox.isSelected()){
                shiftRateTxt.setText(OTRate);
            }
            else{
                shiftRateTxt.setText(normRate);
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, "EmpDataEditor: setNewData()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    }

    public void setEditData(String empID, String empName,String skill, String date, java.util.Date dateValue, String shift,Vector details){
            try {
                
                showFrame(); //refresh table first
                inputDate = dateValue;
                int OTflag = Integer.parseInt(shift);
                empIDTxt.setText(empID);
                empNameTxt.setText(empName);
                skillTxt.setText(skill);
                shiftTxt.setText(shift);
                dateTxt.setText(date);
                //set detail
                //obtain other time information
                OTCBox.setSelected(((Boolean)details.elementAt(1)).booleanValue());
                stationTxt.setText(details.elementAt(2).toString());
                MONoTxt.setText(details.elementAt(3).toString());
                designTxt.setText(details.elementAt(4).toString());
                opCodeTxt.setText(details.elementAt(9).toString());
                qtyTxt.setText(details.elementAt(10).toString());
                bundleCntTxt.setText(details.elementAt(11).toString());
                setIDTxt.setText(details.elementAt(7).toString());
                setsizeTxt.setText(details.elementAt(8).toString());
                String combinesize="";
                if(details.elementAt(7).toString().equals("")&&details.elementAt(8).toString().equals(""))
                     combinesize=details.elementAt(6).toString();
                else
                    combinesize=details.elementAt(7).toString()+details.elementAt(8).toString()+details.elementAt(6).toString()+details.elementAt(4).toString();

                String prodID = details.elementAt(3).toString() + //mono
                                details.elementAt(5).toString() + //color
                                combinesize;//details.elementAt(6).toString();  // size
                
                String opCode =details.elementAt(9).toString();
                
                String wkDur = details.elementAt(12).toString();
                wkDur = BTrek.getDecimalConvert().MoneyDecimal(wkDur);
                wkDurTxt.setText(wkDur);
                if(((Boolean)details.elementAt(1)).booleanValue())
                    OTflag = OTflag * 100;
                float pcsRateValue = Float.parseFloat(details.elementAt(13).toString());
                float SAMValue = Float.parseFloat(details.elementAt(14).toString());

                pcsRateTxt.setText(String.valueOf(pcsRateValue));
                SAMTxt.setText(String.valueOf(SAMValue));
                shiftRateTxt.setText(details.elementAt(15).toString());
                skillRateTxt.setText(details.elementAt(16).toString());
                String TotalPayString = details.elementAt(19).toString();
                TotalPayString = BTrek.getDecimalConvert().MoneyDecimal(TotalPayString);
                totalPayTxt.setText(TotalPayString);

                //retrive the list before select it
                refreshColorCB();
                refreshSizeCB();

                colorCB.setSelectedItem(details.elementAt(5).toString());
                sizeCB.setSelectedItem(details.elementAt(6).toString());///

             //   EWkLogIDValue = details.elementAt((details.size()-2)).toString();
                SimpleDateFormat txtdate = new SimpleDateFormat("dd/MM/yyyy");
                GregorianCalendar calVar = new GregorianCalendar();
                java.util.Date date_ = txtdate.parse(dateTxt.getText());
                calVar.setTime(date_);

                java.sql.Date startDate = new java.sql.Date(calVar.getTimeInMillis());
                calVar.add(Calendar.DAY_OF_MONTH, 1);
                java.sql.Date endDate = new java.sql.Date(calVar.getTimeInMillis());
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year eg.2013
                String mm= d.substring(5, 7); 
                String filename = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                String filename_ = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
               //disable component that are fixed
                setFormEditMode(true);

                try{
                    psWkTimeQuery.setString(1, details.elementAt((details.size()-2)).toString()); //EWkLogID
                    Vector timeVec = BTrek.get_empdata().Edit_previous_timesel(filename, filename_, startDate, endDate, empIDTxt.getText(), String.valueOf(OTflag),prodID,opCode);
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Object startTimeValue=dateValue;
                    Object endTimeValue =dateValue;
                    if(timeVec.size()>0){
                        startTimeValue = simpleDateFormat.parse(((Vector)timeVec.elementAt(0)).elementAt(0).toString());
                        endTimeValue = simpleDateFormat.parse(((Vector)timeVec.elementAt(0)).elementAt(1).toString());
                    }
                    startTimeSN.setValue(startTimeValue);
                    endTimeSN.setValue(endTimeValue);
                } catch (SQLException sqle) {
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                } catch (Exception ex2){
                    JOptionPane.showMessageDialog(null, "EmpDataEditor: setEditData()\n"+ex2, BTrek.getRBString("Message"), 1);
                }
                designTable.setEnabled(false);
                opTable.setEnabled(false);
            } catch (ParseException ex) {
                Logger.getLogger(EmpDataEditor.class.getName()).log(Level.SEVERE, null, ex);
            }
    }

    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/

    public void showFrame(){
    //call the generic show()
    displayDesign();
    displayOp();

    editorFrame.show();
    if(editorFrame.getState() == Frame.ICONIFIED){
        editorFrame.setState(Frame.NORMAL);
    }
    editorFrame.toFront();		
    }

    public void setExtEditFlag(boolean FromExt){
		extEditFlag = FromExt;
	}
    public void closeFrame(){
        editorFrame.setVisible(false);
        //clear the entry
		extEditFlag = false;
    }
    /**********************
       * Create WindowEventListener
       **********************/
    public void windowOpened(WindowEvent e){
        //Called just after the listened-to internal frame has been shown for the first time.
        //System.out.println("IF opened");
    }

    public void windowClosing(WindowEvent e){
        //Called before it is closed
        //System.out.println("IF closing");
        // to make sure that all Database is closed probably, when it is about to exit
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
                Logger.getLogger(EmpDataEditor.class.getName()).log(Level.SEVERE, null, ex);
            }
            setIconImage(icon);
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}

