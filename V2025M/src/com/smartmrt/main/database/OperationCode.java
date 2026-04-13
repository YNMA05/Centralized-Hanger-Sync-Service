// $Id: OperationCode.java,v 1.5 2006/01/19 00:56:05 Singapore Machinery Exp $

/***************************************************************
 * Created by Singapore Machinery (Layout) & Singapore Machinery (modified Layout, component interaction)
 * Date: 12 Jun 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 ***************************************************************/
package com.smartmrt.main.database;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.factories.ButtonBarFactory;
import com.jgoodies.looks.Options;
import com.jgoodies.forms.builder.*;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class OperationCode extends JFrame
            implements ChangeListener, WindowListener
{
    //internal field
    //******** GUI variable
    static ExportImportempdata exportImport = new ExportImportempdata();
    JFrame opCodeFrame;
    JPanel mainPane, machPane, editPane;
    SimpleInternalFrame opPane;
    JTabbedPane tabPane;
    JButton exportButton;
    JButton importButton;
    static int H_GAP = 8;
    static int V_GAP = 8;
    static String insOpDB = "INSERT INTO OPERATION "+
                            "(OpCode, MainCode, SubCode, Description, PieceRate, SAM, MachineCode, OP_CATEGORY) "+
                            "VALUES (?,?,?,?,?,?,?,?)"; //Fiza OP_CATEGORY 211125
    
    static String updateOpDB = "UPDATE OPERATION SET "+
                               "Description=?, "+
                               "PieceRate=?, "+
                               "SAM=?, "+
                               "MachineCode=?, "+
                               "OP_CATEGORY = ? "+ //Fiza OP_CATEGORY 211125
                               "WHERE OpCode=?";

    static String delOpDB = "DELETE FROM OPERATION WHERE OpCode=?";
    
    static String ewlprevewlDB = "select distinct opcode from ewl union " +
                                 "select distinct opcode from stationassign";

    static PreparedStatement psInsert;
    static PreparedStatement psDelete;
    static PreparedStatement psUpdate;
    static PreparedStatement psEwlprevewlDB;
     
    String mainListQuery = "SELECT MainCode from MAIN ORDER BY MainCode";
    String machListQuery = "SELECT MachineCode from MACHINE ORDER BY MachineCode";

    //table to display respective database
    JTable opDBTable, mainDBTable, machDBTable;
    MyTableModel opDBTM;
    JScrollPane opDBSclPane, mainDBSclPane, machDBSclPane;

    static int opDBTWidth = 550;
    static int opDBTHeight = 200;
    static int mainDBTWidth = 180;
    static int mainDBTHeight = 200;
    static int machDBTWidth = 180;
    static int machDBTHeight = 200;
    JLabel opSearchLabel;
    JComboBox opSearchOption;
    JTextField opSearchTxt;
    JButton opSearchButton;
    JPanel opPaneContent;
    // editable components
    SimpleInternalFrame editForm;
    JComboBox mainCodeCB;
    JTextField subCodeTxt;
    JTextField opDescTxt;
    JTextField pieceRateTxt;
//    JLabel stdTimeDisplay;
    JTextField stdTimeDisplay;
    JTextField minTxt;
    JLabel minL2;
    JTextField secTxt;
    JTextField msTxt;
    JComboBox machCodeCB;
    JCheckBox prodCheckBox; //Fiza OP_CATEGORY 211125
    JButton okButton;
    JButton cancelButton;

    // main buttons
    JButton printButton;
    JButton newButton;
    JButton editButton;
    JButton delButton;
    JButton closeButton;

    // new/edit flag
    boolean newTrueEditFalseFlag;

    //opColName
    //create col name for the table
    Vector opColName;
    
    String []opColNameStr = {BTrek.getRBString("TCODBMainCode"),
                             BTrek.getRBString("TCODBSubCode"),
                             BTrek.getRBString("TCODBDesc"),
                             BTrek.getRBString("TCODBPcsRate"),
                             BTrek.getRBString("TCODBSAM"),
                             BTrek.getRBString("TCODBMachCode"),
                                ("OP_Category")}; //Fiza OP_CATEGORY 211125
    Vector mainColName;
    String []mainColNameStr = {BTrek.getRBString("TCMDBCode"),
                               BTrek.getRBString("TCMDBDesc")};
    Vector machColName;
    String []machColNameStr = {BTrek.getRBString("TCMCDBMachCode"),
                               BTrek.getRBString("TCMCDBBrand"),
                               BTrek.getRBString("TCMCDBModel"),
                               BTrek.getRBString("TCMCDBAttach1"),
                               BTrek.getRBString("TCMCDBAttach2"),
                               BTrek.getRBString("TCMCDBQtty")};

    Vector EwlPrevEwlVec;
    
    //constructor
    public OperationCode(){
        super(BTrek.getRBString("ODBFrameTitle"));
        opCodeFrame = this;
        this.addWindowListener(this);
        //create col name for the tables
        opColName = new Vector();
        for(int i=0; i < opColNameStr.length;i++){
            opColName.add(opColNameStr[i]);
        }
        mainColName = new Vector();
        for(int i=0; i < mainColNameStr.length;i++){
            mainColName.add(mainColNameStr[i]);
        }
        machColName = new Vector();
        for(int i=0; i < machColNameStr.length;i++){
            machColName.add(machColNameStr[i]);
        }
        createContent();
        pack();
        int frameWidth = opCodeFrame.getWidth();
        int frameHeight = opCodeFrame.getHeight();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }

    private void createContent (){
        Container contentPane = opCodeFrame.getContentPane();
        JPanel framePane = new JPanel();
        //leftPane -- opPanel
        //create opPanel
        opCodePanel();
        //rightPane -- mainPanel, machinePanel and editPanel
        //create mainPanel, machinePanel & editPanel
        //Note: mainPanel and machinePanel are in a tab pane
        //      due to lack of spaceDecimalPlace
        mainCodePanel();
        machCodePanel();
        tabPanel();  //add mainCode and machCode Panel into tabPanel
        editFormPanel();
        JPanel rightPane = new JPanel();
        rightPane.setLayout(new BorderLayout(H_GAP, V_GAP));
        rightPane.add(tabPane, BorderLayout.CENTER);
        rightPane.add(editPane, BorderLayout.SOUTH);
        //create a empty padding and set layout spacing
        framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        framePane.setLayout(new BorderLayout(H_GAP, V_GAP));
        //put opPanel on the left, and mainPane & editPane on the right
        framePane.add(opPane, BorderLayout.CENTER);
        framePane.add(rightPane, BorderLayout.EAST);
        contentPane.add(framePane, BorderLayout.CENTER);
        //-----------------------------------------------
        // set the initial setting after all component is formed
        //-----------------------------------------------
        enableEditForm(false); //need all components to form before call
        tabPaneFocus(); //activate tabPane focus
    }

    private void opCodePanel(){
        opPane = new SimpleInternalFrame(BTrek.getRBString("ODBOpCodeL"));
        opPaneContent = new JPanel();
        opPaneContent.setLayout(new BorderLayout());
        //create and show database table
        opDBTable = new JTable();
        opDBSclPane = new JScrollPane(opDBTable);
        // add the search and optionDB panels together
        opPaneContent.add(opDBSclPane, BorderLayout.CENTER);
        opPane.setContent(opPaneContent);
        //execute the prestatement
        try
        {
            psInsert = BTrek.getMasterDB().getPreStat(insOpDB);
            psDelete = BTrek.getMasterDB().getPreStat(delOpDB);
            psUpdate = BTrek.getMasterDB().getPreStat(updateOpDB);
            psEwlprevewlDB = BTrek.getDB().getPreStat(ewlprevewlDB);
        } catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        displayOp();
        SMCUtility.displaySetting(opDBTable);
    }

    private void mainCodePanel(){
        mainPane = new JPanel();
        Border lightPadding = BorderFactory.createEmptyBorder(2,2,2,2);
        Border paneBorder = BorderFactory.createEtchedBorder();
        mainPane.setBorder(new CompoundBorder(lightPadding,paneBorder));
        mainPane.setLayout(new BorderLayout());
        //create and show database table
        mainDBTable = new JTable();
        int vertSet = JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED;
        int horiSet = JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED;
        mainDBSclPane = new JScrollPane(mainDBTable, vertSet, horiSet);
        mainDBSclPane.setPreferredSize(new Dimension(mainDBTWidth,mainDBTHeight));
        mainDBSclPane.setMinimumSize(new Dimension(mainDBTWidth,mainDBTHeight));
        mainDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        mainDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        mainDBSclPane.getViewport().setBackground(Color.WHITE);
        mainPane.add(mainDBSclPane, BorderLayout.CENTER);
        //fetch main code database and display them in the table
        displayMain();
        SMCUtility.displaySetting(mainDBTable);
        mainDBTableAction();
    }

    private void machCodePanel()
    {
        machPane = new JPanel();
        Border lightPadding = BorderFactory.createEmptyBorder(2,2,2,2);
        Border paneBorder = BorderFactory.createEtchedBorder();
        machPane.setBorder(new CompoundBorder(lightPadding,paneBorder));
        machPane.setLayout(new BorderLayout());
        //create and show database table
        machDBTable = new JTable(25,2);
        int vertSet = JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED;
        int horiSet = JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS;
        machDBSclPane = new JScrollPane(machDBTable, vertSet, horiSet);
        machDBSclPane.setPreferredSize(new Dimension(machDBTWidth,machDBTHeight));
        machDBSclPane.setMinimumSize(new Dimension(machDBTWidth,machDBTHeight));
        machDBSclPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        machDBSclPane.getViewport().setBackground(Color.WHITE);
        machPane.add(machDBSclPane, BorderLayout.CENTER);
        displayMach();
        SMCUtility.displaySetting(machDBTable);
        machDBTableAction();
    }

    private void tabPanel()
    {
        tabPane = new JTabbedPane();  // create it
        tabPane.setForeground(UIManager.getColor("textHighlight"));
        Font lafFont = UIManager.getFont("Button.font");
        tabPane.setFont(lafFont.deriveFont(Font.BOLD));
        tabPane.putClientProperty(Options.EMBEDDED_TABS_KEY, Boolean.TRUE);
        tabPane.putClientProperty(Options.NO_CONTENT_BORDER_KEY, Boolean.TRUE);
        tabPane.addChangeListener(this);
        tabPane.addTab(BTrek.getRBString("ODBslctMainCode"), mainPane); //now add the labels to the
        tabPane.addTab(BTrek.getRBString("ODBslctMachineCode"), machPane); // tabbed pane
    }

    /**************
     * contain both edit form panel and also the button panel
     **************/
    private void editFormPanel()
    {
        editPane = new JPanel();
        editPane.setLayout(new BoxLayout(editPane, BoxLayout.Y_AXIS));
        // -- create edit form -----------------------------
        editForm = new SimpleInternalFrame(BTrek.getRBString("EditFormTitle"));
        JPanel editFormContent = new JPanel();
        editFormContent.setBorder(BorderFactory.createEmptyBorder(5,10,10,5));
        editFormContent.setLayout(new BorderLayout());
        //to override the higher layer BorderLayout.SOUTH expansion
        //to allow left alignment
        JPanel editFormContentInner = new JPanel();
        editFormContentInner.setLayout(new BoxLayout(editFormContentInner, BoxLayout.Y_AXIS));
        // edit-form components
        JLabel mainCodeL = new JLabel(BTrek.getRBString("ODBMainCodeL"));
        JLabel subCodeL = new JLabel(BTrek.getRBString("ODBSubCodeL"));
        JLabel opDescL = new JLabel(BTrek.getRBString("ODBDesc"));
        JLabel pieceRateL = new JLabel(BTrek.getRBString("ODBPcsRateL"));
        JLabel stdTimeL = new JLabel(BTrek.getRBString("ODBSAML"));
 //       stdTimeDisplay = new JLabel("0.0");
 //      stdTimeDisplay.setFont(SMCUtility.HEADERFONT);
//        stdTimeDisplay = new JTextField(10);
//        stdTimeDisplay.setFont(SMCUtility.HEADERFONT);
        stdTimeDisplay = new JTextField(6);
       // stdTimeDisplay.setInputVerifier(SMCUtility.NumVerifier);
        stdTimeDisplay.setDocument(new JTextFieldLimit(10));        
        JLabel machCodeL = new JLabel(BTrek.getRBString("ODBMachCodeL"));
        JLabel prodL = new JLabel("Prod"); //Fiza  OP_CATEGORY 211125
        prodCheckBox = new JCheckBox("Prod"); //Fiza  OP_CATEGORY 211125
        minL2 = new JLabel(" "+BTrek.getRBString("TimeMin"));
        JLabel minL = new JLabel(" "+BTrek.getRBString("TimeMin")+"   ");
        JLabel secL = new JLabel(" "+BTrek.getRBString("TimeSec")+"   ");
        JLabel msL = new JLabel(" "+BTrek.getRBString("TimeMs")+"     ");
        //make DB query for the combox selection fields
        mainCodeCB = new JComboBox();
        mainCodeCB.setMaximumRowCount(6);
        machCodeCB = new JComboBox();
        machCodeCB.setMaximumRowCount(6);

        subCodeTxt = new JTextField(4);
        subCodeTxt.setInputVerifier(SMCUtility.NumVerifier);
        subCodeTxt.setDocument(new JTextFieldLimit(2));
        subCodeTxt.addFocusListener(new FocusAdapter() {
        public void focusLost(FocusEvent e) {
          if((!(subCodeTxt.getText().toString().isEmpty())) && subCodeTxt.getText().toString().length()<2) 
          {
              JOptionPane.showMessageDialog(null,"Please Enter 2 Digit Sub Code");
              subCodeTxt.requestFocus();
              return;
          }
        }
        });
        
        pieceRateTxt = SMCUtility.createFloatTextField(10);
        //standard time fields
        minTxt = SMCUtility.createIntegerTextField(4);
        minTxt.setDocument(new JTextFieldLimit(8));
        secTxt = SMCUtility.createIntegerTextField(4);
        msTxt = SMCUtility.createIntegerTextField(4);

        opDescTxt = new JTextField(22);
        opDescTxt.setInputVerifier(SMCUtility.alphaNumVerifier);
        opDescTxt.setDocument(new JTextFieldLimit(100));
        //Fiza 171025 - Pop up not allow when user use ( ' or ")
        opDescTxt.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (c == '\'' || c == '\"') {
                    e.consume(); // Prevent character input
                    JOptionPane.showMessageDialog(
                        null,
                        "Description cannot contain single quote (') or double quote (\").",
                        "Invalid Character",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        });

        SMCUtility.CheckTextFieldForComma(subCodeTxt);
        SMCUtility.CheckTextFieldForComma(opDescTxt);
        
        okButton = new JButton(BTrek.getRBString("OKButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        //-------------------------------------------------------------------
        //  there are 6 floors to align the buttons and the textbox together
        //  floor1 contains : opCode label & text (main code & sub code)
        //  floor2 contains : piece rate label & text (disable on/off depending of config)
        //  floor3 contains : standard time label & text (disable off/on depending of config)
        //  floor4 contains : desc label, txt & ok button
        //  floor5 contains : attachment label, text & cancel button
        // --------------------------------------------------------------------
        //-------------- floor 1 --------------
        JPanel floor1 = new JPanel();
        floor1.setLayout(new BorderLayout());

        JPanel leftPusher = new JPanel();
        leftPusher.setLayout(new BoxLayout(leftPusher, BoxLayout.X_AXIS));

        JPanel internalF1 = new JPanel();
        internalF1.setLayout(new BoxLayout(internalF1, BoxLayout.X_AXIS));

        JPanel opBox = new JPanel();
        opBox.setLayout(new BorderLayout());
        opBox.add(mainCodeL, BorderLayout.NORTH);
        opBox.add(mainCodeCB, BorderLayout.WEST);

        JPanel subBox = new JPanel();
        subBox.setLayout(new BorderLayout());
        subBox.add(subCodeL, BorderLayout.NORTH);
        subBox.add(subCodeTxt, BorderLayout.WEST);

        JPanel machBox = new JPanel();
        machBox.setLayout(new BorderLayout());
        machBox.add(machCodeL, BorderLayout.NORTH);
        machBox.add(machCodeCB, BorderLayout.WEST);
        
        //Fiza OP_CATEGORY 211125
        JPanel prodBox = new JPanel();
        prodBox.setLayout(new BorderLayout());
        prodBox.add(prodL, BorderLayout.NORTH);
        prodBox.add(prodCheckBox, BorderLayout.WEST); //Checkbox alone, no label needed
        
        leftPusher.add(opBox);
        leftPusher.add(Box.createHorizontalStrut(5));
        leftPusher.add(subBox);
        leftPusher.add(Box.createHorizontalStrut(25));
        leftPusher.add(machBox);
        leftPusher.add(Box.createHorizontalStrut(50)); //Fiza OP_CATEGORY 211125
        leftPusher.add(prodBox);
        floor1.add(leftPusher, BorderLayout.WEST);

        //-------------- floor 2 --------------
        JPanel floor2 = new JPanel();
        floor2.setLayout(new BoxLayout(floor2, BoxLayout.X_AXIS));
        floor2.setBorder(BorderFactory.createEmptyBorder(1,0,0,0));

        JPanel pieceRateBox = new JPanel();
        pieceRateBox.setLayout(new BorderLayout());
        pieceRateBox.add(pieceRateL, BorderLayout.NORTH);
        pieceRateBox.add(pieceRateTxt, BorderLayout.WEST);

        floor2.add(pieceRateBox);

        //-------------- floor 3 --------------
        JPanel floor3 = new JPanel();
        floor3.setLayout(new BorderLayout());
        floor3.setBorder(BorderFactory.createEmptyBorder(1,0,0,0));

        JPanel stdTimeBox = new JPanel();
        stdTimeBox.setLayout(new BoxLayout(stdTimeBox, BoxLayout.X_AXIS));
//        stdTimeBox.add(minTxt);
//        stdTimeBox.add(minL);
//        stdTimeBox.add(secTxt);
//        stdTimeBox.add(secL);
//        stdTimeBox.add(msTxt);
//        stdTimeBox.add(msL);
        stdTimeBox.add(stdTimeDisplay);
        stdTimeBox.add(minL2);

        floor3.add(stdTimeL, BorderLayout.NORTH);
        floor3.add(stdTimeBox, BorderLayout.WEST);
        //-------------- floor 4 --------------
        JPanel floor4 = new JPanel();
        floor4.setLayout(new BoxLayout(floor4, BoxLayout.X_AXIS));
        floor4.setBorder(BorderFactory.createEmptyBorder(1,0,0,0));

        JPanel opDescBox = new JPanel();
        opDescBox.setLayout(new BorderLayout());
        opDescBox.add(opDescL, BorderLayout.NORTH);

        JPanel opLowerFlr = new JPanel();
        opLowerFlr.setLayout(new BoxLayout(opLowerFlr, BoxLayout.X_AXIS));
        opLowerFlr.add(opDescTxt);
        opDescBox.add(opLowerFlr, BorderLayout.WEST);

        floor4.add(opDescBox);
        //-------------- floor 5 --------------
        JPanel floor5 = ButtonBarFactory.buildLeftAlignedBar(okButton,
                        cancelButton);
        floor5.setBorder(BorderFactory.createEmptyBorder(10,0,0,0));
        // ---- stack all the floors together ---------
        editFormContentInner.add(floor1);
        editFormContentInner.add(floor2);
        editFormContentInner.add(floor3);
        editFormContentInner.add(floor4);
        editFormContentInner.add(floor5);

        editFormContent.add(editFormContentInner, BorderLayout.CENTER);
        editForm.setContent(editFormContent);
        // -- create database interactive buttons (print, new, edit & delete) -----
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);

        newButton = new JButton(BTrek.getRBString("NewButton"));
        editButton = new JButton(BTrek.getRBString("EditButton"));
        delButton = new JButton(BTrek.getRBString("DelButton"));
        closeButton = createCloseButton();
        //------------- create 4 buttons ----------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(newButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(delButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(editButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        buttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        
        exportButton = createExportButton();
        importButton = createImportButton();
        
        importButton = new JButton(BTrek.getRBString("ImportButton"));
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        
        ButtonBarBuilder OKCancelButtonBuilder = new ButtonBarBuilder();
        OKCancelButtonBuilder.addGridded(importButton);
        OKCancelButtonBuilder.addGlue();
        OKCancelButtonBuilder.addRelatedGap();
        OKCancelButtonBuilder.addGridded(exportButton);
        OKCancelButtonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));

        editPane.add(editForm);
        editPane.add(buttonBuilder.getPanel());
        editPane.add(OKCancelButtonBuilder.getPanel());
        //----- put action to the button
        comboBoxAction();
        pieceRateAction();
        stdTimeAction();

        printAction();
        newAction();
        editAction();
        deleteAction();

        okAction();
        cancelAction();
        
        Export_Button();
        Import_Button();
    }
    /*******************************************************************
     *  Internal Functions/Procedures
     *
     *  1) Display Function and Configuration Functions on the
     *     display components for the database tables
     *  2) ACTION functions for the table selection and buttions
     *  3) Other util functions ie createCloseButtons, enableEditForm
     *******************************************************************/
    /************************************************
     * execute SQL query to fetch all data from main
     * database and display it in the table
     ************************************************/
    public void displayOp ()
    {
        /*String selOp = "SELECT MainCode, SubCode, Description, PieceRate, SAM,"+
                       "MachineCode from OPERATION ORDER BY MainCode, SubCode"; */
        String selOp = "SELECT MainCode, SubCode, Description, PieceRate, SAM,"+
                       "MachineCode, OP_CATEGORY from OPERATION ORDER BY MainCode, SubCode"; //Fiza OP_CATEGORY 211125
        opDBTM = null;
        try{
            // new code added to implement sorting table by column click
            Vector resultVec = BTrek.getMasterDB().queryToVector(selOp);
            //Replace 4th and 5th Element
            for(int i=0;i<resultVec.size();i++)
            {
                String Piecerate = ((Vector)resultVec.elementAt(i)).elementAt(3).toString();
                String SAM = ((Vector)resultVec.elementAt(i)).elementAt(4).toString();
                ((Vector)resultVec.elementAt(i)).setElementAt(BTrek.getDecimalConvert().PieceRateDecimal(Piecerate),3);
                ((Vector)resultVec.elementAt(i)).setElementAt(BTrek.getDecimalConvert().SAMDecimal(SAM),4);
            }
            opDBTM = new MyTableModel(resultVec,opColName);
            TableSorter sorter = new TableSorter(opDBTM);
            opDBTable = new JTable(opDBTM){
                            protected JTableHeader createDefaultTableHeader(){
                                return new GroupableTableHeader(columnModel);
                            }
                        };
          sorter.addMouseListenerToHeaderInTable(opDBTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        opDBTableAction();
        TableColumnModel cm = opDBTable.getColumnModel();
        ColumnGroup opCodeGrp = new ColumnGroup(BTrek.getRBString("TCODBOpCode"));
        opCodeGrp.add(cm.getColumn(0));
        opCodeGrp.add(cm.getColumn(1));
        GroupableTableHeader header = (GroupableTableHeader)opDBTable.getTableHeader();
        header.addColumnGroup(opCodeGrp);
        opDBSclPane = new JScrollPane(opDBTable);
        opDBSclPane.setPreferredSize(new Dimension(opDBTWidth,opDBTHeight));
        opDBSclPane.setMinimumSize(new Dimension(opDBTWidth,opDBTHeight));
        opDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        opDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        opDBSclPane.getViewport().setBackground(Color.WHITE);
        opPaneContent.removeAll();
        opPaneContent.add(opDBSclPane, BorderLayout.CENTER);
        opPaneContent.updateUI();
        //set the index column background to be grey
        TableColumnModel tcm = opDBTable.getColumnModel();
        TableColumn tc;
        DefaultTableCellRenderer colRenderer;
        //set to the right
        tc = tcm.getColumn(0);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //set to the right
        tc = tcm.getColumn(3);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //set to the right
        tc = tcm.getColumn(4);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //set center
        tc = tcm.getColumn(5);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //set center //Fiza 211125 OP_CATEGORY
        tc = tcm.getColumn(6);
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {70,50,180,70,70,90, 30}; //Fiza 211125 OP_CATEGORY
        for(int i=0; i < widthSize.length; i++){
            column = opDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
        opDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        opDBTable.clearSelection();
    }

    private void displayMain(){
        String selMain = "SELECT MainCode, Description from MAIN ORDER BY MainCode";
        try{
            MyTableModel newTable = new MyTableModel(BTrek.getMasterDB().queryToVector(selMain),mainColName);
            TableSorter sorter = new TableSorter(newTable);
            mainDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(mainDBTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        mainDBTable.getTableHeader().setReorderingAllowed(false);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {90,250};
        for(int i=0; i < widthSize.length; i++){
            column = mainDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
        mainDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }

    private void displayMach(){
        String selMach = "SELECT MachineCode, Brand, Model, Attachment1, Attachment2, Quantity "+
                         "from MACHINE ORDER BY MachineCode";
        try{
            MyTableModel newTable = new MyTableModel(BTrek.getMasterDB().queryToVector(selMach), machColName);
            TableSorter sorter = new TableSorter(newTable);
            machDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(machDBTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        machDBTable.getTableHeader().setReorderingAllowed(false);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {90,100,120,100,100,60};
        for(int i=0; i < widthSize.length; i++){
            column = machDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
        machDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }
    //---------------- below are the action functions ---------------------

    /***************
     * convert the piecerate to standard time
     *
     * Std time = (piecerate * shift_duration) / basic_pay
     ***************/
    private void pieceRateAction() {
        pieceRateTxt.addActionListener(new ActionListener () {
                                           public void actionPerformed(ActionEvent e){
                                               pcs2stdtime();
                                           }
                                       });
    }
    
    private void pcs2stdtime(){
        try{
            double stdTimeValue;
            double pcRate;
            if(pieceRateTxt.getText().equals("")){
                pcRate = 0;
            } else {
                pcRate = Double.parseDouble(pieceRateTxt.getText());
            }
            if(BTrek.getBasicPay() == 0.0){
                JOptionPane.showMessageDialog(null, BTrek.getRBString("ODBErrZeroPay"), BTrek.getRBString("Message"), 1);
                return;
            }
            /*  Yuha 20 03 24 set to comment
            if(BTrek.getShiftTimeMin() == 0){
                JOptionPane.showMessageDialog(null, BTrek.getRBString("ODBErrZeroShiftTime"), BTrek.getRBString("Message"), 1);
                return;
            }
            stdTimeValue = (pcRate * BTrek.getShiftTimeMin()) / BTrek.getBasicPay();
            DecimalFormat df = new DecimalFormat("#.##");      
            stdTimeValue = Double.valueOf(df.format(stdTimeValue));


            
            stdTimeDisplay.setText(Double.toString(stdTimeValue));
            */
//            Vector minSecMs = revertSTD(Double.toString(stdTimeValue));
//            minTxt.setText((String)minSecMs.elementAt(0));
//            secTxt.setText((String)minSecMs.elementAt(1));
//            msTxt.setText((String)minSecMs.elementAt(2));
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    /**********
     * listener to recalculate the standtime everytime there is a change
     * in inputs: min, sec, ms
     **********/
    private void stdTimeAction() {
//        minTxt.addCaretListener(new CaretListener () {
//                                    public void caretUpdate(CaretEvent e){
//                                        updateSTDTime();
//                                    }
//                                });
//        secTxt.addCaretListener(new CaretListener () {
//                                    public void caretUpdate(CaretEvent e){
//                                        updateSTDTime();
//                                    }
//                                });
//        msTxt.addCaretListener(new CaretListener () {
//                                   public void caretUpdate(CaretEvent e){
//                                       updateSTDTime();
//                                   }
//                               });
        
         stdTimeDisplay.addCaretListener(new CaretListener () {
                                    public void caretUpdate(CaretEvent e){
                                        updateSTDTime();
                                    }
                                });
    }
    /***********
     * add focuslistener to the combo box so that the Tab Pane is chosen accordingly
     ***********/
    private void tabPaneFocus(){
        mainCodeCB.addFocusListener(new FocusListener (){
                                        public void focusGained(FocusEvent e){
                                            tabPane.setSelectedIndex(0);
                                        }
                                        public void focusLost(FocusEvent e){
                                            //do nothing
                                        }
                                    });

        machCodeCB.addFocusListener(new FocusListener (){
                                        public void focusGained(FocusEvent e){
                                            tabPane.setSelectedIndex(1);
                                        }
                                        public void focusLost(FocusEvent e){
                                            //do nothing
                                        }
                                    });
    }
    /***********
     * put listener to the operation, main and machine database selection
     ***********/
    private void opDBTableAction(){
        //********** set action on opDB Table selection **************
        //set table single selectionMode
        opDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel opRowSM = opDBTable.getSelectionModel();
        opRowSM.addListSelectionListener(new ListSelectionListener() {
                                             public void valueChanged(ListSelectionEvent le) {
                                                 int selectedRow;
                                                 ListSelectionModel lsm = (ListSelectionModel)le.getSource();

                                                 if(le.getValueIsAdjusting()) {
                                                     //System.out.println("values is changing");
                                                     return;
                                                 }
                                                 if(lsm.isSelectionEmpty()) {
                                                     clearEditForm();
                                                 }
                                                 else {////
                                                     //Display the selected row in the edit form
                                                     selectedRow = opDBTable.getSelectedRow();
                                                     int mainCodeCol = 0;
                                                     int subCodeCol = 1;
                                                     int opDescCol = 2;
                                                     int machCodeCol = 5;
                                                     int opCategoryCol = 6; //Fiza OP_CATEGORY 211125
                                                     String mainCodeValue = opDBTable.getValueAt(selectedRow,mainCodeCol).toString();
                                                     String subCodeValue = opDBTable.getValueAt(selectedRow,subCodeCol).toString();
                                                     String opDescValue = opDBTable.getValueAt(selectedRow,opDescCol).toString();
                                                     String machCodeValue = opDBTable.getValueAt(selectedRow,machCodeCol).toString();

                                                     mainCodeCB.setSelectedItem(mainCodeValue);
                                                     subCodeTxt.setText(subCodeValue);
                                                     machCodeCB.setSelectedItem(machCodeValue);
                                                     opDescTxt.setText(opDescValue);

                                                     int pieceRateCol = 3;
                                                     String pieceRateValue = opDBTable.getValueAt(selectedRow,pieceRateCol).toString();
                                                     pieceRateTxt.setText(pieceRateValue);

                                                     int stdTimeCol = 4;
                                                     String stdTimeValue = opDBTable.getValueAt(selectedRow,stdTimeCol).toString();
//                                                     Vector minSecMs = revertSTD(stdTimeValue);
//                                                     minTxt.setText((String)minSecMs.elementAt(0));
//                                                     secTxt.setText((String)minSecMs.elementAt(1));
//                                                     msTxt.setText((String)minSecMs.elementAt(2));
                                                     stdTimeDisplay.setText(stdTimeValue);
                                                     
                                                     String categoryValue = opDBTable.getValueAt(selectedRow, opCategoryCol).toString(); //Fiza OP_CATEGORY
                                                     if(categoryValue != null && categoryValue.equals("1")){
                                                        prodCheckBox.setSelected(true);
                                                     } else {
                                                        prodCheckBox.setSelected(false);
                                                     }
                                                 }
                                             }
                                         });
    }


    private void mainDBTableAction(){
        //********** set action on mainDB Table selection **************
        //set table single selectionMode
        mainDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel mainRowSM = mainDBTable.getSelectionModel();
        mainRowSM.addListSelectionListener(new ListSelectionListener() {
                                               public void valueChanged(ListSelectionEvent le) {
                                                   int selectedRow;
                                                   ListSelectionModel lsm = (ListSelectionModel)le.getSource();
                                                   if (le.getValueIsAdjusting()) {
                                                       return;
                                                   }
                                                   if (lsm.isSelectionEmpty()) {
                                                       mainCodeCB.setSelectedIndex(0);
                                                   }
                                                   else {
                                                       //Display the selected row in the edit form
                                                       selectedRow = mainDBTable.getSelectedRow();
                                                       int mainCol = 0;
                                                       int descCol = 1;
                                                       mainCodeCB.setSelectedItem(mainDBTable.getValueAt(selectedRow,mainCol).toString());
                                                       opDescTxt.setText(mainDBTable.getValueAt(selectedRow,descCol).toString());
                                                   }
                                               }
                                           });
    }

    private void machDBTableAction(){
        //********** set action on machDB Table selection **************
        //set table single selectionMode
        machDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel machRowSM = machDBTable.getSelectionModel();
        machRowSM.addListSelectionListener(new ListSelectionListener() {
                                               public void valueChanged(ListSelectionEvent le) {
                                                   int selectedRow;
                                                   ListSelectionModel lsm = (ListSelectionModel)le.getSource();
                                                   if (le.getValueIsAdjusting()) {
                                                       return;
                                                   }
                                                   if (lsm.isSelectionEmpty()) {
                                                       machCodeCB.setSelectedIndex(0);
                                                   }
                                                   else {
                                                       //Display the selected row in the edit form
                                                       selectedRow = machDBTable.getSelectedRow();
                                                       int machCol = 0;
                                                       machCodeCB.setSelectedItem(machDBTable.getValueAt(selectedRow,machCol).toString());
                                                   }
                                               }
                                           });
    }
    /*********
     * put action on the combo box
     *********/
    public void comboBoxAction()
    {
        mainCodeCB.addItemListener(new ItemListener()
        {
                                       public void itemStateChanged(ItemEvent e){
                                           String selectedItem;
                                           if(mainCodeCB.getSelectedItem() == null){
                                               selectedItem = "";
                                           }
                                           else{

                                               selectedItem = mainCodeCB.getSelectedItem().toString();
                                           }
                                           if(!selectedItem.equals("")){
                                               //reduce by one as there is an empty selection on the first row
                                               int rowIndex = 0;
                                               int mainCodeCol = 0;
                                               for(int i=0; i < mainDBTable.getRowCount(); i++){
                                                   if(selectedItem.equals(mainDBTable.getValueAt(i,mainCodeCol))){
                                                       rowIndex=i;
                                                       break;
                                                   }
                                               }
                                               mainDBTable.changeSelection(rowIndex,    //row
                                                                           0,           //column
                                                                           false,       //toggle
                                                                           false);      //extend
                                           }
                                       }
         });
        machCodeCB.addItemListener(new ItemListener()
        {
                                       public void itemStateChanged(ItemEvent e){
                                           String selectedItem;
                                           if(machCodeCB.getSelectedItem() == null){
                                               selectedItem = "";
                                           }
                                           else{
                                               selectedItem = machCodeCB.getSelectedItem().toString();
                                           }
                                           if(!selectedItem.equals(""))
                                           {
                                               //reduce by one as there is an empty selection on the first row
                                               int rowIndex = 0;
                                               int machCodeCol = 0;
                                               for(int i=0; i < machDBTable.getRowCount(); i++){
                                                   if(selectedItem.equals(machDBTable.getValueAt(i,machCodeCol))){
                                                       rowIndex=i;
                                                       break;
                                                   }
                                               }
                                               machDBTable.changeSelection(rowIndex,    //row
                                                                           0,           //column
                                                                           false,       //toggle
                                                                           false);      //extend
                                           }
                                       }
        });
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
                BTrek.get_empdata().exportcode="4";
                BTrek.get_empdata().Export_maincode(BTrek.getRBString("ODBOpCodeL"));
            }
        });
    }
     
     public void Import_Button() {
        importButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
              exportImport.frameName="ImportFrame"; 
              BTrek.get_empdata().createpasskeyFrame();
              BTrek.get_empdata().importcode="4";
            }
        });
    }
    /*********
     * put action on the buttons
     ********/
    public void deleteAction(){
        delButton.addActionListener(new ActionListener() {
                                        public void actionPerformed(ActionEvent e) {
                                            int selectedRow = opDBTable.getSelectedRow();
                                            enableEditForm(false);
                                            if (selectedRow < 0){
                                                JOptionPane.showMessageDialog(opCodeFrame,
                                                BTrek.getRBString("ODBErrSelDelMsg"), BTrek.getRBString("Message"), 1);
                                            }
                                            else {
                                                int mainCodeCol = 0;
                                                int subCodeCol = 1;
                                                String opCode = opDBTable.getValueAt(selectedRow,mainCodeCol).toString()+
                                                                opDBTable.getValueAt(selectedRow,subCodeCol).toString();
                                                    try{
                                                        EwlPrevEwlVec = BTrek.getDB().preQueryToVector(psEwlprevewlDB);
                                                        for(int k=0; k < EwlPrevEwlVec.size(); k++){
//                                                            if(opCode.equals(""))
//                                                            {
//                                                                JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrCodeInUse"), BTrek.getRBString("Message"), 1);
//                                                                return;
//                                                            }
                                                            if(opCode.equals(EwlPrevEwlVec.elementAt(k).toString().trim()))
                                                            {
                                                                JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrCodeInUse"), BTrek.getRBString("Message"), 1);
                                                                return;
                                                            }
                                                        }
                                                    } catch (SQLException sqle){
                                                        try{
                                                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                                                        } catch (Exception ex){
                                                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                                                        }
                                                    }
                                                String confirmTxt = BTrek.getRBString("ODBDelCfmMsg")+"\n"+opCode;
                                                String confirmTitle = BTrek.getRBString("DelConfirmTitle");
                                                int optionType = JOptionPane.YES_NO_OPTION;
                                                int msgType = JOptionPane.WARNING_MESSAGE;
                                                int selectedValue = JOptionPane.showConfirmDialog(opCodeFrame,
                                                                    confirmTxt,
                                                                    confirmTitle,
                                                                    optionType,
                                                                    msgType);
                                                if(selectedValue == 0){
                                                    try{
                                                        psDelete.setString(1,opCode);
                                                        BTrek.getMasterDB().preQueryToUpdateDB(psDelete);
                                                    } catch (SQLException sqle){
                                                        try{
                                                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                                                        } catch (Exception ex){
                                                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                                                        }
                                                    }
                                                    displayOp();
                                                }
                                            }
                                            clearEditForm();
                                            opDBTable.clearSelection();
                                        }
                                    });
    }

    public void printAction(){
        printButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                              PrintSMRT.printOperationCodePage();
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
                                            //set selection focus on mainTxt and clear other selection
                                            mainCodeCB.requestFocus();
                                            opDBTable.clearSelection();
                                            //turn newAction Flag on
                                            newTrueEditFalseFlag = true;
                                            //clear editform
                                            clearEditForm();
                                        }
                                    });
    }

    public void editAction(){
        editButton.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e) {
                                             //check if opCode is selected
                                             int selectedRow = opDBTable.getSelectedRow();
                                             if(selectedRow < 0){
                                                 JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrSelEditMsg"), BTrek.getRBString("Message"), 1);
                                             }
                                             else {
                                                 //turn on editForm enable
                                                 enableEditForm(true);
                                                 //turn off mainDBTable tab &
                                                 //other buttons when new button is selected
                                                 tabPane.setEnabledAt(0,false);
                                                 newButton.setEnabled(false);
                                                 delButton.setEnabled(false);
                                                 //no modification of the main code
                                                 mainCodeCB.setEnabled(false);
                                                 subCodeTxt.setEditable(false);
                                                 //set selection focus on descTxt
                                                 machCodeCB.requestFocus();
                                                 //turn editAction Flag on
                                                 newTrueEditFalseFlag = false;
                                             }
                                         }
                                     });
    }

    public void okAction(){
    okButton.addActionListener(new ActionListener() 
    {
        public void actionPerformed(ActionEvent e) {
        double d = 123456.78;
        DecimalFormat df = new DecimalFormat("#####0.00");
            if(BTrek.getCalCode() == 'P'){
                pcs2stdtime();
            }
                                           String opCode;
                                           String mainCode = (String)mainCodeCB.getSelectedItem();
                                           subCodeTxt.setText(subCodeTxt.getText().toUpperCase());
                                           String subCode = subCodeTxt.getText();
                                           String machCode = (String)machCodeCB.getSelectedItem();
                                           int opCategoryValue = prodCheckBox.isSelected() ? 1:0; //Fiza OP_CATEGORY 211125
                                           double pieceRate;
                                           double standTime;
                                           String opDesc = opDescTxt.getText();
                                           // remove all white spaces
                                           mainCode = mainCode.trim();
                                           subCode = subCode.trim();
                                           machCode = machCode.trim();
                                           opDesc = opDesc.trim();
                                           //creating opCode
                                           opCode = mainCode + subCode;
                                           //check if entries are empty or valid (no duplicate main code)
                                           if(mainCode.equals("")){
                                               //JOptionPane.showMessageDialog(null, "Main code cannot be empty",BTrek.getRBString("Message"), 1); 
                                               JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrNoMCode"), BTrek.getRBString("Message"), 1);
                                           }
                                           else if(subCode.equals("")){
                                               //JOptionPane.showMessageDialog(null, "Sub code cannot be empty",BTrek.getRBString("Message"), 1); 
                                               JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrNoSCode"), BTrek.getRBString("Message"), 1);
                                           }
                                           else if(opDesc.equals("")){
                                               //JOptionPane.showMessageDialog(null, "Description code cannot be empty", BTrek.getRBString("Message"), 1); 
                                               JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrNoDesc"), BTrek.getRBString("Message"), 1);
                                           }
                                           else {
                                               String pieceRateValue = (pieceRateTxt.getText()).trim();
                                               if (pieceRateValue.equals(""))
                                                    pieceRate = 0.0;
                                                else
                                                    pieceRate = Double.parseDouble(pieceRateValue);
                                               String standTimeValue;
//                                               Vector minSecMs = new Vector();
//                                               minSecMs.add(minTxt.getText());
//                                               minSecMs.add(secTxt.getText());
//                                               minSecMs.add(msTxt.getText());
//                                               standTimeValue = convertSTD(minSecMs);
//                                               if(stdTimeDisplay.getText().trim().isEmpty())
//                                                   standTimeValue="0.0";
//                                               else
                                                   standTimeValue=(stdTimeDisplay.getText()).trim();      
                                                   if (standTimeValue.equals("")) standTimeValue = "0.0";  
                                                        standTime = Double.parseDouble(standTimeValue);
                                                    if (standTime == 0.0) {  
                                                    JOptionPane.showMessageDialog(null, BTrek.getRBString("ODBErrNoSAM"), BTrek.getRBString("Message"), 1);
                                                    return;
                                                    }                                        
                                               if (BTrek.getCalCode() == BTrek.PIECE_RATE){
                                                   if(pieceRateValue.equals("")){
                                                       //JOptionPane.showMessageDialog(null, "Piece Rate cannot be empty",BTrek.getRBString("Message"), 1); 
                                                       JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrNoPcsRate"), BTrek.getRBString("Message"), 1);
                                                       return;
                                                   }
                                               }
                                               else{
                                                   if(standTimeValue.charAt(0) == 'E'){
                                                       JOptionPane.showMessageDialog(null,standTimeValue, BTrek.getRBString("Message"), 1);
                                                       return;
                                                   }
                                                   else if(standTimeValue.equals("0.0")){
                                                       JOptionPane.showMessageDialog(null,BTrek.getRBString("ODBErrNoSAM"), BTrek.getRBString("Message"), 1);
                                                       return;
                                                   }
                                               }
                                               pieceRate = Double.parseDouble(pieceRateValue);
                                               standTime = Double.parseDouble(standTimeValue);
                                               try {
                                                   if(newTrueEditFalseFlag){ // if editForm is set to new mode
                                                       //send in an insert query
                                                       psInsert.setString(1, opCode);
                                                       psInsert.setString(2, mainCode);
                                                       psInsert.setString(3, subCode);
                                                       psInsert.setString(4, opDesc);
                                                       psInsert.setDouble(5, pieceRate);
                                                       psInsert.setDouble(6, standTime);
                                                       psInsert.setString(7, machCode);
                                                       psInsert.setInt(8, opCategoryValue); //Fiza OP_CATEGORY 241125
                                                       BTrek.getMasterDB().preQueryToUpdateDB(psInsert);
                                                   }
                                                   else{
                                                       //send in an update query
                                                       psUpdate.setString(1,opDesc);
                                                       psUpdate.setDouble(2,pieceRate);
                                                       psUpdate.setDouble(3,standTime);
                                                       psUpdate.setString(4,machCode);
                                                       psUpdate.setInt(5,opCategoryValue); //Fiza OP_CATEGORY 241125
                                                       psUpdate.setString(6,opCode);
                                                       BTrek.getMasterDB().preQueryToUpdateDB(psUpdate);
                                                   }
                                                   //turn on editForm enable
                                                   enableEditForm(false);
                                                   //clear all the entry in the edit form
                                                   clearEditForm();
                                                   //turn on the other buttons
                                                   newButton.setEnabled(true);
                                                   editButton.setEnabled(true);
                                                   delButton.setEnabled(true);
                                                   //refetch the values to update the main code display
                                                   displayOp();
                                                   opDBTable.clearSelection();
                                               } catch (SQLException sqle){
                                                   try{
                                                       String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                                       JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                                                   } catch (Exception ex){
                                                       JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                                                   }
                                               }
                                           }
                                       }
                                   });
    }

    public void cancelAction(){
        cancelButton.addActionListener(new ActionListener() {
                                           public void actionPerformed(ActionEvent e) {
                                               //turn off editForm enable
                                               enableEditForm(false);
                                               //clear all the entry in the edit form
                                               opDBTable.clearSelection();
                                               //turn on the other buttons
                                               newButton.setEnabled(true);
                                               editButton.setEnabled(true);
                                               delButton.setEnabled(true);
                                           }
                                       });
    }
    /*******************************************************
     *  enable/disable edit form of the main database
     *
     *  Note: need all components to form before call
     *        else will cause null pointer exception
     ******************************************************/
    public void enableEditForm(boolean enable){
        if(enable){
            mainCodeCB.setEnabled(true);
            machCodeCB.setEnabled(true);
            subCodeTxt.setEditable(true);
            opDescTxt.setEditable(true);
            pieceRateTxt.setEditable(true);
            stdTimeDisplay.setEditable(true);
            okButton.setEnabled(true);
            cancelButton.setEnabled(true);
            tabPane.setEnabled(true);
            tabPane.setEnabledAt(0,true); //in case it is disable previously
            tabPane.setSelectedIndex(0);
            mainDBTable.setEnabled(true);
            machDBTable.setEnabled(true);
        }
        else{
            mainCodeCB.setEnabled(false);
            subCodeTxt.setEditable(false);
            opDescTxt.setEditable(false);
            pieceRateTxt.setEditable(false);
            stdTimeDisplay.setEditable(false); 
            machCodeCB.setEnabled(false);
            okButton.setEnabled(false);
            cancelButton.setEnabled(false);
            tabPane.setEnabled(false);
            mainDBTable.clearSelection();
            machDBTable.setEnabled(false);
            machDBTable.clearSelection();
        }
    }
    
    void clearEditForm(){
        mainCodeCB.setSelectedIndex(0);
        subCodeTxt.setText("");
        opDescTxt.setText("");
        pieceRateTxt.setText("");
//        minTxt.setText("");
//        secTxt.setText("");
//        msTxt.setText("");
        stdTimeDisplay.setText("");
        machCodeCB.setSelectedIndex(0);
    }

    public void stateChanged(ChangeEvent evt) {
        Object source = evt.getSource();
        if(source instanceof JTabbedPane){
            JTabbedPane srcTabbedPane = (JTabbedPane)source;
            Color originalColor = srcTabbedPane.getForeground();
            int selectedIndex = srcTabbedPane.getSelectedIndex();
            for(int i=0; i < srcTabbedPane.getTabCount(); i++){
                if(i == selectedIndex)
                    srcTabbedPane.setForegroundAt(i,originalColor.darker().darker());
                else
                    srcTabbedPane.setForegroundAt(i,originalColor);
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
        //refresh all the database table
        refreshCombo();
        displayOp();
        displayMain();
        displayMach();
	//reset tab selection to display Main code everytime redisplay
	tabPane.setSelectedIndex(0); 
        //call the generic show()
        opCodeFrame.show();
    }

    private void refreshCombo(){
        Vector mainListVector = null;
        Vector machListVector = null;
        try {
            mainListVector = BTrek.getMasterDB().queryToVector(mainListQuery);
            machListVector = BTrek.getMasterDB().queryToVector(machListQuery);
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        //replace the old value with the new ones
        mainCodeCB.removeAllItems();
        machCodeCB.removeAllItems();
        if(mainListVector != null){
            mainCodeCB.addItem(new String(""));
            for(int i=0; i < mainListVector.size(); i++){
                mainCodeCB.addItem(mainListVector.elementAt(i));
            }
        }
        if(machListVector != null){
            machCodeCB.addItem(new String(""));
            for(int i=0; i < machListVector.size(); i++){
                machCodeCB.addItem(machListVector.elementAt(i));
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
                                              closeFrame();
                                          }
                                      });
        return CloseButton;
    }
    /***************
     *  Standard time convertors
     ***************/
    //convert a vector string of minute, sec and ms into stdtime
    private String convertSTD (Vector minSecMs){
        String result;
        double min;
        double sec;
        double ms;
        String minStr = (String)minSecMs.elementAt(0);
        String secStr = (String)minSecMs.elementAt(1);
        String msStr = (String)minSecMs.elementAt(2);
        minStr = minStr.trim();
        secStr = secStr.trim();
        msStr = msStr.trim();
        if(minStr.equals("")){
            minStr = "0";
        }
        if(secStr.equals("")){
            secStr = "0";
        }
        if(msStr.equals("")){
            msStr = "0";
        }
        try {
            min = Double.parseDouble(minStr);
            sec = Double.parseDouble(secStr);
            ms = Double.parseDouble(msStr);
            //System.out.print("Changing MM:SS:MS: "+min+':'+sec+':'+ms);

            if(sec >=60 || sec < 0){
                result = "Error: "+BTrek.getRBString("ODBErrSecEntry");
            }
            else if (ms >= 1000 || ms < 0){
                result = "Error: "+BTrek.getRBString("ODBErrMinEntry");
            }
            else {
                sec = sec + (ms/1000);
                min = min + (sec/60);
                result = String.valueOf(min);
            }
        } catch (Exception ex){
            result = "Error: "+BTrek.getRBString("ODBErrNumOnly");
        }
        return result;
    }

    // convert standtime to a vector string of minute, sec and ms
    private Vector revertSTD (String stdTime){
        Vector minSecMs = new Vector();
        double stdTimeValue;
        double min;
        double sec;
        double ms;
        stdTimeValue = Double.parseDouble(stdTime);    //System.out.println("std: "+stdTimeValue);
        min = Math.floor(stdTimeValue);                //System.out.println("min: "+min);
        sec = (stdTimeValue - min)*60;                 //System.out.println("sec: "+sec);
        ms = (sec - Math.floor(sec))*1000;             //System.out.println("ms: "+ms);
        ms = Math.round(ms);                           //System.out.println("ms: "+ms);
        sec = Math.floor(sec);                         //System.out.println("sec: "+sec);
        if((int)ms == 1000){
            sec = sec + 1;
            ms = 0;
        }
        minSecMs.add(String.valueOf((int)min));
        minSecMs.add(String.valueOf((int)sec));
        minSecMs.add(String.valueOf((int)ms));
        return minSecMs;
    }
    /**************************************
     * grab the input values from MM:SS::MS fields and calculate
     * actual standtime and piece rate for real time display
     ***************************************/
    private void updateSTDTime(){
        Vector minSecMs = new Vector();
//        minSecMs.add(minTxt.getText());
//        minSecMs.add(secTxt.getText());
//        minSecMs.add(msTxt.getText());
 //       String newSTD = convertSTD(minSecMs);
        String newSTD = stdTimeDisplay.getText();
        
        if(newSTD.length()>0)
        {
        if(newSTD.charAt(0) == 'E' || newSTD.toString().isEmpty()){
            //if Error occurs, turn off the 'min' & 'StdTime' Label
            JOptionPane.showMessageDialog(null,newSTD, BTrek.getRBString("Message"), 1);
        }
      //  else {
//            minL2.setText(" "+BTrek.getRBString("TimeMin"));
//            //displaying the standard time value in mins
//            int i;
//            //search for index of the decimal place in the string
//            for(i=0; i< newSTD.length(); i++){
//                if(newSTD.charAt(i) == '.'){
//                    break;
//                }
//            }
//            // if the result value has more than 3 decimal places,
//            // then trancate it to 3 decimal places
//            int index_E;
//            if((newSTD.length()-i) > 5){
//                if((index_E = newSTD.indexOf("E")) == -1){
//                    newSTD = newSTD.substring(0,i+6);
//                }
//                else{
//                    newSTD = newSTD.substring(0,(8-(newSTD.length() - index_E))) +
//                             newSTD.substring(index_E, newSTD.length());
//                }
//            }
//            // if longer than 9 digits, truncate the rest
//            if((newSTD.length()) > 9){
//                newSTD = newSTD.substring(0,8);
//            }
            //display new STD
           // stdTimeDisplay.setText(newSTD);
            /***************
             * convert the standard time to piecerate
             *
             * piece_rate [$/pc] = (Std_time * basic_pay) / shift_duration
             ***************/
         //   if(BTrek.getCalCode() == BTrek.STANDARD_TIME){
                //calculate and display piece rate if it is standard time
          //      double stdTimeValue = Double.parseDouble(newSTD);
           //     double newPieceRate = (stdTimeValue * BTrek.getBasicPay()) / BTrek.getShiftTimeMin();
          //      pieceRateTxt.setText(BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(newPieceRate)));
           // }
       // }
        }
    }

    private String getSubCode (String opCode, String mainCode){
        int mainSize = mainCode.length();
        return opCode.substring(mainSize);
    }

    //added for print
    public Vector getTableData(){
        return opDBTM.getAllData();
    }

    private void closeFrame(){
        //close COM Port connection to stop reading RFID card
        cancelButton.doClick();
        opCodeFrame.setVisible(false);
        opCodeFrame.dispose();
        if(exportImport.passkeyFrame != null)
        exportImport.passkeyFrame.dispose(); 
        
        if(exportImport.importFrame != null)
        exportImport.importFrame.dispose(); 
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
        BTrek.getOperationCode().setAlwaysOnTop(false); 
        Image icon = null;
        try {       
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(OperationCode.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
