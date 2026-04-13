// $Id: MainFrame.java,v 1.7 2006/04/03 09:49:00 Singapore Machinery Exp $

/*********************************************************
 * Copyright (c) 2003 Singapore Machinery Co. Pte. Ltd. All Rights Reserved.
 *
 * Date: 6 Apr 2004
 * Created By Singapore Machinery P.
 *
 * BTrek Cutting department software
 * Build based on the use of JGoodies library and Java swing classes
 *********************************************************/

package com.smartmrt.main.views;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.util.GregorianCalendar;

import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 * Class that create the entire BTrek BTrek GUI Frame to contain the
 * Menu, toolbar, content body of each GUI modules, and the Status Bar
 *
 * Note:
 * -------------------------------------------------------------------------
 * Need to create all the main component first before initialised MainFrame:
 * Menu, ToolBar, DesktopPane, and StatusBar
 * -------------------------------------------------------------------------
 **/

public class MainFrame extends JFrame
            implements WindowListener
{
    
    javax.swing.Timer refreshTimer;
//    javax.swing.Timer Record_refreshTimer;
    static JFrame waitFrame;
    
    JSplitPane splitPane;
    JPanel MainFramePane;
    //constructor
    public MainFrame(){
        //super("Smart MRT B-Trek: Cutting & Production");
        super(BTrek.getRBString("MainFrameTitle") + " V2025M");// + BTrek.getRBString("Version")); //19 Nov 21 fiza - StopLoad, (V20.237 - Log for HangerInspection), 310323 Bridge F
        
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
      
//            Image im = ImageIO.read(getClass().getResource("/com/smartmrt/resources/MRTlogo.png"));
//          
//        setIconImage(im);
            
        
        // EWLUTIL.initSQL();
 //EWLUTIL.updCurEWL();
        //add Internal frame Listener
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        //Make the big window be indented 50 pixels from
        //each edge of the screen
        int inset=0;
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)

//        int startX = (screenSize.width - 1024)/2;
//        int startY = (screenSize.height - 768)/2 - 15;
//        setBounds(startX, startY,
//                  1024,
//                  768);

        setBounds(0, inset, screenSize.width - inset*2,screenSize.height - 30);
        setExtendedState(MAXIMIZED_BOTH);
         

        //Insert MenuBar
        setJMenuBar(BTrek.getMenuBar());


        //Insert ToolBar, desktopPane (actual body content pane) and statusBar
        MainFramePane = new JPanel();
        MainFramePane.setLayout(new BorderLayout());
          //MainFramePane.setBackground(Color.BLUE);
        MainFramePane.add(BTrek.getToolBar(), BorderLayout.NORTH);
        MainFramePane.add(BTrek.getContentPane(), BorderLayout.CENTER);
        MainFramePane.add(BTrek.getStatusBar(), BorderLayout.SOUTH);
      
        setContentPane(MainFramePane);
        
        ActionListener refreshPerformer = new ActionListener() {
                                              public void actionPerformed(ActionEvent evt) {
                                                 
                                              if(BTrek.getAutoBackup()){
                                                DBBkupRestore.DBBkup();
                                              }    
                                              
                                              //run garbage collector to free up memory
                                              java.lang.Runtime.getRuntime().gc(); 
                                              
                                             }
                                          };
                                          
        
                                           
    	refreshTimer = new javax.swing.Timer(BTrek.getbackuptimer()*1000, refreshPerformer);
//        refreshTimer = new javax.swing.Timer(3600000, refreshPerformer);// backup every hour
        refreshTimer.start();
         
//        ActionListener Record_refreshPerformer = new ActionListener() {
//                                              public void actionPerformed(ActionEvent evt) {
//                                                  EWLUTIL.updCurEWL();
//                                                  EWLUTIL.movetotxt_bundleRecord(false);
//                                                  EWLUTIL.movetotxt_loadbundle();
//                                                 // EWLUTIL.movetotxt_QC();
//                                             }
//                                          };
//        Record_refreshTimer = new javax.swing.Timer(120000, Record_refreshPerformer);
//        Record_refreshTimer.start();
    }

    public void confirmClose(){
        boolean cfmClose = true;

		  // -- Do not check if employee is still log on
//        if(BTrek.getEmpLog() != null){
//            if(BTrek.getEmpLog().isEmpLogon()){
//                String confirmTxt = BTrek.getRBString("LogOffEmpMsg");
//                String confirmTitle = BTrek.getRBString("LogOffCfmTitle");
//
//                int optionType = JOptionPane.YES_NO_OPTION;
//                int msgType = JOptionPane.WARNING_MESSAGE;
//
//                int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
//                                    optionType, msgType);
//                if(selectedValue == 0){
//                    cfmClose = false;
//                    BTrek.getEmpLog().showFrame();
//                }
//            }
//        }

        if(cfmClose){

            String confirmTxt = BTrek.getRBString("CloseBTrekMsg");

            String confirmTitle = BTrek.getRBString("ExitConfirmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;

            int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                                optionType, msgType);
            if(selectedValue == 0){
                BTrek.getEmpLog().logoutserver();
		//export database for curwkdate when the software closes
                EWLUTIL.initSQL();  
                EWLUTIL.updCurEWL();
                ExportEWL.ExportIntegrationReport5(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport6(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport7(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport8(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport9(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportIntegrationReport10(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportQCEMPReport(BTrek.getWorkShift().getCurWkDate());
                 ExportEWL.ExportQCMOReport(BTrek.getWorkShift().getCurWkDate());
                    PDFReport.main1();
                    PDFReport.main();
                ExportEWL.ExportIntegrationReport(BTrek.getWorkShift().getCurWkDate());
                 ExportEWL.ExportIntegrationReport1(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportProductionReport(BTrek.getWorkShift().getCurWkDate());
                ExportEWL.ExportByDate(BTrek.getWorkShift().getCurWkDate());
                //print out the attendance of all employee after software is shut down
                if(BTrek.getAllStationStatus() != null)
                        BTrek.getAllStationStatus().printAttend();
               
                if(BTrek.getAutoBackup())
                    DBBkupRestore.DBBkup();   
                //close database access                                
                BTrek.close_DB_Access();
                //close UPD Server 
	        BTrek.getFrontendClient().close();
				
			
                //close with delay
                //System.exit(1);
                int closeDelay=1000;
                ActionListener exitDelay = new ActionListener() {
                                               public void actionPerformed(ActionEvent evt) {

													if(!DBBkupRestore.bkupInProcessFlag){
														System.exit(1);
													}
                                                   //System.out.println("refreshStart");
                                               }
                                           };

                javax.swing.Timer exitTimer = new javax.swing.Timer(closeDelay, exitDelay);
				exitTimer.setRepeats(true);
				exitTimer.start();
				
				//run finalise on all components
				//java.lang.Runtime.getRuntime().runFinalization(); 
				//java.lang.Runtime.getRuntime().gc(); 
				
                //close with no delay
                //System.exit(1);
                
                BTrek.gettcpclient().sendData("closeserver!");
            }

        }

    }
    public void confirmMainLoginClose(){
        boolean cfmClose = true;
        if(cfmClose){

            String confirmTxt = BTrek.getRBString("CloseBTrekMsg");

            String confirmTitle = BTrek.getRBString("ExitConfirmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;

            int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                                optionType, msgType);
            if(selectedValue == 0){
                EWLUTIL.initSQL();  
                    EWLUTIL.updCurEWL();						
                    ExportEWL.ExportByDate(BTrek.getWorkShift().getCurWkDate());
                    if(BTrek.getAllStationStatus() != null){
                            BTrek.getAllStationStatus().printAttend();
                    }

                    //print out the attendance of all employee after software is shut down
                    if(BTrek.getAllStationStatus() != null){
                            BTrek.getAllStationStatus().printAttend();
                    }

                    //back up database whenever the software closes
                    if(BTrek.getAutoBackup()){
                        DBBkupRestore.DBBkup();                                    
                    }

                //close database access                                
                BTrek.close_DB_Access();
                //close UPD Server 
	        BTrek.getFrontendClient().close();
                //close with delay
                int closeDelay=1000;
                ActionListener exitDelay = new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if(!DBBkupRestore.bkupInProcessFlag){
                                System.exit(1);
                        }
                        //System.out.println("refreshStart");
                    }
                };

                javax.swing.Timer exitTimer = new javax.swing.Timer(closeDelay, exitDelay);
                exitTimer.setRepeats(true);
                exitTimer.start();
                
                BTrek.gettcpclient().sendData("closeserver!");
            }

        }

    }




    private static void openWaitMessage(){
        try{
            waitFrame = new JFrame(BTrek.getRBString("CloseBTrekMsg"));
            waitFrame.setUndecorated(true);

            FormLayout layout = new FormLayout("10dlu, 180dlu, 10dlu",
                                               "10dlu, P, 10dlu");

            PanelBuilder builder = new PanelBuilder(layout);
            CellConstraints cc = new CellConstraints();

            //builder.addLabel("Closing BTrek ..... ", cc.xy(2,2));
             builder.addLabel("Closing ONLINE ..... ", cc.xy(2,2));

            JPanel mainPanel = new JPanel(new BorderLayout()){
                                   public void paintComponent(Graphics g){
                                       Graphics2D g2 = (Graphics2D)g;
                                       int width = getWidth();
                                       int height = getHeight();

                                       Paint gradientBG = new GradientPaint(0, 0, Color.WHITE,
                                                                            width, height, new Color(220,215,200));
                                       g2.setPaint(gradientBG);
                                       g2.fillRect(0, 0, width, height);
                                       super.paintComponent(g);
                                   }
                               };
            mainPanel.setBorder(new LineBorder(Color.BLACK));
            builder.getPanel().setOpaque(false);  // we promise to paint the entire background
            mainPanel.setOpaque(false);  // we promise to paint the entire background

            mainPanel.add(builder.getPanel(), BorderLayout.CENTER);

            Container contentPane = waitFrame.getContentPane();
            contentPane.add(mainPanel, BorderLayout.CENTER);
            //contentPane.add(loadPanel, BorderLayout.CENTER);
            waitFrame.pack();

            int frameWidth = waitFrame.getWidth();
            int frameHeight = waitFrame.getHeight();

            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            //frame boundary (start_x, start_y, end_x, end_y)
            int startX = (screenSize.width - frameWidth)/2;
            int startY = (screenSize.height - frameHeight)/2;
            waitFrame.setBounds(startX, startY, frameWidth, frameHeight);

            waitFrame.setVisible(true);
            waitFrame.toFront();


        } catch (Exception ex){
            System.err.println(ex);
        }
    }


    /**********************
     * Create WindowEventListener
     **********************/

    public void windowOpened(WindowEvent e){
        //Called just after the listened-to internal frame has been shown for the first time.
        //System.out.println("IF opened");
    }

    public void windowClosing(WindowEvent e){
        //Called before it is closed
        //System.out.println("IF closing");

        //to make sure that all Database is closed probably, when it is about to exit
        confirmClose();
        refreshTimer.stop();
        //Record_refreshTimer.stop();
  
    }

    public void windowClosed(WindowEvent e){
        //Called just after the listened-to internal frame has been disposed of.
        //System.out.println("IF closed");
    }
    public void windowIconified(WindowEvent e){
        //System.out.println("IF iconified");

    }
    public void windowDeiconified(WindowEvent e){
        //Called just after the listened-to internal frame is iconified or deiconified, respectively.
        //System.out.println("IF deiconfied");
    }
    public void windowActivated(WindowEvent e){
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
             
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}


