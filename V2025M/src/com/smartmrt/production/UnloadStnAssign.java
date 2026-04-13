// $Id: ColorSize.java,v 1.7 2006/03/15 07:54:01 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 17 July 2003
 *
 * Modified for cutting room
 * Date: 15 April 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software: Database Color/Size
 *********************************************************/

package com.smartmrt.production;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.util.Set.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;

public class UnloadStnAssign extends JFrame implements WindowListener,ActionListener, ListSelectionListener, MouseListener, TableModelListener
{
    JFrame UnloadFrame;
    SimpleInternalFrame unLoad1Panel, unLoad2Panel;
    JTable unload1DBTable, unload2DBTable;
    JScrollPane unload1DBSclPane, unload2DBSclPane;
    static JCheckBox chk1OneTimeLoop,chk2OneTimeLoop;
//    static String bufAssignInsertQuery = "INSERT INTO BUFASSIGNDB "+
//                                     "(ProdLine, INSTATION, OUTSTATION, SEQNOBUFFSTN, OUTBUFFERAMT,ONETIMESTATUS,OPCODE, DTSTAMP) VALUES "+
//                                     "(?,?,?,?,?,?,?,GETDATE())";
    
    static String bufAssignInsertQuery ="INSERT INTO BUFASSIGNDB (PRODLINE,DTSTAMP,INSTN,OPCODE,OUTSTN,OUTAMT,CURAMT,PRODID,CURLOADING) VALUES "+
                                    "(?,GETDATE(),?,?,?,?,?,?,?)";
    static String bufAssignUpdateQuery ="update BUFASSIGNDB set OPCODE=?,INSTN=?,OUTAMT=?,CURLOADING=?, CURAMT=? where OUTSTN=? and PRODID=?";
    static String deleteQuery="Delete from BUFASSIGNDB where PRODID=? and OUTSTN=?";
//    static String SelectQuery="Select SEQNOBUFFSTN,OUTSTATION,OUTBUFFERAMT,ONETIMESTATUS,OPCODE from BUFASSIGNDB where ProdLine=? and INSTATION=?"
//            + " order by SEQNOBUFFSTN";
    static String SelectQuery="select INSTN, OPCODE, OUTSTN, OUTAMT, CURAMT,PRODID, CURLOADING\n" +
                               " from BUFASSIGNDB where OUTSTN=? and PRODID=?";
    static String SelQuery_Bridge = "SELECT INSTN, OPCODE, OUTSTN, OUTAMT, CURAMT,PRODID, CURLOADING FROM BUFASSIGNDB WHERE OUTSTN=?";
    static String unloadingCntQuery = "Select count(CURLOADING) as TotalCount from BUFASSIGNDB where CURLOADING='Y' and PRODID!=? and OUTSTN !=?";
    static String opCodeStr = "SELECT distinct OPCODE from OPERATION ORDER BY OPCODE";
    
    static String bufStnDBStr="SELECT STATIONID,MONO, DESIGNCODE, COLORCODE, SIZECODE, PRODID\n" +
                              "FROM BUFSTNDB where STATIONID not in("+BTrek.getReturn_buffstns()+","+BTrek.getLoop_buffstns()+") group by STATIONID,MONO, DESIGNCODE, COLORCODE, SIZECODE, PRODID ORDER BY CAST(STATIONID AS Numeric(10,0))";
    static String getDesignDescQuery ="Select DESIGNNAME from DESIGN where DESIGNCODE=?";
    static String getRGBQuery = "Select RGB from COLOR_DB where COLOR=?";
   // static String getTotalPcsQuery ="select SUM(INBUFFPCS) as TotalPcs FROM BUFSTNDB where PRODID=? and STATIONID=?";
    static String getTotalPcsQuery ="select SUM(BUFFPCS) as TotalPcs FROM BUFSTNDB where PRODID=? and STATIONID=?";
   // static String getBufAssignDB ="select * from BUFASSIGNDB";
    static String getBufAssignDB ="select * from BUFASSIGNDB where CURLOADING='Y'";
    static String getBufStnByProdID="select top 1 * from BUFSTNDB where PRODID=?";
    static String checkBufAssignDB ="select * from BUFASSIGNDB ";
    static String getbridgeStn =" SELECT DISTINCT BRIDGESTNID FROM BRIDGESTNID WHERE BRIDGESTNID!=0 ";
    
    static PreparedStatement psBufAssignInsertQuery;
    static PreparedStatement psBufAssignUpdateQuery;
    static PreparedStatement psDeleteQuery;
    static PreparedStatement psSelectQuery,psSelQuery_Bridge;
    static PreparedStatement psUnloadingCntQuery;
    static PreparedStatement psopCodeStr;
    static PreparedStatement psBufStnDBStr,psGetDesignDescQuery,psGetRGBQuery,psGetTotalPcsQuery,psGetBufAssignDB,psGetBufStnByProdID;
    static PreparedStatement pscheckBufAssignDB,psgetbridgeStn;
    boolean un1SelectedSeqRow,un2SelectedSeqRow;
    JComboBox opCodeCB1,opCodeCB2,goToStnCB;
    JLabel lblOpCode1,lblOpCode2;
    //Display components
  //  JComboBox combo;
    String[] wStationsList;
    static int H_GAP = 8;
    static int V_GAP = 8;
    
    static int unload1DBTWidth = 900;
    static int unload1DBTHeight = 400;
    static int unload2DBTWidth = 320;
    static int unload2DBTHeight = 280;
    
    public static String unload1Stn,unload2Stn,UL1OneTime,UL2OneTime, Store_Prodid;
    
    JButton unL1AddRowBtn, unL1SaveButton, unL1RemoveRowBtn, unL2AddRowBtn, unL2SaveButton, unL2RemoveRowBtn;
    JButton unL1EditBtn,unL1CancelBtn,unL2EditBtn,unL2CancelBtn;
    JButton closeButton;
    Vector colName = new Vector();
    Vector unLoadData;    
    ListSelectionModel prodLSM;
    
    boolean isEvtRepeat=false;
    
