// $Id: QCReport.java,v 1.4 2006/01/19 00:56:03 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Modified by Singapore Machinery
 * Date: Aug 24, 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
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
import static com.smartmrt.QC.QCReport.psQCProdQuery;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.text.DecimalFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jfree.data.general.*;
import org.jfree.chart.*;
import org.jfree.chart.plot.*;

public class QCReport extends JPanel
        implements ActionListener, CaretListener,ListSelectionListener,ChangeListener {
    
    // ----------- global variables --------
    JPanel reportPanel;
    SimpleInternalFrame MOFrame,QCPanel,calendarSIF;
    
    ToolBarButton exitIconButton;
    JToggleButton viewTableIconButton, viewChartIconButton;
     //Export
    static GregorianCalendar calTmp = new GregorianCalendar();
    JTable MOTable;
    JTable selDateTable;
    JTable sizeDBTable;
    JScrollPane MOTableSclPane;
    ViewQCMultiDateChooser dateChooserCal;
    static int tableWidth = 400;
    static int tableHeight = 400;
    static Color GRAY_BKGRD = new Color(220,215,200);
    static String path;
    
    JTextField MOTxt, designCodeTxt, colorTxt, sizeTxt, totalInspTxt, prodLineTxt,setIDTxt,setsizeTxt,totalProdTxt,dsnTxt;
    JLabel RGBL;
    //MOTxt,colorTxt,setIDTxt,setsizeTxt,sizeTxt,designCodeTxt
    JTextField RWPercentTxt, RJPercentTxt, RJEWPercentTxt, TotalRpQtyTxt, TotalRJMatQtyTxt, TotalRJMatLossTxt,
    TotalRJEWQtyTxt, TotalRJEWLossTxt, TotalDefectQtyTxt, TotalProdLossTxt;
    
    JTextField chosenDateTxt;
    JPanel RWPanel;
    JPanel RJPanel;
    JPanel RJEWPanel;
    JPanel printMORepairPane, printMORjMatPane, printMORjEwPane;
    
    JButton todayButton,clearButton,selectAllButton,viewQCButton,viewCalendarButton, RpprintButton,RjMatprintButton,RjewprintButton,exportRpButton,exportRjmButton,exportRjwButton;
    static JProgressBar rpProgBar,rjmProgBar,rjwProgBar;
    static boolean isExportRpBtn,isExportRjmBtn,isExportRjwBtn;
    JTable RJTable, RWTable, RJEWTable;
    JScrollPane RJSPane, RWSPane, RJEWSPane;
    ChartPanel RJChartPane, RWChartPane, RJEWChartPane;
    JTabbedPane QCTabPane;
    
    JRadioButton ByWorkReject, ByAll;
    ButtonGroup RButtonTicket;
    
    Vector selDateColName = new Vector();
    Vector selDateRowData = new Vector();
    Vector returnSelDateVec;
    Vector QCDateSelVec = new Vector();
    Vector QCdetails,repairData,RJData,rejWRKData;
    File fileDir;
    Writer pw;
    // ------ database variables ---------
    
    Vector MORowData;
    Vector MOColName; //store the column name for the MOTable
    
    Vector RepairData;
    Vector RWColName;
    
    Vector RJMatRowData;
    Vector RJColName;
    
    Vector RJEWRowData;
    Vector RJEWColName;
    Vector RJEWColNameByWorkReject;
    
    Vector QCdata = new Vector();
    Vector CombQCdata = new Vector();
    
    Vector PcsIns;
    
    java.util.Date startDate = null;
    java.util.Date endDate = null;
    
    String prodIDValue = "";
    int totalNonDefectAmt = 0;
    int totalRWDefectAmt = 0;
    int totalRJDefectAmt = 0;
    
    int intTotalRJMatQty;
    int intTotalRepairQty;
    int intTotalRJEWQty;
    int TotalDefectQty;
    int TotalPcsIns;
    int hangerqty;
    int finalrepair;
    
    float TotalRepairQty;
    float TotalRJEWQty;
    float TotalRJMatQty;
    float TotalRJEWLoss;
    
    static String QCProdQuery = "SELECT P.MONo, P.DesignCode, P.DesignColor, C.RGB, P.DesignSize "+
            "FROM Production P, Color_DB C "+
            "WHERE P.DesignColor=C.Color AND "+
            "(P.ProdID IN (SELECT DISTINCT(ProdID) FROM QCRejectEntry WHERE ProdLine like ?) OR "+
            " P.ProdID IN (SELECT DISTINCT(ProdID) FROM QCReworkEntry WHERE ProdLine like ?) )";//not use
    
    static String QCInspAmtQuery = "SELECT SUM(PPB) FROM QCNonDefectEntry "+
            "WHERE ProdID=? AND ProdLine like ?";//not use
    
    static String QCRWQuery = "SELECT ReworkCode, SUM(ReworkQty) "+
            "FROM QCReworkEntry "+
            "WHERE ProdID=? AND ProdLine like ? "+
            "GROUP BY ReworkCode";//not use
    
    static String selRWDescQuery = "SELECT Description FROM Operation WHERE OpCode=?";//not use
    
    static String QCRJQuery = "SELECT RejectCode, SUM(RejectQty) "+
            "FROM QCRejectEntry "+
            "WHERE ProdID=? AND ProdLine like ? "+
            "GROUP BY RejectCode";
    
    static String selRJDescQuery = "SELECT Description FROM GeneralReject WHERE RejectCode=?";
    
    static String selQCQuery = "SELECT MONO,DesignCode,color,sizes FROM ONLINE_LOCALDB.dbo.QCREPAIRREC WHERE PRODLINE = ?\n" +
"            AND CURWKDATE >= ? AND CURWKDATE <= ? AND REPAIRQTY > 0 \n" +
"             GROUP BY MONO,DESIGNCODE,COLOR,SIZES\n" +
"             UNION \n" +
"             SELECT MONO,DesignCode,color,sizes FROM ONLINE_LOCALDB.dbo.QCREJECTMATREC WHERE PRODLINE = ? \n" +
"             AND CURWKDATE >=? AND CURWKDATE <=? AND REJECTMATQTY > 0 \n" +
"             GROUP BY MONO, DESIGNCODE, COLOR, SIZES \n" +
"             UNION \n" +
"             SELECT MONO,DesignCode,color,sizes FROM ONLINE_LOCALDB.dbo.QCREJECTEWREC WHERE PRODLINE = ? \n" +
"            AND CURWKDATE >=? AND CURWKDATE <= ? AND REJECTEWQTY > 0 \n" +
"             GROUP BY MONO,DESIGNCODE,COLOR,SIZES ";
    static String empname = "SELECT firstname ++ ' ' ++ lastname as empname FROM EMP WHERE empid = ? ";
    static String selRepairQCRec = " SELECT Opcode,opdesc,empid, empid, "+
            " SUM(repairqty) FROM QCREPAIRREC "+
            " WHERE Prodline = ? AND mono = ? AND designcode= ? AND color= ? AND sizes = ? "+
            " AND CURWKDATE >= ? AND CURWKDATE < ? AND REPAIRQTY > 0 " +
            " GROUP BY Opcode,opdesc,empid ORDER BY Opcode";
    
    static String selRejectMatRec = " SELECT MatrejectCode,description, MATERIALCOLOR , MPARTDESC, SUM(rejectmatqty) FROM QCREJECTMATREC "+
            " WHERE Prodline = ? AND mono = ? AND designcode= ? AND color= ? AND sizes = ? "+
            " AND CURWKDATE >= ? AND CURWKDATE < ? AND REJECTMATQTY > 0 " +
            " GROUP BY MatrejectCode,description,MATERIALCOLOR,MPARTDESC ORDER BY MatrejectCode";
    
    static String selRejectEWRec = " SELECT empid, empid, " +
            " EWrejectCode, QCREJECTEWREC.description, QCREJECTEWREC.Opcode, QCREJECTEWREC.Opdesc, QCREJECTEWREC.MATERIALCOLOR , QCREJECTEWREC.MPARTDESC, "+
            " SUM(rejectewqty) FROM QCREJECTEWREC "+
            " WHERE Prodline = ? AND mono = ? AND designcode= ? " +
            " AND color= ? AND sizes = ? AND CURWKDATE >= ? AND CURWKDATE < ? AND REJECTEWQTY > 0 " +
            " GROUP BY empid, EWrejectCode,QCREJECTEWREC.description,QCREJECTEWREC.Opcode," +
            " QCREJECTEWREC.Opdesc, QCREJECTEWREC.MATERIALCOLOR , QCREJECTEWREC.MPARTDESC ORDER BY EWrejectCode";
    
    static String selTotalPcsIns = "select sum(ppb) from bundle "+
            " where mono = ? and designcode = ? and designcolor = ? and designsize = ? "+
            " group by mono,designcode,designcolor,designsize ";
    
    static String checkorderQty = "SELECT ORDERQTTY FROM MOQuantity WHERE MONO = ? AND DESIGNCOLOR = ?"
            + " AND SIZES = ? ";//AND PRODLINE = ? ";
     String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE,DESIGNID FROM BKProduction WHERE DESIGNSIZE=? ";
     String ppb  ="SELECT PPB FROM ONLINE_LOCALDB.dbo.QCREPAIRREC WHERE MONO=? AND COLOR=? AND SIZES=? ";
     
     
      String article  ="SELECT DESIGNNAME FROM DESIGN WHERE DESIGNCODE=? ";
      String setid  ="SELECT DESCRIPTION FROM SetDB WHERE SETID=? ";
      String setsize  ="SELECT DESCRIPTION FROM SETSIZEDB WHERE SETSIZE=? ";
      String art_size  ="SELECT SIZEDESC FROM SIZE_DB WHERE SIZEDESC=? ";
      String dsn  ="SELECT DESCRIPTION FROM DSNnameDB WHERE DSNnameID=? ";
     
    static PreparedStatement psQCProdQuery;
    static PreparedStatement psQCInspAmtQuery;
    static PreparedStatement psQCRWQuery;
    static PreparedStatement psQCRJQuery;
    static PreparedStatement psSelRWDescQuery;
    static PreparedStatement psSelRJDescQuery;
    static PreparedStatement psSelQCQuery;
    static PreparedStatement psSelRepairQCRec;
    static PreparedStatement psSelRejectMatRec;
    static PreparedStatement psSelRejectEWRec;
    static PreparedStatement psSelTotalPcsIns;
    static PreparedStatement pscheckorderQty;
    static PreparedStatement psempname;
    static PreparedStatement psbkProd,psppb;
    static PreparedStatement psarticle;
      static PreparedStatement pssetid;
        static PreparedStatement pssetsize;
          static PreparedStatement psart_size;
          static PreparedStatement psdsn;
          
    
    public QCReport(){
        super(new BorderLayout());
        
        selDateColName.add(BTrek.getRBString("TCPCDayNo"));
        selDateColName.add(BTrek.getRBString("TCPCSelDay"));
        
        MOColName = new Vector();
        MOColName.add(BTrek.getRBString("MONo"));
        MOColName.add(BTrek.getRBString("MODesign"));
        MOColName.add(BTrek.getRBString("TDsnColor"));
        //MOColName.add(BTrek.getRBString("CSDBSize"));
        MOColName.add(BTrek.getRBString("TArticleSize"));
        MOColName.add(BTrek.getRBString("SDBCodeShort"));
        MOColName.add(BTrek.getRBString("SsizeDBCodeShort"));
        MOColName.add("DesignID");
        
        RWColName = new Vector();
        RWColName.add(BTrek.getRBString("TCODBOpCode"));
        RWColName.add(BTrek.getRBString("TCODBDesc"));
        RWColName.add(BTrek.getRBString("TCELEmpID"));
        RWColName.add(BTrek.getRBString("TCELEmpNameS"));
        RWColName.add(BTrek.getRBString("TCProdAmtProd"));
        RWColName.add(BTrek.getRBString("Qty"));
        RWColName.add(BTrek.getRBString("TC%"));
        
        RJColName = new Vector();
        RJColName.add(BTrek.getRBString("TCQCDBMat"));
        RJColName.add(BTrek.getRBString("TCQCDBMatDesc"));
        RJColName.add(BTrek.getRBString("QCStn"));
        RJColName.add("QC"+BTrek.getRBString("TCELEmpID"));
        RJColName.add(BTrek.getRBString("Qty"));
        RJColName.add(BTrek.getRBString("TC%"));
        
        RJEWColName = new Vector();
        RJEWColName.add(BTrek.getRBString("TCELEmpID"));
        RJEWColName.add(BTrek.getRBString("TCELEmpNameS"));
        RJEWColName.add(BTrek.getRBString("TCQCDBEw"));
        RJEWColName.add(BTrek.getRBString("TCQCDBEwDesc"));
        RJEWColName.add(BTrek.getRBString("TCODBOpCode"));
        RJEWColName.add(BTrek.getRBString("TCODBDesc"));
        RJEWColName.add(BTrek.getRBString("QCStn"));
        RJEWColName.add("QC"+BTrek.getRBString("TCELEmpID"));
        RJEWColName.add(BTrek.getRBString("Qty"));
        RJEWColName.add("%");
        
        RJEWColNameByWorkReject = new Vector();
        RJEWColNameByWorkReject.add(BTrek.getRBString("TCELEmpID"));
        RJEWColNameByWorkReject.add(BTrek.getRBString("TCELEmpNameS"));
        RJEWColNameByWorkReject.add(BTrek.getRBString("TCQCDBEw"));
        RJEWColNameByWorkReject.add(BTrek.getRBString("TCQCDBEwDesc"));
        RJEWColNameByWorkReject.add(BTrek.getRBString("QCStn"));
        RJEWColNameByWorkReject.add("QC"+BTrek.getRBString("TCELEmpID"));
        RJEWColNameByWorkReject.add(BTrek.getRBString("Qty"));
        RJEWColNameByWorkReject.add("%");
        
        initPreparedStatement();
        
        reportPanel = this;
        createContent();
    }
    
    
    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psQCProdQuery = BTrek.getMasterDB().getPreStat(QCProdQuery);//not use
            psQCInspAmtQuery = BTrek.getDB().getPreStat(QCInspAmtQuery);//not use
            psQCRWQuery = BTrek.getDB().getPreStat(QCRWQuery);//not use
            psQCRJQuery = BTrek.getDB().getPreStat(QCRJQuery);//not use
            psSelRWDescQuery = BTrek.getMasterDB().getPreStat(selRWDescQuery);//not use
            psSelRJDescQuery = BTrek.getDB().getPreStat(selRJDescQuery);//not use
            psSelQCQuery = BTrek.getDB().getPreStat(selQCQuery);
            psSelRepairQCRec = BTrek.getDB().getPreStat(selRepairQCRec);
            psSelRejectMatRec = BTrek.getDB().getPreStat(selRejectMatRec);
            psSelRejectEWRec = BTrek.getDB().getPreStat(selRejectEWRec);
            psSelTotalPcsIns = BTrek.getDB().getPreStat(selTotalPcsIns);
            pscheckorderQty = BTrek.getMasterDB().getPreStat(checkorderQty);
            psempname=BTrek.getMasterDB().getPreStat(empname);
            psbkProd= BTrek.getMasterDB().getPreStat(bkProd);
            psppb =  BTrek.getMasterDB().getPreStat(ppb);
            psarticle =  BTrek.getMasterDB().getPreStat(article);
             psdsn =  BTrek.getMasterDB().getPreStat(dsn);
              psart_size=  BTrek.getMasterDB().getPreStat(art_size);
               pssetid =  BTrek.getMasterDB().getPreStat(setid);
                pssetsize =  BTrek.getMasterDB().getPreStat(setsize);
                
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,"QCReport: initPreparedStatement()\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void createContent(){
        MOFrame = new SimpleInternalFrame(BTrek.getRBString("QCRPTFrameTitle"));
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
        
        MOTxt = new JTextField();
        designCodeTxt = new JTextField();
        colorTxt = new JTextField();
        sizeTxt = new JTextField();
        totalInspTxt = new JTextField();
        prodLineTxt = new JTextField();
        setIDTxt = new JTextField();
       setsizeTxt = new JTextField();
       dsnTxt = new JTextField();
        MOTxt.setEditable(false);
        designCodeTxt.setEditable(false);
        colorTxt.setEditable(false);
        sizeTxt.setEditable(false);
        totalInspTxt.setEditable(false);
        prodLineTxt.setEditable(false);
        setIDTxt.setEditable(false);
        setsizeTxt.setEditable(false);
       dsnTxt.setEditable(false);
        totalProdTxt= new JTextField();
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
        TotalDefectQtyTxt = new JTextField();
        TotalProdLossTxt = new JTextField();
        
        RWPanel = new JPanel(new BorderLayout());
        RJPanel = new JPanel(new BorderLayout());
        RJEWPanel = new JPanel(new BorderLayout());
        
        RWPercentTxt.setEditable(false);
        RJPercentTxt.setEditable(false);
        RJEWPercentTxt.setEditable(false);
        TotalRpQtyTxt.setEditable(false);
        TotalRJMatQtyTxt.setEditable(false);
        TotalRJMatLossTxt.setEditable(false);
        TotalRJEWQtyTxt.setEditable(false);
        TotalRJEWLossTxt.setEditable(false);
        TotalDefectQtyTxt.setEditable(false);
        TotalProdLossTxt.setEditable(false);
        
        totalInspTxt.setText("0");
        TotalDefectQtyTxt.setText("0");
        TotalProdLossTxt.setText("0");
        RWPercentTxt.setText("0.0");
        RJPercentTxt.setText("0.0");
        RJEWPercentTxt.setText("0.0");
        TotalRJMatLossTxt.setText("0");
        totalProdTxt.setText("0");
        ByWorkReject = new JRadioButton(BTrek.getRBString("QCRPTRejectEWViewWorkRejQty"));
        ByAll = new JRadioButton(BTrek.getRBString("QCRPTRejectEWViewAllQty"));
        
        ByWorkReject.setOpaque(false);
        ByAll.setOpaque(false);
        ByAll.setSelected(true);
                
        ByWorkReject.addActionListener(this);
        ByAll.addActionListener(this);
        
        // ---- create table ----------
        MOTable = new JTable();
        ListSelectionModel MOLSM = MOTable.getSelectionModel();
        MOLSM.addListSelectionListener(this);
        MOTableSclPane = new JScrollPane(MOTable);
        MOTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        MOTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        MOTableSclPane.setBorder(new MatteBorder(0,0,0,1,
                Color.LIGHT_GRAY));
        
        MOTableSclPane.getViewport().setBackground(Color.WHITE);
        
        RJTable = new JTable();
        RWTable = new JTable();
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
                "R:P, 2dlu, 60dlu, 5dlu, "+       //MO & design
                "R:P, 2dlu, 60dlu, 5dlu, "+   //color + size
                "R:P, 2dlu, 40dlu, 5dlu,"+    //TotalPiece & ProductionLine
                "R:P, 2dlu, 40dlu, 5dlu:G",    //TotalDefectQty & TotalProductionLoss
                "5dlu, F:P, 1dlu, P, 5dlu, P, 5dlu"         //2 rows
                );
        PanelBuilder defectInfoBuilder = new PanelBuilder(defectInfoForm);
        
        CellConstraints cc = new CellConstraints();
        defectInfoBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        defectInfoBuilder.add(MOTxt, cc.xy(4,2));
        defectInfoBuilder.addLabel(BTrek.getRBString("MODesign"), cc.xy(2,4));
        defectInfoBuilder.add(designCodeTxt, cc.xy(4,4));
        defectInfoBuilder.addLabel(BTrek.getRBString("TDsnColor"), cc.xy(6,2));
        defectInfoBuilder.add(colorTxt, cc.xy(8,2));
        defectInfoBuilder.addLabel(BTrek.getRBString("TArticleSize"), cc.xy(6,4));
        defectInfoBuilder.add(sizeTxt, cc.xy(8,4));
        defectInfoBuilder.addLabel(BTrek.getRBString("GSProdLn"), cc.xy(10,2));
        defectInfoBuilder.add(prodLineTxt, cc.xy(12,2));
        defectInfoBuilder.addLabel(BTrek.getRBString("QCRPTTotalPcs"), cc.xy(14,2));
        defectInfoBuilder.add(totalInspTxt, cc.xy(16,2));
        defectInfoBuilder.addLabel(BTrek.getRBString("QCRPTTotalDefQty"), cc.xy(10,4));
        defectInfoBuilder.add(TotalDefectQtyTxt, cc.xy(12,4));
        defectInfoBuilder.addLabel(BTrek.getRBString("ProdTotalProd"), cc.xy(14,4));
        defectInfoBuilder.add(totalProdTxt, cc.xy(16,4));
        defectInfoBuilder.add(setIDTxt, cc.xy(4,6));
        defectInfoBuilder.addLabel(BTrek.getRBString("SDBCodeShort"), cc.xy(2,6));
        defectInfoBuilder.add(setsizeTxt, cc.xy(8,6));
        defectInfoBuilder.addLabel(BTrek.getRBString("SsizeDBCodeShort"), cc.xy(6,6));
        defectInfoBuilder.getPanel().setBackground(GRAY_BKGRD);
        defectInfoBuilder.setBorder(new MatteBorder(0,0,1,0,
                Color.LIGHT_GRAY));
        // -------------- creating Repair/Reject charts & tables ----------------
        FormLayout RWForm = new FormLayout("5dlu, P, 2dlu, 45dlu, 1dlu, P, 5dlu, P, 5dlu, 45dlu, 0dlu:G, 5dlu ", //RP
                "3dlu, F:P, 1dlu, F:P:G, 3dlu"         //2 rows
                );
        PanelBuilder RWBuilder = new PanelBuilder(RWForm);
        RWBuilder.addTitle(BTrek.getRBString("TCQCRepair"), cc.xy(2,2));
        RWBuilder.add(RWPercentTxt, cc.xy(4,2));
        RWBuilder.addLabel("%", cc.xy(6,2));
        RWBuilder.addTitle(BTrek.getRBString("TCQCRepairQty"), cc.xy(8,2));
        RWBuilder.add(TotalRpQtyTxt, cc.xy(10,2));
        RWBuilder.add(RWPanel, cc.xywh(2,4,10,1));
        RWBuilder.getPanel().setBorder(new MatteBorder(0,0,1,0,
                Color.LIGHT_GRAY));
        
        QCTabPane.addTab(BTrek.getRBString("TCQCRepair"), RWBuilder.getPanel());
        
        FormLayout RJForm = new FormLayout("5dlu, P, 2dlu, 45dlu, 1dlu, P, 5dlu, P, 5dlu, 45dlu, 5dlu, P, 5dlu, 45dlu, 0dlu:G, 5dlu", //MO
                "3dlu, F:P, 1dlu, F:P:G, 3dlu"         //2 rows
                );
        PanelBuilder RJBuilder = new PanelBuilder(RJForm);
        RJBuilder.addTitle(BTrek.getRBString("QCRPTRejectMat"), cc.xy(2,2));
        RJBuilder.add(RJPercentTxt, cc.xy(4,2));
        RJBuilder.addLabel("%", cc.xy(6,2));
        RJBuilder.addTitle(BTrek.getRBString("QCRPTRejectMatQty"), cc.xy(8,2));
        RJBuilder.add(TotalRJMatQtyTxt, cc.xy(10,2));
        RJBuilder.add(RJPanel, cc.xywh(2,4,14,1));
        QCTabPane.addTab(BTrek.getRBString("QCRPTRejectMat"), RJBuilder.getPanel());
        FormLayout RJEWForm = new FormLayout("5dlu, P, 2dlu, 45dlu, 1dlu, P, 5dlu, P, 5dlu, 45dlu, 5dlu, P, 5dlu, 45dlu, 0dlu:G, 5dlu", //MO
                "3dlu, F:P, 1dlu, F:P, 1dlu, F:P:G, 3dlu"         //2 rows
                );
        PanelBuilder RJEWBuilder = new PanelBuilder(RJEWForm);
        RJEWBuilder.addTitle(BTrek.getRBString("TCQCRejectWork"), cc.xy(2,2));
        RJEWBuilder.add(RJEWPercentTxt, cc.xy(4,2));
        RJEWBuilder.addLabel("%", cc.xy(6,2));
        RJEWBuilder.addTitle(BTrek.getRBString("TCQCRejectWorkQty"), cc.xy(8,2));
        RJEWBuilder.add(TotalRJEWQtyTxt, cc.xy(10,2));
        RButtonTicket = new ButtonGroup();
        RButtonTicket.add(ByWorkReject);
        RButtonTicket.add(ByAll);
        
        RJEWBuilder.add(ByWorkReject, cc.xywh(2,4,3,1));
        RJEWBuilder.add(ByAll, cc.xywh(8,4,3,1));
        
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
    //creating color table after
    public void displayMOTable(){
        MOTable.setModel(new MyTableModel(CombQCdata, MOColName));
        //adjust the width
        int [] width = {100,100,80,80,80,80,80};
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
        centerColVec.add(new Integer(2));
        centerColVec.add(new Integer(3));
        
        MOTable.setDefaultRenderer(String.class,
                new ProdTableCellRenderer(altPosVec, centerColVec, MOTable, RGBFlag));
        MOTable.setDefaultRenderer(Integer.class,
                new ProdTableCellRenderer(altPosVec, centerColVec, MOTable, RGBFlag));
        MOTable.setDefaultRenderer(Color.class,
                new ProdTableCellRenderer(altPosVec, centerColVec, MOTable, RGBFlag));
    }
    
    public void displayRJMatTable(){
        GregorianCalendar calTmp = new GregorianCalendar();
        Vector RejectMatQCdata =  new Vector();
        TotalRJMatQty = 0;
        intTotalRJMatQty = 0;
        boolean RJMATEXIST = false;
        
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
                String directory = "D:\\SMARTMRT\\QC\\QCREJECTMATREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                RJMatRowData = BTrek.get_empdata().QCMOreportrejectmat(directory, startDate, endDate, MOTxt.getText(), designCodeTxt.getText(), colorTxt.getText(),  sizeTxt.getText());
                psSelRejectMatRec.setString(1, BTrek.getProductionLine());
                gettotalpcs(y, mm);
                for(int k=0; k < RJMatRowData.size(); k++){
                    TotalRJMatQty = TotalRJMatQty + Float.parseFloat(((Vector)RJMatRowData.elementAt(k)).elementAt(4).toString());//incharge of qcemp (+2)
                    intTotalRJMatQty = intTotalRJMatQty + Integer.parseInt(((Vector)RJMatRowData.elementAt(k)).elementAt(4).toString());//incharge of qcemp (+2)
                }
                
                for(int j=0; j < RJMatRowData.size(); j++){
                    Vector completeQCRow = new Vector();
                    float RejectMat_Qty = Float.parseFloat(((Vector)RJMatRowData.elementAt(j)).elementAt(4).toString());
                    completeQCRow.add(((Vector)RJMatRowData.elementAt(j)).elementAt(0));
                    completeQCRow.add(((Vector)RJMatRowData.elementAt(j)).elementAt(1));
                    completeQCRow.add(((Vector)RJMatRowData.elementAt(j)).elementAt(2));//incharge of qcemp (+2)
                    completeQCRow.add(((Vector)RJMatRowData.elementAt(j)).elementAt(3));//incharge of qcemp (+2)
                    completeQCRow.add(((Vector)RJMatRowData.elementAt(j)).elementAt(4));
                    RejectMatQCdata.add(completeQCRow);
                }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
            }
        }
        
        int TotalMATQty = 0;
        Vector finalRJMatVec = new Vector();
        float totalprdAmt = Float.parseFloat(totalProdTxt.getText());
        for(int m=0; m < RejectMatQCdata.size(); m++){
            Vector finalRJMatRow = new Vector();
            
            if(finalRJMatVec.size()>0){
                
                for(int n=0; n < finalRJMatVec.size(); n++){
                    if(((Vector)finalRJMatVec.elementAt(n)).elementAt(0).toString().equals(((Vector)RejectMatQCdata.elementAt(m)).elementAt(0).toString())){
                        
                        RJMATEXIST = true;
                        TotalMATQty = Integer.parseInt(((Vector)finalRJMatVec.elementAt(n)).elementAt(4).toString()) + Integer.parseInt(((Vector)RejectMatQCdata.elementAt(m)).elementAt(4).toString());//incharge of qcemp (+2)
                        finalRJMatVec.removeElementAt(n);
                        finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(0));
                        finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(1));
                        finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(2));//incharge of qcemp (+2)
                        finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(3));//incharge of qcemp (+2)
                        finalRJMatRow.add(new Integer(TotalMATQty));
                       // finalRJMatRow.add(new Float(Math.round((TotalMATQty*1000)/TotalRJMatQty)/(float)10));
                         finalRJMatRow.add(new Float(Math.round((TotalMATQty*1000)/totalprdAmt)/(float)10));
                        finalRJMatVec.add(finalRJMatRow);
                    }
                }
                if(RJMATEXIST == false){
                    float finalRjMat_Qty = Float.parseFloat(((Vector)RejectMatQCdata.elementAt(m)).elementAt(4).toString());//incharge of qcemp (+2)
                    finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(0));
                    finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(1));
                    finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(2));
                    finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(3));//incharge of qcemp (+2)
                    finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(4));//incharge of qcemp (+2)
                    finalRJMatRow.add(new Float(Math.round((finalRjMat_Qty*1000)/totalprdAmt)/(float)10));
                    finalRJMatVec.add(finalRJMatRow);
                }
            }else{
                float finalRjMat_Qty = Float.parseFloat(((Vector)RejectMatQCdata.elementAt(m)).elementAt(4).toString());//incharge of qcemp (+2)
                finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(0));
                finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(1));
                finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(2));
                finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(3));//incharge of qcemp (+2)
                finalRJMatRow.add(((Vector)RejectMatQCdata.elementAt(m)).elementAt(4));//incharge of qcemp (+2)
                finalRJMatRow.add(new Float(Math.round((finalRjMat_Qty*1000)/totalprdAmt)/(float)10));
                finalRJMatVec.add(finalRJMatRow);
            }
            RJMATEXIST = false;
        }
        TotalRJMatQtyTxt.setText(String.valueOf(intTotalRJMatQty));
        
        RJTable.setModel(new MyTableModel(finalRJMatVec, RJColName));
        //adjust the width
        int [] width = {150,200,80,60,80,60};
        
        TableColumn column = null;
        
        for(int i=0; i < RJTable.getColumnCount(); i++){
            column = RJTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==1){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==2){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==3){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
        RJTable.getTableHeader().setReorderingAllowed(false);
        RJTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }
    
    //creating color table after
    public void displayRepairTable(){
        GregorianCalendar calTmp = new GregorianCalendar();
        Vector RepairQCdata =  new Vector();
        TotalRepairQty = 0;
        intTotalRepairQty = 0;
         hangerqty=0;
         finalrepair=0;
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
                String combinesize="";
                gettotalpcs(y,mm);
                if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
                    combinesize= sizeTxt.getText();
                else
                    combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                String prodid = MOTxt.getText()+colorTxt.getText()+combinesize;
                RepairData = BTrek.get_empdata().QCMOreportrepair(directory, startDate, endDate, MOTxt.getText(), designCodeTxt.getText(), colorTxt.getText(),  combinesize);
              
                for(int k=0; k < RepairData.size(); k++){
                    TotalRepairQty = TotalRepairQty + Float.parseFloat(((Vector)RepairData.elementAt(k)).elementAt(4).toString());
                    
                    intTotalRepairQty = intTotalRepairQty + Integer.parseInt(((Vector)RepairData.elementAt(k)).elementAt(4).toString());
                    
                }
                
                    
                psppb.setString(1, MOTxt.getText());
                psppb.setString(2, colorTxt.getText());
               psppb.setString(3, combinesize);
                ResultSet orderrs=psppb.executeQuery();
                while(orderrs.next())
                {
                    hangerqty=(Integer.parseInt(orderrs.getString("PPB")));
                }
                
                finalrepair=(intTotalRepairQty/hangerqty);
                for(int j=0; j < RepairData.size(); j++){
                    Vector completeQCRow = new Vector();
                    float Repair_Qty = Float.parseFloat(((Vector)RepairData.elementAt(j)).elementAt(4).toString());
                    String totalpcs_dir ="D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                    int eachtotalpcs= BTrek.get_empdata().QC_MOTotalProEachRow(totalpcs_dir, startDate, endDate, ((Vector)RepairData.elementAt(j)).elementAt(2).toString(),
                            ((Vector)RepairData.elementAt(j)).elementAt(0).toString(),prodid);
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(0));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(1));
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(2));
                    psempname.setString(1, ((Vector)RepairData.elementAt(j)).elementAt(2).toString());
                    ResultSet rs_empname=psempname.executeQuery();
                    String emp_name="";
                    while(rs_empname.next()){
                        emp_name = rs_empname.getString("empname");
                    }rs_empname.close();
                    completeQCRow.add(emp_name);
                    completeQCRow.add(eachtotalpcs);
                    completeQCRow.add(((Vector)RepairData.elementAt(j)).elementAt(4));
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
        
        int sumRepair_Qty = 0,totalpcs=0;
      //  float totalprodAmt = Float.parseFloat(totalProdTxt.getText());
        Vector finalRepairQCVec = new Vector();
        for(int m=0; m < RepairQCdata.size(); m++){
            Vector finalQCRow = new Vector();
            
            
            if(finalRepairQCVec.size() > 0){
                
                for(int n=0; n < finalRepairQCVec.size(); n++){
                    
                    if(((Vector)finalRepairQCVec.elementAt(n)).elementAt(0).toString().equals(((Vector)RepairQCdata.elementAt(m)).elementAt(0).toString()) &&
                            ((Vector)finalRepairQCVec.elementAt(n)).elementAt(2).toString().equals(((Vector)RepairQCdata.elementAt(m)).elementAt(2).toString())){
                        
                        RepairExist = true;
                        sumRepair_Qty = Integer.parseInt(((Vector)finalRepairQCVec.elementAt(n)).elementAt(5).toString()) + Integer.parseInt(((Vector)RepairQCdata.elementAt(m)).elementAt(5).toString());
                        finalRepairQCVec.removeElementAt(n);
                        totalpcs=Integer.parseInt(((Vector)RepairQCdata.elementAt(m)).elementAt(4).toString());
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(0));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(1));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(2));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(3));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(4));
                        finalQCRow.add(new Integer(sumRepair_Qty/hangerqty));
