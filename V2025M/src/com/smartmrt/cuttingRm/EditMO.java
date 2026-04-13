// $Id: EditMO.java,v 1.5 2006/01/19 00:56:04 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 11, 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software
 *********************************************************/
package com.smartmrt.cuttingRm;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;  //import all the JDBC classes
import java.util.*;
import javax.swing.text.JTextComponent;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EditMO extends JPanel
        implements ActionListener, TableModelListener {
    
    // ----------- global variables --------
    PanelBuilder MODetailFormBuilder;
    String[] clr;
    String[] sizes;
    JPanel MOPanel;
    SimpleInternalFrame MOFrame;
    
    JTextField MOTxt, POTxt;
    JTextField designDescTxt;
    JTextField MORemarkTxt;
    DateChooser MODateDC, shipDateDC;
    JButton designSearchButton;
    
    JTextField customerTxt, designCodeTxt, shipDestTxt, shipModeTxt,salesorderTxt;
    JSearchableComboBox customerCB, designCodeCB, shipDestCB, shipModeCB;
    JComboBox ConstrCB,blendCB,loomCB,finishedCB,jacquardCB;
    JTextField numMatTxt, numSizeTxt;
    JButton numMatButton;
    JButton numSubPartButton;
    JButton numSizeButton;
    JButton printButton;
    
    JTable orderTable_subpart;
    JTable orderTable_color;
    JTable orderTable_size;
    JPanel orderTable_subpart_pane;
    JPanel orderTable_color_pane;
    JPanel orderTable_size_pane;
    JPanel orderTablePane;
    
    JButton addRowButton, removeRowButton;
    JButton refreshColorButton, saveButton, closeButton;
    JButton editButton;
    
    ToolBarButton exitIconButton;
    
    JComboBox colorCB;
    
    static int tableWidth = 400;
    static int tableHeight = 200;
    
    static String DEFAULTSTRING = BTrek.getRBString("MODefault");
    
    static String Prod_Line = BTrek.getProductionLine();
    
    int EditableSizeIndex = 0;
    int EditableColorIndex = 1;
    
    int COCnt = 0; //keep track of how many Cutting Order is found under this MO.
    
    // ----- tmp database variables -------
    // Note: they are double vectors (following the JTable rowData format)
    MOMaterial newMM = null;
    Vector MOMatDataVec = new Vector();
    Vector MOSizeDataVec = new Vector();
    
    MOSubPart newMSub = null;
    Vector MOSubPartDataVec = new Vector();
    
    MOSize newMS = null;
    Vector MOColorOrderQttyVec = new Vector(); //note that these 2 vectors must
    Vector MOSizeOrderQttyVec = new Vector(); //have the same number of row entries
    
    Vector emptyQtyVec = new Vector(); //store point of empty quantity
    
    Vector statusVec = new Vector(); //store MO status
    
    // --------- database query ---------------
    static String colorCBQuery = "SELECT COLORDESC From COLOR_DB ORDER BY Color";
    static String customerCBQuery = "SELECT CUSTOMER FROM MO ";
    static String shipDestCBQuery = "SELECT Destiny FROM SHIPPINGMODE where Destiny!='' ORDER BY Destiny";
    static String shipModeCBQuery = "SELECT MODE FROM SHIPPINGMODE  WHERE MODE!='' ORDER BY MODE";
    static String designCodeCBQuery = "SELECT DESIGNCODE FROM DESIGN ORDER BY DESIGNCODE";
    static String designInfoQuery = "SELECT DESIGNNAME, CUSTOMER FROM DESIGN WHERE DESIGNCODE=?";
    
    static String MOUpdQuery = "UPDATE MO SET "+
            "DESIGNNO=?, DESIGNDESC=?, "+
            "SHIPMENTDATE=?, SHIPPINGDEST=?, SHIPPINGMODE=?, "+
            "PONO=?, CUSTOMER=?,MOREMARK=? "+
            "WHERE MONO=? ";
    
    static String MOInsQuery = "INSERT INTO MO "+
            "(MONO, MODATE, DESIGNNO, DESIGNDESC, SHIPPINGDATE, SHIPPINGDEST,"+
            "PONO, CUSTOMER, SHIPPINGMODE, MOREMARK, GLOBALEXTRACUT, PERCENTCUT, STATUS, PRODLINE) VALUES "+
            "(?,?,?,?,?,?,?,?,?,?,'Y',0,'NEW','"+Prod_Line+"')";
    
    static String MODelQuery = "DELETE FROM MO WHERE MONO=?"; 
   /* static String MOMatDelQuery = "DELETE FROM momaterialpart WHERE MONo=?";
    static String MOSubPartDelQuery = "DELETE FROM momaterialsubpart WHERE MONo=?";
    static String MOSizeDelQuery = "DELETE FROM mosize WHERE MONo=?";
    static String MOColorDelQuery = "DELETE FROM mocolor WHERE MONo=?";
    static String MOMatColorDelQuery = "DELETE FROM momaterialcolor WHERE MONo=?";*/
     static String MOQttyDelQuery = "DELETE FROM MOQUANTITY WHERE MONO=?";
 //   static String MOOpSeqDelQuery = "DELETE FROM MO_OpSeq WHERE MONo=?";
    
 /*   static String MOMatInsQuery = "INSERT INTO momaterialpart "+
            "(MONo, MPartNo, Description, prodline) VALUES "+
            "(?,?,?,'"+Prod_Line+"')";
    static String MOSubPartInsQuery = "INSERT INTO momaterialsubpart "+
            "(MONo, MPartNo, MSubPart, Description, prodline) VALUES "+
            "(?,?,?,?,'"+Prod_Line+"')";
    static String MOSizeInsQuery = "INSERT INTO mosize "+
            "(MONo, SeqNo, Sizes, prodline) VALUES "+
            "(?,?,?,'"+Prod_Line+"')";
    static String MOColorInsQuery = "INSERT INTO mocolor "+
            "(MONo, SeqNo, DesignColor,prodline) VALUES "+
            "(?,?,?,'"+Prod_Line+"')";
    static String MOMatColorInsQuery = "INSERT INTO momaterialcolor "+
            "(MONo, DesignColor, MPartNo, MaterialColor, prodline) VALUES "+
            "(?,?,?,?,'"+Prod_Line+"')";*/
    static String MOQttyInsQuery = "INSERT INTO MOQUANTITY "+
            "(MONO, DESIGNCOLOR,SIZES,SEQNO, ORDERQTTY, PRODLINE,SETID,SETSIZE,ARTICLESIZE,ARTICLEID,PROCESS,DESIGNID,BLEND,CONSTRUCTION,JACQUARD,LOOM,FINISHW) VALUES "+
            "(?,?,?,?,?,'"+Prod_Line+"',?,?,?,?,?,?,?,?,?,?,?)";
    
  /*  static String MOMatSelQuery = "SELECT MPartNo PartNo, Description FROM momaterialpart "+
            "WHERE MONo=? ORDER BY MPartNo";
    static String MOSubPartSelQuery = "SELECT Description FROM momaterialsubpart "+
            "WHERE MONo=? AND MPartNo=? ORDER BY MSubPart";*/
//    static String MOSizeSelQuery = "SELECT SeqNo, Sizes FROM moquantity "+
//            "WHERE MONo=? ORDER BY SeqNo";
    static String MOSizeSelQuery = "SELECT S.DESCRIPTION ,SZ.DESCRIPTION, SDB.SIZEDESC, D.DESIGNNAME,M.PROCESS,DS.DESCRIPTION,"
              + "M.BLEND,M.CONSTRUCTION,M.JACQUARD,M.LOOM,M.FINISHW FROM ONLINE_GLOBALDB.dbo.MOQUANTITY M,ONLINE_GLOBALDB.dbo.SETDB S, \n" +
"             ONLINE_GLOBALDB.dbo.SIZE_DB SDB ,ONLINE_GLOBALDB.dbo.SETSIZEdb SZ, ONLINE_GLOBALDB.dbo.DESIGN D ,ONLINE_GLOBALDB.dbo.DSNNAMEDB DS           \n" +
"             WHERE M.SETID COLLATE DATABASE_DEFAULT = S.SETID AND\n" +
"             M.SETSIZE COLLATE DATABASE_DEFAULT = SZ.SETSIZE AND \n" +
"             M.ARTICLESIZE COLLATE DATABASE_DEFAULT = SDB.SIZES AND M.DESIGNID COLLATE DATABASE_DEFAULT = DS.DSNNAMEID AND\n" +
"              M.ARTICLEID COLLATE DATABASE_DEFAULT = D.DESIGNCODE AND MONO=? and SEQNO=1 order by DESIGNCOLOR,SEQNO ";
//    static String MOColorSelQuery = "SELECT DesignColor FROM moquantity "+
//            "WHERE MONo=? ORDER BY SeqNo";
    //static String MOColorSelQuery = "SELECT distinct(DESIGNCOLOR) FROM MOQUANTITY "+
        //"WHERE MONo=?";
static String MOColorSelQuery = "select COLORDESC from COLOR_DB where COLOR in (SELECT distinct(DESIGNCOLOR) FROM MOQUANTITY \n" +
"        WHERE MONo=?)";
  /*  static String MOMatColorSelQuery = "SELECT MaterialColor FROM momaterialcolor "+
            "WHERE MONo=? AND DesignColor=? ORDER BY MPartNo";*/
    //static String MOQttySelQuery = "SELECT Q.ORDERQTTY FROM MOQUANTITY Q  "+
           // "WHERE Q.MONO=? AND Q.DESIGNCOLOR=? "+
           // " ORDER BY Q.DESIGNCOLOR,Q.SIZES,Q.SEQNO";
    
static String MOQttySelQuery = "SELECT Q.ORDERQTTY FROM MOQUANTITY Q  \n" +
"WHERE Q.MONO=? AND Q.DESIGNCOLOR= (SELECT COLOR FROM COLOR_DB WHERE COLORDESC=?) \n" +
"ORDER BY Q.DESIGNCOLOR,Q.SIZES,Q.SEQNO";

    static String shipDestInsQuery = "INSERT INTO SHIPPINGMODE (Destiny,prodline) VALUES (?,'"+Prod_Line+"')";
    static String shipModeInsQuery = "INSERT INTO SHIPPINGMODE (Mode,prodline) VALUES (?,'"+Prod_Line+"')";
    
  //  static String COCheckQuery = "SELECT COUNT(*) FROM CO WHERE MONo=?";
    static String ProdStatusQuery = "SELECT STATUS FROM MO WHERE MONO=?";
    
    static String addProdQuery = "INSERT INTO PRODUCTION "+
            "(PRODID, MONo, DESIGNCOLOR,DESIGNSIZE,LOADQTY, "+
            "STARTDATE, NUMOFSECTION, STATUS, DESIGNCODE,PRODLINE,SETID,SETSIZE,ARTICLESIZE,DESIGNID) VALUES "+
            "(?,?,?,?,0,"+
            "?, 0,'NEW',?,'"+Prod_Line+"',?,?,?,?)";
    String prodinsetQuery = "INSERT INTO BKProduction(MONO, DESIGNNO,DESIGNDESC, "
                            + " DESIGNCOLOR, RGB, DESIGNSIZE,ORDERQTTY, PRODID,SETID,SETSIZE,ARTICLESIZE,DESIGNID) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";

    //hanafi 23/2/2022
    String updBKPRODUCTION = "UPDATE BKPRODUCTION SET ORDERQTTY = ? WHERE PRODID = ?";
       
    String designcolor_table = "SELECT RGB FROM COLOR_DB WHERE COLOR=? ";
    String findDesignDescQuery = "SELECT DESIGNNAME from DESIGN where DESIGNCODE=?";
    String selMono ="SELECT * FROM BKPRODUCTION WHERE MONO=? AND DESIGNSIZE=? AND DESIGNCOLOR=?";
   
    
    static String selProdid_BKprod = "SELECT PRODID FROM BKProduction WHERE PRODID=?";
    static String  setid = "SELECT SETID FROM SETDB WHERE DESCRIPTION=?";
    static String  setsize = "SELECT SETSIZE FROM SETSIZEDB WHERE DESCRIPTION=?";
    static String  art_size = "SELECT SIZES FROM SIZE_DB WHERE SIZEDESC=?";
    static String  article = "SELECT DESIGNCODE FROM DESIGN WHERE DESIGNNAME=?";
    static String color = "SELECT COLOR FROM COLOR_DB WHERE COLORDESC=?";
    static String  dsn = "SELECT DSNNAMEID FROM DSNNAMEDB WHERE DESCRIPTION=?";
    
    
    
    String selProdid_prod = " SELECT PRODID FROM Production WHERE PRODID=?";
    String ConstructionDB = "SELECT CONSTRUCTIONID,Description FROM CONSTRUCTIONDB ORDER BY CONSTRUCTIONID ";
    String blenddb ="SELECT Description FROM BLENDDB ORDER BY BLENDID";
    String loomdb="SELECT LOOMID,Description FROM LOOMDB ORDER BY LOOMID";
    String Jaquarddb="SELECT JaquardID ,Description  FROM JaquardDB ORDER BY JaquardID";
    String finishwidthdb="SELECT FinishWidthID,Description FROM FinishWidthDB ORDER BY FinishWidthID";
    static PreparedStatement psdesigncolor_table,psfindDesignDescQuery,psselMono;
    static PreparedStatement psprodinsetQuery;
    static PreparedStatement psupdBKPRODUCTION;																			 
    static PreparedStatement psColorQuery;
    static PreparedStatement psCusQuery;
    static PreparedStatement psShipDestQuery;
    static PreparedStatement psShipModeQuery;
    static PreparedStatement psDesignCodeQuery;
    static PreparedStatement psDesignInfoQuery;
    
    static PreparedStatement psMODelQuery;
    static PreparedStatement psMOUpdQuery;
    /*static PreparedStatement psMOMatDelQuery;
    static PreparedStatement psMOSubPartDelQuery;
    static PreparedStatement psMOSizeDelQuery;
    static PreparedStatement psMOColorDelQuery;
    static PreparedStatement psMOMatColorDelQuery;*/
    static PreparedStatement psMOQttyDelQuery;
   // static PreparedStatement psMOOpSeqDelQuery;
    
    static PreparedStatement psMOInsQuery;
   /* static PreparedStatement psMOMatInsQuery;
    static PreparedStatement psMOSubPartInsQuery;
    static PreparedStatement psMOSizeInsQuery;
    static PreparedStatement psMOColorInsQuery;
    static PreparedStatement psMOMatColorInsQuery;*/
    static PreparedStatement psMOQttyInsQuery;
    
   /* static PreparedStatement psMOMatSelQuery;
    static PreparedStatement psMOSubPartSelQuery;*/
    static PreparedStatement psMOSizeSelQuery;
    static PreparedStatement psMOColorSelQuery;
  //  static PreparedStatement psMOMatColorSelQuery;
    static PreparedStatement psMOQttySelQuery;
    
    static PreparedStatement psShipDestInsQuery;
    static PreparedStatement psShipModeInsQuery;
    static PreparedStatement psConstructionDB;
    static PreparedStatement psblenddb;
    static PreparedStatement psloomdb;
    static PreparedStatement psJaquarddb;
    static PreparedStatement psfinishwidthdb; 
  //  static PreparedStatement psCOCheckQuery;
    static PreparedStatement psProdStatusQuery;
    
    static PreparedStatement psAddProdQuery;
    static PreparedStatement psselProdid_BKprod,psselProdid_prod,pssetid,pssetsize,psart_size,psarticle,pscolor,psdsn;													  
    
    public EditMO(){
        super(new BorderLayout());
        
        initPreparedStatement();
        setMOMatDataToDefault();
        setMOSubPartDataToDefault();
        setMOSizeDataToDefault();
        
        MOPanel = this;
        createContent();
    }
    
    private void setMOMatDataToDefault(){
        MOMatDataVec.clear();
        MOColorOrderQttyVec.clear();
        
        Vector defaultEntry = new Vector();
        defaultEntry.add(new Integer(1));
        defaultEntry.add(BTrek.getRBString("MODefault"));
        MOMatDataVec.add(defaultEntry);
        
        Vector defaultColorData1 = new Vector();
        defaultColorData1.add("");
        Vector defaultColorData2 = new Vector();
        defaultColorData2.add(BTrek.getRBString("MOTotalSize"));
        
        MOColorOrderQttyVec.add(defaultColorData1);
        MOColorOrderQttyVec.add(defaultColorData2);
    }
    
    private void setMOSubPartDataToDefault(){
        MOSubPartDataVec.clear();
        
        Vector defaultEntry = new Vector();
        defaultEntry.add(BTrek.getRBString("MODefault"));
        MOSubPartDataVec.add(defaultEntry);
    }
    
    private void setMOSizeDataToDefault(){
        MOSizeDataVec.clear();
        MOSizeOrderQttyVec.clear();
        
        Vector defaultEntry = new Vector();
        defaultEntry.add(new Integer(1));
        defaultEntry.add("");
	defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
   
	MOSizeDataVec.add(defaultEntry);
        
        Vector defaultSizeData1 = new Vector();
        defaultSizeData1.add(""); //empty size (no Entry)
        defaultSizeData1.add(""); //empty total qty
        Vector defaultSizeData2 = new Vector();
        defaultSizeData2.add(""); //empty size (no Entry)
        defaultSizeData2.add(""); //empty total qty
        
        MOSizeOrderQttyVec.add(defaultSizeData1);
        MOSizeOrderQttyVec.add(defaultSizeData2);
    }
    
    private void initPreparedStatement(){
        //execute the prestatement
        try{
            //select for comboBox
            psColorQuery = BTrek.getMasterDB().getPreStat(colorCBQuery);
            psCusQuery = BTrek.getMasterDB().getPreStat(customerCBQuery);
            psShipDestQuery = BTrek.getMasterDB().getPreStat(shipDestCBQuery);
            psShipModeQuery = BTrek.getMasterDB().getPreStat(shipModeCBQuery);
            psDesignCodeQuery = BTrek.getMasterDB().getPreStat(designCodeCBQuery);
            psDesignInfoQuery = BTrek.getMasterDB().getPreStat(designInfoQuery);
            
            //update & delete
            psMODelQuery = BTrek.getMasterDB().getPreStat(MODelQuery);
            psMOUpdQuery = BTrek.getMasterDB().getPreStat(MOUpdQuery);
            /*psMOMatDelQuery = BTrek.getMasterDB().getPreStat(MOMatDelQuery);
            psMOSubPartDelQuery = BTrek.getMasterDB().getPreStat(MOSubPartDelQuery);
            psMOSizeDelQuery = BTrek.getMasterDB().getPreStat(MOSizeDelQuery);
            psMOColorDelQuery = BTrek.getMasterDB().getPreStat(MOColorDelQuery);
            psMOMatColorDelQuery = BTrek.getMasterDB().getPreStat(MOMatColorDelQuery);*/
            psMOQttyDelQuery = BTrek.getMasterDB().getPreStat(MOQttyDelQuery);
            //psMOOpSeqDelQuery = BTrek.getMasterDB().getPreStat(MOOpSeqDelQuery);
            psConstructionDB = BTrek.getMasterDB().getPreStat(ConstructionDB);
            psblenddb = BTrek.getMasterDB().getPreStat(blenddb);
            psloomdb = BTrek.getMasterDB().getPreStat(loomdb);
            psJaquarddb = BTrek.getMasterDB().getPreStat(Jaquarddb);
            psfinishwidthdb = BTrek.getMasterDB().getPreStat(finishwidthdb);	
            //insert
            psMOInsQuery = BTrek.getMasterDB().getPreStat(MOInsQuery);
           /* psMOMatInsQuery = BTrek.getMasterDB().getPreStat(MOMatInsQuery);
            psMOSubPartInsQuery = BTrek.getMasterDB().getPreStat(MOSubPartInsQuery);
            psMOSizeInsQuery = BTrek.getMasterDB().getPreStat(MOSizeInsQuery);
            psMOColorInsQuery = BTrek.getMasterDB().getPreStat(MOColorInsQuery);
            psMOMatColorInsQuery = BTrek.getMasterDB().getPreStat(MOMatColorInsQuery);*/
            psMOQttyInsQuery = BTrek.getMasterDB().getPreStat(MOQttyInsQuery);
            
            //select query for display
           /* psMOMatSelQuery = BTrek.getMasterDB().getPreStat(MOMatSelQuery);
            psMOSubPartSelQuery = BTrek.getMasterDB().getPreStat(MOSubPartSelQuery);*/
            psMOSizeSelQuery = BTrek.getMasterDB().getPreStat(MOSizeSelQuery);
            psMOColorSelQuery = BTrek.getMasterDB().getPreStat(MOColorSelQuery);
           // psMOMatColorSelQuery = BTrek.getMasterDB().getPreStat(MOMatColorSelQuery);
            psMOQttySelQuery = BTrek.getMasterDB().getPreStat(MOQttySelQuery);
            
            //insert new ShipDest or ShipMode entry
            psShipDestInsQuery = BTrek.getMasterDB().getPreStat(shipDestInsQuery);
            psShipModeInsQuery = BTrek.getMasterDB().getPreStat(shipModeInsQuery);
            
            //check if Cutting Order Exists
           // psCOCheckQuery = BTrek.getMasterDB().getPreStat(COCheckQuery);
            
            //check if the MO is already in production
            psProdStatusQuery = BTrek.getMasterDB().getPreStat(ProdStatusQuery);
            
            //add to production if it is new
            psAddProdQuery = BTrek.getMasterDB().getPreStat(addProdQuery);
            psprodinsetQuery =BTrek.getMasterDB().getPreStat(prodinsetQuery);
            psupdBKPRODUCTION =BTrek.getMasterDB().getPreStat(updBKPRODUCTION); //hanafi 23/2/2022
            psdesigncolor_table=BTrek.getMasterDB().getPreStat(designcolor_table);
            psfindDesignDescQuery=BTrek.getMasterDB().getPreStat(findDesignDescQuery);
            psselMono=BTrek.getMasterDB().getPreStat(selMono);
            psselProdid_BKprod = BTrek.getMasterDB().getPreStat(selProdid_BKprod);
            psselProdid_prod = BTrek.getMasterDB().getPreStat(selProdid_prod);	
            pssetid = BTrek.getMasterDB().getPreStat(setid);	
            pssetsize = BTrek.getMasterDB().getPreStat(setsize);	
            psart_size = BTrek.getMasterDB().getPreStat(art_size);	
            psarticle= BTrek.getMasterDB().getPreStat(article);
            psdsn= BTrek.getMasterDB().getPreStat(dsn);
            pscolor= BTrek.getMasterDB().getPreStat(color);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void createContent(){
        MOFrame = new SimpleInternalFrame(BTrek.getRBString("MOEditMOTitle"));
        
        //create the toolbar for the MOFrame
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        JToolBar MOToolbar = new ExtToolBar("MOToolBar");
        
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("MOCloseMO"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        
        MOToolbar.add(exitIconButton);
        
        MOFrame.setToolBar(MOToolbar);
        MOFrame.setContent(createMOForm());
        
        MOPanel.add(MOFrame, BorderLayout.CENTER);
    }
    
    private JPanel createMOForm(){
        colorCB = new JComboBox();
        colorCB.setEditable(false);
        
        //intialize the variables
        
        MOTxt = new JTextField();
        MOTxt.setDocument(new JTextFieldLimit(50));
        MOTxt.setEditable(false);
        customerCB = new JSearchableComboBox();
        customerCB.setEditable(true);
        
        customerTxt = new JTextField();
        customerTxt.setDocument(new JTextFieldLimit(50));
        customerTxt.setEditable(false);
        salesorderTxt= new JTextField();
        salesorderTxt.setDocument(new JTextFieldLimit(20));
        POTxt = new JTextField();
        POTxt.setDocument(new JTextFieldLimit(20));
        designCodeCB = new JSearchableComboBox();
        designCodeCB.addActionListener(this);
        designCodeCB.setEditable(true);
        designCodeTxt  = new JTextField();
        designCodeTxt.setDocument(new JTextFieldLimit(20));
        designCodeTxt.setEditable(false);
        
        designDescTxt = new JTextField();
        designDescTxt.setEditable(false);
        
        shipDestCB = new JSearchableComboBox();
        shipDestCB.setEditable(true);
        blendCB = new JComboBox();
        blendCB.setEditable(true);
        
        shipDestTxt = new JTextField();
        shipDestTxt.setDocument(new JTextFieldLimit(20));
        shipDestTxt.setEditable(false);
        
        MORemarkTxt = new JTextField();
        
        MODateDC = new DateChooser();
        MODateDC.setEditable(false);
        shipDateDC = new DateChooser();
        
        
        shipModeCB = new JSearchableComboBox();
        shipModeCB.setEditable(true);
        
        shipModeTxt = new JTextField();
        shipModeTxt.setDocument(new JTextFieldLimit(20));
        shipModeTxt.setEditable(false);
        
        designSearchButton = new JButton(BTrek.getRBString("ViewButton"));
        designSearchButton.addActionListener(this);
        
        numMatTxt = new JTextField();
        numSizeTxt = new JTextField();
        numMatTxt.setEditable(false);
        numSizeTxt.setEditable(false);
        numSubPartButton = new JButton(BTrek.getRBString("MOSetSubPartButton"));
        numSubPartButton.addActionListener(this);
        numSizeButton = new JButton(BTrek.getRBString("MOSetSizeButton"));
        numSizeButton.addActionListener(this);
        
        refreshColorButton = new JButton(BTrek.getRBString("MORfColorButton"));
        refreshColorButton.addActionListener(this);
        
        String editIconPath = BTrek.getIconPath()+"16x16/edit.png";
        ImageIcon editIcon = new ImageIcon(editIconPath);
        editButton = new JButton(BTrek.getRBString("EditButton"), editIcon);
        editButton.addActionListener(this);
        
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);
        
        String addIconPath = BTrek.getIconPath()+"16x16/add.gif";
        ImageIcon addIcon = new ImageIcon(addIconPath);
        addRowButton = new JButton(addIcon);
        addRowButton.addActionListener(this);
        
        String removeIconPath = BTrek.getIconPath()+"16x16/remove.gif";
        ImageIcon removeIcon = new ImageIcon(removeIconPath);
        removeRowButton = new JButton(removeIcon);
        removeRowButton.addActionListener(this);
        
        String saveIconPath = BTrek.getIconPath()+"16x16/save.png";
        ImageIcon saveIcon = new ImageIcon(saveIconPath);
        saveButton = new JButton(BTrek.getRBString("SaveButton"),saveIcon);
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        saveButton.addActionListener(this);
        closeButton.addActionListener(this);
        
        orderTable_subpart = new JTable();
        createMOSubPartTable();
        JScrollPane orderTableSubPartSclPane = new JScrollPane(orderTable_subpart);
        
        //find table height include the border size 4
        int subpartTableHeight = orderTable_subpart.getRowHeight(0)*2 +
        (int)orderTable_subpart.getTableHeader().getPreferredSize().getHeight() + 4;
        
        orderTableSubPartSclPane.setPreferredSize(new Dimension(tableWidth,subpartTableHeight));
        orderTableSubPartSclPane.setMinimumSize(new Dimension(tableWidth,subpartTableHeight));
        
        orderTable_color_pane = new JPanel(new BorderLayout());
        createMOColorTable();
        
        orderTable_size_pane = new JPanel(new BorderLayout());
        createMOSizeTable();
        
        orderTablePane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0,0));
        orderTablePane.add(orderTable_color_pane);
        orderTablePane.add(orderTable_size_pane);
        
        JScrollPane orderTableSclPane = new JScrollPane(orderTablePane);
        orderTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        orderTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        orderTableSclPane.setBorder(new BevelBorder(BevelBorder.LOWERED));
        // --------------------- creating forms ------------------------------//
        
        // ------------ creating MO form ----------------
        FormLayout MOForm = new FormLayout("R:60dlu, 4dlu, F:80dlu, 10dlu, R:P, 4dlu, F:80dlu",
                "P");
        PanelBuilder MOFormBuilder = new PanelBuilder(MOForm);
        CellConstraints cc = new CellConstraints();
        
        MOFormBuilder.addLabel(BTrek.getRBString("MONoL")+"*", cc.xy(1,1));
        MOFormBuilder.add(MOTxt, cc.xy(3,1));
        MOFormBuilder.addLabel(BTrek.getRBString("Date")+"*", cc.xy(5,1));
        MOFormBuilder.add(MODateDC, cc.xy(7,1));
        
        // ------------- creating MO Detail Form -------------
        FormLayout MODetailForm = new FormLayout(
                // 3 column info
                "R:60dlu, 4dlu, F:80dlu, 4dlu, P, 10dlu, R:P, 4dlu, F:100dlu, 10dlu, R:P, 4dlu, F:80dlu",
                "P, 1dlu, P, 1dlu, P, 1dlu, P"  //4 row
                );
        
        MODetailFormBuilder = new PanelBuilder(MODetailForm);
        
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOCustomer"), cc.xy(1,3));
        MODetailFormBuilder.add(customerTxt, cc.xywh(3,3,3,1));
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOPO"), cc.xy(7,3));
        MODetailFormBuilder.add(POTxt, cc.xy(9,3));
        MODetailFormBuilder.addLabel("SalesOrder", cc.xy(1,5));
        MODetailFormBuilder.add(salesorderTxt, cc.xywh(3,5,3,1));
       // MODetailFormBuilder.addLabel(BTrek.getRBString("MODesignCode")+"*", cc.xy(1,1));
       // MODetailFormBuilder.add(designCodeTxt, cc.xy(3,1));
       // MODetailFormBuilder.add(designSearchButton, cc.xy(5,1));
       // MODetailFormBuilder.addLabel(BTrek.getRBString("MODesignDesc"), cc.xy(7,1));
       // MODetailFormBuilder.add(designDescTxt, cc.xywh(9,1,5,1));
        
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipDate")+"*", cc.xy(1,1));
        MODetailFormBuilder.add(shipDateDC, cc.xy(3,1));
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipDest")+"*", cc.xy(7,1));
        MODetailFormBuilder.add(shipDestTxt, cc.xy(9,1));
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipMode"), cc.xy(11,1));
        MODetailFormBuilder.add(shipModeTxt, cc.xy(13,1));
        
        
        // MODetailFormBuilder.addLabel("Blend", cc.xy(11,3));
       // MODetailFormBuilder.add(blendCB, cc.xy(13,3));
        
        MODetailFormBuilder.addLabel(BTrek.getRBString("Remark"), cc.xy(7,5));
        MODetailFormBuilder.add(MORemarkTxt, cc.xywh(9,5,5,1));
        // --------------- creating Material and Size form -----------
        FormLayout MaterialSizeForm = new FormLayout(
                "R:80dlu, 4dlu, 40dlu, 4dlu, P, 4dlu, P, 30dlu, "+
                "R:P, 4dlu, 40dlu, 4dlu, P",
                "P, 1dlu, P,P"
                );
        
        PanelBuilder MaterialSizeBuilder = new PanelBuilder(MaterialSizeForm);
              
        MaterialSizeBuilder.addLabel(BTrek.getRBString("MONumSize")+"*", cc.xy(9,1));
        MaterialSizeBuilder.add(numSizeTxt, cc.xy(11,1));
        MaterialSizeBuilder.add(numSizeButton, cc.xy(13,1));
        
        // --------------- creating SubPart Table ---------------------
        // ----------- build right align button bar ---------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(refreshColorButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(editButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addGlue();
        buttonBuilder.addFixedNarrow(addRowButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixedNarrow(removeRowButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(saveButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        
        JPanel buttonBar = buttonBuilder.getPanel();
        
        // ------------- create overall form layout ---------------------
        FormLayout overallForm = new FormLayout("F:P:G",
                //MOForm, Separator, MODetail, Separator, MatSizeForm, SubPartTable
                //Separator, Table, Button//
                "P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu,"+
                "P, 0dlu, F:P:G, 3dlu, P");
        
        PanelBuilder overallBuilder = new PanelBuilder(overallForm);
        overallBuilder.add(MOFormBuilder.getPanel(), cc.xy(1,1));
        overallBuilder.addSeparator(BTrek.getRBString("MODetails"), cc.xy(1,3));
        overallBuilder.add(MODetailFormBuilder.getPanel(), cc.xy(1,5));
        overallBuilder.addSeparator(BTrek.getRBString("MOMatSize"), cc.xy(1,7));
        overallBuilder.add(MaterialSizeBuilder.getPanel(), cc.xy(1,9));
        overallBuilder.addSeparator(BTrek.getRBString("MOOrderQty"), cc.xy(1,13));
        overallBuilder.add(orderTableSclPane, cc.xy(1,15));
        overallBuilder.add(buttonBar, cc.xy(1,17));
        overallBuilder.getPanel().setBorder(new EmptyBorder(8,10,8,10));
        return overallBuilder.getPanel();
    }
    
    private void createMOSubPartTable(){
        Vector columnName = new Vector();
        Vector dataRow = new Vector();
        
        String materialValue;
        //get columnName
        for(int i=0; i < MOMatDataVec.size(); i++){
            materialValue = ((Vector)MOMatDataVec.elementAt(i)).elementAt(1).toString();
            materialValue = materialValue.trim();
            columnName.add(materialValue);
        }
        //get the dataRow
        Vector numSubPartRow = new Vector();
        int numSubPart;
        for(int i=0; i < MOSubPartDataVec.size(); i++){
            numSubPart = ((Vector)MOSubPartDataVec.elementAt(i)).size();
            numSubPartRow.add(new Integer(numSubPart));
        }
        dataRow.add(numSubPartRow);
        //double checking
        if(numSubPartRow.size() != columnName.size()){
            JOptionPane.showMessageDialog(null,"MO: Error creating SubPart Table\nColName: "+columnName+
                    "\nRow: "+numSubPartRow, BTrek.getRBString("Message"), 1);
            return;
        } else{
            orderTable_subpart.setModel(new MyTableModel(dataRow, columnName));
            orderTable_subpart.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            orderTable_subpart.getTableHeader().setReorderingAllowed(false);
            orderTable_subpart.setEnabled(false);
        }
    }
    
    //creating color table after
    private void createMOColorTable(){
        // create new Vector
        Vector MOColorColVec = new Vector();
        String materialValue = ((Vector)MOMatDataVec.elementAt(0)).elementAt(1).toString();
        materialValue = materialValue.trim();
        
        if(MOMatDataVec.size() != 1 || (!materialValue.equals(DEFAULTSTRING))){
            //if the vector is size is not one or is not equals to Default
            for(int i=0; i < MOMatDataVec.size(); i++){
                materialValue = ((Vector)MOMatDataVec.elementAt(i)).elementAt(1).toString();
                materialValue = materialValue.trim();
                MOColorColVec.add(materialValue);
            }
        }
        MOColorColVec.add(BTrek.getRBString("TDsnColor"));
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns
        
        if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() < MOColorColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOColorColVec.size() -
                    ((Vector)MOColorOrderQttyVec.elementAt(0)).size();
            
            Vector rowVec = null;
            
            //increase column for all row
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColIncrease; j++){
                        //add at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.add(0,"");
                    }
                } else{
                    for(int j = 0; j < numColIncrease; j++){
                        rowVec.add(((Vector)MOColorOrderQttyVec.elementAt(i)).size()-1,"");
                    }
                }
            }
        } else if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() > MOColorColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOColorOrderQttyVec.elementAt(0)).size() -
                    MOColorColVec.size();
            
            Vector rowVec = null;
            
            //decrease column for all rows
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColDecrease; j++){
                        //remove at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.removeElementAt(0);
                    }
                } else{
                    for(int j = 0; j < numColDecrease; j++){
                        rowVec.removeElementAt(rowVec.size()-2);
                    }
                }
            }
        }
        MyTableModel colorTM = new MyTableModel(MOColorOrderQttyVec, MOColorColVec, true);
        colorTM.setEditableRowInterval(MOColorOrderQttyVec.size()-1, MOColorOrderQttyVec.size()-1, false);
        colorTM.addTableModelListener(this);
        
        orderTable_color = new JTable(colorTM){
            protected JTableHeader createDefaultTableHeader(){
                return new GroupableTableHeader(columnModel);
            }
        };
        orderTable_color.setDefaultRenderer(Object.class, new ColorTableCellRenderer());
        orderTable_color.setDefaultEditor(Object.class, new DefaultCellEditor(colorCB));
        orderTable_color.setRowSelectionAllowed(true);
        orderTable_color.setColumnSelectionAllowed(true);
        orderTable_color.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        //adjust the column width
        TableColumn column = null;
        for(int i=0; i < orderTable_color.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = orderTable_color.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        
        TableColumnModel color_cm = orderTable_color.getColumnModel();
        ColumnGroup colorGrp = new ColumnGroup(BTrek.getRBString("CSDBColor"));
        for(int i=0; i < MOColorColVec.size(); i++){
            colorGrp.add(color_cm.getColumn(i));
        }
        GroupableTableHeader header = (GroupableTableHeader)orderTable_color.getTableHeader();
        header.addColumnGroup(colorGrp);
        
        orderTable_color_pane.removeAll();
        orderTable_color_pane.add(orderTable_color.getTableHeader(), BorderLayout.NORTH);
        orderTable_color_pane.add(orderTable_color, BorderLayout.CENTER);
        orderTable_color_pane.updateUI();
    }
    
    private void createMOSizeTable(){
        try {
            // create new Vector
            Vector MOSizeColVec = new Vector();
            String setidd="";
            String setsizee="";
            String art_sizee="";
            String articlee="";
            String dsnn="";
            String sizeValue = ((Vector)MOSizeDataVec.elementAt(0)).elementAt(3).toString();
           //DebugLog("EditMO.java(createMOSizeTable()), sizeValue - " + sizeValue + ", 1\n");
            sizeValue = sizeValue.trim();
//DebugLog("EditMO.java(createMOSizeTable()), MOSizeDataVec.size() - " + MOSizeDataVec.size() + ", 2\n");
            if(MOSizeDataVec.size() != 1 || (!sizeValue.equals(""))){
                //if the vector is size is not one or is not equals to emptyString
                for(int i=0; i < MOSizeDataVec.size(); i++){
                     String setid = ((Vector)MOSizeDataVec.elementAt(i)).elementAt(1).toString();
                      String setsize = ((Vector)MOSizeDataVec.elementAt(i)).elementAt(2).toString();
                      String art_size =((Vector)MOSizeDataVec.elementAt(i)).elementAt(3).toString();
                       String article =  ((Vector)MOSizeDataVec.elementAt(i)).elementAt(4).toString();
                       String dsn =  ((Vector)MOSizeDataVec.elementAt(i)).elementAt(6).toString();
            // String Setid = "select Description from SETDB where SETID  = '"+SETIDD+"';";
            
            pssetid.setString(1, setid);
                    try (ResultSet loginstatus = pssetid.executeQuery()) {
                        while(loginstatus.next()){
                            setidd=loginstatus.getString("SETID");
                        }      
                    }
            
             pssetsize.setString(1, setsize);
                    try (ResultSet loginstatus1 = pssetsize.executeQuery()) {
                        while(loginstatus1.next()){
                            setsizee=loginstatus1.getString("SETSIZE");
                         }      
                    }
             
             psart_size.setString(1, art_size);
                    try (ResultSet loginstatus2 = psart_size.executeQuery()) {
                        while(loginstatus2.next()){
                            art_sizee=loginstatus2.getString("SIZES");
                            
                        }      }
             psarticle.setString(1, article);
                    try (ResultSet loginstatus3 = psarticle.executeQuery()) {
                        while(loginstatus3.next()){
                            articlee=loginstatus3.getString("DESIGNCODE");
                            
                        }      }
                    
             psdsn.setString(1, dsn);
                    try (ResultSet loginstatus4 = psdsn.executeQuery()) {
                        while(loginstatus4.next()){
                            dsnn=loginstatus4.getString("DSNNAMEID");
                            
                        }      }
             
                    sizeValue = (setidd)+(setsizee)+(art_sizee)+(articlee)+(dsnn);
                    //DebugLog("EditMO.java(createMOSizeTable()), sizeValue - " + sizeValue + ", 3\n");
                    sizeValue = sizeValue.trim();
                    MOSizeColVec.add(sizeValue);
                }
            } else{
                MOSizeColVec.add(BTrek.getRBString("NoEntry"));
            }
            
            MOSizeColVec.add(BTrek.getRBString("MOTotalColor"));
            //check if need to increase or decrease the current data column in the color Qtty entry table
            //depending on the changing name columns

 //for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
//DebugLog("EditMO.java(createMOSizeTable()), (Vector)MOSizeOrderQttyVec.elementAt(i) - " + (Vector)MOSizeOrderQttyVec.elementAt(i) + ", 4\n");
                    //}

            
            if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() < MOSizeColVec.size()){
                //if data column is smaller, increase the data column
                int numColIncrease = MOSizeColVec.size() -
                        ((Vector)MOSizeOrderQttyVec.elementAt(0)).size();
                
                Vector rowVec = null;
                //increase column for all row
                for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                    rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                    for(int j = 0; j < numColIncrease; j++){
                        rowVec.add(rowVec.size()-1,""); //add before the total column
                    }
                }
            } else if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() > MOSizeColVec.size()){
                //if data column is bigger, decrease the data column
                int numColDecrease = ((Vector)MOSizeOrderQttyVec.elementAt(0)).size() -
                        MOSizeColVec.size();
                
                Vector rowVec = null;
                //decrease column for all rows
                for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                    rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                    for(int j = 0; j < numColDecrease; j++){
                        rowVec.removeElementAt(rowVec.size()-2); //remove column before total column
                    }
                }
            }
            MyTableModel sizeTM = new MyTableModel(MOSizeOrderQttyVec, MOSizeColVec, true);
            sizeTM.setEditableColumnInterval(MOSizeColVec.size()-1, MOSizeColVec.size()-1, false);
            sizeTM.setEditableRowInterval(MOSizeOrderQttyVec.size()-1, MOSizeOrderQttyVec.size()-1, false);
            
            sizeTM.addTableModelListener(this);
            
            orderTable_size = new JTable(sizeTM){
                protected JTableHeader createDefaultTableHeader(){
                    return new GroupableTableHeader(columnModel);
                }
                //  Place cell in edit mode when it 'gains focus'
                public void changeSelection(final int row, final int column, boolean toggle, boolean extend){
                    super.changeSelection(row, column, toggle, extend);
                    if (editCellAt(row, column))
                        getEditorComponent().requestFocusInWindow();
                }
                //  Select the text when the cell starts editing
                public boolean editCellAt(int row, int column, EventObject e){
                    boolean result = super.editCellAt(row, column, e);
                    final Component editor = getEditorComponent();
                    if (editor != null && editor instanceof JTextComponent){
                        SwingUtilities.invokeLater(new Runnable(){
                            public void run(){
                                ((JTextComponent)editor).selectAll();
                            }
                        });
                    }
                    return result;
                }
            };
            orderTable_size.setDefaultRenderer(Object.class, new SizeTableCellRenderer());
            orderTable_size.setRowSelectionAllowed(true);
            orderTable_size.setColumnSelectionAllowed(true);
            orderTable_size.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            
            TableColumnModel size_cm = orderTable_size.getColumnModel();
            ColumnGroup sizeGrp = new ColumnGroup(BTrek.getRBString("CSDBSize"));
            for(int i=0; i < MOSizeColVec.size()-1; i++){
                sizeGrp.add(size_cm.getColumn(i));
            }
            TableColumn column = null;
            for(int i=0; i < orderTable_size.getColumnCount(); i++){
                //System.out.println("inside if statement");
                column = orderTable_size.getColumnModel().getColumn(i);
                column.setPreferredWidth(150);
            }
            TableColumn lastColumn = size_cm.getColumn(orderTable_size.getColumnCount()-1);
            lastColumn.setCellRenderer(new SizeTableCellRenderer());
            
            GroupableTableHeader header = (GroupableTableHeader)orderTable_size.getTableHeader();
            header.addColumnGroup(sizeGrp);
            
            orderTable_size_pane.removeAll();
            orderTable_size_pane.add(orderTable_size.getTableHeader(), BorderLayout.NORTH);
            orderTable_size_pane.add(orderTable_size, BorderLayout.CENTER);
            orderTable_size_pane.updateUI();
            //System.out.println("done with creating orderTable for size");
        } catch (SQLException ex) {
            Logger.getLogger(EditMO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        //unselect the entire orderTable_color before execute other action
        //else it may cause null pointer exception if one field is still in selection
        if(source != orderTable_color){
            DefaultCellEditor cellEditor = (DefaultCellEditor)orderTable_color.getCellEditor();
            
            if(cellEditor != null)
                cellEditor.cancelCellEditing();
        }
        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
            closeFrame();
        }
        else if(source == designSearchButton){
            BTrek.getDesignCode().showFrameSelect();
            BTrek.getDesignCode().selectDesign(designCodeTxt.getText());
        }
        else if(source == designCodeCB){
            try{
                //System.out.println("designCodeCB action taken");
                Object selectedItem = designCodeCB.getSelectedItem();
                if(selectedItem == null){
                    //System.out.println("clearing values");
                    designCodeCB.getEditor().setItem("");
                    designDescTxt.setText("");
                    customerTxt.setText("");
                    return; //quit the action if the selected item is null
                }
                psDesignInfoQuery.setString(1, selectedItem.toString());
                Vector designInfoValue = BTrek.getMasterDB().preQueryToVector(psDesignInfoQuery);
                
                if(designInfoValue != null){
                    //System.out.println(designInfoValue);
                    if(designInfoValue.size() == 1){
                        designDescTxt.setText(((Vector)designInfoValue.elementAt(0)).elementAt(0).toString());
                        customerTxt.setText(((Vector)designInfoValue.elementAt(0)).elementAt(1).toString());
                        return;
                    }
                }
                //otherwise clear the value
                //System.out.println("clearing values 2");
                designDescTxt.setText("");
                customerTxt.setText("");
                
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,"from designCodeCB action: "+ex, BTrek.getRBString("Message"), 1);
            }
        }
        else if(source == numMatButton){
            String emptyStr = "";
            if(emptyStr.equals(MOTxt.getText().trim())){
                String message = BTrek.getRBString("MOErrNoMONum");
                JOptionPane.showMessageDialog(null, message, BTrek.getRBString("Message"), 1);
                return;
            }
            if(newMM == null){
                newMM = new MOMaterial();
            }
            newMM.setData(MOTxt.getText(), MOMatDataVec);
            newMM.setParent(this);
            newMM.showFrame();
        }
        else if (source == numSubPartButton){
            String emptyStr = "";
            if(emptyStr.equals(MOTxt.getText().trim())){
                String message = BTrek.getRBString("MOErrNoMONum");
                JOptionPane.showMessageDialog(null, message, BTrek.getRBString("Message"), 1);
                return;
            }
            if(newMSub == null){
                newMSub = new MOSubPart();
            }
            newMSub.setData(MOTxt.getText(), MOMatDataVec, MOSubPartDataVec);
            newMSub.setParent(this);
            newMSub.showFrame();
        }
        else if (source == numSizeButton){
            String emptyStr = "";
            if(emptyStr.equals(MOTxt.getText().trim())){
                String message = BTrek.getRBString("MOErrNoMONum");
                JOptionPane.showMessageDialog(null, message, BTrek.getRBString("Message"), 1);
                return;
            }
            if(newMS == null){
                newMS = new MOSize();
            }
            newMS.setData(MOTxt.getText(), MOSizeDataVec);
            newMS.setParent(this);
            newMS.showFrame();
            newMS.restrictEditRow(EditableSizeIndex);
            //ColorSize newCS = new ColorSize();
        } else if (source == refreshColorButton){
            refreshColorCB();
        }
        else if (source == editButton){
            editAction();
        }
        else if (source == addRowButton){
            addRowAction();
        }
        else if (source == removeRowButton){
            removeRowAction();
        }
        else if (source == saveButton){
            //DebugLog("EditMO.java(SaveEditButton),EditData 0.1\n");
            //try {
               saveAction(); //original is comment fiza 171121
            //   updateAction(); //original not comment fiza 171121
              //  DebugLog("EditMO.java(SaveEditButton),EditData 1\n");   
            //} catch (SQLException ex) 
            //{
             //   DebugLog("EditMO.java(SaveEditButton),EditData 2\n");   
            //}
        } else if (source == printButton){
            PrintSMRT.printEditMO();
        }
    }
    
    //return the printing value of MO Info in vector
    public Vector getMOPrintInfo(){
        Vector moInfoVec = new Vector();
        //collect all the required information about MO and put into vector
        //MONo, MODate
        String MONo = BTrek.getRBString("MONo")+": "+MOTxt.getText()+"   "+
        BTrek.getRBString("Date")+": "+MODateDC.getDateString();
        //PO
        String PO = BTrek.getRBString("MOPO")+": "+POTxt.getText();
        //SALESORDER
        String SALESORDER = ("MOPO: " +salesorderTxt.getText());
        //MODetail title
        String MODetail = BTrek.getRBString("MODetails");
        //DesignCode / Desc
        String design = BTrek.getRBString("DDBDesignCodeL")+"/"+BTrek.getRBString("DDBDesc")+": "+designCodeTxt.getText()+" / "+designDescTxt.getText();
        //Customer
        String customer = BTrek.getRBString("MOCustomer")+": "+customerTxt.getText();
        //shipment date, destination, shipping mode
        String shipment = BTrek.getRBString("MOShipDate")+": "+shipDateDC.getDateString()+"    "+
        BTrek.getRBString("MOShipDest")+": "+shipDestTxt.getText();
        
        //shipMode
        String shipMode = BTrek.getRBString("MOShipMode")+": "+shipModeTxt.getText();
        
        //remark
        String remark = BTrek.getRBString("Remark")+": "+MORemarkTxt.getText();
        
        //table title
        String orderTableTitle = BTrek.getRBString("MOOrderQty");
        int sizeColCount =  MOSizeDataVec.size();
        
        int padSizeSmall = 9;
        int padSizeBig = 12;
        int padSizeBigger = 20;
        
        int rowCount = orderTable_size.getRowCount() - 1;
        int lastColorColIndex = orderTable_color.getColumnCount() - 1;
        
        String tableHeader1 = SMCUtility.stringPad("",padSizeBig, SMCUtility.CENTER) +
                SMCUtility.stringPad(BTrek.getRBString("CSDBSize"),
                (padSizeSmall * (sizeColCount+1)), SMCUtility.RIGHT);
        
        String tableHeader2 = SMCUtility.stringPad(BTrek.getRBString("CSDBColor"),padSizeBig, SMCUtility.CENTER);
        String tableSummary = SMCUtility.stringPad(orderTable_color.getValueAt(rowCount,lastColorColIndex).toString(),
                padSizeBig, SMCUtility.CENTER); //add color
        
        for(int i=0; i < sizeColCount; i++){
            tableHeader2 += SMCUtility.stringPad(((Vector)MOSizeDataVec.elementAt(i)).elementAt(1).toString(),
                    padSizeSmall, SMCUtility.RIGHT);
            
            tableSummary += SMCUtility.stringPad(orderTable_size.getValueAt(rowCount,i).toString(),
                    padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
            
        }
        tableHeader2 += SMCUtility.stringPad(BTrek.getRBString("MOTotalColor"),
                padSizeBigger, SMCUtility.RIGHT);
        
        tableSummary += SMCUtility.stringPad(orderTable_size.getValueAt(rowCount,(sizeColCount)).toString(),
                padSizeBigger, SMCUtility.RIGHT);
        
        moInfoVec.add(MONo);
        moInfoVec.add(PO);
        moInfoVec.add(SALESORDER);
        
        moInfoVec.add(MODetail);
        moInfoVec.add(design);
        moInfoVec.add(customer);
        moInfoVec.add(shipment);
        moInfoVec.add(shipMode);
        moInfoVec.add(remark);
        moInfoVec.add(orderTableTitle);
        moInfoVec.add(tableHeader1);
        moInfoVec.add(tableHeader2);
        moInfoVec.add(tableSummary);
        
        return moInfoVec;
    }
    
    //return the data in the table
    public Vector getTableData(){
        Vector orderVec = new Vector();
        
        int lastColorColIndex = orderTable_color.getColumnCount() - 1;
        int sizeColCount = orderTable_size.getColumnCount();
        int lastSizeColIndex = sizeColCount - 1;
        int rowCount = orderTable_size.getRowCount() - 1;
        int padSizeSmall = 9;
        int padSizeBig = 12;
        int padSizeBigger = 20;
        
        //combine the color and size table to show the order quantity for each combination
        for(int i=0; i < rowCount; i++){
            Vector newRow = new Vector();
            
            String dataString = SMCUtility.stringPad(orderTable_color.getValueAt(i,lastColorColIndex).toString(),
                    padSizeBig, SMCUtility.CENTER); //add color
            
            for(int j=0; j < sizeColCount; j++){
                if(j == lastSizeColIndex){
                    dataString += SMCUtility.stringPad(orderTable_size.getValueAt(i,j).toString(),
                            padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size
                } else{
                    dataString += SMCUtility.stringPad(orderTable_size.getValueAt(i,j).toString(),
                            padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                }
            }
            
            newRow.add(dataString);
            orderVec.add(newRow);
        }
        return orderVec;
    }
    
    public void closeFrame(){
        if(newMS != null){
            newMS.setVisible(false);}
        if(newMSub != null){
            newMSub.setVisible(false);}
        if(newMM != null){
            newMM.setVisible(false);}
        
        BTrek.removeContent((JPanel)MOPanel);
        BTrek.getOpenMO().showFrame(); //refresh OpenMO
        BTrek.addContent((JPanel)BTrek.getOpenMO());
        
        EditableColorIndex = 1; //reset the default to 1
    }
    
    public void tableChanged(TableModelEvent e) {
        // calculate the total order quantity on orderTable_size
        if(e.getSource() == orderTable_size.getModel()){
            //System.out.println("orderTable_size model called this event");
            int row = e.getFirstRow();
            int column = e.getColumn();
            
            //if the row & column is the last row or column,
            //ignore, to prevent recursive loop.
            if(row == (orderTable_size.getRowCount()-1) ||
                column == (orderTable_size.getColumnCount()-1)){
                return;
            }
            //catch any out of range cell activation in the table model
            if(row < 0 || row >= orderTable_size.getRowCount() ||
                    column < 0 || column >= orderTable_size.getColumnCount()){
                return;
            }
            int currentCellValue;
            int totalRowValue = 0;
            int totalColumnValue = 0;
            
            int totalColumn = orderTable_size.getColumnCount();
            int totalRow = orderTable_size.getRowCount();
            
            //first catch if the input is valid
            try{
                String currentStr = orderTable_size.getValueAt(row, column).toString();
                int originStrSize = currentStr.length();
                
                currentStr = currentStr.trim();
                
                //remove any excess space first and quit
                if(originStrSize != currentStr.length()){
                    orderTable_size.setValueAt(currentStr,row, column);
                    return;
                }
                if(!currentStr.equals("")){
                    currentCellValue = Integer.parseInt(currentStr);
                }
            } catch(NumberFormatException numErr){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrNumFormat"), BTrek.getRBString("Message"), 1);
                orderTable_size.setValueAt("", row, column);
                return;
            }
            try{
                //recalculate total row value
                String currentCellStr;
                for(int i=0; i < totalColumn-1; i++){
                    currentCellStr = orderTable_size.getValueAt(row, i).toString();
                    currentCellStr = currentCellStr.trim();
                    
                    if(currentCellStr.equals("")){
                        currentCellValue = 0;
                    } else{
                        currentCellValue = Integer.parseInt(currentCellStr);
                    }
                    totalRowValue += currentCellValue;
                }
                orderTable_size.setValueAt(new Integer(totalRowValue), row, totalColumn-1);
                TableColumn lastColumn = orderTable_size.getColumnModel().getColumn(totalColumn-1);
                lastColumn.setCellRenderer(new SizeTableCellRenderer());
                
                //recalculate total column value
                for(int j=0; j < totalRow-1; j++){
                    currentCellStr = orderTable_size.getValueAt(j, column).toString();
                    currentCellStr = currentCellStr.trim();
                    
                    if(currentCellStr.equals("")){
                        currentCellValue = 0;
                    } else{
                        currentCellValue = Integer.parseInt(currentCellStr);
                    }
                    totalColumnValue += currentCellValue;
                }
                orderTable_size.setValueAt(new Integer(totalColumnValue), totalRow-1, column);
                TableColumn lastRow = orderTable_size.getColumnModel().getColumn(column);
                lastRow.setCellRenderer(new SizeTableCellRenderer());
                
                int totalQnty = 0;
                //total order quantity
                for(int k=0; k < totalColumn-1; k++){
                    currentCellStr = orderTable_size.getValueAt(totalRow-1, k).toString();
                    currentCellStr = currentCellStr.trim();
                    
                    if(currentCellStr.equals("")){
                        currentCellValue = 0;
                    } else{
                        currentCellValue = Integer.parseInt(currentCellStr);
                    }
                    totalQnty += currentCellValue;
                }
                orderTable_size.setValueAt(new Integer(totalQnty),totalRow-1, totalColumn-1);
            } catch(NumberFormatException numErr){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrIntFormat"), BTrek.getRBString("Message"), 1);
            }
        }
        //check the color chosen is not repeated for the design color
        else if(e.getSource() == orderTable_color.getModel()){
            int row = e.getFirstRow();
            int column = e.getColumn();
            //ignore, if the check is not on the design column
            if(column != orderTable_color.getColumnCount()-1){
                return;
            }
            int totalRow = orderTable_color.getRowCount();
            int totalColumn = orderTable_color.getColumnCount();
            
            String chosenValue = orderTable_color.getValueAt(row,column).toString();
            String currentValue;
            
            chosenValue = chosenValue.trim();
            //ignore check if the entry is empty
            //Also to prevent recursive call, when the chosenValue is set to empty string
            //because of the duplicate entry
            if(chosenValue.equals("")){
                return;
            }
            for(int i=0; i < totalRow-1 ; i++){
                if(i!=row){
                    currentValue = orderTable_color.getValueAt(i,totalColumn-1).toString();
                    currentValue = currentValue.trim();
                    //ignore checking with empty fields
                    if(!currentValue.equals("")){
                        if(currentValue.equals(chosenValue)){
                            JOptionPane.showMessageDialog(null,BTrek.getRBString("MOErrColorUsed"), BTrek.getRBString("Message"), 1);
                            //clear the entry
                            orderTable_color.setValueAt("", row, column);
                        }
                    }
                }
            }
        }
    }
    /*******************************************
     * other private methods
     *******************************************/
    private void editAction(){
        emptyQtyVec.clear();
        
        //store the empty field
        for(int i = 0; i < (orderTable_size.getRowCount()-1); i++){
            for(int j = 0; j < (orderTable_size.getColumnCount()-1); j++){
                if(orderTable_size.getValueAt(i,j).toString().equals("") ||
                        orderTable_size.getValueAt(i,j).toString().equals("0")){ //found empty field
                    Point newPt = new Point(i,j);
                    emptyQtyVec.add(newPt);
                    //System.out.println("X*Y: "+newPt.getX()+"*"+newPt.getY());
                }
            }
        }
        if(shipDestCB.getSelectedIndex() == -1){
            //System.out.println("refreshShipDestCB in editAction");
            refreshShipDestCB();
            shipDestCB.setSelectedItem(shipDestTxt.getText());
        }
        if(shipModeCB.getSelectedIndex() == -1){
            //System.out.println("refreshShipModeCB in editAction");
            refreshShipModeCB();
            shipModeCB.setSelectedItem(shipModeTxt.getText());
        }
    
        try{
            psProdStatusQuery.setString(1, MOTxt.getText());
            statusVec = BTrek.getMasterDB().preQueryToVector(psProdStatusQuery);
            
            if(!statusVec.elementAt(0).toString().equals("NEW")){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("MOEditWarningMsg"), BTrek.getRBString("Message"), 1);
                //only the color & size can be edited
                boolean editable = true;
                editButton.setEnabled(!editable);
                refreshColorButton.setEnabled(editable);
                saveButton.setEnabled(editable);
                orderTable_size.setEnabled(editable);
                orderTable_color.setEnabled(editable);
                
                addRowButton.setEnabled(editable);
                removeRowButton.setEnabled(editable);
                numSizeButton.setEnabled(editable); //closeButton
                
                //disable edit at the color row
                ((MyTableModel)orderTable_color.getModel()).setEditableRowInterval(0,EditableColorIndex, true);
                
                //all related fields can be modified
                
            }
            setFormEditable(true);
            Connection connect;
            connect = DriverManager.getConnection("jdbc:sqlserver://localhost;databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
            //connect = DriverManager.getConnection("jdbc:sqlserver://localhost;databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");           
            Statement st1=connect.createStatement();
            ResultSet rs1;
            int i=0;
            int size=1;
            rs1=st1.executeQuery("select count(*) as TOTAL from MOQUANTITY where MONO='"+MOTxt.getText()+"'");
            while(rs1.next())
            {
                size=rs1.getInt("TOTAL");
            }
            clr=new String[size];
            rs1=st1.executeQuery("select distinct DESIGNCOLOR from MOQUANTITY where MONO='"+MOTxt.getText()+"'");
            while(rs1.next())
            {
                clr[i]=rs1.getString("DESIGNCOLOR");
                i++;
            }
            i=0;
            
            
            rs1=st1.executeQuery("select count(Distinct SIZES) as TOTAL from MOQUANTITY where MONO='"+MOTxt.getText()+"'");
            while(rs1.next())
            {
                size=rs1.getInt("TOTAL");
            }
            sizes=new String[size];
            rs1=st1.executeQuery("select distinct SIZES from MOQUANTITY where MONO='"+MOTxt.getText()+"'");
            while(rs1.next())
            {
                sizes[i]=rs1.getString("SIZES");
                i++;
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,"EditMO: editAction()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void addRowAction(){
        //add a row in the color table
        Vector newColorRow = new Vector();
        for(int i = 0; i < orderTable_color.getColumnCount(); i++){
            newColorRow.add("");
        }
        MyTableModel colorTM = (MyTableModel)orderTable_color.getModel();
        int addRowIndex = colorTM.getRowCount() - 1;
        colorTM.addRow(addRowIndex, newColorRow);
        //set the row editable
        colorTM.setCellEditable(addRowIndex,0,true);
        //add a row in the size table
        Vector newSizeRow = new Vector();
        for(int j = 0; j < orderTable_size.getColumnCount(); j++){
            newSizeRow.add("");
        }
        MyTableModel sizeTM = (MyTableModel)orderTable_size.getModel();
        sizeTM.addRow(sizeTM.getRowCount()-1, newSizeRow);
    }
    
    private void removeRowAction(){
        //remove a row in the color and size table util there is only 2 rows left
        // -- one row for the entry, and other other for total quantity summary
        if(orderTable_color.getRowCount() > (EditableColorIndex + 1)){
            MyTableModel colorTM = (MyTableModel)orderTable_color.getModel();
            colorTM.removeRow(colorTM.getRowCount()-2);
            //remove a row in the size table
            MyTableModel sizeTM = (MyTableModel)orderTable_size.getModel();
            sizeTM.removeRow(sizeTM.getRowCount()-2);
            calTotalOrderQtty();
        }
    }
    
    private void saveAction(){
        
        try{
            String confirmTxt = BTrek.getRBString("MOEditUpdMsg");
            String confirmTitle = BTrek.getRBString("UpdConfirmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;
            
            int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,optionType, msgType);

            if(selectedValue == 0){
                //check for valid entry before saving
                if(formInputValidation()){
                    //save in the MO table
                    //System.out.println("MO form validation: passed!");
                    String MONoValue = MOTxt.getText();
                    java.sql.Date MODateValue = new java.sql.Date(MODateDC.getDate().getTime());
                    String designCodeValue = designCodeCB.getEditor().getItem().toString();
                    String designDescValue = designDescTxt.getText() ;
                    java.sql.Date shipDateValue = new java.sql.Date(shipDateDC.getDate().getTime());
                    String shipDestValue = shipDestCB.getEditor().getItem().toString();
                    String PONoValue = POTxt.getText();
                    String salesorder = salesorderTxt.getText();
                    String customerValue = customerTxt.getText();
                    String shipModeValue = shipModeCB.getEditor().getItem().toString();
                    String MORemarkValue = MORemarkTxt.getText();
                    String blend = blendCB.getEditor().getItem().toString();
                    MONoValue = MONoValue.trim();
                    designCodeValue = designCodeValue.trim();
                    shipDestValue = shipDestValue.trim();
                    PONoValue = PONoValue.trim();
                    salesorder=salesorder.trim();
                    shipModeValue = shipModeValue.trim();
                    MORemarkValue = MORemarkValue.trim();
                   
                    //update modified data in MO table
                    if(statusVec.elementAt(0).toString().equals("NEW")){
                        psMOUpdQuery.setString(9,MONoValue); 
                        psMOUpdQuery.setString(1,designCodeValue);
                        psMOUpdQuery.setString(2,designDescValue);
                        psMOUpdQuery.setDate(3,shipDateValue);
                        psMOUpdQuery.setString(4,shipDestValue);
                        psMOUpdQuery.setString(5,shipModeValue);
                        psMOUpdQuery.setString(6,PONoValue);
                        psMOUpdQuery.setString(7,customerValue);
                        psMOUpdQuery.setString(8,MORemarkValue);
                        //psMOUpdQuery.setString(9,salesorder);//edit by fiza 171121
                
                        //if it cannot update (ie. due to duplicate entry),
                        //it will cause exception before deleting any old data
                        BTrek.getMasterDB().preQueryToUpdateDB(psMOUpdQuery);
                     }
                    //delete the old data
                   /* psMOMatDelQuery.setString(1,MONoValue);
                    psMOSubPartDelQuery.setString(1,MONoValue);
                    psMOSizeDelQuery.setString(1,MONoValue);
                    psMOColorDelQuery.setString(1,MONoValue);
                    psMOMatColorDelQuery.setString(1,MONoValue);*/
                    psMOQttyDelQuery.setString(1,MONoValue);
                 /*   psMOOpSeqDelQuery.setString(1,MONoValue);
                    BTrek.getMasterDB().preQueryToUpdateDB(psMOSizeDelQuery);
                    BTrek.getMasterDB().preQueryToUpdateDB(psMOColorDelQuery);*/
                    BTrek.getMasterDB().preQueryToUpdateDB(psMOQttyDelQuery);
                    //delete operation sequence as there is not Cutting Order and
                    //material and subpart can be modified
                    //System.out.println("Delete related old MO info done!");
                    //save data in MOMaterialPart table
                    Vector rowVec;
                    //System.out.println("Insert MO Material SubPart info done!");
                    //save data in MOSize table
//                    psMOSizeInsQuery.setString(1,MONoValue);
//                    for(int i=0; i < MOSizeDataVec.size(); i++){
//                        rowVec = (Vector)MOSizeDataVec.elementAt(i);
//                        psMOSizeInsQuery.setInt(2,Integer.parseInt(rowVec.elementAt(0).toString()));
//                        psMOSizeInsQuery.setString(3,rowVec.elementAt(1).toString());
//                        BTrek.getMasterDB().preQueryToUpdateDB(psMOSizeInsQuery);
//                    }
                    //System.out.println("Insert new MO Size info done!");
                    //save data in MOColor & MOMaterialColor table
//                    psMOColorInsQuery.setString(1,MONoValue);
//                    for(int i=0; i < (orderTable_color.getRowCount()-1); i++){
//                        rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
//                        //save data in MOColor table
//                        psMOColorInsQuery.setInt(2,(i+1));
//                        psMOColorInsQuery.setString(3,rowVec.elementAt(rowVec.size()-1).toString());
//                        BTrek.getMasterDB().preQueryToUpdateDB(psMOColorInsQuery);
//                    }
                    //System.out.println("Insert new MO color info done!");
                    //save order quantity data in moquantity table
                    Vector orderRowVec;
                    String orderValue;
                    psMOQttyInsQuery.setString(1,MONoValue);
                    for(int i=0; i < (orderTable_size.getRowCount()-1); i++){
                        //update DesignCode
                        rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                        
                        String colorr="";
                        String color = (rowVec.elementAt(rowVec.size()-1).toString());
//DebugLog("EditMO.java(saveAction()),color - " + color +", 1\n");
                         //Fiza comment on 250122
                        pscolor.setString(1, color);
                            try (ResultSet loginstatus = pscolor.executeQuery()) {
                            while(loginstatus.next()){
                                colorr=loginstatus.getString("COLOR");
                            } 
                            }
                    
                        psMOQttyInsQuery.setString(2,colorr);
//DebugLog("EditMO.java(saveAction()),colorr - " + colorr +", 1\n");
                        //Fiza comment on 250122 */
                        //update size and order qty
                        orderRowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                        for(int j=0; j < (orderTable_size.getColumnCount()-1); j++){
                            
                             
            String setidd="";
            String setsizee="";
            String art_sizee="";
            String articlee="";
            String dsnn="";
            String setid = ((Vector)MOSizeDataVec.elementAt(j)).elementAt(1).toString();
            String setsize = ((Vector)MOSizeDataVec.elementAt(j)).elementAt(2).toString();
            String art_size =((Vector)MOSizeDataVec.elementAt(j)).elementAt(3).toString();
            String article =  ((Vector)MOSizeDataVec.elementAt(j)).elementAt(4).toString();
            String dsn =  ((Vector)MOSizeDataVec.elementAt(j)).elementAt(6).toString();
            // String Setid = "select Description from SETDB where SETID  = '"+SETIDD+"';";
            
            pssetid.setString(1, setid);
                    try (ResultSet loginstatus = pssetid.executeQuery()) {
                        while(loginstatus.next()){
                            setidd=loginstatus.getString("SETID");
                            
                        }      
                    }
            
             pssetsize.setString(1, setsize);
                    try (ResultSet loginstatus1 = pssetsize.executeQuery()) {
                        while(loginstatus1.next()){
                            setsizee=loginstatus1.getString("SETSIZE");
                            
                        }      }
             
             psart_size.setString(1, art_size);
                    try (ResultSet loginstatus2 = psart_size.executeQuery()) {
                        while(loginstatus2.next()){
                            art_sizee=loginstatus2.getString("SIZES");
                            
                        }      }
             psarticle.setString(1, article);
                    try (ResultSet loginstatus3 = psarticle.executeQuery()) {
                        while(loginstatus3.next()){
                            articlee=loginstatus3.getString("DESIGNCODE");
                            
                        }      }
             
             psdsn.setString(1, dsn);
                    try (ResultSet loginstatus4 = psdsn.executeQuery()) {
                        while(loginstatus4.next()){
                            dsnn=loginstatus4.getString("DSNNAMEID");
                            
                        }      }
             
                            orderValue = orderRowVec.elementAt(j).toString();
                            orderValue = orderValue.trim();
                            if(orderValue.equals("")){
                                orderValue = "0";
                            }
                            psMOQttyInsQuery.setInt(4, i+1);
                            psMOQttyInsQuery.setString(3,orderTable_size.getColumnName(j));
                            psMOQttyInsQuery.setInt(5,Integer.parseInt(orderValue));
                            psMOQttyInsQuery.setString(6,setidd);
                            psMOQttyInsQuery.setString(7,setsizee);
                            psMOQttyInsQuery.setString(8,art_sizee);//edit by fiza 171121
                            psMOQttyInsQuery.setString(9,articlee); //designcode //edit by fiza 171121
                            psMOQttyInsQuery.setString(10,((Vector)MOSizeDataVec.elementAt(j)).elementAt(5).toString()); //designcode
                            psMOQttyInsQuery.setString(11,dsnn);
                            psMOQttyInsQuery.setString(12,((Vector)MOSizeDataVec.elementAt(j)).elementAt(7).toString());
                            psMOQttyInsQuery.setString(13,((Vector)MOSizeDataVec.elementAt(j)).elementAt(8).toString());
                            psMOQttyInsQuery.setString(14,((Vector)MOSizeDataVec.elementAt(j)).elementAt(9).toString()); 
                            psMOQttyInsQuery.setString(15,((Vector)MOSizeDataVec.elementAt(j)).elementAt(10).toString());
                            psMOQttyInsQuery.setString(16,((Vector)MOSizeDataVec.elementAt(j)).elementAt(11).toString());
                             
                            BTrek.getMasterDB().preQueryToUpdateDB(psMOQttyInsQuery);																						   
                            
                            int RGBValue=0;
                            psdesigncolor_table.setString(1, rowVec.elementAt(rowVec.size()-1).toString());
                            ResultSet psrgb_order = psdesigncolor_table.executeQuery();
                            while(psrgb_order.next()){
                                RGBValue =Integer.parseInt(psrgb_order.getString("RGB"));
                           }psrgb_order.close();
                            
                            psfindDesignDescQuery.setString(1,articlee);
                            Vector designDescVec = BTrek.getMasterDB().preQueryToVector(psfindDesignDescQuery);
//                            if(designDescVec.size() > 0){
//                                    designDescTxt.setText(designDescVec.elementAt(0).toString());
//                            }
                         
                            String CombineSize=(setidd)+(setsizee)+(art_sizee)+(articlee)+(dsnn);
                            String PIDValue=MONoValue+colorr+CombineSize;
                           // DebugLog("EditMO.java(saveAction()),PIDValue - " + PIDValue +", 1\n");
                            String getMono="";
                            psselMono.setString(1, MONoValue);
                            psselMono.setString(2, CombineSize);
                            psselMono.setString(3, colorr);
                            ResultSet psselmon = psselMono.executeQuery();
                            while(psselmon.next()){
                                getMono=psselmon.getString("MONO");
                            }psselmon.close();

                            if(getMono==""){
 
                            //DebugLog("EditMO.java(saveAction()), 7\n");          
                                 if(!orderValue.equals("0")){
                            //DebugLog("EditMO.java(saveAction()),PIDValue - " + PIDValue +", 8\n");
                                psprodinsetQuery.setString(1, MONoValue);
                                psprodinsetQuery.setString(2,articlee);//designcode
                                psprodinsetQuery.setString(3,designDescVec.elementAt(0).toString());
                                psprodinsetQuery.setString(4, colorr);//color
                                psprodinsetQuery.setInt(5,RGBValue);
                                psprodinsetQuery.setString(6,CombineSize);//size
                                psprodinsetQuery.setInt(7,Integer.parseInt(orderValue));
                                psprodinsetQuery.setString(8, PIDValue);
                                psprodinsetQuery.setString(9, setidd);//setID
                                psprodinsetQuery.setString(10,setsizee);//SetSize
                                psprodinsetQuery.setString(11,art_sizee);//ArtSize
                                psprodinsetQuery.setString(12,dsnn);//ArtSize
                                
                                BTrek.getMasterDB().preQueryToUpdateDB(psprodinsetQuery);
                                }                           
                            }
                            else{
                            //DebugLog("EditMO.java(saveAction()),PIDValue - " + PIDValue +", 9\n");
                                //Hanafi 24//2/2022
                                //update ORDERQTTY in BKPRODUCTION table
                                //DebugLog("EditMO.java(saveAction()),orderValue - " + Integer.parseInt(orderValue) +", 1\n");
                                //DebugLog("EditMO.java(saveAction()),PIDValue - " + PIDValue +", 2\n");

                                psupdBKPRODUCTION.setInt(1,Integer.parseInt(orderValue));
                                psupdBKPRODUCTION.setString(2, PIDValue);
                                BTrek.getMasterDB().preQueryToUpdateDB(psupdBKPRODUCTION);
                                //DebugLog("EditMO.java(saveAction()), 3\n");
                            }
                         }
                    }	
                    //System.out.println("Insert new MO order Quantity info done!");
                    insertShipDestNMode(shipDestValue,shipModeValue);
                    designCodeTxt.setText(designCodeValue);
                    shipDestTxt.setText(shipDestValue);
                    shipModeTxt.setText(shipModeValue);
                    //add to production if the MO has already added to production
                    if(statusVec.elementAt(0).toString().equals("PROD")){
                        AddToNewProd();
                    }
                    setFormEditable(false);
                    //refresh the OpenMO table
                    BTrek.getOpenMO().createMOTable();
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void AddToNewProd(){
        try{
            //System.out.println("Inside AddNewProd");
            GregorianCalendar curDate = new GregorianCalendar();
            psAddProdQuery.setString(2, MOTxt.getText()); // MONo
            psAddProdQuery.setDate(5, new java.sql.Date(curDate.getTimeInMillis())); // Today Date
            //psAddProdQuery.setString(6, designCodeTxt.getText()); // DesignCode
            
            int colorStartIndex = EditableColorIndex;
            int colorEndIndex = orderTable_color.getRowCount() - 1;
            int sizeStartIndex = EditableSizeIndex;
            int sizeEndIndex = orderTable_size.getColumnCount() - 1;
            
            //new color or size
            for(int i=0; i < colorEndIndex; i++){
                for(int j=0; j < sizeEndIndex; j++){
                     String setidd="";
            String setsizee="";
            String art_sizee="";
            String articlee="";
            String dsnn="";
            
            
            String setid = ((Vector)MOSizeDataVec.elementAt(j)).elementAt(1).toString();
            String setsize = ((Vector)MOSizeDataVec.elementAt(j)).elementAt(2).toString();
            String art_size =((Vector)MOSizeDataVec.elementAt(j)).elementAt(3).toString();
            String article =  ((Vector)MOSizeDataVec.elementAt(j)).elementAt(4).toString();
            String dsn =  ((Vector)MOSizeDataVec.elementAt(j)).elementAt(6).toString();
            // String Setid = "select Description from SETDB where SETID  = '"+SETIDD+"';";
            
            pssetid.setString(1, setid);
                    try (ResultSet loginstatus = pssetid.executeQuery()) {
                        while(loginstatus.next()){
                            setidd=loginstatus.getString("SETID");
                            
                        }      }
             
            
             pssetsize.setString(1, setsize);
                    try (ResultSet loginstatus1 = pssetsize.executeQuery()) {
                        while(loginstatus1.next()){
                            setsizee=loginstatus1.getString("SETSIZE");
                            
                        }      }
             
             psart_size.setString(1, art_size);
                    try (ResultSet loginstatus2 = psart_size.executeQuery()) {
                        while(loginstatus2.next()){
                            art_sizee=loginstatus2.getString("SIZES");
                            
                        }      }
             psarticle.setString(1, article);
                    try (ResultSet loginstatus3 = psarticle.executeQuery()) {
                        while(loginstatus3.next()){
                            articlee=loginstatus3.getString("DESIGNCODE");
                            
                        }      }
            psdsn.setString(1, dsn);
                    try (ResultSet loginstatus4 = psdsn.executeQuery()) {
                        while(loginstatus4.next()){
                            dsnn=loginstatus4.getString("DSNNAMEID");
                            
                        }      }
                    String colorr="";
                    String color = orderTable_color.getValueAt(i,0).toString();
            pscolor.setString(1, color);
                    try (ResultSet loginstatus = pscolor.executeQuery()) {
                        while(loginstatus.next()){
                            colorr=loginstatus.getString("COLOR");
                            
                        }      }
                    
                   //only add if color index or size index is greater than original range
                   //if((i >= colorStartIndex) || (j >= sizeStartIndex)){
                   //check if the quantity is not zero
                    
                        String orderValue = orderTable_size.getValueAt(i,j).toString();
                        orderValue = orderValue.trim();
                        if(orderValue.equals("")){
                            orderValue = "0";
                        }
                        if(!orderValue.equals("0")){
                            
                            
                            String colorValue = colorr;
                            String sizeValue = (setidd)+(setsizee)+(art_sizee)+(articlee)+(dsnn);
                            String PIDValue = MOTxt.getText() + colorValue + sizeValue;
                            //System.out.println("PID = "+PIDValue);
                            psAddProdQuery.setString(1, PIDValue); // PID
                            psAddProdQuery.setString(3, colorValue); // DesignColor
                            psAddProdQuery.setString(4, sizeValue); // Size
                            psAddProdQuery.setString(6, articlee); // DesignCode
                            psAddProdQuery.setString(7, setidd);
                            psAddProdQuery.setString(8, setsizee);
                            psAddProdQuery.setString(9, art_sizee);
                            psAddProdQuery.setString(10, dsnn);
                           
                             
                            psselProdid_prod.setString(1, PIDValue);
                            Vector prodVec = BTrek.getMasterDB().preQueryToVector(psselProdid_prod);
                            if(prodVec.isEmpty())																										
			BTrek.getMasterDB().preQueryToUpdateDB(psAddProdQuery);
                        }
                    
                }
            }
            //System.out.println("Non-Empty Qty - Add new production");
            //empty field check
            for(int i=0; i < emptyQtyVec.size(); i++){
                Point curPt = (Point)emptyQtyVec.elementAt(i);
                int x = (int)curPt.getX();
                int y = (int)curPt.getY();
                //System.out.println("LOC: "+x+":"+y);
                //check if the quantity is not zero
                
                
            String colorr="";
            String color = orderTable_color.getValueAt(x,0).toString();
            pscolor.setString(1, color);
                    try (ResultSet loginstatus = pscolor.executeQuery()) {
                        while(loginstatus.next()){
                            colorr=loginstatus.getString("COLOR");
                            
                        }      }
                    
            String setidd="";
            String setsizee="";
            String art_sizee="";
            String articlee="";
            String dsnn="";
             
            String setid = ((Vector)MOSizeDataVec.elementAt(y)).elementAt(1).toString();
            String setsize = ((Vector)MOSizeDataVec.elementAt(y)).elementAt(2).toString();
            String art_size =((Vector)MOSizeDataVec.elementAt(y)).elementAt(3).toString();
            String article =  ((Vector)MOSizeDataVec.elementAt(y)).elementAt(4).toString();
            String dsn =  ((Vector)MOSizeDataVec.elementAt(y)).elementAt(6).toString();
            // String Setid = "select Description from SETDB where SETID  = '"+SETIDD+"';";
            
            pssetid.setString(1, setid);
                    try (ResultSet loginstatus = pssetid.executeQuery()) {
                        while(loginstatus.next()){
                            setidd=loginstatus.getString("SETID");
                            
                        }      }
             
            
             pssetsize.setString(1, setsize);
                    try (ResultSet loginstatus1 = pssetsize.executeQuery()) {
                        while(loginstatus1.next()){
                            setsizee=loginstatus1.getString("SETSIZE");
                            
                        }      }
             
             psart_size.setString(1, art_size);
                    try (ResultSet loginstatus2 = psart_size.executeQuery()) {
                        while(loginstatus2.next()){
                            art_sizee=loginstatus2.getString("SIZES");
                            
                        }      }
             psarticle.setString(1, article);
                    try (ResultSet loginstatus3 = psarticle.executeQuery()) {
                        while(loginstatus3.next()){
                            articlee=loginstatus3.getString("DESIGNCODE");
                            
                        }      } 
                    
            psdsn.setString(1, dsn);
                    try (ResultSet loginstatus4 = psdsn.executeQuery()) {
                        while(loginstatus4.next()){
                            dsnn=loginstatus4.getString("DSNNAMEID");
                            
                        }      }
                    
                String orderValue = orderTable_size.getValueAt(x,y).toString();
                orderValue = orderValue.trim();
                if(orderValue.equals("")){
                    orderValue = "0";
                }
                if(!orderValue.equals("0")){
                    String colorValue =  colorr;
                    String sizeValue = ((setidd)+(setsizee)+(art_sizee)+(articlee)+(dsnn));
                    String PIDValue = MOTxt.getText() + colorValue + sizeValue;
                    psAddProdQuery.setString(1, PIDValue); // PID
                    psAddProdQuery.setString(3, colorValue); // DesignColor
                    psAddProdQuery.setString(4, sizeValue); 
                  
                    psselProdid_prod.setString(1, PIDValue);
                    Vector prodVec = BTrek.getMasterDB().preQueryToVector(psselProdid_prod);
                    if(prodVec.isEmpty())															 
                    BTrek.getMasterDB().preQueryToUpdateDB(psAddProdQuery);
                }
            }
            emptyQtyVec.clear();
        } catch (Exception ex){
          JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void insertShipDestNMode(String shipDest, String shipMode) throws SQLException{
        if( (shipDestCB.getSelectedIndex() == -1) &&
               (!shipDest.equals("")) ){
            try{
                //insert new shipDest
                psShipDestInsQuery.setString(1, shipDest);
                BTrek.getMasterDB().preQueryToUpdateDB(psShipDestInsQuery);
                //System.out.println("Insert new shipDest: "+shipDest+" successful.");
            } catch (SQLException sqle){
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            }
        }
        if( (shipModeCB.getSelectedIndex() == -1) &&
               (!shipMode.equals("")) ){
            try {
                psShipModeInsQuery.setString(1, shipMode);
            } catch (SQLException ex) {
                Logger.getLogger(EditMO.class.getName()).log(Level.SEVERE, null, ex);
            }
            BTrek.getMasterDB().preQueryToUpdateDB(psShipModeInsQuery);
        }
    }
    
    private void setFormEditable(boolean editable){
        CellConstraints cc = new CellConstraints();
        
        MODetailFormBuilder.getPanel().updateUI();
        MOPanel.updateUI();
        
        if(!editable){
            //MODetailFormBuilder.add(designCodeCB, cc.xy(3,1));
            MODetailFormBuilder.add(shipDestCB, cc.xy(9,1));
            MODetailFormBuilder.add(shipModeCB, cc.xy(13,1));
        } else{
            //MODetailFormBuilder.add(designCodeTxt, cc.xy(3,1));
            MODetailFormBuilder.add(shipDestTxt, cc.xy(9,1));
            MODetailFormBuilder.add(shipModeTxt, cc.xy(13,1));
        }
        
        POTxt.setEditable(editable);
        salesorderTxt.setEditable(editable);
        shipDateDC.setEditable(editable);
        MORemarkTxt.setEditable(editable);
        
        designSearchButton.setEnabled(editable);
        numSubPartButton.setEnabled(editable);
        numSizeButton.setEnabled(editable);
        orderTable_color.setEnabled(editable);
        orderTable_size.setEnabled(editable);
        
        addRowButton.setEnabled(editable);
        removeRowButton.setEnabled(editable);
        refreshColorButton.setEnabled(editable);
        saveButton.setEnabled(editable);
        
        editButton.setEnabled(!editable);
    }
    
    private boolean formInputValidation(){
        //check for empty MONO
        String MONoValue = MOTxt.getText();
        java.util.Date MODateValue = MODateDC.getDate();
        int designSelectedIndex = designCodeCB.getSelectedIndex();
        java.util.Date shipDateValue = shipDateDC.getDate();
        String shipDestValue = (String)(shipDestCB.getEditor()).getItem();
        String numSizeValue = numSizeTxt.getText();
        
        MONoValue = MONoValue.trim();
        shipDestValue = shipDestValue.trim();
        
        if(MONoValue.equals("")){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrNoMONum"), BTrek.getRBString("Message"), 1);
            return false;
        } else if(MODateValue == null){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrNoMODate"), BTrek.getRBString("Message"), 1);
            return false;
      //  } else if(designSelectedIndex == -1){
      //      JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrInvalidDesign"), BTrek.getRBString("Message"), 1);
      //      return false;
        } else if(shipDateValue == null){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrShipDate"), BTrek.getRBString("Message"), 1);
            return false;
        } else if(shipDestValue.equals("")){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrShipDest"), BTrek.getRBString("Message"), 1);
            return false;
        } else if(numSizeValue.equals("0")){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrNoSize"), BTrek.getRBString("Message"), 1);
            return false;
        }
        //check for the valid order entry in the color
        String colorEntry;
        for(int i=0; i < orderTable_color.getRowCount()-1; i++){
            for(int j=0; j < orderTable_color.getColumnCount(); j++){
                colorEntry = orderTable_color.getValueAt(i,j).toString();
                if(colorEntry.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("MOErrIncompColorEntry"), BTrek.getRBString("Message"), 1);
                    return false;
                }
            }
        }
        //check for any empty entry in the order quantity
        //there should not be any empty row or column unfilled or all zero values
        String sizeEntry;
        int lastRowIndex = orderTable_size.getRowCount()-1;
        int lastColIndex = orderTable_size.getColumnCount()-1;
        for(int i=0; i < lastRowIndex; i++){
            sizeEntry = orderTable_size.getValueAt(i,lastColIndex).toString();
            if(sizeEntry.equals("") || sizeEntry.equals("0")){
                JOptionPane.showMessageDialog(null,
                BTrek.getRBString("MOErrIncompOrderRow")+" "+(i+1)+".", BTrek.getRBString("Message"), 1);
                return false;
            }
        }
        for(int j=0; j < lastColIndex; j++){
            sizeEntry = orderTable_size.getValueAt(lastRowIndex,j).toString();
            if(sizeEntry.equals("") || sizeEntry.equals("0")){
                JOptionPane.showMessageDialog(null,
                BTrek.getRBString("MOErrIncompOrderCol")+" "+(j+1)+".", BTrek.getRBString("Message"), 1);
                return false;
            }
        }
        return true;
    }
    
    // call to recalc total column values only
    // when adding or removing row (where total row values are not affected)
    private void calTotalOrderQtty(){
        calTotalOrderQtty(false);
    }
    
    private void calTotalOrderQtty(boolean reCalcRowTotal){
        int currentCellValue;
        String currentCellStr;
        int totalColumnValue = 0;
        int totalRowValue = 0;
        
        int totalColumn = orderTable_size.getColumnCount();
        int totalRow = orderTable_size.getRowCount();
        
        try{
            //recalculate total value in each row
            if(reCalcRowTotal){
                for(int i=0; i < totalRow-1; i++){
                    totalRowValue = 0;
                    for(int j=0; j < totalColumn-1; j++){
                        currentCellStr = orderTable_size.getValueAt(i, j).toString();
                        currentCellStr = currentCellStr.trim();
                        
                        if(currentCellStr.equals("")){
                            currentCellValue = 0;
                        } else{
                            currentCellValue = Integer.parseInt(currentCellStr);
                        }
                        totalRowValue += currentCellValue;
                    }
                    orderTable_size.setValueAt(new Integer(totalRowValue), i, totalColumn-1);
                }
            }
            //recalculate total value in each column
            for(int j=0; j < totalColumn; j++){
                totalColumnValue = 0;
                for(int i=0; i < totalRow-1; i++){
                    currentCellStr = orderTable_size.getValueAt(i, j).toString();
                    currentCellStr = currentCellStr.trim();
                    
                    if(currentCellStr.equals("")){
                        currentCellValue = 0;
                    } else{
                        currentCellValue = Integer.parseInt(currentCellStr);
                    }
                    totalColumnValue += currentCellValue;
                }
                orderTable_size.setValueAt(new Integer(totalColumnValue), totalRow-1, j);
            }
        } catch(NumberFormatException numErr){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrNumFormat"), BTrek.getRBString("Message"), 1);
        }
    }
    /*******************************************
     * refresh ComboBox
     *******************************************/
    private void refreshColorCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            resultVec = BTrek.getMasterDB().preQueryToVector(psColorQuery);
            resultModel = new DefaultComboBoxModel(resultVec);
            colorCB.setModel(resultModel);
            //colorCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public void refreshDesignCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            resultVec = BTrek.getMasterDB().preQueryToVector(psDesignCodeQuery);
            resultModel = new DefaultComboBoxModel(resultVec);
            designCodeCB.setModel(resultModel);
            designCodeCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public void refreshCustomerCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh Customer CB
            resultVec = BTrek.getMasterDB().preQueryToVector(psCusQuery);
            resultModel = new DefaultComboBoxModel(resultVec);
            customerCB.setModel(resultModel);
            customerCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public void refreshShipDestCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh ShipDest CB
            resultVec = BTrek.getMasterDB().preQueryToVector(psShipDestQuery);
            resultModel = new DefaultComboBoxModel(resultVec);
            shipDestCB.setModel(resultModel);
            shipDestCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
  
    public void refreshShipModeCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh ShipMode CB
            resultVec = BTrek.getMasterDB().preQueryToVector(psShipModeQuery);
            resultModel = new DefaultComboBoxModel(resultVec);
            shipModeCB.setModel(resultModel);
            shipModeCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public void refreshAllCombo(){
        refreshColorCB();
        refreshDesignCB();
        refreshShipDestCB();
        refreshShipModeCB();
    }
    
    private void refreshField(){
        MOTxt.setText("");
        POTxt.setText("");
        salesorderTxt.setText("");
        designDescTxt.setText("");
        MORemarkTxt.setText("");
        numMatTxt.setText("1");
        numSizeTxt.setText("0");
        
        MODateDC.clearSelection();
        shipDateDC.clearSelection();
    }
    private void DebugLog(String strMsg) { //added by fiza 161121
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.

        try {
            FileWriter fw = null; 
            BufferedWriter bw = null; 
            PrintWriter pw = null;
 
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");  
            LocalDateTime now = LocalDateTime.now();
            String strDate = dtf.format(now);
            
            DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");
            String strDateTime = dtf2.format(now);
                        
            // System.out.println(dtf.format(now));
            String strAppDir = System.getProperty("user.dir"); //application directory
            String strFileName = "DebugLog_" + strDate + ".txt";
            //String strDir = strAppDir + "/" + strFileName;
            String strDir = "D:\\" + strFileName;
            Path path = Paths.get(strDir);

            strMsg = strDateTime + "    " + strMsg;
            
            if (Files.notExists(path)) {
                // file is not exist
                fw = new FileWriter(strDir);
                fw.write(strMsg);
                fw.close();
            }
            else{
                fw = new FileWriter(strDir, true); 
                bw = new BufferedWriter(fw); 
                bw.write(strMsg);
                bw.close();

            }
            //System.out.println("Successfully wrote to the file.");
            } 
        catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }

    } //added by fiza 161121
    
    public void refreshMaterialPart(){
        numMatTxt.setText(Integer.toString(MOMatDataVec.size()));
        //refresh the MOColorOrderTable
        createMOColorTable();
        readjustSubPart();
        createMOSubPartTable();
    }
    
    public void refreshSize(){
        String sizeValue = ((Vector)MOSizeDataVec.elementAt(0)).elementAt(1).toString();
        sizeValue = sizeValue.trim();
        
        if(MOSizeDataVec.size() == 1 && sizeValue.equals("")){
            numSizeTxt.setText("0");
        } else{
            numSizeTxt.setText(Integer.toString(MOSizeDataVec.size()));
        }
        //refresh the MOSizeOrderTable
        createMOSizeTable();
    }
    /********************
     * retriving order value function
     ********************/
    
    private void retriveOrder(String MONoValue){
        //reset to default values and refresh tables
        setMOMatDataToDefault();
        setMOSizeDataToDefault();
        try{
            //retrive the material parts, subparts and sizes info
           // psMOMatSelQuery.setString(1,MONoValue);
 
            Vector grpsize =new Vector();
            psMOSizeSelQuery.setString(1,MONoValue);

           // MOMatDataVec = BTrek.getMasterDB().preQueryToVector(psMOMatSelQuery);
           grpsize = BTrek.getMasterDB().preQueryToVector(psMOSizeSelQuery);

            MOSizeDataVec.clear();

            for(int i=0; i < grpsize.size();i++){
                Vector MOsizeRowVector=new Vector();
                MOsizeRowVector.add(i+1); 
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(0).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(1).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(2).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(3).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(4).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(5).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(6).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(7).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(8).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(9).toString());
                MOsizeRowVector.add(((Vector)grpsize.elementAt(i)).elementAt(10).toString());
                MOSizeDataVec.add(MOsizeRowVector); 
            }

            MOSubPartDataVec.clear();
            Vector subpartRow;
//            for(int i=0; i < MOMatDataVec.size(); i++){
//                psMOSubPartSelQuery.setString(1,MONoValue);
//                psMOSubPartSelQuery.setInt(2,i+1);
//                subpartRow = BTrek.getMasterDB().preQueryToVector(psMOSubPartSelQuery);
//                MOSubPartDataVec.add(subpartRow);
//            }
//            refreshMaterialPart();
            refreshSize();
            //retrive the color info
            psMOColorSelQuery.setString(1,MONoValue);
            Vector designColorSeqVec = BTrek.getMasterDB().preQueryToVector(psMOColorSelQuery);
            String designColor;
            Vector newColorRow ;
            MyTableModel colorTM = (MyTableModel)orderTable_color.getModel();
        //    boolean defaultMatPartFlag = false;
            
            // if the material part is the default (single column)
            // => no need to find other materialpart color
//            if( (MOMatDataVec.size() == 1) &&
//                (((Vector)MOMatDataVec.elementAt(0)).elementAt(1).toString().equals(BTrek.getRBString("MODefault")) )){
//                defaultMatPartFlag = true;
//            }
             
            for(int i=0; i < designColorSeqVec.size(); i++){
                designColor = designColorSeqVec.elementAt(i).toString(); 
                //if(defaultMatPartFlag){
                    newColorRow = new Vector();
                    newColorRow.add(designColor);
              //  } else{
//                    psMOMatColorSelQuery.setString(1,MONoValue);
//                    psMOMatColorSelQuery.setString(2,designColor);
//                    newColorRow = BTrek.getMasterDB().preQueryToVector(psMOMatColorSelQuery);
//                    newColorRow.add(designColor);
               // }
                colorTM.addRow(colorTM.getRowCount()-1, newColorRow);
            }
            colorTM.removeRow(0); //remove the first emptyRow
            //retrive the size order info
            Vector newSizeRow;
            MyTableModel sizeTM = (MyTableModel)orderTable_size.getModel();
            String orderAmt;
            for(int i=0; i < designColorSeqVec.size(); i++){
                designColor = designColorSeqVec.elementAt(i).toString();
                psMOQttySelQuery.setString(1,MONoValue);
                psMOQttySelQuery.setString(2,designColor);
                // //retrive as an Integer class -- need to convert to String to prevent CellRenderer problem
                newSizeRow = BTrek.getMasterDB().preQueryToVector(psMOQttySelQuery);
                for(int k=0; k < newSizeRow.size(); k++){
                    orderAmt = newSizeRow.elementAt(k).toString();
                    newSizeRow.setElementAt(orderAmt,k);
                }
                newSizeRow.add(""); //add the empty column for total value
                sizeTM.addRow(sizeTM.getRowCount()-1, newSizeRow);
            }
            sizeTM.removeRow(0); //remove the first emptyRow
            calTotalOrderQtty(true);
            //recreate table to refresh it.
            createMOColorTable();
            createMOSizeTable();
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
 
    /**********************************
     * OTHER PUBLIC FUNCTION
     **********************************/
    
    public void setMOInfo(Vector MOInfo){
        //order of info
        //MODate, MONo, DesignCode, DesignDesc,
        //ShipDate, ShipDestination, ShipMode, PO, Customer, Remark
        //refresh all combo boxes from the database
        refreshAllCombo();
        refreshField();
        if(MOInfo != null){
            if(MOInfo.size() == 9){
                MODateDC.setDate((java.util.Date)MOInfo.elementAt(0));
                MOTxt.setText((String)MOInfo.elementAt(1));
                //designCodeCB.setSelectedItem(MOInfo.elementAt(2));
               // designCodeTxt.setText((String)MOInfo.elementAt(2));
               // designDescTxt.setText((String)MOInfo.elementAt(3));
                shipDateDC.setDate((java.util.Date)MOInfo.elementAt(2));
                shipDestCB.setSelectedItem(MOInfo.elementAt(3));
                shipDestTxt.setText((String)MOInfo.elementAt(3));
                shipModeCB.setSelectedItem(MOInfo.elementAt(4));
                shipModeTxt.setText((String)MOInfo.elementAt(4));
                POTxt.setText((String)MOInfo.elementAt(5));
                salesorderTxt.setText((String)MOInfo.elementAt(6));
                MORemarkTxt.setText((String)MOInfo.elementAt(7));

            } else{  
                JOptionPane.showMessageDialog(null, BTrek.getRBString("errMOInfo")+
                        MOInfo.size()+" instead of 10", BTrek.getRBString("Message"), 1);
            }
            //retrive the order quantity info
            retriveOrder(MOTxt.getText());
            EditableSizeIndex = orderTable_size.getColumnCount() - 1;
            EditableColorIndex = orderTable_color.getRowCount() - 1;
        }
    }
    
    public void showFrame(){
        //disable form
        setFormEditable(false);
    }
    
    public void setDesignInfo(String DesignCode){
        designCodeCB.setSelectedItem(DesignCode);
    }
    
    public void readjustSubPart(){
        // check for the MOMatDataVec Size,
        // and increase or decrease MOSubPartDataVec accordingly
        int MatDataSize = MOMatDataVec.size();
        int SubPartDataSize = MOSubPartDataVec.size();
        int diffSize;
        
        if(MatDataSize < SubPartDataSize){
            diffSize = SubPartDataSize - MatDataSize;
            //remove the excess MOSubPartDataVec
            for(int i=0; i < diffSize; i++){
                MOSubPartDataVec.removeElementAt(SubPartDataSize-(1+i));
            }
        } else if(MatDataSize > SubPartDataSize){
            diffSize = MatDataSize - SubPartDataSize;
            //add new entry in MOSubPartDataVec
            Vector newRow;
            for(int i=0; i < diffSize; i++){
                newRow = new Vector();
                newRow.add(BTrek.getRBString("MODefault"));
                MOSubPartDataVec.add(newRow);
            }
        }
    }
   public void updateAction() throws SQLException
    {  
        String confirmTxt = BTrek.getRBString("MOEditUpdMsg");
        String confirmTitle = BTrek.getRBString("UpdConfirmTitle");
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;   
        int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,optionType, msgType);
        if(selectedValue == 0)
            //DebugLog("EditMO.java(UpdateAction),UpdateData 1\n");
        {
            //check for valid entry before saving
            //if(formInputValidation()) //original was commented
            //{ //original was commented
                //save in the MO table
                //System.out.println("MO form validation: passed!");
                            
                String MONoValue = MOTxt.getText();
                java.sql.Date MODateValue = new java.sql.Date(MODateDC.getDate().getTime());
                String designCodeValue = designCodeCB.getEditor().getItem().toString();
                String designDescValue = designDescTxt.getText() ;
                java.sql.Date shipDateValue = new java.sql.Date(shipDateDC.getDate().getTime());
                String shipDestValue = shipDestCB.getEditor().getItem().toString();
                String PONoValue = POTxt.getText();
                String salesorder = salesorderTxt.getText();
                String customerValue = customerTxt.getText();
                String shipModeValue = shipModeCB.getEditor().getItem().toString();
                String MORemarkValue = MORemarkTxt.getText();
                String blend = blendCB.getEditor().getItem().toString();
                MONoValue = MONoValue.trim();
                designCodeValue = designCodeValue.trim();
                shipDestValue = shipDestValue.trim();
                PONoValue = PONoValue.trim();
                salesorder=salesorder.trim();
                shipModeValue = shipModeValue.trim();
                MORemarkValue = MORemarkValue.trim();
                //update modified data in MO table
                if(statusVec.elementAt(0).toString().equals("NEW"))
                    //DebugLog("EditMO.java(UpdateAction),UpdateData 2\n");
                {
                    psMOUpdQuery.setString(9,MONoValue);
                    psMOUpdQuery.setString(1,designCodeValue);
                    psMOUpdQuery.setString(2,designDescValue);
                    psMOUpdQuery.setDate(3,shipDateValue);
                    psMOUpdQuery.setString(4,shipDestValue);
                    psMOUpdQuery.setString(5,shipModeValue);
                    psMOUpdQuery.setString(6,PONoValue);
                    psMOUpdQuery.setString(7,customerValue);
                    psMOUpdQuery.setString(8,MORemarkValue);
                    psMOUpdQuery.setString(9,salesorder); //commented by fiza 061221
                    //if it cannot update (ie. due to duplicate entry),
                    //it will cause exception before deleting any old data
                    BTrek.getMasterDB().preQueryToUpdateDB(psMOUpdQuery);
                    //DebugLog("EditMO.java(UpdateAction),UpdateData 3\n");
                }
                Vector rowVec;
                Vector orderRowVec;
                String orderValue;
                Connection connect;
                String PRODID="";
                String PRODID1="";        
                String size="";
                int RGB=0;
                Date worktime = null;
                int flag=0;        
                connect = DriverManager.getConnection("jdbc:sqlserver://localhost;databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");  
                try 
                {
                    //connect = DriverManager.getConnection("jdbc:sqlserver://localhost;databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");           
                    Statement st1=connect.createStatement();
                    ResultSet rs1;
                    for(int i=0; i < clr.length; i++)
                    {
                        //update DesignCode
                        rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);          
                        String colorr="";
                        String color = (rowVec.elementAt(rowVec.size()-1).toString());
                        //pscolor.setString(1, color);
                        //get the color code
                        rs1=st1.executeQuery("select COLOR from COLOR_DB where COLORDESC='"+color+"'");
                        while(rs1.next())
                        {                  
                            //color code
                            colorr=rs1.getString("COLOR");
                        }
                        //if the color is empty copy the color desc as color code
                        if(colorr=="")
                        {
                            colorr=color;
                        }
                        //get sizes for that MO and Design color
                        rs1=st1.executeQuery("select distinct SIZES from MOQUANTITY where MONO='"+MONoValue+"' and DESIGNCOLOR='"+clr[i]+"'");
                        while(rs1.next())
                        {
                            //sizes
                            size=rs1.getString("SIZES");                                                        
                        }
                        //prodid
                        PRODID1=MONoValue+clr[i]+size;
                        //DebugLog("EditMO.java(SaveEditButton),EditData 1 "+PRODID1+"\n");
                        //get the sizes from the vector
                        orderRowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                        for(int j=0; j < (orderTable_size.getColumnCount()-1); j++)
                        {
                            //get the quantity from the vector for that size
                            orderValue = orderRowVec.elementAt(j).toString();
                            //remove the empty whitespaces
                            orderValue = orderValue.trim();
                            //if the quantity is empty add zero to quantity
                            if(orderValue.equals(""))
                            {
                                orderValue = "0";
                            }     
                            //update order quantity in bkproduction table for that size
                            st1.executeUpdate("UPDATE BKPRODUCTION SET ORDERQTTY='"+orderValue+"'where MONO='"+MONoValue+"' and PRODID='"+PRODID1+"'");
                            //DebugLog("EditMO.java(SaveEditButton),EditData 2\n");
                            //update order quantity in moquantity for that size 
                            st1.executeUpdate("UPDATE MOQUANTITY SET ORDERQTTY='"+orderValue+"'where MONO='"+MONoValue+"' and SIZES='"+orderTable_size.getColumnName(j)+"' and DESIGNCOLOR='"+clr[i]+"'");
                            //DebugLog("EditMO.java(SaveEditButton),EditData 3\n");
                        }
                        // get the sizes for that MONO and design color
                        rs1=st1.executeQuery("select distinct SIZES from MOQUANTITY where MONO='"+MONoValue+"' and DESIGNCOLOR='"+clr[i]+"'");
                        //DebugLog("EditMO.java(SaveEditButton),EditData 4 "+rs1+"\n");
                        while(rs1.next())
                        {
                            //sizes
                            size=rs1.getString("SIZES");                                                        
                        }
                        //prodid
                        PRODID=MONoValue+colorr+size;
                        //copy prodid to another variable
                        PRODID1=MONoValue+clr[i]+size;
                        //see it that color is loading
                        rs1=st1.executeQuery("select distinct PRODID, CURLOADING from ONLINE_LOCALDB.dbo.STATIONASSIGN where PRODID='"+PRODID1+"' and CURLOADING='Y'");
                        while(rs1.next())
                        {
                            //JOptionPane.showMessageDialog(null,"Cannot Change Color Which in Alread Loading", BTrek.getRBString("Message"), 1);
                            //set flag=1 if that color is loading
                            flag=1;                          
                        }
                        //if the color is not loading than update the color
                        if(flag==0)
                        {
                            //get the rgb of that color from color_db
                            rs1=st1.executeQuery("select RGB from COLOR_DB where COLOR='"+colorr+"'");
                            while(rs1.next())
                            {
                                //RGB
                                RGB=rs1.getInt("RGB");
                            }
                            int cnt=0;
                            //get the count records where the MONO, sizes are same as above from the moquantity table for tha design color
                            rs1=st1.executeQuery("select COUNT(*) AS TOTAL from MOQUANTITY where MONO='"+MONoValue+"' and DESIGNCOLOR='"+colorr+"' AND SIZES='"+size+"'");
                            while(rs1.next())
                            {
                                //get count
                                cnt=rs1.getInt("TOTAL");                           
                            }
                            //if the MONO, sizes already exists for that color skip the update
                            if(cnt==0)
                            {
                                //else update the color fro that mo and size
                                st1.executeUpdate("UPDATE MOQUANTITY SET DESIGNCOLOR='"+colorr+"' where MONO='"+MONoValue+"' and DESIGNCOLOR='"+clr[i]+"'");
                            }
                            cnt=0;
                            //get the count of the MO and PRODID from the PRODUCTION table
                            rs1=st1.executeQuery("select COUNT(*) AS TOTAL from PRODUCTION where MONO='"+MONoValue+"' and PRODID='"+PRODID+"'");
                            while(rs1.next())
                            {
                                //get count
                                cnt=rs1.getInt("TOTAL");                           
                            }
                            //if the count is not zero skip the update color
                            if(cnt==0)
                            {
                                // else update the color in production table
                                st1.executeUpdate("UPDATE PRODUCTION SET DESIGNCOLOR='"+colorr+"', PRODID='"+PRODID+"' where MONO='"+MONoValue+"' and DESIGNCOLOR='"+clr[i]+"'");
                            }
                            cnt=0;
                            //get the count of the MO and PRODID from the BKPRODUCTION table
                            rs1=st1.executeQuery("select COUNT(*) AS TOTAL from BKPRODUCTION where MONO='"+MONoValue+"' and PRODID='"+PRODID+"'");
                            while(rs1.next())
                            {
                                 //get count
                                cnt=rs1.getInt("TOTAL");                           
                            }
                            //if the count is not zero skip the update color
                            if(cnt==0)
                            {
                                //else update the color in bkproduction table
                                st1.executeUpdate("UPDATE BKPRODUCTION SET DESIGNCOLOR='"+colorr+"',RGB='"+RGB+"',PRODID='"+PRODID+"' where MONO='"+MONoValue+"' and DESIGNCOLOR='"+clr[i]+"'");  
                            }
                        }                                                                                 
                    }
//                } 
//                catch (SQLException ex)
//                {
//                    JOptionPane.showMessageDialog(null,"EditMO: editAction()\n"+ex, BTrek.getRBString("Message"), 1);
//                }
                //set the MONO in preparestatement
                psMOQttyInsQuery.setString(1,MONoValue);                
                for(int i=0; i < (orderTable_size.getRowCount()-1); i++)
                {
                //    Statement st1=connect.createStatement();
                //    ResultSet rs1;
                    //update DesignCode
                    rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);          
                    String colorr;
                    colorr="";
                    String color = (rowVec.elementAt(rowVec.size()-1).toString());                  
                    //get the color code
                    rs1=st1.executeQuery("select COLOR from COLOR_DB where COLORDESC='"+color+"'");
                    while(rs1.next())
                    {                  
                        //color code
                        colorr=rs1.getString("COLOR");
                    }
                    //if the color is empty copy the color desc as color code
                    if(colorr=="")
                    {
                        colorr=color;
                    }
                    psMOQttyInsQuery.setString(2,colorr);
                    //update size and order qty
                    orderRowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                    for(int j=0; j < (orderTable_size.getColumnCount()-1); j++)
                    {      
                        String setidd="";
                        String setsizee="";
                        String art_sizee="";
                        String articlee="";
                        String dsnn="";
                        String setid = ((Vector)MOSizeDataVec.elementAt(j)).elementAt(1).toString();
                        String setsize = ((Vector)MOSizeDataVec.elementAt(j)).elementAt(2).toString();
                        String art_size =((Vector)MOSizeDataVec.elementAt(j)).elementAt(3).toString();
                        String article =  ((Vector)MOSizeDataVec.elementAt(j)).elementAt(4).toString();
                        String dsn =  ((Vector)MOSizeDataVec.elementAt(j)).elementAt(6).toString();
                        pssetid.setString(1, setid);
                        //get the setid
                        try (ResultSet loginstatus = pssetid.executeQuery()) 
                        {
                            while(loginstatus.next())
                            {
                                setidd=loginstatus.getString("SETID");     
                            }      
                        }
                        pssetsize.setString(1, setsize);
                        //get the setsize id
                        try (ResultSet loginstatus1 = pssetsize.executeQuery()) 
                        {
                            while(loginstatus1.next())
                            {
                                setsizee=loginstatus1.getString("SETSIZE");     
                            }      
                        }
                        psart_size.setString(1, art_size);
                        //get the article id
                        try (ResultSet loginstatus2 = psart_size.executeQuery()) 
                        {
                            while(loginstatus2.next())
                            {
                                art_sizee=loginstatus2.getString("SIZES");    
                            }      
                        }
                        psarticle.setString(1, article);
                        //get the design code id
                        try (ResultSet loginstatus3 = psarticle.executeQuery()) 
                        {
                            while(loginstatus3.next())
                            {
                                articlee=loginstatus3.getString("DESIGNCODE");    
                            }      
                        }
                        psdsn.setString(1, dsn);
                        //get the dsn name id
                        try (ResultSet loginstatus4 = psdsn.executeQuery()) 
                        {
                            while(loginstatus4.next())
                            {
                                dsnn=loginstatus4.getString("DSNNAMEID");    
                            }      
                        }
                        //get the quantity of the size
                        orderValue = orderRowVec.elementAt(j).toString();
                        orderValue = orderValue.trim();
                        //if the quantity is empty set it to 0
                        if(orderValue.equals(""))
                        {
                            orderValue = "0";            
                        }
                //        try 
                //        {
                            //JOptionPane.showMessageDialog(null,colorr+"    Re    "+orderTable_size.getColumnName(j), BTrek.getRBString("Message"), 1);
                            //add all the values to prepare statement
                            psMOQttyInsQuery.setInt(4, i+1);                         
                            psMOQttyInsQuery.setString(3,orderTable_size.getColumnName(j));
                            psMOQttyInsQuery.setInt(5,Integer.parseInt(orderValue));
                            psMOQttyInsQuery.setString(6,setidd);
                            psMOQttyInsQuery.setString(7,setsizee);
                            psMOQttyInsQuery.setString(8,art_sizee);
                            psMOQttyInsQuery.setString(9,articlee); //designcode
                            psMOQttyInsQuery.setString(10,((Vector)MOSizeDataVec.elementAt(j)).elementAt(5).toString()); //designcode
                            psMOQttyInsQuery.setString(11,dsnn);
                            psMOQttyInsQuery.setString(12,((Vector)MOSizeDataVec.elementAt(j)).elementAt(7).toString());
                            psMOQttyInsQuery.setString(13,((Vector)MOSizeDataVec.elementAt(j)).elementAt(8).toString());
                            psMOQttyInsQuery.setString(14,((Vector)MOSizeDataVec.elementAt(j)).elementAt(9).toString()); 
                            psMOQttyInsQuery.setString(15,((Vector)MOSizeDataVec.elementAt(j)).elementAt(10).toString());
                            psMOQttyInsQuery.setString(16,((Vector)MOSizeDataVec.elementAt(j)).elementAt(11).toString());
                            //get the prodrid for the above sizes and color
                            PRODID=MONoValue+colorr+orderTable_size.getColumnName(j);
                            
                            int cnt=0;
                            int cnt1=0;
                            int cnt2=0;
                            //get the count of the mono, design color and sizes from the moquantity table 
                            rs1=st1.executeQuery("select COUNT(*) AS TOTAL from MOQUANTITY where MONO='"+MONoValue+"' and DESIGNCOLOR='"+colorr+"' AND SIZES='"+orderTable_size.getColumnName(j)+"'");
                            while(rs1.next())
                            {
                                //gte count
                                cnt=rs1.getInt("TOTAL");                           
                            }
                            //if count is not 0 than skip the insert
                            if(cnt==0)
                            {
                                BTrek.getMasterDB().preQueryToUpdateDB(psMOQttyInsQuery);
                                //see if the mono is already in production
                                rs1=st1.executeQuery("select COUNT(*) AS TOTAL from BKPRODUCTION where MONO='"+MONoValue+"'");
                                while(rs1.next())
                                {
                                    //get count
                                    cnt1=rs1.getInt("TOTAL"); 
                                }
                                //if the mono is in production than add new sizes and colors into production else skip insert into production and bkproduction table
                                if(cnt1>0)
                                {
                                    //see if that prodid already exists in the bkproduction
                                    rs1=st1.executeQuery("select COUNT(*) AS TOTAL from BKPRODUCTION where PRODID='"+PRODID+"'");
                                    while(rs1.next())
                                    {
                                        //get count
                                        cnt2=rs1.getInt("TOTAL");                           
                                    }
                                    //if exists that skip the insert
                                    if(cnt2==0)
                                    {
                                        //else get the rgb for thar color from the colordb table
                                        rs1=st1.executeQuery("select RGB from COLOR_DB where COLOR='"+colorr+"'");
                                        while(rs1.next())
                                        {
                                            //get rgb
                                            RGB=rs1.getInt("RGB");
                                        }
                                        //insert into bkproduction
                                        st1.executeUpdate("INSERT INTO BKPRODUCTION(MONo, DesignNo, DesignDesc,DesignColor, RGB, DesignSize, OrderQtty,ProdID,SETID,SETSIZE,ARTICLESIZE,DESIGNID) VALUES('"+MONoValue+"','"+articlee+"','"+article+"','"+colorr+"','"+RGB+"','"+orderTable_size.getColumnName(j)+"','"+orderValue+"','"+PRODID+"','"+setidd+"','"+setsizee+"','"+art_sizee+"','"+dsnn+"')");
                                        st1.executeUpdate("Delete from MOQUANTITY where DESIGNCOLOR=''");
                                        st1.executeUpdate("Delete from PRODUCTION where DESIGNCOLOR=''");
                                        st1.executeUpdate("Delete from BKPRODUCTION where DESIGNCOLOR=''");
                                    }
                                    cnt2=0;
                                    // see if the proid already exists in the production table
                                    rs1=st1.executeQuery("select COUNT(*) AS TOTAL from PRODUCTION where PRODID='"+PRODID+"'");
                                    while(rs1.next())
                                    {
                                        //get count
                                        cnt2=rs1.getInt("TOTAL");                           
                                    }
                                    //if already exists skip the inssert
                                    if(cnt2==0)
                                    {
                                        //else get the startdate of the mono
                                        rs1=st1.executeQuery("select distinct STARTDATE from PRODUCTION where MONO='"+MONoValue+"'");
                                        while(rs1.next())
                                        {
                                            //get the startdate
                                            worktime=rs1.getDate("STARTDATE");
                                        }
                                        //insert into production table
                                        st1.executeUpdate("INSERT INTO PRODUCTION (ProdID, MONo, DesignColor, DesignSize, LoadQty,StartDate, NumOfSection, STATUS, DesignCode,prodline,SETID,SETSIZE,ARTICLESIZE,DESIGNID) VALUES('"+PRODID+"','"+MONoValue+"','"+colorr+"','"+orderTable_size.getColumnName(j)+"','0','"+worktime+"','0','NEW','"+articlee+"','"+Prod_Line+"','"+setidd+"','"+setsizee+"','"+art_sizee+"','"+dsnn+"')");
                                    }
                                }
                            }
                     //   } 
                        
                    }
                    
                } 
                //record updated message box
                JOptionPane.showMessageDialog(null,"Records Updated", BTrek.getRBString("Message"), 1);
          //  }
        }
                catch (SQLException ex) 
                        {
                            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
                            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
                            //jop.setMessage("Sizes :"+orderTable_size.getColumnName(j));
                            JDialog dialog = jop.createDialog(null, "Error : "+ex);
                            dialog.setVisible(true);
                        }
    //}
    }
    }
}
