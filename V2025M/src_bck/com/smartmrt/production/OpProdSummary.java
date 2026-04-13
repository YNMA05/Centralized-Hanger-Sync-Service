// $Id: OpProdSummary.java,v 1.5 2006/02/06 01:46:19 Singapore Machinery Exp $
//CLIENT GUI MODIFY ON 2012/09/13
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
import com.jgoodies.forms.factories.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class OpProdSummary extends JFrame
            implements ActionListener, WindowListener
{
    JFrame MainFrame;
    EmpProd empProdFrame;
    static int tableWidth = 700;
    static int tableHeight = 150;
    Vector colNameVec = new Vector();
    Vector empOpVec = new Vector();
    JTextField OpCodeTxt, OpDescTxt;
    JTable OpProdSummaryTable;    
    MyTableModel OpProdSummaryTableModel;
    JScrollPane OpProdSummaryTableSclPane;
    JButton closeButton;
    float StdProdRatePerHour = 0;
    public static Vector designCodeVec; //store the list of designCode selected to calculate the opEff
    public static Vector MONOColSize_Vec;    //MONOColSizeVec list to calculate the opEff
    Vector prodDateVec; //store the date list for which is support to calculate
    String shiftNum,designDesc;
    Color RGBColor;
    boolean hrlyData;
    public static int countEmp;
    int prTarget;
    String desgCode;
    java.util.Date  StartTime, EndTime,bundleStartDt,bundleEndDt;
    
    String viewEmpOpEffQuery = "SELECT EmpID, SUM(PieceCnt), "+//ProdRatePerHour
                               "SUM(WorkDuration) "+ //workduration is in second
                               "FROM CLIENTDB.DBO.PREV_EWL E INNER JOIN ONLINEBTREKDB.DBO.PRODUCTION P ON"+
                               " E.CurWkDate >= ? AND E.CurWkDate < ? AND E.ProdLine=? AND "+
                               "E.Shift like ? AND E.OpCode=? AND " +
                               "P.MONO like ? AND P.Designcolor like ? AND P.designsize like ? AND "+
                               "E.PieceCnt > 0 AND "+
                               "P.prodid = E.prodid "+   
                               "GROUP BY E.EmpID";
    
    String viewEmpOpEffQueryByDesign = "SELECT EmpID, SUM(PieceCnt), "+
                                       "SUM(WorkDuration) "+ //workduration is in second
                                       "FROM PREV_EWL "+
                                       "WHERE CurWkDate >= ? AND CurWkDate < ? AND ProdLine=? AND "+
                                       "Shift like ? AND OpCode=? AND DesignCode=? AND PieceCnt > 0 "+
                                       "GROUP BY EmpID";

    String getSAM = "SELECT CAST(SAM AS FLOAT) FROM Operation WHERE OpCode=?";
    
    String getEmpName = "SELECT FirstName ++ ' ' ++ LastName FROM emp WHERE EmpID=?";

    static PreparedStatement psViewEmpOpEffQuery;
    static PreparedStatement psViewEmpOpEffQueryByDesign;
    static PreparedStatement psGetSAM;
    static PreparedStatement psGetEmpName;
    //constructor

    public OpProdSummary(){
        super(BTrek.getRBString("OESFrameTitle"));
        
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        MainFrame = this;

        initVar();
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

        empProdFrame = new EmpProd();
    }
    /********************************************************
     * initialise local variables
     ********************************************************/
    private void initVar(){
        colNameVec.add(BTrek.getRBString("TCELEmpID"));
        colNameVec.add(BTrek.getRBString("TCELEmpName"));
        colNameVec.add(BTrek.getRBString("TCProdAvgUnitHr"));
        colNameVec.add(BTrek.getRBString("TCProdAmtProd"));
        colNameVec.add(BTrek.getRBString("TCOEFAvgEff"));
        colNameVec.add(BTrek.getRBString("TCViewDetailsButton"));
        colNameVec.add(BTrek.getRBString("TCgraphHD"));
        //execute the prestatement
        try{
            psViewEmpOpEffQuery = BTrek.getDB().getPreStat(viewEmpOpEffQuery);
            psViewEmpOpEffQueryByDesign = BTrek.getDB().getPreStat(viewEmpOpEffQueryByDesign);
            psGetSAM = BTrek.getMasterDB().getPreStat(getSAM);
            psGetEmpName = BTrek.getMasterDB().getPreStat(getEmpName);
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

        FormLayout OpLayout = new FormLayout("P, 4dlu, 80dlu, 2dlu, 150dlu",
                                             "P");
        PanelBuilder OpBuilder = new PanelBuilder(OpLayout);
        CellConstraints cc = new CellConstraints();
        OpBuilder.setDefaultDialogBorder();
        OpBuilder.addLabel(BTrek.getRBString("ODBOpCodeNDesc"), cc.xy(1,1));
        OpBuilder.add(OpCodeTxt, cc.xy(3,1));
        OpBuilder.add(OpDescTxt, cc.xy(5,1));
        OpBuilder.getPanel().setBackground(new Color(220,215,200));
        // --------- building Material part table ---------------
        OpProdSummaryTable = new JTable();
        OpProdSummaryTableSclPane = new JScrollPane(OpProdSummaryTable);
        OpProdSummaryTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        OpProdSummaryTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        OpProdSummaryTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                            Color.LIGHT_GRAY));
        OpProdSummaryTableSclPane.getViewport().setBackground(Color.WHITE);
        // --------- building close button ---------------
        EmptyBorder defaultBorder = new EmptyBorder(5,5,5,5);
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        JPanel closeButtonBar = ButtonBarFactory.buildRightAlignedBar(closeButton);
        closeButtonBar.setBorder(defaultBorder);
        // ---------- assemble all component ----------------
        FormLayout OpProdSummaryLayout = new FormLayout("F:P:G",
                                         "P,F:P:G,P");
        PanelBuilder OpProdSummaryBuilder = new PanelBuilder(OpProdSummaryLayout);
        OpProdSummaryBuilder.add(OpBuilder.getPanel(), cc.xy(1,1));
        OpProdSummaryBuilder.add(OpProdSummaryTableSclPane, cc.xy(1,2));
        OpProdSummaryBuilder.add(closeButtonBar, cc.xy(1,3));
        Container contentPane = MainFrame.getContentPane();
        contentPane.add(OpProdSummaryBuilder.getPanel());
    }
    // function to retrive, emerge and calculate Emp's average eff% with respective to opcode
    // within the selected designcode
    private void retriveNCalOpEff(){
        empOpVec.clear();
        try{
            //retrive prod rate data from database
            if(designCodeVec.isEmpty()){
                psViewEmpOpEffQuery.setString(3, BTrek.getProductionLine());          //ProdLine
                psViewEmpOpEffQuery.setString(4, shiftNum);  //Shift
                psViewEmpOpEffQuery.setString(5, OpCodeTxt.getText());                //OpCode
            }
            else{
                psViewEmpOpEffQueryByDesign.setString(3, BTrek.getProductionLine());          //ProdLine
                psViewEmpOpEffQueryByDesign.setString(4, shiftNum);  //Shift
                psViewEmpOpEffQueryByDesign.setString(5, OpCodeTxt.getText());                //OpCode
            }
            java.util.Date startDate = null;
            java.util.Date endDate = null;
            GregorianCalendar calTmp = new GregorianCalendar();

            for(int k = 0; k < prodDateVec.size(); k++){
                Vector curRow = (Vector)prodDateVec.elementAt(k);
                startDate = (java.util.Date)curRow.elementAt(0);
                endDate = (java.util.Date)curRow.elementAt(1);

                calTmp.setTime(endDate);
                calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
                endDate = calTmp.getTime();
                
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year eg.2013
                String mm= d.substring(5, 7); 
                String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";

                if(designCodeVec.size()== 0){
                    psViewEmpOpEffQuery.setDate(1, new java.sql.Date(startDate.getTime()));  //CurWkDate
                    psViewEmpOpEffQuery.setDate(2, new java.sql.Date(endDate.getTime()));  //CurWkDate
                    
                    for(int i=0; i < MONOColSize_Vec.size(); i++){
                        String MONOValue = ((Vector)MONOColSize_Vec.elementAt(i)).elementAt(0).toString();
                        String ColorValue = ((Vector)MONOColSize_Vec.elementAt(i)).elementAt(1).toString();
                        String SizeValue = ((Vector)MONOColSize_Vec.elementAt(i)).elementAt(2).toString();
                        String prodid = MONOValue+ColorValue+SizeValue;
                        psViewEmpOpEffQuery.setString(6, MONOValue);  //MO
                        psViewEmpOpEffQuery.setString(7, ColorValue);  //Color
                        psViewEmpOpEffQuery.setString(8, SizeValue);  //size
                        String designCodeValue="";
                        for(int ii=0; ii < designCodeVec.size(); ii++){
                             designCodeValue = designCodeVec.elementAt(i).toString();
                        }
                        Vector resultSet = BTrek.get_empdata().viewbycolor_size_oppEff(filename, startDate,endDate, 
                                MONOValue,ColorValue,SizeValue,OpCodeTxt.getText(),shiftNum);
                        combineDataVector(empOpVec, resultSet);
                    }
                }
                else{
                    psViewEmpOpEffQueryByDesign.setDate(1, new java.sql.Date(startDate.getTime()));  //CurWkDate
                    psViewEmpOpEffQueryByDesign.setDate(2, new java.sql.Date(endDate.getTime()));  //CurWkDate
                  
                    for(int i=0; i < designCodeVec.size(); i++){
                        String designCodeValue = designCodeVec.elementAt(i).toString();
                        psViewEmpOpEffQueryByDesign.setString(6, designCodeValue);  //designCode
                        Vector resultSet = BTrek.get_empdata().viewbydesigncode_oppEff(filename, startDate,endDate, designCodeValue,OpCodeTxt.getText(),shiftNum);
                        combineDataVector(empOpVec, resultSet);
                    }
                }
            }
            //System.out.println(" ---- Final Combine Value: -----\n"+empOpVec);
            //get EmpName and Calculate the Efficiency
            for(int i=0; i < empOpVec.size(); i++){
                Vector empOpRow = (Vector)empOpVec.elementAt(i);
                String empIDValue = empOpRow.elementAt(0).toString();
                psGetEmpName.setString(1,empIDValue);
                Vector empNameVec = BTrek.getMasterDB().preQueryToVector(psGetEmpName);
                String empNameValue = "";
                if(empNameVec != null){
                    if(empNameVec.size() != 0){
                        empNameValue = empNameVec.elementAt(0).toString();
                    }
                }
                //debug
                //System.out.println("empOpRow: "+empOpRow);
                Integer totalProdAmt = new Integer(empOpRow.elementAt(1).toString());
                Integer totalTime = new Integer(empOpRow.elementAt(2).toString());
                if(totalTime<=0)
                    totalTime=3600;
                float ProdRatePerHour = (totalProdAmt.floatValue() * 3600)/totalTime.floatValue(); //get the actual average of the sum

                float AvgEff = (ProdRatePerHour * 100)/StdProdRatePerHour; //calc eff%

                //remove old value and add new value;
                empOpRow.clear();
                empOpRow.add(empIDValue);
                empOpRow.add(empNameValue);
                empOpRow.add(BTrek.getDecimalConvert().PieceRateDecimal(ProdRatePerHour));
                empOpRow.add(totalProdAmt);
                empOpRow.add(BTrek.getDecimalConvert().DecimalLimit(AvgEff,1));
                empOpRow.add(BTrek.getRBString("OESDetails"));
                empOpRow.add(BTrek.getRBString("TCgraphHD"));
            }
            //System.out.println(" ---- Calculated Eff% and Retrive EmpName Value: -----\n"+empOpVec);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(MainFrame, "OpProdSummary: retriveNCalOpEff()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    }
 public Vector retriveNCalOpEffVector(String opcodeValue){
        empOpVec.clear();
        try{
            java.util.Date startDate = null;
            java.util.Date endDate = null;
            GregorianCalendar calTmp = new GregorianCalendar();

            for(int k = 0; k < prodDateVec.size(); k++){
                Vector curRow = (Vector)prodDateVec.elementAt(k);
                startDate = (java.util.Date)curRow.elementAt(0);
                endDate = (java.util.Date)curRow.elementAt(1);

                calTmp.setTime(endDate);
                calTmp.add(Calendar.DAY_OF_MONTH, 1); //roll to the next day to get the correct range
                endDate = calTmp.getTime();
                
                String d = new java.sql.Date(startDate.getTime()).toString();
                String y= d.substring(0, 4);   //get year eg.2013
                String mm= d.substring(5, 7); 
                String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt";

                if(designCodeVec.size()== 0){
                    for(int i=0; i < MONOColSize_Vec.size(); i++){
                        String MONOValue = ((Vector)MONOColSize_Vec.elementAt(i)).elementAt(0).toString();
                        String ColorValue = ((Vector)MONOColSize_Vec.elementAt(i)).elementAt(1).toString();
                        String SizeValue = ((Vector)MONOColSize_Vec.elementAt(i)).elementAt(2).toString();
                        String prodid = MONOValue+ColorValue+SizeValue;
                        String designCodeValue="";
                        for(int ii=0; ii < designCodeVec.size(); ii++){
                             designCodeValue = designCodeVec.elementAt(i).toString();
                        }
                        Vector resultSet = BTrek.get_empdata().viewbycolor_size_oppEff(filename, startDate,endDate, 
                                MONOValue,ColorValue,SizeValue,opcodeValue,shiftNum);
                        combineDataVector(empOpVec, resultSet);
                    }
                }
                else{
                  //  psViewEmpOpEffQueryByDesign.setDate(1, new java.sql.Date(startDate.getTime()));  //CurWkDate
                   // psViewEmpOpEffQueryByDesign.setDate(2, new java.sql.Date(endDate.getTime()));  //CurWkDate
                  
                    for(int i=0; i < designCodeVec.size(); i++){
                        String designCodeValue = designCodeVec.elementAt(i).toString();
                      //  psViewEmpOpEffQueryByDesign.setString(6, designCodeValue);  //designCode
                        Vector resultSet = BTrek.get_empdata().viewbydesigncode_oppEff(filename, startDate,endDate, designCodeValue,OpCodeTxt.getText(),shiftNum);
                        combineDataVector(empOpVec, resultSet);
                    }
                }
            }
            //System.out.println(" ---- Final Combine Value: -----\n"+empOpVec);
            //get EmpName and Calculate the Efficiency
            for(int i=0; i < empOpVec.size(); i++){
                Vector empOpRow = (Vector)empOpVec.elementAt(i);
                String empIDValue = empOpRow.elementAt(0).toString();
                psGetEmpName.setString(1,empIDValue);
                Vector empNameVec = BTrek.getMasterDB().preQueryToVector(psGetEmpName);
                String empNameValue = "";
                if(empNameVec != null){
                    if(empNameVec.size() != 0){
                        empNameValue = empNameVec.elementAt(0).toString();
                    }
                }
                //debug
                //System.out.println("empOpRow: "+empOpRow);
                Integer totalProdAmt = new Integer(empOpRow.elementAt(1).toString());
                Integer totalTime = new Integer(empOpRow.elementAt(2).toString());
                if(totalTime<=0)//seema
                    totalTime=3600;
                float ProdRatePerHour = (totalProdAmt.floatValue() * 3600)/totalTime.floatValue(); //get the actual average of the sum

                float AvgEff = (ProdRatePerHour * 100)/StdProdRatePerHour; //calc eff%

                //remove old value and add new value;
                empOpRow.clear();
                empOpRow.add(empIDValue);
                empOpRow.add(empNameValue);
                empOpRow.add(BTrek.getDecimalConvert().PieceRateDecimal(ProdRatePerHour));
                empOpRow.add(totalProdAmt);
                empOpRow.add(BTrek.getDecimalConvert().DecimalLimit(AvgEff,1));
                empOpRow.add(BTrek.getRBString("OESDetails"));
                empOpRow.add(BTrek.getRBString("TCgraphHD"));
            }
            //System.out.println(" ---- Calculated Eff% and Retrive EmpName Value: -----\n"+empOpVec);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(MainFrame, "OpProdSummary: retriveNCalOpEff()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
        return empOpVec;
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
                        Vector newRowVec1 = new Vector();
                        //create new Row from BVec row and insert into AVec
                        for(int k=0; k < BRow.size(); k++){
                            newRowVec.add(BRow.elementAt(k));
                        }
                         boolean empdupflag=false;
                        for(int kk=0; kk < AVec.size(); kk++){
                             Vector curRow = (Vector)AVec.elementAt(kk);
                             String empid = curRow.elementAt(0).toString();
                             String empid1 = newRowVec.elementAt(0).toString();
                             if(empid.equals(empid1)){
                                newRowVec1.addElement(newRowVec.elementAt(0).toString());
                                newRowVec1.addElement(Integer.parseInt(curRow.elementAt(1).toString())+Integer.parseInt(newRowVec.elementAt(1).toString()));
                                newRowVec1.addElement(Integer.parseInt(curRow.elementAt(2).toString())+Integer.parseInt(newRowVec.elementAt(2).toString()));
                                AVec.setElementAt(newRowVec1,kk);
                                empdupflag=true;
                             }
                        }
                         if(!empdupflag){
                            //System.out.println("AVec empty, insert at the BVec at the end:"+newRowVec);
                            AVec.addElement(newRowVec); //insert new row
                       }
                    }
                    else{
                        boolean downSearchFlag = true;
                        Vector BRow = (Vector)BVec.elementAt(B_Index);
                        BEmpID = BRow.elementAt(0).toString(); //empID
                        while(downSearchFlag){
                            if(A_Count >= AVecSize){
                                //if the AVec as reach the end, just insert into the last row
                                Vector newRowVec = new Vector();
                                Vector newRowVec1 = new Vector();
                                //create new Row from result set row and insert into AVec
                                for(int k=0; k < BRow.size(); k++){
                                    newRowVec.add(BRow.elementAt(k));
                                }
                                 boolean empdupflag=false;
                                for(int kk=0; kk < AVec.size(); kk++){
                                     Vector curRow = (Vector)AVec.elementAt(kk);
                                     String empid = curRow.elementAt(0).toString();
                                     String empid1 = newRowVec.elementAt(0).toString();
                                     if(empid.equals(empid1)){
                                        newRowVec1.addElement(newRowVec.elementAt(0).toString());
                                        newRowVec1.addElement(Integer.parseInt(curRow.elementAt(1).toString())+Integer.parseInt(newRowVec.elementAt(1).toString()));
                                        newRowVec1.addElement(Integer.parseInt(curRow.elementAt(2).toString())+Integer.parseInt(newRowVec.elementAt(2).toString()));
                                        AVec.setElementAt(newRowVec1,kk);
                                        empdupflag=true;
                                     }
                                }
                                if(!empdupflag){
                                     AVec.addElement(newRowVec); //insert new row
                                }
                                //System.out.println("end of AVec, insert at the end:"+newRowVec);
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
                                    Vector newRowVec1 = new Vector();
                                    //create new Row from result set row and insert into AVec
                                    for(int k=0; k < BRow.size(); k++){
                                        newRowVec.add(BRow.elementAt(k));
                                    }
                                    boolean empdupflag=false;
                                    for(int kk=0; kk < AVec.size(); kk++){
                                         Vector curRow = (Vector)AVec.elementAt(kk);
                                         String empid = curRow.elementAt(0).toString();
                                         String empid1 = newRowVec.elementAt(0).toString();
                                         if(empid.equals(empid1)){
                                            newRowVec1.addElement(newRowVec.elementAt(0).toString());
                                            newRowVec1.addElement(Integer.parseInt(curRow.elementAt(1).toString())+Integer.parseInt(newRowVec.elementAt(1).toString()));
                                            newRowVec1.addElement(Integer.parseInt(curRow.elementAt(2).toString())+Integer.parseInt(newRowVec.elementAt(2).toString()));
                                            AVec.setElementAt(newRowVec1,kk);
                                            empdupflag=true;
                                         }
                                    }
                                    //System.out.println("BVec smaller, add at T_index["+A_Index+"]: "+newRowVec);
                                    if(!empdupflag){
                                        AVec.insertElementAt(newRowVec, A_Index); //insert new row
                                        A_Index++;
                                    }
                                }
                                //if the same, merge them together, increase A_Index & A_Count and stop down search
                                else if(BEmpID.compareTo(AEmpID) == 0){
                                    downSearchFlag = false; //stop downSearchLoop
                                    //merging the BVec value with the AValue
                                    for(int k=1; k < BRow.size(); k++){
                                        //sum the production amt & the time
                                        if(k==1 || k==2){
                                            int A_prod = Integer.parseInt(ARow.elementAt(k).toString());
                                            int B_prod = Integer.parseInt(BRow.elementAt(k).toString());
                                            ARow.setElementAt(new Integer(A_prod+B_prod),k);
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
        //retrive and calculate the operation efficiency of selected designCode
        retriveNCalOpEff();
        countEmp=empOpVec.size();
        //for debugging
        OpProdSummaryTableModel = new MyTableModel(empOpVec, colNameVec);
        OpProdSummaryTableModel.setStartEditColumn(4);
        OpProdSummaryTable.setModel(OpProdSummaryTableModel);
        OpProdSummaryTable.getTableHeader().setReorderingAllowed(false);

        //set new render for button
        OpProdSummaryTable.getColumn(BTrek.getRBString("TCViewDetailsButton")).setCellRenderer(new ButtonRenderer());
        OpProdSummaryTable.getColumn(BTrek.getRBString("TCViewDetailsButton")).setCellEditor(new ButtonEditor(new JCheckBox()));

        OpProdSummaryTable.getColumn(BTrek.getRBString("TCgraphHD")).setCellRenderer(new hrlyButtonRenderer());
        OpProdSummaryTable.getColumn(BTrek.getRBString("TCgraphHD")).setCellEditor(new ButtonHourlyView(new JCheckBox()));
//        
        
        TableColumnModel tcm = OpProdSummaryTable.getColumnModel();
        TableColumn tc = tcm.getColumn(2);
        DefaultTableCellRenderer cellop = new DefaultTableCellRenderer();
        cellop.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cellop);
        tc = tcm.getColumn(4);
        cellop = new DefaultTableCellRenderer();
        cellop.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cellop);

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {50,200,90,90,90,100,110};
        for(int i=0; i < widthSize.length; i++){
            //System.out.println("inside if statement");
            column = OpProdSummaryTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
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

    public EmpProd getEmpProd(){
            return empProdFrame;
    }

    public void retrieveNRefresh(){
            displayTable();
    }

    public void setData(String OpCode, String OpDesc, Vector designCode, Vector prodID,
                        Vector prodDate, String shift, String prodStatus,String desDesc,Color RGB,boolean hrData,int prodTarget,String desCode, java.util.Date start, java.util.Date end,java.util.Date bStartDate,java.util.Date bEndDate){
        
        OpCodeTxt.setText(OpCode);
        OpDescTxt.setText(OpDesc);
        designCodeVec = designCode;
        MONOColSize_Vec = prodID;
        prodDateVec = prodDate;
        shiftNum = shift;
        hrlyData = hrData;
        designDesc=desDesc;
        RGBColor=RGB;
        prTarget=prodTarget;
        desgCode = desCode;
        StartTime = start;
        EndTime = end;
        bundleStartDt=bStartDate;
        bundleEndDt=bEndDate;
        
        try
        {
            psGetSAM.setString(1, OpCode);
            Vector SAMVec = BTrek.getMasterDB().preQueryToVector(psGetSAM);
            //System.out.println("SAMVec: "+SAMVec);

            if(SAMVec.size()>0)
            {
                float SAMTime = Float.parseFloat(SAMVec.elementAt(0).toString());

                StdProdRatePerHour = 60/SAMTime;
            }
            //System.out.println("StdRatePerHour: "+StdProdRatePerHour);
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
            JOptionPane.showMessageDialog(MainFrame,"OpProdSummary: setData()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    }

    public Vector getTableData(){
            return OpProdSummaryTableModel.getAllData();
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
            Logger.getLogger(OpProdSummary.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");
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
                                             fireEditingStopped();
                                             int selRow = OpProdSummaryTable.getSelectedRow();
                                             empProdFrame.setData(OpProdSummaryTable.getValueAt(selRow,0).toString(),
                                                                  OpProdSummaryTable.getValueAt(selRow,1).toString(),
                                                                  OpCodeTxt.getText(),
                                                                  OpDescTxt.getText(),
                                                                  designCodeVec,
                                                                  MONOColSize_Vec,
                                                                  prodDateVec,
                                                                  shiftNum,
                                                                  "NEW",
                                                                  StdProdRatePerHour);
                                             empProdFrame.showFrame();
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
            if(hrlyData){
            button_h = new JButton();
            button_h.setOpaque(true);
            
            button_h.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e)
                                         {
                                             try {
                                                 String bkProd ="SELECT ARTICLESIZE,SETID,SETSIZE,DESIGNNO,DESIGNID OrderQtty FROM BKProduction WHERE DESIGNSIZE=? ";
                                                 PreparedStatement psbkProd;
                                                 psbkProd= BTrek.getMasterDB().getPreStat(bkProd);
                                                 psbkProd.setString(1, ((Vector)MONOColSize_Vec.elementAt(0)).elementAt(2).toString());
                                                 Vector bkprod=BTrek.getMasterDB().preQueryToVector(psbkProd);
                                                 String combinesize="";
                                                 if(((Vector)bkprod.elementAt(0)).elementAt(1).toString().equals("")&&((Vector)bkprod.elementAt(0)).elementAt(2).toString().equals(""))
                                                     combinesize= ((Vector)MONOColSize_Vec.elementAt(0)).elementAt(2).toString();
                                                 else
                                                     combinesize= ((Vector)bkprod.elementAt(0)).elementAt(1).toString()+((Vector)bkprod.elementAt(0)).elementAt(2).toString()+
                                                             ((Vector)bkprod.elementAt(0)).elementAt(0).toString()+((Vector)bkprod.elementAt(0)).elementAt(3).toString()
                                                             +((Vector)bkprod.elementAt(0)).elementAt(4).toString();
                                                 String MONOValue = ((Vector)MONOColSize_Vec.elementAt(0)).elementAt(0).toString();
                                                 String ColorValue = ((Vector)MONOColSize_Vec.elementAt(0)).elementAt(1).toString();
                                                 String SizeValue = ((Vector)MONOColSize_Vec.elementAt(0)).elementAt(2).toString();
                                                 
                                                 String designCodeValue = desgCode;
                                                 int target =  prTarget;
                                                 int empTarget= target/countEmp;
                                                 fireEditingStopped();
                                                 int selRow = OpProdSummaryTable.getSelectedRow();
                                                 BTrek.getEveryHourEmpProdReport().setData_Emp(OpCodeTxt.getText(), //EMPID
                                                         MONOValue,
                                                         designCodeValue,
                                                         designDesc,
                                                         ColorValue,
                                                         RGBColor,
                                                         ((Vector)bkprod.elementAt(0)).elementAt(0).toString(),String.valueOf(empTarget) ,
                                                         StartTime,EndTime,
                                                         OpProdSummaryTable.getValueAt(selRow,0).toString(), OpProdSummaryTable.getValueAt(selRow,1).toString()
                                                         ,bundleStartDt,bundleEndDt,((Vector)bkprod.elementAt(0)).elementAt(1).toString(),((Vector)bkprod.elementAt(0)).elementAt(2).toString(),
                                                         ((Vector)bkprod.elementAt(0)).elementAt(4).toString());
                                                 BTrek.getEveryHourEmpProdReport().showFrame();
                                             } catch (SQLException ex) {
                                                 Logger.getLogger(OpProdSummary.class.getName()).log(Level.SEVERE, null, ex);
                                             }

                                         }
                                     });
            }
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) 
        {
            if (isSelected) 
            {
                button_h.setForeground(table.getSelectionForeground());
                button_h.setBackground(table.getSelectionBackground());
            } 
            else
            {
                button_h.setForeground(table.getForeground());
                button_h.setBackground(table.getBackground());
            }
            
            label_h = (value == null) ? "" : value.toString();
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
    //subclass ButtonRenderer
    /**
     * @version 1.0 11/09/98
     */
    public class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus,
            int row, int column) 
        {
            if (isSelected)
            {
                setForeground(table.getSelectionForeground());
                setBackground(table.getSelectionBackground());
            } 
            else
            {
                setForeground(table.getForeground());
                setBackground(UIManager.getColor("Button.background"));
            }
            
            setText( (value == null) ? "" : value.toString() );
            
          
            
            return this;
        }
    }
    
        public class hrlyButtonRenderer extends JButton implements TableCellRenderer {
        public hrlyButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus,
            int row, int column) 
        {
            if (isSelected)
            {
                setForeground(table.getSelectionForeground());
                setBackground(table.getSelectionBackground());
            } 
            else
            {
                setForeground(table.getForeground());
                setBackground(UIManager.getColor("Button.background"));
            }
            
            setText( (value == null) ? "" : value.toString() );
            
            if(!hrlyData)
                 setEnabled(false);
            
            return this;
        }
    }
}

