package com.smartmrt.utils;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.smartmrt.connection.client.*;
import com.smartmrt.main.security.MD5Password;

import java.io.File;
import java.util.*;

import javax.swing.*;

public class Database_Clean {

    public static void main (String[] args){
        cleanActivate();
    }

    private static void bk_restore(String dbname, boolean bundleLog){
        //back up and restore to reduce the unused spaced (pack the database again)
        String srcFile = dbname;
        String bkupFile = srcFile + ".gbk";

        String bkcommandLine = "gbak -b -user sysdba -password masterkey \""+srcFile+"\" \""+bkupFile+"\"";
        String rscommandLine = "gbak -r -user sysdba -password masterkey \""+bkupFile+"\" \""+srcFile+"\"";
        File delFile = new File(srcFile);
        File delFile2 = new File(bkupFile);

        try{
            System.out.println(bkcommandLine);
            Process bkprocess = java.lang.Runtime.getRuntime().exec(bkcommandLine);
            bkprocess.waitFor();

            if(delFile.exists()){
                delFile.delete();
            }

            System.out.println(rscommandLine);
            Process rsprocess = java.lang.Runtime.getRuntime().exec(rscommandLine);
            rsprocess.waitFor();

            if(delFile2.exists()){
                delFile2.delete();
            }

        } catch (Exception ex){
            System.out.println(ex);
        }
    }


