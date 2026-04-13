// $Id: SMRTMenuBar.java,v 1.6 2006/03/15 07:54:01 Singapore Machinery Exp $

/*********************************************************
 * Copyright (c) 2003 Singapore Machinery Co. Pte. Ltd. All Rights Reserved.
 *
 * Date: 6 Apr 2003
 * Created By Singapore Machinery P.
 *
 * BTrek Cutting Department Software
 * Build based on the use of JGoodies library and Java swing classes
 *********************************************************/

package com.smartmrt.main.views;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.smartmrt.main.setup.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.File;
import java.sql.*;  //import all the JDBC classes
import com.jgoodies.looks.*;
import com.jgoodies.looks.plastic.*;
import static com.smartmrt.BTrek.globalsetting;
import com.smartmrt.main.database.ExportImportempdata;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.Logger;
/***
 * Class that create the toolbar for the BTrek Cutting Department
 */
public class SMRTMenuBar extends JMenuBar
        implements ActionListener {
    //fields
    static ExportImportempdata exportImport = new ExportImportempdata();
    JMenuBar menuBar;
    JMenu setupMenu, DBGrpMenu, databaseMenu, skillMenu, cuttingMenu;
    JMenu productionMenu, payrollMenu, inspectionMenu;
    JMenu editRecMenu, QCMenu, toolMenu, loadMenu, helpMenu;
    JMenu resetDBMenu; //special menu to reset Database - only access by the super user - opensesame
    JMenu cleanDBMenu; //special menu to clean Database - only access by the super user - opensesame
    JMenuItem menuResetDB;
    JMenuItem menuCleanDB;
    // setup
    JMenuItem menuLogin, menuLogout, menuUserAcc, menuGlobalSetup, menuWkShift , menuExit, menuRestartServer;
    // DB backup/restore
    JMenuItem menuDBBkup, menuDBRestore;
    // Export data
    JMenuItem menuExport,menuImport;
    // Remote DesignSeq
    JMenuItem menuRemoteDesignSeq;
    // Remove PREV_EWL Rec
    JMenuItem menuRemovePrev_Ewl;
    // Hide Calendar
    JMenuItem menuHideOffDay;
    String chbox_hideday;
    // database
    JMenuItem menuMainCode, menuMachCode, menuOpCode, menuDesignCode, menuColor,menuSize, menuEmployee,menuSetDB,menuSetSize,
            menuProcess,menuConstruction,menuContractor,menuDsnname,menuBlend,menuLoom,menuJaquard,menuFinished;
    JMenuItem menuOffDay, menuPayCat;
    // skill
    JMenuItem menuSkillByEmp, menuSkillByOp;
    // MO
    JMenuItem menuMO, menuOpenMO, menuMODesign, menuCO, menuCOSum, menuBundlePrint;
    // Production
    JMenuItem menuEmpLog, menuNewProd, menuProdAssign, menuCurProdBalance;
    JMenuItem menuProdThruPut;
    JMenuItem menuProdCompletion;
    JMenuItem menuProdRestoreComp;
    JMenuItem menuMOProdReport;
    JMenuItem menuProdPlanner;
    JMenuItem menuTicketNoReport;
    JMenuItem menuCentralize; //Fiza 051125 Centralize Report (CR)
    // Payroll
    JMenuItem menuPayroll;
    // Inspection
    JMenuItem menuBundleInsp, menuEmpInsp;
    JMenuItem menuStationStatus, menuStationStatusByProduction,menuBufferStationStatus;
    JMenuItem menuTicketNoInsp;
    JMenuItem menuClrHgr; //150822 Fiza - Clear Hanger
    // Edit Record
    JMenuItem menuEditRecord, menuEditCurRecord;
    // QC
    JMenuItem menuRejectDB, menuRejectMatEWDB, menuQCRec, menuQCReport, menuRWBundle, menuQCEmpReport;
    // tool
    JMenuItem menuChangeBundle, menuSaveEmpLog, menuSaveSkill;
    // load hanger
    JMenuItem menuQtyLotAssign, menuCreateHangerCard, menuCreateNewBundle, menuTXBundle2Hanger, menuViewLoadHanger, menuViewLoadBundle;
    // help
    JMenuItem menuAbtSMRT;
    JMenuItem menuSMRTHelp;
    // login option
    //constructor
    public SMRTMenuBar(){
        super();
        menuBar = this;
        buildMenuBar();
        setAllMenuEnabled(false);
    }
    /**
     * Creates, configures, and composes the main menu bar.
     */
    private void buildMenuBar() {
        System.out.println("Building menu bar .... ");
        // Set a hint so that JGoodies Looks will detect it as being in the header.
        menuBar.putClientProperty(Options.HEADER_STYLE_KEY,
                HeaderStyle.BOTH);
        // Unlike the default, use a separator border.
        menuBar.putClientProperty(PlasticLookAndFeel.BORDER_STYLE_KEY,
                BorderStyle.SEPARATOR);
        menuBar.add(buildSetupMenu());
        System.out.println(" -- Setup Menu Done");
        menuBar.add(buildDatabaseMenu());
        System.out.println(" -- Database Menu Done");
        menuBar.add(buildMOMenu());
        System.out.println(" -- MO/CO Menu Done");
        menuBar.add(buildProductionMenu());
        System.out.println(" -- Production Menu Done");
        menuBar.add(buildInspectionMenu());
        System.out.println(" -- Inspection Menu Done");
        menuBar.add(buildSkillMenu());
        System.out.println(" -- Skill Menu Done");
        menuBar.add(buildPayrollMenu());
        System.out.println(" -- Payroll Menu Done");
        //boot QC but hide it -- not use for time being
        buildQCMenu();
        menuBar.add(buildQCMenu());  //Remove QC temporarly
        System.out.println(" -- QC Menu Done");
        menuBar.add(buildEditRecMenu());
        System.out.println(" -- Edit Menu Done");
        menuBar.add(buildToolMenu());
        System.out.println(" -- Tool Menu Done");
        menuBar.add(buildHelpMenu());
        System.out.println(" -- Help Menu Done");
    }
    
    public void addResetDB(){
        if(menuResetDB == null){
            menuBar.add(buildResetMenu());
        } else{
            menuBar.add(resetDBMenu);
        }
        if(menuCleanDB == null){
            menuBar.add(buildCleanMenu());
        } else{
            menuBar.add(cleanDBMenu);
        }
    }
    
    public void removeResetDB(){
        if(menuResetDB != null){
            menuBar.remove(resetDBMenu);
        }
        if(menuCleanDB != null){
            menuBar.remove(cleanDBMenu);
        }
    }
      private void loadLocalSetting(){
        try{
            String SETUP_FILE_NAME = globalsetting();
            //read the global setting file to initialise the database IP address
            File setupFile = new File(SETUP_FILE_NAME);
            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(setupFile), "UTF-8"));
                while ((newLine = br.readLine()) != null) {
                    if(newLine.trim().equals("")){
                    }
                    else if(newLine.charAt(0) == '/'){
                    }
                    else{
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = "";
                        String GlobalVarValue = "";
                        try{
		                    GlobalVarName = token.nextToken();
                                    GlobalVarName = GlobalVarName.trim();
                                    if(GlobalVarName.equals("HIDEDAY")){
			                GlobalVarValue = token.nextToken();
		                        GlobalVarValue = GlobalVarValue.trim();
                                        chbox_hideday=GlobalVarValue;
		                    }
	                    } catch (Exception exToken){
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
                fr.close();
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
    }
    /**
     * Builds and answers the setup menu.
     */
    private JMenu buildSetupMenu() {
        setupMenu = new JMenu(BTrek.getRBString("MenuBTrek"));
        //set up menu item.
        menuUserAcc = new JMenuItem(BTrek.getRBString("SubMUserAcc"));
        menuUserAcc.setMnemonic(KeyEvent.VK_F3);
        menuUserAcc.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F3, ActionEvent.ALT_MASK));
        menuUserAcc.addActionListener(this);
        String customizeIconPath = BTrek.getIconPath()+"16x16/global.png";
        ImageIcon customizeIcon = new ImageIcon(customizeIconPath);
        menuGlobalSetup = new JMenuItem(BTrek.getRBString("SubMBTrekSetup"), customizeIcon);
        menuGlobalSetup.setMnemonic(KeyEvent.VK_F1);
        menuGlobalSetup.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, ActionEvent.ALT_MASK));
        menuGlobalSetup.addActionListener(this);
        String watchIconPath = BTrek.getIconPath()+"16x16/watch.png";
        ImageIcon watchIcon = new ImageIcon(watchIconPath);
        menuWkShift = new JMenuItem(BTrek.getRBString("SubMWorkShift"), watchIcon);
        menuWkShift.setMnemonic(KeyEvent.VK_F2);
        menuWkShift.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F2, ActionEvent.ALT_MASK));
        menuWkShift.addActionListener(this);
        menuDBBkup = new JMenuItem(BTrek.getRBString("DBBR_SubMenuBackup"));
        menuDBBkup.addActionListener(this);
        menuDBRestore = new JMenuItem(BTrek.getRBString("DBBR_SubMenuRestore"));
        menuDBRestore.addActionListener(this); //temporary remove 
        menuExport = new JMenuItem(BTrek.getRBString("SubMExportData"));
        menuExport.addActionListener(this);
        menuHideOffDay = new JMenuItem(BTrek.getRBString("SubMHideOffDay"));
        menuHideOffDay.setMnemonic(KeyEvent.VK_F7);
        menuHideOffDay.addActionListener(this);
        DBGrpMenu = new JMenu(BTrek.getRBString("DBBR_MainMenu"));
        DBGrpMenu.add(menuDBBkup);
        DBGrpMenu.add(menuDBRestore);//temporary remove restore
        menuLogin = new JMenuItem(BTrek.getRBString("SubMLogin"));
        menuLogin.addActionListener(this);
        menuLogout = new JMenuItem(BTrek.getRBString("SubMLogout"));
        menuLogout.setMnemonic(KeyEvent.VK_F4);
        menuLogout.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        menuLogout.setEnabled(false);
        menuLogout.addActionListener(this);
        menuExit = new JMenuItem(BTrek.getRBString("SubMExit"));
        menuExit.setMnemonic(KeyEvent.VK_F5);
        menuExit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, ActionEvent.ALT_MASK));
        menuExit.addActionListener(this);
        menuRestartServer = new JMenuItem("Restart Server");
        menuRestartServer.addActionListener(this);
        //add items to the menu
        setupMenu.add(menuGlobalSetup);
        setupMenu.add(menuWkShift);
        setupMenu.add(menuUserAcc);
        setupMenu.add(menuExport);
        loadLocalSetting();
        if(chbox_hideday.equals("N")) {
            setupMenu.add(menuHideOffDay);
        }
        setupMenu.add(DBGrpMenu);
        setupMenu.addSeparator();
        setupMenu.add(menuLogin);
        setupMenu.add(menuLogout);
        setupMenu.addSeparator();
        setupMenu.add(menuExit);
        return setupMenu;
    }
    /**
     * Builds and answers the database menu.
     */
    private JMenu buildDatabaseMenu(){
        databaseMenu = new JMenu(BTrek.getRBString("MenuDatabase"));
        menuMainCode = new JMenuItem(BTrek.getRBString("SubMMainCode"));
        menuMainCode.setMnemonic(KeyEvent.VK_F1);
        menuMainCode.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, ActionEvent.SHIFT_MASK));
        menuMainCode.addActionListener(this);
        menuMachCode = new JMenuItem(BTrek.getRBString("SubMMachCode"));
        menuMachCode.setMnemonic(KeyEvent.VK_F2);
        menuMachCode.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F2, ActionEvent.SHIFT_MASK));
        menuMachCode.addActionListener(this);
        menuOpCode = new JMenuItem(BTrek.getRBString("SubMOpCode"));
        menuOpCode.setMnemonic(KeyEvent.VK_F3);
        menuOpCode.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F3, ActionEvent.SHIFT_MASK));
        menuOpCode.addActionListener(this);
        
        menuConstruction= new JMenuItem(BTrek.getRBString("TCDDBConstructionID"));
       // menuConstruction.setMnemonic(KeyEvent.VK_F4);
