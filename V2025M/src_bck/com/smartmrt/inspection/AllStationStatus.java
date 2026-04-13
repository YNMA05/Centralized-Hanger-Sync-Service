

/*********************************************************
 * Created by Singapore Machinery
 * Date: July 2004
 *
 * Modified By Su Su
 * Date: 14 Sep 2012
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Display all stationStatus
 *********************************************************/

package com.smartmrt.inspection;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.util.Set.*;
import java.text.*;
import java.sql.*;  //import all the JDBC classes
import java.io.*;
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class AllStationStatus extends JFrame
            implements ActionListener, MouseListener,WindowListener
{ 
    //internal field
    // ******** GUI variable
    JFrame AllStationStatusFrame;
    OpTable opTabFrame;
    EmpInsp EmpFrame;
    JScrollPane AllStationDBSclPane;
    JTable AllStationDBTable;
    static int AllStationDBTWidth = 980;
    static int AllStationDBTHeight = 600;
    JButton Click,Lock;
    JButton closeButton, inspEmpButton,ClickButton, CheckHalfFullBtn;
    javax.swing.Timer refreshTimer;
    
    static final String [] refreshRateValue =
        {"1 "+BTrek.getRBString("TimeSec"),
         "10 "+BTrek.getRBString("TimeMin"),
         "20 "+BTrek.getRBString("TimeMin"),
         "30 "+BTrek.getRBString("TimeMin"),
         "1 "+BTrek.getRBString("TimeHr")};

    boolean lock_flag = true;
    JButton refreshProdButton;
    JComboBox refreshCB;
 
    String selStation = "SELECT STATIONID, EMPID, LEDNAME, LOGINTIME ,LOGOUTTIME , "+
                        "ALLSTNSTATUS, LOGINSTATUS, CONSEQ, ALIVE,ISASSIGNED FROM STATION "+
                        "WHERE PRODLINE=? ORDER BY replicate('0',len(StationID)),StationID";
    
    String selCheckStatus = "SELECT ALLSTNSTATUS FROM STATION WHERE PRODLINE = ? AND STATIONID = ? ";

//    String selCurDetails = "SELECT PRODLINE, CAST(CURWKDATE AS DATETIME), CURSHIFT FROM SETUP "+
//                           "WHERE IPADDRESS=? ";
    String selCurDetails = "SELECT PRODLINE, CAST(CURWKDATE AS DATETIME), CURSHIFT FROM SETUP "+
                           "WHERE PRODLINE=? ";

    String selOpCode = "SELECT DISTINCT(SA.DESIGNCODE), SA.OPCODE, OP.DESCRIPTION FROM STATIONASSIGN SA, "+
                       "OPERATION OP , PRODUCTION PT "+
                       "WHERE SA.PRODLINE=? AND SA.STATIONID=? AND "+
                       "OP.OPCODE=SA.OPCODE AND "+
                       "SA.PRODID=PT.PRODID AND PT.STATUS <>'COMP'";

    String logAllOut = "UPDATE Station SET LogInStatus='N', LogOutTime=? WHERE ProdLine=? AND StationID=?";

    String clearAlive = "UPDATE Station SET Alive='N' WHERE ProdLine=?";
    
    String Lockstation = "UPDATE Station SET CONSEQ='L' WHERE ProdLine=? AND STATIONID=? ";
    
    String unLockstation = "UPDATE Station SET CONSEQ='Y' WHERE ProdLine=? AND STATIONID=? ";
    
    static PreparedStatement psSelStation;
    static PreparedStatement psSelCurDetails;
    static PreparedStatement psSelOpCode;
    static PreparedStatement psLogAllOut;
    static PreparedStatement psClearAlive;
    static PreparedStatement psLockstation;
    static PreparedStatement psunLockstation;
    static PreparedStatement psSelCheckStatus;
    
    Vector allStationColName;
    Vector allStationTableVec;

    java.sql.Date curWkDate;
    int prodLine=0;
    int shift=0;
    //constructor
    public AllStationStatus(){
        super(BTrek.getRBString("ASSFrameTitle"));
        AllStationStatusFrame = this;
        this.addWindowListener(this); 
        initialise();
        // getting curdetails of production line
        getCurDetails();
        allStationColName = new Vector();
        allStationColName.add(BTrek.getRBString("TCELStn"));//0
        allStationColName.add(BTrek.getRBString("TCELEmpID"));//1
        allStationColName.add(BTrek.getRBString("TCEDBLEDNameS"));//2
        allStationColName.add(BTrek.getRBString("TCELLoginTime"));//3
        allStationColName.add(BTrek.getRBString("TCELLogoutTime"));//4
        allStationColName.add(BTrek.getRBString("TCASSStatus"));//5
        allStationColName.add(BTrek.getRBString("TCASSInOut")); //6
        allStationColName.add(BTrek.getRBString("ASSLock"));//10
        allStationColName.add(BTrek.getRBString("ASSAlive"));//9
        allStationColName.add(BTrek.getRBString("TCASSOpList"));//8
        createContent();
        pack();
        int frameWidth = AllStationStatusFrame.getWidth();
        int frameHeight = AllStationStatusFrame.getHeight();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
        EmpFrame = new EmpInsp();
    }
    /*********************************************
     *  init preparedStatement
     *********************************************/
    private void initialise(){
        try
        {
            psSelCurDetails = BTrek.getDB().getPreStat(selCurDetails);
            psSelStation = BTrek.getDB().getPreStat(selStation);
            psSelOpCode	= BTrek.getDB().getPreStat(selOpCode);
            psLogAllOut = BTrek.getDB().getPreStat(logAllOut);
            psClearAlive = BTrek.getDB().getPreStat(clearAlive);
            psLockstation = BTrek.getDB().getPreStat(Lockstation);
            psunLockstation = BTrek.getDB().getPreStat(unLockstation);
            psSelCheckStatus = BTrek.getDB().getPreStat(selCheckStatus);
        } 
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    /*********************************************
     *  Get CurDetails of production Line
     *********************************************/
    private void getCurDetails()
    {
        Vector curVec= new Vector();
        try{
//            psSelCurDetails.setString(1, BTrek.getIPAddress());
            psSelCurDetails.setString(1, BTrek.getProductionLine());
            curVec = BTrek.getDB().preQueryToVector(psSelCurDetails);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        for(int i=0; i<curVec.size(); i++)
        {
            prodLine=Integer.parseInt(((Vector)curVec.elementAt(i)).elementAt(0).toString());
            shift = Integer.parseInt(((Vector)curVec.elementAt(i)).elementAt(2).toString());
        }
    }
    /***************************************
     * Creating the components
     ***************************************/
    private void createContent (){
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = AllStationStatusFrame.getContentPane();
        contentPane.add(createAllStationPanel(), BorderLayout.CENTER);
    }
    /***************************************************
     * Creating createAllStationPanel
     ***************************************************/
    private JPanel createAllStationPanel(){
        //create and show database table
        AllStationDBTable = new JTable();
        AllStationDBTable.addMouseListener(this);
        AllStationDBSclPane = new JScrollPane(AllStationDBTable);
        AllStationDBSclPane.setPreferredSize(new Dimension(AllStationDBTWidth,AllStationDBTHeight));
        AllStationDBSclPane.setMinimumSize(new Dimension(AllStationDBTWidth,AllStationDBTHeight));
        AllStationDBSclPane.setBorder(new MatteBorder(0,1,1,1, Color.LIGHT_GRAY));
        AllStationDBSclPane.getViewport().setBackground(Color.WHITE);
        SMCUtility.displaySetting(AllStationDBTable);
        closeButton = createCloseButton();
        inspEmpButton = new JButton(BTrek.getRBString("SubMEmpInsp"));
        inspEmpButton.addActionListener(this);
        CheckHalfFullBtn = new JButton(BTrek.getRBString("CheckStatus"));
        CheckHalfFullBtn.addActionListener(this);
        //--------------------Refresh Button-------------------//
        //setup refreshing Action
        ActionListener refreshPerformer = new ActionListener() {
                                              public void actionPerformed(ActionEvent evt) {
                                                     update();
                                              }
                                          };
        refreshTimer = new javax.swing.Timer(5000, refreshPerformer);
        //------------ update Button ----------------------------//
        // ----------- create Button Bars -----------------------//
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixed(inspEmpButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(CheckHalfFullBtn);
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);
        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,5,5,5));
        // --------------- build the entire panel -------------
        FormLayout prodForm = new FormLayout("1dlu, F:P:G, 1dlu",
                                             "1dlu, F:P:G, 0dlu, P, 1dlu");
        CellConstraints cc = new CellConstraints();
        PanelBuilder prodFormBuilder = new PanelBuilder(prodForm);
        prodFormBuilder.add(AllStationDBSclPane, cc.xy(2,2));
        prodFormBuilder.add(buttonBar, cc.xy(2,4));
        JPanel overallPane = new JPanel(new BorderLayout());
        overallPane.add(prodFormBuilder.getPanel(), BorderLayout.CENTER);
        //--------, display the table, set the table config and settings
        displayStation();
        return overallPane;
    }
    /************************************************
     * Display Station								*
     ************************************************/
    private void displayStation(){
        try{
            psSelStation.setInt(1, prodLine);
            allStationTableVec = BTrek.getDB().preQueryToVector(psSelStation);
            for(int i=0; i < allStationTableVec.size(); i++){
                ((Vector)allStationTableVec.elementAt(i)).setElementAt(BTrek.getRBString("ClickButton"),9);
            }
        } catch (SQLException sqle) {
            try
            {
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                JOptionPane.showMessageDialog(null,"displayStation sql", BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                JOptionPane.showMessageDialog(null,"station \n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        MyTableModel curTM = new MyTableModel(allStationTableVec, allStationColName, false);
        curTM.setStartEditColumn(10);
        AllStationDBTable.setModel(curTM);
        AllStationDBTable.getTableHeader().setReorderingAllowed(false);
        //adjust the column width
        TableColumn column = null;
        TableColumnModel tcm = AllStationDBTable.getColumnModel();
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
       // color
        Vector altPosVec = new Vector();
        Vector redRowVec = new Vector();
        Vector emptyRowVec = new Vector();
        Vector redRowVec1 = new Vector();
        Vector redRowVec_R= new Vector();
        Vector redRowVec_B= new Vector();
        Vector redRowVec_G= new Vector();
        for(int j=0; j < AllStationDBTable.getRowCount(); j++){
            if(AllStationDBTable.getValueAt(j, 6).toString().equals("N")){
                emptyRowVec.add(new Integer(j));
                redRowVec.add(new Integer(j));
            }
       AllStationDBTable.setDefaultRenderer(String.class, new RedRowRenderer(redRowVec));
       AllStationDBTable.setDefaultRenderer(Integer.class, new RedRowRenderer(redRowVec, SwingConstants.CENTER));
       AllStationDBTable.setDefaultRenderer(String.class, new WhiteRowRenderer(emptyRowVec));
       AllStationDBTable.setDefaultRenderer(Integer.class, new WhiteRowRenderer(emptyRowVec, SwingConstants.CENTER));
       int [] widthSize = {30,80,80,160,160,60,60,80,60,80};
       
       for(int i=0; i < widthSize.length; i++){
            column = AllStationDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]);
             if(i==0){
                column.setCellRenderer(new RedRowRenderer(redRowVec, SwingConstants.CENTER));
            }
            else if((i==1)||(i==2)){
                if(AllStationDBTable.getValueAt(j, 6).toString().equals("Y"))
                    column.setCellRenderer(new WhiteRowRenderer(emptyRowVec, SwingConstants.CENTER));
                else
                    AllStationDBTable.setValueAt(" ", j, i);
            }
            else if(i==3)/*|| i==4)*/{
                 if(AllStationDBTable.getValueAt(j, 6).toString().equals("Y"))
                     column.setCellRenderer(new AllstnstatusDateTime(emptyRowVec));
                 else
                      AllStationDBTable.setValueAt(" ", j, 3);
            }
            else if(i==4 )/*|| i==4)*/{
                AllStationDBTable.setValueAt(" ", j, 4);
            }
            else if(i==5){
               if(AllStationDBTable.getValueAt(j, 5).toString().equals("L")){
                   redRowVec1.add(new Integer(j));
                   AllStationDBTable.setDefaultRenderer(String.class, new YellowRowRenderer(redRowVec1));
                   AllStationDBTable.setDefaultRenderer(Integer.class,new YellowRowRenderer(redRowVec1, SwingConstants.CENTER));
                   AllStationDBTable.setValueAt("Lock ", j, 5);
                   column.setCellRenderer(new YellowRowRenderer(redRowVec1, SwingConstants.CENTER));
               }
               if(AllStationDBTable.getValueAt(j, 5).toString().equals("F")){
                     redRowVec1.add(new Integer(j));
                     AllStationDBTable.setDefaultRenderer(String.class, new RedRowRenderer(redRowVec1));
                     AllStationDBTable.setDefaultRenderer(Integer.class, new RedRowRenderer(redRowVec1, SwingConstants.CENTER));
                     column.setCellRenderer(new RedRowRenderer(redRowVec1, SwingConstants.CENTER));
                     AllStationDBTable.setValueAt("Full", j, 5);
               }
               if(AllStationDBTable.getValueAt(j, 5).toString().equals("H")){
                      redRowVec_G.add(new Integer(j));
                      AllStationDBTable.setDefaultRenderer(String.class, new GreenRowRenderer(redRowVec_G));
                      AllStationDBTable.setDefaultRenderer(Integer.class,new GreenRowRenderer(redRowVec_G, SwingConstants.CENTER));
                      column.setCellRenderer(new GreenRowRenderer(redRowVec_G, SwingConstants.CENTER));
                      AllStationDBTable.setValueAt("Half", j, 5);
                }
                if(AllStationDBTable.getValueAt(j, 5).toString().equals("X")){
                   AllStationDBTable.setValueAt(" ", j, 5);
               }
               if(AllStationDBTable.getValueAt(j, 5).toString().equals("Help")){
                   redRowVec_R.add(new Integer(j));
                   AllStationDBTable.setDefaultRenderer(String.class, new RedRowRenderer(redRowVec_R));
                   AllStationDBTable.setDefaultRenderer(Integer.class,new RedRowRenderer(redRowVec_R, SwingConstants.CENTER));
                   AllStationDBTable.setValueAt("Help", j, 5);
                   column.setCellRenderer(new RedRowRenderer(redRowVec_R, SwingConstants.CENTER));
               }
               else if(AllStationDBTable.getValueAt(j, 5).toString().equals("Prayer")){
                       redRowVec_B.add(new Integer(j));
                       AllStationDBTable.setDefaultRenderer(String.class, new BlueRowRenderer(redRowVec_B,altPosVec));
                       AllStationDBTable.setDefaultRenderer(Integer.class,new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
                       AllStationDBTable.setValueAt("Prayer", j, 5);
                       column.setCellRenderer(new BlueRowRenderer(redRowVec_B,altPosVec,SwingConstants.CENTER));
               }
               else if(AllStationDBTable.getValueAt(j, 5).toString().equals("Break")){
                       redRowVec_B.add(new Integer(j));
                       AllStationDBTable.setDefaultRenderer(String.class, new BlueRowRenderer(redRowVec_B,altPosVec));
                       AllStationDBTable.setDefaultRenderer(Integer.class,new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
                       AllStationDBTable.setValueAt("Break", j, 5);
                       column.setCellRenderer(new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
               }
               else if(AllStationDBTable.getValueAt(j, 5).toString().equals("MC/Down")){
                       redRowVec_B.add(new Integer(j));
                       AllStationDBTable.setDefaultRenderer(String.class, new BlueRowRenderer(redRowVec_B,altPosVec));
                       AllStationDBTable.setDefaultRenderer(Integer.class,new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
                       AllStationDBTable.setValueAt("MC/Down", j, 5);
                       column.setCellRenderer(new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
               }
               else if(AllStationDBTable.getValueAt(j, 5).toString().equals("Idle")){
                       redRowVec_B.add(new Integer(j));
                       AllStationDBTable.setDefaultRenderer(String.class, new BlueRowRenderer(redRowVec_B,altPosVec));
                       AllStationDBTable.setDefaultRenderer(Integer.class,new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
                       AllStationDBTable.setValueAt("IDLE", j, 5);
                       column.setCellRenderer(new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
               }
            }
            else if(i==6){
                column.setCellRenderer(new LoginOutRenderer());
            }                
            else if(i==9){
                Click = new JButton(BTrek.getRBString("ClickButton"));
                column.setCellRenderer(new ButtonRenderer());
                column.setCellEditor(new ButtonEditor(new JCheckBox(), AllStationDBTable));
            }
            else if(i==8){
              column.setCellRenderer(new AliveRenderer());
             
            }
            else if(i==7){
                    Lock = new JButton(BTrek.getRBString("LockButton"));
                    column.setCellRenderer(new ButtonRenderer());
                    column.setCellEditor(new ButtonEditor(new JCheckBox(), AllStationDBTable));
                  if(AllStationDBTable.getValueAt(j, 7).toString().equals("L")){
                        AllStationDBTable.setValueAt("Lock", j, 7);
                    }
                  else
                  {
                      AllStationDBTable.setValueAt("", j, 7);
                  }
            }
          }
        }
    }
    /************************************************
     * Table Button Action 							*
     ************************************************/
    public void tableButtonAction(int row, int column){
        int selRow = AllStationDBTable.getSelectedRow();
        int selCol = AllStationDBTable.getSelectedColumn();
        Vector curOpVec= new Vector();

        if(row != selRow || column != selCol) //must be frome the selected cell, else quit
            return;
        String stID = (((Vector)allStationTableVec.elementAt(row)).elementAt(0).toString());
        try
        {
            psSelOpCode.setInt(1, prodLine);
            psSelOpCode.setString(2, stID);
            curOpVec = BTrek.getDB().preQueryToVector(psSelOpCode);
        }catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        if(curOpVec.size()!=0)
        {
            showOpTable(curOpVec, stID);
        }
    }
    public void showOpTable(Vector opVec, String station){
        if(opTabFrame == null){
            opTabFrame = new OpTable(opVec, station);
        }else
        {
            opTabFrame.showFrame(opVec, station);
        }
    }
    /***************************************************
     * ActionListener
     ***************************************************/
    public void actionPerformed(ActionEvent evt) {
    Object source = evt.getSource();
    if(source == refreshCB){
            //reset the refreshTimer
            System.out.println("Refresh Screen");
            refreshTimer.setDelay(getRefreshTime());
            refreshTimer.restart();
        }
        else if(source == inspEmpButton){
           //Display the selected row in the edit form
           	int selectedRow = AllStationDBTable.getSelectedRow();
                if(selectedRow >=0 ){
                   int EmpIDCol = 1;
                   String EmpIDValue = AllStationDBTable.getValueAt(selectedRow,EmpIDCol).toString();
                   java.util.Date curWkDateValue = new java.util.Date(BTrek.getWorkShift().getCurWkDate().getTime());
                   BTrek.getEmpInsp().allstnstatus_flag = true;
                   BTrek.getEmpInsp().searchEmpByDate(EmpIDValue, curWkDateValue);	
                }
        }
        else if(source == CheckHalfFullBtn){
            ChkHalfFull();                         
            }
     update();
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
    }

    public void mouseExited(MouseEvent evt) {
        Object source = evt.getSource();
    }

    public void mouseClicked(MouseEvent evt) {
        Object source = evt.getSource();
        int column = AllStationDBTable.getColumnModel().getColumnIndexAtX(evt.getX());
        int row    = evt.getY()/AllStationDBTable.getRowHeight(); 
        int columnnumber = 7;
        int viewlist = 9;
        int selectedRow = AllStationDBTable.getSelectedRow();
            if (evt.getClickCount()==2) {
               //Display the selected row in the edit form
                int EmpIDCol = 1;
                String EmpIDValue = AllStationDBTable.getValueAt(selectedRow,EmpIDCol).toString();
                System.out.println("SelectedRow = "+ selectedRow +" ,EmpIDCol " +EmpIDCol);
                java.util.Date curWkDateValue = new java.util.Date(BTrek.getWorkShift().getCurWkDate().getTime());
                BTrek.getEmpInsp().searchEmpByDate(EmpIDValue, curWkDateValue);				   
            }
             if(column==viewlist)
             {
                int EmpIDCol = 1;
                String EmpIDValue = AllStationDBTable.getValueAt(selectedRow,EmpIDCol).toString();
                System.out.println("SelectedRow = "+ selectedRow +" ,EmpIDCol " +EmpIDCol);
                java.util.Date curWkDateValue = new java.util.Date(BTrek.getWorkShift().getCurWkDate().getTime());
                BTrek.getEmpInsp().searchEmpByDate(EmpIDValue, curWkDateValue);	
             }
            if(column==columnnumber){
                String EmpIDValue = AllStationDBTable.getValueAt(selectedRow,7).toString();
                int stationID = selectedRow+1;
                String STNID = Integer.toString(stationID);
                System.out.println("SelectedRow = "+ selectedRow );
                AllStationDBTable.getSelectedColumn();
                try {
                 String lock_msg="";
                    if(lock_flag == true)
                    {
                        psLockstation.setString(1, BTrek.getProductionLine());
                        psLockstation.setString(2, STNID);
                        BTrek.getDB().preQueryToUpdateDB(psLockstation);
                        lock_msg="lock";
                        lock_flag=false;
                     }else{
                        psunLockstation.setString(1, BTrek.getProductionLine());
                        psunLockstation.setString(2, STNID);
                        BTrek.getDB().preQueryToUpdateDB(psunLockstation);
                        lock_msg="unlock";
                        lock_flag=true;
                    }
                    BTrek.gettcpclient().sendData(lock_msg+"="+STNID);
                    BTrek.gettcpclient().sendData("updatestation=1");
                    update();
             
                } catch (SQLException ex) {
                    Logger.getLogger(AllStationStatus.class.getName()).log(Level.SEVERE, null, ex);
        } 
    }
    }

    ActionListener monthYearScrollListener = new ActionListener() {
                public void actionPerformed(ActionEvent evt) {
                    
                }
            };
    /***********************
     * function that return the refreshing time
     ***********************/
    private int getRefreshTime(){
        int milliSecValue = 3600000;
        switch(refreshCB.getSelectedIndex()){
        case 0:
            milliSecValue = 60;
            break;
        case 1:
            milliSecValue = 600000;//600000
            break;
        case 2:
            milliSecValue = 1200000;//1200000
            break;
        case 3:
            milliSecValue = 1800000;//1800000
            break;
        case 4:
            milliSecValue = 3600000;
            break;
        default:
            milliSecValue = 60;
            break;
        }
        return milliSecValue;
    }
    /************************************************
     * Create close button
     ************************************************/
    private JButton createCloseButton () {
        JButton CloseButton = new JButton(BTrek.getRBString("CloseButton"));
        CloseButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                              AllStationStatusFrame.setVisible(false);
                                              refreshTimer.stop();
                                              BTrek.getEmpInsp().dispose();
                                          }
                                      });
        return CloseButton;
    }
     private JButton createClickButton () {
        JButton ClickButton = new JButton(BTrek.getRBString("ClickButton"));
        ClickButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                              AllStationStatusFrame.setVisible(false);
                                              refreshTimer.stop();
                                          }
                                      });
        return ClickButton;
    }
    /**************************************************
     * Attendance Printout
     **************************************************/
     public void printAttend(){
            String GlobalVarName = "";
            String GlobalVarValue = "";
            try{
            String SETUP_FILE_NAME = BTrek.globalsetting();
            //read the global setting file to initialise the database IP address
            File setupFile = new File(SETUP_FILE_NAME);
            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);
                  while ((newLine = br.readLine()) != null) {
                    if(newLine.trim().equals("")){
                    } else if(newLine.charAt(0) == '/'){
                    } else{
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        GlobalVarName = token.nextToken();
                        GlobalVarName = GlobalVarName.trim();
                        if(GlobalVarName.equals("EMP_IN_OUT")){
                            GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                        }
                    }
                }
                 br.close();
                fr.close(); 
            }
            }catch (Exception ex){
	     	System.out.println(ex);
	     }	
     	try{
                String EmpLogQueryStr = "Select DTSTAMP, PRODLINE, SHIFT, "+
				"EMPID, EMPID, "+
				"STATIONID, STATUS, WORKDATE "+
				"FROM EMP_IN_OUT "+
				"WHERE DTSTAMP='"+BTrek.getWorkShift().getCurWkDate()+"' ";
                String emp_name = "SELECT LEDNAME FROM EMP WHERE EMPID = ? ";
                     
		PreparedStatement psEmpLogQuery = BTrek.getDB().getPreStat(EmpLogQueryStr);
		PreparedStatement psemp_name = BTrek.getMasterDB().getPreStat(emp_name);		     	
	     	//print into the attendance file
	        SimpleDateFormat DateTimeFormatter = new SimpleDateFormat();
	        SimpleDateFormat SingleDateFormatter = new SimpleDateFormat();
	        String dateLogFormat = "dd/MM/yyyy HH:mm";
	        String dateOnlyFormat = "dd/MM/yyyy";
	        String fileFormat = "yyyyMMdd_HHmm";
	        DateTimeFormatter.applyPattern(fileFormat);
		SingleDateFormatter.applyPattern(dateOnlyFormat);
		
		String attendFileName = "ProdLine_"+ BTrek.getProductionLine()+"_"+
	        DateTimeFormatter.format(new java.util.Date(System.currentTimeMillis())) +".csv";
	
	        String attendDirName = GlobalVarValue;  
                
	        if(!((attendDirName.endsWith("\\")) ||
	                (attendDirName.endsWith("/")) )){
	            attendDirName = attendDirName + "/Attendance/";
	        }
	        else{
	            attendDirName = attendDirName + "Attendance/";
	        }
		File attendFile = new File(attendFileName);
		File attendDir = new File(attendDirName);
	        //create new directory if it doesn't exist
	        if(!attendDir.isDirectory()){
	            if(!attendDir.mkdir()){
	                System.out.println("Error creating attendance directory!");
	                return;
	            }
	        }
	        attendFileName = attendDirName + attendFileName;
	        FileWriter fw = new FileWriter(attendFileName);
	        BufferedWriter bw = new BufferedWriter(fw);
		DateTimeFormatter.applyPattern(dateLogFormat);
	     	bw.write("Record Date/Time: "+DateTimeFormatter.format(new java.util.Date(System.currentTimeMillis())));
	        bw.newLine();
	        bw.write("WorkDate,ProdLine,Shift,EmpID,LEDName,Station,LogType,LogTime");
	        bw.newLine();
	     	Vector EmpLogVec = BTrek.getDB().preQueryToVector(psEmpLogQuery);
	     	if(EmpLogVec != null){	     
		     	for(int i=0; i < EmpLogVec.size(); i++){
					Vector curRow = (Vector)EmpLogVec.elementAt(i);
                                        String empid = curRow.elementAt(3).toString();
                                        String empname="";
                                        psemp_name.setString(1, empid);
                                        ResultSet rs_empname = psemp_name.executeQuery();
                                        while(rs_empname.next()){
                                            empname=rs_empname.getString("LEDNAME");
                                        }rs_empname.close();
                                        curRow.setElementAt(empname, 4);
					int lastElementIndex = curRow.size() - 1;
					for(int j=0; j < curRow.size(); j++){
						if(j==0){ //curWkDate
							bw.write("\""+SingleDateFormatter.format((java.util.Date)curRow.elementAt(j))+"\"");
						}	
						else if(j== lastElementIndex){ //LogTime
							bw.write("\""+DateTimeFormatter.format((java.util.Date)curRow.elementAt(j))+"\"");							
						}
						else{
							bw.write("\""+curRow.elementAt(j).toString()+"\"");
						}											
						if(j != lastElementIndex){
							bw.write(",");
						}						
					}		     		
		     		bw.newLine();
		     	}
	     	}
	     	bw.flush();
	     	bw.close();
                JOptionPane.showMessageDialog(null,BTrek.getRBString("saveTo")+attendFileName, BTrek.getRBString("Message"), 1);
                String delete_empinout = "DELETE FROM EMP_IN_OUT "+
				" WHERE DTSTAMP!='"+BTrek.getWorkShift().getCurWkDate()+"' ";
                PreparedStatement psdelete_empinout = BTrek.getDB().getPreStat(delete_empinout);
                BTrek.getDB().preQueryToUpdateDB(psdelete_empinout);
	     } catch (Exception ex){
	     	System.out.println(ex);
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
       try 
       {       
           icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
       } 
       catch (IOException ex) {
            Logger.getLogger(AllStationStatus.class.getName()).log(Level.SEVERE, null, ex);
       }
       setIconImage(icon);
       displayStation();

       AllStationStatusFrame.show();
       if(AllStationStatusFrame.getState() == Frame.ICONIFIED){
            AllStationStatusFrame.setState(Frame.NORMAL);
       }
       AllStationStatusFrame.toFront();
       refreshTimer.start();
    }

    public void update(){
        //check if the frame is visible before refresh it
        if(AllStationStatusFrame.isShowing()){
            displayStation();
        }
    }
    
    private void ChkHalfFull(){
        int selectedRow = AllStationDBTable.getSelectedRow();
		if(selectedRow >=0 ){
                    int StnIDCol = 0;
                    String Status="";
                    String StnID = AllStationDBTable.getValueAt(selectedRow,StnIDCol).toString();
                    BTrek.gettcpclient().sendData("Station="+StnID);
                    try {
                        psSelCheckStatus.setInt(1, prodLine);
                        psSelCheckStatus.setString(2, StnID);
                        ResultSet rs= psSelCheckStatus.executeQuery(); 
                        while(rs.next()){
                            Status = rs.getString("ALLSTNSTATUS");
                        }rs.close();
                    } catch (SQLException ex) {
                        Logger.getLogger(AllStationStatus.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
    }

    @Override
    public void windowOpened(WindowEvent e) {
    }

    @Override
    public void windowClosing(WindowEvent e) {
        BTrek.getEmpInsp().dispose();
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
        BTrek.getAllStationStatus().setAlwaysOnTop(false);
    }

    @Override
    public void windowDeactivated(WindowEvent e) {
    }
}

/*******************************************
 *		ButtonEditor						*
 *******************************************/

class ButtonRenderer extends JButton implements TableCellRenderer {
    ButtonRenderer() {
        setOpaque(true);
    }
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        if (isSelected) {
            setForeground(table.getSelectionForeground());
            setBackground(table.getSelectionBackground());
        } else{
            setForeground(table.getForeground());
            setBackground(UIManager.getColor("Button.background"));
        }
        setText( (value ==null) ? "" : value.toString() );
        return this;
    }
}
/*******************************************
 *		ButtonEditor						*
 *******************************************/
class ButtonEditor extends DefaultCellEditor {
    protected JButton button;
    private String    label;
    private boolean   isPushed;
    private JTable localTable;
    
    public ButtonEditor(JCheckBox checkBox, JTable table) {
        super(checkBox);
        int delay=3000;
        localTable = table;
        button = new JButton();
        button.setOpaque(true);
        ActionListener buttonaction = new ActionListener() {
                                          public void actionPerformed(ActionEvent evt) {
                                              int selRow = localTable.getSelectedRow();
                                              int selCol = localTable.getSelectedColumn();
                                              fireEditingStopped();
                                          }
                                      };
        button.addActionListener(buttonaction);
    }

    public Component getTableCellEditorComponent(JTable table, Object value,
        boolean isSelected, int row, int column) {
        if (isSelected) {
            button.setForeground(table.getSelectionForeground());
            button.setBackground(table.getSelectionBackground());
        } else{
            button.setForeground(table.getForeground());
            button.setBackground(table.getBackground());
        }
        label = (value ==null) ? "" : value.toString();
        button.setText( label );
        isPushed = true;
        return button;
    }

    public Object getCellEditorValue() {
        if (isPushed)  {
        }
        isPushed = false;
        return new String( label ) ;
    }

    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }

    protected void fireEditingStopped() {
        super.fireEditingStopped();
    }
}
