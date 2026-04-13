/*
 * StationGlobalSetup.java
 *
 * Created on February 4, 2010, 11:02 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package com.smartmrt.main.setup;

/**
 *
 * @author SMC
 */
/*
public class StationGlobalSetup {
    
    ** Creates a new instance of StationGlobalSetup *
    public StationGlobalSetup() {
    }
    
}
*/

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;

import javax.swing.border.*;
import javax.swing.table.*;

import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class StationGlobalSetup extends JFrame
            implements ActionListener, WindowListener
{
    Object parentPane;

    JFrame MainFrame;

    static int tableWidth = 250;
    static int tableHeight = 150;

    Vector colNameVec = new Vector();
    Vector rowDataVec = null;
    Vector newStnPartVec = new Vector();

//    JTextField MONoTxt;    
//    JTable MOSizeTable;  
//    MyTableModel MOSizeTableModel;
    JTextField numStationTxt;
    JTable StnGlobalTable;
    MyTableModel StnGlobalTableModel;

//    JScrollPane MOSizeTableSclPane;
    JScrollPane StnGlobalTableSclPane;
    JButton addButton, removeButton, closeButton, saveButton, deleteButton;

//    String SIZEQUERY = "SELECT Sizes FROM size_db ORDER BY Sizes";
    String STATIONQUERY = "SELECT StationID FROM Station ORDER BY StationID";

	int EditableRowIndex = 0;

    // ----- comboBox renderer --------
//    Vector sizeVec;
//    DefaultComboBoxModel sizeModel;
//    JComboBox sizeCB;
        
    static String Prod_Line = BTrek.getProductionLine();     
    
    Vector stnVec;
    DefaultComboBoxModel stnModel;
    JComboBox stnCB;

    //constructor

    public StationGlobalSetup(){
        super(BTrek.getRBString("StationGlobalSetupTitle"));
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        MainFrame = this;
        
        initVar();
        createContent();
        pack();

        int frameWidth = MainFrame.getWidth();
        int frameHeight = MainFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);

        setVisible(true);
    }


    /********************************************************
     * initialise local variables
     ********************************************************/
    private void initVar(){
        colNameVec.add(BTrek.getRBString("SGSPartNo"));
        colNameVec.add(BTrek.getRBString("SGSMultipleStation"));

        refreshComboBox();
    }

    private void refreshComboBox(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            stnVec = BTrek.getDB().queryToVector(STATIONQUERY);
            if(stnVec.size() == 0){
                stnVec.add(""); //not to produce a null entry
            }
            stnModel = new DefaultComboBoxModel(stnVec);
            stnCB = new JComboBox();

            //sizeCB.setEditable(true);
            stnCB.setModel(stnModel);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    /**********************************************************************
     * main function call of this class that creates the GUI interface for
     * main code database access
     **********************************************************************/
    private void createContent (){

        // --------- building MO No display ---------------

        numStationTxt = new JTextField();
        numStationTxt.setEditable(false);

        FormLayout MOLayout = new FormLayout("P,4dlu,80dlu",
                                             "P");
        PanelBuilder MOBuilder = new PanelBuilder(MOLayout);
        CellConstraints cc = new CellConstraints();
        MOBuilder.setDefaultDialogBorder();
        MOBuilder.addLabel(BTrek.getRBString("GSNumStn"), cc.xy(1,1));
        MOBuilder.add(numStationTxt, cc.xy(3,1));

        // --------- building Material part table ---------------

        StnGlobalTable = new JTable();
        StnGlobalTableSclPane = new JScrollPane(StnGlobalTable);
        StnGlobalTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        StnGlobalTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        StnGlobalTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                     Color.LIGHT_GRAY));
        StnGlobalTableSclPane.getViewport().setBackground(Color.WHITE);


        // --------- building add/remove entry and close button ---------------

        String addIconPath = BTrek.getIconPath()+"16x16/add.gif";
        ImageIcon addIcon = new ImageIcon(addIconPath);
        addButton = new JButton(addIcon);
        addButton.addActionListener(this);

        String removeIconPath = BTrek.getIconPath()+"16x16/remove.gif";
        ImageIcon removeIcon = new ImageIcon(removeIconPath);
        removeButton = new JButton(removeIcon);
        removeButton.addActionListener(this);

        EmptyBorder defaultBorder = new EmptyBorder(5,5,5,5);

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
        buttonBuilder.addFixedNarrow(addButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixedNarrow(removeButton);

        JPanel addRemoveButtonBar = buttonBuilder.getPanel();

        addRemoveButtonBar.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,
                                     Color.LIGHT_GRAY),
                                     defaultBorder));
        addRemoveButtonBar.setBackground(new Color(220,215,200));

        saveButton = new JButton(BTrek.getRBString("SaveButton"));
        saveButton.addActionListener(this);
        deleteButton = new JButton(BTrek.getRBString("DelButton"));
        deleteButton.addActionListener(this);
        
        ButtonBarBuilder bottomBuilder = new ButtonBarBuilder();
        bottomBuilder.addGlue();
        buttonBuilder.addFixedNarrow(saveButton);
        bottomBuilder.addRelatedGap();
        bottomBuilder.addFixedNarrow(deleteButton);        