//        menuConstruction.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.SHIFT_MASK));
        menuConstruction.addActionListener(this);
        menuBlend= new JMenuItem(BTrek.getRBString("TCDDBBlendRatioID"));
     //   menuBlend.setMnemonic(KeyEvent.VK_F4);
//        menuBlend.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.SHIFT_MASK));
        menuBlend.addActionListener(this);
        menuLoom= new JMenuItem(BTrek.getRBString("TCDDBLoomID"));
     //   menuLoom.setMnemonic(KeyEvent.VK_F4);
//        menuLoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.SHIFT_MASK));
        menuLoom.addActionListener(this);
        menuJaquard= new JMenuItem(BTrek.getRBString("TCDDBJacquardDesign"));
       // menuJaquard.setMnemonic(KeyEvent.VK_F4);
      //  menuJaquard.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.SHIFT_MASK));
        menuJaquard.addActionListener(this);
        menuFinished= new JMenuItem(BTrek.getRBString("TCDDBFinishedWidth"));
       // menuFinished.setMnemonic(KeyEvent.VK_F4);
      //  menuFinished.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.SHIFT_MASK));
        menuFinished.addActionListener(this);
     //   menuContractor,menuDsnname,menuBlend,menuLoom,menuJaquard,menuFinished
        menuContractor= new JMenuItem(BTrek.getRBString("TContractorID"));
      //  menuContractor.setMnemonic(KeyEvent.VK_F4);
     //   menuContractor.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.SHIFT_MASK));
        menuContractor.addActionListener(this);
        
        menuProcess = new JMenuItem(BTrek.getRBString("CProcess"));
//        menuProcess.setMnemonic(KeyEvent.VK_F4);
//        menuProcess.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.SHIFT_MASK));
        menuProcess.addActionListener(this);
        
        menuDsnname= new JMenuItem(BTrek.getRBString("CDSN"));
