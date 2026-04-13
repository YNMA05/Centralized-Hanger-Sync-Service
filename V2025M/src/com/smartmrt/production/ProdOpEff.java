// $Id: ProdOpEff.java,v 1.5 2006/03/15 07:54:02 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 15 April 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 *********************************************************/
package com.smartmrt.production;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import org.jfree.chart.*;
import org.jfree.chart.axis.*;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.*;
import org.jfree.data.category.*;

public class ProdOpEff extends JFrame
            implements ActionListener, WindowListener
{
    JFrame MainFrame;
    EDP EDPFrame;

    static int tableWidth = 800;
    static int tableHeight = 150;

    static int chartWidth = 200;
    static int chartHeight = 150;

    boolean allAbove100;
    boolean allBelow100;
    boolean aboveFirst;
    boolean belowFirst;
    double targetValue;
    double maxValue;

    ChartPanel chartPane;

    Vector colNameVec = new Vector();
    Vector empOpVec = new Vector();

    JTextField OpCodeTxt, OpDescTxt;
    JTextField MOTxt, designCodeTxt, designDescTxt, colorTxt, sizeTxt,setIDTxt,setsizeTxt,dsnTxt;
    JLabel RGBL;

    JTable ProdOpEffTable;
    MyTableModel ProdOpEffTableModel;

    JScrollPane ProdOpEffSclPane;
    JButton closeButton;

    JPanel ProdOpEffGraphPane; //panel tbat contains the Operation efficient graph

    float StdProdRatePerHour = 0;
    
    public static String prTarget;
    
    public static int countEmp;
    
    /*****************************************************************************
     * designCodeVec ie.  ['ABC',        MONoVec:  [['MO123','MO234'], -- corresponding to 'ABC'
     *                     'DEF']                   ['MO567','MO678']] -- corresponding to 'DEF'
     *****************************************************************************/
    String designCodeValue; //store designCode to calculate the opEff (if group by design)
    String prodIDValue;   //store prodIDValue to calculate the opEff
    String shiftValue;    //store the shift variable to find the opEff
    // ------ database query ---------
    String viewEmpOpEffQuery ="SELECT  E.EmpID, CAST(CAST(SUM(PieceCnt*60) AS FLOAT)/SUM(CAST(WorkDuration AS FLOAT)) AS FLOAT), "+//60
                         " SUM(E.PieceCnt),SUM(CAST(CAST(E.WorkDuration AS FLOAT)/60 AS FLOAT)) AS WorkDuration "+
                         " FROM ["+BTrek.getDB().getLocalIP()+"]."+BTrek.getDB().getdbname()+".dbo.EWL E inner join ["+
                            BTrek.getMasterDB().getMasterIP()+"]."+BTrek.getMasterDB().getdbname()+".dbo.PRODUCTION P  ON "+
                         " E.CurWkDate=? AND E.ProdLine COLLATE database_default =? AND "+
                         " P.MONo COLLATE database_default like ? AND P.DesignColor COLLATE database_default  like ? AND P.DesignSize COLLATE database_default like ? AND "+
                         " E.DESIGNCODE COLLATE database_default like ? AND E.SHIFT LIKE ? AND E.EndWorkTime is not NULL AND WorkDuration > 0 "+
                         " and E.ProdID COLLATE database_default = P.ProdID AND E.DesignCode COLLATE database_default =P.DesignCode AND OpCode COLLATE database_default =? "+
                         " GROUP BY EmpID ";
    
    String viewEmpOpEffQueryByDesign ="SELECT  E.EmpID, CAST(CAST(SUM(PieceCnt*60) AS FLOAT)/SUM(CAST(WorkDuration AS FLOAT)) AS FLOAT), "+//60
                         " SUM(E.PieceCnt), SUM(CAST(CAST(E.WorkDuration AS FLOAT)/60 AS FLOAT)) AS WorkDuration "+
                         " FROM ["+BTrek.getDB().getLocalIP()+"].ONLINE_LOCALDB.dbo.EWL E inner join ["+BTrek.getMasterDB().getMasterIP()+"].ONLINE_GLOBALDB.dbo.PRODUCTION P  ON "+
                         " E.CurWkDate=? AND E.ProdLine COLLATE database_default =? AND "+
                         "  P.MONo COLLATE database_default like ? AND P.DesignColor COLLATE database_default like ? AND P.DesignSize COLLATE database_default like ? AND "+
                         " E.DESIGNCODE COLLATE database_default like ? AND E.SHIFT LIKE ? AND E.EndWorkTime is not NULL AND WorkDuration > 0 "+
                         " and E.ProdID COLLATE database_default = P.ProdID AND E.DesignCode COLLATE database_default =P.DesignCode AND OpCode COLLATE database_default =? "+
                         " GROUP BY EmpID";

    String getOpDescNSAM = "SELECT Description, CAST(SAM AS FLOAT) FROM Operation WHERE OpCode=?";
    String getEmpName = "SELECT LastName ++ ' ' ++ FirstName FROM emp WHERE EmpID=?";
    String getStation = "SELECT StationID, EmpID, LoginStatus, Alive From Station WHERE ProdLine=? AND EmpID=?";

    static PreparedStatement psViewEmpOpEffQuery;
    static PreparedStatement psViewEmpOpEffQueryByDesign;
    static PreparedStatement psGetOpDescNSAM;
    static PreparedStatement psGetEmpName;
    static PreparedStatement psGetStation;
    //constructor
    public ProdOpEff(){
        super(BTrek.getRBString("OEFTitle"));
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        MainFrame = this;

        initVar();
        createContent();
        displayTable();
        pack();

        int frameWidth = MainFrame.getWidth();
        int frameHeight = MainFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
        EDPFrame = new EDP();
    }

    /********************************************************
     * initialise local variables
     ********************************************************/
    private void initVar(){
        colNameVec.add(BTrek.getRBString("TCELEmpID"));
        colNameVec.add(BTrek.getRBString("TCELEmpName"));
        colNameVec.add(BTrek.getRBString("TCProdAvgUnitHr"));
        colNameVec.add(BTrek.getRBString("TCProdAmtProd"));
        colNameVec.add(BTrek.getRBString("TCProdProjProd"));
        colNameVec.add(BTrek.getRBString("TCProdTotalProd"));
        colNameVec.add(BTrek.getRBString("TCOEFAvgEff"));
        colNameVec.add(BTrek.getRBString("TCOEFView"));
        colNameVec.add(BTrek.getRBString("TCgraphHD"));
        //execute the prestatement
        try{
            psViewEmpOpEffQuery = BTrek.getDB().getPreStat(viewEmpOpEffQuery);
            psViewEmpOpEffQueryByDesign = BTrek.getDB().getPreStat(viewEmpOpEffQueryByDesign);
            psGetOpDescNSAM = BTrek.getMasterDB().getPreStat(getOpDescNSAM);
            psGetEmpName = BTrek.getMasterDB().getPreStat(getEmpName);
            psGetStation = BTrek.getDB().getPreStat(getStation);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    /**********************************************************************
     * main function call of this class that creates the GUI interface for
     * main code database access
     **********************************************************************/
    private void createContent (){
        // --------- building OpCode display ---------------
        OpCodeTxt = new JTextField();
        OpCodeTxt.setEditable(false);
        OpDescTxt = new JTextField();
        OpDescTxt.setEditable(false);
        // ------------- design Info ----------------------
        MOTxt = new JTextField();
        designCodeTxt = new JTextField();
        designDescTxt = new JTextField();
        colorTxt = new JTextField();
        sizeTxt = new JTextField();
        setIDTxt = new JTextField();
        setsizeTxt = new JTextField();
        dsnTxt = new JTextField();
        MOTxt.setEditable(false);
        designCodeTxt.setEditable(false);
        designDescTxt.setEditable(false);
        colorTxt.setEditable(false);
        sizeTxt.setEditable(false);
        setIDTxt.setEditable(false);
        setsizeTxt.setEditable(false);
         dsnTxt.setEditable(false);
        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);

        FormLayout selectInfoForm = new FormLayout("5dlu, P, 2dlu, 60dlu, 5dlu, "+ //MO
                                    "R:P, 2dlu, 60dlu, 1dlu, 90dlu, 5dlu, "+ //design
                                    "P, 2dlu, 60dlu, 1dlu, F:14dlu, 5dlu, "+ //color
                                    "P, 2dlu, 60dlu, 5dlu, , 60dlu, 5dlu", //size
                                    "3dlu, F:P, 1dlu, P,3dlu, P,3dlu"
                                                  );
        PanelBuilder designInfoBuilder = new PanelBuilder(selectInfoForm);
        CellConstraints cc = new CellConstraints();
        designInfoBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        designInfoBuilder.add(MOTxt, cc.xy(4,2));
         designInfoBuilder.addLabel("DsignID", cc.xy(2,4));
        designInfoBuilder.add(dsnTxt, cc.xy(4,4));
        designInfoBuilder.addLabel(BTrek.getRBString("DDBDesignCodeNDesc"), cc.xy(6,2));
        designInfoBuilder.add(designCodeTxt, cc.xy(8,2));
        designInfoBuilder.add(designDescTxt, cc.xy(10,2));
        designInfoBuilder.addLabel(BTrek.getRBString("TDsnColor"), cc.xy(12,2));
        designInfoBuilder.add(colorTxt, cc.xy(14,2));
        designInfoBuilder.add(RGBL, cc.xy(16,2));
        designInfoBuilder.addLabel(BTrek.getRBString("TArticleSize"), cc.xy(18,2));
        designInfoBuilder.add(sizeTxt, cc.xy(20,2));
        
        designInfoBuilder.addLabel(BTrek.getRBString("SDBCodeShort"), cc.xy(12,4));
        designInfoBuilder.add(setIDTxt, cc.xy(14,4));
        designInfoBuilder.addLabel(BTrek.getRBString("SsizeDBCodeShort"), cc.xy(18,4));
        designInfoBuilder.add(setsizeTxt, cc.xy(20,4));
        
        designInfoBuilder.addLabel(BTrek.getRBString("ODBOpCodeNDesc"), cc.xy(6,4));
        designInfoBuilder.add(OpCodeTxt, cc.xy(8,4));
        designInfoBuilder.add(OpDescTxt, cc.xy(10,4));

        designInfoBuilder.getPanel().setBackground(new Color(220,215,200));

        // --------- building Material part table ---------------

        ProdOpEffTable = new JTable();

        ProdOpEffGraphPane = new JPanel(new BorderLayout());
        JPanel graphPane = new JPanel(new BorderLayout());
        graphPane.add(ProdOpEffGraphPane, BorderLayout.NORTH);

        JLabel chartTitle = new JLabel(BTrek.getRBString("OEFgraphTitle"), SwingConstants.LEADING);
        chartTitle.setPreferredSize(new java.awt.Dimension(chartWidth, 16));

        JPanel ProdOpEffTitlePane = new JPanel(new BorderLayout());
        ProdOpEffTitlePane.add(chartTitle, BorderLayout.EAST);
        ProdOpEffTitlePane.add(ProdOpEffTable.getTableHeader(), BorderLayout.CENTER);
        ProdOpEffTitlePane.setBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY));

        JPanel tableNGraphPane = new JPanel(new BorderLayout());
        tableNGraphPane.add(ProdOpEffTable, BorderLayout.CENTER);
        tableNGraphPane.add(graphPane, BorderLayout.EAST);

        ProdOpEffSclPane = new JScrollPane(tableNGraphPane);
        ProdOpEffSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        ProdOpEffSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        ProdOpEffSclPane.setBorder(new MatteBorder(0,0,1,0,
                                   Color.LIGHT_GRAY));
        ProdOpEffSclPane.getViewport().setBackground(Color.WHITE);

        JPanel entireProdOpEffPane = new JPanel(new BorderLayout());
        entireProdOpEffPane.add(ProdOpEffTitlePane, BorderLayout.NORTH);
        entireProdOpEffPane.add(ProdOpEffSclPane, BorderLayout.CENTER);

        // --------- building close button and legend Bar ---------------

        JLabel EffBelow100L = new JLabel(" ");
        JLabel EffAbove100L = new JLabel(" ");

        EffBelow100L.setOpaque(true);
        EffBelow100L.setBorder(new LineBorder(Color.GRAY));
        EffBelow100L.setBackground(Color.RED);

        EffAbove100L.setOpaque(true);
        EffAbove100L.setBorder(new LineBorder(Color.GRAY));
        EffAbove100L.setBackground(Color.GREEN);

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);

        FormLayout legendLayout = new FormLayout("5dlu, P, 10dlu, "+
                                  "14dlu, 4dlu, P, 10dlu, "+
                                  "14dlu, 4dlu, P, 10dlu:G, 50dlu, 5dlu",
                                  "1dlu, P, 1dlu");
        PanelBuilder legendBuilder = new PanelBuilder(legendLayout);
        legendBuilder.addTitle(BTrek.getRBString("Legend")+":", cc.xy(2,2));
        legendBuilder.add(EffBelow100L, cc.xy(4,2));
        legendBuilder.addLabel("<HTML>"+BTrek.getRBString("OEFBelow100")+"</HTML>", cc.xy(6,2));
        legendBuilder.add(EffAbove100L, cc.xy(8,2));
        legendBuilder.addLabel("<HTML>"+BTrek.getRBString("OEFAbove100")+"</HTML>", cc.xy(10,2));
        legendBuilder.add(closeButton, cc.xy(12,2));
        legendBuilder.getPanel().setBackground(new Color(220,215,200));
        // ---------- assemble all component ----------------
        FormLayout ProdOpEffLayout = new FormLayout("F:P:G,F:P:G",
                                     "P,F:P:G,P,P");
        PanelBuilder ProdOpEffBuilder = new PanelBuilder(ProdOpEffLayout);
        ProdOpEffBuilder.add(designInfoBuilder.getPanel(), cc.xy(1,1));
        ProdOpEffBuilder.add(entireProdOpEffPane, cc.xy(1,2));
        ProdOpEffBuilder.add(legendBuilder.getPanel(), cc.xy(1,3));
        Container contentPane = MainFrame.getContentPane();
        contentPane.add(ProdOpEffBuilder.getPanel());
    }
    // function to retrive, emerge and calculate Emp's average eff% with respective to opcode
    // within the selected designcode
    private void retriveNCalOpEff(){
        empOpVec.clear();
        String Mono="",color="",size="";
        String combinesize="";
        if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
            combinesize= sizeTxt.getText();
        else
            combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
        try{
            Vector resultSet = null;
            if(MOTxt.getText().equals(" - ")){
                Mono="%";
            }else{
                Mono=MOTxt.getText();
            }
            if(colorTxt.getText().equals(" - ")){
                color="%";
            }else{
                color=colorTxt.getText();
            }
            if(sizeTxt.getText().equals(" - ")){
                size="%";
            }else{
                size=combinesize;//sizeTxt.getText();
            }
            if(designCodeValue == null){
                psViewEmpOpEffQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
                psViewEmpOpEffQuery.setString(2, BTrek.getProductionLine());
                psViewEmpOpEffQuery.setString(3, Mono);
                psViewEmpOpEffQuery.setString(6, designCodeTxt.getText());
                psViewEmpOpEffQuery.setString(4, color);
                psViewEmpOpEffQuery.setString(5, size);
                psViewEmpOpEffQuery.setString(7, shiftValue);
                psViewEmpOpEffQuery.setString(8, OpCodeTxt.getText());
                resultSet = BTrek.getDB().preQueryToVector(psViewEmpOpEffQuery);
            }
            else{
                psViewEmpOpEffQueryByDesign.setDate(1, BTrek.getWorkShift().getCurWkDate());
                psViewEmpOpEffQueryByDesign.setString(2, BTrek.getProductionLine());
                psViewEmpOpEffQueryByDesign.setString(3, Mono);
                psViewEmpOpEffQueryByDesign.setString(6, designCodeTxt.getText());
                psViewEmpOpEffQueryByDesign.setString(4, color);
                psViewEmpOpEffQueryByDesign.setString(5, size);
                psViewEmpOpEffQueryByDesign.setString(7, shiftValue);
                psViewEmpOpEffQueryByDesign.setString(8, OpCodeTxt.getText());

                resultSet = BTrek.getDB().preQueryToVector(psViewEmpOpEffQueryByDesign);
            }
            combineDataVector(empOpVec, resultSet);
            //get EmpName and Calculate the Efficiency
            for(int i=0; i < empOpVec.size(); i++){
                Vector empOpRow = (Vector)empOpVec.elementAt(i);
                String empIDValue = empOpRow.elementAt(0).toString();
                psGetEmpName.setString(1,empIDValue);
                Vector empNameVec = BTrek.getMasterDB().preQueryToVector(psGetEmpName);
                //test to find the station number
                psGetStation.setString(1,BTrek.getProductionLine());
                psGetStation.setString(2,empIDValue);
                Vector stationVec = BTrek.getDB().preQueryToVector(psGetStation);
                String empNameValue = "";
                if(empNameVec != null){
                    if(empNameVec.size() != 0){
                        empNameValue = empNameVec.elementAt(0).toString();
                    }
                }
                int amtProd = Integer.parseInt(empOpRow.elementAt(2).toString());
                float normTimeWork = Float.parseFloat(empOpRow.elementAt(3).toString()); //Yuha 21 03 24
                //Float avgProdRateValue = new Float(empOpRow.elementAt(1).toString()); //prod rate per hour //Comment by Yuha
                 Float avgProdRateValue = new Float(amtProd*60/normTimeWork);  //Yuha 21 03 24
//                avgProdRateValue=avgProdRateValue/60;
//                if(avgProdRateValue>=3600)
//                    avgProdRateValue=avgProdRateValue/3600;
                float AvgEff = (avgProdRateValue.floatValue() * 100)/StdProdRatePerHour;
                //get duration time
                int shiftDueDuration = BTrek.getWorkShift().getShiftDueDuration();
                int projProd = Math.round( (((float)shiftDueDuration)/60) * avgProdRateValue.floatValue());
                int totalProj = amtProd + projProd;
                //remove old value and add new value;
                empOpRow.clear();
                empOpRow.add(empIDValue);
                empOpRow.add(empNameValue);
                empOpRow.add(BTrek.getDecimalConvert().MoneyDecimal(avgProdRateValue.floatValue()));
                empOpRow.add(new Integer(amtProd)); //amtProd
                empOpRow.add(new Integer(projProd)); //projProd
                empOpRow.add(new Integer(totalProj)); //totalProd
                empOpRow.add(BTrek.getDecimalConvert().MoneyDecimal(AvgEff));
                empOpRow.add(BTrek.getRBString("ProdEDP"));
                empOpRow.add(BTrek.getRBString("TCgraphHD"));
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(MainFrame, "ProdOpEff: retriveNCalOpEff()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    }

    // function to combine VecB to VecA, combine if the same EMPID, else insert if it is new EMP
    private void combineDataVector(Vector AVec, Vector BVec){
        // combining the values
        int A_Count = 0; //use to keep track of how many VecA row is compared
        int A_Index = 0; //use to keep track of inserting index in VecA
        int B_Index = 0; //use to keep track of the row of VecB is used for comparing
        int AVecSize = 0;
        int BVecSize = 0;
        String AEmpID = null;
        String BEmpID = null;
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
                        Vector BRow = (Vector)BVec.elementAt(B_Index);
                        Vector newRowVec = new Vector();
                        //create new Row from BVec row and insert into AVec
                        for(int k=0; k < BRow.size(); k++){
                            newRowVec.add(BRow.elementAt(k));
                        }
                        AVec.addElement(newRowVec); //insert new row
                    }
                    else{
                        boolean downSearchFlag = true;
                        Vector BRow = (Vector)BVec.elementAt(B_Index);
                        BEmpID = BRow.elementAt(0).toString(); //empID
                        while(downSearchFlag){
                            if(A_Count >= AVecSize){
                                //if the AVec as reach the end, just insert into the last row
                                Vector newRowVec = new Vector();
                                //create new Row from result set row and insert into AVec
                                for(int k=0; k < BRow.size(); k++){
                                    newRowVec.add(BRow.elementAt(k));
                                }
                                AVec.addElement(newRowVec); //insert new row
                                downSearchFlag = false; //stop downSearchLoop
                            }
                            else{
                                //haven't reach the end of the AVec
                                //check if the result opcode is smaller, same or larger
                                Vector ARow = (Vector)AVec.elementAt(A_Index);
                                AEmpID = ARow.elementAt(0).toString(); //EmpID
                                //System.out.println("---------------------------------------------\n"+
                                //		   "Comparison: BVec:"+BEmpID+" ThruPut:"+AEmpID);

                                //if smaller, insert new row into AVec at A_Index
                                //and then increase the A_Index by 1, and stop down search
                                if(BEmpID.compareTo(AEmpID) < 0){
                                    downSearchFlag = false; //stop downSearchLoop

                                    Vector newRowVec = new Vector();

                                    //create new Row from result set row and insert into AVec
                                    for(int k=0; k < BRow.size(); k++){
                                        newRowVec.add(BRow.elementAt(k));
                                    }
                                    //System.out.println("BVec smaller, add at T_index["+A_Index+"]: "+newRowVec);
                                    AVec.insertElementAt(newRowVec, A_Index); //insert new row
                                    A_Index++;
                                }
                                //if the same, merge them together, increase A_Index & A_Count and stop down search
                                else if(BEmpID.compareTo(AEmpID) == 0){
                                    downSearchFlag = false; //stop downSearchLoop

                                    //merging the BVec value with the AValue
                                    for(int k=1; k < BRow.size(); k++){
                                        if(k==1){
                                            float A_AvgProdRate = Float.parseFloat(ARow.elementAt(k).toString());
                                            float B_AvgProdRate = Float.parseFloat(BRow.elementAt(k).toString());
                                            A_AvgProdRate = (A_AvgProdRate+B_AvgProdRate)/2; //new avg
                                            ARow.setElementAt(new Float(A_AvgProdRate),k);
                                        }
                                    }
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
            JOptionPane.showMessageDialog(null, "CurProd: generateThruPutData() - "+
                                          "combine data.\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void displayTable(){
        retriveNCalOpEff();
        countEmp=empOpVec.size();
        ProdOpEffTableModel = new MyTableModel(empOpVec, colNameVec);
        ProdOpEffTableModel.setStartEditColumn(4);
        ProdOpEffTable.setModel(ProdOpEffTableModel);
        ProdOpEffTable.getTableHeader().setReorderingAllowed(false);
        //set new render for button
        ProdOpEffTable.getColumn(BTrek.getRBString("OEFView")).setCellRenderer(new ButtonRenderer());
        ProdOpEffTable.getColumn(BTrek.getRBString("OEFView")).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        ProdOpEffTable.getColumn(BTrek.getRBString("TCgraphHD")).setCellRenderer(new ButtonRenderer());
        ProdOpEffTable.getColumn(BTrek.getRBString("TCgraphHD")).setCellEditor(new ButtonHourlyView(new JCheckBox()));
        
        TableColumnModel tcm = ProdOpEffTable.getColumnModel();
        TableColumn tc = tcm.getColumn(2);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cell);
        tc = tcm.getColumn(4);
        cell = new DefaultTableCellRenderer();
        cell.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cell);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {60,120,60,60,60,60,60,60,60};
        for(int i=0; i < widthSize.length; i++){
            column = ProdOpEffTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
        // ----------- creating graph ---------------------
        if(chartPane != null){
            ProdOpEffGraphPane.remove(chartPane); // remove old component
        }
        ProdOpEffGraphPane.add(createOpEffGraph(), BorderLayout.NORTH);
        ProdOpEffGraphPane.updateUI();
    }

    private JPanel createOpEffGraph(){
        int totalRow = ProdOpEffTable.getRowCount();
        int tableRowHeight = ProdOpEffTable.getRowHeight();
        chartHeight = (tableRowHeight * totalRow);
        CategoryDataset dataset = createOpEffDataset();
        JFreeChart chart = createOpEffChart(dataset);
        // add the chart to a panel...
        chartPane = new ChartPanel(chart);
        chartPane.setPreferredSize(new java.awt.Dimension(chartWidth, chartHeight));
        // set background color
        Color darkGreenColor = new Color(44,124,25);
        Color darkBlueColor = new Color(51,107,196);
        CategoryPlot plot = chart.getCategoryPlot();
        int gradientWidth = chartWidth + 50;
        Paint p = new GradientPaint(0, 0, Color.white, gradientWidth, 0, Color.white);
        plot.setBackgroundPaint(p);
        return chartPane;
    }
    /**
     * Returns a sample dataset.
     *
     * @return The dataset.
     */
    private CategoryDataset createOpEffDataset() {
        maxValue = 0;
        allAbove100 = true;
        allBelow100 = true;
        aboveFirst = false;
        belowFirst = false;
        // row keys...
        String series1 = BTrek.getRBString("OEFB100");
        String series2 = BTrek.getRBString("OEFA100");
        // column keys...
        int totalRow = ProdOpEffTable.getRowCount();
        int effCol = 6;
        int empIDCol = 0;
        // create the dataset...
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String category = null;
        double effValue = 0;
        try{
            for(int i = 0; i < totalRow; i++){
                category = ProdOpEffTable.getValueAt(i, empIDCol).toString();
                effValue = Double.parseDouble(ProdOpEffTable.getValueAt(i, effCol).toString());
                if(effValue < 100){
                    dataset.addValue(effValue, series1, category); //actual production
                    allAbove100 = false;
                    if(i==0){
                        belowFirst = true;
                    }
                }
                else{
                    dataset.addValue(effValue, series2, category); //actual production
                    allBelow100 = false;
                    if(i==0){
                        aboveFirst = true;
                    }
                }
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
    private JFreeChart createOpEffChart(CategoryDataset dataset) {
        // create the chart...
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
        // disable bar outlines...
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        ValueAxis value_axis = plot.getRangeAxis();
        CategoryAxis cat_axis = plot.getDomainAxis();
        value_axis.setTickLabelsVisible(false);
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
        // ------- set the new range if the target is bigger than the combine value
        // set up gradient paints for series...
        Color grp0Color = null;
        Color grp1Color = null;
        Color grp2Color = null;
        Color belowStdColor = Color.RED;
        Color aboveStdColor = Color.GREEN;
        Color unusedColor = Color.GRAY;
        if(allAbove100){
            grp0Color = aboveStdColor;
            grp1Color = unusedColor;
        }
        else if(allBelow100){
            grp0Color = belowStdColor;
            grp1Color = unusedColor;
        }
        else if(aboveFirst){
            grp0Color = aboveStdColor;
            grp1Color = belowStdColor;
        }
        else if(belowFirst){
            grp0Color = belowStdColor;
            grp1Color = aboveStdColor;
        }
        else {
            grp0Color = belowStdColor;
            grp1Color = aboveStdColor;
        }
        GradientPaint gp0 = new GradientPaint(
                                0.0f, 0.0f, grp0Color,
                                0.0f, 0.0f, grp0Color
                            );
        GradientPaint gp1 = new GradientPaint(
                                0.0f, 0.0f, grp1Color,
                                0.0f, 0.0f, grp1Color
                            );
        renderer.setSeriesPaint(0, gp0);
        renderer.setSeriesPaint(1, gp1);
        return chart;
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
        MainFrame.setVisible(false);
    }

    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/

    public void showFrame(){
        displayTable();
        //call the generic show()
        MainFrame.show();
        if(MainFrame.getState() == Frame.ICONIFIED){
            MainFrame.setState(Frame.NORMAL);
        }
        MainFrame.toFront();
    }

    public void setData(String OpCode, String MONo, String designCode, String designDesc,
                        String color, Color RGBColor, String size,
                        String prodID, String shift, String prodStatus,String prodTarget,String setid,String setsizeid,String dsn){
        prTarget=prodTarget;
        OpCodeTxt.setText(OpCode);
        prodIDValue = prodID;
        //if view by design, set designValue
        if(MONo.equals(" - ")){
            designCodeValue = designCode;
        }
        else{
            designCodeValue = null;
        }
        if(shift.equals("%")){
             shiftValue = shift;
        }else{
            shiftValue = shift+"%";
        }
        MOTxt.setText(MONo);
        designCodeTxt.setText(designCode);
        designDescTxt.setText(designDesc);
        colorTxt.setText(color);
        RGBL.setBackground(RGBColor);
        sizeTxt.setText(size);
        setIDTxt.setText(setid);
        setsizeTxt.setText(setsizeid);
        dsnTxt.setText(dsn);
        try{
            psGetOpDescNSAM.setString(1, OpCode);
            Vector DescNSAMVec = BTrek.getMasterDB().preQueryToVector(psGetOpDescNSAM);
            OpDescTxt.setText(((Vector)DescNSAMVec.elementAt(0)).elementAt(0).toString());
            float SAMTime = Float.parseFloat(((Vector)DescNSAMVec.elementAt(0)).elementAt(1).toString());
            StdProdRatePerHour = 60/SAMTime;
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(MainFrame,"ProdOpEff: setData()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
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
            Logger.getLogger(ProdOpEff.class.getName()).log(Level.SEVERE, null, ex);
        }
          
            setIconImage(icon);
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
    //subclass ButtonEditor
    /**
     * @version 1.0 11/09/98
     */
     public class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String    label;
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e) {
                                             BTrek.getProdBalance().displayThruPut();
                                             fireEditingStopped();
                                             int selRow = ProdOpEffTable.getSelectedRow();
                                             String combinesize="";
                                            if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
                                                combinesize= sizeTxt.getText();
                                            else
                                                combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                                             String Prodid=MOTxt.getText()+colorTxt.getText()+combinesize;//sizeTxt.getText();
                                           
                                             EDPFrame.setData(ProdOpEffTable.getValueAt(selRow,0).toString(),
                                                              ProdOpEffTable.getValueAt(selRow,1).toString(),
                                                              Prodid, MOTxt.getText(), sizeTxt.getText(), 
                                                              colorTxt.getText(), designCodeTxt.getText(),setIDTxt.getText(),setsizeTxt.getText(),dsnTxt.getText());
                                             
                                             displayTable();//by seema
                                             EDPFrame.showFrame();
                                         }
                                     });
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            if (isSelected) {
                button.setForeground(table.getSelectionForeground());
                button.setBackground(table.getSelectionBackground());
            } else{
                button.setForeground(table.getForeground());
                button.setBackground(table.getBackground());
            }
            label = (value ==null) ? "" : value.toString();
            button.setText( label );
            return button;
        }
        
        public Object getCellEditorValue() {
            return new String( label ) ;
        }
        
        public boolean stopCellEditing() {
            return super.stopCellEditing();
        }
        
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }
    
    public class ButtonHourlyView extends DefaultCellEditor {
        protected JButton button_h;
        private String    label_h;
        public ButtonHourlyView(JCheckBox checkBox) {
            super(checkBox);
            button_h = new JButton();
            button_h.setOpaque(true);
            button_h.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e) {

                                             BTrek.getProdBalance().displayThruPut();
                                             
                                             int target =  Integer.parseInt(prTarget);
                                             int empTarget= target/countEmp;
                                             fireEditingStopped();
                                             int selRow = ProdOpEffTable.getSelectedRow();
                                             //String Prodid=MOTxt.getText()+colorTxt.getText()+sizeTxt.getText();
                                           
                                             BTrek.getEveryHourEmpProd().setData_Emp(OpCodeTxt.getText(), //EMPID
                                                        MOTxt.getText(),
                                                        designCodeTxt.getText(),
                                                        designDescTxt.getText(),
                                                        colorTxt.getText(),
                                                        RGBL.getBackground(),
                                                        sizeTxt.getText(),String.valueOf(empTarget) ,
                                                        BTrek.getWorkShift().getCurWkDate(), BTrek.getWorkShift().getCurWkDate(),
                                                        ProdOpEffTable.getValueAt(selRow,0).toString(), 
                                                        ProdOpEffTable.getValueAt(selRow,1).toString(),setIDTxt.getText(),setsizeTxt.getText(),dsnTxt.getText()); 
                                            
                                             displayTable();//by seema
                                             BTrek.getEveryHourEmpProd().showFrame();
                                             
//                                           EDPFrame.setData(ProdOpEffTable.getValueAt(selRow,0).toString(),
//                                                              ProdOpEffTable.getValueAt(selRow,1).toString(),
//                                                              Prodid, MOTxt.getText(), sizeTxt.getText(), 
//                                                              colorTxt.getText(), designCodeTxt.getText());
                                             
//                                           EDPFrame.showFrame();
                                         }
                                     });
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            if (isSelected) {
                button_h.setForeground(table.getSelectionForeground());
                button_h.setBackground(table.getSelectionBackground());
            } else{
                button_h.setForeground(table.getForeground());
                button_h.setBackground(table.getBackground());
            }
            label_h = (value ==null) ? "" : value.toString();
            button_h.setText( label_h );
            return button_h;
        }
        
        public Object getCellEditorValue() {
            return new String( label_h ) ;
        }
        
        public boolean stopCellEditing() {
            return super.stopCellEditing();
        }
        
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }
    /**
     * @version 1.0 11/09/98
     */
    public class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int column) {
            if (isSelected) {
                setForeground(table.getSelectionForeground());
                setBackground(table.getSelectionBackground());
            } else{
                setForeground(table.getForeground());
                setBackground(UIManager.getColor("Button.background"));
            }
            setText( (value ==null) ? "" : value.toString() );
            return this;
        }
    }
      public class ButtonRenderer_H extends JButton implements TableCellRenderer {
        public ButtonRenderer_H() {
            setOpaque(true);
        }
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int column) {
            if (isSelected) {
                setForeground(table.getSelectionForeground());
                setBackground(table.getSelectionBackground());
            } else{
                setForeground(table.getForeground());
                setBackground(UIManager.getColor("Button.background"));
            }
            setText( (value ==null) ? "" : value.toString() );
            return this;
        }
    }
}

