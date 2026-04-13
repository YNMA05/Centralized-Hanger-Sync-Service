// $Id: CurProdEdit.java,v 1.4 2006/01/19 00:56:06 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 22 Jan 2004
 *
 * SMC prototype
 *********************************************************/

package com.smartmrt.production;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.util.Set.*;
import java.text.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimerTask;
import java.util.Timer;
import java.io.FileWriter;   // Import the FileWriter class
import java.time.format.DateTimeFormatter;  
import java.time.LocalDateTime;  
import java.nio.file.*;
import java.io.PrintWriter;
import java.io.*;

public class CurProdEdit extends JPanel
            implements ActionListener, CaretListener, ListSelectionListener, MouseListener
{
    //******** GUI variable
    JPanel ProdEditPanel;
    JPanel framePane;
    CurEmpDataEditor empEditor;
    // --------- variable under calendar panel -------
    SimpleInternalFrame calendarSIF;
    CurProdEditDateChooser dateChooserCal;
    JComboBox shiftCB;
    JButton clearButton, viewProdEditButton, hideButton;
    JButton todayButton;
    JTextField chosenDateTxt;
    JTextField chosenEmpTxt;
    JTable selEmpTable;
    int lastChosenCBIndex = 0;
    // --------------- dailyBonus Panel ----------------
    JFrame dailyBonusPane;
    JTextField dailyBonusChangeTxt;
    JButton dailyBonusUpdateButton, dailyBonusCancelButton;
    // ------------------------------ production view variable --------------------------
    // ----------- global variables --------
    JPanel CurProdPanel;
    SimpleInternalFrame CurProdFrame;

    ToolBarButton exitIconButton;

    static int tableWidth = 990;
    static int tableHeight = 250;

    JTextField EmpIDTxt, EmpNameTxt;
    JTextField dateTxt, skillLevelTxt;
    JTextField shiftTxt;

    JTextField normTotalAmtTxt, OTTotalAmtTxt;
    JTextField normTotalWageTxt, OTTotalWageTxt, GrandTotalWageTxt, normTotalTimeTxt, OTTotalTimeTxt;
    JTextField dailyBonusTotalTxt;

    JTable empRecTable;
    MyTableModel empRecTableModel;
    JScrollPane empRecTableSclPane;

    JButton changeDailyBonusButton;
    JButton editButton, addButton, delButton, closeButton;
    JButton viewCalendarButton;

    int VIEW_OPTION_COLUMN = 7;

    // -- database tmp variables ---

    Vector selEmpColName;
    Vector selEmpRowData;

    Vector empRecColName;
    Vector empRecRowData;

    static String empListQuery = "SELECT EmpID, FirstName ++ ' ' ++ LastName "+
                                 "FROM Emp Order BY EmpID";

    static String empSkillQuery = "SELECT SkillLevel FROM Emp WHERE EmpID=?";

//    static String empWkDataQuery = "SELECT E.Shift, E.StationID, "+
//                                   "E.ProdID, E.ProdID, E.ProdID, E.ProdID, E.OpCode, "+
//                                   "E.PieceCnt, E.BundleCnt, E.WorkDuration, E.PieceRate, E.SAM, "+
//                                   "E.NormalRate, E.OverTimeRate, E.PercentDev, E.DailyBonus, E.EWkLogID, CAST(E.CurWkDate AS DATETIME) "+
//                                   "FROM EWL E "+
//                                   "WHERE E.CurWkDate >= ? AND E.CurWkDate < ? AND E.ProdLine=? AND E.EmpID=? AND "+
//                                   "E.Shift like ? AND "+
//                                   "E.PieceCnt > 0 "+
//                                   "ORDER BY E.OpCode, E.Shift, E.StationID";
    
    static String empWkDataQuery = "SELECT E.Shift, E.StationID, "+
                                   "E.ProdID, E.ProdID, E.ProdID, E.ProdID, E.OpCode, "+
                                   "E.PieceCnt, E.BundleCnt, E.WorkDuration, E.PieceRate, E.SAM, "+
                                   "E.NormalRate, E.OverTimeRate, E.PercentDev, E.DailyBonus, CAST(E.CurWkDate AS DATETIME) "+
                                   "FROM EWL E "+
                                   "WHERE E.CurWkDate >= ? AND E.CurWkDate < ? AND E.ProdLine=? AND E.EmpID=? AND "+
                                   "E.Shift like ? AND "+
                                   "E.PieceCnt > 0 "+
                                   "ORDER BY E.OpCode, E.Shift, E.StationID";
    
    String m_production = "SELECT MONo, DesignCode, DesignColor, DesignSize, DESIGNID "+
                           "FROM Production WHERE PRODID=? ";
    String emp_dailyB = "SELECT S.DAILYBONUS WHERE S.SKILLLEVEL=E.SKILLLEVEL AND E.EMPID=?"; //Fiza 280222                           
//    static String delEWL = "DELETE FROM EWL WHERE EwkLogID=?";
     static String delEWL = "DELETE FROM EWL WHERE OPCODE=? and PRODID=? and EMPID=? and SHIFT=?";
   // static String delPREV_EWL = "DELETE FROM PREV_EWL WHERE EwkLogID=?";
    static String changeBonusQuery = "UPDATE EWL SET DailyBonus=? WHERE EWkLogID=?";
    String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE, OrderQtty FROM BKProduction WHERE DESIGNSIZE=? ";
    static PreparedStatement psEmpListQuery;
    static PreparedStatement psEmpSkillQuery;
    static PreparedStatement psEmpWkDataQuery;
    static PreparedStatement psDelEWL;
 //   static PreparedStatement psDelPREV_EWL;
    static PreparedStatement psChangeBonusQuery;
    static PreparedStatement psm_production;
    static PreparedStatement psbkProd;
    String prodID;

    // --- database
    public CurProdEdit(){
        super(new BorderLayout());

        ProdEditPanel = this;

        selEmpColName = new Vector();
        selEmpColName.add(BTrek.getRBString("ELEmpID"));
        selEmpColName.add(BTrek.getRBString("ELEmpNameS"));

        empRecColName = new Vector();
        empRecColName.add(BTrek.getRBString("WSShift"));
        empRecColName.add(BTrek.getRBString("EDEOTS"));
        empRecColName.add(BTrek.getRBString("ELStn"));
        empRecColName.add(BTrek.getRBString("MONo"));
        empRecColName.add(BTrek.getRBString("MODesign"));
        empRecColName.add(BTrek.getRBString("TDsnColor"));
        //empRecColName.add(BTrek.getRBString("CSDBSize"));
        empRecColName.add(BTrek.getRBString("TArticleSize"));
        empRecColName.add(BTrek.getRBString("SDBCodeShort"));
        empRecColName.add(BTrek.getRBString("SsizeDBCodeShort"));
        empRecColName.add("DesignID"); //Fiza 280222
        empRecColName.add(BTrek.getRBString("ODBOpCode"));
        empRecColName.add(BTrek.getRBString("EDEAmt"));
        empRecColName.add(BTrek.getRBString("BundleCntS"));
        empRecColName.add(BTrek.getRBString("ProdTime"));
        empRecColName.add(BTrek.getRBString("ODBPcsRateS"));
        empRecColName.add(BTrek.getRBString("ODBSAM"));
        empRecColName.add(BTrek.getRBString("EDETimeRate"));
        empRecColName.add(BTrek.getRBString("PDBSklRateS"));
        empRecColName.add(BTrek.getRBString("ProdUnitHr"));
        empRecColName.add(BTrek.getRBString("OEFAvgEff"));
        empRecColName.add(BTrek.getRBString("ProdWage"));

        initPreparedStatement();

        //create an editor for the CurProdEdit
        empEditor = new CurEmpDataEditor();

        CurProdPanel = this;

        createContent();
        createDailyBonusPane();
        viewProdEditAction(prodID); // to show the colname and empty record
    }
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
    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psEmpListQuery = BTrek.getMasterDB().getPreStat(empListQuery);
	    psEmpSkillQuery = BTrek.getMasterDB().getPreStat(empSkillQuery);
            psEmpWkDataQuery = BTrek.getDB().getPreStat(empWkDataQuery);
            psDelEWL = BTrek.getDB().getPreStat(delEWL);
        //    psDelPREV_EWL = BTrek.getDB().getPreStat(delPREV_EWL);
            psChangeBonusQuery = BTrek.getDB().getPreStat(changeBonusQuery);
            psm_production = BTrek.getMasterDB().getPreStat(m_production);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createDailyBonusPane(){
        dailyBonusPane = new JFrame(BTrek.getRBString("EDEChgBonusTitle"));
        try {
            dailyBonusPane.setIconImage(ImageIO.read(dailyBonusPane.getClass().getResource("/com/smartmrt/smartMRT.png")));
        } catch (IOException ex) {
            Logger.getLogger(CurProdEdit.class.getName()).log(Level.SEVERE, null, ex);
        }

        dailyBonusChangeTxt = SMCUtility.createFloatTextField();

        dailyBonusUpdateButton = new JButton(BTrek.getRBString("UpdButton"));
        dailyBonusCancelButton = new JButton(BTrek.getRBString("CancelButton"));
        dailyBonusUpdateButton.addActionListener(this);
        dailyBonusCancelButton.addActionListener(this);

        FormLayout layout = new FormLayout("R:P, 4dlu, 70dlu",
                                           "P,10dlu, P");

        PanelBuilder builder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();

        builder.setDefaultDialogBorder();
        builder.addLabel(BTrek.getRBString("PDBDayBonus"), cc.xy (1, 1));
        builder.add(dailyBonusChangeTxt, cc.xy (3, 1));

        builder.add(ButtonBarFactory.buildRightAlignedBar(dailyBonusUpdateButton,dailyBonusCancelButton),
                    cc.xywh(1,3,3,1));

        dailyBonusPane.getContentPane().add(builder.getPanel());

        dailyBonusPane.pack();
        int frameWidth = dailyBonusPane.getWidth();
        int frameHeight = dailyBonusPane.getHeight();

        // center the dailyBonusPane
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        dailyBonusPane.setBounds(startX, startY,
                                 frameWidth,
                                 frameHeight);
    }

    private void createContent(){
        framePane = new JPanel(new BorderLayout(4,4));
        //arrange the panel accordingly
        framePane.add(createCalendarPanel(), BorderLayout.WEST);
        framePane.add(createProdContent(), BorderLayout.CENTER);
        ProdEditPanel.add(framePane, BorderLayout.CENTER);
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
        chosenDateTxt = new JTextField();
        chosenDateTxt.setHorizontalAlignment(JTextField.CENTER);
        chosenDateTxt.setEditable(false);
        chosenEmpTxt = new JTextField();
        chosenEmpTxt.setHorizontalAlignment(JTextField.CENTER);
        chosenEmpTxt.setEditable(false);
        dateChooserCal = new CurProdEditDateChooser(chosenDateTxt, shiftCB);
        //set default selected shift
        todayButton = new JButton(BTrek.getRBString("TodayButton"));
        clearButton = new JButton(BTrek.getRBString("ClearButton"));
        viewProdEditButton = new JButton("<HTML><STRONG>"+BTrek.getRBString("ViewButton")+"</STRONG></HTML>");
        hideButton = new JButton(BTrek.getRBString("HideCalButton"));
        todayButton.addActionListener(this);
        clearButton.addActionListener(this);
        viewProdEditButton.addActionListener(this);
        hideButton.addActionListener(this);


        FormLayout layout = new FormLayout(
                                "3dlu:G, F:5dlu, R:40dlu, 2dlu, 50dlu, 3dlu:G",          //all colummns
                                "P, 2dlu, 0dlu, 0dlu, P, 3dlu, P, 2dlu, P, 2dlu, P");  //4 rows
                                //"P, 2dlu, P, 2dlu, P, 3dlu, P, 2dlu, P, 2dlu, P");  //4 rows

        PanelBuilder formBuilder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();

        formBuilder.addLabel(BTrek.getRBString("WSShift"), cc.xy(3, 1));
        formBuilder.add(shiftCB, cc.xy(5, 1));
        formBuilder.add(clearButton, cc.xywh(2, 5, 2, 1));
        formBuilder.add(viewProdEditButton, cc.xy(5, 5));
        formBuilder.addLabel(BTrek.getRBString("Date"), cc.xy(3, 7));
        formBuilder.addLabel(BTrek.getRBString("ELEmpID"), cc.xy(3, 9));
        formBuilder.add(chosenDateTxt, cc.xy(5, 7));
        formBuilder.add(chosenEmpTxt, cc.xy(5, 9));
        formBuilder.addSeparator(BTrek.getRBString("EDEEmpList"), cc.xywh(2, 11, 4, 1));
        // -------------- create selection Table --------------

        selEmpTable = new JTable();
        selEmpTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        selEmpTable.getSelectionModel().addListSelectionListener(this);
        selEmpTable.addMouseListener(this);

        JScrollPane selEmpSclPane = new JScrollPane(selEmpTable);
        selEmpSclPane.setPreferredSize(new Dimension(50, 50));
        selEmpSclPane.setMinimumSize(new Dimension(50, 50));
        selEmpSclPane.setBorder(BorderFactory.createMatteBorder(1,
                                0,
                                0,
                                0,
                                Color.LIGHT_GRAY));
        selEmpSclPane.getViewport().setBackground(Color.WHITE);
        JPanel formCenterPane = new JPanel(new BorderLayout());
        formCenterPane.add(formBuilder.getPanel(), BorderLayout.NORTH);
        formCenterPane.add(selEmpSclPane, BorderLayout.CENTER);
        // -------------- create button pane -------------------------
        JPanel bottomButtonPane = ButtonBarFactory.buildRightAlignedBar(hideButton);
        bottomButtonPane.setBorder(new CompoundBorder(BorderFactory.createMatteBorder(1,
                                   0,
                                   0,
                                   0,
                                   Color.LIGHT_GRAY),
                                   BorderFactory.createEmptyBorder(5,15,6,15)));
        // ----------------  put everything together --------------------------
        calendarSIF = new SimpleInternalFrame(BTrek.getRBString("PTSelProdDateTitle"));

        JPanel SIFContent = new JPanel();

        // ---- user of BorderLayout
        SIFContent.setLayout(new BorderLayout());
        SIFContent.add(dateChooserCal, BorderLayout.NORTH);
        SIFContent.add(formCenterPane, BorderLayout.CENTER);
        SIFContent.add(bottomButtonPane, BorderLayout.SOUTH);

        calendarSIF.add(SIFContent, BorderLayout.CENTER);
        return calendarSIF;
    }

    private void displayEmployeeList(){
        try {
            selEmpRowData = BTrek.getMasterDB().preQueryToVector(psEmpListQuery);
            if(selEmpRowData == null){
                selEmpRowData = new Vector();
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, "CurProdEdit: displayEmployeeList()\n"+ex2, BTrek.getRBString("Message"), 1);
        }

        MyTableModel newTableModel = new MyTableModel(selEmpRowData, selEmpColName);
        TableSorter sorter = new TableSorter(newTableModel);
        selEmpTable.setModel(sorter);
        sorter.addMouseListenerToHeaderInTable(selEmpTable);
        selEmpTable.getTableHeader().setReorderingAllowed(false);

        int [] widthSize = {30, 60};
        for(int i=0; i < widthSize.length; i++){
            //adjust the column width
            TableColumn column = null;
            column = selEmpTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    // -------------------------------- production code ----------------------------------
    private SimpleInternalFrame createProdContent(){
        //CurProdFrame = new SimpleInternalFrame(BTrek.getRBString("EDECurProdRec"));
        CurProdFrame = new SimpleInternalFrame("View/Edit Production Record"); //Fiza 240222
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("EDEClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        JToolBar CurProdToolbar = new ExtToolBar("CurProdToolBar");
        CurProdToolbar.add(exitIconButton);
        CurProdFrame.setToolBar(CurProdToolbar);
        CurProdFrame.setContent(createThruPutPane());
        CurProdPanel.add(CurProdFrame, BorderLayout.CENTER);
        return CurProdFrame;
    }

    private JPanel createThruPutPane(){
        // --------- building EmpInfo display ---------------
        EmpIDTxt = new JTextField();
        EmpIDTxt.setEditable(false);

        EmpNameTxt = new JTextField();
        EmpNameTxt.setEditable(false);

        dateTxt = new JTextField();
        dateTxt.setEditable(false);
        dateTxt.setHorizontalAlignment(JTextField.CENTER);

        skillLevelTxt = new JTextField();
        skillLevelTxt.setEditable(false);

        shiftTxt = new JTextField();
        shiftTxt.setEditable(false);
        FormLayout EmpInfoLayout = new FormLayout("5dlu, R:60dlu, 2dlu, 60dlu, 2dlu, 100dlu, 5dlu, "+
                                   "R:P, 2dlu, 30dlu, 5dlu, "+
                                   "R:P, 2dlu, 60dlu, 5dlu, "+
                                   "R:P, 2dlu, 30dlu, 5dlu",
                                   "3dlu:G, P, 3dlu:G");
        PanelBuilder EmpInfoBuilder = new PanelBuilder(EmpInfoLayout);
        CellConstraints cc = new CellConstraints();
        EmpInfoBuilder.addLabel(BTrek.getRBString("ELEmpIDNName"), cc.xy(2,2));
        EmpInfoBuilder.add(EmpIDTxt, cc.xy(4,2));
        EmpInfoBuilder.add(EmpNameTxt, cc.xy(6,2));

        EmpInfoBuilder.addLabel(BTrek.getRBString("EDBSkillLvl"), cc.xy(8,2));
        EmpInfoBuilder.add(skillLevelTxt, cc.xy(10,2));
        EmpInfoBuilder.addLabel(BTrek.getRBString("Date"), cc.xy(12,2));
        EmpInfoBuilder.add(dateTxt, cc.xy(14,2));
        EmpInfoBuilder.addLabel(BTrek.getRBString("WSShift"), cc.xy(16,2));
        EmpInfoBuilder.add(shiftTxt, cc.xy(18,2));

        // ----------------- create the total performance summary panel ----------

        NumberFormat digitFormat = NumberFormat.getNumberInstance();
        digitFormat.setMaximumFractionDigits(3);
        digitFormat.setMinimumFractionDigits(3);

        normTotalAmtTxt = new JTextField();
        OTTotalAmtTxt = new JTextField();
        normTotalTimeTxt = new JTextField();
        OTTotalTimeTxt = new JTextField();
        normTotalWageTxt = new JTextField();
        OTTotalWageTxt = new JTextField();
        GrandTotalWageTxt = new JTextField();
        dailyBonusTotalTxt = new JTextField();

        normTotalAmtTxt.setEditable(false);
        OTTotalAmtTxt.setEditable(false);
        normTotalTimeTxt.setEditable(false);
        OTTotalTimeTxt.setEditable(false);
        normTotalWageTxt.setEditable(false);
        OTTotalWageTxt.setEditable(false);
        GrandTotalWageTxt.setEditable(false);
        dailyBonusTotalTxt.setEditable(false);

        normTotalAmtTxt.setHorizontalAlignment(JTextField.RIGHT);
        OTTotalAmtTxt.setHorizontalAlignment(JTextField.RIGHT);
        normTotalTimeTxt.setHorizontalAlignment(JTextField.RIGHT);
        OTTotalTimeTxt.setHorizontalAlignment(JTextField.RIGHT);
        normTotalWageTxt.setHorizontalAlignment(JTextField.RIGHT);
        OTTotalWageTxt.setHorizontalAlignment(JTextField.RIGHT);
        GrandTotalWageTxt.setHorizontalAlignment(JTextField.RIGHT);
        dailyBonusTotalTxt.setHorizontalAlignment(JTextField.RIGHT);

        GrandTotalWageTxt.setFont(GrandTotalWageTxt.getFont().deriveFont(Font.BOLD));

        changeDailyBonusButton = new JButton(BTrek.getRBString("EditBonusButton"));
        changeDailyBonusButton.addActionListener(this);

        FormLayout perfForm = new FormLayout("5dlu, R:65dlu, 2dlu, 60dlu, 5dlu, "+
                                             "60dlu, 2dlu, P, 5dlu, 60dlu, 5dlu, 60dlu, 5dlu, 70dlu",
                                             "3dlu, P, 0dlu, P, 1dlu, P, 3dlu"
                                            );
        PanelBuilder perfBuilder = new PanelBuilder(perfForm);
        perfBuilder.addLabel(BTrek.getRBString("WSNormT")+":", cc.xy(2,4));
        perfBuilder.addLabel(BTrek.getRBString("WSOverT")+":", cc.xy(2,6));

        perfBuilder.addLabel(BTrek.getRBString("ProdTotalProdL"), cc.xy(4,2));
        perfBuilder.add(normTotalAmtTxt, cc.xy(4,4));
        perfBuilder.add(OTTotalAmtTxt, cc.xy(4,6));

        perfBuilder.addLabel(BTrek.getRBString("ProdTotalTimeL"), cc.xy(6,2));
        perfBuilder.add(normTotalTimeTxt, cc.xy(6,4));
        perfBuilder.add(OTTotalTimeTxt, cc.xy(6,6));
        perfBuilder.addLabel(BTrek.getRBString("TimeMin"), cc.xy(8,4));
        perfBuilder.addLabel(BTrek.getRBString("TimeMin"), cc.xy(8,6));

        perfBuilder.addLabel(BTrek.getRBString("ProdTotalWageL"), cc.xy(10,2));
        perfBuilder.add(normTotalWageTxt, cc.xy(10,4));
        perfBuilder.add(OTTotalWageTxt, cc.xy(10,6));

        perfBuilder.addLabel(BTrek.getRBString("PDBDayBonus"), cc.xy(12,2));
        perfBuilder.add(dailyBonusTotalTxt, cc.xy(12,4));
        perfBuilder.add(changeDailyBonusButton, cc.xy(12,6));

        perfBuilder.addLabel("<HTML><STRONG>"+BTrek.getRBString("ProdFinalWageL")+"</STRONG></HTML>", cc.xy(14,2));
        perfBuilder.add(GrandTotalWageTxt, cc.xy(14,4));
        perfBuilder.getPanel().setBackground(new Color(240,200,200));
        perfBuilder.getPanel().setBorder(new MatteBorder(1,0,0,0,
                                         Color.LIGHT_GRAY));

        // --------- building Material part table ---------------

        empRecTable = new JTable();
        empRecTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        empRecTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        empRecTable.getSelectionModel().addListSelectionListener(this);
        empRecTable.addMouseListener(this);

        empRecTableSclPane = new JScrollPane(empRecTable);
        empRecTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        empRecTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        empRecTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                     Color.LIGHT_GRAY));
        empRecTableSclPane.getViewport().setBackground(Color.WHITE);

        // ----------------- note Bar -----------------------------

        viewCalendarButton = new JButton(BTrek.getRBString("ViewCalButton"));
        viewCalendarButton.setEnabled(false);
        viewCalendarButton.addActionListener(this);

        editButton = new JButton(BTrek.getRBString("EDEEditRecButton"));
        editButton.setEnabled(false);
        editButton.addActionListener(this);

        addButton = new JButton(BTrek.getRBString("EDENewRecButton"));
        addButton.setEnabled(false);
        addButton.addActionListener(this);

        delButton = new JButton(BTrek.getRBString("EDEDelRecButton"));
        delButton.setEnabled(false);
        delButton.addActionListener(this);

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(viewCalendarButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(addButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(delButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(editButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(closeButton);
        buttonBuilder.getPanel().setBorder(BorderFactory.createEmptyBorder(5,15,6,15));

        // ---------- assemble all component ----------------
        FormLayout EmpProdLayout = new FormLayout("F:P:G,P",
                                   "P,P,F:P:G,P");
        PanelBuilder EmpProdBuilder = new PanelBuilder(EmpProdLayout);
        EmpProdBuilder.add(EmpInfoBuilder.getPanel(), cc.xy(1,1));
        EmpProdBuilder.add(perfBuilder.getPanel(), cc.xy(1,2));
        EmpProdBuilder.add(empRecTableSclPane, cc.xywh(1,3,2,1));
        EmpProdBuilder.add(buttonBuilder.getPanel(), cc.xywh(1,4,2,1));

        return EmpProdBuilder.getPanel();
    }
    // find the record store under the selected date
    public void viewProdEditAction(String prodid_value){
        java.util.Date dateValue = dateChooserCal.getDate();
        String dateStrValue = chosenDateTxt.getText();
        String empIDValue = chosenEmpTxt.getText();
        String empNameValue;
        String empSkillValue;
        String shiftValue = shiftCB.getSelectedItem().toString();
        Vector productionVec = new Vector();
        prodID = prodid_value;
        try{
            if ( (dateValue != null) &&
                    (!empIDValue.equals("")) ){
                // if there are entries in the date and empID, find the selected info
                int selIndex = selEmpTable.getSelectedRow();
                empNameValue = selEmpTable.getValueAt(selIndex,1).toString();

		psEmpSkillQuery.setString(1, selEmpTable.getValueAt(selIndex,0).toString()); //0=EmpID
		Vector skillVec = BTrek.getMasterDB().preQueryToVector(psEmpSkillQuery);                
                                
                empSkillValue = skillVec.elementAt(0).toString();

                //clear the hour and minute and second values
                GregorianCalendar newDate = new GregorianCalendar();

                newDate.setTime(dateValue);

                newDate.set(Calendar.HOUR_OF_DAY, 0);
                newDate.set(Calendar.MINUTE, 0);
                newDate.set(Calendar.SECOND, 0);
                newDate.set(Calendar.MILLISECOND, 0);

                java.sql.Date sqlStartDate = new java.sql.Date(newDate.getTimeInMillis());
                newDate.add(Calendar.DAY_OF_MONTH, 1);
                java.sql.Date sqlEndDate = new java.sql.Date(newDate.getTimeInMillis());

                psEmpWkDataQuery.setDate(1, sqlStartDate);
                psEmpWkDataQuery.setDate(2, sqlEndDate);
                psEmpWkDataQuery.setString(3, BTrek.getProductionLine());
                psEmpWkDataQuery.setString(4, empIDValue);
                //to include the overtime shift (ie 100 is over time for shift 1)
               
                if(shiftValue.equals(BTrek.getRBString("AllShift"))){
                    shiftValue = "%";
                }
                 String shiftWildCard = shiftValue ;
                psEmpWkDataQuery.setString(5, shiftWildCard+"%");
                empRecRowData = BTrek.getDB().preQueryToVector(psEmpWkDataQuery);

 //for(int k=0;k<empRecRowData.size();k++){
//DebugLog("CurEmpDataEditor.java(viewProdEditAction()), empRecRowData.elementAt("+ k +").toString() - " + empRecRowData.elementAt(k).toString() + ", 1\n");
//}

                for(int ii=0;ii<empRecRowData.size();ii++){
                    Vector Vec_prod = (Vector)empRecRowData.elementAt(ii);
                    String mono="",dsncode="",dsncolor="",dsnsize="", dsnid="";
                     try {
                        psm_production.setString(1, Vec_prod.elementAt(2).toString());
                        ResultSet rs_production = psm_production.executeQuery();
                        while(rs_production.next()){
                                mono= rs_production.getString("MONo");
                                dsncode = rs_production.getString("DesignCode");
                                dsncolor= rs_production.getString("DesignColor");
                                dsnsize = rs_production.getString("DesignSize");
                                dsnid = rs_production.getString("DESIGNID"); //Fiza 280222
                            }rs_production.close();
                            } catch (SQLException ex) {
                                Logger.getLogger(CurProdEdit.class.getName()).log(Level.SEVERE, null, ex);
                        }
                        Vec_prod.setElementAt(mono, 2);
                        Vec_prod.setElementAt(dsncode, 3);
                        Vec_prod.setElementAt(dsncolor,4);
                        Vec_prod.setElementAt(dsnsize, 5);
                        //Vec_prod.setElementAt(dsnid, 6); //Fiza 280222
                        Vec_prod.insertElementAt(dsnid, 6);
                        productionVec.add(Vec_prod);
                }
            }
            else{
                // leave an empty record
                empIDValue = "";
                empNameValue = "";
                empSkillValue = "";
                shiftValue = "";
                dateStrValue = "";
                empRecRowData = new Vector();
                productionVec = new Vector();
            }

            EmpIDTxt.setText(empIDValue);
            EmpNameTxt.setText(empNameValue);
            skillLevelTxt.setText(empSkillValue);
            dateTxt.setText(dateStrValue);
            shiftTxt.setText(shiftCB.getSelectedItem().toString());

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"CurProdEdit:  viewProdEditAction()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
        //reorganized and calculate the retrive database before displaying it.
        empRecRowData = parseRowInput_Cur(productionVec);

//for(int k=0;k<empRecRowData.size();k++)
       // {
      //  DebugLog("CurEmpDataEditor.java(viewProdEditAction()), empRecRowData.elementAt("+ k +").toString() - " + empRecRowData.elementAt(k).toString() + ", 1\n");
       // }

        //calc total wage and display
        calcNDisplayTotal();
        Vector covertVec = new Vector();
        //after parsing there will be 2 hidden column after skillRate: dailyBonus, EmpWkLog and WkDate
        for(int k=0;k<empRecRowData.size();k++)
        {   
            Vector dataRow = (Vector)empRecRowData.elementAt(k);
            String dsnID = dataRow.elementAt(6).toString(); //Fiza 280222
            String PCRateString = dataRow.elementAt(12).toString(); //In table list of chosen emp - production details for each employee //Fiza 280822 - ori 11
            String SAMString = dataRow.elementAt(13).toString(); //Fiza 280822 - ori 12
            String TimeRateString = dataRow.elementAt(14).toString(); //Fiza 280822 - ori 13
            String SkillRateString = dataRow.elementAt(15).toString(); //Fiza 280822 - ori 14
            PCRateString = BTrek.getDecimalConvert().PieceRateDecimal(PCRateString);
            SAMString = BTrek.getDecimalConvert().SAMDecimal(SAMString);
            TimeRateString = BTrek.getDecimalConvert().PayRateDecimal(TimeRateString);
            SkillRateString = BTrek.getDecimalConvert().PayRateDecimal(SkillRateString);
            dataRow.setElementAt(dsnID, 6); //Fiza 280222
            dataRow.setElementAt(PCRateString,12);//Fiza 280822 - ori 11
            dataRow.setElementAt(SAMString,13);//Fiza 280822 - ori 12
            dataRow.setElementAt(TimeRateString,14);//Fiza 280822 - ori 13
            dataRow.setElementAt(SkillRateString,15);//Fiza 280822 - ori 14
            covertVec.add(dataRow);
        }
        
        empRecRowData.clear();
        for(int m=0; m < covertVec.size(); m++){
             try {
                 Vector getdata=new Vector();
                 psbkProd.setString(1, ((Vector)covertVec.elementAt(m)).elementAt(6).toString());//Fiza 280822 - ori 6
                 Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                 Vector curRow = (Vector)covertVec.elementAt(m);
                 for(int i=0; i < 6 ; i++ )//Fiza 280822 - ori i<6
                     getdata.add(curRow.elementAt(i));
                 if(bkprod.size()>0){
                     getdata.add(((Vector)bkprod.elementAt(0)).elementAt(0).toString());//6
                     getdata.add(((Vector)bkprod.elementAt(0)).elementAt(1).toString());
                     getdata.add(((Vector)bkprod.elementAt(0)).elementAt(2).toString());
                 }else{
                     getdata.add(curRow.elementAt(6));//6
                     getdata.add("");
                     getdata.add("");
                 }
                 for(int j=7; j < curRow.size() ; j++ )
                     getdata.add(curRow.elementAt(j));
                 empRecRowData.add(getdata);
             } catch (SQLException ex) {
                 Logger.getLogger(ProdEdit.class.getName()).log(Level.SEVERE, null, ex);
             }
        }

//for(int k=0;k<empRecRowData.size();k++)
        //{
      //  DebugLog("CurEmpDataEditor.java(viewProdEditAction()), empRecRowData.elementAt("+ k +").toString() - " + empRecRowData.elementAt(k).toString() + ", 2\n");
       // }
  
        empRecTable.setModel(new MyTableModel(empRecRowData, empRecColName));
        empRecTable.getTableHeader().setReorderingAllowed(false);
        TableColumnModel tcm = empRecTable.getColumnModel();
        TableColumn tc = tcm.getColumn(12); //Fiza 010322 ori-11
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        tcm = empRecTable.getColumnModel();
        tc = tcm.getColumn(13);//Fiza 010322 ori-12
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);

        tcm = empRecTable.getColumnModel();
        tc = tcm.getColumn(14);//Fiza 010322 ori-13
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);

        tcm = empRecTable.getColumnModel();
        tc = tcm.getColumn(15);//Fiza 010322 ori-14
        colRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);


        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();

        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(0));
        centerColVec.add(new Integer(2));
        centerColVec.add(new Integer(5));
        centerColVec.add(new Integer(6));
        centerColVec.add(new Integer(7));

        Vector designHighLightRowVec = new Vector();

        String detectdec = "1.123456789";
        String decafter1 = BTrek.getDecimalConvert().MoneyDecimal(detectdec);
        String decafter2 = BTrek.getDecimalConvert().PayRateDecimal(detectdec);
        //System.out.println("Length = "+ decafter1.length());

        int MoneyTimeLength = decafter1.length() - 2;	//( time(min), timerate, skillrate, wage))
        int prodrateLength = decafter2.length() - 2;	//unit/hr, eff,

        empRecTable.setDefaultRenderer(String.class,
                                       new ProdEditCellRenderer(altPosVec, centerColVec,
                                                                empRecTable, false,
                                                                designHighLightRowVec, MoneyTimeLength, prodrateLength));
        empRecTable.setDefaultRenderer(Integer.class,
                                       new ProdEditCellRenderer(altPosVec, centerColVec,
                                                                empRecTable, false,
                                                                designHighLightRowVec, MoneyTimeLength, prodrateLength));
        empRecTable.setDefaultRenderer(Float.class,
                                       new ProdEditCellRenderer(altPosVec, centerColVec,
                                                                empRecTable, false,
                                                                designHighLightRowVec, MoneyTimeLength, prodrateLength));
        empRecTable.setDefaultRenderer(Color.class,
                                       new ProdEditCellRenderer(altPosVec, centerColVec,
                                                                empRecTable, false,
                                                                designHighLightRowVec, MoneyTimeLength, prodrateLength));
        empRecTable.setDefaultRenderer(Boolean.class,
                                       new ProdEditCellRenderer(altPosVec, centerColVec,
                                                                empRecTable, false,
                                                                designHighLightRowVec, MoneyTimeLength, prodrateLength));
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {33,30,27,74,74,74,69,69,69,69,60,60,60,55,55,60,60,60,60,65,65};
        for(int i=0; i < widthSize.length; i++){
            column = empRecTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    // recalculate and rearrange the data
    public Vector parseRowInput_Cur (Vector empData){
        try{
            float dailyBonus = 0;
            for(int i=0; i < empData.size(); i++){
                // **** check if the shift is over time or not, and then remove the appropiate time rate
                Vector curRow = (Vector)empData.elementAt(i);
                int shiftNo = Integer.parseInt(curRow.elementAt(0).toString());
                Boolean OTBoolean = null;
                if(shiftNo >= 100){ //OT
                    OTBoolean = new Boolean(true);
                    //shiftNo = shiftNo/100; //hanafi removed 2/3/2022
                    curRow.setElementAt(new Integer(shiftNo), 0);//0
                    //remove Normal Rate
                    curRow.removeElementAt(13); //Fiza 280822 - ori 12
                }
                else{ // Normal Time
                    OTBoolean = new Boolean(false);
                    //remove OT Rate
                    curRow.removeElementAt(14);//Fiza 280822 - ori 13
                }
                // **** convert wkduration from second to minute
                //float wkTime = Float.parseFloat(curRow.elementAt(9).toString());
                float wkTime = Float.parseFloat(curRow.elementAt(10).toString()); //hanafi
                wkTime = wkTime/(60); //in minutes
                //curRow.setElementAt(new Float(wkTime), 9);
                curRow.setElementAt(new Float(wkTime), 10);//hanafi
                // **** calculate Production Rate (Unit/Hr)
                //float pcsCnt = Float.parseFloat(curRow.elementAt(7).toString());
                float pcsCnt = Float.parseFloat(curRow.elementAt(8).toString());
                float prodRate = (pcsCnt * 60)/wkTime;
                prodRate = (float)(Math.round(prodRate * 10)/10); //round to 1 dec. place
                // **** calculate Avg Eff%
                //float SAMValue = Float.parseFloat(curRow.elementAt(11).toString());
                float SAMValue = Float.parseFloat(curRow.elementAt(12).toString());
                float avgEff = (pcsCnt/wkTime) * SAMValue * 100;
                avgEff = (float)(Math.round(avgEff * 10)/10);  //round to 1 dec. place
                // insert all the new elements
                curRow.insertElementAt(OTBoolean, 1); //insert OT boolean
                //curRow.insertElementAt(new Float(prodRate), 15); //insert Unit/Hr (prodRate)
                curRow.insertElementAt(new Float(prodRate), 16); //insert Unit/Hr (prodRate)                
                //curRow.insertElementAt(new Float(avgEff), 16); //insert Avg Eff %
                curRow.insertElementAt(new Float(avgEff), 17); //insert Avg Eff %
                //curRow.insertElementAt(new Float(0), 17); //insert empty wage
                curRow.insertElementAt(new Float(0), 18); //insert empty wage
                //System.out.println("********* Parsing Emp Work Record **************");
            }
            // ******* calculate the wage according to the wage calc type
            if(BTrek.getWageCalcCode().equals("EXACT")){ //exact wage calculation

                for(int i=0; i < empData.size(); i++){
                    Vector curRow = (Vector)empData.elementAt(i);
                    //float pcsRate = Float.parseFloat(curRow.elementAt(11).toString()); 
                    float pcsRate = Float.parseFloat(curRow.elementAt(12).toString()); //hanafi
                    //float timeRate = Float.parseFloat(curRow.elementAt(13).toString()); 
                    float timeRate = Float.parseFloat(curRow.elementAt(14).toString()); //hanafi
                    //float skillRate = Float.parseFloat(curRow.elementAt(14).toString());
                    float skillRate = Float.parseFloat(curRow.elementAt(15).toString());
                    //float pcsCnt = Float.parseFloat(curRow.elementAt(8).toString());
                    float pcsCnt = Float.parseFloat(curRow.elementAt(9).toString()); //hanafi
                    float wageEarned = pcsCnt * (pcsRate * timeRate * skillRate);
                    //curRow.setElementAt(new Float(wageEarned), 17);
                    curRow.setElementAt(new Float(wageEarned), 18);
                }
            }
            else {

                //calculate the Avg Wage for shift and OverTime
                //accumulate the total workTime for each opcode
                Vector opCodeVec = new Vector();
                boolean notFoundFlag = true;

                for(int i=0; i < empData.size(); i++){
                    Vector curRow = (Vector)empData.elementAt(i);
                    //String curOpCode = curRow.elementAt(7).toString(); //ori 7
String curOpCode = curRow.elementAt(8).toString();
                    //float curPcs = Float.parseFloat(curRow.elementAt(8).toString()); //ori 8
float curPcs = Float.parseFloat(curRow.elementAt(9).toString()); //ori 8
                    //float curTime = Float.parseFloat(curRow.elementAt(10).toString()); //ori 10
float curTime = Float.parseFloat(curRow.elementAt(11).toString()); //ori 10

                    for(int j=0; j < opCodeVec.size(); j++){
                        OpCodeNode opNodeElement = (OpCodeNode)(opCodeVec.elementAt(j));
                        String opCodeName = opNodeElement.getOpCode();
                        if(curOpCode.equals(opCodeName)){  // found the opcode in the list
                            notFoundFlag = false;
                            //add the total pcs and time
                            opNodeElement.add(curPcs, curTime);
                        }
                    }
                    if(notFoundFlag){ //create new entry in the opCodeVec, if not found
                        OpCodeNode newOpCode = new OpCodeNode(curOpCode, curPcs, curTime);
                        opCodeVec.add(newOpCode);
                    }
                    notFoundFlag = true;
                }
                //calculate the avg wage
                for(int i=0; i < empData.size(); i++){
                    Vector curRow = (Vector)empData.elementAt(i);
                    String curOpCode = curRow.elementAt(7).toString();
                    //float pcsRate = Float.parseFloat(curRow.elementAt(11).toString());
                    //float timeRate = Float.parseFloat(curRow.elementAt(13).toString());
                    //float skillRate = Float.parseFloat(curRow.elementAt(14).toString());
                    //float timeTaken = Float.parseFloat(curRow.elementAt(10).toString());
                    float pcsRate = Float.parseFloat(curRow.elementAt(12).toString());
                    float timeRate = Float.parseFloat(curRow.elementAt(14).toString());
                    float skillRate = Float.parseFloat(curRow.elementAt(15).toString());
                    float timeTaken = Float.parseFloat(curRow.elementAt(11).toString());
                    //get the piece count produced according to the average rate per opCode
                    float pcsCnt = 0;
                    for(int j=0; j < opCodeVec.size(); j++){
                        OpCodeNode opNodeElement = (OpCodeNode)(opCodeVec.elementAt(j));
                        String opCodeName = opNodeElement.getOpCode();
                        if(curOpCode.equals(opCodeName)){  // found the opcode in the list
                            pcsCnt = timeTaken * (opNodeElement.getTotalPcs() / opNodeElement.getTotalTime());
                        }
                    }
                    float wageEarned = pcsCnt * (pcsRate * timeRate * skillRate);
                    curRow.setElementAt(new Float(wageEarned), 17);
                }
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, "CurProdEdit: parseRowInput()\n:"+ex2, BTrek.getRBString("Message"), 1);
        }
        return empData;
    }

	// recalculate and rearrange the data
    public Vector parseRowInput (Vector empData,String ProdIDValue){
        try{
            float dailyBonus = 0;
            for(int i=0; i < empData.size(); i++){
                // **** check if the shift is over time or not, and then remove the appropiate time rate
                Vector curRow = (Vector)empData.elementAt(i);
                //String emp_prodution="SELECT P.MONo AS MONO, P.DesignCode AS DSNCODE, "
                //                        + "P.DesignColor AS DSNCOLOR, P.DesignSize AS DSNSIZE "+
                //                           " FROM Production P,Color_DB C "+
                //                           " WHERE P.ProdID =?  AND  P.DesignColor=C.Color ";
                String emp_prodution="SELECT P.MONo AS MONO, P.DesignCode AS DSNCODE, "
                                        + "P.DesignColor AS DSNCOLOR, P.DesignSize AS DSNSIZE, P.DESIGNID AS DESIGNID "+
                                           " FROM Production P,Color_DB C "+
                                           " WHERE P.ProdID =?  AND  P.DesignColor=C.Color "; //fiza 240222
                PreparedStatement psemp_prodution = BTrek.getMasterDB().getPreStat(emp_prodution);
                //String mono="",dsncode="",dsncolor="",dsnsize="";
                String mono="",dsncode="",dsncolor="",dsnsize="", dsnid=""; //Fiza 240222
                psemp_prodution.setString(1, ProdIDValue);
                ResultSet rs_prodid = psemp_prodution.executeQuery();
                while(rs_prodid.next()){
                    mono=rs_prodid.getString("MONO");
                    dsncode=rs_prodid.getString("DSNCODE");
                    dsncolor=rs_prodid.getString("DSNCOLOR");
                    dsnsize=rs_prodid.getString("DSNSIZE");
                    dsnid=rs_prodid.getString("DESIGNID"); //Fiza 240222
                }rs_prodid.close();
                curRow.setElementAt(mono, 2);
                curRow.setElementAt(dsncode, 3);
                curRow.setElementAt(dsncolor, 4);
                curRow.setElementAt(dsnsize, 5);
                int shiftNo = Integer.parseInt(curRow.elementAt(0).toString());
                Boolean OTBoolean = null;
                if(shiftNo >= 100){ //OT
                    OTBoolean = new Boolean(true);
                    shiftNo = shiftNo/100;
                    curRow.setElementAt(new Integer(shiftNo), 0);//0
                    //remove Normal Rate
                    curRow.removeElementAt(12);
                }
                else{ // Normal Time
                    OTBoolean = new Boolean(false);
                    //remove OT Rate
                    curRow.removeElementAt(13);
                }
                // **** convert wkduration from second to minute
                float wkTime = Float.parseFloat(curRow.elementAt(9).toString());
                wkTime = wkTime/(60); //in minutes
                curRow.setElementAt(new Float(wkTime), 9);
                // **** calculate Production Rate (Unit/Hr)
                float pcsCnt = Float.parseFloat(curRow.elementAt(7).toString());
                float prodRate = (pcsCnt * 60)/wkTime;
                prodRate = (float)(Math.round(prodRate * 10)/10); //round to 1 dec. place
                // **** calculate Avg Eff%
                float SAMValue = Float.parseFloat(curRow.elementAt(11).toString());
                float avgEff = (pcsCnt/wkTime) * SAMValue * 100;
                avgEff = (float)(Math.round(avgEff * 10)/10);  //round to 1 dec. place
                // insert all the new elements
                curRow.insertElementAt(OTBoolean, 1); //insert OT boolean
                curRow.insertElementAt(new Float(prodRate), 15); //insert Unit/Hr (prodRate)
                curRow.insertElementAt(new Float(avgEff), 16); //insert Avg Eff %
                curRow.insertElementAt(new Float(0), 17); //insert empty wage
                //System.out.println("********* Parsing Emp Work Record **************");
            }
            // ******* calculate the wage according to the wage calc type
            if(BTrek.getWageCalcCode().equals("EXACT")){ //exact wage calculation
                for(int i=0; i < empData.size(); i++){
                    Vector curRow = (Vector)empData.elementAt(i);
                    float pcsRate = Float.parseFloat(curRow.elementAt(11).toString());
                    float timeRate = Float.parseFloat(curRow.elementAt(13).toString());
                    float skillRate = Float.parseFloat(curRow.elementAt(14).toString());
                    float pcsCnt = Float.parseFloat(curRow.elementAt(8).toString());
                    float wageEarned = pcsCnt * (pcsRate * timeRate * skillRate);
                    curRow.setElementAt(new Float(wageEarned), 17);
                }
            }
            else {
                //calculate the Avg Wage for shift and OverTime
                //accumulate the total workTime for each opcode
                Vector opCodeVec = new Vector();
                boolean notFoundFlag = true;
                for(int i=0; i < empData.size(); i++){
                    Vector curRow = (Vector)empData.elementAt(i);
                    String curOpCode = curRow.elementAt(7).toString();
                    float curPcs = Float.parseFloat(curRow.elementAt(8).toString());
                    float curTime = Float.parseFloat(curRow.elementAt(10).toString());
                    for(int j=0; j < opCodeVec.size(); j++){
                        OpCodeNode opNodeElement = (OpCodeNode)(opCodeVec.elementAt(j));
                        String opCodeName = opNodeElement.getOpCode();
                        if(curOpCode.equals(opCodeName)){  // found the opcode in the list
                            notFoundFlag = false;
                            //add the total pcs and time
                            opNodeElement.add(curPcs, curTime);
                        }
                    }
                    if(notFoundFlag){ //create new entry in the opCodeVec, if not found
                        OpCodeNode newOpCode = new OpCodeNode(curOpCode, curPcs, curTime);
                        opCodeVec.add(newOpCode);
                    }
                    notFoundFlag = true;
                }
                //calculate the avg wage
                for(int i=0; i < empData.size(); i++){
                    Vector curRow = (Vector)empData.elementAt(i);
                    String curOpCode = curRow.elementAt(7).toString();
                    float pcsRate = Float.parseFloat(curRow.elementAt(11).toString());
                    float timeRate = Float.parseFloat(curRow.elementAt(13).toString());
                    float skillRate = Float.parseFloat(curRow.elementAt(14).toString());
                    float timeTaken = Float.parseFloat(curRow.elementAt(10).toString());
                    //get the piece count produced according to the average rate per opCode
                    float pcsCnt = 0;
                    for(int j=0; j < opCodeVec.size(); j++){
                        OpCodeNode opNodeElement = (OpCodeNode)(opCodeVec.elementAt(j));
                        String opCodeName = opNodeElement.getOpCode();
                        if(curOpCode.equals(opCodeName)){  // found the opcode in the list
                            pcsCnt = timeTaken * (opNodeElement.getTotalPcs() / opNodeElement.getTotalTime());
                        }
                    }
                    float wageEarned = pcsCnt * (pcsRate * timeRate * skillRate);
                    curRow.setElementAt(new Float(wageEarned), 17);
                }
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, "CurProdEdit: parseRowInput()\n:"+ex2, BTrek.getRBString("Message"), 1);
        }
        return empData;
    }

    private void calcNDisplayTotal(){
        try {
            float dailyBonus = 0;
            int normAmt = 0;
            int OTAmt = 0;
            float normTime = 0;
            float OTTime = 0;
            float normWage = 0;
            float OTWage = 0;

            for(int i=0; i < empRecRowData.size(); i++){
                Vector curRow = (Vector)empRecRowData.elementAt(i);
                //find the biggest daily bonus (actually they will be the same)
                float curDailyBonus  = Float.parseFloat(curRow.elementAt(19).toString());
                if(curDailyBonus > dailyBonus){
                    dailyBonus = curDailyBonus;
                }
                //check if normal shift time or OT
                boolean OTFlag = ((Boolean)curRow.elementAt(1)).booleanValue();
                if(OTFlag){
                    OTAmt += Integer.parseInt(curRow.elementAt(9).toString());
                    OTTime += Float.parseFloat(curRow.elementAt(11).toString());  //Fiza 010322 ori-10
                    OTWage += Float.parseFloat(curRow.elementAt(18).toString()); //Fiza 010322 ori-17
                }
                else{
                    normAmt += Integer.parseInt(curRow.elementAt(9).toString());
                    normTime += Float.parseFloat(curRow.elementAt(11).toString()); //Fiza 010322 ori-10
                    normWage += Float.parseFloat(curRow.elementAt(18).toString());//Fiza 010322 ori-17
                }
            }
            float totalWage = normWage + OTWage + dailyBonus;

            normTotalAmtTxt.setText(String.valueOf(normAmt));
            OTTotalAmtTxt.setText(String.valueOf(OTAmt));


            normTotalTimeTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(normTime) );
            OTTotalTimeTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(OTTime) );

            normTotalWageTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(normWage) );
            OTTotalWageTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(OTWage) );
            dailyBonusTotalTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(dailyBonus) );
            GrandTotalWageTxt.setText( BTrek.getDecimalConvert().MoneyDecimal(totalWage) );

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, "CurProdEdit: parseRowInput()\n:"+ex, BTrek.getRBString("Message"), 1);
        }
    }

    /********************************************
     * ActionListenter
     *
     ********************************************/

    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if( (source == exitIconButton) || (source == closeButton) ){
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
        }
        else if(source == clearButton){
            selEmpTable.clearSelection();
            dateChooserCal.clearAllSelection();
            chosenEmpTxt.setText("");
        }
        else if(source == shiftCB){
            lastChosenCBIndex = shiftCB.getSelectedIndex();
            dateChooserCal.refreshDataNUpdCalView();
        }
        else if(source == viewProdEditButton){
            //refresh the previous production
            viewProdEditAction(prodID);
            //turn on addButton if there is empID selection, else turn it off
            if(EmpIDTxt.getText().equals("")){
                addButton.setEnabled(false);
            }
            else{
                addButton.setEnabled(true);
            }
        }
        else if(source == editButton){
            if( (EmpIDTxt.getText().equals("")) &&
                    (empRecTable.getSelectedRow() >= 0) ){
                JOptionPane.showMessageDialog(null, BTrek.getRBString("EDEErrSelEditMsg"), BTrek.getRBString("Message"), 1);
            }
            else{
                int selRow = empRecTable.getSelectedRow();
                Vector selRowVec = (Vector)empRecRowData.elementAt(selRow);
                empEditor.setEditData(EmpIDTxt.getText(), EmpNameTxt.getText(),
                                      skillLevelTxt.getText(), dateTxt.getText(),
                                      dateChooserCal.getDate(),
                                      selRowVec.elementAt(0).toString(), selRowVec);
            }
        }
        else if(source == addButton){
            if(EmpIDTxt.getText().equals("")){
                JOptionPane.showMessageDialog(null, BTrek.getRBString("EDEErrSelNewMsg"), BTrek.getRBString("Message"), 1);
            }
             if((shiftTxt.getText()).equals(BTrek.getRBString("AllShift"))){
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("EDEselShiftAll"), BTrek.getRBString("Message"), 1);
                }
            else{
                empEditor.setNewData(EmpIDTxt.getText(), EmpNameTxt.getText(),
                                     skillLevelTxt.getText(), dateTxt.getText(),
                                     dateChooserCal.getDate(),
                                     shiftTxt.getText());
             }
        }
        else if(source == delButton){
            String confirmTxt = BTrek.getRBString("EDEDelCfmMsg");
            String confirmTitle = BTrek.getRBString("DelConfirmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;
            int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                                optionType, msgType);
            if(selectedValue == 0){
                try{
                    int selRow = empRecTable.getSelectedRow();
                    if(selRow >= 0){
                        Vector selRowVec = (Vector)empRecRowData.elementAt(selRow);
                        String combinesize="";
                       if(selRowVec.elementAt(7).toString().equals("")&&selRowVec.elementAt(8).toString().equals(""))
                           combinesize=selRowVec.elementAt(6).toString();
                       else
                           combinesize=selRowVec.elementAt(7).toString()+selRowVec.elementAt(8).toString()+selRowVec.elementAt(6).toString()+selRowVec.elementAt(4).toString()+selRowVec.elementAt(9).toString();
                       String prodId=selRowVec.elementAt(3).toString()+selRowVec.elementAt(5).toString()+combinesize;

                       // String prodId=selRowVec.elementAt(3).toString()+selRowVec.elementAt(5).toString()+selRowVec.elementAt(6).toString();
                        
                    //    int empWkLogIDValue = Integer.parseInt(selRowVec.elementAt(selRowVec.size()-2).toString());
                       // psDelEWL.setInt(1, empWkLogIDValue);
                      //  psDelPREV_EWL.setInt(1, empWkLogIDValue); 
                        
                        
                       // selRowVec.elementAt(0).toString()//shift
                       
                         int in_shift = Integer.parseInt(selRowVec.elementAt(0).toString());
                         if(selRowVec.elementAt(1).toString()=="true")

                           // in_shift =  Integer.parseInt(selRowVec.elementAt(0).toString())*100;
in_shift =  Integer.parseInt(selRowVec.elementAt(0).toString()); // hanafi 02/03/2022 remove *100
                                               
                         psDelEWL.setString(1, selRowVec.elementAt(10).toString()); //opcode
                         psDelEWL.setString(2, prodId); //prodid
                         psDelEWL.setString(3, EmpIDTxt.getText()); //empid
                         psDelEWL.setString(4, String.valueOf(in_shift));//selRowVec.elementAt(0).toString()); //shift
                        
                        //psWkTimeQuery.setString(2, selRowVec.elementAt(3).toString()); //mono
                        //psWkTimeQuery.setString(3, selRowVec.elementAt(5).toString()); //color
                        //psWkTimeQuery.setString(4, selRowVec.elementAt(6).toString()); //size
                        
                        BTrek.getDB().preQueryToUpdateDB(psDelEWL);
                       // BTrek.getDB().preQueryToUpdateDB(psDelPREV_EWL);                        
                        //refresh the production record after update it
                        viewProdEditAction(prodID);
                        dateChooserCal.refreshDataNUpdCalView();
                        //refresh the previous production
			EWLUTIL.updCurEWL();
                       	//export the file again once it has modified
                       	java.sql.Timestamp selDate = (java.sql.Timestamp)(selRowVec.elementAt(selRowVec.size()-1));
                    }

                } catch (SQLException sqle) {
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                } catch (Exception ex2){
                    JOptionPane.showMessageDialog(null, "CurProdEdit: delButton()\n"+ex2, BTrek.getRBString("Message"), 1);
                }
            }
        }
        else if(source == changeDailyBonusButton){
            dailyBonusChangeTxt.setText(dailyBonusTotalTxt.getText());
            dailyBonusPane.setVisible(true);
        }
        else if(source == dailyBonusUpdateButton){
            //change the dailyBonus
            String confirmTxt = BTrek.getRBString("EDEChgCfmMsg")+"\n"+
                                dailyBonusChangeTxt.getText();
            String confirmTitle = BTrek.getRBString("EditConfirmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;

            int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                                optionType, msgType);
            if(selectedValue == 0){
                try{
                    float dailyBonusValue = Float.parseFloat(dailyBonusChangeTxt.getText());
                    psChangeBonusQuery.setFloat(1, dailyBonusValue);

                    for(int i=0; i < empRecTable.getRowCount(); i++){
                        Vector selRowVec = (Vector)empRecRowData.elementAt(i);
                        int empWkLogIDValue = Integer.parseInt(selRowVec.elementAt(selRowVec.size()-2).toString());

                        psChangeBonusQuery.setInt(2, empWkLogIDValue);
                        BTrek.getDB().preQueryToUpdateDB(psChangeBonusQuery);
                    }
                    //refresh the production record after update it
                    viewProdEditAction(prodID);
                    dailyBonusPane.setVisible(false);

                } catch (SQLException sqle) {
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                } catch (Exception ex2){
                    JOptionPane.showMessageDialog(null, "CurProdEdit: delButton()\n"+ex2, BTrek.getRBString("Message"), 1);
                }
            }
        }
        else if(source == dailyBonusCancelButton){
            dailyBonusPane.setVisible(false);
        }
    }

    public void closeFrame(){
        BTrek.removeContent(CurProdPanel);
    }

    /********************************************
     * ListSelectionListenter -- CurProd Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        if(le.getValueIsAdjusting()) {
            return;
        }
        if(lsm.isSelectionEmpty()) {
            if(lsm == selEmpTable.getSelectionModel()){
                chosenEmpTxt.setText("");
            }
            else if(lsm == empRecTable.getSelectionModel()){
                editButton.setEnabled(false);
                delButton.setEnabled(false);
            }
        }
        else {
            if(lsm == selEmpTable.getSelectionModel()){
                int selectedRow = selEmpTable.getSelectedRow();
                chosenEmpTxt.setText(selEmpTable.getValueAt(selectedRow, 0).toString());
            }
            else if(lsm == empRecTable.getSelectionModel()){
                editButton.setEnabled(true);
                delButton.setEnabled(true);
            }
        }
    }
    /********************************************
     * MouseListenter -- CurProd Table
     *
     ********************************************/
    public void mouseClicked(MouseEvent e){
        Object source = e.getSource();
        if(source == empRecTable){
            if (e.getClickCount()==2) {
                editButton.doClick();
            }
        }
        else if(source == selEmpTable){
            if (e.getClickCount()==2){
                if(!(chosenDateTxt.getText().equals(""))){
                    viewProdEditButton.doClick();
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
    /**********************************
      * caret listener
      **********************************/
    public void caretUpdate(CaretEvent e){
        Object source = e.getSource();
        if(source == chosenDateTxt){
            //System.out.println("chosenDateTxt action fire!: "+chosenDateTxt.getText());
            if(!chosenDateTxt.getText().equals("")){
            }
            //check if at least one date is chosen, then turn off the comboBox selection
            if(selEmpTable.getRowCount() >= 1){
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
    private String showDateTime(java.util.Date dateInput){
        GregorianCalendar date = new GregorianCalendar();
        date.setTime(dateInput);
        return (date.get(Calendar.DAY_OF_MONTH)+"/"+
                String.valueOf(date.get(Calendar.MONTH)+1)+"/"+
                date.get(Calendar.YEAR)+" "+
                date.get(Calendar.HOUR_OF_DAY)+":"+
                date.get(Calendar.MINUTE));
    }
    // function to combine VecB to VecA, combine if the same ProdID, else insert if it is new ProdID
    private void combineDataVector(Vector AVec, Vector BVec){
        // combining the values
        int A_Count = 0; //use to keep track of how many VecA row is compared
        int A_Index = 0; //use to keep track of inserting index in VecA
        int B_Index = 0; //use to keep track of the row of VecB is used for comparing
        int AVecSize = 0;
        int BVecSize = 0;

        String AProdID = null;
        String BProdID = null;

        boolean completeFlag = false;

        //run through each Bs
        //reset the index
        A_Count = 0;
        A_Index = 0;
        B_Index = 0;
        completeFlag = false;
        AVecSize = AVec.size();
        BVecSize = BVec.size();

        try{
            //each comparison between AVec and each of the B vector
            if(BVecSize > 0){
                while(!completeFlag){
                    //going thru each BVec row value

                    //if AVec is empty, just insert the BVec row
                    if(AVecSize == 0){
                        AVec.addElement(BVec.elementAt(B_Index).toString());
                        //System.out.println("AVec empty, insert at the BVec at the end:"+
                        //BVec.elementAt(B_Index).toString());
                    }
                    else{
                        boolean downSearchFlag = true;

                        BProdID = BVec.elementAt(B_Index).toString(); //ProdID
                        while(downSearchFlag){

                            if(A_Count >= AVecSize){
                                //if the AVec as reach the end, just insert into the last row
                                AVec.addElement(BProdID); //insert new row
                                //System.out.println("end of AVec, insert at the end:"+BProdID);

                                downSearchFlag = false; //stop downSearchLoop
                            }
                            else{
                                //haven't reach the end of the AVec

                                //check if the result opcode is smaller, same or larger
                                AProdID = AVec.elementAt(A_Index).toString(); //ProdID

                                //System.out.println("---------------------------------------------\n"+
                                //		   "Comparison: BVec:"+BProdID+" ThruPut:"+AProdID);

                                //if smaller, insert new row into AVec at A_Index
                                //and then increase the A_Index by 1, and stop down search
                                if(BProdID.compareTo(AProdID) < 0){
                                    downSearchFlag = false; //stop downSearchLoop

                                    //System.out.println("BVec smaller, add at T_index["+A_Index+"]: "+newRowVec);
                                    AVec.insertElementAt(BProdID, A_Index); //insert new row
                                    A_Index++;
                                }
                                //if the same, merge them together, increase A_Index & A_Count and stop down search
                                else if(BProdID.compareTo(AProdID) == 0){
                                    downSearchFlag = false; //stop downSearchLoop

                                    //merging the BVec value with the AValue
                                    // ---- do nothing in this case as it is the same

                                    //System.out.println("BVec same, merge at T_index["+A_Index+"]: "+ARow);
                                    A_Count++;
                                    A_Index++;
                                }

                                //if larger, just increase A_Index and redo the comparison
                                //-> continue downSearch
                                else{
                                    A_Count++;
                                    A_Index++;
                                    //System.out.println("BVec bigger, increase T_index to ["+A_Index+"]");
                                }
                            }
                        }
                    }
                    //once done going thru one result value, go to the next value
                    B_Index++;
                    if(B_Index >= BVecSize){
                        //if reach the end of the vector, the combining of values is complete -> quit!
                        completeFlag = true;
                    }
                }
            }
            //System.out.println("**** Combine -- BVec["+i+"] *****\n"+AVec);
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, "CurProdEdit: combineDataVector() - "+
                                          "combine data.\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    /*******************************************
      * refresh ComboBox
      *******************************************/
    private void refreshShiftCB(){
        Vector shiftNumVec = new Vector();
        DefaultComboBoxModel shiftNumModel;
        try{
            int numShift = BTrek.getWorkShift().getTotalShift();
            shiftNumVec.add(BTrek.getRBString("AllShift"));
            //refresh shiftNum CB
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
            JOptionPane.showMessageDialog(null, "CurProdEdit: refreshShiftCB()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    /*************************************************
    * Overload the generic "show()" function for
    * JFrame.  Need to refresh all the database
    * tables as they may have been changed in previous
    * GUI, and clear the form
    *************************************************/
    public void refreshCalendar(){
        dateChooserCal.refreshDataNUpdCalView();
    }

    public void showFrame(){
    	//select today date 
	dateChooserCal.today();
        //reset to refresh tables        
        refreshShiftCB();
        displayEmployeeList();
    }
    
    public CurEmpDataEditor getCurProdEditor(){
    	return empEditor;
    }

    // this class is used to accummulate the total time and pcs of each opcode, used for Avg wage calculation
    private class OpCodeNode {
        String opCodeName;
        float totalTime;
        float totalPcs;

        public OpCodeNode (String opCode, float pcs, float time){
            opCodeName = opCode;
            totalTime = time;
            totalPcs = pcs;
        }

        public void add(float pcs, float time){
            totalTime += time;
            totalPcs += pcs;
        }

        public String getOpCode(){
            return opCodeName;
        }

        public float getTotalTime(){
            return totalTime;
        }

        public float getTotalPcs(){
            return totalPcs;
        }
    }
}
