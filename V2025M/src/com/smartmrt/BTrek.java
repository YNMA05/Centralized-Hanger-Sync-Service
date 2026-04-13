// $Id: BTrek.java,v 1.12 2006/04/03 09:49:00 Singapore Machinery Exp $
// test by Singapore Machinery
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 6, 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software
 *********************************************************/
package com.smartmrt;
  
import com.smartmrt.main.views.*;
import com.smartmrt.main.setup.*;
import com.smartmrt.main.security.*;
import com.smartmrt.main.database.*;
import com.smartmrt.main.help.*;
import com.smartmrt.utils.*;
import com.smartmrt.cuttingRm.*;
import com.smartmrt.production.*;
import com.smartmrt.production.realtime.*;
import com.smartmrt.skill.*;
import com.smartmrt.inspection.*;
import com.smartmrt.QC.*;
import com.smartmrt.payroll.*;
import com.smartmrt.tool.*;
import com.smartmrt.help.*;
import FTsafe.Rockey4nd.*;
//import com.smartmrt.connection.commport.SerialConnection;
import com.smartmrt.connection.client.FrontendClient;
import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.border.*;
import java.util.Vector;
import java.util.StringTokenizer;
import java.util.Locale;
import java.util.ResourceBundle;
import com.jgoodies.swing.convenience.*;
import com.jgoodies.splash.Splash;
import com.jgoodies.looks.plastic.*;
import com.jgoodies.looks.plastic.theme.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.smartmrt.connection.client.tcpClient;
import com.smartmrt.connection.client.tcpServer;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.*;
import java.awt.Graphics2D;
import java.awt.SplashScreen;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimerTask;
import java.util.Timer;
import java.io.FileWriter;   // Import the FileWriter class
import java.time.format.DateTimeFormatter;  
import java.time.LocalDateTime;  
import java.nio.file.*;
import java.io.PrintWriter;
public class BTrek {
    /*************************
     * Global variables
     * some will be initialised from the file:
     * "globalsetting.mrt"
     *************************/
    //image file path    
    public final static int MAXCOUNT = 200; // maximumn count for concurrent production combination
    private static String ICON_IMAGE_ROOT = "images/icons/";
    private static String DESIGN_IMAGE_ROOT = "images/design/";
    private static String EMP_IMAGE_ROOT = "images/employee/";
    private static String DB_BKUP_PATH = "C:/Program Files/SMCPL/BTrekData/";
    private static boolean AUTO_BACKUP = true;
    private static String COMPORT;
    private static String ACTIVATION_KEY;
    private static String IPADDRESS = "";
    private static String IPADDRESS2 = "127.0.0.2";
    private static String PRODUCTION_LINE = "-1";
    private static int INSPECTSTN;
    private static String Lpcsrate,LTpay;
    private static String NUMBER_OF_STATION;
    private static char CALCULATION_CODE; //PIECERATE = P; STANDARDTIME = S;
    private static double BASIC_PAY;
    private static int SHIFT_TIME_MIN,backuptimer;
    private static String WAGE_CALC_CODE = "EXACT";  //AVG or EXACT  -- by average time spending or exact time
    public static final char PIECE_RATE = 'P';
    public static final char STANDARD_TIME = 'S';
    public static int runwithdongleflag=0;
    public static String FACTORY_NAME;
    public static String FACTORY_ADDR;
    
    public static int PcsRateDecPlace;
    public static int SAMDecPlace;
    public static int MoneyDecPlace;
    public static int PayRateDecPlace;
    private static String INETADDRESS="";
    private static String HOSTNAME="";
    public static int QC_STATION1;
    public static int QC_STATION2;
    public static int QC_STATION3; //Yuha 09 04 24
    public static int QC_STATION4;
    public static int OL_STATION_1;
    public static int OL_STATION_2;
//    public static int OL_STATION_3;
//    public static int OL_STATION_4;
    public static String OL_STATION_1_TYPE;
    public static String OL_STATION_2_TYPE;
//    public static String OL_STATION_3_TYPE;
//    public static String OL_STATION_4_TYPE;
    
    public static int B_STATION_1;
    public static int B_STATION_2;
    public static int B_STATION_3;
    public static int B_STATION_4;
    public static int B_STATION_5;
    public static int B_STATION_6;
    public static int B_STATION_7;
    public static int B_STATION_8; 
    public static int B_STATION_9; //Fiza 301025 add Bridge
    public static int B_STATION_10;
    public static int B_STATION_11;
    public static int B_STATION_12;
    public static int B_STATION_13;
    public static int B_STATION_14;
    public static int B_STATION_15;
    public static int B_STATION_16;
    public static int B_STATION_17;
    public static int B_STATION_18; 
    public static int B_STATION_19; //Yuha 07 04 add Bridge
    public static int B_STATION_20;
    public static String IP_STATION_1;
    public static String IP_STATION_2;
    public static String IP_STATION_3;
    public static String IP_STATION_4;
    public static String IP_STATION_5;
    public static String IP_STATION_6;
    public static String IP_STATION_7;
    public static String IP_STATION_8;
    public static String IP_STATION_9; //Fiza 301025 add Bridge
    public static String IP_STATION_10;
    public static String IP_STATION_11;
    public static String IP_STATION_12;
    public static String IP_STATION_13;
    public static String IP_STATION_14;
    public static String IP_STATION_15;
    public static String IP_STATION_16;
    public static String IP_STATION_17;
    public static String IP_STATION_18;
    public static String IP_STATION_19; //Yuha 07 04 add Bridge
    public static String IP_STATION_20;
    public static String ExpireTMonth;//ExpireTDay
    public static String ExpireTDay;
    public static String Out_buffstns, In_buffstns, Return_buffstns, Loop_buffstns, Load_unload_stns,Buf_Type;
    public static Vector BridgeIPVector = new Vector();
    public static Vector BridgeVector = new Vector();
    public static Vector NoEmpStnVector=new Vector();
    public static boolean SetupType_Normal= true;
    public static boolean SetupType_Bridge= true;
    public static boolean SetupType_Buffer= true;
    public static String bridgeStr="";
    static String URL="";
    static String User="";
    static String Pass="";
     public static long scr_dayleft;
    /**************************
     * Global class instances
     **************************/
    
    static public Locale BTrekLocale;
    static public ResourceBundle BTrekRB;
    
    static GlobalSetup newSetup = null;
    static FrontendClient fc;
//    static SerialConnection sc;
    static DecimalConvert SetDecimal;
    static MainFrame main_frame;
    
    static SMRTMenuBar menuBar;
    static SMRTToolBar toolBar;
    static SMRTStatusBar statusBar;
    static JPanel contentPane;
    static Loader loaderPane;
    static Splash_loader Splash_loaderPane;
    
    /* Database connection Interface */
    static DBInterface DB_Access;
    static MASTERDBInterface MASTERDB_Access;
    
    /* Menu 1 - setup */
    static com.smartmrt.main.security.MainLogin loginframe;
    static com.smartmrt.main.security.setuponline setuploginframe;
    static GlobalSetup globalsetupframe;
    static WorkShift wkshiftframe;
//    static Breaktime breaktimetframe;
    static UserAccount useraccframe;
    static ExportEWLFrame exportewlInstance;
    
    static RemoteDesignSeqFrame RemoteDesignSeqInstance; 
    static ImportFrame importInstance;
    static RemovePREV_EWL removeprevewlInstance;
    
    /* Menu 2 - Database */
    static MainCode maincodeframe;
    static MachineCode machineframe;
    static OperationCode opcodeframe;
    static DesignCode designframe;
    static ModDesignSeq designSeqFrame;
    static ColorSize csframe;
    static SizeDB sframe;
    static SMCColorChooser colorChooserframe;
    static EmployeeCode empframe;
    static SetDB setDBframe;
    static SetSize setsizeframe;
    static ProcessID setprocessframe;
    static Construction setConstructionframe;//setprocessframe
    static BlendID blendIDframe; //blendIDframe loomframe Jaquardframe finishWidthframe DSNnameframe Contractorframe
    static LOOM loomframe;
    static Jaquard Jaquardframe;
    static FinishWidth finishWidthframe;
    static DSNname DSNnameframe;
    static Contractor Contractorframe;
    static Motor motorframe;
    static Motoroff motoroffframe;
    static OffDay holidayframe;
    static Pay payframe;
    static HideOffDay hideDayframe;
    static tcpServer tcpserver;
    static tcpClient tcpclient;
    static PDFReport refresh;
    static CheckingSecuritykey chk_Sec_key; //dongle
    static ExportImportempdata export_import_empdata;
    
    
    /* Menu 3 - MO */
    static MO moframe;
    static OpenMO openmoframe;
    static EditMO editmoframe;
    
    
//    static CO coframe;
//    static COSummary coSumframe;
//    static BundleReg regframe;
//    static BundlePrintQueue bundleprintqueueframe;
    
    /* Menu 4 Planner */
    static ProdPlanner ProdPlannerframe;
    
    /* Menu 5 production */
    static ProdCentralize prodcentralizeframe;  //Yuha 09 01 2026
   // static ProdCentralizeEmp prodcentralizeempframe;
    static EmployeeLog emplogframe;
    static NewProd newprodframe;
    static ProdAssign prodassignframe;
   // static UnloadStnAssign unprodassignframe;
    static ProdBalance prodbalanceframe;
    static ProdThruPut prodthruputframe;
    //static CentralizeReport centralizeReframe;
    static OpProdSummary opprodsummaryframe;
    static EveryHourProd everyhrprdframe;
    static EveryHourProdReport everyhrprdReportframe;
    static EveryHourEmpProd everyHrEmpProdFrame;
    static EveryHourEmpProdReport everyHrEmpProdReportFrame;
    static ProdOpEff prodopeffframe;
    static ProdCompletion prodcompletionframe;
    static ProdRestoreComp prodrestorecompframe;
    static MOProdReport moprodreportframe;
    static UnloadAssign unloadAssignframe;
//    static TicketNoInsp ticketNoReportframe;
    
    
    /* Menu 6 Skill */
    static OperationSkill operationSkillframe;
    static EmployeeSkill employeeSkillframe;
    
    /* Menu 7 Inspection*/
    static TrackBundle trackBundleframe;
    static EmpInsp empInspframe;
    static clearHangerData clrHgrframe; //150822 Fiza - Clear Hanger
//    static TicketNoInsp ticketNoInspframe;
    static AllStationStatus allStationStatusframe;
    static StationStatusByProduction stationStatusByProductionframe;
    static BufferStationStatus bufferStationStatusframe;
    
    /* Menu 8 QC */
    
//    static GeneralReject generalRejectframe;
    static QCRejectDb rejectFrame;
//    static DefectEntry defectentryframe;
//    static NewReworkBundle newreworkbundleframe;
    static QCReport qcreportframe;
    static QCEmpReport qcempreportframe;
    
    /* Menu 9 Payroll */
    static Payroll payrollframe;
    static ExportSalaryReportFrame exportSalaryReportInstance;
    
    /* Menu 10 Edit */
    static ProdEdit prodeditframe;
    static CurProdEdit curprodeditframe;
    
    /* Menu 11 tool */
    static ChangeBundle changebundleframe;
    static QtyLotAssign qtyLotAssignframe;
    
    /* Menu 12 load */
//    static CreateNewBundle createnewbundleframe;
    static CreateNewHanger createnewhangerframe;
    static CreateHangerCard createhangercardframe;
//    static TXBundle2Hanger txbundle2hangerframe;
    static ViewLoadHanger viewloadhangerframe;
    static ViewLoadBundle viewloadbundleframe;
    
    /* Menu 13 help */
    static HelpMenu helpmenuframe;
    static HelpTerm helptermframe;
    static AbtMenu abtmenuframe;
    
