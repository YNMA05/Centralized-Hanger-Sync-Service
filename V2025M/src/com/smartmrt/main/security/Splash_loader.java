
/*********************************************************
 * Created by Singapore Machinery 
 * Date: 08 Jun 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.main.security;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes

import javax.swing.event.*;

import java.util.*;
import javax.swing.text.*;
import javax.swing.border.*;
import java.text.*;

import javax.swing.event.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.ButtonBarFactory;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class Splash_loader extends JFrame
            implements WindowListener
{
    JLabel loadL;
    JProgressBar pBar;
    JPanel loadPanel;

    public Splash_loader(){
        super("Loading ..");
        createContent();
    }


    private void createContent(){
        this.setUndecorated(true);
        
        loadL = new JLabel("Loading...");
        pBar= new JProgressBar(0,100);
        pBar.setValue(1);

        loadL.setOpaque(false);
        pBar.setOpaque(false);
        loadL.setFont(new Font("Calibri", Font.PLAIN, 11));
        pBar.setPreferredSize(new Dimension(9,10));
        
       
        //add Internal frame Listener
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
   //     pBar.setSize(0, 1);

        FormLayout layout = new FormLayout("1dlu, 50dlu, 1dlu",
                                           "1dlu, P, 1dlu, P, 1dlu");

        PanelBuilder builder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();
        builder.add(loadL, cc.xy(2,2));
        builder.add(pBar, cc.xy(2,4));
       
        loadPanel = builder.getPanel();
       
        JPanel mainPanel = new JPanel(new BorderLayout()){
                               public void paintComponent(Graphics g){
                                   Graphics2D g2 = (Graphics2D)g;
                                   int width = getWidth();
                                   int height = getHeight();

                                   Paint gradientBG = new GradientPaint(0, 0, Color.WHITE,
                                                                        width, height, new Color(255,255,255));
                                   g2.setPaint(gradientBG);
                                   g2.fillRect(0, 0, width, height);
                                   super.paintComponent(g);
                                   
                               }
                           };
        mainPanel.setBorder(new LineBorder(Color.BLACK));
        builder.getPanel().setOpaque(false);  // we promise to paint the entire background
        mainPanel.setOpaque(false);  // we promise to paint the entire background

        mainPanel.add(builder.getPanel(), BorderLayout.SOUTH);

        Container contentPane = this.getContentPane();
        contentPane.add(mainPanel, BorderLayout.CENTER);
        //contentPane.add(loadPanel, BorderLayout.CENTER);
       /// this.setLocation(200, 300);
        this.pack();



        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width+330 - frameWidth)/2;
        int startY = (screenSize.height+240 - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
      

    }


    public void setNote(String note, int progress){
        loadL.setText(note+"...");
        pBar.setValue(progress);
        this.pack();
    }

    public void open(){
        this.setVisible(true);
    }

    public void close(){
        this.setVisible(false);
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
        close();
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
            Logger.getLogger(Splash_loader.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
