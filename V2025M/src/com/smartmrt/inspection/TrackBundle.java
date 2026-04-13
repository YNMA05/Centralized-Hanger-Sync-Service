
/*********************************************************
 * 
 * Created by 
 * Modified by Fiza
 * Enhanced by  (adding QC buttons)
 *
 * Date: Jun 17, 2022
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Track bundle
 *********************************************************/
 
package com.smartmrt.inspection;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.util.Set.*;
import java.text.*;
import java.util.Date;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import java.util.Collections;
import java.io.FileWriter;   // Import the FileWriter class
import java.time.format.DateTimeFormatter;  
import java.time.LocalDateTime;  
import java.nio.file.*;
import java.io.PrintWriter;

public class TrackBundle extends JFrame
        implements WindowListener, ActionListener,MouseListener, ListSelectionListener { //TrackBundle
    
    //******** GUI variable
    JFrame TrackBundleFrame;
    JTable TrackBundleDBTable;
    JScrollPane TrackBundleDBSclPane;
    static int BundleDBTWidth = 750;
    static int BundleDBTHeight = 350;
    JButton printButton;
    JButton closeButton;
    JCheckBox showalldata;
//    ChangeBQty changeQtyFrame;
//    QCRepair QCRepairFrame;
//    QCRejectMat QCRejectMatFrame;
//    QCRejectMatEmpWk QCRejectMatEmpWkFrame; 
    String HangerID;//1,HangerID2,HangerID3,HangerID4,HangerID5;
   // static String HangerDataLength="0";
    String EmpID, EmpName, OpCode,  MONO, DesignCode, OpDesc, QCcolor, QCsize, Cutting_Lot, Material_Lot, Material_Color;
    String  MPart_Desc, MSubPart_Desc, setqty, setmPartNo, setmSubPartNo;
    String BundleNo,ProdID; 
    String StationID;
    String[] Arry_HangerID;
    String colorDB = "SELECT C.RGB As RGB FROM COLOR_DB C WHERE C.Color=? ";
    
    String selBundle = "SELECT B.MONO, B.DesignCode, B.DesignColor, B.DesignColor, B.Designsize, B.LOADQTY, "
                        + "CAST(AB.HANGERLOGTIME AS DATETIME),AB.HANGERNO from ONLINE_GLOBALDB.dbo.PRODUCTION B, INSPECHANGER AB "
                        + "Where AB.HANGERID=? AND AB.PRODID COLLATE DATABASE_DEFAULT =B.PRODID COLLATE DATABASE_DEFAULT";
    
    String nxtseq = "SELECT NEXTSEQNO FROM ONLINE_LOCALDB.dbo.HANGERSEQ WHERE PRODLINE=? AND PRODID=? AND HANGERNO=? ";
    String nxtstn = "SELECT TOP 1 STATIONID AS STATIONID FROM STATIONASSIGN WHERE PRODLINE=? AND PRODID=? AND SEQNO=? AND IN_STATUS = 'N' ORDER BY SEQNO ASC ";
    String nxtstn_Y = "SELECT TOP 1 STATIONID AS STATIONID FROM STATIONASSIGN WHERE PRODLINE=? AND PRODID=? AND SEQNO=? AND IN_STATUS = 'Y' ORDER BY SEQNO ASC ";
  
    String selSeq = "SELECT BS.SeqNo, BS.HANGERLOGTIME, BS.PRODLINE, "+
            " BS.SHIFT, BS.StationID, BS.PRODID, BS.OpCode, BS.OpDesc, BS.EmpID, BS.EmpFName ++ ' ' ++ BS.EmpLName "+
            " from INSPECHANGER BS "+
            "Where BS.HANGERID=?  "
           +"ORDER BY BS.HANGERLOGTIME,BS.SeqNo,replicate('0',len(BS.PRODLINE)),BS.PRODLINE,BS.SHIFT ";
     
     String selSeqnotshowalldata = "SELECT BS.SeqNo, BS.HANGERLOGTIME, BS.PRODLINE, "+
            " BS.SHIFT, BS.StationID, BS.PRODID, BS.OpCode, BS.OpDesc, BS.EmpID, BS.EmpFName ++ ' ' ++ BS.EmpLName "+
            " from INSPECHANGER BS "+
            "Where BS.HANGERID=?  AND  BS.SeqNo > 0  AND RIGHT(BS.OpDesc,3)!= '(R)' "
            +"ORDER BY BS.HANGERLOGTIME,BS.SeqNo,replicate('0',len(BS.PRODLINE)),BS.PRODLINE,BS.SHIFT ";
   
//    String selSeq4Prt = "SELECT CAST(BS.HANGERLOGTIME AS DATETIME), "+
//            "BS.StationID, BS.SeqNo, BS.OpCode, BS.OpDesc, BS.EmpID, BS.EmpFName ++ ' ' ++ BS.EmpLName "+
//            "from BUNDLE B, BUNDLESEQ1 BS "+
//            "Where B.HANGERLOGTIME=? AND B.HANGERNO=BS.HANGERNO and "
//            + "B.MONo ++ '' ++ B.DESIGNCOLOR ++ '' ++ B.DESIGNSIZE=BS.PRODID "+
//            "ORDER BY BS.SeqNo";
    
    String selMoDetail= "SELECT MONo, DesignColor, Designsize, PPB from BUNDLE WHERE "+
            "BundleID=?";
    
   String selLastBundleBySt = "SELECT LastBundleID From Station "+
            "where PRODLINE=? AND STATIONID=?";
   String selLastBundleByStnEmpID = "SELECT EMPID, EMPFNAME ++ ' ' ++ EMPLNAME AS EMPNAME From Station "+
            "where PRODLINE=? AND STATIONID=?";
   String selLastBundleByStnEmpName = "SELECT  EMPFNAME ++ ' ' ++ EMPLNAME From Station "+
            "where PRODLINE=? AND STATIONID=?";
    
    String selLastBundleByEmp = "SELECT B.BundleID, L.EMPID "+
            "From Bundle B, LastBundle L "+
            "where L.PRODLINE=? AND L.EMPID=? AND "+
            "L.MONO=B.MONO AND L.LASTBUNDLENO=B.BUNDLENO ";
    
    String m_emp = "SELECT FirstName ++ ' ' ++ LastName AS FULLNAME FROM EMP WHERE EMPID=? ";
    String selBundleNo = "SELECT HANGERNO, MONO, COLORCODE, SIZECODE,DESINGCODE FROM HANGERDB WHERE HANGERID=? ";
    String stnIDins = "SELECT COUNT(*) FROM INSPECHANGER WHERE HANGERID = ?"; //Fiza 100822
    String stnnum = "SELECT STATIONID FROM INSPECHANGER WHERE HANGERID = ?"; //Fiza 100822
//    String selBundleNo = "SELECT BUNDLENO, MONO, DESIGNCOLOR, DESIGNSIZE, DESIGNCODE FROM BUNDLE WHERE BUNDLEID=? AND PRODLINE = ? ";
//    String selbundleseq = " SELECT DISTINCT B.OPCODE, B.PRODID, B.STATIONID, AB.SHIFT, B.OPDESC, B.CURWKDATE FROM CLIENTDB.dbo.BUNDLESEQ1 B "
//            + "inner join ONLINEBTREKDB.dbo.ALLBUNDLESEQ AB ON B.BUNDLENO=? AND B.PRODID=?  "
//            + "AND B.PRODID=AB.PRODID AND B.BUNDLENO = AB.BUNDLENO ";
    
    //original selbundleseq - start
    //String selbundleseq = " SELECT DISTINCT B.OPCODE, B.PRODID, B.STATIONID, AB.SHIFT, B.OPDESC, B.CURWKDATE FROM ONLINE_LOCALDB.dbo.HANGERSEQ B "
    //        + "inner join ["+BTrek.getMasterDB().getMasterIP()+"].ONLINE_GLOBALDB.dbo.INSPECHANGER AB ON B.HANGERNO =? AND B.PRODID=?  "
    //        + "AND B.PRODID COLLATE database_default=AB.PRODID AND B.HANGERNO = AB.HANGERNO ";
    //original selbundleseq - end 
    
    //Fiza 111022 - selbundleseq - start
    String selbundleseq = " SELECT DISTINCT AB.OPCODE, AB.PRODID, AB.STATIONID, AB.SHIFT, AB.OPDESC, AB.CURWKDATE FROM ONLINE_LOCALDB.dbo.HANGERSEQ B "
            + "inner join ["+BTrek.getMasterDB().getMasterIP()+"].ONLINE_GLOBALDB.dbo.INSPECHANGER AB ON B.PRODID = AB.PRODID AND B.HANGERNO = AB.HANGERNO "
            + "AND AB.HANGERNO =? AND AB.PRODID=? "; //150922 - change station id from hangerseq to inspechanger
    //Fiza 111022 - selbundleseq - end
    
    String update_Ewl = " UPDATE EWL SET PIECECNT = PIECECNT - ? , BUNDLECNT= BUNDLECNT - ?  WHERE PRODID=? AND "
                        + " OPCODE=? AND SHIFT = ? AND EMPID = ? AND CURWKDATE= ? ";
    
    String update_PREEwl = " UPDATE PREV_EWL SET PIECECNT = PIECECNT - ? , BUNDLECNT= BUNDLECNT - ?  WHERE PRODID=? AND "
                        + " OPCODE=? AND SHIFT=? AND CURWKDATE=? AND EMPID = ? AND PRODLINE = ? ";
    
    String delete0_ewl = " DELETE FROM EWL WHERE PIECECNT = 0 AND BUNDLECNT = 0 " ;
                         
//    String delete0_ewl = " DELETE FROM EWL WHERE PIECECNT = 0 AND BUNDLECNT = 0 " +
//                         " DELETE FROM PREV_EWL WHERE PIECECNT = 0 AND BUNDLECNT = 0 ";
    
    public String delBundle = "DELETE FROM HANGERDB WHERE HANGERID = ?";
   // public String delBundle = "DELETE FROM BUNDLE WHERE BUNDLEID = ? AND PRODLINE = ? ";
   // String delbundleseq = "DELETE FROM BUNDLESEQ1 WHERE BUNDLENO=? AND PRODID=? AND PRODLINE = ? ";
    String delbundleseq = "DELETE FROM HANGERSEQ WHERE HANGERNO=? AND PRODID=?";
//    String delallbundleseq = "DELETE FROM ALLBUNDLESEQ WHERE BUNDLENO=? AND PRODID=? AND PRODLINE = ? ";
      String delallbundleseq = "DELETE FROM INSPECHANGER WHERE HANGERNO=? AND PRODID=?";
      //Fiza 121022 - start - save clear hanger data before delete
      String inspecDel = "INSERT INTO INSPECDEL (PRODID, HANGERNO, CURWKDATE, SEQNO, HANGERLOGTIME, STATIONID, OPCODE, OPDESC, EMPID, EMPFNAME, EMPLNAME, PRODLINE, HANGERID, SHIFT) SELECT * FROM INSPECHANGER WHERE HANGERNO = ? AND PRODID = ?";
      //Fiza 121022 - end - save clear hanger data before delete
      String delbundlerecord = "DELETE FROM HANGERRECORD WHERE HANGERNO = ? AND DESIGNCODE = ? AND DESIGNCOLOR = ? AND DESIGNSIZE = ? AND MONO = ?";
   // String delbundlerecord = "DELETE FROM BUNDLERECORD WHERE BUNDLENO = ? AND DESIGNCODE = ? AND DESIGNCOLOR = ? AND DESIGNSIZE = ? AND MONO = ? AND PRODUCTIONLINE = ? ";
//    String selempid_allbundle = "SELECT EMPID FROM ALLBUNDLESEQ WHERE BUNDLEID = ? AND OPCODE = ? AND PRODLINE = ? ";
    String selempid_allbundle = "SELECT EMPID FROM INSPECHANGER WHERE HANGERID = ? AND OPCODE = ? ";
    String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE,DESIGNID, OrderQtty FROM BKProduction WHERE DESIGNSIZE=? ";         
    static PreparedStatement psselbundleseq,psupdate_Ewl,psupdate_PREEwl,psdelete0_ewl;
    static PreparedStatement psSelBundle;
    static PreparedStatement psSelMoDetail;
    static PreparedStatement psSelSeq,psselSeqnotshowalldata;
   // static PreparedStatement psSelSeq4Prt;
    static PreparedStatement psSelLastBundleBySt;
    static PreparedStatement psselLastBundleByStnEmpID;
    static PreparedStatement psselLastBundleByStnEmpName;
    static PreparedStatement psSelLastBundleByEmp;
    static PreparedStatement psnxtseq;
    static PreparedStatement psnxtstn,psnxtstn_Y;
    static PreparedStatement pscolorDB;
    static PreparedStatement psm_emp;
    static PreparedStatement psselBundleNo/*, psdelBundle, psdelbundleseq, psdelallbundleseq*/;
    static PreparedStatement psstnIDins; //Fiza 100822
    static PreparedStatement psstnnum; //Fiza 100822
    static PreparedStatement psSelempid_allbundle;
    static PreparedStatement psDelbundlerecord;
    public PreparedStatement psdelBundle, psdelbundleseq, psdelallbundleseq;
    public PreparedStatement psinspecDel; //Fiza 121022
    static PreparedStatement psbkProd;
    
    Vector bundleColName;
    Vector bundleVec;
    Vector seqVec;
    Vector rtnVec;
    Vector rtnQueryVec;
    
    JTextField operationTxt;
    
    JTextField moTxt,bundleIDTxt,designTxt,colorTxt,sizeTxt,qtyTxt,setIDTxt,setsizeTxt,dsnTxt;
    JTextField cutLotTxt, materialLotTxt, materialColorTxt;
    JTextField mpartNoTxt, mpartDescTxt, msubpartTxt, msubpartDescTxt;
    JTextField locationTxt, bundleNoTxt, reworkCodeTxt, reworkFlagTxt;
    JTextField stationIDTxt, empIDTxt, empNameTxt;
    JTextField loadTimeTxt, ticketNoTxt;
    
    static SimpleDateFormat loadTimeFormatter = new SimpleDateFormat("EEE dd/MM/yyyy HH:mm");
    static SimpleDateFormat bundleLogTimeFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    static SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    String bundleLogTime = new String();
    
    JButton searchStationButton, searchEmpIDButton;
    
    JLabel RGBL;
    JButton inspectButton, ClearButton;
    String RFIDNo = "";
    String stnID = ""; //Fiza 100822
    
    //constructor
    public TrackBundle(){
        super(BTrek.getRBString("BIFrameTitle"));
        
        TrackBundleFrame = this;
        this.addWindowListener(this);
        
        // init preparedstatement
        initialiase();
        bundleColName = new Vector();
        bundleColName.add(BTrek.getRBString("TCDSDBSeq"));//TCIndexNumber
        bundleColName.add(BTrek.getRBString("TCWSStartTS"));
        bundleColName.add(BTrek.getRBString("TCDSDBLine"));
        bundleColName.add(BTrek.getRBString("TCDSDBShift"));
        bundleColName.add(BTrek.getRBString("TCDSDBStation"));
        bundleColName.add(BTrek.getRBString("TCDSDBDesign"));
        bundleColName.add(BTrek.getRBString("TCODBOpCode"));
        bundleColName.add(BTrek.getRBString("TCODBDesc"));
        bundleColName.add(BTrek.getRBString("TCELEmpID"));
        bundleColName.add(BTrek.getRBString("TCELEmpNameS"));
        application_setting_hangerid();
        
        createContent();
        displayBundleRecord();
        pack();
        int frameWidth = TrackBundleFrame.getWidth();
        int frameHeight = TrackBundleFrame.getHeight();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                frameWidth,
                frameHeight);
    }
     private  void application_setting_hangerid(){
        try{
            //System.out.println(" <<<<<<<<<< Load Image Paths >>>>>>>>>> ");
            String SETUP_FILE_NAME = BTrek.applicationsetting();
            File setupFile = new File(SETUP_FILE_NAME);
            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);
                
                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals(""))
                    {
                        //System.out.println("\tEmpty line");
                    }
                    else if(newLine.charAt(0) == '/')
                    {
                        //System.out.println("\tIgnore Comment Line");
                    }
                    else
                    {
                        //System.out.println("\t"+newLine);
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = "";
                        String GlobalVarValue = "";
                        try
                        {
                            GlobalVarName = token.nextToken();
                            GlobalVarName = GlobalVarName.trim();
                            if(GlobalVarName.equals("HangerID"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                HangerID=GlobalVarValue;
                                Arry_HangerID = HangerID.split(",");
                               // System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            } 
                          /*  if(GlobalVarName.equals("HangerID1"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                HangerID1=GlobalVarValue;
                               // System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            } 
                            else if(GlobalVarName.equals("HangerID2"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                HangerID2=GlobalVarValue;
                              //  System.out.println(GlobalVarName+" : "+GlobalVarValue);
                                
                            } else if(GlobalVarName.equals("HangerID3")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                HangerID3=GlobalVarValue;
                               // System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }
                            else if(GlobalVarName.equals("HangerID4")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim(); 
                                HangerID4=GlobalVarValue;
                               // System.out.println(GlobalVarName+" : "+GlobalVarValue);
                                
                            } else if(GlobalVarName.equals("HangerID5")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                HangerID5=GlobalVarValue;
                                //System.out.println(GlobalVarName+" : "+GlobalVarValue);
                                 
                            }else if(GlobalVarName.equals("HangerDataLength")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                HangerDataLength=GlobalVarValue;
                               // System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }*/
                        }
                        catch (Exception exToken)
                        {
                            System.err.println("applicationsetting: "+exToken);
                            if(!GlobalVarName.equals("")){ 
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal")+GlobalVarName);
                            } else{
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal"));
                            }
                        }
                    }
                }
                br.close();
                fr.close();
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
    }
    /*********************************************
     *  init preparedStatement
     *********************************************/
    private void initialiase(){
        //execute the prestatement
        try
        {
            pscolorDB = BTrek.getMasterDB().getPreStat(colorDB);
            psSelBundle = BTrek.getMasterDB().getPreStat(selBundle);
            psSelMoDetail = BTrek.getDB().getPreStat(selMoDetail);
            psSelSeq= BTrek.getMasterDB().getPreStat(selSeq);
            psselSeqnotshowalldata= BTrek.getMasterDB().getPreStat(selSeqnotshowalldata);
          //  psSelSeq4Prt = BTrek.getDB().getPreStat(selSeq4Prt);
            psSelLastBundleBySt = BTrek.getDB().getPreStat(selLastBundleBySt);
            psSelLastBundleByEmp = BTrek.getDB().getPreStat(selLastBundleByEmp);
            psselLastBundleByStnEmpID = BTrek.getDB().getPreStat(selLastBundleByStnEmpID);;
            psselLastBundleByStnEmpName =BTrek.getDB().getPreStat(selLastBundleByStnEmpName);;
            psnxtstn = BTrek.getDB().getPreStat(nxtstn);
            psnxtstn_Y = BTrek.getDB().getPreStat(nxtstn_Y);
            psnxtseq = BTrek.getDB().getPreStat(nxtseq);
            psm_emp = BTrek.getMasterDB().getPreStat(m_emp); 
            psselBundleNo = BTrek.getMasterDB().getPreStat(selBundleNo); 
            psstnIDins = BTrek.getMasterDB().getPreStat(stnIDins); //Fiza 100822 
            psstnnum = BTrek.getMasterDB().getPreStat(stnnum); //Fiza 100822 
            psdelBundle = BTrek.getMasterDB().getPreStat(delBundle); 
            psdelbundleseq = BTrek.getDB().getPreStat(delbundleseq);
            psdelallbundleseq = BTrek.getMasterDB().getPreStat(delallbundleseq);
            psinspecDel = BTrek.getMasterDB().getPreStat(inspecDel); //Fiza 121022
            psselbundleseq=BTrek.getDB().getPreStat(selbundleseq); 
            psupdate_Ewl=BTrek.getDB().getPreStat(update_Ewl); 
            psupdate_PREEwl=BTrek.getDB().getPreStat(update_PREEwl); 
            psdelete0_ewl = BTrek.getDB().getPreStat(delete0_ewl);
            psSelempid_allbundle = BTrek.getMasterDB().getPreStat(selempid_allbundle);
            psDelbundlerecord = BTrek.getDB().getPreStat(delbundlerecord);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);//static PreparedStatement psbkProd;
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    /***************************************
     * Creating the components
     ***************************************/
    private void createContent(){
        Container contentPane = TrackBundleFrame.getContentPane();
        contentPane.add(trackPanel(), BorderLayout.NORTH);
        contentPane.add(createBundlePanel(), BorderLayout.CENTER);
    }
    
    /***************************************************
     * Creating createBundlePanel
     ***************************************************/
    private JPanel createBundlePanel(){
        JPanel bundlePane= new JPanel();
        bundlePane.setLayout(new BorderLayout());
        
        //create and show database table
        TrackBundleDBTable = new JTable();
        TrackBundleDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TrackBundleDBTable.getSelectionModel().addListSelectionListener(this);
        TrackBundleDBTable.addMouseListener(this);
        
        TrackBundleDBSclPane = new JScrollPane(TrackBundleDBTable);
        TrackBundleDBSclPane.setPreferredSize(new Dimension(BundleDBTWidth,BundleDBTHeight));
        TrackBundleDBSclPane.setMinimumSize(new Dimension(BundleDBTWidth,BundleDBTHeight));
        TrackBundleDBSclPane.setBorder(new MatteBorder(1,1,1,1, Color.LIGHT_GRAY));
        TrackBundleDBSclPane.getViewport().setBackground(Color.WHITE);
        SMCUtility.displaySetting(TrackBundleDBTable);
        
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);
        
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        
        // ----------- create Button Bars -----------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);
        
        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,5,5,5));
        // --------------- build the entire panel -------------
        FormLayout prodForm = new FormLayout("1dlu, F:P:G, 1dlu",
                "1dlu, P, 0dlu, P");
        CellConstraints cc = new CellConstraints();
        PanelBuilder prodFormBuilder = new PanelBuilder(prodForm);
        
        prodFormBuilder.add(TrackBundleDBSclPane, cc.xy(2,2));
        prodFormBuilder.add(buttonBar, cc.xy(2,4));
        //--------, display the table, set the table config and settings
        bundlePane.add(prodFormBuilder.getPanel(), BorderLayout.CENTER);
        return bundlePane;
    }
    /***************************************************
     * Creating trackPanel
     ***************************************************/
    private JPanel trackPanel(){
        JPanel newPane = new JPanel();
        newPane.setLayout(new BorderLayout());
        newPane.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));
        
        JPanel tabPane= new JPanel();
        tabPane.setLayout(new BorderLayout());
        tabPane.setBorder(BorderFactory.createEmptyBorder(0,0,5,0));
        
        //create search panel
        JPanel buttonPane = new JPanel();
        buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        buttonPane.add(closeButton);
        
        JPanel lableTopPane= new JPanel();
        lableTopPane.setLayout(new BorderLayout());
        
        bundleIDTxt= new JTextField(12);
        stationIDTxt = new JTextField();
        stationIDTxt.addActionListener(this);
        empIDTxt = new JTextField();
        empIDTxt.addActionListener(this);
        empNameTxt = new JTextField();
        empNameTxt.setEditable(false);
        
        searchStationButton = new JButton(BTrek.getRBString("SearchButton"));
        searchEmpIDButton = new JButton(BTrek.getRBString("SearchButton"));
        searchStationButton.addActionListener(this);
        searchEmpIDButton.addActionListener(this);

        designTxt= new JTextField(15);
        designTxt.setEditable(false);
        
        colorTxt= new JTextField(15);
        colorTxt.setEditable(false);
        
        sizeTxt= new JTextField(5);
        sizeTxt.setEditable(false);
        setIDTxt = new JTextField(8);
        setIDTxt.setEditable(false);
        setsizeTxt = new JTextField(8);
        setsizeTxt.setEditable(false);
         dsnTxt = new JTextField(8);
        dsnTxt.setEditable(false);
        qtyTxt= new JTextField(5);
        qtyTxt.setEditable(false);
        
        reworkFlagTxt= new JTextField(5);
        reworkFlagTxt.setEditable(false);
        
        reworkCodeTxt= new JTextField(12);
        reworkCodeTxt.setEditable(false);
        
        loadTimeTxt = new JTextField();
        loadTimeTxt.setEditable(false);
        
        JLabel bundleNo = new JLabel(BTrek.getRBString("MOBunID"));
        bundleNo.setForeground(Color.blue);
        
        inspectButton= new JButton(BTrek.getRBString("BIInspButton"));
        inspectButton.setForeground(Color.red);
        inspectButton.addActionListener(this);
        
        ClearButton= new JButton(BTrek.getRBString("ClearButton"));
        ClearButton.addActionListener(this);
        
        showalldata=new JCheckBox(BTrek.getRBString("showalldata"));
        showalldata.addActionListener(this);
        
        JLabel designL = new JLabel(BTrek.getRBString("MODesign"));
        designL.setForeground(Color.black);
        
        JLabel colorL = new JLabel(BTrek.getRBString("CSDBColor"));
        colorL.setForeground(Color.black);
        
        JLabel sizeL = new JLabel(BTrek.getRBString("CSDBSize"));
        sizeL.setForeground(Color.black);
        
        JLabel qtyL = new JLabel(BTrek.getRBString("Qty"));
        qtyL.setForeground(Color.black);
        // Inspect Info Layout
        FormLayout layout = new FormLayout(
                "5dlu, R:50dlu, 2dlu, p, 5dlu, p, 10dlu, p, 2dlu, 40dlu, 2dlu, p, 10dlu, "+
                "p, 2dlu, 60dlu, 2dlu, 100dlu, 2dlu, p, 5dlu",
                "5dlu, p, 2dlu");
        
        PanelBuilder builder = new PanelBuilder(layout);
        CellConstraints cc1 = new CellConstraints();
        
        builder.add(bundleNo, cc1.xy(2, 2));
        builder.add(bundleIDTxt, cc1.xy(4, 2));
        builder.add(inspectButton, cc1.xy(6, 2));
        builder.add(ClearButton, cc1.xy(8,2));
        builder.add(showalldata, cc1.xywh(12,2,6,1));
     
        moTxt= new JTextField(10);
        moTxt.setEditable(false);
        
        cutLotTxt= new JTextField(10);
        cutLotTxt.setEditable(false);
       
        locationTxt= new JTextField(20);
        locationTxt.setEditable(false);
        
        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);
        
        FormLayout prodInfoForm = new FormLayout("5dlu, R:50dlu, 2dlu, 80dlu, 5dlu, "+  // first set
                "R:P, 2dlu, 75dlu, 5dlu, "+ 			       // second set
                "R:P, 2dlu, 60dlu, 1dlu, F:14dlu, 5dlu, R:P, 2dlu,"+  // third set
                "15dlu, 1dlu, 60dlu, 55dlu",                         // fourth set
                "8dlu, F:P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P");
        
        PanelBuilder prodInfoBuilder = new PanelBuilder(prodInfoForm);
        CellConstraints cc = new CellConstraints();
        
        prodInfoBuilder.addSeparator(BTrek.getRBString("BIBunInfo"), cc.xywh(2,1,20,1));
        
        prodInfoBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        prodInfoBuilder.add(moTxt, cc.xy(4,2));
        
        prodInfoBuilder.addLabel(BTrek.getRBString("MODesign"), cc.xy(6,2));
        prodInfoBuilder.add(designTxt, cc.xy(8,2));
        
        prodInfoBuilder.addLabel(BTrek.getRBString("TDsnColor"), cc.xy(10,2));
        prodInfoBuilder.add(colorTxt, cc.xy(12,2));
        prodInfoBuilder.add(RGBL, cc.xy(14,2));
        
        prodInfoBuilder.addLabel(BTrek.getRBString("TArticleSize"), cc.xy(16,2));
        prodInfoBuilder.add(sizeTxt, cc.xywh(18,2,3,1));
        
        prodInfoBuilder.add(setIDTxt, cc.xywh(18,8,3,1));
        prodInfoBuilder.addLabel(BTrek.getRBString("SDBCodeShort"), cc.xy(16,8));
        prodInfoBuilder.add(setsizeTxt, cc.xywh(18,10,3,1));
        prodInfoBuilder.addLabel(BTrek.getRBString("SsizeDBCodeShort"), cc.xy(16,10));
         
        prodInfoBuilder.addLabel(BTrek.getRBString("MOCOLastLoc"), cc.xy(2,8));
        prodInfoBuilder.add(locationTxt, cc.xywh(4,8,5,1));
        prodInfoBuilder.addLabel(BTrek.getRBString("BITotalPcs"), cc.xy(10,8));
        prodInfoBuilder.add(qtyTxt, cc.xywh(12,8,3,1));
        prodInfoBuilder.addLabel("DesignID", cc.xy(10,10));
        prodInfoBuilder.add(dsnTxt, cc.xywh(12,10,3,1));
       
        prodInfoBuilder.addLabel(BTrek.getRBString("BILoadTime"), cc.xy(2,10));
        prodInfoBuilder.add(loadTimeTxt, cc.xywh(4,10,5,1));

        lableTopPane.add(builder.getPanel(), BorderLayout.CENTER);
        lableTopPane.add(prodInfoBuilder.getPanel(), BorderLayout.SOUTH);
        return lableTopPane;
    }
    /**********************************************
     * inspect Button Action
     *********************************************/
    class StringToHexConvert 
    {

          String stringToHex(String str) { 
          char[] chars = str.toCharArray();
          StringBuffer strBuffer = new StringBuffer();
          for (int i = 0; i < chars.length; i++) {
            strBuffer.append(Integer.toHexString((int) chars[i]));
          }
          return strBuffer.toString();
          }
    }
    
    private boolean sync_hangerID(String HangerID){
        boolean bool_flag=false;
        char[] charArray=HangerID.toCharArray();
        Character[] character=new Character[charArray.length];
        String str_sync;
        for(int i=0;i<charArray.length;i++){
            character[i]=charArray[i];
            if(i>5)
                break;
            if(i<=5){
                if(i==5){
                    str_sync=String.valueOf(character[0])+String.valueOf(character[1])+String.valueOf(character[2])+String.valueOf(character[3])+String.valueOf(character[4]);
                    for(int hanger=0; hanger < Arry_HangerID.length; hanger++){
                        if(str_sync.equals(Arry_HangerID[hanger]))
                            bool_flag=true;
                    }
                    /* if((str_sync.equals(HangerID1))||(str_sync.equals(HangerID2))||(str_sync.equals(HangerID3))||
                       (str_sync.equals(HangerID4))||(str_sync.equals(HangerID5))){
                        bool_flag=true;
                    }*/
                }
            }
          }
        return bool_flag;
    }
    
    private void inspBundle()
    {
        String bundle= bundleIDTxt.getText();

        if(sync_hangerID(bundle))
        {
            RFIDNo = bundle;
            if(!bundle.trim().equals(""))
            {
//                if(!HangerDataLength.equals("1"))
//                {
//                    int i = Integer.parseInt(bundle);
//                    String hex1 = Integer.toHexString(i);
//                    System.out.println(hex1.length());
//                    RFIDNo = SMCUtility.convDecToHex("00"+hex1);
//                    System.out.print("RFIDNo "+RFIDNo);
//                }
//                else
                    bundleIDTxt.setText(RFIDNo);
            }
            else
            {
                RFIDNo = "";
            }
            System.out.println("InspBundle -> RFIDNo: "+RFIDNo);
            displayBundleRecord();
        }
        else
        {
           JOptionPane.showMessageDialog(null,"Please use SMARTMRT Hanger", "Warning Message", 1);
        }
    }
    private void digitnumber(String hanger_str)
    {
        if(hanger_str.length()==5)
                bundleIDTxt.setText("00000"+hanger_str);
        else if(hanger_str.length()==6)
                bundleIDTxt.setText("0000"+hanger_str);
        else if(hanger_str.length()==7)
                bundleIDTxt.setText("000"+hanger_str);
        else if(hanger_str.length()==8)
                bundleIDTxt.setText("00"+hanger_str);
        else if(hanger_str.length()==9)
                bundleIDTxt.setText("0"+hanger_str);
        else if(hanger_str.length()==10)
                bundleIDTxt.setText(hanger_str);
    }
    
