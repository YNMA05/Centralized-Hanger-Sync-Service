// $Id: SMRTToolBar.java,v 1.5 2006/01/19 00:56:06 Singapore Machinery Exp $

/*********************************************************
 * Copyright (c) 2003 Singapore Machinery Co. Pte. Ltd. All Rights Reserved.
 *
 * Date: 6 Apr 2004
 * Created By Singapore Machinery P.
 *
 * ToolBar for the Cutting Department Software
 * Build based on the use of JGoodies library and Java swing classes
 *********************************************************/
package com.smartmrt.main.views;

import com.smartmrt.BTrek;
import java.awt.event.*;
import javax.swing.*;
import java.io.File;
import javax.help.*;  // for help System
import com.jgoodies.looks.*;
import com.jgoodies.looks.plastic.*;
import com.jgoodies.swing.util.*;
/***
 * Class that create the toolbar for the BTrek System
 */
public class SMRTToolBar extends JToolBar
            implements ActionListener
{
    //fields
    JToolBar toolBar;
    public ToolBarButton tcpsvr;
    ToolBarButton empTBB, wkShiftTBB,motor,motoroff,tcpclient,connectbtn,refresh;
    ToolBarButton MOTBB, openMOTBB;
    ToolBarButton ProdPlannerTBB;
    ToolBarButton newProdTBB, prodAssignTBB, prodBalTBB, prodThruPutTBB;
    ToolBarButton QCRecTBB, QCReportTBB;
    ToolBarButton payrollTBB;
    ToolBarButton bundleInspTBB;
    ToolBarButton helpTBB;
    //JButton connectbtn;
    //constructor
    public SMRTToolBar(){
        toolBar = this;
        buildToolBar();
        setAllMenuEnabled(false);
    }
    public ToolBarButton gettcpsvr(){return tcpsvr;}
    /**
     * Creates, configures, and composes the tool bar (icon bar).
    */
    private void buildToolBar() {
        System.out.println("Building tool bar .... ");
        // Set the rollover property.
        toolBar.putClientProperty("JToolBar.isRollover", Boolean.TRUE);
        // Set a hint so that JGoodies Looks detect it as being in the header.
        toolBar.putClientProperty(Options.HEADER_STYLE_KEY, HeaderStyle.BOTH);
        // Unlike the default, use a separator border.
        toolBar.putClientProperty(PlasticLookAndFeel.BORDER_STYLE_KEY,
                                  BorderStyle.SEPARATOR);
        String imagePath = "images/toolbarSeparator.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        imageFileExists(imagePath);
        motor = createToolBarButton("motoron");
        motoroff = createToolBarButton("motoroff");
        empTBB = createToolBarButton("emp");
        wkShiftTBB = createToolBarButton("wkShift");
        MOTBB = createToolBarButton("MO");
        openMOTBB = createToolBarButton("openMO");
        ProdPlannerTBB = createToolBarButton("ProdPlanner");
        newProdTBB = createToolBarButton("newProd");
        prodAssignTBB = createToolBarButton("prodAssign");
        prodBalTBB = createToolBarButton("prodBal");
        prodThruPutTBB = createToolBarButton("prodThruPut");
        QCRecTBB = createToolBarButton("QCRecord");
        QCReportTBB = createToolBarButton("QCReport");
        payrollTBB = createToolBarButton("payroll");
        bundleInspTBB = createToolBarButton("bundleInsp");
        helpTBB = createToolBarButton("help");
        tcpsvr = createToolBarButton("tcpsvr");
        tcpclient = createToolBarButton("tcpclient");
         refresh = createToolBarButton("refresh");
        connectbtn = createToolBarButton("tcpconnection");
      
        
        toolBar.add(motor);
        toolBar.add(motoroff);
        toolBar.add(empTBB);
        toolBar.add(wkShiftTBB);
        toolBar.add(new JLabel(icon));
        toolBar.add(MOTBB);
        toolBar.add(openMOTBB);
        toolBar.add(new JLabel(icon));
        toolBar.add(ProdPlannerTBB);
        toolBar.add(newProdTBB);
        toolBar.add(prodAssignTBB);
        toolBar.add(prodBalTBB);
        toolBar.add(prodThruPutTBB);
        toolBar.add(payrollTBB);
        toolBar.add(new JLabel(icon));
        toolBar.add(bundleInspTBB);
        toolBar.add(QCReportTBB);
        toolBar.add(new JLabel(icon));
        // toolBar.add(tcpclient);
         
        //toolBar.add(connectbtn);
        toolBar.add(refresh);
    }
    /**
     * Build all the tool bar buttons for the tool bar
     */
    private ToolBarButton createToolBarButton(String iconName){
        ToolBarButton newTBB;
        ImageIcon newIcon;
        String rootDir = BTrek.getIconPath()+"24x24/";
        String path;
        String toolTipText;
        System.out.println("Building ICON in the toolbar: "+iconName);
        if(iconName.equals("motoron")){       //add motor
            path = rootDir+"start.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBEmpDB1");
            newTBB.addActionListener(this);
            newTBB.setToolTipText(toolTipText);
        }
        else if(iconName.equals("motoroff")){       //add motoroff
            path = rootDir+"offmotor.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBEmpDB2");
            newTBB.addActionListener(this);
            newTBB.setToolTipText(toolTipText);
            System.out.println("OFFFMOTOR");
        }
        else if(iconName.equals("emp")){
            path = rootDir+"user.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBEmpDB");
            newTBB.addActionListener(this);
            newTBB.setToolTipText(toolTipText);
        }
       else if(iconName.equals("wkShift")){
            path = rootDir+"watch.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBWkShift");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("MO")){
            path = rootDir+"mo.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBNewMO");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("openMO")){
            path = rootDir+"openmo.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBOpenMO");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("ProdPlanner")){
            path = rootDir+"opassign.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBProdPlanner");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("newProd")){
            path = rootDir+"addfolder.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBNewProd");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("prodAssign")){
            path = rootDir+"stassign3.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBProdAssign");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("prodBal")){
            path = rootDir+"barGraph.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBCurProd");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("prodThruPut")){
            path = rootDir+"graph.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBProdReport");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("payroll")){
            path = rootDir+"payroll.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBPayroll");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("QCRecord")){
            path = rootDir+"reg.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBQCRec");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("QCReport")){
            path = rootDir+"QCChart.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBQCReport");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("bundleInsp")){
            path = rootDir+"bundleInsp.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBBundleInsp");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("print")){
            path = rootDir+"printer.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBPrint");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else if(iconName.equals("help")){
            path = rootDir+"help.gif";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = BTrek.getRBString("TBHelp");
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(new CSH.DisplayHelpFromSource(BTrek.getHelp().getHp()));
        }
         else if(iconName.equals("tcpsvr")){
            if(BTrek.gettcpsvr()==null)
            {
                path = rootDir+"user.png";
            }
            else
            {
             path =BTrek.gettcpsvr().iconstatus();//.iconstatus();
            }
            if (path.equals(""))
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = "tcpserver";
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
         }
         else if(iconName.equals("tcpconnection")){
            path = rootDir+"refresh.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = "tcpconnection";
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
         
          else if(iconName.equals("refresh")){
            path = rootDir+"refreshsql.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = "Refresh Report";
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
          
          
          else if(iconName.equals("tcpclient")){
            path = rootDir+"user.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = "tcpclient";
            newTBB.setToolTipText(toolTipText);
            newTBB.addActionListener(this);
        }
        else {
            path = rootDir+"help2.png";
            imageFileExists(path);
            newIcon = new ImageIcon(path);
            newTBB = new ToolBarButton(newIcon);
            toolTipText = "Unknown icon added!!";
            newTBB.setToolTipText(toolTipText);
        }
        return newTBB;
    }
    /**
     * check and printout if the image file exists
     */
    private void imageFileExists(String filename){
        File imagefile = new File(filename);
        if (!imagefile.exists()) {
            System.out.println("Image file not found: "+filename);
        }
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        if(source==motor)
        {
            BTrek.bootMotorCode();//.getMotorCode();
            BTrek.gettcpclient().sendData("motor=1");
        }
         if(source==motoroff)
        {
             BTrek.bootMotoroffCode();//.getMotorCode();
        }
        else if(source == empTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.getEmployeeCode().showFrame();
        }
        else if(source == wkShiftTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.getWorkShift().showFrame();
        }
        else if(source == MOTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.getMO().showFrame();
            BTrek.addContent((JPanel)BTrek.getMO());
        }
        else if(source == openMOTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.getOpenMO().showFrame();
            BTrek.addContent((JPanel)BTrek.getOpenMO());
        }
        else if(source == ProdPlannerTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.getProdPlanner().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdPlanner());
        }
        else if(source == newProdTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.getNewProd().showFrame();
            BTrek.addContent((JPanel)BTrek.getNewProd());
        }
        else if(source == prodAssignTBB){
            SMRTMenuBar.CloseOpenedWindows();
//            if(BTrek.getBuf_Type().equals("UNLOAD")){
//               BTrek.bootUnloadStnAssign();
//                BTrek.getUnProdAssign().showFrame();
//            }else{
                BTrek.bootProdAssign();
                BTrek.getProdAssign().showFrame();
                BTrek.addContent((JPanel)BTrek.getProdAssign());
//            }
//            BTrek.getProdAssign().showFrame();
//            BTrek.addContent((JPanel)BTrek.getProdAssign());
        }
        else if(source == prodBalTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.getProdBalance().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdBalance());
        }
        else if(source == prodThruPutTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.bootProdThruPut();
            BTrek.getProdThruPut().showFrame();
            BTrek.addContent((JPanel)BTrek.getProdThruPut());
        }
        else if(source == payrollTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.bootPayroll();
            BTrek.getPayroll().showFrame();
            BTrek.addContent((JPanel)BTrek.getPayroll());
        }
