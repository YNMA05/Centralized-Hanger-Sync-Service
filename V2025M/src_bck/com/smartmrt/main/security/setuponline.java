/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 
package com.smartmrt.main.security;

import com.jgoodies.forms.builder.PanelBuilder;
import com.jgoodies.forms.layout.CellConstraints;
import com.jgoodies.forms.layout.FormLayout;
import com.smartmrt.BTrek;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;*/

/**
 *
 * @author smc
 */


/*********************************************************
 * Created by Singapore Machinery
 * Date: 08 Jun 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.main.security;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.smartmrt.main.setup.*;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes

import javax.swing.event.*;

import java.util.*;
import javax.swing.text.*;
import java.text.*;

import javax.swing.event.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.ButtonBarFactory;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.border.*;

public class setuponline extends JFrame
            implements ActionListener, WindowListener, MouseListener
{

    JFrame mainLoginFrame;
    
    JTextField logIDTxt;
    JPasswordField passwordTxt;
    JButton loginButton, exitButton;

    boolean isPwdChk = false;
   ChkPwdThread passwdChkThread;
   
    String setup_login  = "SELECT USERNAME,PASSWORDKEY FROM SETUPLOGIN WHERE USERNAME = ? AND PASSWORDKEY = ? ";
    static PreparedStatement pssetup_login;
    
    //constructor
    public setuponline(){
        super("Login"); //iconifiable
           initialiase();
        mainLoginFrame = this;

        //add Internal frame Listener
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        createContent();
        pack();
        mainLoginFrame.setSize(new Dimension(590,400));
        mainLoginFrame.setResizable(false);
        //setVisible(true);

        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);


    }
     private void initialiase(){
        //execute the prestatement
        try{
            pssetup_login = BTrek.getDB().getPreStat(setup_login);
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent (){

        String imageLoc = "images/login/";
        String [] imageName = {"loginScreen_01blue.jpg",
                               "loginScreen_02blue.jpg","loginScreen_03blue.jpg",
                               "loginScreen_04blue.jpg",
                               "loginScreen_05blue.jpg","loginScreen_06blue.jpg"};

        //Image [] loginImages = new Image[imageName.length];
        ImageIcon [] loginImageIcon = new ImageIcon[imageName.length];
        JLabel [] loginImage = new JLabel[imageName.length];

        for(int i=0; i < imageName.length; i++){
            loginImageIcon[i] = new ImageIcon(imageLoc+imageName[i]);
            loginImage[i] = new JLabel(loginImageIcon[i]);
        }


        Container contentPane = mainLoginFrame.getContentPane();
        JPanel framePane = new JPanel();

       logIDTxt = new JTextField();
        passwordTxt= new JPasswordField();
        passwordTxt.setEchoChar('*');

        loginButton = new JButton("Login");
        //exitButton = new JButton("Exit BTrek");
        exitButton = new JButton("Exit ONLINE");

        //loginButton.addActionListener(this);
        loginButton.addKeyListener(new setuponline.MyKeyListener());
        loginButton.addMouseListener(this);

        exitButton.addActionListener(this);

        FormLayout layout = new FormLayout("6dlu, R:P, 4dlu, 60dlu",
                                           "1dlu:G, P, 3dlu, P, 3dlu, P, 1dlu:G");

        PanelBuilder builder = new PanelBuilder(layout);
        //builder.setDefaultDialogBorder();

        CellConstraints cc = new CellConstraints();

        builder.addLabel("Username", cc.xy (2,2));
        builder.add(logIDTxt, cc.xy(4,2));

        builder.addLabel("Password", cc.xy (2,4));
        builder.add(passwordTxt, cc.xy(4,4));

        builder.add(loginButton, cc.xy(4,6));

        JPanel builderPane = builder.getPanel();
        builderPane.setBackground(Color.WHITE);
        builderPane.setPreferredSize(new Dimension(301,293));
        builderPane.setMinimumSize(new Dimension(301,293));

        // button
        FormLayout buttonlayout = new FormLayout("10dlu,P","6dlu, P");

        PanelBuilder buttonbuilder = new PanelBuilder(buttonlayout);
        //builder.setDefaultDialogBorder();
        buttonbuilder.add(exitButton, cc.xy(2,2));

        JPanel buttonPane = buttonbuilder.getPanel();

        //buttonPane.setBackground(new Color(62,144,62));  //Green
        buttonPane.setBackground(new Color(51,106,196));   //Blue
        buttonPane.setPreferredSize(new Dimension(298,48));
        buttonPane.setMinimumSize(new Dimension(298,48));

        JPanel centerPane = new JPanel(new BorderLayout());
        centerPane.add(loginImage[1], BorderLayout.WEST);
        centerPane.add(builderPane, BorderLayout.CENTER);

        JPanel bottomPane = new JPanel(new BorderLayout());
        bottomPane.add(buttonPane, BorderLayout.CENTER);
        bottomPane.add(loginImage[5], BorderLayout.EAST);

        JPanel level2Pane = new JPanel(new BorderLayout());
        level2Pane.add(loginImage[0], BorderLayout.NORTH);
        level2Pane.add(centerPane, BorderLayout.CENTER);
        level2Pane.add(loginImage[3], BorderLayout.SOUTH);

        framePane.setLayout(new BorderLayout());
        framePane.add(level2Pane, BorderLayout.CENTER);
        framePane.add(bottomPane, BorderLayout.SOUTH);

        contentPane.add(framePane, BorderLayout.CENTER);
    }


    /***
     * check for actionlistener
     ******/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();

        if(source == exitButton){
            BTrek.getMainFrame().confirmClose();
        }
      
    }

    private void checkPasswd(){
        String userNameValue = logIDTxt.getText();
        String passwdValue = new String(passwordTxt.getPassword());
        String username="",psskey="";
        try {
            pssetup_login.setString(1, userNameValue);
            pssetup_login.setString(2, passwdValue);
            ResultSet rs = pssetup_login.executeQuery();
            while(rs.next()){
                username = rs.getString("USERNAME");
                psskey = rs.getString("PASSWORDKEY");
            }
        if((username.equals(userNameValue))&&(passwdValue.equals(psskey))){
              
        //pwdCheck->checkPass() will turn on the appropiate Menu
        //according to the userNameValue and passwdValue if the they are valid
        if(pwdCheck.checkPass(userNameValue, passwdValue)){ //check for password
           // BTrek.retflag();		//set checkF = 1
           // BTrek.getMenuBar().setLoginEnabled(false);
           // {
             BTrek.getsetupLogin().setVisible(false);
             GlobalSetup newSetup = new GlobalSetup();
             newSetup.show();

            //show open mo as default
            //BTrek.getOpenMO().showFrame();
            //BTrek.addContent((JPanel)BTrek.getOpenMO());

            //disable login Menu

            //stop the checkpasswd thread
            //if(passwdChkThread != null){
            //    passwdChkThread.stop();
           // }

        }
         }
        //clear pwdCheck every check
        isPwdChk = false;

        //clear password field
        logIDTxt.setText("");
        passwordTxt.setText("");
        logIDTxt.setCaretPosition(0);
        passwordTxt.setCaretPosition(0);
        } catch (SQLException ex) {
            Logger.getLogger(setuponline.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
    
    public class MyKeyListener extends KeyAdapter{
        public void keyPressed(KeyEvent ke){
            int key = ke.getKeyCode();
     if (key == KeyEvent.VK_ENTER || key == KeyEvent.VK_SPACE) {
            loginButton.doClick();
            isPwdChk = true;
      }
     }
    }
    
    /********************************************
     * MouseListenter -- payroll Table
     *
     ********************************************/

    public void mouseClicked(MouseEvent e){
        Object source = e.getSource();
        if(source == loginButton){
                loginButton.doClick();
                isPwdChk = true;
        }
    }
    public void mouseEntered(MouseEvent e){
    }

    public void mouseExited(MouseEvent e){
    }

    public void mousePressed(MouseEvent e){
    }

    public void mouseReleased(MouseEvent e){
    }
     

    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/

    public void showFrame(){
        //call the generic show()
        Image icon = null;
        try {      
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(setuponline.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
      setIconImage(icon);
        mainLoginFrame.show();

        //passwdChkThread = new ChkPwdThread();
        //passwdChkThread.start();

        //autologin using Singapore Machinery Account
        //  	logIDTxt.setText("Singapore Machinery");
        //   	passwordTxt.setText("smc");

        // 	int delay = 1000; //milliseconds
        // 	ActionListener taskPerformer = new ActionListener() {
        // 		public void actionPerformed(ActionEvent evt) {
        // 		    //...Perform a task...
        // 		    loginButton.doClick();

        // 		}
        // 	    };
        // 	javax.swing.Timer loginTimer = new javax.swing.Timer(delay, taskPerformer);
        // 	loginTimer.setRepeats(false);
        // 	loginTimer.start();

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
        BTrek.getMainFrame().confirmClose();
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
            Logger.getLogger(setuponline.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
      setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }



    public class ChkPwdThread implements Runnable {
        private Thread pwdThread = null;
        public void start() {
            if (pwdThread == null) {
                pwdThread = new Thread(this, "ChkPwd");
                pwdThread.start();
            }
        }
        public void run() {
            Thread myThread = Thread.currentThread();
            while (pwdThread == myThread) {
                //System.out.println("Thread still running!");
                if(isPwdChk){
                    checkPasswd();
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e){
                    // the VM doesn't want us to sleep anymore,
                    // so get back to work
                }
            }
        }
        // overrides Applet's stop method, not Thread's
        public void stop() {
            pwdThread = null;
        }
    }

}
