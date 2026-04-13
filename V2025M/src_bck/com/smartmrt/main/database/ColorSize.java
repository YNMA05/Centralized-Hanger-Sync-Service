// $Id: ColorSize.java,v 1.7 2006/03/15 07:54:01 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 17 July 2003
 *
 * Modified for cutting room
 * Date: 15 April 2004
 *
 * Modified for color and size
 * Date:04/07/2017
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software: Database Color/Size
 * 
 * Modified Date        Description
 * 18/07/2017           Standardize uppercase to color code and description text field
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

public class ColorSize extends JFrame implements WindowListener{
    
    static ExportImportempdata exportImport = new ExportImportempdata();
    JFrame CSFrame;
    JFrame ColorPalletIFrame;
    SimpleInternalFrame colorPanel, sizePanel;
    JTable colorDBTable, sizeDBTable;
    JScrollPane colorDBSclPane, sizeDBSclPane;
    //database variable
  static String selColorDB = "SELECT Color, ColorDesc, RGB FROM COLOR_DB ORDER BY Color";
   // static String selSizeDB = "SELECT Sizes, SizeDesc FROM size_db ORDER BY Sizes";
    static String insColorDB = "INSERT INTO COLOR_DB (COLOR,COLORDESC,RGB) VALUES (?,?,?)";
  //  static String insSizeDB = "INSERT INTO size_db (Sizes, SizeDesc) VALUES (?,?)";
    static String delColorDB = "DELETE FROM COLOR_DB WHERE Color=?";
 //   static String delSizeDB = "DELETE FROM size_db WHERE Sizes=?";
    static String updColorDB = "UPDATE COLOR_DB SET ColorDesc=?, RGB=?  WHERE Color=?";
 //   static String updSizeDB = "UPDATE size_db SET SizeDesc=? WHERE Sizes=?";
    static String MoColorDB = "SELECT distinct designcolor FROM MOQUANTITY";
 //   static String MoSizeDB = "SELECT distinct sizes FROM MOQUANTITY";
    static String checkcolor = "SELECT COLOR FROM COLOR_DB WHERE COLOR=?";
    
    static String processDB = "SELECT PROCESSID,Description FROM PROCESSDB ORDER BY PROCESSID ";
    static String dsnnameDB = "SELECT DSNnameID,Description FROM DSNnameDB ORDER BY DSNnameID ";
     static PreparedStatement psSelColor;
   // static PreparedStatement psSelSize;
    static PreparedStatement psInsColor;
 //   static PreparedStatement psInsSize;
    static PreparedStatement psDelColor;
  //  static PreparedStatement psDelSize;
    static PreparedStatement psUpdColor;
 //   static PreparedStatement psUpdSize;
    static PreparedStatement psMoColorDB;
 //   static PreparedStatement psMoSizeDB;
    static PreparedStatement pscheckcolor;
    static PreparedStatement psprocessDB,psdsnnameDB;
    
    Vector MoColorDBVec;
    Vector MoSizeDBVec;
    
    boolean CNewTrueEditFalseFlag;
    boolean SNewTrueEditFalseFlag;
    
    //Display components
    
    static int H_GAP = 8;
    static int V_GAP = 8;
    
