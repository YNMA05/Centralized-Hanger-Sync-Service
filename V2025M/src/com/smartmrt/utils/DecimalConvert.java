package com.smartmrt.utils;

import com.smartmrt.BTrek;

import java.text.DecimalFormat;
import javax.comm.*;
import java.io.*;
import javax.swing.*;
import java.awt.event.*;
import java.util.StringTokenizer;



public class DecimalConvert {


    String DCStyle = "#.00";
    String PieceRateFormat;
    String SAMFormat;
    String MoneyFormat;
    String PayRateFormat;

    String PieceRateDP = "";
    String SAMDP = "";
    String MoneyDP = "";
    String PayRateDP = "";

    public void SetDecimal() {


        int DecimalPlace = 0;


        /* Get Decimal Places from Setup File */
        GetGlobalValue();

        // Assign Each Value to its corresponding style
        for(int i=1;i<5;i++)
        {
            switch(i)
            {
            case 1: DecimalPlace = Integer.parseInt(PieceRateDP); break;
            case 2:	DecimalPlace = Integer.parseInt(SAMDP); break;
            case 3:	DecimalPlace = Integer.parseInt(MoneyDP); break;
            case 4:	DecimalPlace = Integer.parseInt(PayRateDP); break;
            }
            switch (DecimalPlace)
            {
             
            case 1: DCStyle = "#.0"; break;
            case 2: DCStyle = "#.00"; break;
            case 3: DCStyle = "#.000"; break;
            case 4: DCStyle = "#.0000"; break;
            default: DCStyle = "#"; break;
            
            }
            switch(i)
            {
            case 1: PieceRateFormat = DCStyle; break;
            case 2:	SAMFormat = DCStyle; break;
            case 3:	MoneyFormat = DCStyle; break;
            case 4:	PayRateFormat = DCStyle; break;
            }

        }

    }