//                        finalQCRow.add(new Float(Math.round((sumRepair_Qty*1000)/TotalRepairQty)/(float)10));
                        finalQCRow.add(new Float(Math.round(((sumRepair_Qty/hangerqty)*1000)/totalpcs)/(float)10));
                        finalRepairQCVec.add(finalQCRow);
                    }
                }
                if(RepairExist == false){
                    
                    float finalRepair_Qty = Float.parseFloat(((Vector)RepairQCdata.elementAt(m)).elementAt(5).toString());
                    totalpcs=Integer.parseInt(((Vector)RepairQCdata.elementAt(m)).elementAt(4).toString());
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(0));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(1));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(2));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(3));
                    finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(4));
                    finalQCRow.add(new Float(Math.round(((finalRepair_Qty/hangerqty)))));
                    finalQCRow.add(new Float(Math.round(((finalRepair_Qty/hangerqty)*1000)/totalpcs)/(float)10));
                    finalRepairQCVec.add(finalQCRow);
                }
                
            }else{
                
                float finalRepair_Qty = Float.parseFloat(((Vector)RepairQCdata.elementAt(m)).elementAt(5).toString());
                totalpcs=Integer.parseInt(((Vector)RepairQCdata.elementAt(m)).elementAt(4).toString());
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(0));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(1));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(2));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(3));
                finalQCRow.add(((Vector)RepairQCdata.elementAt(m)).elementAt(4));
               finalQCRow.add(new Float(Math.round(((finalRepair_Qty/hangerqty)))));
                finalQCRow.add(new Float(Math.round(((finalRepair_Qty/hangerqty)*1000)/totalpcs)/(float)10));
                finalRepairQCVec.add(finalQCRow);
            }
            RepairExist = false;
        }
        
        TotalRpQtyTxt.setText(String.valueOf(finalrepair));
        
        RWTable.setModel(new MyTableModel(finalRepairQCVec, RWColName));
        //adjust the width
        int [] width = {100,200,80,200,60,60,60};
        TableColumn column = null;
        
        for(int i=0; i < RWTable.getColumnCount(); i++){
            column = RWTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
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
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==4){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==5){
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
            String combinesize="";
            if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
                combinesize= sizeTxt.getText();
            else
                combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
            try{
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year egD.2013
                String mm= d.substring(5, 7); 
                String directory = "D:\\SMARTMRT\\QC\\QCREJECTWREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                RJEWRowData = BTrek.get_empdata().QCMOreportrejectw(directory, startDate, endDate, MOTxt.getText(), designCodeTxt.getText(), colorTxt.getText(),  combinesize);
                psSelRejectEWRec.setString(1, BTrek.getProductionLine());
                gettotalpcs(y, mm);
                for(int k=0; k < RJEWRowData.size(); k++){
                    TotalRJEWQty = TotalRJEWQty + Float.parseFloat(((Vector)RJEWRowData.elementAt(k)).elementAt(8).toString());//incharge of qcemp (+2)
                    intTotalRJEWQty = intTotalRJEWQty + Integer.parseInt(((Vector)RJEWRowData.elementAt(k)).elementAt(8).toString());//incharge of qcemp (+2)
                }
                
                for(int j=0; j < RJEWRowData.size(); j++){
                    Vector completeQCRow = new Vector();
                    float RejectEW_Qty = Float.parseFloat(((Vector)RJEWRowData.elementAt(j)).elementAt(8).toString());//incharge of qcemp (+2)
                    String empid = ((Vector)RJEWRowData.elementAt(j)).elementAt(0).toString();
                    psempname.setString(1, empid);
                    ResultSet rs_empname=psempname.executeQuery();
                    String emp_name="";
                    while(rs_empname.next()){
                        emp_name = rs_empname.getString("empname");
                    }rs_empname.close();
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(0));
                    completeQCRow.add(emp_name);//add(emp_name);
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(2));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(3));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(4));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(5));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(6));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(7));//incharge of qcemp (+2)
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(8));//incharge of qcemp (+2)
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
         float totalprodAmt = Float.parseFloat(totalProdTxt.getText());
        Vector finalRJEWVec = new Vector();
        for(int m=0; m < RejectEWQCdata.size(); m++){
            Vector finalRJEWRow = new Vector();
            
            if(finalRJEWVec.size()>0){
                
                for(int n=0; n<finalRJEWVec.size();n++){
                    if(((Vector)finalRJEWVec.elementAt(n)).elementAt(0).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(2).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2).toString()) &&
                            ((Vector)finalRJEWVec.elementAt(n)).elementAt(4).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4).toString())){
                        
                        RJEWEXIST = true;
                        TotalEWQty = Integer.parseInt(((Vector)finalRJEWVec.elementAt(n)).elementAt(8).toString()) + Integer.parseInt(((Vector)RejectEWQCdata.elementAt(m)).elementAt(8).toString());//incharge of qcemp (+2)
                        finalRJEWVec.removeElementAt(n);
                        finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(7));//incharge of qcemp (+2)
                        finalRJEWRow.add(new Integer(TotalEWQty));
                       // finalRJEWRow.add(new Float(Math.round((TotalEWQty*1000)/TotalRJEWQty)/(float)10));
                         finalRJEWRow.add(new Float(Math.round((TotalEWQty*1000)/totalprodAmt)/(float)10));
                        finalRJEWVec.add(finalRJEWRow);
                        
                    }
                }
                
                if(RJEWEXIST == false){
                    float finalRjEW_Qty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(m)).elementAt(8).toString());//incharge of qcemp (+2)
                    finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(7));//incharge of qcemp (+2)
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(8));//incharge of qcemp (+2)
                    finalRJEWRow.add(new Float(Math.round((finalRjEW_Qty*1000)/totalprodAmt)/(float)10));
                    finalRJEWVec.add(finalRJEWRow);
                }
                
            }else{
                
                float finalRjEW_Qty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(m)).elementAt(8).toString());//incharge of qcemp (+2)
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(7));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(8));
                finalRJEWRow.add(new Float(Math.round((finalRjEW_Qty*1000)/totalprodAmt)/(float)10));
                finalRJEWVec.add(finalRJEWRow);
            }
            
            RJEWEXIST = false;
        }
        TotalRJEWQtyTxt.setText(String.valueOf(intTotalRJEWQty));
        RJEWTable.setModel(new MyTableModel(finalRJEWVec, RJEWColName));
        //adjust the width
        int [] width = {150,200,150,200,150,200,80,80,80,60};
        
        TableColumn column = null;
        
        for(int i=0; i < RJEWTable.getColumnCount(); i++){
            column = RJEWTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
            
            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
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
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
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
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==7){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
        RJEWTable.getTableHeader().setReorderingAllowed(false);
        RJEWTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }
    
    public void displayRJEWTableByWorkReject(){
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
                String combinesize="";
                if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
                    combinesize= sizeTxt.getText();
                else
                    combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                psSelRejectEWRec.setString(1, BTrek.getProductionLine());
                psSelRejectEWRec.setString(2, MOTxt.getText());
                psSelRejectEWRec.setString(3, designCodeTxt.getText());
                psSelRejectEWRec.setString(4, colorTxt.getText());
                psSelRejectEWRec.setString(5, combinesize);
                psSelRejectEWRec.setDate(6, new java.sql.Date(startDate.getTime()));
                psSelRejectEWRec.setDate(7, new java.sql.Date(endDate.getTime()));
                
                RJEWRowData = BTrek.getDB().preQueryToVector(psSelRejectEWRec);
                
                for(int k=0; k < RJEWRowData.size(); k++){
                    TotalRJEWQty = TotalRJEWQty + Float.parseFloat(((Vector)RJEWRowData.elementAt(k)).elementAt(8).toString());
                    intTotalRJEWQty = intTotalRJEWQty + Integer.parseInt(((Vector)RJEWRowData.elementAt(k)).elementAt(8).toString());
                }
                
                for(int j=0; j < RJEWRowData.size(); j++){
                    Vector completeQCRow = new Vector();
                    float RejectEW_Qty = Float.parseFloat(((Vector)RJEWRowData.elementAt(j)).elementAt(8).toString());
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(0));
                    psempname.setString(1, ((Vector)RJEWRowData.elementAt(j)).elementAt(0).toString());
                    ResultSet rs_empname=psempname.executeQuery();
                    String emp_name="";
                    while(rs_empname.next()){
                        emp_name = rs_empname.getString("empname");
                    }rs_empname.close();
                    completeQCRow.add(emp_name);
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(2));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(3));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(6));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(7));
                    completeQCRow.add(((Vector)RJEWRowData.elementAt(j)).elementAt(8));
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
        float totalprodAmt = Float.parseFloat(totalProdTxt.getText());
        Vector finalRJEWVec = new Vector();
        for(int m=0; m < RejectEWQCdata.size(); m++){
            Vector finalRJEWRow = new Vector();
            if(finalRJEWVec.size()>0){
                
                for(int n=0; n<finalRJEWVec.size();n++){
                    
                    if(((Vector)finalRJEWVec.elementAt(n)).elementAt(2).toString().equals(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2).toString())){
                        RJEWEXIST = true;
                        
                        TotalEWQty = Integer.parseInt(((Vector)finalRJEWVec.elementAt(n)).elementAt(4).toString()) + Integer.parseInt(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6).toString());
                        
                        finalRJEWVec.removeElementAt(n);
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                        finalRJEWRow.add(new Integer(TotalEWQty));
                        //finalRJEWRow.add(new Float(Math.round((TotalEWQty*1000)/TotalRJEWQty)/(float)10));
                        finalRJEWRow.add(new Float(Math.round((TotalEWQty*1000)/totalprodAmt)/(float)10));
                        finalRJEWVec.add(finalRJEWRow);
                    }
                }
                
                if(RJEWEXIST == false){
                    float finalRjEW_Qty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6).toString());
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                    finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                    finalRJEWRow.add(new Float(Math.round((finalRjEW_Qty*1000)/totalprodAmt)/(float)10));
                    finalRJEWVec.add(finalRJEWRow);
                }
                
            }else{
                float finalRjEW_Qty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6).toString());
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(0));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(1));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(2));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(3));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(4));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(5));
                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(m)).elementAt(6));
                finalRJEWRow.add(new Float(Math.round((finalRjEW_Qty*1000)/totalprodAmt)/(float)10));
                finalRJEWVec.add(finalRJEWRow);
            }
            
            RJEWEXIST = false;
        }
        TotalRJEWQtyTxt.setText(String.valueOf(intTotalRJEWQty));
        RJEWTable.setModel(new MyTableModel(finalRJEWVec, RJEWColNameByWorkReject));
        //adjust the width
        int [] width = {150,200,150,200,80,60,60,60};
        
        TableColumn column = null;
        
        for(int i=0; i < RJEWTable.getColumnCount(); i++){
            column = RJEWTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
            
            if(i==0){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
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
                colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==4){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }else if(i==5){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
        RJEWTable.getTableHeader().setReorderingAllowed(false);
        RJEWTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }
    
    public void displayTotalPcsIns(){
        TotalPcsIns = 0;
            try {
                String combinesize="";
                if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
                    combinesize= sizeTxt.getText();
                else
                    combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                pscheckorderQty.setString(1, MOTxt.getText());
                pscheckorderQty.setString(2, colorTxt.getText());
                pscheckorderQty.setString(3, combinesize);
                ResultSet orderrs=pscheckorderQty.executeQuery();
                while(orderrs.next())
                {
                    TotalPcsIns=(Integer.parseInt(orderrs.getString("ORDERQTTY")));
                }
            } catch (SQLException ex) {
                Logger.getLogger(QCReport.class.getName()).log(Level.SEVERE, null, ex);
            }
        totalInspTxt.setText(String.valueOf(TotalPcsIns));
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
                    
                    if(((Vector)temprepairvec.elementAt(j)).elementAt(0).toString().equals(RWTable.getValueAt(i,0).toString())){
                        chartrecexist = true;
                        totalrppercent = Float.parseFloat(((Vector)temprepairvec.elementAt(j)).elementAt(2).toString()) + Float.parseFloat(RWTable.getValueAt(i,5).toString());
                        
                        temprepairvec.removeElementAt(j);
                        
                        newrow.add(RWTable.getValueAt(i,0));
                        newrow.add(RWTable.getValueAt(i,1));
                        newrow.add(new Float(Math.round(totalrppercent)));
                        temprepairvec.add(newrow);
                    } 
                }
                if(chartrecexist == false){
                        newrow.add(RWTable.getValueAt(i,0));
                        newrow.add(RWTable.getValueAt(i,1));
                        newrow.add(RWTable.getValueAt(i,5));
                        temprepairvec.add(newrow);
                    }
            }else{
                newrow.add(RWTable.getValueAt(i,0));
                newrow.add(RWTable.getValueAt(i,1));
                newrow.add(RWTable.getValueAt(i,5));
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
    
    private void createRJMatChart(){
        // create a dataset...
        DefaultPieDataset data = new DefaultPieDataset();
        for(int i=0; i < RJTable.getRowCount(); i++){
            data.setValue(RJTable.getValueAt(i,1).toString(),
                    Float.parseFloat(RJTable.getValueAt(i,5).toString()));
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
        RJChartPane = new ChartPanel(chart);
        RJChartPane.setPreferredSize(new java.awt.Dimension(RJPanel.getWidth(),
                RJPanel.getHeight()));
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
                    
                    if(((Vector)temprejectwkvec.elementAt(j)).elementAt(0).toString().equals(RJEWTable.getValueAt(i,2).toString())){
                        chartrjexist = true;
                        
                        totalrjpercent = Float.parseFloat(((Vector)temprejectwkvec.elementAt(j)).elementAt(2).toString()) + Float.parseFloat(RJEWTable.getValueAt(i,9).toString());
                        
                        temprejectwkvec.removeElementAt(j);
                        
                        newrow.add(RJEWTable.getValueAt(i,2));
                        
                        newrow.add(RJEWTable.getValueAt(i,3));
                        newrow.add(new Float(totalrjpercent));
                        temprejectwkvec.add(newrow);
                    } 
                }
                if(chartrjexist == false){
                        newrow.add(RJEWTable.getValueAt(i,2));
                        newrow.add(RJEWTable.getValueAt(i,3));
                        newrow.add(RJEWTable.getValueAt(i,9));
                        temprejectwkvec.add(newrow);
                    }
            }else{
                newrow.add(RJEWTable.getValueAt(i,2));
                newrow.add(RJEWTable.getValueAt(i,3));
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
    
    private void createRJEWChartWorkReject(){
        // create a dataset...
        DefaultPieDataset data = new DefaultPieDataset();
        Vector temprejectwkvec = new Vector();
        float totalrjpercent = 0;
        boolean chartrjexist = false;
        
        for(int i=0; i < RJEWTable.getRowCount(); i++){
            Vector newrow = new Vector();
            
            if(temprejectwkvec.size()>0){
                
                for(int j=0; j < temprejectwkvec.size(); j++){
                    if(((Vector)temprejectwkvec.elementAt(j)).elementAt(0).toString().equals(RJEWTable.getValueAt(i,2).toString())){
                        chartrjexist = true;
                        
                        totalrjpercent = Float.parseFloat(((Vector)temprejectwkvec.elementAt(j)).elementAt(2).toString()) + Float.parseFloat(RJEWTable.getValueAt(i,7).toString());
                        temprejectwkvec.removeElementAt(j);
                        
                        newrow.add(RJEWTable.getValueAt(i,2));
                        newrow.add(RJEWTable.getValueAt(i,3));
                        newrow.add(new Float(totalrjpercent));
                        temprejectwkvec.add(newrow);
                    } 
                }
                if(chartrjexist == false){
                        newrow.add(RJEWTable.getValueAt(i,2));
                        newrow.add(RJEWTable.getValueAt(i,3));
                        newrow.add(RJEWTable.getValueAt(i,7));
                        temprejectwkvec.add(newrow);
                    }
            }else{
                newrow.add(RJEWTable.getValueAt(i,2));
                newrow.add(RJEWTable.getValueAt(i,3));
                newrow.add(RJEWTable.getValueAt(i,7));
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
        displayRJMat();
        displayRJEW();
        displayTotalPcsIns();
    }
    public void gettotalpcs(String y,String mm){
        String totalpcs_dir ="D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
//        String totalpcs_dir ="D:\\SMARTMRT\\SMC_Report_Payroll\\SMC_Report_Payroll_multiple.txt";
        String combinesize="";////MOTxt,colorTxt,setIDTxt,setsizeTxt,sizeTxt,designCodeTxt
        if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
            combinesize= sizeTxt.getText();
        else
            combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
        String prodid = MOTxt.getText()+colorTxt.getText()+combinesize;
        int totalpcs = BTrek.get_empdata().QC_MOTotalProduction(totalpcs_dir, startDate, endDate, prodid);
        totalProdTxt.setText(String.valueOf(totalpcs));//intTotalRepairQty
    }
    private void displayRepair(){
       RpprintButton = createMORepairPrintButton(); 
       exportRpButton=new JButton(BTrek.getRBString("ExportButton"));
       ButtonBarBuilder RpbuttonBuilder = new ButtonBarBuilder();
       RpbuttonBuilder.addGridded(RpprintButton);
       RpbuttonBuilder.addUnrelatedGap();
       RpbuttonBuilder.addGridded(exportRpButton);
       exportRpButton.addActionListener(this);
       rpProgBar = new JProgressBar(0,100);
       RpbuttonBuilder.addUnrelatedGap();
       RpbuttonBuilder.addFixedNarrow(rpProgBar);
       RpbuttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
       JPanel RpprintMORepairPane = RpbuttonBuilder.getPanel();
        // refresh the table and then graph
        displayRepairTable();
       
        createRepairChart();
        
        Component [] comp = RWPanel.getComponents();
        for(int i=0; i < comp.length; i++){
            RWPanel.remove(comp[i]);
        }
        if(viewTableIconButton.isSelected()){
            RWPanel.add(RWSPane, BorderLayout.CENTER);
            RWPanel.add(RpprintMORepairPane, BorderLayout.SOUTH);
        } else{
            RWPanel.add(RWChartPane, BorderLayout.CENTER);
        }
        RWPanel.updateUI();
    }
    
    private void displayRJMat(){
       RjMatprintButton = createMORjMatPrintButton(); 
       exportRjmButton=new JButton("Export");
       ButtonBarBuilder RjMatbuttonBuilder = new ButtonBarBuilder();
       RjMatbuttonBuilder.addGridded(RjMatprintButton);
       RjMatbuttonBuilder.addUnrelatedGap();
       RjMatbuttonBuilder.addGridded(exportRjmButton);
       exportRjmButton.addActionListener(this);
       rjmProgBar = new JProgressBar(0,100);
       RjMatbuttonBuilder.addUnrelatedGap();
       RjMatbuttonBuilder.addFixedNarrow(rjmProgBar); 
       RjMatbuttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
       JPanel RjMatprintMORjMatPane = RjMatbuttonBuilder.getPanel();
        
        // refresh the table and then graph
        displayRJMatTable();
        createRJMatChart();
        
        Component [] comp = RJPanel.getComponents();
        for(int i=0; i < comp.length; i++){
            RJPanel.remove(comp[i]);
        }
        if(viewTableIconButton.isSelected()){
            RJPanel.add(RJSPane, BorderLayout.CENTER);
            RJPanel.add(RjMatprintMORjMatPane, BorderLayout.SOUTH);
        } else{
            RJPanel.add(RJChartPane, BorderLayout.CENTER);
        }
        RJPanel.updateUI();
    }
    
    private void displayRJEW(){
       RjewprintButton = createMORjEwPrintButton(); 
       exportRjwButton=new JButton("Export");
       ButtonBarBuilder RjewbuttonBuilder = new ButtonBarBuilder();
       RjewbuttonBuilder.addGridded(RjewprintButton);
       RjewbuttonBuilder.addUnrelatedGap();
       RjewbuttonBuilder.addGridded(exportRjwButton);
       exportRjwButton.addActionListener(this);
       rjwProgBar = new JProgressBar(0,100);
       RjewbuttonBuilder.addUnrelatedGap();
       RjewbuttonBuilder.addFixedNarrow(rjwProgBar); 
       RjewbuttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
       JPanel RjewprintMORjEwPane = RjewbuttonBuilder.getPanel();
        // refresh the table and then graph
       if(ByAll.isSelected()){
            displayRJEWTable();
            createRJEWChart();
       }else if(ByWorkReject.isSelected()){
           displayRJEWTableByWorkReject();
           createRJEWChartWorkReject();
       }
       Component [] comp = RJEWPanel.getComponents();
       for(int i=0; i < comp.length; i++){
            RJEWPanel.remove(comp[i]);
        }
        
       if(viewTableIconButton.isSelected()){
            RJEWPanel.add(RJEWSPane, BorderLayout.CENTER);
            RJEWPanel.add(RjewprintMORjEwPane, BorderLayout.SOUTH);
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
       
        RpprintButton = createMORepairPrintButton();  
        RjMatprintButton = createMORjMatPrintButton();  
        RjewprintButton = createMORjEwPrintButton(); 

        ButtonBarBuilder RpbuttonBuilder = new ButtonBarBuilder();
        RpbuttonBuilder.addFixedNarrow(RpprintButton);
        RpbuttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel RpprintPane = RpbuttonBuilder.getPanel();
        
        ButtonBarBuilder RjMatbuttonBuilder = new ButtonBarBuilder();
        RjMatbuttonBuilder.addFixedNarrow(RjMatprintButton);
        RjMatbuttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel RjMatprintPane = RjMatbuttonBuilder.getPanel();
        
        ButtonBarBuilder RjewbuttonBuilder = new ButtonBarBuilder();
        RjewbuttonBuilder.addFixedNarrow(RjewprintButton);
        RjewbuttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel RjewprintPane = RjewbuttonBuilder.getPanel();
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
                RWPanel.add(RpprintPane, BorderLayout.SOUTH);
            } else{
                RWPanel.add(RWChartPane, BorderLayout.CENTER);
            }
            
            comp = RJPanel.getComponents();
            for(int i=0; i < comp.length; i++){
                RJPanel.remove(comp[i]);
            }
            
            if(viewTableIconButton.isSelected()){
                RJPanel.add(RJSPane, BorderLayout.CENTER);
                RJPanel.add(RjMatprintPane, BorderLayout.SOUTH);
            } else{
                RJPanel.add(RJChartPane, BorderLayout.CENTER);
            }
            
            comp = RJEWPanel.getComponents();
            for(int i=0; i < comp.length; i++){
                RJEWPanel.remove(comp[i]);
            }
            
            if(viewTableIconButton.isSelected()){
                RJEWPanel.add(RJEWSPane, BorderLayout.CENTER);
                RJEWPanel.add(RjewprintPane, BorderLayout.SOUTH);
            } else{
                RJEWPanel.add(RJEWChartPane, BorderLayout.CENTER);
            }
            
            RWPanel.updateUI();
            RJPanel.updateUI();
            RJEWPanel.updateUI();
        } else if(source == viewCalendarButton){
        } else if(source == todayButton){
            dateChooserCal.today();
            viewQCAction();
        } else if(source == clearButton){
            dateChooserCal.clearAllSelection();
            viewQCAction();
        } else if(source == selectAllButton){
            dateChooserCal.selectWholeMonth();
        } else if(source == viewQCButton){
            //update current production
            EWLUTIL.updCurEWL();
            dateChooserCal.refreshDataNUpdCalView();
            viewQCAction();
        }else if(source == ByAll || source == ByWorkReject){
            displayRJEW();
        }
         else if(source ==  exportRpButton)
        {
            exportRpButton.setEnabled(false); 
            isExportRpBtn=true;
            new Thread(new thread1()).start(); //Start the thread
        }
         else if(source ==  exportRjmButton)
        {
            exportRjmButton.setEnabled(false); 
            isExportRjmBtn=true;
            new Thread(new thread1()).start(); //Start the thread
        }
        else if(source ==  exportRjwButton)
        {
            exportRjwButton.setEnabled(false); 
            isExportRjwBtn=true;
            new Thread(new thread1()).start(); //Start the thread
        }
    }
    // find the record store under the selected date
    private void viewQCAction(){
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
                // Put View by Grouping Query into Vector
                
                psSelQCQuery.setString(1, BTrek.getProductionLine());
                psSelQCQuery.setDate(2, new java.sql.Date(startDate.getTime()));
                psSelQCQuery.setDate(3, new java.sql.Date(endDate.getTime()));
                psSelQCQuery.setString(4, BTrek.getProductionLine());
                psSelQCQuery.setDate(5, new java.sql.Date(startDate.getTime()));
                psSelQCQuery.setDate(6, new java.sql.Date(endDate.getTime()));
                psSelQCQuery.setString(7, BTrek.getProductionLine());
                psSelQCQuery.setDate(8, new java.sql.Date(startDate.getTime()));
                psSelQCQuery.setDate(9, new java.sql.Date(endDate.getTime()));
                
                QCdata = BTrek.get_empdata().QCMOREPORT(directory, directory1, startDate, endDate);
                // for each date range put the result data into vector
                // add the record line by line
                
                for(int j=0; j < QCdata.size(); j++){
                    Vector completeQCRow = new Vector();
                    psbkProd.setString(1,((Vector)QCdata.elementAt(j)).elementAt(4).toString());
                    
                    Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                    if(CombQCdata.size() > 0){
                        boolean secondflag=false;
                        for(int l=0; l < CombQCdata.size(); l++){
                            String combinsize="";
                            if(((Vector)CombQCdata.elementAt(l)).elementAt(4).toString().equals("")&&((Vector)CombQCdata.elementAt(l)).elementAt(5).toString().equals(""))
                                combinsize=((Vector)CombQCdata.elementAt(l)).elementAt(3).toString();
                            else 
                                combinsize=((Vector)CombQCdata.elementAt(l)).elementAt(4).toString()+((Vector)CombQCdata.elementAt(l)).elementAt(5).toString()+
                                        ((Vector)CombQCdata.elementAt(l)).elementAt(3).toString()+((Vector)CombQCdata.elementAt(l)).elementAt(1).toString()
                                        +((Vector)CombQCdata.elementAt(l)).elementAt(6).toString();
                          
                            // check if MOTable record exists
                            if(((Vector)CombQCdata.elementAt(l)).elementAt(0).toString().equals(((Vector)QCdata.elementAt(j)).elementAt(1).toString()) && //MONO
                                    ((Vector)CombQCdata.elementAt(l)).elementAt(1).toString().equals(((Vector)QCdata.elementAt(j)).elementAt(2).toString()) &&//COLOR
                                    ((Vector)CombQCdata.elementAt(l)).elementAt(2).toString().equals(((Vector)QCdata.elementAt(j)).elementAt(3).toString()) && //ARTICALE
                     /*articalsize*/((Vector)CombQCdata.elementAt(l)).elementAt(3).toString().equals(((Vector)bkprod.elementAt(0)).elementAt(0)) &&//ARTICALSIZE
                                    ((Vector)CombQCdata.elementAt(l)).elementAt(4).toString().equals(((Vector)bkprod.elementAt(0)).elementAt(1)) &&//SETID
                                    ((Vector)CombQCdata.elementAt(l)).elementAt(5).toString().equals(((Vector)bkprod.elementAt(0)).elementAt(2)) &&//SETSIZE
                                    ((Vector)CombQCdata.elementAt(l)).elementAt(6).toString().equals(((Vector)bkprod.elementAt(0)).elementAt(3))){//SETSIZE
                                    if(combinsize.equals(((Vector)QCdata.elementAt(j)).elementAt(4).toString()))//SIZE
                                        secondflag=true;
                                 MoTableRecExist = true;
                            }
                        }
                        if(MoTableRecExist == false && (!secondflag)){
                            
                            completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(1));
                            completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(2));
                            completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(3));
                            if(bkprod.size()>0){
                                completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(0));
                                completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(1));
                                completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(2));
                                completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(3));
                            }else{
                                completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(4));
                                completeQCRow.add("");
                                completeQCRow.add("");
                                completeQCRow.add("");
                            }
                            CombQCdata.add(completeQCRow);
                        }
                    } else{
//                        psbkProd.setString(1,((Vector)QCdata.elementAt(j)).elementAt(4).toString());
//                        Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                        completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(1));
                        completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(2));
                        completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(3));
                        if(bkprod.size()>0){
                            completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(0));
                            completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(1));
                            completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(2));
                            completeQCRow.add(((Vector)bkprod.elementAt(0)).elementAt(3));
                        }else{
                            completeQCRow.add(((Vector)QCdata.elementAt(j)).elementAt(4));
                            completeQCRow.add("");
                            completeQCRow.add("");
							completeQCRow.add("");
                        }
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
            //System.out.println("chosenDateTxt action fire!: "+chosenDateTxt.getText());
            if(!chosenDateTxt.getText().equals("")){ //to private unnecessary displaySelectedDate function call.
                displaySelectedDate();
            }
        }
    }
    /********************************************
     * ListSelectionListenter -- MO Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        int selectedRow;
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        
        if(le.getValueIsAdjusting()) {
        } else if(lsm.isSelectionEmpty()) {
            MOTxt.setText("");
            designCodeTxt.setText("");
            colorTxt.setText("");
            sizeTxt.setText("");
            prodIDValue = "";
            totalInspTxt.setText("0");
            TotalDefectQtyTxt.setText("0");
            RWPercentTxt.setText("0.0");
            RJPercentTxt.setText("0.0");
            RJEWPercentTxt.setText("0.0");
            setIDTxt.setText("");
            setsizeTxt.setText("");
            dsnTxt.setText("");
            displayDefect();
        } else {
            //Display the selected row in the edit form
            selectedRow = MOTable.getSelectedRow();
            MOTxt.setText(MOTable.getValueAt(selectedRow,0).toString());
            designCodeTxt.setText(MOTable.getValueAt(selectedRow,1).toString());
            colorTxt.setText(MOTable.getValueAt(selectedRow,2).toString());
            sizeTxt.setText(MOTable.getValueAt(selectedRow,3).toString());
            setIDTxt.setText(MOTable.getValueAt(selectedRow,4).toString());
            setsizeTxt.setText(MOTable.getValueAt(selectedRow,5).toString());
           dsnTxt.setText(MOTable.getValueAt(selectedRow,6).toString());
            String combinesize="";
            if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
                combinesize= sizeTxt.getText();
            else
                combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
            prodIDValue = MOTxt.getText() + colorTxt.getText() + combinesize;
            displayDefect();
            float orderqty=0;
            try {
                pscheckorderQty.setString(1, MOTxt.getText());
                pscheckorderQty.setString(2, colorTxt.getText());
                pscheckorderQty.setString(3, combinesize);
                ResultSet orderrs=pscheckorderQty.executeQuery();
                while(orderrs.next())
                {
                    orderqty=(Float.parseFloat(orderrs.getString("ORDERQTTY")));
                }
            } catch (SQLException ex) {
                Logger.getLogger(QCReport.class.getName()).log(Level.SEVERE, null, ex);
            }
            
            TotalDefectQty = intTotalRJMatQty + intTotalRJEWQty + finalrepair;
            TotalDefectQtyTxt.setText(String.valueOf(TotalDefectQty));
            DecimalFormat dFormat = new DecimalFormat("0.00");
           //change formular Math.round
     float totalprodAmt = Float.parseFloat(totalProdTxt.getText());
           float repairpercent = ((finalrepair*100)/totalprodAmt);
           DecimalFormat df = new DecimalFormat("#.##");
           RWPercentTxt.setText(String.valueOf(df.format(repairpercent)));
           float rejectmatpercent = Math.round((TotalRJMatQty*1000)/(float)TotalPcsIns)/(float)10;
           RJPercentTxt.setText(String.valueOf((rejectmatpercent)));
            
           float rejectewpercent = Math.round((TotalRJEWQty*1000)/(float)TotalPcsIns)/(float)10;
           RJEWPercentTxt.setText(String.valueOf((rejectewpercent)));
        }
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
               if(isExportRjmBtn==true) 
               {
                 rjmProgBar.setStringPainted(true);
                 rjmProgBar.setForeground(Color.CYAN);
                 rjmProgBar.setValue(progBarPercent); //Set value
               
                  if(progBarPercent == 100)
                  {
                    exportRjmButton.setEnabled(true);
                  }
               }
               if(isExportRjwBtn==true) 
               {
                 rjwProgBar.setStringPainted(true);
                 rjwProgBar.setForeground(Color.CYAN);
                 rjwProgBar.setValue(progBarPercent); //Set value
               
                  if(progBarPercent == 100)
                  {
                    exportRjwButton.setEnabled(true);
                  }
               }    
    }
    
    public void ExportQCMOData()
   {
      int intTotRepairQty,intTotRJMatQty,intTotRjWrkQty;
      float totRepairQty,totRJMatQty,totRjWrkQty;
      int dtCount;
      int progBarPercent =0;
      int count=0;
      String  moNo,design,siz,colour;
      java.util.Date startDt = null;
      java.util.Date endDt = null;
      
      try
       {
           if(selDateTable.getModel().getRowCount()<=0)
           {
                JOptionPane.showMessageDialog(null, "Please Select Date First");
                exportRpButton.setEnabled(true); exportRjwButton.setEnabled(true);exportRjmButton.setEnabled(true);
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
                
              QCdetails = BTrek.get_empdata().QCMOREPORT(directory, directory1, startDt, endDt);
              dtCount=QCdetails.size();
              
              if(QCdetails.size()<=0)
              {
                 exportRpButton.setEnabled(true); exportRjwButton.setEnabled(true);exportRjmButton.setEnabled(true);
                 continue;
              }
              
              path=BTrek.getQCEmpReport().readGlobalExportPath();
              File dir=new File(path+"/"+"EXPORTDATAFiles");
               if (!dir.exists())
               {
                  dir.mkdir();
               }
               dir=new File(path+"/EXPORTDATAFiles"+"/QCReport");
               if (!dir.exists())
               {
                   dir.mkdir(); 
               }
               dir=new File(path+"/EXPORTDATAFiles"+"/QCReport"+"/"+y);
               if (!dir.exists())
               {
                   dir.mkdir(); 
               }
               dir=new File(path+"/EXPORTDATAFiles"+"/QCReport"+"/"+y+"/M-"+mm);
               if (!dir.exists())
               {
                   dir.mkdir(); 
               }
               String fName=y+mm+dd+".txt";
               path = path+"\\EXPORTDATAFiles\\QCReport\\"+y+"\\M-"+mm+"\\"+fName;

               boolean alreadyExists = new File(path).exists();

               fileDir = new File(path);
               if(alreadyExists)
               {
                   int reply = JOptionPane.showConfirmDialog(null, new java.sql.Date(startDt.getTime())+".txt File already exist.Do you want to replace it?","Confirm", JOptionPane.YES_NO_OPTION);
                   if (reply == JOptionPane.NO_OPTION)
                   {
                      exportRpButton.setEnabled(true); exportRjwButton.setEnabled(true);exportRjmButton.setEnabled(true);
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
                    exportRpButton.setEnabled(true); exportRjwButton.setEnabled(true);exportRjmButton.setEnabled(true);
                    continue;
                }
               
                for(int q=0; q < QCdetails.size(); q++)
                {
                    count++; 
                    totRepairQty=0;intTotRepairQty=0;totRJMatQty=0;intTotRJMatQty=0;totRjWrkQty=0;intTotRjWrkQty=0;
                    
                    SetProgressBar(dtCount,progBarPercent,q);
                    
                    Vector QCRow = (Vector)QCdetails.elementAt(q);
                    moNo=QCRow.elementAt(1).toString();
                    design=QCRow.elementAt(2).toString();
                    siz=QCRow.elementAt(4).toString();
                    colour=QCRow.elementAt(3).toString();
                    String combinesize="";
                    gettotalpcs(y,mm);
                    psbkProd.setString(1,siz);
                  
                    
                    Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);//((Vector)bkprod.elementAt(0)).elementAt(1).toString()
                    if(((Vector)bkprod.elementAt(0)).elementAt(1).toString().equals("") && ((Vector)bkprod.elementAt(0)).elementAt(2).toString().equals(""))
                        combinesize= ((Vector)bkprod.elementAt(0)).elementAt(0).toString();
                    else
                        combinesize= ((Vector)bkprod.elementAt(0)).elementAt(1).toString()+((Vector)bkprod.elementAt(0)).elementAt(2).toString()
                                +((Vector)bkprod.elementAt(0)).elementAt(0).toString()+((Vector)bkprod.elementAt(0)).elementAt(3).toString();
                    String prodid = QCRow.elementAt(1).toString()+QCRow.elementAt(3).toString()+combinesize;
                    directory = "D:\\SMARTMRT\\QC\\QCREPAIRREC\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                    
                    repairData= BTrek.get_empdata().QCMOreportrepair(directory, startDt, endDt,moNo,design, colour,combinesize);
                   
                    
                    for(int r=0; r < repairData.size(); r++)
                    {
                    totRepairQty = totRepairQty + Float.parseFloat(((Vector)repairData.elementAt(r)).elementAt(4).toString());
                    }
                    Vector temp = new Vector();
                    Vector RepairQCdata = new Vector();
                    
                    for(int d=0; d < repairData.size(); d++)
                    {
                        Vector repairQCRow = new Vector();

                        float repairQty = Float.parseFloat(((Vector)repairData.elementAt(d)).elementAt(4).toString());
                         String totalpcs_dir ="D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";
                        int eachtotalpcs= BTrek.get_empdata().QC_MOTotalProEachRow(totalpcs_dir, startDate, endDate, ((Vector)repairData.elementAt(d)).elementAt(2).toString(),
                                ((Vector)repairData.elementAt(d)).elementAt(0).toString(),prodid);
//                        String opCode=((Vector)repairData.elementAt(d)).elementAt(0).toString();
//                        String desc=((Vector)repairData.elementAt(d)).elementAt(1).toString();
                        String empId=((Vector)repairData.elementAt(d)).elementAt(2).toString();
//                        String repQty=((Vector)repairData.elementAt(d)).elementAt(4).toString();
//                        String repQtyPer=new Float(Math.round((repairQty*1000)/totRepairQty)/(float)10).toString();
                        
                        psempname.setString(1, empId);
                        ResultSet rsEmp=psempname.executeQuery();
                        String emp="";
                        while(rsEmp.next())
                        {
                            emp = rsEmp.getString("empname");
                        }
                        rsEmp.close();
                        repairQCRow.add(((Vector)repairData.elementAt(d)).elementAt(0));//opCode
                        repairQCRow.add(((Vector)repairData.elementAt(d)).elementAt(1));//desc
                        repairQCRow.add(((Vector)repairData.elementAt(d)).elementAt(2));//empId
                        repairQCRow.add(emp);//emp
                        repairQCRow.add(eachtotalpcs);//emp
                        repairQCRow.add(((Vector)repairData.elementAt(d)).elementAt(4));//repQty
                        repairQCRow.add(new Float(Math.round((repairQty*1000)/totRepairQty)/(float)10));//repQtyPer
                        RepairQCdata.add(repairQCRow);
                    }
                    
                int sumRepair_Qty = 0,totalpcs=0;
                Vector finalRepairQCVec = new Vector();
                boolean isRepairExist=false;
                for(int p=0; p < RepairQCdata.size(); p++)
                {
                    Vector finalQCRow = new Vector();
                    if(finalRepairQCVec.size() > 0)
                    {
                        for(int s=0; s < finalRepairQCVec.size(); s++)
                        {
                            if(((Vector)finalRepairQCVec.elementAt(s)).elementAt(0).toString().equals(((Vector)RepairQCdata.elementAt(p)).elementAt(0).toString()) &&
                                    ((Vector)finalRepairQCVec.elementAt(s)).elementAt(2).toString().equals(((Vector)RepairQCdata.elementAt(p)).elementAt(2).toString()))
                            {
                                isRepairExist = true;
                                sumRepair_Qty = Integer.parseInt(((Vector)finalRepairQCVec.elementAt(s)).elementAt(5).toString()) + Integer.parseInt(((Vector)RepairQCdata.elementAt(p)).elementAt(5).toString());
                                finalRepairQCVec.removeElementAt(s);
                                temp.removeElementAt(s);
                                totalpcs=Integer.parseInt(((Vector)RepairQCdata.elementAt(p)).elementAt(4).toString());
                                finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(0));
                                finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(1));
                                finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(2));
                                finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(3));
                                finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(4));
                                finalQCRow.add(new Integer(sumRepair_Qty));
                                //finalQCRow.add(new Float(Math.round((sumRepair_Qty*1000)/totRepairQty)/(float)10));
                                finalQCRow.add(new Float(Math.round((sumRepair_Qty*1000)/totalpcs)/(float)10));
                                finalRepairQCVec.add(finalQCRow);
                                temp.add(finalQCRow);
                            }
                        }
                        if(isRepairExist == false)
                        {
                            float finalRepairQty = Float.parseFloat(((Vector)RepairQCdata.elementAt(p)).elementAt(5).toString());
                            totalpcs=Integer.parseInt(((Vector)RepairQCdata.elementAt(p)).elementAt(4).toString());
                            finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(0));
                            finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(1));
                            finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(2));
                            finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(3));
                            finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(4));
                            finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(5));
                            finalQCRow.add(new Float(Math.round((finalRepairQty*1000)/totalpcs)/(float)10));
                            finalRepairQCVec.add(finalQCRow);
                            temp.add(finalQCRow);
                        }
                    }
                    else
                    {
                        float finalRepairQty = Float.parseFloat(((Vector)RepairQCdata.elementAt(p)).elementAt(5).toString());
                        totalpcs=Integer.parseInt(((Vector)RepairQCdata.elementAt(p)).elementAt(4).toString());
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(0));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(1));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(2));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(3));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(4));
                        finalQCRow.add(((Vector)RepairQCdata.elementAt(p)).elementAt(5));
                        finalQCRow.add(new Float(Math.round((finalRepairQty*1000)/totalpcs)/(float)10));
                        finalRepairQCVec.add(finalQCRow);
                        temp.add(finalQCRow);
                    }
                    isRepairExist = false;
                }
                    directory = "D:\\SMARTMRT\\QC\\QCREJECTMATREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                    RJData = BTrek.get_empdata().QCMOreportrejectmat(directory, startDt, endDt, moNo, design, colour,siz);

                    Vector rjMatQCdata=new Vector();
                    for(int rj=0; rj < RJData.size(); rj++)
                    {
                        totRJMatQty = totRJMatQty + Float.parseFloat(((Vector)RJData.elementAt(rj)).elementAt(4).toString());//incharge of qcemp (+2)
                        intTotRJMatQty = intTotRJMatQty + Integer.parseInt(((Vector)RJData.elementAt(rj)).elementAt(4).toString());//incharge of qcemp (+2)
                    }
                    for(int rm=0; rm < RJData.size(); rm++)
                    {
                        Vector RJQCRow = new Vector();
                        float RjMatQty = Float.parseFloat(((Vector)RJData.elementAt(rm)).elementAt(4).toString());//Rejected Qty
                       
                        RJQCRow.add(((Vector)RJData.elementAt(rm)).elementAt(0).toString());//matRejCode
                        RJQCRow.add(((Vector)RJData.elementAt(rm)).elementAt(1).toString());//rjMatDesc
                        RJQCRow.add(((Vector)RJData.elementAt(rm)).elementAt(2).toString());//qcStn
                        RJQCRow.add(((Vector)RJData.elementAt(rm)).elementAt(3).toString());//qcEmpId
                        RJQCRow.add(((Vector)RJData.elementAt(rm)).elementAt(4).toString());//rejMatQty
                        RJQCRow.add(new Float(Math.round((RjMatQty*1000)/totRJMatQty)/(float)10).toString());//rejMatQtyPercent
                        
                        rjMatQCdata.add(RJQCRow);
                    }
                    Vector finalRJMatVec = new Vector();
                    boolean isRJMATEXIST = false;
                    int totMATQty = 0;

                    for(int a=0; a < rjMatQCdata.size(); a++)
                    {
                        Vector finalRJMatRow = new Vector();
                        if(finalRJMatVec.size()>0)
                        {
                            for(int b=0; b < finalRJMatVec.size(); b++)
                            {
                                if(((Vector)finalRJMatVec.elementAt(b)).elementAt(0).toString().equals(((Vector)rjMatQCdata.elementAt(a)).elementAt(0).toString()))
                                {
                                    isRJMATEXIST = true;
                                    totMATQty = Integer.parseInt(((Vector)finalRJMatVec.elementAt(b)).elementAt(4).toString()) + Integer.parseInt(((Vector)rjMatQCdata.elementAt(a)).elementAt(4).toString());//incharge of qcemp (+2)
                                    finalRJMatVec.removeElementAt(b);
                                    temp.removeElementAt(finalRepairQCVec.size()+b);
                                    finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(0));//matRejCode
                                    finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(1));////rjMatDesc
                                    finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(2));//qcStn
                                    finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(3));//qcEmpId
                                    finalRJMatRow.add(new Integer(totMATQty)); //rejMatQty
                                    finalRJMatRow.add(new Float(Math.round((totMATQty*1000)/totRJMatQty)/(float)10));//rejMatQtyPercent
                                    finalRJMatVec.add(finalRJMatRow);
                                    temp.add(finalRJMatRow);
                                }
                            }
                            if(isRJMATEXIST == false)
                            {
                                float finalRjMatQty = Float.parseFloat(((Vector)rjMatQCdata.elementAt(a)).elementAt(4).toString());//incharge of qcemp (+2)
                                finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(0));
                                finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(1));
                                finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(2));
                                finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(3));//incharge of qcemp (+2)
                                finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(4));//incharge of qcemp (+2)
                                finalRJMatRow.add(new Float(Math.round((finalRjMatQty*1000)/totRJMatQty)/(float)10));
                                finalRJMatVec.add(finalRJMatRow);
                                temp.add(finalRJMatRow);
                            }
                        }
                        else
                        {
                            float finalRjMatQty = Float.parseFloat(((Vector)rjMatQCdata.elementAt(a)).elementAt(4).toString());//incharge of qcemp (+2)
                            finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(0));
                            finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(1));
                            finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(2));
                            finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(3));//incharge of qcemp (+2)
                            finalRJMatRow.add(((Vector)rjMatQCdata.elementAt(a)).elementAt(4));//incharge of qcemp (+2)
                            finalRJMatRow.add(new Float(Math.round((finalRjMatQty*1000)/totRJMatQty)/(float)10));
                            finalRJMatVec.add(finalRJMatRow);
                            temp.add(finalRJMatRow);
                        }
                        isRJMATEXIST = false;
                    }
                    directory = "D:\\SMARTMRT\\QC\\QCREJECTWREC\\"+ y+"\\M-"+mm+"\\"+"R_multiple.txt";
                    rejWRKData = BTrek.get_empdata().QCMOreportrejectw(directory, startDt, endDt, moNo, design, colour,  siz);
                    
                    Vector RejectEWQCdata=new Vector();
                    
                    for(int rw=0; rw < rejWRKData.size(); rw++)
                    {
                        totRjWrkQty = totRjWrkQty + Float.parseFloat(((Vector)rejWRKData.elementAt(rw)).elementAt(8).toString());//incharge of qcemp (+2)
                        intTotRjWrkQty = intTotRjWrkQty + Integer.parseInt(((Vector)rejWRKData.elementAt(rw)).elementAt(8).toString());//incharge of qcemp (+2)
                    }
                    for(int w=0; w < rejWRKData.size(); w++)
                    {
                        Vector RWQCRow = new Vector();
                        float rejectEWQty = Float.parseFloat(((Vector)rejWRKData.elementAt(w)).elementAt(8).toString());//incharge of qcemp (+2)

                        String empId = ((Vector)rejWRKData.elementAt(w)).elementAt(0).toString();

                        psempname.setString(1, empId);
                        ResultSet rsEmpName=psempname.executeQuery();
                        String empName="";
                        while(rsEmpName.next())
                        {
                            empName = rsEmpName.getString("empname");
                        }
                        rsEmpName.close();

                        RWQCRow.add(empId);
                        RWQCRow.add(empName);
                        RWQCRow.add(((Vector)rejWRKData.elementAt(w)).elementAt(2));//wrkRejCode
                        RWQCRow.add(((Vector)rejWRKData.elementAt(w)).elementAt(3));//rjWrkMatDesc
                        RWQCRow.add(((Vector)rejWRKData.elementAt(w)).elementAt(4));//opCod
                        RWQCRow.add(((Vector)rejWRKData.elementAt(w)).elementAt(5));//opCodDesc
                        RWQCRow.add(((Vector)rejWRKData.elementAt(w)).elementAt(6));//qcStation
                        RWQCRow.add(((Vector)rejWRKData.elementAt(w)).elementAt(7));//qcStnEmpId
                        RWQCRow.add(((Vector)rejWRKData.elementAt(w)).elementAt(8));//rjEWQty
                        RWQCRow.add(new Float(Math.round((rejectEWQty*1000)/totRjWrkQty)/(float)10));//rjEWPercent
                        RejectEWQCdata.add(RWQCRow);
                    }
             
                int TotalEWQty = 0;
                Vector finalRJEWVec = new Vector();
                boolean isRJEWEXIST = false; 
                for(int c=0; c < RejectEWQCdata.size(); c++)
                {
                    Vector finalRJEWRow = new Vector();
                    if(finalRJEWVec.size()>0)
                    {
                        for(int d=0; d<finalRJEWVec.size();d++)
                        {
                            if(((Vector)finalRJEWVec.elementAt(d)).elementAt(0).toString().equals(((Vector)RejectEWQCdata.elementAt(c)).elementAt(0).toString()) &&
                                    ((Vector)finalRJEWVec.elementAt(d)).elementAt(2).toString().equals(((Vector)RejectEWQCdata.elementAt(c)).elementAt(2).toString()) &&
                                    ((Vector)finalRJEWVec.elementAt(d)).elementAt(4).toString().equals(((Vector)RejectEWQCdata.elementAt(c)).elementAt(4).toString()))
                            {
                                isRJEWEXIST = true;
                                TotalEWQty = Integer.parseInt(((Vector)finalRJEWVec.elementAt(d)).elementAt(8).toString()) + Integer.parseInt(((Vector)RejectEWQCdata.elementAt(c)).elementAt(8).toString());//incharge of qcemp (+2)

                                finalRJEWVec.removeElementAt(d);
                                temp.removeElementAt(finalRepairQCVec.size()+finalRJMatVec.size()+d);

                                finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(0));
                                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(1));
                                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(2));
                                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(3));
                                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(4));
                                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(5));
                                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(6));
                                finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(7));//incharge of qcemp (+2)
                                finalRJEWRow.add(new Integer(TotalEWQty));
                                finalRJEWRow.add(new Float(Math.round((TotalEWQty*1000)/totRjWrkQty)/(float)10));
                                finalRJEWVec.add(finalRJEWRow);
                                temp.add(finalRJEWRow);
                            }
                        }
                        if(isRJEWEXIST == false)
                        {
                            float finalRjEWQty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(c)).elementAt(8).toString());//incharge of qcemp (+2)
                            finalRJEWRow. add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(0));
                            finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(1));
                            finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(2));
                            finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(3));
                            finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(4));
                            finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(5));
                            finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(6));
                            finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(7));//incharge of qcemp (+2)
                            finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(8));//incharge of qcemp (+2)
                            finalRJEWRow.add(new Float(Math.round((finalRjEWQty*1000)/totRjWrkQty)/(float)10));
                            finalRJEWVec.add(finalRJEWRow);
                            temp.add(finalRJEWRow);
                        }
                    }
                    else
                    {
                        float finalRjEWQty = Float.parseFloat(((Vector)RejectEWQCdata.elementAt(c)).elementAt(8).toString());//incharge of qcemp (+2)
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(0));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(1));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(2));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(3));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(4));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(5));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(6));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(7));
                        finalRJEWRow.add(((Vector)RejectEWQCdata.elementAt(c)).elementAt(8));
                        finalRJEWRow.add(new Float(Math.round((finalRjEWQty*1000)/totRjWrkQty)/(float)10));
                        finalRJEWVec.add(finalRJEWRow);
                        temp.add(finalRJEWRow);
                    }
                    isRJEWEXIST = false;
                }
                int srowOfRpData=0;
                int erowOfRpData = finalRepairQCVec.size()-1;
                int srowOfRJData = finalRepairQCVec.size();
                int erowOfRJData = finalRJMatVec.size()+finalRepairQCVec.size()-1;
                int srowOfRWData = finalRJMatVec.size()+finalRepairQCVec.size();  
                int erowOfRWData = finalRJEWVec.size()+finalRJMatVec.size()+finalRepairQCVec.size()-1;
//                psbkProd.setString(1, siz);
//                Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                String set="",setsize="",size="";
                if(bkprod.size()>0){
                    set = ((Vector)bkprod.elementAt(0)).elementAt(1).toString();
                    setsize=((Vector)bkprod.elementAt(0)).elementAt(2).toString();
                    size = ((Vector)bkprod.elementAt(0)).elementAt(0).toString();
                }
                
                pw.write(q+1+","+MOColName.elementAt(0).toString()+","+MOColName.elementAt(1).toString()+","
                        +MOColName.elementAt(2).toString()+","+MOColName.elementAt(3).toString()+","+MOColName.elementAt(4).toString()+","+MOColName.elementAt(5).toString()+",");
                if(finalRepairQCVec.size()>0)
                {
                    pw.write(","+BTrek.getRBString("TCQCRepair")+","+"," +"," +"," + ","+ ",");
                }
                if(finalRJMatVec.size()>0)
                {
                    pw.write(","+BTrek.getRBString("QCRPTRejectMat")+","+"," +"," +"," + ","+ ",");
                }
                if(finalRJEWVec.size()>0)
                {
                     pw.write(","+BTrek.getRBString("TCQCRejectWork"));
                }
                pw.write("\r\n");
                pw.write(",\""+moNo+"\"   ,");
                pw.write("\""+design+"\"   ,");
                pw.write("\""+colour+"\"   ,");
                pw.write("\""+size+"\"   ,");
                pw.write("\""+set+"\"   ,");
                pw.write("\""+setsize+"\"   ,");
                pw.write(",");  
                if(finalRepairQCVec.size()>0)
                {
                   pw.write(RWColName.elementAt(0).toString()+","+RWColName.elementAt(1).toString()+","+
                           RWColName.elementAt(2).toString()+","+RWColName.elementAt(3).toString()+","+
                           RWColName.elementAt(4).toString()+","+RWColName.elementAt(5).toString()+","+
                           RWColName.elementAt(6).toString()+",,");
                }
                if(finalRJMatVec.size()>0)
                {
                    pw.write(RJColName.elementAt(0).toString()+","+RJColName.elementAt(1).toString()+","    //Material Reject Code, Description
                            +RJColName.elementAt(2).toString()+","+RJColName.elementAt(3).toString()+","    //Qty, %
                            +RJColName.elementAt(4).toString()+","+RJColName.elementAt(5).toString()+",,"); //MatQty, MatRej%
                }
                if(finalRJEWVec.size()>0)
                {
                    pw.write( RJEWColName.elementAt(0).toString()+","+RJEWColName.elementAt(1).toString()+","+
                            RJEWColName.elementAt(2).toString()+","+RJEWColName.elementAt(3).toString()+","+
                            RJEWColName.elementAt(4).toString()+","+RJEWColName.elementAt(5).toString()+","+
                            RJEWColName.elementAt(6).toString()+","+RJEWColName.elementAt(7).toString()+","+
                            RJEWColName.elementAt(8).toString()+","+RJEWColName.elementAt(9).toString()+",, ");
                }
                pw.write("\r\n");
                for(int t=0;t<temp.size();)
                {
                     pw.write(", , , , , , , ,");
                     if(finalRepairQCVec.size()>0 && srowOfRpData<= erowOfRpData)
                     {
                          pw.write("\""+((Vector)temp.elementAt(srowOfRpData)).elementAt(0)+"\"  ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRpData)).elementAt(1)+"\"  ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRpData)).elementAt(2)+"\"  ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRpData)).elementAt(3)+"\"  ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRpData)).elementAt(4)+"\"  ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRpData)).elementAt(5)+"\"  ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRpData)).elementAt(6)+"\"  , ,");
                          srowOfRpData++;
                          t++;
                     }
                     else
                     {
                        if(finalRepairQCVec.size()>0) 
                        {
                            pw.write(", , , , , , , , ,");
                        }
                     }
                     if(finalRJMatVec.size()>0 && srowOfRJData<= erowOfRJData)
                     {
                          pw.write("\""+((Vector)temp.elementAt(srowOfRJData)).elementAt(0)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRJData)).elementAt(1)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRJData)).elementAt(2)+"\"  ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRJData)).elementAt(3)+"\"  ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRJData)).elementAt(4)+"\"  ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRJData)).elementAt(5)+"\"  , ,");
                          srowOfRJData++;
                          t++;
                     }
                     else
                     {
                         if(finalRJMatVec.size()>0)
                         {
                           pw.write(", , , , , , , , ,");
                         }
                     }
                     if(finalRJEWVec.size()>0 && srowOfRWData<= erowOfRWData)
                     {
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(0)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(1)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(2)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(3)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(4)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(5)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(6)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(7)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(8)+"\" ,");
                          pw.write("\""+((Vector)temp.elementAt(srowOfRWData)).elementAt(9)+"\" ,");
                          srowOfRWData++;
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
       }
       catch (Exception e)
       {
           e.printStackTrace();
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
    
    public class thread1 implements Runnable{
		public void run(){
                    ExportQCMOData();
		}
	}
    
    private JButton createMORepairPrintButton () {
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        RpprintButton = new JButton(printIcon);
        RpprintButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PrintSMRT.printQCMORepairReport();
            }
        });
        return RpprintButton;
    }
    
    private JButton createMORjMatPrintButton () {
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        RjMatprintButton = new JButton(printIcon);
        RjMatprintButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PrintSMRT.printQCMORjMatReport();
            }
        });
        return RjMatprintButton;
    }
    
    private JButton createMORjEwPrintButton () {
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        RjewprintButton = new JButton(printIcon);
        RjewprintButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(ByAll.isSelected()){
                      PrintSMRT.printQCMORjEwReport();  
                }else if(ByWorkReject.isSelected()){
                      PrintSMRT.printQCMORjEwWorkRejReport();  
                }
            }
        });
        return RjewprintButton;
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
        viewQCAction();
        displayDefect();
    }
//Print info 
    public String QCMORepairInfo() throws SQLException{
        
            String articleee="";
            psarticle.setString(1, designCodeTxt.getText());
            
            ResultSet articlee=psarticle.executeQuery();
            while(articlee.next())
            {
                articleee=(articlee.getString("DESIGNNAME"));
            }
            
            String setiddd="";
            pssetid.setString(1, setIDTxt.getText());
            
            ResultSet setidd=pssetid.executeQuery();
            while(setidd.next())
            {
                setiddd=(setidd.getString("DESCRIPTION"));
            }
            
            String setsizeee="";
            pssetsize.setString(1, setsizeTxt.getText());
            
            ResultSet setsizee=pssetsize.executeQuery();
            while(setsizee.next())
            {
                setsizeee=(setsizee.getString("DESCRIPTION"));
            }
            
            
            String art_sizeee="";
            psart_size.setString(1, sizeTxt.getText());
            
            ResultSet art_sizee=psart_size.executeQuery();
            while(art_sizee.next())
            {
                art_sizeee=(art_sizee.getString("SIZEDESC"));
            }
            
            
            String dsnnn="";
            psdsn.setString(1, dsnTxt.getText());
            
            ResultSet dsnn=psdsn.executeQuery();
            while(dsnn.next())
            {
                dsnnn=(dsnn.getString("Description"));
            }
            
            
            
           
        
         return BTrek.getRBString("MONo")+": "+MOTxt.getText()+"    "+
                    BTrek.getRBString("MODesign")+": "+articleee +"    "+
                    BTrek.getRBString("TDsnColor")+": "+dsnnn+"    "+
                    BTrek.getRBString("TArticleSize")+": "+art_sizeee+"    "+
                    BTrek.getRBString("SDBCodeShort")+": "+setiddd+"    "+
                    BTrek.getRBString("SsizeDBCodeShort")+": "+setsizeee+"    "+
                    BTrek.getRBString("GSProdLn")+": "+prodLineTxt.getText()+"    "+"\n"+
                    BTrek.getRBString("ProdTotalProd")+": "+totalProdTxt.getText()+"    "+
                    BTrek.getRBString("QCRPTTotalDefQty")+": "+TotalDefectQtyTxt.getText()+"    "+
                    BTrek.getRBString("TCQCRepair")+": "+RWPercentTxt.getText()+"%"+"    "+
                    BTrek.getRBString("TCQCRepairQty")+": "+TotalRpQtyTxt.getText();
                
                
	}
   
    public String QCMORjMatInfo(){
		return BTrek.getRBString("MONo")+": "+MOTxt.getText()+"    "+
				BTrek.getRBString("MODesign")+": "+designCodeTxt.getText() +"    "+
				BTrek.getRBString("TDsnColor")+": "+colorTxt.getText()+"    "+
				BTrek.getRBString("TArticleSize")+": "+sizeTxt.getText()+"    "+
                                BTrek.getRBString("SDBCodeShort")+": "+setIDTxt.getText()+"    "+
                                BTrek.getRBString("SsizeDBCodeShort")+": "+setsizeTxt.getText()+"    "+
				BTrek.getRBString("GSProdLn")+": "+prodLineTxt.getText()+"    "+"\n"+
                                BTrek.getRBString("QCRPTTotalPcs")+": "+totalInspTxt.getText()+"    "+
				BTrek.getRBString("QCRPTTotalDefQty")+": "+TotalDefectQtyTxt.getText()+"    "+"\n"+
                                BTrek.getRBString("QCRPTRejectMat")+": "+RJPercentTxt.getText()+"%"+"    "+
				BTrek.getRBString("QCRPTRejectMatQty")+": "+TotalRJMatQtyTxt.getText();			
	} 
    
    public String QCMORjEwInfo(){
		return BTrek.getRBString("MONo")+": "+MOTxt.getText()+"    "+
				BTrek.getRBString("MODesign")+": "+designCodeTxt.getText() +"    "+
				BTrek.getRBString("TDsnColor")+": "+colorTxt.getText()+"    "+
				BTrek.getRBString("TArticleSize")+": "+sizeTxt.getText()+"    "+
                                BTrek.getRBString("SDBCodeShort")+": "+setIDTxt.getText()+"    "+
                                BTrek.getRBString("SsizeDBCodeShort")+": "+setsizeTxt.getText()+"    "+
				BTrek.getRBString("GSProdLn")+": "+prodLineTxt.getText()+"    "+"\n"+
                                BTrek.getRBString("QCRPTTotalPcs")+": "+totalInspTxt.getText()+"    "+
				BTrek.getRBString("QCRPTTotalDefQty")+": "+TotalDefectQtyTxt.getText()+"    "+"\n"+
                                BTrek.getRBString("TCQCRejectWork")+": "+RJEWPercentTxt.getText()+"%"+"    "+
				BTrek.getRBString("TCQCRejectWorkQty")+": "+TotalRJEWQtyTxt.getText();			
	}
    
//print table data    
    public Vector getMORepairTableData(){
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
    
    public Vector getMORjMatTableData(){
	Vector rtnVec = new Vector();
	for(int i=0; i < RJTable.getRowCount(); i++){
		Vector newRow = new Vector();
		for(int j=0; j < RJTable.getColumnCount(); j++){
			String curValue = RJTable.getValueAt(i,j).toString();
                        newRow.add(curValue);
		}
		rtnVec.add(newRow);			
	}
	return rtnVec;
    }
    
    public Vector getMORjEwTableData(){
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

