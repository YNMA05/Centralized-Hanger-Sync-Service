// $Id: MainCode.java,v 1.5 2006/01/19 00:56:05 Singapore Machinery Exp $
//GUI salve
/*********************************************************
 * Created by Singapore Machinery
 * Date: 5 May 2003
 *
 * SMC prototype:
 * MainCode is the module that creates GUI for Main Operation Code
 * database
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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BlendID extends JFrame
            implements WindowListener
{
    //internal field
    //******** GUI variable
    JFrame setFrame;
    SimpleInternalFrame setPane;
    JPanel editPane;
    // Database variable
    static String checksetDB = "SELECT BLENDID FROM BLENDDB WHERE BLENDID=? ";
    static String insSetDB = "INSERT INTO BLENDDB (BLENDID, DESCRIPTION) VALUES (?,?)";
    static String updateSetDB = "UPDATE BLENDDB set DESCRIPTION=? WHERE BLENDID=?";
    static String delSetDB = "DELETE FROM BLENDDB WHERE BLENDID=?";
 //   static String selSize = "select SIZES from SIZE_DB";
    //static String OperationDB = "SELECT DISTINCT SETID FROM SET";
    static PreparedStatement psInsert;
    static PreparedStatement psDelete;
    static PreparedStatement psUpdate;
    static PreparedStatement psOperation;
   // static PreparedStatement psselSize;
    static PreparedStatement pschecksetDB;
    //table and its components to display respective database
    JScrollPane setDBSclPane;
    JTable setDBTable;
    MyTableModel setDBTM;
    JTextField BlendTxt;
    JTextField descTxt;
  //  JTextField SetSizeTxt;
    SimpleInternalFrame editForm;
    JButton okButton;
    JButton cancelButton;

    JButton printButton;
    JButton newButton;
    JButton editButton;
    JButton delButton;
    JButton closeButton;
    JButton exportButton;
    JButton importButton;
   // JComboBox SetSizeCB;
  //  JTable SetSize;
    static int H_GAP = 8;
    static int V_GAP = 8;

    static int setDBTWidth = 400;
    static int setDBTHeight = 450;
    // new/edit flag
    boolean newTrueEditFalseFlag;

    Vector setColName;
    Vector OperationVec;
 	 	
    static ExportImportempdata exportImport = new ExportImportempdata(); 
    
    //constructor
    public BlendID(){
        super(BTrek.getRBString("TCDDBBlendRatioDB"));

        setFrame = this;
        this.addWindowListener(this);

        //create col name for the table
        setColName = new Vector();
       // setColName.add(BTrek.getRBString("SDBCodeShort"));
        setColName.add(BTrek.getRBString("TCDDBBlendRatioID"));
        setColName.add(BTrek.getRBString("SsizeDBDesc"));

        createContent();
        pack();

        int frameWidth = setFrame.getWidth();
        int frameHeight = setFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }
    /**********************************************************************
     * set function call of this class that creates the GUI interface for
     * set code database access
     **********************************************************************/
    private void createContent (){
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = setFrame.getContentPane();
        JPanel framePane = new JPanel();
        //create Panel for set database table and the edit form
        setDBPanel();
        editFormPanel();

        framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        framePane.setLayout(new BorderLayout(H_GAP, V_GAP));

        JPanel pusher = new JPanel();
        pusher.setLayout(new BorderLayout());
        pusher.add(editPane, BorderLayout.SOUTH);
        //arrange the panel accordingly
        framePane.add(setPane, BorderLayout.CENTER);
        framePane.add(pusher, BorderLayout.EAST);

        contentPane.add(framePane, BorderLayout.CENTER);
        /*******************************************************
         * set the initial setting after all component is formed
         *******************************************************/
        enableEditForm(false); //need all components to form before call
    }
    /***************************************************
     * Creating MainCodePanel
     ***************************************************/
    private void setDBPanel(){
        setPane = new SimpleInternalFrame(BTrek.getRBString("TCDDBBlendRatioID"));

        JPanel setPaneContent = new JPanel();
        setPaneContent.setLayout(new BorderLayout());
        
        exportButton = createExportButton();
        importButton = createImportButton();
        
        importButton = new JButton(BTrek.getRBString("ImportButton"));
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        
        //create and show database table
        setDBTable = new JTable();
        setDBSclPane = new JScrollPane(setDBTable);
        setDBSclPane.setPreferredSize(new Dimension(setDBTWidth,setDBTHeight));
        setDBSclPane.setMinimumSize(new Dimension(setDBTWidth,setDBTHeight));
        setDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        setDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        setDBSclPane.getViewport().setBackground(Color.WHITE);
       //build panel on bottom for export and import button
        ButtonBarBuilder OKCancelButtonBuilder = new ButtonBarBuilder();
        OKCancelButtonBuilder.addGridded(importButton);
        OKCancelButtonBuilder.addGlue();
        OKCancelButtonBuilder.addRelatedGap();
        OKCancelButtonBuilder.addGridded(exportButton);
        OKCancelButtonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        FormLayout form = new FormLayout("60dlu, 150dlu, 40dlu", "5dlu,P,5dlu"); // Emergency Contact
        PanelBuilder formBuilder = new PanelBuilder(form);
        CellConstraints cc = new CellConstraints();
        JPanel okCancelPane = OKCancelButtonBuilder.getPanel();
        formBuilder.add(okCancelPane,cc.xy(2,2));
        okCancelPane.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0, Color.LIGHT_GRAY),
        new EmptyBorder(5,5,5,5)));
        okCancelPane.setBackground(new Color(220,215,200));
        setPaneContent.add(formBuilder.getPanel(), BorderLayout.SOUTH);
        setPaneContent.add(setDBSclPane, BorderLayout.CENTER);

        setPane.setContent(setPaneContent);

        //execute the prestatement
        try{
            psInsert = BTrek.getMasterDB().getPreStat(insSetDB);//getDB().getPreStat(insSetDB);
            psDelete = BTrek.getMasterDB().getPreStat(delSetDB);
            psUpdate = BTrek.getMasterDB().getPreStat(updateSetDB);
           // psselSize= BTrek.getMasterDB().getPreStat(selSize);
            pschecksetDB = BTrek.getMasterDB().getPreStat(checksetDB);
         //   psOperation = BTrek.getMasterDB().getPreStat(OperationDB);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        //fetch setDB code database and display them in the table
        displaySet();
        SMCUtility.displaySetting(setDBTable);
        setDBTableAction();
        Export_Button();
        Import_Button();
    }
    /******************************************
     ***************
     * Creating editFormPanel which includes the buttons panel
     *********************************************************/
    private void editFormPanel(){
        editPane = new JPanel();
        editPane.setLayout(new BoxLayout(editPane, BoxLayout.Y_AXIS));
        // -- create edit form -----------------------------
        editForm = new SimpleInternalFrame(BTrek.getRBString("EditFormTitle"));
        JPanel editFormContent = new JPanel();
        editFormContent.setBorder(BorderFactory.createEmptyBorder(5,10,10,10));
        editFormContent.setLayout(new BorderLayout());

        // edit-form components
        BlendTxt = new JTextField(25);
//        BlendTxt.setInputVerifier(SMCUtility.NumVerifier);
        BlendTxt.setDocument(new JTextFieldLimit(25));
//
//        BlendTxt.addFocusListener(new FocusAdapter() {
//        public void focusLost(FocusEvent e) {
//          if((!(BlendTxt.getText().toString().isEmpty())) && BlendTxt.getText().toString().length()<4) 
//          {
//              JOptionPane.showMessageDialog(null,"Please Enter 4 Digit Main Code");
//              BlendTxt.requestFocus();
//              return;
//          }
//        }
//        });
//        SetSizeCB = new JComboBox();
//        SetSizeCB.setMaximumRowCount(6);
//        SetSizeTxt = new JTextField(8);
//        SetSizeTxt.setDocument(new JTextFieldLimit(10));
        
        descTxt = new JTextField(20);
        descTxt.setDocument(new JTextFieldLimit(100));

        okButton = new JButton(BTrek.getRBString("OKButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        
        //layout the components

        FormLayout form = new FormLayout("80dlu,80dlu","B:P,P,1dlu,B:P,P,5dlu,P");
        PanelBuilder formBuilder = new PanelBuilder(form);
        CellConstraints cc = new CellConstraints();
        formBuilder.addLabel(BTrek.getRBString("TCDDBBlendRatioID")+"*", cc.xywh(1,1,2,1));
        formBuilder.add(BlendTxt, cc.xy(1,2));
        formBuilder.addLabel(BTrek.getRBString("SsizeDBDesc")+"*", cc.xywh(1,4,2,1));
        formBuilder.add(descTxt, cc.xywh(1,5,2,1));
        formBuilder.add(ButtonBarFactory.buildLeftAlignedBar(okButton, cancelButton),cc.xywh(1,7,2,1));

        editFormContent.add(formBuilder.getPanel(), BorderLayout.CENTER);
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

        editPane.add(editForm);
        editPane.add(buttonBuilder.getPanel());
        //********** put action to the button
        printAction();
        newAction();
        editAction();
        deleteAction();

        okAction();
        cancelAction();
        
        SMCUtility.CheckTextFieldForComma(BlendTxt);
        SMCUtility.CheckTextFieldForComma(descTxt);
//        SMCUtility.CheckTextFieldForComma(SetSizeTxt);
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
     * execute SQL query to fetch all data from set
     * database and display it in the table
     ************************************************/
    public void displaySet(){
        String Query = "SELECT BLENDID, Description from BLENDDB ORDER BY BLENDID";
        try{
            //System.out.println("%%%%%%% Query to display set!");
            setDBTM = new MyTableModel(BTrek.getMasterDB().queryToVector(Query), setColName);
            TableSorter sorter = new TableSorter(setDBTM);
            setDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(setDBTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
        }
        setDBTable.getTableHeader().setReorderingAllowed(false);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {100,300};
        for(int i=0; i < widthSize.length; i++){
            column = setDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
        setDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
    }
    //---------------- below are the action functions ---------------------
    /***********
     * put listener to the sPOOCESScode database selection
     ***********/
    private void setDBTableAction(){
        //********** set action on setDB Table selection **************
        //set table single selectionMode
        setDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel setRowSM = setDBTable.getSelectionModel();
        setRowSM.addListSelectionListener(new ListSelectionListener() {
                                               public void valueChanged(ListSelectionEvent le) {
                                                   int selectedRow;
                                                   ListSelectionModel lsm = (ListSelectionModel)le.getSource();
                                                   if (le.getValueIsAdjusting()) {
                                                       return;
                                                   }
                                                   if (lsm.isSelectionEmpty()) {
                                                       BlendTxt.setText("");
                                                       descTxt.setText("");
//                                                       SetSizeTxt.setText("");
                                                      // SetSizeCB.setSelectedItem("");
                                                   }
                                                   else {
                                                       //Display the selected row in the edit form
                                                       selectedRow = setDBTable.getSelectedRow();
                                                       int setCol = 0;
                                                       int DescCol = 1;
                                                       BlendTxt.setText(setDBTable.getValueAt(selectedRow,setCol).toString());
                                                       descTxt.setText(setDBTable.getValueAt(selectedRow,DescCol).toString());
//                                                       SetSizeTxt.setText(setDBTable.getValueAt(selectedRow,2).toString());
                                                       //SetSizeCB.setSelectedItem(setDBTable.getValueAt(selectedRow,2).toString());
                                                   }
                                               }
                                           });
    }
    public void deleteAction(){
        delButton.addActionListener(new ActionListener() {
                                        public void actionPerformed(ActionEvent e) {
                                            String setID = BlendTxt.getText();
                                            //else do nothing
                                            enableEditForm(false);
                                            setID = setID.trim();
                                            if (setID.equals("")){
                                                JOptionPane.showMessageDialog(setFrame,
                                                 BTrek.getRBString("BlendDBErrSelDelMsg"), BTrek.getRBString("Message"), 1);
                                            }
                                            else {
//                                                    try{
//                                                       OperationVec = BTrek.getMasterDB().preQueryToVector(psOperation);
//                                                        
//                                                        for(int k=0; k < OperationVec.size(); k++){
//                                                            
//                                                            if(setID.equals(((Vector)OperationVec).elementAt(k).toString())){
//                                                                
//                                                                JOptionPane.showMessageDialog(null,BTrek.getRBString("MDBErrCodeInUse"), BTrek.getRBString("Message"), 1);
//                                                                return;
//                                                            }
//                                                        }
//                                                    } catch (SQLException sqle){
//                                                        try{
//                                                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
//                                                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
//                                                        } catch (Exception ex){
//                                                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
//                                                        }
//                                                    } 
//                                                    catch (Exception ex2){
//                                                        JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
//                                                    }
                                                String confirmTxt = BTrek.getRBString("SsizeDBDelCfmMsg") +"\n"
                                                                    + setID;
                                                String confirmTitle = BTrek.getRBString("DelConfirmTitle");
                                                int optionType = JOptionPane.YES_NO_OPTION;
                                                int msgType = JOptionPane.WARNING_MESSAGE;
                                                int selectedValue = JOptionPane.showConfirmDialog(setFrame,
                                                                    confirmTxt,
                                                                    confirmTitle,
                                                                    optionType,
                                                                    msgType);
                                                if(selectedValue == 0){
                                                    try{
                                                        psDelete.setString(1, setID);
                                                       // psDelete.setString(2,SetSizeTxt.getText());
                                                      //  psDelete.setString(2, SetSizeCB.getSelectedItem().toString());
                                                        BTrek.getMasterDB().preQueryToUpdateDB(psDelete);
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
                                                    displaySet();
                                                }
                                            }
                                            setDBTable.clearSelection();
                                        }
                                    });
    }

    public void printAction(){
        printButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                             //PrintSMRT.printSetSizePage();
                                              Vector colName = new Vector();
                                              colName.add("DATA_BlendRatioID");
                                              colName.add("DATA_SDBDesc");
                                              PrintSMRT.printAdd_databasePage("BlendID.xml",colName,getTableData(),"SDBBlendRatioID",
                                                      "TCDDBBlendRatioID","SDBDesc","Blend");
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
                                           // SetSizeCB.setEnabled(true);
                                            //clear all the entry in the edit form
                                            BlendTxt.setText("");
                                            descTxt.setText("");
//                                            SetSizeTxt.setText("");
                                         //   SetSizeCB.setSelectedItem("");
                                            //set selection focus on BlendTxt and clear other selection
                                            BlendTxt.requestFocus();
                                            setDBTable.clearSelection();
                                            //turn newAction Flag on
                                            newTrueEditFalseFlag = true;
                                        }
                                    });
    }

    public void editAction(){
        editButton.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e) {
                                             //check if SetCode is selected
                                             String setID = BlendTxt.getText();
                                             setID = setID.trim();
                                             if(setID.equals("")){
                                                 JOptionPane.showMessageDialog(null,BTrek.getRBString("BlendDBErrSelEditMsg"), BTrek.getRBString("Message"), 1);
                                             }
                                             else {
                                                 //turn on editForm enable
                                                 enableEditForm(true);
                                                 //turn off the other buttons when new Form is selected
                                                 newButton.setEnabled(false);
                                                 delButton.setEnabled(false);
                                                 //no modification of the set code
                                                 BlendTxt.setEditable(false);
                                                 //set selection focus on descTxt
                                                 descTxt.requestFocus();
                                                 //turn editAction Flag on
                                                 newTrueEditFalseFlag = false;
                                             }
                                         }
                                     });
    }

    public void okAction(){
        okButton.addActionListener(new ActionListener() {
                                       public void actionPerformed(ActionEvent e) {
                                           //JOptionPane.showMessageDialog(null,"test1","test1", JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                                           BlendTxt.setText(BlendTxt.getText().toUpperCase());
                                           String setID = BlendTxt.getText();
                                           String setDesc = descTxt.getText();
                                           setID = setID.trim();
                                           setDesc = setDesc.trim();
                                           //check if entris are empty or valid (no duplicate set code)
                                           //JOptionPane.showMessageDialog(null,"test","test", JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                                           if(setID.equals("")){
                                               JOptionPane.showMessageDialog(null,BTrek.getRBString("BlendErrNoCode"),BTrek.getRBString("Message"), 1);
                                           }
                                           else if(setDesc.equals("")){
                                               JOptionPane.showMessageDialog(null,BTrek.getRBString("BlendErrNoDesc"), BTrek.getRBString("Message"), 1);
                                           }
                                           else {
                                               String Query = null;
                                               try {
                                                   //System.out.println("%%%%%%% Query to update!");
                                                   if(newTrueEditFalseFlag){ // if editForm is set to new mode
                                                       //send SQL query to insert
                                                       pschecksetDB.setString(1, setID);
                                                     //  pschecksetDB.setString(2,SetSizeTxt.getText());
                                                       //pschecksetDB.setString(2, SetSizeCB.getSelectedItem().toString());
                                                       Vector checkVect = BTrek.getMasterDB().preQueryToVector(pschecksetDB);
                                                       if(checkVect.isEmpty()){
                                                            psInsert.setString(1,setID);
                                                            psInsert.setString(2,setDesc);
//                                                            psInsert.setString(3,SetSizeTxt.getText());
//                                                            psInsert.setString(4,setID+SetSizeTxt.getText());
                                                            //psInsert.setString(3,SetSizeCB.getSelectedItem().toString());
//                                                            psInsert.setString(4,setID+SetSizeCB.getSelectedItem().toString());
                                                            BTrek.getMasterDB().preQueryToUpdateDB(psInsert);
                                                       }else{
                                                           JOptionPane.showMessageDialog(null,BTrek.getRBString("errAlrdyExis"),BTrek.getRBString("ProdWarming"), 1);
                                                       }
//                                                       SetSizeTxt.setText("");
                                                      // SetSizeCB.setSelectedItem("");
                                                   }
                                                   else{
                                                       //send SQL query to update
                                                       psUpdate.setString(1,setDesc);
                                                       psUpdate.setString(2,setID);
                                                       BTrek.getMasterDB().preQueryToUpdateDB(psUpdate);
                                                   }
                                                   //turn on editForm enable
                                                   enableEditForm(false);
                                                   //clear all the entry in the edit form
                                                   BlendTxt.setText("");
                                                   descTxt.setText("");
//                                                   SetSizeCB.setSelectedItem("");
//                                                   SetSizeTxt.setText("");
                                                   //turn on the other buttons
                                                   newButton.setEnabled(true);
                                                   editButton.setEnabled(true);
                                                   delButton.setEnabled(true);
                                                   //refetch the values to update the set display
                                                   displaySet();
                                                   setDBTable.clearSelection();
                                                   //set selected focus on the search text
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
                                               BlendTxt.setText("");
                                               descTxt.setText("");
//                                               SetSizeCB.setSelectedItem("");
//                                               SetSizeTxt.setText("");
                                               //set selected focus on the search text and clear other selection
                                               setDBTable.clearSelection();
                                               //turn on the other buttons
                                               newButton.setEnabled(true);
                                               editButton.setEnabled(true);
                                               delButton.setEnabled(true);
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
                setFrame.setAlwaysOnTop(false);
                BTrek.get_empdata().exportcode="11";
                BTrek.get_empdata().Export_maincode(BTrek.getRBString("TCDDBBlendRatioDB"));
                setFrame.toBack();
            }
        });
    }
     
     public void Import_Button() {
        importButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setFrame.setAlwaysOnTop(false);
              exportImport.frameName="ImportFrame"; 
               BTrek.get_empdata().createpasskeyFrame();
               BTrek.get_empdata().importcode="11";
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
            BlendTxt.setEditable(true);
            descTxt.setEditable(true);
            okButton.setEnabled(true);
            cancelButton.setEnabled(true);
//            SetSizeTxt.setEditable(true);
        }
        else{
            BlendTxt.setEditable(false);
            descTxt.setEditable(false);
            okButton.setEnabled(false);
            cancelButton.setEnabled(false);
//            SetSizeTxt.setEditable(false);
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
    private void closeFrame(){
        //close COM Port connection to stop reading RFID card
       // cancelButton.doClick();
        setFrame.setVisible(false);
        setFrame.dispose();
        if(exportImport.passkeyFrame != null)
        exportImport.passkeyFrame.dispose(); 
        
        if(exportImport.importFrame != null)
        exportImport.importFrame.dispose(); 
    }
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
//    private void getsizetable(){
//        Vector vec_selesize =  new Vector();
//        try {
//            vec_selesize = BTrek.getMasterDB().preQueryToVector(psselSize);
//        } catch (SQLException ex) {
//            Logger.getLogger(SetDB.class.getName()).log(Level.SEVERE, null, ex);
//        }
//        SetSizeCB.removeAllItems();
//        if(vec_selesize.size()>0){
//            SetSizeCB.addItem(new String(""));
//            for(int i=0; i<vec_selesize.size();i++){
//                SetSizeCB.addItem(vec_selesize.elementAt(i));
//            }            
//        }
//    }
    
    public void showFrame(){
        
//        SetSizeCB.setEnabled(false);
//        getsizetable();
        //call the generic show()
        displaySet();
        setFrame.show();
        if(setFrame.getState() == Frame.ICONIFIED){
            setFrame.setState(Frame.NORMAL);
        }
        setFrame.toFront();
    }
    //added for print
    public Vector getTableData(){
        return setDBTM.getAllData();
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
        BTrek.getSetSize().setAlwaysOnTop(false); 
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(Set.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //System.out.println("IF actived");
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}

