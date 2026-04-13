
/*********************************************************
 * Created by Singapore Machinery
 * Date: 08 Jun 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.main.security;

import com.smartmrt.BTrek;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class MainLogin extends JFrame
            implements ActionListener, WindowListener, MouseListener
{
    JFrame mainLoginFrame;
    JPanel mainPane,mainPane1, editPane;
    static int H_GAP = 10;
    static int V_GAP = 10;

    JTextField logIDTxt;
    JPasswordField passwordTxt;
    JButton loginButton, exitButton;
    boolean username_input,password_input;

    boolean isPwdChk = false;
    ChkPwdThread passwdChkThread;
    //constructor
    public MainLogin()
    { 
        super(BTrek.getRBString("SubMLogin")); //iconifiable

        mainLoginFrame = this;

        //add Internal frame Listener
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        createContent();
        pack();
        mainLoginFrame.setSize(new Dimension(580,412));
        mainLoginFrame.setResizable(false);
        //setVisible(true);

        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }

    private void createContent (){
        try {
            this.setUndecorated(true);
            
            String imageLoc = "images/login/login_bkgrd_hanger_img.jpg";
            BufferedImage imag = ImageIO.read(new File(imageLoc));
            mainLoginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            mainLoginFrame.setContentPane(new JLabel(new ImageIcon(imag)));
            
            mainLoginFrame.setSize(new Dimension(580,412));
            int frameWidth = this.getWidth();
            int frameHeight = this.getHeight();
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int startX = (screenSize.width - frameWidth)/2;
            int startY = (screenSize.height - frameHeight)/2;
            
            logIDTxt = new JTextField();
            logIDTxt.setBounds(114, 232, 350, 30);//((startX+114), frameHeight-(startY+2), 350, 30);
            logIDTxt.setOpaque(false);
            logIDTxt.addKeyListener(new MyKeyListener());
           //BTrek.getRBString("LoginPassword")+" ÃÜÂë"
            passwordTxt= new JPasswordField();
            passwordTxt.setOpaque(false);
            passwordTxt.setEchoChar('*');
            passwordTxt.setBounds(114, 270, 350, 30);//(frameWidth-(startX+73), frameHeight-(startY-36), 350, 30);
            passwordTxt.addKeyListener(new MyKeyListener());
           // passwordTxt.getKeyListeners();
            ImageIcon loginbtnImageIcon = new ImageIcon("images/login/login_btn.png");
            loginButton = new JButton(loginbtnImageIcon); 
            loginButton.setBounds(264, 326, 94, 28);///(frameWidth-(startX-77), frameHeight-(startY-92), 94, 28);//(264, 326, 94, 28)
            loginButton.setOpaque(false);
            loginButton.setContentAreaFilled(false);
            loginButton.setBorderPainted(false);
            ImageIcon logoutbtnImageIcon = new ImageIcon("images/login/logout_btn.png");
            exitButton = new JButton(logoutbtnImageIcon);
            exitButton.setOpaque(false);
            exitButton.setContentAreaFilled(false);
            exitButton.setBorderPainted(false);
            exitButton.setBounds(365, 326, 94, 28);//(frameWidth-(startX-177), frameHeight-(startY-92), 94, 28);//365
            loginButton.addKeyListener(new MyKeyListener());
            loginButton.addMouseListener(this);
            exitButton.addActionListener(this);
            mainLoginFrame.add(logIDTxt);
            mainLoginFrame.add(passwordTxt);
            mainLoginFrame.add(loginButton);
            mainLoginFrame.add(exitButton);

        } catch (IOException ex) {
            Logger.getLogger(MainLogin.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    /***
     * check for actionlistener
     ******/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();

        if(source == exitButton)
        {
            BTrek.getMainFrame().confirmMainLoginClose();
        }
        else
        {
            //do nothing
        }
    }

    private void checkPasswd()
    {
        String userNameValue = logIDTxt.getText();
        String passwdValue = new String(passwordTxt.getPassword());
        //pwdCheck->checkPass() will turn on the appropiate Menu
        //according to the userNameValue and passwdValue if the they are valid
        if(pwdCheck.checkPass(userNameValue, passwdValue))
        { //check for password
            BTrek.retflag();		//set checkF = 1
            BTrek.getMenuBar().setLoginEnabled(false);
            //show open mo as default
            //disable login Menu
            //stop the checkpasswd thread
            if(passwdChkThread != null)
            {
                passwdChkThread.stop();
            }
        }
        //clear pwdCheck every check
        isPwdChk = false;
        //clear password field
        logIDTxt.setText("");
        logIDTxt.setOpaque(false);
        passwordTxt.setText("");
        passwordTxt.setOpaque(false);
        logIDTxt.setCaretPosition(0);
        passwordTxt.setCaretPosition(0);
        username_input=false;
        password_input=false;
    }
    
    public class MyKeyListener extends KeyAdapter
    {
         public void keyPressed(KeyEvent ke)
         {
              int key = ke.getKeyCode();
              int length=logIDTxt.getText().length();
              int p_lenth = passwordTxt.getText().length();
              if (key == KeyEvent.VK_ENTER || key == KeyEvent.VK_SPACE) 
              {
                    loginButton.doClick();
                    isPwdChk = true;
              }
              
              if((!username_input)&&(length>-1)){
                    logIDTxt.setText("");
                    logIDTxt.setOpaque(true);
                    username_input=true;
              }
              if((length<2)&&(key==8)){
                  logIDTxt.setOpaque(false);
                  username_input=false;
              }
            if(username_input){
              if((!password_input)&&(p_lenth>-1)){
                    passwordTxt.setText("");
                    passwordTxt.setOpaque(true);
                    password_input=true;
              }
              if((p_lenth<2)&&(key==8)){
                  passwordTxt.setOpaque(false);
                  password_input=false;
              }
            }
              
              
         }
    }
    
    /********************************************
     * MouseListenter -- payroll Table
     *
     ********************************************/

    public void mouseClicked(MouseEvent e)
    {
        
        Object source = e.getSource();
        if(source == loginButton)
        {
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
    public void showFrame()
    {
        //call the generic show()c
        Image icon = null;
        try
        {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        }
        catch(IOException ex)
        {
            Logger.getLogger(MainLogin.class.getName()).log(Level.SEVERE, null, ex);
        }      
        setIconImage(icon);
        mainLoginFrame.show();

        passwdChkThread = new ChkPwdThread();
        passwdChkThread.start();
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
        //BTrek.getMainFrame().confirmClose();
         BTrek.getMainFrame().confirmMainLoginClose();
    }

    public void windowClosed(WindowEvent e){
        //Called just after the listened-to internal frame has been disposed of.
        //System.out.println("IF closed");
       // BTrek.getMainFrame().confirmMainLoginClose();
    }
    public void windowIconified(WindowEvent e){
        //System.out.println("IF iconified");

    }
    public void windowDeiconified(WindowEvent e){
        //Called just after the listened-to internal frame is iconified or deiconified, respectively.
        //System.out.println("IF deiconfied");
    }
    public void windowActivated(WindowEvent e){
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

    public class ChkPwdThread implements Runnable 
    {
        private Thread pwdThread = null;
        public void start() 
        {
            if (pwdThread == null) 
            {
                pwdThread = new Thread(this, "ChkPwd");
                pwdThread.start();
            }
        }
        public void run() 
        {
            Thread myThread = Thread.currentThread();
            while (pwdThread == myThread)
            {
                if(isPwdChk){
                    checkPasswd();
                }
                try 
                { 
                    Thread.sleep(1000);
                } 
                catch (InterruptedException e)
                {
                    // the VM doesn't want us to sleep anymore,
                    // so get back to work
                }
            }
        }
        // overrides Applet's stop method, not Thread's
        public void stop() 
        {
            pwdThread = null;
        }
    }
}
