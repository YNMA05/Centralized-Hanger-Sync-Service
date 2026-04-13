// $Id: EmployeeLog.java,v 1.4 2006/01/19 00:56:06 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 10 Jun 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.production.realtime;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import java.io.*;
import java.util.Date;
import java.sql.Statement;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.*;
import javax.swing.border.*;
import java.text.SimpleDateFormat;
import java.util.Timer;
import java.util.TimerTask;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class EmployeeLog extends JFrame implements WindowListener {

    Timer timer;
    long refreshDelay = 1000;

    JFrame EmployeeLogFrame;
    JPanel framePane;

    SimpleInternalFrame loginSimPane, logoutSimPane, editingSimPane;

    private Component statusBar;

    JTable loginDBTable,logoutDBTable;

    JPanel loginCodePane, editingPane,logoutPane,editForm;

    JTextField stationTxt,empNoTxt,empNameTxt;

    JButton loginButton,logoutButton,AllLogoutButton,exitButton;
    MyTableModel loginTable;
    JButton refreshButton;
    JButton printButton;
    JScrollPane loginDBTableSclPane,logoutDBSclPane;

    String [] loginColName = { BTrek.getRBString("TCELStn"),
                               BTrek.getRBString("TCELEmpID"),
                               BTrek.getRBString("TCELEmpName"),
                               BTrek.getRBString("TCELLoginTime") };

    String [] logoutColName = { BTrek.getRBString("TCELEmpID"),
                                BTrek.getRBString("TCELEmpName") };

    Vector loginColVec = new Vector();
    Vector logoutColVec = new Vector();
    
    // Database variable
    static String FEmpName,LAEmpName,LEEmpName;
    static String getCardNo	= "SELECT EMPCARDNO FROM EMP WHERE EMPID=?";
    static String getEmpName	= "SELECT FIRSTNAME,LASTNAME,LEDNAME FROM EMP WHERE EMPID=?";
    static String getCurDetails	= "SELECT PRODLINE, CAST(CURWKDATE AS DATETIME), CURSHIFT, DAYOFWEEK "+
                                  "FROM SETUP WHERE IPADDRESS =? ";
    static String empLogOutQuery = "UPDATE Station SET LoginStatus='N', LOGOUTTIME=? WHERE StationID=? AND ProdLine=? ";
    static String selempfromstn = "SELECT EMPID FROM STATION WHERE STATIONID=? AND ProdLine=? ";
    static String emp_logOut = " UPDATE EMP SET LOGINSTATUS = 'N'  WHERE EMPID=? ";
    static String emp_logoutAll = "UPDATE EMP SET LOGINSTATUS = 'N' WHERE EMPID=? ";
     static String empLogInQuery = "UPDATE Station SET LoginStatus='Y', LoginTime = ?, EMPID=?, EMPFNAME=?, "
             + "EMPLNAME=?, LEDNAME=? WHERE StationID=? AND ProdLine=? " ;
     
     static String emp_logIn = "UPDATE EMP SET LOGINSTATUS = 'Y' FROM EMP WHERE EMPID=? ";

    static String selLogin= "SELECT StationID, EmpID, EmpFName ++ ' ' ++ EmpLName, LoginTime from STATION "+
                            "WHERE LoginStatus=? "+
                            "AND ProdLine=? ORDER BY replicate('0',len(StationID)),StationID ";

    static String selLogout ="SELECT EmpID, FirstName ++ ' '++ LastName from EMP WHERE EmpID != ? AND LOGINSTATUS!='Y' ORDER BY EmpID";
    static String sellogout_stn=" SELECT EmpID from STATION "+
                             "WHERE LoginStatus=? "+
                             "AND ProdLine=? ";//+
    
    static String finalQty = "SELECT opcode, SUM(PieceCnt), SUM(WORKDURATION) FROM EWL, PRODUCTION "
                            + "WHERE EWL.CurWkDate >= ? AND EWL.CurWkDate < ? "
                            +"AND EWL.ProdLine=? AND "
                            +"EWL.Shift like ? AND Production.MONO like ? AND Production.Designcolor like ? "
                            +"AND Production.designsize like ? AND "
                            +"PieceCnt > 0 AND Production.prodid = EWL.prodid GROUP BY EWL.opcode ";
    
    static String checkstationlogin=" SELECT LoginStatus from STATION "+
                             "WHERE StationID=? "+
                             "AND ProdLine=? ";
    
    static String emploginstation=" SELECT LoginStatus from STATION "+
                             "WHERE EMPID=? "+
                             "AND ProdLine=? AND LoginStatus='Y' ";
    
    static String checkEmplogin=" SELECT LOGINSTATUS FROM EMP WHERE EMPID = ? ";
    
    static String updateEwlEndwktime = " UPDATE EWL SET ENDWORKTIME = ?  WHERE PRODLINE = ? AND EMPID = ? AND SHIFT = ? ";
    
    String emp_in_out = "INSERT INTO EMP_IN_OUT(EMPID,PRODLINE,STATIONID,SHIFT,STATUS,DTSTAMP,WORKDATE ) VALUES(?,?,?,?,?,?,?)";
            /*"INSERT INTO EMP_IN_OUT(WORKDATE,PRODLINE,SHIFT,EMPID,LOGTYPE,"
                              + "REMARK,STATIONID,LOGTIME,LOGINSTATUS) VALUES ("
                              +"?,?,?,?,'login','normal',?,?,'Y')";*/
//    String emp_in_out_logout="INSERT INTO EMP_IN_OUT(WORKDATE,PRODLINE,SHIFT,EMPID,LOGTYPE,"
//                            + "REMARK,STATIONID,LOGTIME,LOGINSTATUS) VALUES(" 
//                            + " ?, ?, ?,?,'logout','normal',?,?,'N') ";
    static PreparedStatement psemp_in_out;
     
    
    static String Firstname,lastname,ledname;
    static PreparedStatement psEmpName;
    static Statement SEmp;
    static PreparedStatement psGetCardNo;
    static PreparedStatement psGetCurDetails;
    static PreparedStatement psEmpLogOutQuery;
    static PreparedStatement psEmpLogInQuery;
    static PreparedStatement psSelLogin;
    static PreparedStatement psSelLogout;
    static PreparedStatement psemp_logOut;
    static PreparedStatement psemp_logoutAll;
    static PreparedStatement psemp_logIn;
    static PreparedStatement pssellogout_stn;
    static PreparedStatement psselempfromstn;
    static PreparedStatement pscheckstationlogin;
    static PreparedStatement pscheckEmplogin;
    static PreparedStatement psupdateEwlEndwktime,psemploginstation;
    
    static int H_GAP = 8;
    static int V_GAP = 8;

    static int loginDBTWidth = 450;
    static int loginDBTHeight = 300;

    static int logoutDBTWidth = 300;
    static int logoutDBTHeight = 250;
    javax.swing.Timer refreshTimer;
    Object[] gettabledata= new Object[4];

    java.util.Date loginTime;

    boolean employeeloginflag;

    String prodLine=new String();
    String curShift= new String();
    String curdate = new String();

    java.sql.Date curWkDate;
    int shift=0;

    //constructor
    public EmployeeLog(){
        super(BTrek.getRBString("ELFrameTitle"));
        this.addWindowListener(this);
        for(int i=0; i < loginColName.length; i++){
            loginColVec.add(loginColName[i]);
        }
        for(int i=0; i < logoutColName.length; i++){
            logoutColVec.add(logoutColName[i]);
        }
        try{
            psGetCurDetails = BTrek.getDB().getPreStat(getCurDetails);
            psGetCardNo = BTrek.getMasterDB().getPreStat(getCardNo);
            psEmpLogOutQuery = BTrek.getDB().getPreStat(empLogOutQuery);
            psEmpLogInQuery = BTrek.getDB().getPreStat(empLogInQuery);
            psSelLogin = BTrek.getDB().getPreStat(selLogin);
            psSelLogout = BTrek.getMasterDB().getPreStat(selLogout);
            psEmpName = BTrek.getMasterDB().getPreStat(getEmpName);
            psselempfromstn = BTrek.getDB().getPreStat(selempfromstn);
            psemp_logOut = BTrek.getMasterDB().getPreStat(emp_logOut);
            psemp_logoutAll = BTrek.getMasterDB().getPreStat(emp_logoutAll);       
            psemp_logIn = BTrek.getMasterDB().getPreStat(emp_logIn);
            pssellogout_stn = BTrek.getDB().getPreStat(sellogout_stn);
            pscheckstationlogin= BTrek.getDB().getPreStat(checkstationlogin);
            pscheckEmplogin = BTrek.getMasterDB().getPreStat(checkEmplogin);
            psupdateEwlEndwktime = BTrek.getDB().getPreStat(updateEwlEndwktime);
            psemp_in_out = BTrek.getDB().getPreStat(emp_in_out);
            psemploginstation = BTrek.getDB().getPreStat(emploginstation);
           // psemp_in_out_logout = BTrek.getDB().getPreStat(emp_in_out_logout);
        } catch (SQLException ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }

        EmployeeLogFrame = this;
        employeeloginflag=false;
        createContent();
        pack();

        //center the frame to the screen
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = ((screenSize.height - frameHeight)/2) - 15;

        if(startY < 0)
            startY = 0;

        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }

    private void createContent (){
        Container contentPane = EmployeeLogFrame.getContentPane();

        framePane = new JPanel();

        //leftPane -- designPanel
        LoginCodePanel();
        editFormPanel();
        logoutPanel();
        loginButtonAction();

        framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        framePane.setLayout(new BorderLayout(H_GAP, V_GAP));

        JPanel rightPane = new JPanel();
        rightPane.setLayout(new BorderLayout(H_GAP, V_GAP));
        rightPane.add(logoutSimPane, BorderLayout.CENTER);
        rightPane.add(editingPane, BorderLayout.SOUTH);

        //put designPanel on the left & editingPane on the right
        framePane.add(loginSimPane,BorderLayout.CENTER);
        framePane.add(rightPane,BorderLayout.EAST);

        contentPane.add(framePane, BorderLayout.CENTER);
        
        displayLoginPanel();
        displayLogoutPanel();
    }

    private void LoginCodePanel(){
        loginSimPane = new SimpleInternalFrame(BTrek.getRBString("ELLoginTitle"));
        loginCodePane = new JPanel();
        loginCodePane.setLayout(new BorderLayout());

        //create and show database table
        loginDBTable = new JTable();
        loginDBTableSclPane = new JScrollPane(loginDBTable);
        loginDBTableSclPane.setPreferredSize(new Dimension(loginDBTWidth,loginDBTHeight));
        loginDBTableSclPane.setBorder(new EmptyBorder(0,0,0,0));
        loginDBTableSclPane.getViewport().setBackground(Color.WHITE);

        //set tab traversal
        loginDBTable = (JTable)(SMCUtility.setTabTraversal((Component)loginDBTable));
        loginCodePane.add(loginDBTableSclPane, BorderLayout.CENTER);
        loginSimPane.setContent(loginCodePane);

        //set table single selectionMode
        loginDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel rowSM = loginDBTable.getSelectionModel();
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
                                                   stationTxt.setText(loginDBTable.getValueAt(selectedRow,0).toString());
                                                   empNoTxt.setText(loginDBTable.getValueAt(selectedRow,1).toString());
                                               }
                                           }
                                       });
        //execute the prestatement
    }

    private void logoutPanel(){
        logoutSimPane= new SimpleInternalFrame(BTrek.getRBString("ELLogoutTitle"));
        logoutPane = new JPanel();
        logoutPane.setLayout(new BorderLayout());
        //create and show database table
        logoutDBTable = new JTable();
        int vertSet = JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED;
        int horiSet = JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS;

        logoutDBSclPane = new JScrollPane(logoutDBTable, vertSet, horiSet);
        logoutDBSclPane.setPreferredSize(new Dimension(logoutDBTWidth,logoutDBTHeight));
        logoutDBSclPane.setMinimumSize(new Dimension(logoutDBTWidth,logoutDBTHeight));
        logoutDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        logoutDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        logoutDBSclPane.getViewport().setBackground(Color.WHITE);

        logoutPane.add(logoutDBSclPane, BorderLayout.CENTER);

        logoutSimPane.setContent(logoutPane);

        logoutDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel rowselect = logoutDBTable.getSelectionModel();
        rowselect.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rowselect.addListSelectionListener(new ListSelectionListener(){
                                               public void valueChanged(ListSelectionEvent e) {
                                                   //Ignore extra messages.
                                                   if (e.getValueIsAdjusting()) return;
                                                   ListSelectionModel lsm = (ListSelectionModel)e.getSource();
                                                   if (lsm.isSelectionEmpty()) {
                                                   }
                                                   else{
                                                       int selectedRow = lsm.getMinSelectionIndex();
                                                       stationTxt.setText("");
                                                       empNoTxt.setText(logoutDBTable.getValueAt(selectedRow, 0).toString());
                                                   }
                                               }
                                           });
    }

    private void editFormPanel(){
        editingSimPane = new SimpleInternalFrame(BTrek.getRBString("ELASLoginoutTitle"));
        editingPane = new JPanel();
        editingPane.setLayout(new BorderLayout());
        // -- create edit form -----------------------------
        editForm = new JPanel();
        editForm.setLayout(new BorderLayout());
        // edit form components
        stationTxt = SMCUtility.createIntegerTextField(12);
//        empNoTxt = new JTextField(12);
//        empNoTxt.setDocument(new JTextFieldLimit(20));
        
        
        empNoTxt = new JTextField();
        empNoTxt.setInputVerifier(SMCUtility.NumVerifier);
        empNoTxt.addFocusListener(new FocusAdapter() {
        public void focusLost(FocusEvent e) {
          if((!(empNoTxt.getText().toString().isEmpty())) && empNoTxt.getText().toString().length()<3) 
          {
              JOptionPane.showMessageDialog(null,"Please Enter 3 Digit Employee ID");
              empNoTxt.requestFocus();
              return;
          }
        }
        });
        
        AllLogoutButton = new JButton(BTrek.getRBString("ELAllLogoutButton"));
        exitButton = createExitButton();
        loginButton = new JButton(BTrek.getRBString("ELLoginButton"));
        logoutButton = new JButton(BTrek.getRBString("ELLogoutButton"));

        FormLayout layout = new FormLayout(
                                "P, 2dlu, 60dlu, F:1dlu:G",
                                "P, 1dlu, P, 4dlu, P");

        PanelBuilder builder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();

        builder.addLabel(BTrek.getRBString("ELStation"), cc.xy(1, 1));
        builder.add(stationTxt, cc.xy(3, 1));

        builder.addLabel(BTrek.getRBString("ELEmpIDL"), cc.xy(1, 3));
        builder.add(empNoTxt, cc.xy(3, 3));

	//no logout button
        builder.add(ButtonBarFactory.buildLeftAlignedBar(loginButton), cc.xywh(1,5,4,1));
        
        //with logout button
        builder.add(ButtonBarFactory.buildLeftAlignedBar(loginButton,logoutButton,AllLogoutButton), cc.xywh(1,5,4,1));
        builder.getPanel().setBorder(new EmptyBorder(8,8,8,8));

        editForm.add(builder.getPanel(), BorderLayout.CENTER);
        editingSimPane.setContent(editForm);
        
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        //put the text boxes and buttons in edit form

        // -- create database interactive buttons (new, edit & delete) -----

        refreshButton = new JButton(BTrek.getRBString("RefreshButton"));
        refreshButton.addActionListener(new ActionListener() {
                                            public void actionPerformed(ActionEvent e) {
                                                //close MainCode JFrame
                                                try{
                                                    update();
                                                } catch (Exception ex){
                                                    System.err.println(ex);
                                                }
                                            }
                                        });

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(refreshButton);
        buttonBuilder.addRelatedGap();
        
        // -- remove the all log out button
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(exitButton);

        JPanel buttonPane = buttonBuilder.getPanel();
        buttonPane.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));

        editingPane.add(editingSimPane, BorderLayout.NORTH);
        editingPane.add(buttonPane, BorderLayout.SOUTH);
        printAction();
        AllLogoutButtonAction();
        logoutButtonAction();
        exitButtonAction();
    }
