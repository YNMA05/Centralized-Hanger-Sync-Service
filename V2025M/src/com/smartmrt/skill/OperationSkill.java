 //$Id: OperationSkill.java,v 1.4 2006/01/19 00:56:07 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: July 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Operation Skill
 *********************************************************/

package com.smartmrt.skill;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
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
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import org.jfree.chart.*;
import org.jfree.chart.axis.*;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.*;
import org.jfree.data.category.*;


public class OperationSkill extends JFrame implements WindowListener
{ 
    //OperationSkill
    JFrame OperationSkillFrame;

    JScrollPane OperationDBSclPane;
    JTable OperationDBTable;

    JScrollPane SkillDBSclPane;
    JTable SkillDBTable;

    JToggleButton viewTableIconButton, viewGraphIconButton;

    static int OperationDBTWidth = 250;
    static int OperationDBTHeight = 400;

    static int SkillDBTWidth = 700;
    static int SkillDBTHeight = 400;
    JButton closeButton, printButton;

    String skillDetail = "SELECT  L.OpCode,L.EmpID, CAST(MIN(L.CurWkDate) as DATETIME), CAST(MAX(L.CurWkDate) as DATETIME ), "+
                        "SUM(L.PieceCnt), SUM(L.WorkDuration), MIN(L.SAM) "+
                        "FROM PREV_EWL L WHERE L.CurWkDate=L.CurWkDate "+
                        "GROUP BY L.OpCode,L.EmpID ORDER BY replicate('0',len(L.OpCode)),L.OpCode, "
                        + "replicate('0',len(L.EmpID)),L.EmpID";
 
    String selEmpName = "SELECT LEDName FROM EMP WHERE EmpID=?";
    String selOpDesc = "SELECT Description FROM Operation WHERE OpCode=?";
    String selOpDesc_CODE = "SELECT OpCode,Description FROM Operation ORDER BY replicate('0',len(OpCode)) ";

    static PreparedStatement psSkillDetail;
    static PreparedStatement psSelEmpName;
    static PreparedStatement psSelOpDesc;
    static PreparedStatement psselOpDesc_CODE;

    Vector EmpSkillDetailVec;

    Vector OpColName;
    Vector OpTableVec = new Vector();

    Vector SkillColName;
    Vector SkillTableVec = new Vector();

    JTextField operationTxt;
    PanelBuilder prodFormBuilder;
    CellConstraints cc;
    String opDesc;
    
    //graph and table
    boolean bgraph;
    boolean bTable;
    int chartWidth = 200;
    int chartHeight =100;

    //constructor
    public OperationSkill(){
        super(BTrek.getRBString("SklOpFrameTitle"));

        OperationSkillFrame = this;
        // init preparedstatement
        this.addWindowListener(this);
        initialiase();

        OpColName = new Vector();
        OpColName.add(BTrek.getRBString("TCODBOpCode"));
        OpColName.add(BTrek.getRBString("TCODBDesc"));

        SkillColName = new Vector();
        SkillColName.add(BTrek.getRBString("TCELEmpID"));
        SkillColName.add(BTrek.getRBString("TCELEmpNameS"));
        SkillColName.add(BTrek.getRBString("TCSklAvgEff"));
        SkillColName.add(BTrek.getRBString("TCSklStartDate"));
        SkillColName.add(BTrek.getRBString("TCSklLastDate"));
        SkillColName.add(BTrek.getRBString("TCSklTotalPcsCnt"));
        SkillColName.add(BTrek.getRBString("TCSklTotalWkDur"));

        bgraph=false;
        createContent();
        pack();

        int frameWidth = OperationSkillFrame.getWidth();
        int frameHeight = OperationSkillFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }

    /*********************************************
     *  init preparedStatement
     *********************************************/