    /* Randoms */
    static short[] handle=new short[1];
    static int[] lp1=new int[1];
    static int[] lp2=new int[2];
    static short[] p1=new short[2];
    static short[] p2=new short[1];
    static short[] p3=new short[1];
    static short[] p4=new short[1];
    static byte[]  buffer=new byte[1024];
    static short retval;
    static short[]	rc= new short[4];
    //    static ChkThread currentChkThread;
    static String pe0;
    static String pe1;
    static String pe2;
    static String pe3;
    static short checkF = 0;
    
    
    /* used in activation key prompt pane */
    public static JFrame activationKeyFrame;
    static JTextField actKeyTxt;
    static boolean KeyFoundFlag = false;
    public static boolean starttimerflag=false;
		public static Object getmasterDB() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }								
    
    
    String SDeclength = "SELECT LPIECERATE FROM DECLENGTH WHERE PRODLINE=? ";
    static PreparedStatement psSDeclength;
    /***************************************
     * intialise the Global variables
     ***************************************/
    static void initialise_global() throws Exception {
        // -------- set the look and feel of the GUI ------------
        
        //Make sure we have nice window decorations.
        PlasticLookAndFeel.setMyCurrentTheme(new ExperienceBlueDefaultFont());
        UIManager.setLookAndFeel(new PlasticXPLookAndFeel());
        
        UIManager.getDefaults().put("ComboBox.disabledForeground",
                Color.BLACK);
        
        System.out.println("\nInitialising the Global variables\n");
        
        //load the global image path
        loadImagePathNLang();
        loadSmartMRTSetting();
       
        try {
//            String globalQuery = "SELECT ProdLine, SystemType, TotalNumStation, BasicPay, STDShiftTime, PayCalcType, QCStn1, QCStn2,  OLStn1, OLStn2, OLStn1Type, OLStn2Type,  "+        
//            "INSPECTSTN FROM SETUP WHERE IPAddress='"+IPADDRESS+"' ";
            
            String globalQuery = "SELECT ProdLine, SystemType, TotalNumStation, BasicPay, STDShiftTime, PayCalcType, QCStn1, QCStn2,  OLStn1, OLStn2, OLStn1Type, OLStn2Type,INSPECTSTN, QCStn3, QCStn4 FROM SETUP";
            
            Vector globalVarVector = null;
            globalVarVector = getDB().queryToVector(globalQuery);
            if(globalVarVector.size() > 0){
                Vector varVec = (Vector)globalVarVector.elementAt(0);
                
                PRODUCTION_LINE = varVec.elementAt(0).toString().trim();
                CALCULATION_CODE = varVec.elementAt(1).toString().charAt(0);
                NUMBER_OF_STATION = varVec.elementAt(2).toString();
                BASIC_PAY = Double.parseDouble(varVec.elementAt(3).toString());
                SHIFT_TIME_MIN = Integer.parseInt(varVec.elementAt(4).toString());

                QC_STATION1 = Integer.parseInt(varVec.elementAt(6).toString());
                QC_STATION2 = Integer.parseInt(varVec.elementAt(7).toString());
                
                OL_STATION_1 = Integer.parseInt(varVec.elementAt(8).toString());
                OL_STATION_2 = Integer.parseInt(varVec.elementAt(9).toString());
                
                OL_STATION_1_TYPE = varVec.elementAt(10).toString();
                OL_STATION_2_TYPE = varVec.elementAt(11).toString();
                System.out.println("varVec: "+ varVec);
                //Default to be exact now.
                WAGE_CALC_CODE = "EXACT";
                INSPECTSTN = Integer.parseInt(varVec.elementAt(12).toString());
                
                QC_STATION3 = Integer.parseInt(varVec.elementAt(13).toString());  //Yuha  09 04 
                QC_STATION4 = Integer.parseInt(varVec.elementAt(14).toString());
                varVec.clear();
                varVec = null;
                bridgeinfo();
                
             //   String bridgeStnStr = "select IP_NAME from BRIDGESTNID where BRIDGESTNID!=0 and IP_NAME!='000.000.000.000'";
//                Vector BridgeIPVector = null;
 //               BridgeIPVector = getDB().queryToVector(bridgeStnStr);
                
                System.out.println("\n******** Load Global variables ************"+
                        "\nPRODUCTION_LINE: "+PRODUCTION_LINE+
                        "\nNUMBER_OF_STATION: "+NUMBER_OF_STATION+
                        "\nCALCULATION_CODE: "+CALCULATION_CODE+
                        "\nBASICPAY: "+BASIC_PAY+
                        "\nSHIFT_TIME_MIN: "+SHIFT_TIME_MIN+
                        "\nWAGE_CALC_CODE: "+WAGE_CALC_CODE+"\n"+
                        "*******************************************\n");

            } else{
                //call the global setup GUI
                System.out.println("Call Global Setup!\n");
                newSetup = new GlobalSetup();
            }
            
        } catch (Exception ex){
            System.out.println(ex);
            System.out.println ("BTRek_initial_global");
        }
    }
    /***************************************
     * retrive the Global variables
     ***************************************/
    public static void bridgeinfo(){
        try {
            NoEmpStnVector=new Vector();
            String sel_Bridgestn = "SELECT * FROM BRIDGESTNID ";
           // Vector BridgeVector = null;
            BridgeVector = getDB().queryToVector(sel_Bridgestn);
            if(BridgeVector.size() > 0){
                B_STATION_1 = Integer.parseInt(((Vector)BridgeVector.elementAt(0)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_1));
                B_STATION_2 = Integer.parseInt(((Vector)BridgeVector.elementAt(1)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_2));
                B_STATION_3 = Integer.parseInt(((Vector)BridgeVector.elementAt(2)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_3));
                B_STATION_4 = Integer.parseInt(((Vector)BridgeVector.elementAt(3)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_4));
                B_STATION_5 = Integer.parseInt(((Vector)BridgeVector.elementAt(4)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_5));
                B_STATION_6 = Integer.parseInt(((Vector)BridgeVector.elementAt(5)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_6));
                B_STATION_7 = Integer.parseInt(((Vector)BridgeVector.elementAt(6)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_7));
                B_STATION_8 = Integer.parseInt(((Vector)BridgeVector.elementAt(7)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_8));
                B_STATION_9 = Integer.parseInt(((Vector)BridgeVector.elementAt(8)).elementAt(0).toString()); //Fiza 301025 add Bridge
                UpdateStation("Bridge",Integer.toString(B_STATION_9));
                B_STATION_10 = Integer.parseInt(((Vector)BridgeVector.elementAt(9)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_10));
                B_STATION_11 = Integer.parseInt(((Vector)BridgeVector.elementAt(10)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_11));
                B_STATION_12 = Integer.parseInt(((Vector)BridgeVector.elementAt(11)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_12));
                B_STATION_13 = Integer.parseInt(((Vector)BridgeVector.elementAt(12)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_13));
                B_STATION_14 = Integer.parseInt(((Vector)BridgeVector.elementAt(13)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_14));
                B_STATION_15 = Integer.parseInt(((Vector)BridgeVector.elementAt(14)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_5));
                B_STATION_16 = Integer.parseInt(((Vector)BridgeVector.elementAt(15)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_16));
                B_STATION_17 = Integer.parseInt(((Vector)BridgeVector.elementAt(16)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_17));
                B_STATION_18 = Integer.parseInt(((Vector)BridgeVector.elementAt(17)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_18));
                B_STATION_19 = Integer.parseInt(((Vector)BridgeVector.elementAt(18)).elementAt(0).toString()); //Yuha 08 04 26 add Bridge
                UpdateStation("Bridge",Integer.toString(B_STATION_19));
                B_STATION_20 = Integer.parseInt(((Vector)BridgeVector.elementAt(19)).elementAt(0).toString());
                UpdateStation("Bridge",Integer.toString(B_STATION_20));
                IP_STATION_1 = ((Vector)BridgeVector.elementAt(0)).elementAt(1).toString();
                IP_STATION_2 = ((Vector)BridgeVector.elementAt(1)).elementAt(1).toString();
                IP_STATION_3 = ((Vector)BridgeVector.elementAt(2)).elementAt(1).toString();
                IP_STATION_4 = ((Vector)BridgeVector.elementAt(3)).elementAt(1).toString();
                IP_STATION_5 = ((Vector)BridgeVector.elementAt(4)).elementAt(1).toString();
                IP_STATION_6 = ((Vector)BridgeVector.elementAt(5)).elementAt(1).toString();
                IP_STATION_7 = ((Vector)BridgeVector.elementAt(6)).elementAt(1).toString();
                IP_STATION_8 = ((Vector)BridgeVector.elementAt(7)).elementAt(1).toString();
                IP_STATION_9 = ((Vector)BridgeVector.elementAt(8)).elementAt(1).toString();//Fiza 301025 add Bridge
                IP_STATION_10 = ((Vector)BridgeVector.elementAt(9)).elementAt(1).toString();
                IP_STATION_11 = ((Vector)BridgeVector.elementAt(10)).elementAt(1).toString();
                IP_STATION_12 = ((Vector)BridgeVector.elementAt(11)).elementAt(1).toString();
                IP_STATION_13 = ((Vector)BridgeVector.elementAt(12)).elementAt(1).toString();
                IP_STATION_14 = ((Vector)BridgeVector.elementAt(13)).elementAt(1).toString();
                IP_STATION_15 = ((Vector)BridgeVector.elementAt(14)).elementAt(1).toString();
                IP_STATION_16 = ((Vector)BridgeVector.elementAt(15)).elementAt(1).toString();
                IP_STATION_17 = ((Vector)BridgeVector.elementAt(16)).elementAt(1).toString();
                IP_STATION_18 = ((Vector)BridgeVector.elementAt(17)).elementAt(1).toString();
                IP_STATION_19 = ((Vector)BridgeVector.elementAt(18)).elementAt(1).toString();//Yuha 08 04 26 add Bridge
                IP_STATION_20 = ((Vector)BridgeVector.elementAt(19)).elementAt(1).toString();
                
            }
            for(int i=0;i<BridgeVector.size();i++)
            {
              if(Integer.parseInt(((Vector)BridgeVector.elementAt(i)).elementAt(0).toString()) != 0){
                  NoEmpStnVector.add(((Vector)BridgeVector.elementAt(i)).elementAt(0).toString());
                 if((i == (BridgeVector.size()-1))||(bridgeStr==""))
                      bridgeStr+=((Vector)BridgeVector.elementAt(i)).elementAt(0).toString();
                 else
                      bridgeStr+=","+((Vector)BridgeVector.elementAt(i)).elementAt(0).toString();
              }
            }
            if(bridgeStr=="")
                bridgeStr="0";
            buffinfo();
        } catch (SQLException ex) {
            Logger.getLogger(BTrek.class.getName()).log(Level.SEVERE, null, ex);
        }
     }
    public static void UpdateStation(String str,String stnid){
        try {
           String update_stn = "UPDATE STATION SET EMPID='"+str+"' ,EMPFNAME='"+str+"', EMPLNAME='"+str+"' WHERE STATIONID='"+stnid+"'";
           getDB().queryToUpdateDB(update_stn);
        } catch (SQLException ex) {
            Logger.getLogger(BTrek.class.getName()).log(Level.SEVERE, null, ex);
        }
     }
    
//     public static void buffinfo(){
//        try {
//            String sel_bufinf = "SELECT * FROM BUF_INFO ";
//            Vector BufVector = null;
//            BufVector = getDB().queryToVector(sel_bufinf);
//            
//            if(BufVector.size() > 0){
//                Out_buffstns = ((Vector)BufVector.elementAt(0)).elementAt(0).toString();
//                splitstn("bufOut", Out_buffstns);
//                In_buffstns = ((Vector)BufVector.elementAt(0)).elementAt(1).toString();
//                splitstn("bufIn", In_buffstns);
//                Return_buffstns = ((Vector)BufVector.elementAt(0)).elementAt(2).toString();
//                splitstn("bufReturn", Return_buffstns);
//                Loop_buffstns = ((Vector)BufVector.elementAt(0)).elementAt(3).toString();
//                splitstn("bufLoop", Loop_buffstns);
//                Load_unload_stns = ((Vector)BufVector.elementAt(0)).elementAt(4).toString();
//                Buf_Type = ((Vector)BufVector.elementAt(0)).elementAt(5).toString();
//            }
//        } catch (SQLException ex) {
//            Logger.getLogger(BTrek.class.getName()).log(Level.SEVERE, null, ex);
//        }
//     }
    public static void buffinfo()
    {
        try {
            String sel_bufinf = "SELECT * FROM BUF_INFO ";
            Vector BufVector = null;
            BufVector = getDB().queryToVector(sel_bufinf);
            
            
            if(BufVector.size() > 0)
            {
                Buf_Type = ((Vector)BufVector.elementAt(0)).elementAt(5).toString();
                Out_buffstns = ((Vector)BufVector.elementAt(0)).elementAt(0).toString();
                splitstn("bufOut", Out_buffstns);
                In_buffstns = ((Vector)BufVector.elementAt(0)).elementAt(1).toString();
                splitstn("bufIn", In_buffstns);
                Return_buffstns = ((Vector)BufVector.elementAt(0)).elementAt(2).toString();
                splitstn("bufReturn", Return_buffstns);
                Loop_buffstns = ((Vector)BufVector.elementAt(0)).elementAt(3).toString();
                splitstn("bufLoop", Loop_buffstns);
                Load_unload_stns = ((Vector)BufVector.elementAt(0)).elementAt(4).toString();
                
                String[] ByPassStnList=Load_unload_stns.trim().split(",");
                for(int j=0;j<ByPassStnList.length;j++)
                    NoEmpStnVector.add(ByPassStnList[j]);
            }
        } catch (SQLException ex) {
            Logger.getLogger(BTrek.class.getName()).log(Level.SEVERE, null, ex);
        }
    } 
    
    public static void splitstn(String str, String stn){
        String[] StnList=stn.trim().split(",");
        for(int i=0; i < StnList.length;i++)
        {
            UpdateStation(str,StnList[i]);
            NoEmpStnVector.add(StnList[i]);
        }
    }
    
    public static String getIconPath(){
        return ICON_IMAGE_ROOT;
    }
    
    public static String getDesignImagePath(){
        return DESIGN_IMAGE_ROOT;
    }
    
    public static String getEmpImagePath(){
        return EMP_IMAGE_ROOT;
    }
    
    public static String getDBBkUpPath(){
        return DB_BKUP_PATH;
    }
    
    public static boolean getAutoBackup(){
        return AUTO_BACKUP;
    }
    
    public static String getActivationKey(){
        return ACTIVATION_KEY;
    }
    
    public static void setIconPath(String iconPath){
        ICON_IMAGE_ROOT = iconPath;
    }
    
    public static void setDesignImagePath(String designImagePath){
        DESIGN_IMAGE_ROOT = designImagePath;
    }
    
    public static void setEmpImagePath(String empImagePath){
        EMP_IMAGE_ROOT = empImagePath;
    }
    
    public static void setDBBkUpPath(String bkupPath){
        DB_BKUP_PATH = bkupPath;
    }
    
    public static void setAutoBackup(boolean bkupOk){
        AUTO_BACKUP = bkupOk;
    }
    
    public static void setActivationKey(String key){
        ACTIVATION_KEY = key;
    }
    
    public static void setIPAddress(String IPAddr){
        IPADDRESS = IPAddr;
    }
    public static void setIPAddress1(String IPAddr){
        IPADDRESS2 = IPAddr;
    }
    
    
    public static void setFacName(String facName){
        FACTORY_NAME = facName;
    }
    
    public static void setFacAddr(String facAddr){
        FACTORY_ADDR = facAddr;
    }
    
    public static String getIPAddress(){
        return IPADDRESS;
    }
    
    public static String getProductionLine(){
        return PRODUCTION_LINE;
    }
     public static void setExpireTMonth(String exmonth){
        ExpireTMonth =  exmonth;
    }
    
    public static String getExpireTMonth(){
        return ExpireTMonth;
    }
     public static void setExpireTDay(String exDay){
        ExpireTDay = exDay;
    }
    
    public static String getExpireTDay(){
        return ExpireTDay;
    }
    
    //ExpireTMonth;//ExpireTDay
    public static void setProductionLine(String str){
         PRODUCTION_LINE=str;
    }
    public static String getNumStation(){
        return NUMBER_OF_STATION;
    }
    public static void setNumStation(String stn){
         NUMBER_OF_STATION=stn;
    }
     public static String getInetAddress(){
        return INETADDRESS;
    }
    public static void setInetAddress(String Ip){
         INETADDRESS = Ip;
    }
    public static String getHostName(){
        return HOSTNAME;
    }
    public static void setHostName(String host){
         HOSTNAME = host;
    }
/*    
    public static int getNumStation(){
        return NUMBER_OF_STATION;
    }
*/    
    public static char getCalCode(){
        return CALCULATION_CODE;
    }
    public static void setCalCode(char systype){
        CALCULATION_CODE = systype;
    }
  
  
    public static double getBasicPay(){ return BASIC_PAY;    }
    public static void setBasicPay(double pay){ BASIC_PAY = pay;}
    
    public static int getShiftTimeMin(){return SHIFT_TIME_MIN;}
    public static void setShiftTimeMin(int shift){SHIFT_TIME_MIN=shift;}
    public static int getbackuptimer(){return backuptimer;}
    public static void setbackuptimer(int timer){ backuptimer= timer;}
    public static void setBuf_Type(String str){ Buf_Type=str; }
    public static String getWageCalcCode(){
        return WAGE_CALC_CODE;
    }
    public static void setSetupType_Normal(boolean setupType){ SetupType_Normal= setupType;}
    public static void setSetupType_Bridge(boolean setupType){ SetupType_Bridge= setupType;}
    public static void setSetupType_Buffer(boolean setupType){ SetupType_Buffer= setupType;}
//    public static int getQCStation(){
//        return QC_STATION;
//    }
    public static int getLpcs(){ return PcsRateDecPlace;  } 
    public static void setLpcs(int lpcs){ PcsRateDecPlace=lpcs; }
    public static int getQCStation1(){ return QC_STATION1;  } 
    public static void setQCStation1(int QC1){ QC_STATION1=QC1; }
    
    public static int getQCStation2(){return QC_STATION2; }
    public static void setQCStation2(int QC2){QC_STATION2=QC2; }
    public static int getINSPECTSTN(){return INSPECTSTN; }
    
    
    public static int getQCStation3(){ return QC_STATION3;}
    public static void setQCStation3(int QC3){  QC_STATION3=QC3;}
    
    public static int getQCStation4(){return QC_STATION4; }
    public static void setQCStation4(int QC4){QC_STATION4=QC4; }
    //Yuha 09 04 24 YUha add for QC 3 AND QC 4
   
    public static int getOLStn1(){return OL_STATION_1;}
    public static String getOLStn1Type(){ return OL_STATION_1_TYPE;}
    public static void setOLStn1(int OL1){ OL_STATION_1=OL1;}
    public static void setOLStn1Type(String OLT1){  OL_STATION_1_TYPE=OLT1;}
    
    public static int getOLStn2(){return OL_STATION_2;}
    public static String getOLStn2Type(){return OL_STATION_2_TYPE; }
    public static void setOLStn2(int OL2){ OL_STATION_2=OL2;}
    public static void setOLStn2Type(String OLT2){ OL_STATION_2_TYPE=OLT2; }
    
  /*  public static int getOLStn3(){return OL_STATION_3;}
    public static String getOLStn3Type(){ return OL_STATION_3_TYPE;}
    public static void setOLStn3(int OL3){ OL_STATION_3 = OL3 ;}
    public static void setOLStn3Type(String OLT3){  OL_STATION_3_TYPE=OLT3;}
    
    public static int getOLStn4(){ return OL_STATION_4;}
    public static String getOLStn4Type(){ return OL_STATION_4_TYPE;}
    public static void setOLStn4(int OL4){OL_STATION_4=OL4;}
    public static void setOLStn4Type(String OLT4){  OL_STATION_4_TYPE=OLT4;}*/
   // public static int getOLStn4(){ return OL_STATION_4;}
    //public static String getOLStn4Type(){ return OL_STATION_4_TYPE;}
    public static String getOutbuffstns(){ return Out_buffstns;  }
    public static String getInbuffstns(){return In_buffstns; }
    public static String getReturn_buffstns(){return Return_buffstns; }
    public static String getLoop_buffstns(){return Loop_buffstns; }
    public static String getLoad_unload_stns(){return Load_unload_stns; }
    public static String getBuf_Type(){return Buf_Type; }
    
    public static void setscrday(long scrday){scr_dayleft=scrday;}
    public static long getscrday(){ return scr_dayleft;}
    
    public static int getBStn1(){ 
        return B_STATION_1; }
    public static String getIPStn1(){ 
        return IP_STATION_1;}
    
    public static int getBStn2(){
        return B_STATION_2;
    }
    public static String getIPStn2(){
        return IP_STATION_2;
    }
    
    public static int getBStn3(){
        return B_STATION_3;
    }
    public static String getIPStn3(){
        return IP_STATION_3;
    }
    
    public static int getBStn4(){
        return B_STATION_4;
    }
    public static String getIPStn4(){
        return IP_STATION_4;
    }
    
    public static int getBStn5(){
        return B_STATION_5;
    }
    public static String getIPStn5(){
        return IP_STATION_5;
    }
    
    public static int getBStn6(){
        return B_STATION_6;
    }
    public static String getIPStn6(){
        return IP_STATION_6;
    }
    
    public static int getBStn7(){
        return B_STATION_7;
    }
    public static String getIPStn7(){
        return IP_STATION_7;
    }
    
    public static int getBStn8(){
        return B_STATION_8;
    }
    public static String getIPStn8(){
        return IP_STATION_8;
    }
    //Fiza 301025 add Bridge
    public static int getBStn9(){
        return B_STATION_9;
    }
    public static String getIPStn9(){
        return IP_STATION_9;
    }
    
    public static int getBStn10(){
        return B_STATION_10;
    }
    
    public static String getIPStn10(){
        return IP_STATION_10;
    }
    
    public static int getBStn11(){ 
        return B_STATION_11; 
    }
    
    public static String getIPStn11(){ 
        return IP_STATION_11;
    }
    
    public static int getBStn12(){
        return B_STATION_12;
    }
    public static String getIPStn12(){
        return IP_STATION_12;
    }
    
    public static int getBStn13(){
        return B_STATION_13;
    }
    public static String getIPStn13(){
        return IP_STATION_13;
    }
    
    public static int getBStn14(){
        return B_STATION_14;
    }
    public static String getIPStn14(){
        return IP_STATION_14;
    }
    
    public static int getBStn15(){
        return B_STATION_15;
    }
    public static String getIPStn15(){
        return IP_STATION_15;
    }
    
    public static int getBStn16(){
        return B_STATION_16;
    }
    public static String getIPStn16(){
        return IP_STATION_16;
    }
    
    public static int getBStn17(){
        return B_STATION_17;
    }
    public static String getIPStn17(){
        return IP_STATION_17;
    }
    
    public static int getBStn18(){
        return B_STATION_18;
    }
    public static String getIPStn18(){
        return IP_STATION_18;
    }
    //Fiza 301025 add Bridge
    public static int getBStn19(){
        return B_STATION_19;
    }
    public static String getIPStn19(){
        return IP_STATION_19;
    }
    
    public static int getBStn20(){
        return B_STATION_20;
    }
    public static String getIPStn20(){
        return IP_STATION_20;
    }
    
    public static String getFacName(){
        return FACTORY_NAME;
    }
    
    public static String getFacAddr(){
        return FACTORY_ADDR;
    }
    
    
    /***************************************
     * API for accessing each class
     ***************************************/