//        else if(source == QCRecTBB){
//            SMRTMenuBar.CloseOpenedWindows();
//            BTrek.getDefectEntry().showFrame();
//        }
        else if(source == QCReportTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.getQCReport().showFrame();
            BTrek.addContent((JPanel)BTrek.getQCReport());
        }
        else if(source == bundleInspTBB){
            SMRTMenuBar.CloseOpenedWindows();
            BTrek.getTrackBundle().showFrame();
        }
        if(source==tcpsvr)
        {
            BTrek.boottcpsvr();
        }
        if(source==tcpclient)
        {
            BTrek.boottcpclient();
        }
         if(source==connectbtn)
        {
            //BTrek.boottcpclient();
           BTrek.gettcpclient().closeConnection();
           BTrek.boottcpclient();
        }
         
         if(source==refresh)
        {
            BTrek.refresh();
           
        }
         
         
    }
    public void setAllDatabaseEnabled(boolean flag){
        //nothing
    }
    public void setCuttingRmEnabled(boolean flag){
        MOTBB.setEnabled(flag);
        openMOTBB.setEnabled(flag);
    }
    public void setProductionEnabled(boolean flag){
        ProdPlannerTBB.setEnabled(flag); 
        newProdTBB.setEnabled(flag);
        prodAssignTBB.setEnabled(flag);
        prodBalTBB.setEnabled(flag);
        prodThruPutTBB.setEnabled(flag);
        bundleInspTBB.setEnabled(true); //trackBundle toolIcon is enabled for all occasions
    }
    public void setSkillEnabled(boolean flag){
        //nothing
    }
    public void setPayrollEnabled(boolean flag){
        payrollTBB.setEnabled(flag);
    }
    public void setEditRecEnabled(boolean flag){
        //nothing
    }
    public void setQCEnabled(boolean flag){
        QCRecTBB.setEnabled(flag);
        QCReportTBB.setEnabled(flag);
    }
    // --------- set enabled subMenu ----------------
    public void setLoginEnabled(boolean flag){
        //nothing
    }
    public void setUserAccEnabled(boolean flag){
        //nothing
    }
    public void setGlobalSetupEnabled(boolean flag){
        //nothing
    }
    public void setWkShiftEnabled(boolean flag){
        wkShiftTBB.setEnabled(flag);
    }
    public void settcpsvrEnabled(boolean flag){
        tcpsvr.setEnabled(flag);
    }
    public void settcpclientEnabled(boolean flag){
        tcpclient.setEnabled(flag);
    }
    public void setMainDatabaseEnabled(boolean flag){
        //nothing
    }
    public void setEmployeeEnabled(boolean flag){
        empTBB.setEnabled(flag);
    }
    public void setOffDayEnabled(boolean flag){
        //nothing
    }
    public void setPayCatEnabled(boolean flag){
        //nothing
    }
    public void setHideOffDayEnabled(boolean flag){
        //nothing
    }
    public void setAllMenuEnabled(boolean flag){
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
        settcpsvrEnabled(flag);
        settcpclientEnabled(flag);
        setMainDatabaseEnabled(flag);
        setEmployeeEnabled(flag);
        setOffDayEnabled(flag);
        setPayCatEnabled(flag);
        setHideOffDayEnabled(flag);
    }
}
