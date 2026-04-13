// $Id: $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 11 July 2006
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 *********************************************************/
package com.smartmrt.utils;

import com.smartmrt.AppLogger;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import com.smartmrt.BTrek;
import java.io.BufferedWriter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.io.File; 
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.temporal.TemporalAccessor;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;

public class EWLUTIL {
//        static final String moveEWLSQL = "INSERT INTO PREV_EWL "+
//    	"(EWKLOGID,CURWKDATE,EMPID,EMPFNAME,EMPLNAME,PRODLINE,SHIFT,"+
//    	"PRODID,OPCODE,OPDESC,SECTION,STARTWORKTIME,ENDWORKTIME,"+
//    	"PIECECNT,PIECERATE,BUNDLECNT,LASTBUNDLEPPB,SAM,STATIONID,"+
//    	"SKILLLEVEL,PERCENTDEV,DAILYBONUS,NORMALRATE,OVERTIMERATE,"+
//    	"DESIGNCODE,WORKDURATION,EDITFLAG,MONO,DESIGNCOLOR,DESIGNSIZE) "+
//        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ";
    	
    	static final String sel_Ewl="SELECT CURWKDATE,EMPID,EMPFNAME,EMPLNAME,PRODLINE,SHIFT,"+
    	"PRODID,OPCODE,OPDESC,SECTION,STARTWORKTIME,ENDWORKTIME,"+
    	"PIECECNT,PIECERATE,BUNDLECNT,LASTBUNDLEPPB,SAM,STATIONID,"+
    	"SKILLLEVEL,PERCENTDEV,DAILYBONUS,NORMALRATE,OVERTIMERATE,"+
    	"DESIGNCODE,WORKDURATION,EDITFLAG "+
    	"FROM EWL "+
        "WHERE CURWKDATE < ? ORDER BY CURWKDATE";
        static final String sel_prod = "SELECT MONO,DESIGNCOLOR,DESIGNSIZE FROM PRODUCTION WHERE PRODID = ? ";
        
        //static final String selPrev_Ewl = "SELECT DISTINCT CURWKDATE FROM EWL ORDER BY CURWKDATE ASC ";
        static final String selPrev_Ewl = "SELECT DISTINCT TOP(3) CURWKDATE FROM EWL ORDER BY CURWKDATE DESC"; //Yuha 07 05 24 query changed to only get the top 3 working days
        static final String copyfrmPrev_Ewl= "SELECT * FROM EWL WHERE CURWKDATE = ? ORDER BY CURWKDATE ASC ";
        static final String delfrmPrev_Ewl= "DELETE FROM EWL WHERE CURWKDATE = ? ";
        static final String delfrmEWL3M = "DELETE EWL FROM EWL JOIN (SELECT DATEADD(MONTH, -3, MAX(CURWKDATE)) AS CUTDATE FROM EWL) D ON EWL.CURWKDATE < D.CUTDATE"; //Added by Yuha 15 01 2026
        
        //static final String selHangerRecord = "SELECT DISTINCT CURWKDATE FROM HANGERRECORD ORDER BY CURWKDATE ASC ";
        static final String selHangerRecord = " SELECT DISTINCT TOP(3) CURWKDATE FROM HANGERRECORD ORDER BY CURWKDATE DESC ";  //Yuha 07 05 24 query changed to only get the top 3 working days
        static final String copyfrmHangerRecord = "SELECT * FROM HANGERRECORD WHERE CURWKDATE=? ORDER BY HANGERLOGIN ASC";//selbundleRecord copyfrmbundleRecord
        static final String delfrmHangerRecord = "DELETE FROM HANGERRECORD WHERE CURWKDATE=? ";//selbundleRecord copyfrmbundleRecord
        static final String delfrmHanger3M = "DELETE FROM HANGERRECORD WHERE CURWKDATE <(SELECT DATEADD(MONTH,-3,MAX(CURWKDATE)) FROM HANGERRECORD)"; //Added by Yuha 15 01 2026
        static final String selSpecificDate = "SELECT * FROM HANGERRECORD WHERE CURWKDATE=? and MONO = ? ORDER BY HANGERLOGIN ASC"; //added by fiza 190821
        
//        static final String selloadbundle = "SELECT DISTINCT CURWKDATE FROM LOADBUNDLE ORDER BY CURWKDATE ASC ";
//        static final String copyfromloadbundle = "SELECT * FROM LOADBUNDLE WHERE CURWKDATE=? ";//selloadbundle copyfromloadbundle
//        static final String delfromloadbundle = "DELETE FROM LOADBUNDLE WHERE CURWKDATE=? ";//selloadbundle copyfromloadbundle
    
        static final String selqcrepair = "SELECT DISTINCT CURWKDATE FROM QCREPAIRREC ORDER BY CURWKDATE ASC ";
        static final String copyfrmqcrepair = "SELECT * FROM QCREPAIRREC WHERE CURWKDATE=? ";
        static final String delfrmqcrepair = "DELETE FROM QCREPAIRREC WHERE CURWKDATE=? ";
        
        static final String selqcrejectmatrec = "SELECT DISTINCT CURWKDATE FROM QCREJECTMATREC ORDER BY CURWKDATE ASC ";
        static final String copyfrmqcrejectmatrec = "SELECT * FROM QCREJECTMATREC WHERE CURWKDATE=? ";
        static final String delfrmqcrejectmatrec = "DELETE FROM QCREJECTMATREC WHERE CURWKDATE=? ";
        
        static final String selqcrejectwrec = "SELECT DISTINCT CURWKDATE FROM QCREJECTEWREC ORDER BY CURWKDATE ASC ";
        static final String copyfrmqcrejectwrec = "SELECT * FROM QCREJECTEWREC WHERE CURWKDATE=? ";
        static final String delfrmqcrejectwrec = "DELETE FROM QCREJECTEWREC WHERE CURWKDATE=? ";
        static final String colorcode = /*"select C.RGB AS RGB, q.ORDERQTTY AS ORDERQTTY, m.DESIGNDESC AS DESIGNDESC FROM MOQUANTITY q join MO m on q.MONO=m.MONO join "
               + "COLOR_DB c on c.COLOR=q.DESIGNCOLOR where C.COLOR=? and q.MONO=? and q.SIZES=? and m.DESIGNNO=?";*/

        "SELECT C.RGB AS RGB, MQ.ORDERQTTY AS ORDERQTTY, BK.DESIGNDESC AS DESIGNDESC FROM COLOR_DB C, MOQUANTITY MQ, MO M, BKPRODUCTION BK  "
         + "WHERE C.COLOR=? AND MQ.MONO=? AND MQ.SIZES =? AND BK.DESIGNNO=? AND MQ.MONO = M.MONO AND C.COLOR= MQ.DESIGNCOLOR "
                + "AND  MQ.DesignColor=BK.DESIGNCOLOR AND MQ.SIZES=BK.DESIGNSIZE AND MQ.MONO=BK.MONO ";//"SELECT RGB FROM COLOR_DB WHERE COLOR=? ";
        
