package com.smartmrt.utils;

import com.smartmrt.BTrek;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.util.Set.*;
import java.text.*;

import java.sql.*;  //import all the JDBC classes

import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;


public class RemovePREV_EWL extends JFrame implements ActionListener,WindowListener{
    
    JButton turnonButton;
    JButton removeButton,R_inspect_button;
    JButton cancelButton;
    DateChooser FromDateDC,ToDateDC;
    Container mainpane;
    
    String bundleIDStr;
    
   

    public RemovePREV_EWL() {
        super(BTrek.getRBString("SubMEditPrev_EWLRec"));
        this.addWindowListener(this);
        this.setResizable(false);
		
		mainpane = getContentPane();
                
        createContent();
        pack();
        
        setResizable(false);
	    int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);


    }


    private void createContent() {

        FromDateDC = new DateChooser();
        ToDateDC = new DateChooser();

        turnonButton = new JButton("<>");
        turnonButton.addActionListener(this);
         
        removeButton = new JButton(BTrek.getRBString("RemoveButton"));
        removeButton.addActionListener(this);
        removeButton.setEnabled(false);
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        cancelButton.addActionListener(this);
        R_inspect_button= new JButton("Del/inspec");
        R_inspect_button.addActionListener(this);
        
        FormLayout mainformLayout = new FormLayout(
                                        "5dlu,P,4dlu,80dlu,5dlu,P,4dlu,80dlu,5dlu",
                                        "5dlu,p,5dlu,p,5dlu"  );
        PanelBuilder mainbuilder = new PanelBuilder(mainformLayout);
        CellConstraints cc = new CellConstraints();
        mainbuilder.addLabel(BTrek.getRBString("From"), cc.xy(2,2));
        mainbuilder.add(FromDateDC, cc.xy(4,2));     
        mainbuilder.addLabel(BTrek.getRBString("To"), cc.xy(6,2));
        mainbuilder.add(ToDateDC, cc.xy(8,2));     
        mainbuilder.add(ButtonBarFactory.buildRightAlignedBar(turnonButton,removeButton, cancelButton), cc.xywh(4,4,5,1));

        mainpane.add(mainbuilder.getPanel());
    }


	
    public void showFrame() {
        setVisible(true);

    }
    
    private void closeFrame(){
        setVisible(false);
        dispose();
    }
    
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if(source == turnonButton){
            removeButton.setEnabled(true);            
        }
        
        if(source == removeButton){
            removeAction();       
            removeButton.setEnabled(false); 
        }

        if(source == cancelButton){
            removeButton.setEnabled(false); 
            closeFrame();
        }
         if(source == R_inspect_button){
            deleteinpsection();
        }
    }