//    public static SerialConnection getSerialConnection(){
//        return sc;
//    }
    public static DecimalConvert getDecimalConvert(){
        return SetDecimal;
    }
    public static FrontendClient getFrontendClient(){
        return fc;
    }
    
    /* *******  frame view ********* */
    public static MainFrame getMainFrame(){
        return main_frame;
    }
    
    public static SMRTMenuBar getMenuBar(){
        return menuBar;
    }
    
    public static SMRTToolBar getToolBar(){
        return toolBar;
    }
    
    public static SMRTStatusBar getStatusBar(){
        return statusBar;
    }
    
    public static JPanel getContentPane(){
        return contentPane;
    }
    
    public static Loader getLoader(){
        return loaderPane;
    }
    
    public static Splash_loader getSplash_loader(){
        return Splash_loaderPane;
    }
    
    /* **** database connection interface **** */
    public static DBInterface getDB(){
        return DB_Access;
    }
    public static MASTERDBInterface getMasterDB(){
        return MASTERDB_Access;
    }
    
    public static WorkShift getWorkShift(){
        return wkshiftframe;
    }
  
    public static UserAccount getUserAccount(){
        return useraccframe;
    }
    public static ExportEWLFrame getExportEWLFrame(){
        return exportewlInstance;
    }
    
   
    
    
    public static RemoteDesignSeqFrame getRemoteDesignSeqFrame(){
        return RemoteDesignSeqInstance;
    }
    public static ImportFrame getImportFrame(){
        return importInstance;
    } 
    public static RemovePREV_EWL getRemovePREV_EWL(){
        return removeprevewlInstance;
    }
    /* Menu 1 - setup:: API */
   
    public static com.smartmrt.main.security.MainLogin getMainLogin(){
        return loginframe;
    }
   
    
    
    public static GlobalSetup getGlobalSetup(){
        return globalsetupframe;
    }
    
    public static com.smartmrt.main.security.setuponline getsetupLogin(){
        return setuploginframe;
    }
    /* Menu 2 - Database: API */
    public static MainCode getMainCode(){
        return maincodeframe;
    }
    public static MachineCode getMachineCode(){
        return machineframe;
    }
    public static OperationCode getOperationCode(){
        return opcodeframe;
    }
    public static DesignCode getDesignCode(){
        return designframe;
    }
    
    public static ColorSize getColorSize(){
        return csframe;
    }
    public static SizeDB getSize(){
        return sframe;
    }
    
    public static SMCColorChooser getSMCColorChooser(){
        return colorChooserframe;
    }
    public static EmployeeCode getEmployeeCode(){
        return empframe;
    }
    public static SetDB getSetDB(){
        return setDBframe;
    }
    public static SetSize getSetSize(){
        return setsizeframe;
    }
    
    public static ProcessID getProcessID(){
        return setprocessframe;
    }
    public static Construction getConstruction(){
        return setConstructionframe;
    }
    
    public static BlendID getBlendID(){
        return blendIDframe;
    }
    public static LOOM getLOOM(){
        return loomframe;
    }
    public static Jaquard getJaquard(){
        return Jaquardframe;
    }
    
    public static FinishWidth getFinishWidth(){
        return finishWidthframe;
    }
    public static DSNname getDSNname(){
        return DSNnameframe;
    }
    public static Contractor getContractor(){
        return Contractorframe;
    }
  //  blendIDframe loomframe Jaquardframe finishWidthframe DSNnameframe Contractorframe
    //setConstructionframe;//setprocessframe
     public static Motor getMotorCode(){
         //System.out.println("getmotorcode");
        return motorframe;
    }
     public static tcpServer gettcpsvr(){
         System.out.println("gettcpsvr");
        return tcpserver;
    }
     public static tcpClient gettcpclient(){
        return tcpclient;
    }
     public static CheckingSecuritykey getchk_Sec_key(){
          return  chk_Sec_key;
     }
    
     public static ExportImportempdata get_empdata(){
        return export_import_empdata;
    }
      
     
    public static OffDay getOffDay(){
        return holidayframe;
    }
    public static Pay getPay(){
        return payframe;
    }
    public static HideOffDay getHideOffDay(){
        return hideDayframe;
    }
    
    /* Menu 3 - MO: API */
    public static MO getMO(){
        return moframe;
    }
    
    public static OpenMO getOpenMO(){
        return openmoframe;
    }
    //Fiza start 210322
    //public static DisplayMO getDisplayMO(){
    //    return openmoframe;
    //}
    //Fiza end 210322
    public static EditMO getEditMO(){
        return editmoframe;
        
        
        
    }
    
//    public static CO getCO(){
//        return coframe;
//    }
//    public static COSummary getCOSummary(){
//        return coSumframe;
//    }
//    public static BundleReg getBundleReg(){
//        return regframe;
//    }
//    
//    public static BundlePrintQueue getBundlePrintQueue(){
//        return bundleprintqueueframe;
//    }
    
    /* Menu 4 planner */
     public static ProdPlanner getProdPlanner(){
        return ProdPlannerframe;
    }
    
    /* Menu 5 production */
    public static ProdCentralize getProdCentr(){
        return prodcentralizeframe; //Yuha 09 01 2025
    }
   // public static ProdCentralizeEmp getProdCentrEmp(){
    //    return prodcentralizeempframe; //Yuha 09 01 2025
   // }
    public static EmployeeLog getEmpLog(){
        return emplogframe;
    }
    public static NewProd getNewProd(){
        return newprodframe;
    }
    public static ProdAssign getProdAssign(){
        return prodassignframe;
    }
  // public static UnloadStnAssign getUnProdAssign(){
   //     return unprodassignframe;
   // }
    public static ProdBalance getProdBalance(){
        return prodbalanceframe;
    }
    public static ProdThruPut getProdThruPut(){
        return prodthruputframe;
    }
//    public static CentralizeReport getCentralizeReport(){ //Fiza 101125
//        return centralizeReframe; 
//    }
    public static OpProdSummary getOpProdSummary(){
        return opprodsummaryframe;
    }
    public static EveryHourProd getEveryHourProd(){
        return everyhrprdframe;
    }
    public static EveryHourEmpProd getEveryHourEmpProd(){
        return everyHrEmpProdFrame;
    }
     public static EveryHourEmpProdReport getEveryHourEmpProdReport(){
        return everyHrEmpProdReportFrame;
    }
    public static EveryHourProdReport getEveryHourProdReport(){
        return everyhrprdReportframe;
    }
    public static ProdOpEff getProdOpEff(){
        return prodopeffframe;
    }
    public static ProdCompletion getProdCompletion(){
        return prodcompletionframe;
    }
    public static ProdRestoreComp getProdRestoreComp(){
        return prodrestorecompframe;
    }
    public static MOProdReport getMOProdReport(){
        return moprodreportframe;
    }
     public static UnloadAssign getUnloadAssign(){
        return unloadAssignframe;
    }
//    public static TicketNoInsp getTicketNoReport(){
//        return ticketNoReportframe;
//    }
//    public static LoadAssign getLoadAssign(){
//        return loadAssignframe;
//    }
    
    
    /* Menu 6 Skill */
    public static OperationSkill getOperationSkill(){
        return operationSkillframe;
    }
    
    public static EmployeeSkill getEmployeeSkill(){
        return employeeSkillframe;
    }
    
    /* Menu 7 Inspection */
    public static TrackBundle getTrackBundle(){
        //BTrek.getTrackBundle().showFrame();
        return trackBundleframe;
    }
    
    public static EmpInsp getEmpInsp(){
        return empInspframe;
    }
    //150822 Fiza - Clear Hanger
    public static clearHangerData getclrHgr(){
        return clrHgrframe;
    }
    
//    public static TicketNoInsp getTicketNoInsp(){
//        return ticketNoInspframe;
//    }
    
    public static AllStationStatus getAllStationStatus(){
        return allStationStatusframe;
    }
     public static BufferStationStatus getBufferStationStatus(){
        return bufferStationStatusframe;
    }
    public static StationStatusByProduction getStationStatusByProduction(){
        return stationStatusByProductionframe;
    }
    

    
    /* Menu 8 QC */
//    public static GeneralReject getGeneralReject(){
//        return generalRejectframe;
//    }
   public static QCRejectDb getQCRejectDb(){
        return rejectFrame;
    }
//    public static DefectEntry getDefectEntry(){
//        return defectentryframe;
//    }
//    public static NewReworkBundle getNewReworkBundle(){
//        return newreworkbundleframe;
//    }
    public static QCReport getQCReport(){
        return qcreportframe;
    }
    public static QCEmpReport getQCEmpReport(){
        return qcempreportframe;
    }
    /* Menu 9 Payroll */
    public static Payroll getPayroll(){
        return payrollframe;
    }
    public static ExportSalaryReportFrame getExportSalaryReportFrame(){
        return exportSalaryReportInstance;
    }
    
    /* Menu 10 Edit */
    public static ProdEdit getProdEdit(){
        return prodeditframe;
    }
    public static CurProdEdit getCurProdEdit(){
        return curprodeditframe;
    }
    
    
    /* Menu 11 Tool */
    public static ChangeBundle getChangeBundle(){
        return changebundleframe;
    }
    public static QtyLotAssign getQtyLotAssign(){
        return qtyLotAssignframe;
    }
    
//    public static CreateNewBundle getCreateNewBundle(){
//        return createnewbundleframe;
//    }
    
    public static CreateNewHanger getCreateNewHanger(){
        return createnewhangerframe;
    }
    
    
    /* Menu 12 Load */
    public static CreateHangerCard getCreateHangerCard(){
        return createhangercardframe;
    }
//    public static TXBundle2Hanger getTXBundle2Hanger(){
//        return txbundle2hangerframe;
//    }
    public static ViewLoadHanger getViewLoadHanger(){
        return viewloadhangerframe;
    }
    public static ViewLoadBundle getViewLoadBundle(){
        return viewloadbundleframe;
    }
    
    /* Menu 13 Help */
    public static HelpMenu getHelp(){
        return helpmenuframe;
    }
    public static HelpTerm getHelpTerm(){
        return helptermframe;
    }
    public static AbtMenu getAbtMenu(){
        return abtmenuframe;
    }
    
    public static String getRemoteIP()
    {
        return RemoteIPAddress;
    }
    
    public static String getRemoteUsername()
    {
        return RemoteUsername;
    }
    
    public static String getRemotePassword()
    {
        return RemotePassword;
    }
    
    public static String getLoadingStop()
    {
        return LoadingStop;
    }
    
    /**************************************************
     *  Booting each class
     **************************************************/
    
    public static void create_MainFrame(){
        /***
         * must initialise desktopPane/contentPane first...
         * else null pointer exception on all menu items
         ***/
        
        //create content Panel with borderLayout
        contentPane = new JPanel(new BorderLayout());
        contentPane.setBorder(new EmptyBorder(5,4,5,4));
        
        menuBar = new SMRTMenuBar();
        toolBar = new SMRTToolBar();
        statusBar = new SMRTStatusBar();
        
        main_frame = new MainFrame();
        
        loaderPane = new Loader();
    }
    
    /* Serial communication */
