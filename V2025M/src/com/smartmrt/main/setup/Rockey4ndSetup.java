
package com.smartmrt.main.setup;

import com.smartmrt.BTrek;
import java.io.*;
import java.util.*;
import java.lang.*;   //import java.lang.Thread
//import rockey4nd.*;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import com.smartmrt.*;
import com.smartmrt.FTsafe.Rockey4nd.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Rockey4ndSetup{
    JFrame frame;
    ChkThreadI currentChkThreadI;
    ChkThreadII currentChkThreadII;
    
    private FTsafe.Rockey4nd rockey4nd;
    private StringEncrypter encrypter;

    //rockey4nd variables
    private short a=0, b=0;
    private short aa, bb, cc, dd;
    private short[] handle=new short[1];
    private int[] lp1=new int[1];
    private int[] lp2=new int[2];
    private short[] p1=new short[2];
    private short[] p2=new short[1];
    private short[] p3=new short[1];
    private short[] p4=new short[1];
    byte[]  buffer=new byte[1024];
    private short retval;
    private boolean checkonce;
//p3[0]
    private String path = "./setup";  // file path for setup advance password (P3P4)
    final static int SleepTime = 300000;// Thread is called every 5 minutes interval
    final static int TrialMonth = 3;     // trial period granted in month
    final static int  TrialDay = 0;      // trial period granted in day
    
    public Rockey4ndSetup(){
     //   static Rockey4nd rockey ;
        rockey4nd = new FTsafe.Rockey4nd();
        initStringEncrypter();
        checkonce = false;
    }
       private void DebugLog(String strMsg) { //added by fiza 161121 //Edit by Yuha 16 01 2026
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
try {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");

        LocalDateTime now = LocalDateTime.now();
        String strDate = dtf.format(now);
        String strDateTime = dtf2.format(now);

        // Log folder
        String logDir = "D:\\V20Logs\\Key";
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

    public boolean CheckRockey(String ActivationKey) {
        //Check Dongle with current installment of BTrek
        //read Activation Code
//        String path = "./setup";
        String path = "./setup";
        String AdvancePwd_encrypted = null;
       // File file = new File(path+"/Setup.MRT");
       
        File file = new File(BTrek.dongle_globalsetting());
//dongle_globalsetting
        if (file.exists()){  // Setup.MRT file exist? If exist, write current working date
            try{             // to rockey4nd
                FileInputStream fistream = new FileInputStream(file);
//                System.out.println("Total file size to read (in bytes) : "
//					+ fistream.available());
                ObjectInputStream obj_istream = new ObjectInputStream(fistream);
                AdvancePwd_encrypted = obj_istream.readUTF();   //retrieve p3
                obj_istream.close();
                fistream.close();
                BTrekRegistration(ActivationKey,AdvancePwd_encrypted);
                initStringEncrypter();
                // Overwrite content of the setup file with null string if Registration is completed
                FileOutputStream fostream = new FileOutputStream(file);
                BufferedOutputStream ostream = new BufferedOutputStream(fostream);
                ObjectOutputStream obj_ostream = new ObjectOutputStream(ostream);
                obj_ostream.writeUTF(" "); // Overwrite existing data with null string
                obj_ostream.flush();
                ostream.close();
                fostream.close();
                file.delete();   //delete P3P4 password setup file once registration is successful
            }catch (IOException ex) {
                System.out.println(ex);
                return false;
            }
        }
        return (VaildateDongle(ActivationKey));
    }

    // Check dongle and ac
    private boolean VaildateDongle(String ActivationKey){

        try{
        // Input: Activation code
           // decrypt activation code to obtain "HID + P1 + P2"
           // ActivationKey = "1V6hdX+NnBcYmd0Qjar3ARMAcIbYLqhY";
            String SerialNo = decryptActivationKey(ActivationKey);
             DebugLog("SerialNo validate dongle" + SerialNo);
           // String dongleNo = decryptActivationKey("1V6hdX+NnBcYmd0Qjar3ARMAcIbYLqhY");
           
            if(SerialNo == null){
                //BTrek.gettcpclient().sendData("closeserver!");
                
               // System.exit(0);
                return false;
            }
            String NullHID = "00000000";  // HID=0 represent activation code is used for trial version only
            String HID = SerialNo.substring(8); // retrieve Hardware ID from activation code
            String confirmTxt;
            getBasicPwd(SerialNo);
            p3[0] = 0; p4[0] = 0;
            
//JOptionPane.showMessageDialog(null,"HID: "+HID +", HID.compareTo(NullHID): "+HID.compareTo(NullHID),"NullHID: "+NullHID,JOptionPane.INFORMATION_MESSAGE);
            if (HID.compareTo(NullHID) != 0){ // is BTrek is activated?
               BTrek.runwithdongleflag=2;
                //if(SerialNo == null){
                // Full version for BTrek
                // find dongle using P1 + P2
               
                retval=rockey4nd.Rockey4nd(rockey4nd.RY_FIND,handle,lp1,lp2,p1,p2,p3,p4,buffer);  
                String HID2 = Integer.toHexString(lp1[0]);
              //   JOptionPane.showMessageDialog(null,"Step1: "+HID +", HID.compareTo(NullHID): "+lp1[0] + "Erroc Code : " + retval ,"NullHID: "+NullHID ,JOptionPane.INFORMATION_MESSAGE);
                if(retval == rockey4nd.ERR_NO_ROCKEY){  
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("errNodongle"),BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
                    DebugLog("No Dongle error!!!");
                    lp1[0]=0;
                    //System.exit(0);
                    return false;
                }else 
                //retval=rockey4nd.rockey4nd(rockey4nd.RY_FIND,handle,lp1,lp2,p1,p2,p3,p4,buffer);   
                // if(retval!=rockey4nd.ERR_SUCCESS){
                    // if (!ActivationKey.equals("1V6hdX+NnBcYmd0Qjar3ARMAcIbYLqhY")) {
//                   JOptionPane.showMessageDialog(null,"HID: "+HID +", Integer.toHexString(lp1[0]) "+Integer.toHexString(lp1[0]),"NullHID: "+NullHID,JOptionPane.INFORMATION_MESSAGE);
                    
                   if(HID2.length()<8)
                    {
                        int len=8-HID2.length();
                        String HID1="";
                        for(int i=0;i<len;i++)
                        {
                            HID1=HID1+"0";
                        }
                        HID2=HID1+HID2;
                    } 
                    if (!HID.equals(HID2)) 
                    {
                    //if (!HID.equals(Integer.toHexString(lp1[0]))) {
                          
//                if(retval!=rockey4nd.ERR_SUCCESS){ 


                    System.out.println("VaildateDongle(): Find Dongle Error");
                    DebugLog("Validate dongle error");
                    confirmTxt = BTrek.getRBString("errKeywrong")+"\n";//+BTrek.getRBString("DongleId")+" : "+HID/*+"ER 51"*/;         
                    JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
                    //BTrek.gettcpclient().sendData("closeserver!");
                    //System.exit(0);
                    return false;
                    
                    
                    
//                }
                }
                 
                
                Integer IntLp1 = new Integer(lp1[0]);
                //System.out.println("User Input HID: " + HID);
                //System.out.println("Dongle HID: " + IntLp1.toHexString(lp1[0])); // 0x82817302
                lp2[0]=0;
                // compare rockey4nd HID with activation code to ensure rockey4nd connected is for the assigned machine (PC)
                if (HID.equals(HID2)) 
                    {

//if (HID.equals(Integer.toHexString(lp1[0]))) { // check HID successful
                    lp1[0]=0;
                    writeRandom();  //write random number to dongle
                    readRandom();   // check dongle once before running thread
                    currentChkThreadII = new ChkThreadII();
                    currentChkThreadII.start();
                }
//              else{
//                    System.out.println("VaildateDongle(): USB Security Key is invalid.");
//                    confirmTxt = "Activation Key is invalid. Program terminated";
//                    JOptionPane.showMessageDialog(null, confirmTxt,"Dongle Open Error",JOptionPane.INFORMATION_MESSAGE);
//                    lp1[0]=0;
//                    //System.exit(1);
//                    return false;
//                }
            }else {
//                 Trial version for BTrek
                datechecker(Time2());
                Check_Module(false);  // check dongle once before running thread
                currentChkThreadI = new ChkThreadI();
                currentChkThreadI.start();
            }
        } catch (Exception ex){
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);
        }

        return true;
    }

    // Setup for activation with dongle
    private void BTrekRegistration(String ActivationKey, String AdvancePwd_encrypted){
        // read Setup_.MRT to read offset for P3 = P1 + offset1, P3 = P1 + offset2
        //decrypt offset1 and offset2
        //write current working date in dongle

        String SerialNo = decryptActivationKey(ActivationKey);//get b839 74bb
        String HID = SerialNo.substring(8);
        getBasicPwd(SerialNo);
        DecryptAdvPwd(AdvancePwd_encrypted);
        idWriter();
        //reset
        p1[0]=0; p2[0]=0; p3[0]=0; p4[0]=0;
    }

    private void initStringEncrypter(){
        try {
            String encryptionScheme = "DESede";  // Encryption scheme used in Java
         //   String encryptionKey =  "SINGAPOREMACHINERYSMARTMRT";  // User-defined Encryption key
            String encryptionKey =  "PHIPATANASUPHORNSMARTMRT";  // User-defined Encryption key
            encrypter = new StringEncrypter(encryptionScheme,encryptionKey );
            encryptionScheme = null;
            encryptionKey = null;
        }catch (Exception ex){
            encrypter = null;
            System.out.println(ex);}
        return;
    }

    private void getBasicPwd(String SerialNo){
        int intP1=0, intP2=0;

        String strP1 = SerialNo.substring(0,4);
        String strP2 = SerialNo.substring(4,8);

        try{ // convert String P1 to Short
            intP1 = Integer.valueOf(strP1, 16).intValue();
        }
        catch (Exception e){
            System.err.println(e);
        }

        try{ // convert String P1 to Short
            intP2 = Integer.valueOf(strP2, 16).intValue();//convert dec number
        }
        catch (Exception e){
            System.err.println(e);
        }

        //  2s complement conversion
        if(intP1>0x8000){  // 47161 >32768
            intP1 = intP1-65536;
        }

        if(intP2>0x8000){
            intP2 = intP2-65536;
        }
        //---------------------------------

        p1[0] = (short) intP1;
        p2[0] = (short) intP2;
    }

    private String encryptActivationKey(String SerialNo){
        String ActivationKey = null;
        try{
            ActivationKey = encrypter.encrypt(SerialNo);
            encrypter = null;
        }catch (Exception ex){System.out.println(ex);}
        return ActivationKey;
    }

    private String decryptActivationKey(String ActivationKey){
        String SerialNo = null;
        try{
            SerialNo = encrypter.decrypt(ActivationKey);
            encrypter = null;
        }catch (Exception ex){ System.out.println(ex);}
        return SerialNo;

    }

    private void DecryptAdvPwd(String AdvancePwd_encrypted){
        String AdvancePwd_decrypted=null;
        int P3, P4;
        int Offset1, Offset2;

        initStringEncrypter();
        try{
            AdvancePwd_decrypted = encrypter.decrypt(AdvancePwd_encrypted);
        }catch (Exception ex){ System.out.println(ex);}

        String strP1 = AdvancePwd_decrypted.substring(0,5);
        String strP2 = AdvancePwd_decrypted.substring(5,10);
        Offset1 = Integer.valueOf(strP1, 16).intValue();
        Offset2 = Integer.valueOf(strP2, 16).intValue();
//        //    2s complement conversion
        if (Offset1 >65536){ // if offset1 is negative value, convert to negative integer
            Offset1 = Offset1 - (983040 + 32767);
        }

        if (Offset2 >65536){ // if offset1 is negative value, convert to negative integer
            Offset2 = Offset2 - (983040 + 32767);
        }

        p3[0] = (short)((int) p1[0] + Offset1);
        p4[0] = (short)((int) p2[0] + Offset2);
        encrypter = null;

    }

    //Write current working date to rockey4nd user module
    private void idWriter(){
        String confirmTxt;
        p3[0]=(short)0x8431;
        p4[0]=(short)0x8788;
        //  obtain a Seed: p1[0]+p2[0]+p3[0]+p4[0]);
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_FIND,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval==rockey4nd.ERR_SUCCESS)  //enveloping loop
        {
           
            retval=rockey4nd.Rockey4nd(rockey4nd.RY_OPEN,handle,lp1,lp2,p1,p2,p3,p4,buffer);
            if(retval!=rockey4nd.ERR_SUCCESS){
                System.out.println("idWriter Open Dongle fail"); 
                confirmTxt = BTrek.getRBString("errDonglefailed")+"\n"+BTrek.getRBString("errQuitOnline")+" \n";//ER 60";
                JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
                BTrek.gettcpclient().sendData("closeserver!");
                System.exit(1);}

            lp1[0] = Time2(); // write "User ID" or current time to the User ID Zone (UIZ)
            retval=rockey4nd.Rockey4nd(rockey4nd.RY_WRITE_USERID,handle,lp1,lp2,p1,p2,p3,p4,buffer);
            if(retval!=rockey4nd.ERR_SUCCESS){
                System.out.println("idWriter Write Failed");
                confirmTxt = BTrek.getRBString("errDongleTitle")+" \n"+BTrek.getRBString("errQuitOnline")+"\n";//ER 70"; 
                JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
                BTrek.gettcpclient().sendData("closeserver!");
                System.exit(1);}
        }else{
            System.out.println("idWriter find fail");
            confirmTxt = BTrek.getRBString("errPWandDongle")+"\n";//ER 51"; 
            System.out.println(confirmTxt);
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);
        }

        retval=rockey4nd.Rockey4nd(rockey4nd.RY_CLOSE,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){
            System.out.println("idWriter close error");
            confirmTxt = BTrek.getRBString("errClosedongle ")+"\n";//ER 13";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);}

        //reset
        p1[0]=0; p2[0]=0; p3[0]=0; p4[0]=0;
    }

    //get dongle ID for use in checkdate
    private String readIDF(){
        String confirmTxt;
        p3[0]=(short)0x8431;
        p4[0]=(short)0x8788;
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_FIND,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){System.out.println("readIDF find fail");}

        retval=rockey4nd.Rockey4nd(rockey4nd.RY_OPEN,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){System.out.println("readIDF open fail");}

        retval=rockey4nd.Rockey4nd(rockey4nd.RY_READ_USERID,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){
           // confirmTxt = "Read ID Failed! \nQuiting BTrek\nER 56"; 
            confirmTxt = BTrek.getRBString("errReadanddongle")+"\n"+BTrek.getRBString("errQuitOnline")+"\n";//ER 56";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            System.out.println("readIDF readID Failed");
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);
        }
        int ret = lp1[0]; // UserID Read
        String retstring = Integer.toString(ret);

        retval=rockey4nd.Rockey4nd(rockey4nd.RY_CLOSE,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){ 
            confirmTxt = BTrek.getRBString("errClosedongle")+"\n";//ER 12";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            System.out.println("readIDF close error");
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);
        }
        return retstring;
    }

     //get random number and write to dongle
    private void writeRandom(){
        String confirmTxt;
        String pe0, pe1, pe2, pe3;
        short t1, t2;
        byte pb1=0;
        byte pb2=0;
        byte pb3=0;
        t1=p1[0]; t2=p2[0];
        p3[0]=(short)0x8431;
        p4[0]=(short)0x8788;
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_FIND,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){
            System.out.println("readRandom Random number Read Error");
            confirmTxt = BTrek.getRBString("errRead")+" 1"+"\n"+BTrek.getRBString("errQuitOnline ")+"\n";//ER 287";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);
        }
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_OPEN,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){System.out.println("readRandom open error");}

        retval=rockey4nd.Rockey4nd(rockey4nd.RY_RANDOM,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){  
            confirmTxt = BTrek.getRBString("errRandom")+"\n"+BTrek.getRBString("errQuitOnline")+"\n";//ER 255";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);
        }

        try{
            int t = p1[0];      //new random number
            String pe = String.valueOf(t);  //convert
            pe1 = pe.substring(0,2);        //split n arrange
            pe2 = pe.substring(2,3);        //split n arrange
            pe3 = pe.substring(3);          //split n arrange
            pb1 = Byte.parseByte(pe2);      //convert to byte
            pb2 = Byte.parseByte(pe3);
            pb3 = Byte.parseByte(pe1);
        }
        catch (NumberFormatException nfm){System.out.println(nfm);
        }
        catch (StringIndexOutOfBoundsException SIOOBE){System.out.println(SIOOBE);
        }
        catch (NullPointerException NPE) {System.out.println(NPE); //pe3=0;pb2=0;
        }
        p1[0]=5;        //position
        p2[0]=4;        //length
        buffer[0]=pb1;  //input 1
        buffer[1]=pb2;  //input 2
        buffer[2]=pb3;  //input 3
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_WRITE,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){
            System.out.print("writeRandom rockey4nd Write Fail");  
            confirmTxt  = BTrek.getRBString("errDongleTitle")+"\n"+BTrek.getRBString("errQuitOnline")+"\n";//ER 75";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);}
        p1[0]=t1; p2[0]=t2;
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_CLOSE,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){
            System.out.println("writeRandom close error"); 
            confirmTxt = BTrek.getRBString("errClosedongle");//"Dongle Close Error\nER 14";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);}
    }

    //read random number from dongle
    private boolean readRandom(){
        String confirmTxt;
        short t1, t2;
        t1=p1[0]; t2=p2[0];
        
        p3[0]=(short)0x8431;
        p4[0]=(short)0x8788;
        
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_FIND,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){ 
            System.out.println("readRandom Random number Read Error"); 
            confirmTxt = BTrek.getRBString("errRead")+" 2"+"\n"+BTrek.getRBString("errQuitOnline")+"\n";//ER 287";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);
        }
        
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_OPEN,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){System.out.println("readRandom open error");}

        p1[0]=4;    //position
        p2[0]=4;    //length
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_READ,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){
        System.out.println("readRandom Random number Read Error");
        confirmTxt = BTrek.getRBString("errRead")+" 3"+"\n"+BTrek.getRBString("errQuitOnline")+"\n";//ER 287";
        JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
        BTrek.gettcpclient().sendData("closeserver!");
        System.exit(1);}
        p1[0]=t1; p2[0]=t2;
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_CLOSE,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){
            System.out.println("writeRandom close error"); 
            confirmTxt = BTrek.getRBString("errClosedongle");//"Dongle Close Error\nER 14";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);}
        return true;
    }

    //get current time, return as hex string
    private int Time2(){
        SimpleDateFormat simpleFormatter = new SimpleDateFormat("yyyyMMdd");
        // Get current date
        Date today = new Date();

        // Format the current date
        String formattedDate = simpleFormatter.format (today);
        //System.out.println("Today is (yyyy-MM-dd):" + formattedDate);

        int date2 = Integer.parseInt(formattedDate);
        String hexstr = Integer.toHexString(date2);
        return date2;
    }

    private void datechecker(int today){
        try {
            String datestring = Integer.toString(today);
            SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
            Date today_date = formatter.parse(datestring);
            String confirmTxt;
            boolean isexpire = false;
            
            String yr = datestring.substring(0,4);
            String mm = datestring.substring(4,6);
            String dd = datestring.substring(6);
            
            int yrnow = Integer.parseInt(yr); //int yrint2 = yrint;
            int mmnow = Integer.parseInt(mm); //int mmint2 = mmint;
            int ddnow = Integer.parseInt(dd); //int ddint2 = ddint;
            
            String retstring = readIDF();
            DebugLog("Dongle starting Date: "+ retstring);
            System.out.println("\n Dongle starting Date: "+retstring);
            
            String yr2 = retstring.substring(0,4);
            String mm2 = retstring.substring(4,6);
            String dd2 = retstring.substring(6);
            DebugLog("yr2: "+ yr2);
            DebugLog("mm2: "+ mm2);
            DebugLog("dd2: " + dd2);
            
            int yrexpire = Integer.parseInt(yr2);
            int mmexpire = Integer.parseInt(mm2);
            int ddexpire = Integer.parseInt(dd2);
            
            DebugLog("int yr2: "+ yr2);
            DebugLog("int mm2: "+ mm2);
            DebugLog("int dd2: " + dd2);
            
            mmexpire += Integer.parseInt(BTrek.getExpireTMonth());//TrialMonth; // trial period granted in month
            DebugLog("BTrek.getExpireTMonth(): "+ BTrek.getExpireTMonth());
            ddexpire += Integer.parseInt(BTrek.getExpireTDay());//TrialDay;   // trial period granted in day
            DebugLog("BTrek.getExpireTDay(): "+ BTrek.getExpireTDay());
//        mmexpire += TrialMonth; // trial period granted in month
//        ddexpire += TrialDay;   // trial period granted in day
            
            if (ddexpire>30){
                ddexpire -=31;
                if(ddexpire==0) ddexpire=1;
                mmexpire++;
            }
            if (mmexpire>12){
                mmexpire -=12;
                if(mmexpire==0) mmexpire = 1;
                yrexpire ++;
            }
            
            if(yrnow<=yrexpire){
//            System.out.println("yr pass");    //if yrnow < deadline = pass
                if(mmnow<=mmexpire){
//                System.out.println("mm pass");    //if still in
                    if(ddnow<=ddexpire){
//                    System.out.println("dd pass");    //if still in
                        //System.out.println("Date check passed. Continue..."); //pass action
                    }else {
                        if(mmexpire==mmnow){
                            isexpire = true;
//                    System.out.println("dd pass");
                        }//else {System.out.println("Date check passed. Continue...");}
                    }
                } else {
                    if(yrexpire==yrnow){
                        isexpire = true;
                    }
                    //else{
                    //    System.out.println("Date check passed. Continue...");
                    //}
                   }
                String mmexpirstr = Integer.toString(mmexpire);
                DebugLog("mmexpirstr: "+mmexpirstr);
                if(mmexpirstr.length()<2)//
                    mmexpirstr = "0"+Integer.toString(mmexpire);
                Date expire_date = formatter.parse(Integer.toString(yrexpire)+mmexpirstr+Integer.toString(ddexpire));
                DebugLog("expire_date: "+expire_date);
                long diff = Math.abs(expire_date.getTime() - today_date.getTime());
                long day_left =  diff / (24 * 60 * 60 * 1000);
                BTrek.setscrday(day_left);
                BTrek.runwithdongleflag=3;
                
            }else {
                isexpire = true;}
            
            if (isexpire){
                confirmTxt =// "          "+BTrek.getRBString("errDemo")+"          \n"
                        BTrek.getRBString("plsContact")+" "+BTrek.getRBString("CompanyName")+"\n"
                        +BTrek.getRBString("AddrLn3")+" \n"+  BTrek.getRBString("Email")+"\n";
                JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
                DebugLog("expire popup !: "+ isexpire);
                System.out.println("Trial version expire");
                BTrek.gettcpclient().sendData("closeserver!");
                System.exit(1);
            }
        } // private void datechecker(int today)
        catch (ParseException ex) {
            Logger.getLogger(Rockey4ndSetup.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void Check_Module(boolean isdecrement){
        //write into module
        //decrease by 1 every ThreadSleep min
        //until trial period expired
        //if cannot decrease, error, quitdecrement
        //write in module from external
        //put with random check
        short t1;
        String confirmTxt;
        p3[0]=(short)0x8431;
        p4[0]=(short)0x8788;
        retval=rockey4nd.Rockey4nd(rockey4nd.RY_FIND,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        logfile("Check_Module retval Find "+retval);
                logfile("Check_Module handle "+handle);
                logfile("Check_Module retval lp1 "+lp1);
                logfile("Check_Module retval lp2 "+lp2);
                logfile("Check_Module retval p1 "+p1);
                logfile("Check_Module retval p2 "+p2);
                logfile("Check_Module retval p3 "+p3);
                logfile("Check_Module retval p4 "+p4);
                logfile("Check_Module retval buffer "+buffer);
                DebugLog("Check_Module retval Find "+retval); //Yuha 27 02 2026
        if(retval!=rockey4nd.ERR_SUCCESS){
            System.out.println("Find Error");
            DebugLog("Find Error"); //Yuha 27 02 2026
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(0);
        }

        retval=rockey4nd.Rockey4nd(rockey4nd.RY_OPEN,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){
            System.out.println("Open Error");
            DebugLog("Open Error"); //Yuha 27 02 2026
             BTrek.gettcpclient().sendData("closeserver!");
            System.exit(0);
        }

        t1=p1[0]; p1[0] = 3;
        if (isdecrement){
            retval=rockey4nd.Rockey4nd(rockey4nd.RY_DECREASE,handle,lp1,lp2,p1,p2,p3,p4,buffer);
            if(retval!=rockey4nd.ERR_SUCCESS)
            {   System.out.println("Decrease Error");
                DebugLog("Decrease Error please contact pop up"); //Yuha 27 02 2026
                confirmTxt =// "          "+BTrek.getRBString("errDemo")+"          \n"
                         BTrek.getRBString("plsContact")+" "+BTrek.getRBString("CompanyName")+"\n" 
                         +BTrek.getRBString("AddrLn3")+" \n"+  BTrek.getRBString("Email")+"\n";
                JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
                BTrek.gettcpclient().sendData("closeserver!");
                System.exit(1);
            }
        }else{
            short t2, t3;
            t2=p2[0]; t3=p3[0];
            retval=rockey4nd.Rockey4nd(rockey4nd.RY_CHECK_MODULE,handle,lp1,lp2,p1,p2,p3,p4,buffer);
            if(p2[0]==0) // p2 populated in the value from Zero Vaule (1=module value is not zero)
            {   System.out.println("Check_Module(): Module contain zero value");
            DebugLog("Module contain zero value please contact pop  up"); //Yuha 27 02 2026
                confirmTxt =// "          "+BTrek.getRBString("errDemo")+"          \n"
                         BTrek.getRBString("plsContact")+" "+BTrek.getRBString("CompanyName")+"\n" 
                         +BTrek.getRBString("AddrLn3")+" \n"+  BTrek.getRBString("Email")+"\n";
                JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
                BTrek.gettcpclient().sendData("closeserver!");
                System.exit(1);
            }
            p2[0]=t2; p3[0]=t3;
        }
        p1[0]=t1;

        retval=rockey4nd.Rockey4nd(rockey4nd.RY_CLOSE,handle,lp1,lp2,p1,p2,p3,p4,buffer);
        if(retval!=rockey4nd.ERR_SUCCESS){ 
            confirmTxt = BTrek.getRBString("errClosedongle");//+"Dongle Close Error\nER 11";
            JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("Message"),JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Check Module Close Error");
            DebugLog("Close error"); //Yuha 27 02 2026
            BTrek.gettcpclient().sendData("closeserver!");
            System.exit(1);
        }
    } // private void Check_Module()

    private class ChkThreadI implements Runnable {
        private Thread pwdThread = null;
        public void start() {
            if (pwdThread == null) {
                pwdThread = new Thread(this, "ChkPwd"); //make a new thread
                pwdThread.start();
            }
        }
        public void run() {
            int counter = 1;
            Thread myThread = Thread.currentThread();
            while (pwdThread == myThread) {     //while current thread running
                try {
                    Thread.sleep(SleepTime);    //time of checking = 1000 msec = 1 sec
                } catch (InterruptedException e){
                    System.out.println(e);
                }
                Check_Module(true);
                //System.out.println("Decrement module - " + counter);
                counter++;
            } // while (pwdThread == myThread)
            stop();
        } // public void run()
        // overrides Applet's stop method, not Thread's
        public void stop() {
            pwdThread = null;
        }
    } // private class ChkThreadI implements Runnable

    private class ChkThreadII implements Runnable {
        private Thread pwdThread2 = null;
        public void start() {
            if (pwdThread2 == null) {
                pwdThread2 = new Thread(this, "ChkPwd");    //make a new thread
                pwdThread2.start();
            }
        }
        public void run() {
            //Thread myThread2 = Thread.currentThread();
            int counter = 1;
            Thread myThread2 = Thread.currentThread();
            while (pwdThread2 == myThread2) {       //while current thread running
                try {
                    Thread.sleep(SleepTime);    //time of checking = 1000 msec = 1 sec
                } catch (InterruptedException e){
                    System.out.println(e);
                    DebugLog("e run 1 "+ e); //Yuha 27 02 2026
                }
                //System.out.println("run readrandom #" + counter);
                counter++;
                readRandom();
            }
        }
        // overrides Applet's stop method, not Thread's
        public void stop() {
            pwdThread2 = null;
        }
    }
    public String logfile(String str)
    {
//        PrintWriter out = null;
//        try {
//            File path = new File("C:\\ROCKEY4nd");
//            File file = new File(path+"\\Logs_Rockey.txt") ;
//            if (!path.exists()) 
//        {
//            if (path.mkdirs()) 
//            {
//                //Create the directory if does not exists
//                
//            } 
//        }
//            //printwriter to write the log info
//            out = new PrintWriter(new BufferedWriter(new FileWriter(file, true)));
//            Date date2 = new Date() ;
//            //Get date to add the log timings
//            SimpleDateFormat dateFormat2 = new SimpleDateFormat("E, dd MMMM yyyy HH:mm:ss z") ;
//            out.println(dateFormat2.format(date2)+"  :"+str);
//        } 
//        catch (IOException ex) 
//        {
//           
//        } 
//        finally 
//        {
//            out.close();
            return("");
//        }
    }
} // public class Rockey4Setup()