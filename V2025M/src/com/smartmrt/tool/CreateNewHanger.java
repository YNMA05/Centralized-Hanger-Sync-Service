/*
 * CreateNewHanger.java
 *
 * Created on January 18, 2010, 3:52 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package com.smartmrt.tool;

import com.smartmrt.BTrek;
import com.smartmrt.main.views.*;
import com.smartmrt.main.setup.*;
import com.smartmrt.utils.*;

import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.BorderlessSplitPane;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;


/**
 *
 * @author SMC
 */
public class CreateNewHanger extends JPanel
            implements ActionListener, ListSelectionListener {
    
    /** Creates a new instance of CreateNewHanger */
//    public CreateNewHanger() {
//    }
    
    JPanel newProdPanel;
    SimpleInternalFrame createnewhangerFrame;
//    SimpleInternalFrame newProdFrame;
    JSplitPane overallSpPane;
    ToolBarButton exitIconButton;

	JTextField searchDesignTxt;
	JButton searchDesignButton;

    JComboBox MOCodeCB, designCodeCB; 
    JComboBox colorCB, sizeCB;
    JTextField MOCodeTxt, designCodeTxt, colorTxt, sizeTxt, qtyTxt;
    JFormattedTextField designDescTxt, colorDescTxt, sizeDescTxt;
    JLabel RGBL, RGBL1;

    JButton designSearchButton, addButton, closeButton;

    JTable prodTable;
    JTable MOTable;
	TableSorter sorter;
	JScrollPane MOSclPane;

    static final int tableWidth = 200;
    static final int tableHeight = 50;
    static String Prod_Line = BTrek.getProductionLine();

//    Vector MOColName;
    Vector prodColName;
    Vector MOInfoVec;
    Vector ColorVec = new Vector();
     Vector ColorRGBVec = new Vector();
     Vector MOVec = new Vector();
    Vector DesignVec = new Vector();

    // --- Database Query -------------
/*    String MOSelQuery = "SELECT CAST(MODate AS DATETIME), MONo, DesignNo, "+
                        "CAST(ShipmentDate AS DATETIME), ShippingDest FROM MO "+
                        "WHERE Status='NEW' ORDER BY MODate";
*/
    static String MOCodeCBQuery = "SELECT MONO FROM MO ORDER BY MONO";
    static String designCodeCBQuery = "SELECT DesignCode FROM design ORDER BY DesignCode";
    static String sizeCodeCBQuery = "SELECT Sizes FROM SIZE_DB ORDER BY Sizes";
    static String colorCodeCBQuery = "SELECT Color, RGB FROM COLOR_DB ORDER BY Color";
    
    static String designInfoQuery = "SELECT DesignName FROM design WHERE DesignCode=?";
    static String sizeInfoQuery = "SELECT SizeDesc FROM SIZE_DB WHERE Sizes=?";
    static String colorInfoQuery = "SELECT ColorDesc FROM COLOR_DB WHERE Color=?";
    
    static String addProdQuery = "INSERT INTO PRODUCTION "+
                                "(ProdID, DesignColor, DesignSize, LoadQty, "+
                                "StartDate,NumOfSection, STATUS, DesignCode,prodline) VALUES "+
                                "(?,?,?,?,"+
                                "?, 0,'NEW',?,'"+Prod_Line+"')";
    
    String updStatusQuery = "UPDATE Design SET STATUS='PROD' WHERE DesignCode=?";

    
/*    
    String prodOrderQuery = "SELECT C.Color, C.RGB, MQ.Sizes, "+
                            "MQ.ORDERQTTY "+
                            "FROM Color_DB C, MOSize MS, MOColor MC, MOQuantity MQ, MO M "+
                            "WHERE MQ.MONo=? AND "+
                            "MQ.MONo=M.MONo AND "+
                            "MQ.MONo=MC.MONo AND MQ.DesignColor=MC.DesignColor AND MC.DesignColor=C.Color AND "+
                            "MQ.MONo=MS.MONo AND MS.Sizes=MQ.Sizes AND MQ.ORDERQTTY > 0 "+
                            "ORDER BY MC.SeqNo, MS.SeqNo";

    String addProdQuery = "INSERT INTO PRODUCTION "+
                          "(ProdID, MONo, DesignColor, DesignSize, LoadQty, "+
                          "StartDate, NumOfSection, STATUS, DesignCode,prodline) VALUES "+
                          "(?,?,?,?,0,"+
                          "?, 0,'NEW',?,'"+Prod_Line+"')";

    String updStatusQuery = "UPDATE MO SET STATUS='PROD' WHERE MONo=?";

	String findDesignDescQuery = "SELECT DesignName from Design where DesignCode=?";	 
*/
//    PreparedStatement psMOSelQuery;
    PreparedStatement psMOCodeCBQuery;
    PreparedStatement psdesignCodeCBQuery;
    PreparedStatement pssizeCodeCBQuery;
    PreparedStatement pscolorCodeCBQuery;
    PreparedStatement psdesignInfoQuery;
    PreparedStatement pssizeInfoQuery;
    PreparedStatement pscolorInfoQuery;
    PreparedStatement psaddProdQuery;
    PreparedStatement psupdStatusQuery;
/*    PreparedStatement psProdOrderQuery;
    PreparedStatement psAddProdQuery;
    PreparedStatement psUpdStatusQuery;
	PreparedStatement psFindDesignDescQuery;
*/
    // constructor
    public CreateNewHanger(){
        super(new BorderLayout());

        initPreparedStatement();

        newProdPanel = this;
/*
        MOColName = new Vector();
        MOColName.add(BTrek.getRBString("TCMODate"));
        MOColName.add(BTrek.getRBString("TCMONo"));
        MOColName.add(BTrek.getRBString("TCMODesign"));
        MOColName.add(BTrek.getRBString("TCMOShipDateS"));
        MOColName.add(BTrek.getRBString("TCMOShipDestS"));
        //MOColName.add("DesignDesc");
*/
/*        prodColName = new Vector();
        prodColName.add(BTrek.getRBString("TCCSDBColor"));
        prodColName.add(" ");
        prodColName.add(BTrek.getRBString("TCCSDBSize"));
        prodColName.add(BTrek.getRBString("TCNPOrderQty"));
        //prodColName.add(BTrek.getRBString("NPCutQty"));
        //prodColName.add("LoadedQty");
*/
        createContent();
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
//            psMOSelQuery = BTrek.getDB().getPreStat(MOSelQuery);
            psMOCodeCBQuery = BTrek.getDB().getPreStat(MOCodeCBQuery);
            psdesignCodeCBQuery = BTrek.getDB().getPreStat(designCodeCBQuery);
            pssizeCodeCBQuery = BTrek.getDB().getPreStat(sizeCodeCBQuery);
            pscolorCodeCBQuery = BTrek.getDB().getPreStat(colorCodeCBQuery);
            psdesignInfoQuery = BTrek.getDB().getPreStat(designInfoQuery);
            pssizeInfoQuery = BTrek.getDB().getPreStat(sizeInfoQuery);
            pscolorInfoQuery = BTrek.getDB().getPreStat(colorInfoQuery);
            psaddProdQuery = BTrek.getDB().getPreStat(addProdQuery);
            psupdStatusQuery = BTrek.getDB().getPreStat(updStatusQuery);
/*            psProdOrderQuery = BTrek.getDB().getPreStat(prodOrderQuery);
            psAddProdQuery = BTrek.getDB().getPreStat(addProdQuery);
            psUpdStatusQuery = BTrek.getDB().getPreStat(updStatusQuery);
        	psFindDesignDescQuery = BTrek.getDB().getPreStat(findDesignDescQuery);
 */
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent(){

        createnewhangerFrame = new SimpleInternalFrame(BTrek.getRBString("NPFrameTitle"));
        //create the toolbar for the MOFrame
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        JToolBar newProdToolbar = new ExtToolBar("newProdToolBar");

        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("NPClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted

        newProdToolbar.add(exitIconButton);

        createnewhangerFrame.setToolBar(newProdToolbar);
        createnewhangerFrame.setContent(createNewProdPanel());

        newProdPanel.add(createnewhangerFrame, BorderLayout.CENTER);
    }

    private JPanel createNewProdPanel(){
        //intialize the variables
        JPanel overallPane = new JPanel(new BorderLayout());

        overallPane.add(createDesignPane(), BorderLayout.CENTER);
        overallPane.add(createAddProdPane(), BorderLayout.SOUTH);

        return overallPane;
    }

    private JPanel createDesignPane(){
        
        MOCodeCB = new JComboBox();
        MOCodeCB.addActionListener(this); 
       
        designCodeCB = new JComboBox();
        designCodeCB.addActionListener(this); 
        
        String viewIconPath = BTrek.getIconPath()+"16x16/viewdetail.png";
        ImageIcon viewIcon = new ImageIcon(viewIconPath);
//        searchMOButton = new JButton(BTrek.getRBString("ViewButton"), viewIcon);
//        searchMOButton.addActionListener(this);
        searchDesignButton = new JButton(BTrek.getRBString("ViewButton"), viewIcon);
        searchDesignButton.addActionListener(this);

        sizeCB = new JComboBox();
        sizeCB.addActionListener(this);
        colorCB = new JComboBox();
        colorCB.addActionListener(this);
//        qtyTxt = new JTextField();
 //       qtyTxt.setEditable(true);

        
        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);
        
//        designCodeCB.setEditable(false);

//        MOTable = new JTable();
//        MOTable.getSelectionModel().addListSelectionListener(this);
        
        
       

/*        MOSclPane = new JScrollPane(MOTable);
        MOSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        MOSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        //MOSclPane.setBorder(new EmptyBorder(0,0,0,0));

        MOSclPane.getViewport().setBackground(Color.WHITE);
*/

        FormLayout DesignCreateForm = new FormLayout("5dlu,P,2dlu,60dlu,2dlu,15dlu,40dlu,P,F:2dlu:G","4dlu,P,4dlu,P,4dlu,P,4dlu,P,4dlu,F:P:G");
        PanelBuilder DesignCreateFormBuilder = new PanelBuilder(DesignCreateForm);
        CellConstraints cc = new CellConstraints();
        
        DesignCreateFormBuilder.addLabel(BTrek.getRBString("DDBMOCode"), cc.xy(2,2));
        DesignCreateFormBuilder.add(MOCodeCB, cc.xy(4,2));
//        DesignCreateFormBuilder.add(searchMOButton, cc.xywh(6,2,2,1));
        
//        DesignCreateFormBuilder.addLabel(BTrek.getRBString("DDBDesignCode"), cc.xy(2,2));
//        DesignCreateFormBuilder.add(designCodeCB, cc.xy(4,2));
//        DesignCreateFormBuilder.add(searchDesignButton, cc.xywh(6,2,2,1));

        DesignCreateFormBuilder.addLabel(BTrek.getRBString("CSDBSize"), cc.xy(2,4));
        DesignCreateFormBuilder.add(sizeCB, cc.xy(4,4));
        
        DesignCreateFormBuilder.addLabel(BTrek.getRBString("CSDBColor"), cc.xy(2,6));
        DesignCreateFormBuilder.add(colorCB, cc.xy(4,6));
        DesignCreateFormBuilder.add(RGBL, cc.xywh(6,6,1,1));
        
//        DesignCreateFormBuilder.addLabel(BTrek.getRBString("NPQty"), cc.xy(2,8));
//        DesignCreateFormBuilder.add(qtyTxt, cc.xy(4,8));

        DesignCreateFormBuilder.getPanel().setBorder(new MatteBorder(0,0,1,0, Color.LIGHT_GRAY));

        return DesignCreateFormBuilder.getPanel();
    }

    private JPanel createAddProdPane(){
/*
        MOTxt = new JTextField();
        MOTxt.setEditable(false);
        MODateDC = new DateChooser();
        MODateDC.setEditable(false);
*/
        MOCodeTxt = new JTextField();
        MOCodeTxt.setEditable(false);
        designCodeTxt = new JTextField();
        designCodeTxt.setEditable(false);
        designDescTxt = new JFormattedTextField();
        designDescTxt.setEditable(false);
        colorTxt = new JTextField();
        colorTxt.setEditable(false);
        colorDescTxt = new JFormattedTextField();
        colorDescTxt.setEditable(false);
        
        RGBL1 = new JLabel(" ");
        RGBL1.setBorder(new LineBorder(Color.GRAY));
        RGBL1.setOpaque(true);
        
        sizeTxt = new JTextField();
        sizeTxt.setEditable(false);
        sizeDescTxt = new JFormattedTextField();
        sizeDescTxt.setEditable(false);
        qtyTxt = new JTextField();
        qtyTxt.setEditable(true);
        
/*        shipDestTxt = new JTextField();
        shipDestTxt.setEditable(false);
        shipDateDC = new DateChooser();
        shipDateDC.setEditable(false);
*/
/*
        String viewIconPath = BTrek.getIconPath()+"16x16/viewdetail.png";
        ImageIcon viewIcon = new ImageIcon(viewIconPath);
        designSearchButton = new JButton(BTrek.getRBString("ViewButton"), viewIcon);
        designSearchButton.addActionListener(this);
*/
        addButton = new JButton(BTrek.getRBString("NPAddButton"));
        addButton.addActionListener(this);


        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);


        // ------------- creating MO Detail Form -------------
        FormLayout DesignDetailForm = new FormLayout(
                                      // 3 column info
                                      "R:P, 2dlu, F:60dlu, 2dlu, 2dlu, 200dlu,5dlu,5dlu,"+
                                      "R:P, 5dlu, 2dlu, 60dlu, F:60dlu, 2dlu, P, 2dlu,P, 2dlu, P",
                                      "P, 1dlu, P, 1dlu, P, 2dlu,P, 2dlu, P"  //4 row
                                  );

        PanelBuilder DesignDetailFormBuilder = new PanelBuilder(DesignDetailForm);
        CellConstraints cc = new CellConstraints();

//        MODetailFormBuilder.addLabel(BTrek.getRBString("MONoL"), cc.xy(1,1));
//        MODetailFormBuilder.add(MOTxt, cc.xy(3,1));
        DesignDetailFormBuilder.addLabel(BTrek.getRBString("NPMOCode"), cc.xy(1,1));
        DesignDetailFormBuilder.add(MOCodeTxt, cc.xy(3,1));
        DesignDetailFormBuilder.addLabel(BTrek.getRBString("NPDesignCode"), cc.xy(1,3));
        DesignDetailFormBuilder.add(designCodeTxt, cc.xy(3,3));
        DesignDetailFormBuilder.add(designDescTxt, cc.xywh(5,3,3,1));
//        MODetailFormBuilder.add(ButtonBarFactory.buildCenteredBar(designSearchButton), cc.xy(5,1));

//        MODetailFormBuilder.addLabel(BTrek.getRBString("MODateL"), cc.xy(1,3));
//        MODetailFormBuilder.add(MODateDC, cc.xy(3,3));
//        MODetailFormBuilder.addLabel(BTrek.getRBString("NPDesignDesc"), cc.xy(1,3));
        
        DesignDetailFormBuilder.addLabel(BTrek.getRBString("NPSize"), cc.xy(1,5));
        DesignDetailFormBuilder.add(sizeTxt, cc.xy(3,5));
        DesignDetailFormBuilder.add(sizeDescTxt, cc.xywh(5,5,3,1));
        DesignDetailFormBuilder.addLabel(BTrek.getRBString("NPColor"), cc.xy(1,7));
        DesignDetailFormBuilder.add(colorTxt, cc.xy(3,7));
        DesignDetailFormBuilder.add(colorDescTxt, cc.xywh(5,7,3,1));
        DesignDetailFormBuilder.add(RGBL1, cc.xywh(7,7,1,1));
        DesignDetailFormBuilder.addLabel(BTrek.getRBString("NPQty"), cc.xy(1,9));
        DesignDetailFormBuilder.add(qtyTxt, cc.xy(3,9));

//        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipDate"), cc.xy(1,5));
//        MODetailFormBuilder.add(shipDateDC, cc.xy(3,5));
//        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipDest"), cc.xy(7,5));
//        MODetailFormBuilder.add(shipDestTxt, cc.xywh(9,5,3,1));

/*
        // -------------------- create the tables -------------
        prodTable = new JTable();
        prodTable.setEnabled(false);
        JScrollPane prodSclPane = new JScrollPane(prodTable);
        prodSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        prodSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        //prodSclPane.setBorder(new EmptyBorder(0,0,0,0));
        prodSclPane.getViewport().setBackground(Color.WHITE);
*/
        // ----------- create Button Bars -----------------------

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
        buttonBuilder.addFixed(addButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(closeButton);

        // --------------- build the entire panel -------------
        FormLayout prodForm = new FormLayout("5dlu, F:P:G, 5dlu",
                                             "5dlu, P, 5dlu, F:P:G, 5dlu, P, 5dlu");

        PanelBuilder prodFormBuilder = new PanelBuilder(prodForm);
        prodFormBuilder.add(DesignDetailFormBuilder.getPanel(), cc.xy(2,2));
//        prodFormBuilder.add(prodSclPane, cc.xy(2,4));
        prodFormBuilder.add(buttonBuilder.getPanel(), cc.xy(2,6));


        return prodFormBuilder.getPanel();
    }


    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();

        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
//            refreshAllCombo();
            BTrek.removeContent(newProdPanel);
            
            
        }
        
        
        else if(source == searchDesignButton){
            BTrek.getDesignCode().showFrameSelect();

            
//            if(designCodeCB.getSelectedIndex() >= 0)
//                BTrek.getDesignCode().selectDesign(designCodeCB.getSelectedItem().toString());

//            BTrek.getDesignCode().selectDesign(designCodeValue);
//               BTrek.getDesignCode().selectAction();
            
        }
        else if(source == MOCodeCB){
            try{
                
                //get MOCodeCb and show data in text
                Object selectedItem = MOCodeCB.getSelectedItem();
                if (selectedItem==null){
                    //System.out.println("clearing values");
                    MOCodeCB.getEditor().setItem("");
                    return; //quit the action if the selected item is null
                }
                MOCodeTxt.setText(selectedItem.toString()); 
               System.out.println ("MOCB combo: " + selectedItem.toString());
            } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,"from MOCodeCB action: "+ex, BTrek.getRBString("Message"), 1);
                }
            }
        
        
        
        else if(source == designCodeCB){
            try{
                
                //get designCodeCb and show data in text
                Object selectedItem = designCodeCB.getSelectedItem();
                if (selectedItem==null){
                    //System.out.println("clearing values");
                    designCodeCB.getEditor().setItem("");
                    return; //quit the action if the selected item is null
                }
                designCodeTxt.setText(selectedItem.toString());

                
                //show data for design Description text
                psdesignInfoQuery.setString(1, selectedItem.toString());
                Vector designInfoValue = BTrek.getDB().preQueryToVector(psdesignInfoQuery);
                
                StringBuffer buf = new StringBuffer();
                String designDescBuf;
                
                if (designInfoValue.size()== 0){
                        designDescTxt.setText("");                       
                } else{
                    for(int k=0; k < designInfoValue.size(); k++){
                            buf.append(designInfoValue.elementAt(k));
                        }
                }
                designDescBuf = buf.toString();
                designDescTxt.setText(designDescBuf);        


               System.out.println ("designCB combo: " + selectedItem.toString());
               System.out.println ("designText combo: " + designInfoValue.toString());
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode));
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,"from designCodeCB action: "+ex, BTrek.getRBString("Message"), 1);
                }
            }
        }
        else if(source == sizeCB){
            try{
                //System.out.println("sizeCB action taken");
                Object selectedItem = sizeCB.getSelectedItem();
                if(selectedItem ==null){
                    //System.out.println("clearing values");
                    sizeCB.getEditor().setItem("");
                    return; //quit the action if the selected item is null
                }
                sizeTxt.setText(selectedItem.toString());
                
                
                //show data for size Description text
                pssizeInfoQuery.setString(1, selectedItem.toString());
                Vector sizeInfoValue = BTrek.getDB().preQueryToVector(pssizeInfoQuery);
                
                StringBuffer buf = new StringBuffer();
                String sizeDescBuf;
                
                if (sizeInfoValue.size()== 0){
                        sizeDescTxt.setText("");                       
                } else{
                    for(int k=0; k < sizeInfoValue.size(); k++){
                            buf.append(sizeInfoValue.elementAt(k));
                        }
                }
                sizeDescBuf = buf.toString();
                sizeDescTxt.setText(sizeDescBuf);

               System.out.println ("sizeCB combo: " + selectedItem); 
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,"from sizeCB action: "+ex, BTrek.getRBString("Message"), 1);
            }
        }
        else if(source == colorCB){
            try{
                
                Object selectedItem = colorCB.getSelectedItem();
                if(selectedItem ==null){
                    //System.out.println("clearing values");
                    colorCB.getEditor().setItem("");
                    return; //quit the action if the selected item is null
                }
                colorTxt.setText(selectedItem.toString());
                
                //show data for color Description text
                pscolorInfoQuery.setString(1, selectedItem.toString());
                Vector colorInfoValue = BTrek.getDB().preQueryToVector(pscolorInfoQuery);
                
                StringBuffer buf = new StringBuffer();
                String colorDescBuf;
                
                if (colorInfoValue.size()== 0){
                        colorDescTxt.setText("");                       
                } else{
                    for(int k=0; k < colorInfoValue.size(); k++){
                            buf.append(colorInfoValue.elementAt(k));
                        }
                }
                colorDescBuf = buf.toString();
                colorDescTxt.setText(colorDescBuf);
                
                
                int selIndex = colorCB.getSelectedIndex();
                if(selIndex >= 0){
                    //refresh color RGB
                   RGBL.setBackground(new Color(Integer.parseInt(ColorRGBVec.elementAt(selIndex).toString()))); 
                   RGBL1.setBackground(new Color(Integer.parseInt(ColorRGBVec.elementAt(selIndex).toString())));
                
/*               //System.out.println("sizeCB action taken");
                Object selectedItem = colorCB.getSelectedItem);
                
                if(selectedItem ==null){
                    //System.out.println("clearing values");
                    colorCB.getEditor().setItem("");
//                    RGBL.setBackground(new Color(Integer.parseInt(ColorRGBVec.elementAt(selectedItem).toString())));
                    
                    
                    return; //quit the action if the selected item is null
*/ 
                }else{
                    RGBL.setBackground(UIManager.getColor(("Button.background")));
                    RGBL1.setBackground(UIManager.getColor(("Button.background")));
                }
                
                System.out.println ("ColorCB selected: " + selectedItem);
                System.out.println ("colorCB index: " + selIndex);
//                System.out.println ("colorCB combo: " + selectedItem);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,"from colorCB action: "+ex, BTrek.getRBString("Message"), 1);
            }
        }
        
        else if(source == designSearchButton){
            String designCodeValue = designCodeTxt.getText();
            if(!designCodeValue.equals("")){
                BTrek.getDesignCode().showFrame();
                BTrek.getDesignCode().selectDesign(designCodeValue);
            }
        }
        else if(source == addButton){
            addAction();
        }
