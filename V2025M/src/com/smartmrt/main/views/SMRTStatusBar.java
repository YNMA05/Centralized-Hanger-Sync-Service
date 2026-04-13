// $Id: SMRTStatusBar.java,v 1.5 2006/01/19 00:56:06 Singapore Machinery Exp $

/*********************************************************
 * Copyright (c) 2003 Singapore Machinery Co. Pte. Ltd. All Rights Reserved.
 *
 * Date: 6 Apr 2004
 * Created By Singapore Machinery P.
 *
 * BTrek Cutting Department Software
 * Build based on the use of JGoodies library and Java swing classes
 *********************************************************/

package com.smartmrt.main.views;

import com.smartmrt.BTrek;
import com.smartmrt.main.setup.*;
import java.util.*;
import java.text.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.text.SimpleDateFormat;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.border.*;

import java.sql.*;  //import all the JDBC classes
import java.io.File;

import com.jgoodies.looks.*;
import com.jgoodies.looks.plastic.*;
import com.jgoodies.looks.plastic.theme.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.io.File;
import java.awt.Image;
import javax.imageio.ImageIO;

/***
 * Class that create the statusBar for the BTrek Cutting Department
 */

public class SMRTStatusBar extends JPanel
{
    JPanel statusBar;
    //JToolBar statusBar;
    JFrame hangerinspection;
    JLabel curWkShiftL = new JLabel("    "+BTrek.getRBString("StatusProdLine")+": "+BTrek.getProductionLine());
    Calendar currentDate = Calendar.getInstance();
   
    Date curWkDate; int workShift; String extraMsg; boolean isHoliday;
    // String dateNow = formatter.format(todaydate);
    javax.swing.Timer refreshTimer;
       //refreshTimer = new javax.swing.Timer(getRefreshTime(), refreshPerformer);
    String HangerInspection = "SELECT HANGERINSPECTION FROM PUSHERCOUNTER WHERE Prodline=? ";
       String hanger_inspe="";
       PreparedStatement psHangerInspection;
   
    //constructor
    public SMRTStatusBar(){
       
        
        statusBar = this;
      //  this.refreshTimer.start();
       // getRefreshTime();
        statusBar.setBorder(new BevelBorder(BevelBorder.LOWERED));
        buildStatusBar();
        refreshTimer.start();
       //  BTrek.getTrackBundle().showFrame();
       
    }

    /**
     * Creates, configures, and composes the status bar.
     */
    private void buildStatusBar() {
        System.out.println("Building status bar .... ");

        /***
         * set the status bar properties
         */

        statusBar.setLayout(new BorderLayout());
        /*
        // Set the rollover property.
               statusBar.putClientProperty("JToolBar.isRollover", Boolean.TRUE);
               // Set a hint so that JGoodies Looks detect it as being in the header.
               statusBar.putClientProperty(Options.HEADER_STYLE_KEY, HeaderStyle.SINGLE);
               // Unlike the default, use a separator border.
               statusBar.putClientProperty(PlasticLookAndFeel.BORDER_STYLE_KEY,
        			  BorderStyle.SEPARATOR);
        */

        /***
         * create the status bar components
         */

        // copyright label
        int year = Calendar.getInstance().get(Calendar.YEAR); //Fiza Added 160322
        JLabel copyRightLabel = new JLabel("\u00a9 2003-"+year+" Singapore Machinery Company Pvt. Ltd"); //Fiza 160322
        
        // clock label -- it will be updated by a clock thread class
        String imagePath = "images/clkBkgrd.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        imageFileExists(imagePath);

        // 	JLabel clockLabel = new JLabel(" ",
        // 				       icon,
        // 				       SwingConstants.RIGHT);

        JLabel clockLabel = new JLabel(" ",
                                       null,
                                       SwingConstants.RIGHT);
        // clockLabel.setBorder(new CompoundBorder(new BevelBorder(BevelBorder.LOWERED),
        // 						new EmptyBorder(2,2,2,2)));

        //Set the position of the text, relative to the icon:
        clockLabel.setVerticalTextPosition(JLabel.CENTER);


        //Clock statusClock = new Clock(clockLabel);

        JPanel statusPane = new JPanel();
        statusPane.setLayout(new BorderLayout());

        //statusPane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.gray),
        //							BorderFactory.createEmptyBorder(0, 6, 0, 6)));

        statusPane.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 6));

        statusPane.add(copyRightLabel, BorderLayout.WEST);
        statusPane.add(curWkShiftL, BorderLayout.EAST);
        //statusPane.add(clockLabel, BorderLayout.EAST);

        statusBar.add(statusPane, BorderLayout.CENTER);

        ActionListener refreshPerformer = new ActionListener() {
                                              public void actionPerformed(ActionEvent evt) {
                //Vector newVec= new Vector();                                 
                 
                workShift= BTrek.getWorkShift().getCurWkShift();
               // BTrek.getWorkShift().findCurWkDateNShift(newVec);
            BTrek.getStatusBar().setCurWorkShift(curWkDate,workShift , "", isHoliday);
           //HangerInspec();
             //BTrek.getTrackBundle().showFrame();
                                              }
                                          };
              refreshTimer = new javax.swing.Timer(1000, refreshPerformer);


    }
  public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
       // getRefreshTime();
          refreshTimer.setInitialDelay(1000);
          refreshTimer.setDelay(1000);
          refreshTimer.stop(); //restart the timer
          refreshTimer.start();
          
  }

