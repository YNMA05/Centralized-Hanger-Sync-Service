// $Id: MOProdReport.java,v 1.1.1.1 2006/07/25 06:04:16 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 15 Sept 2006
 *
 * SMC prototype
 *********************************************************/

package com.smartmrt.production;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.util.Set.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import java.io.FileWriter;   // Import the FileWriter class
import java.time.format.DateTimeFormatter;  
import java.time.LocalDateTime;  
import java.nio.file.*;
import java.io.PrintWriter;

public class MOProdReport extends JPanel
            implements ActionListener
{
        OpCodeSelect changeOpCodeFrame;
        //******** GUI variable
        JPanel MOProdReportPanel;
        JPanel framePane;
        // --------- variable under MO Selection panel -------
        SimpleInternalFrame MOProdSIF;
        JSearchableComboBox MONOCB;
        JComboBox PrevDateCB;
        JButton refreshMOButton,closeButton,printButton;
        JRadioButton MORadioButton1, MORadioButton2;
        ButtonGroup radioGrp;
        DateChooser MOStartDateDC, MOEndDateDC;

        JTextField MONoTxt, DesignCodeTxt, DesignDescTxt, OpCodeTxt, OpDescTxt, TotalProdTxt;
        DateChooser MODateDC,prodStartDateDC,prodEndDateDC;
        JButton changeOpCodeButton;
        // ----------- global variables --------
        JPanel MOProdPanel,orderTablePane,orderTable_color_pane,orderTable_size_pane,
               prodTablePane,prodTable_color_pane,prodTable_size_pane, balTablePane,balTable_color_pane,balTable_size_pane;

        SimpleInternalFrame MOProdFrame;
        ToolBarButton exitIconButton;
        JTable ProdDetailsTable,orderTable_color,orderTable_size,prodTable_color,prodTable_size,balTable_color,balTable_size;

        static int OrdtableWidth = 400;
        static int OrdtableHeight = 190;
        static int prodtableWidth = 400;
        static int prodtableHeight = 185;
        static int baltableWidth = 400;
        static int baltableHeight = 190;
        int Qtycnt = 0;
        static String DEFAULTSTRING = BTrek.getRBString("MODefault");
        String MONOSel;
        // For SQL current Date  
        java.sql.Date sqlCurDate = new java.sql.Date(0);
        java.sql.Date sqlprevDate =  new java.sql.Date(0);
        // -- database tmp variables ---
        Vector OrdQtyVec = new Vector(); // used the store the actual display Vector in the prodTable
        Vector ProdDetailsVec = new Vector(); //used to store the actual display Vector in the ProdDetailsTable
        Vector MONOVec = new Vector();
        Vector MOColorvec = new Vector();
        Vector MOSizeVec = new Vector();
        Vector MOQtyVec = new Vector();
        Vector MOMatDataVec = new Vector();
        Vector MOColorOrderQttyVec = new Vector();
        Vector MOSizeDataVec = new Vector();
        Vector MOSizeOrderQttyVec = new Vector();
        Vector prodMOMatDataVec = new Vector();
        Vector MOColorProdQttyVec = new Vector();
        Vector prodMOSizeDataVec = new Vector();
        Vector MOSizeProdQttyVec = new Vector();
        Vector printMOSizeColVec = new Vector();
        
        public static Vector MOSizeColVec;
        
        int OrderTotalSize;
        int ProdTotalSize;
        int totalPercentage;
        
        // --- database
        /* Query MO Table for MO Details Display */
        String MOStat = "SELECT MONO FROM ONLINE_GLOBALDB.dbo.MO WHERE MODATE >= ? AND MODATE  < ? ORDER BY MONO";
        String MOSizeStat = "select distinct(sizes) from ONLINE_GLOBALDB.dbo.MOQUANTITY where mono = ?";
//	String MOSizeStat = "select sizes from MOSIZE where mono = ? order by seqno";
	//String MOColorStat = "select DESIGNCOLOR from MOCOLOR where mono = ? order by seqno";
        String MOColorStat = "select distinct(DESIGNCOLOR) from ONLINE_GLOBALDB.dbo.MOQUANTITY where mono = ?";
	String MOQuantityStat = "select designcolor,sizes,orderqtty from ONLINE_GLOBALDB.dbo.MOQuantity where mono = ? order by DESIGNCOLOR";
	//String MOInfo = "SELECT CAST(MODate as DATETIME), DesignNo, DesignDesc FROM MO WHERE MONo=?";
        String MOInfo = "SELECT CAST(M.MODate as DATETIME), MQ.ARTICLEID, BK.DesignDesc FROM ONLINE_GLOBALDB.dbo.MO M,ONLINE_GLOBALDB.dbo.MOQUANTITY MQ,ONLINE_GLOBALDB.dbo.BKPRODUCTION BK " +
                        "WHERE M.MONo=? AND MQ.MONO=BK.MONO AND M.MONO=BK.MONO AND BK.MONO=MQ.MONO AND MQ.ARTICLEID=BK.DESIGNNO";
	String LastOpCode = "SELECT Opcode, Description from ONLINE_GLOBALDB.dbo.Operation where Opcode collate database_default  in (SELECT Distinct(LastOpCode) from Production where MONo=?)";
	String updLastOpCode = "UPDATE ONLINE_GLOBALDB.dbo.Production SET LastOpCode=? WHERE MONo=?"; 
        String SelDesignSeq = "SELECT OPCODE FROM ONLINE_GLOBALDB.dbo.DESIGNSEQ WHERE DESIGNCODE =? ORDER BY OPCODE ASC"; 
		
	static PreparedStatement psMOStat;
        static PreparedStatement psMOSize;
        static PreparedStatement psMOColor;
        static PreparedStatement psMOOrdQty;
        static PreparedStatement psProdQty;
	static PreparedStatement psMOInfo;
	static PreparedStatement psLastOpCode;
	static PreparedStatement psUpdLastOpCode;
        static PreparedStatement psSelDesignSeq;
        
//        int inset=0;
        static Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
// 
//        
        static int screenHeight= screenSize.height;
//        static int tableHeight= screenHeight/4;
//        
//        static int OrdtableWidth = 400;
//        static int OrdtableHeight = tableHeight;
//        static int prodtableWidth = 400;
//        static int prodtableHeight = tableHeight;
//        static int baltableWidth = 400;
//        static int baltableHeight = tableHeight;

  	public MOProdReport()
        {
        super(new BorderLayout());

        MOProdReportPanel = this;

        initPreparedStatement();
        setMOMatDataToDefault();
        setMOSizeDataToDefault();
        setprodMOMatDataToDefault();
        setMOProdSizeDataToDefault();
        
        MOProdPanel = this;

        int inset=0;
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
 
         MOProdReportPanel.setBounds(0, inset, screenSize.width - inset*2,screenSize.height - 30);
       // setExtendedState(MAXIMIZED_BOTH);
        
        // MOProdPanel.setBounds(inset, inset, inset, inset);
        createContent();
    }

    private void initPreparedStatement()
    {
        //execute the prestatement
        try
        {
            psMOStat = BTrek.getMasterDB().getPreStat(MOStat);
            psMOSize = BTrek.getMasterDB().getPreStat(MOSizeStat);
            psMOColor = BTrek.getMasterDB().getPreStat(MOColorStat);
            psMOOrdQty = BTrek.getMasterDB().getPreStat(MOQuantityStat);
            psMOInfo = BTrek.getMasterDB().getPreStat(MOInfo);
            psLastOpCode = BTrek.getMasterDB().getPreStat(LastOpCode);
            psUpdLastOpCode = BTrek.getMasterDB().getPreStat(updLastOpCode);
            psSelDesignSeq = BTrek.getMasterDB().getPreStat(SelDesignSeq);
        }
        catch (SQLException sqle) 
        {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } 
        catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"MOProdReport: initPreparedStatement()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void createContent()
    {
        framePane = new JPanel(new BorderLayout(4,4));
        
        //arrange the panel accordingly
        framePane.add(createMONOSelPanel(), BorderLayout.CENTER);
       	MOProdReportPanel.add(framePane, BorderLayout.CENTER);
    }

    private SimpleInternalFrame createMONOSelPanel()
    {
	String refreshIconPath = BTrek.getIconPath()+"16x16/refresh2.png";
        ImageIcon refreshIcon = new ImageIcon(refreshIconPath);
    	refreshMOButton = new JButton(BTrek.getRBString("RefreshButton"),refreshIcon);
        refreshMOButton.addActionListener(this);
        
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
      	closeButton.addActionListener(this);
       
    	PrevDateCB = new JComboBox(new String[]{
                                        BTrek.getRBString("MOOpen30Days"),
                                        BTrek.getRBString("MOOpen3Months"),
                                        BTrek.getRBString("MOOpen6Months")});

        PrevDateCB.setEditable(false);
        PrevDateCB.addActionListener(this);

       	MONOCB = new JSearchableComboBox();
        MONOCB.addActionListener(this);
        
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
        prodEndDateDC= new DateChooser();
        
        prodStartDateDC= new DateChooser();
        prodStartDateDC.setEditable(false);
        prodEndDateDC.setEditable(false);
//        // Order Quantity Table
//        orderTable_color_pane = new JPanel(new BorderLayout());
//        createDefMOOrdColorTable();        
//        orderTable_size_pane = new JPanel(new BorderLayout());
//        createDefMOSizeTable();
//
//        orderTablePane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0,0));
//        orderTablePane.add(orderTable_color_pane);
//        orderTablePane.add(orderTable_size_pane);
//        
//        JScrollPane orderTableSclPane = new JScrollPane(orderTablePane);
//        orderTableSclPane.setPreferredSize(new Dimension(OrdtableWidth,OrdtableHeight));
//        orderTableSclPane.setMinimumSize(new Dimension(OrdtableWidth,OrdtableHeight));
//        orderTableSclPane.setBorder(new BevelBorder(BevelBorder.LOWERED));
//
//        // Production Details Table
//        prodTable_color_pane = new JPanel(new BorderLayout());
//        createDefMOProdColorTable();
//        
//        prodTable_size_pane = new JPanel(new BorderLayout());
//        createDefMOProdSizeTable();
//        
//        prodTablePane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0,0));
//        prodTablePane.add(prodTable_color_pane);
//        prodTablePane.add(prodTable_size_pane);
//        
//        JScrollPane prodTableSclPane = new JScrollPane(prodTablePane);
//        prodTableSclPane.setPreferredSize(new Dimension(prodtableWidth,prodtableHeight));
//        prodTableSclPane.setMinimumSize(new Dimension(prodtableWidth,prodtableHeight));
//        prodTableSclPane.setBorder(new BevelBorder(BevelBorder.LOWERED));
//        
//        
//         // Blance Details Table
//        balTable_color_pane = new JPanel(new BorderLayout());
//        createDefMOBalColorTable();
//        
//        balTable_size_pane = new JPanel(new BorderLayout());
//        createDefMOBalSizeTable();
//        
//        balTablePane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0,0));
//        balTablePane.add(balTable_color_pane);
//        balTablePane.add(balTable_size_pane);
//        
//        JScrollPane balTableSclPane = new JScrollPane(balTablePane);
//        balTableSclPane.setPreferredSize(new Dimension(baltableWidth,baltableHeight));
//        balTableSclPane.setMinimumSize(new Dimension(baltableWidth,baltableHeight));
//        balTableSclPane.setBorder(new BevelBorder(BevelBorder.LOWERED));
        
//        FormLayout layout = new FormLayout("5dlu, P, 8dlu, P, 4dlu, 60dlu, 2dlu, 8dlu,2dlu, 60dlu,5dlu",          //all colummns
//        "4dlu,P, 4dlu, P, 4dlu, P, 4dlu");  //4 rows
        
        FormLayout layout = new FormLayout("5dlu, P, 8dlu, P, 4dlu, 60dlu, 2dlu, 40dlu,2dlu, 60dlu,5dlu",          //all colummns
        "4dlu,P, 4dlu, P, 4dlu, P, 4dlu,P,4dlu");  //4 rows

	PanelBuilder formBuilder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();
        
        formBuilder.addTitle(BTrek.getRBString("MOOpenShowMO"), cc.xy(2,2));
        formBuilder.add(ButtonBarFactory.buildCenteredBar(refreshMOButton), cc.xy(2,4));
  	formBuilder.add(MORadioButton1, cc.xy(4,2));
        formBuilder.add(PrevDateCB, cc.xy(6,2));
        formBuilder.add(MORadioButton2, cc.xy(4,4));
        formBuilder.add(MOStartDateDC, cc.xy(6,4));
        formBuilder.addLabel(BTrek.getRBString("To"), cc.xy(8,4));
        formBuilder.add(MOEndDateDC, cc.xy(10,4));
        formBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(4, 6));
        formBuilder.add(MONOCB, cc.xywh(6,6,4,1));
                
//        formBuilder.addLabel(BTrek.getRBString("TCSklStartDate"), cc.xy(4,8));
//        formBuilder.add(prodStartDateDC, cc.xy(6,8));
//        formBuilder.addLabel(BTrek.getRBString("SklEndDate"), cc.xy(8,8));
//        formBuilder.add(prodEndDateDC, cc.xy(10,8));
        
        // create close button builder
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);
        ButtonBarBuilder closebuttonBuilder = new ButtonBarBuilder();
        closebuttonBuilder.addFixedNarrow(printButton);
        closebuttonBuilder.addGlue();
        closebuttonBuilder.addGridded(closeButton);
        JPanel buttonBar = closebuttonBuilder.getPanel();
        
        //create Selected MO Information
        MONoTxt = new JTextField();
        MODateDC = new DateChooser();
        DesignCodeTxt = new JTextField();
        DesignDescTxt = new JTextField();
        OpCodeTxt = new JTextField();
        OpDescTxt = new JTextField();
        TotalProdTxt = new JTextField();

        changeOpCodeButton = new JButton(BTrek.getRBString("changeOpCodeButton"));
        changeOpCodeButton.addActionListener(this);

        MONoTxt.setEditable(false);
        MODateDC.setEditable(false);
        DesignCodeTxt.setEditable(false);
        DesignDescTxt.setEditable(false);
        OpCodeTxt.setEditable(false);
        OpDescTxt.setEditable(false);
        TotalProdTxt.setEditable(false);

        FormLayout MoForm = new FormLayout("0dlu, R:P, 3dlu, 80dlu ,3dlu ,3dlu ,R:P ,3dlu, 70dlu, 10dlu ,3dlu, P,5dlu",
                                           "5dlu, P, 2dlu, P, 2dlu, P, 2dlu, P, 2dlu");

        PanelBuilder MOFormBuilder = new PanelBuilder(MoForm);
        MOFormBuilder.addLabel(BTrek.getRBString("MONoL"), cc.xy(2,2));
        MOFormBuilder.add(MONoTxt, cc.xy(4,2));
        MOFormBuilder.addLabel(BTrek.getRBString("Date"), cc.xy(7,2));
        MOFormBuilder.add(MODateDC, cc.xy(9,2));
        //MOFormBuilder.addLabel(BTrek.getRBString("MODesignCode"), cc.xy(2,4));
//        MOFormBuilder.add(DesignCodeTxt, cc.xy(4,4));
//        MOFormBuilder.add(DesignDescTxt, cc.xywh(6,4,7,1));
        MOFormBuilder.addLabel(BTrek.getRBString("TCODBOpCode"), cc.xy(2,4));
        MOFormBuilder.add(OpCodeTxt, cc.xy(4,4));
        MOFormBuilder.add(OpDescTxt, cc.xywh(6,4,5,1));
        MOFormBuilder.add(changeOpCodeButton, cc.xy(12,4));
        MOFormBuilder.addLabel(BTrek.getRBString("MPRProdComp%"), cc.xy(2,6));
        MOFormBuilder.add(TotalProdTxt, cc.xy(4,6));
        MOFormBuilder.addLabel(BTrek.getRBString("MPRPercent"), cc.xywh(6,6,3,1));
        MOFormBuilder.getPanel().setBorder(new MatteBorder(0,0,0,1, Color.LIGHT_GRAY));
        
        
//        int moFormHeight = MOFormBuilder.getPanel().getHeight();
//        int toolBarHeight =BTrek.getToolBar().getHeight();
//        int menuBarHeight =BTrek.getMenuBar().getHeight();
//        int statusBarHeight =BTrek.getStatusBar().getHeight();
//        
//        
//        
//        int totalHeight=moFormHeight+toolBarHeight+menuBarHeight+statusBarHeight;
        int newHeight = (screenHeight-400)/4;
      
         // Order Quantity Table
        orderTable_color_pane = new JPanel(new BorderLayout());
        createDefMOOrdColorTable();        
        orderTable_size_pane = new JPanel(new BorderLayout());
        createDefMOSizeTable();

        orderTablePane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0,0));
        orderTablePane.add(orderTable_color_pane);
        orderTablePane.add(orderTable_size_pane);
        
        JScrollPane orderTableSclPane = new JScrollPane(orderTablePane);