//		else if (source == searchDesignTxt || source == searchDesignButton){
//			//bring about the sort of the table on Design column - such that it is sorted with the smaller string on top			
//			sorter.sortByColumn(2);
//			SMCUtility.searchTable(searchDesignTxt.getText().trim(), 2, MOSclPane);
//        }
    }


    /*******************************************
     * ListSelectionListener
     *******************************************/

    public void valueChanged(ListSelectionEvent le) {
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();

        if (le.getValueIsAdjusting()) {
            // System.out.println("values is changing");
            return;
        }

        if (lsm.isSelectionEmpty()) {
//            MODateDC.clearSelection();
//            MOTxt.setText("");
            designCodeTxt.setText("");
            designDescTxt.setText("");
            sizeTxt.setText("");
            colorTxt.setText("");
            qtyTxt.setText("");
            
//            shipDateDC.clearSelection();
//            shipDestTxt.setText("");
            //re-display empty production
//            displayProd();
        }
        else {

            designCodeTxt.setText((String)designCodeCB.getSelectedItem());
            designDescTxt.setText((String)designCodeCB.getSelectedItem());
            
            System.out.println ("dCodeTxt: " + designCodeTxt);
            
            
/*            
            int selRow = MOTable.getSelectedRow();
            
            //set the MO info in the production form
            MODateDC.setDate((java.util.Date)MOTable.getValueAt(selRow,0));
            MOTxt.setText((String)MOTable.getValueAt(selRow,1));
            designCodeTxt.setText((String)MOTable.getValueAt(selRow,2));
            //designDescTxt.setText((String)MOTable.getValueAt(selRow,5));
            shipDateDC.setDate((java.util.Date)MOTable.getValueAt(selRow,3));
            shipDestTxt.setText((String)MOTable.getValueAt(selRow,4));
 */
/*
			try{
				psFindDesignDescQuery.setString(1,designCodeTxt.getText());
				Vector designDescVec = BTrek.getDB().preQueryToVector(psFindDesignDescQuery);
				if(designDescVec.size() > 0){
					designDescTxt.setText(designDescVec.elementAt(0).toString());
				}
			} catch (Exception ex){
				designDescTxt.setText("");
				System.out.println(ex);
			}

            //display related production
            displayProd();
 */
        }
    }

