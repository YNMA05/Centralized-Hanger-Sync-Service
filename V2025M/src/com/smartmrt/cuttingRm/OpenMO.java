// $Id: OpenMO.java,v 1.7 2006/07/05 01:50:12 Singapore Machinery Exp $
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
import javax.swing.text.*;
import javax.swing.event.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.io.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OpenMO extends JPanel
            implements ActionListener, ListSelectionListener, MouseListener
{
    // ----------- global variables --------
    JPanel MOPanel;
    SimpleInternalFrame MOFrame;

    JButton refreshMOButton;
    JComboBox MODisplayCB;
    JTextField searchMOTxt;//, searchDesignTxt;
    JButton searchMOButton;//, searchDesignButton;  
    
    JRadioButton MORadioButton1, MORadioButton2;
    ButtonGroup radioGrp;
    DateChooser MOStartDateDC, MOEndDateDC;

    ToolBarButton exitIconButton;
    JButton viewButton, deleteButton, closeButton;
    JButton viewDesignSeqButton;
    JButton EditData; //Fiza 310322
    JButton newCOButton;
    JButton COSumButton;

    JTable MOTable;
    TableSorter sorter;
    JScrollPane MOTableSclPane;

    MyTableModel currentTableModel;

    static int tableWidth = 600;
    static int tableHeight = 400;

    Vector MOInfoVec = new Vector();

    static java.sql.Date MOStartDate = new java.sql.Date(0);
    static java.sql.Date MOEndDate = new java.sql.Date(0);

    Vector MOListVec = new Vector();
    DefaultComboBoxModel MOListModel;

    static String MOColName [] =
        {BTrek.getRBString("TCMODate"),
         //BTrek.getRBString("TCMONo"),
         ("MONO"),
         //BTrek.getRBString("TCMODesign"),
         //BTrek.getRBString("TCMODesignDescS"),
         BTrek.getRBString("TCMOShipDateS"),
         BTrek.getRBString("TCMOShipDestS"),
         BTrek.getRBString("TCMOShipModeS"),
         BTrek.getRBString("TCMOPOS"),
         ("SO"), //Original
         //BTrek.getRBString("SalesOrder"), //Fiza Added 280122
         BTrek.getRBString("TCMOStatus"),
         BTrek.getRBString("TCRemark")};

    static Vector MOColNameVec = new Vector();

    static String MOSelQuery = "SELECT CAST(MODate AS DATETIME), MONo, "+
                              // "DesignNo, DesignDesc, "+
                               "CAST(ShipmentDate AS DATETIME), ShippingDest, ShippingMode, "+
                               "PONo, SALESORDER, Status, MORemark "+
                               "FROM mo WHERE MODate >=? AND MODate <=? ORDER BY MODate DESC";

    static String MODelQuery = "DELETE FROM mo WHERE MONo=?";
   /* static String MOMatDelQuery = "DELETE FROM momaterialpart WHERE MONo=?";
    static String MOSubPartDelQuery = "DELETE FROM momaterialsubpart WHERE MONo=?";
    static String MOSizeDelQuery = "DELETE FROM mosize WHERE MONo=?";
    static String MOColorDelQuery = "DELETE FROM mocolor WHERE MONo=?";
    static String MOMatColorDelQuery = "DELETE FROM momaterialcolor WHERE MONo=?";*/
    static String MOQttyDelQuery = "DELETE FROM moquantity WHERE MONo=?";
    static String MOProdDelQuery = "DELETE FROM production WHERE MONo=?";
/*
    static String CODelQuery = "DELETE FROM co WHERE MONo=?";
    static String COSizeDelQuery = "DELETE FROM cosizeratio WHERE MONo=?";
    static String COLayerDelQuery = "DELETE FROM colayer WHERE MONo=?";
    static String COBundleDelQuery = "DELETE FROM cobundle WHERE MONo=?";
*/
    static PreparedStatement psMOSelQuery;

    static PreparedStatement psMODelQuery;
   /* static PreparedStatement psMOMatDelQuery;
    static PreparedStatement psMOSubPartDelQuery;
    static PreparedStatement psMOSizeDelQuery;
    static PreparedStatement psMOColorDelQuery;
    static PreparedStatement psMOMatColorDelQuery;*/
    static PreparedStatement psMOQttyDelQuery;
    static PreparedStatement psMOProdDelQuery;

   /* static PreparedStatement psCODelQuery;
    static PreparedStatement psCOSizeDelQuery;
    static PreparedStatement psCOLayerDelQuery;
    static PreparedStatement psCOBundleDelQuery;*/
    ViewMODesignSeq viewDSeqFrame;
    ViewMODetails viewMoseqFrame; //Fiza 010422

    public OpenMO(){
        super(new BorderLayout());

        for(int i=0; i < MOColName.length; i++){
            MOColNameVec.add(MOColName[i]);
        }

        initPreparedStatement();

        MOPanel = this;
        createContent();
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psMOSelQuery = BTrek.getMasterDB().getPreStat(MOSelQuery);
            psMODelQuery = BTrek.getMasterDB().getPreStat(MODelQuery);
          /*  psMOMatDelQuery = BTrek.getMasterDB().getPreStat(MOMatDelQuery);
            psMOSubPartDelQuery = BTrek.getMasterDB().getPreStat(MOSubPartDelQuery);
            psMOSizeDelQuery = BTrek.getMasterDB().getPreStat(MOSizeDelQuery);
            psMOColorDelQuery = BTrek.getMasterDB().getPreStat(MOColorDelQuery);
            psMOMatColorDelQuery = BTrek.getMasterDB().getPreStat(MOMatColorDelQuery);*/
            psMOQttyDelQuery = BTrek.getMasterDB().getPreStat(MOQttyDelQuery);
            psMOProdDelQuery = BTrek.getMasterDB().getPreStat(MOProdDelQuery);
          /*  psCODelQuery = BTrek.getMasterDB().getPreStat(CODelQuery);
            psCOSizeDelQuery = BTrek.getMasterDB().getPreStat(COSizeDelQuery);
            psCOLayerDelQuery = BTrek.getMasterDB().getPreStat(COLayerDelQuery);
            psCOBundleDelQuery = BTrek.getMasterDB().getPreStat(COBundleDelQuery);*/
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void createContent(){
        MOFrame = new SimpleInternalFrame(BTrek.getRBString("MOOpenTitle"));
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
        MOFrame.setContent(createMOPanel());

        MOPanel.add(MOFrame, BorderLayout.CENTER);
    }

    private JPanel createMOPanel(){
        // ---- initialise button -----
        String viewIconPath = BTrek.getIconPath()+"16x16/viewdetail.png";
        ImageIcon viewIcon = new ImageIcon(viewIconPath);
        viewButton = new JButton(BTrek.getRBString("ViewDetailsButton"), viewIcon);
        viewButton.addActionListener(this);

        String COSumIconPath = BTrek.getIconPath()+"16x16/cosum.png";
        ImageIcon COSumIcon = new ImageIcon(COSumIconPath);
        COSumButton = new JButton(BTrek.getRBString("MOCOSumButton"), COSumIcon);
        COSumButton.addActionListener(this);
        COSumButton.setEnabled(false);

	//viewDesignSeqButton = new JButton(BTrek.getRBString("MOViewDesignSeqButton"));
	//viewDesignSeqButton.addActionListener(this);
        EditData = new JButton("Edit Records"); //Fiza 310322 Edit Quantity
        EditData.addActionListener(this); //Fiza 310322 Edit Quantity

        String delIconPath = BTrek.getIconPath()+"16x16/delete.png";
        ImageIcon delIcon = new ImageIcon(delIconPath);
        deleteButton = new JButton(BTrek.getRBString("DelButton"), delIcon);
        deleteButton.addActionListener(this);

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);

        String refreshIconPath = BTrek.getIconPath()+"16x16/refresh2.png";
        ImageIcon refreshIcon = new ImageIcon(refreshIconPath);
        refreshMOButton = new JButton(BTrek.getRBString("RefreshButton"),refreshIcon);
        refreshMOButton.addActionListener(this);

        MODisplayCB = new JComboBox(new String[]{
                                        BTrek.getRBString("MOOpen30Days"),
                                        BTrek.getRBString("MOOpen3Months"),
                                        BTrek.getRBString("MOOpen6Months")});

        MODisplayCB.setEditable(false);
        MODisplayCB.addActionListener(this);
		
        searchMOTxt = new JTextField();
        searchMOTxt.addActionListener(this);

        //searchDesignTxt = new JTextField();
       // searchDesignTxt.addActionListener(this);

        searchMOButton = new JButton(BTrek.getRBString("SearchButton"));
        searchMOButton.addActionListener(this);

       // searchDesignButton = new JButton(BTrek.getRBString("SearchButton"));
       // searchDesignButton.addActionListener(this);
		

        MORadioButton1 = new JRadioButton(BTrek.getRBString("Since"));
        MORadioButton2 = new JRadioButton(BTrek.getRBString("From"));
        radioGrp = new ButtonGroup();
        radioGrp.add(MORadioButton1);
        radioGrp.add(MORadioButton2);
        MORadioButton1.setSelected(true);

        MOStartDateDC = new DateChooser();
        MOEndDateDC = new DateChooser();
        MOStartDateDC.addSelectableComponent(MORadioButton2);
        MOEndDateDC.addSelectableComponent(MORadioButton2);

        // ---- create MO search and view panel --------
        FormLayout MODisplayForm = new FormLayout("10dlu, R:P, 8dlu, P, 3dlu, 80dlu, 3dlu, P, 3dlu 80dlu, 10dlu",
                                   "5dlu, P, 2dlu, P, 5dlu");
        PanelBuilder MODisplayBuilder = new PanelBuilder(MODisplayForm);
        CellConstraints cc = new CellConstraints();

        MODisplayBuilder.addTitle(BTrek.getRBString("MOOpenShowMO"), cc.xy(2,2));
        MODisplayBuilder.add(ButtonBarFactory.buildCenteredBar(refreshMOButton), cc.xy(2,4));
        MODisplayBuilder.add(MORadioButton1, cc.xy(4,2));
        MODisplayBuilder.add(MODisplayCB, cc.xy(6,2));
        MODisplayBuilder.add(MORadioButton2, cc.xy(4,4));
        MODisplayBuilder.add(MOStartDateDC, cc.xy(6,4));
        MODisplayBuilder.addLabel(BTrek.getRBString("To"), cc.xy(8,4));
        MODisplayBuilder.add(MOEndDateDC, cc.xy(10,4));
        MODisplayBuilder.getPanel().setBorder(new MatteBorder(0,0,1,1, Color.LIGHT_GRAY));

        FormLayout MOSearchForm = new FormLayout("10dlu, P, 4dlu, 80dlu, 4dlu, P, 10dlu", "5dlu, P, 2dlu, P, 5dlu");
        PanelBuilder MOSearchBuilder = new PanelBuilder(MOSearchForm);
        MOSearchBuilder.addTitle(BTrek.getRBString("MONo"), cc.xy(2,2));
        MOSearchBuilder.add(searchMOTxt, cc.xy(4,2));
        MOSearchBuilder.add(searchMOButton, cc.xy(6,2));

        //MOSearchBuilder.addTitle(BTrek.getRBString("DDBDesignCode"), cc.xy(2,4));
       // MOSearchBuilder.add(searchDesignTxt, cc.xy(4,4));
       // MOSearchBuilder.add(searchDesignButton, cc.xy(6,4));

        MOSearchBuilder.getPanel().setBorder(new MatteBorder(0,0,1,0, Color.LIGHT_GRAY));

        FormLayout MODisplaySearchForm = new FormLayout("P,F:P:G", "F:P:G");
        PanelBuilder MODisplaySearchBuilder = new PanelBuilder(MODisplaySearchForm);
        MODisplaySearchBuilder.add(MODisplayBuilder.getPanel(), cc.xy(1,1));
        MODisplaySearchBuilder.add(MOSearchBuilder.getPanel(), cc.xy(2,1));
        // ---- create table ----------
        MOTable = new JTable();
        ListSelectionModel MOLSM = MOTable.getSelectionModel();
        MOLSM.addListSelectionListener(this);
        MOTable.addMouseListener(this);

        MOTableSclPane = new JScrollPane(MOTable);
        MOTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        MOTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        MOTableSclPane.setBorder(new MatteBorder(0,0,1,0,
                                 Color.LIGHT_GRAY));

        MOTableSclPane.getViewport().setBackground(Color.WHITE);
        // ---------- create button bar --------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(viewButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(COSumButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();        
        //buttonBuilder.addFixedNarrow(viewDesignSeqButton);
        //buttonBuilder.addUnrelatedGap();
        //buttonBuilder.addUnrelatedGap();        
        buttonBuilder.addFixedNarrow(EditData); //Fiza 310322 Edit Quantity
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(deleteButton);
        buttonBuilder.addGlue();
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);

        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,10,8,10));
        // ----------- put table and button together ---------
        JPanel MOPane = new JPanel(new BorderLayout());
        MOPane.add(MODisplaySearchBuilder.getPanel(), BorderLayout.NORTH);
        MOPane.add(MOTableSclPane, BorderLayout.CENTER);
        MOPane.add(buttonBar, BorderLayout.SOUTH);

        return MOPane;
    }

    //creating color table after
    public void createMOTable(){
        try{
            if(MORadioButton1.isSelected()){
                //Connection connect = DriverManager.getConnection("jdbc:sqlserver://localhost;databaseName=ONLINE_GLOBALDB; user=sa; password=1234;"); 
                //String sql = "SELECT * FROM MO";
                //PreparedStatement pst=connect.prepareStatement(sql);
                //ResultSet rs;
                //rs=pst.executeQuery();
            //while (rs.next()){    
                int selectedIndex = MODisplayCB.getSelectedIndex();
                GregorianCalendar curDate = new GregorianCalendar();
                MOEndDate.setTime(curDate.getTimeInMillis());

                switch (selectedIndex){
                case 0: curDate.add(Calendar.DAY_OF_MONTH, -30); 
                    break;
                case 1: curDate.add(Calendar.MONTH, -3);
                    curDate.set(Calendar.DAY_OF_MONTH, 1);
                    break;
                case 2: curDate.add(Calendar.MONTH, -6);
                    curDate.set(Calendar.DAY_OF_MONTH, 1);
                    break;
                default: curDate.add(Calendar.DAY_OF_MONTH, -30); 
                    break;
                }
                //reset the time to the begining of the day for the start time
                curDate.set(Calendar.HOUR_OF_DAY, 0); //reset the time to 0:00
                curDate.set(Calendar.MINUTE, 0);
                MOStartDate.setTime(curDate.getTimeInMillis());
            }
            //}
            else{
                if(MOStartDateDC.getDate() == null){
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("MOOpenErrNoStartDate"), BTrek.getRBString("Message"), 1);
                    return;
                }
                else if (MOEndDateDC.getDate() == null){
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("MOOpenErrNoEndDate"), BTrek.getRBString("Message"), 1);
                    return;
                }

                GregorianCalendar startDate = new GregorianCalendar();
                GregorianCalendar endDate = new GregorianCalendar();
                startDate.setTime(MOStartDateDC.getDate());
                endDate.setTime(MOEndDateDC.getDate());

                startDate.set(Calendar.HOUR_OF_DAY, 0); //reset the time to 0:00
                startDate.set(Calendar.MINUTE, 0);

                endDate.set(Calendar.HOUR_OF_DAY, 0); //reset the time to the next day at 0:00
                endDate.set(Calendar.MINUTE, 0);
                endDate.add(Calendar.DAY_OF_MONTH, +1);

                if(endDate.getTimeInMillis() < startDate.getTimeInMillis()){
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("MOOpenErrDateInvalid"), BTrek.getRBString("Message"), 1);
                    return;
                }
                MOStartDate.setTime(startDate.getTimeInMillis());
                MOEndDate.setTime(endDate.getTimeInMillis());
            }
            psMOSelQuery.setDate(1, MOStartDate);
            psMOSelQuery.setDate(2, MOEndDate);
            Vector MOSelVec = BTrek.getMasterDB().preQueryToVector(psMOSelQuery);

            currentTableModel = new MyTableModel(MOSelVec, MOColNameVec);
            sorter = new TableSorter(currentTableModel);
            MOTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(MOTable);

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
        //adjust the width
       int [] width = {80,100,90,80,60,90,100,50,150};
        TableColumn column = null;
        for(int i=0; i < MOTable.getColumnCount(); i++){
            column = MOTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
        }
        // set other properties
        MOTable.setDefaultRenderer(Object.class, new MOTableCellRenderer());
        //MOTable.setDefaultRenderer(java.util.Date.class, new MOTableCellRenderer());
        MOTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer());
        MOTable.getTableHeader().setReorderingAllowed(false);
        MOTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
            BTrek.removeContent(MOPanel);
        }
        else if (source == refreshMOButton){
            createMOTable();
        }
	else if (source == searchMOTxt || source == searchMOButton){
            //bring about the sort of the table on MONo column - such that it is sorted with the smaller string on top			
            sorter.sortByColumn(1);
            SMCUtility.searchTable(searchMOTxt.getText().trim(), 1, MOTableSclPane);
        }
		//else if (source == searchDesignTxt || source == searchDesignButton){
			//bring about the sort of the table on Design column - such that it is sorted with the smaller string on top			
		//	sorter.sortByColumn(2);
		//	SMCUtility.searchTable(searchDesignTxt.getText().trim(), 2, MOTableSclPane);
        //}
        else if (source == viewButton){
            int selectedRow = MOTable.getSelectedRow();
            //DebugLog("OpenMO.java(viewButton),Open MO Details 1, " +selectedRow+ "\n");  
            if(selectedRow < 0){
                JOptionPane.showMessageDialog(null, BTrek.getRBString("MOOpenErrSelMsg"), BTrek.getRBString("Message"), 1);
            }
            else{
                viewEditMO(selectedRow);
                //DebugLog("OpenMO.java(viewButton),Open MO Details 2 \n");  
            }
        }
        else if(source == COSumButton){
            COSummaryAction();
        }
        else if (source == deleteButton){
            deleteAction();
        }
        else if (source == MODisplayCB){
            MORadioButton1.setSelected(true);
            createMOTable();
        }
        else if (source == viewDesignSeqButton){
       // 	//check if table row is selected
        	int selRow = MOTable.getSelectedRow();
        	if(selRow >= 0){
	        	if(viewDSeqFrame == null){
    	    		viewDSeqFrame = new ViewMODesignSeq();
        		}
	        	viewDSeqFrame.showFrame(MOTable.getValueAt(selRow,1).toString(),
        					MOTable.getValueAt(selRow,2).toString(),
        					MOTable.getValueAt(selRow,3).toString());
    	    }
        }
        //Fiza EditRecord Started 310322
         else if (source == EditData){
        	//check if table row is selected
        	int selRow = MOTable.getSelectedRow();
        	if(selRow >= 0){
	        	if(viewMoseqFrame == null){
    	    		viewMoseqFrame = new ViewMODetails();
        		}
	        	viewMoseqFrame.showFrame1(MOTable.getValueAt(selRow,1).toString());
    	    }
        }
        //Fiza EditRecord Ended 310322
    }

    private void viewEditMO(int selectedRow){
        MOInfoVec.clear();

        for(int i=0; i < MOTable.getColumnCount(); i++){
            MOInfoVec.add(MOTable.getValueAt(selectedRow,i));
            //DebugLog("OpenMO.java(viewButton),View Edit MO 1, \n");  
        }
        BTrek.getEditMO().setMOInfo(MOInfoVec);
        //DebugLog("OpenMO.java(viewButton),View Edit MO 2, \n");  
        BTrek.getEditMO().showFrame();
        //DebugLog("OpenMO.java(viewButton),View Edit MO 3, \n");  
        BTrek.removeContent(MOPanel);
        //DebugLog("OpenMO.java(viewButton),View Edit MO 4, \n");  
        BTrek.addContent((JPanel)BTrek.getEditMO());
        //DebugLog("OpenMO.java(viewButton),View Edit MO 5, \n");  
    }

    private void createNewCO(int selectedRow){
        MOInfoVec.clear();
        for(int i=0; i < MOTable.getColumnCount(); i++){
            MOInfoVec.add(MOTable.getValueAt(selectedRow,i));
        }
//        BTrek.getCOSummary().setMOInfo(MOInfoVec);
//        BTrek.getCOSummary().showFrame();
//        BTrek.getCO().setMOInfo(MOInfoVec);
//        BTrek.getCO().showFrame();
//        BTrek.getCO().setParentPane(MOPanel);
        BTrek.removeContent(MOPanel);
       // BTrek.addContent((JPanel)BTrek.getCO());
    }

    private void viewCOSummary(int selectedRow){
        MOInfoVec.clear();
        for(int i=0; i < MOTable.getColumnCount(); i++){
            MOInfoVec.add(MOTable.getValueAt(selectedRow,i));
        }
//        BTrek.getCOSummary().setMOInfo(MOInfoVec);
//        BTrek.getCOSummary().showFrame();
        BTrek.removeContent(MOPanel);
     //   BTrek.addContent((JPanel)BTrek.getCOSummary());
    }

    private void deleteAction(){
        //Display the selected row in the edit form
        int [] selectedRows = MOTable.getSelectedRows();
        if (selectedRows.length <= 0){
            JOptionPane.showMessageDialog(null,
                                          BTrek.getRBString("MOOpenErrSelDelMsg"), BTrek.getRBString("Message"), 1);
        }
        else {
            String confirmTxt = BTrek.getRBString("MOOpenDelCfmMsg")+"\n"+
                                BTrek.getRBString("MOOpenDelRelated");

            String confirmTitle = BTrek.getRBString("DelConfirmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;

            int selectedValue = JOptionPane.showConfirmDialog(null,
                                confirmTxt,
                                confirmTitle,
                                optionType,
                                msgType);
            if(selectedValue == 0){
                try{
                    for(int i=0; i < selectedRows.length; i++){
                        //System.out.println("SelectedRow: "+selectedRows[i]);

                        String MONoValue = MOTable.getValueAt(selectedRows[i], 1).toString();

                        psMODelQuery.setString(1,MONoValue);
                       /* psMOMatDelQuery.setString(1,MONoValue);
                        psMOSubPartDelQuery.setString(1,MONoValue);
                        psMOSizeDelQuery.setString(1,MONoValue);
                        psMOColorDelQuery.setString(1,MONoValue);
                        psMOMatColorDelQuery.setString(1,MONoValue);*/
                        psMOQttyDelQuery.setString(1,MONoValue);
                        psMOProdDelQuery.setString(1,MONoValue);

                       /* psCODelQuery.setString(1,MONoValue);
                        psCOSizeDelQuery.setString(1,MONoValue);
                        psCOLayerDelQuery.setString(1,MONoValue);
                        psCOBundleDelQuery.setString(1,MONoValue);*/

                        BTrek.getMasterDB().preQueryToUpdateDB(psMODelQuery);
                       /* BTrek.getMasterDB().preQueryToUpdateDB(psMOMatDelQuery);
                        BTrek.getMasterDB().preQueryToUpdateDB(psMOSubPartDelQuery);
                        BTrek.getMasterDB().preQueryToUpdateDB(psMOSizeDelQuery);
                        BTrek.getMasterDB().preQueryToUpdateDB(psMOColorDelQuery);
                        BTrek.getMasterDB().preQueryToUpdateDB(psMOMatColorDelQuery);*/
                        BTrek.getMasterDB().preQueryToUpdateDB(psMOQttyDelQuery);

                       /* BTrek.getMasterDB().preQueryToUpdateDB(psCODelQuery);
                        BTrek.getMasterDB().preQueryToUpdateDB(psCOSizeDelQuery);
                        BTrek.getMasterDB().preQueryToUpdateDB(psCOLayerDelQuery);
                        BTrek.getMasterDB().preQueryToUpdateDB(psCOBundleDelQuery);*/
                        BTrek.getMasterDB().preQueryToUpdateDB(psMOProdDelQuery);
                    }
                } catch (SQLException sqle){
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                }
                createMOTable();
            }
        }
    }

    private boolean NoProdRecordChk(String MONo){
		boolean rtnValue = true;
		try {
//			String prevRec = "Select Count(E.ProdID) from "+
//				"EWL E, Production P where P.MONo='"+MONo+"' AND E.ProdID=P.ProdID";
			
			String curRec = "Select Count(E.ProdID) from "+
				"EWL E, Production P where P.MONo='"+MONo+"' AND E.ProdID=P.ProdID";
			
			//Vector prevRecVec = BTrek.getMasterDB().queryToVector(prevRec);
			Vector curRecVec = BTrek.getMasterDB().queryToVector(curRec);
			
//			if(prevRecVec != null){
//				if(prevRecVec.size() > 0){
//					int rowCnt = Integer.parseInt(prevRecVec.elementAt(0).toString());
//					if(rowCnt > 0){
//						rtnValue = false;
//					}
//				}			
//			}	  
			
			if(curRecVec != null){
				if(curRecVec.size() > 0){
					int rowCnt = Integer.parseInt(curRecVec.elementAt(0).toString());
					if(rowCnt > 0){
						rtnValue = false;
					}
				}			
			}	  
		} catch (Exception ex){
			System.out.println(ex);
			rtnValue = false;
		}
		return rtnValue;
	}
    /********************************************
     * ListSelectionListenter -- MO Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        int selectedRow;

        ListSelectionModel lsm = (ListSelectionModel)le.getSource();

        if(le.getValueIsAdjusting()) {
            //System.out.println("values is changing");
            return;
        }
        if(lsm.isSelectionEmpty()) {
            //JOptionPane.showMessageDialog(null,"no row is selected");
        }
        else {
            //Display the selected row in the edit form
            selectedRow = MOTable.getSelectedRow();

            //check if the status of the MO is new, if so allows the delete button to be used
            int statusCol = 7;
            int MONoCol = 1;
            String status = MOTable.getValueAt(selectedRow, statusCol).toString();
            if(status.equals("NEW")){
                deleteButton.setEnabled(true);
                viewButton.setEnabled(true);
                //viewDesignSeqButton.setEnabled(true);
            }
            else if(status.equals("PROD")){ 
                deleteButton.setEnabled(false);
                viewButton.setEnabled(true);
                //viewDesignSeqButton.setEnabled(true);
            }    
            else{
                deleteButton.setEnabled(false);
                viewButton.setEnabled(false);
                //viewDesignSeqButton.setEnabled(false);
            }
        }
    }

    /********************************************
     * MouseListenter -- MO Table
     *
     ********************************************/

    public void mouseClicked(MouseEvent e){
        Object source = e.getSource();
        if(source == MOTable){
            if (e.getClickCount()==2) {
        		int selRow = MOTable.getSelectedRow();
                        String MOstatus = MOTable.getValueAt(selRow, 7).toString();
        		if(selRow >= 0){                
                            if(MOstatus.equals("NEW") || MOstatus.equals("PROD")){
                                viewEditMO(selRow);
                            }
            	}
            }
        }
    }
    public void mouseEntered(MouseEvent e){
    }

    public void mouseExited(MouseEvent e){
    }

    public void mousePressed(MouseEvent e){
    }

    public void mouseReleased(MouseEvent e){
    }
    /*******************************************
     * other methods
     *******************************************/

    public void showFrame(){
    	searchMOTxt.setText("");
    	//searchDesignTxt.setText("");
        //reset to refresh tables
        createMOTable();
        deleteButton.setEnabled(false);
    }

    public void newCOAction(){
        int selectedRow = MOTable.getSelectedRow();
        if(selectedRow < 0){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("MOOpenErrSelMsg"), BTrek.getRBString("Message"), 1);
        }
        else{
            createNewCO(selectedRow);
        }
    }

    public void COSummaryAction(){
        int selectedRow = MOTable.getSelectedRow();
        if(selectedRow < 0){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("MOOpenErrSelMsg"), BTrek.getRBString("Message"), 1);
        }
        else{
            viewCOSummary(selectedRow);
        }
    }
}
// subclass that is used to change the background of the cell in the JTable

