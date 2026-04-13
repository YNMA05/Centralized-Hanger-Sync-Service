// $Id: pwdCheck.java,v 1.6 2006/03/15 07:54:01 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 03 March 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/ 

package com.smartmrt.main.security;

import com.smartmrt.AppLogger;
import com.smartmrt.BTrek;
import com.smartmrt.main.views.CentralizeHangerSyncService;
import com.smartmrt.main.views.CentralizeIPService;
import com.smartmrt.utils.*;
import java.io.FileInputStream;
import java.util.*;
import javax.swing.JOptionPane;

public class pwdCheck {

    static String SUPERPASS = "D5534CEB1B73092F130F4AFD203F0A31";
    static String SUPERUSER = "sesameopen";
    static int incSize = 0;
    static int progressCnt = 3;
    //inputs: username, password
    //output: boolean valid
    public static boolean checkPass(String username, String password){
        boolean validAccount = false;
        try{
            BTrek.getLoader().setNote("...", 0);
            //check if the username and password belong to the super user
            // super user account =>     userID: sesameopen
            //                           passwd: eurika

            if(username.equals(SUPERUSER) && MD5Password.checkPassword(password, SUPERPASS)){
                System.out.println(" ********** Login successful: user: Super User => Access to All GUIs!!");

                //add the reset database menu if the person is not the super user
                BTrek.getMenuBar().addResetDB();

                validAccount = true;
                // load all GUIs and later open access to all GUIs
                BTrek.getMainLogin().setVisible(false);

                BTrek.getLoader().open();

                incSize = 3;
                progressCnt = 0;

                /* Menu 2 - database */
                if(BTrek.getMainCode() == null){
                    BTrek.bootMainCode();
                    System.out.println("Load Main Database Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load MainCode Database...", progressCnt);
                }
                if(BTrek.getMachineCode() == null){
                    BTrek.bootMachineCode();
                    System.out.println("Load Machine Database Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Machine Database...", progressCnt);
                }
                if(BTrek.getOperationCode() == null){
                    BTrek.bootOperationCode();
                    System.out.println("Load OpCode Database Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load OpCode Database...", progressCnt);
                }
                if(BTrek.getDesignCode() == null){
                    BTrek.bootDesignCode();
                    System.out.println("Load DesignCode Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load DesignCode...", progressCnt);
                }
                if(BTrek.getColorSize() == null){
                    BTrek.bootColorSize();
                    System.out.println("Load ColorSize Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Color...", progressCnt);
                }
                
                if(BTrek.getSMCColorChooser() == null){
                    BTrek.bootColorChooser();
                    System.out.println("Load ColorChooser Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load ColorChooser...", progressCnt);
                }
                if(BTrek.getEmployeeCode() == null){
                    BTrek.bootEmployeeCode();
                    System.out.println("Load EmployeeCode Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load EmployeeCode...", progressCnt);
                }
                if(BTrek.getSize() == null){
                    BTrek.bootSize();
                    System.out.println("Load Size Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load ColorSize...", progressCnt);
                }
                 if(BTrek.getSetDB() == null){
                    BTrek.bootSetDB();
                    System.out.println("Load SetDB Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load SetDB...", progressCnt);
                }
                if(BTrek.getSetSize() == null){
                    BTrek.bootSetSize();
                    System.out.println("Load SetSizeDB Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load SetSizeDB...", progressCnt);
                }
                nullarticlecode();
                if(BTrek.getOffDay() == null){
                    BTrek.bootOffDay();
                    System.out.println("Load OffDay Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load OffDay...", progressCnt);
                }
                if(BTrek.getPay() == null){
                    BTrek.bootPay();
                    System.out.println("Load PayCat Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load PayCat...", progressCnt);
                }
                if(BTrek.getHideOffDay() == null){
                    BTrek.bootHideOffDay();
                    System.out.println("Load HideHolidayDay Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load HideHoliday...", progressCnt);
                }

                /* Menu  - cutting room */
                if(BTrek.getMO() == null){
                    BTrek.bootMO();
                    System.out.println("Load MO Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load MO...", progressCnt);
                }
                if(BTrek.getOpenMO() == null){
                    BTrek.bootOpenMO();
                    System.out.println("Load OpenMO Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load OpenMO...", progressCnt);
                }
               
                if(BTrek.getEditMO() == null){
                    BTrek.bootEditMO();
                    System.out.println("Load EditMO Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load EditMO...", progressCnt);
                }

//                if(BTrek.getCO() == null){
//                    BTrek.bootCO();
//                    System.out.println("Load CO Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load CO...", progressCnt);
//                }
//                if(BTrek.getCOSummary() == null){
//                    BTrek.bootCOSummary();
//                    System.out.println("Load COSummary Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load COSummary...", progressCnt);
//                }
//                if(BTrek.getBundleReg() == null){
//                    BTrek.bootBundleReg();
//                    System.out.println("Load Bundle Registry Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load Bundle Registry...", progressCnt);
//                }
//                if(BTrek.getBundlePrintQueue() == null){
//                    BTrek.bootBundlePrintQueue();
//                    System.out.println("Load Bundle Label Print Queue Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load Bundle Label Print Queue...", progressCnt);
//                }

                /* Menu  - production */
                if(BTrek.getProdCentr()== null){
                    BTrek.bootProdCentr();
                    System.out.println("Load Centralize Report Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Center Report...", progressCnt);  //Yuha 13 01 2026
                }
                if(BTrek.getEmpLog() == null){
                    BTrek.bootEmpLog();
                    System.out.println("Load EmpLog Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load EmpLog...", progressCnt);
                }
                if(BTrek.getProdPlanner() == null){
                    BTrek.bootProdPlanner();
                    System.out.println("Load Prod Planner Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Prod PLanner...", progressCnt);
                }
                if(BTrek.getNewProd() == null){
                    BTrek.bootNewProd();
                    System.out.println("Load New Prod Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load New Prod...", progressCnt);
                }
                if(BTrek.getProdAssign() == null){
//                    if(BTrek.getBuf_Type().equals("UNLOAD"))
//                        BTrek.bootUnloadStnAssign();
//                    else
                        BTrek.bootProdAssign();
                    System.out.println("Load Production Assignment Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Production Assignment...", progressCnt);
                }
                if(BTrek.getProdBalance() == null){
                    BTrek.bootProdBalance();
                    System.out.println("Load Production Balance Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Production Balance...", progressCnt);
                }
                if(BTrek.getProdThruPut() == null){
                    BTrek.bootProdThruPut();
                    System.out.println("Load Production Throughout Report Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Production Throughout Report...", progressCnt);
                }
                //Fiza 101125
//                if(BTrek.getCentralizeReport() == null){
//                    BTrek.bootCentralizeReport();
//                    System.out.println("Load Centralize Throughout Report Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load Centralize Throughout Report...", progressCnt);
//                }
                if(BTrek.getOpProdSummary() == null){
                    BTrek.bootOpProdSummary();
                    BTrek.bootEveryHourProd();
                    BTrek.bootEveryHourEmpProd();
                    BTrek.bootEveryHourProdReport();
                    BTrek.bootEveryHourEmpProdReport();
                    System.out.println("Load Production Report for each Operation Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Production Summary for each Operation...", progressCnt);
                }
                if(BTrek.getProdOpEff() == null){
                    BTrek.bootProdOpEff();
                    System.out.println("Load ProdOpEff Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load ProdOpEff...", progressCnt);
                }
                if(BTrek.getProdCompletion() == null){
                    BTrek.bootProdCompletion();
                    System.out.println("Load ProdCompletion Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load ProdCompletion...", progressCnt);
                }
                if(BTrek.getProdRestoreComp() == null){
                    BTrek.bootProdRestoreComp();
                    System.out.println("Load ProdRestoreComp Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load ProdRestoreComp...", progressCnt);
                }
                if(BTrek.getMOProdReport() == null){
                    BTrek.bootMOProdReport();
                    System.out.println("Load MOProdReport Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load MOProdReport...", progressCnt);
                }
                 if(BTrek.getUnloadAssign() == null){
                    BTrek.bootUnloadAssign();
                    System.out.println("Unload Assign Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Unload Assign...", progressCnt);
                }
//                if(BTrek.getTicketNoReport() == null){
//                	BTrek.bootTicketNoReport();
//                    System.out.println("Load TicketNo Report Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load TicketNo Report...", progressCnt);
//                }
             

                /* Menu  - skill */
                if(BTrek.getOperationSkill() == null){
                    BTrek.bootOperationSkill();
                    System.out.println("Load Skill by Operation Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Skill by Operation...", progressCnt);
                }
                if(BTrek.getEmployeeSkill() == null){
                    BTrek.bootEmployeeSkill();
                    System.out.println("Load Operation Skill by Employee Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Employee's Operation Skill...", progressCnt);
                }
                BTrek.getMainFrame().toBack();
                /* Menu  - inspection */
                if(BTrek.getTrackBundle() == null){
                    BTrek.bootTrackBundle();
                    System.out.println("Load Track Bundle Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Track Bundle...", progressCnt);
                }
                if(BTrek.getEmpInsp() == null){
                    BTrek.bootEmpInsp();
                    System.out.println("Load Emp Insp Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Emp Insp...", progressCnt);
                }
//                if(BTrek.getTicketNoInsp() == null){
//                    BTrek.bootTicketNoInsp();
//                    System.out.println("Load TicketNo Insp Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load TicketNo Insp...", progressCnt);
//                }
                if(BTrek.getAllStationStatus() == null){
                    BTrek.bootAllStationStatus();
                    System.out.println("Load AllStation Status Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load AllStation Status...", progressCnt);
                }
//                if(BTrek.getBufferStationStatus() == null){
//                    BTrek.bootBufferStationStatus();
//                    System.out.println("Load BufferStation Status Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load BufferStation Status...", progressCnt);
//                } 
                if(BTrek.getStationStatusByProduction() == null){
                    BTrek.bootStationStatusByProduction();
                    System.out.println("Load Station Status By Production Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load StationStatus By Production...", progressCnt);
                }
               

                /* Menu  - QC */
                
//                if(BTrek.getGeneralReject() == null){
//                    BTrek.bootGeneralReject();
//                    System.out.println("Load General Reject Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load General Reject...", progressCnt);
//                }
                
                if(BTrek.getQCRejectDb() == null){
                    BTrek.bootQCRejectDb();
                    System.out.println("Load QC Reject Database Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load QC reject Database...", progressCnt);
                }
                
//                if(BTrek.getDefectEntry() == null){
//                    BTrek.bootDefectEntry();
//                    System.out.println("Load Defect Entry Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load Defect Entry...", progressCnt);
//                }
//                if(BTrek.getNewReworkBundle() == null){
//                    BTrek.bootNewReworkBundle();
//                    System.out.println("Load New Rework Bundle Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load New Rework Bundle...", progressCnt);
//                }
                if(BTrek.getQCReport() == null){
                    BTrek.bootQCReport();
                    System.out.println("Load QC MONo Report Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load QC MONo Report...", progressCnt);
                }
                if(BTrek.getQCEmpReport() == null){
                    BTrek.bootQCEmpReport();
                    System.out.println("Load QC Employee Report Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load QC Employee Report...", progressCnt);
                }
                /* Menu  - Payroll */
                if(BTrek.getPayroll() == null){
                    BTrek.bootPayroll();
                    System.out.println("Load Payroll Report Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Payroll Report...", progressCnt);
                }
                if(BTrek.getExportSalaryReportFrame() == null){
                    BTrek.bootExportSalaryReportFrame();
                    System.out.println("Load Export Salary Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Export Salary ...", progressCnt);
                }
                /* Menu  - Tool */
                if(BTrek.getChangeBundle() == null){
                    BTrek.bootChangeBundle();
                    System.out.println("Load Change Bundle Tag Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Change Bundle Tag...", progressCnt);
                }
//                if(BTrek.getCreateNewBundle() == null){
//                    BTrek.bootCreateNewBundle();
//                    System.out.println("Load Create New Bundle Tag Successful");
//                    progressCnt += incSize;
//                    BTrek.getLoader().setNote("Load Create New Bundle Tag...", progressCnt);
//                }
                

                /* Menu  - Load */
                if(BTrek.getQtyLotAssign() == null){
                    BTrek.bootQtyLotAssign();
                    System.out.println("Load Quantity CuttingLot Assign Hanger Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Quantity CuttingLot Assign...", progressCnt);
                }
             /*   if(BTrek.getCreateHangerCard() == null){
                	BTrek.bootCreateHangerCard();
                	System.out.println("Load Create Hanger Card Successful");
                	progressCnt += incSize;
                	BTrek.getLoader().setNote("Load Create Hanger Card...", progressCnt);
                }
                if(BTrek.getTXBundle2Hanger() == null){
                    BTrek.bootTXBundle2Hanger();
                    System.out.println("Load Transfer Bundle to Hanger Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Transfer Bundle to Hanger...", progressCnt);
                }
                if(BTrek.getViewLoadHanger() == null){
                	BTrek.bootViewLoadHanger();
                    System.out.println("Load View Load Hanger Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load View Load Hanger...", progressCnt);
                }
                if(BTrek.getViewLoadBundle() == null){
                	BTrek.bootViewLoadBundle();
                    System.out.println("Load View Load Bundle Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load View Load Bundle...", progressCnt);
                }
                /* Menu  - Edit */
                if(BTrek.getProdEdit() == null){
                    BTrek.bootProdEdit();
                    System.out.println("Load Edit Production Record Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Edit Production Record...", progressCnt);
                }
                if(BTrek.getCurProdEdit() == null){
                    BTrek.bootCurProdEdit();
                    System.out.println("Load Edit Current Production Record Successful");
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load Edit Current Production Record...", progressCnt);
                }
                
                if(BTrek.gettcpsvr() == null){
                    BTrek.boottcpsvr();
                    progressCnt += incSize;
                    BTrek.getLoader().setNote("Load tcpServer...", progressCnt);
                }
                // -- finish loading GUIs ----
                BTrek.getLoader().close();
                // enable access to all GUIs and show main frame
                BTrek.getMenuBar().setAllMenuEnabled(true);
                BTrek.getToolBar().setAllMenuEnabled(true);
                EWLUTIL.clrEWL3M(); //Yuha 16 01 2026
                EWLUTIL.clrHanger3M(); //Yuha 16 01 2026
                startCentralizeSyncIfNeeded();
                BTrek.getMainFrame().show();
            }
            else{
                //remove the reset database menu if the person is not the super user
                BTrek.getMenuBar().removeResetDB();
                //check for GroupID and open access to GUIs according to the Group assigned
                String s30 = O.DS("\253\315\253\315\uFF96\u2A3D\u5D57\u2A92\u38A8\u91E9\u533C\u5665\uDF21\uA93F\uB6DE\u0CCB\u677E\u1F1A\u3584\uBD92\uADAC\u9436\u85A3\uE8C1\u9234\u5842\u2C93\u3066\u5E71\u2A0E\u9096\uB87A\u58BA\uBEF4\u0EE4\uDDD2\u313D\uB74D\uFA9F\u1673\u4298\u6D3D\uB205\uA15E\u0241\u6E81\u90AA\u5528\u6ABA\uC5C2\u803A\uD381\u3DC3\uFB4E\uC4CA\uBBE3\u9A99\u251C\u76D4\u4D10\u4FBB\u0C89\u1746\u2B35\uBB84\uDF94\uE12C\u2807\uD2A1\uF4AE\u6A84\u2B33\u1F18\u5AE6\u5CC2\uDBFD\u9C08\uA681\u2C4A\u612D\u4862\uD418\uFFA4\uD1EB\uB125\u1105\uAC11\u2205\uE595\u71C9\uC44B\uC90E\u481D\uC581\u8762\u41E1\u9552\u3902\u4B0F\u24EA\u8958\uBF99\uC3DE\u7ED9\u25C3\u9CA7\u2839\uE9F8\u8167\uA6EC\u4B52\uD0BE\uE6FD\u86E3\u7BCF\u3A45\uFD08\u3D5F\u7F24\u1B59\u9370\u4B67\u930F\uB64A\u0C84\u6DA6\u20EE\u2513\uA346\u16F7\uBD15\u6A14\uEB03\u712F\uFAEE\uD297\uE2A2\u0342\u19E3\u3852\u9F07\u3DEB\u8973\u695E\uE015\uF748\u3B5D\u65A0\u0AF5\u8E4B\u449C\uCB56\uF57E\u46D0\u4BEE\u4482\uD30A\u3AB3\u722B\uE9A1\u15F4\u3F7F\uE18D\uE6DC\u1186\uDB5C\uEC7C\u0C56\u1318\u3B27\uEDCA\u9EE7\uB1ED\u9115\uB75D\u63D4\u7FC8\u28BA\u3442\uE4CE\u9672\u7D40\u6BAC\u2FB6\uA09C\u5D3F\u44F4\u981B\u2D75\uB5D3\u9528\uF028\u33E2\u0FE4\u628E\u3910\u2635\u0C91\u77E5\u5E84\u569E\uD071\u49EB\u7A2C\u83BD\uC02D\u3F49\u2AF6\uF744\u53FD\uFC9E\uD38F\u9A73\u5B75\uE557\u9E95\u406F\u1290\uB599\u4F80\uEA88\uBC24\u5362\u81AC\u8266\u92CF\u907D\u1932\u5497\u296F\u310A\uC553\uE0C5\u5C42\uA32C\u908C\u2275\u14A9\u5FEB\u70DC\uFDA9\uF59D\uA66D\uADA5\uF286\u3F5D\u088F\u2FAD\u616C\u69B3\uBD4B\u2EC5\u4666\u7DF1\u6621\uDE88\uD12E\uCC97\u2480\u1FEB\uA553\u9987\u0C2B\uA62C\u77C3\uF484\uBAC4\u53F3\u8642\uD889\uE361\u613E\u4B51\u0720\u84FA\uC8D3\uDB77\u7D12\u4645\u95C1\uE5B9\u78C0\u2EE2\uF8D2\u0834\u7BCD\u664F\u4CF5\uC0CB\u2BC8\u9AD4\u2358\u86F4\uCE93\uB42F\u0593\u5907\u0B91\u33D0\u7515\u7346\uEB19\u9395\u4D08\u994D\uCEBD\u7FC9\uCC6B\uC43F\uCD87\u7A9D\u5017\uE9E0\u96D7\u3969\u3A38\uEB9E\u7167\u06E8\u1BA4\uE411\u2E74\u0473\uC61C\uEE22\uA9EC\uA256\uBAC1\uF90E\u1FF6\uDFB1\uA033\uCFE0\u5905\uFD00\u82A4\uA17A\uA56D");
                String s31 = O.DS("\253\315\253\315\uFFE2\u2A58\u5D5A\u2A99\u38AF\u919D\u535D\u560A\uDF48\uA918\uB6C2\u0CDB\u677C\u1F1D\u35A1\uBDC2\uAD8E\u9434\u85C4\uE8F2\u9275\u5867\u2C82\u305C\u5E46");
                String pwdQuery = s30+username+s31;
                Vector LoginInfo = BTrek.getDB().queryToVector(pwdQuery);
                
                if(LoginInfo.size() > 0){                
                
                    Vector infoRow = (Vector)LoginInfo.elementAt(0);
                    if(MD5Password.checkPassword(password, infoRow.elementAt(1).toString())){
                        System.out.println(" ********** Login successful: user:"+username+
                                           " groupID:"+infoRow.elementAt(2).toString());

                        validAccount = true;
                        //close the login page
                        BTrek.getMainLogin().setVisible(false);
                        BTrek.getLoader().open();
                        EWLUTIL.clrEWL3M(); //Yuha 16 01 2026
                        EWLUTIL.clrHanger3M(); //Yuha 16 01 2026
                        startCentralizeSyncIfNeeded();

                        boolean userFlag = infoRow.elementAt(3).toString().trim().equals("Y");
                        boolean globalFlag = infoRow.elementAt(4).toString().trim().equals("Y");
                        boolean wkShiftFlag = infoRow.elementAt(5).toString().trim().equals("Y");

                        boolean databaseFlag = infoRow.elementAt(6).toString().trim().equals("Y");
                        boolean mainDataFlag = infoRow.elementAt(7).toString().trim().equals("Y");
                        boolean empDataFlag = infoRow.elementAt(8).toString().trim().equals("Y");

                        boolean offDayFlag = infoRow.elementAt(9).toString().trim().equals("Y");
                        boolean payCatFlag = infoRow.elementAt(10).toString().trim().equals("Y");
                        boolean hideOffDayFlag = infoRow.elementAt(9).toString().trim().equals("Y");
                        
                        boolean cuttingRmFlag = infoRow.elementAt(11).toString().trim().equals("Y");

                        boolean prodFlag = infoRow.elementAt(12).toString().trim().equals("Y");
                        boolean skillFlag = infoRow.elementAt(13).toString().trim().equals("Y");

                        boolean editFlag = infoRow.elementAt(14).toString().trim().equals("Y");
                        boolean QCFlag = infoRow.elementAt(15).toString().trim().equals("Y");
                        boolean payrollFlag = infoRow.elementAt(16).toString().trim().equals("Y");

                        boolean toolFlag = infoRow.elementAt(17).toString().trim().equals("Y");
                        boolean loadFlag = infoRow.elementAt(17).toString().trim().equals("Y");
                        boolean changeBundleFlag = infoRow.elementAt(17).toString().trim().equals("Y");
                        boolean backup_restoreFlag = infoRow.elementAt(18).toString().trim().equals("Y");
                        //Open the access according to the option
                        int totalGUI = 0;

                        //find how many GUI is loaded,
                        //then calculate the progress bar percentage increment
                        if(mainDataFlag){
                            if(BTrek.getMainCode() == null){
                                totalGUI += 6;
                            }
                        }
                        if(empDataFlag){
                            if(BTrek.getEmployeeCode() == null){
                                totalGUI += 1;
                            }
                        }
                        if(offDayFlag){
                            if(BTrek.getOffDay() == null){
                                totalGUI += 1;
                            }
                        }
                        if(payCatFlag){
                            if(BTrek.getPay() == null){
                                totalGUI += 1;
                            }
                        }

                        if(BTrek.getTrackBundle() == null){
                            totalGUI += 1;
                        }

                        if(cuttingRmFlag){
                            if(BTrek.getMO() == null){
                                totalGUI += 7;
                            }
                        }
                        if(prodFlag){
                            if(BTrek.getEmpLog() == null){
                                totalGUI += 11;
                            }
                        }
                        if(skillFlag){
                            if(BTrek.getOperationSkill() == null){
                                totalGUI += 2;
                            }
                        }
                        if(editFlag){
                            if(BTrek.getProdEdit() == null){
                                totalGUI += 1;
                            }
                        }
//                        if(QCFlag){
//                            if(BTrek.getGeneralReject() == null){
//                                totalGUI += 4;
//                            }
//                        }
                        if(payrollFlag){
                            if(BTrek.getPayroll() == null){
                                totalGUI += 1;
                            }
                        }

                        if(toolFlag){
                            if(changeBundleFlag){
                                if(BTrek.getChangeBundle() == null){
                                    totalGUI += 1;
                                }
                            }
                        }
                        if(loadFlag){
                            if(BTrek.getQtyLotAssign() == null){
                                totalGUI += 1;
                            }
//                            if(BTrek.getCreateNewBundle() == null){
//                                totalGUI += 1;
//                            }
                            if(BTrek.getViewLoadBundle() == null){
                                totalGUI += 1;
                            }
                            if(BTrek.getCreateHangerCard() == null){
                                totalGUI += 1;
                            }
                            if(BTrek.getViewLoadHanger() == null){
                                totalGUI += 1;
                            }
//                            if(BTrek.getTXBundle2Hanger() == null){
//                                totalGUI += 1;
//                            }
                        }
                        //return 1 if total GUI is zero
                        totalGUI = ((totalGUI == 0) ? 1: totalGUI);

                        int incSize = 100/totalGUI;
                        int progressCnt = 0;

                        if(backup_restoreFlag){
                            //******Backup-restore database******
                            BTrek.getMenuBar().setBkupRestoreEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();                            
                            BTrek.bootPay();                            
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                        }

                        if(userFlag){
                            BTrek.getMenuBar().setUserAccEnabled(true);
                            BTrek.getToolBar().setUserAccEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                        }

                        if(globalFlag){
                            BTrek.getMenuBar().setGlobalSetupEnabled(true);
                            BTrek.getToolBar().setGlobalSetupEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                        }
                        if(wkShiftFlag){
                            BTrek.getMenuBar().setWkShiftEnabled(true);
                            BTrek.getToolBar().setWkShiftEnabled(true);
                            BTrek.getToolBar().settcpsvrEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                            BTrek.getToolBar().settcpclientEnabled(true);
                        }

                        if(databaseFlag){
                            /* Menu 2 - database */
                            BTrek.getMenuBar().setAllDatabaseEnabled(true);
                            BTrek.getToolBar().setAllDatabaseEnabled(true);

                            if(mainDataFlag){
                                BTrek.getMenuBar().setMainDatabaseEnabled(true);
                                BTrek.getToolBar().setMainDatabaseEnabled(true);
 
                                if(BTrek.getMainCode() == null){
                                    BTrek.bootMainCode();
                                    System.out.println("Load Main Database Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load MainCode Database...", progressCnt);
                                }
                                if(BTrek.getSetDB() == null){
                                    BTrek.bootSetDB();
                                    System.out.println("Load SetDB Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load SetDB...", progressCnt);
                                }
                                  if(BTrek.getSetSize() == null){
                                    BTrek.bootSetSize();
                                    System.out.println("Load SetSizeDB Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load SetSizeDB...", progressCnt);
                                }
                                  nullarticlecode();
                                if(BTrek.getMachineCode() == null){
                                    BTrek.bootMachineCode();
                                    System.out.println("Load Machine Database Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load Machine Database...", progressCnt);
                                }
                                if(BTrek.getOperationCode() == null){
                                    BTrek.bootOperationCode();
                                    System.out.println("Load OpCode Database Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load OpCode Database...", progressCnt);
                                }
                                if(BTrek.getDesignCode() == null){
                                    BTrek.bootDesignCode();
                                    System.out.println("Load DesignCode Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load DesignCode...", progressCnt);
                                }
                                if(BTrek.getColorSize() == null){
                                    BTrek.bootColorSize();
                                    System.out.println("Load ColorSize Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load ColorSize...", progressCnt);
                                }
                                if(BTrek.getSize() == null){
                                    BTrek.bootSize();
                                    System.out.println("Load Size Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load ColorSize...", progressCnt);
                                }
                                 if(BTrek.getSetDB() == null){
                                    BTrek.bootSetDB();
                                    System.out.println("Load SetDB Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load SetDB...", progressCnt);
                                }
                                if(BTrek.getSetSize() == null){
                                    BTrek.bootSetSize();
                                    System.out.println("Load SetSizeDB Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load SetSizeDB...", progressCnt);
                                }
                                nullarticlecode();
                                if(BTrek.getSMCColorChooser() == null){
                                    BTrek.bootColorChooser();
                                    System.out.println("Load ColorChooser Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load ColorChooser...", progressCnt);
                                }
                            }
                            if(empDataFlag){
                                BTrek.getMenuBar().setEmployeeEnabled(true);
                                BTrek.getToolBar().setEmployeeEnabled(true);

                                if(BTrek.getEmployeeCode() == null){
                                    BTrek.bootEmployeeCode();
                                    System.out.println("Load EmployeeCode Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load EmployeeCode...", progressCnt);
                                }
                            }
                            if(offDayFlag){
                                BTrek.getMenuBar().setOffDayEnabled(true);
                                BTrek.getToolBar().setOffDayEnabled(true);
                                if(BTrek.getOffDay() == null){
                                    BTrek.bootOffDay();
                                    System.out.println("Load OffDay Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load OffDay...", progressCnt);
                                }
                            }
                            if(payCatFlag){
                                BTrek.getMenuBar().setPayCatEnabled(true);
                                BTrek.getToolBar().setPayCatEnabled(true);
                                if(BTrek.getPay() == null){
                                    BTrek.bootPay();
                                    System.out.println("Load PayCat Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load PayCat...", progressCnt);
                                }
                            }
                            if(hideOffDayFlag){
                                BTrek.getMenuBar().setHideOffDayEnabled(true);
                                BTrek.getToolBar().setHideOffDayEnabled(true);
                                if(BTrek.getHideOffDay() == null){
                                    BTrek.bootHideOffDay();
                                    System.out.println("Load HideHoliday Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load HideHoliday...", progressCnt);
                                }
                            }
                        }
                        /* Special: turn on no matter what*/
                        if(BTrek.getTrackBundle() == null){
                            BTrek.bootTrackBundle();
                            System.out.println("Load Track Bundle Successful");
                            progressCnt += incSize;
                            BTrek.getLoader().setNote("Load Track Bundle...", progressCnt);
                        }
                        /* Menu  - cutting room */
                        if(cuttingRmFlag){
                            BTrek.getMenuBar().setCuttingRmEnabled(true);
                            BTrek.getToolBar().setCuttingRmEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                            if(BTrek.getMO() == null){
                                BTrek.bootMO();                                
                                System.out.println("Load MO Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load MO...", progressCnt);
                            }
                            if(BTrek.getOpenMO() == null){
                                BTrek.bootOpenMO();                                
                                System.out.println("Load OpenMO Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load OpenMO...", progressCnt);
                            }
                           
                            if(BTrek.getEditMO() == null){
                                BTrek.bootEditMO();
                                System.out.println("Load EditMO Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load EditMO...", progressCnt);
                            }

//                            if(BTrek.getCO() == null){
//                                BTrek.bootCO();
//                                System.out.println("Load CO Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load CO...", progressCnt);
//                            }
//                            if(BTrek.getCOSummary() == null){
//                                BTrek.bootCOSummary();
//                                System.out.println("Load COSummary Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load COSummary...", progressCnt);
//                            }
//                            if(BTrek.getBundleReg() == null){
//                                BTrek.bootBundleReg();
//                                System.out.println("Load Bundle Registry Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load Bundle Registry...", progressCnt);
//                            }
//                            if(BTrek.getBundlePrintQueue() == null){
//                                BTrek.bootBundlePrintQueue();
//                                System.out.println("Load Bundle Label Print Queue Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load Bundle Label Print Queue...", progressCnt);
//                            }
                        }
                        /* Menu  - production */
                        if(prodFlag){
                            BTrek.getMenuBar().setProductionEnabled(true);
                            BTrek.getToolBar().setProductionEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();

                            if(BTrek.getProdCentr() == null){
                                BTrek.bootProdCentr();
                                System.out.println("Load Centralize Report Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Center Report...", progressCnt);  //Yuha 13 01 2026
                            }
                            if(BTrek.getEmpLog() == null){
                                BTrek.bootEmpLog();
                                System.out.println("Load EmpLog Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load EmpLog...", progressCnt);
                            }  
                            if(BTrek.getProdPlanner() == null){
                                BTrek.bootProdPlanner();
                                System.out.println("Load Prod Planner Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Prod Planner...", progressCnt);
                            }  
                            if(BTrek.getNewProd() == null){
                                BTrek.bootNewProd();
                                System.out.println("Load New Prod Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load New Prod...", progressCnt);
                            }
                            if(BTrek.getProdAssign() == null){ 
//                              if(BTrek.getBuf_Type().equals("UNLOAD"))
//                                    BTrek.bootUnloadStnAssign();
//                              else
                                BTrek.bootProdAssign();
                                System.out.println("Load Production Assignment Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Production Assignment...", progressCnt);
                            }
                            if(BTrek.getProdBalance() == null){
                                BTrek.bootProdBalance();
                                System.out.println("Load Production Balance Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Production Balance...", progressCnt);
                            }
                            if(BTrek.getProdThruPut() == null){
                                BTrek.bootProdThruPut();
                                System.out.println("Load Production Throughout Report Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Production Throughout Report...", progressCnt);
                            }
                            //Fiza 101125
//                            if(BTrek.getCentralizeReport() == null){
//                                BTrek.bootCentralizeReport();
//                                System.out.println("Load Centralize Throughout Report Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load Centralize Throughout Report...", progressCnt);
//                            }
                            if(BTrek.getOpProdSummary() == null){
                                BTrek.bootOpProdSummary();
                                BTrek.bootEveryHourProd();
                                BTrek.bootEveryHourEmpProd();
                                BTrek.bootEveryHourProdReport();
                                BTrek.bootEveryHourEmpProdReport();
                                System.out.println("Load Production Report for each Operation Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Production Summary for each Operation...", progressCnt);
                            }
                            if(BTrek.getProdOpEff() == null){
                                BTrek.bootProdOpEff();
                                System.out.println("Load ProdOpEff Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load ProdOpEff...", progressCnt);
                            }
                            if(BTrek.getProdCompletion() == null){
                                BTrek.bootProdCompletion();
                                System.out.println("Load ProdCompletion Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load ProdCompletion...", progressCnt);
                            }
                            if(BTrek.getProdRestoreComp() == null){
                                BTrek.bootProdRestoreComp();
                                System.out.println("Load ProdRestoreComp Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load ProdRestoreComp...", progressCnt);
                            }
                            if(BTrek.getMOProdReport() == null){
                                BTrek.bootMOProdReport();
                                System.out.println("Load MOProdReport Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load MOProdReport...", progressCnt);
                            }
                            if(BTrek.getUnloadAssign() == null){
                            BTrek.bootUnloadAssign();
                            System.out.println("Unload Assign Successful");
                            progressCnt += incSize;
                            BTrek.getLoader().setNote("Unload Assign...", progressCnt);
                           }
//                            if(BTrek.getTicketNoReport() == null){
//                                BTrek.bootTicketNoReport();
//                                System.out.println("Load TicketNo Report Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load TicketNo Report...", progressCnt);
//                            }
                            if(BTrek.getEmpInsp() == null){
                                BTrek.bootEmpInsp();
                                System.out.println("Load Emp Insp Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Emp Insp...", progressCnt);
                            }
//                            if(BTrek.getTicketNoInsp() == null){
//                                BTrek.bootTicketNoInsp();
//                                System.out.println("Load TicketNo Insp Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load TicketNo Insp...", progressCnt);
//                            }
                            if(BTrek.getAllStationStatus() == null){
                                BTrek.bootAllStationStatus();
                                System.out.println("Load AllStation Status Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load AllStation Status...", progressCnt);
                            } 
                            if(BTrek.getBufferStationStatus() == null){
                                BTrek.bootBufferStationStatus();
                                System.out.println("Load BufferStation Status Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load BufferStation Status...", progressCnt);
                            } 
                            if(BTrek.getStationStatusByProduction() == null){
                                BTrek.bootStationStatusByProduction();
                                System.out.println("Load Station Status By Production Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load StationStatus By Production...", progressCnt);
                            }
                        }
 
                        if(skillFlag){
                            BTrek.getMenuBar().setSkillEnabled(true);
                            BTrek.getToolBar().setSkillEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                            /* Menu  - skill */
                            if(BTrek.getOperationSkill() == null){
                                BTrek.bootOperationSkill();
                                System.out.println("Load Skill by Operation Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Skill by Operation...", progressCnt);
                            }
                            if(BTrek.getEmployeeSkill() == null){
                                BTrek.bootEmployeeSkill();
                                System.out.println("Load Operation Skill by Employee Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Employee's Operation Skill...", progressCnt);
                            }
                        }
                        if(editFlag){
                            BTrek.getMenuBar().setEditRecEnabled(true);
                            BTrek.getToolBar().setEditRecEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                            
                            if(BTrek.getProdEdit() == null){
                                BTrek.bootProdEdit();
                                System.out.println("Load Edit Production Record Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Edit Production Record...", progressCnt);
                            }
                            if(BTrek.getCurProdEdit() == null){
                                BTrek.bootCurProdEdit();
                                System.out.println("Load Edit Current Production Record Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Edit Current Production Record...", progressCnt);
                            }
                        }
                        /* Menu  - QC */
                        if(QCFlag){
                            BTrek.getMenuBar().setQCEnabled(true);
                            BTrek.getToolBar().setQCEnabled(true);

                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                            
//                            if(BTrek.getGeneralReject() == null){
//                                BTrek.bootGeneralReject();
//                                System.out.println("Load General Reject Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load General Reject...", progressCnt);
//                            }
                            
                            if(BTrek.getQCRejectDb() == null){
                                BTrek.bootQCRejectDb();
                                System.out.println("Load QC Reject Database Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load QC Reject Database...", progressCnt);
                            }
                            
//                            if(BTrek.getDefectEntry() == null){
//                                BTrek.bootDefectEntry();
//                                System.out.println("Load Defect Entry Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load Defect Entry...", progressCnt);
//                            }
//                            if(BTrek.getNewReworkBundle() == null){
//                                BTrek.bootNewReworkBundle();
//                                System.out.println("Load New Rework Bundle Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load New Rework Bundle...", progressCnt);
//                            }
                            if(BTrek.getQCReport() == null){
                                BTrek.bootQCReport();
                                System.out.println("Load QC MONo Report Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load QC MONo Report...", progressCnt);
                            }
                            if(BTrek.getQCEmpReport() == null){
                                BTrek.bootQCEmpReport();
                                System.out.println("Load QC Employee Report Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load QC Employee Report...", progressCnt);
                            }
                        }
                        if(payrollFlag){
                            BTrek.getMenuBar().setPayrollEnabled(true);
                            BTrek.getToolBar().setPayrollEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                            
                            /* Menu  - Payroll */
                            if(BTrek.getPayroll() == null){
                                BTrek.bootPayroll();
                                System.out.println("Load Payroll Report Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Payroll Report...", progressCnt);
                            }
                            if(BTrek.getExportSalaryReportFrame() == null){
                                BTrek.bootExportSalaryReportFrame();
                                System.out.println("Load Export Salary Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Export Salary ...", progressCnt);
                            }
                        }

                        /* Menu - tool */
                        if(toolFlag){
                            BTrek.getMenuBar().setToolEnabled(true);
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                            
                            if(changeBundleFlag){
                                BTrek.getMenuBar().setChangeBundleEnabled(true);
                                if(BTrek.getChangeBundle() == null){
                                    BTrek.bootChangeBundle();
                                    System.out.println("Load Change Bundle Tag Successful");
                                    progressCnt += incSize;
                                    BTrek.getLoader().setNote("Load Payroll Report...", progressCnt);
                                }
                            }
//                            if(BTrek.getCreateNewBundle() == null){
//                                BTrek.bootCreateNewBundle();
//                                System.out.println("Load Create New Bundle Tag Successful");
//                                progressCnt += incSize;
//                                BTrek.getLoader().setNote("Load Create New Bundle Tag...", progressCnt);
//                            }
                        }

                        /* Menu - load */
                        if(loadFlag){
                            BTrek.bootMainCode();
                            BTrek.bootOperationCode();
                            BTrek.bootDesignCode();
                            BTrek.bootColorSize();
                            BTrek.bootSetDB();
                            BTrek.bootSetSize();
                            BTrek.bootSize();
                            articlecode();
                            BTrek.bootColorChooser();
                            BTrek.bootEmployeeCode();
                            BTrek.bootOffDay();
                            BTrek.bootPay();
                            BTrek.bootTrackBundle();
                            BTrek.bootHideOffDay();
                            
                            if(BTrek.getQtyLotAssign() == null){
                                BTrek.bootQtyLotAssign();
                                System.out.println("Load Quantity CuttingLot Assign Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Quantity CuttingLot Assign...", progressCnt);
                            }
                            
                           /* if(BTrek.getCreateHangerCard() == null){
                                BTrek.bootCreateHangerCard();
                                System.out.println("Load Create Hanger Card Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Create Hanger Card...", progressCnt);
                            }
                            if(BTrek.getTXBundle2Hanger() == null){
                                BTrek.bootTXBundle2Hanger();
                                System.out.println("Load Transfer Bundle to Hanger Successful");
                                progressCnt += incSize;
                                BTrek.getLoader().setNote("Load Transfer Bundle to Hanger...", progressCnt);
                            }
			                if(BTrek.getViewLoadHanger() == null){
			                	BTrek.bootViewLoadHanger();
			                    System.out.println("Load View Load Hanger Successful");
			                    progressCnt += incSize;
			                    BTrek.getLoader().setNote("Load View Load Hanger...", progressCnt);
			                }
			                if(BTrek.getViewLoadBundle() == null){
			                	BTrek.bootViewLoadBundle();
			                    System.out.println("Load View Load Bundle Successful");
			                    progressCnt += incSize;
			                    BTrek.getLoader().setNote("Load View Load Bundle...", progressCnt);
			                }*/
                        }
                        // -- finish loading GUIs ----
                        BTrek.getLoader().close();
                        // show the main frame
                        BTrek.getMainFrame().show();
                        if(BTrek.runwithdongleflag==3)
                            JOptionPane.showMessageDialog(null, BTrek.getscrday()+" "+BTrek.getRBString("ScrDayLeft"),BTrek.getRBString("Message"),JOptionPane.WARNING_MESSAGE);
                    }
                    else{
                        JOptionPane.showMessageDialog(null, BTrek.getRBString("LoginPasswordErr"), BTrek.getRBString("Message"), 1);
                        validAccount = false;
                    }
                }
                else{ 
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("LoginUsrNameErr"), BTrek.getRBString("Message"), 1);
                    validAccount = false;
                }
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
        return validAccount;
    }
    private static void articlecode(){
        BTrek.bootProcess();
        BTrek.bootConstruction();
        BTrek.bootBlendID();
        BTrek.bootLOOM();
        BTrek.bootJaquard();
        BTrek.bootfinihwidth();
        BTrek.bootDSNname();
        BTrek.bootcontractor();
    }
    private static void nullarticlecode(){
        if(BTrek.getProcessID() == null){
            BTrek.bootProcess();
            System.out.println("Load ProcessID Successful");
            progressCnt += incSize;
            BTrek.getLoader().setNote("Load ProcessID...", progressCnt);
        }
        if(BTrek.getConstruction() == null){
            BTrek.bootConstruction();
            System.out.println("Load Construction Successful");
            progressCnt += incSize;
            BTrek.getLoader().setNote("Load Construction...", progressCnt);
        }
        if(BTrek.getBlendID()== null){
            BTrek.bootBlendID();
            System.out.println("Load blend Successful");
            progressCnt += incSize;
            BTrek.getLoader().setNote("Load Blend...", progressCnt);
        }
        if(BTrek.getLOOM()== null){
            BTrek.bootLOOM();
            System.out.println("Load Loom Successful");
            progressCnt += incSize;
            BTrek.getLoader().setNote("Load Loom...", progressCnt);
        }
        if(BTrek.getJaquard()== null){
            BTrek.bootJaquard();
            System.out.println("Load Jaquard Successful");
            progressCnt += incSize;
            BTrek.getLoader().setNote("Load Jaquard...", progressCnt);
        }
        if(BTrek.getFinishWidth()== null){
            BTrek.bootfinihwidth();
            System.out.println("Load FinishWidth Successful");
            progressCnt += incSize;
            BTrek.getLoader().setNote("Load FinishWidth...", progressCnt);
        }
        if(BTrek.getDSNname()== null){
            BTrek.bootDSNname();
            System.out.println("Load DSNname Successful");
            progressCnt += incSize;
            BTrek.getLoader().setNote("Load DSNname...", progressCnt);
        }
        if(BTrek.getContractor()== null){
            BTrek.bootcontractor();
            System.out.println("Load Contractor Successful");
            progressCnt += incSize;
            BTrek.getLoader().setNote("Load Contractor...", progressCnt);
        }
        
    }
    
private static void startCentralizeSyncIfNeeded() {

    try {
        Properties appSettings = new Properties();
        String userHome = System.getProperty("user.home");
        String filePath = userHome +
            "\\AppData\\Roaming\\SMC\\ONLINE\\ApplicationSetting\\SMARTMRTSetting.MRT";

        //appSettings.load(new FileInputStream(filePath));
        
        try (FileInputStream fis = new FileInputStream(filePath)) {
            appSettings.load(fis);
        }

        String localIP = appSettings.getProperty("DataServer_local_IPaddress", "").trim();
        String masterIP = appSettings.getProperty("DataServer_Master_IPaddress", "").trim();

        boolean isStandalone = "127.0.0.1".equals(masterIP);
        boolean isMaster = localIP.equals(masterIP) && !isStandalone;
        boolean isSub = !localIP.equals(masterIP) && !isStandalone;

        if (isStandalone) {
            AppLogger.log("Centralize sync SKIPPED (Standalone)");
            return;
        }

        AppLogger.log(
            "Centralize sync STARTED | localIP=" + localIP +
            " | masterIP=" + masterIP +
            " | role=" + (isMaster ? "MASTER" : "SUB")
        );

        Timer syncTimer = new Timer("CentralizeSyncTimer", true);

        syncTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {

                    if (isMaster) {
                        // Register IP list
                        CentralizeIPService.syncFromSettingFile(filePath);

                        // Master syncs its own data
                        CentralizeHangerSyncService.syncLocalToCentral(localIP);
                    }

                    if (isSub) {
                        // Sub pushes to master
                        CentralizeHangerSyncService.pushToMaster(localIP, masterIP);
                    }

                } catch (Exception e) {
                    AppLogger.log("Centralize sync error: " + e.getMessage());
                }
            }
        },
        5_000,   // initial delay
        30_000   // repeat interval
        );

    } catch (Exception e) {
        e.printStackTrace();
    }
}


}
