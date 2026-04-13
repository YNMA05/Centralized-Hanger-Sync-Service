// $Id: ColorSize.java,v 1.7 2006/03/15 07:54:01 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 17 July 2003
 *
 * Modified for cutting room
 * Date: 15 April 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software: Database Color/Size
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
import java.util.Set.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class SizeDB extends JFrame implements WindowListener{
    
    static ExportImportempdata exportImport = new ExportImportempdata();
    JFrame CSFrame;
    JFrame ColorPalletIFrame;
    SimpleInternalFrame  sizePanel;
    JTable sizeDBTable;
    JScrollPane  sizeDBSclPane;
    //database variable
    //static String selColorDB = "SELECT Color, ColorDesc, RGB FROM color_db ORDER BY Color";
    static String selSizeDB = "SELECT Sizes, SizeDesc FROM size_db ORDER BY Sizes";
   // static String insColorDB = "INSERT INTO color_db (Color, ColorDesc, RGB) VALUES (?,?,?)";
    static String insSizeDB = "INSERT INTO size_db (Sizes, SizeDesc) VALUES (?,?)";
   // static String delColorDB = "DELETE FROM color_db WHERE Color=?";
    static String delSizeDB = "DELETE FROM size_db WHERE Sizes=?";
   // static String updColorDB = "UPDATE color_db SET ColorDesc=?, RGB=? WHERE Color=?";
    static String updSizeDB = "UPDATE size_db SET SizeDesc=? WHERE Sizes=?";
  //  static String MoColorDB = "SELECT distinct designcolor FROM MOQUANTITY";
    static String MoSizeDB = "SELECT distinct sizes FROM MOQUANTITY";
    static String checksize = "SELECT SIZES FROM SIZE_DB WHERE SIZES=?";
   // static PreparedStatement psSelColor;
    static PreparedStatement psSelSize;
    //static PreparedStatement psInsColor;
    static PreparedStatement psInsSize;
   // static PreparedStatement psDelColor;
    static PreparedStatement psDelSize;
   // static PreparedStatement psUpdColor;
    static PreparedStatement psUpdSize;
  //  static PreparedStatement psMoColorDB;
    static PreparedStatement psMoSizeDB;
    static PreparedStatement pschecksize;
    Vector MoColorDBVec;
    Vector MoSizeDBVec;
    
    boolean CNewTrueEditFalseFlag;
    boolean SNewTrueEditFalseFlag;
    
    //Display components
    
    static int H_GAP = 8;
    static int V_GAP = 8;
    
   
    static int sizeDBTWidth = 600;
    static int sizeDBTHeight = 300;
    
    //buttons & Field
    JLabel colorPallet;
    JTextField sizeTxt;
    JTextField sizeDescTxt;
    JButton setPalletButton;
    JButton  sOkButton, sCancelButton;
    JButton  sNewButton, sDelButton, sEditButton;
    JButton printButton;
    JButton closeButton;
    JButton exportButton;
    JButton importButton;
    JComboBox colorsizeCB; 
    String colorsize_array[]={BTrek.getRBString("CSDBColor"),BTrek.getRBString("CSDBSize")};
    JColorChooser jcc; //colorchoose
    JLabel previewLabel; //preview bar
    //color chooser
    SMCColorChooser newCC;
    //constructor
    public SizeDB(){
        super(BTrek.getRBString("TArticleSize"));
        
        CSFrame = this;
        this.addWindowListener(this);
        
        createContent();
        pack();
        
        int frameWidth = CSFrame.getWidth();
        int frameHeight = CSFrame.getHeight();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                frameWidth,
                frameHeight);
    }
    /**********************************************************************
     * main function call of this class that creates the GUI interface for
     * main code database access
     **********************************************************************/
    private void createContent(){
        try{
           
            psSelSize = BTrek.getMasterDB().getPreStat(selSizeDB);
            psInsSize = BTrek.getMasterDB().getPreStat(insSizeDB);
            psDelSize = BTrek.getMasterDB().getPreStat(delSizeDB);
            psUpdSize = BTrek.getMasterDB().getPreStat(updSizeDB);
            psMoSizeDB = BTrek.getMasterDB().getPreStat(MoSizeDB);
            pschecksize = BTrek.getMasterDB().getPreStat(checksize);
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = CSFrame.getContentPane();
        JPanel csPane = new JPanel();
        csPane.setLayout(new GridLayout(1,3));
        csPane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,0,H_GAP));
        //created color and size panel
     //   colorPanel();
        sizePanel();
