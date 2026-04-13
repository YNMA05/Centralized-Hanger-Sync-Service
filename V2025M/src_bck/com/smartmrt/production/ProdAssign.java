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
import javax.swing.text.JTextComponent;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import java.io.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import static com.smartmrt.BTrek.getProductionLine;
import com.smartmrt.main.database.DesignCode;
import com.smartmrt.main.database.ExportImportempdata;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Callable;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.awt.Toolkit;
import java.nio.file.StandardOpenOption;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.JFrame;
import javax.swing.JOptionPane;							

public class ProdAssign extends JPanel
implements ActionListener, ListSelectionListener, MouseListener, TableModelListener, CaretListener
{
    // ----------- global variables --------
    static ExportImportempdata exportImport = new ExportImportempdata(); 	 	
    static DesignCode designframe = new DesignCode(); 
    Toolkit toolkit;

    Timer timer;
    Timer timer1;
    JPanel prodPanel;
    SimpleInternalFrame prodFrame;
    ToolBarButton exitIconButton;
    JButton closeButton;
    
    JToggleButton viewAllIconButton, viewSingleIconButton, viewMOIconButton;
    
    JTextField searchDesignTxt;
    JButton searchDesignButton;
    JButton confirmProdButton;
    
    JTextField MOTxt, designCodeTxt, designDescTxt,loadingTxt;
    JTextField overloadstntxt,inpsectionstntxt,QCstntxt,BSTNtxt;
    
    JLabel RGBL,OLLabel,inspectlabel,QClabel,BSTNlabel;
    JTextField colorTxt, sizeTxt,setIDTxt,setsizeTxt,shipDestTxt,inPiecesTxt,outPiecesTxt,curPiecesTxt,bufBalTxt,dsnTxt;//MOTxt
    
    JFormattedTextField orderQtyTxt, cutQtyTxt, BufSTNTxt;
    DateChooser shipDateDC;
    JFormattedTextField loadStnTxt, qtyTxt;
    String QC1,QC2,OL1,OL2;
    JButton regHangerQtyButton, startLoadButton, stopLoadButton,exportButton;
    DateChooser estimateDateDC;
    JButton autoSuggestButton;
    String prodIDValue_copy;
    
    static int tableWidth = 200;
    static int tableHeight = 100;
    static int dividerPos = 800;
    
    public static String frameName="";
    static String designCode,designDesc;
    JTable prodTable;
    JTable prodAssignTable;
    JScrollPane prodSclPane;
    JTable loadCurrentTable;

    JButton copyAssignButton, pasteAssignButton, clearButton, addStationButton, removeStationButton;
    JButton saveButton, cancelButton, assignButton, combineAssignButton;
    JButton designSeqRefreshButton, editSeqButton, printButton;
    JButton loadBundleButton;
    JButton reAssign; //Fiza added 110222

    Vector prodColName;
    Vector prodAssignColName;
    Vector loadStnVec;
    Vector stAssignVec;
    Vector prodDataVec;  //used as a tmp vector to store all the production data
    Vector prodInfoVec;  //used the store the actual display Vector in the prodTable
    Vector prodMOVec = new Vector(); //used as a tmp vector to store each MO production data & its correspond first color and size
    Vector DesignSeqVec;
  //Vector yellowRowVec = new Vector();
    Vector globalStnAssignVec =null;
    
    static String COMBINE_STR_VALUE = " - ";
    static String COMBINE_INT_VALUE = "0";
    static String Prod_Line = BTrek.getProductionLine();

    boolean viewSingleFlag = false; //View All of MO in ProdAssign
    boolean viewMOFlag = false; //View Group of MO in ProdAssign
    boolean stnassingFlag = false;
    boolean ProAssign_mouseclick = false;

    Vector prodAssignVec = new Vector();
    Vector prodAssignCopyVec = new Vector();

    int[] combineAssignIndex;
    boolean combineAssignFlag = false;
    static String path;
    static int DEFAULT_ASSIGN_COL_SIZE = 3;
  //static int DEFAULT_ASSIGN_COL_SIZE_UNLOAD=3;
    //int VIEW_OPTION_COLUMN = 8;
    MyTableModel currentTableModel;
    static String CombinedStr = BTrek.getRBString("PACombined");
    // --------- edit design seq frame ---------------
    ModDesignSeq editSeqFrame;
    
    boolean globalFlag,firstSeqFlag,IsFirstSeqGlobal;
    
    Vector remoteProdAssignVec= new Vector();
    String remotProdLine="";
    // ---------- Query to Database -------------------- 
    String selstnassign = "SELECT * FROM STATIONASSIGN WHERE PRODID =? AND PRODLINE=? ORDER BY CURLOADING ";
    
   /* static String prodSelQuery = "SELECT P.Mono, M.DesignNo, M.DesignDesc, "+
                                 "P.DesignColor, C.RGB, P.DesignSize, MQ.OrderQtty, "+
                                 "P.LoadQty, P.CurLoading FROM "+
                                 "Production P, MO M, MOQuantity MQ, MOColor MC, MOSize MS, Color_DB C "+
                                 "WHERE P.MONo=M.MONo AND "+
                                 "P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND "+
                                 "P.DesignColor=C.Color AND "+
                                 "MC.MONo=P.MONo AND MC.DesignColor=P.DesignColor AND "+
                                 "MS.MONo=P.MONo AND MS.Sizes=P.DesignSize AND "+
                                 "P.STATUS != 'COMP' ORDER BY P.STARTDATE";
                                 * */
    
    static String prodSelQuery = "SELECT P.Mono, P.DesignColor, C.RGB,P.SETID, P.SETSIZE, P.ARTICLESIZE, P.DESIGNCODE, BK.DesignDesc, MQ.OrderQtty, \n" +
"P.LoadQty, P.CurLoading,ds.DSNnameID,ds.Description"
            + " FROM Production P, MO M, MOQuantity MQ,  COLOR_DB C,BKPRODUCTION BK,DSNnameDB DS WHERE P.MONo=M.MONo \n" +
"AND P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND P.DesignSize=BK.DESIGNSIZE AND \n" +
"P.DesignColor=C.COLOR AND MQ.MONO=P.MONo AND MQ.DESIGNCOLOR=P.DesignColor AND MQ.DesignColor=BK.DESIGNCOLOR  and P.DESIGNID=ds.DSNnameID \n" +
"AND MQ.SIZES=BK.DESIGNSIZE AND P.MONO=BK.MONO AND \n" +
"MQ.Sizes=P.DesignSize AND P.STATUS != 'COMP' AND BK.ORDERQTTY !='0' ORDER BY  P.MONo,M.DesignNo, MQ.SEQNO,P.STARTDATE"; //added BK.orderqtty !='0' by Fiza on 190122
    
    static String checkcountloadingY = "SELECT COUNT(DISTINCT SA.PRODID) AS COUNTNO FROM CLIENTDB.dbo.STATIONASSIGN SA, \n" +
                                       "ONLINEBTREKDB.dbo.PRODUCTION P\n" +
                                       "WHERE SA.CURLOADING='Y' AND SA.PRODID = P.PRODID";

    static String stAssignQuery = "SELECT StationID FROM StationAssign "+
                                  "WHERE ProdLine=? AND ProdID=? AND OpCode=? "+
                                  "ORDER BY replicate('0',len(StationID)),StationID";
    
    static String unload_stAssignQuery = "SELECT StationID, OUTAMT, CURAMT FROM StationAssign "+
                                  "WHERE ProdLine=? AND ProdID=? AND OpCode=? "+
                                  "ORDER BY replicate('0',len(StationID)),StationID";
                                  
    static String stAssignDelQuery = "DELETE FROM StationAssign WHERE ProdLine=? AND ProdID=?";
    
    static String stAssignInsQuery = "INSERT INTO StationAssign "+
                                     "(ProdLine, DesignCode, ProdID, OpCode, SeqNo, StationID, Section, CurLoading,CURAMT,OUTAMT) VALUES "+
                                     "(?,?,?,?,?,?,'0',?,?,?)";
    
//    static String checkRepeatedStnQuery = "SELECT * FROM StationAssign "+
//                                         "WHERE ProdLine=? AND ProdID=? AND StationID=? AND SeqNo=1 "+
//                                         "ORDER BY StationID";
    
    static String DesignSeqQuery = "SELECT OPCODE,OPDESC,PIECERATE,SAM FROM DESIGNSEQ WHERE DESIGNCODE=? ORDER BY SEQNO ASC";

    static String updSTAssignStatusop = "UPDATE STATION SET IsAssigned='Y', CUROPCODE=? , CURDESIGNCODE=? ,LOADSTATION='Y' "+
                                      "WHERE ProdLine=? AND StationID=?";//+

    static String updSTAssignStatus = "UPDATE STATION SET IsAssigned='Y' "+
                                      "WHERE ProdLine=? AND StationID IN"+
                                      "(SELECT DISTINCT(StationID) FROM StationAssign WHERE ProdLine=?)";

    static String updSTUnassignStatus = "UPDATE STATION SET IsAssigned='N' "+
                                        "WHERE ProdLine=? AND StationID NOT IN"+
                                        "(SELECT DISTINCT(StationID) FROM StationAssign WHERE ProdLine=?)";
    
    static String updStartStnLoadStatusStnAss = "UPDATE STATIONASSIGN SET CurLoading='Y' "+
                                    "WHERE ProdLine=? AND ProdID=? AND DesignCode=? ";
     
    static String updStopStnLoadStatusStnAss = "UPDATE StationAssign SET CurLoading='N' WHERE PRODLINE=? AND PRODID=? ";
                                 
    static String checkduplicatstn = "SELECT * FROM STATION WHERE STATIONID=? AND PRODLINE =?";//STATIONID
    
    static String updateStYForLoadStn = "UPDATE Station SET LoadStation='Y' WHERE StationID=? AND PRODLINE=? ";
    
    static String updateStNForLoadStn = "UPDATE Station SET LoadStation='N' WHERE StationID!=?";
    
    static String updateForstnassign = "UPDATE Station SET ISASSIGNED='Y' WHERE StationID=?";
    
    static String updatestnstoploading = "UPDATE STATION SET LOADSTATION = 'N' "+
                                         "FROM STATIONASSIGN ASS, STATION S WHERE ASS.PRODLINE= S.PRODLINE"+
                                         " AND ASS.PRODID = S.CURDESIGNCODE  AND"+
                                         " S.STATIONID != ASS.STATIONID AND S.LOADSTATION = 'Y' AND S.CURDESIGNCODE = ? ";

    static String updateStnNForLoadStn ="UPDATE station set loadstation = 'N' from production p,station s where p.curloading = 'Y' and p.designcode = s.curdesigncode and s.StationID!=?";
    
    static String allStnLoad = "SELECT StationID FROM Station WHERE LoadStation='Y'";
    
//    String showloadingstn = 
//    "DECLARE @LS VARCHAR(MAX) "
//                        +"SET @LS='' "
//                        +"SELECT @LS = @LS + ', ' + S.STATIONID FROM STATION S, STATIONASSIGN ASS "
//                        +"WHERE LOADSTATION ='Y' AND S.CURDESIGNCODE = ?  AND ASS.SEQNO=1 "
//                        +"AND ASS.PRODLINE=S.PRODLINE AND ASS.PRODID = S.CURDESIGNCODE AND S.STATIONID = ASS.STATIONID AND S.PRODLINE=? "
//                        +"SELECT STUFF(@LS,1,2,'') as LOADINGSTN  "; 
    
    String showloadingstn = 
    "DECLARE @LS VARCHAR(MAX) "
                        +"SET @LS='' "
                        +"SELECT @LS = @LS + ', ' + S.STATIONID FROM STATION S, STATIONASSIGN ASS "
                        +"WHERE LOADSTATION ='Y' AND S.CURDESIGNCODE = ?  AND ASS.SEQNO=? "
                        +"AND ASS.PRODLINE=S.PRODLINE AND ASS.PRODID = S.CURDESIGNCODE AND S.STATIONID = ASS.STATIONID AND S.PRODLINE=? "
                        +"SELECT STUFF(@LS,1,2,'') as LOADINGSTN  ";  

//    String checkseqNo1 = "SELECT COUNT(ASS.STATIONID) AS TOTALSTATION "
//                        + "FROM STATION S, STATIONASSIGN ASS WHERE ASS.PRODLINE = S.PRODLINE  "
//                        + "AND S.LOADSTATION = 'Y' AND ASS.SEQNO = 1 "
//                        + "AND ASS.STATIONID = S.STATIONID AND ASS.STATIONID=? ";
        
    String checkseqNo1 = "SELECT COUNT(ASS.STATIONID) AS TOTALSTATION "
                    + "FROM STATION S, STATIONASSIGN ASS WHERE ASS.PRODLINE = S.PRODLINE  "
                    + "AND S.LOADSTATION = 'Y' AND ASS.SEQNO in(select MIN(SEQNO) from STATIONASSIGN group by PRODID) "
                    + "AND ASS.STATIONID = S.STATIONID AND ASS.STATIONID=? and  s.CURDESIGNCODE!=''";     

    String checkproduction = "SELECT PRODID FROM PRODUCTION ";    

    String checkLOADstn = "SELECT ASS.STATIONID AS STATIONID,ASS.PRODID AS PRODID "
                        + "FROM STATION S, STATIONASSIGN ASS WHERE ASS.PRODLINE = S.PRODLINE "
                        + "AND ASS.SEQNO = 1 AND ASS.STATIONID = S.STATIONID AND  ASS.PRODID=? "
                        + "AND ASS.STATIONID =?  ";

//    String checkcurloading = "SELECT count(CURLOADING) AS CURLOADING FROM STATIONASSIGN "
//                             + "WHERE PRODLINE =? AND STATIONID =? AND SEQNO=?";//AND CURLOADING='Y' ";
    
    String checkcurloading = "SELECT count(CURLOADING) AS CURLOADING FROM STATIONASSIGN "
                             + "WHERE PRODLINE =? AND STATIONID =? AND SEQNO in(select MIN(SEQNO) from STATIONASSIGN group by PRODID)";//AND CURLOADING='Y' ";
//SA.PRODID
    String stoponotherdesignmsg = "SELECT STN.CURDESIGNCODE AS PRODID FROM STATIONASSIGN SA, STATION STN  "
                             + "WHERE SA.PRODLINE =? AND SA.PRODLINE=STN.PRODLINE AND STN.STATIONID =? "
                             + "AND SA.PRODID !=? AND SA.PRODID = STN.CURDESIGNCODE AND SA.CURLOADING='Y' AND SA.SEQNO in(select MIN(SEQNO) from STATIONASSIGN group by PRODID) ";
    
//    String stoponotherdesignmsg = "SELECT STN.CURDESIGNCODE AS PRODID FROM STATIONASSIGN SA, STATION STN  "
//                             + "WHERE SA.PRODLINE =? AND SA.PRODLINE=STN.PRODLINE AND SA.SEQNO=1 AND STN.STATIONID =? "
//                             + "AND SA.PRODID !=? AND SA.PRODID = STN.CURDESIGNCODE AND SA.CURLOADING='Y'  ";

    String curassign =" UPDATE STATIONASSIGN SET CURLOADING='N' FROM STATION S,STATIONASSIGN SA "+
                       "WHERE SA.SEQNO=1 AND S.STATIONID=? AND SA.PRODID != S.CURDESIGNCODE AND"
                        + " S.STATIONID=SA.STATIONID ";//AND SA.PRODID =? ";

    String productionline="SELECT * FROM SETUP WHERE PRODLINE =? ";

    //CHECKING BRIDGE
//    String check_bridgestn = "SELECT BSTN1,BSTN2,BSTN3,BSTN4,BSTN5,BSTN6,BSTN7,BSTN8 "
//            + "FROM SETUP WHERE PRODLINE=? ";
    String check_bridgestn = "select BRIDGESTNID from BRIDGESTNID where BRIDGESTNID!=0";
    
    String check_bstnAssign = "SELECT STATIONID FROM STATIONASSIGN WHERE PRODLINE=? AND PRODID=? AND DesignCode=? ";
    //String checkprodid = "SELECT * FROM CHECKFORBSTN WHERE PRODID = ? AND STATUS_BSTN='Y' ";
   // String countcheckforbstn = "SELECT COUNT(STATIONID) AS STATIONID FROM CHECKFORBSTN WHERE PRODID=? AND OPCODE=? ";
    
    String updateStation = "Update station set ISASSIGNED='N',CURDESIGNCODE='',LOADSTATION='N',CUROPCODE='' where CURDESIGNCODE=?";
    String bufstndb = " DECLARE @LS VARCHAR(MAX) SET @LS='' \n" +
                        "SELECT @LS = @LS + ', ' + STATIONID FROM BUFSTNDB \n" +
                        "WHERE PRODID=? GROUP BY STATIONID\n" +
                        "SELECT STUFF(@LS,1,2,'') as LOADINGSTN   ";

    String getTotBufInPcs ="select SUM(BUFFPCS) as BUFFINPCS from BUFSTNDB where PRODID=? and STATIONID=?";
    String getCurAmtandOutAmt="select sum(CURAMT) as CURAMT,sum(OUTAMT) as OUTAMT from STATIONASSIGN where PRODID=? and STATIONID=?";
    String firstSeqStr="select MIN(seqno) from STATIONASSIGN where PRODID=? AND STATIONID NOT IN ("+BTrek.Loop_buffstns+","+BTrek.bridgeStr+")";
    String updateStnAssignStr="update StationAssign set Prodline=?,DesignCode=?,OpCOde=?,Section=0,CurLoading=?,CurAmt=?,OutAmt=?\n" +
                              "where ProdID=? and SeqNo=? and StationID=?"; 
    
    String stnAssignStr="Select * from StationAssign where ProdID=? and SeqNo=? and StationID=?";
    String updatecuramtzero= "UPDATE STATIONASSIGN SET CURAMT=0 WHERE PRODID=? AND STATIONID=?";
    
	String stopload ="UPDATE ONLINE_LOCALDB.dbo.STATION SET LOADSTATION= 'N', LOGINSTATUS='N'\n" +
"FROM ONLINE_GLOBALDB.dbo.PRODUCTION P, ONLINE_LOCALDB.dbo.STATION S, ONLINE_LOCALDB.dbo.EWL E,\n" +
"	ONLINE_GLOBALDB.dbo.MOQUANTITY MQ \n" +
"	WHERE S.CURDESIGNCODE  COLLATE DATABASE_DEFAULT =  E.PRODID COLLATE DATABASE_DEFAULT\n" +
"             AND S.CURDESIGNCODE COLLATE DATABASE_DEFAULT =P.PRODID COLLATE DATABASE_DEFAULT\n" +
"     AND E.MONO COLLATE DATABASE_DEFAULT = P.MONO COLLATE DATABASE_DEFAULT\n" +
"	AND E.MONO COLLATE DATABASE_DEFAULT = MQ.MONO COLLATE DATABASE_DEFAULT\n" +
"	AND E.COLOR COLLATE DATABASE_DEFAULT = MQ.DESIGNCOLOR COLLATE DATABASE_DEFAULT\n"+

" AND P.HGNOINDEX >= MQ.ORDERQTTY " ;


String orderqttty= "SELECT DISTINCT MQ.ORDERQTTY,P.HGNOINDEX,P.MONO,P.DESIGNCOLOR,P.DESIGNCODE,P.DESIGNSIZE,P.LOADQTY\n" +
" FROM ONLINE_GLOBALDB.dbo.PRODUCTION P, ONLINE_LOCALDB.dbo.STATION S, ONLINE_LOCALDB.dbo.EWL E,\n" +
"	ONLINE_GLOBALDB.dbo.MOQUANTITY MQ\n" +
"	WHERE  S.CURDESIGNCODE  COLLATE DATABASE_DEFAULT = P.PRODID  COLLATE DATABASE_DEFAULT\n" +
"	AND E.MONO COLLATE DATABASE_DEFAULT = P.MONO COLLATE DATABASE_DEFAULT\n" +
"	AND S.CURDESIGNCODE  COLLATE DATABASE_DEFAULT =  E.PRODID COLLATE DATABASE_DEFAULT\n" +
"	AND E.MONO COLLATE DATABASE_DEFAULT = MQ.MONO COLLATE DATABASE_DEFAULT\n" +
"	AND E.COLOR COLLATE DATABASE_DEFAULT = MQ.DESIGNCOLOR COLLATE DATABASE_DEFAULT\n" +
"	AND E.SIZE COLLATE DATABASE_DEFAULT = MQ.SIZES COLLATE DATABASE_DEFAULT\n" +
"	AND E.EMPID COLLATE DATABASE_DEFAULT = S.EMPID COLLATE DATABASE_DEFAULT\n" +
"	 AND (P.LOADQTY*P.HGNOINDEX) >= MQ.ORDERQTTY" ;
String reAssignQR = "SELECT * FROM ONLINE_LOCALDB.dbo.stationAsg WHERE PRODID = ?"; //Fiza added 110222																																													
//    String deleteStnAssign="delete from StationAssign where prodid=? and seqno not in(?);";
///PreparedStatement pscheckprodid;
  //  PreparedStatement pscountcheckforbstn;
    PreparedStatement pscheck_bridgestn;
    PreparedStatement pscheck_bstnAssign;
    static PreparedStatement psbufstndb;
    static PreparedStatement psselstnassign;
    static PreparedStatement psProdSelQuery;
    static PreparedStatement pscheckcountloadingY;
    static PreparedStatement psOpSeqQuery;
    static PreparedStatement psStAssignQuery;
    static PreparedStatement psStAssignCombineQuery;
    static PreparedStatement psStAssignDelQuery;
    static PreparedStatement psStAssignInsQuery;
    static PreparedStatement psDesignSeqQuery;
    static PreparedStatement pscheckduplicatstn;
    static PreparedStatement psupdatestnstoploading;
    static PreparedStatement psUpdSTAssignStatus;
    static PreparedStatement psUpdSTAssignStatusop;
    static PreparedStatement psUpdSTUnassignStatus;
    static PreparedStatement psUpdStartStnLoadStatusStnAss;
    static PreparedStatement psUpdStopStnLoadStatusStnAss;
    static PreparedStatement psUpdateStYForLoadStn;
    static PreparedStatement psUpdateStNForLoadStn;
    static PreparedStatement psUpdateStnNForLoadStn;
    static PreparedStatement psAllStnLoad;
    static PreparedStatement psSelStnLoadStatus;
    //static PreparedStatement psCheckRepeatedStnQuery;
    static PreparedStatement psstationAssign_dirtyflag;
    static PreparedStatement psshowloadingstn;
    static PreparedStatement pscheckseqNo1;
    static PreparedStatement pscheckLOADstn;
    static PreparedStatement pscheckcurloading;
    static PreparedStatement pscurassign;
    static PreparedStatement psproductionline;
    static PreparedStatement pscheckproduction;
    static PreparedStatement psupdateForstnassign;
    static PreparedStatement psstoponotherdesignmsg;
    static PreparedStatement psUpdateStation;
    static PreparedStatement psunload_stAssignQuery;
    static PreparedStatement psGetTotBufInPcs;
    static PreparedStatement psGetCurAmtandOutAmt;
    static PreparedStatement psFirstSeqStr;
    static PreparedStatement psUpdateStnAssignStr;
    static PreparedStatement psStnAssignStr;
    static PreparedStatement psLoadingStr,psupdatecuramtzero;
    static PreparedStatement psstoploading;
    static PreparedStatement psorderqttty;
    static PreparedStatement psloadqttty;	
    static PreparedStatement psreAssign; //Fiza added 110222
    //static PreparedStatement psDeleteStnAssign;
    public ProdAssign(){
        super(new BorderLayout());
	toolkit = Toolkit.getDefaultToolkit();
            timer = new Timer();
            timer.schedule(new RemindTask(), 0, //initial delay
            50*1000  );				

        initPreparedStatement();

        prodColName = new Vector();
       
        prodColName.add(BTrek.getRBString("TCMONo"));
        prodColName.add(BTrek.getRBString("TDsnColor"));
        prodColName.add(" ");
      //  prodColName.add(BTrek.getRBString("TCCSDBSize"));
        prodColName.add(BTrek.getRBString("SDBCodeShort"));
        prodColName.add(BTrek.getRBString("SsizeDBCodeShort"));
        prodColName.add(BTrek.getRBString("TArticleSize"));
        prodColName.add(BTrek.getRBString("TCMODesignCode"));
        prodColName.add(BTrek.getRBString("TCMODesignDescS"));
        prodColName.add(BTrek.getRBString("TCNPOrderQty"));
        prodColName.add(BTrek.getRBString("PAQty"));
        prodColName.add(BTrek.getRBString("TCLoading"));
        prodColName.add("DesignID");
        prodColName.add("DesignDesc");
        //prodColName.add(BTrek.getRBString("TCPADSeq"));
        if(BTrek.getBuf_Type()!=null)
        {
         if(BTrek.getBuf_Type().equals("UNLOAD"))
            prodColName.add(BTrek.getRBString("TCBUFSTN"));
         else
            prodColName.add(BTrek.getRBString("TCPADSeq"));   
        }
      //   
        prodAssignColName = new Vector();
        prodAssignColName.add("PLine");
        prodAssignColName.add(BTrek.getRBString("TCDSDBSeq"));
        prodAssignColName.add(BTrek.getRBString("TCODBOpCode"));
        prodAssignColName.add(BTrek.getRBString("TCODBDesc"));
        prodAssignColName.add(BTrek.getRBString("TCODBPcsRate"));
        prodAssignColName.add(BTrek.getRBString("TCODBSAM"));
        for(int i=0; i < DEFAULT_ASSIGN_COL_SIZE; i++){
            String str_name=String.valueOf(i+1);
            //***command out
//            if(BTrek.getBuf_Type().equals("UNLOAD")&& i==0)
//                str_name = "STNID";
//            else if(BTrek.getBuf_Type().equals("UNLOAD")&& i==1)
//                str_name = "OUTAMT";
//            else if(BTrek.getBuf_Type().equals("UNLOAD")&& i==2)
//                str_name = "CURAMT";
            //***command out
            prodAssignColName.add(str_name);
        }
        prodPanel = this;
        createContent();
       // displayProd();
     //   displayProdAssign();
    }
class RemindTask extends TimerTask {
    int numWarningBeeps = 1;
    Runtime runtime = Runtime.getRuntime();
public void run() {
      
      if (numWarningBeeps >= 0) {
        toolkit.beep();
        String order ="";
        String load ="";
        String mono = "";
        String color = "";
        String design = "";
        String size = "";
        String qty="";
       JFrame frame = new JFrame("");
          {
            
             try {
                 
                  
                  ResultSet rs = psorderqttty.executeQuery();
                  
                  while(rs.next())
                  {
                      order = rs.getString("ORDERQTTY");
                      load = rs.getString("HGNOINDEX");
                      mono = rs.getString("MONO");
                      color = rs.getString("DESIGNCOLOR");
                      design = rs.getString("DESIGNCODE");
                      size = rs.getString("DESIGNSIZE");
                      qty = rs.getString("LOADQTY");
                  }
                 
                 
                  int totalorder = Integer.parseInt(order);
                  int totalload = Integer.parseInt(load);
                  int qtyq = Integer.parseInt(qty);
                  int loadqty = (totalload*qtyq);
                  if(loadqty >=totalorder)
                  {
                  //    JOptionPane.showMessageDialog(frame,"Stop Loading\nMono: "+mono+"\nColor: "+color+"\nDesign: "+design+"\nSize: "+size+"" //octo comment //fiza uncomment
                  //            ,"Loading Message",JOptionPane.WARNING_MESSAGE); //octo comment //fiza uncomment
                  }
                  
                  
                  // show a joptionpane dialog using showMessageDialog
              } catch (SQLException ex) {
                  Logger.getLogger(ProdAssign.class.getName()).log(Level.SEVERE, null, ex);
              }
    
          } 
      } else {
        toolkit.beep();
        
        //timer.cancel(); //Not necessary because we call System.exit
        
      }
        }
    }
  
 
 
       
    
public static void main(String args[]) {
    
    new ProdAssign();
    
    
  }												

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psProdSelQuery = BTrek.getMasterDB().getPreStat(prodSelQuery);
            psStAssignQuery = BTrek.getDB().getPreStat(stAssignQuery);
            psunload_stAssignQuery = BTrek.getDB().getPreStat(unload_stAssignQuery);
            pscheckcountloadingY  = BTrek.getDB().getPreStat(checkcountloadingY);
            psStAssignDelQuery = BTrek.getDB().getPreStat(stAssignDelQuery);
            psStAssignInsQuery = BTrek.getDB().getPreStat(stAssignInsQuery);
            psDesignSeqQuery = BTrek.getMasterDB().getPreStat(DesignSeqQuery);
            psUpdSTAssignStatusop = BTrek.getDB().getPreStat(updSTAssignStatusop);
            psUpdSTUnassignStatus = BTrek.getDB().getPreStat(updSTUnassignStatus);
            psUpdStartStnLoadStatusStnAss = BTrek.getDB().getPreStat(updStartStnLoadStatusStnAss);
            psUpdStopStnLoadStatusStnAss = BTrek.getDB().getPreStat(updStopStnLoadStatusStnAss);
            psUpdateStYForLoadStn = BTrek.getDB().getPreStat(updateStYForLoadStn);
            psupdatestnstoploading  = BTrek.getDB().getPreStat(updatestnstoploading);
            psshowloadingstn = BTrek.getDB().getPreStat(showloadingstn);
            pscheckseqNo1 = BTrek.getDB().getPreStat(checkseqNo1);
            pscheckLOADstn = BTrek.getDB().getPreStat(checkLOADstn);
            pscheckcurloading= BTrek.getDB().getPreStat(checkcurloading);
            pscurassign = BTrek.getDB().getPreStat(curassign);
            psproductionline = BTrek.getDB().getPreStat(productionline);
            psselstnassign = BTrek.getDB().getPreStat(selstnassign);
            pscheckduplicatstn = BTrek.getDB().getPreStat(checkduplicatstn);
            pscheckproduction=BTrek.getMasterDB().getPreStat(checkproduction);
            pscheck_bridgestn=BTrek.getDB().getPreStat(check_bridgestn);
            pscheck_bstnAssign=BTrek.getDB().getPreStat(check_bstnAssign);
          //  pscheckprodid=BTrek.getDB().getPreStat(checkprodid);
//            pscountcheckforbstn = BTrek.getDB().getPreStat(countcheckforbstn);
            psupdateForstnassign = BTrek.getDB().getPreStat(updateForstnassign);
            psstoponotherdesignmsg = BTrek.getDB().getPreStat(stoponotherdesignmsg);
            psUpdateStation=BTrek.getDB().getPreStat(updateStation);
            psbufstndb = BTrek.getMasterDB().getPreStat(bufstndb);
            psGetTotBufInPcs = BTrek.getMasterDB().getPreStat(getTotBufInPcs);
            psGetCurAmtandOutAmt=BTrek.getDB().getPreStat(getCurAmtandOutAmt);
            psFirstSeqStr=BTrek.getDB().getPreStat(firstSeqStr);
            psUpdateStnAssignStr=BTrek.getDB().getPreStat(updateStnAssignStr);
            psStnAssignStr=BTrek.getDB().getPreStat(stnAssignStr);
           // psDeleteStnAssign=BTrek.getDB().getPreStat(deleteStnAssign);
            psupdatecuramtzero = BTrek.getDB().getPreStat(updatecuramtzero);
            psstoploading = BTrek.getDB().getPreStat(stopload);
            psorderqttty = BTrek.getDB().getPreStat(orderqttty);
            psreAssign = BTrek.getDB().getPreStat(reAssignQR); //Fiza added 110222
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent(){
        if(BTrek.getBuf_Type()!=null)
        {
            if(BTrek.getBuf_Type().equals("UNLOAD"))
                prodFrame = new SimpleInternalFrame(BTrek.getRBString("PAFrameUnTitle")); //Production Assignment (Unloading)
            else
                prodFrame = new SimpleInternalFrame(BTrek.getRBString("PAFrameTitle"));   //Production Assignment (Loading)
        }
        else
        {
             prodFrame = new SimpleInternalFrame(BTrek.getRBString("PAFrameTitle"));
        }
        //create the toolbar for the prodFrame
        JToolBar prodToolbar = new ExtToolBar("ProdToolBar");
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("PAClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        imagePath = BTrek.getIconPath()+"16x16/many.gif";
        icon = new ImageIcon(imagePath);
        viewAllIconButton = new JToggleButton(BTrek.getRBString("ViewAllButton"));
        viewAllIconButton.addActionListener(this);
        viewAllIconButton.setToolTipText("<HTML>"+BTrek.getRBString("ViewAllMsg")+"</HTML>");
        viewAllIconButton.setMargin(new Insets(0,4,0,4));
        viewAllIconButton.setSelected(true);
        imagePath = BTrek.getIconPath()+"16x16/single.gif";
        icon = new ImageIcon(imagePath);
        viewSingleIconButton = new JToggleButton(BTrek.getRBString("ViewGrpButton"));
        viewSingleIconButton.addActionListener(this);
        viewSingleIconButton.setToolTipText("<HTML>"+BTrek.getRBString("PAViewSameDSeq")+"</HTML>");
        viewSingleIconButton.setMargin(new Insets(0,4,0,4));
        viewMOIconButton = new JToggleButton(BTrek.getRBString("ViewMOButton"));
        viewMOIconButton.addActionListener(this);
        viewMOIconButton.setToolTipText("<HTML>"+BTrek.getRBString("ViewMOMsg")+"</HTML>");
        viewMOIconButton.setMargin(new Insets(0,4,0,4));
        // ---- group the view button together ---
        ButtonGroup viewButtonGrp = new ButtonGroup();
        viewButtonGrp.add(viewAllIconButton);
        viewButtonGrp.add(viewSingleIconButton);
	//viewButtonGrp.add(viewMOIconButton);        
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
       // buttonBuilder.addFixedNarrow(viewMOIconButton);
        buttonBuilder.addFixedNarrow(viewAllIconButton);
        buttonBuilder.addFixedNarrow(viewSingleIconButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(exitIconButton);
        prodToolbar.add(buttonBuilder.getPanel());
        prodFrame.setToolBar(prodToolbar);
        prodFrame.setContent(createProdPanel());
        prodPanel.add(prodFrame, BorderLayout.CENTER);
    }

    private JPanel createProdPanel(){
        copyAssignButton = new JButton(BTrek.getRBString("CopyButton"));
        copyAssignButton.addActionListener(this);
        pasteAssignButton = new JButton(BTrek.getRBString("PasteButton"));
        pasteAssignButton.addActionListener(this);
        pasteAssignButton.setEnabled(false);
        // ---- group the view button together ---
        ButtonGroup viewButtonGrp = new ButtonGroup();
        viewButtonGrp.add(copyAssignButton);
        viewButtonGrp.add(pasteAssignButton);

        clearButton = new JButton(BTrek.getRBString("PAClearAssignButton"));
        clearButton.addActionListener(this);

        String imagePath = BTrek.getIconPath()+"16x16/add.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        addStationButton = new JButton(BTrek.getRBString("AddButton"), icon);
        addStationButton.addActionListener(this);

        imagePath = BTrek.getIconPath()+"16x16/remove.gif";
        icon = new ImageIcon(imagePath);
        removeStationButton = new JButton(BTrek.getRBString("RemoveButton"), icon);
        removeStationButton.addActionListener(this);

        saveButton = new JButton(BTrek.getRBString("SaveButton"));
        saveButton.addActionListener(this);
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        cancelButton.addActionListener(this);
        assignButton = new JButton(BTrek.getRBString("PAAssignButton"));
        assignButton.addActionListener(this);
        combineAssignButton = new JButton(BTrek.getRBString("PACombAssignButton"));
        combineAssignButton.addActionListener(this);
        combineAssignButton.setEnabled(false);
        
        //reAssign = new JButton("ReAssign"); //Fiza Added 110222
        //reAssign.addActionListener(this); //Fiza Added 110222
        
        designSeqRefreshButton = new JButton(BTrek.getRBString("RefreshButton"));
        designSeqRefreshButton.addActionListener(this);

        editSeqButton = new JButton(BTrek.getRBString("PAEditSeqButton"));
        editSeqButton.addActionListener(this);

        regHangerQtyButton = new JButton(BTrek.getRBString("PARegHangerButton"));
        regHangerQtyButton.addActionListener(this);
        
        if(BTrek.getBuf_Type()==null)
        {
             startLoadButton = new JButton(BTrek.getRBString("PAStartLoadButton"));
        }
        else
        {
            if(BTrek.getBuf_Type().equals("UNLOAD"))
                 startLoadButton = new JButton(BTrek.getRBString("PAStartUnloadButton"));
            else
                 startLoadButton = new JButton(BTrek.getRBString("PAStartLoadButton"));
        }
        startLoadButton.addActionListener(this);
        
        if(BTrek.getBuf_Type()==null)
        {
             stopLoadButton = new JButton(BTrek.getRBString("PAStopLoadButton"));
        }
        else
        {
            if(BTrek.getBuf_Type().equals("UNLOAD"))
                 stopLoadButton = new JButton(BTrek.getRBString("PAStopUnloadButton"));
            else
                 stopLoadButton = new JButton(BTrek.getRBString("PAStopLoadButton"));
        }
        stopLoadButton.addActionListener(this);
         //Export-Seema
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        exportButton.addActionListener(this);
        exportButton.setEnabled(false);
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);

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

        // ---- create search Pane
        searchDesignTxt = new JTextField();
        searchDesignButton = new JButton(BTrek.getRBString("SearchButton"));
        confirmProdButton = new JButton(BTrek.getRBString("ConfirmProdButton"));

        searchDesignTxt.addActionListener(this);
        searchDesignButton.addActionListener(this);
        confirmProdButton.addActionListener(this);

        FormLayout searchForm = new FormLayout("5dlu, R:P, 2dlu, 80dlu, 4dlu, P,15dlu:G,P,5dlu",
        									  "4dlu, P, 4dlu");
        									  
        PanelBuilder searchBuilder = new PanelBuilder(searchForm);
        CellConstraints cc = new CellConstraints();
        searchBuilder.addLabel(BTrek.getRBString("DDBDesignCode"), cc.xy(2,2));
        searchBuilder.add(searchDesignTxt, cc.xy(4,2));
        searchBuilder.add(searchDesignButton, cc.xy(6,2));        
        searchBuilder.add(confirmProdButton, cc.xy(8,2));        
        // ---- create production viewing panel for station assignment --------
        MOTxt = new JTextField();
        MOTxt.setEditable(false);
        loadingTxt = new JTextField(8);
        loadingTxt.setEditable(false);
        designCodeTxt = new JTextField();
        designCodeTxt.setEditable(false);
        designDescTxt = new JTextField();
        designDescTxt.setEditable(false);
        colorTxt = new JTextField();
        colorTxt.setEditable(false);
        sizeTxt = new JTextField();
        sizeTxt.setEditable(false);
        orderQtyTxt = new JFormattedTextField();
        orderQtyTxt.setEditable(false);
        BufSTNTxt =  new JFormattedTextField();
        BufSTNTxt.setEditable(false);
        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);
        inPiecesTxt = new JTextField();
        inPiecesTxt.setEditable(false);
        outPiecesTxt= new JTextField();
        outPiecesTxt.setEditable(false);
        curPiecesTxt= new JTextField();
        curPiecesTxt.setEditable(false);
        bufBalTxt= new JTextField();
        bufBalTxt.setEditable(false);
        setIDTxt = new JTextField(8);
        setIDTxt.setEditable(false);
        setsizeTxt = new JTextField(8);
        setsizeTxt.setEditable(false);
         dsnTxt = new JTextField(8);
        dsnTxt.setEditable(false);
        Font b=new Font("TimesRoman",Font.BOLD,12);
        OLLabel = new JLabel(BTrek.getRBString("POLSTN"));
        OLLabel.setFont(b);
        
        inspectlabel= new JLabel(BTrek.getRBString("PINSPSTN"));
        inspectlabel.setFont(b);
        
        QClabel= new JLabel(BTrek.getRBString("PQCSTN"));
        QClabel.setFont(b);
        
        BSTNlabel= new JLabel(BTrek.getRBString("PBSTN"));
        BSTNlabel.setFont(b);
        
        shipDestTxt = new JTextField();
        shipDestTxt.setEditable(false);
        
        overloadstntxt =new JTextField(5);
        overloadstntxt.setEditable(false);
        overloadstntxt.setBackground(Color.CYAN);
       
        inpsectionstntxt =new JTextField(5);
        inpsectionstntxt.setEditable(false);
        inpsectionstntxt.setBackground(Color.CYAN);
        
        QCstntxt =new JTextField(5);
        QCstntxt.setEditable(false);
        QCstntxt.setBackground(Color.CYAN);
        
        BSTNtxt =new JTextField(5);
        BSTNtxt.setEditable(false);
        BSTNtxt.setBackground(Color.CYAN);
        
        shipDateDC = new DateChooser();
        shipDateDC.setEditable(false);
        estimateDateDC = new DateChooser();
        
        loadStnTxt = new JFormattedTextField();
        loadStnTxt.setEditable(false);
        qtyTxt = new JFormattedTextField();
        qtyTxt.setEditable(false);
        
        autoSuggestButton = new JButton("<HTML><CENTER>Suggest<BR>Assignment</CENTER></HTML>");

        FormLayout prodInfoForm;
//        if(BTrek.getBuf_Type().equals("UNLOAD"))
//        {
         prodInfoForm = new FormLayout("5dlu, R:P, 2dlu, 60dlu, 4dlu, "+          // first set
                                  "R:P, 2dlu, 50dlu, 1dlu, F:14dlu, 4dlu, "+ // second set
                                  "55dlu, 4dlu, 55dlu, 4dlu,"+                 //third set
                                  "R:P, 2dlu, 70dlu, 4dlu,"+                 //fourth set
                                  "P, 8dlu, P, 5dlu, P, 5dlu, P, 5dlu",                                 // fifth set
                                  "5dlu, F:P, 1dlu, P, 1dlu, P, 3dlu, P, 3dlu, P, 3dlu,P, 3dlu, 3dlu, P, 3dlu");
       
//        }
//        else
//        {
//        prodInfoForm = new FormLayout("5dlu, R:P, 2dlu, 60dlu, 4dlu, "+          // first set
//                                  "R:P, 2dlu, 50dlu, 1dlu, F:14dlu, 4dlu, "+ // second set
//                                  "55dlu, 4dlu, 55dlu, 4dlu,"+                 //third set
//                                  "R:P, 2dlu, 70dlu, 4dlu,"+                 //fourth set
//                                  "P, 8dlu, P, 5dlu, P, 5dlu, P, 5dlu",                                 // fifth set
//                                  "5dlu, F:P, 1dlu, P, 1dlu, P, 3dlu, P, 3dlu, P, 3dlu,P, 3dlu, 3dlu, P, 3dlu");
//       
//        }
            
        PanelBuilder prodInfoBuilder = new PanelBuilder(prodInfoForm);

        prodInfoBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2)); //MONo label
        prodInfoBuilder.add(MOTxt, cc.xy(4,2)); //Mono
        prodInfoBuilder.addLabel(BTrek.getRBString("TDsnColor"), cc.xy(6,2));
        prodInfoBuilder.add(colorTxt, cc.xy(8,2));
        prodInfoBuilder.add(RGBL, cc.xy(10,2));
        prodInfoBuilder.addLabel(BTrek.getRBString("MODesignCode"), cc.xy(2,4));
        prodInfoBuilder.add(designCodeTxt, cc.xy(4,4));
        prodInfoBuilder.addLabel(BTrek.getRBString("TArticleSize"), cc.xy(6,4));
        prodInfoBuilder.add(sizeTxt, cc.xywh(8,4,3,1));

        if(BTrek.getBuf_Type()==null)
        {
           prodInfoBuilder.addLabel(BTrek.getRBString("PALoading"), cc.xy(2,6));
        }
        else
        {
            if(BTrek.getBuf_Type().equals("UNLOAD"))
               prodInfoBuilder.addLabel("Unloading From", cc.xy(2,6));
            else
               prodInfoBuilder.addLabel(BTrek.getRBString("PALoading"), cc.xy(2,6));
        }
        prodInfoBuilder.add(loadStnTxt, cc.xy(4,6));
        prodInfoBuilder.addLabel(BTrek.getRBString("PAQty"), cc.xy(6,6));
        
        prodInfoBuilder.add(setIDTxt, cc.xy(4,8));
        prodInfoBuilder.addLabel(BTrek.getRBString("SDBCodeShort"), cc.xy(2,8)); //duplicate label layout with design location
        prodInfoBuilder.add(setsizeTxt, cc.xy(4,10));
        prodInfoBuilder.addLabel(BTrek.getRBString("SsizeDBCodeShort"), cc.xy(2,10));
        
        prodInfoBuilder.add(qtyTxt, cc.xy(8,6));
        prodInfoBuilder.addLabel(BTrek.getRBString("NPOrderQty"), cc.xy(6,8));
        prodInfoBuilder.add(orderQtyTxt, cc.xy(8,8));
        prodInfoBuilder.addLabel("DesignID", cc.xy(6,10));
        prodInfoBuilder.add(dsnTxt, cc.xy(8,10));
       
        prodInfoBuilder.add(startLoadButton, cc.xy(12,2));
        prodInfoBuilder.add(stopLoadButton, cc.xy(12,4));
        prodInfoBuilder.add(editSeqButton, cc.xy(12,6));
        prodInfoBuilder.add(designSeqRefreshButton, cc.xy(12,8));
        //prodInfoBuilder.add(reAssign, cc.xy(16,2)); //Fiza Added 110222
        prodInfoBuilder.add(regHangerQtyButton, cc.xy(14,2));
        prodInfoBuilder.add(exportButton, cc.xy(14,4));
        prodInfoBuilder.add(printButton, cc.xy(14,6));
        prodInfoBuilder.add(loadingTxt, cc.xy(14,8));
        
        
        if(BTrek.getBuf_Type()==null){
        }
        
        else
        {
            if(BTrek.getBuf_Type().equals("UNLOAD")|| BTrek.getBuf_Type().equals("BUFFER") || BTrek.getBuf_Type().equals("MULTI")) //Fiza added MULTI 030322
            {
                prodInfoBuilder.addLabel("Total Load-In Pcs", cc.xy(12,12));
                prodInfoBuilder.add(inPiecesTxt, cc.xy(14,12));
            }
        }
        
        
        if(BTrek.getBuf_Type()==null)
        {
           
        }
        
        else
        {
            if(BTrek.getBuf_Type().equals("UNLOAD") || BTrek.getBuf_Type().equals("BUFFER") || BTrek.getBuf_Type().equals("MULTI")) //Fiza added MULTI 030322
            {
                
                prodInfoBuilder.addLabel("Design Location", cc.xy(2,12));
                prodInfoBuilder.add(BufSTNTxt, cc.xy(4,12));
                prodInfoBuilder.addLabel("Unload Quantity", cc.xy(12,10));
                prodInfoBuilder.add(outPiecesTxt, cc.xy(14,10));
                //end of comment on 200619
                prodInfoBuilder.addLabel("Buffer Balance", cc.xy(6,12));
                prodInfoBuilder.add(bufBalTxt, cc.xy(8,12));
            }
        }
        
        
        // form that build suggest the manpower needed for the estimate completion date
        FormLayout estimateForm = new FormLayout("F:10dlu:G, R:55dlu, 4dlu, 70dlu, 10dlu",
                                  "3dlu, P, 1dlu, P, 5dlu");
        PanelBuilder estimateBuilder = new PanelBuilder(estimateForm);
        estimateBuilder.addLabel("<HTML>Estimated Completed Date</HTML>", cc.xywh(2,2,1,2));
        estimateBuilder.add(estimateDateDC, cc.xy(4,2));
        estimateBuilder.add(autoSuggestButton, cc.xy(4,4));
        estimateBuilder.getPanel().setBorder(new MatteBorder(0,1,0,0, Color.LIGHT_GRAY));
        FormLayout displayForm = new FormLayout("P,R:P:G", "F:P:G");
        PanelBuilder displayInfoBuilder = new PanelBuilder(displayForm);
        displayInfoBuilder.add(prodInfoBuilder.getPanel(), cc.xy(1,1));
        // ---- create table ----------
        prodAssignTable = new JTable(){
                              //  Place cell in edit mode when it 'gains focus'
                              public void changeSelection(final int row, final int column, boolean toggle, boolean extend){
                                  super.changeSelection(row, column, toggle, extend);
                                  if (editCellAt(row, column)){
                                      getEditorComponent().requestFocusInWindow();}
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
        prodAssignTable.addMouseListener(this);
        JScrollPane prodAssignSclPane = new JScrollPane(prodAssignTable);
        prodAssignSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        prodAssignSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        prodAssignSclPane.setBorder(new MatteBorder(1,0,1,0,
                                    Color.LIGHT_GRAY));
        prodAssignSclPane.getViewport().setBackground(Color.WHITE);
        // ---------- create button bar --------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixed(OLLabel);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(overloadstntxt);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(QClabel);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(QCstntxt);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(inspectlabel);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(inpsectionstntxt);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(BSTNlabel);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(BSTNtxt);
        buttonBuilder.addGlue();
        buttonBuilder.addFixed(copyAssignButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(pasteAssignButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(clearButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(addStationButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixedNarrow(removeStationButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(saveButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixed(cancelButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixedNarrow(assignButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(closeButton);
        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,11,8,11));
        // ----------- put table and button together ---------
        JPanel assignPane = new JPanel(new BorderLayout());
        assignPane.add(displayInfoBuilder.getPanel(), BorderLayout.NORTH);
        assignPane.add(prodAssignSclPane, BorderLayout.CENTER);
        FormLayout prodSearchForm = new FormLayout("F:P:G","F:P,F:P:G");
        PanelBuilder prodSearchBuilder = new PanelBuilder(prodSearchForm);
        prodSearchBuilder.add(searchBuilder.getPanel(), cc.xy(1,1));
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
	 ********************************************/
    public void caretUpdate(CaretEvent e){
            Object source = e.getSource();		
            if(source == searchDesignTxt){
                    SMCUtility.searchTable(searchDesignTxt.getText().trim(), 1, prodSclPane);
            }		
    }  
    
    private String GetID(String column, String str)
    {
        try 
        {
            Connection conn = null;
            conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
            //Connecting to Remote Server Database
            Statement stmt = conn.createStatement();
            ResultSet rs;
            if(column=="Color");
            {
                rs =stmt.executeQuery("SELECT COLOR FROM COLOR_DB WHERE COLORDESC='"+str+"' ");
                while (rs.next())
                {
                    return(rs.getString("COLOR"));               
                }
            }
            if(column=="SetID")
            {
                rs =stmt.executeQuery("SELECT SETID FROM SetDB WHERE DESCRIPTION='"+str+"' ");
                while (rs.next())
                {
                    return(rs.getString("SETID"));
                }
            }
            if(column=="SetSize")
            {
                rs =stmt.executeQuery("SELECT SETSIZE FROM SETSIZEDB WHERE DESCRIPTION='"+str+"' ");
                while (rs.next())
                {
                    return(rs.getString("SETSIZE"));
                }                    
            }
            if(column=="ArticleSize")
            {
                rs =stmt.executeQuery("SELECT SIZES FROM SIZE_DB WHERE SIZEDESC='"+str+"' ");
                while (rs.next())
                {
                    return(rs.getString("SIZES"));
                }
            }
            if(column=="ArticleID")
            {
                rs =stmt.executeQuery("SELECT DESIGNCODE FROM DESIGN WHERE DESIGNNAME='"+str+"' ");
                while (rs.next())
                {
                    return(rs.getString("DESIGNCODE"));
                }
            }
            if(column=="DesignID")
            {
                rs =stmt.executeQuery("SELECT DSNnameID FROM DSNnameDB WHERE DESCRIPTION='"+str+"' ");
                while (rs.next())
                {
                    return(rs.getString("DSNnameID"));
                }
            }
            else
            {
                return("");
            }
        } 
        catch (SQLException ex) 
        {
            JOptionPane.showMessageDialog(null,"NewProd: designdesc()\n"+ ex, BTrek.getRBString("Message"), 1);
        }
        return("");
    }
    
    
    /********************************************
     * ActionListenter
     *
     ********************************************/
    
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
            if(exportImport.passkeyFrame !=null)
            exportImport.passkeyFrame.dispose(); 
            if(editSeqFrame.designSequenceFrame != null)
            editSeqFrame.designSequenceFrame.dispose();
            BTrek.removeContent(prodPanel);
            setFormEditable(false);
            setViewButtonEnabled(true);
            prodTable.setEnabled(true);
            if(viewSingleIconButton.isSelected()){
                copyAssignButton.setEnabled(true);
                combineAssignButton.setEnabled(true);
                assignButton.setEnabled(false);
            }
            else {
                copyAssignButton.setEnabled(false);
                combineAssignButton.setEnabled(false);
                assignButton.setEnabled(true);
            }
            pasteAssignButton.setEnabled(false);
            copyAssignButton.setEnabled(true);
        }
        else if(source == viewAllIconButton)
        {
            copyAssignButton.setEnabled(true);
            clearButton.setEnabled(false);
            redisplayAllProd();
            confirmProdButton.setEnabled(false);
        }
        else if(source == viewSingleIconButton){
            redisplaySingleProd();
            confirmProdButton.setEnabled(false);
        }
        else if(source == viewMOIconButton){
            redisplayMOProd();
            confirmProdButton.setEnabled(true);
        }
        else if(source == regHangerQtyButton){
            int quantity = Integer.parseInt(qtyTxt.getText().trim());
//            String combinesize="";
//            if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
//                combinesize= sizeTxt.getText();
//            else
//                combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText();
            String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }
            
            BTrek.getQtyLotAssign().directLoad(MOTxt.getText(),articleid, 
            color, articlesize,qtyTxt.getText(),setid,setsize,designid);
            
            
            
            //BTrek.getQtyLotAssign().directLoad(MOTxt.getText(),designCodeTxt.getText(), 
            //colorTxt.getText(), sizeTxt.getText(),qtyTxt.getText(),setIDTxt.getText(),setsizeTxt.getText(),dsnTxt.getText());
            
            
            
        }
        else if(source == startLoadButton){
            LoadingCurrent();
            BTrek.gettcpclient().sendData("stationassign!");
        }
        else if(source == stopLoadButton){
            StopLoadingCurrent();
            BTrek.gettcpclient().sendData("stationassign!");
        }
        else if(source == assignButton){
            formatDesignSeqForAssigning();
           // BTrek.gettcpclient().sendData("stationassign!");
        }
        else if(source == combineAssignButton){
            combineAssignIndex = prodTable.getSelectedRows();
            if(combineAssignIndex.length <= 0){
                JOptionPane.showMessageDialog(null, BTrek.getRBString("PAErrSelProdAssign"), BTrek.getRBString("Message"), 1);
                return;
            }
            MOTxt.setText(CombinedStr);
            colorTxt.setText(CombinedStr);
            RGBL.setBackground(UIManager.getColor(("Button.background")));
            sizeTxt.setText(CombinedStr);
            shipDestTxt.setText(CombinedStr);
            shipDateDC.clearSelection();
            qtyTxt.setText("0");
            //set combined order and cut qty
            int combineOrderQty = 0;
            for(int i=0; i < combineAssignIndex.length; i++){
                combineOrderQty += ((Integer)prodTable.getValueAt(combineAssignIndex[i], 7)).intValue();
            }
            orderQtyTxt.setValue(new Integer(combineOrderQty));
            prodTable.setEnabled(false);
            setFormEditable(true);
            setViewButtonEnabled(false);
            combineAssignFlag = true;
            prodTable.setEnabled(false);

            ((MyTableModel)prodAssignTable.getModel()).setStartEditColumn(6);

            TableColumnModel tcm = prodAssignTable.getColumnModel();
            for(int i=6; i < prodAssignTable.getColumnCount(); i++){
                TableColumn tc = tcm.getColumn(i);
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                colRenderer.setBackground(Color.LIGHT_GRAY);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
            copyAssignButton.setEnabled(false);
            combineAssignButton.setEnabled(false);            
            pasteAssignButton.setEnabled(true);
            this.updateUI();
        }
        else if(source == saveButton){
           //String checkingforbstn="";
           if(BTrek.getBuf_Type().equals("UNLOAD"))
           //{
               saveUnloadAction();
           //}
           //DebugLog("ProdAssign.java(SaveButton),Save Sequence 21\n");}
           else if (BTrek.getBuf_Type().equals("BUFFER")) //Fiza 071221
           //{
           /*{}*/saveBufferAction();                        //Fiza 071221
           //DebugLog("ProdAssign.java(SaveButton),Save Sequence 22\n");
           //}
           else if (BTrek.getBuf_Type().equals("MULTI")) //Fiza added 030322
               saveUnloadAction();
           else
             saveAction();
           //DebugLog("ProdAssign.java(SaveButton),Save Sequence 23\n");
           BTrek.gettcpclient().sendData("stationassign!");
        }
        else if(source == cancelButton){
            setFormEditable(false);
            setViewButtonEnabled(true);
            prodTable.setEnabled(true);
            displayProdAssign();
            ProAssign_mouseclick=false;
            if(viewSingleIconButton.isSelected()){
                copyAssignButton.setEnabled(true);
                combineAssignButton.setEnabled(true);
                assignButton.setEnabled(false);
                }
            else {
                copyAssignButton.setEnabled(false);
                combineAssignButton.setEnabled(false);
                assignButton.setEnabled(true);
            }
            pasteAssignButton.setEnabled(false);
            copyAssignButton.setEnabled(true);
        }
        else if(source == clearButton){
            clearForm();
        }
        else if(source == copyAssignButton){
            String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }
            
                String combinesize="";
                if(setid==""&&setsize=="")
                {
                    combinesize= articlesize;
                }
                else
                {
                    combinesize=setid+setsize+articlesize+articleid+designid;
                    //combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                }
                    prodIDValue_copy=MOTxt.getText()+color+ combinesize;
                prodAssignCopyVec = (Vector)prodAssignVec.clone();
                pasteAssignButton.setEnabled(true);
                setViewButtonEnabled(false);
                setFormEditable(true);
                clearButton.setEnabled(false);
                combineAssignButton.setEnabled(false);
                combineAssignFlag = true;
        }
        else if(source == pasteAssignButton){
            combineAssignIndex = prodTable.getSelectedRows();
            if(combineAssignIndex.length <= 0){
                JOptionPane.showMessageDialog(null, BTrek.getRBString("PAErrSelProdAssign"), BTrek.getRBString("Message"), 1);
                return;
            }
            //set combined order and cut qty
            int combineOrderQty = 0;
            for(int i=0; i < combineAssignIndex.length; i++){
                combineOrderQty += ((Integer)prodTable.getValueAt(combineAssignIndex[i], 9)).intValue();
            }
            orderQtyTxt.setValue(new Integer(combineOrderQty));
            try {      
                int largestStCount = 0;    
                int seqCnt = 1;
                String articleid=designCodeTxt.getText();
                String temp="";
                temp=GetID("ArticleID",designCodeTxt.getText());            
                if(temp!="")
                {
                    articleid=temp;
                } 
                psDesignSeqQuery.setString(1,articleid);                
                DesignSeqVec = BTrek.getMasterDB().preQueryToVector(psDesignSeqQuery);
                prodAssignVec=new Vector();
                for(int i=0; i < DesignSeqVec.size(); i++)
                {
                    Integer indexValue = new Integer(seqCnt);
                    String opCodeValue = ((Vector)DesignSeqVec.elementAt(i)).elementAt(0).toString();
                    String opDescValue = ((Vector)DesignSeqVec.elementAt(i)).elementAt(1).toString();
                    String pcsRateValue = ((Vector)DesignSeqVec.elementAt(i)).elementAt(2).toString();
                    String SAMValue = ((Vector)DesignSeqVec.elementAt(i)).elementAt(3).toString();
                    Vector newRow = new Vector();
                    newRow.add(BTrek.getProductionLine());
                    newRow.add(indexValue);
                    newRow.add(opCodeValue);
                    newRow.add(opDescValue);
                    newRow.add(BTrek.getDecimalConvert().PieceRateDecimal(pcsRateValue));
		    newRow.add(BTrek.getDecimalConvert().SAMDecimal(SAMValue));
                    prodAssignVec.add(newRow);
                    seqCnt++;
              }
               psStAssignQuery.setString(1, BTrek.getProductionLine());    //prodLine;
               psStAssignQuery.setString(2, prodIDValue_copy); 
               for(int i=0; i < prodAssignCopyVec.size(); i++){
                Vector curRow = (Vector)prodAssignCopyVec.elementAt(i);
                  psStAssignQuery.setString(3, curRow.elementAt(2).toString()); //OpCode
                  Vector stAssignVec = BTrek.getDB().preQueryToVector(psStAssignQuery);
                  Vector curRow_copy=null;
                  try
                  {
                    curRow_copy = (Vector)prodAssignVec.elementAt(i);
                  } 
                  catch (Exception ex)
                  {
                      System.err.print(ex);
                  }
                 for(int k=0; k < stAssignVec.size(); k++)
                 {
                  try{
                    curRow_copy.add(stAssignVec.elementAt(k));
                  } catch (Exception ex1)
                  {
                  System.err.print(ex1);
                  }
                 }
                      //find the largest entry
                 if(largestStCount < stAssignVec.size()){
                    largestStCount = stAssignVec.size();
                 }
                    stAssignVec.clear(); //clear the vector before it is replaced
                  }
                    //check if the col exceed the current column value, if so, then increase it.
                if((largestStCount+6)  > prodAssignColName.size()){
                    int sizeIncrease = (largestStCount + 6) - prodAssignColName.size();
                    int startSize = prodAssignColName.size() - 5;
                    for(int p=0; p < sizeIncrease; p++){
                        prodAssignColName.add(String.valueOf(startSize));
                        startSize++;
                    }
                }
                //increase the empty column accordingly to the size of prodAssignCol
                for(int i=0; i < prodAssignVec.size(); i++){
                    Vector curRow = (Vector)prodAssignVec.elementAt(i);
                    int startSize = curRow.size();
                    for(int j=startSize; j < prodAssignColName.size(); j++){
                        curRow.add("");
                    }
                }
                MyTableModel curTM = new MyTableModel(prodAssignVec, prodAssignColName);
                curTM.addTableModelListener(this);
                prodAssignTable.setModel(curTM);
                ((MyTableModel)prodAssignTable.getModel()).setStartEditColumn(5);
                TableColumnModel tcm = prodAssignTable.getColumnModel();
                int [] widthSize = {50,50,100,160,75,75};
                for(int i=0; i < prodAssignTable.getColumnCount(); i++){
                    TableColumn tc = tcm.getColumn(i);
                    if(i < widthSize.length){
                        tc.setPreferredWidth(widthSize[i]);
                    }
                    else{
                        tc.setPreferredWidth(30);
                    }
                    if(i==0){
                    DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                    colRenderer.setBackground(Color.LIGHT_GRAY); //grey color
                    colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                    tc.setCellRenderer((TableCellRenderer)colRenderer);
                    }
                    if(i>=6){
                        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                        colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                        colRenderer.setBackground(Color.LIGHT_GRAY);
                        tc.setCellRenderer((TableCellRenderer)colRenderer);
                    }
            }
               } catch (SQLException ex) {
                Logger.getLogger(ProdAssign.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        else if(source == addStationButton){
            MyTableModel curTM = (MyTableModel)prodAssignTable.getModel();
            Vector newCol = new Vector();
            for(int i=0; i < prodAssignTable.getRowCount(); i++){
                newCol.add("");
            }
            String newLastIndex = String.valueOf(prodAssignTable.getColumnCount()-5);
            curTM.addCol(newLastIndex, newCol);
            formatDesignSeqTable();
            formatDesignSeqForAssigning();
        }
        else if(source == removeStationButton){
            //check if the column as value before remove
            boolean isDataExists = false;
            int lastColIndex = prodAssignTable.getColumnCount()-1;
            for(int i=0; i < prodAssignTable.getRowCount(); i++){
                if(!(prodAssignTable.getValueAt(i, lastColIndex).toString().trim().equals(""))){
                    isDataExists = true;
                }
            }
            if(isDataExists){
                //System.out.println("Data exists in the last column. Cannot remove!");
            }
            else if(lastColIndex <= 5){
                //System.out.println("Leave at least one column for station setting. Cannot remove! ");
            }
            else{
                MyTableModel curTM = (MyTableModel)prodAssignTable.getModel();
                curTM.removeCol();
            }
            formatDesignSeqTable();
            formatDesignSeqForAssigning();
        }
        else if(source == designSeqRefreshButton){
            displayProd();
            displayProdAssign();
        }
        /* Fiza Start Added 110222 */
        /*else if(source == reAssign){
            //reAssignProd();{ 
            //DebugLog("ProdAssign.java(ReAssignButton),ReAssignProd 1\n");}
            displayProd();{ 
            DebugLog("ProdAssign.java(ReAssignButton),ReAssignProd 2\n");}
            displayProdAssign();{ 
            DebugLog("ProdAssign.java(ReAssignButton),ReAssignProd 3\n");}
        }*/
        /* Fiza End Added 110222 */
        else if(source == editSeqButton){
            String articleid=designCodeTxt.getText();
                String temp="";
                temp=GetID("ArticleID",designCodeTxt.getText());            
                if(temp!="")
                {
                    articleid=temp;
                } 
             designCode = articleid;
             designDesc = designDescTxt.getText();
             BTrek.get_empdata().createpasskeyFrame();
             exportImport.frameName="EditDesignSeq";
        }
        else if(source == printButton){
        	PrintSMRT.printProdAssign();
        }
        else if((source == searchDesignTxt) || (source == searchDesignButton)){
        	SMCUtility.searchTable(searchDesignTxt.getText().trim(), 1, prodSclPane);
        }
        else if(source == confirmProdButton){
            BTrek.getProdCompletion().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdCompletion());
        }//        
        else if(source == exportButton)
        {
            ExportprodAssignTableAsCSV();
        }
    }
    public void DisplayEditSeqFrame()
    {
//        if(editSeqFrame == null)
//        {
//            editSeqFrame = BTrek.getDesignCode().getDesignSeq();
//            if(editSeqFrame == null){
                editSeqFrame = new ModDesignSeq();
//            }
//        }
        editSeqFrame.showFrame(designCode, designDesc);
    }        
  
      //Export-seema
    public void ExportprodAssignTableAsCSV() 
    {
       int seqWidth,opCodeWidth,decWidth,pieceRateWidth,samWidth,prLineWidth;
       
       if(prodAssignTable.getModel().getRowCount()>0)
       {
           String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }
           
            String combinesize="";
                if(setid==""&&setsize=="")
                {
                    combinesize= articlesize;
                }
                else
                {
                    combinesize=setid+setsize+articlesize+articleid+designid;
                    //combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                }
                String prodId =MOTxt.getText()+color+combinesize ;

           path=BTrek.getQCEmpReport().readGlobalExportPath(); 
             
           File dir=new File(path+"/"+"EXPORTDATAFiles");
           if (!dir.exists())
           {
              dir.mkdir();
           }
           dir=new File(path+"/EXPORTDATAFiles"+"/ProductionAssign");
           if (!dir.exists())
           {
               dir.mkdir(); 
           }
           path = path+"\\EXPORTDATAFiles\\ProductionAssign\\"+prodId+".csv";

           boolean alreadyExists = new File(path).exists();
           
           File fileDir = new File(path);
          
           if(alreadyExists)
           {
               int reply = JOptionPane.showConfirmDialog(null,"File already exist.Do you want to replace it?","Confirm", JOptionPane.YES_NO_OPTION);
               if (reply == JOptionPane.NO_OPTION)
               return;
           }
           try
           {
                 Writer pw = new BufferedWriter(new OutputStreamWriter(
			new FileOutputStream(fileDir), "UTF8"));
                
                 int prevWidth,curWidth,finalWidth;
                 seqWidth=opCodeWidth=decWidth=pieceRateWidth=samWidth=prLineWidth=0;
                
                                
                 
                 
                 pw.write(BTrek.getRBString("TCMONo")+": ,");
                 pw.write("\""+MOTxt.getText()+"\",");
                 pw.write(BTrek.getRBString("TCCSDBColor")+": ,");
                 pw.write("\""+color+"\",");
                 pw.append("\r\n");
                 pw.write(BTrek.getRBString("SDBCodeShort")+"\t");
                 pw.write("\""+setid+"\",");
                 pw.write(BTrek.getRBString("SsizeDBCodeShort")+"\t");
                 pw.write("\""+setsize+"\",");
                 pw.write(BTrek.getRBString("TArticleSize")+"\t");
                 pw.write("\""+articlesize+"\",");
                 pw.write(BTrek.getRBString("TCMODesignCode")+": ,");
                 pw.write("\""+articleid+"\",");
                 pw.write(BTrek.getRBString("TCNPOrderQty")+": ,");
                 pw.write("\""+orderQtyTxt.getText()+"\",");
                 pw.write(BTrek.getRBString("TCLoading")+": ,");
                 pw.write("\""+loadingTxt.getText()+"\",");
                 pw.append("\r\n");
                 pw.append("\r\n");
                 
                for (int j = 0; j < prodAssignTable.getModel().getColumnCount(); j++)
                {
                    prevWidth=0;curWidth=0;finalWidth=0;
                    System.out.println(j);
                    for (int i = 0; i < prodAssignTable.getModel().getRowCount(); i++)
                    {
                        curWidth=prodAssignTable.getModel().getValueAt(i,j).toString().trim().length();
                        if (prevWidth<curWidth)
                        {
                            finalWidth = curWidth;
                            prevWidth=prodAssignTable.getModel().getValueAt(i,j).toString().trim().length();
                        } 
                    }

                   int colLen=prodAssignTable.getModel().getColumnName(j).toString().length();
                   int noOfSpaces=finalWidth+2+4-colLen;
                   String strNoOfSpaces=" ";
                   if(noOfSpaces>0)
                   strNoOfSpaces=String.format("%" + noOfSpaces + "s", "");
               
                            
                   if(prodAssignTable.getModel().getColumnName(j).equals("PLine"))
                   {
                       prLineWidth=finalWidth;
                       pw.write(prodAssignTable.getModel().getColumnName(j)+strNoOfSpaces+",");
                   }         
                   else if(prodAssignTable.getModel().getColumnName(j).equals(BTrek.getRBString("TCDSDBSeq")))
                   {
                       seqWidth=finalWidth;
                        pw.write(prodAssignTable.getModel().getColumnName(j)+strNoOfSpaces+",");
                   }
                   else if(prodAssignTable.getModel().getColumnName(j).equals(BTrek.getRBString("TCODBOpCode")))
                   {
                       opCodeWidth=finalWidth;
                       pw.write(prodAssignTable.getModel().getColumnName(j)+strNoOfSpaces+",");
                   }
                   else if(prodAssignTable.getModel().getColumnName(j).equals(BTrek.getRBString("TCODBDesc")))
                   {
                       decWidth=finalWidth;
                       pw.write(prodAssignTable.getModel().getColumnName(j)+strNoOfSpaces+",");
                   }
                   else if(prodAssignTable.getModel().getColumnName(j).equals(BTrek.getRBString("TCODBPcsRate")))
                   {
                        pieceRateWidth=finalWidth;
                        pw.write(prodAssignTable.getModel().getColumnName(j)+strNoOfSpaces+",");
                   }
                   else if(prodAssignTable.getModel().getColumnName(j).equals(BTrek.getRBString("TCODBSAM")))
                   {
                       samWidth=finalWidth;
                       pw.write(prodAssignTable.getModel().getColumnName(j)+strNoOfSpaces+",");
                   }
                   else
                   {
                      if(colLen==1)
                      {
                          noOfSpaces=6;
                      }
                      else if(colLen==2)
                      {
                          noOfSpaces=5;
                      }
                      else if(colLen==3)
                      {
                          noOfSpaces=4;
                      }
                      strNoOfSpaces=String.format("%" + noOfSpaces + "s", "");
                      pw.write(prodAssignTable.getModel().getColumnName(j)+strNoOfSpaces+",");
                   }
                }
                pw.append("\r\n");

                for(int i = 0; i < prodAssignTable.getModel().getRowCount(); i++) 
                {
                  for(int x = 0; x < prodAssignTable.getModel().getColumnCount(); x++) 
                  {
                      try
                      {
                          int pLineLen= prLineWidth-prodAssignTable.getModel().getValueAt(i,x).toString().length()+4;   
                          int seqLen=seqWidth-prodAssignTable.getModel().getValueAt(i,x).toString().length()+4;
                          int decLen=decWidth-prodAssignTable.getModel().getValueAt(i,x).toString().trim().length()+4;
                          int opCodelen=opCodeWidth-prodAssignTable.getModel().getValueAt(i,x).toString().length()+4;
                          int pieceRatelen=pieceRateWidth-prodAssignTable.getModel().getValueAt(i,x).toString().length()+4;
                          int sAMlen=samWidth-prodAssignTable.getModel().getValueAt(i,x).toString().length()+4;
                         
                          
                          
                           if(prodAssignTable.getModel().getColumnName(x).equals("PLine"))
                           {
                              String pLineSpc = String.format("%" + pLineLen + "s", "");
                              pw.write("\""+prodAssignTable.getModel().getValueAt(i,x)+"\""+pLineSpc +",");
                           }      
                           else if(prodAssignTable.getModel().getColumnName(x).equals(BTrek.getRBString("TCDSDBSeq")))
                           {
                              String seqSpc = String.format("%" + seqLen + "s", "");
                              pw.write("\""+prodAssignTable.getModel().getValueAt(i,x)+"\""+seqSpc +",");
                           }
                           else if(prodAssignTable.getModel().getColumnName(x).equals(BTrek.getRBString("TCODBOpCode")))
                           {
                               String opCodeSpc=String.format("%" + opCodelen + "s", "");
                               pw.write("\""+prodAssignTable.getModel().getValueAt(i,x)+"\""+opCodeSpc+",");
                           }
                           else if(prodAssignTable.getModel().getColumnName(x).equals(BTrek.getRBString("TCODBDesc")))
                           {
                               String decSpc=String.format("%" + decLen + "s", "");
                               pw.write("\""+prodAssignTable.getModel().getValueAt(i,x).toString().trim()+"\""+decSpc+",");
                           }
                           else if(prodAssignTable.getModel().getColumnName(x).equals(BTrek.getRBString("TCODBPcsRate")))
                           {
                               String pieceRateSpc=String.format("%" + pieceRatelen+ "s", "");
                               pw.write("\""+prodAssignTable.getModel().getValueAt(i,x)+"\""+pieceRateSpc+",");
                           }
                           else if(prodAssignTable.getModel().getColumnName(x).equals(BTrek.getRBString("TCODBSAM")))
                           {
                               String sAMSpc=String.format("%" + sAMlen + "s", "");
                               pw.write("\""+prodAssignTable.getModel().getValueAt(i,x)+"\""+sAMSpc+",");
                           }
                           else
                           {
                               int stnLen;
                               if(prodAssignTable.getModel().getValueAt(i,x).toString().length()==2)
                               {
                                   stnLen=3;
                               }
                               else if(prodAssignTable.getModel().getValueAt(i,x).toString().length()==1)
                               {
                                   stnLen=4;
                               }
                               else
                               {
                                   stnLen=5;
                               }
                                String stnSpc=String.format("%" + stnLen + "s", "");
                                pw.write("\""+prodAssignTable.getModel().getValueAt(i,x)+"\""+stnSpc+",");
                           }   
                      }
                      catch (Exception e)
                      {
                         e.printStackTrace();
                      }	
                  }
                  pw.append("\r\n");
                }
                pw.flush();
                pw.close();
                int index= path.lastIndexOf("\\");
                JOptionPane.showMessageDialog(null, BTrek.getRBString("ExportFile")+path.substring(0, index));
           }
           catch (Exception e)
           {
             e.printStackTrace();
           }	
       }
    }
    /********************************************
     * ListSelectionListenter -- MO Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le)
    {
        int selectedRow;
        ListSelectionModel lsm = prodTable.getSelectionModel();
        ListSelectionModel lsm_Assign = prodAssignTable.getSelectionModel();
        
        if(le.getValueIsAdjusting()) {
            return;
        }
        if(lsm_Assign.isSelectionEmpty()) {
            prodAssignTable.getSelectedRow();
        }
        else {
            prodAssignTable.getSelectedRow();
            prodAssignTable.getSelectedColumn();  
        }
        if(lsm.isSelectionEmpty()) {
            setProdAssignInfo(prodTable.getSelectedRow()); // give -1 as no selection
            setLoadAssignInfo();
        }
        else {
            setProdAssignInfo(prodTable.getSelectedRow());
            selectedRow = prodTable.getSelectedRow();
            setLoadAssignInfo();
        }
        prodAssignTable.getSelectedRow();
    }
 
    /********************************************
     * MouseListenter -- MO Table
     *
     ********************************************/

    public void mouseClicked(MouseEvent e){
        try {
            Object source = e.getSource();
            int column = prodTable.getColumnModel().getColumnIndexAtX(e.getX());
            int row    = e.getY()/prodTable.getRowHeight(); 
            
            int stnassign = 12;
            
            if(prodAssignTable.getSelectedRow() > -1){
                column = 0;
            }
             //Export-seema
            if(prodTable.getSelectedRow()>-1)
            {
              exportButton.setEnabled(true);
            }
            if(column==stnassign)
            {
                stnassingFlag=true;
                setLoadAssignInfo();
            }
            String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }
           
            String combinesize="";
                if(setid==""&&setsize=="")
                {
                    combinesize= articlesize;
                }
                else
                {
                    combinesize=setid+setsize+articlesize+articleid+designid;
                    //combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                }
                String prodid=  MOTxt.getText()+color+combinesize;// sizeTxt.getText();
            String curloading="";
            
            psselstnassign.setString(1, prodid);
            psselstnassign.setString(2, BTrek.getProductionLine());
            ResultSet rs_selstnassign = psselstnassign.executeQuery();
            while(rs_selstnassign.next()){
                curloading = rs_selstnassign.getString("CURLOADING");
            }rs_selstnassign.close();

            if(loadingTxt.getText().equals("Loading...") || loadingTxt.getText().equals("Unloading..."))
            {
                if(!firstSeqFlag)
                {
                    startLoadButton.setEnabled(false);
                    stopLoadButton.setEnabled(false);
                    editSeqButton.setEnabled(true);
                }
                else
                {
                    startLoadButton.setEnabled(false);
                    stopLoadButton.setEnabled(true);
                    editSeqButton.setEnabled(true);
                }
            }
            else if(loadingTxt.getText().equals("N") && firstSeqFlag)
            {
                startLoadButton.setEnabled(true);
                stopLoadButton.setEnabled(false);
                editSeqButton.setEnabled(true);
            }
         //   loadStnTxt.setValue(prodTable.getValueAt(row,9));
        } catch (SQLException ex) {
            Logger.getLogger(ProdAssign.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void mouseEntered(MouseEvent e){
        // Object source = e.getSource();
          //System.out.print("mouseenter");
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
        if(e.getSource() == prodAssignTable.getModel())
        {
                QC1= String.valueOf(BTrek.getQCStation1());
                QC2= String.valueOf(BTrek.getQCStation2());
                OL1= String.valueOf(BTrek.getOLStn1());
                OL2= String.valueOf(BTrek.getOLStn2());
                int row = e.getFirstRow();
                int column = e.getColumn();
                //catch any out of range cell activation in the table model
                if(row < 0 || row >= prodAssignTable.getRowCount() ||
                        column < 0 || column >= prodAssignTable.getColumnCount())
                {
                    return;
                }
                //first catch if the input is valid
                try
                {
                    int currentCellValue = 0;
                    String currentCellValueStr = "0";
                    if(prodAssignTable.getValueAt(row, column) == null)
                    {
                        //if no value (object), set the cell with an empty string
                        prodAssignTable.setValueAt("", row, column);
                        return;
                    }
                    String currentStr = prodAssignTable.getValueAt(row, column).toString();
                    int originStrSize = currentStr.length();
                    currentStr = currentStr.trim();
                    //remove any excess space first and quit
                    if(originStrSize != currentStr.length())
                    {
                        prodAssignTable.setValueAt(currentStr,row, column);
                        return;
                    }
                    if(!currentStr.equals(""))
                    {
                        currentCellValueStr = currentStr;
                    }
                    int numStation = Integer.parseInt(BTrek.getNumStation());
                    if(currentCellValue > numStation)
                    {
                        JOptionPane.showMessageDialog(null,BTrek.getRBString("PAErrMaxStn")+" "+
                                                      BTrek.getNumStation()+".", BTrek.getRBString("Message"), 1);
                        prodAssignTable.setValueAt("", row, column);
                    }
                } 
                catch(NumberFormatException numErr)
                {
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("ErrIntFormat"), BTrek.getRBString("Message"), 1);
                    prodAssignTable.setValueAt("", row, column);
                    return;
                }
            String prodidValue,opcodeValue="";
            String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }
           
            String combinesize="";
                if(setid==""&&setsize=="")
                {
                    combinesize= articlesize;
                }
                else
                {
                    combinesize=setid+setsize+articlesize+articleid+designid;
                    //combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                }
           String prodid=  MOTxt.getText()+color+combinesize;// sizeTxt.getText();
           String stationID = "",checkloadstn="";
           stationID = prodAssignTable.getValueAt(row,column).toString();
           String opCode=prodAssignTable.getValueAt(row,2).toString();
           String seqNo=prodAssignTable.getValueAt(row,1).toString();
         
          if(!stationID.equals("")){
            int numberofstn = Integer.parseInt(BTrek.getNumStation());
            int integerstn = Integer.parseInt(stationID);
            if(integerstn>numberofstn){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("PAStnAssign")+ numberofstn);
                prodAssignTable.setValueAt("", row, column);
            }
            if((QC1.equals(stationID))||(QC2.equals(stationID)))
            { 
                String confirmStartTxt = BTrek.getRBString("PAStationID")+stationID+" "+BTrek.getRBString("PAQCstation");
                String confirmStartTitle = BTrek.getRBString("ProdWarming");
                int optionType = JOptionPane.YES_NO_OPTION;
                int msgType = JOptionPane.WARNING_MESSAGE;
                int selectedValue = JOptionPane.showConfirmDialog(null,
                                    confirmStartTxt,
                                    confirmStartTitle,
                                    optionType,
                                    msgType);

                if(selectedValue != 0){
                    prodAssignTable.setValueAt("", row, column);
                    return ;
                }
            }
            if ((OL1.equals(stationID))||(OL2.equals(stationID)))
            {
                String confirmStartTxt = BTrek.getRBString("PAStationID")+stationID+" "+BTrek.getRBString("PAOLstation");
                String confirmStartTitle = BTrek.getRBString("ProdWarming");
                int optionType = JOptionPane.YES_NO_OPTION;
                int msgType = JOptionPane.WARNING_MESSAGE;
                int selectedValue = JOptionPane.showConfirmDialog(null,
                                    confirmStartTxt,
                                    confirmStartTitle,
                                    optionType,
                                    msgType);

                if(selectedValue != 0){
                    prodAssignTable.setValueAt("", row, column);
                    return ;
                }
            }
            try 
            {
                 //String infeedValue="";
                 String infeedValue="0"; //adding on 24/6/19
                 //String outfeedValue="";
                 String outfeedValue="0"; //adding on 24/6/19 
                 //String infeedStr = "select INFEED,OUTFEED from IN_OUTFEEDTABLE where STATIONID=?";
                 String infeedStr = "select INFEED,OUTFEED from IN_OUTFEEDTABLE where STATIONID=? AND STATIONID IN ("
                         +BTrek.getOutbuffstns()+","+BTrek.getInbuffstns()+","+BTrek.getReturn_buffstns()+","+
                         BTrek.getLoop_buffstns()+","+BTrek.getLoad_unload_stns()+")"; //adding on 24/6/19
                 PreparedStatement psInfeed=BTrek.getDB().getPreStat(infeedStr);
                 psInfeed.setString(1,stationID);
                 Vector getInfeedVec = BTrek.getDB().preQueryToVector(psInfeed);  
                 
                 if(getInfeedVec.size()>0)
                 {
                     if(((Vector)getInfeedVec.elementAt(0)).elementAt(0).toString()!=null)
                         infeedValue=((Vector)getInfeedVec.elementAt(0)).elementAt(0).toString();
                     if(((Vector)getInfeedVec.elementAt(0)).elementAt(1).toString()!=null)
                         outfeedValue=((Vector)getInfeedVec.elementAt(0)).elementAt(1).toString();
                 }
                 
                 if(infeedValue.equals("-1") && outfeedValue.equals("-1") && 
                         !String.valueOf(BTrek.getINSPECTSTN()).equals(stationID))
                 {
                     JOptionPane.showMessageDialog(null,BTrek.getRBString("PACHECKINFEEDOUTFEED"));
                     prodAssignTable.setValueAt("", row, column);
                     return ;
                 }
                 //else if((infeedValue.equals("-1") || infeedValue.equals(null)|| infeedValue.isEmpty()) && !String.valueOf(BTrek.getINSPECTSTN()).equals(stationID))
                 else if((infeedValue.equals("-1") || infeedValue.equals(null)|| infeedValue.isEmpty()) && !String.valueOf(BTrek.getINSPECTSTN()).equals(stationID) && !BTrek.getBuf_Type().equals("UNLOAD")) //added on 240619
                 {
                      JOptionPane.showMessageDialog(null,BTrek.getRBString("PACHECKINFEED"));
                      prodAssignTable.setValueAt("", row, column);
                      return ;
                 }
                    //*************************pscheck_bridgestn***********************//
//                    pscheck_bridgestn.setString(1, BTrek.getProductionLine());
                    Vector Vec_bridgestn = BTrek.getDB().preQueryToVector(pscheck_bridgestn);
                    for(int i=0;i<Vec_bridgestn.size();i++){
                      // Vector curRow = (Vector)Vec_bridgestn.elementAt(i);
                       String bridgestn = Vec_bridgestn.elementAt(i).toString();
                       if(bridgestn.equals(stationID)){
                            String confirmStartTxt = BTrek.getRBString("PAStationID")+stationID+" "+BTrek.getRBString("PABstation");
                            String confirmStartTitle = BTrek.getRBString("ProdWarming");
                            int optionType = JOptionPane.YES_NO_OPTION;
                            int msgType = JOptionPane.WARNING_MESSAGE;
                            int selectedValue = JOptionPane.showConfirmDialog(null,
                                                confirmStartTxt,
                                                confirmStartTitle,
                                                optionType,
                                                msgType);

                            if(selectedValue != 0){
                                prodAssignTable.setValueAt("", row, column);
                                return ;
                            }
                       }
                    }
                    //*********INSPECTION STATION****//
//                    String selinpsect = "SELECT INSPECTSTN FROM SETUP WHERE PRODLINE=? ";
//                    PreparedStatement psselinpsect;
//                    String inpsectstn;
//                    psselinpsect = BTrek.getDB().getPreStat(selinpsect);
//                    psselinpsect.setString(1, BTrek.getProductionLine());
//                    ResultSet rs_inspect = psselinpsect.executeQuery();
//                    while(rs_inspect.next()){
//                        inpsectstn = rs_inspect.getString("INSPECTSTN");
                    if(String.valueOf(BTrek.getINSPECTSTN()).equals(stationID)){
                        String confirmStartTxt = BTrek.getRBString("PAStationID")+stationID+" "+BTrek.getRBString("PAInspectstation");
                        JOptionPane.showMessageDialog(null,confirmStartTxt, BTrek.getRBString("Message"), 1);

                    }
                    //}
                   
                    //if(BTrek.getBuf_Type().equals("UNLOAD")) //original
                    if(BTrek.getBuf_Type().equals("UNLOAD") || BTrek.getBuf_Type().equals("BUFFER") || BTrek.getBuf_Type().equals("MULTI")) //Fiza BUFFER 161221 //Fiza MULTI 030322
                    {
                        String getOutBufStn="";
                        String[] ouBufStnArray=null;
                        getOutBufStn = BTrek.getOutbuffstns();
                        
                        int curAmt,outAmt;
                        curAmt=outAmt=0;
                        
                        ouBufStnArray=getOutBufStn.trim().split(","); 
                        if(ouBufStnArray!=null)
                        {
                            for(int k=0;k<ouBufStnArray.length;k++)
                            {
                                if(ouBufStnArray[k].equals(stationID))
                                {
                                    psGetCurAmtandOutAmt.setString(1, prodid);
                                    psGetCurAmtandOutAmt.setInt(2, Integer.parseInt(stationID));
                                    ResultSet rsb= psGetCurAmtandOutAmt.executeQuery(); 
                                    while(rsb.next())
                                    {
                                        //curAmt = rsb.getInt("CURAMT");
                                        outAmt = rsb.getInt("OUTAMT");//out amt unloadqty
                                    }
                                    rsb.close();
                                    
                                    psGetTotBufInPcs.setString(1, prodid);
                                    psGetTotBufInPcs.setInt(2, Integer.parseInt(stationID));
                                    ResultSet rs= psGetTotBufInPcs.executeQuery(); 
                                    while(rs.next())
                                    {
                                        curAmt = rs.getInt("BUFFINPCS"); //bufbalance
                                    }
                                    rs.close();
                                    
                                    
                                   BTrek.getUnloadAssign().directLoad(stationID,curAmt,outAmt,prodid,opCode,seqNo);
                                    break;
                                }
                            }
                        }
                        
                      
                    }
                    
                    
                //******************check loading station*******************//
             //if(!BTrek.getBuf_Type().equals("UNLOAD")) //original
             if(!BTrek.getBuf_Type().equals("UNLOAD")&& !BTrek.getBuf_Type().equals("BUFFER") && !BTrek.getBuf_Type().equals("MULTI"))  //Fiza BUFFER 161221 //Fiza MULTI 030322
             {
                    String M_prodid;
                    ResultSet m_prod =  pscheckproduction.executeQuery();
                    while(m_prod.next()){
                        M_prodid=m_prod.getString("PRODID");
                    pscheckLOADstn.setString(2,stationID);
                    pscheckLOADstn.setString(1,M_prodid);
                    ResultSet rs = pscheckLOADstn.executeQuery();
                    while(rs.next()){
                        checkloadstn=rs.getString("STATIONID").toString();
                       // checkprodid=rs.getString("PRODID").toString();
                      if(checkloadstn.equals(stationID)){
                 //        if(!prodid.equals(checkprodid)){
                            String confirmStartTxt = BTrek.getRBString("PAStationID")+stationID+" "+BTrek.getRBString("PAStnLoading")+"\n"
                                    + BTrek.getRBString("PADesignName");//+checkprodid;
                            String confirmStartTitle = BTrek.getRBString("ProdWarming");
                            int optionType = JOptionPane.YES_NO_OPTION;
                            int msgType = JOptionPane.WARNING_MESSAGE;

                            if(row==0)
                            {
                                    int selectedValue = JOptionPane.showConfirmDialog(null,
                                                        confirmStartTxt,
                                                        confirmStartTitle,
                                                        optionType,
                                                        msgType);
                                    if(selectedValue != 0){
                                        prodAssignTable.setValueAt("", row, column);
                                        return ;
                                    }
                            }
//                            else
//                            {
//                                    JOptionPane.showMessageDialog(null, BTrek.getRBString("PAStationID")+stationID+" "+BTrek.getRBString("PAStnLoading")+"\n"
//                                    +"Loading Station Cannot Be Normal Station");
//                                    prodAssignTable.setValueAt("", row, column);
//                                    return ; 
//                            }

                       }
                     }
                    }
            }
                 // }
                    
                } catch (SQLException ex) {
                    Logger.getLogger(ProdAssign.class.getName()).log(Level.SEVERE, null, ex);
                }
          }
          else
          {
//                pscheckprodid.setString(1, prodid);
//                ResultSet rs_checkprodid = pscheckprodid.executeQuery();
//                
//                while(rs_checkprodid.next())
//                {
//                    prodidValue = rs_checkprodid.getString("PRODID");
//                    opcodeValue = rs_checkprodid.getString("OPCODE");
//                }
//                rs_checkprodid.close();
                String opcodefrom_prodAssignTable = prodAssignTable.getValueAt(row,2).toString();
                if(opcodeValue.equals(opcodefrom_prodAssignTable))
                {
                  if(column>=6)
                  {
                      JTable prodAssignTable = new JTable()
                      {
                       public boolean isCellEditable(int row, int column)
                       {
                          return false;
                       }
                      };
                  }
                }
          }
//          } 
//          catch (SQLException ex) 
//          {
//                Logger.getLogger(ProdAssign.class.getName()).log(Level.SEVERE, null, ex);
//          }
        }
    }
    /********************************************
     * Internal class functions
     *
     ********************************************/
    private void redisplayMOProd(){
    	//keep the first MONo found and clear the entry with duplicated MO
    	String prevMO = "";
    	int MOColIndex = 0;
    	int ColorColIndex = 1;
    	int ColorPalColIndex = 2;
    	int SizeColIndex = 5;
    	int OrderQtyColIndex = 10;
//        int QtyColIndex = 10;//7
        int QtyColIndex = 9;
        int CutLotColIndex = 13;
        //int LoadingColIndex = 12;//9
        int LoadingColIndex = 12;
	prodMOVec.clear(); //clear vector to store default PID for each MO
    	
    	Vector orderQtyVec = new Vector();
    	int totalQty = 0;
        Vector pphVec = new Vector();
        int pph = 0;

	prodInfoVec.clear();

    	try{
	        for(int i=0; i <  prodDataVec.size(); i++)
                {
		    Vector curRow = (Vector)prodDataVec.elementAt(i);
	            //if found not the same design, clear it from the table
                    if(curRow.elementAt(MOColIndex).toString().equals(prevMO))
                    {
                    //calculate total sum of quantity
                    totalQty += Integer.parseInt(curRow.elementAt(OrderQtyColIndex).toString());                       
	            }
	            else
                    {
			if(i > 0)
                        {
                            //add the total qty to vector to be replaced later
                            orderQtyVec.add(new Integer(totalQty));
                            pphVec.add(new Integer(pph));
			}	
                        String combinesize="";
	                //set new quantity when found first entry of the MO
	                totalQty = Integer.parseInt(curRow.elementAt(OrderQtyColIndex).toString()); 
                        //store mo, color & size for later used in displaying default station assignment
                        Vector newDefaultPIDRow = new Vector();
                        newDefaultPIDRow.add(curRow.elementAt(MOColIndex));
                        newDefaultPIDRow.add(curRow.elementAt(ColorColIndex));
                        newDefaultPIDRow.add(curRow.elementAt(SizeColIndex));
                        prodMOVec.add(newDefaultPIDRow);

                        //store the chosen MO into prodInfoVec for display
                        Vector newRow = new Vector();
                        
                        for(int k=0; k<9; k++)
                       // for(int k=0; k<=11; k++)
                        {
                            if(k==ColorColIndex || k==SizeColIndex || k==CutLotColIndex || k==LoadingColIndex){
                               newRow.add(COMBINE_STR_VALUE);
                            }
                            else if(k==ColorPalColIndex)
                            {
                               newRow.add(Color.WHITE);
                            }
                            else
                            {
                               newRow.add(curRow.elementAt(k));
                            }						
                        }
			    prodInfoVec.add(newRow);
	            }
		    //store new prev MO value
		    prevMO = ((Vector)prodDataVec.elementAt(i)).elementAt(MOColIndex).toString();
	        }
                
                orderQtyVec.add(new Integer(totalQty));
                pphVec.add(new Integer(pph));
	        //add totol quantity
	        for(int i=0; i <  prodInfoVec.size(); i++)
                {
                    ((Vector)prodInfoVec.elementAt(i)).setElementAt(orderQtyVec.elementAt(i), OrderQtyColIndex);
                    ((Vector)prodInfoVec.elementAt(i)).setElementAt(pphVec.elementAt(i), QtyColIndex);
	        }
    	}
        catch (Exception ex)
        {
    	   JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
    	}
        
        constructProdTable();
        viewSingleFlag = false;
        viewMOFlag = true;
        displayProdAssign(); //redisplay prodAssign
        combineAssignButton.setEnabled(false);
        assignButton.setEnabled(true);
        copyAssignButton.setEnabled(false);
        regHangerQtyButton.setEnabled(false);//orginal is false
    } 

    public void redisplayAllProd(){
        //clear all the old rows & and add the original data
        prodInfoVec.clear();
        prodInfoVec = (Vector)prodDataVec.clone();
        constructProdTable();
        viewSingleFlag = false;
        viewMOFlag = false;
        displayProdAssign(); //re display product assign
        combineAssignButton.setEnabled(false);
        assignButton.setEnabled(true);
        copyAssignButton.setEnabled(true);
        regHangerQtyButton.setEnabled(true);
    }

    private void redisplaySingleProd(){
        try{
            if(viewSingleFlag){
                return;  //if already in the single view mode, do nothing
            }
            //check if the table is selected 
            int selRow = prodTable.getSelectedRow();
            if(selRow < 0){
                JOptionPane.showMessageDialog(null, BTrek.getRBString("PAErrSelProdView"), BTrek.getRBString("Message"), 1);
                viewAllIconButton.setSelected(true);
                return;
            }
            //check if in ViewMO mode and 
            int colorColIndex = 2;
            String colorSel = prodTable.getValueAt(selRow, colorColIndex).toString();   

            if(colorSel.equals(COMBINE_STR_VALUE))
            {
                viewMOIconButton.setSelected(true);
                return; //do nothing as it is in View MO Mode
            }
            
            int designColIndex = 1;

            String selDesign = prodTable.getValueAt(selRow, designColIndex).toString();
		
            String newLine = null;
            //get the design sequence of the selected production
           //store the prodSeq
            //clear the unselected design
            for(int i=0; i <  prodInfoVec.size(); i++)
            {
                //if found not the same design, clear it from the table
                if(!(((Vector)prodInfoVec.elementAt(i)).elementAt(designColIndex).toString().equals(selDesign))){
                    prodInfoVec.removeElementAt(i);
                    i--;
                }
            }
            constructProdTable();
            viewSingleFlag = true;
            viewMOFlag = false;
            displayProdAssign(); //redisplay prodAssign
            combineAssignButton.setEnabled(true);
            assignButton.setEnabled(false);
            copyAssignButton.setEnabled(true);
            clearButton.setEnabled(false);
            regHangerQtyButton.setEnabled(true);
        } 
        catch (Exception ex2)
        {
            JOptionPane.showMessageDialog(null, "ProdAssign: redisplaySingleProd()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
    }

    private void constructProdTable(){
        String checkloadingempty="";
        int colorCol = 2;
        String prodIDValue=""; String loadstn="";
        try
        {
        //add the designSeq check and display
        for(int i=0; i < prodInfoVec.size(); i++)
        {
            int firstSeq=0;
            Vector curRow = (Vector)prodInfoVec.elementAt(i);
            //add design Seq check and display
            psDesignSeqQuery.setString(1,curRow.elementAt(6).toString());   
            String combinesize="";
            if(curRow.elementAt(3).toString().equals("")&&curRow.elementAt(4).toString().equals(""))
                combinesize=curRow.elementAt(5).toString();
            else
                combinesize =curRow.elementAt(3).toString()+curRow.elementAt(4).toString()+curRow.elementAt(5).toString()+curRow.elementAt(6).toString()+curRow.elementAt(11).toString();
            prodIDValue = curRow.elementAt(0).toString()+ curRow.elementAt(1).toString()+combinesize;
           // curRow.elementAt(5).toString();
            
            psFirstSeqStr.setString(1, prodIDValue);
            Vector getFirstSeq = BTrek.getDB().preQueryToVector(psFirstSeqStr);
            
            if(getFirstSeq.size()>0 && getFirstSeq.elementAt(0)!=null)
              firstSeq = Integer.parseInt(getFirstSeq.elementAt(0).toString());
            
            psshowloadingstn.setString(1,prodIDValue);
            psshowloadingstn.setInt(2,firstSeq);
            psshowloadingstn.setString(3,BTrek.getProductionLine());
            
            ResultSet rs=psshowloadingstn.executeQuery();
            while(rs.next()){
                checkloadingempty=rs.getString("LOADINGSTN");
            }
            rs.close();
            loadstn =checkloadingempty+=","; //loading station will describe as (,) line 2 in SMCJB 
            if(loadstn.equals("null,")){
                loadstn="";
            }else{
                loadstn =loadstn;
            }
            curRow.add(loadstn);
        }
        
        MyTableModel prodDataTM = new MyTableModel(prodInfoVec, prodColName);
        prodTable.setModel(prodDataTM);
        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();
        String curMOValue = "";
        String nextMOValue = "";
        String loadMsg="";
        if(BTrek.getBuf_Type().equals("UNLOAD"))
           loadMsg = "Unloading...";
        else
           loadMsg = "Loading...";
        String prodid = "";
        int MOCol = 10;
        String loading_station="";//,compareprodid="";
        for(int i=0; i < prodTable.getRowCount(); i++)
        {
            curMOValue = prodTable.getValueAt(i, MOCol).toString();
            loading_station = prodTable.getValueAt(i, 11).toString();
             String combinesize="";
            if(prodTable.getValueAt(i, 3).toString().equals("")&&prodTable.getValueAt(i, 4).toString().equals(""))
                combinesize= prodTable.getValueAt(i, 5).toString();
            else
                combinesize=prodTable.getValueAt(i, 3).toString()+prodTable.getValueAt(i, 4).toString()+
                    prodTable.getValueAt(i, 5).toString()+prodTable.getValueAt(i, 6).toString()+prodTable.getValueAt(i, 11).toString();
            prodIDValue = prodTable.getValueAt(i, 0).toString()+ prodTable.getValueAt(i, 1).toString()+combinesize;
                    //prodTable.getValueAt(i, 5).toString();
            
            if(i == (prodTable.getRowCount()-1))
            {
                nextMOValue = "";
            }
            else
            {
                nextMOValue = prodTable.getValueAt(i+1, MOCol).toString();
            }
            if((curMOValue.equals(""))||(curMOValue.equals("N")))
            {
                prodTable.setValueAt("N", i, 10);
            }
            if((curMOValue.toString().equals("Y"))||(curMOValue.toString().equals("Loading...")) || (curMOValue.toString().equals("Unloading...")))
            {
                altPosVec.add(new Integer(i));
                prodTable.setValueAt(loadMsg, i, 10);
                if((curMOValue.toString().equals("Y"))&&(loading_station.equals("")))
                {
                   prodTable.setValueAt(",", i, 11);
                }
            }
        }
        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(3));
        centerColVec.add(new Integer(5));
        centerColVec.add(new Integer(7));
        
        prodTable.setDefaultRenderer(Color.class, new ProdTableCellRenderer(altPosVec, centerColVec, prodTable));
        prodTable.getTableHeader().setReorderingAllowed(false);
        prodTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        for(int j=0; j < prodTable.getRowCount(); j++)
        {
         if(prodTable.getValueAt(j, 10).toString().equals("Loading...") || prodTable.getValueAt(j, 10).toString().equals("Unloading...")){
             altPosVec.add(new Integer(j));
        }
         //change color to yellow and text color to red
        prodTable.setDefaultRenderer(String.class, new ProdAssigncolcolor(altPosVec));
        prodTable.setDefaultRenderer(Integer.class, new ProdAssigncolcolor(altPosVec, SwingConstants.CENTER));
        TableColumn tc = null;
         
        //adjust the column width
        int [] widthSize = {60,40,20,60,60,35,60,40,60,120,57,60};
        
        for(int i=0; i < widthSize.length; i++)
        {
            tc = prodTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);
            if((i==1)||(i==3)||(i==5)||(i==9)||(i==10))
            {
                tc.setCellRenderer(new ProdAssigncolcolor(altPosVec, SwingConstants.CENTER));

            }
            if((i==0)||(i==6)||(i==7))
            {
                tc.setCellRenderer(new ProdAssigncolcolor(altPosVec, SwingConstants.LEFT));
            }
            if(i==8)
            {
                tc.setCellRenderer(new ProdAssigncolcolor(altPosVec, SwingConstants.RIGHT));
            }
            if(i==12)
            {
                tc.setCellRenderer(new loadingstnhighlight());
            }
          }
        }
        }
        catch (SQLException sqle) 
        {
            try
            {
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                System.out.println(BTrek.getRBString(errorCode));
            } 
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } 
        catch (Exception ex2)
        {
            JOptionPane.showMessageDialog(null,"NewProd: displayProdAssign()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
    }
    //Fiza added - 161221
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
    //Fiza 
    public void displayProd(){
        int colorCol = 2;
        try{
            prodDataVec = BTrek.getMasterDB().preQueryToVector(psProdSelQuery);
            //DebugLog("ProdAssign.java(SaveButton),Save Sequence 1\n");   
            int RGBValue;
            Color newColor;
            for(int i=0; i < prodDataVec.size(); i++){
                String curloading="";
                
                RGBValue = Integer.parseInt(((Vector)prodDataVec.elementAt(i)).elementAt(colorCol).toString());
                //DebugLog("ProdAssign.java(SaveButton),Save Sequence 2\n");
                newColor = new Color(RGBValue);
                
                ((Vector)prodDataVec.elementAt(i)).setElementAt(newColor,colorCol);
                String combinesize="";
                if(((Vector)prodDataVec.elementAt(i)).elementAt(3).toString().equals("")&&((Vector)prodDataVec.elementAt(i)).elementAt(4).toString().equals(""))
                    combinesize= ((Vector)prodDataVec.elementAt(i)).elementAt(5).toString();
                else{
                   combinesize=(((Vector)prodDataVec.elementAt(i)).elementAt(3).toString())+
                        (((Vector)prodDataVec.elementAt(i)).elementAt(4).toString())+
                        (((Vector)prodDataVec.elementAt(i)).elementAt(5).toString())
                        +(((Vector)prodDataVec.elementAt(i)).elementAt(6).toString()
                        +((Vector)prodDataVec.elementAt(i)).elementAt(11).toString());
                }
                String prodid = (((Vector)prodDataVec.elementAt(i)).elementAt(0).toString())+
                        (((Vector)prodDataVec.elementAt(i)).elementAt(1).toString())+combinesize;
                //DebugLog("ProdAssign.java(SaveButton),Save Sequence 3\n");
                        //(((Vector)prodDataVec.elementAt(i)).elementAt(5).toString());
                psselstnassign.setString(1, prodid);
                //DebugLog("ProdAssign.java(SaveButton),Save Sequence 4\n");
                psselstnassign.setString(2, BTrek.getProductionLine());
                //DebugLog("ProdAssign.java(SaveButton),Save Sequence 5\n");
                ResultSet rs_selstnassign = psselstnassign.executeQuery();
                //DebugLog("ProdAssign.java(SaveButton),Save Sequence 6\n");
                while(rs_selstnassign.next()){
                    curloading = rs_selstnassign.getString("CURLOADING");
                    //DebugLog("ProdAssign.java(SaveButton),Save Sequence 7\n");
                    }rs_selstnassign.close();
                if(curloading==null || curloading.isEmpty()){
                //DebugLog("ProdAssign.java(SaveButton),Save Sequence 8\n");    
                    curloading="N";
                }
                
                
                 if(curloading.equals("N"))
                 {
                    Vector bridgeStnIpVec= new Vector();
                    bridgeStnIpVec= BTrek.BridgeIPVector;
                   //DebugLog("ProdAssign.java(SaveButton),Save Sequence 9\n");
                    for(int l=0;l<bridgeStnIpVec.size();l++)
                    {
                        try
                        {
                        Vector remoteLoadingVec= new Vector();
                       // remotProdLine="";    
                        //DebugLog("ProdAssign.java(SaveButton),Save Sequence 10\n");
                        
                        String bridgeStnIP=bridgeStnIpVec.elementAt(l).toString();
                        //DebugLog("ProdAssign.java(SaveButton),Save Sequence 11\n");
//                        boolean isReachable =  InetAddress.getByName(bridgeStnIP).isReachable(50000);
//                        if(isReachable)
//                        {
                        String loadingStr =// "select StationID,PRODLINE from ["+bridgeStnIP+"].ONLINE_LOCALDB.dbo.STATIONASSIGN where ProdID=? AND OpCode=? ORDER BY replicate('0',len(StationID)),StationID           ";
                        "select CURLOADING from ["+bridgeStnIP+"].ONLINE_LOCALDB.dbo.STATIONASSIGN where PRODID COLLATE DATABASE_DEFAULT in(select CURDESIGNCODE \n" +
                        "from ["+bridgeStnIP+"].ONLINE_LOCALDB.dbo.STATION where CURDESIGNCODE='"+prodid+"') and CURLOADING='Y' and PRODID='"+prodid+"'";
                      
                        psLoadingStr = BTrek.getDB().getPreStat(loadingStr);
                        //DebugLog("ProdAssign.java(SaveButton),Save Sequence 12\n");
                       // psLoadingStr.setQueryTimeout(4);
                        remoteLoadingVec = BTrek.getDB().preQueryToVector(psLoadingStr);
                        //DebugLog("ProdAssign.java(SaveButton),Save Sequence 13\n");

                        if(remoteLoadingVec.size()>0 && remoteLoadingVec!=null)
                           curloading=remoteLoadingVec.elementAt(0).toString();
                        //DebugLog("ProdAssign.java(SaveButton),Save Sequence 14\n");
//                        }
                    //  boolean s=  InetAddress.getByName(bridgeStnIP).isReachable(5000);
                        
//                        ExecutorService executor = Executors.newSingleThreadExecutor();
//                        Future<String> future = executor.submit(new Callable() {
//                            public String call() throws Exception
//                            {
//                                System.out.println("task running!");
//                                Vector remoteLoadingVec = BTrek.getDB().preQueryToVector(psLoadingStr);
//                                return "OK";
//                            }
//                        });
//                        
//                        try 
//                        {
//                            future.get(5, TimeUnit.SECONDS); //timeout is in 5 seconds
//                        } 
//                        catch (TimeoutException e) 
//                        {
//                            // psLoadingStr.cancel();
//                             System.err.println("Timeout");
//                            psLoadingStr.cancel();
//                            //future.cancel(true);
//                        }
//                        executor.shutdownNow();                
                        
//                        psLoadingStr.setQueryTimeout(5);
//                        ResultSet rs = psLoadingStr.executeQuery();
//                        while(rs.next())
//                        {
//                          curloading=rs.getString("CURLOADING");
//                        }
//                        rs.close();
                        
                        
//                        for(int m=0;m<remoteProdAssignVec.size();m++)
//                        {
//                          stAssignVec.add(((Vector)remoteProdAssignVec.elementAt(m)).elementAt(0));
//                        }
//
//
//                         if(stAssignVec.size()>0 && stAssignVec!=null)
//                         { 
//                             curRow.setElementAt(remotProdLine, 0);
//                             globalStnAssignVec.add(curRow.elementAt(2).toString());
//                             break;
//                         }
                        }
                        catch(Exception ex)
                        {
                            ex.printStackTrace();
                            //DebugLog("ProdAssign.java(SaveButton),Save Sequence 15\n");
                        }


                    }
                    if(curloading.equals("Y"))
                    {
                       
                    }
                 }
               
                ((Vector)prodDataVec.elementAt(i)).setElementAt(curloading,10);
                //DebugLog("ProdAssign.java(SaveButton),Save Sequence 16\n");
          }
            prodInfoVec = (Vector)prodDataVec.clone();
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                //DebugLog("ProdAssign.java(SaveButton),Save Sequence 17\n");
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                //DebugLog("ProdAssign.java(SaveButton),Save Sequence 18\n");
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayProd()\n"+ ex2, BTrek.getRBString("Message"), 1);
            //DebugLog("ProdAssign.java(SaveButton),Save Sequence 19\n");
        }
        constructProdTable();
        //DebugLog("ProdAssign.java(SaveButton),Save Sequence 20\n");
    }

    private void displayProdAssign(){
        try{
            firstSeqFlag=true;
            globalStnAssignVec= new Vector();
            
            if(designCodeTxt.getText().equals(""))
            {
                prodAssignVec.clear();
            }
            else
            {
                prodAssignVec.clear();
                int selRow = prodTable.getSelectedRow();
                boolean dataExistFlag = true;
                String articleid=designCodeTxt.getText();
                String temp="";
                temp=GetID("ArticleID",designCodeTxt.getText());            
                if(temp!="")
                {
                    articleid=temp;
                } 
                psDesignSeqQuery.setString(1,articleid);                
                DesignSeqVec = BTrek.getMasterDB().preQueryToVector(psDesignSeqQuery);

                String loadbut="";
                for(int i=0; i < prodDataVec.size(); i++){
                loadbut = ((Vector)prodDataVec.elementAt(i)).elementAt(10).toString();
                }
                int seqCnt = 1;
                
                for(int i=0; i < DesignSeqVec.size(); i++)
                {
                    Integer indexValue = new Integer(seqCnt);
                    String opCodeValue = ((Vector)DesignSeqVec.elementAt(i)).elementAt(0).toString();
                    String opDescValue = ((Vector)DesignSeqVec.elementAt(i)).elementAt(1).toString();
                    String pcsRateValue = ((Vector)DesignSeqVec.elementAt(i)).elementAt(2).toString();
                    String SAMValue = ((Vector)DesignSeqVec.elementAt(i)).elementAt(3).toString();

                    Vector newRow = new Vector();
                    newRow.add(BTrek.getProductionLine());
                    newRow.add(indexValue);
                    newRow.add(opCodeValue);
                    newRow.add(opDescValue);
                    newRow.add(BTrek.getDecimalConvert().PieceRateDecimal(pcsRateValue));
                    newRow.add(BTrek.getDecimalConvert().SAMDecimal(SAMValue));
                    prodAssignVec.add(newRow);
                    seqCnt++;
                }
                String prodIDValue = "",combinesize="";
		//if under view MO, use the default PID 
                if(viewMOFlag)
                {
                    String selMO = prodTable.getValueAt(selRow, 0).toString();
                    //search for the same MO
                    for(int m=0; m < prodMOVec.size(); m++)
                    {
                        Vector curDefaultPIDRow = (Vector)prodMOVec.elementAt(m);
                        String curMO = curDefaultPIDRow.elementAt(0).toString();//0

                        if(curMO.equals(selMO)){
                           // combinesize=
                                prodIDValue = curMO+ //MO
                                curDefaultPIDRow.elementAt(1).toString() + //color
                                curDefaultPIDRow.elementAt(2).toString();  //size
                                break;
                        }
                    }
                }
                else
                {
                  //  String combinesize="";
                    if(prodTable.getValueAt(selRow, 3).toString().equals("")&&prodTable.getValueAt(selRow, 4).toString().equals(""))
                        combinesize = prodTable.getValueAt(selRow, 5).toString();
                    else{
                        combinesize= prodTable.getValueAt(selRow, 3).toString()+prodTable.getValueAt(selRow, 4).toString()+
                                prodTable.getValueAt(selRow, 5).toString()+prodTable.getValueAt(selRow, 6).toString()+prodTable.getValueAt(selRow, 11).toString();
                    }
                    
                    prodIDValue =   prodTable.getValueAt(selRow, 0).toString() + //MO
                                    prodTable.getValueAt(selRow, 1).toString() + //color
                                    combinesize;//prodTable.getValueAt(selRow, 5).toString();  //size
                }
                psStAssignQuery.setString(1, BTrek.getProductionLine());    //prodLine;
                psStAssignQuery.setString(2, prodIDValue);              //ProdId
                psunload_stAssignQuery.setString(1, BTrek.getProductionLine());    //prodLine;
                psunload_stAssignQuery.setString(2, prodIDValue); 
                String[] bufstnarry=null;//= new String[];
                int largestStCount = 0;
                boolean first_flag=false;
                boolean found_flag=false;
                //retrive the station assign information
                //parse the vector before displaying it
                for(int i=0; i < prodAssignVec.size(); i++){
                    Vector curRow = (Vector)prodAssignVec.elementAt(i);
                    //add the empty col for station assign input
                    if(designCodeTxt.getText().equals("")){
                        for(int j=6; j < prodAssignColName.size(); j++){
                            curRow.add("");
                        }
                    }
                    else
                    {
                      
                        Vector stAssignVec = new Vector();
                        psunload_stAssignQuery.setString(3, curRow.elementAt(2).toString()); //OpCode
                        psStAssignQuery.setString(3, curRow.elementAt(2).toString()); //OpCode
                        
//                         if(!BTrek.getBuf_Type().equals("UNLOAD"))
                        stAssignVec = BTrek.getDB().preQueryToVector(psStAssignQuery);
                        if(i==0 && stAssignVec.size()<=0)
                        {
                            firstSeqFlag = false;
                            startLoadButton.setEnabled(false);
                            stopLoadButton.setEnabled(false);
                        }
//                        else
//                        {
//                            firstSeqFlag=true;
//                           // startLoadButton.setEnabled(true);
//                        }
                        
                        ///here check
                        Vector bridgeStnIpVec= new Vector();
                        bridgeStnIpVec= BTrek.BridgeIPVector;
                        //bridgeStnIpVec.add("localhost");
                        
                         if(stAssignVec.size()<=0 || stAssignVec==null)
                         {
                            for(int l=0;l<bridgeStnIpVec.size();l++)
                            {
                                try
                                {
                                remoteProdAssignVec= new Vector();
                                remotProdLine="";    
                                
                                String bridgeStnIP=bridgeStnIpVec.elementAt(l).toString();
                                
                                String stnAssignStr = "select StationID,PRODLINE from ["+bridgeStnIP+"]."+BTrek.getDB().getdbname()+".dbo.STATIONASSIGN where ProdID=? AND OpCode=? ORDER BY replicate('0',len(StationID)),StationID           ";
                               
                                PreparedStatement psStnAssignStr = BTrek.getDB().getPreStat(stnAssignStr);
                                psStnAssignStr.setString(1, prodIDValue);
                                psStnAssignStr.setString(2, curRow.elementAt(2).toString());
                                remoteProdAssignVec = BTrek.getDB().preQueryToVector(psStnAssignStr);
                                
                                if(remoteProdAssignVec.size()>0 && remoteProdAssignVec!=null)
                                   remotProdLine=((Vector)remoteProdAssignVec.elementAt(0)).elementAt(1).toString();

                                for(int m=0;m<remoteProdAssignVec.size();m++)
                                {
                                  stAssignVec.add(((Vector)remoteProdAssignVec.elementAt(m)).elementAt(0));
                                }

                              
                                 if(stAssignVec.size()>0 && stAssignVec!=null)
                                 { 
                                     curRow.setElementAt(remotProdLine, 0);
                                     globalStnAssignVec.add(curRow.elementAt(2).toString());
                                     break;
                                 }
                                }
                                catch(Exception ex)
                                {
                                    ex.printStackTrace();
                                }
                                        
                                 
                            }
                         }
                         if(BTrek.SetupType_Bridge)
                         {
                             if(stAssignVec.size()<1 || stAssignVec==null)
                             { 
                                 curRow.setElementAt("", 0);
                             }
                         }
                         
                        //if(BTrek.getBuf_Type().equals("UNLOAD"))
                        if(BTrek.getBuf_Type().equals("UNLOAD") || BTrek.getBuf_Type().equals("BUFFER") || BTrek.getBuf_Type().equals("MULTI"))    //Fiza BUFFER 161221 //Fiza MULTI 030322
                        {
                            psbufstndb.setString(1, prodIDValue);
                            BufSTNTxt.setText(BTrek.getMasterDB().getString(psbufstndb,"LOADINGSTN"));
                            
                            if(!BufSTNTxt.getText().trim().isEmpty())
                              bufstnarry=BufSTNTxt.getText().trim().split(","); 
                           
                            psGetTotBufInPcs.setString(1, prodIDValue);
                            psGetCurAmtandOutAmt.setString(1, prodIDValue);
                          
                            String bufInPcsStr,curAmtStr,outAmtStr,bufBalStr;
                            
                            bufInPcsStr=curAmtStr=outAmtStr=bufBalStr="";
                            if(bufstnarry!=null)
                            {
                            for(int j=0;j<bufstnarry.length;j++)
                            {
                               int bufInPcs,curAmt,outAmt,loadinPcs,bufBal;
                               bufInPcs=curAmt=outAmt=loadinPcs=bufBal=0; 
                               
                               int stnId= Integer.parseInt(bufstnarry[j].trim());
                               psGetTotBufInPcs.setInt(2, stnId);
                               
                               psGetCurAmtandOutAmt.setInt(2, stnId);
                               
                               ResultSet rs= psGetTotBufInPcs.executeQuery(); 
                               while(rs.next())
                               {
                                  loadinPcs = rs.getInt("BUFFINPCS");
                               }
                              
                               ResultSet res= psGetCurAmtandOutAmt.executeQuery(); 
                               while(res.next())
                               {
                                  curAmt = res.getInt("CURAMT");
                                  outAmt = res.getInt("OUTAMT");
                               }
                               
                               bufInPcs=loadinPcs+curAmt;//piecesinsidebufferline+outpcsfrombuffline
                               bufBal=bufInPcs-curAmt;
                               
                                if(j==bufstnarry.length-1)
                                   bufInPcsStr+=bufInPcs;
                               else
                                   bufInPcsStr+=bufInPcs+",";
                               
                               if(j==bufstnarry.length-1)
                               {
                                  // bufInPcsStr+=bufInPcs;
                                  curAmtStr+=curAmt;
                                  outAmtStr+=outAmt;
                                  bufBalStr+=bufBal;
                               }
                               else
                               {
                                  // bufInPcsStr+=bufInPcs+",";
                                  curAmtStr+=curAmt+",";
                                  outAmtStr+=outAmt+",";
                                  bufBalStr+=bufBal+",";
                               }
                               
                               res.close();
                            }
                            }
                            inPiecesTxt.setText(bufInPcsStr);
                            outPiecesTxt.setText(outAmtStr);
                            curPiecesTxt.setText(curAmtStr);
                            bufBalTxt.setText(bufBalStr);
                        }
//                        else{
//                            Vector unload_assign = new Vector();
//                            unload_assign = BTrek.getDB().preQueryToVector(psunload_stAssignQuery);
//                            psbufstndb.setString(1, prodIDValue);
//                            BufSTNTxt.setText(BTrek.getMasterDB().getString(psbufstndb,"LOADINGSTN"));
//                            bufstnarry=BufSTNTxt.getText().trim().split(",");
//                            for(int un=0; un < unload_assign.size();un++){
//                                Vector un_curRow = (Vector)unload_assign.elementAt(un);
//                                stAssignVec.add(0,un_curRow.elementAt(0));//bufstnid
//                                stAssignVec.add(1,un_curRow.elementAt(1));
//                                stAssignVec.add(2,un_curRow.elementAt(2));
//                                if((!first_flag)&&(!BufSTNTxt.getText().equals(""))){
//                                    first_flag=true;
//                                    for(int bufstn=0; bufstn < bufstnarry.length; bufstn++){
//                                        if(bufstnarry[bufstn].equals(un_curRow.elementAt(0).toString())){
//                                            found_flag=true;
//                                            break;
//                                         }
//                                    }
//                                }
//                            }
//                        }
                        
//                        if(!BTrek.getBuf_Type().equals("UNLOAD"))
//                            stAssignVec = BTrek.getDB().preQueryToVector(psStAssignQuery);
//                        else{
//                            Vector unload_assign = new Vector();
//                            unload_assign = BTrek.getDB().preQueryToVector(psunload_stAssignQuery);
//                            psbufstndb.setString(1, prodIDValue);
//                            BufSTNTxt.setText(BTrek.getMasterDB().getString(psbufstndb,"LOADINGSTN"));
//                            bufstnarry=BufSTNTxt.getText().trim().split(",");
//                            for(int un=0; un < unload_assign.size();un++){
//                                Vector un_curRow = (Vector)unload_assign.elementAt(un);
//                                stAssignVec.add(0,un_curRow.elementAt(0));//bufstnid
//                                stAssignVec.add(1,un_curRow.elementAt(1));
//                                stAssignVec.add(2,un_curRow.elementAt(2));
//                                if((!first_flag)&&(!BufSTNTxt.getText().equals(""))){
//                                    first_flag=true;
//                                    for(int bufstn=0; bufstn < bufstnarry.length; bufstn++){
//                                        if(bufstnarry[bufstn].equals(un_curRow.elementAt(0).toString())){
//                                            found_flag=true;
//                                            break;
//                                         }
//                                    }
//                                }
//                            }
//                        }
                        for(int k=0; k < stAssignVec.size(); k++){
                            curRow.add(stAssignVec.elementAt(k));
                        }
                     //   if(!BTrek.getBuf_Type().equals("UNLOAD")){
                        //find the largest entry
                        if(largestStCount < stAssignVec.size()){
                            largestStCount = stAssignVec.size();
                        }
                        stAssignVec.clear(); //clear the vector before it is replaced

                    }
                }
               if((first_flag)&&(!found_flag)&&(bufstnarry.length>0)){
                 JOptionPane.showMessageDialog(null,BTrek.getRBString("pAbufNotFound"), BTrek.getRBString("ProdWarming"), 1);
               }
                //check if the col exceed the current column value, if so, then increase it.
                if((largestStCount+6)  > prodAssignColName.size()){
                    int sizeIncrease = (largestStCount + 6) - prodAssignColName.size();
                    int startSize = prodAssignColName.size() - 5;
                    for(int p=0; p < sizeIncrease; p++){
                        prodAssignColName.add(String.valueOf(startSize));
                        startSize++;
                    }
                }
                //increase the empty column accordingly to the size of prodAssignCol
                for(int i=0; i < prodAssignVec.size(); i++){
                    Vector curRow = (Vector)prodAssignVec.elementAt(i);
                    int startSize = curRow.size();
                    for(int j=startSize; j < prodAssignColName.size(); j++){
                        curRow.add("");
                    }
                }
            }
           
            MyTableModel curTM = new MyTableModel(prodAssignVec, prodAssignColName);
            curTM.addTableModelListener(this);
            prodAssignTable.setModel(curTM);
            setUpColorRenderer(prodAssignTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayProdAssign()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
        formatDesignSeqTable();
    }

    public void formatDesignSeqTable(){
        prodAssignTable.getTableHeader().setReorderingAllowed(false);
        prodAssignTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        prodAssignTable.setRowSelectionAllowed(true);
        Vector altPosVec = new Vector();
        Vector columVec = new Vector();
        
        
        
   
        
        for(int j=0; j < prodAssignTable.getRowCount(); j++)
        {
//         try
//         {
            String prodidValue = "",opcodeValue="";
            String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }
           
            String combinesize="";
                if(setid==""&&setsize=="")
                {
                    combinesize= articlesize;
                }
                else
                {
                    combinesize=setid+setsize+articlesize+articleid+designid;
                    //combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                }
                String opcode = prodAssignTable.getValueAt(j, 2).toString();
            String prodid=  MOTxt.getText()+color+ combinesize;//sizeTxt.getText();
//            pscheckprodid.setString(1, prodid);
//            ResultSet rs_checkprodid = pscheckprodid.executeQuery();
//            
//            while(rs_checkprodid.next())
//            {
//                prodidValue = rs_checkprodid.getString("PRODID");
//                opcodeValue = rs_checkprodid.getString("OPCODE");
//                if(prodid.equals(prodidValue)) 
//                {
//                    if(opcode.equals(opcodeValue)){
//                        altPosVec.add(new Integer(j));
//                    }
//                }
//            }
//            rs_checkprodid.close();
            //adjust the column width
            int [] widthSize = {50,50,100,160,75,75};
            
            
         
            
            
            
            
            
            for(int i=0; i < prodAssignTable.getColumnCount(); i++)
            {
                TableColumn tc = prodAssignTable.getColumnModel().getColumn(i);
                if(i < widthSize.length){
                    tc.setPreferredWidth(widthSize[i]);
                }
                else{
                    tc.setPreferredWidth(40);
                }
                if(i==0){
                    DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                    colRenderer.setBackground(Color.LIGHT_GRAY); //grey color
                    colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                    tc.setCellRenderer((TableCellRenderer)colRenderer);
                }
//                else if(i==3 || i==4){
//                    DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
//                    colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
//                    tc.setCellRenderer((TableCellRenderer)colRenderer);
//                }
                else if(i >= 6){
                    DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                    colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                  prodAssignTable.setDefaultRenderer(String.class, new Greencolorhighlight(altPosVec,columVec));
                  prodAssignTable.setDefaultRenderer(Integer.class, new Greencolorhighlight(altPosVec, SwingConstants.CENTER,columVec));
                }
            }
            
            for(int s=0;s<globalStnAssignVec.size();s++)
            {
                if(prodAssignTable.getValueAt(j,2).equals(globalStnAssignVec.elementAt(s)))
                {
                    altPosVec.add(new Integer(j));
                }
            }

            prodAssignTable.setDefaultRenderer(String.class, new GrayColorRowHighlight(altPosVec));
            prodAssignTable.setDefaultRenderer(Integer.class, new GrayColorRowHighlight(altPosVec, SwingConstants.CENTER));
        
            //  prodAssignTable.setDefaultRenderer(String.class, new MyCellRenderer());
       }
        
    }
    
     private void setUpColorRenderer(JTable table) {
        table.setDefaultRenderer(Color.class,
                new ColorRenderer(true));
    }
static Connection connect;
    static public void getConnection()
    {        
        try 
        {
            connect = DriverManager.getConnection("jdbc:sqlserver://localhost;databaseName=ONLINE_LOCALDB; user=sa; password=1234;");           
        } 
        catch (SQLException ex)
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage("Error BTrek.getConnection() : "+ex);
            final JDialog dialog = jop.createDialog(null, "Error");
            //Auto closing the message box
            new Thread(new Runnable() 
            {
                @Override
                public void run() 
                {
                    try 
                    {
                        //Closing the message box after 2 sec
			Thread.sleep(2000);
                    } 
                    catch (Exception e) 
                    {
                                
                    }
                    dialog.dispose();
                }
                //Starting the Thread
            }).start();
            //Setting the visibility of dialog box
             dialog.setVisible(true);  
        }
    }
    //added fiza 251121
    /*
    private void TraceLog(String strMsg) {
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.

        try {
            FileWriter fw = null; 
            BufferedWriter bw = null; 
            PrintWriter pw = null;
 
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");  
            LocalDateTime now = LocalDateTime.now();
            String strDate = dtf.format(now);
            
            DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");
            String strDateTime = dtf2.format(now);
                        
            // System.out.println(dtf.format(now));
            String strAppDir = System.getProperty("user.dir"); //application directory
            String strFileName = "TraceLog_" + strDate + ".txt";
            //String strDir = strAppDir + "/" + strFileName;
            String strDir = "D:\\" + strFileName;
            Path path = Paths.get(strDir);

            strMsg = strDateTime + "    " + strMsg;
            
            if (Files.notExists(path)) {
                // file is not exist
                fw = new FileWriter(strDir);
                fw.write(strMsg);
                fw.close();
            }
            else{
                fw = new FileWriter(strDir, true); 
                bw = new BufferedWriter(fw); 
                bw.write(strMsg);
                bw.close();

            }
            //System.out.println("Successfully wrote to the file.");
            } 
        catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }

    }
    */
    //end added fiza 251121
    private void LoadingCurrent(){
        try
        {
            getConnection();
            Vector stAssignRowVec = null;
            int selRow = prodTable.getSelectedRow();
            System.out.println("selRow: "+selRow);
            String PIDValue; //prodID
            String combinesize=""; //DesignSize (SetID + SetSize + ArticleSize + DesignCode + DesignID)
            if(prodTable.getValueAt(selRow,3).toString().equals("")&&prodTable.getValueAt(selRow,4).toString().equals(""))
                    combinesize= prodTable.getValueAt(selRow,5).toString();
            else
                    combinesize= prodTable.getValueAt(selRow,3).toString()+prodTable.getValueAt(selRow,4).toString()+prodTable.getValueAt(selRow,5).toString()
                                 +prodTable.getValueAt(selRow,6).toString()+prodTable.getValueAt(selRow,11).toString();
                    PIDValue = prodTable.getValueAt(selRow,0).toString() + //MO
                               prodTable.getValueAt(selRow,1).toString() + //color
                               combinesize;  //size
            
                        
            String LoadingStop=BTrek.getLoadingStop(); //check from globalSetting
            if(LoadingStop.equals("TRUE")) //if true then check on TOTAL LOAD table in MGIS database
            {
                try
                {      
                    getGlobalConnection();
                    //TraceLog("ProdAssign.java(Reached Order),PrintSelectData 1\n");
                    String prod_line=BTrek.getProductionLine();
                    //TraceLog("ProdAssign.java(Reached Order),PrintSelectData 2\n");
                    String mono=prodTable.getValueAt(selRow,0).toString();
                    String clr=prodTable.getValueAt(selRow,1).toString();
                    String size=combinesize;
                    int qtty=0; 
                    String prodid=PIDValue;
                    int total_load=0;
                    Statement st1=connect.createStatement();            
                    ResultSet rs1;  
                    Statement st2=conn.createStatement();            
                    ResultSet rs2;
                    rs2=st2.executeQuery("select QUANTITY from TOTAL_LOADED where PRODID='"+prodid+"'");
                    //TraceLog("ProdAssign.java(Reached Order),PrintSelectData 3\n");
                    while(rs2.next())
                    {
                        total_load=total_load+rs2.getInt("QUANTITY");
                        //TraceLog("ProdAssign.java(Reached Order),Total Load = " +total_load+"\n");
                    }              
                    
                    rs1=st1.executeQuery("select ORDERQTTY from ONLINE_GLOBALDB.dbo.MOQUANTITY where MONO='"+mono+"' and DESIGNCOLOR='"+clr+"' and SIZES='"+size+"';");
                    //TraceLog("ProdAssign.java(Reached Order),PrintSelectData 4\n");
                    if(rs1.next())
                    {                     
                        qtty=rs1.getInt("ORDERQTTY");
                        //TraceLog("ProdAssign.java(Reached Order),Quantity = "+qtty+"\n");
                    }
                    
                    int temp=qtty-10;
                    if(temp<0)
                    {
                        temp=0;
                    }
                    
                    rs2=st2.executeQuery("select PROD_LINE,QUANTITY from TOTAL_LOADED where PRODID='"+prodid+"'");
                    //TraceLog("ProdAssign.java(Reached Order),PrintSelectData 5\n");
                    String msg="Required Quantity : "+qtty+"\n";  
                    while(rs2.next())
                    {
                        msg=msg+"Line "+rs2.getString("PROD_LINE")+" : "+rs2.getString("QUANTITY")+"\n";
                    }
                
                    if(total_load>temp)
                    {
                        rs1=st2.executeQuery("select MIN(PROD_LINE) as PROD_LINE from TOTAL_LOADED where PRODID='"+prodid+"'");
                        String firstline="";
                        while(rs1.next())
                        {
                            firstline=rs1.getString("PROD_LINE");
                        }
                        if(!firstline.equals(prod_line))
                        {                  
                            JOptionPane.showMessageDialog(null,"Maximum Order Quantity Reached Loading Stopped for STM : "+mono+"\n"+msg,"SmartMRT",JOptionPane.INFORMATION_MESSAGE);
                            //TraceLog("ProdAssign.java(Reached Order),PrintSelectData 6\n");
                            return;
                        }
                    }
                    
                    //if(total_load>qtty) //original
                    if(total_load>=qtty) //fiza 251121
                    {
                        //st1.executeUpdate("update STATIONASSIGN set CURLOADING='N',IN_STATUS='N' where PRODID='"+prodid+"'");
                        JOptionPane.showMessageDialog(null,"Order Quantity Reached Cannot load the STM : "+mono+"\n"+msg, "Order Quantity Reached", 1);
                        //TraceLog("ProdAssign.java(Reached Order),PrintSelectData 7\n"); 
                        return;                
                    }    
                }
                catch(Exception ex)
                {
                    JOptionPane.showMessageDialog(null,"Error : "+ex, "Order Quantity Reached", 1);
                    //TraceLog("ProdAssign.java(Reached Order),PrintSelectData 8\n");
                }
            }
            
            
            
            String loading = prodTable.getValueAt(selRow,10).toString();//change
            System.out.println("loading status: "+loading+"\n PIDVALUE "+ PIDValue);
            int quantity = Integer.parseInt(prodTable.getValueAt(selRow,9).toString());
          
//            Vector assignRow = (Vector)prodAssignVec.elementAt(0);
//            psStAssignQuery.setString(1, BTrek.getProductionLine());    //prodLine;
//            psStAssignQuery.setString(2, PIDValue);
//            psStAssignQuery.setString(3, assignRow.elementAt(1).toString()); //OpCode
//            stAssignRowVec = BTrek.getDB().preQueryToVector(psStAssignQuery);
//            System.out.println ("stAssignRowVec: " +stAssignRowVec);
            
//            String selectedStn="";
//            for(int k=0; k<stAssignRowVec.size(); k++){
//                selectedStn = stAssignRowVec.elementAt(k).toString();
//            }
//            
//            System.out.println ("Selected Station: "+selectedStn);
            psselstnassign.setString(1, PIDValue); //select * from stationassign where prodid = ? and prodline = ?
            psselstnassign.setString(2, BTrek.getProductionLine());
            //JOptionPane.showMessageDialog(null,"1", BTrek.getRBString("Message"), 1);
            
            Vector emptystn = BTrek.getDB().preQueryToVector(psselstnassign);
            
            if (emptystn.isEmpty())
            {
                 System.out.println("stAssignRowVec EMPTY");  
                 JOptionPane.showMessageDialog(null, BTrek.getRBString("PlsAssignStn"), BTrek.getRBString("Message"), 1);   
            }
            else
            { 
          //  System.out.println("stAssignRowVec: "+stAssignRowVec);
            
                if (quantity == 0)
                { 
                JOptionPane.showMessageDialog(null, BTrek.getRBString("PlsAddQty"), BTrek.getRBString("Message"), 1);
                    
                String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }              
                
             BTrek.getQtyLotAssign().directLoad(MOTxt.getText(),articleid, 
            color, articlesize,qtyTxt.getText(),setid,setsize,designid);
            
            
            
            //BTrek.getQtyLotAssign().directLoad(MOTxt.getText(),designCodeTxt.getText(), 
            //colorTxt.getText(), sizeTxt.getText(),qtyTxt.getText(),setIDTxt.getText(),setsizeTxt.getText(),dsnTxt.getText());
            }
                else 
                {
                    if (loading.equals("N"))
                    {
                        //Confirmation to Start Loading
                        String confirmStartTxt = BTrek.getRBString("PAStartCfmMsg")+" \n"+BTrek.getRBString("PADesignName") +"("+PIDValue+")";
                        String confirmStartTitle = BTrek.getRBString("PAStartCfmTitle");
                        int optionType = JOptionPane.YES_NO_OPTION;
                        int msgType = JOptionPane.WARNING_MESSAGE;
                        int selectedValue = JOptionPane.showConfirmDialog(null,
                                        confirmStartTxt,
                                        confirmStartTitle,
                                        optionType,
                                        msgType);

                        if(selectedValue != 0)
                        {
                            return;
                        }
                   
                    psFirstSeqStr.setString(1, PIDValue); //select min(seqno) in stationassign (loading sequence) with selected prodid
                    //JOptionPane.showMessageDialog(null,"2", BTrek.getRBString("Message"), 1);
                    Vector getFirstSeq = BTrek.getDB().preQueryToVector(psFirstSeqStr);
                    int firstSeq = Integer.parseInt(getFirstSeq.elementAt(0).toString());  
                  
                 
//            Vector assignRow = (Vector)prodAssignVec.elementAt(0);
//            psStAssignQuery.setString(1, BTrek.getProductionLine());    //prodLine;
//            psStAssignQuery.setString(2, PIDValue);
//            psStAssignQuery.setString(3, assignRow.elementAt(1).toString()); //OpCode
//            stAssignRowVec = BTrek.getDB().preQueryToVector(psStAssignQuery);
//            System.out.println ("stAssignRowVec: " +stAssignRowVec);
                 
                 
                    String prodAssign = "SELECT STATIONID,opcode FROM STATIONASSIGN WHERE PRODID=? and SEQNO=?";
                    String station = "select * from STATIONASSIGN where PRODID in(select CURDESIGNCODE from STATION where STATIONID=?) and CURLOADING='Y' and STATIONID=?";  
                    // String station = "SELECT CURDESIGNCODE FROM STATION WHERE STATIONID=?";   
                    //JOptionPane.showMessageDialog(null,"3", BTrek.getRBString("Message"), 1);
                    PreparedStatement psStation=BTrek.getDB().getPreStat(station);
                    //JOptionPane.showMessageDialog(null,"4", BTrek.getRBString("Message"), 1);
                    PreparedStatement psProdAssign=BTrek.getDB().getPreStat(prodAssign);
                  
                    psProdAssign.setString(1, PIDValue);
                    psProdAssign.setInt(2, firstSeq);
                    //JOptionPane.showMessageDialog(null,"4", BTrek.getRBString("Message"), 1);
                    stAssignVec = BTrek.getDB().preQueryToVector(psProdAssign);
                  
                    for(int k=0; k < stAssignVec.size(); k++)
                    {
                        String stnId=((Vector)stAssignVec.elementAt(k)).elementAt(0).toString();
                        String opCode=((Vector)stAssignVec.elementAt(k)).elementAt(1).toString();
                      
                      psStation.setString(1,stnId);
                     // psStation.setInt(2, firstSeq);
                      psStation.setString(2, stnId);
                      //JOptionPane.showMessageDialog(null,"5", BTrek.getRBString("Message"), 1);
                      Vector getStation = BTrek.getDB().preQueryToVector(psStation);  
                     // String curDesignCode=getStation.elementAt(0).toString();

                      if(getStation.size()<=0)
                      //if(curDesignCode.toString().isEmpty())
                      {
                        
                        psUpdSTAssignStatusop.setString(1,opCode);
                        psUpdSTAssignStatusop.setString(2, PIDValue);
                        psUpdSTAssignStatusop.setString(3, BTrek.getProductionLine());
                        psUpdSTAssignStatusop.setString(4, stnId);
                        //JOptionPane.showMessageDialog(null,"6", BTrek.getRBString("Message"), 1);
                        try
                        {
                        BTrek.getDB().preQueryToUpdateDB(psUpdSTAssignStatusop);  
                        }
                        catch(Exception ex)
                        {
                            JOptionPane.showMessageDialog(null,"Update Station"+"\n"+ex, BTrek.getRBString("Message"), 1);
                        }
                        
                        BTrek.gettcpclient().sendData("LStation="+stAssignVec.elementAt(k).toString());
                        System.out.println("LStation= "+stAssignVec.elementAt(k).toString());
                      }    
                  }
                  
                   //old for seq 1
//                 String station = "select * from STATIONASSIGN where PRODID in(select CURDESIGNCODE from STATION where STATIONID=?) and CURLOADING='Y' and SEQNO=1 and STATIONID=?";  
//                 // String station = "SELECT CURDESIGNCODE FROM STATION WHERE STATIONID=?";   
//                  PreparedStatement psStation=BTrek.getDB().getPreStat(station);
//                 
//                  for(int k=0; k < stAssignVec.size(); k++)
//                  {
//                          psStation.setString(1, stAssignVec.elementAt(k).toString());
//                          psStation.setString(2, stAssignVec.elementAt(k).toString());
//                          
//                          Vector getStation = BTrek.getDB().preQueryToVector(psStation);  
//                         // String curDesignCode=getStation.elementAt(0).toString();
//
//                          if(getStation.size()<=0)
//                          //if(curDesignCode.toString().isEmpty())
//                          {
//                            psUpdSTAssignStatusop.setString(1,assignRow.elementAt(1).toString());
//                            psUpdSTAssignStatusop.setString(2, PIDValue);
//                            psUpdSTAssignStatusop.setString(3, BTrek.getProductionLine());
//                            psUpdSTAssignStatusop.setString(4, stAssignVec.elementAt(k).toString());
//                            BTrek.getDB().preQueryToUpdateDB(psUpdSTAssignStatusop);    
//                          }    
//                  }
                  //old for seq 1
                 //update stationassign
                 psUpdStartStnLoadStatusStnAss.setString(1, BTrek.getProductionLine());
                 psUpdStartStnLoadStatusStnAss.setString(2, PIDValue);
                 psUpdStartStnLoadStatusStnAss.setString(3, prodTable.getValueAt(selRow,6).toString());
                 //JOptionPane.showMessageDialog(null,"7", BTrek.getRBString("Message"), 1);
                 try                     
                 {
                 BTrek.getDB().preQueryToUpdateDB(psUpdStartStnLoadStatusStnAss);
                 }
                        catch(Exception ex)
                        {
                            JOptionPane.showMessageDialog(null,"Update Station"+"\n"+ex, BTrek.getRBString("Message"), 1);
                        }
                //checking bridge station
                
                 ///start loading this design for connected lines
                 Vector bridgeStnIpVec= new Vector();
                 bridgeStnIpVec= BTrek.BridgeIPVector;

                 for(int l=0;l<bridgeStnIpVec.size();l++)
                 {
                   String bridgeStnIP=bridgeStnIpVec.elementAt(l).toString();
                   String updateCurLoading = "update ["+bridgeStnIP+"]."+BTrek.getDB().getdbname()+".dbo.STATIONASSIGN set CURLOADING='Y' where PRODID=?";
                   PreparedStatement psUpdateCurloading=BTrek.getDB().getPreStat(updateCurLoading);
                   psUpdateCurloading.setString(1, PIDValue);
                   //JOptionPane.showMessageDialog(null,"8", BTrek.getRBString("Message"), 1);
                   try
                   {
                   BTrek.getDB().preQueryToUpdateDB(psUpdateCurloading);
                   }
                        catch(Exception ex)
                        {
                            JOptionPane.showMessageDialog(null,"Update Current Loading"+"\n"+ex, BTrek.getRBString("Message"), 1);
                        }
                 }
                 ///
              }
                else if(loading.equals("Loading...") || loading.equals("Unloading...")){
                String confirmStopTxt = "Loading Stop: \nDesign Name("+PIDValue+")\n Are you OK?";
                String confirmStopTitle = BTrek.getRBString("PAStopCfmTitle");
                int optionType = JOptionPane.YES_NO_OPTION;
                int msgType = JOptionPane.WARNING_MESSAGE;

                int selectedValue = JOptionPane.showConfirmDialog(null,
                                    confirmStopTxt,
                                    confirmStopTitle,
                                    optionType,
                                    msgType);
                if(selectedValue != 0){
                    return;
                }
                psUpdStopStnLoadStatusStnAss.setString(1,BTrek.getProductionLine());
                psUpdStopStnLoadStatusStnAss.setString(2,PIDValue);
                //JOptionPane.showMessageDialog(null,"9", BTrek.getRBString("Message"), 1);
                try                    
                {
                BTrek.getDB().preQueryToUpdateDB(psUpdStopStnLoadStatusStnAss);
                }
                        catch(Exception ex)
                        {
                            JOptionPane.showMessageDialog(null,"Update Stop Station Loading"+"\n"+ex, BTrek.getRBString("Message"), 1);
                        }
            }
            displayProd();
        } 
        }
        }catch (Exception ex){ 
                JOptionPane.showMessageDialog(null,BTrek.getRBString("CurtLoad")+"\n"+ex, BTrek.getRBString("Message")+" Line : "+ex.getStackTrace()[0].getLineNumber(), 1);
        }
    }
    
    private void StopLoadingCurrent()
    {
        try
        {
            InetAddress ip = InetAddress.getLocalHost();
            System.out.println(ip.getHostAddress()) ;
            Vector stAssignRowVec = null;

            int selRow = prodTable.getSelectedRow();

            String PIDValue;
            String combinesize="";
            if(prodTable.getValueAt(selRow,3).toString().equals("")&&prodTable.getValueAt(selRow,4).toString().equals(""))
                    combinesize= prodTable.getValueAt(selRow,5).toString();
            else
                   combinesize= prodTable.getValueAt(selRow,3).toString()+prodTable.getValueAt(selRow,4).toString()+prodTable.getValueAt(selRow,5).toString()
                           
                           +prodTable.getValueAt(selRow,6).toString()+prodTable.getValueAt(selRow,11).toString();
            PIDValue = prodTable.getValueAt(selRow,0).toString() + //MO
                       prodTable.getValueAt(selRow,1).toString() + //color
                       combinesize;//prodTable.getValueAt(selRow,5).toString();  //size

            String loading = prodTable.getValueAt(selRow,10).toString();

            int quantity = Integer.parseInt(prodTable.getValueAt(selRow,9).toString());
            
            if(loading.equals("Loading...") || loading.equals("Unloading..."))
            {
                String confirmStopTxt= BTrek.getRBString("PAStopCfmMsg")+" \n"+BTrek.getRBString("PADesignName")+"("+PIDValue+")";
                String confirmStopTitle = BTrek.getRBString("PAStopCfmTitle");
                int optionType = JOptionPane.YES_NO_OPTION;
                int msgType = JOptionPane.WARNING_MESSAGE;
                int selectedValue = JOptionPane.showConfirmDialog(null,
                                    confirmStopTxt,
                                    confirmStopTitle,
                                    optionType,
                                    msgType);
                if(selectedValue != 0){
                    // return if selected not to add
                    return;
                }
                
            //new pk
            String getLodingStnByProdID = "select stationid from station where CURDESIGNCODE=?";
            PreparedStatement PSGetLodingStnByProdID=BTrek.getDB().getPreStat(getLodingStnByProdID);
            PSGetLodingStnByProdID.setString(1, PIDValue);
            Vector LoadingStnVec= BTrek.getDB().preQueryToVector(PSGetLodingStnByProdID);
           
            for(int i=0;i<LoadingStnVec.size();i++) 
            {
               BTrek.gettcpclient().sendData("NStation="+LoadingStnVec.elementAt(i).toString());
               System.out.println("NStation= "+LoadingStnVec.elementAt(i).toString());
            }
            //new pk 
            
            psUpdateStation.setString(1, PIDValue);
            BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                
            psUpdStopStnLoadStatusStnAss.setString(1,BTrek.getProductionLine());
            psUpdStopStnLoadStatusStnAss.setString(2,PIDValue);
            BTrek.getDB().preQueryToUpdateDB(psUpdStopStnLoadStatusStnAss);
//            //seema
//            String updateCurDesignCode = "update station set CURDESIGNCODE='',LOADSTATION='N' where CURDESIGNCODE=?";
//            PreparedStatement psUpdateCurDesignCode=BTrek.getDB().getPreStat(updateCurDesignCode);
//            psUpdateCurDesignCode.setString(1, PIDValue);
//            BTrek.getDB().preQueryToUpdateDB(psUpdateCurDesignCode);
//            //seema
            
            //bbg(stop loading design of another connected lines)
            Vector bridgeStnIpVec= new Vector();
            bridgeStnIpVec= BTrek.BridgeIPVector;
            for(int l=0;l<bridgeStnIpVec.size();l++)
            {
                String bridgeStnIP=bridgeStnIpVec.elementAt(l).toString();
                String UpdateRemoteStation = "Update ["+bridgeStnIP+"].ONLINE_LOCALDB.dbo.station set ISASSIGNED='N',CURDESIGNCODE='',LOADSTATION='N',CUROPCODE='' where \n" +
                                             "CURDESIGNCODE=?";
               
                String UpdateRemoteProdAssign="UPDATE ["+bridgeStnIP+"].ONLINE_LOCALDB.dbo.StationAssign SET CurLoading='N' WHERE PRODID=?";
               
                PreparedStatement psUpdateRemoteStation=BTrek.getDB().getPreStat(UpdateRemoteStation);
                psUpdateRemoteStation.setString(1, PIDValue);
                BTrek.getDB().preQueryToUpdateDB(psUpdateRemoteStation);
                
                PreparedStatement psUpdateRemoteProdAssign=BTrek.getDB().getPreStat(UpdateRemoteProdAssign);
                psUpdateRemoteProdAssign.setString(1, PIDValue);
                BTrek.getDB().preQueryToUpdateDB(psUpdateRemoteProdAssign);
            
            }
            //bbg
            displayProd();
            formatDesignSeqTable();
            
            }
            else
            { 
                JOptionPane.showMessageDialog(null, BTrek.getRBString("ErrStopDesign"), BTrek.getRBString("Message"), 1);
            }
        }
        catch (Exception ex)
        {
                JOptionPane.showMessageDialog(null, BTrek.getRBString("CurtLoad ")+"\n"+ex, BTrek.getRBString("Message")+" Line : "+ex.getStackTrace()[0].getLineNumber(), 1);
        } 
    }    
    
    
    
    static Connection conn;
    static public void getGlobalConnection()
    {        
        String RemoteIPAddress=BTrek.getRemoteIP();        
        String RemoteUsername=BTrek.getRemoteUsername();
        String RemotePassword=BTrek.getRemotePassword();
        try 
        {
            conn = DriverManager.getConnection("jdbc:sqlserver://"+RemoteIPAddress+";databaseName=MRT; user="+RemoteUsername+"; password="+RemotePassword+";");   
        } 
        catch (SQLException ex)
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage("Error BTrek.getConnection() : "+ex);
            final JDialog dialog = jop.createDialog(null, "Error");
            //Auto closing the message box
            new Thread(new Runnable() 
            {
                @Override
                public void run() 
                {
                    try 
                    {
                        //Closing the message box after 2 sec
			Thread.sleep(2000);
                    } 
                    catch (Exception e) 
                    {
                                
                    }
                    dialog.dispose();
                }
                //Starting the Thread
            }).start();
            //Setting the visibility of dialog box
             dialog.setVisible(true);  
        }
    }
    
     public void Refreshgrid(String PIDValue,int quantity)
    {        
        try
        {
            InetAddress ip = InetAddress.getLocalHost();
            System.out.println(ip.getHostAddress()) ;
            Vector stAssignRowVec = null;                
            //new pk
            String getLodingStnByProdID = "select stationid from station where CURDESIGNCODE=?";
            PreparedStatement PSGetLodingStnByProdID=BTrek.getDB().getPreStat(getLodingStnByProdID);
            PSGetLodingStnByProdID.setString(1, PIDValue);
            Vector LoadingStnVec= BTrek.getDB().preQueryToVector(PSGetLodingStnByProdID);
           
            for(int i=0;i<LoadingStnVec.size();i++) 
            {
               BTrek.gettcpclient().sendData("NStation="+LoadingStnVec.elementAt(i).toString());
               System.out.println("NStation= "+LoadingStnVec.elementAt(i).toString());
            }
            //new pk 
            
            psUpdateStation.setString(1, PIDValue);
            BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                
            psUpdStopStnLoadStatusStnAss.setString(1,BTrek.getProductionLine());
            psUpdStopStnLoadStatusStnAss.setString(2,PIDValue);
            BTrek.getDB().preQueryToUpdateDB(psUpdStopStnLoadStatusStnAss);
//            //seema
//            String updateCurDesignCode = "update station set CURDESIGNCODE='',LOADSTATION='N' where CURDESIGNCODE=?";
//            PreparedStatement psUpdateCurDesignCode=BTrek.getDB().getPreStat(updateCurDesignCode);
//            psUpdateCurDesignCode.setString(1, PIDValue);
//            BTrek.getDB().preQueryToUpdateDB(psUpdateCurDesignCode);
//            //seema
            
            //bbg(stop loading design of another connected lines)
            Vector bridgeStnIpVec= new Vector();
            bridgeStnIpVec= BTrek.BridgeIPVector;
            for(int l=0;l<bridgeStnIpVec.size();l++)
            {
                String bridgeStnIP=bridgeStnIpVec.elementAt(l).toString();
                String UpdateRemoteStation = "Update ["+bridgeStnIP+"].ONLINE_LOCALDB.dbo.station set ISASSIGNED='N',CURDESIGNCODE='',LOADSTATION='N',CUROPCODE='' where \n" +
                                             "CURDESIGNCODE=?";
               
                String UpdateRemoteProdAssign="UPDATE ["+bridgeStnIP+"].ONLINE_LOCALDB.dbo.StationAssign SET CurLoading='N' WHERE PRODID=?";
               
                PreparedStatement psUpdateRemoteStation=BTrek.getDB().getPreStat(UpdateRemoteStation);
                psUpdateRemoteStation.setString(1, PIDValue);
                BTrek.getDB().preQueryToUpdateDB(psUpdateRemoteStation);
                
                PreparedStatement psUpdateRemoteProdAssign=BTrek.getDB().getPreStat(UpdateRemoteProdAssign);
                psUpdateRemoteProdAssign.setString(1, PIDValue);
                BTrek.getDB().preQueryToUpdateDB(psUpdateRemoteProdAssign);
            
            }            
            //bbg
            displayProd();
            formatDesignSeqTable();
        }
        catch (Exception ex)
        {
                JOptionPane.showMessageDialog(null, BTrek.getRBString("CurtLoad ")+"\n"+ex, BTrek.getRBString("Message")+" Line : "+ex.getStackTrace()[0].getLineNumber(), 1);
        }
    }
            
    private void formatDesignSeqForAssigning()
    {
        if(!viewSingleFlag)
        {
           int selIndex = prodTable.getSelectedRow();
           prodTable.setRowSelectionInterval(selIndex,selIndex);
        }
        combineAssignIndex = prodTable.getSelectedRows();
        
        if(combineAssignIndex.length <= 0)
        {
            JOptionPane.showMessageDialog(null,BTrek.getRBString("PAErrSelProdAssign"), BTrek.getRBString("Message"), 1);
            return;
        }
        
        prodTable.setEnabled(false);
        setFormEditable(true);
        setViewButtonEnabled(false);
        combineAssignFlag = false;

     //   ((MyTableModel)prodAssignTable.getModel()).setStartEditColumn(5);
        Vector altPosVec = new Vector();
        Vector columVec = new Vector();
        
        globalFlag=false;
        for(int j=0; j < prodAssignTable.getRowCount(); j++)
        {

            globalFlag=false;
            String prodidValue = "",opcodeValue="";
            String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }
           
            String combinesize="";
                if(setid==""&&setsize=="")
                {
                    combinesize= articlesize;
                }
                else
                {
                    combinesize=setid+setsize+articlesize+articleid+designid;
                    //combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                }
// String combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()
            String opcode = prodAssignTable.getValueAt(j, 2).toString();
            String prodid=  MOTxt.getText()+color+ combinesize;//sizeTxt.getText();

            TableColumnModel tcm = prodAssignTable.getColumnModel();
            globalFlag=false;
            
            for(int s=0;s<globalStnAssignVec.size();s++)
            {
                if(prodAssignTable.getValueAt(j,2).equals(globalStnAssignVec.elementAt(s)))
                {
                   // altPosVec.add(new Integer(j));
                    globalFlag=true;
                    break;
                }
            }
            
            
           
            for(int i=6; i < prodAssignTable.getColumnCount(); i++)
            {
//                for(int s=0;s<globalStnAssignVec.size();s++)
//                {
//                    if(!(prodAssignTable.getValueAt(j,1).equals(globalStnAssignVec.elementAt(s))))
//                    {
                if(!globalFlag)
                ((MyTableModel)prodAssignTable.getModel()).setCellEditable(j, i, true);
//                    }
//                }
                
                TableColumn tc = tcm.getColumn(i);
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                colRenderer.setBackground(Color.LIGHT_GRAY);


                prodAssignTable.setDefaultRenderer(String.class, new GreenWriteColorhighlight(altPosVec,columVec));
                prodAssignTable.setDefaultRenderer(Integer.class, new GreenWriteColorhighlight(altPosVec, SwingConstants.CENTER,columVec));
            }//end i for loop

          // }
         //   }
            
            
            for(int s=0;s<globalStnAssignVec.size();s++)
            {
                if(prodAssignTable.getValueAt(j,2).equals(globalStnAssignVec.elementAt(s)))
                {
                    altPosVec.add(new Integer(j));
                }
            }

            prodAssignTable.setDefaultRenderer(String.class, new GrayColorRowHighlight(altPosVec));
            prodAssignTable.setDefaultRenderer(Integer.class, new GrayColorRowHighlight(altPosVec, SwingConstants.CENTER));

        }//end j for loop
        combineAssignButton.setEnabled(false);
        copyAssignButton.setEnabled(false);
        if(viewSingleIconButton.isSelected())
        {
            pasteAssignButton.setEnabled(true);
        }
        this.updateUI();
        
        
        
        
        
        
        
        
        
//        if(!viewSingleFlag)
//        {
//           int selIndex = prodTable.getSelectedRow();
//           prodTable.setRowSelectionInterval(selIndex,selIndex);
//        }
//        combineAssignIndex = prodTable.getSelectedRows();
//        
//        if(combineAssignIndex.length <= 0)
//        {
//            JOptionPane.showMessageDialog(null,BTrek.getRBString("PAErrSelProdAssign"), BTrek.getRBString("Message"), 1);
//            return;
//        }
//        
//        prodTable.setEnabled(false);
//        setFormEditable(true);
//        setViewButtonEnabled(false);
//        combineAssignFlag = false;
//
//        ((MyTableModel)prodAssignTable.getModel()).setStartEditColumn(5);
//        Vector altPosVec = new Vector();
//        Vector columVec = new Vector();
//        
//        for(int j=0; j < prodAssignTable.getRowCount(); j++)
//        {
//
//            
//            String prodidValue = "",opcodeValue="";
//
//            String opcode = prodAssignTable.getValueAt(j, 1).toString();
//            TableColumnModel tcm = prodAssignTable.getColumnModel();
//
//            for(int i=5; i < prodAssignTable.getColumnCount(); i++)
//            {
//                TableColumn tc = tcm.getColumn(i);
//                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
//                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
//                colRenderer.setBackground(Color.LIGHT_GRAY);
//
//
//                prodAssignTable.setDefaultRenderer(String.class, new GreenWriteColorhighlight(altPosVec,columVec));
//                prodAssignTable.setDefaultRenderer(Integer.class, new GreenWriteColorhighlight(altPosVec, SwingConstants.CENTER,columVec));
//            }//end i for loop
//
//
//            for(int s=0;s<globalStnAssignVec.size();s++)
//            {
//                if(prodAssignTable.getValueAt(j,1).equals(globalStnAssignVec.elementAt(s)))
//                {
//                    altPosVec.add(new Integer(j));
//                }
//            }
//
//            prodAssignTable.setDefaultRenderer(String.class, new ProdAssigncolcolor(altPosVec));
//            prodAssignTable.setDefaultRenderer(Integer.class, new ProdAssigncolcolor(altPosVec, SwingConstants.CENTER));
//
//        }//end j for loop
//        combineAssignButton.setEnabled(false);
//        copyAssignButton.setEnabled(false);
//        if(viewSingleIconButton.isSelected())
//        {
//            pasteAssignButton.setEnabled(true);
//        }
//        this.updateUI();
    }

    private void setProdAssignInfo(int selRow)
    {
        globalStnAssignVec=new Vector();
        if(selRow < 0)
        {
            //clear the info.
            MOTxt.setText("");
            designCodeTxt.setText("");
            designDescTxt.setText("");
            colorTxt.setText("");
            RGBL.setBackground(UIManager.getColor(("Button.background")));
            sizeTxt.setText("");
            orderQtyTxt.setText("");
            shipDestTxt.setText("");
            shipDateDC.clearSelection();
            estimateDateDC.clearSelection();
            loadStnTxt.setText("");
            qtyTxt.setText("");
            inPiecesTxt.setText("");
            outPiecesTxt.setText("");
            curPiecesTxt.setText("");
            bufBalTxt.setText("");
            loadingTxt.setText("");
            BufSTNTxt.setText("");
             
            setIDTxt.setText("");
            setsizeTxt.setText("");
            dsnTxt.setText("");
            //loadStnTxt.setText("");
        }
        else
        {
            
            //set the info.
            MOTxt.setText((String)prodTable.getValueAt(selRow,0));
            designCodeTxt.setText((String)prodTable.getValueAt(selRow,6));
            designDescTxt.setText((String)prodTable.getValueAt(selRow,7));
            colorTxt.setText((String)prodTable.getValueAt(selRow,1));
            RGBL.setBackground((Color)prodTable.getValueAt(selRow,2));
            sizeTxt.setText((String)prodTable.getValueAt(selRow,5));
            orderQtyTxt.setValue(prodTable.getValueAt(selRow,8));
            loadStnTxt.setValue(prodTable.getValueAt(selRow,13));
            qtyTxt.setValue(prodTable.getValueAt(selRow,9));
            loadingTxt.setText((String)prodTable.getValueAt(selRow,10));
            setIDTxt.setText((String)prodTable.getValueAt(selRow,3));
            setsizeTxt.setText((String)prodTable.getValueAt(selRow,4));
            dsnTxt.setText((String)prodTable.getValueAt(selRow,11));
            try 
            {
            String color="";
            String setid="";
            String setsize="";
            String articlesize="";
            String articleid="";
            String designid="";
            for(int i=0; i < prodTable.getRowCount(); i++)
            {
                color=colorTxt.getText();
                setid=setIDTxt.getText();
                setsize=setsizeTxt.getText();
                articlesize=sizeTxt.getText();
                articleid=designCodeTxt.getText();
                designid=dsnTxt.getText();
                Connection conn = null;
                conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
                //Connecting to Remote Server Database
                Statement stmt = conn.createStatement();
                ResultSet rs =stmt.executeQuery("SELECT COLORDESC FROM COLOR_DB WHERE COLOR='"+color+"' ");
                while (rs.next())
                {
                    colorTxt.setText(rs.getString("COLORDESC"));                    
                }
                rs =stmt.executeQuery("SELECT DESCRIPTION FROM SetDB WHERE SETID='"+setid+"' ");
                while (rs.next())
                {
                    setIDTxt.setText(rs.getString("DESCRIPTION"));
                }
                rs =stmt.executeQuery("SELECT DESCRIPTION FROM SETSIZEDB WHERE SETSIZE='"+setsize+"' ");
                while (rs.next())
                {
                    setsizeTxt.setText(rs.getString("DESCRIPTION"));
                }
                rs =stmt.executeQuery("SELECT SIZEDESC FROM SIZE_DB WHERE SIZES='"+articlesize+"' ");
                while (rs.next())
                {
                    sizeTxt.setText(rs.getString("SIZEDESC"));
                }
                rs =stmt.executeQuery("SELECT DESIGNNAME FROM DESIGN WHERE DESIGNCODE='"+articleid+"' ");
                while (rs.next())
                {
                    designCodeTxt.setText(rs.getString("DESIGNNAME"));
                }
                rs =stmt.executeQuery("SELECT DESCRIPTION FROM DSNnameDB WHERE DSNnameID='"+designid+"' ");
                while (rs.next())
                {
                    dsnTxt.setText(rs.getString("DESCRIPTION"));
                }                
            }
        } 
        catch (SQLException ex) 
        {
            JOptionPane.showMessageDialog(null,"NewProd: designdesc()\n"+ ex, BTrek.getRBString("Message"), 1);
        }
            displayProdAssign();
        }               
    }
    
    private void setLoadAssignInfo()
    {
      String checkloadstn = "";
      String designcode = "";
      String loadingstn = "",loadingstnmsg="";
      int firstSeq=0;
      try{
            if(MOTxt.getText().equals(""))
            {
                prodAssignVec.clear();
                loadStnTxt.setText("");
            }
            else
            {
                int selRow = prodTable.getSelectedRow();
               // String combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText();
                String combinesize="";
                if(prodTable.getValueAt(selRow, 3).toString().equals("")&&prodTable.getValueAt(selRow, 4).toString().equals(""))
                    combinesize = prodTable.getValueAt(selRow, 5).toString();
                else{
                    combinesize= prodTable.getValueAt(selRow, 3).toString()+prodTable.getValueAt(selRow, 4).toString()+
                                 prodTable.getValueAt(selRow, 5).toString()+prodTable.getValueAt(selRow, 6).toString()+prodTable.getValueAt(selRow, 11).toString();
                }
                String prodIDValue = prodTable.getValueAt(selRow, 0).toString() + //MO
                                     prodTable.getValueAt(selRow, 1).toString() + //color
                                     combinesize;  //size
                
                designcode = prodTable.getValueAt(selRow, 6).toString();
                loadingstnmsg = prodTable.getValueAt(selRow, 10).toString();
                loadingstn = prodTable.getValueAt(selRow, 13).toString();
                System.out.println("loadingstn production Assign " + loadingstn +","+loadingstnmsg);
                
                psStAssignQuery.setString(1, BTrek.getProductionLine());    //prodLine;
                psStAssignQuery.setString(2, prodIDValue);              //ProdId
                Vector curRow = (Vector)prodAssignVec.elementAt(0);
                //add the empty col for station assign input
                
                String firstSeqOpCode = "select opcode from STATIONASSIGN where PRODID=? and SEQNO in(select MIN(SEQNO) from STATIONASSIGN where ProdID=? AND STATIONID NOT IN ("+BTrek.Loop_buffstns+","+BTrek.bridgeStr+"))";
                PreparedStatement psFirstSeqOpCode=BTrek.getDB().getPreStat(firstSeqOpCode);
                psFirstSeqOpCode.setString(1, prodIDValue);
                psFirstSeqOpCode.setString(2, prodIDValue);
                Vector getFirstSeqOpCode = BTrek.getDB().preQueryToVector(psFirstSeqOpCode);
                String firstSeqOpCod="";
                if(getFirstSeqOpCode.size()>0 && getFirstSeqOpCode.elementAt(0)!=null)
                    firstSeqOpCode = getFirstSeqOpCode.elementAt(0).toString();
                
                psFirstSeqStr.setString(1, prodIDValue);
                Vector getFirstSeq = BTrek.getDB().preQueryToVector(psFirstSeqStr);

                if(getFirstSeq.size()>0 && getFirstSeq.elementAt(0)!=null)
                   firstSeq = Integer.parseInt(getFirstSeq.elementAt(0).toString());
                
                if(designCodeTxt.getText().equals(""))
                {
                    for(int j=6; j < prodAssignColName.size(); j++){
                        curRow.add("");
                    }
                } 
                else
                {
                    psStAssignQuery.setString(3, firstSeqOpCode); //OpCode
                    stAssignVec = BTrek.getDB().preQueryToVector(psStAssignQuery);
                    String Op_code = curRow.elementAt(2).toString();
                    StringBuffer buf = new StringBuffer();
                    String loadStn1;

                    if (stAssignVec.size() == 0)
                    {
                        loadStnTxt.setValue("0. ");                       
                    } 
                    else
                    {
                        for(int k=0; k < stAssignVec.size(); k++)
                        {
                            buf.append(stAssignVec.elementAt(k)).append(", ");
                            int curloading = 0;
                            pscheckcurloading.setString(1,BTrek.getProductionLine()); 
                            pscheckcurloading.setString(2,stAssignVec.elementAt(k).toString()); 
                           // pscheckcurloading.setInt(3,firstSeq);
                            ResultSet rs_cur = pscheckcurloading.executeQuery();
                            
                            while(rs_cur.next())
                            {
                                curloading =  Integer.parseInt(rs_cur.getString("CURLOADING"));
                            }
                            
                            pscheckseqNo1.setString(1, stAssignVec.elementAt(k).toString());
                            ResultSet rs = pscheckseqNo1.executeQuery();
                            
                            while(rs.next())
                            {
                                checkloadstn = rs.getString("TOTALSTATION");
                            }
                            int totalstn = Integer.parseInt(checkloadstn);
                            if((!(BTrek.getBuf_Type().equals("UNLOAD")) && firstSeq==1) || BTrek.getBuf_Type().equals("UNLOAD"))
                            {
                               if(totalstn<=1)
                               {
                                   
                                   System.out.println ("STATION ASSIGN VEC: "+stAssignVec);
                                   psUpdateStYForLoadStn.setString(1, stAssignVec.elementAt(k).toString()); //stationID
                                   psUpdateStYForLoadStn.setString(2, BTrek.getProductionLine());
                                   BTrek.getDB().preQueryToUpdateDB(psUpdateStYForLoadStn);
                                   System.out.println ("LOAD STATION VEC: "+loadStnVec);
                                  
                                    
                                  //new
                                   if(BTrek.getBuf_Type().equals("UNLOAD") && loadingstnmsg.equals("Unloading...") && stnassingFlag) 
                                   {
                                       
                                        String prodAssign = "SELECT STATIONID FROM STATIONASSIGN WHERE PRODID=? and SEQNO=?";
                                        String station = "select * from STATIONASSIGN where PRODID in(select CURDESIGNCODE from STATION where STATIONID=?) and CURLOADING='Y' and STATIONID=?";
                                        String updateStation = "Update station set CURDESIGNCODE=?,LOADSTATION=? where STATIONID=?";
                                        String updateCurDesignCode = "update station set CURDESIGNCODE='',LOADSTATION='N' where CURDESIGNCODE=?";

                                        PreparedStatement psProdAssign=BTrek.getDB().getPreStat(prodAssign);
                                        PreparedStatement psStation=BTrek.getDB().getPreStat(station);
                                        PreparedStatement psUpdateStation=BTrek.getDB().getPreStat(updateStation);

                                        PreparedStatement psUpdateCurDesignCode=BTrek.getDB().getPreStat(updateCurDesignCode);
                                        psUpdateCurDesignCode.setString(1, prodIDValue);
                                        BTrek.getDB().preQueryToUpdateDB(psUpdateCurDesignCode);
                                      //  psFirstSeqStr.setString(1, prodIDValue);
                                      //  Vector getFirstSeq = BTrek.getDB().preQueryToVector(psFirstSeqStr);
                                        if(getFirstSeq.elementAt(0)!=null)
                                        {
                                        //  int firstSeq = Integer.parseInt(getFirstSeq.elementAt(0).toString());
                                            psProdAssign.setString(1, prodIDValue);
                                            psProdAssign.setInt(2, firstSeq);
                                            Vector getStationAssign = BTrek.getDB().preQueryToVector(psProdAssign);

                                            for(int i=0;i<getStationAssign.size();i++)
                                            {
                                               psStation.setString(1, getStationAssign.elementAt(i).toString());
                                               psStation.setString(2, getStationAssign.elementAt(i).toString());

                                               Vector getStation = BTrek.getDB().preQueryToVector(psStation);  

                                               if(getStation.size()<=0)
                                               {
                                                   psUpdateStation.setString(1, prodIDValue);
                                                   psUpdateStation.setString(2, "Y");
                                                   psUpdateStation.setString(3, getStationAssign.elementAt(i).toString());
                                                   BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                                               }
                                            }
                                        }
                                         displayProd();
                                   } 
                                //new                                
                               }
                               else
                               {
                                 if(stnassingFlag)
                                 { 
                                    if((loadingstnmsg.equals("Loading...") || loadingstnmsg.equals("Unloading..."))&& (curloading > 1))
                                    {
                                    String prodid_msg = "";
                                    
                                    psstoponotherdesignmsg.setString(1,BTrek.getProductionLine()); 
                                    psstoponotherdesignmsg.setString(2,stAssignVec.elementAt(k).toString()); 
                                    psstoponotherdesignmsg.setString(3,prodIDValue);
                                    ResultSet rs_curmsg = psstoponotherdesignmsg.executeQuery();
                                    
                                    while(rs_curmsg.next())
                                    {
                                        prodid_msg =  rs_curmsg.getString("PRODID");
                                    }
                                    rs_curmsg.close();
                                    
                                    if(!prodid_msg.equals(prodIDValue))
                                    {
                                        String confirmTxt = "";
                                        
                                        if(!prodid_msg.equals(""))//ProdWarmingMsg
                                        {
                                            confirmTxt = BTrek.getRBString("ProdWarmingMsg")+"("+prodid_msg+")";

                                            String confirmTitle = BTrek.getRBString("ProdWarming");
                                            int optionType = JOptionPane.YES_NO_OPTION;
                                            int msgType = JOptionPane.WARNING_MESSAGE;

                                            int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,optionType, msgType);

                                            if(selectedValue == 0)
                                            {
//                                                psUpdateStation.setString(1, prodid_msg);
//                                                BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                                                
                                                psUpdSTAssignStatusop.setString(1,Op_code);
                                                psUpdSTAssignStatusop.setString(2, prodIDValue);
                                                psUpdSTAssignStatusop.setString(3, BTrek.getProductionLine());
                                                psUpdSTAssignStatusop.setString(4, stAssignVec.elementAt(k).toString());
                                                BTrek.getDB().preQueryToUpdateDB(psUpdSTAssignStatusop);

                                                psUpdStartStnLoadStatusStnAss.setString(1,BTrek.getProductionLine());
                                                psUpdStartStnLoadStatusStnAss.setString(2,prodIDValue);
                                                psUpdStartStnLoadStatusStnAss.setString(3,designcode);
                                                BTrek.getDB().preQueryToUpdateDB(psUpdStartStnLoadStatusStnAss);
                                                BTrek.gettcpclient().sendData("changeloadstn="+stAssignVec.elementAt(k).toString());
                                                displayProd();
                                            }
                                        }
                                    }
                                 }
                               }
                        loadStn1 = buf.toString();
                       // loadStnTxt.setValue(loadStn1);
                        }//}//view_option_col
                               
                        }
                       }
                       stnassingFlag=false; 
                    }   
                } 
            }
        }
      catch (SQLException sqle)
      {
        try
        {
            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode),BTrek.getRBString("Message"), 1);
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle,BTrek.getRBString("Message"), 1);
        }
     } 
     catch (Exception ex2)
     { 
        JOptionPane.showMessageDialog(null,BTrek.getRBString("PlsSetSeq")+"\n",BTrek.getRBString("Message"), 1);
     }
        displayProdAssign();
    }

    private void setFormEditable(boolean flag){
        clearButton.setEnabled(flag);
        addStationButton.setEnabled(flag);
        removeStationButton.setEnabled(flag);
        saveButton.setEnabled(flag);
        cancelButton.setEnabled(flag);
        assignButton.setEnabled(!flag);
        designSeqRefreshButton.setEnabled(!flag);
        editSeqButton.setEnabled(!flag);
    }

    private void setViewButtonEnabled(boolean enable){
        viewAllIconButton.setEnabled(enable);
        viewSingleIconButton.setEnabled(enable);
        viewMOIconButton.setEnabled(enable);
    }
    /*Fiza Start Added 110222*/
    private void reAssignProd(){
        try{
        String prodIDValue = null;
        int MOColIndex = 0;
        int ColorColIndex = 1;   
        
        Connection connect;
        connect = DriverManager.getConnection("jdbc:sqlserver://localhost;databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
        
        Statement st1=connect.createStatement();
        ResultSet rs1;
        
        if(viewMOFlag) //viewMOFlag == false
           {
                boolean foundFlag = false;	
                for(int i=0; i < prodDataVec.size(); i++)
                {
                    Vector curRow = (Vector)prodDataVec.elementAt(i);
                    String curMO = curRow.elementAt(MOColIndex).toString();
                    String combinesize="";
                    if((curRow.elementAt(3).toString().equals(""))&&curRow.elementAt(4).toString().equals("")){
                        combinesize=curRow.elementAt(5).toString();
                    }else{            
                        combinesize=curRow.elementAt(3).toString()+curRow.elementAt(4).toString()+
                        curRow.elementAt(5).toString()+curRow.elementAt(6).toString()+curRow.elementAt(11).toString();
                    }
//                    
                    if(MOTxt.getText().equals(curMO))
                    {
                        foundFlag = true;
                        prodIDValue = curRow.elementAt(MOColIndex).toString()+     //MO
                                      curRow.elementAt(ColorColIndex).toString() + //color
                                      combinesize;                                 //size
                        DebugLog("ProdAssign.java(ReAssignButton),ProdID 0-1 "+prodIDValue+"\n");
                        //try fiza start
                        psreAssign.setString(1, prodIDValue);
                        ResultSet rsx = psreAssign.executeQuery();
                        while (rsx.next()){
                            String prodl = rsx.getString("PRODLINE");
                            String sect = rsx.getString("SECTION");
                            String stnid = rsx.getString("STATIONID");
                            String proid = rsx.getString("PRODID");
                            String opcod = rsx.getString("OPCODE");
                            String dsgcod = rsx.getString("DESIGNCODE");
                            String seqno = rsx.getString("SEQNO");
                            String curlod = rsx.getString("CURLOADING");
                            String inStat = rsx.getString("IN_STATUS");
                            String curamt = rsx.getString("CURAMT");
                            String outamt = rsx.getString("OUTAMT");
                        
                        psStAssignDelQuery.setString(2, prodIDValue); // ProdID
                        //remove the old station assignment for the respective ProdID
                        BTrek.getDB().preQueryToUpdateDB(psStAssignDelQuery);
                        DebugLog("ProdAssign.java(ReAssignButton),Refresh Data 1\n");
                        
                        //st1.executeUpdate("INSERT INTO STATIONASSIGN (PRODLINE, DESIGNCODE, PRODID, OPCODE, SEQNO, STATIONID, SECTION, CURLOADING, CURAMT, OUTAMT)"+
                        //                   "VALUES ('"+prodl+"', '"+dsgcod+"', '"+proid+"', '"+opcod+"', '"+seqno+"', '"+stnid+"', '0', '"+curlod+"', '"+curamt+"', '"+outamt+"');");
                        st1.executeUpdate("UPDATE STATIONASSIGN SET PRODLINE='"+prodl+"', DESIGNCODE='"+dsgcod+"', PRODID='"+proid+"', OPCODE='"+opcod+"', SEQNO='"+seqno+"', STATIONID = '"+stnid+"', CURLOADING='"+curlod+"', CURAMT='"+curamt+"', OUTAMT='"+outamt+"' WHERE PRODID='"+prodIDValue+"'");
                        DebugLog("ProdAssign.java(ReAssignButton),Refresh Data 2\n");                   
                        }
                        //try fiza end
                    }
                    else
                    {
                        if(foundFlag)
                        {
                            //quite if different MO and MO has already been found
                            break;
                        }
                    }
                }
            }
            else
            {
                for(int i=0; i < combineAssignIndex.length; i++)
                {
                    String combinesize="";
                    if((prodTable.getValueAt(combineAssignIndex[i], 3).toString().equals(""))&&prodTable.getValueAt(combineAssignIndex[i], 4).toString().equals("")){
                        combinesize=prodTable.getValueAt(combineAssignIndex[i], 5).toString();
                    }else{            
                        combinesize=prodTable.getValueAt(combineAssignIndex[i], 3).toString()+prodTable.getValueAt(combineAssignIndex[i], 4).toString()+
                                prodTable.getValueAt(combineAssignIndex[i], 5).toString()+prodTable.getValueAt(combineAssignIndex[i], 6).toString()+
                                prodTable.getValueAt(combineAssignIndex[i], 11).toString();
                    }
                    prodIDValue = prodTable.getValueAt(combineAssignIndex[i], 0).toString() + //MO
                                  prodTable.getValueAt(combineAssignIndex[i], 1).toString() + //color
                                 combinesize; //prodTable.getValueAt(combineAssignIndex[i], 5).toString();  //size
                    DebugLog("ProdAssign.java(ReAssignButton),ProdID 0-2 "+prodIDValue+"\n");
                    //try fiza start
                        psreAssign.setString(1, prodIDValue);
                        ResultSet rsx = psreAssign.executeQuery();
                        while (rsx.next()){
                            String prodl = rsx.getString("PRODLINE");
                            String sect = rsx.getString("SECTION");
                            String stnid = rsx.getString("STATIONID");
                            String proid = rsx.getString("PRODID");
                            String opcod = rsx.getString("OPCODE");
                            String dsgcod = rsx.getString("DESIGNCODE");
                            String seqno = rsx.getString("SEQNO");
                            String curlod = rsx.getString("CURLOADING");
                            String inStat = rsx.getString("IN_STATUS");
                            String curamt = rsx.getString("CURAMT");
                            String outamt = rsx.getString("OUTAMT");
                        
                        psStAssignDelQuery.setString(2, prodIDValue); // ProdID
                        //remove the old station assignment for the respective ProdID
                        BTrek.getDB().preQueryToUpdateDB(psStAssignDelQuery);
                        DebugLog("ProdAssign.java(ReAssignButton),Refresh Data 3\n");
                        
                        st1.executeUpdate("INSERT INTO STATIONASSIGN (PRODLINE, DESIGNCODE, PRODID, OPCODE, SEQNO, STATIONID, SECTION, CURLOADING, CURAMT, OUTAMT)"+
                                           "VALUES ('"+prodl+"', '"+dsgcod+"', '"+proid+"', '"+opcod+"', '"+seqno+"', '"+seqno+"', '"+stnid+"', '0', '"+curlod+"', '"+curamt+"', '"+outamt+"');");
                        DebugLog("ProdAssign.java(ReAssignButton),Refresh Data 4\n");                   
                        }
                        //try fiza end
                }
            }
            //save new station assignment for every selected ProdID
            psStAssignInsQuery.setString(1, BTrek.getProductionLine()); //ProdLine;
            String articleid=designCodeTxt.getText();
                String temp="";
                temp=GetID("ArticleID",designCodeTxt.getText());            
                if(temp!="")
                {
                    articleid=temp;
                } 
            
            psStAssignInsQuery.setString(2, articleid); // DesignCode
        }catch(SQLException sqle){
        }    
    }
    /*Fiza End Added 110222*/
    private void saveAction()
    {
        try
        {
            String prodIDValue = null,designcode  = null,opcode = null,sequenceNo=null;
            String stationID = null;
            //delete the old assignment
            psStAssignDelQuery.setString(1, BTrek.getProductionLine()); //ProdLine;
            System.out.print("BTrek.getProductionLine() " + BTrek.getProductionLine());
            int MOColIndex = 0;
            int ColorColIndex = 1;
            int SizeColIndex = 5;
            int currentAmt=0;
            int outAmt=0;
            
           //if in combine MO mode, delete all the assignment belong to that MO, else delete as selected
            if(viewMOFlag) //viewMOFlag == false
            {
                boolean foundFlag = false;	
                for(int i=0; i < prodDataVec.size(); i++)
                {
                    Vector curRow = (Vector)prodDataVec.elementAt(i);
                    String curMO = curRow.elementAt(MOColIndex).toString();
                    String combinesize="";
                    if((curRow.elementAt(3).toString().equals(""))&&curRow.elementAt(4).toString().equals("")){
                        combinesize=curRow.elementAt(5).toString();
                    }else{            
                        combinesize=curRow.elementAt(3).toString()+curRow.elementAt(4).toString()+
                            curRow.elementAt(5).toString()+curRow.elementAt(6).toString()+curRow.elementAt(11).toString();
                    }
                    if(MOTxt.getText().equals(curMO))
                    {
                        foundFlag = true;
                        prodIDValue = curRow.elementAt(MOColIndex).toString()+     //MO
                                      curRow.elementAt(ColorColIndex).toString() + //color
                                      combinesize; //curRow.elementAt(SizeColIndex).toString();   //size
                        psStAssignDelQuery.setString(2, prodIDValue); // ProdID
                        //remove the old station assignment for the respective ProdID
                        BTrek.getDB().preQueryToUpdateDB(psStAssignDelQuery);
                    }
                    else
                    {
                        if(foundFlag)
                        {
                            //quite if different MO and MO has already been found
                            break;
                        }
                    }
                }
            }
            else
            {
                for(int i=0; i < combineAssignIndex.length; i++)
                {
                    String combinesize="";
                    if((prodTable.getValueAt(combineAssignIndex[i], 3).toString().equals(""))&&prodTable.getValueAt(combineAssignIndex[i], 4).toString().equals("")){
                        combinesize=prodTable.getValueAt(combineAssignIndex[i], 5).toString();
                    }else{            
                        combinesize=prodTable.getValueAt(combineAssignIndex[i], 3).toString()+prodTable.getValueAt(combineAssignIndex[i], 4).toString()+
                                    prodTable.getValueAt(combineAssignIndex[i], 5).toString()+prodTable.getValueAt(combineAssignIndex[i], 6).toString()+
                                    prodTable.getValueAt(combineAssignIndex[i], 11).toString();
                    }
                    prodIDValue = prodTable.getValueAt(combineAssignIndex[i], 0).toString() + //MO
                                  prodTable.getValueAt(combineAssignIndex[i], 1).toString() + //color
                                  combinesize; //prodTable.getValueAt(combineAssignIndex[i], 5).toString();  //size
                    
                    psStAssignDelQuery.setString(2, prodIDValue); // ProdID
                    //remove the old station assignment for the respective ProdID
                    BTrek.getDB().preQueryToUpdateDB(psStAssignDelQuery);
                }
            }
            //save new station assignment for every selected ProdID
            psStAssignInsQuery.setString(1, BTrek.getProductionLine()); //ProdLine;
            String articleid=designCodeTxt.getText();
                String temp="";
                temp=GetID("ArticleID",designCodeTxt.getText());            
                if(temp!="")
                {
                    articleid=temp;
                } 
            
            psStAssignInsQuery.setString(2, articleid); // DesignCode
			
            if(viewMOFlag)
            {
                boolean foundFlag = false;	
                for(int i=0; i < prodDataVec.size(); i++)
                {
                    Vector curRow = (Vector)prodDataVec.elementAt(i);
                    String curMO = curRow.elementAt(MOColIndex).toString();
                    
                    if(MOTxt.getText().equals(curMO))
                    {
                        foundFlag = true;
                        String combinesize="";
                        if((curRow.elementAt(3).toString().equals(""))&&curRow.elementAt(4).toString().equals("")){
                            combinesize=curRow.elementAt(5).toString();
                        }else{            
                            combinesize=curRow.elementAt(3).toString()+curRow.elementAt(4).toString()+
                            curRow.elementAt(5).toString()+curRow.elementAt(6).toString()+curRow.elementAt(11).toString();
                        }
                        prodIDValue = curRow.elementAt(MOColIndex).toString() +     //MO
                                      curRow.elementAt(ColorColIndex).toString()  + //color
                                      combinesize;//curRow.elementAt(SizeColIndex).toString();    //size

                        psStAssignInsQuery.setString(3, prodIDValue); // ProdID
                        
                        for(int j=0; j < prodAssignTable.getRowCount(); j++)
                        {
                            psStAssignInsQuery.setString(4, prodAssignTable.getValueAt(j,2).toString());
                            psStAssignInsQuery.setInt(5, ((Integer)prodAssignTable.getValueAt(j,1)).intValue());
                            globalFlag=false;
                            
                            for(int s=0;s<globalStnAssignVec.size();s++)
                            {
                                if(prodAssignTable.getValueAt(j,2).equals(globalStnAssignVec.elementAt(s)))
                                {
                                   // altPosVec.add(new Integer(j));
                                    globalFlag=true;
                                    break;
                                }
                            }
                            
                            for(int k=6; k < prodAssignTable.getColumnCount(); k++)
                            {
                                stationID = prodAssignTable.getValueAt(j,k).toString();

                                if(!stationID.equals("") && !globalFlag)
                                {
                                    int station = Integer.parseInt(stationID.toString()); 
                                    int numstn = Integer.parseInt(BTrek.getNumStation().toString());
                                    if(((numstn >= station) && (0 < station))||(BTrek.getBuf_Type().equals("UNLOAD")))
                                    {
                                        psStAssignInsQuery.setString(6, stationID);

                                        if(loadingTxt.getText().equals("Loading..."))
                                        {
                                            psStAssignInsQuery.setString(7, "Y");
                                        }
                                        else if(loadingTxt.getText().equals("N"))
                                        {
                                            psStAssignInsQuery.setString(7, "N");
                                        }
                                        //**command out
//                                      if(BTrek.getBuf_Type().equals("UNLOAD")){
//                                            psStAssignInsQuery.setString(8, prodAssignTable.getValueAt(j,7).toString());
//                                            psStAssignInsQuery.setString(9, prodAssignTable.getValueAt(j,6).toString());
//                                            if(k==5)
//                                                BTrek.getDB().preQueryToUpdateDB(psStAssignInsQuery);
//                                        }else{
                                          //**command out
                                            psStAssignInsQuery.setString(8, " ");
                                            psStAssignInsQuery.setString(9, " ");
                                            BTrek.getDB().preQueryToUpdateDB(psStAssignInsQuery);
                                        //}
                                        psupdateForstnassign.setString(1, stationID); 
                                        BTrek.getDB().preQueryToUpdateDB(psupdateForstnassign);
                                    }
                                    else
                                    {
                                        JOptionPane.showMessageDialog(null,BTrek.getRBString("PAStnAssign")+ BTrek.getNumStation().toString(), BTrek.getRBString("Message"), 1); 
                                    }
                                }
                            }
                        }
                    }
                    else
                    {
                        if(foundFlag)
                        {
                            //quite if different MO and MO has already been found
                            break;
                        }
                    }
                }
            }
	    else
            {
                String checkloadstn = "";
                 IsFirstSeqGlobal=false;
                for(int i=0; i < combineAssignIndex.length; i++)
                {   
                    String combinesize="";
                    if((prodTable.getValueAt(combineAssignIndex[i], 3).toString().equals(""))&&prodTable.getValueAt(combineAssignIndex[i], 4).toString().equals("")){
                        combinesize=prodTable.getValueAt(combineAssignIndex[i], 5).toString();
                    }else{            
                        combinesize=prodTable.getValueAt(combineAssignIndex[i], 3).toString()+prodTable.getValueAt(combineAssignIndex[i], 4).toString()+
                                    prodTable.getValueAt(combineAssignIndex[i], 5).toString()+prodTable.getValueAt(combineAssignIndex[i], 6).toString()+
                                    prodTable.getValueAt(combineAssignIndex[i], 11).toString();
                    }
                    
                    prodIDValue = prodTable.getValueAt(combineAssignIndex[i], 0).toString() + //MO
                                  prodTable.getValueAt(combineAssignIndex[i], 1).toString() + //color
                                  combinesize;//  prodTable.getValueAt(combineAssignIndex[i], 5).toString(); //size
                    
                    designcode = prodTable.getValueAt(combineAssignIndex[i], 1).toString();
                    psStAssignInsQuery.setString(3, prodIDValue); // ProdID

                    //remove the old station assignment for the respective ProdID
                    
                    for(int j=0; j < prodAssignTable.getRowCount(); j++)
                    {
                        opcode = prodAssignTable.getValueAt(j,2).toString();
                        sequenceNo=prodAssignTable.getValueAt(j,1).toString();
                        
                        psStAssignInsQuery.setString(4, prodAssignTable.getValueAt(j,2).toString()); //opcode
                        psStAssignInsQuery.setInt(5, ((Integer)prodAssignTable.getValueAt(j,1)).intValue()); //seqno
                        globalFlag=false;
                        
                        for(int s=0;s<globalStnAssignVec.size();s++)
                        {
                            if(prodAssignTable.getValueAt(j,2).equals(globalStnAssignVec.elementAt(s)))
                            {
                               // altPosVec.add(new Integer(j));
                                globalFlag=true;
                                if(j==0)
                                    IsFirstSeqGlobal=true;
                                break;
                            }
                        }
                        
//                        if(j==0 && globalFlag)
//                            IsFirstSeqGlobal=true;
                        
                        
                        
                        for(int k=6; k < prodAssignTable.getColumnCount(); k++)
                        {
                            currentAmt=outAmt=0;
                            stationID = prodAssignTable.getValueAt(j,k).toString();
                            String checkloadstation = prodAssignTable.getValueAt(0,k).toString();
                            if(!(prodAssignTable.getValueAt(0,k)).equals(prodAssignTable.getValueAt(0,k)))
                            {

                            }
                            if(!stationID.equals("") && !globalFlag)
                            {
                                
                                int station = Integer.parseInt(stationID.toString()); 
                                int numstn = Integer.parseInt(BTrek.getNumStation().toString());
                                
                                if(((numstn >= station) && (0 < station))||(BTrek.getBuf_Type().equals("UNLOAD")))
                                {
                                    psStAssignInsQuery.setString(6, stationID); //stnid

                                    if(loadingTxt.getText().equals("Loading..."))
                                    {
                                        psStAssignInsQuery.setString(7, "Y");
                                    }
                                    else if(loadingTxt.getText().equals("N")){
                                        psStAssignInsQuery.setString(7, "N");
                                    }
//                                    if(BTrek.getBuf_Type().equals("UNLOAD")){
//                                        psStAssignInsQuery.setString(8, prodAssignTable.getValueAt(j,7).toString());
//                                        psStAssignInsQuery.setString(9, prodAssignTable.getValueAt(j,6).toString());
//                                        if(k==5)
//                                            BTrek.getDB().preQueryToUpdateDB(psStAssignInsQuery);
//                                    }else{
                                        psStAssignInsQuery.setInt(8, currentAmt);//curAmt
                                        psStAssignInsQuery.setInt(9, outAmt);//OutAmt
                                        BTrek.getDB().preQueryToUpdateDB(psStAssignInsQuery);
                                   // }
                                    //if(BTrek.getBuf_Type().equals("UNLOAD"))
                                    
                                    psupdateForstnassign.setString(1, stationID); 
                                    BTrek.getDB().preQueryToUpdateDB(psupdateForstnassign);
                                }
                                else
                                {
                                    JOptionPane.showMessageDialog(null,BTrek.getRBString("PAStnAssign")+ BTrek.getNumStation().toString(), BTrek.getRBString("Message"), 1); 
                                }
                            }
                            psupdatestnstoploading.setString(1, prodIDValue);
                            BTrek.getDB().preQueryToUpdateDB(psupdatestnstoploading);
                        }
                    }
                }
	     }
          
            //Seema
            
          if(loadingTxt.getText().equals("Loading...") && !IsFirstSeqGlobal)
          { 
            String prodAssign = "SELECT STATIONID FROM STATIONASSIGN WHERE PRODID=? and SEQNO=?";
            String station = "select * from STATIONASSIGN where PRODID in(select CURDESIGNCODE from STATION where STATIONID=?) and CURLOADING='Y' and STATIONID=?";
            String oldLoadStn="select stationid from station where CURDESIGNCODE=?";
            String updateStation = "Update station set CURDESIGNCODE=?,LOADSTATION=? where STATIONID=?";
            String updateCurDesignCode = "update station set CURDESIGNCODE='',LOADSTATION='N' where CURDESIGNCODE=?";
            
            PreparedStatement psProdAssign=BTrek.getDB().getPreStat(prodAssign);
            PreparedStatement psStation=BTrek.getDB().getPreStat(station);
            PreparedStatement psUpdateStation=BTrek.getDB().getPreStat(updateStation);
            PreparedStatement psOldLoadStn=BTrek.getDB().getPreStat(oldLoadStn);
 //           PreparedStatement psFirstSeqStr=BTrek.getDB().getPreStat(firstSeqStr);
            psOldLoadStn.setString(1, prodIDValue);
            Vector getOldLoadStn = BTrek.getDB().preQueryToVector(psOldLoadStn);
            
            PreparedStatement psUpdateCurDesignCode=BTrek.getDB().getPreStat(updateCurDesignCode);
            psUpdateCurDesignCode.setString(1, prodIDValue);
            BTrek.getDB().preQueryToUpdateDB(psUpdateCurDesignCode);
            
            Vector getStationAssign = new Vector();
            
            psFirstSeqStr.setString(1, prodIDValue);
            Vector getFirstSeq = BTrek.getDB().preQueryToVector(psFirstSeqStr);
            
            if(getFirstSeq.elementAt(0)!=null)
            {
                int firstSeq = Integer.parseInt(getFirstSeq.elementAt(0).toString());

                psProdAssign.setString(1, prodIDValue);
                psProdAssign.setInt(2, firstSeq);
                getStationAssign = BTrek.getDB().preQueryToVector(psProdAssign);

                for(int i=0;i<getStationAssign.size();i++)
                {
                   psStation.setString(1, getStationAssign.elementAt(i).toString());
                  // psStation.setInt(2, firstSeq);
                   psStation.setString(2, getStationAssign.elementAt(i).toString());

                   Vector getStation = BTrek.getDB().preQueryToVector(psStation);  
                   //String curDesignCode=getStation.elementAt(0).toString();

                    if(getStation.size()<=0)
                  // if(curDesignCode.toString().isEmpty())
                   {
                       psUpdateStation.setString(1, prodIDValue);
                       psUpdateStation.setString(2, "Y");
                       psUpdateStation.setString(3, getStationAssign.elementAt(i).toString());
                       BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                   }
                }
            }  
            boolean isFound=false;
            String oldStn,newStn;
            oldStn=newStn="";
            
            for(int i=0;i<getStationAssign.size();i++)
            {
                isFound=false;
                newStn=getStationAssign.elementAt(i).toString();
                for(int j=0;j<getOldLoadStn.size();j++)
                {
                    oldStn=getOldLoadStn.elementAt(j).toString();
                      
                    if(oldStn.equals(newStn))
                    {
                        isFound=true;
                        break;
                    }
                }
                if(!isFound)
                {
                     BTrek.gettcpclient().sendData("LStation="+newStn);
                     System.out.println("LStation= "+newStn);
                   //  BTrek.gettcpclient().sendData("NStation="+oldStn);
                }
            }
            /////////////////////////////////
            
            for(int i=0;i<getOldLoadStn.size();i++)
            {
                isFound=false;
                oldStn=getOldLoadStn.elementAt(i).toString();
                for(int j=0;j<getStationAssign.size();j++)
                {
                    newStn=getStationAssign.elementAt(j).toString();
                      
                    if(newStn.equals(oldStn))
                    {
                        isFound=true;
                    }
                }
                if(!isFound)
                {
                    // BTrek.gettcpclient().sendData("LStation="+newStn);
                    BTrek.gettcpclient().sendData("NStation="+oldStn);
                    System.out.println("NStation= "+oldStn);
                }
            }
           } 
          
          
            //Seema
            // -- reset the GUI --
            setFormEditable(false);
            setViewButtonEnabled(true);
            prodTable.setEnabled(true);
            // -- redisplay station assign
            displayProdAssign();
            setLoadAssignInfo();
            displayProd();

            if(viewSingleIconButton.isSelected())
            {
                copyAssignButton.setEnabled(true);
                clearButton.setEnabled(true);
                combineAssignButton.setEnabled(true);
            }
            else 
            {
                copyAssignButton.setEnabled(false);
                combineAssignButton.setEnabled(false);
            }
            pasteAssignButton.setEnabled(false);
            copyAssignButton.setEnabled(true);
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
            JOptionPane.showMessageDialog(null, "ProdAssign: saveAction()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
       // BTrek.gettcpclient().sendData("stationassign!");
    }
    //Buffer Both Start - Fiza 101221
     private void saveBufferAction()
    {
        try {
            String prodIDValue = null, designcode = null, opcode = null, sequenceNo = null;
            String stationID = null;
            //delete the old assignment
            psStAssignDelQuery.setString(1, BTrek.getProductionLine()); //ProdLine; //delete from stationassign
            System.out.print("BTrek.getProductionLine() " + BTrek.getProductionLine());
            int MOColIndex = 0;
            int ColorColIndex = 1; 
            int SizeColIndex = 3;  
            int currentAmt = 0;
            int outAmt = 0;
            psStAssignInsQuery.setString(1, BTrek.getProductionLine()); //ProdLine;
            //psStAssignInsQuery.setString(2, designCodeTxt.getText());   //DesignCode //take from articleid 
            String articleid=designCodeTxt.getText();
            String temp="";
                temp=GetID("ArticleID",designCodeTxt.getText());            
                if(temp!="")
                {
                    articleid=temp;
                } 
            
            psStAssignInsQuery.setString(2, articleid); // DesignCode
            if (!viewMOFlag) { //original  
                String checkloadstn = "";
                for (int i = 0; i < combineAssignIndex.length; i++) {
                    //Fiza start added - 131221
                    String combinesize;
                    if((prodTable.getValueAt(combineAssignIndex[i],3).toString().equals(""))&&prodTable.getValueAt(combineAssignIndex[i], 4).toString().equals("")){
                        combinesize=prodTable.getValueAt(combineAssignIndex[i],5).toString();
                    }else{
                        combinesize=prodTable.getValueAt(combineAssignIndex[i], 3).toString()+prodTable.getValueAt(combineAssignIndex[i],4).toString()+
                                    prodTable.getValueAt(combineAssignIndex[i], 5).toString()+prodTable.getValueAt(combineAssignIndex[i],6).toString()+
                                    prodTable.getValueAt(combineAssignIndex[i], 11).toString();
                                    //1(Color), 3(setID), 4(SetSize), 5(ArticleSize), 6(ArticleID), 11(DesignID)
                    }
                    //Fiza end added - 131221 - index based on production assignment table
                    prodIDValue = prodTable.getValueAt(combineAssignIndex[i], 0).toString()     //MO
                                + prodTable.getValueAt(combineAssignIndex[i], 1).toString()     //color
                                + combinesize;    //size
                    
                    //designcode = prodTable.getValueAt(combineAssignIndex[i], 6).toString(); //articlecode 
                    psStAssignInsQuery.setString(3, prodIDValue); // ProdID
                    
                    Vector currentSeqVec = new Vector();
                    Vector currentStnVec = new Vector();
                    
                    for (int j = 0; j < prodAssignTable.getRowCount(); j++) {
                        opcode = prodAssignTable.getValueAt(j,2).toString();
                        sequenceNo = prodAssignTable.getValueAt(j,1).toString();
                        psStAssignInsQuery.setString(4, opcode); //opcode 
                        psStAssignInsQuery.setInt(5, Integer.parseInt(sequenceNo)); //seqno
                        currentStnVec = new Vector();
                        globalFlag = false;
                        for (int s = 0; s < globalStnAssignVec.size(); s++) {
                            if (opcode.equals(globalStnAssignVec.elementAt(s))) {
                               // altPosVec.add(new Integer(j));
                                globalFlag = true;
                                break;
                            }
                        }
                        for (int k = 6; k < prodAssignTable.getColumnCount(); k++) {
                            currentAmt = outAmt = 0;
                            stationID = prodAssignTable.getValueAt(j,k).toString().replaceAll("\\W", "");
                            String checkloadstation = prodAssignTable.getValueAt(0,k).toString();
                            if (!stationID.equals("") && !globalFlag) {
                                int station = Integer.parseInt(stationID.toString()); 
                                int numstn = Integer.parseInt(BTrek.getNumStation().toString());
                                psStnAssignStr.setString(1, prodIDValue);
                                psStnAssignStr.setInt(2, Integer.parseInt(sequenceNo));
                                psStnAssignStr.setInt(3, station);
                                Vector getStnAssign = BTrek.getDB().preQueryToVector(psStnAssignStr);
                                boolean QtyAssignExist = false;
                                
                                if (((numstn >= station) && (0 < station)) || (BTrek.getBuf_Type().equals("BUFFER"))) {
                                    if (BTrek.getBuf_Type().equals("BUFFER")) {
                                        currentSeqVec.add(sequenceNo);
                                        currentStnVec.add(station);
                                        Vector QtyAssignVec = BTrek.getUnloadAssign().unloadAssignVec;
                                        for (int l = 0; l < QtyAssignVec.size(); l++) {
                                            // QtyAssignExist=false
                                            Vector QtyAssignVecRow = (Vector)QtyAssignVec.elementAt(l);
                                            String seqNo = QtyAssignVecRow.elementAt(0).toString();
                                            String opCode = QtyAssignVecRow.elementAt(1).toString();
                                            String prodId = QtyAssignVecRow.elementAt(2).toString();
                                            String stnId = QtyAssignVecRow.elementAt(3).toString();
                                            if (seqNo.equals(sequenceNo) && opCode.equals(opcode)
                                             && prodId.equals(prodIDValue) && stnId.equals(stationID)) {
                                                currentAmt = Integer.parseInt(QtyAssignVecRow.elementAt(4).toString());
                                                outAmt = Integer.parseInt(QtyAssignVecRow.elementAt(5).toString());
                                                QtyAssignExist = true;
                                                break;
                                            }
                                        }
                                    }
                                    //see_end
                                        psStAssignInsQuery.setString(6, stationID); //stnid
                                    if (loadingTxt.getText().equals("Loading...")) //Status
                                        psStAssignInsQuery.setString(7, "Y"); //CurLoading
                                    else if(loadingTxt.getText().equals("N"))
                                        psStAssignInsQuery.setString(7, "N");
                                        psStAssignInsQuery.setInt(8, 0);//curAmt
                                        psStAssignInsQuery.setInt(9, outAmt);//OutAmt
                                        psUpdateStnAssignStr.setString(1, BTrek.getProductionLine()); //ProdLine;
                                        psUpdateStnAssignStr.setString(2, articleid); // DesignCode //Fiza 180222
                                        psUpdateStnAssignStr.setString(3, prodAssignTable.getValueAt(j,2).toString()); //opcode                              
                                    if (loadingTxt.getText().equals("Loading..."))
                                        psUpdateStnAssignStr.setString(4, "Y");
                                    
                                    else if(loadingTxt.getText().equals("N"))
                                        psUpdateStnAssignStr.setString(4, "N");
                                        psUpdateStnAssignStr.setString(7, prodIDValue); // ProdID
                                        psUpdateStnAssignStr.setInt(8, ((Integer)prodAssignTable.getValueAt(j,1)).intValue()); //seqno
                                        psUpdateStnAssignStr.setString(9, stationID); //stnid       
                                        //update
                                    if (getStnAssign.size() <= 0)
                                        BTrek.getDB().preQueryToUpdateDB(psStAssignInsQuery);
                                    else {
                                        if (!QtyAssignExist)
                                            outAmt = Integer.parseInt(((Vector)getStnAssign.elementAt(0)).elementAt(10).toString());
                                            currentAmt = Integer.parseInt(((Vector)getStnAssign.elementAt(0)).elementAt(9).toString());
                                            psUpdateStnAssignStr.setInt(5, currentAmt);//curAmt
                                            psUpdateStnAssignStr.setInt(6, outAmt);//OutAmt //
                                            BTrek.getDB().preQueryToUpdateDB(psUpdateStnAssignStr);
                                            
                                        if (QtyAssignExist) {
                                            psupdatecuramtzero.setString(1, prodIDValue);
                                            psupdatecuramtzero.setString(2, stationID);
                                            BTrek.getDB().preQueryToUpdateDB(psupdatecuramtzero);
                                            String updateCDC = "update station set CURDESIGNCODE = ?, CUROPCODE = '' where STATIONID = ?";
                                            PreparedStatement psUpdateCDC = BTrek.getDB().getPreStat(updateCDC);
                                            psUpdateCDC.setString(1, prodIDValue);
                                            psUpdateCDC.setString(2, stationID);
                                            BTrek.getDB().preQueryToUpdateDB(psUpdateCDC);
                                        }
                                    }
                                    psupdateForstnassign.setString(1, stationID); 
                                    BTrek.getDB().preQueryToUpdateDB(psupdateForstnassign);
                                }
                                else {
                                    JOptionPane.showMessageDialog(null,BTrek.getRBString("PAStnAssign")
                                      + BTrek.getNumStation().toString(), BTrek.getRBString("Message"), 1); 
                                }
                            }
                            psupdatestnstoploading.setString(1, prodIDValue);
                            BTrek.getDB().preQueryToUpdateDB(psupdatestnstoploading);
                        }
                        String currentStnStr = "";
                        for (int s = 0; s < currentStnVec.size(); s++) {
                            if (s == currentStnVec.size()-1)
                                currentStnStr += currentStnVec.elementAt(s);
                            else
                                currentStnStr += currentStnVec.elementAt(s) + ",";
                        }
                        if (currentStnStr.isEmpty())
                            currentStnStr = "0";
                            String deleteStnAssign = "Delete from StationAssign where prodid = ? "
                                                   + "and SEQNO = ? and STATIONID not in(" + currentStnStr + ")";
                            PreparedStatement psDeleteStnAssign = BTrek.getDB().getPreStat(deleteStnAssign);
                            psDeleteStnAssign.setString(1, prodIDValue);
                            psDeleteStnAssign.setString(2, sequenceNo);
                            BTrek.getDB().preQueryToUpdateDB(psDeleteStnAssign);
                            //DebugLog("ProdAssign.java(SaveButton), Assign Sequence 26\n");
                        }
                    BTrek.getUnloadAssign().unloadAssignVec = new Vector();
                }
	    }
            if (loadingTxt.getText().equals("Loading...")) { 
                String prodAssign = "SELECT STATIONID FROM STATIONASSIGN WHERE PRODID=? and SEQNO = ?";
                String station = "select * from STATIONASSIGN where PRODID in "
                               + "(select CURDESIGNCODE from STATION where STATIONID = ?) "
                               + "and CURLOADING = 'Y' and STATIONID = ?";
                String oldLoadStn = "select stationid from station where CURDESIGNCODE = ?";  
                String updateStation = "Update station set CURDESIGNCODE = ?, LOADSTATION = ? where STATIONID = ?";
                String updateCurDesignCode = "update station set CURDESIGNCODE = '', LOADSTATION = 'N' "
                                           + "where CURDESIGNCODE = ? AND STATIONID NOT IN (" + BTrek.Out_buffstns + ")";
                PreparedStatement psProdAssign = BTrek.getDB().getPreStat(prodAssign);
                PreparedStatement psStation = BTrek.getDB().getPreStat(station);
                PreparedStatement psOldLoadStn = BTrek.getDB().getPreStat(oldLoadStn); 
                PreparedStatement psUpdateStation = BTrek.getDB().getPreStat(updateStation);
                PreparedStatement psUpdateCurDesignCode = BTrek.getDB().getPreStat(updateCurDesignCode);
                psOldLoadStn.setString(1, prodIDValue); 
                Vector getOldLoadStn = BTrek.getDB().preQueryToVector(psOldLoadStn);
                psUpdateCurDesignCode.setString(1, prodIDValue);
                BTrek.getDB().preQueryToUpdateDB(psUpdateCurDesignCode);
                Vector getStationAssign = new Vector(); 
                
                psFirstSeqStr.setString(1, prodIDValue);
                Vector getFirstSeq = BTrek.getDB().preQueryToVector(psFirstSeqStr);
                if (getFirstSeq.elementAt(0) != null) {
                    int firstSeq = Integer.parseInt(getFirstSeq.elementAt(0).toString());
                    psProdAssign.setString(1, prodIDValue);
                    psProdAssign.setInt(2, firstSeq);
                    getStationAssign = BTrek.getDB().preQueryToVector(psProdAssign);
                    for (int i = 0; i < getStationAssign.size(); i++) {
                        psStation.setString(1, getStationAssign.elementAt(i).toString());
                        psStation.setString(2, getStationAssign.elementAt(i).toString());
                        Vector getStation = BTrek.getDB().preQueryToVector(psStation);
                        if (getStation.size() <= 0) {
                            psUpdateStation.setString(1, prodIDValue);
                            psUpdateStation.setString(2, "Y");
                            psUpdateStation.setString(3, getStationAssign.elementAt(i).toString());
                            BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                        }    
                    }
                }
                boolean isFound;
                String oldStn, newStn;
                for (int i = 0; i < getStationAssign.size(); i++) {
                    isFound = false;
                    newStn = getStationAssign.elementAt(i).toString();
                    for (int j = 0; j < getOldLoadStn.size(); j++) {
                        oldStn = getOldLoadStn.elementAt(j).toString();
                        if (oldStn.equals(newStn)) {
                            isFound = true;
                            break;
                        }
                    }
                    if (!isFound) {
                        BTrek.gettcpclient().sendData("LStation=" + newStn);
                        System.out.println("LStation= " + newStn);
                    }
                }
                for (int i = 0; i < getOldLoadStn.size(); i++) {
                    isFound = false;
                    oldStn = getOldLoadStn.elementAt(i).toString();
                    for (int j = 0; j < getStationAssign.size(); j++) {
                        newStn = getStationAssign.elementAt(j).toString();
                        if (newStn.equals(oldStn))
                            isFound = true;
                    }
                    if (!isFound) {
                        BTrek.gettcpclient().sendData("NStation=" + oldStn);
                        System.out.println("NStation= " + oldStn);
                    }
                } 
            }
            setFormEditable(false);
            prodTable.setEnabled(true);
            // -- redisplay station assign
            displayProdAssign();
            setLoadAssignInfo();
            displayProd();
            copyAssignButton.setEnabled(false);
            combineAssignButton.setEnabled(false);
            pasteAssignButton.setEnabled(false);
            copyAssignButton.setEnabled(true);
        } 
        catch (SQLException sqle) {
            try {
                String errorCode = "SQL" + String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null, BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1); 
            }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(null, sqle.getErrorCode() + "\n" + sqle, BTrek.getRBString("Message"), 1);
            }
        }
        catch (Exception ex2) {
            JOptionPane.showMessageDialog(null, "ProdAssign: saveAction()\n" + ex2, BTrek.getRBString("Message"), 1);
        }
       // BTrek.gettcpclient().sendData("stationassign!");
    }
    //Buffer Both End   - Fiza 101221
    private void saveUnloadAction()
    {
     //   String checkingforbstn = "";
        try
        {
            String prodIDValue = null,designcode  = null,opcode = null,sequenceNo=null;
            String stationID = null;
            //delete the old assignment
            psStAssignDelQuery.setString(1, BTrek.getProductionLine()); //ProdLine;
            System.out.print("BTrek.getProductionLine() " + BTrek.getProductionLine());
            int MOColIndex = 0;
            int ColorColIndex = 1;
            int SizeColIndex = 3;
            int currentAmt=0;
            int outAmt=0;
           // BTrek.getUnloadAssign().unloadAssignVec= new Vector();
            
            //Validation for loading station cannot be empty--   seema start
       /*     int stnAssign=0;
            
             for(int i=5; i < prodAssignTable.getColumnCount(); i++)
             {
                String loadStn = prodAssignTable.getValueAt(0,i).toString();
                if(!loadStn.isEmpty())
                {
                    stnAssign++;
                }
             }

            if(stnAssign<=0)
            {
              JOptionPane.showMessageDialog(null,BTrek.getRBString("PAErrLoadStationAssign"), BTrek.getRBString("Message"), 1);
              return;
            }*/ //temporary
            
             //seema end
            
            
           //if in combine MO mode, delete all the assignment belong to that MO, else delete as selected
//            if(viewMOFlag)
//            {
//                boolean foundFlag = false;	
//                for(int i=0; i < prodDataVec.size(); i++)
//                {
//                    Vector curRow = (Vector)prodDataVec.elementAt(i);
//                    String curMO = curRow.elementAt(MOColIndex).toString();
//                    
//                    
//                    {
//                        foundFlag = true;
//
//                        prodIDValue = curRow.elementAt(MOColIndex).toString()+     //MO
//                                      curRow.elementAt(ColorColIndex).toString() + //color
//                                
//                        curRow.elementAt(SizeColIndex).toString();   //size
//
//                        psStAssignDelQuery.setString(2, prodIDValue); // ProdID
//                        //remove the old station assignment for the respective ProdID
//                        BTrek.getDB().preQueryToUpdateDB(psStAssignDelQuery);
//                    }
//                    else
//                    {
//                        if(foundFlag)
//                        {
//                            //quite if different MO and MO has already been found
//                            break;
//                        }
//                    }
//                }
//            }
//            else
//            {
//                for(int i=0; i < combineAssignIndex.length; i++)
//                {
//                    prodIDValue = prodTable.getValueAt(combineAssignIndex[i], 0).toString() + //MO
//                                  prodTable.getValueAt(combineAssignIndex[i], 3).toString() + //color
//                                  prodTable.getValueAt(combineAssignIndex[i], 5).toString();  //size
//                    
//                    psStAssignDelQuery.setString(2, prodIDValue); // ProdID
//                    //remove the old station assignment for the respective ProdID
//                    BTrek.getDB().preQueryToUpdateDB(psStAssignDelQuery);
//                }
//            }
            //save new station assignment for every selected ProdID
            psStAssignInsQuery.setString(1, BTrek.getProductionLine()); //ProdLine;
            String articleid=designCodeTxt.getText();
                String temp="";
                temp=GetID("ArticleID",designCodeTxt.getText());            
                if(temp!="")
                {
                    articleid=temp;
                } 
            
            psStAssignInsQuery.setString(2, articleid); // DesignCode
			
            if(viewMOFlag)
            {
                boolean foundFlag = false;	
                for(int i=0; i < prodDataVec.size(); i++)
                {
                    Vector curRow = (Vector)prodDataVec.elementAt(i);
                    String curMO = curRow.elementAt(MOColIndex).toString();
                    
                    if(MOTxt.getText().equals(curMO))
                    {
                        foundFlag = true;
                        String combinesize="";
                        if(curRow.elementAt(3).toString().equals("")&&curRow.elementAt(4).toString().equals(""))
                            combinesize=curRow.elementAt(5).toString();
                        else{
                            combinesize=curRow.elementAt(3).toString()+curRow.elementAt(4).toString()+
                            curRow.elementAt(5).toString()+curRow.elementAt(6).toString()+curRow.elementAt(11).toString();
                        }
                        prodIDValue = curRow.elementAt(MOColIndex).toString() +     //MO
                                      curRow.elementAt(ColorColIndex).toString()  + //color
                                      combinesize;//curRow.elementAt(SizeColIndex).toString()    //size

                        psStAssignInsQuery.setString(3, prodIDValue); // ProdID
                        
                        Vector currentSeqVec = new Vector();
                        Vector currentStnVec = new Vector();
                        
                        for(int j=0; j < prodAssignTable.getRowCount(); j++)
                        {
                            psStAssignInsQuery.setString(4, prodAssignTable.getValueAt(j,2).toString()); //operation code column 3 in prodassign
                            psStAssignInsQuery.setInt(5, ((Integer)prodAssignTable.getValueAt(j,1)).intValue()); //seqno column 2 in prodassign
                          
                            opcode = prodAssignTable.getValueAt(j,2).toString();
                            sequenceNo=prodAssignTable.getValueAt(j,1).toString();
                            currentStnVec = new Vector();
                            globalFlag=false;
                            
                            for(int s=0;s<globalStnAssignVec.size();s++)
                            {
                                if(prodAssignTable.getValueAt(j,2).equals(globalStnAssignVec.elementAt(s)))
                                {
                                   // altPosVec.add(new Integer(j));
                                    globalFlag=true;
                                    break;
                                }
                            }
                            
                            for(int k=6; k < prodAssignTable.getColumnCount(); k++)
                            {
                                currentAmt=outAmt=0;
                                stationID = prodAssignTable.getValueAt(j,k).toString();
                            
                                 if(!stationID.equals("") && !globalFlag)
//                                if(!stationID.equals(""))
                                {
                                    int station = Integer.parseInt(stationID.toString()); 
                                    int numstn = Integer.parseInt(BTrek.getNumStation().toString());
                                    
                                    psStnAssignStr.setString(1, prodIDValue);
                                    psStnAssignStr.setInt(2, Integer.parseInt(sequenceNo));
                                    psStnAssignStr.setInt(3, station);
                                    
                                    Vector getStnAssign = BTrek.getDB().preQueryToVector(psStnAssignStr);
                                    boolean QtyAssignExist=false;
                                    
                                    if(((numstn >= station) && (0 < station))||(BTrek.getBuf_Type().equals("UNLOAD")))
                                    {
                                    //seema
                                    //get first seq
                                    if(BTrek.getBuf_Type().equals("UNLOAD"))
                                    {
                                        currentSeqVec.add(sequenceNo);
                                        currentStnVec.add(stationID);
                                        
                                        Vector QtyAssignVec = BTrek.getUnloadAssign().unloadAssignVec;
                                        //here loop and check if prodid,opcode,seqno,designcode is same get curAmt and outamt
                                        for(int l=0;l<QtyAssignVec.size();l++)
                                        {
                                             // QtyAssignExist=false
                                              Vector QtyAssignVecRow=(Vector)QtyAssignVec.elementAt(l); 
//                                            for(int m=0;m<QtyAssignVecRow.size();m++)
//                                            {
                                              String seqNo = QtyAssignVecRow.elementAt(0).toString();
                                              String opCode=QtyAssignVecRow.elementAt(1).toString();
                                              String prodId=QtyAssignVecRow.elementAt(2).toString();
                                              String stnId=QtyAssignVecRow.elementAt(3).toString();
                                              
                                              if(seqNo.equals(sequenceNo) && opCode.equals(opcode) && prodId.equals(prodIDValue) && stnId.equals(stationID))
                                              {
                                                // currentAmt=Integer.parseInt(QtyAssignVecRow.elementAt(4).toString());
                                                 outAmt=Integer.parseInt(QtyAssignVecRow.elementAt(5).toString());
                                                 QtyAssignExist=true;
                                                 break;
                                              } 
                                              
//                                             }
                                            
                                        }
                                      }
                                    //seema
                                        
                                        psStAssignInsQuery.setString(6, stationID);

                                        if(loadingTxt.getText().equals("Unloading..."))
                                        {
                                            psStAssignInsQuery.setString(7, "Y");
                                        }
                                        else if(loadingTxt.getText().equals("N"))
                                        {
                                            psStAssignInsQuery.setString(7, "N");
                                            psStAssignInsQuery.setInt(8, 0);//curAmt //Fiza 081221
                                            psStAssignInsQuery.setInt(9, outAmt);//OutAmt //Fiza 081221
                                            psUpdateStnAssignStr.setString(1, BTrek.getProductionLine()); //ProdLine; //Fiza 081221
                                            psUpdateStnAssignStr.setString(2, articleid); // DesignCode //Fiza 081221
                                            psUpdateStnAssignStr.setString(3, prodAssignTable.getValueAt(j,2).toString()); //opcode //Fiza 081221
                                        }
                                        //psStAssignInsQuery.setInt(8, 0);//curAmt //original
                                        //psStAssignInsQuery.setInt(9, outAmt);//OutAmt //original 
//                                        psStAssignInsQuery.setString(8, " ");
//                                        psStAssignInsQuery.setString(9, " ");
//                                        BTrek.getDB().preQueryToUpdateDB(psStAssignInsQuery);
                                       //update
                                        //psUpdateStnAssignStr.setString(1, BTrek.getProductionLine()); //ProdLine; //originial
                                        //psUpdateStnAssignStr.setString(2, articleid); // DesignCode //original
                                        //psUpdateStnAssignStr.setString(3, prodAssignTable.getValueAt(j,2).toString()); //opcode  //original                            
                                        if(loadingTxt.getText().equals("Unloading..."))
                                        {
                                            psUpdateStnAssignStr.setString(4, "Y");
                                        }
                                        else if(loadingTxt.getText().equals("N")){
                                            psUpdateStnAssignStr.setString(4, "N");
                                            psUpdateStnAssignStr.setString(7, prodIDValue); // ProdID //Fiza 081221
                                            psUpdateStnAssignStr.setInt(8, ((Integer)prodAssignTable.getValueAt(j,1)).intValue()); //seqno //Fiza 081221
                                            psUpdateStnAssignStr.setString(9, stationID); //stnid   //Fiza 081221
                                        }   
                                        //psUpdateStnAssignStr.setString(7, prodIDValue); // ProdID //original
                                        //psUpdateStnAssignStr.setInt(8, ((Integer)prodAssignTable.getValueAt(j,1)).intValue()); //seqno //original
                                        //psUpdateStnAssignStr.setString(9, stationID); //stnid   //original     
                                      //update
                                        
                                        if(getStnAssign.size()<=0)
                                            BTrek.getDB().preQueryToUpdateDB(psStAssignInsQuery);
                                        else
                                        {
                                            if(!QtyAssignExist)
                                            {
                                                //currentAmt=Integer.parseInt(((Vector)getStnAssign.elementAt(0)).elementAt(9).toString());
                                                outAmt=Integer.parseInt(((Vector)getStnAssign.elementAt(0)).elementAt(10).toString());
                                            }
                                            psUpdateStnAssignStr.setInt(5, currentAmt);//curAmt
                                            psUpdateStnAssignStr.setInt(6, outAmt);//OutAmt
                                            BTrek.getDB().preQueryToUpdateDB(psUpdateStnAssignStr);
                                            if(UnloadAssign.updatecuramt==true){
                                                  psupdatecuramtzero.setString(1, prodIDValue);
                                                  psupdatecuramtzero.setString(2, stationID);
                                                  BTrek.getDB().preQueryToUpdateDB(psupdatecuramtzero);
                                              }
                                        }
                                        psupdateForstnassign.setString(1, stationID); 
                                        BTrek.getDB().preQueryToUpdateDB(psupdateForstnassign);
                                    }
                                    else
                                    {
                                        JOptionPane.showMessageDialog(null,BTrek.getRBString("PAStnAssign")+ BTrek.getNumStation().toString(), BTrek.getRBString("Message"), 1); 
                                    }
                                }
                            }
                            String currentStnStr="";
                            for(int s=0;s<currentStnVec.size();s++)
                            {
                                 if(s==currentStnVec.size()-1)
                                    currentStnStr+=currentStnVec.elementAt(s);
                                 else
                                    currentStnStr+=currentStnVec.elementAt(s)+",";

                            }
                            if(currentStnStr.isEmpty())
                                currentStnStr="0";

                            String deleteStnAssign="delete from StationAssign where prodid=? and SEQNO=? and  STATIONID not in("+currentStnStr+")";   

                            PreparedStatement psDeleteStnAssign=BTrek.getDB().getPreStat(deleteStnAssign);

                            psDeleteStnAssign.setString(1, prodIDValue);
                            psDeleteStnAssign.setString(2, sequenceNo);
                            BTrek.getDB().preQueryToUpdateDB(psDeleteStnAssign);
                            
                        }
//                        String currentSeqStr="";
//                        for(int s=0;s<currentSeqVec.size();s++)
//                        {
//                             if(s==currentSeqVec.size()-1)
//                                currentSeqStr+=currentSeqVec.elementAt(s);
//                             else
//                                currentSeqStr+=currentSeqVec.elementAt(s)+",";
//
//                        }
//
//                        String deleteStnAssign="delete from StationAssign where prodid=? and seqno not in("+currentSeqStr+")";
//                             //   + "// and seqno not in("+currentSeqStr+"))"
//                        PreparedStatement psDeleteStnAssign=BTrek.getDB().getPreStat(deleteStnAssign);
//
//                        psDeleteStnAssign.setString(1, prodIDValue);
//                        //psDeleteStnAssign.setString(2, currentSeqStr);
//                        BTrek.getDB().preQueryToUpdateDB(psDeleteStnAssign);
//                        //delete stnassign where seq is earlier
//                        BTrek.getUnloadAssign().unloadAssignVec= new Vector();
                    
                    }
                    else
                    {
                        if(foundFlag)
                        {
                            //quite if different MO and MO has already been found
                            break;
                        }
                    }
                }
            }
	    else
            {
                String checkloadstn = "";
                
                for(int i=0; i < combineAssignIndex.length; i++)
                {
                    String combinesize="";
                    if(prodTable.getValueAt(combineAssignIndex[i], 3).toString().equals("")&&prodTable.getValueAt(combineAssignIndex[i], 4).toString().equals("")){
                        combinesize=prodTable.getValueAt(combineAssignIndex[i], 5).toString();
                    }else{
                        combinesize=prodTable.getValueAt(combineAssignIndex[i], 3).toString()+prodTable.getValueAt(combineAssignIndex[i], 4).toString()+
                        prodTable.getValueAt(combineAssignIndex[i], 5).toString()+prodTable.getValueAt(combineAssignIndex[i], 6).toString()
                                +prodTable.getValueAt(combineAssignIndex[i], 11).toString();
                    }
                    
                    prodIDValue = prodTable.getValueAt(combineAssignIndex[i], 0).toString() + //MO
                                  prodTable.getValueAt(combineAssignIndex[i], 1).toString() + //color
                                  combinesize;//prodTable.getValueAt(combineAssignIndex[i], 5).toString() //size
                    
                    designcode = prodTable.getValueAt(combineAssignIndex[i], 1).toString();
                    psStAssignInsQuery.setString(3, prodIDValue); // ProdID
                   // psStAssignDelQuery.setString(2, prodIDValue); // ProdID

                    //remove the old station assignment for the respective ProdID
                    Vector currentSeqVec = new Vector();
                    Vector currentStnVec = new Vector();
                    for(int j=0; j < prodAssignTable.getRowCount(); j++)
                    {
                        opcode = prodAssignTable.getValueAt(j,2).toString();
                        sequenceNo=prodAssignTable.getValueAt(j,1).toString();
                        
                        psStAssignInsQuery.setString(4, prodAssignTable.getValueAt(j,2).toString()); //opcode
                        psStAssignInsQuery.setInt(5, ((Integer)prodAssignTable.getValueAt(j,1)).intValue()); //seqno
                        
                        currentStnVec = new Vector();
                        globalFlag=false;
                        
                        for(int s=0;s<globalStnAssignVec.size();s++)
                        {
                            if(prodAssignTable.getValueAt(j,2).equals(globalStnAssignVec.elementAt(s)))
                            {
                               // altPosVec.add(new Integer(j));
                                globalFlag=true;
                                break;
                            }
                        }
                        
                        
                        for(int k=6; k < prodAssignTable.getColumnCount(); k++)
                        {
                            currentAmt=outAmt=0;
                            stationID = prodAssignTable.getValueAt(j,k).toString();
                            String checkloadstation = prodAssignTable.getValueAt(0,k).toString();
//                          if(!(prodAssignTable.getValueAt(0,k)).equals(prodAssignTable.getValueAt(0,k)))
//                          {
//
//                          }
//                            if(!stationID.equals(""))
                            if(!stationID.equals("") && !globalFlag)
                            {
                               
                                int station = Integer.parseInt(stationID.toString()); 
                                int numstn = Integer.parseInt(BTrek.getNumStation().toString());
                                
                                psStnAssignStr.setString(1, prodIDValue);
                                psStnAssignStr.setInt(2, Integer.parseInt(sequenceNo));
                                psStnAssignStr.setInt(3, station);
                                Vector getStnAssign = BTrek.getDB().preQueryToVector(psStnAssignStr);
                                
                                boolean QtyAssignExist=false;
                                if(((numstn >= station) && (0 < station))||(BTrek.getBuf_Type().equals("UNLOAD")))
                                {
                                    //seema
                                    //get first seq
                                    if(BTrek.getBuf_Type().equals("UNLOAD"))
                                    {
                                        currentSeqVec.add(sequenceNo);
                                        currentStnVec.add(station);
                                        Vector QtyAssignVec = BTrek.getUnloadAssign().unloadAssignVec;
                                        //here loop and check if prodid,opcode,seqno,designcode is same get curAmt and outamt
                                        for(int l=0;l<QtyAssignVec.size();l++)
                                        {
                                             // QtyAssignExist=false
                                              Vector QtyAssignVecRow=(Vector)QtyAssignVec.elementAt(l); 
//                                            for(int m=0;m<QtyAssignVecRow.size();m++)
//                                            {
                                              String seqNo = QtyAssignVecRow.elementAt(0).toString();
                                              String opCode=QtyAssignVecRow.elementAt(1).toString();
                                              String prodId=QtyAssignVecRow.elementAt(2).toString();
                                              String stnId=QtyAssignVecRow.elementAt(3).toString();
                                              
                                              if(seqNo.equals(sequenceNo) && opCode.equals(opcode) && prodId.equals(prodIDValue) && stnId.equals(stationID))
                                              {
                                                 currentAmt=Integer.parseInt(QtyAssignVecRow.elementAt(4).toString());
                                                 outAmt=Integer.parseInt(QtyAssignVecRow.elementAt(5).toString());
                                                 QtyAssignExist=true;
                                                 break;
                                              } 
//                                             }
                                            
                                        }
                                      }
                                    //seema
                                    psStAssignInsQuery.setString(6, stationID); //stnid

                                    if(loadingTxt.getText().equals("Unloading..."))
                                    {
                                        psStAssignInsQuery.setString(7, "Y");
                                    }
                                    else if(loadingTxt.getText().equals("N")){
                                        psStAssignInsQuery.setString(7, "N");
                                    }
//                                    if(BTrek.getBuf_Type().equals("UNLOAD")){
//                                        psStAssignInsQuery.setString(8, prodAssignTable.getValueAt(j,7).toString());
//                                        psStAssignInsQuery.setString(9, prodAssignTable.getValueAt(j,6).toString());
//                                        if(k==5)
//                                            BTrek.getDB().preQueryToUpdateDB(psStAssignInsQuery);
//                                    }else{
                                        psStAssignInsQuery.setInt(8, currentAmt);//curAmt
                                        psStAssignInsQuery.setInt(9, outAmt);//OutAmt
                                     
                                        //update
                                        
                                        psUpdateStnAssignStr.setString(1, BTrek.getProductionLine()); //ProdLine;
                                        psUpdateStnAssignStr.setString(2, articleid); // DesignCode
                                        psUpdateStnAssignStr.setString(3, prodAssignTable.getValueAt(j,2).toString()); //opcode                              
                                        if(loadingTxt.getText().equals("Unloading..."))
                                        {
                                            psUpdateStnAssignStr.setString(4, "Y");
                                        }
                                        else if(loadingTxt.getText().equals("N")){
                                            psUpdateStnAssignStr.setString(4, "N");
                                        }   
//                                        psUpdateStnAssignStr.setInt(5, currentAmt);//curAmt
//                                        psUpdateStnAssignStr.setInt(6, outAmt);//OutAmt
                                        psUpdateStnAssignStr.setString(7, prodIDValue); // ProdID
                                        psUpdateStnAssignStr.setInt(8, ((Integer)prodAssignTable.getValueAt(j,1)).intValue()); //seqno
                                        psUpdateStnAssignStr.setString(9, stationID); //stnid       
                                      //update
                                        
                                        if(getStnAssign.size()<=0)
                                            BTrek.getDB().preQueryToUpdateDB(psStAssignInsQuery);
                                        else
                                        {
                                            if(!QtyAssignExist)
                                            {
//                                                currentAmt=Integer.parseInt(((Vector)getStnAssign.elementAt(0)).elementAt(9).toString());
                                                outAmt=Integer.parseInt(((Vector)getStnAssign.elementAt(0)).elementAt(10).toString());
                                            }
                                            currentAmt=Integer.parseInt(((Vector)getStnAssign.elementAt(0)).elementAt(9).toString());
                                            psUpdateStnAssignStr.setInt(5, currentAmt);//curAmt
                                            psUpdateStnAssignStr.setInt(6, outAmt);//OutAmt
                                            BTrek.getDB().preQueryToUpdateDB(psUpdateStnAssignStr);
                                            if(UnloadAssign.updatecuramt==true){
                                                  psupdatecuramtzero.setString(1, prodIDValue);
                                                  psupdatecuramtzero.setString(2, stationID);
                                                  BTrek.getDB().preQueryToUpdateDB(psupdatecuramtzero);
                                              }
                                        }
                                   // }
                                            
                                    //if(BTrek.getBuf_Type().equals("UNLOAD"))
                                    
                                        psupdateForstnassign.setString(1, stationID); 
                                        BTrek.getDB().preQueryToUpdateDB(psupdateForstnassign);
                                }
                                else
                                {
                                    JOptionPane.showMessageDialog(null,BTrek.getRBString("PAStnAssign")+ BTrek.getNumStation().toString(), BTrek.getRBString("Message"), 1); 
                                }
                            }
                            psupdatestnstoploading.setString(1, prodIDValue);
                            BTrek.getDB().preQueryToUpdateDB(psupdatestnstoploading);
                            
                        }
                        
                        
                            String currentStnStr="";
                            for(int s=0;s<currentStnVec.size();s++)
                            {
                                 if(s==currentStnVec.size()-1)
                                    currentStnStr+=currentStnVec.elementAt(s);
                                 else
                                    currentStnStr+=currentStnVec.elementAt(s)+",";

                            }
                            if(currentStnStr.isEmpty())
                                currentStnStr="0";

                            String deleteStnAssign="delete from StationAssign where prodid=? and SEQNO=? and  STATIONID not in("+currentStnStr+")";   

                            PreparedStatement psDeleteStnAssign=BTrek.getDB().getPreStat(deleteStnAssign);

                            psDeleteStnAssign.setString(1, prodIDValue);
                            psDeleteStnAssign.setString(2, sequenceNo);
                            BTrek.getDB().preQueryToUpdateDB(psDeleteStnAssign);
                        
                        
                        
                    }
                  //  currentStnVec
//                    String currentSeqStr="";
//                    for(int s=0;s<currentSeqVec.size();s++)
//                    {
//                         if(s==currentSeqVec.size()-1)
//                            currentSeqStr+=currentSeqVec.elementAt(s);
//                         else
//                            currentSeqStr+=currentSeqVec.elementAt(s)+",";
//                      
//                    }
                    
//                    String currentStnStr="";
//                    for(int s=0;s<currentStnVec.size();s++)
//                    {
//                         if(s==currentStnVec.size()-1)
//                            currentStnStr+=currentStnVec.elementAt(s);
//                         else
//                            currentStnStr+=currentStnVec.elementAt(s)+",";
//                      
//                    }
//                   
////                    String deleteStnAssign="delete from StationAssign where prodid=? and seqno not in("+currentSeqStr+")";
//                    
//                    String deleteStnAssign="delete from StationAssign where prodid=? and STATIONID not in("+currentStnStr+")";   
//                  
//                    PreparedStatement psDeleteStnAssign=BTrek.getDB().getPreStat(deleteStnAssign);
//                    
//                    psDeleteStnAssign.setString(1, prodIDValue);
//                    //psDeleteStnAssign.setString(2, currentSeqStr);
//                    BTrek.getDB().preQueryToUpdateDB(psDeleteStnAssign);
                    //delete stnassign where seq is earlier
                    BTrek.getUnloadAssign().unloadAssignVec= new Vector();
                }
	     }
            //Seema
            
          if(loadingTxt.getText().equals("Unloading..."))
          { 
            String prodAssign = "SELECT STATIONID FROM STATIONASSIGN WHERE PRODID=? and SEQNO=?";
//            String station = "SELECT CURDESIGNCODE FROM STATION WHERE STATIONID=?";
         //   String firstSeqStr="select MIN(seqno) from STATIONASSIGN where PRODID=?";

//use this query to check seqno
//select * from STATIONASSIGN where PRODID in(select CURDESIGNCODE from STATION where STATIONID=1) 
//and CURLOADING='Y' and SEQNO in(select MIN(seqno) from STATIONASSIGN where PRODID 
//in(select CURDESIGNCODE from STATION where STATIONID=1)) and STATIONID=1
            
            String station = "select * from STATIONASSIGN where PRODID in(select CURDESIGNCODE from STATION where STATIONID=?) and CURLOADING='Y' and STATIONID=?";
            String updateStation = "Update station set CURDESIGNCODE=?,LOADSTATION=? where STATIONID=?";
            String updateCurDesignCode = "update station set CURDESIGNCODE='',LOADSTATION='N' where CURDESIGNCODE=?";
            
            PreparedStatement psProdAssign=BTrek.getDB().getPreStat(prodAssign);
            PreparedStatement psStation=BTrek.getDB().getPreStat(station);
            PreparedStatement psUpdateStation=BTrek.getDB().getPreStat(updateStation);
       //     PreparedStatement psFirstSeqStr=BTrek.getDB().getPreStat(firstSeqStr);
            
            PreparedStatement psUpdateCurDesignCode=BTrek.getDB().getPreStat(updateCurDesignCode);
            psUpdateCurDesignCode.setString(1, prodIDValue);
            BTrek.getDB().preQueryToUpdateDB(psUpdateCurDesignCode);
            
            psFirstSeqStr.setString(1, prodIDValue);
            Vector getFirstSeq = BTrek.getDB().preQueryToVector(psFirstSeqStr);
            if(getFirstSeq.elementAt(0)!=null)
            {
                int firstSeq = Integer.parseInt(getFirstSeq.elementAt(0).toString());

                psProdAssign.setString(1, prodIDValue);
                psProdAssign.setInt(2, firstSeq);
                Vector getStationAssign = BTrek.getDB().preQueryToVector(psProdAssign);

                for(int i=0;i<getStationAssign.size();i++)
                {
                   psStation.setString(1, getStationAssign.elementAt(i).toString());
                 // psStation.setInt(2, firstSeq);
                   psStation.setString(2, getStationAssign.elementAt(i).toString());

                   Vector getStation = BTrek.getDB().preQueryToVector(psStation);  
                   //String curDesignCode=getStation.elementAt(0).toString();

                    if(getStation.size()<=0)
                  // if(curDesignCode.toString().isEmpty())
                   {
                       psUpdateStation.setString(1, prodIDValue);
                       psUpdateStation.setString(2, "Y");
                       psUpdateStation.setString(3, getStationAssign.elementAt(i).toString());
                       BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                   }
                }
            }
            //boolean isFound; 
           } 
            //Seema
            // -- reset the GUI --
            setFormEditable(false);
            setViewButtonEnabled(true);
            prodTable.setEnabled(true);
            // -- redisplay station assign
            displayProdAssign();
            setLoadAssignInfo();
            displayProd();

            if(viewSingleIconButton.isSelected())
            {
                copyAssignButton.setEnabled(true);
                clearButton.setEnabled(true);
                combineAssignButton.setEnabled(true);
            }
            else 
            {
                copyAssignButton.setEnabled(false);
                combineAssignButton.setEnabled(false);
            }
            pasteAssignButton.setEnabled(false);
            copyAssignButton.setEnabled(true);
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
            JOptionPane.showMessageDialog(null, "ProdAssign: saveAction()\n"+ex2, BTrek.getRBString("Message"), 1);
        }
       // BTrek.gettcpclient().sendData("stationassign!");
    }

    private void clearForm()
    {
        try 
        {
            //clear the input in the station assign
            
            for(int i=0; i < prodAssignTable.getRowCount(); i++)
            {
                for(int j=6; j < prodAssignTable.getColumnCount(); j++)
                {
                    prodAssignTable.setValueAt("", i,j);
                }
            }
            String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }
           
            String combinesize="";
                if(setid==""&&setsize=="")
                {
                    combinesize= articlesize;
                }
                else
                {
                    combinesize=setid+setsize+articlesize+articleid+designid;
                    //combinesize= setIDTxt.getText()+setsizeTxt.getText()+sizeTxt.getText()+designCodeTxt.getText()+dsnTxt.getText();
                }
                String prodid =  MOTxt.getText()+color+ combinesize;//sizeTxt.getText();
            psStAssignDelQuery.setString(1, BTrek.getProductionLine());
            psStAssignDelQuery.setString(2, prodid);
            BTrek.getDB().preQueryToUpdateDB(psStAssignDelQuery);
        } 
        catch (SQLException ex)
        {
            Logger.getLogger(ProdAssign.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void stationstatus()
    {
//    try {
            overloadstntxt.setText("");
            QCstntxt.setText("");
            BSTNtxt.setText("");
            inpsectionstntxt.setText("");
            String OLStn="",QCStn="",BStn="";
//            String OLstn1="",OLstn2="";
//            String QCstn1="",QCstn2="";
//            String Bstn1="",Bstn2="",Bstn3="",Bstn4="",Bstn5="",Bstn6="",Bstn7="",Bstn8="",Istn="";
         /*   
            String OL_productionline = "SELECT OLSTN1, OLSTN2, OLSTN3, OLSTN4 , QCSTN1, QCSTN2, QCSTN3, QCSTN4, "
            + "BSTN1, BSTN2, BSTN3, BSTN4, BSTN5, BSTN6, BSTN7, BSTN8, INSPECTSTN "
            + "FROM PRODUCTIONLINE WHERE PRODLINE=? "; 
            
            PreparedStatement psOL_productionline;
            
            psOL_productionline=BTrek.getDB().getPreStat(OL_productionline);
            psOL_productionline.setString(1, BTrek.getProductionLine());
            Vector OL_Vector = BTrek.getDB().preQueryToVector(psOL_productionline);
            
           
         /*   
            for(int i=0; i<OL_Vector.size();i++)
            {
                Vector row = (Vector)OL_Vector.elementAt(i);
                OLstn1 = row.elementAt(0).toString();
                OLstn2 = row.elementAt(1).toString();
                OLstn3 = row.elementAt(2).toString();
                OLstn4 = row.elementAt(3).toString();
                QCstn1 = row.elementAt(4).toString();
                QCstn2 = row.elementAt(5).toString();
                QCstn3 = row.elementAt(6).toString();
                QCstn4 = row.elementAt(7).toString();
                Bstn1 = row.elementAt(8).toString();
                Bstn2 = row.elementAt(9).toString();
                Bstn3 = row.elementAt(10).toString();
                Bstn4 = row.elementAt(11).toString();
                Bstn5 = row.elementAt(12).toString();
                Bstn6 = row.elementAt(13).toString();
                Bstn7 = row.elementAt(14).toString();
                Bstn8 = row.elementAt(15).toString();
                Istn = row.elementAt(16).toString();
            }*/
//            if(OLstn1.equals("-1")){
//                 OLstn1=",-1";
//            }
//            if(QCstn1.equals("-1")){
//                 QCstn1=",-1";
//            }
//            if(Bstn1.equals("0")){
//                Bstn1=",0";
//            }
            if("0".equals(String.valueOf(BTrek.getINSPECTSTN()))) {
                inpsectionstntxt.setText("");
            }else{
                inpsectionstntxt.setText(String.valueOf(BTrek.getINSPECTSTN()));
            }
           
            OLStn = String.valueOf(BTrek.getOLStn1())+","+String.valueOf(BTrek.getOLStn2());
            QCStn = String.valueOf(BTrek.getQCStation1())+","+String.valueOf(BTrek.getQCStation2());
            BStn = String.valueOf(BTrek.getBStn1())+","+String.valueOf(BTrek.getBStn2())+","+String.valueOf(BTrek.getBStn3())+","+String.valueOf(BTrek.getBStn4())+","+
                    String.valueOf(BTrek.getBStn5())+","+String.valueOf(BTrek.getBStn6())+","+String.valueOf(BTrek.getBStn7())+","+String.valueOf(BTrek.getBStn8());
            String[] tokens_OL = OLStn.split(",-1");
            for(int i=0;i<tokens_OL.length;i++){
                overloadstntxt.setText(tokens_OL[i]);
            }
            String[] tokens_QC = QCStn.split(",-1");
            for(int i=0;i<tokens_QC.length;i++){
                QCstntxt.setText(tokens_QC[i]);
            }
            String[] tokens_BSTN = BStn.split(",0");
            for(int i=0;i<tokens_BSTN.length;i++){
                BSTNtxt.setText(tokens_BSTN[i]);
            }
            if(overloadstntxt.getText().equals("-1")){
                overloadstntxt.setText("");
            }
            if(QCstntxt.getText().equals("-1")){
                QCstntxt.setText("");
            }
            if(BSTNtxt.getText().equals("0")){
                BSTNtxt.setText("");
            }
    }
    
//    public class EnableWrapperTableCellRenderer implements TableCellRenderer {
//     
//    TableCellRenderer delegate;
//     
//    public EnableWrapperTableCellRenderer( TableCellRenderer delegate ) {
//        this.delegate = delegate;
//    }
//     
//    public Component getTableCellRendererComponent( JTable table, 
//            Object value, boolean isSelected, boolean hasFocus, 
//            int row, int column) {
//        Component c = delegate.getTableCellRendererComponent( table,
//                value, isSelected, hasFocus, row, column );
//        c.setEnabled( table.isCellEditable( row, column ) );
//        return c;
//    }
//}
    
        public class MyCellRenderer extends javax.swing.table.DefaultTableCellRenderer {

        public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, java.lang.Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            final java.awt.Component cellComponent = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            Object val = table.getValueAt(row, 1);
            
            String sval = val.toString();
           // sval = sval.replaceAll(":", "");
            int ival = Integer.parseInt(sval);
            
            for(int s=0;s<globalStnAssignVec.size();s++)
            {
                if(globalStnAssignVec.elementAt(s).equals(sval))
                {
                  cellComponent.setForeground(Color.black);
                  cellComponent.setBackground(Color.red);

                } else {
                    cellComponent.setBackground(Color.white);
                    cellComponent.setForeground(Color.black);
                }
                if (isSelected) {
                    cellComponent.setForeground(table.getSelectionForeground());
                    cellComponent.setBackground(table.getSelectionBackground());
                }  
            }
            
            
//            if (ival == 100000) {
//                cellComponent.setForeground(Color.black);
//                cellComponent.setBackground(Color.red);
//
//            } else {
//                cellComponent.setBackground(Color.white);
//                cellComponent.setForeground(Color.black);
//            }
//            if (isSelected) {
//                cellComponent.setForeground(table.getSelectionForeground());
//                cellComponent.setBackground(table.getSelectionBackground());
//            }

            return cellComponent;

        }

    }
    /*******************************************
     * other methods
     *******************************************/
    public void showFrame()
    {
        setFormEditable(false);
        setViewButtonEnabled(true);
        prodTable.setEnabled(true);

        stationstatus();
        searchDesignTxt.setText("");        
        //reset to refresh tables
        displayProd();
        viewAllIconButton.doClick();

        setFormEditable(false);
        clearButton.setEnabled(false);
        //Export            
        exportButton.setEnabled(false);
//        if(BTrek.getBuf_Type().equals("UNLOAD")){
//            addStationButton.setEnabled(false);
//            removeStationButton.setEnabled(false);
//        }
    }
    
    public void refreshShowFrame(){
        searchDesignTxt.setText("");
        redisplayAllProd();
    }

    public void refreshNUpdate(){
        displayProdAssign(); //refresh display
        assignButton.doClick();
        //added start Fiza - 141221
        if(BTrek.getBuf_Type().equals("UNLOAD"))
            saveUnloadAction();
        else if (BTrek.getBuf_Type().equals("BUFFER")) //Fiza 161221
            saveBufferAction();
        else if (BTrek.getBuf_Type().equals("MULTI")) //Fiza 030322
            saveUnloadAction();
        else
            saveAction();
        //added end Fiza - 141221
    }

    public String prodInfo()
    {
            String articleid=designCodeTxt.getText();
            String color=colorTxt.getText();
            String articlesize=sizeTxt.getText();
            String setid=setIDTxt.getText();
            String setsize=setsizeTxt.getText();
            String designid=dsnTxt.getText();
            
            String temp="";
            temp=GetID("ArticleID",designCodeTxt.getText());
            
            if(temp!="")
            {
                articleid=temp;
            }            
            temp=GetID("Color",colorTxt.getText());
            if(temp!="")
            {
                color=temp;
            }
            temp=GetID("ArticleSize",sizeTxt.getText());
            if(temp!="")
            {
                articlesize=temp;
            }
            temp=GetID("SetID",setIDTxt.getText());
            if(temp!="")
            {
                setid=temp;
            }
            temp=GetID("SetSize",setsizeTxt.getText());
            if(temp!="")
            {
                setsize=temp;
            }
            temp=GetID("DesignID",dsnTxt.getText());
            if(temp!="")
            {
                designid=temp;
            }
        return BTrek.getRBString("MONo")+": "+MOTxt.getText()+"    "+
        BTrek.getRBString("MODesignCode")+": "+articleid + 
        "  "+designDescTxt.getText()+ "\n" +
        BTrek.getRBString("CSDBColor")+": "+color+"    "+
        BTrek.getRBString("CSDBSize")+": "+articlesize+"    "+
        BTrek.getRBString("NPOrderQty")+": "+orderQtyTxt.getText()+"    "+
        BTrek.getRBString("SDBCodeShort")+": "+setid+"    "+
        BTrek.getRBString("SsizeDBCodeShort")+": "+setsize+"    "+ 
        BTrek.getRBString("PAQty")+": "+qtyTxt.getText();
    }

    public Vector getTableData()
    {
        Vector rtnVec = new Vector();
        for(int i=0; i < prodAssignTable.getRowCount(); i++)
        {
            Vector newRow = new Vector();
            String stationNum = "";
            for(int j=0; j < prodAssignTable.getColumnCount(); j++)
            {
                String curValue = prodAssignTable.getValueAt(i,j).toString();
                
                if((!(curValue.trim().equals("")))||(j==0))
                {
                    if(j == 6){  //store 1st station number
                            stationNum = curValue;
                    }
                    else if(j > 6){ //store other station number
                            stationNum = stationNum+","+curValue;
                            if(j == (prodAssignTable.getColumnCount()-1 ))
                                newRow.add(stationNum);
                    }
                    else if(j == (prodAssignTable.getColumnCount()-1 )){ //complete station storage if the last column is reached
                            newRow.add(stationNum);
                    }
                    else{  //store first 5 information (seq, opcode, opdesc, pcsrate, SAM)
                            newRow.add(prodAssignTable.getValueAt(i,j));
                    }
                }
                else
                {
                    newRow.add(stationNum); //complete station storage if there is no more station
                    break;
                }
            }
            rtnVec.add(newRow);			
        }
        return rtnVec;
    }
        
//GreenColorhighlight
class Greencolorhighlight
 extends DefaultTableCellRenderer {
    Vector redRowVec,columnVec;
    JTextField sampleTxt = new JTextField();
    String strvalue;
    //Font b;
    public Greencolorhighlight(Vector redRow,Vector colVec){
        super();
        redRowVec = redRow;
        columnVec=colVec;
    }

    public Greencolorhighlight(Vector redRow, int alignment,Vector colVec) {
        super();
        this.setHorizontalAlignment(alignment);
        redRowVec = redRow;
        columnVec=colVec;
    }
    
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,boolean hasFocus,int row,int column) 
    {
        Component cell =super.getTableCellRendererComponent(table,value,isSelected, hasFocus,row, column);
       
        strvalue = value.toString();
        if(isSelected)
        {		
            if((rowExist(row))&&(colExist(column))){
                cell.setForeground(Color.GREEN);
            }
            else{
                cell.setForeground(sampleTxt.getForeground());
            }
        }
        else
        {
            if((rowExist(row))&&(colExist(column))){
                cell.setForeground(Color.BLACK);
                cell.setBackground(Color.GREEN);
            }
            else{
                cell.setForeground(Color.BLACK);
                cell.setBackground(Color.WHITE);
            }				
        }
       return cell;
   }
    
    private boolean rowExist(int row)
    {
        try{
            for(int i=0; i < redRowVec.size(); i++){
                int curValue = Integer.parseInt(redRowVec.elementAt(i).toString());
                if(curValue == row){
                    return true;
                }
            }
        } catch (Exception ex){
            System.out.println("RedRowRenderer: "+ex);
        }
        return false;
    }
    
    private boolean colExist(int col){
        try{
            for(int i=0; i < columnVec.size(); i++){
                int curValue = Integer.parseInt(columnVec.elementAt(i).toString());
                if(curValue == col){
                    return true;
                }
            }
        } catch (Exception ex){
            System.out.println("RedRowRenderer: "+ex);
        }
        return false;
       }
    
    }//end class

//GreenWriteColorhighlight
class GreenWriteColorhighlight
 extends DefaultTableCellRenderer {
    Vector redRowVec,columnVec;
    JTextField sampleTxt = new JTextField();
    String strvalue;
    public GreenWriteColorhighlight(Vector redRow,Vector colVec){
        super();
        redRowVec = redRow;
        columnVec=colVec;
    }

    public GreenWriteColorhighlight(Vector redRow, int alignment,Vector colVec) 
    {
        super();
        this.setHorizontalAlignment(alignment);
        redRowVec = redRow;
        columnVec=colVec;
    }
    
    public Component getTableCellRendererComponent(JTable table,Object value, boolean isSelected,boolean hasFocus,int row,int column) 
    {
         Component cell = super.getTableCellRendererComponent(table,value,isSelected, hasFocus,row, column);
         strvalue = value.toString();
         
         if(5<=column) 
         {     
            if(isSelected)
            {		
                if((rowExist(row))&&(colExist(column))){
                    cell.setForeground(Color.GREEN);
                }
                else{
                    cell.setForeground(sampleTxt.getForeground());
                }
            }
            else
            {
                if((rowExist(row))&&(colExist(column))){
                   cell.setForeground(Color.BLACK);
                   cell.setBackground(Color.GREEN);
                }
                else{
                    cell.setForeground(Color.BLACK);
                    cell.setBackground(Color.lightGray);
                }				
            }
         }
         else{
             cell.setForeground(sampleTxt.getForeground());
             cell.setBackground(Color.WHITE);
         }
        return cell;
    }
    
    private boolean rowExist(int row)
    {
        try
        {
            for(int i=0; i < redRowVec.size(); i++){
                int curValue = Integer.parseInt(redRowVec.elementAt(i).toString());
                if(curValue == row){
                    return true;
                }
            }
        } catch (Exception ex){
            System.out.println("RedRowRenderer: "+ex);
        }
        return false;
    }
    
    private boolean colExist(int col)
    {
        try
        {
            for(int i=6; i < columnVec.size(); i++)
            {
                int curValue = Integer.parseInt(columnVec.elementAt(i).toString());
                if(curValue == col)
                {
                    return true;
                }
            }
        } 
        catch (Exception ex)
        {
            System.out.println("RedRowRenderer: "+ex);
        }
        return false;
    }  
    
  }//end class

class Task implements Callable<String> {
    @Override
    public String call() throws Exception {
        while (!Thread.interrupted()) {
             Vector remoteLoadingVec = BTrek.getDB().preQueryToVector(psLoadingStr);
    // Do your long running task here.
        }
        //Thread.sleep(4000); // Just to demo a long running task of 4 seconds.
        return "Ready!";
    }
}
}