       static final String delEWLSQL = "DELETE FROM EWL WHERE CURWKDATE < ?";	

//       static final String delCurEWLSQL = "DELETE FROM PREV_EWL WHERE EWKLOGID IN (SELECT EWKLOGID FROM EWL)";	
//       static final String delCurEWLSQL_ewl="SELECT EWKLOGID FROM EWL";
    
//       static final String moveCurEWLSQL = 
//        "INSERT INTO PREV_EWL "+
//    	"(EWKLOGID,CURWKDATE,EMPID,EMPFNAME,EMPLNAME,PRODLINE,SHIFT,"+
//    	"PRODID,OPCODE,OPDESC,SECTION,STARTWORKTIME,ENDWORKTIME,"+
//    	"PIECECNT,PIECERATE,BUNDLECNT,LASTBUNDLEPPB,SAM,STATIONID,"+
//    	"SKILLLEVEL,PERCENTDEV,DAILYBONUS,NORMALRATE,OVERTIMERATE,"+
//    	"DESIGNCODE,WORKDURATION,EDITFLAG,MONO,DESIGNCOLOR,DESIGNSIZE) "+
//        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ";
    
        static final String sel_moveCurEWLSQL=
        "SELECT CURWKDATE,EMPID,EMPFNAME,EMPLNAME,PRODLINE,SHIFT,"+
    	"PRODID,OPCODE,OPDESC,SECTION,STARTWORKTIME,ENDWORKTIME,"+
    	"PIECECNT,PIECERATE,BUNDLECNT,LASTBUNDLEPPB,SAM,STATIONID,"+
    	"SKILLLEVEL,PERCENTDEV,DAILYBONUS,NORMALRATE,OVERTIMERATE,"+
    	"DESIGNCODE,WORKDURATION,EDITFLAG "+
    	"FROM EWL ";  
    
         static final String selNowDuration = "SELECT DISTINCT WKDATE FROM NOWDURATION ORDER BY WKDATE ASC ";
        static final String copyfrmNowDuration = "SELECT * FROM NOWDURATION WHERE WKDATE=? ORDER BY STARTTIME ASC";
        static final String delfrmNowDuration = "DELETE FROM NOWDURATION WHERE WKDATE=? ";
        static final String curwkdate_setup = "SELECT CURWKDATE FROM SETUP ";
        //static PreparedStatement psMoveEWLSQL;
        //static PreparedStatement psDelEWLSQL;
     //   static PreparedStatement psDelCurEWLSQL;
        //static PreparedStatement psMoveCurEWLSQL;
      //  static PreparedStatement psdelCurEWLSQL_ewl;//psdelCurEWLSQL_record
        static PreparedStatement pssel_prod;
        static PreparedStatement pssel_Ewl;
        static PreparedStatement pssel_moveCurEWLSQL;
        static PreparedStatement psselPrev_Ewl, pscopyfrmPrev_Ewl;
        static PreparedStatement psselHangerRecord, pscopyfrmHangerRecord;
        static PreparedStatement psselSpecificDate; //added by fiza 190821
        //static PreparedStatement psselloadbundle, pscopyfromloadbundle;
        static Vector colname,HangerRecordcolname,loadbundlecolname,qcrepaircolname,qcrejectmatcolname,qcrejectwcolname,nowDurationColName;
        static PreparedStatement /*psdelfromloadbundle,*/ psdelfrmHangerRecord, psdelfrmPrev_Ewl,pscolorcode, psdelfrmHanger3M,psdelfrmEWL3M;
        static PreparedStatement psselqcrepair,pscopyfrmqcrepair,psdelfrmqcrepair;
        static PreparedStatement psselqcrejectmatrec,pscopyfrmqcrejectmatrec,psdelfrmqcrejectmatrec;
        static PreparedStatement psselqcrejectwrec,pscopyfrmqcrejectwrec,psdelfrmqcrejectwrec;
        static PreparedStatement psSelNowDuration,psCopyfrmNowDuration,psDelfrmNowDuration,pscurwkdate_setup;

