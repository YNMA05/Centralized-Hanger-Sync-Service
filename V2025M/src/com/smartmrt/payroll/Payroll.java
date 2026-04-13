// $Id: Payroll.java,v 1.8 2006/02/06 03:56:39 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 22 Jan 2004
 *
 * SMC prototype
 *********************************************************/

package com.smartmrt.payroll;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.util.Set.*;
import java.text.*;
import java.io.File;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Payroll extends JPanel
            implements ActionListener, CaretListener, ListSelectionListener, MouseListener
{
    //internal field
    //******** GUI variable
    JPanel mainPanel;
    JPanel framePane;
    static EmpPayroll empPayrollFrame = null;
    // --------- variable under calendar panel -------
    SimpleInternalFrame calendarSIF;
    PayrollMultiDateChooser dateChooserCal;

    JTextField chosenDateTxt;
    JComboBox shiftCB;
    JButton clearButton, selectAllButton, viewPayrollButton, hideButton;
    JButton todayButton;
    JButton printButton;
    JCheckBox printDetailChkB;
    
    JTable selDateTable;
    Vector selDateColName = new Vector();
    Vector selDateRowData = new Vector();
    Vector returnSelDateVec;
    Vector returnSelShiftVec;

    int lastChosenCBIndex = 0;
    int lastSelectedThruPutIndex = -1;

    String TotalEmp = "";
    Vector newPrint;

    SimpleDateFormat dateFormatter = new SimpleDateFormat ("dd/MM/yyyy");
    // ------------------------------------------- payroll view variable --------------------------
    // ----------- global variables --------
    JPanel payrollPanel;
    SimpleInternalFrame payrollFrame;

    JButton viewCalendarButton, viewDetailButton, closeButton, salaryButton;
    JButton exportButton;
    static JProgressBar progressBar;
    ToolBarButton exitIconButton;

    JTextField totalDayTxt, startDateTxt, endDateTxt;
    JTextField totalEmpTxt, totalWageTxt;

    JButton searchButton;
    JTextField searchEmpTxt;

    static int tableWidth = 100;
    static int tableHeight = 100;
    static String shiftNum;
    static String path;
    static GregorianCalendar calTmp = new GregorianCalendar();
    Vector empDPVe = new Vector();
    
    JTable payrollTable;
    JScrollPane payrollSC;
    MyTableModel payrollTM;
    
    // -- database tmp variables ---
    Vector payrollDateSelVec = new Vector(); //store the date range selected
    Vector payrollInfoVec = new Vector();
    Vector paySummaryExportVect = new Vector();
    Vector payrollColName;
    File fileDir;
    Writer pw;

    static String empWageQuery = "SELECT CurWkDate, Shift, EmpID, OpCode,"+
                                 "SUM(PieceCnt), SUM(BundleCnt), CAST(SUM(WorkDuration)/CAST(60 as Float) AS FLOAT), "+
                                 "MAX(NormalRate), MAX(OverTimeRate), MAX(PieceRate), MAX(PercentDev), MAX(DailyBonus) "+
                                 "FROM EWL "+
                                 "WHERE CurWkDate >= ? AND CurWkDate < ?  AND ProdLine=? AND PieceCnt > 0 AND Shift like ? "+
                                 "GROUP BY CurWkDate, Shift, EmpID, OpCode ORDER BY CurWkDate, EmpID, OpCode";

    static String empNameQuery = "SELECT FirstName ++ ' ' ++ LastName FROM EMP WHERE EmpID=?";
    
     String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE, OrderQtty FROM BKProduction WHERE DESIGNSIZE=? ";
    static PreparedStatement psbkProd;

    static PreparedStatement psEmpWageQuery;
    static PreparedStatement psEmpNameQuery;

    static int retVal;

    public Payroll(){
        super(new BorderLayout());

        mainPanel = this;

        selDateColName.add(BTrek.getRBString("TCPCDayNo"));
        selDateColName.add(BTrek.getRBString("TCPCSelDay"));
        selDateColName.add(BTrek.getRBString("TCPCShift"));

        payrollColName = new Vector();
        payrollColName.add(BTrek.getRBString("TCPRLNo"));
        payrollColName.add(BTrek.getRBString("TCELEmpID"));
        payrollColName.add(BTrek.getRBString("TCELEmpNameS"));
        payrollColName.add(BTrek.getRBString("TCProdAmtProd"));
        payrollColName.add(BTrek.getRBString("TCBundleCntS"));
        payrollColName.add(BTrek.getRBString("TCPRLNTPay"));
        payrollColName.add(BTrek.getRBString("TCPRLOTPay"));
        payrollColName.add(BTrek.getRBString("TCPRLTotalBonus"));
        payrollColName.add(BTrek.getRBString("TCPRLTotalPay"));

        initPreparedStatement();

        payrollPanel = this;

        createContent();
        displaySelectedDate();
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psEmpWageQuery = BTrek.getDB().getPreStat(empWageQuery);
            psEmpNameQuery = BTrek.getMasterDB().getPreStat(empNameQuery);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent(){
        framePane = new JPanel(new BorderLayout(4,4));
        //arrange the panel accordingly
        framePane.add(createCalendarPanel(), BorderLayout.WEST);
        framePane.add(createPayrollContent(), BorderLayout.CENTER);
        mainPanel.add(framePane, BorderLayout.CENTER);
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

        dateChooserCal = new PayrollMultiDateChooser(chosenDateTxt, shiftCB);
        //set default selected shift
        todayButton = new JButton(BTrek.getRBString("TodayButton"));
        clearButton = new JButton(BTrek.getRBString("ClearButton"));
        selectAllButton = new JButton(BTrek.getRBString("SelectAllButton"));
        viewPayrollButton = new JButton("<HTML><STRONG>"+BTrek.getRBString("ViewButton")+"</STRONG></HTML>");
        hideButton = new JButton(BTrek.getRBString("HideCalButton"));

        todayButton.addActionListener(this);
        clearButton.addActionListener(this);
        selectAllButton.addActionListener(this);
        viewPayrollButton.addActionListener(this);
        hideButton.addActionListener(this);

        FormLayout layout = new FormLayout(
                                "5dlu:G, F:30dlu, R:P, 4dlu, 60dlu, 5dlu:G",          //all colummns
                                "P, 4dlu, P, 4dlu, P, 4dlu, P");  //4 rows

        PanelBuilder formBuilder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();

        formBuilder.addLabel(BTrek.getRBString("PCShift"), cc.xy(3, 1));
        formBuilder.add(shiftCB, cc.xy(5, 1));
        formBuilder.add(todayButton, cc.xywh(2, 3, 2, 1));
        formBuilder.add(clearButton, cc.xywh(2, 5, 2, 1));
        formBuilder.add(selectAllButton, cc.xy(5, 3));
        formBuilder.add(viewPayrollButton, cc.xy(5, 5));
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
        calendarSIF = new SimpleInternalFrame(BTrek.getRBString("PRLChoosePayDate"));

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
        selDateRowData.removeAllElements();

        returnSelDateVec = dateChooserCal.getSelDateVec();
        returnSelShiftVec = dateChooserCal.getSelShiftVec();

        if (returnSelDateVec.size() > 0){

            for(int i=0; i < returnSelDateVec.size(); i++){
                Vector newRow = new Vector();
                newRow.add(new Integer(i+1));
                newRow.add(returnSelDateVec.elementAt(i));
                newRow.add(returnSelShiftVec.elementAt(i));

                selDateRowData.add(newRow);
            }
        }
        MyTableModel newTableModel = new MyTableModel(selDateRowData, selDateColName);
        selDateTable.setModel(newTableModel);

        int [] widthSize = {20, 60, 30};
        for(int i=0; i < widthSize.length; i++){
            //adjust the column width
            TableColumn column = null;
            column = selDateTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            if(i == 1){
                column.setCellRenderer(new SMRTDateRenderer(SwingConstants.CENTER));
            }
            else{
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                if(i == 0){
                    colRenderer.setBackground(Color.LIGHT_GRAY);
                }
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
    }
    // -------------------------------- payroll code ----------------------------------

    private SimpleInternalFrame createPayrollContent(){
        payrollFrame = new SimpleInternalFrame(BTrek.getRBString("PRLViewRpt"));

        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("PRLClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted


        JToolBar payrollToolbar = new ExtToolBar("payrollToolBar");
        payrollToolbar.add(exitIconButton);

        payrollFrame.setToolBar(payrollToolbar);
        payrollFrame.setContent(createPayrollPanel());

        payrollPanel.add(payrollFrame, BorderLayout.CENTER);
        return payrollFrame;
    }

    private JPanel createPayrollPanel(){
        searchButton = new JButton(BTrek.getRBString("SearchButton"));
        searchButton.addActionListener(this);

        searchEmpTxt = new JTextField();
        searchEmpTxt.addActionListener(this);

        totalDayTxt = new JTextField();
        startDateTxt = new JTextField();
        endDateTxt = new JTextField();
        totalEmpTxt = new JTextField();
        totalWageTxt = new JTextField();

        totalDayTxt.setEditable(false);
        startDateTxt.setEditable(false);
        endDateTxt.setEditable(false);
        totalEmpTxt.setEditable(false);
        totalWageTxt.setEditable(false);
        // --------------- search bar ----------------------------------------------------
        FormLayout searchLayout = new FormLayout("5dlu, P, 2dlu, 80dlu, 5dlu, P, 5dlu", "5dlu,P,5dlu");
        CellConstraints cc = new CellConstraints();

        PanelBuilder searchBuilder = new PanelBuilder(searchLayout);
        searchBuilder.addLabel(BTrek.getRBString("ELEmpID"), cc.xy(2,2));
        searchBuilder.add(searchEmpTxt, cc.xy(4,2));
        searchBuilder.add(searchButton, cc.xy(6,2));

        // --------------- builder the wage info display -----------------------------------------

        FormLayout layout = new FormLayout("5dlu, R:P, 2dlu, 30dlu, 5dlu, "+ //total payroll day
                                           "R:P, 2dlu, 55dlu, 5dlu, "+        //start day
                                           "R:P, 2dlu, 55dlu, 5dlu:G, "+        //end day
                                           "R:P, 2dlu, 30dlu, 5dlu, "+        //total emp
                                           "R:P, 2dlu, 60dlu, 5dlu",                 //total wage
                                           "5dlu, P, 5dlu");
        PanelBuilder builder = new PanelBuilder(layout);
        builder.addLabel(BTrek.getRBString("PRLTotalPayDate"), cc.xy(2,2));
        builder.add(totalDayTxt, cc.xy(4,2));
        builder.addLabel(BTrek.getRBString("From"), cc.xy(6,2));
        builder.add(startDateTxt, cc.xy(8,2));
        builder.addLabel(BTrek.getRBString("To"), cc.xy(10,2));
        builder.add(endDateTxt, cc.xy(12,2));
        builder.addLabel(BTrek.getRBString("PRLTotalEmp"), cc.xy(14,2));
        builder.add(totalEmpTxt, cc.xy(16,2));
        builder.addLabel(BTrek.getRBString("PRLTotalWage"), cc.xy(18,2));
        builder.add(totalWageTxt, cc.xy(20,2));
        builder.getPanel().setBackground(new Color(220,215,200));

        // ------------- build the wage table ---------------------------------

        payrollTable = new JTable();
        payrollTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        payrollTable.getSelectionModel().addListSelectionListener(this);
        payrollTable.addMouseListener(this);

        payrollSC = new JScrollPane(payrollTable);
        payrollSC.setPreferredSize(new Dimension(tableWidth,tableHeight));
        payrollSC.setMinimumSize(new Dimension(tableWidth,tableHeight));
        payrollSC.setBorder(new MatteBorder(1,0,1,0, Color.LIGHT_GRAY));
        payrollSC.getViewport().setBackground(Color.WHITE);

        // --------------------- create button bar ----------------------
        ButtonBarBuilder buttonBar = new ButtonBarBuilder();

        viewCalendarButton = new JButton(BTrek.getRBString("ViewCalButton"));
        viewCalendarButton.setEnabled(false);
        viewCalendarButton.addActionListener(this);

        viewDetailButton = new JButton(BTrek.getRBString("ViewDetailsButton"));
        viewDetailButton.setEnabled(false);
        viewDetailButton.addActionListener(this);

        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);

        printDetailChkB = new JCheckBox(BTrek.getRBString("PrintDetailsButton"));
        printDetailChkB.setOpaque(false);

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        exportButton.addActionListener(this);
        progressBar = new JProgressBar(0,100);
        
        buttonBar.addGridded(viewCalendarButton);
        buttonBar.addUnrelatedGap();
        buttonBar.addFixedNarrow(printButton);
        buttonBar.addRelatedGap();
        buttonBar.addFixedNarrow(printDetailChkB);
        buttonBar.addGlue();
        buttonBar.addGridded(exportButton);
        buttonBar.addUnrelatedGap();
        buttonBar.addFixed(progressBar);
        buttonBar.addUnrelatedGap();
        buttonBar.addGridded(viewDetailButton);
        buttonBar.addUnrelatedGap();
        buttonBar.addGridded(closeButton);
        buttonBar.getPanel().setBorder(BorderFactory.createEmptyBorder(5,15,6,15));

        // --------------- combine all the component ------------------
        FormLayout mainLayout = new FormLayout("F:P:G", "P, P, F:P:G, P");
        PanelBuilder mainBuilder = new PanelBuilder(mainLayout);
        mainBuilder.add(searchBuilder.getPanel(), cc.xy(1,1));
        mainBuilder.add(builder.getPanel(), cc.xy(1,2));
        mainBuilder.add(payrollSC, cc.xy(1,3));
        mainBuilder.add(buttonBar.getPanel(), cc.xy(1,4));

        return mainBuilder.getPanel();
    }

    // find the record store under the selected date
    private void viewPayrollAction(){
        boolean startDateFlag = true;
        boolean consecutiveDateFlag = false;

        java.util.Date startDate = null;
        java.util.Date endDate = null;

        int nextDay_Day = 0;
        int nextDay_Month = 0;
        int nextDay_Year = 0;

        payrollDateSelVec.clear(); //clear old values

        Vector newRow = null;

        //obtain the selected dates and then sort to them into various consecutive date ranges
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
            }
            else{
                consecutiveDateFlag = false;
            }
            if(startDateFlag){ //start date
                //store the startDate and obtain the next day of the start day to check for consecutive date
                newRow = new Vector();
                startDate = calTmp.getTime();
                endDate = startDate;
                newRow.add(startDate);
                startDateFlag = false;
            }
            else{ //end date
                //check if the current date is the consecutive date
                // if yes, set new end date, check for the next consecutive date
                // if no, store current date as the en
                if(consecutiveDateFlag){
                    endDate = calTmp.getTime(); //set new end date
                }
                else{
                    //store the end date and store a new startdate
                    newRow.add(endDate);
                    payrollDateSelVec.add(newRow);
                    //store the startDate and obtain the next day of the start day to check for consecutive date
                    newRow = new Vector();
                    startDate = calTmp.getTime();
                    endDate = startDate; //new endDate
                    newRow.add(startDate);
                }
            }
            newPrint = new Vector();
            newPrint.add(startDate);
            newPrint.add(endDate);
            calTmp.add(Calendar.DAY_OF_MONTH, 1);
            nextDay_Day = calTmp.get(Calendar.DAY_OF_MONTH);
            nextDay_Month = calTmp.get(Calendar.MONTH);
            nextDay_Year = calTmp.get(Calendar.YEAR);
        }
        //add the last end date selection
        if(selDateTable.getRowCount() > 0){
            newRow.add(endDate);
            payrollDateSelVec.add(newRow);
        }
        //for each date range, find the EmpWage and combine them together
        //System.out.println("Payroll Date Selection Range: *************************************************** ");
        Vector payrollTmpVec = new Vector();
        try{
            String shiftNum = shiftCB.getSelectedItem().toString();
            String shift_number="";
            if(shiftNum.equals(BTrek.getRBString("AllShift"))){
                shiftNum = "%";
                shift_number = "%";
            }
            else{
                shift_number = shiftNum;
                shiftNum = shiftNum + '%';
            }
            psEmpWageQuery.setString(3, BTrek.getProductionLine());
            psEmpWageQuery.setString(4, shiftNum);

            for(int i = 0; i < payrollDateSelVec.size(); i++){

                Vector curRow = (Vector)payrollDateSelVec.elementAt(i);

                startDate = (java.util.Date)curRow.elementAt(0);
                endDate = (java.util.Date)curRow.elementAt(1);
                
                calTmp.setTime(endDate);
                calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
                endDate = calTmp.getTime();
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year eg.2013
                String mm= d.substring(5, 7); 
                String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                
                psEmpWageQuery.setDate(1, new java.sql.Date(startDate.getTime()));
                psEmpWageQuery.setDate(2, new java.sql.Date(endDate.getTime()));

                Vector tmpVec = BTrek.get_empdata().payroll(filename, startDate, endDate,shift_number);
                tmpVec = SMCUtility.setNullToZero(5, tmpVec); //if the Bundle cnt field is null, set to zero
                //add the result to the payrollTmpVec
                for(int k=0; k < tmpVec.size(); k++){
                    payrollTmpVec.add(tmpVec.elementAt(k));
                }
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"Payroll: viewPayrollAction()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
        //calculate payment and store in the payrollInfoVec

        //first combine all the normal shift and overtime shift together
        // 1st parse - find all the normal shift and create empty overtime fields
        
        PayrollInfo(payrollTmpVec,false);
        contructPayrollTable();
    }

    private void PayrollInfo(Vector payrollTmpVec,boolean isExport)
    {
        Vector calcVec = new Vector();
        for(int i=0; i < payrollTmpVec.size(); i++){
            Vector newPayRow = new Vector();
            Vector payrollRow = (Vector)payrollTmpVec.elementAt(i);
            int shiftNum = Integer.parseInt(payrollRow.elementAt(1).toString());

            if(shiftNum < 100){ //if normal shift then insert

                for(int j=0; j < payrollRow.size(); j++){
                    newPayRow.add(payrollRow.elementAt(j));
                }
                //add empty OverTime at position at 8, 9 & 10
                newPayRow.insertElementAt(new Integer(0), 8); //OT-PcsCnt
                newPayRow.insertElementAt(new Float(0), 9);   //OT-BundleCnt
                newPayRow.insertElementAt(new Float(0), 10);  //OT-wkDuration

                calcVec.add(newPayRow);
            }
        }
        // 2nd parse - find overtime shift and insert into the overtime fields
        //             if no entry, then insert the new fields
        boolean foundFlag = false;
        boolean searchDone = false;
        int searchIndex = 0;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        for(int i=0; i < payrollTmpVec.size(); i++){
            Vector newPayRow = new Vector();
            Vector payrollRow = (Vector)payrollTmpVec.elementAt(i);

            int shiftNum = Integer.parseInt(payrollRow.elementAt(1).toString());

            if(shiftNum >= 100){ 
                try {
                    //if overtime shift then start to combine or insert
           searchDone = false;
           foundFlag = false;
           shiftNum = shiftNum/100; //get the actual shift number
           String OTID = showDate((java.util.Date)(simpleDateFormat.parse(payrollRow.elementAt(0).toString())))+//showDate((java.util.Date)payrollRow.elementAt(0)) + //WorkDate
                         String.valueOf(shiftNum) +              //Shift
                         payrollRow.elementAt(2).toString() +    //EmpID
                         payrollRow.elementAt(3).toString();     //OpCode
      

   while(!searchDone){
       if(searchIndex >= calcVec.size()){ //stop when reach the end
           searchDone = true;
       }
       else{
           //check if the date, shift, empID and opcode matched
           //if so, combine the result, else search next
           Vector calcVecRow = (Vector)calcVec.elementAt(searchIndex);

           String normID = showDate((java.util.Date)(simpleDateFormat.parse(calcVecRow.elementAt(0).toString())))+//showDate((java.util.Date)calcVecRow.elementAt(0)) + //WorkDate
                           calcVecRow.elementAt(1).toString() +    //Shift
                           calcVecRow.elementAt(2).toString() +   //EmpID
                           calcVecRow.elementAt(3).toString();     //OpCode

         //  if(OTID.compareTo(normID) < 0){ //OTID is smaller, insert a new entry at searchIndex and quit
         if(shiftNum > 99){ //Yuha 21 03 24 change the condition
               //System.out.println(" OTID is smaller ---> insert new Entry! and quit");
               newPayRow.add(payrollRow.elementAt(0)); //workdate
               newPayRow.add(new Integer(shiftNum));   //shift
               newPayRow.add(payrollRow.elementAt(2)); //empID
               newPayRow.add(payrollRow.elementAt(3)); //Opcode
               newPayRow.add(new Integer(0));          //norm pieceCnt
               newPayRow.add(new Integer(0));			//norm bundleCnt
               newPayRow.add(new Float(0));            //norm WorkDuration
               newPayRow.add(payrollRow.elementAt(7)); //norm rate
               newPayRow.add(payrollRow.elementAt(4)); //OT pieceCnt
               newPayRow.add(payrollRow.elementAt(5)); //OT bundleCnt
               newPayRow.add(payrollRow.elementAt(6)); //OT workduration
               newPayRow.add(payrollRow.elementAt(8)); //OT rate
               newPayRow.add(payrollRow.elementAt(9)); //Pcs rate
               newPayRow.add(payrollRow.elementAt(10)); //Skill Rate
               newPayRow.add(payrollRow.elementAt(11)); //Daily Bonus

               calcVec.insertElementAt(newPayRow, searchIndex);
               //System.out.println("  *** newEntry: "+newPayRow);
               foundFlag = true;
               searchDone = true;
           }
         /*
           else if(OTID.compareTo(normID) == 0){ //OTID is same, combine and quit
               //System.out.println(" OTID is the same ---> merge Entry! and quit");
               //fill in overtime at position at 8, 9 and 10
               calcVecRow.setElementAt(payrollRow.elementAt(4), 8);
               calcVecRow.setElementAt(payrollRow.elementAt(5), 9);
               calcVecRow.setElementAt(payrollRow.elementAt(6), 10);
               calcVecRow.setElementAt(payrollRow.elementAt(8), 11);
               //System.out.println("  *** newEntry: "+calcVecRow);
               foundFlag = true;
               searchDone = true;
         
           }*/
           else{ //OTID is larger, continue to search
               //System.out.println(" OTID is the larger ---> continue the search!");
               searchIndex++;
           }
       }
   }
   //complete all the search (searchIndex reach the end of calcVec,
   //insert new row at the end of the vector
   if(!foundFlag){
       for(int j=0; j < payrollRow.size(); j++){
               if(j != 7){
                   newPayRow.add(payrollRow.elementAt(j)); //add all except skip only NormalRate
               }
       }
       //add empty normal time at position at 4, 5 and 6
       newPayRow.insertElementAt(new Integer(0), 4); //normal PcsCnt
       newPayRow.insertElementAt(new Integer(0), 5); //normal BundleCnt
       newPayRow.insertElementAt(new Float(0), 6);   //normal WorkDuration
       newPayRow.insertElementAt(payrollRow.elementAt(7),7);//Normal Rate

       calcVec.add(newPayRow);
   }            } catch (ParseException ex) {
                    Logger.getLogger(Payroll.class.getName()).log(Level.SEVERE, null, ex);
                }

            }
        }
        // calculate the normal and ot pay
        for(int i=0; i < calcVec.size(); i++){
            Vector curRow = (Vector)calcVec.elementAt(i);
            float normAmt = Float.parseFloat(curRow.elementAt(4).toString());
            float normBundleCnt = Float.parseFloat(curRow.elementAt(5).toString());
            float normTime = Float.parseFloat(curRow.elementAt(6).toString());
            float normRate = Float.parseFloat(curRow.elementAt(7).toString());

            float OTAmt = Float.parseFloat(curRow.elementAt(8).toString());
             //JOptionPane.showMessageDialog(null,OTAmt, "OTAmt11 "+OTAmt,JOptionPane.INFORMATION_MESSAGE);  //yuha 21 03 24
            float OTBundleCnt = Float.parseFloat(curRow.elementAt(9).toString());
            float OTTime = Float.parseFloat(curRow.elementAt(10).toString());
            float OTRate = Float.parseFloat(curRow.elementAt(11).toString());

            float PcsRate = Float.parseFloat(curRow.elementAt(12).toString());
            float SkillRate = Float.parseFloat(curRow.elementAt(13).toString());
            float DailyBonus = Float.parseFloat(curRow.elementAt(14).toString());

            float normPay = 0;
            float OTPay = 0;

            int curRowSize = curRow.size();

            for(int k=4; k < curRowSize; k++){
                curRow.removeElementAt(4); //clear all values related row before adding new calculated value
            }
            int totalAmt = Math.round((normAmt + OTAmt));
            int totalBundleCnt = Math.round(normBundleCnt+OTBundleCnt);

            if(!BTrek.getWageCalcCode().equals("EXACT")){ //average rate - not the exact rate
                //recalculate normAmt and OTAmt using average rate of between the norm shift and overtime
                normAmt = ((normAmt + OTAmt)/(normTime + OTTime))* normTime;  //avg rate * normTime
                OTAmt = ((normAmt + OTAmt)/(normTime + OTTime))* OTTime;  //avg rate * OTTime
                //System.out.println("Average Rate: normAmt("+normAmt+") OTAmt("+OTAmt+")");
            }
            normPay = normAmt * PcsRate * normRate * SkillRate;
            OTPay = OTAmt * PcsRate * OTRate * SkillRate;
            //System.out.println("Calc Pay: normPay("+normPay+") OTPay("+OTPay+")");
            //need to round off the money field according to what is specified in the setting.
            curRow.add(new Integer(totalAmt));
            curRow.add(new Integer(totalBundleCnt));
            curRow.add((BTrek.getDecimalConvert().PayRateDecimal(normPay)));
            curRow.add((BTrek.getDecimalConvert().PayRateDecimal(OTPay)));
            curRow.add(new Float(BTrek.getDecimalConvert().PayRateDecimal(DailyBonus)));
        }
        //find number of employee record
        Vector empVec = new Vector();
        boolean empFoundFlag = false;
        for(int i=0; i < calcVec.size(); i++){
            String empIDValue = ((Vector)calcVec.elementAt(i)).elementAt(2).toString();

            empFoundFlag = false;
            for(int j=0; j < empVec.size(); j++){
                String curEmpID = empVec.elementAt(j).toString();
                if(curEmpID.equals(empIDValue)){
                    empFoundFlag = true;
                }
            }
            if(!empFoundFlag){
                //System.out.println("Added new EmpID: "+empIDValue);
                empVec.add(empIDValue);
            }
        }
        //System.out.println("List of Emp Record:"+empVec);
       if(!isExport) payrollInfoVec.clear();
       
       paySummaryExportVect.clear();
        // then combine all the pay of that particular person
        for(int i=0; i < empVec.size(); i++){
            int totalAmt = 0;
            int totalBundleCnt = 0;
            float totalNormPay = 0;
            float totalOTPay = 0;
            float totalDailyBonus = 0;
            String empNameValue = "";
            String empIDValue = empVec.elementAt(i).toString();
            try{
                //retrive the empName
                psEmpNameQuery.setString(1, empIDValue);
                Vector empNameVec = BTrek.getMasterDB().preQueryToVector(psEmpNameQuery);
                if(empNameVec.size() > 0){
                    empNameValue = empNameVec.elementAt(0).toString();
                }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null, "Payroll: Search for empName"+ex2, BTrek.getRBString("Message"), 1);
            }
            //start combine pay
            java.util.Date prevWkDate = new java.util.Date(0);
            for(int j=0; j < calcVec.size(); j++){
                try {
                    Vector curRow = (Vector)calcVec.elementAt(j);
                    String curEmpID = curRow.elementAt(2).toString();
                    java.util.Date curWkDate = (java.util.Date)(simpleDateFormat.parse(curRow.elementAt(0).toString()));
                    if(curEmpID.equals(empIDValue)){
                        totalAmt += Integer.parseInt(curRow.elementAt(4).toString());
                        totalBundleCnt += Integer.parseInt(curRow.elementAt(5).toString());
                        totalNormPay += Float.parseFloat(curRow.elementAt(6).toString());
                        totalOTPay += Float.parseFloat(curRow.elementAt(7).toString());  //yuha 7 to 8

                        if(curWkDate.compareTo(prevWkDate) > 0){
                            //System.out.println("Not the Same workDate! add totalDailyBonus");
                            totalDailyBonus += Float.parseFloat(curRow.elementAt(8).toString());
                        }
                        prevWkDate = curWkDate;
                    }
                }
                catch (ParseException ex) {
                    Logger.getLogger(Payroll.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            float totalOverallPay = totalNormPay + totalOTPay + totalDailyBonus;

            Vector completePayRow = new Vector();
            completePayRow.add(new Integer((i+1)));
            completePayRow.add(empIDValue);
            completePayRow.add(empNameValue);
            completePayRow.add(new Integer(totalAmt));
            completePayRow.add(new Integer(totalBundleCnt));
            completePayRow.add((BTrek.getDecimalConvert().PayRateDecimal(totalNormPay)));
            completePayRow.add((BTrek.getDecimalConvert().PayRateDecimal(totalOTPay)));
            completePayRow.add((BTrek.getDecimalConvert().PayRateDecimal(totalDailyBonus)));
            completePayRow.add((BTrek.getDecimalConvert().PayRateDecimal(totalOverallPay)));
           // JOptionPane.showMessageDialog(null,totalAmt, "Total Amount "+totalAmt,JOptionPane.INFORMATION_MESSAGE);  //yuha 21 03 24
            payrollInfoVec.add(completePayRow);
            paySummaryExportVect.add(completePayRow);
        }
    }
    
    private void ExportPayrollReport()
    {
      int dtCount,dtCnt;
      int progBarPercent =0;
      int count=0;
      String  moNo,design,siz,colour;
      java.util.Date startDt = null;
      java.util.Date endDt = null;
      boolean exportPayroll = true;
      
      try
       {
          shiftNum = shiftCB.getSelectedItem().toString();
          String shift_number="";
          if(shiftNum.equals(BTrek.getRBString("AllShift")))
          {
              shiftNum = "%";
              shift_number = "%";
          }
          else
          {
             shift_number = shiftNum;
             shiftNum = shiftNum + "%";
          }

          for(int row=0;row<selDateTable.getModel().getRowCount();row++)
          {
             dtCnt=selDateTable.getModel().getRowCount();
             calTmp.setTime((java.util.Date)selDateTable.getValueAt(row, 1));
             startDt=calTmp.getTime();

             String d =new java.sql.Date(startDt.getTime()).toString();
             String y= d.substring(0, 4);   //get year eg.2013
             String mm= d.substring(5, 7);  //get month eg.04
             String dd= d.substring(8, 10); //get day eg.15

             calTmp.setTime(startDt);
             calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
             endDt= calTmp.getTime();
             
             String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
             Vector payRollVec = BTrek.get_empdata().payroll(filename, startDt, endDt,shift_number);
             payRollVec = SMCUtility.setNullToZero(5, payRollVec); //if the Bundle cnt field is null, set to zero
            
             PayrollInfo(payRollVec,exportPayroll);
            
             paySummaryExportVect = SMCUtility.sortTableData(1, paySummaryExportVect, true);

             if(paySummaryExportVect.size()<=0)
             {
                 exportButton.setEnabled(true);
                 continue;
             }
             path=BTrek.getQCEmpReport().readGlobalExportPath(); 
             
             File dir=new File(path+"/"+"EXPORTDATAFiles");
             if (!dir.exists())
             {
                dir.mkdir();
             }
             dir=new File(path+"/EXPORTDATAFiles"+"/PayrollReport");
             if (!dir.exists())
             {
                 dir.mkdir(); 
             }
             dir=new File(path+"/EXPORTDATAFiles"+"/PayrollReport"+"/"+y);
             if (!dir.exists())
             {
                dir.mkdir(); 
             }
             dir=new File(path+"/EXPORTDATAFiles"+"/PayrollReport"+"/"+y+"/M-"+mm);
             if (!dir.exists())
             {
                 dir.mkdir(); 
             }
             String fName=y+mm+dd+".txt";
             path = path+"\\EXPORTDATAFiles\\PayrollReport\\"+y+"\\M-"+mm+"\\"+fName;

             boolean alreadyExists = new File(path).exists();

             fileDir = new File(path);
             
             if(alreadyExists)
             {
                 int reply = JOptionPane.showConfirmDialog(null, new java.sql.Date(startDt.getTime())+".txt File already exist.Do you want to replace it?","Confirm", JOptionPane.YES_NO_OPTION);
                 if (reply == JOptionPane.NO_OPTION)
                 {
                    exportButton.setEnabled(true);
                    continue;
                 }
                 else
                 {
                    exportButton.setEnabled(false);
                 }
             }
            try
            {
            pw = new BufferedWriter(new OutputStreamWriter(
            new FileOutputStream(fileDir), "UTF8"));
            }
            catch(FileNotFoundException exception)
            {
            JOptionPane.showMessageDialog(null, "Cannot Export " +fileDir.getName()+" File,File is in Use,Close it first and Try again!");
            exportButton.setEnabled(true);
            continue;
            }
            
            for(int m=0;m<paySummaryExportVect.size();m++)
            {
               count++;
               //dtCount=payrollInfoVec.size();
               dtCount=paySummaryExportVect.size();
               if(dtCount != 0)
               {
                     progBarPercent = (100*(m+1))/dtCount;
                     progressBar.setStringPainted(true);
                     progressBar.setForeground(Color.CYAN);
                     progressBar.setValue(progBarPercent); //Set value

                     if(progBarPercent == 100 && row == dtCnt)
                     {
                       exportButton.setEnabled(true);
                     }
                }
                pw.write(BTrek.getRBString("TCPRLNo")+","+ BTrek.getRBString("TCELEmpID")+","+BTrek.getRBString("TCELEmpNameS")+","+BTrek.getRBString("TCProdAmtProd")
                        +","+ BTrek.getRBString("TCBundleCntS")+","+BTrek.getRBString("TCPRLNTPay")+","+BTrek.getRBString("TCPRLOTPay")+","+BTrek.getRBString("TCPRLTotalBonus")
                        +","+BTrek.getRBString("TCPRLTotalPay")+"\r\n");
                
                Vector PayRollSummary=(Vector)paySummaryExportVect.elementAt(m);
                String EmpId=PayRollSummary.elementAt(1).toString();
                
                pw.write("\""+PayRollSummary.elementAt(0)+"\" ,");  //No
                pw.write("\""+PayRollSummary.elementAt(1)+"\" ,"); //EmpId
                pw.write("\""+PayRollSummary.elementAt(2)+"\" ,"); //Name
                pw.write("\""+PayRollSummary.elementAt(3)+"\" ,"); //AmtProd
                pw.write("\""+PayRollSummary.elementAt(4)+"\" ,"); //PcsCnt
                pw.write("\""+PayRollSummary.elementAt(5)+"\" ,"); //NormalPay
                pw.write("\""+PayRollSummary.elementAt(6)+"\" ,"); //OTPay
                pw.write("\""+PayRollSummary.elementAt(7)+"\" ,"); //TotalBonus
                pw.write("\""+PayRollSummary.elementAt(8)+"\" ,\r\n\r\n"); //TotalPay
                
                Vector tmpData = BTrek.get_empdata().Emp_payroll(filename, startDt, endDt,EmpId, shift_number);
                tmpData = SMCUtility.setNullToZero(9, tmpData); //set BundleCnt field to zero if it is null
                String filename_empinsp = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";

                empDPVe.clear();
                
                for(int j=0; j < tmpData.size(); j++)
                {
                    Vector Vec_tmpData=(Vector)tmpData.elementAt(j);
                    Vector WkInfoVec_record =BTrek.get_empdata().Emp_logintime(filename_empinsp, startDt, endDt,EmpId, shift_number);//new Vector(); //BTrek.getMasterDB().preQueryToVector(psempWkInfoQuery_record);
                    
                    String starttime="",endtime="";
                     psbkProd.setString(1, ((Vector)tmpData.elementAt(j)).elementAt(25).toString());
                     Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                    for(int vec=0;vec<WkInfoVec_record.size();vec++)
                    {
                        Vector Vec_WkInfoVec_record=(Vector)WkInfoVec_record.elementAt(vec);
                        
                        starttime = Vec_WkInfoVec_record.elementAt(0).toString();
                        endtime = Vec_WkInfoVec_record.elementAt(1).toString();
                        Vec_tmpData.setElementAt(starttime, 11);
                        Vec_tmpData.setElementAt(endtime, 12);
                    }
                    
                     Vector newRow = new Vector();
                  //  newRow.add(i+1);
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(0));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(1));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(2));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(3));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(4));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(5));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(6));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(7));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(8));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(9));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(10));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(11));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(12));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(13));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(14));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(15));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(16));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(17));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(18));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(19));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(20));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(21));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(22));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(23));
                    newRow.add(((Vector)tmpData.elementAt(j)).elementAt(24));
                    newRow.add(((Vector)bkprod.elementAt(0)).elementAt(0).toString());
                    newRow.add(((Vector)bkprod.elementAt(0)).elementAt(1).toString());
                    newRow.add(((Vector)bkprod.elementAt(0)).elementAt(2).toString());
                    empDPVe.add(newRow); //adding data of different days to empDPVec