    public UnloadStnAssign(){
        super(BTrek.getRBString("UnloadDBFrameTitle"));
        
        UnloadFrame = this;
        this.addWindowListener(this);
        
        createContent();
        pack();
        
        int frameWidth = UnloadFrame.getWidth();
        int frameHeight = UnloadFrame.getHeight();
        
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
    private void createContent()
    {
        try
        {
//            colName.add(BTrek.getRBString("TCDSDBSeq"));
//            colName.add(BTrek.getRBString("TCELStation"));
//            colName.add(BTrek.getRBString("TCEDEAmt"));
            
            colName.add("BufLine");
            colName.add("MONo");
            colName.add("Design");
            colName.add("Description");
            colName.add("Color");
            colName.add("");
            colName.add("Size");
            colName.add("CurAmt");
            colName.add("Total");
            colName.add("OpCode");
            colName.add("GoToStn");
            colName.add("OutAmt");
            colName.add("CurUnloading");
            
            psBufAssignInsertQuery = BTrek.getDB().getPreStat(bufAssignInsertQuery);
            psBufAssignUpdateQuery= BTrek.getDB().getPreStat(bufAssignUpdateQuery);
            psDeleteQuery = BTrek.getDB().getPreStat(deleteQuery);
            psSelectQuery = BTrek.getDB().getPreStat(SelectQuery);
            psUnloadingCntQuery = BTrek.getDB().getPreStat(unloadingCntQuery);
            //psopCodeStr = BTrek.getMasterDB().getPreStat(opCodeStr);
            psBufStnDBStr= BTrek.getMasterDB().getPreStat(bufStnDBStr);
            psGetDesignDescQuery =BTrek.getMasterDB().getPreStat(getDesignDescQuery);
            psGetRGBQuery =BTrek.getMasterDB().getPreStat(getRGBQuery);
            psGetTotalPcsQuery=BTrek.getMasterDB().getPreStat(getTotalPcsQuery);
            psGetBufAssignDB= BTrek.getDB().getPreStat(getBufAssignDB);
            psGetBufStnByProdID=BTrek.getMasterDB().getPreStat(getBufStnByProdID);
            pscheckBufAssignDB = BTrek.getDB().getPreStat(checkBufAssignDB);
            psgetbridgeStn = BTrek.getDB().getPreStat(getbridgeStn);
            psSelQuery_Bridge = BTrek.getDB().getPreStat(SelQuery_Bridge);
        } 
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = UnloadFrame.getContentPane();
        JPanel UnLoadPane = new JPanel();
        UnLoadPane.setLayout(new GridLayout(1,3));
        UnLoadPane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,0,H_GAP));
        //created color and size panel
        Unload1Panel();
        //Unload2Panel();
        JPanel unLoad1BorderPane = new JPanel();
        unLoad1BorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,H_GAP));
        unLoad1BorderPane.setLayout(new BorderLayout());
        unLoad1BorderPane.add(unLoad1Panel, BorderLayout.CENTER);

        UnLoadPane.add(unLoad1BorderPane);
     
        
        //created close button panel
        closeButton = createCloseButton();

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        buttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel closePane = buttonBuilder.getPanel();
        
        closePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        
        JPanel framePane = new JPanel();
        framePane.setLayout(new BorderLayout());
        framePane.add(UnLoadPane, BorderLayout.CENTER);
        framePane.add(closePane, BorderLayout.SOUTH);
        
        contentPane.add(framePane, BorderLayout.CENTER);
    }
    
    /***************************************************
     * Creating unLoad1Panel
     ***************************************************/
    private void Unload1Panel(){
        //colorPanel = new SimpleInternalFrame(BTrek.getRBString("CSDBColor"));
        unload1Stn=unload2Stn="";
        
        String WorkStation=BTrek.getLoad_unload_stns();
        wStationsList = WorkStation.trim().split(",");
        
        if(wStationsList.length>0){
         unload1Stn = wStationsList[0];   
         if(wStationsList.length>1){
         unload2Stn = wStationsList[1];  
         }
        }
        //unLoad1Panel = new SimpleInternalFrame("Station "+unload1Stn+" Unloading 1");
        unLoad1Panel = new SimpleInternalFrame("Buffer Out Station to Station "+unload1Stn +" and "+unload2Stn);
        
        JPanel unLoad1PanelContent = new JPanel();
        unLoad1PanelContent.setLayout(new BorderLayout());
        unload1DBTable = new JTable();
        prodLSM = unload1DBTable.getSelectionModel();
        prodLSM.addListSelectionListener(this);
      
        unload1DBTable.addMouseListener(this);
        
        unload1DBTable.setRowSelectionAllowed(true);
        unload1DBSclPane = new JScrollPane(unload1DBTable);
        unload1DBSclPane.setPreferredSize(new Dimension(unload1DBTWidth,unload1DBTHeight));
        unload1DBSclPane.setMinimumSize(new Dimension(unload1DBTWidth,unload1DBTHeight));
        unload1DBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        
        Border padding = new CompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,
        Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(10,15,10,15));
        
        unload1DBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        unload1DBSclPane.getViewport().setBackground(Color.WHITE);
        
        String addIconPath = BTrek.getIconPath()+"16x16/add.gif";
        ImageIcon addIcon = new ImageIcon(addIconPath);
        unL1AddRowBtn = new JButton(addIcon);
        
        String removeIconPath = BTrek.getIconPath()+"16x16/remove.gif";
        ImageIcon removeIcon = new ImageIcon(removeIconPath);
        unL1RemoveRowBtn = new JButton(removeIcon);
        
        String saveIconPath = BTrek.getIconPath()+"16x16/save.png";
        ImageIcon saveIcon = new ImageIcon(saveIconPath);
        unL1SaveButton = new JButton(BTrek.getRBString("SaveButton"),saveIcon);
        unL1EditBtn = new JButton("Edit");
        unL1CancelBtn = new JButton("Cancel");
        
        chk1OneTimeLoop = new JCheckBox(BTrek.getRBString("UAOneTime"));
        chk1OneTimeLoop.addActionListener(this);     
        
        lblOpCode1 = new JLabel("Select OPCODE");
        opCodeCB1 = new JComboBox();
        goToStnCB= new JComboBox();

        FormLayout unload1FL = new FormLayout("105dlu, 5dlu, 15dlu, 2dlu, P",
                "P,F:P:G,1dlu,P,P,5dlu,P");

        Vector opListVector = null;
        
        try
        {
           opListVector = BTrek.getMasterDB().queryToVector(opCodeStr);
        }
        catch(Exception ex)
        {
           ex.getMessage();
        }
        opCodeCB1.removeAllItems();
        if(opListVector != null){
            opCodeCB1.addItem(new String(""));
            for(int i=0; i < opListVector.size(); i++){
                opCodeCB1.addItem(opListVector.elementAt(i));
            }
        }
        
        goToStnCB.removeAllItems();
        if(wStationsList != null){
            goToStnCB.addItem(new String(""));
            for(int i=0; i < wStationsList.length; i++){
                goToStnCB.addItem(wStationsList[i]);
            }
        }

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
       
        buttonBuilder.addFixed(unL1EditBtn);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(unL1CancelBtn);
        buttonBuilder.addRelatedGap();

        buttonBuilder.addFixed(unL1SaveButton);

        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,11,8,11));

        JPanel unload1EditPane = new JPanel();
        unload1EditPane.setLayout(new BorderLayout());
        unload1EditPane.add(buttonBar, BorderLayout.SOUTH);
        
        unLoad1PanelContent.add(unload1DBSclPane, BorderLayout.CENTER);
        unLoad1PanelContent.add(unload1EditPane, BorderLayout.SOUTH);
        unLoad1Panel.setContent(unLoad1PanelContent);
        
        ListSelectionModel rowSM = unload1DBTable.getSelectionModel();
        rowSM.addListSelectionListener(new ListSelectionListener() 
        {
               public void valueChanged(ListSelectionEvent e) 
               {
                   //Ignore extra messages.
                   if (e.getValueIsAdjusting()) return;

                   ListSelectionModel lsm = (ListSelectionModel)e.getSource();
                   if (lsm.isSelectionEmpty())
                   {
                       //System.out.println("No rows are selected.");
                       un1SelectedSeqRow=false;
                   } 
                   else 
                   {
                       int selectedRow = lsm.getMinSelectionIndex();
                       //	System.out.println("Row " + selectedRow
                       //                                 + " is now selected.");
                       un1SelectedSeqRow=true;
                     //  printSeqData(selectedRow,1,designSeqDBTable);
                   }
               }
        });
        //display the database
        //and activate the button listeners
        displayUnloading1Data();
        SMCUtility.displaySetting(unload1DBTable);
        unload1SaveAction();
        unload1EditAction();
        unload1CancelAction();
    }
    public void deletebstnassign(){
        try {
            Vector unloading_assign = BTrek.getDB().preQueryToVector(pscheckBufAssignDB);
            if(unloading_assign.size()>0){
                for(int i=0; i < unloading_assign.size();i++){
                    Vector row = (Vector)unloading_assign.elementAt(i);
                    psGetTotalPcsQuery.setString(1, row.elementAt(7).toString());//prodid
                    psGetTotalPcsQuery.setString(2, row.elementAt(5).toString());//outstn
                    Vector Vec_bufstn= BTrek.getMasterDB().preQueryToVector(psGetTotalPcsQuery);
                    if(Vec_bufstn.size() < 1){
                        psDeleteQuery.setString(1, row.elementAt(7).toString());
                        psDeleteQuery.setString(2, row.elementAt(5).toString());
                        BTrek.getDB().preQueryToUpdateDB(psDeleteQuery);
                    }
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(UnloadStnAssign.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void displayUnloading1Data(){
        unLoadData = new Vector();
        String designcode,designDesc,colorCode,prodID;
        designcode=designDesc=colorCode=prodID="";
        int RGBValue,totalPcs;
        RGBValue=totalPcs=0;
        Vector curLoadDesignVec = new Vector();
        
        Color newColor;
        String mono,design,color,size;
        mono=design=color=size="";
        
        try 
        {
            String WorkStation=BTrek.getLoad_unload_stns();
            //String WorkSta=BTrek.WORK_STATIONS;
            String[] wStationsList = WorkStation.trim().split(",");
            unload1Stn = wStationsList[0];  
            
            //psBufStnDBStr.setString(1, BTrek.getProductionLine());
            Vector bufStnDBVec = BTrek.getMasterDB().preQueryToVector(psBufStnDBStr);
            curLoadDesignVec =  BTrek.getDB().preQueryToVector(psGetBufAssignDB);
            
            for(int i=0;i<curLoadDesignVec.size();i++)
            {
                String bufStn= ((Vector)curLoadDesignVec.elementAt(i)).elementAt(4).toString();
                String prID= ((Vector)curLoadDesignVec.elementAt(i)).elementAt(7).toString();
                boolean foundFlag = false;
                Vector vRow = new Vector();
                
                for(int k=0 ;k<bufStnDBVec.size();k++)
                {
                    if(bufStn.equals(((Vector)bufStnDBVec.elementAt(k)).elementAt(0).toString()) && prID.equals(((Vector)bufStnDBVec.elementAt(k)).elementAt(5).toString()))
                    {
                        foundFlag=true;
                        break;
                    }
                }
                if(!foundFlag)
                {
                    psGetBufStnByProdID.setString(1, prID);
                    Vector prodIDDetails= BTrek.getMasterDB().preQueryToVector(psGetBufStnByProdID);
                    if(prodIDDetails!=null && prodIDDetails.size()>0)
                    {
                        mono=((Vector)prodIDDetails.elementAt(0)).elementAt(3).toString();
                        design=((Vector)prodIDDetails.elementAt(0)).elementAt(2).toString();
                        color=((Vector)prodIDDetails.elementAt(0)).elementAt(4).toString();
                        size=((Vector)prodIDDetails.elementAt(0)).elementAt(5).toString();
                        
                        vRow.add(bufStn);
                        vRow.add(mono);
                        vRow.add(design);
                        vRow.add(color);
                        vRow.add(size);
                        vRow.add(prID);
                        bufStnDBVec.add(vRow);
                    }
                }
            }
            Vector bridgeVec= BTrek.getMasterDB().preQueryToVector(psgetbridgeStn);
            for(int ii=0;ii<bridgeVec.size();ii++){
                Vector vRow = new Vector();
                vRow.add(bridgeVec.elementAt(ii).toString());
                vRow.add("Bridge");
                vRow.add("Bridge");
                vRow.add("Bridge");
                vRow.add("Bridge");
                vRow.add("Bridge");
                bufStnDBVec.add(vRow);
            }
            unLoadData=bufStnDBVec;
            Vector unloadAssignVec= new Vector();

            for(int j=0;j<unLoadData.size();j++)
            {
                Vector unLoadDataRow= (Vector)unLoadData.elementAt(j);
                designcode=unLoadDataRow.elementAt(2).toString();
                
                prodID=unLoadDataRow.elementAt(1).toString()+unLoadDataRow.elementAt(3).toString()+unLoadDataRow.elementAt(4).toString(); 
                designDesc=" ";
                RGBValue = 0;totalPcs=0;
                Vector unloadAssignVecRow = new Vector();
                psGetDesignDescQuery.setString(1, designcode);
                ResultSet rs= psGetDesignDescQuery.executeQuery(); 
                while(rs.next()){
                  designDesc = rs.getString("DESIGNNAME");
                }rs.close();
                
                colorCode= unLoadDataRow.elementAt(3).toString(); 
                psGetRGBQuery.setString(1, colorCode);
                ResultSet rsColor= psGetRGBQuery.executeQuery(); 
                while(rsColor.next())
                {
                      RGBValue = rsColor.getInt("RGB");
                }
                rsColor.close();
                
               newColor = new Color(RGBValue);  
               
               psGetTotalPcsQuery.setString(1, unLoadDataRow.elementAt(5).toString());
               psGetTotalPcsQuery.setString(2, unLoadDataRow.elementAt(0).toString());
               
               ResultSet rsTotal= psGetTotalPcsQuery.executeQuery(); 
               while(rsTotal.next())
               {
                   totalPcs = rsTotal.getInt("TotalPcs");
               } rsTotal.close();
               Vector BufAssignVec = new Vector();
               if(unLoadDataRow.elementAt(0).toString().equals(Integer.toString(BTrek.getBStn1()))||unLoadDataRow.elementAt(0).toString().equals(Integer.toString(BTrek.getBStn2()))
                  ||unLoadDataRow.elementAt(0).toString().equals(Integer.toString(BTrek.getBStn3()))||unLoadDataRow.elementAt(0).toString().equals(Integer.toString(BTrek.getBStn4()))
                  ||unLoadDataRow.elementAt(0).toString().equals(Integer.toString(BTrek.getBStn5()))||unLoadDataRow.elementAt(0).toString().equals(Integer.toString(BTrek.getBStn6()))
                  ||unLoadDataRow.elementAt(0).toString().equals(Integer.toString(BTrek.getBStn7()))||unLoadDataRow.elementAt(0).toString().equals(Integer.toString(BTrek.getBStn8()))){
                    psSelQuery_Bridge.setString(1, unLoadDataRow.elementAt(0).toString());
                     BufAssignVec = BTrek.getDB().preQueryToVector(psSelQuery_Bridge);
                 }else{//0004891651
                    psSelectQuery.setString(1, unLoadDataRow.elementAt(0).toString());
                    psSelectQuery.setString(2, prodID);
                    BufAssignVec = BTrek.getDB().preQueryToVector(psSelectQuery);
               }
               if(BufAssignVec.size()>0)
               {
                   Vector BufAssignVecRow =(Vector)BufAssignVec.elementAt(0);
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(2).toString());//Bufferline Stn
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(1).toString());//Mono
                   unloadAssignVecRow.add(designcode);//designCode
                   unloadAssignVecRow.add(designDesc);//designDesc
                   unloadAssignVecRow.add(colorCode);//colorCode
                   unloadAssignVecRow.add(newColor);//RGB
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(4).toString());//size
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(4).toString());//curAmt
                   unloadAssignVecRow.add(totalPcs);//TotalPcs
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(1).toString());//opcode
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(0).toString());//gotostn
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(3).toString());//outpcs
                   
                   if(BufAssignVecRow.elementAt(6).toString().trim().equals("Y"))
                      unloadAssignVecRow.add(new Boolean(true));
                   else
                      unloadAssignVecRow.add(new Boolean(false));
                   
                   unloadAssignVec.add(unloadAssignVecRow);
               }
               else
               {
            
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(0).toString());//Bufferline Stn
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(1).toString());//Mono
                   unloadAssignVecRow.add(designcode);//designCode
                   unloadAssignVecRow.add(designDesc);//designDesc
                   unloadAssignVecRow.add(colorCode);//colorCode
                   unloadAssignVecRow.add(newColor);//RGB
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(4).toString());//size
                   unloadAssignVecRow.add("0");//curAmt
                   unloadAssignVecRow.add(totalPcs);//TotalPcs
                   unloadAssignVecRow.add("");//opcode
                   unloadAssignVecRow.add("");//gotostn
                   unloadAssignVecRow.add("");//outpcs
                   unloadAssignVecRow.add(new Boolean(false));
                   unloadAssignVec.add(unloadAssignVecRow);
