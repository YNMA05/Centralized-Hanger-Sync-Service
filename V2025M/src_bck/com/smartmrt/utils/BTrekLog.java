// $Id: BTrekLog.java,v 1.4 2006/01/19 00:56:07 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 20, 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software
 *********************************************************/

package com.smartmrt.utils;

import java.io.*;
import java.util.Date;
import java.text.SimpleDateFormat;

public class BTrekLog {

    public static void openLogFile(){

        SimpleDateFormat DateTimeFormatter = new SimpleDateFormat();
        String fileFormat = "yyyyMMdd_HHmm";
        DateTimeFormatter.applyPattern(fileFormat);

        String logDirName = "Log";
        String logFileName = "Log/log_"+
                             DateTimeFormatter.format(new Date(System.currentTimeMillis())) + ".mrt";

        File logDir = new File(logDirName);
        File logFile = new File(logFileName);

        //create new directory if it doesn't exist
        if(!logDir.isDirectory()){
            if(!logDir.mkdir()){
                System.out.println("Error creating log directory!");
            }
        }

        //create new file if it doesn't exist

        if(!logFile.exists()){
            try{
                if(!logFile.createNewFile()){
                    System.out.println("Error creating new Log file!");
                }
            } catch (IOException ex){
                System.out.println(ex);
            }
        }

        //redirect all system.out
        try{
            FileOutputStream fos = new FileOutputStream(logFileName);
            PrintStream ps = new PrintStream(fos);
            System.setOut(ps);
            System.setErr(ps);
        } catch (FileNotFoundException ex){
            System.out.println(ex);
        }
    }
}
