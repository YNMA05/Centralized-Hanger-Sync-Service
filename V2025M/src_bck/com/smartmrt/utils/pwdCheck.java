// $Id: pwdCheck.java,v 1.4 2006/01/19 00:56:09 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery 
 * Date: 03 March 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/
package com.smartmrt.utils;

import com.smartmrt.BTrek;
import java.util.*;

public class pwdCheck {

    public static String ADMIN = "ADMIN";
    public static String ACCOUNT = "ACCT";
    public static String SUPERVISOR = "SUPV";
    //inputs: username, password, groupID
    //output: boolean, EmpInfo
    public static Vector checkPassVec(String username, String password,
                                      String GroupID){
        Vector EmpInfo = null;
        try{
            String pwdQuery = "SELECT P.EmpID, E.EmpName FROM Emp E, Password P WHERE"+
                              " P.UserName=\'"+username+"\' AND P.Password=\'"+password+"\' AND"+
                              " P.Group=\'"+GroupID+"\' AND P.EmpID=E.EmpID";
            EmpInfo = BTrek.getDB().queryToVector(pwdQuery);
            if(EmpInfo.size() > 0){
                EmpInfo.add(0, new Boolean(true));
            }
            else{
                EmpInfo.add(0, new Boolean(false));
            }

        } catch (Exception ex){
            System.out.println(ex);
        }
        return EmpInfo;
    }

    //inputs: username, password, groupID
    //output: boolean
    public static boolean checkPass(String username, String password,
                                    String GroupID){
        try{
            String pwdQuery = "SELECT P.EmpID FROM PASSWORD P WHERE"+
                              " P.UserName=\'"+username+"\' AND P.Password=\'"+password+"\' AND"+
                              " P.Group=\'"+GroupID+"\'";
            Vector returnValue = BTrek.getDB().queryToVector(pwdQuery);

            if(returnValue.size() > 0){
                return true;
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
        return false;
    }
    //inputs: username, password (without checking group
    //output: boolean
    public static Vector checkPassVec(String username, String password){
        Vector EmpInfo = null;
        try{
            String pwdQuery = "SELECT P.EmpID, E.EmpName FROM Emp E, Password P WHERE"+
                              " P.UserName=\'"+username+"\' AND P.Password=\'"+password+"\'"+
                              " AND P.EmpID=E.EmpID";
            EmpInfo = BTrek.getDB().queryToVector(pwdQuery);
            if(EmpInfo.size() > 0){
                EmpInfo.add(0, new Boolean(true));
            }
            else{
                EmpInfo.add(0, new Boolean(false));
            }

        } catch (Exception ex){
            System.out.println(ex);
        }
        return EmpInfo;
    }
}
