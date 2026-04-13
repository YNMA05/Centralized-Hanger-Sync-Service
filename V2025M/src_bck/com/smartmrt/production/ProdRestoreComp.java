package com.smartmrt.production;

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
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProdRestoreComp extends JPanel
            implements ActionListener, ListSelectionListener, MouseListener
{
    // ----------- global variables --------
    JPanel ProdPanel;
    SimpleInternalFrame ProdFrame;
    JButton refreshMOButton;
    JComboBox MODisplayCB;
    JRadioButton MORadioButton1, MORadioButton2;
    ButtonGroup radioGrp;
    DateChooser MOStartDateDC, MOEndDateDC;
    java.sql.Date MOStartDate = new java.sql.Date(0);
    java.sql.Date MOEndDate = new java.sql.Date(0);
    ToolBarButton exitIconButton;
    JButton setSelectionButton, clearSelectionButton, confirmButton, closeButton,deleteButton;
    JToggleButton viewAllIconButton, viewMOIconButton;
    Vector prodDataVec;              //store all the production (list each ProdID)
    Vector prodMOVec = new Vector(); //store the prodMO only
    static String COMBINE_STR_VALUE = " - ";
    JTable ProdTable;
    JScrollPane ProdTableSclPane;
    JTextField searchDesignTxt;
    JButton searchDesignButton;
    MyTableModel currentTableModel;
    Vector colNameVec;
    static int tableWidth = 600;
    static int tableHeight = 400;
    int VIEW_OPTION_COLUMN = 12;
  
//    static String prodSelQuery = "SELECT P.MONo, M.DesignNo, "+
//                                 "P.DesignColor, C.RGB, P.DesignSize, MQ.OrderQtty, "+
//                                 "CAST(M.ShipmentDate as DATETIME), M.ShippingDest, "+
//                                 "CAST(P.StartDate as DATETIME) FROM "+
//                                 "Production P, MO M, MOQuantity MQ, MOColor MC, MOSize MS, Color_DB C "+
//                                 "WHERE P.MONo=M.MONo AND "+
//                                 "P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND "+
//                                 "P.DesignColor=C.Color AND "+
//                                 "MC.MONo=P.MONo AND MC.DesignColor=P.DesignColor AND "+
//                                 "MS.MONo=P.MONo AND MS.Sizes=P.DesignSize AND "+
//                                 "P.STATUS = 'COMP' AND M.MODate >=? AND M.MODate <=? "+
//                                 "ORDER BY M.DesignNo, P.MONo, MC.SeqNo, MS.SeqNo";
    
    static String prodSelQuery = "SELECT P.MONo, P.DESIGNCODE, P.DesignColor, C.RGB, P.ARTICLESIZE,P.SETID, P.SETSIZE,P.DESIGNID, MQ.OrderQtty, \n" +
"    CAST(M.ShipmentDate as DATETIME), M.ShippingDest, CAST(P.StartDate as DATETIME) FROM\n" +
"    ONLINE_GLOBALdb.dbo.Production P, ONLINE_GLOBALdb.dbo.MO M, ONLINE_GLOBALdb.dbo.MOQuantity MQ, \n" +
"    ONLINE_GLOBALdb.dbo.Color_DB C WHERE \n" +
"    P.MONo=M.MONo AND P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor \n" +
"    AND P.DesignSize=MQ.Sizes AND P.DesignColor=C.Color AND P.STATUS = 'COMP' AND M.MODate >=? AND M.MODate <=? \n" +
"    ORDER BY M.DesignNo, P.MONo, MQ.SEQNO";
    
    static String proddesgincode = "SELECT DESIGNCODE From Production WHERE MONO=? ";
    static String prodStatusUpdateQuery = "UPDATE Production SET Status='NEW' WHERE ProdID=?";
    static String prodIncompleteCntQuery = "SELECT COUNT(Status) FROM Production "+
                                           "WHERE MONo=? AND Status != 'COMP'";
    static String MOStatusUpdateQuery = "UPDATE MO SET Status='NEW' WHERE MONo=?";
    
    static String prodstatusDelQuery = "DELETE FROM PRODUCTION WHERE PRODID=? ";
    static String prodDESstatusDelQuery = "DELETE FROM PRODUCTION WHERE MONO=? AND DESIGNCODE=? ";
    static String MOstatusDelQuery = "DELETE FROM MO WHERE MONO=? AND DESIGNNO=? ";
//    static String MOCOLORstatusDelQuery = "DELETE FROM MOCOLOR WHERE MONO=? ";
//    static String MOSIZEstatusDelQuery = "DELETE FROM MOSIZE WHERE MONO=? ";
    static String prodMstatusDelQuery = "DELETE FROM PRODUCTION WHERE MONO=? ";
//    static String delMOMatColor = "DELETE FROM MOMATERIALCOLOR WHERE MONO = ? ";
//    static String delMOMatPart = "DELETE FROM MOMATERIALPART WHERE MONO = ? ";
//    static String delMOMatSub = "DELETE FROM MOMATERIALSUBPART WHERE MONO = ? ";
    
    static String prodSelAllQuery = "SELECT P.MONo, P.DESIGNCODE, M.DesignDesc, "+
                             "P.DesignColor, C.RGB, P.DesignSize, MQ.OrderQtty, P.ProdID "+
                             "FROM Production P, MO M, MOQuantity MQ, Color_DB C "+
                             "WHERE P.MONo=M.MONo AND "+
                             "P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND "+
                             "P.DesignColor=C.Color AND "+
                             "P.ProdID=? ";  
    
    static String prodSelAllQuery_mo = "SELECT P.MONo, P.DESIGNCODE, M.DesignDesc, "+
                             "P.DesignColor, C.RGB, P.DesignSize, MQ.OrderQtty , P.ProdID"+
                             "FROM Production P, MO M, MOQuantity MQ, Color_DB C "+
                             "WHERE P.MONo=M.MONo AND "+
                             "P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND "+
                             "P.DesignColor=C.Color AND "+
                             "P.MONo=? ";
    
//    static String prodinsetQuery = "INSERT INTO BKProduction(MONo, DesignNo, DesignDesc, "
//                            + " DesignColor, RGB, DesignSize, OrderQtty, ProdID) VALUES (?,?,?,?,?,?,?,?)";
    
    static String delMoQty = "DELETE FROM MOQUANTITY WHERE MONO = ? AND PRODLINE = ? ";
    static String del1MoQty = "DELETE FROM MOQUANTITY WHERE MONO = ? AND DESIGNCOLOR = ? AND SIZES = ? AND PRODLINE = ? ";
    
    static PreparedStatement psProdSelQuery;
    static PreparedStatement psProdStatusUpdateQuery;
    static PreparedStatement psProdIncompleteCntQuery;
    static PreparedStatement psMOStatusUpdateQuery;
    static PreparedStatement psprodstatusDelQuery;
    static PreparedStatement psprodDESstatusDelQuery ;
    static PreparedStatement psMOstatusDelQuery ;
//    static PreparedStatement psMOCOLORstatusDelQuery;
//    static PreparedStatement psMOSIZEstatusDelQuery ;
    static PreparedStatement psprodMstatusDelQuery;
    static PreparedStatement psproddesgincode;
    static PreparedStatement psprodSelAllQuery;
    static PreparedStatement psprodSelAllQuery_mo;
    static PreparedStatement psprodinsetQuery;
    static PreparedStatement psDelMoQty;
    static PreparedStatement psDel1MoQty;
  //  static PreparedStatement psDelMOMatColor;
  //  static PreparedStatement psDelMOMatPart;
  //  static PreparedStatement psDelMOMatSub;
  
    public ProdRestoreComp(){
        super(new BorderLayout());

        colNameVec = new Vector();
        colNameVec.add(BTrek.getRBString("TCMONo"));
        colNameVec.add(BTrek.getRBString("TCMODesign"));
        colNameVec.add(BTrek.getRBString("TDsnColor"));
        colNameVec.add(" ");
//        colNameVec.add(BTrek.getRBString("TCCSDBSize"));
        colNameVec.add(BTrek.getRBString("TArticleSize"));
        colNameVec.add(BTrek.getRBString("SDBCodeShort"));
        colNameVec.add(BTrek.getRBString("SsizeDBCodeShort"));
        colNameVec.add("DesignID");
        colNameVec.add(BTrek.getRBString("TCNPOrderQty"));
        colNameVec.add(BTrek.getRBString("TCMOShipDateS"));
        colNameVec.add(BTrek.getRBString("TCMOShipDestS"));
        colNameVec.add(BTrek.getRBString("TCPAProdDate"));
        colNameVec.add(BTrek.getRBString("TCPRSRestore"));

        initPreparedStatement();

        ProdPanel = this;
        createContent();
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psProdSelQuery = BTrek.getMasterDB().getPreStat(prodSelQuery);
            psProdStatusUpdateQuery = BTrek.getMasterDB().getPreStat(prodStatusUpdateQuery);
            psProdIncompleteCntQuery = BTrek.getMasterDB().getPreStat(prodIncompleteCntQuery);
            psMOStatusUpdateQuery = BTrek.getMasterDB().getPreStat(MOStatusUpdateQuery);
            psprodstatusDelQuery = BTrek.getMasterDB().getPreStat(prodstatusDelQuery);
            psprodDESstatusDelQuery = BTrek.getMasterDB().getPreStat(prodDESstatusDelQuery);
            psMOstatusDelQuery = BTrek.getMasterDB().getPreStat(MOstatusDelQuery);
//            psMOCOLORstatusDelQuery= BTrek.getMasterDB().getPreStat(MOCOLORstatusDelQuery);
//            psMOSIZEstatusDelQuery= BTrek.getMasterDB().getPreStat(MOSIZEstatusDelQuery);
            psprodMstatusDelQuery= BTrek.getMasterDB().getPreStat(prodMstatusDelQuery);
            psproddesgincode = BTrek.getMasterDB().getPreStat(proddesgincode);     
            psprodSelAllQuery = BTrek.getMasterDB().getPreStat(prodSelAllQuery);
            psprodSelAllQuery_mo = BTrek.getMasterDB().getPreStat(prodSelAllQuery_mo);
//            psprodinsetQuery =  BTrek.getMasterDB().getPreStat(prodinsetQuery);
            psDelMoQty = BTrek.getMasterDB().getPreStat(delMoQty);
            psDel1MoQty = BTrek.getMasterDB().getPreStat(del1MoQty);
           // psDelMOMatColor = BTrek.getMasterDB().getPreStat(delMOMatColor);
           // psDelMOMatPart = BTrek.getMasterDB().getPreStat(delMOMatPart);
          //  psDelMOMatSub = BTrek.getMasterDB().getPreStat(delMOMatSub);

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent(){
        ProdFrame = new SimpleInternalFrame(BTrek.getRBString("PRSFrameTitle"));
        JToolBar ProdToolbar = new ExtToolBar("ProdToolBar");
        //create the toolbar for the ProdFrame
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText("Close Prod");
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted

        viewAllIconButton = new JToggleButton(BTrek.getRBString("ViewAllButton"));
        viewAllIconButton.addActionListener(this);
        viewAllIconButton.setToolTipText(BTrek.getRBString("ViewAllMsg"));
        viewAllIconButton.setMargin(new Insets(0,4,0,4));
        viewAllIconButton.setSelected(true);

        viewMOIconButton = new JToggleButton(BTrek.getRBString("ViewMOButton"));
        viewMOIconButton.addActionListener(this);
        viewMOIconButton.setToolTipText("<HTML>"+BTrek.getRBString("ViewMOMsg")+"</HTML>");
        viewMOIconButton.setMargin(new Insets(0,4,0,4));
        // ---- group the view button together ---
        ButtonGroup viewButtonGrp = new ButtonGroup();
        viewButtonGrp.add(viewAllIconButton);
		viewButtonGrp.add(viewMOIconButton);        
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(viewMOIconButton);
        buttonBuilder.addFixedNarrow(viewAllIconButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(exitIconButton);

        ProdToolbar.add(buttonBuilder.getPanel());

        ProdFrame.setToolBar(ProdToolbar);
        ProdFrame.setContent(createProdPanel());

        ProdPanel.add(ProdFrame, BorderLayout.CENTER);
    }

    private JPanel createProdPanel(){
		// ---- initialise view option ----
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
        MODisplayBuilder.getPanel().setBorder(new MatteBorder(0,0,1,0, Color.LIGHT_GRAY));		
        // ---- initialise button -----
        setSelectionButton = new JButton(BTrek.getRBString("SetSelButton"));
        setSelectionButton.addActionListener(this);
        clearSelectionButton = new JButton(BTrek.getRBString("ClearSelButton"));
        clearSelectionButton.addActionListener(this);
        confirmButton = new JButton(BTrek.getRBString("RestoreButton"));
        confirmButton.addActionListener(this);
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        deleteButton =  new JButton(BTrek.getRBString("DelButton"));
        deleteButton.addActionListener(this);
	searchDesignTxt = new JTextField();
	searchDesignButton = new JButton(BTrek.getRBString("SearchButton"));
	searchDesignTxt.addActionListener(this);
	searchDesignButton.addActionListener(this);
        // ---- create Prod search and view panel --------
        FormLayout ProdDisplayForm = new FormLayout("8dlu, P, 10dlu,P,2dlu,60dlu,2dlu,P,5dlu:G, P, 4dlu, P, 8dlu",
                                     "3dlu, P, 3dlu");
        PanelBuilder ProdDisplayBuilder = new PanelBuilder(ProdDisplayForm);
        ProdDisplayBuilder.addTitle(BTrek.getRBString("PRSDetailTitle"), cc.xy(2,2));
        ProdDisplayBuilder.addLabel(BTrek.getRBString("DDBDesignCode"), cc.xy(4,2));
        ProdDisplayBuilder.add(searchDesignTxt, cc.xy(6,2));
        ProdDisplayBuilder.add(searchDesignButton, cc.xy(8,2));
        ProdDisplayBuilder.add(setSelectionButton, cc.xy(10,2));
        ProdDisplayBuilder.add(clearSelectionButton, cc.xy(12,2));
        // ---- create table ----------
        ProdTable = new JTable();
        ListSelectionModel ProdLSM = ProdTable.getSelectionModel();
        ProdLSM.addListSelectionListener(this);
        ProdTable.addMouseListener(this);
        ProdTableSclPane = new JScrollPane(ProdTable);
        ProdTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        ProdTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        ProdTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                   Color.LIGHT_GRAY));
        ProdTableSclPane.getViewport().setBackground(Color.WHITE);
        // ---------- create button bar --------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(deleteButton);//, cc.xywh(1, 1, 1, 1));//addGridded(deleteButton);
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(confirmButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(8,8,8,8));
        JPanel TopPane = new JPanel(new BorderLayout());
        TopPane.add(MODisplayBuilder.getPanel(), BorderLayout.NORTH);
        TopPane.add(ProdDisplayBuilder.getPanel(), BorderLayout.CENTER);
        // ----------- put table and button together ---------
        JPanel ProdPane = new JPanel(new BorderLayout());
        ProdPane.add(TopPane, BorderLayout.NORTH);
        ProdPane.add(ProdTableSclPane, BorderLayout.CENTER);
        ProdPane.add(buttonBar, BorderLayout.SOUTH);

        return ProdPane;
    }
    public void retriveProdTable(){
	try{
	if(MORadioButton1.isSelected()){
                int selectedIndex = MODisplayCB.getSelectedIndex();
                GregorianCalendar curDate = new GregorianCalendar();
                MOEndDate.setTime(curDate.getTimeInMillis());

                switch (selectedIndex){
                case 0: curDate.add(Calendar.DAY_OF_MONTH, -30); break;
                case 1: curDate.add(Calendar.MONTH, -3);
                    curDate.set(Calendar.DAY_OF_MONTH, 1);
                    break;
                case 2: curDate.add(Calendar.MONTH, -6);
                    curDate.set(Calendar.DAY_OF_MONTH, 1);
                    break;
                default: curDate.add(Calendar.DAY_OF_MONTH, -30); break;
                }
                //reset the time to the begining of the day for the start time
                curDate.set(Calendar.HOUR_OF_DAY, 0); //reset the time to 0:00
                curDate.set(Calendar.MINUTE, 0);
                MOStartDate.setTime(curDate.getTimeInMillis());
            }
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
            psProdSelQuery.setDate(1, MOStartDate);
            psProdSelQuery.setDate(2, MOEndDate);
            prodDataVec = BTrek.getMasterDB().preQueryToVector(psProdSelQuery);
            //retrive the total completed production
            int RGBValue = 0;

            for(int i=0; i < prodDataVec.size(); i++){
                Vector rowElement = (Vector)prodDataVec.elementAt(i);
                int RGBCol = 3;
                //replace the RGB with the color class
                RGBValue = Integer.parseInt(rowElement.elementAt(RGBCol).toString());
                Color newColor = new Color(RGBValue);
                rowElement.setElementAt(newColor,RGBCol);
                //add at last element the checkbox to set production completion
                rowElement.add(new Boolean(false));
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }catch (Exception ex2){
            JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
        }
	}
	public void displayProdMOTable(){
	//keep the first MONo found and clear the entry with duplicated MO
    	String prevMO = "";
    	int MOColIndex = 0;
    	int ColorColIndex = 2;
    	int ColorPalColIndex = 3;
    	int SizeColIndex = 4;
    	int OrderQtyColIndex = 5;
		
	prodMOVec.clear(); //clear vector to store default PID for each MO
    	
    	Vector orderQtyVec = new Vector();
    	int totalQty = 0;

    	try
        {
            for(int i=0; i <  prodDataVec.size(); i++){
                Vector curRow = (Vector)prodDataVec.elementAt(i);
                //if found not the same design, clear it from the table
                if(curRow.elementAt(MOColIndex).toString().equals(prevMO)){
                    //calculate total sum of quantity
                    totalQty +=Integer.parseInt(curRow.elementAt(OrderQtyColIndex).toString()); 
                }
                else
                {
                    if(i > 0)
                    {
                        //add the total qty to vector to be replaced later
                        orderQtyVec.add(new Integer(totalQty));
                    }	                
                    //set new quantity when found first entry of the MO
                    totalQty = Integer.parseInt(curRow.elementAt(OrderQtyColIndex).toString()); 
                    //store the chosen MO into prodInfoVec for display
                    Vector newRow = new Vector();
                    for(int k=0; k < curRow.size(); k++){
                        if(k==ColorColIndex || k==SizeColIndex){
                                newRow.add(COMBINE_STR_VALUE);
                        }
                        else if(k==ColorPalColIndex){
                                newRow.add(Color.WHITE);
                        }
                        else{
                                newRow.add(curRow.elementAt(k));
                        }						
                    }
                    prodMOVec.add(newRow);
                }
                //store new prev MO value
                prevMO = ((Vector)prodDataVec.elementAt(i)).elementAt(MOColIndex).toString();
            }
            orderQtyVec.add(new Integer(totalQty));
            //add totol quantity
            for(int i=0; i <  prodMOVec.size(); i++){
                    ((Vector)prodMOVec.elementAt(i)).setElementAt(orderQtyVec.elementAt(i), OrderQtyColIndex);
            }
    	} catch (Exception ex){
    		JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
    	}
	//contruct table using this data containing only MONo
	contructTable(prodMOVec);
	}
    //creating detail production table	
    public void displayProdTable(){
    	//contruct table using all the prodID
    	contructTable(prodDataVec);		
	}   
	//contruct the table
    public void contructTable(Vector prodInfoVec){
        try{
            currentTableModel = new MyTableModel(prodInfoVec, colNameVec);
            currentTableModel.setStartEditColumn(VIEW_OPTION_COLUMN);
            ProdTable.setModel(currentTableModel);
        }catch (Exception ex2){
            JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
        }
        ProdTable.getTableHeader().setReorderingAllowed(false);
        ProdTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();
        String curMOValue = "";
        String nextMOValue = "";
        int MOCol = 0;
        for(int i=0; i < ProdTable.getRowCount(); i++){
            curMOValue = ProdTable.getValueAt(i, MOCol).toString();
            if(i == (ProdTable.getRowCount()-1)){
                nextMOValue = "";
            }
            else{
                nextMOValue = ProdTable.getValueAt(i+1, MOCol).toString();
            }

            if(!curMOValue.equals(nextMOValue)){
                altPosVec.add(new Integer(i));
            }
        }
        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(2));
        centerColVec.add(new Integer(4));
        centerColVec.add(new Integer(8));
        centerColVec.add(new Integer(9));
        centerColVec.add(new Integer(10));

        boolean RGBFlag = true;

        ProdTable.setDefaultRenderer(String.class,
                                     new ProdTableCompleteCellRenderer(altPosVec, centerColVec, ProdTable, RGBFlag));
        ProdTable.setDefaultRenderer(Integer.class,
                                     new ProdTableCompleteCellRenderer(altPosVec, centerColVec, ProdTable, RGBFlag));
        ProdTable.setDefaultRenderer(Color.class,
                                     new ProdTableCompleteCellRenderer(altPosVec, centerColVec, ProdTable, RGBFlag));
        ProdTable.setDefaultRenderer(Boolean.class,
                                     new ProdTableCompleteCellRenderer(altPosVec, centerColVec, ProdTable, RGBFlag));
        ProdTable.setDefaultRenderer(java.util.Date.class,
                                     new SMRTDateRenderer());
        //adjust the width
        int [] width = {100,100,90,40,90,90,90,90,90,95,100,95,100};
        TableColumn column = null;
        for(int i=0; i < ProdTable.getColumnCount(); i++){
            column = ProdTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
        }
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
            BTrek.removeContent(ProdPanel);
        }
        else if (source == confirmButton){
            confirmAction();
        }
        else if (source == deleteButton){
            deleteAction();
        }
        else if (source == clearSelectionButton){
            clearSelection();
        }
        else if (source == setSelectionButton){
            setSelection();
        }
        else if((source == searchDesignTxt) || (source == searchDesignButton)){
        	SMCUtility.searchTable(searchDesignTxt.getText().trim(), 1, ProdTableSclPane);
        }        
        else if(source == viewAllIconButton){
        	displayProdTable();
        }
        else if(source == viewMOIconButton){
        	displayProdMOTable();
        }
        else if(source == MODisplayCB || source==refreshMOButton){        	
			retriveProdTable();
			if(viewMOIconButton.isSelected()){
				displayProdMOTable();
			}
			else{
		        displayProdTable();
			}
        }
    }
    
    private boolean hitMAXCount(){
		boolean exceedMaxFlag = false;
		String curProdCntQuery = "SELECT COUNT(Status) FROM Production WHERE STATUS='NEW'";
		try{
			Vector prodCntVec = BTrek.getMasterDB().queryToVector(curProdCntQuery);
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
    
   private void deletestnassign(String prodid){
        try {
            String databasename="",loginname="",password="",prodline="",ipaddress="";
            String hostname = "SELECT * FROM HostName_MRT where IPAddress= ? AND HOSTNAME!='-LOCAL-' "
                                            + "AND HOSTNAME!='-Master-' " ;
            String delstnassign = "DELETE FROM STATIONASSIGN WHERE PRODID=? AND PRODLINE=? ";
            PreparedStatement pshostname;
            PreparedStatement psdelstnassign;
            pshostname=BTrek.getMasterDB().getPreStat(hostname);
            ResultSet checkhostname = pshostname.executeQuery();
            while(checkhostname.next()){
                databasename = checkhostname.getString("DBName");
                loginname = checkhostname.getString("LoginName");
                password= checkhostname.getString("Password");
                prodline = checkhostname.getString("Prodline");
                try{
                    Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                    Connection con =DriverManager.getConnection("jdbc:sqlserver://"+ipaddress+
                    ":1433;database="+databasename+";user="+loginname+";password="+password+";");
                    psdelstnassign = con.prepareStatement(delstnassign);
                    psdelstnassign.setString(1, prodid);
                    psdelstnassign.setString(2, prodline);
                    psdelstnassign.executeUpdate();
                    } catch (SQLException ex) {
                    Logger.getLogger(ProdRestoreComp.class.getName()).log(Level.SEVERE, null, ex);
                } 
            }checkhostname.close();
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(ProdRestoreComp.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(ProdRestoreComp.class.getName()).log(Level.SEVERE, null, ex);
        }
}
   
     private void deleteAction(){
        String confirmTxt = BTrek.getRBString("PRSdelCfmMsg");
        String confirmTitle = BTrek.getRBString("DelConfirmTitle");
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;

        int selectedValue = JOptionPane.showConfirmDialog(null,
                            confirmTxt,
                            confirmTitle,
                            optionType,
                            msgType);
        if(selectedValue == 0){
        for(int i=0; i < ProdTable.getRowCount(); i++){

        if(((Boolean)ProdTable.getValueAt(i,VIEW_OPTION_COLUMN)).booleanValue()){
            if(!viewMOIconButton.isSelected())
            {
                String combinesize="";
                if(ProdTable.getValueAt(i,5).toString().equals("")&&ProdTable.getValueAt(i,6).toString().equals(""))
                    combinesize = ProdTable.getValueAt(i,4).toString();
                else
                    combinesize = ProdTable.getValueAt(i,5).toString()+ProdTable.getValueAt(i,6).toString()
                            +ProdTable.getValueAt(i,4).toString()+ProdTable.getValueAt(i,1).toString()+ProdTable.getValueAt(i,7).toString();

                String prodIDValue = ProdTable.getValueAt(i,0).toString()+
                                     ProdTable.getValueAt(i,2).toString()+
                                     combinesize;//ProdTable.getValueAt(i,4).toString();
                String designcode = ProdTable.getValueAt(i,1).toString();
                try {
                    psprodstatusDelQuery.setString(1, prodIDValue);
                    BTrek.getMasterDB().preQueryToUpdateDB(psprodstatusDelQuery);
                   // deletestnassign(prodIDValue);
                    psproddesgincode.setString(1, ProdTable.getValueAt(i,0).toString());
                    Vector prodencode_Vec= BTrek.getMasterDB().preQueryToVector(psproddesgincode);
                    
                    psDel1MoQty.setString(1, ProdTable.getValueAt(i,0).toString());
                    psDel1MoQty.setString(2, ProdTable.getValueAt(i,2).toString());
                    psDel1MoQty.setString(3, combinesize);///*ProdTable.getValueAt(i,4).toString()/*);
                    psDel1MoQty.setString(4, BTrek.getProductionLine());
                    BTrek.getMasterDB().preQueryToUpdateDB(psDel1MoQty);
                    if(prodencode_Vec.size()<=0){
                        psMOstatusDelQuery.setString(1, ProdTable.getValueAt(i,0).toString());
                        psMOstatusDelQuery.setString(2, designcode);
                        BTrek.getMasterDB().preQueryToUpdateDB(psMOstatusDelQuery);
//                        psMOCOLORstatusDelQuery.setString(1, ProdTable.getValueAt(i,0).toString());
//                        BTrek.getMasterDB().preQueryToUpdateDB(psMOCOLORstatusDelQuery);
//                        psMOSIZEstatusDelQuery.setString(1, ProdTable.getValueAt(i,0).toString());
//                        BTrek.getMasterDB().preQueryToUpdateDB(psMOSIZEstatusDelQuery);
//                        psDelMOMatColor.setString(1, ProdTable.getValueAt(i,0).toString());
//                        BTrek.getMasterDB().preQueryToUpdateDB(psDelMOMatColor);
//                        psDelMOMatPart.setString(1, ProdTable.getValueAt(i,0).toString());
//                        BTrek.getMasterDB().preQueryToUpdateDB(psDelMOMatPart);
//                        psDelMOMatSub.setString(1, ProdTable.getValueAt(i,0).toString());
//                        BTrek.getMasterDB().preQueryToUpdateDB(psDelMOMatSub);
                    }            
//                    psprodSelAllQuery.setString(1, prodIDValue);
//                    Vector psselprod = BTrek.getMasterDB().preQueryToVector(psprodSelAllQuery);
//                    for(int j=0;j<psselprod.size();j++){
//                        Vector curRow_prod = (Vector)psselprod.elementAt(j);
//                        int rgb = Integer.parseInt(curRow_prod.elementAt(4).toString());
//                        int OrderQtty = Integer.parseInt(curRow_prod.elementAt(6).toString());                      
//                        psprodinsetQuery.setString(1, curRow_prod.elementAt(0).toString());
//                        psprodinsetQuery.setString(2, curRow_prod.elementAt(1).toString());
//                        psprodinsetQuery.setString(3, curRow_prod.elementAt(2).toString());
//                        psprodinsetQuery.setString(4, curRow_prod.elementAt(3).toString());
//                        psprodinsetQuery.setInt(5, rgb);
//                        psprodinsetQuery.setString(6, curRow_prod.elementAt(5).toString());
//                        psprodinsetQuery.setInt(7, OrderQtty);
//                        psprodinsetQuery.setString(8, curRow_prod.elementAt(7).toString());
//                    }
                } catch (SQLException ex) {
                    Logger.getLogger(ProdRestoreComp.class.getName()).log(Level.SEVERE, null, ex);
                }
	          retriveProdTable();
                  displayProdTable();               
            }else{
                String selMO = ProdTable.getValueAt(i,0).toString();
                    for(int k=0; k < prodDataVec.size(); k++){
                            Vector eachRow = (Vector)prodDataVec.elementAt(k);
                            String existMO = eachRow.elementAt(0).toString();
                            if(selMO.equals(existMO)){				               				                            //ProdID = MONo + Color + Size
                            String prodIDValue = eachRow.elementAt(0).toString()+
                                                    eachRow.elementAt(2).toString()+
                                                    eachRow.elementAt(4).toString();
                            String Mono = eachRow.elementAt(0).toString();
                            String designcode = eachRow.elementAt(1).toString();
                                try {
                                    psprodstatusDelQuery.setString(1, prodIDValue);
                                    BTrek.getMasterDB().preQueryToUpdateDB(psprodstatusDelQuery);
                                    
                                   // deletestnassign(prodIDValue);
                                    psproddesgincode.setString(1, ProdTable.getValueAt(i,0).toString());
                                    Vector prodencode_Vec= BTrek.getMasterDB().preQueryToVector(psproddesgincode);
                                    if(prodencode_Vec.size()<=0){
                                        psprodDESstatusDelQuery.setString(1, Mono);
                                        psprodDESstatusDelQuery.setString(2, designcode);
                                        BTrek.getMasterDB().preQueryToUpdateDB(psprodDESstatusDelQuery);
                                        psMOstatusDelQuery.setString(1, Mono);
                                        psMOstatusDelQuery.setString(2, designcode);
                                        BTrek.getMasterDB().preQueryToUpdateDB(psMOstatusDelQuery);
//                                        psMOCOLORstatusDelQuery.setString(1, Mono);
//                                        BTrek.getMasterDB().preQueryToUpdateDB(psMOCOLORstatusDelQuery);
//                                        psMOSIZEstatusDelQuery.setString(1, Mono);
//                                        BTrek.getMasterDB().preQueryToUpdateDB(psMOSIZEstatusDelQuery);
                                        psDelMoQty.setString(1, Mono);
                                        psDelMoQty.setString(2, BTrek.getProductionLine());
                                        BTrek.getMasterDB().preQueryToUpdateDB(psDelMoQty);
//                                        psDelMOMatColor.setString(1, ProdTable.getValueAt(i,0).toString());
//                                        BTrek.getMasterDB().preQueryToUpdateDB(psDelMOMatColor);
//                                        psDelMOMatPart.setString(1, ProdTable.getValueAt(i,0).toString());
//                                        BTrek.getMasterDB().preQueryToUpdateDB(psDelMOMatPart);
//                                        psDelMOMatSub.setString(1, ProdTable.getValueAt(i,0).toString());
//                                        BTrek.getMasterDB().preQueryToUpdateDB(psDelMOMatSub);
                                 }
                                psprodSelAllQuery_mo.setString(1, Mono);

                                Vector psselprod = BTrek.getMasterDB().preQueryToVector(psprodSelAllQuery_mo);
                                
                                for(int j=0;j<psselprod.size();j++){
                                    Vector curRow_prod = (Vector)psselprod.elementAt(j);
                                    int rgb = Integer.parseInt(curRow_prod.elementAt(4).toString());
                                    int OrderQtty = Integer.parseInt(curRow_prod.elementAt(6).toString());

                                    psprodinsetQuery.setString(1, curRow_prod.elementAt(0).toString());
                                    psprodinsetQuery.setString(2, curRow_prod.elementAt(1).toString());
                                    psprodinsetQuery.setString(3, curRow_prod.elementAt(2).toString());
                                    psprodinsetQuery.setString(4, curRow_prod.elementAt(3).toString());
                                    psprodinsetQuery.setInt(5, rgb);
                                    psprodinsetQuery.setString(6, curRow_prod.elementAt(5).toString());
                                    psprodinsetQuery.setInt(7, OrderQtty);
                                    psprodinsetQuery.setString(8, curRow_prod.elementAt(7).toString());
                                }
                                   // psMOSIZEstatusDelQuery
                                } catch (SQLException ex) {
                                    Logger.getLogger(ProdRestoreComp.class.getName()).log(Level.SEVERE, null, ex);
                                }
                            }
                    }
                    retriveProdTable();
                    displayProdMOTable();
            }
        }
       }
     }
   }
   
    private void confirmAction(){
        //check if the max count has exceeded, if so, do not allow adding
        
                            //Connecting to Remote Server Database
        String size="";
        String clr="";
        int qty=0;
        if(hitMAXCount()){ 
                JOptionPane.showMessageDialog(null, BTrek.getRBString("ErrMaxCount")+"\n"+
                BTrek.getRBString("PlsRemoveProd"), BTrek.getRBString("Message"), 1);
                return;				
        }
        String confirmTxt = BTrek.getRBString("PRSCfmMsg");
        String confirmTitle = BTrek.getRBString("UpdConfirmTitle");
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;

        int selectedValue = JOptionPane.showConfirmDialog(null,
                            confirmTxt,
                            confirmTitle,
                            optionType,
                            msgType);
        if(selectedValue == 0){
            Vector updateMOListVec = new Vector(); //keep the list of MO being updated
            boolean notFoundFlag = true;
            try{
                Connection conn = null;
                conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
                Statement st1 = conn.createStatement();
                ResultSet rs1;    
//update all the selected production
                for(int i=0; i < ProdTable.getRowCount(); i++){
                    if(((Boolean)ProdTable.getValueAt(i,VIEW_OPTION_COLUMN)).booleanValue()){
	                	if(viewMOIconButton.isSelected()){
			               	//get all the ProdID under this MO
			               	String selMO = ProdTable.getValueAt(i,0).toString();
			               	for(int k=0; k < prodDataVec.size(); k++){
			               		Vector eachRow = (Vector)prodDataVec.elementAt(k);
			               		String existMO = eachRow.elementAt(0).toString();
                                                String combinesize="";
                                                if(eachRow.elementAt(5).toString().equals("")&&eachRow.elementAt(6).toString().equals(""))
                                                    combinesize = eachRow.elementAt(4).toString();
                                                else
                                                    combinesize = eachRow.elementAt(5).toString()+eachRow.elementAt(6).toString()+eachRow.elementAt(4).toString()+eachRow.elementAt(1).toString()
                                                            +eachRow.elementAt(7).toString();
                                                
			               		if(selMO.equals(existMO)){				               				                            //ProdID = MONo + Color + Size
			                        String prodIDValue = eachRow.elementAt(0).toString()+
			                                             eachRow.elementAt(2).toString()+
			                                             combinesize;//eachRow.elementAt(4).toString();
			                        psProdStatusUpdateQuery.setString(1, prodIDValue);
			                        BTrek.getMasterDB().preQueryToUpdateDB(psProdStatusUpdateQuery);
                                                size=combinesize;
                                clr=ProdTable.getValueAt(i,2).toString();
                                                }
			               	}
	                	}
	                	else{  //view all ProdID, selected directly from table
	                         String combinesize="";
                                    if(ProdTable.getValueAt(i,5).toString().equals("")&&ProdTable.getValueAt(i,6).toString().equals(""))
                                        combinesize = ProdTable.getValueAt(i,4).toString();
                                    else
                                        combinesize = ProdTable.getValueAt(i,5).toString()+ProdTable.getValueAt(i,6).toString()
                                                +ProdTable.getValueAt(i,4).toString()+ProdTable.getValueAt(i,1).toString()+ProdTable.getValueAt(i,7).toString();
                                               
	                        String prodIDValue = ProdTable.getValueAt(i,0).toString()+
	                                             ProdTable.getValueAt(i,2).toString()+
	                                             combinesize;//ProdTable.getValueAt(i,4).toString();
                                size=combinesize;
                                clr=ProdTable.getValueAt(i,2).toString();
	                        psProdStatusUpdateQuery.setString(1, prodIDValue);
	                        BTrek.getMasterDB().preQueryToUpdateDB(psProdStatusUpdateQuery);                                
  	                	}                               
                                
                        // store all the MOs that are being updated
                        String MOValue = ProdTable.getValueAt(i,0).toString();
                        if(updateMOListVec.size() == 0){
                            updateMOListVec.add(MOValue);
                        }
                        else{
                            //check if the MO is already added: if so ignore, else add to the vector
                            for(int k=0; k < updateMOListVec.size(); k++){
                                if(updateMOListVec.elementAt(k).toString().equals(MOValue)){
                                    notFoundFlag = false;
                                }
                            }
                            if(notFoundFlag){
                                updateMOListVec.add(MOValue);
                            }
                            else{
                                //reset the flag
                                notFoundFlag = true;
                            }
                        }
                    }
                }
                //check if all the production under the MONo is completed
                // if so, set the MO status to complete
                for(int m=0; m < updateMOListVec.size(); m++){
                    psProdIncompleteCntQuery.setString(1, updateMOListVec.elementAt(m).toString());
                    Vector inCompleteCntVec = BTrek.getMasterDB().preQueryToVector(psProdIncompleteCntQuery);
                    //if found that any is not completed, set the new status for MO as prod
                    if(!inCompleteCntVec.elementAt(0).toString().equals("0")){
                        psMOStatusUpdateQuery.setString(1, updateMOListVec.elementAt(m).toString());                        
//                            Statement stmt = conn.createStatement();
//                            ResultSet rs =stmt.executeQuery("Select count(*) from MOQUANTITY where MONO='"+updateMOListVec.elementAt(m).toString()+"'");
//                            int count=0;
//                            while (rs.next())
//                            {
//                                count = rs.getInt(1);
//                            }
//                            rs =stmt.executeQuery("Select count(*) from PRODUCTION where MONO='"+updateMOListVec.elementAt(m).toString()+"' and STATUS='PROD'");
//                            int count1=0;
//                            while (rs.next())
//                            {
//                                count1 = rs.getInt(1);
//                            }
//                            if(count==count1)
//                            {
                                BTrek.getMasterDB().preQueryToUpdateDB(psMOStatusUpdateQuery);                                
//                            }
                    }
                    
//                    for(int j=0;j<ProdTable.getRowCount();j++)
//                    {
//                        String combinesize="";
//                        if(ProdTable.getValueAt(j,5).toString().equals("")&&ProdTable.getValueAt(j,6).toString().equals(""))    
//                        {
//                            combinesize = ProdTable.getValueAt(j,4).toString();
//                        }
//                        else
//                        {
//                            combinesize = ProdTable.getValueAt(j,5).toString()+ProdTable.getValueAt(j,6).toString()+ProdTable.getValueAt(j,4).toString()+ProdTable.getValueAt(j,1).toString()+ProdTable.getValueAt(j,7).toString();
//                        }               
//	                String prodIDValue = ProdTable.getValueAt(j,0).toString()+ProdTable.getValueAt(j,2).toString()+combinesize;//ProdTable.getValueAt(i,4).toString();
//                        size=combinesize;
//                        clr=ProdTable.getValueAt(j,2).toString();
//                        if(((Boolean)ProdTable.getValueAt(j,VIEW_OPTION_COLUMN)).booleanValue())
//                        {
//                            rs1 =st1.executeQuery("Select ORDERQTTY from MOQUANTITY where MONO='"+updateMOListVec.elementAt(m).toString()+"' and DESIGNCOLOR='"+clr+"' and SIZES='"+size+"'");
//                            while (rs1.next())
//                            {
//                                qty = rs1.getInt("ORDERQTTY");
//                            }
//                            qty=qty*2;
//                            st1.executeUpdate("UPDATE MOQUANTITY set ORDERQTTY='"+qty+"' where MONO='"+updateMOListVec.elementAt(m).toString()+"' and DESIGNCOLOR='"+clr+"' and SIZES='"+size+"'");
//                        }
//                    }
                }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            }
	        //reset to refresh tables
            retriveProdTable();
            if(viewMOIconButton.isSelected()){
                    displayProdMOTable();
            }
            else{
            displayProdTable();
            }
        }
    }

    private void clearSelection(){
        for (int i=0; i < ProdTable.getRowCount(); i++){
            ProdTable.setValueAt(new Boolean(false),i,VIEW_OPTION_COLUMN);
        }
    }

    private void setSelection(){
        int [] selRow = ProdTable.getSelectedRows();
        for(int i=0; i < selRow.length; i++){
            ProdTable.setValueAt(new Boolean(true),selRow[i],VIEW_OPTION_COLUMN);
        }
    }
    /********************************************
     * ListSelectionListenter -- Prod Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        int selectedRow;
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        if(le.getValueIsAdjusting()) {
            return;
        }
        if(lsm.isSelectionEmpty()) {
        }
        else {
            //Display the selected row in the edit form
            selectedRow = ProdTable.getSelectedRow();
            //show the selected entry in the ProdSearchCB
        }
    }
    /********************************************
     * MouseListenter -- Prod Table
     *
     ********************************************/
    public void mouseClicked(MouseEvent e){
        Object source = e.getSource();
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
        searchDesignTxt.setText("");
       //reset to refresh tables
        retriveProdTable();
        if(viewMOIconButton.isSelected()){
                displayProdMOTable();
        }
        else{
        displayProdTable();
        }
    }
}