    public static void initSQL(){
        colname = new Vector();
       // colname.add("EWKLOGID");//0
        colname.add("CURWKDATE");//1
        colname.add("EMPID");//2
	colname.add("EMPFNAME");//3
	colname.add("EMPLNAME");//4
	colname.add("PRODLINE");//5
	colname.add("SHIFT");//6
	colname.add("PRODID");//7
	colname.add("OPCODE");//8
	colname.add("OPDESC");//9
	colname.add("SECTION");//10
	colname.add("STARTWORKTIME");//11
	colname.add("ENDWORKTIME");//12
	colname.add("PIECECNT");//13
        colname.add("INPIECECNT");//0
	colname.add("PIECERATE");//14
	colname.add("BUNDLECNT");//15
	colname.add("LASTBUNDLEPPB");//16
	colname.add("SAM");//17
	colname.add("STATIONID");//18
	colname.add("SKILLLEVEL");//19
	colname.add("PERCENTDEV");//20
	colname.add("DAILYBONUS");//21
	colname.add("NORMALRATE");//22
	colname.add("OVERTIMERATE");//23
	colname.add("DESIGNCODE");//24
	colname.add("WORKDURATION");//25
	colname.add("EDITFLAG");//26
	colname.add("MONO");//27
	colname.add("DESIGNCOLOR");//28
	colname.add("DESIGNSIZE");//29
        colname.add("COLORCODE");//30
        colname.add("ORDERQTY");//31
        colname.add("DESIGNDES");//32
        
        HangerRecordcolname=new Vector(); //column inside the SMC_EmpInspection
	HangerRecordcolname.add("HANGERNO");//0
	HangerRecordcolname.add("EMPID");//1
	HangerRecordcolname.add("CUTTINGLOT");//2
	HangerRecordcolname.add("DESIGNCODE");//3
	HangerRecordcolname.add("DESIGNCOLOR");//4
	HangerRecordcolname.add("DESIGNSIZE");//5
	HangerRecordcolname.add("MONO");//6
	HangerRecordcolname.add("OPCODE");//7
	HangerRecordcolname.add("CURWKDATE");//8
	HangerRecordcolname.add("HANGERLOGIN");//9
	HangerRecordcolname.add("PPH");//10
	HangerRecordcolname.add("STATIONID");//11
	HangerRecordcolname.add("PRODUCTIONLINE");//12
	HangerRecordcolname.add("SHIFT");//13
	HangerRecordcolname.add("REWORKBUNDLE");//14
        
        nowDurationColName=new Vector();
        nowDurationColName.add("PRODLINE");//0
        nowDurationColName.add("STATIONID");//0
        nowDurationColName.add("EMPID");//0
        nowDurationColName.add("LEDNAME");//0
        nowDurationColName.add("DESCRIPTION");//0
        nowDurationColName.add("STARTTIME");//0
        nowDurationColName.add("STOPTIME");//0
        nowDurationColName.add("BDURATION");//0
        nowDurationColName.add("STATUS");//0
        nowDurationColName.add("WKDATE");//0
//        loadbundlecolname = new Vector();
//        loadbundlecolname.add("MONO");
//	loadbundlecolname.add("DESIGNCODE");
//	loadbundlecolname.add("DESIGNCOLOR");
//	loadbundlecolname.add("DESIGNSIZE");
//	loadbundlecolname.add("TICKETNO");
//	loadbundlecolname.add("BUNDLENO");
//	loadbundlecolname.add("PIECECNT");
//	loadbundlecolname.add("CURWKDATE");
//	loadbundlecolname.add("PRODLINE");
//	loadbundlecolname.add("LOADTIME");
//	loadbundlecolname.add("SHIFT");
//	loadbundlecolname.add("LOADBUNDLEID");
        
        qcrepaircolname = new Vector();
        qcrepaircolname.add("PRODLINE");//0
	qcrepaircolname.add("STATIONID");//1
	qcrepaircolname.add("EMPID");//2
	qcrepaircolname.add("BUNDLENO");//3
	qcrepaircolname.add("MONO");//4
	qcrepaircolname.add("DESIGNCODE");//5
	qcrepaircolname.add("COlOR");//6
	qcrepaircolname.add("SIZES");//7
	qcrepaircolname.add("OPCODE");//8
	qcrepaircolname.add("OPDESC");//9
	qcrepaircolname.add("CUTTINGLOT");//10
	qcrepaircolname.add("MATERIALLOT");//11
	qcrepaircolname.add("MATERIALCOLOR");//12
	qcrepaircolname.add("MPARTDESC");//13
	qcrepaircolname.add("MPARTNO");//14
	qcrepaircolname.add("MSUBPARTDESC");//15
	qcrepaircolname.add("MSUBPARTNO");//16
	qcrepaircolname.add("PPB");//17
	qcrepaircolname.add("CURWKDATE");//18
	qcrepaircolname.add("REPAIRQTY");//19
        
        qcrejectmatcolname = new Vector();
        qcrejectmatcolname.add("PRODLINE");//0
	qcrejectmatcolname.add("BUNDLENO");//1
	qcrejectmatcolname.add("MONO");//2
	qcrejectmatcolname.add("DESIGNCODE");//3
	qcrejectmatcolname.add("COLOR");//4
	qcrejectmatcolname.add("SIZES");//5
	qcrejectmatcolname.add("CUTTINGLOT");//6
	qcrejectmatcolname.add("MATERIALLOT");//7
	qcrejectmatcolname.add("MATERIALCOLOR");//8
	qcrejectmatcolname.add("MPARTDESC");//9
	qcrejectmatcolname.add("MPARTNO");//10
	qcrejectmatcolname.add("MSUBPARTDESC");//11
	qcrejectmatcolname.add("MSUBPARTNO");//12
	qcrejectmatcolname.add("PPB");//13
	qcrejectmatcolname.add("MATREJECTCODE");//14
	qcrejectmatcolname.add("DESCRIPTION");//15
	qcrejectmatcolname.add("CURWKDATE");//16
	qcrejectmatcolname.add("REJECTMATQTY");//17
        
        qcrejectwcolname = new Vector();
        qcrejectwcolname.add("PRODLINE");//0
	qcrejectwcolname.add("STATIONID");//1
	qcrejectwcolname.add("EMPID");//2
	qcrejectwcolname.add("BUNDLENO");//3
	qcrejectwcolname.add("MONO");//4
	qcrejectwcolname.add("DESIGNCODE");//5
	qcrejectwcolname.add("COLOR");//6
	qcrejectwcolname.add("SIZES");//7
	qcrejectwcolname.add("OPCODE");//8
	qcrejectwcolname.add("OPDESC");//9
	qcrejectwcolname.add("CUTTINGLOT");//10
	qcrejectwcolname.add("MATERIALLOT");//11
	qcrejectwcolname.add("MATERIALCOLOR");//12
	qcrejectwcolname.add("MPARTDESC");//13
	qcrejectwcolname.add("MPARTNO");//14
	qcrejectwcolname.add("MSUBPARTDESC");//15
	qcrejectwcolname.add("MSUBPARTNO");//16
	qcrejectwcolname.add("PPB");//17
	qcrejectwcolname.add("EWREJECTCODE");//18
	qcrejectwcolname.add("DESCRIPTION");//19
	qcrejectwcolname.add("CURWKDATE");//20
	qcrejectwcolname.add("REJECTEWQTY");//21
        
        try{
           // psMoveEWLSQL = BTrek.getDB().getPreStat(moveEWLSQL);
           // psDelEWLSQL = BTrek.getDB().getPreStat(delEWLSQL);
          //  psDelCurEWLSQL = BTrek.getDB().getPreStat(delCurEWLSQL);
          //  psMoveCurEWLSQL = BTrek.getDB().getPreStat(moveCurEWLSQL);
         //   psdelCurEWLSQL_ewl =  BTrek.getDB().getPreStat(delCurEWLSQL_ewl);
            pssel_prod = BTrek.getMasterDB().getPreStat(sel_prod);;
            pssel_Ewl = BTrek.getDB().getPreStat(sel_Ewl);
            pssel_moveCurEWLSQL= BTrek.getDB().getPreStat(sel_moveCurEWLSQL);
            psselPrev_Ewl= BTrek.getDB().getPreStat(selPrev_Ewl);
            pscopyfrmPrev_Ewl= BTrek.getDB().getPreStat(copyfrmPrev_Ewl);
            psdelfrmPrev_Ewl= BTrek.getDB().getPreStat(delfrmPrev_Ewl);
            psselHangerRecord= BTrek.getDB().getPreStat(selHangerRecord);
            pscopyfrmHangerRecord= BTrek.getDB().getPreStat(copyfrmHangerRecord);
            psselSpecificDate= BTrek.getDB().getPreStat(selSpecificDate); //added by fiza 190821
            psdelfrmHangerRecord= BTrek.getDB().getPreStat(delfrmHangerRecord); 
            psdelfrmHanger3M = BTrek.getDB().getPreStat(delfrmHanger3M); // Yuha 15 01 2026
            psdelfrmEWL3M = BTrek.getDB().getPreStat(delfrmEWL3M);  //Yuha 16 01 2026
//            psselloadbundle = BTrek.getDB().getPreStat(selloadbundle);
//            pscopyfromloadbundle = BTrek.getDB().getPreStat(copyfromloadbundle);
//            psdelfromloadbundle = BTrek.getDB().getPreStat(delfromloadbundle);
            psselqcrepair = BTrek.getDB().getPreStat(selqcrepair);
            pscopyfrmqcrepair = BTrek.getDB().getPreStat(copyfrmqcrepair);
            psdelfrmqcrepair = BTrek.getDB().getPreStat(delfrmqcrepair);
            psselqcrejectmatrec = BTrek.getDB().getPreStat(selqcrejectmatrec);
            pscopyfrmqcrejectmatrec = BTrek.getDB().getPreStat(copyfrmqcrejectmatrec);
            psdelfrmqcrejectmatrec = BTrek.getDB().getPreStat(delfrmqcrejectmatrec);
            psselqcrejectwrec = BTrek.getDB().getPreStat(selqcrejectwrec);
            pscopyfrmqcrejectwrec = BTrek.getDB().getPreStat(copyfrmqcrejectwrec);
            psdelfrmqcrejectwrec = BTrek.getDB().getPreStat(delfrmqcrejectwrec);
            pscolorcode = BTrek.getMasterDB().getPreStat(colorcode);
            psSelNowDuration= BTrek.getDB().getPreStat(selNowDuration);
            psCopyfrmNowDuration= BTrek.getDB().getPreStat(copyfrmNowDuration);
            psDelfrmNowDuration= BTrek.getDB().getPreStat(delfrmNowDuration);
            pscurwkdate_setup = BTrek.getDB().getPreStat(curwkdate_setup);
        } catch (Exception ex){
            System.out.println("EWLUTIL: "+ex);
        }
    }
    public static Vector Vec_array(String color, String mono, String size, String designcode){
        Vector curRow = new Vector();
        try {
            pscolorcode.setString(1, color);
            pscolorcode.setString(2, mono);
            pscolorcode.setString(3, size);
            pscolorcode.setString(4, designcode);
            curRow = BTrek.getMasterDB().preQueryToVector(pscolorcode);
        } catch (SQLException ex) {
            Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
        }
             return curRow;
  }
private static java.util.Date cursetupdate(){
               
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    java.util.Date checkingdate = new java.util.Date();
    String str_date ="";
    try {
        ResultSet rs = pscurwkdate_setup.executeQuery();
        while(rs.next()){
            str_date = rs.getString("CURWKDATE");
        }
        rs.close();
    } catch (SQLException ex) {
        Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
    }
    if(str_date==""){
        try {
        checkingdate = formatter.parse(formatter.format(checkingdate));
    } catch (ParseException ex) {
        Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
    }
    }else{
        try {
        checkingdate = formatter.parse(str_date);
    } catch (ParseException ex) {
        Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
    }
    }
    return checkingdate;
}
public static void movetotxt(boolean clearflag){
    try {
        Vector curwkdateVec = BTrek.getDB().preQueryToVector(psselPrev_Ewl);
      // if(curwkdateVec.size()>0){
//            String prod_mono="",prod_color="",prod_size="";
        String y="",mm="",dd="";
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        java.util.Date checkingdate = new java.util.Date();
//        checkingdate = formatter.parse(formatter.format(checkingdate));
        
/*
            String y="",mm="",dd="";
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            java.util.Date checkingdate = new java.util.Date();
            LocalDate currentDate = LocalDate.now();
            java.sql.Date sqlDate = java.sql.Date.valueOf(currentDate);
            String formattedDate = formatter1.format(currentDate);
            checkingdate = cursetupdate();
*/ //Yuha comment 07 05 24

        checkingdate = cursetupdate();
        if(curwkdateVec.size()>0){
        for(int i=0; i < curwkdateVec.size(); i++ ){
//                   Vector coldata = new Vector();
                //JOptionPane.showMessageDialog(null, curwkdateVec.elementAt(i).toString(), "curwkdateVec.elementAt(i).toString()", JOptionPane.INFORMATION_MESSAGE); //Yuha 22 01 24
               java.util.Date date_;
               date_ = (java.util.Date) formatter.parse(curwkdateVec.elementAt(i).toString()); 
               String d =new java.sql.Date(date_.getTime()).toString();
               y= d.substring(0, 4);   //get year eg.2013
               mm= d.substring(5, 7);  //get month eg.04
               dd= d.substring(8, 10); //get day eg.15
               pscopyfrmPrev_Ewl.setString(1, curwkdateVec.elementAt(i).toString());
               Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfrmPrev_Ewl);
               //coldata.add(copyfrmPrevVec);
               for(int j=0; j < copyfrmPrevVec.size(); j++){
                    String color = "",qty="",desc="";
                    Vector curRow = (Vector)copyfrmPrevVec.elementAt(j);
                    pscolorcode.setString(1, curRow.elementAt(28).toString());
                    pscolorcode.setString(2, curRow.elementAt(27).toString());
                    pscolorcode.setString(3, curRow.elementAt(29).toString());
                    pscolorcode.setString(4, curRow.elementAt(24).toString());
                    ResultSet rs = pscolorcode.executeQuery();
                    while(rs.next()){
                        color =rs.getString("RGB");
                        qty =  rs.getString("ORDERQTTY");
                        desc = rs.getString("DESIGNDESC");
                    }
                    rs.close();
                    curRow.add(color);
                    curRow.add(qty);
                    curRow.add(desc);
                }
                BTrek.get_empdata().Export_olddata(copyfrmPrevVec,colname,"SMARTMRT","SMC_Report_Payroll",y,mm,dd);
                if(clearflag){
                    if(!checkingdate.equals(date_)){
                         psdelfrmPrev_Ewl.setString(1,curwkdateVec.elementAt(i).toString());
                         BTrek.getDB().preQueryToUpdateDB(psdelfrmPrev_Ewl);//del
                    //}
               }
            }
            
            
            
            
            /*for(int i=0; i < curwkdateVec.size(); i++ ){
//                   Vector coldata = new Vector();
                JOptionPane.showMessageDialog(null, curwkdateVec.elementAt(i).toString(), "curwkdateVec.elementAt(i).toString()", JOptionPane.INFORMATION_MESSAGE); //Yuha 22 01 24
               java.util.Date date_;
               date_ = (java.util.Date) formatter.parse(curwkdateVec.elementAt(i).toString());
               String d =new java.sql.Date(date_.getTime()).toString();
               y= d.substring(0, 4);   //get year eg.2013
               mm= d.substring(5, 7);  //get month eg.04
               dd= d.substring(8, 10); //get day eg.15
               pscopyfrmPrev_Ewl.setString(1, curwkdateVec.elementAt(i).toString());
               Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfrmPrev_Ewl);
               //coldata.add(copyfrmPrevVec);
               for(int j=0; j < copyfrmPrevVec.size(); j++){
                    String color = "",qty="",desc="";
                    Vector curRow = (Vector)copyfrmPrevVec.elementAt(j);
                    pscolorcode.setString(1, curRow.elementAt(28).toString());
                    pscolorcode.setString(2, curRow.elementAt(27).toString());
                    pscolorcode.setString(3, curRow.elementAt(29).toString());
                    pscolorcode.setString(4, curRow.elementAt(24).toString());
                    ResultSet rs = pscolorcode.executeQuery();
                    while(rs.next()){
                        color =rs.getString("RGB");
                        qty =  rs.getString("ORDERQTTY");
                        desc = rs.getString("DESIGNDESC");
                    }
                    rs.close();
                    curRow.add(color);
                    curRow.add(qty);
                    curRow.add(desc);
                }
                BTrek.get_empdata().Export_olddata(copyfrmPrevVec,colname,"SMARTMRT","SMC_Report_Payroll",y,mm,dd);
                if(clearflag){
                    if(!checkingdate.equals(date_)){
                         psdelfrmPrev_Ewl.setString(1,curwkdateVec.elementAt(i).toString());
                         BTrek.getDB().preQueryToUpdateDB(psdelfrmPrev_Ewl);//del
            }
            }
               } */
        
        
            
        }
      }
    } catch (SQLException ex) {
        Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
    }       catch (ParseException ex) {
                Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
            }
}