/*        JPanel saveButtonBar = ButtonBarFactory.buildRightAlignedBar(saveButton);        
        saveButtonBar.setBorder(defaultBorder);
        JPanel deleteButtonBar = ButtonBarFactory.buildLeftAlignedBar(deleteButton);        
        deleteButtonBar.setBorder(defaultBorder);
*/        
        JPanel saveButtonBar = ButtonBarFactory.buildCenteredBar(deleteButton, saveButton);        
        saveButtonBar.setBorder(defaultBorder);
//        JPanel deleteButtonBar = ButtonBarFactory.buildLeftAlignedBar(deleteButton);        
//        deleteButtonBar.setBorder(defaultBorder);


        // ---------- assemble all component ----------------
        FormLayout MOSizeLayout = new FormLayout("F:P:G",
                                  "P,F:P:G,P,P");
        PanelBuilder MOSizeBuilder = new PanelBuilder(MOSizeLayout);
        MOSizeBuilder.add(MOBuilder.getPanel(), cc.xy(1,1));
        MOSizeBuilder.add(StnGlobalTableSclPane, cc.xy(1,2));
        MOSizeBuilder.add(addRemoveButtonBar, cc.xy(1,3));
        MOSizeBuilder.add(saveButtonBar, cc.xy(1,4));