//    private static void bootSerialCom(){
//        sc = new SerialConnection();
//    }
    
    private static void bootDecimalConvert(){
        SetDecimal = new DecimalConvert();
        
        SetDecimal.SetDecimal();
        
    }
    
    private static void bootFrontendClient(){
        try{
            fc = new FrontendClient(IPADDRESS);
        } catch (Exception ex){
            System.out.println("Another instance of BTrek exists or some other application is using the same UDP socket!");
            System.exit(1);
        }
    }
    
    /* Menu 1 - setup */
    private static void bootMainLogin(){
        loginframe = new com.smartmrt.main.security.MainLogin();
    }
    private static void bootsetupLogin(){
        setuploginframe = new com.smartmrt.main.security.setuponline();
    }
    private static void bootWorkShift(){     
        wkshiftframe = new WorkShift();
       
    }
   
    private static void bootUserAccount(){
        useraccframe = new UserAccount();
    }
    public static void bootExportEWLFrame(){
        exportewlInstance = new ExportEWLFrame();
    }
    
    
     
    public static void bootRemoteDesignSeqFrame(){
        RemoteDesignSeqInstance = new RemoteDesignSeqFrame();
    }
    public static void bootImportFrame(){
        importInstance = new ImportFrame();
    }
    public static void bootRemovePREV_EWL(){
        removeprevewlInstance = new RemovePREV_EWL();
    }
     public static void bootGlobalSetup(){
        try {
            globalsetupframe = new GlobalSetup();
      } catch (SQLException ex) {
            Logger.getLogger(BTrek.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
     
    /* Menu 2 - Database */
    public static void bootMainCode(){
        maincodeframe = new MainCode();
    }
    public static void bootMachineCode(){
        machineframe = new MachineCode();
    }
    public static void bootOperationCode(){
        opcodeframe = new OperationCode();
    }
    public static void bootDesignCode(){
        designframe = new DesignCode();
    }
    public static void bootColorSize(){
        csframe = new ColorSize();
    }
     public static void bootSize(){
        sframe = new SizeDB();
    }
    public static void bootColorChooser(){
        colorChooserframe = new SMCColorChooser();
    }
    public static void bootEmployeeCode(){
        empframe = new EmployeeCode();
    }
    public static void bootSetDB(){
        setDBframe = new SetDB();
    }
    public static void bootSetSize(){
        setsizeframe = new SetSize();
    }
    public static void bootProcess(){
        setprocessframe = new ProcessID();
    }
    public static void bootConstruction(){
        setConstructionframe = new Construction();
    }
    public static void bootBlendID(){
        blendIDframe = new BlendID();
    }
    public static void bootLOOM(){
        loomframe = new LOOM();
    }
    public static void bootJaquard(){
        Jaquardframe = new Jaquard();
    }
    public static void bootfinihwidth(){
        finishWidthframe = new FinishWidth();
    }
    public static void bootDSNname(){
        DSNnameframe = new DSNname();
    }
    public static void bootcontractor(){
        Contractorframe = new Contractor();
    }
    //  blendIDframe loomframe Jaquardframe finishWidthframe DSNnameframe Contractorframe
    //setConstructionframe;//setprocessframe
    public static void bootMotorCode(){
        motorframe = new Motor();
      //  System.out.println("bootmotor code");
    }
    public static void boottcpsvr(){
       //  System.out.println("boottcpsvr");
        //  wkshiftframe = new WorkShift();
         tcpserver=new tcpServer();
        // toolBar.tcpsvr.setIcon(new ImageIcon("watch.png"));
    }
    public static void boottcpclient(){
       tcpclient=new tcpClient();
    }
    
      public static void refresh(){
       refresh=new PDFReport();
    }
      
      
    public static void bootchk_Sec_key(){
        chk_Sec_key =new CheckingSecuritykey();
   }
    
    public static void bootExportImport_empdata(){
        export_import_empdata = new ExportImportempdata();
    }
    
    public static void bootMotoroffCode(){
        motoroffframe = new Motoroff();
       // System.out.println("bootmotor off");
    }
    public static void bootOffDay(){
        holidayframe = new OffDay();
    }
    public static void bootPay(){
        payframe = new Pay();
    }
    public static void bootHideOffDay(){
        hideDayframe = new HideOffDay();
    }
    
    /* Menu 3 - MO */
    public static void bootMO(){
        moframe = new MO();
    }
    
    
    
    public static void bootOpenMO(){
        openmoframe = new OpenMO();
    }
    public static void bootEditMO(){
        editmoframe = new EditMO();
    }
    
//    public static void bootCO(){
//        coframe = new CO();
//    }
//    public static void bootCOSummary(){
//        coSumframe = new COSummary();
//    }
//    public static void bootBundleReg(){
//        regframe = new BundleReg();
//    }
//    public static void bootBundlePrintQueue(){
//        bundleprintqueueframe = new BundlePrintQueue();
//    }
    
    /* Menu 4 Planner */
    public static void bootProdPlanner(){
        ProdPlannerframe = new ProdPlanner();
    }
    
    
    /* Menu 5 production */
    public static void bootProdCentr(){
        prodcentralizeframe = new ProdCentralize(); //Yuha 09 01 2025
    }
    public static void bootEmpLog(){
        emplogframe = new EmployeeLog();
    }
    public static void bootNewProd(){
        newprodframe = new NewProd();
    }
    public static void bootProdAssign(){
        prodassignframe = new ProdAssign();
    }
    
   //public static void bootUnloadStnAssign(){
  //      unprodassignframe = new UnloadStnAssign();
   // }
    public static void bootProdBalance(){
        prodbalanceframe = new ProdBalance();
    }
    public static void bootProdThruPut(){
        prodthruputframe = new ProdThruPut();
    }
//    public static void bootCentralizeReport(){ //Fiza 101125
//        centralizeReframe = new CentralizeReport();
//    }
    public static void bootOpProdSummary(){
        opprodsummaryframe = new OpProdSummary();
    }
    public static void bootEveryHourProd(){
        everyhrprdframe= new EveryHourProd();
    }
    public static void bootEveryHourEmpProd(){
        everyHrEmpProdFrame= new EveryHourEmpProd();
    }
     public static void bootEveryHourEmpProdReport(){
        everyHrEmpProdReportFrame = new EveryHourEmpProdReport();
    }
     public static void bootEveryHourProdReport(){
        everyhrprdReportframe= new EveryHourProdReport();
    }
  
    public static void bootProdOpEff(){
        prodopeffframe = new ProdOpEff();
    }
    public static void bootProdCompletion(){
        prodcompletionframe = new ProdCompletion();
    }
    public static void bootProdRestoreComp(){
        prodrestorecompframe = new ProdRestoreComp();
    }
    public static void bootMOProdReport(){
        moprodreportframe = new MOProdReport();
        
    }
     public static void bootUnloadAssign(){
        unloadAssignframe = new UnloadAssign();
    }
//    public static void bootTicketNoReport(){
//        ticketNoReportframe = new TicketNoInsp();
//    }
//    public static void bootLoadAssign(){
//        loadAssignframe = new LoadAssign();
//    }
    
    
    /* Menu 6 Skill */
    public static void bootOperationSkill(){
        operationSkillframe = new OperationSkill();
    }
    public static void bootEmployeeSkill(){
        employeeSkillframe = new EmployeeSkill();
    }
    
    /* Menu 7 Inspection */
    public static void bootTrackBundle(){
        trackBundleframe = new TrackBundle();
    }
    
    public static void bootEmpInsp(){
        empInspframe = new EmpInsp();
    }
    
//    public static void bootTicketNoInsp(){
//        ticketNoInspframe = new TicketNoInsp();
//    }
    
    public static void bootAllStationStatus(){
        allStationStatusframe = new AllStationStatus();
    }
    
     public static void bootBufferStationStatus(){
        bufferStationStatusframe = new BufferStationStatus();
    }
    public static void bootStationStatusByProduction(){
        stationStatusByProductionframe = new StationStatusByProduction();
    }

    
    /* Menu 8 QC */

//    public static void bootGeneralReject(){
//        generalRejectframe = new GeneralReject();
//    }
//    
    public static void bootQCRejectDb(){
        rejectFrame = new QCRejectDb();
    }
    
//    public static void bootDefectEntry(){
//        defectentryframe = new DefectEntry();
//    }
//    
//    public static void bootNewReworkBundle(){
//        newreworkbundleframe = new NewReworkBundle();
//    }
    
    public static void bootQCReport(){
        qcreportframe = new QCReport();
    }

    public static void bootQCEmpReport(){
        qcempreportframe = new QCEmpReport();
    }
    /* Menu 9 Payroll */
    public static void bootPayroll(){
        payrollframe = new Payroll();
    }
    public static void bootExportSalaryReportFrame(){
        exportSalaryReportInstance = new ExportSalaryReportFrame();
    }
    
    /* Menu 10 Edit */
    public static void bootProdEdit(){
        prodeditframe = new ProdEdit();
    }
    public static void bootCurProdEdit(){
        curprodeditframe = new CurProdEdit();
    }
    
    /* Menu 11 Tool */
    public static void bootChangeBundle(){
        changebundleframe = new ChangeBundle();
    }
    public static void bootQtyLotAssign(){
        qtyLotAssignframe = new QtyLotAssign();
    }
    
//    public static void bootCreateNewBundle(){
//        createnewbundleframe = new CreateNewBundle();
//    }
    
    public static void bootCreateNewHanger(){
        createnewhangerframe = new CreateNewHanger();
    }
    
    
    
    /* Menu 12 Load */
    public static void bootCreateHangerCard(){
        createhangercardframe = new CreateHangerCard();
    }
//    public static void bootTXBundle2Hanger(){
//        txbundle2hangerframe = new TXBundle2Hanger();
//    }
    public static void bootViewLoadHanger(){
        viewloadhangerframe = new ViewLoadHanger();
    }
//    public static void bootViewLoadBundle(){
//        viewloadbundleframe = new ViewLoadBundle();
//    }
    
    /* Menu 13 Help */
    public static void bootHelp(){
        helpmenuframe = new HelpMenu();
    }
    public static void bootHelpTerm(){
        helptermframe = new HelpTerm();
    }
    public static void bootAbt(){
        abtmenuframe = new AbtMenu();
        
    }
    
    /**************************************
     * Open/close Database connection
     **************************************/
    
    public static void create_DB_Access(){
        try{
            DB_Access = new DBInterface();
            MASTERDB_Access = new MASTERDBInterface();
            /*
            //print the meta data for all the database table
            System.out.println("\n******* Table column descriptions *******\n");
            DB_Access.printAllTablesDesc();
            System.out.println("\n******* End of the description **********\n");
             */
            
        } catch (Exception e){
            JOptionPane.showMessageDialog(null,e);
            System.exit(1);
        }
    }
    
    
    
    public static void close_DB_Access(){
        try{
            //close Database connection
            if(DB_Access != null){
                DB_Access.close();
                DB_Access = null;
            }
            if(MASTERDB_Access != null){
                MASTERDB_Access.close();
                MASTERDB_Access = null;
            }
        } catch (Exception ex){ 
            JOptionPane.showMessageDialog(null,BTrek.getRBString("errclosingFrame"), BTrek.getRBString("CBunWarnMsg"), 2);
            //JOptionPane.showMessageDialog(null,O.DS("\253\315\253\315\uFF80\u2A0A\u5D69\u2AB8\u3899\u919D\u537F\u5648\uDF60\uA919\uB6C4\u0CC0\u676B\u1F74\u35AC\uBDB9\uADBB\u947B\u85EE\uE8E5\u923B"));
            
        }
    }
    
    /***********************************
     * Functions to add/remove contents to the main panel
     ***********************************/
    
    public static void addContent(JPanel newPanel){
        Component [] compList = contentPane.getComponents();
        contentPane.removeAll();
        
        //check through if the comp needs to be 'closed' before remove from the main
        //panel
        for(int i=0; i < compList.length; i++){
            String compName = compList[i].getClass().getName();
            //System.out.println("Add Content Comp Name: "+compName);
            
            if(compName.equals("com.smartmrt.cuttingRm.MO")){
                ((com.smartmrt.cuttingRm.MO)compList[i]).closeFrame();
            } else if(compName.equals("com.smartmrt.cuttingRm.EditMO")){
                ((com.smartmrt.cuttingRm.EditMO)compList[i]).closeFrame();
            } 
//            else if(compName.equals("com.smartmrt.cuttingRm.BundleReg")){
//                ((com.smartmrt.cuttingRm.BundleReg)compList[i]).closeFrame();
//            } else if(compName.equals("com.smartmrt.cuttingRm.CO")){
//                ((com.smartmrt.cuttingRm.CO)compList[i]).closeFrame();
//            } else if(compName.equals("com.smartmrt.cuttingRm.COSummary")){
//                ((com.smartmrt.cuttingRm.COSummary)compList[i]).closeFrame();
//            } 
            else if(compName.equals("com.smartmrt.production.ProdBalance")){
                ((com.smartmrt.production.ProdBalance)compList[i]).closeFrame();
            } else if(compName.equals("com.smartmrt.production.ProdThruPut")){
                ((com.smartmrt.production.ProdThruPut)compList[i]).closeFrame();
            }
//            else if(compName.equals("com.smartmrt.QC.DefectEntry")){
//                if(((com.smartmrt.QC.DefectEntry)compList[i]).closeFrame() != 0){
//                    //do not remove the QC entry
//                    //put back the QC entry that is remove by earlier and quit
//                    contentPane.add(BTrek.getDefectEntry(), BorderLayout.CENTER);
//                    contentPane.updateUI();
//                    return;
//                }
//                
//            }
            
        }
        contentPane.removeAll();
        //System.out.println("***** added new content *****");
        //System.out.println(newPanel.getClass());
        contentPane.add(newPanel, BorderLayout.CENTER);
        contentPane.updateUI();
    }
    
    public static void removeContent(JPanel removePanel){
        String compName = removePanel.getClass().getName();
        //System.out.println("Remove Content Comp Name: "+compName);
        
        contentPane.remove(removePanel);
        contentPane.updateUI();
    }
    
    
    
    private static void loadActivationKey(){
        try{
            
            // -------- set the look and feel of the GUI ------------
            PlasticLookAndFeel.setMyCurrentTheme(new ExperienceBlueDefaultFont());
            UIManager.setLookAndFeel(new PlasticXPLookAndFeel());
            
            //System.out.println(" <<<<<<<<<< Load Image Paths >>>>>>>>>> ");
            String SETUP_FILE_NAME = globalsetting();
          //  String SETUP_FILE_NAME = "setup/globalSetting.mrt";
            //read the global setting file to initialise the database IP address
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
                        
                        String GlobalVarName = token.nextToken();
                        String GlobalVarValue = "";
                        
                        GlobalVarName = GlobalVarName.trim();
                        
                        if(GlobalVarName.equals("ActivationKey")){
                            try{
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                            } catch (Exception otherErr){
                                GlobalVarValue = "";
                            }
                           
                            if(!GlobalVarValue.equals("")){
                                setActivationKey(GlobalVarValue);
                                KeyFoundFlag = true;
                            }
                            //System.out.println(GlobalVarName+" : "+GlobalVarValue);
                        } else if(GlobalVarName.equals("Lang")){
                            try{
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                String langOption = GlobalVarValue;
                                String countryOption = token.nextToken();
                                BTrekLocale = new Locale(langOption, countryOption);
                                BTrekRB = ResourceBundle.getBundle("properties/BTrek",BTrekLocale);
                                System.out.println("Language Option: "+langOption+" "+countryOption+BTrekLocale);
                            } catch (Exception otherErr){
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLanguage"), BTrek.getRBString("Message"), 2);
                                System.exit(1);
                            }
                        }
                    }
                }
                br.close();
                fr.close();
            }
           
            if(!KeyFoundFlag){ //if key is not found, prompt for one and save it in the file
                
                activationKeyFrame = new JFrame(BTrek.getRBString("GSActivationKey"));
                actKeyTxt = new JTextField();
                
               activationKeyFrame.setIconImage(ImageIO.read(activationKeyFrame.getClass().getResource("/com/smartmrt/smartMRT.png")));
               
                JButton actKeyButton = new JButton(BTrek.getRBString("OKButton"));
                actKeyButton.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {                       
                        String actKey = actKeyTxt.getText().trim();
                        //save in the GlobalVarName
                        if(actKey.equals("")){  
                            JOptionPane.showMessageDialog(null, BTrek.getRBString("errActivate"), BTrek.getRBString("errDongleTitle"),JOptionPane.INFORMATION_MESSAGE);
                            //System.exit(1);
                            return;
                        }
                        setActivationKey(actKey);
                        //save in the Global Setup File
                        //saveActKey(actKey);
                        activationKeyFrame.setVisible(false);
                        activationKeyFrame.dispose();
                        runActKeyChk_4nd();
                    //    runActKeyChk(); //run the actKey check - run application if valid
                    }
                });
          
                activationKeyFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
                Container mainpane = activationKeyFrame.getContentPane();
                
                FormLayout actKeyLayout = new FormLayout("5dlu,p,4dlu,200dlu,5dlu",
                        "10dlu,p,5dlu,p,10dlu,p,5dlu");
                PanelBuilder actKeyBuilder = new PanelBuilder(actKeyLayout);
                CellConstraints cc = new CellConstraints();
                actKeyBuilder.addLabel(BTrek.getRBString("GSActivationKey"), cc.xy(2,2));
                actKeyBuilder.add(actKeyTxt, cc.xy(4,2)); 
                actKeyBuilder.add(ButtonBarFactory.buildRightAlignedBar(actKeyButton),cc.xywh(2,4,3,1));
                JLabel closeFramelbl = new JLabel("Key in '*' and click [OK] to Quit.");
                closeFramelbl.setFont(new Font("Courier New", Font.ITALIC, 12));
                closeFramelbl.setForeground(Color.red);
                actKeyBuilder.add(closeFramelbl, cc.xy(4, 5));
                
                mainpane.add(actKeyBuilder.getPanel());
                
                activationKeyFrame.pack();
                
                int frameWidth = activationKeyFrame.getWidth();
                int frameHeight = activationKeyFrame.getHeight();
                
                Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                //frame boundary (start_x, start_y, end_x, end_y)
                int startX = (screenSize.width - frameWidth)/2;
                int startY = (screenSize.height - frameHeight)/2;
                activationKeyFrame. setBounds(startX,startY,frameWidth,frameHeight);
                
                activationKeyFrame.setVisible(true);
                 
                //JOptionPane.showMessageDialog(null, BTrek.getRBString("errKeywrong"),BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception ex){
            System.out.println(ex+"BBB");
        }
    }
    
    
    private static void saveActKey(String ActKey){
        try{
           // String dataFolder = System.getenv("APPDATA");
            //String SETUP_FILE_NAME = dataFolder+"/setup/globalSetting.mrt";
            String SETUP_FILE_NAME = globalsetting();
            String SETUP_FILE_NAME2 = globalsetting2();
          //  String SETUP_FILE_NAME = "setup/globalSetting.mrt";
           // String SETUP_FILE_NAME2 = "setup/globalSetting2.mrt";
            //String dataFolder2 = System.getenv("APPDATA");
            //String SETUP_FILE_NAME2 = dataFolder2+"/setup/globalSetting2.mrt";
            File setupFile = new File(SETUP_FILE_NAME);
            File setupFile2 = new File(SETUP_FILE_NAME2);
            
            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);
                FileWriter fw     = new FileWriter(setupFile2);
                BufferedWriter bw = new BufferedWriter(fw);
                
                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                        bw.write(newLine);
                        bw.newLine();
                    } else if(newLine.charAt(0) == '/'){
                        //System.out.println("\tIgnore Comment Line");
                        bw.write(newLine);
                        bw.newLine();
                    } else{
                        //System.out.println("\t"+newLine);
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = token.nextToken();
                        GlobalVarName = GlobalVarName.trim();
                        //System.out.println(GlobalVarName+"|"+GlobalVarValue);
                        
                        if(GlobalVarName.equals("ActivationKey")){
                            bw.write(GlobalVarName+"="+ActKey);
                            bw.newLine();
                        } else{
                            bw.write(newLine);
                            bw.newLine();
                        }
                    }
                    
                }
                br.close();
                bw.flush();
                bw.close();
                
                setupFile.delete();