    static int colorDBTWidth = 650;
    static int colorDBTHeight = 300;
    
    
    //buttons & Field
    JLabel colorPallet;
     JTextField colorTxt, colorDescTxt;//processTxt;
    JComboBox processCB, designCB;
    JButton setPalletButton;
    JButton cOkButton, cCancelButton, sOkButton, sCancelButton;
    JButton cNewButton, cDelButton, cEditButton, sNewButton, sDelButton, sEditButton;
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
    public ColorSize(){
        super(BTrek.getRBString("CSDBFrameTitle"));
        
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
            psSelColor = BTrek.getMasterDB().getPreStat(selColorDB);
            psInsColor = BTrek.getMasterDB().getPreStat(insColorDB);
            psDelColor = BTrek.getMasterDB().getPreStat(delColorDB);
            psUpdColor = BTrek.getMasterDB().getPreStat(updColorDB);
            //psSelSize = BTrek.getMasterDB().getPreStat(selSizeDB);
           // psInsSize = BTrek.getMasterDB().getPreStat(insSizeDB);
           // psDelSize = BTrek.getMasterDB().getPreStat(delSizeDB);
          //  psUpdSize = BTrek.getMasterDB().getPreStat(updSizeDB);
          psMoColorDB = BTrek.getMasterDB().getPreStat(MoColorDB);
//            psMoSizeDB = BTrek.getMasterDB().getPreStat(MoSizeDB);
            pscheckcolor = BTrek.getMasterDB().getPreStat(checkcolor);
            psprocessDB = BTrek.getMasterDB().getPreStat(processDB);
            psdsnnameDB = BTrek.getMasterDB().getPreStat(dsnnameDB);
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
        colorPanel();
        //sizePanel();
        JPanel colorBorderPane = new JPanel();
        colorBorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,H_GAP));
        colorBorderPane.setLayout(new BorderLayout());
        colorBorderPane.add(colorPanel, BorderLayout.CENTER);
        
        //JPanel sizeBorderPane = new JPanel();
        //sizeBorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
      //  sizeBorderPane.setLayout(new BorderLayout());
      //  sizeBorderPane.add(sizePanel, BorderLayout.CENTER);
        
        csPane.add(colorBorderPane);
       // csPane.add(sizeBorderPane);
        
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
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addGlue();
        //buttonBuilder.addGridded(colorsizeCB);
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
        enableColorEditForm(false);
        //enableSizeEditForm(false);
        Export_Button();
        Import_Button();
    }
    
    /***************************************************
     * Creating colorPanel
     ***************************************************/
    private void colorPanel(){
        colorPanel = new SimpleInternalFrame(BTrek.getRBString("CSDBColor"));
        
        JPanel colorPanelContent = new JPanel();
        colorPanelContent.setLayout(new BorderLayout());
        
        //create and show database table
        colorDBTable = new JTable();
        
        colorDBSclPane = new JScrollPane(colorDBTable);
        colorDBSclPane.setPreferredSize(new Dimension(colorDBTWidth,colorDBTHeight));
        colorDBSclPane.setMinimumSize(new Dimension(colorDBTWidth,colorDBTHeight));
        colorDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        
        Border padding = new CompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,
                Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(10,15,10,15));
        
        colorDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        colorDBSclPane.getViewport().setBackground(Color.WHITE);
        
        //create labels and buttons
        colorTxt = new JTextField(15);
        colorTxt.setDocument(new JTextFieldLimit(8));
        colorDescTxt = new JTextField();
        colorDescTxt.setDocument(new JTextFieldLimit(20));
        colorPallet = new JLabel("");
