// $Id: EWLClean.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 15 August 2005
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 *********************************************************/
package com.smartmrt.utils;

import java.sql.*;  //import all the JDBC classes
import java.util.*;
import com.smartmrt.BTrek;

public class EWLClean {
    static final String CleanEWL = "Delete from EWL where PieceCnt=0 and CURWKDATE < ?";

    static PreparedStatement psCleanEWL;

    public static void initSQL(){
        try{
            psCleanEWL = BTrek.getDB().getPreStat(CleanEWL);
        } catch (Exception ex){
            System.out.println("EWLClean: "+ex);
        }
    }

    public static void cleanEWL (){
        try{

            java.sql.Date curWkDate = BTrek.getWorkShift().getCurWkDate();
//            GregorianCalendar timeVar = new GregorianCalendar();
//            timeVar.setTime((java.util.Date)curWkDate); //set CurWkDate
//            timeVar.add(Calendar.DAY_OF_MONTH, -1); //move back 1 day
//
//            java.sql.Date yesterday = new java.sql.Date(timeVar.getTimeInMillis());
//	
//			System.out.println("Yesterday: "+yesterday);
			System.out.println("curWkDate: "+curWkDate);
            psCleanEWL.setDate(1,curWkDate);
            BTrek.getDB().preQueryToUpdateDB(psCleanEWL);
        } catch (Exception ex) {
            System.out.println("EWLClean: "+ex);
        }

    }
}

