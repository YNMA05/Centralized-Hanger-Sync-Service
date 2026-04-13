/*********************************************************
 * Created by Singapore Machinery
 * Date: July 2004
 *
 * Modified By Su Su 
 * Date: 14 Sep 2012
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Display Station Status by Production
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
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class StationStatusByProduction extends JFrame
            implements ActionListener
{ 
    //internal field

    //******** GUI variable
    JFrame ProductionStatusIFrame;

    JScrollPane AllProductionDBSclPane;
    JTable AllProductionDBTable;

    static int tableWidth = 300;
    static int tableHeight = 400;

    JScrollPane StationStatusDBSclPane;
    JTable StationStatusDBTable;

    JButton closeButton;
    javax.swing.Timer refreshTimer;
    static final String [] refreshRateValue =
        {"10 "+BTrek.getRBString("TimeMin"),
         "20 "+BTrek.getRBString("TimeMin"),
         "30 "+BTrek.getRBString("TimeMin"),
         "1 "+BTrek.getRBString("TimeHr")};

    JButton refreshProdButton;
    JComboBox refreshCB;
    JButton largeRefreshProdButton;

    String moNo;
    String color;
    String size;
    String prodid;
    JTextField moTxt,designTxt,colorTxt,sizeTxt,setIDTxt,setsizeTxt,dsnTxt;
    JLabel RGBL;

    String selStation   =  "SELECT SA.SEQNO, SA.OPCODE, STA.STATIONID, STA.EMPID, STA.LEDNAME, "+
                              "STA.LOGINTIME, STA.LOGOUTTIME,STA.LOGINSTATUS, STA.ALIVE, "+
                              "STA.MACHREPAIR from STATIONASSIGN SA, "+
                              "STATION STA WHERE SA.PRODID=? AND STA.STATIONID=SA.STATIONID "+
                              "AND STA.PRODLINE=? AND STA.PRODLINE = SA.PRODLINE ORDER BY SA.SEQNO ";

//    String selCurDetails  =  "SELECT PRODLINE, CAST(CURWKDATE AS DATETIME), CURSHIFT FROM SETUP "+
//                              "WHERE IPADDRESS=? AND PRODLINE=? ";
    String selCurDetails  =  "SELECT PRODLINE, CAST(CURWKDATE AS DATETIME), CURSHIFT FROM SETUP "+
                              "WHERE PRODLINE=? ";

    String selOpCode =  "SELECT SA.DESIGNCODE, SA.OPCODE, OP.DESCRIPTION FROM STATIONASSIGN SA, "+
                          "OPERATION OP WHERE SA.PRODLINE=? AND SA.STATIONID=? AND OP.OPCODE= SA.OPCODE"; //not use

    String selProduction =  "SELECT P.MONO, P.DESIGNCODE, P.DESIGNCOLOR,C.RGB, P.ARTICLESIZE,P.SETID,P.SETSIZE,P.DESIGNID FROM "+
                             "PRODUCTION P, Color_DB C WHERE STATUS=? and P.DESIGNCOLOR=C.Color ";//and P.Prodline=?";
     String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE,DESIGNID, OrderQtty FROM BKProduction WHERE DESIGNSIZE=? "; 
    static PreparedStatement psSelStation;
    static PreparedStatement psSelCurDetails;

    static PreparedStatement psSelProduction;
    static PreparedStatement psbkProd;

    Vector designStatusColName;
    Vector designStatusTableVec;

    Vector stationStatusColName;
    Vector stationStatusTableVec;

    java.sql.Date curWkDate;
    int prodLine=0;
    int shift=0;
    //constructor
    public StationStatusByProduction(){

        super(BTrek.getRBString("SSPFrameTitle"));
        ProductionStatusIFrame = this;
        // init preparedstatement
        initialiase();
        // get curDetails for production line
        getCurDetails();

        designStatusColName = new Vector();
        designStatusColName.add(BTrek.getRBString("TCMONo"));
        designStatusColName.add(BTrek.getRBString("TCMODesign"));
        designStatusColName.add(BTrek.getRBString("TDsnColor"));
        designStatusColName.add(" ");
        //designStatusColName.add(BTrek.getRBString("TCCSDBSize"));
        designStatusColName.add(BTrek.getRBString("TArticleSize"));
        designStatusColName.add(BTrek.getRBString("SDBCodeShort"));
        designStatusColName.add(BTrek.getRBString("SsizeDBCodeShort"));
         designStatusColName.add("DesignID");

        stationStatusColName = new Vector();
        stationStatusColName.add(BTrek.getRBString("TCDSDBSeq"));
        stationStatusColName.add(BTrek.getRBString("TCODBOpCode"));
        stationStatusColName.add(BTrek.getRBString("TCELStn"));
        stationStatusColName.add(BTrek.getRBString("TCELEmpID"));
        stationStatusColName.add(BTrek.getRBString("TCEDBLEDNameS"));
        stationStatusColName.add(BTrek.getRBString("TCELLoginTime"));
        stationStatusColName.add(BTrek.getRBString("TCELLogoutTime"));
        stationStatusColName.add(BTrek.getRBString("TCASSStatus"));
        createContent();
        pack();

        int frameWidth = ProductionStatusIFrame.getWidth();
        int frameHeight = ProductionStatusIFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }

    /*********************************************
     *  init preparedStatement
     *********************************************/
    private void initialiase(){
        try{
            psSelCurDetails = BTrek.getDB().getPreStat(selCurDetails);
            psSelStation    = BTrek.getDB().getPreStat(selStation);
            psSelProduction	  = BTrek.getMasterDB().getPreStat(selProduction);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);//static PreparedStatement psbkProd;
        } catch (Exception ex){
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
           // psSelCurDetails.setString(1, BTrek.getIPAddress());
            psSelCurDetails.setString(1, BTrek.getProductionLine());
            
            curVec = BTrek.getDB().preQueryToVector(psSelCurDetails);
        }catch (SQLException sqle) {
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
        Container contentPane = ProductionStatusIFrame.getContentPane();
        JPanel leftPane = new JPanel(new BorderLayout());
        leftPane.add(createProductionPanel(), BorderLayout.CENTER);

        JPanel rightPane = new JPanel(new BorderLayout());
        rightPane.add(createStationStatusPanel(), BorderLayout.CENTER);

        contentPane.add(leftPane, BorderLayout.WEST);
        contentPane.add(rightPane, BorderLayout.CENTER);
        AllProductionDBTableAction();
        displayStation();
    }
    /***************************************************
     * Creating createProductionPanel
     ***************************************************/
    private JPanel createProductionPanel(){
        JPanel allProductionPane= new JPanel(new BorderLayout());

        //create and show database table
        AllProductionDBTable = new JTable();

        AllProductionDBSclPane = new JScrollPane(AllProductionDBTable);
        AllProductionDBSclPane.setPreferredSize(new Dimension(400,tableHeight));
        AllProductionDBSclPane.setMinimumSize(new Dimension(400,tableHeight));
        AllProductionDBSclPane.setBorder(new MatteBorder(0,1,1,1, Color.LIGHT_GRAY));
        AllProductionDBSclPane.getViewport().setBackground(Color.WHITE);

        allProductionPane.add(AllProductionDBSclPane, BorderLayout.CENTER);
        //--------, display the table, set the table config and settings
        displayProduction();

        return allProductionPane;
    }

    /***************************************************
     * Creating createStationStatusPanel
     ***************************************************/
    private JPanel createStationStatusPanel(){
        JPanel stationStatusPane= new JPanel(new BorderLayout());

        moTxt= new JTextField(10);
        moTxt.setEditable(false);

        designTxt= new JTextField(10);
        designTxt.setEditable(false);

        colorTxt= new JTextField(8);
        colorTxt.setEditable(false);

        sizeTxt= new JTextField(8);
        sizeTxt.setEditable(false);
        setIDTxt = new JTextField(10);
        setIDTxt.setEditable(false);
        setsizeTxt = new JTextField(10);
        setsizeTxt.setEditable(false);
         dsnTxt = new JTextField(10);
        dsnTxt.setEditable(false);
        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);

        FormLayout prodInfoForm = new FormLayout("5dlu, R:P, 2dlu, R:P, 5dlu, "+  // first set
                                  "R:P, 2dlu, R:P, 5dlu, R:P, 2dlu, "+            // second set
                                  "R:P, 1dlu, F:14dlu, 5dlu,"+                 // third set
                                  "R:P, 2dlu, R:P, 5dlu",                  // fourth set
                                  "3dlu, F:P, 3dlu, F:P, 3dlu");
        PanelBuilder prodInfoBuilder = new PanelBuilder(prodInfoForm);
        CellConstraints cc = new CellConstraints();

        prodInfoBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        prodInfoBuilder.add(moTxt, cc.xy(4,2));
        prodInfoBuilder.addLabel(BTrek.getRBString("MODesign"), cc.xy(6,2));
        prodInfoBuilder.add(designTxt, cc.xy(8,2));
        prodInfoBuilder.addLabel(BTrek.getRBString("CSDBColor"), cc.xy(10,2));
        prodInfoBuilder.add(colorTxt, cc.xy(12,2));
        // prodInfoBuilder.addLabel("DesignID", cc.xy(14,2));
        //prodInfoBuilder.add(dsnTxt, cc.xy(14,4));
        prodInfoBuilder.add(RGBL, cc.xy(14,2));
        prodInfoBuilder.addLabel(BTrek.getRBString("CSDBSize"), cc.xy(10,4));
        prodInfoBuilder.add(sizeTxt, cc.xy(12,4));
        prodInfoBuilder.add(setIDTxt, cc.xy(4,4));
        prodInfoBuilder.addLabel(BTrek.getRBString("SDBCodeShort"), cc.xy(2,4));
        prodInfoBuilder.add(setsizeTxt, cc.xy(8,4));
        prodInfoBuilder.addLabel(BTrek.getRBString("SsizeDBCodeShort"), cc.xy(6,4));
        JPanel prodInfoBar = prodInfoBuilder.getPanel();
        prodInfoBar.setBorder(new EmptyBorder(5,5,5,5));

        //create and show database table
        StationStatusDBTable = new JTable();

        StationStatusDBSclPane = new JScrollPane(StationStatusDBTable);
        StationStatusDBSclPane.setPreferredSize(new Dimension(650,400));
        StationStatusDBSclPane.setMinimumSize(new Dimension(650,400));
        StationStatusDBSclPane.setBorder(new MatteBorder(1,1,1,1, Color.LIGHT_GRAY));
        StationStatusDBSclPane.getViewport().setBackground(Color.WHITE);

        stationStatusPane.add(StationStatusDBSclPane, BorderLayout.CENTER);
        //--------, display the table, set the table config and settings

        SMCUtility.displaySetting(StationStatusDBTable);
        closeButton = createCloseButton();

        //--------------------Refresh Button-------------------//

        refreshCB = new JComboBox(refreshRateValue);
        refreshCB.setSelectedIndex(3);

        //setup refreshing Action
        ActionListener refreshPerformer = new ActionListener() {
                                              public void actionPerformed(ActionEvent evt) {
                                                  //System.out.println("refreshStart");
                                                  displayProduction();
                                                  displayStation();
                                              }
                                          };

        refreshTimer = new javax.swing.Timer(getRefreshTime(), refreshPerformer);
        refreshCB.addActionListener(this);
        //------------ update Button ----------------------------//

        largeRefreshProdButton = new JButton(BTrek.getRBString("UpdViewButton"));
        largeRefreshProdButton.addActionListener(this);

        // ----------- create Button Bars -----------------------

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(new JLabel(BTrek.getRBString("RfRateButton")));
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(refreshCB);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(largeRefreshProdButton);
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);

        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,5,5,5));

        // --------------- build the entire panel -------------
        FormLayout prodForm = new FormLayout("1dlu, F:P:G, 1dlu",
                                             "1dlu, F:P:G, 0dlu, P, 1dlu");
        CellConstraints cc1 = new CellConstraints();
        PanelBuilder prodFormBuilder = new PanelBuilder(prodForm);

        prodFormBuilder.add(StationStatusDBSclPane, cc1.xy(2,2));
        prodFormBuilder.add(buttonBar, cc1.xy(2,4));

        JPanel prodPane = new JPanel(new BorderLayout());
        prodPane.add(prodInfoBar, BorderLayout.CENTER);

        JPanel overallPane = new JPanel(new BorderLayout());
        overallPane.add(prodPane, BorderLayout.NORTH);
        overallPane.add(prodFormBuilder.getPanel(), BorderLayout.CENTER);

        return overallPane;
    }

    /************************************************
     * Display displayProduction         			*
     ************************************************/

    private void displayProduction(){
        int colorCol = 3;
        try{
            psSelProduction.setString(1, "NEW");
            designStatusTableVec = BTrek.getMasterDB().preQueryToVector(psSelProduction);

            int RGBValue = 0;
            for(int i=0; i < designStatusTableVec.size(); i++){
                RGBValue = Integer.parseInt(((Vector)designStatusTableVec.elementAt(i)).elementAt(colorCol).toString());
                Color newColor = new Color(RGBValue);
                ((Vector)designStatusTableVec.elementAt(i)).setElementAt(newColor,colorCol);
            }

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }

        MyTableModel prodDataTM = new MyTableModel(designStatusTableVec, designStatusColName);
        AllProductionDBTable.setModel(prodDataTM);

        AllProductionDBTable.setDefaultRenderer(Color.class, new ColorRenderer(true));
        AllProductionDBTable.getTableHeader().setReorderingAllowed(false);

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {100,100,80,40,80,80,80,80};
        for(int i=0; i < widthSize.length; i++){
            column = AllProductionDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]);
        }
    }
    /***************************************************
     * ActionListener
     ***************************************************/

    public void actionPerformed(ActionEvent evt) {
        BTrek.getStationStatusByProduction().setAlwaysOnTop(false);
        Object source = evt.getSource();
        if(source == largeRefreshProdButton){
            update();
        } else if(source == refreshCB){
            //reset the refreshTimer
            refreshTimer.setDelay(getRefreshTime());
            refreshTimer.restart();
        }
    }

    /*******************************************
     * All Production Table Action
     *******************************************/

    private void AllProductionDBTableAction(){

        //set table single selectionMode
        AllProductionDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        ListSelectionModel mainRowSM = AllProductionDBTable.getSelectionModel();
        mainRowSM.addListSelectionListener(new ListSelectionListener() {
                                               public void valueChanged(ListSelectionEvent le) {
                                                   int selectedRow;
                                                   ListSelectionModel lsm = (ListSelectionModel)le.getSource();

                                                   if (le.getValueIsAdjusting()) {
                                                       // //System.out.println("values is changing");
                                                       return;
                                                   }

                                                   if (lsm.isSelectionEmpty()) {
                                                       //JptionPane.showMessageDialog(null,"No rows selected");
                                                       displayStation();
                                                   }
                                                   else {
                                                       //Display the selected row in the edit form
                                                       selectedRow = AllProductionDBTable.getSelectedRow();
                                                       int moCol = 0;
                                                       int designCol = 1;
                                                       int colorCol = 2;
                                                       int RGBCol = 3;
                                                       int sizeCol = 4;
                                                      
                                                       String combinesize="";
                                                       if(AllProductionDBTable.getValueAt(selectedRow,5).toString().equals("")&&AllProductionDBTable.getValueAt(selectedRow,6).toString().equals(""))
                                                            combinesize = AllProductionDBTable.getValueAt(selectedRow,4).toString();
                                                       else
                                                            combinesize = AllProductionDBTable.getValueAt(selectedRow,5).toString()+AllProductionDBTable.getValueAt(selectedRow,6).toString()
                                                                    +AllProductionDBTable.getValueAt(selectedRow,4).toString()+AllProductionDBTable.getValueAt(selectedRow,1).toString()
                                                                    +AllProductionDBTable.getValueAt(selectedRow,7).toString();
                                                       moNo	= AllProductionDBTable.getValueAt(selectedRow,moCol).toString();
                                                       String design= AllProductionDBTable.getValueAt(selectedRow,designCol).toString();
                                                       color	= AllProductionDBTable.getValueAt(selectedRow,colorCol).toString();
                                                       size	= combinesize;//AllProductionDBTable.getValueAt(selectedRow,sizeCol).toString();

                                                       moTxt.setText(moNo);
                                                       designTxt.setText(design);
                                                       colorTxt.setText(color);
                                                       RGBL.setBackground((Color)AllProductionDBTable.getValueAt(selectedRow,RGBCol));
                                                       sizeTxt.setText(size);
                                                       setsizeTxt.setText(AllProductionDBTable.getValueAt(selectedRow,6).toString());
                                                       setIDTxt.setText(AllProductionDBTable.getValueAt(selectedRow,5).toString());
                                                        dsnTxt.setText(AllProductionDBTable.getValueAt(selectedRow,7).toString());
                                                       //System.out.println("moNo: "+moNo+"; color:"+color+"; size"+size);
                                                       displayStation();
                                                   }
                                               }
                                           });
    }

    /************************************************
     * Display displayStation         			   *
     ************************************************/

    private void displayStation(){
        String pid=moNo+color+size;
        if(!pid.equals(""))
        {
            try{
                psSelStation.setString(1, pid);
                psSelStation.setInt(2, prodLine);
                stationStatusTableVec = BTrek.getDB().preQueryToVector(psSelStation);

                StationStatusDBTable.setDefaultRenderer(java.sql.Timestamp.class, new SMRTDateTimeRenderer());
                MyTableModel curTM = new MyTableModel(stationStatusTableVec, stationStatusColName);
                TableSorter sorter = new TableSorter(curTM);
                StationStatusDBTable.setModel(sorter);
                sorter.addMouseListenerToHeaderInTable(StationStatusDBTable);

            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            }
        }
        StationStatusDBTable.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        //adjust the column width
        TableColumn column = null;
        TableColumnModel tcm = StationStatusDBTable.getColumnModel();
        

        Vector redRowVec = new Vector();
         Vector emptyRowVec = new Vector();
        for(int i=0; i < StationStatusDBTable.getRowCount(); i++){
            if(StationStatusDBTable.getValueAt(i, 7).toString().equals("N")){
                redRowVec.add(new Integer(i));
                emptyRowVec.add(new Integer(i));
            }
        }

        StationStatusDBTable.setDefaultRenderer(String.class, new RedRowRenderer(redRowVec, SwingConstants.CENTER));
        StationStatusDBTable.setDefaultRenderer(Integer.class, new RedRowRenderer(redRowVec, SwingConstants.CENTER));
       
        StationStatusDBTable.setDefaultRenderer(String.class, new WhiteRowRenderer(emptyRowVec));
        StationStatusDBTable.setDefaultRenderer(Integer.class, new WhiteRowRenderer(emptyRowVec, SwingConstants.CENTER));

        int [] widthSize = {30,90,40,90,90,170,170,60};
        for(int i=0; i < widthSize.length; i++){
            column = StationStatusDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
             if(i==0 || i==1||i==2){
                column.setCellRenderer(new RedRowRenderer(redRowVec));
            }
            if(i==3 || i==4){
                column.setCellRenderer(new WhiteRowRenderer(emptyRowVec));
            }
            if(i==5 || i==6)
            {
                column.setCellRenderer(new AllstnstatusDateTime(emptyRowVec));
            }

            else if(i==7)
            {
                column.setCellRenderer(new LoginOutRenderer());
            }
            else if(i==8)
            {
                column.setCellRenderer(new MachineDownRenderer());
            }
        }
    }
    /************************************************
     * Create close button
     ************************************************/
    private JButton createCloseButton () {
        JButton CloseButton = new JButton(BTrek.getRBString("CloseButton"));
        CloseButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                              ProductionStatusIFrame.setVisible(false);
                                              refreshTimer.stop();
                                          }
                                      });
        return CloseButton;
    }
    /***********************
     * function that return the refreshing time
     ***********************/
    private int getRefreshTime(){

        //String [] refreshRateValue = {"10 Min", "20 Min", "30 Min", "1 Hour"};
        int milliSecValue = 3600000;

        switch(refreshCB.getSelectedIndex()){
        case 0:
            milliSecValue = 600000;
            break;
        case 1:
            milliSecValue = 1200000;
            break;
        case 2:
            milliSecValue = 1800000;
            break;
        case 3:
            milliSecValue = 3600000;
            break;
        default:
            milliSecValue = 3600000;
            break;
        }
        return milliSecValue;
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
            Logger.getLogger(StationStatusByProduction.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        displayProduction();
        displayStation();
        ProductionStatusIFrame.show();
        if(ProductionStatusIFrame.getState() == Frame.ICONIFIED){
            ProductionStatusIFrame.setState(Frame.NORMAL);
        }
        ProductionStatusIFrame.toFront();
        refreshTimer.start();
    }
    public void update(){
        //check Alive
        //check if the frame is visible before refresh it
        if(ProductionStatusIFrame.isShowing()){
            displayStation();
        }
    }
}