//        JPanel colorBorderPane = new JPanel();
//        colorBorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,H_GAP));
//        colorBorderPane.setLayout(new BorderLayout());
//        colorBorderPane.add(colorPanel, BorderLayout.CENTER);
//        
        JPanel sizeBorderPane = new JPanel();
        sizeBorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        sizeBorderPane.setLayout(new BorderLayout());
        sizeBorderPane.add(sizePanel, BorderLayout.CENTER);
        
//        csPane.add(colorBorderPane);
        csPane.add(sizeBorderPane);
        
        //created print button panel
        printButton = createPrintButton();
        
        //created close button panel
        closeButton = createCloseButton();
        
        exportButton = createExportButton();
        importButton = createImportButton();
        //colorsize_array
        importButton = new JButton(BTrek.getRBString("ImportButton"));
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
       
        colorsizeCB=new JComboBox(colorsize_array);
        colorsizeCB.setEnabled(false);
        colorsizeCB.setSelectedItem(colorsize_array[1]);
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
       buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addGlue();
//        buttonBuilder.addGridded(colorsizeCB);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(importButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(exportButton);
       // buttonBuilder.addGlue();
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel closePane = buttonBuilder.getPanel();
        
        closePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        
        JPanel framePane = new JPanel();
        framePane.setLayout(new BorderLayout());
        framePane.add(csPane, BorderLayout.CENTER);
        framePane.add(closePane, BorderLayout.SOUTH);
        
        contentPane.add(framePane, BorderLayout.CENTER);
        //after create all the components, set edit form disable
     //   enableColorEditForm(false);
        enableSizeEditForm(false);
        Export_Button();
        Import_Button();
    }
   
    /***************************************************
     * Creating sizePanel
     ***************************************************/
    private void sizePanel(){
        sizePanel = new SimpleInternalFrame(BTrek.getRBString("TArticleSize"));
        JPanel sizePanelContent = new JPanel();
        sizePanelContent.setLayout(new BorderLayout());
        //create and show database table
        sizeDBTable = new JTable();
        sizeDBSclPane = new JScrollPane(sizeDBTable);
        sizeDBSclPane.setPreferredSize(new Dimension(sizeDBTWidth,sizeDBTHeight));
        sizeDBSclPane.setMinimumSize(new Dimension(sizeDBTWidth,sizeDBTHeight));
        sizeDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        sizeDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        sizeDBSclPane.getViewport().setBackground(Color.WHITE);
        Border padding = new CompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,
                Color.LIGHT_GRAY), BorderFactory.createEmptyBorder(10,15,10,15));
        //create labels and buttons
        sizeTxt = new JTextField(15);
        sizeTxt.setDocument(new JTextFieldLimit(8));
        sizeDescTxt = new JTextField();
        sizeDescTxt.setDocument(new JTextFieldLimit(20));
        sOkButton = new JButton(BTrek.getRBString("OKButton"));
        sCancelButton = new JButton(BTrek.getRBString("CancelButton"));
        sNewButton = new JButton(BTrek.getRBString("NewButton"));
        sEditButton = new JButton(BTrek.getRBString("EditButton"));
        sDelButton = new JButton(BTrek.getRBString("DelButton"));
        SMCUtility.CheckTextFieldForComma(sizeTxt);
        SMCUtility.CheckTextFieldForComma(sizeDescTxt);
        FormLayout sizeFL = new FormLayout("105dlu, 5dlu, 15dlu, P:G",
                "P,F:P:G,1dlu,P,P,5dlu,P");
        PanelBuilder sizeBuilder = new PanelBuilder(sizeFL);
        CellConstraints cc = new CellConstraints();
        String DBSizeLabel = BTrek.getRBString("TArticleSize")/* + " " +BTrek.getRBString("AlphaNumericMsg")*/;
        sizeBuilder.addLabel(DBSizeLabel, cc.xywh(1,1,4,1));
        sizeBuilder.addLabel(BTrek.getRBString("CSDBSDesc"), cc.xy(1,4));
        sizeBuilder.add(sizeTxt, cc.xy(1,2));
        sizeBuilder.add(sizeDescTxt, cc.xywh(1,5,3,1));
        sizeBuilder.add(ButtonBarFactory.buildLeftAlignedBar(sOkButton,sCancelButton), cc.xywh(1,7,2,1));
        JPanel sizeEditPaneInner = sizeBuilder.getPanel();
        sizeEditPaneInner.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10,10,10,10)));
        //buttonPane ---------------------------------------
        JPanel newEditDelButtonPane =
                ButtonBarFactory.buildRightAlignedBar(sNewButton,sEditButton,sDelButton);
       // newEditDelButtonPane.setBackground(new Color(220,215,200));
        newEditDelButtonPane.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1,0,1,0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10,15,10,15)));
        JPanel sizeEditPane = new JPanel();
        sizeEditPane.setLayout(new BorderLayout());
        sizeEditPane.add(sizeEditPaneInner, BorderLayout.CENTER);
        sizeEditPane.add(newEditDelButtonPane, BorderLayout.SOUTH);
        sizePanelContent.add(sizeDBSclPane, BorderLayout.CENTER);
        sizePanelContent.add(sizeEditPane, BorderLayout.SOUTH);
        sizePanel.setContent(sizePanelContent);
        //display the database
        //and activate the button listeners
        displaySize();
        SMCUtility.displaySetting(sizeDBTable);
        sizeDBTableAction();
        sizeNewAction();
        sizeEditAction();
        sizeDeleteAction();
        sizeOkAction();
        sizeCancelAction();
    }
    /*******************************************************************
     *  Internal Functions/Procedures
     *
     *  1) Display Function and Configuration Functions on the
     *     display components
     *  2) ACTION functions for the table selection and buttions
     *  3) Other util functions ie createCloseButtons, enableEditForm
     *******************************************************************/
    
   
    public void displaySize(){
        Vector data;
        Vector colNames = new Vector();
        //colNames.add(new String("No."));
        colNames.add(BTrek.getRBString("TArticleSize"));
        colNames.add(BTrek.getRBString("TCCSDBSDesc"));
        
        try {
            Vector newRow;
            data = BTrek.getMasterDB().preQueryToVector(psSelSize);
            MyTableModel newTableModel = new MyTableModel(data, colNames);
            sizeDBTable.setModel(newTableModel);
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        //set the index column background to be grey
        TableColumnModel tcm = sizeDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        sizeDBTable.getTableHeader().setReorderingAllowed(false);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {50,200};
        for(int i=0; i < widthSize.length; i++){
            column = sizeDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    /***************************************************
     * return data for color & size (added for print)
     ***************************************************/
    //
    public Vector getTableData(int attribute){
        Vector rtnVec = null;
//        if (attribute==1){
//            String SelColorQuery = "SELECT Color, ColorDesc FROM color_db ORDER BY Color";
//            try{
//                rtnVec = BTrek.getMasterDB().queryToVector(SelColorQuery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//        }else{
            String SelSizeQuery = "SELECT Sizes, SizeDesc FROM size_db ORDER BY Sizes";
            try{
                rtnVec = BTrek.getMasterDB().queryToVector(SelSizeQuery);
            } catch (Exception ex){
                System.out.println(ex);
            }
  //      }
        return rtnVec;
    }
    //---------------- below are the action functions ---------------------
    /**************************************************************************
     * put listener to the search text field to do active search on main Table
     **************************************************************************/
  
    
    private void sizeDBTableAction(){
        //set table single selectionMode
        sizeDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel sizeRowSM = sizeDBTable.getSelectionModel();
        sizeRowSM.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent le) {
                int selectedRow;
                ListSelectionModel lsm = (ListSelectionModel)le.getSource();
                if (le.getValueIsAdjusting()) {
                    return;
                }
                if (lsm.isSelectionEmpty()) {
                    sizeTxt.setText("");
                    sizeDescTxt.setText("");
                } else {
                    //Display the selected row in the edit form
                    selectedRow = sizeDBTable.getSelectedRow();
                    int sizeCol = 0;
                    int sizeDescCol = 1;
                    //get the text value of size desc
                    sizeTxt.setText(sizeDBTable.getValueAt(selectedRow,sizeCol).toString());
                    sizeDescTxt.setText(sizeDBTable.getValueAt(selectedRow,sizeDescCol).toString());
                }
            }
        });
    }
    
    public void sizeNewAction(){
        sNewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enableSizeEditForm(true);
                sizeDBTable.clearSelection();
                sizeTxt.setText("");
                sizeDescTxt.setText("");
                sDelButton.setEnabled(false);
                //set the selection on the sizeTxt
                sizeTxt.requestFocus();
                //turn newAction Flag on
                SNewTrueEditFalseFlag = true;
            }
        });
    }
    
    public void sizeEditAction(){
        sEditButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String sizeDesc = sizeTxt.getText();
                sizeDesc = sizeDesc.trim();
                if(sizeDesc.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("Art_SizeDBErrSelEditMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    enableSizeEditForm(true);
                    sizeTxt.setEditable(false);
                    sDelButton.setEnabled(false);
                    sNewButton.setEnabled(false);
                    //turn newAction Flag on
                    SNewTrueEditFalseFlag = false;
                }
            }
        });
    }
    
    public void sizeDeleteAction(){
    sDelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String sizeCode = sizeTxt.getText();
                String sizeDesc = sizeDescTxt.getText();
                sizeCode = sizeCode.trim();
                sizeDesc = sizeDesc.trim();
                if (sizeCode.equals("")){
                    JOptionPane.showMessageDialog(CSFrame,
                            BTrek.getRBString("Art_SizeDBErrSelDelMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    try{
                        MoSizeDBVec = BTrek.getMasterDB().preQueryToVector(psMoSizeDB);
                        for(int k=0; k < MoSizeDBVec.size(); k++){
                            
                            if(sizeCode.equals(((Vector)MoSizeDBVec).elementAt(k).toString())){
                                
                                JOptionPane.showMessageDialog(null,BTrek.getRBString("CSDBCErrCodeInUse"), BTrek.getRBString("Message"), 1);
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
                    } catch (Exception ex2){
                        JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
                    }
                    String confirmTxt = BTrek.getRBString("CSDBSDelCfmMsg")+"\n"+ sizeDesc;
                    String confirmTitle = BTrek.getRBString("DelConfirmTitle");
                    int optionType = JOptionPane.YES_NO_OPTION;
                    int msgType = JOptionPane.WARNING_MESSAGE;
                    int selectedValue = JOptionPane.showConfirmDialog(CSFrame,
                            confirmTxt,
                            confirmTitle,
                            optionType,
                            msgType);
                    if(selectedValue == 0){
                        try{
                            psDelSize.setString(1, sizeCode);
                            BTrek.getMasterDB().preQueryToUpdateDB(psDelSize);
                        } catch (SQLException sqle){
                            try{
                                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                            } catch (Exception ex){
                                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                            }
                        }
                        displaySize();
                    }
                }
                sizeDBTable.clearSelection();
            }
        });
    }
    
    public void sizeOkAction(){
        sOkButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String sizeCode = sizeTxt.getText();
                String sizeDesc = sizeDescTxt.getText();
                sizeCode = sizeCode.trim();
                sizeDesc = sizeDesc.trim();
                //check if sizeDesc are empty or valid (no duplicate main code)
                if(sizeCode.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("Art_SizeErrNoCode"), BTrek.getRBString("Message"), 1);
                } else if(sizeDesc.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("Art_SizeErrNoDesc"), BTrek.getRBString("Message"), 1);
                } else {
                    try {
                        if(SNewTrueEditFalseFlag){ // if editForm is set to new mode
                            pschecksize.setString(1, sizeCode);
                            Vector pschecVec = BTrek.getMasterDB().preQueryToVector(pschecksize);
                            if(pschecVec.isEmpty()){
                                //send SQL query to insert
                                psInsSize.setString(1,sizeCode);
                                psInsSize.setString(2,sizeDesc);
                                BTrek.getMasterDB().preQueryToUpdateDB(psInsSize);
                            }else{
                                JOptionPane.showMessageDialog(null,BTrek.getRBString("errAlrdyExis"),BTrek.getRBString("ProdWarming"), 1);
                            }
                        } else{
                            //send SQL query to update
                            psUpdSize.setString(1,sizeDesc);
                            psUpdSize.setString(2,sizeCode);
                            BTrek.getMasterDB().preQueryToUpdateDB(psUpdSize);
                        }
                        //clear all the entry in the edit form
                        sizeTxt.setText("");
                        sizeDescTxt.setText("");
                        //turn on the other buttons
                        displaySize();
                        enableSizeEditForm(false);
                        sizeDBTable.clearSelection();
                        sDelButton.setEnabled(true);
                        sNewButton.setEnabled(true);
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
    
    public void sizeCancelAction(){
        sCancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enableSizeEditForm(false);
                sizeDBTable.clearSelection();
                sDelButton.setEnabled(true);
                sNewButton.setEnabled(true);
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
//                    if(colorsizeCB.getSelectedItem().toString().equals(BTrek.getRBString("CSDBColor"))){
//                        BTrek.get_empdata().exportcode="6";
//                        BTrek.get_empdata().Export_maincode(BTrek.getRBString("CSDBColor"));
//                    }
//                    else{
                       BTrek.get_empdata().exportcode="7";
                       BTrek.get_empdata().Export_maincode(BTrek.getRBString("CSDBSize"));
 //                   }
            }
        });
    }
     
     public void Import_Button() {
        importButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exportImport.frameName="ImportFrame";
                BTrek.get_empdata().createpasskeyFrame();
//                if(colorsizeCB.getSelectedItem().toString().equals(BTrek.getRBString("CSDBColor"))){
//                    BTrek.get_empdata().importcode="6";
//                }
//                else
//                {
                    BTrek.get_empdata().importcode="7";
 //               }
            }
        });
    }
    /*******************************************************
     *  enable/disable edit form of the main database
     *
     *  Note: need all components to form before call
     *        else will cause null pointer exception
     ******************************************************/
  
    
    public void enableSizeEditForm(boolean enable){
        if(enable){
            sizeTxt.setEditable(true);
            sizeDescTxt.setEditable(true);
            sOkButton.setEnabled(true);
            sCancelButton.setEnabled(true);
        } else{
            sizeTxt.setEditable(false);
            sizeDescTxt.setEditable(false);
            sOkButton.setEnabled(false);
            sCancelButton.setEnabled(false);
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
        CSFrame.show();
        displaySize();
      //  displayColor();
        if(CSFrame.getState() == Frame.ICONIFIED){
            CSFrame.setState(Frame.NORMAL);
        }
        CSFrame.toFront();
    }
    /************************************************
     * Create Print button
     ************************************************/
    private JButton createPrintButton() {
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PrintSMRT.printColorNSize("Size");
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
    /******************
     * set a color renderer for the table
     ******************/
    private void setUpColorRenderer(JTable table) {
        table.setDefaultRenderer(Color.class,
                new ColorRenderer(true));
    }
    private void closeFrame(){
        //close COM Port connection to stop reading RFID card
       // sCancelButton.doClick();
      //  cCancelButton.doClick();
        CSFrame.setVisible(false);
        CSFrame.dispose();
        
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
        BTrek.getSize().setAlwaysOnTop(false);
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(SizeDB.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //System.out.println("IF actived");
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}