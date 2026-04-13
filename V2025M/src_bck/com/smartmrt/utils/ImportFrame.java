package com.smartmrt.utils;
  
import com.smartmrt.BTrek;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.StringTokenizer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

public class ImportFrame extends JFrame implements ActionListener,WindowListener{
    JFrame ImportFileFrame;
    JButton importButton;
    JButton cancelButton;
    JButton browseButton;
    Container mainpane;
    JRadioButton MainCodeButton, OperationButton, DesignButton, ColorButton, SizeButton, EmpButton, QCRejMatButton, QCRejEWButton;
    ButtonGroup ButtonGrouping;
    JTextField FileTxt,desfileLinkTxt;
    String bundleIDStr;
    String desFileStringname;
    
    JFileChooser fc;
    
    String ImportFilePath;
    
    boolean EntryExistFlag = false;
    boolean NewDataFlag = false;
    
    static String InsMainCodeQry = " INSERT INTO MAIN " +
            "(MAINCODE, DESCRIPTION) "+
            " VALUES (?,?) ";
    
    static String InsColorQry = " INSERT INTO COLOR_DB " +
            "(COLOR, COLORDESC, RGB) "+
            " VALUES (?,?,-1) ";
    
    static String InsSizeQry = " INSERT INTO SIZE_DB " +
            "(SIZES, SIZEDESC) "+
            " VALUES (?,?) ";
    
    static String QCRejectMatQry = " INSERT INTO QCREJECTMAT " +
            "(MATREJECTCODE, DESCRIPTION) "+
            " VALUES (?,?) ";
    
    static String QCRejectEWQry = " INSERT INTO QCREJECTEW " +
            "(EWREJECTCODE, DESCRIPTION) "+
            " VALUES (?,?) ";
    
    static String OperationQry = "INSERT INTO OPERATION "+
            "(OPCODE, MAINCODE, SUBCODE, DESCRIPTION, PIECERATE, SAM, MACHINECODE) "+
            "VALUES (?,?,?,?,?,?,'')";
    
    static String DesignQry = " INSERT INTO DESIGN "+
                              "(DesignCode, DesignName,Customer,EditTime,PicFile,DescFile)"+
                              " VALUES(?,?,?,?,'N.A','N.A') ";
    
    static String EmployeeQry = "INSERT INTO EMP (EmpID, EmpCardNo, IC, FirstName, LastName, MiddleName, "+
            "LEDName, Address, Zip, Positions, Tel, Sex, Birthday, DateHired, EFirstName, ElastName, "+
            "EAddress, EZip, ETel, ERelation, Note, PictureFile, SkillLevel) VALUES "+
            "(?,?,'',?,?,'',"+
            "?,'','','','',?,NULL,?,'','',"+
            "'','','','','','',?)";
    
    static PreparedStatement psInsMainCodeQry;
    static PreparedStatement psInsSizeQry;
    static PreparedStatement psInsColorQry;
    static PreparedStatement psQCRejectMatQry;
    static PreparedStatement psQCRejectEWQry;
    static PreparedStatement psOperationQry;
    static PreparedStatement psDesignQry;
    static PreparedStatement psEmployeeQry;
    