public static void movetotxt_bundleRecord(boolean clear_BRecordflag){
    try {
        
        Vector curwkdateVec = BTrek.getDB().preQueryToVector(psselHangerRecord);
        EWLLog("Track 1.2 " + curwkdateVec.size() + "\n");
        //if(curwkdateVec.size()>0){
            String y="",mm="",dd="";
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            java.util.Date checkingdate = new java.util.Date();
            checkingdate = cursetupdate();
          //  checkingdate = formatter.parse(formatter.format(checkingdate));
            //if(curwkdateVec.size()>0){
               for(int i=0; i < curwkdateVec.size(); i++ ){
                   //Vector coldata = new Vector();
                   java.util.Date date_;
                   date_ = (java.util.Date) formatter.parse(curwkdateVec.elementAt(i).toString());
                   String d =new java.sql.Date(date_.getTime()).toString();
                   y= d.substring(0, 4);   //get year eg.2013
                   mm= d.substring(5, 7);  //get month eg.04
                   dd= d.substring(8, 10); //get day eg.15
                   pscopyfrmHangerRecord.setString(1, curwkdateVec.elementAt(i).toString());
                   EWLLog("Track 5\n");
                   Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfrmHangerRecord); //check sini
                   EWLLog("Track 6\n");
                   BTrek.get_empdata().Export_olddata(copyfrmPrevVec,HangerRecordcolname,"SMARTMRT","SMC_EMPInspection",y,mm,dd); //check sini
                   EWLLog("Track 7\n");
                   if(clear_BRecordflag){
                       //EWLLog("Track 7\n");
                   if(!checkingdate.equals(date_)){
                       //EWLLog("Track 8\n");
                        psdelfrmHangerRecord.setString(1, curwkdateVec.elementAt(i).toString());
                        EWLLog("Track 9\n");
                        BTrek.getDB().preQueryToUpdateDB(psdelfrmHangerRecord);
                        EWLLog("Track 10\n");
                   }
        
        
        /*  //Yuha comment 07 05 24
        Vector curwkdateVec = BTrek.getDB().preQueryToVector(psselHangerRecord);
        EWLLog("Track 1.2 " + curwkdateVec.size() + "\n");
        //if(curwkdateVec.size()>0){
            String y="",mm="",dd="";
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            java.util.Date checkingdate = new java.util.Date();
            LocalDate currentDate = LocalDate.now();
            java.sql.Date sqlDate = java.sql.Date.valueOf(currentDate);
            String formattedDate = formatter1.format(currentDate);
            //checkingdate = cursetupdate();
              checkingdate = sqlDate; // Yuha 29 01 24 Change to directly set current date
            //JOptionPane.showMessageDialog(null, formattedDate, "formattedDate", JOptionPane.INFORMATION_MESSAGE); 
            //JOptionPane.showMessageDialog(null, currentDate, "currentDate", JOptionPane.INFORMATION_MESSAGE); 
            //JOptionPane.showMessageDialog(null, cursetupdate(), "cursetupdate()", JOptionPane.INFORMATION_MESSAGE); 
            //JOptionPane.showMessageDialog(null, checkingdate, "checkingdate", JOptionPane.INFORMATION_MESSAGE);    
          //  checkingdate = formatter.parse(formatter.format(checkingdate));
            //if(curwkdateVec.size()>0){
               
            //for(int i=0; i < curwkdateVec.size(); i++ ){
                   
                   //Vector coldata = new Vector();
            //for(int i=0; i < curwkdateVec.size(); i++ ){
                   //Vector coldata = new Vector();
                   java.util.Date date_;   
                   date_ = (java.util.Date) formatter.parse(formattedDate);
                   String d =new java.sql.Date(date_.getTime()).toString();
                  // JOptionPane.showMessageDialog(null, date_, "date_", JOptionPane.INFORMATION_MESSAGE);
                   //JOptionPane.showMessageDialog(null, d, "d", JOptionPane.INFORMATION_MESSAGE);
                   y= d.substring(0, 4);   //get year eg.2013
                   mm= d.substring(5, 7);  //get month eg.04
                   dd= d.substring(8, 10); //get day eg.15
                   pscopyfrmHangerRecord.setString(1, formattedDate);
                   EWLLog("Track 5\n");
                   Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfrmHangerRecord); //check sini
                   EWLLog("Track 6\n");
                   BTrek.get_empdata().Export_olddata(copyfrmPrevVec,HangerRecordcolname,"SMARTMRT","SMC_EMPInspection",y,mm,dd); //check sini
                   EWLLog("Track 7\n");
                   if(clear_BRecordflag){
                       //EWLLog("Track 7\n");
                   if(!checkingdate.equals(date_)){
                       //EWLLog("Track 8\n");
                        psdelfrmHangerRecord.setString(1, formattedDate);
                        EWLLog("Track 9\n");
                        BTrek.getDB().preQueryToUpdateDB(psdelfrmHangerRecord);
                        EWLLog("Track 10\n");
        
        */ //Yuha comment until here 07 05 24 
        
                  //Comment by Yuha 22 01 24 
                  //Date is taking distinct date from the hangerrecord, too many date need to process causing slowness in system to view the employee inspection
                /*for(int i=0; i < curwkdateVec.size(); i++ ){
                   //Vector coldata = new Vector();
                   java.util.Date date_;
                   date_ = (java.util.Date) formatter.parse(curwkdateVec.elementAt(i).toString());
                   String d =new java.sql.Date(date_.getTime()).toString();
                   JOptionPane.showMessageDialog(null, date_, "date_", JOptionPane.INFORMATION_MESSAGE);
                   JOptionPane.showMessageDialog(null, d, "d", JOptionPane.INFORMATION_MESSAGE);
                   y= d.substring(0, 4);   //get year eg.2013
                   mm= d.substring(5, 7);  //get month eg.04
                   dd= d.substring(8, 10); //get day eg.15
                   pscopyfrmHangerRecord.setString(1, curwkdateVec.elementAt(i).toString());
                   EWLLog("Track 5\n");
                   Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfrmHangerRecord); //check sini
                   EWLLog("Track 6\n");
                   BTrek.get_empdata().Export_olddata(copyfrmPrevVec,HangerRecordcolname,"SMARTMRT","SMC_EMPInspection",y,mm,dd); //check sini
                   EWLLog("Track 7\n");
                   if(clear_BRecordflag){
                       //EWLLog("Track 7\n");
                   if(!checkingdate.equals(date_)){
                       //EWLLog("Track 8\n");
                        psdelfrmHangerRecord.setString(1, curwkdateVec.elementAt(i).toString());
                        EWLLog("Track 9\n");
                        BTrek.getDB().preQueryToUpdateDB(psdelfrmHangerRecord);
                        EWLLog("Track 10\n"); */
                    //}
                   }
                }
            //}
        //}
        EWLLog("Track 11\n");
    } 
    catch (SQLException ex) {
        Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
    }       catch (ParseException ex) {
                Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
            }
}

