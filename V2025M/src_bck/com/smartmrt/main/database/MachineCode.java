// $Id: MachineCode.java,v 1.5 2006/01/19 00:56:05 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: 08 Jun 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/
     
package com.smartmrt.main.database;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import java.text.*;
import javax.swing.text.JTextComponent;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.*;
import javax.swing.border.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class MachineCode extends JFrame
            implements ActionListener, WindowListener
{
    static ExportImportempdata exportImport = new ExportImportempdata(); 
    JFrame machCodeFrame;
    JPanel editPane;
    SimpleInternalFrame machPane;
    SimpleInternalFrame machDetailPane;
    SimpleInternalFrame editForm;
    JTable machDetailTable;
    JTable machCodeTable;
    static int H_GAP = 8;
    static int V_GAP = 8;
    static int machDBTWidth = 600;
    static int machDBTHeight = 200;
    // static Font mediumFont;
    JTextField machCodeTxt,brandTxt,modelTxt,attachTxt1, attachTxt2;
    JTextField qtyTxt;
    JButton newButton, delButton, editButton, okButton, cancelButton, closeButton;
    JButton addButton, removeButton;
    JButton editDetailButton, saveDetailButton;
    JButton printButton;
    boolean newEditFlag;
    private OnlyNumberField numPeriodsField;
    //Default value for machine details
    String defaultSerialNo = "";
    java.sql.Date defaultDate = new java.sql.Date(0);
    String defaultInUsedStatus = "N";
    private java.util.Date componentDate;
    private SimpleDateFormat returnDateFormatter = new SimpleDateFormat("dd/MM/yyyy");
    String Mach_Code = "";
    JButton exportButton;
    JButton importButton;
    
    static MachDetailTableCellRenderer machCellRenderer = new MachDetailTableCellRenderer();
    // Database variable
    static String selMach = "SELECT MachineCode, Brand, Model, "+
                            "Attachment1, Attachment2, Quantity from MACHINE ORDER BY MachineCode";

    static String selMachDetail = "SELECT MachineIndex, SerialNo, CAST(DatePurchased AS DATETIME), InUsedStatus "+
                                  "from MachineDetail WHERE MachineCode=? ORDER BY MachineIndex";

    static String insMachineDB = "INSERT INTO MACHINE "+
                                 "(MachineCode, Brand, Model,Attachment1, Attachment2, Quantity) "+
                                 "VALUES (?,?,?,?,?,?)";

    static String insMachDetailDB = "INSERT INTO MACHINEDETAIL "+
                                    "(MachineCode, MachineIndex, SerialNo, DatePurchased, InUsedStatus) "+
                                    "VALUES (?,?,?,?,?)";

    static String updateMachineDB = "UPDATE MACHINE SET "+
                                    "Brand=?, "+
                                    "Model=?, "+
                                    "Attachment1=?, "+
                                    "Attachment2=?, "+
                                    "Quantity=? "+
                                    "WHERE MachineCode=?";
    static String updateMachineQtyDB = "UPDATE MACHINE SET "+
                                       "Quantity=? "+
                                       "WHERE MachineCode=?";

    static String delMachineDB ="DELETE FROM MACHINE WHERE MachineCode=?";
    static String delMachDetailDB = "DELETE FROM MACHINEDETAIL WHERE MachineCode=?";
    static String selTotalMachDetail = "SELECT COUNT(MACHINECODE) AS TOTAL FROM MACHINEDETAIL WHERE MACHINECODE = ? ";

    static PreparedStatement psSelect;
    static PreparedStatement psSelectDetail;
    static PreparedStatement psInsert;
    static PreparedStatement psInsertDetail;
    static PreparedStatement psDelete;
    static PreparedStatement psDelDetail;
    static PreparedStatement psUpdate;
    static PreparedStatement psUpdateQty;
    static PreparedStatement psSelTotalMachDetail;

    static Vector machColName;
    static Vector machDetailColName;
    Vector headers;
    
   // static boolean NewEditBtn_Flag = false;
    //constructor
    public MachineCode(){
        super(BTrek.getRBString("MCDBFrameTitle"));;
        machCodeFrame = this;
        this.addWindowListener(this);
        createContent();
        pack();
        int frameWidth = machCodeFrame.getWidth();
        int frameHeight = machCodeFrame.getHeight();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }

    private void createContent (){
        machColName = new Vector();
        machColName.add(BTrek.getRBString("MCDBMachCode"));
        machColName.add(BTrek.getRBString("MCDBBrand"));
        machColName.add(BTrek.getRBString("MCDBModel"));
        machColName.add(BTrek.getRBString("MCDBAttach1"));
        machColName.add(BTrek.getRBString("MCDBAttach2"));
        machColName.add(BTrek.getRBString("MCDBQtty"));
      
        machDetailColName = new Vector();
        machDetailColName.add(BTrek.getRBString("MCDBNum"));
        machDetailColName.add(BTrek.getRBString("MCDBSerial"));
        machDetailColName.add(BTrek.getRBString("MCDBPursDate"));
        Container contentPane = machCodeFrame.getContentPane();
        JPanel framePane = new JPanel();
        machCodePanel();
        editFormPanel();
        machDetailPanel();
        JPanel bottomPane = new JPanel(new BorderLayout(H_GAP, V_GAP));
        bottomPane.add(editPane, BorderLayout.EAST);
        bottomPane.add(machDetailPane, BorderLayout.CENTER);
        framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        framePane.setLayout(new BorderLayout(H_GAP, V_GAP));
        //put machPanel on the left, and editPane on the right
        framePane.add(machPane, BorderLayout.CENTER);
        framePane.add(bottomPane, BorderLayout.SOUTH);
        contentPane.add(framePane);
        enableEditForm(false);
    }

    private void machCodePanel(){
        machPane = new SimpleInternalFrame(BTrek.getRBString("MCDBMachCodeL"));
        JPanel machPaneContent = new JPanel();
        machPaneContent.setLayout(new BorderLayout());
        //create and show database table
        machCodeTable = new JTable();
        JScrollPane machDBSclPane = new JScrollPane(machCodeTable);
        machDBSclPane.setPreferredSize(new Dimension(machDBTWidth,machDBTHeight));
        machDBSclPane.setMinimumSize(new Dimension(machDBTWidth,machDBTHeight));
        machDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        machDBSclPane.getViewport().setBackground(Color.WHITE);
        machPaneContent.add(machDBSclPane, BorderLayout.CENTER);
        machPane.setContent(machPaneContent);
        //execute the prestatement
        try{
            psSelect = BTrek.getMasterDB().getPreStat(selMach);
            psSelectDetail = BTrek.getMasterDB().getPreStat(selMachDetail);
            psInsert = BTrek.getMasterDB().getPreStat(insMachineDB);
            psInsertDetail = BTrek.getMasterDB().getPreStat(insMachDetailDB);
            psDelete = BTrek.getMasterDB().getPreStat(delMachineDB);
            psDelDetail = BTrek.getMasterDB().getPreStat(delMachDetailDB);
            psUpdate = BTrek.getMasterDB().getPreStat(updateMachineDB);
            psUpdateQty = BTrek.getMasterDB().getPreStat(updateMachineQtyDB);
            psSelTotalMachDetail = BTrek.getMasterDB().getPreStat(selTotalMachDetail);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        displayMachineCode();
        machCodeTableAction();
    }
    // Edit panel inculded all the edit components
    private void editFormPanel(){
        editPane = new JPanel();
        editPane.setLayout(new BoxLayout(editPane, BoxLayout.Y_AXIS));
        //----------------- create edit form ------------------------//
        editForm = new SimpleInternalFrame(BTrek.getRBString("EditFormTitle"));
        JPanel editFormContent = new JPanel();
        editFormContent.setBorder(BorderFactory.createEmptyBorder(5,10,10,10));
        editFormContent.setLayout(new BorderLayout());
        machCodeTxt = new JTextField();
        machCodeTxt.setInputVerifier(SMCUtility.alphaNumVerifier);
        machCodeTxt.setDocument(new JTextFieldLimit(20));
        brandTxt = new JTextField();
        brandTxt.setDocument(new JTextFieldLimit(50));
        modelTxt = new JTextField();
        modelTxt.setDocument(new JTextFieldLimit(50));
        attachTxt1 = new JTextField();
        attachTxt1.setDocument(new JTextFieldLimit(100));
        attachTxt2 = new JTextField();
        attachTxt2.setDocument(new JTextFieldLimit(100));
        qtyTxt = new JTextField();
        qtyTxt.setEditable(false);
        okButton = new JButton(BTrek.getRBString("OKButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        okButton.addActionListener(this);
        cancelButton.addActionListener(this);
        SMCUtility.CheckTextFieldForComma(machCodeTxt);
        SMCUtility.CheckTextFieldForComma(brandTxt);
        SMCUtility.CheckTextFieldForComma(modelTxt);
        SMCUtility.CheckTextFieldForComma(attachTxt1);
        SMCUtility.CheckTextFieldForComma(attachTxt2);
        //layout the components
        FormLayout form = new FormLayout("40dlu,40dlu,80dlu",
                                         "B:P,P,1dlu,B:P,P,1dlu,"+
                                         "B:P,P,1dlu,B:P,P,1dlu,"+
                                         "B:P,P,1dlu,B:P,P,5dlu,P");

        PanelBuilder formBuilder = new PanelBuilder(form);
        CellConstraints cc = new CellConstraints();
        formBuilder.addLabel(BTrek.getRBString("MCDBMachCodeL")+"*",cc.xywh(1,1,3,1));
        formBuilder.add(machCodeTxt, cc.xywh(1,2,2,1));
        formBuilder.addLabel(BTrek.getRBString("MCDBBrand"),cc.xywh(1,4,3,1));
        formBuilder.add(brandTxt, cc.xywh(1,5,3,1));
        formBuilder.addLabel(BTrek.getRBString("MCDBModel"),cc.xywh(1,7,3,1));
        formBuilder.add(modelTxt, cc.xywh(1,8,3,1));
        formBuilder.addLabel(BTrek.getRBString("MCDBAttach1"),cc.xywh(1,10,3,1));
        formBuilder.add(attachTxt1, cc.xywh(1,11,3,1));
        formBuilder.addLabel(BTrek.getRBString("MCDBAttach2"),cc.xywh(1,13,3,1));
        formBuilder.add(attachTxt2, cc.xywh(1,14,3,1));
        formBuilder.addLabel(BTrek.getRBString("MCDBQtty"),cc.xywh(1,16,3,1));
        formBuilder.add(qtyTxt, cc.xy(1,17));
        formBuilder.add(ButtonBarFactory.buildLeftAlignedBar(okButton, cancelButton),cc.xywh(1,19,3,1));
        //put the text boxes and buttons in edit form
        editFormContent.add(formBuilder.getPanel(), BorderLayout.CENTER);
        editForm.setContent(editFormContent);

        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);

        newButton = new JButton(BTrek.getRBString("NewButton"));
        delButton = new JButton(BTrek.getRBString("DelButton"));
        editButton = new JButton(BTrek.getRBString("EditButton"));
        closeButton = new JButton(BTrek.getRBString("CloseButton"));

        printButton.addActionListener(this);
        newButton.addActionListener(this);
        delButton.addActionListener(this);
        editButton.addActionListener(this);
        closeButton.addActionListener(this);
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
    }

    private void machDetailPanel(){
        machDetailPane = new SimpleInternalFrame(BTrek.getRBString("MCDBMachDetails"));
        machDetailTable = new JTable(){
                              //  Place cell in edit mode when it 'gains focus'
                              public void changeSelection(final int row, final int column, boolean toggle, boolean extend){
                                  super.changeSelection(row, column, toggle, extend);
                                  if (editCellAt(row, column))
                                      getEditorComponent().requestFocusInWindow();
                              }
                              //  Select the text when the cell starts editing
                              public boolean editCellAt(int row, int column, EventObject e){
                              boolean  result= super.editCellAt(row, column, e);
                                  final Component editor = getEditorComponent();
                                  if (editor != null && editor instanceof JTextComponent){
                                      SwingUtilities.invokeLater(new Runnable(){
                                                                     public void run(){
                                                                         ((JTextComponent)editor).selectAll();
                                                                     }
                                                                 });
                                  }
                                  return result;
                              }
                          };
        JScrollPane machDetailSclPane = new JScrollPane(machDetailTable);
        machDetailSclPane.setBorder(new EmptyBorder(0,0,0,0));
        machDetailSclPane.getViewport().setBackground(Color.WHITE);
        machDetailSclPane.setPreferredSize(new Dimension(450,200));
        machDetailSclPane.setMinimumSize(new Dimension(450,200));
        // -------- create button panel for the machine detail ---------
        exportButton = createExportButton();
        importButton = createImportButton();
        
        importButton = new JButton(BTrek.getRBString("ImportButton"));
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        
        editDetailButton = new JButton(BTrek.getRBString("EditDetailsButton"));
        saveDetailButton = new JButton(BTrek.getRBString("SaveButton"));
        editDetailButton.addActionListener(this);
        saveDetailButton.addActionListener(this);

        String addIconPath = BTrek.getIconPath()+"16x16/add.gif";
        ImageIcon addIcon = new ImageIcon(addIconPath);
        addButton = new JButton(addIcon);
        addButton.addActionListener(this);

        String removeIconPath = BTrek.getIconPath()+"16x16/remove.gif";
        ImageIcon removeIcon = new ImageIcon(removeIconPath);
        removeButton = new JButton(removeIcon);
        removeButton.addActionListener(this);

        EmptyBorder defaultBorder = new EmptyBorder(8,8,8,8);

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(editDetailButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(saveDetailButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(importButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(exportButton);
        buttonBuilder.addGlue();
        buttonBuilder.addFixedNarrow(addButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixedNarrow(removeButton);

        JPanel addRemoveButtonBar = buttonBuilder.getPanel();

        addRemoveButtonBar.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,
                                     Color.LIGHT_GRAY),
                                     defaultBorder));
        addRemoveButtonBar.setBackground(new Color(220,215,200));


        JPanel machDetailContent = new JPanel(new BorderLayout());
        machDetailContent.add(machDetailSclPane, BorderLayout.CENTER);
        machDetailContent.add(addRemoveButtonBar, BorderLayout.SOUTH);

        machDetailPane.setContent(machDetailContent);
         Export_Button();
        Import_Button();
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
                 BTrek.get_empdata().exportcode="3";
                BTrek.get_empdata().Export_maincode(BTrek.getRBString("MCDBMachCodeL"));
            }
        });
    }
     
     public void Import_Button() {
        importButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
               exportImport.frameName="ImportFrame"; 
               BTrek.get_empdata().createpasskeyFrame();
               BTrek.get_empdata().importcode="3";
            }
        });
    }
    //set table single selectionMode
    private void machCodeTableAction(){
        machCodeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        ListSelectionModel rowSM = machCodeTable.getSelectionModel();

        rowSM.addListSelectionListener(new ListSelectionListener() {
                                           public void valueChanged(ListSelectionEvent e) {
                                               //Ignore extra messages.
                                               if (e.getValueIsAdjusting())
                                               {
                                                   return;
                                               }

                                               ListSelectionModel lsm = (ListSelectionModel)e.getSource();
                                               if (!lsm.isSelectionEmpty()) {
                                                   int selectedRow = lsm.getMinSelectionIndex();
                                                   printData(selectedRow,machCodeTable);
                                                   displayMachDetail();
                                                   enableEditDetail(false);
                                               }
                                           }
                                       });
    }

    public void okButtonAction () {	//okButtonAction
        machCodeTxt.setText(machCodeTxt.getText().toUpperCase());
        String machCode= machCodeTxt.getText();
        String brandName=brandTxt.getText();
        String modelName=modelTxt.getText();
        String attach1=attachTxt1.getText();
        String attach2=attachTxt2.getText();
        int quantity = 1, tempQty = 1;      
        
        int rowSelected = machCodeTable.getSelectedRow();

        if(machCode.equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("MCDBErrNoCode"), BTrek.getRBString("Message"), 1);
        }
        else{
            try {
                psSelTotalMachDetail.setString(1, machCode);
                ResultSet result = psSelTotalMachDetail.executeQuery();
                while(result.next()){
                    tempQty = Integer.parseInt(result.getString("TOTAL"));
                }result.close(); 
                if(tempQty>1){
                    quantity = tempQty;
                }
             } catch (SQLException ex) {
                Logger.getLogger(MachineCode.class.getName()).log(Level.SEVERE, null, ex);
            }
            if(newEditFlag)
            {   //send in an insert query
                try{
                    psInsert.setString(1, machCode);                    
                    psInsert.setString(2, brandName);
                    psInsert.setString(3, modelName);
                    psInsert.setString(4, attach1);
                    psInsert.setString(5, attach2);
                    psInsert.setInt(6, quantity);

                    BTrek.getMasterDB().preQueryToUpdateDB(psInsert);
                    
                    MyTableModel thisTM = (MyTableModel)machDetailTable.getModel();
                    for(int i=0; i < machDetailTable.getRowCount(); i++){
                    Vector curRow = thisTM.getRowData(i);
                    psInsertDetail.setString(1, machCode);

                    psInsertDetail.setInt(2,i+1);
                    psInsertDetail.setString(3,(String)curRow.elementAt(1));

                    String datestr = returnDateFormatter.format(curRow.elementAt(2));
                    componentDate = returnDateFormatter.parse(datestr);

                    java.sql.Date newDate = new java.sql.Date(componentDate.getTime());

                    psInsertDetail.setDate(4,newDate);
                    psInsertDetail.setString(5,(String)curRow.elementAt(3));
                    BTrek.getMasterDB().preQueryToUpdateDB(psInsertDetail);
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
                enableEditForm(false);
                machCodeTable.clearSelection();
                machCodeTable.setEnabled(true);
            }
            else{
                //send in an update query
                try{
                    psUpdate.setString(1,brandName);
                    psUpdate.setString(2,modelName);
                    psUpdate.setString(3,attach1);
                    psUpdate.setString(4,attach2);
                    psUpdate.setInt(5,quantity);
                    psUpdate.setString(6,machCode);

                    BTrek.getMasterDB().preQueryToUpdateDB(psUpdate);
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
                displayMachineCode();
                enableEditForm(false);
                machCodeTable.clearSelection();
                machCodeTable.setEnabled(true);

            }
        }
        if(rowSelected >=0 ){
            machCodeTable.setRowSelectionInterval(rowSelected,rowSelected);
        }
         displayMachineCode();
    }
    // Action for cancel Button
    public void cancelButtonAction(){
        try{
            machCodeTxt.setText("");
            brandTxt.setText("");
            modelTxt.setText("");
            attachTxt1.setText("");
            attachTxt2.setText("");
            qtyTxt.setText("");
            enableEditForm(false);
            machCodeTable.clearSelection();
            machCodeTable.setEnabled(true);
        } catch (Exception ex)	{
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    // Action for new Button
    public void newButtonAction(){
        try{
            machCodeTxt.setText("");
            brandTxt.setText("");
            modelTxt.setText("");

            attachTxt1.setText("");
            attachTxt2.setText("");

            qtyTxt.setText("1");

            okButton.setEnabled(true);
            cancelButton.setEnabled(true);
            delButton.setEnabled(false);
            editButton.setEnabled(false);
            enableEditForm(true);
            newEditFlag=true;
            machCodeTable.clearSelection();
            machCodeTable.setEnabled(false);

            //clear detail table and create a default entry
            displayMachDetail();
            addRow();
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public void editButtonAction(){
        //close MainCode JFrame
        String machCode= machCodeTxt.getText();
        if(machCode.equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("MCDBErrSelEditMsg"), BTrek.getRBString("Message"),1);
        }
        else{
            enableEditForm(true);
            machCodeTxt.setEditable(false);
            newEditFlag=false;          
        }
    }

    // Action for delete Button
    public void delButtonAction(){
        //close MainCode JFrame
        try{
            String machCode= machCodeTxt.getText();
            String Query = null;
            if(machCode.equals("")){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("MCDBErrSelDelMsg"), BTrek.getRBString("Message"),1);
            }
            else{
                int n = JOptionPane.showConfirmDialog(
                            null, 
                            BTrek.getRBString("MCDBDelCfmMsg")+"\n"+machCode,
                            BTrek.getRBString("ProdWarming"),
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                if(n==0){
                    try{
                        psDelete.setString(1,machCode);
                        psDelDetail.setString(1,machCode);
                        BTrek.getMasterDB().preQueryToUpdateDB(psDelete);
                        BTrek.getMasterDB().preQueryToUpdateDB(psDelDetail);

                    } catch (SQLException sqle){
                        try{
                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                        } catch (Exception ex){
                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                        }
                    }
                    displayMachineCode();
                    enableEditForm(false);
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void addRow(){
        MyTableModel MTM = (MyTableModel)machDetailTable.getModel();
        int rowCount = MTM.getRowCount();
        Vector newRow = new Vector();
        newRow.add(new Integer(rowCount+1));
        newRow.add(defaultSerialNo);
        newRow.add(defaultDate);
        newRow.add(defaultInUsedStatus);
        MTM.addRow(newRow);
        ((MyTableModel)machDetailTable.getModel()).setEditableColumnInterval(1,2,true);
    }

    private void removeRow(){
        MyTableModel MTM = (MyTableModel)machDetailTable.getModel();
        int rowCount = MTM.getRowCount();
        int selRow = machDetailTable.getSelectedRow();
        if(rowCount > 1)
            if(selRow >=0){
                MTM.removeRow(selRow);
                //reset the index of the row below it
                for(int i=selRow; i < MTM.getRowCount(); i++){
                    machDetailTable.setValueAt(new Integer(i+1),i,0);
                }
            }
            else{
                MTM.removeLastRow();
            }
    }
    private void editDetailAction(){
        //enable edit columns in the detail table -- //col 1 - col 2, editable(true)
        Mach_Code = machCodeTxt.getText();
        ((MyTableModel)machDetailTable.getModel()).setEditableColumnInterval(1,2,true);
        //enable save, add and remove buttons
        enableEditDetail(true);
    }

    private void saveDetailAction(){
        try{
          String curMachCode = machCodeTxt.getText();
            //remove all the previous data
          if(!Mach_Code.equals("")){
                psDelDetail.setString(1,Mach_Code);
            }    
            else if(!curMachCode.equals("")){
                psDelDetail.setString(1,curMachCode);
            }
            BTrek.getMasterDB().preQueryToUpdateDB(psDelDetail);            
            //insert new information
            if(!Mach_Code.equals("")){
                psInsertDetail.setString(1,Mach_Code);
            }
            else if(!curMachCode.equals("")){
                psInsertDetail.setString(1,curMachCode);
            }
            MyTableModel thisTM = (MyTableModel)machDetailTable.getModel();
            //get Vector data from MachDetailTable
            for(int i=0; i < machDetailTable.getRowCount(); i++){
                Vector curRow = thisTM.getRowData(i);
                psInsertDetail.setInt(2,i+1);
                psInsertDetail.setString(3,(String)curRow.elementAt(1));
                String datestr = returnDateFormatter.format(curRow.elementAt(2));
                componentDate = returnDateFormatter.parse(datestr);
                java.sql.Date newDate = new java.sql.Date(componentDate.getTime());
                psInsertDetail.setDate(4,newDate);
                psInsertDetail.setString(5,(String)curRow.elementAt(3));
                BTrek.getMasterDB().preQueryToUpdateDB(psInsertDetail);
            }
            //update the number of machine
            psUpdateQty.setInt(1,machDetailTable.getRowCount());
            psUpdateQty.setString(2,curMachCode);
            BTrek.getMasterDB().preQueryToUpdateDB(psUpdateQty);

            displayMachineCode();
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, "SaveDetailAction()\n"+ex, BTrek.getRBString("Message"), 1);
        }
        //reset to not edit mode
        enableEditDetail(false);
    }

    private void enableEditDetail(boolean enable){
        saveDetailButton.setEnabled(enable);
        editDetailButton.setEnabled(!enable);
        addButton.setEnabled(enable);
        removeButton.setEnabled(enable);
    }

    public void enableEditForm(boolean enable){
        if(enable){
            machCodeTxt.setEditable(true);
            brandTxt.setEditable(true);
            modelTxt.setEditable(true);
            attachTxt1.setEditable(true);
            attachTxt2.setEditable(true);

            okButton.setEnabled(true);
            cancelButton.setEnabled(true);
        }
        else{
            machCodeTxt.setEditable(false);
            brandTxt.setEditable(false);
            modelTxt.setEditable(false);

            attachTxt1.setEditable(false);
            attachTxt2.setEditable(false);

            okButton.setEnabled(false);
            cancelButton.setEnabled(false);

            delButton.setEnabled(true);
            editButton.setEnabled(true);
            newButton.setEnabled(true);

            machCodeTxt.setText("");
            brandTxt.setText("");
            modelTxt.setText("");
            attachTxt1.setText("");
            attachTxt2.setText("");
        }
    }
    /**************************************************
     * execute SQL query to fetch all data from machine
     * database and display it in the table
     **************************************************/
    public void displayMachineCode(){
        try{
            Vector vecTable = new Vector();
            vecTable=BTrek.getMasterDB().preQueryToVector(psSelect);

            MyTableModel newTable = new MyTableModel(vecTable, machColName);
            TableSorter sorter = new TableSorter(newTable);
            machCodeTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(machCodeTable);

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
        //force the tablesize to be big to able to scroll in scrollpane
        machCodeTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        machCodeTable.getTableHeader().setReorderingAllowed(false);
        machCodeTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer());
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {90,150,160,190,190,60};
        for(int i=0; i < widthSize.length; i++){
            column = machCodeTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }

    // display Machine detail according to machine code displays in the machCodeTxt
    private void displayMachDetail(){
        try{
            Vector vecDetailTable = null;
            String machCodeValue = machCodeTxt.getText();
            if(machCodeValue.equals("")){
                vecDetailTable = new Vector();}
            else{
                psSelectDetail.setString(1, machCodeValue);
                vecDetailTable=BTrek.getMasterDB().preQueryToVector(psSelectDetail);
            }
            MyTableModel newTable = new MyTableModel(vecDetailTable, machDetailColName);
            machDetailTable.setModel(newTable);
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
        //no column reordering
        machDetailTable.getTableHeader().setReorderingAllowed(false);
        machDetailTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        machDetailTable.setDefaultRenderer(Object.class, machCellRenderer);
        machDetailTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer(SwingConstants.CENTER));
        GregorianCalendar curDate = new GregorianCalendar();
        defaultDate.setTime(curDate.getTimeInMillis());
        TableColumn column = machDetailTable.getColumnModel().getColumn(2);
        column.setCellEditor(new DateEditor());
        //adjust the column width
        int [] widthSize = {15,140,100};
        for(int i=0; i < widthSize.length; i++){
            column = machDetailTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    // get the value at the selected row from the table
    private void printData(int rowIndex, JTable table){
        machCodeTxt.setText(table.getValueAt(rowIndex,0).toString());
        brandTxt.setText(table.getValueAt(rowIndex,1).toString());
        modelTxt.setText(table.getValueAt(rowIndex,2).toString());
        attachTxt1.setText(table.getValueAt(rowIndex,3).toString());
        attachTxt2.setText(table.getValueAt(rowIndex,4).toString());
        qtyTxt.setText(table.getValueAt(rowIndex,5).toString());
        headers = new Vector();
        headers.add(table.getValueAt(rowIndex,0));
        headers.add(table.getValueAt(rowIndex,1));
        headers.add(table.getValueAt(rowIndex,2));
        headers.add(table.getValueAt(rowIndex,3));
        headers.add(table.getValueAt(rowIndex,4));
        headers.add(table.getValueAt(rowIndex,5));
    }
    public Vector getHeaders() {
        return headers;
    }
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame(){
        displayMachineCode();
        displayMachDetail();
        enableEditDetail(false);
        machCodeFrame.show();
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == okButton){
            okButtonAction();
        }
        else if(source == cancelButton){
            cancelButtonAction();
        }
        else if(source == newButton){
            newButtonAction();
        }
        else if(source == editButton){
            editButtonAction();
        }
        else if(source == delButton){
            delButtonAction();
        }
        else if(source == closeButton){
            closeFrame();
        }
        else if(source == addButton){
            addRow();
        }
        else if(source == removeButton){
            removeRow();
        }
        else if(source == editDetailButton){
            editDetailAction();
        }
        else if(source == saveDetailButton){
            saveDetailAction();
             //enableEditDetail(false);
        }
        else if(source == printButton) {
            PrintSMRT.printMachineCodePage();
        }
    }
    //added for print
    public Vector getTableData(){
        String MachQuery = "Select M.MachineCode, M.Brand, "+
                           "M.Model, M.Attachment1, M.Attachment2, M.Quantity, "+
                           "D.SerialNo, CAST(D.DatePurchased AS DATE) "+
                           "from Machine M, MachineDetail D "+
                           "WHERE M.MachineCode=D.MachineCode "+
                           "ORDER BY M.MachineCode, D.DatePurchased";
        Vector rtnVec = null;
        try{
            rtnVec = BTrek.getMasterDB().queryToVector(MachQuery);
        } catch (Exception ex){
            System.out.println(ex);
        }
        return rtnVec;
    }
    private void closeFrame(){
        //close COM Port connection to stop reading RFID card
        cancelButton.doClick();
        machCodeFrame.setVisible(false);
        machCodeFrame.dispose();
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
        BTrek.getMachineCode().setAlwaysOnTop(false);
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(MachineCode.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
// subclass that is used to change the background of the cell in the JTable

class MachDetailTableCellRenderer
    extends DefaultTableCellRenderer {

    static DateFormat formatter = new SimpleDateFormat ("dd/MM/yyyy");

    public void setValue(Object value) {
        if(value == null){
            setText(new String(""));
        }
        else if(value.toString().equals("")){
            setText(new String(""));
        }
        else if(value.getClass().getName().equals("java.sql.Date")){
            setText(formatter.format(value));
        }
        else{
            setText(value.toString());
        }
    }

    public Component getTableCellRendererComponent(
        JTable table,
        Object value,
        boolean isSelected,
        boolean hasFocus,
        int row,
        int column) {
        Component cell =
            super.getTableCellRendererComponent(table,value,isSelected, hasFocus,
                                                row, column);
        //set color
        if(column == 0){
            cell.setBackground(Color.LIGHT_GRAY);
            cell.setForeground(Color.BLACK);
        }
        else{
            cell.setBackground(Color.WHITE);
            cell.setForeground(Color.BLACK);
        }
        //set the horizontal alignment
        if(column == 1){
            this.setHorizontalAlignment(SwingConstants.LEFT);
        }
        else{
            this.setHorizontalAlignment(SwingConstants.CENTER);
        }
        return cell;
    }
}





