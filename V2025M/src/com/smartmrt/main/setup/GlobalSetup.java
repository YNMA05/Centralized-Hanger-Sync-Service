// $Id: GlobalSetup.java,v 1.6 2006/03/15 07:54:01 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: 24 June 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/  
package com.smartmrt.main.setup;
import com.smartmrt.BTrek;
import com.smartmrt.utils.SMCUtility;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes
import java.io.*;
import java.util.*;
import java.text.*;
import javax.comm.*;  //comport API
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.math.BigDecimal;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

import javax.swing.border.*;

public class GlobalSetup extends JFrame
            implements ActionListener, WindowListener

{ 
    //Swing variables

    JFrame GlobalSetupFrame;
    static int H_GAP = 10;
    static int V_GAP = 10;

    JTextField prodLineNoTxt;
    JTextField numStationTxt;
    JTextField basicPayTxt;
    JTextField stdShiftMinTxt;
    JTextField facNameTxt, facAddrTxt;
    JTextField activationKeyTxt;

    JTextField OLStn1Txt, OLStn2Txt;
//  JTextField QCStnTxt;
    JTextField QCStn1Txt, QCStn2Txt,Inspectiontxt,Inspection1txt, QCStn3Txt, QCStn4Txt; //Fiza 211025 add QC
    JTextField bStn1Txt, bStn2Txt, bStn3Txt, bStn4Txt, bStn5Txt, bStn6Txt, bStn7Txt, bStn8Txt, bStn9Txt, bStn10Txt ; //Fiza 301025 add Bridge
    JTextField ipStn1Txt, ipStn2Txt, ipStn3Txt, ipStn4Txt, ipStn5Txt, ipStn6Txt, ipStn7Txt, ipStn8Txt, ipStn9Txt, ipStn10Txt; //Fiza 301025 add Bridge
    JTextField bStn11Txt, bStn12Txt, bStn13Txt, bStn14Txt, bStn15Txt, bStn16Txt, bStn17Txt, bStn18Txt, bStn19Txt, bStn20Txt ; //Yuha 07 04 26 add Bridge
    JTextField ipStn11Txt, ipStn12Txt, ipStn13Txt, ipStn14Txt, ipStn15Txt, ipStn16Txt, ipStn17Txt, ipStn18Txt, ipStn19Txt, ipStn20Txt; //Yuha 07 04 26 add Bridge
    JTextField InbuffStnTxt, OutbuffStnTxt, RetbuffStnTxt, LoopbuffStnTxt, StnTxt;
    JRadioButton LoadRadio,UnloadRadio, BothRadio; //added bothRadio fiza 160621
    JRadioButton pieceRateRadio;
    JRadioButton stdTimeRadio;
    ButtonGroup radioGroup;
    ButtonGroup radioBufGroup;

    JTextField iconPathTxt, designPathTxt, empPathTxt, DBBkupPathTxt,EMP_IN_OUTTxt;
    private java.sql.Date curWkDateLocal = new java.sql.Date(0);
    //JComboBox comCB;
    JComboBox PieceRateCB;
    JComboBox SAMCB;
    JComboBox MoneyCB;
    JComboBox PayRateCB;
    String inspectionstation;
    JComboBox OLStn1CB, OLStn2CB;

    JCheckBox autoBkUpChkB;
    JCheckBox Hidepicerate;
    JCheckBox HidetotalPay,HideDay;
    JCheckBox chkNormal,chkBridge,chkBuffer;
    String check_prodline;
    JButton saveButton;
    JButton cancelButton;
    JButton editButton;
    JButton setStationButton;
    JButton closeButton;
//    boolean hideday_flag=false;
    public String chbox_hideday;
    StationGlobalSetup newStnGS = null;
    String stn,prodline,SYSTEMTYPE,TOTALNUMSTATION,QCSTN1,QCSTN2,OLSTN1,OLSTN2,
           OLSTN1TYPE,OLSTN2TYPE,QCSTN3,QCSTN4;  //Yuha 08 04 24   
//    StationGlobalSetup newStnGS;
    String BASICPAY;
    //int STDSHIFTTIME;
    String EmptyAutostn;
    
    Vector GSStnDataVec = new Vector();
    
    boolean exitBTrekFlag;
    
    private Vector OLStn1Combo = new Vector();
//    private Vector OLStn2Combo = new Vector();
//    private Vector OLStn3Combo = new Vector();
//    private Vector OLStn4Combo = new Vector();
//, HIDEPIECERATE=? 
    
  String OLSTN1_TYPE,OLSTN2_TYPE,OLSTN3_TYPE,OLSTN4_TYPE;
  String LPIECERATE,EFFICIENCY,LPAYRATE,SAM;//OLSTN1TYPE
  String StoreBSTN1,StoreBSTN2,StoreBSTN3,StoreBSTN4,StoreBSTN5,StoreBSTN6,StoreBSTN7,StoreBSTN8,StoreBSTN9,StoreBSTN10; //Fiza 301025 add Bridge
  String StoreBSTN11,StoreBSTN12,StoreBSTN13,StoreBSTN14,StoreBSTN15,StoreBSTN16,StoreBSTN17,StoreBSTN18,StoreBSTN19,StoreBSTN20; //Yuha 07 04 2026 bridge 11 - 20
  String StoreInbuffStnTxt, StoreOutbuffStnTxt, StoreRetbuffStnTxt, StoreLoopbuffStnTxt, StoreStnTxt;
  
  String Declength = "UPDATE DECLENGTH SET LPIECERATE=? , HIDEPIECERATE=?, "
          + "LPAYRATE=?, HIDEPAYRATE=?, EFFICIENCY=?,SAM=? WHERE PRODLINE=? ";
  String SDeclength = "SELECT LPIECERATE FROM DECLENGTH WHERE PRODLINE=? ";
  String indeclength ="INSERT INTO DECLENGTH ( PRODLINE, HIDEPIECERATE, LPIECERATE, "
                    + " HIDEPAYRATE, LPAYRATE, EFFICIENCY, SAM ) VALUES (?,?,?,?,?,?,?)";
  // static PreparedStatement psSDeclength;
  String HDeclength = "SELECT HIDEPIECERATE,HIDEPAYRATE,LPIECERATE,LPAYRATE,EFFICIENCY,SAM"
                     + " FROM DECLENGTH WHERE PRODLINE=? ";
  String production  = "Select * from SETUP";
  
  static PreparedStatement psDeclength;
  static PreparedStatement psSDeclength;
  static PreparedStatement psHDeclength;
  static PreparedStatement psproduction;
  static PreparedStatement psindeclength;
  
  PanelBuilder builder;
  JTabbedPane tab;  
  JPanel bufferPanel;  
  CellConstraints cc;
  FormLayout layoutBridge;
  PanelBuilder builderBridge12, builderBridge34,builderBridge56,builderBridge78, builderBridge910,builderBridge1112,builderBridge1314,builderBridge1516,builderBridge1718,builderBridge1920; //Fiza 301025 add Bridge
  JPanel bridge12;
  JPanel bridge34;
  JPanel bridge56;
  JPanel bridge78;    
  JPanel bridge910; //Fiza 301025 add Bridge
  JPanel bridge1112; 
  JPanel bridge1314; 
  JPanel bridge1516; 
  JPanel bridge1718; 
  JPanel bridge1920; 
  JPanel setupPanel;
  Container contentPane;
         
    //constructor
    public GlobalSetup() throws SQLException{
        super(BTrek.getRBString("GSTitle"));
        //add Internal frame Listener
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        GlobalSetupFrame = this;
        createContent();
        editAction();
        cancelAction();
        closeAction();
        saveAction();
        displayGlobal();
       pack();
        //setSize(900, 700); // adjust as needed
        int frameWidth  = getWidth()  + 20;
        int frameHeight = getHeight() + 30;

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;

        setBounds(startX, startY, frameWidth, frameHeight);
        setResizable(true);
        //setVisible(true);
    }

/*    
    private void createContent (){
        Container contentPane = GlobalSetupFrame.getContentPane();

        prodLineNoTxt = SMCUtility.createIntegerTextField();
        numStationTxt = SMCUtility.createIntegerTextField();
        basicPayTxt = SMCUtility.createFloatTextField();
        stdShiftMinTxt = SMCUtility.createIntegerTextField();

        pieceRateRadio = new JRadioButton(BTrek.getRBString("GSPcsRate"));
        stdTimeRadio = new JRadioButton(BTrek.getRBString("GSSAM"));

        saveButton = new JButton(BTrek.getRBString("SaveButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        editButton = new JButton(BTrek.getRBString("EditButton"));

        radioGroup = new ButtonGroup();
        radioGroup.add(pieceRateRadio);
        radioGroup.add(stdTimeRadio);

        PieceRateCB = new JComboBox();
        SAMCB = new JComboBox();
        MoneyCB = new JComboBox();
        PayRateCB = new JComboBox();


        FormLayout layout = new FormLayout("8dlu, right:pref, 4dlu, 60dlu", //column
                                           "p, 1dlu, p, 1dlu, p, 6dlu, "+ //row: production line
                                           "p, 1dlu ,p, 1dlu, p, 6dlu, "+ //row: System Calculation
                                           "p, 1dlu, p, 1dlu, p, 6dlu, " + //row: Pay and Shift
                                           "p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 6dlu");


        PanelBuilder builder = new PanelBuilder(layout);
        builder.setDefaultDialogBorder();

        //obtain a reusable constraints object to place components in the grid
        CellConstraints cc = new CellConstraints();

        //fill the grid with components
        builder.addSeparator(BTrek.getRBString("GSProdLn"), cc.xywh(1, 1, 4, 1));

        builder.addLabel(BTrek.getRBString("GSProdLnNo"), cc.xy(2, 3));
        builder.add(prodLineNoTxt, cc.xy(4, 3));

        builder.addLabel(BTrek.getRBString("GSNumStn"), cc.xy(2, 5));
        builder.add(numStationTxt, cc.xy(4, 5));

        builder.addSeparator(BTrek.getRBString("GSSysCalc"), cc.xywh(1, 7, 4, 1));

        builder.add(pieceRateRadio, cc.xywh(2, 9, 3, 1));
        builder.add(stdTimeRadio, cc.xywh(2, 11, 3, 1));

        builder.addSeparator(BTrek.getRBString("GSPRWkS"), cc.xywh(1, 13, 4, 1));

        builder.addLabel(BTrek.getRBString("GSBasePay"), cc.xy(2, 15));
        builder.add(basicPayTxt, cc.xy(4, 15));

        builder.addLabel(BTrek.getRBString("GSShiftDur"), cc.xy(2, 17));
        builder.add(stdShiftMinTxt, cc.xy(4, 17));

        builder.addSeparator(BTrek.getRBString("GSDDL"), cc.xywh(1, 19, 4, 1));
        //builder.addLabel("Display Decimal Length" , cc.xy(2,19) );
        builder.addLabel(BTrek.getRBString("GSDDPcsRate"), cc.xy(2,21) );
        builder.add(PieceRateCB, cc.xy(4,21) );
        builder.addLabel(BTrek.getRBString("GSDDSAM"), cc.xy(2,23) );
        builder.add(SAMCB, cc.xy(4,23) );
        builder.addLabel(BTrek.getRBString("GSDDMoney"), cc.xy(2,25) );
        builder.add(MoneyCB, cc.xy(4,25) );
        builder.addLabel(BTrek.getRBString("GSDDPayRate"), cc.xy(2,27) );
        builder.add(PayRateCB, cc.xy(4,27) );



        // --------------- image path panel ----------------------------------------//

        FormLayout layout2 = new FormLayout("8dlu, R:P, 4dlu, 60dlu, 150dlu", //column
                                            "P, 1dlu, P, 1dlu, P, 1dlu, P, 6dlu, "+ //row: image path
                                            "P, 1dlu, P, 1dlu, P, 6dlu, "+ //row: database backup path
                                            "P, 1dlu, P, 6dlu, "+  //row: RFID Reader Port
                                            "P, 1dlu, P, 1dlu, P, 6dlu,"+  //row: factory details
                                            "P, 1dlu, P"); //row: activation key
        PanelBuilder builder2 = new PanelBuilder(layout2);
        builder2.setDefaultDialogBorder();

        iconPathTxt = new JTextField();
        designPathTxt = new JTextField();
        empPathTxt = new JTextField();
        DBBkupPathTxt = new JTextField();
        facNameTxt = new JTextField();
        facAddrTxt = new JTextField();

        activationKeyTxt = new JTextField();

        comCB = new JComboBox();

        autoBkUpChkB = new JCheckBox(BTrek.getRBString("GSAutoBackup"));

        //fill the grid with components
        builder2.addSeparator(BTrek.getRBString("GSImgPath"), cc.xywh(1,1,5,1));
        builder2.addLabel(BTrek.getRBString("GSIcon"), cc.xy(2,3));
        builder2.add(iconPathTxt, cc.xywh(4,3,2,1));
        builder2.addLabel(BTrek.getRBString("GSDesign"), cc.xy(2,5));
        builder2.add(designPathTxt, cc.xywh(4,5,2,1));
        builder2.addLabel(BTrek.getRBString("GSEmp"), cc.xy(2,7));
        builder2.add(empPathTxt, cc.xywh(4,7,2,1));

        builder2.addSeparator(BTrek.getRBString("GSDBBackup"), cc.xywh(1,9,5,1));
        builder2.addLabel(BTrek.getRBString("GSDBBackupPath"), cc.xy(2,11));
        builder2.add(DBBkupPathTxt, cc.xywh(4,11,2,1));
        builder2.add(autoBkUpChkB, cc.xywh(4,13,2,1));

        builder2.addSeparator(BTrek.getRBString("GSRFID"), cc.xywh(1,15,5,1));
        builder2.addLabel(BTrek.getRBString("GSComPort"), cc.xy(2,17));
        builder2.add(comCB, cc.xy(4,17));

        builder2.addSeparator(BTrek.getRBString("GSFacDetails"), cc.xywh(1,19,5,1));
        builder2.addLabel(BTrek.getRBString("GSFacName"), cc.xy(2,21));
        builder2.add(facNameTxt, cc.xywh(4,21,2,1));
        builder2.addLabel(BTrek.getRBString("GSFacAddr"), cc.xy(2,23));
        builder2.add(facAddrTxt, cc.xywh(4,23,2,1));

        builder2.addSeparator(BTrek.getRBString("GSActivationKey"), cc.xywh(1,25,5,1));
        builder2.addLabel(BTrek.getRBString("GSActivationKey"), cc.xy(2,27));
        builder2.add(activationKeyTxt, cc.xywh(4,27,2,1));

        // ----------- create Button bar --------------------
        JPanel buttonBar = ButtonBarFactory.buildRightAlignedBar(editButton, saveButton, cancelButton);
        
        buttonBar.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                                               new EmptyBorder(10,10,10,10)));
        buttonBar.setBackground(new Color(220,215,200));

        JPanel setupPanel = new JPanel(new BorderLayout());
        setupPanel.add(builder.getPanel(), BorderLayout.WEST);
        setupPanel.add(builder2.getPanel(), BorderLayout.CENTER);
        setupPanel.add(buttonBar, BorderLayout.SOUTH);

        contentPane.add(setupPanel);
    }
*/
    
    private void createContent (){
        contentPane = GlobalSetupFrame.getContentPane();

        prodLineNoTxt = SMCUtility.createIntegerTextField();
        numStationTxt = SMCUtility.createIntegerTextField();
       // basicPayTxt = SMCUtility.createFloatTextField(10);
        basicPayTxt = SMCUtility.createFloatTextField(10);
        stdShiftMinTxt = SMCUtility.createIntegerTextField();
//        QCStnTxt = SMCUtility.createIntegerTextField();
        QCStn1Txt = SMCUtility.createIntegerTextField();
        QCStn2Txt = SMCUtility.createIntegerTextField();
        QCStn3Txt = SMCUtility.createIntegerTextField(); //Fiza 211025 Added QC
        QCStn4Txt = SMCUtility.createIntegerTextField();
        OLStn1Txt = SMCUtility.createIntegerTextField();
        OLStn2Txt = SMCUtility.createIntegerTextField();
//        OLStn3Txt = SMCUtility.createIntegerTextField();
//        OLStn4Txt = SMCUtility.createIntegerTextField();
        Inspectiontxt= SMCUtility.createIntegerTextField();
        bStn1Txt= SMCUtility.createIntegerTextField();
        bStn2Txt= SMCUtility.createIntegerTextField();
        bStn3Txt= SMCUtility.createIntegerTextField();
        bStn4Txt= SMCUtility.createIntegerTextField();
        bStn5Txt= SMCUtility.createIntegerTextField();
        bStn6Txt= SMCUtility.createIntegerTextField();
        bStn7Txt= SMCUtility.createIntegerTextField();
        bStn8Txt= SMCUtility.createIntegerTextField();
        bStn9Txt= SMCUtility.createIntegerTextField(); //Fiza 301025 add Bridge
        bStn10Txt= SMCUtility.createIntegerTextField();
        bStn11Txt= SMCUtility.createIntegerTextField();  //Yuha 07 04 2026 bridge
        bStn12Txt= SMCUtility.createIntegerTextField();
        bStn13Txt= SMCUtility.createIntegerTextField();
        bStn14Txt= SMCUtility.createIntegerTextField();
        bStn15Txt= SMCUtility.createIntegerTextField();
        bStn16Txt= SMCUtility.createIntegerTextField();
        bStn17Txt= SMCUtility.createIntegerTextField();
        bStn18Txt= SMCUtility.createIntegerTextField();
        bStn19Txt= SMCUtility.createIntegerTextField();
        bStn20Txt= SMCUtility.createIntegerTextField();
        
        pieceRateRadio = new JRadioButton(BTrek.getRBString("GSPcsRate"));
        stdTimeRadio = new JRadioButton(BTrek.getRBString("GSSAM"));

        saveButton = new JButton(BTrek.getRBString("SaveButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        editButton = new JButton(BTrek.getRBString("EditButton"));
        setStationButton = new JButton(BTrek.getRBString("EditButton"));
        setStationButton.addActionListener(this);

        radioGroup = new ButtonGroup();
        radioGroup.add(pieceRateRadio);
        radioGroup.add(stdTimeRadio);

        PieceRateCB = new JComboBox();
        SAMCB = new JComboBox();
        MoneyCB = new JComboBox();
        PayRateCB = new JComboBox();
/*
        FormLayout layout = new FormLayout("20dlu, right:pref, 4dlu, 60dlu", //column
                                           "p, 1dlu, p, 1dlu, p, 6dlu, "+ //row: production line
                                           "p, 1dlu ,p, 1dlu, p, 6dlu, "+ //row: System Calculation
                                           "p, 1dlu, p, 1dlu, p, 6dlu, " + //row: Pay and Shift
                                           "p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 4dlu");
*/
                                           // 1     2           3       4   5       6     7     8     9     10         11   12      13   14      15    16
        FormLayout layout = new FormLayout("20dlu, right:pref, 4dlu, 30dlu, 8dlu, 70dlu,30dlu,15dlu,15dlu, right:pref,4dlu, 20dlu,8dlu,65dlu,right:pref, 50dlu, 10dlu, 4dlu, R:P", //column
                                           "p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, "+ //row: production line
                                           "p, 1dlu ,p, 1dlu, p, 1dlu, "+ //row: System Calculation
                                           "p, 1dlu ,p, 1dlu, p, 1dlu, "+ 
                                           "p, 1dlu, p, 1dlu, p, 1dlu, p,1dlu,p,1dlu,p"); //row: Pay and Shift
    /* FormLayout layout = new FormLayout(
    "20dlu, right:pref, 4dlu, 30dlu, 8dlu, 60dlu, 30dlu, 15dlu, 15dlu, " +
    "right:pref, 4dlu, 20dlu, 4dlu, 50dlu, fill:pref:grow, 4dlu, R:P",
    "p, 4dlu, p, 4dlu, p, 4dlu, p, 4dlu, p, 4dlu, p, 4dlu, " +
    "p, 4dlu, p, 4dlu, p, 4dlu, p"
);
*/
//                                           ", p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu");
        
//        
//          FormLayout layout = new FormLayout("20dlu, right:pref, 4dlu, 30dlu, 8dlu, 60dlu,30dlu,15dlu,15dlu, right:pref,4dlu, 20dlu,4dlu, 50dlu, 70dlu, 4dlu, R:P", //column
//                                           "p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, "+ //row: production line
//                                           "p, 1dlu ,p, 1dlu, p, 1dlu, "+ //row: System Calculation
//                                           "p, 1dlu, p, 1dlu, p, 1dlu, "+
//                                            "P, 1dlu, P, 2dlu, P, 1dlu, P, 1dlu, P, 1dlu, "+ //row: image path
//                                            "P, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu"); //row: Pay and Shift
        builder = new PanelBuilder(layout);
        builder.setDefaultDialogBorder();

        //obtain a reusable constraints object to place components in the grid
         cc = new CellConstraints();

        //fill the grid with components
        builder.addSeparator(BTrek.getRBString("GSProdLn"), cc.xywh(1, 1, 7, 1));
        builder.addLabel(BTrek.getRBString("GSProdLnNo"), cc.xy(2, 3));
        builder.add(prodLineNoTxt, cc.xywh(4, 3,1,1));

        builder.addLabel(BTrek.getRBString("GSNumStn"), cc.xy(6, 3));
        builder.add(numStationTxt, cc.xy(7, 3));
      //  builder.add(setStationButton, cc.xy(4,7));

        builder.addSeparator(BTrek.getRBString("GSPRWkS"), cc.xywh(1, 5, 7, 1));

        builder.addLabel(BTrek.getRBString("GSBasePay"), cc.xy(2, 7));
        builder.add(basicPayTxt, cc.xy(4, 7));

        builder.addLabel(BTrek.getRBString("GSShiftDur"), cc.xy(6, 7));
        builder.add(stdShiftMinTxt, cc.xy(7, 7));

        builder.addSeparator(BTrek.getRBString("GSDDL"), cc.xywh(1, 9, 7, 1));
        //builder.addLabel("Display Decimal Length" , cc.xy(2,19) );
        builder.addLabel(BTrek.getRBString("GSDDPcsRate"), cc.xy(2,11) );
        builder.add(PieceRateCB, cc.xy(4,11) );
        builder.addLabel(BTrek.getRBString("GSDDSAM"), cc.xy(6,11) );
        builder.add(SAMCB, cc.xy(7,11));
        builder.addLabel(BTrek.getRBString("GSDDMoney"), cc.xy(6,13) );
        builder.add(MoneyCB, cc.xy(7,13) );
        builder.addLabel(BTrek.getRBString("GSDDPayRate"), cc.xy(2,13) );
        builder.add(PayRateCB, cc.xy(4,13) );
        Hidepicerate = new JCheckBox(BTrek.getRBString("GSHidepiecerate"));
        builder.add(Hidepicerate, cc.xywh(1,11,1,1));
        HidetotalPay=new JCheckBox(BTrek.getRBString("GSHidepiecerate"));
        builder.add(HidetotalPay, cc.xywh(1,13,1,1));
        

        iconPathTxt = new JTextField();
        designPathTxt = new JTextField();
        empPathTxt = new JTextField();
        DBBkupPathTxt = new JTextField();
        facNameTxt = new JTextField();
        facAddrTxt = new JTextField();
        EMP_IN_OUTTxt =  new JTextField();
        activationKeyTxt = new JTextField();

//        comCB = new JComboBox();

        autoBkUpChkB = new JCheckBox(BTrek.getRBString("GSAutoBackup"));
        
        builder.addSeparator(BTrek.getRBString("GSSysCalc"), cc.xywh(9, 1, 9, 1));

       // builder.add(pieceRateRadio, cc.xywh(7, 3, 6, 1));
        //builder.add(stdTimeRadio, cc.xywh(7, 5, 6, 1)); 
        builder.add(pieceRateRadio, cc.xy(10, 3));
        builder.add(stdTimeRadio, cc.xywh(12, 3, 4, 1));  
        builder.addSeparator(BTrek.getRBString("GSDBBackup"), cc.xywh(9,5,9,1));
        builder.addLabel(BTrek.getRBString("GSDBBackupPath"), cc.xy(10,7));
        builder.add(DBBkupPathTxt, cc.xywh(12,7,4,1));
        builder.add(autoBkUpChkB, cc.xywh(10,9,6,1));
        //builder.add(Hidepicerate, cc.xywh(1,17,6,1));

//        builder.addSeparator(BTrek.getRBString("GSCAN"), cc.xywh(6,13,7,1));
//        builder.addLabel(BTrek.getRBString("GSComPort"), cc.xy(7,15));
//        builder.add(comCB, cc.xywh(9,15,4,1));

        builder.addSeparator(BTrek.getRBString("GSFacDetails"), cc.xywh(9,11,9,1));
        builder.addLabel(BTrek.getRBString("GSFacName"), cc.xy(10,13));
        builder.add(facNameTxt, cc.xywh(12,13,2,1));
        builder.addLabel(BTrek.getRBString("GSFacAddr"), cc.xy(14,13));
        builder.add(facAddrTxt, cc.xywh(15,13,2,1));

       
        
        SMCUtility.CheckTextFieldForComma(facNameTxt);
        SMCUtility.CheckTextFieldForComma(facAddrTxt);
        
//        QCStnTxt = new JTextField();
//        QCStn1Txt = new JTextField();
//        QCStn2Txt = new JTextField();
//        QCStn3Txt = new JTextField();
//        QCStn4Txt = new JTextField();
 //       Inspectiontxt= new JTextField();
  //      Inspection1txt= new JTextField();
       HideDay = new JCheckBox(BTrek.getRBString("HDDBHideDay"));
       HideDay.addActionListener(this);
        
        builder.addSeparator(BTrek.getRBString("GSHLStn"), cc.xywh(1, 15, 17, 1));
        builder.addLabel(BTrek.getRBString("GSHLQCStn"), cc.xy(10,17));
//        builder.add(QCStnTxt, cc.xy(4,29));
        builder.add(QCStn1Txt, cc.xy(12,17));
        builder.add(QCStn2Txt, cc.xy(12,19));
        builder.add(QCStn3Txt, cc.xy(12,21)); //Fiza 211025 Added QC
        builder.add(QCStn4Txt, cc.xy(12,23));
        
//        builder.addLabel(BTrek.getRBString("GSHLQCStn"), cc.xy(2,29));
////        builder.add(QCStnTxt, cc.xy(4,29));
//        builder.add(QCStn1Txt, cc.xy(4,29));
//        builder.add(QCStn2Txt, cc.xy(4,31));
        
        builder.addSeparator(BTrek.getRBString("GSActivationKey"), cc.xywh(1,25,17,1)); //21 -> 25  //Yuha 08 04 24
        builder.addLabel(BTrek.getRBString("GSActivationKey"), cc.xy(2,27));
        builder.add(activationKeyTxt, cc.xywh(4,27,6,1));// 23-> 27  4-> 6
        
//         builder.addSeparator(BTrek.getRBString("GSActivationKey"), cc.xywh(9,17,7,1));
//        builder.addLabel(BTrek.getRBString("GSActivationKey"), cc.xy(10,19));
//        builder.add(activationKeyTxt, cc.xywh(12,19,4,1));
//        builder.add(QCStn3Txt, cc.xy(4,33));
       // builder.add(QCStn4Txt, cc.xy(4,35));
        builder.addLabel(BTrek.getRBString("GSHLINSStn"), cc.xy(14,17) );
        builder.add(Inspectiontxt, cc.xywh(15,17,3,1));
        builder.add(HideDay, cc.xywh(14,19,1,1)); 
        
//        OLStn1Txt = new JTextField();
//        OLStn2Txt = new JTextField();
//        OLStn3Txt = new JTextField();
//        OLStn4Txt = new JTextField();      
        OLStn1CB = new JComboBox();
        OLStn2CB = new JComboBox();
//        OLStn3CB = new JComboBox();
//        OLStn4CB = new JComboBox(); 
        chkNormal=new JCheckBox("Normal");
        chkBridge=new JCheckBox("Bridge");
        chkBuffer=new JCheckBox("Buffer");
        
        chkNormal.addActionListener(this); 
        chkBridge.addActionListener(this); 
        chkBuffer.addActionListener(this); 

        builder.addLabel(BTrek.getRBString("GSHLOLStn"), cc.xy(2,17) );
        
        builder.add(OLStn1Txt, cc.xywh(4,17,1,1) );
        builder.add(OLStn1CB, cc.xywh(6,17,1,1) );
        
        builder.add(OLStn2Txt, cc.xywh(4,19,1,1) );
        builder.add(OLStn2CB, cc.xywh(6,19,1,1) );
  
        builder.addSeparator("Setup Options", cc.xywh(1, 29, 17, 1)); //25 -> 29 Yuha 08 04 24
        builder.add(chkNormal, cc.xywh(2,31,3,1));   // span columns 2¨C4
        builder.add(chkBridge, cc.xywh(5,31,3,1));   // span 5¨C7
        builder.add(chkBuffer, cc.xywh(8,31,3,1));   // span 8¨C10
        
        
        if(BTrek.SetupType_Bridge) 
        builder.addSeparator(BTrek.getRBString("GSBridgeSetup"), cc.xywh(1, 33, 17, 1)); //Yuha 29 - 33 08 04 24
  //     builder.addSeparator(BTrek.getRBString("GSBridgeSetup")+"buffer", cc.xywh(1, 26, 13, 1));

       /* layoutBridge = new FormLayout("4dlu, 72dlu, R:P, 15dlu, 90dlu, 35dlu, 68dlu, 6dlu, 15dlu, 90dlu, 4dlu, R:P", //column
                                            "P, 1dlu, P, 2dlu, P, 1dlu, P, 1dlu, P, 1dlu,"+ //row: image path
                                            "P, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 4dlu");*/
               layoutBridge = new FormLayout("4dlu, 72dlu, R:P, 15dlu, 80dlu, 35dlu, 68dlu, 6dlu, 15dlu, 80dlu, 4dlu, R:P", //column
                                            "P, 1dlu, P, 2dlu, P, 1dlu, P, 1dlu, P, 1dlu,"+ //row: image path
                                            "P, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 4dlu");
//                                            "P, 1dlu, P, 1dlu, P, 6dlu, "+ //row: database backup path
//                                            "P, 1dlu, P, 6dlu, "+  //row: RFID Reader Port
//                                            "P, 4dlu, P, 1dlu, P, 6dlu,"+  //row: factory details
//                                            "P, 1dlu"); //row: activation key
        
       // PanelBuilder builderBuffer = new PanelBuilder(layoutBridge);
        builderBridge12 = new PanelBuilder(layoutBridge);
        builderBridge34 = new PanelBuilder(layoutBridge);
        builderBridge56 = new PanelBuilder(layoutBridge);
        builderBridge78 = new PanelBuilder(layoutBridge);
        builderBridge910 = new PanelBuilder(layoutBridge); //Fiza 301025 add Bridge
        builderBridge1112 = new PanelBuilder(layoutBridge); //YUHA add Bridge
        builderBridge1314 = new PanelBuilder(layoutBridge); //YUHA add Bridge
        builderBridge1516 = new PanelBuilder(layoutBridge); //YUHA add Bridge
        builderBridge1718 = new PanelBuilder(layoutBridge); //YUHA add Bridge
        builderBridge1920 = new PanelBuilder(layoutBridge); //YUHA add Bridge
       // bStn1Txt = new JTextField();
        ipStn1Txt = new JTextField();        
        builderBridge12.addLabel(BTrek.getRBString("GSBridgeStn1"), cc.xy(2,1));
        builderBridge12.add(bStn1Txt, cc.xywh(4,1,1,1));
        builderBridge12.addLabel(BTrek.getRBString("GSBridgeIPStn1"), cc.xy(2,3) );
        builderBridge12.add(ipStn1Txt, cc.xywh(4,3,2,1) );
       // bStn2Txt = new JTextField();
        ipStn2Txt = new JTextField();
        builderBridge12.addLabel(BTrek.getRBString("GSBridgeStn2"), cc.xy(7,1));
        builderBridge12.add(bStn2Txt, cc.xywh(9,1,1,1));
        builderBridge12.addLabel(BTrek.getRBString("GSBridgeIPStn2"), cc.xy(7,3) );
        builderBridge12.add(ipStn2Txt, cc.xywh(9,3,2,1) );   
        
       // bStn3Txt = new JTextField();
        ipStn3Txt = new JTextField();
       // bStn4Txt = new JTextField();
        ipStn4Txt = new JTextField();
        builderBridge34.addLabel(BTrek.getRBString("GSBridgeStn3"), cc.xy(2,1));
        builderBridge34.add(bStn3Txt, cc.xywh(4,1,1,1));
        builderBridge34.addLabel(BTrek.getRBString("GSBridgeIPStn3"), cc.xy(2,3) );
        builderBridge34.add(ipStn3Txt, cc.xywh(4,3,2,1) );
        builderBridge34.addLabel(BTrek.getRBString("GSBridgeStn4"), cc.xy(7,1));
        builderBridge34.add(bStn4Txt, cc.xywh(9,1,1,1));
        builderBridge34.addLabel(BTrek.getRBString("GSBridgeIPStn4"), cc.xy(7,3) );
        builderBridge34.add(ipStn4Txt, cc.xywh(9,3,2,1) ); 
        
       // bStn5Txt = new JTextField();
        ipStn5Txt = new JTextField();
       // bStn6Txt = new JTextField();
        ipStn6Txt = new JTextField();
        builderBridge56.addLabel(BTrek.getRBString("GSBridgeStn5"), cc.xy(2,1));
        builderBridge56.add(bStn5Txt, cc.xywh(4,1,1,1));
        builderBridge56.addLabel(BTrek.getRBString("GSBridgeIPStn5"), cc.xy(2,3) );
        builderBridge56.add(ipStn5Txt, cc.xywh(4,3,2,1) );
        builderBridge56.addLabel(BTrek.getRBString("GSBridgeStn6"), cc.xy(7,1));
        builderBridge56.add(bStn6Txt, cc.xywh(9,1,1,1));
        builderBridge56.addLabel(BTrek.getRBString("GSBridgeIPStn6"), cc.xy(7,3) );
        builderBridge56.add(ipStn6Txt, cc.xywh(9,3,2,1) ); 
        
       // bStn7Txt = new JTextField();
        ipStn7Txt = new JTextField();
       // bStn8Txt = new JTextField();
        ipStn8Txt = new JTextField();
        builderBridge78.addLabel(BTrek.getRBString("GSBridgeStn7"), cc.xy(2,1));
        builderBridge78.add(bStn7Txt, cc.xywh(4,1,1,1));
        builderBridge78.addLabel(BTrek.getRBString("GSBridgeIPStn7"), cc.xy(2,3) );
        builderBridge78.add(ipStn7Txt, cc.xywh(4,3,2,1) );
        builderBridge78.addLabel(BTrek.getRBString("GSBridgeStn8"), cc.xy(7,1));
        builderBridge78.add(bStn8Txt, cc.xywh(9,1,1,1));
        builderBridge78.addLabel(BTrek.getRBString("GSBridgeIPStn8"), cc.xy(7,3) );
        builderBridge78.add(ipStn8Txt, cc.xywh(9,3,2,1) );   
        
        ipStn9Txt = new JTextField(); //Fiza 301025 add Bridge
        ipStn10Txt = new JTextField();
        builderBridge910.addLabel(("Bridge Station 9"), cc.xy(2,1));
        builderBridge910.add(bStn9Txt, cc.xywh(4,1,1,1));
        builderBridge910.addLabel(("IP address Station 9"), cc.xy(2,3) );
        builderBridge910.add(ipStn9Txt, cc.xywh(4,3,2,1) );
        builderBridge910.addLabel(("Bridge Station 10"), cc.xy(7,1));
        builderBridge910.add(bStn10Txt, cc.xywh(9,1,1,1));
        builderBridge910.addLabel(("IP address Station 10"), cc.xy(7,3) );
        builderBridge910.add(ipStn10Txt, cc.xywh(9,3,2,1) ); 
        
        ipStn11Txt = new JTextField(); //Yuha 07 04  add Bridge
        ipStn12Txt = new JTextField();
        builderBridge1112.addLabel(("Bridge Station 11"), cc.xy(2,1));
        builderBridge1112.add(bStn11Txt, cc.xywh(4,1,1,1));
        builderBridge1112.addLabel(("IP address Station 11"), cc.xy(2,3) );
        builderBridge1112.add(ipStn11Txt, cc.xywh(4,3,2,1) );
        builderBridge1112.addLabel(("Bridge Station 12"), cc.xy(7,1));
        builderBridge1112.add(bStn12Txt, cc.xywh(9,1,1,1));
        builderBridge1112.addLabel(("IP address Station 12"), cc.xy(7,3) );
        builderBridge1112.add(ipStn12Txt, cc.xywh(9,3,2,1) );
        
        ipStn13Txt = new JTextField(); //Yuha 07 04 add Bridge
        ipStn14Txt = new JTextField();
        builderBridge1314.addLabel(("Bridge Station 13"), cc.xy(2,1));
        builderBridge1314.add(bStn13Txt, cc.xywh(4,1,1,1));
        builderBridge1314.addLabel(("IP address Station 13"), cc.xy(2,3) );
        builderBridge1314.add(ipStn13Txt, cc.xywh(4,3,2,1) );
        builderBridge1314.addLabel(("Bridge Station 14"), cc.xy(7,1));
        builderBridge1314.add(bStn14Txt, cc.xywh(9,1,1,1));
        builderBridge1314.addLabel(("IP address Station 14"), cc.xy(7,3) );
        builderBridge1314.add(ipStn14Txt, cc.xywh(9,3,2,1) );
        
        ipStn15Txt = new JTextField(); //Fiza 301025 add Bridge
        ipStn16Txt = new JTextField();
        builderBridge1516.addLabel(("Bridge Station 15"), cc.xy(2,1));
        builderBridge1516.add(bStn15Txt, cc.xywh(4,1,1,1));
        builderBridge1516.addLabel(("IP address Station 15"), cc.xy(2,3) );
        builderBridge1516.add(ipStn15Txt, cc.xywh(4,3,2,1) );
        builderBridge1516.addLabel(("Bridge Station 16"), cc.xy(7,1));
        builderBridge1516.add(bStn16Txt, cc.xywh(9,1,1,1));
        builderBridge1516.addLabel(("IP address Station 16"), cc.xy(7,3) );
        builderBridge1516.add(ipStn16Txt, cc.xywh(9,3,2,1) );
        
        ipStn17Txt = new JTextField(); //Fiza 301025 add Bridge
        ipStn18Txt = new JTextField();
        builderBridge1718.addLabel(("Bridge Station 17"), cc.xy(2,1));
        builderBridge1718.add(bStn17Txt, cc.xywh(4,1,1,1));
        builderBridge1718.addLabel(("IP address Station 17"), cc.xy(2,3) );
        builderBridge1718.add(ipStn17Txt, cc.xywh(4,3,2,1) );
        builderBridge1718.addLabel(("Bridge Station 18"), cc.xy(7,1));
        builderBridge1718.add(bStn18Txt, cc.xywh(9,1,1,1));
        builderBridge1718.addLabel(("IP address Station 18"), cc.xy(7,3) );
        builderBridge1718.add(ipStn18Txt, cc.xywh(9,3,2,1) );
        
        ipStn19Txt = new JTextField(); //Fiza 301025 add Bridge
        ipStn20Txt = new JTextField();
        builderBridge1920.addLabel(("Bridge Station 19"), cc.xy(2,1));
        builderBridge1920.add(bStn19Txt, cc.xywh(4,1,1,1));
        builderBridge1920.addLabel(("IP address Station 19"), cc.xy(2,3) );
        builderBridge1920.add(ipStn19Txt, cc.xywh(4,3,2,1) );
        builderBridge1920.addLabel(("Bridge Station 20"), cc.xy(7,1));
        builderBridge1920.add(bStn20Txt, cc.xywh(9,1,1,1));
        builderBridge1920.addLabel(("IP address Station 20"), cc.xy(7,3) );
        builderBridge1920.add(ipStn20Txt, cc.xywh(9,3,2,1) );
        
        bridge12 = new JPanel();
        bridge34 = new JPanel();
        bridge56 = new JPanel();
        bridge78 = new JPanel();
        bridge910 = new JPanel(); //Fiza 301025 add Bridge
        bridge1112 = new JPanel();
        bridge1314 = new JPanel();
        bridge1516 = new JPanel();
        bridge1718 = new JPanel();
        bridge1920 = new JPanel();
        bridge12.add(builderBridge12.getPanel(), BorderLayout.NORTH);
        bridge34.add(builderBridge34.getPanel(), BorderLayout.NORTH);
        bridge56.add(builderBridge56.getPanel(), BorderLayout.NORTH);
        bridge78.add(builderBridge78.getPanel(), BorderLayout.NORTH);
        bridge910.add(builderBridge910.getPanel(), BorderLayout.NORTH); //Fiza 301025 add Bridge
        bridge1112.add(builderBridge1112.getPanel(), BorderLayout.NORTH);
        bridge1314.add(builderBridge1314.getPanel(), BorderLayout.NORTH);
        bridge1516.add(builderBridge1516.getPanel(), BorderLayout.NORTH);
        bridge1718.add(builderBridge1718.getPanel(), BorderLayout.NORTH);
        bridge1920.add(builderBridge1920.getPanel(), BorderLayout.NORTH);
        
        tab = new JTabbedPane();
        tab.add(BTrek.getRBString("GSBridge1&2"),bridge12);
        tab.add(BTrek.getRBString("GSBridge3&4"),bridge34);
        tab.add(BTrek.getRBString("GSBridge5&6"),bridge56);
        tab.add(BTrek.getRBString("GSBridge7&8"),bridge78);
        tab.add(("Bridge 9 and 10"),bridge910); //Fiza 301025 add Bridge
        tab.add(("Bridge 11 and 12"),bridge1112); //Fiza 301025 add Bridge
        tab.add(("Bridge 13 and 14"),bridge1314); //Fiza 301025 add Bridge
        tab.add(("Bridge 15 and 16"),bridge1516); //Fiza 301025 add Bridge
        tab.add(("Bridge 17 and 18"),bridge1718); //Fiza 301025 add Bridge
        tab.add(("Bridge 19 and 20"),bridge1920); //Fiza 301025 add Bridge
        
//        tab.setBounds(new Rectangle(80,50,300,300));
//        tab.setPreferredSize(new Dimension(100, 100));
        SMCUtility.CheckTextFieldForComma(ipStn1Txt);
        SMCUtility.CheckTextFieldForComma(ipStn2Txt);
        SMCUtility.CheckTextFieldForComma(ipStn3Txt);
        SMCUtility.CheckTextFieldForComma(ipStn4Txt);
        SMCUtility.CheckTextFieldForComma(ipStn5Txt);
        SMCUtility.CheckTextFieldForComma(ipStn6Txt);
        SMCUtility.CheckTextFieldForComma(ipStn7Txt);
        SMCUtility.CheckTextFieldForComma(ipStn8Txt);
        SMCUtility.CheckTextFieldForComma(ipStn9Txt); //Fiza 301025 add Bridge
        SMCUtility.CheckTextFieldForComma(ipStn10Txt);
        SMCUtility.CheckTextFieldForComma(ipStn11Txt);
        SMCUtility.CheckTextFieldForComma(ipStn12Txt);
        SMCUtility.CheckTextFieldForComma(ipStn13Txt);
        SMCUtility.CheckTextFieldForComma(ipStn14Txt);
        SMCUtility.CheckTextFieldForComma(ipStn15Txt);
        SMCUtility.CheckTextFieldForComma(ipStn16Txt);
        SMCUtility.CheckTextFieldForComma(ipStn17Txt);
        SMCUtility.CheckTextFieldForComma(ipStn18Txt);
        SMCUtility.CheckTextFieldForComma(ipStn19Txt); //Yuha 07 04 2026 add Bridge
        SMCUtility.CheckTextFieldForComma(ipStn20Txt);
      //    JTextField InbuffStnTxt, OutbuffStnTxt, RetbuffStnTxt, LoopbuffStnTxt, StnTxt;
    //JRadioButton LoadRadio,UnloadRadio;
        FormLayout layoutBuffer = new FormLayout("4dlu, 68dlu, R:P, 10dlu, 90dlu, 35dlu, 68dlu, 6dlu, 10dlu, 90dlu, 4dlu, R:P", //column
                                            "P, 1dlu, P, 2dlu, P, 1dlu, P, 1dlu, P, 1dlu,"+ //row: image path
                                            "P, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 4dlu");
//                                            "P, 1dlu, P, 1dlu, P, 6dlu, "+ //row: database backup path
//                                            "P, 1dlu, P, 6dlu, "+  //row: RFID Reader Port
//                                            "P, 1dlu, P, 1dlu, P, 6dlu,"+  //row: factory details
//                                            "P, 1dlu"); //row: activation key
        
        PanelBuilder builderBuffer = new PanelBuilder(layoutBuffer);
        builderBuffer.addSeparator(BTrek.getRBString("GSBufferSetup"), cc.xywh(2, 1, 11, 1));
        LoadRadio = new JRadioButton("Loading");
        UnloadRadio = new JRadioButton("Unloading");
        BothRadio = new JRadioButton("Both"); //added fiza 160621
        InbuffStnTxt = new JTextField();
        OutbuffStnTxt = new JTextField();
        RetbuffStnTxt = new JTextField();
        LoopbuffStnTxt = new JTextField();
        StnTxt = new JTextField();
        radioBufGroup = new ButtonGroup();
        radioBufGroup.add(LoadRadio);
        radioBufGroup.add(UnloadRadio);
        radioBufGroup.add(BothRadio); //added fiza 160621
        builderBuffer.addLabel("Buffer In Stn", cc.xy(2,3)); //StnTxt,LoopbuffStnTxt,RetbuffStnTxt,OutbuffStnTxt,InbuffStnTxt,UnloadRadio,LoadRadio
        builderBuffer.add(InbuffStnTxt, cc.xywh(4,3,2,1));
        builderBuffer.addLabel("Buffer Out Stn", cc.xy(7,3));
        builderBuffer.add(OutbuffStnTxt, cc.xywh(9,3,2,1));
        builderBuffer.addLabel("Buffer Return Stn", cc.xy(2,5));
        builderBuffer.add(RetbuffStnTxt, cc.xywh(4,5,2,1));
        builderBuffer.addLabel("Buffer Loop Stn", cc.xy(7,5));
        builderBuffer.add(LoopbuffStnTxt, cc.xywh(9,5,2,1));
        builderBuffer.add(LoadRadio, cc.xywh(2,7,2,1));
        builderBuffer.add(UnloadRadio, cc.xywh(4,7,2,1));
        builderBuffer.add(BothRadio, cc.xywh(6, 7, 2, 1)); //added fiza 160621
        builderBuffer.addLabel("By Pass Stn", cc.xy(7,7));
        builderBuffer.add(StnTxt, cc.xywh(9,7,2,1));
//        bridge.add(tab,BorderLayout.CENTER);
         bufferPanel = new  JPanel(new BorderLayout());
         if(BTrek.SetupType_Bridge) 
           //bufferPanel.add(tab,BorderLayout.NORTH);
             bufferPanel.add(tab, BorderLayout.CENTER);
             //builder.add(setupPanel, cc.xywh(1, 34, 17, 10)); // increase row span
         if(BTrek.SetupType_Buffer)
           bufferPanel.add(builderBuffer.getPanel(),BorderLayout.SOUTH);
        // ----------- create Button bar --------------------
        JPanel buttonBar = ButtonBarFactory.buildRightAlignedBar(editButton, saveButton, cancelButton,closeButton);
        
        buttonBar.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                                               new EmptyBorder(10,10,10,10)));
        buttonBar.setBackground(new Color(220,215,200));

        setupPanel = new JPanel(new BorderLayout());
       // JPanel setupPanel1 = new JPanel(new BorderLayout());
//        setupPanel.add(builder.getPanel(), BorderLayout.WEST);
//        setupPanel.add(builder2.getPanel(), BorderLayout.CENTER);
        setupPanel.add(builder.getPanel(), BorderLayout.NORTH);
        setupPanel.add(bufferPanel,BorderLayout.CENTER);
      //  setupPanel.add(builderBuffer.getPanel(),BorderLayout.CENTER);
        setupPanel.add(buttonBar, BorderLayout.SOUTH);
        
//        setupPanel.add(builder3.getPanel(), BorderLayout.CENTER);
//        setupPanel.add(builder4.getPanel(), BorderLayout.SOUTH);
        
        
//        JPanel entirePanel = new JPanel();t());
	

//        entirePanel.add(setupPanel, BorderLayout.CENTER);
//        entirePanel.add(builder3.getPanel(), BorderLayout.SOUTH);

        contentPane.add(setupPanel);
       // contentPane.add(setupPanel1);
    }
    
    
//    private void displayGlobalInitial(){
//
//        loadLocalSettingInitial();
//
//        if(BTrek.getProductionLine().equals("-1")){ //not initial
//            prodLineNoTxt.setText("");
//            numStationTxt.setText("");
//            basicPayTxt.setText("");
//            stdShiftMinTxt.setText("");
//            pieceRateRadio.setSelected(true);
//            LoadRadio.setSelected(true);
//           
//            
////            QCStnTxt.setText("0");
//            QCStn1Txt.setText("");
//            QCStn2Txt.setText("");
////            QCStn3Txt.setText("");
////            QCStn4Txt.setText("");
//            Inspectiontxt.setText("");
//            OLStn1Txt.setText("");
//            OLStn2Txt.setText("");
////            OLStn3Txt.setText("");
////            OLStn4Txt.setText("");
//            bStn1Txt.setText("0");
//            bStn2Txt.setText("0");
//            bStn3Txt.setText("0");
//            bStn4Txt.setText("0");
//            bStn5Txt.setText("0");
//            bStn6Txt.setText("0");
//            bStn7Txt.setText("0");
//            bStn8Txt.setText("0");
//            ipStn1Txt.setText("000.000.000.000");
//            ipStn2Txt.setText("000.000.000.000");
//            ipStn3Txt.setText("000.000.000.000");
//            ipStn4Txt.setText("000.000.000.000");
//            ipStn5Txt.setText("000.000.000.000");
//            ipStn6Txt.setText("000.000.000.000");
//            ipStn7Txt.setText("000.000.000.000");
//            ipStn8Txt.setText("000.000.000.000");
//            InbuffStnTxt.setText("");
//            OutbuffStnTxt.setText("");
//            RetbuffStnTxt.setText("");
//            LoopbuffStnTxt.setText("");
//            StnTxt.setText("");
//        }
//        else{
//           
//            prodLineNoTxt.setText(BTrek.getProductionLine());
//            //prodLineNoTxt.setText("5");
//            numStationTxt.setText(BTrek.getNumStation());
////            numStationTxt.setText(Integer.toString(BTrek.getNumStation()));
//            //BigDecimal.valueOf(a).toPlainString())
//            //basicPayTxt.setText((Double.toString(BTrek.getBasicPay())));
//            basicPayTxt.setText(BigDecimal.valueOf(BTrek.getBasicPay()).toPlainString());
//            //basicPayTxt.setText(BASICPAY);
//            stdShiftMinTxt.setText(Integer.toString(BTrek.getShiftTimeMin()));
//            OutbuffStnTxt.setText(BTrek.getOutbuffstns());
//            InbuffStnTxt.setText(BTrek.getInbuffstns());
//            RetbuffStnTxt.setText(BTrek.getReturn_buffstns());
//            LoopbuffStnTxt.setText(BTrek.getLoop_buffstns());
//            StnTxt.setText(BTrek.getLoad_unload_stns());
//            //            InbuffStnTxt, OutbuffStnTxt, RetbuffStnTxt, LoopbuffStnTxt, StnTxt;
////    JRadioButton LoadRadio,UnloadRadio;
//            if("NORMAL".equals(BTrek.getBuf_Type()))
//                LoadRadio.setSelected(true);
//            else /*if(BTrek.getBuf_Type() == "UNLOAD")*/
//                UnloadRadio.setSelected(true);
//           
//            if(BTrek.getCalCode() == BTrek.PIECE_RATE){
//                pieceRateRadio.setSelected(true);
//            }
//            else if (BTrek.getCalCode() == BTrek.STANDARD_TIME){
//                stdTimeRadio.setSelected(true);
//            }
//            else {
//                System.out.println("Error in the Global Setting -- No existing CalcCode: "+
//                                   BTrek.getCalCode());
//                System.exit(1);
//            }
//            /*            
//            prodLineNoTxt.setEditable(false);
//            numStationTxt.setEditable(false);
//            basicPayTxt.setEditable(false);
//            stdShiftMinTxt.setEditable(false);
//            pieceRateRadio.setSelected(false);
//            stdTimeRadio.setSelected(false);
//            */
//             LoadRadio.setEnabled(true);
//             UnloadRadio.setEnabled(true);
//            pieceRateRadio.setEnabled(true);
//            stdTimeRadio.setEnabled(true);
//            
////            QCStnTxt.setText(Integer.toString(BTrek.getQCStation()));
//          //  basicPayTxt.setText(Double.toString(BTrek.getBasicPay()));
//            basicPayTxt.setText(BigDecimal.valueOf(BTrek.getBasicPay()).toPlainString());
//           // basicPayTxt.setText(BASICPAY);
//            if(inspectionstation.equals("0")){
//              Inspectiontxt.setText(""); 
//            }else{
//              Inspectiontxt.setText(inspectionstation);
//            }
//            
//            if(BTrek.getQCStation1() == -1){ 
//              QCStn1Txt.setText("");}
//          else{
//              QCStn1Txt.setText(Integer.toString(BTrek.getQCStation1()));}
//          if(BTrek.getQCStation2() == -1){ 
//              QCStn2Txt.setText("");}
//          else{  
//              QCStn2Txt.setText(Integer.toString(BTrek.getQCStation2()));}
////          if(BTrek.getQCStation3() == -1){  
////              QCStn3Txt.setText("");}
////          else{
////              QCStn3Txt.setText(Integer.toString(BTrek.getQCStation3()));}
////          if(BTrek.getQCStation4() == -1){ 
////              QCStn4Txt.setText("");}
////          else{
////              QCStn4Txt.setText(Integer.toString(BTrek.getQCStation4()));}
//            /*QCStn1Txt.setText(Integer.toString(BTrek.getQCStation1()));
//            QCStn2Txt.setText(Integer.toString(BTrek.getQCStation2()));
//            QCStn3Txt.setText(Integer.toString(BTrek.getQCStation3()));
//            QCStn4Txt.setText(Integer.toString(BTrek.getQCStation4()));
//            
//            OLStn1Txt.setText(Integer.toString(BTrek.getOLStn1()));
//            OLStn2Txt.setText(Integer.toString(BTrek.getOLStn2()));
//            OLStn3Txt.setText(Integer.toString(BTrek.getOLStn3()));
//            OLStn4Txt.setText(Integer.toString(BTrek.getOLStn4()));*/
//           if(BTrek.getOLStn1()== -1)
//          { OLStn1Txt.setText("");}
//          else{
//            OLStn1Txt.setText(Integer.toString(BTrek.getOLStn1()));}
//          if(BTrek.getOLStn2()== -1)
//          { OLStn2Txt.setText("");}
//          else{
//            OLStn2Txt.setText(Integer.toString(BTrek.getOLStn2()));}
////          if(BTrek.getOLStn3()== -1)
////          { OLStn3Txt.setText("");}
////          else{
////            OLStn3Txt.setText(Integer.toString(BTrek.getOLStn3()));}
////          if(BTrek.getOLStn4()== -1)
////          { OLStn4Txt.setText("");}
////          else{
////            OLStn4Txt.setText(Integer.toString(BTrek.getOLStn4()));}
//            
//            Vector OverLoadStationComboBox = new Vector();
//            //OverLoadStationComboBox.add("Normal");
//            //OverLoadStationComboBox.add("Auto Collection");
//            OverLoadStationComboBox.add(BTrek.getRBString("GSnormal"));
//            OverLoadStationComboBox.add(BTrek.getRBString("GSautocollect"));
//            OLStn1CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
//            OLStn2CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
////            OLStn3CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
////            OLStn4CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
//            
//            OLStn1CB.setSelectedItem(BTrek.getOLStn1Type());
//            OLStn1CB.setEnabled(true);
//            OLStn2CB.setSelectedItem(BTrek.getOLStn2Type());
//            OLStn2CB.setEnabled(true);
////            OLStn3CB.setSelectedItem(BTrek.getOLStn3Type());
////            OLStn3CB.setEnabled(true);
////            OLStn4CB.setSelectedItem(BTrek.getOLStn4Type());
////            OLStn4CB.setEnabled(true);
//
//            Vector DecimalPlace = new Vector();
//            DecimalPlace.add("0");
//            DecimalPlace.add("1");
//            DecimalPlace.add("2");
//            DecimalPlace.add("3");
//            DecimalPlace.add("4");
//            PieceRateCB.setModel(new DefaultComboBoxModel(DecimalPlace));
//            PieceRateCB.setEnabled(true);
//            if(chbox_hideday.equals("Y"))
//                HideDay.setSelected(true);
//            else
//                HideDay.setSelected(false);
//            bStn1Txt.setText(Integer.toString(BTrek.getBStn1()));
//            bStn2Txt.setText(Integer.toString(BTrek.getBStn2()));
//            bStn3Txt.setText(Integer.toString(BTrek.getBStn3()));
//            bStn4Txt.setText(Integer.toString(BTrek.getBStn4()));
//            bStn5Txt.setText(Integer.toString(BTrek.getBStn5()));
//            bStn6Txt.setText(Integer.toString(BTrek.getBStn6()));
//            bStn7Txt.setText(Integer.toString(BTrek.getBStn7()));
//            bStn8Txt.setText(Integer.toString(BTrek.getBStn8()));
//            ipStn1Txt.setText((BTrek.getIPStn1()));
//            ipStn2Txt.setText((BTrek.getIPStn2()));
//            ipStn3Txt.setText((BTrek.getIPStn3()));
//            ipStn4Txt.setText((BTrek.getIPStn4()));
//            ipStn5Txt.setText((BTrek.getIPStn5()));
//            ipStn6Txt.setText((BTrek.getIPStn6()));
//            ipStn7Txt.setText((BTrek.getIPStn7()));
//            ipStn8Txt.setText((BTrek.getIPStn8()));
//        }
//        
//    }
    
    
private void displayGlobalInitial(){

        loadLocalSettingInitial();

        if(BTrek.getProductionLine().equals("-1")){ //not initial
            prodLineNoTxt.setText("");
            numStationTxt.setText("");
            basicPayTxt.setText("");
            stdShiftMinTxt.setText("");
            pieceRateRadio.setSelected(true);
            LoadRadio.setSelected(true);
           
            
//            QCStnTxt.setText("0");
            QCStn1Txt.setText("");
            QCStn2Txt.setText("");
            QCStn3Txt.setText(""); //Fiza 211025 Added QC
            QCStn4Txt.setText("");
            Inspectiontxt.setText("");
            OLStn1Txt.setText("");
            OLStn2Txt.setText("");
//            OLStn3Txt.setText("");
//            OLStn4Txt.setText("");
            bStn1Txt.setText("0");
            bStn2Txt.setText("0");
            bStn3Txt.setText("0");
            bStn4Txt.setText("0");
            bStn5Txt.setText("0");
            bStn6Txt.setText("0");
            bStn7Txt.setText("0");
            bStn8Txt.setText("0");
            bStn9Txt.setText("0"); //Fiza 301025 add Bridge
            bStn10Txt.setText("0");
            bStn11Txt.setText("0");
            bStn12Txt.setText("0");
            bStn13Txt.setText("0");
            bStn14Txt.setText("0");
            bStn15Txt.setText("0");
            bStn16Txt.setText("0");
            bStn17Txt.setText("0");
            bStn18Txt.setText("0");
            bStn19Txt.setText("0"); 
            bStn20Txt.setText("0");
            ipStn1Txt.setText("000.000.000.000");
            ipStn2Txt.setText("000.000.000.000");
            ipStn3Txt.setText("000.000.000.000");
            ipStn4Txt.setText("000.000.000.000");
            ipStn5Txt.setText("000.000.000.000");
            ipStn6Txt.setText("000.000.000.000");
            ipStn7Txt.setText("000.000.000.000");
            ipStn8Txt.setText("000.000.000.000");
            ipStn9Txt.setText("000.000.000.000"); //Fiza 301025 add Bridge
            ipStn10Txt.setText("000.000.000.000");
            ipStn11Txt.setText("000.000.000.000");
            ipStn12Txt.setText("000.000.000.000");
            ipStn13Txt.setText("000.000.000.000");
            ipStn14Txt.setText("000.000.000.000");
            ipStn15Txt.setText("000.000.000.000");
            ipStn16Txt.setText("000.000.000.000");
            ipStn17Txt.setText("000.000.000.000");
            ipStn18Txt.setText("000.000.000.000");
            ipStn19Txt.setText("000.000.000.000"); //Yuha 070426 add Bridge
            ipStn20Txt.setText("000.000.000.000");
            InbuffStnTxt.setText("0");
            OutbuffStnTxt.setText("0");
            RetbuffStnTxt.setText("0");
            LoopbuffStnTxt.setText("0");
            StnTxt.setText("");
        }
        else{
           
            prodLineNoTxt.setText(BTrek.getProductionLine());
            //prodLineNoTxt.setText("5");
            numStationTxt.setText(BTrek.getNumStation());
//            numStationTxt.setText(Integer.toString(BTrek.getNumStation()));
            //BigDecimal.valueOf(a).toPlainString())
            //basicPayTxt.setText((Double.toString(BTrek.getBasicPay())));
            basicPayTxt.setText(BigDecimal.valueOf(BTrek.getBasicPay()).toPlainString());
            //basicPayTxt.setText(BASICPAY);
            stdShiftMinTxt.setText(Integer.toString(BTrek.getShiftTimeMin()));
            OutbuffStnTxt.setText(BTrek.getOutbuffstns());
            InbuffStnTxt.setText(BTrek.getInbuffstns());
            RetbuffStnTxt.setText(BTrek.getReturn_buffstns());
            LoopbuffStnTxt.setText(BTrek.getLoop_buffstns());
            StnTxt.setText(BTrek.getLoad_unload_stns());
            //            InbuffStnTxt, OutbuffStnTxt, RetbuffStnTxt, LoopbuffStnTxt, StnTxt;
//    JRadioButton LoadRadio,UnloadRadio;
            if("NORMAL".equals(BTrek.getBuf_Type()))
                LoadRadio.setSelected(true);
            //else /*if(BTrek.getBuf_Type() == "UNLOAD")*/
            //else if ((BTrek.getBuf_Type() == "UNLOAD"))
            //    UnloadRadio.setSelected(true);
            else if ("BUFFER".equals(BTrek.getBuf_Type())) //added fiza on 161221
                BothRadio.setSelected(true); //added fiza on 160621
            else
                UnloadRadio.setSelected(true); //added fiza on 161221
           
            if(BTrek.getCalCode() == BTrek.PIECE_RATE){
                pieceRateRadio.setSelected(true);
            }
            else if (BTrek.getCalCode() == BTrek.STANDARD_TIME){
                stdTimeRadio.setSelected(true);
            }
            else {
                System.out.println("Error in the Global Setting -- No existing CalcCode: "+
                                   BTrek.getCalCode());
                System.exit(1);
            }
            /*            
            prodLineNoTxt.setEditable(false);
            numStationTxt.setEditable(false);
            basicPayTxt.setEditable(false);
            stdShiftMinTxt.setEditable(false);
            pieceRateRadio.setSelected(false);
            stdTimeRadio.setSelected(false);
            */
             LoadRadio.setEnabled(true);
             UnloadRadio.setEnabled(true);
             BothRadio.setEnabled(true); //added fiza on 160621
            pieceRateRadio.setEnabled(true);
            stdTimeRadio.setEnabled(true);
            
//            QCStnTxt.setText(Integer.toString(BTrek.getQCStation()));
          //  basicPayTxt.setText(Double.toString(BTrek.getBasicPay()));
            basicPayTxt.setText(BigDecimal.valueOf(BTrek.getBasicPay()).toPlainString());
           // basicPayTxt.setText(BASICPAY);
            if(inspectionstation.equals("0")){
              Inspectiontxt.setText(""); 
            }else{
              Inspectiontxt.setText(inspectionstation);
            }
            
            if(BTrek.getQCStation1() == -1){ 
              QCStn1Txt.setText("");}
          else{
              QCStn1Txt.setText(Integer.toString(BTrek.getQCStation1()));}
          if(BTrek.getQCStation2() == -1){ 
              QCStn2Txt.setText("");}
          else{  
              QCStn2Txt.setText(Integer.toString(BTrek.getQCStation2()));}
                     
          if(BTrek.getQCStation3() == -1){   //Yuha 09 04 24
              QCStn3Txt.setText("");}
          else{
              QCStn3Txt.setText(Integer.toString(BTrek.getQCStation3()));}
          if(BTrek.getQCStation4() == -1){ 
              QCStn4Txt.setText("");}
          else{
              QCStn4Txt.setText(Integer.toString(BTrek.getQCStation4()));} //Yuha 09 04 24
            /*QCStn1Txt.setText(Integer.toString(BTrek.getQCStation1()));
            QCStn2Txt.setText(Integer.toString(BTrek.getQCStation2()));
            QCStn3Txt.setText(Integer.toString(BTrek.getQCStation3()));
            QCStn4Txt.setText(Integer.toString(BTrek.getQCStation4()));
            
            OLStn1Txt.setText(Integer.toString(BTrek.getOLStn1()));
            OLStn2Txt.setText(Integer.toString(BTrek.getOLStn2()));
            OLStn3Txt.setText(Integer.toString(BTrek.getOLStn3()));
            OLStn4Txt.setText(Integer.toString(BTrek.getOLStn4()));*/
           if(BTrek.getOLStn1()== -1)
          { OLStn1Txt.setText("");}
          else{
            OLStn1Txt.setText(Integer.toString(BTrek.getOLStn1()));}
          if(BTrek.getOLStn2()== -1)
          { OLStn2Txt.setText("");}
          else{
            OLStn2Txt.setText(Integer.toString(BTrek.getOLStn2()));}
//          if(BTrek.getOLStn3()== -1)
//          { OLStn3Txt.setText("");}
//          else{
//            OLStn3Txt.setText(Integer.toString(BTrek.getOLStn3()));}
//          if(BTrek.getOLStn4()== -1)
//          { OLStn4Txt.setText("");}
//          else{
//            OLStn4Txt.setText(Integer.toString(BTrek.getOLStn4()));}
            
            Vector OverLoadStationComboBox = new Vector();
            //OverLoadStationComboBox.add("Normal");
            //OverLoadStationComboBox.add("Auto Collection");
            OverLoadStationComboBox.add(BTrek.getRBString("GSnormal"));
            OverLoadStationComboBox.add(BTrek.getRBString("GSautocollect"));
            OLStn1CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
            OLStn2CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
//            OLStn3CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
//            OLStn4CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
            
            OLStn1CB.setSelectedItem(BTrek.getOLStn1Type());
            OLStn1CB.setEnabled(true);
            OLStn2CB.setSelectedItem(BTrek.getOLStn2Type());
            OLStn2CB.setEnabled(true);
//            OLStn3CB.setSelectedItem(BTrek.getOLStn3Type());
//            OLStn3CB.setEnabled(true);
//            OLStn4CB.setSelectedItem(BTrek.getOLStn4Type());
//            OLStn4CB.setEnabled(true);

            Vector DecimalPlace = new Vector();
            DecimalPlace.add("0");
            DecimalPlace.add("1");
            DecimalPlace.add("2");
            DecimalPlace.add("3");
            DecimalPlace.add("4");
            PieceRateCB.setModel(new DefaultComboBoxModel(DecimalPlace));
            PieceRateCB.setEnabled(true);
            if(chbox_hideday.equals("Y"))
                HideDay.setSelected(true);
            else
                HideDay.setSelected(false);
            bStn1Txt.setText(Integer.toString(BTrek.getBStn1()));
            bStn2Txt.setText(Integer.toString(BTrek.getBStn2()));
            bStn3Txt.setText(Integer.toString(BTrek.getBStn3()));
            bStn4Txt.setText(Integer.toString(BTrek.getBStn4()));
            bStn5Txt.setText(Integer.toString(BTrek.getBStn5()));
            bStn6Txt.setText(Integer.toString(BTrek.getBStn6()));
            bStn7Txt.setText(Integer.toString(BTrek.getBStn7()));
            bStn8Txt.setText(Integer.toString(BTrek.getBStn8()));
            bStn9Txt.setText(Integer.toString(BTrek.getBStn9())); //Fiza 301025 add Bridge
            bStn10Txt.setText(Integer.toString(BTrek.getBStn10()));
            bStn11Txt.setText(Integer.toString(BTrek.getBStn11())); //Yuha 07 04 2026 add bridge 11 - 20
            bStn12Txt.setText(Integer.toString(BTrek.getBStn12()));
            bStn13Txt.setText(Integer.toString(BTrek.getBStn13()));
            bStn14Txt.setText(Integer.toString(BTrek.getBStn14()));
            bStn15Txt.setText(Integer.toString(BTrek.getBStn15()));
            bStn16Txt.setText(Integer.toString(BTrek.getBStn16()));
            bStn17Txt.setText(Integer.toString(BTrek.getBStn17()));
            bStn18Txt.setText(Integer.toString(BTrek.getBStn18()));
            bStn19Txt.setText(Integer.toString(BTrek.getBStn19())); 
            bStn20Txt.setText(Integer.toString(BTrek.getBStn20()));   
            ipStn1Txt.setText((BTrek.getIPStn1()));
            ipStn2Txt.setText((BTrek.getIPStn2()));
            ipStn3Txt.setText((BTrek.getIPStn3()));
            ipStn4Txt.setText((BTrek.getIPStn4()));
            ipStn5Txt.setText((BTrek.getIPStn5()));
            ipStn6Txt.setText((BTrek.getIPStn6()));
            ipStn7Txt.setText((BTrek.getIPStn7()));
            ipStn8Txt.setText((BTrek.getIPStn8()));
            ipStn9Txt.setText((BTrek.getIPStn9())); //Fiza 301025 add Bridge
            ipStn10Txt.setText((BTrek.getIPStn10()));
            ipStn11Txt.setText((BTrek.getIPStn11())); // Yuha 07 04 2026 add bridge 11-20
            ipStn12Txt.setText((BTrek.getIPStn12()));
            ipStn13Txt.setText((BTrek.getIPStn13()));
            ipStn14Txt.setText((BTrek.getIPStn14()));
            ipStn15Txt.setText((BTrek.getIPStn15()));
            ipStn16Txt.setText((BTrek.getIPStn16()));
            ipStn17Txt.setText((BTrek.getIPStn17()));
            ipStn18Txt.setText((BTrek.getIPStn18()));
            ipStn19Txt.setText((BTrek.getIPStn19())); //
            ipStn20Txt.setText((BTrek.getIPStn20()));
        }
    }
    
  private void initPreStatment(){
        try{
           /* Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            Connection con =DriverManager.getConnection("jdbc:sqlserver://localhost:1433;databaseName=ONLINEBTREKDB;user=sa;password=1234;");
            Statement sm =con.createStatement();*/
            psproduction = BTrek.getDB().getPreStat(production);
            ResultSet rs = psproduction.executeQuery();
            while(rs.next())
                {
                   check_prodline = rs.getString("PRODLINE");
                   inspectionstation = rs.getString("INSPECTSTN");
                    BTrek.setProductionLine( rs.getString("PRODLINE"));   
                    BTrek.setNumStation(rs.getString("TOTALNUMSTATION"));
                    BTrek.setCalCode(rs.getString("SYSTEMTYPE").charAt(0));
                    BTrek.setBasicPay(Double.parseDouble(rs.getString("BASICPAY")));
                    //Integer.parseInt
                    BTrek.setShiftTimeMin(Integer.parseInt(rs.getString("STDSHIFTTIME")));
                    BTrek.setQCStation1(Integer.parseInt(rs.getString("QCSTN1")));
                    BTrek.setQCStation2(Integer.parseInt(rs.getString("QCSTN2")));
                    BTrek.setQCStation3(Integer.parseInt(rs.getString("QCSTN3"))); //Yuha 09 04 24
                    BTrek.setQCStation4(Integer.parseInt(rs.getString("QCSTN4")));  //Yuha 09 04 24
                    BTrek.setOLStn1(Integer.parseInt(rs.getString("OLSTN1")));
                    BTrek.setOLStn2(Integer.parseInt(rs.getString("OLSTN2")));
                    BTrek.setOLStn1Type(rs.getString("OLSTN1TYPE"));
                    BTrek.setOLStn2Type(rs.getString("OLSTN2TYPE"));
                }
              psDeclength = BTrek.getDB().getPreStat(Declength);
              psSDeclength= BTrek.getDB().getPreStat(SDeclength);
              psHDeclength= BTrek.getDB().getPreStat(HDeclength);
              psindeclength = BTrek.getDB().getPreStat(indeclength);
         }
      catch(Exception e){
            System.out.println("error1");
        }
        try{
            String Hidepcsrate = " ",HideTpay = " ",LPAYRATE=" ",LPIECERATE=" ",SAM=" ";
            psHDeclength.setString(1, BTrek.getProductionLine());
            ResultSet rs1 = psHDeclength.executeQuery();
            while(rs1.next())
            {
                Hidepcsrate = rs1.getString("HIDEPIECERATE");
                HideTpay = rs1.getString("HIDEPAYRATE");
                LPIECERATE = rs1.getString("LPIECERATE");
                BTrek.setLpcs(Integer.parseInt(rs1.getString("LPIECERATE").toString()));//.toString());
                LPAYRATE = rs1.getString("LPAYRATE");
                 SAM = rs1.getString("SAM");
               // LPIECERATE,LPAYRATE
            }
            if(HideTpay.equals("Y"))
                HidetotalPay.setSelected(true);
           
            if(Hidepcsrate.equals("Y"))
                Hidepicerate.setSelected(true);
            
           
          // LPIECERATE=PieceRateCB.getSelectedItem().toString();
            PieceRateCB.setSelectedItem(Integer.toString(BTrek.getLpcs()));
            //PieceRateCB.addItem(LPIECERATE.trim());
            System.out.println("Hidepcsrate");
             
             }
      catch(Exception e){
            System.out.println("error2");
        }
        
    }
   
    
    private void displayGlobal() throws SQLException{
        initPreStatment();
        loadLocalSetting();
        BTrek.buffinfo();
        BTrek.bridgeinfo();
        if(BTrek.getProductionLine().equals("-1")){ //not initial
            prodLineNoTxt.setText("");
            numStationTxt.setText("");
            basicPayTxt.setText("");
            stdShiftMinTxt.setText("");
            pieceRateRadio.setSelected(true);
            LoadRadio.setSelected(true);
            
            QCStn1Txt.setText("");
            QCStn2Txt.setText("");
            QCStn3Txt.setText(""); //Fiza 211025 Added QC
            QCStn4Txt.setText("");

            OLStn1Txt.setText("");
            OLStn2Txt.setText("");
  
            Inspectiontxt.setText("");
            bStn1Txt.setText("0");
            bStn2Txt.setText("0");
            bStn3Txt.setText("0");
            bStn4Txt.setText("0");
            bStn5Txt.setText("0");
            bStn6Txt.setText("0");
            bStn7Txt.setText("0");
            bStn8Txt.setText("0");
            bStn9Txt.setText("0"); //Fiza 301025 add Bridge
            bStn10Txt.setText("0");
            bStn11Txt.setText("0"); // Yuha 07 04 2026 add bridge
            bStn12Txt.setText("0");
            bStn13Txt.setText("0");
            bStn14Txt.setText("0");
            bStn15Txt.setText("0");
            bStn16Txt.setText("0");
            bStn17Txt.setText("0");
            bStn18Txt.setText("0");
            bStn19Txt.setText("0"); 
            bStn20Txt.setText("0");
            ipStn1Txt.setText("000.000.000.000");
            ipStn2Txt.setText("000.000.000.000");
            ipStn3Txt.setText("000.000.000.000");
            ipStn4Txt.setText("000.000.000.000");
            ipStn5Txt.setText("000.000.000.000");
            ipStn6Txt.setText("000.000.000.000");
            ipStn7Txt.setText("000.000.000.000");
            ipStn8Txt.setText("000.000.000.000");
            ipStn9Txt.setText("000.000.000.000"); //Fiza 301025 add Bridge
            ipStn10Txt.setText("000.000.000.000");
            ipStn11Txt.setText("000.000.000.000");
            ipStn12Txt.setText("000.000.000.000");
            ipStn13Txt.setText("000.000.000.000");
            ipStn14Txt.setText("000.000.000.000");
            ipStn15Txt.setText("000.000.000.000");
            ipStn16Txt.setText("000.000.000.000");
            ipStn17Txt.setText("000.000.000.000");
            ipStn18Txt.setText("000.000.000.000");
            ipStn19Txt.setText("000.000.000.000"); //Yuha 07 04 2026 add Bridge 11-20
            ipStn20Txt.setText("000.000.000.000");
            InbuffStnTxt.setText("");
            OutbuffStnTxt.setText("");
            RetbuffStnTxt.setText("");
            LoopbuffStnTxt.setText("");
            StnTxt.setText("");
        }
        else{
           prodLineNoTxt.setText(BTrek.getProductionLine());
           numStationTxt.setText((BTrek.getNumStation()));
           basicPayTxt.setText(BigDecimal.valueOf(BTrek.getBasicPay()).toPlainString());
           stdShiftMinTxt.setText(Integer.toString(BTrek.getShiftTimeMin()));
           if(inspectionstation.equals("0")){
              Inspectiontxt.setText(""); 
            }else{
              Inspectiontxt.setText(inspectionstation);
            } 
            
          if(BTrek.getQCStation1() == -1){ 
              QCStn1Txt.setText("");}
          else{
              QCStn1Txt.setText(Integer.toString(BTrek.getQCStation1()));}
          if(BTrek.getQCStation2() == -1){ 
              QCStn2Txt.setText("");}
          else{  
              QCStn2Txt.setText(Integer.toString(BTrek.getQCStation2()));}
              
          if(BTrek.getQCStation3() == -1){    //Fiza 211025 Added QC
              QCStn3Txt.setText("");}
          else{
              QCStn3Txt.setText(Integer.toString(BTrek.getQCStation3()));}
         
          if(BTrek.getQCStation4() == -1){ 
              QCStn4Txt.setText("");}
          else{  
              QCStn4Txt.setText(Integer.toString(BTrek.getQCStation4()));}
          
          if(BTrek.getOLStn1()== -1)
          { OLStn1Txt.setText("");}
          else{
            OLStn1Txt.setText(Integer.toString(BTrek.getOLStn1()));}
          if(BTrek.getOLStn2()== -1)
          { OLStn2Txt.setText("");}
          else{
            OLStn2Txt.setText(Integer.toString(BTrek.getOLStn2()));}
          
            bStn1Txt.setText(Integer.toString(BTrek.getBStn1()));
            bStn2Txt.setText(Integer.toString(BTrek.getBStn2()));
            bStn3Txt.setText(Integer.toString(BTrek.getBStn3()));
            bStn4Txt.setText(Integer.toString(BTrek.getBStn4()));
            bStn5Txt.setText(Integer.toString(BTrek.getBStn5()));
            bStn6Txt.setText(Integer.toString(BTrek.getBStn6()));
            bStn7Txt.setText(Integer.toString(BTrek.getBStn7()));
            bStn8Txt.setText(Integer.toString(BTrek.getBStn8()));
            bStn9Txt.setText(Integer.toString(BTrek.getBStn9())); //Fiza 301025 add Bridge
            bStn10Txt.setText(Integer.toString(BTrek.getBStn10()));
            bStn11Txt.setText(Integer.toString(BTrek.getBStn11()));  //Yuha 07 04 2026
            bStn12Txt.setText(Integer.toString(BTrek.getBStn12()));
            bStn13Txt.setText(Integer.toString(BTrek.getBStn13()));
            bStn14Txt.setText(Integer.toString(BTrek.getBStn14()));
            bStn15Txt.setText(Integer.toString(BTrek.getBStn15()));
            bStn16Txt.setText(Integer.toString(BTrek.getBStn16()));
            bStn17Txt.setText(Integer.toString(BTrek.getBStn17()));
            bStn18Txt.setText(Integer.toString(BTrek.getBStn18()));
            bStn19Txt.setText(Integer.toString(BTrek.getBStn19())); //Fiza 301025 add Bridge
            bStn20Txt.setText(Integer.toString(BTrek.getBStn20()));       
            ipStn1Txt.setText((BTrek.getIPStn1()));
            ipStn2Txt.setText((BTrek.getIPStn2()));
            ipStn3Txt.setText((BTrek.getIPStn3()));
            ipStn4Txt.setText((BTrek.getIPStn4()));
            ipStn5Txt.setText((BTrek.getIPStn5()));
            ipStn6Txt.setText((BTrek.getIPStn6()));
            ipStn7Txt.setText((BTrek.getIPStn7()));
            ipStn8Txt.setText((BTrek.getIPStn8()));
            ipStn9Txt.setText((BTrek.getIPStn9())); //Fiza 301025 add Bridge
            ipStn10Txt.setText((BTrek.getIPStn10()));
            ipStn11Txt.setText((BTrek.getIPStn11())); // yuha 07 04 2026 add bridge 11-20
            ipStn12Txt.setText((BTrek.getIPStn12()));
            ipStn13Txt.setText((BTrek.getIPStn13()));
            ipStn14Txt.setText((BTrek.getIPStn14()));
            ipStn15Txt.setText((BTrek.getIPStn15()));
            ipStn16Txt.setText((BTrek.getIPStn16()));
            ipStn17Txt.setText((BTrek.getIPStn17()));
            ipStn18Txt.setText((BTrek.getIPStn18()));
            ipStn19Txt.setText((BTrek.getIPStn19())); //yuha 07 04 2026 add Bridge
            ipStn20Txt.setText((BTrek.getIPStn20()));
            OutbuffStnTxt.setText(BTrek.getOutbuffstns());
            InbuffStnTxt.setText(BTrek.getInbuffstns());
            RetbuffStnTxt.setText(BTrek.getReturn_buffstns());
            LoopbuffStnTxt.setText(BTrek.getLoop_buffstns());
            StnTxt.setText(BTrek.getLoad_unload_stns());
           
            if("NORMAL".equals(BTrek.getBuf_Type()))
                LoadRadio.setSelected(true);
            //else
            //else if ("UNLOAD".equals(BTrek.getBuf_Type())) //added fiza on 160621
            //    UnloadRadio.setSelected(true);
            else if ("BUFFER".equals(BTrek.getBuf_Type())) //added fiza on 161221
                BothRadio.setSelected(true); //added fiza on 160621
            else
                UnloadRadio.setSelected(true); //added fiza on 161221
            
            if(BTrek.getCalCode() == BTrek.PIECE_RATE){
          //  String sys_piece = (BTrek.PIECE_RATE);
              //if(SYSTEMTYPE == "P"){ // SYSTEMTYPE
                pieceRateRadio.setSelected(true);
            }
            else if (BTrek.getCalCode() == BTrek.STANDARD_TIME){
             // else if (SYSTEMTYPE == "S"){
                stdTimeRadio.setSelected(true);
            }
            else {
                System.out.println("Error in the Global Setting -- No existing CalcCode: "+
                                   BTrek.getCalCode());
                System.exit(1);
            }
            if(chbox_hideday.equals("Y"))
                HideDay.setSelected(true);
            else
                HideDay.setSelected(false);
            prodLineNoTxt.setEditable(false);
            numStationTxt.setEditable(false);
            basicPayTxt.setEditable(false);
            stdShiftMinTxt.setEditable(false);
            pieceRateRadio.setSelected(false);
            stdTimeRadio.setSelected(false);
            pieceRateRadio.setEnabled(false);
            stdTimeRadio.setEnabled(false);
            LoadRadio.setSelected(false);
            UnloadRadio.setSelected(false);
            BothRadio.setSelected(false); //added fiza on 160621
            LoadRadio.setEnabled(false);
            UnloadRadio.setEnabled(false);
            BothRadio.setEnabled(false); //added fiza on 160621
            Inspectiontxt.setEditable(false);
            QCStn1Txt.setEditable(false);
            QCStn2Txt.setEditable(false);
            QCStn3Txt.setEditable(false); //Fiza 211025 Added QC
            QCStn4Txt.setEditable(false);
            OLStn1Txt.setEditable(false);
            OLStn2Txt.setEditable(false);
            bStn1Txt.setEditable(false);
            bStn2Txt.setEditable(false);
            bStn3Txt.setEditable(false);
            bStn4Txt.setEditable(false);
            bStn5Txt.setEditable(false);
            bStn6Txt.setEditable(false);
            bStn7Txt.setEditable(false);
            bStn8Txt.setEditable(false);
            bStn9Txt.setEditable(false); //Fiza 301025 add Bridge
            bStn10Txt.setEditable(false);
            bStn11Txt.setEditable(false); //Yuha 07 04 2026 add bridge 11-20
            bStn12Txt.setEditable(false);
            bStn13Txt.setEditable(false);
            bStn14Txt.setEditable(false);
            bStn15Txt.setEditable(false);
            bStn16Txt.setEditable(false);
            bStn17Txt.setEditable(false);
            bStn18Txt.setEditable(false);
            bStn19Txt.setEditable(false); //Fiza 301025 add Bridge
            bStn20Txt.setEditable(false);
            ipStn1Txt.setEditable(false);
            ipStn2Txt.setEditable(false);
            ipStn3Txt.setEditable(false);
            ipStn4Txt.setEditable(false);
            ipStn5Txt.setEditable(false);
            ipStn6Txt.setEditable(false);
            ipStn7Txt.setEditable(false); 
            ipStn8Txt.setEditable(false);
            ipStn9Txt.setEditable(false); //Fiza 301025 add Bridge
            ipStn10Txt.setEditable(false);
            ipStn11Txt.setEditable(false);  //Yuha 07 04 2026 add bridge
            ipStn12Txt.setEditable(false);
            ipStn13Txt.setEditable(false);
            ipStn14Txt.setEditable(false);
            ipStn15Txt.setEditable(false);
            ipStn16Txt.setEditable(false);
            ipStn17Txt.setEditable(false); 
            ipStn18Txt.setEditable(false);
            ipStn19Txt.setEditable(false);
            ipStn20Txt.setEditable(false);
            OutbuffStnTxt.setEditable(false);
            InbuffStnTxt.setEditable(false);
            RetbuffStnTxt.setEditable(false);
            LoopbuffStnTxt.setEditable(false);
            StnTxt.setEditable(false);
            
            Vector OverLoadStationComboBox = new Vector();
            OverLoadStationComboBox.add(BTrek.getRBString("GSnormal")); 
            OverLoadStationComboBox.add(BTrek.getRBString("GSautocollect"));
            OLStn1CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
            OLStn2CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
            OLStn1CB.setSelectedItem(BTrek.getOLStn1Type());
            OLStn1CB.setEnabled(false);
            OLStn2CB.setSelectedItem(BTrek.getOLStn2Type());
            OLStn2CB.setEnabled(false);
        }

    }
    
    
    public static String removeChar(String s, char c) {
        String r = "";
        for (int i = 0; i < s.length(); i ++) {
            if (s.charAt(i) != c) r += s.charAt(i);
        }
        return r;
    }
    
    
        /*******************************************************
     *  enable/disable edit form of the emp database
     *
     *  Note: need all components to form before call
     *        else will cause null pointer exception
     ******************************************************/
    
    public void enableEditForm(boolean enable){

        prodLineNoTxt.setEditable(enable);
        
        numStationTxt.setEditable(enable);
        
        pieceRateRadio.setEnabled(enable);
        stdTimeRadio.setEnabled(enable);
        basicPayTxt.setEditable(enable);
        stdShiftMinTxt.setEditable(enable);
        
        PieceRateCB.setEditable(enable);
        PieceRateCB.setEnabled(enable);
        SAMCB.setEditable(enable);
        SAMCB.setEnabled(enable);
        MoneyCB.setEditable(enable);
        MoneyCB.setEnabled(enable);
        PayRateCB.setEditable(enable);
        PayRateCB.setEnabled(enable);
                
        iconPathTxt.setEditable(enable);
        designPathTxt.setEditable(enable);
        empPathTxt.setEditable(enable);
        EMP_IN_OUTTxt.setEditable(enable);
        
        DBBkupPathTxt.setEditable(enable);
        autoBkUpChkB.setEnabled(enable);
        Hidepicerate.setEnabled(enable);
        
//        chkNormal.setEnabled(enable);
//        chkBridge.setEnabled(enable);
//        chkBuffer.setEnabled(enable);
       
        facNameTxt.setEditable(enable);
        facAddrTxt.setEditable(enable);
        
        activationKeyTxt.setEditable(enable);
        Inspectiontxt.setEditable(enable);
        QCStn1Txt.setEditable(enable);
        QCStn2Txt.setEditable(enable);
        QCStn3Txt.setEditable(enable);   //Fiza 211025
        QCStn4Txt.setEditable(enable);
        OLStn1Txt.setEditable(enable);
        OLStn1CB.setEditable(enable);
        OLStn1CB.setEnabled(enable);
        OLStn2Txt.setEditable(enable);
        OLStn2CB.setEditable(enable);
        OLStn2CB.setEnabled(enable);
        
        bStn1Txt.setEditable(enable);
        bStn1Txt.setEnabled(enable);
        bStn2Txt.setEditable(enable);
        bStn2Txt.setEnabled(enable);
        bStn3Txt.setEditable(enable);
        bStn3Txt.setEnabled(enable);
        bStn4Txt.setEditable(enable);
        bStn4Txt.setEnabled(enable);
        bStn5Txt.setEditable(enable);
        bStn5Txt.setEnabled(enable);
        bStn6Txt.setEditable(enable);
        bStn6Txt.setEnabled(enable);
        bStn7Txt.setEditable(enable);
        bStn7Txt.setEnabled(enable);
        bStn8Txt.setEditable(enable);
        bStn8Txt.setEnabled(enable);
        bStn9Txt.setEditable(enable); //Fiza 301025 add Bridge
        bStn9Txt.setEnabled(enable);
        bStn10Txt.setEditable(enable);
        bStn10Txt.setEnabled(enable);
        
        bStn11Txt.setEditable(enable);
        bStn11Txt.setEnabled(enable);
        bStn12Txt.setEditable(enable);
        bStn12Txt.setEnabled(enable);
        bStn13Txt.setEditable(enable);
        bStn13Txt.setEnabled(enable);
        bStn14Txt.setEditable(enable);
        bStn14Txt.setEnabled(enable);
        bStn15Txt.setEditable(enable);
        bStn15Txt.setEnabled(enable);
        bStn16Txt.setEditable(enable);
        bStn16Txt.setEnabled(enable);
        bStn17Txt.setEditable(enable);
        bStn17Txt.setEnabled(enable);
        bStn18Txt.setEditable(enable);
        bStn18Txt.setEnabled(enable);
        bStn19Txt.setEditable(enable); //Yuha 07 04 2026 add Bridge
        bStn19Txt.setEnabled(enable);
        bStn20Txt.setEditable(enable);
        bStn20Txt.setEnabled(enable);
        
        ipStn1Txt.setEditable(enable);
        ipStn1Txt.setEnabled(enable);
        ipStn2Txt.setEditable(enable);
        ipStn2Txt.setEnabled(enable);
        ipStn3Txt.setEditable(enable);
        ipStn3Txt.setEnabled(enable);
        ipStn4Txt.setEditable(enable);
        ipStn4Txt.setEnabled(enable);
        ipStn5Txt.setEditable(enable);
        ipStn5Txt.setEnabled(enable);
        ipStn6Txt.setEditable(enable);
        ipStn6Txt.setEnabled(enable);
        ipStn7Txt.setEditable(enable);
        ipStn7Txt.setEnabled(enable);
        ipStn8Txt.setEditable(enable);
        ipStn8Txt.setEnabled(enable);
        ipStn9Txt.setEditable(enable); //Fiza 301025 add Bridge
        ipStn9Txt.setEnabled(enable);
        ipStn10Txt.setEditable(enable);
        ipStn10Txt.setEnabled(enable);     
        ipStn11Txt.setEditable(enable);
        ipStn11Txt.setEnabled(enable);
        ipStn12Txt.setEditable(enable);
        ipStn12Txt.setEnabled(enable);
        ipStn13Txt.setEditable(enable);
        ipStn13Txt.setEnabled(enable);
        ipStn14Txt.setEditable(enable);
        ipStn14Txt.setEnabled(enable);
        ipStn15Txt.setEditable(enable);
        ipStn15Txt.setEnabled(enable);
        ipStn16Txt.setEditable(enable);
        ipStn16Txt.setEnabled(enable);
        ipStn17Txt.setEditable(enable);
        ipStn17Txt.setEnabled(enable);
        ipStn18Txt.setEditable(enable);
        ipStn18Txt.setEnabled(enable);
        ipStn19Txt.setEditable(enable); //Yuha 07 04 26 add Bridge
        ipStn19Txt.setEnabled(enable);
        ipStn20Txt.setEditable(enable);
        ipStn20Txt.setEnabled(enable);

        saveButton.setEnabled(enable);
        cancelButton.setEnabled(enable);
        closeButton.setEnabled(enable);
        setStationButton.setEnabled(enable);
        InbuffStnTxt.setEditable(enable);
        InbuffStnTxt.setEnabled(enable);
        OutbuffStnTxt.setEditable(enable);
        OutbuffStnTxt.setEnabled(enable);
        RetbuffStnTxt.setEditable(enable);
        RetbuffStnTxt.setEnabled(enable);
        LoopbuffStnTxt.setEditable(enable);
        LoopbuffStnTxt.setEnabled(enable);
        StnTxt.setEditable(enable);
        StnTxt.setEnabled(enable);
        LoadRadio.setEnabled(enable);
        UnloadRadio.setEnabled(enable);
        BothRadio.setEnabled(enable); //added fiza on 160621
            
    }
    
    private void editAction(){
        editButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e) {
               
                String prodLine = prodLineNoTxt.getText();
                prodLine = prodLine.trim();
                
                if(prodLine.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("EDBErrSelEditMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    //turn on editForm enable
                    enableEditForm(true);
                    //no modification of the emp code
                    prodLineNoTxt.setEditable(true);
                    activationKeyTxt.setEditable(false);
                    //comCB.setEditable(false);
                    OLStn2CB.setEnabled(false);
                    DBBkupPathTxt.setEditable(false);
                    EmptyAutostn = OLStn1Txt.getText();
                }  
             }            
        });
    }
    
    
    /********************************************
     * ActionListenter
     *
     ********************************************/

    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();

        // -- Setup Menu --
        if (source == setStationButton){
            System.out.println ("SET STATION ACTION");
                String emptyStr = "";
                System.out.println ("NumStationTxt: "+numStationTxt.getText());
                
                if(emptyStr.equals(numStationTxt.getText().trim())){
                    String message = BTrek.getRBString("MOErrNoMONum");
                    JOptionPane.showMessageDialog(null, message, BTrek.getRBString("Message"), 1);
                    return;
                }
                newStnGS = new StationGlobalSetup();
                newStnGS.setData(numStationTxt.getText(), GSStnDataVec);
                newStnGS.setParent(this);
                newStnGS.showFrame();
        }
        
        else if(source == chkBridge){
            //System.out.println("CheckBox: ");
            saveBridgeSetup();
        }
         else if(source == chkBuffer){
            //System.out.println("CheckBox: ");
            saveBridgeSetup();
        }
    }

    private void saveBridgeSetup(){
//         // if(BTrek.SetupType_Bridge) 
//        builder.addSeparator(BTrek.getRBString("GSBridgeSetup"), cc.xywh(1, 29, 17, 1));
//
//  //if(BTrek.SetupType_Bridge) 
//        
//         tab = new JTabbedPane();
//        tab.add(BTrek.getRBString("GSBridge1&2"),bridge12);
//        tab.add(BTrek.getRBString("GSBridge3&4"),bridge34);
//        tab.add(BTrek.getRBString("GSBridge5&6"),bridge56);
//        tab.add(BTrek.getRBString("GSBridge7&8"),bridge78);
//        bufferPanel.add(tab,BorderLayout.NORTH);
        
            try{
            String SETUP_FILE_NAME = BTrek.globalsetting();
            String SETUP_FILE_NAME2 = BTrek.globalsetting2();
            File setupFile = new File(SETUP_FILE_NAME);
            File setupFile2 = new File(SETUP_FILE_NAME2);

            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);
                FileWriter fw     = new FileWriter(setupFile2);
                BufferedWriter bw = new BufferedWriter(fw);

                while ((newLine = br.readLine()) != null) {
                   // System.out.println("newLine " + newLine);
                    if(newLine.trim().equals("")){
                       // System.out.println("\tEmpty line");
                        bw.write(newLine);
                        bw.newLine();
                    }
                    else if(newLine.charAt(0) == '/'){
                       // System.out.println("\tIgnore Comment Line");
                        bw.write(newLine);
                        bw.newLine();
                    }
                    else{
                       // System.out.println("\t asasa"+newLine);
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = token.nextToken();
                        GlobalVarName = GlobalVarName.trim();
                        System.out.println(GlobalVarName+"|");//+GlobalVarValue);


                         if(GlobalVarName.equals("NORMAL")){
//                            bw.write(GlobalVarName+"="+chbox_hideday);
                             if(chkNormal.isSelected()){
                                bw.write(GlobalVarName+"=TRUE");
                                BTrek.setSetupType_Normal(true);
                            }
                            else{
                                bw.write(GlobalVarName+"=FALSE");
                                BTrek.setSetupType_Normal(false);
                            }
                            bw.newLine();
		         }
                          else if(GlobalVarName.equals("BRIDGE")){
//                            bw.write(GlobalVarName+"="+chbox_hideday);
                             if(chkBridge.isSelected()){
                                bw.write(GlobalVarName+"=TRUE");
                                BTrek.setSetupType_Bridge(true);
                            }
                            else{
                                bw.write(GlobalVarName+"=FALSE");
                                BTrek.setSetupType_Bridge(false);
                            }
                            bw.newLine();
		         }
                          else if(GlobalVarName.equals("BUFFER")){
//                            bw.write(GlobalVarName+"="+chbox_hideday);
                             if(chkBuffer.isSelected()){
                                bw.write(GlobalVarName+"=TRUE");
                                BTrek.setSetupType_Buffer(true);
                            }
                            else{
                                bw.write(GlobalVarName+"=FALSE");
                                BTrek.setSetupType_Buffer(false);
                            }
                            bw.newLine();
		         }
                        else{
                            bw.write(newLine);
                            bw.newLine();
                        }
                    }
 
                }
           
                br.close();
                bw.flush();
                bw.close();

                setupFile.delete();
                setupFile2.renameTo(new File(SETUP_FILE_NAME));
            }
        } catch (Exception ex){
          //  JOptionPane.showMessageDialog(null,"saveLocalSetting "+ ex);
            System.out.println("saveLocalSetting "+ ex);
        }
        
        
        GlobalSetupFrame.dispose();
        
        try {
               GlobalSetup newSetup = new GlobalSetup();
               newSetup.setAlwaysOnTop(true);
               newSetup.show();
           } catch (SQLException ex) {
               ex.printStackTrace();
            }