public static void movetotxt_NowDuration(boolean clear_NowDurationFlag){
    try {
        Vector curwkdateVec = BTrek.getMasterDB().preQueryToVector(psSelNowDuration);
        if(curwkdateVec.size()>0){
            String y="",mm="",dd="";
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            java.util.Date checkingdate = new java.util.Date();
            checkingdate = cursetupdate();
           // checkingdate = formatter.parse(formatter.format(checkingdate));
            if(curwkdateVec.size()>0){
                for(int i=0; i < curwkdateVec.size(); i++ ){
                   Vector coldata = new Vector();
                   java.util.Date date_;
                   date_ = (java.util.Date) formatter.parse(curwkdateVec.elementAt(i).toString());
                   String d =new java.sql.Date(date_.getTime()).toString();
                   y= d.substring(0, 4);   //get year eg.2013
                   mm= d.substring(5, 7);  //get month eg.04
                   dd= d.substring(8, 10); //get day eg.15
                   psCopyfrmNowDuration.setString(1, curwkdateVec.elementAt(i).toString());
                   Vector copyfrmPrevVec = BTrek.getMasterDB().preQueryToVector(psCopyfrmNowDuration);
                   BTrek.get_empdata().Export_olddata(copyfrmPrevVec,nowDurationColName,"SMARTMRT","SMC_NowDuration",y,mm,dd);
                   if(clear_NowDurationFlag){
                   if(!checkingdate.equals(date_)){
                        psDelfrmNowDuration.setString(1, curwkdateVec.elementAt(i).toString());
                        BTrek.getMasterDB().preQueryToUpdateDB(psDelfrmNowDuration);
                    }
                   }
                }
            }
        }
    } catch (SQLException ex) {
        Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
    }       catch (ParseException ex) {
                Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
            }
}