//        menuDsnname.setMnemonic(KeyEvent.VK_F4);
//        menuDsnname.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.SHIFT_MASK));
        menuDsnname.addActionListener(this);
        
        menuDesignCode = new JMenuItem(BTrek.getRBString("SubMDesign"));
        menuDesignCode.setMnemonic(KeyEvent.VK_F4);
        menuDesignCode.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.SHIFT_MASK));
        menuDesignCode.addActionListener(this);
        menuColor = new JMenuItem(BTrek.getRBString("CSDBColor"));
        menuColor.setMnemonic(KeyEvent.VK_F5);
        menuColor.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, ActionEvent.SHIFT_MASK));
        menuColor.addActionListener(this);
        menuSize = new JMenuItem(BTrek.getRBString("TArticleSize"));
//        menuSize.setMnemonic(KeyEvent.VK_F5);
//        menuSize.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, ActionEvent.SHIFT_MASK));
        menuSize.addActionListener(this);
        
        menuSetDB = new JMenuItem(BTrek.getRBString("SubMSetDB"));
        menuSetDB.addActionListener(this);
        
        menuSetSize = new JMenuItem(BTrek.getRBString("SsizeDBCode"));
        menuSetSize.addActionListener(this);
        
        String userIconPath = BTrek.getIconPath()+"16x16/user.png";
        ImageIcon userIcon = new ImageIcon(userIconPath);
        menuEmployee = new JMenuItem(BTrek.getRBString("SubMEmp"), userIcon);
        menuEmployee.setMnemonic(KeyEvent.VK_F6);
        menuEmployee.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F6, ActionEvent.SHIFT_MASK));
        menuEmployee.addActionListener(this);
        
        String calIconPath = BTrek.getIconPath()+"16x16/calendar.png";
        ImageIcon calIcon = new ImageIcon(calIconPath);
        menuOffDay = new JMenuItem(BTrek.getRBString("SubMOffDay"), calIcon);
        menuOffDay.setMnemonic(KeyEvent.VK_F7);
        menuOffDay.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F7, ActionEvent.SHIFT_MASK));
        menuOffDay.addActionListener(this);
        menuPayCat = new JMenuItem(BTrek.getRBString("SubMPayCat"));
        menuPayCat.setMnemonic(KeyEvent.VK_F8);
        menuPayCat.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F8, ActionEvent.SHIFT_MASK));
        menuPayCat.addActionListener(this);
        
        databaseMenu.add(menuMainCode);
        databaseMenu.add(menuMachCode);
        databaseMenu.add(menuOpCode);
        databaseMenu.addSeparator();
        databaseMenu.add(menuConstruction);
        databaseMenu.add(menuBlend);
        databaseMenu.add(menuLoom);
        databaseMenu.add(menuJaquard);
        databaseMenu.add(menuFinished);
        databaseMenu.add(menuDesignCode);
        databaseMenu.addSeparator();
        databaseMenu.add(menuProcess);//
        databaseMenu.add(menuDsnname);//
        databaseMenu.add(menuColor);
        databaseMenu.addSeparator();
        databaseMenu.add(menuSize);
        databaseMenu.add(menuSetDB);
        databaseMenu.add(menuSetSize);
        databaseMenu.addSeparator();
        databaseMenu.add(menuContractor);//
        databaseMenu.add(menuEmployee);
        databaseMenu.addSeparator();
        databaseMenu.add(menuOffDay);
        databaseMenu.add(menuPayCat);
        
        return databaseMenu;
    }
    /**
     * Builds and answers the employee menu.
     */
    private JMenu buildSkillMenu(){
        skillMenu = new JMenu(BTrek.getRBString("MenuSkill"));
        // skill type
        menuSkillByEmp = new JMenuItem(BTrek.getRBString("SubMSkillEmp"));
        menuSkillByEmp.addActionListener(this);
        menuSkillByOp = new JMenuItem(BTrek.getRBString("SubMSkillOp"));
        menuSkillByOp.addActionListener(this);
        skillMenu.add(menuSkillByEmp);
        skillMenu.add(menuSkillByOp);
        return skillMenu;
    }
    /**
     * Builds and answers the MO menu.
     */
    private JMenu buildMOMenu(){
        cuttingMenu = new JMenu(BTrek.getRBString("MenuCuttingRoom"));
        String moIconPath = BTrek.getIconPath()+"16x16/mo.png";
        ImageIcon moIcon = new ImageIcon(moIconPath);
        menuMO = new JMenuItem("New MONO", moIcon);
        menuMO.setMnemonic(KeyEvent.VK_N);
        menuMO.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
        menuMO.addActionListener(this);
        String openmoIconPath = BTrek.getIconPath()+"16x16/openmo.png";
        ImageIcon openmoIcon = new ImageIcon(openmoIconPath);
        menuOpenMO = new JMenuItem("Open MONO", openmoIcon);
        menuOpenMO.addActionListener(this);
        //String modesignIconPath = BTrek.getIconPath()+"16x16/openmo.png";
        //ImageIcon modesignIcon = new ImageIcon(openmoIconPath);
        menuMODesign = new JMenuItem("MO Design");
        //menuMODesign.setMnemonic(KeyEvent.VK_O);
        //menuMODesign.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.CTRL_MASK));
        menuMODesign.addActionListener(this);
        String coIconPath = BTrek.getIconPath()+"16x16/co.png";
        ImageIcon coIcon = new ImageIcon(coIconPath);
        menuCO = new JMenuItem(BTrek.getRBString("SubMNewCO"), coIcon);
        menuCO.addActionListener(this);
        String coSumIconPath = BTrek.getIconPath()+"16x16/cosum.png";
        ImageIcon coSumIcon = new ImageIcon(coSumIconPath);
        menuCOSum = new JMenuItem(BTrek.getRBString("SubMPayCat"), coSumIcon);
        menuCOSum.addActionListener(this);
        menuBundlePrint = new JMenuItem(BTrek.getRBString("SubMPrintBL"));
        menuBundlePrint.addActionListener(this);
        cuttingMenu.add(menuMO);
        cuttingMenu.add(menuOpenMO);
       
        return cuttingMenu;
    }
    /**
     * Builds and answers the setup menu.
     */
    private JMenu buildProductionMenu() {
        productionMenu = new JMenu(BTrek.getRBString("MenuProduction"));
        menuEmpLog = new JMenuItem(BTrek.getRBString("SubMEmpLog"));
        menuEmpLog.addActionListener(this);
        String ProdPlannerIconPath = BTrek.getIconPath()+"16x16/opassign.png";
        ImageIcon ProdPlannerIcon = new ImageIcon(ProdPlannerIconPath);
        menuProdPlanner = new JMenuItem(BTrek.getRBString("SubMProdPlanner"),ProdPlannerIcon);
        menuProdPlanner.addActionListener(this);
        String newProdIconPath = BTrek.getIconPath()+"16x16/addFolder.png";
        ImageIcon newProdIcon = new ImageIcon(newProdIconPath);
        menuNewProd = new JMenuItem(BTrek.getRBString("SubMNewProd"), newProdIcon);
        menuNewProd.addActionListener(this);
        
        String prodAssignIconPath = BTrek.getIconPath()+"16x16/stAssign3.png";
        ImageIcon prodAssignIcon = new ImageIcon(prodAssignIconPath);
        menuProdAssign = new JMenuItem(BTrek.getRBString("SubMProdAssign"), prodAssignIcon);
        menuProdAssign.setMnemonic(KeyEvent.VK_A);
        menuProdAssign.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK));
        menuProdAssign.addActionListener(this);
        
        String prodBalIconPath = BTrek.getIconPath()+"16x16/barGraph.png";
        ImageIcon prodBalIcon = new ImageIcon(prodBalIconPath);
        menuCurProdBalance = new JMenuItem(BTrek.getRBString("SubMCurProd"), prodBalIcon);
        menuCurProdBalance.setMnemonic(KeyEvent.VK_R);
        menuCurProdBalance.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, ActionEvent.CTRL_MASK));
        menuCurProdBalance.addActionListener(this);
        
        String prodThruPutIconPath = BTrek.getIconPath()+"16x16/graph.png";
        ImageIcon prodThruPutIcon = new ImageIcon(prodThruPutIconPath);
        menuProdThruPut = new JMenuItem(BTrek.getRBString("SubMProdReport"), prodThruPutIcon);
        menuProdThruPut.setMnemonic(KeyEvent.VK_P);
        menuProdThruPut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
        menuProdThruPut.addActionListener(this);
        //Fiza 051125 CR - Start