//        orderTableSclPane.setPreferredSize(new Dimension(OrdtableWidth,OrdtableHeight));
//        orderTableSclPane.setMinimumSize(new Dimension(OrdtableWidth,OrdtableHeight));
        
        orderTableSclPane.setPreferredSize(new Dimension(OrdtableWidth,newHeight));
        orderTableSclPane.setMinimumSize(new Dimension(OrdtableWidth,newHeight));
        orderTableSclPane.setBorder(new BevelBorder(BevelBorder.LOWERED));

        // Production Details Table
        prodTable_color_pane = new JPanel(new BorderLayout());
        createDefMOProdColorTable();
        
        prodTable_size_pane = new JPanel(new BorderLayout());
        createDefMOProdSizeTable();
        
        prodTablePane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0,0));
        prodTablePane.add(prodTable_color_pane);
        prodTablePane.add(prodTable_size_pane);
        
        JScrollPane prodTableSclPane = new JScrollPane(prodTablePane);
//        prodTableSclPane.setPreferredSize(new Dimension(prodtableWidth,prodtableHeight));
//        prodTableSclPane.setMinimumSize(new Dimension(prodtableWidth,prodtableHeight));
    
        prodTableSclPane.setPreferredSize(new Dimension(prodtableWidth,newHeight));
        prodTableSclPane.setMinimumSize(new Dimension(prodtableWidth,newHeight));
        prodTableSclPane.setBorder(new BevelBorder(BevelBorder.LOWERED));
        
        
         // Blance Details Table
        balTable_color_pane = new JPanel(new BorderLayout());
        createDefMOBalColorTable();
        
        balTable_size_pane = new JPanel(new BorderLayout());
        createDefMOBalSizeTable();
        
        balTablePane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0,0));
        balTablePane.add(balTable_color_pane);
        balTablePane.add(balTable_size_pane);
        
        JScrollPane balTableSclPane = new JScrollPane(balTablePane);
//        balTableSclPane.setPreferredSize(new Dimension(baltableWidth,baltableHeight));
//        balTableSclPane.setMinimumSize(new Dimension(baltableWidth,baltableHeight));
        
        balTableSclPane.setPreferredSize(new Dimension(baltableWidth,newHeight));
        balTableSclPane.setMinimumSize(new Dimension(baltableWidth,newHeight));
        balTableSclPane.setBorder(new BevelBorder(BevelBorder.LOWERED));
        
        
        
        
        
        
        // create overall form layout
        
