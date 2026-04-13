/*********************************************************
 * Created by Singapore Machinery
 * Date: March 13,2014
 * Copywrite to Singapore Machinery Co., Pte Ltd
 * Modified for ZhenZhou
 * Import employee data 
 *********************************************************/
package com.smartmrt.main.database;

import com.jgoodies.forms.builder.PanelBuilder;
import com.jgoodies.forms.factories.ButtonBarFactory;
import com.jgoodies.forms.layout.CellConstraints;
import com.jgoodies.forms.layout.FormLayout;
import com.smartmrt.BTrek;
import com.smartmrt.main.security.MD5Password;
import com.smartmrt.main.setup.GlobalSetup;
import com.smartmrt.production.ProdAssign;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 *
 * @author smcpl10
 */
public class ExportImportempdata {
    static JFrame importFrame;
    public static JFrame passkeyFrame;
    static JTextField browsetxt;
    static JLabel browseLB;
    static JButton okButton;
    public String importcode,exportcode;
    public static String frameName="";
    JPasswordField passwdkey;
    boolean rtn_value;
    static DesignCode designframe = new DesignCode();
    static ProdAssign prodAssign = new ProdAssign();
   //static ModDesignSeq editSeqFrame;
    
    private GregorianCalendar calVar1 = new GregorianCalendar();
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    SimpleDateFormat dateTimeFormat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    static String expQuery = "SELECT * FROM EMP ";
    static String importQuery="INSERT INTO EMP (EmpID, IC, FirstName, LastName, MiddleName, "+
            "LEDName, Address, Zip, Positions, Tel, Sex, Birthday, DateHired, EFirstName, ElastName, "+
            "EAddress, EZip, ETel, ERelation, Note, PictureFile, SkillLevel, RFID,Loginstatus,CONTRACTOR) VALUES "+
            "(?,?,?,?,?,"+
            "?,?,?,?,?,?,?,?,?,?,"+
            "?,?,?,?,?,?,?,?,?,?)";
    static String update_emptable="UPDATE EMP SET IC=?, FirstName=?, LastName=?, MiddleName=?, "+
            "LEDName=?, Address=?, Zip=?, Positions=?, Tel=?, Sex=?, Birthday=?, DateHired=?, EFirstName=?, ELastName=?, "+
            "EAddress=?, EZip=?, ETel=?, ERelation=?, Note=?, PictureFile=?, SkillLevel=?, RFID=? "+
            "WHERE EmpID=?";
    
    static String select_empid = "SELECT * FROM EMP WHERE EMPID= ? ";
  //  static String insLastBundleDB = "INSERT INTO LastBundle (EmpID, Completed, ProdLine) VALUES (?, 'Y', '0')";
    static String designCodeQry = "Select distinct designcode FROM  PRODUCTION where mono = ? ";
    //maincode
    static String maincode_export = " SELECT * FROM MAIN ";
    static String maincode_check = " SELECT * FROM MAIN WHERE MAINCODE=? ";
    static String maincode_import_insert = " INSERT INTO MAIN (MAINCODE,DESCRIPTION) VALUES (?,?) ";
    static String maincode_import_update = " UPDATE MAIN SET DESCRIPTION=? WHERE MAINCODE=? ";
    

    //machinecode
    static String machinecode_export= " SELECT MACHINECODE,BRAND,MODEL,ATTACHMENT1,"
            + "ATTACHMENT2,QUANTITY FROM MACHINE ";
    static String machinecode_check = " SELECT * FROM MACHINE WHERE MACHINECODE=? ";
    static String machinecode_import_insert=" INSERT INTO MACHINE (MACHINECODE,BRAND,MODEL,ATTACHMENT1,ATTACHMENTFILE1,"
            + "ATTACHMENT2,ATTACHMENTFILE2,QUANTITY,NUMMACHINEUSED) VALUES (?,?,?,?,?,?,?,?,?) ";
    static String machinecode_import_update= " UPDATE MACHINE SET BRAND=?, MODEL=?, ATTACHMENT1=?, ATTACHMENT2=?, QUANTITY=? "
                     + "WHERE MACHINECODE=? ";
    //operationcode
    static String operationcode_export = " SELECT MAINCODE,SUBCODE,DESCRIPTION,PIECERATE,SAM,MACHINECODE FROM OPERATION ";
    static String operationcode_check = " SELECT * FROM OPERATION WHERE OPCODE=? ";
    static String operationcode_import_insert=" INSERT INTO OPERATION(OPCODE,MAINCODE,SUBCODE,DESCRIPTION,PIECERATE,SAM,MACHINECODE)" 
                            +"VALUES (?,?,?,?,?,?,?)";                   
    static String operationcode_import_update=" UPDATE OPERATION SET MAINCODE=?, SUBCODE=?, DESCRIPTION=?, "
            + "PIECERATE=?, SAM=?, MACHINECODE=? WHERE OPCODE=? ";
    //designcode
    static String designcode_export = " SELECT DESIGNCODE,DESIGNNAME,CUSTOMER,PICFILE, CONSTRUCTIONID, BLENDRATIOID, LOOMID, FINISHEDWIDTH, JACQUARDDSN FROM DESIGN ";
    static String designcode_check = " SELECT * FROM DESIGN WHERE DESIGNCODE=? ";
    static String designcode_import_insert = " INSERT INTO DESIGN (DESIGNCODE, DESIGNNAME,CUSTOMER,ATTACHEMENT,"
            + "EDITTIME,PICFILE,DESCFILE,CONSTRUCTIONID, BLENDRATIOID, LOOMID, FINISHEDWIDTH, JACQUARDDSN) VALUES (?,?,?,'',?,?,'N.A',?,?,?,?,?) ";
    static String designcode_import_update = " UPDATE DESIGN SET DESIGNNAME=?, CUSTOMER=?, EDITTIME=?, PICFILE=?, CONSTRUCTIONID=?, BLENDRATIOID=?, LOOMID=?, FINISHEDWIDTH=?, JACQUARDDSN=? WHERE DESIGNCODE=? ";
    //colorcode
    static String colorcode_export =" SELECT COLOR,COLORDESC,RGB,DESIGNID,PROCESSID FROM COLOR_DB ";
    static String colorcode_check = " SELECT * FROM COLOR_DB WHERE COLOR=? ";
    static String colorcode_import_insert = " INSERT INTO COLOR_DB (COLOR,COLORDESC,RGB) VALUES (?,?,?) ";
    static String colorcode_import_update = " UPDATE COLOR_DB SET COLORDESC=?, RGB=? WHERE COLOR=? ";
    //sizecode 
    static String sizecode_export = " SELECT * FROM SIZE_DB ";
    static String sizecode_check = " SELECT * FROM SIZE_DB WHERE SIZES=? ";
    static String sizecode_import_insert = " INSERT INTO SIZE_DB (SIZES,SIZEDESC) VALUES (?,?) ";
    static String sizecode_import_update = " UPDATE SIZE_DB SET SIZEDESC =? WHERE SIZES=? ";
   //SetDb
    static String setDB_export = " SELECT * FROM SETDB ";
    static String setDB_check = " SELECT * FROM SETDB WHERE SETID=? ";
    static String setDB_import_insert = " INSERT INTO SETDB (SETID, Description) VALUES (?,?) ";
    static String setDB_import_update = " UPDATE SETDB SET  Description=? WHERE SETID=? ";
    //SetSize
    static String setSize_export = " SELECT * FROM SETSIZEDB ";
    static String setSize_check = " SELECT * FROM  SETSIZEDB WHERE SETSIZE=? ";
    static String setSize_import_insert = " INSERT INTO  SETSIZEDB (SETSIZE, Description) VALUES (?,?) ";
    static String setSize_import_update = " UPDATE  SETSIZEDB SET  Description=? WHERE SETSIZE=? ";
    //Contractor
    static String Contractor_export = " SELECT * FROM ContractorDB ";
    //ConsturctionID
    static String Construction_export = " SELECT * FROM CONSTRUCTIONDB ";
    //BlendID
    static String Blend_export = " SELECT * FROM BLENDDB ";
    static String Dsn_export = " SELECT * FROM DSNnameDB ";
    static String finish_export = " SELECT * FROM FinishWidthDB ";
    static String jaquard_export = " SELECT * FROM JaquardDB ";
    static String loom_export = " SELECT * FROM LOOMDB ";
    static String process_export = " SELECT * FROM PROCESSDB ";
    //PASSWORD
    static String check_passkey=" SELECT * FROM USER_ACCOUNT WHERE GROUPID = 'Administrator' ";
    static String seldesignseq = "SELECT OPCODE FROM DESIGNSEQ WHERE DESIGNCODE= ? ORDER BY SEQNO ASC ";
    
    static PreparedStatement psExpQuery;
    static PreparedStatement psdesignCodeQry;
    static PreparedStatement psexpQuery_list;
    static PreparedStatement psimportQuery;
    static PreparedStatement psupdate_emptable;
    static PreparedStatement psselect_empid;
   // static PreparedStatement psInsertLastBundle;
    static PreparedStatement pscheck_passkey;
    static PreparedStatement psseldesignseq;
    
    //MAINCODE
    static PreparedStatement psmaincode_export,psmaincode_import_insert,psmaincode_import_update,psmaincode_check;
    //MACHINECODE
    static PreparedStatement psmachinecode_export,psmachinecode_check,psmachinecode_import_insert,psmachinecode_import_update;
    //OPERATIONCODE
    static PreparedStatement psoperationcode_export,psoperationcode_check,psoperationcode_import_insert,psoperationcode_import_update;
    //DESIGNCODE
    static PreparedStatement psdesigncode_export,psdesigncode_check,psdesigncode_import_insert,psdesigncode_import_update;
    //COLORCODE
    static PreparedStatement pscolorcode_export,pscolorcode_check,pscolorcode_import_insert,pscolorcode_import_update;
    //SIZECODE
    static PreparedStatement pssizecode_export,pssizecode_check,pssizecode_import_insert,pssizecode_import_update;
    //SetDB
    static PreparedStatement psSetDB_export,psSetDB_import_insert,psSetDB_import_update,psSetDB_check;
    