/*
    private void displayMO(){

        try{
            MOInfoVec = BTrek.getDB().preQueryToVector(psMOSelQuery);
            MyTableModel curTM = new MyTableModel(MOInfoVec, MOColName);
            sorter = new TableSorter(curTM);
            MOTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(MOTable);

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode));
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayMO()\n"+ ex2);
        }

        MOTable.getTableHeader().setReorderingAllowed(false);
        MOTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer(SwingConstants.CENTER));

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {90,100,100,95,100};
        for(int i=0; i < widthSize.length; i++){
            column = MOTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]);

            if(i==4){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }

    }
*/
/*    
    private void displayProd(){
        int colorCol = 1;

        try{
            Vector prodInfoVec = null;
            if(MOTxt.getText().equals("")){
                prodInfoVec = new Vector();}
            else{
                psProdOrderQuery.setString(1, MOTxt.getText());
                prodInfoVec = BTrek.getDB().preQueryToVector(psProdOrderQuery);

                int RGBValue = 0;
                for(int i=0; i < prodInfoVec.size(); i++){
                    RGBValue = Integer.parseInt(((Vector)prodInfoVec.elementAt(i)).elementAt(colorCol).toString());
                    Color newColor = new Color(RGBValue);
                    ((Vector)prodInfoVec.elementAt(i)).setElementAt(newColor,colorCol);
                }
            }

            MyTableModel curTM = new MyTableModel(prodInfoVec, prodColName);
            TableSorter sorter = new TableSorter(curTM);
            prodTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(prodTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode));
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayProd()\n"+ ex2);
        }

        prodTable.getTableHeader().setReorderingAllowed(false);
        prodTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer(SwingConstants.CENTER));

        TableColumnModel tcm = prodTable.getColumnModel();
        TableColumn tc = tcm.getColumn(colorCol);
        tc.setCellRenderer(new ColorRenderer(true));

        //adjust the column width
        int [] widthSize = {150,20,150,80};
        for(int i=0; i < widthSize.length; i++){
            tc = prodTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);

            if(i==0 || i==2){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                //colRenderer.setBackground(Color.LIGHT_GRAY); //grey color
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
    }
*/
/*    
	private boolean hitMAXCount(){
		boolean exceedMaxFlag = false;
		
		String curProdCntQuery = "SELECT COUNT(Status) FROM Production WHERE STATUS='NEW'";
		
		try{
			Vector prodCntVec = BTrek.getDB().queryToVector(curProdCntQuery);
			if(prodCntVec.size() > 0){
				int prodCnt = Integer.parseInt(prodCntVec.elementAt(0).toString());
				if(prodCnt >= BTrek.MAXCOUNT){
					exceedMaxFlag = true;
				}
			}
			
		} catch (Exception ex){
			System.out.println(ex);
		}
		
		return exceedMaxFlag;
	}
*/
    private void addAction(){
        

        // first, check if the mo is selected
        if(designCodeTxt.getText().equals("")){
            // if not selected, do nothing -> quit the function
            return;
        }

/*		//check if the max count has exceeded, if so, do not allow adding
		if(hitMAXCount()){
			JOptionPane.showMessageDialog(null, "Maximum production count of "+
				String.valueOf(BTrek.MAXCOUNT) +" has reached!\n"+
				"Please remove unused or completed production via \"Complete Production\" function\n"+
				"before you can add new production.");
			return;				
		}
*/
        String confirmTxt = BTrek.getRBString("NPAddCfmMsg")+
                            "\n"+BTrek.getRBString("DESIGNCODE")+": "+designCodeTxt.getText();

        String confirmTitle = BTrek.getRBString("NPAddCfmTitle");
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

        try{
            GregorianCalendar curDate = new GregorianCalendar();
            curDate.set(Calendar.HOUR_OF_DAY, 0);
            curDate.set(Calendar.MINUTE, 0);
            curDate.set(Calendar.SECOND, 0);
            curDate.set(Calendar.MILLISECOND, 0);
            

            psaddProdQuery.setDate(5, new java.sql.Date(curDate.getTimeInMillis())); // Today Date
            psaddProdQuery.setString(6, designCodeTxt.getText()); // DesignCode

            
            String PIDValue = null;
            PIDValue = designCodeTxt.getText() + 
                           colorTxt.getText() +
                           sizeTxt.getText();
            
                psaddProdQuery.setString(1, PIDValue); // PID
                psaddProdQuery.setString(2, colorTxt.getText()); // DesignColor
                psaddProdQuery.setString(3, sizeTxt.getText()); // Size
                psaddProdQuery.setString(4, qtyTxt.getText()); // qty
                BTrek.getDB().preQueryToUpdateDB(psaddProdQuery);
            

/*            //create new production under the chosen mo
            for(int i=0; i < prodTable.getRowCount(); i++){

                // PID = DesignCode + Color + Size
                PIDValue = designCodeTxt.getText() + 
                           colorTxt.getText() +
                           sizeTxt.getText();

                psaddProdQuery.setString(1, PIDValue); // PID
                psaddProdQuery.setString(2, colorTxt.getText()); // DesignColor
                psaddProdQuery.setString(3, sizeTxt.getText()); // Size
                psaddProdQuery.setString(4, qtyTxt.getText()); // qty
                BTrek.getDB().preQueryToUpdateDB(psaddProdQuery);
            }
*/
            // update the Design status to in production
            psupdStatusQuery.setString(1, designCodeTxt.getText());
            BTrek.getDB().preQueryToUpdateDB(psupdStatusQuery);

            // refresh the MO/Prod display
            refreshAllCombo();
            refreshTextField();
//            displayMO();
//            displayProd();

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: addAction()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }

    }
    
    public void retrieveMOCB(){
             
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB     


            //refresh design CB
            resultVec = BTrek.getDB().preQueryToVector(psMOCodeCBQuery);

           if(resultVec != null){
                    if(resultVec.size() > 0){

                        MOCodeCB.setSelectedItem(resultVec.elementAt(0).toString());
                        System.out.println ("resultVec MOCB: " + MOCodeCB);
                        
                    } else{
                        MOCodeCB.getEditor().setItem("");
                        System.out.println ("resultVec no selected");
                    }
            } else{
                MOCodeCB.getEditor().setItem("");
                System.out.println ("resultVec NULL");
                }

            System.out.println ("resultVec: " + resultVec);
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        } 
    }
    
    
    public void retrieveDesignCB(){
             
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB     


            //refresh design CB
            resultVec = BTrek.getDB().preQueryToVector(psdesignCodeCBQuery);

           if(resultVec != null){
                    if(resultVec.size() > 0){
//                        for (int i=0; i<=resultVec.size(); i++)
//                            int selectedVec =
//                        Object selectedItem = 
                        designCodeCB.setSelectedItem(resultVec.elementAt(0).toString());
 //                       EmpNameTxt.setText(empNameVec.elementAt(0).toString());
                        System.out.println ("resultVec designCB: " + designCodeCB);
                        
                    } else{
                        designCodeCB.getEditor().setItem("");
                        System.out.println ("resultVec no selected");
                    }
            } else{
                designCodeCB.getEditor().setItem("");
                System.out.println ("resultVec NULL");
                }
                
//            resultModel = new DefaultComboBoxModel(resultVec);
            
//            designCodeCB.setSelectedItem(resultModel);
//            designCodeCB.setModel(resultModel);
            System.out.println ("resultVec: " + resultVec);
 //           System.out.println ("resultModel: "+ resultModel);
            
            
          
/*
            String designSelected = designCodeCB.getSelectedItem().toString();
            if(designCodeCB.getSelectedIndex() >= 0)
                BTrek.getDesignCode().selectDesign(designCodeCB.getSelectedItem().toString());
            System.out.println ("designCB search button: " + designSelected); 
*/
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        } 
    }

   private void retrieveSize(){
        try{

                Vector sizeSelVec = BTrek.getDB().preQueryToVector(pssizeCodeCBQuery);
                
                DefaultComboBoxModel sizeModel = new DefaultComboBoxModel(sizeSelVec);
                sizeCB.setModel(sizeModel);

            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
   
   private void retrieveColor(){
        try{
           
                Vector colorSelVec = BTrek.getDB().preQueryToVector(pscolorCodeCBQuery);
                
                //System.out.println("colorSelVec: "+colorSelVec);
                
                if(colorSelVec == null){
                    colorSelVec = new Vector();
                }
/*               for(int i=0; i < colorSelVec.size(); i++){
                    ColorVec.add(((Vector)colorSelVec.elementAt(i)).elementAt(0));
                    ColorRGBVec.add(((Vector)colorSelVec.elementAt(i)).elementAt(1));
                }     
*/                
                colorSelVec.clear();
                
                colorSelVec = null; //clear the colorSelVec after used
                DefaultComboBoxModel colorModel = new DefaultComboBoxModel(ColorVec);
                colorCB.setModel(colorModel);
                
                System.out.println ("ColorCB Model retrieve: "+ ColorVec);
                
                
            
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
   
   public void refreshMOCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            resultVec = BTrek.getDB().preQueryToVector(psMOCodeCBQuery);

            resultModel = new DefaultComboBoxModel(resultVec);
            MOCodeCB.setModel(resultModel);
            MOCodeCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        } 
    }
    
    public void refreshDesignCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            resultVec = BTrek.getDB().preQueryToVector(psdesignCodeCBQuery);

            resultModel = new DefaultComboBoxModel(resultVec);
            designCodeCB.setModel(resultModel);
            designCodeCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        } 
    }
    
    public void refreshSizeCB(){
        Vector resultVec = null;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            resultVec = BTrek.getDB().preQueryToVector(pssizeCodeCBQuery);
            resultModel = new DefaultComboBoxModel(resultVec);
            sizeCB.setModel(resultModel);
            sizeCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        } 
    }
    
    public void refreshColorCB(){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            ColorVec.clear();
            
//            ColorRGBVec.clear();
            //refresh design CB
            resultVec = BTrek.getDB().preQueryToVector(pscolorCodeCBQuery);
            
            for(int i=0; i < resultVec.size(); i++){
                    ColorVec.add(((Vector)resultVec.elementAt(i)).elementAt(0));
                    ColorRGBVec.add(((Vector)resultVec.elementAt(i)).elementAt(1));
                }

            resultModel = new DefaultComboBoxModel(ColorVec);
            colorCB.setModel(resultModel);
            colorCB.setSelectedIndex(-1);
            
            System.out.println ("ColorCB resultVec refresh: "+ resultVec);
            System.out.println ("ColorCB Model refresh: "+ ColorVec);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        } 
    }

