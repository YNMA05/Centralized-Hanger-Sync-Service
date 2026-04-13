// $Id: Pay.java,v 1.6 2006/02/06 03:17:26 mtwong Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 17 July 2003
 *
 * SMC prototype
 *********************************************************/
package com.smartmrt.main.database;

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
import com.jgoodies.swing.panels.SimpleInternalFrame;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class Pay extends JFrame
            implements ActionListener, WindowListener
{
    JFrame payFrame;
    JFrame DayPayPalletIFrame;
    JDesktopPane parentDesktopPane;
    SimpleInternalFrame dayPayPanel, skillPayPanel;
    JTable dayPayDBTable, skillPayDBTable;
    JScrollPane dayPayDBSclPane, skillPayDBSclPane;
    //Display components
    static int H_GAP = 8;
    static int V_GAP = 8;
    static int dayPayDBTWidth = 300;
    static int dayPayDBTHeight = 440;
    static int skillPayDBTWidth = 300;
    static int skillPayDBTHeight = 440;
    JTextField shiftTxt, dayTxt, normalTxt, overTimeTxt;
    JButton editDayPayButton, prevDayPayButton, nextDayPayButton;
    JButton updateDayPayButton, cancelDayPayButton;
    JTextField skillTxt, skillDescTxt, payRateTxt, extraPayTxt;
    JButton editSkillPayButton, prevSkillPayButton, nextSkillPayButton;
    JButton updateSkillPayButton, cancelSkillPayButton;
    JButton printButton;
    JButton exitButton;
    //database variable
    Vector dayPayData, dayPayColName;
    Vector skillPayData, skillPayColName;
    static String selDayPayDB = "SELECT Shift, DayOfWeek, Normal, OverTime, OffDayFlag "+
                                "FROM PAYCAT ORDER BY OrderIndex, Shift";
    
    static String updDayPayDB = "UPDATE PAYCAT SET "+
                                "Normal=?, OverTime=? "+
                                "WHERE DayOfWeek=? AND Shift=?";

    static String selSkillPayDB = "SELECT SkillLevel, SkillDesc, PercentDev, DailyBonus "+
                                  "FROM SKILLPAY ORDER BY SkillLevel";

    static String updSkillPayDB = "UPDATE SKILLPAY SET "+
                                  "SkillDesc=?, PercentDev=?, DailyBonus=? "+
                                  "WHERE SkillLevel=?";

    static PreparedStatement psDayPaySel;
    static PreparedStatement psDayPayUpd;
    static PreparedStatement psSkillPaySel;
    static PreparedStatement psSkillPayUpd;
    //others
    Border editFormPadding, buttonPadding;
    static String emptyStr = "";
    //constructor
    public Pay(){
        super(BTrek.getRBString("PDBFrameTitle"));
        payFrame = this;
        this.addWindowListener(this);
        initVariables();
        createContent();
        pack();
        int frameWidth = payFrame.getWidth();
        int frameHeight = payFrame.getHeight();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2 - 15;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }

    private void initVariables(){
        dayPayColName= new Vector();
        dayPayColName.add(BTrek.getRBString("TCPDBShift"));
        dayPayColName.add(BTrek.getRBString("TCPDBDOW"));
        dayPayColName.add(BTrek.getRBString("TCPDBNTRate"));
        dayPayColName.add(BTrek.getRBString("TCPDBOTRate"));
        dayPayColName.add(BTrek.getRBString("TCPDBOffDay"));

        skillPayColName= new Vector();
        skillPayColName.add(BTrek.getRBString("TCPDBSklLvl"));
        skillPayColName.add(BTrek.getRBString("TCPDBSklDesc"));
        skillPayColName.add(BTrek.getRBString("TCPDBSklRate"));
        skillPayColName.add(BTrek.getRBString("TCPDBDayBonus"));

        editFormPadding = new CompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,
                            Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(8,8,8,8));
        buttonPadding = BorderFactory.createEmptyBorder(8,8,8,8);

        try{
            psDayPaySel = BTrek.getMasterDB().getPreStat(selDayPayDB);
            psDayPayUpd = BTrek.getMasterDB().getPreStat(updDayPayDB);
            psSkillPaySel = BTrek.getMasterDB().getPreStat(selSkillPayDB);
            psSkillPayUpd = BTrek.getMasterDB().getPreStat(updSkillPayDB);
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
        Container contentPane = payFrame.getContentPane();
        JPanel payPane = new JPanel();
        payPane.setLayout(new GridLayout(1,3));
        payPane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,0,H_GAP));

        //created dayPay and skillPay panel
        dayPayPanel();
        skillPayPanel();

        JPanel dayPayBorderPane = new JPanel();
        dayPayBorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,H_GAP));
        dayPayBorderPane.setLayout(new BorderLayout());
        dayPayBorderPane.add(dayPayPanel, BorderLayout.CENTER);

        JPanel skillPayBorderPane = new JPanel();
        skillPayBorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        skillPayBorderPane.setLayout(new BorderLayout());
        skillPayBorderPane.add(skillPayPanel, BorderLayout.CENTER);

        payPane.add(dayPayBorderPane);
        payPane.add(skillPayBorderPane);

        //created exit button panel
        JLabel formularL = new JLabel("<HTML>"+BTrek.getRBString("PDBFormular")+"</HTML>");

        printButton = createPrintButton();

        exitButton = createExitButton();

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(exitButton);
        buttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        JPanel closePane = buttonBuilder.getPanel();
        JPanel framePane = new JPanel();
        framePane.setLayout(new BorderLayout());
        framePane.add(payPane, BorderLayout.CENTER);
        framePane.add(closePane, BorderLayout.SOUTH);

        contentPane.add(framePane, BorderLayout.CENTER);
    }
    /***************************************************
     * Creating dayPayPanel
     ***************************************************/
    private void dayPayPanel(){
        shiftTxt = new JTextField();
        dayTxt = new JTextField();
        normalTxt = SMCUtility.createFloatTextField();
        overTimeTxt = SMCUtility.createFloatTextField();
        shiftTxt.setEditable(false);
        dayTxt.setEditable(false);
        editDayPayButton = new JButton(BTrek.getRBString("EditButton"));
        updateDayPayButton = new JButton(BTrek.getRBString("UpdButton"));
        cancelDayPayButton = new JButton(BTrek.getRBString("CancelButton"));

        dayPayPanel = new SimpleInternalFrame(BTrek.getRBString("PDBPayCatDOW"));

        JPanel dayPayPanelContent = new JPanel();
        dayPayPanelContent.setLayout(new BorderLayout());
        //create and show database table
        dayPayDBTable = new JTable();
        dayPayDBSclPane = new JScrollPane(dayPayDBTable);
        dayPayDBSclPane.setPreferredSize(new Dimension(dayPayDBTWidth,dayPayDBTHeight));
        dayPayDBSclPane.setMinimumSize(new Dimension(dayPayDBTWidth,dayPayDBTHeight));
        dayPayDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        dayPayDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        dayPayDBSclPane.getViewport().setBackground(Color.WHITE);
        // creating editpane and related buttons
        FormLayout dayPayLayout = new FormLayout("R:P, 4dlu, 20dlu, F:40dlu:G, 10dlu, "+ //shift & day
                                  "R:P, 4dlu, 60dlu",                 //paytype
                                  "P, 1dlu, P");                    //2 rows
        PanelBuilder dayPayFormBuilder = new PanelBuilder(dayPayLayout);
        CellConstraints cc = new CellConstraints();
        dayPayFormBuilder.addLabel(BTrek.getRBString("PDBShift"), cc.xy(1, 1));
        dayPayFormBuilder.addLabel(BTrek.getRBString("PDBDOW"), cc.xy(1, 3));
        dayPayFormBuilder.addLabel(BTrek.getRBString("PDBNTRate"), cc.xy(6, 1));
        dayPayFormBuilder.addLabel(BTrek.getRBString("PDBOTRate"), cc.xy(6, 3));
        dayPayFormBuilder.add(shiftTxt, cc.xy(3, 1));
        dayPayFormBuilder.add(dayTxt, cc.xywh(3, 3, 2, 1));
        dayPayFormBuilder.add(normalTxt, cc.xy(8, 1));
        dayPayFormBuilder.add(overTimeTxt, cc.xy(8, 3));
        JPanel editFormPane = dayPayFormBuilder.getPanel();
        editFormPane.setBorder(editFormPadding);
        // create button pane
        ButtonBarBuilder dayPayButtonBar = new ButtonBarBuilder();
        dayPayButtonBar.addGridded(editDayPayButton);
        dayPayButtonBar.addGlue();
        dayPayButtonBar.addGridded(updateDayPayButton);
        dayPayButtonBar.addRelatedGap();
        dayPayButtonBar.addGridded(cancelDayPayButton);
        JPanel editFormButton = dayPayButtonBar.getPanel();
        editFormButton.setBorder(buttonPadding);
        editFormButton.setBackground(new Color(220,215,200));
        // put the edit form pane component together
        JPanel dayPayEditPane = new JPanel(new BorderLayout());
        dayPayEditPane.add(editFormPane, BorderLayout.NORTH);
        dayPayEditPane.add(editFormButton, BorderLayout.SOUTH);
        // add the table and form together
        dayPayPanelContent.add(dayPayDBSclPane, BorderLayout.CENTER);
        dayPayPanelContent.add(dayPayEditPane, BorderLayout.SOUTH);
        dayPayPanel.setContent(dayPayPanelContent);
        //display the database
        //and activate the button listeners
        setDayPayFormEditable(false);
        editDayPayButton.addActionListener(this);
        updateDayPayButton.addActionListener(this);
        cancelDayPayButton.addActionListener(this);
        dayPayDBTableAction();
        displayDayPay();
        SMCUtility.displaySetting(dayPayDBTable);
    }
    /***************************************************
     * Creating skillPayPanel
     ***************************************************/
    private void skillPayPanel(){
        skillTxt = new JTextField();
        skillDescTxt = new JTextField();
        payRateTxt = SMCUtility.createFloatTextField();
        extraPayTxt = SMCUtility.createFloatTextField();
        skillTxt.setEditable(false);
        SMCUtility.CheckTextFieldForComma(skillDescTxt);
        editSkillPayButton = new JButton(BTrek.getRBString("EditButton"));
        updateSkillPayButton = new JButton(BTrek.getRBString("UpdButton"));
        cancelSkillPayButton = new JButton(BTrek.getRBString("CancelButton"));
        skillPayPanel = new SimpleInternalFrame(BTrek.getRBString("PDBPayCatSkl"));
        JPanel skillPayPanelContent = new JPanel();
        skillPayPanelContent.setLayout(new BorderLayout());
        //create and show database table
        skillPayDBTable = new JTable();
        skillPayDBSclPane = new JScrollPane(skillPayDBTable);
        skillPayDBSclPane.setPreferredSize(new Dimension(skillPayDBTWidth,skillPayDBTHeight));
        skillPayDBSclPane.setMinimumSize(new Dimension(skillPayDBTWidth,skillPayDBTHeight));
        skillPayDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        skillPayDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        skillPayDBSclPane.getViewport().setBackground(Color.WHITE);

        // creating editpane and related buttons
        FormLayout skillPayLayout = new FormLayout("R:P, 4dlu, 20dlu, 70dlu, 10dlu, "+ //shift & day
                                    "R:P, 4dlu, 60dlu",          //paytype
                                    "P, 1dlu, P");             //2 rows

        PanelBuilder skillPayFormBuilder = new PanelBuilder(skillPayLayout);
        CellConstraints cc = new CellConstraints();
        skillPayFormBuilder.addLabel(BTrek.getRBString("PDBSklLvl"), cc.xy(1, 1));
        skillPayFormBuilder.addLabel(BTrek.getRBString("PDBSklDesc"), cc.xy(1, 3));
        skillPayFormBuilder.addLabel(BTrek.getRBString("PDBSklRate"), cc.xy(6, 1));
        skillPayFormBuilder.addLabel(BTrek.getRBString("PDBDayBonus"), cc.xy(6, 3));

        skillPayFormBuilder.add(skillTxt, cc.xy(3, 1));
        skillPayFormBuilder.add(skillDescTxt, cc.xywh(3, 3, 2 ,1));
        skillPayFormBuilder.add(payRateTxt, cc.xy(8, 1));
        skillPayFormBuilder.add(extraPayTxt, cc.xy(8, 3));

        JPanel editFormPane = skillPayFormBuilder.getPanel();
        editFormPane.setBorder(editFormPadding);

        // create button pane
        ButtonBarBuilder skillPayButtonBar = new ButtonBarBuilder();
        skillPayButtonBar.addGridded(editSkillPayButton);
        skillPayButtonBar.addGlue();
        skillPayButtonBar.addGridded(updateSkillPayButton);
        skillPayButtonBar.addRelatedGap();
        skillPayButtonBar.addGridded(cancelSkillPayButton);

        JPanel editFormButton = skillPayButtonBar.getPanel();
        editFormButton.setBorder(buttonPadding);
        editFormButton.setBackground(new Color(220,215,200));

        JPanel skillPayEditPane = new JPanel(new BorderLayout());
        skillPayEditPane.add(editFormPane, BorderLayout.NORTH);
        skillPayEditPane.add(editFormButton, BorderLayout.SOUTH);

        skillPayPanelContent.add(skillPayDBSclPane, BorderLayout.CENTER);
        skillPayPanelContent.add(skillPayEditPane, BorderLayout.SOUTH);

        skillPayPanel.setContent(skillPayPanelContent);

        //display the database
        //and activate the button listeners
        setSkillPayFormEditable(false);
        editSkillPayButton.addActionListener(this);
        updateSkillPayButton.addActionListener(this);
        cancelSkillPayButton.addActionListener(this);
        skillPayDBTableAction();
        displaySkillPay();
    }
    /*******************************************************************
     *  Internal Functions/Procedures
     *
     *  1) Display Function and Configuration Functions on the
     *     display components
     *  2) ACTION functions for the table selection and buttions
     *  3) Other util functions ie createExitButtons, enableEditForm
     *******************************************************************/

    /************************************************
     * execute SQL query to fetch all data from main
     * database and display it in the table
     ************************************************/
    private void displayDayPay(){
        try {
            dayPayData = BTrek.getMasterDB().preQueryToVector(psDayPaySel);
            // convert the last column of each row (offdayflag) to a boolean for display
            for(int i=0; i < dayPayData.size(); i++){
                Vector rowData = (Vector)dayPayData.elementAt(i);
                String NormalR = rowData.elementAt(2).toString();
                String OTR = rowData.elementAt(3).toString();
                NormalR = BTrek.getDecimalConvert().PayRateDecimal(NormalR);
                OTR = BTrek.getDecimalConvert().PayRateDecimal(OTR);
                rowData.setElementAt(NormalR,2);
                rowData.setElementAt(OTR,3);
                if(rowData.lastElement().toString().trim().equals("Y")){
                    rowData.setElementAt(new Boolean(true), rowData.size()-1);
                }
                else{
                    rowData.setElementAt(new Boolean(false), rowData.size()-1);
                }
            }
            MyTableModel myModel = new MyTableModel(dayPayData, dayPayColName);
            dayPayDBTable.setModel(myModel);
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        //no reordering
        dayPayDBTable.getTableHeader().setReorderingAllowed(false);
        //set the index column background to be grey
        TableColumnModel tcm = dayPayDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        colRenderer.setBackground(Color.LIGHT_GRAY); //grey dayPay
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //set the Shift and Day col horizontally aligned at center
        //set the column ManPower to be right align
        tc = tcm.getColumn(1);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //set right aligned
        tc = tcm.getColumn(2);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        tc = tcm.getColumn(3);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //adjust the column width
        TableColumn column = null;
        int [] widthDayPay = {80,100,80,80,50};
        for(int i=0; i < widthDayPay.length; i++){
            column = dayPayDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthDayPay[i]); //sport column is bigger
        }
        //set the focus on the searchText
        //dayPayDBTable.setAutoReskillPayMode(JTable.AUTO_RESKILLPAY_OFF);
    }

    private void displaySkillPay(){
        try {
            skillPayData = BTrek.getMasterDB().preQueryToVector(psSkillPaySel);
            for(int i=0;i<skillPayData.size();i++)
            {
                Vector rowdata = (Vector)skillPayData.elementAt(i);
                String NormalR = rowdata.elementAt(2).toString();
                String OTR = rowdata.elementAt(3).toString();
                NormalR = BTrek.getDecimalConvert().PayRateDecimal(NormalR);
                OTR = BTrek.getDecimalConvert().PayRateDecimal(OTR);
                rowdata.setElementAt(NormalR,2);
                rowdata.setElementAt(OTR,3);
            }
            MyTableModel newTableModel = new MyTableModel(skillPayData, skillPayColName);
            TableSorter sorter = new TableSorter(newTableModel);
            skillPayDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(skillPayDBTable);
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        //no reordering
        skillPayDBTable.getTableHeader().setReorderingAllowed(false);
        //set the index column background to be grey
        TableColumnModel tcm = skillPayDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        colRenderer.setBackground(Color.LIGHT_GRAY); //grey dayPay
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //set the Shift and Day col horizontally aligned at center
        //set the column ManPower to be righ align
        tc = tcm.getColumn(1);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //set PayRate N OTRate aligned at right
        tc = tcm.getColumn(2);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        tc = tcm.getColumn(3);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //adjust the column width
        TableColumn column = null;
        int [] widthSkillPay = {70,130,70,70};
        for(int i=0; i < widthSkillPay.length; i++){
            column = skillPayDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSkillPay[i]); //sport column is bigger
        }
        //set the focus on the searchText
        //skillPayDBTable.setAutoReskillPayMode(JTable.AUTO_RESKILLPAY_OFF);
    }
    /***************************************************
     * return data for color & size (added for print)
     ***************************************************/
	public Vector getTableData(int attribute){
		Vector rtnVec = null;
		if (attribute==1){
			try{
                rtnVec = BTrek.getMasterDB().preQueryToVector(psDayPaySel);
			} catch (Exception ex){
				System.out.println(ex);
			}
		}else if (attribute==2){
			try{
                rtnVec = BTrek.getMasterDB().preQueryToVector(psSkillPaySel);
			} catch (Exception ex){
				System.out.println(ex);
			}
		}
        return rtnVec;
    }
    //---------------- below are the action functions ---------------------

    /********************************************************************
     * put table listener to the day of month paycode database selection
     ********************************************************************/
    private void dayPayDBTableAction(){
        //********** set action on payDB Table selection **************
        //set table single selectionMode
        dayPayDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        ListSelectionModel dayPayRowSM = dayPayDBTable.getSelectionModel();
        dayPayRowSM.addListSelectionListener(new ListSelectionListener() {
	         public void valueChanged(ListSelectionEvent le) {
	             int selectedRow;
	             ListSelectionModel lsm = (ListSelectionModel)le.getSource();
	
	             if (le.getValueIsAdjusting()) {
	                 // System.out.println("values is changing");
	                 return;
	             }
	
	             if (lsm.isSelectionEmpty()) {
	                 dayTxt.setText("");
	                 shiftTxt.setText("");
	                 normalTxt.setText("");
	                 overTimeTxt.setText("");
	             }
	             else {
	                 //Display the selected row in the edit form
	                 selectedRow = dayPayDBTable.getSelectedRow();
	                 int shiftCol = 0;
	                 int dayCol = 1;
	                 int normalCol = 2;
	                 int overTimeCol = 3;
	
	                 dayTxt.setText(dayPayDBTable.getValueAt(selectedRow,dayCol).toString());
	                 shiftTxt.setText(dayPayDBTable.getValueAt(selectedRow,shiftCol).toString());
	
	                 String normalString = dayPayDBTable.getValueAt(selectedRow,normalCol).toString();
	                 String OverString = dayPayDBTable.getValueAt(selectedRow,overTimeCol).toString();
	                 normalString = BTrek.getDecimalConvert().PayRateDecimal(normalString);
	                 OverString = BTrek.getDecimalConvert().PayRateDecimal(OverString);
	                 normalTxt.setText(normalString);
	                 overTimeTxt.setText(OverString);
	             }
	         }
	     });
    }


    private void skillPayDBTableAction(){
        //********** set action on payDB Table selection **************
        //set table single selectionMode
        skillPayDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel skillPayRowSM = skillPayDBTable.getSelectionModel();
        skillPayRowSM.addListSelectionListener(new ListSelectionListener() {
           public void valueChanged(ListSelectionEvent le) {
               int selectedRow;

               ListSelectionModel lsm = (ListSelectionModel)le.getSource();

               if (le.getValueIsAdjusting()) {
                   return;
               }
               if (lsm.isSelectionEmpty()) {
                   skillTxt.setText("");
                   skillDescTxt.setText("");
                   payRateTxt.setText("");
                   extraPayTxt.setText("");
               }
               else {
                   //Display the selected row in the edit form
                   selectedRow = skillPayDBTable.getSelectedRow();
                   int skillCol = 0;
                   int skillDescCol = 1;
                   int payRateCol = 2;
                   int extraPayCol = 3;

                   String payRateString = BTrek.getDecimalConvert().PayRateDecimal(skillPayDBTable.getValueAt(selectedRow,payRateCol).toString() );
                   String extraPayString = BTrek.getDecimalConvert().PayRateDecimal(skillPayDBTable.getValueAt(selectedRow,extraPayCol).toString());
                   skillTxt.setText(skillPayDBTable.getValueAt(selectedRow,skillCol).toString());
                   skillDescTxt.setText(skillPayDBTable.getValueAt(selectedRow,skillDescCol).toString());
                   payRateTxt.setText(payRateString);
                   extraPayTxt.setText(extraPayString);
               }
           }
       });
    }

    /***
     * check for actionlistener
     ******/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        if (source == editDayPayButton) {
            if(emptyStr.equals(shiftTxt.getText())){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("PDBErrSelEditMsg"), BTrek.getRBString("Message"), 1);
            }
            else{
                setDayPayFormEditable(true);
            }
        }
        else if (source == updateDayPayButton){
            int rowSelected = dayPayDBTable.getSelectedRow();
            String dayValue = dayTxt.getText();
            String shiftValue = shiftTxt.getText();
            String normalValue = normalTxt.getText();
            String overTimeValue = overTimeTxt.getText();

            dayValue = dayValue.trim();
            shiftValue = shiftValue.trim();
            normalValue = normalValue.trim();
            overTimeValue = overTimeValue.trim();

            //check if entris are empty or valid (no duplicate pay code)
            if(normalValue.equals("")){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("PDBErrNoNTRatio"), BTrek.getRBString("Message"), 1);
            }
            else if(overTimeValue.equals("")){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("PDBErrNoOTRatio"), BTrek.getRBString("Message"), 1);
            }
            else {
                try {
                    double normalD = Double.parseDouble(normalValue);
                    double overTimeD = Double.parseDouble(overTimeValue);
                    int shiftInt = Integer.parseInt(shiftValue);
                  
                    normalD = Double.parseDouble(BTrek.getDecimalConvert().PayRateDecimal(normalValue.toString()));
                    overTimeD = Double.parseDouble(BTrek.getDecimalConvert().PayRateDecimal(overTimeValue.toString()));
                    
                    psDayPayUpd.setDouble(1, normalD);
                    psDayPayUpd.setDouble(2, overTimeD);
                    psDayPayUpd.setString(3, dayValue);
                    psDayPayUpd.setInt(4, shiftInt);

                    BTrek.getMasterDB().preQueryToUpdateDB(psDayPayUpd);

                    //reload the newly updated value and select back the same row
                    displayDayPay();
                    dayPayDBTable.setRowSelectionInterval(rowSelected, rowSelected);
                    dayPayDBTable.requestFocus();

                } catch (SQLException sqle){
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                } catch (NumberFormatException ne){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrNumFormat"), BTrek.getRBString("Message"), 1);
                }
            }
        }
        else if (source == cancelDayPayButton){
            setDayPayFormEditable(false);
        }
        else if (source == editSkillPayButton) {
            if(emptyStr.equals(skillTxt.getText())){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("PDBErrSelEditMsg"), BTrek.getRBString("Message"), 1);
            }
            else{
                setSkillPayFormEditable(true);
            }
        }
        else if (source == updateSkillPayButton){
            int rowSelected = skillPayDBTable.getSelectedRow();

            String skillValue = skillTxt.getText();
            String skillDescValue = skillDescTxt.getText();
            String payRateValue = payRateTxt.getText();
            String extraPayValue = extraPayTxt.getText();

            skillValue = skillValue.trim();
            skillDescValue = skillDescValue.trim();
            payRateValue = payRateValue.trim();
            extraPayValue = extraPayValue.trim();

            //check if entris are empty or valid (no duplicate pay code)
            if(payRateValue.equals("")){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("PDBErrNoSklRatio"), BTrek.getRBString("Message"), 1);
            }
            else if(extraPayValue.equals("")){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("PDBErrNoDayBonus"), BTrek.getRBString("Message"), 1);
            }
            else {
                try {
                    float payRateD = Float.parseFloat(payRateValue);
                    float extraPayD = Float.parseFloat(extraPayValue);

                    psSkillPayUpd.setString(1, skillDescValue);
                    psSkillPayUpd.setFloat(2, payRateD);
                    psSkillPayUpd.setFloat(3, extraPayD);
                    psSkillPayUpd.setString(4, skillValue);
                    BTrek.getMasterDB().preQueryToUpdateDB(psSkillPayUpd);
                    //reload the newly updated value & select back the same row
                    displaySkillPay();
                    skillPayDBTable.setRowSelectionInterval(rowSelected, rowSelected);
                    skillPayDBTable.requestFocus();

                } catch (SQLException sqle){
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                } catch (NumberFormatException ne){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrNumFormat"), BTrek.getRBString("Message"), 1);
                }
            }
        }
        else if (source == cancelSkillPayButton){
            setSkillPayFormEditable(false);
        }
    }
    /***
     * set the day pay form and button in editable/non-editable mode
     **********/
    private void setDayPayFormEditable(boolean flag){
        normalTxt.setEditable(flag);
        overTimeTxt.setEditable(flag);
        updateDayPayButton.setEnabled(flag);
        cancelDayPayButton.setEnabled(flag);
        editDayPayButton.setEnabled(!flag);
    }
    /*****************************************************************
     * set the skill pay form and button in editable/non-editable mode
     *****************************************************************/
    private void setSkillPayFormEditable(boolean flag){
        skillDescTxt.setEditable(flag);
        payRateTxt.setEditable(flag);
        extraPayTxt.setEditable(flag);
        updateSkillPayButton.setEnabled(flag);
        cancelSkillPayButton.setEnabled(flag);
        editSkillPayButton.setEnabled(!flag);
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
                PrintSMRT.printPay();
                }
            });
        return printButton;
    }
    /************************************************
     * Create exit button
     ************************************************/
    private JButton createExitButton () {
        JButton ExitButton = new JButton(BTrek.getRBString("CloseButton"));
        ExitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                closeFrame();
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
        setDayPayFormEditable(false);
        setSkillPayFormEditable(false);
        displayDayPay();
        displaySkillPay();
        payFrame.show();
    }

    private void closeFrame(){
        //close COM Port connection to stop reading RFID card
        cancelDayPayButton.doClick();
        cancelSkillPayButton.doClick();
        payFrame.setVisible(false);
        payFrame.dispose();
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
        BTrek.getPay().setAlwaysOnTop(false);
        Image icon = null;
        try {       
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(Pay.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}