//                  }
//                  else
//                  {
//                      JOptionPane.showMessageDialog(null,"Exceed the limit", BTrek.getRBString("Message"), 1); 
//                  }
               }
           }

           MyTableModel myModel = new MyTableModel(unloadAssignVec, colName) ;
           unload1DBTable.setModel(myModel);  

           setUpOpCodeColumn(unload1DBTable, unload1DBTable.getColumnModel().getColumn(9));
           setUpGoToStnColumn(unload1DBTable, unload1DBTable.getColumnModel().getColumn(10));

           setUpColorRenderer(unload1DBTable);
           myModel.addTableModelListener(this); 

        } 
        catch (Exception ex)
        {
             JOptionPane.showMessageDialog(null,ex.getMessage()+"\n"+ex, BTrek.getRBString("Message"), 1);
        }
        
        Vector altPosVec = new Vector(); 
       // altPosVec.add(new Integer(2));
        Vector centerColVec = new Vector();
//        centerColVec.add(new Integer(3));
//        centerColVec.add(new Integer(5));
//        centerColVec.add(new Integer(7));
       unload1DBTable.setDefaultRenderer(Color.class, new ProdTableCellRenderer(altPosVec, centerColVec, unload1DBTable));
        
        TableColumn column = null;
        int [] widthSize = {70,100,100,140,70,50,70,80,80,80,80,80,120};
        TableColumnModel tcm = unload1DBTable.getColumnModel();
        
        for(int j=0; j < unload1DBTable.getRowCount(); j++){
         if(((Boolean)unload1DBTable.getValueAt(j,12)).booleanValue()){
             altPosVec.add(new Integer(j));
         }
         unload1DBTable.setDefaultRenderer(String.class, new ProdAssigncolcolor(altPosVec));
         unload1DBTable.setDefaultRenderer(Integer.class, new ProdAssigncolcolor(altPosVec, SwingConstants.CENTER));
         TableColumn tc = null;
         
        for(int i=0; i < widthSize.length; i++)
        {
            tc = unload1DBTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);
           
            if(i==0||i==9 || i==10){
                tc.setCellRenderer(new ProdAssigncolcolor(altPosVec, SwingConstants.CENTER));
            }
            if(i==7){
                tc.setCellRenderer(new ProdAssigncolcolor(altPosVec, SwingConstants.RIGHT));
            }
        }
    }
    }
 
    public void displayUnloading1Datanew(){
        unLoadData = new Vector();
        String designcode,designDesc,colorCode,prodID;
        designcode=designDesc=colorCode=prodID="";
        int RGBValue,totalPcs;
        RGBValue=totalPcs=0;
        
        Color newColor;
        try 
        {
            String WorkStation=BTrek.getLoad_unload_stns();
         //   String WorkSta=BTrek.WORK_STATIONS;
            String[] wStationsList = WorkStation.trim().split(",");
            unload1Stn = wStationsList[0];  

            //psBufStnDBStr.setString(1, BTrek.getProductionLine());
            unLoadData = BTrek.getMasterDB().preQueryToVector(psBufStnDBStr);
            
            Vector unloadAssignVec= new Vector();

            for(int j=0;j<unLoadData.size();j++)
            {
                Vector unLoadDataRow= (Vector)unLoadData.elementAt(j);
                designcode=unLoadDataRow.elementAt(2).toString();
                
                prodID=unLoadDataRow.elementAt(1).toString()+unLoadDataRow.elementAt(3).toString()+unLoadDataRow.elementAt(4).toString(); 
                
                Vector unloadAssignVecRow = new Vector();
                psGetDesignDescQuery.setString(1, designcode);
                ResultSet rs= psGetDesignDescQuery.executeQuery(); 
                while(rs.next())
                {
                   designDesc = rs.getString("DESIGNNAME");
                }
                rs.close();
                
                colorCode= unLoadDataRow.elementAt(3).toString(); 
                psGetRGBQuery.setString(1, colorCode);
                ResultSet rsColor= psGetRGBQuery .executeQuery(); 
                
                while(rsColor.next())
                {
                    RGBValue = rsColor.getInt("RGB");
                }rsColor.close();
                
               newColor = new Color(RGBValue);  
               
               psGetTotalPcsQuery.setString(1, unLoadDataRow.elementAt(5).toString());
               psGetTotalPcsQuery.setString(2, unLoadDataRow.elementAt(0).toString());
               
               ResultSet rsTotal= psGetTotalPcsQuery.executeQuery(); 
               while(rsTotal.next())
               {
                   totalPcs = rsTotal.getInt("TotalPcs");
               } rsTotal.close();
               
               psSelectQuery.setString(1, unLoadDataRow.elementAt(0).toString());
               psSelectQuery.setString(2, prodID);
               Vector BufAssignVec = BTrek.getDB().preQueryToVector(psSelectQuery);
               if(BufAssignVec.size()>0)
               {
                   Vector BufAssignVecRow =(Vector)BufAssignVec.elementAt(0);
                   
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(2).toString());//Bufferline Stn
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(1).toString());//Mono
                   unloadAssignVecRow.add(designcode);//designCode
                   unloadAssignVecRow.add(designDesc);//designDesc
                   unloadAssignVecRow.add(colorCode);//colorCode
                   unloadAssignVecRow.add(newColor);//RGB
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(4).toString());//size
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(4).toString());//curAmt
                   unloadAssignVecRow.add(totalPcs);//TotalPcs
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(1).toString());//opcode
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(0).toString());//gotostn
                   unloadAssignVecRow.add(BufAssignVecRow.elementAt(3).toString());//outpcs
                   
                   if(BufAssignVecRow.elementAt(6).toString().trim().equals("Y"))
                      unloadAssignVecRow.add(new Boolean(true));
                   else
                      unloadAssignVecRow.add(new Boolean(false));
                   
                   unloadAssignVec.add(unloadAssignVecRow);
               }
               else
               {
//                   ResultSet rsCnt= psUnloadingCntQuery.executeQuery(); 
//                   while(rsCnt.next())
//                   {
//                       unloadingCnt  = rsCnt.getInt("TotalCount");
//                   } rsCnt.close();
//                   
//                   if(unloadingCnt<2)
//                   {
//                        //JOptionPane.showMessageDialog(null,"Exceed the limit", BTrek.getRBString("Message"), 1);
//                   
//                   
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(0).toString());//Bufferline Stn
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(1).toString());//Mono
                   unloadAssignVecRow.add(designcode);//designCode
                   unloadAssignVecRow.add(designDesc);//designDesc
                   unloadAssignVecRow.add(colorCode);//colorCode
                   unloadAssignVecRow.add(newColor);//RGB
                   unloadAssignVecRow.add(unLoadDataRow.elementAt(4).toString());//size
                   unloadAssignVecRow.add("0");//curAmt
                   unloadAssignVecRow.add(totalPcs);//TotalPcs
                   unloadAssignVecRow.add("");//opcode
                   unloadAssignVecRow.add("");//gotostn
                   unloadAssignVecRow.add("");//outpcs
                   unloadAssignVecRow.add(new Boolean(false));
                   unloadAssignVec.add(unloadAssignVecRow);
