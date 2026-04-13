// $Id: MO.java,v 1.5 2006/01/19 00:56:04 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 27, 2007
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Planner Software
 *********************************************************/
package com.smartmrt.production;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import java.io.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;

public class ProdPlanner extends JPanel
        implements ActionListener {
    
    // ----------- global variables --------
    JPanel MOPanel;
    SimpleInternalFrame MOFrame;
    JTextField MOTxt, POTxt;
    JTextField designDescTxt, customerTxt;
    JTextField MORemarkTxt;
    DateChooser MODateDC, shipDateDC;
    JButton designSearchButton, ProdViewButton;
    JSearchableComboBox customerCB, designCodeCB, shipDestCB, shipModeCB;
    JTextField numMatTxt, numSizeTxt, ProdQtyTxt, StationTxt, TargetTxt, WorkingHrTxt, ProdEstTxt;
    JTextField TotalSAMTxt, TotalOperatorTxt, TotalMachineTxt;
    JButton numMatButton;
    JButton numSubPartButton;
    JButton numSizeButton;
    JButton printButton, CalculatorButton;
    JTable ProdTable;
    JScrollPane ProdTablepane;
    JButton clearFormButton, addRowButton, removeRowButton;
    JButton exportButton, closeButton;
    ToolBarButton exitIconButton;
    static int tableWidth = 400;
    static int tableHeight = 50;
    static String DEFAULTSTRING = BTrek.getRBString("MODefault");
    // ----- tmp database variables -------
    // Note: they are double vectors (following the JTable rowData format)
    Vector MOMatDataVec = new Vector();
    Vector MOSizeDataVec = new Vector();
    Vector MOSubPartDataVec = new Vector();
    Vector MOColorOrderQttyVec = new Vector(); //note that these 2 vector must
    Vector MOSizeOrderQttyVec = new Vector(); //have the same number of row entries
    Vector prodColName;
    Vector DesignSeqVec = new Vector();
    // --------- database query ---------------
    static String customerCBQuery = "SELECT Name FROM customer ORDER BY Name";
    static String designCodeCBQuery = "SELECT DesignCode FROM design ORDER BY DesignCode";
    static String designInfoQuery = "SELECT DesignName, Customer FROM design WHERE DesignCode=?";
    static String MachineQuery = " select machine.model, machinedetail.serialno " +
            " from operation,machine,machinedetail where " +
            " operation.opcode = ? and " +
            " machine.machinecode = operation.machinecode and " +
            " machine.machinecode = machinedetail.machinecode ";
    static String DesignSeqQuery = "SELECT Opcode, Opdesc, Piecerate, SAM from DesignSeq where designcode = ? ORDER BY SEQNO";
    static PreparedStatement psCusQuery;
    static PreparedStatement psDesignCodeQuery;
    static PreparedStatement psDesignInfoQuery;
    static PreparedStatement psMachineQuery;
    static PreparedStatement psDesignSeqQuery;
    static String baseExportDirLoc = "C:/";
    static Vector ExpColName;
    SimpleDateFormat loadDateFormatter = new SimpleDateFormat("dd/MM/yyyy");
    java.util.Date curDate = BTrek.getWorkShift().getCurWkDate();
    String  FormatcurDate = loadDateFormatter.format(curDate);
    
    public ProdPlanner(){
        super(new BorderLayout());
        
        initPreparedStatement();
        
        prodColName = new Vector();
        prodColName.add(BTrek.getRBString("TCDSDBSeq"));
        prodColName.add(BTrek.getRBString("TCODBOpCode"));
        prodColName.add(BTrek.getRBString("TCODBDesc"));
        prodColName.add(BTrek.getRBString("TCODBSAM"));
        prodColName.add(BTrek.getRBString("PPOperator"));
        prodColName.add(BTrek.getRBString("SubMMachCode"));
        prodColName.add(BTrek.getRBString("PPStationUnit"));
        MOPanel = this;
        createContent();
    }
    
    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psCusQuery = BTrek.getMasterDB().getPreStat(customerCBQuery);
            psDesignCodeQuery = BTrek.getMasterDB().getPreStat(designCodeCBQuery);
            psDesignInfoQuery = BTrek.getMasterDB().getPreStat(designInfoQuery);
            psMachineQuery = BTrek.getMasterDB().getPreStat(MachineQuery);
            psDesignSeqQuery = BTrek.getMasterDB().getPreStat(DesignSeqQuery);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void createContent(){
        MOFrame = new SimpleInternalFrame(BTrek.getRBString("PPProductionPlanner"));
        //create the toolbar for the MOFrame
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        JToolBar MOToolbar = new ExtToolBar("MOToolBar");
        
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("MOCloseMO"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        
        MOToolbar.add(exitIconButton);
        MOFrame.setToolBar(MOToolbar);
        MOFrame.setContent(createMOForm());
        MOPanel.add(MOFrame, BorderLayout.CENTER);
    }
    
    private JPanel createMOForm(){
        //intialize the variables
        MOTxt = new JTextField();
        MOTxt.setInputVerifier(SMCUtility.alphaNumVerifier);
        MOTxt.setDocument(new JTextFieldLimit(20));
        
        customerCB = new JSearchableComboBox();
        customerCB.setEditable(true);
        
        customerTxt = new JTextField();
        customerTxt.setEditable(false);
        customerTxt.setFocusable(false);
                
        POTxt = new JTextField();
        POTxt.setDocument(new JTextFieldLimit(20));
        designCodeCB = new JSearchableComboBox();
        designCodeCB.addActionListener(this);
        designCodeCB.addKeyListener(new MyKeyListener());
        
        designDescTxt = new JTextField();
        MORemarkTxt = new JTextField();
        MORemarkTxt.setDocument(new JTextFieldLimit(100));
        designCodeCB.setEditable(true);
        designDescTxt.setEditable(false);
        designDescTxt.setFocusable(false);
        MODateDC = new DateChooser();
        
        designSearchButton = new JButton(BTrek.getRBString("ViewButton"));
        designSearchButton.addActionListener(this);
        
        ProdViewButton = new JButton(BTrek.getRBString("ViewDetailsButton"));
        ProdViewButton.addActionListener(this);
        
        numMatTxt = new JTextField();
        numSizeTxt = new JTextField();
        numMatTxt.setEditable(false);
        numSizeTxt.setEditable(false);
        ProdQtyTxt = new JTextField();
        ProdQtyTxt = SMCUtility.createIntegerTextField();
        ProdQtyTxt.setEditable(true);
        StationTxt = new JTextField();
        StationTxt.setEditable(false);
        StationTxt.setFocusable(false);
        TargetTxt = SMCUtility.createIntegerTextField();;
        TargetTxt.setEditable(true);
        TargetTxt.addKeyListener(new MyKeyListener());
        WorkingHrTxt = new JTextField();
        WorkingHrTxt.setEditable(false);
        WorkingHrTxt.setText(String.valueOf(BTrek.getShiftTimeMin()));
        WorkingHrTxt.setFocusable(false);
        
        ProdEstTxt = new JTextField();
        ProdEstTxt.setEditable(false);
        ProdEstTxt.setFocusable(false);
        
        clearFormButton = new JButton(BTrek.getRBString("ClearAllButton"));
        clearFormButton.addActionListener(this);
        
        String addIconPath = BTrek.getIconPath()+"16x16/add.gif";
        ImageIcon addIcon = new ImageIcon(addIconPath);
        addRowButton = new JButton(addIcon);
        addRowButton.addActionListener(this);
        
        String removeIconPath = BTrek.getIconPath()+"16x16/remove.gif";
        ImageIcon removeIcon = new ImageIcon(removeIconPath);
        removeRowButton = new JButton(removeIcon);
        removeRowButton.addActionListener(this);
        
        String CalulatorIconPath = BTrek.getIconPath()+"16x16/Calculator.png";
        ImageIcon CalulatorIcon = new ImageIcon(CalulatorIconPath);
        CalculatorButton = new JButton(CalulatorIcon);
        CalculatorButton.addActionListener(this);
        
        String saveIconPath = BTrek.getIconPath()+"16x16/save.png";
        ImageIcon saveIcon = new ImageIcon(saveIconPath);
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        exportButton.addActionListener(this);
        closeButton.addActionListener(this);
        
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);
        
        ProdTable = new JTable();
        ProdTable.setFocusable(false);
        
        ProdTablepane = new JScrollPane(ProdTable);
        ProdTablepane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        ProdTablepane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        ProdTablepane.setBorder(new MatteBorder(1,1,1,1,Color.GRAY));
        
        ProdTablepane.getViewport().setBackground(Color.WHITE);
        // --------------------- creating forms ------------------------------//
        FormLayout MOForm = new FormLayout("R:60dlu, 4dlu, F:80dlu, 10dlu, R:P, 4dlu, F:80dlu",
                "P");
        PanelBuilder MOFormBuilder = new PanelBuilder(MOForm);
        CellConstraints cc = new CellConstraints();
        // --------------- creating Material and Size form -----------
        FormLayout MaterialSizeForm = new FormLayout(
                "R:100dlu, 4dlu, 70dlu, 4dlu, 12dlu, 4dlu, R:70dlu, 4dlu, 100dlu, 1dlu, "+
                "R:P, 4dlu, 40dlu, 4dlu, P",
                "P, 1dlu, P,1dlu,P,1dlu,P,1dlu,P,P"
                );
        
        PanelBuilder MaterialSizeBuilder = new PanelBuilder(MaterialSizeForm);
        MaterialSizeBuilder.addLabel(BTrek.getRBString("SubMDesign"), cc.xy(7,1));
        MaterialSizeBuilder.add(designCodeCB, cc.xy(9,1));
        MaterialSizeBuilder.add(designSearchButton, cc.xy(11,1));
        
        MaterialSizeBuilder.addLabel(BTrek.getRBString("PPWorkHour"), cc.xy(1,1));
        MaterialSizeBuilder.add(WorkingHrTxt, cc.xy(3,1));
        MaterialSizeBuilder.addLabel(BTrek.getRBString("MODesignDesc"), cc.xy(7,3));
        MaterialSizeBuilder.add(designDescTxt, cc.xywh(9,3,3,1));
        
        MaterialSizeBuilder.addLabel(BTrek.getRBString("PPProdQty"), cc.xy(1,3));
        MaterialSizeBuilder.add(ProdQtyTxt, cc.xy(3,3));
        MaterialSizeBuilder.addLabel(BTrek.getRBString("MOCustomer"), cc.xy(7,5));
        MaterialSizeBuilder.add(customerTxt, cc.xywh(9,5,3,1));
        
        MaterialSizeBuilder.addLabel(BTrek.getRBString("PPProdTarget"), cc.xy(1,5));
        MaterialSizeBuilder.add(TargetTxt, cc.xy(3,5));
        MaterialSizeBuilder. addLabel(BTrek.getRBString("PPEstUnit"), cc.xy(7,7));
        MaterialSizeBuilder.add(StationTxt, cc.xy(9,7));
        
        MaterialSizeBuilder.addLabel(BTrek.getRBString("PPProdEst"), cc.xy(1,7));
        MaterialSizeBuilder.add(ProdEstTxt, cc.xy(3,7));
        MaterialSizeBuilder.add(ProdViewButton, cc.xy(7,9));
        //-------------build button panel ---------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(clearFormButton);
        buttonBuilder.addGlue();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(exportButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        
        JPanel buttonBar = buttonBuilder.getPanel();
        // ------------- create overall form layout ---------------------
        FormLayout overallForm = new FormLayout("F:P:G",
                "P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu,"+
                "P, 0dlu, F:P:G, 3dlu, P");
        PanelBuilder overallBuilder = new PanelBuilder(overallForm);
        overallBuilder.setDefaultDialogBorder();
        overallBuilder.add(MOFormBuilder.getPanel(), cc.xy(1,1));
        overallBuilder.addSeparator(BTrek.getRBString("PPProdInfo"), cc.xy(1,7));
        overallBuilder.add(MaterialSizeBuilder.getPanel(), cc.xy(1,9));
        overallBuilder.addSeparator(BTrek.getRBString("PPTimeStudy"), cc.xy(1,13));
        overallBuilder.add(ProdTablepane, cc.xy(1,15));
        overallBuilder.add(buttonBar, cc.xy(1,17));
        overallBuilder.getPanel().setBorder(new EmptyBorder(8,10,8,10));
        return overallBuilder.getPanel();
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        //unselect the entire orderTable_color before execute other action
        //else it may cause null pointer exception if one field is still in selection
        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
            closeFrame();
        }
        else if(source == designSearchButton){
            BTrek.getDesignCode().showFrameSelect();
            if(designCodeCB.getSelectedIndex() >= 0)
                BTrek.getDesignCode().selectDesign(designCodeCB.getSelectedItem().toString());
        }
        else if(source == designCodeCB){
             try{
                Object selectedItem = designCodeCB.getSelectedItem();
                if(selectedItem == null){
                    designCodeCB.getEditor().setItem("");
                    designDescTxt.setText("");
                    customerTxt.setText("");
                    return; //quit the action if the selected item is null
                }
                psDesignInfoQuery.setString(1, selectedItem.toString());
                Vector designInfoValue = BTrek.getMasterDB().preQueryToVector(psDesignInfoQuery);
                DisplayDefaultProdDetails();
                if(designInfoValue != null){
                    if(designInfoValue.size() == 1){
                        designDescTxt.setText(((Vector)designInfoValue.elementAt(0)).elementAt(0).toString());
                        customerTxt.setText(((Vector)designInfoValue.elementAt(0)).elementAt(1).toString());
                        return;
                    }
                  }
                //otherwise clear the value
                designDescTxt.setText("");
                customerTxt.setText("");
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,"from designCodeCB action: "+ex, BTrek.getRBString("Message"), 1);
            }
        }
        else if (source == clearFormButton){
            String confirmTxt = BTrek.getRBString("ClearConfirmMsg");
            String confirmTitle = BTrek.getRBString("ClearFormTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;
            int selectedValue = JOptionPane.showConfirmDialog(null,
                    confirmTxt,
                    confirmTitle,
                    optionType,
                    msgType);
            if(selectedValue == 0){
                clearForm();
            }
        }
        else if (source == exportButton){
            ExportAction();
        } 
        else if (source == ProdViewButton){
            String designCodeValue = designCodeCB.getEditor().getItem().toString();
            int designSelectedIndex = designCodeCB.getSelectedIndex();
            if(designCodeValue.equals("")){
                 JOptionPane.showMessageDialog(null, BTrek.getRBString("PPErrDesign"), BTrek.getRBString("Message"), 1);
                 return;
            }else{
                  DisplayProdDetails();
            } 
        } else if(source == printButton){
            PrintSMRT.printProdPlannerReport();
        }
    }
    /*******************************************
     * other private methods
     *******************************************/
    private void DisplayDefaultProdDetails(){
        String designCodeValue = designCodeCB.getEditor().getItem().toString();
        int designSelectedIndex = designCodeCB.getSelectedIndex();
        
        if(designCodeValue.equals(""))
        {
            DesignSeqVec.clear();
        } 
        else
        {
            try{
                DesignSeqVec.clear();
                boolean dataExistFlag = true;

                int seqCnt = 1;
                float SUMSAM = 0;
                float SUMOPERATOR = 0;
                int SUMMACHINE = 0;
                                                
                psDesignSeqQuery.setString(1,designCodeCB.getEditor().getItem().toString());
                Vector DesignSeq_Vec = BTrek.getMasterDB().preQueryToVector(psDesignSeqQuery);

                for(int i=0; i < DesignSeq_Vec.size(); i++)
                {
                    Integer indexValue = new Integer(seqCnt);
                    String opCodeValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(0).toString();
                    String opDescValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(1).toString();
                    String pcsRateValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(2).toString();
                    String SAMValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(3).toString();

                    float fltSAMValue = Float.parseFloat(SAMValue);
                    float fltOperator = 0;
                    float fltRndOperator = Math.round(fltOperator*10)/(float)10;
                    String StrOperator = String.valueOf(fltRndOperator);

                    Vector MachineVec = new Vector();
                    MachineVec.clear();
                    try{
                        psMachineQuery.setString(1,opCodeValue);
                        MachineVec = BTrek.getMasterDB().preQueryToVector(psMachineQuery);
                    } catch (SQLException sqle) {
                        try{
                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                        } catch (Exception ex){
                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                        }
                    }
                    Vector newRow = new Vector();
                    newRow.add(indexValue);
                    newRow.add(opCodeValue);
                    newRow.add(opDescValue);
                    newRow.add(BTrek.getDecimalConvert().SAMDecimal(SAMValue));
                    newRow.add(new Float(fltRndOperator));
                    newRow.add("");
                    int intbigd = Math.round(fltRndOperator);
                    String StrRndOperator = String.valueOf(intbigd);
                    newRow.add(new Integer(intbigd));
                    DesignSeqVec.add(newRow);
                    seqCnt++;
                    SUMSAM = SUMSAM + fltSAMValue;
                    SUMOPERATOR = SUMOPERATOR + fltRndOperator;
                    SUMMACHINE = SUMMACHINE + intbigd;
                }
                Vector sumRow = new Vector();

                String StrSUMSAM = BTrek.getDecimalConvert().SAMDecimal(SUMSAM);
                float RndSUMOP = Math.round(SUMOPERATOR*10)/(float)10;
                String StrSUMOP = String.valueOf(RndSUMOP);
                String StrSUMMACHINE = String.valueOf(SUMMACHINE);

                sumRow.add("");
                sumRow.add("");
                sumRow.add("                                                   "+BTrek.getRBString("TotalValue")+":");
                sumRow.add(StrSUMSAM);
                sumRow.add(StrSUMOP);
                sumRow.add("");
                sumRow.add(StrSUMMACHINE);
                DesignSeqVec.add(sumRow);
                if(RndSUMOP >= SUMMACHINE){
                    StationTxt.setText(StrSUMOP);
                }
                else{
                    StationTxt.setText(StrSUMMACHINE);
                }
            } 
            catch (Exception ex2){
                JOptionPane.showMessageDialog(null,"ProdPlanner: displayProdDetails()\n"+ ex2, BTrek.getRBString("Message"), 1);
            }
        }
        MyTableModel curTM = new MyTableModel(DesignSeqVec, prodColName);
        ProdTable.setModel(curTM);
        ProdTable.getTableHeader().setReorderingAllowed(false);
        ProdTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        //adjust the column width
        int [] widthSize = {50,75,250,75,75,100,100};
        for(int i=0; i < ProdTable.getColumnCount(); i++){
            TableColumn tc = ProdTable.getColumnModel().getColumn(i);
            if(i == 3){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
            }
        }
        TableColumn column = null;
        for(int i=0; i < widthSize.length; i++){
            column = ProdTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]);
        }
         //give Red color rendering on the total row
        Vector lastRowVec = new Vector();
        for(int i=0; i < ProdTable.getRowCount(); i++){
            if(i==ProdTable.getRowCount()-1){
                lastRowVec.add(new Integer(i));
            }
        }
       for(int i=0; i < ProdTable.getRowCount(); i++){
           if(i== ProdTable.getRowCount()-1){
                ProdTable.setDefaultRenderer(String.class, new LastRowGreyRenderer(lastRowVec,SwingConstants.CENTER));
                ProdTable.setDefaultRenderer(Integer.class, new LastRowGreyRenderer(lastRowVec, SwingConstants.CENTER));
                ProdTable.setDefaultRenderer(Float.class, new LastRowGreyRenderer(lastRowVec, SwingConstants.CENTER));
                ProdTable.setDefaultRenderer(BigDecimal.class, new LastRowGreyRenderer(lastRowVec, SwingConstants.CENTER));
            }
        }
    }
    
    private void DisplayProdDetails(){
        String designCodeValue = designCodeCB.getEditor().getItem().toString();
        int designSelectedIndex = designCodeCB.getSelectedIndex();
        WorkingHrTxt.setText(String.valueOf(BTrek.getShiftTimeMin()));
        
        if(designCodeValue.equals("")){
            DesignSeqVec.clear();
        } else if(TargetTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("PPErrTarget"), BTrek.getRBString("Message"), 1);
            return;
        } else if(ProdQtyTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("PPErrProdQty"), BTrek.getRBString("Message"), 1);
            return;
        } else if(Integer.parseInt(ProdQtyTxt.getText().trim()) <= 0){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("PPErrProdQty"), BTrek.getRBString("Message"), 1);
            return;
        } else if(Integer.parseInt(TargetTxt.getText().trim()) <= 0){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("PPErrTarget"), BTrek.getRBString("Message"), 1);
            return;
        } else{
            double ProdEst = Double.parseDouble(ProdQtyTxt.getText())/Double.parseDouble(TargetTxt.getText());
            BigDecimal BDOperator = new BigDecimal(ProdEst).setScale(1, BigDecimal.ROUND_HALF_UP);
            ProdEstTxt.setText(String.valueOf(BDOperator));
            try{
                DesignSeqVec.clear();
                boolean dataExistFlag = true;
                                    
                int seqCnt = 1;
                float SUMSAM = 0;
                float SUMOPERATOR = 0;
                int SUMMACHINE = 0;
                    
                psDesignSeqQuery.setString(1,designCodeCB.getEditor().getItem().toString());
                Vector DesignSeq_Vec = BTrek.getMasterDB().preQueryToVector(psDesignSeqQuery);

                for(int i=0; i < DesignSeq_Vec.size(); i++){

                    Integer indexValue = new Integer(seqCnt);
                    String opCodeValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(0).toString();
                    String opDescValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(1).toString();
                    String pcsRateValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(2).toString();
                    String SAMValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(3).toString();

                    float fltSAMValue = Float.parseFloat(SAMValue);
                    float PcsPerDay = Integer.parseInt(WorkingHrTxt.getText())/fltSAMValue;
                    float fltOperator = Integer.parseInt(TargetTxt.getText())/PcsPerDay;
                    float fltRndOperator = Math.round(fltOperator*10)/(float)10;
                    String StrOperator = String.valueOf(fltRndOperator);

                    Vector MachineVec = new Vector();
                    MachineVec.clear();
                    try{ 
                        psMachineQuery.setString(1,opCodeValue);

                        MachineVec = BTrek.getMasterDB().preQueryToVector(psMachineQuery);

                    } catch (SQLException sqle) {
                        try{
                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                        } catch (Exception ex){
                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                        }
                    }
                    Vector newRow = new Vector();
                    newRow.add(indexValue);
                    newRow.add(opCodeValue);
                    newRow.add(opDescValue);
                    newRow.add(BTrek.getDecimalConvert().SAMDecimal(SAMValue));
                    newRow.add(new Float(fltRndOperator));

                    if(MachineVec.size() <= 0 ){
                        newRow.add("");
                    } else{
                        newRow.add(((Vector)MachineVec.elementAt(0)).elementAt(0).toString());
                    }
                    int intbigd = Math.round(fltRndOperator);
                    String StrRndOperator = String.valueOf(intbigd);
                    newRow.add(new Integer(intbigd));
                    DesignSeqVec.add(newRow);
                    seqCnt++;
                    SUMSAM = SUMSAM + fltSAMValue;
                    SUMOPERATOR = SUMOPERATOR + fltRndOperator;
                    SUMMACHINE = SUMMACHINE + intbigd;
                }                       
                Vector sumRow = new Vector();

                String StrSUMSAM = BTrek.getDecimalConvert().SAMDecimal(SUMSAM);
                float RndSUMOP = Math.round(SUMOPERATOR*10)/(float)10;
                String StrSUMOP = String.valueOf(RndSUMOP);
                String StrSUMMACHINE = String.valueOf(SUMMACHINE);

                sumRow.add("");
                sumRow.add("");
                sumRow.add("       "+BTrek.getRBString("TotalValue")+":");
                sumRow.add(StrSUMSAM);
                sumRow.add(StrSUMOP);
                sumRow.add("");
                sumRow.add(StrSUMMACHINE);
                DesignSeqVec.add(sumRow);

                if(RndSUMOP >= SUMMACHINE){
                    StationTxt.setText(StrSUMOP);
                }
                else{
                    StationTxt.setText(StrSUMMACHINE);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null,"ProdPlanner: displayProdDetails()\n"+ ex2, BTrek.getRBString("Message"), 1);
            }
        }
        MyTableModel curTM = new MyTableModel(DesignSeqVec, prodColName);
        ProdTable.setModel(curTM);
        ProdTable.getTableHeader().setReorderingAllowed(false);
        ProdTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        //adjust the column width
        int [] widthSize = {50,75,250,75,75,100,100};
      
        TableColumn column = null;
        for(int i=0; i < widthSize.length; i++){
            column = ProdTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]);
        }
         //give Red color rendering on the total row
        Vector lastRowVec = new Vector();
        for(int i=0; i < ProdTable.getRowCount(); i++){
            if(i==ProdTable.getRowCount()-1){
                lastRowVec.add(new Integer(i));
            }
        }
       for(int i=0; i < ProdTable.getRowCount(); i++){
           if(i== ProdTable.getRowCount()-1){
                ProdTable.setDefaultRenderer(String.class, new LastRowGreyRenderer(lastRowVec,SwingConstants.CENTER));
                ProdTable.setDefaultRenderer(Integer.class, new LastRowGreyRenderer(lastRowVec, SwingConstants.CENTER));
                ProdTable.setDefaultRenderer(Float.class, new LastRowGreyRenderer(lastRowVec, SwingConstants.CENTER));
                ProdTable.setDefaultRenderer(BigDecimal.class, new LastRowGreyRenderer(lastRowVec, SwingConstants.CENTER));
            }
        }
    }
    
   private void readGlobalExportPath(){
            try{
                String SETUP_FILE_NAME = BTrek.globalsetting();
                //read the global setting file to initialise the database IP address
                File setupFile = new File(SETUP_FILE_NAME);
                String newLine = new String();
                if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader br = new BufferedReader(fr);
                    while ((newLine = br.readLine()) != null) {
                        if(newLine.trim().equals("")){
                        } else if(newLine.charAt(0) == '/'){
                        } else{
                            StringTokenizer token = new StringTokenizer(newLine, "=");
                            String GlobalVarName = "";
                            String GlobalVarValue = "";
                            try{
                                GlobalVarName = token.nextToken();
                                GlobalVarName = GlobalVarName.trim();
                                if(GlobalVarName.equals("EXPORT_PATH")){
                                    GlobalVarValue = token.nextToken();
                                    GlobalVarValue = GlobalVarValue.trim();
                                    //store export path location
                                    baseExportDirLoc = GlobalVarValue;
                                }
                            } catch (Exception exToken){
                                System.err.println("loadImagePathNLang: "+exToken);
                                if(!GlobalVarName.equals("")){
                                    System.out.println("Error loading Global Variable, "+GlobalVarName+" in GlobalSetupFile!");
                                } else{
                                    System.out.println("Error loading Global Variable in GlobalSetupFile!");
                                }
                            }
                        }
                    }
                    br.close();
                    fr.close();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
    
    private void ExportAction(){
        readGlobalExportPath();
        if(baseExportDirLoc.endsWith("/") || baseExportDirLoc.endsWith("\\")){
            int newSize = baseExportDirLoc.length() - 1;
            baseExportDirLoc = baseExportDirLoc.substring(0,newSize);
        }
        String logExportDirName = baseExportDirLoc + "/ProductionPlanner";
        String logFileName = logExportDirName+"/"+designCodeCB.getEditor().getItem().toString()+".csv";
        File logExportDir = new File(logExportDirName);
        File logFile = new File(logFileName);
        //create new directory if it doesn't exist
        if(!logExportDir.isDirectory()){
            if(!logExportDir.mkdir()){
                System.out.println("Error creating Export Planner log directory!");
            }
        }
        //create new file if it doesn't exist
        if(!logFile.exists()){
            try{
                if(!logFile.createNewFile()){
                    System.out.println("Error creating new Planner Log file!");
                }
            } catch (IOException ex){
                System.out.println(ex);
            }
        }
        try{
            FileWriter fw     = new FileWriter(logFile);
            BufferedWriter bw = new BufferedWriter(fw);
            ExpColName = new Vector();
            ExpColName.add(BTrek.getRBString("TCDSDBSeq"));   	
            ExpColName.add(BTrek.getRBString("TCODBOpCode"));
            ExpColName.add(BTrek.getRBString("TCODBDesc"));     	
            ExpColName.add(BTrek.getRBString("TCODBSAM"));      	
            ExpColName.add(BTrek.getRBString("PPOperator"));		
            ExpColName.add(BTrek.getRBString("SubMMachCode"));
            ExpColName.add(BTrek.getRBString("PPStationUnit"));		
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("PPTitle")+"\"");
            bw. newLine();
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("Date")+ ":"+"\",");
            bw. write("\""+FormatcurDate+"\"");
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("SubMDesign")+ ":"+"\",");
            bw.write("\""+designCodeCB.getEditor().getItem().toString()+"\"");
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("PPWorkHour")+ ":"+"\",");
            bw.write("\""+WorkingHrTxt.getText()+"\"");
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("PPProdQty")+ ":"+"\",");
            bw.write("\""+ProdQtyTxt.getText()+"\"");
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("PPProdTarget")+ ":"+"\",");
            bw.write("\""+TargetTxt.getText()+"\"");
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("PPEstUnit")+ ":"+"\",");
            bw.write("\""+StationTxt.getText()+"\"");
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("PPProdEst")+ ":"+"\",");
            bw.write("\""+ProdEstTxt.getText()+"\"");
            bw. newLine();
            bw. newLine();
            
            int lastIndex = ExpColName.size()-1;
            for(int i=0; i < ExpColName.size(); i++){
                if(i==lastIndex){
                    bw.write("\""+ExpColName.elementAt(i).toString()+"\"");
                    bw.newLine();
                } else{
                    bw.write("\""+ExpColName.elementAt(i).toString()+"\",");
                }
            }
            //Write Production time study
            String designCodeValue = designCodeCB.getEditor().getItem().toString();
            boolean dataExistFlag = true;
                
            int seqCnt = 1;
            float SUMSAM = 0;
            float SUMOPERATOR = 0;
            int SUMMACHINE = 0;
                                                                
            psDesignSeqQuery.setString(1,designCodeCB.getEditor().getItem().toString());
            Vector DesignSeq_Vec = BTrek.getMasterDB().preQueryToVector(psDesignSeqQuery);

            for(int i=0; i < DesignSeq_Vec.size(); i++){
                Integer indexValue = new Integer(seqCnt);
                String opCodeValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(0).toString();
                String opDescValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(1).toString();
                String pcsRateValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(2).toString();
                String SAMValue = ((Vector)DesignSeq_Vec.elementAt(i)).elementAt(3).toString();

                float fltSAMValue = Float.parseFloat(SAMValue);
                float PcsPerDay = Integer.parseInt(WorkingHrTxt.getText())/fltSAMValue;
                float fltOperator = Integer.parseInt(TargetTxt.getText())/PcsPerDay;
                float fltRndOperator = Math.round(fltOperator*10)/(float)10;
                String StrOperator = String.valueOf(fltRndOperator);

                Vector MachineVec = new Vector();
                MachineVec.clear();
                try{
                    psMachineQuery.setString(1,opCodeValue);

                    MachineVec = BTrek.getMasterDB().preQueryToVector(psMachineQuery);

                } catch (SQLException sqle) {
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                }

                int intbigd = Math.round(fltRndOperator);
                String StrRndOperator = String.valueOf(intbigd);

                seqCnt++;
                SUMSAM = SUMSAM + fltSAMValue;
                SUMOPERATOR = SUMOPERATOR + fltRndOperator;
                SUMMACHINE = SUMMACHINE + intbigd;

                bw.write("\""+indexValue+"\",");
                bw.write("\""+opCodeValue+"\",");
                bw.write("\""+opDescValue+"\",");
                bw.write("\""+SAMValue+"\",");
                bw.write("\""+StrOperator+"\",");

                Vector MachineVecExp = new Vector();
                MachineVecExp.clear();
                try
                {
                    psMachineQuery.setString(1,opCodeValue);
                    MachineVecExp = BTrek.getMasterDB().preQueryToVector(psMachineQuery);
                } 
                catch (SQLException sqle) 
                {
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                }

                if(MachineVecExp.size() <= 0 ){
                    bw.write("\""+""+"\",");
                } else{
                    bw.write("\""+((Vector)MachineVecExp.elementAt(0)).elementAt(0).toString()+"\",");
                }

                bw.write("\""+StrRndOperator+"\"");
                bw.newLine();    
            }                    
            Vector sumRow = new Vector();

            String StrSUMSAM = BTrek.getDecimalConvert().SAMDecimal(SUMSAM);

            float RndSUMOP = Math.round(SUMOPERATOR*10)/(float)10;
            String StrSUMOP = String.valueOf(RndSUMOP);

            String StrSUMMACHINE = String.valueOf(SUMMACHINE);

            bw.write("\""+""+"\",");
            bw.write("\""+""+"\",");
            bw.write("\""+"                                                   "+BTrek.getRBString("TotalValue")+":"+"\",");
            bw.write("\""+StrSUMSAM+"\",");
            bw.write("\""+StrSUMOP+"\",");
            bw.write("\""+""+"\",");
            bw.write("\""+StrSUMMACHINE+"\"");
            JOptionPane.showMessageDialog(null,"Exported file to "+logExportDirName, BTrek.getRBString("Message"), 1); 
            bw.flush();
            bw.close();
        } catch (Exception ex){
           JOptionPane.showMessageDialog(null,"Please fill in "+BTrek.getRBString("PPProdQty")
                   +" or "+BTrek.getRBString("PPProdTarget"), BTrek.getRBString("Message"), 1); 
            System.out.println(ex);
        }
   }
    
    private void clearForm(){
        refreshField();
        designCodeCB.setSelectedIndex(-1);
        ProdQtyTxt.setText("");
        StationTxt.setText("");
        TargetTxt.setText("");
        ProdEstTxt.setText("");
        MODateDC.clearSelection();
        refreshAllCombo();
        DisplayProdDetails();
    }
    /*******************************************
     * refresh ComboBox
     *******************************************/
    public void refreshDesignCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            resultVec = BTrek.getMasterDB().preQueryToVector(psDesignCodeQuery);
            resultModel = new DefaultComboBoxModel(resultVec);
            designCodeCB.setModel(resultModel);
            designCodeCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public void refreshCustomerCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh Customer CB
            resultVec = BTrek.getMasterDB().preQueryToVector(psCusQuery);
            resultModel = new DefaultComboBoxModel(resultVec);
            customerCB.setModel(resultModel);
            customerCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public void refreshAllCombo(){
        MODateDC.clearSelection();
        refreshDesignCB();
    }
    
    private void refreshField(){
        MOTxt.setText("");
        designDescTxt.setText("");
        ProdQtyTxt.setText("");
        StationTxt.setText("");
        TargetTxt.setText("");
        ProdEstTxt.setText("");
    }
    
    public void refreshSize(){
        String sizeValue = ((Vector)MOSizeDataVec.elementAt(0)).elementAt(1).toString();
        sizeValue = sizeValue.trim();
        if(MOSizeDataVec.size() == 1 && sizeValue.equals("")){
            numSizeTxt.setText("0");
        } else{
            numSizeTxt.setText(Integer.toString(MOSizeDataVec.size()));
        }
    }
  
    public class MyKeyListener extends KeyAdapter{
        public void keyPressed(KeyEvent ke){
            int key = ke.getKeyCode();
     if (key == KeyEvent.VK_ENTER) {
            ProdViewButton.doClick();
       }
     }
    }
   
    public String ProdPlannerInfo(){
		return BTrek.getRBString("Date")+": "+FormatcurDate+"    "+
		BTrek.getRBString("SubMDesign")+": "+designCodeCB.getEditor().getItem().toString() +"    "+
                "\n"+ BTrek.getRBString("PPWorkHour")+": "+WorkingHrTxt.getText() +"    "+
                BTrek.getRBString("MODesignDesc")+": "+designDescTxt.getText();
    }
    
    public String ProdPlannerInfo2(){
                return BTrek.getRBString("PPProdQty")+": "+ProdQtyTxt.getText() +"    "+
                BTrek.getRBString("MOCustomer")+": "+customerTxt.getText() +"    "+        
                "\n"+ BTrek.getRBString("PPProdTarget")+": "+TargetTxt.getText() +"    "+
                BTrek.getRBString("PPEstUnit")+": "+StationTxt.getText() +"    "+        
                BTrek.getRBString("PPProdEst")+": "+ProdEstTxt.getText();       
    }
   
    //print table data    
    public Vector getProdPlannerTableData(){
	return DesignSeqVec;
    }
    
    public void closeFrame(){
        BTrek.removeContent(MOPanel);
    }
    
    public void showFrame(){
        //refresh all combo boxes from the database
        refreshAllCombo();
        refreshField();
        //reset to default values and refresh tables
        DisplayProdDetails();
    }
    
    public void setDesignInfo(String DesignCode){
        designCodeCB.setSelectedItem(DesignCode);
    }
}