    public static void cleanActivate(){

        DBInterface dbconnection = null;
        DBInterface dbconnection2 = null;
        String samplequery = null;

        String confirmTitle = "Database Cleaning";
        String confirmMessage = "Confirm Cleaning Database?";
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;
        int selectedValue = JOptionPane.showConfirmDialog(null, confirmMessage, confirmTitle,
                            optionType, msgType);

        if (selectedValue==0){

            try {
                dbconnection = new DBInterface();
            } catch (Exception ex){
                System.out.println(ex);
            }

//            try {
//                samplequery = "DELETE from BUNDLE;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

            try {
                samplequery = "DELETE from BUNDLESEQ;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try {
                samplequery = "DELETE from BUNDLE_OPLIST;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from CO;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try {
                samplequery = "DELETE from COBUNDLE;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try {
                samplequery = "DELETE from COLAYER;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

//            try{
//                samplequery = "DELETE from COLOR_DB;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

            try{
                samplequery = "DELETE from COSIZERATIO;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

//            try{
//                samplequery = "DELETE from CUSTOMER;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

//            try{
//                samplequery = "DELETE from DESIGN;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from DESIGNSEQ;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

//            try{
//                samplequery = "DELETE from EMP;";
//                dbconnection.queryToUpdateDB(samplequery);
//
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

            try{
                samplequery = "DELETE from EMPMONTHLYRECORD;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from EMP_IN_OUT;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from EWL;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

//            try{
//                samplequery = "DELETE from GENERALREJECT;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

            try{
                samplequery = "DELETE from LASTBUNDLE;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from LOADBUNDLE;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from LOADHANGER;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

//            try{
//                samplequery = "DELETE from MACHINE;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from MACHINEDETAIL;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

//            try{
//                samplequery = "DELETE from MAIN;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from MO;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from MOCOLOR;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from MOMATERIALCOLOR;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from MOMATERIALPART;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from MOMATERIALSUBPART;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from MOQUANTITY;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from MOSIZE;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from MO_OPSEQ;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }


            try{
                samplequery = "UPDATE MO SET STATUS=\'NEW\'";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

//            try{
//                samplequery = "DELETE from OFFDAY;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from OPERATION;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from PAYCAT;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

            //		    try{
            //			    samplequery = "DELETE from PREV_PRODUCTION;";
            //			    dbconnection.queryToUpdateDB(samplequery);
            //			} catch (Exception ex){
            //		    	System.out.println(ex);
            //		    }

            try{
                samplequery = "DELETE from PRODUCTION;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

//            try{
//                samplequery = "DELETE from PRODUCTIONLINE;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

            try{
                samplequery = "DELETE from QCNONDEFECTENTRY;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from QCREJECTENTRY;";
                dbconnection.queryToUpdateDB(samplequery);

            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from QCREWORKENTRY;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }
            
            try{
                samplequery = "DELETE from QCREPAIRREC;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }
            
            try{
                samplequery = "DELETE from QCREJECTMATREC;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from QCREJECTEWREC;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from QCSENTREWORK;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try{
                samplequery = "DELETE from REWORKEWL;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

//            try{
//                samplequery = "DELETE from SHIPPINGDEST;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from SHIPPINGMODE;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

//            try{
//                samplequery = "DELETE from SIZE_DB;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

//            try{
//                samplequery = "UPDATE SKILLPAY SET SkillDesc='', PercentDev=1, DailyBonus=0";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }



            try{
                samplequery = "DELETE from SKILLRECORD;";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

//            try{
//                samplequery = "DELETE from STATION;";
//                dbconnection.queryToUpdateDB(samplequery);
//
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

//            try{
//                samplequery = "DELETE from STATIONASSIGN;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

//            try{
//                samplequery = "DELETE from TEMPBUNDLESEQ;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

//            try{
//                samplequery = "DELETE from USER_ACCOUNT;";
//                dbconnection.queryToUpdateDB(samplequery);
//
//                samplequery = "INSERT INTO USER_ACCOUNT "+
//                              "(USERNAME, PASSWD, GROUPID) VALUES "+
//                              "('admin', '"+MD5Password.getEncodedPassword("smc")+"', 'Administrator')";
//                dbconnection.queryToUpdateDB(samplequery);
//
//
//            } catch (Exception ex){
//                System.out.println(ex);
//            }
//
//            try{
//                samplequery = "DELETE from USER_GROUP;";
//                dbconnection.queryToUpdateDB(samplequery);
//
//                samplequery = "INSERT INTO USER_GROUP "+
//                              "(GROUPID, GROUPDESC, USERSETUP, GLOBALSETUP, WKSHIFTSETUP, DATABASESETUP, "+
//                              "MAINDATASETUP, EMPDATASETUP, OFFDAYSETUP, PAYCATSETUP, CUTTINGRMSETUP, PRODSETUP,"+
//                              "SKILLSETUP, EDITSETUP, QCSETUP, PAYROLLSETUP, TOOLSETUP, CHANGEBUNDLESETUP, "+
//                              "Bkup_Restore) VALUES "+
//                              "('Administrator', 'Access to All Modules', 'Y', 'Y', 'Y', 'Y',"+
//                              "'Y', 'Y', 'Y', 'Y', 'Y', 'Y',"+
//                              "'Y', 'Y', 'Y', 'Y', 'Y', 'Y',"+
//                              "'Y')";
//                dbconnection.queryToUpdateDB(samplequery);
//
//            } catch (Exception ex){
//                System.out.println(ex);
//            }

//            try{
//                samplequery = "DELETE from WORKSHIFT;";
//                dbconnection.queryToUpdateDB(samplequery);
//            } catch (Exception ex){
//                System.out.println(ex);
//            }


            try{
                samplequery = "SET GENERATOR EWL_EWKLOGID_GEN TO 0";
                dbconnection.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }


            try{
                dbconnection2 = new DBInterface(true);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try {
                samplequery = "DELETE from BUNDLE;";
                dbconnection2.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }

            try {
                samplequery = "DELETE from CARDLOG;";
                dbconnection2.queryToUpdateDB(samplequery);
            } catch (Exception ex){
                System.out.println(ex);
            }


            //back up and restore to resize and clean up unused space.

            //shut down my own database connection
            BTrek.close_DB_Access();
            dbconnection.close();
            dbconnection2.close();

            bk_restore(BTrek.getDB().DB_NAME, false);
            bk_restore(BTrek.getDB().BUNDLE_DB_NAME, true);

            System.out.println("Completed and quit!");

            //JOptionPane.showMessageDialog(null,"Completed Reset -> Quit!");

            System.exit(0);
        }
    }


}

