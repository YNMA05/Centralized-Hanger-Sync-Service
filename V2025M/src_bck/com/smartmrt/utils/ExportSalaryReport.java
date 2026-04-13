package com.smartmrt.utils;
  
import java.sql.*;
import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
import com.smartmrt.BTrek;
import javax.swing.JOptionPane;

public class ExportSalaryReport {
    
    static String expQuery = "Select E.ProdLine, CAST(E.CurWkDate AS DATETIME), "+
            "E.Shift, E.EmpID, E.EmpFName ++ ' ' ++ E.EmpLName, "+
            "E.PRODID, "+
            "E.OpCode, E.OpDesc, "+
            "E.PieceCnt, E.PieceRate, E.PercentDev, E.NormalRate, E.OvertimeRate "+
            "FROM PREV_EWL E "+
            "WHERE  E.CurWkDate=? "+
	    //"GROUP BY E.EmpID "+
            "ORDER BY E.EmpID, E.Shift, E.PRODID, E.OpCode ";
    static String designCodeQry = "Select distinct designcode FROM  PRODUCTION where mono = ? ";
    
    static PreparedStatement psExpQuery;
    static PreparedStatement psdesignCodeQry;
    static PreparedStatement psexpQuery_list;
    
    static Vector ExpColName;
    static Vector ExpHeaderName;
    static Vector curRow;
    static Vector headerRow;
    static Vector exportDataRow;
    static Vector finalExportVec;
    static Vector finalCurRow;
    static Vector TotalIncomeVec;
    static Vector TotalIncomeRow;
    static Vector FinalCombineVec;
    static Vector shift1Vec;
    static Vector shift2Vec;
    static Vector CombineShiftVec;
    
    static SimpleDateFormat FileNameFormatter = new SimpleDateFormat();
    static String fileFormat = "yyyyMMdd";
    
    static SimpleDateFormat DFormatter = new SimpleDateFormat();
    static String dateFormat = "dd/MM/yyyy";
    static SimpleDateFormat DTFormatter = new SimpleDateFormat();
    static String timeFormat = "dd/MM/yyyy HH:mm:ss";
    static SimpleDateFormat DCompFormatter = new SimpleDateFormat();
    static String dateCompFormat = "MMMM d, yyyy";
    
    static String baseExportDirLoc = "C:/Program Files/SMCPL/BTrekData";
    
    //prepare statement
    static private void preStat(){
        FileNameFormatter.applyPattern(fileFormat);
        DFormatter.applyPattern(dateFormat);
        DTFormatter.applyPattern(timeFormat);
        DCompFormatter.applyPattern(dateCompFormat);
        
        ExpHeaderName = new Vector();
        ExpHeaderName.add(BTrek.getRBString("GSProdLn"));   	//0
        ExpHeaderName.add(BTrek.getRBString("Date"));     	//1  TS
        //compile the preparedstatement
        try{
            psExpQuery = BTrek.getDB().getPreStat(expQuery);
            
            ExpColName = new Vector();
            
            ExpColName.add(BTrek.getRBString("TCELEmpID"));
            ExpColName.add(BTrek.getRBString("TCELEmpNameS"));
            ExpColName.add(BTrek.getRBString("WSShift"));		//4
            ExpColName.add(BTrek.getRBString("SubMDesign"));//6
            ExpColName.add(BTrek.getRBString("TCODBOpCode"));		//12
            ExpColName.add(BTrek.getRBString("TCODBDesc"));		//13
            ExpColName.add(BTrek.getRBString("EDEAmt"));		//16
            ExpColName.add(BTrek.getRBString("GSPcsRate"));		//18
            ExpColName.add(BTrek.getRBString("PDBSklRate"));		
            ExpColName.add(BTrek.getRBString("TCPDBTimeRate"));		
            ExpColName.add(BTrek.getRBString("ProdWage"));
            ExpColName.add(BTrek.getRBString("PRLTotalPay"));
            		//3
            psdesignCodeQry = BTrek.getDB().getPreStat(designCodeQry);
        } catch (Exception ex){
            System.out.println(ex);
        }
    }
    