//                  }
//                  else
//                  {
//                      JOptionPane.showMessageDialog(null,"Exceed the limit", BTrek.getRBString("Message"), 1); 
//                  }
               }
            }

               MyTableModel myModel = new MyTableModel(unloadAssignVec, colName) ;
               unload1DBTable.setModel(myModel);  
               
               setUpOpCodeColumn(unload1DBTable, unload1DBTable.getColumnModel().getColumn(9));
               setUpGoToStnColumn(unload1DBTable, unload1DBTable.getColumnModel().getColumn(10));
               
               setUpColorRenderer(unload1DBTable);
               myModel.addTableModelListener(this); 

        } 
        catch (Exception ex)
        {
             JOptionPane.showMessageDialog(null,ex.getMessage()+"\n"+ex, BTrek.getRBString("Message"), 1);
        }
   }
    
   public void setUpOpCodeColumn(JTable table,
                                 TableColumn opCodeColumn) {

        opCodeColumn.setCellEditor(new DefaultCellEditor(opCodeCB1));
 
        //Set up tool tips for the sport cells.
        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer();
        renderer.setToolTipText("Click for combo box");
        opCodeColumn.setCellRenderer(renderer);
    } 
    
   public void setUpGoToStnColumn(JTable table,
                                 TableColumn goToStnColumn) {

        goToStnColumn.setCellEditor(new DefaultCellEditor(goToStnCB));
 
        //Set up tool tips for the sport cells.setUpGoToStnColumn
        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer();
        renderer.setToolTipText("Click for combo box");
        goToStnColumn.setCellRenderer(renderer);
    } 

    public void unload1EditAction(){
        unL1EditBtn.addActionListener(new ActionListener() 
        {
            public void actionPerformed(ActionEvent e) 
            {
                EditAction();
//                displayUnloading1Data();
//                unload1DBTable.setEnabled(true);
//                
//                setUN1FormEditable(true);
//
//                Vector altPosVec = new Vector();
//                Vector columVec = new Vector();
//                
//                ((MyTableModel)unload1DBTable.getModel()).setStartEditColumn(9);
//                
//                for(int j=0; j < unload1DBTable.getRowCount(); j++)
//                {
//                   try 
//                   {
//                    TableColumnModel tcm = unload1DBTable.getColumnModel();
//                    for(int i=1; i < unload1DBTable.getColumnCount(); i++)
//                    {
//                        TableColumn tc = tcm.getColumn(i);
//                        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
//                        colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
//                        colRenderer.setBackground(Color.LIGHT_GRAY);
//                    }//end i for loop
//                   } 
//                   catch (Exception ex)
//                   {
//                      Logger.getLogger(ProdAssign.class.getName()).log(Level.SEVERE, null, ex);
//                   }
//                }//end j for loop
           }
        });
    }
    
    public void EditAction()
    {
        displayUnloading1Data();
        unload1DBTable.setEnabled(true);

        setUN1FormEditable(true);

        Vector altPosVec = new Vector();
        Vector columVec = new Vector();

        ((MyTableModel)unload1DBTable.getModel()).setStartEditColumn(9);

        for(int j=0; j < unload1DBTable.getRowCount(); j++)
        {
           try 
           {
            TableColumnModel tcm = unload1DBTable.getColumnModel();
            for(int i=1; i < unload1DBTable.getColumnCount(); i++)
            {
                TableColumn tc = tcm.getColumn(i);
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                colRenderer.setBackground(Color.LIGHT_GRAY);
            }//end i for loop
           } 
           catch (Exception ex)
           {
              Logger.getLogger(ProdAssign.class.getName()).log(Level.SEVERE, null, ex);
           }
           deletebstnassign();
        }//end j for loop
    }
    
    
    public void unload1CancelAction(){
        unL1CancelBtn.addActionListener(new ActionListener() 
        {
            public void actionPerformed(ActionEvent e) 
            {
                unload1DBTable.setEnabled(false);
                setUN1FormEditable(false);
                displayUnloading1Data();
            }
        });
    }
    
    
    public void unload1SaveAction()
    {
        unL1SaveButton.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e) 
            {
                try
                {
                    int unloadingCnt=0;
                    String curLoading="";
                    deletebstnassign();
                    for(int j=0; j < unload1DBTable.getRowCount(); j++)
                    {
                        int curAmt,outAmt;
                        curAmt=outAmt =0;
                        String opCode,goToStn,loadingVal;
                        opCode=goToStn=loadingVal="";
                        
//                        if(((Boolean)unload1DBTable.getValueAt(j,12)).booleanValue()){
                            
                            //validation start
//                           if(unload1DBTable.getValueAt(j,9).toString().trim().isEmpty())
//                           {
//                             JOptionPane.showMessageDialog(null,"Please Select OpCode", BTrek.getRBString("Message"), 1);
//                             return;
//                           }
//                           if(unload1DBTable.getValueAt(j,10).toString().trim().isEmpty())
//                           {
//                             JOptionPane.showMessageDialog(null,"Please Select GoToStn", BTrek.getRBString("Message"), 1);
//                             return;
//                           }
//                           if(unload1DBTable.getValueAt(j,11).toString().trim().isEmpty())
//                           {
//                             JOptionPane.showMessageDialog(null,"Please Enter OutBuffer Amount", BTrek.getRBString("Message"), 1);
//                             return;
//                           }
                            //validation End
                        
                          
                        if(!unload1DBTable.getValueAt(j,9).toString().trim().isEmpty() && !unload1DBTable.getValueAt(j,10).toString().trim().isEmpty() && !unload1DBTable.getValueAt(j,11).toString().trim().isEmpty())
                        {
                           String prodId=unload1DBTable.getValueAt(j,1).toString()+unload1DBTable.getValueAt(j,4).toString()+unload1DBTable.getValueAt(j,6).toString();
                           
                           psGetBufStnByProdID.setString(1, prodId);
                           Vector prodIDDetails= BTrek.getMasterDB().preQueryToVector(psGetBufStnByProdID);
                           
                           if(prodIDDetails!=null && prodIDDetails.size()>0)
                           {
                            psUnloadingCntQuery.setString(1, prodId);
                            psUnloadingCntQuery.setString(2, unload1DBTable.getValueAt(j,0).toString()); 
                            if(((Boolean)unload1DBTable.getValueAt(j,12)).booleanValue())
                               loadingVal ="Y";
                            else
                               loadingVal ="N"; 

                            int totalAmt=0;int enterOutAmt=0;int currentAmt=0;

                            totalAmt=Integer.parseInt(unload1DBTable.getValueAt(j,8).toString());
                            currentAmt=Integer.parseInt(unload1DBTable.getValueAt(j,7).toString());

                            if(!unload1DBTable.getValueAt(j,11).toString().trim().isEmpty())
                               enterOutAmt = Integer.parseInt(unload1DBTable.getValueAt(j,11).toString());

                            if(totalAmt<=0 && currentAmt>0 && !((Boolean)unload1DBTable.getValueAt(j,12)).booleanValue())
                            {
                               try
                               {
                                   String updateBufAssign="Update BUFASSIGNDB set CURLOADING='N' where PRODID=?";
                                   PreparedStatement psUpdateBufAssign =BTrek.getDB().getPreStat(updateBufAssign);
                                   psUpdateBufAssign.setString(1, prodId);
                                   BTrek.getDB().preQueryToUpdateDB(psUpdateBufAssign);
                                
                                   continue;
                               }
                               catch(Exception ex)
                               {
                                   ex.printStackTrace();
                               }
                           }
                           
                           psSelectQuery.setString(1, unload1DBTable.getValueAt(j,0).toString());
                           psSelectQuery.setString(2, prodId);
                           Vector BufAssignVec = BTrek.getDB().preQueryToVector(psSelectQuery); 
                           if((!unload1DBTable.getValueAt(j,1).toString().equals("Bridge"))&&(!unload1DBTable.getValueAt(j,6).toString().equals("Bridge"))){
                                if(enterOutAmt>(totalAmt+currentAmt))
                                {
                                   JOptionPane.showMessageDialog(null, "Out Amount Cannot be Greater than TotalAmt("+prodId +")");
                                   displayUnloading1Data();
                                   EditAction();
                                   return;
                                }
                                else if(enterOutAmt<=0 && ((Boolean)unload1DBTable.getValueAt(j,12)).booleanValue())
                                {
                                   JOptionPane.showMessageDialog(null, "Design "+prodId +" OutAmount is 0.Cannot Start Unloading");
                                   displayUnloading1Data();
                                   EditAction();
                                   return;
                                }
                           }
                           
                           if(BufAssignVec.size()>0)
                           {
                               curAmt=Integer.parseInt(((Vector)BufAssignVec.elementAt(0)).elementAt(4).toString().trim());
                               curLoading=((Vector)BufAssignVec.elementAt(0)).elementAt(6).toString().trim();
                               opCode=((Vector)BufAssignVec.elementAt(0)).elementAt(1).toString().trim();
                               goToStn=((Vector)BufAssignVec.elementAt(0)).elementAt(0).toString().trim();
                               outAmt=Integer.parseInt(((Vector)BufAssignVec.elementAt(0)).elementAt(3).toString().trim());
                               
//                             if(!opCode.equals(unload1DBTable.getValueAt(j,9).toString().trim()) || !goToStn.equals(unload1DBTable.getValueAt(j,10).toString().trim())
//                                       || !outAmt.equals(unload1DBTable.getValueAt(j,11).toString().trim()) || !curLoading.equals(loadingVal))
                               if(!opCode.equals(unload1DBTable.getValueAt(j,9).toString().trim()) || !goToStn.equals(unload1DBTable.getValueAt(j,10).toString().trim())
                                       || !(outAmt==Integer.parseInt(unload1DBTable.getValueAt(j,11).toString().trim())) || !curLoading.equals(loadingVal))
                               {
                                   
//                                   ResultSet rsCnt= psUnloadingCntQuery.executeQuery(); 
//                                   while(rsCnt.next())
//                                   {
//                                       unloadingCnt  = rsCnt.getInt("TotalCount");
//                                   }
//                                   rsCnt.close();
                                   
                                   unloadingCnt=0;
                                   for(int k=0; k < unload1DBTable.getRowCount(); k++)
                                   {
                                      if(((Boolean)unload1DBTable.getValueAt(k,12)).booleanValue())
                                          unloadingCnt++;
                                   }

                                   if(unloadingCnt>2 && loadingVal.equals("Y"))
                                   {
                                       JOptionPane.showMessageDialog(null,"At a Time only  2 Designs are Allowed", BTrek.getRBString("Message"), 1);
                                       displayUnloading1Data();
                                       EditAction();
                                       return;
                                   }
                                   
                                   if(curAmt>=1 && curLoading.equals("Y") && curAmt<outAmt)
                                   {
                                       JOptionPane.showMessageDialog(null,"Design (" +prodId +") is processing.Unable to Stop", BTrek.getRBString("Message"), 1);
                                        displayUnloading1Data();
                                       return;
                                   }
                                   else
                                   {
                                       psSelectQuery.setString(1, unload1DBTable.getValueAt(j,0).toString());
                                       psSelectQuery.setString(2, prodId);
                                       Vector BufAssignVec1 = BTrek.getDB().preQueryToVector(psSelectQuery);
                                       String cur_Amt = " ";
                                       if(BufAssignVec1.size()>0){
                                            Vector BufAssignVecRow =(Vector)BufAssignVec1.elementAt(0);
                                            cur_Amt = BufAssignVecRow.elementAt(4).toString();//curAmt
                                       }
                                   
                                       psBufAssignUpdateQuery.setString(1, unload1DBTable.getValueAt(j,9).toString());//opcode
                                       psBufAssignUpdateQuery.setString(2, unload1DBTable.getValueAt(j,10).toString()); //inStn(gotostn) 
                                       psBufAssignUpdateQuery.setString(3, unload1DBTable.getValueAt(j,11).toString()); //OutBufferAmt

                                       if(((Boolean)unload1DBTable.getValueAt(j,12)).booleanValue())//
                                       {
                                         psBufAssignUpdateQuery.setString(4,"Y");
                                         psBufAssignUpdateQuery.setString(5, "0");
                                       }
                                       else
                                       {
                                         psBufAssignUpdateQuery.setString(4,"N");
                                         if(!" ".equals(cur_Amt))
                                            psBufAssignUpdateQuery.setString(5, cur_Amt);
                                         else
                                            psBufAssignUpdateQuery.setString(5, unload1DBTable.getValueAt(j,7).toString());
                                       }

                                       psBufAssignUpdateQuery.setString(6, unload1DBTable.getValueAt(j,0).toString());//outstn(Bufferline)
                                       psBufAssignUpdateQuery.setString(7, prodId);//prodid
                                       BTrek.getDB().preQueryToUpdateDB(psBufAssignUpdateQuery);
                                   }
                               }
                           }
                           else
                           {
                               unloadingCnt=0;
                               for(int k=0; k < unload1DBTable.getRowCount(); k++)
                               {
                                  if(((Boolean)unload1DBTable.getValueAt(k,12)).booleanValue())
                                      unloadingCnt++;
                               }
                               
                               if(unloadingCnt>2 && loadingVal.equals("Y"))
                               {
                                   JOptionPane.showMessageDialog(null,"At a Time only  2 Designs are Allowed", BTrek.getRBString("Message"), 1);
//                                   unload1DBTable.setEnabled(false);
//                                   setUN1FormEditable(false);
                                   displayUnloading1Data();
                                   EditAction();
                                   return;
                               }
                               
                               psBufAssignInsertQuery.setString(1, BTrek.getProductionLine()); //ProdLine;
                               psBufAssignInsertQuery.setString(2, unload1DBTable.getValueAt(j,10).toString()); // inStn(gotostn)  
                               psBufAssignInsertQuery.setString(3, unload1DBTable.getValueAt(j,9).toString()); //opcode
                               psBufAssignInsertQuery.setString(4, unload1DBTable.getValueAt(j,0).toString());//outstn(Bufferline)
                               psBufAssignInsertQuery.setString(5, unload1DBTable.getValueAt(j,11).toString()); //OutBufferAmt
                               psBufAssignInsertQuery.setInt(6, Integer.parseInt(unload1DBTable.getValueAt(j,7).toString()));//curAmt
                               psBufAssignInsertQuery.setString(7, prodId); //prodid
                               
                               if(((Boolean)unload1DBTable.getValueAt(j,12)).booleanValue())
                                 psBufAssignInsertQuery.setString(8, "Y");//curloading
                               else
                                 psBufAssignInsertQuery.setString(8, "N");//curloading  
                               BTrek.getDB().preQueryToUpdateDB(psBufAssignInsertQuery);
                           }
                        }
                    }
                    }
                    unload1DBTable.setEnabled(false);
                    setUN1FormEditable(false);
                    displayUnloading1Data();
                    BTrek.gettcpclient().sendData("stationassign!");
                }
                catch(Exception ex)
                {
                    ex.printStackTrace();
                }
            }
        });
    }

     private void setUpColorRenderer(JTable table) {
        table.setDefaultRenderer(Color.class,
                new ColorRenderer(true));
    }
     
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame()
    {
        //call the generic show()
        UnloadFrame.show();
        displayUnloading1Data();
        unload1DBTable.setEnabled(false);

        setUN1FormEditable(false);

        if(UnloadFrame.getState() == Frame.ICONIFIED){
           UnloadFrame.setState(Frame.NORMAL);
        }
        UnloadFrame.toFront();
    }
    
     private void setUN1FormEditable(boolean flag){
        unL1AddRowBtn.setEnabled(flag);
        unL1SaveButton.setEnabled(flag);
        unL1RemoveRowBtn.setEnabled(flag);
        chk1OneTimeLoop.setEnabled(flag);
        opCodeCB1.setEnabled(flag);
        lblOpCode1.setEnabled(flag);
     }

    /************************************************
     * Create close button
     ************************************************/
    private JButton createCloseButton()
    {
        JButton CloseButton = new JButton(BTrek.getRBString("CloseButton"));
        CloseButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                closeFrame();
            }
        });
        return CloseButton;
    }

    private void closeFrame()
    {
        UnloadFrame.setVisible(false);
        UnloadFrame.dispose();
    }
    public void tableChanged(TableModelEvent e) 
    {
        //boolean is=false;
        if(e.getSource() == unload1DBTable.getModel())
        {
           try 
           {
              int row = e.getFirstRow();
              int column = e.getColumn();
              int r=unload1DBTable.getSelectedRow();
              int c=unload1DBTable.getSelectedColumn();
              
              unload1EditAction();
              //catch any out of range cell activation in the table model
              if(row < 0 || row >= unload1DBTable.getRowCount() ||
                    column < 0 || column >= unload1DBTable.getColumnCount()){
                return;
              }
              if(isEvtRepeat)
              {
                  isEvtRepeat=false;
                  return;
              }
              if((unload1DBTable.getValueAt(row,1).toString().equals("Bridge"))&&(unload1DBTable.getValueAt(row,6).toString().equals("Bridge")))
                  return;
              String prodId=unload1DBTable.getValueAt(row,1).toString()+unload1DBTable.getValueAt(row,4).toString()+unload1DBTable.getValueAt(row,6).toString();

              psSelectQuery.setString(1, unload1DBTable.getValueAt(row,0).toString());
              psSelectQuery.setString(2, prodId);
              Vector BufAssignVec = BTrek.getDB().preQueryToVector(psSelectQuery);

              if(column==11)
              {
                  int totalAmt=0;int outAmt=0;int curAmt=0;
                  
                  totalAmt=Integer.parseInt(unload1DBTable.getValueAt(row,8).toString());
                  if(!unload1DBTable.getValueAt(row,11).toString().trim().isEmpty())
                  outAmt = Integer.parseInt(unload1DBTable.getValueAt(row,11).toString());
                  
                  curAmt=Integer.parseInt(unload1DBTable.getValueAt(row,7).toString());
                  if(totalAmt<=0 && curAmt>0 && ((Boolean)unload1DBTable.getValueAt(row,12)).booleanValue())
                  {
                      try
                      {
                          String updateBufAssign="Update BUFASSIGNDB set CURLOADING='N' where PRODID=?";
                          PreparedStatement psUpdateBufAssign =BTrek.getDB().getPreStat(updateBufAssign);
                          psUpdateBufAssign.setString(1, prodId);
                          BTrek.getDB().preQueryToUpdateDB(psUpdateBufAssign);
                          displayUnloading1Data();
                          EditAction();
                          BTrek.gettcpclient().sendData("stationassign!");
                          return;
                      }
                      catch(Exception ex)
                      {
                          ex.printStackTrace();
                      }
                  }
                  if(outAmt>totalAmt)
                  {
                      JOptionPane.showMessageDialog(null, "Out Amount Cannot be Greater than TotalAmt");
                      if(BufAssignVec.size()>0)
                      {
                         int outAmount=Integer.parseInt(((Vector)BufAssignVec.elementAt(0)).elementAt(3).toString().trim());
                         if(outAmount>totalAmt)
                             unload1DBTable.setValueAt("0", row, 11);
                         else
                             unload1DBTable.setValueAt(outAmount, row, 11);
                      }  
                      else
                          unload1DBTable.setValueAt("0", row, 11);
                      unload1DBTable.requestFocus();
                      return;
                  }
              }
              
              if(column==12 || column==11 || column==10 || column==9)
              {
                  int curAmt,outAmt;
                  curAmt=outAmt=0;
                  
                  String opCode,goToStn,loadingVal,curLoading;
                  opCode=goToStn=loadingVal=curLoading="";
                  if(BufAssignVec.size()>0)
                  {
                      curAmt=Integer.parseInt(((Vector)BufAssignVec.elementAt(0)).elementAt(4).toString().trim());
                      curLoading=((Vector)BufAssignVec.elementAt(0)).elementAt(6).toString().trim();
                      opCode=((Vector)BufAssignVec.elementAt(0)).elementAt(1).toString().trim();
                      goToStn=((Vector)BufAssignVec.elementAt(0)).elementAt(0).toString().trim();
                      outAmt=Integer.parseInt(((Vector)BufAssignVec.elementAt(0)).elementAt(3).toString().trim());
                  }
                  
                  if(((Boolean)unload1DBTable.getValueAt(row,12)).booleanValue())
                     loadingVal ="Y";
                  else
                     loadingVal ="N"; 
                  
                  Store_Prodid = prodId;
                  if(curAmt>=1 && curLoading.equals("Y") && curAmt<outAmt)
                  {
                     JOptionPane.showMessageDialog(null,prodId +" is processing.Unable to Stop");
                     isEvtRepeat=true;
                     if(column==9)
                       unload1DBTable.setValueAt(opCode, row, 9);
                     else if(column==10)
                       unload1DBTable.setValueAt(goToStn, row, 10);
                     else if(column==11)
                       unload1DBTable.setValueAt(outAmt, row, 11);
                     else if(column==12)
                       unload1DBTable.setValueAt(true, row, 12);
                      return;
                  }
              }
           }
           catch (Exception ex) 
           {
                Logger.getLogger(ProdAssign.class.getName()).log(Level.SEVERE, null, ex);
           }
        }
    }
    /**********************
     * Create WindowEventListener
     **********************/
    public void windowOpened(WindowEvent e)
    {
        //Called just after the listened-to internal frame has been shown for the first time.
        //System.out.println("IF opened");
    }
    public void windowClosing(WindowEvent e)
    {
        
        // to make sure that all Database is closed probably, when it is about to exit
        closeFrame();
    }
    public void windowClosed(WindowEvent e)
    {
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
        BTrek.getColorSize().setAlwaysOnTop(false);
        Image icon = null;
        try
        {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        }
        catch (IOException ex) 
        {
            Logger.getLogger(UnloadStnAssign.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
       // throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
      //  throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }


    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
      //  throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void mouseReleased(MouseEvent e) {
      //  throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void mouseEntered(MouseEvent e) {
      //  throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void mouseExited(MouseEvent e) {
      //  throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}