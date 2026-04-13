// $Id: ChangeBundle.java,v 1.6 2006/07/05 01:50:13 Singapore Machinery Exp $

/*********************************************************
 * Created by ZhenXing
 * Date: 15 Sept 2004
 *
 *********************************************************/

package com.smartmrt.tool;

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

public class ViewLoadBundle extends JFrame implements ActionListener, CaretListener, WindowListener, ListSelectionListener{
    JFrame LBFrame;
    JPanel framePane;
    SimpleInternalFrame LBPanel,calendarSIF;
    ViewLoadMultiDateChooser dateChooserCal;
    // Display components
    static int H_GAP = 8;
    static int V_GAP = 8;
    // Display Bundle Details table size
    int sizeDBTWidth = 600;
    int sizeDBTHeight = 400;
    // Number display
    int c1;
    int c2;
    int c3;
    int finalcnt;
    int mnfinalcnt;
    //buttons & Field
    JTextField totalTicketLoadedTxt;
    JTextField totalPcsLoadedTxt;
    JTextField chosenDateTxt;
    JTextField TicketNoTxt;
    
    JTable sizeDBTable;
    JTable selDateTable;
    JScrollPane sizeDBSclPane;
    TableSorter sorter;
    
    JButton clearButton, selectAllButton, viewLoadBundleButton, hideButton;
    JButton todayButton;
    JButton printButton;
    JButton viewCalendarButton;
    JButton closeButton;
    JButton turnOnButton;
    JButton deleteButton;
    JButton searchTicketNoButton;
    
    JRadioButton ByMONoRButton, ByProdRButton, ByGroupRButton;
    ButtonGroup RButtonTicket;
    
    JComboBox shiftCB;
    
    Vector selDateColName = new Vector();
    Vector selDateRowData = new Vector();
    Vector returnSelDateVec;
    Vector LoadBundleDateSelVec = new Vector();
    Vector MONoColNames;
    Vector ProdColNames;
    Vector GroupColNames;
    Vector MONOdata = new Vector();
    Vector CombMONOdata = new Vector();
    Vector Proddata =  new Vector();
    Vector CombProddata = new Vector();
    Vector Groupdata = new Vector();
    Vector CombGroupdata = new Vector();
    Vector finalProdVec = new Vector();
    Vector finalsumProdVec = new Vector();
    Vector filterMonoVec = new Vector();
    Vector finalMonoVec = new Vector();
    Vector SelBundleDBVec = new Vector();
    
    java.util.Date startDate;
    java.util.Date endDate;
    
    boolean ProdTableRecExist = false;
    boolean FinalProdTableRecExist = false;
    boolean MONORecExist = false;
    boolean finalMONORecExist = false;
    
    DBInterface bundleDB = null;
    
    int lastChosenCBIndex = 0;
    
    // Query for different grouping by radio button
    static String selMONODB = "Select MONo, Sum(PieceCnt) "+
            "From LoadBundle WHERE ProdLine=? AND CurWkDate >= ? AND CurWkDate < ? and Shift like ?" +
            "Group by MONo";
    
    static String selMONODBNoShift = "Select MONo, Sum(PieceCnt) "+
            "From LoadBundle WHERE ProdLine=? AND CurWkDate >= ? AND CurWkDate < ? " +
            "Group by MONo";
    
    static String selProdDB = "Select MONo, DesignCode, DesignColor, DesignSize, Sum(PieceCnt) "+
            "From LoadBundle WHERE ProdLine=? AND CurWkDate >= ? AND CurWkDate < ? and Shift like ? " +
            "Group by MONo, DesignCode, DesignColor, DesignSize";
    
    static String selProdDBNoShift = "Select MONo, DesignCode, DesignColor, DesignSize, Sum(PieceCnt) "+
            "From LoadBundle WHERE ProdLine=? AND CurWkDate >= ? AND CurWkDate < ?  " +
            "Group by MONo, DesignCode, DesignColor, DesignSize";
    
    static String selGroupDB = "Select MONo, DesignCode, DesignColor, DesignSize, "+
            "TicketNo, BundleNo, LoadTime, PieceCnt "+
            "From LoadBundle "+
            "WHERE ProdLine=? AND CurWkDate >= ? AND CurWkDate < ? and Shift like ?" +
            "ORDER BY LoadTime";
    
    static String selGroupDBNoShift = "Select MONo, DesignCode, DesignColor, DesignSize, "+
            "TicketNo, BundleNo, LoadTime, PieceCnt "+
            "From LoadBundle "+
            "WHERE ProdLine=? AND CurWkDate >= ? AND CurWkDate < ? " +
            "ORDER BY LoadTime";
    
    static String selBundleDB = "SELECT BUNDLENO,MONO,DESIGNCODE,DESIGNCOLOR,DESIGNSIZE,CURWKDATE FROM BUNDLE "+
            "WHERE BUNDLENO = ? AND MONO = ? AND DESIGNCODE = ? AND "+
            "DESIGNCOLOR = ? AND DESIGNSIZE = ?";
    