    //SetSize
    static PreparedStatement psSetSize_export,psSetSize_import_insert,psSetSize_import_update,psSetSize_check;
    static PreparedStatement psContractor_export,psConstruction_export,psBlend_export,psDsn_export,psfinish_export,psjaquard_export,psloom_export,psprocess_export;
    
    
    static Vector ExpColName,ExpColName_maincode,ExpColName_machinecode,ExpColName_operationcode,ExpColName_designcode,
                  ExpColName_sizecode, ExpColName_colorcode,ExpColName_SetDB,ExpColName_SetSize  ;
    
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
    static String timeFormat = "yyyy-MM-dd HH:mm:ss";
    static SimpleDateFormat DCompFormatter = new SimpleDateFormat();
    static String dateCompFormat = "MMMM d, yyyy";
    static String baseExportDirLoc = "C:/Program Files/SMCPL/BTrekData";
    static JButton browseButton;
    //prepare statement
    static private void preStat(){
        FileNameFormatter.applyPattern(fileFormat);
        DFormatter.applyPattern(dateFormat);
        DTFormatter.applyPattern(timeFormat);
        DCompFormatter.applyPattern(dateCompFormat);
        //compile the preparedstatement
        try{
            psExpQuery = BTrek.getMasterDB().getPreStat(expQuery);
            psdesignCodeQry = BTrek.getDB().getPreStat(designCodeQry);
            psmaincode_export=BTrek.getMasterDB().getPreStat(maincode_export);
            psmachinecode_export=BTrek.getMasterDB().getPreStat(machinecode_export);
            psoperationcode_export= BTrek.getMasterDB().getPreStat(operationcode_export);
            psdesigncode_export = BTrek.getMasterDB().getPreStat(designcode_export);
            pscolorcode_export=BTrek.getMasterDB().getPreStat(colorcode_export);
            pssizecode_export=BTrek.getMasterDB().getPreStat(sizecode_export);
            psseldesignseq = BTrek.getMasterDB().getPreStat(seldesignseq);
            psSetDB_export=BTrek.getMasterDB().getPreStat(setDB_export);
            psSetSize_export=BTrek.getMasterDB().getPreStat(setSize_export);
            psContractor_export=BTrek.getMasterDB().getPreStat(Contractor_export);
            psConstruction_export=BTrek.getMasterDB().getPreStat(Construction_export);
            psBlend_export=BTrek.getMasterDB().getPreStat(Blend_export);
            psDsn_export=BTrek.getMasterDB().getPreStat(Dsn_export);
            psfinish_export=BTrek.getMasterDB().getPreStat(finish_export);
            psjaquard_export =BTrek.getMasterDB().getPreStat(jaquard_export);
            psloom_export =BTrek.getMasterDB().getPreStat(loom_export);
            psprocess_export =BTrek.getMasterDB().getPreStat(process_export);
            Empdata_colname();
            Maincode_colname();
            Machinecode_colname();
            operationcode_colname();
            designcode_colname();
            colorsizecode_colname();
            SetDB_colname();
            SetSize_colname();
        } catch (Exception ex){
            System.out.println(ex);
        }
    }
    //employee data
    //*************************EMPLOYEE DATA*****************************//
    static public void Empdata_colname(){
            ExpColName = new Vector();
            ExpColName.add(BTrek.getRBString("ELEmpIDL"));
            ExpColName.add("IC");
            ExpColName.add(BTrek.getRBString("EDBFName"));
            ExpColName.add(BTrek.getRBString("EDBLName"));//6
            ExpColName.add(BTrek.getRBString("EDBMName"));		//12
            ExpColName.add(BTrek.getRBString("EDBLEDName"));		//13
            ExpColName.add(BTrek.getRBString("EDBAddr"));		
            ExpColName.add(BTrek.getRBString("EDBZip"));		//18
            ExpColName.add(BTrek.getRBString("EDBJobPos"));		
            ExpColName.add(BTrek.getRBString("EDBTel"));		
            ExpColName.add(BTrek.getRBString("EDBSex"));
            ExpColName.add(BTrek.getRBString("EDBBD"));
            ExpColName.add(BTrek.getRBString("EDBHDate"));
            ExpColName.add(BTrek.getRBString("EDBFName"));//12
            ExpColName.add(BTrek.getRBString("EDBLName"));		//13
            ExpColName.add(BTrek.getRBString("EDBAddr"));
            ExpColName.add(BTrek.getRBString("EDBZip"));
            ExpColName.add(BTrek.getRBString("EDBTel"));
            ExpColName.add(BTrek.getRBString("EDBRel"));
            ExpColName.add(BTrek.getRBString("EDBNote"));
            ExpColName.add(BTrek.getRBString("EDBPicFile"));
            ExpColName.add(BTrek.getRBString("EDBSkillLvl"));
            ExpColName.add(BTrek.getRBString("EDBCardID"));
            ExpColName.add(BTrek.getRBString("TContractorID"));
     }
     public void ExportByDate(){
        try{
            preStat();
            readGlobalExportPath();
            Vector exportDataVec = BTrek.getMasterDB().preQueryToVector(psExpQuery);
            if(baseExportDirLoc.endsWith("/") || baseExportDirLoc.endsWith("\\")){
                int newSize = baseExportDirLoc.length() - 1;
                baseExportDirLoc = baseExportDirLoc.substring(0,newSize);
            }
            String logFileName = baseExportDirLoc+"/"+BTrek.getRBString("SubMEmp")+".txt";
            File logFile = new File(logFileName);
            if(exportDataVec.size() == 0){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("SubMExportData")+" "+BTrek.getRBString("NoHanger"), BTrek.getRBString("Message"), 1);//SubMExportData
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
             BufferedWriter bw =  new BufferedWriter(fw);
            //first write the column header
            int lastIndex = ExpColName.size()-1;
            for(int i=0; i < ExpColName.size(); i++){
                if(i==lastIndex){
                    bw.write(ExpColName.elementAt(i).toString()+"");
                    bw.newLine();
                } else{
                    bw.write(ExpColName.elementAt(i).toString()+",");
                }
            }
            //add original data to exportData
            for(int i=0; i < exportDataVec.size(); i++){
                Vector curRow = (Vector)exportDataVec.elementAt(i);
                int lastFieldIndex = curRow.size()-1;
                
                for(int j=0; j < curRow.size(); j++)
                {
                    if(j==lastFieldIndex)
                    {
                        bw.write(curRow.elementAt(j).toString());
                        bw.newLine();
                    } 
                    else
                    {
                        //check if it is data field, if so, reformat according to default above
                         if(j==11 || j==12)
                         {
                            if(curRow.elementAt(j)!=null){
                               java.sql.Timestamp curDate = (java.sql.Timestamp)curRow.elementAt(j);
                               bw.write(DTFormatter.format(new java.util.Date(curDate.getTime()))+",");
                            }else{
                                bw.write(",");
                             }
                        }
                         else
                         {
                            bw.write(curRow.elementAt(j).toString()+",");
                        }
                    }
                }
            }
            bw.flush();
            bw.close();
            JOptionPane.showMessageDialog(null, BTrek.getRBString("ExportFile")+logFileName, BTrek.getRBString("Message"), 1);  
        } 
        catch (Exception ex)
        {
                System.out.println(ex);
        }
        }
     public void Process_importfile(){
         try{
             psimportQuery=BTrek.getMasterDB().getPreStat(importQuery);
             psupdate_emptable=BTrek.getMasterDB().getPreStat(update_emptable);
             psselect_empid=BTrek.getMasterDB().getPreStat(select_empid);
          //   psInsertLastBundle = BTrek.getDB().getPreStat(insLastBundleDB);
             File setupFile = new File(browsetxt.getText());
             String newLine = new String();
                if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader import_line = new BufferedReader(fr);
                    int count=0;
                    while((newLine=import_line.readLine())!=null){
                        //newLine = newLine.replace("\"", "");
                        String[] columns = newLine.split(",",-1);
                           if(count>0)
                           {
                               String EMPID = "";
                               psselect_empid.setString(1, columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                               ResultSet rs=psselect_empid.executeQuery();
                               
                               while(rs.next()){
                                   EMPID= rs.getString("EMPID");
                               }rs.close();
                               if(EMPID.equals("")){
                                      psimportQuery.setString(1,columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                                      psimportQuery.setString(2,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                      psimportQuery.setString(3,columns[2].toString());//.substring(1, columns[2].toString().length()-1));
                                      psimportQuery.setString(4,columns[3].toString());//.substring(1, columns[3].toString().length()-1));
                                      psimportQuery.setString(5,columns[4].toString());//.substring(1, columns[4].toString().length()-1));
                                      psimportQuery.setString(6,columns[5].toString());//.substring(1, columns[5].toString().length()-1));
                                      psimportQuery.setString(7,columns[6].toString());//.substring(1, columns[6].toString().length()-1));
                                      psimportQuery.setString(8,columns[7].toString());//.substring(1, columns[7].toString().length()-1));
                                      psimportQuery.setString(9,columns[8].toString());//.substring(1, columns[8].toString().length()-1));
                                      psimportQuery.setString(10,columns[9].toString());//.substring(1, columns[9].toString().length()-1));
                                      psimportQuery.setString(11,columns[10].toString());//.substring(1, columns[10].toString().length()-1));
                                      java.sql.Date birthdayValue = null;
                                      java.sql.Date hiredDateValue = null;
                                      java.util.Date util_sqlbth = null;
                                      java.util.Date util_sqlhired=null;
                                      SimpleDateFormat dateformat= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                      
                                     if(!(columns[11].toString()).equals(""))
                                     {
                                          Calendar cal=Calendar.getInstance();
                                          String str_bth =columns[11].toString();//.substring(1, columns[11].toString().length()-1);
                                          util_sqlbth=dateformat.parse(str_bth);
                                          cal.setTime(util_sqlbth);
                                          
                                          String str_format=cal.get(Calendar.YEAR)+"-"+(cal.get(Calendar.MONTH)+1)+"-"+cal.get(Calendar.DAY_OF_MONTH)+" "+
                                                     cal.get(Calendar.HOUR)+":"+cal.get(Calendar.MINUTE)+":"+cal.get(Calendar.SECOND);
                                         
                                          psimportQuery.setString(12,str_format);
                                     }
                                     else
                                     {
                                         psimportQuery.setDate(12,birthdayValue);
                                     }
                                     if(!(columns[12].toString()).equals(""))
                                     {
                                        Calendar cal=Calendar.getInstance();
                                        String str_hth =columns[12].toString();//.substring(1, columns[12].toString().length()-1);
                                        util_sqlhired=dateformat.parse(str_hth);
                                        cal.setTime(util_sqlhired);
                                        String str_format=cal.get(Calendar.YEAR)+"-"+(cal.get(Calendar.MONTH)+1)+"-"+cal.get(Calendar.DAY_OF_MONTH)+" "+
                                                 cal.get(Calendar.HOUR)+":"+cal.get(Calendar.MINUTE)+":"+cal.get(Calendar.SECOND);
                                        psimportQuery.setString(13,str_format);
                                      }
                                      else
                                        psimportQuery.setDate(13,hiredDateValue);
                                     
                                      psimportQuery.setString(14,columns[13].toString());//.substring(1, columns[13].toString().length()-1));
                                      psimportQuery.setString(15,columns[14].toString());//.substring(1, columns[14].toString().length()-1));
                                      psimportQuery.setString(16,columns[15].toString());//.substring(1, columns[15].toString().length()-1));
                                      psimportQuery.setString(17,columns[16].toString());//.substring(1, columns[16].toString().length()-1));
                                      psimportQuery.setString(18,columns[17].toString());//.substring(1, columns[17].toString().length()-1));
                                      psimportQuery.setString(19,columns[18].toString());//.substring(1, columns[18].toString().length()-1));
                                      psimportQuery.setString(20,columns[19].toString());//.substring(1, columns[19].toString().length()-1));
                                      psimportQuery.setString(21,columns[20].toString());//.substring(1, columns[20].toString().length()-1));
                                      psimportQuery.setString(22,columns[21].toString());//.substring(1, columns[21].toString().length()-1));
                                      psimportQuery.setString(23,columns[22].toString());//.substring(1, columns[22].toString().length()-1));
                                      psimportQuery.setString(24,"N");
                                      psimportQuery.setString(25,columns[24].toString());
                                      BTrek.getMasterDB().preQueryToUpdateDB(psimportQuery);//add new data
//                                      psInsertLastBundle.setString(1,columns[0].toString());//.substring(1,columns[0].toString().length()-1));
//                                      BTrek.getDB().preQueryToUpdateDB(psInsertLastBundle);
                               }
                               else
                               {
                                      psupdate_emptable.setString(1,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                      psupdate_emptable.setString(2,columns[2].toString());//.substring(1, columns[2].toString().length()-1));
                                      psupdate_emptable.setString(3,columns[3].toString());//.substring(1, columns[3].toString().length()-1));
                                      psupdate_emptable.setString(4,columns[4].toString());//.substring(1, columns[4].toString().length()-1));
                                      psupdate_emptable.setString(5,columns[5].toString());//.substring(1, columns[5].toString().length()-1));
                                      psupdate_emptable.setString(6,columns[6].toString());//.substring(1, columns[6].toString().length()-1));
                                      psupdate_emptable.setString(7,columns[7].toString());//.substring(1, columns[7].toString().length()-1));
                                      psupdate_emptable.setString(8,columns[8].toString());//.substring(1, columns[8].toString().length()-1));
                                      psupdate_emptable.setString(9,columns[9].toString());//.substring(1, columns[9].toString().length()-1));
                                      psupdate_emptable.setString(10,columns[10].toString());//.substring(1, columns[10].toString().length()-1));
                                      java.sql.Date birthdayValue = null;
                                      java.sql.Date hiredDateValue = null;
                                      java.util.Date util_sqlbth = null;
                                      java.util.Date util_sqlhired=null;
                                      SimpleDateFormat dateformat= new SimpleDateFormat("yyyy-MM-dd");
                                      
                                      if(!(columns[11].toString()).equals(""))
                                      {
                                          Calendar cal=Calendar.getInstance();
                                          String str_bth =columns[11].toString();//.substring(1, columns[11].toString().length()-1);
                                          util_sqlbth=dateformat.parse(str_bth);
                                          cal.setTime(util_sqlbth);
                                          String str_format=cal.get(Calendar.YEAR)+"-"+(cal.get(Calendar.MONTH)+1)+"-"+cal.get(Calendar.DAY_OF_MONTH)+" "+
                                                     cal.get(Calendar.HOUR)+":"+cal.get(Calendar.MINUTE)+":"+cal.get(Calendar.SECOND);
                                          psupdate_emptable.setString(11,str_format);
                                      }
                                      else
                                      {
                                         psupdate_emptable.setDate(11,birthdayValue);
                                      }
                                      if(!(columns[12].toString()).equals("")){
                                            Calendar cal=Calendar.getInstance();
                                            String str_hth =columns[12].toString();//.substring(1, columns[12].toString().length()-1);
                                            util_sqlhired=dateformat.parse(str_hth);
                                            cal.setTime(util_sqlhired);
                                            String str_format=cal.get(Calendar.YEAR)+"-"+(cal.get(Calendar.MONTH)+1)+"-"+cal.get(Calendar.DAY_OF_MONTH)+" "+
                                                     cal.get(Calendar.HOUR)+":"+cal.get(Calendar.MINUTE)+":"+cal.get(Calendar.SECOND);
                                          psupdate_emptable.setString(12,str_format);
                                      }else
                                        psupdate_emptable.setDate(12,hiredDateValue);
                                      psupdate_emptable.setString(13,columns[13].toString());//.substring(1, columns[13].toString().length()-1));
                                      psupdate_emptable.setString(14,columns[14].toString());//.substring(1, columns[14].toString().length()-1));
                                      psupdate_emptable.setString(15,columns[15].toString());//.substring(1, columns[15].toString().length()-1));
                                      psupdate_emptable.setString(16,columns[16].toString());//.substring(1, columns[16].toString().length()-1));
                                      psupdate_emptable.setString(17,columns[17].toString());//.substring(1, columns[17].toString().length()-1));
                                      psupdate_emptable.setString(18,columns[18].toString());//.substring(1, columns[18].toString().length()-1));
                                      psupdate_emptable.setString(19,columns[19].toString());//.substring(1, columns[19].toString().length()-1));
                                      psupdate_emptable.setString(20,columns[20].toString());//.substring(1, columns[20].toString().length()-1));
                                      psupdate_emptable.setString(21,columns[21].toString());//.substring(1, columns[21].toString().length()-1));
                                      psupdate_emptable.setString(22,columns[22].toString());//.substring(1, columns[22].toString().length()-1));
                                      psupdate_emptable.setString(23,EMPID);
                                      BTrek.getMasterDB().preQueryToUpdateDB(psupdate_emptable);//add new data
                               }
                            }
                        //end count
                        count++;
                    }
                    BTrek.getEmployeeCode().displayEmp();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
     
     //*************************MAINCODE DATA*****************************//
      static public void Maincode_colname(){
        ExpColName_maincode=new Vector();
        ExpColName_maincode.add(BTrek.getRBString("SubMMainCode"));
        ExpColName_maincode.add(BTrek.getRBString("UAColGrpDesc"));
      }

       static public void SetDB_colname(){
        ExpColName_SetDB=new Vector();
        ExpColName_SetDB.add(BTrek.getRBString("SDBCodeShort"));
        ExpColName_SetDB.add(BTrek.getRBString("SDBDesc"));
      }
      static public void SetSize_colname(){
        ExpColName_SetSize=new Vector();
        ExpColName_SetSize.add(BTrek.getRBString("SsizeDBCodeShort"));
        ExpColName_SetSize.add(BTrek.getRBString("SsizeDBDesc"));
      }
      
  public StringBuilder HextoString(String input){
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < input.length(); i+=4) {
        if(i>3){
            String str = input.substring(i, i+4);
            output.append((char)Integer.parseInt(str, 16));
        }
    }
        return output;
  }
   public String stringtoHex(String str) { 
       String converting="";
        try {
            byte[] infoBin = null;
              infoBin = str.getBytes("UTF-16");
              for (byte b : infoBin) {
                   String hex = Integer.toHexString(b & 0xFF);
                    if (hex.length() == 1)
                            hex = '0' + hex;
                   converting += hex.toUpperCase();
              }
        } catch (UnsupportedEncodingException ex) {
            Logger.getLogger(ExportImportempdata.class.getName()).log(Level.SEVERE, null, ex);
        }
        return converting;
   }
      public void Export_maincode(String txtname){
        try{
            preStat();
            readGlobalExportPath();
            Vector exportDataVec = null ; 
            Vector column_name = null;
            if(exportcode.equals("2")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psmaincode_export);
                   column_name=ExpColName_maincode;
            }
            else if(exportcode.equals("3")){
                    exportDataVec =  BTrek.getMasterDB().preQueryToVector(psmachinecode_export);
                    column_name=ExpColName_machinecode;
            }
            else if(exportcode.equals("4")){
                    exportDataVec =  BTrek.getMasterDB().preQueryToVector(psoperationcode_export);
                    column_name=ExpColName_operationcode;
            }
            else if(exportcode.equals("5")){
                    exportDataVec =  BTrek.getMasterDB().preQueryToVector(psdesigncode_export);
                    column_name=ExpColName_designcode;
            }
            else if(exportcode.equals("6")){
                    exportDataVec =  BTrek.getMasterDB().preQueryToVector(pscolorcode_export);
                    column_name=ExpColName_colorcode;
            }
            else if(exportcode.equals("7")){
                    exportDataVec =  BTrek.getMasterDB().preQueryToVector(pssizecode_export);
                    column_name=ExpColName_sizecode;
            }
            else if(exportcode.equals("8")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psSetDB_export);
                   column_name=ExpColName_SetDB;
            }
           else if(exportcode.equals("9")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psSetSize_export);
                   column_name=ExpColName_SetSize;
            }
            else if(exportcode.equals("10")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psContractor_export);
                   column_name =  new Vector();
                   column_name.add(BTrek.getRBString("TContractorID"));
                   column_name.add(BTrek.getRBString("SsizeDBDesc"));//psConstruction_export
                   //column_name=ExpColName_SetSize;
            }
            else if(exportcode.equals("12")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psConstruction_export);
                   column_name =  BTrek.getConstruction().setColName;
            }
            else if(exportcode.equals("11")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psBlend_export);
                   column_name =  BTrek.getBlendID().setColName;
            }
            else if(exportcode.equals("13")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psDsn_export);
                   column_name =  BTrek.getDSNname().setColName;
            }
            else if(exportcode.equals("14")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psfinish_export);
                   column_name =  BTrek.getFinishWidth().setColName;
            }
            else if(exportcode.equals("15")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psjaquard_export);
                   column_name =  BTrek.getJaquard().setColName;
            }
            else if(exportcode.equals("16")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psloom_export);
                   column_name =  BTrek.getLOOM().setColName;
            }
            else if(exportcode.equals("17")){
                   exportDataVec =  BTrek.getMasterDB().preQueryToVector(psprocess_export);
                   column_name =  BTrek.getProcessID().setColName;
            }
            if(baseExportDirLoc.endsWith("/") || baseExportDirLoc.endsWith("\\")){
                int newSize = baseExportDirLoc.length() - 1;
                baseExportDirLoc = baseExportDirLoc.substring(0,newSize);
            }
            String logFileName = baseExportDirLoc+"/"+txtname+".txt";
            File logFile = new File(logFileName);
            if(exportDataVec.size() == 0){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("SubMExportData")+" "+BTrek.getRBString("NoHanger"), BTrek.getRBString("Message"), 1);//SubMExportData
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
             BufferedWriter bw =  new BufferedWriter(fw);
            //first write the column header
            int lastIndex = column_name.size()-1;
            for(int i=0; i < column_name.size(); i++){
                if(i==lastIndex){
                     bw.write(column_name.elementAt(i).toString()+"");
                    bw.newLine();
                } else{
                     bw.write(column_name.elementAt(i).toString()+",");
                }
            }
            //add original data to exportData
            for(int i=0; i < exportDataVec.size(); i++)
            {
                Vector curRow = (Vector)exportDataVec.elementAt(i);
                int lastFieldIndex = curRow.size()-1;
                for(int j=0; j < curRow.size(); j++)
                {
                    if(j==lastFieldIndex){
                        bw.write(curRow.elementAt(j).toString()+"");
                        bw.newLine();
                    } else{
                        //check if it is data field, if so, reformat according to default above
                        bw.write(curRow.elementAt(j).toString()+",");
                    }
                }
            } 
               bw.flush();
               bw.close();
               JOptionPane.showMessageDialog(null, BTrek.getRBString("ExportFile")+logFileName, BTrek.getRBString("Message"), 1);  
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
      public String opendir(String path1,String path2,String path3,String path4,String path5){
             String path="";
             File dir=new File(path1+"/"+path2);
             if (!dir.exists())
             {
                dir.mkdir();
             }
             dir=new File(path1+"/"+path2+"/"+path3);
             if (!dir.exists())
             {
                 dir.mkdir(); 
             }
             dir=new File(path1+"/"+path2+"/"+path3+"/"+path4);
             if (!dir.exists())
             {
                dir.mkdir(); 
             }
             dir=new File(path1+"/"+path2+"/"+path3+"/"+path4+"/M-"+path5);
             if (!dir.exists())
             {
                 dir.mkdir(); 
             }
             path = path1+"\\"+path2+"\\"+path3+"\\"+path4+"\\M-"+path5;
             if(!dir.exists()){
                try{
                    if(!dir.createNewFile()){
                        System.out.println("Error creating new Log file!");
                    }
                } catch (IOException ex){
                    System.out.println(ex);
                }
             }
             return path;
      }
      public String opendir_qc(String path1,String path2,String path3,String path4,String path5,String path6){
             String path="";
             File dir=new File(path1+"/"+path2);
             if (!dir.exists())
             {
                dir.mkdir();
             }
             dir=new File(path1+"/"+path2+"/"+path3);
             if (!dir.exists())
             {
                 dir.mkdir(); 
             }
             dir=new File(path1+"/"+path2+"/"+path3+"/"+path4);
             if (!dir.exists())
             {
                dir.mkdir(); 
             }
             dir=new File(path1+"/"+path2+"/"+path3+"/"+path4+"/"+path5);
             if (!dir.exists())
             {
                dir.mkdir(); 
             }
             dir=new File(path1+"/"+path2+"/"+path3+"/"+path4+"/"+path5+"/M-"+path6);
             if (!dir.exists())
             {
                 dir.mkdir(); 
             }
             path = path1+"\\"+path2+"\\"+path3+"\\"+path4+"\\"+path5+"\\M-"+path6;
             if(!dir.exists()){
                try{
                    if(!dir.createNewFile()){
                        System.out.println("Error creating new Log file!");
                    }
                } catch (IOException ex){
                    System.out.println(ex);
                }
             }
             return path;
      }
 public void Export_olddata(Vector exportVec, Vector colname,String path2,
               String path3,String path4, String path5,String path6){
        try{
            String path;
            String pathqc="QC";
             if((path3.equals("QCREPAIRREC"))||(path3.equals("QCREJECTMATREC"))||(path3.equals("QCREJECTWREC")))
                 path = opendir_qc("C:\\",path2,pathqc, path3, path4, path5);
             else
                 path = opendir("C:\\",path2, path3, path4, path5);
             String fName=path4+path5+path6+".dat";
             path = path+"\\"+fName;
             FileWriter fw     = new FileWriter(path);
             BufferedWriter bw =  new BufferedWriter(fw);
             if((path3.equals("QCREPAIRREC"))||(path3.equals("QCREJECTMATREC"))||(path3.equals("QCREJECTWREC")))
                 clearfile("C:\\",path2+"\\"+pathqc, path3, path4, path5,fName);
             else
                 clearfile("C:\\",path2, path3, path4, path5,fName);
             for(int a=0; a < colname.size(); a++){
                 if(a==colname.size()-1){
                    bw.write(stringtoHex(colname.elementAt(a).toString())+"");
                    bw.newLine();
                } else{
                    bw.write(stringtoHex(colname.elementAt(a).toString())+",");
                }
             }
            //first write the column header
            for(int i=0; i < exportVec.size(); i++){
                Vector curRow = (Vector)exportVec.elementAt(i);
                int lastIndex = curRow.size()-1;
                for(int j=0; j < curRow.size(); j++){
                    String value="";
                    if(curRow.elementAt(j)!=null)
                        value=curRow.elementAt(j).toString();
                    
//                    if(j==lastIndex){
//                        bw.write(stringtoHex(curRow.elementAt(j).toString())+"");
//                        bw.newLine();
//                    } else{
//                        bw.write(stringtoHex(curRow.elementAt(j).toString())+",");
//                    }
                    
                    if(j==lastIndex){
                        bw.write(stringtoHex(value)+"");
                        bw.newLine();
                    } else{
                        bw.write(stringtoHex(value)+",");
                    }
                }
            }
            //add original data to exportData
                bw.flush();
                bw.close();
             extrafile(path,path2,path3,path4,path5,path6,pathqc);
            } catch (Exception ex){
                System.out.println(ex);
            }
            
        }
       public void Export_ProductionReport(Vector exportVec, Vector colname,String path2,
               String path3){
        try{
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd 00:00:00.0");
            java.util.Date checkingdate = new java.util.Date();
            String cur_Date = formatter.format(checkingdate);
            String path;
            java.util.Date todaydate = new java.util.Date();
             String d =new java.sql.Date(todaydate.getTime()).toString();
             String y= d.substring(0, 4);   //get year eg.2013
             String mm= d.substring(5, 7);  //get month eg.04
             String dd= d.substring(8, 10); //get day eg.15
             path = opendir("C:\\",path2, path3, y, mm);
             String fName=y+mm+dd+".dat";
             path = path+"\\"+fName;
             FileWriter fw     = new FileWriter(path);
             BufferedWriter bw =  new BufferedWriter(fw);
             clearfile("C:\\",path2, path3, y, mm,fName);
             
             for(int a=0; a < colname.size(); a++){
                if(a==colname.size()-1){
                   bw.write(stringtoHex(colname.elementAt(a).toString())+"");
                   bw.newLine();
               } else{
                   bw.write(stringtoHex(colname.elementAt(a).toString())+",");
               }
             }
            //first write the column header
            for(int i=0; i < exportVec.size(); i++){
                Vector curRow = (Vector)exportVec.elementAt(i);
                int lastIndex = curRow.size()-1;
                for(int j=0; j < curRow.size(); j++){
                   if(cur_Date.equals(curRow.elementAt(1).toString())){
                        if(j==lastIndex){
                            bw.write(stringtoHex(curRow.elementAt(j).toString())+"");
                            bw.newLine();
                        } else{
                            bw.write(stringtoHex(curRow.elementAt(j).toString())+",");
                        }
                    }
                }
            }
            //add original data to exportData
             bw.flush();
             bw.close();
             extrafile(path,path2,path3,y,mm,dd,"");
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
     
     public void extrafile(String directory,String path2, String path3, String path4, String path5,String path6,String pathqc){
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             java.util.Date todaydate = new java.util.Date();
             String d =new java.sql.Date(todaydate.getTime()).toString();
             String y= d.substring(0, 4);   //get year eg.2013
             String mm= d.substring(5, 7);  //get month eg.04
             String dd= d.substring(8, 10); //get day eg.15
             String logFileName="";
             if((path3.equals("QCREPAIRREC"))||(path3.equals("QCREJECTMATREC"))||(path3.equals("QCREJECTWREC")))
                 logFileName = opendir_qc("D:\\",path2, pathqc, path3, path4, path5);
             else
                 logFileName = opendir("D:\\",path2, path3, path4, path5);
             String fName=path4+path5+path6+".txt";
             logFileName = logFileName+"\\"+fName;
             File logFile = new File(logFileName);
             if((path3.equals("QCREPAIRREC"))||(path3.equals("QCREJECTMATREC"))||(path3.equals("QCREJECTWREC")))
                 clearfile("D:\\",path2+"\\"+pathqc, path3, path4, path5,fName);
             else
                 clearfile("D:\\",path2, path3, y, mm,fName);
             if(setupFile.exists()){
                 FileWriter fw     = new FileWriter(logFile);
                 BufferedWriter bw =  new BufferedWriter(fw);
                FileReader fr     = new FileReader(setupFile);
                BufferedReader import_line = new BufferedReader(fr);
                while((newLine=import_line.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                //create new file if it doesn't exist
                if(!logFile.exists()){
                    try{
                        if(!logFile.createNewFile()){
                            System.out.println("Error creating new Log file!");}
                    } catch (IOException ex){
                        System.out.println(ex);}
                }
                //first write the column header
                int lastIndex = columns.length-1;
                for(int i=0; i < columns.length; i++){
                    if(i==lastIndex){
                       if(columns[i].toString().equals("") || columns[i].toString().isEmpty())
                          bw.write(" ");
                        else
                          bw.write(HextoString(columns[i].toString())+"");
                        bw.newLine();
                    } 
                    else
                    {
                        if(columns[i].toString().equals("") || columns[i].toString().isEmpty())
                          bw.write(" ,");
                        else
                          bw.write(HextoString(columns[i].toString())+",");
                    }
                 } 
                 bw.flush(); 
               }
             bw.close();
             import_line.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
     }
     
   public Vector UpdatePayrollPieceCount(String directory,String shift,String moNO,String designCode,String color,String size,String opCode,String empId,int Pieces) 
   {
       Vector getCSVData=new Vector();
       int shiftnumber=0;
       
       if(shift.equals("%"))
          shiftnumber=0;
       else
          shiftnumber=Integer.parseInt(shift);
       
       try
       {
         File setupFile = new File(directory);
         String newLine = new String();
         
         int file_count=0,firstrow=0;
         
         if(setupFile.exists())
         {
             FileReader fr     = new FileReader(setupFile);
             BufferedReader br = new BufferedReader(fr);
             int getShiftNo=0;
             while((newLine=br.readLine())!=null)
             {
                //newLine = newLine.replace("\"", "");
                String[] columns = newLine.split(",",-1);
                Vector csvDataRow = new Vector();

                String getMoNO = columns[27].trim();
                String getdesignCode = columns[24].trim();
                String getColor = columns[28].trim();
                String getSize = columns[29].trim();
                String getOpCode = columns[8].trim();
                String getempId = columns[2].trim();
               if(firstrow > 0)
                    getShiftNo = Integer.parseInt(columns[6].toString());
                firstrow++;
                int totalColumns=32; //payroll file have total 33 columns start from 0

               // if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){

                if(getMoNO.equals(moNO.trim()) && getdesignCode.equals(designCode.trim())
                   && getColor.equals(color.trim()) && getSize.equals(size.trim()) && 
                   getOpCode.equals(opCode.trim()) && getempId.equals(empId.trim()) &&
                   ((getShiftNo==(shiftnumber*100))||(getShiftNo==shiftnumber)||(shiftnumber==0))   
                  )
                {
                    for(int i=0;i<=totalColumns;i++)
                    {
                        if(i==13)//piececount column
                        {
                           int getPieceCount=Integer.parseInt(columns[13].trim());
                           int finalPieceCount=getPieceCount-Pieces;

                           csvDataRow.add(finalPieceCount);
                        }
                        else
                        {
                           csvDataRow.add(columns[i]);
                        }
                    }
                }
                else
                {
                     for(int i=0;i<=totalColumns;i++)
                       csvDataRow.add(columns[i]);
                }
                getCSVData.add(csvDataRow);
              }
         }
       }
       catch (Exception ex)
       {
          System.out.println(ex);
       }
     
        File payrollFile;
        payrollFile = new File(directory);   
        BufferedWriter pwPayroll;

        try
        {
             pwPayroll = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(payrollFile), "UTF8"));

             for(int p=0; p < getCSVData.size(); p++)
             {
                  Vector curRow = (Vector)getCSVData.elementAt(p);
                  int lastIndex = curRow.size()-1;

                  for(int i=0; i < curRow.size(); i++)
                  {
                     String curCol="";

                     if(curRow.elementAt(i)!=null && !curRow.elementAt(i).equals("NULL") && !curRow.elementAt(i).toString().isEmpty())
                       curCol=curRow.elementAt(i).toString();  

//                    if(i==lastIndex){
//                        pwPayroll.write("\""+ curCol+"\" ,\r\n");
//
//                    } else{
//                        pwPayroll.write("\""+curCol+"\" ,");
//                    }
                    
                     if(i==lastIndex)
                     {
                        pwPayroll.write(curCol+",\r\n");
                     } 
                     else
                     {
                        pwPayroll.write(curCol+",");
                     }
                 }
             } 
             pwPayroll.flush();
             pwPayroll.close();
        }
        
        catch(Exception ex)
        {
            ex.getMessage();
        }
        
        return getCSVData;
   }
   
   public Vector deleteFromEmpInsp(String directory,String moNO,String designCode,String color,String size,String bundleNo) 
   {
       Vector getCSVData=new Vector();
       
       try
       {
         File setupFile = new File(directory);
         String newLine = new String();
         
         int file_count=0,firstrow=0;
         
         if(setupFile.exists())
         {
             FileReader fr     = new FileReader(setupFile);
             BufferedReader br = new BufferedReader(fr);

             while((newLine=br.readLine())!=null)
             {
                //newLine = newLine.replace("\"", "");
                
                String[] columns = newLine.split(",",-1);
                Vector csvDataRow = new Vector();

                String getMoNO = columns[6].trim();
                String getdesignCode = columns[3].trim();
                String getColor = columns[4].trim();
                String getSize = columns[5].trim();
                String getBundleNo = columns[0].trim();
                
                int totalColumns=14; //EmpInspection file have total 14 columns start from 0

                if(!(getMoNO.equals(moNO.trim()) && getdesignCode.equals(designCode.trim())
                   && getColor.equals(color.trim()) && getSize.equals(size.trim()) && getBundleNo.equals(bundleNo.trim())))
                {
                      for(int i=0;i<columns.length;i++)
                      {
                        csvDataRow.add(columns[i].toString().trim());
                      }
                      
                      getCSVData.add(csvDataRow);
                    
                    
                    
//                    for(int i=0;i<=totalColumns;i++)
//                    {
////                        if(i==13)
////                        {
////                           //int getPieceCount=Integer.parseInt(columns[13].trim());
////                             int finalPieceCount=getPieceCount-Pieces;
////
////                          // csvDataRow.add(finalPieceCount);
////                        }
////                        else
////                        {
////                             csvDataRow.add(columns[i]);
////                        }
//                    }
                    
                }
//                else
//                {
//                     for(int i=0;i<=totalColumns;i++)
//                       csvDataRow.add(columns[i]);
//                }
              //  getCSVData.add(csvDataRow);
                
              }
         }
       }
       catch (Exception ex)
       {
          System.out.println(ex);
       }
     
        File empInspFile;
        empInspFile = new File(directory);   
        BufferedWriter pwEmpInsp;

        try
        {
             pwEmpInsp = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(empInspFile), "UTF8"));

             for(int p=0; p < getCSVData.size(); p++)
             {
                  Vector curRow = (Vector)getCSVData.elementAt(p);
                  int lastIndex = curRow.size()-1;

                  for(int i=0; i < curRow.size(); i++)
                  {
                    String curCol="";

                    if(curRow.elementAt(i)!=null && !curRow.elementAt(i).equals("NULL") && !curRow.elementAt(i).toString().isEmpty())
                       curCol=curRow.elementAt(i).toString();  

//                    if(i==lastIndex){
//                        pwEmpInsp.write("\""+ curCol+"\" ,\r\n");
//
//                    } else{
//                        pwEmpInsp.write("\""+curCol+"\" ,");
//                    }
                    
                     if(i==lastIndex){
                        pwEmpInsp.write("\""+ curCol+"\",");
                        pwEmpInsp.newLine();
                    } else{
                        pwEmpInsp.write("\""+curCol+"\",");
                    }
                 }
             } 
             pwEmpInsp.flush();
             pwEmpInsp.close();
        }
        catch(Exception ex)
        {
            ex.getMessage();
        }
       return getCSVData;
   }
     
   public void del_extrafile(String directory,String path2, String path3, String path4, String path5,String path6)
   {
       try
       {
             File setupFile = new File(directory);
             String newLine = new String();
             java.util.Date todaydate = new java.util.Date();
             String d =new java.sql.Date(todaydate.getTime()).toString();
             String y= d.substring(0, 4);   //get year eg.2013
             String mm= d.substring(5, 7);  //get month eg.04
             String dd= d.substring(8, 10); //get day eg.15
             String logFileName="";
             
             if((path3.equals("QCREPAIRREC"))||(path3.equals("QCREJECTMATREC"))||(path3.equals("QCREJECTWREC")))
                 logFileName = opendir_qc("D:\\",path2, "QC", path3, path4, path5);
             else
                 logFileName = opendir("D:\\",path2, path3, path4, path5);
             
             String fName=path4+path5+path6+".txt";
             
             logFileName = logFileName+"\\"+fName;
             File logFile = new File(logFileName);
             
             if(setupFile.exists())
             {
                FileWriter fw     = new FileWriter(logFile);
                BufferedWriter bw =  new BufferedWriter(fw);
                FileReader fr     = new FileReader(setupFile);
                BufferedReader import_line = new BufferedReader(fr);
                
                while((newLine = import_line.readLine())!=null)
                {
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    //create new file if it doesn't exist
                    if(!logFile.exists()){
                        try{
                            if(!logFile.createNewFile()){
                                System.out.println("Error creating new Log file!");}
                        } catch (IOException ex){
                            System.out.println(ex);}
                    }
                    //first write the column header
                    int lastIndex = columns.length-1;
                    for(int i=0; i < columns.length; i++)
                    {
                        if(i==lastIndex){
                            bw.write(HextoString(columns[i].toString())+"");
                            bw.newLine();
                        } else{
                            bw.write(HextoString(columns[i].toString())+",");
                        }
                    }  
                    bw.flush(); 
                   }
                   bw.close();
                   import_line.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
     }
     public void multiplefile(String directory,String path2, String path3, String path4, String path5,int count){
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             String pathqc="QC";
             java.util.Date todaydate = new java.util.Date();
             String d =new java.sql.Date(todaydate.getTime()).toString();
             String y= d.substring(0, 4);   //get year eg.2013
             String mm= d.substring(5, 7);  //get month eg.04
             String dd= d.substring(8, 10); //get day eg.15
             String logFileName="";
             
             if((path3.equals("QCREPAIRREC"))||(path3.equals("QCREJECTMATREC"))||(path3.equals("QCREJECTWREC")))
                logFileName = opendir_qc("D:\\",path2, pathqc, path3, path4, path5);
             else
                logFileName = opendir("D:\\",path2, path3, path4, path5);
             
             String fName="R_multiple.txt";
             logFileName = logFileName+"\\"+fName;
             File logFile = new File(logFileName);
            
             int file_count=0;
             if(setupFile.exists()){
                FileWriter fw     = new FileWriter(logFile,true);
                BufferedWriter bw =  new BufferedWriter(fw);
                FileReader fr     = new FileReader(setupFile);
                BufferedReader import_line = new BufferedReader(fr);
                while((newLine=import_line.readLine())!=null)
                {
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    //create new file if it doesn't exist
                    if(!logFile.exists())
                    {
                        try{
                            if(!logFile.createNewFile()){
                                System.out.println("Error creating new Log file!");}
                        } catch (IOException ex){
                            System.out.println(ex);}
                    }
                    if(count>1)
                    {
                      if(file_count!=0){
                        int lastIndex = columns.length-1;
                        for(int i=0; i < columns.length; i++){
                            if(i==lastIndex){
                                bw.write(columns[i].toString()+"");
                                bw.newLine();
                            } else{
                                bw.write(columns[i].toString()+",");
                            }
                         } 
                      }
                      file_count++;
                    }
                    else
                    {
                    //first write the column header
                    int lastIndex = columns.length-1;
                    for(int i=0; i < columns.length; i++)
                    {
                        if(i==lastIndex)
                        {
                            bw.write(columns[i].toString()+"");
                            bw.newLine();
                        } 
                        else
                        {
                            bw.write(columns[i].toString()+",");
                        }
                     }  
                    }
                    bw.flush(); 
               }
             bw.close();
             import_line.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
     }
    
     public void clearfile(String directory,String path2, String path3, String path4, String path5,String fName){
         try{
             String logFileName = opendir(directory,path2, path3, path4, path5);//opendir("D:\\",path2, path3, path4, path5);
             logFileName = logFileName+"\\"+fName;
             File logFile = new File(logFileName);
            logFile.delete();
       } catch (Exception ex){
            System.out.println(ex);
       }
     }
     
      public int checkfileRow(String directory){
          int firstrow=0;
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                while((newLine=br.readLine())!=null){
                    firstrow++;
                }
             br.close();
          }
          if(firstrow<2){
              setupFile.delete();
          }
         
       } catch (Exception ex){
            System.out.println(ex);
       }
       return firstrow;
     }
     
      public Vector readfile(String directory,int Vectorarraynumber,String shift,java.util.Date StartDate, java.util.Date EndDate){
          Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int shiftnumber=0;
            if(shift.equals("%"))
                shiftnumber=0;
            else
                shiftnumber=Integer.parseInt(shift);
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                 String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    ////newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    Vector multiplfile = new Vector();
                    int get_shiftnumber = Integer.parseInt(columns[5].toString());
                     if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))&& Integer.parseInt(columns[12])>0){
                                    if(file_count==0){
                                        if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                            multiplfile.add(columns[Vectorarraynumber].toString());
                                            multiplfile.add(columns[24].toString());
                                            multiplfile.add(columns[27].toString());
                                            multiplfile.add(columns[28].toString());
                                            multiplfile.add(columns[29].toString());
                                            big_Vector.add(multiplfile);
                                             file_count++;
                                        }
                                    }else{
                                        boolean flag= false,second_flag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString();
                                            if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                if(comparestr.equals(columns[Vectorarraynumber].toString())){
                                                    flag = true;
                                                }
                                                second_flag=true;
                                            }
                                        }
                                        if((!flag)&&(second_flag)){
                                            multiplfile.add(columns[Vectorarraynumber].toString());
                                            multiplfile.add(columns[24].toString());
                                            multiplfile.add(columns[27].toString());
                                            multiplfile.add(columns[28].toString());
                                            multiplfile.add(columns[29].toString());
                                             big_Vector.add(multiplfile);
                                        }
                                    }
                                    store_date = orginaldate;
                               }
                        }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
      
   //GetProdQuantity
   public Vector GetProdQuantityByEmpId(String directory,String prLine,String fromDt,String toDt,java.util.Date startDate, java.util.Date endDate,String opCode,String mono,String color,String size,String designCode,String empId) 
   {
       Vector getCSVData=new Vector();
       
       String prodLine=prLine;
       
       int prodQty,totProdQty;
       prodQty=totProdQty=0;
       
       try
       {
         File setupFile = new File(directory);
         String newLine = new String();
         
         int file_count=0,firstrow=0;
         
         if(setupFile.exists())
         {
             FileReader fr     = new FileReader(setupFile);
             BufferedReader br = new BufferedReader(fr);

             GregorianCalendar calVar2 = new GregorianCalendar();
             String store_date="",orginaldate="";
             
             while((newLine=br.readLine())!=null)
             {
               // //newLine = newLine.replace("\"", "");
                String[] columns = newLine.split(",",-1);
                Vector csvDataRow = new Vector();
                
                if(firstrow>0)
                {
                        int get_LineNo = Integer.parseInt(columns[12].trim());
                        java.util.Date fromDate,toDate;
                        
                        fromDate = dateTimeFormat.parse(fromDt);
                        toDate  = dateTimeFormat.parse(toDt);
                        
                        String getOpcode,getMoNo,getDesign,getColor,getSize,getEmpId;
                        
                        getOpcode = columns[7].toString().trim();
                        getMoNo = columns[6].toString().trim();
                        getDesign = columns[3].toString().trim();
                        getColor = columns[4].toString().trim();
                        getSize = columns[5].toString().trim();
                        getEmpId= columns[1].toString().trim();
                        
                        java.util.Date getBundleLogin = dateTimeFormat.parse(columns[9].toString().trim());
                        java.util.Date getCurWkDt = simpleDateFormat.parse(columns[8].toString().trim());
                        
                        calVar1.setTime(getBundleLogin);
                        calVar2.setTime(getCurWkDt);

                        if(get_LineNo==Integer.parseInt(prodLine.trim()))
                        {
                             if(((calVar1.getTime().after(fromDate)) || (calVar1.getTime().equals(fromDate)))&&((calVar1.getTime().before(toDate))))
                             { 
                                  if(((calVar2.getTime().after(startDate)) || (calVar2.getTime().equals(startDate)))&&((calVar2.getTime().before(endDate)) || (calVar2.getTime().equals(endDate))))
                                  {
                                      if(getEmpId.equals(empId))
                                      {
                                          if(!(mono.trim().equals("%") && color.trim().equals("%") && size.trim().equals("%")))
                                          {
                                              if(getOpcode.equals(opCode) && getMoNo.equals(mono) && getDesign.equals(designCode) && getColor.equals(color) && getSize.equals(size))
                                              {
                                                  totProdQty += Integer.parseInt(columns[10]);
                                              }
                                          }
                                          else
                                          {
                                              if(getOpcode.equals(opCode) && getDesign.equals(designCode))
                                              {
                                                  totProdQty += Integer.parseInt(columns[10]);
                                              }
                                          }
                                      }
                                  }
                             }
                        }
                }
                firstrow++;
              }
             getCSVData.add(totProdQty);
         }
       }
       catch (Exception ex){
          System.out.println(ex);
       }
       return getCSVData;
   }        
      
      //GetProdQuantity
   public Vector GetProdQuantity(String directory,String prLine,String fromDt, String toDt,java.util.Date startDate, java.util.Date endDate,String opCode,String mono,String color,String size,String designCode) 
   {
       Vector getCSVData = new Vector();
       
       String prodLine=prLine;
       
       int prodQty,totProdQty;
       
       prodQty=totProdQty=0;
       
       try
       {
         File setupFile = new File(directory);
         String newLine = new String();
         
         int file_count=0,firstrow=0;
         
         if(setupFile.exists())
         {
             FileReader fr     = new FileReader(setupFile);
             BufferedReader br = new BufferedReader(fr);

             GregorianCalendar calVar2 = new GregorianCalendar();
             String store_date="",orginaldate="";
             
             while((newLine=br.readLine())!=null)
             {
//                //newLine = newLine.replace("\"", "");
                String[] columns = newLine.split(",",-1);
                Vector csvDataRow = new Vector();
                
                if(firstrow>0)
                {
                    int get_LineNo = Integer.parseInt(columns[12].trim());
                    java.util.Date fromDate,toDate;

                    fromDate = dateTimeFormat.parse(fromDt);
                    toDate  = dateTimeFormat.parse(toDt);

                    String getOpcode,getMoNo,getDesign,getColor,getSize;

                    getOpcode = columns[7].toString().trim();
                    getMoNo = columns[6].toString().trim();
                    getDesign = columns[3].toString().trim();
                    getColor = columns[4].toString().trim();
                    getSize = columns[5].toString().trim();

                    java.util.Date getBundleLogin = dateTimeFormat.parse(columns[9].toString().trim());
                    java.util.Date getCurWkDt = simpleDateFormat.parse(columns[8].toString().trim());

                    calVar1.setTime(getBundleLogin);
                    calVar2.setTime(getCurWkDt);

                    if(get_LineNo==Integer.parseInt(prodLine.trim()))
                    {
                         if(((calVar1.getTime().after(fromDate)) || (calVar1.getTime().equals(fromDate)))&&((calVar1.getTime().before(toDate))))
                         { 
                              if(((calVar2.getTime().after(startDate)) || (calVar2.getTime().equals(startDate)))&&((calVar2.getTime().before(endDate)) || (calVar2.getTime().equals(endDate))))
                              {
                                  if(!(mono.trim().equals("%") && color.trim().equals("%") && size.trim().equals("%")))
                                  {
                                      if(getOpcode.equals(opCode) && getMoNo.equals(mono) && getDesign.equals(designCode) && getColor.equals(color) && getSize.equals(size))
                                      {
                                          totProdQty += Integer.parseInt(columns[10]);
                                      }
                                  }
                                  else
                                  {
                                      if(getOpcode.equals(opCode) && getDesign.equals(designCode))
                                      {
                                          totProdQty += Integer.parseInt(columns[10]);
                                      }
                                  }
                              }
                         }
                    }
                }
                firstrow++;
              }
             getCSVData.add(totProdQty);
         }
       }
       catch (Exception ex){
          System.out.println(ex);
       }
       return getCSVData;
   }    
      
      
