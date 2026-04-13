package com.smartmrt.help;

import javax.swing.*;
import java.awt.event.*;
import java.io.File;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.smartmrt.BTrek;

import java.awt.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.util.Calendar;

public class AbtMenu extends JFrame implements WindowListener,MouseListener {

    JLabel webpage;
    public AbtMenu() {
        super (BTrek.getRBString("AMRTFrameTitle"));
        JFrame abtframe = this;
        this.addWindowListener(this);
        this.setResizable(false);
      //  abtframe.setBackground(Color.yellow);
        JPanel abtpanel = new JPanel();
        JLabel companyname = new JLabel(BTrek.getRBString("CompanyName"));
        String imagePath = "images/logo/MRTlogo.png";
        //String imagePath = "images/logo/smartmrt.png";
        ImageIcon com = new ImageIcon(imagePath);
        imageFileExists(imagePath);
        JLabel comlogo = new JLabel (com);
        JLabel version = new JLabel ("Version V2025M 1.5");
        version.setHorizontalAlignment(0);
        JLabel addLine1 = new JLabel(BTrek.getRBString("AddrLn1"));
        addLine1.setHorizontalAlignment(0); //0 = center,2,4,
        JLabel addLine2 = new JLabel(BTrek.getRBString("AddrLn2"));
        addLine2.setHorizontalAlignment(0);
        JLabel addLine3 = new JLabel(BTrek.getRBString("AddrLn3"));
        addLine3.setHorizontalAlignment(0);
        JLabel addLine4 = new JLabel(BTrek.getRBString("AddrLn4"));
        addLine4.setHorizontalAlignment(0);
        webpage = new JLabel (BTrek.getRBString("WebPage"));
        webpage.setHorizontalAlignment(0);
        webpage.addMouseListener(this);
        JLabel email = new JLabel (BTrek.getRBString("Email"));
        email.setHorizontalAlignment(0);
        int year = Calendar.getInstance().get(Calendar.YEAR); //Fiza Added 160322
        //JLabel copyright = new JLabel (BTrek.getRBString("Copyright"));
        JLabel copyright = new JLabel ("\u00a9 2003 - "+year+ " All Rights Reserved"); //Fiza 160322
        copyright.setHorizontalAlignment(2);

        FormLayout mainformLayout = new FormLayout(
                                        "0dlu,p,5dlu",
                                        "5dlu,p,5dlu,p,0dlu,p,5dlu,p,p,p,p,3dlu,p,p,20dlu,p"  );
        PanelBuilder mainbuilder = new PanelBuilder(mainformLayout);
        mainbuilder.setDefaultDialogBorder();
        CellConstraints cc = new CellConstraints();
        mainbuilder.add(companyname,cc.xy(2,2));
        mainbuilder.add(comlogo,cc.xy(2,4));
        mainbuilder.add(version,cc.xy(2,6));
        mainbuilder.add(addLine1,cc.xy(2,8));
        mainbuilder.add(addLine2,cc.xy(2,9));
        mainbuilder.add(addLine3,cc.xy(2,10));
        mainbuilder.add(addLine4,cc.xy(2,11));
        mainbuilder.add(webpage,cc.xy(2,13));
        mainbuilder.add(email,cc.xy(2,14));
        mainbuilder.add(copyright,cc.xy(2,16));
       // Color customColor = new Color(103, 200, 255);

        mainbuilder.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
       // mainbuilder.getPanel().setBackground(customColor);
       // mainbuilder.setBorder(new CompoundBorder(new MatteBorder(3,16,3,3,customColor),
      //                                        new EmptyBorder(10,10,10,10)));
        abtpanel.add(mainbuilder.getPanel());
        getContentPane().add(abtpanel);
        //showFrame();
    }

    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
    public void mouseClicked(MouseEvent e) {
        BrowserControl.displayURL("http://www.smartmrt.com");
    }

    private void imageFileExists(String filename){
        File imagefile = new File(filename);
        if (!imagefile.exists()) {
            System.out.println("Image file not found: "+filename);
        }
    }

    public void showFrame() {
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);

        pack();
        setVisible(true);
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
        BTrek.getAbtMenu().setAlwaysOnTop(false);
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(AbtMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

    private void closeFrame(){
        setVisible(false);
    }
    /*public static void main (String[] args){
    	AbtMenu he = new AbtMenu();
    }*/
}
