

/*********************************************************
 * Created by Singapore Machinery
 * Date: July 2004
 *
 * Modified By Su Su
 * Date: 14 Sep 2012
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Display all stationStatus
 *********************************************************/

package com.smartmrt.inspection;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.util.Set.*;
import java.text.*;
import java.sql.*;  //import all the JDBC classes
import java.io.*;
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class BufferStationStatus extends JFrame
            implements ActionListener, MouseListener
{ 
    //internal field
    // ******** GUI variable
    JFrame AllStationStatusFrame;
    OpTable opTabFrame;
    JScrollPane AllStationDBSclPane;
    JTable AllStationDBTable;
    static int AllStationDBTWidth = 1000;
    static int AllStationDBTHeight = 600;
    JButton Click,Lock;
    JButton closeButton, inspEmpButton,ClickButton, CheckHalfFullBtn,deletebutton;
    javax.swing.Timer refreshTimer;
    String returnStnID="";
   // String[] wStationsList;
    String LOOPSTNID="";
    int selectRowFrmTable;
    boolean lock_flag = true;
    JButton refreshProdButton;
    Vector currentLoadInStnVec;
 
  String hangerCntQuery = "select COUNT(HANGERID) as HangerCount from BUFSTNDB where STATIONID=?";
  String pphCnt="select LOADQTY from PRODUCTION where PRODID=?";  
//  String selCurDetails = "SELECT PRODLINE, GETDATE(), SHIFT FROM SETUPDB";
  String clearbufstn = "DELETE FROM BUFSTNDB WHERE STATIONID=? ";
    
//  static PreparedStatement psSelStation;
  static PreparedStatement psHangerCntQuery;
    static PreparedStatement psPPHCnt,psclearbufstn;
    Vector bufferStationColName;
    Vector BufferStationTableVec;

    java.sql.Date curWkDate;
    int prodLine=0;
    int shift=0;
    //constructor
    public BufferStationStatus(){
        super(BTrek.getRBString("SubMBufferStnStatus"));
        AllStationStatusFrame = this;
        initialise();
        // getting curdetails of production line
        //getCurDetails();
        bufferStationColName = new Vector();
        bufferStationColName.add(BTrek.getRBString("TCBSStn"));//0
        bufferStationColName.add(BTrek.getRBString("TCBSDesign"));//1
        bufferStationColName.add(BTrek.getRBString("TCBSTotal"));//2
        bufferStationColName.add(BTrek.getRBString("TCBTOTALHANGER"));//2
        
        application_setting();
        
        createContent();
        pack();
        int frameWidth = AllStationStatusFrame.getWidth();
        int frameHeight = AllStationStatusFrame.getHeight();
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
    private void initialise(){
        try{
          //  psSelCurDetails = BTrek.getDB().getPreStat(selCurDetails);
          //  psSelStation = BTrek.getDB().getPreStat(selStation);
            psHangerCntQuery = BTrek.getMasterDB().getPreStat(hangerCntQuery);
            psPPHCnt= BTrek.getMasterDB().getPreStat(pphCnt);
            psclearbufstn= BTrek.getMasterDB().getPreStat(clearbufstn);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    /*********************************************
     *  Get CurDetails of production Line
     *********************************************/
//    private void getCurDetails()
//    {
//        Vector curVec= new Vector();
//        try{
//            curVec = BTrek.getDB().preQueryToVector(psSelCurDetails);
//        } catch (SQLException sqle) {
//            try{
//                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
//                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
//            } catch (Exception ex){
//                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
//            }
//        }
//        for(int i=0; i<curVec.size(); i++)
//        {
//            prodLine=Integer.parseInt(((Vector)curVec.elementAt(i)).elementAt(0).toString());
//            shift = Integer.parseInt(((Vector)curVec.elementAt(i)).elementAt(2).toString());
//        }
//    }
    /***************************************
     * Creating the components
     ***************************************/
    private void createContent (){
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = AllStationStatusFrame.getContentPane();
        contentPane.add(createAllStationPanel(), BorderLayout.CENTER);
    }
    /***************************************************
     * Creating createAllStationPanel
     ***************************************************/
    private JPanel createAllStationPanel(){
        //create and show database table
        AllStationDBTable = new JTable()
        {
           @Override
           public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
               Component component = super.prepareRenderer(renderer, row, column);
               int rendererWidth = component.getPreferredSize().width;
               TableColumn tableColumn = getColumnModel().getColumn(column);
               tableColumn.setPreferredWidth(Math.max(rendererWidth + getIntercellSpacing().width, tableColumn.getPreferredWidth()));
               return component;
            }
        };     
        AllStationDBTable.setSelectionBackground(new Color(135,206,250));
        AllStationDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        pack();
        
        AllStationDBTable.addMouseListener(this);
        AllStationDBSclPane = new JScrollPane(AllStationDBTable);
        AllStationDBSclPane.setPreferredSize(new Dimension(AllStationDBTWidth,AllStationDBTHeight));
        AllStationDBSclPane.setMinimumSize(new Dimension(AllStationDBTWidth,AllStationDBTHeight));
        AllStationDBSclPane.setBorder(new MatteBorder(0,1,1,1, Color.LIGHT_GRAY));
        AllStationDBSclPane.getViewport().setBackground(Color.WHITE);
        SMCUtility.displaySetting(AllStationDBTable);
        closeButton = createCloseButton();
        inspEmpButton = new JButton(BTrek.getRBString("SubMEmpInsp"));
        inspEmpButton.addActionListener(this);
        CheckHalfFullBtn = new JButton(BTrek.getRBString("CheckStatus"));
        CheckHalfFullBtn.addActionListener(this);
        
        deletebutton =  new JButton(BTrek.getRBString("ClearButton")+" "+BTrek.getRBString("ELStn"));//ELStn
        deletebutton.addActionListener(this);
        //--------------------Refresh Button-------------------//
        //setup refreshing Action
        ActionListener refreshPerformer = new ActionListener() {
                                              public void actionPerformed(ActionEvent evt) {
                                                     update();
                                              }
                                          };
        refreshTimer = new javax.swing.Timer(5000, refreshPerformer);
        //------------ update Button ----------------------------//
        // ----------- create Button Bars -----------------------//
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(deletebutton);
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);
        
        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,5,5,5));
        // --------------- build the entire panel -------------
        FormLayout prodForm = new FormLayout("1dlu, F:P:G, 1dlu",
                                             "1dlu, F:P:G, 0dlu, P, 1dlu");
        CellConstraints cc = new CellConstraints();
        PanelBuilder prodFormBuilder = new PanelBuilder(prodForm);
        prodFormBuilder.add(AllStationDBSclPane, cc.xy(2,2));
        prodFormBuilder.add(buttonBar, cc.xy(2,4));
        JPanel overallPane = new JPanel(new BorderLayout());
        overallPane.add(prodFormBuilder.getPanel(), BorderLayout.CENTER);
        //--------, display the table, set the table config and settings
        displayStation();
        return overallPane;
    }
    /************************************************
     * Display Station								*
     ************************************************/
