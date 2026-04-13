/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.smartmrt.utils;

/**
 *
 * @author User
 */
import com.smartmrt.BTrek;
import java.io.FileOutputStream;
import java.io.*;

import java.io.FileReader;
import java.util.*;

import java.text.SimpleDateFormat;


import java.io.IOException;

public class PDFReport {

    public PDFReport() {
        super();
        Runtime runtime = Runtime.getRuntime();
        try {
            //Pass string in this format to open Batch file
            runtime.exec("cmd /c  D:\\SMC\\BATCH\\pdf.bat");
            ExportEWL.ExportIntegrationReport5(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport6(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport7(BTrek.getWorkShift().getCurWkDate());
                 ExportEWL.ExportIntegrationReport8(BTrek.getWorkShift().getCurWkDate());
                  ExportEWL.ExportIntegrationReport9(BTrek.getWorkShift().getCurWkDate());
                   ExportEWL.ExportIntegrationReport10(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportQCEMPReport(BTrek.getWorkShift().getCurWkDate());
                 ExportEWL.ExportQCMOReport(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport(BTrek.getWorkShift().getCurWkDate());
                 ExportEWL.ExportIntegrationReport1(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportProductionReport(BTrek.getWorkShift().getCurWkDate());
                
        } catch (IOException e) {
            
        }
    }
    
    
    public static void main() {
        Runtime runtime = Runtime.getRuntime();
        try {
            //Pass string in this format to open Batch file
            runtime.exec("cmd /c  D:\\SMC\\BATCH\\pdf.bat");
           ExportEWL.ExportIntegrationReport5(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport6(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport7(BTrek.getWorkShift().getCurWkDate());
                 ExportEWL.ExportIntegrationReport8(BTrek.getWorkShift().getCurWkDate());
                  ExportEWL.ExportIntegrationReport9(BTrek.getWorkShift().getCurWkDate());
                   ExportEWL.ExportIntegrationReport10(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportQCEMPReport(BTrek.getWorkShift().getCurWkDate());
                 ExportEWL.ExportQCMOReport(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport(BTrek.getWorkShift().getCurWkDate());
                 ExportEWL.ExportIntegrationReport1(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportProductionReport(BTrek.getWorkShift().getCurWkDate());
                
        } catch (IOException e) {
            
        }
    }   
         public static void main1() {
        Runtime runtime = Runtime.getRuntime();
        try {
            //Pass string in this format to open Batch file
            runtime.exec("cmd /c  D:\\SMC\\BATCH\\pdf.bat");
           
        } catch (IOException e) {
            
        }
    }
    

    /**Main Method
     * @param args
     */
    
}