    public ImportFrame() {
        
        super(BTrek.getRBString("SubMImportData"));
        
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
            psInsMainCodeQry = BTrek.getDB().getPreStat(InsMainCodeQry);
            psInsSizeQry = BTrek.getDB().getPreStat(InsSizeQry);
            psInsColorQry = BTrek.getDB().getPreStat(InsColorQry);
            psQCRejectMatQry = BTrek.getDB().getPreStat(QCRejectMatQry);
            psQCRejectEWQry = BTrek.getDB().getPreStat(QCRejectEWQry);
            psOperationQry = BTrek.getDB().getPreStat(OperationQry);
            psDesignQry = BTrek.getDB().getPreStat(DesignQry);
            psEmployeeQry = BTrek.getDB().getPreStat(EmployeeQry);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void createContent() {
        importButton = new JButton(BTrek.getRBString("ImportButton"));
        importButton.addActionListener(this);
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        cancelButton.addActionListener(this);
        browseButton = new JButton(BTrek.getRBString("BrowseButton"));
        browseButton.addActionListener(this);
        
        MainCodeButton = new JRadioButton(BTrek.getRBString("MDBCode"));
        MainCodeButton.setOpaque(false);
        MainCodeButton.addActionListener(this);
        MainCodeButton.setSelected(true);
        
        OperationButton = new JRadioButton(BTrek.getRBString("ODBOpCodeL"));
        OperationButton.setOpaque(false);
        OperationButton.addActionListener(this);
        
        ColorButton = new JRadioButton(BTrek.getRBString("CSDBColor"));
        ColorButton.setOpaque(false);
        ColorButton.addActionListener(this);
        
        SizeButton = new JRadioButton(BTrek.getRBString("CSDBSize"));
        SizeButton.setOpaque(false);
        SizeButton.addActionListener(this);
        
        DesignButton = new JRadioButton(BTrek.getRBString("GSDesign"));
        DesignButton.setOpaque(false);
        DesignButton.addActionListener(this);
        
        EmpButton = new JRadioButton(BTrek.getRBString("GSEmp"));
        EmpButton.setOpaque(false);
        EmpButton.addActionListener(this);
        
        QCRejMatButton = new JRadioButton(BTrek.getRBString("QCDBMat"));
        QCRejMatButton.setOpaque(false);
        QCRejMatButton.addActionListener(this);
        
        QCRejEWButton = new JRadioButton(BTrek.getRBString("QCDBEw"));
        QCRejEWButton.setOpaque(false);
        QCRejEWButton.addActionListener(this);
        
        ButtonGrouping = new ButtonGroup();
        ButtonGrouping.add(MainCodeButton);
        ButtonGrouping.add(OperationButton);
        ButtonGrouping.add(ColorButton);
        ButtonGrouping.add(SizeButton);
        ButtonGrouping.add(DesignButton);
        ButtonGrouping.add(EmpButton);
        ButtonGrouping.add(QCRejMatButton);
        ButtonGrouping.add(QCRejEWButton);
        
        FileTxt = new JTextField();
        FileTxt.setInputVerifier(SMCUtility.alphaNumVerifier);
        FileTxt.setDocument(new JTextFieldLimit(20));
        
        desfileLinkTxt	= new JTextField(15);
        desfileLinkTxt.setDocument(new JTextFieldLimit(100));
        
        FormLayout mainformLayout = new FormLayout(
                "5dlu,P,4dlu,80dlu,5dlu,45dlu,5dlu,P,5dlu",
                "5dlu,p,5dlu,p,5dlu,p,5dlu,p,5dlu,p,5dlu,p,5dlu,p,5dlu,p,5dlu,p,5dlu,p,5dlu,p,5dlu"  );
        PanelBuilder mainbuilder = new PanelBuilder(mainformLayout);
        CellConstraints cc = new CellConstraints();
        mainbuilder.addSeparator(BTrek.getRBString("IDDBOption"),cc.xywh(2,2,7,1));
        mainbuilder.add(MainCodeButton, cc.xy(2,4));
        mainbuilder.add(OperationButton, cc.xy(2,6));
        mainbuilder.add(ColorButton, cc.xy(2,8));
        mainbuilder.add(SizeButton, cc.xy(2,10));
        mainbuilder.add(DesignButton, cc.xy(2,12));
        mainbuilder.add(EmpButton, cc.xy(2,14));
        mainbuilder.add(QCRejMatButton, cc.xy(2,16));
        mainbuilder.add(QCRejEWButton, cc.xy(2,18));
        
        
        mainbuilder.addSeparator(BTrek.getRBString("IDFileSel"),cc.xywh(2,20,7,1));
        mainbuilder.addLabel(BTrek.getRBString("IDImpFile"), cc.xy(2,22));
        
        mainbuilder.add(FileTxt, cc.xywh(4,22,3,1));
        mainbuilder.add(browseButton, cc.xy(8,22));
        
        JPanel buttonBar = ButtonBarFactory.buildRightAlignedBar(importButton, cancelButton);
        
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
    }
    
    private void closeFrame(){
        setVisible(false);
        FileTxt.setText("");
        dispose();
    }
    
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        
        if(source == importButton){
            importDB();
        } else if(source == cancelButton){
            closeFrame();
        }else if(source == browseButton){
            browseAction();
        }
    }
    
