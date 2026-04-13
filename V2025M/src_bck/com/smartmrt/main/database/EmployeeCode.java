// $Id: EmployeeCode.java,v 1.9 2006/07/05 01:50:13 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 5 May 2003
 *
 * Modified by Singapore Machinery
 * Date: 04/07/2017
 * 
 * SMC prototype:
 * MainCode is the module that creates GUI for Main Operation Code
 * database
 * 
 * Modified Date        Description
 * 18/07/2017           Enable user to preview the image uploaded in employee
 * 18/07/2017           Changed number of digit for scan card.
 *********************************************************/
package com.smartmrt.main.database;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.io.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;

import java.awt.image.BufferedImage;
import java.net.InetAddress;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class EmployeeCode extends JFrame
        implements WindowListener {
    //internal field
    ///***connect to server*********
    //*******************************
    //******** GUI variable
    static ExportImportempdata exportImport = new ExportImportempdata(); 
    JFrame employeeCodeFrame;
    SimpleInternalFrame empPane;
    JPanel editPane;
    JFrame searchMsgFrame;
    boolean searchFlag = false;
    JLabel searchMeg;
    static String selHideEmpDB = "SELECT EmpID, FirstName, LastName, Sex,CONTRACTOR FROM EMP ORDER BY EmpID";
    static String selDB = "SELECT EmpID, FirstName, LastName, Sex,CONTRACTOR FROM EMP ORDER BY EmpID";
    
    static String selDetail = "SELECT FirstName, LastName,MiddleName, LEDName,"+
            "IC, Sex, CAST(Birthday AS DATETIME), CAST(DateHired AS DATETIME), "+
            "Address, Tel,Zip, Positions, Note, SkillLevel, PictureFile, "+
            "EFirstName, ELastName, ERelation, EAddress, ETel, EZip,RFID,CONTRACTOR "+
            "FROM ["+BTrek.getMasterDB().getMasterIP()+"].ONLINE_GLOBALDB.dbo.EMP WHERE EmpID=?";
    
    static String selAllDetail = "SELECT EMPID,RFID,FirstName, LastName,MiddleName, LEDName,"+
            "IC, Sex, CAST(Birthday AS DATETIME), CAST(DateHired AS DATETIME), "+
            "Address, Tel,Zip, Positions, Note, SkillLevel, PictureFile, "+
            "EFirstName, ELastName, ERelation, EAddress, ETel, EZip,CONTRACTOR "+
            "FROM ["+BTrek.getMasterDB().getMasterIP()+"].ONLINE_GLOBALDB.dbo.EMP ORDER BY EmpID";
    
   
    static String selAllDetailHideEmp = "SELECT EmpID, FirstName, LastName,MiddleName, LEDName,"+
            "IC, Sex, CAST(Birthday AS DATETIME), CAST(DateHired AS DATETIME), "+
            "Address, Tel,Zip, Positions, Note, SkillLevel, PictureFile, "+
            "EFirstName, ELastName, ERelation, EAddress, ETel, EZip,CONTRACTOR "+
            "FROM EMP WHERE EmpID != '' ORDER BY EmpID";
    
    
   static String insDB = "INSERT INTO EMP (EmpID, IC, FirstName, LastName, MiddleName, "+
            "LEDName, Address, Zip, Positions, Tel, Sex, Birthday, DateHired, EFirstName, ElastName, "+
            "EAddress, EZip, ETel, ERelation, Note, PictureFile, SkillLevel, RFID, CONTRACTOR) VALUES "+
            "(?,?,?,?,?,"+
            "?,?,?,?,?,?,?,?,?,?,"+
            "?,?,?,?,?,?,?,?,?)";
   // static String insLastBundleDB = "INSERT INTO LastBundle (EmpID, Completed, ProdLine) VALUES (?, 'Y', '0')";
    
    static String updDB = "UPDATE EMP SET IC=?, FirstName=?, LastName=?, MiddleName=?, "+
            "LEDName=?, Address=?, Zip=?, Positions=?, Tel=?, Sex=?, Birthday=?, DateHired=?, EFirstName=?, ELastName=?, "+
            "EAddress=?, EZip=?, ETel=?, ERelation=?, Note=?, PictureFile=?, SkillLevel=?, CONTRACTOR=? "+ //, RFID=?
            "WHERE EmpID=?";
    
    static String EmpCardNoDB = " UPDATE EMP SET RFID=? WHERE EmpID=? ";
            
    static String delDB = "DELETE FROM EMP WHERE EmpID=?";
   // static String delLastBundleDB = "DELETE FROM LastBundle WHERE EmpID=?";
    
    static String searchEmp = "SELECT RFID FROM EMP WHERE RFID=?";
    static String searchEmpID = "SELECT EmpID FROM EMP WHERE EmpID=?";
    
    static String EwlPrevEwlDB = "SELECT DISTINCT EMPID FROM Station "+
                                 "WHERE LOGINSTATUS ='Y' "; 
    
    static String contractdb = "SELECT ContractorID,Description FROM ContractorDB ORDER BY ContractorID";
  
  
    static PreparedStatement psSelect;
    static PreparedStatement psSelHideEmpDB;
    static PreparedStatement psSelectDetail;
    static PreparedStatement psSelectAllDetail;
    static PreparedStatement psSelAllDetailHideEmp;
    static PreparedStatement psInsert;
    //static PreparedStatement psInsertLastBundle;
    static PreparedStatement psUpdate;
    static PreparedStatement psDelete;
    //static PreparedStatement psDeleteLastBundle;
    static PreparedStatement psSearchEmp;
    static PreparedStatement psSearchEmpID;
    static PreparedStatement psEwlPrevEwlDB;
    static PreparedStatement psEmpCardNoDB;
    static PreparedStatement pscontractdb;
    
    Vector EwlPrevEwlDBVec;
    
    //Global Variables
    static String[] sexOptionString = {BTrek.getRBString("EDBMale"),BTrek.getRBString("EDBFemale")};
    String[] contractorOptionString = {BTrek.getRBString("TContractorID")};
    
    
    //table and its components to display respective database
    JScrollPane empDBSclPane;
    JTable empDBTable;
    JTextField empIDTxt, firstNameTxt, lastNameTxt, middleNameTxt, LEDNameTxt,RFIDTxt;
    JTextField empCardNoTxt;
    JTextField ICTxt, telTxt, zipTxt, positionTxt, picFileTxt;
    JTextField eFirstNameTxt, eLastNameTxt, relationTxt, eTelTxt, eZipTxt;
    JTextField SearchTxt;
    JTextArea addrTxtArea, noteTxtArea;
    JTextArea eAddrTxtArea;
    String empCardNoActualValue = "";
    JLabel pictureL;
    static String picFileName;
    static String picFileAbsPath;
    JComboBox genderCB, skillLevelCB,contractcb;
    DateChooser birthdayDC, hiredDateDC;
    SimpleInternalFrame editForm;
    JButton addPicButton;
    JButton okButton;
    JButton cancelButton;
    JButton searchButton;
    JButton newButton;
    JButton editButton,replaceButton;
    JButton delButton;
    JButton printButton;
    JButton closeButton;
    JButton exportButton;
    JButton importButton;
    
    static int H_GAP = 8;
    static int V_GAP = 8;
    
    static int empDBTWidth = 500;
    static int empDBTHeight = 450;
    // new/edit flag
    boolean newTrueEditFalseFlag;
    boolean replaceCardIDFlag=false;
    Vector empColName;
    //constructor
    File file;
    BufferedImage resizeImage;

    public EmployeeCode(){
        super(BTrek.getRBString("EDBFrameTitle"));
        employeeCodeFrame = this;
        this.addWindowListener(this);
        this.setResizable(false);
        //create col name for the table
        empColName = new Vector();
        empColName.add(BTrek.getRBString("TCEDBEmpID"));
        empColName.add(BTrek.getRBString("TCEDBFName"));
        empColName.add(BTrek.getRBString("TCEDBLName"));
        empColName.add(BTrek.getRBString("TCEDBSex"));
        empColName.add("ContractorID");
        initPreStatment();
        createContent();
        pack();
        
        int frameWidth = employeeCodeFrame.getWidth();
        int frameHeight = employeeCodeFrame.getHeight();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = ((screenSize.height - frameHeight)/2) - 15;
        
//        BTrek.getSerialConnection().regCOMRecv(this);
        
        if(startY < 0)
            startY = 0;
        
        setBounds(startX, startY,
                frameWidth,
                frameHeight);
    }

    private void initPreStatment(){
        //execute the prestatement
        try{
            psSelect = BTrek.getMasterDB().getPreStat(selDB);
            psSelectDetail = BTrek.getMasterDB().getPreStat(selDetail);
            psSelectAllDetail = BTrek.getMasterDB().getPreStat(selAllDetail);
            psSelAllDetailHideEmp = BTrek.getMasterDB().getPreStat(selAllDetailHideEmp);
            psInsert = BTrek.getMasterDB().getPreStat(insDB);
        //    psInsertLastBundle = BTrek.getMasterDB().getPreStat(insLastBundleDB);
            psDelete = BTrek.getMasterDB().getPreStat(delDB);
         //   psDeleteLastBundle = BTrek.getMasterDB().getPreStat(delLastBundleDB);
            psUpdate = BTrek.getMasterDB().getPreStat(updDB);
            psSearchEmp = BTrek.getMasterDB().getPreStat(searchEmp);
            psSearchEmpID = BTrek.getMasterDB().getPreStat(searchEmpID);
            psEwlPrevEwlDB = BTrek.getDB().getPreStat(EwlPrevEwlDB);
            psEmpCardNoDB = BTrek.getMasterDB().getPreStat(EmpCardNoDB);
            psSelHideEmpDB = BTrek.getMasterDB().getPreStat(selHideEmpDB);
            pscontractdb = BTrek.getMasterDB().getPreStat(contractdb);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    /**********************************************************************
     * emp function call of this class that creates the GUI interface for
     * emp code database access
     **********************************************************************/
   private void refreshcontractcb(){ 
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            resultVec = BTrek.getMasterDB().preQueryToVector(pscontractdb);
            Vector getVec = new Vector();
            for(int i=0; i <resultVec.size();i++){
                if(i==0)
                    getVec.add("");
                getVec.add(resultVec.elementAt(i));
            }
            if(resultVec.size() == 0){
                getVec.add("");
            }
            resultModel = new DefaultComboBoxModel(getVec);
            contractcb.setModel(resultModel);
            //colorCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
   
   private void createContent(){
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = employeeCodeFrame.getContentPane();
        JPanel framePane = new JPanel();
        //create Panel for emp database table and the edit form
        empCodePanel();
        editFormPanel();
        
        framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        framePane.setLayout(new BorderLayout(H_GAP, V_GAP));
        
        JPanel pusher = new JPanel();
        pusher.setLayout(new BorderLayout());
        pusher.add(editPane, BorderLayout.SOUTH);
        
        //arrange the panel accordingly
        framePane.add(empPane, BorderLayout.CENTER);
        framePane.add(pusher, BorderLayout.EAST);
        
        contentPane.add(framePane, BorderLayout.CENTER);
        /*******************************************************
         * set the initial setting after all component is formed
         *******************************************************/
        enableEditForm(false); //need all components to form before call
    }
    
    /***************************************************
     * Creating EmployeeCodePanel
     ***************************************************/
    private void empCodePanel(){
        empPane = new SimpleInternalFrame(BTrek.getRBString("EDBDatabase"));
        JPanel empPaneContent = new JPanel();
        empPaneContent.setLayout(new BorderLayout());
        JPanel empRefreshPane = new JPanel();
        empRefreshPane.setLayout(new BorderLayout());
        //create and show database table
        empDBTable = new JTable();
        empDBSclPane = new JScrollPane(empDBTable);
        empDBSclPane.setPreferredSize(new Dimension(empDBTWidth,empDBTHeight));
        empDBSclPane.setMinimumSize(new Dimension(empDBTWidth,empDBTHeight));
        empDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        empDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        empDBSclPane.getViewport().setBackground(Color.WHITE);
        empPaneContent.add(empDBSclPane, BorderLayout.CENTER);
        exportButton = createExportButton();
        importButton = createImportButton();
        FormLayout form = new FormLayout("60dlu, 150dlu, 40dlu","5dlu,P,5dlu"); // Emergency Contact
        importButton = new JButton(BTrek.getRBString("ImportButton"));
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        PanelBuilder formBuilder = new PanelBuilder(form);
        CellConstraints cc = new CellConstraints();
        ButtonBarBuilder OKCancelButtonBuilder = new ButtonBarBuilder();
        OKCancelButtonBuilder.addGridded(importButton);
        OKCancelButtonBuilder.addGlue();
        OKCancelButtonBuilder.addRelatedGap();
        OKCancelButtonBuilder.addGridded(exportButton);
        OKCancelButtonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel okCancelPane = OKCancelButtonBuilder.getPanel();
        formBuilder.add(okCancelPane,cc.xy(2,2));
        okCancelPane.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0, Color.LIGHT_GRAY),
                new EmptyBorder(5,5,5,5)));
        okCancelPane.setBackground(new Color(220,215,200));
        empPaneContent.add(formBuilder.getPanel(), BorderLayout.SOUTH);
        empPane.setContent(empPaneContent);
        //fetch emp code database and display them in the table
        displayEmp();
        SMCUtility.displaySetting(empDBTable);
        empDBTableAction();
        Export_Button();
        Import_Button();
    }
    /*********************************************************
     * Creating editFormPanel which includes the buttons panel
     *********************************************************/
    private void editFormPanel(){
        editPane = new JPanel();
        editPane.setLayout(new BoxLayout(editPane, BoxLayout.Y_AXIS));
        // -- create edit form -----------------------------
        editForm = new SimpleInternalFrame(BTrek.getRBString("EDBEmpDetails"));
        JPanel editFormContent = new JPanel();
        editFormContent.setLayout(new BorderLayout());
        // edit-form components
        empIDTxt = new JTextField();
        empIDTxt.setInputVerifier(SMCUtility.NumVerifier);
       // empIDTxt.setDocument(new JTextFieldLimit(3));
        empIDTxt.addFocusListener(new FocusAdapter() {
        public void focusLost(FocusEvent e) {
          if((!(empIDTxt.getText().toString().isEmpty())) && empIDTxt.getText().toString().length()<3) 
          {
              JOptionPane.showMessageDialog(null,"Please Enter 3 Digit Employee ID");
              empIDTxt.requestFocus();
              return;
          }
        }
        });
        
        //CardNo
        empCardNoTxt = new JTextField();
        empCardNoTxt.setInputVerifier(SMCUtility.alphaNumVerifier);
        empCardNoTxt.setEditable(false);
        empCardNoTxt.setDocument(new JTextFieldLimit(20));
        firstNameTxt = new JTextField();
        firstNameTxt.setDocument(new JTextFieldLimit(25));
        lastNameTxt = new JTextField();
        lastNameTxt.setDocument(new JTextFieldLimit(25));
        middleNameTxt = new JTextField();
        middleNameTxt.setDocument(new JTextFieldLimit(15));
        LEDNameTxt = new JTextField();
        LEDNameTxt.setDocument(new JTextFieldLimit(8));
        ICTxt = new JTextField();
        ICTxt.setDocument(new JTextFieldLimit(30));
        telTxt = new JTextField();
        telTxt.setDocument(new JTextFieldLimit(20));
        zipTxt = new JTextField();
        zipTxt.setDocument(new JTextFieldLimit(10));
        positionTxt = new JTextField();
        positionTxt.setDocument(new JTextFieldLimit(20));
        SearchTxt = new JTextField();
        String [] skillStr ={"A","B","C","D","E","F",
        "G","H","I","J","K","L","M",
        "N","O","P","Q","R","S","T",
        "U","V","W","X","Y","Z",};
        skillLevelCB = new JComboBox(skillStr);
        picFileTxt = new JTextField();
        picFileTxt.setDocument(new JTextFieldLimit(100));
        picFileTxt.setEditable(false);
        addPicButton = new JButton(BTrek.getRBString("AddPicButton"));
        pictureL = new JLabel();
        pictureL.setOpaque(true);
        pictureL.setBackground(Color.WHITE);
        pictureL.setHorizontalAlignment(SwingConstants.CENTER);
        pictureL.setVerticalAlignment(SwingConstants.CENTER);
        JScrollPane pictureSclPane = new JScrollPane(pictureL);
        pictureSclPane.setPreferredSize(new Dimension(200, 50));
        eFirstNameTxt = new JTextField();
        eFirstNameTxt.setDocument(new JTextFieldLimit(25));
        eLastNameTxt = new JTextField();
        eLastNameTxt.setDocument(new JTextFieldLimit(25));
        relationTxt = new JTextField();
        relationTxt.setDocument(new JTextFieldLimit(50));
        eTelTxt = new JTextField();
        eTelTxt.setDocument(new JTextFieldLimit(20));
        eZipTxt = new JTextField();
        eZipTxt.setDocument(new JTextFieldLimit(10));
        addrTxtArea = new JTextArea();
        addrTxtArea.setLineWrap(true);
        addrTxtArea.setWrapStyleWord(true);
        addrTxtArea.setDocument(new JTextFieldLimit(200));
        JScrollPane addrTxtSclPane = new JScrollPane(addrTxtArea);
        addrTxtSclPane.setPreferredSize(new Dimension(200, 50));
        noteTxtArea = new JTextArea();
        noteTxtArea.setLineWrap(true);
        noteTxtArea.setWrapStyleWord(true);
        noteTxtArea.setDocument(new JTextFieldLimit(100));
        JScrollPane noteTxtSclPane = new JScrollPane(noteTxtArea);
        noteTxtSclPane.setPreferredSize(new Dimension(200, 50));
        eAddrTxtArea = new JTextArea();
        eAddrTxtArea.setLineWrap(true);
        eAddrTxtArea.setWrapStyleWord(true);
        eAddrTxtArea.setDocument(new JTextFieldLimit(200));
        JScrollPane eAddrTxtSclPane = new JScrollPane(eAddrTxtArea);
        eAddrTxtSclPane.setPreferredSize(new Dimension(200, 50));
        genderCB = new JComboBox(sexOptionString);
        birthdayDC = new DateChooser();
        hiredDateDC = new DateChooser();
        String whoIconPath = BTrek.getIconPath()+"16x16/who.png";
        ImageIcon whoIcon = new ImageIcon(whoIconPath);
        searchButton = new JButton(whoIcon);
        contractcb = new JComboBox(contractorOptionString);
        okButton = new JButton(BTrek.getRBString("OKButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        
        //Validation for restricting user from entering comma
        SMCUtility.CheckTextFieldForComma(empIDTxt);
        SMCUtility.CheckTextFieldForComma(empCardNoTxt);
        SMCUtility.CheckTextFieldForComma(firstNameTxt);
        SMCUtility.CheckTextFieldForComma(lastNameTxt);
        SMCUtility.CheckTextFieldForComma(middleNameTxt);
        SMCUtility.CheckTextFieldForComma(LEDNameTxt);
        SMCUtility.CheckTextFieldForComma(ICTxt); 
        SMCUtility.CheckTextFieldForComma(telTxt);
        SMCUtility.CheckTextFieldForComma(zipTxt);
        SMCUtility.CheckTextFieldForComma(positionTxt);
        SMCUtility.CheckTextFieldForComma(SearchTxt);
        SMCUtility.CheckTextFieldForComma(eFirstNameTxt);
        SMCUtility.CheckTextFieldForComma(eLastNameTxt);
        SMCUtility.CheckTextFieldForComma(eTelTxt);
        SMCUtility.CheckTextFieldForComma(eZipTxt);
        SMCUtility.CheckTextFieldForComma(relationTxt);
        SMCUtility.CheckTextAreaForComma(eAddrTxtArea);
        SMCUtility.CheckTextAreaForComma(noteTxtArea);
        SMCUtility.CheckTextAreaForComma(addrTxtArea);
        
        //layout the components
        FormLayout form = new FormLayout("5dlu, R:P, 3dlu, 40dlu, 3dlu, 40dlu, 5dlu, R:P, 3dlu, 60dlu, 5dlu",
                "3dlu, P, 1dlu, P, 1dlu, P, 1dlu, "+   //Employee ID + cardNo
                "P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, "+ //First+Last+Middle+LED names
                "P, 1dlu, P, 1dlu, "+                   //ICNo + Sex + Birthday + HiredDate
                "T:25dlu:G, 1dlu, P, 1dlu, "+             //Address + Tel + Zip
                "P, 1dlu, T:25dlu:G, 1dlu, P, 1dlu, "+    //Position + Note + SkillLevel +
                "P, 1dlu, P, 1dlu, P, 1dlu, T:25dlu:G, 1dlu, P, 3dlu, P,3dlu, P,3dlu, P"); // Emergency Contact
        
        PanelBuilder formBuilder = new PanelBuilder(form);
        CellConstraints cc = new CellConstraints();
        formBuilder.addLabel(BTrek.getRBString("EDBEmpID")+"*", cc.xy(2,2));        
        formBuilder.add(empIDTxt, cc.xywh(4,2,3,1));
        //CardNo
        replaceButton = new JButton(BTrek.getRBString("EditButton"));
        formBuilder.addLabel(BTrek.getRBString("EDBCardID"), cc.xy(2,4));
        formBuilder.add(empCardNoTxt, cc.xywh(4,4,2,1));
        formBuilder.add(replaceButton,cc.xywh(6,4,1,1));
        formBuilder.addLabel(BTrek.getRBString("EDBFName")+"*", cc.xy(2,6));
        formBuilder.add(firstNameTxt, cc.xywh(4,6,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBLName")+"*", cc.xy(2,8));
        formBuilder.add(lastNameTxt, cc.xywh(4,8,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBMName"), cc.xy(2,10));
        formBuilder.add(middleNameTxt, cc.xywh(4,10,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBLEDName")+"*", cc.xy(2,12));
        formBuilder.add(LEDNameTxt, cc.xy(4,12));
        formBuilder.addLabel(BTrek.getRBString("EDBMaxLEDSize"), cc.xy(6,12));
        formBuilder.add(pictureSclPane, cc.xywh(8,4,3,11));
        formBuilder.addLabel(BTrek.getRBString("EDBICNum"), cc.xy(2,16));
        formBuilder.add(ICTxt, cc.xywh(4,16,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBSex")+"*", cc.xy(8,16));
        formBuilder.add(genderCB, cc.xy(10,16));
        formBuilder.addLabel(BTrek.getRBString("EDBBD"), cc.xy(2,18));
        formBuilder.add(birthdayDC, cc.xywh(4,18,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBHDate"), cc.xy(8,18));
        formBuilder.add(hiredDateDC, cc.xy(10,18));
        formBuilder.addLabel(BTrek.getRBString("EDBAddr"), cc.xy(2,20));
        formBuilder.add(addrTxtSclPane, cc.xywh(4,20,7,1));
        formBuilder.addLabel(BTrek.getRBString("EDBTel"), cc.xy(2,22));
        formBuilder.add(telTxt, cc.xywh(4,22,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBZip"), cc.xy(8,22));
        formBuilder.add(zipTxt, cc.xy(10,22));
        formBuilder.addLabel(BTrek.getRBString("EDBJobPos"), cc.xy(2,24));
        formBuilder.add(positionTxt, cc.xywh(4,24,7,1));
        formBuilder.addLabel(BTrek.getRBString("EDBNote"), cc.xy(2,26));
        formBuilder.add(noteTxtSclPane, cc.xywh(4,26,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBSkillLvl")+"*", cc.xy(8,26));
        formBuilder.add(skillLevelCB, cc.xy(10,26));
        formBuilder.addLabel(BTrek.getRBString("EDBPicFile"), cc.xy(2,28));
        formBuilder.add(picFileTxt, cc.xywh(4,28,5,1));
        formBuilder.add(addPicButton, cc.xy(10,28));
        formBuilder.addSeparator(BTrek.getRBString("EDBEmgContact"), cc.xywh(2,30,9,1));
        formBuilder.addLabel(BTrek.getRBString("EDBFName"), cc.xy(2,32));
        formBuilder.add(eFirstNameTxt, cc.xywh(4,32,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBRel"), cc.xy(8,32));
        formBuilder.add(relationTxt, cc.xy(10,32));
        formBuilder.addLabel(BTrek.getRBString("EDBLName"), cc.xy(2,34));
        formBuilder.add(eLastNameTxt, cc.xywh(4,34,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBAddr"), cc.xy(2,36));
        formBuilder.add(eAddrTxtSclPane, cc.xywh(4,36,7,1));
        formBuilder.addLabel(BTrek.getRBString("EDBTel"), cc.xy(2,38));
        formBuilder.add(eTelTxt, cc.xywh(4,38,3,1));
        formBuilder.addLabel(BTrek.getRBString("EDBZip"), cc.xy(8,38));
        formBuilder.add(eZipTxt, cc.xy(10,38));
        formBuilder.addLabel(BTrek.getRBString("TContractorID")+"*", cc.xy(2,40));
        formBuilder.add(contractcb, cc.xywh(4,40,3,1));
        ButtonBarBuilder OKCancelButtonBuilder = new ButtonBarBuilder();
        SearchTxt.setText(BTrek.getRBString("EDBSearchEmp"));
        SearchTxt.setEnabled(true);
        SearchTxt.setSelectedTextColor(Color.BLACK);
        OKCancelButtonBuilder.addGridded(SearchTxt);
        OKCancelButtonBuilder.addFixedNarrow(searchButton);
        OKCancelButtonBuilder.addGlue();
        OKCancelButtonBuilder.addGridded(okButton);
        OKCancelButtonBuilder.addRelatedGap();
        OKCancelButtonBuilder.addGridded(cancelButton);
        JPanel okCancelPane = OKCancelButtonBuilder.getPanel();
        okCancelPane.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0, Color.LIGHT_GRAY),
                new EmptyBorder(5,5,5,5)));
        okCancelPane.setBackground(new Color(220,215,200));
        formBuilder.add(okCancelPane, cc.xywh(1,42,11,1));
        editFormContent.add(formBuilder.getPanel(), BorderLayout.CENTER);
        editForm.setContent(editFormContent);
        // -- create database interactive buttons (new, edit & delete) -----
        newButton = new JButton(BTrek.getRBString("NewButton"));
        editButton = new JButton(BTrek.getRBString("EditButton"));
        delButton = new JButton(BTrek.getRBString("DelButton"));
        printButton = createPrintButton(); //created print button panel
        closeButton = createCloseButton(); //created close button panel
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(newButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(delButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(editButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        buttonBuilder.addGlue();
        buttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        editPane.add(editForm);
        editPane.add(buttonBuilder.getPanel());
        // ********** put action to the button
        refreshcontractcb();
        searchAction();
        newAction();
        editAction();
        ReplaceAction();
        deleteAction();
        addPicAction();
        okAction();
        cancelAction();
    }
    /*******************************************************************
     *  Internal Functions/Procedures
     *
     *  1) Display Function and Configuration Functions on the
     *     display components
     *  2) ACTION functions for the table selection and buttions
     *  3) Other util functions ie createCloseButtons, enableEditForm
     *******************************************************************/
    /************************************************
     * execute SQL query to fetch all data from emp
     * database and display it in the table
     ************************************************/
    public void displayEmp(){
        try{
            MyTableModel newTable;
            newTable = new MyTableModel(BTrek.getMasterDB().preQueryToVector(psSelect), empColName);
            TableSorter sorter = new TableSorter(newTable);
            empDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(empDBTable);
            
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        empDBTable.setDefaultRenderer(Object.class, new EmpTableCellRenderer());
        empDBTable.setDefaultRenderer(java.util.Date.class, new EmpTableCellRenderer());
        empDBTable.getTableHeader().setReorderingAllowed(false);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {80,100,100,20,20};
        for(int i=0; i < widthSize.length; i++){
            column = empDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    //---------------- below are the action functions ---------------------
    /***********
     * put listener to the empcode database selection
     ***********/
    private void empDBTableAction(){
        //********** set action on empDB Table selection **************
        //set table single selectionMode
        empDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel empRowSM = empDBTable.getSelectionModel();
        empRowSM.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent le) {
                int selectedRow;
                ListSelectionModel lsm = (ListSelectionModel)le.getSource();
                if (le.getValueIsAdjusting()) {
                    return;
                }
                if (lsm.isSelectionEmpty()) {
                    clearEntry();
                } else {
                    //Display the selected row in the edit form
                    selectedRow = empDBTable.getSelectedRow();
                    viewEmpDetail(empDBTable.getValueAt(selectedRow, 0).toString());
                    picFileAbsPath = null; //reset the picFileAbsPath - picture source
                }
            }
        });
    }
    
    // Action for Browse Button to open file dialog
    public void addPicAction() {
        addPicButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                JFrame frame = employeeCodeFrame;
                JFileChooser fc = new JFileChooser();
                int returnVal = fc.showDialog(frame,BTrek.getRBString("EDBSelFile"));
                if (returnVal == JFileChooser.APPROVE_OPTION){
                    try {
                        file = fc.getSelectedFile();
                        picFileName = file.getName();
                        picFileAbsPath = file.getAbsolutePath();
                        picFileTxt.setText(picFileName);
                        // scale image on disk
                        BufferedImage originalImage = ImageIO.read(file);
                        int type = originalImage.getType() == 0? BufferedImage.TYPE_INT_ARGB: originalImage.getType();
                        resizeImage = new BufferedImage(160, 120, type);
                        Graphics2D g = resizeImage.createGraphics();
                        g.drawImage(originalImage, 0, 0, 160, 120, null);
                        ImageIcon icon = new ImageIcon(resizeImage);
                        pictureL.setIcon(icon);
                        ImageIO.write(resizeImage, "jpg", file);               
                        g.dispose();
                    } catch (IOException ex) {
                        Logger.getLogger(EmployeeCode.class.getName()).log(Level.SEVERE, null, ex);
                    }
                } 
            }
        });
    }

    public void deleteAction(){
        delButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String empCode = empIDTxt.getText();
                //else do nothing
                enableEditForm(false);
                empCode = empCode.trim();
                if (empCode.equals("")){
                    JOptionPane.showMessageDialog(employeeCodeFrame,
                            BTrek.getRBString("EDBErrSelDelMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    try{
                      //  //psEwlPrevEwlDB="SELECT DISTINCT EMPID FROM Station WHERE LOGINSTATUS ='Y' "; 
//                        EwlPrevEwlDBVec = BTrek.getDB().preQueryToVector(psEwlPrevEwlDB);
//                        for(int k=0; k < EwlPrevEwlDBVec.size(); k++){
//                            if(empCode.equals(((Vector)EwlPrevEwlDBVec).elementAt(k).toString())){
//                                JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrCodeInUse"), BTrek.getRBString("Message"), 1);
//                                return;
//                            }
//                        }
                        
                        
                        //new
                        Vector bridgeVec = new Vector();
                        bridgeVec = BTrek.BridgeIPVector;

                        String localPCIP= InetAddress.getLocalHost().getHostAddress().toString();

                        bridgeVec.add(localPCIP);
                        for(int a=0; a < bridgeVec.size();a++)
                        {
                          //String selbridge = "SELECT BRIDGESTNID FROM ["+bridgeVec.elementAt(a).toString()+"].ONLINE_LOCALDB.dbo.BRIDGESTNID WHERE BRIDGESTNID!=0";

                            String loggedInEmpStr="SELECT DISTINCT EMPID FROM ["+bridgeVec.elementAt(a).toString()+"].ONLINE_LOCALDB.dbo.Station WHERE LOGINSTATUS ='Y' ";

                            PreparedStatement psLoggedInEmp;
                            try 
                            {
                                 psLoggedInEmp=BTrek.getDB().getPreStat(loggedInEmpStr);
                                 Vector inUseEmpId_Vec = BTrek.getDB().preQueryToVector(psLoggedInEmp);
                                 for(int b=0; b < inUseEmpId_Vec.size();b++)
                                 {
                                     if(empCode.equals(inUseEmpId_Vec.elementAt(b).toString().trim())){
                                        JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrCodeInUse"), BTrek.getRBString("Message"), 1);
                                        return;
                                     }
                                 }
                             } 
                             catch (SQLException ex) 
                             {
                                   ex.printStackTrace();
                             }
                        }
                        //new
                    } 
//                    catch (SQLException sqle){
//                        try{
//                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
//                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
//                        } catch (Exception ex){
//                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
//                        }
//                    } 
                    catch (Exception ex2){
                        JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
                    }
                    String confirmTxt = BTrek.getRBString("EDBDelCfmMsg")+"\n"+ empCode;
                    String confirmTitle = BTrek.getRBString("DelConfirmTitle");
                    int optionType = JOptionPane.YES_NO_OPTION;
                    int msgType = JOptionPane.WARNING_MESSAGE;
                    
                    int selectedValue = JOptionPane.showConfirmDialog(employeeCodeFrame,
                            confirmTxt,
                            confirmTitle,
                            optionType,
                            msgType);
                    if(selectedValue == 0){
                        try{
                            psDelete.setString(1, empCode);
                            BTrek.getMasterDB().preQueryToUpdateDB(psDelete);
//                            psDeleteLastBundle.setString(1, empCode);
//                            BTrek.getMasterDB().preQueryToUpdateDB(psDeleteLastBundle);
                        } catch (SQLException sqle){
                            try{
                                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                            } catch (Exception ex){
                                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                            }
                        }
                        displayEmp();
                    }
                }
                clearEntry();
                empDBTable.clearSelection();
            }
        });
    }
    
    public void searchAction(){
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String empIDValue = SearchTxt.getText();
                try{
                    psSearchEmpID.setString(1, empIDValue);
                    Vector empIDVec = BTrek.getMasterDB().preQueryToVector(psSearchEmpID);
                    if (empIDVec != null){
                        if (empIDVec.size() > 0){
                            SMCUtility.searchTableExact(SearchTxt.getText().trim(),0,empDBSclPane);  
                        }
                        else{
                            JOptionPane.showMessageDialog(null, BTrek.getRBString("EDBErrEmpIDNOTExists"), BTrek.getRBString("Message"), 1);
                        }
                            return;
                    }
                }catch (Exception ex){
                    JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
                }
            }
        });
    }
    
    public void newAction(){
        newButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                //turn on editForm enable
                enableEditForm(true);
                //turn off the other buttons when new Form is selected
                editButton.setEnabled(false);
                delButton.setEnabled(false);
                //clear all the entry in the edit form
                clearEntry();
                //set selection focus on empIDTxt and clear other selection
                empIDTxt.requestFocus();
                empDBTable.clearSelection();
                //turn newAction Flag on
                newTrueEditFalseFlag = true;
            }
        });
    }
    
    public void editAction(){
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                //check if EmployeeCode is selected
                String empCode = empIDTxt.getText();
                empCode = empCode.trim();
                if(empCode.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrSelEditMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    //turn on editForm enable
                    enableEditForm(true);
                    //turn off the other buttons when new Form is selected
                    newButton.setEnabled(false);
                    delButton.setEnabled(false);
                    //no modification of the emp code
                    empIDTxt.setEditable(false);
                    empCardNoTxt.setEditable(false);
                    empCardNoTxt.requestFocus();
                    //turn editAction Flag on
                    newTrueEditFalseFlag = false;
                }
            }
        });
    }
    
    public void ReplaceAction(){
        replaceButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                    //turn on editForm enable
                    enableEditForm(true);
                    //turn off the other buttons when new Form is selected
                    newButton.setEnabled(false);
                    delButton.setEnabled(false);
                    //no modification of the emp code
                    empIDTxt.setEditable(false);
                    empCardNoTxt.setEditable(true);
                    replaceCardIDFlag=true;
                }
        });
    }
    
    public void okAction(){
        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                empIDTxt.setText(empIDTxt.getText().toUpperCase());                
                String empIDValue = empIDTxt.getText();
                //CardNo
                String empCardNoValue = empCardNoTxt.getText();//empCardNoActualValue;
                String firstNameValue = firstNameTxt.getText();
                String lastNameValue = lastNameTxt.getText();
                String middleNameValue = middleNameTxt.getText();
                String LEDNameValue = LEDNameTxt.getText();
                String ICValue = ICTxt.getText();
                String sexValue = "M";
                if(genderCB.getSelectedIndex() == 1){
                    sexValue = "F";
                }
                java.sql.Date birthdayValue = null;
                java.sql.Date hiredDateValue = null;
                if(birthdayDC.getDate() != null)
                    birthdayValue = new java.sql.Date(birthdayDC.getDate().getTime());
                if(hiredDateDC.getDate() != null)
                    hiredDateValue = new java.sql.Date(hiredDateDC.getDate().getTime());
                String addrValue = addrTxtArea.getText();
                String telValue = telTxt.getText();
                String zipValue = zipTxt.getText();
                String positionValue = positionTxt.getText();
                String noteValue = noteTxtArea.getText();
                String skillLevelValue = skillLevelCB.getSelectedItem().toString();
                String picFileValue = picFileTxt.getText();
                String eFirstNameValue = eFirstNameTxt.getText();
                String eLastNameValue = eLastNameTxt.getText();
                String relationValue = relationTxt.getText();
                String eAddrValue = eAddrTxtArea.getText();
                String eTelValue = eTelTxt.getText();
                String eZipValue = eZipTxt.getText();
                String contractValue = contractcb.getSelectedItem().toString();
                 
                empIDValue = empIDValue.trim();
                empCardNoValue = empCardNoValue.trim();
                firstNameValue = firstNameValue.trim();
                lastNameValue = lastNameValue.trim();
                middleNameValue = middleNameValue.trim();
                LEDNameValue = LEDNameValue.trim();
                ICValue = ICValue.trim();
                telValue = telValue.trim();
                zipValue = zipValue.trim();
                positionValue = positionValue.trim();
                
                eFirstNameValue = eFirstNameValue.trim();
                eLastNameValue = eLastNameValue.trim();
                relationValue = relationValue.trim();
                eTelValue = eTelValue.trim();
                eZipValue = eZipValue.trim();
                addrValue = addrValue.trim();
                noteValue = noteValue.trim();
                eAddrValue = eAddrValue.trim();
                 
                //check if entris are empty or valid (no duplicate emp code)
                if(empIDValue.equals(""))
                {
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrNoEmpID"), BTrek.getRBString("Message"), 1);
                } 
                else if(empCardNoValue.length()>10)//changed to 10 digit 
                {
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrCardlength"), BTrek.getRBString("Message"), 1);
                }
                else if(firstNameValue.equals(""))
                {
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrNoFName"), BTrek.getRBString("Message"), 1);
                } 
                else if(lastNameValue.equals(""))
                {
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrNoLName"), BTrek.getRBString("Message"), 1);
                }
                else if(LEDNameValue.equals(""))
                {
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrNoLED"), BTrek.getRBString("Message"), 1);
                }
                else if(LEDNameValue.length() > 10)//changed to 10 digit 
                {
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrLEDName"), BTrek.getRBString("Message"), 1);
                }
                else
                {
                    try
                    {
                        //check if the EmpID has been used, only if it is new
                        if(newTrueEditFalseFlag)
                        {
                            psSearchEmpID.setString(1, empIDValue);
                            Vector empIDVec = BTrek.getMasterDB().preQueryToVector(psSearchEmpID);
                            
                            if(empIDVec != null)
                            {
                                if(empIDVec.size() > 0)
                                {
                                    JOptionPane.showMessageDialog(null, BTrek.getRBString("EDBErrEmpIDExists"), BTrek.getRBString("Message"), 1);
                                    return;
                                }
                            }
                        }
                        psSearchEmp.setString(1, empCardNoValue);
                        Vector empCardVec = BTrek.getMasterDB().preQueryToVector(psSearchEmp);
                        
                        if(empCardVec != null)
                        {
                            if(empCardVec.size() > 0)
                            {
                                String empID = empCardVec.elementAt(0).toString();
                                if(!empID.equals(empIDValue))
                                {
                                    String confirmTxt = BTrek.getRBString("ConfirmSave");
                                    String confirmTitle = BTrek.getRBString("SaveConfirmTitle");//BTrek.getRBString("ReplaceConfirmTitle");
                                    int optionType = JOptionPane.YES_NO_OPTION;
                                    int msgType = JOptionPane.WARNING_MESSAGE;
                                    int selectedValue = JOptionPane.showConfirmDialog(employeeCodeFrame,
                                            confirmTxt,
                                            confirmTitle,
                                            optionType,
                                            msgType);
                                    if(selectedValue == 0){
                                           //if select replace, delete old record and continue
                                            psUpdate.setString(1,ICValue);
                                            psUpdate.setString(2,firstNameValue);
                                            psUpdate.setString(3,lastNameValue);
                                            psUpdate.setString(4,middleNameValue);
                                            psUpdate.setString(5,LEDNameValue);
                                            psUpdate.setString(6,addrValue);
                                            psUpdate.setString(7,zipValue);
                                            psUpdate.setString(8,positionValue);
                                            psUpdate.setString(9,telValue);
                                            psUpdate.setString(10,sexValue);
                                            psUpdate.setDate(11,birthdayValue);
                                            psUpdate.setDate(12,hiredDateValue);
                                            psUpdate.setString(13,eFirstNameValue);
                                            psUpdate.setString(14,eLastNameValue);
                                            psUpdate.setString(15,eAddrValue);
                                            psUpdate.setString(16,eZipValue);
                                            psUpdate.setString(17,eTelValue);
                                            psUpdate.setString(18,relationValue);
                                            psUpdate.setString(19,noteValue);
                                            psUpdate.setString(20,picFileValue);
                                            psUpdate.setString(21,skillLevelValue);
                                            psUpdate.setString(22,contractValue);
                                             psUpdate.setString(23,empIDValue);
                                            if(replaceCardIDFlag)
                                            {
                                                String checkempcardnum="";
                                                String empCardnum = "SELECT RFID FROM EMP WHERE EMPID != "+empIDValue;
                                                PreparedStatement psempCardnum = BTrek.getMasterDB().getPreStat(empCardnum);
                                                ResultSet rs_empCard=psempCardnum.executeQuery();
                                                  
                                                while(rs_empCard.next())
                                                {
                                                    checkempcardnum = rs_empCard.getString("RFID");
                                                    
                                                    if(!empCardNoTxt.getText().toString().equals("")) 
                                                    {   
                                                        if(empCardNoValue.equals(checkempcardnum))
                                                        {
                                                            JOptionPane.showMessageDialog(null, BTrek.getRBString("EDBErrEmpCardExists"), BTrek.getRBString("Message"), 1);
                                                            return;
                                                        }
                                                    }
                                                }
                                                psEmpCardNoDB.setString(1,empCardNoValue);
                                                psEmpCardNoDB.setString(2,empIDValue);
                                                BTrek.getMasterDB().preQueryToUpdateDB(psEmpCardNoDB);
                                                replaceCardIDFlag = false;
                                            }
                                            BTrek.getMasterDB().preQueryToUpdateDB(psUpdate);
                                    } else{
                                        return;
                                    }
                                }
                            }
                        }
                        if(newTrueEditFalseFlag){ // if editForm is set to new mode
                            //send SQL query to insert
                            psInsert.setString(1,empIDValue);
                            psInsert.setString(2,ICValue);
                            psInsert.setString(3,firstNameValue);
                            psInsert.setString(4,lastNameValue);
                            psInsert.setString(5,middleNameValue);
                            psInsert.setString(6,LEDNameValue);
                            psInsert.setString(7,addrValue);
                            psInsert.setString(8,zipValue);
                            psInsert.setString(9,positionValue);
                            psInsert.setString(10,telValue);
                            psInsert.setString(11,sexValue);
                            psInsert.setDate(12,birthdayValue);
                            psInsert.setDate(13,hiredDateValue);
                            psInsert.setString(14,eFirstNameValue);
                            psInsert.setString(15,eLastNameValue);
                            psInsert.setString(16,eAddrValue);
                            psInsert.setString(17,eZipValue);
                            psInsert.setString(18,eTelValue);
                            psInsert.setString(19,relationValue);
                            psInsert.setString(20,noteValue);
                            psInsert.setString(21,picFileValue);
                            psInsert.setString(22,skillLevelValue);
                            psInsert.setString(23,empCardNoValue);
                            psInsert.setString(24,contractValue);
                            BTrek.getMasterDB().preQueryToUpdateDB(psInsert);//add new data
//                            psInsertLastBundle.setString(1,empIDValue);
//                            BTrek.getDB().preQueryToUpdateDB(psInsertLastBundle);
                            newTrueEditFalseFlag=false;
                        } 
                        else{
                            //send SQL query to update
                                System.out.println("Editing Emp Record");
                                psUpdate.setString(1,ICValue);
                                psUpdate.setString(2,firstNameValue);
                                psUpdate.setString(3,lastNameValue);
                                psUpdate.setString(4,middleNameValue);
                                psUpdate.setString(5,LEDNameValue);
                                psUpdate.setString(6,addrValue);
                                psUpdate.setString(7,zipValue);
                                psUpdate.setString(8,positionValue);
                                psUpdate.setString(9,telValue);
                                psUpdate.setString(10,sexValue);
                                psUpdate.setDate(11,birthdayValue);
                                psUpdate.setDate(12,hiredDateValue);
                                psUpdate.setString(13,eFirstNameValue);
                                psUpdate.setString(14,eLastNameValue);
                                psUpdate.setString(15,eAddrValue);
                                psUpdate.setString(16,eZipValue);
                                psUpdate.setString(17,eTelValue);
                                psUpdate.setString(18,relationValue);
                                psUpdate.setString(19,noteValue);
                                psUpdate.setString(20,picFileValue);
                                psUpdate.setString(21,skillLevelValue);
                                psUpdate.setString(22,contractValue);
                                psUpdate.setString(23,empIDValue);
                                BTrek.getMasterDB().preQueryToUpdateDB(psUpdate);
                                if(replaceCardIDFlag){
                                     if(!empCardNoTxt.getText().toString().equals("")) { 
                                        String checkempcardnum="";
                                        String empCardnum = "SELECT RFID FROM EMP WHERE EMPID != " + empIDValue;
                                        PreparedStatement psempCardnum = BTrek.getMasterDB().getPreStat(empCardnum);
                                        ResultSet rs_empCard=psempCardnum.executeQuery();
                                        while(rs_empCard.next()){
                                            checkempcardnum= rs_empCard.getString("RFID");
                                                if(empCardNoValue.equals(checkempcardnum)){
                                                    JOptionPane.showMessageDialog(null, BTrek.getRBString("EDBErrEmpCardExists"), BTrek.getRBString("Message"), 1);
                                                    return;
                                                }
                                               }
                            String confirmTxt =BTrek.getRBString("EDBSaveCardID");
                            String confirmTitle = BTrek.getRBString("SaveConfirmTitle");//BTrek.getRBString("ReplaceConfirmTitle");
                            int optionType = JOptionPane.YES_NO_OPTION;
                            int msgType = JOptionPane.WARNING_MESSAGE;
                            int selectedValue = JOptionPane.showConfirmDialog(employeeCodeFrame,
                                    confirmTxt,
                                    confirmTitle,
                                    optionType,
                                    msgType);
                           if(selectedValue == 0){
                                    psEmpCardNoDB.setString(1,empCardNoValue);
                                    psEmpCardNoDB.setString(2,empIDValue);
                                    replaceCardIDFlag=false;
                                    BTrek.getMasterDB().preQueryToUpdateDB(psEmpCardNoDB);
                                    BTrek.getMasterDB().preQueryToUpdateDB(psUpdate);
                                    }
                           else{
                               replaceCardIDFlag=false;
                               return;
                           } 
                          }
                        }else{
                              BTrek.getMasterDB().preQueryToUpdateDB(psUpdate);
                           }
                    }
                        //saving picture file in the global picture directory
                        String rootDir = BTrek.getEmpImagePath();
                        String newPath = rootDir+picFileValue;
                        //write to a global if the source if not from the same global directory
                        if(picFileAbsPath != null){
                            File picFileChk = new File(newPath);
                            //return the absolute path of the new path
                            newPath = picFileChk.getAbsolutePath();
                            if(!picFileAbsPath.equals(newPath)){
                                //check if any the destination file exist, if so, delete it
                                File outFile = new File(newPath);
                                if(outFile.isFile()){
                                    outFile.delete();
                                }
                                File inFile = new File(picFileAbsPath);
                                //copy file
                                SMCUtility.copyFile(inFile, outFile);
                            }
                        }
                        //turn on editForm enable
                        enableEditForm(false);
                        //clear all the entry in the edit form
                        clearEntry();
                        //turn on the other buttons
                        newButton.setEnabled(true);
                        editButton.setEnabled(true);
                        delButton.setEnabled(true);
                        //refetch the values to update the emp code display
                        displayEmp();
                        empDBTable.clearSelection();
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
                    }
                }
            }
        });
    }
    
    public void cancelAction(){
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                //turn on editForm enable
                enableEditForm(false);
                //clear all the entry in the edit form
                clearEntry();
                //clear other selection
                empDBTable.clearSelection();
                //turn on the other buttons
                newButton.setEnabled(true);
                editButton.setEnabled(true);
                delButton.setEnabled(true);
                replaceCardIDFlag = false;
            }
        });
    }
    
    private void viewEmpDetail(String empIDValue){
        Vector empDetailVec = null;
        try{
            psSelectDetail.setString(1, empIDValue);
            empDetailVec = BTrek.getMasterDB().preQueryToVector(psSelectDetail);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        if(empDetailVec != null && empDetailVec.size() > 0){
            empDetailVec = (Vector)empDetailVec.elementAt(0);
            empIDTxt.setText(empIDValue);
            //CardNo
            empCardNoTxt.setText(SMCUtility.displayRFIDNo((String)empDetailVec.elementAt(0)));
            empCardNoTxt.setText((String)empDetailVec.elementAt(21));
            firstNameTxt.setText((String)empDetailVec.elementAt(0));
            lastNameTxt.setText((String)empDetailVec.elementAt(1));
            middleNameTxt.setText((String)empDetailVec.elementAt(2));
            LEDNameTxt.setText((String)empDetailVec.elementAt(3));
            ICTxt.setText((String)empDetailVec.elementAt(4));
            if(empDetailVec.elementAt(5).toString().trim().equals("M")){
                genderCB.setSelectedIndex(0);} else{
                genderCB.setSelectedIndex(1);
                }
            if(empDetailVec.elementAt(6) == null){
                birthdayDC.clearSelection();
            } else{                
                birthdayDC.setDate(new java.util.Date(((java.util.Date)empDetailVec.elementAt(6)).getTime()));
            }
            if(empDetailVec.elementAt(7) == null){
                hiredDateDC.clearSelection();
            } else{
                hiredDateDC.setDate(new java.util.Date(((java.util.Date)empDetailVec.elementAt(7)).getTime()));
            }
            addrTxtArea.setText((String)empDetailVec.elementAt(8));
            telTxt.setText((String)empDetailVec.elementAt(9));
            zipTxt.setText((String)empDetailVec.elementAt(10));
            positionTxt.setText((String)empDetailVec.elementAt(11));
            noteTxtArea.setText((String)empDetailVec.elementAt(12));
            skillLevelCB.setSelectedItem((String)empDetailVec.elementAt(13));
            picFileTxt.setText((String)empDetailVec.elementAt(14));
            eFirstNameTxt.setText((String)empDetailVec.elementAt(15));
            eLastNameTxt.setText((String)empDetailVec.elementAt(16));
            relationTxt.setText((String)empDetailVec.elementAt(17));
            eAddrTxtArea.setText((String)empDetailVec.elementAt(18));
            eTelTxt.setText((String)empDetailVec.elementAt(19));
            eZipTxt.setText((String)empDetailVec.elementAt(20));
           contractcb.setSelectedItem((String)empDetailVec.elementAt(22));
            String rootDir = BTrek.getEmpImagePath();
            String path = rootDir+picFileTxt.getText();
            File file= new File(path);
            if(file.isFile()){
                try{
                    ImageIcon empImage = new ImageIcon(path);
                    pictureL.setIcon(empImage);
                } catch (Exception ex){
                    pictureL.setIcon(null);
                }
            } else{
                pictureL.setIcon(null);
            }
        }
    }
    /*******************************************************
     *  enable/disable edit form of the emp database
     *
     *  Note: need all components to form before call
     *        else will cause null pointer exception
     ******************************************************/
    public void enableEditForm(boolean enable){
        empIDTxt.setEditable(enable);
        empCardNoTxt.setEditable(enable);
        firstNameTxt.setEditable(enable);
        lastNameTxt.setEditable(enable);
        middleNameTxt.setEditable(enable);
        LEDNameTxt.setEditable(enable);
        ICTxt.setEditable(enable);
        telTxt.setEditable(enable);
        zipTxt.setEditable(enable);
        positionTxt.setEditable(enable);
        eFirstNameTxt.setEditable(enable);
        eLastNameTxt.setEditable(enable);
        relationTxt.setEditable(enable);
        eTelTxt.setEditable(enable);
        eZipTxt.setEditable(enable);
        
        addrTxtArea.setEditable(enable);
        noteTxtArea.setEditable(enable);
        eAddrTxtArea.setEditable(enable);
        
        addrTxtArea.setBackground(empIDTxt.getBackground());
        noteTxtArea.setBackground(empIDTxt.getBackground());
        eAddrTxtArea.setBackground(empIDTxt.getBackground());
        
        birthdayDC.setEditable(enable);
        hiredDateDC.setEditable(enable);
        
        addPicButton.setEnabled(enable);
        okButton.setEnabled(enable);
        cancelButton.setEnabled(enable);
    }
    
    private void clearEntry(){
        empIDTxt.setText("");
        empCardNoTxt.setText("");
        firstNameTxt.setText("");
        lastNameTxt.setText("");
        middleNameTxt.setText("");
        LEDNameTxt.setText("");
        ICTxt.setText("");
        telTxt.setText("");
        zipTxt.setText("");
        positionTxt.setText("");
        picFileTxt.setText("");
        eFirstNameTxt.setText("");
        eLastNameTxt.setText("");
        relationTxt.setText("");
        eTelTxt.setText("");
        eZipTxt.setText("");
        addrTxtArea.setText("");
        noteTxtArea.setText("");
        eAddrTxtArea.setText("");
        pictureL.setIcon(null);
        skillLevelCB.setSelectedIndex(0);
        genderCB.setSelectedIndex(0);
        birthdayDC.clearSelection();
        hiredDateDC.clearSelection();
        contractcb.setSelectedIndex(0);
    }
    
    private void search4Emp(String empCardNo){
        try{
            psSearchEmp.setString(1, empCardNo);
            Vector empIDVec = BTrek.getMasterDB().preQueryToVector(psSearchEmp);
            boolean foundFlag = false;
            int row_cnt = empDBTable.getRowCount();
            int r_index = 0; //row index

            if(empIDVec != null){
                if(empIDVec.size() > 0){
                    String empID = empIDVec.elementAt(0).toString();
                    for(r_index=0; r_index < empDBTable.getRowCount(); r_index++){
                        String curEmpID = empDBTable.getValueAt(r_index, 0).toString();
                        if(curEmpID.equals(empID)){
                            int JScrollHeight = (int)empDBSclPane.getHeight();
                            JViewport tableView = empDBSclPane.getViewport();
                            Point currentViewPos = tableView.getViewPosition();
                            Dimension viewSize = tableView.getViewSize();
                            int viewHeight = (int)viewSize.getHeight();
                            int rowHeight = empDBTable.getRowHeight();
                            int selectRowYPos = rowHeight * r_index;
                            int scrollMarginHeight = 33;
                            int scrollHeightLimit = viewHeight - JScrollHeight + scrollMarginHeight ;
                            if (scrollHeightLimit >= 0){
                                if (selectRowYPos < scrollHeightLimit){
                                    tableView.setViewPosition(new Point(0,selectRowYPos));
                                } else{
                                    tableView.setViewPosition(new Point(0,scrollHeightLimit));
                                }
                            }
                           // ************
                           //  * just in case there is modification in margin, uncomment below to refresh Viewport
                           //  * else leave it uncomment to speedup the function
                           //  ************
                            empDBTable.setRowSelectionInterval(r_index,r_index);
                            tableView.repaint();
                            empDBTable.getTableHeader().updateUI();
                            foundFlag = true;
                            break;
                        }
                    }
                }
            }
            if(!foundFlag){
                empDBTable.clearSelection();
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(employeeCodeFrame, "EmployeeCode: search4emp error!\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
   
    /***************************************************
     * return data for Employee Code (added for print)
     ***************************************************/
    public Vector getTableData(){
        Vector rtnVec = null;
        try{
                rtnVec = BTrek.getMasterDB().preQueryToVector(psSelectAllDetail);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        return rtnVec;
    }
    /************************************************
     * Create Print button
     * Action Listener for PrintButton action
     ************************************************/
    private JButton createPrintButton(){
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        JButton printButton = new JButton(printIcon);
        printButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PrintSMRT.printEmployeeCode();
            }
        });
        return printButton;
    }
    /************************************************
     * Create close button
     ************************************************/
    private JButton createCloseButton() {
        JButton CloseButton = new JButton(BTrek.getRBString("CloseButton"));
        CloseButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                closeFrame();
            }
        });
        return CloseButton;
    }
    
    private JButton createExportButton() {
        JButton ExportButton = new JButton(BTrek.getRBString("ExportButton"));
        ExportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
               Export_Button();
            }
        });
        return ExportButton;
    }
    
    private JButton createImportButton() {
        JButton ImportButton = new JButton(BTrek.getRBString("ImportButton"));
        ImportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Import_Button();
            }
        });
        return ImportButton;
    }
    
     public void Export_Button() {
        exportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                BTrek.get_empdata().ExportByDate();
                  //BTrek.get_empdata().Export_employee(BTrek.getRBString("EDBDatabase"));
            }
        });
    }
     
     public void Import_Button() {
        importButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exportImport.frameName="ImportFrame"; 
                BTrek.get_empdata().createpasskeyFrame();
                BTrek.get_empdata().importcode="1";
            }
        });
    }
    
    private void closeFrame(){
        employeeCodeFrame.setVisible(false);
        employeeCodeFrame.dispose();
        if(exportImport.passkeyFrame != null)
        exportImport.passkeyFrame.dispose(); 
        
        if(exportImport.importFrame != null)
        exportImport.importFrame.dispose(); 
        
        replaceCardIDFlag = false;
        //close COM Port connection to stop reading RFID card
//        try {
//            BTrek.getSerialConnection().closeConnection();
//            cancelButton.doClick();
//        } catch (Exception e) {
//            //JOptionPane.showMessageDialog(null,"BundleReg: closeFrame -- close COM connection()\n"+e);
//            return;
//        }
    }
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame(){
        //call the generic show()
        
        clearEntry();
        enableEditForm(false);
        
        newButton.setEnabled(true);
        editButton.setEnabled(true);
        delButton.setEnabled(true);
        
        displayEmp();
        employeeCodeFrame.show();
        
        if(employeeCodeFrame.getState() == Frame.ICONIFIED){
            employeeCodeFrame.setState(Frame.NORMAL);
        }
        employeeCodeFrame.toFront();
        
        //open COM Port connection to read RFID card
//        try {
//            if(!BTrek.getSerialConnection().isOpen()){
//                BTrek.getSerialConnection().openConnection();
//            }
//        } catch (Exception e) {
//            //JOptionPane.showMessageDialog(null,"BundleReg: showFrame() -- open COM connection\n"+e);
//            return;
//        }
    }
    public void RFIDIn(String RFID_cardNo){
        if(searchFlag){
            search4Emp(RFID_cardNo);
            searchFlag = false;
            searchMsgFrame.setVisible(false);
        } else{
            if(okButton.isEnabled()){
                empCardNoTxt.setText(SMCUtility.displayRFIDNo(RFID_cardNo));
                empCardNoActualValue = RFID_cardNo;
            }
        }
    }
    /******************************
     * Create WindowEventListener *
     ******************************/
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
        refreshcontractcb();
        BTrek.getEmployeeCode().setAlwaysOnTop(false);
        Image icon = null;
        try {      
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(EmployeeCode.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //System.out.println("IF actived");
        
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
// subclass that is used to change the background of the cell in the JTable
class EmpTableCellRenderer
    extends DefaultTableCellRenderer {
    static DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
    public void setValue(Object value) {
        if(value == null){
            //System.out.println("Null Object");
            setText(new String(""));
        } else if(value.toString().equals("")){
            setText(new String(""));
        } else if(value.getClass().getName().equals("java.sql.Date")){
            setText(formatter.format(value));
        } else{
            setText(value.toString());
        }
    }
    
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {
        Component cell =
                super.getTableCellRendererComponent(table,value,isSelected, hasFocus,
                row, column);
        if(column == 3 || column == 4 || column == 5){
            this.setHorizontalAlignment(SwingConstants.CENTER);
        } else{
            this.setHorizontalAlignment(SwingConstants.LEFT);
        }
        return cell;
    }
}