//        MOSizeBuilder.add(deleteButtonBar, cc.xy(1,5));

        Container contentPane = MainFrame.getContentPane();
        contentPane.add(MOSizeBuilder.getPanel());

    }

    private void displayTable(){
        StnGlobalTableModel = new MyTableModel(rowDataVec, colNameVec);
        StnGlobalTableModel.setStartEditColumn(1);
        StnGlobalTable.setModel(StnGlobalTableModel);
        StnGlobalTable.getTableHeader().setReorderingAllowed(false);

        //set the index column background to be grey
        TableColumnModel tcm = StnGlobalTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBackground(Color.LIGHT_GRAY); //grey color
        cell.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)cell);

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {50,100};
        for(int i=0; i < widthSize.length; i++){
            //System.out.println("inside if statement");
            
            column = StnGlobalTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            if(i==1){
                column.setCellEditor(new DefaultCellEditor(stnCB));
            }
        }

    }


    /********************************************
     * ActionListenter
     *
     ********************************************/

    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();

        // -- Setup Menu --
        if(source == closeButton){
            closeFrame();
        }
        else if(source == addButton){
            int rowCount = StnGlobalTableModel.getRowCount();
            Vector newRow = new Vector();
            newRow.add(new Integer(rowCount+1));
            newRow.add("");

            StnGlobalTableModel.addRow(newRow);
        	StnGlobalTableModel.setCellEditable(rowCount,1,true);    
		            
        }
        else if(source == removeButton){
            int rowCount = StnGlobalTableModel.getRowCount();
            if(rowCount > EditableRowIndex)
                StnGlobalTableModel.removeLastRow();

        }
        else if(source == saveButton){
            saveSubStation();
        }
        else if(source == deleteButton){
            deleteSubStation();
        }
    }
    
    
    /********************
     * SAVE FUNCTION
     ********************/
    private void saveSubStation(){
        
        
        
        
        
        try{
        String value = null;
        String otherValue = null;
        
        
        

        //System.out.println("Closing MOSize");

        //MOSizeTable.clearSelection();
        Object newObject;
        newObject = StnGlobalTableModel.getValueAt(0, 1);

        if(newObject == null){
            value = "";
        }
        else{
            value = newObject.toString();
            value = value.trim();
        }

        if(StnGlobalTableModel.getRowCount() == 1 && value.equals("")){
            //if all the entry are good, allow close of the frame
            MainFrame.setVisible(false);
//            BTrek.getMO().refreshSize();
            return;
        }

        //check for empty entry
        for(int i=0; i < StnGlobalTableModel.getRowCount(); i++){
            newObject = StnGlobalTableModel.getValueAt(i, 1);
            if(newObject == null){
                //if one of the entry is empty,
                //prompt user's notification, but will not exit.
                String message = BTrek.getRBString("SGSErrEmptyRow");
                JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                return;
            }
            else{
                value = newObject.toString();
                value = value.trim();
                if(value.equals("")){
                    //if one of the entry is empty,
                    //prompt user's notification, but will not exit.
                    String message = BTrek.getRBString("SGSErrEmptyRow");
                    JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                    return;
                }
            }

            //check for duplicate
            for(int j=0; j < StnGlobalTableModel.getRowCount(); j++){
                if(i != j){
                    newObject = StnGlobalTableModel.getValueAt(j,1);
                    if(newObject == null){
                        otherValue = "";
                    }
                    else{
                        otherValue = newObject.toString();
                        otherValue = otherValue.trim();
                    }
                    if(value.equals(otherValue)){
                        //prompt user's notification if there is a duplicate.
                        String message = BTrek.getRBString("SGSErrRepeatRow");
                        JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                        return;
                    }
                }
            }
            


                //check if entry is bigger than 0, and add substation
                int valueInt = Integer.parseInt(value);
                
                String numStationStr = numStationTxt.getText().trim();
                int numStationInt = Integer.parseInt(numStationStr); 
            
                Vector stnPartVec = new Vector();
                String str2="b", str3="c", str4="d";
                stnPartVec.add(str2);
                stnPartVec.add(str3);
                stnPartVec.add(str4);
 
            
                StringBuffer stnPartBuf = new StringBuffer();
                String stnPartVecStr = "";

                String updateStation =  "INSERT INTO Station "+
                                        "(ProdLine, StationID, LoginStatus, IsAssigned, Alive, "+
                                        "EmpID, EmpFName, EmpLName, LEDName, CurOpCode, "+
                                        "Shift, CurDesignCode, CurWkDate, MachRepair) "+
                                        "VALUES (?,?,'N','N','N',"+
                                        "'','','','','', -1, '', '1970-1-1', 'N')";
                PreparedStatement psUpdateStation = BTrek.getDB().getPreStat(updateStation);
            
                String delStation = "DELETE FROM Station WHERE ProdLine=?";
                PreparedStatement psDelStation = BTrek.getDB().getPreStat(delStation);
 
                
                if(valueInt > 0){
                    if (valueInt > numStationInt){ 
                        JOptionPane.showMessageDialog(null,BTrek.getRBString("errNotMainStn"), BTrek.getRBString("Message"), 1);
                    }
                    else{
                        for (int k=0; k<stnPartVec.size(); k++){
                            stnPartVecStr = value.concat(stnPartVec.elementAt(k).toString());
                            newStnPartVec.add(stnPartVecStr);
                
                            psUpdateStation.setString(1, Prod_Line);
                            psUpdateStation.setString(2, stnPartVecStr);
                            BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                        }
                    }
                }
                else if (value.equals("0")){ 
                    psDelStation.setString(1, Prod_Line);
                    BTrek.getDB().preQueryToUpdateDB(psDelStation);
                }            

            }

            //Confirmation to save subStation
            String confirmTxt = BTrek.getRBString("SGSSaveCfmMsg")+
                            "\n"+BTrek.getRBString("SGSSubStation")+": "+newStnPartVec;

            String confirmTitle = BTrek.getRBString("SGSSaveCfmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;

            int selectedValue = JOptionPane.showConfirmDialog(null,
                                confirmTxt,
                                confirmTitle,
                                optionType,
                                msgType);

            if(selectedValue != 0){
                // return if selected not to add
                return;
            }
        
            EditableRowIndex = 1; //reset the editable row index to 1 (default)
        }catch (Exception ex){
            String message = BTrek.getRBString("SGSErrSaveWrongEntry");
            JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
//            JOptionPane.showMessageDialog(null,"close action \n"+ ex);
        }

        //if all the entry are good, allow close of the frame
        MainFrame.setVisible(false);
        
        String className = parentPane.getClass().getName();
        //System.out.println("Class Name in MOMat: "+className);
/*        
        if(className.equals("com.smartmrt.cuttingRm.MO")){
            BTrek.getMO().refreshSize();
        }
        else if(className.equals("com.smartmrt.cuttingRm.EditMO")){
            BTrek.getEditMO().refreshSize();
        }
*/        
    }
    
    
     /********************
     * DELETE FUNCTION
     ********************/
    private void deleteSubStation(){
        try{
            
        System.out.println ("DELETE ACTION");    
        String value = null;
        String otherValue = null;

        //System.out.println("Closing MOSize");

        //MOSizeTable.clearSelection();
        Object newObject;
        newObject = StnGlobalTableModel.getValueAt(0, 1);

        if(newObject == null){
            value = "";
        }
        else{
            value = newObject.toString();
            value = value.trim();
        }

        if(StnGlobalTableModel.getRowCount() == 1 && value.equals("")){
            //if all the entry are good, allow close of the frame
            MainFrame.setVisible(false);
//            BTrek.getMO().refreshSize();
            return;
        }

        //check for empty entry
        for(int i=0; i < StnGlobalTableModel.getRowCount(); i++){
            newObject = StnGlobalTableModel.getValueAt(i, 1);
            if(newObject == null){
                //if one of the entry is empty,
                //prompt user's notification, but will not exit.
                String message = BTrek.getRBString("SGSErrEmptyRow");
                JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                return;
            }
            else{
                value = newObject.toString();
                value = value.trim();
                if(value.equals("")){
                    //if one of the entry is empty,
                    //prompt user's notification, but will not exit.
                    String message = BTrek.getRBString("SGSErrEmptyRow");
                    JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                    return;
                }
            }

            //check for duplicate
            for(int j=0; j < StnGlobalTableModel.getRowCount(); j++){
                if(i != j){
                    newObject = StnGlobalTableModel.getValueAt(j,1);
                    if(newObject == null){
                        otherValue = "";
                    }
                    else{
                        otherValue = newObject.toString();
                        otherValue = otherValue.trim();
                    }
                    if(value.equals(otherValue)){
                        //prompt user's notification if there is a duplicate.
                        String message = BTrek.getRBString("SGSErrRepeatRow");
                        JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                        return;
                    }
                }
            }
            
            
                //Check entry and delete substation
                String valueString = value.toString();
                int valueInt = Integer.parseInt(value);
                
                String numStationStr = numStationTxt.getText().trim();
                int numStationInt = Integer.parseInt(numStationStr); 
                System.out.println("numStationStr: "+numStationStr);
            
                Vector stnPartVec = new Vector();
                String str2="b", str3="c", str4="d";
                stnPartVec.add(str2);
                stnPartVec.add(str3);
                stnPartVec.add(str4);
 
                System.out.println("stnPartVec: " + stnPartVec);

            
                StringBuffer stnPartBuf = new StringBuffer();
                String stnPartVecStr = "";
/*
                String Station =  "INSERT INTO Station "+
                                        "(ProdLine, StationID, LoginStatus, IsAssigned, Alive, "+
                                        "EmpID, EmpFName, EmpLName, LEDName, CurOpCode, "+
                                        "Shift, CurDesignCode, CurWkDate, MachRepair) "+
                                        "VALUES (?,?,'N','N','N',"+
                                        "'','','','','', -1, '', '1970-1-1', 'N')"; 
                PreparedStatement psUpdateStation = BTrek.getDB().getPreStat(updateStation);
*/            
                String delStation = "DELETE FROM Station WHERE ProdLine=? AND StationID=?";
                PreparedStatement psDelStation = BTrek.getDB().getPreStat(delStation);

 
                if(valueInt > 0){
                    if (valueInt > numStationInt){
                        JOptionPane.showMessageDialog(null, BTrek.getRBString("errNotMainStn"), BTrek.getRBString("Message"), 1);
                    }
                    else{
                        for (int k=0; k<stnPartVec.size(); k++){
                            stnPartVecStr = value.concat(stnPartVec.elementAt(k).toString());
                            newStnPartVec.add(stnPartVecStr);
                            
                            
                            
                            psDelStation.setString(1, Prod_Line);
                            psDelStation.setString(2, stnPartVecStr);
                            BTrek.getDB().preQueryToUpdateDB(psDelStation);
                        }
                    }
                }
            }
        
            //confirmation for delete subStation
            String confirmTxt = BTrek.getRBString("SGSDeleteCfmMsg")+
                                "\n"+BTrek.getRBString("SGSSubStation")+": "+newStnPartVec;

            String confirmTitle = BTrek.getRBString("SGSDeleteCfmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;

            int selectedValue = JOptionPane.showConfirmDialog(null,
                                confirmTxt,
                                confirmTitle,
                                optionType,
                                msgType);

            if(selectedValue != 0){
                // return if selected not to add
                return;
            }
        
            EditableRowIndex = 1; //reset the editable row index to 1 (default)
        }catch (Exception ex){
            String message = BTrek.getRBString("SGSErrDeleteWrongEntry");
            JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
//            JOptionPane.showMessageDialog(null,"delete action \n"+ ex);
        }
        //if all the entry are good, allow close of the frame
        MainFrame.setVisible(false);
        
        String className = parentPane.getClass().getName();
        //System.out.println("Class Name in MOMat: "+className);
/*        
        if(className.equals("com.smartmrt.cuttingRm.MO")){
            BTrek.getMO().refreshSize();
        }
        else if(className.equals("com.smartmrt.cuttingRm.EditMO")){
            BTrek.getEditMO().refreshSize();
        }
*/        
    }
    

    /********************
     * CLOSING FUNCTION
     ********************/
    private void closeFrame(){
 /*       try{
        String value = null;
        String otherValue = null;

        //System.out.println("Closing MOSize");

        //MOSizeTable.clearSelection();
        Object newObject;
        newObject = StnGlobalTableModel.getValueAt(0, 1);

        if(newObject == null){
            value = "";
        }
        else{
            value = newObject.toString();
            value = value.trim();
        }

        if(StnGlobalTableModel.getRowCount() == 1 && value.equals("")){
            //if all the entry are good, allow close of the frame
            MainFrame.setVisible(false);
//            BTrek.getMO().refreshSize();
            return;
        }

        //check for empty entry
        for(int i=0; i < StnGlobalTableModel.getRowCount(); i++){
            newObject = StnGlobalTableModel.getValueAt(i, 1);
            if(newObject == null){
                //if one of the entry is empty,
                //prompt user's notification, but will not exit.
                String message = BTrek.getRBString("MOErrEmptyRow");
                JOptionPane.showMessageDialog(MainFrame, message);
                return;
            }
            else{
                value = newObject.toString();
                value = value.trim();
                if(value.equals("")){
                    //if one of the entry is empty,
                    //prompt user's notification, but will not exit.
                    String message = BTrek.getRBString("MOErrEmptyRow");
                    JOptionPane.showMessageDialog(MainFrame, message);
                    return;
                }
            }

            //check for duplicate
            for(int j=0; j < StnGlobalTableModel.getRowCount(); j++){
                if(i != j){
                    newObject = StnGlobalTableModel.getValueAt(j,1);
                    if(newObject == null){
                        otherValue = "";
                    }
                    else{
                        otherValue = newObject.toString();
                        otherValue = otherValue.trim();
                    }
                    if(value.equals(otherValue)){
                        //prompt user's notification if there is a duplicate.
                        String message = BTrek.getRBString("MOErrRepeatRow");
                        JOptionPane.showMessageDialog(MainFrame, message);
                        return;
                    }
                }
            }
            
            System.out.println ("Selected Value  " +i+ ": "+ value);
            
            
            
            
              
                int valueInt = Integer.parseInt(value);
                
                String numStationStr = numStationTxt.getText().trim();
                int numStationInt = Integer.parseInt(numStationStr); 
            
                Vector stnPartVec = new Vector();
                String str2="b", str3="c", str4="d";
                stnPartVec.add(str2);
                stnPartVec.add(str3);
                stnPartVec.add(str4);
 
                System.out.println("stnPartVec: " + stnPartVec);

            
                StringBuffer stnPartBuf = new StringBuffer();
                String stnPartVecStr = "";
                String newStnPart;

                String updateStation =  "INSERT INTO Station "+
                                        "(ProdLine, StationID, LoginStatus, IsAssigned, Alive, "+
                                        "EmpID, EmpFName, EmpLName, LEDName, CurOpCode, "+
                                        "Shift, CurDesignCode, CurWkDate, MachRepair) "+
                                        "VALUES (?,?,'N','N','N',"+
                                        "'','','','','', -1, '', '1970-1-1', 'N')";
                PreparedStatement psUpdateStation = BTrek.getDB().getPreStat(updateStation);
            
                String delStation = "DELETE FROM Station WHERE ProdLine=? ";
                PreparedStatement psDelStation = BTrek.getDB().getPreStat(delStation);
 
                if(valueInt > 0){
                    if (valueInt > numStationInt){
                        JOptionPane.showMessageDialog(null,"Station No. is NOT part of the main Station");
                    }
                    else{
                        for (int j=0; j<stnPartVec.size(); j++){
                            stnPartVecStr = value.concat(stnPartVec.elementAt(j).toString());
                            newStnPartVec.add(stnPartVecStr);
                
                            psUpdateStation.setString(1, Prod_Line);
                            psUpdateStation.setString(2, stnPartVecStr);
                            BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                        }
                    }
                }
                else if (value.equals("0")){ 
                    psDelStation.setString(1, Prod_Line);
                    BTrek.getDB().preQueryToUpdateDB(psDelStation);
                }
            
            
            
            
        }
*/
        
        //if all the entry are good, allow close of the frame
        MainFrame.setVisible(false);
        
        String className = parentPane.getClass().getName();
        //System.out.println("Class Name in MOMat: "+className);
/*        
        if(className.equals("com.smartmrt.cuttingRm.MO")){
            BTrek.getMO().refreshSize();
        }
        else if(className.equals("com.smartmrt.cuttingRm.EditMO")){
            BTrek.getEditMO().refreshSize();
        }
*/        
//        EditableRowIndex = 1; //reset the editable row index to 1 (default)
//        }catch (Exception ex){
//            JOptionPane.showMessageDialog(null,"close action \n"+ ex);
//        }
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
            Logger.getLogger(StationGlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
             
            setIconImage(icon);
        //refreshTable && sizeComboBox
        refreshComboBox();
        displayTable();

        //call the generic show()
        MainFrame.show();
        if(MainFrame.getState() == Frame.ICONIFIED){
            MainFrame.setState(Frame.NORMAL);
        }
        MainFrame.toFront();
    }

    public void setData(String numStationValue, Vector data){
        numStationTxt.setText(numStationValue);
        rowDataVec = data;
    }

    public void setParent(Object parentPaneObj){
        parentPane = parentPaneObj;
    }

	public void restrictEditRow(int rowIndex){
		EditableRowIndex = rowIndex;		
		StnGlobalTableModel.setEditableRowInterval(0,(EditableRowIndex - 1), false); //disable edit
		
	}
    /**********************
     * Create InternalFrameEventListener
     **********************/

    public void windowOpened(WindowEvent e){
        //Called just after the listened-to internal frame has been shown for the first time.
        //System.out.println("IF opened");
    }

    public void windowClosing(WindowEvent e){
        //Called before it is closed
        //System.out.println("IF closing");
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
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(StationGlobalSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
             
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

}

