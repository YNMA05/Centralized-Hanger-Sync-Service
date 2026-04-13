
// $Id: OpProdSummary.java,v 1.5 2006/02/06 01:46:19 Singapore Machinery Exp $
//CLIENT GUI MODIFY ON 2012/09/13
/*********************************************************
 * Created by Singapore Machinery
 * Date: 10 OCT 2013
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
import java.io.File;
//import static com.smartmrt.production.EveryHourProd.psseltime;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;


public class EveryHourProdReport extends JFrame
            implements ActionListener, WindowListener
{
    JFrame MainFrame;
    EmpProd empProdFrame;
    static int tableWidth = 600; 
    static int tableHeight = 150;
    Vector colNameVec = new Vector();
    Vector empOpVec = new Vector();
    JTextField OpCodeTxt, OpDescTxt;
    JTable OpProdSummaryTable;    
    MyTableModel OpProdSummaryTableModel;
    JScrollPane OpProdSummaryTableSclPane;
    JButton closeButton,viewButton,printButton;
    JTextField MOTxt, designCodeTxt, designDescTxt, colorTxt, sizeTxt,totalqtytxt,totaleff,setIDTxt,setsizeTxt,dsnTxt;//totalqtylabel,totalefflabel
    JLabel RGBL,totalqtylabel,totalefflabel;
    String designCodeValue; //store designCode to calculate the opEff (if group by design)
    String prodIDValue,Monostr,colorstr,sizestr;

    float StdProdRatePerHour = 0;

    Vector designCodeVec; //store the list of designCode selected to calculate the opEff
    Vector MONOColSize_Vec; //MONOColSizeVec list to calculate the opEff
    Vector prodDateVec; //store the date list for which is support to calculate
    String shiftNum;

    String seltime = "SELECT MIN(STARTTIME) AS STARTTIME  FROM WORKSHIFT ";
    
    String selendtime = "SELECT  MAX(ENDOVERTIME) AS ENDOVERTIME FROM WORKSHIFT WHERE SHIFT LIKE ? ";
    
    String selbundlerecord= "SELECT SUM(PPB) AS PCS FROM BUNDLERECORD WHERE CAST(BundleLogin AS TIME) <= ? "
                          + "AND CAST(BundleLogin AS TIME) >= ? AND CAST(CURWKDATE AS DATE) >= ? AND CAST(CURWKDATE AS DATE) <= ? AND OPCODE= ? AND MONO LIKE ? AND DESIGNCOLOR LIKE ? "
                          + "AND DESIGNSIZE LIKE ? AND DESIGNCODE LIKE ? ";
    
//  String selbundlerecord="SELECT SUM(PPB) AS PCS FROM BUNDLERECORD WHERE CAST(BundleLogin AS TIME) <= ? "
//                          + "AND CAST(BundleLogin AS TIME) >= ? AND CAST(CURWKDATE AS DATE) >= ? AND CAST(CURWKDATE AS DATE) <= ? AND OPCODE= ? AND MONO LIKE ? AND DESIGNCOLOR LIKE ? "
//                          + "AND DESIGNSIZE LIKE ? AND DESIGNCODE LIKE ? AND EMPID=? ";

    String viewEmpOpEffQueryByDesign = "SELECT EmpID, SUM(PieceCnt), "+
                                       "SUM(WorkDuration) "+ //workduration is in second
                                       "FROM PREV_EWL "+
                                       "WHERE CurWkDate >= ? AND CurWkDate < ? AND ProdLine=? AND "+
                                       "Shift like ? AND OpCode=? AND DesignCode=? AND PieceCnt > 0 "+
                                       "GROUP BY EmpID";

    String getSAM = "SELECT CAST(SAM AS FLOAT) FROM Operation WHERE OpCode=?";
    String getEmpName = "SELECT FirstName ++ ' ' ++ LastName FROM emp WHERE EmpID=?";

    static PreparedStatement psseltime,psselendtime,psselbundlerecord;
    static PreparedStatement psViewEmpOpEffQueryByDesign;
    static PreparedStatement psGetSAM;
    static PreparedStatement psGetEmpName;
    String getprodTarget;
    java.util.Date StartTime, EndTime,bStartTime,bEndTime;
    //constructor

    public EveryHourProdReport(){
        super(BTrek.getRBString("MenuProduction")+" "+BTrek.getRBString("TCgraphHD"));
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
        colNameVec.add(BTrek.getRBString("WSTimeTS1"));
        colNameVec.add(BTrek.getRBString("prodQTY"));
        colNameVec.add(BTrek.getRBString("ProdTarget"));
        colNameVec.add(BTrek.getRBString("TCProdEff"));
        //execute the prestatement
        try{
            psseltime = BTrek.getDB().getPreStat(seltime);
            psselendtime=BTrek.getDB().getPreStat(selendtime);
            psselbundlerecord=BTrek.getMasterDB().getPreStat(selbundlerecord);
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
        MOTxt = new JTextField();
        designCodeTxt = new JTextField();
        designDescTxt = new JTextField();
        colorTxt = new JTextField();
        sizeTxt = new JTextField();
        setsizeTxt = new JTextField();
        dsnTxt = new JTextField();
        setIDTxt = new JTextField();
        MOTxt.setEditable(false);
        designCodeTxt.setEditable(false);
        designDescTxt.setEditable(false);
        colorTxt.setEditable(false);
        sizeTxt.setEditable(false);
        setsizeTxt.setEditable(false);
        dsnTxt.setEditable(false);
        setIDTxt.setEditable(false);
        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);
        totalqtytxt = new JTextField();
        totalqtytxt.setEditable(false);       
        totaleff = new JTextField();
        totaleff.setEditable(false);
        totalqtylabel= new JLabel(BTrek.getRBString("ProdTotalAmt"));
      //  totalefflabel= new JLabel(BTrek.getRBString("TCBPrtQTotal")+" "+BTrek.getRBString("TCProdEff"));
        totalefflabel= new JLabel(BTrek.getRBString("SklAvgEff")/*+" "+BTrek.getRBString("TCProdEff")*/);
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);

        FormLayout OpLayout = new FormLayout("5dlu, P, 2dlu, 60dlu, 5dlu, "+ //MO
                                    "R:P, 2dlu, 60dlu, 1dlu,  "+ //design
                                    "P, 2dlu, 60dlu, 1dlu, 12dlu, 5dlu, ", //color
                                     "3dlu:G, P, 1dlu, P, 1dlu, P,1dlu, P,3dlu:G");
        
        PanelBuilder OpBuilder = new PanelBuilder(OpLayout);
        
        CellConstraints cc = new CellConstraints();
        
        OpBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        OpBuilder.add(MOTxt, cc.xy(4,2));
        OpBuilder.addLabel(BTrek.getRBString("DDBDesignCode"), cc.xy(6,2));
        OpBuilder.add(designCodeTxt, cc.xy(8,2));OpBuilder.addLabel(BTrek.getRBString("TDsnColor"), cc.xy(10,2));
        OpBuilder.add(colorTxt, cc.xy(12,2));
        OpBuilder.add(RGBL, cc.xy(14,2));
        OpBuilder.addLabel(BTrek.getRBString("TArticleSize"), cc.xy(6,4));
        OpBuilder.add(sizeTxt, cc.xy(8,4));
        OpBuilder.addLabel(BTrek.getRBString("ProdTarget"), cc.xy(10,4));
        OpBuilder.add(OpDescTxt, cc.xy(12,4));
        OpBuilder.addLabel(BTrek.getRBString("ProdOpCode"), cc.xy(2,4));
        OpBuilder.add(OpCodeTxt, cc.xy(4,4));
        OpBuilder.add(totalqtylabel, cc.xy(2,6));
        OpBuilder.add(totalqtytxt, cc.xy(4,6));
        OpBuilder.add(totalefflabel, cc.xy(6,6));
        OpBuilder.add(totaleff, cc.xy(8,6));
        OpBuilder.add(printButton, cc.xy(14,6));
        OpBuilder.addLabel(BTrek.getRBString("SDBCodeShort"), cc.xy(10,6));//add
        OpBuilder.add(setIDTxt, cc.xy(12,6));
        OpBuilder.addLabel(BTrek.getRBString("SsizeDBCodeShort"), cc.xy(10,8));//add
        OpBuilder.add(setsizeTxt, cc.xy(12,8));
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
       String combinesize="";
        if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
            combinesize= sizeTxt.getText();
        else
            combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
        sizestr = combinesize;
       
       String d = new java.sql.Date(StartTime.getTime()).toString();
       String y= d.substring(0, 4);   //get year eg.2013
       String mm= d.substring(5, 7); //get month eg.09
       String dd= d.substring(8, 10); //get date eg.23
       try
       {
            //retrive prod rate data from database
            //System.out.println(" ---- Calculated Eff% and Retrive EmpName Value: -----\n"+empOpVec);
            SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            java.util.Date current_time = new java.util.Date();
            java.util.Date start_time = new java.util.Date();
            java.util.Date end_time = new java.util.Date();
            String starttime="",endtime="";
            String curshift=String.valueOf(BTrek.getWorkShift().getCurWkShift());
            String[] temp;
            String delimiter = "0";
            temp = curshift.split(delimiter);
            
            int hour_diff;
            boolean bool_hrdiff=false;
            /* print substrings */
            for(int i =0; i < temp.length ; i++)
              System.out.println(temp[i]);
            
//            if(StartTime.equals(BTrek.getWorkShift().getCurWkDate()))
//            {
                psselendtime.setString(1, temp[0]);
                ResultSet rs_endovertime=psselendtime.executeQuery();

                while(rs_endovertime.next()){
                    endtime = rs_endovertime.getString("ENDOVERTIME");
                }rs_endovertime.close();

                ResultSet rs_prodQTY=psseltime.executeQuery();

                while(rs_prodQTY.next()){
                    starttime = rs_prodQTY.getString("STARTTIME");
                }rs_prodQTY.close();

                start_time = sf.parse(starttime);
                if(endtime!=null)
                    end_time = sf.parse(endtime);
                //start_date = sf.parse(StartTime);
                if(StartTime.equals(BTrek.getWorkShift().getCurWkDate()))
                {       
                    current_time=sf.parse(sf.format(current_time.getTime()));
                }
                else
                {
                    current_time = end_time;
                }
                
                hour_diff=current_time.getHours()-start_time.getHours();
                
                if(hour_diff<0)
                {
                hour_diff=(start_time.getHours()-hour_diff)+current_time.getHours()+1;
                bool_hrdiff=true;
                }
//            }
//            else
//            {
//                start_time = bStartTime;
//                end_time = bEndTime;
//                
//                hour_diff = end_time.getHours()-start_time.getHours();
//                
//                if(hour_diff<0)
//                {
//                    hour_diff=(start_time.getHours()-hour_diff)+end_time.getHours()+1;
//                    bool_hrdiff=true;
//                }
//            }
            
          //  int hour_diff = bStartTime.getHours()-bEndTime.getHours();
         //   boolean bool_hrdiff=false;
            
//            if(hour_diff<0){
//                hour_diff=(start_time.getHours()-hour_diff)+current_time.getHours()+1;
//                bool_hrdiff=true;
//            }
            
            int initializehour=start_time.getHours();
            int display_startime=start_time.getHours();
            
            String timedisplay="";int totalprodqty=0;double total_eff=0;
            
            for(int hourcount=0; hourcount < (hour_diff+1); hourcount++)
            {
                int nexthour=initializehour+1;
                
                String nxthourstr="",initialstr="",nxtminstr="";
                
                java.util.Date cur_datenow = new java.util.Date();
                SimpleDateFormat cur_formatter ;
                java.util.Date next_datenow = new java.util.Date();
                SimpleDateFormat next_formatter;
                String cur_dateNow,next_dateNow;
                
                if(StartTime.equals(BTrek.getWorkShift().getCurWkDate()))
                {
                    cur_formatter = new SimpleDateFormat(BTrek.getWorkShift().getCurWkDate()+" "+initializehour+":"+start_time.getMinutes()+":00");
                    next_formatter = new SimpleDateFormat(BTrek.getWorkShift().getCurWkDate()+" "+nexthour+":"+start_time.getMinutes()+":00");

                    if((nexthour<24)&&(bool_hrdiff)){                      
                            cur_dateNow = cur_formatter.format(cur_datenow.getTime());                     
                            next_dateNow = next_formatter.format(next_datenow.getTime());
                    }else{
                        if(nexthour==24){
                            nexthour=0;
                         }
                            cur_dateNow = cur_formatter.format(start_time);
                            next_dateNow = next_formatter.format(end_time);
                    }
                }
                else
                {
                      SimpleDateFormat dateFormat=new SimpleDateFormat("yyyy-MM-dd");
                    
//                    cur_formatter = new SimpleDateFormat(new java.sql.Date(StartTime.getTime())+" "+initializehour+":"+start_time.getMinutes()+":00");
//                    next_formatter = new SimpleDateFormat(new java.sql.Date(StartTime.getTime())+" "+nexthour+":"+start_time.getMinutes()+":00");

                      cur_formatter = new SimpleDateFormat(new java.sql.Date(StartTime.getTime())+" "+initializehour+":00"+":00");
                      next_formatter = new SimpleDateFormat(new java.sql.Date(StartTime.getTime())+" "+nexthour+":00"+":00");
                    
//                    if((nexthour<24)&&(bool_hrdiff)){                      
//                            cur_dateNow = cur_formatter.format(cur_datenow.getTime());                     
//                            next_dateNow = next_formatter.format(next_datenow.getTime());
//                    }else{
                        if(nexthour==24){
                            nexthour=0;
                         }
                            cur_dateNow = cur_formatter.format(start_time);
                            next_dateNow = next_formatter.format(end_time);
                    //}
                }
                
                if(nexthour<10)
                    nxthourstr="0"+nexthour;
                else
                    nxthourstr=String.valueOf(nexthour);
                
                if(initializehour<10)
                    initialstr="0"+initializehour;
                else
                    initialstr=String.valueOf(initializehour);
                
                if(start_time.getMinutes()<10)
                    nxtminstr="0"+start_time.getMinutes();
                else
                    nxtminstr=String.valueOf(start_time.getMinutes());
                
                  timedisplay=initialstr+":"+nxtminstr+" - "+nxthourstr+":"+nxtminstr;
                //  timedisplay=initialstr+":00"+" - "+nxthourstr+":00";
                  initializehour=nexthour;

                  String production_qty;
                
//                psselbundlerecord.setString(1, next_dateNow);
//                psselbundlerecord.setString(2, cur_dateNow);
//                psselbundlerecord.setDate(3, new java.sql.Date(StartTime.getTime()));
//                psselbundlerecord.setDate(4, new java.sql.Date(EndTime.getTime()));
//                psselbundlerecord.setString(5,  OpCodeTxt.getText());//Monostr,colorstr,sizestr
//                psselbundlerecord.setString(6,  Monostr);
//                psselbundlerecord.setString(7,  colorstr);
//                psselbundlerecord.setString(8,  sizestr);
//                psselbundlerecord.setString(9,  designCodeTxt.getText());
               // psselbundlerecord.setString(3, "2013-10-01 00:00:00.0");
                
                
                
//                 fName=y+mm+dd+"PL-"+prodLine+".txt";
//
//                 readFile = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+fName;
//
//                 Vector getProdQty = readCSV.GetProdQuantity(readFile,prodLine,cur_dateNow,next_dateNow,new java.sql.Date(StartTime.getTime()),new java.sql.Date(EndTime.getTime()),OpCodeTxt.getText(),Monostr,colorstr,sizestr,designCodeTxt.getText());
               
               String fName=y+mm+dd; 
                
               //String filename = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+"R_multiple.txt"; 
               String filename = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\"+fName+".txt";
               //Vector bundleLoginVector = BTrek.get_empdata().GetBundleLoginTime(filename,GstartDate,opCode,mono,Color,Size,designCode,shiftNum);
             
               Vector getProdQty = BTrek.get_empdata().GetProdQuantity(filename,BTrek.getProductionLine(),cur_dateNow,next_dateNow,new java.sql.Date(StartTime.getTime()),new java.sql.Date(EndTime.getTime()),OpCodeTxt.getText(),Monostr,colorstr,sizestr,designCodeTxt.getText());
               
              //Vector getProdppQty = BTrek.get_empdata().GetProdppQuantity(filename,BTrek.getProductionLine(),cur_dateNow,next_dateNow,new java.sql.Date(StartTime.getTime()),new java.sql.Date(EndTime.getTime()),OpCodeTxt.getText(),Monostr,colorstr,sizestr,designCodeTxt.getText());
              //ResultSet rs_prodqty=psselbundlerecord.executeQuery();GetProdppQuantity
              //System.out.println(getProdppQty.elementAt(0).toString());
               
               Vector prodqty =new Vector();
                //  while(rs_prodqty.next()){
                 
                 if(getProdQty.size()>0)
                 {
                   // production_qty=rs_prodqty.getString("PCS");
                    production_qty = getProdQty.elementAt(0).toString();
                    
                    if(production_qty==null){
                      production_qty="0";
                    }
                  
                    int shiftDueDuration = BTrek.getShiftTimeMin();
                    int shiftDueDurationHr = shiftDueDuration/60;
                    int target =(Integer.parseInt(getprodTarget)/(hour_diff+1));
                    int eachqty;
                  
                    if(production_qty.equals(""))
                       eachqty =0;
                    else
                       eachqty =Integer.parseInt(production_qty);
                    
                    totalprodqty=totalprodqty+eachqty;
                    
                    float Efficiency=(((float)eachqty)/((float)target))*100; 
                    
                    if(target==0)
                    {
                        Efficiency = 0;
                    }        
                    total_eff=total_eff+Efficiency;
                    prodqty.add(0, timedisplay);
                    prodqty.add(eachqty);
                    prodqty.add(target);
                    prodqty.add(BTrek.getDecimalConvert().DecimalLimit(String.valueOf(Efficiency),0));
                    empOpVec.add(prodqty);
                }
                 
     
               
                }
               // }rs_prodqty.close();
                totalqtytxt.setText(String.valueOf(totalprodqty));
                total_eff = total_eff/(hour_diff+1);//Average efficiency
                totaleff.setText(BTrek.getDecimalConvert().NormalDecimal(String.valueOf(total_eff)));
                OpDescTxt.setText(getprodTarget);
            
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
            JOptionPane.showMessageDialog(MainFrame, "everyHourProd: retriveNCalOpEff()\n"+ex2, BTrek.getRBString("Message"), 1);
       }
    }
    
    private void retriveCalOpEff(){
        if(OpDescTxt.getText()!=""){
            empOpVec.clear();
            try{
                String combinesize="";
            if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
                combinesize= sizeTxt.getText();
            else
                combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
            sizestr = combinesize;
                //retrive prod rate data from database
                //System.out.println(" ---- Calculated Eff% and Retrive EmpName Value: -----\n"+empOpVec);
            SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            java.util.Date current_time = new java.util.Date();
            java.util.Date start_time = new java.util.Date();
            java.util.Date end_time = new java.util.Date();
            
            String starttime="",endtime="";
           // selendtime
            String curshift=String.valueOf(BTrek.getWorkShift().getCurWkShift());
            String[] temp;
            String delimiter = "0";
            temp = curshift.split(delimiter);
            /* print substrings */
            for(int i =0; i < temp.length ; i++)
              System.out.println(temp[i]);
            
            psselendtime.setString(1, temp[0]);
            ResultSet rs_endovertime=psselendtime.executeQuery();
            
            while(rs_endovertime.next()){
                endtime = rs_endovertime.getString("ENDOVERTIME");
            }rs_endovertime.close();
            
            ResultSet rs_prodQTY=psseltime.executeQuery();
            
            while(rs_prodQTY.next()){
                starttime = rs_prodQTY.getString("STARTTIME");
            }rs_prodQTY.close();
            
            start_time = sf.parse(starttime);
            end_time = sf.parse(endtime);
            current_time=sf.parse(sf.format(current_time.getTime()));
            
            int hour_diff=current_time.getHours()-start_time.getHours();
            boolean bool_hrdiff=false;
            
            if(hour_diff<0)
            {
                hour_diff=(start_time.getHours()-hour_diff)+current_time.getHours()+1;
                bool_hrdiff=true;
            }
            
            int initializehour=start_time.getHours();
            String timedisplay="";int totalprodqty=0;
            double total_eff=0;
            
            for(int hourcount=0; hourcount < (hour_diff+1); hourcount++)
            {
                int nexthour=initializehour+1;
                
                String nxthourstr="",initialstr="",nxtminstr="";
                
                java.util.Date cur_datenow = new java.util.Date();
                
                SimpleDateFormat cur_formatter ;
                java.util.Date next_datenow = new java.util.Date();
                
                SimpleDateFormat next_formatter;
                String cur_dateNow,next_dateNow;
                
                if((nexthour<24)&&(bool_hrdiff))
                {
                    cur_formatter = new SimpleDateFormat (BTrek.getWorkShift().getCurWkDate()+" "+initializehour+":"+start_time.getMinutes()+":00");
                    cur_dateNow = cur_formatter.format(cur_datenow.getTime());
                    next_formatter = new SimpleDateFormat (BTrek.getWorkShift().getCurWkDate()+" "+nexthour+":"+start_time.getMinutes()+":00");
                    next_dateNow = next_formatter.format(next_datenow.getTime());
                }
                else
                {
                    if(nexthour==24){
                        nexthour=0;
                     }
                    cur_formatter = new SimpleDateFormat ("yyyy-MM-dd "+initializehour+":"+start_time.getMinutes()+":00");
                    cur_dateNow = cur_formatter.format(cur_datenow.getTime());
                    next_formatter = new SimpleDateFormat ("yyyy-MM-dd "+nexthour+":"+start_time.getMinutes()+":00");
                    next_dateNow = next_formatter.format(next_datenow.getTime());
                }
                
                if(nexthour<10)
                    nxthourstr="0"+nexthour;
                else
                    nxthourstr=String.valueOf(nexthour);
                
                if(initializehour<10)
                    initialstr="0"+initializehour;
                else
                    initialstr=String.valueOf(initializehour);
                
                if(start_time.getMinutes()<10)
                    nxtminstr="0"+start_time.getMinutes();
                else
                    nxtminstr=String.valueOf(start_time.getMinutes());
                
                timedisplay=initialstr+":"+nxtminstr+" - "+nxthourstr+":"+nxtminstr;
                initializehour=nexthour;
                
                String production_qty;

                psselbundlerecord.setString(1, next_dateNow);
                psselbundlerecord.setString(2, cur_dateNow);
                psselbundlerecord.setDate(3, BTrek.getWorkShift().getCurWkDate());
                psselbundlerecord.setString(4,  OpCodeTxt.getText());
                psselbundlerecord.setString(5,  Monostr);
                psselbundlerecord.setString(6,  colorstr);
                psselbundlerecord.setString(7,  sizestr);
                psselbundlerecord.setString(8,  designCodeTxt.getText());

                ResultSet rs_prodqty=psselbundlerecord.executeQuery();
                Vector prodqty = new Vector();

                while(rs_prodqty.next())
                {
                   production_qty=rs_prodqty.getString("PCS");
                   if(production_qty==null){
                       production_qty="0";
                   }
                    int eachqty;

                    if(production_qty.equals(""))
                       eachqty =0;
                    else
                       eachqty =Integer.parseInt(production_qty);

                    totalprodqty=totalprodqty+eachqty;

                    double prodTarget=Integer.parseInt(OpDescTxt.getText());
                    double Efficiency=(eachqty/prodTarget)*100;

                    total_eff=total_eff+Efficiency;
                    prodqty.add(0, timedisplay);
                    prodqty.add(eachqty);
                    prodqty.add(BTrek.getDecimalConvert().NormalDecimal(String.valueOf(Efficiency)));
                    empOpVec.add(prodqty);
                }
                rs_prodqty.close();
                totalqtytxt.setText(String.valueOf(totalprodqty));
                totaleff.setText(BTrek.getDecimalConvert().NormalDecimal(String.valueOf(total_eff)));
              }
            } catch (SQLException sqle) {
                try{
                    String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                    JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                }
            } catch (Exception ex2){
                JOptionPane.showMessageDialog(MainFrame, "everyHourProd: retriveNCalOpEff()\n"+ex2, BTrek.getRBString("Message"), 1);
            }
            OpProdSummaryTableModel = new MyTableModel(empOpVec, colNameVec);
            OpProdSummaryTable.setModel(OpProdSummaryTableModel);
            TableColumnModel tcm = OpProdSummaryTable.getColumnModel();
            TableColumn column = null;
            DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
            int [] widthSize = {50,50,50};
            for(int i=0; i < widthSize.length; i++){
                column = OpProdSummaryTable.getColumnModel().getColumn(i);
                column.setPreferredWidth(widthSize[i]); //sport column is bigger
                if((i==1)||(i==2)){
                       cell.setHorizontalAlignment(SwingConstants.LEFT);
                       column.setCellRenderer((TableCellRenderer)cell);}
            }
        }else{
            JOptionPane.showMessageDialog(MainFrame, "ProTarget is not empty");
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
                        //System.out.println("AVec empty, insert at the BVec at the end:"+newRowVec);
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
                                //System.out.println("end of AVec, insert at the end:"+newRowVec);
                                downSearchFlag = false; //stop downSearchLoop
                            }
                            else{
                                //haven't reach the end of the AVec
                                //check if the result opcode is smaller, same or larger
                                Vector ARow = (Vector)AVec.elementAt(A_Index);
                                AEmpID = ARow.elementAt(0).toString(); //EmpID

                                //System.out.println("---------------------------------------------\n"+
                                //"Comparison: BVec:"+BEmpID+" ThruPut:"+AEmpID);

                                //if smaller, insert new row into AVec at A_Index
                                //and then increase the A_Index by 1, and stop down search
                                if(BEmpID.compareTo(AEmpID) < 0){
                                    downSearchFlag = false; //stop downSearchLoop
                                    Vector newRowVec = new Vector();
                                    //create new Row from result set row and insert into AVec
                                    for(int k=0; k < BRow.size(); k++){
                                        newRowVec.add(BRow.elementAt(k));
                                    }
                                    AVec.insertElementAt(newRowVec, A_Index); //insert new row
                                    A_Index++;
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
        //for debugging
        OpProdSummaryTableModel = new MyTableModel(empOpVec, colNameVec);
        OpProdSummaryTable.setModel(OpProdSummaryTableModel);
        //set new render for button
        TableColumnModel tcm = OpProdSummaryTable.getColumnModel();
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {50,50,50,50};
        for(int i=0; i < widthSize.length; i++){
            column = OpProdSummaryTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
             if((i==1)||(i==2)){
                    cell.setHorizontalAlignment(SwingConstants.LEFT);
                    column.setCellRenderer((TableCellRenderer)cell);}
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
            OpDescTxt.setText("");
            closeFrame();
        }
       if(source == printButton){
           PrintSMRT.printhourlydata(2);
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
        
public void setDataProdReport(String OpCode, String MONo, String designCode, String designDesc,
                        String color, Color RGBColor, String size,
                        String prodID, String shift, String setprodTarget, 
                        java.util.Date start, java.util.Date end,java.util.Date bundleStartTime, java.util.Date bundleEndTime,String setid,String setsizeid,String dsn)
{
        prodIDValue = prodID;
        designCodeValue = designCode;
        StartTime = start;
        EndTime = end;
        bStartTime=bundleStartTime;
        bEndTime=bundleEndTime;
        
        //if view by design, set designValue
        if(MONo.equals(" - ")){
            Monostr="%";
        }
        else{
            Monostr=MONo;
        }
        if(color.equals(" - "))
            colorstr="%";
        else
            colorstr=color;
        
        if(size.equals(" - "))
            sizestr="%";
        else 
            sizestr=size;

        OpCodeTxt.setText(OpCode);
        MOTxt.setText(MONo);
        designCodeTxt.setText(designCode);
        colorTxt.setText(color);
        RGBL.setBackground(RGBColor);
        sizeTxt.setText(size);
        setIDTxt.setText(setid);
        setsizeTxt.setText(setsizeid);
        dsnTxt.setText(dsn);
        getprodTarget=setprodTarget;
  }

  public void setData(String OpCode, String MONo, String designCode, String designDesc,
                      String color, Color RGBColor, String size,
                      String prodID, String shift, String setprodTarget, 
                      java.util.Date start, java.util.Date end)
  {
        prodIDValue = prodID;
        designCodeValue = designCode;
        StartTime = start;
        EndTime = end;
        //if view by design, set designValue
        if(MONo.equals(" - ")){
            Monostr="%";
        }
        else{
            Monostr=MONo;
        }
        if(color.equals(" - "))
            colorstr="%";
        else
            colorstr=color;
        
        if(size.equals(" - "))
            sizestr="%";
        else 
            sizestr=size;

            OpCodeTxt.setText(OpCode);
            MOTxt.setText(MONo);
            designCodeTxt.setText(designCode);
            colorTxt.setText(color);
            RGBL.setBackground(RGBColor);
            sizeTxt.setText(size);
            getprodTarget=setprodTarget;
  }
  
  public void setData_Emp(String OpCode, String MONo, String designCode, String designDesc,
                        String color, Color RGBColor, String size,
                        java.util.Date start, java.util.Date end,
                        String EMPID){
        
        //prodIDValue = prodID;
        designCodeValue = designCode;
        StartTime = start;
        EndTime = end;
        //if view by design, set designValue
        if(MONo.equals(" - ")){
            Monostr="%";
        }
        else{
            Monostr=MONo;
        }
        if(color.equals(" - "))
            colorstr="%";
        else
            colorstr=color;
        
        if(size.equals(" - "))
            sizestr="%";
        else 
            sizestr=size;

            OpCodeTxt.setText(OpCode);
            MOTxt.setText(MONo);
            designCodeTxt.setText(designCode);
            colorTxt.setText(color);
            RGBL.setBackground(RGBColor);
            sizeTxt.setText(size);
            //getprodTarget=setprodTarget;
        }
  
        public Vector getSelProdData(){
		Vector rtnVec = new Vector();
                Vector newRow = new Vector();
                newRow.add(MOTxt.getText()); //MONo
                newRow.add(designCodeTxt.getText()); //Design
                newRow.add(colorTxt.getText()); //color
                newRow.add(sizeTxt.getText()); //size
                newRow.add(setIDTxt.getText()); //size
                newRow.add(setsizeTxt.getText()); //size
                newRow.add(dsnTxt.getText()); //size
                newRow.add(OpCodeTxt.getText()); 
                rtnVec.add(newRow);
               
        return rtnVec;
	}
	public Vector getTableData(){
		return OpProdSummaryTableModel.getAllData();
	}
        public String getMoNO(){
            return MOTxt.getText();
        }
        public String getdesigncode(){
            return designCodeTxt.getText();
        }
        public String getOpCodeTxt(){
            return OpCodeTxt.getText();
        }
        public String getcolorTxt(){
            return colorTxt.getText();
        }
        public String getsizeTxt(){
            return sizeTxt.getText();
        }
        public String gettotalqtytxt(){
            return totalqtytxt.getText();
            //totalqtytxt totaleff
        }
        public String gettotaleff(){
            return totaleff.getText();
        }
        public String getprodTarget(){
            return OpDescTxt.getText();
        }
        public void totalcal(){
            totalqtytxt.getText();
            totaleff.getText();
            OpDescTxt.getText();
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
            Logger.getLogger(EveryHourProd.class.getName()).log(Level.SEVERE, null, ex);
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
    //subclass ButtonRenderer
    /**
     * @version 1.0 11/09/98
     */
   public class ButtonRenderer extends JButton implements TableCellRenderer
   {

        public ButtonRenderer() {
            setOpaque(true);
        }

   public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus,
                int row, int column) 
   {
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