//        menuCentralize = new JMenuItem(("Centralize Report"), prodThruPutIcon);
//        menuCentralize.addActionListener(this);
        Properties appSettings = new Properties();
        try {
            String userHome = System.getProperty("user.home");
            String filePath = userHome + "\\AppData\\Roaming\\SMC\\ONLINE\\ApplicationSetting\\SMARTMRTSetting.MRT";
            FileInputStream fis = new FileInputStream(filePath);
            appSettings.load(fis);
            fis.close();

            String localIP = appSettings.getProperty("DataServer_local_IPaddress", "").trim();
            String masterIP = appSettings.getProperty("DataServer_Master_IPaddress", "").trim();

            if (localIP.equals(masterIP) && !masterIP.equals("127.0.0.1")) {
                menuCentralize = new JMenuItem(("Centralize Report"), prodThruPutIcon);
                menuCentralize.addActionListener(this);
                productionMenu.add(menuCentralize);
                 try {
                    CentralizeIPService.syncFromSettingFile(filePath);
                    //CentralizeIPService.syncFromSettingFile(conn,filePath); // <-- your sync logic
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                        "Failed to sync Centralize IPs:\n" + ex.getMessage(),
                        "Sync Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (IOException e) {
            e.printStackTrace(); 
        }
        //Fiza 051125 CR - End
        menuProdCompletion = new JMenuItem(BTrek.getRBString("SubMConfirm"));
        menuProdCompletion.addActionListener(this);
        
        menuProdRestoreComp = new JMenuItem(BTrek.getRBString("SubMRestore"));
        menuProdRestoreComp.addActionListener(this);
        
        menuMOProdReport = new JMenuItem(BTrek.getRBString("SubMMOProdReport"));
        menuMOProdReport.addActionListener(this);
        
        menuTicketNoReport = new JMenuItem(BTrek.getRBString("SubMViewLoadHanger"));
        menuTicketNoReport.addActionListener(this);
        
        //productionMenu.add(menuCentralize);  //Yuha 13 01 2026
        productionMenu.add(menuEmpLog);
        productionMenu.addSeparator();
        productionMenu.add(menuProdPlanner);
        productionMenu.addSeparator();
        productionMenu.add(menuNewProd);
        productionMenu.add(menuProdAssign);
        productionMenu.addSeparator();
        productionMenu.add(menuCurProdBalance);
        productionMenu.add(menuProdThruPut);
        //productionMenu.add(menuCentralize); //Fiza 051125 CR
        productionMenu.add(menuMOProdReport);
        productionMenu.add(menuProdCompletion);
        productionMenu.add(menuProdRestoreComp);
        return productionMenu;
    }
    
    /**
     * Builds and answers the payroll menu.
     */
    private JMenu buildPayrollMenu(){
        payrollMenu = new JMenu(BTrek.getRBString("MenuPayroll"));
        // skill type
        String payrollIconPath = BTrek.getIconPath()+"16x16/payroll.png";
        ImageIcon payrollIcon = new ImageIcon(payrollIconPath);
        menuPayroll = new JMenuItem(BTrek.getRBString("SubMPayrollReport"), payrollIcon);
        menuPayroll.setMnemonic(KeyEvent.VK_W);
        menuPayroll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, ActionEvent.CTRL_MASK));
        menuPayroll.addActionListener(this);
        payrollMenu.add(menuPayroll);
        return payrollMenu;
    }
    /**
     * Builds and answers the Inspection menu.
     */
    private JMenu buildInspectionMenu(){
        inspectionMenu = new JMenu(BTrek.getRBString("MenuInspection"));
        // inspection type
        String bundleInspIconPath = BTrek.getIconPath()+"16x16/bundleInsp.png";
        ImageIcon bundleInspIcon = new ImageIcon(bundleInspIconPath);
        menuBundleInsp = new JMenuItem(BTrek.getRBString("SubMBundleInsp"), bundleInspIcon);
        menuBundleInsp.setMnemonic(KeyEvent.VK_I);
        menuBundleInsp.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, ActionEvent.CTRL_MASK));
        menuBundleInsp.addActionListener(this);
        menuEmpInsp = new JMenuItem(BTrek.getRBString("SubMEmpInsp"));
        menuEmpInsp.setMnemonic(KeyEvent.VK_E);
        menuEmpInsp.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.CTRL_MASK));
        menuEmpInsp.addActionListener(this);
        menuStationStatus = new JMenuItem(BTrek.getRBString("SubMAllStnStatus"));
        menuStationStatus.setMnemonic(KeyEvent.VK_S);
        menuStationStatus.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
        menuStationStatus.addActionListener(this);
        menuStationStatusByProduction = new JMenuItem(BTrek.getRBString("SubMStnStatusProd"));
        menuStationStatusByProduction.addActionListener(this);
        menuBufferStationStatus = new JMenuItem(BTrek.getRBString("SubMBufferStnStatus"));
        menuBufferStationStatus.addActionListener(this);
        //150822 Fiza - Clear Hanger
        menuClrHgr = new JMenuItem("Clear Hanger Data");
        menuClrHgr.setMnemonic(KeyEvent.VK_H);
        menuClrHgr.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, ActionEvent.CTRL_MASK));
        menuClrHgr.addActionListener(this);
        //150822 Fiza - Clear Hanger
        inspectionMenu.add(menuBundleInsp);
        inspectionMenu.add(menuEmpInsp);
        inspectionMenu.addSeparator();
        inspectionMenu.add(menuStationStatus);
        inspectionMenu.add(menuClrHgr); //150822 Fiza - Clear Hanger
        if(BTrek.SetupType_Buffer)
        inspectionMenu.add(menuBufferStationStatus);
        inspectionMenu.add(menuStationStatusByProduction);
        
        return inspectionMenu;
    }
    /**
     * Builds and answers the QC menu.
     */
    private JMenu buildQCMenu(){
        QCMenu = new JMenu(BTrek.getRBString("MenuQC"));
        menuRejectMatEWDB = new JMenuItem(BTrek.getRBString("SubMRejectDB"));
        menuRejectMatEWDB.setMnemonic(KeyEvent.VK_Q);
        menuRejectMatEWDB.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, ActionEvent.CTRL_MASK));
        menuRejectMatEWDB.addActionListener(this);
        menuQCEmpReport = new JMenuItem(BTrek.getRBString("SubMQCEmpReport"));
        menuQCEmpReport.setMnemonic(KeyEvent.VK_C);
        menuQCEmpReport.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
        menuQCEmpReport.addActionListener(this);
        String QCRegIconPath = BTrek.getIconPath()+"16x16/reg.png";
        ImageIcon QCRegIcon = new ImageIcon(QCRegIconPath);
        menuQCRec = new JMenuItem(BTrek.getRBString("SubMRecordQC"), QCRegIcon);
        menuQCRec.addActionListener(this);
        String QCReportIconPath = BTrek.getIconPath()+"16x16/QCChart.png";
        ImageIcon QCReportIcon = new ImageIcon(QCReportIconPath);
        menuQCReport = new JMenuItem(BTrek.getRBString("SubMQCMOReport"), QCReportIcon);
        menuQCReport.setMnemonic(KeyEvent.VK_M);
        menuQCReport.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_M, ActionEvent.CTRL_MASK));
        menuQCReport.addActionListener(this);
        menuRWBundle = new JMenuItem(BTrek.getRBString("QCCreateRWBun"));
        menuRWBundle.addActionListener(this);
        QCMenu.add(menuRejectMatEWDB);
        QCMenu.add(menuQCReport);
        QCMenu.add(menuQCEmpReport);
        return QCMenu;
    }
    /**
     * Builds and answers the Edit menu.
     */
    private JMenu buildEditRecMenu(){
        editRecMenu = new JMenu(BTrek.getRBString("MenuEdit"));
        menuEditCurRecord = new JMenuItem("Edit Records");
        menuEditCurRecord.addActionListener(this);
        
        //menuEditRecord = new JMenuItem(BTrek.getRBString("SubMEditPrevRec")); //Hide at the moment 170222 - Fiza
        //menuEditRecord.addActionListener(this);
        
        menuRemovePrev_Ewl = new JMenuItem(BTrek.getRBString("SubMEditPrev_EWLRec"));
        menuRemovePrev_Ewl.addActionListener(this);
        editRecMenu.add(menuEditCurRecord);
        //editRecMenu.add(menuEditRecord);
        //editRecMenu.add(menuRemovePrev_Ewl);
        return editRecMenu;
    }
    /**
     * Builds and answers the tool menu.
     */
    private JMenu buildToolMenu(){
        toolMenu = new JMenu(BTrek.getRBString("MenuTools"));
        menuSaveEmpLog = new JMenuItem(BTrek.getRBString("SubMCreateEmpLog"));
        menuSaveEmpLog.addActionListener(this);
        menuChangeBundle = new JMenuItem(BTrek.getRBString("SubMChangeBundleTag"));
        menuChangeBundle.addActionListener(this);
        menuSaveSkill = new JMenuItem("Save Skill");
        menuSaveSkill.addActionListener(this);
        toolMenu.add(menuSaveEmpLog);
        toolMenu.add(menuChangeBundle);
        return toolMenu;
    }
    /**
     * Builds and answers the load menu.
     */
    private JMenu buildLoadMenu(){
        loadMenu = new JMenu(BTrek.getRBString("MenuLoad"));
        menuQtyLotAssign = new JMenuItem(BTrek.getRBString("SubMChangeBundleTag"));
        menuQtyLotAssign.addActionListener(this);
        menuCreateHangerCard = new JMenuItem(BTrek.getRBString("SubMNewHanger"));
        menuCreateHangerCard.addActionListener(this);
        menuCreateNewBundle = new JMenuItem(BTrek.getRBString("SubMNewBundle"));
        menuCreateNewBundle.setMnemonic(KeyEvent.VK_B);
        menuCreateNewBundle.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_B, ActionEvent.CTRL_MASK));
        menuCreateNewBundle.addActionListener(this);
        menuTXBundle2Hanger = new JMenuItem(BTrek.getRBString("SubMTransferBundle2Hanger"));
        menuTXBundle2Hanger.addActionListener(this);
        menuViewLoadHanger = new JMenuItem(BTrek.getRBString("SubMViewLoadHanger"));
        menuViewLoadHanger.addActionListener(this);
        menuViewLoadBundle = new JMenuItem(BTrek.getRBString("SubMViewLoadBundle"));
        menuViewLoadBundle.setMnemonic(KeyEvent.VK_V);
        menuViewLoadBundle.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
        menuViewLoadBundle.addActionListener(this);
        loadMenu.add(menuQtyLotAssign);
        loadMenu.add(menuCreateNewBundle);
        loadMenu.add(menuViewLoadBundle);
        return loadMenu;
    }
    /**
     * Builds and answers the help menu.
     */
    private JMenu buildHelpMenu(){
        helpMenu = new JMenu(BTrek.getRBString("MenuAbout"));
        menuAbtSMRT = new JMenuItem(BTrek.getRBString("SubMAboutBTrek"));
        menuAbtSMRT.addActionListener(this);
        helpMenu.add(menuAbtSMRT);
        return helpMenu;
    }
    /**
     * Builds and answers to reset database menu
     *    special menu to reset Database - only access by the super user - opensesame
     */
    private JMenu buildResetMenu(){
        resetDBMenu = new JMenu("Reset Database");
        menuResetDB = new JMenuItem("Reset Database");
        menuResetDB.addActionListener(this);
        resetDBMenu.add(menuResetDB);
        return resetDBMenu;
    }
    /**
     * Builds and answers to clean database menu
     *    special menu to clean Database - only access by the super user - opensesame
     */
    private JMenu buildCleanMenu(){
        cleanDBMenu = new JMenu("Clean Database");
        menuCleanDB = new JMenuItem("Clean Database");
        menuCleanDB.addActionListener(this);
        cleanDBMenu.add(menuCleanDB);
        return cleanDBMenu;
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == menuLogin){
            BTrek.getMainLogin().showFrame();
        } else if(source == menuLogout){
            try{
                String confirmTxt = BTrek.getRBString("logoutMsg");
                String confirmTitle = BTrek.getRBString("SubMLogout");
                int optionType = JOptionPane.YES_NO_OPTION;
                int msgType = JOptionPane.WARNING_MESSAGE;
                int selectedValue = JOptionPane.showConfirmDialog(BTrek.getMainFrame(),
                        confirmTxt,
                        confirmTitle,
                        optionType,
                        msgType);
                if(selectedValue == 0){
                    //close all GUI
                    //disable all menu, except login menu
                    BTrek.getContentPane().removeAll();
                    BTrek.getContentPane().updateUI();
                    //disable any visible frame
                    menuLogin.setEnabled(true);
                    menuLogout.setEnabled(false);
                    setAllMenuEnabled(false);
                    BTrek.getToolBar().setAllMenuEnabled(false);
                    //bring up the login frame
                    BTrek.getMainFrame().setVisible(false);
                    BTrek.create_MainFrame();//hide day
                    BTrek.getMainLogin().showFrame();
                }
            }catch (Exception ex){
                JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
            }
        } else if(source == menuExit){
            BTrek.getMainFrame().confirmClose();
        } else if(source == menuGlobalSetup){//onlinesetup
            try {
               CloseOpenedWindows();
               BTrek.get_empdata().createpasskeyFrame();
               exportImport.frameName="GlobalSetup";
               GlobalSetup newSetup = new GlobalSetup();
               //newSetup.setAlwaysOnTop(true);
               //newSetup.showFrame();
               //newSetup.show();
           } catch (SQLException ex) {
                Logger.getLogger(SMRTMenuBar.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else if(source == menuUserAcc){
            CloseOpenedWindows();
            BTrek.getUserAccount().setAlwaysOnTop(true);
            BTrek.getUserAccount().showFrame();
        } else if(source == menuExport){
            CloseOpenedWindows();
            if (BTrek.getExportEWLFrame() == null){
                BTrek.bootExportEWLFrame();
            }
            BTrek.getExportEWLFrame().setAlwaysOnTop(true);
            BTrek.getExportEWLFrame().showFrame();
        } 
        else if(source == menuHideOffDay){
            CloseOpenedWindows();
            BTrek.getHideOffDay().setAlwaysOnTop(true);
            BTrek.getHideOffDay().showFrame();
        } else if(source == menuRestartServer){
        }
        // -- Database menu --
        else if(source == menuMainCode){
            CloseOpenedWindows();
            BTrek.getMainCode().setAlwaysOnTop(true);
            BTrek.getMainCode().showFrame();
        } else if(source == menuMachCode){
            CloseOpenedWindows();
            BTrek.getMachineCode().setAlwaysOnTop(true);
            BTrek.getMachineCode().showFrame();
        } else if(source == menuOpCode){
            CloseOpenedWindows();
            BTrek.getOperationCode().setAlwaysOnTop(true);
            BTrek.getOperationCode().showFrame();
        } else if(source == menuDesignCode){
            CloseOpenedWindows();
            BTrek.getDesignCode().setAlwaysOnTop(true);
            BTrek.getDesignCode().showFrame();
        } else if(source == menuColor){
            CloseOpenedWindows();
            BTrek.getColorSize().setAlwaysOnTop(true);
            BTrek.getColorSize().showFrame();
        } 
         else if(source == menuSize){
            CloseOpenedWindows();
            BTrek.getSize().setAlwaysOnTop(true);
            BTrek.getSize().showFrame();
        } 
         else if(source == menuSetDB){
            CloseOpenedWindows();
            BTrek.getSetDB().setAlwaysOnTop(true);
            BTrek.getSetDB().showFrame();
        }//menuSetSize
         else if(source== menuProcess){
              CloseOpenedWindows();
            BTrek.getProcessID().setAlwaysOnTop(true);
            BTrek.getProcessID().showFrame();
         }
         else if(source== menuConstruction){
              CloseOpenedWindows();
            BTrek.getConstruction().setAlwaysOnTop(true);
            BTrek.getConstruction().showFrame();
         }
         else if(source== menuDsnname){
              CloseOpenedWindows();
            BTrek.getDSNname().setAlwaysOnTop(true);
            BTrek.getDSNname().showFrame();
         }
         else if(source== menuContractor){
              CloseOpenedWindows();
            BTrek.getContractor().setAlwaysOnTop(true);
            BTrek.getContractor().showFrame();
         }
         
         else if(source== menuBlend){
              CloseOpenedWindows();
            BTrek.getBlendID().setAlwaysOnTop(true);
            BTrek.getBlendID().showFrame();
         }
         else if(source== menuLoom){
              CloseOpenedWindows();
            BTrek.getLOOM().setAlwaysOnTop(true);
            BTrek.getLOOM().showFrame();
         }
         else if(source== menuJaquard){
              CloseOpenedWindows();
            BTrek.getJaquard().setAlwaysOnTop(true);
            BTrek.getJaquard().showFrame();
         }
         else if(source== menuFinished){
              CloseOpenedWindows();
            BTrek.getFinishWidth().setAlwaysOnTop(true);
            BTrek.getFinishWidth().showFrame();
         }
         // menuContractor,menuDsnname,menuBlend,menuLoom,menuJaquard,menuFinished
         else if(source == menuSetSize){
            CloseOpenedWindows();
            BTrek.getSetSize().setAlwaysOnTop(true);
            BTrek.getSetSize().showFrame();
        }
        else if(source == menuEmployee){
            CloseOpenedWindows();
            BTrek.getEmployeeCode().setAlwaysOnTop(true);
            BTrek.getEmployeeCode().showFrame();
        } else if(source == menuOffDay){
            CloseOpenedWindows();
            BTrek.getOffDay().setAlwaysOnTop(true);
            BTrek.getOffDay().showFrame();
        } else if(source == menuPayCat){
            CloseOpenedWindows();
            BTrek.getPay().setAlwaysOnTop(true);
            BTrek.getPay().showFrame();
        } else if(source == menuWkShift){
            CloseOpenedWindows();
            BTrek.getWorkShift().setAlwaysOnTop(true);
            BTrek.getWorkShift().showFrame();
        }
        // -- MO Menu --
        else if(source == menuMO){
            CloseOpenedWindows();
            BTrek.getMO().showFrame();
            BTrek.addContent((JPanel)BTrek.getMO());
        } else if(source == menuOpenMO){
            CloseOpenedWindows();
            BTrek.getOpenMO().showFrame();
            BTrek.addContent((JPanel)BTrek.getOpenMO());   
        } else if(source == menuCO){
            CloseOpenedWindows();
            if(!BTrek.getOpenMO().isShowing()){
                BTrek.getOpenMO().showFrame();
                BTrek.addContent((JPanel)BTrek.getOpenMO());
            }
            BTrek.getOpenMO().newCOAction();
        } else if(source == menuCOSum){
            CloseOpenedWindows();
            if(!BTrek.getOpenMO().isShowing()){
                BTrek.getOpenMO().showFrame();
                BTrek.addContent((JPanel)BTrek.getOpenMO());
            }
            BTrek.getOpenMO().COSummaryAction();
        } 
//        else if(source == menuBundlePrint){
//            CloseOpenedWindows();
//            BTrek.getBundlePrintQueue().showFrame();
//        }
        // production menu
        else if(source == menuCentralize){
            //CloseOpenedWindows();
            //BTrek.getProdCentr().setAlwaysOnTop(true);
            //BTrek.getProdCentr().showFrame();
         //   else if(source == menuCentralize){ 
            CloseOpenedWindows();
            BTrek.getProdCentr().showFrame(); // optional if needed for init
            BTrek.addContent((JPanel)BTrek.getProdCentr());  // ? THIS LINE
//}
        }else if(source == menuEmpLog){
            CloseOpenedWindows(); 
            BTrek.getEmpLog().setAlwaysOnTop(true);
            BTrek.getEmpLog().showFrame();
        } else if(source == menuProdPlanner){
            CloseOpenedWindows();
            BTrek.getProdPlanner().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdPlanner());
        } else if(source == menuNewProd){
            CloseOpenedWindows();
            BTrek.getNewProd().showFrame();
            BTrek.addContent((JPanel)BTrek.getNewProd());
        } else if(source == menuProdAssign){
            CloseOpenedWindows();
            //DebugLog("ProductionAssignment.java, Trace 1");
//            if(BTrek.getBuf_Type().equals("UNLOAD")){
//               BTrek.bootUnloadStnAssign();
//                BTrek.getUnProdAssign().showFrame();
//            }else{
                BTrek.bootProdAssign();
                //DebugLog("ProductionAssignment.java, Trace 2");
                BTrek.getProdAssign().showFrame();
                //DebugLog("ProductionAssignment.java, Trace 3");
                BTrek.addContent((JPanel)BTrek.getProdAssign());
                //DebugLog("ProductionAssignment.java, Trace 4");
//            }
        } else if(source == menuCurProdBalance){
            CloseOpenedWindows();
            BTrek.getProdBalance().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdBalance());
        } else if(source == menuProdThruPut){
            CloseOpenedWindows();
            BTrek.bootProdThruPut();
            BTrek.getProdThruPut().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdThruPut());
//        } else if(source == menuCentralize){ //Fiza 051125 CR - start
//            CloseOpenedWindows();
//            BTrek.bootCentralizeReport();
//            BTrek.getCentralizeReport().showFrame();
//            BTrek.addContent((JPanel)BTrek.getCentralizeReport());   
            //Fiza 051125 CR - end
        } else if(source == menuProdCompletion){
            CloseOpenedWindows();
            BTrek.getProdCompletion().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdCompletion());
        } else if(source == menuProdRestoreComp){
            CloseOpenedWindows();
            BTrek.getProdRestoreComp().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdRestoreComp());
        } else if(source == menuMOProdReport){
            CloseOpenedWindows();
            BTrek.get_empdata().clearfile_multiple("D:\\SMARTMRT\\SMC_Report_Payroll","SMC_Report_Payroll_multiple.txt");
            BTrek.get_empdata().Report_payroll_multiple("D:\\SMARTMRT\\SMC_Report_Payroll\\");
            BTrek.getMOProdReport().showFrame();
            BTrek.addContent((JPanel)BTrek.getMOProdReport());
        }
        // Skill
        else if(source == menuSkillByOp){
            CloseOpenedWindows();
            BTrek.get_empdata().clearfile_multiple("D:\\SMARTMRT\\SMC_Report_Payroll","SMC_Report_Payroll_multiple.txt");
            BTrek.get_empdata().Report_payroll_multiple("D:\\SMARTMRT\\SMC_Report_Payroll\\");
            BTrek.getOperationSkill().setAlwaysOnTop(true);
            BTrek.getOperationSkill().showFrame();
        } else if(source == menuSkillByEmp){
            CloseOpenedWindows();
            BTrek.get_empdata().clearfile_multiple("D:\\SMARTMRT\\SMC_Report_Payroll","SMC_Report_Payroll_multiple.txt");
            BTrek.get_empdata().Report_payroll_multiple("D:\\SMARTMRT\\SMC_Report_Payroll\\");
            BTrek.getEmployeeSkill().setAlwaysOnTop(true);
            BTrek.getEmployeeSkill().showFrame();
        }
        //Inspection
        else if(source == menuBundleInsp)	{
            CloseOpenedWindows();
            BTrek.getTrackBundle().setAlwaysOnTop(true);
            BTrek.getTrackBundle().showFrame();
        } else if(source == menuEmpInsp){
            CloseOpenedWindows();
            //DebugLog("EmpInspection.java(Inspect),Trace 1\n"); //added fiza
            BTrek.getEmpInsp().setAlwaysOnTop(true);
            //DebugLog("EmpInspection.java(Inspect),Trace 2\n"); //added fiza
            BTrek.getEmpInsp().showFrame();
            //DebugLog("EmpInspection.java(Inspect),Trace 3\n"); //added fiza
        } 
        else if(source == menuStationStatus){
            CloseOpenedWindows();
            BTrek.getAllStationStatus().setAlwaysOnTop(true);
            BTrek.getAllStationStatus().showFrame();
            //BTrek.getAllStationStatus().toBack();
            //BTrek.getAllStationStatus().toFront();
        } 
        //150822 Fiza - Clear Hanger
        else if(source == menuClrHgr){
            CloseOpenedWindows();
            BTrek.getclrHgr().setAlwaysOnTop(true);
            BTrek.getclrHgr().showFrame();
        }
        //150822 Fiza - Clear Hanger
        else if(source == menuBufferStationStatus){
            CloseOpenedWindows();
            //BTrek.getBufferStationStatus().setAlwaysOnTop(true);
            BTrek.getBufferStationStatus().showFrame();
        }
        
        else if(source == menuStationStatusByProduction){
            CloseOpenedWindows();
            BTrek.getStationStatusByProduction().setAlwaysOnTop(true);
            BTrek.getStationStatusByProduction().showFrame();
        }
        //QC