/*  public void HangerInspec(){
       
        try {
            psHangerInspection = BTrek.getDB().getPreStat(HangerInspection);
            psHangerInspection.setString(1, BTrek.getProductionLine());
            ResultSet rs_cur = psHangerInspection.executeQuery();
            while(rs_cur.next()){
                hanger_inspe = rs_cur.getString("HANGERINSPECTION");
            }rs_cur.close();
            if(hanger_inspe.equals("Y")){
             //   BTrek.getTrackBundle().showFrame();
            }
        } catch (SQLException ex) {
            Logger.getLogger(SMRTStatusBar.class.getName()).log(Level.SEVERE, null, ex);
        }
  }*/
    /**
     * check and printout if the image file exists
     */
    private void imageFileExists(String filename){
        File imagefile = new File(filename);
        if (!imagefile.exists()) {
            System.out.println("Image file not found: "+filename);
        }
    }
int i=0;
    public void setCurWorkShift(Date curWkDate, int workShift, String extraMsg, boolean isHoliday){
        String holidayStr = "";
        Date todaydate = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat ("hh:mm:ss a  EEE dd/MM/yyyy");
        String dateNow = formatter.format(todaydate.getTime());
        curWkDate= todaydate;
        int shiftDueDuration = BTrek.getWorkShift().getShiftDueDuration();
        String fontcolordue = "";
       
       //BTrek.boottcpsvr();
       if(shiftDueDuration>10){
           fontcolordue="<FONT COLOR=BLUE>";
       }
       else  {
           fontcolordue="<FONT COLOR=RED>";
       }
        if(isHoliday)
            holidayStr = " (Holiday)";

        if(workShift >= 100){
            curWkShiftL.setText("<HTML>"+extraMsg+
                                "&nbsp&nbsp&nbsp   "+fontcolordue + BTrek.getRBString("duetime")+": "+shiftDueDuration+"mins|  </FONT>"+
                                "&nbsp&nbsp&nbsp    <FONT COLOR=BLUE>   "+BTrek.getRBString("currenttime")+todaydate+holidayStr+"</FONT>"+
                                "&nbsp&nbsp&nbsp    "+BTrek.getRBString("StatusProdLine")+": <FONT COLOR=BLUE>"+BTrek.getProductionLine()+"</FONT>"+
                                "&nbsp&nbsp&nbsp    "+BTrek.getRBString("StatusWkShift")+": <FONT COLOR=BLUE>"+String.valueOf((workShift/100))+
                                " (OverTime)</FONT></HTML>");
        }
        else if(workShift > 0){     //formatter.format(curWkDate)
            curWkShiftL.setText("<HTML>"+extraMsg+
                                "&nbsp&nbsp&nbsp    "+ fontcolordue +BTrek.getRBString("duetime")+": "+shiftDueDuration+"mins|  </FONT>"+
                                "&nbsp&nbsp&nbsp    <FONT COLOR=BLUE>   "+BTrek.getRBString("currenttime")+dateNow+holidayStr+"</FONT>"+
                                "&nbsp&nbsp&nbsp    "+BTrek.getRBString("StatusProdLine")+": <FONT COLOR=BLUE>"+BTrek.getProductionLine()+"</FONT>"+
                                "&nbsp&nbsp&nbsp    "+BTrek.getRBString("StatusWkShift")+": <FONT COLOR=BLUE>"+String.valueOf(workShift)+
                                "</FONT></HTML>");
        }
        else{
            curWkShiftL.setText("<HTML>"+extraMsg+
                                "&nbsp&nbsp&nbsp    <FONT COLOR=RED> "+BTrek.getRBString("duetime")+": "+shiftDueDuration+"mins|  </FONT>"+
                                "&nbsp&nbsp&nbsp    <FONT COLOR=RED>   "+BTrek.getRBString("currenttime")+dateNow+holidayStr+"</FONT>"+
                                "&nbsp&nbsp&nbsp    "+BTrek.getRBString("StatusProdLine")+": <FONT COLOR=RED>"+BTrek.getProductionLine()+"</FONT>"+
                                "&nbsp&nbsp&nbsp    "+BTrek.getRBString("StatusWkShift")+": <FONT COLOR=RED>NIL"+
                                "</FONT></HTML>");
        }
//       //  BTrek.runActKeyChk_4nd();
////       CheckingSecuritykey();
//        i++;
//        if(i==5){
//            BTrek.bootchk_Sec_key();
//            BTrek.getchk_Sec_key().CheckRockey(BTrek.getActivationKey());
//            i=0;
//        }
    }


   
//BTrek
}

class Clock extends Thread {
    //label component will be updated by clock
    JLabel displayClk;

    public Clock(JLabel displayLabel) {
        super("SMRTClock");
        displayClk = displayLabel;
        // BTrek.getStatusBar().setCurWorkShift(curWkDate,workShift , "", isHoliday);
        this.start();
    }
    public void run() {
        while(true) {
            showClk();
            //set the next time the thread run again
            try {
                sleep(1);
            } catch (InterruptedException e) {}
        }
    }

    public void showClk(){
        // display clock value
//         Image icon = null;
//        try {       
//            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
//        } catch (IOException ex) {
//            Logger.getLogger(SMRTStatusBar.class.getName()).log(Level.SEVERE, null, ex);
//        }
//        setIconImage(icon);

        Calendar cal = Calendar.getInstance();
        Date now = cal.getTime();
        // format it and display it

        String formatPattern = "EEE d/MM/yyyy, h:mm a";
        SimpleDateFormat DateTimeFormatter = new SimpleDateFormat(formatPattern);
        displayClk.setText(DateTimeFormatter.format(now));

    }

}

