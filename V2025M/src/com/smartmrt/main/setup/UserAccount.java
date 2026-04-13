// $Id: UserAccount.java,v 1.5 2006/01/19 00:56:05 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.main.setup;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.smartmrt.main.security.*;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes

import java.util.*;
import java.text.*;
import javax.swing.text.*;
import javax.swing.border.*;
import javax.swing.table.*;

import javax.swing.event.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.ButtonBarFactory;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class UserAccount extends JFrame
            implements ActionListener, WindowListener, ListSelectionListener
{

    JFrame userAccFrame;
    JPanel contentPane;

    JPanel leftMainPanel, rightMainPanel, rightNewAccPanel, rightEditPasswdPanel, rightEditGrpPanel;

    JPanel leftGrpSetupPanel, rightGrpSetupPanel;

    static int PANEL_HEIGHT = 500;

    // --------- right main panel ---------------
    JRadioButton newAccRB, editPasswdRB, editGrpRB, delAccRB, grpAccRB;
    JButton mainNextButton, mainCloseButton;
    JTable userTable;
    JScrollPane userSP;

    // --------- right new account panel --------------
    JTextField userNameTxt;
    JPasswordField newPasswdTxt, confirmedPasswdTxt;
    JComboBox userGrpCB;
    JButton newAccBackButton, newAccConfirmButton, newAccCloseButton;

    // -------- right edit Passwd panel ------------------
    JTextField editPasswdUserNameTxt;
    JPasswordField editPasswdNewPasswdTxt, editPasswdConfirmedPasswdTxt;
    JButton editPasswdBackButton, editPasswdSaveButton, editPasswdCloseButton;

    // -------- right edit grp panel ------------------
    JTextField editGrpUserNameTxt;
    JComboBox editGrpUserGrpCB;
    JButton editGrpBackButton, editGrpSaveButton, editGrpCloseButton;

    // -------- left and right grp setup panel -----------------
    JCheckBox userAccChkB, globalChkB, wkShiftChkB;
    JCheckBox dbBkUpRstChkB;
    JCheckBox databaseChkB, mainDataChkB, empChkB, offDayChkB, payCatChkB;
    JCheckBox cuttingRmChkB;
    JCheckBox prodChkB, prodMangChkB, prodSkillChkB, prodEditChkB;
    JCheckBox QCChkB;
    JCheckBox payrollChkB;
    JCheckBox toolChkB;
    JCheckBox changeBundleChkB;

    JTextField userGrpIDTxt, userGrpDescTxt;
    JTable grpTable;
    JScrollPane grpSP;

    JButton grpSetupNewButton, grpSetupEditButton, grpSetupDelButton;
    JButton grpSetupSaveButton, grpSetupCancelButton;
    JButton grpSetupBackButton, grpSetupCloseButton;

    // --- database variables -----------------------
    Vector userColName;
    Vector userGrpDataVec;
    Vector grpColName;


    static String userQuery = "SELECT UserName, GroupID FROM User_Account ORDER BY UserName";
    static String userGrpQuery = "SELECT GroupID, GroupDesc FROM User_Group ORDER BY GroupID";
    static String grpDetailQuery = "SELECT UserSetup, GlobalSetup, WkShiftSetup, "+
                                   "DatabaseSetup, MainDataSetup, EmpDataSetup, OffDaySetup, PayCatSetup, "+
                                   "CuttingRmSetup, ProdSetup, SkillSetup, EditSetup, QCSetup, PayrollSetup, "+
                                   "ToolSetup, ChangeBundleSetup, Bkup_Restore "+
                                   "FROM User_Group WHERE GroupID=?";

    static String insNewUserQuery = "INSERT INTO User_Account (UserName, Passwd, GroupID) "+
                                    "VALUES (?,?,?)";

    static String updPasswdQuery = "UPDATE User_Account SET Passwd=? WHERE UserName=?";
    static String updUserGrpQuery = "UPDATE User_Account SET GroupID=? WHERE UserName=?";
    static String delUserQuery = "DELETE FROM User_Account WHERE UserName=?";

    static String insGrpQuery = "INSERT INTO User_Group "+
                                "(GroupID, GroupDesc, UserSetup, GlobalSetup, WkShiftSetup, "+
                                "DatabaseSetup, MainDataSetup, EmpDataSetup, OffDaySetup, PayCatSetup, "+
                                "CuttingRmSetup, ProdSetup, SkillSetup, EditSetup, QCSetup, PayrollSetup, "+
                                "ToolSetup, ChangeBundleSetup, Bkup_Restore) VALUES "+
                                "(?,?,?,?,?,"+
                                "?,?,?,?,?,"+
                                "?,?,?,?,?,?,"+
                                "?,?,?)";

    static String updGrpQuery = "UPDATE User_Group SET "+
                                "GroupDesc=?, UserSetup=?, GlobalSetup=?, WkShiftSetup=?, "+
                                "DatabaseSetup=?, MainDataSetup=?, EmpDataSetup=?, OffDaySetup=?, PayCatSetup=?, "+
                                "CuttingRmSetup=?, ProdSetup=?, SkillSetup=?, EditSetup=?, QCSetup=?, PayrollSetup=?, "+
                                "ToolSetup=?, ChangeBundleSetup=?, Bkup_Restore=? "+
                                "WHERE GroupID=?";

    static String delGrpQuery = "DELETE FROM User_Group WHERE GroupID=?";

    static PreparedStatement psUserQuery;
    static PreparedStatement psUserGrpQuery;
    static PreparedStatement psInsNewUserQuery;
    static PreparedStatement psUpdPasswdQuery;
    static PreparedStatement psUpdUserGrpQuery;
    static PreparedStatement psDelUserQuery;
    static PreparedStatement psGrpDetailQuery;

    static PreparedStatement psInsGrpQuery;
    static PreparedStatement psUpdGrpQuery;
    static PreparedStatement psDelGrpQuery;

    //constructor
    public UserAccount(){
        super(BTrek.getRBString("UAFrameTitle")); //iconifiable

        userAccFrame = this;
        //userAccFrame.setSize(new Dimension(600,PANEL_HEIGHT));

        //add Internal frame Listener
        this.addWindowListener(this);

        initializeVar();
        createContent();
        pack();
        //setVisible(true);

        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);


    }

    private void initializeVar(){

        userColName = new Vector();
        userColName.add(BTrek.getRBString("UAColUsrName"));
        userColName.add(BTrek.getRBString("UAColGrpID"));

        grpColName = new Vector();
        grpColName.add(BTrek.getRBString("UAColGrp"));
        grpColName.add(BTrek.getRBString("UAColGrpDesc"));

        try{
            psUserQuery = BTrek.getDB().getPreStat(userQuery);
            psUserGrpQuery = BTrek.getDB().getPreStat(userGrpQuery);
            psInsNewUserQuery = BTrek.getDB().getPreStat(insNewUserQuery);
            psUpdPasswdQuery = BTrek.getDB().getPreStat(updPasswdQuery);
            psUpdUserGrpQuery = BTrek.getDB().getPreStat(updUserGrpQuery);
            psDelUserQuery = BTrek.getDB().getPreStat(delUserQuery);
            psGrpDetailQuery = BTrek.getDB().getPreStat(grpDetailQuery);
            psInsGrpQuery = BTrek.getDB().getPreStat(insGrpQuery);
            psUpdGrpQuery = BTrek.getDB().getPreStat(updGrpQuery);
            psDelGrpQuery = BTrek.getDB().getPreStat(delGrpQuery);

        } catch (Exception ex){
            JOptionPane.showMessageDialog(userAccFrame, "UserAccount: initializeVar()\n"+ex, BTrek.getRBString("Message"), 1);
        }

    }

    private void createContent (){
        // -------------- create left main panel that display main selection option -----
        leftMainPanel = new JPanel(new BorderLayout()){
                            public void paintComponent(Graphics g){
                                Graphics2D g2 = (Graphics2D)g;
                                int width = getWidth();
                                int height = getHeight();

                                Paint gradientBG = new GradientPaint(0, 0, Color.WHITE,
                                                                     width, height, new Color(220,215,200));
                                g2.setPaint(gradientBG);
                                g2.fillRect(0, 0, width, height);
                                super.paintComponent(g);
                            }
                        };
        leftMainPanel.setOpaque(false);  // we promise to paint the entire background
        leftMainPanel.setPreferredSize(new Dimension(250,PANEL_HEIGHT));

        ImageIcon logoImageIcon = new ImageIcon("images/logo/MRTlogo.png");
        JLabel logoImage = new JLabel(logoImageIcon);
        leftMainPanel.add(logoImage, BorderLayout.SOUTH);


        // -------------- create right main panel that display main selection option -----

        newAccRB = new JRadioButton(BTrek.getRBString("UANewUsrAcc"));
        editPasswdRB = new JRadioButton(BTrek.getRBString("UAChgUsrPasswd"));
        editGrpRB = new JRadioButton(BTrek.getRBString("UAChgUsrGrp"));
        delAccRB = new JRadioButton(BTrek.getRBString("UADelUsrAcc"));
        grpAccRB = new JRadioButton(BTrek.getRBString("UASetUsrGrp"));

        //set a group to allow only single selection of the radio button
        ButtonGroup setupGrp = new ButtonGroup();
        setupGrp.add(newAccRB);
        setupGrp.add(editPasswdRB);
        setupGrp.add(editGrpRB);
        setupGrp.add(delAccRB);
        setupGrp.add(grpAccRB);

        mainNextButton = new JButton(BTrek.getRBString("NextButton"));
        mainCloseButton = new JButton(BTrek.getRBString("CloseButton"));
        mainNextButton.addActionListener(this);
        mainCloseButton.addActionListener(this);

        userTable = new JTable();
        userSP = new JScrollPane(userTable);
        userSP.setPreferredSize(new Dimension(400,200));
        userSP.setBorder(new EmptyBorder(0,0,0,0));
        userSP.getViewport().setBackground(Color.WHITE);

        Container contentFrame = userAccFrame.getContentPane();

        contentPane = new JPanel(new BorderLayout());
        contentFrame.add(contentPane, BorderLayout.CENTER);


        rightMainPanel = new JPanel(new BorderLayout());
        rightMainPanel.setPreferredSize(new Dimension(400,PANEL_HEIGHT));


        FormLayout layout = new FormLayout("15dlu, F:P:G, 15dlu",
                                           "8dlu, P, 3dlu, P, 3dlu, P, 3dlu, P, 3dlu, P, 4dlu, "+
                                           "P, 5dlu, "+
                                           "P, 3dlu, P, 8dlu");
        PanelBuilder builder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();
        builder.addTitle(BTrek.getRBString("UASetUsrAcc"), cc.xy(2,2));
        builder.add(newAccRB, cc.xy(2,4));
        builder.add(editPasswdRB, cc.xy(2,6));
        builder.add(editGrpRB, cc.xy(2,8));
        builder.add(delAccRB, cc.xy(2,10));
        builder.addSeparator("", cc.xy(2,12));
        builder.addTitle(BTrek.getRBString("UASetUsrGrp"), cc.xy(2,14));
        builder.add(grpAccRB, cc.xy(2,16));

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(mainNextButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(mainCloseButton);
        buttonBuilder.getPanel().setBorder(new EmptyBorder(10,10,10,10));

        rightMainPanel.add(userSP, BorderLayout.NORTH);
        rightMainPanel.add(builder.getPanel(), BorderLayout.CENTER);
        rightMainPanel.add(buttonBuilder.getPanel(), BorderLayout.SOUTH);

        System.out.println("Sucessful created right main panel");

        // -------------- create right new user panel that display main selection option -----

        userNameTxt = new JTextField();
        userNameTxt.setDocument(new JTextFieldLimit(20));

        newPasswdTxt = new JPasswordField();
        newPasswdTxt.setDocument(new JTextFieldLimit(32));
        confirmedPasswdTxt = new JPasswordField();
        confirmedPasswdTxt.setDocument(new JTextFieldLimit(32));
        userGrpCB = new JComboBox();

        newAccBackButton = new JButton(BTrek.getRBString("BackButton"));
        newAccConfirmButton = new JButton(BTrek.getRBString("UACreateAccButton"));
        newAccCloseButton = new JButton(BTrek.getRBString("CloseButton"));
        newAccBackButton.addActionListener(this);
        newAccConfirmButton.addActionListener(this);
        newAccCloseButton.addActionListener(this);

        rightNewAccPanel = new JPanel(new BorderLayout());
        rightNewAccPanel.setPreferredSize(new Dimension(400,PANEL_HEIGHT));


        FormLayout newAccLayout = new FormLayout("15dlu, R:P, 4dlu, 100dlu, F:1dlu:G, 15dlu",
                                  "8dlu, P, 3dlu, P, 3dlu, P, 3dlu, P, 3dlu, P, 8dlu");
        PanelBuilder newAccBuilder = new PanelBuilder(newAccLayout);
        newAccBuilder.addSeparator(BTrek.getRBString("UANewUsrAcc"), cc.xywh(2,2,4,1));
        newAccBuilder.addLabel(BTrek.getRBString("UAUsrName"), cc.xy(2,4));
        newAccBuilder.add(userNameTxt, cc.xy(4,4));
        newAccBuilder.addLabel(BTrek.getRBString("UANewPasswd"), cc.xy(2,6));
        newAccBuilder.add(newPasswdTxt, cc.xy(4,6));
        newAccBuilder.addLabel(BTrek.getRBString("UANewPasswdConfrm"), cc.xy(2,8));
        newAccBuilder.add(confirmedPasswdTxt, cc.xy(4,8));
        newAccBuilder.addLabel(BTrek.getRBString("UAUsrGrp"), cc.xy(2,10));
        newAccBuilder.add(userGrpCB, cc.xy(4,10));

        ButtonBarBuilder newAccButtonBuilder = new ButtonBarBuilder();
        newAccButtonBuilder.addGlue();
        newAccButtonBuilder.addGridded(newAccBackButton);
        newAccButtonBuilder.addRelatedGap();
        newAccButtonBuilder.addFixed(newAccConfirmButton);
        newAccButtonBuilder.addUnrelatedGap();
        newAccButtonBuilder.addGridded(newAccCloseButton);

        newAccButtonBuilder.getPanel().setBorder(new EmptyBorder(10,10,10,10));

        rightNewAccPanel.add(newAccBuilder.getPanel(), BorderLayout.CENTER);
        rightNewAccPanel.add(newAccButtonBuilder.getPanel(), BorderLayout.SOUTH);

        System.out.println("Sucessful created right new user Account panel");


        // -------------- create right edit password panel that display main selection option -----

        editPasswdUserNameTxt = new JTextField();
        editPasswdNewPasswdTxt = new JPasswordField();
        editPasswdNewPasswdTxt.setDocument(new JTextFieldLimit(32));
        editPasswdConfirmedPasswdTxt = new JPasswordField();
        editPasswdConfirmedPasswdTxt.setDocument(new JTextFieldLimit(32));
        editPasswdUserNameTxt.setEditable(false);

        editPasswdBackButton = new JButton(BTrek.getRBString("BackButton"));
        editPasswdSaveButton = new JButton(BTrek.getRBString("UASaveNewPasswdButton"));
        editPasswdCloseButton = new JButton(BTrek.getRBString("CloseButton"));
        editPasswdBackButton.addActionListener(this);
        editPasswdSaveButton.addActionListener(this);
        editPasswdCloseButton.addActionListener(this);

        rightEditPasswdPanel = new JPanel(new BorderLayout());
        rightEditPasswdPanel.setPreferredSize(new Dimension(400,PANEL_HEIGHT));


        FormLayout editPasswdLayout = new FormLayout("15dlu, R:P, 4dlu, 100dlu, F:1dlu:G, 15dlu",
                                      "8dlu, P, 3dlu, P, 3dlu, P, 3dlu, P, 8dlu");
        PanelBuilder editPasswdBuilder = new PanelBuilder(editPasswdLayout);
        editPasswdBuilder.addSeparator(BTrek.getRBString("UAChgUsrPasswd"), cc.xywh(2,2,4,1));
        editPasswdBuilder.addLabel(BTrek.getRBString("UAUsrName"), cc.xy(2,4));
        editPasswdBuilder.add(editPasswdUserNameTxt, cc.xy(4,4));
        editPasswdBuilder.addLabel(BTrek.getRBString("UANewPasswd"), cc.xy(2,6));
        editPasswdBuilder.add(editPasswdNewPasswdTxt, cc.xy(4,6));
        editPasswdBuilder.addLabel(BTrek.getRBString("UANewPasswdConfrm"), cc.xy(2,8));
        editPasswdBuilder.add(editPasswdConfirmedPasswdTxt, cc.xy(4,8));

        ButtonBarBuilder editPasswdButtonBuilder = new ButtonBarBuilder();
        editPasswdButtonBuilder.addGlue();
        editPasswdButtonBuilder.addGridded(editPasswdBackButton);
        editPasswdButtonBuilder.addRelatedGap();
        editPasswdButtonBuilder.addFixed(editPasswdSaveButton);
        editPasswdButtonBuilder.addUnrelatedGap();
        editPasswdButtonBuilder.addGridded(editPasswdCloseButton);

        editPasswdButtonBuilder.getPanel().setBorder(new EmptyBorder(10,10,10,10));

        rightEditPasswdPanel.add(editPasswdBuilder.getPanel(), BorderLayout.CENTER);
        rightEditPasswdPanel.add(editPasswdButtonBuilder.getPanel(), BorderLayout.SOUTH);

        System.out.println("Sucessful created right edit Passwd panel");

        // -------------- create right edit grp panel that display main selection option -----

        editGrpUserNameTxt = new JTextField();
        editGrpUserGrpCB = new JComboBox();
        editGrpUserNameTxt.setEditable(false);

        editGrpBackButton = new JButton(BTrek.getRBString("BackButton"));
        editGrpSaveButton = new JButton(BTrek.getRBString("UASaveNewGrpButton"));
        editGrpCloseButton = new JButton(BTrek.getRBString("CloseButton"));
        editGrpBackButton.addActionListener(this);
        editGrpSaveButton.addActionListener(this);
        editGrpCloseButton.addActionListener(this);

        rightEditGrpPanel = new JPanel(new BorderLayout());
        rightEditGrpPanel.setPreferredSize(new Dimension(400,PANEL_HEIGHT));


        FormLayout editGrpLayout = new FormLayout("15dlu, P, 4dlu, 100dlu, F:1dlu:G, 15dlu",
                                   "8dlu, P, 3dlu, P, 3dlu, P, 8dlu");
        PanelBuilder editGrpBuilder = new PanelBuilder(editGrpLayout);
        editGrpBuilder.addSeparator(BTrek.getRBString("UAChgUsrPasswd"), cc.xywh(2,2,4,1));
        editGrpBuilder.addLabel(BTrek.getRBString("UAUsrName"), cc.xy(2,4));
        editGrpBuilder.add(editGrpUserNameTxt, cc.xy(4,4));
        editGrpBuilder.addLabel(BTrek.getRBString("UAUsrGrp"), cc.xy(2,6));
        editGrpBuilder.add(editGrpUserGrpCB, cc.xy(4,6));

        ButtonBarBuilder editGrpButtonBuilder = new ButtonBarBuilder();
        editGrpButtonBuilder.addGlue();
        editGrpButtonBuilder.addGridded(editGrpBackButton);
        editGrpButtonBuilder.addRelatedGap();
        editGrpButtonBuilder.addFixed(editGrpSaveButton);
        editGrpButtonBuilder.addUnrelatedGap();
        editGrpButtonBuilder.addGridded(editGrpCloseButton);

        editGrpButtonBuilder.getPanel().setBorder(new EmptyBorder(10,10,10,10));

        rightEditGrpPanel.add(editGrpBuilder.getPanel(), BorderLayout.CENTER);
        rightEditGrpPanel.add(editGrpButtonBuilder.getPanel(), BorderLayout.SOUTH);

        System.out.println("Sucessful created right edit Passwd panel");



        // ---------------- creating left right panel for User Group setup

        userAccChkB = new JCheckBox(BTrek.getRBString("UAGUsrSetup"));
        globalChkB = new JCheckBox(BTrek.getRBString("UAGGlobalSetup"));
        wkShiftChkB = new JCheckBox(BTrek.getRBString("UAGWkShift"));
        dbBkUpRstChkB = new JCheckBox(BTrek.getRBString("UAGDBBkupRst"));
        databaseChkB = new JCheckBox(BTrek.getRBString("UAGDB"));
        mainDataChkB = new JCheckBox(BTrek.getRBString("UAGMainDB"));
        empChkB = new JCheckBox(BTrek.getRBString("UAGEmpDB"));
        offDayChkB = new JCheckBox(BTrek.getRBString("UAGOffDayDB"));
        payCatChkB = new JCheckBox(BTrek.getRBString("UAGPayCatDB"));
        cuttingRmChkB = new JCheckBox(BTrek.getRBString("UAGCutRm"));
        prodChkB = new JCheckBox(BTrek.getRBString("UAGProd"));
        prodMangChkB = new JCheckBox(BTrek.getRBString("UAGCoreProdMod"));
        prodSkillChkB = new JCheckBox(BTrek.getRBString("UAGEmpSkill"));
        prodEditChkB = new JCheckBox(BTrek.getRBString("UAGEditProd"));
        QCChkB = new JCheckBox(BTrek.getRBString("UAGQC"));
        payrollChkB = new JCheckBox(BTrek.getRBString("UAGPayroll"));
        toolChkB = new JCheckBox(BTrek.getRBString("UAGUtilTools"));
        changeBundleChkB = new JCheckBox(BTrek.getRBString("UAGChgTag"));

        userAccChkB.setOpaque(false);
        globalChkB.setOpaque(false);
        wkShiftChkB.setOpaque(false);
        dbBkUpRstChkB.setOpaque(false);
        databaseChkB.setOpaque(false);
        mainDataChkB.setOpaque(false);
        empChkB.setOpaque(false);
        offDayChkB.setOpaque(false);
        payCatChkB.setOpaque(false);
        cuttingRmChkB.setOpaque(false);
        prodChkB.setOpaque(false);
        prodMangChkB.setOpaque(false);
        prodSkillChkB.setOpaque(false);
        prodEditChkB.setOpaque(false);
        QCChkB.setOpaque(false);
        payrollChkB.setOpaque(false);
        toolChkB.setOpaque(false);
        changeBundleChkB.setOpaque(false);

        databaseChkB.addActionListener(this);
        mainDataChkB.addActionListener(this);
        empChkB.addActionListener(this);
        offDayChkB.addActionListener(this);
        payCatChkB.addActionListener(this);

        prodChkB.addActionListener(this);
        prodMangChkB.addActionListener(this);
        prodSkillChkB.addActionListener(this);
        prodEditChkB.addActionListener(this);

        toolChkB.addActionListener(this);
        changeBundleChkB.addActionListener(this);


        userGrpIDTxt = new JTextField();
        userGrpIDTxt.setDocument(new JTextFieldLimit(20));
        userGrpDescTxt = new JTextField();
        userGrpDescTxt.setDocument(new JTextFieldLimit(100));

        grpTable = new JTable();
        grpTable.getSelectionModel().addListSelectionListener(this);

        grpSP = new JScrollPane(grpTable);
        grpSP.setPreferredSize(new Dimension(400,200));
        grpSP.setBorder(new EmptyBorder(0,0,0,0));
        grpSP.getViewport().setBackground(Color.WHITE);

        grpSetupNewButton = new JButton(BTrek.getRBString("NewButton"));
        grpSetupEditButton = new JButton(BTrek.getRBString("EditButton"));
        grpSetupDelButton = new JButton(BTrek.getRBString("DelButton"));
        grpSetupSaveButton = new JButton(BTrek.getRBString("SaveButton"));
        grpSetupCancelButton = new JButton(BTrek.getRBString("CancelButton"));
        grpSetupBackButton = new JButton(BTrek.getRBString("BackButton"));
        grpSetupCloseButton = new JButton(BTrek.getRBString("CloseButton"));

        grpSetupNewButton.addActionListener(this);
        grpSetupEditButton.addActionListener(this);
        grpSetupDelButton.addActionListener(this);
        grpSetupSaveButton.addActionListener(this);
        grpSetupCancelButton.addActionListener(this);
        grpSetupBackButton.addActionListener(this);
        grpSetupCloseButton.addActionListener(this);

        SMCUtility.CheckTextFieldForComma(userGrpIDTxt);
        SMCUtility.CheckTextFieldForComma(userGrpDescTxt);
        SMCUtility.CheckTextFieldForComma(userNameTxt);
        // ----- build left panel ----------

        leftGrpSetupPanel = new JPanel(new BorderLayout()){
                                public void paintComponent(Graphics g){
                                    Graphics2D g2 = (Graphics2D)g;
                                    int width = getWidth();
                                    int height = getHeight();

                                    Paint gradientBG = new GradientPaint(0, 0, Color.WHITE,
                                                                         width, height, new Color(220,215,200));
                                    g2.setPaint(gradientBG);
                                    g2.fillRect(0, 0, width, height);
                                    super.paintComponent(g);
                                }
                            };
        leftGrpSetupPanel.setOpaque(false);  // we promise to paint the entire background
        leftGrpSetupPanel.setPreferredSize(new Dimension(250,PANEL_HEIGHT));

        FormLayout leftLayout = new FormLayout("10dlu, 10dlu, P, 10dlu",
                                               "5dlu, P, 2dlu, "+ //title
                                               "P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, "+ //main setup
                                               "P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, "+ //database
                                               "P, 0dlu,  "+ //cutting room
                                               "P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, "+ //production
                                               "P, 0dlu, P, 0dlu "+ //QC and payroll
                                               "P, 0dlu, P, 5dlu");  //tool and related GUI (ie. change Bundle Tag)


        PanelBuilder leftBuilder = new PanelBuilder(leftLayout);
        leftBuilder.addTitle(BTrek.getRBString("UAGAccPrvlg"), cc.xywh(2,2,2,1));

        leftBuilder.add(userAccChkB, cc.xywh(2,4,2,1));
        leftBuilder.add(globalChkB, cc.xywh(2,6,2,1));
        leftBuilder.add(wkShiftChkB, cc.xywh(2,8,2,1));
        leftBuilder.add(dbBkUpRstChkB, cc.xywh(2,10,2,1));

        leftBuilder.add(databaseChkB, cc.xywh(2,12,2,1));
        leftBuilder.add(mainDataChkB, cc.xy(3,14));
        leftBuilder.add(empChkB, cc.xy(3,16));
        leftBuilder.add(offDayChkB, cc.xy(3,18));
        leftBuilder.add(payCatChkB, cc.xy(3,20));

        leftBuilder.add(cuttingRmChkB, cc.xywh(2,22,2,1));

        leftBuilder.add(prodChkB, cc.xywh(2,24,2,1));
        leftBuilder.add(prodMangChkB, cc.xy(3,26));
        leftBuilder.add(prodSkillChkB, cc.xy(3,28));
        leftBuilder.add(prodEditChkB, cc.xy(3,30));

        leftBuilder.add(QCChkB, cc.xywh(2,32,2,1));

        leftBuilder.add(payrollChkB, cc.xywh(2,34,2,1));

        leftBuilder.add(toolChkB, cc.xywh(2,36,2,1));
        leftBuilder.add(changeBundleChkB, cc.xy(3,38));

        leftBuilder.getPanel().setOpaque(false);  // we promise to paint the entire background

        leftGrpSetupPanel.add(leftBuilder.getPanel(), BorderLayout.CENTER);
        ImageIcon logoImageIcon2 = new ImageIcon("images/logo/MRTlogo.png");
        JLabel logoImage2 = new JLabel(logoImageIcon2);
        leftGrpSetupPanel.add(logoImage2, BorderLayout.SOUTH);

        // ----------- build right panel ------------

        rightGrpSetupPanel = new JPanel(new BorderLayout());

        ButtonBarBuilder editBar = new ButtonBarBuilder();
        editBar.addGridded(grpSetupNewButton);
        editBar.addRelatedGap();
        editBar.addGridded(grpSetupEditButton);
        editBar.addRelatedGap();
        editBar.addGridded(grpSetupDelButton);
        editBar.addUnrelatedGap();
        editBar.addUnrelatedGap();
        editBar.addUnrelatedGap();
        editBar.addGlue();
        editBar.addGridded(grpSetupSaveButton);
        editBar.addRelatedGap();
        editBar.addGridded(grpSetupCancelButton);
        editBar.getPanel().setBorder(new EmptyBorder(10,15,10,15));

        ButtonBarBuilder bottomBar = new ButtonBarBuilder();
        bottomBar.addGlue();
        bottomBar.addGridded(grpSetupBackButton);
        bottomBar.addUnrelatedGap();
        bottomBar.addGridded(grpSetupCloseButton);
        bottomBar.getPanel().setBorder(new EmptyBorder(10,10,10,10));


        FormLayout rightLayout = new FormLayout("10dlu, R:P, 4dlu, 100dlu, 1dlu:G, 10dlu",
                                                "8dlu, P, 3dlu, P, 3dlu, P, 3dlu:G, P, 1dlu, "+
                                                //title, grp details and separator
                                                "P, 1dlu, P, 1dlu, P"); //2 button Bar and separator

        PanelBuilder rightBuilder = new PanelBuilder(rightLayout);
        rightBuilder.addTitle(BTrek.getRBString("UAGDetails"), cc.xywh(2,2,4,1));

        rightBuilder.addLabel(BTrek.getRBString("UAUsrGrp"), cc.xy(2,4));
        rightBuilder.add(userGrpIDTxt, cc.xy(4,4));

        rightBuilder.addLabel(BTrek.getRBString("UAGDesc"), cc.xy(2,6));
        rightBuilder.add(userGrpDescTxt, cc.xywh(4,6,2,1));

        rightBuilder.addSeparator("", cc.xywh(2,8,4,1));
        rightBuilder.add(editBar.getPanel(), cc.xywh(1,10,6,1));
        rightBuilder.addSeparator("", cc.xywh(2,12,4,1));
        rightBuilder.add(bottomBar.getPanel(), cc.xywh(1,14,6,1));

        rightGrpSetupPanel.add(grpSP, BorderLayout.NORTH);
        rightGrpSetupPanel.add(rightBuilder.getPanel(), BorderLayout.CENTER);


        //add default main page -- to get the right panel size -----------------------
        contentPane.add(leftMainPanel, BorderLayout.WEST);
        contentPane.add(rightMainPanel, BorderLayout.CENTER);

    }

    private void displayUserTable(){
        try{
            Vector data = BTrek.getDB().preQueryToVector(psUserQuery);

            MyTableModel curTM = new MyTableModel(data, userColName);
            TableSorter sorter = new TableSorter(curTM);
            userTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(userTable);

        } catch (Exception ex){
            JOptionPane.showMessageDialog(userAccFrame, "UserAccount: displayUserTable()\n"+ex, BTrek.getRBString("Message"), 1);
        }

        TableColumn column = null;
        int [] widthSize = {200,300};
        for(int i=0; i < widthSize.length; i++){
            column = userTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }

    }

    private void displayGroupTable(){
        try{
            MyTableModel curTM = new MyTableModel(userGrpDataVec, grpColName);
            TableSorter sorter = new TableSorter(curTM);
            grpTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(grpTable);

        } catch (Exception ex){
            JOptionPane.showMessageDialog(userAccFrame, "UserAccount: displayGroupTable()\n"+ex, BTrek.getRBString("Message"), 1);
        }

        TableColumn column = null;
        int [] widthSize = {200,400};
        for(int i=0; i < widthSize.length; i++){
            column = grpTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
        cancelGrpAction();
    }


    private void refreshUserGrpCB(){
        Vector userGrpVec = new Vector();

        //retrive from database
        try{
            userGrpDataVec = BTrek.getDB().preQueryToVector(psUserGrpQuery);

            //for dummy
            for(int i=0; i < userGrpDataVec.size(); i++){
                userGrpVec.add(((Vector)userGrpDataVec.elementAt(i)).elementAt(0).toString());
            }

            DefaultComboBoxModel userGrpModel = new DefaultComboBoxModel(userGrpVec);
            userGrpCB.setModel(userGrpModel);
            editGrpUserGrpCB.setModel(userGrpModel);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(userAccFrame, "UserAccount: refreshUserGrpCB()\n"+ex, BTrek.getRBString("Message"), 1);
        }

    }

    private void displayAccessSelection(){
        try{
            String grpIDValue = userGrpIDTxt.getText();
            Vector grpDetailVec = null;
            //System.out.println("GrpDetail Vec:\n" + grpDetailVec + "\n");
            if(!grpIDValue.equals("")){
                psGrpDetailQuery.setString(1, grpIDValue);
                grpDetailVec = BTrek.getDB().preQueryToVector(psGrpDetailQuery);
            }

            if(grpDetailVec == null){ //if empty GrpID, clear all check Box
                userAccChkB.setSelected(false);
                globalChkB.setSelected(false);
                wkShiftChkB.setSelected(false);
                dbBkUpRstChkB.setSelected(false);
                databaseChkB.setSelected(false);
                mainDataChkB.setSelected(false);
                empChkB.setSelected(false);
                offDayChkB.setSelected(false);
                payCatChkB.setSelected(false);
                cuttingRmChkB.setSelected(false);
                prodChkB.setSelected(false);
                prodMangChkB.setSelected(false);
                prodSkillChkB.setSelected(false);
                prodEditChkB.setSelected(false);
                QCChkB.setSelected(false);
                payrollChkB.setSelected(false);
                toolChkB.setSelected(false);
                changeBundleChkB.setSelected(false);
            }
            else{
                Vector detailVec = (Vector)grpDetailVec.elementAt(0);
                //System.out.println("Return Vec:\n" + detailVec);

                userAccChkB.setSelected( (detailVec.elementAt(0).toString().trim().equals("Y")) ? true: false);
                globalChkB.setSelected( (detailVec.elementAt(1).toString().trim().equals("Y")) ? true: false);
                wkShiftChkB.setSelected( (detailVec.elementAt(2).toString().trim().equals("Y")) ? true: false);
                databaseChkB.setSelected( (detailVec.elementAt(3).toString().trim().equals("Y")) ? true: false);
                mainDataChkB.setSelected( (detailVec.elementAt(4).toString().trim().equals("Y")) ? true: false);
                empChkB.setSelected( (detailVec.elementAt(5).toString().trim().equals("Y")) ? true: false);
                offDayChkB.setSelected( (detailVec.elementAt(6).toString().trim().equals("Y")) ? true: false);
                payCatChkB.setSelected( (detailVec.elementAt(7).toString().trim().equals("Y")) ? true: false);

                cuttingRmChkB.setSelected( (detailVec.elementAt(8).toString().trim().equals("Y")) ? true: false);
                prodMangChkB.setSelected( (detailVec.elementAt(9).toString().trim().equals("Y")) ? true: false);
                prodSkillChkB.setSelected( (detailVec.elementAt(10).toString().trim().equals("Y")) ? true: false);
                prodEditChkB.setSelected( (detailVec.elementAt(11).toString().trim().equals("Y")) ? true: false);
                QCChkB.setSelected( (detailVec.elementAt(12).toString().trim().equals("Y")) ? true: false);
                payrollChkB.setSelected( (detailVec.elementAt(13).toString().trim().equals("Y")) ? true: false);
                toolChkB.setSelected( (detailVec.elementAt(14).toString().trim().equals("Y")) ? true: false);
                changeBundleChkB.setSelected( (detailVec.elementAt(15).toString().trim().equals("Y")) ? true: false);
                dbBkUpRstChkB.setSelected( (detailVec.elementAt(16).toString().trim().equals("Y")) ? true: false);

                if(prodMangChkB.isSelected() ||
                        prodSkillChkB.isSelected() ||
                        prodEditChkB.isSelected()){
                    prodChkB.setSelected(true);
                }
                else{
                    prodChkB.setSelected(false);
                }
            }

        } catch (Exception ex){
            JOptionPane.showMessageDialog(userAccFrame, "UserAccount: displayAccessSelection()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }


    /***
     * check for actionlistener
     ******/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();

        if((source == mainCloseButton) ||
                (source == newAccCloseButton) ||
                (source == editPasswdCloseButton) ||
                (source == editGrpCloseButton) ||
                (source == grpSetupCloseButton)){
            userAccFrame.setVisible(false);
        }
        else if(source == mainNextButton){

            //check what is the option
            if(newAccRB.isSelected()){
                //System.out.println("Adding new AccRB");
                userNameTxt.setText("");
                newPasswdTxt.setText("");
                confirmedPasswdTxt.setText("");

                if(userGrpCB.getItemCount() > 0){
                    userGrpCB.setSelectedIndex(-1);
                }

                contentPane.remove(rightMainPanel);
                contentPane.add(rightNewAccPanel, BorderLayout.CENTER);
                contentPane.updateUI();
            }
            else if(editPasswdRB.isSelected()){

                //check if select the username to change
                int selectedRow = userTable.getSelectedRow();
                if(selectedRow < 0){
                    JOptionPane.showMessageDialog(userAccFrame, BTrek.getRBString("UAErrSelAccMsg"), BTrek.getRBString("Message"), 1);
                }
                else{
                    editPasswdUserNameTxt.setText(userTable.getValueAt(selectedRow, 0).toString());
                    editPasswdNewPasswdTxt.setText("");
                    editPasswdConfirmedPasswdTxt.setText("");

                    contentPane.remove(rightMainPanel);
                    contentPane.add(rightEditPasswdPanel, BorderLayout.CENTER);
                    contentPane.updateUI();

                }

            }
            else if(editGrpRB.isSelected()){
                //check if select the username to change
                int selectedRow = userTable.getSelectedRow();
                if(selectedRow < 0){
                    JOptionPane.showMessageDialog(userAccFrame, BTrek.getRBString("UAErrSelAccMsg"), BTrek.getRBString("Message"), 1);
                }
                else{
                    editGrpUserNameTxt.setText(userTable.getValueAt(selectedRow, 0).toString());
                    editGrpUserGrpCB.setSelectedItem(userTable.getValueAt(selectedRow,1).toString());

                    contentPane.remove(rightMainPanel);
                    contentPane.add(rightEditGrpPanel, BorderLayout.CENTER);
                    contentPane.updateUI();

                }

            }
            else if(delAccRB.isSelected()){
                //check if select the username to change
                int selectedRow = userTable.getSelectedRow();
                if(selectedRow < 0){
                    JOptionPane.showMessageDialog(userAccFrame, BTrek.getRBString("UAErrSelAccMsg"), BTrek.getRBString("Message"), 1);
                }
                else {
                    //check if the user is sure to delete the user account

                    String userNameValue = userTable.getValueAt(selectedRow,0).toString();
                    String grpIDValue = userTable.getValueAt(selectedRow,1).toString();

                    String confirmTxt = BTrek.getRBString("UADelAccCfmMsg")+"\n"+
                                        BTrek.getRBString("UAColUsrName")+": " + userNameValue +"\n"+
                                        BTrek.getRBString("UAColGrpID")+": " + grpIDValue;

                    String confirmTitle = BTrek.getRBString("DelConfirmTitle");

                    int optionType = JOptionPane.YES_NO_OPTION;
                    int msgType = JOptionPane.WARNING_MESSAGE;

                    int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt,
                                        confirmTitle,
                                        optionType,
                                        msgType);
                    if(selectedValue == 0){

                        try{
                            psDelUserQuery.setString(1, userNameValue);
                            BTrek.getDB().preQueryToUpdateDB(psDelUserQuery);
                        } catch (SQLException sqle){
                            //JOptionPane.showMessageDialog(userAccFrame,"UserAccount: delete user account:\n" + sqle);
                            try{
                                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                            } catch (Exception ex){
                                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                            }

                        } catch (Exception ex2){
                            JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
                        }
                        displayUserTable();
                    }
                }
            }
            else if(grpAccRB.isSelected()){
                contentPane.remove(leftMainPanel);
                contentPane.remove(rightMainPanel);
                contentPane.add(leftGrpSetupPanel, BorderLayout.WEST);
                contentPane.add(rightGrpSetupPanel, BorderLayout.CENTER);
                displayGroupTable();
                userAccFrame.pack();
                contentPane.updateUI();

            }
        }
        else if(source == newAccBackButton){
            contentPane.remove(rightNewAccPanel);
            contentPane.add(rightMainPanel, BorderLayout.CENTER);
            contentPane.updateUI();
        }
        else if(source == editPasswdBackButton){
            contentPane.remove(rightEditPasswdPanel);
            contentPane.add(rightMainPanel, BorderLayout.CENTER);
            contentPane.updateUI();
        }
        else if(source == editGrpBackButton){
            contentPane.remove(rightEditGrpPanel);
            contentPane.add(rightMainPanel, BorderLayout.CENTER);
            contentPane.updateUI();
        }
        else if(source == grpSetupBackButton){
            contentPane.remove(leftGrpSetupPanel);
            contentPane.remove(rightGrpSetupPanel);
            contentPane.add(leftMainPanel, BorderLayout.WEST);
            contentPane.add(rightMainPanel, BorderLayout.CENTER);
            userAccFrame.pack();
            contentPane.updateUI();
        }


        else if(source == newAccConfirmButton){
            //check if the userName has been used
            String userNameValue = userNameTxt.getText().trim();
            String rawPasswdValue = new String(newPasswdTxt.getPassword());
            String rawPasswd2Value = new String(confirmedPasswdTxt.getPassword());
            int selGrpIndex =  userGrpCB.getSelectedIndex();

            //check for valid input

            //check if the userName has been used
            boolean sameUserNameFlag = false;
            for(int i=0; i < userTable.getRowCount(); i++){
                if(userNameValue.equals(userTable.getValueAt(i, 0).toString())){
                    sameUserNameFlag = true;
                    break;
                }
            }

            if(sameUserNameFlag){
                JOptionPane.showMessageDialog(userAccFrame,BTrek.getRBString("UAUsrUsedMsg"), BTrek.getRBString("Message"), 1);
            }
            else if(!rawPasswdValue.equals(rawPasswd2Value)){
                JOptionPane.showMessageDialog(userAccFrame,
                                              BTrek.getRBString("UAPasswdUsedMsg"), BTrek.getRBString("Message"), 1);
                newPasswdTxt.setText("");
                confirmedPasswdTxt.setText("");
                newPasswdTxt.requestFocus();
            }
            else if(selGrpIndex < 0){
                JOptionPane.showMessageDialog(userAccFrame,
                                              BTrek.getRBString("UASelUsrGrpMsg"), BTrek.getRBString("Message"), 1);
            }
            else{
                try{
                    String encodedPasswdValue = MD5Password.getEncodedPassword(rawPasswdValue);
                    String grpIDValue = userGrpCB.getSelectedItem().toString();
                   
                    psInsNewUserQuery.setString(1,userNameValue);
                    psInsNewUserQuery.setString(2,encodedPasswdValue);
                    psInsNewUserQuery.setString(3,grpIDValue);

                    BTrek.getDB().preQueryToUpdateDB(psInsNewUserQuery);
                } catch (SQLException sqle){
                    //JOptionPane.showMessageDialog(userAccFrame,
                    //			  "UserAccount: Insert New User Account: SQL error!\n"+
                    //			  sqle);
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }

                } catch (Exception ex){
                    JOptionPane.showMessageDialog(userAccFrame,
                                                  "UserAccount: Insert New User Account: Passwd encoded error!\n"+
                                                  ex, BTrek.getRBString("Message"), 1);
                }

                //go back to the main page
                displayUserTable();
                contentPane.remove(rightNewAccPanel);
                contentPane.add(rightMainPanel, BorderLayout.CENTER);
                contentPane.updateUI();
            }

        }

        else if(source == editPasswdSaveButton){
            //check if the userName has been used
            String userNameValue = editPasswdUserNameTxt.getText().trim();
            String rawPasswdValue = new String(editPasswdNewPasswdTxt.getPassword());
            String rawPasswd2Value = new String(editPasswdConfirmedPasswdTxt.getPassword());

            //check for valid input
            if(!rawPasswdValue.equals(rawPasswd2Value)){
                JOptionPane.showMessageDialog(userAccFrame,
                                              BTrek.getRBString("UAPasswdNotMatchMsg"), BTrek.getRBString("Message"), 1);
                editPasswdNewPasswdTxt.setText("");
                editPasswdConfirmedPasswdTxt.setText("");
                editPasswdNewPasswdTxt.requestFocus();
            }
            else{
                try{
                    String encodedPasswdValue = MD5Password.getEncodedPassword(rawPasswdValue);
                     System.out.println("encodedPasswdValue: "+(encodedPasswdValue));
                    psUpdPasswdQuery.setString(1,encodedPasswdValue);
                    psUpdPasswdQuery.setString(2,userNameValue);

                    BTrek.getDB().preQueryToUpdateDB(psUpdPasswdQuery);
                } catch (SQLException sqle){
                    //JOptionPane.showMessageDialog(userAccFrame,
                    //			  "UserAccount: Update password: SQL error!\n"+
                    //			  sqle);
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }

                } catch (Exception ex){
                    JOptionPane.showMessageDialog(userAccFrame,
                                                  "UserAccount: Update password: Passwd encoded error!\n"+
                                                  ex, BTrek.getRBString("Message"), 1);
                }

                //go back to the main page
                displayUserTable();
                contentPane.remove(rightEditPasswdPanel);
                contentPane.add(rightMainPanel, BorderLayout.CENTER);
                contentPane.updateUI();
            }
        }

        else if(source == editGrpSaveButton){
            //check if the userName has been used
            String userNameValue = editGrpUserNameTxt.getText().trim();
            int selGrpIndex =  editGrpUserGrpCB.getSelectedIndex();

            //check for valid input
            if(selGrpIndex < 0){
                JOptionPane.showMessageDialog(userAccFrame,
                                              BTrek.getRBString("UASelUsrGrpMsg"), BTrek.getRBString("Message"), 1);
            }
            else{
                try{
                    String grpIDValue = editGrpUserGrpCB.getSelectedItem().toString();

                    psUpdUserGrpQuery.setString(1,grpIDValue);
                    psUpdUserGrpQuery.setString(2,userNameValue);
                    BTrek.getDB().preQueryToUpdateDB(psUpdUserGrpQuery);

                } catch (SQLException sqle){
                    //JOptionPane.showMessageDialog(userAccFrame,
                    //			  "UserAccount: Insert New User Account: SQL error!\n"+
                    //			  sqle);
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }

                } catch (Exception ex2){

                    JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
                }

                //go back to the main page
                displayUserTable();
                contentPane.remove(rightEditGrpPanel);
                contentPane.add(rightMainPanel, BorderLayout.CENTER);
                contentPane.updateUI();
            }

        }

        else if(source == databaseChkB){
            mainDataChkB.setSelected(databaseChkB.isSelected());
            empChkB.setSelected(databaseChkB.isSelected());
            offDayChkB.setSelected(databaseChkB.isSelected());
            payCatChkB.setSelected(databaseChkB.isSelected());
        }
        else if(source == mainDataChkB){
            if(mainDataChkB.isSelected()){
                databaseChkB.setSelected(true);
            }
            else{
                if(!empChkB.isSelected() &&
                        !offDayChkB.isSelected() &&
                        !payCatChkB.isSelected()){
                    databaseChkB.setSelected(false);
                }
            }
        }
        else if(source == empChkB){
            if(empChkB.isSelected()){
                databaseChkB.setSelected(true);
            }
            else{
                if(!mainDataChkB.isSelected() &&
                        !offDayChkB.isSelected() &&
                        !payCatChkB.isSelected()){
                    databaseChkB.setSelected(false);
                }
            }

        }
        else if(source == offDayChkB){
            if(offDayChkB.isSelected()){
                databaseChkB.setSelected(true);
            }
            else{
                if(!mainDataChkB.isSelected() &&
                        !empChkB.isSelected() &&
                        !payCatChkB.isSelected()){
                    databaseChkB.setSelected(false);
                }
            }

        }
        else if(source == payCatChkB){
            if(payCatChkB.isSelected()){
                databaseChkB.setSelected(true);
            }
            else{
                if(!mainDataChkB.isSelected() &&
                        !empChkB.isSelected() &&
                        !offDayChkB.isSelected()){
                    databaseChkB.setSelected(false);
                }
            }
        }


        else if(source == prodChkB){
            prodMangChkB.setSelected(prodChkB.isSelected());
            prodSkillChkB.setSelected(prodChkB.isSelected());
            prodEditChkB.setSelected(prodChkB.isSelected());
        }
        else if(source == prodMangChkB){
            if(prodMangChkB.isSelected()){
                prodChkB.setSelected(true);
            }
            else{
                if(!prodSkillChkB.isSelected() &&
                        !prodEditChkB.isSelected()){
                    prodChkB.setSelected(false);
                }
            }
        }
        else if(source == prodSkillChkB){
            if(prodSkillChkB.isSelected()){
                prodChkB.setSelected(true);
            }
            else{
                if(!prodMangChkB.isSelected() &&
                        !prodEditChkB.isSelected()){
                    prodChkB.setSelected(false);
                }
            }
        }
        else if(source == prodEditChkB){
            if(prodEditChkB.isSelected()){
                prodChkB.setSelected(true);
            }
            else{
                if(!prodMangChkB.isSelected() &&
                        !prodSkillChkB.isSelected()){
                    prodChkB.setSelected(false);
                }
            }
        }

        else if(source == toolChkB){
            changeBundleChkB.setSelected(toolChkB.isSelected());
        }
        else if(source == changeBundleChkB){
            toolChkB.setSelected(changeBundleChkB.isSelected());
        }

        else if(source == grpSetupNewButton){
            newGrpAction();
        }
        else if(source == grpSetupEditButton){
            editGrpAction();
        }
        else if(source == grpSetupDelButton){
            delGrpAction();
        }
        else if(source == grpSetupSaveButton){
            saveGrpAction();
        }
        else if(source == grpSetupCancelButton){
            cancelGrpAction();
        }

    }

    private void newGrpAction(){
        grpSetupNewButton.setEnabled(true);
        grpSetupEditButton.setEnabled(false);
        grpSetupDelButton.setEnabled(false);
        grpSetupSaveButton.setEnabled(true);
        grpSetupCancelButton.setEnabled(true);

        grpTable.clearSelection();

        userGrpIDTxt.setEditable(true);
        userGrpDescTxt.setEditable(true);
        //enabledChkBox(true);
    }
    private void editGrpAction(){
        //check if there is a selection before enable selection
        if(userGrpIDTxt.getText().equals("")){
            JOptionPane.showMessageDialog(userAccFrame,BTrek.getRBString("UASelUsrGrpMsg"), BTrek.getRBString("Message"), 1);
        }
        else{
            grpSetupNewButton.setEnabled(false);
            grpSetupEditButton.setEnabled(true);
            grpSetupDelButton.setEnabled(false);
            grpSetupSaveButton.setEnabled(true);
            grpSetupCancelButton.setEnabled(true);

            userGrpIDTxt.setEditable(false);
            userGrpDescTxt.setEditable(true);
            //enabledChkBox(true);
        }
    }
    private void delGrpAction(){
        //confirm if there is selection, if so, display confirm panel before deleting the user group

        if(userGrpIDTxt.getText().equals("")){
            JOptionPane.showMessageDialog(userAccFrame, BTrek.getRBString("UASelUsrGrpMsg"), BTrek.getRBString("Message"), 1);
        }
        else{

            String confirmTxt = BTrek.getRBString("UADelGrpCfmMsg")+
                                userGrpIDTxt.getText()+"?";
            String confirmTitle = BTrek.getRBString("DelConfirmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;

            int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                                optionType, msgType);

            //confirm delete
            if(selectedValue == 0){
                //check if there are user belonging to this group, if so, cannot delete
                displayUserTable(); //refresh table from database
                boolean userFound = false;
                for(int i=0; i < userTable.getRowCount(); i++){
                    if(userTable.getValueAt(i,1).toString().equals(userGrpIDTxt.getText())){
                        userFound = true;
                        break;
                    }
                }
                if(userFound){
                    JOptionPane.showMessageDialog(userAccFrame, BTrek.getRBString("UANoDelGrpMsg") +
                                                  userGrpIDTxt.getText(), BTrek.getRBString("Message"), 1);

                }
                else{
                    try{
                        psDelGrpQuery.setString(1, userGrpIDTxt.getText());
                        BTrek.getDB().preQueryToUpdateDB(psDelGrpQuery);

                        //fresh the group table and comboBox
                        refreshUserGrpCB();
                        displayGroupTable();

                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(userAccFrame,"UserAccount: deleteGrpAction()\n"+ex, BTrek.getRBString("Message"), 1);
                    }
                }
            }
        }
    }
    private void saveGrpAction(){
        try{
            //check if it is new or edit mode
            if(grpSetupNewButton.isEnabled()){ //insert if it is new
                psInsGrpQuery.setString(1,userGrpIDTxt.getText());
                psInsGrpQuery.setString(2,userGrpDescTxt.getText());
                psInsGrpQuery.setString(3,((userAccChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(4,((globalChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(5,((wkShiftChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(6,((databaseChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(7,((mainDataChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(8,((empChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(9,((offDayChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(10,((payCatChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(11,((cuttingRmChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(12,((prodMangChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(13,((prodSkillChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(14,((prodEditChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(15,((QCChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(16,((payrollChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(17,((toolChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(18,((changeBundleChkB.isSelected())? "Y": "N"));
                psInsGrpQuery.setString(19,((dbBkUpRstChkB.isSelected())? "Y": "N"));

                BTrek.getDB().preQueryToUpdateDB(psInsGrpQuery);
            }
            else{ //update if it is edit
                psUpdGrpQuery.setString(1,userGrpDescTxt.getText());
                psUpdGrpQuery.setString(2,((userAccChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(3,((globalChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(4,((wkShiftChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(5,((databaseChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(6,((mainDataChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(7,((empChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(8,((offDayChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(9,((payCatChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(10,((cuttingRmChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(11,((prodMangChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(12,((prodSkillChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(13,((prodEditChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(14,((QCChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(15,((payrollChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(16,((toolChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(17,((changeBundleChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(18,((dbBkUpRstChkB.isSelected())? "Y": "N"));
                psUpdGrpQuery.setString(19,userGrpIDTxt.getText());

                BTrek.getDB().preQueryToUpdateDB(psUpdGrpQuery);
            }

            grpSetupNewButton.setEnabled(true);
            grpSetupEditButton.setEnabled(true);
            grpSetupDelButton.setEnabled(true);
            grpSetupSaveButton.setEnabled(false);
            grpSetupCancelButton.setEnabled(false);

            userGrpIDTxt.setEditable(false);
            userGrpDescTxt.setEditable(false);
            userGrpIDTxt.setText("");
            userGrpDescTxt.setText("");
            //enabledChkBox(false);

            //refresh group table and group combobox
            refreshUserGrpCB();
            displayGroupTable();
            displayAccessSelection();

        } catch (Exception ex){
            JOptionPane.showMessageDialog(userAccFrame, "UserAccount: saveButtonAction()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    private void cancelGrpAction(){
        grpSetupNewButton.setEnabled(true);
        grpSetupEditButton.setEnabled(true);
        grpSetupDelButton.setEnabled(true);
        grpSetupSaveButton.setEnabled(false);
        grpSetupCancelButton.setEnabled(false);

        userGrpIDTxt.setEditable(false);
        userGrpDescTxt.setEditable(false);
        //enabledChkBox(false);
    }

    private void enabledChkBox(boolean flag){
        userAccChkB.setEnabled(flag);
        globalChkB.setEnabled(flag);
        wkShiftChkB.setEnabled(flag);
        databaseChkB.setEnabled(flag);
        mainDataChkB.setEnabled(flag);
        empChkB.setEnabled(flag);
        offDayChkB.setEnabled(flag);
        payCatChkB.setEnabled(flag);
        cuttingRmChkB.setEnabled(flag);
        prodChkB.setEnabled(flag);
        prodMangChkB.setEnabled(flag);
        prodSkillChkB.setEnabled(flag);
        prodEditChkB.setEnabled(flag);
        QCChkB.setEnabled(flag);
        payrollChkB.setEnabled(flag);
        toolChkB.setEnabled(flag);
        changeBundleChkB.setEnabled(flag);
    }

    /********************************************
     * ListSelectionListenter
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        int selectedRow;

        ListSelectionModel lsm = (ListSelectionModel)le.getSource();

        if(le.getValueIsAdjusting()) {
            //System.out.println("values is changing");
        }
        else if(lsm.isSelectionEmpty()) {
            //JOptionPane.showMessageDialog(null,"no row is selected");
            userGrpIDTxt.setText("");
            userGrpDescTxt.setText("");

            //display the access selection
            displayAccessSelection();

        }
        else {
            //Display the selected row in the edit form
            selectedRow = grpTable.getSelectedRow();
            //System.out.println("Selected Row: "+selectedRow);

            userGrpIDTxt.setText(grpTable.getValueAt(selectedRow, 0).toString());
            userGrpDescTxt.setText(grpTable.getValueAt(selectedRow, 1).toString());

            displayAccessSelection();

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
        displayUserTable();
        refreshUserGrpCB();

        Component [] curComp = contentPane.getComponents();
        for(int i=0; i < curComp.length; i++){
            contentPane.remove(curComp[i]);
        }

        //add default main page
        contentPane.add(leftMainPanel, BorderLayout.WEST);
        contentPane.add(rightMainPanel, BorderLayout.CENTER);
        newAccRB.setSelected(true); //default selection at new account

        userAccFrame.pack();
        userAccFrame.show();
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
        BTrek.getUserAccount().setAlwaysOnTop(false);
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(UserAccount.class.getName()).log(Level.SEVERE, null, ex);
        }
          
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

}