/*    
    public void directLoad(String MONoSel, String designSel, String colorSel, String sizeSel){
        // modify the MONoCB to only MONOSel
        MOVec.clear();
        DesignVec.clear();
        MOVec.add(MONoSel);
        DesignVec.add(designSel);
        
        DefaultComboBoxModel MOModel = new DefaultComboBoxModel(MOVec);
        MONoCB.setModel(MOModel);
        
        //active the other Combobox
        MONoChange();
        designTxt.setText(designSel);
        
        
        //set color and size to the selected value
        try{
            colorCB.setSelectedItem(colorSel);
            sizeCB.setSelectedItem(sizeSel);
            int selIndex = colorCB.getSelectedIndex();
            if(selIndex >= 0){
                //refresh color RGB
                RGBL.setBackground(new Color(Integer.parseInt(MOColorRGBVec.elementAt(selIndex).toString())));
                
                //refresh matColor and mat RGB
//                Vector selRowVec = (Vector)MatColorVec.elementAt(selIndex);
//                matColorTxt.setText(selRowVec.elementAt(0).toString());
//                matRGBL.setBackground(new Color(Integer.parseInt(selRowVec.elementAt(1).toString())));
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
        
        //show frame
        setVisible(true);
        
        //open COM Port connection to read RFID card
        try {
            if(!BTrek.getSerialConnection().isOpen()){
                BTrek.getSerialConnection().openConnection();
            }
        } catch (Exception e) {
            //JOptionPane.showMessageDialog(null,"BundleReg: showFrame() -- open COM connection\n"+e);
            return;
        }
    }
*/    
    
    public void refreshAllCombo(){
//        refreshColorCB();
        refreshMOCB();
        refreshDesignCB();
        refreshSizeCB();
        refreshColorCB();
//        refreshShipDestCB();
//        refreshShipModeCB();
    }
    
    public void refreshTextField(){
        MOCodeTxt.setText("");
        designCodeTxt.setText("");
            designDescTxt.setText("");
            sizeTxt.setText("");
            sizeDescTxt.setText("");
            colorTxt.setText("");
            colorDescTxt.setText("");
            qtyTxt.setText("");
        
    }

    /*******************************************
     * other methods
     *******************************************/

    public void showFrame(){
        
//    	searchDesignTxt.setText("");
        refreshAllCombo();
        refreshTextField();
        //reset to refresh tables
//        displayMO();
//        displayProd();
    }


}

