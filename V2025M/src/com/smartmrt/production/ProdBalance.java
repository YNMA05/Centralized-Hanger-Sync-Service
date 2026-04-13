// $Id: ProdBalance.java,v 1.6 2006/03/15 07:54:02 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: July, 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software
 *********************************************************/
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
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;

import static com.smartmrt.production.ProdBalance.createDisplayFrame;
import static com.smartmrt.production.ProdBalance.psProdSelAllQuery;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jfree.chart.*;
import org.jfree.chart.axis.*;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.*;
import org.jfree.data.category.*;
import java.awt.Toolkit;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import org.jfree.ui.RefineryUtilities;
public class ProdBalance extends JPanel
            implements ActionListener, ListSelectionListener, MouseListener
{
    EDP EDPFrame;
    javax.swing.Timer refreshTimer;
    static final String [] refreshRateValue =
        {"10"+BTrek.getRBString("TimeMin"),
         "1 "+BTrek.getRBString("TimeMin"),
         "30 "+BTrek.getRBString("TimeSec"),
         "10 "+BTrek.getRBString("TimeSec"),
         "5 "+BTrek.getRBString("TimeSec")};

    // ----------- global variables --------
    JPanel ProdBalancePanel;
    SimpleInternalFrame ProdBalanceFrame;
    JButton refreshProdButton;
    JComboBox refreshCB,sizeCB;
    JRadioButton viewByDesignJRB;
    JRadioButton combineColorSizeJRB, combineColorJRB, combineSizeJRB, sepColorSizeJRB;
    ButtonGroup radioGrp;
    JButton largeRefreshProdButton,generateButton;
    JButton opEffButton,viewprodQTY;
    JComboBox shiftCB;
    Calendar currentDate = Calendar.getInstance();
    Date todaydate = new Date();
    SimpleDateFormat formatter = new SimpleDateFormat ("hh:mm:ss a,   EEE dd/MM/yyyy");
    String dateNow = formatter.format(currentDate.getTime());
    Date curWkDate;
    int workShift;
    String extraMsg;
    boolean isHoliday;
    JTextField dueTimeTxt, prodTargetTxt;
    ToolBarButton exitIconButton;
    JTable curProdTable, thruPutTable;
    Toolkit toolkit;

  Timer timer;		  
    JPanel thruPutGraphPane;
    JScrollPane curProdSclPane, thruPutSclPane;
    
    int lastDividerPos = 220;
    static int tableWidth = 100;
    static int tableHeight = 100;
    static int chartWidth = 200;
    static int chartHeight = 100;

    boolean allAboveTarget;
    boolean allBelowTarget;
    boolean aboveFirst;
    boolean belowFirst;
    
    int targetValue;
    double maxValue;
    
    static JFrame displayFrame = null;
    static JLabel displayL;
    ChartPanel chartPane;

    JTextField MOTxt, designCodeTxt, designDescTxt, colorTxt, sizeTxt, orderQtyTxt,amtProd1Txt,amtProd2Txt,balanceTxt,setIDTxt,setsizeTxt,dsnTxt;
    JLabel RGBL,lblAmtProd1,lblAmtProd2,lblOpCode1,lblOpCode2;

    static String COMBINE_STR_VALUE = " - ";
    int VIEW_OPTION_COLUMN = 7;
    int lastChosenCBIndex = 0;
    int lastSelectedThruPutIndex = -1;
    public static int temp;

    String prodIDEntry = null;        //store the chosen prodID
    String designCodeEntry = null;    //store the chosen designCode
    
    // -- database tmp variables ---
    
    Vector prodColName;
    Vector thruPutColName;
DefaultComboBoxModel sizeModel;
  Vector SetIDVec;
  
    Vector prodDataVec;  //used as a tmp vector to store all the production data
    Vector prodInfoVec = new Vector(); // used the store the actual display Vector in the curProdTable

    
    Vector thruPutVec; //used to store the actual display Vector in the thruPutTable
    Vector Vec_pscount_record;
    
    String prodSelAllQuery = "SELECT P.MONo AS MONO, P.DesignColor AS DSNCOLOR, C.RGB AS RGB,P.SETID,P.SETSIZE,\n" +
                             "P.ARTICLESIZE,MQ.ARTICLEID AS DSNNO, BK.DesignDesc AS DSNDESC,P.DESIGNID, MQ.OrderQtty AS OQTY  "+
                             "FROM ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()
                             +".dbo.Production P, ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.MO M, "
                             +"["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+
                             ".dbo.MOQuantity MQ, ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.Color_DB C, "+
                             "["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.BKPRODUCTION BK "+
                             "WHERE P.MONo=M.MONo AND "+
                             "P.DesignSize=BK.DESIGNSIZE AND MQ.DesignColor=BK.DESIGNCOLOR AND MQ.SIZES=BK.DESIGNSIZE AND P.MONO=BK.MONO AND "+
                             "P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND "+
                             "P.DesignColor=C.Color AND "+
                             "M.STATUS != 'COMP' AND "+
                             "P.ProdID COLLATE DATABASE_DEFAULT IN (SELECT E.ProdID FROM ["+BTrek.getDB().getLocalIP()+"]."+BTrek.getDB().getdbname()+".dbo.Ewl E WHERE E.CurWkDate=?) "+
                             "ORDER BY P.MONo, P.DesignColor, P.DesignSize, M.DesignNo";
    
    String prodid_ewl = "SELECT PRODID,CURWKDATE,PRODLINE,PRODID,CURWKDATE,PRODLINE, "+
                        "CURWKDATE FROM EWL WHERE CURWKDATE=? "+ 
                        "GROUP BY PRODID,CURWKDATE,PRODLINE ";
    
    String empWkInfoQuery_record = "SELECT CAST(MIN(HANGERLOGIN) AS DATETIME) FROM HANGERRECORD " +
                                " WHERE PRODUCTIONLINE=? AND CURWKDATE = ? AND opcode=? AND DESIGNCODE=? ";
    
    String count_record = " SELECT DESIGNCODE,OPCODE, CAST(MIN(HANGERLOGIN) AS DATETIME) FROM HANGERRECORD \n" +
                        " WHERE PRODUCTIONLINE=? AND CURWKDATE = ? \n" +
                        " GROUP BY DESIGNCODE,OPCODE ";
    
    String viewMOProdQuery = "SELECT E.opcode,  SUM( E.PieceCnt), "+
                            "MIN(CAST(E.StartWorkTime AS DATETIME)), "+
                            "SUM(E.WORKDURATION), COUNT(DISTINCT(E.empID)) "+
                            "FROM ["+BTrek.getDB().getLocalIP()+"]."+BTrek.getDB().getdbname()+
                            ".dbo.EWL E inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.DESIGNSEQ OP ON "
                            + " E.CurWkDate=? AND E.ProdLine COLLATE database_default =? "
                            + "inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.PRODUCTION P ON "+ 
                            "E.Shift like ? AND E.PRODID COLLATE database_default = ? AND OP.DESIGNCODE=E.DESIGNCODE COLLATE database_default AND P.PRODID=E.PRODID COLLATE database_default "
                            + " AND OP.OPCODE=E.OPCODE COLLATE database_default AND E.PieceCnt > 0 " +
                            " GROUP BY OP.SEQNO,E.OPCODE ORDER BY OP.SEQNO ASC,E.OpCode  ";
    
   String viewcolorProdQuery = "SELECT E.opcode, SUM(E.PieceCnt), "+ 
                            "MIN(CAST(E.StartWorkTime AS DATETIME)), SUM(E.WORKDURATION), COUNT(DISTINCT(E.empID)) "+
                            "FROM ["+BTrek.getDB().getLocalIP()+"]."+BTrek.getDB().getdbname()+
                            ".dbo.EWL E inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.DESIGNSEQ OP  ON  "+
                            " E.CurWkDate=? AND "
                            + " E.ProdLine COLLATE database_default =? inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.PRODUCTION P ON "
                            + " E.Shift like ? and P.MONO COLLATE database_default =? AND P.DESIGNCOLOR COLLATE database_default =? AND OP.DESIGNCODE=E.DESIGNCODE COLLATE database_default "
                            + " AND E.PRODID COLLATE database_default = P.PRODID AND OP.OPCODE=E.OPCODE COLLATE database_default AND E.PieceCnt > 0  "+
                            " GROUP BY OP.SEQNO,E.OPCODE ORDER BY OP.SEQNO ASC,E.OpCode  ";
    
   String viewsizeProdQuery = "SELECT E.opcode, SUM(E.PieceCnt), "+ 
                            "MIN(CAST(E.StartWorkTime AS DATETIME)), SUM(E.WORKDURATION), COUNT(DISTINCT(E.empID)) "+
                            "FROM ["+BTrek.getDB().getLocalIP()+"]."+BTrek.getDB().getdbname()+
                            ".dbo.EWL E inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.DESIGNSEQ OP  ON  "+
                            " E.CurWkDate=? AND "
                            + " E.ProdLine COLLATE database_default =? inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.PRODUCTION P ON "
                            + " E.Shift like ? and P.MONO COLLATE database_default =? AND P.DESIGNSIZE COLLATE database_default =? AND OP.DESIGNCODE=E.DESIGNCODE COLLATE database_default "
                            + " AND E.PRODID COLLATE database_default = P.PRODID AND OP.OPCODE=E.OPCODE COLLATE database_default AND E.PieceCnt > 0  "+
                            " GROUP BY OP.SEQNO,E.OPCODE ORDER BY OP.SEQNO ASC,E.OpCode  ";
     
   String view_MOProdQuery ="SELECT E.opcode, SUM(E.PieceCnt), "+ 
                            "MIN(CAST(E.StartWorkTime AS DATETIME)), SUM(E.WORKDURATION), COUNT(DISTINCT(E.empID)) "+
                            "FROM ["+BTrek.getDB().getLocalIP()+"]."+BTrek.getDB().getdbname()+
                            ".dbo.EWL E inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.DESIGNSEQ OP  ON  "+
                            " E.CurWkDate =? AND  "
                            + "E.ProdLine COLLATE database_default =? inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.PRODUCTION P ON "
                            + " E.Shift like ? and P.MONO COLLATE database_default =? AND OP.DESIGNCODE=E.DESIGNCODE COLLATE database_default "
                            + " AND E.PRODID COLLATE database_default = P.PRODID AND OP.OPCODE=E.OPCODE COLLATE database_default AND E.PieceCnt > 0  "+
                            " GROUP BY OP.SEQNO,E.OPCODE ORDER BY OP.SEQNO ASC,E.OpCode  ";
    
    String viewDesignProdQuery ="SELECT E.opcode, SUM(E.PieceCnt), "+ 
                                "MIN(CAST(E.StartWorkTime AS DATETIME)), SUM(E.WORKDURATION), COUNT(DISTINCT(E.empID)) "+
                                "FROM ["+BTrek.getDB().getLocalIP()+"]."+BTrek.getDB().getdbname()+".dbo.EWL E inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.DESIGNSEQ OP  ON  "+
                                " E.CurWkDate=? AND "
                                + " E.ProdLine COLLATE database_default =? inner join ["+BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.PRODUCTION P ON "
                                + " E.Shift like ? and P.DesignCode COLLATE database_default =? AND OP.DESIGNCODE=E.DESIGNCODE COLLATE database_default "
                                + " AND E.PRODID COLLATE database_default = P.PRODID AND OP.OPCODE=E.OPCODE COLLATE database_default AND E.PieceCnt > 0  "+
                                " GROUP BY OP.SEQNO,E.OPCODE ORDER BY OP.SEQNO ASC,E.OpCode  ";
            
    String currentemp = "SELECT COUNT(DISTINCT(E.empID)) AS CNTEMP "+
                        "FROM EWL E,STATION S,STATIONASSIGN SA WHERE E.CurWkDate=? AND E.ProdLine=? "
                         + "AND E.Shift like ? AND E.PRODID like ? "+ 
                        " AND S.EMPID = E.EMPID "
                         + "AND E.PRODID=SA.PRODID "
                        + "AND SA.OpCode=E.OpCode "
                        + "AND E.PieceCnt > 0 AND E.OPCODE=? "
                        +" AND S.LOGINSTATUS='Y' GROUP BY E.OpCode";
    
    String currentemp_dsn = "SELECT COUNT(DISTINCT(E.empID)) AS CNTEMP "+
                        "FROM EWL E,STATION S,STATIONASSIGN SA WHERE E.CurWkDate=? AND E.ProdLine=? "
                         + "AND E.Shift like ? AND E.DesignCode like ?"+ 
                        " AND S.EMPID = E.EMPID AND SA.STATIONID=S.STATIONID AND E.PRODID=SA.PRODID "
                        + "AND SA.OpCode=E.OpCode AND E.PieceCnt > 0 AND E.OPCODE=? "
                        +" AND S.LOGINSTATUS='Y' GROUP BY E.OpCode";
    
   String stopload ="UPDATE ONLINE_LOCALDB.dbo.STATION SET LOADSTATION= 'N', LOGINSTATUS='N'\n" +
"FROM ONLINE_GLOBALDB.dbo.PRODUCTION P, ONLINE_LOCALDB.dbo.STATION S, ONLINE_LOCALDB.dbo.EWL E,\n" +
"	ONLINE_GLOBALDB.dbo.MOQUANTITY MQ \n" +
"	WHERE S.CURDESIGNCODE  COLLATE DATABASE_DEFAULT =  E.PRODID COLLATE DATABASE_DEFAULT\n" +
"            AND S.CURDESIGNCODE COLLATE DATABASE_DEFAULT =P.PRODID COLLATE DATABASE_DEFAULT\n" +
"    AND E.MONO COLLATE DATABASE_DEFAULT = P.MONO COLLATE DATABASE_DEFAULT\n" +
"	AND E.MONO COLLATE DATABASE_DEFAULT = MQ.MONO COLLATE DATABASE_DEFAULT\n" +
"	AND E.COLOR COLLATE DATABASE_DEFAULT = MQ.DESIGNCOLOR COLLATE DATABASE_DEFAULT\n" +
"AND E.SIZE COLLATE DATABASE_DEFAULT = MQ.SIZES COLLATE DATABASE_DEFAULT\n" +
"	AND E.EMPID COLLATE DATABASE_DEFAULT = S.EMPID COLLATE DATABASE_DEFAULT\n" +
"AND (P.LOADQTY*P.HGNOINDEX) >= MQ.ORDERQTTY " ; 
   
     static String generate = "SELECT distinct DESIGNSIZE FROM ONLINE_LOCALDB.dbo.HANGERRECORD ORDER BY DESIGNSIZE";
      static String update = "UPDATE ONLINE_LOCALDB.dbo.HANGERRECORD SET STATUS='Y' WHERE DESIGNSIZE=?\n" +
"UPDATE ONLINE_LOCALDB.dbo.HANGERRECORD SET STATUS='N' WHERE DESIGNSIZE!=?";
   
    static PreparedStatement psProdSelAllQuery;
    static PreparedStatement psViewMOProdQuery;
    static PreparedStatement psViewDesignProdQuery;
    static PreparedStatement pscurrentemp;
    static PreparedStatement psprodid_ewl;
    static PreparedStatement psviewcolorProdQuery,psviewsizeProdQuery,psview_MOProdQuery,pscurrentemp_dsn;
    static PreparedStatement psempWkInfoQuery_record,pscount_record;
static PreparedStatement psstoploading,psgenerate,psupdate;
    public ProdBalance(){
        super(new BorderLayout());
         
		  toolkit = Toolkit.getDefaultToolkit();
    timer = new Timer();
    
        initPreparedStatement();								  
        prodColName = new Vector();
        prodColName.add(BTrek.getRBString("TCMONo"));
        prodColName.add(BTrek.getRBString("TDsnColor"));
        prodColName.add(" ");
        prodColName.add(BTrek.getRBString("SDBCodeShort"));
        prodColName.add(BTrek.getRBString("SsizeDBCodeShort"));
        prodColName.add(BTrek.getRBString("TArticleSize"));
        prodColName.add(BTrek.getRBString("TCMODesign"));
        prodColName.add(BTrek.getRBString("TCMODesignDescS"));
        prodColName.add("DesignID");
        prodColName.add(BTrek.getRBString("TCNPOrderQty"));
        thruPutColName = new Vector();
        thruPutColName.add(BTrek.getRBString("TCDSDBSeq"));
        thruPutColName.add(BTrek.getRBString("TCProdOpCode"));
        thruPutColName.add(BTrek.getRBString("TCProdAmtProd"));
        thruPutColName.add(BTrek.getRBString("TCProdUnitHr"));
        thruPutColName.add(BTrek.getRBString("TCProdProjProd"));
        thruPutColName.add(BTrek.getRBString("TCProdTotalProj"));
        thruPutColName.add(BTrek.getRBString("TCCPCurEmp"));
        thruPutColName.add(BTrek.getRBString("TCCPReqEmp"));
        thruPutColName.add(BTrek.getRBString("TCCPBalEmp"));

        initPreparedStatement();
        
        UpdateWorkstation();
        ProdBalancePanel = this;
        createDisplayFrame();
        createContent();
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psProdSelAllQuery = BTrek.getDB().getPreStat(prodSelAllQuery);
            psViewMOProdQuery = BTrek.getDB().getPreStat(viewMOProdQuery);
            psViewDesignProdQuery = BTrek.getDB().getPreStat(viewDesignProdQuery);
            pscurrentemp= BTrek.getDB().getPreStat(currentemp);
            psprodid_ewl = BTrek.getDB().getPreStat(prodid_ewl);
            psviewcolorProdQuery= BTrek.getDB().getPreStat(viewcolorProdQuery);
            psviewsizeProdQuery= BTrek.getDB().getPreStat(viewsizeProdQuery);
            psview_MOProdQuery= BTrek.getDB().getPreStat(view_MOProdQuery);
            pscurrentemp_dsn = BTrek.getDB().getPreStat(currentemp_dsn);
            psempWkInfoQuery_record=BTrek.getDB().getPreStat(empWkInfoQuery_record);
            pscount_record=BTrek.getDB().getPreStat(count_record);
			 psstoploading = BTrek.getDB().getPreStat(stopload);
                          psgenerate = BTrek.getDB().getPreStat(generate);
                           psupdate = BTrek.getDB().getPreStat(update);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
	
public static void main(String args[]) {
    
    new ProdBalance();
    
    
  }
						

    private void UpdateWorkstation(){
        try{
            String EwlWorkduration = "UPDATE EWL set workduration = 1 where workduration = 0";
            BTrek.getDB().queryToUpdateDB(EwlWorkduration);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public static  void openDisplayFrame(){
        displayFrame.setVisible(true);
        displayFrame.toFront();
    }

    public static void closeDisplayFrame(){
        displayFrame.toFront();
        displayFrame.setVisible(false);
    }

    public static void setDisplayText(String displayTxt){
        displayL.setText(displayTxt);
        displayFrame.pack();
    }

    public static void createDisplayFrame(){
        try{
            displayFrame = new JFrame(BTrek.getRBString("MenuLoad")+".....");
            displayFrame.setUndecorated(true);
            displayL = new JLabel("");
            FormLayout layout = new FormLayout("10dlu, 180dlu, 10dlu",
                                               "10dlu, P, 10dlu");

            PanelBuilder builder = new PanelBuilder(layout);
            CellConstraints cc = new CellConstraints();
            builder.add(displayL, cc.xy(2,2));
            JPanel mainPanel = new JPanel(new BorderLayout()){
                                   public void paintComponent(Graphics g){
                                       Graphics2D g2 = (Graphics2D)g;
                                       int width = getWidth();
                                       int height = getHeight();
                                       Paint gradientBG = new GradientPaint(0, 0, Color.WHITE,
                                                                            width, height, new Color(220,215,200));
                                       g2.setPaint(gradientBG);
                                       g2.fillRect(0, 0, width, height);
                                       super.paintComponent(g);
                                   }
                               };
            mainPanel.setBorder(new LineBorder(Color.BLACK));
            builder.getPanel().setOpaque(false);  // we promise to paint the entire background
            mainPanel.setOpaque(false);  // we promise to paint the entire background
            mainPanel.add(builder.getPanel(), BorderLayout.CENTER);
            Container contentPane = displayFrame.getContentPane();
            contentPane.add(mainPanel, BorderLayout.CENTER);
            displayFrame.pack();
            int frameWidth = displayFrame.getWidth();
            int frameHeight = displayFrame.getHeight();
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int startX = (screenSize.width - frameWidth)/2;
            int startY = (screenSize.height - frameHeight)/2;
            displayFrame.setBounds(startX, startY, frameWidth, frameHeight);
        } catch (Exception ex){
            System.err.println(ex);
        }
    }
    private void createContent(){
        ProdBalanceFrame = new SimpleInternalFrame(BTrek.getRBString("CPFrameTitle"));
        //create the toolbar for the ProdBalanceFram
        refreshCB = new JComboBox(refreshRateValue);
        refreshCB.setSelectedIndex(4);
        
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("CPClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        
        imagePath = BTrek.getIconPath()+"16x16/refresh2.png";
        icon = new ImageIcon(imagePath);
        refreshProdButton = new JButton(icon);
        refreshProdButton.setToolTipText(BTrek.getRBString("RfViewButton"));
        refreshProdButton.setMargin(new Insets(0,0,0,0));
        refreshProdButton.addActionListener(this);

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(exitIconButton);

        JToolBar ProdBalanceToolbar = new ExtToolBar("ProdBalanceToolBar");
        ProdBalanceToolbar.add(buttonBuilder.getPanel());

        ProdBalanceFrame.setToolBar(ProdBalanceToolbar);
        ProdBalanceFrame.setContent(createProdBalancePanel());

        ProdBalancePanel.add(ProdBalanceFrame, BorderLayout.CENTER);
    }

    private JSplitPane createProdBalancePanel(){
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
        curProdTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        curProdTable.getSelectionModel().addListSelectionListener(this);
        curProdTable.addMouseListener(this);

        curProdSclPane = new JScrollPane(curProdTable);
        curProdSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        curProdSclPane.setBorder(new MatteBorder(0,0,0,1,
                                 Color.LIGHT_GRAY));
        curProdSclPane.getViewport().setBackground(Color.WHITE);
        // ----------- create the view option pane ---------------
        viewByDesignJRB = new JRadioButton(BTrek.getRBString("ProdGrpDesign"));
        viewByDesignJRB.addActionListener(this);
        combineColorSizeJRB = new JRadioButton(BTrek.getRBString("ProdGrpMO"));
        combineColorSizeJRB.addActionListener(this);
        combineColorJRB = new JRadioButton(BTrek.getRBString("ProdGrpColor"));
        combineColorJRB.addActionListener(this);
        combineSizeJRB = new JRadioButton(BTrek.getRBString("ProdGrpSize"));
        combineSizeJRB.addActionListener(this);
        sepColorSizeJRB = new JRadioButton(BTrek.getRBString("ProdAllCS"));
        sepColorSizeJRB.addActionListener(this);

        radioGrp = new ButtonGroup();
        //radioGrp.add(viewByDesignJRB);
       // radioGrp.add(combineColorSizeJRB);
       // radioGrp.add(combineColorJRB);
       // radioGrp.add(combineSizeJRB);
        radioGrp.add(sepColorSizeJRB);
        sepColorSizeJRB.setSelected(true);

        largeRefreshProdButton = new JButton(BTrek.getRBString("UpdViewButton"));
        largeRefreshProdButton.addActionListener(this);
        
        generateButton = new JButton("Generate");
        generateButton.addActionListener(this);

        int numShift = BTrek.getWorkShift().getTotalShift();
        Vector shiftNumVec = new Vector();
        shiftNumVec.add(BTrek.getRBString("AllShift"));
        numShift = 2;
        for(int i=0; i < numShift; i++){
            shiftNumVec.add(String.valueOf(i+1));
        }
        shiftCB = new JComboBox(shiftNumVec);
        shiftCB.addActionListener(this);
        sizeCB = new JComboBox();
        sizeCB.addActionListener(this);
        FormLayout prodForm = new FormLayout("5dlu, R:55dlu, 1dlu, 30dlu ,5dlu",
                                             "2dlu, P, 0dlu, P, 0dlu, P, 0dlu, "+
                                             "P, 0dlu, P, 0dlu, P, 0dlu, P, 0dlu "+
                                             "P, 2dlu, P, 2dlu"
                                            );
        PanelBuilder prodBuilder = new PanelBuilder(prodForm);
        CellConstraints cc = new CellConstraints();
//        prodBuilder.addSeparator(BTrek.getRBString("ProdViewOption"), cc.xywh(2,2,3,1));
//        prodBuilder.add(viewByDesignJRB, cc.xywh(2,4,3,1));
//        prodBuilder.addLabel("<HTML><Strong>"+BTrek.getRBString("ProdGrpWMO")+"</Strong></HTML>", cc.xywh(2,6,3,1));
//        prodBuilder.add(combineColorSizeJRB, cc.xywh(2,8,3,1));
//        prodBuilder.add(combineColorJRB, cc.xywh(2,10,3,1));
//        prodBuilder.add(combineSizeJRB, cc.xywh(2,12,3,1));
        prodBuilder.add(sepColorSizeJRB, cc.xywh(2,8,3,1));
        prodBuilder.add(largeRefreshProdButton, cc.xywh(2,12,3,1));

        prodBuilder.addLabel(BTrek.getRBString("WSShift"), cc.xy(2,10));
        prodBuilder.add(shiftCB, cc.xy(4,10));
         //prodBuilder.add(sizeCB, cc.xywh(2,16,3,1));
         //prodBuilder.add(generateButton, cc.xywh(2,18,3,1));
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
        setIDTxt = new JTextField();
        setsizeTxt= new JTextField();
        dsnTxt= new JTextField();
        MOTxt.setEditable(false);
        designCodeTxt.setEditable(false);
        designDescTxt.setEditable(false);
        colorTxt.setEditable(false);
        sizeTxt.setEditable(false);
        orderQtyTxt.setEditable(false);
        setIDTxt.setEditable(false);
        setsizeTxt.setEditable(false);
          dsnTxt.setEditable(false);
        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);

        FormLayout selectInfoForm = new FormLayout("3dlu, P, 2dlu, 60dlu, 3dlu, "+ //MO
                                    "P, 2dlu, 60dlu, 1dlu, 90dlu, 5dlu, "+ //design
                                    "P, 2dlu, 60dlu, 1dlu, F:14dlu, 5dlu, "+ //color
                                    "P, 2dlu, 60dlu, 5dlu, "+ //size
                                    "P, 2dlu, 45dlu, 5dlu,"+
                                    "P, 2dlu, 45dlu, 5dlu,"+
                                    "P, 2dlu, 45dlu, 5dlu", //orderQty
                                    "5dlu, F:P, 5dlu");
        
        PanelBuilder selectInfoBuilder = new PanelBuilder(selectInfoForm);
        CellConstraints cc = new CellConstraints();
        selectInfoBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        selectInfoBuilder.add(MOTxt, cc.xy(4,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("MODesign"), cc.xy(6,2));
        selectInfoBuilder.add(designCodeTxt, cc.xy(8,2));
        selectInfoBuilder.add(designDescTxt, cc.xy(10,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("TDsnColor"), cc.xy(12,2));
        selectInfoBuilder.add(colorTxt, cc.xy(14,2));
        selectInfoBuilder.add(RGBL, cc.xy(16,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("TArticleSize"), cc.xy(18,2));
        selectInfoBuilder.add(sizeTxt, cc.xy(20,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("NPOrderQty"), cc.xy(22,2));
        selectInfoBuilder.add(orderQtyTxt, cc.xy(24,2));
        selectInfoBuilder.getPanel().setBackground(new Color(220,215,200));
        selectInfoBuilder.add(setIDTxt, cc.xy(28,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("SDBCodeShort"), cc.xy(26,2));
        selectInfoBuilder.add(setsizeTxt, cc.xy(32,2));
        selectInfoBuilder.addLabel(BTrek.getRBString("SsizeDBCodeShort"), cc.xy(30,2));
        //selectInfoBuilder.add(dsnTxt, cc.xy(36,2));
       // selectInfoBuilder.addLabel("DesignID", cc.xy(34,2));

        JLabel prodBelowTargetL = new JLabel(" ");
        JLabel prodAboveTargetL = new JLabel(" ");
        JLabel potProdL = new JLabel(" ");

        prodBelowTargetL.setOpaque(true);
        prodBelowTargetL.setBorder(new LineBorder(Color.GRAY));
        prodBelowTargetL.setBackground(Color.RED);
        prodAboveTargetL.setOpaque(true);
        prodAboveTargetL.setBorder(new LineBorder(Color.GRAY));
        prodAboveTargetL.setBackground(Color.GREEN);
        potProdL.setOpaque(true);
        potProdL.setBorder(new LineBorder(Color.GRAY));
        potProdL.setBackground(Color.YELLOW);

        opEffButton = new JButton(BTrek.getRBString("ProdOpEffButton"));
        opEffButton.addActionListener(this);
        
        viewprodQTY= new JButton(BTrek.getRBString("ViewButton")+" "+BTrek.getRBString("TCgraphAP")+" "+BTrek.getRBString("TCgraphHD"));
        viewprodQTY.addActionListener(this);
        dueTimeTxt = new JTextField();
        dueTimeTxt.setHorizontalAlignment(JTextField.RIGHT);
        dueTimeTxt.setEditable(false);
        prodTargetTxt = new JTextField();
        prodTargetTxt.setHorizontalAlignment(JTextField.RIGHT);
        prodTargetTxt.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e){
                       enterdisplayThrut();

                }});
        
        amtProd1Txt = new JTextField();
        amtProd2Txt = new JTextField();
        balanceTxt = new JTextField();
        
        
        lblAmtProd1 = new JLabel("Production by ");
        lblAmtProd2 = new JLabel("Production by ");
        lblOpCode1 = new JLabel("000000 OpCode");
        lblOpCode2 = new JLabel("000000 OpCode");
        
        
        amtProd1Txt.setEditable(false);
        amtProd2Txt.setEditable(false);
        balanceTxt.setEditable(false);
      
        
//      FormLayout balPaneLayout = new FormLayout("40dlu,4dlu,6dlu,4dlu,40dlu,4dlu,7dlu,4dlu,40dlu,10dlu,50dlu,5dlu", "F:P");
//      PanelBuilder balBuilder = new PanelBuilder(balPaneLayout);
//      balBuilder.add(amtProd1Txt, cc.xy(1,1));
//      balBuilder.addLabel("-", cc.xy(3,1));
//      balBuilder.add(amtProd2Txt, cc.xy(5,1));
//      balBuilder.addLabel("=", cc.xy(7,1));
//      balBuilder.add(balanceTxt, cc.xy(9,1));        
//      balBuilder.getPanel().setBorder(BorderFactory.createEmptyBorder(5,15,6,15));
//      balBuilder.getPanel().setBackground(new Color(220,215,200));
        
        
        FormLayout balPaneLayout = new FormLayout("P,P,4dlu,40dlu,4dlu,6dlu,4dlu,P,P,4dlu,40dlu,4dlu,7dlu,4dlu,40dlu,10dlu,50dlu,5dlu", "F:P");
        PanelBuilder balBuilder = new PanelBuilder(balPaneLayout);
        
        balBuilder.add(lblAmtProd1, cc.xy(1,1));
        balBuilder.add(lblOpCode1, cc.xy(2,1));
        balBuilder.add(amtProd1Txt, cc.xy(4,1));
        balBuilder.addLabel("-", cc.xy(6,1));
        
        balBuilder.add(lblAmtProd2, cc.xy(8,1));
        balBuilder.add(lblOpCode2, cc.xy(9,1));
        balBuilder.add(amtProd2Txt, cc.xy(11,1));
        balBuilder.addLabel("=", cc.xy(13,1));
        balBuilder.add(balanceTxt, cc.xy(15,1));        
        balBuilder.getPanel().setBorder(BorderFactory.createEmptyBorder(5,15,6,15));
        balBuilder.getPanel().setBackground(new Color(220,215,200));
        
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout());
        
        
        
        
        
        FormLayout legendLayout = new FormLayout("10dlu, P, 3dlu, 40dlu, 3dlu, P, 14dlu, P, 3dlu, 45dlu, 10dlu,"+
                                  "P,4dlu, P:G, P,10dlu, "+
                                  "14dlu, 4dlu, P, 10dlu, "+
                                  "14dlu, 4dlu, P, 10dlu, "+
                                  "14dlu, 4dlu, P, 8dlu",
                                  "1dlu, P, 1dlu");
        PanelBuilder legendBuilder = new PanelBuilder(legendLayout);
        legendBuilder.addLabel(BTrek.getRBString("ProdDueTime"), cc.xy(2,2));
        legendBuilder.add(dueTimeTxt, cc.xy(4,2));
        legendBuilder.addLabel(BTrek.getRBString("TimeMin"), cc.xy(6,2));
        legendBuilder.addLabel(BTrek.getRBString("ProdTarget"), cc.xy(8,2));
        legendBuilder.add(prodTargetTxt, cc.xy(10,2));
        legendBuilder.add(opEffButton, cc.xy(12,2));
        legendBuilder.add(viewprodQTY, cc.xy(14,2));
        legendBuilder.addTitle(BTrek.getRBString("Legend")+":", cc.xy(15,2));
        legendBuilder.add(prodBelowTargetL, cc.xy(17,2));
        legendBuilder.addLabel("<HTML>"+BTrek.getRBString("ProdBelowTarget")+"</HTML>", cc.xy(19,2));
        legendBuilder.add(prodAboveTargetL, cc.xy(21,2));
        legendBuilder.addLabel("<HTML>"+BTrek.getRBString("ProdAboveTarget")+"</HTML>", cc.xy(23,2));
        legendBuilder.add(potProdL, cc.xy(25,2));
        legendBuilder.addLabel("<HTML>"+BTrek.getRBString("ProdProjProd")+"</HTML>", cc.xy(27,2));
        legendBuilder.getPanel().setBackground(new Color(220,215,200));
        // ---------- create Prod Table and respective ScrollPane & Graph
        thruPutTable = new JTable();
        ListSelectionModel thruPutSM = thruPutTable.getSelectionModel();
        thruPutSM.addListSelectionListener(this);
        thruPutTable.addMouseListener(this);
        thruPutTable.getTableHeader().setResizingAllowed(false);
        thruPutTable.getTableHeader().setReorderingAllowed(false);
        thruPutTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        thruPutGraphPane = new JPanel(new BorderLayout());
        JPanel graphPane = new JPanel(new BorderLayout());
        graphPane.add(thruPutGraphPane, BorderLayout.NORTH);
        JLabel chartTitle = new JLabel(" "+BTrek.getRBString("CPChartTitle"), SwingConstants.LEADING);
        chartTitle.setPreferredSize(new java.awt.Dimension(chartWidth, 16));

        JPanel thruPutTitlePane = new JPanel(new BorderLayout());
        thruPutTitlePane.add(chartTitle, BorderLayout.EAST);
        thruPutTitlePane.add(thruPutTable.getTableHeader(), BorderLayout.CENTER);
        thruPutTitlePane.setBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY));

        JPanel tableNGraphPane = new JPanel(new BorderLayout());
        tableNGraphPane.add(thruPutTable, BorderLayout.CENTER);
        tableNGraphPane.add(graphPane, BorderLayout.EAST);

        thruPutSclPane = new JScrollPane(tableNGraphPane);
        thruPutSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        thruPutSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        thruPutSclPane.setBorder(new MatteBorder(0,0,1,0,
                                 Color.LIGHT_GRAY));

        thruPutSclPane.getViewport().setBackground(Color.WHITE);

        JPanel entireThruPutPane = new JPanel(new BorderLayout());
        entireThruPutPane.add(thruPutTitlePane, BorderLayout.NORTH);
        entireThruPutPane.add(thruPutSclPane, BorderLayout.CENTER);
        
        p.add(legendBuilder.getPanel(),BorderLayout.NORTH);
        p.add(balBuilder.getPanel(),BorderLayout.SOUTH);
        // ----------- construct the thruput pane ----------------
        thruPutPane.add(selectInfoBuilder.getPanel(), BorderLayout.NORTH);
        thruPutPane.add(entireThruPutPane, BorderLayout.CENTER);
        //thruPutPane.add(legendBuilder.getPanel(), BorderLayout.SOUTH);
        thruPutPane.add(p, BorderLayout.SOUTH);
          
        return thruPutPane;
    }

 private void displayProd(){
        int colorCol = 2;
        String lastprodid="";
        try{
            prodDataVec = new Vector();
            Vector ewl_prod = new Vector();
            psProdSelAllQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
            prodDataVec = BTrek.getDB().preQueryToVector(psProdSelAllQuery);
           // System.out.println(psProdSelAllQuery);
            //System.out.println(prodDataVec);
            // set the color RGB column
            int RGBValue = 0;
            int oqty=0;
            for(int i=0; i < prodDataVec.size(); i++){
               Vector row = (Vector)prodDataVec.elementAt(i);
              
               RGBValue = Integer.parseInt(((Vector)prodDataVec.elementAt(i)).elementAt(colorCol).toString());
               Color newColor = new Color(RGBValue);
                ((Vector)prodDataVec.elementAt(i)).setElementAt(newColor,colorCol);
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayProd()\n"+ ex2, BTrek.getRBString("Message"), 1);
             for(int i=0; i < prodDataVec.size(); i++){
                Vector row = (Vector)prodDataVec.elementAt(i);
                
                row.clear();
                row.add("");
                row.add("");
                row.add("");
                row.add("");
                row.add("");
                row.add("");
                row.add("");
                row.add("");
                row.add("");
                row.add("");
            }
        }
        displayProdByOption();
    }
 
    private void displayProdByOption(){
        Vector tmpVec = (Vector)prodDataVec.clone();
        prodInfoVec.clear();

        if(viewByDesignJRB.isSelected()){
            String curDesignValue = null;
            String prevDesignValue = null;
            Vector newRow = null;
            Vector designVec = new Vector();
            //String old_design ="";
            // find all the design in the production
            for(int i=0; i < tmpVec.size(); i++){
                Vector curRow = (Vector)tmpVec.elementAt(i);
                curDesignValue = curRow.elementAt(6).toString();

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
            //String orderqty="";
            boolean saveDesignName = false;
            //for each design, sum all the orderQty and add to prodInfoVec
            for(int i=0; i < designVec.size(); i++){
                //run through all the production to find each design
                String designCodeValue = designVec.elementAt(i).toString();
                String designNameValue = null;
                for(int j=0; j < tmpVec.size(); j++){
                    Vector curRow = (Vector)tmpVec.elementAt(j);
                    curDesignValue = curRow.elementAt(6).toString();
                    if(designCodeValue.equals(curDesignValue)){
                        if(!saveDesignName){
                            designNameValue = curRow.elementAt(7).toString();
                        }
                        totalOrder += ((Integer)curRow.elementAt(10)).intValue();
                    }
                }
                newRow = new Vector();
                newRow.add(COMBINE_STR_VALUE);
                newRow.add(designCodeValue);
                newRow.add(designNameValue);
                newRow.add(COMBINE_STR_VALUE);
                newRow.add(Color.WHITE);
                newRow.add(COMBINE_STR_VALUE);
                newRow.add(new Integer(totalOrder));
                //add production of the same design
                prodInfoVec.add(newRow);
                totalOrder = 0; // reset the totalOrder
                saveDesignName = false; //reset the designName
            }
        }

        else if(combineColorSizeJRB.isSelected()){
            String curMOValue = null;
            String nextMOValue = null;
            Vector newRow = null;

            int totalOrder = 0;String orderqty="";
            for(int i=0; i < tmpVec.size(); i++){
                Vector curRow = (Vector)tmpVec.elementAt(i);
                curMOValue = curRow.elementAt(0).toString();
                if(i < (tmpVec.size()-1)){
                    Vector nextRow = (Vector)tmpVec.elementAt(i+1);
                    nextMOValue = nextRow.elementAt(0).toString();
                }
                else{
                    nextMOValue = "";
                }
                totalOrder += ((Integer)curRow.elementAt(8)).intValue();
                if(!curMOValue.equals(nextMOValue)){
                    newRow = new Vector();
                    newRow.add(curRow.elementAt(0));
                    newRow.add(COMBINE_STR_VALUE);
                    newRow.add(Color.WHITE);
                    newRow.add(COMBINE_STR_VALUE);
                    newRow.add(curRow.elementAt(6));
                    newRow.add(curRow.elementAt(7));
                    newRow.add(new Integer(totalOrder));
                    //add production of the same MO
                    prodInfoVec.add(newRow);
                    totalOrder = 0; // reset the totalOrder
                }
            }
        }
        else if(combineColorJRB.isSelected()){
            String curMOValue = null;
            String nextMOValue = null;
            String curColorValue = null;
            String nextColorValue = null;
            Vector newRow = null;

            int totalOrder = 0;String orderqty="";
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
                    newRow = new Vector();
                    newRow.add(curRow.elementAt(0));
                    newRow.add(curRow.elementAt(1));
                    newRow.add(curRow.elementAt(2));
                    newRow.add(curRow.elementAt(3));
                    newRow.add(curRow.elementAt(4));
                    newRow.add(COMBINE_STR_VALUE);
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
                newRow.add(COMBINE_STR_VALUE);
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
        }
        contructProdTable();
    }

    private void contructProdTable(){
        int colorCol = 2;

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
        int [] widthSize = {90,100,30,90,90,90,90,210,90,90};
        for(int i=0; i < widthSize.length; i++){
            tc = curProdTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);
        }
    }

    private void generateThruPutData(){
        // first check what kind of view option is chosen and
        // then check the view selection (from checkBox) and save respective prodID query in a vector
        prodIDEntry = null;
        designCodeEntry = null;
        String combinesize="";
        if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
            combinesize= sizeTxt.getText();
        else
            combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
        //generate the prodIDEntries according to the view option
        String prodIDValue = null;
        String mo_txt="", color_txt="",size_tx="";
        if(sepColorSizeJRB.isSelected()){ //only "All Color & Size" to be use for now
            prodIDEntry = MOTxt.getText() + // MO
            colorTxt.getText() + // Color
            combinesize;             //sizeTxt.getText();  // Size
            
            mo_txt=MOTxt.getText();
            color_txt=colorTxt.getText();
            size_tx=combinesize;//sizeTxt.getText();
            
        }
        else if(combineSizeJRB.isSelected()){
            prodIDEntry = MOTxt.getText() + // MO
                          "%"+ // Color
                          combinesize;//sizeTxt.getText();  // Size
            mo_txt=MOTxt.getText();
            size_tx=combinesize;//sizeTxt.getText();
        }
        else if(combineColorJRB.isSelected()){
            prodIDEntry = MOTxt.getText() + // MO
                          colorTxt.getText() + // Color
                          "%"; // Size
            mo_txt=MOTxt.getText();
            color_txt=colorTxt.getText();
            size_tx="%";
        }
        else if(combineColorSizeJRB.isSelected()){
            prodIDEntry = MOTxt.getText() + "%";// MO
            mo_txt=MOTxt.getText();
            color_txt="%";
            size_tx="%";
        }
        else{ //viewByDesignJRB
            designCodeEntry = designCodeTxt.getText();
        }
        //retrive each production option from the database from the prodIDEntry, or designCode
        String shiftNum = shiftCB.getSelectedItem().toString();
        if(shiftNum.equals(BTrek.getRBString("AllShift"))){
            shiftNum = "%";
        }
        else{
            shiftNum = shiftNum+"%";
        }
        try{
            if(designCodeEntry == null){
              if(combineSizeJRB.isSelected()){
                   mo_txt=MOTxt.getText();
                   size_tx=combinesize;//sizeTxt.getText();
                    psviewsizeProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    psviewsizeProdQuery.setString(2, BTrek.getProductionLine());
                    psviewsizeProdQuery.setString(3, shiftNum);
                    psviewsizeProdQuery.setString(4, mo_txt);
                    psviewsizeProdQuery.setString(5, size_tx);
                    thruPutVec = BTrek.getDB().preQueryToVector(psviewsizeProdQuery);
                }
                else if(combineColorJRB.isSelected()){
                    mo_txt=MOTxt.getText();
                    color_txt=colorTxt.getText();
                    size_tx="%";
                    psviewcolorProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    psviewcolorProdQuery.setString(2, BTrek.getProductionLine());
                    psviewcolorProdQuery.setString(3, shiftNum);
                    psviewcolorProdQuery.setString(4, mo_txt);
                    psviewcolorProdQuery.setString(5, color_txt);
                    thruPutVec = BTrek.getDB().preQueryToVector(psviewcolorProdQuery);
                }
                else if(combineColorSizeJRB.isSelected()){
                    mo_txt=MOTxt.getText();
                    color_txt="%";
                    size_tx="%";
                    psview_MOProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    psview_MOProdQuery.setString(2, BTrek.getProductionLine());
                    psview_MOProdQuery.setString(3, shiftNum);
                    psview_MOProdQuery.setString(4, mo_txt);
                    thruPutVec = BTrek.getDB().preQueryToVector(psview_MOProdQuery);
                }else{
                psViewMOProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                psViewMOProdQuery.setString(2, BTrek.getProductionLine());
                psViewMOProdQuery.setString(3, shiftNum);
                psViewMOProdQuery.setString(4, prodIDEntry);
                thruPutVec = BTrek.getDB().preQueryToVector(psViewMOProdQuery);
                }
            }
            else{
                psViewDesignProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                psViewDesignProdQuery.setString(2, BTrek.getProductionLine());
                psViewDesignProdQuery.setString(3, shiftNum);
                psViewDesignProdQuery.setString(4, designCodeEntry);
                thruPutVec = BTrek.getDB().preQueryToVector(psViewDesignProdQuery);
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"ProdBalance: generateThruPutData() - "+
                                          "retrive data from database.\n"+ex2, BTrek.getRBString("Message"), 1);
        }
        // retrive and calculate the production rate and projected production
        try{
            // first the average production - if no target is set at begining
            targetValue = 0;
            int SumTotalProj = 0;  
            //get duration time (in minute)
            int shiftDueDuration = BTrek.getWorkShift().getShiftDueDuration();
            //get current time
            GregorianCalendar timeNowCal = new GregorianCalendar();
            java.util.Date curTime_inDate = timeNowCal.getTime();
            long curTime = timeNowCal.getTimeInMillis(); 
            Vector WkInfoVec_record=null;
            
            for(int i=0; i < thruPutVec.size(); i++){
                Vector thruPutRow = (Vector)thruPutVec.elementAt(i);
                int pieceCnt = Integer.parseInt(thruPutRow.elementAt(1).toString());
                
                long endTime = 0;
                long startTime = 0;
                long duration = 0; //in second
                
                for(int vec=0; vec < Vec_pscount_record.size(); vec++){
                     Vector count_row=(Vector)Vec_pscount_record.elementAt(vec);
                     String vec_opcode = count_row.elementAt(1).toString();
                     if((thruPutRow.elementAt(0).toString()).equals(vec_opcode)){
                         String vec_designcode=count_row.elementAt(0).toString();
                         if((designCodeTxt.getText()).equals(vec_designcode)){
                             System.out.println(count_row+", "+thruPutRow.elementAt(0).toString()+", "+count_row.elementAt(2).toString());
                                startTime = ((Timestamp)count_row.elementAt(2)).getTime();
                             break;
                         }
                     }
                 }
                    if(startTime != 0){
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
            if(thruPutVec.size() > 0){ //calc the average
                SumTotalProj = SumTotalProj/thruPutVec.size();
            }
            
            if(prodTargetTxt.getText().trim().equals(""))
            {
                targetValue = SumTotalProj;
            }
            else
            {
                try
                {
                    targetValue = SumTotalProj;
                } 
                catch (Exception ex)
                {
                    targetValue = SumTotalProj;
                }
            }
            if(SumTotalProj == 0){
                prodTargetTxt.setText("");
            }
            else{
               prodTargetTxt.setText(String.valueOf(targetValue));
            }
            dueTimeTxt.setText(String.valueOf(shiftDueDuration));
            
                for(int i=0; i < thruPutVec.size(); i++)
                {
                Vector thruPutRow = (Vector)thruPutVec.elementAt(i);
                String opCodeValue = thruPutRow.elementAt(0).toString();
                int pieceCnt = Integer.parseInt(thruPutRow.elementAt(1).toString());
                
                long endTime = 0;
                long startTime = 0;
                 for(int vec=0; vec < Vec_pscount_record.size(); vec++){
                     Vector count_row=(Vector)Vec_pscount_record.elementAt(vec);
                     String vec_opcode = count_row.elementAt(1).toString();
                     if((thruPutRow.elementAt(0).toString()).equals(vec_opcode)){
                         String vec_designcode=count_row.elementAt(0).toString();
                         if((designCodeTxt.getText()).equals(vec_designcode)){
                                startTime = ((Timestamp)count_row.elementAt(2)).getTime();
                             break;
                         }
                     }
                 }
                long duration = 0; //in second
                if(startTime != 0){
                    // start time must not be zero to obtain the right duration
                    duration = (curTime-startTime)/1000;
                }
                int empCnt = Integer.parseInt(thruPutRow.elementAt(4).toString());
                float prodRatePerMin = 0;
                float durationhr = 0;
                float prodRatePerHr = 0;
                float shiftDueDurationHr = 0;
                if(duration != 0){
                durationhr = ((float)duration)/60/60;   
                prodRatePerHr = ((float)pieceCnt)/((float)(durationhr));
                }
                int intprodRatePerHour = Math.round(prodRatePerHr);
                shiftDueDurationHr = (float)shiftDueDuration/60;
                int projProd = Math.round(((float)shiftDueDurationHr * intprodRatePerHour));
                int totalProj = pieceCnt + projProd;
                int cur_emp=0;
                if(designCodeEntry == null){
                    pscurrentemp.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    pscurrentemp.setString(2, BTrek.getProductionLine());
                    pscurrentemp.setString(3, shiftNum);
                    pscurrentemp.setString(4, prodIDEntry);
                    pscurrentemp.setString(5, opCodeValue);
                    ResultSet curemp= pscurrentemp.executeQuery();
                    while(curemp.next()){
                        cur_emp = Integer.parseInt(curemp.getString("CNTEMP"));
                    }curemp.close();
                }else{
                    pscurrentemp_dsn.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    pscurrentemp_dsn.setString(2, BTrek.getProductionLine());
                    pscurrentemp_dsn.setString(3, shiftNum);
                    pscurrentemp_dsn.setString(4, designCodeEntry);
                    pscurrentemp_dsn.setString(5, opCodeValue);
                    ResultSet curemp= pscurrentemp_dsn.executeQuery();
                    while(curemp.next()){
                        cur_emp = Integer.parseInt(curemp.getString("CNTEMP"));
                    }curemp.close();
                }
                //currentemp_dsn
                if(cur_emp==0)
                {cur_emp=0;}

                // calculate number of emp to make the production balanc
                // balEmp = target / amt produced by one person during the work duration
                float balEmp = 0;
                float reqEmp = 0;
                if(empCnt > 0 && duration > 0 && prodRatePerHr > 0 && projProd > 0&& cur_emp > 0){
                    reqEmp = (Integer.parseInt(prodTargetTxt.getText())-pieceCnt)/(projProd/(float)cur_emp);
                     balEmp = reqEmp - (float)cur_emp;
                }
                
                if(projProd <= 0){
                    reqEmp = cur_emp; 
                    balEmp = reqEmp - (float)cur_emp;
                }
                //remove old value and insert new set of values
                thruPutRow.clear();
                thruPutRow.add(opCodeValue);
                thruPutRow.add(new Integer(pieceCnt));
                thruPutRow.add(new Integer(intprodRatePerHour));
                thruPutRow.add(new Integer(projProd));
                thruPutRow.add(new Integer(totalProj));
                thruPutRow.add(new Integer(cur_emp));
                thruPutRow.add(new Float(reqEmp));
                thruPutRow.add(new Float(balEmp));
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, "ProdBalance: generateThruPutData() - "+
                                          "retriving OpDesc and calculate Projection production.\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void enterProdTarget(){
        // first check what kind of view option is chosen and
        // then check the view selection (from checkBox) and save respective prodID query in a vector
        prodIDEntry = null;
        designCodeEntry = null;
        //generate the prodIDEntries according to the view option
        String prodIDValue = null;
        String mo_txt="", color_txt="",size_tx="";
        if(sepColorSizeJRB.isSelected()){
            prodIDEntry = MOTxt.getText() + // MO
                          colorTxt.getText() + // Color
                          sizeTxt.getText();  // Size
            mo_txt=MOTxt.getText();
            color_txt=colorTxt.getText();
            size_tx=sizeTxt.getText();
            
        }
        else if(combineSizeJRB.isSelected()){
            prodIDEntry = MOTxt.getText() + // MO
                          "%"+ // Color
                          sizeTxt.getText();  // Size
            mo_txt=MOTxt.getText();
            size_tx=sizeTxt.getText();
        }
        else if(combineColorJRB.isSelected()){
            prodIDEntry = MOTxt.getText() + // MO
                          colorTxt.getText() + // Color
                          "%"; // Size
            mo_txt=MOTxt.getText();
            color_txt=colorTxt.getText();
            size_tx="%";
        }
        else if(combineColorSizeJRB.isSelected()){
            prodIDEntry = MOTxt.getText() + "%";// MO
            mo_txt=MOTxt.getText();
            color_txt="%";
            size_tx="%";
        }
        else{ 
            designCodeEntry = designCodeTxt.getText();
        }
        //System.out.println("\n\n ************ ProdID Entries: \n"+prodIDEntry);
        //retrive each production option from the database from the prodIDEntry, or designCode
        String shiftNum = shiftCB.getSelectedItem().toString();
        if(shiftNum.equals(BTrek.getRBString("AllShift"))){
            shiftNum = "%";
        }
        else{
            shiftNum = shiftNum+"%";
        }
        try{
            if(designCodeEntry == null){
              if(combineSizeJRB.isSelected()){
                    mo_txt=MOTxt.getText();
                    size_tx=sizeTxt.getText();
                    psviewsizeProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    psviewsizeProdQuery.setString(2, BTrek.getProductionLine());
                    psviewsizeProdQuery.setString(3, shiftNum);
                    psviewsizeProdQuery.setString(4, mo_txt);
                    psviewsizeProdQuery.setString(5, size_tx);
                    thruPutVec = BTrek.getDB().preQueryToVector(psviewsizeProdQuery);
                }
                else if(combineColorJRB.isSelected()){
                    mo_txt=MOTxt.getText();
                    color_txt=colorTxt.getText();
                    size_tx="%";
                    psviewcolorProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    psviewcolorProdQuery.setString(2, BTrek.getProductionLine());
                    psviewcolorProdQuery.setString(3, shiftNum);
                    psviewcolorProdQuery.setString(4, mo_txt);
                    psviewcolorProdQuery.setString(5, color_txt);                       
                    thruPutVec = BTrek.getDB().preQueryToVector(psviewcolorProdQuery);
                }
                else if(combineColorSizeJRB.isSelected()){
                    mo_txt=MOTxt.getText();
                    color_txt="%";
                    size_tx="%";
                    psview_MOProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    psview_MOProdQuery.setString(2, BTrek.getProductionLine());
                    psview_MOProdQuery.setString(3, shiftNum);
                    psview_MOProdQuery.setString(4, mo_txt);
                    thruPutVec = BTrek.getDB().preQueryToVector(psview_MOProdQuery);
                }else{
                psViewMOProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                psViewMOProdQuery.setString(2, BTrek.getProductionLine());
                psViewMOProdQuery.setString(3, shiftNum);
                psViewMOProdQuery.setString(4, prodIDEntry);
                thruPutVec = BTrek.getDB().preQueryToVector(psViewMOProdQuery);
                }
            }
            else{
                psViewDesignProdQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                psViewDesignProdQuery.setString(2, BTrek.getProductionLine());
                psViewDesignProdQuery.setString(3, shiftNum);
                psViewDesignProdQuery.setString(4, designCodeEntry);
                thruPutVec = BTrek.getDB().preQueryToVector(psViewDesignProdQuery);
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"ProdBalance: mouseenterprodTarget() - "+
                                          "retrive data from database.\n"+ex2, BTrek.getRBString("Message"), 1);
        }
        try{
            targetValue = 0;
            int SumTotalProj = 0;
            int shiftDueDuration = BTrek.getWorkShift().getShiftDueDuration();
            GregorianCalendar timeNowCal = new GregorianCalendar();
            java.util.Date curTime_inDate = timeNowCal.getTime();
            long curTime = timeNowCal.getTimeInMillis(); 
            Vector WkInfoVec_record=null;
              for(int i=0; i < thruPutVec.size(); i++){
                Vector thruPutRow = (Vector)thruPutVec.elementAt(i);
                int pieceCnt = Integer.parseInt(thruPutRow.elementAt(1).toString());
                long endTime = 0;
                long startTime = 0;
                 for(int vec=0; vec < Vec_pscount_record.size(); vec++){
                     Vector count_row=(Vector)Vec_pscount_record.elementAt(vec);
                     String vec_opcode = count_row.elementAt(1).toString();
                     if((thruPutRow.elementAt(0).toString()).equals(vec_opcode)){
                         String vec_designcode=count_row.elementAt(0).toString();
                         if((designCodeTxt.getText()).equals(vec_designcode)){
                                startTime = ((Timestamp)count_row.elementAt(2)).getTime();
                             break;
                         }
                     }
                 }
                long duration = 0; //in second
                if(startTime != 0){
                        // start time must not be zero to obtain the right duration
                        duration = (curTime-startTime)/1000;
                    }
                float prodRatePerMin = 0;
                float prodRatePerHr = 0;
                float durationhr = 0;
                float shiftDueDurationHr = 0;
                if(duration != 0){
                     durationhr = ((float)duration)/60/60;
                     prodRatePerHr = ((float)pieceCnt)/((float)(durationhr));
                }
                shiftDueDurationHr = (float)shiftDueDuration/60;
                int intprodRatePerHour = Math.round(prodRatePerHr);
                int projProd = Math.round(((float)shiftDueDurationHr * intprodRatePerHour));
                int totalProj = pieceCnt + projProd;
                SumTotalProj = SumTotalProj + totalProj;
              }
            if(thruPutVec.size() > 0){ //calc the average
                SumTotalProj = SumTotalProj/thruPutVec.size();
            }
            if(prodTargetTxt.getText().trim().equals("")){
                targetValue = SumTotalProj;
            }
            else{
                try{  
                    targetValue = SumTotalProj;
                } catch (Exception ex){
                    targetValue = SumTotalProj;
                }
            }
            dueTimeTxt.setText(String.valueOf(shiftDueDuration));
             for(int i=0; i < thruPutVec.size(); i++){
                Vector thruPutRow = (Vector)thruPutVec.elementAt(i);
                String opCodeValue = thruPutRow.elementAt(0).toString();
                int pieceCnt = Integer.parseInt(thruPutRow.elementAt(1).toString());
                long endTime = 0;
                long startTime = 0;
                 for(int vec=0; vec < Vec_pscount_record.size(); vec++){
                     Vector count_row=(Vector)Vec_pscount_record.elementAt(vec);
                     String vec_opcode = count_row.elementAt(1).toString();
                     if((thruPutRow.elementAt(0).toString()).equals(vec_opcode)){
                         String vec_designcode=count_row.elementAt(0).toString();
                         if((designCodeTxt.getText()).equals(vec_designcode)){
                                startTime = ((Timestamp)count_row.elementAt(2)).getTime();
                             break;
                         }
                     }
                 }
                long duration = 0; //in second
                if(startTime != 0){
                    // start time must not be zero to obtain the right duration
                    duration = (curTime-startTime)/1000;
                }
                int empCnt = Integer.parseInt(thruPutRow.elementAt(4).toString());
                float prodRatePerMin = 0;
                float durationhr = 0;
                float prodRatePerHr = 0;
                float shiftDueDurationHr = 0;
                if(duration != 0){
                     durationhr = ((float)duration)/60/60; 
                     prodRatePerHr = ((float)pieceCnt)/((float)(durationhr));
                }
                int intprodRatePerHour = Math.round(prodRatePerHr);
                shiftDueDurationHr = (float)shiftDueDuration/60;
                int projProd = Math.round(((float)shiftDueDurationHr * intprodRatePerHour));
                int totalProj = pieceCnt + projProd;
                int cur_emp=0;
                if(designCodeEntry == null){
                    pscurrentemp.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    pscurrentemp.setString(2, BTrek.getProductionLine());
                    pscurrentemp.setString(3, shiftNum);
                    pscurrentemp.setString(4, prodIDEntry);
                    pscurrentemp.setString(5, opCodeValue);
                    ResultSet curemp= pscurrentemp.executeQuery();
                    while(curemp.next()){
                        cur_emp = Integer.parseInt(curemp.getString("CNTEMP"));
                    }curemp.close();
                }else{
                    pscurrentemp_dsn.setDate(1, BTrek.getWorkShift().getCurWkDate());
                    pscurrentemp_dsn.setString(2, BTrek.getProductionLine());
                    pscurrentemp_dsn.setString(3, shiftNum);
                    pscurrentemp_dsn.setString(4, designCodeEntry);
                    pscurrentemp_dsn.setString(5, opCodeValue);
                    ResultSet curemp= pscurrentemp_dsn.executeQuery();
                    while(curemp.next()){
                        cur_emp = Integer.parseInt(curemp.getString("CNTEMP"));
                    }curemp.close();
                }
                //currentemp_dsn
                if(cur_emp==0)
                {cur_emp=0;}
                float balEmp = 0;
                float reqEmp = 0;
                if(empCnt > 0 && duration > 0 && prodRatePerHr > 0 && projProd > 0&& cur_emp > 0){
                    reqEmp = (Integer.parseInt(prodTargetTxt.getText())-pieceCnt)/(projProd/(float)cur_emp);
                     balEmp = reqEmp - (float)cur_emp;
                }
                if(projProd <= 0){
                    reqEmp = cur_emp; 
                    balEmp = reqEmp - (float)cur_emp;
                }
                    //remove old value and insert new set of values
                    thruPutRow.clear();
                    thruPutRow.add(opCodeValue);
                    thruPutRow.add(new Integer(pieceCnt));
                    thruPutRow.add(new Integer(intprodRatePerHour));
                    thruPutRow.add(new Integer(projProd));
                    thruPutRow.add(new Integer(totalProj));
                    thruPutRow.add(new Integer(cur_emp));
                    thruPutRow.add(new Float(reqEmp));
                    thruPutRow.add(new Float(balEmp));
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, "ProdBalance: generateThruPutData() - "+
                                          "retriving OpDesc and calculate Projection production.\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    public void displayThruPut(){
        // -- first get the table information & later generate the graph
        // ------------- creating table --------------------
        int selectedRow = curProdTable.getSelectedRow();
        if(selectedRow < 0){
            clearMODisplay();
        }
        generateThruPutData();
        TraceLog(" Generate Report \n");
        if(thruPutVec == null){
            thruPutVec = new Vector();
        }
        //sort the table data according the design Sequence
        sortTableOrderByDSeq();
        addDSeqIndex();

        MyTableModel thruPutDataTM = new MyTableModel(thruPutVec, thruPutColName);
        thruPutTable.setModel(thruPutDataTM);
        thruPutTable.setDefaultRenderer(Float.class,
                                        new ProdRateCellRenderer());
        TableColumnModel tcm = curProdTable.getColumnModel();
        TableColumn tc;
        Vector redRowVec = new Vector();
        Vector blkRowVec = new Vector();
        for(int i=0; i < thruPutTable.getRowCount(); i++){
            // JOptionPane.showMessageDialog(null,thruPutTable.getValueAt(i, 8).toString());
            if(Float.parseFloat(thruPutTable.getValueAt(i, 8).toString()) >= 1.0){
                redRowVec.add(new Integer(i));
            }
        }
        //adjust the column width
        int [] widthSize = {20,80,80,80,80,80,50,50,50};
        for(int i=0; i < widthSize.length; i++){
            tc = thruPutTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);
            if(i==1){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
            else if(i==2){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                tc.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
            else if(i==3){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                tc.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
        }
        // ----------- creating graph ---------------------
        if(chartPane != null){
            thruPutGraphPane.remove(chartPane); // remove old component
        }
        int totalRow = thruPutTable.getRowCount();
        int tableRowHeight = thruPutTable.getRowHeight();

        int fixHeight = 0;
        if(totalRow == 0){fixHeight = 0;}

        // readjust the chartHeight according to the table row
        chartHeight = (tableRowHeight * totalRow) + fixHeight;
        CategoryDataset dataset = createThruPutDataset();
        JFreeChart chart = createThruPutChart(dataset);
        chartPane = new ChartPanel(chart);
        chartPane.setPreferredSize(new java.awt.Dimension(chartWidth, chartHeight));
        Color darkBlueColor = new Color(51,107,196);
        CategoryPlot plot = chart.getCategoryPlot();
        int gradientWidth = chartWidth + 50;
        Paint p = new GradientPaint(0, 0, darkBlueColor, gradientWidth, 0, Color.white);
        plot.setBackgroundPaint(p);

        thruPutGraphPane.add(chartPane, BorderLayout.NORTH);
        thruPutGraphPane.updateUI();

        if( (thruPutTable.getRowCount() > lastSelectedThruPutIndex) &&
                (lastSelectedThruPutIndex >= 0) ){
            thruPutTable.setRowSelectionInterval(lastSelectedThruPutIndex, lastSelectedThruPutIndex);
        }
        else{
            lastSelectedThruPutIndex = -1;
        }
    }
    private void enterdisplayThrut(){
        // -- first get the table information & later generate the graph
        // ------------- creating table --------------------
        int selectedRow = curProdTable.getSelectedRow();
        if(selectedRow < 0){
            clearMODisplay();
        }
        enterProdTarget();
        if(thruPutVec == null){
            thruPutVec = new Vector();
        }
        //sort the table data according the design Sequence
        sortTableOrderByDSeq();
        addDSeqIndex();

        MyTableModel thruPutDataTM = new MyTableModel(thruPutVec, thruPutColName);
        thruPutTable.setModel(thruPutDataTM);
        //thruPutTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        thruPutTable.setDefaultRenderer(Float.class,
                                        new ProdRateCellRenderer());
        TableColumnModel tcm = curProdTable.getColumnModel();
        TableColumn tc;
        Vector redRowVec = new Vector();
        Vector blkRowVec = new Vector();
        for(int i=0; i < thruPutTable.getRowCount(); i++)
        {
            if(Float.parseFloat(thruPutTable.getValueAt(i, 8).toString()) >= 1.0)
            {
                redRowVec.add(new Integer(i));
            }
        }
        //adjust the column width
        int [] widthSize = {20,80,80,80,80,80,50,50,50};
        for(int i=0; i < widthSize.length; i++){
            tc = thruPutTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);
            
            if(i==1){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
            else if(i==2){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                tc.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
            else if(i==3){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                tc.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
        }
        // ----------- creating graph ---------------------
        if(chartPane != null){
            thruPutGraphPane.remove(chartPane); // remove old component
        }
        int totalRow = thruPutTable.getRowCount();
        int tableRowHeight = thruPutTable.getRowHeight();
        int fixHeight = 0;
        if(totalRow == 0){fixHeight = 0;}
        // readjust the chartHeight according to the table row
        chartHeight = (tableRowHeight * totalRow) + fixHeight;
        CategoryDataset dataset = createThruPutDataset();
        JFreeChart chart = createThruPutChart(dataset);
        chartPane = new ChartPanel(chart);
        chartPane.setPreferredSize(new java.awt.Dimension(chartWidth, chartHeight));
        Color darkBlueColor = new Color(51,107,196);
        CategoryPlot plot = chart.getCategoryPlot();
        int gradientWidth = chartWidth + 50;
        Paint p = new GradientPaint(0, 0, darkBlueColor, gradientWidth, 0, Color.white);
        plot.setBackgroundPaint(p);

        thruPutGraphPane.add(chartPane, BorderLayout.NORTH);
        thruPutGraphPane.updateUI();

        if( (thruPutTable.getRowCount() > lastSelectedThruPutIndex) &&
                (lastSelectedThruPutIndex >= 0) ){
            thruPutTable.setRowSelectionInterval(lastSelectedThruPutIndex, lastSelectedThruPutIndex);
        }
        else{
            lastSelectedThruPutIndex = -1;
        }
    }
    /**
     * Returns a sample dataset.
     *
     * @return The dataset.
     */
    
    private void HourlyData(  )  {
        try {
            Vector exportDataVec;
            String size = sizeCB.getSelectedItem().toString();
            psupdate.setString(1,size);
            psupdate.setString(2,size);
            exportDataVec = BTrek.getDB().preQueryToVector(psupdate);
        } catch (SQLException ex) {
            Logger.getLogger(ProdBalance.class.getName()).log(Level.SEVERE, null, ex);
        }
      
   }
   
  
   //Fiza 230922
private void TraceLog(String strMsg) {
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.

        try {
            FileWriter fw = null; 
            BufferedWriter bw = null; 
            PrintWriter pw = null;
 
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");  
            LocalDateTime now = LocalDateTime.now();
            String strDate = dtf.format(now);
            
            DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");
            String strDateTime = dtf2.format(now);
                        
            // System.out.println(dtf.format(now));
            String strAppDir = System.getProperty("user.dir"); //application directory
            String strFileName = "TraceLog_" + strDate + ".txt";
            //String strDir = strAppDir + "/" + strFileName;
            String strDir = "D:\\" + strFileName;
            Path path = Paths.get(strDir);

            strMsg = strDateTime + "    " + strMsg;
            
            if (Files.notExists(path)) {
                // file is not exist
                fw = new FileWriter(strDir);
                fw.write(strMsg);
                fw.close();
            }
            else{
                fw = new FileWriter(strDir, true); 
                bw = new BufferedWriter(fw); 
                bw.write(strMsg);
                bw.close();

            }
            //System.out.println("Successfully wrote to the file.");
            } 
        catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }

    }
//Fiza 230922
   
   
    private CategoryDataset createThruPutDataset() {
        maxValue = 0;
        allAboveTarget = true;
        allBelowTarget = true;
        aboveFirst = false;
        belowFirst = false;
        // row keys...
        String series1 = BTrek.getRBString("ProdAboveTarget");
        String series2 = BTrek.getRBString("ProdBelowTarget");
        String series3 = BTrek.getRBString("ProdProjProd");
        // column keys...
        int totalRow = thruPutTable.getRowCount();
        int opCodeCol = 1;
        int actualProdCol = 2;
        int projProdCol = 4;
        // create the dataset...
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        String category = null;
        double actualValue = 0;
        double projValue = 0;
        double combineValue = 0;
        try{
            for(int i = 0; i < totalRow; i++){
                category = thruPutTable.getValueAt(i, opCodeCol).toString();
                actualValue = Double.parseDouble(thruPutTable.getValueAt(i, actualProdCol).toString());
                projValue = Double.parseDouble(thruPutTable.getValueAt(i, projProdCol).toString());
                if(actualValue >= (double)targetValue){
                    dataset.addValue(actualValue, series1, category); //actual production
                    allBelowTarget = false;
                    if(i==0){
                        aboveFirst = true;
                    }
                }
                else{
                    dataset.addValue(actualValue, series2, category); //actual production
                    allAboveTarget = false;
                    if(i==0){
                        belowFirst = true;
                    }
                }
                //find the combined value of the actual and projected, and find the overall maximum
                //so that the axis can be set accordingly.
                combineValue = actualValue + projValue;

                if(maxValue < combineValue){
                    maxValue = combineValue;
                }
            }
            for(int i = 0; i < totalRow; i++){
                category = thruPutTable.getValueAt(i, opCodeCol).toString();
                projValue = Double.parseDouble(thruPutTable.getValueAt(i, projProdCol).toString());
                dataset.addValue(projValue, series3, category); //projected production
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        return dataset;
    }
    /**
     * Starting point for the demonstration application.
     *
     * @param args ignored.
     */
    private JFreeChart createThruPutChart(CategoryDataset dataset) {
        JFreeChart chart = ChartFactory.createStackedBarChart(null, // chart title
                           null, // domain axis label
                           null, // range axis label
                           dataset,     // data
                           PlotOrientation.HORIZONTAL,
                           false,  // include legend
                           true,  // tooltips?
                           false); // URLs?

        // NOW DO SOME OPTIONAL CUSTOMISATION OF THE CHART...
        // set the background color for the chart...
        chart.setBackgroundPaint(UIManager.getColor("Button.background"));
        // get a reference to the plot for further customisation...
        CategoryPlot plot = chart.getCategoryPlot();
        // set the range axis to display integers only...
        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        // disable bar outlines...
        BarRenderer renderer = (BarRenderer)plot.getRenderer();
        ValueAxis value_axis = plot.getRangeAxis();
        CategoryAxis cat_axis = plot.getDomainAxis();
        value_axis.setTickLabelsVisible(false);
        value_axis.setTickMarkInsideLength(0);
        value_axis.setTickMarkOutsideLength(0);
        cat_axis.setTickLabelsVisible(false);
        cat_axis.setTickMarkInsideLength(0);
        cat_axis.setTickMarkOutsideLength(0);

        double lowerMarginSize = 0;
        double upperMarginSize = 0;
        double catMarginSize = 0.2;
        double itemMarginSize = 0.2;

        cat_axis.setLowerMargin(lowerMarginSize);
        cat_axis.setUpperMargin(upperMarginSize);
        cat_axis.setCategoryMargin(catMarginSize);
        renderer.setItemMargin(itemMarginSize);

        Color grp0Color = null;
        Color grp1Color = null;
        Color grp2Color = null;

        Color underTargetColor = Color.RED;
        Color overTargetColor = Color.GREEN;
        Color projectedColor = Color.YELLOW;
        Color unusedColor = Color.GRAY;

        if(allAboveTarget){
            grp0Color = overTargetColor;
            grp1Color = projectedColor;
            grp2Color = unusedColor;
        }
        else if(allBelowTarget){
            grp0Color = underTargetColor;
            grp1Color = projectedColor;
            grp2Color = unusedColor;
        }
        else if(aboveFirst){
            grp0Color = overTargetColor;
            grp1Color = underTargetColor;
            grp2Color = projectedColor;
        }
        else if(belowFirst){
            grp0Color = underTargetColor;
            grp1Color = overTargetColor;
            grp2Color = projectedColor;
        }
        else{
            grp0Color = overTargetColor;
            grp1Color = underTargetColor;
            grp2Color = projectedColor;
        }

        GradientPaint gp0 = new GradientPaint(
                                0.0f, 0.0f, grp0Color,
                                0.0f, 0.0f, grp0Color
                            );
        GradientPaint gp1 = new GradientPaint(
                                0.0f, 0.0f, grp1Color,
                                0.0f, 0.0f, grp1Color
                            );

        GradientPaint gp2 = new GradientPaint(
                                0.0f, 0.0f, grp2Color,
                                0.0f, 0.0f, grp2Color
                            );


        renderer.setSeriesPaint(0, gp0);
        renderer.setSeriesPaint(1, gp1);
        renderer.setSeriesPaint(2, gp2);
        return chart;
    }
    /***********************
     * function that return the refreshing time
     ***********************/

    private int getRefreshTime(){
        int milliSecValue = 10000;
        return milliSecValue;
    }

    /********************************************
     * ActionListenter
     *
     ********************************************/

    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == exitIconButton){
            closeFrame();
        }
        else if (source == refreshCB){
        }
        else if(source == shiftCB){
            lastChosenCBIndex = shiftCB.getSelectedIndex();
        }
        else if(source == viewByDesignJRB ||
                source == combineColorSizeJRB ||
                source == combineColorJRB ||
                source == combineSizeJRB ||
                source == sepColorSizeJRB){
            lblOpCode1.setText("000000");
            lblOpCode2.setText("000000");
            amtProd1Txt.setText("");
            amtProd2Txt.setText("");
            balanceTxt.setText("");
            temp=0;
            displayProdByOption();
            
            
        }
        else if(source == largeRefreshProdButton ||
                source == refreshProdButton){
            read_array();
            displayThruPut();            
            lblOpCode1.setText("000000");
            lblOpCode2.setText("000000");
            amtProd1Txt.setText("");
            amtProd2Txt.setText("");
            balanceTxt.setText("");
            temp=0;
        }
        
        else if(source == generateButton ){
            {
                try {
                    Runtime runtime = Runtime.getRuntime();
                    HourlyData();
                    runtime.exec("cmd /c  D:\\SMC\\BATCH\\hd.bat");
                } catch (IOException ex) {
                    Logger.getLogger(ProdBalance.class.getName()).log(Level.SEVERE, null, ex);
                }
                
                
            }
        }
        
        
        
        else if(source == opEffButton){
            UpdateWorkstation();
            int selRow = thruPutTable.getSelectedRow();
            String shiftNum = shiftCB.getSelectedItem().toString();
            if(shiftNum.equals(BTrek.getRBString("AllShift"))){
                shiftNum = "%";
            }
            else{
                shiftNum = shiftNum + "%";
            }
            
             UpdateWorkstation();
            displayThruPut();
            if(selRow >= 0){
                EDP.setShift(shiftNum);
                BTrek.getProdOpEff().setData(thruPutTable.getValueAt(selRow,1).toString(), //OpCode
                                             MOTxt.getText(),
                                             designCodeTxt.getText(),
                                             designDescTxt.getText(),
                                             colorTxt.getText(),
                                             RGBL.getBackground(),
                                             sizeTxt.getText(),
                                             prodIDEntry,//prodID
                                             shiftNum,//shift,
                                             "NEW", prodTargetTxt.getText(),setIDTxt.getText(),setsizeTxt.getText(),dsnTxt.getText()); //prodStatus
                BTrek.getProdOpEff().showFrame();
            }
        }
        else if(source == viewprodQTY)
        {
            TraceLog(" View Amount Produced (Pcs) Hourly Data Clicked \n"); 
            int selRow = thruPutTable.getSelectedRow();
            
            String shiftNum = shiftCB.getSelectedItem().toString();
            if(shiftNum.equals(BTrek.getRBString("AllShift"))){
                shiftNum = "%";
            }
            else{
                shiftNum = shiftNum + "%";
            }
            
            displayThruPut(); //by seema
            TraceLog(" Display Thru Report \n"); 
            BTrek.getEveryHourProd().setData(thruPutTable.getValueAt(selRow,1).toString(), //OpCode
                                             MOTxt.getText(),
                                             designCodeTxt.getText(),
                                             designDescTxt.getText(),
                                             colorTxt.getText(),
                                             RGBL.getBackground(),
                                             sizeTxt.getText(),
                                             prodIDEntry,//prodID
                                             shiftNum,//shift,
                                             prodTargetTxt.getText(),//prodStatus
                                             BTrek.getWorkShift().getCurWkDate(), BTrek.getWorkShift().getCurWkDate(),
                                             setIDTxt.getText(),setsizeTxt.getText(),dsnTxt.getText());  
            BTrek.getEveryHourProd().showFrame();
            TraceLog(" Hourly Production Frame Displayed \n");
        }
    }

    public void closeFrame(){
        BTrek.removeContent(ProdBalancePanel);
    }
    /********************************************
     * ListSelectionListenter -- ProdBalance Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le)
    {
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        
        if(le.getValueIsAdjusting()) 
        {
            return;
        }
        if(lsm.isSelectionEmpty()) 
        {
            if(lsm == thruPutTable.getSelectionModel()){
                opEffButton.setEnabled(false);
                viewprodQTY.setEnabled(false);
            }
        }
        else 
        {
            if(lsm == curProdTable.getSelectionModel())
            {   
                int selectedRow = curProdTable.getSelectedRow();
                
                MOTxt.setText(curProdTable.getValueAt(selectedRow, 0).toString());
                designCodeTxt.setText(curProdTable.getValueAt(selectedRow, 6).toString());
                designDescTxt.setText(curProdTable.getValueAt(selectedRow, 7).toString());
                colorTxt.setText(curProdTable.getValueAt(selectedRow, 1).toString());
                sizeTxt.setText(curProdTable.getValueAt(selectedRow, 5).toString());
                setIDTxt.setText(curProdTable.getValueAt(selectedRow, 3).toString());
                setsizeTxt.setText(curProdTable.getValueAt(selectedRow, 4).toString());
                dsnTxt.setText(curProdTable.getValueAt(selectedRow, 8).toString());
                orderQtyTxt.setText(curProdTable.getValueAt(selectedRow, 9).toString());

                if(colorTxt.getText().equals(COMBINE_STR_VALUE)){
                    RGBL.setBackground(UIManager.getColor("Button.background"));
                }
                else{
                    RGBL.setBackground((Color)curProdTable.getValueAt(selectedRow,2));
                }
                displayThruPut();
            }
            else if(lsm == thruPutTable.getSelectionModel())
            {
                UpdateWorkstation();
                if(thruPutTable.getSelectedRow() >=0)
                {
                    lastSelectedThruPutIndex = thruPutTable.getSelectedRow();
                    opEffButton.setEnabled(true);
                    viewprodQTY.setEnabled(true);//temperoraly chaina false
                }
            }
        }
    }

    private void clearMODisplay(){
        MOTxt.setText("");
        designCodeTxt.setText("");
        designDescTxt.setText("");
        colorTxt.setText("");
        sizeTxt.setText("");
        orderQtyTxt.setText("");
        temp=0;
        RGBL.setBackground(UIManager.getColor("Button.background"));
    }

    private void sortTableOrderByDSeq(){
        Vector curThruPutVec = new Vector();
        //quit if the thruPutVec is empty
        if(thruPutVec.size() == 0){
            return;
        }
        //clone the vector
        for(int i=0; i < thruPutVec.size(); i++){
            curThruPutVec.add(thruPutVec.elementAt(i));
        }
        String designCodeValue = designCodeTxt.getText();
        //if the designCode is blank, quit
        if(designCodeValue == ""){
            return;
        }
        Vector dSeqVec = SMCUtility.getDesignSeq2(designCodeValue);
        boolean completeSearchFlag = false;
        //if there is a design sequence to follow
        if(dSeqVec.size() > 0){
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
                if(dataRowCnt != 0){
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
                if(!matchFound){
                	Vector newRow = new Vector();
                	newRow.add(curOpCode); //opcode
                	float ratePerHr = 0;
                	//find the balance Emp
                	int timeLeft = BTrek.getWorkShift().getShiftDueDuration(); //minute
                	float SAMValue = Float.parseFloat(((Vector)dSeqVec.elementAt(i)).elementAt(3).toString());
                	float balEmp = 0;	
                	if(timeLeft != 0){
                		balEmp = targetValue * SAMValue / (float)timeLeft;
                	}
                	newRow.add(new Integer(0)); //Amt Prod
                	newRow.add(new Integer(0)); //rate
                	newRow.add(new Integer(0)); //Proj Prod
                	newRow.add(new Integer(0)); //Total Prod
                	newRow.add(new Integer(0)); //Cur Emp
                	newRow.add(new Float(balEmp));  //Req Emp
                	newRow.add(new Float(balEmp));  //Bal Emp
                	thruPutVec.add(newRow);
                }
            }
        }
    }
    //-- add the index in the thruPut Vector
    private void addDSeqIndex()
    {
            int rowCnt = thruPutVec.size();
            for(int i=0; i < rowCnt; i++){
                    Vector curRow = (Vector)thruPutVec.elementAt(i);
                    curRow.insertElementAt(new Integer(i+1),0);
            }		
    }

    /********************************************
     * MouseListenter -- ProdBalance Table
     *
     ********************************************/
    public void mouseClicked(MouseEvent e){
        Object source = e.getSource();
        if(source == curProdTable){
            if(e.getClickCount()==2){
                read_array();
                displayThruPut();
            }
        }
        else if(source == thruPutTable){
            if (e.getClickCount()==2) {
                opEffButton.doClick();
            }
        }
        
        if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1)
        {
            if (thruPutTable.getSelectedRow() != -1)
            {
                int index = thruPutTable.getSelectedRow();
                //System.out.println("You clicked item  @ " + index);
                if(temp==0)
                {
                    amtProd1Txt.setText(thruPutTable.getValueAt(lastSelectedThruPutIndex,2).toString());
                    lblOpCode1.setText(thruPutTable.getValueAt(lastSelectedThruPutIndex,1).toString()+" OpCode");
                    //i++;
                    temp=1;
                }
                else
                {
                    amtProd2Txt.setText(thruPutTable.getValueAt(lastSelectedThruPutIndex,2).toString());
                    lblOpCode2.setText(thruPutTable.getValueAt(lastSelectedThruPutIndex,1).toString()+" OpCode");
                    temp=0;
                }
                int bal=0;

                if(!amtProd1Txt.getText().toString().isEmpty() && !amtProd2Txt.getText().toString().isEmpty())
                   bal= Integer.parseInt(amtProd1Txt.getText())-Integer.parseInt(amtProd2Txt.getText());

                balanceTxt.setText(String.valueOf(bal));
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
        } 
        catch (Exception ex){
            JOptionPane.showMessageDialog(null, "PrevProd: refreshShiftCB()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    
     private void refreshsizeCB() {
       
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            resultVec = BTrek.getMasterDB().preQueryToVector(psgenerate);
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
            sizeCB.setModel(resultModel);
            //colorCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
     
     

    private void read_array(){
            try 
            {       
                    pscount_record.setString(1, BTrek.getProductionLine());
                    pscount_record.setDate(2, BTrek.getWorkShift().getCurWkDate());
                    Vec_pscount_record= BTrek.getDB().preQueryToVector(pscount_record);
            } catch (SQLException ex) {
                Logger.getLogger(ProdBalance.class.getName()).log(Level.SEVERE, null, ex);
            }
    }
    /*******************************************
     * other methods
     *******************************************/
    public void showFrame() {
        //reset to refresh tables
        read_array();
        refreshShiftCB();
        refreshsizeCB();
        displayProd();
        displayThruPut();
        lblOpCode1.setText("000000");
        lblOpCode2.setText("000000");
        amtProd1Txt.setText("");
        amtProd2Txt.setText("");
        balanceTxt.setText("");
        temp=0;
    }
}