 static public void ExportByDate_list(java.sql.Date selDate){
        boolean vectorExist = false;
        boolean RecExist = false;
        float totalAmount = 0;
        float timeRate = 0;
        float skillRate = 0;
        float pcsRate=0;
        float income=0;
        float totalIncome =0;
        Vector exportData =  new Vector();
        try{
            preStat();
            readGlobalExportPath();
            
            psExpQuery.setDate(1,selDate);
            
            Vector exportDataVec = BTrek.getDB().preQueryToVector(psExpQuery);
            
            String yyyyMMDDStr = FileNameFormatter.format(new java.util.Date(selDate.getTime()));
            if(baseExportDirLoc.endsWith("/") || baseExportDirLoc.endsWith("\\")){
                int newSize = baseExportDirLoc.length() - 1;
                baseExportDirLoc = baseExportDirLoc.substring(0,newSize);
            }
            
            System.out.println("<<<< Exporting Salary data "+ DFormatter.format(new java.util.Date(selDate.getTime()))+
                    " at "+DTFormatter.format(new java.util.Date(System.currentTimeMillis()))+" >>>>>");
            
            String logExportDirName = baseExportDirLoc + "/PayrollReport";
            String logYearDirName = logExportDirName + "/Y" + yyyyMMDDStr.substring(2,4);
            String logMonthDirName = logYearDirName + "/M" + yyyyMMDDStr.substring(4,6);
            String logFileName = logMonthDirName+"/"+yyyyMMDDStr+"_list.csv";
            
            File logExportDir = new File(logExportDirName);
            File logYearDir = new File(logYearDirName);
            File logMonthDir = new File(logMonthDirName);
            File logFile = new File(logFileName);
     
            //create new directory if it doesn't exist
            if(!logExportDir.isDirectory()){
                if(!logExportDir.mkdir()){
                    System.out.println("Error creating Export log directory!");
                }
            }
            
            if(!logYearDir.isDirectory()){
                if(!logYearDir.mkdir()){
                    System.out.println("Error creating year log directory!");
                }
            }
            
            if(!logMonthDir.isDirectory()){
                if(!logMonthDir.mkdir()){
                    System.out.println("Error creating month log directory!");
                }
            }
            
            if(exportDataVec.size() == 0){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("PRExportErr"), BTrek.getRBString("Message"), 1);
                return;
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
            FileWriter fw     = new FileWriter(logFile);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("TBPayroll")+"\"");
            bw. newLine();
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("GSProdLnNo")+ ":"+"\",");
            bw.write("\""+((Vector)exportDataVec.elementAt(0)).elementAt(0).toString()+"\"");
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("Date")+ ":"+"\",");
            java.sql.Timestamp dateFor = (java.sql.Timestamp)(((Vector)exportDataVec.elementAt(0)).elementAt(1));
            bw. write("\""+DFormatter.format(new java.util.Date(dateFor.getTime()))+"\"");
            bw. newLine();
            bw. newLine();
            //first write the column header
            int lastIndex = ExpColName.size()-1;
      
            for(int i=0; i < ExpColName.size(); i++){
                if(i==lastIndex){
                    bw.write("\""+ExpColName.elementAt(i).toString()+"\"");
                    bw.newLine();
                } else{
                    bw.write("\""+ExpColName.elementAt(i).toString()+"\",");
                }
            }
            //add original data to exportData
            for(int i=0; i < exportDataVec.size(); i++){
                curRow = (Vector)exportDataVec.elementAt(i);
                exportData.add(curRow);
            }
            finalExportVec = new Vector();
            for(int m=0; m < exportData.size(); m++){
                Vector finalExportRow = new Vector();
                if(finalExportVec.size() > 0){
                    
                    for(int n=0; n < finalExportVec.size(); n++){
                        
                        if(((Vector)finalExportVec.elementAt(n)).elementAt(0).toString().equals(((Vector)exportData.elementAt(m)).elementAt(2).toString()) &&
                                ((Vector)finalExportVec.elementAt(n)).elementAt(1).toString().equals(((Vector)exportData.elementAt(m)).elementAt(3).toString()) &&
                                ((Vector)finalExportVec.elementAt(n)).elementAt(3).toString().equals(((Vector)exportData.elementAt(m)).elementAt(5).toString()) &&
                                ((Vector)finalExportVec.elementAt(n)).elementAt(4).toString().equals(((Vector)exportData.elementAt(m)).elementAt(6).toString())){
                            
                            vectorExist = true;
                            totalAmount = Float.parseFloat(((Vector)finalExportVec.elementAt(n)).elementAt(6).toString()) + Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(8).toString());
                            pcsRate = Float.parseFloat(((Vector)exportDataVec.elementAt(m)).elementAt(9).toString());
                            skillRate = Float.parseFloat(((Vector)exportDataVec.elementAt(m)).elementAt(10).toString());
                                    
                            finalExportVec.removeElementAt(n);
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(2));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(3));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(4));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(5));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(6));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(7));
                            finalExportRow.add(new Float(totalAmount));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(9));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(10));
                            
                            if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() == 1){
                                //Normal Rate
                                finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(11));
                                timeRate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(11).toString());
                            }
                            else if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() > 1){
                                //Overtime Rate
                                finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(12));
                                timeRate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(12).toString());
                            }
                            income = pcsRate * totalAmount * skillRate * timeRate;
                            finalExportRow.add(BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(income)));
                            finalExportVec.add(finalExportRow);
                            System.out.println("totalIncome Right: " + totalIncome);
                        }
                    }
                    if(vectorExist == false){
                        float rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(9).toString());
                        float totalAmt = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(8).toString());
                        float skill_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(10).toString());
                        float time_rate = 0;
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(2));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(3));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(4));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(5));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(6));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(7));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(8));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(9));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(10));
                     
                        if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() == 1){
                            //Normal Rate
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(11));
                            time_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(11).toString());
                        }
                        else if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() > 1){
                            //Overtime Rate
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(12));
                            time_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(12).toString());
                        }
                        income = rate * totalAmt * skill_rate * time_rate;
                        finalExportRow.add(BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(income)));
                        finalExportVec.add(finalExportRow);
                    }
                }else{
                    float rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(9).toString());
                    float totalAmt = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(8).toString());
                    float skill_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(10).toString());
                    float time_rate = 0;
                    totalIncome = income;
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(2));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(3));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(4));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(5));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(6));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(7));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(8));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(9));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(10));
                    
                    if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() == 1){
                        //Normal Rate
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(11));
                        time_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(11).toString());
                    }
                    else if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() > 1){
                        //Overtime Rate
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(12));
                        time_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(12).toString());
                    }
                    income = rate * totalAmt * skill_rate * time_rate;
                    finalExportRow.add(BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(income)));
                    finalExportVec.add(finalExportRow);
                }
                vectorExist = false;
            }  
            // Retriving Total income
            TotalIncomeVec = new Vector();
            for(int m=0; m < finalExportVec.size(); m++){
                Vector TotalIncomeRow = new Vector();
                if(TotalIncomeVec.size() > 0){
                    for(int n=0; n < TotalIncomeVec.size(); n++){
                        if(((Vector)TotalIncomeVec.elementAt(n)).elementAt(0).toString().equals(((Vector)finalExportVec.elementAt(m)).elementAt(1).toString())){
                            RecExist = true;
                             
                            totalIncome = Float.parseFloat(((Vector)TotalIncomeVec.elementAt(n)).elementAt(1).toString()) + Float.parseFloat(((Vector)finalExportVec.elementAt(m)).elementAt(10).toString());
                            TotalIncomeVec.removeElementAt(n);
                            
                            TotalIncomeRow.add(((Vector)finalExportVec.elementAt(m)).elementAt(1));
                            TotalIncomeRow.add(new Float(totalIncome));
                            TotalIncomeVec.add(TotalIncomeRow);
                        }
                    }
                    if(RecExist == false){
                        float incomeV = Float.parseFloat(((Vector)finalExportVec.elementAt(m)).elementAt(10).toString());
                        totalIncome = incomeV;
                        
                        TotalIncomeRow.add(((Vector)finalExportVec.elementAt(m)).elementAt(1));
                        TotalIncomeRow.add(new Float(totalIncome));
                        TotalIncomeVec.add(TotalIncomeRow);
                    }
                }else{
                    float incomeV = Float.parseFloat(((Vector)finalExportVec.elementAt(m)).elementAt(10).toString());
                    totalIncome = incomeV;
                    TotalIncomeRow.add(((Vector)finalExportVec.elementAt(m)).elementAt(1));
                    TotalIncomeRow.add(new Float(totalIncome));
                    TotalIncomeVec.add(TotalIncomeRow);
                }
                RecExist = false;
            }  
          /********************************************/
          /*
          /* combine into new vector with total income
          /********************************************/
            FinalCombineVec = new Vector();
            String temp_EMPID = "";
                         
            if(finalExportVec.size()>0){
                
                int k = 0;
                for(int j=0; j < finalExportVec.size(); j++){
                    Vector CombineVecRow = new Vector();
                    
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(1));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(2));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(0));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(3));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(4));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(5));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(6));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(7));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(8));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(9));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(10));
                    
                    //Adding total income
                    if(!((Vector)finalExportVec.elementAt(j)).elementAt(1).equals(temp_EMPID)){
                        CombineVecRow.add(BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(((Vector)TotalIncomeVec.elementAt(k)).elementAt(1))));
                    } else{
                        CombineVecRow.add("");
                        k = k-1;
                    }
                    FinalCombineVec.add(CombineVecRow);
                    temp_EMPID = ((Vector)finalExportVec.elementAt(j)).elementAt(1).toString();
                    
                    k++;
                    
                }
            }
 /***************************/
 /*
 /* WRITING DATA TO CSV FILE
 /***************************/
                for(int i=0; i < FinalCombineVec.size(); i++){
                    finalCurRow = (Vector)FinalCombineVec.elementAt(i);
                    int lastFinalExportVec = FinalCombineVec.size()-1;
                    int lastFieldIndex = finalCurRow.size()-1;
                    
                    for(int j=0; j < finalCurRow.size(); j++){
                        
                        if(j==lastFieldIndex){
                            bw.write("\""+finalCurRow.elementAt(j).toString()+"\"");
                            bw.newLine();
                            
                        } else{
                            bw.write("\""+finalCurRow.elementAt(j).toString()+"\",");
                        }
                    }
                    System.out.println("finalCurRow: "+ finalCurRow.toString());
                    if(i==lastFinalExportVec){
                        // Do nothing
                    } else{
                        if ((((Vector)FinalCombineVec.elementAt(i)).elementAt(0).toString().equals(((Vector)FinalCombineVec.elementAt(i+1)).elementAt(0).toString()))){
                            // Do nothing
                        } else{
                            //first write the column header
                            //int lastIndex = ExpColName.size()-1;
                            bw.write("\n");
                        }
                    }
                }
                bw.flush();
                bw.close();
                JOptionPane.showMessageDialog(null,BTrek.getRBString("ExportFile")+logExportDirName, BTrek.getRBString("Message"), 1);  
            } catch (Exception ex){
                System.out.println(ex);
            }
        }   
    
    static public void ExportByDate(java.sql.Date selDate){
        boolean vectorExist = false;
        boolean RecExist = false;
        float totalAmount = 0;
        float timeRate = 0;
        float skillRate = 0;
        float pcsRate=0;
        float income=0;
        float totalIncome =0;
        Vector exportData =  new Vector();
        try{
            preStat();
            readGlobalExportPath();
            psExpQuery.setDate(1,selDate);
            
            Vector exportDataVec = BTrek.getDB().preQueryToVector(psExpQuery);
            
            String yyyyMMDDStr = FileNameFormatter.format(new java.util.Date(selDate.getTime()));
            if(baseExportDirLoc.endsWith("/") || baseExportDirLoc.endsWith("\\")){
                int newSize = baseExportDirLoc.length() - 1;
                baseExportDirLoc = baseExportDirLoc.substring(0,newSize);
            }
            
            System.out.println("<<<< Exporting Salary data "+ DFormatter.format(new java.util.Date(selDate.getTime()))+
                    " at "+DTFormatter.format(new java.util.Date(System.currentTimeMillis()))+" >>>>>");
            
            
            String logExportDirName = baseExportDirLoc + "/PayrollReport";
            String logYearDirName = logExportDirName + "/Y" + yyyyMMDDStr.substring(2,4);
            String logMonthDirName = logYearDirName + "/M" + yyyyMMDDStr.substring(4,6);
            String logFileName = logMonthDirName+"/"+yyyyMMDDStr+".csv";
            
            File logExportDir = new File(logExportDirName);
            File logYearDir = new File(logYearDirName);
            File logMonthDir = new File(logMonthDirName);
            File logFile = new File(logFileName);
     
            //create new directory if it doesn't exist
            if(!logExportDir.isDirectory()){
                if(!logExportDir.mkdir()){
                    System.out.println("Error creating Export log directory!");
                }
            }
            
            if(!logYearDir.isDirectory()){
                if(!logYearDir.mkdir()){
                    System.out.println("Error creating year log directory!");
                }
            }
            
            if(!logMonthDir.isDirectory()){
                if(!logMonthDir.mkdir()){
                    System.out.println("Error creating month log directory!");
                }
            }
            
            if(exportDataVec.size() == 0){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("PRExportErr"), BTrek.getRBString("Message"), 1);
                return;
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
            FileWriter fw     = new FileWriter(logFile);
            BufferedWriter bw = new BufferedWriter(fw);
         
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("TBPayroll")+"\"");
            bw. newLine();
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("GSProdLnNo")+ ":"+"\",");
            bw.write("\""+((Vector)exportDataVec.elementAt(0)).elementAt(0).toString()+"\"");
            bw. newLine();
            bw.write("\""+""+"\",");
            bw.write("\""+BTrek.getRBString("Date")+ ":"+"\",");
            java.sql.Timestamp dateFor = (java.sql.Timestamp)(((Vector)exportDataVec.elementAt(0)).elementAt(1));
            bw. write("\""+DFormatter.format(new java.util.Date(dateFor.getTime()))+"\"");
            bw. newLine();
            bw. newLine();
 
            //first write the column header
            int lastIndex = ExpColName.size()-1;
      
            for(int i=0; i < ExpColName.size(); i++){
                if(i==lastIndex){
                    bw.write("\""+ExpColName.elementAt(i).toString()+"\"");
                    bw.newLine();
                } else{
                    bw.write("\""+ExpColName.elementAt(i).toString()+"\",");
                }
            }
            //add original data to exportData
            for(int i=0; i < exportDataVec.size(); i++){
                
                curRow = (Vector)exportDataVec.elementAt(i);
                
                exportData.add(curRow);
            }
         
            finalExportVec = new Vector();
            for(int m=0; m < exportData.size(); m++){
                Vector finalExportRow = new Vector();
                
                if(finalExportVec.size() > 0){
                    
                    for(int n=0; n < finalExportVec.size(); n++){
                        
                        if(((Vector)finalExportVec.elementAt(n)).elementAt(0).toString().equals(((Vector)exportData.elementAt(m)).elementAt(2).toString()) &&
                                ((Vector)finalExportVec.elementAt(n)).elementAt(1).toString().equals(((Vector)exportData.elementAt(m)).elementAt(3).toString()) &&
                                ((Vector)finalExportVec.elementAt(n)).elementAt(3).toString().equals(((Vector)exportData.elementAt(m)).elementAt(5).toString()) &&
                                ((Vector)finalExportVec.elementAt(n)).elementAt(4).toString().equals(((Vector)exportData.elementAt(m)).elementAt(6).toString())){
                            
                            vectorExist = true;
                            totalAmount = Float.parseFloat(((Vector)finalExportVec.elementAt(n)).elementAt(6).toString()) + Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(8).toString());
                            pcsRate = Float.parseFloat(((Vector)exportDataVec.elementAt(m)).elementAt(9).toString());
                            skillRate = Float.parseFloat(((Vector)exportDataVec.elementAt(m)).elementAt(10).toString());
                                    
                            finalExportVec.removeElementAt(n);
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(2));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(3));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(4));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(5));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(6));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(7));
                            finalExportRow.add(new Float(totalAmount));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(9));
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(10));
                            
                            if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() == 1){
                                //Normal Rate
                                finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(11));
                                timeRate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(11).toString());
                            }
                            else if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() > 1){
                                //Overtime Rate
                                finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(12));
                                timeRate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(12).toString());
                            }
                            income = pcsRate * totalAmount * skillRate * timeRate;
                            finalExportRow.add(BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(income)));
                            finalExportVec.add(finalExportRow);
                            System.out.println("totalIncome Right: " + totalIncome);
                        }
                    }
                    
                    if(vectorExist == false){
                        
                        float rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(9).toString());
                        float totalAmt = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(8).toString());
                        float skill_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(10).toString());
                        float time_rate = 0;
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(2));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(3));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(4));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(5));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(6));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(7));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(8));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(9));
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(10));
                     
                        if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() == 1){
                            //Normal Rate
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(11));
                            time_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(11).toString());
                        }
                        else if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() > 1){
                            //Overtime Rate
                            finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(12));
                            time_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(12).toString());
                        }
                        
                        income = rate * totalAmt * skill_rate * time_rate;
                        
                        //finalExportRow.add(new Float(income));
                        finalExportRow.add(BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(income)));
                        
                        finalExportVec.add(finalExportRow);
                    }
                }else{
                    
                    float rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(9).toString());
                    float totalAmt = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(8).toString());
                    float skill_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(10).toString());
                    float time_rate = 0;
                    
                    totalIncome = income;
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(2));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(3));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(4));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(5));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(6));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(7));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(8));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(9));
                    finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(10));
                    
                    if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() == 1){
                        //Normal Rate
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(11));
                        time_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(11).toString());
                    }
                    else if(((Vector)exportData.elementAt(m)).elementAt(2).toString().length() > 1){
                        //Overtime Rate
                        finalExportRow.add(((Vector)exportData.elementAt(m)).elementAt(12));
                        time_rate = Float.parseFloat(((Vector)exportData.elementAt(m)).elementAt(12).toString());
                    }
                    
                    income = rate * totalAmt * skill_rate * time_rate;
                    finalExportRow.add(BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(income)));
                    
                    finalExportVec.add(finalExportRow);
                }
                vectorExist = false;
            }  
                            
            // Retriving Total income
            TotalIncomeVec = new Vector();
            for(int m=0; m < finalExportVec.size(); m++){
                Vector TotalIncomeRow = new Vector();
                
                if(TotalIncomeVec.size() > 0){
                    
                    for(int n=0; n < TotalIncomeVec.size(); n++){
                        if(((Vector)TotalIncomeVec.elementAt(n)).elementAt(0).toString().equals(((Vector)finalExportVec.elementAt(m)).elementAt(1).toString())){
                            
                            RecExist = true;
                             
                            totalIncome = Float.parseFloat(((Vector)TotalIncomeVec.elementAt(n)).elementAt(1).toString()) + Float.parseFloat(((Vector)finalExportVec.elementAt(m)).elementAt(10).toString());
                            TotalIncomeVec.removeElementAt(n);
                            
                            TotalIncomeRow.add(((Vector)finalExportVec.elementAt(m)).elementAt(1));
                            TotalIncomeRow.add(new Float(totalIncome));
                            TotalIncomeVec.add(TotalIncomeRow);
                        }
                    }
                    if(RecExist == false){
                        float incomeV = Float.parseFloat(((Vector)finalExportVec.elementAt(m)).elementAt(10).toString());
                        totalIncome = incomeV;
                        
                        TotalIncomeRow.add(((Vector)finalExportVec.elementAt(m)).elementAt(1));
                        TotalIncomeRow.add(new Float(totalIncome));
                        TotalIncomeVec.add(TotalIncomeRow);
                    }
                }else{
                    float incomeV = Float.parseFloat(((Vector)finalExportVec.elementAt(m)).elementAt(10).toString());
                    totalIncome = incomeV;
                    TotalIncomeRow.add(((Vector)finalExportVec.elementAt(m)).elementAt(1));
                    TotalIncomeRow.add(new Float(totalIncome));
                    TotalIncomeVec.add(TotalIncomeRow);
                }
                RecExist = false;
            }  
  /********************************************/
  /*
  /* combine into new vector with total income
  /********************************************/
            FinalCombineVec = new Vector();
            String temp_EMPID = "";
                         
            if(finalExportVec.size()>0){
                
                int k = 0;
                for(int j=0; j < finalExportVec.size(); j++){
                    
                    Vector CombineVecRow = new Vector();
                    
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(1));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(2));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(0));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(3));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(4));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(5));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(6));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(7));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(8));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(9));
                    CombineVecRow.add(((Vector)finalExportVec.elementAt(j)).elementAt(10));
                    //Adding total income
                    if(!((Vector)finalExportVec.elementAt(j)).elementAt(1).equals(temp_EMPID)){
                        CombineVecRow.add(BTrek.getDecimalConvert().PieceRateDecimal(String.valueOf(((Vector)TotalIncomeVec.elementAt(k)).elementAt(1))));
                    } else{
                        CombineVecRow.add("");
                        k = k-1;
                    }
                    FinalCombineVec.add(CombineVecRow);
                    temp_EMPID = ((Vector)finalExportVec.elementAt(j)).elementAt(1).toString();
                    
                    k++;
                }
            }
 /***************************/
 /*
 /* WRITING DATA TO CSV FILE
 /***************************/
                for(int i=0; i < FinalCombineVec.size(); i++){
                    finalCurRow = (Vector)FinalCombineVec.elementAt(i);
                    
                    int lastFinalExportVec = FinalCombineVec.size()-1;
                    int lastFieldIndex = finalCurRow.size()-1;
                    
                    for(int j=0; j < finalCurRow.size(); j++){
                        
                        if(j==lastFieldIndex){
                            bw.write("\""+finalCurRow.elementAt(j).toString()+"\"");
                            bw.newLine();
                            
                        } else{
                            bw.write("\""+finalCurRow.elementAt(j).toString()+"\",");
                        }
                        
                    }
                    System.out.println("finalCurRow: "+ finalCurRow.toString());
                    
                    
                    if(i==lastFinalExportVec){
                        // Do nothing
                    } else{
                        if ((((Vector)FinalCombineVec.elementAt(i)).elementAt(0).toString().equals(((Vector)FinalCombineVec.elementAt(i+1)).elementAt(0).toString()))){
                            // Do nothing
                        } else{
                            //first write the column header
                            bw.write("\n");
                            bw.write("\n");
                            for(int j=0;j < ExpColName.size(); j++){
                                if(j==lastIndex){
                                    
                                    bw.write("\""+ExpColName.elementAt(j).toString()+"\"");
                                    bw.newLine();
                                    
                                } else{
                                    
                                    bw.write("\""+ExpColName.elementAt(j).toString()+"\",");
                                    //                                                               bw.write("\n");
                                }
                            }
                        }
                    }
                }
                bw.flush();
                bw.close();
               JOptionPane.showMessageDialog(null, BTrek.getRBString("ExportFile")+logExportDirName, BTrek.getRBString("Message"), 1);  
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
        
        static private void readGlobalExportPath(){
            try{
                String SETUP_FILE_NAME = BTrek.globalsetting();
                //read the global setting file to initialise the database IP address
                File setupFile = new File(SETUP_FILE_NAME);
                String newLine = new String();
                if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader br = new BufferedReader(fr);
                    while ((newLine = br.readLine()) != null) {
                        if(newLine.trim().equals("")){
                        } else if(newLine.charAt(0) == '/'){
                        } else{
                            StringTokenizer token = new StringTokenizer(newLine, "=");
                            String GlobalVarName = "";
                            String GlobalVarValue = "";
                            try{
                                GlobalVarName = token.nextToken();
                                GlobalVarName = GlobalVarName.trim();
                                if(GlobalVarName.equals("SALARY_PATH")){
                                    GlobalVarValue = token.nextToken();
                                    GlobalVarValue = GlobalVarValue.trim();
                                    //store export path location
                                    baseExportDirLoc = GlobalVarValue;
                                }
                            } catch (Exception exToken){
                                System.err.println("loadImagePathNLang: "+exToken);
                                if(!GlobalVarName.equals("")){
                                    System.out.println("Error loading Global Variable, "+GlobalVarName+" in GlobalSetupFile!");
                                } else{
                                    System.out.println("Error loading Global Variable in GlobalSetupFile!");
                                }
                            }
                        }
                    }
                    br.close();
                    fr.close();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
    }
    