//        else if(source == menuRejectDB){
//            CloseOpenedWindows();
//            BTrek.getGeneralReject().showFrame();
//        }
        else if(source == menuRejectMatEWDB){
            CloseOpenedWindows();
            BTrek.getQCRejectDb().setAlwaysOnTop(true);
            BTrek.getQCRejectDb().showFrame();
        }
//        else if(source == menuQCRec){
//            CloseOpenedWindows();
//            BTrek.getDefectEntry().showFrame();
//        } 
        else if(source == menuQCReport){
            CloseOpenedWindows();
            BTrek.getQCReport().showFrame();
            BTrek.addContent((JPanel)BTrek.getQCReport());
        } else if(source == menuQCEmpReport){
            CloseOpenedWindows();
            BTrek.getQCEmpReport().showFrame();
            BTrek.addContent((JPanel)BTrek.getQCEmpReport());
        } 
//        else if(source == menuRWBundle){
//            CloseOpenedWindows();
//            BTrek.getNewReworkBundle().showFrame();
//        }
        //Edit
        else if(source == menuEditCurRecord){
            CloseOpenedWindows();
            BTrek.getCurProdEdit().showFrame();
            BTrek.addContent((JPanel)BTrek.getCurProdEdit());
        }
        /* //Hide at the moment
        else if(source == menuEditRecord){
            CloseOpenedWindows();
            BTrek.getProdEdit().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdEdit());
        } 
        */
        else if(source == menuRemovePrev_Ewl){
            CloseOpenedWindows();
            if (BTrek.getRemovePREV_EWL() == null){
                BTrek.bootRemovePREV_EWL();
            }
            BTrek.getRemovePREV_EWL().setAlwaysOnTop(true);
            BTrek.getRemovePREV_EWL().showFrame();
       }
        //payroll
        else if(source == menuPayroll){
            CloseOpenedWindows();
            BTrek.get_empdata().clearfile_multiple("D:\\SMARTMRT\\SMC_NowDuration","SMC_NowDuration_multiple.txt");
            BTrek.get_empdata().Report_NowDuration_multiple("D:\\SMARTMRT\\SMC_NowDuration\\");
            BTrek.bootPayroll();
            BTrek.getPayroll().showFrame();
            BTrek.addContent((JPanel)BTrek.getPayroll());
        }
        //tool
        else if(source == menuSaveEmpLog){
            BTrek.getAllStationStatus().printAttend();
        } else if(source == menuChangeBundle){
            CloseOpenedWindows();
            BTrek.getChangeBundle().setAlwaysOnTop(true);
            BTrek.getChangeBundle().showFrame();
        }
        //load hanger
        else if(source == menuQtyLotAssign){
            CloseOpenedWindows();
            BTrek.getQtyLotAssign().showFrame();
        } else if(source == menuCreateHangerCard){
            CloseOpenedWindows();
            BTrek.getCreateHangerCard().showFrame();
        } else if(source == menuViewLoadHanger){
            CloseOpenedWindows();
            BTrek.getViewLoadHanger().showFrame();
        } 