    static PreparedStatement psSelGroup;
    static PreparedStatement psSelProd;
    static PreparedStatement psSelMONO;
    static PreparedStatement psSelGroupNoShift;
    static PreparedStatement psSelProdNoShift;
    static PreparedStatement psSelMONONoShift;
    static PreparedStatement psSelBundleDB;
    //constructor
    public ViewLoadBundle(){
        super(BTrek.getRBString("ViewLoadBundleTitle"));
        
        selDateColName.add(BTrek.getRBString("TCPCDayNo"));
        selDateColName.add(BTrek.getRBString("TCPCSelDay"));
        
        MONoColNames = new Vector();
        MONoColNames.add(BTrek.getRBString("TCMCDBNum"));
        MONoColNames.add(BTrek.getRBString("TCMONo"));
        MONoColNames.add(BTrek.getRBString("TCSklTotalPcsCnt"));
        
        ProdColNames = new Vector();
        ProdColNames.add(BTrek.getRBString("TCMCDBNum"));
        ProdColNames.add(BTrek.getRBString("TCMONo"));
        ProdColNames.add(BTrek.getRBString("TCMODesign"));
        ProdColNames.add(BTrek.getRBString("TCCSDBColor"));
        ProdColNames.add(BTrek.getRBString("TCCSDBSize"));
        ProdColNames.add(BTrek.getRBString("TCSklTotalPcsCnt"));
        
        GroupColNames = new Vector();
        GroupColNames.add(BTrek.getRBString("TCMCDBNum"));
        GroupColNames.add(BTrek.getRBString("TCMONo"));
        GroupColNames.add(BTrek.getRBString("TCMODesign"));
        GroupColNames.add(BTrek.getRBString("TCCSDBColor"));
        GroupColNames.add(BTrek.getRBString("TCCSDBSize"));
        GroupColNames.add(BTrek.getRBString("TCTicketNo"));
        GroupColNames.add(BTrek.getRBString("TCEmpInsBundleNo"));
        GroupColNames.add(BTrek.getRBString("TCLoadTime"));
        GroupColNames.add(BTrek.getRBString("TCSklTotalPcsCnt"));
        
        LBFrame = this;
        this.addWindowListener(this);
        
        createContent();
        displaySelectedDate();
        
        pack();
        int frameWidth = LBFrame.getWidth();
        int frameHeight = LBFrame.getHeight();
        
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
        // pre-compile the SQL prestatment
        try{
            psSelMONO = BTrek.getDB().getPreStat(selMONODB);
            psSelProd = BTrek.getDB().getPreStat(selProdDB);
            psSelGroup = BTrek.getDB().getPreStat(selGroupDB);
            psSelMONONoShift = BTrek.getDB().getPreStat(selMONODBNoShift);
            psSelProdNoShift = BTrek.getDB().getPreStat(selProdDBNoShift);
            psSelGroupNoShift = BTrek.getDB().getPreStat(selGroupDBNoShift);
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        try{
            bundleDB = new DBInterface(true);
            psSelBundleDB = bundleDB.getPreStat(selBundleDB);
        } catch (Exception ex){
            System.err.println("bundleDB connection error!:\n"+ex);
        }
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = LBFrame.getContentPane();
        JPanel lbPane = new JPanel();
        lbPane.setLayout(new GridLayout(1,3));
        lbPane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,0,H_GAP));
        //created LB panel
        LBPanel();
        JPanel lbBorderPane = new JPanel();
        lbBorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        lbBorderPane.setLayout(new BorderLayout());
        lbBorderPane.add(LBPanel, BorderLayout.CENTER);
        lbPane.add(lbBorderPane);
        //created print button panel
        printButton = createPrintButton();
        framePane = new JPanel();
        framePane.setLayout(new BorderLayout());
        framePane.add(createCalendarPanel(), BorderLayout.WEST);
        framePane.add(lbPane, BorderLayout.CENTER);
        