//        if(BTrek.SetupType_Bridge) 
//        {
//           builder.addSeparator(BTrek.getRBString("GSBridgeSetup"), cc.xywh(1, 29, 17, 1));      
//             //   setupPanel = new JPanel(new BorderLayout());
//           setupPanel.add(builder.getPanel(), BorderLayout.NORTH);
//           contentPane.add(setupPanel);
//        }        
//        if(BTrek.SetupType_Bridge) 
//        {
//        builder.addSeparator(BTrek.getRBString("GSBridgeSetup"), cc.xywh(1, 29, 17, 1));
//
////        layoutBridge = new FormLayout("4dlu, 72dlu, R:P, 15dlu, 80dlu, 35dlu, 68dlu, 6dlu, 15dlu, 80dlu, 4dlu, R:P", //column
////                                            "P, 1dlu, P, 2dlu, P, 1dlu, P, 1dlu, P, 1dlu,"+ //row: image path
////                                            "P, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 4dlu");
//
//        
//       // PanelBuilder builderBuffer = new PanelBuilder(layoutBridge);
//        builderBridge12 = new PanelBuilder(layoutBridge);
//        builderBridge34 = new PanelBuilder(layoutBridge);
//        builderBridge56 = new PanelBuilder(layoutBridge);
//        builderBridge78 = new PanelBuilder(layoutBridge);
//        bStn1Txt = new JTextField();
//        ipStn1Txt = new JTextField();        
//        builderBridge12.addLabel(BTrek.getRBString("GSBridgeStn1"), cc.xy(2,1));
//        builderBridge12.add(bStn1Txt, cc.xywh(4,1,1,1));
//        builderBridge12.addLabel(BTrek.getRBString("GSBridgeIPStn1"), cc.xy(2,3) );
//        builderBridge12.add(ipStn1Txt, cc.xywh(4,3,2,1) );
//        bStn2Txt = new JTextField();
//        ipStn2Txt = new JTextField();
//        builderBridge12.addLabel(BTrek.getRBString("GSBridgeStn2"), cc.xy(7,1));
//        builderBridge12.add(bStn2Txt, cc.xywh(9,1,1,1));
//        builderBridge12.addLabel(BTrek.getRBString("GSBridgeIPStn2"), cc.xy(7,3) );
//        builderBridge12.add(ipStn2Txt, cc.xywh(9,3,2,1) );
//         
//        bStn3Txt = new JTextField();
//        ipStn3Txt = new JTextField();
//        bStn4Txt = new JTextField();
//        ipStn4Txt = new JTextField();
//        builderBridge34.addLabel(BTrek.getRBString("GSBridgeStn3"), cc.xy(2,1));
//        builderBridge34.add(bStn3Txt, cc.xywh(4,1,1,1));
//        builderBridge34.addLabel(BTrek.getRBString("GSBridgeIPStn3"), cc.xy(2,3) );
//        builderBridge34.add(ipStn3Txt, cc.xywh(4,3,2,1) );
//        builderBridge34.addLabel(BTrek.getRBString("GSBridgeStn4"), cc.xy(7,1));
//        builderBridge34.add(bStn4Txt, cc.xywh(9,1,1,1));
//        builderBridge34.addLabel(BTrek.getRBString("GSBridgeIPStn4"), cc.xy(7,3) );
//        builderBridge34.add(ipStn4Txt, cc.xywh(9,3,2,1) );
//        
//        bStn5Txt = new JTextField();
//        ipStn5Txt = new JTextField();
//        bStn6Txt = new JTextField();
//        ipStn6Txt = new JTextField();
//        builderBridge56.addLabel(BTrek.getRBString("GSBridgeStn5"), cc.xy(2,1));
//        builderBridge56.add(bStn5Txt, cc.xywh(4,1,1,1));
//        builderBridge56.addLabel(BTrek.getRBString("GSBridgeIPStn5"), cc.xy(2,3) );
//        builderBridge56.add(ipStn5Txt, cc.xywh(4,3,2,1) );
//        builderBridge56.addLabel(BTrek.getRBString("GSBridgeStn6"), cc.xy(7,1));
//        builderBridge56.add(bStn6Txt, cc.xywh(9,1,1,1));
//        builderBridge56.addLabel(BTrek.getRBString("GSBridgeIPStn6"), cc.xy(7,3) );
//        builderBridge56.add(ipStn6Txt, cc.xywh(9,3,2,1) );
//        
//        bStn7Txt = new JTextField();
//        ipStn7Txt = new JTextField();
//        bStn8Txt = new JTextField();
//        ipStn8Txt = new JTextField();
//        builderBridge78.addLabel(BTrek.getRBString("GSBridgeStn7"), cc.xy(2,1));
//        builderBridge78.add(bStn7Txt, cc.xywh(4,1,1,1));
//        builderBridge78.addLabel(BTrek.getRBString("GSBridgeIPStn7"), cc.xy(2,3) );
//        builderBridge78.add(ipStn7Txt, cc.xywh(4,3,2,1) );
//        builderBridge78.addLabel(BTrek.getRBString("GSBridgeStn8"), cc.xy(7,1));
//        builderBridge78.add(bStn8Txt, cc.xywh(9,1,1,1));
//        builderBridge78.addLabel(BTrek.getRBString("GSBridgeIPStn8"), cc.xy(7,3) );
//        builderBridge78.add(ipStn8Txt, cc.xywh(9,3,2,1) );
//        
//        
//        bridge12 = new JPanel();
//        bridge34 = new JPanel();
//        bridge56 = new JPanel();
//        bridge78 = new JPanel();
//        bridge12.add(builderBridge12.getPanel(), BorderLayout.NORTH);
//        bridge34.add(builderBridge34.getPanel(), BorderLayout.NORTH);
//        bridge56.add(builderBridge56.getPanel(), BorderLayout.NORTH);
//        bridge78.add(builderBridge78.getPanel(), BorderLayout.NORTH);
//        
//        tab = new JTabbedPane();
//        tab.add(BTrek.getRBString("GSBridge1&2"),bridge12);
//        tab.add(BTrek.getRBString("GSBridge3&4"),bridge34);
//        tab.add(BTrek.getRBString("GSBridge5&6"),bridge56);
//        tab.add(BTrek.getRBString("GSBridge7&8"),bridge78);
//        // bufferPanel.add(tab,BorderLayout.NORTH);
//         
//         
//         bufferPanel = new  JPanel(new BorderLayout());
//         if(BTrek.SetupType_Bridge) 
//           bufferPanel.add(tab,BorderLayout.NORTH);
////         if(BTrek.SetupType_Buffer)
////           bufferPanel.add(builderBuffer.getPanel(),BorderLayout.SOUTH);
//        setupPanel.add(bufferPanel,BorderLayout.CENTER);
//        
//        contentPane.add(setupPanel);
//        }
//        
        
        
        
        
        
        //createContent ();
    }
   
    
    private void cancelAction(){
        cancelButton.addActionListener(new ActionListener() {
                                           public void actionPerformed(ActionEvent e) {
                                               closeFrame();
                                           }
                                       });
    }
     private void closeAction(){
        closeButton.addActionListener(new ActionListener() {
                                           public void actionPerformed(ActionEvent e) {
                                               closeFrame();
                                           }
                                       });
    }
   private void Insert_setupTable(String prodLine,String sysType, String numStationStr,float basicPay, int shiftTime,String wageType,
            int qcStation1,int qcStation2,int OLStn1,int OLStn2,String OLStn1Type,String OLStn2Type,int inspecstn,int qcStation3,int qcStation4){  //Yuha 09 04 24  QCStation 3 and QCStation 4
        try {
//            String delQuery = "DELETE FROM SETUP WHERE IPAddress='"+
//                              BTrek.getIPAddress()+"' and PRODLINE='"+prodLine+"' ";
            
            String delQuery = "DELETE FROM SETUP WHERE PRODLINE='"+prodLine+"'";
                             
           

            String insQuery = "INSERT INTO SETUP "+
                              "(IPAddress, ProdLine, SystemType, "+
                              "TotalNumStation, BasicPay, STDShiftTime, "+
                               "CurWkDate, CurShift, DayOfWeek, PayCalcType, QCStn1, QCStn2,OLStn1, OLStn2,  "
                               + " OLStn1Type, OLStn2Type, INSPECTSTN ,QCStn3 , QCStn4) VALUES "+
                              "('000.000.000.000','"+prodLine+"','"+sysType+"','"+numStationStr+"',"+basicPay+","+shiftTime+", "+
                                "'1-JAN-1970', -1, 'NIL', '"+wageType+"', '"+qcStation1+"', '"+qcStation2+"', "
                               + "'"+OLStn1+"', '"+OLStn2+"',  N'"+OLStn1Type+"', N'"+OLStn2Type+"', '"+inspecstn+"', '"+qcStation3+"', '"+qcStation4+"')";
          //                                                                                + " '"+BStn1+"', '"+BStn2+"', '"+BStn3+"', '"+BStn4+"', '"+BStn5+"', '"+BStn6+"', '"+BStn7+"', "
          //                                                                                + "'"+BStn8+"', '"+IPStn1+"', '"+IPStn2+"', '"+IPStn3+"', '"+IPStn4+"', '"+IPStn5+"', '"+IPStn6+"', '"+IPStn7+"', '"+IPStn8+"',"+inspecstn+")";                                                     

//            String insbridgestn = "INSERT INTO BRIDGESTNID "
            
            BTrek.getDB().queryToUpdateDB(delQuery);
            BTrek.getDB().queryToUpdateDB(insQuery);
        } catch (SQLException ex) {
            Logger.getLogger(GlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
   private void insert_bridgestn(String bstn, String Ipbstn, boolean flag){
        try {
            String delbridge = "DELETE FROM BRIDGESTNID ";
            String insbridgestn = "INSERT INTO BRIDGESTNID (BRIDGESTNID , IP_NAME, PRODLINE) VALUES ('"+bstn+"',N'"+Ipbstn+"', '"+prodLineNoTxt.getText()+"')";
             if(flag)
                BTrek.getDB().queryToUpdateDB(delbridge);
//             if(!bstn.equals("0"))
                BTrek.getDB().queryToUpdateDB(insbridgestn);
        } catch (SQLException ex) {
            Logger.getLogger(GlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
   }
   
   private void insert_bufstn(){
        try { //StnTxt,LoopbuffStnTxt,RetbuffStnTxt,OutbuffStnTxt,InbuffStnTxt,UnloadRadio,LoadRadio
            String outBuff,inBuff,retBuf,loopBuf,bypassStn;
            outBuff=inBuff=retBuf=loopBuf=bypassStn="0";
            if(!OutbuffStnTxt.getText().toString().isEmpty())
                outBuff=OutbuffStnTxt.getText();
            if(!InbuffStnTxt.getText().toString().isEmpty())
                inBuff=InbuffStnTxt.getText();
            if(!RetbuffStnTxt.getText().toString().isEmpty())
                retBuf=RetbuffStnTxt.getText();
            if(!LoopbuffStnTxt.getText().toString().isEmpty())
                loopBuf=LoopbuffStnTxt.getText();
            if(!StnTxt.getText().toString().isEmpty())
                bypassStn=StnTxt.getText();
             
            StoreInbuffStnTxt=InbuffStnTxt.getText(); StoreOutbuffStnTxt=OutbuffStnTxt.getText();
            StoreRetbuffStnTxt=RetbuffStnTxt.getText(); StoreLoopbuffStnTxt=LoopbuffStnTxt.getText();
            BTrek.splitstn("", StoreInbuffStnTxt);
            BTrek.splitstn("", StoreOutbuffStnTxt);
            BTrek.splitstn("", StoreRetbuffStnTxt);
            BTrek.splitstn("", StoreLoopbuffStnTxt);
            String buf_type="NORMAL";
            if(UnloadRadio.isSelected())
                buf_type = "UNLOAD";
            else if(BothRadio.isSelected()) //added fiza on 160621
                buf_type = "BUFFER"; //added fiza on 161221
            
            String delbuff = "DELETE FROM BUF_INFO ";
//            String insertbuff = "INSERT INTO BUF_INFO (BUF_OUTSTNID,BUF_INSTNID, BUF_RETURNSTNID, BUF_LOOPSTNID, LOAD_UNLOADSTNID, BUF_TYPE) "
//                    + "VALUES ('"+OutbuffStnTxt.getText()+"','"+InbuffStnTxt.getText()+"', '"
//                    +RetbuffStnTxt.getText()+"','"+LoopbuffStnTxt.getText()+"','"+StnTxt.getText()+"','"+buf_type+"')";
//             
            String insertbuff = "INSERT INTO BUF_INFO (BUF_OUTSTNID,BUF_INSTNID, BUF_RETURNSTNID, BUF_LOOPSTNID, LOAD_UNLOADSTNID, BUF_TYPE) "
                    + "VALUES ('"+outBuff+"','"+inBuff+"', '"
                    +retBuf+"','"+loopBuf+"','"+bypassStn+"','"+buf_type+"')";
            
            BTrek.getDB().queryToUpdateDB(delbuff);
            BTrek.getDB().queryToUpdateDB(insertbuff);
            BTrek.setBuf_Type(buf_type);
        } catch (SQLException ex) {
            Logger.getLogger(GlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
   } 
   
//   private void insert_bufstn(){
//        try { //StnTxt,LoopbuffStnTxt,RetbuffStnTxt,OutbuffStnTxt,InbuffStnTxt,UnloadRadio,LoadRadio
////            StoreInbuffStnTxt=InbuffStnTxt.getText(); StoreOutbuffStnTxt=OutbuffStnTxt.getText();
////        StoreRetbuffStnTxt=RetbuffStnTxt.getText(); StoreLoopbuffStnTxt=LoopbuffStnTxt.getText();
//            BTrek.splitstn("", StoreInbuffStnTxt);
//            BTrek.splitstn("", StoreOutbuffStnTxt);
//            BTrek.splitstn("", StoreRetbuffStnTxt);
//            BTrek.splitstn("", StoreLoopbuffStnTxt);
//            String buf_type="NORMAL";
//            if(UnloadRadio.isSelected())
//                buf_type = "UNLOAD";
//            
//            String delbuff = "DELETE FROM BUF_INFO ";
//            String insertbuff = "INSERT INTO BUF_INFO (BUF_OUTSTNID,BUF_INSTNID, BUF_RETURNSTNID, BUF_LOOPSTNID, LOAD_UNLOADSTNID, BUF_TYPE) "
//                    + "VALUES ('"+OutbuffStnTxt.getText()+"','"+InbuffStnTxt.getText()+"', '"
//                    +RetbuffStnTxt.getText()+"','"+LoopbuffStnTxt.getText()+"','"+StnTxt.getText()+"','"+buf_type+"')";
//             
//            BTrek.getDB().queryToUpdateDB(delbuff);
//            BTrek.getDB().queryToUpdateDB(insertbuff);
//            BTrek.setBuf_Type(buf_type);
//        } catch (SQLException ex) {
//            Logger.getLogger(GlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
//        }
//   }
   
 /*  private void updateStn(String STNID){
        try {
            String update_Station = " UPDATE STATION SET EMPID='', EMPFNAME='', EMPLNAME='' WHERE STATIONID='"+STNID+"' ";
            BTrek.getDB().queryToUpdateDB(update_Station);
        } catch (SQLException ex) {
            Logger.getLogger(GlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
   }
   * StoreBSTN1=bStn1Txt.getText();StoreBSTN2=bStn2Txt.getText();StoreBSTN3=bStn3Txt.getText(); StoreBSTN4=bStn4Txt.getText();
        StoreBSTN5=bStn5Txt.getText();StoreBSTN6=bStn6Txt.getText();StoreBSTN7=bStn7Txt.getText();StoreBSTN8=bStn8Txt.getText();
        StoreInbuffStnTxt=InbuffStnTxt.getText(); StoreOutbuffStnTxt=OutbuffStnTxt.getText();
        StoreRetbuffStnTxt=RetbuffStnTxt.getText(); StoreLoopbuffStnTxt=LoopbuffStnTxt.getText();
   */
    private void saveAction(){
        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) 
            {                
                try{

                     Vector prod_Vector = BTrek.getDB().queryToVector(production);  
                       String QCSTN1="",QCSTN2="",OLSTN1="",OLSTN2="",OLSTN1TYPE_Srv="",OLSTN2TYPE="",Inspect="", QCSTN3="", QCSTN4=""; //Fiza 211025 Added QC
                        for(int ii=0; ii <prod_Vector.size();ii++){
                            Vector cur_prod = (Vector)prod_Vector.elementAt(ii);
                            QCSTN1=cur_prod.elementAt(11).toString();
                            QCSTN2=cur_prod.elementAt(12).toString();
                            QCSTN3=cur_prod.elementAt(21).toString(); //Fiza 211025 Added QC
                            QCSTN4=cur_prod.elementAt(22).toString();
                            OLSTN1=cur_prod.elementAt(13).toString();                            
                            OLSTN2=cur_prod.elementAt(14).toString();
                            OLSTN1TYPE_Srv=cur_prod.elementAt(15).toString();
                            OLSTN2TYPE=cur_prod.elementAt(16).toString();
                            Inspect=cur_prod.elementAt(17).toString();
                        }

                         if(numStationTxt.getText().equals(""))
                         {
                            JOptionPane.showMessageDialog(null,BTrek.getRBString("GSErrNoStation"));
                            return;
                         }
                         if(stdShiftMinTxt.getText().equals(""))                                                      
                         {
                            JOptionPane.showMessageDialog(null,BTrek.getRBString("GSErrNoShiftDurMin"));
                            return;
                         }
                         if(basicPayTxt.getText().equals(""))                                                   
                         {
                            JOptionPane.showMessageDialog(null,BTrek.getRBString("GSErrNoBasicPay"));
                            return;
                         } 
                        
                        //check all the valid input
                        String prodLine = prodLineNoTxt.getText();
                        int numStation = Integer.parseInt(numStationTxt.getText());
                        String numStationStr = numStationTxt.getText().trim();

                        float basicPay = Float.parseFloat(basicPayTxt.getText());
                        int shiftTime = Integer.parseInt(stdShiftMinTxt.getText());
                        BTrek.setShiftTimeMin(shiftTime);

                        int qcStation1, qcStation2, qcStation3, qcStation4; //Fiza 211025 Added QC
                        int inspecstn;
                        int OLStn1=0, OLStn2=0;
                        int BStn1,BStn2,BStn3,BStn4,BStn5,BStn6,BStn7,BStn8,BStn9,BStn10,BStn11,BStn12,BStn13,BStn14,BStn15,BStn16,BStn17,BStn18,BStn19,BStn20;
                        if(Inspectiontxt.getText().equals("")){
                            inspectionstation="0";
                        }else{
                            inspectionstation=Inspectiontxt.getText();
                        }
                        inspecstn=Integer.parseInt(inspectionstation);
                        if(QCStn1Txt.getText().equals(""))
                        {  qcStation1=-1;}
                        else{qcStation1=Integer.parseInt(QCStn1Txt.getText());}
                        if(QCStn2Txt.getText().equals(""))
                        {  qcStation2=-1;}
                        else{qcStation2=Integer.parseInt(QCStn2Txt.getText());}
                        
                        if(QCStn3Txt.getText().equals(""))    //Fiza 211025 Added QC                        
                        {  qcStation3=-1;}
                        else{qcStation3=Integer.parseInt(QCStn3Txt.getText());}
                        if(QCStn4Txt.getText().equals(""))
                        {  qcStation4=-1;}
                        else{qcStation4=Integer.parseInt(QCStn4Txt.getText());}
//                                                  
                       if(OLStn1Txt.getText().equals("")){
                           OLStn1 = -1;
                       }else{OLStn1 = Integer.parseInt(OLStn1Txt.getText());}
                       if(OLStn2Txt.getText().equals("")){
                           OLStn2 = -1;
                       }else{OLStn2 = Integer.parseInt(OLStn2Txt.getText());}
//                                                 
                      if(OLStn1Txt.getText().equals("")){
                           if(OLStn2Txt.getText().equals("")){
                               OLStn2 = -1;}
                           else{
                               OLStn2 = Integer.parseInt(OLStn2Txt.getText());
                               OLStn2Txt.setText("");
                           }
                       }else{OLStn1 = Integer.parseInt(OLStn1Txt.getText());}

                       String changingtypeOL1="",changingtypeOL2="";
                       if(OLStn1CB.getSelectedItem().toString().equals(BTrek.getRBString("GSnormal")))// BTrek.getRBString("GSautocollect")
                              changingtypeOL1="Normal";
                       else if(OLStn1CB.getSelectedItem().toString().equals(BTrek.getRBString("GSautocollect")))
                              changingtypeOL1="Auto Collection";
                       if(OLStn2CB.getSelectedItem().toString().equals(BTrek.getRBString("GSnormal")))// BTrek.getRBString("GSautocollect")
                              changingtypeOL2="Normal";
                       else if(OLStn2CB.getSelectedItem().toString().equals(BTrek.getRBString("GSautocollect")))
                              changingtypeOL2="Auto Collection";
//                                                   
                       String OLStn1Type = changingtypeOL1;
                       String OLStn2Type = changingtypeOL2;
                       if(bStn1Txt.getText().equals("")){
                           BStn1=0;//IPStn1
                       }else{BStn1 = Integer.parseInt(bStn1Txt.getText());}
                       BTrek.UpdateStation("",StoreBSTN1);
                       if(bStn2Txt.getText().equals("")){BStn2=0;}else{
                           BStn2 = Integer.parseInt(bStn2Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN2);
                       if(bStn3Txt.getText().equals("")){BStn3=0;}else
                       {BStn3 = Integer.parseInt(bStn3Txt.getText());}
                       BTrek.UpdateStation("",StoreBSTN3);
                       if(bStn4Txt.getText().equals("")){BStn4=0;}else{
                          BStn4 = Integer.parseInt(bStn4Txt.getText());
                       }
                      BTrek.UpdateStation("",StoreBSTN4);
                       if(bStn5Txt.getText().equals("")){BStn5=0;}else{
                          BStn5 = Integer.parseInt(bStn5Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN5);
                       if(bStn6Txt.getText().equals("")){BStn6=0;}else{
                          BStn6 = Integer.parseInt(bStn6Txt.getText()); 
                       }
                       BTrek.UpdateStation("",StoreBSTN6);
                       if(bStn7Txt.getText().equals("")){BStn7=0;}else{
                          BStn7 = Integer.parseInt(bStn7Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN7);
                       if(bStn8Txt.getText().equals("")){BStn8=0;}else{
                        BStn8 = Integer.parseInt(bStn8Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN8);
                       //Fiza 301025 add Bridge
                       if(bStn9Txt.getText().equals("")){BStn9=0;}else{
                          BStn9 = Integer.parseInt(bStn9Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN9);
                       if(bStn10Txt.getText().equals("")){BStn10=0;}else{
                        BStn10 = Integer.parseInt(bStn10Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN10);
                       if(bStn11Txt.getText().equals("")){BStn11=0;}else{
                          BStn11 = Integer.parseInt(bStn11Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN11);
                       if(bStn12Txt.getText().equals("")){BStn12=0;}else{
                           BStn12 = Integer.parseInt(bStn12Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN12);
                       if(bStn13Txt.getText().equals("")){BStn13=0;}else
                       {BStn13 = Integer.parseInt(bStn13Txt.getText());}
                       BTrek.UpdateStation("",StoreBSTN13);
                       if(bStn14Txt.getText().equals("")){BStn14=0;}else{
                          BStn14 = Integer.parseInt(bStn14Txt.getText());
                       }
                      BTrek.UpdateStation("",StoreBSTN14);
                       if(bStn15Txt.getText().equals("")){BStn15=0;}else{
                          BStn15 = Integer.parseInt(bStn15Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN15);
                       if(bStn16Txt.getText().equals("")){BStn16=0;}else{
                          BStn16 = Integer.parseInt(bStn16Txt.getText()); 
                       }
                       BTrek.UpdateStation("",StoreBSTN16);
                       if(bStn17Txt.getText().equals("")){BStn17=0;}else{
                          BStn17 = Integer.parseInt(bStn17Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN17);
                       if(bStn18Txt.getText().equals("")){BStn18=0;}else{
                        BStn18 = Integer.parseInt(bStn18Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN18);
                       //Fiza 301025 add Bridge
                       if(bStn19Txt.getText().equals("")){BStn19=0;}else{
                          BStn19 = Integer.parseInt(bStn19Txt.getText());
                       }
                       BTrek.UpdateStation("",StoreBSTN19);
                       if(bStn20Txt.getText().equals("")){BStn20=0;}else{
                        BStn20 = Integer.parseInt(bStn20Txt.getText());
                       }
                       
                       BTrek.UpdateStation("",StoreBSTN10);
                        String IPStn1 = ipStn1Txt.getText();
                        String IPStn2 = ipStn2Txt.getText();
                        String IPStn3 = ipStn3Txt.getText();
                        String IPStn4 = ipStn4Txt.getText();
                        String IPStn5 = ipStn5Txt.getText();
                        String IPStn6 = ipStn6Txt.getText();
                        String IPStn7 = ipStn7Txt.getText();
                        String IPStn8 = ipStn8Txt.getText();
                        String IPStn9 = ipStn9Txt.getText(); //Fiza 301025 add Bridge
                        String IPStn10 = ipStn10Txt.getText();
                        String IPStn11 = ipStn11Txt.getText(); //Yuha 07 04 2026
                        String IPStn12 = ipStn12Txt.getText();
                        String IPStn13 = ipStn13Txt.getText();
                        String IPStn14 = ipStn14Txt.getText();
                        String IPStn15 = ipStn15Txt.getText();
                        String IPStn16 = ipStn16Txt.getText();
                        String IPStn17 = ipStn17Txt.getText();
                        String IPStn18 = ipStn18Txt.getText();
                        String IPStn19 = ipStn19Txt.getText(); 
                        String IPStn20 = ipStn20Txt.getText();
                        
                        if(ipStn1Txt.getText().equals("")){IPStn1="000.000.000.000";}
                        if(ipStn2Txt.getText().equals("")){IPStn2="000.000.000.000";}
                        if(ipStn3Txt.getText().equals("")){IPStn3="000.000.000.000";}
                        if(ipStn4Txt.getText().equals("")){IPStn4="000.000.000.000";}
                        if(ipStn5Txt.getText().equals("")){IPStn5="000.000.000.000";}
                        if(ipStn6Txt.getText().equals("")){IPStn6="000.000.000.000";}
                        if(ipStn7Txt.getText().equals("")){IPStn7="000.000.000.000";}
                        if(ipStn8Txt.getText().equals("")){IPStn8="000.000.000.000";}
                        if(ipStn9Txt.getText().equals("")){IPStn9="000.000.000.000";} //Fiza 301025 add Bridge
                        if(ipStn10Txt.getText().equals("")){IPStn10="000.000.000.000";}                                                                
                        if(ipStn11Txt.getText().equals("")){IPStn11="000.000.000.000";}  //Yuha 07 04 2026
                        if(ipStn12Txt.getText().equals("")){IPStn12="000.000.000.000";}
                        if(ipStn13Txt.getText().equals("")){IPStn13="000.000.000.000";}
                        if(ipStn14Txt.getText().equals("")){IPStn14="000.000.000.000";}
                        if(ipStn15Txt.getText().equals("")){IPStn15="000.000.000.000";}
                        if(ipStn16Txt.getText().equals("")){IPStn16="000.000.000.000";}
                        if(ipStn17Txt.getText().equals("")){IPStn17="000.000.000.000";}
                        if(ipStn18Txt.getText().equals("")){IPStn18="000.000.000.000";}
                        if(ipStn19Txt.getText().equals("")){IPStn19="000.000.000.000";}
                        if(ipStn20Txt.getText().equals("")){IPStn20="000.000.000.000";}

                        String sysType = null;
                        String wageType = null;
                        String Hidepcsrate = null;
                        String HideTpay = null;

                        if(prodLine.equals("")){
                           JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrNumFormat"), BTrek.getRBString("Message"), 1);
                           return;
                        }

                       if( Hidepicerate.isSelected())
                           Hidepcsrate="Y";
                       else 
                           Hidepcsrate="N";

                       if( HidetotalPay.isSelected())
                           HideTpay="Y";
                       else 
                           HideTpay="N";

                       String pcsrate = PieceRateCB.getSelectedItem().toString();
                       String Tpay = PayRateCB.getSelectedItem().toString();
                       String Efficiency = MoneyCB.getSelectedItem().toString();
                       String StdTime = SAMCB.getSelectedItem().toString();
                       System.out.println("pcsrate: " + pcsrate);
                       psDeclength.setString(1,pcsrate);
                       psDeclength.setString(2,Hidepcsrate);
                       psDeclength.setString(3,Tpay);
                       psDeclength.setString(4,HideTpay);
                       psDeclength.setString(5,Efficiency);
                       psDeclength.setString(6,StdTime);
                       psDeclength.setString(7,BTrek.getProductionLine());
                       BTrek.getDB().preQueryToUpdateDB(psDeclength);
                        if(pieceRateRadio.isSelected())
                            sysType = "P";
                        else
                            sysType = "S";

                        //default wage time - normal calculation
                        wageType = "N";
                      // if(BTrek.getIPAddress().equals(""))
                       if(BTrek.getProductionLine().equals(""))
                       {
                            String confirmTxt = BTrek.getRBString("GSSaveShutDown");
                            String confirmTitle = BTrek.getRBString("SaveConfirmTitle");
                            int optionType = JOptionPane.YES_NO_OPTION;
                            int msgType = JOptionPane.WARNING_MESSAGE;

                            int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                                              optionType, msgType);
                          if(selectedValue == 0)
                           {
                                if(numStation < qcStation1){
                                 JOptionPane.showMessageDialog(null,BTrek.getRBString("QCSTN1 ") + numStation, BTrek.getRBString("Message"), 1 );
                                 return;
                            }
                             if(numStation < qcStation2){
                                 JOptionPane.showMessageDialog(null,BTrek.getRBString("QCSTN2 ")+ numStation, BTrek.getRBString("Message"), 1);
                                 return;
                            }                                                        
                             if(numStation < qcStation3){
                                 JOptionPane.showMessageDialog(null,BTrek.getRBString("QCSTN3 ") + numStation, BTrek.getRBString("Message"), 1 );
                                 return;
                            }
                             if(numStation < qcStation4){
                                 JOptionPane.showMessageDialog(null,BTrek.getRBString("QCSTN4 ")+ numStation, BTrek.getRBString("Message"), 1);
                                 return;
                            }   ///Yuha 09 04 24  Yuha add for QC 3 and QC 4
//                                                        
                            if(numStation < OLStn1){
                                 JOptionPane.showMessageDialog(null,BTrek.getRBString("OLStation")+ numStation, BTrek.getRBString("Message"), 1);
                                 return;
                            }
                           else if(numStation < OLStn2){
                                 JOptionPane.showMessageDialog(null,BTrek.getRBString("OLStation")+ numStation, BTrek.getRBString("Message"), 1);
                                 return;
                            }
//                                                       
                          else{
                               /*Setup*/
                                Insert_setupTable(prodLine, sysType, numStationStr, basicPay,  shiftTime, wageType,
                                   qcStation1,qcStation2,OLStn1,OLStn2, OLStn1Type, OLStn2Type, inspecstn,qcStation3,qcStation4);  //Yuha  09 04 24 Yuha add for qc 3 and qc4
                                /*bridge station*/
                                 insert_bridgestn(Integer.toString(BStn1),IPStn1,true);
                                 insert_bridgestn(Integer.toString(BStn2),IPStn2,true);
                                 insert_bridgestn(Integer.toString(BStn3),IPStn3,false);
                                 insert_bridgestn(Integer.toString(BStn4),IPStn4,false);
                                 insert_bridgestn(Integer.toString(BStn5),IPStn5,false);
                                 insert_bridgestn(Integer.toString(BStn6),IPStn6,false);
                                 insert_bridgestn(Integer.toString(BStn7),IPStn7,false);
                                 insert_bridgestn(Integer.toString(BStn8),IPStn8,false);
                                 insert_bridgestn(Integer.toString(BStn9),IPStn9,false); //Fiza 301025 add Bridge
                                 insert_bridgestn(Integer.toString(BStn10),IPStn10,false);
                                 insert_bridgestn(Integer.toString(BStn11),IPStn11,true);
                                 insert_bridgestn(Integer.toString(BStn12),IPStn12,false);
                                 insert_bridgestn(Integer.toString(BStn13),IPStn13,false);
                                 insert_bridgestn(Integer.toString(BStn14),IPStn14,false);
                                 insert_bridgestn(Integer.toString(BStn15),IPStn15,false);
                                 insert_bridgestn(Integer.toString(BStn16),IPStn16,false);
                                 insert_bridgestn(Integer.toString(BStn17),IPStn17,false);
                                 insert_bridgestn(Integer.toString(BStn18),IPStn18,false);
                                 insert_bridgestn(Integer.toString(BStn19),IPStn19,false); //Fiza 301025 add Bridge
                                 insert_bridgestn(Integer.toString(BStn20),IPStn20,false);
                                 insert_bufstn(); //save to buffer station
                               
//                                                             String delQuery = "DELETE FROM ProductionLine WHERE IPAddress='"+
//                                                                               BTrek.getIPAddress()+"' and PRODLINE='"+prodLine+"' ";
//                                                            
//                                                             String insQuery = "INSERT INTO SETUP "+
//                                                                               "(IPAddress, ProdLine, SystemType, "+
//                                                                               "TotalNumStation, BasicPay, STDShiftTime, "+
//                                                                                "CurWkDate, CurShift, DayOfWeek, PayCalcType, QCStn1, QCStn2,OLStn1, OLStn2,  "
//                                                                                + " OLStn1Type, OLStn2Type, INSPECTSTN) VALUES "+
//                                                                               "('"+BTrek.getIPAddress()+"','"+prodLine+"','"+sysType+"','"+numStationStr+"',"+basicPay+","+shiftTime+", "+
//                                                                                 "'1-JAN-1970', -1, 'NIL', '"+wageType+"', '"+qcStation1+"', '"+qcStation2+"', "
//                                                                                + "'"+OLStn1+"', '"+OLStn2+"',  N'"+OLStn1Type+"', N'"+OLStn2Type+"', "+inspecstn+")";
////                                                                                + " '"+BStn1+"', '"+BStn2+"', '"+BStn3+"', '"+BStn4+"', '"+BStn5+"', '"+BStn6+"', '"+BStn7+"', "
////                                                                                + "'"+BStn8+"', '"+IPStn1+"', '"+IPStn2+"', '"+IPStn3+"', '"+IPStn4+"', '"+IPStn5+"', '"+IPStn6+"', '"+IPStn7+"', '"+IPStn8+"',"+inspecstn+")";                                                     
//
//
//                                                             BTrek.getDB().queryToUpdateDB(delQuery);
//                                                             BTrek.getDB().queryToUpdateDB(insQuery);
                                //System.exit(1);
                            }
                          }
                    }
                   else{
                          // String Productionline = "Select * from ProductionLine";

                           String confirmTxt = BTrek.getRBString("ESavebutton");
                           String confirmTitle = BTrek.getRBString("SaveConfirmTitle");
                           int optionType = JOptionPane.YES_NO_OPTION;
                           int msgType = JOptionPane.WARNING_MESSAGE;
                           int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                                           optionType, msgType);
                            GregorianCalendar curWkDate = new GregorianCalendar();
                         if(selectedValue==0){                             
                           if(check_prodline==null){
                              // GregorianCalendar curWkDate = new GregorianCalendar();
                               SimpleDateFormat formatter = new SimpleDateFormat ("dd/MM/yyyy");
                               String dateNow = formatter.format(curWkDate.getTime());
                               java.sql.Date sqlcur_date = new java.sql.Date (formatter.parse(dateNow).getTime());
                               
//                             String delQuery = "DELETE FROM SETUP WHERE IPAddress='"+
//                                                  BTrek.getIPAddress()+"' and PRODLINE='"+prodLine+"' ";
                               
                               String delQuery = "DELETE FROM SETUP WHERE PRODLINE='"+prodLine+"'";
                               
                               Insert_setupTable(prodLine, sysType, numStationStr, basicPay,  shiftTime, wageType,
                               qcStation1,qcStation2,OLStn1,OLStn2, OLStn1Type, OLStn2Type, inspecstn,qcStation3,qcStation4);  //Yuha  09 04 24 Yuha add for qc 3 and qc4
                               insert_bridgestn(Integer.toString(BStn1),IPStn1,true);
                               insert_bridgestn(Integer.toString(BStn2),IPStn2,true);
                               insert_bridgestn(Integer.toString(BStn3),IPStn3,false);
                               insert_bridgestn(Integer.toString(BStn4),IPStn4,false);
                               insert_bridgestn(Integer.toString(BStn5),IPStn5,false);
                               insert_bridgestn(Integer.toString(BStn6),IPStn6,false);
                               insert_bridgestn(Integer.toString(BStn7),IPStn7,false);
                               insert_bridgestn(Integer.toString(BStn8),IPStn8,false);
                               insert_bridgestn(Integer.toString(BStn9),IPStn9,false);
                               insert_bridgestn(Integer.toString(BStn10),IPStn10,false);
                               insert_bridgestn(Integer.toString(BStn11),IPStn11,true);
                               insert_bridgestn(Integer.toString(BStn12),IPStn12,false);
                               insert_bridgestn(Integer.toString(BStn13),IPStn13,false);
                               insert_bridgestn(Integer.toString(BStn14),IPStn14,false);
                               insert_bridgestn(Integer.toString(BStn15),IPStn15,false);
                               insert_bridgestn(Integer.toString(BStn16),IPStn16,false);
                               insert_bridgestn(Integer.toString(BStn17),IPStn17,false);
                               insert_bridgestn(Integer.toString(BStn18),IPStn18,false);
                               insert_bridgestn(Integer.toString(BStn19),IPStn19,false);
                               insert_bridgestn(Integer.toString(BStn20),IPStn20,false);
                               
                               psindeclength.setString(3,pcsrate);
                               psindeclength.setString(2,Hidepcsrate);
                               psindeclength.setString(5,Tpay);
                               psindeclength.setString(4,HideTpay);
                               psindeclength.setString(6,Efficiency);
                               psindeclength.setString(7,StdTime);
                               psindeclength.setString(1,prodLine);
                               BTrek.getDB().preQueryToUpdateDB(psindeclength);
                           }else{
                             if(numStation >= inspecstn){
                                 String updateinspectstn = "UPDATE SETUP SET INSPECTSTN = '" + inspecstn +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                 BTrek.getDB().queryToUpdateDB(updateinspectstn);
                               }else{
                                   if(qcStation1 != -1){
                                   JOptionPane.showMessageDialog(null,"INSPECTION STATION "+ numStation, BTrek.getRBString("Message"), 1);
                                   return;//save_flag=true;
                                   }
                                   else{
                                       String updateinspectstn = "UPDATE SETUP SET INSPECTSTN = '" + inspecstn +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                       BTrek.getDB().queryToUpdateDB(updateinspectstn);
                                   }
                            }  


                            if((numStation >= qcStation1)&& ( 0< qcStation1)){
                                 String updateQCstn1 = "UPDATE SETUP SET QCStn1 = '" + qcStation1 +"', QCStn2 = '" + qcStation2 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                 BTrek.getDB().queryToUpdateDB(updateQCstn1);
                               }else{
                                   if(qcStation1 != -1){
                                   JOptionPane.showMessageDialog(null,BTrek.getRBString("QCSTN1")+ numStation);
                                   return;//save_flag=true;
                                   }
                                   else{
                                       String updateQCstn1 = "UPDATE SETUP SET QCStn1 = '" + qcStation1 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                       BTrek.getDB().queryToUpdateDB(updateQCstn1);
                                   }
                            }
                             if((numStation >= qcStation2)&&( 0< qcStation2)){

                                 String updateQCstn2 = "UPDATE SETUP SET QCStn2 = '" + qcStation2 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                 BTrek.getDB().queryToUpdateDB(updateQCstn2);
                               }else{
                                   if(qcStation2 != -1){
                                    JOptionPane.showMessageDialog(null,BTrek.getRBString("QCSTN2")+ numStation, BTrek.getRBString("Message"), 1);return;//save_flag=true;
                                   }
                                   else{
                                       String updateQCstn2 = "UPDATE SETUP SET QCStn2 = '" + qcStation2 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                       BTrek.getDB().queryToUpdateDB(updateQCstn2);
                                   }
                            }
                             //Yuha  09 04 24 add for QC 3 and QC 4
                                if((numStation >= qcStation3)&&( 0< qcStation3)){

                                 String updateQCstn3 = "UPDATE SETUP SET QCStn3 = '" + qcStation3 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                 BTrek.getDB().queryToUpdateDB(updateQCstn3);
                               }else{
                                   if(qcStation3 != -1){
                                    JOptionPane.showMessageDialog(null,BTrek.getRBString("QCSTN3")+ numStation, BTrek.getRBString("Message"), 1);return;//save_flag=true;
                                   }
                                   else{
                                       String updateQCstn3 = "UPDATE SETUP SET QCStn3 = '" + qcStation3 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                       BTrek.getDB().queryToUpdateDB(updateQCstn3);
                                   }
                                }
                                
                                if((numStation >= qcStation4)&&( 0< qcStation4)){

                                 String updateQCstn4 = "UPDATE SETUP SET QCStn4 = '" + qcStation4 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                 BTrek.getDB().queryToUpdateDB(updateQCstn4);
                               }else{
                                   if(qcStation4 != -1){
                                    JOptionPane.showMessageDialog(null,BTrek.getRBString("QCSTN4")+ numStation, BTrek.getRBString("Message"), 1);return;//save_flag=true;
                                   }
                                   else{
                                       String updateQCstn4 = "UPDATE SETUP SET QCStn4 = '" + qcStation4 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                       BTrek.getDB().queryToUpdateDB(updateQCstn4);
                                   }
                                }                                 
                              //Yuha 09 04 24  end here  
//                                                         
                            if((numStation >= OLStn1)&&( 0 < OLStn1)){
                                 String updateOLStn1 = "UPDATE SETUP SET OLSTN1 = '" + OLStn1 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                 BTrek.getDB().queryToUpdateDB(updateOLStn1);
                               }else{
                                if(OLStn1 != -1){
                                   JOptionPane.showMessageDialog(null,BTrek.getRBString("OLStation")+ numStation, BTrek.getRBString("Message"), 1);return;
                                  // save_flag=true;
                                }
                                else{String updateOLStn1 = "UPDATE SETUP SET OLSTN1 = '" + OLStn1 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                   BTrek.getDB().queryToUpdateDB(updateOLStn1);}
                            }
                            if((numStation >= OLStn2)&&( 0 < OLStn2)){
                                 String updateOLStn2 = "UPDATE SETUP SET OLSTN2 = '" + OLStn2 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                 BTrek.getDB().queryToUpdateDB(updateOLStn2);
                               }else{
                                 if(OLStn2 != -1){
                                   JOptionPane.showMessageDialog(null,BTrek.getRBString("OLStation")+ numStation, BTrek.getRBString("Message"), 1);return;//save_flag=true;
                                 }
                                 else
                                   {String updateOLStn2 = "UPDATE SETUP SET OLSTN2 = '" + OLStn2 +"' WHERE PRODLINE ='"+prodLine+"'";                     
                                   BTrek.getDB().queryToUpdateDB(updateOLStn2);}
                            }

                          }
                           UpdateProdLine();
                        }//YES/NO
                        else
                        {
                          closeFrame();
                          return;
                        } 
                   }
                   System.out.println("numberstation " + numStation+","+BStn1);
                   if((numStation <= BStn1)&&( 0 < BStn1)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if ((numStation <= BStn2)&&( 0 < BStn2)) {
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn3)&&( 0 < BStn3)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn4)&&( 0 < BStn4)) {
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn5)&&( 0 < BStn5)) {
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn6)&&( 0 < BStn6)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn7)&&( 0 < BStn7)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn8)&&( 0 < BStn8)){ 
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   //Fiza 301025 add Bridge    
                   }else if((numStation <= BStn9)&&( 0 < BStn9)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn10)&&( 0 < BStn10)){ 
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                  }else if((numStation <= BStn11)&&( 0 < BStn11)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn12)&&( 0 < BStn12)){ 
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn13)&&( 0 < BStn13)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn14)&&( 0 < BStn14)){ 
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                  }else if((numStation <= BStn15)&&( 0 < BStn15)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn16)&&( 0 < BStn16)){ 
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn17)&&( 0 < BStn17)){ 
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn18)&&( 0 < BStn18)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn19)&&( 0 < BStn19)){ 
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else if((numStation <= BStn20)&&( 0 < BStn20)){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("GSBridgeIPStn8checking")+ numStation, BTrek.getRBString("Message"), 1);
                       return;
                   }else{  
                       String updatestnnum = "UPDATE SETUP SET TOTALNUMSTATION = '" + numStationTxt.getText().toString() +"',"
                                               + "BASICPAY = " + basicPay + ",STDSHIFTTIME = "+ shiftTime +",OLSTN1TYPE = N'"+OLStn1Type+"',"
                                               + "OLSTN2TYPE = N'"+OLStn2Type+"', SYSTEMTYPE='"+sysType+"' WHERE PRODLINE ='"+prodLine+"'";
//                                             + "BSTN1='"+BStn1+"', BSTN2='"+BStn2+"', BSTN3='"+BStn3+"', BSTN4='"+BStn4
//                                                                            +"', BSTN5='"+BStn5+"', BSTN6='"+BStn6+"', BSTN7='"+BStn7+"', BSTN8='"+BStn8+"', IPSTN1='"+IPStn1
//                                                                            +"', IPSTN2='"+IPStn2+"', IPSTN3='"+IPStn3+"', IPSTN4='"+IPStn4+"', IPSTN5='"+IPStn5+"', IPSTN6='"+IPStn6
//                                                                            +"', IPSTN7='"+IPStn7+"', IPSTN8='"+IPStn8+"'                    //sysType  
                       BTrek.getDB().queryToUpdateDB(updatestnnum);
                       insert_bridgestn(Integer.toString(BStn1),IPStn1,true);
                       insert_bridgestn(Integer.toString(BStn2),IPStn2,false);
                       insert_bridgestn(Integer.toString(BStn3),IPStn3,false);
                       insert_bridgestn(Integer.toString(BStn4),IPStn4,false);
                       insert_bridgestn(Integer.toString(BStn5),IPStn5,false);
                       insert_bridgestn(Integer.toString(BStn6),IPStn6,false);
                       insert_bridgestn(Integer.toString(BStn7),IPStn7,false);
                       insert_bridgestn(Integer.toString(BStn8),IPStn8,false);
                       insert_bridgestn(Integer.toString(BStn9),IPStn9,false); //Fiza 301025 add Bridge 
                       insert_bridgestn(Integer.toString(BStn10),IPStn10,false);
                       insert_bridgestn(Integer.toString(BStn11),IPStn11,false); //Yuha 07 04 2026 add bridge
                       insert_bridgestn(Integer.toString(BStn12),IPStn12,false);
                       insert_bridgestn(Integer.toString(BStn13),IPStn13,false);
                       insert_bridgestn(Integer.toString(BStn14),IPStn14,false);
                       insert_bridgestn(Integer.toString(BStn15),IPStn15,false);
                       insert_bridgestn(Integer.toString(BStn16),IPStn16,false);
                       insert_bridgestn(Integer.toString(BStn17),IPStn17,false);
                       insert_bridgestn(Integer.toString(BStn18),IPStn18,false);
                       insert_bridgestn(Integer.toString(BStn19),IPStn19,false); 
                       insert_bridgestn(Integer.toString(BStn20),IPStn20,false);
                       insert_bufstn(); //save to buffer station

                   }
                       //numStationTxt.getText().updatestnnum
                        String selPayCat = "SELECT DISTINCT(shift) FROM paycat";
                        Vector payCatShift = BTrek.getMasterDB().queryToVector(selPayCat);

                        //if not pay cat, insert a default entry
                        if(payCatShift.size() == 0){
                            String insPayCat = "INSERT INTO PayCat "+
                                               "(Shift, Normal, OverTime, DayOfWeek, OrderIndex, OffDayFlag) "+
                                               "VALUES (1,1,1,?,?,'N')";


                            PreparedStatement psInsertPay = BTrek.getMasterDB().getPreStat(insPayCat);
                            String [] DAY_OF_WEEK = {"HOLIDAY","SUN","MON","TUE","WED",
                                                     "THU","FRI","SAT"};

                            for(int j=0; j < DAY_OF_WEEK.length; j++){
                                psInsertPay.setString(1, DAY_OF_WEEK[j]);      //day of week
                                psInsertPay.setInt(2, j);                      //OrderIndex
                                BTrek.getDB().preQueryToUpdateDB(psInsertPay);
                            }
                        }

                        //if no skillpay, insert a default skill pay entry
                        String selSkillPay = "SELECT * FROM SkillPay";
                        Vector skillPayVec = BTrek.getMasterDB().queryToVector(selSkillPay);
                        //System.out.println("Skillpay: "+skillPayVec);
                        if(skillPayVec.size() == 0){
                            char skillLetter = 'A';
                            for (int i=0; i < 26; i++){
                                String insSkillPay = "INSERT into SkillPay "+
                                                     "(SkillLevel, SkillDesc, PercentDev, DailyBonus) Values "+
                                                     "('"+ skillLetter +"', 'None', '1.0', '0.0')";
                                //System.out.println(samplequery);
                                BTrek.getMasterDB().queryToUpdateDB(insSkillPay);
                                skillLetter++; //move to next charactor
                            }
                        }
                        //check if station is set in the database
                        String selStnQuery = "SELECT StationID FROM Station WHERE ProdLine='"+prodLine+"'";
                        Vector totalStQueryVec = BTrek.getDB().queryToVector(selStnQuery);
                        String selStation = "SELECT COUNT(StationID) FROM Station WHERE ProdLine='"+prodLine+"'";
                        Vector totalStVec = BTrek.getDB().queryToVector(selStation);
                        int totalStValue = Integer.parseInt(totalStVec.elementAt(0).toString());
                        System.out.println("totalStQuery Vec: "+totalStQueryVec);
                        System.out.println("totalSt Vec: "+totalStVec);
                        System.out.println ("totalSt Value: "+totalStValue);
                        System.out.println ("numStation: "+numStation);
                       if(totalStValue > numStation) {
                           System.out.println ("TOTALSTVALUE: " + totalStValue);
                           System.out.println ("NUMSTATION: " + numStation);

                           //delete any extra station database
                           String delStation = "DELETE FROM Station WHERE "+
                                               "StationID=?";
                           PreparedStatement psDelStation = BTrek.getDB().getPreStat(delStation);

                           String stnIDValue; 

                           String newStnIDValue;
                           String stnNoWOInfeed;
                           String stnVal = "";

                           for (int i=0; i<totalStQueryVec.size(); i++){
                               System.out.println("totalStQueryVec.size(): "+totalStQueryVec.size());
                               stnIDValue = totalStQueryVec.elementAt(i).toString();
                               System.out.println ("StnIDVALUE: " + stnIDValue);


                               for (int k=0; k<stnIDValue.length(); k++)
                               {
                                   char lastIndexStn = stnIDValue.charAt(k);

                                   if (lastIndexStn == 'b' || lastIndexStn == 'c' || lastIndexStn == 'd')
                                   {
                                       stnNoWOInfeed = removeChar(stnIDValue, lastIndexStn);
                                       stnVal = stnNoWOInfeed;
                                   }
                                   else{
                                       stnVal = stnIDValue;
                                      System.out.println ("stnVal else: " +stnVal + " numeric");

                                   } 
                               }
                               newStnIDValue = stnVal;
                               System.out.println ("newStnIDValue: " +newStnIDValue);

                               int stnVal_Int = Integer.parseInt(newStnIDValue);
                               System.out.println ("StnVal_Int: "+stnVal_Int);

                               if (stnVal_Int > numStation){
                                   psDelStation.setString(1, newStnIDValue);
                                   BTrek.getDB().preQueryToUpdateDB(psDelStation);
                               }
                           }
                       }

                        else if(totalStValue < numStation){
                            //insert new station database
                            String insStation = "INSERT INTO Station "+
                                                "(ProdLine, StationID, LoginStatus, IsAssigned, Alive, "+
                                                "EmpID, EmpFName, EmpLName, LEDName, CurOpCode, "+
                                                "Shift, CurDesignCode, CurWkDate, MachRepair) "+
                                                "VALUES (?,?,'N','N','N',"+
                                                "'','','','','', -1, '', '1970-1-1', 'N')";
                            PreparedStatement psInsStation = BTrek.getDB().getPreStat(insStation);
                            String stnID = "";

                            psInsStation.setString(1, prodLine);
                            for(int i=(totalStValue+1); i <= numStation; i++){
                                stnID = Integer.toString(i);  
                                psInsStation.setString(2, stnID);
                                BTrek.getDB().preQueryToUpdateDB(psInsStation);
                            }
                        }

                        //save local setting
                        saveLocalSetting();
                         if(!QCStn1Txt.getText().toString().equals("")){  
                             if(!QCStn1Txt.getText().toString().equals(QCSTN1)){ 
                               BTrek.gettcpclient().sendData("updatestation="+QCStn1Txt.getText());}
                         }
                         if(!QCStn2Txt.getText().toString().equals("")){  
                              if(!QCStn2Txt.getText().toString().equals(QCSTN2)){  
                                    BTrek.gettcpclient().sendData("updatestation="+QCStn2Txt.getText());}
                         }
                         //Fiza 211025 Added QC
                         
                         if(!QCStn3Txt.getText().toString().equals("")){                               
                         	if(!QCStn3Txt.getText().toString().equals(QCSTN3)){ 
							   BTrek.gettcpclient().sendData("updatestation="+QCStn3Txt.getText());}
                         }
                         if(!QCStn4Txt.getText().toString().equals("")){  
                              if(!QCStn4Txt.getText().toString().equals(QCSTN4)){  
                                    BTrek.gettcpclient().sendData("updatestation="+QCStn4Txt.getText());}
                         }  
                         
                         if(!Inspectiontxt.getText().toString().equals("")){
                             if(!Inspectiontxt.getText().toString().equals(Inspect)){
                                   BTrek.gettcpclient().sendData("updatestation="+Inspectiontxt.getText());}
                         }   
                         if(!OLStn1Txt.getText().toString().equals("")){
                              if(!OLStn1Txt.getText().toString().equals(OLSTN1)){
                                   BTrek.gettcpclient().sendData("updatestation="+OLStn1Txt.getText());}
                         }     
                        if(!OLStn2Txt.getText().toString().equals("")){
                            if(!OLStn2Txt.getText().toString().equals(OLSTN2)){
                               BTrek.gettcpclient().sendData("updatestation="+OLStn2Txt.getText());}
                         }     

                       if(!changingtypeOL1.equals(OLSTN1TYPE_Srv)){
                               BTrek.gettcpclient().sendData("updatestation="+OLStn1Txt.getText());
                            }
                        BTrek.bridgeinfo();
                        BTrek.gettcpclient().sendData("confirmsetup!");
                        closeFrame();
//                                                        
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,"Save action\n"+ ex, BTrek.getRBString("Message"), 1);
//                                                System.out.println ("Save action");
                }

                //System.out.println(this.getSize());
            }
        });
        
        
    }

    private void loadLocalSetting(){
        try{
            Vector DecimalPlace = new Vector();
            DecimalPlace.add("0");
            DecimalPlace.add("1");
            DecimalPlace.add("2");
            DecimalPlace.add("3");
            DecimalPlace.add("4");
            PieceRateCB.setModel(new DefaultComboBoxModel(DecimalPlace));
            SAMCB.setModel(new DefaultComboBoxModel(DecimalPlace));
            MoneyCB.setModel(new DefaultComboBoxModel(DecimalPlace));
            PayRateCB.setModel(new DefaultComboBoxModel(DecimalPlace));
            
               psHDeclength.setString(1, BTrek.getProductionLine());
               ResultSet dec_lenght = psHDeclength.executeQuery();
               while(dec_lenght.next()){
                LPIECERATE = dec_lenght.getString("LPIECERATE");//LPIECERATE,EFFICIENCY,LPAYRATE,SAM;
                EFFICIENCY = dec_lenght.getString("EFFICIENCY");
                LPAYRATE = dec_lenght.getString("LPAYRATE");
                SAM = dec_lenght.getString("SAM");
               }
            Vector OverLoadStationComboBox = new Vector();
            OverLoadStationComboBox.add(BTrek.getRBString("GSnormal"));
            OverLoadStationComboBox.add(BTrek.getRBString("GSautocollect"));
            OLStn1CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
            OLStn2CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
            OLStn1CB.setSelectedItem(BTrek.getOLStn1Type());
            OLStn1CB.setEditable(false);
            OLStn1CB.setEnabled(false);
           // OLStn2CB.setSelectedItem(OverLoadStationComboBox);
            OLStn2CB.setSelectedItem(BTrek.getOLStn2Type());
            OLStn2CB.setEditable(false);
            OLStn2CB.setEnabled(false);
            //get the availabel com port
            CommPortIdentifier curPortID;
            Enumeration en = CommPortIdentifier.getPortIdentifiers();

            Vector portVec = new Vector();

            // iterate through the ports.
            while (en.hasMoreElements()) {
                curPortID = (CommPortIdentifier) en.nextElement();
                if (curPortID.getPortType() == CommPortIdentifier.PORT_SERIAL) {
                    //System.out.println("Avaliable COM PORT: "+curPortID.getName());
                    portVec.add(curPortID.getName());
                }
            }
            
            
            //refresh comboBox for the Comport
//            comCB.setModel(new DefaultComboBoxModel(portVec));
            if(BTrek.getCalCode() == 'P')
            {pieceRateRadio.setSelected(true);}
            else
            {stdTimeRadio.setSelected(true);}
             if("NORMAL".equals(BTrek.getBuf_Type()))
                LoadRadio.setSelected(true);
            //else /*if(BTrek.getBuf_Type() == "UNLOAD")*/
            //else if(BTrek.getBuf_Type() == "UNLOAD")
            //    UnloadRadio.setSelected(true);
             else if("BUFFER".equals(BTrek.getBuf_Type()))                              //added fiza on 160621
                 BothRadio.setSelected(true); //added fiza on 161221
             else
                 UnloadRadio.setSelected(true); //added fiza on 161221
             
            String SETUP_FILE_NAME = BTrek.globalsetting();
           // String SETUP_FILE_NAME = "setup/globalSetting.mrt";
            //read the global setting file to initialise the database IP address
            File setupFile = new File(SETUP_FILE_NAME);
            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
               // BufferedReader br = new BufferedReader(fr); 
                BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(setupFile), "UTF-8"));

                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                    }
                    else if(newLine.charAt(0) == '/'){
                        //System.out.println("\tIgnore Comment Line");
                    }
                    else{
                        //System.out.println("\t"+newLine);
                        StringTokenizer token = new StringTokenizer(newLine, "=");

                        String GlobalVarName = "";
                        String GlobalVarValue = "";
                        
                        saveButton.setEnabled(false);
                        cancelButton.setEnabled(false);
                        //closeButton.setEnabled(false);
                        setStationButton.setEnabled(false);


                        try{
		                    GlobalVarName = token.nextToken();
                                    GlobalVarName = GlobalVarName.trim();
                                    
                                    if(GlobalVarName.equals("ICON_PATH")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        iconPathTxt.setText(GlobalVarValue);
                                        iconPathTxt.setEditable(false);
		                    }
		                    else if(GlobalVarName.equals("DESIGN_IMAGE_PATH")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        designPathTxt.setText(GlobalVarValue);
                                        designPathTxt.setEditable(false);
		                    }
		                    else if(GlobalVarName.equals("EMPLOYEE_IMAGE_PATH")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        empPathTxt.setText(GlobalVarValue);
                                        empPathTxt.setEditable(false);
		                    }
                                     else  if(GlobalVarName.equals("EMP_IN_OUT")){
                                        GlobalVarValue = token.nextToken();
                                        GlobalVarValue = GlobalVarValue.trim();
                                        EMP_IN_OUTTxt.setText(GlobalVarValue);
                                    }
		                   
		                    else if(GlobalVarName.equals("DB_BACKUP_PATH")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        DBBkupPathTxt.setText(GlobalVarValue);
                                        DBBkupPathTxt.setEditable(false);
		                    }
		                    else if(GlobalVarName.equals("AUTOBACKUP")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        if(GlobalVarValue.equalsIgnoreCase("Y")){
		                            autoBkUpChkB.setSelected(true);
                                        }
                                        autoBkUpChkB.setEnabled(false);
		                    }
		                    else if(GlobalVarName.equals("PieceRateDecimal")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                      //  PieceRateCB.setSelectedItem(GlobalVarValue);
                                         PieceRateCB.setSelectedItem(LPIECERATE);
                                        PieceRateCB.setEditable(false);
                                        PieceRateCB.setEnabled(false);
		                    }
		                    else if(GlobalVarName.equals("SAMDecimal")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        //SAMCB.setSelectedItem(GlobalVarValue);
                                        SAMCB.setSelectedItem(SAM);
                                        SAMCB.setEditable(false);
                                        SAMCB.setEnabled(false);
		                    }//LPIECERATE,EFFICIENCY,LPAYRATE,SAM;
		                    else if(GlobalVarName.equals("MoneyDecimal")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        //MoneyCB.setSelectedItem(GlobalVarValue);
		                        MoneyCB.setSelectedItem(EFFICIENCY);
                                        MoneyCB.setEditable(false);
                                        MoneyCB.setEnabled(false);
		                    }
		                    else if(GlobalVarName.equals("PayRateDecimal")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                       // PayRateCB.setSelectedItem(GlobalVarValue);
		                        PayRateCB.setSelectedItem(LPAYRATE);
                                        PayRateCB.setEditable(false);
                                        PayRateCB.setEnabled(false);

		                    }
		
		                    else if(GlobalVarName.equals("FactoryName")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        facNameTxt.setText(GlobalVarValue);
                                        facNameTxt.setEditable(false);
		                    }
		                    else if(GlobalVarName.equals("FactoryAddr")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        facAddrTxt.setText(GlobalVarValue);
                                        facAddrTxt.setEditable(false);
		                    }
		                    else if(GlobalVarName.equals("ActivationKey")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        activationKeyTxt.setText(GlobalVarValue);
                                        activationKeyTxt.setEditable(false);
		                    }
                                    else if(GlobalVarName.equals("HIDEDAY")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        chbox_hideday=GlobalVarValue;
		                    }
                                    else if(GlobalVarName.equals("NORMAL")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        if(GlobalVarValue.toUpperCase().equals("TRUE"))
                                        {
                                          chkNormal.setSelected(true);
                                        }
                                       // chkNormal.setEnabled(false);
		                    }
                                    else if(GlobalVarName.equals("BRIDGE")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        if(GlobalVarValue.toUpperCase().equals("TRUE"))
                                        {
                                          chkBridge.setSelected(true);
                                        }
                                       // chkBridge.setEnabled(false);
		                    }
                                    else if(GlobalVarName.equals("BUFFER")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        if(GlobalVarValue.toUpperCase().equals("TRUE"))
                                        {
                                          chkBuffer.setSelected(true);
                                        }
                                      //  chkBuffer.setEnabled(false);
		                    }
	                    } catch (Exception exToken){
	                    	System.err.println("loadImagePathNLang: "+exToken);
	                    	if(!GlobalVarName.equals("")){ 
		                    	JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal")+GlobalVarName+" ", BTrek.getRBString("Message"), 1);
	                    	}
	                    	else{
		                    	JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal"), BTrek.getRBString("Message"), 1);
	                    	}
	                    	System.exit(1);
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
    
    private void loadLocalSettingInitial(){
        try{
            Vector DecimalPlace = new Vector();
            DecimalPlace.add("0");
            DecimalPlace.add("1");
            DecimalPlace.add("2");
            DecimalPlace.add("3");
            DecimalPlace.add("4");
            PieceRateCB.setModel(new DefaultComboBoxModel(DecimalPlace));
            SAMCB.setModel(new DefaultComboBoxModel(DecimalPlace));
            MoneyCB.setModel(new DefaultComboBoxModel(DecimalPlace));
            PayRateCB.setModel(new DefaultComboBoxModel(DecimalPlace));
            
            Vector OverLoadStationComboBox = new Vector();
            
            OverLoadStationComboBox.add(BTrek.getRBString("GSnormal"));
            OverLoadStationComboBox.add(BTrek.getRBString("GSautocollect"));
            OLStn1CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
            OLStn2CB.setModel(new DefaultComboBoxModel(OverLoadStationComboBox));
       
            OLStn1CB.setSelectedItem(OverLoadStationComboBox);
            OLStn1CB.setEnabled(true);
            OLStn2CB.setSelectedItem(OverLoadStationComboBox);
            OLStn2CB.setEnabled(true);

            CommPortIdentifier curPortID;

       Enumeration en = CommPortIdentifier.getPortIdentifiers();

            Vector portVec = new Vector();

            // iterate through the ports.
            while (en.hasMoreElements()) {
                curPortID = (CommPortIdentifier) en.nextElement();
                if (curPortID.getPortType() == CommPortIdentifier.PORT_SERIAL) {
                    portVec.add(curPortID.getName());
                }
            }
            
            String SETUP_FILE_NAME = BTrek.globalsetting();
           
            File setupFile = new File(SETUP_FILE_NAME);
            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);

                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                    }
                    else if(newLine.charAt(0) == '/'){
                        //System.out.println("\tIgnore Comment Line");
                    }
                    else{
                        //System.out.println("\t"+newLine);
                        StringTokenizer token = new StringTokenizer(newLine, "=");

                        String GlobalVarName = "";
                        String GlobalVarValue = "";
                        
                        saveButton.setEnabled(true);
                        cancelButton.setEnabled(true);
                        closeButton.setEnabled(true);
                        setStationButton.setEnabled(true);

                        try{
		                    GlobalVarName = token.nextToken();
                                    GlobalVarName = GlobalVarName.trim();


		                    if(GlobalVarName.equals("ICON_PATH")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        iconPathTxt.setText(GlobalVarValue);
 
		                    }
		                    else if(GlobalVarName.equals("DESIGN_IMAGE_PATH")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        designPathTxt.setText(GlobalVarValue);
    
		                    }
		                    else if(GlobalVarName.equals("EMPLOYEE_IMAGE_PATH")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        empPathTxt.setText(GlobalVarValue);
 
		                    }
                                    else  if(GlobalVarName.equals("EMP_IN_OUT")){
                                        GlobalVarValue = token.nextToken();
                                        GlobalVarValue = GlobalVarValue.trim();
                                        EMP_IN_OUTTxt.setText(GlobalVarValue);
                                    }
		                    
		                    else if(GlobalVarName.equals("DB_BACKUP_PATH")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        DBBkupPathTxt.setText(GlobalVarValue);
                                        
		                    }
		                    else if(GlobalVarName.equals("AUTOBACKUP")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        if(GlobalVarValue.equalsIgnoreCase("Y")){
		                            autoBkUpChkB.setSelected(true);
                                        }
                                        autoBkUpChkB.setEnabled(true);
		                    }
		                    else if(GlobalVarName.equals("PieceRateDecimal")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        PieceRateCB.setSelectedItem(GlobalVarValue);
                                        PieceRateCB.setEnabled(true);
                                        
		                    }
		                    else if(GlobalVarName.equals("SAMDecimal")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        SAMCB.setSelectedItem(GlobalVarValue);
                                        SAMCB.setEnabled(true);
		                    }
		                    else if(GlobalVarName.equals("MoneyDecimal")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        MoneyCB.setSelectedItem(GlobalVarValue);
                                        MoneyCB.setEnabled(true);
		                    }
		                    else if(GlobalVarName.equals("PayRateDecimal")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        PayRateCB.setSelectedItem(GlobalVarValue);
                                        PayRateCB.setEnabled(true);
		                    }
		
		                    else if(GlobalVarName.equals("FactoryName")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        facNameTxt.setText(GlobalVarValue);
                                       
		                    }
		                    else if(GlobalVarName.equals("FactoryAddr")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        facAddrTxt.setText(GlobalVarValue);
                                       
		                    }
		                    else if(GlobalVarName.equals("ActivationKey")){
			                    GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
		
		                        activationKeyTxt.setText(GlobalVarValue);
                                       
		                    }
                                     else if(GlobalVarName.equals("HIDEDAY")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        chbox_hideday=GlobalVarValue;
		                    }
                                    else if(GlobalVarName.equals("NORMAL")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        if(GlobalVarValue.toUpperCase().equals("TRUE"))
                                          chkNormal.setSelected(true);
                                      //  chbox_hideday=GlobalVarValue;
		                    }
                                    else if(GlobalVarName.equals("BRIDGE")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        if(GlobalVarValue.toUpperCase().equals("TRUE"))
                                          chkBridge.setSelected(true);
                                      //  chbox_hideday=GlobalVarValue;
		                    }
                                    else if(GlobalVarName.equals("BUFFER")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        if(GlobalVarValue.toUpperCase().equals("TRUE"))
                                          chkBuffer.setSelected(true);
                                      //  chbox_hideday=GlobalVarValue;
		                    }

	                    } catch (Exception exToken){
	                    	System.err.println("loadImagePathNLang: "+exToken);
	                    	if(!GlobalVarName.equals("")){
		                    	JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal ")+GlobalVarName+" ", BTrek.getRBString("Message"), 1);
	                    	}
	                    	else{
		                    	JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal "), BTrek.getRBString("Message"), 1);
	                    	}
	                    	System.exit(1);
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

    private void saveLocalSetting(){
        try{
            //String SETUP_FILE_NAME = "setup/globalSetting.mrt";
            //String SETUP_FILE_NAME2 = "setup/globalSetting2.mrt";
            String SETUP_FILE_NAME = BTrek.globalsetting();
            String SETUP_FILE_NAME2 = BTrek.globalsetting2();
            File setupFile = new File(SETUP_FILE_NAME);
            File setupFile2 = new File(SETUP_FILE_NAME2);

            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);
                FileWriter fw     = new FileWriter(setupFile2);
                BufferedWriter bw = new BufferedWriter(fw);

                while ((newLine = br.readLine()) != null) {
                   // System.out.println("newLine " + newLine);
                    if(newLine.trim().equals("")){
                       // System.out.println("\tEmpty line");
                        bw.write(newLine);
                        bw.newLine();
                    }
                    else if(newLine.charAt(0) == '/'){
                       // System.out.println("\tIgnore Comment Line");
                        bw.write(newLine);
                        bw.newLine();
                    }
                    else{
                       // System.out.println("\t asasa"+newLine);
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = token.nextToken();
                        GlobalVarName = GlobalVarName.trim();
                        System.out.println(GlobalVarName+"|");//+GlobalVarValue);

                        if(GlobalVarName.equals("ICON_PATH")){
                            bw.write(GlobalVarName+"="+iconPathTxt.getText());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("DESIGN_IMAGE_PATH")){
                            bw.write(GlobalVarName+"="+designPathTxt.getText());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("EMPLOYEE_IMAGE_PATH")){
                            bw.write(GlobalVarName+"="+empPathTxt.getText());
                            bw.newLine();
                        }
                        else  if(GlobalVarName.equals("EMP_IN_OUT")){
                                        
                            bw.write(GlobalVarName+"="+EMP_IN_OUTTxt.getText());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("COMPORT")){
                            bw.write(GlobalVarName+"=COM");//+comCB.getSelectedItem().toString());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("PieceRateDecimal")){
                            bw.write(GlobalVarName+"="+PieceRateCB.getSelectedItem().toString());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("SAMDecimal")){
                            bw.write(GlobalVarName+"="+SAMCB.getSelectedItem().toString());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("MoneyDecimal")){
                            bw.write(GlobalVarName+"="+MoneyCB.getSelectedItem().toString());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("PayRateDecimal")){
                            bw.write(GlobalVarName+"="+PayRateCB.getSelectedItem().toString());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("DB_BACKUP_PATH")){
                            bw.write(GlobalVarName+"="+DBBkupPathTxt.getText());
                            bw.newLine();
                        }
                       
                        else if(GlobalVarName.equals("AUTOBACKUP")){
                            if(autoBkUpChkB.isSelected()){
                                bw.write(GlobalVarName+"= Y");
                            }
                            else{
                                bw.write(GlobalVarName+"= N");
                            }
                            bw.newLine();

                        }
                        else if(GlobalVarName.equals("FactoryName")){
                            BTrek.FACTORY_NAME=facNameTxt.getText();
                            bw.write(GlobalVarName+"="+facNameTxt.getText());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("FactoryAddr")){
                            bw.write(GlobalVarName+"="+facAddrTxt.getText());
                            bw.newLine();
                        }
                        else if(GlobalVarName.equals("ActivationKey")){
                            bw.write(GlobalVarName+"="+activationKeyTxt.getText());
                            bw.newLine();
                        }
                         else if(GlobalVarName.equals("HIDEDAY")){
//                            bw.write(GlobalVarName+"="+chbox_hideday);
                             if(HideDay.isSelected()){
                                bw.write(GlobalVarName+"=Y");
                            }
                            else{
                                bw.write(GlobalVarName+"=N");
                            }
                            bw.newLine();
		         }
                         else if(GlobalVarName.equals("NORMAL")){
//                            bw.write(GlobalVarName+"="+chbox_hideday);
                             if(chkNormal.isSelected()){
                                bw.write(GlobalVarName+"=TRUE");
                                BTrek.setSetupType_Normal(true);
                            }
                            else{
                                bw.write(GlobalVarName+"=FALSE");
                                BTrek.setSetupType_Normal(false);
                            }
                            bw.newLine();
		         }
                          else if(GlobalVarName.equals("BRIDGE")){
//                            bw.write(GlobalVarName+"="+chbox_hideday);
                             if(chkBridge.isSelected()){
                                bw.write(GlobalVarName+"=TRUE");
                                BTrek.setSetupType_Bridge(true);
                            }
                            else{
                                bw.write(GlobalVarName+"=FALSE");
                                BTrek.setSetupType_Bridge(false);
                            }
                            bw.newLine();
		         }
                          else if(GlobalVarName.equals("BUFFER")){
//                            bw.write(GlobalVarName+"="+chbox_hideday);
                             if(chkBuffer.isSelected()){
                                bw.write(GlobalVarName+"=TRUE");
                                BTrek.setSetupType_Buffer(true);
                            }
                            else{
                                bw.write(GlobalVarName+"=FALSE");
                                BTrek.setSetupType_Buffer(false);
                            }
                            bw.newLine();
		         }
                        else{
                            bw.write(newLine);
                            bw.newLine();
                        }
                    }
 
                }
           
                br.close();
                bw.flush();
                bw.close();

                setupFile.delete();
                setupFile2.renameTo(new File(SETUP_FILE_NAME));
            }
        } catch (Exception ex){
          //  JOptionPane.showMessageDialog(null,"saveLocalSetting "+ ex);
            System.out.println("saveLocalSetting "+ ex);
        }
    }


    private void closeFrame(){
        GlobalSetupFrame.dispose();

        if(exitBTrekFlag){
            BTrek.gettcpclient().sendData("closeserver!");
            //close database access
            BTrek.close_DB_Access();
            System.exit(1);
        }

    }
    
  
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/

    public void showFrame() throws SQLException{
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(GlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
             
         setIconImage(icon);
        displayGlobal();
        StoreBSTN1=bStn1Txt.getText();StoreBSTN2=bStn2Txt.getText();StoreBSTN3=bStn3Txt.getText(); StoreBSTN4=bStn4Txt.getText();
        StoreBSTN5=bStn5Txt.getText();StoreBSTN6=bStn6Txt.getText();StoreBSTN7=bStn7Txt.getText();StoreBSTN8=bStn8Txt.getText();
        StoreBSTN9=bStn9Txt.getText();StoreBSTN10=bStn10Txt.getText();
        StoreBSTN11=bStn11Txt.getText();StoreBSTN12=bStn12Txt.getText();StoreBSTN13=bStn13Txt.getText(); StoreBSTN14=bStn14Txt.getText();
        StoreBSTN15=bStn15Txt.getText();StoreBSTN16=bStn16Txt.getText();StoreBSTN17=bStn17Txt.getText();StoreBSTN18=bStn18Txt.getText();
        StoreBSTN19=bStn19Txt.getText();StoreBSTN20=bStn20Txt.getText();
        StoreInbuffStnTxt=InbuffStnTxt.getText(); StoreOutbuffStnTxt=OutbuffStnTxt.getText();
        StoreRetbuffStnTxt=RetbuffStnTxt.getText(); StoreLoopbuffStnTxt=LoopbuffStnTxt.getText();
        editButton.setEnabled(true);
        exitBTrekFlag = false;
    }


    public void InitialSetUpFrame(){
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(GlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
             
            setIconImage(icon);
        
        displayGlobalInitial();
        GlobalSetupFrame.show();
        editButton.setEnabled(false);
        exitBTrekFlag = true;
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
          GlobalSetupFrame.setAlwaysOnTop(false);
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(GlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
             
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
    
    public void UpdateProdLine()
    {
        try
        {
            String updateSetup="Update SETUP set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateStation="Update STATION set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateStationAssign="Update STATIONASSIGN set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateQcrejectewrec="Update QCREJECTEWREC set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateQcrejectmatrec="Update QCREJECTMATREC set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateQcrepairrec="Update QCREPAIRREC set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updatePusherCounter="Update PUSHERCOUNTER set Prodline='"+prodLineNoTxt.getText()+"'";
            String updateNowDuration="Update NOWDURATION set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateInOutTable="Update IN_OUTFEEDTABLE set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateHangerSeq="Update HANGERSEQ set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateEWL="Update EWL set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateEMPInOut="Update EMP_IN_OUT set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateDecLength="Update DecLength set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateBufAssign="Update BUFASSIGNDB set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateBridgeSTNID="Update BRIDGESTNID set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateBreakTime="Update BREAKTIME set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateBufSTN="Update ONLINE_GLOBALDB.dbo.BUFSTNDB set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateMO="Update ONLINE_GLOBALDB.dbo.MO set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateMOQuantity="Update ONLINE_GLOBALDB.dbo.MOQUANTITY set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateProduction="Update ONLINE_GLOBALDB.dbo.PRODUCTION set PRODLINE='"+prodLineNoTxt.getText()+"'";
            String updateShippingMode="Update ONLINE_GLOBALDB.dbo.SHIPPINGMODE set PRODLINE='"+prodLineNoTxt.getText()+"'"; 
            BTrek.getDB().queryToUpdateDB(updateStation);
            BTrek.getDB().queryToUpdateDB(updateSetup);
            BTrek.getDB().queryToUpdateDB(updateStationAssign);
            BTrek.getDB().queryToUpdateDB(updateQcrejectewrec);
            BTrek.getDB().queryToUpdateDB(updateQcrejectmatrec);
            BTrek.getDB().queryToUpdateDB(updateQcrepairrec);
            BTrek.getDB().queryToUpdateDB(updatePusherCounter);
            BTrek.getDB().queryToUpdateDB(updateNowDuration);
            BTrek.getDB().queryToUpdateDB(updateInOutTable);
            BTrek.getDB().queryToUpdateDB(updateHangerSeq);
            BTrek.getDB().queryToUpdateDB(updateEWL);
            BTrek.getDB().queryToUpdateDB(updateEMPInOut);
            BTrek.getDB().queryToUpdateDB(updateDecLength);
            BTrek.getDB().queryToUpdateDB(updateBufAssign);
            BTrek.getDB().queryToUpdateDB(updateBridgeSTNID);
            BTrek.getDB().queryToUpdateDB(updateBreakTime);
            BTrek.getDB().queryToUpdateDB(updateBufSTN);
            BTrek.getDB().queryToUpdateDB(updateMO);
            BTrek.getDB().queryToUpdateDB(updateMOQuantity);
            BTrek.getDB().queryToUpdateDB(updateProduction);
            BTrek.getDB().queryToUpdateDB(updateShippingMode);
            //JOptionPane.showMessageDialog(null,"Production Line Updated");
        }
        catch(Exception ex)
        {
            JOptionPane.showMessageDialog(null,"Error : Update Production Line\n"+ ex, BTrek.getRBString("Message"), 1);
        }
    }
}