class MOTableCellRenderer
    extends DefaultTableCellRenderer {

    static DateFormat formatter = new SimpleDateFormat ("dd/MM/yyyy");

    public void setValue(Object value) {
        if(value == null){
            //System.out.println("Null Object");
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

        if(!isSelected){
            if((row % 2) == 1){
                cell.setBackground(new Color(250,250,205));
                cell.setForeground(Color.BLACK);
            }

            else {
                cell.setBackground(Color.WHITE);
                cell.setForeground(Color.BLACK);
            }
        }

        if(column == 0 || column == 4 || column == 5 || column == 6 || column == 9){
            this.setHorizontalAlignment(SwingConstants.CENTER);
        }
        else{
            this.setHorizontalAlignment(SwingConstants.LEFT);
        }
        return cell;
    }
}
//Fiza create New Edit Quantity in MO Details: started 010422
class ViewMODetails extends JFrame 
implements ActionListener,WindowListener,TableModelListener 
{
    JButton editButton1;
    JButton closeButton1;
    JButton updButton1, cancelButton1;
    
    JTextField MONoTxt1;
    //JTextField DesignCodeTxt;
    //JTextField DesignDescTxt;
    Container mainpane = getContentPane();
    
    int tableWidth = 800; //ori 600
    int tableHeight = 400; 

    JTable seqTable1;
    MyTableModel seqTM1;

    Vector colNameVec;
    
    public ViewMODetails() {
        super("Edit MO Quantity");
        this.addWindowListener(this);        
		
        colNameVec = new Vector();
        colNameVec.add(BTrek.getRBString("TCDSDBSeq"));
        colNameVec.add("Color");
        colNameVec.add("SetID");
        colNameVec.add("SetSize");
        colNameVec.add("ArticleSize");
        colNameVec.add("Article");
        colNameVec.add("Design");
        colNameVec.add("Quantity");
		
        createContent1();
        pack();
        
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);        
    }
    private void createContent1(){
    	MONoTxt1 = new JTextField();
    	//DesignCodeTxt = new JTextField();
    	//DesignDescTxt = new JTextField();
    	
    	MONoTxt1.setEditable(false);
    	//DesignCodeTxt.setEditable(false);
    	//DesignDescTxt.setEditable(false);   
    	
    	editButton1 = new JButton("Edit Quantity");
    	closeButton1 = new JButton(BTrek.getRBString("CloseButton"));
        updButton1 = new JButton(BTrek.getRBString("UpdButton"));
        cancelButton1 = new JButton(BTrek.getRBString("CancelButton")); 	
   		
   	editButton1.addActionListener(this);
    	closeButton1.addActionListener(this);
        updButton1.addActionListener(this);
        cancelButton1.addActionListener(this);
        seqTable1 = new JTable(){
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

        JScrollPane seqTableSclPane = new JScrollPane(seqTable1);
        seqTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        seqTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        seqTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                 Color.LIGHT_GRAY));

        seqTableSclPane.getViewport().setBackground(Color.WHITE);
   		// ---------- create button bar --------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(editButton1);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(updButton1);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(cancelButton1);
        buttonBuilder.addGlue();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(closeButton1);

        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(0,10,0,10));
    	
    	FormLayout designseqForm = new FormLayout("10dlu, P, 4dlu, F:P:G, 10dlu", 
    										   "5dlu, P, 3dlu, P, 3dlu, P, 5dlu, F:P:G, 5dlu, P, 5dlu");
        PanelBuilder designseqFormBuilder = new PanelBuilder(designseqForm);
        CellConstraints cc = new CellConstraints();

        designseqFormBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        designseqFormBuilder.add(MONoTxt1, cc.xy(4,2));
        //designseqFormBuilder.addLabel(BTrek.getRBString("DDBDesignCode"), cc.xy(2,4));
        //designseqFormBuilder.add(DesignCodeTxt, cc.xy(4,4));
        //designseqFormBuilder.addLabel(BTrek.getRBString("DDBDesc"), cc.xy(2,6));
        //designseqFormBuilder.add(DesignDescTxt, cc.xy(4,6));
        designseqFormBuilder.add(seqTableSclPane, cc.xywh(1,8,5,1));
        designseqFormBuilder.add(buttonBuilder.getPanel(), cc.xywh(1,10,5,1));
        getContentPane().add(designseqFormBuilder.getPanel(), BorderLayout.CENTER);		    		
    }
    private void displayTable1(){
            Vector rowDataVec = getDesignSeqVec1(MONoTxt1.getText());

            seqTM1= new MyTableModel(rowDataVec, colNameVec);
            seqTM1.addTableModelListener(this);

            seqTable1.setModel(seqTM1);
            formatDesignSeqTable1();
    }
    private void formatDesignSeqTable1(){
        seqTable1.getTableHeader().setReorderingAllowed(false);
        seqTable1.setRowSelectionAllowed(true);

        //adjust the column width
        int [] widthSize = {30,75,75,75,75,75,75,30};
        for(int i=0; i < seqTable1.getColumnCount(); i++){
            TableColumn tc = seqTable1.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);

            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setBackground(Color.LIGHT_GRAY); //grey color
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i == 1 || i==2 || i==3 || i==4 || i==5 || i==6){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
    }
    //private void setInput1(String MONo, String DesignCode, String DesignDesc){
    private void setInput1(String MONo){
            MONoTxt1.setText(MONo);
            //DesignCodeTxt.setText(DesignCode);
            //DesignDescTxt.setText(DesignDesc);
    }
