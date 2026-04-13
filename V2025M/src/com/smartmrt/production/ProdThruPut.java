// $Id: ProdThruPut.java,v 1.6 2006/02/06 01:46:19 Singapore Machinery Exp $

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
import com.smartmrt.main.views.SMRTMenuBar;
import static com.smartmrt.production.OpProdSummary.psGetEmpName;
import static com.smartmrt.production.OpProdSummary.psGetSAM;
import static com.smartmrt.production.ProdBalance.psgenerate;
import static com.smartmrt.production.ProdBalance.psupdate;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import org.jfree.chart.*;
import java.util.Collections;
import java.io.FileWriter;   // Import the FileWriter class
import java.time.format.DateTimeFormatter;  
import java.time.LocalDateTime;  
import java.nio.file.*;
import java.io.PrintWriter;
//import static com.smartmrt.utils.PrintSMRT.resrcRootDir;
import javax.print.*;
import java.awt.print.*;


public class ProdThruPut extends JPanel
            implements ActionListener, CaretListener, ListSelectionListener, MouseListener
{
    //internal field
    DateFormat formatter = new SimpleDateFormat ("dd/MM/yyyy");
      //Export
    static GregorianCalendar calTmp = new GregorianCalendar();
    //******** GUI variable
    JPanel ProdThruPutPanel;
    JPanel framePane;
    // --------- variable under calendar panel -------
    SimpleInternalFrame calendarSIF;
    ProdMultiDateChooser dateChooserCal;
    JTextField chosenDateTxt;
    JComboBox shiftCB,pmCB;
    JButton clearButton, selectAllButton, viewProdThruPutButton, hideButton,generateButton;
    JButton todayButton;
    JButton printButton;
    JTable selDateTable;
    Vector selDateColName = new Vector();
    Vector selDateRowData = new Vector();
    Vector returnSelDateVec;
    Vector returnSelShiftVec;
    int lastChosenCBIndex = 0;
    int lastSelectedThruPutIndex = -1;
    // ------------------------------------------- production view variable --------------------------
    // ----------- global variables --------
    JPanel CurProdPanel;
    SimpleInternalFrame CurProdFrame;
    JButton selNViewButton, clearSelButton;
    JRadioButton viewByDesignJRB;
    JRadioButton combineColorSizeJRB, combineColorJRB, combineSizeJRB, sepColorSizeJRB;
    ButtonGroup radioGrp;
    JButton largeRefreshProdButton,exportButton;
    File fileDir;
    Writer pw;
    DateChooser hdDC;
    static JProgressBar progressBar;
    JButton opEffButton;
    JButton viewCalendarButton;
    JButton ProductionReportSummaryButton;
    JButton HourlyDataBtn;
    JCheckBox printDetailChkB;
    ToolBarButton exitIconButton;
    String finalqtymo="300";
    JTable curProdTable, thruPutTable;
    MyTableModel thruPutDataTM;
    JScrollPane curProdSclPane, thruPutSclPane;
    int lastDividerPos = 220;
    
    public static java.util.Date bundleSDtTime = null;
    public static java.util.Date bundleEDtTime=null;
    static int tableWidth = 100;
    static int tableHeight = 100;
    static int chartWidth = 200;
    static int chartHeight = 100;
    static String path;
    //export
    static String shiftNum;
    static Vector getProdIDVec,prodDetailsById, prodDetailVec,empNum,getEmpDetailsVec,getEmpAmtDetails;
    
    ChartPanel chartPane;
    JTextField MOTxt,designCodeTxt,designDescTxt,colorTxt,sizeTxt,orderQtyTxt,prodQtytxt;
    JLabel RGBL,prodQtyLabel;
    int VIEW_OPTION_COLUMN = 11;
    int temp=0;
    // -- database tmp variables ---
    /***********************
     * prodDateSelVec: [ [startDate_1, endDate_1]  //1st consecutive date range
     *                   [startDate_2, endDate_2]  //2nd consecutive date range
     *                    :
     *                   [startDate_x, endDate_x] ]//last consecutive date range
     ************************/
    Vector prodDateSelVec = new Vector();;  //store the date range to search for production
    Vector viewProdVec = new Vector();    //store the ProdID of production fall within the selected date ranges

    Vector prodIDEntries = new Vector(); //store the list of selected ProdID
    Vector designEntries = new Vector(); //store the list of selected designCode if group by design is selected
    Vector MONOCOLSIZEVec = new Vector();

    Vector prodColName;
    Vector thruPutColName;

    Vector prodDataVec = new Vector();  //used as a tmp vector to store all the production data
    Vector prodInfoVec = new Vector(); // used the store the actual display Vector in the prodTable
    Vector thruPutVec = new Vector(); //used to store the actual display Vector in the thruPutTable

    Vector opListVec = new Vector();     //store total oplist
    Vector empNumVec = new Vector();  //store total distinct employee list
    String designcode="", mono="",color="",size="";
    Vector Vec_pscount_record;
       boolean hrlyData;
    // --- database
    String existProd = "SELECT DISTINCT(ProdID) FROM EWL "+
                       "WHERE ProdLine=? AND SHIFT like ? AND CurWkDate >= ? AND CurWkDate < ? AND PieceCnt > 0";

//    String prodSelAllQuery = "SELECT P.MONo, M.DesignNo, BK.DesignDesc, "+
//                             "P.DesignColor, C.RGB, P.ARTICLESIZE,P.SETID,P.SETSIZE, MQ.OrderQtty "+
//                             "FROM Production P, MO M, MOQuantity MQ, Color_DB C,BKPRODUCTION BK  "+
//                             "WHERE P.MONo=M.MONo AND "+
//                             "MQ.DesignColor=BK.DESIGNCOLOR AND MQ.SIZES=BK.DESIGNSIZE AND P.MONO=BK.MONO AND "+
//                             "P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND "+
//                             "P.DesignColor=C.Color AND "+
//                             "P.ProdID=? ";
    
    String count_record = " SELECT DESIGNCODE,OPCODE, CAST(MIN(HANGERLOGIN) AS DATETIME) FROM HANGERRECORD \n" +
                           " WHERE PRODUCTIONLINE=? AND CURWKDATE = ? \n" +
                           " GROUP BY DESIGNCODE,OPCODE ";
     
    String bkprodSelAllQuery = "SELECT MONo, DesignNo, DesignDesc, DesignColor, RGB, ARTICLESIZE,SETID,SETSIZE,DESIGNID, OrderQtty "+
                             "FROM BKProduction WHERE ProdID=? ";
    //change
    String check_prodid = "SELECT PRODID FROM PRODUCTION WHERE PRODID=? ";
    
    String viewMOProdQuery = "SELECT PE.opcode, SUM(PE.PieceCnt), SUM(PE.WORKDURATION) "+
                            "FROM CLIENTDB.dbo.PREV_EWL PE inner join ONLINEBTREKDB.dbo.DESIGNSEQ OP ON "+
                            "PE.CurWkDate >= ? AND PE.CurWkDate < ? AND PE.ProdLine=?  "+
                            "inner join ONLINEBTREKDB.dbo.BKPRODUCTION P ON "+
                            "PE.Shift like ? AND PE.MONO like ? AND PE.DESIGNCOLOR like ? AND PE.DESIGNSIZE like ?  "+
                            "AND OP.DESIGNCODE=PE.DESIGNCODE AND P.PRODID=PE.PRODID AND OP.OPCODE=PE.OPCODE "        
                            +"GROUP BY OP.SEQNO,PE.OPCODE ORDER BY OP.SEQNO ASC,PE.OpCode ";
    
   String Bundlerecord="SELECT SUM(PPB) AS PCS FROM BUNDLERECORD WHERE MONO LIKE ? AND DESIGNCOLOR LIKE ? "
                       + "AND DESIGNSIZE LIKE ? AND DESIGNCODE LIKE ? AND OPCODE = ? ";
   
   String viewDesignProdQuery = "SELECT PE.opcode, SUM(PE.PieceCnt), SUM(PE.WORKDURATION) " +
                                  "FROM ONLINE_LOCALDB.dbo.EWL PE inner join ONLINE_GLOBALDB.dbo.DESIGNSEQ OP ON " +
                                  "PE.CurWkDate >= ? AND PE.CurWkDate < ? and PE.ProdLine= ? " +
                                  "inner join ONLINE_GLOBALDB.dbo.BKPRODUCTION P ON " +
                                  "PE.Shift like ? AND PE.DESIGNCODE = ? AND PE.PieceCnt > 0 " +
                                  "AND OP.DESIGNCODE=PE.DESIGNCODE AND P.PRODID=PE.PRODID AND OP.OPCODE=PE.OPCODE " +
                                  "GROUP BY OP.SEQNO,PE.OPCODE ORDER BY OP.SEQNO ASC,PE.OpCode ";
    //change
    String retriveEmpNumByProdID = "SELECT DISTINCT(EmpID) FROM EWL "+
                                   "WHERE CurWkDate >= ? AND CurWkDate < ? AND PREV_EWL.ProdLine=? AND "+
                                   "Shift like ? AND  "+
                                   "MONO like ? AND DESIGNCOLOR like ? AND DESIGNSIZE like ? AND "+
                                   "PieceCnt > 0 "+
                                   "AND OpCode=? ";

    String retriveEmpNumByDesign = "SELECT DISTINCT(EmpID) FROM EWL "+
                                   "WHERE CurWkDate >= ? AND CurWkDate < ? AND ProdLine=? AND "+
                                   "Shift like ? AND DesignCode=? AND PieceCnt > 0 "+
                                   "AND OpCode=? ";

    String retriveOpDetail = "SELECT Description, PieceRate, SAM FROM Operation WHERE OpCode=?";
    
    String selbkproduciton="SELECT PRODID FROM BKPRODUCTION WHERE ProdID LIKE ? ";
    
    static String prodinsetQuery = "INSERT INTO BKProduction(MONo, DesignNo, DesignDesc, "
                            + " DesignColor, RGB, DesignSize, OrderQtty, ProdID) VALUES (?,?,?,?,?,?,?,?)";
    String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE, DESIGNID,OrderQtty FROM BKProduction WHERE DESIGNSIZE=? "; 
    //String bkProd ="SELECT B.ARTICLESIZE,B.SETID,B.SETSIZE, B.DESIGNID, B.OrderQtty, S.DESCRIPTION FROM BKProduction B, SetDB S WHERE B.DESIGNSIZE=? AND B.SETID=S.SETID";  //For Eadeco only
    
    static String update = "UPDATE ONLINE_LOCALDB.dbo.HANGERRECORD SET STATUS=? where CurWkDate=?\n" +
"            UPDATE ONLINE_LOCALDB.dbo.HANGERRECORD SET STATUS='N.A' where CurWkDate!=? " ;

    static final String selSpecificDate = "SELECT * FROM HANGERRECORD WHERE CURWKDATE=? and MONO = ? ORDER BY HANGERLOGIN ASC"; //added by fiza 190821
    
    
    
    static PreparedStatement psExistProd;
    static PreparedStatement psViewMOProdQuery;
    static PreparedStatement psViewDesignProdQuery;
    static PreparedStatement psRetriveEmpNumByProdID;
    static PreparedStatement psRetriveEmpNumByDesign;
    static PreparedStatement psretriveOpDetail;
    static PreparedStatement pscheck_prodid;
    static PreparedStatement psBundlerecord;
    static PreparedStatement psbkprodSelAllQuery;
    static PreparedStatement psprodinsetQuery;
    static PreparedStatement psselbkproduciton;
    static PreparedStatement pscount_record;
    static PreparedStatement psbkProd,psupdate;
    static PreparedStatement psselSpecificDate; //added by fiza 190821
    // ------ variable for variance summary ------- //
    ProductionReportSummary localVarSumFrame;
    float StdCostPerUnit;
    float StdTimePerUnit;
    float ActTimePerUnit;
    float AvgEff;
    float AvgPayPerHr;
    float TotalCost;
    float Totalcostperunit;
    float excess;
   
    java.util.Date GstartDate;
    java.util.Date GendDate;
    // ------- extra variable for printing -----//
    String startDateStr = "";
    String endDateStr = "";
    String dateCntStr = "";
    String workShiftStr = "";
    //-------- for SQL Query----------//
    String QMONo;
    String QColor;
    String QSize;

    public ProdThruPut(){
        super(new BorderLayout());
        ProdThruPutPanel = this;
        selDateColName.add(BTrek.getRBString("TCPCDayNo"));
        selDateColName.add(BTrek.getRBString("TCPCSelDay"));
        selDateColName.add(BTrek.getRBString("TCPCShift"));
        
        prodColName = new Vector();
        prodColName.add(BTrek.getRBString("TCMONo"));          //0
        prodColName.add(BTrek.getRBString("TCMODesign"));      //1
        prodColName.add(BTrek.getRBString("TCMODesignDescS")); //2
        prodColName.add(BTrek.getRBString("TDsnColor"));       //3
        prodColName.add(" ");                                  //4
        prodColName.add(BTrek.getRBString("TArticleSize"));    //5
        prodColName.add(BTrek.getRBString("SDBCodeShort"));    //6
        //prodColName.add("SetDesc");
        prodColName.add(BTrek.getRBString("SsizeDBCodeShort"));//7
	prodColName.add("DesignID");                           //8
        prodColName.add("DesignDesc");                         //9
        prodColName.add(BTrek.getRBString("TCNPOrderQty"));    //10
        prodColName.add(BTrek.getRBString("TCProdView"));      //11
        
        thruPutColName = new Vector();
        thruPutColName.add(BTrek.getRBString("TCDSDBSeq"));//1
        thruPutColName.add(BTrek.getRBString("TCODBOpCode"));//2
        thruPutColName.add(BTrek.getRBString("TCODBDesc"));//3
        thruPutColName.add(BTrek.getRBString("TCProdAmtProd"));//4
        thruPutColName.add(BTrek.getRBString("TAmount"));
        thruPutColName.add(BTrek.getRBString("TCProdStdTime"));//5
        thruPutColName.add(BTrek.getRBString("TCProdActTime"));//6
        thruPutColName.add(BTrek.getRBString("TCProdEff"));//7
        thruPutColName.add(BTrek.getRBString("TCProdStdPcsRate"));//8
        thruPutColName.add(BTrek.getRBString("TCProdcostunit"));//9
        thruPutColName.add(BTrek.getRBString("TCProdExcess"));//10
        thruPutColName.add(BTrek.getRBString("TCProdEmp"));//11
        initPreparedStatement();
        CurProdPanel = this;
        createContent();
        displaySelectedDate();
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psExistProd = BTrek.getDB().getPreStat(existProd);
//            psProdSelAllQuery = BTrek.getMasterDB().getPreStat(prodSelAllQuery);
            psViewMOProdQuery = BTrek.getDB().getPreStat(viewMOProdQuery);
            psViewDesignProdQuery = BTrek.getDB().getPreStat(viewDesignProdQuery);
            psRetriveEmpNumByProdID = BTrek.getDB().getPreStat(retriveEmpNumByProdID);
            psRetriveEmpNumByDesign = BTrek.getDB().getPreStat(retriveEmpNumByDesign);
            psretriveOpDetail = BTrek.getMasterDB().getPreStat(retriveOpDetail);
            pscheck_prodid = BTrek.getMasterDB().getPreStat(check_prodid);
            psbkprodSelAllQuery = BTrek.getMasterDB().getPreStat(bkprodSelAllQuery);
            psBundlerecord = BTrek.getMasterDB().getPreStat(Bundlerecord);
            psprodinsetQuery = BTrek.getMasterDB().getPreStat(prodinsetQuery);
            psselbkproduciton = BTrek.getMasterDB().getPreStat(selbkproduciton);
            pscount_record=BTrek.getDB().getPreStat(count_record);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);
            psupdate= BTrek.getMasterDB().getPreStat(update);
            psselSpecificDate= BTrek.getDB().getPreStat(selSpecificDate); //added by fiza 190821
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent(){
        framePane = new JPanel(new BorderLayout(4,4));
        //arrange the panel accordingly
        framePane.add(createCalendarPanel(), BorderLayout.WEST);
        framePane.add(createProdContent(), BorderLayout.CENTER);
        ProdThruPutPanel.add(framePane, BorderLayout.CENTER);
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
        String [] skillStr ={"ALL","7","8","9","10","11","12",
        "13","14","15","16","17","18","19",
        "20","21","22","23"};
         pmCB = new JComboBox(skillStr);
         hdDC = new DateChooser();
        pmCB.addActionListener(this);
        chosenDateTxt = new JTextField(); //dummy field use as a listening object to selection
        chosenDateTxt.addCaretListener(this);
        dateChooserCal = new ProdMultiDateChooser(chosenDateTxt, shiftCB);
        //set default selected shift
        todayButton = new JButton(BTrek.getRBString("TodayButton"));
        clearButton = new JButton(BTrek.getRBString("ClearButton"));
        selectAllButton = new JButton(BTrek.getRBString("SelectAllButton"));
        viewProdThruPutButton = new JButton("<HTML><STRONG>"+
                                            BTrek.getRBString("ViewButton")+
                                            "</STRONG></HTML>");
        hideButton = new JButton(BTrek.getRBString("HideCalButton"));
        todayButton.addActionListener(this);
        clearButton.addActionListener(this);
        selectAllButton.addActionListener(this);
        viewProdThruPutButton.addActionListener(this);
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
        formBuilder.add(viewProdThruPutButton, cc.xy(5, 5));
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

    private void displaySelectedDate(){
        //clear vector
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
    // -------------------------------- production code ----------------------------------

    private SimpleInternalFrame createProdContent(){
        CurProdFrame = new SimpleInternalFrame(BTrek.getRBString("PTViewProdReptTitle"));
        selNViewButton = new JButton("<HTML><Strong>"+BTrek.getRBString("SetSelButton")+"</Strong></HTML>");
        clearSelButton = new JButton("<HTML><Strong>"+BTrek.getRBString("ClearSelButton")+"</Strong></HTML>");
        selNViewButton.addActionListener(this);
        clearSelButton.addActionListener(this);
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("PTClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(selNViewButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixedNarrow(clearSelButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(exitIconButton);
        JToolBar CurProdToolbar = new ExtToolBar("CurProdToolBar");
        CurProdToolbar.add(buttonBuilder.getPanel());
        CurProdFrame.setToolBar(CurProdToolbar);
        CurProdFrame.setContent(createCurProdPanel());
        CurProdPanel.add(CurProdFrame, BorderLayout.CENTER);
        return CurProdFrame;
    }

    private JSplitPane createCurProdPanel(){
        JSplitPane overallSpPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        overallSpPane.setOneTouchExpandable(true);
        overallSpPane.setDividerLocation(lastDividerPos);
        overallSpPane.setTopComponent(createProdPane());
        overallSpPane.setBottomComponent(createThruPutPane());
        return overallSpPane;
    }

    private JPanel createProdPane(){
        JPanel prodPane = new JPanel(new BorderLayout());

        // ---------- create Prod Table and respective ScrollPane
        curProdTable = new JTable();
        curProdTable.addMouseListener(this);
        curProdSclPane = new JScrollPane(curProdTable);
        curProdSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        curProdSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        curProdSclPane.setBorder(new MatteBorder(0,0,0,1,
                                 Color.LIGHT_GRAY));
        curProdSclPane.getViewport().setBackground(Color.WHITE);
        // ----------- create the view option pane ---------------
        viewByDesignJRB = new JRadioButton(BTrek.getRBString("ProdGrpDesign"));
        viewByDesignJRB.addActionListener(this);
        combineColorSizeJRB = new JRadioButton(BTrek.getRBString("ProdGrpMO"));
        combineColorSizeJRB.addActionListener(this);
        combineColorSizeJRB.setEnabled(false);//setVisible(false);
        combineColorJRB = new JRadioButton(BTrek.getRBString("ProdGrpColor"));
        combineColorJRB.addActionListener(this);
        combineColorJRB.setEnabled(false);
        combineSizeJRB = new JRadioButton(BTrek.getRBString("ProdGrpSize"));
        combineSizeJRB.addActionListener(this);
        combineSizeJRB.setEnabled(false);
        sepColorSizeJRB = new JRadioButton(BTrek.getRBString("ProdAllCS"));
        sepColorSizeJRB.addActionListener(this);
        radioGrp = new ButtonGroup();
        radioGrp.add(viewByDesignJRB);
        radioGrp.add(combineColorSizeJRB);
        radioGrp.add(combineColorJRB);
        radioGrp.add(combineSizeJRB);
        radioGrp.add(sepColorSizeJRB);
        sepColorSizeJRB.setSelected(true);
        largeRefreshProdButton = new JButton(BTrek.getRBString("UpdViewButton"));
        largeRefreshProdButton.addActionListener(this);
        generateButton = new JButton(BTrek.getRBString("UpdViewButton"));
        generateButton.addActionListener(this);
        
        
        FormLayout prodForm = new FormLayout("5dlu, P, 5dlu",
                                             "2dlu, P, 0dlu, P, 0dlu, P, 0dlu, "+
                                             "P, 0dlu, P, 0dlu, P, 0dlu, P, 2dlu ,P, 2dlu "+
                                             "P, 2dlu"
                                            );
        PanelBuilder prodBuilder = new PanelBuilder(prodForm);
        CellConstraints cc = new CellConstraints();
        
        
       prodBuilder.addSeparator("Hourly Data", cc.xy(2,6));
//        prodBuilder.add(viewByDesignJRB, cc.xy(2,4));
//        prodBuilder.addLabel("<HTML><Strong>"+BTrek.getRBString("ProdGrpWMO")+"</Strong></HTML>", cc.xy(2,6));
//        prodBuilder.add(combineColorSizeJRB, cc.xy(2,8));
//        prodBuilder.add(combineColorJRB, cc.xy(2,10));
//        prodBuilder.add(combineSizeJRB, cc.xy(2,12));
        prodBuilder.add(sepColorSizeJRB, cc.xy(2,2));
        prodBuilder.add(largeRefreshProdButton, cc.xy(2,4));
        prodBuilder.add(generateButton, cc.xy(2,12));
        prodBuilder.add(pmCB, cc.xy(2,8));
        prodBuilder.add( hdDC, cc.xy(2,10));
        prodPane.add(curProdSclPane, BorderLayout.CENTER);
        prodPane.add(prodBuilder.getPanel(), BorderLayout.EAST);
        return prodPane;
    }

    private JPanel createThruPutPane(){
        JPanel thruPutPane = new JPanel(new BorderLayout());
        // ----------- create the selected info pane ---------------
        MOTxt = new JTextField();
        designCodeTxt = new JTextField();
        designDescTxt = new JTextField();
        colorTxt = new JTextField();
        sizeTxt = new JTextField();
        orderQtyTxt = new JTextField();
        MOTxt.setEditable(false);
        designCodeTxt.setEditable(false);
        designDescTxt.setEditable(false);
        colorTxt.setEditable(false);
        sizeTxt.setEditable(false);
        orderQtyTxt.setEditable(false);
        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);
        FormLayout selectInfoForm = new FormLayout("8dlu, P, 4dlu, 70dlu, 10dlu, "+ //MO
                                    "P, 4dlu, 70dlu, 1dlu, 110dlu, 10dlu, "+ //design
                                    "P, 4dlu, 70dlu, 1dlu, F:14dlu, 10dlu, "+ //color
                                    "P, 4dlu, 70dlu, 10dlu, "+ //size
                                    "P, 4dlu, 60dlu, 8dlu", //orderQty
                                    "5dlu, F:P, 5dlu"
                                    );
        
        PanelBuilder selectInfoBuilder = new PanelBuilder(selectInfoForm);
        CellConstraints cc = new CellConstraints();
        selectInfoBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        selectInfoBuilder.add(MOTxt, cc.xy(4,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("MODesign"), cc.xy(6,2));
        selectInfoBuilder.add(designCodeTxt, cc.xy(8,2));
        selectInfoBuilder.add(designDescTxt, cc.xy(10,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("CSDBColor"), cc.xy(12,2));
        selectInfoBuilder.add(colorTxt, cc.xy(14,2));
        selectInfoBuilder.add(RGBL, cc.xy(16,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("CSDBSize"), cc.xy(18,2));
        selectInfoBuilder.add(sizeTxt, cc.xy(20,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("NPOrderQty"), cc.xy(22,2));
        selectInfoBuilder.add(orderQtyTxt, cc.xy(24,2));
        selectInfoBuilder.getPanel().setBackground(new Color(220,215,200));
        JLabel curProdL = new JLabel(" ");
        JLabel potProdL = new JLabel(" ");
        curProdL.setOpaque(true);
        curProdL.setBorder(new LineBorder(Color.GRAY));
        curProdL.setBackground(Color.GREEN);
        potProdL.setOpaque(true);
        potProdL.setBorder(new LineBorder(Color.GRAY));
        potProdL.setBackground(Color.YELLOW);
        opEffButton = new JButton(BTrek.getRBString("ProdOpEffButton"));
        opEffButton.setEnabled(false);
        opEffButton.addActionListener(this);
        prodQtyLabel = new JLabel(BTrek.getRBString("prodQTY"));
        prodQtytxt = new JTextField();
        prodQtytxt.setEditable(false);
        viewCalendarButton = new JButton(BTrek.getRBString("ViewCalButton"));
        viewCalendarButton.setEnabled(false);
        viewCalendarButton.addActionListener(this);
        ProductionReportSummaryButton = new JButton(BTrek.getRBString("ProdReportSumButton"));
        ProductionReportSummaryButton.addActionListener(this);
        printDetailChkB = new JCheckBox(BTrek.getRBString("PrintDetailsButton"));
        printDetailChkB.setOpaque(false);
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);
        //export
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        exportButton.addActionListener(this);
        progressBar = new JProgressBar(0,100);
        HourlyDataBtn  = new JButton("Hourly Data");
        HourlyDataBtn.setEnabled(false);
        HourlyDataBtn.addActionListener(this);
        //FormLayout legendLayout = new FormLayout("P,5dlu,P,5dlu,P,5dlu,P,5dlu,P,4dlu,30dlu,5dlu,p,6dlu,90dlu,5dlu,p,4dlu,P,3dlu,p", "F:P");
         FormLayout legendLayout = new FormLayout("P,4dlu,P,4dlu,P,4dlu,P,5dlu,P,4dlu,25dlu,5dlu,p,6dlu,"
                 + "75dlu,5dlu,p,4dlu,P,3dlu,p", "F:P");
        PanelBuilder legendBuilder = new PanelBuilder(legendLayout);
        legendBuilder.add(viewCalendarButton, cc.xy(1,1));
       // legendBuilder.add(HourlyDataBtn, cc.xy(1,1));
        legendBuilder.add(opEffButton, cc.xy(3,1));
        legendBuilder.add(ProductionReportSummaryButton, cc.xy(5,1));        
        legendBuilder.add(prodQtyLabel, cc.xy(9,1));
        // Export
        legendBuilder.add(prodQtytxt, cc.xy(11,1));
        legendBuilder.add(exportButton, cc.xy(13,1));
        legendBuilder.add(progressBar, cc.xy(15,1));
        legendBuilder.add(printButton, cc.xy(17,1));
        legendBuilder.add(printDetailChkB, cc.xy(19,1));
        legendBuilder.add(HourlyDataBtn, cc.xy(21,1));
        legendBuilder.getPanel().setBorder(BorderFactory.createEmptyBorder(5,15,6,15));
        legendBuilder.getPanel().setBackground(new Color(220,215,200));
        
        // ---------- create Prod Table and respective ScrollPane
        thruPutTable = new JTable();
        ListSelectionModel thruPutSM = thruPutTable.getSelectionModel();
        thruPutSM.addListSelectionListener(this);
        thruPutTable.addMouseListener(this);
        thruPutTable.getTableHeader().setResizingAllowed(false);
        thruPutTable.getTableHeader().setReorderingAllowed(false);
        thruPutTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        thruPutSclPane = new JScrollPane(thruPutTable);
        thruPutSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        thruPutSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        thruPutSclPane.setBorder(new MatteBorder(0,0,1,0,
                                 Color.LIGHT_GRAY));
        thruPutSclPane.getViewport().setBackground(Color.WHITE);
        // ----------- construct the thruput pane ----------------
        thruPutPane.add(thruPutSclPane, BorderLayout.CENTER);
        thruPutPane.add(legendBuilder.getPanel(), BorderLayout.SOUTH);
        return thruPutPane;
    }
    
    // find the record store under the selected date
    private void viewProdThruPutAction(){
        boolean startDateFlag = true;
        boolean consecutiveDateFlag = false;
        GregorianCalendar calVar1 = new GregorianCalendar();
        java.util.Date startDate = null;
        java.util.Date endDate = null;
        java.util.Date startDate1 = null;
        java.util.Date endDate1 = null;
        int nextDay_Day = 0;
        int nextDay_Month = 0;
        int nextDay_Year = 0;
        GregorianCalendar calTmp = new GregorianCalendar();
        prodDateSelVec.clear(); //clear old values
        viewProdVec.clear();
        prodDataVec.clear();
        Vector newRow = null;
      
        if(selDateTable.getRowCount() > 0){
            dateCntStr = String.valueOf(selDateTable.getRowCount());
            startDateStr = formatter.format(selDateTable.getValueAt(0,1));
            endDateStr = formatter.format(selDateTable.getValueAt((selDateTable.getRowCount()-1),1));
            workShiftStr = shiftCB.getSelectedItem().toString();
        }
        else{
            dateCntStr = "";
            startDateStr = "";
            endDateStr = "";
            workShiftStr = "";
        }
        for(int i=0; i < selDateTable.getRowCount(); i++){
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
            else{ 
                if(consecutiveDateFlag){
                    endDate = calTmp.getTime(); //set new end date
                }
                else{
                    newRow.add(endDate);
                    prodDateSelVec.add(newRow);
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
            prodDateSelVec.add(newRow);
        }
      
        for(int i = 0; i < prodDateSelVec.size(); i++){
            Vector curRow = (Vector)prodDateSelVec.elementAt(i);
            startDate1 = (java.util.Date)((Vector)prodDateSelVec.elementAt(0)).elementAt(0);
            if((prodDateSelVec.size()-1)==i){
                endDate1 = (java.util.Date)((Vector)prodDateSelVec.elementAt(i)).elementAt(1);
                calVar1.setTime(endDate1);
                calVar1.add(Calendar.DAY_OF_MONTH, 1);
                endDate1 = calVar1.getTime();
            }
            startDate = (java.util.Date)curRow.elementAt(0);
            endDate = (java.util.Date)curRow.elementAt(1);
            GstartDate = startDate;
            GendDate = endDate;
            calTmp.setTime(endDate);
            calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
            endDate = calTmp.getTime();
            Vector prodIDVec = null,  prodIDVeconly=new Vector();
            String shiftNum = shiftCB.getSelectedItem().toString();
            String shift_number="";
            if(shiftNum.equals(BTrek.getRBString("AllShift")))
            {
                shiftNum = "%";
                shift_number="%";
            }
            else{
                shift_number = shiftNum;
                shiftNum = shiftNum + "%";
            }
            String d = new java.sql.Date(startDate.getTime()).toString();
            String y= d.substring(0, 4);   //get year eg.2013
            String mm= d.substring(5, 7); 
            String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
            prodIDVec = BTrek.get_empdata().readfile(filename, 6, shift_number,startDate,endDate);
            for(int ii=0; ii< prodIDVec.size(); ii++){
                Vector curRow1 =(Vector) prodIDVec.elementAt(ii);
                prodIDVeconly.add(curRow1.elementAt(0).toString());
            }
            Collections.sort(prodIDVeconly);
            combineDataVector(viewProdVec, prodIDVeconly);
        }
        //System.out.println("\n\n **** Final Combined ProdID: ****\n"+viewProdVec);
        Vector eachProdIDData = new Vector();
        Vector bkpodid=new Vector();
        for(int i=0; i < viewProdVec.size(); i++){
            try{
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year eg.2013
                String mm= d.substring(5, 7); 
                String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                eachProdIDData = BTrek.get_empdata().viewprodid(filename,startDate1,endDate1,viewProdVec.elementAt(i).toString());
                String setid=" ",setsize=" ",size=" ",dsn=" ";
                String desc="N/A";
                Vector getnewColVec= new Vector();
               // if(eachProdIDData.size()==0){
                    psbkprodSelAllQuery.setString(1, viewProdVec.elementAt(i).toString());
                    getnewColVec = BTrek.getMasterDB().preQueryToVector(psbkprodSelAllQuery);
                    size = ((Vector)getnewColVec.elementAt(0)).elementAt(5).toString();
                    setid = ((Vector)getnewColVec.elementAt(0)).elementAt(6).toString();
                    setsize = ((Vector)getnewColVec.elementAt(0)).elementAt(7).toString();
                    dsn = ((Vector)getnewColVec.elementAt(0)).elementAt(8).toString();
                // }
                //if(eachProdIDData.size()>0)
                Vector orignalVec = new Vector();
                orignalVec.add(((Vector)eachProdIDData.elementAt(0)).elementAt(0).toString());
                orignalVec.add(((Vector)eachProdIDData.elementAt(0)).elementAt(1).toString());
                orignalVec.add(((Vector)eachProdIDData.elementAt(0)).elementAt(2).toString());
                orignalVec.add(((Vector)eachProdIDData.elementAt(0)).elementAt(3).toString());
                orignalVec.add(((Vector)eachProdIDData.elementAt(0)).elementAt(4).toString());
                orignalVec.add(size);
                orignalVec.add(setid);
                orignalVec.add(setsize);
		orignalVec.add(dsn);                
                try 
                {                    
                    getConnection();
                    Statement st1=connect.createStatement();            
                    ResultSet rs1;
                    rs1=st1.executeQuery("SELECT Description FROM DSNnameDB WHERE DSNnameID='"+dsn+"'");
                    while(rs1.next())
                    {
                         desc=rs1.getString("Description");
                    }
                    orignalVec.add(desc);
                }
                catch(Exception ex)
                {
                    JOptionPane.showMessageDialog(null,"In Correct Data Design ID :"+dsn+":"+desc+"\n"+ex, BTrek.getRBString("Message"), 1);
                }
                
                orignalVec.add(((Vector)eachProdIDData.elementAt(0)).elementAt(6).toString());
                prodDataVec.add(orignalVec);
               // prodDataVec.add(eachProdIDData.elementAt(0));
                psselbkproduciton.setString(1, viewProdVec.elementAt(i).toString());
                bkpodid = BTrek.getMasterDB().preQueryToVector(psselbkproduciton);
                String bk_prodid;
                if(bkpodid.size()==0){
                    for(int bk_i=0;bk_i<eachProdIDData.size();bk_i++){
                        Vector bk_Vec=(Vector)eachProdIDData.elementAt(bk_i);
                        bk_prodid = bk_Vec.elementAt(0).toString()+bk_Vec.elementAt(3).toString()+bk_Vec.elementAt(5).toString();
                        psprodinsetQuery.setString(1, bk_Vec.elementAt(0).toString());
                        psprodinsetQuery.setString(2, bk_Vec.elementAt(1).toString());
                        psprodinsetQuery.setString(3, bk_Vec.elementAt(2).toString());
                        psprodinsetQuery.setString(4, bk_Vec.elementAt(3).toString());
                        psprodinsetQuery.setString(5, bk_Vec.elementAt(4).toString());
                        psprodinsetQuery.setString(6, bk_Vec.elementAt(5).toString());
                        psprodinsetQuery.setString(7, bk_Vec.elementAt(6).toString());
                        psprodinsetQuery.setString(8, bk_prodid);
                        BTrek.getMasterDB().preQueryToUpdateDB(psprodinsetQuery);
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
                JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrProdid"), BTrek.getRBString("Message"), 1);
            }
        }
        // ********************  set the color RGB column ***********************
//        Vector datacolor; //Fiza 100523 Change RGB
//        try{
//        datacolor = BTrek.getMasterDB().preQueryToVector(psbkprodSelAllQuery);
            int colorCol = 4;
            try{
                int RGBValue = 0;
                
                for(int i=0; i < prodDataVec.size(); i++){
                //for(int i=0; i < datacolor.size(); i++){
                    try
                    {      
                        RGBValue = Integer.parseInt(((Vector)prodDataVec.elementAt(i)).elementAt(colorCol).toString());
                        //RGBValue = Integer.parseInt(((Vector)datacolor.elementAt(i)).elementAt(colorCol).toString());
                    }
                    catch(Exception ex)
                    {
                        //JOptionPane.showMessageDialog(null,"ProdThruPut: viewProdThruPutAction()\n"+ ex, BTrek.getRBString("Message"), 1);
                    }
                    Color newColor = new Color(RGBValue);
                    ((Vector)prodDataVec.elementAt(i)).setElementAt(newColor,colorCol);
                    //((Vector)datacolor.elementAt(i)).setElementAt(newColor,colorCol);
                }
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,"ProdThruPut: ProductionReport()\n"+ ex, BTrek.getRBString("Message"), 1);
            }
            displayProdByOption();
//        }
//        catch (SQLException ex){
//            JOptionPane.showMessageDialog(null,"ProdThruPut: viewProdThruPutAction()\n"+ ex, BTrek.getRBString("Message"), 1);
//        }
    }
    
    static Connection connect;
    static public void getConnection()
    {        
        try 
        {
            connect = DriverManager.getConnection("jdbc:sqlserver://localhost;databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");           
        } 
        catch (SQLException ex)
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage("Error BTrek.getConnection() : "+ex);
            final JDialog dialog = jop.createDialog(null, "Error");
            //Auto closing the message box
            new Thread(new Runnable() 
            {
                @Override
                public void run() 
                {
                    try 
                    {
                        //Closing the message box after 2 sec
			Thread.sleep(2000);
                    } 
                    catch (Exception e) 
                    {
                                
                    }
                    dialog.dispose();
                }
                //Starting the Thread
            }).start();
            //Setting the visibility of dialog box
             dialog.setVisible(true);  
        }
    }

    private void displayProdByOption(){
        Vector tmpVec = (Vector)prodDataVec.clone();
        prodInfoVec.clear();
        if(viewByDesignJRB.isSelected()){
            String curDesignValue = null;
            String prevDesignValue = null;
            Vector newRow = null;
            Vector designVec = new Vector();
            // find all the design in the production
            for(int i=0; i < tmpVec.size(); i++){
                Vector curRow = (Vector)tmpVec.elementAt(i);
                curDesignValue = curRow.elementAt(1).toString();
                if(!curDesignValue.equals(prevDesignValue)){
                    //check if the design already exist is the designVec
                    //if not, then add to the designVec
                    boolean notFound = true;
                    for(int j=0; j < designVec.size(); j++){
                        if(curDesignValue.equals(designVec.elementAt(j).toString())){
                            notFound = false;
                            break;
                        }
                    }
                    if(notFound){
                        designVec.add(curDesignValue);
                    }
                }
                prevDesignValue = curDesignValue;
            }
            int totalOrder = 0;
            boolean saveDesignName = false;
            //for each design, sum all the orderQty and add to prodInfoVec
            for(int j=0; j < designVec.size(); j++){
                //run through all the production to find each design
                String designCodeValue = designVec.elementAt(j).toString();
                String designNameValue = null;
                for(int i=0; i < tmpVec.size(); i++){
                    Vector curRow = (Vector)tmpVec.elementAt(i);
                    curDesignValue = curRow.elementAt(1).toString();
                    if(designCodeValue.equals(curDesignValue)){
                        if(!saveDesignName){
                            designNameValue = curRow.elementAt(2).toString();
                        }
                        totalOrder += Integer.parseInt(curRow.elementAt(6).toString());//((Integer)curRow.elementAt(6)).intValue();
                    }
                }
                newRow = new Vector();
                newRow.add(" - ");
                newRow.add(designCodeValue);
                newRow.add(designNameValue);
                newRow.add(" - ");
                newRow.add(Color.WHITE);
                newRow.add(" - ");
                newRow.add(new Integer(totalOrder));
                //add production of the same design
                prodInfoVec.add(newRow);
                totalOrder = 0; // reset the totalOrder
                saveDesignName = false; //reset the designName
            }
        }
        else if(combineColorSizeJRB.isSelected()){
            String curMOValue = null;
            Vector newRow = null;
            Vector moVec = new Vector();
            // find MO in the production
            for(int i=0; i < tmpVec.size(); i++){
                Vector curRow = (Vector)tmpVec.elementAt(i);
                curMOValue = curRow.elementAt(0).toString();
                //check if the MO already exist in the moVec
                //if not, add to the moVec
                boolean notFound = true;
                for(int j=0; j < moVec.size(); j++){
                    Vector moRow = (Vector)moVec.elementAt(j);
                    if(curMOValue.equals(moRow.elementAt(0).toString())){
                        notFound = false;
                        break;
                    }
                }
                if(notFound){
                    Vector newMORow = new Vector();
                    newMORow.add(curMOValue);
                    moVec.add(newMORow);
                }
            }
            int totalOrder = 0;
            boolean saveMO = false;
            //for each MO, sum all the orderQty and add to prodInfoVec
            for(int j=0; j < moVec.size(); j++){
                //run through all the production to find each design
                String MOValue = ((Vector)moVec.elementAt(j)).elementAt(0).toString();
                Vector moInfoVec = null;
                for(int i=0; i < tmpVec.size(); i++){
                    Vector curRow = (Vector)tmpVec.elementAt(i);
                    curMOValue = curRow.elementAt(0).toString();
                    if(curMOValue.equals(MOValue) ){
                        if(!saveMO){
                            moInfoVec = curRow;
                        }
                        totalOrder += ((Integer)curRow.elementAt(6)).intValue();
                    }
                }
                //store newRow value for the prodInfo of the same MO and same size
                newRow = new Vector();
                newRow.add(moInfoVec.elementAt(0));
                newRow.add(moInfoVec.elementAt(1));
                newRow.add(moInfoVec.elementAt(2));
                newRow.add(" - ");
                newRow.add(Color.WHITE);
                newRow.add("-");
                newRow.add(new Integer(totalOrder));
                //add production of the same MO
                prodInfoVec.add(newRow);
                totalOrder = 0; // reset the totalOrder
                saveMO = false;
            }
        }
        else if(combineColorJRB.isSelected()){
            String curMOValue = null;
            String nextMOValue = null;
            String curColorValue = null;
            String nextColorValue = null;
            Vector newRow = null;
            int totalOrder = 0;
            for(int i=0; i < tmpVec.size(); i++){
                Vector curRow = (Vector)tmpVec.elementAt(i);
                curMOValue = curRow.elementAt(0).toString();
                curColorValue = curRow.elementAt(3).toString();
                if(i < (tmpVec.size()-1)){
                    Vector nextRow = (Vector)tmpVec.elementAt(i+1);
                    nextMOValue = nextRow.elementAt(0).toString();
                    nextColorValue = nextRow.elementAt(3).toString();
                }
                else{
                    nextMOValue = "";
                    nextColorValue = "";
                }
                totalOrder += ((Integer)curRow.elementAt(6)).intValue();
                if(!curColorValue.equals(nextColorValue) ||
                        !curMOValue.equals(nextMOValue)){
                    //System.out.println("----- New Color found: "+curColorValue);
                    newRow = new Vector();
                    newRow.add(curRow.elementAt(0));
                    newRow.add(curRow.elementAt(1));
                    newRow.add(curRow.elementAt(2));
                    newRow.add(curRow.elementAt(3));
                    newRow.add(curRow.elementAt(4));
                    newRow.add(" - ");
                    newRow.add(new Integer(totalOrder));
                    //add production of the same color
                    prodInfoVec.add(newRow);
                    totalOrder = 0; // reset the totalOrder
                }
            }
        }
        else if(combineSizeJRB.isSelected()){
            String curMOValue = null;
            String curSizeValue = null;
            Vector newRow = null;
            Vector sizeVec = new Vector();
            // find sizes in each MO in the production
            for(int i=0; i < tmpVec.size(); i++){
                Vector curRow = (Vector)tmpVec.elementAt(i);
                curMOValue = curRow.elementAt(0).toString();
                curSizeValue = curRow.elementAt(5).toString();
                //check if the MO and the size already exist in the sizeVec
                //if not, add to the sizeVec
                boolean notFound = true;
                for(int j=0; j < sizeVec.size(); j++){
                    Vector sizeRow = (Vector)sizeVec.elementAt(j);
                    if(curMOValue.equals(sizeRow.elementAt(0).toString()) &&
                        curSizeValue.equals(sizeRow.elementAt(1).toString())){
                        notFound = false;
                        break;
                    }
                }
                if(notFound){
                    Vector newSizeRow = new Vector();
                    newSizeRow.add(curMOValue);
                    newSizeRow.add(curSizeValue);
                    sizeVec.add(newSizeRow);
                }
            }
            int totalOrder = 0;
            boolean saveSize = false;
            //for each size of each MO, sum all the orderQty and add to prodInfoVec
            for(int j=0; j < sizeVec.size(); j++){
                //run through all the production to find each design
                String MOValue = ((Vector)sizeVec.elementAt(j)).elementAt(0).toString();
                String sizeValue = ((Vector)sizeVec.elementAt(j)).elementAt(1).toString();
                Vector sizeInfoVec = null;
                for(int i=0; i < tmpVec.size(); i++){
                    Vector curRow = (Vector)tmpVec.elementAt(i);
                    curMOValue = curRow.elementAt(0).toString();
                    curSizeValue = curRow.elementAt(5).toString();
                    if(curMOValue.equals(MOValue) &&
                            curSizeValue.equals(sizeValue)){
                        if(!saveSize){
                            sizeInfoVec = curRow;
                        }
                        totalOrder += ((Integer)curRow.elementAt(6)).intValue();
                    }
                }
                //store newRow value for the prodInfo of the same MO and same size
                newRow = new Vector();
                newRow.add(sizeInfoVec.elementAt(0));
                newRow.add(sizeInfoVec.elementAt(1));
                newRow.add(sizeInfoVec.elementAt(2));
                newRow.add(" - ");
                newRow.add(Color.WHITE);
                newRow.add(sizeInfoVec.elementAt(5));
                newRow.add(new Integer(totalOrder));
                //add production of the same size
                prodInfoVec.add(newRow);
                totalOrder = 0; // reset the totalOrder
                saveSize = false;
            }
        }
        else if(sepColorSizeJRB.isSelected()){
            prodInfoVec = tmpVec;
//            if(prodInfoVec.size()>0 && prodInfoVec.e)
            for(int i=0;i<prodInfoVec.size();i++)
            {
              Vector rowVec=(Vector)prodInfoVec.elementAt(i);
              if(rowVec.size()>VIEW_OPTION_COLUMN)
              //rowVec.setElementAt("false", 7);
              rowVec.removeElementAt(VIEW_OPTION_COLUMN);
            }
        }
        contructProdTable();
    }

    private void contructProdTable(){
        int colorCol = 4;
        // add the checkBox at the end, for production view selection
        for(int i=0; i < prodInfoVec.size(); i++){
            Vector curRow = (Vector)prodInfoVec.elementAt(i);
            curRow.add(new Boolean(false));
        }
        MyTableModel prodDataTM = new MyTableModel(prodInfoVec, prodColName);
        prodDataTM.setStartEditColumn(VIEW_OPTION_COLUMN);
        curProdTable.setModel(prodDataTM);
        curProdTable.getTableHeader().setReorderingAllowed(false);
        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();
        String curMOValue = "";
        String nextMOValue = "";
        int MOCol = 0;
        for(int i=0; i < curProdTable.getRowCount(); i++){
            curMOValue = curProdTable.getValueAt(i, MOCol).toString();
            if(i == (curProdTable.getRowCount()-1)){
                nextMOValue = "";
            }
            else{
                nextMOValue = curProdTable.getValueAt(i+1, MOCol).toString();
            }
            if(!curMOValue.equals(nextMOValue)){
                altPosVec.add(new Integer(i));
            }
        }
        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(3));
        centerColVec.add(new Integer(5));
        boolean RGBFlag = false;
        // check if to set the color RGB palette on or off
        if(sepColorSizeJRB.isSelected() || combineColorJRB.isSelected()){
            RGBFlag = true;
        }
        curProdTable.setDefaultRenderer(String.class,
                                        new ProdTableCellRenderer(altPosVec, centerColVec, curProdTable, RGBFlag));
        curProdTable.setDefaultRenderer(Integer.class,
                                        new ProdTableCellRenderer(altPosVec, centerColVec, curProdTable, RGBFlag));
        curProdTable.setDefaultRenderer(Color.class,
                                        new ProdTableCellRenderer(altPosVec, centerColVec, curProdTable, RGBFlag));
        curProdTable.setDefaultRenderer(Boolean.class,
                                        new ProdTableCellRenderer(altPosVec, centerColVec, curProdTable, RGBFlag));
        TableColumnModel tcm = curProdTable.getColumnModel();
        TableColumn tc = null;
        //adjust the column width
        //int [] widthSize = {100,100,210,100,30,100,100,100,100,100,80};
        int [] widthSize = {100,100,210,100,30,100,100,100,100,100,100,80}; //only for eadaco
        for(int i=0; i < widthSize.length; i++){
            tc = curProdTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);
        }
    }

    private void generateThruPutData(){
        // first check what kind of view option is chosen and
        // then check the view selection (from checkBox) and save respective prodID query in a vector
        
        prodIDEntries.clear();
        designEntries.clear();
        MONOCOLSIZEVec.clear();
        
        temp=0;
        
        String prod_QTy="",designcodenumber="",designcode_number ="";
        
        for(int i=0; i < curProdTable.getRowCount(); i++)
        {
            if(((Boolean)curProdTable.getValueAt(i,VIEW_OPTION_COLUMN)).booleanValue()){
                //generate the prodIDEntries according to the view option
                String prodIDValue = null;
                designcode_number = curProdTable.getValueAt(i,1).toString();
                String combinesize="";
                if(curProdTable.getValueAt(i,6).toString().equals("")&&curProdTable.getValueAt(i,7).toString().equals(""))
                    combinesize= curProdTable.getValueAt(i,5).toString();
                else
                    combinesize= curProdTable.getValueAt(i,6).toString()+curProdTable.getValueAt(i,7).toString()+
                            curProdTable.getValueAt(i,5).toString()+curProdTable.getValueAt(i,1).toString()+curProdTable.getValueAt(i,8).toString();

                if(sepColorSizeJRB.isSelected())
                {
                    prodIDValue = curProdTable.getValueAt(i,0).toString() + // MO
                                  curProdTable.getValueAt(i,3).toString() + // Color
                                  combinesize;//curProdTable.getValueAt(i,5).toString();  // Size
                    
                    prodIDEntries.add(prodIDValue);
                    
                    QMONo =  curProdTable.getValueAt(i,0).toString();
                    QColor = curProdTable.getValueAt(i,3).toString();
                    QSize =  combinesize;//curProdTable.getValueAt(i,5).toString();
                    
                    Vector newrowvec = new Vector();
                    newrowvec.add(QMONo);
                    newrowvec.add(QColor);
                    newrowvec.add(QSize);
                    MONOCOLSIZEVec.add(newrowvec);
                }
                else if(combineSizeJRB.isSelected()){
                    prodIDValue = curProdTable.getValueAt(i,0).toString() + // MO
                                  "%"+ // Color
                                  combinesize;//curProdTable.getValueAt(i,5).toString();  // Size
                    
                    prodIDEntries.add(prodIDValue);
                    QMONo = curProdTable.getValueAt(i,0).toString();
                    QColor = "%";
                    QSize = combinesize;//curProdTable.getValueAt(i,5).toString();
                    Vector newrowvec = new Vector();
                    newrowvec.add(QMONo);
                    newrowvec.add(QColor);
                    newrowvec.add(QSize);
                    MONOCOLSIZEVec.add(newrowvec);
                }
                else if(combineColorJRB.isSelected()){
                    prodIDValue = curProdTable.getValueAt(i,0).toString() + // MO
                                  curProdTable.getValueAt(i,3).toString() + // Color
                                  "%"; // Size
                    prodIDEntries.add(prodIDValue);
                    QMONo = curProdTable.getValueAt(i,0).toString();
                    QColor = curProdTable.getValueAt(i,3).toString();
                    QSize = "%";
                    Vector newrowvec = new Vector();
                    newrowvec.add(QMONo);
                    newrowvec.add(QColor);
                    newrowvec.add(QSize);
                    MONOCOLSIZEVec.add(newrowvec);
                }
                else if(combineColorSizeJRB.isSelected()){
                    prodIDValue = curProdTable.getValueAt(i,0).toString() + "%";// MO
                    prodIDEntries.add(prodIDValue);
                    QMONo = curProdTable.getValueAt(i,0).toString();
                    QColor = "%";
                    QSize = "%";
                    Vector newrowvec = new Vector();
                    newrowvec.add(QMONo);
                    newrowvec.add(QColor);
                    newrowvec.add(QSize);
                    MONOCOLSIZEVec.add(newrowvec);
                }
                else{ //viewByDesignJRB
                    designEntries.add(curProdTable.getValueAt(i,1).toString());//add the design that is selected
                    QMONo = "%";
                    QColor = "%";
                    QSize = "%";
                    Vector newrowvec = new Vector();
                    newrowvec.add(QMONo);
                    newrowvec.add(QColor);
                    newrowvec.add(QSize);
                    MONOCOLSIZEVec.add(newrowvec);
                }
                temp++;
            }
        }
        Vector [] resultVec = null; Vector prodid=null; 
        if(viewByDesignJRB.isSelected()){
            resultVec = new Vector[designEntries.size()*prodDateSelVec.size()];
        }
        else{
            resultVec = new Vector[MONOCOLSIZEVec.size()*prodDateSelVec.size()];
        }
        try{
            String shiftNum = shiftCB.getSelectedItem().toString();
            String shiftnumber = "";//Integer.parseInt(shiftNum);
            if(shiftNum.equals(BTrek.getRBString("AllShift"))){
                shiftNum = "%";
                shiftnumber="%";
            }
            else{
                shiftnumber = shiftNum;
                shiftNum = shiftNum + '%';
            }
//            if(viewByDesignJRB.isSelected()){
//                psViewDesignProdQuery.setString(3, BTrek.getProductionLine());
//                psViewDesignProdQuery.setString(4, shiftNum);
//                psRetriveEmpNumByDesign.setString(3, BTrek.getProductionLine());
//                psRetriveEmpNumByDesign.setString(4, shiftNum);
//            }
//            else{
//                psViewMOProdQuery.setString(3, BTrek.getProductionLine());
//                psViewMOProdQuery.setString(4, shiftNum);
//                psRetriveEmpNumByProdID.setString(3, BTrek.getProductionLine());
//                psRetriveEmpNumByProdID.setString(4, shiftNum);
//            }
            java.util.Date startDate = null;
            java.util.Date endDate = null;
            GregorianCalendar calTmp = new GregorianCalendar();
            int resultCounter = 0;
            //clear th
            opListVec.clear();
            empNumVec.clear();
            // loop through each selected date
            for(int j=0; j < prodDateSelVec.size(); j++){
                Vector dateRow = (Vector)prodDateSelVec.elementAt(j);
                startDate = (java.util.Date)dateRow.elementAt(0);
                endDate = (java.util.Date)dateRow.elementAt(1);
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year eg.2013
                String mm= d.substring(5, 7); 
                String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                calTmp.setTime(endDate);
                calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
                endDate = calTmp.getTime();
                if(viewByDesignJRB.isSelected()){
//                    psViewDesignProdQuery.setDate(1, new java.sql.Date(startDate.getTime()));
//                    psViewDesignProdQuery.setDate(2, new java.sql.Date(endDate.getTime()));
//                    psRetriveEmpNumByDesign.setDate(1, new java.sql.Date(startDate.getTime()));
//                    psRetriveEmpNumByDesign.setDate(2, new java.sql.Date(endDate.getTime()));
                }
                else{
//                    psViewMOProdQuery.setDate(1, new java.sql.Date(startDate.getTime()));
//                    psViewMOProdQuery.setDate(2, new java.sql.Date(endDate.getTime()));
//                    psRetriveEmpNumByProdID.setDate(1, new java.sql.Date(startDate.getTime()));
//                    psRetriveEmpNumByProdID.setDate(2, new java.sql.Date(endDate.getTime()));
                }
                int prodEntrySize = MONOCOLSIZEVec.size();
                if(viewByDesignJRB.isSelected()){
                    prodEntrySize = designEntries.size();
                }
                //System.out.println("ProdEntrySize: "+prodEntrySize);
                // loop through each selected combination
                for(int i=0; i < prodEntrySize; i++){
                   mono=((Vector)MONOCOLSIZEVec.elementAt(i)).elementAt(0).toString();
                   color=  ((Vector)MONOCOLSIZEVec.elementAt(i)).elementAt(1).toString();
                   size= ((Vector)MONOCOLSIZEVec.elementAt(i)).elementAt(2).toString();
                    if(viewByDesignJRB.isSelected()){
//                        psViewDesignProdQuery.setString(5, designEntries.elementAt(i).toString());
                        resultVec[resultCounter] = BTrek.get_empdata().viewbydesigncode(filename, startDate,endDate, mono,color,size,designEntries.elementAt(i).toString(),shiftnumber);
                      //  psRetriveEmpNumByDesign.setString(5, designEntries.elementAt(i).toString());
                        designcode=designEntries.elementAt(i).toString();
                    }
                    else{
//                        psViewMOProdQuery.setString(5, ((Vector)MONOCOLSIZEVec.elementAt(i)).elementAt(0).toString());
//                        psViewMOProdQuery.setString(6, ((Vector)MONOCOLSIZEVec.elementAt(i)).elementAt(1).toString());
//                        psViewMOProdQuery.setString(7, ((Vector)MONOCOLSIZEVec.elementAt(i)).elementAt(2).toString());
                        resultVec[resultCounter] = BTrek.get_empdata().viewbycolor_size(filename, startDate,endDate, mono,color,size,designcode_number,shiftnumber);
//                        psRetriveEmpNumByProdID.setString(5, ((Vector)MONOCOLSIZEVec.elementAt(i)).elementAt(0).toString());
//                        psRetriveEmpNumByProdID.setString(6, ((Vector)MONOCOLSIZEVec.elementAt(i)).elementAt(1).toString());
//                        psRetriveEmpNumByProdID.setString(7, ((Vector)MONOCOLSIZEVec.elementAt(i)).elementAt(2).toString());
                        designcode="%";
                    }
                    // loop through each operation
                    // search and store distinct number of employees for each operation
                    for(int m=0; m < resultVec[resultCounter].size(); m++){
                        Vector eachResultRow = (Vector)resultVec[resultCounter].elementAt(m);
                        String opcodeValue = eachResultRow.elementAt(0).toString();
                        //for each operation code, find the distinct employee list
                        Vector empNumResult = null;
                        if(viewByDesignJRB.isSelected()){
                          //  psRetriveEmpNumByDesign.setString(6, opcodeValue);
                            empNumResult = BTrek.get_empdata().viewbydesigncode_countemp(filename, startDate,endDate, mono,color,size,designEntries.elementAt(i).toString(),opcodeValue);
                        }
                        else{
                          //  psRetriveEmpNumByProdID.setString(8, opcodeValue);
                            empNumResult = BTrek.get_empdata().viewbycolor_size_countemp(filename, startDate,endDate, mono,color,size,designcode_number,opcodeValue);
                        }
                       chkEmpNum(opcodeValue, empNumResult);
                    }
                    resultCounter++;
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,"ProdThruPut:generateThruPutData() - "+
                                          "retrive data from database.\n"+ex, BTrek.getRBString("Message"), 1);
        }
        // combining the values
        int T_Count = 0; //use to keep track of how many ThruPutVec row is compared
        int T_Index = 0; //use to keep track of inserting index in ThruPutVec
        int RS_Index = 0; //use to keep track of the row of resultSet is used for comparing
        int thruPutVecSize = 0;
        int resultSetVecSize = 0;
        String thruPutOpCode = null;
        String resultSetOpCode = null;
        boolean completeFlag = false;
        //run through each resultSets
        for(int i=0; i < resultVec.length; i++){
            //reset the index
            T_Count = 0;
            T_Index = 0;
            RS_Index = 0;
            completeFlag = false;
            thruPutVecSize = thruPutVec.size();
            resultSetVecSize = resultVec[i].size();
            try{
                //each comparison between thruPutVec and each of the resultSet vector
                if(resultSetVecSize > 0){
                    while(!completeFlag){
                        //going thru each result set value
                        //if thruPutVec is empty, just insert the resultset row
                        if(thruPutVecSize == 0){
                            Vector resultSetRow = (Vector)resultVec[i].elementAt(RS_Index);
                            Vector newRowVec = new Vector();
                            //create new Row from result set row and insert into thruPutVec
                            newRowVec.add(resultSetRow.elementAt(0)); //save the opcode
                            for(int k=1; k < resultSetRow.size(); k++){
                                newRowVec.add(resultSetRow.elementAt(k));
                            }
                            //System.out.println("thruPutVec empty, insert at the result set at the end:"+newRowVec);
                            thruPutVec.addElement(newRowVec); //insert new row
                        }
                        else{
                            boolean downSearchFlag = true;
                            Vector resultSetRow = (Vector)resultVec[i].elementAt(RS_Index);
                            resultSetOpCode = resultSetRow.elementAt(0).toString(); //opcode
                            while(downSearchFlag){
                                if(T_Count >= thruPutVecSize){
                                    //if the thruPutVec as reach the end, just insert into the last row
                                    Vector newRowVec = new Vector();
                                    //create new Row from result set row and insert into thruPutVec
                                    newRowVec.add(resultSetRow.elementAt(0)); //save the opcode
                                    for(int k=1; k < resultSetRow.size(); k++){
                                        //System.out.println(resultSetRow.elementAt(k).getClass().getName());
                                        newRowVec.add(resultSetRow.elementAt(k));
                                    }
                                    thruPutVec.addElement(newRowVec); //insert new row
                                    //System.out.println("end of thruPutVec, insert at the end:"+newRowVec);
                                    downSearchFlag = false; //stop downSearchLoop
                                }
                                else{
                                    //haven't reach the end of the thruPutVecCurProd:
                                    //check if the result opcode is smaller, same or larger
                                    Vector thruPutRow = (Vector)thruPutVec.elementAt(T_Index);
                                    thruPutOpCode = thruPutRow.elementAt(0).toString(); //opcode
                                        if(resultSetOpCode.compareTo(thruPutOpCode) != 0){
                                        downSearchFlag = false; //stop downSearchLoop
                                        Vector newRowVec = new Vector();
                                        Vector newRowVec1 = new Vector();
                                        //create new Row from result set row and insert into thruPutVec
                                        newRowVec.add(resultSetRow.elementAt(0)); //save the opcode
                                        for(int k=1; k < resultSetRow.size(); k++){
                                            newRowVec.add(resultSetRow.elementAt(k));
                                        }
                                        boolean flag=false;
                                        for(int kk=0; kk < thruPutVec.size();kk++){
                                            newRowVec1 = new Vector();
                                            Vector curRow = (Vector)thruPutVec.elementAt(kk);
                                            String opcode = curRow.elementAt(0).toString();
                                            String opcode1 = newRowVec.elementAt(0).toString();
                                            
                                            if(opcode.equals(opcode1))
                                            {
                                               newRowVec1.addElement(newRowVec.elementAt(0).toString());
                                               newRowVec1.addElement(Integer.parseInt(curRow.elementAt(1).toString())+Integer.parseInt(newRowVec.elementAt(1).toString()));
                                               newRowVec1.addElement(Integer.parseInt(curRow.elementAt(2).toString())+Integer.parseInt(newRowVec.elementAt(2).toString()));
                                               
                                               if(!newRowVec.elementAt(3).toString().isEmpty())
                                                  newRowVec1.addElement(newRowVec.elementAt(3).toString());
                                               else
                                                  newRowVec1.addElement("");
                                               
                                               if(!newRowVec.elementAt(4).toString().isEmpty())
                                                  newRowVec1.addElement(newRowVec.elementAt(4).toString());
                                               else
                                                  newRowVec1.addElement("");
                                               
                                               if(!newRowVec.elementAt(5).toString().isEmpty())
                                                  newRowVec1.addElement(newRowVec.elementAt(5).toString());
                                               else
                                                  newRowVec1.addElement("");
                                               
                                               if(viewByDesignJRB.isSelected()){
                                                   if(!newRowVec.elementAt(6).toString().isEmpty())
                                                      newRowVec1.addElement(newRowVec.elementAt(6).toString());
                                                   else
                                                      newRowVec1.addElement("");
                                               }
                                               
                                               thruPutVec.setElementAt(newRowVec1,kk);
                                               flag=true;
                                            }
                                        }
                                        if(!flag){
                                            thruPutVec.insertElementAt(newRowVec, T_Index); //insert new row
                                            T_Index++;
                                        }
                                    }
                                    //if the same, merge them together, increase T_Index & T_Count and stop down search
                                    else if(resultSetOpCode.compareTo(thruPutOpCode) == 0){
                                        downSearchFlag = false; //stop downSearchLoop
                                        //merging the resultset value with the thruPutValue
                                        int k = 1;    //PieceCnt [add them together]
                                        int thruPutValue = Integer.parseInt(thruPutRow.elementAt(k).toString());
                                        int resultSetValue = 0;
                                        if(resultSetRow.elementAt(k) != null){
                                            resultSetValue = Integer.parseInt(resultSetRow.elementAt(k).toString());
                                        }
                                        thruPutValue = thruPutValue + resultSetValue;
                                        thruPutRow.setElementAt(new Integer(thruPutValue), k);
                                        k = 2;  //Workduration  [add them together]
                                        int timeValue = Integer.parseInt(thruPutRow.elementAt(k).toString());
                                        if(resultSetRow.elementAt(k) != null){
                                            resultSetValue = Integer.parseInt(resultSetRow.elementAt(k).toString());
                                        }
                                        timeValue = timeValue + resultSetValue;
                                        thruPutRow.setElementAt(new Integer(timeValue), k);
                                        //System.out.println("ResultSet same, merge at T_index["+T_Index+"]: "+thruPutRow);
                                        T_Count++;
                                        T_Index++;
                                    }
                                    //if larger, just increase T_Index and redo the comparison
                                    //-> continue downSearch
                                    else{
                                        T_Count++;
                                        T_Index++;
                                    }
                                }
                            }
                        }
                        //once done going thru one result value, go to the next value
                        RS_Index++;
                        if(RS_Index >= resultSetVecSize){
                            //if reach the end of the vector, the combining of values is complete -> quit!
                            completeFlag = true;
                        }
                    }
                }
                //System.out.println("**** Combine -- ResultSet["+i+"] *****\n"+thruPutVec);
            } catch(Exception ex){
                JOptionPane.showMessageDialog(null, "ProdThruPut:generateThruPutData() - "+
                                              "combine data.\n"+ex, BTrek.getRBString("Message"), 1);
            }
        }
        //System.out.println("\n ---- Final Combined ResultSet [Size "+thruPutVec.size()+"]----\n"+thruPutVec+"\n");
        //retrive more data and rearrange the data in the row
        try{
            //get duration time
            for(int i=0; i < thruPutVec.size(); i++){
                Vector thruPutRow = (Vector)thruPutVec.elementAt(i);
                String opCodeValue = thruPutRow.elementAt(0).toString();
                int pieceCnt = Integer.parseInt(thruPutRow.elementAt(1).toString());
                float workduration = Float.parseFloat(thruPutRow.elementAt(2).toString()); //in seconds
                float actualTime = workduration/60; //in minutes
                float actualTimePerUnit = actualTime/(float)(pieceCnt); //in minutes
                //retrive the operation description
                psretriveOpDetail.setString(1, opCodeValue);
                //Vector opDescVec = BTrek.getMasterDB().preQueryToVector(psretriveOpDetail);
//                String opDescValue ="";
//                float opPcsRateValue=0;
//                float opSAMValue=0;
//                if(opDescVec.size()!=0){
//                     opDescValue = ((Vector)(opDescVec.elementAt(0))).elementAt(0).toString();
//                    opPcsRateValue = new Float(((Vector)(opDescVec.elementAt(0))).elementAt(1).toString());
//                    opSAMValue = new Float(((Vector)(opDescVec.elementAt(0))).elementAt(2).toString());
//                }
                
                 String opDescValue ="";
                float opPcsRateValue=0;
                float opSAMValue=0;
                if(viewByDesignJRB.isSelected()){
                   if(!thruPutRow.elementAt(4).toString().isEmpty())
                    opDescValue = thruPutRow.elementAt(4).toString();
                   
                    opPcsRateValue =new Float( thruPutRow.elementAt(5).toString());;
                    opSAMValue = new Float( thruPutRow.elementAt(6).toString());
                }
                else
                {
                   if(!thruPutRow.elementAt(3).toString().isEmpty())
                     opDescValue = thruPutRow.elementAt(3).toString();;
                     
                    opPcsRateValue =new Float( thruPutRow.elementAt(4).toString());;
                    opSAMValue = new Float( thruPutRow.elementAt(5).toString());
                   
                }
                
                
                float costunit = (opPcsRateValue*actualTimePerUnit)/opSAMValue;
                if(opSAMValue<=0)
                {
                    costunit=0;
                }
                float execess = (costunit-opPcsRateValue);
                if(execess<0){
                    execess=0;
                }
                System.out.println("execess "+execess);
                Vector empList = (Vector)empNumVec.elementAt(opListVec.indexOf(opCodeValue));
                int numEmp = empList.size();
                float effValue = (opSAMValue/actualTimePerUnit) * 100;
                if(actualTimePerUnit<=0){
                    effValue=0;
                }
                //remove old value and insert new set of values
                DecimalFormat excessDecimalFormat = new DecimalFormat("0");
                double d = Double.valueOf(0).doubleValue();
                float amt = opPcsRateValue*pieceCnt;
                thruPutRow.clear();
                thruPutRow.add(opCodeValue);
                thruPutRow.add(opDescValue);
                thruPutRow.add(new Integer(pieceCnt));
                thruPutRow.add(BTrek.getDecimalConvert().PieceRateDecimal(amt));
                thruPutRow.add(BTrek.getDecimalConvert().SAMDecimal(opSAMValue));
                thruPutRow.add(BTrek.getDecimalConvert().SAMDecimal(actualTimePerUnit));
                thruPutRow.add(BTrek.getDecimalConvert().DecimalLimit(effValue,1));
                thruPutRow.add(BTrek.getDecimalConvert().PieceRateDecimal(opPcsRateValue));
                thruPutRow.add(BTrek.getDecimalConvert().SAMDecimal(costunit));//oneclm
                thruPutRow.add(BTrek.getDecimalConvert().NormalDecimal(String.valueOf(execess)));//oneclm
                thruPutRow.add(new Integer(numEmp));
                
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, "ProdThruPut: generateThruPutData() - "+
                                          "retriving OpDesc and calculate Projection production.\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    }

    // store the empVec according to the opcode into oplistVec and empNumVec
    private void chkEmpNum(String opcode, Vector empVec){
        //check if the opcode is already in the oplistVec
        boolean foundFlag = false;
        int insIndex = 0;
        for(insIndex=0; insIndex < opListVec.size(); insIndex++){
            if(opListVec.elementAt(insIndex).toString().equals(opcode)){
                foundFlag = true;
                break;
            }
        }
        if(foundFlag){ //if found, emerge the empVec into respective empVecList
            Vector existEmpList = (Vector)empNumVec.elementAt(insIndex);
            String empName = null;
            int empCnt = 0;
            boolean searchDone = false;
            boolean empNotFound = true;
            //insert new employ into existing EmpList
            for(int i=0; i < empVec.size(); i++){
                empName = empVec.elementAt(i).toString();
                empCnt = 0;
                searchDone = false;
                empNotFound = true;
                //search through the existing empList if the employee is already in the list
                while(!searchDone){
                    if(existEmpList.size()>0){
                        if(existEmpList.elementAt(empCnt).toString().equals(empName)){
                            empNotFound = false;
                            searchDone = true;
                        }
                    }
                    empCnt++;
                    if(empCnt >= existEmpList.size()){
                        searchDone = true;
                    }
                }
                if(empNotFound){
                    existEmpList.add(empName);
                }
            }
        }
        else{ //if not found, add to the new list
            opListVec.add(opcode);
            empNumVec.add(empVec);
        }
    }

     public void ExportProdData()
    {
      int dtCount;
      int progBarPercent =0;
      int count=0;
      String  moNo,design,size,colour,set,setsize,siz,dsn;
      //String  moNo,design,size,colour,set,setsize,siz,dsn, setdesc; //for Eadaco Only
      java.util.Date startDt = null;
      java.util.Date endDt = null;
      
      try
       {
          shiftNum = shiftCB.getSelectedItem().toString();
          String shift_number="";
          if(shiftNum.equals(BTrek.getRBString("AllShift")))
          {
              shiftNum = "%";
              shift_number="%";
          }
          else
          {
             shift_number = shiftNum;
             shiftNum = shiftNum + "%";
          }
          for(int row=0;row<selDateTable.getModel().getRowCount();row++)
          {
             calTmp.setTime((java.util.Date)selDateTable.getValueAt(row, 1));
             startDt=calTmp.getTime();

             String d =new java.sql.Date(startDt.getTime()).toString();
             String y= d.substring(0, 4);   //get year eg.2013
             String mm= d.substring(5, 7);  //get month eg.04
             String dd= d.substring(8, 10); //get day eg.15

             calTmp.setTime(startDt);
             calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
             endDt= calTmp.getTime();
             
             getProdIDVec = null;
             Vector prodIDVeconly=new Vector();
           
             String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                
             getProdIDVec=BTrek.get_empdata().readfile(filename, 6, shift_number,startDt,endDt);
                
             for(int k=0; k< getProdIDVec.size(); k++)
             {
                Vector curRow1 =(Vector) getProdIDVec.elementAt(k);
                prodIDVeconly.add(curRow1.elementAt(0).toString());
             }
             dtCount=prodIDVeconly.size();
             
             if(prodIDVeconly.size()<=0)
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
             dir=new File(path+"/EXPORTDATAFiles"+"/ProductionReport");
             if (!dir.exists())
             {
                 dir.mkdir(); 
             }
             dir=new File(path+"/EXPORTDATAFiles"+"/ProductionReport"+"/"+y);
             if (!dir.exists())
             {
                dir.mkdir(); 
             }
             dir=new File(path+"/EXPORTDATAFiles"+"/ProductionReport"+"/"+y+"/M-"+mm);
             if (!dir.exists())
             {
                 dir.mkdir(); 
             }
             String fName=y+mm+dd+".csv";
             path = path+"\\EXPORTDATAFiles\\ProductionReport\\"+y+"\\M-"+mm+"\\"+fName;

             boolean alreadyExists = new File(path).exists();

             fileDir = new File(path);
             
             if(alreadyExists)
             {
                 int reply = JOptionPane.showConfirmDialog(null, new java.sql.Date(startDt.getTime())+".csv File already exist.Do you want to replace it?","Confirm", JOptionPane.YES_NO_OPTION);
                 if (reply == JOptionPane.NO_OPTION)
                 {
                    exportButton.setEnabled(true);
                    continue;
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
                for(int i=0; i < prodIDVeconly.size(); i++)
                {
                 count++;
                 if(dtCount != 0)
                 {
                     progBarPercent = (100*(i+1))/dtCount;
                     progressBar.setStringPainted(true);
                     progressBar.setForeground(Color.CYAN);
                     progressBar.setValue(progBarPercent); //Set value

                      if(progBarPercent == 100)
                      {
                        exportButton.setEnabled(true);
                      }
                 }
                 prodDetailsById =BTrek.get_empdata().viewprodid(filename,startDt,endDt,prodIDVeconly.elementAt(i).toString());
                 
                 for(int p=0; p < prodDetailsById.size(); p++)
                 {
                     moNo = ((Vector)prodDetailsById.elementAt(p)).elementAt(0).toString();
                     design = ((Vector)prodDetailsById.elementAt(p)).elementAt(1).toString();
                     psbkProd.setString(1, ((Vector)prodDetailsById.elementAt(p)).elementAt(5).toString());
                     Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                     set = ((Vector)bkprod.elementAt(0)).elementAt(1).toString();
                     setsize=((Vector)bkprod.elementAt(0)).elementAt(2).toString();
                     size = ((Vector)bkprod.elementAt(0)).elementAt(0).toString();
                     dsn = ((Vector)bkprod.elementAt(0)).elementAt(3).toString();
                     //setdesc = ((Vector)bkprod.elementAt(0)).elementAt(5).toString();
                     if(set.equals("")&&setsize.equals(""))
                        siz=size;
                     else
                         siz = set+setsize+size+design+dsn;
                     colour= ((Vector)prodDetailsById.elementAt(p)).elementAt(3).toString();

                     pw.write(i+1+","+prodColName.elementAt(0).toString()+","+prodColName.elementAt(1).toString()+","
                             +prodColName.elementAt(2).toString()+","+prodColName.elementAt(3).toString()+","+
                             prodColName.elementAt(5).toString()+","+prodColName.elementAt(6).toString()+","+
                             //prodColName.elementAt(7).toString()+","+prodColName.elementAt(8).toString()+","+prodColName.elementAt(9).toString()+","+"\r\n");
                             prodColName.elementAt(7).toString()+","+prodColName.elementAt(8).toString()+","+prodColName.elementAt(10).toString()+","+"\r\n");
                     pw.write(",\""+ moNo+"\" ,");  //MONo
                     pw.write("\""+ design+"\" ,");  //Article
                     pw.write("\""+ ((Vector)prodDetailsById.elementAt(p)).elementAt(2)+"\" ,");  //Desc
                     //pw.write("\""+ setdesc+"\" ,");  //Desc //for Eadeco only
                     pw.write("\""+ colour+"\" ,");  //color
                     pw.write("\""+ size+"\" ,"); //size
                     pw.write("\""+ set+"\" ,"); //set
                     pw.write("\""+ setsize+"\" ,"); //setsize
                     pw.write("\""+ dsn+"\" ,"); //designID
                     pw.write("\""+ ((Vector)prodDetailsById.elementAt(p)).elementAt(6)+"\" ,\r\n\r\n"); //orQty

                     prodDetailVec = BTrek.get_empdata().viewbycolor_size(filename, startDt,endDt, moNo,colour,siz,design,String.valueOf(shift_number));

                     pw.write(thruPutColName.elementAt(0).toString()+","+thruPutColName.elementAt(1).toString()+","+thruPutColName.elementAt(2).toString()
                           +","+thruPutColName.elementAt(3).toString()+","+thruPutColName.elementAt(4).toString()+","+thruPutColName.elementAt(5).toString()
                           +","+thruPutColName.elementAt(6).toString()+","+thruPutColName.elementAt(7).toString()+","+thruPutColName.elementAt(8).toString()
                           +","+thruPutColName.elementAt(9).toString()+","+thruPutColName.elementAt(10).toString()+","+thruPutColName.elementAt(11).toString()
                           +","+BTrek.getOpProdSummary().colNameVec.elementAt(0).toString()
                           +","+BTrek.getOpProdSummary().colNameVec.elementAt(1).toString()+","+BTrek.getOpProdSummary().colNameVec.elementAt(2).toString()
                           +","+BTrek.getOpProdSummary().colNameVec.elementAt(3).toString()+","+BTrek.getOpProdSummary().colNameVec.elementAt(4).toString()
                           +","+BTrek.getOpProdSummary().getEmpProd().colNameVec.elementAt(10).toString()+","+BTrek.getOpProdSummary().getEmpProd().colNameVec.elementAt(11).toString()
                           +","+BTrek.getOpProdSummary().getEmpProd().colNameVec.elementAt(12).toString()+"\r\n");

                   for(int v=0; v < prodDetailVec.size(); v++)
                     {
                        Vector rowProdDetailVec = (Vector)prodDetailVec.elementAt(v);
                        String opcod = rowProdDetailVec.elementAt(0).toString();

                        int amtProd=Integer.parseInt(rowProdDetailVec.elementAt(1).toString());
                        float wrkduration = Float.parseFloat(rowProdDetailVec.elementAt(2).toString()); //in seconds

                        float actTime = wrkduration/60; 
                        float actTimePerUnit = actTime/(float)(amtProd); //in minutes

                        psretriveOpDetail.setString(1, opcod);
//                        Vector opCodeDescVec = BTrek.getMasterDB().preQueryToVector(psretriveOpDetail);
//                        String opCodeDesc = ((Vector)(opCodeDescVec.elementAt(0))).elementAt(0).toString();//desc
//                        Float stdPcRate = new Float(((Vector)(opCodeDescVec.elementAt(0))).elementAt(1).toString());//piecerate
//                        Float stdTimePerUnit = new Float(((Vector)(opCodeDescVec.elementAt(0))).elementAt(2).toString());//sam value
                        String opCodeDesc; float stdPcRate,stdTimePerUnit;
                        opCodeDesc="";
                        stdPcRate=stdTimePerUnit=0;
                        
                        //opCodeDesc=rowProdDetailVec.elementAt(3).toString();
                         if(!rowProdDetailVec.elementAt(3).toString().isEmpty())
                                opCodeDesc = rowProdDetailVec.elementAt(3).toString();
                         
                        stdPcRate =new Float(rowProdDetailVec.elementAt(4).toString());
                        stdTimePerUnit = new Float(rowProdDetailVec.elementAt(5).toString());
                        float costPerUnit = (stdPcRate*actTimePerUnit)/stdTimePerUnit;
                        if(stdTimePerUnit<=0)
                        {
                            costPerUnit=0;
                        }
                        float execes = (costPerUnit-stdPcRate);

                        if(execes<0)
                        {
                            execes=0;
                        }
                        float eff = (stdTimePerUnit/actTimePerUnit) * 100;

                        if(actTimePerUnit<=0)
                        {
                            eff=0;
                        }
                        empNum =  BTrek.get_empdata().viewbycolor_size_countemp(filename, startDt,endDt, moNo,colour,siz,design,opcod);
                        int noOfEmp=empNum.size();
                        float amt = stdPcRate*amtProd;
                        pw.write("\""+(v+1)+"\"");
                        pw.write(",\""+opcod+"\" ,");
                        pw.write("\""+opCodeDesc+"\" ,");
                        pw.write("\""+new Integer(amtProd)+"\" ,");
                        pw.write("\""+BTrek.getDecimalConvert().SAMDecimal(amt)+"\" ,");
                        pw.write("\""+BTrek.getDecimalConvert().SAMDecimal(stdTimePerUnit)+"\" ,");
                        pw.write("\""+BTrek.getDecimalConvert().SAMDecimal(actTimePerUnit)+"\" ,");
                        pw.write("\""+BTrek.getDecimalConvert().DecimalLimit(eff,1)+"\" ,");
                        pw.write("\""+BTrek.getDecimalConvert().PieceRateDecimal(stdPcRate)+"\" ,");
                        pw.write("\""+BTrek.getDecimalConvert().SAMDecimal(costPerUnit)+"\" ,");
                        pw.write("\""+BTrek.getDecimalConvert().NormalDecimal(String.valueOf(execes))+"\" ,");
                        pw.write("\""+noOfEmp+"\" ,");
                        
                       // psGetSAM.setString(1, opcod);

                        //Vector getSAMVec = BTrek.getMasterDB().preQueryToVector(psGetSAM);
                        float sam = stdTimePerUnit;//Float.parseFloat(getSAMVec.elementAt(0).toString());
                        float stdProdRate = 60/sam;

                        getEmpDetailsVec=  BTrek.get_empdata().viewbycolor_size_oppEff(filename, startDt,endDt, 
                                moNo,colour,siz,opcod,shift_number );
                        
                        int empCount=0;
                        for(int emp=0; emp < getEmpDetailsVec.size(); emp++)
                        {
                          Vector empRow = (Vector)getEmpDetailsVec.elementAt(emp);
                          String empID = empRow.elementAt(0).toString();

                          psGetEmpName.setString(1,empID);

                          Vector getEmpNameVec = BTrek.getMasterDB().preQueryToVector(psGetEmpName);
                          String empName = "";

                          if(getEmpNameVec != null && getEmpNameVec.size() != 0)
                          {
                              empName= getEmpNameVec.elementAt(0).toString();
                          }
                          Integer prodAmt = new Integer(empRow.elementAt(1).toString());
                          Integer totTime = new Integer(empRow.elementAt(2).toString());

                          float ProdRatePerHr = (prodAmt.floatValue() * 3600)/totTime.floatValue(); //get the actual average of the sum
                          float AvgEffi = (ProdRatePerHr * 100)/stdProdRate; //calc eff%

                          getEmpAmtDetails =  BTrek.get_empdata().viewbycolor_size_empProSummary(filename, startDt,endDt, 
                               moNo,colour,siz,opcod,empID);
                          
                          int totNormAmt,totOTAmt,GrTotal,Shift,piecesCnt;
                          totOTAmt=0;totNormAmt=0;
                          
                          for(int m=0;m<getEmpAmtDetails.size();m++)
                          {
                             Vector getEmpRow=(Vector)getEmpAmtDetails.elementAt(m);
                             Shift=Integer.parseInt(getEmpRow.elementAt(1).toString());
                             piecesCnt= new Integer(getEmpRow.elementAt(8).toString());
                             if(Shift>=100)
                             {
                                 totOTAmt+=piecesCnt;
                             }
                             if(Shift<100) 
                             {
                                 totNormAmt+=piecesCnt;
                             }
                          }
                           GrTotal=totOTAmt+totNormAmt;
                           if(getEmpDetailsVec.size()>1)
                           {
                               if(empCount>0)
                               {
                                   pw.write(", , , , , , , , , , , ,");
                               }
                               pw.write("\""+empID+"\"   ,");
                               pw.write("\""+empName+"\" ,");
                               pw.write("\""+BTrek.getDecimalConvert().PieceRateDecimal(ProdRatePerHr)+"\"  ,");
                               pw.write("\""+prodAmt+"\" ,");
                               pw.write("\""+BTrek.getDecimalConvert().DecimalLimit(AvgEffi,1)+"\"  ,");
                               pw.write("\""+totNormAmt+"\" ,");
                               pw.write("\""+totOTAmt+"\" ,");
                               pw.write("\""+GrTotal+"\" ,\r\n");
                               empCount++;
                           }
                           else
                           {
                               pw.write("\""+empID+"\"   ,");
                               pw.write("\""+empName+"\" ,");
                               pw.write("\""+BTrek.getDecimalConvert().PieceRateDecimal(ProdRatePerHr)+"\"  ,");
                               pw.write("\""+prodAmt+"\" ,");
                               pw.write("\""+BTrek.getDecimalConvert().DecimalLimit(AvgEffi,1)+"\"  ,");
                               pw.write("\""+totNormAmt+"\" ,");
                               pw.write("\""+totOTAmt+"\" ,");
                               pw.write("\""+GrTotal+"\" ,\r\n");
                           }
                        }
                     }
                      pw.write("\r\n\r\n\r\n");
                 }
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
    public void selectDate(){
        java.util.Date startDate = null;
        //java.util.Date endDate = null;
        GregorianCalendar calTmp = new GregorianCalendar();
            
            //clear th
            //opListVec.clear();
            //empNumVec.clear();
            // loop through each selected date
        for(int j=0; j < prodDateSelVec.size(); j++){
            Vector dateRow = (Vector)prodDateSelVec.elementAt(j);
            startDate = (java.util.Date)dateRow.elementAt(0);
        //        endDate = (java.util.Date)dateRow.elementAt(1);
            String d = new java.sql.Date(startDate.getTime()).toString();
            String y= d.substring(0, 4);   //get year eg.2013
            String mm= d.substring(5, 7); 
            }
            
    }
    
    public void displayThruPut(){ //Bottom Table
        // -- first get the table information & later generate the graph
        // ------------- creating table --------------------
        thruPutVec.clear();
        generateThruPutData();
        //sort the table data according the design Sequence
        sortTableOrderByDSeq();
	//add the design sequence index
	addDSeqIndex();

        thruPutDataTM = null; //clear before using!
        thruPutDataTM = new MyTableModel(thruPutVec, thruPutColName);
        thruPutTable.setModel(thruPutDataTM);
        String finalqty = "";
        Vector altpos = null;
        for(int i=0;i<thruPutDataTM.getRowCount();i++){
            finalqty = thruPutDataTM.getValueAt(i, 3).toString();
        }
        thruPutTable.setDefaultRenderer(Float.class,
                                        new ProdRateCellRenderer());
        TableColumn tc;
        //adjust the column width
        int [] widthSize = {20,80,200,50,50,70,70,30,70,70,70,30};
        for(int i=0; i < widthSize.length; i++){
            tc = thruPutTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);
            if(i==1){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i==9||i==10)
            {
                 DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                 colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                 tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i==4 || i==5 || i==6 || i ==7||i==8 ){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
        if( (thruPutTable.getRowCount() > lastSelectedThruPutIndex) &&
                (lastSelectedThruPutIndex >= 0) ){
            thruPutTable.setRowSelectionInterval(lastSelectedThruPutIndex, lastSelectedThruPutIndex);
        }
        else{
            lastSelectedThruPutIndex = -1;
        }
    }

    /*************************************************
     * set and clear view selection check box in the MO Table
     *************************************************/

    private void clearViewSelection(){
        for (int i=0; i < curProdTable.getRowCount(); i++){
            curProdTable.setValueAt(new Boolean(false),i,VIEW_OPTION_COLUMN);
        }
        //fresh the throughPut table
        displayThruPut();
    }

    private void setViewSelection(){
        int [] selRow = curProdTable.getSelectedRows();
        for(int i=0; i < selRow.length; i++){
            curProdTable.setValueAt(new Boolean(true),selRow[i],VIEW_OPTION_COLUMN);
        }
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
         hrlyData=false;
        // -- Setup Menu --
        if(source == exitIconButton){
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
            viewProdThruPutAction();
        }
        else if(source == clearButton){
            dateChooserCal.clearAllSelection();
            viewProdThruPutAction();
            displayThruPut();
        }
        else if(source == selectAllButton){
            dateChooserCal.selectWholeMonth();
        }
        else if(source == shiftCB){
            lastChosenCBIndex = shiftCB.getSelectedIndex();
            dateChooserCal.refreshDataNUpdCalView();
        }
        else if(source == viewProdThruPutButton){
            
                //refresh the previous production
               
                EWLUTIL.updCurEWL();
                dateChooserCal.refreshDataNUpdCalView(); //update calendar when there is EWL update
                viewProdThruPutAction();
            
        }
        
        else if(source == generateButton){
            try {
                
                
                
                //refresh the previous production
                Runtime runtime = Runtime.getRuntime();
                HourlyData();
                runtime.exec("cmd /c  D:\\SMC\\BATCH\\hd.bat");
                
            } catch (IOException ex) {
                Logger.getLogger(ProdThruPut.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        
        
        else if(source == viewByDesignJRB ||
                source == combineColorSizeJRB ||
                source == combineColorJRB ||
                source == combineSizeJRB ||
                source == sepColorSizeJRB){
            displayProdByOption();
            displayThruPut(); //refresh the throughPut table after redisplay Production table
        }
        else if(source == clearSelButton){
            clearViewSelection();
        }
        else if(source == selNViewButton){
            setViewSelection();
        }
        else if(source == largeRefreshProdButton){
            //DebugLog("ProdThruPut.java(largeRefreshProdButton),Track 1\n");
            displayThruPut();
            //DebugLog("ProdThruPut.java(largeRefreshProdButton),Track 2\n");
            
            EWLUTIL.movetotxt_bundleRecord(false);
            //DebugLog("ProdThruPut.java(largeRefreshProdButton),Track 3\n");
        }
        else if(source == exportButton)
        {
            exportButton.setEnabled(false); 
            new Thread(new thread1()).start(); //Start the thread
        }
        else if(source == opEffButton)
        {
            
            int selRow = thruPutTable.getSelectedRow();
            int selCurRow = curProdTable.getSelectedRow();
 
            String shiftNum = shiftCB.getSelectedItem().toString();
            String shiftnumber = "";//Integer.parseInt(shiftNum);
            
            if(shiftNum.equals(BTrek.getRBString("AllShift")))
            {
                shiftNum = "%";
                shiftnumber="%";
            }
            else
            {
                shiftnumber = shiftNum;
                shiftNum = shiftNum + '%';
            }
            hrlyData=false;
            
           if(selDateTable.getRowCount()<=1 && thruPutTable.getSelectedRow() >=0 && temp==1)
              hrlyData=true;
           
           int target = GetTarget();

           GetBundleLogTime();
           
           BTrek.getOpProdSummary().setData(thruPutTable.getValueAt(selRow,1).toString(), //OpCode
                                            thruPutTable.getValueAt(selRow,2).toString(), //OpDesc
                                            designEntries,
                                            MONOCOLSIZEVec,
                                            prodDateSelVec,
                                            shiftnumber,
                                            "NEW", curProdTable.getValueAt(selCurRow,2).toString(),(Color)curProdTable.getValueAt(selCurRow,4),hrlyData,target,
                                            curProdTable.getValueAt(selCurRow,1).toString(),GstartDate, GendDate,bundleSDtTime,bundleEDtTime);
           BTrek.getOpProdSummary().showFrame();
        }
        else if(source == printButton){
            int selRow = thruPutTable.getSelectedRow();
            //DebugLog("ProdThruPut.java(printButton),Checking 1\n");
            int selCurRow = curProdTable.getSelectedRow();
            //DebugLog("ProdThruPut.java(printButton),Checking 2\n");
            String shiftNum = shiftCB.getSelectedItem().toString();
            //DebugLog("ProdThruPut.java(printButton),Checking 3\n");
            if(shiftNum.equals(BTrek.getRBString("AllShift"))){
               // DebugLog("ProdThruPut.java(printButton),Checking 4\n");
                shiftNum = "%";
            }
            else{
                //DebugLog("ProdThruPut.java(printButton),Checking 5\n");
                shiftNum = shiftNum + '%';
            }
           hrlyData=false;
           //DebugLog("ProdThruPut.java(printButton),Checking 6\n");
           int target = GetTarget();
           //DebugLog("ProdThruPut.java(printButton),Checking 7\n");
           GetBundleLogTime();
           //DebugLog("ProdThruPut.java(printButton),Checking 8\n");
           if(selDateTable.getRowCount()<=1 && thruPutTable.getSelectedRow() >=0 && temp==1)
              hrlyData=true;
           BTrek.getOpProdSummary().setData(thruPutTable.getValueAt(selRow,1).toString(), //OpCode
                                            thruPutTable.getValueAt(selRow,2).toString(), //OpDesc
                                            designEntries, MONOCOLSIZEVec,prodDateSelVec,shiftNum,"NEW", 
                                            curProdTable.getValueAt(selCurRow,2).toString(),
                                            (Color)curProdTable.getValueAt(selCurRow,4),
                                            hrlyData,target,
                                            curProdTable.getValueAt(selCurRow,1).toString(),GstartDate, GendDate,bundleSDtTime,bundleEDtTime);
           //DebugLog("ProdThruPut.java(printButton),Checking 9\n");
           PrintSMRT.printProduction(printDetailChkB.isSelected());
           //DebugLog("ProdThruPut.java(printButton),Checking 10\n");
        }
        else if(source == ProductionReportSummaryButton)
        {
            if(localVarSumFrame == null){
                localVarSumFrame = new ProductionReportSummary();
            }
            //calculate all variance summary components
            calcVarSum();
            localVarSumFrame.setData(BTrek.getDecimalConvert().PieceRateDecimal(StdCostPerUnit),
            BTrek.getDecimalConvert().SAMDecimal(StdTimePerUnit),
            BTrek.getDecimalConvert().SAMDecimal(ActTimePerUnit),
            BTrek.getDecimalConvert().DecimalLimit(AvgEff,1),
            BTrek.getDecimalConvert().MoneyDecimal(AvgPayPerHr),
            BTrek.getDecimalConvert().MoneyDecimal(TotalCost),//);
            BTrek.getDecimalConvert().MoneyDecimal(Totalcostperunit),
            BTrek.getDecimalConvert().NormalDecimal(String.valueOf(excess)));
            localVarSumFrame.showFrame();
        }
        else if(source == HourlyDataBtn)
        {          
            int selOpRow = thruPutTable.getSelectedRow();
            int selMORow = curProdTable.getSelectedRow();
            String combinesize="";
            if(curProdTable.getValueAt(selMORow,6).toString().equals("")&&curProdTable.getValueAt(selMORow,7).toString().equals(""))
                combinesize= curProdTable.getValueAt(selMORow,5).toString();
            else
                combinesize= curProdTable.getValueAt(selMORow,6).toString()+curProdTable.getValueAt(selMORow,7).toString()+
                            curProdTable.getValueAt(selMORow,5).toString()+curProdTable.getValueAt(selMORow,1).toString()+curProdTable.getValueAt(selMORow,8).toString();
                    
            String prodid = curProdTable.getValueAt(selMORow, 0).toString() + curProdTable.getValueAt(selMORow, 3).toString() +combinesize;
                    //curProdTable.getValueAt(selMORow, 5).toString();
            String shiftNum = shiftCB.getSelectedItem().toString();
            
            if(shiftNum.equals(BTrek.getRBString("AllShift")))
            {
                shiftNum = "%";
            }
            else
            {
                shiftNum = shiftNum + "%";
            }

            String mono= curProdTable.getValueAt(selMORow,0).toString();
//            String designCode = curProdTable.getValueAt(selMORow,1).toString();
//            String Color = curProdTable.getValueAt(selMORow,3).toString();
//            String Size = curProdTable.getValueAt(selMORow,5).toString();
            
            String d = new java.sql.Date(GstartDate.getTime()).toString();
            String y= d.substring(0, 4);   //get year eg.2013
            String mm= d.substring(5, 7); 
            String dd= d.substring(8, 10); 
            
            String fName=y+mm+dd; 
//            String filename = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+fName+".txt";

            int target = GetTarget();
            GetBundleLogTime();
            
            BTrek.getEveryHourProdReport().setDataProdReport(thruPutTable.getValueAt(selOpRow,1).toString(),//OpCode
                                             curProdTable.getValueAt(selMORow,0).toString(),//MO
                                             curProdTable.getValueAt(selMORow,1).toString(),//designCode
                                             curProdTable.getValueAt(selMORow,2).toString(),//designDesc
                                             curProdTable.getValueAt(selMORow,3).toString(),//color
                                             (Color)curProdTable.getValueAt(selMORow,4),//RGBL
                                             curProdTable.getValueAt(selMORow,5).toString(),//size
                                             prodid,//prodID
                                             shiftNum,//shift,
                                             String.valueOf(target), //prodtarget
                                             GstartDate,GendDate,bundleSDtTime,bundleEDtTime,
                                             curProdTable.getValueAt(selMORow,6).toString(),
                                             curProdTable.getValueAt(selMORow,7).toString(),
                                             curProdTable.getValueAt(selMORow,8).toString()); 
            
            BTrek.getEveryHourProdReport().showFrame();
        }
    }
    
    private void HourlyData(  )  {
        
         try {
            Vector exportDataVec;
            String size = pmCB.getSelectedItem().toString();
            java.sql.Date hdValue = null;
            hdValue = new java.sql.Date(hdDC.getDate().getTime());
            
            psupdate.setString(1,  size);
            psupdate.setDate(2,  hdValue);
             psupdate.setDate(3,  hdValue);
            exportDataVec = BTrek.getDB().preQueryToVector(psupdate);
          
        } catch (SQLException ex) {
            Logger.getLogger(ProdBalance.class.getName()).log(Level.SEVERE, null, ex);
        }
         
         
   }
         
    public void GetBundleLogTime()
    {
        int selOpRow = thruPutTable.getSelectedRow();
        int selMORow = curProdTable.getSelectedRow();

        String shiftNum = shiftCB.getSelectedItem().toString();
            
        if(shiftNum.equals(BTrek.getRBString("AllShift")))
        {
            shiftNum = "%";
        }
        else
        {
            shiftNum = shiftNum + "%";
        }
        String combinesize="";
        if(curProdTable.getValueAt(selMORow,6).toString().equals("")&&curProdTable.getValueAt(selMORow,7).toString().equals(""))
            combinesize= curProdTable.getValueAt(selMORow,5).toString();
        else
            combinesize= curProdTable.getValueAt(selMORow,6).toString()+curProdTable.getValueAt(selMORow,7).toString()+
                    curProdTable.getValueAt(selMORow,5).toString()+curProdTable.getValueAt(selMORow,1).toString()+curProdTable.getValueAt(selMORow,8).toString();
        String d = new java.sql.Date(GstartDate.getTime()).toString();
        String y= d.substring(0, 4);   //get year eg.2013
        String mm= d.substring(5, 7); 
        String dd= d.substring(8, 10); 

        String mono= curProdTable.getValueAt(selMORow,0).toString();
        String designCode = curProdTable.getValueAt(selMORow,1).toString();
        String Color = curProdTable.getValueAt(selMORow,3).toString();
        String Size = combinesize;//curProdTable.getValueAt(selMORow,5).toString();

        String fName=y+mm+dd;
        String filename = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+fName+".txt";

        String opCode = thruPutTable.getValueAt(selOpRow,1).toString();
        Vector bundleLoginVector = BTrek.get_empdata().GetBundleLoginTime(filename,GstartDate,opCode,mono,Color,Size,designCode,shiftNum);

        Object minBundleLogTime=null; 
        Object maxBundleLogTime=null;

        SimpleDateFormat dateTimeFormat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String minDtInString,maxDtInString ;

        minDtInString=maxDtInString="";

        if(bundleLoginVector != null && bundleLoginVector.size() > 0)
        {
             minBundleLogTime = Collections.min(bundleLoginVector); //get minimum work time
             maxBundleLogTime = Collections.max(bundleLoginVector); //get maximum work time

             minDtInString =minBundleLogTime.toString();
             maxDtInString=maxBundleLogTime.toString();
        }
        try
        {
             if(!minDtInString.equals(""))
              bundleSDtTime=dateTimeFormat.parse(minDtInString);

             if(!maxDtInString.equals(""))
              bundleEDtTime=dateTimeFormat.parse(maxDtInString);
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
        }    
    }
    
    public int GetTarget()
    {
        int selMORow = curProdTable.getSelectedRow();
        String designCode = curProdTable.getValueAt(selMORow,1).toString();
        
        int totPieceCnt = 0;
        int targetValue=0;
        int SumTotalProj = 0;  
        
        int shiftDueDuration = BTrek.getWorkShift().getShiftDueDuration();

        if(!(new java.sql.Date(GstartDate.getTime()).toString().equals(BTrek.getWorkShift().getCurWkDate().toString().trim())))
        {
            for(int i=0; i < thruPutVec.size(); i++)
            {
                Vector thruPutRow = (Vector)thruPutVec.elementAt(i);
                int pieceCnt = Integer.parseInt(thruPutRow.elementAt(3).toString());

                totPieceCnt += pieceCnt;
            }
            if(thruPutVec.size() > 0)
            {  //calc the average
                targetValue = totPieceCnt/thruPutVec.size();
            }
        }
        else
        {
            try
            {
                pscount_record.setString(1, BTrek.getProductionLine());
                pscount_record.setDate(2, BTrek.getWorkShift().getCurWkDate());
                Vec_pscount_record = BTrek.getDB().preQueryToVector(pscount_record);

                targetValue = 0;
                SumTotalProj = 0;  
                //get current time
                GregorianCalendar timeNowCal = new GregorianCalendar();
                java.util.Date curTime_inDate = timeNowCal.getTime();
                long curTime = timeNowCal.getTimeInMillis(); 
                Vector WkInfoVec_record=null;

                for(int i=0; i < thruPutVec.size(); i++)
                {
                    Vector thruPutRow = (Vector)thruPutVec.elementAt(i);
                    int pieceCnt = Integer.parseInt(thruPutRow.elementAt(3).toString());

                    long endTime = 0;
                    long startTime = 0;
                    long duration = 0; //in second

                    for(int vec=0; vec < Vec_pscount_record.size(); vec++)
                    {
                         Vector count_row=(Vector)Vec_pscount_record.elementAt(vec);
                         String vec_opcode = count_row.elementAt(1).toString();

                         if((thruPutRow.elementAt(1).toString()).equals(vec_opcode))
                         {
                             String vec_designcode=count_row.elementAt(0).toString();
                             
                             if(designCode.equals(vec_designcode))
                             {
                                 System.out.println(count_row+", "+thruPutRow.elementAt(1).toString()+", "+count_row.elementAt(2).toString());
                                 startTime = ((Timestamp)count_row.elementAt(2)).getTime();
                                 break;
                             }
                         }
                     }
                    if(startTime != 0)
                    {
                        // start time must not be zero to obtain the right duration
                        duration = (curTime-startTime)/1000;
                    }
                    float prodRatePerMin = 0;
                    float prodRatePerHr = 0;
                    float durationhr = 0;
                    float shiftDueDurationHr = 0;
                    if(duration != 0){
                         durationhr = ((float)duration)/60/60;
                         prodRatePerHr = ((float)pieceCnt)/((float)(durationhr)); //70pcs/12hrs=result
                    }
                    shiftDueDurationHr = (float)shiftDueDuration/60;
                    int intprodRatePerHour = Math.round(prodRatePerHr);

                    int projProd = Math.round(((float)shiftDueDurationHr * intprodRatePerHour)); // 8hrs*resullt
                    int totalProj = pieceCnt + projProd;

                    SumTotalProj = SumTotalProj + totalProj;
                  }
                if(thruPutVec.size() > 0)
                { //calc the average
                    SumTotalProj = SumTotalProj/thruPutVec.size();
                }
                targetValue = SumTotalProj;
            }
            catch(Exception ex)
            {

            }
        }
        return targetValue;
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
            
            
    public class thread1 implements Runnable{
		public void run(){
                    ExportProdData();
		}
    }

    
    public void calcVarSum(){
        //clear old values
        StdCostPerUnit = 0;
        StdTimePerUnit = 0;
        ActTimePerUnit = 0;
        AvgEff = 0;
        AvgPayPerHr = 0;
        TotalCost = 0;
        Totalcostperunit=0;
        excess=0;
        
        try{
            int RecordCnt = thruPutTable.getRowCount();
            for(int i=0; i < RecordCnt; i++){
                float totalAmt = Float.parseFloat(thruPutTable.getValueAt(i,3).toString());
                float Amt_pcsrate = Float.parseFloat(thruPutTable.getValueAt(i,4).toString());
                float stdTime = Float.parseFloat(thruPutTable.getValueAt(i,5).toString());
                float actTime = Float.parseFloat(thruPutTable.getValueAt(i,6).toString());
                float avgEffValue = Float.parseFloat(thruPutTable.getValueAt(i,7).toString());
                float pcsRate = Float.parseFloat(thruPutTable.getValueAt(i,8).toString());
                float costunit = Float.parseFloat(thruPutTable.getValueAt(i,9).toString());//oneclm
                float Texcess = Float.parseFloat(thruPutTable.getValueAt(i,10).toString());
                StdCostPerUnit += pcsRate;
                StdTimePerUnit += stdTime;
                ActTimePerUnit += actTime;
                AvgEff += avgEffValue;
                Totalcostperunit += costunit;
                excess += Texcess;
               
                if(actTime > 0){
	                AvgPayPerHr += (60*pcsRate)/actTime;
                }
                TotalCost += (totalAmt*pcsRate);
            }
            AvgEff = AvgEff/RecordCnt;
        } catch (Exception ex){
            System.out.println(ex);
        }
    }

    public void closeFrame(){
        SMRTMenuBar.CloseOpenedWindows();
        BTrek.removeContent(CurProdPanel);
    }

    private void sortTableOrderByDSeq(){
        Vector curThruPutVec = new Vector();
        //quit if the thruPutVec is empty
        
        if(thruPutVec.size() == 0)
        {
            return;
        }
        
        //find if the selected MO are all of the same design, if so proceed, else quit.
        // -- search through all the table row that have a tick selection
        // -- compare all the design if they are the same.
        
        boolean mismatchFlag = false;
        
        String firstDesignCode = null;
        String curDesignCode = null;
        
        for(int i=0; i < prodInfoVec.size(); i++){
            //check if the row is selected (col 7)
            if(((Boolean)((Vector)prodInfoVec.elementAt(i)).elementAt(VIEW_OPTION_COLUMN)).booleanValue()){
                if(firstDesignCode == null){
                    firstDesignCode = ((Vector)prodInfoVec.elementAt(i)).elementAt(1).toString();
                }
                else{
                    curDesignCode = ((Vector)prodInfoVec.elementAt(i)).elementAt(1).toString();
                    if(!firstDesignCode.equals(curDesignCode)){
                        mismatchFlag = true;
                        break;
                    }
                }
            }
        }
        if(mismatchFlag){ //the selected entries do not share the same design, quit
            return;
        }
	//continue if the design is the same
        String designCodeValue = firstDesignCode;
        //clone the vector
        for(int i=0; i < thruPutVec.size(); i++){
            curThruPutVec.add(thruPutVec.elementAt(i));
        }
        //if the designCode is blank, quit
        if(designCodeValue == ""){
            return;
        }
        Vector dSeqVec = SMCUtility.getDesignSeq2(designCodeValue);
        boolean completeSearchFlag = false;
        //if there is a design sequence to follow
        
        if(dSeqVec.size() > 0)
        {
            thruPutVec.clear(); //clear the existing table data
            
            int dataRowCnt = 0;
            int curRowCnt = 0;
            //search through a matching operation and then add to thruPutVec
            for(int i=0; i < dSeqVec.size(); i++){
            	String curOpCode = ((Vector)dSeqVec.elementAt(i)).elementAt(0).toString();
                dataRowCnt = curThruPutVec.size();
                curRowCnt = 0;
                completeSearchFlag = false;
		boolean matchFound = false; //use to check if a match is found
                //stop the search once the curThruPutVec is empty
                if(dataRowCnt != 0)
                {
		            while(!completeSearchFlag){
		                //search for the opcode of the same name
		                String foundOpCode = ((Vector)curThruPutVec.elementAt(curRowCnt)).elementAt(0).toString();
		                if(curOpCode.equals(foundOpCode)){ //once found add the actual tableData
		                    thruPutVec.add(curThruPutVec.remove(curRowCnt));
		                    completeSearchFlag = true;
		                    matchFound = true;
		                }
		                curRowCnt++;
		                if(curRowCnt == dataRowCnt){
		                    completeSearchFlag = true;
		                }
		            }
                }
                // if match not found
                if(!matchFound)
                {
                	Vector newRow = new Vector();
                	String opDesc = ((Vector)dSeqVec.elementAt(i)).elementAt(1).toString();
                	float PcsRate = Float.parseFloat(((Vector)dSeqVec.elementAt(i)).elementAt(2).toString());						             
                	float SAMValue = Float.parseFloat(((Vector)dSeqVec.elementAt(i)).elementAt(3).toString());
                	newRow.add(curOpCode); //opcode
                	newRow.add(opDesc); //opDesc
                	newRow.add(new Integer(0)); //Amt Prod
                        newRow.add(new Integer(0)); //Amt Prod
                	newRow.add(BTrek.getDecimalConvert().SAMDecimal(SAMValue)); //SAM
                	newRow.add(BTrek.getDecimalConvert().SAMDecimal(0)); //ActualTime
                	newRow.add(BTrek.getDecimalConvert().DecimalLimit(0,0));  //Eff
                	newRow.add(BTrek.getDecimalConvert().PieceRateDecimal(PcsRate));  //Pcs Rate
                        newRow.add(BTrek.getDecimalConvert().PieceRateDecimal(PcsRate));  //Pcs Rate//oneclm
                	newRow.add(new Integer(0));  //Emp cnt                	
                	thruPutVec.add(newRow);
                }
            }
            //System.out.println("----- search Complete ------");
        }
    }

    //-- add the index in the thruPut Vector
    private void addDSeqIndex(){
            int rowCnt = thruPutVec.size();
            for(int i=0; i < rowCnt; i++){
                    Vector curRow = (Vector)thruPutVec.elementAt(i);
                    curRow.insertElementAt(new Integer(i+1),0);
            }		
    }
    /********************************************
     * ListSelectionListenter -- CurProd Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        int selectedRow;
        
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        
        if(le.getValueIsAdjusting()) {
            return;
        }
        if(lsm.isSelectionEmpty()) 
        {
            opEffButton.setEnabled(false);
            HourlyDataBtn.setEnabled(false);
        }
        else 
        {
            if(lsm == thruPutTable.getSelectionModel())
            {
                if(thruPutTable.getSelectedRow() >=0)
                {
                    lastSelectedThruPutIndex = thruPutTable.getSelectedRow();
                    opEffButton.setEnabled(true);
                    
                  //HourlyDataBtn.setEnabled(true);
                    
                    String prod_QTy=thruPutTable.getValueAt(lastSelectedThruPutIndex,3).toString();
                    prodQtytxt.setText(prod_QTy);
                }
                
                if(selDateTable.getRowCount()<=1 && thruPutTable.getSelectedRow() >=0 && temp==1)
                  HourlyDataBtn.setEnabled(true);
                
            }
        }
    }

    /********************************************
     * MouseListenter -- CurProd Table
     *
     ********************************************/

    public void mouseClicked(MouseEvent e)
    {
        Object source = e.getSource();
        if(source == thruPutTable){
            if (e.getClickCount()==2) {
                opEffButton.doClick();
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
            if(!chosenDateTxt.getText().equals("")){ 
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
                    }
                    else{
                        boolean downSearchFlag = true;
                        BProdID = BVec.elementAt(B_Index).toString(); //ProdID
                        while(downSearchFlag){
                            if(A_Count >= AVecSize){
                                //if the AVec as reach the end, just insert into the last row
                                AVec.addElement(BProdID); //insert new row
                                downSearchFlag = false; //stop downSearchLoop
                            }
                            else{
                                //haven't reach the end of the AVec
                                //check if the result opcode is smaller, same or larger
                                AProdID = AVec.elementAt(A_Index).toString(); //ProdID
                                for(int a=0; a < AVec.size(); a++){
                                    String internprodid =  AVec.elementAt(a).toString();
                                    if(BProdID.equals(internprodid))
                                        BProdID = AProdID;
                                }
                                //System.out.println("---------------------------------------------\n"+
                                //"Comparison: BVec:"+BProdID+" ThruPut:"+AProdID);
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
            JOptionPane.showMessageDialog(null, "ProdThruPut: combineDataVector() - "+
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
            JOptionPane.showMessageDialog(null, "ProdThruPut: refreshShiftCB()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    /*************************************************
    * Overload the generic "show()" function for
    * JFrame.  Need to refresh all the database
    * tables as they may have been changed in previous
    * GUI, and clear the form
    *************************************************/
    public void showFrame(){
        dateChooserCal.clearAllSelection();
        EWLUTIL.updCurEWL();
        dateChooserCal.refreshDataNUpdCalView(); //update calendar when there is EWL update
        //reset to refresh tables
        refreshShiftCB();
       
        viewProdThruPutAction();
        clearViewSelection();
        displayThruPut();
    }
    
    // ----  added codes for printing -------------
    public String getTotalDateNShift(){
        return BTrek.getRBString("ProdTotalDateSelected") + ": " + dateCntStr +
               "   " + BTrek.getRBString("From") + " " + startDateStr +
               " "   + BTrek.getRBString("To") + " " + endDateStr +
               "   " + BTrek.getRBString("PCShift") + ": " + workShiftStr;
    }
    
    //select only those rows that are selected
    public Vector getSelProdData(){
	Vector rtnVec = new Vector();     
        temp=0;
        for(int i=0; i < curProdTable.getRowCount(); i++){
            boolean isSelected = ((Boolean)curProdTable.getValueAt(i,11)).booleanValue();
            if(isSelected){
                Vector newRow = new Vector();
                newRow.add(curProdTable.getValueAt(i,0)); //MONo
                newRow.add(curProdTable.getValueAt(i,1)); //Design
                newRow.add(curProdTable.getValueAt(i,2)); //DesignDesc
                newRow.add(curProdTable.getValueAt(i,3)); //color
                newRow.add(curProdTable.getValueAt(i,5)); //size
                newRow.add(curProdTable.getValueAt(i,6)); //set
                newRow.add(curProdTable.getValueAt(i,7)); //setsize
		newRow.add(curProdTable.getValueAt(i,8)); //setsize
                newRow.add(curProdTable.getValueAt(i,10)); //orderQty
                rtnVec.add(newRow);
                temp++;
            }
        }        
        return rtnVec;
	}
    

    public Vector getProdThruPutData(){
        return thruPutDataTM.getAllData();
    }

    public String getStdCostPU(){
        return BTrek.getDecimalConvert().PieceRateDecimal(StdCostPerUnit);
    }

    public String getStdTimePU(){
        return BTrek.getDecimalConvert().SAMDecimal(StdTimePerUnit);
    }

    public String getActTimePU(){
        return BTrek.getDecimalConvert().SAMDecimal(ActTimePerUnit);
    }

    public String getAvgEff(){
        return BTrek.getDecimalConvert().DecimalLimit(AvgEff,1);
        //return BTrek.getDecimalConvert().MoneyDecimal(AvgEff);
    }

    public String getAvgPayPHr(){
        return BTrek.getDecimalConvert().MoneyDecimal(AvgPayPerHr);
    }

    public String getTotalCost(){
        return BTrek.getDecimalConvert().MoneyDecimal(TotalCost);
    }
    public String getTotalCostperUnit(){
        return BTrek.getDecimalConvert().MoneyDecimal(Totalcostperunit);
    }
    public String getTotalExcess(){
        NumberFormat nf = NumberFormat.getInstance();
        nf.setMaximumFractionDigits(3);
        return nf.format(excess);
    }//TotalAmt_pcsrate
    public String getTotalExcessP(){
        return BTrek.getDecimalConvert().MoneyDecimal(excess);
    }
   
     public void GetBundleLogTimePrint(String opCodeValue)
    {
        int selOpRow = thruPutTable.getSelectedRow();
        int selMORow = curProdTable.getSelectedRow();

        String shiftNum = shiftCB.getSelectedItem().toString();
            
        if(shiftNum.equals(BTrek.getRBString("AllShift")))
        {
            shiftNum = "%";
        }
        else
        {
            shiftNum = shiftNum + "%";
        }
        
        String d = new java.sql.Date(GstartDate.getTime()).toString();
        String y= d.substring(0, 4);   //get year eg.2013
        String mm= d.substring(5, 7); 
        String dd= d.substring(8, 10); 

        String mono= curProdTable.getValueAt(selMORow,0).toString();
        String designCode = curProdTable.getValueAt(selMORow,1).toString();
        String Color = curProdTable.getValueAt(selMORow,3).toString();
        String Size = curProdTable.getValueAt(selMORow,5).toString();

        String fName=y+mm+dd; 
        String filename = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+fName+".txt";

        String opCode = opCodeValue;
        Vector bundleLoginVector = BTrek.get_empdata().GetBundleLoginTime(filename,GstartDate,opCode,mono,Color,Size,designCode,shiftNum);

        Object minBundleLogTime=null; 
        Object maxBundleLogTime=null;

        SimpleDateFormat dateTimeFormat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String minDtInString,maxDtInString ;

        minDtInString=maxDtInString="";

        if(bundleLoginVector != null && bundleLoginVector.size() > 0)
        {
             minBundleLogTime = Collections.min(bundleLoginVector); //get minimum work time
             maxBundleLogTime = Collections.max(bundleLoginVector); //get maximum work time

             minDtInString =minBundleLogTime.toString();
             maxDtInString=maxBundleLogTime.toString();
        }
        try
        {
             if(!minDtInString.equals(""))
              bundleSDtTime=dateTimeFormat.parse(minDtInString);

             if(!maxDtInString.equals(""))
              bundleEDtTime=dateTimeFormat.parse(maxDtInString);
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
        }    
    }
    public Vector getThruPutDetailData(){
        Vector rtnVec = new Vector();
	//find the shift number
        String shiftNum = shiftCB.getSelectedItem().toString();
        if(shiftNum.equals(BTrek.getRBString("AllShift"))){
            shiftNum = "%";
        }
        else{
            shiftNum = shiftNum + '%';
        }
        for(int i=0; i < thruPutTable.getRowCount(); i++){
//            BTrek.getOpProdSummary().retrieveNRefresh();
//            Vector detailVec = BTrek.getOpProdSummary().getTableData();
             String opCode=thruPutTable.getValueAt(i,1).toString();
             if(opCode.equals("237200"))
             {
                 int a=1;
             }
            String opdesc=thruPutTable.getValueAt(i,2).toString();
             int selCurRow = curProdTable.getSelectedRow();
            int target = GetTarget();
            GetBundleLogTimePrint(opCode);
             if(selDateTable.getRowCount()<=1 && thruPutTable.getSelectedRow() >=0 && temp==1)
              hrlyData=true;
           
           BTrek.getOpProdSummary().setData(opCode, //OpCode
                                            opdesc, //OpDesc
                                            designEntries, MONOCOLSIZEVec,prodDateSelVec,shiftNum,"NEW", 
                                            curProdTable.getValueAt(selCurRow,2).toString(),
                                            (Color)curProdTable.getValueAt(selCurRow,4),hrlyData,target,
                                            curProdTable.getValueAt(selCurRow,1).toString(),bundleSDtTime,
                                            bundleEDtTime,GstartDate, GendDate);
            
            
            
            Vector detailVec = BTrek.getOpProdSummary().retriveNCalOpEffVector(opCode);
           // Vector totalVec = new Vector();
            for(int j=0; j < detailVec.size(); j++){
            Vector curRowDetailVec = (Vector)detailVec.elementAt(j);
            Vector newRow = new Vector();		
            newRow.add(thruPutTable.getValueAt(i,0)); //opseq
            newRow.add(thruPutTable.getValueAt(i,1)); //opcode
            newRow.add(thruPutTable.getValueAt(i,2)); //opdesc
            newRow.add(thruPutTable.getValueAt(i,3)); //amtProd
            newRow.add(thruPutTable.getValueAt(i,5)); //stdtime/unit
            newRow.add(thruPutTable.getValueAt(i,6)); //acttime/unit
            newRow.add(thruPutTable.getValueAt(i,7)); //eff
            newRow.add(thruPutTable.getValueAt(i,8)); //pcs rate
            newRow.add(thruPutTable.getValueAt(i,9)); //pcs rate//oneclm
            newRow.add(thruPutTable.getValueAt(i,10)); //pcs rate//oneclm
            newRow.add(thruPutTable.getValueAt(i,11));
            for(int k=0; k < 5; k++){
                 newRow.add(curRowDetailVec.elementAt(k)); //empID, empName, AvgUnit/Hr, AmtProd, eff%
                 if(k==3){
                     double amt_prod = Double.parseDouble(curRowDetailVec.elementAt(k).toString())*Double.parseDouble(thruPutTable.getValueAt(i,8).toString());
                     newRow.add(BTrek.getDecimalConvert().SAMDecimal(String.valueOf(amt_prod)));
                 } 
            }
             rtnVec.add(newRow);
             if(j==detailVec.size()-1){
                 Vector newRow1 = new Vector();
                newRow1.add(thruPutTable.getValueAt(i,0)); //opseq
                newRow1.add(thruPutTable.getValueAt(i,1)); //opcode
                newRow1.add(thruPutTable.getValueAt(i,2)); //opdesc
                newRow1.add(thruPutTable.getValueAt(i,3)); //amtProd
                newRow1.add(thruPutTable.getValueAt(i,5)); //stdtime/unit
                newRow1.add(thruPutTable.getValueAt(i,6)); //acttime/unit
                newRow1.add(thruPutTable.getValueAt(i,7)); //eff
                newRow1.add(thruPutTable.getValueAt(i,8)); //pcs rate
                newRow1.add(thruPutTable.getValueAt(i,9)); //pcs rate//oneclm
                newRow1.add(thruPutTable.getValueAt(i,10)); //pcs rate//oneclm
                newRow1.add(thruPutTable.getValueAt(i,11));
                double totalAvg_per=0.0,total_eff=0.0;
                int totalamt=0;
                double totalamt_pcsrate=0.0;
                for(int t=0;t<detailVec.size();t++){
                    totalAvg_per+=Double.parseDouble(((Vector)detailVec.elementAt(t)).elementAt(2).toString());
                    totalamt+=Integer.parseInt(((Vector)detailVec.elementAt(t)).elementAt(3).toString());
                    total_eff+=Double.parseDouble(((Vector)detailVec.elementAt(t)).elementAt(4).toString());
                    double multiple = Double.parseDouble(((Vector)detailVec.elementAt(t)).elementAt(3).toString())*Double.parseDouble(thruPutTable.getValueAt(i,8).toString());
                    totalamt_pcsrate+=multiple;
                }
                newRow1.add(BTrek.getRBString("TotalValue"));
                newRow1.add(detailVec.size());
                newRow1.add(BTrek.getDecimalConvert().SAMDecimal(String.valueOf(totalAvg_per/detailVec.size())));
                newRow1.add(totalamt);
                newRow1.add(BTrek.getDecimalConvert().SAMDecimal(String.valueOf(totalamt_pcsrate)));
                newRow1.add(BTrek.getDecimalConvert().SAMDecimal(String.valueOf(total_eff/detailVec.size())));
                rtnVec.add(newRow1);
             }
            }
        }
        return rtnVec;
    }
}

class ProductionReportSummary extends JFrame
    implements ActionListener, WindowListener {
    JFrame MainFrame;
    JTextField StdCostPerUnitTxt;
    JTextField StdTimePerUnitTxt;
    JTextField ActTimePerUnitTxt;
    JTextField AvgEffTxt;
    JTextField AvgPayPerHrTxt;
    JTextField TotalCostTxt;
    JTextField CostperunitTxt;
    JTextField ExcessTxt;
    JButton closeButton;
    //constructor
    public ProductionReportSummary(){
        super(BTrek.getRBString("PTVarSumTitle"));
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        MainFrame = this;
        createContent();
        pack();
        int frameWidth = MainFrame.getWidth();
        int frameHeight = MainFrame.getHeight();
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
    private void createContent (){
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        StdCostPerUnitTxt = new JTextField();
        StdTimePerUnitTxt = new JTextField();
        ActTimePerUnitTxt = new JTextField();
        AvgEffTxt = new JTextField();
        AvgPayPerHrTxt = new JTextField();
        TotalCostTxt = new JTextField();
        CostperunitTxt= new JTextField();
        ExcessTxt= new JTextField();
        StdCostPerUnitTxt.setEditable(false);
        StdTimePerUnitTxt.setEditable(false);
        ActTimePerUnitTxt.setEditable(false);
        AvgEffTxt.setEditable(false);
        AvgPayPerHrTxt.setEditable(false);
        TotalCostTxt.setEditable(false);
        CostperunitTxt.setEditable(false);
        ExcessTxt.setEditable(false);
        StdCostPerUnitTxt.setHorizontalAlignment(JTextField.RIGHT);
        StdTimePerUnitTxt.setHorizontalAlignment(JTextField.RIGHT);
        ActTimePerUnitTxt.setHorizontalAlignment(JTextField.RIGHT);
        AvgEffTxt.setHorizontalAlignment(JTextField.RIGHT);
        AvgPayPerHrTxt.setHorizontalAlignment(JTextField.RIGHT);
        TotalCostTxt.setHorizontalAlignment(JTextField.RIGHT);
        CostperunitTxt.setHorizontalAlignment(JTextField.RIGHT);
        ExcessTxt.setHorizontalAlignment(JTextField.RIGHT);
        JPanel bottomButtonBar = ButtonBarFactory.buildRightAlignedBar(closeButton);
        // ---------- assemble all component ----------------
//        FormLayout varianceSumLayout = new FormLayout("10dlu,R:P,4dlu,F:80dlu,4dlu,P, "+
//                                        "10dlu, R:P,4dlu, F:80dlu,10dlu,F:15dlu,4dlu",
//                                        "5dlu,P,4dlu,P,4dlu,P,6dlu,P,5dlu,F:15dlu,4dlu");
        
        FormLayout varianceSumLayout = new FormLayout("10dlu,R:P,4dlu,F:80dlu,4dlu,P, "+
                                        "10dlu, R:P,4dlu, F:80dlu,10dlu,F:15dlu,4dlu",
                                        "5dlu,P,4dlu,P,4dlu,P,6dlu,P,5dlu,F:20dlu,4dlu");
        
        PanelBuilder varianceSumBuilder = new PanelBuilder(varianceSumLayout);
        CellConstraints cc = new CellConstraints();
        varianceSumBuilder.addLabel(BTrek.getRBString("PTStdCostPerUnit"), cc.xy(2,2));
        varianceSumBuilder.add(StdCostPerUnitTxt, cc.xy(4,2));
        varianceSumBuilder.addLabel(BTrek.getRBString("PTStdTimePerUnit"), cc.xy(2,4));
        varianceSumBuilder.add(StdTimePerUnitTxt, cc.xy(4,4));
        varianceSumBuilder.addLabel(BTrek.getRBString("TimeMin"), cc.xy(6,4));
        varianceSumBuilder.addLabel(BTrek.getRBString("PTActTimePerUnit"), cc.xy(2,6));
        varianceSumBuilder.add(ActTimePerUnitTxt, cc.xy(4,6));
        varianceSumBuilder.addLabel(BTrek.getRBString("TimeMin"), cc.xy(6,6));
        varianceSumBuilder.addLabel(BTrek.getRBString("PTExcess"), cc.xy(2,8));
        varianceSumBuilder.add(ExcessTxt, cc.xy(4,8));
        varianceSumBuilder.addLabel(BTrek.getRBString("PTAvgEff"), cc.xy(8,2));
        varianceSumBuilder.add(AvgEffTxt, cc.xy(10,2));
        varianceSumBuilder.addLabel(BTrek.getRBString("PTAvgPayPerHr"), cc.xy(8,4));
        varianceSumBuilder.add(AvgPayPerHrTxt, cc.xy(10,4));
        varianceSumBuilder.addLabel(BTrek.getRBString("PTTotalCost"), cc.xy(8,6));
        varianceSumBuilder.add(TotalCostTxt, cc.xy(10,6));
        varianceSumBuilder.addLabel(BTrek.getRBString("PTCostperunit"), cc.xy(8,8));
        varianceSumBuilder.add(CostperunitTxt, cc.xy(10,8));
        varianceSumBuilder.add(bottomButtonBar, cc.xywh(2,10,9,1));
        Container contentPane = MainFrame.getContentPane();
        contentPane.add(varianceSumBuilder.getPanel());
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
    }
    /********************
     * CLOSING FUNCTION
     ********************/
    private void closeFrame(){
      // SMRTMenuBar.CloseOpenedWindows();
        MainFrame.setVisible(false);
        MainFrame.dispose();
    }

    public void setData(String StdCostPU, String StdTimePU,
        String ActTimePU, String AvgEff, String AvgPayPHr, String TotalCost,String TotalCostperUnit,String Excess){
        StdCostPerUnitTxt.setText(StdCostPU);
        StdTimePerUnitTxt.setText(StdTimePU);
        ActTimePerUnitTxt.setText(ActTimePU);
        AvgEffTxt.setText(AvgEff);
        AvgPayPerHrTxt.setText(AvgPayPHr);
        TotalCostTxt.setText(TotalCost);
        CostperunitTxt.setText(TotalCostperUnit);
        ExcessTxt.setText(Excess.toString());
    }

    public void showFrame(){
        MainFrame.show();
        if(MainFrame.getState() == Frame.ICONIFIED){
            MainFrame.setState(Frame.NORMAL);
        }
        MainFrame.toFront();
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
            Logger.getLogger(ProductionReportSummary.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

}