//                    empDPVe.add(tmpData.elementAt(j)); //adding data of different days to empDPVec
                }
               if(empPayrollFrame == null)
               {
                empPayrollFrame = new EmpPayroll();
               } 
               empPayrollFrame.sortNCalcRawData(empDPVe);
               pw.write(","+BTrek.getRBString("TCPRLWkDate")+","+BTrek.getRBString("TCWSShift")+","+BTrek.getRBString("TCEDEOTS")+","+BTrek.getRBString("TCELStn")
                        +","+BTrek.getRBString("TCMONo")+","+BTrek.getRBString("TCMODesign")+","+BTrek.getRBString("TCCSDBColor")+","+BTrek.getRBString("TCCSDBSize")
                        +","+BTrek.getRBString("TCODBOpCode")+","+BTrek.getRBString("TCEDEAmt")+","+BTrek.getRBString("TCBundleCntS")+","+BTrek.getRBString("TCProdTime")
                        +","+BTrek.getRBString("TCPDBPcsRate")+","+BTrek.getRBString("TCPDBTimeRate")
                        +","+BTrek.getRBString("TCPDBSklRate")+","+BTrek.getRBString("TCPDBPayRate")+","+BTrek.getRBString("TCProdUnitHr")+","+BTrek.getRBString("TCAvgEffS")
                        +","+BTrek.getRBString("TCProdWage")+","+BTrek.getRBString("TCPRLBonus")+","+BTrek.getRBString("TCEDEEditFlag")+"\r\n");
               
               for(int s=0;s<empDPVe.size();s++)
               {
                 Vector empDPVecRow = (Vector)empDPVe.elementAt(s);
                 
                 int timeRound = Math.round(Float.parseFloat(empDPVecRow.elementAt(11).toString()) * 10);
                 float time = ((float)timeRound)/10;
                 
                 pw.write(",\""+empDPVecRow.elementAt(0)+"\" ,"); //wkdate
                 pw.write("\""+empDPVecRow.elementAt(1)+"\" ,"); //Shift
                 pw.write("\""+empDPVecRow.elementAt(2)+"\" ,"); //OT
                 pw.write("\""+empDPVecRow.elementAt(3)+"\" ,"); //Stn
                 pw.write("\""+empDPVecRow.elementAt(4)+"\" ,"); //MONO
                 pw.write("\""+empDPVecRow.elementAt(5)+"\" ,"); //Design
                 pw.write("\""+empDPVecRow.elementAt(6)+"\" ,"); //Color
                 pw.write("\""+empDPVecRow.elementAt(7)+"\" ,"); //Size
                 pw.write("\""+empDPVecRow.elementAt(8)+"\" ,"); //OpCode
                 pw.write("\""+empDPVecRow.elementAt(9)+"\" ,"); //Amt
                 pw.write("\""+empDPVecRow.elementAt(10)+"\" ,"); //PcsCnt
                 pw.write("\""+time+"\" ,"); //TimeInMin
                // pw.write("\""+empDPVecRow.elementAt(12)+"\" ,"); //StartTime
               //  pw.write("\""+empDPVecRow.elementAt(13)+"\" ,"); //EndTime
                 pw.write("\""+empDPVecRow.elementAt(12)+"\" ,"); //PieceRate
                 pw.write("\""+BTrek.getDecimalConvert().DecimalLimit(empDPVecRow.elementAt(13).toString(),2)+"\" ,"); //TimeRate
                 pw.write("\""+BTrek.getDecimalConvert().DecimalLimit(empDPVecRow.elementAt(14).toString(),2)+"\" ,"); //SkillRate
                 pw.write("\""+BTrek.getDecimalConvert().PayRateDecimal(empDPVecRow.elementAt(15).toString())+"\" ,"); //PayRate
                 pw.write("\""+BTrek.getDecimalConvert().DecimalLimit(empDPVecRow.elementAt(16).toString(),2)+"\" ,"); //Unit/Hr
                 pw.write("\""+BTrek.getDecimalConvert().DecimalLimit(empDPVecRow.elementAt(17).toString(),0)+"\" ,"); //AvgEff%
                 pw.write("\""+BTrek.getDecimalConvert().DecimalLimit(empDPVecRow.elementAt(18).toString(),4)+"\" ,"); //Wage
                 pw.write("\""+empDPVecRow.elementAt(19)+"\" ,"); //Bonus
                 pw.write("\""+empDPVecRow.elementAt(20)+"\" ,\r\n"); //Edited
               }
                 pw.write("\r\n\r\n\r\n");
             }       
                 pw.flush();
                 pw.close();
           }
           int index= path.lastIndexOf("\\");
           if(count>0)
           {
             JOptionPane.showMessageDialog(null, BTrek.getRBString("ExportFile")+path.substring(0, index));
             exportButton.setEnabled(true);
           }
       }
       catch (Exception e)
       {
         e.printStackTrace();
       }
 }
    
    private void contructPayrollTable(){
        //sort data according to column 1 field -- empName
        payrollInfoVec = SMCUtility.sortTableData(1, payrollInfoVec, true);
        payrollTM = new MyTableModel(payrollInfoVec, payrollColName);
        payrollTable.setModel(payrollTM);
        payrollTable.getTableHeader().setReorderingAllowed(false);
        //System.out.println(altPosVec);
        TableColumnModel tcm = payrollTable.getColumnModel();
        TableColumn tc = null;

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();

        //adjust the column width
        int [] widthSize = {25,100,160,60,60,80,80,80,80};
        for(int i=0; i < widthSize.length; i++){
            tc = tcm.getColumn(i);
            tc.setPreferredWidth(widthSize[i]);
            if(i == 1){
                cell = new DefaultTableCellRenderer();
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((TableCellRenderer)cell);
            }
            if((i == 5)||(i == 6)||(i == 7)||(i == 8)){
                cell = new DefaultTableCellRenderer();
                cell.setHorizontalAlignment(SwingConstants.RIGHT);
                tc.setCellRenderer((TableCellRenderer)cell);
            }
        }
        payrollTable.setDefaultRenderer(Float.class, new DecimalCellRenderer(BTrek.MoneyDecPlace));

        if(selDateTable.getRowCount() > 0){
            totalDayTxt.setText(String.valueOf(selDateTable.getRowCount()));
            startDateTxt.setText(dateFormatter.format(selDateTable.getValueAt(0, 1)));
            endDateTxt.setText(dateFormatter.format(selDateTable.getValueAt(selDateTable.getRowCount()-1,
                                                    1)));
        }
        else{
            totalDayTxt.setText("");
            startDateTxt.setText("");
            endDateTxt.setText("");
        }
        if(payrollTable.getRowCount() > 0){
            TotalEmp = String.valueOf(payrollTable.getRowCount());
            totalEmpTxt.setText(TotalEmp);
            float totalWage = 0;
            for(int i=0; i < payrollTable.getRowCount(); i++){
                totalWage += Float.parseFloat(payrollTable.getValueAt(i, 8).toString());
            }
            totalWageTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(totalWage) );
        }
        else{
            totalEmpTxt.setText("");
            totalWageTxt.setText("");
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
            closeFrame();
        }
        else if(source == hideButton){
            framePane.remove(calendarSIF);
            viewCalendarButton.setEnabled(true);
            framePane.updateUI();
        }
        else if(source == viewCalendarButton){
            framePane.add(calendarSIF, BorderLayout.WEST);
            viewCalendarButton.setEnabled(false);
            framePane.updateUI();
        }
        else if(source == todayButton){
            dateChooserCal.today();
            viewPayrollAction();
        }
        else if(source == clearButton){
            dateChooserCal.clearAllSelection();
            viewPayrollAction();
        }
        else if(source == selectAllButton){
            dateChooserCal.selectWholeMonth();
        }
        else if(source == shiftCB){
            lastChosenCBIndex = shiftCB.getSelectedIndex();
            //System.out.println("Update Calendar via change of shift");
            dateChooserCal.refreshDataNUpdCalView();
        }
        else if(source == viewPayrollButton){
           //update current production
	    EWLUTIL.updCurEWL();
            //refresh the previous payroll
            viewPayrollAction();
        }
        else if(source == viewDetailButton){
            if(empPayrollFrame == null){
                empPayrollFrame = new EmpPayroll();
            }
            int selRow = payrollTable.getSelectedRow();
            empPayrollFrame.setData(payrollTable.getValueAt(selRow, 1).toString(), //EmpID
                                    payrollTable.getValueAt(selRow, 2).toString(), //EmpName
                                    payrollDateSelVec,
                                    startDateTxt.getText(),
                                    endDateTxt.getText(),
                                    totalDayTxt.getText(),
                                    shiftCB.getSelectedItem().toString());
            empPayrollFrame.showFrame();
        }
        else if(source == printButton){
           PrintSMRT.printPayrollSummary(printDetailChkB.isSelected());
        }
        else if(source == searchButton || source == searchEmpTxt){
           SMCUtility.searchTable(searchEmpTxt.getText().trim(), 1, payrollSC);
        }
        else if(source == exportButton)
        {
            exportButton.setEnabled(false); 
            new Thread(new Payroll.thread1()).start(); //Start the thread
        }
    }

    public class thread1 implements Runnable{
		public void run(){
                    ExportPayrollReport();
		}
   }
    public static EmpPayroll getEmpPayroll(){
        return empPayrollFrame;
    }

    public void closeFrame(){
        BTrek.removeContent(payrollPanel);
    }
    /********************************************
     * ListSelectionListenter -- payroll Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        int selectedRow;
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();

        if(le.getValueIsAdjusting()) {
            return;
        }
        if(lsm.isSelectionEmpty()) {
            if(lsm == payrollTable.getSelectionModel()){
                viewDetailButton.setEnabled(false);
            }
        }
        else {
            if(lsm == payrollTable.getSelectionModel()){
                if(payrollTable.getSelectedRow() >=0){
                    viewDetailButton.setEnabled(true);
                }
            }
        }
    }
    /********************************************
     * MouseListenter -- payroll Table
     *
     ********************************************/
    public void mouseClicked(MouseEvent e){
        Object source = e.getSource();
        if(source == payrollTable){
            if (e.getClickCount()==2) {
                viewDetailButton.doClick();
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

    /**********************************
      * caret listener
      **********************************/

    public void caretUpdate(CaretEvent e){
        Object source = e.getSource();
        if(source == chosenDateTxt){
            //System.out.println("chosenDateTxt action fire!: "+chosenDateTxt.getText());
            if(!chosenDateTxt.getText().equals("")){ //to private unnecessary displaySelectedDate function call.
                displaySelectedDate();
            }
            //check if at least one date is chosen, then turn off the comboBox selection
            if(selDateTable.getRowCount() >= 1){
                shiftCB.setEnabled(false);
            }
            else{
                shiftCB.setEnabled(true);
            }
        }
    }
    /*************************
     * util function
     *************************/
    private String showDate(java.util.Date dateInput){
        GregorianCalendar date = new GregorianCalendar();
        date.setTime(dateInput);
        return (date.get(Calendar.YEAR)+"/"+
                String.valueOf(date.get(Calendar.MONTH)+1)+"/"+
                date.get(Calendar.DAY_OF_MONTH));
    }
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
            JOptionPane.showMessageDialog(null, "Payroll: refreshShiftCB()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }

    /*************************************************
    * Overload the generic "show()" function for
    * JFrame.  Need to refresh all the database
    * tables as they may have been changed in previous
    * GUI, and clear the form
    *************************************************/

    public void showFrame(){
    	//update current production
        EWLUTIL.updCurEWL();
        dateChooserCal.refreshDataNUpdCalView();
	//clear all selection
        dateChooserCal.clearAllSelection();
        //reset to refresh tables
        refreshShiftCB();
        viewPayrollAction();
    }
    /***************************
     * return variable for printing
     ***************************/
    public String getTotalDateNShift(){
        return BTrek.getRBString("PRLTotalPayDate") + ": " + totalDayTxt.getText() +
               "   " + BTrek.getRBString("From") + " " + startDateTxt.getText() +
               " " + BTrek.getRBString("To") + " " + endDateTxt.getText() +
               "   " + BTrek.getRBString("PCShift") + ": " + shiftCB.getSelectedItem().toString();
    }

    public String getTotalEmpNWage(){
        return BTrek.getRBString("PRLTotalEmp") + ": " + totalEmpTxt.getText() +
               "   " + BTrek.getRBString("PRLTotalWage") + ": " + totalWageTxt.getText() + " ";
    }

    public Vector getTableData(){
        Vector curTable = payrollTM.getAllData();
        Vector printTable = new Vector();

        for(int i=0; i < curTable.size(); i++){
            Vector curRow = (Vector)(curTable.elementAt(i));
            Vector newRow = new Vector();
            for(int j=0; j < curRow.size(); j++){
                 if(j==5 || j==6 || j==7 || j==8){
                    newRow.add(BTrek.getDecimalConvert().MoneyDecimal(curRow.elementAt(j).toString()));
                 }
                 else{
                    newRow.add(curRow.elementAt(j));
                 }
            }
            printTable.add(newRow);
        }
        return printTable;
    }
    /************** use for printing detail *****************/
    public void setEmpPayrollData(int selRow){
        if(empPayrollFrame == null){
            empPayrollFrame = new EmpPayroll();
        }
	//set new data
        empPayrollFrame.setData(payrollTable.getValueAt(selRow, 1).toString(), //EmpID
                        payrollTable.getValueAt(selRow, 2).toString(), //EmpName
                        payrollDateSelVec,
                        startDateTxt.getText(),
                        endDateTxt.getText(),
                        totalDayTxt.getText(),
                        shiftCB.getSelectedItem().toString());
	//refresh internal table
        empPayrollFrame.silentRefresh();
	}
	public int getTableRowCount(){
		return payrollTable.getRowCount();
	}
}