    private void browseAction(){
        Component frame = ImportFileFrame;
        
        while ((frame != null) && !(frame instanceof Frame))
        frame = frame.getParent();
        JFrame frame1=((JFrame)frame);
        
        fc = new JFileChooser();
        
        int returnVal = fc.showDialog(frame1,BTrek.getRBString("DDBSelFile"));
        
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            
            File file = fc.getSelectedFile();
            String link1=file.getName();
            // Directory File Path
            String link=file.getAbsolutePath();
            ImportFilePath = file.getAbsolutePath();
            //System.out.println("path file: " + file.getPath());
            desfileLinkTxt.setText(link1);
            desFileStringname = desfileLinkTxt.getText();
            FileTxt.setText(desFileStringname);
        }
    }
    
    private void importDB() {
        if(FileTxt.getText().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("IDErrSelImpFile"), BTrek.getRBString("Message"), 1);
            return;
        }
        File defaultFile = new File(ImportFilePath);
        try{
            FileReader fr = new FileReader(defaultFile);
            BufferedReader br = new BufferedReader(fr);
            String newLine = null;
            
            while ((newLine = br.readLine()) != null) {
                if(newLine.trim().equals("")){
                    //System.out.println("\tEmpty line");
                } else{
                    StringTokenizer token = new StringTokenizer(newLine, ",");
                    try{
                        if(MainCodeButton.isSelected()){
                            String MainCodeValue = token.nextToken().trim();
                            String DescValue = token.nextToken().trim();
                            
                            if(MainCodeValue.length() > 4){
                                JOptionPane.showMessageDialog(null,BTrek.getRBString("IDMainCodeErr"), BTrek.getRBString("Message"), 1);
                                return;
                            }
                            else{
                                psInsMainCodeQry.setString(1,MainCodeValue);
                                psInsMainCodeQry.setString(2,DescValue);
                                BTrek.getDB().preQueryToUpdateDB(psInsMainCodeQry);                                                     
                            }
                        
                        }else if(ColorButton.isSelected()){
                            String ColorValue = token.nextToken().trim();
                            String DescValue = token.nextToken().trim();
                            
                            psInsColorQry.setString(1,ColorValue);
                            psInsColorQry.setString(2,DescValue);
                            BTrek.getDB().preQueryToUpdateDB(psInsColorQry);
                        
                        }else if(SizeButton.isSelected()){
                            String SizesValue = token.nextToken().trim();
                            String DescValue = token.nextToken().trim();
                            
                            psInsSizeQry.setString(1,SizesValue);
                            psInsSizeQry.setString(2,DescValue);
                            BTrek.getDB().preQueryToUpdateDB(psInsSizeQry);
                        
                        }else if(DesignButton.isSelected()){
                             Calendar rightNow = Calendar.getInstance();
                             java.util.Date d = rightNow.getTime();
                             java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
                             String timeformat = f.format(d);
                             
                             String DesignCodeValue = token.nextToken().trim();
                             String DesignNameValue = token.nextToken().trim();
                             String CustomerValue = token.nextToken().trim();
                             psDesignQry.setString(1,DesignCodeValue);
                             psDesignQry.setString(2,DesignNameValue);
                             psDesignQry.setString(3,CustomerValue);
                             psDesignQry.setDate(4,new java.sql.Date(System.currentTimeMillis()));
                             
                             BTrek.getDB().preQueryToUpdateDB(psDesignQry);
                        }else if(QCRejMatButton.isSelected()){
                            
                            String MatRejectValue = token.nextToken().trim();
                            String DescValue = token.nextToken().trim();
                            
                            psQCRejectMatQry.setString(1,MatRejectValue);
                            psQCRejectMatQry.setString(2,DescValue);
                            BTrek.getDB().preQueryToUpdateDB(psQCRejectMatQry);
                        
                        }else if(OperationButton.isSelected()){
                            String OpcodeValue = token.nextToken().trim();
                            String maincodeValue = token.nextToken().trim();
                            String subcodeValue = token.nextToken().trim();
                            String DescValue = token.nextToken().trim();
                            double PiecerateValue = Double.parseDouble(token.nextToken().trim());
                            double samValue = Double.parseDouble(token.nextToken().trim());
                                                        
                            if(OpcodeValue.length() > 6){
                                JOptionPane.showMessageDialog(null,BTrek.getRBString("IDOperationCodeErr"), BTrek.getRBString("Message"), 1);
                                return;
                            }else if(maincodeValue.length() > 4){
                                JOptionPane.showMessageDialog(null,BTrek.getRBString("IDMainCodeErr"), BTrek.getRBString("Message"), 1);
                                return;
                            }else{    
                                psOperationQry.setString(1,OpcodeValue);
                                psOperationQry.setString(2,maincodeValue);
                                psOperationQry.setString(3,subcodeValue);
                                psOperationQry.setString(4,DescValue);
                                psOperationQry.setDouble(5,PiecerateValue);
                                psOperationQry.setDouble(6,samValue);
                                BTrek.getDB().preQueryToUpdateDB(psOperationQry);
                            }
                        } else if(EmpButton.isSelected()){
                            String EmpIDValue = token.nextToken().trim();
                            String EmpCardNoValue = token.nextToken().trim();
                            String FnameValue = token.nextToken().trim();
                            String LNameValue = token.nextToken().trim();
                            String LEDNameValue = token.nextToken().trim();
                            String SexValue = token.nextToken().trim();
                            String HireDateValue = token.nextToken().trim();
                            String SkillLevelValue = token.nextToken().trim();
                            if(EmpCardNoValue.length() != 8){
                                JOptionPane.showMessageDialog(null,BTrek.getRBString("IDEmpCardNo"), BTrek.getRBString("Message"), 1);
                                return;
                            }else{
                                psEmployeeQry .setString(1,EmpIDValue);
                                psEmployeeQry .setString(2,EmpCardNoValue);
                                psEmployeeQry .setString(3,FnameValue);
                                psEmployeeQry .setString(4,LNameValue);
                                psEmployeeQry .setString(5,LEDNameValue);
                                psEmployeeQry .setString(6,SexValue);
                                
                                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                                java.util.Date convertedDate = dateFormat.parse(HireDateValue); 
                                java.sql.Date new_Date = new java.sql.Date(convertedDate.getTime());
                                psEmployeeQry.setDate(7,new_Date);
                                psEmployeeQry .setString(8,SkillLevelValue);
                                BTrek.getDB().preQueryToUpdateDB(psEmployeeQry);
                            }        
                        } else if(QCRejEWButton.isSelected()){
                            String EwRejectValue = token.nextToken().trim();
                            String DescValue = token.nextToken().trim();
                            psQCRejectEWQry.setString(1,EwRejectValue);
                            psQCRejectEWQry.setString(2,DescValue);
                            BTrek.getDB().preQueryToUpdateDB(psQCRejectEWQry);
                        }
                        // New Data imported to the database
                        NewDataFlag = true;
                    } catch (SQLException sqle) {
                        try{
                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                            // Record exists flag
                            EntryExistFlag = true;
                        } catch (Exception ex){
                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                        }
                    } catch (Exception ex2) {
                        System.out.println(ex2);}
                }
            }
            if(!EntryExistFlag || NewDataFlag){
                JOptionPane.showMessageDialog(null,desFileStringname + " " + BTrek.getRBString("IDImpIntoDB"), BTrek.getRBString("Message"), 1);
            }
            EntryExistFlag = false;
            NewDataFlag = false;
            
            fr.close();
            br.close();
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"ImportFrame: importQCRejectEW()\n"+ ex2, BTrek.getRBString("Message"), 1);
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
            Logger.getLogger(ImportFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