//      private void displayStationwithallstationjoinstationdb(){
//          Vector finalDisplayVec =new Vector();
//        try{
//            String excludeStn=BTrek.getWorkStation().trim()+","+returnStnID.trim();
//            String WorkStation=BTrek.getWorkStation();
//            
////            String selBufStn="SELECT STATIONID, PRODID, INBUFFPCS,OUTBUFFPCS, DTSTAMP\n" +
////            "FROM BUFSTNDB WHERE STATIONID not in(" +excludeStn
////            + ") ORDER BY CAST(STATIONID AS Numeric(10,0)),PRODID,DTSTAMP";//my original
//            
////             String selBufStn="SELECT STATIONID, PRODID, INBUFFPCS,OUTBUFFPCS, DTSTAMP\n" +
////            "FROM BUFSTNDB WHERE STATIONID not in(" +excludeStn
////            + ") ORDER BY DTSTAMP desc,CAST(STATIONID AS Numeric(10,0)),PRODID";
//            
//              String selBufStn="select s.stationid,b.PRODID, b.INBUFFPCS,b.OUTBUFFPCS, b.DTSTAMP from LOCALBUFDB.dbo.STATIONDB s left outer join\n" +
//                              "BUFSTNDB b on s.STATIONID=b.STATIONID  where s.STATIONID not in("+excludeStn+") ORDER BY DTSTAMP desc,CAST(s.STATIONID AS Numeric(10,0)),PRODID";//susu change
//              
//            PreparedStatement psSelBufStation;
//            psSelBufStation = BTrek.getMasterDB().getPreStat(selBufStn);
//            
//            BufferStationTableVec = BTrek.getMasterDB().preQueryToVector(psSelBufStation);
//            
//            Vector stationNOVec = new Vector();
//            
//            int actualVectorSize=0;
//            for(int i=0;i<BufferStationTableVec.size();i++)
//            {
//                Vector bStationTableVecRow = (Vector)BufferStationTableVec.elementAt(i);
//                stationNOVec.add(bStationTableVecRow.elementAt(0));
//                
//                 if(((Vector)BufferStationTableVec.elementAt(i)).elementAt(1)!=null && ((Vector)BufferStationTableVec.elementAt(i)).elementAt(2) != null
//                        && ((Vector)BufferStationTableVec.elementAt(i)).elementAt(3) != null &&((Vector)BufferStationTableVec.elementAt(i)).elementAt(4) != null)
//                        actualVectorSize++;
//            }
//            Vector distinctStationVec = getData(stationNOVec);
//            Collections.sort(distinctStationVec);
//            
//            for(int i=0;i<distinctStationVec.size();i++)
//            {
//                int cnt=0;int temp=0;
//                String designString="";
//                String stnNo="";
//                
//                if(distinctStationVec.elementAt(i).toString()!=null && !(distinctStationVec.elementAt(i).toString().isEmpty()))
//                  stnNo=distinctStationVec.elementAt(i).toString();
//                
//                int totalPieces=0;
//                int grTotalPieces=0;
//                
//                String curDesignValue = null;
//                String prevDesignValue = null;
//                
//                Vector newRow = null;
//                Vector designVec = new Vector();
//                
//                boolean newProdId=false;
//                for(int j=0;j<BufferStationTableVec.size();j++)
//                {
//                    int bufInPieces,bufOutPieces,balPieces;
//                    bufInPieces=bufOutPieces=balPieces=0;
//
//                    if(((Vector)BufferStationTableVec.elementAt(j)).elementAt(1)==null && ((Vector)BufferStationTableVec.elementAt(j)).elementAt(2)==null
//                        && ((Vector)BufferStationTableVec.elementAt(j)).elementAt(3) == null &&((Vector)BufferStationTableVec.elementAt(j)).elementAt(4) == null)
//                        continue;
//                    
//                    curDesignValue = ((Vector)BufferStationTableVec.elementAt(j)).elementAt(1).toString();
//                    String curStnNo = ((Vector)BufferStationTableVec.elementAt(j)).elementAt(0).toString(); 
//
//                     if((curDesignValue.equals(prevDesignValue) || cnt==0) && stnNo.equals(curStnNo))
//                     {
//                          bufInPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(2).toString());
//                          bufOutPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(3).toString());
//                          balPieces=bufInPieces-bufOutPieces;
//                          grTotalPieces+=balPieces;
//                          totalPieces+=balPieces;
//                          
//                          cnt++;
//                          if(j==actualVectorSize-1)
//                          {
//                              if(temp==0)
//                              {
//                                  if(prevDesignValue==null)
//                                      designString=curDesignValue+"("+grTotalPieces+")";
//                                  else
//                                      designString=prevDesignValue+"("+grTotalPieces+")";
//                              }
//                              else
//                              {
//                                  if(prevDesignValue==null)
//                                     designString=designString+" || "+curDesignValue+"("+grTotalPieces+")";
//                                  else
//                                     designString=designString+" || "+prevDesignValue+"("+grTotalPieces+")";
//                              }
//                          }
//                     }
//                     else if(!curDesignValue.equals(prevDesignValue) && cnt!=0)
//                     {
//                           if(temp==0)
//                                designString=prevDesignValue+"("+grTotalPieces+")";
//                           else
//                                designString=designString+" || "+prevDesignValue+"("+grTotalPieces+")";
//                          newProdId=true;cnt=0; grTotalPieces=0;
//                     }
//                     
//                     if(newProdId && stnNo.equals(curStnNo) && (curDesignValue.equals(prevDesignValue) || cnt==0))
//                     {
//                          bufInPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(2).toString());
//                          bufOutPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(3).toString());
//                          balPieces=bufInPieces-bufOutPieces;
//                          grTotalPieces+=balPieces;
//                          totalPieces+=balPieces;
//                           
//                          if(j==actualVectorSize-1)
//                          {
////                              if(temp==0)
////                                designString=curDesignValue+"("+grTotalPieces+")";
////                              else
//                            designString=designString+" || "+curDesignValue+"("+grTotalPieces+")";
//                          }
//                          cnt++;newProdId=false;temp++;
//                     }
//                     
//                     prevDesignValue = curDesignValue;
//                    
//                     if(!stnNo.equals(curStnNo) && newProdId)
//                     {
//                         break;
//                     }
//                }
//                Vector vecRow = new Vector();
//                vecRow.add(stnNo);
//                vecRow.add(designString);
//                vecRow.add(totalPieces);
//                finalDisplayVec.add(vecRow);
//            }
//        } 
//        catch (SQLException sqle) 
//        {
//            try
//            {
//                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
//                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
//                JOptionPane.showMessageDialog(null,"displayStation sql", BTrek.getRBString("Message"), 1);
//            } catch (Exception ex){
//                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
//                JOptionPane.showMessageDialog(null,"station \n"+sqle, BTrek.getRBString("Message"), 1);
//            }
//        }
//        
//        MyTableModel curTM = new MyTableModel(finalDisplayVec, bufferStationColName, false);
//        AllStationDBTable.setModel(curTM);
//        AllStationDBTable.getTableHeader().setReorderingAllowed(false);
//        
//        //adjust the column width
//        TableColumn column = null;
//        TableColumnModel tcm = AllStationDBTable.getColumnModel();
//        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
//        
//       // color
//        Vector redRowVec = new Vector();
//        Vector emptyRowVec = new Vector();
//        Vector redRowVec1 = new Vector();
//        Vector redRowVec_R= new Vector();
//        Vector redRowVec_B= new Vector();
//        Vector redRowVec_G= new Vector();
//        
//        for(int j=0; j < AllStationDBTable.getRowCount(); j++){
//            
//        AllStationDBTable.setDefaultRenderer(String.class, new RedRowRenderer(redRowVec));
//        AllStationDBTable.setDefaultRenderer(Integer.class, new RedRowRenderer(redRowVec, SwingConstants.CENTER));
//        AllStationDBTable.setDefaultRenderer(String.class, new WhiteRowRenderer(emptyRowVec));
//        AllStationDBTable.setDefaultRenderer(Integer.class, new WhiteRowRenderer(emptyRowVec, SwingConstants.CENTER));
//       
//        int [] widthSize = {70,805,100};
//          
//       for(int i=0; i < widthSize.length; i++){
//            column = AllStationDBTable.getColumnModel().getColumn(i);
//            column.setPreferredWidth(widthSize[i]);
//             if(i==0){
//                column.setCellRenderer(new RedRowRenderer(redRowVec, SwingConstants.CENTER));
//            }
//          }
//        }
//    }
    public int getPPHCnt(String prodId)
    {
        int pCnt=0;
        try
        {
          psPPHCnt.setString(1, prodId);
          ResultSet rs= psPPHCnt.executeQuery(); 
          while(rs.next()){
               pCnt = rs.getInt("LOADQTY");
          }rs.close();
        }
        catch(Exception ex)
        {
            ex.getMessage();
        }
        return pCnt;
    }
    