private void deleteinpsection() {
		GregorianCalendar selCal = new GregorianCalendar();
                GregorianCalendar ToCal = new GregorianCalendar();
		if(FromDateDC.getDate() != null && ToDateDC.getDate() != null){
		    selCal.setTime(FromDateDC.getDate());
		    //reset all time to zero
		    selCal.set(Calendar.HOUR_OF_DAY, 0);
		    selCal.set(Calendar.MINUTE, 0);
		    selCal.set(Calendar.SECOND, 0);
		    selCal.set(Calendar.MILLISECOND, 0);
                    
                    ToCal.setTime(ToDateDC.getDate());
		    //reset all time to zero
		    ToCal.set(Calendar.HOUR_OF_DAY, 0);
                    ToCal.add(Calendar.DAY_OF_MONTH, +1);
		    ToCal.set(Calendar.MINUTE, 0);
		    ToCal.set(Calendar.SECOND, 0);
		    ToCal.set(Calendar.MILLISECOND, 0);
                    
		    java.sql.Date selDate = new java.sql.Date(selCal.getTimeInMillis());
                    java.sql.Date toDate = new java.sql.Date(ToCal.getTimeInMillis());
                                     
                    String confirmTxt = BTrek.getRBString("BIDeleteMsgInsp");
            
                    String confirmTitle = BTrek.getRBString("DelConfirmTitle");
                    Object[] options = { BTrek.getRBString("YES_Msg"), BTrek.getRBString("NO_Msg") };
            
                    int selectedValue = JOptionPane.showOptionDialog(null, confirmTxt, confirmTitle,
                                        JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                                        null, options, options[1]);
                    if(selectedValue == 0){
                        
                    try{
                      
                        String delAllbundleseqQuery = "DELETE FROM ALLBUNDLESEQ WHERE CurWkDate >= '"+selDate+"' AND CurWkDate < '"+toDate+"' ";
                        PreparedStatement psdelAllbundleseqQuery;
                        psdelAllbundleseqQuery=BTrek.getMasterDB().getPreStat(delAllbundleseqQuery);
                        BTrek.getMasterDB().preQueryToUpdateDB(psdelAllbundleseqQuery);
                        
                       
                    } catch (Exception ex){
                        System.out.println(ex);
                    }
                    }                        
			//closeFrame();
		}
    }

	private void removeAction() {
		GregorianCalendar selCal = new GregorianCalendar();
                GregorianCalendar ToCal = new GregorianCalendar();
		if(FromDateDC.getDate() != null && ToDateDC.getDate() != null){
		    selCal.setTime(FromDateDC.getDate());
		    //reset all time to zero
		    selCal.set(Calendar.HOUR_OF_DAY, 0);
		    selCal.set(Calendar.MINUTE, 0);
		    selCal.set(Calendar.SECOND, 0);
		    selCal.set(Calendar.MILLISECOND, 0);
                    
                    ToCal.setTime(ToDateDC.getDate());
		    //reset all time to zero
		    ToCal.set(Calendar.HOUR_OF_DAY, 0);
                    ToCal.add(Calendar.DAY_OF_MONTH, +1);
		    ToCal.set(Calendar.MINUTE, 0);
		    ToCal.set(Calendar.SECOND, 0);
		    ToCal.set(Calendar.MILLISECOND, 0);
                    
		    java.sql.Date selDate = new java.sql.Date(selCal.getTimeInMillis());
                    java.sql.Date toDate = new java.sql.Date(ToCal.getTimeInMillis());
                                     
                    String confirmTxt = BTrek.getRBString("BIDeleteMsg");
            
                    String confirmTitle = BTrek.getRBString("DelConfirmTitle");
                    Object[] options = { BTrek.getRBString("YES_Msg"), BTrek.getRBString("NO_Msg") };
            
                    int selectedValue = JOptionPane.showOptionDialog(null, confirmTxt, confirmTitle,
                                        JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                                        null, options, options[1]);
                    if(selectedValue == 0){
                        
                    try{
                        // String delPREV_EWLQuery = "DELETE FROM PREV_EWL WHERE CurWkDate >= '"+selDate+"' AND CurWkDate < '"+toDate+"' ";
                        // String delLOADBUNDLEQuery = "DELETE FROM LOADBUNDLE WHERE CurWkDate >= '"+selDate+"' AND CurWkDate < '"+toDate+"' ";
//                         String delBUNDLESEQQuery = "DELETE FROM BUNDLESEQ1 WHERE CurWkDate >= '"+selDate+"' AND CurWkDate < '"+toDate+"' ";  //hangerseq
//                         String delBUNDLERECORDQuery = "DELETE FROM BUNDLERECORD WHERE CurWkDate >= '"+selDate+"' AND CurWkDate < '"+toDate+"' ";  //hangerRecord
//                         String delEMP_IN_OUTQuery = "DELETE FROM EMP_IN_OUT WHERE WORKDate >= '"+selDate+"' AND CurWkDate < '"+toDate+"' ";   //EMP_IN_OUT
                         
                         String delBUNDLESEQQuery = "DELETE FROM HANGERSEQ WHERE CurWkDate >= '"+selDate+"' AND CurWkDate < '"+toDate+"' ";  //hangerseq
                         String delBUNDLERECORDQuery = "DELETE FROM HANGERRECORD WHERE CurWkDate >= '"+selDate+"' AND CurWkDate < '"+toDate+"' ";  //hangerRecord
                         String delEMP_IN_OUTQuery = "DELETE FROM EMP_IN_OUT WHERE WORKDate >= '"+selDate+"' AND DTSTAMP < '"+toDate+"' ";   //EMP_IN_OUT
                        
                        
                        // PreparedStatement psdelPREV_EWLQuery;
                        // PreparedStatement psdelLOADBUNDLEQuery;
                         PreparedStatement psdelBUNDLESEQQuery;
                         PreparedStatement psdelBUNDLERECORDQuery;
                         PreparedStatement psdelEMP_IN_OUTQuery;
                         
                        // psdelPREV_EWLQuery = BTrek.getDB().getPreStat(delPREV_EWLQuery);                       
                       //  psdelLOADBUNDLEQuery = BTrek.getDB().getPreStat(delLOADBUNDLEQuery);                       
                         psdelBUNDLESEQQuery = BTrek.getDB().getPreStat(delBUNDLESEQQuery);   
                         psdelBUNDLERECORDQuery = BTrek.getDB().getPreStat(delBUNDLERECORDQuery);
                         psdelEMP_IN_OUTQuery = BTrek.getDB().getPreStat(delEMP_IN_OUTQuery);
                         
                        // BTrek.getDB().preQueryToUpdateDB(psdelPREV_EWLQuery);   
                        // BTrek.getDB().preQueryToUpdateDB(psdelLOADBUNDLEQuery);   
                         BTrek.getDB().preQueryToUpdateDB(psdelBUNDLESEQQuery);   
                         BTrek.getDB().preQueryToUpdateDB(psdelBUNDLERECORDQuery);   
                         BTrek.getDB().preQueryToUpdateDB(psdelEMP_IN_OUTQuery);   
                        
                    } catch (Exception ex){
                        System.out.println(ex);
                    }
                    }                        
			closeFrame();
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

        // to make sure that all Database is closed probably, when it is about to exit
        removeButton.setEnabled(false);
        closeFrame();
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
        BTrek.getRemovePREV_EWL().setAlwaysOnTop(false);
        Image icon = null;
        try {      
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(RemovePREV_EWL.class.getName()).log(Level.SEVERE, null, ex);
        }
       
             
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }


}
