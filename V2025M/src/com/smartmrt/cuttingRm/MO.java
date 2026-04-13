// $Id: MO.java,v 1.5 2006/01/19 00:56:04 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 11, 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software
 *********************************************************/
package com.smartmrt.cuttingRm;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import javax.swing.text.JTextComponent;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import static com.smartmrt.cuttingRm.EditMO.pssetid;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MO extends JPanel
        implements ActionListener, TableModelListener {
    // ----------- global variables --------
    JPanel MOPanel;
    SimpleInternalFrame MOFrame;
    
    JTextField MOTxt, POTxt,salesorderTxt;
    JTextField designDescTxt, customerTxt;
    JTextField MORemarkTxt;
    DateChooser MODateDC, shipDateDC;
    JButton designSearchButton;
    JComboBox ConstrCB,blendCB,loomCB,finishedCB,jacquardCB;	
    JSearchableComboBox customerCB, designCodeCB, shipDestCB, shipModeCB;
    
    JTextField numMatTxt, numSizeTxt;
    JButton numMatButton;
    JButton numSubPartButton;
    JButton numSizeButton;
    
    JTable orderTable_subpart;
    JTable orderTable_color;
    JTable orderTable_size;
    JPanel orderTable_subpart_pane;
    JPanel orderTable_color_pane;
    JPanel orderTable_size_pane;
    JPanel orderTablePane;
    
    JButton clearFormButton, addRowButton, removeRowButton;
    JButton refreshColorButton, saveButton, closeButton;
    
    ToolBarButton exitIconButton;
    
    JComboBox colorCB;
    
    static int tableWidth = 400;
    static int tableHeight = 50;
    
    static String DEFAULTSTRING = BTrek.getRBString("MODefault");
    
    
    // ----- tmp database variables -------
    // Note: they are double vectors (following the JTable rowData format)
    MOMaterial newMM = null;
    Vector MOMatDataVec = new Vector();
    Vector MOSizeDataVec = new Vector();
    
    MOSubPart newMSub = null;
    Vector MOSubPartDataVec = new Vector();
    
    MOSize newMS = null;
    Vector MOColorOrderQttyVec = new Vector(); //note that these 2 vector must
    Vector MOSizeOrderQttyVec = new Vector(); //have the same number of row entries
    
    // --------- database query ---------------
    static String colorCBQuery = "SELECT COLORDESC From color_db ORDER BY Color";
    static String customerCBQuery = "SELECT CUSTOMER FROM MO ORDER BY CUSTOMER";
    static String shipDestCBQuery = "SELECT Destiny FROM SHIPPINGMODE where Destiny!='' ORDER BY Destiny";
    static String shipModeCBQuery = "SELECT MODE FROM SHIPPINGMODE where Mode!='' ORDER BY Mode";
    static String designCodeCBQuery = "SELECT DESIGNCODE FROM DESIGN ORDER BY DESIGNCODE";
    static String designInfoQuery = "SELECT DESIGNNAME, CUSTOMER FROM DESIGN WHERE DESIGNCODE=?";
//  static String selMoBkprod = "SELECT COUNT(MONO) AS COUNTING FROM BKPRODUCTION WHERE MONO = ? ";
    static String selMoBkprod = "SELECT COUNT(MONO) AS COUNTING FROM PRODUCTION WHERE MONO = ? ";
    static String  setid = "SELECT SETID FROM SETDB WHERE DESCRIPTION=?";
    static String  setsize = "SELECT SETSIZE FROM SETSIZEDB WHERE DESCRIPTION=?";
    static String  art_size = "SELECT SIZES FROM SIZE_DB WHERE SIZEDESC=?";
    static String  article = "SELECT DESIGNCODE FROM DESIGN WHERE DESIGNNAME=?";
    static String  dsn = "SELECT DSNNAMEID FROM DSNNAMEDB WHERE DESCRIPTION=?";
    
    String ConstructionDB = "SELECT CONSTRUCTIONID,Description FROM CONSTRUCTIONDB ORDER BY CONSTRUCTIONID ";
    String blenddb ="SELECT Description FROM BLENDDB ORDER BY BLENDID";
    String loomdb="SELECT LOOMID,Description FROM LOOMDB ORDER BY LOOMID";
    String Jaquarddb="SELECT JaquardID ,Description  FROM JaquardDB ORDER BY JaquardID";
    String finishwidthdb="SELECT FinishWidthID,Description FROM FinishWidthDB ORDER BY FinishWidthID";
    
    static PreparedStatement psColorQuery;
    static PreparedStatement psCusQuery;
    static PreparedStatement psShipDestQuery;
    static PreparedStatement psShipModeQuery;
    static PreparedStatement psDesignCodeQuery;
    static PreparedStatement psDesignInfoQuery;
    static PreparedStatement psSelMoBkprod,pssetid,pssetsize,psart_size,psarticle,psblend,psdsn;
    static PreparedStatement psConstructionDB;
    static PreparedStatement psblenddb;
    static PreparedStatement psloomdb;
    static PreparedStatement psJaquarddb;
    static PreparedStatement psfinishwidthdb; 
    
    //query to insert MO information in database
    static String MOInsQuery = "INSERT INTO mo "+
            "(MONo, MODate, DesignNo, DesignDesc, ShipmentDate, ShippingDest,"+
            "PONo, Customer, ShippingMode, MORemark, GlobalExtraCut, PercentCut, Status,prodline,SALESORDER) VALUES "+
            "(?,?,?,?,?,?,?,?,?,?,'Y',0,'NEW',?,?)";
    /*static String MOMatInsQuery = "INSERT INTO momaterialpart "+
            "(MONo, MPartNo, Description, prodline) VALUES "+
            "(?,?,?,?)";
    static String MOSubPartInsQuery = "INSERT INTO momaterialsubpart "+
            "(MONo, MPartNo, MSubPart, Description, prodline) VALUES "+
            "(?,?,?,?,?)";
    static String MOSizeInsQuery = "INSERT INTO mosize "+
            "(MONo, SeqNo, Sizes, prodline) VALUES "+
            "(?,?,?,?)";
    static String MOColorInsQuery = "INSERT INTO mocolor "+
            "(MONo, SeqNo, DesignColor, prodline) VALUES "+
            "(?,?,?,?)";*/
   /* static String MOMatColorInsQuery = "INSERT INTO momaterialcolor "+
            "(MONo, DesignColor, MPartNo, MaterialColor, prodline) VALUES "+
            "(?,?,?,?,?)";*/
    static String MOQttyInsQuery = "INSERT INTO moquantity "+
            "(MONo, DesignColor, Sizes, SEQNO, OrderQtty, prodline,SETID,SETSIZE,ARTICLESIZE,ARTICLEID,PROCESS,DESIGNID,BLEND,CONSTRUCTION,JACQUARD,LOOM,FINISHW) VALUES "+
            "(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
    
    static String shipDestInsQuery = "INSERT INTO SHIPPINGMODE (Destiny, prodline) VALUES (?,?)";
    static String shipModeInsQuery = "INSERT INTO SHIPPINGMODE (Mode, prodline) VALUES (?,?)";
    static String color = "SELECT COLOR FROM COLOR_DB WHERE COLORDESC=?";
    static PreparedStatement psMOInsQuery;
    /*static PreparedStatement psMOMatInsQuery;
    static PreparedStatement psMOSubPartInsQuery;
    static PreparedStatement psMOSizeInsQuery;
    static PreparedStatement psMOColorInsQuery;
    static PreparedStatement psMOMatColorInsQuery;*/
    static PreparedStatement psMOQttyInsQuery;
    
    static PreparedStatement psShipDestInsQuery;
    static PreparedStatement psShipModeInsQuery,pscolor;
    
    public MO(){
        super(new BorderLayout());
        
        initPreparedStatement();
        setMOMatDataToDefault();
        setMOSubPartDataToDefault();
        setMOSizeDataToDefault();
        
        MOPanel = this;
        createContent();
    }
    
    private void setMOMatDataToDefault(){
        MOMatDataVec.clear();
        MOColorOrderQttyVec.clear();
        
        Vector defaultEntry = new Vector();
        defaultEntry.add(new Integer(1));
        defaultEntry.add(BTrek.getRBString("MODefault"));
        MOMatDataVec.add(defaultEntry);
        
        Vector defaultColorData1 = new Vector();
        defaultColorData1.add("");
        Vector defaultColorData2 = new Vector();
        defaultColorData2.add(BTrek.getRBString("MOTotalSize"));
        
        MOColorOrderQttyVec.add(defaultColorData1);
        MOColorOrderQttyVec.add(defaultColorData2);
    }
    
    private void setMOSubPartDataToDefault(){
        MOSubPartDataVec.clear();
        
        Vector defaultEntry = new Vector();
        defaultEntry.add(BTrek.getRBString("MODefault"));
        MOSubPartDataVec.add(defaultEntry);
    }
    
    private void setMOSizeDataToDefault(){
        MOSizeDataVec.clear();
        MOSizeOrderQttyVec.clear();
        
        Vector defaultEntry = new Vector();
        defaultEntry.add(new Integer(1));
        defaultEntry.add("");
		 defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        defaultEntry.add("");
        
        MOSizeDataVec.add(defaultEntry);
        
        Vector defaultSizeData1 = new Vector();
        defaultSizeData1.add(""); //empty size (no Entry)
        defaultSizeData1.add(""); //empty total qty
        Vector defaultSizeData2 = new Vector();
        defaultSizeData2.add(""); //empty size (no Entry)
        defaultSizeData2.add(""); //empty total qty
        
        MOSizeOrderQttyVec.add(defaultSizeData1);
        MOSizeOrderQttyVec.add(defaultSizeData2);
    }
    
    private void initPreparedStatement(){
        //execute the prestatement
        try{//BTrek.getDB().getPreStat change to BTrek.getMasterDB().getPreStat
            psColorQuery = BTrek.getMasterDB().getPreStat(colorCBQuery);
            psCusQuery = BTrek.getMasterDB().getPreStat(customerCBQuery);
            psShipDestQuery = BTrek.getMasterDB().getPreStat(shipDestCBQuery);
            psShipModeQuery = BTrek.getMasterDB().getPreStat(shipModeCBQuery);
            psDesignCodeQuery = BTrek.getMasterDB().getPreStat(designCodeCBQuery);
            psDesignInfoQuery = BTrek.getMasterDB().getPreStat(designInfoQuery);
            
            //insert
            psMOInsQuery = BTrek.getMasterDB().getPreStat(MOInsQuery);
          /*  psMOMatInsQuery = BTrek.getMasterDB().getPreStat(MOMatInsQuery);
            psMOSubPartInsQuery = BTrek.getMasterDB().getPreStat(MOSubPartInsQuery);
            psMOSizeInsQuery = BTrek.getMasterDB().getPreStat(MOSizeInsQuery);
            psMOColorInsQuery = BTrek.getMasterDB().getPreStat(MOColorInsQuery);
            psMOMatColorInsQuery = BTrek.getMasterDB().getPreStat(MOMatColorInsQuery);*/
            psMOQttyInsQuery = BTrek.getMasterDB().getPreStat(MOQttyInsQuery);
            
            psShipDestInsQuery = BTrek.getMasterDB().getPreStat(shipDestInsQuery);
            psShipModeInsQuery = BTrek.getMasterDB().getPreStat(shipModeInsQuery);
            psSelMoBkprod = BTrek.getMasterDB().getPreStat(selMoBkprod);
            pssetid = BTrek.getMasterDB().getPreStat(setid);	
            pssetsize = BTrek.getMasterDB().getPreStat(setsize);	
            psart_size = BTrek.getMasterDB().getPreStat(art_size);	
            psarticle= BTrek.getMasterDB().getPreStat(article);
            psdsn= BTrek.getMasterDB().getPreStat(dsn);
            pscolor= BTrek.getMasterDB().getPreStat(color);
            psConstructionDB = BTrek.getMasterDB().getPreStat(ConstructionDB);
            psblenddb = BTrek.getMasterDB().getPreStat(blenddb);
            psloomdb = BTrek.getMasterDB().getPreStat(loomdb);
            psJaquarddb = BTrek.getMasterDB().getPreStat(Jaquarddb);
            psfinishwidthdb = BTrek.getMasterDB().getPreStat(finishwidthdb);	
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void createContent(){
        
        MOFrame = new SimpleInternalFrame(BTrek.getRBString("MONewMOTitle"));
        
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
        colorCB = new JComboBox();
        colorCB.setEditable(false);
        
        //intialize the variables
        
        MOTxt = new JTextField();
//        MOTxt.setInputVerifier(SMCUtility.alphaNumVerifier);
        MOTxt.setDocument(new JTextFieldLimit(20)); //change to limit 20characters only
        
        customerCB = new JSearchableComboBox();
        customerCB.setEditable(true);
        
        customerTxt = new JTextField();
        customerTxt.setEditable(false);
        
        POTxt = new JTextField();
        POTxt.setDocument(new JTextFieldLimit(50));
        salesorderTxt = new JTextField();
        salesorderTxt.setDocument(new JTextFieldLimit(50));
        designCodeCB = new JSearchableComboBox();
        designCodeCB.addActionListener(this);
        
        designDescTxt = new JTextField();
        shipDestCB = new JSearchableComboBox();
        MORemarkTxt = new JTextField();
        MORemarkTxt.setDocument(new JTextFieldLimit(100));
        designCodeCB.setEditable(true);
        designDescTxt.setEditable(false);
        shipDestCB.setEditable(true);
        
        MODateDC = new DateChooser();
        shipDateDC = new DateChooser();
        
        shipModeCB = new JSearchableComboBox();
        shipModeCB.setEditable(true);
        
        blendCB = new JComboBox();
        blendCB.setEditable(true);
        
        designSearchButton = new JButton(BTrek.getRBString("ViewButton"));
        designSearchButton.addActionListener(this);
        
        numMatTxt = new JTextField();
        numSizeTxt = new JTextField();
        numMatTxt.setEditable(false);
        numSizeTxt.setEditable(false);
        numMatButton = new JButton(BTrek.getRBString("MOSetMatPartButton"));
        numMatButton.addActionListener(this);
        numSubPartButton = new JButton(BTrek.getRBString("MOSetSubPartButton"));
        numSubPartButton.addActionListener(this);
        numSizeButton = new JButton(BTrek.getRBString("MOSetSizeButton"));
        numSizeButton.addActionListener(this);
        
        //Validation for restricting user from entering comma
        SMCUtility.CheckTextFieldForComma(MOTxt);
        SMCUtility.CheckTextFieldForComma(POTxt);
        SMCUtility.CheckTextFieldForComma(MORemarkTxt);
        
        refreshColorButton = new JButton(BTrek.getRBString("MORfColorButton"));
        refreshColorButton.addActionListener(this);
        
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
        
        String saveIconPath = BTrek.getIconPath()+"16x16/save.png";
        ImageIcon saveIcon = new ImageIcon(saveIconPath);
        saveButton = new JButton(BTrek.getRBString("SaveButton"),saveIcon);
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        saveButton.addActionListener(this);
        closeButton.addActionListener(this);
        
        orderTable_subpart = new JTable();
        createMOSubPartTable();
        
        JScrollPane orderTableSubPartSclPane = new JScrollPane(orderTable_subpart);
        
        //find table height include the border size 4
        int subpartTableHeight = orderTable_subpart.getRowHeight(0)*2 +
                (int)orderTable_subpart.getTableHeader().getPreferredSize().getHeight() + 4;
        
        //System.out.println("Height: "+subpartTableHeight+"<="+orderTable_subpart.getRowHeight(0));
        orderTableSubPartSclPane.setPreferredSize(new Dimension(tableWidth,subpartTableHeight));
        orderTableSubPartSclPane.setMinimumSize(new Dimension(tableWidth,subpartTableHeight));
        
        orderTable_color_pane = new JPanel(new BorderLayout());
        createMOColorTable();
        
        orderTable_size_pane = new JPanel(new BorderLayout());
        createMOSizeTable();
        
        orderTablePane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0,0));
        orderTablePane.add(orderTable_color_pane);
        orderTablePane.add(orderTable_size_pane);
        
        JScrollPane orderTableSclPane = new JScrollPane(orderTablePane);
        orderTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        orderTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        orderTableSclPane.setBorder(new BevelBorder(BevelBorder.LOWERED));
        
        // --------------------- creating forms ------------------------------//
        
        // ------------ creating MO form ----------------
        FormLayout MOForm = new FormLayout("R:60dlu, 4dlu, F:80dlu, 10dlu, R:P, 4dlu, F:80dlu",
                "P");
        PanelBuilder MOFormBuilder = new PanelBuilder(MOForm);
        CellConstraints cc = new CellConstraints();
        
        MOFormBuilder.addLabel(BTrek.getRBString("MONoL")+"*", cc.xy(1,1));
        MOFormBuilder.add(MOTxt, cc.xy(3,1));
        MOFormBuilder.addLabel(BTrek.getRBString("Date")+"*", cc.xy(5,1));
        MOFormBuilder.add(MODateDC, cc.xy(7,1));
        
        // ------------- creating MO Detail Form -------------
        FormLayout MODetailForm = new FormLayout(
                // 3 column info
                "R:60dlu, 4dlu, F:80dlu, 4dlu, P, 10dlu, R:P, 4dlu, F:100dlu, 10dlu, R:P, 4dlu, F:80dlu",
                "P, 1dlu, P, 1dlu, P, 1dlu, P"  //4 row
                );
        
        PanelBuilder MODetailFormBuilder = new PanelBuilder(MODetailForm);
        
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOCustomer"), cc.xy(1,3));
        MODetailFormBuilder.add(customerTxt, cc.xywh(3,3,3,1));
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOPO"), cc.xy(7,3));
        MODetailFormBuilder.add(POTxt, cc.xy(9,3));
        
       MODetailFormBuilder.addLabel("SalesOrder", cc.xy(1,5));
        MODetailFormBuilder.add(salesorderTxt, cc.xywh(3,5,3,1));
        //MODetailFormBuilder.add(designSearchButton, cc.xy(5,1));
        //MODetailFormBuilder.addLabel(BTrek.getRBString("MODesignDesc"), cc.xy(7,1));
        //MODetailFormBuilder.add(designDescTxt, cc.xywh(9,1,5,1));
        
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipDate")+"*", cc.xy(1,1));
        MODetailFormBuilder.add(shipDateDC, cc.xy(3,1));
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipDest")+"*", cc.xy(7,1));
        MODetailFormBuilder.add(shipDestCB, cc.xy(9,1));
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipMode"), cc.xy(11,1));
        MODetailFormBuilder.add(shipModeCB, cc.xy(13,1));
        //MODetailFormBuilder.addLabel("Blend", cc.xy(11,3));
        //MODetailFormBuilder.add(blendCB, cc.xy(13,3));
        
        
        
        MODetailFormBuilder.addLabel(BTrek.getRBString("Remark"), cc.xy(7,5));
        MODetailFormBuilder.add(MORemarkTxt, cc.xy(9,5));
        
        
        // --------------- creating Material and Size form -----------
        FormLayout MaterialSizeForm = new FormLayout(
                "R:80dlu, 4dlu, 40dlu, 4dlu, P, 4dlu, P, 30dlu, "+
                "R:P, 4dlu, 40dlu, 4dlu, P",
                "P, 1dlu, P,P"
                );
        
        PanelBuilder MaterialSizeBuilder = new PanelBuilder(MaterialSizeForm);
        /*MaterialSizeBuilder.addLabel(BTrek.getRBString("MONumMatPart")+"*", cc.xy(1,1));
        MaterialSizeBuilder.add(numMatTxt, cc.xy(3,1));
        MaterialSizeBuilder.add(numMatButton, cc.xy(5,1));
        MaterialSizeBuilder.add(numSubPartButton, cc.xy(7,1));*/
        
        MaterialSizeBuilder.addLabel(BTrek.getRBString("MONumSize")+"*", cc.xy(9,1));
        MaterialSizeBuilder.add(numSizeTxt, cc.xy(11,1));
        MaterialSizeBuilder.add(numSizeButton, cc.xy(13,1));
        
        // --------------- creating SubPart Table ---------------------
        FormLayout SubPartForm = new FormLayout("R:80dlu, 4dlu, F:P:G", "P,P");
        PanelBuilder SubPartBuilder = new PanelBuilder(SubPartForm);
        //SubPartBuilder.addLabel(BTrek.getRBString("MONumSubPart")+"*", cc.xy(1,1));
        //SubPartBuilder.add(orderTableSubPartSclPane, cc.xy(3,1));
        
        // ----------- build right align button bar ---------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(refreshColorButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(clearFormButton);
        buttonBuilder.addGlue();
        buttonBuilder.addFixedNarrow(addRowButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixedNarrow(removeRowButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(saveButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        
        JPanel buttonBar = buttonBuilder.getPanel();
        
        // ------------- create overall form layout ---------------------
        FormLayout overallForm = new FormLayout("F:P:G",
                //MOForm, Separator, MODetail, Separator, MatSizeForm, SubPartTable
                //Separator, Table, Button//
                "P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu,"+
                "P, 0dlu, F:P:G, 3dlu, P");
        
        PanelBuilder overallBuilder = new PanelBuilder(overallForm);
        //overallBuilder.setDefaultDialogBorder();
        overallBuilder.add(MOFormBuilder.getPanel(), cc.xy(1,1));
        overallBuilder.addSeparator(BTrek.getRBString("MODetails"), cc.xy(1,3));
        overallBuilder.add(MODetailFormBuilder.getPanel(), cc.xy(1,5));
        overallBuilder.addSeparator(BTrek.getRBString("MOMatSize"), cc.xy(1,7));
        overallBuilder.add(MaterialSizeBuilder.getPanel(), cc.xy(1,9));
        overallBuilder.add(SubPartBuilder.getPanel(), cc.xy(1,11));
        overallBuilder.addSeparator(BTrek.getRBString("MOOrderQty"), cc.xy(1,13));
        overallBuilder.add(orderTableSclPane, cc.xy(1,15));
        overallBuilder.add(buttonBar, cc.xy(1,17));
        overallBuilder.getPanel().setBorder(new EmptyBorder(8,10,8,10));
        return overallBuilder.getPanel();
    }
    
    private void createMOSubPartTable(){
        Vector columnName = new Vector();
        Vector dataRow = new Vector();
        
        String materialValue;
        //get columnName
        for(int i=0; i < MOMatDataVec.size(); i++){
            materialValue = ((Vector)MOMatDataVec.elementAt(i)).elementAt(1).toString();
            materialValue = materialValue.trim();
            columnName.add(materialValue);
        }
        
        //get the dataRow
        Vector numSubPartRow = new Vector();
        int numSubPart;
        for(int i=0; i < MOSubPartDataVec.size(); i++){
            numSubPart = ((Vector)MOSubPartDataVec.elementAt(i)).size();
            numSubPartRow.add(new Integer(numSubPart));
        }
        dataRow.add(numSubPartRow);
        
        //double checking
        if(numSubPartRow.size() != columnName.size()){
            JOptionPane.showMessageDialog(null,"MO: Error creating SubPart Table\nColName: "+columnName+
                    "\nRow: "+numSubPartRow, BTrek.getRBString("Message"), 1);
            return;
        } else{
            orderTable_subpart.setModel(new MyTableModel(dataRow, columnName));
            orderTable_subpart.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            orderTable_subpart.getTableHeader().setReorderingAllowed(false);
            orderTable_subpart.setEnabled(false);
        }
    }
    
    
    //creating color table after
    private void createMOColorTable(){
        // create new Vector
        Vector MOColorColVec = new Vector();
        
        String materialValue = ((Vector)MOMatDataVec.elementAt(0)).elementAt(1).toString();
        materialValue = materialValue.trim();
        
        if(MOMatDataVec.size() != 1 || (!materialValue.equals(DEFAULTSTRING))){
            //if the vector is size is not one or is not equals to Default
            for(int i=0; i < MOMatDataVec.size(); i++){
                materialValue = ((Vector)MOMatDataVec.elementAt(i)).elementAt(1).toString();
                materialValue = materialValue.trim();
                MOColorColVec.add(materialValue);
            }
        }
        
        MOColorColVec.add(BTrek.getRBString("TDsnColor"));
        //MOColorColVec.add("Color"); //if want to change 
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns
        
        if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() < MOColorColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOColorColVec.size() -
                    ((Vector)MOColorOrderQttyVec.elementAt(0)).size();
            
            Vector rowVec = null;
            
            //increase column for all row
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColIncrease; j++){
                        //add at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.add(0,"");
                    }
                } else{
                    for(int j = 0; j < numColIncrease; j++){
                        rowVec.add(((Vector)MOColorOrderQttyVec.elementAt(i)).size()-1,"");
                    }
                }
            }
            
        } else{
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOColorOrderQttyVec.elementAt(0)).size() -
                    MOColorColVec.size();
            
            Vector rowVec = null;
            
            //decrease column for all rows
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColDecrease; j++){
                        //remove at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.removeElementAt(0);
                    }
                } else{
                    for(int j = 0; j < numColDecrease; j++){
                        rowVec.removeElementAt(rowVec.size()-2);
                    }
                }
            }
        }
        
        MyTableModel colorTM = new MyTableModel(MOColorOrderQttyVec, MOColorColVec, true);
        colorTM.setEditableRowInterval(MOColorOrderQttyVec.size()-1, MOColorOrderQttyVec.size()-1, false);
        colorTM.addTableModelListener(this);
        
        orderTable_color = new JTable(colorTM){
            protected JTableHeader createDefaultTableHeader(){
                return new GroupableTableHeader(columnModel);
            }
        };
        
        orderTable_color.setDefaultRenderer(Object.class, new ColorTableCellRenderer());
        orderTable_color.setDefaultEditor(Object.class, new DefaultCellEditor(colorCB));
        orderTable_color.setRowSelectionAllowed(true);
        orderTable_color.setColumnSelectionAllowed(true);
        orderTable_color.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        //adjust the column width
        TableColumn column = null;
        for(int i=0; i < orderTable_color.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = orderTable_color.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        
        TableColumnModel color_cm = orderTable_color.getColumnModel();
        ColumnGroup colorGrp = new ColumnGroup(BTrek.getRBString("CSDBColor"));
        
        for(int i=0; i < MOColorColVec.size(); i++)
        {
            colorGrp.add(color_cm.getColumn(i));
        }
        GroupableTableHeader header = (GroupableTableHeader)orderTable_color.getTableHeader();
        header.addColumnGroup(colorGrp);
        
        orderTable_color_pane.removeAll();
        orderTable_color_pane.add(orderTable_color.getTableHeader(), BorderLayout.NORTH);
        orderTable_color_pane.add(orderTable_color, BorderLayout.CENTER);
        orderTable_color_pane.updateUI();
    }
    
    private void createMOSizeTable(){
        // create new Vector
        Vector MOSizeColVec = new Vector();
        String setidd="";
        String setsizee="";
        String art_sizee="";
        String articlee="";
        String dsnn="";
        String sizeValue = ((Vector)MOSizeDataVec.elementAt(0)).elementAt(1).toString();
        sizeValue = sizeValue.trim();
        
        if(MOSizeDataVec.size() != 1 || (!sizeValue.equals(""))){
            
            //String setid = ((Vector)MOSizeDataVec.elementAt(0)).elementAt(1).toString(); //original
            //String setsize = ((Vector)MOSizeDataVec.elementAt(0)).elementAt(2).toString(); //original
            //String art_size =((Vector)MOSizeDataVec.elementAt(0)).elementAt(3).toString(); //original
            //String article =  ((Vector)MOSizeDataVec.elementAt(0)).elementAt(4).toString(); //original
            //String dsn =  ((Vector)MOSizeDataVec.elementAt(0)).elementAt(6).toString(); //original
            //if the vector is size is not one or is not equals to emptyString
            for(int i=0; i < MOSizeDataVec.size(); i++){
                String setid = ((Vector)MOSizeDataVec.elementAt(i)).elementAt(1).toString(); //added by fiza 151121
                String setsize = ((Vector)MOSizeDataVec.elementAt(i)).elementAt(2).toString(); //added by fiza 151121
                String art_size =((Vector)MOSizeDataVec.elementAt(i)).elementAt(3).toString(); //added by fiza 151121
                String article =  ((Vector)MOSizeDataVec.elementAt(i)).elementAt(4).toString(); //added by fiza 151121
                String dsn =  ((Vector)MOSizeDataVec.elementAt(i)).elementAt(6).toString(); //added by fiza 151121
                
                try {
                    // String Setid = "select Description from SETDB where SETID  = '"+SETIDD+"';";
                    
                    pssetid.setString(1, setid);
                    try (ResultSet loginstatus = pssetid.executeQuery()) {
                        while(loginstatus.next()){
                            setidd=loginstatus.getString("SETID");
                            
                        }      }
                    
                    
                    pssetsize.setString(1, setsize);
                    try (ResultSet loginstatus1 = pssetsize.executeQuery()) {
                        while(loginstatus1.next()){
                            setsizee=loginstatus1.getString("SETSIZE");
                            
                        }      }
                    
                    psart_size.setString(1, art_size);
                    try (ResultSet loginstatus2 = psart_size.executeQuery()) {
                        while(loginstatus2.next()){
                            art_sizee=loginstatus2.getString("SIZES");
                            
                        }      }
                    psarticle.setString(1, article);
                    try (ResultSet loginstatus3 = psarticle.executeQuery()) {
                        while(loginstatus3.next()){
                            articlee=loginstatus3.getString("DESIGNCODE");
                            
                        }      }
                    
                    psdsn.setString(1, dsn);
                    try (ResultSet loginstatus4 = psdsn.executeQuery()) {
                        while(loginstatus4.next()){
                            dsnn=loginstatus4.getString("DSNNAMEID");
                            
                        }      }
             
                    sizeValue = (setidd)+(setsizee)+(art_sizee)+(articlee)+(dsnn);
                    
                    sizeValue = sizeValue.trim();
                    MOSizeColVec.add(sizeValue);
                } catch (SQLException ex) {
                    Logger.getLogger(MO.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        } else{
            MOSizeColVec.add(BTrek.getRBString("NoEntry"));
        }
        
        MOSizeColVec.add(BTrek.getRBString("MOTotalColor"));
        
        //System.out.println(MOSizeColVec);
        
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns
        
        if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() < MOSizeColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOSizeColVec.size() -
                    ((Vector)MOSizeOrderQttyVec.elementAt(0)).size();
            
            Vector rowVec = null;
            
            //increase column for all row
            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                for(int j = 0; j < numColIncrease; j++){
                    rowVec.add(rowVec.size()-1,""); //add before the total column
                }
            }
            
        } else{
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOSizeOrderQttyVec.elementAt(0)).size() -
                    MOSizeColVec.size();
            
            Vector rowVec = null;
            
            //decrease column for all rows
            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                for(int j = 0; j < numColDecrease; j++){
                    rowVec.removeElementAt(rowVec.size()-2); //remove column before total column
                }
            }
        }
        
        MyTableModel sizeTM = new MyTableModel(MOSizeOrderQttyVec, MOSizeColVec, true);
        sizeTM.setEditableColumnInterval(MOSizeColVec.size()-1, MOSizeColVec.size()-1, false);
        sizeTM.setEditableRowInterval(MOSizeOrderQttyVec.size()-1, MOSizeOrderQttyVec.size()-1, false);
        
        sizeTM.addTableModelListener(this);
        
        orderTable_size = new JTable(sizeTM){
            protected JTableHeader createDefaultTableHeader(){
                return new GroupableTableHeader(columnModel);
            }
            //  Place cell in edit mode when it 'gains focus'
            
            public void changeSelection(final int row, final int column, boolean toggle, boolean extend){
                super.changeSelection(row, column, toggle, extend);
                if (editCellAt(row, column))
                    getEditorComponent().requestFocusInWindow();
            }
            //  Select the text when the cell starts editing
            public boolean editCellAt(int row, int column, EventObject e){
                boolean result = super.editCellAt(row, column, e);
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
        
        orderTable_size.setDefaultRenderer(Object.class, new SizeTableCellRenderer());
        orderTable_size.setRowSelectionAllowed(true);
        orderTable_size.setColumnSelectionAllowed(true);
        orderTable_size.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        TableColumnModel size_cm = orderTable_size.getColumnModel();
        ColumnGroup sizeGrp = new ColumnGroup(BTrek.getRBString("CSDBSize"));
        for(int i=0; i < MOSizeColVec.size()-1; i++){
            sizeGrp.add(size_cm.getColumn(i));
        }
		//TableColumn column = null;
      //  for(int i=0; i < orderTable_size.getColumnCount(); i++){
      //      //System.out.println("inside if statement");
      //      column = orderTable_size.getColumnModel().getColumn(i);
     //       column.setPreferredWidth(150);
     //   }						  
        
        TableColumn lastColumn = size_cm.getColumn(orderTable_size.getColumnCount()-1);
        lastColumn.setCellRenderer(new SizeTableCellRenderer());
        
        GroupableTableHeader header = (GroupableTableHeader)orderTable_size.getTableHeader();
        header.addColumnGroup(sizeGrp);
        
        orderTable_size_pane.removeAll();
        orderTable_size_pane.add(orderTable_size.getTableHeader(), BorderLayout.NORTH);
        orderTable_size_pane.add(orderTable_size, BorderLayout.CENTER);
        orderTable_size_pane.updateUI();
        
        //System.out.println("done with creating orderTable for size");
    }
    
    
    /********************************************
     * ActionListenter
     *
     ********************************************/
    
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        
        //unselect the entire orderTable_color before execute other action
        //else it may cause null pointer exception if one field is still in selection
        if(source != orderTable_color){
            DefaultCellEditor cellEditor = (DefaultCellEditor)orderTable_color.getCellEditor();
            
            if(cellEditor != null)
                cellEditor.cancelCellEditing();
        }
        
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
                //System.out.println("designCodeCB action taken");
                Object selectedItem = designCodeCB.getSelectedItem();
                
                if(selectedItem == null){
                    //System.out.println("clearing values");
                    designCodeCB.getEditor().setItem("");
                    designDescTxt.setText("");
                    customerTxt.setText("");
                    return; //quit the action if the selected item is null
                }
                
                psDesignInfoQuery.setString(1, selectedItem.toString());
                Vector designInfoValue = BTrek.getMasterDB().preQueryToVector(psDesignInfoQuery);
                
                if(designInfoValue != null){
                    //System.out.println(designInfoValue);
                    if(designInfoValue.size() == 1){
                        designDescTxt.setText(((Vector)designInfoValue.elementAt(0)).elementAt(0).toString());
                        customerTxt.setText(((Vector)designInfoValue.elementAt(0)).elementAt(1).toString());
                        return;
                    }
                }
                
                //otherwise clear the value
                //System.out.println("clearing values 2");
                designDescTxt.setText("");
                customerTxt.setText("");
                
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,"from designCodeCB action: "+ex);
            }
        }
        
        else if(source == numMatButton){
            String emptyStr = "";
            if(emptyStr.equals(MOTxt.getText().trim())){
                String message = BTrek.getRBString("MOErrNoMONum");
                JOptionPane.showMessageDialog(null, message, BTrek.getRBString("Message"), 1);
                return;
            }
            
            if(newMM == null){
                newMM = new MOMaterial();
            }
            
            newMM.setData(MOTxt.getText(), MOMatDataVec);
            newMM.setParent(this);
            newMM.showFrame();
        }
        
        else if (source == numSubPartButton){
            String emptyStr = "";
            if(emptyStr.equals(MOTxt.getText().trim())){
                String message = BTrek.getRBString("MOErrNoMONum");
                JOptionPane.showMessageDialog(null, message, BTrek.getRBString("Message"), 1);
                return;
            }
            
            if(newMSub == null){
                newMSub = new MOSubPart();
            }
            newMSub.setData(MOTxt.getText(), MOMatDataVec, MOSubPartDataVec);
            newMSub.setParent(this);
            newMSub.showFrame();
        }
        
        else if (source == numSizeButton){
            String emptyStr = "";
            if(emptyStr.equals(MOTxt.getText().trim())){
                String message = BTrek.getRBString("MOErrNoMONum");
                JOptionPane.showMessageDialog(null, message, BTrek.getRBString("Message"), 1);
                return;
            }
            
            if(newMS == null){
                newMS = new MOSize();
            }
            newMS.setData(MOTxt.getText(), MOSizeDataVec);
            newMS.setParent(this);
            newMS.showFrame();
            //ColorSize newCS = new ColorSize();
        } else if (source == refreshColorButton){
            refreshColorCB();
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
        
        else if (source == addRowButton){
            addRowAction();
        }
        
        else if (source == removeRowButton){
            removeRowAction();
        }
        
        else if (source == saveButton){
            saveAction();
        }
        
    }
    
    public void tableChanged(TableModelEvent e) {
        
        // calculate the total order quantity on orderTable_size
        if(e.getSource() == orderTable_size.getModel()){
            //System.out.println("orderTable_size model called this event");
            int row = e.getFirstRow();
            int column = e.getColumn();
            
            //if the row & column is the last row or column,
            //ignore, to prevent recursive loop.
            if(row == (orderTable_size.getRowCount()-1) ||
                    column == (orderTable_size.getColumnCount()-1)){
                return;
            }
            
            //catch any out of range cell activation in the table model
            if(row < 0 || row >= orderTable_size.getRowCount() ||
                    column < 0 || column >= orderTable_size.getColumnCount()){
                return;
            }
            
            int currentCellValue;
            int totalRowValue = 0;
            int totalColumnValue = 0;
            
            int totalColumn = orderTable_size.getColumnCount();
            int totalRow = orderTable_size.getRowCount();
            
            //first catch if the input is valid
            try{
                String currentStr = orderTable_size.getValueAt(row, column).toString();
                int originStrSize = currentStr.length();
                
                currentStr = currentStr.trim();
                
                //remove any excess space first and quit
                if(originStrSize != currentStr.length()){
                    orderTable_size.setValueAt(currentStr,row, column);
                    return;
                }
                
                if(!currentStr.equals("")){
                    currentCellValue = Integer.parseInt(currentStr);
                }
                
            } catch(NumberFormatException numErr){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrNumFormat"), BTrek.getRBString("Message"), 1);
                orderTable_size.setValueAt("", row, column);
                return;
            }
            
            try{
                
                //recalculate total row value
                String currentCellStr;
                for(int i=0; i < totalColumn-1; i++){
                    currentCellStr = orderTable_size.getValueAt(row, i).toString();
                    currentCellStr = currentCellStr.trim();
                    
                    if(currentCellStr.equals("")){
                        currentCellValue = 0;
                    } else{
                        currentCellValue = Integer.parseInt(currentCellStr);
                    }
                    totalRowValue += currentCellValue;
                }
                
                
                orderTable_size.setValueAt(new Integer(totalRowValue), row, totalColumn-1);
                TableColumn lastColumn = orderTable_size.getColumnModel().getColumn(totalColumn-1);
                lastColumn.setCellRenderer(new SizeTableCellRenderer());
                
                //recalculate total column value
                for(int j=0; j < totalRow-1; j++){
                    currentCellStr = orderTable_size.getValueAt(j, column).toString();
                    currentCellStr = currentCellStr.trim();
                    
                    if(currentCellStr.equals("")){
                        currentCellValue = 0;
                    } else{
                        currentCellValue = Integer.parseInt(currentCellStr);
                    }
                    totalColumnValue += currentCellValue;
                }
                
                
                orderTable_size.setValueAt(new Integer(totalColumnValue), totalRow-1, column);
                TableColumn lastRow = orderTable_size.getColumnModel().getColumn(column);
                lastRow.setCellRenderer(new SizeTableCellRenderer());
                
                int totalQnty = 0;
                //total order quantity
                for(int k=0; k < totalColumn-1; k++){
                    currentCellStr = orderTable_size.getValueAt(totalRow-1, k).toString();
                    currentCellStr = currentCellStr.trim();
                    
                    if(currentCellStr.equals("")){
                        currentCellValue = 0;
                    } else{
                        currentCellValue = Integer.parseInt(currentCellStr);
                    }
                    totalQnty += currentCellValue;
                }
                
                orderTable_size.setValueAt(new Integer(totalQnty),totalRow-1, totalColumn-1);
                
                // //remove any empty spaces in the input
                // 		 currentCellStr = orderTable_size.getValueAt(row, column).toString();
                // 		 currentCellStr = currentCellStr.trim();
                // 		 orderTable_size.setValueAt(currentCellStr,row, column);
                
            } catch(NumberFormatException numErr){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrIntFormat"), BTrek.getRBString("Message"), 1);
            }
            
        }
        
        //check the color chosen is not repeated for the design color
        else if(e.getSource() == orderTable_color.getModel()){
            int row = e.getFirstRow();
            int column = e.getColumn();
            
            //ignore, if the check is not on the design column
            if(column != orderTable_color.getColumnCount()-1){
                return;
            }
            
            int totalRow = orderTable_color.getRowCount();
            int totalColumn = orderTable_color.getColumnCount();
            
            String chosenValue = "";
            String currentValue;
            
            if(orderTable_color.getValueAt(row,column) != null){
                chosenValue = orderTable_color.getValueAt(row,column).toString();
            }
            
            chosenValue = chosenValue.trim();
            
            //ignore check if the entry is empty
            //Also to prevent recursive call, when the chosenValue is set to empty string
            //because of the duplicate entry
            if(chosenValue.equals("")){
                return;
            }
            
            for(int i=0; i < totalRow-1 ; i++){
                if(i!=row){
                    currentValue = orderTable_color.getValueAt(i,totalColumn-1).toString();
                    currentValue = currentValue.trim();
                    
                    //ignore checking with empty fields
                    if(!currentValue.equals("")){
                        if(currentValue.equals(chosenValue)){
                            JOptionPane.showMessageDialog(null,BTrek.getRBString("MOErrColorUsed"), BTrek.getRBString("Message"), 1);
                            //clear the entry
                            orderTable_color.setValueAt("", row, column);
                        }
                    }
                }
            }
            
        }
    }
    
    
    /*******************************************
     * other private methods
     *******************************************/
    
    private void addRowAction(){
        //add a row in the color table
        Vector newColorRow = new Vector();
        for(int i = 0; i < orderTable_color.getColumnCount(); i++){
            newColorRow.add("");
        }
        MyTableModel colorTM = (MyTableModel)orderTable_color.getModel();
        colorTM.addRow(colorTM.getRowCount()-1, newColorRow);
        
        //add a row in the size table
        Vector newSizeRow = new Vector();
        for(int j = 0; j < orderTable_size.getColumnCount(); j++){
            newSizeRow.add("");
        }
        MyTableModel sizeTM = (MyTableModel)orderTable_size.getModel();
        sizeTM.addRow(sizeTM.getRowCount()-1, newSizeRow);
        
    }
    
    private void removeRowAction(){
        //remove a row in the color and size table util there is only 2 rows left
        // -- one row for the entry, and other other for total quantity summary
        if(orderTable_color.getRowCount() > 2){
            MyTableModel colorTM = (MyTableModel)orderTable_color.getModel();
            colorTM.removeRow(colorTM.getRowCount()-2);
            
            //remove a row in the size table
            MyTableModel sizeTM = (MyTableModel)orderTable_size.getModel();
            sizeTM.removeRow(sizeTM.getRowCount()-2);
            calTotalOrderQtty();
        }
    }
    
    private void saveAction(){
        
        //check for valid entry before saving
        if(formInputValidation()){
            try{
                //save in the MO table
                //System.out.println("MO form validation: passed!");
                for(int i=0; i < (orderTable_size.getRowCount()-1); i++){//Fiza 220324 - add designno in table MO
                for(int k=0; k < (orderTable_size.getColumnCount()-1); k++){ //Fiza 220324 - add designno in table MO
                    
                    String artidd = "";
                    String artid = ((Vector)MOSizeDataVec.elementAt(k)).elementAt(4).toString();
                    
                    psarticle.setString(1, artid);
                        try (ResultSet loginstatus = psarticle.executeQuery()) {
                        while(loginstatus.next()){
                            artidd=loginstatus.getString("DESIGNCODE");
                            
                        }      }
                        //Fiza 220324 - add designno in table MO
                //save data in MO table
                String MONoValue = MOTxt.getText();
                java.sql.Date MODateValue = new java.sql.Date(MODateDC.getDate().getTime());
                //String designCodeValue = designCodeCB.getEditor().getItem().toString();
                String designCodeValue = artidd; //Fiza 220324 - add designno in table MO
                //String designDescValue = designDescTxt.getText() ;
                String designDescValue = ((Vector)MOSizeDataVec.elementAt(k)).elementAt(4).toString(); //Fiza 220324 - add designno in table MO
                java.sql.Date shipDateValue = new java.sql.Date(shipDateDC.getDate().getTime());
                String shipDestValue = shipDestCB.getEditor().getItem().toString();
                String PONoValue = POTxt.getText();
                String salesorder = salesorderTxt.getText();
                String customerValue = customerTxt.getText();
                String shipModeValue = shipModeCB.getEditor().getItem().toString();
                
                String MORemarkValue = MORemarkTxt.getText();
                
                MONoValue = MONoValue.trim();
                shipDestValue = shipDestValue.trim();
                shipModeValue = shipModeValue.trim();
                PONoValue = PONoValue.trim();
                salesorder = salesorder.trim();
                customerValue = customerValue.trim();
                MORemarkValue = MORemarkValue.trim();
                
                int MoCount = 0;
                psSelMoBkprod.setString(1, MONoValue);
                ResultSet result = psSelMoBkprod.executeQuery();
                while(result.next()){
                    MoCount = Integer.parseInt(result.getString("COUNTING"));
                }result.close();
                if(MoCount>0){ 
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("MOErrMoUsed"), BTrek.getRBString("Message"), 1);
                    return;
                }
                
                psMOInsQuery.setString(1,MONoValue);
                psMOInsQuery.setDate(2,MODateValue);
                //JOptionPane.showMessageDialog(null,"MODateValue " + MODateValue);
                psMOInsQuery.setString(3,designCodeValue);
                psMOInsQuery.setString(4,designDescValue);
                psMOInsQuery.setDate(5,shipDateValue);
                //JOptionPane.showMessageDialog(null,"shipDateValue " + shipDateValue);
                psMOInsQuery.setString(6,shipDestValue);
                psMOInsQuery.setString(7,PONoValue);
                psMOInsQuery.setString(8,customerValue);
                psMOInsQuery.setString(9,shipModeValue);
                psMOInsQuery.setString(10,MORemarkValue);
                psMOInsQuery.setString(11,BTrek.getProductionLine());
                psMOInsQuery.setString(12,salesorder);
                BTrek.getMasterDB().preQueryToUpdateDB(psMOInsQuery);
                
                Vector orderRowVec;
                Vector rowVec;
                String orderValue;
                psMOQttyInsQuery.setString(1,MONoValue);
                psMOQttyInsQuery.setString(6,BTrek.getProductionLine());
               
                //for(int i=0; i < (orderTable_size.getRowCount()-1); i++){
                    //update DesignCode
                    rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                    
                    
                     String colorr="";
                        String color = (rowVec.elementAt(rowVec.size()-1).toString());
                        pscolor.setString(1, color);
                    try (ResultSet loginstatus = pscolor.executeQuery()) {
                        while(loginstatus.next()){
                            colorr=loginstatus.getString("COLOR");
                            
                        }      }
                    
                    
                    psMOQttyInsQuery.setString(2, colorr);
                    
                    //update size and order qty
                    orderRowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                    
                    for(int j=0; j < (orderTable_size.getColumnCount()-1); j++){
                        
                        
           String setidd="";
            String setsizee="";
            String art_sizee="";
            String articlee="";
            String dsnn="";
            
            String setid = ((Vector)MOSizeDataVec.elementAt(j)).elementAt(1).toString();
            String setsize = ((Vector)MOSizeDataVec.elementAt(j)).elementAt(2).toString();
            String art_size =((Vector)MOSizeDataVec.elementAt(j)).elementAt(3).toString();
            String article =  ((Vector)MOSizeDataVec.elementAt(j)).elementAt(4).toString();
            String dsn =  ((Vector)MOSizeDataVec.elementAt(j)).elementAt(6).toString();
            // String Setid = "select Description from SETDB where SETID  = '"+SETIDD+"';";
            
            pssetid.setString(1, setid);
                    try (ResultSet loginstatus = pssetid.executeQuery()) {
                        while(loginstatus.next()){
                            setidd=loginstatus.getString("SETID");
                            
                        }      }
             
            
             pssetsize.setString(1, setsize);
                    try (ResultSet loginstatus1 = pssetsize.executeQuery()) {
                        while(loginstatus1.next()){
                            setsizee=loginstatus1.getString("SETSIZE");
                            
                        }      }
             
             psart_size.setString(1, art_size);
                    try (ResultSet loginstatus2 = psart_size.executeQuery()) {
                        while(loginstatus2.next()){
                            art_sizee=loginstatus2.getString("SIZES");
                            
                        }      }
             psarticle.setString(1, article);
                    try (ResultSet loginstatus3 = psarticle.executeQuery()) {
                        while(loginstatus3.next()){
                            articlee=loginstatus3.getString("DESIGNCODE");
                            
                        }      }
                    
                    psdsn.setString(1, dsn);
                    try (ResultSet loginstatus3 = psdsn.executeQuery()) {
                        while(loginstatus3.next()){
                            dsnn=loginstatus3.getString("DSNNAMEID");
                            
                        }      }
                    
                        orderValue = orderRowVec.elementAt(j).toString();
                        orderValue = orderValue.trim();
                        if(orderValue.equals("")){
                            orderValue = "0";
                        }
                        psMOQttyInsQuery.setInt(4, i+1);
                        psMOQttyInsQuery.setString(3,orderTable_size.getColumnName(j));
                        psMOQttyInsQuery.setInt(5,Integer.parseInt(orderValue));
			psMOQttyInsQuery.setString(7,setidd);
                        psMOQttyInsQuery.setString(8,setsizee);
                        psMOQttyInsQuery.setString(9,art_sizee);
                        psMOQttyInsQuery.setString(10,articlee);
                        psMOQttyInsQuery.setString(11,((Vector)MOSizeDataVec.elementAt(j)).elementAt(5).toString());
                        psMOQttyInsQuery.setString(12,dsnn);
                        psMOQttyInsQuery.setString(13,((Vector)MOSizeDataVec.elementAt(j)).elementAt(7).toString());
                        psMOQttyInsQuery.setString(14,((Vector)MOSizeDataVec.elementAt(j)).elementAt(8).toString());
                        psMOQttyInsQuery.setString(15,((Vector)MOSizeDataVec.elementAt(j)).elementAt(9).toString());
                        psMOQttyInsQuery.setString(16,((Vector)MOSizeDataVec.elementAt(j)).elementAt(10).toString());
                        psMOQttyInsQuery.setString(17,((Vector)MOSizeDataVec.elementAt(j)).elementAt(11).toString());
                        
                       
                       	BTrek.getMasterDB().preQueryToUpdateDB(psMOQttyInsQuery);
                        
//                    } //Fiza 220324 - add designno in table MO - comment
//                } //Fiza 220324 - add designno in table MO - comment
                //System.out.println("Insert MO order Quantity info done!");
                
                insertShipDestNMode(shipDestValue,shipModeValue);
                clearForm();
                }  
                }}    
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
            
       
        
    }// formValidation passed -- end
    
}