//Fiza start added 280122
    private void DebugLog(String strMsg) { //added by fiza 161121 //Edit by Yuha 16 01 2026
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
try {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");

        LocalDateTime now = LocalDateTime.now();
        String strDate = dtf.format(now);
        String strDateTime = dtf2.format(now);

        // Log folder
        String logDir = "D:\\V20Logs";
        Path logPath = Paths.get(logDir);

        // Create folder if not exist
        Files.createDirectories(logPath);

        // Log file per day
        String fileName = "DebugLog_" + strDate + ".txt";
        Path filePath = logPath.resolve(fileName);

        String fullMsg = strDateTime + "    " + strMsg + System.lineSeparator();

        Files.write(
            filePath,
            fullMsg.getBytes(),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );

    } catch (IOException e) {
        e.printStackTrace();
    }

    } //added by fiza 161121
    //Fiza end added 280122    
   private Vector getDesignSeqVec1(String MO){
       String DesignSeqSelQuery = "SELECT DESIGNCOLOR, SETID, SETSIZE, ARTICLESIZE, ARTICLEID, DESIGNID, ORDERQTTY "+
                               "FROM MOQUANTITY WHERE MONO = ?";
       
       PreparedStatement psDesignSeqSelQuery;
       
       Vector seqVec = new Vector();
       try{
               psDesignSeqSelQuery = BTrek.getMasterDB().getPreStat(DesignSeqSelQuery);
               psDesignSeqSelQuery.setString(1,MO);
               Vector Sel_DesignSeqVec = BTrek.getMasterDB().preQueryToVector(psDesignSeqSelQuery);

               int seqCnt = 1;

               for(int i=0; i < Sel_DesignSeqVec.size(); i++){
                Vector row = (Vector)Sel_DesignSeqVec.elementAt(i);   
                Integer indexValue = new Integer(seqCnt);
                String COLOR = row.elementAt(0).toString(); 
                String SETID = row.elementAt(1).toString();  
                String SETSIZE = row.elementAt(2).toString();  
                String ARTICLESIZE = row.elementAt(3).toString();  
                String ARTICLEID = row.elementAt(4).toString();  
                String DESIGNID = row.elementAt(5).toString();  
                String QUANTITY = row.elementAt(6).toString(); 

                Vector newRow = new Vector();
                newRow.add(indexValue);
                newRow.add(COLOR);
                newRow.add(SETID);
                newRow.add(SETSIZE);
                newRow.add(ARTICLESIZE);
                newRow.add(ARTICLEID);
                newRow.add(DESIGNID);
                newRow.add(QUANTITY);
                seqVec.add(newRow);

                seqCnt++;
               }
	       } catch (Exception ex){
	  	JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
	       }
	       return seqVec;
	}
   public void updateDB1()
        {
	String confirmTxt = ("Are you sure you want to update the OrderQuantity?");
        String confirmTitle = BTrek.getRBString("UpdConfirmTitle");
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;

        int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                            optionType, msgType);
        if(selectedValue != 0)
        {
            //if not yes, return
            return;
        }
        String updOpCodePcsRateQuery = "UPDATE MOQUANTITY SET ORDERQTTY = ? "+
                                       "WHERE MONO=? AND DESIGNCOLOR=? AND SETID=? AND SETSIZE=? AND ARTICLESIZE=? AND ARTICLEID=? AND DESIGNID=?";
        //option 1 is using all 5 items together in condition, option 2 using SIZES for setid, setsize, articlesize, articleid, designid
        String updDesignSeqQuery = "UPDATE BKPRODUCTION SET ORDERQTTY=? "+
                                   "WHERE MONO=? AND DESIGNCOLOR=? AND SETID=? AND SETSIZE=? AND ARTICLESIZE=? AND DESIGNNO=? AND DESIGNID=? ";

        PreparedStatement psUpdOpCodePcsRateQuery;
        PreparedStatement psUpdDesignSeqQuery;
		
        String Query = null;
        String COLOR_Value, SETID_Value, SETSIZE_Value, ARTICLESIZE_Value, ARTICLEID_Value, DESIGNID_Value, QTY_Value;

        int rowCount=seqTable1.getRowCount();

        try{
        	psUpdOpCodePcsRateQuery = BTrek.getMasterDB().getPreStat(updOpCodePcsRateQuery);
                psUpdDesignSeqQuery = BTrek.getMasterDB().getPreStat(updDesignSeqQuery);

                if(rowCount == 0){
                   return;
                }
                else
                {
                for(int i=0; i<rowCount; i++){
                    COLOR_Value= new String(seqTable1.getValueAt(i,1).toString());
                    SETID_Value= new String(seqTable1.getValueAt(i,2).toString());
                    SETSIZE_Value= new String(seqTable1.getValueAt(i,3).toString());
                    ARTICLESIZE_Value= new String(seqTable1.getValueAt(i,4).toString());
                    ARTICLEID_Value= new String(seqTable1.getValueAt(i,5).toString());
                    DESIGNID_Value= new String(seqTable1.getValueAt(i,6).toString());
                    QTY_Value= new String(seqTable1.getValueAt(i,7).toString());

		    //check the data is valid
		    int qty = Integer.parseInt(QTY_Value);

                     psUpdDesignSeqQuery.setInt(1,qty);        
                     psUpdDesignSeqQuery.setString(2,MONoTxt1.getText());   
                     psUpdDesignSeqQuery.setString(3,COLOR_Value);
                     psUpdDesignSeqQuery.setString(4,SETID_Value);
                     psUpdDesignSeqQuery.setString(5,SETSIZE_Value);
                     psUpdDesignSeqQuery.setString(6,ARTICLESIZE_Value);
                     psUpdDesignSeqQuery.setString(7,ARTICLEID_Value);
                     psUpdDesignSeqQuery.setString(8,DESIGNID_Value);
                     BTrek.getMasterDB().preQueryToUpdateDB(psUpdDesignSeqQuery);
                                        
                     psUpdOpCodePcsRateQuery.setInt(1,qty);
                     psUpdOpCodePcsRateQuery.setString(2,MONoTxt1.getText());   
                     psUpdOpCodePcsRateQuery.setString(3,COLOR_Value);
                     psUpdOpCodePcsRateQuery.setString(4,SETID_Value);
                     psUpdOpCodePcsRateQuery.setString(5,SETSIZE_Value);
                     psUpdOpCodePcsRateQuery.setString(6,ARTICLESIZE_Value);
                     psUpdOpCodePcsRateQuery.setString(7,ARTICLEID_Value);
                     psUpdOpCodePcsRateQuery.setString(8,DESIGNID_Value);
                     BTrek.getMasterDB().preQueryToUpdateDB(psUpdOpCodePcsRateQuery);
                }
            }
        }
        catch (Exception ex){
            System.err.println(ex);
        }
    }
   private void editMode1(boolean edit){
		//turn on/off button accordingly
		editButton1.setEnabled(!edit);
   		updButton1.setEnabled(edit);
   		cancelButton1.setEnabled(edit);
   		
   		//allow table to be editable at PcsRate and SAM column
   		if(edit){
	   		seqTM1.setStartEditColumn(3, true);
   		}
   		else{
	   		seqTM1.setStartEditColumn(3, false);
	   		displayTable1(); //refresh the table
   		}   		
    }
   //public void showFrame1(String MONo, String DesignCode, String DesignDesc) {
   public void showFrame1(String MONo) {
    	//setInput1(MONo, DesignCode, DesignDesc);
        setInput1(MONo);
        displayTable1();
        editMode1(false);
        setVisible(true);
    }
    
    private void closeFrame1(){
        setVisible(false);
        dispose();
        editMode1(false);
    }
    /********************************
     * ActionListener
     *
     ********************************/
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if(source == editButton1){
			editMode1(true);
        }
        else if(source == updButton1){
        	updateDB1();
        	editMode1(false);
        }
		else if(source == cancelButton1){
			editMode1(false);
		}
        if(source == closeButton1){
            closeFrame1();
        }
    }
    /********************************************
     * TableModelListenter -- ProdAssignTable
     *
     ********************************************/
    public void tableChanged(TableModelEvent e) {
        if(e.getSource() == seqTM1){
            int row = e.getFirstRow();
            int column = e.getColumn();

            //catch any out of range cell activation in the table model
            if(row < 0 || row >= seqTable1.getRowCount() ||
                    column < 0 || column >= seqTable1.getColumnCount()){
                return;
            }
            //first catch if the input is valid
            try{
                float currentCellValue = 0;

                if(seqTable1.getValueAt(row, column) == null){
                    //if no value (object), set the cell with an empty string
                    seqTable1.setValueAt("0", row, column);
                    return;
                }

                String currentStr = seqTable1.getValueAt(row, column).toString();
                int originStrSize = currentStr.length();

                currentStr = currentStr.trim();

                //remove any excess space first and quit
                if(originStrSize != currentStr.length()){
                    seqTable1.setValueAt(currentStr,row, column);
                    return;
                }
                if(!seqTable1.equals("")){
                    currentCellValue = Float.parseFloat(currentStr);
                }
            } catch(NumberFormatException numErr){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrNumFormat"), BTrek.getRBString("Message"), 1);
                seqTable1.setValueAt("0", row, column);
                return;
            }
        }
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
        closeFrame1();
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
            Logger.getLogger(ViewMODetails.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");
    }
    
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
//Fiza create New Edit MO Details: Ended 010422

class ViewMODesignSeq extends JFrame implements ActionListener,WindowListener,TableModelListener {
    JButton editButton;
    JButton closeButton;
    JButton updButton, cancelButton;
    
    JTextField MONoTxt;
    JTextField DesignCodeTxt;
    JTextField DesignDescTxt;
    Container mainpane = getContentPane();
    
    int tableWidth = 600; //ori 600
    int tableHeight = 400; //ori 400

    JTable seqTable;
    MyTableModel seqTM;

    Vector colNameVec;
	
    public ViewMODesignSeq() {
        super("Edit MO Quantity");
        this.addWindowListener(this);        
		
        colNameVec = new Vector();
        colNameVec.add(BTrek.getRBString("TCDSDBSeq"));
        colNameVec.add(BTrek.getRBString("TCODBOpCode"));
        colNameVec.add(BTrek.getRBString("TCODBDesc"));
        colNameVec.add(BTrek.getRBString("TCODBPcsRate"));
        colNameVec.add(BTrek.getRBString("TCODBSAM"));
		
        createContent();
        pack();
        
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);        
    }
    
    private void createContent(){
    	MONoTxt = new JTextField();
    	DesignCodeTxt = new JTextField();
    	DesignDescTxt = new JTextField();
    	
    	MONoTxt.setEditable(false);
    	DesignCodeTxt.setEditable(false);
    	DesignDescTxt.setEditable(false);   
    	
    	editButton = new JButton(BTrek.getRBString("EditButton"));
    	closeButton = new JButton(BTrek.getRBString("CloseButton"));
        updButton = new JButton(BTrek.getRBString("UpdButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton")); 	
   		
   	editButton.addActionListener(this);
    	closeButton.addActionListener(this);
        updButton.addActionListener(this);
        cancelButton.addActionListener(this);
        seqTable = new JTable(){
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

        JScrollPane seqTableSclPane = new JScrollPane(seqTable);
        seqTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        seqTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        seqTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                 Color.LIGHT_GRAY));

        seqTableSclPane.getViewport().setBackground(Color.WHITE);
   		// ---------- create button bar --------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(editButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(updButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(cancelButton);
        buttonBuilder.addGlue();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(closeButton);

        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(0,10,0,10));
    	
    	FormLayout designseqForm = new FormLayout("10dlu, P, 4dlu, F:P:G, 10dlu", 
    										   "5dlu, P, 3dlu, P, 3dlu, P, 5dlu, F:P:G, 5dlu, P, 5dlu");
        PanelBuilder designseqFormBuilder = new PanelBuilder(designseqForm);
        CellConstraints cc = new CellConstraints();

        designseqFormBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        designseqFormBuilder.add(MONoTxt, cc.xy(4,2));
        designseqFormBuilder.addLabel(BTrek.getRBString("DDBDesignCode"), cc.xy(2,4));
        designseqFormBuilder.add(DesignCodeTxt, cc.xy(4,4));
        designseqFormBuilder.addLabel(BTrek.getRBString("DDBDesc"), cc.xy(2,6));
        designseqFormBuilder.add(DesignDescTxt, cc.xy(4,6));
        designseqFormBuilder.add(seqTableSclPane, cc.xywh(1,8,5,1));
        designseqFormBuilder.add(buttonBuilder.getPanel(), cc.xywh(1,10,5,1));
        getContentPane().add(designseqFormBuilder.getPanel(), BorderLayout.CENTER);		    		
    }

    private void displayTable(){
            Vector rowDataVec = getDesignSeqVec(DesignCodeTxt.getText());

            seqTM = new MyTableModel(rowDataVec, colNameVec);
            seqTM.addTableModelListener(this);

            seqTable.setModel(seqTM);
            formatDesignSeqTable();
    }

    private void formatDesignSeqTable(){
        seqTable.getTableHeader().setReorderingAllowed(false);
        seqTable.setRowSelectionAllowed(true);

        //adjust the column width
        int [] widthSize = {30,100,160,75,75};
        for(int i=0; i < seqTable.getColumnCount(); i++){
            TableColumn tc = seqTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);

            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setBackground(Color.LIGHT_GRAY); //grey color
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i == 1|| i==3 || i==4){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
    }

    private void setInput(String MONo, String DesignCode, String DesignDesc){
            MONoTxt.setText(MONo);
            DesignCodeTxt.setText(DesignCode);
            DesignDescTxt.setText(DesignDesc);
    }

   private Vector getDesignSeqVec(String DesignCode){
       String DesignSeqSelQuery = "SELECT OPCODE,OPDESC,PIECERATE,SAM "+
                               "FROM DESIGNSEQ WHERE DESIGNCODE = ? ORDER BY SEQNO ";
       
       PreparedStatement psDesignSeqSelQuery;
       
       Vector seqVec = new Vector();
       try{
               psDesignSeqSelQuery = BTrek.getMasterDB().getPreStat(DesignSeqSelQuery);
               psDesignSeqSelQuery.setString(1,DesignCode);
               Vector Sel_DesignSeqVec = BTrek.getMasterDB().preQueryToVector(psDesignSeqSelQuery);

               int seqCnt = 1;

               for(int i=0; i < Sel_DesignSeqVec.size(); i++){
                Integer indexValue = new Integer(seqCnt);
                String opCodeValue = new String(((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(0).toString()); 
                String opDescValue = new String(((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(1).toString()); 
                String pcsRateValue = new String(((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(2).toString()); 
                String SAMValue = new String(((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(3).toString()); 

                Vector newRow = new Vector();
                newRow.add(indexValue);
                newRow.add(opCodeValue);
                newRow.add(opDescValue);
                newRow.add(BTrek.getDecimalConvert().PieceRateDecimal(pcsRateValue));
                newRow.add(BTrek.getDecimalConvert().SAMDecimal(SAMValue));

                seqVec.add(newRow);

                seqCnt++;
               }
	       } catch (Exception ex){
	  	JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
	       }
	       return seqVec;
	}
	
	public void updateDB()
        {
	String confirmTxt = BTrek.getRBString("MOUpdPcsRateMsg");

        String confirmTitle = BTrek.getRBString("UpdConfirmTitle");
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;

        int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                            optionType, msgType);
        if(selectedValue != 0)
        {
            //if not yes, return
            return;
        }
        String updOpCodePcsRateQuery = "UPDATE OPERATION SET PIECERATE=?, SAM=? "+
                                                                   "WHERE OPCODE=?";

        String updDesignSeqQuery = "UPDATE DESIGNSEQ SET PIECERATE=?, SAM=? "+
                                       "WHERE OPCODE=? AND DESIGNCODE=?  ";

        PreparedStatement psUpdOpCodePcsRateQuery;
        PreparedStatement psUpdDesignSeqQuery;
		
        String Query = null;
        String OPCODE_Value,OPDESC_Value,PCSRATE_Value,SAM_Value;

        int rowCount=seqTable.getRowCount();

        try{
        	psUpdOpCodePcsRateQuery = BTrek.getMasterDB().getPreStat(updOpCodePcsRateQuery);
                psUpdDesignSeqQuery = BTrek.getMasterDB().getPreStat(updDesignSeqQuery);

                if(rowCount == 0){
                   return;
                }
                else
                {
                for(int i=0; i<rowCount; i++){
                    OPCODE_Value= new String(seqTable.getValueAt(i,1).toString());
                    OPDESC_Value= new String(seqTable.getValueAt(i,2).toString());
                    PCSRATE_Value= new String(seqTable.getValueAt(i,3).toString());
                    SAM_Value= new String(seqTable.getValueAt(i,4).toString());

		    //check the data is valid
		    float pcsRateFloat = Float.parseFloat(PCSRATE_Value);
		    float SAMFloat = Float.parseFloat(SAM_Value);

                     psUpdDesignSeqQuery.setFloat(1,Float.parseFloat(PCSRATE_Value));        
                     psUpdDesignSeqQuery.setFloat(2,Float.parseFloat(SAM_Value));   
                     psUpdDesignSeqQuery.setString(3,OPCODE_Value);
                     psUpdDesignSeqQuery.setString(4,DesignCodeTxt.getText());
                     BTrek.getMasterDB().preQueryToUpdateDB(psUpdDesignSeqQuery);
                                        
                     psUpdOpCodePcsRateQuery.setFloat(1,Float.parseFloat(PCSRATE_Value));
                     psUpdOpCodePcsRateQuery.setFloat(2,Float.parseFloat(SAM_Value)); 
                     psUpdOpCodePcsRateQuery.setString(3,OPCODE_Value); 
                     BTrek.getMasterDB().preQueryToUpdateDB(psUpdOpCodePcsRateQuery);
                }
            }
        }
        catch (Exception ex){
            System.err.println(ex);
        }
	}
	
	private void editMode(boolean edit){
		//turn on/off button accordingly
		editButton.setEnabled(!edit);
   		updButton.setEnabled(edit);
   		cancelButton.setEnabled(edit);
   		
   		//allow table to be editable at PcsRate and SAM column
   		if(edit){
	   		seqTM.setStartEditColumn(3, true);
   		}
   		else{
	   		seqTM.setStartEditColumn(3, false);
	   		displayTable(); //refresh the table
   		}   		
	}

    public void showFrame(String MONo, String DesignCode, String DesignDesc) {
    	setInput(MONo, DesignCode, DesignDesc);
        displayTable();
        editMode(false);
        setVisible(true);
    }
    
    private void closeFrame(){
        setVisible(false);
        dispose();
        editMode(false);
    }
    /********************************
     * ActionListener
     *
     ********************************/
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if(source == editButton){
			editMode(true);
        }
        else if(source == updButton){
        	updateDB();
        	editMode(false);
        }
		else if(source == cancelButton){
			editMode(false);
		}
        if(source == closeButton){
            closeFrame();
        }
    }
    /********************************************
     * TableModelListenter -- ProdAssignTable
     *
     ********************************************/
    public void tableChanged(TableModelEvent e) {
        if(e.getSource() == seqTM){
            int row = e.getFirstRow();
            int column = e.getColumn();

            //catch any out of range cell activation in the table model
            if(row < 0 || row >= seqTable.getRowCount() ||
                    column < 0 || column >= seqTable.getColumnCount()){
                return;
            }
            //first catch if the input is valid
            try{
                float currentCellValue = 0;

                if(seqTable.getValueAt(row, column) == null){
                    //if no value (object), set the cell with an empty string
                    seqTable.setValueAt("0", row, column);
                    return;
                }

                String currentStr = seqTable.getValueAt(row, column).toString();
                int originStrSize = currentStr.length();

                currentStr = currentStr.trim();

                //remove any excess space first and quit
                if(originStrSize != currentStr.length()){
                    seqTable.setValueAt(currentStr,row, column);
                    return;
                }
                if(!seqTable.equals("")){
                    currentCellValue = Float.parseFloat(currentStr);
                }
            } catch(NumberFormatException numErr){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrNumFormat"), BTrek.getRBString("Message"), 1);
                seqTable.setValueAt("0", row, column);
                return;
            }
        }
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
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(ViewMODesignSeq.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");
    }
    
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}