// $Id: QCEmpReport.java,v 1.4 2006/01/19 00:56:03 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Feb 7, 2007
 * modified by Su Su
 * Date: 2012
 * Copywrite to Singapore Machinery Co., Pte Ltdadm
 *
 *********************************************************/
package com.smartmrt.QC;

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
import static com.smartmrt.QC.QCEmpReport.psQCProdQuery;
import static com.smartmrt.QC.QCReport.calTmp;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jfree.data.general.*;
import org.jfree.chart.*;
import org.jfree.chart.plot.*;

public class QCEmpReport extends JPanel
        implements ActionListener, CaretListener,ListSelectionListener,ChangeListener {
    
    // ----------- global variables --------
    JPanel reportPanel;
    SimpleInternalFrame MOFrame,QCPanel,calendarSIF;
    
    ToolBarButton exitIconButton;
    JToggleButton viewTableIconButton, viewChartIconButton;
    
    JTable MOTable;
    JTable selDateTable;
    JTable sizeDBTable;
    JScrollPane MOTableSclPane;
    static boolean isExportRpBtn,isExportRjBtn;
    File fileDir;
    Writer pw;
    JFrame f;
    ViewQCMultiDateChooser dateChooserCal;
    
    JRadioButton RepByOpcode, RepByAll;
    ButtonGroup RButtonTicket;
    
    JRadioButton RejByWork, RejByAll;
    ButtonGroup RejButtonTicket;
    
    static int tableWidth = 400;
    static int tableHeight = 400;
    static Color GRAY_BKGRD = new Color(220,215,200);
    static String path;
    
    JTextField EmpIDTxt, NameTxt, colorTxt, sizeTxt, totalInspTxt, prodLineTxt;
    JLabel RGBL;
    
    JTextField RWPercentTxt, RJPercentTxt, RJEWPercentTxt, TotalRpQtyTxt, TotalRJMatQtyTxt, TotalRJMatLossTxt,
            TotalRJEWQtyTxt, TotalRJEWLossTxt, TotalProdLossTxt;
    
    JTextField chosenDateTxt,totalProdTxt,RpercentageTxt,JpercentageTxt;
    JPanel RWPanel;
    JPanel RJEWPanel;
    
    JButton todayButton,clearButton,selectAllButton,viewQCButton,viewCalendarButton,completeButton, printButton, RpprintButton,exportRpButton,exportRjButton;;
    static JProgressBar rpProgBar,rjProgBar;
    JButton RjprintButton;
    
    JTable RJTable, RWTable, RJEWTable;
    JScrollPane RJSPane, RWSPane, RJEWSPane;
    ChartPanel RJChartPane, RWChartPane, RJEWChartPane;
    JTabbedPane QCTabPane;
    
    Vector selDateColName = new Vector();
    Vector selDateRowData = new Vector();
    Vector returnSelDateVec;
    Vector QCDateSelVec = new Vector();
    
    // ------ database variables ---------
    
    Vector MORowData;
    Vector EmpColName; //store the column name for the MOTable
    
    Vector RepairData;
    Vector RWColName;

    Vector RWColNameByOpcode;
    Vector RWColNameByAll;
    
    Vector RJMatRowData;
    Vector RJColName;
    
    Vector RJEWRowData;
    Vector RJEWColName;
    
    Vector RJEWColNameByWorkRej;
    Vector RJEWColNameByAll;
    
    Vector QCdata = new Vector();
    Vector CombQCdata = new Vector();
    
    Vector PcsLoaded;
    
    java.util.Date startDate = null;
    java.util.Date endDate = null;
    
    String prodIDValue = "";
    int totalNonDefectAmt = 0;
    int totalRWDefectAmt = 0;
    int totalRJDefectAmt = 0;
    
    int intTotalRJMatQty;
    int intTotalRepairQty;
    int intTotalRJEWQty;
    int TotalRejectQty;
    int TotalPcsLoaded;
    
    float TotalRepairQty;
    float TotalRJEWQty;
    float TotalRJMatQty;
    float TotalRJEWLoss;
    
    String rpMono,rpcolor,rpsize,rpopcode,rpbundleNo,rpStationID,rpQty;
    
    static String QCProdQuery = "SELECT P.MONo, P.DesignCode, P.DesignColor, C.RGB, P.DesignSize "+
            "FROM Production P, Color_DB C "+
            "WHERE P.DesignColor=C.Color AND "+
            "(P.ProdID IN (SELECT DISTINCT(ProdID) FROM QCRejectEntry WHERE ProdLine like ?) OR "+
            " P.ProdID IN (SELECT DISTINCT(ProdID) FROM QCReworkEntry WHERE ProdLine like ?) )";
    
    static String QCInspAmtQuery = "SELECT SUM(PPB) FROM QCNonDefectEntry "+
            "WHERE ProdID=? AND ProdLine like ?";
    
    static String QCRWQuery = "SELECT ReworkCode, SUM(ReworkQty) "+
            "FROM QCReworkEntry "+
            "WHERE ProdID=? AND ProdLine like ? "+
            "GROUP BY ReworkCode";
    
    static String selRWDescQuery = "SELECT Description FROM Operation WHERE OpCode=?";
    
    static String QCRJQuery = "SELECT RejectCode, SUM(RejectQty) "+
            "FROM QCRejectEntry "+
            "WHERE ProdID=? AND ProdLine like ? "+
            "GROUP BY RejectCode";
    
    static String empname = "SELECT distinct firstname ++ ' ' ++ lastname as empname FROM EMP WHERE empid = ? ";
    
    static String selEmpQuery = "  SELECT distinct EmpID, EmpID "+
            " FROM QCREPAIRREC WHERE PRODLINE = ? "+
            " AND CURWKDATE >= ? AND CURWKDATE < ? AND REPAIRQTY > 0 "+
            " GROUP BY EmpID "+
            " UNION "+
            " SELECT EmpID, EmpID "+
            " FROM QCREJECTEWREC WHERE PRODLINE = ? "+
            " AND CURWKDATE >=? AND CURWKDATE < ? AND REJECTEWQTY > 0 "+
            " GROUP BY EmpID ";
    
    
    static String selRepairQCRec = " SELECT distinct mono,designcode,color,sizes,Opcode,opdesc,"+
            " StationId,repairqty FROM ONLINE_GLOBALDB.dbo.QCREPAIRREC "+
            " WHERE Prodline = ? and EmpId = ? "+
            " AND CURWKDATE >= ? AND CURWKDATE < ? AND REPAIRQTY > 0 "+
            " ORDER BY mono,designcode,color,sizes,opcode ";
    
    
    static String selRejectEWRec ="SELECT distinct mono,designcode,color,sizes, "+
            " EWrejectCode,QCREJECTEWREC.description,QCREJECTEWREC.Opcode,QCREJECTEWREC.Opdesc, "
            + "QCREJECTEWREC.MATERIALCOLOR , QCREJECTEWREC.MPARTDESC,"+
            " SUM(rejectewqty) FROM QCREJECTEWREC "+
            " WHERE Prodline = ? " +
            " AND EmpId = ? AND CURWKDATE >= ? AND CURWKDATE < ? AND REJECTEWQTY > 0 " +
            " GROUP BY mono,designcode,color,sizes,EWrejectCode,QCREJECTEWREC.description,QCREJECTEWREC.Opcode," +
            " QCREJECTEWREC.Opdesc,QCREJECTEWREC.MATERIALCOLOR , QCREJECTEWREC.MPARTDESC " +
            " ORDER BY mono,designcode,color,sizes,EWrejectCode,QCREJECTEWREC.description,QCREJECTEWREC.Opcode," +
            " QCREJECTEWREC.Opdesc ";
         
    static String selTotalPcsLoaded = "Select sum(piececnt) From LoadBundle "+
            " WHERE ProdLine= ? AND CurWkDate >= ? AND CurWkDate < ? "+
            " AND MONO = ? and designcode = ? and designcolor = ? AND designsize = ? "+
            " Group by MONo, DesignCode, DesignColor, DesignSize ";
      String bkProd1 ="SELECT ARTICLESIZE,SETID,SETSIZE, OrderQtty FROM BKProduction WHERE ARTICLESIZE=? ";
	String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE, OrderQtty FROM BKProduction WHERE DESIGNSIZE=? ";						 
    static PreparedStatement psQCProdQuery;
    static PreparedStatement psQCInspAmtQuery;
    static PreparedStatement psQCRWQuery;
    static PreparedStatement psQCRJQuery;
    static PreparedStatement psSelRWDescQuery;
    static PreparedStatement psSelEmpQuery;
    static PreparedStatement psSelRepairQCRec;
    static PreparedStatement psSelRejectEWRec;
    static PreparedStatement psSelTotalPcsLoaded;
    static PreparedStatement psempname;
    static PreparedStatement psbkProd;								  
	static PreparedStatement psbkProd1;
    public QCEmpReport(){
        super(new BorderLayout());
        selDateColName.add(BTrek.getRBString("TCPCDayNo"));
        selDateColName.add(BTrek.getRBString("TCPCSelDay"));
        
        EmpColName = new Vector();
        EmpColName.add(BTrek.getRBString("TCELEmpID"));
        EmpColName.add(BTrek.getRBString("TCELEmpNameS"));
        
        RWColName = new Vector();
        RWColName.add(BTrek.getRBString("MONo"));
        RWColName.add(BTrek.getRBString("MODesign"));
        RWColName.add(BTrek.getRBString("TDsnColor"));
        //RWColName.add(BTrek.getRBString("CSDBSize"));
        RWColName.add(BTrek.getRBString("TArticleSize"));
        RWColName.add(BTrek.getRBString("SDBCodeShort"));
        RWColName.add(BTrek.getRBString("SsizeDBCodeShort"));
        RWColName.add(BTrek.getRBString("TCODBOpCode"));
        RWColName.add(BTrek.getRBString("TCODBDesc"));
        RWColName.add(BTrek.getRBString("TCELStation"));
        RWColName.add(BTrek.getRBString("Qty"));
        RWColName.add(BTrek.getRBString("TC%"));
        
        RWColNameByOpcode = new Vector();
        RWColNameByOpcode.add(BTrek.getRBString("MONo"));
        RWColNameByOpcode.add(BTrek.getRBString("MODesign"));
        RWColNameByOpcode.add(BTrek.getRBString("TDsnColor"));
//        RWColNameByOpcode.add(BTrek.getRBString("CSDBSize"));
        RWColNameByOpcode.add(BTrek.getRBString("TArticleSize"));
        RWColNameByOpcode.add(BTrek.getRBString("SDBCodeShort"));
        RWColNameByOpcode.add(BTrek.getRBString("SsizeDBCodeShort"));
        RWColNameByOpcode.add(BTrek.getRBString("TCODBOpCode"));
        RWColNameByOpcode.add(BTrek.getRBString("TCODBDesc"));
        RWColNameByOpcode.add(BTrek.getRBString("Qty"));
        RWColNameByOpcode.add(BTrek.getRBString("TC%"));
        
        RJEWColName = new Vector();
        RJEWColName.add(BTrek.getRBString("MONo"));
        RJEWColName.add(BTrek.getRBString("MODesign"));
        RJEWColName.add(BTrek.getRBString("TDsnColor"));
//        RJEWColName.add(BTrek.getRBString("CSDBSize"));
        RJEWColName.add(BTrek.getRBString("TArticleSize"));
        RJEWColName.add(BTrek.getRBString("SDBCodeShort"));
        RJEWColName.add(BTrek.getRBString("SsizeDBCodeShort"));
        RJEWColName.add(BTrek.getRBString("TCQCDBEw"));
        RJEWColName.add(BTrek.getRBString("TCQCDBEwDesc"));
        RJEWColName.add(BTrek.getRBString("TCODBOpCode"));
        RJEWColName.add(BTrek.getRBString("TCODBDesc"));
        RJEWColName.add(BTrek.getRBString("QCStn"));
        RJEWColName.add("QC"+BTrek.getRBString("TCELEmpID"));
        RJEWColName.add(BTrek.getRBString("Qty"));
        RJEWColName.add(BTrek.getRBString("TC%"));
        
        RJEWColNameByWorkRej = new Vector();
        RJEWColNameByWorkRej.add(BTrek.getRBString("MONo"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("MODesign"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("TDsnColor"));
//        RJEWColNameByWorkRej.add(BTrek.getRBString("CSDBSize"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("TArticleSize"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("SDBCodeShort"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("SsizeDBCodeShort"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("TCQCDBEw"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("TCQCDBEwDesc"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("QCStn"));
        RJEWColNameByWorkRej.add("QC"+BTrek.getRBString("TCELEmpID"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("Qty"));
        RJEWColNameByWorkRej.add(BTrek.getRBString("TC%"));
        
        initPreparedStatement();
        
        reportPanel = this;
        createContent();
    }
    
    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psQCProdQuery = BTrek.getMasterDB().getPreStat(QCProdQuery);//not use
            psQCInspAmtQuery = BTrek.getDB().getPreStat(QCInspAmtQuery);
            psQCRWQuery = BTrek.getDB().getPreStat(QCRWQuery);
            psQCRJQuery = BTrek.getDB().getPreStat(QCRJQuery);
            psSelRWDescQuery = BTrek.getMasterDB().getPreStat(selRWDescQuery);
            psSelEmpQuery = BTrek.getDB().getPreStat(selEmpQuery);
            psSelRepairQCRec = BTrek.getDB().getPreStat(selRepairQCRec);
            psSelRejectEWRec = BTrek.getDB().getPreStat(selRejectEWRec);
            psSelTotalPcsLoaded = BTrek.getDB().getPreStat(selTotalPcsLoaded);
            psempname = BTrek.getMasterDB().getPreStat(empname);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);
			psbkProd1= BTrek.getMasterDB().getPreStat(bkProd1);																																															  
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,"QCReport: initPreparedStatement()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void createContent(){
        MOFrame = new SimpleInternalFrame(BTrek.getRBString("QCEmpRPTFrameTitle"));
        //create the toolbar for the MOFrame
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        JToolBar MOToolbar = new ExtToolBar("MOToolBar");
        
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("QCRPTClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        
        imagePath = BTrek.getIconPath()+"16x16/many.gif";
        icon = new ImageIcon(imagePath);
        viewTableIconButton = new JToggleButton(icon);
        viewTableIconButton.addActionListener(this);
        viewTableIconButton.setMargin(new Insets(0,0,0,0));
        viewTableIconButton.setSelected(true);
        
        imagePath = BTrek.getIconPath()+"16x16/QCChart.png";
        icon = new ImageIcon(imagePath);
        viewChartIconButton = new JToggleButton(icon);
        viewChartIconButton.addActionListener(this);
        viewChartIconButton.setMargin(new Insets(0,0,0,0));
        
        // ---- group the view button together ---
        ButtonGroup viewButtonGrp = new ButtonGroup();
        viewButtonGrp.add(viewTableIconButton);
        viewButtonGrp.add(viewChartIconButton);
        
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(viewTableIconButton);
        buttonBuilder.addFixedNarrow(viewChartIconButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(exitIconButton);
        
        MOToolbar.add(buttonBuilder.getPanel());
        
        MOFrame.setToolBar(MOToolbar);
        MOFrame.setContent(createreportPanel());
        
        reportPanel.add(MOFrame, BorderLayout.CENTER);
    }
    
    private JPanel createreportPanel(){
        // ---- initialise components -----
        if(QCTabPane != null){
            QCTabPane.removeAll();
            QCTabPane = null;
        }
        
        QCTabPane = new JTabbedPane(JTabbedPane.TOP);
        QCTabPane.addChangeListener(this);
        QCTabPane.setComponentOrientation(ComponentOrientation. LEFT_TO_RIGHT);
        
        EmpIDTxt = new JTextField();
        NameTxt = new JTextField();
        colorTxt = new JTextField();
        sizeTxt = new JTextField();
        totalInspTxt = new JTextField();
        prodLineTxt = new JTextField();
        totalProdTxt= new JTextField();
        EmpIDTxt.setEditable(false);
        NameTxt.setEditable(false);
        colorTxt.setEditable(false);
        sizeTxt.setEditable(false);
        totalInspTxt.setEditable(false);
        prodLineTxt.setEditable(false);
        totalProdTxt.setEditable(false);
        
        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);
        
        RWPercentTxt = new JTextField();
        RJPercentTxt = new JTextField();
        RJEWPercentTxt = new JTextField();
        TotalRpQtyTxt = new JTextField();
        TotalRJMatQtyTxt = new JTextField();
        TotalRJMatLossTxt = new JTextField();
        TotalRJEWQtyTxt = new JTextField();
        TotalRJEWLossTxt = new JTextField();
        TotalProdLossTxt = new JTextField();
        RpercentageTxt = new JTextField();
        RpercentageTxt.setEditable(false);
        RpercentageTxt.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        JpercentageTxt = new JTextField();
        JpercentageTxt.setEditable(false);
        JpercentageTxt.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        RWPanel = new JPanel(new BorderLayout());
        RJEWPanel = new JPanel(new BorderLayout());
        
        RWPercentTxt.setEditable(false);
        RJPercentTxt.setEditable(false);
        RJEWPercentTxt.setEditable(false);
        TotalRpQtyTxt.setEditable(false);
        TotalRJMatQtyTxt.setEditable(false);
        TotalRJMatLossTxt.setEditable(false);
        TotalRJEWQtyTxt.setEditable(false);
        TotalRJEWLossTxt.setEditable(false);
        TotalProdLossTxt.setEditable(false);
        
        totalInspTxt.setText("0");
        TotalProdLossTxt.setText("0");
        RWPercentTxt.setText("0.0");
        RJPercentTxt.setText("0.0");
        RJEWPercentTxt.setText("0.0");
        TotalRJMatLossTxt.setText("0");
        totalProdTxt.setText("0");
        RepByOpcode = new JRadioButton(BTrek.getRBString("QCEmpRepViewOpcodeQty"));
        RepByAll = new JRadioButton(BTrek.getRBString("QCEmpRepViewAllQty"));
         
        RepByOpcode.setOpaque(false);
        RepByAll.setOpaque(false);
        RepByAll.setSelected(true);
                
        RepByOpcode.addActionListener(this);
        RepByAll.addActionListener(this);
        
        RButtonTicket = new ButtonGroup();
        RButtonTicket.add(RepByOpcode);
        RButtonTicket.add(RepByAll);
        
        RejByWork = new JRadioButton(BTrek.getRBString("QCEmpRepViewWorkRejQty")); 
        RejByAll = new JRadioButton(BTrek.getRBString("QCEmpRepViewAllQty"));
        
        RejByWork.setOpaque(false);
        RejByAll.setOpaque(false);
        RejByAll.setSelected(true);
                
        RejByWork.addActionListener(this);
        RejByAll.addActionListener(this);
        
        RejButtonTicket = new ButtonGroup();
        RejButtonTicket.add(RejByWork);
        RejButtonTicket.add(RejByAll);
        
        // ---- create table ----------
        MOTable = new JTable();
        MOTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        MOTable.getSelectionModel().addListSelectionListener(this);
        
        MOTableSclPane = new JScrollPane(MOTable);
        MOTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        MOTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        MOTableSclPane.setBorder(new MatteBorder(0,0,0,1,
                Color.LIGHT_GRAY));
        
        MOTableSclPane.getViewport().setBackground(Color.WHITE);
        
        RJTable = new JTable();
        RWTable = new JTable();
        RWTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        RWTable.getSelectionModel().addListSelectionListener(this);
        RJEWTable = new JTable();
        
        RJSPane = new JScrollPane(RJTable);
        RJSPane.setPreferredSize(new Dimension(tableWidth,50));
        RJSPane.setMinimumSize(new Dimension(tableWidth,50));
        RJSPane.setBorder(new MatteBorder(1,1,1,1,
                Color.LIGHT_GRAY));
        RJSPane.getViewport().setBackground(Color.WHITE);
        
        RWSPane = new JScrollPane(RWTable);
        RWSPane.setPreferredSize(new Dimension(tableWidth,50));
        RWSPane.setMinimumSize(new Dimension(tableWidth,50));
        RWSPane.setBorder(new MatteBorder(1,1,1,1,
                Color.LIGHT_GRAY));
        RWSPane.getViewport().setBackground(Color.WHITE);
        
        RJEWSPane = new JScrollPane(RJEWTable);
        RJEWSPane.setPreferredSize(new Dimension(tableWidth,50));
        RJEWSPane.setMinimumSize(new Dimension(tableWidth,50));
        RJEWSPane.setBorder(new MatteBorder(1,1,1,1,
                Color.LIGHT_GRAY));
        RJEWSPane.getViewport().setBackground(Color.WHITE);
        // ------------- build defect table and information -----------------
        FormLayout defectInfoForm = new FormLayout("5dlu, "+ //MO
                "R:P, 2dlu, 120dlu, 5dlu, "+       //EmpID & Name
                "R:P, 2dlu, 60dlu, 5dlu, "+   //color + size
                "R:P, 2dlu, 60dlu, 5dlu:G",    //TotalRejectQty & TotalProductionLoss
                "5dlu, F:P, 1dlu, P, 5dlu"         //2 rows
                );
        PanelBuilder defectInfoBuilder = new PanelBuilder(defectInfoForm);
        
        CellConstraints cc = new CellConstraints();
        defectInfoBuilder.addLabel(BTrek.getRBString("TCELEmpID"), cc.xy(2,2));
        defectInfoBuilder.add(EmpIDTxt, cc.xy(4,2));
        defectInfoBuilder.addLabel(BTrek.getRBString("TCELEmpNameS"), cc.xywh(2,4,3,1));
        defectInfoBuilder.add(NameTxt, cc.xy(4,4));
        defectInfoBuilder.addLabel(BTrek.getRBString("GSProdLn"), cc.xy(6,2));
        defectInfoBuilder.add(prodLineTxt, cc.xy(8,2));
        
        defectInfoBuilder.addLabel(BTrek.getRBString("ProdTotalProd"), cc.xy(6,4));
        defectInfoBuilder.add(totalProdTxt, cc.xy(8,4));
        //totalProdTxt //ProdTotalProd
        defectInfoBuilder.getPanel().setBackground(GRAY_BKGRD);
        defectInfoBuilder.setBorder(new MatteBorder(0,0,1,0,
                Color.LIGHT_GRAY));
        // -------------- creating Repair/Reject charts & tables ----------------
         FormLayout RWForm = new FormLayout("5dlu, P, 2dlu, 45dlu, 1dlu, 45dlu, 30dlu, P, 5dlu, P,10dlu:G, 5dlu ", //RP
                "3dlu, F:P, 1dlu, F:P, 1dlu, F:P:G, 3dlu"         //3 rows
                );
        PanelBuilder RWBuilder = new PanelBuilder(RWForm);
        RWBuilder.addTitle(BTrek.getRBString("TCQCRepairQty"), cc.xy(2,2));
        RWBuilder.add(TotalRpQtyTxt, cc.xy(4,2));
        RWBuilder.addTitle(BTrek.getRBString("MPRPercent"), cc.xy(8,2));
        RWBuilder.add(RpercentageTxt, cc.xy(7,2));
        //percentageTxt
        RWBuilder.add(RepByOpcode, cc.xywh(2,4,3,1));
        RWBuilder.add(RepByAll, cc.xywh(6,4,2,1));
        RWBuilder.add(RWPanel, cc.xywh(2,6,10,1));
        RWBuilder.getPanel().setBorder(new MatteBorder(0,0,1,0,
                Color.LIGHT_GRAY));
        QCTabPane.addTab(BTrek.getRBString("TCQCRepair"), RWBuilder.getPanel());
        
        FormLayout RJEWForm = new FormLayout("5dlu, P, 2dlu, 45dlu, 1dlu, P, 30dlu, P, 5dlu, 45dlu, 5dlu, P, 5dlu, 45dlu, 0dlu:G, 5dlu", //MO
                "3dlu, F:P, 1dlu, F:P, 1dlu, F:P:G, 3dlu"         //2 rows
                );
        PanelBuilder RJEWBuilder = new PanelBuilder(RJEWForm);
        RJEWBuilder.addTitle(BTrek.getRBString("TCQCRejectWorkQty"), cc.xy(2,2));
        RJEWBuilder.add(TotalRJEWQtyTxt, cc.xy(4,2));
        RJEWBuilder.addTitle(BTrek.getRBString("MPRPercent"), cc.xy(8,2));
        RJEWBuilder.add(JpercentageTxt, cc.xy(7,2));
        RJEWBuilder.add(RejByWork, cc.xywh(2,4,3,1));
        RJEWBuilder.add(RejByAll, cc.xywh(6,4,5,1));
        RJEWBuilder.add(RJEWPanel, cc.xywh(2,6,14,1));
        QCTabPane.addTab(BTrek.getRBString("TCQCRejectWork"), RJEWBuilder.getPanel());
        // ------------- build the entire defect form -----------------
        
        FormLayout defectForm = new FormLayout("P:G",
                "P, F:P:G, F:P:G, F:P:G");
        PanelBuilder defectBuilder = new PanelBuilder(defectForm);
        defectBuilder.add(defectInfoBuilder.getPanel(), cc.xy(1,1));
        defectBuilder.add(QCTabPane, cc.xywh(1,2,1,3));
        // ----------- put table and button together ---------
        JPanel MOPane = new JPanel(new BorderLayout());
        MOPane.add(defectBuilder.getPanel(), BorderLayout.EAST);
        MOPane.add(MOTableSclPane, BorderLayout.CENTER);
        MOPane.add(createCalendarPanel(), BorderLayout.WEST);
        
        return MOPane;
    }
    
    private SimpleInternalFrame createCalendarPanel(){
        chosenDateTxt = new JTextField(); //dummy field use as a listening object to selection
        chosenDateTxt.addCaretListener(this);
        dateChooserCal = new ViewQCMultiDateChooser(chosenDateTxt);
        //set default selected shift
        todayButton = new JButton(BTrek.getRBString("TodayButton"));
        clearButton = new JButton(BTrek.getRBString("ClearButton"));
        selectAllButton = new JButton(BTrek.getRBString("SelectAllButton"));
        viewQCButton = new JButton("<HTML><STRONG>"+BTrek.getRBString("ViewButton")+"</STRONG></HTML>");
        
        todayButton.addActionListener(this);
        clearButton.addActionListener(this);
        selectAllButton.addActionListener(this);
        viewQCButton.addActionListener(this);
        
        FormLayout layout = new FormLayout(
                "5dlu:G, F:40dlu,R:P,4dlu, 60dlu, 5dlu:G", // all columns
                "P, 4dlu, P, 4dlu, P, 4dlu, P");  //4 rows
        
        PanelBuilder formBuilder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();
        
        formBuilder.add(todayButton, cc.xywh(2, 1,2,1));
        formBuilder.add(clearButton, cc.xywh(2, 3,2,1));
        formBuilder.add(selectAllButton, cc.xy(5, 1));
        formBuilder.add(viewQCButton, cc.xy(5, 3));
        formBuilder.addSeparator(BTrek.getRBString("PCSelDayTitle"), cc.xywh(2, 5, 4, 1));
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
        // ----------------  put everything together --------------------------
        calendarSIF = new SimpleInternalFrame(BTrek.getRBString("TCQCChooseQCDate"));
        
        JPanel SIFContent = new JPanel();
        
        // ---- user of BorderLayout
        SIFContent.setLayout(new BorderLayout());
        SIFContent.add(dateChooserCal, BorderLayout.NORTH);
        SIFContent.add(formCenterPane, BorderLayout.CENTER);
        
        calendarSIF.add(SIFContent, BorderLayout.CENTER);
        return calendarSIF;
    }
    
    private void displaySelectedDate(){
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
    
    //creating color table after
    public void displayMOTable(){
        MOTable.setModel(new MyTableModel(CombQCdata, EmpColName));
        
        //adjust the width
        int [] width = {100,200};
        TableColumn column = null;
        for(int i=0; i < MOTable.getColumnCount(); i++){
            column = MOTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
        }
        //no reordering
        MOTable.getTableHeader().setReorderingAllowed(false);
        MOTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();
        String curMOValue = "";
        String nextMOValue = "";
        int MOCol = 0;
        for(int i=0; i < MOTable.getRowCount(); i++){
            curMOValue = MOTable.getValueAt(i, MOCol).toString();
            if(i == (MOTable.getRowCount()-1)){
                nextMOValue = "";
            } else{
                nextMOValue = MOTable.getValueAt(i+1, MOCol).toString();
            }
            
            if(!curMOValue.equals(nextMOValue)){
                altPosVec.add(new Integer(i));
            }
        }
        boolean RGBFlag = true;
        
        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(0));
        
        MOTable.setDefaultRenderer(String.class,
                new ProdTableCellRenderer(altPosVec, centerColVec, MOTable, RGBFlag));
    }
    public void gettotalpcs(String y,String mm){
        String totalpcs_dir ="D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
//         String totalpcs_dir ="D:\\SMARTMRT\\SMC_Report_Payroll\\SMC_Report_Payroll_multiple.txt";
        int totalpcs = BTrek.get_empdata().TotalProduction(totalpcs_dir, startDate, endDate, EmpIDTxt.getText());
        totalProdTxt.setText(String.valueOf(totalpcs));//intTotalRepairQty
    }
    //creating color table after
    public void displayRepairTable(){
        GregorianCalendar calTmp = new GregorianCalendar();
        Vector RepairQCdata =  new Vector();
        TotalRepairQty = 0;
        intTotalRepairQty = 0;
        boolean RepairExist = false;
        double totalpcs = (Integer.parseInt(totalProdTxt.getText()));
        for(int i = 0; i < QCDateSelVec.size(); i++){
            Vector curRow = (Vector)QCDateSelVec.elementAt(i);
            
            startDate = (java.util.Date)curRow.elementAt(0);
            endDate = (java.util.Date)curRow.elementAt(1);
            
            calTmp.setTime(endDate);
            calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
            endDate = calTmp.getTime();
            
            try{
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year egD.2013
                String mm= d.substring(5, 7); 
                String directory = "D:\\SMARTMRT\\QC\\QCREPAIRREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                RepairData = BTrek.get_empdata().QCEMPreportrepair(directory, startDate, endDate, EmpIDTxt.getText() );
                gettotalpcs(y,mm);
                psSelRepairQCRec.setString(1, BTrek.getProductionLine());
                psSelRepairQCRec.setString(2, EmpIDTxt.getText());
                psSelRepairQCRec.setDate(3, new java.sql.Date(startDate.getTime()));
                psSelRepairQCRec.setDate(4, new java.sql.Date(endDate.getTime()));
                
                for(int k=0; k < RepairData.size(); k++){
                    TotalRepairQty = TotalRepairQty + Float.parseFloat(((Vector)RepairData.elementAt(k)).elementAt(7).toString());
                    intTotalRepairQty = (intTotalRepairQty +1);
                }
                
                for(int j=0; j < RepairData.size(); j++){
                    Vector completeQCRow = new Vector();
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(0));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(1));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(2));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(3));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(4));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(5));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(6));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(7));
                    RepairQCdata.add(completeQCRow);
                }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
            }
        }
        int sumRepair_Qty = 0;
        Vector finalRepairQCVec = new Vector();
        for(int m=0; m < RepairQCdata.size(); m++){
            try {
                Vector finalQCRow = new Vector();
                psbkProd.setString(1, ((Vector)RepairQCdata.elementAt(m)).elementAt(3).toString());
                Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                float finalRepair_Qty = Float.parseFloat(((Vector)RepairQCdata.elementAt(m)).elementAt(7).toString());
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(0));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(1));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(2));
                //finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(3));
                if(bkprod.size()>0){
                    finalQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(0));
                    finalQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(1));
                    finalQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(2));
                }else{
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(3));
                    finalQCRow.add("");
                    finalQCRow.add("");
                }
               finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(4));
            finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(5));
            finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(6));
            finalQCRow.add(new Float((intTotalRepairQty/intTotalRepairQty)));
            finalQCRow.add(new Float((((intTotalRepairQty/intTotalRepairQty)*1000/totalpcs)/(float)10)));
            finalRepairQCVec.add(finalQCRow);
            } catch (SQLException ex) {
                Logger.getLogger(QCEmpReport.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        TotalRpQtyTxt.setText(String.valueOf(intTotalRepairQty));
       
        double percent=0.0;
        if(totalpcs>0)
            percent = (intTotalRepairQty/totalpcs)*100;
        
        RpercentageTxt.setText(BTrek.getDecimalConvert().DecimalLimit(String.valueOf(percent), 2));
        RWTable.setModel(new MyTableModel(finalRepairQCVec, RWColName));
        
        //adjust the width
        int [] width = {100,100,80,80,80,80,100,200,80,60,60};
        TableColumn column = null;
        
        for(int i=0; i < RWTable.getColumnCount(); i++){
            column = RWTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
            
            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==1){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==2){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==3){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==4){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==5){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==6){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==7){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==8){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==7){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==8){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==9){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==10){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
        
        RWTable.getTableHeader().setReorderingAllowed(false);
        RWTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }
    
    //creating color table after
    public void displayRepairTableByOpcode(){
        GregorianCalendar calTmp = new GregorianCalendar();
        Vector RepairQCdata =  new Vector();
        TotalRepairQty = 0;
        intTotalRepairQty = 0;
        boolean RepairExist = false;
        
        for(int i = 0; i < QCDateSelVec.size(); i++){
            Vector curRow = (Vector)QCDateSelVec.elementAt(i);
            startDate = (java.util.Date)curRow.elementAt(0);
            endDate = (java.util.Date)curRow.elementAt(1);
            calTmp.setTime(endDate);
            calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
            endDate = calTmp.getTime();
            try{
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year egD.2013
                String mm= d.substring(5, 7); 
                String directory = "D:\\SMARTMRT\\QC\\QCREPAIRREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                RepairData = BTrek.get_empdata().QCEMPreportrepair(directory, startDate, endDate, EmpIDTxt.getText() );
                gettotalpcs(y,mm);
                psSelRepairQCRec.setString(1, BTrek.getProductionLine());
                psSelRepairQCRec.setString(2, EmpIDTxt.getText());
                psSelRepairQCRec.setDate(3, new java.sql.Date(startDate.getTime()));
                psSelRepairQCRec.setDate(4, new java.sql.Date(endDate.getTime()));
                
               // RepairData = BTrek.getDB().preQueryToVector(psSelRepairQCRec);
                
                for(int k=0; k < RepairData.size(); k++){
                    TotalRepairQty = TotalRepairQty + Float.parseFloat(((Vector)RepairData.elementAt(k)).elementAt(7).toString());
                    intTotalRepairQty = (intTotalRepairQty + 1);
                }
                for(int j=0; j < RepairData.size(); j++){
                    psbkProd.setString(1, ((Vector)RepairData.elementAt(j)).elementAt(3).toString());
                    Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                    Vector completeQCRow = new Vector();
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(0));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(1));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(2));
                    //completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(3));
                    if(bkprod.size()>0){
                        completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(0));
                        completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(1));
                        completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(2));
                    }else{
                        completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(3));
                        completeQCRow.add("");
                        completeQCRow.add("");
                    }
                    
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(4));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(5));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(6));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(7));
                    RepairQCdata.add(completeQCRow);
                }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
            }
        }
        
        int sumRepair_Qty = 0;
        Vector finalRepairQCVec = new Vector();
        for(int m=0; m < RepairQCdata.size(); m++){
            Vector finalQCRow = new Vector();
            
            if(finalRepairQCVec.size() > 0){
           
                for(int n=0; n < finalRepairQCVec.size(); n++){
           
                    if(((Vector)finalRepairQCVec.elementAt(n)).elementAt(0).toString().equals(((Vector)RepairQCdata.elementAt(m)).elementAt(0).toString()) &&
                            ((Vector)finalRepairQCVec.elementAt(n)).elementAt(1).toString().equals(((Vector)RepairQCdata.elementAt(m)).elementAt(1).toString()) &&
                            ((Vector)finalRepairQCVec.elementAt(n)).elementAt(2).toString().equals(((Vector)RepairQCdata.elementAt(m)).elementAt(2).toString()) &&
                            ((Vector)finalRepairQCVec.elementAt(n)).elementAt(3).toString().equals(((Vector)RepairQCdata.elementAt(m)).elementAt(3).toString()) &&
                            ((Vector)finalRepairQCVec.elementAt(n)).elementAt(4).toString().equals(((Vector)RepairQCdata.elementAt(m)).elementAt(4).toString()) &&
                            ((Vector)finalRepairQCVec.elementAt(n)).elementAt(5).toString().equals(((Vector)RepairQCdata.elementAt(m)).elementAt(5).toString()) &&
                            ((Vector)finalRepairQCVec.elementAt(n)).elementAt(6).toString().equals(((Vector)RepairQCdata.elementAt(m)).elementAt(6).toString())  ){
                        RepairExist = true;
                        sumRepair_Qty = Integer.parseInt(((Vector)finalRepairQCVec.elementAt(n)).elementAt(6).toString())+ Integer.parseInt(((Vector)RepairQCdata.elementAt(m)).elementAt(7).toString());
                        finalRepairQCVec.removeElementAt(n);
           
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(0));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(1));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(2));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(3));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(4));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(5));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(6));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(7));
                       // finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(8));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(9));
                        finalQCRow.add(new Integer(1));
                        finalQCRow.add(new Float(Math.round((1*1000)/TotalRepairQty)/(float)10));
                        finalRepairQCVec.add(finalQCRow);
                    }
                }
           
                if(RepairExist == false){
                    float finalRepair_Qty = Float.parseFloat(((Vector)RepairQCdata.elementAt(m)).elementAt(9).toString());
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(0));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(1));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(2));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(3));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(4));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(5));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(6));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(7));
                    //finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(8));
                    finalQCRow.add(new Integer(1));
                    finalQCRow.add(new Float(Math.round((1*1000)/TotalRepairQty)/(float)10));
                    finalRepairQCVec.add(finalQCRow);
                }
           
            }else{
                float finalRepair_Qty = Float.parseFloat(((Vector)RepairQCdata.elementAt(m)).elementAt(9).toString());
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(0));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(1));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(2));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(3));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(4));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(5));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(6));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(7));
                finalQCRow.add(new Integer(1));
                finalQCRow.add(new Float(Math.round((1*1000)/TotalRepairQty)/(float)10));
               
                finalRepairQCVec.add(finalQCRow);
            }
           
           RepairExist = false;
        }
       
        TotalRpQtyTxt.setText(String.valueOf(intTotalRepairQty));
        
        double totalpcs = (Integer.parseInt(totalProdTxt.getText()));
        double percent=0.0;
        if(totalpcs>0)
            percent = (intTotalRepairQty/totalpcs)*100;
        
        RpercentageTxt.setText(BTrek.getDecimalConvert().DecimalLimit(String.valueOf(percent),2));
        
        RWTable.setModel(new MyTableModel(finalRepairQCVec, RWColNameByOpcode));
        
        //adjust the width
        int [] width = {100,100,80,80,80,80,80,100,60,60};
        TableColumn column = null;
        
        for(int i=0; i < RWTable.getColumnCount(); i++){
            column = RWTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
            
            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==1){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==2){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==3){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==4){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==5){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i==6){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==7){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==8){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==9){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
        RWTable.getTableHeader().setReorderingAllowed(false);
        RWTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }
    
    public void displayRJEWTable(){
        GregorianCalendar calTmp = new GregorianCalendar();
        Vector RejectEWQCdata =  new Vector();
        TotalRJEWQty = 0;
        intTotalRJEWQty = 0;
        TotalRJEWLoss = 0;
        boolean RJEWEXIST = false;
        
        for(int i = 0; i < QCDateSelVec.size(); i++){
            Vector curRow = (Vector)QCDateSelVec.elementAt(i);
            
            startDate = (java.util.Date)curRow.elementAt(0);
            endDate = (java.util.Date)curRow.elementAt(1);
            
            calTmp.setTime(endDate);
            calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
            endDate = calTmp.getTime();
            
            try{
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year egD.2013
                String mm= d.substring(5, 7); 
                String directory = "D:\\SMARTMRT\\QC\\QCREJECTWREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                RJEWRowData = BTrek.get_empdata().QCEMPreportrejectw(directory, startDate, endDate,EmpIDTxt.getText() );
                gettotalpcs(y,mm);
                psSelRejectEWRec.setString(1, BTrek.getProductionLine());
                for(int k=0; k < RJEWRowData.size(); k++){
                    TotalRJEWQty = TotalRJEWQty + Float.parseFloat(((Vector)RJEWRowData.elementAt(k)).elementAt(10).toString());//incharge of qcemp (+2)
                    intTotalRJEWQty = intTotalRJEWQty + Integer.parseInt(((Vector)RJEWRowData.elementAt(k)).elementAt(10).toString());//incharge of qcemp (+2)
                }
                
                for(int j=0; j < RJEWRowData.size(); j++){
                    psbkProd.setString(1, ((Vector)RJEWRowData.elementAt(j)).elementAt(3).toString());
                    Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                    Vector completeQCRow = new Vector();
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(0));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(1));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(2));
                    //completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(3));
                    if(bkprod.size()>0){
                        completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(0));
                        completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(1));
                        completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(2));
                    }else{
                        completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(3));
                        completeQCRow.add("");
                        completeQCRow.add("");
                    }
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(4));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(5));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(6));//operation code
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(7));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(8));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(9));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(10));
                    RejectEWQCdata.add(completeQCRow);
                }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
            }
        }
        int TotalEWQty = 0;
        float sumEWLoss = 0;
        Vector finalRJEWVec = new Vector();
        for(int m=0; m < RejectEWQCdata.size(); m++){
            Vector finalRJEWRow = new Vector();
            
            if(finalRJEWVec.size()>0){
                
                for(int n=0; n<finalRJEWVec.size();n++){
                    
                    if(((Vector)finalRJEWVec.elementAt(n)).elementAt(0).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(1).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(2).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(3).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(4).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(6).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6).toString()))// &&
                        {                        
                        RJEWEXIST = true;
                        TotalEWQty = Integer.parseInt(((Vector)finalRJEWVec.elementAt(n)).elementAt(10).toString()) + Integer.parseInt(((Vector)RejectEWQCdata.elementAt(m)).elementAt(10).toString());
                        
                        finalRJEWVec.removeElementAt(n);
                        finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(7));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(8));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(9));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(10));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(11));
                        finalRJEWRow.add(new Integer(TotalEWQty));
                        finalRJEWRow.add(new Float(Math.round((TotalEWQty*1000)/TotalRJEWQty)/(float)10));
                        
                        finalRJEWVec.add(finalRJEWRow);
                    }
                }
                
                if(RJEWEXIST == false){
                    float finalRjEW_Qty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(m)).elementAt(12).toString());
                    finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(7));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(8));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(9));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(10));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(11));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(12));
                    finalRJEWRow.add(new Float(Math.round((finalRjEW_Qty*1000)/TotalRJEWQty)/(float)10));
                    finalRJEWVec.add(finalRJEWRow);
                }
                
            }else{
                float finalRjEW_Qty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(m)).elementAt(12).toString());
                finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(7));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(8));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(9));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(10));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(11));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(12));
                finalRJEWRow.add(new Float(Math.round((finalRjEW_Qty*1000)/TotalRJEWQty)/(float)10));
                finalRJEWVec.add(finalRJEWRow);
            }
            
            RJEWEXIST = false;
        }
        
        TotalRJEWQtyTxt.setText(String.valueOf(intTotalRJEWQty));
        
        double totalpcs = (Integer.parseInt(totalProdTxt.getText()));
        double percent=0.0;
        if(totalpcs>0)
            percent = (intTotalRJEWQty/totalpcs)*100;
        JpercentageTxt.setText(BTrek.getDecimalConvert().DecimalLimit(String.valueOf(percent),2));
        
       
        RJEWTable.setModel(new MyTableModel(finalRJEWVec, RJEWColName));
        //adjust the width
        int [] width = {100,100,80,80,80,80,80,80,150,200,100,200,60,60,60,60};
        
        TableColumn column = null;
        
        for(int i=0; i < RJEWTable.getColumnCount(); i++){
            column = RJEWTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
            
            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==1){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==2){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==3){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==4){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==5){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==6){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==7){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==8){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==9){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i==10){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i==11){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i==12){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
        RJEWTable.getTableHeader().setReorderingAllowed(false);
        RJEWTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }
    
    public void displayRJEWTableByWorkRej(){
        GregorianCalendar calTmp = new GregorianCalendar();
        Vector RejectEWQCdata =  new Vector();
        TotalRJEWQty = 0;
        intTotalRJEWQty = 0;
        TotalRJEWLoss = 0;
        boolean RJEWEXIST = false;
        
        for(int i = 0; i < QCDateSelVec.size(); i++){
            Vector curRow = (Vector)QCDateSelVec.elementAt(i);
            
            startDate = (java.util.Date)curRow.elementAt(0);
            endDate = (java.util.Date)curRow.elementAt(1);

            calTmp.setTime(endDate);
            calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
            endDate = calTmp.getTime();
            try{
                psSelRejectEWRec.setString(1, BTrek.getProductionLine());
                psSelRejectEWRec.setString(2, EmpIDTxt.getText());
                psSelRejectEWRec.setDate(3, new java.sql.Date(startDate.getTime()));
                psSelRejectEWRec.setDate(4, new java.sql.Date(endDate.getTime()));
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year egD.2013
                String mm= d.substring(5, 7); 
                String directory = "D:\\SMARTMRT\\QC\\QCREJECTWREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                RJEWRowData = BTrek.get_empdata().QCEMPreportrejectw(directory, startDate, endDate,EmpIDTxt.getText() );
                gettotalpcs(y,mm);
               // RJEWRowData = BTrek.getDB().preQueryToVector(psSelRejectEWRec);
                
                for(int k=0; k < RJEWRowData.size(); k++){
                    TotalRJEWQty = TotalRJEWQty + Float.parseFloat(((Vector)RJEWRowData.elementAt(k)).elementAt(10).toString());
                    intTotalRJEWQty = intTotalRJEWQty + Integer.parseInt(((Vector)RJEWRowData.elementAt(k)).elementAt(10).toString());
                }
                
                for(int j=0; j < RJEWRowData.size(); j++){
                    psbkProd.setString(1, ((Vector)RJEWRowData.elementAt(j)).elementAt(3).toString());
                    Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                    Vector completeQCRow = new Vector();
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(0));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(1));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(2));
//                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(3));;
                    if(bkprod.size()>0){
                        completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(0));
                        completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(1));
                        completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(2));
                    }else{
                        completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(3));
                        completeQCRow.add("");
                        completeQCRow.add("");
                    }
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(4));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(5));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(6));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(7));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(8));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(9));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(10));
                    RejectEWQCdata.add(completeQCRow);
                }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
            }
        }
        
        int TotalEWQty = 0;
        float sumEWLoss = 0;
        Vector finalRJEWVec = new Vector();
        for(int m=0; m < RejectEWQCdata.size(); m++){
            Vector finalRJEWRow = new Vector();
            
            if(finalRJEWVec.size()>0){
                
                for(int n=0; n<finalRJEWVec.size();n++){
                    
                    if(((Vector)finalRJEWVec.elementAt(n)).elementAt(0).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(1).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(2).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(3).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(4).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4).toString())){
                        
                        RJEWEXIST = true;
                        TotalEWQty = Integer.parseInt(((Vector)finalRJEWVec.elementAt(n)).elementAt(8).toString()) + Integer.parseInt(((Vector)RejectEWQCdata.elementAt(m)).elementAt(12).toString());
                        
                        finalRJEWVec.removeElementAt(n);
                        finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(7));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(8));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(9));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(10));
                        finalRJEWRow.add(new Integer(TotalEWQty));
                        finalRJEWRow.add(new Float(Math.round((TotalEWQty*1000)/TotalRJEWQty)/(float)10));
                        
                        finalRJEWVec.add(finalRJEWRow);
                    }
                }
                if(RJEWEXIST == false){
                    float finalRjEW_Qty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(m)).elementAt(12).toString());
                    finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(7));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(9));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(11));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(12));
                    finalRJEWRow.add(new Float(Math.round((finalRjEW_Qty*1000)/TotalRJEWQty)/(float)10));
                    finalRJEWVec.add(finalRJEWRow);
                }
                
            }else{
                float finalRjEW_Qty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(m)).elementAt(12).toString());
                finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(7));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(9));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(11));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(12));
                finalRJEWRow.add(new Float(Math.round((finalRjEW_Qty*1000)/TotalRJEWQty)/(float)10));
                finalRJEWVec.add(finalRJEWRow);
            }
            RJEWEXIST = false;
        }
        
        TotalRJEWQtyTxt.setText(String.valueOf(intTotalRJEWQty));
        
        
        double totalpcs = (Integer.parseInt(totalProdTxt.getText()));
        double percent=0.0;
        if(totalpcs>0)
            percent = (intTotalRJEWQty/totalpcs)*100;
        JpercentageTxt.setText(BTrek.getDecimalConvert().DecimalLimit(String.valueOf(percent),2));
        
        RJEWTable.setModel(new MyTableModel(finalRJEWVec, RJEWColNameByWorkRej));
        //adjust the width
        int [] width = {100,100,80,80,80,80,150,200,60,60,60,60};
        
        TableColumn column = null;
        
        for(int i=0; i < RJEWTable.getColumnCount(); i++){
            column = RJEWTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
            
            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==1){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==2){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==3){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==4){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==5){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i==8){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==9){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i==9){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==10){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
        RJEWTable.getTableHeader().setReorderingAllowed(false);
        RJEWTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }
    
    public void displayTotalPcsLoaded(){
        GregorianCalendar calTmp = new GregorianCalendar();
        TotalPcsLoaded = 0;
        for(int i = 0; i < QCDateSelVec.size(); i++){
            Vector curRow = (Vector)QCDateSelVec.elementAt(i);
            
            startDate = (java.util.Date)curRow.elementAt(0);
            endDate = (java.util.Date)curRow.elementAt(1);
            
            calTmp.setTime(endDate);
            calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
            endDate = calTmp.getTime();
            
            try{
                psSelTotalPcsLoaded.setString(1, BTrek.getProductionLine());
                psSelTotalPcsLoaded.setDate(2, new java.sql.Date(startDate.getTime()));
                psSelTotalPcsLoaded.setDate(3, new java.sql.Date(endDate.getTime()));
                psSelTotalPcsLoaded.setString(4, EmpIDTxt.getText());
                psSelTotalPcsLoaded.setString(5, NameTxt.getText());
                psSelTotalPcsLoaded.setString(6, colorTxt.getText());
                psSelTotalPcsLoaded.setString(7, sizeTxt.getText());
                
                PcsLoaded = BTrek.getDB().preQueryToVector(psSelTotalPcsLoaded);
                
                for(int k=0; k < PcsLoaded.size(); k++){
                    TotalPcsLoaded = TotalPcsLoaded + Integer.parseInt(PcsLoaded.elementAt(k).toString());
                }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
            }
        }
    }
    private void createRepairChart(){
        // create a dataset...
        DefaultPieDataset data = new DefaultPieDataset();
        
        Vector temprepairvec = new Vector();
        float totalrppercent = 0;
        boolean chartrecexist = false;
        
        for(int i=0; i < RWTable.getRowCount(); i++){
            Vector newrow = new Vector();
            
            if(temprepairvec.size()>0){
                
                for(int j=0; j < temprepairvec.size(); j++){
                    
                    if(((Vector)temprepairvec.elementAt(j)).elementAt(0).toString().equals(RWTable.getValueAt(i,4).toString())){
                        chartrecexist = true;
                        totalrppercent = Float.parseFloat(((Vector)temprepairvec.elementAt(j)).elementAt(2).toString()) + Float.parseFloat(RWTable.getValueAt(i,8).toString());
                        
                        temprepairvec.removeElementAt(j);
                        
                        newrow.add(RWTable.getValueAt(i,6));
                        newrow.add(RWTable.getValueAt(i,7));
                        newrow.add(new Float(totalrppercent));
                        temprepairvec.add(newrow);
                    }
                }
                if(chartrecexist == false){
                    newrow.add(RWTable.getValueAt(i,6));
                    newrow.add(RWTable.getValueAt(i,7));
                    newrow.add(RWTable.getValueAt(i,10));
                    temprepairvec.add(newrow);
                }
            }else{
                newrow.add(RWTable.getValueAt(i,6));
                newrow.add(RWTable.getValueAt(i,7));
                newrow.add(RWTable.getValueAt(i,10));
                temprepairvec.add(newrow);
            }
            chartrecexist = false;
        }
        for(int k=0; k < temprepairvec.size(); k++){
            data.setValue(((Vector)temprepairvec.elementAt(k)).elementAt(1).toString(),
                    Float.parseFloat(((Vector)temprepairvec.elementAt(k)).elementAt(2).toString()));
        }
        // create a chart...
        String title = null;
        JFreeChart chart = ChartFactory.createPieChart3D(title,
                data,
                true, // legend?
                true, // tooltips?
                false // URLs?
                );
        chart.setBackgroundPaint(UIManager.getColor("Button.background"));
        PiePlot3D plot = (PiePlot3D)chart.getPlot();
        plot.setForegroundAlpha(0.5f);
        plot.setInteriorGap(0.4);
        
        RWChartPane = new ChartPanel(chart);
        RWChartPane.setPreferredSize(new java.awt.Dimension(RWPanel.getWidth(),
                RWPanel.getHeight()));
    }
    
    private void createRepairChartOpcode(){
        // create a dataset...
        DefaultPieDataset data = new DefaultPieDataset();
        
        Vector temprepairvec = new Vector();
        float totalrppercent = 0;
        boolean chartrecexist = false;
        
        for(int i=0; i < RWTable.getRowCount(); i++){
            Vector newrow = new Vector();
            
            if(temprepairvec.size()>0){
                
                for(int j=0; j < temprepairvec.size(); j++){
                    
                    if(((Vector)temprepairvec.elementAt(j)).elementAt(0).toString().equals(RWTable.getValueAt(i,6).toString())){
                        chartrecexist = true;
                        totalrppercent = Float.parseFloat(((Vector)temprepairvec.elementAt(j)).elementAt(2).toString()) + Float.parseFloat(RWTable.getValueAt(i,9).toString());
                        
                        temprepairvec.removeElementAt(j);
                        
                        newrow.add(RWTable.getValueAt(i,6));
                        newrow.add(RWTable.getValueAt(i,7));
                        newrow.add(new Float(totalrppercent));
                        temprepairvec.add(newrow);
                    }
                }
                if(chartrecexist == false){
                    newrow.add(RWTable.getValueAt(i,6));
                    newrow.add(RWTable.getValueAt(i,7));
                    newrow.add(RWTable.getValueAt(i,9));
                    temprepairvec.add(newrow);
                }
            }else{
                newrow.add(RWTable.getValueAt(i,6));
                newrow.add(RWTable.getValueAt(i,7));
                newrow.add(RWTable.getValueAt(i,9));
                temprepairvec.add(newrow);
            }
            chartrecexist = false;
        }
        for(int k=0; k < temprepairvec.size(); k++){
            data.setValue(((Vector)temprepairvec.elementAt(k)).elementAt(1).toString(),
                    Float.parseFloat(((Vector)temprepairvec.elementAt(k)).elementAt(2).toString()));
        }
        // create a chart...
        String title = null;
        JFreeChart chart = ChartFactory.createPieChart3D(title,
                data,
                true, // legend?
                true, // tooltips?
                false // URLs?
                );
        chart.setBackgroundPaint(UIManager.getColor("Button.background"));
        PiePlot3D plot = (PiePlot3D)chart.getPlot();
        plot.setForegroundAlpha(0.5f);
        plot.setInteriorGap(0.4);
        
        RWChartPane = new ChartPanel(chart);
        RWChartPane.setPreferredSize(new java.awt.Dimension(RWPanel.getWidth(),
        RWPanel.getHeight()));
    }
    
    private void createRJEWChart(){
        // create a dataset...
        DefaultPieDataset data = new DefaultPieDataset();
        
        Vector temprejectwkvec = new Vector();
        float totalrjpercent = 0;
        boolean chartrjexist = false;
        
        for(int i=0; i < RJEWTable.getRowCount(); i++){
            Vector newrow = new Vector();
            
            if(temprejectwkvec.size()>0){
                
                for(int j=0; j < temprejectwkvec.size(); j++){
                    if(((Vector)temprejectwkvec.elementAt(j)).elementAt(0).toString().equals(RJEWTable.getValueAt(i,6).toString())){
                        chartrjexist = true;
                        
                        totalrjpercent = Float.parseFloat(((Vector)temprejectwkvec.elementAt(j)).elementAt(2).toString()) + Float.parseFloat(RJEWTable.getValueAt(i,12).toString());
                        
                        temprejectwkvec.removeElementAt(j);
                        
                        newrow.add(RJEWTable.getValueAt(i,6));
                        newrow.add(RJEWTable.getValueAt(i,7));
                        newrow.add(new Float(totalrjpercent));
                        temprejectwkvec.add(newrow);
                    }
                }
                if(chartrjexist == false){
                    newrow.add(RJEWTable.getValueAt(i,6));
                    newrow.add(RJEWTable.getValueAt(i,7));
                    newrow.add(RJEWTable.getValueAt(i,13));
                    temprejectwkvec.add(newrow);
                }
            }else{
                newrow.add(RJEWTable.getValueAt(i,6));
                newrow.add(RJEWTable.getValueAt(i,7));
                newrow.add(RJEWTable.getValueAt(i,13));
                temprejectwkvec.add(newrow);
            }
            chartrjexist = false;
        }
        for(int k=0; k < temprejectwkvec.size(); k++){
            data.setValue(((Vector)temprejectwkvec.elementAt(k)).elementAt(1).toString(),
                    Float.parseFloat(((Vector)temprejectwkvec.elementAt(k)).elementAt(2).toString()));
        }
        // create a chart...
        String title = null;
        JFreeChart chart = ChartFactory.createPieChart3D(title,
                data,
                true, // legend?
                true, // tooltips?
                false // URLs?
                );
        chart.setBackgroundPaint(UIManager.getColor("Button.background"));
        System.out.println("getting PiePlot3D");
        PiePlot3D plot = (PiePlot3D)chart.getPlot();
        System.out.println("finish getting PiePlot3D");
        plot.setForegroundAlpha(0.5f);
        plot.setInteriorGap(0.4);
        
        RJEWChartPane = new ChartPanel(chart);
        RJEWChartPane.setPreferredSize(new java.awt.Dimension(RJEWPanel.getWidth(),
                RJEWPanel.getHeight()));
    }
    
    private void createRJEWChartByWorkRej(){
        // create a dataset...
        DefaultPieDataset data = new DefaultPieDataset();
        
        Vector temprejectwkvec = new Vector();
        float totalrjpercent = 0;
        boolean chartrjexist = false;
        
        for(int i=0; i < RJEWTable.getRowCount(); i++){
            Vector newrow = new Vector();
            
            if(temprejectwkvec.size()>0){
                
                for(int j=0; j < temprejectwkvec.size(); j++){
                    
                    if(((Vector)temprejectwkvec.elementAt(j)).elementAt(0).toString().equals(RJEWTable.getValueAt(i,6).toString())){
                        chartrjexist = true;
                        
                        totalrjpercent = Float.parseFloat(((Vector)temprejectwkvec.elementAt(j)).elementAt(2).toString()) + Float.parseFloat(RJEWTable.getValueAt(i,9).toString());
                        
                        temprejectwkvec.removeElementAt(j);
                        
                        newrow.add(RJEWTable.getValueAt(i,6));
                        newrow.add(RJEWTable.getValueAt(i,7));
                        newrow.add(new Float(totalrjpercent));
                        temprejectwkvec.add(newrow);
                    }
                }
                if(chartrjexist == false){
                    newrow.add(RJEWTable.getValueAt(i,6));
                    newrow.add(RJEWTable.getValueAt(i,7));
                    newrow.add(RJEWTable.getValueAt(i,9));
                    temprejectwkvec.add(newrow);
                }
            }else{
                newrow.add(RJEWTable.getValueAt(i,6));
                newrow.add(RJEWTable.getValueAt(i,7));
                newrow.add(RJEWTable.getValueAt(i,9));
                temprejectwkvec.add(newrow);
            }
            chartrjexist = false;
        }
        
        
        for(int k=0; k < temprejectwkvec.size(); k++){
            data.setValue(((Vector)temprejectwkvec.elementAt(k)).elementAt(1).toString(),
                    Float.parseFloat(((Vector)temprejectwkvec.elementAt(k)).elementAt(2).toString()));
        }
        // create a chart...
        String title = null;
        JFreeChart chart = ChartFactory.createPieChart3D(title,
                data,
                true, // legend?
                true, // tooltips?
                false // URLs?
                );
        chart.setBackgroundPaint(UIManager.getColor("Button.background"));
        System.out.println("getting PiePlot3D");
        PiePlot3D plot = (PiePlot3D)chart.getPlot();
        System.out.println("finish getting PiePlot3D");
        plot.setForegroundAlpha(0.5f);
        plot.setInteriorGap(0.4);
        
        RJEWChartPane = new ChartPanel(chart);
        RJEWChartPane.setPreferredSize(new java.awt.Dimension(RJEWPanel.getWidth(),
        RJEWPanel.getHeight()));
    }
    
    private void displayDefect(){
        displayRepair();
        displayRJEW();
    }
    public void CreateProgressBarFrame()
    {
        f = new JFrame("JProgressBar Sample");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setUndecorated(true);
        f.setLocationRelativeTo(null);
        Container content = f.getContentPane();
        JProgressBar progressBar = new JProgressBar(0,100);
        progressBar.setStringPainted(true);
        content.add(progressBar, BorderLayout.PAGE_END);
        f.setSize(300, 50);
        f.setVisible(true);
          new Thread(new thread1()).start(); //Start the thread
    }
    private void displayRepair(){
        // refresh the table and then graph
        completeButton = new JButton("Complete");
        completeButton.setEnabled(false);
        completeButton.addActionListener(this);
        //created print button panel
        RpprintButton = createRepairPrintButton();
        exportRpButton=new JButton(BTrek.getRBString("ExportButton"));
        ButtonBarBuilder compButtonBuilder = new ButtonBarBuilder();
        //Export
        compButtonBuilder.addGridded(RpprintButton);
        compButtonBuilder.addUnrelatedGap();
        compButtonBuilder.addGridded(exportRpButton); 
        exportRpButton.addActionListener(this);
        rpProgBar = new JProgressBar(0,100);
        compButtonBuilder.addUnrelatedGap();
        compButtonBuilder.addFixedNarrow(rpProgBar); 
        
        compButtonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,20));
        JPanel completePane = compButtonBuilder.getPanel();

        if(RepByAll.isSelected()){
            displayRepairTable();
            createRepairChart();      
        } else if(RepByOpcode.isSelected()){
            displayRepairTableByOpcode();
            createRepairChartOpcode();      
        }
        Component [] comp = RWPanel.getComponents();
        for(int i=0; i < comp.length; i++){
            RWPanel.remove(comp[i]);
        }
        if(viewTableIconButton.isSelected()){
            RWPanel.add(RWSPane, BorderLayout.CENTER);
            RWPanel.add(completePane, BorderLayout.SOUTH);
            
        } else{
            RWPanel.add(RWChartPane, BorderLayout.CENTER);
        }
        RWPanel.updateUI();
    }
    private void displayRJEW(){
        // refresh the table and then graph
        //created print button panel
        RjprintButton = createRejectPrintButton();
        exportRjButton=new JButton("Export");
        ButtonBarBuilder RjButtonBuilder = new ButtonBarBuilder();
        RjButtonBuilder.addGridded(RjprintButton);
        RjButtonBuilder.addUnrelatedGap();
        RjButtonBuilder.addGridded(exportRjButton);
        exportRjButton.addActionListener(this);
        rjProgBar = new JProgressBar(0,100);
        RjButtonBuilder.addUnrelatedGap();
        RjButtonBuilder.addFixedNarrow(rjProgBar); 
        RjButtonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel RjprintPane = RjButtonBuilder.getPanel();
        
        if(RejByAll.isSelected()){
            displayRJEWTable();
            createRJEWChart();
        } else if(RejByWork.isSelected()){
           displayRJEWTableByWorkRej();
           createRJEWChartByWorkRej(); 
       }
       Component [] comp = RJEWPanel.getComponents();
       for(int i=0; i < comp.length; i++){
            RJEWPanel.remove(comp[i]);
       }
       if(viewTableIconButton.isSelected()){
            RJEWPanel.add(RJEWSPane, BorderLayout.CENTER);
            RJEWPanel.add(RjprintPane, BorderLayout.SOUTH);
       } else{
            RJEWPanel.add(RJEWChartPane, BorderLayout.CENTER);
       }
       RJEWPanel.updateUI();
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        //created print button panel
        RjprintButton = createRejectPrintButton();
        ButtonBarBuilder RjbuttonBuilder = new ButtonBarBuilder();
        RjbuttonBuilder.addFixedNarrow(RjprintButton);
        RjbuttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel RjprintPane = RjbuttonBuilder.getPanel();
        // -- Setup Menu --
            if(source == exitIconButton){
                BTrek.removeContent(reportPanel);
            } else if(source == viewTableIconButton ||
                    source == viewChartIconButton){

            Component [] comp = RWPanel.getComponents();
            for(int i=0; i < comp.length; i++){
                RWPanel.remove(comp[i]);
            }
            
            if(viewTableIconButton.isSelected()){
                RWPanel.add(RWSPane, BorderLayout.CENTER);
            } else{
                RWPanel.add(RWChartPane, BorderLayout.CENTER);
            }
            
            comp = RJEWPanel.getComponents();
            for(int i=0; i < comp.length; i++){
                RJEWPanel.remove(comp[i]);
            }
            
            if(viewTableIconButton.isSelected()){
                RJEWPanel.add(RJEWSPane, BorderLayout.CENTER);
                RJEWPanel.add(RjprintPane, BorderLayout.SOUTH);
            } else{
                RJEWPanel.add(RJEWChartPane, BorderLayout.CENTER);
            }
            
            RWPanel.updateUI();
            RJEWPanel.updateUI();
        } else if(source == viewCalendarButton){
        } else if(source == todayButton){
            dateChooserCal.today();
            ViewQCEmpAction();
        } else if(source == clearButton){
            dateChooserCal.clearAllSelection();
            ViewQCEmpAction();
        } else if(source == selectAllButton){
            dateChooserCal.selectWholeMonth();
        } else if(source == viewQCButton){
            //update current production
            EWLUTIL.updCurEWL();
            dateChooserCal.refreshDataNUpdCalView();
            ViewQCEmpAction();
        } else if(source == RepByOpcode || source == RepByAll){
            if(RepByOpcode.isSelected()){
                completeButton.setEnabled(false);
            }
            displayRepair();
        } else if(source == RejByWork || source == RejByAll){
            displayRJEW();
        }
        else if(source ==  exportRpButton)
        {
            exportRpButton.setEnabled(false); 
            isExportRpBtn=true;
            new Thread(new thread1()).start(); //Start the thread
        }
         else if(source ==  exportRjButton)
        {
            exportRjButton.setEnabled(false); 
            isExportRjBtn=true;
            new Thread(new thread1()).start(); //Start the thread
        }
        else if(source == completeButton){
            try{
                String DeleteRepairRecQuery = "DELETE FROM QCREPAIRREC " +
                        "WHERE PRODLINE = '"+BTrek.getProductionLine()+"' AND STATIONID = "+rpStationID+" AND " +
                        "EMPID = '"+EmpIDTxt.getText()+"' AND "+
                        "BUNDLENO = "+rpbundleNo+" AND MONO = '"+rpMono+"' AND COLOR = '"+rpcolor+"' AND " +
                        "SIZES = '"+rpsize+"' AND "+
                        "OPCODE = '"+rpopcode+"' ";
                
                BTrek.getDB().queryToUpdateDB(DeleteRepairRecQuery);
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2) {
                System.out.println(ex2);}
        }
    } 
    // find the record store under the selected date
    private void ViewQCEmpAction(){
        boolean startDateFlag = true;
        boolean consecutiveDateFlag = false;
        boolean MoTableRecExist = false;
        
        startDate = null;
        endDate = null;
        
        int nextDay_Day = 0;
        int nextDay_Month = 0;
        int nextDay_Year = 0;
        GregorianCalendar calTmp = new GregorianCalendar();
        
        QCDateSelVec.clear(); //clear old values
        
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
                    QCDateSelVec.add(newRow);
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
            QCDateSelVec.add(newRow);
        }
        //for each date range, find the ProdID and combine them together
        //System.out.println("Prod Date Selection Range: *************************************************** ");
        CombQCdata.clear();
        
        for(int i = 0; i < QCDateSelVec.size(); i++){
            Vector curRow = (Vector)QCDateSelVec.elementAt(i);
            
            startDate = (java.util.Date)curRow.elementAt(0);
            endDate = (java.util.Date)curRow.elementAt(1);
            
            calTmp.setTime(endDate);
            calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
            endDate = calTmp.getTime();
            
            try {
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year egD.2013
                String mm= d.substring(5, 7); 
                String directory = "D:\\SMARTMRT\\QC";
                String directory1 = y+"\\M-"+mm+"\\"+"R_multiple.txt";
                
                QCdata = BTrek.get_empdata().QCEMPREPORT(directory, directory1, startDate, endDate);
                // Put View by Grouping Query into Vector
                
                psSelEmpQuery.setString(1, BTrek.getProductionLine());
                // for each date range put the result data into vector
                // add the record line by line
                for(int j=0; j < QCdata.size(); j++){
                    Vector completeQCRow = new Vector();
                    if(CombQCdata.size() > 0){
                        
                        for(int l=0; l < CombQCdata.size(); l++){
                            // check if MOTable record exists
                            if(((Vector)CombQCdata.elementAt(l)).elementAt(0).toString().equals(((Vector)QCdata.elementAt(j)).elementAt(1).toString()) &&
                                    ((Vector)CombQCdata.elementAt(l)).elementAt(1).toString().equals(((Vector)QCdata.elementAt(j)).elementAt(2).toString())){
                                
                                MoTableRecExist = true;
                            }
                        }
                        if(MoTableRecExist == false){
                            completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(1));
                            psempname.setString(1, ((Vector)QCdata.elementAt(j)).elementAt(2).toString());
                            ResultSet rs_empname=psempname.executeQuery();
                            String emp_name="";
                            while(rs_empname.next()){
                                emp_name = rs_empname.getString("empname");
                            }rs_empname.close();
                            completeQCRow.add(emp_name);
                            CombQCdata.add(completeQCRow);
                        }
                        
                    } else{
                        completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(1));
                        psempname.setString(1, ((Vector)QCdata.elementAt(j)).elementAt(2).toString());
                        ResultSet rs_empname=psempname.executeQuery();
                        String emp_name="";
                        while(rs_empname.next()){
                            emp_name = rs_empname.getString("empname");
                        }rs_empname.close();
                        completeQCRow.add(emp_name);
                        CombQCdata.add(completeQCRow);
                    }
                    MoTableRecExist = false;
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
        displayMOTable();
    }
    
    public void caretUpdate(CaretEvent e){
        Object source = e.getSource();
        if(source == chosenDateTxt){
            if(!chosenDateTxt.getText().equals("")){ //to private unnecessary displaySelectedDate function call.
                displaySelectedDate();
            }           
        } 
    }  
    public String readGlobalExportPath(){
        String baseExportDirLoc="";
            try{
                String SETUP_FILE_NAME = BTrek.globalsetting();
                //read the global setting file to initialise the database IP address
                File setupFile = new File(SETUP_FILE_NAME);
                String newLine = new String();
                if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader br = new BufferedReader(fr);
                    
                    while ((newLine = br.readLine()) != null) {
                        if(newLine.trim().equals("")){
                        } else if(newLine.charAt(0) == '/'){
                        } else{
                            StringTokenizer token = new StringTokenizer(newLine, "=");
                            String GlobalVarName = "";
                            String GlobalVarValue = "";
                            
                            try{
                                GlobalVarName = token.nextToken();
                                GlobalVarName = GlobalVarName.trim();
                                
                                if(GlobalVarName.equals("EXPORTDATA_PATH")){
                                    GlobalVarValue = token.nextToken();
                                    GlobalVarValue = GlobalVarValue.trim();
                                    //store export path location
                                    baseExportDirLoc = GlobalVarValue;
                                }
                            } catch (Exception exToken){
                                System.err.println("loadImagePathNLang: "+exToken);
                                if(!GlobalVarName.equals("")){
                                    System.out.println("Error loading Global Variable, "+GlobalVarName+" in GlobalSetupFile!");
                                } else{
                                    System.out.println("Error loading Global Variable in GlobalSetupFile!");
                                }
                            }
                        }
                    }
                    br.close();
                    fr.close();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
            return baseExportDirLoc;
        }
   
    public void SetProgressBar(int dtCount,int progBarPercent,int row)
    {  
       if(dtCount != 0)
       {
         progBarPercent = (100*(row+1))/dtCount;
       }
       if(isExportRpBtn==true) 
       {
          rpProgBar.setStringPainted(true);
          rpProgBar.setForeground(Color.CYAN);
          rpProgBar.setValue(progBarPercent); //Set value

          if(progBarPercent == 100)
          {
            exportRpButton.setEnabled(true);
          }
       }
       if(isExportRjBtn==true) 
       {
         rjProgBar.setStringPainted(true);
         rjProgBar.setForeground(Color.CYAN);
         rjProgBar.setValue(progBarPercent); //Set value
         if(progBarPercent == 100)
         {
            exportRjButton.setEnabled(true);
         }
       }
    }
   //Export-seema
   public void ExportQCEmpreport()
   {
      int intTotRepairQty,intTotRJMatQty,intTotRjWrkQty;
      float totRepairQty,totRJMatQty,totRjWrkQty;
      String  moNo,design,siz,colour;
      int dtCount;
      int count=0;
      int progBarPercent =0;
      java.util.Date startDt = null;
      java.util.Date endDt = null;
      try
       {
           if(selDateTable.getModel().getRowCount()<=0)
           {
                JOptionPane.showMessageDialog(null, "Please Select Date First");
                exportRpButton.setEnabled(true); exportRjButton.setEnabled(true);
                return;
           }
          for(int row=0;row<selDateTable.getModel().getRowCount();row++)
          {
             calTmp.setTime((java.util.Date)selDateTable.getValueAt(row, 1));
             startDt=calTmp.getTime();

             String dt =new java.sql.Date(startDt.getTime()).toString();
             String y= dt.substring(0, 4);   //get year eg.2013
             String mm= dt.substring(5, 7);  //get month eg.04
             String dd= dt.substring(8, 10); //get day eg.15

             calTmp.setTime(startDt);
             calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
             endDt= calTmp.getTime();
             
             String directory = "D:\\SMARTMRT\\QC";
             String directory1 = y+"\\M-"+mm+"\\"+"R_multiple.txt";
                
             Vector QCdata = BTrek.get_empdata().QCEMPREPORT(directory, directory1, startDt, endDt);
             dtCount=QCdata.size();
             
             if(QCdata.size()<=0)
             {
                 exportRpButton.setEnabled(true); exportRjButton.setEnabled(true);
                 continue;
             }
             path=readGlobalExportPath();
             
              File dir=new File(path+"\""+"EXPORTDATAFiles");
               if (!dir.exists())
               {
                  dir.mkdir();
               }
               dir=new File(path+"/EXPORTDATAFiles"+"/QCEmpReport");
               if (!dir.exists())
               {
                   dir.mkdir(); 
               }
               dir=new File(path+"/EXPORTDATAFiles"+"/QCEmpReport"+"/"+y);
               if (!dir.exists())
               {
                   dir.mkdir(); 
               }
               dir=new File(path+"/EXPORTDATAFiles"+"/QCEmpReport"+"/"+y+"/M-"+mm);
               if (!dir.exists())
               {
                   dir.mkdir(); 
               }
               
               String fName=y+mm+dd+".txt";
               path = path+"\\EXPORTDATAFiles\\QCEmpReport\\"+y+"\\M-"+mm+"\\"+fName;

               boolean alreadyExists = new File(path).exists();

               fileDir = new File(path);
               if(alreadyExists)
               {
                   int reply = JOptionPane.showConfirmDialog(null, new java.sql.Date(startDt.getTime())+".csv File already exist.Do you want to replace it?","Confirm", JOptionPane.YES_NO_OPTION);
                   if (reply == JOptionPane.NO_OPTION)
                   {
                      exportRpButton.setEnabled(true); exportRjButton.setEnabled(true);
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
                    exportRpButton.setEnabled(true); exportRjButton.setEnabled(true);
                    continue;
                }
                
                Vector CombQCdata = new Vector();
                boolean MoTableRecExist = false;

                for(int a=0; a < QCdata.size(); a++)
                {   
                    count++;
                    SetProgressBar(dtCount,progBarPercent,a);
                    Vector completeQCRow = new Vector();
                    if(CombQCdata.size() > 0)
                    {
                        for(int b=0; b < CombQCdata.size(); b++)
                        {
                            if(((Vector)CombQCdata.elementAt(b)).elementAt(0).toString().equals(((Vector)QCdata.elementAt(a)).elementAt(1).toString()) &&
                                    ((Vector)CombQCdata.elementAt(b)).elementAt(1).toString().equals(((Vector)QCdata.elementAt(a)).elementAt(2).toString()))
                            {
                                MoTableRecExist = true;
                            }
                        }
                        if(MoTableRecExist == false)
                        {
                            completeQCRow.add(((Vector)QCdata.elementAt(a)).elementAt(1));
                            psempname.setString(1, ((Vector)QCdata.elementAt(a)).elementAt(2).toString());
                            ResultSet rs_empname=psempname.executeQuery();
                            String emp_name="";
                            while(rs_empname.next())
                            {
                                emp_name = rs_empname.getString("empname");
                            }
                            rs_empname.close();
                            completeQCRow.add(emp_name);
                            CombQCdata.add(completeQCRow);
                        }
                    }
                    else
                    {
                        completeQCRow.add(((Vector)QCdata.elementAt(a)).elementAt(1));
                        psempname.setString(1, ((Vector)QCdata.elementAt(a)).elementAt(2).toString());
                        ResultSet rs_empname=psempname.executeQuery();
                        String emp_name="";
                        while(rs_empname.next())
                        {
                            emp_name = rs_empname.getString("empname");
                        }
                        rs_empname.close();
                        completeQCRow.add(emp_name);
                        CombQCdata.add(completeQCRow);
                    }
                    MoTableRecExist = false;
                }
                
                for(int c=0;c<CombQCdata.size();c++)
                {
                    String empId=((Vector)CombQCdata.elementAt(c)).elementAt(0).toString();
                    String ename=((Vector)CombQCdata.elementAt(c)).elementAt(1).toString();

                    Vector RepairData = new Vector();
                    float TotRepairQty=0;
                    
                    directory = "D:\\SMARTMRT\\QC\\QCREPAIRREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                    RepairData = BTrek.get_empdata().QCEMPreportrepair(directory, startDt, endDt, empId);
                    
                    for(int d=0; d < RepairData.size(); d++)
                    {
                        TotRepairQty = TotRepairQty + Float.parseFloat(((Vector)RepairData.elementAt(d)).elementAt(7).toString());
                    }
                    
                    Vector finalRepairQCVec = new Vector();
                    Vector finalPrint = new Vector();
                      
                    for(int e=0; e < RepairData.size(); e++)
                    {
                        Vector finalQCRow = new Vector();

                        float finalRepairQty = Float.parseFloat(((Vector)RepairData.elementAt(e)).elementAt(7).toString());
                        finalQCRow.add(((Vector)RepairData.elementAt(e)).elementAt(0));
                        finalQCRow.add(((Vector)RepairData.elementAt(e)).elementAt(1));
                        finalQCRow.add(((Vector)RepairData.elementAt(e)).elementAt(2));
                       // finalQCRow.add(((Vector)RepairData.elementAt(e)).elementAt(3));
                        psbkProd.setString(1, ((Vector)RepairData.elementAt(e)).elementAt(3).toString());
                        Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                        if(bkprod.size()>0){
                            finalQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(0));
                            finalQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(1));
                            finalQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(2));
                        }else{
                            finalQCRow.add("");
                            finalQCRow.add("");
                            finalQCRow.add("");
                        }
                        finalQCRow.add(((Vector)RepairData.elementAt(e)).elementAt(4));
                        finalQCRow.add(((Vector)RepairData.elementAt(e)).elementAt(5));
                        finalQCRow.add(((Vector)RepairData.elementAt(e)).elementAt(6));
                        finalQCRow.add(((Vector)RepairData.elementAt(e)).elementAt(7));
                        finalQCRow.add(new Float(Math.round((finalRepairQty*1000)/TotRepairQty)/(float)10));
                        finalPrint.add(finalQCRow);
                        finalRepairQCVec.add(finalQCRow);
                    }
             
                    Vector RJEWRowData = new Vector();
                    float TotRJEWQty=0;
                    
                    directory = "D:\\SMARTMRT\\QC\\QCREJECTWREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                    RJEWRowData = BTrek.get_empdata().QCEMPreportrejectw(directory, startDt, endDt,empId);
                    
                    for(int k=0; k < RJEWRowData.size(); k++)
                    {
                        TotRJEWQty = TotRJEWQty + Float.parseFloat(((Vector)RJEWRowData.elementAt(k)).elementAt(10).toString());//incharge of qcemp (+2)
                    }
                    int TotalEWQty = 0;
                    float sumEWLoss = 0;
                    boolean RJEWEXIST = false;
                    
                    Vector finalRJEWVec = new Vector();
                    for(int f=0; f < RJEWRowData.size(); f++)
                    {
                        Vector finalRJEWRow = new Vector();

                        if(finalRJEWVec.size()>0)
                        {
                            for(int h=0; h<finalRJEWVec.size();h++)
                            {
                                if(((Vector)finalRJEWVec.elementAt(h)).elementAt(0).toString().equals(((Vector)RJEWRowData.elementAt(f)).elementAt(0).toString()) &&
                                        ((Vector)finalRJEWVec.elementAt(h)).elementAt(1).toString().equals(((Vector)RJEWRowData.elementAt(f)).elementAt(1).toString()) &&
                                        ((Vector)finalRJEWVec.elementAt(h)).elementAt(2).toString().equals(((Vector)RJEWRowData.elementAt(f)).elementAt(2).toString()) &&
                                        ((Vector)finalRJEWVec.elementAt(h)).elementAt(3).toString().equals(((Vector)RJEWRowData.elementAt(f)).elementAt(3).toString()) &&
                                        ((Vector)finalRJEWVec.elementAt(h)).elementAt(4).toString().equals(((Vector)RJEWRowData.elementAt(f)).elementAt(4).toString()) &&
                                        ((Vector)finalRJEWVec.elementAt(h)).elementAt(6).toString().equals(((Vector)RJEWRowData.elementAt(f)).elementAt(6).toString()))
                                    {                        
                                    RJEWEXIST = true;
                                    TotalEWQty = Integer.parseInt(((Vector)finalRJEWVec.elementAt(h)).elementAt(10).toString()) + Integer.parseInt(((Vector)RJEWRowData.elementAt(f)).elementAt(10).toString());
                                    finalRJEWVec.removeElementAt(h);
                                    finalRJEWRow. add(((Vector)RJEWRowData.elementAt(f)).elementAt(0));
                                    finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(1));
                                    finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(2));
                                    //finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(3));
                                    psbkProd.setString(1, ((Vector)RepairData.elementAt(f)).elementAt(3).toString());
                                    Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                                    if(bkprod.size()>0){
                                        finalRJEWRow.add(((Vector)bkprod.elementAt(0)).elementAt(0));
                                        finalRJEWRow.add(((Vector)bkprod.elementAt(0)).elementAt(1));
                                        finalRJEWRow.add(((Vector)bkprod.elementAt(0)).elementAt(2));
                                    }else{
                                        finalRJEWRow.add("");
                                        finalRJEWRow.add("");
                                        finalRJEWRow.add("");
                                    }
                                    finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(4));
                                    finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(5));
                                    finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(6));
                                    finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(7));
                                    finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(8));
                                    finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(9));
                                    finalRJEWRow.add(new Integer(TotalEWQty));
                                    finalRJEWRow.add(new Float(Math.round((TotalEWQty*1000)/TotRJEWQty)/(float)10));
                                    finalRJEWVec.add(finalRJEWRow);
                                    finalPrint.add(finalRJEWRow);
                                }
                            }

                            if(RJEWEXIST == false)
                            {
                                float finalRjEWQty = Float.parseFloat(((Vector)RJEWRowData.elementAt(f)).elementAt(10).toString());
                                finalRJEWRow. add(((Vector)RJEWRowData.elementAt(f)).elementAt(0));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(1));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(2));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(3));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(4));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(5));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(6));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(7));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(8));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(9));
                                finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(10));
                                finalRJEWRow.add(new Float(Math.round((finalRjEWQty*1000)/TotRJEWQty)/(float)10));
                                finalRJEWVec.add(finalRJEWRow);
                                finalPrint.add(finalRJEWRow);
                            }
                        }
                        else
                        {
                            float finalRjEWQty = Float.parseFloat(((Vector)RJEWRowData.elementAt(f)).elementAt(10).toString());
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(0));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(1));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(2));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(3));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(4));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(5));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(6));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(7));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(8));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(9));
                            finalRJEWRow.add(((Vector)RJEWRowData.elementAt(f)).elementAt(10));
                            finalRJEWRow.add(new Float(Math.round((finalRjEWQty*1000)/TotRJEWQty)/(float)10));
                            finalRJEWVec.add(finalRJEWRow);
                            finalPrint.add(finalRJEWRow);
                        }
                        RJEWEXIST = false;
                    }
                    pw.write(c+1+","+EmpColName.elementAt(0).toString()+","+EmpColName.elementAt(1).toString()+",");
                    if(finalRepairQCVec.size()>0)
                    {
                        pw.write(","+BTrek.getRBString("TCQCRepair")+","+"," +"," +"," + ","+ ","+"," + ","+ ",");
                    }
                    if(finalRJEWVec.size()>0)
                    {
                     pw.write(","+BTrek.getRBString("QCReject"));
                    }
                    pw.write("\r\n");
                    pw.write(",\""+empId+"\"  ,");
                    pw.write("\""+ename+"\"  , ,");
                    if(finalRepairQCVec.size()>0)
                    {
                        pw.write(RWColName.elementAt(0).toString()+","+RWColName.elementAt(1).toString()+","+
                                RWColName.elementAt(2).toString()+","+RWColName.elementAt(3).toString()+","+
                               RWColName.elementAt(4).toString()+","+RWColName.elementAt(5).toString()+","+
                                RWColName.elementAt(6).toString()+","+RWColName.elementAt(7).toString()+","+
                                 RWColName.elementAt(8).toString()+","+RWColName.elementAt(9).toString()+","+
                                RWColName.elementAt(10).toString()+",,");
                    }
                    if(finalRJEWVec.size()>0)
                    {
//                       pw.write(RJEWColName.elementAt(0).toString()+","+RJEWColName.elementAt(2).toString()+","+RJEWColName.elementAt(3).toString()+","
//                               +RJEWColName.elementAt(4).toString()+","+RJEWColName.elementAt(5).toString()+","+RJEWColName.elementAt(6).toString()+","
//                               +RJEWColName.elementAt(7).toString()+","+RJEWColName.elementAt(8).toString()+","+RJEWColName.elementAt(9).toString()+","
//                               +RJEWColName.elementAt(10).toString()+","+RJEWColName.elementAt(11).toString()+",,");
                        
                        pw.write(RJEWColName.elementAt(0).toString()+","+RJEWColName.elementAt(1).toString()+","+RJEWColName.elementAt(2).toString()+","+RJEWColName.elementAt(3).toString()+","
                               +RJEWColName.elementAt(4).toString()+","+RJEWColName.elementAt(5).toString()+","+RJEWColName.elementAt(6).toString()+","
                               +RJEWColName.elementAt(7).toString()+","+RJEWColName.elementAt(8).toString()+","+RJEWColName.elementAt(9).toString()+","
                               +RJEWColName.elementAt(10).toString()+","+RJEWColName.elementAt(11).toString()+","
                                +RJEWColName.elementAt(12).toString()+","+RJEWColName.elementAt(13).toString()+",,");
                    }
                    pw.write("\r\n");
                    int srowOfRpData=0;
                    int erowOfRpData=finalRepairQCVec.size()-1;
                    int srowOfRJData=finalRepairQCVec.size();
                    int erowOfRJData = finalRJEWVec.size()+finalRepairQCVec.size()-1;
                    
                    for(int t=0;t<finalPrint.size();)
                    {
                         pw.write(", , , ,");
                         if(finalRepairQCVec.size()>0 && srowOfRpData<= erowOfRpData)
                         {
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(0)+"\"  ,");//mono
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(1)+"\"  ,");//design
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(2)+"\"  ,");//color
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(3)+"\"  ,");//size
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(4)+"\"  ,");//opcode
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(5)+"\"  ,");//desc
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(6)+"\"  ,");//station
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(7)+"\"  ,");//quantity
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(8)+"\"  ,");//station
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(9)+"\"  ,");//quantity
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRpData)).elementAt(10)+"\"  , ,");//%
                             
                              srowOfRpData++;
                              t++;
                         }
                         else
                         {
                            if(finalRepairQCVec.size()>0) 
                            {
                                pw.write(", , , , , , , , , ,");
                            }
                         }
                         if(finalRJEWVec.size()>0 && srowOfRJData<= erowOfRJData)
                         {
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(0)+"\" ,");//mono
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(1)+"\" ,");//design
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(2)+"\" ,");//color
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(3)+"\" ,");//size
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(4)+"\" ,");//wrc
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(5)+"\" ,");//wrdesc
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(6)+"\" ,");//opcode
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(7)+"\" ,");//opcodedesc
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(8)+"\" ,");//qcstn
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(9)+"\" ,");//qcempid
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(10)+"\" ,");//quantity
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(11)+"\" ,");//qcempid
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(12)+"\" ,");//quantity
                              pw.write("\""+((Vector)finalPrint.elementAt(srowOfRJData)).elementAt(13)+"\" ,");//%
                              srowOfRJData++;
                              t++;
                         }
                         pw.write("\r\n");
                     }
                  pw.write("\r\n\r\n\r\n");
                }  
                pw.flush();
                pw.close();
          }
          int index= path.lastIndexOf("\\");
          if(count>0)
            JOptionPane.showMessageDialog(null, BTrek.getRBString("ExportFile")+path.substring(0, index));
          isExportRpBtn=false;
          isExportRjBtn=false;
       }
       catch (Exception e)
       {
         e.printStackTrace();
       }
   }
    
    /********************************************
     * ListSelectionListenter -- MO Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        int selectedRow,repairselRow;
        
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        
        if(le.getValueIsAdjusting()) {
            //System.out.println("values is changing");
        } else if(lsm.isSelectionEmpty()) {
            if(lsm == MOTable.getSelectionModel()){
                EmpIDTxt.setText("");
                NameTxt.setText("");
                
                prodIDValue = "";
                
                totalInspTxt.setText("0");
                displayDefect();
            } else if(lsm == RWTable.getSelectionModel()){
                completeButton.setEnabled(false);
                rpMono = "";
                rpcolor = "";
                rpsize = "";
                rpopcode = "";
                rpbundleNo = "";
                rpStationID = "";
            }
        } else {
            
            if(lsm == MOTable.getSelectionModel()){
                //Display the selected row in the edit form
                selectedRow = MOTable.getSelectedRow();
                EmpIDTxt.setText(MOTable.getValueAt(selectedRow,0).toString());
                NameTxt.setText(MOTable.getValueAt(selectedRow,1).toString());
                prodIDValue = EmpIDTxt.getText() + colorTxt.getText() + sizeTxt.getText();
                displayDefect();
            } else if(lsm == RWTable.getSelectionModel()){
                repairselRow = RWTable.getSelectedRow();
                rpMono = RWTable.getValueAt(repairselRow,0).toString();//mo
                rpcolor = RWTable.getValueAt(repairselRow,2).toString();//color
                rpsize = RWTable.getValueAt(repairselRow,3).toString();//size
                rpopcode = RWTable.getValueAt(repairselRow,4).toString();//opcode
                rpbundleNo = RWTable.getValueAt(repairselRow,5).toString();//bundleno
                rpStationID = RWTable.getValueAt(repairselRow,6).toString();//stationid
                rpQty = RWTable.getValueAt(repairselRow,7).toString();//Qty
                
                completeButton.setEnabled(true);
            }
        }
    }
    
    public void stateChanged(ChangeEvent evt) {
        Object source = evt.getSource();
        
        if(source instanceof JTabbedPane){
            JTabbedPane srcTabbedPane = (JTabbedPane)source;
            Color originalColor = srcTabbedPane.getForeground();
            int selectedIndex = srcTabbedPane.getSelectedIndex();
            for(int i=0; i < srcTabbedPane.getTabCount(); i++){
                if(i == selectedIndex){
                    srcTabbedPane.setForegroundAt(i,Color.RED);
                } else{
                    srcTabbedPane.setForegroundAt(i,originalColor);
                }
            }
        }
    }
    
    /************************************************
     * Create Print button
     ************************************************/
    private JButton createRepairPrintButton() {
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        RpprintButton = new JButton(printIcon);
        RpprintButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(RepByAll.isSelected()){
                      PrintSMRT.printQCEmpRepairReport();  
                }else if(RepByOpcode.isSelected()){
                      PrintSMRT.printQCEmpRepairByOpReport();  
                } 
            }
        });
        return RpprintButton;
    }
      //The thread
	public class thread1 implements Runnable{
		public void run(){
                    ExportQCEmpreport();
		}
	}
    
     private JButton createRejectPrintButton() {
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        RjprintButton = new JButton(printIcon);
        RjprintButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(RejByAll.isSelected()){
                    PrintSMRT.printQCEmpRejectReport();
                }else if(RejByWork.isSelected()){
                    PrintSMRT.printQCEmpRejectByWorkRejReport();
                }
            }
        });
        return RjprintButton;
    }
    
    /*******************************************
     * other methods
     *******************************************/
    
    public void showFrame(){
        //reset to refresh tables
        prodLineTxt.setText(BTrek.getProductionLine());
        dateChooserCal.clearAllSelection();
        //update current production
        EWLUTIL.updCurEWL();
        
        dateChooserCal.refreshDataNUpdCalView();
        ViewQCEmpAction();
        displayDefect();
        
        
    }
    
  public String QCEmpRepairInfo(){
		return BTrek.getRBString("TCELEmpID")+": "+EmpIDTxt.getText()+"    "+
				BTrek.getRBString("TCELEmpNameS")+": "+NameTxt.getText() +"    "+
				BTrek.getRBString("GSProdLn")+": "+prodLineTxt.getText()+"    "+
                                BTrek.getRBString("ProdTotalProd")+": "+totalProdTxt.getText()+"    "
				+"\n"+ BTrek.getRBString("TCQCRepairQty")+": "+TotalRpQtyTxt.getText()+"       "+
                                BTrek.getRBString("TCQCRepair")+": "+RpercentageTxt.getText()+BTrek.getRBString("MPRPercent");
	}
  
   public String QCEmpRejectInfo(){
		return BTrek.getRBString("TCELEmpID")+": "+EmpIDTxt.getText()+"    "+
				BTrek.getRBString("TCELEmpNameS")+": "+NameTxt.getText() +"    "+
				BTrek.getRBString("GSProdLn")+": "+prodLineTxt.getText()+"    "+
                                BTrek.getRBString("ProdTotalProd")+": "+totalProdTxt.getText()+"    " //totalProdTxt,RpercentageTxt,JpercentageTxt;
				+"\n"+ BTrek.getRBString("TCQCRejectWorkQty")+": "+TotalRJEWQtyTxt.getText()+"       "+
                                BTrek.getRBString("TCQCRejectWork")+": "+JpercentageTxt.getText()+BTrek.getRBString("MPRPercent");
	}//MPRPercent 

    public Vector getRepairTableData(){
        Vector rtnVec = new Vector();
	for(int i=0; i < RWTable.getRowCount(); i++){
		Vector newRow = new Vector();
		for(int j=0; j < RWTable.getColumnCount(); j++){
			String curValue = RWTable.getValueAt(i,j).toString();
                        newRow.add(curValue);
		}
		rtnVec.add(newRow);			
	}
	return rtnVec;
	}
    
    public Vector getRejectTableData(){
        Vector rtnVec = new Vector();
	for(int i=0; i < RJEWTable.getRowCount(); i++){
		Vector newRow = new Vector();
		for(int j=0; j < RJEWTable.getColumnCount(); j++){
			String curValue = RJEWTable.getValueAt(i,j).toString();
                        newRow.add(curValue);
		}
		rtnVec.add(newRow);			
	}
	return rtnVec;
	}
}