//   public Vector GetProdppQuantity(String directory,String prLine,String fromDt, String toDt,java.util.Date startDate, java.util.Date endDate,String opCode,String mono,String color,String size,String designCode) 
//   {
//       Vector getCSVData=new Vector();
//       
//       String prodLine=prLine;
//       
//       int prodQty,totProdQty;
//       prodQty=totProdQty=0;
//       
//       try
//       {
//         File setupFile = new File(directory);
//         String newLine = new String();
//         
//         int file_count=0,firstrow=0;
//         
//         if(setupFile.exists())
//         {
//             FileReader fr     = new FileReader(setupFile);
//             BufferedReader br = new BufferedReader(fr);
//
//             GregorianCalendar calVar2 = new GregorianCalendar();
//             String store_date="",orginaldate="";
//             
//             while((newLine=br.readLine())!=null)
//             {
//                //newLine = newLine.replace("\"", "");
//                String[] columns = newLine.split(",");
//                Vector csvDataRow = new Vector();
//                if(firstrow>0)
//                {
//                        int get_LineNo = Integer.parseInt(columns[12].trim());
//                        java.util.Date fromDate,toDate;
//                        
//                        fromDate = dateTimeFormat.parse(fromDt);
//                        toDate  = dateTimeFormat.parse(toDt);
//                        
//                        String getOpcode,getMoNo,getDesign,getColor,getSize;
//                        
//                        getOpcode = columns[7].toString().trim();
//                        getMoNo = columns[6].toString().trim();
//                        getDesign = columns[3].toString().trim();
//                        getColor = columns[4].toString().trim();
//                        getSize = columns[5].toString().trim();
//                        
//                        java.util.Date getBundleLogin = dateTimeFormat.parse(columns[9].toString().trim());
//                        java.util.Date getCurWkDt = simpleDateFormat.parse(columns[8].toString().trim());
//                        
//                        calVar1.setTime(getBundleLogin);
//                        calVar2.setTime(getCurWkDt);
//
//                        if(get_LineNo==Integer.parseInt(prodLine.trim()))
//                        {
////                             if(((calVar1.getTime().after(fromDate)) || (calVar1.getTime().equals(fromDate)))&&((calVar1.getTime().before(toDate)) || (calVar1.getTime().equals(toDate))))
////                             { 
////                                  if(((calVar2.getTime().after(startDate)) || (calVar2.getTime().equals(startDate)))&&((calVar2.getTime().before(endDate)) || (calVar2.getTime().equals(endDate))))
////                                  {
//                            
//                            if((calVar2.getTime().equals(startDate)))
//                            {
//                                  if(getOpcode.equals(opCode) && getMoNo.equals(mono) && getDesign.equals(designCode) && getColor.equals(color) && getSize.equals(size))
//                                  {
//                                      totProdQty += Integer.parseInt(columns[10]);
//                                  }
//                            }
//                                 // }
//                           //  }
//                        }
//                }
//                firstrow++;
//              }
//             getCSVData.add(totProdQty);
//         }
//       }
//       catch (Exception ex){
//          System.out.println(ex);
//       }
//       return getCSVData;
//   } 
//   
       //GetEmpInspection
   public Vector GetBundleLoginTime(String directory,java.util.Date startDate,String opCode,String mono,String color,String size,String designCode,String shift) 
   {
       Vector getCSVData=new Vector();
       
       int shiftnumber=0;
       
       if(shift.equals("%"))
           shiftnumber=0;
       else
           shiftnumber=Integer.parseInt(shift);
       
       try
       {
         File setupFile = new File(directory);
         String newLine = new String();
         
         int file_count=0,firstrow=0;
         
         if(setupFile.exists())
         {
             FileReader fr     = new FileReader(setupFile);
             BufferedReader br = new BufferedReader(fr);

             GregorianCalendar calVar2 = new GregorianCalendar();
             String store_date="",orginaldate="";
             
             while((newLine=br.readLine())!=null)
             {
//                //newLine = newLine.replace("\"", "");
                String[] columns = newLine.split(",",-1);
                Vector csvDataRow = new Vector();
                
                if(firstrow>0)
                {
                        String getOpcode,getMoNo,getDesign,getColor,getSize;
                        
                        getOpcode = columns[7].toString().trim();
                        getMoNo = columns[6].toString().trim();
                        getDesign = columns[3].toString().trim();
                        getColor = columns[4].toString().trim();
                        getSize = columns[5].toString().trim();
                        int get_shiftnumber = Integer.parseInt(columns[13].toString().trim());
                      
                        java.util.Date getCurWkDt = simpleDateFormat.parse(columns[8].toString().trim());
                        
                        calVar2.setTime(getCurWkDt);

                        if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0))
                        {
                              if(((calVar2.getTime().equals(startDate))))
                              {
                                  if(!(mono.trim().equals("-") && color.trim().equals("-") && size.trim().equals("-")))
                                  {  
                                      if(getOpcode.equals(opCode) && getMoNo.equals(mono) && getDesign.equals(designCode) && getColor.equals(color) && getSize.equals(size))
                                      {
                                          getCSVData.add(columns[9].toString().trim());
                                      }
                                  }
                                  else
                                  {
                                      if(getOpcode.equals(opCode) && getDesign.equals(designCode))
                                      {
                                          getCSVData.add(columns[9].toString().trim());
                                      }
                                  }
                              }
                        }
                }
                firstrow++;
              }
         }
       }
       catch (Exception ex){
          System.out.println(ex);
       }
       return getCSVData;
   }  
      
     public Vector viewprodid(String directory,java.util.Date StartDate, java.util.Date EndDate,String ProdID){
         Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                 String store_date="",orginaldate="";
                 while((newLine=br.readLine())!=null){
//                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    Vector multiplfile = new Vector();
                     if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                    if((file_count==0)&&(columns[6].toString().equals(ProdID))){
                                        multiplfile.add(columns[27].toString());//0
                                        multiplfile.add(columns[24].toString());//1
                                        multiplfile.add(columns[33].toString());//2 //original was 'columns[32]' -- Fiza edit 120722
                                        multiplfile.add(columns[28].toString());//3
                                        multiplfile.add(columns[30].toString());//4
                                        multiplfile.add(columns[29].toString());//5
                                        multiplfile.add(columns[32].toString());//6 //original was 'columns[31]' -- Fiza edit 120722
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                    }else{
                                        boolean flag= false,secondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString()+curRow.elementAt(3).toString()+curRow.elementAt(5).toString();
                                            String compareor = columns[27].toString()+columns[28].toString()+columns[29].toString();
                                            if((compareor.equals(ProdID))){
                                                if((comparestr.equals(ProdID))){
                                                    flag = true;
                                                }
                                                secondflag=true;
                                            }
                                        }
                                        if((!flag)&&(secondflag)){
                                            multiplfile.add(columns[27].toString());//0
                                            multiplfile.add(columns[24].toString());//1
                                            multiplfile.add(columns[33].toString());//2 //original was 'columns[32]' -- Fiza edit 120722
                                            multiplfile.add(columns[28].toString());//3
                                            multiplfile.add(columns[30].toString());//4
                                            multiplfile.add(columns[29].toString());//5
                                            multiplfile.add(columns[32].toString());//6 //original was 'columns[31]' -- Fiza edit 120722
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                                    store_date = orginaldate;
                               }
                        }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
       //ProductionReport
      ///updateview
      public Vector viewbycolor_size(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String mono,String color,String size, String designcode,String shift)
      {
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
          Vector copy_big_Vector =  new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int shiftnumber=0;
            if(shift.equals("%"))
                shiftnumber=0;
            else
                shiftnumber=Integer.parseInt(shift);
             int numberrecod=0;
             if((color.equals("%"))&&(size.equals("%"))) //group by mono (color and size are "%")
                 numberrecod=1;
             else if(color.equals("%")) // group by color (size is "%")
                 numberrecod=2;
             else if(size.equals("%")) // group by size (color is "%")
                 numberrecod=3;
             else 
                 numberrecod=0;
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
//                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    int get_shiftnumber = Integer.parseInt(columns[5].toString());
                    Vector multiplfile = new Vector();
                    if(numberrecod==1){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                    if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                     if(columns[27].toString().equals(mono)){
                                             multiplfile.add(columns[7].toString());//opcode
                                             multiplfile.add(columns[12].toString());//pccnt
                                             multiplfile.add(columns[25].toString());//workduration
                                             
                                             multiplfile.add(columns[8].toString());//seema
                                             multiplfile.add(columns[14].toString());//seema
                                             multiplfile.add(columns[17].toString());//seema
                                            
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                           }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                  if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                    if(columns[27].toString().equals(mono)){
                                                       if(comparestr.equals(columns[7].toString())){
                                                            multiplfile.add(columns[7].toString());
                                                            multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                            multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                             multiplfile.add(columns[8].toString());//seema
                                                            multiplfile.add(columns[14].toString());//seema
                                                            multiplfile.add(columns[17].toString());//seema
                                                            big_Vector.setElementAt(multiplfile, i); //
                                                            flag = true;
                                                       }
                                                       seondflag = true;
                                                    }
                                               }     
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[7].toString());
                                                 multiplfile.add(columns[12].toString());
                                                 multiplfile.add(columns[25].toString());
                                                 
                                                  multiplfile.add(columns[8].toString());//seema
                                                multiplfile.add(columns[14].toString());//seema
                                                multiplfile.add(columns[17].toString());//seema
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==1
                    else if(numberrecod==2){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                   if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                     if((columns[27].toString().equals(mono))&&(columns[29].toString().equals(size))){
                                             multiplfile.add(columns[7].toString());
                                             multiplfile.add(columns[12].toString());
                                             multiplfile.add(columns[25].toString());
                                             
                                              multiplfile.add(columns[8].toString());//seema
                                            multiplfile.add(columns[14].toString());//seema
                                            multiplfile.add(columns[17].toString());//seema
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                          }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                 if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                  if((columns[27].toString().equals(mono))&&(columns[29].toString().equals(size))){
                                                     if(comparestr.equals(columns[7].toString())){
                                                          multiplfile.add(columns[7].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                          
                                                           multiplfile.add(columns[8].toString());//seema
                                                        multiplfile.add(columns[14].toString());//seema
                                                        multiplfile.add(columns[17].toString());//seema
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                                }
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[7].toString());
                                                 multiplfile.add(columns[12].toString());
                                                 multiplfile.add(columns[25].toString());
                                                 
                                                  multiplfile.add(columns[8].toString());//seema
                                            multiplfile.add(columns[14].toString());//seema
                                            multiplfile.add(columns[17].toString());//seema
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==2
                       else if(numberrecod==3){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                  if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                     if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))){
                                             multiplfile.add(columns[7].toString());
                                             multiplfile.add(columns[12].toString());
                                             multiplfile.add(columns[25].toString());
                                             
                                              multiplfile.add(columns[8].toString());//seema
                                            multiplfile.add(columns[14].toString());//seema
                                            multiplfile.add(columns[17].toString());//seema
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                          }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                  if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))){
                                                     if(comparestr.equals(columns[7].toString())){
                                                          multiplfile.add(columns[7].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                          
                                                           multiplfile.add(columns[8].toString());//seema
                                            multiplfile.add(columns[14].toString());//seema
                                            multiplfile.add(columns[17].toString());//seema
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                                }   
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[7].toString());
                                                 multiplfile.add(columns[12].toString());
                                                 multiplfile.add(columns[25].toString());
                                                 
                                                  multiplfile.add(columns[8].toString());//seema
                                            multiplfile.add(columns[14].toString());//seema
                                            multiplfile.add(columns[17].toString());//seema
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==3
                     else {
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                  if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                     if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(columns[29].toString().equals(size))){
                                             multiplfile.add(columns[7].toString());
                                             multiplfile.add(columns[12].toString());
                                             multiplfile.add(columns[25].toString());
                                             
                                              multiplfile.add(columns[8].toString());//seema
                                            multiplfile.add(columns[14].toString());//seema
                                            multiplfile.add(columns[17].toString());//seema
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                          }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                  if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                   if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(columns[29].toString().equals(size))){
                                                     if(comparestr.equals(columns[7].toString())){
                                                          multiplfile.add(columns[7].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                           
                                                          multiplfile.add(columns[8].toString());//seema
                                                        multiplfile.add(columns[14].toString());//seema
                                                        multiplfile.add(columns[17].toString());//seema
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                                }    
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[7].toString());
                                                 multiplfile.add(columns[12].toString());
                                                 multiplfile.add(columns[25].toString());
                                                 
                                                  multiplfile.add(columns[8].toString());//seema
                                            multiplfile.add(columns[14].toString());//seema
                                            multiplfile.add(columns[17].toString());//seema
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==0
                    }
                     firstrow++;
             }
                
             br.close();
             psseldesignseq = BTrek.getMasterDB().getPreStat(seldesignseq);
             psseldesignseq.setString(1,designcode);
             Vector designseqVec = BTrek.getMasterDB().preQueryToVector(psseldesignseq);
             for(int a=0; a < designseqVec.size(); a++){
                 String seqopcode = designseqVec.elementAt(a).toString();
                 for(int b=0 ; b < big_Vector.size(); b++){
                     String opcode = ((Vector)big_Vector.elementAt(b)).elementAt(0).toString();
                     if(seqopcode.equals(opcode)){
                         orderbyseq.add(big_Vector.elementAt(b));
                         //copy_big_Vector.add(orderbyseq);
                     }
                 }
             }//end designseqVec
            
             for(int b=0 ; b < big_Vector.size(); b++){
                   boolean order_flag=false;
                   Vector combingdata = new Vector();
                   for(int d=0; d < orderbyseq.size(); d++){
                       String order_opcode = ((Vector)orderbyseq.elementAt(d)).elementAt(0).toString();
                       String opcode = ((Vector)big_Vector.elementAt(b)).elementAt(0).toString();
                       if(opcode.equals(order_opcode)){
                            order_flag=true;
                  }
               }
              if(!order_flag)
                  orderbyseq.add(big_Vector.elementAt(b));
            }
          }
       } 
         
       catch (Exception ex)
       {
            System.out.println(ex);
       }
       return orderbyseq;
     }
      
     public Vector viewbydesigncode(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String mono,String color,String size, String designcode, String shift)
      {
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
          int shiftnumber=0;
          if(shift.equals("%"))
              shiftnumber=0;
          else
              shiftnumber=Integer.parseInt(shift);
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
//                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    int get_shiftnumber = Integer.parseInt(columns[5].toString());
                    Vector multiplfile = new Vector();
                   
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                              if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                if(columns[24].toString().equals(designcode)){
                                    
                                       
                                        multiplfile.add(columns[7].toString());
                                        multiplfile.add(columns[12].toString());
                                        multiplfile.add(columns[25].toString());
                                        multiplfile.add(columns[24].toString());
                                        
                                        multiplfile.add(columns[8].toString());//seema
                                        multiplfile.add(columns[14].toString());//seema
                                        multiplfile.add(columns[17].toString());//seema
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                       }
                                     }
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                           
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString();
                                            if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                             if(((columns[24].toString().equals(curRow.elementAt(3).toString())))&&(curRow.elementAt(3).toString().equals(designcode))){
                                                if(comparestr.equals(columns[7].toString())){
                                                    
                                                    
                                                     multiplfile.add(columns[7].toString());
                                                     multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                     multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                     multiplfile.add(columns[24].toString());
                                                     
                                                     multiplfile.add(columns[8].toString());//seema
                                                    multiplfile.add(columns[14].toString());//seema
                                                    multiplfile.add(columns[17].toString());//seema
                                                     big_Vector.setElementAt(multiplfile, i); //
                                                     flag = true;
                                                }
                                                seondflag = true;
                                             }
                                         }      
                                        }
                                        if((!flag)&&(seondflag)){
                                            
                                            
                                            multiplfile.add(columns[7].toString());
                                            multiplfile.add(columns[12].toString());
                                            multiplfile.add(columns[25].toString());
                                            multiplfile.add(columns[24].toString());
                                            
                                            multiplfile.add(columns[8].toString());//seema
                                            multiplfile.add(columns[14].toString());//seema
                                            multiplfile.add(columns[17].toString());//seema
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
             psseldesignseq = BTrek.getMasterDB().getPreStat(seldesignseq);
             psseldesignseq.setString(1,designcode);
             Vector designseqVec = BTrek.getMasterDB().preQueryToVector(psseldesignseq);
             Vector extraseqVec = new Vector();
             for(int a=0; a < designseqVec.size(); a++){
                 Vector combingdata = new Vector();
                 String seqopcode = designseqVec.elementAt(a).toString();
                 for(int b=0 ; b < big_Vector.size(); b++){
                     String opcode = ((Vector)big_Vector.elementAt(b)).elementAt(0).toString();
                     if(seqopcode.equals(opcode)){
                         combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(0).toString());
                         combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(1).toString());
                         combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(2).toString());
                         combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(3).toString());
                         combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(4).toString());//seema
                         combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(5).toString());//seema
                         combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(6).toString());//seema
                         orderbyseq.add(combingdata);
                     }
                 }
             }