//                System.out.print("delete");
                setupFile2.renameTo(new File(SETUP_FILE_NAME));
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
    }
    
    private static void loadSmartMRTSetting()
    {
        try{
            //System.out.println(" <<<<<<<<<< Load Image Paths >>>>>>>>>> ");
            String SETUP_FILE_NAME = applicationsetting();
           // System.out.println("golooooooooooooooobal"+SETUP_FILE_NAME);
           // String dataFolder = System.getenv("APPDATA");
           // String SETUP_FILE_NAME = dataFolder+"/setup/globalSetting.mrt";
           // String SETUP_FILE_NAME = "setup/globalSetting.mrt";
            //read the global setting file to initialise the database IP address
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
                            
                            if(GlobalVarName.equals("All_lineIPAdrress"))
                            {
                                if(token.hasMoreTokens())
                                {
                                    GlobalVarValue = token.nextToken();
                                    GlobalVarValue = GlobalVarValue.trim();
                                    String[] ipList=GlobalVarValue.trim().split(",");
                                    BridgeIPVector=new Vector();
                                   // Vector<String> vs = new Vector<String>(Arrays.asList(ipList));
                                    for(int i=0;i<ipList.length;i++)
                                    {
                                      String localPCIP= InetAddress.getLocalHost().getHostAddress().toString();
                                        if(!ipList[i].equals(localPCIP))
                                        {
                                            BridgeIPVector.add(ipList[i]);
                                        }
                                    }
                                   // setIconPath(GlobalVarValue);
                                    System.out.println(GlobalVarName+" : "+GlobalVarValue);
                                }
                                
                            }
                        }
                        catch (Exception exToken)
                        {
                            System.err.println("loadImagePathNLang: "+exToken);
                            
                            if(!GlobalVarName.equals("")){ 
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal")+GlobalVarName);
                            } else{
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal"));
                            }
                            System.exit(1);
                        }
                    }
                }
                br.close();
                fr.close();
                
                //System.out.println(" <<<<<<<<<< Done Loading Image Paths >>>>>>>>>> ");
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
    }
    /***************************************
     * function to load the image paths
     ***************************************/
    
    private static void loadImagePathNLang(){
        try{
            //System.out.println(" <<<<<<<<<< Load Image Paths >>>>>>>>>> ");
            String SETUP_FILE_NAME = globalsetting();
           // System.out.println("golooooooooooooooobal"+SETUP_FILE_NAME);
           // String dataFolder = System.getenv("APPDATA");
           // String SETUP_FILE_NAME = dataFolder+"/setup/globalSetting.mrt";
           // String SETUP_FILE_NAME = "setup/globalSetting.mrt";
            //read the global setting file to initialise the database IP address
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
                            
                            if(GlobalVarName.equals("ICON_PATH")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                setIconPath(GlobalVarValue);
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                                
                            } else if(GlobalVarName.equals("DESIGN_IMAGE_PATH")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                setDesignImagePath(GlobalVarValue);
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                                
                            } else if(GlobalVarName.equals("EMPLOYEE_IMAGE_PATH")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                setEmpImagePath(GlobalVarValue);
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }
                            
                            else if(GlobalVarName.equals("DB_BACKUP_PATH")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                setDBBkUpPath(GlobalVarValue);
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }
                            else if(GlobalVarName.equals("AUTOBACKUP")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                if(GlobalVarValue.equalsIgnoreCase("Y")){
                                    setAutoBackup(true);
                                } else{
                                    setAutoBackup(false);
                                }
                            } 
                            else if(GlobalVarName.equals("Lang"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                String langOption = GlobalVarValue;
                                
                                try
                                {
                                    String countryOption = token.nextToken();
                                    BTrekLocale = new Locale(langOption, countryOption);
                                    BTrekRB = ResourceBundle.getBundle("properties/BTrek",BTrekLocale);
                                    System.out.println("Language Option: "+langOption+" "+countryOption);
                                } 
                                catch (Exception exx)
                                { 
                                    JOptionPane.showMessageDialog(null, BTrek.getRBString("errLanguage"), BTrek.getRBString("Message"), 1);
                                    System.exit(1);
                                }
                            }
                            
                            else if(GlobalVarName.equals("FactoryName")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                setFacName(GlobalVarValue);
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            } else if(GlobalVarName.equals("FactoryAddr")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                setFacAddr(GlobalVarValue);
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }
                            
                            /*else if(GlobalVarName.equals("ActivationKey")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                terrence
                                setActivationKey(GlobalVarValue);
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }*/
                            
                            else if(GlobalVarName.equals("COMPORT")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                /*setActivationKey(GlobalVarValue);terrence
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);*/
                            }
                            else if(GlobalVarName.equals("PieceRateDecimal"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                               // String num = "3";
                               // ResultSet sr=
                                BTrek.PcsRateDecPlace = Integer.parseInt(GlobalVarValue);
                            }
                            else if(GlobalVarName.equals("SAMDecimal"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                BTrek.SAMDecPlace = Integer.parseInt(GlobalVarValue);
                            } 
                            else if(GlobalVarName.equals("MoneyDecimal"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                BTrek.MoneyDecPlace = Integer.parseInt(GlobalVarValue);
                            } 
                            else if(GlobalVarName.equals("PayRateDecimal"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                
                                BTrek.PayRateDecPlace = Integer.parseInt(GlobalVarValue);
                            }
                            else if(GlobalVarName.equals("PRODLINE_IP")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
	
	                        BTrek.setIPAddress(GlobalVarValue); //set IPAddress for the productionline
	                        System.out.println("\nProdLine IPAddress: "+GlobalVarValue+"\n");
	                    }
                            if(GlobalVarName.equals("backuptimer"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                BTrek.setbackuptimer(Integer.parseInt(GlobalVarValue));
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }
                            if(GlobalVarName.equals("NORMAL"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                BTrek.SetupType_Normal=Boolean.parseBoolean(GlobalVarValue);
                               // BTrek.setbackuptimer(Integer.parseInt(GlobalVarValue));
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }  
                            if(GlobalVarName.equals("BRIDGE"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                BTrek.SetupType_Bridge=Boolean.parseBoolean(GlobalVarValue);
                               // BTrek.setbackuptimer(Integer.parseInt(GlobalVarValue));
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }  
                            if(GlobalVarName.equals("BUFFER"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                BTrek.SetupType_Buffer=Boolean.parseBoolean(GlobalVarValue);
                               // BTrek.setbackuptimer(Integer.parseInt(GlobalVarValue));
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            }  
//                            if(GlobalVarName.equals("TMonth"))
//                            {
//                                GlobalVarValue = token.nextToken();
//                                GlobalVarValue = GlobalVarValue.trim();
//                                BTrek.setExpireTMonth(GlobalVarValue);
//                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
//                            } 
//                            if(GlobalVarName.equals("TDay"))
//                            {
//                                GlobalVarValue = token.nextToken();
//                                GlobalVarValue = GlobalVarValue.trim();
//                                BTrek.setExpireTDay(GlobalVarValue);
//                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
//                            } 
                           //setActivationKey(ActivationKey);
                        }
                        catch (Exception exToken)
                        {
                            System.err.println("loadImagePathNLang: "+exToken);
                            
                            if(!GlobalVarName.equals("")){ 
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal")+GlobalVarName);
                            } else{
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal"));
                            }
                            System.exit(1);
                        }
                    }
                }
                br.close();
                fr.close();
                
                //System.out.println(" <<<<<<<<<< Done Loading Image Paths >>>>>>>>>> ");
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
    }
    private static void expiryDate(){
        try{
            //System.out.println(" <<<<<<<<<< Load Image Paths >>>>>>>>>> ");
            String SETUP_FILE_NAME = globalsetting();
           // System.out.println("golooooooooooooooobal"+SETUP_FILE_NAME);
           // String dataFolder = System.getenv("APPDATA");
           // String SETUP_FILE_NAME = dataFolder+"/setup/globalSetting.mrt";
           // String SETUP_FILE_NAME = "setup/globalSetting.mrt";
            //read the global setting file to initialise the database IP address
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
                            
                           
                            if(GlobalVarName.equals("TMONTH"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                BTrek.setExpireTMonth(GlobalVarValue);
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            } 
                            if(GlobalVarName.equals("TDay"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                BTrek.setExpireTDay(GlobalVarValue);
                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
                            } 
                           //setActivationKey(ActivationKey);
                        }
                        catch (Exception exToken)
                        {
                            System.err.println("loadImagePathNLang: "+exToken);
                            
                            if(!GlobalVarName.equals("")){ 
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal")+GlobalVarName);
                            } else{
                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal"));
                            }
                            System.exit(1);
                        }
                    }
                }
                br.close();
                fr.close();
                
                //System.out.println(" <<<<<<<<<< Done Loading Image Paths >>>>>>>>>> ");
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
    }
    public static void retflag(){
        checkF = 1;
        
    }
    public static short checkflag(){
        return checkF;
    }
    /****************************************
     * Main Function that start the entire application
     ****************************************/
  
  
    static JFrame waitFrame;
    public static void runApplication(){
        try {
            
            //retrive IP address and check if the instance of BTrek Exist. If so quit.
            
            /* Serial communication and UDP connection */
            bootFrontendClient();          //  bootSerialCom();
            
            
            /*Decimal Place Limiter*/
            bootDecimalConvert();
            
            BufferedImage splashPic = null;
            
            String splashFileName = "images/splash.jpg";
            File imagefile = new File(splashFileName);
            if (imagefile.exists()) 
            {
                splashPic = ImageIO.read(imagefile.toURL());
                if (splashPic == null){
                    System.err.println("Invalid input file format");
                    System.exit(1);
                } else{
                    System.out.println("\nRead image file successfully");
                }
            }else {
                System.out.println("Image file ["+splashFileName+"] not found -- exit");
                System.exit(1);
            }
          //  Splash.setProvider(new ImageSplash((Image)splashPic, true));
            Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Loading..", false));
            Splash.open();
            System.out.println("Open Splash");
            Splash_loaderPane = new Splash_loader();
            BTrek.getSplash_loader().open();
            
         
            create_DB_Access();
            //JOptionPane.showMessageDialog(null, "111", "111111", 1);
            initialise_global();
            
            Vector bridgeStnIpVec= new Vector();
            bridgeStnIpVec= BTrek.BridgeIPVector;

				  String localPCIP= InetAddress.getLocalHost().getHostAddress().toString();
                                        
            bridgeStnIpVec.add(localPCIP);																	 
            if(bridgeStnIpVec!=null)
            {
                for(int l=0;l<bridgeStnIpVec.size();l++)
                {
                   try
                   {                
                       String bridgeStnIP=bridgeStnIpVec.elementAt(l).toString();
                       SysLinkServer(bridgeStnIP);
                   }
                   catch(Exception ex)
                   {
                   }
                }
            }

            
            
            System.out.println("Complete Global Initialisation");
           // Splash.setNote("Load Global Variables", 13);
            getSplash_loader().setNote("Load Global Variables", 13);
            
            // need to boot help before calling create_MainFrame as it makes use
            // of help instance
            bootHelp();
            System.out.println("Load Help Successful");
            //Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Load Help", true));
           // Splash.setNote("Load Help", 26);
            getSplash_loader().setNote("Load Help", 26);
          //  boottcpsvadm9r();
      //      boottcpclient();//connect to server
            bootHelpTerm();
            System.out.println("Load Help Term");
//            Splash.setNote("Load Help Term", 35);
            getSplash_loader().setNote("Load Help Term", 35);
            //create and setup the main window
            create_MainFrame();
            System.out.println("create MainFrame");
//            Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Load Main Frame", true));
          //  Splash.setNote("Load Main Frame", 40);
            getSplash_loader().setNote("Load Main Frame", 40);
            bootchk_Sec_key();
            
            /******** initialise verifier ***********/
            SMCUtility.initialiseVerifier();
            
            /********  Start Booting each class ************/
            
            
            /* Menu 1 - setup */
            bootMainLogin();
            
            System.out.println("Load Main Login Successful");
//            Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Load Login Page", true));
           // Splash.setNote("Load Login Page",53);
            getSplash_loader().setNote("Load Login Page",53);
            System.out.println("create MainFrame");
            bootsetupLogin();
            System.out.println("Load setup Login Successful");
            
            bootWorkShift();
            System.out.println("Load WorkShift Successful");
//            Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Load WorkShift", true));
           // Splash.setNote("Load WorkShift",66);
             getSplash_loader().setNote("Load WorkShift",66);
            
         //   boottcpsvr();
         //   boottcpclient();
            
            System.out.println("Load WorkShift Successful");
           // Splash.setNote("Load WorkShift",70);
            getSplash_loader().setNote("Load WorkShift",70);
            bootUserAccount();
            System.out.println("Load User Account Setup Successful");
//            Splash.setNote("Load User Account Setup",80);
            getSplash_loader().setNote("Load User Account Setup",80);
            
            //Help Menu - About
            bootAbt();
            System.out.println("Load About Successful");
            
//            Splash.setNote("Load Completed", 100);
            getSplash_loader().setNote("Load Completed", 100);
            Splash.close();
            getSplash_loader().close();
            System.out.println("Close Splash");
            
            /********** finish booting  --> show GUI **************/
            bootExportImport_empdata();
            
            if(newSetup != null){
                newSetup.InitialSetUpFrame();
            } else{
                
                //initialise the database utility function
                //EWLClean.initSQL();
                EWLUTIL.initSQL();
                
                //**************olddatecopytotxtfile
           //     EWLUTIL.movetotxt(true);
            //    EWLUTIL.movetotxt_bundleRecord(true);
           //     EWLUTIL.movetotxt_NowDuration(true);
//               // EWLUTIL.movetotxt_loadbundle();
           //     EWLUTIL.movetotxt_QC();
                //************************************
                BTrek.getWorkShift().autoStartShift();
                BTrek.getMainLogin().showFrame();
                
            }            
        } catch (Exception e) {
            System.out.println(e);
        }
    }
      public static void getPE(String pp1, String pp2, String pp3){
        System.out.println("getPE");
        System.out.println("pe1 "+pp1);
        pe1 = pp1;
        pe2 = pp2;
        pe3 = pp3;
        System.out.println("getPE "+pe1);
    }
      
    public static void SysLinkServer(String IPAdd)
    {
        try
        {
           PreparedStatement psexelocal; 
           String exelocal ="EXEC sp_addlinkedserver @server = N'"+IPAdd+"',@srvproduct=N'SQL Server';  "+
                            "EXEC sp_addlinkedsrvlogin @useself='FALSE', @rmtsrvname='"+IPAdd+"', @rmtuser='sa',  @rmtpassword='1234'";
           psexelocal= BTrek.getDB().getPreStat(exelocal);
           psexelocal.executeUpdate();
        }
       
        catch(Exception ex)
        {
           System.err.println(ex.getMessage()); 
        }
    }  
    /*
     private static final JProgressBar progressBar = new JProgressBar();
     static void renderSplashFrame(Graphics2D g, int frame,String Message) {
      //  Insets b = progressBar.getInsets(); 
       // final String[] comps = {"SETUP", "WORKSHIFT", "DAY"};
      //  g.drawString("                                                  ", 150, 220);
        g.setComposite(AlphaComposite.Clear);
       // g.fillRect(150, 300,200,400);
        g.setPaintMode();
     //   g.setPaint(progressBar.getForeground());
        g.setColor(Color.BLACK);
       // g.setFont(new Font("TimesRoman", Font.PLAIN, 12)); 
        g.drawString(Message+"....", 150, 230);
      //  g.draw3DRect(150, 230, 20,20, true);
    }
    
    public static void runApplication_splash(){
        try {
            
            //retrive IP address and check if the instance of BTrek Exist. If so quit.
            
            /* Serial communication and UDP connection *
            bootFrontendClient();
            bootSerialCom();
            
            /*Decimal Place Limiter*
            bootDecimalConvert();
            //load_backupfile();
            //uncomment startThread for random
            //startThread();		//thread for ran
//           SplashScreen();
            
            SplashScreen splash =SplashScreen.getSplashScreen();
        if (splash == null) {
            System.out.println("SplashScreen.getSplashScreen() returned null");
            return;
        }
    
        Graphics2D g = splash.createGraphics();
        if (g == null) {
            System.out.println("g is null");
            return;
        }
         renderSplashFrame(g, 0,"Initial Loading");
      
         splash.update();
//        for(int i=0; i<10; i++) {
//            renderSplashFrame(g, i);
//            splash.update();
//             try {
//                Thread.sleep(90);
//            }
//            catch(InterruptedException e) {
//            }
//        }
//        splash.close();
            
            BufferedImage splashPic = null;
            
            String splashFileName = "images/splash.jpg";
            File imagefile = new File(splashFileName);
            if (imagefile.exists()) 
            {
                splashPic = ImageIO.read(imagefile.toURL());
            //    SplashScreen splash_image=ImageIO.read(imagefile.toURL());
                if (splashPic == null){
                    System.err.println("Invalid input file format");
                    System.exit(1);
                } else{
                    System.out.println("\nRead image file successfully");
                }
            }else {
                System.out.println("Image file ["+splashFileName+"] not found -- exit");
                System.exit(1);
            }
          
          //  Splash.setProvider(new ImageSplash((Image)splashPic, true));
         //  Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Loading..", true));
             
            Splash.open();
            System.out.println("Open Splash");
     
           // new ImageSplash((Image)splashPic).setNote("Intial");
            // global variable need to be retrive from database
            // first create database access and then initialise global variables
            
            create_DB_Access();
            initialise_global();
            System.out.println("Complete Global Initialisation");
           // Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Load Global Variables", true));
        //    Splash.getProvider().setNote("Load Global Variables");//ImageSplash(waitFrame, (Image)splashPic, "Loading..", true)
            renderSplashFrame(g, 13,"Load Global ");
            splash.update();
            Splash.setNote("Load Global Variables", 13);
            
            // need to boot help before calling create_MainFrame as it makes use
            // of help instance
            bootHelp();
            System.out.println("Load Help Successful");
            //Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Load Help", true));
            Splash.setNote("Load Help", 26);
             renderSplashFrame(g, 26,"Load Help");
            splash.update();
          //  boottcpsvadm9r();
      //      boottcpclient();//connect to server
            bootHelpTerm();
            System.out.println("Load Help Term");
            Splash.setNote("Load Help Term", 35);
            renderSplashFrame(g, 35,"Load Help Term");
            splash.update();
            //create and setup the main window
            create_MainFrame();
            System.out.println("create MainFrame");
//            Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Load Main Frame", true));
            Splash.setNote("Load Main Frame", 40);
            renderSplashFrame(g, 40,"create MainFrame");
            splash.update();
            bootchk_Sec_key();
            
            /******** initialise verifier ***********
            SMCUtility.initialiseVerifier();
            
            /********  Start Booting each class ************
            
            
            /* Menu 1 - setup *
            bootMainLogin();
            
            System.out.println("Load Main Login Successful");
//            Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Load Login Page", true));
            Splash.setNote("Load Login Page",53);
            renderSplashFrame(g, 53,"Load Login Page");
            splash.update();
            System.out.println("create MainFrame");
            bootsetupLogin();
            System.out.println("Load setup Login Successful");
            
            bootWorkShift();
            System.out.println("Load WorkShift Successful");
//            Splash.setProvider(new ImageSplash(waitFrame, (Image)splashPic, "Load WorkShift", true));
            Splash.setNote("Load WorkShift",66);
            renderSplashFrame(g, 66,"Load WorkShift");
            splash.update();
            
         //   boottcpsvr();
         //   boottcpclient();
            
            System.out.println("Load WorkShift Successful");
            Splash.setNote("Load WorkShift",70);
            renderSplashFrame(g, 70,"Load WorkShift");
            splash.update();
            bootUserAccount();
            System.out.println("Load User Account Setup Successful");
            Splash.setNote("Load User Account Setup",80);
            renderSplashFrame(g, 80,"Load User Account Setup");
            splash.update();
            
            //Help Menu - About
            bootAbt();
            System.out.println("Load About Successful");
            
            Splash.setNote("Load Completed", 100);
            renderSplashFrame(g, 100,"Load Completed");
            splash.update();
            splash.close();
            Splash.close();
            System.out.println("Close Splash");
            
            /********** finish booting  --> show GUI **************
            bootExportImport_empdata();
            
            if(newSetup != null){
                newSetup.InitialSetUpFrame();
            } else{
                
                //initialise the database utility function
                EWLClean.initSQL();
                EWLUTIL.initSQL();
                
                //**************olddatecopytotxtfile
                EWLUTIL.movetotxt(true);
                EWLUTIL.movetotxt_bundleRecord(true);
                EWLUTIL.movetotxt_loadbundle();
                EWLUTIL.movetotxt_QC();
                //************************************
                BTrek.getWorkShift().autoStartShift();
                BTrek.getMainLogin().showFrame();
                
            }            
        } catch (Exception e) {
            System.out.println(e);
        }
    }*/
    public static String globalsetting(){
        String dataFolder = System.getenv("APPDATA");
        String SETUP_FILE_NAME = dataFolder+"/SMC/Online/setup/globalSetting.mrt";
        //System.out.println("SETUP_FILE_NAME (globalsetting) " + SETUP_FILE_NAME);
        return SETUP_FILE_NAME;
    }
    public static String globalsetting2(){
        String dataFolder = System.getenv("APPDATA");
        String SETUP_FILE_NAME = dataFolder+"/SMC/Online/setup/globalSetting2.mrt";
        return SETUP_FILE_NAME;
    }
   public static String applicationsetting()
   {
        String dataFolder = System.getenv("APPDATA");
        String SETUP_FILE_NAME =" ";
        File dir=new File(dataFolder+"/SMC/Online/ApplicationSetting");
        
        if(dir.exists())
            SETUP_FILE_NAME = dataFolder+"/SMC/Online/ApplicationSetting/SMARTMRTSetting.MRT";
        else
            SETUP_FILE_NAME = dataFolder+"/SMC/Online/SMARTMRTSetting.MRT";
       //System.out.println("SETUP_FILE_NAME (applicationSetting.ini) " + SETUP_FILE_NAME);
        return SETUP_FILE_NAME;
    }
   
//   private static void load_backupfile(){
//        try{
//            String GlobalVarName = "";
//             String GlobalVarValue = "";
//            //System.out.println(" <<<<<<<<<< Load Image Paths >>>>>>>>>> ");
//            String SETUP_FILE_NAME = globalsetting();
//            File setupFile = new File(SETUP_FILE_NAME);
//            String newLine = new String();
//            if(setupFile.exists()){
//                FileReader fr     = new FileReader(setupFile);
//                BufferedReader br = new BufferedReader(fr);
//                
//                while ((newLine = br.readLine()) != null) {
//                    //System.out.println(newLine);
//                    if(newLine.trim().equals("")){
//                        //System.out.println("\tEmpty line");
//                    } else if(newLine.charAt(0) == '/'){
//                        //System.out.println("\tIgnore Comment Line");
//                    } else{
//                        //System.out.println("\t"+newLine);
//                        StringTokenizer token = new StringTokenizer(newLine, "=");
//                        
//                        
//                        try{
//                            GlobalVarName = token.nextToken();
//                            GlobalVarName = GlobalVarName.trim();
//                            
//                            if(GlobalVarName.equals("DB_BACKUP_PATH")){
//                                GlobalVarValue = token.nextToken();
//                                GlobalVarValue = GlobalVarValue.trim();
//                                System.out.println(GlobalVarName+" : "+GlobalVarValue);
//                            }
//                        }
//                        catch (Exception exToken)
//                        {
//                            System.err.println("loadImagePathNLang: "+exToken);
//                            
//                            if(!GlobalVarName.equals("")){ 
//                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal")+GlobalVarName);
//                            } else{
//                                JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal"));
//                            }
//                            System.exit(1);
//                        }
//                    }
//                }
//                br.close();
//                fr.close();
//                
//                //System.out.println(" <<<<<<<<<< Done Loading Image Paths >>>>>>>>>> ");
//            }
//            
//            int month,yyyy;
//            GregorianCalendar date = new GregorianCalendar();      
//            month = date.get(Calendar.MONTH);
//            yyyy = date.get(Calendar.YEAR);
//            month = month+1;
//            System.out.println("Current month is  " + month + ","+yyyy);
//            
//            String path="";
//             File dir=new File(GlobalVarValue);
//             if (!dir.exists())
//             {
//                dir.mkdir();
//             } 
//             File dir1=new File(GlobalVarValue+"/M_"+yyyy+month);
//             if (!dir1.exists())
//             {
//                dir1.mkdir();
//             }
//            
//        } catch (Exception ex){
//            System.out.println(ex);
//        }
//    }
//   
    public static String dongle_globalsetting()
    {
        String dataFolder = System.getenv("APPDATA");
        String SETUP_FILE_NAME = dataFolder+"/SMC/Online/setup/Setup.MRT";
      //  System.out.println("SETUP_FILE_NAME (globalsetting) " + SETUP_FILE_NAME);
        return SETUP_FILE_NAME;
    }
    //String dataFolder2 = System.getenv("APPDATA");
    //String SETUP_FILE_NAME2 = dataFolder2+"/setup/globalSetting2.mrt";
    
    public static String getRBString(String key)
    {
        String rtnValue = "";
        try 
        {
            if(BTrekRB != null)
            {
                rtnValue = BTrekRB.getString(key);
            } 
            else
            {
                rtnValue = "Message_Null";
            }
        } 
        catch (Exception ex)
        {
            System.out.print("Resource Bundle Error!\n"+ex);
           // JOptionPane.showMessageDialog(null,"Resource Bundle Error!\n"+ex);
            
            rtnValue = "Message_Err!!";
        }
        return rtnValue;
    }

    public static void selfTerminate(){
        System.exit(1);
    }
 
    public static void runWithSecurity()
    {
        expiryDate();
        runwithdongleflag=1;
        BTrekLog.openLogFile();
        loadActivationKey();
        if(KeyFoundFlag)
        {
            //runActKeyChk();
           runActKeyChk_4nd();
        }
    }
    
    public static void runActKeyChk()
    {
        Rockey4Setup Rockey4Setup = new Rockey4Setup();
        if (Rockey4Setup.CheckRockey(BTrek.getActivationKey()))
        {
        //if (Rockey4Setup.CheckRockey(ActivationKey)){
            try
            {
               saveActKey(actKeyTxt.getText().trim());           
            }
            catch(Exception ex)
            {
                
            }
            runApplication();
        }
        else
        {
            try
            {
                BTrek.activationKeyFrame.setVisible(true);
            }
            catch(Exception ex)
            {
                BTrek.gettcpclient().sendData("closeserver!");
                try 
                {
                    Thread.sleep(500);
                } 
                catch (InterruptedException ex1)
                {
                    Logger.getLogger(BTrek.class.getName()).log(Level.SEVERE, null, ex1);
                }
                System.exit(1);
            }
        }
    }
    
   public static void runActKeyChk_4nd()
   {
        //runApplication();
        Rockey4ndSetup Rockey4ndSetup = new Rockey4ndSetup();
        
        if(Rockey4ndSetup.CheckRockey(BTrek.getActivationKey()))
        {
           // if (Rockey4Setup.CheckRockey(ActivationKey)){
            try
            {
               saveActKey(actKeyTxt.getText().trim());           
            }
            catch(Exception ex)
            {
                
            }
            runApplication();
        }
        else
        {
            try
            {
                BTrek.activationKeyFrame.setVisible(true);
            }
            catch(Exception ex)
            {
                BTrek.gettcpclient().sendData("closeserver!");
                try 
                {
                    Thread.sleep(500);
                } 
                catch (InterruptedException ex1)
                {
                    Logger.getLogger(BTrek.class.getName()).log(Level.SEVERE, null, ex1);
                }
                System.exit(1);
            }
        }
   }
      //To copy the Data from globalSetting.MRT
    static String FactoryName1="";
    static String ip="";
    static String FactoryNo="";
    static String BuildingNo="";
    static String FloorNo="";
    static String SectionNo="";
    static long Timer=0;
    static String Enabled="";
    static String ServerUsername="";
    static String ServerPassword="";
    static String DatabaseName="";
    static String Database="";
    static String TNSPath="";
    static String TNSName="";
    
    
    static String RemoteIPAddress="";
    static String LoadingStop="";
    static String RemoteUsername="";
    static String RemotePassword="";
    static long FastTimer=0;
    static long SlowTimer=0;
    //Getting the Path from the current user
    static String dataFolder = System.getenv("APPDATA");
    //Redirecting to the globalSetting.MRT file
    static String SETUP_FILE_NAME = dataFolder+"/SMC/Online/setup/globalSetting.mrt";
    //Opening the globalSetting.MRT file
    static File setupFile = new File(SETUP_FILE_NAME);
    static int i=0;
    static int result=0;
    static private void getGlobalData()
    {
        try
        {
            String newLine = new String();
            //Checking if the globalSetting.MRT file Exists
            if(setupFile.exists())
            {
                //Reading the globalSetting.MRT file
                FileReader fr     = new FileReader(setupFile);
                //Copying the data from the File Reader to BufferedReader
                BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(setupFile), "UTF-8"));
                //Checking if there is any Data in the globalSetting.MRT file
                while ((newLine = br.readLine()) != null) 
                {
                    //Checking if End of Line
                    if(newLine.trim().equals(""))
                    {
                        
                    }
                    //Redirecting the control to the next Line
                    else if(newLine.charAt(0) == '/')
                    {
                        
                    }
                    else
                    {
                        //Checking each line
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = "";
                        String GlobalVarValue = "";
                        //Trimming the line before '='
                        GlobalVarName = token.nextToken();
                        GlobalVarName = GlobalVarName.trim();
                        //Checking each Line to the Specified value
                        //if the specified value is Same then trimming the line after '=' and copying the text to varialble
                        if(GlobalVarName.equals("ServerEnabled"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            Enabled=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("FactoryName"))
                        {
			    GlobalVarValue = token.nextToken();
		            GlobalVarValue = GlobalVarValue.trim();
                            FactoryName1= GlobalVarValue;
		        }
                        else if(GlobalVarName.equals("ConsolidationServerIP"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            ip=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("ConsolidationServerDatabaseName"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            DatabaseName=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("FactoryNo"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            FactoryNo=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("BuildingNo"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            BuildingNo=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("FloorNo"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            FloorNo=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("SectionNo"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            SectionNo=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("Timer"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            Timer=Long.parseLong(GlobalVarValue);
                            i=1;
                        }
                        else if(GlobalVarName.equals("ServerUsername"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            ServerUsername=GlobalVarValue;
                        }
                        else if(GlobalVarName.equals("ServerPassword"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            ServerPassword=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("ServerDatabaseName"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            DatabaseName=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("TNSNamePath"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            TNSPath=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("TNSName"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            TNSName=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("Database"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            Database=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("RemoteIPAddress"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            RemoteIPAddress=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("LoadingStop"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            LoadingStop=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("RemoteUsername"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            RemoteUsername=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("RemotePassword"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            RemotePassword=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("FastTimer"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            FastTimer=Long.parseLong(GlobalVarValue);
                            i=1;
                        }
                        else if(GlobalVarName.equals("SlowTimer"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            SlowTimer=Long.parseLong(GlobalVarValue);
                            i=1;
                        }
		    }
                }
            }
        }
        catch(Exception e) 
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage(e);
            final JDialog dialog = jop.createDialog(null, "Error : "+e);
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
    static private void getExportData() throws IOException
    { 
        //Declare variables to copy the Data from ONLINE_LOCALDB
        int flag=0;
        String prodline="";
        Date curwkdate;
        String empid = "";
        String empfname = "";
        String emplname = "";
        int shift = 0;
        String stationid="";
        String prodid="";
        String opcode="";
        String opdesc="";
        Date startworktime;
        Date endworktime;
        int piececnt=0;
        int bundlecnt=0;
        BigDecimal piecerate;
        BigDecimal sam;
        String skilllevel="";
        BigDecimal percentdev;
        BigDecimal dailybonus;
        BigDecimal normalrate;
        BigDecimal overtimerate;
        int count=0;
        //ip="localhost";
        //Get current working date
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
	Date date = new Date();
        int workduration=0;
        //Get Date to Create folders for every month
        Date date3 = new Date() ;
        SimpleDateFormat dateFormat3 = new SimpleDateFormat("MMMM yyyy") ;
        //Get the path of the log file
        File path = new File("C:\\SMARTMRT\\Remote_Database_Logs\\"+dateFormat3.format(date3));
        if (!path.exists()) 
        {
            if (path.mkdirs()) 
            {
                //Create the directory if does not exists
                System.out.println("Directory is created!");
            } 
        }
        //Get date to create the file everyday
        Date date1 = new Date() ;
        SimpleDateFormat dateFormat1 = new SimpleDateFormat("yyyyMMdd") ;
        //create log file for current date
        File file = new File(path+"\\Logs_"+dateFormat1.format(date1) + ".txt") ;
        //printwriter to write the log info
        PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(file, true)));
        Date date2 = new Date() ;
        //Get date to add the log timings
        SimpleDateFormat dateFormat2 = new SimpleDateFormat("E, dd MMMM yyyy HH:mm:ss z") ;
        try 
        {
            //Connecting to ONLINE_LOCALDB
            Connection conn = null;
            conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_LOCALDB; user=sa; password=1234;");
            //Connecting to Remote Server Database
            Connection conn1=null;
            if(Database.equals("MSSQL"))
            {
                String conUrl1 = "jdbc:sqlserver://"+ip+"; databaseName="+DatabaseName+"; user="+ServerUsername+"; password="+ServerPassword+";";
                conn1 = DriverManager.getConnection(conUrl1);
                //write into log file
                out.println(dateFormat2.format(date2)+"  :    Connected to Remote Database :"+ip);
            }
            else if(Database.equals("Oracle"))
            {
                System.setProperty("oracle.net.tns_admin", TNSPath);
                String dbURL = "jdbc:oracle:thin:@"+TNSName;
                Class.forName ("oracle.jdbc.OracleDriver");
                // connect remote
                conn1 = DriverManager.getConnection(dbURL, ServerUsername, ServerPassword);
                //write into log file
                out.println(dateFormat2.format(date2)+"  :    Connected to Remote Database :"+TNSName);
            }
            Statement stmt1 = conn1.createStatement();
            //write into log file
            //Checking if Connected to ONLINE_LOCALDB
            if(conn!=null)
            {
                 //Select Query to get the data from the EWL table from ONLINE_LOCALDB
                Statement stmt = conn.createStatement();
                
                ResultSet rs = stmt.executeQuery("Select E.ProdLine, E.CurWkDate, "+
                "E.EmpID, E.EmpFName, E.EmpLName, "+
                "E.Shift, E.StationID, E.ProdID, "+
                "E.OpCode, E.OpDesc,E.StartWorkTime,E.EndWorkTime, "+
                "E.PieceCnt, E.BundleCnt, E.PieceRate, E.SAM, E.SkillLevel, "+
                "E.PercentDev, E.DailyBonus, E.NormalRate, E.OverTimeRate, E.WorkDuration "+
                "FROM EWL E ;");// Where CURWKDATE='"+dateFormat.format(date)+"';");
                //Checking if there is any data in the EWL table
                while (rs.next()) 
                { 
                   //Copying the Data from the EWL table to declared variables 
                   prodline = rs.getString("PRODLINE");
                   curwkdate = rs.getDate("CURWKDATE");
                   empid = rs.getString("EMPID");
                   empfname = rs.getString("EMPFNAME");
                   emplname = rs.getString("EMPLNAME");
                   shift = rs.getInt("SHIFT");
                   stationid=rs.getString("STATIONID");
                   prodid=rs.getString("PRODID");
                   opcode=rs.getString("OPCODE");
                   opdesc=rs.getString("OPDESC");
                   startworktime=rs.getDate("STARTWORKTIME");
                   endworktime=rs.getDate("ENDWORKTIME");
                   piececnt=rs.getInt("PIECECNT");
                   bundlecnt=rs.getInt("BUNDLECNT");
                   piecerate=rs.getBigDecimal("PIECERATE");
                   sam=rs.getBigDecimal("SAM");
                   skilllevel=rs.getString("SKILLLEVEL");
                   percentdev=rs.getBigDecimal("PERCENTDEV");
                   dailybonus=rs.getBigDecimal("DAILYBONUS");
                   normalrate=rs.getBigDecimal("NORMALRATE");
                   overtimerate=rs.getBigDecimal("OVERTIMERATE");
                   workduration=rs.getInt("WORKDURATION");
                   //Checking if Connected to Remote Server Database
                   if(conn1!=null)
                   {
                       //Deleting the all already Exixting Data from the MRT_Export table from Remote Server Database
                        if(flag==0)
                        {
                            //Checking if already Deleted the records
                            flag=1;
                             //SQL Command to delete the data from the MRT_Export Table if the conditions the match 
                            stmt1.executeUpdate("Delete from MRT_Export where FACTORYNAME='"+FactoryName1+"' and FACTORYNO='"+FactoryNo+"' and BUILDINGNO='"+BuildingNo+"' and FLOORNO='"+FloorNo+"' and SECTIONNO='"+SectionNo+"' and PRODLINE='"+prodline+"'");// and CURWKDATE='"+curwkdate+"'");
                        }
                        //Inserting the data from the EWL of ONLINE_LOCALDB to the MRT_Export table of Remote Server Database
                        if(Database.equals("MSSQL"))
                        {
                            result=stmt1.executeUpdate("INSERT INTO MRT_Export " + "VALUES ('"+FactoryName1+"','"+FactoryNo+"','"+BuildingNo+"','"+FloorNo+"','"+SectionNo+"', '"+prodline+"', '"+curwkdate+"', '"+empid+"', '"+empfname+"','"+emplname+"',"+shift+",'"+stationid+"','"+prodid+"','"+opcode+"','"+opdesc+"','"+startworktime+"','"+endworktime+"','"+piececnt+"','"+bundlecnt+"','"+piecerate+"','"+sam+"','"+skilllevel+"','"+percentdev+"','"+dailybonus+"','"+normalrate+"','"+overtimerate+"','"+workduration+"')");
                            if(result==1)
                            {
                                count++;
                            }
                        }
                        else if(Database.equals("Oracle"))
                        {
                            result=stmt1.executeUpdate("INSERT INTO MRT_Export " + "VALUES ('"+FactoryName1+"','"+FactoryNo+"','"+BuildingNo+"','"+FloorNo+"','"+SectionNo+"', '"+prodline+"',TO_DATE('"+curwkdate+"','YYYY-MM-DD'),'"+empid+"','"+empfname+"','"+emplname+"',"+shift+",'"+stationid+"','"+prodid+"','"+opcode+"','"+opdesc+"',TO_DATE('"+startworktime+"','YYYY-MM-DD'),TO_DATE('"+endworktime+"','YYYY-MM-DD'),'"+piececnt+"','"+bundlecnt+"','"+piecerate+"','"+sam+"','"+skilllevel+"','"+percentdev+"','"+dailybonus+"','"+normalrate+"','"+overtimerate+"','"+workduration+"')");
                            if(result==1)
                            {
                                count++;
                            }
                        }
                   }
                }
           } 
            //write into log file
           out.println(dateFormat2.format(date2)+"  :    "+count+" Records Updated");
            //Closing the Connections from the Database
           conn.close();
           conn1.close();           
        }         
        catch(Exception e) 
        {
            //Message Box to show the error
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage("Invalid Server IPAddress :"+ip);
            final JDialog dialog = jop.createDialog(null, "Error : "+e);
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
            out.println(dateFormat2.format(date2)+"  :    Error : "+e);
        }
        finally
        {
            //close the log file
            out.close();
        }
    }
    
    static private void inputGlobalSetting() throws IOException
    {
        //printwriter to write the globalSetting.mrt info
        PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(setupFile, true)));
        //add following fields in the globalSetting.mrt file
//        out.println("//-------------------------------------------------");
//        out.println("//---------------Remote Database Details----------------------");
//        out.println("//-------------------------------------------------");
//        out.println("ConsolidationServerIP=127.0.0.1");
//        out.println("ServerEnabled=FALSE");
//        out.println("ServerUsername=sa");
//        out.println("ServerPassword=1234");
//        out.println("ServerDatabaseName=MRT");
//        out.println("FactoryNo=2");
//        out.println("BuildingNo=1");
//        out.println("FloorNo=1");
//        out.println("SectionNo=3");
//        out.println("Timer=30");
//        out.println("TNSNamePath=Path");
//        out.println("TNSName=Name");
//        out.println("Database=MSSQL");
        out.println("");
        out.println("");
        out.println("//-----------------------------------------------------------");
        out.println("//---------------Loading Quantity----------------------");
        out.println("//-------------------------------------------------");
        out.println("RemoteIPAddress=127.0.0.1");
        out.println("LoadingStop=FALSE");
        out.println("RemoteUsername=sa");
        out.println("RemotePassword=1234");
        out.println("FastTimer=10");
        out.println("SlowTimer=30");
        out.close();
    }
    
    static private void GlobalSetting_LoadLimit() throws IOException
    {
        //printwriter to write the globalSetting.mrt info
        PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(setupFile, true)));
        //add following fields in the globalSetting.mrt file
        out.println("//-------------------------------------------------");
        out.println("//---------------Load Limit Details----------------------");
        out.println("//-------------------------------------------------");
        out.println("LoadLimitIP=127.0.0.1");
        out.println("LoadLimitEnabled=FALSE");
        out.println("LoadLimitUsername=sa");
        out.println("LoadLimitPassword=1234");
        out.close();
    }
    
    static private void LoadLimitData()
    {
        try
        {
            String newLine = new String();
            //Checking if the globalSetting.MRT file Exists
            if(setupFile.exists())
            {
                //Reading the globalSetting.MRT file
                FileReader fr     = new FileReader(setupFile);
                //Copying the data from the File Reader to BufferedReader
                BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(setupFile), "UTF-8"));
                //Checking if there is any Data in the globalSetting.MRT file
                while ((newLine = br.readLine()) != null) 
                {
                    //Checking if End of Line
                    if(newLine.trim().equals(""))
                    {
                        
                    }
                    //Redirecting the control to the next Line
                    else if(newLine.charAt(0) == '/')
                    {
                        
                    }
                    else
                    {
                        //Checking each line
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = "";
                        String GlobalVarValue = "";
                        //Trimming the line before '='
                        GlobalVarName = token.nextToken();
                        GlobalVarName = GlobalVarName.trim();
                        //Checking each Line to the Specified value
                        //if the specified value is Same then trimming the line after '=' and copying the text to varialble
                        if(GlobalVarName.equals("LoadLimitIP"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            Enabled=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("LoadLimitEnabled"))
                        {
			    GlobalVarValue = token.nextToken();
		            GlobalVarValue = GlobalVarValue.trim();
                            FactoryName1= GlobalVarValue;
		        }
                        else if(GlobalVarName.equals("LoadLimitUsername"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            ip=GlobalVarValue;
                            i=1;
                        }
                        else if(GlobalVarName.equals("LoadLimitPassword"))
                        {
			    GlobalVarValue = token.nextToken();
                            GlobalVarValue = GlobalVarValue.trim();
                            DatabaseName=GlobalVarValue;
                            i=1;
                        }                        
		    }
                }
            }
        }
        catch(Exception e) 
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage(e);
            final JDialog dialog = jop.createDialog(null, "Error : "+e);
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
    static public void getEWLData() throws IOException
    {        
        try 
        {
            Date date2 = new Date() ;
            SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
            Date date = new Date() ;
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
            String d1=dateFormat.format(date);
            String d2=dateFormat2.format(date2);
            //Get Date to Create folders for every month
            Date date3 = new Date() ;
            SimpleDateFormat dateFormat3 = new SimpleDateFormat("MMMM yyyy") ;
            //Get the path of the log file
            File path = new File("C:\\SMARTMRT\\MGIS\\"+dateFormat3.format(date3));
            if (!path.exists()) 
            {
                if (path.mkdirs()) 
                {
                    //Create the directory if does not exists
                    System.out.println("Directory is created!");
                } 
            }
            //Get date to create the file everyday
            Date date1 = new Date() ;
            SimpleDateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd") ;
            //create log file for current date
            File file = new File(path+"\\Logs_"+dateFormat1.format(date1) + ".txt") ;
            //printwriter to write the log info
            PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(file, true)));
            Date date4 = new Date() ;
            //Get date to add the log timings
            SimpleDateFormat dateFormat4 = new SimpleDateFormat("E, dd MMMM yyyy HH:mm:ss z") ;
            String mono="";
            String designcode="";
            String prodline="0";
            String opcode="";            
            int i=0;
            int count=0;
            int len;
            int load=0;
            int unload=0;
            int total_load=0;
            int total_unload=0;
            Statement st= connect.createStatement();
            Statement st1=connect.createStatement();            
            ResultSet rs1;
//          st.executeUpdate("CREATE LOGIN test WITH PASSWORD = '1234';" +
//                                "    CREATE USER [test] FOR LOGIN [test];" +
//                                "    EXEC master..sp_addsrvrolemember @loginame = N'test', @rolename = N'sysadmin';");
            ResultSet rs= st.executeQuery("select distinct E.MONO,E.DESIGNCODE,E.PRODLINE from ONLINE_LOCALDB.dbo.EWL E where CURWKDATE>='"+d1+" 00:00:00' AND CURWKDATE <= '"+d2+"';");
            while(rs.next())
            {
                opcode="";
                mono=rs.getString("MONO");
                designcode=rs.getString("DESIGNCODE");
                prodline = rs.getString("PRODLINE");
                rs1=st1.executeQuery("select DS.OPCODE,SEQNO from ONLINE_GLOBALDB.dbo.DESIGNSEQ DS where DS.DESIGNCODE='"+designcode+"' order by SEQNO;");
                while(rs1.next())
                {
                    opcode=opcode+rs1.getString("OPCODE")+",";
                }
                 opcode = opcode.substring(0, opcode.length() - 1);
                 String[] Str = opcode.split(",", -2); 
                 len=Str.length;
                 rs1=st1.executeQuery("select SUM(E.PIECECNT) as TOTAL_LOADING from ONLINE_LOCALDB.dbo.EWL E where E.OPCODE='"+Str[0]+"' and MONO='"+mono+"' and CURWKDATE>='"+d1+" 00:00:00' AND CURWKDATE <= '"+d2+"' group by E.PRODLINE;");
                 if(rs1.next())
                 {                     
                     load=rs1.getInt("TOTAL_LOADING");
                 }
                 else
                 {
                     load=0;
                 }
                 rs1=st1.executeQuery("select SUM(E.PIECECNT) as TOTAL_UNLOADING from ONLINE_LOCALDB.dbo.EWL E where E.OPCODE='"+Str[len-1]+"' and MONO='"+mono+"' and CURWKDATE>='"+d1+" 00:00:00' AND CURWKDATE <= '"+d2+"' group by E.PRODLINE;");
                 if(rs1.next())
                 {
                     unload=rs1.getInt("TOTAL_UNLOADING");
                 }
                 else 
                 {
                     unload=0;
                 }
                 total_load=total_load+load;
                 total_unload=total_unload+unload;
                 getMO(Str[0],Str[len-1],mono,d1,d2);
                 
            }
            out.println(dateFormat4.format(date4)+"  :    Connected to Remote Server "+ip);
            out.println(dateFormat4.format(date4)+"  :    Prodduction Line : "+prodline);
            out.println(dateFormat4.format(date4)+"  :    Total Loaded : "+total_load);
            out.println(dateFormat4.format(date4)+"  :    Total Unloaded : "+total_unload);
//          Insert to total production
            if(prodline!="0")
            {
                Connection conn1;
                conn1 = DriverManager.getConnection("jdbc:sqlserver://"+ip+";databaseName=ONLINE_LOCALDB; user=sa; password=1234;");
                Statement st2=conn1.createStatement();
                i=st2.executeUpdate("insert into MRT.dbo.TOTAL_PRODUCTION VALUES ('"+prodline+"',"+total_load+","+total_unload+",'"+dateFormat2.format(date2)+"','Y')");
                if(i>0)
                {
                    st2.executeUpdate("delete from MRT.dbo.TOTAL_PRODUCTION where EDIT_FLAG='N'");
                    st2.executeUpdate("update MRT.dbo.TOTAL_PRODUCTION set EDIT_FLAG='N' where EDIT_FLAG='Y' and LINE_NO='"+prodline+"' and DATE>='"+d1+" 00:00:00'");
                    st2.executeUpdate("delete from MRT.dbo.PRODUCTION_DETAILS where EDIT_FLAG='N' and LINE_NO='"+prodline+"'");
                    st2.executeUpdate("update MRT.dbo.PRODUCTION_DETAILS set EDIT_FLAG='N' where EDIT_FLAG='Y' and LINE_NO='"+prodline+"' and DATE>='"+d1+" 00:00:00'");                   
                }                
            }
             out.close();                        
        } 
        catch (SQLException ex) 
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage("Error BTrek.getEWLData() : "+ex);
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
    public static void getMO(String first, String last,String MO,String d1,String d2)
    {
        try 
        {
            Connection conn1;
            conn1 = DriverManager.getConnection("jdbc:sqlserver://"+ip+";databaseName=ONLINE_LOCALDB; user=sa; password=1234;");
            Statement st3=conn1.createStatement();
            String mono="";        
            int moload=0;
            int mounload=0;
            String prodid="";
            String Sizes="";
            String color="";
            int i=0;
            Statement st= connect.createStatement();
            Statement st1=connect.createStatement();
            Statement st2=connect.createStatement();
            ResultSet rs1;
            ResultSet rs2;
            ResultSet rs= st.executeQuery("select distinct PRODID,MONO,SIZE,COLOR from ONLINE_LOCALDB.dbo.EWL where MONO='"+MO+"' and CURWKDATE>='"+d1+" 00:00:00' AND CURWKDATE <= '"+d2+"';");
            while(rs.next())
            {
                prodid=rs.getString("PRODID");
                mono=rs.getString("MONO");
                Sizes=rs.getString("SIZE");
                color=rs.getString("COLOR");
                rs1=st1.executeQuery("select * from ONLINE_GLOBALDB.dbo.MOQUANTITY where SIZES='"+Sizes+"' and MONO='"+mono+"' and DESIGNCOLOR='"+color+"';");
                while(rs1.next())
                {      
                    rs2=st2.executeQuery("select SUM(E.PIECECNT) as TOTAL_LOADING from ONLINE_LOCALDB.dbo.EWL E where OPCODE='"+first+"' and PRODID='"+prodid+"' and CURWKDATE>='"+d1+" 00:00:00' AND CURWKDATE <= '"+d2+"' group by PRODID;");
                    if(rs2.next())
                    {
                        moload=rs2.getInt("TOTAL_LOADING");                        
                    }
                    else
                    {
                        moload=0;
                    }                    
                    rs2=st2.executeQuery("select SUM(E.PIECECNT) as TOTAL_UNLOADING from ONLINE_LOCALDB.dbo.EWL E where OPCODE='"+last+"' and PRODID='"+prodid+"' and CURWKDATE>='"+d1+" 00:00:00' AND CURWKDATE <= '"+d2+"' group by PRODID;");
                    if(rs2.next())
                    {
                        mounload=rs2.getInt("TOTAL_UNLOADING");
                    }
                    else
                    {
                        mounload=0;
                    }
                    if(moload!=0 || mounload!=0)
                    {                        
//                      Insert to total production
                        i=st3.executeUpdate("insert into MRT.dbo.PRODUCTION_DETAILS VALUES ('"+rs1.getString("PRODLINE")+"','"+rs1.getString("MONO")+"','"+rs1.getString("DESIGNCOLOR")+"','"+rs1.getString("SIZES")+"','"+rs1.getString("SETID")+"','"+rs1.getString("SETSIZE")+"','"+rs1.getString("ARTICLEID")+"','"+rs1.getString("ARTICLESIZE")+"','"+rs1.getString("PROCESS")+"','"+rs1.getString("DESIGNID")+"','"+rs1.getString("BLEND")+"','"+rs1.getString("CONSTRUCTION")+"','"+rs1.getString("JACQUARD")+"','"+rs1.getString("LOOM")+"','"+rs1.getString("FINISHW")+"','"+d2+"','"+rs1.getString("ORDERQTTY")+"','"+moload+"','"+mounload+"','Y')");
                        if(i>0)
                        {
                            
                        }                        
                    }                                       
                }              
            }            
        } 
        catch (SQLException ex) 
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage("Error BTrek.getMO() : "+ex);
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
    
    static public void gettotalloaded() throws IOException, InterruptedException
    {        
        try 
        {            
            String mono="";
            String color="";
            String size="";
            String designcode="";
            String prodid="0";
            String opcode="";            
            int i=0;
            int count=0;
            int len;
            int load=0;
            int total_load=0;
            Statement st= connect.createStatement();
            Statement st1=connect.createStatement();            
            ResultSet rs1;
            Statement st2=connect.createStatement();            
            ResultSet rs2;
//          st.executeUpdate("CREATE LOGIN test WITH PASSWORD = '1234';" +
//                                "    CREATE USER [test] FOR LOGIN [test];" +
//                                "    EXEC master..sp_addsrvrolemember @loginame = N'test', @rolename = N'sysadmin';");
            ResultSet rs= st.executeQuery("select distinct PRODID,DESIGNCODE from ONLINE_LOCALDB.dbo.STATIONASSIGN where CURLOADING='Y';");
            while(rs.next())
            {
                int qtty=1;
                opcode="";
                total_load=0;
                load=0;
                prodid = rs.getString("PRODID"); 
                designcode=rs.getString("DESIGNCODE");
                rs1=st1.executeQuery("select DS.OPCODE,SEQNO from ONLINE_GLOBALDB.dbo.DESIGNSEQ DS where DS.DESIGNCODE='"+designcode+"' order by SEQNO;");
                while(rs1.next())
                {
                    opcode=opcode+rs1.getString("OPCODE")+",";
                }
                opcode = opcode.substring(0, opcode.length() - 1);
                String[] Str = opcode.split(",", -2); 
                len=Str.length;
                rs2=st2.executeQuery("select distinct E.MONO,E.COLOR,E.SIZE from ONLINE_LOCALDB.dbo.EWL E where PRODID='"+prodid+"';");
                if(rs2.next())
                {
                    mono=rs2.getString("MONO");
                    color=rs2.getString("COLOR");
                    size=rs2.getString("SIZE");
                }
                rs1=st1.executeQuery("select SUM(E.PIECECNT) as TOTAL_LOADING from ONLINE_LOCALDB.dbo.EWL E where E.OPCODE='"+Str[0]+"' and MONO='"+mono+"' and COLOR='"+color+"' and SIZE='"+size+"' group by E.PRODLINE;");
                if(rs1.next())
                {                     
                    load=rs1.getInt("TOTAL_LOADING");
                }
                else
                {
                    load=0;
                }
                total_load=total_load+load;
                rs1=st1.executeQuery("select ORDERQTTY from ONLINE_GLOBALDB.dbo.MOQUANTITY where MONO='"+mono+"' and DESIGNCOLOR='"+color+"' and SIZES='"+size+"';");
                if(rs1.next())
                {                     
                    qtty=rs1.getInt("ORDERQTTY");
                }
                if(total_load>qtty)
                {
                    Thread.sleep(5000);                    
                    prodassignframe.Refreshgrid(prodid,qtty); 
                    //UIManager um=new UIManager();
                    //um.put("Panel.background",Color.red);
                    JOptionPane.showMessageDialog(null,"Maximum Order Quantity Reached Loading Stopped for STM : "+mono,"SmartMRT",JOptionPane.INFORMATION_MESSAGE);
                    //JOptionPane.showMessageDialog(null,"Maximum Order Quantity Reached Loading Stopped for STM : "+mono, "Order Quantity Reached", 1);
                }                 
            }
        } 
        catch (SQLException ex) 
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage("Error BTrek.getEWLData() : "+ex);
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
    
    static Connection conn;
    static public void getGlobalConnection()
    {        
        try 
        {
            conn = DriverManager.getConnection("jdbc:sqlserver://"+RemoteIPAddress+";databaseName=MRT; user="+RemoteUsername+"; password="+RemotePassword+";");   
        } 
        catch (SQLException ex)
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage("Error BTrek.getGlobalConnection() : Unable to Connect to MGIS System.\n"+ex);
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
    /*
    //fiza added 
    public static void DebugLog(String strMsg) {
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
            String strFileName = "DebugLog_" + strDate + ".txt";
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
    //end of fiza added 
    
    static public void getloadingStop() throws IOException, InterruptedException
    {
        try 
        {       
            if(conn.isClosed())
            {
                getGlobalConnection();    
                //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 1\n"); 
            }
            String prodid="0";
            String opcode="";            
            int i=0;
            int count=0;
            int load=0;
            int total_load=0;
            String prod_line=getProductionLine();
            //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 2\n");
            Statement st= connect.createStatement();
            Statement st1=connect.createStatement();            
            ResultSet rs1;
            Statement st2=connect.createStatement();            
            ResultSet rs2;
            Statement st3=conn.createStatement();
            int flag=0;
            ResultSet rs= st.executeQuery("select distinct PRODID,DESIGNCODE,OPCODE from ONLINE_LOCALDB.dbo.STATIONASSIGN where CURLOADING='Y' and SEQNO='1';");
            //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 3\n");
            while(rs.next())
            {    
                String mono="";
                String color="";
                String size="";
                flag=1;
                //int qtty=1; //original
                int qtty=0; //added fiza 261121
                opcode="";
                total_load=0;
                load=0;
                prodid = rs.getString("PRODID"); 
                opcode=rs.getString("OPCODE");
                
                rs1=st2.executeQuery("select distinct E.MONO,E.COLOR,E.SIZE from ONLINE_LOCALDB.dbo.EWL E where PRODID='"+prodid+"';");
                //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 4\n");
                if(rs1.next())
                {
                    mono=rs1.getString("MONO");
                    color=rs1.getString("COLOR");
                    size=rs1.getString("SIZE");
                }
                
                if(mono==""&&color==""&&size=="")
                {
                     continue;
                }
                
                rs1=st1.executeQuery("select SUM(E.PIECECNT) as TOTAL_LOADING from ONLINE_LOCALDB.dbo.EWL E where E.OPCODE='"+opcode+"' and MONO='"+mono+"' and COLOR='"+color+"' and SIZE='"+size+"' group by E.PRODLINE;");
                //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 5 \n");
                if(rs1.next())
                {                     
                    load=rs1.getInt("TOTAL_LOADING");
                }
                else
                {
                    load=0;
                }
                
                rs1=st1.executeQuery("select ORDERQTTY from ONLINE_GLOBALDB.dbo.MOQUANTITY where MONO='"+mono+"' and DESIGNCOLOR='"+color+"' and SIZES='"+size+"';");
                //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 6\n");
                if(rs1.next())
                {                     
                    qtty=rs1.getInt("ORDERQTTY");
                }
                
                rs1=st3.executeQuery("select count(*)as ORDERQTTY from TOTAL_LOADED where PROD_LINE='"+prod_line+"' and PRODID='"+prodid+"'"); //count or sum?
                //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 7\n");
                if(rs1.next())
                {                     
                    count=rs1.getInt("ORDERQTTY"); //possible to change to other name instead of ORDERQTTY where its same with qtty
                }
                
                if(count==0)
                {
                    st3.execute("insert into TOTAL_LOADED values('"+prod_line+"','"+prodid+"','"+load+"')");
                }
                else
                {
                    st3.execute("update TOTAL_LOADED set QUANTITY='"+load+"' where PROD_LINE='"+prod_line+"' and PRODID='"+prodid+"'");
                }                
                rs1=st3.executeQuery("select SUM(QUANTITY) as QUANTITY from TOTAL_LOADED where PRODID='"+prodid+"'"); //to sum up for all lines that doing same MO
                //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 8\n");
                //DebugLog("BTrek.java(stopLoad),Reached Order Quantity " +rs1+ "\n");
                if(rs1.next())
                {
                    total_load=rs1.getInt("QUANTITY");
                } 
                else
                {
                    total_load=0;
                }
                
                int temp=qtty-10; //to give first line doing more then other line
                //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 9\n");
                if(temp<0)
                {
                    temp=0;
                }
                
                rs2=st3.executeQuery("select PROD_LINE,QUANTITY from TOTAL_LOADED where PRODID='"+prodid+"'");
                //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 10\n");
                String msg="Required Quantity : "+qtty+"\n";  
                while(rs2.next())
                {
                    msg=msg+"Line "+rs2.getString("PROD_LINE")+" : "+rs2.getString("QUANTITY")+"\n";
                }
                
                if(total_load>temp) //if total load more than temp value, only one line (min prodline) will continue the rest of order qty
                    //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 11\n");
                {
                    if(!hasStarted)
                    {
                        Start_FastTimer();
                    }
                    rs1=st3.executeQuery("select MIN(PROD_LINE) as PROD_LINE from TOTAL_LOADED where PRODID='"+prodid+"'");
                    //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 12\n");
                    String firstline="";
                    while(rs1.next())
                    {
                        firstline=rs1.getString("PROD_LINE");
                    } 
                    if(!firstline.equals(prod_line))
                    {
                        prodassignframe.Refreshgrid(prodid,qtty);           
                        //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 13\n");
                        JOptionPane.showMessageDialog(null,"Maximum Order Quantity Reached Loading Stopped for STM : "+mono+"\n"+msg,"SmartMRT",JOptionPane.INFORMATION_MESSAGE);
                        //DebugLog("BTrek.java(Message),Notification 13\n");
                        continue;
                    }
                } 
                
                //if(total_load>qtty) //once the total_load over then orderquantity, pop up of quantity reached displayed in all lines. //original
                if(total_load>=qtty) //fiza 251121    
                    //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 14\n");
                {
                    task_3.cancel();
                    fasttimer.cancel();
                    fasttimer.purge();
                    prodassignframe.Refreshgrid(prodid,qtty);    
                    //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 15\n");
                    JOptionPane.showMessageDialog(null,"Maximum Order Quantity Reached Loading Stopped for STM : "+mono+"\n"+msg,"SmartMRT",JOptionPane.INFORMATION_MESSAGE);
                    //DebugLog("BTrek.java(Message),Notification 15\n");
                }                
            }
            if(flag==0)
            {
                if(hasStarted)
                {
                    task_3.cancel();
                    fasttimer.cancel();
                    fasttimer.purge();
                }
            }
        } 
        catch (SQLException ex) 
        {
            JOptionPane jop = new JOptionPane("", JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
            jop.setMessageType(JOptionPane.PLAIN_MESSAGE);
            jop.setMessage("Error BTrek.getloadingStop() : "+ex);
            //DebugLog("BTrek.java(stopLoad),Reached Order Quantity 16\n");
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
			Thread.sleep(5000);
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
    
       
    static private boolean hasStarted = false;
    static public Timer fasttimer=new Timer();
    static public TimerTask task_3;
    static public void Start_FastTimer() 
    {
        fasttimer = new Timer();
        FastTimer=FastTimer*1000;
        task_3=new TimerTask() 
        {            
            @Override
            public void run() 
            {
                //JOptionPane.showMessageDialog(null,"Fast Timer : ","SmartMRT",JOptionPane.INFORMATION_MESSAGE);
                try 
                {
                    hasStarted = true;
                    getloadingStop();
                    //DebugLog("BTrek.java(getLoadingStop),Reached Order Quantity 17\n");
                } 
                catch (Exception ex) 
                {
                    
                }               
            }
        };        
        fasttimer.schedule(task_3,5000, FastTimer);
    }
    
   public static void main(String[] args) throws IOException 
   {
	   boottcpclient();
      //Function to read the Data from the globalSetting.MRT file
        getGlobalData();
        //check if remote database fields already exists
        if(i==0)
        {
            //else add the fileds into globalSetting.mrt
            inputGlobalSetting();
        }
        getConnection();
        startCentralizeSyncIfNeeded();
      //Checking if the Remote Server Database is Enabled in globalSetting.MRT Line:11
//        if(Enabled.equals("TRUE"))
//        { 
//            Timer=Timer*60*1000;
//            //Calling the class to perfrom the Action after every interval of the
//            TimerTask task = new TimerTask() 
//            {
//                public void run() 
//                {
//                    try 
//                    {
//                        //Function to Get the Data from ONLINE_LOCALDB and Insert into Remote Server Database
//                        getExportData();
//                    } catch (IOException ex) 
//                    {
//
//                    }
//                }
//            };
//            //if Enabled then Staring the Timer
//            Timer timer = new Timer("Timer");
//            //Enabling the Timer with the Timer value
//            timer.schedule(task,25000, Timer);
//        }
//        else
//        {
//            getConnection();
//            TimerTask task1 = new TimerTask() 
//            {
//                public void run() 
//                {      
//                    try 
//                    {
//                        //Function to Get the Data from ONLINE_LOCALDB and Insert into MGIS
//                        getEWLData();
//                    } 
//                    catch (IOException ex) 
//                    {
//                        Logger.getLogger(BTrek.class.getName()).log(Level.SEVERE, null, ex);
//                    }
//                }
//            };
//            //if Enabled then Staring the Timer
//            Timer timer1 = new Timer("Timer");
//            //Enabling the Timer with the Timer value
//            Timer=Timer*60*1000;
//            timer1.schedule(task1,Timer, 20000);
//        }
    
//        TimerTask task2 = new TimerTask() 
//        {
//            public void run() 
//            {
//                try 
//                {
//                    try 
//                    {                        
//                        gettotalloaded();
//                    } catch (IOException ex) 
//                    {
//                        
//                    } 
//                } 
//                catch (InterruptedException ex) 
//                {
//                        
//                }
//            }
//        };
//        //if Enabled then Staring the Timer
//        Timer timer2 = new Timer("Timer");
//        //Enabling the Timer with the Timer value
//        timer2.schedule(task2,25000, 2000);

        if(LoadingStop.equals("TRUE"))
        { 
            fasttimer.cancel();
            getGlobalConnection();
            Timer timer2 = new Timer("Timer");
            TimerTask task3 = new TimerTask() 
            {
                public void run() 
                {
                    try 
                    {
                        getloadingStop();  
                        //DebugLog("BTrek.java(getLoadingStop),Reached Order Quantity 18\n");
                    } 
                    catch (Exception ex) 
                    {
                     
                    }                    
                }
            };
            SlowTimer=SlowTimer*1000;
            timer2=new Timer();
            timer2.schedule(task3,10000, SlowTimer);
        }
     runWithSecurity(); 
     //runApplication();
   }
 private static void startCentralizeSyncIfNeeded() {

    try {
        Properties appSettings = new Properties();
        String userHome = System.getProperty("user.home");
        String filePath = userHome
            + "\\AppData\\Roaming\\SMC\\ONLINE\\ApplicationSetting\\SMARTMRTSetting.MRT";

        appSettings.load(new FileInputStream(filePath));

        String localIP = appSettings.getProperty("DataServer_local_IPaddress", "").trim();
        String masterIP = appSettings.getProperty("DataServer_Master_IPaddress", "").trim();

        boolean isStandalone = "127.0.0.1".equals(masterIP);
        boolean isMaster = localIP.equals(masterIP) && !isStandalone;
        boolean isSub = !localIP.equals(masterIP) && !isStandalone;

        // ================= MASTER =================
        if (isMaster) {
            new Thread(() -> {
                try {
                    // 1. Register IP list (from SMARTMRTSetting)
                    CentralizeIPService.syncFromSettingFile(filePath);

                    // 2. Sync master's own data
                    CentralizeHangerSyncService.syncLocalToCentral(localIP);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, "Centralize-Master-Sync").start();
        }

        // ================= SUB =================
        if (isSub) {
            new Thread(() -> {
                try {
                    // Push sub data to master
                    CentralizeHangerSyncService.pushToMaster(localIP, masterIP);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, "Centralize-Sub-Sync").start();
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}

   
}