    private void GetGlobalValue(){

         final String SETUP_FILE_NAME = BTrek.globalsetting();
        //final String SETUP_FILE_NAME = "setup/globalSetting.mrt";

        try{

            //read the global setting file to initialise the Decimal Places

            File setupFile = new File(SETUP_FILE_NAME);
            String newLine = new String();
            if(setupFile.exists()){

                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);

                while ((newLine = br.readLine()) != null) {

                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                    }
                    else if(newLine.charAt(0) == '/'){
                        //System.out.println("\tIgnore Comment Line");
                    }
                    else{
	                    String GlobalVarName = "";
	                    String GlobalVarValue = "";

						try{		
		                StringTokenizer token = new StringTokenizer(newLine, "=");
	                    	GlobalVarName = token.nextToken();
		                    GlobalVarName = GlobalVarName.trim();
		
		                    if(GlobalVarName.equals("PieceRateDecimal")){
		                    	GlobalVarValue = token.nextToken();		
			                    GlobalVarValue = GlobalVarValue.trim();

		                        PieceRateDP = GlobalVarValue;
		                    }
		                    if(GlobalVarName.equals("SAMDecimal")){
		                    	GlobalVarValue = token.nextToken();		
			                    GlobalVarValue = GlobalVarValue.trim();

		                        SAMDP = GlobalVarValue;
		                    }
		                    if(GlobalVarName.equals("MoneyDecimal")){
		                    	GlobalVarValue = token.nextToken();		
			                    GlobalVarValue = GlobalVarValue.trim();

		                        MoneyDP = GlobalVarValue;
		                    }
		                    if(GlobalVarName.equals("PayRateDecimal")){
		                    	GlobalVarValue = token.nextToken();		
			                    GlobalVarValue = GlobalVarValue.trim();

		                        PayRateDP = GlobalVarValue;
		                    }
		
	                    } catch (Exception exToken){
	                    	System.err.println("loadImagePathNLang: "+exToken);
	                    	if(!GlobalVarName.equals("")){
		                    	JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal")+GlobalVarName+" ", BTrek.getRBString("Message"), 1);
	                    	}
	                    	else{
		                    	JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal"), BTrek.getRBString("Message"), 1);
	                    	}
	                    	System.exit(1);
	                    }


                    }

                }
                br.close();

            }
            else {
                System.out.println("Setup file ["+SETUP_FILE_NAME+"] not found -- use default Decimal Places 2");
                //System.exit(1);
            }

        }
        catch(FileNotFoundException e)
        {
            System.out.println("Setup file ["+SETUP_FILE_NAME+"] not found");
        }
        catch(IOException ioe)
        {
            System.out.println("Setup file ["+SETUP_FILE_NAME+"] not found - IOException");
        }

    }

    //Generic Setting of Decimal Places
    public String DecimalLimit(String input,int Length) {

        String DecimalLength = "#.";
        //Append 0 at the back
//        for(int k=0;k<Length;k++)
//        {
//            DecimalLength += "0";
//        }

        //DecimalFormat DecimalLimitFormat = new DecimalFormat(DecimalLength);
        DecimalFormat DecimalLimitFormat = new DecimalFormat(MoneyFormat);
        double d = Double.valueOf(input).doubleValue();

        //if(d>=1){
        if(d>=1){
            return DecimalLimitFormat.format(d);
        }else {
            //String zero = "0";
            //return zero.concat(DecimalLimitFormat.format(d));
            String zero ="0";
            if(MoneyFormat.equals("#")){
                return zero;}
            else{
                return zero.concat(DecimalLimitFormat.format(d));}
        }
    }
    //overload method
    public String DecimalLimit(float input,int Length) {

       String DecimalLength = "#.";
        String retval;
        String zero = "0";
              
        //Append 0 at the back   
 /*        for(int k=0;k<Length;k++)
        {
           DecimalLength += "0";               
        }              
*/
      //  DecimalFormat DecimalLimitFormat = new DecimalFormat(DecimalLength);
        SetDecimal();
        DecimalFormat DecimalLimitFormat = new DecimalFormat(MoneyFormat);

        //if(input>=1){
        if(input>=1){
            retval = DecimalLimitFormat.format(input);

            return retval;
        }else {
            //retval = zero.concat(DecimalLimitFormat.format(input));
            retval="0";
            //return retval;
            
            //String zero ="0";
            if(MoneyFormat.equals("#")){
                return retval;}
            else{
                return retval.concat(DecimalLimitFormat.format(input));}
        }
    }
    

    //Decimal Places for PieceRate
    public String PieceRateDecimal(String input)
    {
        SetDecimal();
        DecimalFormat PieceRateDecimalFormat = new DecimalFormat(PieceRateFormat);
        double d = Double.valueOf(input).doubleValue();

        if(d>=1){
            return PieceRateDecimalFormat.format(d);
        }else {
            String zero = "0";
            //return zero.concat(PieceRateDecimalFormat.format(d));
            
            if(PieceRateFormat.equals("#")){
                return zero;}
            else{
                return zero.concat(PieceRateDecimalFormat.format(d));}
        }
    }
    //Overload method
    public String PieceRateDecimal(float input)
    {
        String retval;

        retval = Float.toString(input);

        retval = PieceRateDecimal(retval);

        return retval;
    }


    //Decimal Places for SAM
    public String SAMDecimal(String input)
    {
        SetDecimal();
        DecimalFormat SAMDecimalFormat = new DecimalFormat(SAMFormat);
        double d = Double.valueOf(input).doubleValue();

        if(d>=1){ 
            return SAMDecimalFormat.format(d);
        }else {
            String zero = "0";
            //return zero.concat(SAMDecimalFormat.format(d));
            
            if(SAMFormat.equals("#")){
                return zero;}
            else{
                return zero.concat(SAMDecimalFormat.format(d));}
        }
    }
    //Overload method
    public String SAMDecimal(float input)
    {
        String retval;

        retval = Float.toString(input);

        retval = SAMDecimal(retval);

        return retval;
    }

    //Decimal Places for SAM
    public String NormalDecimal(String input)
    {
        SetDecimal();
        DecimalFormat SAMDecimalFormat = new DecimalFormat("#.0"); 
        double d = Double.valueOf(input).doubleValue();

        if(d>=1){
            return SAMDecimalFormat.format(d);
        }else {
            String zero = "0";
            //return zero.concat(SAMDecimalFormat.format(d));
            
            if(SAMFormat.equals("#")){
                return zero;}
            else{
                return zero.concat(SAMDecimalFormat.format(d));}
        }
    }
    //Overload method
    public String NormalDecimal(float input)
    {
        String retval;

        retval = Float.toString(input);

        retval = NormalDecimal(retval);

        return retval;
    }
    
    //Decimal Places for Money
    public String MoneyDecimal(String input)
    {
        SetDecimal();
        DecimalFormat MoneyDecimalFormat = new DecimalFormat(MoneyFormat);
        double d = Double.valueOf(input).doubleValue();

        if(d>=1){
            return MoneyDecimalFormat.format(d);
        }else {
            String zero = "0";
            //return zero.concat(MoneyDecimalFormat.format(d));
            
             if(MoneyFormat.equals("#")){
                return zero;}
            else{
                return zero.concat(MoneyDecimalFormat.format(d));}
        }
    }
    //Overload method
    public String MoneyDecimal(float input)
    {
        String retval;

        retval = Float.toString(input);

        retval = MoneyDecimal(retval);

        return retval;
    }
    //Decimal Places for PayRate
    public String PayRateDecimal(String input)
    {
        SetDecimal();
        DecimalFormat PayRateDecimalFormat = new DecimalFormat(PayRateFormat);
        double d = Double.valueOf(input).doubleValue();

        if(d>=1){
            return PayRateDecimalFormat.format(d);
        }else {
            String zero = "0";
            //return zero.concat(PayRateDecimalFormat.format(d));
            
            if(PayRateFormat.equals("#")){
                return zero;}
            else{
                return zero.concat(PayRateDecimalFormat.format(d));}
        }
    }

    //Overload method
    public String PayRateDecimal(float input)
    {
        String retval;

        retval = Float.toString(input);

        retval = PayRateDecimal(retval);

        return retval;
    }
}