//      private void displayStationmy(){
//          Vector finalDisplayVec =new Vector();
//        try{
//            String excludeStn;
//            if(returnStnID.isEmpty())
//                excludeStn=BTrek.getWorkStation().trim();
//            else
//                excludeStn=BTrek.getWorkStation().trim()+","+returnStnID.trim();
//            
//            String WorkStation=BTrek.getWorkStation();
//
////            String selBufStn="SELECT STATIONID, PRODID, INBUFFPCS,OUTBUFFPCS, DTSTAMP\n" +
////            "FROM BUFSTNDB WHERE STATIONID not in(" +excludeStn
////            + ") ORDER BY CAST(STATIONID AS Numeric(10,0)),DTSTAMP desc,PRODID";
//             
//            String selBufStn="SELECT STATIONID, PRODID, INBUFFPCS,OUTBUFFPCS, DTSTAMP\n" +
//            "FROM BUFSTNDB WHERE STATIONID not in(" +excludeStn
//            + ") and STATIONID=? ORDER BY CAST(STATIONID AS Numeric(10,0)),DTSTAMP desc,PRODID";
//            
//            PreparedStatement psSelBufStation;
//            psSelBufStation = BTrek.getMasterDB().getPreStat(selBufStn);
//            
//           // BufferStationTableVec = BTrek.getMasterDB().preQueryToVector(psSelBufStation);
//            
//            String selStation = "select stationid from STATIONDB where STATIONID not in(" +excludeStn
//            + ") ORDER BY replicate('0',len(StationID)),StationID";
//            PreparedStatement psSelStation;
//            psSelStation = BTrek.getDB().getPreStat(selStation);
//            Vector distinctStationVec  = BTrek.getDB().preQueryToVector(psSelStation);
//            
//            
//            for(int i=0;i<distinctStationVec.size();i++)
//            {
//                int cnt=0;int temp=0;
//                String designString="";
//                String stnNo="";
//                int hangerCnt=0;
//                
//                if(distinctStationVec.elementAt(i).toString()!=null && !(distinctStationVec.elementAt(i).toString().isEmpty()))
//                  stnNo=distinctStationVec.elementAt(i).toString();
//                
//                int totalPieces=0;
//                int grTotalPieces=0;
//                
//                String curDesignValue = null;
//                String prevDesignValue = null;
//                int PPHCnt=0;
//                
//                Vector newRow = null;
//                Vector designVec = new Vector();
//                
//                boolean newProdId=false;
//                
//                psSelBufStation.setString(1, stnNo);
//                BufferStationTableVec = BTrek.getMasterDB().preQueryToVector(psSelBufStation);
//                
//                for(int j=0;j<BufferStationTableVec.size();j++)
//                {
//                    int bufInPieces,bufOutPieces,balPieces;
//                    bufInPieces=bufOutPieces=balPieces=0;
//
//                    curDesignValue = ((Vector)BufferStationTableVec.elementAt(j)).elementAt(1).toString();
//                  //  String curStnNo = ((Vector)BufferStationTableVec.elementAt(j)).elementAt(0).toString(); 
//                
//                    if((curDesignValue.equals(prevDesignValue) || cnt==0))
//                    {
//                      bufInPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(2).toString());
//                      bufOutPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(3).toString());
//                      balPieces=bufInPieces-bufOutPieces;
//                      grTotalPieces+=balPieces;
//                      totalPieces+=balPieces;
//                      
////                      psPPHCnt.setString(1, curDesignValue);
////                      ResultSet rs= psHangerCntQuery.executeQuery(); 
////                      while(rs.next()){
////                           PPHCnt = rs.getInt("PPH");
////                      }rs.close();
//                      
//                      if(j==BufferStationTableVec.size()-1)
//                      {
//                           if(temp==0)
//                           {
//                               if(prevDesignValue==null)
//                               {
//                                   PPHCnt=getPPHCnt(curDesignValue);
//                                   designString=curDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
//                               }
//                               else
//                               {
//                                   PPHCnt=getPPHCnt(prevDesignValue);
//                                   designString=prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
//                               }
//                           }
//                          else
//                           {
//                               PPHCnt=getPPHCnt(prevDesignValue);
//                               designString=designString+" || "+prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
//                           }
//                      }
//                       cnt++;
//                    }
//                    else if(!curDesignValue.equals(prevDesignValue) && cnt!=0)
//                    {
//                        PPHCnt=getPPHCnt(prevDesignValue);
//                        
//                        
//                        
//                       if(temp==0)
//                            designString=prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
//                       else
//                            designString=designString+" || "+prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
//                      newProdId=true;cnt=0; grTotalPieces=0; temp++;PPHCnt=0;
//                      
//                      bufInPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(2).toString());
//                      bufOutPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(3).toString());
//                      balPieces=bufInPieces-bufOutPieces;
//                      grTotalPieces+=balPieces;
//                      totalPieces+=balPieces;
//                      cnt++;
//                      
//                      if(j==BufferStationTableVec.size()-1)
//                      {
//                           if(temp==0)
//                           {
//                               PPHCnt=getPPHCnt(curDesignValue);
//                               designString=curDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
//                           }
//                          else
//                           {
//                               PPHCnt=getPPHCnt(curDesignValue);
//                               designString=designString+" || "+curDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
//                           }
//                      }
//                    }
//                     prevDesignValue = curDesignValue;
//                }
//                psHangerCntQuery.setString(1, stnNo);
//                ResultSet rs= psHangerCntQuery.executeQuery(); 
//                while(rs.next()){
//                            hangerCnt = rs.getInt("HangerCount");
//                 }rs.close();
//                 
//                 Vector vecRow = new Vector();
//                 vecRow.add(stnNo);
//                 vecRow.add(designString);
//                 vecRow.add(totalPieces);
//                 vecRow.add(hangerCnt);
//                 finalDisplayVec.add(vecRow);
//            }
//        } 
//        catch (SQLException sqle) 
//        {
//            try
//            {
//                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
//                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
//                JOptionPane.showMessageDialog(null,"displayStation sql", BTrek.getRBString("Message"), 1);
//            } 
//            catch (Exception ex){
//                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
//                JOptionPane.showMessageDialog(null,"station \n"+sqle, BTrek.getRBString("Message"), 1);
//            }
//        }
//        
//        MyTableModel curTM = new MyTableModel(finalDisplayVec, bufferStationColName, false);
//        AllStationDBTable.setModel(curTM);
//        AllStationDBTable.getTableHeader().setReorderingAllowed(false);
//        
//        //adjust the column width
//        TableColumn column = null;
//        TableColumnModel tcm = AllStationDBTable.getColumnModel();
//        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
//        
//        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
//        colRenderer.setHorizontalAlignment(JLabel.RIGHT);
//        AllStationDBTable.getColumnModel().getColumn(1).setCellRenderer(colRenderer);
//        
//       // color
//        Vector redRowVec = new Vector();
//        Vector emptyRowVec = new Vector();
//        Vector redRowVec1 = new Vector();
//        Vector redRowVec_R= new Vector();
//        Vector redRowVec_B= new Vector();
//        Vector redRowVec_G= new Vector();
//        
//        for(int j=0; j < AllStationDBTable.getRowCount(); j++){
//            
//        AllStationDBTable.setDefaultRenderer(String.class, new RedRowRenderer(redRowVec));
//        AllStationDBTable.setDefaultRenderer(Integer.class, new RedRowRenderer(redRowVec, SwingConstants.CENTER));
//        AllStationDBTable.setDefaultRenderer(String.class, new WhiteRowRenderer(emptyRowVec));
//        AllStationDBTable.setDefaultRenderer(Integer.class, new WhiteRowRenderer(emptyRowVec, SwingConstants.CENTER));
//        
//        int [] widthSize = {50,760,90,95};
//          
//       for(int i=0; i < widthSize.length; i++){
//            column = AllStationDBTable.getColumnModel().getColumn(i);
//            column.setPreferredWidth(widthSize[i]);
//             if(i==0){
//                column.setCellRenderer(new RedRowRenderer(redRowVec, SwingConstants.CENTER));
//            }
//            if((i==0)||(i==2)||(i==3)){
//                if(AllStationDBTable.getValueAt(j, 0).toString().equals(LOOPSTNID)){
//                    redRowVec_B.add(new Integer(j));
//                 //   AllStationDBTable.setDefaultRenderer(String.class, new BlueRowRenderer(redRowVec_B));
//                 //   AllStationDBTable.setDefaultRenderer(Integer.class,new BlueRowRenderer(redRowVec_B, SwingConstants.CENTER));
//                  //  column.setCellRenderer(new BlueRowRenderer(redRowVec_B, SwingConstants.CENTER));
//                }
//           }
//            if(i==1){
//                if(AllStationDBTable.getValueAt(j, 0).toString().equals(LOOPSTNID)){
//                    redRowVec_B.add(new Integer(j));
//                  //  AllStationDBTable.setDefaultRenderer(String.class, new BlueRowRenderer(redRowVec_B));
//                 //   AllStationDBTable.setDefaultRenderer(Integer.class,new BlueRowRenderer(redRowVec_B, SwingConstants.LEFT));
//                 //   column.setCellRenderer(new BlueRowRenderer(redRowVec_B, SwingConstants.LEFT));
//                }
//           }
//          
//          }
//        }
//    }
//    
    
    
    
     private void displayStation(){
        Vector finalDisplayVec =new Vector();
        try{
            String excludeStn="";
//            if(returnStnID.isEmpty())
//                excludeStn=BTrek.getWorkStation().trim();
//            else
//                excludeStn=BTrek.getWorkStation().trim()+","+returnStnID.trim();
//            
//            String WorkStation=BTrek.getWorkStation();
             excludeStn=BTrek.Return_buffstns;
             String includestn = BTrek.Out_buffstns+","+BTrek.In_buffstns+","+BTrek.Loop_buffstns+","+BTrek.Load_unload_stns;
            
            currentLoadInStnVec=new Vector();
            String loadStnStr,serverName;
            serverName="";
//            if(BTrek.getPcStatus().equals("LOAD"))
//              serverName="localhost";
//            else
//              serverName=BTrek.getCONNECTED_IP();  
            
//            loadStnStr="select BUFFERSTATION from ["+serverName+"].[LOCALBUFDB].dbo.[LSTNASSIGNDB] where CURLOADING='Y' and SEQNO=2 \n" +
//            "and PRODID in(select curdscode from ["+serverName+"].[LOCALBUFDB].dbo.STATIONDB)";
//          
//            PreparedStatement psLoadStn;
//            
//            psLoadStn = BTrek.getDB().getPreStat(loadStnStr);
//            currentLoadInStnVec = BTrek.getDB().preQueryToVector(psLoadStn);
            
            
//            String selBufStn="SELECT STATIONID, PRODID, INBUFFPCS,OUTBUFFPCS, DTSTAMP\n" +
//            "FROM BUFSTNDB WHERE STATIONID not in(" +excludeStn
//            + ") ORDER BY CAST(STATIONID AS Numeric(10,0)),DTSTAMP desc,PRODID";
            
            String selBufStn="SELECT STATIONID, PRODID, BUFFPCS, DTSTAMP\n" +
            "FROM BUFSTNDB WHERE STATIONID not in(" +excludeStn
            + ") ORDER BY CAST(STATIONID AS Numeric(10,0)),DTSTAMP desc,PRODID";
             
            PreparedStatement psSelBufStation;
            psSelBufStation = BTrek.getMasterDB().getPreStat(selBufStn);
            
            BufferStationTableVec = BTrek.getMasterDB().preQueryToVector(psSelBufStation);
            
//            String selStation = "select stationid from STATIONDB where STATIONID not in(" +excludeStn
//            + ") ORDER BY replicate('0',len(StationID)),StationID";
            
            String selStation = "select stationid from STATION where STATIONID  in(" +includestn
            + ") ORDER BY replicate('0',len(StationID)),StationID";
            PreparedStatement psSelStation;
            psSelStation = BTrek.getDB().getPreStat(selStation);
            Vector distinctStationVec  = BTrek.getDB().preQueryToVector(psSelStation);
            
            
            for(int i=0;i<distinctStationVec.size();i++)
            {
                int cnt=0;int temp=0;
                String designString="";
                String stnNo="";
                int hangerCnt=0;
                
                if(distinctStationVec.elementAt(i).toString()!=null && !(distinctStationVec.elementAt(i).toString().isEmpty()))
                  stnNo=distinctStationVec.elementAt(i).toString();
                
                int totalPieces=0;
                int grTotalPieces=0;
                
                String curDesignValue = null;
                String prevDesignValue = null;
                
                Vector newRow = null;
                Vector designVec = new Vector();
                
                boolean newProdId=false;
                int PPHCnt=0;
                for(int j=0;j<BufferStationTableVec.size();j++)
                {
                    int bufInPieces,bufOutPieces,balPieces;
                    bufInPieces=bufOutPieces=balPieces=0;

                    curDesignValue = ((Vector)BufferStationTableVec.elementAt(j)).elementAt(1).toString();
                    String curStnNo = ((Vector)BufferStationTableVec.elementAt(j)).elementAt(0).toString(); 

                     if((curDesignValue.equals(prevDesignValue) || cnt==0) && stnNo.equals(curStnNo))
                     {
                          bufInPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(2).toString());
                          //bufOutPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(3).toString());
                        //  balPieces=bufInPieces-bufOutPieces;
                          balPieces=bufInPieces;
                          grTotalPieces+=balPieces;
                          totalPieces+=balPieces;
                          
                       // cnt++;
                          if(j==BufferStationTableVec.size()-1)
                          {
                              if(cnt==0 && temp==0)
                              {
                                  PPHCnt=getPPHCnt(curDesignValue);
                                  designString=curDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                              }
                              else if(temp==0)
                              {
                                  if(prevDesignValue==null)
                                  {
                                      PPHCnt=getPPHCnt(curDesignValue);
                                      designString=curDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                                  }
                                  else
                                  {
                                      PPHCnt=getPPHCnt(prevDesignValue);
                                      designString=prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                                  }
                              }
                              else
                              {
                                  if(prevDesignValue==null)
                                  {
                                     PPHCnt=getPPHCnt(curDesignValue);
                                     designString=designString+" || "+curDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                                  }
                                  else
                                  {
                                     PPHCnt=getPPHCnt(prevDesignValue);
                                     designString=designString+" || "+prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                                  }
                              }
                          }
                          cnt++;
                     }
                     else if(!curDesignValue.equals(prevDesignValue) && cnt!=0)
                     {
                           if(temp==0)
                           {
                               PPHCnt=getPPHCnt(prevDesignValue);
                                designString=prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                           }
                           else
                           {
                                PPHCnt=getPPHCnt(prevDesignValue);
                                designString=designString+" || "+prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                           }
                          newProdId=true;cnt=0; grTotalPieces=0;PPHCnt=0;
                     }
                     else if(cnt>0 && j==BufferStationTableVec.size()-1)
                     {
                          if(temp==0)
                          {
                              if(prevDesignValue==null)
                              {
                                  PPHCnt=getPPHCnt(curDesignValue);
                                  designString=curDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                              }
                              else
                              {
                                  PPHCnt=getPPHCnt(prevDesignValue);
                                  designString=prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                              }
                          }
                          else
                          {
                              if(prevDesignValue==null)
                              {
                                 PPHCnt=getPPHCnt(curDesignValue);
                                 designString=designString+" || "+curDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                              }
                              else
                              {
                                 PPHCnt=getPPHCnt(prevDesignValue);
                                 designString=designString+" || "+prevDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                              }
                          }
                     }
//                     if(curDesignValue.equals(prevDesignValue) && cnt!=0 && !stnNo.equals(curStnNo))
//                     {
//                           if(temp==0)
//                                designString=prevDesignValue+"("+grTotalPieces+")";
//                           else
//                                designString=designString+" || "+prevDesignValue+"("+grTotalPieces+")";
//                          newProdId=true;cnt=0; grTotalPieces=0;
//                     }
                     ///////////////
                     if(newProdId && stnNo.equals(curStnNo) && (curDesignValue.equals(prevDesignValue) || cnt==0))
                     {
                          bufInPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(2).toString());
                         // bufOutPieces=Integer.parseInt(((Vector)BufferStationTableVec.elementAt(j)).elementAt(3).toString());
                         // balPieces=bufInPieces-bufOutPieces;
                          balPieces=bufInPieces;
                          grTotalPieces+=balPieces;
                          totalPieces+=balPieces;
                           
                          if(j==BufferStationTableVec.size()-1)
                          {
                               PPHCnt=getPPHCnt(curDesignValue);
//                          if(temp==0)
//                            designString=curDesignValue+"("+grTotalPieces+")";
//                          else
                              designString=designString+" || "+curDesignValue+"("+grTotalPieces+"/"+PPHCnt+")";
                          }
                          cnt++;newProdId=false;temp++;
                     }
                     
                    
                     
                     prevDesignValue = curDesignValue;
                    
                     if(!stnNo.equals(curStnNo) && newProdId)
                     {
                         break;
                     }
                }
                psHangerCntQuery.setString(1, stnNo);
                ResultSet rs= psHangerCntQuery.executeQuery(); 
                while(rs.next()){
                            hangerCnt = rs.getInt("HangerCount");
                 }rs.close();
                 
                 Vector vecRow = new Vector();
                 vecRow.add(stnNo);
                 vecRow.add(designString);
                 vecRow.add(totalPieces);
                 vecRow.add(hangerCnt);
                 finalDisplayVec.add(vecRow);
            }
        } 
        catch (SQLException sqle) 
        {
            try
            {
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                JOptionPane.showMessageDialog(null,"displayStation sql", BTrek.getRBString("Message"), 1);
            } 
            catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                JOptionPane.showMessageDialog(null,"station \n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        
        MyTableModel curTM = new MyTableModel(finalDisplayVec, bufferStationColName, false);
        AllStationDBTable.setModel(curTM);
        AllStationDBTable.getTableHeader().setReorderingAllowed(false);
        
        //adjust the column width
        TableColumn column = null;
        TableColumnModel tcm = AllStationDBTable.getColumnModel();
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        colRenderer.setHorizontalAlignment(JLabel.RIGHT);
       // AllStationDBTable.getColumnModel().getColumn(1).setCellRenderer(colRenderer);
        
       // color
        // Vector altPosVec = new Vector();

        Vector redRowVec = new Vector();
        Vector emptyRowVec = new Vector();
        Vector redRowVec1 = new Vector();
        Vector redRowVec_R= new Vector();
        Vector redRowVec_B= new Vector();
        Vector redRowVec_G= new Vector();
        Vector altPosVec = new Vector();
        
        LOOPSTNID=BTrek.Loop_buffstns;
        for(int j=0; j < AllStationDBTable.getRowCount(); j++){
            
        AllStationDBTable.setDefaultRenderer(String.class, new RedRowRenderer(redRowVec));
        AllStationDBTable.setDefaultRenderer(Integer.class, new RedRowRenderer(redRowVec, SwingConstants.CENTER));
        AllStationDBTable.setDefaultRenderer(String.class, new WhiteRowRenderer(emptyRowVec));
        AllStationDBTable.setDefaultRenderer(Integer.class, new WhiteRowRenderer(emptyRowVec, SwingConstants.CENTER));
        
        int [] widthSize = {50,760,90,95};
       // AllStationDBTable.getrow
        
        //TableRow r =AllStationDBTable.getSelectedRow()getColumnModel().getColumn(i);
        for(int s=0;s<currentLoadInStnVec.size();s++)
        {
             if(AllStationDBTable.getValueAt(j,0).equals(currentLoadInStnVec.elementAt(s)))
             {
                 altPosVec.add(new Integer(j));
             }
        }
        
          
        for(int i=0; i < widthSize.length; i++){
            TableColumn tc = AllStationDBTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);

            AllStationDBTable.setDefaultRenderer(String.class, new BlueRowRenderer(redRowVec_B,altPosVec));
            AllStationDBTable.setDefaultRenderer(Integer.class,new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
              tc.setCellRenderer(new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.LEFT));
        
            
             if(i==0){
//                /tc.setCellRenderer(new RedRowRenderer(redRowVec, SwingConstants.CENTER));
            }
            if((i==0)||(i==2)||(i==3)){
                if(AllStationDBTable.getValueAt(j, 0).toString().equals(LOOPSTNID)){
                    redRowVec_B.add(new Integer(j));
                    AllStationDBTable.setDefaultRenderer(String.class, new BlueRowRenderer(redRowVec_B,altPosVec));
                    AllStationDBTable.setDefaultRenderer(Integer.class,new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
                    tc.setCellRenderer(new BlueRowRenderer(redRowVec_B,altPosVec, SwingConstants.CENTER));
                }
           }
            if(i==1){
                if(AllStationDBTable.getValueAt(j, 0).toString().equals(LOOPSTNID)){
                    redRowVec_B.add(new Integer(j));
                    AllStationDBTable.setDefaultRenderer(String.class, new BlueRowRenderer(redRowVec_B,altPosVec));
                    AllStationDBTable.setDefaultRenderer(Integer.class,new BlueRowRenderer(redRowVec_B, altPosVec,SwingConstants.LEFT));
                   tc.setCellRenderer(new BlueRowRenderer(redRowVec_B, altPosVec,SwingConstants.LEFT));
                }
           }
          }
       
//       if(j==2 || j==4)
//        {
//         altPosVec.add(2);
//         altPosVec.add(4);
//        }
//        AllStationDBTable.setDefaultRenderer(String.class, new ProdAssigncolcolor(altPosVec,));
//        AllStationDBTable.setDefaultRenderer(Integer.class, new ProdAssigncolcolor(altPosVec, SwingConstants.CENTER));
        }
    }

     //To get distinct values 
    public static Vector getData(Vector v)
    {
      return new Vector(new HashSet(v));
    }
    
     private  void application_setting(){
        try{
            //System.out.println(" <<<<<<<<<< Load Image Paths >>>>>>>>>> ");
            String SETUP_FILE_NAME = BTrek.applicationsetting();
            File setupFile = new File(SETUP_FILE_NAME);
            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);
                
                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                    } else if(newLine.charAt(0) == '/'){
                        //System.out.println("\tIgnore Comment Line");
                    } else{
                        //System.out.println("\t"+newLine);
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = "";
                        String GlobalVarValue = "";
                        try{
                            GlobalVarName = token.nextToken();
                            GlobalVarName = GlobalVarName.trim();
                            if(GlobalVarName.equals("ReturnStnID")){
                                if(token.hasMoreTokens())
                                {
                                    GlobalVarValue = token.nextToken();
                                    GlobalVarValue = GlobalVarValue.trim();
                                    returnStnID=GlobalVarValue;
                                    String[]  wStationsList = returnStnID.trim().split(",");
                                    returnStnID="";
                                    for(int i=0; i< wStationsList.length;i++){//LOOPSTNID;
                                        if(i==(wStationsList.length-1))
                                            LOOPSTNID=wStationsList[i];
                                        else if(i==(wStationsList.length-2))
                                            returnStnID = returnStnID+wStationsList[i];
                                        else
                                            returnStnID = returnStnID+wStationsList[i]+",";
                                     }
                                 //   returnStnID.split(newLine)
                                     System.out.println(GlobalVarName+" : "+GlobalVarValue);
                                     System.out.println("returnStnID: "+returnStnID);
                                     System.out.println("LOOPSTNID : "+LOOPSTNID);
                                }
                            } 
                        } catch (Exception exToken){
                            System.err.println("applicationsetting: "+exToken);
                            if(!GlobalVarName.equals("")){ 
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal")+GlobalVarName);
                            } else{
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal"));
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
    }
    /***************************************************
     * ActionListener
     ***************************************************/
    public void actionPerformed(ActionEvent evt) {
    Object source = evt.getSource();
    update();
        if(source==deletebutton)
            deleteAction();
    }
    /***************
     * MouseListener
     ****************/
    public void mousePressed(MouseEvent evt) {
        Object source = evt.getSource();
    }

    public void mouseReleased(MouseEvent evt) {
        Object source = evt.getSource();
    }

    public void mouseEntered(MouseEvent evt) {
        Object source = evt.getSource();
    }

    public void deleteAction(){
        if(selectRowFrmTable<0){
            JOptionPane.showMessageDialog(null,"Please select station ID to Clear", BTrek.getRBString("Message"), 1);
            return;
        }
        String stationidValue = AllStationDBTable.getValueAt(selectRowFrmTable, 0).toString();
        int selectedValue = JOptionPane.showConfirmDialog(null,"Are you sure to clear Buffer Station "+stationidValue+"?",
                            "Warming Message",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);

        if(selectedValue != 0){
            //prodAssignTable.setValueAt("", row, column);
            return ;
        }
        try {
            psclearbufstn.setString(1, stationidValue);
            BTrek.getMasterDB().preQueryToUpdateDB(psclearbufstn);
        } catch (SQLException ex) {
            Logger.getLogger(BufferStationStatus.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    public void mouseExited(MouseEvent evt) {
        Object source = evt.getSource();
    }

    public void mouseClicked(MouseEvent evt) {
        BTrek.getAllStationStatus().setAlwaysOnTop(false);
        Object source = evt.getSource();
        int column = AllStationDBTable.getColumnModel().getColumnIndexAtX(evt.getX());
        int row    = evt.getY()/AllStationDBTable.getRowHeight(); 
        //int columnnumber = 7;
       // int viewlist = 9;
        int selectedRow = AllStationDBTable.getSelectedRow();
        selectRowFrmTable= selectedRow;
            if (evt.getClickCount()==2) {
               //Display the selected row in the edit form
                int EmpIDCol = 1;
                String EmpIDValue = AllStationDBTable.getValueAt(selectedRow,EmpIDCol).toString();
                System.out.println("SelectedRow = "+ selectedRow +" ,EmpIDCol " +EmpIDCol);
                java.util.Date curWkDateValue = new java.util.Date(BTrek.getWorkShift().getCurWkDate().getTime());
                BTrek.getEmpInsp().searchEmpByDate(EmpIDValue, curWkDateValue);				   
            }
    }

    ActionListener monthYearScrollListener = new ActionListener() {
                public void actionPerformed(ActionEvent evt) {
                }
            };

    /************************************************
     * Create close button
     ************************************************/
    private JButton createCloseButton () {
        JButton CloseButton = new JButton(BTrek.getRBString("CloseButton"));
        CloseButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                              AllStationStatusFrame.setVisible(false);
                                              refreshTimer.stop();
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
       try 
       {       
           icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
       } 
       catch (IOException ex) {
            Logger.getLogger(AllStationStatus.class.getName()).log(Level.SEVERE, null, ex);
       }
       setIconImage(icon);
       displayStation();

       AllStationStatusFrame.show();
       if(AllStationStatusFrame.getState() == Frame.ICONIFIED){
            AllStationStatusFrame.setState(Frame.NORMAL);
       }
       AllStationStatusFrame.toFront();
       refreshTimer.start();
    }

    public void update(){
        //check if the frame is visible before refresh it
        if(AllStationStatusFrame.isShowing()){
            displayStation();
        }
    }
}
