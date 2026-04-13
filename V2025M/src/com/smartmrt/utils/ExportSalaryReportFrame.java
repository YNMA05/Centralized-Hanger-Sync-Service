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


public class ExportSalaryReportFrame extends JFrame implements ActionListener,WindowListener{

    JButton exportButton;
    JButton cancelButton;
    DateChooser exportDateDC;
    Container mainpane;
    
    String bundleIDStr;
 

    public ExportSalaryReportFrame() {
        super(BTrek.getRBString("PRExport"));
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
    	exportDateDC = new DateChooser();

        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        exportButton.addActionListener(this);
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        cancelButton.addActionListener(this);

        FormLayout mainformLayout = new FormLayout(
                                        "5dlu,P,4dlu,80dlu,5dlu",
                                        "5dlu,p,5dlu,p,5dlu"  );
        PanelBuilder mainbuilder = new PanelBuilder(mainformLayout);
        CellConstraints cc = new CellConstraints();
        mainbuilder.addLabel(BTrek.getRBString("ExportDate"), cc.xy(2,2));
        mainbuilder.add(exportDateDC, cc.xy(4,2));        
        mainbuilder.add(ButtonBarFactory.buildRightAlignedBar(exportButton, cancelButton), cc.xywh(2,4,3,1));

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

        if(source == exportButton){
            exportAction();            
        }

        if(source == cancelButton){
            closeFrame();
        }
    }


	private void exportAction() {
		GregorianCalendar selCal = new GregorianCalendar();
		if(exportDateDC.getDate() != null){
		    selCal.setTime(exportDateDC.getDate());
		    //reset all time to zero
		    selCal.set(Calendar.HOUR_OF_DAY, 0);
		    selCal.set(Calendar.MINUTE, 0);
		    selCal.set(Calendar.SECOND, 0);
		    selCal.set(Calendar.MILLISECOND, 0);
		
		    java.sql.Date selDate = new java.sql.Date(selCal.getTimeInMillis());
                        EWLUTIL.updCurEWL();
			ExportSalaryReport.ExportByDate(selDate);
                        ExportSalaryReport.ExportByDate_list(selDate);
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
        Image icon = null;
        try {      
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(ExportSalaryReportFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
        
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }


}