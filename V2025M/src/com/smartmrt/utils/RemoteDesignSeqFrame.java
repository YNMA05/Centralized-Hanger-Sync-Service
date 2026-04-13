package com.smartmrt.utils;

import com.smartmrt.BTrek;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.io.File;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

public class RemoteDesignSeqFrame extends JFrame implements ActionListener,WindowListener{
    
    JFrame ImportFileFrame;
    
    JButton savebutton;
    JButton cancelButton;
    JButton browseButton;
    JButton editButton;
    JButton closeButton;
    Container mainpane;
    
    JTextField FileTxt,desfileLinkTxt;
    String bundleIDStr;
    String desFileStringname;
    
    JFileChooser fc;
    
    String ImportFilePath;
    
    boolean EntryExistFlag = false;
    boolean NewDataFlag = false;
    
    static String SelDesignSeqQry = "SELECT DESIGNSEQDIR FROM REMOTEDESIGNSEQ WHERE IPADDRESS = '127.0.0.1' ";
    static String RemoteDesignSeqQry = "UPDATE REMOTEDESIGNSEQ SET DESIGNSEQDIR = ? WHERE IPADDRESS = '127.0.0.1' ";
    
    static PreparedStatement psSelDesignSeqQry;
    static PreparedStatement psRemoteDesignSeqQry;
    
    Vector DesignSeqDirVec;
    
    public RemoteDesignSeqFrame() {
        
        super(BTrek.getRBString("RDSFrameTitle"));
        
        initPreparedStatement();
        
        ImportFileFrame = this;
        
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
    
    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psSelDesignSeqQry = BTrek.getDB().getPreStat(SelDesignSeqQry);
            psRemoteDesignSeqQry = BTrek.getDB().getPreStat(RemoteDesignSeqQry);
            
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    
    private void createContent() {
        //exportDateDC = new DateChooser();
        
        savebutton = new JButton(BTrek.getRBString("SaveButton"));
        savebutton.addActionListener(this);
        savebutton.setEnabled(false);
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        cancelButton.addActionListener(this);
        cancelButton.setEnabled(false);
        browseButton = new JButton(BTrek.getRBString("BrowseButton"));
        browseButton.addActionListener(this);
        browseButton.setEnabled(false);
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        
        
        editButton = new JButton(BTrek.getRBString("EditButton"));
        editButton.addActionListener(this);
        
        FileTxt = new JTextField();
        FileTxt.setInputVerifier(SMCUtility.alphaNumVerifier);
        FileTxt.setDocument(new JTextFieldLimit(100));
        
        desfileLinkTxt	= new JTextField(15);
        desfileLinkTxt.setDocument(new JTextFieldLimit(100));
        
        FormLayout mainformLayout = new FormLayout(
                "5dlu,P,4dlu,80dlu,5dlu,45dlu,5dlu,P,5dlu",
                "5dlu,p,5dlu,p,5dlu,p,5dlu"  );
        PanelBuilder mainbuilder = new PanelBuilder(mainformLayout);
        CellConstraints cc = new CellConstraints();
        
        mainbuilder.addLabel(BTrek.getRBString("RDSDesignSeqDir"), cc.xy(2,4));
        
        mainbuilder.add(FileTxt, cc.xywh(2,6,3,1));
        mainbuilder.add(browseButton, cc.xy(6,6));
        
        JPanel buttonBar = ButtonBarFactory.buildRightAlignedBar(editButton, savebutton, cancelButton, closeButton);
        
        buttonBar.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                new EmptyBorder(10,10,10,10)));
        buttonBar.setBackground(new Color(220,215,200));
        
        JPanel setupPanel = new JPanel(new BorderLayout());
        setupPanel.add(mainbuilder.getPanel(), BorderLayout.NORTH);
        setupPanel.add(buttonBar, BorderLayout.SOUTH);
        
        mainpane.add(setupPanel);
        
        
    }
    
    
    
    public void showFrame() {
        setVisible(true);
        DisplayDesignSeqDir();
    }
    
    private void closeFrame(){
        setVisible(false);
        FileTxt.setText("");
        dispose();
    }
    
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        
        if(source == savebutton){
            UpdateRemoteDesignSeq();
            ButtonsAction(false);
        } else if(source == cancelButton){
            ButtonsAction(false);
            closeFrame();
        }else if(source == browseButton){
            browseAction();
        }else if(source == editButton){
            ButtonsAction(true);
        }else if(source == closeButton){
            closeFrame();
            ButtonsAction(false);
        }
    }
    
    private void ButtonsAction(boolean ButtonAct ){
        savebutton.setEnabled(ButtonAct);
        cancelButton.setEnabled(ButtonAct);
        browseButton.setEnabled(ButtonAct);   
        FileTxt.setEnabled(ButtonAct);
    }
    
    private void browseAction(){
        Component frame = ImportFileFrame;
        
        while ((frame != null) && !(frame instanceof Frame))
            frame = frame.getParent();
        JFrame frame1=((JFrame)frame);
        
        fc = new JFileChooser();
        
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        
        
        int returnVal = fc.showDialog(frame1,BTrek.getRBString("DDBSelFile"));
        
        
        if (returnVal == JFileChooser. APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            String link1=file.getAbsolutePath();// getName();
            desfileLinkTxt.setText(link1);
            desFileStringname = desfileLinkTxt.getText();
            FileTxt.setText(desFileStringname);
            
        }
        
        
    }
    
    private void DisplayDesignSeqDir(){
        
        try{
            DesignSeqDirVec = new Vector();
            DesignSeqDirVec = BTrek.getDB().preQueryToVector(psSelDesignSeqQry);
            
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        FileTxt.setText(DesignSeqDirVec.elementAt(0).toString());
        FileTxt.setEnabled(false);
        
    }
    
    private void UpdateRemoteDesignSeq() {
        
       try{
            psRemoteDesignSeqQry.setString(1,FileTxt.getText());
            BTrek.getDB().preQueryToUpdateDB(psRemoteDesignSeqQry);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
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
            Logger.getLogger(RemoteDesignSeqFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
        
            setIconImage(icon);
        //System.out.println("IF actived");
        
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
    
    
}