//        else if(source == menuTXBundle2Hanger){
//            CloseOpenedWindows();
//            BTrek.getTXBundle2Hanger().showFrame();
//        } 
//        else if(source == menuCreateNewBundle){
//            CloseOpenedWindows();
//            BTrek.getCreateNewBundle().showFrame();
//        } 
        else if(source == menuViewLoadBundle){
            CloseOpenedWindows();
            BTrek.getViewLoadBundle().showFrame();
        }
        //Help menu
        else if(source == menuAbtSMRT){
            CloseOpenedWindows();
            BTrek.getAbtMenu().setAlwaysOnTop(true);
            BTrek.getAbtMenu().showFrame();
        }
        //backup menu
        else if(source == menuDBBkup){
            CloseOpenedWindows();
            DBBkupRestore.DBBkup();
        } 
        else if(source == menuDBRestore){
            CloseOpenedWindows();
            DBBkupRestore.DBRestore();
        }
        //temporary remove restore
        else if(source == menuResetDB){
            CloseOpenedWindows();
            Database_Reset.resetActivate();
        }
        else if(source == menuCleanDB){
            CloseOpenedWindows();
            Database_Clean.cleanActivate();
        }
    }
    /******************************
     * Set enabled menu functions
     ******************************/
    //added fiza debug
    private void DebugLog(String strMsg) { //added by fiza 161121 //Edit by Yuha 16 01 2026
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
try {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");

        LocalDateTime now = LocalDateTime.now();
        String strDate = dtf.format(now);
        String strDateTime = dtf2.format(now);

        // Log folder
        String logDir = "D:\\V20Logs";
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
    
    //end added fiza debug
    public void setBkupRestoreEnabled(boolean flag){
        DBGrpMenu.setEnabled(flag);
    }
    public void setAllDatabaseEnabled(boolean flag){
        databaseMenu.setEnabled(flag);
    }
    public void setCuttingRmEnabled(boolean flag){
        cuttingMenu.setEnabled(flag);
        inspectionMenu.setEnabled(true);
    }
    public void setProductionEnabled(boolean flag){
        productionMenu.setEnabled(flag);
        inspectionMenu.setEnabled(true);
        menuStationStatus.setEnabled(flag);
        menuStationStatusByProduction.setEnabled(flag);
    }
    public void setSkillEnabled(boolean flag){
        skillMenu.setEnabled(flag);
    }
    public void setPayrollEnabled(boolean flag){
        payrollMenu.setEnabled(flag);
    }
    public void setEditRecEnabled(boolean flag){
        editRecMenu.setEnabled(flag);
    }
    public void setQCEnabled(boolean flag){
        QCMenu.setEnabled(flag);
    }
    public void setToolEnabled(boolean flag){
        toolMenu.setEnabled(flag);
    }
    // -------- check for enable status -------------
    public boolean isEditRecEnabled(){
        return editRecMenu.isEnabled();
    }
    // --------- set enabled subMenu ----------------
    public void setLoginEnabled(boolean flag){
        menuLogin.setEnabled(flag);
        menuLogout.setEnabled(!flag);
    }
    public void setUserAccEnabled(boolean flag){
        menuUserAcc.setEnabled(flag);
    }
    public void setGlobalSetupEnabled(boolean flag){
        menuGlobalSetup.setEnabled(flag);
    }
    public void setWkShiftEnabled(boolean flag){
        menuWkShift.setEnabled(flag);
    }
    public void setMainDatabaseEnabled(boolean flag){
        menuMainCode.setEnabled(flag);
        menuMachCode.setEnabled(flag);
        menuOpCode.setEnabled(flag);
        menuDesignCode.setEnabled(flag);
        menuColor.setEnabled(flag);
        menuSize.setEnabled(flag);
    }
  //  public void setProdCentr(boolean flag){
  //      menuCentralize.setEnabled(flag);
  //  } //Yuha 13 01 2026
    public void setEmployeeEnabled(boolean flag){
        menuEmployee.setEnabled(flag);
    }
    public void setOffDayEnabled(boolean flag){
        menuOffDay.setEnabled(flag);
    }
    public void setPayCatEnabled(boolean flag){
        menuPayCat.setEnabled(flag);
    }
    public void setHideOffDayEnabled(boolean flag){
        menuHideOffDay.setEnabled(flag);
    }
    public void setChangeBundleEnabled(boolean flag){
        menuChangeBundle.setEnabled(flag);
    }
    public void setAllMenuEnabled(boolean flag){
        setBkupRestoreEnabled(flag);
        setAllDatabaseEnabled(flag);
        setCuttingRmEnabled(flag);
        setProductionEnabled(flag);
        setSkillEnabled(flag);
        setPayrollEnabled(flag);
        setEditRecEnabled(flag);
        setQCEnabled(flag);
        setUserAccEnabled(flag);
        setGlobalSetupEnabled(flag);
        setWkShiftEnabled(flag);
        setToolEnabled(flag);
        setMainDatabaseEnabled(flag);
       // setProdCentr(flag); //Yuha 13 01 2026
        setEmployeeEnabled(flag);
        setOffDayEnabled(flag);
        setPayCatEnabled(flag);
        setChangeBundleEnabled(flag);
        setHideOffDayEnabled(flag);
    }
    
    static public void CloseOpenedWindows() {
        java.awt.Window win[] =  java.awt.Window.getWindows(); 
            for(int i=0;i<win.length;i++)
            { 
                int index= win[i].getClass().toString().lastIndexOf(".");
                String frameName=win[i].getClass().toString().substring(index+1);
                if(frameName.equals("MainFrame"))continue; 
                win[i].dispose(); 
            } 
            BTrek.getContentPane().removeAll();
            BTrek.getContentPane().updateUI();
     }
}