        contentPane.add(framePane, BorderLayout.CENTER);
    }
    
    private SimpleInternalFrame createCalendarPanel(){
        int numShift = BTrek.getWorkShift().getTotalShift();
        Vector shiftNumVec = new Vector();
        shiftNumVec.add(BTrek.getRBString("AllShift"));
        for(int i=0; i < numShift; i++){
            shiftNumVec.add(String.valueOf(i+1));
        }
        shiftCB = new JComboBox(shiftNumVec);
        shiftCB.addActionListener(this);
        chosenDateTxt = new JTextField(); //dummy field use as a listening object to selection
        chosenDateTxt.addCaretListener(this);
        dateChooserCal = new ViewLoadMultiDateChooser(chosenDateTxt,shiftCB);
        //set default selected shift
        todayButton = new JButton(BTrek.getRBString("TodayButton"));
        clearButton = new JButton(BTrek.getRBString("ClearButton"));
        selectAllButton = new JButton(BTrek.getRBString("SelectAllButton"));
        viewLoadBundleButton = new JButton("<HTML><STRONG>"+BTrek.getRBString("ViewButton")+"</STRONG></HTML>");
        hideButton = new JButton(BTrek.getRBString("HideCalButton"));
        todayButton.addActionListener(this);
        clearButton.addActionListener(this);
        selectAllButton.addActionListener(this);
        viewLoadBundleButton.addActionListener(this);
        hideButton.addActionListener(this);
        FormLayout layout = new FormLayout(
                "5dlu:G, F:30dlu,R:P,4dlu, 60dlu, 5dlu:G", // all columns
                "P, 4dlu, P, 4dlu, P, 4dlu, P");  //4 rows
        
        PanelBuilder formBuilder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();
        
        formBuilder.addLabel(BTrek.getRBString("PCShift"), cc.xy(3, 1));
        formBuilder.add(shiftCB, cc.xy(5, 1));
        formBuilder.add(todayButton, cc.xywh(2, 3,2,1));
        formBuilder.add(clearButton, cc.xywh(2, 5,2,1));
        formBuilder.add(selectAllButton, cc.xy(5, 3));
        formBuilder.add(viewLoadBundleButton, cc.xy(5, 5));
        formBuilder.addSeparator(BTrek.getRBString("PCSelDayTitle"), cc.xywh(2, 7, 4, 1));
        // -------------- create selection Table --------------
        
        selDateTable = new JTable();
        selDateTable.setEnabled(false);
        
        JScrollPane selDateSclPane = new JScrollPane(selDateTable);
        selDateSclPane.setPreferredSize(new Dimension(50, 50));
        selDateSclPane.setMinimumSize(new Dimension(50, 50));
        
        selDateSclPane.setBorder(BorderFactory.createMatteBorder(1,
                0,
                0,
                0,
                Color.LIGHT_GRAY));
        selDateSclPane.getViewport().setBackground(Color.WHITE);
        JPanel formCenterPane = new JPanel(new BorderLayout());
        formCenterPane.add(formBuilder.getPanel(), BorderLayout.NORTH);
        formCenterPane.add(selDateSclPane, BorderLayout.CENTER);
        // -------------- create button pane -------------------------
        JPanel bottomButtonPane = ButtonBarFactory.buildLeftAlignedBar(hideButton);
        bottomButtonPane.setBorder(new CompoundBorder(BorderFactory.createMatteBorder(1,
                0,
                0,
                0,
                Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(5,15,6,15)));
        // ----------------  put everything together --------------------------
        
        calendarSIF = new SimpleInternalFrame(BTrek.getRBString("VLB_DateChooser"));
        JPanel SIFContent = new JPanel();
        
        // ---- user of BorderLayout
        SIFContent.setLayout(new BorderLayout());
        SIFContent.add(dateChooserCal, BorderLayout.NORTH);
        SIFContent.add(formCenterPane, BorderLayout.CENTER);
        SIFContent.add(bottomButtonPane, BorderLayout.SOUTH);
        calendarSIF.add(SIFContent, BorderLayout.CENTER);
        return calendarSIF;
    }
    
    private void displaySelectedDate(){
        //clear vector
        selDateRowData.removeAllElements();
        returnSelDateVec = dateChooserCal.getSelDateVec();
        if (returnSelDateVec.size() > 0){
            for(int i=0; i < returnSelDateVec.size(); i++){
                Vector newRow = new Vector();
                newRow.add(new Integer(i+1));
                newRow.add(returnSelDateVec.elementAt(i));
                selDateRowData.add(newRow);
            }
        }
        
        MyTableModel newTableModel = new MyTableModel(selDateRowData, selDateColName);
        selDateTable.setModel(newTableModel);
        
        int [] widthSize = {20, 60};
        for(int i=0; i < widthSize.length; i++){
            //adjust the column width
            TableColumn column = null;
            column = selDateTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            if(i == 1){
                column.setCellRenderer(new SMRTDateRenderer(SwingConstants.CENTER));
            } else{
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                if(i == 0){
                    colRenderer.setBackground(Color.LIGHT_GRAY);
                }
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
    }
    /***************************************************
     * Creating LBPanel
     ***************************************************/
    private void LBPanel(){
        LBPanel = new SimpleInternalFrame(BTrek.getRBString("VLB_BundleDetails"));
        
        JPanel LBPanelContent = new JPanel();
        LBPanelContent.setLayout(new BorderLayout());
        
        //create and show database table
        sizeDBTable = new JTable();
        
        sizeDBSclPane = new JScrollPane(sizeDBTable);
        sizeDBSclPane.setPreferredSize(new Dimension(sizeDBTWidth,sizeDBTHeight));
        sizeDBSclPane.setMinimumSize(new Dimension(sizeDBTWidth,sizeDBTHeight));
        sizeDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        sizeDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        sizeDBSclPane.getViewport().setBackground(Color.WHITE);
        
        // total bundle & piece loaded
        totalTicketLoadedTxt = new JTextField();
        totalTicketLoadedTxt.setHorizontalAlignment(JTextField.RIGHT);
        
        totalPcsLoadedTxt = new JTextField();
        totalPcsLoadedTxt.setHorizontalAlignment(JTextField.RIGHT);
        
        TicketNoTxt = new JTextField();
        TicketNoTxt.setHorizontalAlignment(JTextField.LEFT);
        
        searchTicketNoButton = new JButton(BTrek.getRBString("SearchButton"));
        searchTicketNoButton.addActionListener(this);
        
        ByGroupRButton = new JRadioButton(BTrek.getRBString("VLB_ViewByGrp"));
        ByProdRButton = new JRadioButton(BTrek.getRBString("VLB_ViewByProd"));
        ByMONoRButton = new JRadioButton(BTrek.getRBString("VLB_ViewByMONo"));
        
        ByGroupRButton.setOpaque(false);
        ByProdRButton.setOpaque(false);
        ByMONoRButton.setOpaque(false);
        
        ByGroupRButton.addActionListener(this);
        ByProdRButton.addActionListener(this);
        ByMONoRButton.addActionListener(this);
        
        RButtonTicket = new ButtonGroup();
        RButtonTicket.add(ByGroupRButton);
        RButtonTicket.add(ByProdRButton);
        RButtonTicket.add(ByMONoRButton);
        ByGroupRButton.setSelected(true);
        
        FormLayout searchDateLayout = new FormLayout(
                "5dlu,P,5dlu,50dlu,5dlu,P,5dlu:G,P,5dlu,40dlu,10dlu,P,5dlu,40dlu,5dlu",
                "5dlu,P,5dlu,P");
        PanelBuilder searchDatebuilder = new PanelBuilder(searchDateLayout);
        CellConstraints cc = new CellConstraints();
        
        searchDatebuilder.addLabel(BTrek.getRBString("TCTicketNo"), cc.xy(2,2));
        searchDatebuilder.add(TicketNoTxt, cc.xy(4,2));
        searchDatebuilder.add(searchTicketNoButton, cc.xy(6,2));
        searchDatebuilder.addLabel(BTrek.getRBString("VLB_TotalBundle"), cc.xy(8,2));
        searchDatebuilder.add(totalTicketLoadedTxt, cc.xy(10,2));
        searchDatebuilder.addLabel(BTrek.getRBString("VLB_TotalPcs"), cc.xy(12,2));
        searchDatebuilder.add(totalPcsLoadedTxt, cc.xy(14,2));
        //create the radio panel
        FormLayout radioBarLayout = new FormLayout("5dlu,P,10dlu,P,10dlu,P,5dlu","4dlu,P,4dlu");
        PanelBuilder radioBarBuilder = new PanelBuilder(radioBarLayout);
        radioBarBuilder.add(ByMONoRButton, cc.xy(2,2));
        radioBarBuilder.add(ByProdRButton, cc.xy(4,2));
        radioBarBuilder.add(ByGroupRButton, cc.xy(6,2));
        radioBarBuilder.getPanel().setBackground(new Color(220,215,200));
        radioBarBuilder.getPanel().setBorder(BorderFactory.createMatteBorder(1,0,0,0,Color.LIGHT_GRAY));
        searchDatebuilder.add(radioBarBuilder.getPanel(),cc.xywh(1,4,15,1));
        //buttonPane ---------------------------------------
        viewCalendarButton = new JButton(BTrek.getRBString("ViewCalButton"));
        viewCalendarButton.setEnabled(false);
        viewCalendarButton.addActionListener(this);
        
        deleteButton = new JButton(BTrek.getRBString("DelButton"));
        deleteButton.addActionListener(this);
        
        turnOnButton = new JButton("<>");
        turnOnButton.addActionListener(this);
        
        closeButton = createCloseButton();
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(viewCalendarButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGlue();
        buttonBuilder.addFixed(deleteButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(turnOnButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);
        buttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel closePane = buttonBuilder.getPanel();
        closePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        
        JPanel sizeEditPane = new JPanel();
        sizeEditPane.setLayout(new BorderLayout());
        sizeEditPane.setBackground(new Color(220,215,200));
        sizeEditPane.setBorder(BorderFactory.createEmptyBorder(1,1,1,1));
        sizeEditPane.add(closePane, BorderLayout.SOUTH);
        
        LBPanelContent.add(searchDatebuilder.getPanel(), BorderLayout.NORTH);
        LBPanelContent.add(sizeDBSclPane, BorderLayout.CENTER);
        LBPanelContent.add(sizeEditPane, BorderLayout.SOUTH);
        
        LBPanel.setContent(LBPanelContent);
    }
    
    /********************************************
     * ListSelectionListener -- TrackBundleDBTable Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        if(le.getValueIsAdjusting()) {
            //System.out.println("values is changing");
            return;
        }
        if(lsm.isSelectionEmpty()) {
            //JOptionPane.showMessageDialog(null,"no row is selected");
            if(lsm == sizeDBTable.getSelectionModel()){
                deleteButton.setEnabled(false);
            }
            deleteButton.setEnabled(false);
        } else {
            if(lsm == sizeDBTable.getSelectionModel()){
                deleteButton.setEnabled(false);
            }
            if(sizeDBTable.getSelectedRow() >=0){
            }
        }
    }
    /*******************************************************************
     *  Internal Functions/Procedures
     *
     *  1) Display Function and Configuration Functions on the
     *     display components
     *  2) ACTION functions for the table selection and buttions
     *  3) Other util functions ie createCloseButtons, enableEditForm
     *******************************************************************/
    /*******************************************
     * refresh ComboBox
     *******************************************/
    private void refreshShiftCB(){
        Vector shiftNumVec = new Vector();
        DefaultComboBoxModel shiftNumModel;
        try{
            int numShift = BTrek.getWorkShift().getTotalShift();
            //refresh shiftNum CB
            shiftNumVec.add(BTrek.getRBString("AllShift"));
            for(int i=0; i < numShift; i++){
                shiftNumVec.add(String.valueOf(i+1));
            }
            shiftNumModel = new DefaultComboBoxModel(shiftNumVec);
            shiftCB.setModel(shiftNumModel);
            //select back the last selected Index
            if(lastChosenCBIndex < shiftCB.getItemCount()){
                shiftCB.setSelectedIndex(lastChosenCBIndex);
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, "ViewLoadBundle: refreshShiftCB()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame(){
        deleteButton.setEnabled(false);
        //call the generic show()
        LBFrame.show();
        if(LBFrame.getState() == Frame.ICONIFIED){
            LBFrame.setState(Frame.NORMAL);
        }
        LBFrame.toFront();
        dateChooserCal.clearAllSelection();
        //update current production
        EWLUTIL.updCurEWL();
        dateChooserCal.refreshDataNUpdCalView(); //update calendar when there is EWL update
        refreshShiftCB();
        //reset to refresh tables
        viewLoadBundleAction();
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
               // PrintSMRT.printColorNSize();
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
    
    
    /*********
     * ActionListener
     **********/
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if(source == hideButton){
            framePane.remove(calendarSIF);
            viewCalendarButton.setEnabled(true);
            framePane.updateUI();
        } else if(source == viewCalendarButton){
            framePane.add(calendarSIF, BorderLayout.WEST);
            viewCalendarButton.setEnabled(false);
            framePane.updateUI();
        } else if(source == todayButton){
            dateChooserCal.today();
            viewLoadBundleAction();
        } else if(source == clearButton){
            dateChooserCal.clearAllSelection();
            viewLoadBundleAction();
            //DisplayByOption();
        } else if(source == selectAllButton){
            dateChooserCal.selectWholeMonth();
        } else if(source == viewLoadBundleButton){
            //update current production
            EWLUTIL.updCurEWL();
            dateChooserCal.refreshDataNUpdCalView();
            viewLoadBundleAction();
        } else if(source == ByGroupRButton ||
                source == ByProdRButton || source == ByMONoRButton){
                DisplayByOption();
        } else if(source == turnOnButton){
            deleteButton.setEnabled(true);
        } else if(source == deleteButton){
            if(ByGroupRButton.isSelected()){
                deleteBundleLoad();
            }
        } else if(source == searchTicketNoButton){
            if(ByGroupRButton.isSelected()){
                sorter.sortByColumn(5);
                SMCUtility.searchTableExact(TicketNoTxt.getText().trim(), 5, sizeDBSclPane);
            }
        } else if(source == shiftCB){
            lastChosenCBIndex = shiftCB.getSelectedIndex();
            //System.out.println("Update Calendar via change of shift");
            dateChooserCal.refreshDataNUpdCalView();
        }
        
    }
    
    public void deleteBundleLoad(){
        int selRow = sizeDBTable.getSelectedRow();
        String MONOValue = sizeDBTable.getValueAt(selRow,1).toString();
        String DesignCodeValue = sizeDBTable.getValueAt(selRow,2).toString();
        String DesignColorValue = sizeDBTable.getValueAt(selRow,3).toString();
        String DesignSizeValue = sizeDBTable.getValueAt(selRow,4).toString();
        //int TicketNoValue = Integer.parseInt(sizeDBTable.getValueAt(selRow,5).toString());
        String TicketNoValue = sizeDBTable.getValueAt(selRow,5).toString();
        int BundleNoValue = Integer.parseInt(sizeDBTable.getValueAt(selRow,6).toString());
        
        if(selRow >= 0){
            
            try{
                psSelBundleDB.setInt(1,BundleNoValue);
                psSelBundleDB.setString(2,MONOValue);
                psSelBundleDB.setString(3,DesignCodeValue);
                psSelBundleDB.setString(4,DesignColorValue);
                psSelBundleDB.setString(5,DesignSizeValue);
                SelBundleDBVec = bundleDB.preQueryToVector(psSelBundleDB);
                
                for(int k=0; k < SelBundleDBVec.size(); k++){
                    
                    if(BundleNoValue == Integer.parseInt((((Vector)SelBundleDBVec.elementAt(k)).elementAt(0).toString())) &&
                            MONOValue.equals((((Vector)SelBundleDBVec.elementAt(k)).elementAt(1).toString())) &&
                            DesignCodeValue.equals((((Vector)SelBundleDBVec.elementAt(k)).elementAt(2).toString())) &&
                            DesignColorValue.equals((((Vector)SelBundleDBVec.elementAt(k)).elementAt(3).toString())) &&
                            DesignSizeValue.equals((((Vector)SelBundleDBVec.elementAt(k)).elementAt(4).toString()))){
                        JOptionPane.showMessageDialog(null,BTrek.getRBString("VLB_ErrRecInUse"), BTrek.getRBString("Message"), 1);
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
            //check to confirm if you really want to clear this entry
            String confirmTxt = BTrek.getRBString("VLB_DelCfmMsg");
            
            String confirmTitle = BTrek.getRBString("DelConfirmTitle");
            Object[] options = { BTrek.getRBString("YES_Msg"), BTrek.getRBString("NO_Msg") };
            
            int selectedValue = JOptionPane.showOptionDialog(null, confirmTxt, confirmTitle,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                    null, options, options[1]);
            
            if(selectedValue == 0){
                String Production_Line = BTrek.getProductionLine();
                try{
                    
                    String delLoadBundle = " DELETE FROM LOADBUNDLE WHERE " +
                            " MONO = '"+MONOValue+"' AND DESIGNCODE = '"+DesignCodeValue+"' AND DESIGNCOLOR = '"+DesignColorValue+"' AND " +
                            " DESIGNSIZE = '"+DesignSizeValue+"' AND TICKETNO = '"+TicketNoValue+"' AND BUNDLENO = "+BundleNoValue+" AND " +
                            " PRODLINE = '"+Production_Line+"' ";
                    BTrek.getDB().queryToUpdateDB(delLoadBundle);
                    
                    String delBundle = " DELETE FROM BUNDLE WHERE " +
                            " MONO = '"+MONOValue+"' AND DESIGNCODE = '"+DesignCodeValue+"' AND DESIGNCOLOR = '"+DesignColorValue+"' AND " +
                            " DESIGNSIZE = '"+DesignSizeValue+"' AND  BUNDLENO = "+BundleNoValue+"  ";
                    
                    BTrek.getDB().queryToUpdateDB(delBundle);
                    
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
                deleteButton.setEnabled(false);
                viewLoadBundleAction();
            }
        }
    }
    // find the record store under the selected date
    private void viewLoadBundleAction(){
        boolean startDateFlag = true;
        boolean consecutiveDateFlag = false;
        
        startDate = null;
        endDate = null;
        
        int nextDay_Day = 0;
        int nextDay_Month = 0;
        int nextDay_Year = 0;
        GregorianCalendar calTmp = new GregorianCalendar();
        
        LoadBundleDateSelVec.clear(); //clear old values
        
        Vector newRow = null;
        
        //obtain the selected dates and then sort to them into various consecutive date ranges
        
        //store this for printing
        for(int i=0; i < selDateTable.getRowCount(); i++){
            //loop to find the selected date range
            //set the date to current selected date
            calTmp.setTime((java.util.Date)selDateTable.getValueAt(i, 1));
            //reset the time to the begining of the day
            calTmp.set(Calendar.HOUR_OF_DAY, 0);
            calTmp.set(Calendar.MINUTE, 0);
            calTmp.set(Calendar.SECOND, 0);
            calTmp.set(Calendar.MILLISECOND, 0);
            //check if the next day is the consecutive date with the current selected date
            if(calTmp.get(Calendar.DAY_OF_MONTH) == nextDay_Day &&
                    calTmp.get(Calendar.MONTH) == nextDay_Month &&
                    calTmp.get(Calendar.YEAR) == nextDay_Year){
                
                consecutiveDateFlag = true;
            } else{
                consecutiveDateFlag = false;
            }
            if(startDateFlag){ //start date
                //store the startDate and obtain the next day of the start day to check for consecutive date
                newRow = new Vector();
                startDate = calTmp.getTime();
                endDate = startDate;
                newRow.add(startDate);
                
                startDateFlag = false;
                
            } else{ //end date
                //check if the current date is the consecutive date
                // if yes, set new end date, check for the next consecutive date
                // if no, store current date as the en
                if(consecutiveDateFlag){
                    endDate = calTmp.getTime(); //set new end date
                } else{
                    //store the end date and store a new startdate
                    newRow.add(endDate);
                    LoadBundleDateSelVec.add(newRow);
                    //store the startDate and obtain the next day of the start day to check for consecutive date
                    newRow = new Vector();
                    startDate = calTmp.getTime();
                    endDate = startDate; //new endDate
                    newRow.add(startDate);
                }
            }
            //set the nextDay variable
            calTmp.add(Calendar.DAY_OF_MONTH, 1);
            nextDay_Day = calTmp.get(Calendar.DAY_OF_MONTH);
            nextDay_Month = calTmp.get(Calendar.MONTH);
            nextDay_Year = calTmp.get(Calendar.YEAR);
        }
        
        //add the last end date selection
        if(selDateTable.getRowCount() > 0){
            newRow.add(endDate);
            LoadBundleDateSelVec.add(newRow);
        }
        //for each date range, find the ProdID and combine them together
        //System.out.println("Prod Date Selection Range: *************************************************** ");
        CombMONOdata.clear();
        CombProddata.clear();
        CombGroupdata.clear();
        finalProdVec.clear();
        filterMonoVec.clear();
        
        c1 = 0;
        c2 = 0;
        c3 = 0;
        
        for(int i = 0; i < LoadBundleDateSelVec.size(); i++){
            Vector curRow = (Vector)LoadBundleDateSelVec.elementAt(i);
            
            startDate = (java.util.Date)curRow.elementAt(0);
            endDate = (java.util.Date)curRow.elementAt(1);
            
            calTmp.setTime(endDate);
            calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
            endDate = calTmp.getTime();
            
            try {
                String shiftNum = shiftCB.getSelectedItem().toString();
                
                // Put View by MONO Query into Vector
                if(shiftNum.equals(BTrek.getRBString("AllShift"))){
                    //shiftNum = "%";
                    psSelMONONoShift.setString(1, BTrek.getProductionLine());
                    psSelMONONoShift.setDate(2, new java.sql.Date(startDate.getTime()));
                    psSelMONONoShift.setDate(3, new java.sql.Date(endDate.getTime()));
                    MONOdata = BTrek.getDB().preQueryToVectorWithIndex(psSelMONONoShift);
                    
                } else{
                    shiftNum = shiftNum + '%';
                    psSelMONO.setString(1, BTrek.getProductionLine());
                    psSelMONO.setDate(2, new java.sql.Date(startDate.getTime()));
                    psSelMONO.setDate(3, new java.sql.Date(endDate.getTime()));
                    psSelMONO.setString(4, shiftNum);
                    MONOdata = BTrek.getDB().preQueryToVectorWithIndex(psSelMONO);
                    
                }
                // for each date range put the result data into vector
                // add the record line by line
                for(int l=0; l < MONOdata.size(); l++){
                    c1++;
                    Vector completeMONOLBRow = new Vector();
                    completeMONOLBRow.add(new Integer(c1));
                    completeMONOLBRow.add(((Vector)MONOdata.elementAt(l)).elementAt(1));
                    completeMONOLBRow.add(((Vector)MONOdata.elementAt(l)).elementAt(2));
                    CombMONOdata.add(completeMONOLBRow);
                }
                
                // Put View by Production Query into Vector
                
                if(shiftNum.equals(BTrek.getRBString("AllShift"))){
                    psSelProdNoShift.setString(1, BTrek.getProductionLine());
                    psSelProdNoShift.setDate(2, new java.sql.Date(startDate.getTime()));
                    psSelProdNoShift.setDate(3, new java.sql.Date(endDate.getTime()));
                    Proddata = BTrek.getDB().preQueryToVectorWithIndex(psSelProdNoShift);
                } else {
                    psSelProd.setString(1, BTrek.getProductionLine());
                    psSelProd.setDate(2, new java.sql.Date(startDate.getTime()));
                    psSelProd.setDate(3, new java.sql.Date(endDate.getTime()));
                    psSelProd.setString(4, shiftNum);
                    Proddata = BTrek.getDB().preQueryToVectorWithIndex(psSelProd);
                }
                // for each date range put the result data into vector
                // add the record line by line
                for(int k=0; k < Proddata.size(); k++){
                    c2++;
                    Vector completeprodLBRow = new Vector();
                    completeprodLBRow.add(new Integer(c2));
                    completeprodLBRow.add(((Vector)Proddata.elementAt(k)).elementAt(1));
                    completeprodLBRow.add(((Vector)Proddata.elementAt(k)).elementAt(2));
                    completeprodLBRow.add(((Vector)Proddata.elementAt(k)).elementAt(3));
                    completeprodLBRow.add(((Vector)Proddata.elementAt(k)).elementAt(4));
                    completeprodLBRow.add(((Vector)Proddata.elementAt(k)).elementAt(5));
                    CombProddata.add(completeprodLBRow);
                }
                
                // Put View by Grouping Query into Vector
                
                if(shiftNum.equals(BTrek.getRBString("AllShift"))){
                    psSelGroupNoShift.setString(1, BTrek.getProductionLine());
                    psSelGroupNoShift.setDate(2, new java.sql.Date(startDate.getTime()));
                    psSelGroupNoShift.setDate(3, new java.sql.Date(endDate.getTime()));
                    Groupdata = BTrek.getDB().preQueryToVectorWithIndex(psSelGroupNoShift);
                } else {
                    psSelGroup.setString(1, BTrek.getProductionLine());
                    psSelGroup.setDate(2, new java.sql.Date(startDate.getTime()));
                    psSelGroup.setDate(3, new java.sql.Date(endDate.getTime()));
                    psSelGroup.setString(4, shiftNum);
                    Groupdata = BTrek.getDB().preQueryToVectorWithIndex(psSelGroup);
                }
                // for each date range put the result data into vector
                // add the record line by line
                for(int j=0; j < Groupdata.size(); j++){
                    c3++;
                    Vector completeLoadBundleRow = new Vector();
                    completeLoadBundleRow.add(new Integer(c3));
                    completeLoadBundleRow.add(((Vector)Groupdata.elementAt(j)).elementAt(1));
                    completeLoadBundleRow.add(((Vector)Groupdata.elementAt(j)).elementAt(2));
                    completeLoadBundleRow.add(((Vector)Groupdata.elementAt(j)).elementAt(3));
                    completeLoadBundleRow.add(((Vector)Groupdata.elementAt(j)).elementAt(4));
                    completeLoadBundleRow.add(((Vector)Groupdata.elementAt(j)).elementAt(5));
                    completeLoadBundleRow.add(((Vector)Groupdata.elementAt(j)).elementAt(6));
                    completeLoadBundleRow.add(((Vector)Groupdata.elementAt(j)).elementAt(7));
                    completeLoadBundleRow.add(((Vector)Groupdata.elementAt(j)).elementAt(8));
                    CombGroupdata.add(completeLoadBundleRow);
                }
            } catch (SQLException sqle){
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            }
        }
        // Filter View by Production
        finalcnt = 0;
        int TotalLoaded = 0;
        finalsumProdVec.clear();
        
        for(int p=0; p < CombProddata.size(); p++){
            finalcnt++;
            Vector finalProdRowVec = new Vector();
            TotalLoaded = TotalLoaded + Integer.parseInt(((Vector)CombProddata.elementAt(p)).elementAt(5).toString());
            
            if(finalProdVec.size() > 0){
                
                for(int f=0 ; f < finalProdVec.size(); f++){
                    
                    if(((Vector)finalProdVec.elementAt(f)).elementAt(1).toString().equals(((Vector)CombProddata.elementAt(p)).elementAt(1).toString()) &&
                            ((Vector)finalProdVec.elementAt(f)).elementAt(2).toString().equals(((Vector)CombProddata.elementAt(p)).elementAt(2).toString()) &&
                            ((Vector)finalProdVec.elementAt(f)).elementAt(3).toString().equals(((Vector)CombProddata.elementAt(p)).elementAt(3).toString()) &&
                            ((Vector)finalProdVec.elementAt(f)).elementAt(4).toString().equals(((Vector)CombProddata.elementAt(p)).elementAt(4).toString())){
                        
                        ProdTableRecExist = true;
                    }
                }
                
                if(ProdTableRecExist == false){
                    finalProdRowVec.add(new Integer(finalcnt));
                    finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(1));
                    finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(2));
                    finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(3));
                    finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(4));
                    finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(5));
                    finalProdVec.add(finalProdRowVec);
                }
            }else{
                finalProdRowVec.add(new Integer(finalcnt));
                finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(1));
                finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(2));
                finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(3));
                finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(4));
                finalProdRowVec.add(((Vector)CombProddata.elementAt(p)).elementAt(5));
                finalProdVec.add(finalProdRowVec);
            }
            
            ProdTableRecExist = false;
            
            totalPcsLoadedTxt.setText(String.valueOf(TotalLoaded));
        }
        // Sum by production
        int curSum = 0;
        int Lastcnt = 0;
        
        if(finalProdVec.size()>0){
            
            for(int s=0; s<finalProdVec.size(); s++){
                Lastcnt++;
                Vector LastProdRowVec = new Vector();
                curSum = Integer.parseInt(((Vector)finalProdVec.elementAt(s)).elementAt(5).toString());
                
                int ProdSum = 0;
                for(int r=0;  r< CombProddata.size(); r++){
                    if(((Vector)finalProdVec.elementAt(s)).elementAt(1).toString().equals(((Vector)CombProddata.elementAt(r)).elementAt(1).toString()) &&
                            ((Vector)finalProdVec.elementAt(s)).elementAt(2).toString().equals(((Vector)CombProddata.elementAt(r)).elementAt(2).toString()) &&
                            ((Vector)finalProdVec.elementAt(s)).elementAt(3).toString().equals(((Vector)CombProddata.elementAt(r)).elementAt(3).toString()) &&
                            ((Vector)finalProdVec.elementAt(s)).elementAt(4).toString().equals(((Vector)CombProddata.elementAt(r)).elementAt(4).toString())){
                        
                        FinalProdTableRecExist = true;
                        ProdSum = ProdSum + Integer.parseInt(((Vector)CombProddata.elementAt(r)).elementAt(5).toString());
                    }
                }
                
                LastProdRowVec.add(new Integer(Lastcnt));
                LastProdRowVec.add(((Vector)finalProdVec.elementAt(s)).elementAt(1));
                LastProdRowVec.add(((Vector)finalProdVec.elementAt(s)).elementAt(2));
                LastProdRowVec.add(((Vector)finalProdVec.elementAt(s)).elementAt(3));
                LastProdRowVec.add(((Vector)finalProdVec.elementAt(s)).elementAt(4));
                
                if(FinalProdTableRecExist ==  false){
                    LastProdRowVec.add(new Integer(curSum));
                }else{
                    LastProdRowVec.add(new Integer(ProdSum));
                }
                finalsumProdVec.add(LastProdRowVec);
                
                FinalProdTableRecExist = false;
            }
        }
        // Filter View by MONO
        mnfinalcnt = 0;
        int MONOTotalLoaded = 0;
        finalMonoVec.clear();
        
        for(int t=0; t < CombMONOdata.size(); t++){
            mnfinalcnt++;
            Vector monoRowVec = new Vector();
            MONOTotalLoaded = MONOTotalLoaded + Integer.parseInt(((Vector)CombMONOdata.elementAt(t)).elementAt(2).toString());
            
            if(filterMonoVec.size() > 0){
                
                for(int u=0 ; u < filterMonoVec.size(); u++){
                    
                    if(((Vector)filterMonoVec.elementAt(u)).elementAt(1).toString().equals(((Vector)CombMONOdata.elementAt(t)).elementAt(1).toString())){
                        
                        MONORecExist = true;
                    }
                }
                if(MONORecExist == false){
                    monoRowVec.add(new Integer(mnfinalcnt));
                    monoRowVec.add(((Vector)CombMONOdata.elementAt(t)).elementAt(1));
                    monoRowVec.add(((Vector)CombMONOdata.elementAt(t)).elementAt(2));
                    filterMonoVec.add(monoRowVec);
                }
            }else{
                monoRowVec.add(new Integer(mnfinalcnt));
                monoRowVec.add(((Vector)CombMONOdata.elementAt(t)).elementAt(1));
                monoRowVec.add(((Vector)CombMONOdata.elementAt(t)).elementAt(2));
                filterMonoVec.add(monoRowVec);
            }
            
            MONORecExist = false;
            
            totalPcsLoadedTxt.setText(String.valueOf(MONOTotalLoaded));
        }
        // Sum the by production
        int monocurSum = 0;
        int monofinalcnt = 0;
        
        if(filterMonoVec.size()>0){
            for(int v=0; v<filterMonoVec.size(); v++){
                monofinalcnt++;
                Vector finalMonoRowVec = new Vector();
                monocurSum = Integer.parseInt(((Vector)filterMonoVec.elementAt(v)).elementAt(2).toString());
                
                int monoSum = 0;
                for(int w=0;  w< CombMONOdata.size(); w++){
                    if(((Vector)filterMonoVec.elementAt(v)).elementAt(1).toString().equals(((Vector)CombMONOdata.elementAt(w)).elementAt(1).toString())){
                        
                        finalMONORecExist = true;
                        monoSum = monoSum + Integer.parseInt(((Vector)CombMONOdata.elementAt(w)).elementAt(2).toString());
                    }
                }
                finalMonoRowVec.add(new Integer(monofinalcnt));
                finalMonoRowVec.add(((Vector)filterMonoVec.elementAt(v)).elementAt(1));
                
                if(finalMONORecExist ==  false){
                    finalMonoRowVec.add(new Integer(monocurSum));
                }else{
                    finalMonoRowVec.add(new Integer(monoSum));
                }
                finalMonoVec.add(finalMonoRowVec);
                
                finalMONORecExist = false;
            }
        }
        DisplayByOption();
    }

    private void DisplayByOption(){
        if(ByMONoRButton.isSelected()){
            contructMONOTable();
        } else if(ByProdRButton.isSelected()){
            contructProdTable();
        } else if(ByGroupRButton.isSelected()){
            contructGroupNoTable();
        }
    }
    
    private void contructMONOTable(){
        MyTableModel newTableModel = new MyTableModel(finalMonoVec,MONoColNames);
        sizeDBTable.setModel(newTableModel);
        
        sizeDBTable.getTableHeader().setReorderingAllowed(false);
        sizeDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        //adjust the column width
        javax.swing.table.TableColumn column = null;
        int [] widthSize = {40,120,100};
        for(int i=0; i < widthSize.length; i++){
            column = sizeDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            
            if(i==1){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
        }
        calcTotalLoad();
        totalTicketLoadedTxt.setText("");
    }
    
    private void contructProdTable(){
        MyTableModel newTableModel = new MyTableModel(finalsumProdVec,ProdColNames);
        sizeDBTable.setModel(newTableModel);
        
        sizeDBTable.getTableHeader().setReorderingAllowed(false);
        sizeDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        //adjust the column width
        javax.swing.table.TableColumn column = null;
        int [] widthSize = {40,120,120,100,100,100};
        for(int i=0; i < widthSize.length; i++){
            column = sizeDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            
            if(i==1 || i==2 || i==3 || i==4){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
        }
        totalTicketLoadedTxt.setText("");
    }
    
    private void contructGroupNoTable(){
        MyTableModel newTableModel = new MyTableModel(CombGroupdata,GroupColNames);
        sizeDBTable.setModel(newTableModel);
        
        sorter = new TableSorter(newTableModel);
        sizeDBTable.setModel(sorter);
        sorter.addMouseListenerToHeaderInTable(sizeDBTable);
        
        sizeDBTable.getTableHeader().setReorderingAllowed(false);
        sizeDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        sizeDBTable.setDefaultRenderer(java.sql.Timestamp.class, new SMRTDateTimeRenderer());
        
        //adjust the column width
        javax.swing.table.TableColumn column = null;
        int [] widthSize = {40,120,120,100,100,80,80,150,100};
        for(int i=0; i < widthSize.length; i++){
            column = sizeDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            
            if(i==1 || i==2 || i==3 || i==4 || i==5){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
        }
        calcTotalLoad();
        totalTicketLoadedTxt.setText(String.valueOf(sizeDBTable.getRowCount()));
    }
    
    /********************
     * calculate total loaded
     *********************/
    private void calcTotalLoad(){
        try{
            int totalLoad = 0;
            int lastCol = sizeDBTable.getColumnCount() - 1;
            
            for(int i=0; i < sizeDBTable.getRowCount(); i++){
                totalLoad += Integer.parseInt(sizeDBTable.getValueAt(i,lastCol).toString());
            }
            totalPcsLoadedTxt.setText(String.valueOf(totalLoad));
        } catch (Exception ex){
            System.out.println(ex);
        }
    }
    /**********************************
     * caret listener
     **********************************/
    public void caretUpdate(CaretEvent e){
        Object source = e.getSource();
        if(source == chosenDateTxt){
            if(!chosenDateTxt.getText().equals("")){ //to private unnecessary displaySelectedDate function call.
                displaySelectedDate();
            }
            //check if at least one date is chosen, then turn off the comboBox selection
            if(selDateTable.getRowCount() >= 1){
                shiftCB.setEnabled(false);
            } else{
                shiftCB.setEnabled(true);
            }
        }
    }
    
    private void closeFrame(){
        LBFrame.setVisible(false);
        LBFrame.dispose();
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
            Logger.getLogger(ViewLoadBundle.class.getName()).log(Level.SEVERE, null, ex);
        }
           
            setIconImage(icon);
        //System.out.println("IF actived");
        
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