//    private void ClearBundle(){
//        String bundle= bundleIDTxt.getText();
//        if(!bundle.trim().equals("")){       
//            int i = Integer.parseInt(bundle);
//            String hex1 = Integer.toHexString(i);
//           // digitnumber(hex1);
//            RFIDNo = SMCUtility.convDecToHex("00"+hex1);
//            System.out.print("RFIDNo "+RFIDNo);
//        } else{
//            RFIDNo = "";
//        }
//    }
   
    private void ClearBundle()
    {
        String bundle= bundleIDTxt.getText();
        if(!bundle.trim().equals(""))
        {    
//            if(!HangerDataLength.equals("1"))
//            {
//                int i = Integer.parseInt(bundle);
//                String hex1 = Integer.toHexString(i);
//                //digitnumber(hex1);
//                RFIDNo = SMCUtility.convDecToHex("00"+hex1);
//                System.out.print("RFIDNo "+RFIDNo);
//            }
//            else
                RFIDNo = bundle;
        } 
        else
        {
            RFIDNo = "";
        }
    }
    //Fiza 080822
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
//Fiza 080822
    private void ClearBundleBtn(){
        String BUNDLENo="", MONO="", COLOR="", SIZE="", PRODID="", DESIGN = "", empid = "";
        String confirmStartTxt = BTrek.getRBString("DelButton")/*+ BTrek.getRBString("RFID")*/+" : "+ bundleIDTxt.getText()+ " ?";
        String confirmStartTitle = BTrek.getRBString("ClearTitle");
        
        try 
        {
            ClearBundle();
            psselBundleNo.setString(1, RFIDNo); 
            ResultSet rs= psselBundleNo.executeQuery();
            
            while(rs.next())
            {
               BUNDLENo= rs.getString("HANGERNO");
               MONO= rs.getString("MONO"); 
               COLOR= rs.getString("COLORCODE");     
               SIZE= rs.getString("SIZECODE"); 
               DESIGN = rs.getString("DESINGCODE");
            }
            rs.close(); 
            
                PRODID = MONO+COLOR+SIZE;
                if(!(BUNDLENo.equals(""))){            
                    int optionType = JOptionPane.OK_CANCEL_OPTION;
                    int msgType = JOptionPane.WARNING_MESSAGE;
                    int selectedValue = JOptionPane.showConfirmDialog(null,confirmStartTxt,confirmStartTitle, optionType,msgType);

                    if(selectedValue == 0){
                    psselbundleseq.setString(1,BUNDLENo);
                    psselbundleseq.setString(2,PRODID);

                    Vector vec_psselbundleseq=BTrek.getDB().preQueryToVector(psselbundleseq);

                    for(int i=0; i < vec_psselbundleseq.size();i++)
                    {
                        Vector curRow = (Vector)vec_psselbundleseq.elementAt(i);
                        psSelempid_allbundle.setString(1, RFIDNo);
                        psSelempid_allbundle.setString(2, curRow.elementAt(0).toString());
                     //   psSelempid_allbundle.setString(3, BTrek.getProductionLine());

                        ResultSet rs_empid= psSelempid_allbundle.executeQuery();

                        while(rs_empid.next())
                        {
                          empid = rs_empid.getString("EMPID");
                        }
                        rs_empid.close();

                        DebugLog("\n(clearButton), Hanger ID = " +RFIDNo+ ", CURWKDATE = "+curRow.elementAt(5).toString()+ ", MONO = " +MONO+ ", COLOR = " +COLOR+ ", ARTICLE = " +DESIGN+ ", Opcode = "+curRow.elementAt(0).toString()+ ", Station ID = "+curRow.elementAt(2).toString()+"\n");  //260822 - Fiza Clear Hanger

                        psupdate_Ewl.setInt(1,Integer.parseInt(qtyTxt.getText()));
                        psupdate_Ewl.setInt(2,Integer.parseInt(qtyTxt.getText()));
                        psupdate_Ewl.setString(3,curRow.elementAt(1).toString());
                        psupdate_Ewl.setString(4,curRow.elementAt(0).toString());
                        psupdate_Ewl.setString(5,curRow.elementAt(3).toString());
                        psupdate_Ewl.setString(6,empid);
                        //psupdate_Ewl.setString(7,BTrek.getProductionLine());
                        psupdate_Ewl.setString(7,curRow.elementAt(5).toString());
                        BTrek.getDB().preQueryToUpdateDB(psupdate_Ewl);
                        //production  
        //                psupdate_PREEwl.setInt(1,Integer.parseInt(qtyTxt.getText()));
        //                psupdate_PREEwl.setInt(2,Integer.parseInt(qtyTxt.getText()));
        //                psupdate_PREEwl.setString(3,curRow.elementAt(1).toString());
        //                psupdate_PREEwl.setString(4,curRow.elementAt(0).toString());
        //                psupdate_PREEwl.setString(5,curRow.elementAt(3).toString());
        //                psupdate_PREEwl.setString(6,curRow.elementAt(5).toString());               
        //                psupdate_PREEwl.setString(7,empid);
        //                psupdate_PREEwl.setString(8, BTrek.getProductionLine());
        //                BTrek.getDB().preQueryToUpdateDB(psupdate_PREEwl);
                    }
                String y,mm,dd;

                y=mm=dd="";
                java.util.Date dateinYMD=null;
              // minus from payroll and delete from empinspection text file

                try
                {
                    try
                    { 
                        String lTime =loadTimeTxt.getText();         //(java.lang.String) Fri 04/09/2015 11:35
                        java.util.Date loadTimeFormatDt = loadTimeFormatter.parse(lTime); //(java.util.Date) Fri Sep 04 11:35:00 SGT 2015
                        dateinYMD = new java.sql.Date(loadTimeFormatDt.getTime());    //(java.sql.Date) 2015-09-04

                        y= lTime.substring(10, 14);   //get year eg.2013
                        mm= lTime.substring(7, 9); 
                        dd= lTime.substring(4, 6); 
                    }
                    catch(Exception ex)
                    {
                        ex.printStackTrace();
                    }

                    int totalPiece= Integer.parseInt(qtyTxt.getText());

                    for(int i=0;i<TrackBundleDBTable.getRowCount();i++)
                    {
                        java.util.Date dt;

                        Date StartTime =(java.util.Date)TrackBundleDBTable.getValueAt(i,1);

                        if(!(StartTime.equals(BTrek.getWorkShift().getCurWkDate())))  
                        {
        //                  String Dt = TrackBundleDBTable.getValueAt(i,1).toString();
        //                  String d = new java.sql.Date(StartTime.getTime()).toString();
        //                  String y = d.substring(0, 4);   //get year eg.2013
        //                  String mm = d.substring(5, 7); 
        //                  String dd = d.substring(8, 10); 

                            String opCode = TrackBundleDBTable.getValueAt(i,6).toString();
                            String empID = TrackBundleDBTable.getValueAt(i,8).toString();
                            String shift = TrackBundleDBTable.getValueAt(i,3).toString();

                            String payrollFilePath="D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+y+mm+dd+".txt";

                            BTrek.get_empdata().UpdatePayrollPieceCount(payrollFilePath,shift,moTxt.getText(),designTxt.getText(),colorTxt.getText(),sizeTxt.getText(),opCode,empID,totalPiece);
                        }
                    }

                    if(!(dateinYMD.equals(BTrek.getWorkShift().getCurWkDate())))  
                    {
                       String empInspFilePath="D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+y+mm+dd+".txt";
                       BTrek.get_empdata().deleteFromEmpInsp(empInspFilePath,moTxt.getText(),designTxt.getText(),colorTxt.getText(),sizeTxt.getText(),BUNDLENo);
                    }
                }
                catch(Exception ex)
                {

                }
                BTrek.getDB().preQueryToUpdateDB(psdelete0_ewl);

                psdelBundle.setString(1, RFIDNo);
               // psdelBundle.setString(2, BTrek.getProductionLine());
                BTrek.getMasterDB().preQueryToUpdateDB(psdelBundle);

                psdelbundleseq.setString(1, BUNDLENo);
                psdelbundleseq.setString(2, PRODID);
                //psdelbundleseq.setString(3, BTrek.getProductionLine());
                BTrek.getDB().preQueryToUpdateDB(psdelbundleseq);
                
                //Fiza 121022 - save before delete data
                psinspecDel.setString(1, BUNDLENo);
                psinspecDel.setString(2, PRODID);
                BTrek.getMasterDB().preQueryToUpdateDB(psinspecDel);
                //Fiza 121022 - save before delete data
                
                psdelallbundleseq.setString(1, BUNDLENo);
                psdelallbundleseq.setString(2, PRODID);
               // psdelallbundleseq.setString(3, BTrek.getProductionLine());
                BTrek.getMasterDB().preQueryToUpdateDB(psdelallbundleseq);

                psDelbundlerecord.setString(1, BUNDLENo);
                psDelbundlerecord.setString(2, DESIGN);
                psDelbundlerecord.setString(3, COLOR);
                psDelbundlerecord.setString(4, SIZE);
                psDelbundlerecord.setString(5, MONO);
                //psDelbundlerecord.setString(6, BTrek.getProductionLine());
                BTrek.getDB().preQueryToUpdateDB(psDelbundlerecord);
                displayBundleRecord();
                }
        } 
        else
        {
            JOptionPane.showMessageDialog(null,BTrek.getRBString("RFID")+ ": "+bundleIDTxt.getText() + " "+BTrek.getRBString("NoBTrek.gettcpclient().sendData(r"), BTrek.getRBString("Message"), 1);
        }
            //} //for(int f=0;)
        }
    catch (SQLException ex) 
    {
        Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
    }
}
    
    public void tcpinspectbundle(String card_number)
    {
        RFIDNo = card_number; 
        System.out.print("card_number "+RFIDNo);
        if(!card_number.trim().equals(""))
        {
//            if(!HangerDataLength.equals("1"))
//            {
//                int bundle_card= Integer.parseInt(card_number,16);
//                String hex1 = Integer.toString(bundle_card);
//                digitnumber(hex1);
//                System.out.println("Hex digit: "+hex1.length());
//                RFIDNo = SMCUtility.convDecToHex(card_number);
//                StringToHexConvert obj = new StringToHexConvert();//directly change string to hex
//                String hexString = obj.stringToHex(card_number);
//                System.out.print("card_number change Hex "+RFIDNo);
//            }
//            else
//            {
                bundleIDTxt.setText(RFIDNo);
//            }
           System.out.println("InspBundle -> RFIDNo: "+RFIDNo);
        }
        
        System.out.println("card_number -> RFIDNo: "+card_number);
        displayBundleRecord();
    }
 

    
    /**********************************************
     * displayBundleRecord
     *********************************************/
      public void displayBundleRecord(){
        try {
            String designCode=new String();
            String color = new String();
            String size= new String();
            String qty=new String();
            String moNo= new String();
            String mPartNo= new String();
            String mPartDesc = new String();
            String totalMPart = new String();
            String cuttingLot = new String();
            String mSubPartNo = new String();
            String mSubpartDesc = new String();
            String totalMSubPart = new String();
            String materialLot = new String();
            String materialColor = new String();
            String lastLocation	= new String();
            String bundleNo 	= new String();
            String mPart	= new String();
            String mSubPart	= new String();
            String rework= new String();
            String reworkCode= new String();
            String loadTime = new String();
            String nxt_seq="",nxt_stn="";
            RGBL.setBackground(UIManager.getColor(("Button.background")));
            try{
                if(RFIDNo.equals("")){
                    bundleVec = new Vector();
                } else{
                    bundleIDTxt.requestFocus();
                    psSelBundle.setString(1, RFIDNo); //HangerID
                    bundleVec = BTrek.getMasterDB().preQueryToVector(psSelBundle);
                }
                
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null,"displayBundleRecord()\n"+ ex2, BTrek.getRBString("Message"), 1);
            }   
        try{
            if(RFIDNo.equals(""))
            {
                seqVec = new Vector();
            } 
            else{
                if(showalldata.isSelected()){
                    psSelSeq.setString(1, RFIDNo);
                    seqVec = BTrek.getMasterDB().preQueryToVector(psSelSeq);
                }
                else{
                    psselSeqnotshowalldata.setString(1, RFIDNo);
                    seqVec = BTrek.getMasterDB().preQueryToVector(psselSeqnotshowalldata);
                }
            }
        }
        catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } 
        catch(Exception ex2)
        {
            JOptionPane.showMessageDialog(null,"displayBundleRecord()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }   int RGBValue = 0;
        int bundleVecSize=0;
            if(bundleVec != null){
                bundleVecSize = bundleVec.size();
            }   if(bundleVecSize!=0){
            for(int i=0; i<bundleVecSize; i++){
                Vector row = (Vector)bundleVec.elementAt(i);
                moNo			= (((Vector)bundleVec.elementAt(i)).elementAt(0).toString());
                designCode 		= (((Vector)bundleVec.elementAt(i)).elementAt(1).toString());
                color      		= (((Vector)bundleVec.elementAt(i)).elementAt(2).toString());
                size       		= (((Vector)bundleVec.elementAt(i)).elementAt(4).toString());
                qty        		= (((Vector)bundleVec.elementAt(i)).elementAt(5).toString());
                String m_color = (((Vector)bundleVec.elementAt(i)).elementAt(3).toString());
                try {
                    pscolorDB.setString(1, m_color);
                    ResultSet rs_color = pscolorDB.executeQuery();
                    while(rs_color.next()){
                        RGBValue = Integer.parseInt(rs_color.getString("RGB"));
                    }rs_color.close();
                    
                } catch (SQLException ex) {
                    Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
                }
                Color newColor = new Color(RGBValue);
                row.setElementAt(newColor, 2);
                RGBL.setBackground(newColor);
                java.sql.Timestamp loadTimeStamp = (java.sql.Timestamp)(((Vector)bundleVec.elementAt(i)).elementAt(6));
                loadTime = loadTimeFormatter.format(loadTimeStamp);
                bundleNo = (((Vector)bundleVec.elementAt(i)).elementAt(7).toString());
            }
        } else{
            moNo = "";
            designCode = "";
            color = "";
            size = "";
            
            qty = "";
            RGBL.setBackground(UIManager.getColor("Button.background"));
            
            loadTime = "";
        }   designTxt.setText(designCode);
            colorTxt.setText(color);
            psbkProd.setString(1, size);
            Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
            if(bkprod.size()>0){
            setIDTxt.setText(((Vector)bkprod.elementAt(0)).elementAt(1).toString());
            setsizeTxt.setText(((Vector)bkprod.elementAt(0)).elementAt(2).toString());
            dsnTxt.setText(((Vector)bkprod.elementAt(0)).elementAt(3).toString());
            sizeTxt.setText(((Vector)bkprod.elementAt(0)).elementAt(0).toString());
            }else{
                setIDTxt.setText("");
                setsizeTxt.setText("");
                sizeTxt.setText("");
            }
            qtyTxt.setText(qty);
            setqty = qty;
            moTxt.setText(moNo);
            String combinesize="";
            if(setIDTxt.getText().toString().equals("")&&setsizeTxt.getText().equals(""))
                combinesize = sizeTxt.getText();
            else 
                combinesize = setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designTxt.getText()+dsnTxt.getText();
            ProdID=moNo+color+combinesize;
            int nextseqno= 0;//Integer.parseInt(nxt_seq);
            try {
                psnxtseq.setString(1, BTrek.getProductionLine());
                psnxtseq.setString(2, ProdID);
                psnxtseq.setString(3, bundleNo);
                //BTrek.getDB().preQueryToUpdateDB(psnxtseq);
                ResultSet rs=psnxtseq.executeQuery();
                while(rs.next()){
                    nxt_seq = rs.getString("NEXTSEQNO");
                }rs.close();
                psnxtstn.setString(1, BTrek.getProductionLine());
                psnxtstn.setString(2, ProdID);
                psnxtstn.setString(3, nxt_seq);
                ResultSet rs_stn=psnxtstn.executeQuery();
                while(rs_stn.next()){
                    nxt_stn = rs_stn.getString("STATIONID");//getString("STATIONID");
                    //  STATIONID
                }rs_stn.close();
                
                if(nxt_stn.equals("")){
                    psnxtstn_Y.setString(1, BTrek.getProductionLine());
                    psnxtstn_Y.setString(2, ProdID);
                    psnxtstn_Y.setString(3, nxt_seq);
                    ResultSet rs_stn_Y=psnxtstn_Y.executeQuery();
                    while(rs_stn_Y.next()){
                        nxt_stn = rs_stn_Y.getString("STATIONID");//getString("STATIONID");
                        //  STATIONID
                    }rs_stn_Y.close();
                }
            } catch (SQLException ex) {
                Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
            }   if(BTrek.getBuf_Type()!= "NORMAL"){
            String stn = BTrek.getOutbuffstns();
            String[] StnList=stn.trim().split(",");
            for(int i=0; i < StnList.length;i++)
                if(nxt_stn.equals(StnList[i]))
                    nxt_stn = BTrek.getReturn_buffstns();
        }   locationTxt.setText(nxt_stn);
            reworkFlagTxt.setText(rework);
            reworkCodeTxt.setText(reworkCode);
            loadTimeTxt.setText(loadTime);
            MONO = moNo;
            DesignCode = designCode;
            QCcolor = color;
            QCsize = size;
            //find the actual designSeqNumber
            for(int i=0; i < seqVec.size(); i++){
                Vector curRow = (Vector)seqVec.elementAt(i);
                java.sql.Timestamp loadTimeStamp = (java.sql.Timestamp)(((Vector)seqVec.elementAt(0)).elementAt(1));
                loadTime = loadTimeFormatter.format(loadTimeStamp);
            }   loadTimeTxt.setText(loadTime);
            TrackBundleDBTable.setModel(new MyTableModel(seqVec,bundleColName));
            //set the date render for the date colsetModelumn;
            String datevalue_object="";
            Vector altPosVec = new Vector();
            String next_date;
            for(int ii=0; ii <TrackBundleDBTable.getRowCount();ii++){
                datevalue_object=TrackBundleDBTable.getValueAt(ii, 1).toString();
                try {
                    SimpleDateFormat formatter = new SimpleDateFormat ("yyyy-MM-dd");
                    Date dateNow = formatter.parse(datevalue_object);
                    SimpleDateFormat formatter1 = new SimpleDateFormat ("yyyy/MM/dd");
                    String dateNow1 = formatter1.format(dateNow);
                    //  System.out.println(dateNow+", "+dateNow1);
                    if(ii == (TrackBundleDBTable.getRowCount()-1)){
                        next_date = "";
                    }
                    else{
                        next_date = TrackBundleDBTable.getValueAt(ii+1, 1).toString();
                    }
                    Date next_dateNow ;
                    String next_dateNow1;
                    if(!next_date.equals("")){
                        next_dateNow = formatter.parse(next_date);
                        next_dateNow1 = formatter1.format(next_dateNow);
                    }else{
                        next_dateNow1=next_date;
                    }
                    if(!dateNow1.equals(next_dateNow1)){
                        altPosVec.add(new Integer(ii));
                    }
                } catch (ParseException ex) {
                    Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
                }
            }       Vector centerColVec = new Vector();
    centerColVec.add(new Integer(1));
            TrackBundleDBTable.setDefaultRenderer(String.class, new ProdTableCellRenderer(altPosVec, centerColVec, TrackBundleDBTable));
            TrackBundleDBTable.setDefaultRenderer(java.util.Date.class, new ProdTableCellRenderer(altPosVec, centerColVec, TrackBundleDBTable));
            TrackBundleDBTable.setDefaultRenderer(Integer.class, new ProdTableCellRenderer(altPosVec, centerColVec, TrackBundleDBTable));
            TrackBundleDBTable.getTableHeader().setReorderingAllowed(false);
            TrackBundleDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            //adjust the column width
            TableColumn column = null;
            int [] widthSize = {30,150,30,30,30,100,100,200,100,170};
            for(int i=0; i < widthSize.length; i++){
                column = TrackBundleDBTable.getColumnModel().getColumn(i);
                column.setPreferredWidth(widthSize[i]);
            }
        } catch (SQLException ex) {
            Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    //added for print
    public String [] getFormData(){
        String [] FormStatement = new String[5];
        FormStatement[0] = ""; FormStatement[1] = "";
        FormStatement[2] = ""; FormStatement[3] = "";
        FormStatement[4] = ""; 
        bundleVec = null;
        
        try{
            if(RFIDNo.equals("")){
                bundleVec = new Vector();
            } else{
                psSelBundle.setString(1, RFIDNo);
                bundleVec = BTrek.getMasterDB().preQueryToVector(psSelBundle);
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"displayBundleRecord()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
        
        int bundleVecSize=0;
        if(bundleVec != null){
            bundleVecSize = bundleVec.size();
        }
        
        if(bundleVecSize!=0){
            String moNo= new String();
            String designCode=new String();
            String color = new String();
            String size= new String();
            String qty=new String();
            String mPartNo= new String();
            String mPartDesc = new String();
            String totalMPart = new String();
            String cuttingLot = new String();
            String mSubPartNo = new String();
            String mSubpartDesc = new String();
            String totalMSubPart = new String();
            String materialLot = new String();
            String materialColor = new String();
            String lastLocation	= new String();
            String bundleNo 	= new String();
            String mPart	= new String();
            String mSubPart	= new String();
            String rework= new String();
            String reworkCode= new String();
            String loadTime = new String();
            
            for(int i=0; i<bundleVecSize; i++){
                moNo			= (((Vector)bundleVec.elementAt(i)).elementAt(0).toString());
                designCode 		= (((Vector)bundleVec.elementAt(i)).elementAt(1).toString());
                color      		= (((Vector)bundleVec.elementAt(i)).elementAt(2).toString());
                size       		= (((Vector)bundleVec.elementAt(i)).elementAt(4).toString());
                qty        		= (((Vector)bundleVec.elementAt(i)).elementAt(5).toString());
                java.sql.Timestamp loadTimeStamp = (java.sql.Timestamp)(((Vector)bundleVec.elementAt(i)).elementAt(6));
                loadTime = loadTimeFormatter.format(loadTimeStamp);
                String combinesize="";
                if(setIDTxt.getText().toString().equals("")&&setsizeTxt.getText().equals(""))
                    combinesize = sizeTxt.getText();
                else 
                    combinesize = setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designTxt.getText()+dsnTxt.getText();
                FormStatement[0] = BTrek.getRBString("TCEmpInsMONo")  +" : "+moNo+"     "+
                        BTrek.getRBString("TCEmpInsDesign")+" : "+designCode+"     "+
                        BTrek.getRBString("TDsnColor") +" : "+color+"     "+
                        BTrek.getRBString("TArticleSize")  +" : "+sizeTxt.getText()+"     "+
                        BTrek.getRBString("SDBCodeShort")  +" : "+setIDTxt.getText()+"     "+
                        BTrek.getRBString("SsizeDBCodeShort")  +" : "+setsizeTxt.getText() ;
                
                FormStatement[1] = BTrek.getRBString("MOBunNo")     +" : "+bundleNo+"     "+
                        BTrek.getRBString("MOCONoS")     +" : "+cuttingLot+"     "+
                        BTrek.getRBString("MOCOMatLotS") +" : "+materialLot+"     "+
                        BTrek.getRBString("MOCOMatColor")+" : "+materialColor;
                
                FormStatement[2] = BTrek.getRBString("MOCOPartDesc")+" : "+mPartDesc+"     "+
                        BTrek.getRBString("MOCOPartNo")  +" : "+mPart+"     "+
                        BTrek.getRBString("MOCOSubPDesc")+" : "+mSubpartDesc+"     "+
                        BTrek.getRBString("MOCOSubPNo")  +" : "+mSubPart;
                
                FormStatement[3] = BTrek.getRBString("MOCOLastLoc")+" : "+locationTxt.getText()+"     "+
                        BTrek.getRBString("BITotalPcs") +" : "+qty+"     ";//+//printer
                
                FormStatement[4] = BTrek.getRBString("BILoadTime")+" : "+loadTime+"     ";//+
            }
        }
        else
        {
            FormStatement[0] = BTrek.getRBString("TCEmpInsMONo")  +" :             "+
                    BTrek.getRBString("TCEmpInsDesign")+" :             "+
                    BTrek.getRBString("TCEmpInsColor") +" :             "+
                    BTrek.getRBString("TCEmpInsSize");
            FormStatement[1] = BTrek.getRBString("MOBunNo")     +" :             "+
                    BTrek.getRBString("MOCONoS")     +" :             "+
                    BTrek.getRBString("MOCOMatLotS") +" :             "+
                    BTrek.getRBString("MOCOMatColor")+" : ";
            
            FormStatement[2] = BTrek.getRBString("MOCOPartDesc")+" :             "+
                    BTrek.getRBString("MOCOPartNo")  +" :             "+
                    BTrek.getRBString("MOCOSubPDesc")+" :             "+
                    BTrek.getRBString("MOCOSubPNo")  +" : ";
            
            FormStatement[3] = BTrek.getRBString("MOCOLastLoc")+" :             "+
                    BTrek.getRBString("BITotalPcs") +" :             ";//+
            
            FormStatement[4] = BTrek.getRBString("BILoadTime")+" :              ";//+
        }
        return FormStatement;
    }
    
    public Vector getTableData(){
        Vector rtnVec = null;
        Vector printTable = new Vector();
            if(RFIDNo.equals("")){
                rtnVec = new Vector();
                
            } else{
                rtnVec = seqVec;
                
                Vector curTable = rtnVec;

                for(int i=0; i < curTable.size(); i++){
                Vector curRow = (Vector)(curTable.elementAt(i));
                Vector newRow = new Vector();
                for(int j=0; j < curRow.size(); j++){
                    if(j==1){ //startTime
                        java.sql.Timestamp bundleLogTimeStamp = (java.sql.Timestamp)(curRow.elementAt(j));
                        bundleLogTime = bundleLogTimeFormatter.format(bundleLogTimeStamp);
                        newRow.add(bundleLogTime);
                    }
                    else{
                        newRow.add(curRow.elementAt(j));
                    }
                }
                printTable.add(newRow);
            }
            }
        return printTable;
    }
    
    private void closeFrame(){
        TrackBundleFrame.setVisible(false);
//        //close COM Port connection to stop reading RFID card
//        try {
//            BTrek.getSerialConnection().closeConnection();
//        } catch (Exception e) {
//            return;
//        }
    }
    
  
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        
        if(source == printButton){
            PrintSMRT.printTrackBundle();
        } else if(source == closeButton){
            closeFrame();
        } else if(source == inspectButton){
            inspBundle();
        } else if(source == ClearButton){
            ClearBundleBtn();   
       }else if(source == showalldata){
            
         }
    }
    /********************************************
     * ListSelectionListener -- TrackBundleDBTable Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        
        if(le.getValueIsAdjusting()) {
            return;
        }
        if(lsm.isSelectionEmpty()) {
            if(lsm == TrackBundleDBTable.getSelectionModel()){
            }
        } else {
            if(lsm == TrackBundleDBTable.getSelectionModel()){
            }
            if(TrackBundleDBTable.getSelectedRow() >=0){
                int selectedRow = TrackBundleDBTable.getSelectedRow();
                EmpID = TrackBundleDBTable.getValueAt(selectedRow,5).toString();
                EmpName = TrackBundleDBTable.getValueAt(selectedRow,6).toString();
                StationID = TrackBundleDBTable.getValueAt(selectedRow,2).toString();
                OpCode = TrackBundleDBTable.getValueAt(selectedRow,3).toString();
                OpDesc = TrackBundleDBTable.getValueAt(selectedRow,4).toString();
            }
        }
    }
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    
    public void showFrame(){
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
        }setIconImage(icon);
        
        TrackBundleFrame.show();
        if(TrackBundleFrame.getState() == Frame.ICONIFIED){
            TrackBundleFrame.setState(Frame.NORMAL);
        }
        TrackBundleFrame.toFront();
        //open COM Port connection to read RFID card
//        try {
//            if(!BTrek.getSerialConnection().isOpen()){
//                BTrek.getSerialConnection().openConnection();
//            }
//        } catch (Exception e) {
//            return;
//        }
    }
    
    public void RFIDIn(String RFID_cardNo){
        bundleIDTxt.setText(SMCUtility.displayRFIDNo(RFID_cardNo));
        stationIDTxt.setText("");
        empIDTxt.setText("");
        empNameTxt.setText("");
        if(!(bundleIDTxt.getText().trim().equals(""))){
            inspectButton.doClick();
        }
    }
     /***************
     * MouseListener
     ****************/
    public void mousePressed(MouseEvent evt) {
        Object source = evt.getSource();
    }

    public void mouseReleased(MouseEvent evt) {
        Object source = evt.getSource();
    }

    public void mouseEntered(MouseEvent evt) {
        Object source = evt.getSource();
        //			Empty
    }

    public void mouseExited(MouseEvent evt) {
        Object source = evt.getSource();
    }
    public void mouseClicked(MouseEvent evt) {
        try {
            
             String combinesize="";
                if(setIDTxt.getText().toString().equals("")&&setsizeTxt.getText().equals(""))
                    combinesize = sizeTxt.getText();
                else 
                    combinesize = setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designTxt.getText()+dsnTxt.getText();
                String bundle_db= "Select * from HANGERDB where HANGERID='"+RFIDNo+"' AND MONO='"+moTxt.getText()+"' "
                        + "AND COLORCODE='"+colorTxt.getText()
                        +"' AND SIZECODE='"+combinesize+"'";
                PreparedStatement psbundle_db;
                psbundle_db = BTrek.getMasterDB().getPreStat(bundle_db);
                Vector bundle_Vec = BTrek.getMasterDB().preQueryToVector(psbundle_db);
                String cuttlot="",materiallot="",martialcolor="",msubpartdes="",
                  prod_line="",bundle_No="",mpartno="",msubpartno="",ppb="",dsncode="",mpartdes="";
                for(int i=0; i<bundle_Vec.size();i++){
                    Vector curRow = (Vector)bundle_Vec.elementAt(i);
                    bundle_No=curRow.elementAt(1).toString();
                   /* mpartno =curRow.elementAt(5).toString();
                    mpartdes=curRow.elementAt(6).toString();
                    cuttlot=curRow.elementAt(8).toString();
                    msubpartno=curRow.elementAt(9).toString();
                    msubpartdes=curRow.elementAt(10).toString();
                    materiallot=curRow.elementAt(12).toString();
                    martialcolor=curRow.elementAt(13).toString();*/
                    ppb=curRow.elementAt(8).toString();
                    prod_line=curRow.elementAt(9).toString();
                }
               // Object source = evt.getSource();
               // int column = TrackBundleDBTable.getColumnModel().getColumnIndexAtX(evt.getX());
              //  int row    = evt.getY()/TrackBundleDBTable.getRowHeight();
                int selectedRow = TrackBundleDBTable.getSelectedRow();
                if (evt.getClickCount()==2) {
                    String stnid = TrackBundleDBTable.getValueAt(selectedRow,4).toString();
                    String empid = TrackBundleDBTable.getValueAt(selectedRow,8).toString();
                    String op_code = TrackBundleDBTable.getValueAt(selectedRow,6).toString();
                    String opcode_desc = TrackBundleDBTable.getValueAt(selectedRow,7).toString();
                    String inspect_date = TrackBundleDBTable.getValueAt(selectedRow,1).toString();
                    SimpleDateFormat formatter = new SimpleDateFormat ("yyyy-MM-dd");
                    Date dateNow = formatter.parse(inspect_date); 
                    BTrek.getQCRejectDb().update_reject(prod_line, stnid, empid, bundle_No, moTxt.getText(),
                            designTxt.getText(), colorTxt.getText(), combinesize, op_code, opcode_desc,
                            cuttlot, materiallot, martialcolor, mpartdes, mpartno, msubpartdes, msubpartno,ppb,dateNow);
              }
        }  catch (ParseException ex) {
            Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
        }
        catch (SQLException ex) {
        Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    /**********************
     * Create WindowEventListener
     **********************/
    
    public void windowOpened(WindowEvent e){
        Image icon = null;
        try {       
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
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
        BTrek.getTrackBundle().setAlwaysOnTop(false);
        Image icon = null;
        try {       
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(TrackBundle.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //System.out.println("IF actived");
        
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
   