    private void initialiase(){
        //execute the prestatement
        try{
            psSkillDetail = BTrek.getDB().getPreStat(skillDetail);
            psSelEmpName = BTrek.getMasterDB().getPreStat(selEmpName);
            psSelOpDesc = BTrek.getMasterDB().getPreStat(selOpDesc);
            psselOpDesc_CODE  = BTrek.getMasterDB().getPreStat(selOpDesc_CODE);

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent (){
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = OperationSkillFrame.getContentPane();

        contentPane.add(createOperationPanel(), BorderLayout.CENTER);
        contentPane.add(createSkillPanel(), BorderLayout.EAST);

        opCodeDBTableAction();
        viewGraphIconButtonAction();
        viewTableIconButtonAction();
    }

    /***************************************************
     * Creating createOperationPanel
     ***************************************************/
    private JPanel createOperationPanel(){
        JPanel operationPane= new JPanel(new BorderLayout());
        //create and show database table
        OperationDBTable = new JTable();

        OperationDBSclPane = new JScrollPane(OperationDBTable);
        OperationDBSclPane.setPreferredSize(new Dimension(OperationDBTWidth,OperationDBTHeight));
        OperationDBSclPane.setMinimumSize(new Dimension(OperationDBTWidth,OperationDBTHeight));
        OperationDBSclPane.setBorder(new MatteBorder(0,1,1,1, Color.LIGHT_GRAY));
        OperationDBSclPane.getViewport().setBackground(Color.WHITE);

        operationPane.add(OperationDBSclPane, BorderLayout.CENTER);
        //--------, display the table, set the table config and settings
        displayOpCode();

        SMCUtility.displaySetting(OperationDBTable);
        return operationPane;
    }
    /***************************************************
     * Creating createSkillPanel
     ***************************************************/
    private JPanel createSkillPanel(){
        JPanel buttonPane = new JPanel();
        JLabel operationL= new JLabel(BTrek.getRBString("SklSelOp"));
        operationTxt= new JTextField(15);
        operationTxt.setEditable(false);
        buttonPane.add(operationL);
        buttonPane.add(operationTxt);

        //create and show database table
        SkillDBTable = new JTable();

        SkillDBSclPane = new JScrollPane(SkillDBTable);

        SkillDBSclPane.setPreferredSize(new Dimension(SkillDBTWidth,SkillDBTHeight));
        SkillDBSclPane.setMinimumSize(new Dimension(SkillDBTWidth,SkillDBTHeight));
        SkillDBSclPane.setBorder(new MatteBorder(1,1,1,1, Color.LIGHT_GRAY));
        SkillDBSclPane.getViewport().setBackground(Color.WHITE);
        SMCUtility.displaySetting(SkillDBTable);

        String imagePath = BTrek.getIconPath()+"16x16/many.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        viewTableIconButton = new JToggleButton(BTrek.getRBString("SklViewTable"),icon);
        viewTableIconButton.setSelected(true);

        imagePath = BTrek.getIconPath()+"16x16/hgraphShadow.gif";
        icon = new ImageIcon(imagePath);
        viewGraphIconButton = new JToggleButton(BTrek.getRBString("SklViewChart"),icon);
        // ---- group the view button together ---
        ButtonGroup viewButtonGrp = new ButtonGroup();
        viewButtonGrp.add(viewTableIconButton);
        viewButtonGrp.add(viewGraphIconButton);

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(viewTableIconButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(viewGraphIconButton);
        JPanel buttonBar1 = buttonBuilder.getPanel();
        buttonBar1.setBorder(new EmptyBorder(5,5,5,5));

        buttonPane.add(buttonBar1);
        
        printButton = createprintButton();
      //  printButton.addActionListener(this);

        // ----------- create Button Bars -----------------------
        closeButton = createCloseButton();
        ButtonBarBuilder buttonBuilder2 = new ButtonBarBuilder();
        buttonBuilder2.addFixedNarrow(printButton);
        buttonBuilder2.addGlue();
        buttonBuilder2.addGridded(closeButton);
        JPanel buttonBar = buttonBuilder2.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,5,5,5));

        // --------------- build the entire panel -------------
        FormLayout prodForm = new FormLayout("1dlu, F:P:G, 1dlu",
                                             "0dlu, P, 0dlu, P, 1dlu");
        cc = new CellConstraints();
        prodFormBuilder = new PanelBuilder(prodForm);

        prodFormBuilder.add(SkillDBSclPane, cc.xy(2,2));
        prodFormBuilder.add(buttonBuilder2.getPanel(), cc.xy(2,4));

        JPanel overallPane = new JPanel(new BorderLayout());
        overallPane.add(buttonPane, BorderLayout.NORTH);
        overallPane.add(prodFormBuilder.getPanel(), BorderLayout.CENTER);

        return overallPane;
    }

    /************************************************
     * Retrive the skill detail
     ************************************************/
     
    private void retriveSkillDetail_(){
    	try{
    		OpTableVec.clear(); //remove all the employee list

                int recCnt = EmpSkillDetailVec.size();
			String lastOpCode = "";

			for(int i=0; i < recCnt; i++)
                        {
                            Vector curRec = (Vector)EmpSkillDetailVec.elementAt(i);
                            String OpCode = curRec.elementAt(0).toString();
                            psSelOpDesc.setString(1,OpCode);
                            Vector OpDescVec = BTrek.getMasterDB().preQueryToVector(psSelOpDesc);

                            String EmpID = curRec.elementAt(1).toString();
                            psSelEmpName.setString(1,EmpID);
                            Vector EmpNameVec = BTrek.getMasterDB().preQueryToVector(psSelEmpName);				

                            //calculate the efficiency of the record
                            float PcsCntValue = Float.parseFloat(curRec.elementAt(4).toString());
                            float WkDurValue = Float.parseFloat(curRec.elementAt(5).toString());
                            float SAMValue = Float.parseFloat(curRec.elementAt(6).toString());				

                            //Multiply by 60 as WkDurValue is in second while SAM is in minute
                            //Multiply by 100 to get the percentage
                            float avgEffValue = (SAMValue * PcsCntValue * 60 * 100) / WkDurValue;  

                            curRec.insertElementAt(BTrek.getDecimalConvert().DecimalLimit(String.valueOf(avgEffValue),1),2);

                            if(OpDescVec.size() > 0){
                                    curRec.insertElementAt(OpDescVec.elementAt(0).toString(),1);
                            }
                            else{
                                    curRec.insertElementAt("",1);
                            }

                            if(EmpNameVec.size() > 0){
                                    curRec.insertElementAt(EmpNameVec.elementAt(0).toString(),3);
                            }
                            else{
                                    curRec.insertElementAt("",3);
                            }
                            if(!lastOpCode.equals(OpCode)){
                                    if(OpDescVec.size() > 0){
                                            Vector newRow = new Vector();
                                            newRow.add(OpCode);
                                            newRow.add(OpDescVec.elementAt(0));
                                            OpTableVec.add(newRow);
                                    }
                            }
                            lastOpCode = OpCode;
			}
            OpTableVec=BTrek.getMasterDB().preQueryToVector(psselOpDesc_CODE);
        } catch (Exception ex){
            System.out.println("retriveSkillDetail()\n"+ ex);
        }    	
    }
    
 private void retriveSkillDetail(){
    	try{
    	    OpTableVec.clear(); //remove all the employee list
         	
            OpTableVec=BTrek.getMasterDB().preQueryToVector(psselOpDesc_CODE);
        } catch (Exception ex){
            System.out.println("retriveSkillDetail()\n"+ ex);
        }    	
    }
    /************************************************
     * Display OpCode								*
     ************************************************/

    private void displayOpCode(){
       try{
            MyTableModel curTM = new MyTableModel(OpTableVec, OpColName);
            TableSorter sorter = new TableSorter(curTM);
            OperationDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(OperationDBTable);

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,"displayOpCode: displayOpCode()\n"+ ex, BTrek.getRBString("Message"), 1);
        }

        OperationDBTable.getTableHeader().setReorderingAllowed(false);
        OperationDBTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer(SwingConstants.CENTER));

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {70,150};
        for(int i=0; i < widthSize.length; i++){
            column = OperationDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]);
        }
    }

    /*******************************************
     * Operation Table Action Listener
     *******************************************/

    private void opCodeDBTableAction(){
        //set table single selectionMode
        OperationDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        ListSelectionModel mainRowSM = OperationDBTable.getSelectionModel();
        mainRowSM.addListSelectionListener(new ListSelectionListener() {
                                               public void valueChanged(ListSelectionEvent le) {
                                                   int selectedRow;
                                                   ListSelectionModel lsm = (ListSelectionModel)le.getSource();

                                                   if (le.getValueIsAdjusting()) {
                                                       return;
                                                   }
                                                   if (lsm.isSelectionEmpty()) {
                                                       operationTxt.setText("");
                                                       displaySkills();
                                                   }
                                                   else {
                                                       //Display the selected row in the edit form
                                                       selectedRow = OperationDBTable.getSelectedRow();
                                                       int mainCol = 0;
                                                       int DescCol = 1;

                                                       operationTxt.setText(OperationDBTable.getValueAt(selectedRow,mainCol).toString());
                                                       opDesc = OperationDBTable.getValueAt(selectedRow,DescCol).toString();
						       processSelection(); //process the data for display		

                                                       if(bgraph)
                                                       {
                                                           displayGraph();
                                                       }
                                                       else
                                                       {
                                                           displaySkills();
                                                       }
                                                   }
                                               }
                                           });
    }
    private void process_individualdata(){
    	try{
			int recCnt = EmpSkillDetailVec.size();

			for(int i=0; i < recCnt; i++)
                        {
                            Vector curRec = (Vector)EmpSkillDetailVec.elementAt(i);
                            String OpCode = curRec.elementAt(0).toString();
                            psSelOpDesc.setString(1,OpCode);
                            Vector OpDescVec = BTrek.getMasterDB().preQueryToVector(psSelOpDesc);

                            String EmpID = curRec.elementAt(1).toString();
                            psSelEmpName.setString(1,EmpID);
                            Vector EmpNameVec = BTrek.getMasterDB().preQueryToVector(psSelEmpName);				

                            //calculate the efficiency of the record
                            float PcsCntValue = Float.parseFloat(curRec.elementAt(4).toString());
                            float WkDurValue = Float.parseFloat(curRec.elementAt(5).toString());
                            float SAMValue = Float.parseFloat(curRec.elementAt(6).toString());				

                            //Multiply by 60 as WkDurValue is in second while SAM is in minute
                            //Multiply by 100 to get the percentage
                            float avgEffValue = (SAMValue * PcsCntValue * 60 * 100) / WkDurValue;  

                            curRec.insertElementAt(BTrek.getDecimalConvert().DecimalLimit(String.valueOf(avgEffValue),1),2);

                            if(OpDescVec.size() > 0){
                                    curRec.insertElementAt(OpDescVec.elementAt(0).toString(),1);
                            }
                            else{
                                    curRec.insertElementAt("",1);
                            }

                            if(EmpNameVec.size() > 0){
                                    curRec.insertElementAt(EmpNameVec.elementAt(0).toString(),3);
                            }
                            else{
                                    curRec.insertElementAt("",3);
                            }
			}
        } catch (Exception ex){
            System.out.println("retriveSkillDetail()\n"+ ex);
        }    	
    }
	/*********************
	 * process data to redisplay operation belong to selected EmpID
	 *********************/
	private void processSelection(){
                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		String opCode = operationTxt.getText();
                EmpSkillDetailVec = BTrek.get_empdata().SkillbyOPCODE("D:\\SMARTMRT\\SMC_Report_Payroll\\SMC_Report_Payroll_multiple.txt",opCode);
		int recCnt = EmpSkillDetailVec.size();
		SkillTableVec.clear(); //clear the old value first						
		process_individualdata();
		for(int i=0; i < recCnt; i++){
			Vector curRow = (Vector)EmpSkillDetailVec.elementAt(i);
			String curOpCode = curRow.elementAt(0).toString();
			if(curOpCode.equals(opCode)){
                            try {
                                Vector newRow = new Vector();
                                newRow.add(curRow.elementAt(2));
                                newRow.add(curRow.elementAt(3));
                                newRow.add(curRow.elementAt(4));
//				newRow.add(curRow.elementAt(6));
//				newRow.add(curRow.elementAt(5));
                                newRow.add(formatter.format(formatter.parse(curRow.elementAt(6).toString())));
                                newRow.add(formatter.format(formatter.parse(curRow.elementAt(5).toString())));
                                newRow.add(curRow.elementAt(7));
                                newRow.add(curRow.elementAt(8));															
                                SkillTableVec.add(newRow);
                            } catch (ParseException ex) {
                                Logger.getLogger(OperationSkill.class.getName()).log(Level.SEVERE, null, ex);
                            }
			}
		}		
	}
