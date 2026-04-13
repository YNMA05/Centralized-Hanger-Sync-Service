// $Id: EmpInsp.java,v 1.7 2006/03/15 07:54:01 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Dec 15 2005
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Emp Inspection - use to check history of bundle done by the employee
 *********************************************************/
 
package com.smartmrt.inspection;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.text.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.time.Day;
import org.jfree.data.time.Hour;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

public class EmpInsp extends JFrame
        implements ActionListener, WindowListener { //EmpInp
    JFrame EmpInspFrame;
    
    JTable EmpInspDBTable;
    JScrollPane EmpInspDBSclPane;
    Vector bundleColName;
    Vector clonenewbundleVec;
    static Vector bundleVec = null;
    static Vector newbundleVec=null;
    static int BundleDBTWidth = 900,stringtointshift=0;
    static int BundleDBTHeight = 250;
    
    JButton searchButton, printButton, closeButton;
    
    JTextField EmpIDTxt, EmpNameTxt, TotalPcsTxt, TotalBundleTxt;
    JComboBox shiftCB;
    DateChooser WkDateDC;
    private GregorianCalendar calVar1 = new GregorianCalendar();
    private GregorianCalendar calVar = new GregorianCalendar();
    private SimpleDateFormat txtdate = new SimpleDateFormat("yyyyMMdd");
    JToggleButton viewTableIconButton, viewGraphIconButton;
    String CurShift;
    static String prodID, MONO = "", DESIGNCOLOR= "", DESIGNSIZE= "",empinspsetsizeid="",empinspsetid="",Designcode="";
    boolean bgraph,showframe_flag;
    boolean bTable;
    public boolean allstnstatus_flag, selectshift_flag=false;
    String EmpInsp_shift = "";
    String EmpInsp_stnid = "";
 
    String bundleSearchQuery = "Select PPB, "+
            "MONo, DesignCode, DesignColor, DesignSize,  "+
            "Opcode, BundleLogin, Shift, StationID, ProductionLine "+
            "FROM BundleRecord "+
            "WHERE  CURWKDATE = ? AND EmpID=? AND SHIFT LIKE ? AND MONO LIKE ? AND DESIGNCOLOR LIKE ? AND "+
            "DESIGNSIZE LIKE ? AND STATIONID LIKE ? "+
            "ORDER BY BundleLogin, replicate('0',len(ProductionLine)),ProductionLine ";
    
    String empNameQuery = "Select FirstName ++ ' ' ++ LastName AS EMPNAME From EMP Where EmpID=? ";
    
    String ticketNoQuery = " select ticketno from loadbundle "+
            " where BundleNo = ? and MONo = ? and "+
            " DesignCode = ? and DesignColor = ? and DesignSize = ? ";
    String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE, OrderQtty,DESIGNDESC FROM BKProduction WHERE DESIGNSIZE=? ";
    String selopcode ="SELECT DESCRIPTION FROM OPERATION WHERE OPCODE=?";
    static PreparedStatement psBundleSearch;
    static PreparedStatement psEmpNameQuery;
    static PreparedStatement psticketNoQuery;
    static PreparedStatement psbkProd;
    static PreparedStatement psselopcode;
    DBInterface bundleDB = null;
    boolean DBErr = false;
    GregorianCalendar selCal = new GregorianCalendar();
    GregorianCalendar sel_Cal = new GregorianCalendar();
    
    static SimpleDateFormat loadTimeFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    String tapTime= new String();
    
    public EmpInsp(){
        super(BTrek.getRBString("SubMEmpInsp"));
        EmpInspFrame = this;
        this.addWindowListener(this);
        
        //initialize table column names
        bundleColName = new Vector();
        bundleColName.add(BTrek.getRBString("TCEmpInsNo"));
        bundleColName.add(BTrek.getRBString("TCEmpInsPcs"));
        bundleColName.add(BTrek.getRBString("TCEmpInsMONo"));
        bundleColName.add(BTrek.getRBString("TCEmpInsDesign"));
        bundleColName.add(BTrek.getRBString("DDBDesc"));
        bundleColName.add(BTrek.getRBString("TDsnColor"));
       // bundleColName.add(BTrek.getRBString("TCEmpInsSize"));
        bundleColName.add(BTrek.getRBString("TArticleSize"));
        bundleColName.add(BTrek.getRBString("SDBCodeShort"));
        bundleColName.add(BTrek.getRBString("SsizeDBCodeShort"));
        bundleColName.add(BTrek.getRBString("TCEmpInsOpCode"));
        bundleColName.add(BTrek.getRBString("ODBOpCodeNDesc"));
        bundleColName.add(BTrek.getRBString("TCEmpInsTime"));
        bundleColName.add(BTrek.getRBString("TCEmpInsShift"));
        bundleColName.add(BTrek.getRBString("TCEmpInsSt"));
        bundleColName.add(BTrek.getRBString("ProdLineNumber"));
        bgraph = false;
        createContent();
        pack();
        
        intialiseDB();
        displayHistory();
  
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                frameWidth,
                frameHeight);
    }
    
    private void intialiseDB(){
        //create new database connection for bundle database connection
        try{
            psBundleSearch = BTrek.getMasterDB().getPreStat(bundleSearchQuery);
            psEmpNameQuery = BTrek.getMasterDB().getPreStat(empNameQuery);
            psticketNoQuery = BTrek.getDB().getPreStat(ticketNoQuery);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);
            psselopcode = BTrek.getMasterDB().getPreStat(selopcode);
        } catch (Exception ex){
            System.err.println("bundleDB connection error!:\n"+ex);
            DBErr = true;
        }
    }
    
    private void createContent(){
        Container contentPane = EmpInspFrame.getContentPane();
        contentPane.add(searchPanel(), BorderLayout.NORTH);
        contentPane.add(historyPanel(), BorderLayout.CENTER);
        contentPane.add(summaryPanel(), BorderLayout.SOUTH);
        
        viewTableIconButtonAction();
        viewGraphIconButtonAction();
    }
    
    private JPanel searchPanel(){ //upper
        int numShift = BTrek.getWorkShift().getTotalShift();
        Vector shiftNumVec = new Vector();
        shiftNumVec.add("-1");
        shiftNumVec.add(BTrek.getRBString("AllShift"));
        for(int i=0; i < numShift; i++){
            shiftNumVec.add(String.valueOf(i+1));
        }
        shiftCB = new JComboBox(shiftNumVec);
        shiftCB.addActionListener(this);
        
        EmpIDTxt = new JTextField();
        EmpIDTxt.addActionListener(this);
        EmpNameTxt = new JTextField();
        EmpNameTxt.setEditable(false);
        
        WkDateDC = new DateChooser();
        
        String imagePath = BTrek.getIconPath()+"16x16/many.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        viewTableIconButton = new JToggleButton(BTrek.getRBString("SklViewTable"),icon);
        viewTableIconButton.setSelected(true);
        
        imagePath = BTrek.getIconPath()+"16x16/hgraphShadow.gif";
        icon = new ImageIcon(imagePath);
        viewGraphIconButton = new JToggleButton(BTrek.getRBString("SklViewChart"),icon);
        
        searchButton = new JButton(BTrek.getRBString("SearchButton"));
        searchButton.addActionListener(this);
        
        ButtonGroup viewButtonGrp = new ButtonGroup();
        viewButtonGrp.add(viewTableIconButton);
        viewButtonGrp.add(viewGraphIconButton);
        
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(viewTableIconButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(viewGraphIconButton);
        
        JPanel buttonBar1 = buttonBuilder.getPanel();
        buttonBar1.setBorder(new EmptyBorder(5,5,5,5));
        
        
        FormLayout searchForm = new FormLayout("5dlu, P, 2dlu ,80dlu, 5dlu,"+
                "P, 2dlu, 80dlu, 5dlu, F:P, 5dlu, F:P, 5dlu, P",
                "5dlu, P, 2dlu, P, 5dlu");
        
        CellConstraints cc = new CellConstraints();
        PanelBuilder searchFormBuilder = new PanelBuilder(searchForm);
        
        searchFormBuilder.addLabel(BTrek.getRBString("ELEmpID"), cc.xy(2,2));
        searchFormBuilder.add(EmpIDTxt, cc.xy(4,2));
        searchFormBuilder.addLabel(BTrek.getRBString("ELEmpNameS"), cc.xy(2,4));
        searchFormBuilder.add(EmpNameTxt, cc.xywh(4,4,5,1));
        searchFormBuilder.addLabel(BTrek.getRBString("Date"), cc.xy(6,2));
        searchFormBuilder.add(WkDateDC, cc.xy(8,2));
        searchFormBuilder.addLabel(BTrek.getRBString("PCShift"), cc.xy(10, 2));
        searchFormBuilder.add(shiftCB, cc.xy(12, 2));
        searchFormBuilder.add(buttonBuilder.getPanel(), cc.xy(14,2));
        
        //--------, display the table, set the table config and settings
        return searchFormBuilder.getPanel();
    }
    
    private JPanel historyPanel(){ //display table
        JPanel HistoryPanelContent = new JPanel();
        HistoryPanelContent.setLayout(new BorderLayout());
        
        //create and show database table
        EmpInspDBTable = new JTable();
        
        EmpInspDBSclPane = new JScrollPane(EmpInspDBTable);
        EmpInspDBSclPane.setPreferredSize(new Dimension(BundleDBTWidth,BundleDBTHeight));
        EmpInspDBSclPane.setMinimumSize(new Dimension(BundleDBTWidth,BundleDBTHeight));
        EmpInspDBSclPane.setBorder(new MatteBorder(1,1,1,1, Color.LIGHT_GRAY));
        EmpInspDBSclPane.getViewport().setBackground(Color.WHITE);
        SMCUtility.displaySetting(EmpInspDBTable);
        
        HistoryPanelContent.add(EmpInspDBSclPane, BorderLayout.CENTER);
        
        return HistoryPanelContent;
    }
    
    private JPanel summaryPanel(){ //bottom
        TotalPcsTxt = new JTextField();
        TotalBundleTxt = new JTextField();
        TotalPcsTxt.setEditable(false);
        TotalBundleTxt.setEditable(false);
        
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);
        
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);
        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,5,5,5));
        
        FormLayout summaryForm = new FormLayout("5dlu, P, 2dlu ,60dlu, 5dlu,"+
                "P, 2dlu, 60dlu, 5dlu:G, P, 5dlu",
                "5dlu, P, 5dlu");
        
        CellConstraints cc = new CellConstraints();
        PanelBuilder summaryFormBuilder = new PanelBuilder(summaryForm);
        
        summaryFormBuilder.addLabel(BTrek.getRBString("EITotalPcs"), cc.xy(2,2));
        summaryFormBuilder.add(TotalPcsTxt, cc.xy(4,2));
        summaryFormBuilder.addLabel(BTrek.getRBString("EITotalBundle"), cc.xy(6,2));
        summaryFormBuilder.add(TotalBundleTxt, cc.xy(8,2));
        summaryFormBuilder.add(buttonBuilder.getPanel(), cc.xy(10,2));
        summaryFormBuilder.setBorder(BorderFactory.createMatteBorder(1,1,1,1,Color.LIGHT_GRAY));
        //--------, display the table, set the table config and settings
        return summaryFormBuilder.getPanel();
    }
    
    /*********************************************
     * Read Employee Inspection
     ********************************************/
    private void EmployeePayroll(java.util.Date dayOfMonth){
        boolean payDayFound = false;
        int curMonth=0,curYear=0,curDate=0;
        Vector payrollVec=new Vector();
        //System.out.println(dayOfMonth);
        calVar.setTime(dayOfMonth);
        int reqPDDay = calVar.get(Calendar.DAY_OF_MONTH);
        int reqPDMonth = calVar.get(Calendar.MONTH);
        int reqPDYear = calVar.get(Calendar.YEAR);

        //no need to retrive from the data base again
        if(reqPDMonth != curMonth || reqPDYear != curYear){
            //no record save
            payrollVec.clear();
            // set new current month and year & search index
            curMonth = reqPDMonth;
            curYear = reqPDYear;

            // set new Start and End Date range for payroll date within the the
            //(year,month,date,hour,minute,second) and millisecond
            calVar.set(reqPDYear,reqPDMonth,1,0,0,0);
            calVar.set(Calendar.MILLISECOND,0);
            java.sql.Date startDate = new java.sql.Date(calVar.getTimeInMillis());
            calVar.add(Calendar.MONTH, 1);
            java.sql.Date endDate = new java.sql.Date(calVar.getTimeInMillis());

            try{
                String shiftNumValue = shiftCB.getSelectedItem().toString();
                if(shiftNumValue.equals(BTrek.getRBString("AllShift"))){
                    shiftNumValue = "%";
                }
            String d = new java.sql.Date(startDate.getTime()).toString();
            String y= d.substring(0, 4);   //get year eg.2013
            String mm= d.substring(5, 7); 
            BTrek.get_empdata().clearfile("D:\\","SMARTMRT", "SMC_EMPInspection", y, mm,"R_multiple.txt");
            calVar1.setTime(startDate);
            int count=1,counter=1;
            
            while (calVar1.getTime().before(endDate)) {
                java.sql.Date txtfiledate = new java.sql.Date(calVar1.getTimeInMillis());
                String d1 = new java.sql.Date(txtfiledate.getTime()).toString();
                String dd = d1.substring(8,10);
                String checkfile = txtdate.format(txtfiledate);
               
                String filename_bundlerecord = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\";
                String filename_bundlerecord_recall = "C:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\";
                File dir_BR=new File(filename_bundlerecord+checkfile+".txt");
                if(dir_BR.exists()){
                    BTrek.get_empdata().multiplefile(filename_bundlerecord+checkfile+".txt","SMARTMRT", "SMC_EMPInspection", y, mm,counter);
                    counter++;
                }else{
                    BTrek.get_empdata().del_extrafile(filename_bundlerecord_recall+checkfile+".dat","SMARTMRT", "SMC_EMPInspection", y, mm, dd);
                }
                calVar1.add(Calendar.DATE, 1);
            }
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null, "EmpInsp: retrive EmpInsp day\n"+ex, BTrek.getRBString("Message"), 1);
            }
        }
        // search if the input date is a payroll date within the same month
        for(int i=0; i < payrollVec.size(); i++){
            calVar.setTime((java.util.Date)payrollVec.elementAt(i));
            curDate = calVar.get(Calendar.DAY_OF_MONTH);

            if(curDate == reqPDDay){
                payDayFound = true;
            }
        }
    }
    private void displayHistory(){
        EmpInspDBSclPane.remove(EmpInspDBTable);
        EmpInspDBSclPane.setViewportView(EmpInspDBTable);
        bundleVec = null;
        newbundleVec = new Vector();
        try {
            if(DBErr){
                bundleVec = new Vector(); //if there is error in connection - leave the table blank
                EmpNameTxt.setText("");
            } else{
                if(WkDateDC.getDate() == null){
                    WkDateDC.setDate(selCal.getTime());
                }
                EmployeePayroll(WkDateDC.getDate());
                selCal.setTime(WkDateDC.getDate());
                //reset all time to zero
                selCal.set(Calendar.HOUR_OF_DAY, 0);
                selCal.set(Calendar.MINUTE, 0);
                selCal.set(Calendar.SECOND, 0);
                selCal.set(Calendar.MILLISECOND, 0);                 
                java.sql.Date selDate = new java.sql.Date(selCal.getTimeInMillis());
                selCal.add(Calendar.DATE, 1);
                java.sql.Date endDate = new java.sql.Date(selCal.getTimeInMillis());
                
                String d = new java.sql.Date(selDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year eg.2013
                String mm= d.substring(5, 7); 
                 BTrek.get_empdata().clearfile("D:\\","SMARTMRT", "SMC_EMPInspection", y, mm,"R_multiple.txt");
                    calVar1.setTime(selDate);
                    calVar.setTime(selDate);
                    calVar.add(Calendar.MONTH, 1);
                    java.sql.Date endDate_second = new java.sql.Date(calVar.getTimeInMillis());
                    int counter=1;
                    while (calVar1.getTime().before(endDate_second)) {
                        java.sql.Date txtfiledate = new java.sql.Date(calVar1.getTimeInMillis());
                        String checkfile = txtdate.format(txtfiledate);

                        String filename_bundlerecord = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\";
                        File dir_BR=new File(filename_bundlerecord+checkfile+".txt");
                        if(dir_BR.exists()){
                            BTrek.get_empdata().multiplefile(filename_bundlerecord+checkfile+".txt","SMARTMRT", "SMC_EMPInspection", y, mm,counter);
                            counter++;
                        }
                        calVar1.add(Calendar.DATE, 1);
                    }
                String shiftnumber="";
                String shiftNum = shiftCB.getSelectedItem().toString();
                if(!selectshift_flag){
                    if(shiftNum.equals(BTrek.getRBString("AllShift"))){
                        shiftNum = "%";
                        shiftnumber = "%";
                    }
                    else{
                        shiftnumber = shiftNum;
                        shiftNum = shiftNum + '%';
                    }
                }
                else{
                    shiftnumber = EmpInsp_shift;
                    shiftNum = (EmpInsp_shift);              
                
                }
                if(EmpInsp_stnid == ""){
                    EmpInsp_stnid = "%";
                }
                if(MONO.equals("")){MONO = "%";}
                if(DESIGNCOLOR.equals("")){DESIGNCOLOR = "%";}
                if(DESIGNSIZE.equals("")){DESIGNSIZE = "%";}
                String combinsize="";
                if(empinspsetid.equals("")&&empinspsetsizeid.equals(""))
                    combinsize=DESIGNSIZE;
                else
                    combinsize=empinspsetid+empinspsetsizeid+DESIGNSIZE+Designcode;
                String filename = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                psBundleSearch.setDate(1, selDate);
                psBundleSearch.setString(2, EmpIDTxt.getText().trim());
                psBundleSearch.setString(3, shiftNum);
                psBundleSearch.setString(4, MONO);
                psBundleSearch.setString(5, DESIGNCOLOR);
                psBundleSearch.setString(6, combinsize);
                psBundleSearch.setString(7, EmpInsp_stnid);
                
                psEmpNameQuery.setString(1, EmpIDTxt.getText().trim());

                bundleVec = BTrek.get_empdata().empinspection(filename,selDate,endDate,EmpIDTxt.getText(),shiftnumber,EmpInsp_stnid);
                Vector empNameVec = BTrek.getMasterDB().preQueryToVector(psEmpNameQuery);
                
                if(bundleVec == null){
                    bundleVec = new Vector();
                }
                 
                for(int i=0; i < bundleVec.size(); i++){
                    
                int bundle_No = Integer.parseInt(((Vector)bundleVec.elementAt(i)).elementAt(0).toString());        
                    psbkProd.setString(1, ((Vector)bundleVec.elementAt(i)).elementAt(4).toString());
                    Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                    Vector newRow = new Vector();
                    newRow.add(i+1);
                    newRow.add(((Vector)bundleVec.elementAt(i)).elementAt(0));
                    newRow.add(((Vector)bundleVec.elementAt(i)).elementAt(1));
                    newRow.add(((Vector)bundleVec.elementAt(i)).elementAt(2));
                    newRow.add(((Vector)bkprod.elementAt(0)).elementAt(4).toString());
                    newRow.add(((Vector)bundleVec.elementAt(i)).elementAt(3));
                    newRow.add(((Vector)bkprod.elementAt(0)).elementAt(0).toString());
                    newRow.add(((Vector)bkprod.elementAt(0)).elementAt(1).toString());
                    newRow.add(((Vector)bkprod.elementAt(0)).elementAt(2).toString());
                   // newRow.add(((Vector)bundleVec.elementAt(i)).elementAt(4));
                    newRow.add(((Vector)bundleVec.elementAt(i)).elementAt(5));
                    psselopcode.setString(1, ((Vector)bundleVec.elementAt(i)).elementAt(5).toString());
                    Vector opvec = BTrek.getMasterDB().preQueryToVector(psselopcode);
                    newRow.add(opvec.elementAt(0));
                    tapTime=((Vector)bundleVec.elementAt(i)).elementAt(6).toString();
                    newRow.add(tapTime);
                    newRow.add(((Vector)bundleVec.elementAt(i)).elementAt(7));
                    newRow.add(((Vector)bundleVec.elementAt(i)).elementAt(8));
                    newRow.add(((Vector)bundleVec.elementAt(i)).elementAt(9));
                    newbundleVec.add(newRow);
                     //JOptionPane.showMessageDialog(null,i ,"i", JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                    
                }
                
                if(empNameVec != null){
                    if(empNameVec.size() > 0){
                        EmpNameTxt.setText(empNameVec.elementAt(0).toString());
                   } else{
                        EmpNameTxt.setText("");
                    }
                } else{
                    EmpNameTxt.setText("");
                }
            }
            clonenewbundleVec = new Vector();
            clonenewbundleVec.clear();
            clonenewbundleVec = newbundleVec;
            
            MyTableModel curTM = new MyTableModel(newbundleVec, bundleColName, false);
            EmpInspDBTable.setModel(curTM);
            EmpInspDBTable.getTableHeader().setReorderingAllowed(false);
            EmpInspDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            
            //adjust the column width
            TableColumn column = null;
            TableColumnModel tcm = EmpInspDBTable.getColumnModel();
            
            EmpInspDBTable.setDefaultRenderer(java.sql.Timestamp.class, new SMRTDateTimeRenderer());
              
            int [] widthSize = {30,40,90,90,90,90,70,70,70,50,50,125,40,40,40};
            for(int i=0; i < widthSize.length; i++){
                column = EmpInspDBTable.getColumnModel().getColumn(i);
                column.setPreferredWidth(widthSize[i]);
                
                if(i==0){
                    DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                    colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                    column.setCellRenderer((TableCellRenderer)colRenderer);
                } else /*if(i==2||i==3 || i==4 ||i==5 ||i==6||i==7 ||i==8 ||i==9 )*/{
                    DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                    colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                    column.setCellRenderer((TableCellRenderer)colRenderer);
                }
            }
            //calculate total pcs and bundle
             int totalBundle = EmpInspDBTable.getRowCount();
            TotalBundleTxt.setText(String.valueOf(totalBundle));
            
            int totalPcs = 0;
            for (int i=0; i < totalBundle; i++)
            {
                totalPcs += Integer.parseInt(EmpInspDBTable.getValueAt(i,1).toString());
            }
            TotalPcsTxt.setText(String.valueOf(totalPcs));
            EmpInspDBSclPane.updateUI();
        } catch (Exception ex){
            System.out.println("Error in displaying EmpInsp: "+ex);
        }
    }
    
    private void displayGraph() {
        EmpInspDBSclPane.remove(EmpInspDBTable);
        JPanel graphPanel = new JPanel();
        graphPanel.setLayout(new BorderLayout());
        graphPanel.setBackground(UIManager.getColor("Button.background"));
        graphPanel.add(createGraph(), BorderLayout.CENTER);
        EmpInspDBSclPane.setViewportView(graphPanel);
        EmpInspDBSclPane.updateUI();
    }
   
    /**************************************
     *  CreateGraph	*
     **************************************/
    
    private JPanel createGraph(){
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset = createDataset();
        JFreeChart chart = createChart(dataset);
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new java.awt.Dimension(500, 270));
        chartPanel.setMouseZoomable(true, false);
        JPanel graphPanel= new JPanel();
        graphPanel.setLayout(new BorderLayout());
        graphPanel.add(chartPanel, BorderLayout.CENTER);
        graphPanel.updateUI();
        return graphPanel;
    }
    
    /**************************************
     *  CreateChart	*
     **************************************/
    
    private JFreeChart createChart(TimeSeriesCollection dataset) {
        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                //"Employee Hourly Productivity Graph",
                //"Working Time", "Amount Produced (Pcs)",
                BTrek.getRBString("TCgraphTitle"),
                BTrek.getRBString("TCgraphWT"), BTrek.getRBString("TCgraphAP"),
                dataset,
                true,
                true,
                false
                );
        chart.setBackgroundPaint(Color.white);
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.lightGray);
        plot.setDomainGridlinePaint(Color.white);
        plot.setRangeGridlinePaint(Color.white);
        ValueAxis axis = plot.getRangeAxis();
        axis.setLowerBound(0.0);
        return chart;
    }
    /**************************************
     *  CreateDataSet  					  *
     **************************************/
    private TimeSeriesCollection createDataset() {
        Vector GraphbundleVec = null;
        try {
            if(DBErr){
                GraphbundleVec = new Vector(); //if there is error in connection - leave the table blank
                EmpNameTxt.setText("");
            } else{
                if(WkDateDC.getDate() == null){
                    WkDateDC.setDate(selCal.getTime());
                }
                sel_Cal.setTime(WkDateDC.getDate());
                //reset all time to zero
                sel_Cal.set(Calendar.HOUR_OF_DAY, 0);
                sel_Cal.set(Calendar.MINUTE, 0);
                sel_Cal.set(Calendar.SECOND, 0);
                sel_Cal.set(Calendar.MILLISECOND, 0);
                
                java.sql.Date sel_Date = new java.sql.Date(sel_Cal.getTimeInMillis());
                psBundleSearch.setDate(1, sel_Date);
                psBundleSearch.setString(2, EmpIDTxt.getText().trim());
                 GraphbundleVec=bundleVec;
             //   GraphbundleVec = BTrek.getMasterDB().preQueryToVector(psBundleSearch);
                if(GraphbundleVec == null){
                    GraphbundleVec = new Vector();
                }
            }
        } catch (Exception ex){
            System.out.println("Error in displaying EmpInsp: "+ex);
        }
        TimeSeries s1 = new TimeSeries(BTrek.getRBString("TCgraphHD"), Hour.class);
        Day today = new Day();
        
        // To retrieve hour: convert vector to string first then convert to date then get the hour
        int h=0;
        SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        java.util.Date date = null;
        Calendar cal;
        String str;
        
        if(GraphbundleVec != null){
            int temp_hour = 0;
            int next_hour;
            int pcs = 0;

            for(int i=0; i < GraphbundleVec.size(); i++){
                str = ((Vector)GraphbundleVec.elementAt(i)).elementAt(6).toString();
                try {
                    //JOptionPane.showMessageDialog(null, "parse");
                    date = sf.parse(str);
                    cal = Calendar.getInstance();
                    cal.setTime(date);
                    h = cal.get(Calendar.HOUR_OF_DAY) + 1 ;
                    //JOptionPane.showMessageDialog(null, String.valueOf(h));
                } catch(ParseException e) {
                    System.out.println("Invalid Date Parser Exception ");
                    e.printStackTrace();
                }
                if(temp_hour == h){
                   //  pcs = pcs + ((Integer)((Vector)GraphbundleVec.elementAt(i)).elementAt(0)).intValue();
                       pcs = pcs + Integer.parseInt(((Vector)GraphbundleVec.elementAt(i)).elementAt(0).toString());
                    // update the xy point if it is the same hour
                    s1.addOrUpdate(new Hour(h,today),pcs);
                } else if(temp_hour != 0 && temp_hour != h && (temp_hour + 1) != h){
                    // If next hour is not consecutive set next hour to temp hour + 1 & pcs to zero
                    next_hour = 0;
                    next_hour = temp_hour + 1;
                    int hourdiff = h-next_hour;
                    
                    for(int n=0; n < hourdiff; n++){
                        s1.add(new Hour(next_hour,today),0);
                        next_hour++;
                    }
                    // set the current record hour and pcs
//                    pcs = ((Integer)((Vector)GraphbundleVec.elementAt(i)).elementAt(0)).intValue();
                      pcs =Integer.parseInt(((Vector)GraphbundleVec.elementAt(i)).elementAt(0).toString());
                    s1.add(new Hour(h,today),pcs);
                } else{
                  //  pcs = ((Integer)((Vector)GraphbundleVec.elementAt(i)).elementAt(0)).intValue();
                    pcs =Integer.parseInt(((Vector)GraphbundleVec.elementAt(i)).elementAt(0).toString());
                    s1.add(new Hour(h,today),pcs);
                    
                }
                temp_hour = h;
            }
        }
        //calculate total pcs and bundle
        int totalBundle = GraphbundleVec.size();
        TotalBundleTxt.setText(String.valueOf(totalBundle));
        int totalPcs = 0;
        for (int i=0; i < totalBundle; i++){
//            totalPcs += ((Integer)((Vector)GraphbundleVec.elementAt(i)).elementAt(0)).intValue();
              totalPcs +=  Integer.parseInt(((Vector)GraphbundleVec.elementAt(i)).elementAt(0).toString());
        }
        TotalPcsTxt.setText(String.valueOf(totalPcs));
        
        // add the dataset into the graph
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(s1);
        dataset.setDomainIsPointsInTime(true);
        
        return dataset;
    }
    
    /**********************************************
     * viewTableIconButtonAction
     *********************************************/
    
    public void viewTableIconButtonAction(){
        viewTableIconButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                bgraph=false;
                bTable=true;
                displayHistory();
            }
        });
    }
    /**********************************************
     * viewGraphIconButtonAction
     *********************************************/
    public void viewGraphIconButtonAction(){
        viewGraphIconButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.out.println("viewGraphIconButtonAction");
                bTable=false;
                bgraph=true;
                displayGraph();
            }
        });
    }
    
    public String getFormData(){
        String FormString = new String();
        FormString = BTrek.getRBString("ELEmpID")+" : "+EmpIDTxt.getText().trim()+"       "+
                BTrek.getRBString("ELEmpName")+" : "+EmpNameTxt.getText()+"       "+
                BTrek.getRBString("Date")+" : "+WkDateDC.getDateString()+"       "+
                BTrek.getRBString("EITotalPcs")+" : "+TotalPcsTxt.getText()+"       "+
                BTrek.getRBString("EITotalBundle")+" : "+TotalBundleTxt.getText();
               
        return FormString;
    }
    public Vector getTableData(){
        return clonenewbundleVec;
    }
    
    private void closeFrame(){
        EmpInspFrame.setVisible(false);
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        
        if(source == printButton){
            PrintSMRT.printEmpInsp();
        } else if(source == closeButton){
            closeFrame();
        } else if(source == searchButton){
            displayHistory();
        } else if(source == EmpIDTxt){
            searchButton.doClick();
        }
    }
    
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    
    public void showFrame(){
        intialiseDB(); //connect bundle history database
        EWLUTIL.movetotxt_bundleRecord(false);
        EmpInspFrame.show();
        if(EmpInspFrame.getState() == Frame.ICONIFIED){
            EmpInspFrame.setState(Frame.NORMAL);
        }
        EmpInspFrame.toFront();
        if(allstnstatus_flag){
            shiftCB.setSelectedItem(BTrek.getRBString("AllShift"));
            MONO = "%";
            DESIGNCOLOR = "%";
            DESIGNSIZE = "%";
            allstnstatus_flag = false;
        }
        if(!showframe_flag){
            EmpIDTxt.setText("");   //set empID
            GregorianCalendar sel_Cal_flag = new GregorianCalendar();
            WkDateDC.setDate(sel_Cal_flag.getTime());
            shiftCB.setSelectedItem(BTrek.getRBString("AllShift"));
            MONO = "%";
            DESIGNCOLOR = "%";
            DESIGNSIZE = "%";
        }
        displayHistory();
        EmpInsp_stnid="%";
    }
   public void setProdid(String mono, String color, String size, String shift, String stnid,String setid,String setsize,String dsncode){
        MONO = mono;
        DESIGNCOLOR = color;
        DESIGNSIZE = size;
        empinspsetid=setid;
        empinspsetsizeid=setsize;
        EmpInsp_shift = shift;
        shiftCB.setSelectedItem(shift);
        EmpInsp_stnid = stnid;
        stringtointshift=Integer.parseInt(shift);
        Designcode=dsncode;
    }
      
    public void searchEmpByDate(String EmpID, java.util.Date selDate){
        EmpIDTxt.setText(EmpID);   //set empID
        WkDateDC.setDate(selDate); //set date
        showframe_flag=true;
        showFrame();               //display
        displayHistory();          //search
        showframe_flag=false;
        
    }
     public void searchEmpByDate_empinspect(String EmpID, java.util.Date selDate,String shift){
        EmpIDTxt.setText(EmpID);   //set empID
        WkDateDC.setDate(selDate); //set date
        showframe_flag=true;
         //search
        CurShift=shift;
        String str_cur_shift =CurShift;
        if(!CurShift.equals("%")){
            String[] temp_cur_shift = new String[6];
            temp_cur_shift = str_cur_shift.split("%");
            str_cur_shift=temp_cur_shift[0].toString();
            shiftCB.setSelectedItem(str_cur_shift);
        }else
        {
            shiftCB.setSelectedItem(BTrek.getRBString("AllShift"));
        }
        EmpInsp_shift = shift;  // Yuha 01 02 2024
        showFrame();               //display
        displayHistory(); 
        showframe_flag=false;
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
        BTrek.getEmpInsp().setAlwaysOnTop(false);
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(EmpInsp.class.getName()).log(Level.SEVERE, null, ex);
        }
      setIconImage(icon);
        //System.out.println("IF actived");
        
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