//                if(orderbyseq.size()<0){
//                        for(int b=0 ; b < big_Vector.size(); b++){
//                           boolean order_flag=false;
//                           Vector combingdata = new Vector();
//                           String opcode = ((Vector)big_Vector.elementAt(b)).elementAt(0).toString();
//                           String order_opcode=" ";
//                           if(combingdata.size()<1){
//                                combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(0).toString());
//                                combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(1).toString());
//                                combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(2).toString());
//                                combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(3).toString());
//                           }else{
//                               for(int a=0; a <combingdata.size(); a++){
//                                order_opcode= ((Vector)combingdata.elementAt(a)).elementAt(0).toString();
//                                if(opcode.equals(order_opcode)){
//                                    order_flag=true;
//                                    combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(0).toString());
//                                    combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(1).toString()+);
//                                    combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(2).toString());
//                                    combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(3).toString());
//                               }
//                           }
//                            
//                          
//                       }
//                      if(!order_flag)
//                           orderbyseq.add(combingdata);
//                    }
//                }else{
                    if(orderbyseq.size()>0){
                       
                    for(int b=0 ; b < big_Vector.size(); b++){
                       boolean order_flag=false;
                       Vector combingdata = new Vector();
                       for(int d=0; d < orderbyseq.size(); d++){
                           String order_opcode = ((Vector)orderbyseq.elementAt(d)).elementAt(0).toString();
                           String opcode = ((Vector)big_Vector.elementAt(b)).elementAt(0).toString();
                           combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(0).toString());
                           combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(1).toString());
                           combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(2).toString());
                           combingdata.add(((Vector)big_Vector.elementAt(b)).elementAt(3).toString());
                           if(opcode.equals(order_opcode)){
                                order_flag=true;
                      }
                   }
                  if(!order_flag)
                       orderbyseq.add(combingdata);
                }
                } else{
                  orderbyseq=big_Vector;
             }
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return orderbyseq;
     }
      
      public Vector viewbydesigncode_countemp(String directory,java.util.Date StartDate, java.util.Date EndDate,
      String mono,String color,String size, String designcode, String opcodeValue){
      Vector big_Vector=new Vector();
      Vector orderbyseq = new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
//                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                                if((columns[24].toString().equals(designcode))&&(opcodeValue.equals(columns[7].toString()))){
                                        multiplfile.add(columns[7].toString());
                                        multiplfile.add(columns[1].toString());
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                       }
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString();
                                             if((columns[24].toString().equals(designcode))&&(opcodeValue.equals(columns[7].toString()))){
                                                 String empid = curRow.elementAt(1).toString();
                                                if((comparestr.equals(columns[7].toString()))&&(empid.equals(columns[1].toString()))){
                                                     flag = true;
                                                }
                                                seondflag = true;
                                             }
                                        }
                                        if((!flag)&&(seondflag)){
                                            multiplfile.add(columns[7].toString());
                                            multiplfile.add(columns[1].toString());
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
             psseldesignseq = BTrek.getMasterDB().getPreStat(seldesignseq);
             psseldesignseq.setString(1,designcode);
             Vector designseqVec = BTrek.getMasterDB().preQueryToVector(psseldesignseq);
             for(int a=0; a < designseqVec.size(); a++){
                 String seqopcode = designseqVec.elementAt(a).toString();
                 for(int b=0 ; b < big_Vector.size(); b++){
                     String opcode = ((Vector)big_Vector.elementAt(b)).elementAt(0).toString();
                     if(seqopcode.equals(opcode)){
                         orderbyseq.add(((Vector)big_Vector.elementAt(b)).elementAt(1).toString());
                     }
                 }
             }
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return orderbyseq;
     }
     public Vector viewbycolor_size_countemp(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String mono,String color,String size, String designcode,String opcodeValue){
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int numberrecod=0;
             if((color.equals("%"))&&(size.equals("%"))) //group by mono (color and size are "%")
                 numberrecod=1;
             else if(color.equals("%")) // group by color (size is "%")
                 numberrecod=2;
             else if(size.equals("%")) // group by size (color is "%")
                 numberrecod=3;
             else 
                 numberrecod=0;
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    Vector multiplfile = new Vector();
                    if(numberrecod==1){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((columns[27].toString().equals(mono))&&(opcodeValue.equals(columns[7].toString()))){
                                             multiplfile.add(columns[7].toString());
                                             multiplfile.add(columns[1].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                 
                                                  if((columns[27].toString().equals(mono))&&(opcodeValue.equals(columns[7].toString()))){
                                                      String empid = curRow.elementAt(1).toString();
                                                     if((comparestr.equals(columns[7].toString()))&&(empid.equals(columns[1].toString()))){
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[7].toString());
                                                 multiplfile.add(columns[1].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==1
                    else if(numberrecod==2){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((columns[27].toString().equals(mono))&&(columns[29].toString().equals(size))&&(opcodeValue.equals(columns[7].toString()))){
                                             multiplfile.add(columns[7].toString());
                                             multiplfile.add(columns[1].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                  if((columns[27].toString().equals(mono))&&(columns[29].toString().equals(size))&&(opcodeValue.equals(columns[7].toString()))){
                                                     String empid = curRow.elementAt(1).toString();
                                                     if((comparestr.equals(columns[7].toString()))&&(empid.equals(columns[1].toString()))){
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[7].toString());
                                                 multiplfile.add(columns[1].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==2
                       else if(numberrecod==3){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(opcodeValue.equals(columns[7].toString()))){
                                             multiplfile.add(columns[7].toString());
                                             multiplfile.add(columns[1].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                  if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(opcodeValue.equals(columns[7].toString()))){
                                                      String empid = curRow.elementAt(1).toString();
                                                     if((comparestr.equals(columns[7].toString()))&&(empid.equals(columns[1].toString()))){
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[7].toString());
                                                 multiplfile.add(columns[1].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==3
                     else {
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(columns[29].toString().equals(size))&&(opcodeValue.equals(columns[7].toString()))){
                                             multiplfile.add(columns[7].toString());
                                             multiplfile.add(columns[1].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                   if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(columns[29].toString().equals(size))&&(opcodeValue.equals(columns[7].toString()))){
                                                      String empid = curRow.elementAt(1).toString();
                                                     if((comparestr.equals(columns[7].toString()))&&(empid.equals(columns[1].toString()))){
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[7].toString());
                                                 multiplfile.add(columns[1].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==0
                    }
                     firstrow++;
                }
             br.close();
             psseldesignseq = BTrek.getMasterDB().getPreStat(seldesignseq);
             psseldesignseq.setString(1,designcode);
             Vector designseqVec = BTrek.getMasterDB().preQueryToVector(psseldesignseq);
             for(int a=0; a < designseqVec.size(); a++){
                 String seqopcode = designseqVec.elementAt(a).toString();
                 for(int b=0 ; b < big_Vector.size(); b++){
                     String opcode = ((Vector)big_Vector.elementAt(b)).elementAt(0).toString();
                     if(seqopcode.equals(opcode)){
                         orderbyseq.add(((Vector)big_Vector.elementAt(b)).elementAt(1).toString());
                     }
                 }
             }
             if(orderbyseq.size()<=0)
             {
                 for(int b=0 ; b < big_Vector.size(); b++){
                    // String opcode = ((Vector)big_Vector.elementAt(b)).elementAt(0).toString();
                    // if(seqopcode.equals(opcode)){
                         orderbyseq.add(((Vector)big_Vector.elementAt(b)).elementAt(1).toString());
                   //  }
                 }
             }
             
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return orderbyseq;
       
       
     }
       ///opeff%button
       public Vector viewbycolor_size_oppEff(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String mono,String color,String size,  String opcodeValue,String shift){
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             
             
             int shiftnumber=0;
             if(shift.equals("%"))
                shiftnumber=0;
             else
                shiftnumber=Integer.parseInt(shift);

             
             
             int numberrecod=0;
             if((color.equals("%"))&&(size.equals("%"))) //group by mono (color and size are "%")
                 numberrecod=1;
             else if(color.equals("%")) // group by color (size is "%")
                 numberrecod=2;
             else if(size.equals("%")) // group by size (color is "%")
                 numberrecod=3;
             else 
                 numberrecod=0;
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
//                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    
                    int get_shiftnumber = Integer.parseInt(columns[5].toString());
                    
                    Vector multiplfile = new Vector();
                    if(numberrecod==1){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                     if((columns[27].toString().equals(mono))&&(columns[7].toString().equals(opcodeValue))){
                                             multiplfile.add(columns[1].toString());
                                             multiplfile.add(columns[12].toString());
                                             multiplfile.add(columns[25].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }
                                 }
                                      else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                 if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                  if((columns[27].toString().equals(mono))&&(columns[7].toString().equals(opcodeValue))){
                                                     if(comparestr.equals(columns[1].toString())){
                                                          multiplfile.add(columns[1].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                              }
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[1].toString());
                                                 multiplfile.add(columns[12].toString());
                                                 multiplfile.add(columns[25].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==1
                    else if(numberrecod==2){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                     if((columns[27].toString().equals(mono))&&(columns[29].toString().equals(size))&&(columns[7].toString().equals(opcodeValue))){
                                             multiplfile.add(columns[1].toString());
                                             multiplfile.add(columns[12].toString());
                                             multiplfile.add(columns[25].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }
                                 }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                  if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                  if((columns[27].toString().equals(mono))&&(columns[29].toString().equals(size))&&(columns[7].toString().equals(opcodeValue))){
                                                     if(comparestr.equals(columns[1].toString())){
                                                          multiplfile.add(columns[1].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                             }
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[1].toString());
                                                 multiplfile.add(columns[12].toString());
                                                 multiplfile.add(columns[25].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==2
                       else if(numberrecod==3){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                        if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                     if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(columns[7].toString().equals(opcodeValue))){
                                             multiplfile.add(columns[1].toString());
                                             multiplfile.add(columns[12].toString());
                                             multiplfile.add(columns[25].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                          }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                 if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                  if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(columns[7].toString().equals(opcodeValue))){
                                                     if(comparestr.equals(columns[1].toString())){
                                                          multiplfile.add(columns[1].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                              }
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[1].toString());
                                                 multiplfile.add(columns[12].toString());
                                                 multiplfile.add(columns[25].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==3
                     else {
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                     if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(columns[29].toString().equals(size))&&(columns[7].toString().equals(opcodeValue))){
                                             multiplfile.add(columns[1].toString());
                                             multiplfile.add(columns[12].toString());
                                             multiplfile.add(columns[25].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                          }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                 if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                   if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(columns[29].toString().equals(size))&&(columns[7].toString().equals(opcodeValue))){
                                                     if(comparestr.equals(columns[1].toString())){
                                                          multiplfile.add(columns[1].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                                 }
                                             }
                                             if((!flag)&&(seondflag)){
                                                 multiplfile.add(columns[1].toString());
                                                 multiplfile.add(columns[12].toString());
                                                 multiplfile.add(columns[25].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==0
                    }
                     firstrow++;
                }
             br.close();
          }
              
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
      
      public Vector viewbydesigncode_oppEff(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String designcode, String opcodeValue,String shift){
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             
             
              int shiftnumber=0;
            if(shift.equals("%"))
                shiftnumber=0;
            else
                shiftnumber=Integer.parseInt(shift);
             
             
             
             
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    
                    
                     int get_shiftnumber = Integer.parseInt(columns[5].toString());
                     
                     
                    
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                                
                                
                            
                                 if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                     
                                     
                                     
                                     
                                 
                                if((columns[24].toString().equals(designcode))&&(columns[7].toString().equals(opcodeValue))){
                                        multiplfile.add(columns[1].toString());
                                        multiplfile.add(columns[12].toString());
                                        multiplfile.add(columns[25].toString());
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                       }
                                    }
                            }
                                 else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString();
                                            
                                            
                                            if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                            
                                             if((columns[24].toString().equals(designcode))&&(columns[7].toString().equals(opcodeValue))){
                                                if(comparestr.equals(columns[1].toString())){
                                                     multiplfile.add(columns[1].toString());
                                                     multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                     multiplfile.add(Integer.parseInt(columns[25].toString())+Integer.parseInt(curRow.elementAt(2).toString()));
                                                     big_Vector.setElementAt(multiplfile, i); //
                                                     flag = true;
                                                }
                                                seondflag = true;
                                             }
                                        }
                                        }
                                        if((!flag)&&(seondflag)){
                                            multiplfile.add(columns[1].toString());
                                            multiplfile.add(columns[12].toString());
                                            multiplfile.add(columns[25].toString());
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
      
      ///employee's production Summary
      public Vector viewbycolor_size_empProSummary(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String mono,String color,String size,  String opcodeValue, String Empid){
          Vector big_Vector=new Vector();
          Vector copy_bigVector = new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int numberrecod=0;
             if((color.equals("%"))&&(size.equals("%"))) //group by mono (color and size are "%")
                 numberrecod=1;
             else if(color.equals("%")) // group by color (size is "%")
                 numberrecod=2;
             else if(size.equals("%")) // group by size (color is "%")
                 numberrecod=3;
             else 
                 numberrecod=0;
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
//                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    Vector multiplfile = new Vector();
                    if(numberrecod==1){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((columns[27].toString().equals(mono))&&(columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                             multiplfile.add(columns[0].toString());
                                             multiplfile.add(columns[5].toString());
                                             multiplfile.add(columns[18].toString());
                                             multiplfile.add(columns[27].toString());
                                             multiplfile.add(columns[24].toString());
                                             multiplfile.add(columns[28].toString());
                                             multiplfile.add(columns[29].toString());
                                             multiplfile.add(columns[12].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                 String comparestr = curRow.elementAt(0).toString();
                                                 String shift = curRow.elementAt(1).toString();
                                                 String stationid = curRow.elementAt(2).toString();
                                                  if((columns[27].toString().equals(mono))&&(columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                                     if((comparestr.equals(columns[0].toString()))&&(shift.equals(columns[5].toString()))&&(stationid.equals(columns[18].toString()))){
                                                        multiplfile.add(columns[0].toString());
                                                        multiplfile.add(columns[5].toString());
                                                        multiplfile.add(columns[18].toString());
                                                        multiplfile.add(columns[27].toString());
                                                        multiplfile.add(columns[24].toString());
                                                        multiplfile.add(columns[28].toString());
                                                        multiplfile.add(columns[29].toString());
                                                        multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                        big_Vector.setElementAt(multiplfile, i); //
                                                        flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                             }
                                             if((!flag)&&(seondflag)){
                                                multiplfile.add(columns[0].toString());
                                                multiplfile.add(columns[5].toString());
                                                multiplfile.add(columns[18].toString());
                                                multiplfile.add(columns[27].toString());
                                                multiplfile.add(columns[24].toString());
                                                multiplfile.add(columns[28].toString());
                                                multiplfile.add(columns[29].toString());
                                                multiplfile.add(columns[12].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==1
                    else if(numberrecod==2){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((columns[27].toString().equals(mono))&&(columns[29].toString().equals(size))&&
                                             (columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                             multiplfile.add(columns[0].toString());
                                             multiplfile.add(columns[5].toString());
                                             multiplfile.add(columns[18].toString());
                                             multiplfile.add(columns[27].toString());
                                             multiplfile.add(columns[24].toString());
                                             multiplfile.add(columns[28].toString());
                                             multiplfile.add(columns[29].toString());
                                             multiplfile.add(columns[12].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                String comparestr = curRow.elementAt(0).toString();
                                                 String shift = curRow.elementAt(1).toString();
                                                 String stationid = curRow.elementAt(2).toString();
                                                  if((columns[27].toString().equals(mono))&&(columns[29].toString().equals(size))
                                                          &&(columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                                     if((comparestr.equals(columns[0].toString()))&&(shift.equals(columns[5].toString()))&&(stationid.equals(columns[18].toString()))){
                                                          multiplfile.add(columns[0].toString());
                                                          multiplfile.add(columns[5].toString());
                                                          multiplfile.add(columns[18].toString());
                                                          multiplfile.add(columns[27].toString());
                                                          multiplfile.add(columns[24].toString());
                                                          multiplfile.add(columns[28].toString());
                                                          multiplfile.add(columns[29].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                             }
                                             if((!flag)&&(seondflag)){
                                                multiplfile.add(columns[0].toString());
                                                multiplfile.add(columns[5].toString());
                                                multiplfile.add(columns[18].toString());
                                                multiplfile.add(columns[27].toString());
                                                multiplfile.add(columns[24].toString());
                                                multiplfile.add(columns[28].toString());
                                                multiplfile.add(columns[29].toString());
                                                multiplfile.add(columns[12].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==2
                       else if(numberrecod==3){
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))
                                             &&(columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                            multiplfile.add(columns[0].toString());
                                            multiplfile.add(columns[5].toString());
                                            multiplfile.add(columns[18].toString());
                                            multiplfile.add(columns[27].toString());
                                            multiplfile.add(columns[24].toString());
                                            multiplfile.add(columns[28].toString());
                                            multiplfile.add(columns[29].toString());
                                            multiplfile.add(columns[12].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                  String comparestr = curRow.elementAt(0).toString();
                                                 String shift = curRow.elementAt(1).toString();
                                                 String stationid = curRow.elementAt(2).toString();
                                                 if((columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                                  if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))){
                                                     if((comparestr.equals(columns[0].toString()))&&(shift.equals(columns[5].toString()))&&(stationid.equals(columns[18].toString()))){
                                                           multiplfile.add(columns[0].toString());
                                                          multiplfile.add(columns[5].toString());
                                                          multiplfile.add(columns[18].toString());
                                                          multiplfile.add(columns[27].toString());
                                                          multiplfile.add(columns[24].toString());
                                                          multiplfile.add(columns[28].toString());
                                                          multiplfile.add(columns[29].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                  }
                                                     seondflag = true;
                                                  }
                                             }
                                             if((!flag)&&(seondflag)){
                                                multiplfile.add(columns[0].toString());
                                                multiplfile.add(columns[5].toString());
                                                multiplfile.add(columns[18].toString());
                                                multiplfile.add(columns[27].toString());
                                                multiplfile.add(columns[24].toString());
                                                multiplfile.add(columns[28].toString());
                                                multiplfile.add(columns[29].toString());
                                                multiplfile.add(columns[12].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==3
                     else {
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                     if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))&&(columns[29].toString().equals(size))
                                             &&(columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                            multiplfile.add(columns[0].toString());
                                            multiplfile.add(columns[5].toString());
                                            multiplfile.add(columns[18].toString());
                                            multiplfile.add(columns[27].toString());
                                            multiplfile.add(columns[24].toString());
                                            multiplfile.add(columns[28].toString());
                                            multiplfile.add(columns[29].toString());
                                            multiplfile.add(columns[12].toString());
                                             big_Vector.add(multiplfile);
                                             file_count++;
                                            }
                                         }else{
                                             boolean flag= false,seondflag=false;
                                             for(int i=0; i < big_Vector.size(); i++){
                                                 Vector curRow = (Vector)big_Vector.elementAt(i);
                                                  String comparestr = curRow.elementAt(0).toString();
                                                 String shift = curRow.elementAt(1).toString();
                                                 String stationid = curRow.elementAt(2).toString();
                                                   if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))
                                                           &&(columns[29].toString().equals(size))&&(columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                                     if((comparestr.equals(columns[0].toString()))&&(shift.equals(columns[5].toString()))&&(stationid.equals(columns[18].toString()))){
                                                          multiplfile.add(columns[0].toString());
                                                          multiplfile.add(columns[5].toString());
                                                          multiplfile.add(columns[18].toString());
                                                          multiplfile.add(columns[27].toString());
                                                          multiplfile.add(columns[24].toString());
                                                          multiplfile.add(columns[28].toString());
                                                          multiplfile.add(columns[29].toString());
                                                          multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                          big_Vector.setElementAt(multiplfile, i); //
                                                          flag = true;
                                                     }
                                                     seondflag = true;
                                                  }
                                             }
                                             if((!flag)&&(seondflag)){
                                                multiplfile.add(columns[0].toString());
                                                multiplfile.add(columns[5].toString());
                                                multiplfile.add(columns[18].toString());
                                                multiplfile.add(columns[27].toString());
                                                multiplfile.add(columns[24].toString());
                                                multiplfile.add(columns[28].toString());
                                                multiplfile.add(columns[29].toString());
                                                multiplfile.add(columns[12].toString());
                                                 big_Vector.add(multiplfile);
                                             }
                                         }
                                  store_date = orginaldate;
                             }//endofdate
                        }//number==0
                    }
                     firstrow++;
                }
             br.close();
            pscolorcode_check = BTrek.getMasterDB().getPreStat(colorcode_check);
            for(int b=0 ; b < big_Vector.size(); b++){
                Vector curRow = ((Vector)big_Vector.elementAt(b));
                Vector orderbyseq = new Vector();
                pscolorcode_check.setString(1,curRow.elementAt(5).toString());
                ResultSet rs = pscolorcode_check.executeQuery();
                String RGB = "";
                while(rs.next()){
                   RGB = rs.getString("RGB");
                 }rs.close();
                    orderbyseq.add(curRow.elementAt(0).toString());
                    orderbyseq.add(curRow.elementAt(1).toString());
                    orderbyseq.add(curRow.elementAt(2).toString());
                    orderbyseq.add(curRow.elementAt(3).toString());
                    orderbyseq.add(curRow.elementAt(4).toString());
                    orderbyseq.add(curRow.elementAt(5).toString());
                    orderbyseq.add(RGB);
                    orderbyseq.add(curRow.elementAt(6).toString());
                    orderbyseq.add(curRow.elementAt(7).toString());
                    copy_bigVector.add(orderbyseq);
                 }
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return copy_bigVector;
     }
      
      public Vector viewbydesigncode_empProSummary(String directory,java.util.Date StartDate, java.util.Date EndDate,
         String mono,String color,String size, String designcode, String opcodeValue, String Empid ){
         Vector big_Vector=new Vector();
         Vector copy_bigVector = new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                                if((columns[24].toString().equals(designcode))&&(columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                       multiplfile.add(columns[0].toString());
                                        multiplfile.add(columns[5].toString());
                                        multiplfile.add(columns[18].toString());
                                        multiplfile.add(columns[27].toString());
                                        multiplfile.add(columns[24].toString());
                                        multiplfile.add(columns[28].toString());
                                        multiplfile.add(columns[29].toString());
                                        multiplfile.add(columns[12].toString());
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                       }
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString();
                                            String shift = curRow.elementAt(1).toString();
                                            String stationid = curRow.elementAt(2).toString();
                                          if((columns[24].toString().equals(designcode))&&(columns[7].toString().equals(opcodeValue))&&(columns[1].toString().equals(Empid))){
                                            if((columns[27].toString().equals(mono))&&(columns[28].toString().equals(color))
                                                &&(columns[29].toString().equals(size))){
                                                if((comparestr.equals(columns[0].toString()))&&((shift.equals(columns[5].toString()))&&(stationid.equals(columns[18].toString())))){
                                                    multiplfile.add(columns[0].toString());
                                                    multiplfile.add(columns[5].toString());
                                                    multiplfile.add(columns[18].toString());
                                                    multiplfile.add(columns[27].toString());
                                                    multiplfile.add(columns[24].toString());
                                                    multiplfile.add(columns[28].toString());
                                                    multiplfile.add(columns[29].toString());
                                                    multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(1).toString()));
                                                    big_Vector.setElementAt(multiplfile, i); //
                                                     flag = true;
                                                }
                                            }
                                                seondflag = true;
                                             }
                                        }
                                        if((!flag)&&(seondflag)){
                                            multiplfile.add(columns[0].toString());
                                            multiplfile.add(columns[5].toString());
                                            multiplfile.add(columns[18].toString());
                                            multiplfile.add(columns[27].toString());
                                            multiplfile.add(columns[24].toString());
                                            multiplfile.add(columns[28].toString());
                                            multiplfile.add(columns[29].toString());
                                            multiplfile.add(columns[12].toString());
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
            br.close();
            pscolorcode_check = BTrek.getMasterDB().getPreStat(colorcode_check);
            for(int b=0 ; b < big_Vector.size(); b++){
                Vector curRow = ((Vector)big_Vector.elementAt(b));
                Vector orderbyseq = new Vector();
                pscolorcode_check.setString(1,curRow.elementAt(5).toString());
                ResultSet rs = pscolorcode_check.executeQuery();
                String RGB = "";
                while(rs.next()){
                   RGB = rs.getString("RGB");
                 }rs.close();
                    orderbyseq.clear();
                    orderbyseq.add(curRow.elementAt(0).toString());
                    orderbyseq.add(curRow.elementAt(1).toString());
                    orderbyseq.add(curRow.elementAt(2).toString());
                    orderbyseq.add(curRow.elementAt(3).toString());
                    orderbyseq.add(curRow.elementAt(4).toString());
                    orderbyseq.add(curRow.elementAt(5).toString());
                    orderbyseq.add(RGB);
                    orderbyseq.add(curRow.elementAt(6).toString());
                    orderbyseq.add(curRow.elementAt(7).toString());
                    copy_bigVector.add(orderbyseq);
                 }
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return copy_bigVector;
     }
      
       public Vector empinspection(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String empid,String shift,String stationid){
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
          Vector copy_big_Vector=new Vector();
          int shiftnumber=0,stationnumber=0;
          if(shift.equals("%"))
              shiftnumber=0;
          else
              shiftnumber=Integer.parseInt(shift)*100;
          if(stationid.equals("%"))
              stationnumber=0;
          else 
              stationnumber=1;
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[8].toString());
                    orginaldate = columns[8].toString();
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                if(columns[1].toString().equals(empid)){
                                    if(shiftnumber==0){
                                        if(stationnumber==0){
                                                multiplfile.add(columns[10].toString());
                                                multiplfile.add(columns[6].toString());
                                                multiplfile.add(columns[3].toString());
                                                multiplfile.add(columns[4].toString());
                                                multiplfile.add(columns[5].toString());
                                                multiplfile.add(columns[7].toString());
                                                multiplfile.add(columns[9].toString());
                                                multiplfile.add(columns[13].toString());
                                                multiplfile.add(columns[11].toString());
                                                multiplfile.add(columns[12].toString());
                                                multiplfile.add(columns[1].toString());
                                                big_Vector.add(multiplfile);
                                                file_count++;
                                            }else{
                                                if(stationid.equals(columns[11].toString())){
                                                    multiplfile.add(columns[10].toString());
                                                    multiplfile.add(columns[6].toString());
                                                    multiplfile.add(columns[3].toString());
                                                    multiplfile.add(columns[4].toString());
                                                    multiplfile.add(columns[5].toString());
                                                    multiplfile.add(columns[7].toString());
                                                    multiplfile.add(columns[9].toString());
                                                    multiplfile.add(columns[13].toString());
                                                    multiplfile.add(columns[11].toString());
                                                    multiplfile.add(columns[12].toString());
                                                    multiplfile.add(columns[1].toString());
                                                    big_Vector.add(multiplfile);
                                                    file_count++;
                                                }
                                            }
                                        }else{
                                            if((String.valueOf(shiftnumber).equals(columns[13].toString()))||(shift.equals(columns[13].toString()))){
                                                if(stationnumber==0){
                                                    multiplfile.add(columns[10].toString());
                                                    multiplfile.add(columns[6].toString());
                                                    multiplfile.add(columns[3].toString());
                                                    multiplfile.add(columns[4].toString());
                                                    multiplfile.add(columns[5].toString());
                                                    multiplfile.add(columns[7].toString());
                                                    multiplfile.add(columns[9].toString());
                                                    multiplfile.add(columns[13].toString());
                                                    multiplfile.add(columns[11].toString());
                                                    multiplfile.add(columns[12].toString());
                                                    multiplfile.add(columns[1].toString());
                                                    big_Vector.add(multiplfile);
                                                    file_count++;
                                                }else{
                                                    if(stationid.equals(columns[11].toString())){
                                                        multiplfile.add(columns[10].toString());
                                                        multiplfile.add(columns[6].toString());
                                                        multiplfile.add(columns[3].toString());
                                                        multiplfile.add(columns[4].toString());
                                                        multiplfile.add(columns[5].toString());
                                                        multiplfile.add(columns[7].toString());
                                                        multiplfile.add(columns[9].toString());
                                                        multiplfile.add(columns[13].toString());
                                                        multiplfile.add(columns[11].toString());
                                                        multiplfile.add(columns[12].toString());
                                                        multiplfile.add(columns[1].toString());
                                                        big_Vector.add(multiplfile);
                                                        file_count++;
                                                    }
                                                }
                                              }else{
                                                    multiplfile.add(columns[10].toString());
                                                    multiplfile.add(columns[6].toString());
                                                    multiplfile.add(columns[3].toString());
                                                    multiplfile.add(columns[4].toString());
                                                    multiplfile.add(columns[5].toString());
                                                    multiplfile.add(columns[7].toString());
                                                    multiplfile.add(columns[9].toString());
                                                    multiplfile.add(columns[13].toString());
                                                    multiplfile.add(columns[11].toString());
                                                    multiplfile.add(columns[12].toString());
                                                    multiplfile.add(columns[1].toString());
                                                    big_Vector.add(multiplfile);
                                                    file_count++;
                                            }
                                            }
                                           }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }  
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
       //Payroll
     public Vector payroll(String directory,java.util.Date StartDate, java.util.Date EndDate, String shift){
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
          Vector copy_big_Vector=new Vector();
          int shiftnumber=0;
          if(shift.equals("%"))
              shiftnumber=0;
          else
              shiftnumber=Integer.parseInt(shift);
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    int get_shiftnumber = Integer.parseInt(columns[5].toString());
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                                if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                        multiplfile.add(columns[0].toString());//0
                                        multiplfile.add(columns[5].toString());//1
                                        multiplfile.add(columns[1].toString());//2
                                        multiplfile.add(columns[7].toString());//3
                                        multiplfile.add(columns[12].toString());//4
                                        multiplfile.add(columns[15].toString());//5
                                        multiplfile.add(Float.parseFloat(columns[25].toString())/60);//6
                                        multiplfile.add(columns[22].toString());//7
                                        multiplfile.add(columns[23].toString());//8
                                        multiplfile.add(columns[14].toString());//9
                                        multiplfile.add(columns[20].toString());//10
                                        multiplfile.add(columns[21].toString());//11
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                       }
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(3).toString();
                                            float normalrate = Float.parseFloat(curRow.elementAt(7).toString());
                                            float overtimerate = Float.parseFloat(curRow.elementAt(8).toString());
                                            float pcrate = Float.parseFloat(curRow.elementAt(9).toString());
                                            float preDev = Float.parseFloat(curRow.elementAt(10).toString());
                                            float bouns = Float.parseFloat(curRow.elementAt(11).toString());
                                            if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                             if((curRow.elementAt(1).toString().equals(columns[1].toString()))&&(comparestr.equals(columns[7].toString()))
                                                     &&(curRow.elementAt(1).toString().equals(columns[5].toString()))){
                                                    if(normalrate < (Float.parseFloat(columns[22].toString())))
                                                          normalrate = Float.parseFloat(columns[22].toString());
                                                     if(overtimerate < (Float.parseFloat(columns[23].toString())))
                                                          overtimerate = Float.parseFloat(columns[23].toString());
                                                     if(pcrate < (Float.parseFloat(columns[14].toString())))
                                                          pcrate = Float.parseFloat(columns[14].toString());
                                                     if(preDev < (Float.parseFloat(columns[20].toString())))
                                                          preDev = Float.parseFloat(columns[20].toString());
                                                     if(bouns < (Float.parseFloat(columns[21].toString())))
                                                          bouns = Float.parseFloat(columns[21].toString());
                                                     multiplfile.add(columns[0].toString());
                                                     multiplfile.add(columns[5].toString());
                                                     multiplfile.add(columns[1].toString());
                                                     multiplfile.add(columns[7].toString());
                                                     multiplfile.add(Integer.parseInt(columns[12].toString())+Integer.parseInt(curRow.elementAt(4).toString()));
                                                     multiplfile.add(Integer.parseInt(columns[15].toString())+Integer.parseInt(curRow.elementAt(5).toString()));
                                                     multiplfile.add((Float.parseFloat(columns[25].toString())/60)+Float.parseFloat(curRow.elementAt(6).toString()));
                                                     multiplfile.add(normalrate);
                                                     multiplfile.add(overtimerate);
                                                     multiplfile.add(pcrate);//10
                                                     multiplfile.add(preDev);
                                                     multiplfile.add(bouns);
                                                     big_Vector.setElementAt(multiplfile, i); //
                                                     flag = true;
                                                }
                                                seondflag = true;   
                                            }
                                        }
                                        if((!flag)&&(seondflag)){
                                            multiplfile.add(columns[0].toString());
                                            multiplfile.add(columns[5].toString());
                                            multiplfile.add(columns[1].toString());
                                            multiplfile.add(columns[7].toString());
                                            multiplfile.add(columns[12].toString());//5
                                            multiplfile.add(columns[15].toString());
                                            multiplfile.add(Float.parseFloat(columns[25].toString())/60);
                                            multiplfile.add(columns[22].toString());
                                            multiplfile.add(columns[23].toString());
                                            multiplfile.add(columns[14].toString());//10
                                            multiplfile.add(columns[20].toString());
                                            multiplfile.add(columns[21].toString());
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
     
public int TotalProduction(String directory,java.util.Date StartDate, java.util.Date EndDate, String EmpID){
          //Vector big_Vector=new Vector();
          int firstrow=0,totalpcs=0;
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             
            
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                   // Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(EmpID.equals(columns[1].toString())){
                                  totalpcs +=  Integer.parseInt(columns[12].toString());
                           }      
                           store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return totalpcs;
     }
     
public int QC_MOTotalProduction(String directory,java.util.Date StartDate, java.util.Date EndDate, String Prodid){
          //Vector big_Vector=new Vector();
          int firstrow=0,totalpcs=0;
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             
            
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                   // Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(Prodid.equals(columns[6].toString())){
                                  totalpcs +=  Integer.parseInt(columns[12].toString());
                           }      
                           store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return totalpcs;
     }

public int QC_MOTotalProEachRow(String directory,java.util.Date StartDate, java.util.Date EndDate, String EmpID,String opcode,String Prodid){
          //Vector big_Vector=new Vector();
          int firstrow=0,totalpcs=0;
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             
            
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                   // Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(EmpID.equals(columns[1].toString()) && Prodid.equals(columns[6].toString()) /*&& opcode.equals(columns[7].toString())*/){
                                  totalpcs +=  Integer.parseInt(columns[12].toString());
                           }      
                           store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return totalpcs;
     }
     
//public Vector QC_MOTotalProduction(String directory,String prodid) {
//         Vector big_Vector=new Vector();
//         try{
//             File setupFile = new File(directory);
//             String newLine = new String();
//             
//             int file_count=0,firstrow=0;
//             String chk_second="CURWKDATE";
//             int count_chk_second=0;
//             
//             if(setupFile.exists())
//             {
//                FileReader fr     = new FileReader(setupFile);
//                BufferedReader br = new BufferedReader(fr);
//                
//                while((newLine=br.readLine())!=null)
//                {
//                    //newLine = newLine.replace("\"", "");
//                    String[] columns = newLine.split(",",-1);
//                    if(chk_second.equals(columns[0].toString()))
//                        count_chk_second++;
//                    if(count_chk_second>=2)
//                        break;
//                    if(firstrow>0)
//                    {
//                        Vector multiplfile = new Vector();
//                        if(file_count==0)
//                        {
//                            if(columns[6].toString().equals(prodid))
//                            {
//                                multiplfile.add(columns[6].toString());//0 prodid
//                                multiplfile.add(columns[12].toString());//1 pccnt
//                                big_Vector.add(multiplfile);
//                                file_count++;
//                            }
//                        }
//                        else
//                        {
//                            for(int i=0; i < big_Vector.size(); i++){
//                                Vector curRow = (Vector)big_Vector.elementAt(i);
//                                String comparestr = curRow.elementAt(0).toString(); //prodid
//                                if((comparestr.equals(columns[6].toString()))&&(columns[6].toString().equals(prodid))){
//                                    multiplfile.add(comparestr);//0 prodid
//                                    multiplfile.add(Integer.parseInt(curRow.elementAt(1).toString())+Integer.parseInt(columns[12].toString()));//1
//                                    big_Vector.setElementAt(multiplfile,i);
//                                 }
//                            }
//                        }
//                    }
//                     firstrow++;
//                 }
//                
//                 br.close();
//              }  
//       } catch (Exception ex){
//            System.out.println(ex);
//       }
//       return big_Vector;
//     }
       
       //Emp_payRoll
  public Vector Emp_payroll(String directory,java.util.Date StartDate, java.util.Date EndDate,String Empid, String shift){
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
          Vector copy_big_Vector=new Vector();
          int shiftnumber=0;
          if(shift.equals("%"))
              shiftnumber=0;
          else
              shiftnumber=Integer.parseInt(shift);
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    int get_shiftnumber = Integer.parseInt(columns[5].toString());
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                              if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                if(columns[1].toString().equals(Empid)){
                                        multiplfile.add(columns[0].toString());//0
                                        multiplfile.add(columns[5].toString());//1
                                        multiplfile.add(columns[18].toString());//2
                                        multiplfile.add(columns[7].toString());//3
                                        multiplfile.add(columns[18].toString());//4
                                        multiplfile.add(columns[5].toString());//5
                                        multiplfile.add(columns[18].toString());//6
                                        multiplfile.add(columns[7].toString());//7
                                        multiplfile.add(columns[12].toString());//8
                                        multiplfile.add(columns[15].toString());//9
                                        multiplfile.add(Float.parseFloat(columns[25].toString())/60);//10
                                        multiplfile.add(columns[10].toString());//11
                                        multiplfile.add(columns[11].toString());//12
                                        multiplfile.add(columns[14].toString());//13
                                        multiplfile.add(columns[17].toString());//14
                                        multiplfile.add(columns[20].toString());//15
                                        multiplfile.add(columns[22].toString());//16
                                        multiplfile.add(columns[23].toString());//17
                                        multiplfile.add(columns[21].toString());//18
                                        multiplfile.add(columns[26].toString());//19
                                        multiplfile.add(columns[24].toString());//20
                                        multiplfile.add(columns[1].toString());//21
                                        multiplfile.add(columns[4].toString());//22
                                        multiplfile.add(columns[27].toString());//23
                                        multiplfile.add(columns[28].toString());//24
                                        multiplfile.add(columns[29].toString());//25
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                       }
                                      }
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            java.util.Date comparedate = simpleDateFormat.parse(curRow.elementAt(0).toString());
                                            String comparestr = curRow.elementAt(7).toString();
                                            String double_empid = curRow.elementAt(21).toString();
                                            if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                if((columns[1].toString().equals(Empid))&&(double_empid.equals(Empid))){
                                                  if((comparestr.equals(columns[7].toString())) &&(curRow.elementAt(1).toString().equals(columns[5].toString()))
                                                          &&(curRow.elementAt(20).toString().equals(columns[24].toString()))&&(comparedate.equals(selcurkwdate))
                                                          &&(curRow.elementAt(21).toString().equals(columns[4].toString()))){//curwkdate,designcode,shift,opcode
                                                          flag = true;
                                                     }
                                                     seondflag = true;    
                                                  }
                                            }
                                        }
                                        if((!flag)&&(seondflag)){
                                            multiplfile.add(columns[0].toString());//0
                                            multiplfile.add(columns[5].toString());//1
                                            multiplfile.add(columns[18].toString());//2
                                            multiplfile.add(columns[7].toString());//3
                                            multiplfile.add(columns[18].toString());//4
                                            multiplfile.add(columns[5].toString());//5
                                            multiplfile.add(columns[18].toString());//6
                                            multiplfile.add(columns[7].toString());//7
                                            multiplfile.add(columns[12].toString());//8
                                            multiplfile.add(columns[15].toString());//9
                                            multiplfile.add(Float.parseFloat(columns[25].toString())/60);//10
                                            multiplfile.add(columns[10].toString());//11
                                            multiplfile.add(columns[11].toString());//12
                                            multiplfile.add(columns[14].toString());//13
                                            multiplfile.add(columns[17].toString());//14
                                            multiplfile.add(columns[20].toString());//15
                                            multiplfile.add(columns[22].toString());//16
                                            multiplfile.add(columns[23].toString());//17
                                            multiplfile.add(columns[21].toString());//18
                                            multiplfile.add(columns[26].toString());//19
                                            multiplfile.add(columns[24].toString());//20
                                            multiplfile.add(columns[1].toString());//21
                                            multiplfile.add(columns[4].toString());//22
                                            multiplfile.add(columns[27].toString());//23
                                            multiplfile.add(columns[28].toString());//24
                                            multiplfile.add(columns[29].toString());//25
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
    //maxtime and mintime
     public Vector Emp_logintime(String directory,java.util.Date StartDate, java.util.Date EndDate,String Empid,String shift){
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
          Vector copy_big_Vector=new Vector();
          int shiftnumber=0;
          if(shift.equals("%"))
              shiftnumber=0;
          else
              shiftnumber=Integer.parseInt(shift);
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[8].toString());
                    orginaldate = columns[8].toString();
                    int get_shiftnumber = Integer.parseInt(columns[13].toString());
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                                if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                    if(columns[1].toString().equals(Empid)){
                                            multiplfile.add(columns[9].toString());//0
                                            multiplfile.add(columns[9].toString());//1
                                            big_Vector.add(multiplfile);
                                            file_count++;
                                           }
                                        }
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        java.util.Date date_=new java.util.Date(), compr_date=new java.util.Date();
                                            date_ = (java.util.Date) formatter.parse(columns[9].toString());
                                            String str_compare ="";
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            compr_date = (java.util.Date) formatter.parse(curRow.elementAt(1).toString());
                                            if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                if(columns[1].toString().equals(Empid)){
                                                       if(compr_date.getTime()<date_.getTime())
                                                             str_compare = columns[9].toString();
                                                       else
                                                             str_compare = curRow.elementAt(1).toString();
                                                        multiplfile.add(curRow.elementAt(0).toString());
                                                        multiplfile.add(str_compare);
                                                        big_Vector.setElementAt(multiplfile, i); //
                                                   }
                                            }
                                        }
                                    }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
//    //edit previous data
//     public Vector Edit_previousdata(String directory,java.sql.Date StartDate, java.sql.Date EndDate,String Empid,String shift){
//          Vector big_Vector=new Vector();
//          Vector orderbyseq = new Vector();
//          Vector copy_big_Vector=new Vector();
//          int shiftnumber=0;
//          if(shift.equals("%"))
//              shiftnumber=0;
//          else
//              shiftnumber=Integer.parseInt(shift);
//         try{
//             File setupFile = new File(directory);
//             String newLine = new String();
//             int file_count=0,firstrow=0;
//             if(setupFile.exists()){
//                 FileReader fr     = new FileReader(setupFile);
//                 BufferedReader br = new BufferedReader(fr);
//                 calVar1.setTime(StartDate);
//                  String store_date="",orginaldate="";
//                while((newLine=br.readLine())!=null){
//                    //newLine = newLine.replace("\"", "");
//                    String[] columns = newLine.split(",");
//                    if(firstrow>0){
//                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
//                    orginaldate = columns[0].toString();
//                    int get_shiftnumber = Integer.parseInt(columns[5].toString());
//                    Vector multiplfile = new Vector();
//                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
//                           calVar1.add(Calendar.DATE, 1);
//                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
//                            if(file_count==0){
//                              if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
//                                if(columns[2].toString().equals(Empid)){
//                                        multiplfile.add(columns[5].toString());//0
//                                        multiplfile.add(columns[18].toString());//1
//                                        multiplfile.add(columns[6].toString());//2
//                                        multiplfile.add(columns[6].toString());//3
//                                        multiplfile.add(columns[6].toString());//4
//                                        multiplfile.add(columns[6].toString());//5
//                                        multiplfile.add(columns[7].toString());//6
//                                        multiplfile.add(columns[12].toString());//7
//                                        multiplfile.add(columns[15].toString());//8
//                                        multiplfile.add(columns[25].toString());//9
//                                        multiplfile.add(columns[14].toString());//10
//                                        multiplfile.add(columns[17].toString());//11
//                                        multiplfile.add(columns[22].toString());//12
//                                        multiplfile.add(columns[23].toString());//13
//                                        multiplfile.add(columns[20].toString());//14
//                                        multiplfile.add(columns[21].toString());//15
//                                        multiplfile.add(columns[1].toString());//16
//                                        multiplfile.add(columns[0].toString());//17
//                                        big_Vector.add(multiplfile);
//                                        file_count++;
//                                        }
//                                       }
//                                    }else{
//                                        boolean flag= false,seondflag=false;
//                                        for(int i=0; i < big_Vector.size(); i++){
//                                            Vector curRow = (Vector)big_Vector.elementAt(i);
//                                            String comparestr = curRow.elementAt(6).toString();
//                                            int double_shift =Integer.valueOf(curRow.elementAt(0).toString());
//                                            if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
//                                                if((columns[1].toString().equals(Empid))){
//                                                  if((((comparestr.equals(columns[7].toString()))&&(curRow.elementAt(1).toString().equals(columns[18].toString()))))
//                                                          ||(curRow.elementAt(16).toString().equals(columns[1].toString()))){//curwkdate,designcode,shift,opcode
//                                                          if(shiftnumber!=0){
//                                                              if((!curRow.elementAt(0).toString().equals(columns[5].toString()))
//                                                                      &&(!(String.valueOf(double_shift)).equals(columns[5].toString())))       {
//                                                                  flag = true;
//                                                              }                                            
//                                                           }
//                                                     }
//                                                     seondflag = true;    
//                                                  }
//                                            }
//                                        }
//                                        if((!flag)&&(seondflag)){
//                                            multiplfile.add(columns[5].toString());//0
//                                            multiplfile.add(columns[18].toString());//1
//                                            multiplfile.add(columns[6].toString());//2
//                                            multiplfile.add(columns[6].toString());//3
//                                            multiplfile.add(columns[6].toString());//4
//                                            multiplfile.add(columns[6].toString());//5
//                                            multiplfile.add(columns[7].toString());//6
//                                            multiplfile.add(columns[12].toString());//7
//                                            multiplfile.add(columns[15].toString());//8
//                                            multiplfile.add(columns[25].toString());//9
//                                            multiplfile.add(columns[14].toString());//10
//                                            multiplfile.add(columns[17].toString());//11
//                                            multiplfile.add(columns[22].toString());//12
//                                            multiplfile.add(columns[23].toString());//13
//                                            multiplfile.add(columns[20].toString());//14
//                                            multiplfile.add(columns[21].toString());//15
//                                            multiplfile.add(columns[1].toString());//16
//                                            multiplfile.add(columns[0].toString());//17
//                                            big_Vector.add(multiplfile);
//                                        }
//                                    }
//                             store_date = orginaldate;
//                        }
//                    }
//                     firstrow++;
//                }
//             br.close();
//          }
//              
//       } catch (Exception ex){
//            System.out.println(ex);
//       }
//       return big_Vector;
//     }
     
     public Vector Edit_previousdata(String directory,java.sql.Date StartDate, java.sql.Date EndDate,String Empid,String shift){
          Vector big_Vector=new Vector();
          Vector orderbyseq = new Vector();
          Vector copy_big_Vector=new Vector();
          int shiftnumber=0;
          if(shift.equals("%"))
              shiftnumber=0;
          else
              shiftnumber=Integer.parseInt(shift);
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    int get_shiftnumber = Integer.parseInt(columns[5].toString());
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                              if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                if(columns[1].toString().equals(Empid)){
                                        multiplfile.add(columns[5].toString());//0 shift
                                        multiplfile.add(columns[18].toString());//1 stnid
                                        multiplfile.add(columns[6].toString());//2 prodid
                                        multiplfile.add(columns[6].toString());//3
                                        multiplfile.add(columns[6].toString());//4
                                        multiplfile.add(columns[6].toString());//5
                                        multiplfile.add(columns[7].toString());//6 opcode
                                        multiplfile.add(columns[12].toString());//7 pcnt
                                        multiplfile.add(columns[15].toString());//8 bundlecnt
                                        multiplfile.add(columns[25].toString());//9  workdur
                                        multiplfile.add(columns[14].toString());//10 pcrate
                                        multiplfile.add(columns[17].toString());//11  sam
                                        multiplfile.add(columns[22].toString());//12 normalrate
                                        multiplfile.add(columns[23].toString());//13 otrate
                                        multiplfile.add(columns[20].toString());//14 percentdev
                                        multiplfile.add(columns[21].toString());//15 dailybonus
                                        multiplfile.add(" ");//16 instead of ewkid
                                        multiplfile.add(columns[0].toString());//17---16new curwkdate
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                        }
                                       }
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(6).toString();
                                            int double_shift =Integer.valueOf(curRow.elementAt(0).toString());
                                            if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)||(shiftnumber==0)){
                                                if((columns[1].toString().equals(Empid))){
                                                  if((((comparestr.equals(columns[7].toString()))&&(curRow.elementAt(1).toString().equals(columns[18].toString()))))
//                                                          ||(curRow.elementAt(16).toString().equals(columns[0].toString()))){//curwkdate,designcode,shift,opcode
                                                              ||(curRow.elementAt(2).toString().equals(columns[6].toString()))){//curwkdate,designcode,shift,opcode   change
                                                          if(shiftnumber!=0){
                                                              if((!curRow.elementAt(0).toString().equals(columns[5].toString()))
                                                                      &&(!(String.valueOf(double_shift)).equals(columns[5].toString())))       {
                                                                  flag = true;
                                                              }                                            
                                                           }
                                                     }
                                                     seondflag = true;    
                                                  }
                                            }
                                        }
                                        if((!flag)&&(seondflag)){
                                            multiplfile.add(columns[5].toString());//0
                                            multiplfile.add(columns[18].toString());//1
                                            multiplfile.add(columns[6].toString());//2
                                            multiplfile.add(columns[6].toString());//3
                                            multiplfile.add(columns[6].toString());//4
                                            multiplfile.add(columns[6].toString());//5
                                            multiplfile.add(columns[7].toString());//6
                                            multiplfile.add(columns[12].toString());//7
                                            multiplfile.add(columns[15].toString());//8
                                            multiplfile.add(columns[25].toString());//9
                                            multiplfile.add(columns[14].toString());//10
                                            multiplfile.add(columns[17].toString());//11
                                            multiplfile.add(columns[22].toString());//12
                                            multiplfile.add(columns[23].toString());//13
                                            multiplfile.add(columns[20].toString());//14
                                            multiplfile.add(columns[21].toString());//15
                                            multiplfile.add(" ");//16 instead of ewkid
                                            multiplfile.add(columns[0].toString());//17-----16new
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }
              
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
    
     
     public void Extra_Edit_bonus(String path2, String path3,String path4, String path5,String path6,String ewlogID,String bonus){
        try{
            String path,path1,path_two;
             path = opendir("D:\\",path2, path3, path4, path5);
             String fName=path4+path5+path6+".txt";
             path_two = path+"\\"+path4+path5+path6+"Bonus.bsr";
             path1 = path+"\\"+path4+path5+path6+"Bonus.txt";
             path = path+"\\"+fName;
             File setupFile = new File(path);
             File setupFile2 = new File(path1);
             String newLine = new String();
             if(setupFile.exists()){
             FileWriter fw     = new FileWriter(path1);
             BufferedWriter bw =  new BufferedWriter(fw);
             FileWriter fw_change     = new FileWriter(path_two);
             BufferedWriter bw_change =  new BufferedWriter(fw_change);
             FileReader fr     = new FileReader(path);
             BufferedReader br = new BufferedReader(fr);
             int count=0;
             while ((newLine = br.readLine()) != null) {
                 //newLine = newLine.replace("\"", "");
                 String[] columns = newLine.split(",",-1);
                //first write the column header
                 for(int j=0; j < columns.length; j++){
                        if(j==(columns.length-1)){
                            bw.write(columns[j].toString()+"");
                            bw.newLine();
                            bw_change.write(columns[j].toString()+"");
                            bw_change.newLine();
                        } else{
                            if((j==21)&&(columns[0].toString().equals(ewlogID))&&(count!=0)){
                                    bw.write(bonus+",");
                                    bw_change.write(bonus+",");
                            }else{
                                bw.write(columns[j].toString()+",");
                                bw_change.write(columns[j].toString()+",");
                            }
                        }
                 }
                 count++;
                 bw.flush();
                bw_change.flush();
             }
            br.close();
            bw.close();
            bw_change.close();
            if(setupFile.delete()){
                    System.out.println("sucess");
                    setupFile2.renameTo(setupFile);
              }else{
                System.err.println(
                    "I cannot find '" + setupFile + "' ('" + setupFile.getAbsolutePath() + "')");

              }
            }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
     public void Extra_Edit_del(String path2, String path3,String path4, String path5,String path6,String prodId,String opCode,String empId,String shift){
        try{
             String path,path1,path_two;
             path = opendir("D:\\",path2, path3, path4, path5);
             String fName=path4+path5+path6+".txt";
             path_two = path+"\\"+path4+path5+path6+"del.bsr";
             path1 = path+"\\"+path4+path5+path6+"del.txt";
             path = path+"\\"+fName;
             
             File setupFile = new File(path);
             File setupFile2 = new File(path1);
             String newLine = new String();
             if(setupFile.exists()){
             FileWriter fw     = new FileWriter(path1);
             BufferedWriter bw =  new BufferedWriter(fw);
             FileWriter fw_change     = new FileWriter(path_two);
             BufferedWriter bw_change =  new BufferedWriter(fw_change);
             FileReader fr     = new FileReader(path);
             BufferedReader br = new BufferedReader(fr);
             int count=0;
             while ((newLine = br.readLine()) != null) {
                 //newLine = newLine.replace("\"", "");
                 String[] columns = newLine.split(",",-1);
                //first write the column header
                 for(int j=0; j < columns.length; j++){
                 //if((!columns[0].toString().equals(ewlogID))){
                    // if((!columns[1].toString().equals(empId)) && (!columns[6].toString().equals(prodId)) && (!columns[7].toString().equals(opCode)) && (!columns[5].toString().equals(shift)) ){    
                     if(!((columns[1].toString().equals(empId)) && (columns[6].toString().equals(prodId)) && (columns[7].toString().equals(opCode)) && (columns[5].toString().equals(shift))) ){      
                         if(j==(columns.length-1)){
                            bw.write(columns[j].toString()+"");
                            bw.newLine();
                            bw_change.write(columns[j].toString()+"");
                            bw_change.newLine();
                        } else{   
                                bw.write(columns[j].toString()+",");
                                bw_change.write(columns[j].toString()+",");
                            }
                        }
                 }
                 count++;
                 bw.flush();
                bw_change.flush();
            //add original data to exportData
             }
            br.close();
            bw.close();
            bw_change.close();
             if(setupFile.delete()){
                    System.out.println("sucess");
                    setupFile2.renameTo(setupFile);
              }else{
                System.err.println(
                    "I cannot find '" + setupFile + "' ('" + setupFile.getAbsolutePath() + "')");

              }
            }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
     
     public Vector Edit_previous_timesel(String directory,String directory_,java.sql.Date StartDate, java.sql.Date EndDate,String Empid,String shift,String prodID,String opCode){
          Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[8].toString());
                    orginaldate = columns[8].toString();
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                                if((columns[1].toString().equals(Empid))&&(shift.equals(columns[13].toString()))){
                                    multiplfile.add(columns[9].toString());//0
                                    big_Vector.add(multiplfile);
                                    file_count++;
                                }
                            }else{
                                java.util.Date date_=new java.util.Date(), compr_date=new java.util.Date();
                                date_ = (java.util.Date) formatter.parse(columns[9].toString());
                                String str_compare ="";
                                for(int i=0; i < big_Vector.size(); i++){
                                    Vector curRow = (Vector)big_Vector.elementAt(i);
                                    compr_date = (java.util.Date) formatter.parse(curRow.elementAt(0).toString());
                                     if((columns[1].toString().equals(Empid))&&(shift.equals(columns[13].toString()))){
                                            if(compr_date.getTime()<date_.getTime())
                                                  str_compare = curRow.elementAt(0).toString();
                                            else
                                                  str_compare = columns[9].toString();
                                             multiplfile.add(str_compare);
                                             big_Vector.setElementAt(multiplfile, i); 
                                        }  
                                     }                                        
                            }
                             store_date = orginaldate;
                        }
                    }
                 firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
         
       //prev_ewl
       try{
             File setupFile = new File(directory_);
             String newLine = new String();
             SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[0].toString());
                    orginaldate = columns[0].toString();
                    Vector multiplfile = new Vector();
                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                           calVar1.add(Calendar.DATE, 1);
                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                            if(file_count==0){
                                if((columns[1].toString().equals(Empid))&&(shift.equals(columns[5].toString()))&&(prodID.equals(columns[6].toString())) && (opCode.equals(columns[7].toString()))){
                                    for(int i=0; i < big_Vector.size(); i++){
                                      Vector curRow = (Vector)big_Vector.elementAt(i);
                                      multiplfile.add(curRow.elementAt(0).toString());
                                      multiplfile.add(columns[11].toString());//0
                                      big_Vector.setElementAt(multiplfile, 0);
                                    }
                                    file_count++;
                                    }
                                }else{
                                    java.util.Date date_=new java.util.Date(), compr_date=new java.util.Date();
                                    date_ = (java.util.Date) formatter.parse(columns[11].toString());
                                    String str_compare ="";
                                    for(int i=0; i < big_Vector.size(); i++){
                                        Vector curRow = (Vector)big_Vector.elementAt(i);
                                        compr_date = (java.util.Date) formatter.parse(curRow.elementAt(1).toString());
                                         if((columns[1].toString().equals(Empid))&&(shift.equals(columns[5].toString())) &&(prodID.equals(columns[6].toString())) && (opCode.equals(columns[7].toString()))){
                                                if(compr_date.getTime()<date_.getTime())
                                                      str_compare = columns[11].toString();
                                                else
                                                      str_compare = curRow.elementAt(1).toString();
                                                 multiplfile.add(curRow.elementAt(0).toString());
                                                 multiplfile.add(str_compare);
                                                 big_Vector.setElementAt(multiplfile, i); 
                                            }  
                                         }                                        
                                }
                             store_date = orginaldate;
                        }
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }   
//         //prev_ewl
//       try{
//             File setupFile = new File(directory_);
//             String newLine = new String();
//             SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//             int file_count=0,firstrow=0;
//             if(setupFile.exists()){
//                 FileReader fr     = new FileReader(setupFile);
//                 BufferedReader br = new BufferedReader(fr);
//                 calVar1.setTime(StartDate);
//                  String store_date="",orginaldate="";
//                while((newLine=br.readLine())!=null){
//                    //newLine = newLine.replace("\"", "");
//                    String[] columns = newLine.split(",");
//                    if(firstrow>0){
//                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[1].toString());
//                    orginaldate = columns[1].toString();
//                    Vector multiplfile = new Vector();
//                   if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
//                           calVar1.add(Calendar.DATE, 1);
//                        if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
//                            if(file_count==0){
//                                if((columns[2].toString().equals(Empid))&&(shift.equals(columns[6].toString()))&&(EwkLog.equals(columns[0].toString()))){
//                                    for(int i=0; i < big_Vector.size(); i++){
//                                      Vector curRow = (Vector)big_Vector.elementAt(i);
//                                      multiplfile.add(curRow.elementAt(0).toString());
//                                      multiplfile.add(columns[12].toString());//0
//                                      big_Vector.setElementAt(multiplfile, 0);
//                                    }
//                                    file_count++;
//                                    }
//                                }else{
//                                    java.util.Date date_=new java.util.Date(), compr_date=new java.util.Date();
//                                    date_ = (java.util.Date) formatter.parse(columns[12].toString());
//                                    String str_compare ="";
//                                    for(int i=0; i < big_Vector.size(); i++){
//                                        Vector curRow = (Vector)big_Vector.elementAt(i);
//                                        compr_date = (java.util.Date) formatter.parse(curRow.elementAt(1).toString());
//                                         if((columns[1].toString().equals(Empid))&&(shift.equals(columns[6].toString()))&&(EwkLog.equals(columns[0].toString()))){
//                                                if(compr_date.getTime()<date_.getTime())
//                                                      str_compare = columns[12].toString();
//                                                else
//                                                      str_compare = curRow.elementAt(1).toString();
//                                                 multiplfile.add(curRow.elementAt(0).toString());
//                                                 multiplfile.add(str_compare);
//                                                 big_Vector.setElementAt(multiplfile, i); 
//                                            }  
//                                         }                                        
//                                }
//                             store_date = orginaldate;
//                        }
//                    }
//                     firstrow++;
//                }
//             br.close();
//          }
//       } catch (Exception ex){
//            System.out.println(ex);
//       }
       return big_Vector;
     }
     
     public void Extra_Edit_pcs(String path2, String path3,String path4, String path5,String path6,String ewlogID, String Pcs, 
             String Pcs_rate, String SAM, String SWKTime, String EndWKTime, String WKDuration, String N_Rate, String O_Rate, 
             String Skill_rate,String BundleCnt,String prodID,String opCode,String shift,String empID){
        try{
            String path,path1,path_two;
             path = opendir("D:\\",path2, path3, path4, path5);
             String fName=path4+path5+path6+".txt";
             path_two = path+"\\"+path4+path5+path6+"Pcs.bsr";
             path1 = path+"\\"+path4+path5+path6+"Pcs.txt";
             path = path+"\\"+fName;
             File setupFile = new File(path);
             File setupFile2 = new File(path1);
             String newLine = new String();
             if(setupFile.exists()){
             FileWriter fw     = new FileWriter(path1);
             BufferedWriter bw =  new BufferedWriter(fw);
             FileWriter fw_change     = new FileWriter(path_two);
             BufferedWriter bw_change =  new BufferedWriter(fw_change);
             FileReader fr     = new FileReader(path);
             BufferedReader br = new BufferedReader(fr);
             int count=0;
             while ((newLine = br.readLine()) != null) {
                 //newLine = newLine.replace("\"", "");
                 String[] columns = newLine.split(",",-1);
                //first write the column header
                 for(int j=0; j < columns.length; j++){
                        if(j==(columns.length-1)){
                            bw.write(columns[j].toString()+"");
                            bw.newLine();
                            bw_change.write(columns[j].toString()+"");
                            bw_change.newLine();
                        } else{
//                            if((columns[0].toString().equals(ewlogID))&&(count!=0)){
                            if((columns[1].toString().equals(empID))&&(shift.equals(columns[5].toString()))&&(prodID.equals(columns[6].toString())) && (opCode.equals(columns[7].toString())) &&(count!=0)){
                               if(j==12){
                               // if(j==13){ //12
                                    bw.write(Pcs+",");
                                    bw_change.write(Pcs+",");
                               }else if(j==14){
                                    bw.write(Pcs_rate+",");
                                    bw_change.write(Pcs_rate+",");
                               }else if(j==17){
                                    bw.write(SAM+",");
                                    bw_change.write(SAM+",");
                               }else if(j==10){ //10     
                               //}else if(j==11){ //10
                                    bw.write(SWKTime+",");
                                    bw_change.write(SWKTime+",");
                               //}else if(j==12){ //11      
                               }else if(j==11){ //11
                                    bw.write(EndWKTime+",");
                                    bw_change.write(EndWKTime+",");
                               }else if(j==25){
                                    bw.write(WKDuration+",");
                                    bw_change.write(WKDuration+",");
                               }else if(j==22){
                                    bw.write(N_Rate+",");
                                    bw_change.write(N_Rate+",");
                               }else if(j==23){
                                    bw.write(O_Rate+",");
                                    bw_change.write(O_Rate+",");
                               }else if(j==20){
                                    bw.write(Skill_rate+",");
                                    bw_change.write(Skill_rate+",");
                               }else if(j==26){
                                    bw.write("Y"+",");
                                    bw_change.write("Y"+",");
                               }else if(j==15){
                                    bw.write(BundleCnt+",");
                                    bw_change.write(BundleCnt+",");
                               }else{
                                   bw.write(columns[j].toString()+",");
                                   bw_change.write(columns[j].toString()+",");
                               }
                            }else{
                                bw.write(columns[j].toString()+",");
                                bw_change.write(columns[j].toString()+",");
                            }
                        }
                 }
                 count++;
                 bw.flush();
                 bw_change.flush();
            //add original data to exportData
            }
            br.close();
            bw.close();
            bw_change.close();
              if(setupFile.delete()){
                    System.out.println("sucess");
                    setupFile2.renameTo(setupFile);
              }else{
                System.err.println(
                    "I cannot find '" + setupFile + "' ('" + setupFile.getAbsolutePath() + "')");
              }
            }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
     
      public void Extra_Edit_NewRecord(String path2, String path3,String path4, String path5,String path6,Vector add_Vec){
        try{
            String path,path1,path_two;
             path = opendir("D:\\",path2, path3, path4, path5);
             String fName=path4+path5+path6+".txt";
             path_two = path+"\\"+path4+path5+path6+"Add.bsr";
             path1 = path+"\\"+path4+path5+path6+"Add.txt";
             path = path+"\\"+fName;
             File setupFile = new File(path);
             File setupFile2 = new File(path1);
             String newLine = new String();
             if(setupFile.exists()){
             FileWriter fw     = new FileWriter(path1);
             BufferedWriter bw =  new BufferedWriter(fw);
             FileWriter fw_change     = new FileWriter(path_two);
             BufferedWriter bw_change =  new BufferedWriter(fw_change);
             FileReader fr     = new FileReader(path);
             BufferedReader br = new BufferedReader(fr);
             int count=0;
             while ((newLine = br.readLine()) != null) {
                 //newLine = newLine.replace("\"", "");
                 String[] columns = newLine.split(",",-1);
                //first write the column header
                 for(int j=0; j < columns.length; j++){
                        if(j==(columns.length-1)){
                            bw.write(columns[j].toString()+"");
                            bw.newLine();
                            bw_change.write(columns[j].toString()+"");
                            bw_change.newLine();
                        } else{
                            bw.write(columns[j].toString()+",");
                            bw_change.write(columns[j].toString()+",");
                        }
                 }
                 count++;
                 bw.flush();
                 bw_change.flush();
            //add original data to exportData
             }
             //add new Record in here
            for(int i=0; i < add_Vec.size(); i++){
                int lastIndex = add_Vec.size()-1;
                    if(i==lastIndex){
                        bw.write(add_Vec.elementAt(i).toString()+"");
                        bw.newLine();
                        bw_change.write(add_Vec.elementAt(i).toString()+"");
                        bw_change.newLine();
                    } else{
                        bw.write(add_Vec.elementAt(i).toString()+",");
                        bw_change.write(add_Vec.elementAt(i).toString()+",");
                    }
                bw.flush();
                bw_change.flush();
            }
            br.close();
            bw.close();
            bw_change.close();
              if(setupFile.delete()){
                    System.out.println("sucess");
                    setupFile2.renameTo(setupFile);
              }else{
                System.err.println(
                    "I cannot find '" + setupFile + "' ('" + setupFile.getAbsolutePath() + "')");

              }
            }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
     //QCMOREPORT
     //sel3table
     //directory-->D:\SMARTMRT\QC    //DIRECTORY1 \2014\M-09\mltiple
     public Vector QCMOREPORT(String directory,String directory1,java.util.Date StartDate, java.util.Date EndDate){
          Vector big_Vector=new Vector();
          int countindex =1;
         try{
             String path = directory+"\\QCREPAIRREC\\"+directory1;
             File setupFile = new File(path);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[18].toString());
                    orginaldate = columns[18].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                    multiplfile.add(countindex);
                                    multiplfile.add(columns[4].toString());
                                    multiplfile.add(columns[5].toString());
                                    multiplfile.add(columns[6].toString());
                                    multiplfile.add(columns[7].toString());
                                    big_Vector.add(multiplfile);
                                    file_count++;
                                    countindex++;
                                    }else{
                                        boolean flag= false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(1).toString();
                                             if((comparestr.equals(columns[4].toString()))&&(curRow.elementAt(2).toString().equals(columns[5].toString()))
                                              &&(curRow.elementAt(3).toString().equals(columns[6].toString())) &&(curRow.elementAt(4).toString().equals(columns[7].toString()))){
                                                     flag = true;
                                             }
                                        }
                                        if((!flag)){
                                           multiplfile.add(countindex);
                                           multiplfile.add(columns[4].toString());
                                           multiplfile.add(columns[5].toString());
                                           multiplfile.add(columns[6].toString());
                                           multiplfile.add(columns[7].toString());
                                           big_Vector.add(multiplfile);
                                           countindex++;
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
        try{
             String path = directory+"\\QCREJECTMATREC\\"+directory1;
             File setupFile = new File(path);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                  while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[16].toString());
                    orginaldate = columns[16].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if((file_count==0)&&(big_Vector.size()<1)){
                                        multiplfile.add(countindex);
                                        multiplfile.add(columns[2].toString());
                                        multiplfile.add(columns[3].toString());
                                        multiplfile.add(columns[4].toString());
                                        multiplfile.add(columns[5].toString());
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                        countindex++;
                                    }else{
                                        boolean flag= false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(1).toString();
                                             if((comparestr.equals(columns[2].toString()))&&(curRow.elementAt(2).toString().equals(columns[3].toString()))
                                              &&(curRow.elementAt(3).toString().equals(columns[4].toString())) &&(curRow.elementAt(4).toString().equals(columns[5].toString()))){
                                                     flag = true;
                                             }
                                        }
                                        if((!flag)){
                                           multiplfile.add(countindex);
                                           multiplfile.add(columns[3].toString());
                                           multiplfile.add(columns[4].toString());
                                           multiplfile.add(columns[5].toString());
                                           multiplfile.add(columns[6].toString());
                                           big_Vector.add(multiplfile);
                                           countindex++;
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
              
       } catch (Exception ex){
            System.out.println(ex);
       }
        
       try{
             String path = directory+"\\QCREJECTWREC\\"+directory1;
             File setupFile = new File(path);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[20].toString());
                    orginaldate = columns[20].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                  if((file_count==0)&&(big_Vector.size()<1)){
                                        multiplfile.add(countindex);
                                        multiplfile.add(columns[4].toString());
                                        multiplfile.add(columns[5].toString());
                                        multiplfile.add(columns[6].toString());
                                        multiplfile.add(columns[7].toString());
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                        countindex++;
                                    }else{
                                        boolean flag= false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(1).toString();
                                             if((comparestr.equals(columns[4].toString()))&&(curRow.elementAt(2).toString().equals(columns[5].toString()))
                                              &&(curRow.elementAt(3).toString().equals(columns[6].toString())) &&(curRow.elementAt(4).toString().equals(columns[7].toString()))){
                                                     flag = true;
                                             }
                                        }
                                        if((!flag)){
                                           multiplfile.add(countindex);
                                           multiplfile.add(columns[4].toString());
                                           multiplfile.add(columns[5].toString());
                                           multiplfile.add(columns[6].toString());
                                           multiplfile.add(columns[7].toString());
                                           big_Vector.add(multiplfile);
                                           countindex++;
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
   }
   //REPAIR 
   public Vector QCMOreportrepair(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String mono,String designcode,String color, String size){
          Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[18].toString());
                    orginaldate = columns[18].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if((file_count==0)&&(columns[4].toString().equals(mono))&&(columns[5].toString().equals(designcode))
                                         &&(columns[6].toString().equals(color))&&(columns[7].toString()).equals(size)){
                                        multiplfile.add(columns[8].toString());//0
                                        multiplfile.add(columns[9].toString());//1
                                        multiplfile.add(columns[2].toString());//2
                                        multiplfile.add(columns[2].toString());//3
                                        multiplfile.add(columns[19].toString());//4
                                        multiplfile.add(columns[4].toString());//5
                                        multiplfile.add(columns[5].toString());//6
                                        multiplfile.add(columns[6].toString());//7
                                        multiplfile.add(columns[7].toString());//8
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString();
                                             if((curRow.elementAt(5).toString().equals(columns[4].toString()))&&(curRow.elementAt(6).toString().equals(columns[5].toString()))
                                              &&(curRow.elementAt(7).toString().equals(columns[6].toString())) &&(curRow.elementAt(8).toString().equals(columns[7].toString()))){
                                                 if((comparestr.equals(columns[8].toString()))&&(curRow.elementAt(2).toString().equals(columns[2].toString()))
                                                    &&(curRow.elementAt(1).toString().equals(columns[9].toString()))){
                                                        multiplfile.add(columns[8].toString());//0
                                                        multiplfile.add(columns[9].toString());//1
                                                        multiplfile.add(columns[2].toString());//2
                                                        multiplfile.add(columns[2].toString());//3
                                                        multiplfile.add(Integer.parseInt(curRow.elementAt(4).toString())+Integer.parseInt(columns[19].toString()));//4
                                                        multiplfile.add(columns[4].toString());//5
                                                        multiplfile.add(columns[5].toString());//6
                                                        multiplfile.add(columns[6].toString());//7
                                                        multiplfile.add(columns[7].toString());//8
                                                        big_Vector.setElementAt(multiplfile, i);
                                                        flag = true;
                                                 }
                                                 seondflag=true;
                                             }
                                        }
                                        if((!flag)&&(seondflag)){
                                           multiplfile.add(columns[8].toString());//0
                                           multiplfile.add(columns[9].toString());//1
                                           multiplfile.add(columns[2].toString());//2
                                           multiplfile.add(columns[2].toString());//3
                                           multiplfile.add(columns[19].toString());//4
                                           multiplfile.add(columns[4].toString());//5
                                           multiplfile.add(columns[5].toString());//6
                                           multiplfile.add(columns[6].toString());//7
                                           multiplfile.add(columns[7].toString());//8
                                           big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
   }
   
   //REJECTMAT
   public Vector QCMOreportrejectmat(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String mono,String designcode,String color, String size){
          Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[16].toString());
                    orginaldate = columns[16].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if((file_count==0)&&(columns[2].toString().equals(mono))&&(columns[3].toString().equals(designcode))
                                         &&(columns[4].toString().equals(color))&&(columns[5].toString()).equals(size)){
                                        multiplfile.add(columns[14].toString());//0
                                        multiplfile.add(columns[15].toString());//1
                                        multiplfile.add(columns[8].toString());//2
                                        multiplfile.add(columns[9].toString());//3
                                        multiplfile.add(columns[17].toString());//4
                                        multiplfile.add(columns[2].toString());//5
                                        multiplfile.add(columns[3].toString());//6
                                        multiplfile.add(columns[4].toString());//7
                                        multiplfile.add(columns[5].toString());//8
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString();
                                             if((curRow.elementAt(5).toString().equals(columns[2].toString()))&&(curRow.elementAt(6).toString().equals(columns[3].toString()))
                                              &&(curRow.elementAt(7).toString().equals(columns[4].toString())) &&(curRow.elementAt(8).toString().equals(columns[5].toString()))){
                                                 if((comparestr.equals(columns[14].toString()))&&(curRow.elementAt(1).toString().equals(columns[15].toString()))
                                                    &&(curRow.elementAt(2).toString().equals(columns[8].toString()))&&(curRow.elementAt(3).toString().equals(columns[9].toString()))){
                                                        multiplfile.add(columns[14].toString());//0
                                                        multiplfile.add(columns[15].toString());//1
                                                        multiplfile.add(columns[8].toString());//2
                                                        multiplfile.add(columns[9].toString());//3
                                                        multiplfile.add(Integer.parseInt(curRow.elementAt(4).toString())+Integer.parseInt(columns[17].toString()));//4
                                                        multiplfile.add(columns[2].toString());//5
                                                        multiplfile.add(columns[3].toString());//6
                                                        multiplfile.add(columns[4].toString());//7
                                                        multiplfile.add(columns[5].toString());//8
                                                        big_Vector.setElementAt(multiplfile, i);
                                                        flag = true;
                                                 }
                                                 seondflag=true;
                                             }
                                        }
                                        if((!flag)&&(seondflag)){
                                           multiplfile.add(columns[14].toString());//0
                                           multiplfile.add(columns[15].toString());//1
                                           multiplfile.add(columns[8].toString());//2
                                           multiplfile.add(columns[9].toString());//3
                                           multiplfile.add(columns[17].toString());//4
                                           multiplfile.add(columns[2].toString());//5
                                           multiplfile.add(columns[3].toString());//6
                                           multiplfile.add(columns[4].toString());//7
                                           multiplfile.add(columns[5].toString());//8
                                           big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
              
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
   }
   //Rejectw
    public Vector QCMOreportrejectw(String directory,java.util.Date StartDate, java.util.Date EndDate,
           String mono,String designcode,String color, String size){
          Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[20].toString());
                    orginaldate = columns[20].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if((file_count==0)&&(columns[4].toString().equals(mono))&&(columns[5].toString().equals(designcode))
                                         &&(columns[6].toString().equals(color))&&(columns[7].toString()).equals(size)){
                                        multiplfile.add(columns[2].toString());//0
                                        multiplfile.add(columns[2].toString());//1
                                        multiplfile.add(columns[18].toString());//2
                                        multiplfile.add(columns[19].toString());//3
                                        multiplfile.add(columns[8].toString());//4
                                        multiplfile.add(columns[9].toString());//5
                                        multiplfile.add(columns[12].toString());//6
                                        multiplfile.add(columns[13].toString());//7
                                        multiplfile.add(columns[21].toString());//8
                                        multiplfile.add(columns[4].toString());//9
                                        multiplfile.add(columns[5].toString());//10
                                        multiplfile.add(columns[6].toString());//11
                                        multiplfile.add(columns[7].toString());//12
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString();
                                             if((curRow.elementAt(9).toString().equals(columns[4].toString()))&&(curRow.elementAt(10).toString().equals(columns[5].toString()))
                                              &&(curRow.elementAt(11).toString().equals(columns[6].toString())) &&(curRow.elementAt(12).toString().equals(columns[7].toString()))){
                                                 if((comparestr.equals(columns[2].toString()))&&(curRow.elementAt(2).toString().equals(columns[18].toString()))
                                                    &&(curRow.elementAt(3).toString().equals(columns[19].toString()))&&(curRow.elementAt(4).toString().equals(columns[8].toString()))
                                                         &&(curRow.elementAt(5).toString().equals(columns[9].toString()))&&(curRow.elementAt(6).toString().equals(columns[12].toString()))
                                                         &&(curRow.elementAt(7).toString().equals(columns[13].toString()))){
                                                        multiplfile.add(columns[2].toString());//0
                                                        multiplfile.add(columns[2].toString());//1
                                                        multiplfile.add(columns[18].toString());//2
                                                        multiplfile.add(columns[19].toString());//3
                                                        multiplfile.add(columns[8].toString());//4
                                                        multiplfile.add(columns[9].toString());//5
                                                        multiplfile.add(columns[12].toString());//6
                                                        multiplfile.add(columns[13].toString());//7
                                                        multiplfile.add(Integer.parseInt(curRow.elementAt(8).toString())+Integer.parseInt(columns[21].toString()));//8
                                                        multiplfile.add(columns[4].toString());//9
                                                        multiplfile.add(columns[5].toString());//10
                                                        multiplfile.add(columns[6].toString());//11
                                                        multiplfile.add(columns[7].toString());//12
                                                        big_Vector.setElementAt(multiplfile, i);
                                                        flag = true;
                                                 }
                                                 seondflag=true;
                                             }
                                        }
                                        if((!flag)&&(seondflag)){
                                            multiplfile.add(columns[2].toString());//0
                                            multiplfile.add(columns[2].toString());//1
                                            multiplfile.add(columns[18].toString());//2
                                            multiplfile.add(columns[19].toString());//3
                                            multiplfile.add(columns[8].toString());//4
                                            multiplfile.add(columns[9].toString());//5
                                            multiplfile.add(columns[12].toString());//6
                                            multiplfile.add(columns[13].toString());//7
                                            multiplfile.add(columns[21].toString());//8
                                            multiplfile.add(columns[4].toString());//9
                                            multiplfile.add(columns[5].toString());//10
                                            multiplfile.add(columns[6].toString());//11
                                            multiplfile.add(columns[7].toString());//12
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
   }
    
    //QCEMPREPORT
   public Vector QCEMPREPORT(String directory,String directory1,java.util.Date StartDate, java.util.Date EndDate){
          Vector big_Vector=new Vector();
          int countindex =1;
         try{
             String path = directory+"\\QCREPAIRREC\\"+directory1;
             File setupFile = new File(path);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[18].toString());
                    orginaldate = columns[18].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if(file_count==0){
                                    multiplfile.add(countindex);
                                    multiplfile.add(columns[2].toString());
                                    multiplfile.add(columns[2].toString());
                                    big_Vector.add(multiplfile);
                                    file_count++;
                                    countindex++;
                                    }else{
                                        boolean flag= false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(1).toString();
                                             if(comparestr.equals(columns[2].toString())){
                                                     flag = true;
                                             }
                                        }
                                        if((!flag)){
                                           multiplfile.add(countindex);
                                           multiplfile.add(columns[2].toString());
                                           multiplfile.add(columns[2].toString());
                                           big_Vector.add(multiplfile);
                                           countindex++;
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       try{
             String path = directory+"\\QCREJECTWREC\\"+directory1;
             File setupFile = new File(path);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[20].toString());
                    orginaldate = columns[20].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                  if((file_count==0)&&(big_Vector.size()<1)){
                                        multiplfile.add(countindex);
                                        multiplfile.add(columns[2].toString());
                                        multiplfile.add(columns[2].toString());
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                        countindex++;
                                    }else{
                                        boolean flag= false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(1).toString();
                                             if(comparestr.equals(columns[2].toString())){
                                                     flag = true;
                                             }
                                        }
                                        if((!flag)){
                                           multiplfile.add(countindex);
                                           multiplfile.add(columns[2].toString());
                                           multiplfile.add(columns[2].toString());
                                           big_Vector.add(multiplfile);
                                           countindex++;
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
   }
   //QCEMPREPAIR
   public Vector QCEMPreportrepair(String directory,java.util.Date StartDate, java.util.Date EndDate,
       String EMPID){
       Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                  String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[18].toString());
                    orginaldate = columns[18].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 //if((get_shiftnumber==(shiftnumber*100))||(get_shiftnumber==shiftnumber)){
                                 if((file_count==0)&&(columns[2].toString().equals(EMPID))){
                                        multiplfile.add(columns[4].toString());//0
                                        multiplfile.add(columns[5].toString());//1
                                        multiplfile.add(columns[6].toString());//2
                                        multiplfile.add(columns[7].toString());//3
                                        multiplfile.add(columns[8].toString());//4
                                        multiplfile.add(columns[9].toString());//5
                                        multiplfile.add(columns[1].toString());//6
                                        multiplfile.add(columns[19].toString());//7
                                        multiplfile.add(columns[2].toString());//8
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                    }else{
                                        boolean flag= false;/*,seondflag=false*/;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(8).toString();
                                           if((comparestr.equals(columns[2].toString()))&&(columns[2].toString().equals(EMPID))){
                                                        flag = true;
                                             }
                                        }
                                        if((flag)/*&&(seondflag)*/){
                                            multiplfile.add(columns[4].toString());//0
                                            multiplfile.add(columns[5].toString());//1
                                            multiplfile.add(columns[6].toString());//2
                                            multiplfile.add(columns[7].toString());//3
                                            multiplfile.add(columns[8].toString());//4
                                            multiplfile.add(columns[9].toString());//5
                                            multiplfile.add(columns[1].toString());//6
                                            multiplfile.add(columns[19].toString());//7
                                            multiplfile.add(columns[2].toString());//8
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
              
       } catch (Exception ex){
            System.out.println(ex);
       }
        
       return big_Vector;
   }
   //Rejectw
    public Vector QCEMPreportrejectw(String directory,java.util.Date StartDate, java.util.Date EndDate,
          String  EMPID){
          Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                 calVar1.setTime(StartDate);
                 String store_date="",orginaldate="";
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                    java.util.Date selcurkwdate = simpleDateFormat.parse(columns[20].toString());
                    orginaldate = columns[20].toString();
                    Vector multiplfile = new Vector();
                        if((!orginaldate.equals(store_date))&&(!store_date.equals("")))
                                calVar1.add(Calendar.DATE, 1);
                             if((calVar1.getTime().before(EndDate))&&(selcurkwdate.equals(calVar1.getTime()))){
                                 if((file_count==0)&&(columns[2].toString().equals(EMPID))){
                                        multiplfile.add(columns[4].toString());//0
                                        multiplfile.add(columns[5].toString());//1
                                        multiplfile.add(columns[6].toString());//2
                                        multiplfile.add(columns[7].toString());//3
                                        multiplfile.add(columns[18].toString());//4
                                        multiplfile.add(columns[19].toString());//5
                                        multiplfile.add(columns[8].toString());//6
                                        multiplfile.add(columns[9].toString());//7
                                        multiplfile.add(columns[12].toString());//8
                                        multiplfile.add(columns[13].toString());//9
                                        multiplfile.add(columns[21].toString());//10
                                        multiplfile.add(columns[2].toString());//11
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                    }else{
                                        boolean flag= false,seondflag=false;
                                        for(int i=0; i < big_Vector.size(); i++){
                                            Vector curRow = (Vector)big_Vector.elementAt(i);
                                            String comparestr = curRow.elementAt(0).toString();
                                             if((columns[2].toString().equals(EMPID))&&(curRow.elementAt(11).toString().equals(columns[2].toString()))){
                                                 if((curRow.elementAt(0).toString().equals(columns[4].toString()))&&(curRow.elementAt(1).toString().equals(columns[5].toString()))
                                                         &&(curRow.elementAt(2).toString().equals(columns[6].toString())) &&(curRow.elementAt(3).toString().equals(columns[7].toString()))
                                                         &&(curRow.elementAt(4).toString().equals(columns[18].toString()))&&(curRow.elementAt(5).toString().equals(columns[19].toString()))
                                                         &&(curRow.elementAt(6).toString().equals(columns[8].toString()))&&(curRow.elementAt(7).toString().equals(columns[9].toString()))
                                                         &&(curRow.elementAt(8).toString().equals(columns[12].toString()))&&(curRow.elementAt(9).toString().equals(columns[13].toString()))
                                                         ){
                                                        multiplfile.add(columns[4].toString());//0
                                                        multiplfile.add(columns[5].toString());//1
                                                        multiplfile.add(columns[6].toString());//2
                                                        multiplfile.add(columns[7].toString());//3
                                                        multiplfile.add(columns[18].toString());//4
                                                        multiplfile.add(columns[19].toString());//5
                                                        multiplfile.add(columns[8].toString());//6
                                                        multiplfile.add(columns[9].toString());//7
                                                        multiplfile.add(columns[12].toString());//8
                                                        multiplfile.add(columns[13].toString());//9
                                                        multiplfile.add(Integer.parseInt(curRow.elementAt(10).toString())+Integer.parseInt(columns[21].toString()));//10
                                                        multiplfile.add(columns[2].toString());//11
                                                        big_Vector.setElementAt(multiplfile, i);
                                                        flag = true;
                                                 }
                                                 seondflag=true;
                                             }
                                        }
                                        if((!flag)&&(seondflag)){
                                            multiplfile.add(columns[4].toString());//0
                                            multiplfile.add(columns[5].toString());//1
                                            multiplfile.add(columns[6].toString());//2
                                            multiplfile.add(columns[7].toString());//3
                                            multiplfile.add(columns[18].toString());//4
                                            multiplfile.add(columns[19].toString());//5
                                            multiplfile.add(columns[8].toString());//6
                                            multiplfile.add(columns[9].toString());//7
                                            multiplfile.add(columns[12].toString());//8
                                            multiplfile.add(columns[13].toString());//9
                                            multiplfile.add(columns[21].toString());//10
                                            multiplfile.add(columns[2].toString());//11
                                            big_Vector.add(multiplfile);
                                        }
                                    }
                             store_date = orginaldate;
                             }//endofdate
                    }
                     firstrow++;
                }
             br.close();
          }
              
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
   }
   
    public void clearfile_multiple(String directory,String path){
         try{
             String logFileName =directory ;//opendir("D:\\",path2, path3, path4, path5);
             String fName=path;
             logFileName = logFileName+"\\"+fName;
             File logFile = new File(logFileName);
            logFile.delete();
       } catch (Exception ex){
            System.out.println(ex);
       }
     }
    
    //MOProduction Report
    public void Report_payroll_multiple(String directory){
      try{
        File f = new File(directory);
        File[] files  = f.listFiles();
        FileWriter fw     = new FileWriter(directory+"SMC_Report_Payroll_multiple.txt",true);
        BufferedWriter bw =  new BufferedWriter(fw);
        int bigcount=0;
        if(files != null)
            for(int i=0; i < files.length; i++)
            {
                File file = files[i];
                if(file.isDirectory())
                {   
                   File month = new File(files[i].toString());
                   File[] month_file_list  = month.listFiles();
                   for(int j=0; j<month_file_list.length;j++){
                       File month_file = month_file_list[j];
                       if(month_file.isDirectory()){
                            File daily = new File(month_file.toString());
                            File[] daily_file_list  = daily.listFiles();
                            for(int k=0; k < daily_file_list.length;k++ ){
                                File daily_file = new File(daily_file_list[k].toString());
                                String fileName = daily_file.getName();
                                if(fileName.equals("R_multiple.txt")){
                                    continue;
                                }
                                String newLine = new String();
                                if(daily_file.exists()){
                                    FileReader fr     = new FileReader(daily_file_list[k].toString());
                                    BufferedReader import_line = new BufferedReader(fr);
                                    int dailycount=0;
                                    while((newLine=import_line.readLine())!=null){
                                        //newLine = newLine.replace("\"", "");
                                        String[] columns = newLine.split(",",-1);
                                        {
                                            if(bigcount==0){
                                                int lastIndex = columns.length-1;
                                                for(int l=0; l < columns.length; l++){
                                                    if(l==lastIndex){
                                                        bw.write(columns[l].toString()+"");
                                                        bw.newLine();
                                                    } else{
                                                        bw.write(columns[l].toString()+",");
                                                    }
                                                 } 
                                                bigcount++;
                                                dailycount++;
                                            }else{
                                                if(dailycount!=0){
                                                    int lastIndex = columns.length-1;
                                                    for(int l=0; l < columns.length; l++){
                                                        if(l==lastIndex){
                                                            bw.write(columns[l].toString()+"");
                                                            bw.newLine();
                                                        } else{
                                                            bw.write(columns[l].toString()+",");
                                                        }
                                                     } 
                                                }
                                                dailycount++;
                                            }
                                        }
                                        bw.flush();    
                                    }
                                    import_line.close();
                                }
                            }
                       }
                   }
                }
             }
        bw.close();
      }catch (Exception ex){
            System.out.println(ex);
       }
}
 
public void Report_NowDuration_multiple(String directory){
      try{
        File f = new File(directory);
        File[] files  = f.listFiles();
        FileWriter fw     = new FileWriter(directory+"SMC_NowDuration_multiple.txt",true);
        BufferedWriter bw =  new BufferedWriter(fw);
        int bigcount=0;
        if(files != null)
            for(int i=0; i < files.length; i++)
            {
                File file = files[i];
                if(file.isDirectory())
                {   
                   File month = new File(files[i].toString());
                   File[] month_file_list  = month.listFiles();
                   for(int j=0; j<month_file_list.length;j++){
                       File month_file = month_file_list[j];
                       if(month_file.isDirectory()){
                            File daily = new File(month_file.toString());
                            File[] daily_file_list  = daily.listFiles();
                            for(int k=0; k < daily_file_list.length;k++ ){
                                File daily_file = new File(daily_file_list[k].toString());
                                String fileName = daily_file.getName();
                                if(fileName.equals("R_multiple.txt")){
                                    continue;
                                }
                                String newLine = new String();
                                if(daily_file.exists()){
                                    FileReader fr     = new FileReader(daily_file_list[k].toString());
                                    BufferedReader import_line = new BufferedReader(fr);
                                    int dailycount=0;
                                    while((newLine=import_line.readLine())!=null){
                                        //newLine = newLine.replace("\"", "");
                                        String[] columns = newLine.split(",",-1);
                                        {
                                            if(bigcount==0){
                                                int lastIndex = columns.length-1;
                                                for(int l=0; l < columns.length; l++){
                                                    if(l==lastIndex){
                                                        bw.write(columns[l].toString()+"");
                                                        bw.newLine();
                                                    } else{
                                                        bw.write(columns[l].toString()+",");
                                                    }
                                                 } 
                                                bigcount++;
                                                dailycount++;
                                            }else{
                                                if(dailycount!=0){
                                                    int lastIndex = columns.length-1;
                                                    for(int l=0; l < columns.length; l++){
                                                        if(l==lastIndex){
                                                            bw.write(columns[l].toString()+"");
                                                            bw.newLine();
                                                        } else{
                                                            bw.write(columns[l].toString()+",");
                                                        }
                                                     } 
                                                }
                                                dailycount++;
                                            }
                                        }
                                        bw.flush();    
                                    }
                                    import_line.close();
                                }
                            }
                       }
                   }
                }
             }
        bw.close();
      }catch (Exception ex){
            System.out.println(ex);
       }
} 
    
 public Vector GetProductionDateByMono(String directory,String mono,String opCode) 
 {
       Vector getCSVData = new Vector();
       
       //int prodLine=0; if(prLine.equals("All"))prodLine=0;else prodLine=Integer.parseInt(prLine.trim());
       try
       {
         File setupFile = new File(directory);
         String newLine = new String();
         
         int file_count=0,firstrow=0;
         
         if(setupFile.exists())
         {
             FileReader fr = new FileReader(setupFile);
             BufferedReader br = new BufferedReader(fr);

             while((newLine=br.readLine())!=null)
             {
                //newLine = newLine.replace("\"", "");
                String[] columns = newLine.split(",",-1);
                Vector csvDataRow = new Vector();

                if(firstrow>0)
                {
                    //int get_LineNo = Integer.parseInt(columns[7].trim());
                    String getMoNo = columns[27].trim();
                    String getOpCode = columns[7].trim();
//                    if(get_LineNo==prodLine || prodLine == 0)
//                    {
                        if(getMoNo.equals(mono.trim()) && getOpCode.equals(opCode.trim()))
                        {
                            getCSVData.add(columns[10].toString());//starttime
//                            getCSVData.add(columns[0].toString());//curwkdt //Fiza 181225 commented
                           //csvDataRow.add(columns[3].toString());//SAM
                           //csvDataRow.add(columns[2].toString());//Piece Rate
                           //getCSVData.add(csvDataRow);
                        }
                   // }
                }
                firstrow++;
             }
         }
       }
       catch (Exception ex){
          System.out.println(ex);
       }
       return getCSVData;
 }    
    //MOProductionReport
 public Vector MOProdReport(String directory,String prodid,String opcode)
 {
         Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             
             int file_count=0,firstrow=0;
             String chk_second="CURWKDATE";
             int count_chk_second=0;
             
             if(setupFile.exists())
             {
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);
                
                while((newLine=br.readLine())!=null)
                {
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(chk_second.equals(columns[0].toString()))
                        count_chk_second++;
                    if(count_chk_second>=2)
                        break;
                    if(firstrow>0)
                    {
                        Vector multiplfile = new Vector();
                        if(file_count==0)
                        {
                            if(((columns[6].toString().equals(prodid)))&&((columns[7].toString().equals(opcode))))
                            {
                                multiplfile.add(columns[6].toString());//0 prodid
                                multiplfile.add(columns[12].toString());//1 pccnt
                                big_Vector.add(multiplfile);
                                file_count++;
                            }
                        }
                        else
                        {
                            for(int i=0; i < big_Vector.size(); i++){
                                Vector curRow = (Vector)big_Vector.elementAt(i);
                                String comparestr = curRow.elementAt(0).toString(); //prodid
                                if((comparestr.equals(columns[6].toString()))&&(columns[7].toString().equals(opcode))&&(columns[6].toString().equals(prodid))){
                                    multiplfile.add(comparestr);//0 prodid
                                    multiplfile.add(Integer.parseInt(curRow.elementAt(1).toString())+Integer.parseInt(columns[12].toString()));//1
                                    big_Vector.setElementAt(multiplfile,i);
                                 }
                            }
                        }
                    }
                     firstrow++;
                 }
                
                 br.close();
              }  
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
    //Skillmultiplefile
    public void skill_multiple(String directory){
      try{
        File f = new File(directory);
        File[] files  = f.listFiles();
        FileWriter fw     = new FileWriter(directory+"SMC_Skill_multiple.txt",true);
        BufferedWriter bw =  new BufferedWriter(fw);
        int bigcount=0;int countnor = 0;
        int yearcount=0,mthcount=0;
        if(files != null)
            
            for(int i=0; i < files.length-1; i++)
            {       
                    File file = files[i];
                    if(file.isDirectory())
                    {  
                        if(i == (files.length-2)){
                            File month = new File(files[i].toString());
                            File[] month_file_list  = month.listFiles();
                            for(int j=0; j<month_file_list.length;j++){
                                mthcount=month_file_list.length;
                                mthcount = month_file_list.length-3;
                                if(mthcount < 1){
                                    mthcount=12+mthcount;//12mth per year 
                                    yearcount=files.length-3;//start from 0 and last year
                                }else if(j==0){
                                    yearcount=files.length-2;//start from 0
                                }
                            }
                      }
                    }
             }
            for(int i=0; i < files.length; i++)
            {
                    File file = files[i];
                    if(file.isDirectory())
                    {   
                       File month = new File(files[i].toString());
                       File[] month_file_list  = month.listFiles();
                       for(int j=0; j<month_file_list.length;j++){
                           File month_file = month_file_list[j];
                           if(month_file.isDirectory()){
                              // if(i==yearcount)
                                File daily = new File(month_file.toString());
                                File[] daily_file_list  = daily.listFiles();
                                for(int k=0; k < daily_file_list.length;k++ ){
                                    File daily_file = new File(daily_file_list[k].toString());
                                    String newLine = new String();
                                    if(daily_file.exists()){
                                        FileReader fr     = new FileReader(daily_file_list[k].toString());
                                        BufferedReader import_line = new BufferedReader(fr);
                                        int dailycount=0;
                                        while((newLine=import_line.readLine())!=null){
                                            //newLine = newLine.replace("\"", "");
                                            String[] columns = newLine.split(",",-1);
                                            {
                                                if(bigcount==0){
                                                     if((i==yearcount)&&(yearcount!=0)){
                                                        if(j==mthcount){
                                                            int lastIndex = columns.length-1;
                                                            for(int l=0; l < columns.length; l++){
                                                                if(l==lastIndex){
                                                                    bw.write(columns[l].toString()+"");
                                                                    bw.newLine();
                                                                } else{
                                                                    bw.write(columns[l].toString()+",");
                                                                }
                                                             } 
                                                            bigcount++;
                                                        }
                                                    }else if ((i> yearcount)){
                                                        int lastIndex = columns.length-1;
                                                            for(int l=0; l < columns.length; l++){
                                                                if(l==lastIndex){
                                                                    bw.write(columns[l].toString()+"");
                                                                    bw.newLine();
                                                                } else{
                                                                    bw.write(columns[l].toString()+",");
                                                                }
                                                             } 
                                                            bigcount++;
                                                    }else if(yearcount==0){
                                                       if(j==(month_file_list.length-4)){
                                                            int lastIndex = columns.length-1;
                                                            for(int l=0; l < columns.length; l++){
                                                                if(l==lastIndex){
                                                                    bw.write(columns[l].toString()+"");
                                                                    bw.newLine();
                                                                } else{
                                                                    bw.write(columns[l].toString()+",");
                                                                }
                                                             } 
                                                            bigcount++;
                                                        }
                                                    }
                                                }else{
                                                    if(dailycount!=0){
                                                      if((i==yearcount)&&(yearcount!=0)){
                                                         if(j==mthcount){
                                                            int lastIndex = columns.length-1;
                                                            for(int l=0; l < columns.length; l++){
                                                                if(l==lastIndex){
                                                                    bw.write(columns[l].toString()+"");
                                                                    bw.newLine();
                                                                } else{
                                                                    bw.write(columns[l].toString()+",");
                                                                }
                                                            } 
                                                         }
                                                      }else if (i> yearcount){
                                                          int lastIndex = columns.length-1;
                                                            for(int l=0; l < columns.length; l++){
                                                                if(l==lastIndex){
                                                                    bw.write(columns[l].toString()+"");
                                                                    bw.newLine();
                                                                } else{
                                                                    bw.write(columns[l].toString()+",");
                                                                }
                                                            } 
                                                      }else if(yearcount==0){
                                                       if(j==(month_file_list.length-4)){
                                                           int lastIndex = columns.length-1;
                                                            for(int l=0; l < columns.length; l++){
                                                                if(l==lastIndex){
                                                                    bw.write(columns[l].toString()+"");
                                                                    bw.newLine();
                                                                } else{
                                                                    bw.write(columns[l].toString()+",");
                                                                }
                                                            } 
                                                        }
                                                      }
                                                    }//dailycount!=0
                                                    dailycount++;
                                                }
                                            }
                                            bw.flush();    
                                        }
                                        import_line.close();
                                    }
                                }
                           }//mth directory is exist
                       }
                    }
             }
        bw.close();
      }catch (Exception ex){
            System.out.println(ex);
       }
}
    //skillbyempid
    public Vector SkillbyEMPID(String directory,String Empid){
          Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                        Vector multiplfile = new Vector();
                        if(file_count==0){
                            if((columns[1].toString().equals(Empid))){
                                        multiplfile.add(columns[1].toString());//0
                                        multiplfile.add(columns[7].toString());//1
                                        multiplfile.add(columns[0].toString());//2
                                        multiplfile.add(columns[0].toString());//3
                                        multiplfile.add(columns[12].toString());//4
                                        multiplfile.add(columns[25].toString());//5
                                        multiplfile.add(columns[17].toString());//6
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                   }
                                }else{
                                    boolean flag= false,seondflag=false;
                                    java.util.Date date_=new java.util.Date(), min_compr_date=new java.util.Date(),max_compr_date=new java.util.Date();
                                    date_ = (java.util.Date) formatter.parse(columns[0].toString());
                                    String mini_str_compare ="",max_str_compare="";
                                    String SAM="";
                                    for(int i=0; i < big_Vector.size(); i++){
                                        Vector curRow = (Vector)big_Vector.elementAt(i);
                                        min_compr_date = (java.util.Date) formatter.parse(curRow.elementAt(2).toString());
                                        max_compr_date = (java.util.Date) formatter.parse(curRow.elementAt(3).toString());
                                         if((columns[1].toString().equals(curRow.elementAt(0).toString()))&&(Empid.equals(curRow.elementAt(0).toString()))){//empid
                                            if((columns[7].toString().equals(curRow.elementAt(1).toString()))){//opcode
                                                if(min_compr_date.getTime()<date_.getTime())
                                                      mini_str_compare = columns[0].toString();
                                                else
                                                      mini_str_compare = curRow.elementAt(2).toString();
                                                if(max_compr_date.getTime()>date_.getTime())
                                                      max_str_compare = columns[0].toString();
                                                else
                                                      max_str_compare = curRow.elementAt(3).toString();
                                                if((Float.parseFloat(curRow.elementAt(6).toString())) < Float.parseFloat(columns[17].toString()))
                                                    SAM = curRow.elementAt(6).toString();
                                                else
                                                    SAM = columns[17].toString();
                                                multiplfile.add(curRow.elementAt(0).toString());//0
                                                multiplfile.add(curRow.elementAt(1).toString());//1
                                                multiplfile.add(mini_str_compare);//2
                                                multiplfile.add(max_str_compare);//3
                                                multiplfile.add(Integer.parseInt(curRow.elementAt(4).toString())+Integer.parseInt(columns[12].toString()));//4
                                                multiplfile.add(Integer.parseInt(curRow.elementAt(5).toString())+Integer.parseInt(columns[25].toString()));//5
                                                multiplfile.add(SAM);//6
                                                big_Vector.setElementAt(multiplfile, i); //
                                                flag = true;
                                               }
                                              seondflag=true;
                                            }
                                        }
                                    if((!flag)&&(seondflag)){
                                        multiplfile.add(columns[1].toString());//0
                                        multiplfile.add(columns[7].toString());//1
                                        multiplfile.add(columns[0].toString());//2
                                        multiplfile.add(columns[0].toString());//3
                                        multiplfile.add(columns[12].toString());//4
                                        multiplfile.add(columns[25].toString());//5
                                        multiplfile.add(columns[17].toString());//6
                                        big_Vector.add(multiplfile);
                                    }
                                }
                            }
                     firstrow++;
                }
             br.close();
          }  
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
    
    public Vector SkillbyOPCODE(String directory,String Opcode){
         Vector big_Vector=new Vector();
         try{
             File setupFile = new File(directory);
             String newLine = new String();
             SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
             int file_count=0,firstrow=0;
             if(setupFile.exists()){
                 FileReader fr     = new FileReader(setupFile);
                 BufferedReader br = new BufferedReader(fr);
                while((newLine=br.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    if(firstrow>0){
                        Vector multiplfile = new Vector();
                        if(file_count==0){
                                    if((columns[7].toString().equals(Opcode))){
                                        multiplfile.add(columns[7].toString());//0
                                        multiplfile.add(columns[1].toString());//1
                                        multiplfile.add(columns[0].toString());//2
                                        multiplfile.add(columns[0].toString());//3
                                        multiplfile.add(columns[12].toString());//4
                                        multiplfile.add(columns[25].toString());//5
                                        multiplfile.add(columns[17].toString());//6
                                        big_Vector.add(multiplfile);
                                        file_count++;
                                    }
                                }else{
                                    boolean flag= false,seondflag=false;
                                    java.util.Date date_=new java.util.Date(), min_compr_date=new java.util.Date(),max_compr_date=new java.util.Date();
                                    date_ = (java.util.Date) formatter.parse(columns[0].toString());
                                    String mini_str_compare ="",max_str_compare="";
                                    String SAM="";
                                    for(int i=0; i < big_Vector.size(); i++){
                                        Vector curRow = (Vector)big_Vector.elementAt(i);
                                        min_compr_date = (java.util.Date) formatter.parse(curRow.elementAt(2).toString());
                                        max_compr_date = (java.util.Date) formatter.parse(curRow.elementAt(3).toString());
                                        
                                          if((columns[7].toString().equals(curRow.elementAt(0).toString()))&&(curRow.elementAt(0).toString().equals(Opcode))){//opcode
                                             if((columns[1].toString().equals(curRow.elementAt(1).toString()))){//empid
                                                if(min_compr_date.getTime()<date_.getTime())
                                                      mini_str_compare = columns[0].toString();
                                                else
                                                      mini_str_compare = curRow.elementAt(2).toString();
                                                if(max_compr_date.getTime()>date_.getTime())
                                                      max_str_compare = columns[0].toString();
                                                else
                                                      max_str_compare = curRow.elementAt(3).toString();
                                                if((Float.parseFloat(curRow.elementAt(6).toString())) < Float.parseFloat(columns[17].toString()))
                                                    SAM = curRow.elementAt(6).toString();
                                                else
                                                    SAM = columns[17].toString();
                                                multiplfile.add(curRow.elementAt(0).toString());//0
                                                multiplfile.add(curRow.elementAt(1).toString());//1
                                                multiplfile.add(mini_str_compare);//2
                                                multiplfile.add(max_str_compare);//3
                                                multiplfile.add(Integer.parseInt(curRow.elementAt(4).toString())+Integer.parseInt(columns[12].toString()));//4
                                                multiplfile.add(Integer.parseInt(curRow.elementAt(5).toString())+Integer.parseInt(columns[25].toString()));//5
                                                multiplfile.add(SAM);//6
                                                 big_Vector.setElementAt(multiplfile, i); //
                                                 flag = true;
                                               }
                                             seondflag=true;
                                            }
                                        }
                                    if((!flag)&&(seondflag)){
                                        multiplfile.add(columns[7].toString());//0
                                        multiplfile.add(columns[1].toString());//1
                                        multiplfile.add(columns[0].toString());//2
                                        multiplfile.add(columns[0].toString());//3
                                        multiplfile.add(columns[12].toString());//4
                                        multiplfile.add(columns[25].toString());//5
                                        multiplfile.add(columns[17].toString());//6
                                        big_Vector.add(multiplfile);
                                    }
                                }
                            }
                     firstrow++;
                }
             br.close();
          }  
       } catch (Exception ex){
            System.out.println(ex);
       }
       return big_Vector;
     }
    
      public void testing(){
         try{
             File setupFile = new File("D:\\????.dat");
             String newLine = new String();
             String logFileName = baseExportDirLoc+"/testing1.txt";
             File logFile = new File(logFileName);
             FileWriter fw     = new FileWriter(logFile);
             BufferedWriter bw =  new BufferedWriter(fw);
             if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader import_line = new BufferedReader(fr);
                while((newLine=import_line.readLine())!=null){
                    //newLine = newLine.replace("\"", "");
                    String[] columns = newLine.split(",",-1);
                    readGlobalExportPath();
                    if(baseExportDirLoc.endsWith("/") || baseExportDirLoc.endsWith("\\")){
                        int newSize = baseExportDirLoc.length() - 1;
                        baseExportDirLoc = baseExportDirLoc.substring(0,newSize);
                    }
                //create new file if it doesn't exist
                if(!logFile.exists()){
                    try{
                        if(!logFile.createNewFile()){
                            System.out.println("Error creating new Log file!");}
                    } catch (IOException ex){
                        System.out.println(ex);}
                }
                //first write the column header
                int lastIndex = columns.length-1;
                for(int i=0; i < columns.length; i++){
                    if(i==lastIndex){
                        bw.write(HextoString(columns[i].toString())+"");
                        bw.newLine();
                    } else{
                        bw.write(HextoString(columns[i].toString())+",");
                    }
                 }  
                 bw.flush(); 
               }
             bw.close();
          }
       } catch (Exception ex){
            System.out.println(ex);
       }
     }
      public void Process_importmaincode(){
         try{
            psmaincode_check=BTrek.getMasterDB().getPreStat(maincode_check);
            psmaincode_import_insert=BTrek.getMasterDB().getPreStat(maincode_import_insert);
            psmaincode_import_update=BTrek.getMasterDB().getPreStat(maincode_import_update);
            
             File setupFile = new File(browsetxt.getText());
             String newLine = new String();
             
             if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader import_line = new BufferedReader(fr);
                    int count=0;
                    while((newLine=import_line.readLine())!=null){
                        //newLine = newLine.replace("\"", "");
                        String[] columns = newLine.split(",",-1);
                           if(count>0){
                               String maincode = "";
                               psmaincode_check.setString(1, columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                               ResultSet rs=psmaincode_check.executeQuery();
                               while(rs.next()){
                                   maincode= rs.getString("MAINCODE");
                               }rs.close();
                               if(maincode.equals("")){
                                     psmaincode_import_insert.setString(1,columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                                     psmaincode_import_insert.setString(2,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                      BTrek.getDB().preQueryToUpdateDB(psmaincode_import_insert);
                               }else{
                                      psmaincode_import_update.setString(1,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                      psmaincode_import_update.setString(2,maincode);//.substring(1, columns[2].toString().length()-1));
                                      
                                      BTrek.getMasterDB().preQueryToUpdateDB(psmaincode_import_update);//add new data
                               }
                            }//end count
                        count++;
                    }
                    BTrek.getMainCode().displayMain();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
     
      public void Process_import(String import_check, String str_insert,String str_update,PreparedStatement psstr_check, 
              PreparedStatement psimport_insert, PreparedStatement psimport_update){
         try{
            psstr_check=BTrek.getMasterDB().getPreStat(import_check);
            psimport_insert=BTrek.getMasterDB().getPreStat(str_insert);
            psimport_update=BTrek.getMasterDB().getPreStat(str_update);
            
             File setupFile = new File(browsetxt.getText());
             String newLine = new String();
             
             if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader import_line = new BufferedReader(fr);
                    int count=0;
                    while((newLine=import_line.readLine())!=null){
                        //newLine = newLine.replace("\"", "");
                        String[] columns = newLine.split(",",-1);
                           if(count>0){
                               String import_ID = "";
                               psstr_check.setString(1, columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                               Vector getdataVec = BTrek.getMasterDB().preQueryToVector(psstr_check);
//                               ResultSet rs=psstr_check.executeQuery();
//                               while(rs.next()){
//                                   import_ID= rs.getString("SETID");
//                               }rs.close();
                               
                               if(getdataVec.size()==0){
                                     psimport_insert.setString(1,columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                                     psimport_insert.setString(2,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                     BTrek.getDB().preQueryToUpdateDB(psimport_insert);
                               }else{
                                      import_ID=getdataVec.elementAt(0).toString();
                                      psimport_update.setString(1,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                      psimport_update.setString(2,import_ID);//.substring(1, columns[2].toString().length()-1));
                                      BTrek.getMasterDB().preQueryToUpdateDB(psimport_update);//add new data
                               }
                            }//end count
                        count++;
                    }
                   // BTrek.getSetDB().displaySet();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
      }
      
      public void Process_importSetDB(){
         try{
            psSetDB_check=BTrek.getMasterDB().getPreStat(setDB_check);
            psSetDB_import_insert=BTrek.getMasterDB().getPreStat(setDB_import_insert);
            psSetDB_import_update=BTrek.getMasterDB().getPreStat(setDB_import_update);
            
             File setupFile = new File(browsetxt.getText());
             String newLine = new String();
             
             if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader import_line = new BufferedReader(fr);
                    int count=0;
                    while((newLine=import_line.readLine())!=null){
                        //newLine = newLine.replace("\"", "");
                        String[] columns = newLine.split(",",-1);
                           if(count>0){
                               String setID = "";
                               psSetDB_check.setString(1, columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                               ResultSet rs=psSetDB_check.executeQuery();
                               while(rs.next()){
                                   setID= rs.getString("SETID");
                               }rs.close();
                               if(setID.equals("")){
                                     psSetDB_import_insert.setString(1,columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                                     psSetDB_import_insert.setString(2,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                     BTrek.getDB().preQueryToUpdateDB(psSetDB_import_insert);
                               }else{
                                      psSetDB_import_update.setString(1,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                      psSetDB_import_update.setString(2,setID);//.substring(1, columns[2].toString().length()-1));
                                      
                                      BTrek.getMasterDB().preQueryToUpdateDB(psSetDB_import_update);//add new data
                               }
                            }//end count
                        count++;
                    }
                    BTrek.getSetDB().displaySet();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
      }
      
      public void Process_importSetSize(){
         try{
            psSetSize_check=BTrek.getMasterDB().getPreStat(setSize_check);
            psSetSize_import_insert=BTrek.getMasterDB().getPreStat(setSize_import_insert);
            psSetSize_import_update=BTrek.getMasterDB().getPreStat(setSize_import_update);
            
             File setupFile = new File(browsetxt.getText());
             String newLine = new String();
             
             if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader import_line = new BufferedReader(fr);
                    int count=0;
                    while((newLine=import_line.readLine())!=null){
                        //newLine = newLine.replace("\"", "");
                        String[] columns = newLine.split(",",-1);
                           if(count>0){
                               String setSize = "";
                               psSetSize_check.setString(1, columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                               ResultSet rs=psSetSize_check.executeQuery();
                               while(rs.next()){
                                   setSize= rs.getString("SETSIZE");
                               }rs.close();
                               if(setSize.equals("")){
                                     psSetSize_import_insert.setString(1,columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                                     psSetSize_import_insert.setString(2,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                      BTrek.getDB().preQueryToUpdateDB(psSetSize_import_insert);
                               }else{
                                      psSetSize_import_update.setString(1,columns[1].toString());//.substring(1, columns[1].toString().length()-1));
                                      psSetSize_import_update.setString(2,setSize);//.substring(1, columns[2].toString().length()-1));
                                      
                                      BTrek.getMasterDB().preQueryToUpdateDB(psSetSize_import_update);//add new data
                               }
                            }//end count
                        count++;
                    }
                    BTrek.getSetSize().displaySet();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
      }
     //*************************MACHINECODE DATA*****************************//
      static public void Machinecode_colname(){
        ExpColName_machinecode=new Vector();
        ExpColName_machinecode.add(BTrek.getRBString("MCDBMachCode"));
        ExpColName_machinecode.add(BTrek.getRBString("MCDBBrand"));
        ExpColName_machinecode.add(BTrek.getRBString("MCDBModel"));
        ExpColName_machinecode.add(BTrek.getRBString("MCDBAttach1"));
        ExpColName_machinecode.add(BTrek.getRBString("MCDBAttach2"));
        ExpColName_machinecode.add(BTrek.getRBString("MCDBQtty"));
      }
      public void Process_importmachinecode(){
         try{
            psmachinecode_check=BTrek.getMasterDB().getPreStat(machinecode_check);
            psmachinecode_import_insert=BTrek.getMasterDB().getPreStat(machinecode_import_insert);
            psmachinecode_import_update=BTrek.getMasterDB().getPreStat(machinecode_import_update);
            File setupFile = new File(browsetxt.getText());
            String newLine = new String();
                if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader import_line = new BufferedReader(fr);
                    int count=0;
                    while((newLine=import_line.readLine())!=null){
                        //newLine = newLine.replace("\"", "");
                        String[] columns = newLine.split(",",-1);
                           if(count>0){
                               String machinecode = "";
                               psmachinecode_check.setString(1, columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                               ResultSet rs=psmachinecode_check.executeQuery();
                               while(rs.next()){
                                   machinecode= rs.getString("MACHINECODE");
                               }rs.close();
                               if(machinecode.equals("")){
                                     psmachinecode_import_insert.setString(1,columns[0].toString());
                                     psmachinecode_import_insert.setString(2,columns[1].toString());
                                     psmachinecode_import_insert.setString(3,columns[2].toString());
                                     psmachinecode_import_insert.setString(4,columns[3].toString());
                                     psmachinecode_import_insert.setString(5,"");
                                     psmachinecode_import_insert.setString(6,columns[4].toString());
                                     psmachinecode_import_insert.setString(7,"");
                                     psmachinecode_import_insert.setString(8,columns[5].toString());
                                     psmachinecode_import_insert.setString(9,"0");
                                     BTrek.getDB().preQueryToUpdateDB(psmachinecode_import_insert);
//                                      
                               }else{
                                     psmachinecode_import_update.setString(1,columns[1].toString());
                                     psmachinecode_import_update.setString(2,columns[2].toString());
                                     psmachinecode_import_update.setString(3,columns[3].toString());
                                     psmachinecode_import_update.setString(4,columns[4].toString());
                                     psmachinecode_import_update.setString(5,columns[5].toString());
                                     psmachinecode_import_update.setString(6,machinecode);
                                      BTrek.getMasterDB().preQueryToUpdateDB(psmachinecode_import_update);//add new data
                               }
                            }//end count
                        count++;
                    }
                    BTrek.getMachineCode().displayMachineCode();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
      
      //*************************OPERATIONCODE DATA*****************************//
       static public void operationcode_colname(){
        ExpColName_operationcode=new Vector();
        ExpColName_operationcode.add(BTrek.getRBString("TCODBMainCode"));
        ExpColName_operationcode.add(BTrek.getRBString("TCODBSubCode"));
        ExpColName_operationcode.add(BTrek.getRBString("TCODBDesc"));
        ExpColName_operationcode.add(BTrek.getRBString("TCODBPcsRate"));
        ExpColName_operationcode.add(BTrek.getRBString("TCODBSAM"));
        ExpColName_operationcode.add(BTrek.getRBString("TCODBMachCode"));
      }
       public void Process_importoperationcode(){
         try{
             File setupFile = new File(browsetxt.getText());
             String newLine = new String();
             
                if(setupFile.exists()){
                    FileReader fr     = new FileReader(setupFile);
                    BufferedReader import_line = new BufferedReader(fr);
                    int count=0;
                    while((newLine=import_line.readLine())!=null){
                        //newLine = newLine.replace("\"", "");
                        String[] columns = newLine.split(",",-1);
                       
                           if(count>0){
                               if(importcode.equals("4")){
                                    String operationcode = "";
                                    String com_operationcode=columns[0].toString()+columns[1].toString();
                                    psoperationcode_check=BTrek.getMasterDB().getPreStat(operationcode_check);
                                    psoperationcode_import_insert=BTrek.getMasterDB().getPreStat(operationcode_import_insert);
                                    psoperationcode_import_update=BTrek.getMasterDB().getPreStat(operationcode_import_update);
                                    psoperationcode_check.setString(1, com_operationcode);//.substring(1,columns[0].toString().length()-1));
                                    ResultSet rs=psoperationcode_check.executeQuery();
                                    while(rs.next()){
                                        operationcode= rs.getString("OPCODE");
                                    }rs.close();
                                    if(operationcode.equals("")){
                                          psoperationcode_import_insert.setString(1,com_operationcode);
                                          psoperationcode_import_insert.setString(2,columns[0].toString());
                                          psoperationcode_import_insert.setString(3,columns[1].toString());
                                          psoperationcode_import_insert.setString(4,columns[2].toString());
                                          psoperationcode_import_insert.setString(5,columns[3].toString());
                                          psoperationcode_import_insert.setString(6,columns[4].toString());
                                          if(columns.length>5)
                                              psoperationcode_import_insert.setString(7,columns[5].toString());
                                          else
                                              psoperationcode_import_insert.setString(7,"");
                                          BTrek.getDB().preQueryToUpdateDB(psoperationcode_import_insert);
                                    }else{
                                          psoperationcode_import_update.setString(1,columns[0].toString());
                                          psoperationcode_import_update.setString(2,columns[1].toString());
                                          psoperationcode_import_update.setString(3,columns[2].toString());
                                          psoperationcode_import_update.setString(4,columns[3].toString());
                                          psoperationcode_import_update.setString(5,columns[4].toString());
                                          if(columns.length>5)
                                             psoperationcode_import_update.setString(6,columns[5].toString());
                                          else
                                              psoperationcode_import_update.setString(6,"");
                                          psoperationcode_import_update.setString(7,operationcode);
                                           BTrek.getMasterDB().preQueryToUpdateDB(psoperationcode_import_update);//add new data
                                    }
                                }else if(importcode.equals("5")){ //designcode
                                    String designcode = "";
                                    java.util.Date todaydate = new java.util.Date();
                                    String date=DTFormatter.format(todaydate.getTime());
                                    psdesigncode_check=BTrek.getMasterDB().getPreStat(designcode_check);
                                    psdesigncode_import_insert=BTrek.getMasterDB().getPreStat(designcode_import_insert);
                                    psdesigncode_import_update=BTrek.getMasterDB().getPreStat(designcode_import_update);
                                    psdesigncode_check.setString(1, columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                                    ResultSet rs=psdesigncode_check.executeQuery();
                                    while(rs.next()){
                                        designcode= rs.getString("DESIGNCODE");
                                    }rs.close();
                                    if(designcode.equals("")){
                                          psdesigncode_import_insert.setString(1,columns[0].toString());
                                          psdesigncode_import_insert.setString(2,columns[1].toString());
                                          psdesigncode_import_insert.setString(3,columns[2].toString());
                                          psdesigncode_import_insert.setString(4,date);
                                          psdesigncode_import_insert.setString(5,columns[3].toString());
                                          psdesigncode_import_insert.setString(6,columns[4].toString());
                                          psdesigncode_import_insert.setString(7,columns[5].toString());
                                          psdesigncode_import_insert.setString(8,columns[6].toString());
                                          psdesigncode_import_insert.setString(9,columns[7].toString());
                                          psdesigncode_import_insert.setString(10,columns[8].toString());
                                          BTrek.getDB().preQueryToUpdateDB(psdesigncode_import_insert);
                                    }else{
                                          psdesigncode_import_update.setString(1,columns[1].toString());
                                          psdesigncode_import_update.setString(2,columns[2].toString());
                                          psdesigncode_import_update.setString(3,date);
                                          psdesigncode_import_update.setString(4,columns[3].toString());
                                          psdesigncode_import_update.setString(5,columns[4].toString());
                                          psdesigncode_import_update.setString(6,columns[5].toString());
                                          psdesigncode_import_update.setString(7,columns[6].toString());
                                          psdesigncode_import_update.setString(8,columns[7].toString());
                                          psdesigncode_import_update.setString(9,columns[8].toString());
                                          psdesigncode_import_update.setString(10,columns[0].toString());
                                           BTrek.getMasterDB().preQueryToUpdateDB(psdesigncode_import_update);//add new data
                                    }
                                }else if(importcode.equals("6")){
                                        String colorcode = "";
                                        pscolorcode_check=BTrek.getMasterDB().getPreStat(colorcode_check);
                                        pscolorcode_import_insert=BTrek.getMasterDB().getPreStat(colorcode_import_insert);
                                        pscolorcode_import_update=BTrek.getMasterDB().getPreStat(colorcode_import_update);
                                        pscolorcode_check.setString(1, columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                                        ResultSet rs=pscolorcode_check.executeQuery();
                                        while(rs.next()){
                                            colorcode= rs.getString("COLOR");
                                        }rs.close();
                                        if(colorcode.equals("")){
                                              pscolorcode_import_insert.setString(1,columns[0].toString());
                                              pscolorcode_import_insert.setString(2,columns[1].toString());
                                              if(columns.length>2)
                                                    pscolorcode_import_insert.setString(3,columns[2].toString());
                                              else
                                                    pscolorcode_import_insert.setString(3,"-1");
                                              BTrek.getDB().preQueryToUpdateDB(pscolorcode_import_insert);
                                        }else{
                                              pscolorcode_import_update.setString(1,columns[1].toString());
                                              if(columns.length>2)
                                                    pscolorcode_import_update.setString(2,columns[2].toString());
                                              else
                                                    pscolorcode_import_update.setString(2,"-1");
                                              pscolorcode_import_update.setString(3,columns[0].toString());
                                               BTrek.getMasterDB().preQueryToUpdateDB(pscolorcode_import_update);//add new data
                                        }
                                    } else if(importcode.equals("7")){
                                            String sizecode = "";
                                            pssizecode_check=BTrek.getMasterDB().getPreStat(sizecode_check);
                                            pssizecode_import_insert=BTrek.getMasterDB().getPreStat(sizecode_import_insert);
                                            pssizecode_import_update=BTrek.getMasterDB().getPreStat(sizecode_import_update);
                                            pssizecode_check.setString(1, columns[0].toString());//.substring(1,columns[0].toString().length()-1));
                                            ResultSet rs=pssizecode_check.executeQuery();
                                            while(rs.next()){
                                                sizecode= rs.getString("SIZES");
                                            }rs.close();
                                            if(sizecode.equals("")){
                                                  pssizecode_import_insert.setString(1,columns[0].toString());
                                                  pssizecode_import_insert.setString(2,columns[1].toString());
                                                  BTrek.getDB().preQueryToUpdateDB(pssizecode_import_insert);
                                            }else{
                                                  pssizecode_import_update.setString(1,columns[1].toString());
                                                  pssizecode_import_update.setString(2,columns[0].toString());
                                                  BTrek.getMasterDB().preQueryToUpdateDB(pssizecode_import_update);//add new data
                                            }
                                    }
                            }//end count
                        count++;
                    }
                    if(importcode.equals("4"))
                        BTrek.getOperationCode().displayOp();
                    else if(importcode.equals("5"))
                        BTrek.getDesignCode().displayDesigncode();
                     else if(importcode.equals("6"))
                        BTrek.getColorSize().displayColor();
                     else if(importcode.equals("7"))
                         BTrek.getSize().displaySize();
                        //BTrek.getColorSize().displaySize();
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
     //*************************DESIGNCODE DATA*****************************//
        static public void designcode_colname(){
        ExpColName_designcode = new Vector();
        ExpColName_designcode.add(BTrek.getRBString("TCDDBDesignCode"));
        ExpColName_designcode.add(BTrek.getRBString("TCDDBDesc"));
        ExpColName_designcode.add(BTrek.getRBString("TCDDBCustomer"));
        ExpColName_designcode.add(BTrek.getRBString("TCDDBPicFile"));
        ExpColName_designcode.add(BTrek.getRBString("TCDDBConstructionID"));
        ExpColName_designcode.add(BTrek.getRBString("TCDDBBlendRatioID"));
        ExpColName_designcode.add(BTrek.getRBString("TCDDBLoomID"));
        ExpColName_designcode.add(BTrek.getRBString("TCDDBFinishedWidth"));
        ExpColName_designcode.add(BTrek.getRBString("TCDDBJacquardDesign"));
      }
     //*************************COLORSIZE DATA*****************************//
        static public void colorsizecode_colname(){
        ExpColName_colorcode=new Vector();
        ExpColName_colorcode.add(BTrek.getRBString("TCCSDBColor"));
        ExpColName_colorcode.add(BTrek.getRBString("TCCSDBCDesc"));
        ExpColName_colorcode.add(BTrek.getRBString("TCCSDBColor"));
        ExpColName_colorcode.add(BTrek.getRBString("CDSN"));
        ExpColName_colorcode.add(BTrek.getRBString("CProcess"));
        
        ExpColName_sizecode=new Vector();
        ExpColName_sizecode.add(BTrek.getRBString("TCCSDBSize"));
        ExpColName_sizecode.add(BTrek.getRBString("TCCSDBSDesc"));
      }
       public class MyKeyListener extends KeyAdapter
       {
            public void keyPressed(KeyEvent ke)
            {
                int key = ke.getKeyCode();
                if (key == KeyEvent.VK_ENTER) 
                {
                    okButton.doClick();
                }
            }
      }   
        
      public  boolean createpasskeyFrame()
      {
        passkeyFrame = new JFrame(BTrek.getRBString("LoginPassword")+" "+BTrek.getRBString("ImportButton"));//("Passkey for import/export");//LoginPassword,
        passkeyFrame.setResizable(false);
        passkeyFrame.toFront();
        passwdkey=new JPasswordField();
        okButton = new JButton(BTrek.getRBString("OKButton"));
        okButton.addKeyListener(new MyKeyListener());
        okButton.addActionListener(new ActionListener() {
                                           public void actionPerformed(ActionEvent evt) {
                                               try {
                                                    boolean resetFrameName=true;  
                                                   try {
                                                       pscheck_passkey = BTrek.getDB().getPreStat(check_passkey);
                                                   } catch (SQLException ex) {
                                                       Logger.getLogger(ExportImportempdata.class.getName()).log(Level.SEVERE, null, ex);
                                                   }
                                                   String rawPasswdValue = new String(passwdkey.getPassword());
                                                   String encodedPasswdValue = MD5Password.getEncodedPassword(rawPasswdValue);
                                                   try {
                                                       Vector Vector_passwd=BTrek.getDB().preQueryToVector(pscheck_passkey);
                                                       rtn_value = false;
                                                       for(int i=0; i< Vector_passwd.size();i++){
                                                           Vector cur_row=(Vector)Vector_passwd.elementAt(i);
                                                           if(cur_row.elementAt(1).toString().equals(encodedPasswdValue)){
                                                               rtn_value=true;
                                                               passkeyFrame.dispose();
                                                               break;
                                                           }
                                                       }
                                                       if(rtn_value)
                                                       {
                                                           if(frameName.equals("DesignSeq"))
                                                           //if(designframe.frameName.equals("DesignSeq"))
                                                           {
                                                                 designframe.DisplayDesignSeqFrame();
                                                           }
                                                           else if(frameName.equals("EditDesignSeq"))
                                                           //else if(prodAssign.frameName.equals("EditDesignSeq"))
                                                           {
                                                                 prodAssign.DisplayEditSeqFrame();
                                                           }
                                                           else if(frameName.equals("GlobalSetup"))
                                                           //else if(prodAssign.frameName.equals("EditDesignSeq"))
                                                           {
                                                                 GlobalSetup newSetup = new GlobalSetup();
                                                                 newSetup.setAlwaysOnTop(true);
                                                                 newSetup.showFrame();
                                                                 newSetup.show();
                                                           }
                                                           else
                                                           {
                                                             createimportFrame(); 
                                                           }
                                                       }
                                                       else
                                                       {
                                                            JOptionPane.showMessageDialog(null, BTrek.getRBString("LoginPasswordErr"), BTrek.getRBString("Message"), 1);
                                                            passwdkey.setText("");
                                                            passwdkey.requestFocusInWindow();
                                                            resetFrameName=false;
                                                       }
                                                      if(resetFrameName)
                                                      {
                                                       designframe.frameName="";
                                                       prodAssign.frameName="";
                                                      }
                                                      
                                                   } catch (SQLException ex) {
                                                       Logger.getLogger(ExportImportempdata.class.getName()).log(Level.SEVERE, null, ex);
                                                   }
                                                   catch (Exception ex) 
                                                   {
                                                       Logger.getLogger(ExportImportempdata.class.getName()).log(Level.SEVERE, null, ex);
                                                   }
                                               } catch (NoSuchAlgorithmException ex) {
                                                   Logger.getLogger(ExportImportempdata.class.getName()).log(Level.SEVERE, null, ex);
                                               }
                                           }
                                       });
         FormLayout restoreFL = new FormLayout("10dlu, p, 15dlu, 110dlu,40dlu,10dlu",
                                              "15dlu,P,0dlu,1dlu,"
                                                      + 
                                              "P,10dlu,P,10dlu");	  //RestoreMsg & Button
        PanelBuilder importBuilder = new PanelBuilder(restoreFL);
        CellConstraints cc = new CellConstraints();
        importBuilder.addLabel(BTrek.getRBString("LoginPassword"), cc.xy(2,2));
        importBuilder.add(passwdkey, cc.xywh(4,2,2,1));
        importBuilder.add(okButton, cc.xywh(5,7,1,1));
        passkeyFrame.getContentPane().add(importBuilder.getPanel(), BorderLayout.CENTER);
        passkeyFrame.pack();
      
        int frameWidth = passkeyFrame.getWidth();
        int frameHeight = passkeyFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        passkeyFrame.setBounds(startX, startY,
                               frameWidth,
                               frameHeight);
        //set the backup directory to the default path
        passwdkey.setText("");
        passkeyFrame.show();
        passkeyFrame.toFront();
        return rtn_value;
    }
      
      
   public void createimportFrame(){
        importFrame = new JFrame(BTrek.getRBString("ImportButton"));
        importFrame.setResizable(false);
        okButton = new JButton(BTrek.getRBString("OKButton"));
        okButton.addActionListener(new ActionListener() {
                                           public void actionPerformed(ActionEvent evt) {
                                               if(importcode.equals("1"))
                                                    Process_importfile();
                                               else if(importcode.equals("2"))
                                                    Process_importmaincode();
                                               else if(importcode.equals("3"))
                                                   Process_importmachinecode();
                                               else if(importcode.equals("8"))
                                                   Process_importSetDB();
                                               else if(importcode.equals("9"))
                                                   Process_importSetSize();
                                               else if(importcode.equals("10")){
                                                       Process_import(BTrek.getContractor().checksetDB, BTrek.getContractor().insSetDB, BTrek.getContractor().updateSetDB, 
                                                               BTrek.getContractor().pschecksetDB, BTrek.getContractor().psInsert, BTrek.getContractor().psUpdate);
                                                       BTrek.getContractor().displaySet();
                                               }else if(importcode.equals("11")){
                                                       Process_import(BTrek.getBlendID().checksetDB, BTrek.getBlendID().insSetDB, BTrek.getBlendID().updateSetDB, 
                                                               BTrek.getBlendID().pschecksetDB, BTrek.getBlendID().psInsert, BTrek.getBlendID().psUpdate);
                                                       BTrek.getBlendID().displaySet();
                                               }
                                               else if(importcode.equals("12")){
                                                       Process_import(BTrek.getConstruction().checksetDB, BTrek.getConstruction().insSetDB, BTrek.getConstruction().updateSetDB, 
                                                               BTrek.getConstruction().pschecksetDB, BTrek.getConstruction().psInsert, BTrek.getConstruction().psUpdate);
                                                       BTrek.getConstruction().displaySet();
                                               }
                                               else if(importcode.equals("13")){
                                                       Process_import(BTrek.getDSNname().checksetDB, BTrek.getDSNname().insSetDB, BTrek.getDSNname().updateSetDB, 
                                                               BTrek.getDSNname().pschecksetDB, BTrek.getDSNname().psInsert, BTrek.getDSNname().psUpdate);
                                                       BTrek.getDSNname().displaySet();
                                               }
                                               else if(importcode.equals("14")){
                                                       Process_import(BTrek.getFinishWidth().checksetDB, BTrek.getFinishWidth().insSetDB, BTrek.getFinishWidth().updateSetDB, 
                                                               BTrek.getFinishWidth().pschecksetDB, BTrek.getFinishWidth().psInsert, BTrek.getFinishWidth().psUpdate);
                                                       BTrek.getFinishWidth().displaySet();
                                               }
                                               else if(importcode.equals("15")){
                                                       Process_import(BTrek.getJaquard().checksetDB, BTrek.getJaquard().insSetDB, BTrek.getJaquard().updateSetDB, 
                                                               BTrek.getJaquard().pschecksetDB, BTrek.getJaquard().psInsert, BTrek.getJaquard().psUpdate);
                                                       BTrek.getJaquard().displaySet();
                                               }
                                               else if(importcode.equals("16")){
                                                       Process_import(BTrek.getLOOM().checksetDB, BTrek.getLOOM().insSetDB, BTrek.getLOOM().updateSetDB, 
                                                               BTrek.getLOOM().pschecksetDB, BTrek.getLOOM().psInsert, BTrek.getLOOM().psUpdate);
                                                       BTrek.getLOOM().displaySet();
                                               }
                                               else if(importcode.equals("17")){
                                                       Process_import(BTrek.getProcessID().checksetDB, BTrek.getProcessID().insSetDB, BTrek.getProcessID().updateSetDB, 
                                                               BTrek.getProcessID().pschecksetDB, BTrek.getProcessID().psInsert, BTrek.getProcessID().psUpdate);
                                                       BTrek.getProcessID().displaySet();
                                               }
                                               else 
                                                   Process_importoperationcode();
                                               importFrame.dispose();
                                           }
                                       });
        browseButton = new JButton(BTrek.getRBString("BrowseButton"));
        browsetxt=new JTextField();
        browseButton.addActionListener(new ActionListener() {
                                           public void actionPerformed(ActionEvent evt) {
                                               openFileChooser();
                                           }
                                       });
        
//        FormLayout restoreFL = new FormLayout("5dlu, 80dlu, 6dlu, 150dlu, 3dlu, P, 5dlu",
//                                              "5dlu,P,0dlu,P,1dlu,"+ 
//                                              "P,F:30dlu:G,P,5dlu");	  //RestoreMsg & Button
//        PanelBuilder importBuilder = new PanelBuilder(restoreFL);
//        CellConstraints cc = new CellConstraints();
//        importBuilder.addLabel(BTrek.getRBString("IDImpFile"), cc.xy(2,6));
//        importBuilder.add(browsetxt, cc.xy(4,6));
//        importBuilder.add(browseButton, cc.xy(6,6));
//        importBuilder.add(ButtonBarFactory.buildRightAlignedBar(okButton), cc.xywh(4,8,3,1));
//        importFrame.getContentPane().add(importBuilder.getPanel(), BorderLayout.CENTER);
//        importFrame.pack();
        FormLayout restoreFL = new FormLayout("10dlu,P, 10dlu, 155dlu, 5dlu, P, 10dlu",//7columns
                                              "12dlu,P,15dlu,P,12dlu");//5rows
                                             
        PanelBuilder importBuilder = new PanelBuilder(restoreFL);
        CellConstraints cc = new CellConstraints();
       
        importBuilder.addLabel(BTrek.getRBString("IDImpFile"), cc.xy(2,2));
        importBuilder.add(browsetxt, cc.xywh(4,2,1,1));
        importBuilder.add(browseButton, cc.xy(6,2));
        importBuilder.add(ButtonBarFactory.buildRightAlignedBar(okButton), cc.xywh(6,4,1,1));
        importFrame.getContentPane().add(importBuilder.getPanel(), BorderLayout.CENTER);
        importFrame.pack();
        
        int frameWidth = importFrame.getWidth();
        int frameHeight = importFrame.getHeight();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        importFrame.setBounds(startX, startY,
                               frameWidth,
                               frameHeight);
        //set the backup directory to the default path
        browsetxt.setText("");
        importFrame.show();
    }
        private static void openFileChooser(){
        JFileChooser fc = new JFileChooser(browsetxt.getText());
        int returnVal = fc.showDialog(importFrame,BTrek.getRBString("ImportButton"));
        if (returnVal == JFileChooser.APPROVE_OPTION){
            File cfile = fc.getSelectedFile();
            File cdir = fc.getCurrentDirectory();
            String selFileName = cfile.getName();
            browsetxt.setText(cdir.getAbsolutePath()+"\\"+selFileName);
        }
    }

    public java.sql.Date dateConvert(String str_dateformat){
        java.sql.Date sql_dateformat = null;
        try {
            SimpleDateFormat dateformat= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sql_dateformat = (java.sql.Date) dateformat.parse(str_dateformat);
        } catch (ParseException ex) {
            Logger.getLogger(ExportImportempdata.class.getName()).log(Level.SEVERE, null, ex);
        }
        return sql_dateformat;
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
                                
                                if(GlobalVarName.equals("EXPORTDATA_PATH")){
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