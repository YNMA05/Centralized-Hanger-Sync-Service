/*
 * Motor.java
 *
 * Created on 2012年2月29日, 上午1:17
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package com.smartmrt.main.database;

import com.smartmrt.BTrek;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;

public class Motor  {
 
  static JLabel displayL;
  static JFrame displayFrame = null;
  static javax.swing.Timer bkDisplayTimer;
  final static int DISPLAY_TIME = 2500;
    /** Creates a new instance of Motor */
public static void openDisplayFrame(){
    displayFrame.setVisible(true);
    displayFrame.toFront();
}

public static void closeDisplayFrame(){
    displayFrame.setVisible(false);
}
public static void setDisplayText(String displayTxt){
        displayL.setText(displayTxt);
        displayFrame.pack();
    }
 public static void createDisplayFrame(){
        try{
            displayFrame = new JFrame(BTrek.getRBString("Mstartmortor"));
            displayFrame.setUndecorated(true);

            displayL = new JLabel("");

            FormLayout layout = new FormLayout("10dlu, 180dlu, 10dlu",
                                               "10dlu, P, 10dlu");

            PanelBuilder builder = new PanelBuilder(layout);
            CellConstraints cc = new CellConstraints();

            builder.add(displayL, cc.xy(2,2));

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

            Container contentPane = displayFrame.getContentPane();
            contentPane.add(mainPanel, BorderLayout.CENTER);
            displayFrame.pack();
            int frameWidth = displayFrame.getWidth();
            int frameHeight = displayFrame.getHeight();
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int startX = (screenSize.width - frameWidth)/2;
            int startY = (screenSize.height - frameHeight)/2;
            displayFrame.setBounds(startX, startY, frameWidth, frameHeight);
        } catch (Exception ex){
            System.err.println(ex);
        }
    }
  public Motor() {
//      super("Motor");
      //BTrek.gettcpclient().sendData("motor=1");
   //   initPreStatment();
    }
public void waitmotordelay(String waitmsg){
       // BTrek.boottcpclient();
        if(displayFrame == null){
        createDisplayFrame();
        }
         try{
            bkDisplayTimer = new javax.swing.Timer(DISPLAY_TIME, new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                try{
                    bkDisplayTimer.stop();
                    closeDisplayFrame();
                } catch (Exception ex){
                    bkDisplayTimer.stop();
                    closeDisplayFrame();
                    System.err.println(ex);
                }
            }
            });
            
            setDisplayText("System resetting... Please wait "+waitmsg+"\n");
            openDisplayFrame();
            bkDisplayTimer.start();
            if(waitmsg.equals("1")){
                setDisplayText(BTrek.getRBString("Lstartmortor"));
                openDisplayFrame();
                bkDisplayTimer.start();
            }
             }catch(Exception e){
                System.out.println("error1"+e);
            }
 }
 public void initPreStatment(){
       // BTrek.boottcpclient();
       // BTrek.gettcpclient().sendData("motor=1");
        if(displayFrame == null){
        createDisplayFrame();
        }
         try{
            bkDisplayTimer = new javax.swing.Timer(DISPLAY_TIME, new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                try{
                    bkDisplayTimer.stop();
                    closeDisplayFrame();
                } catch (Exception ex){
                    bkDisplayTimer.stop();
                    closeDisplayFrame();
                    System.err.println(ex);
                }
            }
            });
            setDisplayText(BTrek.getRBString("Lstartmortor"));
            openDisplayFrame();
            bkDisplayTimer.start();
             }catch(Exception e){
                System.out.println("error1"+e);
            }
 }
  
}