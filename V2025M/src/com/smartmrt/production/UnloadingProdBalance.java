// $Id: ProdAssign.java,v 1.5 2006/02/06 01:46:19 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 11, 2004
 * Modified by Su Su
 * Date:2012
 * Copywrite to Singapore Machinery Co., Pte Ltd
 * Modified for Client 20120928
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

public class UnloadingProdBalance extends JPanel
            implements ActionListener, ListSelectionListener, MouseListener, TableModelListener, CaretListener
{
    // ----------- global variables --------
    JPanel prodPanel;
    SimpleInternalFrame prodFrame;
    ToolBarButton exitIconButton;
    JButton closeButton;
    String prodIDValue_copy;
    static int tableWidth = 550;
    static int tableHeight = 500;
//    static int dividerPos = 680;
    static int dividerPos = 570;
    public static String frameName="";
    static String designCode,designDesc;
    JTable prodTable;
    JTable prodAssignTable,viewDetailTable;
    JScrollPane prodSclPane;
    JTable loadCurrentTable;

    Vector prodColName,bufOutDetailColName,bufInDetailColName;
    Vector prodAssignColName;
    Vector loadStnVec;
    Vector stAssignVec;
    Vector prodDataVec;  //used as a tmp vector to store all the production data
    Vector prodInfoVec;  //used the store the actual display Vector in the prodTable
    Vector prodMOVec = new Vector(); //used as a tmp vector to store each MO production data & its correspond first color and size
    Vector DesignSeqVec;
    Vector yellowRowVec = new Vector();
    
    Vector bufOutDetailVec,bufInDetailVec;
    
    static String COMBINE_STR_VALUE = " - ";
    static String COMBINE_INT_VALUE = "0";
    static String Prod_Line = BTrek.getProductionLine();

    boolean viewSingleFlag = false;
    boolean viewMOFlag = false;
    boolean stnassingFlag = false;
    boolean ProAssign_mouseclick = false;

    Vector prodAssignVec = new Vector();
    Vector prodAssignCopyVec = new Vector();

    int[] combineAssignIndex;
    boolean combineAssignFlag = false;
    static String path;
    static int DEFAULT_ASSIGN_COL_SIZE = 18;
    static int totalSeq=2;
    int VIEW_OPTION_COLUMN = 8;
    MyTableModel currentTableModel;
    static String CombinedStr = BTrek.getRBString("PACombined");
    // --------- edit design seq frame ---------------
    ModDesignSeq editSeqFrame;
    // ---------- Query to Database -------------------- 
     public static String MasterDb_IP ,LocalDb_IP;
//    String prodSelAllQuery = "SELECT P.MONo AS MONO, M.DesignNo AS DSNNO, M.DesignDesc AS DSNDESC, "+
//                             "P.DesignColor AS DSNCOLOR, C.RGB AS RGB, P.DesignSize AS DSNSIZE, MQ.OrderQtty AS OQTY "+
//                             "FROM ONLINEBTREKDB.dbo.Production P, ONLINEBTREKDB.dbo.MO M, "
//                             +"ONLINEBTREKDB.dbo.MOQuantity MQ, ONLINEBTREKDB.dbo.Color_DB C "+
//                             "WHERE P.MONo=M.MONo AND "+
//                             "P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND "+
//                             "P.DesignColor=C.Color AND "+
//                             "M.STATUS != 'COMP' AND "+
//                             "P.ProdID IN (SELECT E.ProdID FROM CLIENTDB.dbo.Ewl E WHERE E.CurWkDate=?) "+
//                             "ORDER BY P.MONo, P.DesignColor, P.DesignSize, M.DesignNo";
    
// String prodSelQuery =      "SELECT P.MONo AS MONO, M.DesignNo AS DSNNO, M.DesignDesc AS DSNDESC,\n" +
//                            "P.COLOR AS DSNCOLOR, C.RGB AS RGB, P.Size AS DSNSIZE, MQ.OrderQtty AS OQTY \n" +
//                            "FROM GLOBALBUFDB.dbo.PRODUCTIONDB P, GLOBALBUFDB.dbo.MO M, \n" +
//                            "GLOBALBUFDB.dbo.MOQuantity MQ, GLOBALBUFDB.dbo.COLORDB C\n" +
//                            "WHERE P.MONo=M.MONo AND \n" +
//                            "P.MONo=MQ.MONo AND P.Color=MQ.DesignColor AND P.Size=MQ.Sizes AND \n" +
//                            "P.Color=C.COLORCODE AND \n" +
//                            "M.STATUS != 'COMP' AND \n" +
//                            "p.PRODID in(select PRODID from LOCALBUFDB.dbo.STATIONREPORT)\n" +
//                            "ORDER BY P.MONo, P.Color, P.Size, M.DesignNo";   
    
// String prodSelQuery =      "SELECT P.MONo AS MONO, M.DesignNo AS DSNNO, M.DesignDesc AS DSNDESC,\n" +
//                            "P.COLOR AS DSNCOLOR, C.RGB AS RGB, P.Size AS DSNSIZE, MQ.OrderQtty AS OQTY \n" +
//                            "FROM ["+BTrek.getMASTERIPAddr()+"].GLOBALBUFDB.dbo.PRODUCTIONDB P,["+BTrek.getMASTERIPAddr()+"].GLOBALBUFDB.dbo.MO M, \n" +
//                            "["+BTrek.getMASTERIPAddr()+"].GLOBALBUFDB.dbo.MOQuantity MQ,["+BTrek.getMASTERIPAddr()+"].GLOBALBUFDB.dbo.COLORDB C\n" +
//                            "WHERE P.MONo=M.MONo AND \n" +
//                            "P.MONo=MQ.MONo AND P.Color=MQ.DesignColor AND P.Size=MQ.Sizes AND \n" +
//                            "P.Color=C.COLORCODE AND \n" +
//                            "M.STATUS != 'COMP' AND \n" +
//                            "p.PRODID in(select PRODID from ["+BTrek.getDBIPAddr()+"].LOCALBUFDB.dbo.STATIONREPORT where CURWKDATE='"+BTrek.getWorkShift().getCurWkDate()+"')\n" +
//                            "ORDER BY P.MONo, P.Color, P.Size, M.DesignNo";   

    
//     static String prodSelQuery= "SELECT p.DSCODE,d.DESCRIPTION,p.COLOR,c.RGB, p.SIZE,m.ORDERQTY\n" +
//                                "FROM PRODUCTIONDB p join DESIGNCODEDB d on d.DESIGNCODE=p.DSCODE join COLORDB c on c.COLORCODE=p.COLOR\n" +
//                                "join MOORDERDB m on m.DESIGNCODE=p.DSCODE and m.COLORCODE=p.COLOR and m.SIZECODE=p.SIZE "
//    + "and p.PRODID in(select PRODID from LOCALBUFDB.dbo.STATIONREPORT)";
    
    String getLSTNASSIGNDB="SELECT  BUFFERSTATION, PRODID, SEQNO FROM LSTNASSIGNDB where PRODID =? and PRODLINE=? order by seqno";

    static PreparedStatement psProdSelQuery;

//    static PreparedStatement psgetLSTNASSIGNDB;
    
    
    public UnloadingProdBalance(){
        super(new BorderLayout());

        //initPreparedStatement();
        
        prodColName = new Vector();
       
        prodColName.add("MONO");
        prodColName.add(BTrek.getRBString("TCMODesignCode"));
        prodColName.add(BTrek.getRBString("TCMODesignDescS"));
        prodColName.add(BTrek.getRBString("TCCSDBColor"));
        prodColName.add("");
        prodColName.add(BTrek.getRBString("TCCSDBSize"));
        prodColName.add(BTrek.getRBString("TCNPOrderQty"));

        prodAssignColName = new Vector();
        prodAssignColName.add("OPCode");
        prodAssignColName.add("PieceRate");
        prodAssignColName.add("SAM");
        prodAssignColName.add("Emp ID");
        prodAssignColName.add("Station ID");
        prodAssignColName.add("Out Pieces");
        prodAssignColName.add("In Pieces");
        
        prodPanel = this;
        createContent();
       // displayProd();
    }

    private void initPreparedStatement(){
        //execute the prestatement
//        String prodSelQuery =      "SELECT P.MONo AS MONO, M.DesignNo AS DSNNO, M.DesignDesc AS DSNDESC,\n" +
//                            "P.COLOR AS DSNCOLOR, C.RGB AS RGB, P.Size AS DSNSIZE, MQ.OrderQtty AS OQTY \n" +
//                            "FROM ["+BTrek.getMASTERIPAddr()+"].GLOBALBUFDB.dbo.PRODUCTIONDB P,["+BTrek.getMASTERIPAddr()+"].GLOBALBUFDB.dbo.MO M, \n" +
//                            "["+BTrek.getMASTERIPAddr()+"].GLOBALBUFDB.dbo.MOQuantity MQ,["+BTrek.getMASTERIPAddr()+"].GLOBALBUFDB.dbo.COLORDB C\n" +
//                            "WHERE P.MONo=M.MONo AND \n" +
//                            "P.MONo=MQ.MONo AND P.Color=MQ.DesignColor AND P.Size=MQ.Sizes AND \n" +
//                            "P.Color=C.COLORCODE AND \n" +
//                            "M.STATUS != 'COMP' AND \n" +
//                            "p.PRODID in(select PRODID from ["+BTrek.getDBIPAddr()+"].LOCALBUFDB.dbo.STATIONREPORT where CURWKDATE='"+BTrek.getWorkShift().getCurWkDate()+"')\n" +
//                            "ORDER BY P.MONo, P.Color, P.Size, M.DesignNo";   
        
        String prodSelQuery = "SELECT P.MONo AS MONO, M.DesignNo AS DSNNO, M.DesignDesc AS DSNDESC, "+
                             "P.DesignColor AS DSNCOLOR, C.RGB AS RGB, P.DesignSize AS DSNSIZE, MQ.OrderQtty AS OQTY "+
                             "FROM ONLINE_GLOBALDB.dbo.Production P, ONLINE_GLOBALDB.dbo.MO M, "
                             +"ONLINE_GLOBALDB.dbo.MOQuantity MQ, ONLINE_GLOBALDB.dbo.Color_DB C "+
                             "WHERE P.MONo=M.MONo AND "+
                             "P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND "+
                             "P.DesignColor=C.Color AND "+
                             "M.STATUS != 'COMP' AND "+
                             "P.ProdID IN (SELECT E.ProdID FROM ONLINE_LOCALDB.dbo.Ewl E WHERE E.CurWkDate=?) "+
                             "ORDER BY P.MONo, P.DesignColor, P.DesignSize, M.DesignNo";
        try{
//            if(BTrek.getMASTERIPAddr().equals(BTrek.getInetAddress()) || BTrek.getMASTERIPAddr().toUpperCase().trim().equals(BTrek.getHostName().toUpperCase().trim()) || BTrek.getMASTERIPAddr().toLowerCase().trim().equals("localhost"))
//            {             
                 psProdSelQuery = BTrek.getMasterDB().getPreStat(prodSelQuery);
//            }
//            else
//            {
//                 psProdSelQuery = BTrek.getDB().getPreStat(prodSelQuery);
//            }
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent(){
        prodFrame = new SimpleInternalFrame("Current Production");
        //create the toolbar for the prodFrame
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("PAClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        imagePath = BTrek.getIconPath()+"16x16/many.gif";
        icon = new ImageIcon(imagePath);

        imagePath = BTrek.getIconPath()+"16x16/single.gif";
        icon = new ImageIcon(imagePath);

        // ---- group the view button together ---
        ButtonGroup viewButtonGrp = new ButtonGroup();
     
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();

        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(exitIconButton);
        prodFrame.setContent(createProdPanel());
        prodPanel.add(prodFrame, BorderLayout.CENTER);
    }

    private JPanel createProdPanel(){
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        // ---- create production table -------------
        prodTable = new JTable();
        
        
        ListSelectionModel prodLSM = prodTable.getSelectionModel();
        prodLSM.addListSelectionListener(this);
        prodTable.addMouseListener(this);

        prodSclPane = new JScrollPane(prodTable);
        prodSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        prodSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        prodSclPane.setBorder(new MatteBorder(0,0,1,0,Color.LIGHT_GRAY));

        prodSclPane.getViewport().setBackground(Color.WHITE);
   									  
        CellConstraints cc = new CellConstraints();
        // ---- create table ----------
        prodAssignTable = new JTable();
        
        ListSelectionModel prodAssignLSM = prodAssignTable.getSelectionModel();
        prodAssignLSM.addListSelectionListener(this);
        prodAssignTable.addMouseListener(this);
        JScrollPane prodAssignSclPane = new JScrollPane(prodAssignTable);
        
        prodAssignSclPane.setPreferredSize(new Dimension(700,tableHeight));
        prodAssignSclPane.setMinimumSize(new Dimension(700,tableHeight));
        
        prodAssignSclPane.getViewport().setBackground(Color.WHITE);
        
        // ---------- create button bar --------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);
        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,11,8,11));
        // ----------- put table and button together ---------
        JPanel assignPane = new JPanel(new BorderLayout());
        assignPane.add(prodAssignSclPane, BorderLayout.WEST);
      //  assignPane.add(viewDetailSclPane, BorderLayout.CENTER);
        
        FormLayout prodSearchForm = new FormLayout("F:P:G","F:P,F:P:G");
        PanelBuilder prodSearchBuilder = new PanelBuilder(prodSearchForm);
        prodSearchBuilder.add(prodSclPane, cc.xy(1,2));
        JSplitPane prodSplPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);//VERTICAL_SPLIT);
        prodSplPane.setOneTouchExpandable(true);
        prodSplPane.setDividerLocation(dividerPos);
        prodSplPane.setTopComponent(prodSearchBuilder.getPanel());
        prodSplPane.setBottomComponent(assignPane);
        JPanel overallPane = new JPanel(new BorderLayout());
        overallPane.add(prodSplPane, BorderLayout.CENTER);
        overallPane.add(buttonBar, BorderLayout.SOUTH);
        return overallPane;
    }
	/********************************************
	 * CaretListener
	 *
	 ********************************************/
    public void caretUpdate(CaretEvent e){
            Object source = e.getSource();		
	
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
            BTrek.removeContent(prodPanel);
            prodTable.setEnabled(true);
        }
    }
    /********************************************
     * ListSelectionListenter -- MO Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
       int selectedRow;
       ListSelectionModel lsm = prodTable.getSelectionModel();
       ListSelectionModel lsm_Assign = prodAssignTable.getSelectionModel();

       if(le.getValueIsAdjusting()) {
            return;
       }
       if(le.getSource()==lsm)
       {
            if(lsm.isSelectionEmpty()) {
            setProdAssignInfo(prodTable.getSelectedRow()); // give -1 as no selection
            }
            else
            {
                setProdAssignInfo(prodTable.getSelectedRow());
                selectedRow = prodTable.getSelectedRow();
            }
        }
        if(le.getSource()==lsm_Assign)
        {
            if(lsm_Assign.isSelectionEmpty()) {
            setDetailTableInfo(prodAssignTable.getSelectedRow());
            }
            else
            {
                setDetailTableInfo(prodAssignTable.getSelectedRow());
                selectedRow = prodAssignTable.getSelectedRow();
            }
        }   
    }
    /********************************************
     * MouseListenter -- MO Table
     *
     ********************************************/
    public void mouseClicked(MouseEvent e){

    }
    public void mouseEntered(MouseEvent e){
    }

    public void mouseExited(MouseEvent e){
     //  System.out.print("mouseexit");
    }

    public void mousePressed(MouseEvent e){
        // System.out.print("mousepress");
    }

    public void mouseReleased(MouseEvent e){
       // System.out.print("mousereleased");
    }
    /********************************************
     * TableModelListenter -- ProdAssignTable
     *
     ********************************************/
    public void tableChanged(TableModelEvent e) {

    }
    /********************************************
     * Internal class functions
     *
     ********************************************/
    
    private void redisplayAllProd(){
        //clear all the old rows & and add the original data
        prodInfoVec.clear();
        prodInfoVec = (Vector)prodDataVec.clone();
        constructProdTable();
        viewSingleFlag = false;
        viewMOFlag = false;
        displayProdAssign(); //re display product assign
    }

    private void constructProdTable(){
        String checkloadingempty="";
        int colorCol = 4;
        String prodIDValue=""; String loadstn="";
        try{

        MyTableModel prodDataTM = new MyTableModel(prodInfoVec, prodColName);
        prodTable.setModel(prodDataTM);
        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();

        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(3));
        centerColVec.add(new Integer(5));
        centerColVec.add(new Integer(7));
        
        prodTable.setDefaultRenderer(Color.class, new ProdTableCellRenderer(altPosVec, centerColVec, prodTable));
      //  prodTable.getTableHeader().setReorderingAllowed(false);
    //    prodTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        for(int j=0; j < prodTable.getRowCount(); j++){
         prodTable.setDefaultRenderer(String.class, new ProdAssigncolcolor(altPosVec));
         prodTable.setDefaultRenderer(Integer.class, new ProdAssigncolcolor(altPosVec, SwingConstants.CENTER));
         TableColumn tc = null;
         int [] widthSize = {80,80,120,60,30,60,60};

       //  int [] widthSize = {160,180,80,40,80,100};
         for(int i=0; i < widthSize.length; i++){
            tc = prodTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);

          }
        }
        } 
     catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayProdAssign()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
    }
    private void displayProd(){
        initPreparedStatement();
        int colorCol = 4;
//        try
//        {
//           
//           String addMaster ="EXEC sp_addlinkedserver @server = N'"+BTrek.getMASTERIPAddr()+"',@srvproduct=N'SQL Server';";
//           String SP_addMaster="EXEC sp_addlinkedsrvlogin @useself='FALSE', @rmtsrvname='"+BTrek.getMASTERIPAddr()+"', @rmtuser='sa',  @rmtpassword='1234'";
//           
//           String addLocal ="EXEC sp_addlinkedserver @server = N'"+BTrek.getDBIPAddr()+"',@srvproduct=N'SQL Server';";
//           String SP_addLocal="EXEC sp_addlinkedsrvlogin @useself='FALSE', @rmtsrvname='"+BTrek.getDBIPAddr()+"', @rmtuser='sa',  @rmtpassword='1234'";
//        
//            PreparedStatement psMaster,psMasterlogin,psLocal,psLocallogin;
//            psMaster= BTrek.getMasterDB().getPreStat(addMaster);
//            psMasterlogin= BTrek.getMasterDB().getPreStat(SP_addMaster);
//            psMaster.executeUpdate();
//            psMasterlogin.executeUpdate();
//            
//            psLocal= BTrek.getMasterDB().getPreStat(addLocal);
//            psLocallogin= BTrek.getMasterDB().getPreStat(SP_addLocal);
//            psLocal.executeUpdate();
//            psLocallogin.executeUpdate();
//        }
//        catch(Exception ex)
//        {
//           System.out.println(ex.getMessage()); 
//        }
        
        try
        {
            psProdSelQuery.setDate(1, BTrek.getWorkShift().getCurWkDate());
//            if(BTrek.getMASTERIPAddr().equals(BTrek.getInetAddress()) || BTrek.getMASTERIPAddr().toUpperCase().trim().equals(BTrek.getHostName().toUpperCase().trim()) || BTrek.getMASTERIPAddr().toLowerCase().trim().equals("localhost"))
//            { 
                 prodDataVec = BTrek.getMasterDB().preQueryToVector(psProdSelQuery);
//            }
//            else
//            {
//                 prodDataVec = BTrek.getDB().preQueryToVector(psProdSelQuery);
//            }
            
            int RGBValue = 0;
            for(int i=0; i < prodDataVec.size(); i++)
            {
                RGBValue = Integer.parseInt(((Vector)prodDataVec.elementAt(i)).elementAt(colorCol).toString());
                Color newColor = new Color(RGBValue);
                ((Vector)prodDataVec.elementAt(i)).setElementAt(newColor,colorCol);
           }
            prodInfoVec = (Vector)prodDataVec.clone();
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayProd()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
        constructProdTable();
    }

    private void displayProdAssign(){
        try{
            String prodIDValue = "";
            String bufOutPcs="";
            String bufInPcs="";
            Vector finalDisplayVec =new Vector();
            int selRow = prodTable.getSelectedRow();
             bufOutDetailVec = new Vector();
            if(selRow>=0)
            {
                prodIDValue = prodTable.getValueAt(selRow, 0).toString() + //MO
                              prodTable.getValueAt(selRow, 3).toString() + //color
                              prodTable.getValueAt(selRow, 5).toString();  //size

//                psgetLSTNASSIGNDB.setString(1, prodIDValue);
//                psgetLSTNASSIGNDB.setString(2, BTrek.getProductionLine());
//                Vector lStnAssignDBVec = new Vector();
//                lStnAssignDBVec=BTrek.getDB().preQueryToVector(psgetLSTNASSIGNDB);
//
//                Vector seqNOVec = new Vector();
//
//                for(int i=0;i<lStnAssignDBVec.size();i++)
//                {
//                    Vector lStnAssignDBVecRow = (Vector)lStnAssignDBVec.elementAt(i);
//                    seqNOVec.add(lStnAssignDBVecRow.elementAt(2));
//                }
//                Vector distinctSeqVec = getData(seqNOVec);
//                Collections.sort(distinctSeqVec);

                //String getBufOutStnDetail="select empid,stnid,bufoutpcs from STATIONREPORT where PRODID=?";
                //String getBufOutStnDetail="select empid,stnid,sum(bufoutpcs),sum(BUFINPCS) from STATIONREPORT where PRODID=? group by empid,stnid";
               
                String getBufOutStnDetail="select OPCODE,PCSRATE,SAM,empid,stnid,sum(bufoutpcs),sum(BUFINPCS)from STATIONREPORT where PRODID=? \n" +
                                          "group by empid,stnid,OPCODE,PCSRATE,SAM";
                
                PreparedStatement psGetBufOutStnDetail;

                int seqNo=0;

                psGetBufOutStnDetail= BTrek.getDB().getPreStat(getBufOutStnDetail);
                psGetBufOutStnDetail.setString(1, prodIDValue);

                bufOutDetailVec = new Vector();
                bufOutDetailVec=BTrek.getDB().preQueryToVector(psGetBufOutStnDetail);
            }
        MyTableModel curTM = new MyTableModel(bufOutDetailVec,prodAssignColName);
        prodAssignTable.setModel(curTM);
        
        Vector altPosVec = new Vector();
        
        prodAssignTable.getTableHeader().setReorderingAllowed(false);
        
        for(int j=0; j < prodAssignTable.getRowCount(); j++)
        {
            prodAssignTable.setDefaultRenderer(String.class, new ProdAssigncolcolor(altPosVec));
            prodAssignTable.setDefaultRenderer(Integer.class, new ProdAssigncolcolor(altPosVec, SwingConstants.CENTER));
            TableColumn tc = null;
            
//          int [] widthSize = {150,150,500,500};
            
            int [] widthSize = {160,160,150,150,150,300,300};
              
            for(int i=0; i < widthSize.length; i++)
            {
                tc = prodAssignTable.getColumnModel().getColumn(i);
                tc.setPreferredWidth(widthSize[i]);
                            
                if(i==0 || i==3 || i==4){
                    DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                    colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                    tc.setCellRenderer((TableCellRenderer)colRenderer);
                }
            }
        }
        } 
        catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex.getMessage()+"\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    //To get distinct values 
    public static Vector getData(Vector v)
    {
      return new Vector(new HashSet(v));
    }

    private void setProdAssignInfo(int selRow){
        if(selRow < 0){
        }
        else{
            displayProdAssign();
        }
    }
    
    private void setDetailTableInfo(int selRow){ 
      if(selRow < 0)
      {
      }
      else
      {
      //  displayDetailTable();
      }
    }

    public void showFrame()
    {
        prodTable.setEnabled(true);
        displayProd();
        displayProdAssign();
    }
}