/*
public static void movetotxt_loadbundle(){
    try {
        Vector curwkdateVec = BTrek.getDB().preQueryToVector(psselloadbundle);
        if(curwkdateVec.size()>0){
            String y="",mm="",dd="";
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            java.util.Date checkingdate = new java.util.Date();
            checkingdate = formatter.parse(formatter.format(checkingdate));
            if(curwkdateVec.size()>0){
                for(int i=0; i < curwkdateVec.size(); i++ ){
                    Vector big_coldata = new Vector();
                    java.util.Date date_;
                    date_ = (java.util.Date) formatter.parse(curwkdateVec.elementAt(i).toString());
                    String d =new java.sql.Date(date_.getTime()).toString();
                    y= d.substring(0, 4);   //get year eg.2013
                    mm= d.substring(5, 7);  //get month eg.04
                    dd= d.substring(8, 10); //get day eg.15
                    pscopyfromloadbundle.setString(1, curwkdateVec.elementAt(i).toString());
                    Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfromloadbundle);
                    for(int ii=0; ii < copyfrmPrevVec.size(); ii++){
                        Vector coldata = new Vector();
                        Vector curRow = (Vector)copyfrmPrevVec.elementAt(ii);
                        coldata.add(curRow.elementAt(0).toString());
                        coldata.add(curRow.elementAt(1).toString());
                        coldata.add(curRow.elementAt(2).toString());
                        coldata.add(curRow.elementAt(3).toString());
                        coldata.add("");
                        coldata.add(curRow.elementAt(5).toString());
                        coldata.add(curRow.elementAt(6).toString());
                        coldata.add(curRow.elementAt(7).toString());
                        coldata.add(curRow.elementAt(8).toString());
                        coldata.add(curRow.elementAt(9).toString());
                        coldata.add(curRow.elementAt(10).toString());
                        coldata.add(curRow.elementAt(11).toString());
                        big_coldata.add(coldata);
                    }
                   BTrek.get_empdata().Export_olddata(big_coldata,loadbundlecolname,"SMARTMRT","SMC_loadticket",y,mm,dd);
                    if(!checkingdate.equals(date_)){
                        psdelfromloadbundle.setString(1, curwkdateVec.elementAt(i).toString());
                        BTrek.getDB().preQueryToUpdateDB(psdelfromloadbundle);
                    }
                }
            }
        }
    } catch (SQLException ex) {
        Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
    }       catch (ParseException ex) {
                Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
            }
}
*/
public static void movetotxt_QC(){
    try {
        Vector curwkdateVec = BTrek.getDB().preQueryToVector(psselqcrepair);
        if(curwkdateVec.size()>0){
            String y="",mm="",dd="";
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            java.util.Date checkingdate = new java.util.Date();
           // checkingdate = formatter.parse(formatter.format(checkingdate));
            checkingdate = cursetupdate();
            if(curwkdateVec.size()>0){
                for(int i=0; i < curwkdateVec.size(); i++ ){
                    java.util.Date date_;
                    date_ = (java.util.Date) formatter.parse(curwkdateVec.elementAt(i).toString());
                    String d =new java.sql.Date(date_.getTime()).toString();
                    y= d.substring(0, 4);   //get year eg.2013
                    mm= d.substring(5, 7);  //get month eg.04
                    dd= d.substring(8, 10); //get day eg.15
                    pscopyfrmqcrepair.setString(1, curwkdateVec.elementAt(i).toString());
                    Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfrmqcrepair);
                    BTrek.get_empdata().Export_olddata(copyfrmPrevVec,qcrepaircolname,"SMARTMRT","QCREPAIRREC",y,mm,dd);
                    if(!checkingdate.equals(date_)){
                        psdelfrmqcrepair.setString(1, curwkdateVec.elementAt(i).toString());
                        BTrek.getDB().preQueryToUpdateDB(psdelfrmqcrepair);
                    }
                }
            }
            //rejectmat
            Vector curwkdateVec_mat = BTrek.getDB().preQueryToVector(psselqcrejectmatrec);
            if(curwkdateVec_mat.size()>0){
                for(int i=0; i < curwkdateVec_mat.size(); i++ ){
                    java.util.Date date_;
                    date_ = (java.util.Date) formatter.parse(curwkdateVec_mat.elementAt(i).toString());
                    String d =new java.sql.Date(date_.getTime()).toString();
                    y= d.substring(0, 4);   //get year eg.2013
                    mm= d.substring(5, 7);  //get month eg.04
                    dd= d.substring(8, 10); //get day eg.15
                    pscopyfrmqcrejectmatrec.setString(1, curwkdateVec_mat.elementAt(i).toString());
                    Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfrmqcrejectmatrec);
                    BTrek.get_empdata().Export_olddata(copyfrmPrevVec,qcrejectmatcolname,"SMARTMRT","QCREJECTMATREC",y,mm,dd);
                    if(!checkingdate.equals(date_)){
                        psdelfrmqcrejectmatrec.setString(1, curwkdateVec_mat.elementAt(i).toString());
                        BTrek.getDB().preQueryToUpdateDB(psdelfrmqcrejectmatrec);
                    }
                }
            }
            Vector curwkdateVec_w = BTrek.getDB().preQueryToVector(psselqcrejectwrec);
            if(curwkdateVec_w.size()>0){
                for(int i=0; i < curwkdateVec_w.size(); i++ ){
                    java.util.Date date_;
                    date_ = (java.util.Date) formatter.parse(curwkdateVec_w.elementAt(i).toString());
                    String d =new java.sql.Date(date_.getTime()).toString();
                    y= d.substring(0, 4);   //get year eg.2013
                    mm= d.substring(5, 7);  //get month eg.04
                    dd= d.substring(8, 10); //get day eg.15
                    pscopyfrmqcrejectwrec.setString(1, curwkdateVec_w.elementAt(i).toString());
                    Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfrmqcrejectwrec);
                    BTrek.get_empdata().Export_olddata(copyfrmPrevVec,qcrejectwcolname,"SMARTMRT","QCREJECTWREC",y,mm,dd);
                    if(!checkingdate.equals(date_)){
                        psdelfrmqcrejectwrec.setString(1, curwkdateVec_w.elementAt(i).toString());
                        BTrek.getDB().preQueryToUpdateDB(psdelfrmqcrejectwrec);
                    }
                }
            }
        }
    } catch (SQLException ex) {
        Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
    }       catch (ParseException ex) {
                Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
            }
}
/*
    //move all data from EWL to Prev_EWL
    public static void moveEWL (){
        try{
                System.out.println("<< Move EWL to PREV_EWL >>");
                java.sql.Date curWkDate = BTrek.getWorkShift().getCurWkDate();
                System.out.println("   CurWkdate: "+curWkDate);
                //delete whatever entries found in both EWL and PREV_EWL, to prevent stale copies.
                System.out.println(" - Delete entry in found in both EWL and PREV_EWL");
                BTrek.getDB().preQueryToUpdateDB(psDelCurEWLSQL);
                System.out.println(" - Copy newest copies of EWL into PREV_EWL (except today)");
                String prod_mono="",prod_color="",prod_size="";
                pssel_Ewl.setDate(1, curWkDate);
                Vector Vec_psMoveEWLSQL = BTrek.getDB().preQueryToVector(pssel_Ewl);
                for(int i=0; i < Vec_psMoveEWLSQL.size();i++){
                Vector curRow = (Vector)Vec_psMoveEWLSQL.elementAt(i);
             
                pssel_prod.setString(1, curRow.elementAt(7).toString());
                ResultSet rs_prod =pssel_prod.executeQuery();
                while(rs_prod.next()){//MONO,DESIGNCOLOR,DESIGNSIZE
                    prod_mono = rs_prod.getString("MONO");
                    prod_color= rs_prod.getString("DESIGNCOLOR");
                    prod_size= rs_prod.getString("DESIGNSIZE");
                }rs_prod.close();
                
                psMoveEWLSQL.setString(1,curRow.elementAt(0).toString());
                psMoveEWLSQL.setString(2,curRow.elementAt(1).toString());
                psMoveEWLSQL.setString(3,curRow.elementAt(2).toString());
                psMoveEWLSQL.setString(4,curRow.elementAt(3).toString());
                psMoveEWLSQL.setString(5,curRow.elementAt(4).toString());
                psMoveEWLSQL.setString(6,curRow.elementAt(5).toString());
                psMoveEWLSQL.setString(7,curRow.elementAt(6).toString());
                psMoveEWLSQL.setString(8,curRow.elementAt(7).toString());
                psMoveEWLSQL.setString(9,curRow.elementAt(8).toString());
                psMoveEWLSQL.setString(10,curRow.elementAt(9).toString());
                psMoveEWLSQL.setString(11,curRow.elementAt(10).toString());
                psMoveEWLSQL.setString(12,curRow.elementAt(11).toString());
                psMoveEWLSQL.setString(13,curRow.elementAt(12).toString());
                psMoveEWLSQL.setString(14,curRow.elementAt(13).toString());
                psMoveEWLSQL.setString(15,curRow.elementAt(14).toString());
                psMoveEWLSQL.setString(16,curRow.elementAt(15).toString());
                psMoveEWLSQL.setString(17,curRow.elementAt(16).toString());
                psMoveEWLSQL.setString(18,curRow.elementAt(17).toString());
                psMoveEWLSQL.setString(19,curRow.elementAt(18).toString());
                psMoveEWLSQL.setString(20,curRow.elementAt(19).toString());
                psMoveEWLSQL.setString(21,curRow.elementAt(20).toString());
                psMoveEWLSQL.setString(22,curRow.elementAt(21).toString());
                psMoveEWLSQL.setString(23,curRow.elementAt(22).toString());
                psMoveEWLSQL.setString(24,curRow.elementAt(23).toString());
                psMoveEWLSQL.setString(25,curRow.elementAt(24).toString());
                psMoveEWLSQL.setString(26,curRow.elementAt(25).toString());
                psMoveEWLSQL.setString(27,curRow.elementAt(26).toString());
                psMoveEWLSQL.setString(28,prod_mono);
                psMoveEWLSQL.setString(29,prod_color);
                psMoveEWLSQL.setString(30,prod_size);
                BTrek.getDB().preQueryToUpdateDB(psMoveEWLSQL);
            }
            //delete copies in EWL (except today)
            System.out.println(" - Delete copies in EWL (except today)");
            psDelEWLSQL.setDate(1,curWkDate);
            BTrek.getDB().preQueryToUpdateDB(psDelEWLSQL);
            System.out.println(" << Done >>");
        } catch (Exception ex) {
            System.out.println("EWLUTIL: "+ex);
        }
    }
 */   
    public static void updatemovetotxt_QC(){
    try {
        String y="",mm="",dd="";
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd 00:00:00.000");
        java.util.Date checkingdate = new java.util.Date();
        LocalDate currentDate = LocalDate.now();
        java.sql.Date sqlDate = java.sql.Date.valueOf(currentDate);
        DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd 00:00:00.000");
        String formattedDate = formatter1.format(currentDate);
        checkingdate = cursetupdate();
        //checkingdate = formatter.parse(formatter.format(checkingdate));
        java.util.Date date_;
        date_ = (java.util.Date) formatter.parse(formatter.format(checkingdate));
        String d =new java.sql.Date(date_.getTime()).toString();
        y= d.substring(0, 4);   //get year eg.2013
        mm= d.substring(5, 7);  //get month eg.04
        dd= d.substring(8, 10); //get day eg.15
        pscopyfrmqcrepair.setString(1, formatter.format(checkingdate));
        Vector copyfrmPrevVec = BTrek.getDB().preQueryToVector(pscopyfrmqcrepair);
        if(copyfrmPrevVec.size()>0)
            BTrek.get_empdata().Export_olddata(copyfrmPrevVec,qcrepaircolname,"SMARTMRT","QCREPAIRREC",y,mm,dd);
        //rejectmat
        pscopyfrmqcrejectmatrec.setString(1,  formatter.format(checkingdate));
        Vector copyfrmPrevVecmat = BTrek.getDB().preQueryToVector(pscopyfrmqcrejectmatrec);
        if(copyfrmPrevVecmat.size()>0)
            BTrek.get_empdata().Export_olddata(copyfrmPrevVecmat,qcrejectmatcolname,"SMARTMRT","QCREJECTMATREC",y,mm,dd);
        //rejectw
        pscopyfrmqcrejectwrec.setString(1, formatter.format(checkingdate));
        Vector copyfrmPrevVecw = BTrek.getDB().preQueryToVector(pscopyfrmqcrejectwrec);
        if(copyfrmPrevVecw.size()>0)
             BTrek.get_empdata().Export_olddata(copyfrmPrevVecw,qcrejectwcolname,"SMARTMRT","QCREJECTWREC",y,mm,dd);
    } catch (SQLException ex) {
        Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
    }       catch (ParseException ex) {
                Logger.getLogger(EWLUTIL.class.getName()).log(Level.SEVERE, null, ex);
            }
}
    //synchronize prev_EWL with cur_EWL -- for production report and payroll view
    public static void updCurEWL (){
        try{
            System.out.println(" << Update Cur EWL >>");
//            BTrek.getDB().preQueryToUpdateDB(psDelCurEWLSQL);
            String prod_mono="",prod_color="",prod_size="";String color = "",qty="",desc="";
            Vector Vec_psMoveEWLSQL = BTrek.getDB().preQueryToVector(pssel_moveCurEWLSQL);
            Vector newVector= new Vector();
            
            for(int  i=0; i < Vec_psMoveEWLSQL.size();i++)
            {
                Vector curRow = (Vector)Vec_psMoveEWLSQL.elementAt(i);
                pssel_prod.setString(1, curRow.elementAt(7).toString());
                ResultSet rs_prod =pssel_prod.executeQuery();

                while(rs_prod.next()){//MONO,DESIGNCOLOR,DESIGNSIZE
                    prod_mono = rs_prod.getString("MONO");
                    prod_color= rs_prod.getString("DESIGNCOLOR");
                    prod_size= rs_prod.getString("DESIGNSIZE");
                }rs_prod.close();

                curRow.add(prod_mono);
                curRow.add(prod_color);
                curRow.add(prod_size);
                pscolorcode.setString(1, prod_color);
                pscolorcode.setString(2, prod_mono);
                pscolorcode.setString(3, prod_size);
                pscolorcode.setString(4, curRow.elementAt(24).toString());
                ResultSet rs = pscolorcode.executeQuery();
                while(rs.next()){
                    color =rs.getString("RGB");
                    qty = rs.getString("ORDERQTTY");
                    desc = rs.getString("DESIGNDESC");
                }rs.close();
                curRow.add(color);
                curRow.add(qty);
                curRow.add(desc);
                newVector.add(curRow);
            }
                movetotxt(false);
                updatemovetotxt_QC();
            } catch (Exception ex) {
                System.out.println("EWLUTIL: "+ex);
            }
    }
    
   public static void clrEWL3M() {
        try {
            int deleted = psdelfrmEWL3M.executeUpdate();

            AppLogger.log(
                EWLUTIL.class.getSimpleName() +
                " | EWL cleanup (3 months) deleted rows: " + deleted
            );

        } catch (SQLException ex) {
            AppLogger.log(
                EWLUTIL.class.getSimpleName() +
                " | ERROR clearing EWL records: " + ex.getMessage()
            );
        }
    }
    //Yuha 16 01 2026
    public static void clrHanger3M() {
        try {
            int deleted = psdelfrmHanger3M.executeUpdate();

            AppLogger.log(
                EWLUTIL.class.getSimpleName() +
                " | HANGER cleanup (3 months) deleted rows: " + deleted
            );

        } catch (SQLException ex) {
            AppLogger.log(
                EWLUTIL.class.getSimpleName() +
                " | ERROR clearing HANGER records: " + ex.getMessage()
            );
        }
    }

    
    // clear duplicate
    public static void clrCurEWL(){
    	try{
	    System.out.println(" << Clear Duplicate >>");
//            BTrek.getDB().preQueryToUpdateDB(psDelCurEWLSQL);
            System.out.println(" << Done >>");
        } catch (Exception ex) {
            System.out.println("EWLUTIL: "+ex);
        }
    }
    
    public static void EWLLog(String strMsg) {
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.

        try {
            FileWriter fw = null; 
            BufferedWriter bw = null; 
            //PrintWriter pw = null;
 
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");  
            LocalDateTime now = LocalDateTime.now();
            String strDate = dtf.format(now);
            
            DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");
            String strDateTime = dtf2.format(now);
                        
            // System.out.println(dtf.format(now));
            //String strAppDir = System.getProperty("user.dir"); //application directory
            String strFileName = "EWLUTILLog_" + strDate + ".txt";
            //String strDir = strAppDir + "/" + strFileName;
            String strDir = "C:\\" + strFileName;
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
            } 
        catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }

    }
}