//    BTrek.getRBString("TCELStn"),
//                               BTrek.getRBString("TCELEmpID"),
//                               BTrek.getRBString("TCELEmpName"),
//                               BTrek.getRBString("TCELLoginTime")
    public void printAction(){
            printButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                            // PrintSMRT.printSetSizePage();
                                              PrintSMRT.printEmpLoginCodePage();
                                          }
                                      });
    }
    /*********************************
     *   All the button actions here
     **********************************/
    // Action for Exit Button
    public void exitButtonAction () {
        exitButton.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e) {
                                             //close MainCode JFrame
                                             try{
                                                 EmployeeLogFrame.setVisible(false);
                                             } catch (Exception ex){
                                                 System.err.println(ex);
                                             }
                                         }
                                     });
    }
    /**********************
     * Add OK button action
     ***********************/
    public void loginButtonAction(){
        loginButton.addActionListener(new ActionListener(){
                                          public void actionPerformed(ActionEvent e) {
                                              //close MainCode JFrame
                                               String logStation = stationTxt.getText();
                                               String loginEmpID   = empNoTxt.getText();
                                               Vector NoEmpLogInStnVec = BTrek.NoEmpStnVector;
                                               boolean noLoginStnFlag=false;
//                                              String outBufferStr = BTrek.Out_buffstns;
//                                              String[] outBufStnList=outBufferStr.trim().split(",");
//                                              String inBufferStr = BTrek.In_buffstns;
//                                              String[] inBufStnList=inBufferStr.trim().split(",");
                                               for(int i=0;i<NoEmpLogInStnVec.size();i++)
                                               {
                                                   if(NoEmpLogInStnVec.elementAt(i).equals(logStation))
                                                   {
                                                      noLoginStnFlag=true;
                                                     // JOptionPane.showMessageDialog(null,"Please Enter Valid Station", BTrek.getRBString("Message"), 1);
                                                      break;
                                                   }
                                               }
                                             
                                              if((!(empNoTxt.getText().toString().isEmpty())) && empNoTxt.getText().toString().length()<3) 
                                              {
//                                                JOptionPane.showMessageDialog(null,"Please Enter 3 Digit Employee ID");
//                                                empNoTxt.requestFocus();
                                                  return;
                                              }
                                              if(logStation.equals("")){
                                                  JOptionPane.showMessageDialog(null,BTrek.getRBString("ELErrNoStn"), BTrek.getRBString("Message"), 1);
                                              }
                                              else if(loginEmpID.equals("")){
                                                  JOptionPane.showMessageDialog(null,BTrek.getRBString("ELErrNoEmpID"), BTrek.getRBString("Message"), 1);
                                              }
                                              else if(noLoginStnFlag)
                                              {
                                                  JOptionPane.showMessageDialog(null,"Please Enter Valid Station", BTrek.getRBString("Message"), 1);
                                              }
                                              else{
                                                  int loginStationNo=Integer.parseInt(logStation);
                                                  int QTY=0;
                                                  /**************************
                                                   // Send to Server->Tini
                                                   ***************************/
//                                                  SendToServer(logStation,loginEmpID,"Login");
                                                  // ///////////////////////////////////////////////
                                                   System.currentTimeMillis();
                                                   String login_status="";
                                                   String empLoginstatus="";

                                                   try{
                                                       int station =Integer.parseInt(stationTxt.getText().toString());
                                                       int numstation = Integer.parseInt(BTrek.getNumStation().toString());
                                                       pscheckstationlogin.setString(1, stationTxt.getText().toString());
                                                       pscheckstationlogin.setString(2, BTrek.getProductionLine());
                                                       ResultSet loginstatus=pscheckstationlogin.executeQuery();
                                                       while(loginstatus.next()){
                                                           login_status=loginstatus.getString("LOGINSTATUS");
                                                       }loginstatus.close();
                                                       String emploginstn="";
                                                       psemploginstation.setString(1, loginEmpID);
                                                       psemploginstation.setString(2, BTrek.getProductionLine());
                                                       ResultSet emploginstatus=psemploginstation.executeQuery();
                                                       while(emploginstatus.next()){
                                                           emploginstn=emploginstatus.getString("LOGINSTATUS");
                                                       }emploginstatus.close();
                                                       if(emploginstn.equals("Y")){
                                                           psemp_logIn.setString(1, stationTxt.getText().toString());
                                                           BTrek.getMasterDB().preQueryToUpdateDB(psemp_logIn);
                                                           JOptionPane.showMessageDialog(null,BTrek.getRBString("AlrdyLogin"), BTrek.getRBString("Message"), 1);
                                                           stationTxt.setText("");
                                                           empNoTxt.setText("");
                                                           return;
                                                       }

                                                       pscheckEmplogin.setString(1, loginEmpID);
                                                        ResultSet login=pscheckEmplogin.executeQuery();
                                                        while(login.next()){
                                                           empLoginstatus=login.getString("LOGINSTATUS");
                                                        }login.close();                             
                                                       if((1+numstation>station)&&(0<station))
                                                       {
                                                         if(!login_status.equals("Y")){
                                                               if(!empLoginstatus.equals("Y")){
                                                           String fname="",lname="",ledname="";
                                                           psEmpName.setString(1, loginEmpID);
                                                           ResultSet emp_id=psEmpName.executeQuery();
                                                           while(emp_id.next()){
                                                               fname = emp_id.getString("FIRSTNAME");
                                                               lname = emp_id.getString("LASTNAME");
                                                               ledname = emp_id.getString("LEDNAME");
                                                           }emp_id.close();
                                                           Date datenow = new Date();
                                                           SimpleDateFormat formatter = new SimpleDateFormat ("MM/dd/yyyy HH:mm:ss");
                                                           String dateNow = formatter.format(datenow.getTime());
                                                    //       System.out.println("FirstName " + fname+lname);
                                                           psEmpLogInQuery.setString(1, dateNow);//DateTime(1, dateNow);
                                                           psEmpLogInQuery.setString(2,loginEmpID);
                                                           psEmpLogInQuery.setString(3,fname);
                                                           psEmpLogInQuery.setString(4,lname);
                                                           psEmpLogInQuery.setString(5,ledname);
                                                           psEmpLogInQuery.setString(6, logStation);
                                                           psEmpLogInQuery.setString(7, BTrek.getProductionLine());
                                                           BTrek.getDB().preQueryToUpdateDB(psEmpLogInQuery);

                                                           String EmpID = null;
                                                            psselempfromstn.setString(1, logStation);
                                                            psselempfromstn.setString(2, BTrek.getProductionLine());
                                                            ResultSet rs_selempid = psselempfromstn.executeQuery();
                                                            while(rs_selempid.next()){
                                                                EmpID = rs_selempid.getString("EMPID");
                                                            }rs_selempid.close();

                                                            psemp_logIn.setString(1, EmpID);
                                                            BTrek.getMasterDB().preQueryToUpdateDB(psemp_logIn);

                                                            Date ewl_datenow = new Date();
                                                            SimpleDateFormat ewl_formatter = new SimpleDateFormat (BTrek.getWorkShift().getCurWkDate()+" HH:mm:ss");
                                                            String ewl_dateNow = ewl_formatter.format(ewl_datenow.getTime());
                                                            psupdateEwlEndwktime.setString(1, ewl_dateNow);  
                                                            psupdateEwlEndwktime.setString(2, BTrek.getProductionLine());  
                                                            psupdateEwlEndwktime.setString(3, EmpID);  
                                                            psupdateEwlEndwktime.setInt(4, BTrek.getWorkShift().getCurWkShift());  
                                                            BTrek.getDB().preQueryToUpdateDB(psupdateEwlEndwktime);
                                                            
                                                            psemp_in_out.setString(1, EmpID);
                                                            psemp_in_out.setString(2, BTrek.getProductionLine());
                                                            psemp_in_out.setString(3, logStation);
                                                            psemp_in_out.setInt(4, BTrek.getWorkShift().getCurWkShift());
                                                            psemp_in_out.setString(5, "Login");
                                                            psemp_in_out.setString(7, dateNow);
                                                            psemp_in_out.setDate(6, BTrek.getWorkShift().getCurWkDate());
                                                            BTrek.getDB().preQueryToUpdateDB(psemp_in_out);
                                                         }else{
                                                             JOptionPane.showMessageDialog(null,BTrek.getRBString("AlrdyLogin"), BTrek.getRBString("Message"), 1);
                                                         }
                                                         }else{JOptionPane.showMessageDialog(null,BTrek.getRBString("Logoutmsg")+ station, BTrek.getRBString("Message"), 1);}
                                                       }
                                                       else
                                                       {
                                                            JOptionPane.showMessageDialog(null,BTrek.getRBString("LoginStn")+ BTrek.getNumStation().toString(), BTrek.getRBString("Message"), 1); 
                                                       }

                                                   } catch (Exception ex){ 
                                                       JOptionPane.showMessageDialog(null, BTrek.getRBString("SubMLogin")+":\n "+ex, BTrek.getRBString("Message"), 1);
                                                   }
                                                  update();
                                                  BTrek.gettcpclient().sendData("updatestation="+stationTxt.getText());
                                                  enableEditForm(false);
                                              }
                                          }
                                      });
    }

    /*************************
     * Action for delete Button
     ***************************/
    public void AllLogoutButtonAction(){
        AllLogoutButton.addActionListener(new ActionListener(){
                                              public void actionPerformed(ActionEvent e){
                                                  if(loginDBTable.getRowCount() == 0){
                                                      JOptionPane.showMessageDialog(EmployeeLogFrame, BTrek.getRBString("ELErrNoEmp4Logout"), BTrek.getRBString("Message"), 1);
                                                  }else{
                                                      logoutAllEmp(BTrek.getWorkShift().getCurWkShift());
                                                  }
                                              }
                                          });
    }

    public void logoutAllEmp(int curshift){
        int rowCnt = loginDBTable.getRowCount();
        /***************************************
         *		Try to SendToSever->TINI
         ****************************************/
        for(int i=0; i < rowCnt; i++){
            String staID = loginDBTable.getValueAt(i,0).toString();
            String EmpID = loginDBTable.getValueAt(i,1).toString();
            // -- force logout to prevent hardward fail
            Date datenow = new Date();
            SimpleDateFormat formatter = new SimpleDateFormat ("MM/dd/yyyy HH:mm:ss");
            String dateNow = formatter.format(datenow.getTime());
            try{
                psEmpLogOutQuery.setString(1, dateNow);
                psEmpLogOutQuery.setString(2, staID);
                psEmpLogOutQuery.setString(3, BTrek.getProductionLine());
                BTrek.getDB().preQueryToUpdateDB(psEmpLogOutQuery);
                psemp_logoutAll.setString(1, EmpID);
                BTrek.getMasterDB().preQueryToUpdateDB(psemp_logoutAll);
                psemp_in_out.setString(1, EmpID);
                psemp_in_out.setString(2, BTrek.getProductionLine());
                psemp_in_out.setString(3, staID);
                psemp_in_out.setInt(4, BTrek.getWorkShift().getCurWkShift());
                psemp_in_out.setString(5, "Logout");
                psemp_in_out.setString(7, dateNow);
                psemp_in_out.setDate(6, BTrek.getWorkShift().getCurWkDate());
                BTrek.getDB().preQueryToUpdateDB(psemp_in_out);
            } catch (Exception ex){ 
                JOptionPane.showMessageDialog(null, BTrek.getRBString("AllLogout")+":\n "+ex, BTrek.getRBString("Message"), 1);
            }
        }
       

        try{
            BTrek.gettcpclient().sendData("logoutallstation!");
        }catch(Exception ex){ 
            JOptionPane.showMessageDialog(null, BTrek.getRBString("PlsConnectSrv")+":\n "+ex, BTrek.getRBString("Message"), 1);
        }
        update();
    }
    
    public void logoutserver(){
        int rowCnt = loginDBTable.getRowCount();
        if(rowCnt>0){
//            String confirmTxt = BTrek.getRBString("ASSLogoutAllCfmMsg");//Do you want to log out all station?";
//            String confirmTitle = BTrek.getRBString("LogoutConfirmTitle");//"Logout Confirmation";
//            int optionType = JOptionPane.YES_NO_OPTION;
//            int msgType = JOptionPane.WARNING_MESSAGE;

//            int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
//                                optionType, msgType);
//            if(selectedValue == 0){
                BTrek.gettcpclient().sendData("logoutallstation!");
                logoutAllEmp(BTrek.getWorkShift().getCurWkShift());
//            }
        }
        else{
                BTrek.gettcpclient().sendData("logoutallstation!");
            }
    }

    /******************************
     // Action for Logout Button Action
     *******************************/
    public void logoutButtonAction(){
        logoutButton.addActionListener(new ActionListener(){
           public void actionPerformed(ActionEvent e) {
	           String confirmTxt = //"Are you sure you want to log out this station?";
                   BTrek.getRBString("logoutMsg");
	           String confirmTitle = "Logout Confirmation";
	           int optionType = JOptionPane.YES_NO_OPTION;
	           int msgType = JOptionPane.WARNING_MESSAGE;
	
	           int selectedValue = JOptionPane.showConfirmDialog(null,confirmTxt,confirmTitle,optionType,msgType);
	        
                   if(selectedValue == 0){
                   //close MainCode JFrame
                   String logStation = stationTxt.getText();
                   String loginEmpID   = empNoTxt.getText();
                   
                   if(logStation.equals("")){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("ELErrNoStn"), BTrek.getRBString("Message"), 1);
                   }
                   else if(loginEmpID.equals("")){
                       JOptionPane.showMessageDialog(null,BTrek.getRBString("ELErrNoEmpID"), BTrek.getRBString("Message"), 1);
                   }
                   else
                   {
                       int QTY=0;
                       /********************************
                        *Try to SendToSever->TINI
                        *********************************/
//                        SendToServer(logStation,loginEmpID,"Logout");
                       Date datenow = new Date();
                       SimpleDateFormat formatter = new SimpleDateFormat ("MM/dd/yyyy HH:mm:ss");
                       String dateNow = formatter.format(datenow.getTime());
                       // -- force logout to prevent hardward fail
                       try{
                           psEmpLogOutQuery.setString(1, dateNow);
                           psEmpLogOutQuery.setString(2, logStation);
                           psEmpLogOutQuery.setString(3, BTrek.getProductionLine());
                           BTrek.getDB().preQueryToUpdateDB(psEmpLogOutQuery);
                           String EmpID = null;
                           psselempfromstn.setString(1, logStation);
                           psselempfromstn.setString(2, BTrek.getProductionLine());
                           ResultSet rs_selempid = psselempfromstn.executeQuery();
                           while(rs_selempid.next()){
                                EmpID = rs_selempid.getString("EMPID");
                                
                           }rs_selempid.close();
                           psemp_logOut.setString(1, EmpID);
                           BTrek.getMasterDB().preQueryToUpdateDB(psemp_logOut);
                           
                            psemp_in_out.setString(1, EmpID);
                            psemp_in_out.setString(2, BTrek.getProductionLine());
                            psemp_in_out.setString(3, logStation);
                            psemp_in_out.setInt(4, BTrek.getWorkShift().getCurWkShift());
                            psemp_in_out.setString(5, "Logout");
                            psemp_in_out.setString(7, dateNow);
                            psemp_in_out.setDate(6, BTrek.getWorkShift().getCurWkDate());
                            BTrek.getDB().preQueryToUpdateDB(psemp_in_out);
                            
//                           psemp_in_out_logout.setDate(1, BTrek.getWorkShift().getCurWkDate());
//                           psemp_in_out_logout.setString(2, BTrek.getProductionLine());
//                           psemp_in_out_logout.setInt(3, BTrek.getWorkShift().getCurWkShift());
//                           psemp_in_out_logout.setString(4, EmpID);
//                           psemp_in_out_logout.setString(5, logStation);
//                           psemp_in_out_logout.setString(6, dateNow);
//                           BTrek.getDB().preQueryToUpdateDB(psemp_in_out_logout);
                           
                       } catch (Exception ex){ 
                           JOptionPane.showMessageDialog(null, BTrek.getRBString("ELLogoutButton")+":\n "+ex, BTrek.getRBString("Message"), 1);
                       }
                       update();
                       BTrek.gettcpclient().sendData("updatestation="+stationTxt.getText());
                       enableEditForm(false);
                   }
               }
        	 }
       });
    }
    /**************************************************
     * execute SQL query to fetch all data from machine
     * database and display it in the table
     **************************************************/
    private void displayLoginPanel(){
        try{
            psSelLogin.setString(1, "Y");
            psSelLogin.setString(2, BTrek.getProductionLine());
            
            Vector vecTable = BTrek.getDB().preQueryToVector(psSelLogin);
            if(vecTable == null){
                vecTable = new Vector();
            }
            loginTable = new MyTableModel(vecTable, loginColVec);
            TableSorter sorter = new TableSorter(loginTable);
            loginDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(loginDBTable);

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        TableColumnModel tcm = loginDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBackground(Color.LIGHT_GRAY); //grey color
        tc.setCellRenderer((TableCellRenderer)cell);

        //set the date render for the date column;
        int startDateCol = SMCUtility.whichColumn(loginDBTable, loginColName[3]);
        tc = tcm.getColumn(startDateCol);
        tc.setCellRenderer(new SMRTDateTimeRenderer(SwingConstants.CENTER));

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {50,100,200,150};
        for(int i=0; i < widthSize.length; i++){
            column = loginDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    
    //added for print
    public Vector getTableData(){
        return loginTable.getAllData();
    }
    /*******************************
     //    displayLogoutPanel
     ********************************/
    private void displayLogoutPanel(){
        GregorianCalendar todayCal = new GregorianCalendar();
        java.sql.Date newDate = new java.sql.Date(todayCal.getTimeInMillis());
        try{
            String empid="";
            Vector vecTable=new Vector();
            pssellogout_stn.setString(1, "Y");
            pssellogout_stn.setString(2, BTrek.getProductionLine());
            ResultSet rs_logout=pssellogout_stn.executeQuery();
            while(rs_logout.next()){
                empid = rs_logout.getString("EMPID");
            }rs_logout.close();
            
            psSelLogout.setString(1, empid);
         try
         {
            vecTable=BTrek.getMasterDB().preQueryToVector(psSelLogout);
            if(vecTable == null){
                vecTable = new Vector();
            }
         }
         catch(Exception ex)
         {
             
         }
            MyTableModel newTable = new MyTableModel(vecTable, logoutColVec);
            TableSorter sorter = new TableSorter(newTable);
            logoutDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(logoutDBTable);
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
        int [] widthSize = {100,200};
        for(int i=0; i < widthSize.length; i++){
            column = logoutDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }

    public void enableEditForm(boolean enable)
    {
        if(enable){
            editForm.updateUI(); //to refresh the title color
        }
        else{
            editForm.updateUI(); //to refresh the title color
            stationTxt.setText("");
            empNoTxt.setText("");
        }
    }

    // -----  SendToServer
    /*public void SendToServer(String station, String empID, String logType){
        Vector empCardNo= new Vector();
        String format = new String();
        String cardNo = "";
        if(empCardNo.size()!=0){
            cardNo= empCardNo.elementAt(0).toString();
        }
        // check whether station with single digit or double digit or ...
        String staNo= new String();

        if(station.length()==1){
            staNo ="00"+station;
        }else if(station.length()==2){
            staNo ="0"+station;
        }else if(station.length()==3){
            staNo= station;
        }
        if(logType.equals("Login")){
            format="914:"+staNo+":"+cardNo; //broadcast to all CAN port
            BTrek.getFrontendClient().doSend(format);
        }
        else if(logType.equals("Logout")){  //broadcast to all CAN port
            format="915:"+staNo+":"+cardNo;
            // format="302:005:007FDC8F";
            BTrek.getFrontendClient().doSend(format);
        }
        else if(logType.equals("AllLogout")){  //broadcast to all CAN port to all stations
            format="915:000:"+cardNo;
            // format="302:005:007FDC8F";
            BTrek.getFrontendClient().doSend(format);
        }
    }*/

    /*********************
     * Create exit button
     *********************/
    private JButton createExitButton () {
        JButton ExitButton = new JButton(BTrek.getRBString("CloseButton"));
        ExitButton.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e) {
                                             EmployeeLogFrame.setVisible(false);
                                         }
                                     });
        return ExitButton;
    }

    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame(){
        check_all_line();
        Image icon = null;
        try {       
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(EmployeeLog.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //call the generic show()
        EmployeeLogFrame.show();
        if(EmployeeLogFrame.getState() == Frame.ICONIFIED){
            EmployeeLogFrame.setState(Frame.NORMAL);
        }
        EmployeeLogFrame.toFront();
        update();
    }
    private void check_all_line(){
        try {
            Vector check_emp_out= BTrek.BridgeIPVector;
            Vector stn_empid = new Vector();
            int count=0;
            //PreparedStatement psstntable ;
//            psstntable = BTrek.getDB().getPreStat(stntable);
            for(int i=0; i <check_emp_out.size();i++){
             // psstntable.setString(1, check_emp_out.elementAt(i).toString());
             String stntable = "SELECT EMPID FROM ["+check_emp_out.elementAt(i).toString()+"].ONLINE_LOCALDB.DBO.STATION "
                     + "WHERE LOGINSTATUS='Y' AND EMPID!=''";
              Vector groupemplogin = BTrek.getDB().preQueryToVector(BTrek.getDB().getPreStat(stntable));
              for(int j=0;j<groupemplogin.size();j++){
                  String empid = groupemplogin.elementAt(j).toString();
                  stn_empid.add(count, empid);
                  count++;
              }
            }
            if(stn_empid.size()>0){
                String emptable = "SELECT EMPID FROM EMP WHERE LOGINSTATUS='Y'";
              //  PreparedStatement psemptable = ;
                Vector selectemptable = BTrek.getMasterDB().preQueryToVector(BTrek.getMasterDB().getPreStat(emptable));
                for(int a=0; a < selectemptable.size(); a++){
                    boolean flag=false;
                     for(int b=0; b< stn_empid.size();b++){
                         String empidtable = selectemptable.elementAt(a).toString();
                         String logintable = stn_empid.elementAt(b).toString();
                         if(empidtable.equals(logintable)) {   
                             flag=true;
                             break;
                         }
                     }
                     if(!flag){
                        psemp_logOut.setString(1, selectemptable.elementAt(a).toString());
                        BTrek.getMasterDB().preQueryToUpdateDB(psemp_logOut);
                     }
                }
            }
            
        } catch (SQLException ex) {
            Logger.getLogger(EmployeeLog.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void update(){
        //check if the frame is visible before refresh it
        if(EmployeeLogFrame.isShowing()){
            displayLoginPanel();
            displayLogoutPanel();
        }
    }

    public boolean isEmpLogon(){
        boolean rtnValue = false;
        if(loginDBTable.getRowCount() > 0){
            rtnValue = true;
        }
        return rtnValue;
    }

    @Override
    public void windowOpened(WindowEvent e) {
    }

    @Override
    public void windowClosing(WindowEvent e) {
    }

    @Override
    public void windowClosed(WindowEvent e) {
    }

    @Override
    public void windowIconified(WindowEvent e) {
    }

    @Override
    public void windowDeiconified(WindowEvent e) {
    }

    @Override
    public void windowActivated(WindowEvent e) {
         BTrek.getEmpLog().setAlwaysOnTop(false);
    }

    @Override
    public void windowDeactivated(WindowEvent e) {
    }

    class delayDisplay extends TimerTask {
        public void run() {
            update();
            timer.cancel(); //Terminate the timer thread
        }
    }
}