private void insertShipDestNMode(String shipDest, String shipMode){
    
    if( (shipDestCB.getSelectedIndex() == -1) &&
            (!shipDest.equals("")) ){
        try{
            //insert new shipDest
            psShipDestInsQuery.setString(1, shipDest);
            psShipDestInsQuery.setString(2, BTrek.getProductionLine()); 
            BTrek.getMasterDB().preQueryToUpdateDB(psShipDestInsQuery);
            //System.out.println("Insert new shipDest: "+shipDest+" successful.");
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
    }
    
    if( (shipModeCB.getSelectedIndex() == -1) &&
            (!shipMode.equals("")) ){
        try{
            //insert new shipMode
            psShipModeInsQuery.setString(1, shipMode);
            psShipModeInsQuery.setString(2, BTrek.getProductionLine()); 
            BTrek.getMasterDB().preQueryToUpdateDB(psShipModeInsQuery);
            //System.out.println("Insert new shipMode: "+shipMode+" successful.");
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

private boolean formInputValidation(){
    //check for empty MONO
    String MONoValue = MOTxt.getText();
    java.util.Date MODateValue = MODateDC.getDate();
    int designSelectedIndex = designCodeCB.getSelectedIndex();
    java.util.Date shipDateValue = shipDateDC.getDate();
    String shipDestValue = (String)(shipDestCB.getEditor()).getItem();
    String numSizeValue = numSizeTxt.getText();
    
    MONoValue = MONoValue.trim();
    shipDestValue = shipDestValue.trim();
    
    // 	System.out.println(MONoValue+"\n"+
    // 			   MODateValue+"\n"+
    // 			   designSelectedIndex+"\n"+
    // 			   shipDateValue+"\n"+
    //		   shipDestValue+"\n"+
    // 			   numSizeValue+"\n"
    // 			   );
    
    if(MONoValue.equals("")){
        JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrNoMONum"), BTrek.getRBString("Message"), 1);
        return false;
    } else if(MODateValue == null){
        JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrNoMODate"), BTrek.getRBString("Message"), 1);
        return false;
   // } else if(designSelectedIndex == -1){
     //   JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrInvalidDesign"), BTrek.getRBString("Message"), 1);
     //   return false;
    } else if(shipDateValue == null){
        JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrShipDate"), BTrek.getRBString("Message"), 1);
        return false;
    } else if(shipDestValue.equals("")){
        JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrShipDest"), BTrek.getRBString("Message"), 1);
        return false;
    } else if(numSizeValue.equals("0")){
        JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrNoSize"), BTrek.getRBString("Message"), 1);
        return false;
    }
    
    //check for the valid order entry in the color
    String colorEntry;
    for(int i=0; i < orderTable_color.getRowCount()-1; i++){
        for(int j=0; j < orderTable_color.getColumnCount(); j++){
            colorEntry = orderTable_color.getValueAt(i,j).toString();
            if(colorEntry.equals("")){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("MOErrIncompColorEntry"), BTrek.getRBString("Message"), 1);
                return false;
            }
        }
    }
    
    //check for any empty entry in the order quantity
    //there should not be any empty row or column unfilled or all zero values
    String sizeEntry;
    int lastRowIndex = orderTable_size.getRowCount()-1;
    int lastColIndex = orderTable_size.getColumnCount()-1;
    for(int i=0; i < lastRowIndex; i++){
        sizeEntry = orderTable_size.getValueAt(i,lastColIndex).toString();
        if(sizeEntry.equals("") || sizeEntry.equals("0")){
            JOptionPane.showMessageDialog(null,
                    BTrek.getRBString("MOErrIncompOrderRow")+" "+(i+1)+".", BTrek.getRBString("Message"), 1);
            return false;
        }
    }
    
    for(int j=0; j < lastColIndex; j++){
        sizeEntry = orderTable_size.getValueAt(lastRowIndex,j).toString();
        if(sizeEntry.equals("") || sizeEntry.equals("0")){
            JOptionPane.showMessageDialog(null,
                    BTrek.getRBString("MOErrIncompOrderCol")+" "+(j+1)+".", BTrek.getRBString("Message"), 1);
            return false;
        }
    }
    
    return true;
}
private void refreshblendCB(){ 
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            resultVec = BTrek.getMasterDB().preQueryToVector(psblenddb);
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
            blendCB.setModel(resultModel);
            //colorCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
private void calTotalOrderQtty(){
    
    int currentCellValue;
    String currentCellStr;
    int totalColumnValue = 0;
    
    int totalColumn = orderTable_size.getColumnCount();
    int totalRow = orderTable_size.getRowCount();
    
    try{
        
        //recalculate total column value
        for(int j=0; j < totalColumn; j++){
            totalColumnValue = 0;
            for(int i=0; i < totalRow-1; i++){
                currentCellStr = orderTable_size.getValueAt(i, j).toString();
                currentCellStr = currentCellStr.trim();
                
                if(currentCellStr.equals("")){
                    currentCellValue = 0;
                } else{
                    currentCellValue = Integer.parseInt(currentCellStr);
                }
                totalColumnValue += currentCellValue;
            }
            orderTable_size.setValueAt(new Integer(totalColumnValue), totalRow-1, j);
            // 		TableColumn lastRow = orderTable_size.getColumnModel().getColumn(column);
            // 		lastRow.setCellRenderer(new SizeTableCellRenderer());
            
        }
        
    } catch(NumberFormatException numErr){
        JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrNumFormat"), BTrek.getRBString("Message"), 1);
    }
    
    
}

private void clearForm(){
    refreshField();
    
    designCodeCB.setSelectedIndex(-1);
    shipDestCB.setSelectedIndex(-1);
    shipModeCB.setSelectedIndex(-1);
    blendCB.setSelectedIndex(-1);
    setMOMatDataToDefault();
    setMOSubPartDataToDefault();
    setMOSizeDataToDefault();
    
    createMOColorTable();
    createMOSubPartTable();
    createMOSizeTable();
}

/*******************************************
 * refresh ComboBox
 *******************************************/
private void refreshColorCB(){
    Vector resultVec;
    DefaultComboBoxModel resultModel;
    try{
        //refresh design CB
        resultVec = BTrek.getMasterDB().preQueryToVector(psColorQuery);
        if(resultVec.size() == 0){
            resultVec.add("");
        }
        resultModel = new DefaultComboBoxModel(resultVec);
        colorCB.setModel(resultModel);
        //colorCB.setSelectedIndex(-1);
    } catch (Exception ex){
        JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
    }
}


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

public void refreshShipDestCB(){
    Vector resultVec;
    DefaultComboBoxModel resultModel;
    try{
        //refresh ShipDest CB
        resultVec = BTrek.getMasterDB().preQueryToVector(psShipDestQuery);
        resultModel = new DefaultComboBoxModel(resultVec);
        shipDestCB.setModel(resultModel);
        shipDestCB.setSelectedIndex(-1);
    } catch (Exception ex){
        JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
    }
}

public void refreshShipModeCB(){
    Vector resultVec;
    DefaultComboBoxModel resultModel;
    try{
        //refresh ShipMode CB
        resultVec = BTrek.getMasterDB().preQueryToVector(psShipModeQuery);
        resultModel = new DefaultComboBoxModel(resultVec);
        shipModeCB.setModel(resultModel);
        shipModeCB.setSelectedIndex(-1);
    } catch (Exception ex){
        JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
    }
}






public void refreshAllCombo(){
    refreshColorCB();
    refreshDesignCB();
    refreshShipDestCB();
    refreshShipModeCB();
    refreshblendCB();
}

private void refreshField(){
    MOTxt.setText("");
    POTxt.setText("");
    salesorderTxt.setText("");
    designDescTxt.setText("");
    MORemarkTxt.setText("");
    numMatTxt.setText("1");
    numSizeTxt.setText("0");
    
    MODateDC.clearSelection();
    shipDateDC.clearSelection();
    
}

public void refreshMaterialPart(){
    numMatTxt.setText(Integer.toString(MOMatDataVec.size()));
    //refresh the MOColorOrderTable
    createMOColorTable();
    readjustSubPart();
    createMOSubPartTable();
}


public void refreshSize(){
    String sizeValue = ((Vector)MOSizeDataVec.elementAt(0)).elementAt(1).toString();
    sizeValue = sizeValue.trim();
    
    if(MOSizeDataVec.size() == 1 && sizeValue.equals("")){
        numSizeTxt.setText("0");
    } else{
        numSizeTxt.setText(Integer.toString(MOSizeDataVec.size()));
    }
    
    //refresh the MOSizeOrderTable
    createMOSizeTable();
}

public void closeFrame(){
    if(newMS != null){
        newMS.setVisible(false);}
    if(newMSub != null){
        newMSub.setVisible(false);}
    if(newMM != null){
        newMM.setVisible(false);}
    
    BTrek.removeContent(MOPanel);
    BTrek.getOpenMO().showFrame(); //refresh OpenMO
    BTrek.addContent((JPanel)BTrek.getOpenMO());
    
}

public void showFrame(){
    //refresh all combo boxes from the database
    refreshAllCombo();
    refreshField();
    
    //reset to default values and refresh tables
//    setMOMatDataToDefault();
//    setMOSubPartDataToDefault();
//    setMOSizeDataToDefault();
    createMOColorTable();
  //  createMOSubPartTable();
    createMOSizeTable();
}

public void setDesignInfo(String DesignCode){
    designCodeCB.setSelectedItem(DesignCode);
}

public void readjustSubPart(){
    // check for the MOMatDataVec Size,
    // and increase or decrease MOSubPartDataVec accordingly
    int MatDataSize = MOMatDataVec.size();
    int SubPartDataSize = MOSubPartDataVec.size();
    int diffSize;
    
    if(MatDataSize < SubPartDataSize){
        diffSize = SubPartDataSize - MatDataSize;
        
        //remove the excess MOSubPartDataVec
        for(int i=0; i < diffSize; i++){
            MOSubPartDataVec.removeElementAt(SubPartDataSize-(1+i));
        }
    } else if(MatDataSize > SubPartDataSize){
        diffSize = MatDataSize - SubPartDataSize;
        
        //add new entry in MOSubPartDataVec
        Vector newRow;
        for(int i=0; i < diffSize; i++){
            newRow = new Vector();
            newRow.add(BTrek.getRBString("MODefault"));
            MOSubPartDataVec.add(newRow);
        }
    }
    
}

}