public Vector getTableData(){
    return SkillTableVec;
}

public String SkillbyOPinfo(){
          return BTrek.getRBString("TCODBOpCode")+": "+operationTxt.getText()+"     "+
                  BTrek.getRBString("TCODBDesc")+": "+opDesc;

    }
    /*******************************************
     * Display Skills
     *******************************************/
    private void displaySkills(){
        SkillDBSclPane.setViewportView(SkillDBTable);
        try{
            MyTableModel curTM = new MyTableModel(SkillTableVec, SkillColName);
            TableSorter sorter = new TableSorter(curTM);
            SkillDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(SkillDBTable);

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,"displaySkills()\n"+ ex, BTrek.getRBString("Message"), 1);
        }

        SkillDBTable.getTableHeader().setReorderingAllowed(false);
        SkillDBTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer(SwingConstants.CENTER));

        TableColumnModel tcm = SkillDBTable.getColumnModel();
        
        TableColumn tc = tcm.getColumn(2);
        DefaultTableCellRenderer cellop = new DefaultTableCellRenderer();
        cellop.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cellop);
        
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {70,100,50,70,70,70,70};
        for(int i=0; i < widthSize.length; i++){
            column = SkillDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]);
        }
    }

    /*****************************************
     *   createGraph
     *****************************************/
    private JPanel createGraph(){
        CategoryDataset dataset = createDataset();

        JFreeChart chart = createChart(dataset);
        // add the chart to a panel...
        ChartPanel chartPanel = new ChartPanel(chart);

        int totalRow = SkillTableVec.size();
        int tableRowHeight = 30;

        int fixHeight = 0;
        if(totalRow == 0){fixHeight = 0;}
        chartHeight = (tableRowHeight * totalRow) + fixHeight;

        if(chartHeight<210)
        {
            chartHeight=210;
        }
        chartPanel.setPreferredSize(new java.awt.Dimension(chartWidth, chartHeight));

        Color darkGreenColor = new Color(220, 215, 200);
        CategoryPlot plot = chart.getCategoryPlot();
        int gradientWidth = chartWidth + 50;

        JPanel graphPanel= new JPanel();
        graphPanel.setLayout(new BorderLayout());

        graphPanel.add(chartPanel, BorderLayout.CENTER);
        graphPanel.updateUI();
        return graphPanel;
    }

    /*************************************
     * CreateDataset for Chart			 *
     **************************************/
    private CategoryDataset createDataset() {
        // row keys...
        String series1 = BTrek.getRBString("SklAvgEffL");
        // create the dataset...
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String category = null;
        double avgEffValue = 0;
        int SkillVecSize= SkillTableVec.size();
        try{
            for(int i = 0; i < SkillVecSize; i++){
                category = (((Vector)SkillTableVec.elementAt(i)).elementAt(0).toString());
                avgEffValue =Double.parseDouble(((Vector)SkillTableVec.elementAt(i)).elementAt(2).toString());
                dataset.addValue(avgEffValue, series1, category); //actual production
            }
            // Add dummy values to make Chart in proper order
            // if values less than 6 add dummy values
            String empty[]={""," ","  ","   ","    ","      "};
            if((SkillVecSize<6)&&(SkillVecSize>0))
            {
                for(int i=0; i<=(6-SkillVecSize); i++)
                {
                    category=empty[i];
                    avgEffValue=0.0;
                    dataset.addValue(avgEffValue, series1, category); //actual production
                }
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        return dataset;
    }

    /***********************************
     *  Create Chart
     ***********************************/
    private JFreeChart createChart(CategoryDataset dataset) {
        // create the chart...
        JFreeChart chart = ChartFactory.createBarChart(
                               null, // titles
                               BTrek.getRBString("ELEmpID"), // domain axis label
                               BTrek.getRBString("SklAvgEffL"), // range axis label
                               dataset, // data
                               PlotOrientation.HORIZONTAL,
                               false, // include legend
                               true, // tooltips?
                               false // URLs?
                           );
        // NOW DO SOME OPTIONAL CUSTOMISATION OF THE CHART...
        // set the background color for the chart...
        chart.setBackgroundPaint(UIManager.getColor("Button.background"));
        // get a reference to the plot for further customisation...

        CategoryPlot plot = chart.getCategoryPlot();
        // set the range axis to display integers only...
        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());

        // disable bar outlines...
        BarRenderer renderer = (BarRenderer) plot.getRenderer();

        ValueAxis value_axis = plot.getRangeAxis();
        CategoryAxis cat_axis = plot.getDomainAxis();
        cat_axis.setTickMarkInsideLength(0);
        cat_axis.setTickMarkOutsideLength(0);

        double lowerMarginSize = 0.05;
        double upperMarginSize = 0.05;
        double catMarginSize = 0.2;
        double itemMarginSize = 0.2;
        cat_axis.setLowerMargin(lowerMarginSize);
        cat_axis.setUpperMargin(upperMarginSize);
        cat_axis.setCategoryMargin(catMarginSize);
        renderer.setItemMargin(itemMarginSize);
        // set up gradient paints for series...

        GradientPaint gp0 = new GradientPaint(
                                0.0f, 0.0f, Color.blue,
                                0.0f, 0.0f, Color.lightGray
                            );
        GradientPaint gp1 = new GradientPaint(
                                0.0f, 0.0f, Color.yellow,
                                0.0f, 0.0f, Color.lightGray
                            );


        GradientPaint gp2 = new GradientPaint(
                                0.0f, 0.0f, Color.green,
                                0.0f, 0.0f, Color.lightGray
                            );
        renderer.setSeriesPaint(0, Color.blue);
        renderer.setSeriesPaint(1, Color.yellow);
        renderer.setSeriesPaint(2, Color.green);
        // OPTIONAL CUSTOMISATION COMPLETED.
        return chart;
    }

    /******************************
     * Display graph
     ******************************/

    private void displayGraph()
    {
        SkillDBSclPane.remove(SkillDBTable);

        JPanel graphPanel = new JPanel();
        graphPanel.setLayout(new BorderLayout());
        graphPanel.setBackground(UIManager.getColor("Button.background"));
        graphPanel.add(createGraph(), BorderLayout.NORTH);

        SkillDBSclPane.setViewportView(graphPanel);
        SkillDBSclPane.updateUI();
    }

    /**********************************************
     * viewGraphIconButtonAction
     *********************************************/
    public void viewGraphIconButtonAction(){
        viewGraphIconButton.addActionListener(new ActionListener() {
                                                  public void actionPerformed(ActionEvent e) {
                                                      bTable=false;
                                                      bgraph=true;
                                                      displayGraph();
                                                  }
                                              });
    }

    /**********************************************
     * viewTableIconButtonAction
     *********************************************/

    public void viewTableIconButtonAction(){
        viewTableIconButton.addActionListener(new ActionListener() {
                                                  public void actionPerformed(ActionEvent e) {
                                                      bgraph=false;
                                                      bTable=true;
                                                      displaySkills();
                                                  }
                                              });
    }

     /************************************************
     * Create print button
     ************************************************/
    private JButton createprintButton () {
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        JButton PrintButton = new JButton(printIcon);
        //JButton PrintButton = new JButton(BTrek.getRBString("Print"));
        PrintButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                             PrintSMRT.printSkillByOP();
                                           }
                                      });
        return PrintButton;
    }

    /************************************************
     * Create close button
     ************************************************/
    private JButton createCloseButton () {
        JButton CloseButton = new JButton(BTrek.getRBString("CloseButton"));
        CloseButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                              OperationSkillFrame.setVisible(false);
                                          }
                                      });
        return CloseButton;
    }
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame(){
        Image icon = null;
        try { 
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(OperationSkill.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);

	retriveSkillDetail();
		
        displayOpCode();
        displaySkills();
        displayGraph();

        OperationSkillFrame.show();
        if(OperationSkillFrame.getState() == Frame.ICONIFIED){
            OperationSkillFrame.setState(Frame.NORMAL);
        }
        OperationSkillFrame.toFront();
    }

    @Override
    public void windowOpened(WindowEvent e) {
    }

    @Override
    public void windowClosing(WindowEvent e) {
    }

    @Override
    public void windowClosed(WindowEvent e) {
    }

    @Override
    public void windowIconified(WindowEvent e) {
    }

    @Override
    public void windowDeiconified(WindowEvent e) {
    }

    @Override
    public void windowActivated(WindowEvent e) {
      BTrek.getOperationSkill().setAlwaysOnTop(false); 
    }

    @Override
    public void windowDeactivated(WindowEvent e) {
    }
}