//        FormLayout overallForm = new FormLayout("5dlu,P,F:P:G,5dlu","0dlu,P,0dlu,P,0dlu,F:P:G,2dlu,P,0dlu,F:P:G,2dlu,P,5dlu,P,5dlu");
//        FormLayout overallForm = new FormLayout("5dlu,P,F:P:G,5dlu","0dlu,P,0dlu,P,0dlu,F:P:G,2dlu,P,0dlu,F:P:G,2dlu,P,5dlu,P,5dlu");
//        PanelBuilder overallBuilder = new PanelBuilder(overallForm);
//        overallBuilder.add(MOFormBuilder.getPanel(), cc.xy(2,2));
//        overallBuilder.add(formBuilder.getPanel(), cc.xy(3,2));
//        overallBuilder.addSeparator(BTrek.getRBString("MPROrdQtyTitle"), cc.xywh(2,4,2,1));
//        overallBuilder.add(orderTableSclPane, cc.xywh(2,6,2,1));
//        overallBuilder.addSeparator(BTrek.getRBString("MPRProDDetailsTitle"), cc.xywh(2,8,2,1));
//        overallBuilder.add(prodTableSclPane, cc.xywh(2,10,2,1));
//        overallBuilder.add(buttonBar, cc.xywh(2,12,2,1));
        
        
        FormLayout overallForm = new FormLayout("5dlu,P,F:P:G,5dlu","0dlu,P,0dlu,P,0dlu,F:P:G,2dlu,P,0dlu,F:P:G,2dlu,P,0dlu,F:P:G,5dlu,P,5dlu");
        
       	PanelBuilder overallBuilder = new PanelBuilder(overallForm);
       	overallBuilder.add(MOFormBuilder.getPanel(), cc.xy(2,2));
       	overallBuilder.add(formBuilder.getPanel(), cc.xy(3,2));
        overallBuilder.addSeparator(BTrek.getRBString("MPROrdQtyTitle"), cc.xywh(2,4,2,1));
        overallBuilder.add(orderTableSclPane, cc.xywh(2,6,2,1));
        overallBuilder.addSeparator(BTrek.getRBString("MPRProDDetailsTitle"), cc.xywh(2,8,2,1));
        overallBuilder.add(prodTableSclPane, cc.xywh(2,10,2,1));
        overallBuilder.addSeparator(BTrek.getRBString("MOBalQty"), cc.xywh(2,12,2,1));//MOBalQty
        overallBuilder.add(balTableSclPane, cc.xywh(2,14,2,1));
        overallBuilder.add(buttonBar, cc.xywh(2,16,2,1));
        // -------------- create selection Table --------------
        JPanel formCenterPane = new JPanel(new BorderLayout());
        formCenterPane.add(overallBuilder.getPanel(), BorderLayout.CENTER);
        // ----------------  put everything together --------------------------
        MOProdSIF = new SimpleInternalFrame(BTrek.getRBString("MPRFrameTitle"));
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("MPRClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(exitIconButton);
	JToolBar CurProdToolbar = new ExtToolBar("CurProdToolBar");
        CurProdToolbar.add(buttonBuilder.getPanel());
        MOProdSIF.setToolBar(CurProdToolbar);
        JPanel SIFContent = new JPanel();
        // ---- user of BorderLayout
        SIFContent.setLayout(new BorderLayout());
        SIFContent.add(formCenterPane, BorderLayout.CENTER);
        MOProdSIF.add(SIFContent, BorderLayout.CENTER);
        return MOProdSIF;
    }
    
    private void setMOMatDataToDefault(){
        MOMatDataVec.clear();
        MOColorOrderQttyVec.clear();

        Vector defaultEntry = new Vector();
        defaultEntry.add(new Integer(1));
        defaultEntry.add(BTrek.getRBString("MODefault"));
        MOMatDataVec.add(defaultEntry);

        Vector defaultColorData1 = new Vector();
        defaultColorData1.add("");
        Vector defaultColorData2 = new Vector();
        defaultColorData2.add(BTrek.getRBString("MOTotalSize"));

        MOColorOrderQttyVec.add(defaultColorData1);
        MOColorOrderQttyVec.add(defaultColorData2);
    }
    
    private void setMOSizeDataToDefault(){
        MOSizeDataVec.clear();
        MOSizeOrderQttyVec.clear();

        Vector defaultEntry = new Vector();
        defaultEntry.add(new Integer(1));
        defaultEntry.add("");
        MOSizeDataVec.add(defaultEntry);

        Vector defaultSizeData1 = new Vector();
        defaultSizeData1.add(""); //empty size (no Entry)
        defaultSizeData1.add(""); //empty total qty
        Vector defaultSizeData2 = new Vector();
        defaultSizeData2.add(""); //empty size (no Entry)
        defaultSizeData2.add(""); //empty total qty

        MOSizeOrderQttyVec.add(defaultSizeData1);
        MOSizeOrderQttyVec.add(defaultSizeData2);
    }
    
    private void setprodMOMatDataToDefault(){
        prodMOMatDataVec.clear();
        MOColorProdQttyVec.clear();

        Vector defaultEntry = new Vector();
        defaultEntry.add(new Integer(1));
        defaultEntry.add(BTrek.getRBString("MODefault"));
        prodMOMatDataVec.add(defaultEntry);

        Vector defaultColorData1 = new Vector();
        defaultColorData1.add("");
        Vector defaultColorData2 = new Vector();
        defaultColorData2.add(BTrek.getRBString("MOTotalSize"));

        MOColorProdQttyVec.add(defaultColorData1);
        MOColorProdQttyVec.add(defaultColorData2);
    }
    
    private void setMOProdSizeDataToDefault()
    {
        prodMOSizeDataVec.clear();
        MOSizeProdQttyVec.clear();

        Vector defaultEntry = new Vector();
        defaultEntry.add(new Integer(1));
        defaultEntry.add("");
        prodMOSizeDataVec.add(defaultEntry);

        Vector defaultSizeData1 = new Vector();
        defaultSizeData1.add(""); //empty size (no Entry)
        defaultSizeData1.add(""); //empty total qty
        Vector defaultSizeData2 = new Vector();
        defaultSizeData2.add(""); //empty size (no Entry)
        defaultSizeData2.add(""); //empty total qty

        MOSizeProdQttyVec.add(defaultSizeData1);
        MOSizeProdQttyVec.add(defaultSizeData2);
    }
    
    // creating default order color table    
    private void createDefMOOrdColorTable()
    {
    	// create new Vector
        Vector MOColorColVec = new Vector();
        String materialValue = ((Vector)MOMatDataVec.elementAt(0)).elementAt(1).toString();
        materialValue = materialValue.trim();
        if(MOMatDataVec.size() != 1 || (!materialValue.equals(DEFAULTSTRING)))
        {
            //if the vector is size is not one or is not equals to Default
            
            for(int i=0; i < MOMatDataVec.size(); i++)
            {
                materialValue = ((Vector)MOMatDataVec.elementAt(i)).elementAt(1).toString();
                materialValue = materialValue.trim();
                MOColorColVec.add(materialValue);
            }
        }
        MOColorColVec.add(BTrek.getRBString("MODesign"));
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns
        if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() < MOColorColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOColorColVec.size() -
                                 ((Vector)MOColorOrderQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                
                if(i == (MOColorOrderQttyVec.size()-1))
                {
                    for(int j = 0; j < numColIncrease; j++)
                    {
                        //add at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.add(0,"");
                    }
                }
                else{
                    for(int j = 0; j < numColIncrease; j++){
                        rowVec.add(((Vector)MOColorOrderQttyVec.elementAt(i)).size()-1,"");
                    }
                }
            }
        }
        else if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() > MOColorColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOColorOrderQttyVec.elementAt(0)).size() -
                                 MOColorColVec.size();
            Vector rowVec = null;
            //decrease column for all rows
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColDecrease; j++){
                        //remove at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.removeElementAt(0);
                    }
                }
                else{
                    for(int j = 0; j < numColDecrease; j++){
                        rowVec.removeElementAt(rowVec.size()-2);
                    }
                }
            }
        }
        
        MyTableModel colorTM = new MyTableModel(MOColorOrderQttyVec, MOColorColVec, false);
        orderTable_color = new JTable(colorTM)
        {
           protected JTableHeader createDefaultTableHeader()
           {
               return new GroupableTableHeader(columnModel);
           }
        };
        
        orderTable_color.setDefaultRenderer(Object.class, new ColorTableCellRenderer());
        orderTable_color.setRowSelectionAllowed(true);
        orderTable_color.setColumnSelectionAllowed(true);
        orderTable_color.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        orderTable_color.setEnabled(false);
        //adjust the column width
        TableColumn column = null;
        for(int i=0; i < orderTable_color.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = orderTable_color.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        TableColumnModel color_cm = orderTable_color.getColumnModel();
        ColumnGroup colorGrp = new ColumnGroup(BTrek.getRBString("CSDBColor"));
        for(int i=0; i < MOColorColVec.size(); i++){
            colorGrp.add(color_cm.getColumn(i));
        }
        GroupableTableHeader header = (GroupableTableHeader)orderTable_color.getTableHeader();
        header.addColumnGroup(colorGrp);

        orderTable_color_pane.removeAll();
        orderTable_color_pane.add(orderTable_color.getTableHeader(), BorderLayout.NORTH);
        orderTable_color_pane.add(orderTable_color, BorderLayout.CENTER);
        orderTable_color_pane.updateUI();
    }
    
    // creating default order color table    
    private void createDefMOBalColorTable(){
    	// create new Vector
        Vector MOColorColVec = new Vector();
        String materialValue = ((Vector)MOMatDataVec.elementAt(0)).elementAt(1).toString();
        materialValue = materialValue.trim();
        
        if(MOMatDataVec.size() != 1 || (!materialValue.equals(DEFAULTSTRING))){
            //if the vector is size is not one or is not equals to Default
            for(int i=0; i < MOMatDataVec.size(); i++){
                materialValue = ((Vector)MOMatDataVec.elementAt(i)).elementAt(1).toString();
                materialValue = materialValue.trim();
                MOColorColVec.add(materialValue);
            }
        }
        
        MOColorColVec.add(BTrek.getRBString("MODesign"));
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns
        if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() < MOColorColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOColorColVec.size() -
                                 ((Vector)MOColorOrderQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColIncrease; j++){
                        //add at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.add(0,"");
                    }
                }
                else{
                    for(int j = 0; j < numColIncrease; j++){
                        rowVec.add(((Vector)MOColorOrderQttyVec.elementAt(i)).size()-1,"");
                    }
                }
            }
        }
        else if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() > MOColorColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOColorOrderQttyVec.elementAt(0)).size() -
                                 MOColorColVec.size();
            Vector rowVec = null;
            //decrease column for all rows
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColDecrease; j++){
                        //remove at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.removeElementAt(0);
                    }
                }
                else{
                    for(int j = 0; j < numColDecrease; j++){
                        rowVec.removeElementAt(rowVec.size()-2);
                    }
                }
            }
        }
        MyTableModel balTM = new MyTableModel(MOColorOrderQttyVec, MOColorColVec, false);
        balTable_color = new JTable(balTM){
                               protected JTableHeader createDefaultTableHeader(){
                                   return new GroupableTableHeader(columnModel);
                               }
                           };
        balTable_color.setDefaultRenderer(Object.class, new ColorTableCellRenderer());
        balTable_color.setRowSelectionAllowed(true);
        balTable_color.setColumnSelectionAllowed(true);
        balTable_color.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        balTable_color.setEnabled(false);
        //adjust the column width
        TableColumn column = null;
        for(int i=0; i < balTable_color.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = balTable_color.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        TableColumnModel color_cm = balTable_color.getColumnModel();
        ColumnGroup colorGrp = new ColumnGroup(BTrek.getRBString("CSDBColor"));
        
        for(int i=0; i < MOColorColVec.size(); i++){
            colorGrp.add(color_cm.getColumn(i));
        }
        
        GroupableTableHeader header = (GroupableTableHeader)balTable_color.getTableHeader();
        header.addColumnGroup(colorGrp);

        balTable_color_pane.removeAll();
        balTable_color_pane.add(balTable_color.getTableHeader(), BorderLayout.NORTH);
        balTable_color_pane.add(balTable_color, BorderLayout.CENTER);
        balTable_color_pane.updateUI();
    }
    
	// creating order color table    
    private void createMOOrdColorTable(){
    	MOColorvec.clear();
    	try
        {
            psMOColor.setString(1,MONOSel);
            MOColorvec = BTrek.getMasterDB().preQueryToVector(psMOColor);
    	} 
        catch (SQLException sqle)
        {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } 
        catch (Exception ex2)
        {
            JOptionPane.showMessageDialog(null,"MOProdReport: createMOOrdColorTable()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
        MOColorOrderQttyVec.clear();
        for(int i=0;i<MOColorvec.size();i++)
        {
            Vector newrowvec = new Vector();
            newrowvec.add(MOColorvec.elementAt(i));
            MOColorOrderQttyVec.add(newrowvec);
        }
    	Vector totalsizevec = new Vector();	
    	totalsizevec.add(BTrek.getRBString("MOTotalSize"));

    	MOColorOrderQttyVec.add(totalsizevec);
    	
        // create new Vector
        Vector MOColorColVec = new Vector();

        MOColorColVec.add(BTrek.getRBString("MODesign"));

        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns

        if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() < MOColorColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOColorColVec.size() -
                                 ((Vector)MOColorOrderQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColIncrease; j++){
                        //add at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.add(0,"");
                    }
                }
                else{
                    for(int j = 0; j < numColIncrease; j++){
                        rowVec.add(((Vector)MOColorOrderQttyVec.elementAt(i)).size()-1,"");
                    }
                }
            }
        }
        else if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() > MOColorColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOColorOrderQttyVec.elementAt(0)).size() -
                                 MOColorColVec.size();
            Vector rowVec = null;
            //decrease column for all rows
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColDecrease; j++){
                        //remove at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.removeElementAt(0);
                    }
                }
                else{
                    for(int j = 0; j < numColDecrease; j++){
                        rowVec.removeElementAt(rowVec.size()-2);
                    }
                }
            }
        }
        MyTableModel colorTM = new MyTableModel(MOColorOrderQttyVec, MOColorColVec, false);

        orderTable_color = new JTable(colorTM){
                               protected JTableHeader createDefaultTableHeader(){
                                   return new GroupableTableHeader(columnModel);
                               }
                           };
        orderTable_color.setDefaultRenderer(Object.class, new ColorTableCellRenderer());
        orderTable_color.setRowSelectionAllowed(true);
        orderTable_color.setColumnSelectionAllowed(true);
        orderTable_color.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        orderTable_color.setEnabled(false);

        //adjust the column width
        TableColumn column = null;
        for(int i=0; i < orderTable_color.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = orderTable_color.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }

        TableColumnModel color_cm = orderTable_color.getColumnModel();
        ColumnGroup colorGrp = new ColumnGroup(BTrek.getRBString("CSDBColor"));
        for(int i=0; i < MOColorColVec.size(); i++){
            colorGrp.add(color_cm.getColumn(i));
        }
        GroupableTableHeader header = (GroupableTableHeader)orderTable_color.getTableHeader();
        header.addColumnGroup(colorGrp);

        orderTable_color_pane.removeAll();
        orderTable_color_pane.add(orderTable_color.getTableHeader(), BorderLayout.NORTH);
        orderTable_color_pane.add(orderTable_color, BorderLayout.CENTER);
        orderTable_color_pane.updateUI();
    }
    
    	// creating balance color table    
    private void createMOBalColorTable(){
    	MOColorvec.clear();
    	try
        {
            psMOColor.setString(1,MONOSel);
            MOColorvec = BTrek.getMasterDB().preQueryToVector(psMOColor);
    	} 
        catch (SQLException sqle)
        {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } 
        catch (Exception ex2)
        {
            JOptionPane.showMessageDialog(null,"MOProdReport: createMOOrdColorTable()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
        MOColorOrderQttyVec=new Vector();
        //MOColorOrderQttyVec.clear();
        for(int i=0;i<MOColorvec.size();i++)
        {
            Vector newrowvec = new Vector();
            newrowvec.add(MOColorvec.elementAt(i));
            MOColorOrderQttyVec.add(newrowvec);
        }
    	Vector totalsizevec = new Vector();	
    	totalsizevec.add(BTrek.getRBString("MOTotalSize"));

    	MOColorOrderQttyVec.add(totalsizevec);
    	
        // create new Vector
        Vector MOColorColVec = new Vector();

        MOColorColVec.add(BTrek.getRBString("MODesign"));

        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns

        if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() < MOColorColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOColorColVec.size() -
                                 ((Vector)MOColorOrderQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColIncrease; j++){
                        //add at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.add(0,"");
                    }
                }
                else{
                    for(int j = 0; j < numColIncrease; j++){
                        rowVec.add(((Vector)MOColorOrderQttyVec.elementAt(i)).size()-1,"");
                    }
                }
            }
        }
        else if(((Vector)MOColorOrderQttyVec.elementAt(0)).size() > MOColorColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOColorOrderQttyVec.elementAt(0)).size() -
                                 MOColorColVec.size();
            Vector rowVec = null;
            //decrease column for all rows
            for(int i = 0; i < MOColorOrderQttyVec.size(); i++){
                rowVec = (Vector)MOColorOrderQttyVec.elementAt(i);
                if(i == (MOColorOrderQttyVec.size()-1)){
                    for(int j = 0; j < numColDecrease; j++){
                        //remove at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.removeElementAt(0);
                    }
                }
                else{
                    for(int j = 0; j < numColDecrease; j++){
                        rowVec.removeElementAt(rowVec.size()-2);
                    }
                }
            }
        }
        MyTableModel colorTM = new MyTableModel(MOColorOrderQttyVec, MOColorColVec, false);

        balTable_color = new JTable(colorTM){
                               protected JTableHeader createDefaultTableHeader(){
                                   return new GroupableTableHeader(columnModel);
                               }
                           };
        balTable_color.setDefaultRenderer(Object.class, new ColorTableCellRenderer());
        balTable_color.setRowSelectionAllowed(true);
        balTable_color.setColumnSelectionAllowed(true);
        balTable_color.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        balTable_color.setEnabled(false);

        //adjust the column width
        TableColumn column = null;
        for(int i=0; i < balTable_color.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = balTable_color.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }

        TableColumnModel color_cm = balTable_color.getColumnModel();
        ColumnGroup colorGrp = new ColumnGroup(BTrek.getRBString("CSDBColor"));
        for(int i=0; i < MOColorColVec.size(); i++){
            colorGrp.add(color_cm.getColumn(i));
        }
        GroupableTableHeader header = (GroupableTableHeader)balTable_color.getTableHeader();
        header.addColumnGroup(colorGrp);

        balTable_color_pane.removeAll();
        balTable_color_pane.add(balTable_color.getTableHeader(), BorderLayout.NORTH);
        balTable_color_pane.add(balTable_color, BorderLayout.CENTER);
        balTable_color_pane.updateUI();
    }
    // creating Default MO order size table
    private void createDefMOSizeTable(){
        // create new Vector
        Vector MOSizeColVec = new Vector();

        String sizeValue = ((Vector)MOSizeDataVec.elementAt(0)).elementAt(1).toString();
        sizeValue = sizeValue.trim();

        if(MOSizeDataVec.size() != 1 || (!sizeValue.equals(""))){
            //if the vector is size is not one or is not equals to emptyString
            for(int i=0; i < MOSizeDataVec.size(); i++){
                sizeValue = ((Vector)MOSizeDataVec.elementAt(i)).elementAt(1).toString();
                sizeValue = sizeValue.trim();
                MOSizeColVec.add(sizeValue);
            }
        }
        else{
            MOSizeColVec.add(BTrek.getRBString("NoEntry"));
        }
        MOSizeColVec.add(BTrek.getRBString("MOTotalColor"));
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns

        if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() < MOSizeColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOSizeColVec.size() -
                                 ((Vector)MOSizeOrderQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                for(int j = 0; j < numColIncrease; j++){
                    rowVec.add(rowVec.size()-1,""); //add before the total column
                }
            }
        }
        else if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() > MOSizeColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOSizeOrderQttyVec.elementAt(0)).size() -
                                 MOSizeColVec.size();

            Vector rowVec = null;

            //decrease column for all rows
            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                for(int j = 0; j < numColDecrease; j++){
                    rowVec.removeElementAt(rowVec.size()-2); //remove column before total column
                }
            }
        }
        MyTableModel sizeTM = new MyTableModel(MOSizeOrderQttyVec, MOSizeColVec, false);
        
        orderTable_size = new JTable(sizeTM)
        {
              protected JTableHeader createDefaultTableHeader(){
                  return new GroupableTableHeader(columnModel);
              }
              //  Place cell in edit mode when it 'gains focus'
              public void changeSelection(final int row, final int column, boolean toggle, boolean extend){
                  super.changeSelection(row, column, toggle, extend);
                  if (editCellAt(row, column))
                      getEditorComponent().requestFocusInWindow();
              }
              //  Select the text when the cell starts editing
              public boolean editCellAt(int row, int column, EventObject e)
              {
                  boolean result = super.editCellAt(row, column, e);
                  final Component editor = getEditorComponent();

                  if (editor != null && editor instanceof JTextComponent)
                  {
                      SwingUtilities.invokeLater(new Runnable()
                      {
                         public void run(){
                             ((JTextComponent)editor).selectAll();
                         }
                      });
                  }
                  return result;
              }
        };
        
        orderTable_size.setDefaultRenderer(Object.class, new SizeTableCellRenderer());
        orderTable_size.setRowSelectionAllowed(true);
        orderTable_size.setColumnSelectionAllowed(true);
        orderTable_size.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        orderTable_size.setEnabled(false);//orderTable_size;balTable_size

        TableColumnModel size_cm = orderTable_size.getColumnModel();
        ColumnGroup sizeGrp = new ColumnGroup(BTrek.getRBString("CSDBSize"));
        
        for(int i=0; i < MOSizeColVec.size()-1; i++){
            sizeGrp.add(size_cm.getColumn(i));
        }
        TableColumn column = null;
        for(int i=0; i < orderTable_size.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = orderTable_size.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        TableColumn lastColumn = size_cm.getColumn(orderTable_size.getColumnCount()-1);
        lastColumn.setCellRenderer(new SizeTableCellRenderer());

        GroupableTableHeader header = (GroupableTableHeader)orderTable_size.getTableHeader();
        header.addColumnGroup(sizeGrp);

        orderTable_size_pane.removeAll();
        orderTable_size_pane.add(orderTable_size.getTableHeader(), BorderLayout.NORTH);
        orderTable_size_pane.add(orderTable_size, BorderLayout.CENTER);
        orderTable_size_pane.updateUI();
    }
    
    
     private void createDefMOBalSizeTable(){
        // create new Vector
        Vector MOSizeColVec = new Vector();

        String sizeValue = ((Vector)MOSizeDataVec.elementAt(0)).elementAt(1).toString();
        sizeValue = sizeValue.trim();

        if(MOSizeDataVec.size() != 1 || (!sizeValue.equals(""))){
            //if the vector is size is not one or is not equals to emptyString
            for(int i=0; i < MOSizeDataVec.size(); i++){
                sizeValue = ((Vector)MOSizeDataVec.elementAt(i)).elementAt(1).toString();
                sizeValue = sizeValue.trim();
                MOSizeColVec.add(sizeValue);
            }
        }
        else{
            MOSizeColVec.add(BTrek.getRBString("NoEntry"));
        }
        MOSizeColVec.add(BTrek.getRBString("MOTotalColor"));
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns

        if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() < MOSizeColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOSizeColVec.size() -
                                 ((Vector)MOSizeOrderQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                for(int j = 0; j < numColIncrease; j++){
                    rowVec.add(rowVec.size()-1,""); //add before the total column
                }
            }
        }
        else if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() > MOSizeColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOSizeOrderQttyVec.elementAt(0)).size() -
                                 MOSizeColVec.size();

            Vector rowVec = null;

            //decrease column for all rows
            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                for(int j = 0; j < numColDecrease; j++){
                    rowVec.removeElementAt(rowVec.size()-2); //remove column before total column
                }
            }
        }
        MyTableModel sizeTM = new MyTableModel(MOSizeOrderQttyVec, MOSizeColVec, false);
        balTable_size = new JTable(sizeTM){
                              protected JTableHeader createDefaultTableHeader(){
                                  return new GroupableTableHeader(columnModel);
                              }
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
        balTable_size.setDefaultRenderer(Object.class, new SizeTableCellRenderer());
        balTable_size.setRowSelectionAllowed(true);
        balTable_size.setColumnSelectionAllowed(true);
        balTable_size.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        balTable_size.setEnabled(false);

        TableColumnModel size_cm = balTable_size.getColumnModel();
        ColumnGroup sizeGrp = new ColumnGroup(BTrek.getRBString("CSDBSize"));
        for(int i=0; i < MOSizeColVec.size()-1; i++){
            sizeGrp.add(size_cm.getColumn(i));
        }
        
        TableColumn column = null;
        for(int i=0; i < balTable_size.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = balTable_size.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        TableColumn lastColumn = size_cm.getColumn(balTable_size.getColumnCount()-1);
        lastColumn.setCellRenderer(new SizeTableCellRenderer());

        GroupableTableHeader header = (GroupableTableHeader)balTable_size.getTableHeader();
        header.addColumnGroup(sizeGrp);

        balTable_size_pane.removeAll();
        balTable_size_pane.add(balTable_size.getTableHeader(), BorderLayout.NORTH);
        balTable_size_pane.add(balTable_size, BorderLayout.CENTER);
        balTable_size_pane.updateUI();
    }
     
   // creating MO order size table
    private void createMOSizeTable(){
            MOSizeVec.clear();
            Vector NewMOColorVec = new Vector();
            MOQtyVec.clear();
            try{
                psMOSize.setString(1,MONOSel);
                MOSizeVec = BTrek.getMasterDB().preQueryToVector(psMOSize);

                psMOColor.setString(1,MONOSel);
                NewMOColorVec = BTrek.getMasterDB().preQueryToVector(psMOColor);

                psMOOrdQty.setString(1,MONOSel);			
                MOQtyVec = BTrek.getMasterDB().preQueryToVector(psMOOrdQty);
            } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null,"MOProdReport: createMOSizeTable()\n"+ ex2, BTrek.getRBString("Message"), 1);
            }
        // Order Quantity Sizes Column Vector 
        MOSizeColVec = new Vector();
        
        MOSizeColVec.clear();
        for(int c=0; c < MOSizeVec.size(); c++){
       		MOSizeColVec.add(MOSizeVec.elementAt(c));
        }
       	MOSizeColVec.add(BTrek.getRBString("MOTotalColor"));
       	// Order Quantity Value
        MOSizeOrderQttyVec=new Vector();
       	MOSizeOrderQttyVec.clear();
       	// Get the MO Order Quantity and store into a vector
        for(int k=0; k < NewMOColorVec.size(); k++){
        	Vector newRow = new Vector();
        	int ordTotalcolor = 0;
        	for(int j=0; j < MOSizeVec.size();j++)
                {
                    boolean Qtyexist = false;		
                    // loop the MOQuantity Query
                    for(int c=0; c < MOQtyVec.size(); c++)
                    {	
                        String Qtycolor = ((Vector)MOQtyVec.elementAt(c)).elementAt(0).toString();
                        String Qtysize = ((Vector)MOQtyVec.elementAt(c)).elementAt(1).toString();
                        String strcolor = NewMOColorVec.elementAt(k).toString();
                        String strsize = MOSizeVec.elementAt(j).toString();

                        // check for match color & sizes
                        if(Qtycolor.equals(strcolor) &&
                            Qtysize.equals(strsize)){

                            Qtyexist = true;
                            newRow.add(((Vector)MOQtyVec.elementAt(c)).elementAt(2));
                            ordTotalcolor = ordTotalcolor + ((Integer)((Vector)MOQtyVec.elementAt(c)).elementAt(2)).intValue();
                        }
                    }  	
                    //if there is no match
                    if(!Qtyexist){
                            newRow.add("0");
                            ordTotalcolor = ordTotalcolor + 0;
                    }			
        	}
        	newRow.add(new Integer(ordTotalcolor));
     		MOSizeOrderQttyVec.add(newRow);
     	}  
        // Get the Order Quantity total sizes and store into a vetor
        int overallTotalsize = 0;
        Vector overallsizevec = new Vector();
        
        for(int j=0; j < MOSizeVec.size();j++){	
        	int ord_Totalsize = 0;
        	for(int k=0; k < NewMOColorVec.size(); k++){
        		String str_size = MOSizeVec.elementAt(j).toString();
        		boolean Qty_Exist = false;
        		for(int c=0; c < MOQtyVec.size(); c++){	
        			String Qty_color = ((Vector)MOQtyVec.elementAt(c)).elementAt(0).toString();
        			String Qty_size = ((Vector)MOQtyVec.elementAt(c)).elementAt(1).toString();
        			String str_color = NewMOColorVec.elementAt(k).toString();
        			// check for match color & sizes
        			if(Qty_color.equals(str_color) && Qty_size.equals(str_size)){
        				Qty_Exist = true;
        				ord_Totalsize = ord_Totalsize + ((Integer)((Vector)MOQtyVec.elementAt(c)).elementAt(2)).intValue();
        			}
        		}
        		if(!Qty_Exist){
      				ord_Totalsize = ord_Totalsize + 0;
      			}	
        	}
        	overallsizevec.add(new Integer(ord_Totalsize));
        	overallTotalsize = ord_Totalsize + overallTotalsize;
       }
       OrderTotalSize = overallTotalsize;
       overallsizevec.add(new Integer(overallTotalsize));
       MOSizeOrderQttyVec.add(overallsizevec);

       //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns

        if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() < MOSizeColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOSizeColVec.size() -
                                 ((Vector)MOSizeOrderQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                for(int j = 0; j < numColIncrease; j++){
                    rowVec.add(rowVec.size()-1,""); //add before the total column
                }
            }
        }
        else if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() > MOSizeColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOSizeOrderQttyVec.elementAt(0)).size() -
                                 MOSizeColVec.size();
            Vector rowVec = null;
            //decrease column for all rows
            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
                for(int j = 0; j < numColDecrease; j++){
                    rowVec.removeElementAt(rowVec.size()-2); //remove column before total column
                }
            }
        }
        MyTableModel sizeTM = new MyTableModel(MOSizeOrderQttyVec, MOSizeColVec, false);
        orderTable_size = new JTable(sizeTM){
                              protected JTableHeader createDefaultTableHeader(){
                                  return new GroupableTableHeader(columnModel);
                              }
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
        orderTable_size.setDefaultRenderer(Object.class, new SizeTableCellRenderer());
        orderTable_size.setRowSelectionAllowed(true);
        orderTable_size.setColumnSelectionAllowed(true);
        orderTable_size.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
	orderTable_size.setEnabled(false);

        TableColumnModel size_cm = orderTable_size.getColumnModel();
        ColumnGroup sizeGrp = new ColumnGroup(BTrek.getRBString("CSDBSize"));
        for(int i=0; i < MOSizeColVec.size()-1; i++){
            sizeGrp.add(size_cm.getColumn(i));
            TableColumn curColumn = size_cm.getColumn(i);
            curColumn.setCellRenderer(new SizeTableCellRenderer());
        }
        TableColumn column = null;
        for(int i=0; i < orderTable_size.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = orderTable_size.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        TableColumn lastColumn = size_cm.getColumn(orderTable_size.getColumnCount()-1);
        lastColumn.setCellRenderer(new SizeTableCellRenderer());

        GroupableTableHeader header = (GroupableTableHeader)orderTable_size.getTableHeader();
        header.addColumnGroup(sizeGrp);

        orderTable_size_pane.removeAll();
        orderTable_size_pane.add(orderTable_size.getTableHeader(), BorderLayout.NORTH);
        orderTable_size_pane.add(orderTable_size, BorderLayout.CENTER);
        orderTable_size_pane.updateUI();
        //System.out.println("done with creating orderTable for size");
    }
    
    // creating MO order size table
    private void createMOBalSizeTable(){
        
        
        int orderQtyVecSize=  MOSizeOrderQttyVec.size();
        int prodQtyVecSize=  MOSizeProdQttyVec.size();
        int moSizeColVec =MOSizeColVec.size();
         Vector balVector = new Vector();;
        if(orderQtyVecSize == prodQtyVecSize)
        {
            //balVector = new Vector();
            
            for(int i=0;i<orderQtyVecSize;i++)
            {
                Vector orderVecRow =(Vector)MOSizeOrderQttyVec.elementAt(i);
                Vector prodVecRow =(Vector)MOSizeProdQttyVec.elementAt(i);
                
                if(orderVecRow.size() == prodVecRow.size())
                {
                    Vector balVecRow = new Vector();
                    
                    for(int j=0;j<orderVecRow.size();j++)
                    {
                        int orderQty = Integer.parseInt(orderVecRow.elementAt(j).toString()) ;
                        int prodQty = Integer.parseInt(prodVecRow.elementAt(j).toString());
                        
                        int balQty = orderQty-prodQty;
                        balVecRow.add(balQty);
                    }
                    balVector.add(balVecRow);
                }
            }
        }
        
//            MOSizeVec.clear();
//            Vector NewMOColorVec = new Vector();
//            MOQtyVec.clear();
//            try{
//                psMOSize.setString(1,MONOSel);
//                MOSizeVec = BTrek.getMasterDB().preQueryToVector(psMOSize);
//
//                psMOColor.setString(1,MONOSel);
//                NewMOColorVec = BTrek.getMasterDB().preQueryToVector(psMOColor);
//
//                psMOOrdQty.setString(1,MONOSel);			
//                MOQtyVec = BTrek.getMasterDB().preQueryToVector(psMOOrdQty);
//            } catch (SQLException sqle) {
//            try{
//                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
//                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
//            } catch (Exception ex){
//                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
//            }
//            } catch (Exception ex2){
//                JOptionPane.showMessageDialog(null,"MOProdReport: createMOSizeTable()\n"+ ex2, BTrek.getRBString("Message"), 1);
//            }
//        // Order Quantity Sizes Column Vector 
//        Vector MOSizeColVec = new Vector();
//        
//        MOSizeColVec.clear();
//        for(int c=0; c < MOSizeVec.size(); c++){
//       		MOSizeColVec.add(MOSizeVec.elementAt(c));
//        }
//       	MOSizeColVec.add(BTrek.getRBString("MOTotalColor"));
//       	// Order Quantity Value
//        MOSizeOrderQttyVec= new Vector();
//       	MOSizeOrderQttyVec.clear();
//       	// Get the MO Order Quantity and store into a vector
//        for(int k=0; k < NewMOColorVec.size(); k++){
//        	Vector newRow = new Vector();
//        	int ordTotalcolor = 0;
//        	for(int j=0; j < MOSizeVec.size();j++){
//        		boolean Qtyexist = false;		
//        		// loop the MOQuantity Query
//        		for(int c=0; c < MOQtyVec.size(); c++)
//                        {	
//                            String Qtycolor = ((Vector)MOQtyVec.elementAt(c)).elementAt(0).toString();
//                            String Qtysize = ((Vector)MOQtyVec.elementAt(c)).elementAt(1).toString();
//                            String strcolor = NewMOColorVec.elementAt(k).toString();
//                            String strsize = MOSizeVec.elementAt(j).toString();
//
//                            // check for match color & sizes
//                            if(Qtycolor.equals(strcolor) &&
//                               Qtysize.equals(strsize)){
//
//                                    Qtyexist = true;
//                                    newRow.add(((Vector)MOQtyVec.elementAt(c)).elementAt(2));
//                                    ordTotalcolor = ordTotalcolor + ((Integer)((Vector)MOQtyVec.elementAt(c)).elementAt(2)).intValue();
//                            }
//      			}  	
//      			// if there is no match
//      			if(!Qtyexist){
//      				newRow.add("0");
//      				ordTotalcolor = ordTotalcolor + 0;
//      			}			
//        	}
//        	newRow.add(new Integer(ordTotalcolor));
//     		MOSizeOrderQttyVec.add(newRow);
//     	}  
//        // Get the Order Quantity total sizes and store into a vetor
//        int overallTotalsize = 0;
//        Vector overallsizevec = new Vector();
//        
//        for(int j=0; j < MOSizeVec.size();j++){	
//        	int ord_Totalsize = 0;
//        	for(int k=0; k < NewMOColorVec.size(); k++){
//        		String str_size = MOSizeVec.elementAt(j).toString();
//        		boolean Qty_Exist = false;
//        		for(int c=0; c < MOQtyVec.size(); c++){	
//        			String Qty_color = ((Vector)MOQtyVec.elementAt(c)).elementAt(0).toString();
//        			String Qty_size = ((Vector)MOQtyVec.elementAt(c)).elementAt(1).toString();
//        			String str_color = NewMOColorVec.elementAt(k).toString();
//        			// check for match color & sizes
//        			if(Qty_color.equals(str_color) && Qty_size.equals(str_size)){
//        				Qty_Exist = true;
//        				ord_Totalsize = ord_Totalsize + ((Integer)((Vector)MOQtyVec.elementAt(c)).elementAt(2)).intValue();
//        			}
//        		}
//        		if(!Qty_Exist){
//      				ord_Totalsize = ord_Totalsize + 0;
//      			}	
//        	}
//        	overallsizevec.add(new Integer(ord_Totalsize));
//        	overallTotalsize = ord_Totalsize + overallTotalsize;
//       }
//       OrderTotalSize = overallTotalsize;
//       overallsizevec.add(new Integer(overallTotalsize));
//       MOSizeOrderQttyVec.add(overallsizevec);
//
//       //check if need to increase or decrease the current data column in the color Qtty entry table
//        //depending on the changing name columns
//
//        if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() < MOSizeColVec.size()){
//            //if data column is smaller, increase the data column
//            int numColIncrease = MOSizeColVec.size() -
//                                 ((Vector)MOSizeOrderQttyVec.elementAt(0)).size();
//            Vector rowVec = null;
//            //increase column for all row
//            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
//                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
//                for(int j = 0; j < numColIncrease; j++){
//                    rowVec.add(rowVec.size()-1,""); //add before the total column
//                }
//            }
//        }
//        else if(((Vector)MOSizeOrderQttyVec.elementAt(0)).size() > MOSizeColVec.size()){
//            //if data column is bigger, decrease the data column
//            int numColDecrease = ((Vector)MOSizeOrderQttyVec.elementAt(0)).size() -
//                                 MOSizeColVec.size();
//            Vector rowVec = null;
//            //decrease column for all rows
//            for(int i = 0; i < MOSizeOrderQttyVec.size(); i++){
//                rowVec = (Vector)MOSizeOrderQttyVec.elementAt(i);
//                for(int j = 0; j < numColDecrease; j++){
//                    rowVec.removeElementAt(rowVec.size()-2); //remove column before total column
//                }
//            }
//        }
       // MyTableModel sizeTM = new MyTableModel(MOSizeOrderQttyVec, MOSizeColVec, false);
        
        MyTableModel sizeTM = new MyTableModel(balVector, MOSizeColVec, false);
        balTable_size = new JTable(sizeTM){
                              protected JTableHeader createDefaultTableHeader(){
                                  return new GroupableTableHeader(columnModel);
                              }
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
        balTable_size.setDefaultRenderer(Object.class, new SizeTableCellRenderer());
        balTable_size.setRowSelectionAllowed(true);
        balTable_size.setColumnSelectionAllowed(true);
        balTable_size.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
	balTable_size.setEnabled(false);

        TableColumnModel size_cm = balTable_size.getColumnModel();
        ColumnGroup sizeGrp = new ColumnGroup(BTrek.getRBString("CSDBSize"));
        for(int i=0; i < MOSizeColVec.size()-1; i++){
            sizeGrp.add(size_cm.getColumn(i));
            TableColumn curColumn = size_cm.getColumn(i);
            curColumn.setCellRenderer(new SizeTableCellRenderer());
        }
         TableColumn column = null;
        for(int i=0; i < balTable_size.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = balTable_size.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        TableColumn lastColumn = size_cm.getColumn(balTable_size.getColumnCount()-1);
        lastColumn.setCellRenderer(new SizeTableCellRenderer());

        GroupableTableHeader header = (GroupableTableHeader)balTable_size.getTableHeader();
        header.addColumnGroup(sizeGrp);

        balTable_size_pane.removeAll();
        balTable_size_pane.add(balTable_size.getTableHeader(), BorderLayout.NORTH);
        balTable_size_pane.add(balTable_size, BorderLayout.CENTER);
        balTable_size_pane.updateUI();
        //System.out.println("done with creating orderTable for size");
    }
    
    
    // Create Production details MO color Default Table
    private void createDefMOProdColorTable(){
    	// create new Vector
        Vector MOColorColVec = new Vector();
        String materialValue = ((Vector)prodMOMatDataVec.elementAt(0)).elementAt(1).toString();
        materialValue = materialValue.trim();

        if(prodMOMatDataVec.size() != 1 || (!materialValue.equals(DEFAULTSTRING))){
            //if the vector is size is not one or is not equals to Default
            for(int i=0; i < prodMOMatDataVec.size(); i++){
                materialValue = ((Vector)prodMOMatDataVec.elementAt(i)).elementAt(1).toString();
                materialValue = materialValue.trim();
                MOColorColVec.add(materialValue);
            }
        }
        MOColorColVec.add(BTrek.getRBString("MODesign"));
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns
        if(((Vector)MOColorProdQttyVec.elementAt(0)).size() < MOColorColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOColorColVec.size() -
                                 ((Vector)MOColorProdQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOColorProdQttyVec.size(); i++){
                rowVec = (Vector)MOColorProdQttyVec.elementAt(i);
                if(i == (MOColorProdQttyVec.size()-1)){
                    for(int j = 0; j < numColIncrease; j++){
                        //add at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.add(0,"");
                    }
                }
                else{
                    for(int j = 0; j < numColIncrease; j++){
                        rowVec.add(((Vector)MOColorProdQttyVec.elementAt(i)).size()-1,"");
                    }
                }
            }
        }
        else if(((Vector)MOColorProdQttyVec.elementAt(0)).size() > MOColorColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOColorProdQttyVec.elementAt(0)).size() -
                                 MOColorColVec.size();
            Vector rowVec = null;
            //decrease column for all rows
            for(int i = 0; i < MOColorProdQttyVec.size(); i++){
                rowVec = (Vector)MOColorProdQttyVec.elementAt(i);
                if(i == (MOColorProdQttyVec.size()-1)){
                    for(int j = 0; j < numColDecrease; j++){
                        //remove at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.removeElementAt(0);
                    }
                }
                else{
                    for(int j = 0; j < numColDecrease; j++){
                        rowVec.removeElementAt(rowVec.size()-2);
                    }
                }
            }
        }
        MyTableModel colorTM = new MyTableModel(MOColorProdQttyVec, MOColorColVec, false);
        prodTable_color = new JTable(colorTM){
                               protected JTableHeader createDefaultTableHeader(){
                                   return new GroupableTableHeader(columnModel);
                               }
                           };
        prodTable_color.setDefaultRenderer(Object.class, new ColorTableCellRenderer());
        prodTable_color.setRowSelectionAllowed(true);
        prodTable_color.setColumnSelectionAllowed(true);
        prodTable_color.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        prodTable_color.setEnabled(false);
        //adjust the column width
        TableColumn column = null;
        for(int i=0; i < prodTable_color.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = prodTable_color.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        TableColumnModel color_cm = prodTable_color.getColumnModel();
        ColumnGroup colorGrp = new ColumnGroup(BTrek.getRBString("CSDBColor"));
        for(int i=0; i < MOColorColVec.size(); i++){
            colorGrp.add(color_cm.getColumn(i));
        }
        GroupableTableHeader header = (GroupableTableHeader)prodTable_color.getTableHeader();
        header.addColumnGroup(colorGrp);
        prodTable_color_pane.removeAll();
        prodTable_color_pane.add(prodTable_color.getTableHeader(), BorderLayout.NORTH);
        prodTable_color_pane.add(prodTable_color, BorderLayout.CENTER);
        prodTable_color_pane.updateUI();
    }
    
    // create MO Production Details Size Default Table
    private void createDefMOProdSizeTable(){
        // create new Vector
        Vector MOSizeColVec = new Vector();

        String sizeValue = ((Vector)prodMOSizeDataVec.elementAt(0)).elementAt(1).toString();
        sizeValue = sizeValue.trim();

        if(prodMOSizeDataVec.size() != 1 || (!sizeValue.equals(""))){
            //if the vector is size is not one or is not equals to emptyString
            for(int i=0; i < prodMOSizeDataVec.size(); i++){
                sizeValue = ((Vector)prodMOSizeDataVec.elementAt(i)).elementAt(1).toString();
                sizeValue = sizeValue.trim();
                MOSizeColVec.add(sizeValue);
            }
        }
        else{
            MOSizeColVec.add(BTrek.getRBString("NoEntry"));
        }
        MOSizeColVec.add(BTrek.getRBString("MOTotalColor"));
        //System.out.println(MOSizeColVec);
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns
        if(((Vector)MOSizeProdQttyVec.elementAt(0)).size() < MOSizeColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOSizeColVec.size() -
                                 ((Vector)MOSizeProdQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOSizeProdQttyVec.size(); i++){
                rowVec = (Vector)MOSizeProdQttyVec.elementAt(i);
                for(int j = 0; j < numColIncrease; j++){
                    rowVec.add(rowVec.size()-1,""); //add before the total column
                }
            }
        }
        else if(((Vector)MOSizeProdQttyVec.elementAt(0)).size() > MOSizeColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOSizeProdQttyVec.elementAt(0)).size() -
                                 MOSizeColVec.size();
            Vector rowVec = null;
            //decrease column for all rows
            for(int i = 0; i < MOSizeProdQttyVec.size(); i++){
                rowVec = (Vector)MOSizeProdQttyVec.elementAt(i);
                for(int j = 0; j < numColDecrease; j++){
                    rowVec.removeElementAt(rowVec.size()-2); //remove column before total column
                }
            }
        }
        MyTableModel sizeTM = new MyTableModel(MOSizeProdQttyVec, MOSizeColVec, false);
        prodTable_size = new JTable(sizeTM){
                              protected JTableHeader createDefaultTableHeader(){
                                  return new GroupableTableHeader(columnModel);
                              }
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
        prodTable_size.setDefaultRenderer(Object.class, new SizeTableCellRenderer());
        prodTable_size.setRowSelectionAllowed(true);
        prodTable_size.setColumnSelectionAllowed(true);
        prodTable_size.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        prodTable_size.setEnabled(false);
        
        TableColumnModel size_cm = prodTable_size.getColumnModel();
        ColumnGroup sizeGrp = new ColumnGroup(BTrek.getRBString("CSDBSize"));
        for(int i=0; i < MOSizeColVec.size()-1; i++){
            sizeGrp.add(size_cm.getColumn(i));
        }
         TableColumn column = null;
        for(int i=0; i < prodTable_size.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = prodTable_size.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        TableColumn lastColumn = size_cm.getColumn(prodTable_size.getColumnCount()-1);
        lastColumn.setCellRenderer(new SizeTableCellRenderer());

        GroupableTableHeader header = (GroupableTableHeader)prodTable_size.getTableHeader();
        header.addColumnGroup(sizeGrp);

        prodTable_size_pane.removeAll();
        prodTable_size_pane.add(prodTable_size.getTableHeader(), BorderLayout.NORTH);
        prodTable_size_pane.add(prodTable_size, BorderLayout.CENTER);
        prodTable_size_pane.updateUI();
        //System.out.println("done with creating orderTable for size");
    }
    // Create MO Production Details Color Table
    private void createMOProdColorTable(){
    	Vector prodMOColorvec = new Vector();
        
    	try{
            psMOColor.setString(1,MONOSel);
                      prodMOColorvec = BTrek.getMasterDB().preQueryToVector(psMOColor);
            } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null,"MOProdReport: createMOProdColorTable()\n"+ ex2, BTrek.getRBString("Message"), 1);
            }
            MOColorProdQttyVec.clear();
            for(int i=0;i<prodMOColorvec.size();i++){
                    Vector newrowvec = new Vector();
                    newrowvec.add(prodMOColorvec.elementAt(i));
                    MOColorProdQttyVec.add(newrowvec);
            }
    	Vector totalsizevec = new Vector();	
    	totalsizevec.add(BTrek.getRBString("MOTotalSize"));	
    	MOColorProdQttyVec.add(totalsizevec);
    	// create new Vector
        Vector MOColorColVec = new Vector();
        MOColorColVec.add(BTrek.getRBString("MODesign"));
        //check if need to increase or decrease the current data column in the color Qtty entry table
        //depending on the changing name columns
        if(((Vector)MOColorProdQttyVec.elementAt(0)).size() < MOColorColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOColorColVec.size() -
                                 ((Vector)MOColorProdQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOColorProdQttyVec.size(); i++){
                rowVec = (Vector)MOColorProdQttyVec.elementAt(i);
                if(i == (MOColorProdQttyVec.size()-1)){
                    for(int j = 0; j < numColIncrease; j++){
                        //add at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.add(0,"");
                    }
                }
                else{
                    for(int j = 0; j < numColIncrease; j++){
                        rowVec.add(((Vector)MOColorProdQttyVec.elementAt(i)).size()-1,"");
                    }
                }
            }
        }
        else if(((Vector)MOColorProdQttyVec.elementAt(0)).size() > MOColorColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOColorProdQttyVec.elementAt(0)).size() -
                                 MOColorColVec.size();
            Vector rowVec = null;
            //decrease column for all rows
            for(int i = 0; i < MOColorProdQttyVec.size(); i++){
                rowVec = (Vector)MOColorProdQttyVec.elementAt(i);
                if(i == (MOColorProdQttyVec.size()-1)){
                    for(int j = 0; j < numColDecrease; j++){
                        //remove at the first column for the last row to keep "total (size)" label
                        //on the right most column
                        rowVec.removeElementAt(0);
                    }
                }
                else{
                    for(int j = 0; j < numColDecrease; j++){
                        rowVec.removeElementAt(rowVec.size()-2);
                    }
                }
            }
        }
        MyTableModel colorTM = new MyTableModel(MOColorProdQttyVec, MOColorColVec, false);
        prodTable_color = new JTable(colorTM){
                               protected JTableHeader createDefaultTableHeader(){
                                   return new GroupableTableHeader(columnModel);
                               }
                           };
        prodTable_color.setDefaultRenderer(Object.class, new ColorTableCellRenderer());
        prodTable_color.setRowSelectionAllowed(true);
        prodTable_color.setColumnSelectionAllowed(true);
        prodTable_color.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        prodTable_color.setEnabled(false);

        //adjust the column width
        TableColumn column = null;
        for(int i=0; i < prodTable_color.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = prodTable_color.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }

        TableColumnModel color_cm = prodTable_color.getColumnModel();
        ColumnGroup colorGrp = new ColumnGroup(BTrek.getRBString("CSDBColor"));
        for(int i=0; i < MOColorColVec.size(); i++){
            colorGrp.add(color_cm.getColumn(i));
        }
        GroupableTableHeader header = (GroupableTableHeader)prodTable_color.getTableHeader();
        header.addColumnGroup(colorGrp);

        prodTable_color_pane.removeAll();
        prodTable_color_pane.add(prodTable_color.getTableHeader(), BorderLayout.NORTH);
        prodTable_color_pane.add(prodTable_color, BorderLayout.CENTER);
        prodTable_color_pane.updateUI();
    }
    
   // create MO Production Details Size Table
    private void createMOProdSizeTable()
    {
	Vector prodMOSizeVec = new Vector();
    	Vector newProdColorVec = new Vector();
    	String ProdQtyStat = " select prodid,sum(piececnt) as ProdQty from ewl "; 
        
    	try
        {
            psMOSize.setString(1,MONOSel);
            prodMOSizeVec = BTrek.getMasterDB().preQueryToVector(psMOSize);

            psMOColor.setString(1,MONOSel);
            newProdColorVec = BTrek.getMasterDB().preQueryToVector(psMOColor);
	} 
        catch (SQLException sqle) 
        {
                try
                {
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } 
                catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
        } catch (Exception ex2){
                JOptionPane.showMessageDialog(null, "MOProdReport: createMOProdSizeTable() - "+
                                          "MO Size and Color Query.\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    	
                String ProdIdQ = " where (prodid = ? and "+
	  	" opcode = ?) ";
               // " opcode = (select lastopcode from production where prodid = ?)) ";
		//" opcode = (select top 1 opcode from allbundleseq where prodid = ? order by seqno desc)) ";
		String GrpOrdBy = " group by prodid order by prodid asc ";
                String prod_last = "(select lastopcode from production where prodid = ?)";
                PreparedStatement psprod_last;
                String mono_production = "SELECT PRODID FROM PRODUCTION WHERE MONO= ? AND PRODID=? ";
                PreparedStatement psmono_production;
		String MO_Color = "";
		
		Vector VecProdQty = new Vector();
					
		for(int k=0; k<newProdColorVec.size(); k++){
	    		MO_Color = newProdColorVec.elementAt(k).toString();
                       
			for(int i=0; i<prodMOSizeVec.size(); i++) {
                            try {
                                psmono_production=BTrek.getMasterDB().getPreStat(mono_production);
                                String prodid_Value ="";
                                String VecProdid_QTy = MONOSel+MO_Color+prodMOSizeVec.elementAt(i).toString();
                                /* Adding Product Id condition in Query */
                                psmono_production.setString(1, MONOSel);
                                psmono_production.setString(2, MONOSel+MO_Color+prodMOSizeVec.elementAt(i).toString());
                                ResultSet rs_psmono = psmono_production.executeQuery();
                                while(rs_psmono.next()){
                                    prodid_Value = rs_psmono.getString("PRODID");
                                }rs_psmono.close();
                                if(prodid_Value.equals(VecProdid_QTy)){
                                    ProdQtyStat = ProdQtyStat + ProdIdQ;
                                    ProdIdQ = " OR (prodid = ? and "+
                                            " opcode = ?) ";
                                    VecProdQty.add(MONOSel+MO_Color+prodMOSizeVec.elementAt(i).toString());
                                }
                            } catch (SQLException ex) {
                                Logger.getLogger(MOProdReport.class.getName()).log(Level.SEVERE, null, ex);
                            }
       			}
                }
		ProdQtyStat = ProdQtyStat + GrpOrdBy;
		Vector MOProdQtyVec = new Vector();
		// Setting the value for the condition of the Production Quantity query	
		try
                {
                    psprod_last = BTrek.getMasterDB().getPreStat(prod_last);
                    psProdQty = BTrek.getDB().getPreStat(ProdQtyStat);
                    int s = 0; 
                    Vector rdfrmtxt = new Vector();
                    //need to get prodid vector qty from prev_ewl
                    for (int c = 0; c<VecProdQty.size(); c++)
                    {
                        psprod_last.setString(1,VecProdQty.elementAt(c).toString());
                        Vector lastopcode = BTrek.getMasterDB().preQueryToVector(psprod_last);
                        
                        Vector combinprodid_qty = new Vector();
                        
                        rdfrmtxt=BTrek.get_empdata().MOProdReport("D:\\SMARTMRT\\SMC_Report_Payroll\\SMC_Report_Payroll_multiple.txt", 
                                 VecProdQty.elementAt(c).toString(), lastopcode.elementAt(0).toString());
                        
                        if(rdfrmtxt.size()>0)
                        {
                            for(int ii=0; ii<rdfrmtxt.size();ii++)
                            {
                                Vector CurRow = (Vector)rdfrmtxt.elementAt(ii);
                                combinprodid_qty.add(CurRow.elementAt(0).toString()); //prodid
                                combinprodid_qty.add(CurRow.elementAt(1).toString()); //pcsCnt
                                MOProdQtyVec.add(combinprodid_qty);
                            }
                        }
                    }
                    System.out.print(" ");
	        } 
                catch (SQLException sqle) 
                {
                    try
                    {
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    }
                    catch (Exception ex)
                    {
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                } 
                catch (Exception ex2)
                {
                  System.err.print("MOProdReport: createMOProdSizeTable() - "+
                                          "Production Quantity Query.\n"+ex2);
                }
        // Product Quantity Sizes Column Vector 
        Vector MOSizeColVec = new Vector();
        MOSizeColVec.clear();
        printMOSizeColVec.clear();
        for(int c=0; c < prodMOSizeVec.size(); c++){
       		MOSizeColVec.add(prodMOSizeVec.elementAt(c));
        	printMOSizeColVec.add(prodMOSizeVec.elementAt(c));
        }
        MOSizeColVec.add(BTrek.getRBString("MOTotalColor"));
       	// Order Quantity Value
       	MOSizeProdQttyVec.clear();
       	// store the Product Quantity into a vector
       	String newMO_Color = "";
       	for(int j=0; j < newProdColorVec.size();j++)
        {
       		newMO_Color = newProdColorVec.elementAt(j).toString();
       		Vector newProdRow = new Vector();
       		int prodTotalcolor = 0;
       		
       		for(int k=0; k < prodMOSizeVec.size();k++)
                {
                   String curProdID = MONOSel+newMO_Color+prodMOSizeVec.elementAt(k).toString();
                   boolean ProdQtyexist = false;

                for(int c=0; c < MOProdQtyVec.size(); c++)
                {
                   String ProdProdID = ((Vector)MOProdQtyVec.elementAt(c)).elementAt(0).toString();
                   int ProdQty;
                   // check for match prodid
                   if(curProdID.equals(ProdProdID)){
                           ProdQtyexist = true;
                           newProdRow.add(((Vector)MOProdQtyVec.elementAt(c)).elementAt(1));

                    ProdQty =  Integer.parseInt(((Vector)MOProdQtyVec.elementAt(c)).elementAt(1).toString());
                    prodTotalcolor = prodTotalcolor + ProdQty;
                   }
                }
               // if there is no match
                   if(!ProdQtyexist){
                          newProdRow.add("0");
                          prodTotalcolor = prodTotalcolor + 0;
                  }
        	}
       		newProdRow.add(new Integer(prodTotalcolor));
       		MOSizeProdQttyVec.add(newProdRow);

       	}
        // Get the Product Quantity total sizes and store into a vetor
       
        int overallTotalsize = 0;
        Vector overallsizevec = new Vector();
        String newMO_Size = "";
        
        for(int j=0; j < prodMOSizeVec.size();j++){	
        	newMO_Size = prodMOSizeVec.elementAt(j).toString();
        	int prod_Totalsize = 0;
        	for(int k=0; k < newProdColorVec.size(); k++){
                    String newProdID = MONOSel+newProdColorVec.elementAt(k).toString()+newMO_Size;
                    boolean TotalQty_Exist = false;
        		for(int c=0; c < MOProdQtyVec.size(); c++){	
        			int colProdQty;       	
        			String Prod_ProdID = ((Vector)MOProdQtyVec.elementAt(c)).elementAt(0).toString();
        			// check for match color & sizes
        			if(newProdID.equals(Prod_ProdID)){
        				TotalQty_Exist = true;
        				colProdQty = Integer.parseInt(((Vector)MOProdQtyVec.elementAt(c)).elementAt(1).toString());
        				prod_Totalsize = prod_Totalsize + colProdQty;
        			}
        		}
                    if(!TotalQty_Exist){
                                  prod_Totalsize = prod_Totalsize + 0;
                          }
        	}
                // class Integer
        	overallsizevec.add(new Integer(prod_Totalsize));
        	overallTotalsize = prod_Totalsize + overallTotalsize;
       }
       ProdTotalSize = overallTotalsize;
       overallsizevec.add(new Integer(overallTotalsize));
       MOSizeProdQttyVec.add(overallsizevec);

       //check if need to increase or decrease the current data column in the color Qtty entry table
       //depending on the changing name columns

        if(((Vector)MOSizeProdQttyVec.elementAt(0)).size() < MOSizeColVec.size()){
            //if data column is smaller, increase the data column
            int numColIncrease = MOSizeColVec.size() -
                                 ((Vector)MOSizeProdQttyVec.elementAt(0)).size();
            Vector rowVec = null;
            //increase column for all row
            for(int i = 0; i < MOSizeProdQttyVec.size(); i++){
                rowVec = (Vector)MOSizeProdQttyVec.elementAt(i);
                for(int j = 0; j < numColIncrease; j++){
                    rowVec.add(rowVec.size()-1,""); //add before the total column
                }
            }
        }
        else if(((Vector)MOSizeProdQttyVec.elementAt(0)).size() > MOSizeColVec.size()){
            //if data column is bigger, decrease the data column
            int numColDecrease = ((Vector)MOSizeProdQttyVec.elementAt(0)).size() -
                                 MOSizeColVec.size();
            Vector rowVec = null;
            //decrease column for all rows
            for(int i = 0; i < MOSizeProdQttyVec.size(); i++){
                rowVec = (Vector)MOSizeProdQttyVec.elementAt(i);
                for(int j = 0; j < numColDecrease; j++){
                    rowVec.removeElementAt(rowVec.size()-2); //remove column before total column
                }
            }
        }
        MyTableModel sizeTM = new MyTableModel(MOSizeProdQttyVec, MOSizeColVec, false);

        prodTable_size = new JTable(sizeTM)
        {
                              protected JTableHeader createDefaultTableHeader(){
                                  return new GroupableTableHeader(columnModel);
                              }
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
        
        prodTable_size.setDefaultRenderer(Object.class, new SizeTableCellRenderer());
        prodTable_size.setRowSelectionAllowed(true);
        prodTable_size.setColumnSelectionAllowed(true);
        prodTable_size.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        prodTable_size.setEnabled(false);

        TableColumnModel size_cm = prodTable_size.getColumnModel();
        ColumnGroup sizeGrp = new ColumnGroup(BTrek.getRBString("CSDBSize"));
        
        for(int i=0; i < MOSizeColVec.size()-1; i++){
            sizeGrp.add(size_cm.getColumn(i));
            TableColumn curColumn = size_cm.getColumn(i);
            curColumn.setCellRenderer(new SizeTableCellRenderer());
        }
         TableColumn column = null;
        for(int i=0; i < prodTable_size.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = prodTable_size.getColumnModel().getColumn(i);
            column.setPreferredWidth(150);
        }
        TableColumn lastColumn = size_cm.getColumn(prodTable_size.getColumnCount()-1);
        lastColumn.setCellRenderer(new SizeTableCellRenderer());

        GroupableTableHeader header = (GroupableTableHeader)prodTable_size.getTableHeader();
        header.addColumnGroup(sizeGrp);

        prodTable_size_pane.removeAll();
        prodTable_size_pane.add(prodTable_size.getTableHeader(), BorderLayout.NORTH);
        prodTable_size_pane.add(prodTable_size, BorderLayout.CENTER);
        prodTable_size_pane.updateUI();

        if(OrderTotalSize > 0)
        {
            totalPercentage = (ProdTotalSize * 100) / OrderTotalSize;
            System.out.println ("Total Percentage: "+ totalPercentage);
            TotalProdTxt.setText(String.valueOf(totalPercentage));
        }
        else
        {
            totalPercentage = 0;
            TotalProdTxt.setText("");
        }
    }
    public Vector getTableDataorder()
    {
    	Vector orderVec = new Vector();
      
        int padSizeSmall = 20;
        int padSizeBig = 12;
        int padSizeBigger = 20;
        
        int OrderlastColorColIndex = orderTable_color.getColumnCount() - 1;		
        int OrdersizeColCount = orderTable_size.getColumnCount();
        int OrderlastSizeColIndex = OrdersizeColCount - 1; 
        int OrderrowCount = orderTable_size.getRowCount() - 1;
        //combine the color and size table to show the production quantity for each combination
       
        for(int i=0; i < OrderrowCount; i++){
                Vector newRow = new Vector();
                String dataString = SMCUtility.stringPad(orderTable_color.getValueAt(i,OrderlastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

                for(int j=0; j < OrdersizeColCount; j++){
                        if(j == OrderlastSizeColIndex){
                                dataString += SMCUtility.stringPad(orderTable_size.getValueAt(i,j).toString(),
                                                                padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size					
                        }
                        else{
                                dataString += SMCUtility.stringPad(orderTable_size.getValueAt(i,j).toString(),
                                                                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                        }
                }

    	        newRow.add(dataString);
                orderVec.add(newRow);	
        }
     
        return orderVec;
	}
    
    public Vector getTableDataproduction()
    {
    	Vector orderVec = new Vector();
        int padSizeSmall = 20;
        int padSizeBig = 12;
        int padSizeBigger = 20;
       int lastColorColIndex = prodTable_color.getColumnCount() - 1;		
        int sizeColCount = prodTable_size.getColumnCount();
        int lastSizeColIndex = sizeColCount - 1; 
        int rowCount = prodTable_size.getRowCount() - 1;
       // combine the color and size table to show the production quantity for each combination
        for(int i=0; i < rowCount; i++){
                Vector newRow = new Vector();
                String dataString = SMCUtility.stringPad(prodTable_color.getValueAt(i,lastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

                for(int j=0; j < sizeColCount; j++){
                        if(j == lastSizeColIndex){
                                dataString += SMCUtility.stringPad(prodTable_size.getValueAt(i,j).toString(),
                                                                padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size					
                        }
                        else{
                                dataString += SMCUtility.stringPad(prodTable_size.getValueAt(i,j).toString(),
                                                                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                        }
                }
               
                newRow.add(dataString);
                orderVec.add(newRow);			
        }
               
        return orderVec;
	}
    
     public Vector getTableDataBal()
    {
    	Vector orderVec = new Vector();
      
        int padSizeSmall = 20;
        int padSizeBig = 12;
        int padSizeBigger = 20;
        
        int BallastColorColIndex = balTable_color.getColumnCount() - 1;		
        int BalsizeColCount = balTable_size.getColumnCount();
        int BallastSizeColIndex = BalsizeColCount - 1; 
        int BalrowCount = balTable_size.getRowCount() - 1;
              
        //combine the color and size table to show the production quantity for each combination
        for(int i=0; i < BalrowCount; i++){
                Vector newRow = new Vector();
                String dataString = SMCUtility.stringPad(balTable_color.getValueAt(i,BallastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

                for(int j=0; j < BalsizeColCount; j++){
                        if(j == BallastSizeColIndex){
                                dataString += SMCUtility.stringPad(balTable_size.getValueAt(i,j).toString(),
                                                                padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size					
                        }
                        else{
                                dataString += SMCUtility.stringPad(balTable_size.getValueAt(i,j).toString(),
                                                                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                        }
                }
//                   toppings[i]=dataString;
                newRow.add(dataString);
                orderVec.add(newRow);			
        }
        
        
        return orderVec;
	}
    //added for print

    public Vector getTableData()
    {
    	Vector orderVec = new Vector();
      
        int padSizeSmall = 20;
        int padSizeBig = 12;
        int padSizeBigger = 20;
        
        int OrderlastColorColIndex = orderTable_color.getColumnCount() - 1;		
        int OrdersizeColCount = orderTable_size.getColumnCount();
        int OrderlastSizeColIndex = OrdersizeColCount - 1; 
        int OrderrowCount = orderTable_size.getRowCount() - 1;
        //combine the color and size table to show the production quantity for each combination
       
        for(int i=0; i < OrderrowCount; i++){
                Vector newRow = new Vector();
                String dataString = SMCUtility.stringPad(orderTable_color.getValueAt(i,OrderlastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

                for(int j=0; j < OrdersizeColCount; j++){
                        if(j == OrderlastSizeColIndex){
                                dataString += SMCUtility.stringPad(orderTable_size.getValueAt(i,j).toString(),
                                                                padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size					
                        }
                        else{
                                dataString += SMCUtility.stringPad(orderTable_size.getValueAt(i,j).toString(),
                                                                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                        }
                }

    	        newRow.add(dataString);
                orderVec.add(newRow);	
        }
        
        
       
       int lastColorColIndex = prodTable_color.getColumnCount() - 1;		
        int sizeColCount = prodTable_size.getColumnCount();
        int lastSizeColIndex = sizeColCount - 1; 
        int rowCount = prodTable_size.getRowCount() - 1;
       // combine the color and size table to show the production quantity for each combination
        for(int i=0; i < rowCount; i++){
                Vector newRow = new Vector();
                String dataString = SMCUtility.stringPad(prodTable_color.getValueAt(i,lastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

                for(int j=0; j < sizeColCount; j++){
                        if(j == lastSizeColIndex){
                                dataString += SMCUtility.stringPad(prodTable_size.getValueAt(i,j).toString(),
                                                                padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size					
                        }
                        else{
                                dataString += SMCUtility.stringPad(prodTable_size.getValueAt(i,j).toString(),
                                                                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                        }
                }
               
                newRow.add(dataString);
                orderVec.add(newRow);			
        }
       
        
        
        int BallastColorColIndex = balTable_color.getColumnCount() - 1;		
        int BalsizeColCount = balTable_size.getColumnCount();
        int BallastSizeColIndex = BalsizeColCount - 1; 
        int BalrowCount = balTable_size.getRowCount() - 1;
        
      
        //combine the color and size table to show the production quantity for each combination
        for(int i=0; i < BalrowCount; i++){
                Vector newRow = new Vector();
                String dataString = SMCUtility.stringPad(balTable_color.getValueAt(i,BallastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

                for(int j=0; j < BalsizeColCount; j++){
                        if(j == BallastSizeColIndex){
                                dataString += SMCUtility.stringPad(balTable_size.getValueAt(i,j).toString(),
                                                                padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size					
                        }
                        else{
                                dataString += SMCUtility.stringPad(balTable_size.getValueAt(i,j).toString(),
                                                                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                        }
                }
//                   toppings[i]=dataString;
                newRow.add(dataString);
                orderVec.add(newRow);			
        }
        
        
        return orderVec;
	}
    public Vector getTableData1()
    {
    	Vector orderVec = new Vector();
        Vector splitVec = new Vector();
        int padSizeSmall = 20;
        int padSizeBig = 12;
        int padSizeBigger = 20;
        
        int OrderlastColorColIndex = orderTable_color.getColumnCount() - 1;		
        int OrdersizeColCount = orderTable_size.getColumnCount();
        int OrderlastSizeColIndex = OrdersizeColCount - 1; 
        int OrderrowCount = orderTable_size.getRowCount() - 1;
        //combine the color and size table to show the production quantity for each combination
        int printsizeColCount = printMOSizeColVec.size();
//        order table tile
        String orderTable_sizeTitle=BTrek.getRBString("MOOrderQty");        
        int orderrowCount = orderTable_size.getRowCount() - 1;
        int orderlastColorColIndex = orderTable_color.getColumnCount() - 1;	
        String ordertableHeader1 = SMCUtility.stringPad("",padSizeBig, SMCUtility.CENTER) +							
                                                SMCUtility.stringPad(BTrek.getRBString("CSDBSize"), 
                                                (padSizeSmall * (printsizeColCount+1)), SMCUtility.RIGHT);							 

        String ordertableHeader2 = SMCUtility.stringPad(BTrek.getRBString("CSDBColor"),padSizeBig, SMCUtility.CENTER);

        String ordertableSummary = SMCUtility.stringPad(orderTable_color.getValueAt(orderrowCount,orderlastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

        for(int i=0; i < printsizeColCount; i++){
                ordertableHeader2 += SMCUtility.stringPad(printMOSizeColVec.elementAt(i).toString(), 
                                                padSizeSmall, SMCUtility.RIGHT);
                ordertableSummary += SMCUtility.stringPad(orderTable_size.getValueAt(orderrowCount,i).toString(),
                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size				
        }
        
        ordertableHeader2 += SMCUtility.stringPad(BTrek.getRBString("MOTotalColor"), 
                                        padSizeBigger, SMCUtility.RIGHT);

        ordertableSummary += SMCUtility.stringPad(orderTable_size.getValueAt(orderrowCount,(printsizeColCount)).toString(),
                                        padSizeBigger, SMCUtility.RIGHT);
        
        String[] toppings = new String[20];
       // Vector getspeVec = new Vector();
        for(int i=0; i < OrderrowCount; i++){
                Vector newRow = new Vector();
                String dataString = SMCUtility.stringPad(orderTable_color.getValueAt(i,OrderlastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

                for(int j=0; j < OrdersizeColCount; j++){
                        if(j == OrderlastSizeColIndex){
                                dataString += SMCUtility.stringPad(orderTable_size.getValueAt(i,j).toString(),
                                                                padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size					
                        }
                        else{
                                dataString += SMCUtility.stringPad(orderTable_size.getValueAt(i,j).toString(),
                                                                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                        }
                }
//                newRow.add(orderTable_sizeTitle);
//                newRow.add(ordertableHeader1);
//                newRow.add(ordertableHeader2);
//    	        newRow.add(dataString);
               // getspeVec.add(newRow);
                toppings[i]=dataString;
//                newRow.add(ordertableSummary);
               // orderVec.add(newRow);	
        }
        splitVec.add(orderTable_sizeTitle);
        splitVec.add(ordertableHeader1);
        splitVec.add(ordertableHeader2);
        for(int v=0;v<OrderrowCount;v++)
            splitVec.add(toppings[v]);
        splitVec.add(ordertableSummary);
        orderVec.add(splitVec);	
        
        
        //production table title
	String prodTableTitle = BTrek.getRBString("MPRProDDetailsTitle");
    //	int sizeColCount = printMOSizeColVec.size();
        int printrowCount = prodTable_size.getRowCount() - 1;
        int printlastColorColIndex = prodTable_color.getColumnCount() - 1;		

        String tableHeader1 = SMCUtility.stringPad("",padSizeBig, SMCUtility.CENTER) +							
                                                SMCUtility.stringPad(BTrek.getRBString("CSDBSize"), 
                                                (padSizeSmall * (printsizeColCount+1)), SMCUtility.RIGHT);							 

        String tableHeader2 = SMCUtility.stringPad(BTrek.getRBString("CSDBColor"),padSizeBig, SMCUtility.CENTER);

        String tableSummary = SMCUtility.stringPad(prodTable_color.getValueAt(printrowCount,printlastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color
       // Vector createVec = new Vector();
        for(int i=0; i < printsizeColCount; i++){
               
                tableHeader2 += SMCUtility.stringPad(printMOSizeColVec.elementAt(i).toString(), 
                                                padSizeSmall, SMCUtility.RIGHT);
                tableSummary += SMCUtility.stringPad(prodTable_size.getValueAt(printrowCount,i).toString(),
                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size				
        }
        
        tableHeader2 += SMCUtility.stringPad(BTrek.getRBString("MOTotalColor"), 
                                        padSizeBigger, SMCUtility.RIGHT);

        tableSummary += SMCUtility.stringPad(prodTable_size.getValueAt(printrowCount,(printsizeColCount)).toString(),
                                        padSizeBigger, SMCUtility.RIGHT);
        
        toppings = new String[20];
        splitVec = new Vector();
       int lastColorColIndex = prodTable_color.getColumnCount() - 1;		
        int sizeColCount = prodTable_size.getColumnCount();
        int lastSizeColIndex = sizeColCount - 1; 
        int rowCount = prodTable_size.getRowCount() - 1;
       // combine the color and size table to show the production quantity for each combination
        for(int i=0; i < rowCount; i++){
                Vector newRow = new Vector();
                String dataString = SMCUtility.stringPad(prodTable_color.getValueAt(i,lastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

                for(int j=0; j < sizeColCount; j++){
                        if(j == lastSizeColIndex){
                                dataString += SMCUtility.stringPad(prodTable_size.getValueAt(i,j).toString(),
                                                                padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size					
                        }
                        else{
                                dataString += SMCUtility.stringPad(prodTable_size.getValueAt(i,j).toString(),
                                                                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                        }
                }
                toppings[i]=dataString;
//                newRow.add(dataString);
//                orderVec.add(newRow);			
        }
        splitVec.add(prodTableTitle);
        splitVec.add(tableHeader1);
        splitVec.add(tableHeader2);
        for(int v=0;v<rowCount;v++)
            splitVec.add(toppings[v]);
        splitVec.add(tableSummary);
        orderVec.add(splitVec);
        
         //balance qty
        String balTable_sizeTitle=BTrek.getRBString("MOBalQty");      
        int printBalrowCount = balTable_size.getRowCount() - 1;
        int printBallastColorColIndex = balTable_color.getColumnCount() - 1;	
        String BaltableHeader1 = SMCUtility.stringPad("",padSizeBig, SMCUtility.CENTER) +							
                                                SMCUtility.stringPad(BTrek.getRBString("CSDBSize"), 
                                                (padSizeSmall * (sizeColCount+1)), SMCUtility.RIGHT);							 

        String BaltableHeader2 = SMCUtility.stringPad(BTrek.getRBString("CSDBColor"),padSizeBig, SMCUtility.CENTER);

        String BaltableSummary = SMCUtility.stringPad(balTable_color.getValueAt(printBalrowCount,printBallastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color
        
        for(int i=0; i < printsizeColCount; i++){
                BaltableHeader2 += SMCUtility.stringPad(printMOSizeColVec.elementAt(i).toString(), 
                                                padSizeSmall, SMCUtility.RIGHT);
                BaltableSummary += SMCUtility.stringPad(balTable_size.getValueAt(printBalrowCount,i).toString(),
                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size				
        }
        
        BaltableHeader2 += SMCUtility.stringPad(BTrek.getRBString("MOTotalColor"), 
                                        padSizeBigger, SMCUtility.RIGHT);

        BaltableSummary += SMCUtility.stringPad(balTable_size.getValueAt(printBalrowCount,(printsizeColCount)).toString(),
                                        padSizeBigger, SMCUtility.RIGHT);
    	
        int BallastColorColIndex = balTable_color.getColumnCount() - 1;		
        int BalsizeColCount = balTable_size.getColumnCount();
        int BallastSizeColIndex = BalsizeColCount - 1; 
        int BalrowCount = balTable_size.getRowCount() - 1;
        
        toppings = new String[20];
        splitVec = new Vector();
        //combine the color and size table to show the production quantity for each combination
        for(int i=0; i < BalrowCount; i++){
                Vector newRow = new Vector();
                String dataString = SMCUtility.stringPad(balTable_color.getValueAt(i,BallastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

                for(int j=0; j < BalsizeColCount; j++){
                        if(j == BallastSizeColIndex){
                                dataString += SMCUtility.stringPad(balTable_size.getValueAt(i,j).toString(),
                                                                padSizeBigger, SMCUtility.RIGHT); //add quantitiy for different size					
                        }
                        else{
                                dataString += SMCUtility.stringPad(balTable_size.getValueAt(i,j).toString(),
                                                                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size
                        }
                }
                   toppings[i]=dataString;
//                newRow.add(dataString);
//                orderVec.add(newRow);			
        }
        splitVec.add(balTable_sizeTitle);
        splitVec.add(BaltableHeader1);
        splitVec.add(BaltableHeader2);
        for(int v=0;v<BalrowCount;v++)
            splitVec.add(toppings[v]);
        splitVec.add(BaltableSummary);
        orderVec.add(splitVec);
        
        return orderVec;
	}
    private String Opcode(String MONo){
        Vector resultVec=new Vector();
        String Design="";
        try{
            String seldesign = "SELECT DISTINCT MQ.ARTICLEID FROM MO M,MOQUANTITY MQ,BKPRODUCTION BK WHERE M.MONo=? " +
                    "AND MQ.MONO=BK.MONO AND M.MONO=BK.MONO AND BK.MONO=MQ.MONO AND MQ.ARTICLEID=BK.DESIGNNO";
            PreparedStatement psseldesign;
            psseldesign = BTrek.getMasterDB().getPreStat(seldesign);
            //refresh design CB
            psseldesign.setString(1, MONo);
            resultVec = BTrek.getMasterDB().preQueryToVector(psseldesign);
            for(int i=0; i<resultVec.size();i++){
                if(i==0)
                    Design += resultVec.elementAt(i).toString();
                else if(i==resultVec.size()-1)
                    Design += ","+resultVec.elementAt(i).toString();
                else
                    Design +=resultVec.elementAt(i).toString()+ ",";
            }
            //colorCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
        return Design;
    }
	public Vector MOProdRptInfo(){
    	Vector moInfoVec = new Vector();

    	//collect all the required information about MO and put into vector
    	
	String MONo = BTrek.getRBString("MONo")+": "+MONoTxt.getText()+"   "+
					  BTrek.getRBString("Date")+": "+MODateDC.getDateString();
    	   	    	
    	//DesignCode / Desc
        
    	String design = BTrek.getRBString("MODesignCode")+//"/"+BTrek.getRBString("DDBDesc")+
    					": "+Opcode(MONoTxt.getText());//+" / "+DesignDescTxt.getText();
    	
    	//Opcode / Desc
    	String Opcode = BTrek.getRBString("TCODBOpCode")+"/"+BTrek.getRBString("DDBDesc")+
    					": "+OpCodeTxt.getText()+" / "+OpDescTxt.getText();
        
        //Production 
        String MOProdComp = BTrek.getRBString("MPRProdComp%")+": "+TotalProdTxt.getText() + BTrek.getRBString("MPRPercent");
    	
        int padSizeSmall = 20;
        int padSizeBig = 12;
        int padSizeBigger = 20;
        int sizeColCount = printMOSizeColVec.size();
//        order table tile
        String orderTable_sizeTitle=BTrek.getRBString("MOOrderQty");        
        int orderrowCount = orderTable_size.getRowCount() - 1;
        int orderlastColorColIndex = orderTable_color.getColumnCount() - 1;	
        String ordertableHeader1 = SMCUtility.stringPad("",padSizeBig, SMCUtility.CENTER) +							
                                                SMCUtility.stringPad(BTrek.getRBString("CSDBSize"), 
                                                (padSizeSmall * (sizeColCount+1)), SMCUtility.RIGHT);							 

        String ordertableHeader2 = SMCUtility.stringPad(BTrek.getRBString("CSDBColor"),padSizeBig, SMCUtility.CENTER);

        String ordertableSummary = SMCUtility.stringPad(orderTable_color.getValueAt(orderrowCount,orderlastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

        for(int i=0; i < sizeColCount; i++){
                ordertableHeader2 += SMCUtility.stringPad(printMOSizeColVec.elementAt(i).toString(), 
                                                padSizeSmall, SMCUtility.RIGHT);
                ordertableSummary += SMCUtility.stringPad(orderTable_size.getValueAt(orderrowCount,i).toString(),
                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size				
        }
        
        ordertableHeader2 += SMCUtility.stringPad(BTrek.getRBString("MOTotalColor"), 
                                        padSizeBigger, SMCUtility.RIGHT);

        ordertableSummary += SMCUtility.stringPad(orderTable_size.getValueAt(orderrowCount,(sizeColCount)).toString(),
                                        padSizeBigger, SMCUtility.RIGHT);
        
    	//production table title
	String prodTableTitle = BTrek.getRBString("MPRProDDetailsTitle");
    //	int sizeColCount = printMOSizeColVec.size();
        int rowCount = prodTable_size.getRowCount() - 1;
        int lastColorColIndex = prodTable_color.getColumnCount() - 1;		

        String tableHeader1 = SMCUtility.stringPad("",padSizeBig, SMCUtility.CENTER) +							
                                                SMCUtility.stringPad(BTrek.getRBString("CSDBSize"), 
                                                (padSizeSmall * (sizeColCount+1)), SMCUtility.RIGHT);							 

        String tableHeader2 = SMCUtility.stringPad(BTrek.getRBString("CSDBColor"),padSizeBig, SMCUtility.CENTER);

        String tableSummary = SMCUtility.stringPad(prodTable_color.getValueAt(rowCount,lastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color
       // Vector createVec = new Vector();
        for(int i=0; i < sizeColCount; i++){
               
                tableHeader2 += SMCUtility.stringPad(printMOSizeColVec.elementAt(i).toString(), 
                                                padSizeSmall, SMCUtility.RIGHT);
                tableSummary += SMCUtility.stringPad(prodTable_size.getValueAt(rowCount,i).toString(),
                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size				
        }
        
        tableHeader2 += SMCUtility.stringPad(BTrek.getRBString("MOTotalColor"), 
                                        padSizeBigger, SMCUtility.RIGHT);

        tableSummary += SMCUtility.stringPad(prodTable_size.getValueAt(rowCount,(sizeColCount)).toString(),
                                        padSizeBigger, SMCUtility.RIGHT);
        
        //balance qty
        String balTable_sizeTitle=BTrek.getRBString("MOBalQty");      
        int BalrowCount = balTable_size.getRowCount() - 1;
        int BallastColorColIndex = balTable_color.getColumnCount() - 1;	
        String BaltableHeader1 = SMCUtility.stringPad("",padSizeBig, SMCUtility.CENTER) +							
                                                SMCUtility.stringPad(BTrek.getRBString("CSDBSize"), 
                                                (padSizeSmall * (sizeColCount+1)), SMCUtility.RIGHT);							 

        String BaltableHeader2 = SMCUtility.stringPad(BTrek.getRBString("CSDBColor"),padSizeBig, SMCUtility.CENTER);

        String BaltableSummary = SMCUtility.stringPad(balTable_color.getValueAt(BalrowCount,BallastColorColIndex).toString(), 
                                                        padSizeBig, SMCUtility.CENTER); //add color

        for(int i=0; i < sizeColCount; i++){
                BaltableHeader2 += SMCUtility.stringPad(printMOSizeColVec.elementAt(i).toString(), 
                                                padSizeSmall, SMCUtility.RIGHT);
                BaltableSummary += SMCUtility.stringPad(balTable_size.getValueAt(BalrowCount,i).toString(),
                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size				
        }
        
        BaltableHeader2 += SMCUtility.stringPad(BTrek.getRBString("MOTotalColor"), 
                                        padSizeBigger, SMCUtility.RIGHT);

        BaltableSummary += SMCUtility.stringPad(balTable_size.getValueAt(BalrowCount,(sizeColCount)).toString(),
                                        padSizeBigger, SMCUtility.RIGHT);
    	  	
    	moInfoVec.add(MONo);
    	moInfoVec.add(design);
    	moInfoVec.add(Opcode);
        moInfoVec.add(MOProdComp);//orderTable_size;balTable_size
        
        moInfoVec.add(orderTable_sizeTitle);
    	moInfoVec.add(ordertableHeader1);
    	moInfoVec.add(ordertableHeader2);
    	moInfoVec.add(ordertableSummary);
////            	
    	moInfoVec.add(prodTableTitle);
    	moInfoVec.add(tableHeader1);
    	moInfoVec.add(tableHeader2);
    	moInfoVec.add(tableSummary);
//        
        moInfoVec.add(balTable_sizeTitle);
    	moInfoVec.add(BaltableHeader1);
    	moInfoVec.add(BaltableHeader2);
    	moInfoVec.add(BaltableSummary);
    	
    	return moInfoVec;
    }
        public Vector MOProdRptInfo1(){
    	Vector moInfoVec = new Vector();

    	//collect all the required information about MO and put into vector
    	
	String MONo = BTrek.getRBString("MONo")+": "+MONoTxt.getText()+"   "+
					  BTrek.getRBString("Date")+": "+MODateDC.getDateString();
    	   	    	
    	//DesignCode / Desc
    	String design = BTrek.getRBString("MODesignCode")+"/"+BTrek.getRBString("DDBDesc")+
    					": "+DesignCodeTxt.getText()+" / "+DesignDescTxt.getText();
    	
    	//Opcode / Desc
    	String Opcode = BTrek.getRBString("TCODBOpCode")+"/"+BTrek.getRBString("DDBDesc")+
    					": "+OpCodeTxt.getText()+" / "+OpDescTxt.getText();
        
        //Production 
        String MOProdComp = BTrek.getRBString("MPRProdComp%")+": "+TotalProdTxt.getText() + BTrek.getRBString("MPRPercent");
    	
        moInfoVec.add(MONo);
    	moInfoVec.add(design);
    	moInfoVec.add(Opcode);
        moInfoVec.add(MOProdComp);//orderTable_size;balTable_size
        
        int padSizeSmall = 9;
        int padSizeBig = 12;
        int padSizeBigger = 20;
        int sizeColCount = printMOSizeColVec.size();
       
    	//production table title
	String prodTableTitle = BTrek.getRBString("MPRProDDetailsTitle");
        moInfoVec.add(prodTableTitle);
        
        int rowCount = prodTable_size.getRowCount() - 1;
        int lastColorColIndex = prodTable_color.getColumnCount() - 1;		

//        String tableHeader1 = SMCUtility.stringPad("",padSizeBig, SMCUtility.CENTER) +							
//                                                SMCUtility.stringPad(BTrek.getRBString("CSDBSize"), 
//                                                (padSizeSmall * (sizeColCount+1)), SMCUtility.RIGHT);							 
//
//        String tableHeader2 = SMCUtility.stringPad(BTrek.getRBString("CSDBColor"),padSizeBig, SMCUtility.CENTER);
//
//        String tableSummary = SMCUtility.stringPad(prodTable_color.getValueAt(rowCount,lastColorColIndex).toString(), 
//                                                        padSizeBig, SMCUtility.CENTER); //add color
      
        for(int i=0; i < sizeColCount; i++){
            Vector createVec = new Vector();
            createVec.add(printMOSizeColVec.elementAt(i).toString());
            createVec.add(prodTable_size.getValueAt(rowCount,i).toString());
//                tableHeader2 += SMCUtility.stringPad(printMOSizeColVec.elementAt(i).toString(), 
//                                                padSizeSmall, SMCUtility.RIGHT);
//                tableSummary += SMCUtility.stringPad(prodTable_size.getValueAt(rowCount,i).toString(),
//                padSizeSmall, SMCUtility.RIGHT); //add quantitiy for different size				
        }
        
//        tableHeader2 += SMCUtility.stringPad(BTrek.getRBString("MOTotalColor"), 
//                                        padSizeBigger, SMCUtility.RIGHT);
//
//        tableSummary += SMCUtility.stringPad(prodTable_size.getValueAt(rowCount,(sizeColCount)).toString(),
//                                        padSizeBigger, SMCUtility.RIGHT);
        
    	
//    	moInfoVec.add(tableHeader1);
//    	moInfoVec.add(tableHeader2);
//    	moInfoVec.add(tableSummary);
    	
    	return moInfoVec;
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) 
    {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
            closeFrame();
        }
        else if(source == PrevDateCB){
            MORadioButton1.setSelected(true);
            retrieveMO();
        }
        else if(source == refreshMOButton){
            retrieveMO();
        }
        else if(source == MONOCB){
	    viewReport();
        }
        else if(source == changeOpCodeButton)
        {
            prodStartDateDC.clearSelection();
            prodEndDateDC.clearSelection();

            if(changeOpCodeFrame == null){
                    changeOpCodeFrame = new OpCodeSelect();
            }
            //pass input parameters
            changeOpCodeFrame.inputParameters(MONoTxt.getText(), 
            DesignCodeTxt.getText(), DesignDescTxt.getText());
            //display opcode selection
            changeOpCodeFrame.showFrame();
        }
        else if(source == printButton)
        {
//            print1(MOProdReportPanel);
           // print();
            PrintSMRT.printMOProdReportPage();
        }
    }
  private static void print1(Component comp) {
    // Create a `BufferedImage` and create the its `Graphics`
    BufferedImage image = GraphicsEnvironment.getLocalGraphicsEnvironment()
            .getDefaultScreenDevice().getDefaultConfiguration()
            .createCompatibleImage(comp.getWidth(), comp.getHeight());
    Graphics graphics = image.createGraphics();
    // Print to BufferedImage
    comp.paint(graphics);
    graphics.dispose();
    // Output the `BufferedImage` via `ImageIO`
    
}
  
  private void print(){

        PrinterJob printjob = PrinterJob.getPrinterJob();
        //printjob.setJobName(" personal card ");

        printjob.setPrintable (new Printable() {      
             public int print(Graphics gp, PageFormat pf, int pageNum){                  
                 
                     pf.setOrientation(PageFormat.LANDSCAPE);

                     if (pageNum > 0){
                        return Printable.NO_SUCH_PAGE;
                     }
                      Component comp = framePane;
                      
                 //   RepaintManager mgr=RepaintManager.currentManager(comp);

////                     BufferedImage image = GraphicsEnvironment.getLocalGraphicsEnvironment()
////                            .getDefaultScreenDevice().getDefaultConfiguration()
////                            .createCompatibleImage(comp.getWidth(), comp.getHeight());
////                    gp = image.createGraphics();
                    // Print to BufferedImage
                    //comp.paint(graphics);
                     Graphics2D g2 = (Graphics2D) gp;
                     g2.translate(pf.getImageableX(), pf.getImageableY());
                  //   mgr.setDoubleBufferingEnabled(false);    
                    // g2.translate( 0f, 0f );
                    
                    
                    // Component comp = new Component();
                     comp.paintAll(g2);
                      // comp.paint(g2);
                  //     mgr.setDoubleBufferingEnabled(true); 
                     
                
                 return Printable.PAGE_EXISTS;
             }
        });

        if (printjob.printDialog() == false)
           return;

        try {
           printjob.print();
        }catch (PrinterException ex) {
           System.out.println("NO PAGE FOUND."+ex);
           }
        }
    public void viewReport(){
    	MONoTxt.requestFocus();
        
//        prodStartDateDC.clearSelection(); //Fiza 181225 Commented
//        prodEndDateDC.clearSelection();
        
    	try
        {
            Object MONOSelObj = MONOCB.getSelectedItem();

            if(MONOSelObj == null)
            {
                setMOMatDataToDefault();
                setMOSizeDataToDefault();
                setprodMOMatDataToDefault();
                setMOProdSizeDataToDefault();
                clearMOInfo();

                createDefMOOrdColorTable();
                createDefMOSizeTable();  
                createDefMOProdColorTable();
                createDefMOProdSizeTable();
                createDefMOBalColorTable();
                createDefMOBalSizeTable();  
            }
            else
            {
                //MONOSel = MONOCB.getSelectedItem().toString(); //Fiza 181225 commented
                MONOSel = MONOSelObj.toString();
                DebugLog("MOProdReport.viewReport() - START\n");
                retrieveMOInfo();
                DebugLog("MOProdReport.viewReport() - retrieveMOInfo DONE\n"); 
                resolveProductionDateRange();
                DebugLog("resolveProductionDateRange DONE\n");
                createMOOrdColorTable();
                DebugLog("MOProdReport.java(After Confirm), Report 3\n");
                createMOSizeTable();
                DebugLog("MOProdReport.java(After Confirm), Report 4\n");
                createMOProdColorTable();
                DebugLog("MOProdReport.java(After Confirm), Report 5\n");
                createMOProdSizeTable();
                DebugLog("MOProdReport.java(After Confirm), Report 6\n");
                
                createMOBalColorTable();
                DebugLog("MOProdReport.java(After Confirm), Report 7\n");
                createMOBalSizeTable();
                DebugLog("MOProdReport.java(After Confirm), Report 8\n");
                
//                Vector rdfrmtxt = new Vector(); //Fiza 181225 commented
//
//                rdfrmtxt=BTrek.get_empdata().GetProductionDateByMono("D:\\SMARTMRT\\SMC_Report_Payroll\\SMC_Report_Payroll_multiple.txt", MONOSel,OpCodeTxt.getText());
                
//                java.util.Date prodStartDate = null; 
//                java.util.Date prodEndDate=null;
//                
//                Object objProdStartDt=null; 
//                Object objProdEndDt=null;
//
//                SimpleDateFormat dateFormat= new SimpleDateFormat("yyyy-MM-dd");
//                String minDtInString,maxDtInString ;
//
//                minDtInString=maxDtInString="";

//                if(rdfrmtxt != null && rdfrmtxt.size() > 0) //Fiza 181225 commented
//                {
//                    objProdStartDt = Collections.min(rdfrmtxt); //get minimum work time
//                    objProdEndDt = Collections.max(rdfrmtxt); //get maximum work time
//
//                    minDtInString = objProdStartDt.toString();
//                    maxDtInString = objProdEndDt.toString();
//                }

//                try
//                {
//                     if(!minDtInString.equals(""))
//                     {
//                          prodStartDate=dateFormat.parse(minDtInString);
//                          prodStartDateDC.setDate(prodStartDate);
//                     }
//
//                     if(!maxDtInString.equals(""))
//                     {
//                          prodEndDate=dateFormat.parse(maxDtInString);
//                          prodEndDateDC.setDate(prodEndDate);
//                     }
//                }
//                catch(Exception ex)
//                {
//                    ex.printStackTrace();
//                }    //Fiza 181225 commented
                // Timestamp prodStartDtTS = (Timestamp)(prodStartDate);
                 //Timestamp prodEndDtTS = (Timestamp)(prodEndDate);
                 
                // prodStartDateDC.setDate(prodStartDate);
                // prodEndDateDC.setDate(prodEndDate);
            }
    	} 
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null,"MOProdReport: MONOCB\n"+ ex, BTrek.getRBString("Message"), 1);
        }
    }
    //Fiza 181225 add date range - START
    private void resolveProductionDateRange() {

    prodStartDateDC.clearSelection();
    prodEndDateDC.clearSelection();

    try {
        Vector rdfrmtxt = BTrek.get_empdata()
            .GetProductionDateByMono(
                "D:\\SMARTMRT\\SMC_Report_Payroll\\SMC_Report_Payroll_multiple.txt",
                MONOSel,
                OpCodeTxt.getText()
            );

        if (rdfrmtxt == null || rdfrmtxt.isEmpty()) {
            DebugLog("No production dates found for MO=" + MONOSel +
                     " OPCODE=" + OpCodeTxt.getText() + "\n");
            return;
        }

        Object minObj = Collections.min(rdfrmtxt);
        Object maxObj = Collections.max(rdfrmtxt);

        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
        DebugLog("RAW DATE VALUE=" + minObj.toString() + "\n");
        java.util.Date startDate = df.parse(minObj.toString());
        java.util.Date endDate   = df.parse(maxObj.toString());

        prodStartDateDC.setDate(startDate);
        prodEndDateDC.setDate(endDate);

        DebugLog("Production Date Range: " + startDate + " ¡ú " + endDate + "\n");

        } catch (Exception ex) {
            DebugLog("resolveProductionDateRange ERROR: " + ex + "\n");
            ex.printStackTrace();
        }
    }
    //Fiza 181225 add date range - END
    
    public void closeFrame(){
        BTrek.removeContent(MOProdPanel);
    }
	
    private void clearMOInfo()
    {
        MONoTxt.setText("");
        MODateDC.clearSelection();
        DesignCodeTxt.setText("");
        DesignDescTxt.setText("");
        OpCodeTxt.setText("");
        OpDescTxt.setText("");
    }
   
   //Fiza 171225 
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
    
   private void retrieveMOInfo()
   {
        try
        {
            psMOInfo.setString(1, MONOSel);
            psLastOpCode.setString(1, MONOSel);
            Vector MOInfoVec = BTrek.getMasterDB().preQueryToVector(psMOInfo);
            //psLastOpCode=SELECT Opcode, Description from Operation where Opcode in (SELECT Distinct(LastOpCode) from Production where MONo=@P0)        
            Vector LastOpCodeVec = BTrek.getMasterDB().preQueryToVector(psLastOpCode);

            if(MOInfoVec.size() > 0)
            {
                Vector curRow = (Vector)MOInfoVec.elementAt(0);
                Timestamp MODateTS = (Timestamp)(curRow.elementAt(0));
                MONoTxt.setText(MONOSel);
                MODateDC.setDate(new java.util.Date(MODateTS.getTime()));
                DesignCodeTxt.setText(curRow.elementAt(1).toString());
                DesignDescTxt.setText(curRow.elementAt(2).toString());
                curRow.clear();
                curRow = null;				
            }
            if(LastOpCodeVec.size() > 0)
            {
                Vector curRow = (Vector)(LastOpCodeVec.elementAt(0));
                OpCodeTxt.setText(curRow.elementAt(0).toString());
                OpDescTxt.setText(curRow.elementAt(1).toString());
                curRow.clear();
                curRow = null;							
            }
            else
            {   //no last opcode
                //set lastOpcode of the design to be the MO last opcode
                String lastOpCode = "";
                psSelDesignSeq.setString(1,DesignCodeTxt.getText());
                Vector DesignSeq_Vec = BTrek.getMasterDB().preQueryToVector(psSelDesignSeq);

                if(DesignSeq_Vec.size() > 0)
                {
                    for(int i=0; i < DesignSeq_Vec.size(); i++)
                    {
                        lastOpCode = DesignSeq_Vec.elementAt(i).toString();
                    }
                    psUpdLastOpCode.setString(1, lastOpCode);
                    psUpdLastOpCode.setString(2, MONOSel);
                    BTrek.getMasterDB().preQueryToUpdateDB(psUpdLastOpCode);

                    //retrive one more time		        
                    psLastOpCode.setString(1, MONOSel);
                    LastOpCodeVec = BTrek.getMasterDB().preQueryToVector(psLastOpCode);		        
                    //System.out.println("LastOpCodeVec2:"+LastOpCodeVec);
                    Vector curRow = (Vector)(LastOpCodeVec.elementAt(0));
                    OpCodeTxt.setText(curRow.elementAt(0).toString());
                    OpDescTxt.setText(curRow.elementAt(1).toString());
                    curRow.clear();
                    curRow = null;							
                }
                else
                {
                    OpCodeTxt.setText("");
                    OpDescTxt.setText("");
                }
            }
        }
        catch (SQLException sqle)
        {
            try
            {
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } 
        catch (Exception ex2)
        { 
            JOptionPane.showMessageDialog(null,BTrek.getRBString("plsChooseOp"), BTrek.getRBString("Message"), 1);
        }	
     }

    private void retrieveMO(){
    	GregorianCalendar curday = new GregorianCalendar();
    	try{
            if(MORadioButton1.isSelected())
            {
                sqlCurDate.setTime(curday.getTimeInMillis());
                int selIndex = PrevDateCB.getSelectedIndex();
                // For SQL previous months Date 
		switch (selIndex){
                case 0: curday.add(Calendar.DAY_OF_MONTH,-30);
                break;
                case 1: curday.add(Calendar.MONTH,-3);
                curday.set(Calendar.DAY_OF_MONTH, 1);
				break;
                case 2: curday.add(Calendar.MONTH,-6);
                curday.set(Calendar.DAY_OF_MONTH, 1);
				break;
                default: curday.add(Calendar.DAY_OF_MONTH,-30); break;
                }
                //reset the time to the begining of the day for the start time
                curday.set(Calendar.HOUR_OF_DAY, 0); //reset the time to 0:00
                curday.set(Calendar.MINUTE, 0);
                sqlprevDate.setTime(curday.getTimeInMillis());
            }
            else
            {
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
                sqlprevDate.setTime(startDate.getTimeInMillis());
                sqlCurDate.setTime(endDate.getTimeInMillis());
            }
            
            psMOStat.setDate(1,sqlprevDate);            
            psMOStat.setDate(2,sqlCurDate); 
            MONOVec = BTrek.getMasterDB().preQueryToVector(psMOStat);
        
            DefaultComboBoxModel MOModel = new DefaultComboBoxModel(MONOVec);
            MONOCB.setModel(MOModel);
            
            MONOVec = null; //clear the MONOVec after used
            
            setMOMatDataToDefault();
            setMOSizeDataToDefault();
            setprodMOMatDataToDefault();
            setMOProdSizeDataToDefault();
            clearMOInfo();

            createDefMOOrdColorTable();
            createDefMOSizeTable();  
            createDefMOProdColorTable();
            createDefMOProdSizeTable();
            createDefMOBalColorTable();
            createDefMOBalSizeTable();  
            MONOCB.setSelectedIndex(-1);
            TotalProdTxt.setText("");
            
        } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(null,"MOProdReport: retrieveMO()\n"+ ex2, BTrek.getRBString("Message"), 1);
            }
    }
    /*************************************************
    * Overload the generic "show()" function for
    * JFrame.  Need to refresh all the database
    * tables as they may have been changed in previous
    * GUI, and clear the form
    *************************************************/
    public void showFrame(){
       //reset to refresh tables
       	//update current production
        EWLUTIL.updCurEWL();
	}
}