processCB = new JComboBox();
        processCB.setEnabled(false);
        designCB = new JComboBox();
        designCB.setEnabled(false);							
        setPalletButton = new JButton(BTrek.getRBString("ChooseButton"));
        cOkButton = new JButton(BTrek.getRBString("OKButton"));
        cCancelButton = new JButton(BTrek.getRBString("CancelButton"));
        cNewButton = new JButton(BTrek.getRBString("NewButton"));
        cEditButton = new JButton(BTrek.getRBString("EditButton"));
        cDelButton = new JButton(BTrek.getRBString("DelButton"));
        colorPallet.setBorder(new LineBorder(Color.DARK_GRAY));
        colorPallet.setOpaque(true);
        
        SMCUtility.CheckTextFieldForComma(colorTxt);
        SMCUtility.CheckTextFieldForComma(colorDescTxt);
        
        FormLayout colorFL = new FormLayout("105dlu, 5dlu, 15dlu, 2dlu, P",
                  "P,F:P:G,1dlu,P,P,15dlu,P,P,25dlu,P,P");
        
        PanelBuilder colorBuilder = new PanelBuilder(colorFL);
        CellConstraints cc = new CellConstraints();
        String DBColorLabel = BTrek.getRBString("CSDBColor")/* + " " + BTrek.getRBString("AlphaNumericMsg")*/;
        colorBuilder.addLabel(DBColorLabel, cc.xywh(1,1,5,1));
        colorBuilder.addLabel(BTrek.getRBString("CSDBCDesc"), cc.xy(1,4));
        colorBuilder.add(colorTxt, cc.xy(1,2));
        colorBuilder.add(colorPallet, cc.xy(3,2));
        colorBuilder.add(colorDescTxt, cc.xywh(1,5,3,1));
        colorBuilder.add(setPalletButton, cc.xy(5,2));
	//colorBuilder.addLabel(BTrek.getRBString("CDSN"), cc.xywh(1,6,3,1));
        //colorBuilder.add(designCB, cc.xy(1,7));
        //colorBuilder.addLabel(BTrek.getRBString("CProcess"), cc.xywh(1,8,3,1));
        //colorBuilder.add(processCB, cc.xy(1,9));																   
        colorBuilder.add(ButtonBarFactory.buildLeftAlignedBar(cOkButton,cCancelButton), cc.xywh(1,10,5,1));
        JPanel colorEditPaneInner = colorBuilder.getPanel();
        colorEditPaneInner.setBorder(new CompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,
                Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(10,10,10,10)));
        //buttonPane ---------------------------------------
        JPanel newEditDelButtonPane =
                ButtonBarFactory.buildRightAlignedBar(cNewButton,cEditButton,cDelButton);
        
        //newEditDelButtonPane.setBackground(new Color(220,215,200));
        newEditDelButtonPane.setBorder(new CompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,
                Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(10,15,10,15)));
        
        JPanel colorEditPane = new JPanel();
        colorEditPane.setLayout(new BorderLayout());
        colorEditPane.add(colorEditPaneInner, BorderLayout.CENTER);
        colorEditPane.add(newEditDelButtonPane, BorderLayout.SOUTH);
        colorPanelContent.add(colorDBSclPane, BorderLayout.CENTER);
        colorPanelContent.add(colorEditPane, BorderLayout.SOUTH);
        colorPanel.setContent(colorPanelContent);
        //display the database
        //and activate the button listeners
        displayColor();
        SMCUtility.displaySetting(colorDBTable);
        colorDBTableAction();
        colorNewAction();
        colorEditAction();
        colorDeleteAction();
        colorOkAction();
        colorCancelAction();
        colorSelectionAction();
    }
    /***************************************************
     * Creating sizePanel
     ***************************************************/
    
    /*******************************************************************
     *  Internal Functions/Procedures
     *
     *  1) Display Function and Configuration Functions on the
     *     display components
     *  2) ACTION functions for the table selection and buttions
     *  3) Other util functions ie createCloseButtons, enableEditForm
     *******************************************************************/
    
    /************************************************
     * execute SQL query to fetch all data from main
     * database and display it in the table
     ************************************************/
    public void displayColor(){
        Vector data;
        Vector colName = new Vector();
        colName.add(BTrek.getRBString("TCCSDBColor"));
        colName.add(BTrek.getRBString("TCCSDBCDesc"));
        colName.add(BTrek.getRBString("TCCSDBColor"));
	//colName.add(BTrek.getRBString("CProcess"));
        //colName.add(BTrek.getRBString("CDSN"));					 
       try {
            data = BTrek.getMasterDB().preQueryToVector(psSelColor);
            //convert RGB integer value to actual color
            int colorCol = 2;
            int RGBValue;
            Color newColor;
            for(int i=0; i< data.size(); i++){
                RGBValue = Integer.parseInt(((Vector)data.elementAt(i)).elementAt(colorCol).toString());
                //set the column with new Color
                newColor = new Color(RGBValue);
                ((Vector)data.elementAt(i)).setElementAt(newColor, colorCol);
            }
            MyTableModel myModel = new MyTableModel(data, colName);
            colorDBTable.setModel(myModel);
            setUpColorRenderer(colorDBTable);
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        //set the index column background to be grey
        TableColumnModel tcm = colorDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        colorDBTable.getTableHeader().setReorderingAllowed(false);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {90,100,120};
        for(int i=0; i < widthSize.length; i++){
            column = colorDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    
   
    /***************************************************
     * return data for color & size (added for print)
     ***************************************************/
    //
    public Vector getTableData(int attribute){
        Vector rtnVec = null;
       // if (attribute==1){
            String SelColorQuery = "SELECT Color, ColorDesc FROM color_db ORDER BY Color";
            try{
                rtnVec = BTrek.getMasterDB().queryToVector(SelColorQuery);
            } catch (Exception ex){
                System.out.println(ex);
            }
       // }else{
        //    String SelSizeQuery = "SELECT Sizes, SizeDesc FROM size_db ORDER BY Sizes";
        //    try{
       //         rtnVec = BTrek.getMasterDB().queryToVector(SelSizeQuery);
      //      } catch (Exception ex){
      //          System.out.println(ex);
       //     }
        
        return rtnVec;
    }
    //---------------- below are the action functions ---------------------
    /**************************************************************************
     * put listener to the search text field to do active search on main Table
     **************************************************************************/
    /***********
     * put listener to the maincode database selection
     ***********/
    private void colorDBTableAction(){
        //set table single selectionMode
    colorDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel colorRowSM = colorDBTable.getSelectionModel();
        colorRowSM.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent le) {
                int selectedRow;
                
                ListSelectionModel lsm = (ListSelectionModel)le.getSource();
                
                if (le.getValueIsAdjusting()) {
                    return;
                }
                if (lsm.isSelectionEmpty()) {
                    colorTxt.setText("");
                    colorDescTxt.setText("");
                    //processCB.setSelectedItem("");
                    //designCB.setSelectedItem("");
                    colorPallet.setBackground(new Color(224,223,227));
                } else {
                    //Display the selected row in the edit form
                    selectedRow = colorDBTable.getSelectedRow();
                    int colorCol = 0;
                    int colorDescCol = 1;
                    int palletCol = 2;
                    //get the text value of color desc
                    colorTxt.setText(colorDBTable.getValueAt(selectedRow,colorCol).toString());
                    colorDescTxt.setText(colorDBTable.getValueAt(selectedRow,colorDescCol).toString());
                    //designCB.setSelectedItem(colorDBTable.getValueAt(selectedRow,4).toString());
                    //processCB.setSelectedItem(colorDBTable.getValueAt(selectedRow,3).toString());
                    //get cell background color
                    TableCellRenderer colorCellRenderer =
                            colorDBTable.getCellRenderer(selectedRow, palletCol);
                    Component newC =
                            colorDBTable.prepareRenderer(colorCellRenderer, selectedRow, palletCol);
                    colorPallet.setBackground(newC.getBackground());
                }
            }
        });
    }
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
    public void colorNewAction(){
        cNewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enableColorEditForm(true);
                colorDBTable.clearSelection();
                colorTxt.setText("");
                colorDescTxt.setText("");
		//		 processCB.setSelectedItem("");
                //designCB.setSelectedItem("");						
                colorPallet.setBackground(new Color(224,223,227));
                cDelButton.setEnabled(false);
                cEditButton.setEnabled(false);
                //set the selection on the colorTxt
                colorTxt.requestFocus();
                //turn newAction Flag on
                CNewTrueEditFalseFlag = true;
            }
        });
    }
    
    public void colorDeleteAction(){
        cDelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                String colorDesc = colorTxt.getText();
                colorDesc = colorDesc.trim();
                
                if (colorDesc.equals("")){
                    JOptionPane.showMessageDialog(CSFrame,
                            BTrek.getRBString("CSDBCErrSelDelMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    try{
                        MoColorDBVec = BTrek.getMasterDB().preQueryToVector(psMoColorDB);
                        
                        for(int k=0; k < MoColorDBVec.size(); k++){
                            
                            if(colorDesc.equals(((Vector)MoColorDBVec).elementAt(k).toString())){
                                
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
                    
                    String confirmTxt = BTrek.getRBString("CSDBCDelCfmMsg")+"\n"+colorDesc;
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
                            psDelColor.setString(1, colorDesc);
                            BTrek.getMasterDB().preQueryToUpdateDB(psDelColor);
                        } catch (SQLException sqle){
                            try{
                                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                            } catch (Exception ex){
                                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                            }
                        }
                        displayColor();
                    }
                }
                colorDBTable.clearSelection();
            }
        });
    }
    
    public void colorEditAction(){
        cEditButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String colorDesc = colorTxt.getText();
               // String colorDesc = colorDescTxt.getText();
               // colorCode = colorCode.trim();
                colorDesc = colorDesc.trim();
                
                if(colorDesc.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("CSDBCErrSelEditMsg"), BTrek.getRBString("Message"), 1);
              //  }else if(colorCode.equals("")){
              //      JOptionPane.showMessageDialog(null,BTrek.getRBString("CSDBCErrSelEditMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    enableColorEditForm(true);
                    colorTxt.setEditable(false);
                    cDelButton.setEnabled(false);
                    cNewButton.setEnabled(false);
                    //put the selection on the setPallet Button
                    setPalletButton.requestFocus(true);
                    //turn newAction Flag on
                    CNewTrueEditFalseFlag = false;
                }
            }
        });
    }
    
    public void colorOkAction(){
        cOkButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                colorDescTxt.setText(colorDescTxt.getText().toUpperCase());
                colorTxt.setText(colorTxt.getText().toUpperCase());
                String colorCode = colorDescTxt.getText();
                String colorDesc = colorTxt.getText();
                int colorRGB = colorPallet.getBackground().getRGB();
                if (colorRGB == -2039837){
                    Color white = new Color(255,255,255);
                    colorRGB = white.getRGB();
                }
                if(colorCode.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("CSDBCErrNoColor"), BTrek.getRBString("Message"), 1);
                } else if(colorDesc.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("CSDBCErrNoColorDesc"), BTrek.getRBString("Message"), 1);
                }
                else {
                    
                    String S1= new String(colorDescTxt.getText());
                    String S2= new String(colorTxt.getText());
                    int S3 =	colorPallet.getBackground().getRGB();
                    //String S4= new String(processCB.getSelectedItem().toString());
                   // String S5= new String(designCB.getSelectedItem().toString());
                    
                    
                    
                    // if no entry for color pallet (background color), then store white color
                    
                    
                    //check if colorDesc are empty or valid (no duplicate main code)
                    
                    if(CNewTrueEditFalseFlag){ // if editForm is set to new mode
                        insertColorcode(S1,S2,S3);
                        displayColor();
                    } else{
                        //send SQL query to update
                        updateColorcode(S1,S2,S3);
                        displayColor();
                    }
                    //clear all the entry in the edit form
                    colorTxt.setText("");
                    colorDescTxt.setText("");
                    //processCB.setSelectedItem("");
                   // designCB.setSelectedItem("");
                    colorPallet.setBackground(new Color(224,223,227));
                    //turn on the other buttons
                    displayColor();
                    enableColorEditForm(false);
                    colorDBTable.clearSelection();
                    cDelButton.setEnabled(true);
                    cEditButton.setEnabled(true);
                    cNewButton.setEnabled(true);
                }
        }
    });
    }
	
	
	private void updateColorcode(String color, String colordesc,
        int colorrgb) {

        String updateColor =  "UPDATE COLOR_DB "+
                "SET COLORDESC=N'"+color+"\',"+
                "RGB=N'"+colorrgb+"\'"+
               
                "WHERE COLOR=\'"+colordesc+"\'";
        try{
            BTrek.getMasterDB().queryToUpdateDB(updateColor);
           MoColorDBVec = BTrek.getMasterDB().preQueryToVector(psMoColorDB);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
    }
    // Insert into database;
    
    private void insertColorcode(String color,String colordesc,
        int colorrgb) {

        String insertColor ="INSERT INTO COLOR_DB "+
                "(COLOR,COLORDESC,RGB"
                + ")"+
                "VALUES(N'"+
                colordesc+"\',N'"+
                color+"\',N'"+
                colorrgb+ "')";          
        try{
            BTrek.getMasterDB().queryToUpdateDB(insertColor);
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
    }
	
	
	
	
    public void colorCancelAction(){
    cCancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enableColorEditForm(false);
                colorDBTable.clearSelection();
                cDelButton.setEnabled(true);
                cEditButton.setEnabled(true);
                cNewButton.setEnabled(true);
            }
        });
    }
    
    public void colorSelectionAction(){
        setPalletButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                //call global colorChooser and pass in the component for return values
                BTrek.getSMCColorChooser().setImpactComponent(colorPallet);
                BTrek.getSMCColorChooser().showFrame();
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
                // if(colorsizeCB.getSelectedItem().toString().equals(BTrek.getRBString("CSDBColor"))){
                        CSFrame.setAlwaysOnTop(false);
                        BTrek.get_empdata().exportcode="6";
                        BTrek.get_empdata().Export_maincode(BTrek.getRBString("CSDBColor"));
                   // }else{
                    //    BTrek.get_empdata().exportcode="7";
                   //    BTrek.get_empdata().Export_maincode(BTrek.getRBString("CSDBSize"));
                    //}
            }
        });
    }
     
     public void Import_Button() {
        importButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exportImport.frameName="ImportFrame";
                BTrek.get_empdata().createpasskeyFrame();
               // if(colorsizeCB.getSelectedItem().toString().equals(BTrek.getRBString("CSDBColor"))){
                    BTrek.get_empdata().importcode="6";
                //}else{
                //    BTrek.get_empdata().importcode="7";
                }
            
        });
}
    /*******************************************************
     *  enable/disable edit form of the main database
     *
     *  Note: need all components to form before call
     *        else will cause null pointer exception
     ******************************************************/
    public void enableColorEditForm(boolean enable){
        if(enable){
            colorTxt.setEditable(true);
            colorDescTxt.setEditable(true);
            //processCB.setEnabled(true);
           // designCB.setEnabled(true);						   
            colorPallet.setEnabled(true);
            colorPallet.setBorder(new LineBorder(Color.DARK_GRAY));
            setPalletButton.setEnabled(true);
            cOkButton.setEnabled(true);
            cCancelButton.setEnabled(true);
        } else{
            colorTxt.setEditable(false);
            colorDescTxt.setEditable(false);
	   //  processCB.setEnabled(false);
           // designCB.setEnabled(false);							
            colorPallet.setEnabled(false);
            colorPallet.setBorder(new LineBorder(Color.LIGHT_GRAY));
            setPalletButton.setEnabled(false);
            cOkButton.setEnabled(false);
            cCancelButton.setEnabled(false);
        }
    }
    
    private void refreshprocessCB(){
	
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            //psprocessDB,psdsnnameDB;
            resultVec = BTrek.getMasterDB().preQueryToVector(psprocessDB);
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
            processCB.setModel(resultModel);
            //colorCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
  
  private void refreshdsnCB(){ //refreshprocessCB();refreshdsnCB();
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            //psprocessDB,psdsnnameDB;
            resultVec = BTrek.getMasterDB().preQueryToVector(psdsnnameDB);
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
            designCB.setModel(resultModel);
            //colorCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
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
        refreshprocessCB();
        refreshdsnCB();
        displayColor();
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
               PrintSMRT.printColorNSize("Color");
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
       // cCancelButton.doClick();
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
        BTrek.getColorSize().setAlwaysOnTop(false);
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(ColorSize.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //System.out.println("IF actived");
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}