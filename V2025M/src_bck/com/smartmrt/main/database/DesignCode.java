// $Id: DesignCode.java,v 1.6 2006/03/15 07:54:01 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 10 Jun 2003
 *
 * Modified By Singapore Machinery
 * Date: 14 April 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 * 
 * Modified Date        Description
 *18/07/2017            Enable user to preview the image uploaded in design
 *********************************************************/

package com.smartmrt.main.database;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.smartmrt.production.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import java.io.*;
import java.awt.Toolkit;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.*;
import javax.swing.border.*;
import javax.imageio.*;
import com.jgoodies.forms.factories.ButtonBarFactory;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DesignCode extends JFrame
        implements WindowListener {
    
    static ExportImportempdata exportImport = new ExportImportempdata();
    ModDesignSeq designSeqFrame;
    JFrame designCodeFrame;
    JTable designCodeDBTable;
    MyTableModel designCodeDBTM;
    SimpleInternalFrame designPane, editForm;
    JPanel editingPane;
    JTextField designTxt,designDescTxt,buyersTxt,picfileLinkTxt,desfileLinkTxt,subCodeTxt;
    JButton okButton,cancelButton,browseDesButton;
    JButton selectButton,newButton,editButton,delButton,closeButton,browsePicButton,viewPicButton;
    JButton setSeqButton, saveAsButton;
    JButton printButton;
    JButton exportButton;
    JButton importButton;
    JScrollPane designCodeDBTableSclPane;

    String pifFileStringname,desFileStringname;
    //Global Variables
    JFileChooser fc;
    ImageIcon  aImageIcon;
    
    static int H_GAP = 8;
    static int V_GAP = 8;
    static int mainDBTWidth = 420;
    static int mainDBTHeight = 200;
    static String sdesign,sdescription;
    public static String frameName="";
    Object[] gettabledata= new Object[6];
    
    String MoDB = "SELECT DISTINCT DESIGNNO FROM MO";
    
    String DesignDB = "SELECT DISTINCT DESIGNCODE FROM DESIGN ORDER BY DESIGNCODE ASC";
    String DelDesignSeqDB = "DELETE FROM DESIGNSEQ WHERE DESIGNCODE = ? ";
    String DesignSeqSourceDB = "SELECT * FROM DESIGNSEQ WHERE DESIGNCODE = ? ORDER BY DESIGNCODE ASC";
    String InsDesignSeqTargetDB = "INSERT INTO DESIGNSEQ(OPCODE,OPDESC,DESIGNCODE,DESIGNNAME,SEQNO,PIECERATE,SAM) VALUES (?,?,?,?,?,?,?) ";
    
    static PreparedStatement psMoDB;
    static PreparedStatement psDesignDB;
    static PreparedStatement psDelDesignSeqDB;
    static PreparedStatement psDesignSeqSourceDB;
    static PreparedStatement psInsDesignSeqTargetDB;
    
    Vector MoDBVec, DesignSeqDirVec, DesignDBVec, DesignSeqSourceDBVec;
    
    String tableString1,tableString2,tableString3,tableString4,tableString5,tableString6,DesignNoValue;
    
    boolean setEditFlag;
    boolean saveAsSeqFlag;
    
    JLabel pictureL;
    Vector vecNewTable;
    Vector designColName;
    
    ImageIcon iconset;
    
    // new copy designSeq pane
    JFrame copySeqFrame = new JFrame(BTrek.getRBString("DDBCpSeqFrameTitle"));
    JSearchableComboBox designSeqSCB;
    JButton copyConfirmButton, copyCancelButton;
    
    //constructor
    public DesignCode(){
        super(BTrek.getRBString("DDBFrameTitle"));
        designCodeFrame = this;
        this.addWindowListener(this);
        vecNewTable = new Vector();
        //create col name for the table
        designColName = new Vector();
        designColName.add(BTrek.getRBString("TCDDBDesignCode"));
        designColName.add(BTrek.getRBString("TCDDBDesc"));
        designColName.add(BTrek.getRBString("TCDDBCustomer"));
        designColName.add(BTrek.getRBString("TCDDBPicFile"));
        designColName.add(BTrek.getRBString("TCDDBPicFile"));
        createContent();
        createCopySeqFrame();

        pack();
        
        int frameWidth = designCodeFrame.getWidth();
        int frameHeight = designCodeFrame.getHeight();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                frameWidth,
                frameHeight);
    }
    
    private void createCopySeqFrame(){
        Container contentPane = copySeqFrame.getContentPane();
        try {
            copySeqFrame.setIconImage(ImageIO.read(copySeqFrame.getClass().getResource("/com/smartmrt/smartMRT.png")));
        } catch (IOException ex) {
            Logger.getLogger(DesignCode.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        designSeqSCB = new JSearchableComboBox();
        copyConfirmButton = new JButton(BTrek.getRBString("ConfirmButton"));
        copyCancelButton = new JButton(BTrek.getRBString("CancelButton"));
        
        FormLayout layout = new FormLayout("10dlu, P, 4dlu, 100dlu, 10dlu",
                "10dlu, P, 6dlu, P, 10dlu");
        
        PanelBuilder formBuilder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();
        formBuilder.addLabel(BTrek.getRBString("DDBCpSeqL"), cc.xy(2,2));
        formBuilder.add(designSeqSCB, cc.xy(4,2));
        formBuilder.add(ButtonBarFactory.buildRightAlignedBar(copyConfirmButton,
                copyCancelButton),
                cc.xywh(2,4,3,1));
        
        contentPane.add(formBuilder.getPanel(), BorderLayout.CENTER);
        
        copySeqFrame.pack();
        
        int frameWidth = copySeqFrame.getWidth();
        int frameHeight = copySeqFrame.getHeight();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        copySeqFrame.setBounds(startX, startY,
                frameWidth,
                frameHeight);
        copyConfirmCancelAction();
    }
    
    private void copyConfirmCancelAction(){
        copyConfirmButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                //check which option is chosen and then create a new file and copy
                if( (designSeqSCB.getSelectedItem() != null) &&
                        (!designTxt.getText().trim().equals("")) ){
                        String confirmTxt = BTrek.getRBString("DDBSeqOverWrtMsg");
                        String confirmTitle = BTrek.getRBString("OverwrtConfirmTitle");
                        int optionType = JOptionPane.YES_NO_OPTION;
                        int msgType = JOptionPane.WARNING_MESSAGE;
                        
                        int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                                optionType, msgType);
                        if(selectedValue == 0){
                        // if copyFlag is turn on, exec the actual copy.
                        try{
                        //clear previous designseq
                        psDelDesignSeqDB.setString(1,designTxt.getText());    
                        BTrek.getMasterDB().preQueryToUpdateDB(psDelDesignSeqDB);
                        //retrieve designseq from selected designcode
                        psDesignSeqSourceDB.setString(1,designSeqSCB.getSelectedItem().toString());    
                        DesignSeqSourceDBVec = BTrek.getMasterDB().preQueryToVector(psDesignSeqSourceDB);   
                        // insert new designseq
                        for(int i=0; i < DesignSeqSourceDBVec.size(); i++){
                            psInsDesignSeqTargetDB.setString(1,((Vector)DesignSeqSourceDBVec.elementAt(i)).elementAt(0).toString());
                            psInsDesignSeqTargetDB.setString(2,((Vector)DesignSeqSourceDBVec.elementAt(i)).elementAt(1).toString());
                            psInsDesignSeqTargetDB.setString(3,designTxt.getText());
                            psInsDesignSeqTargetDB.setString(4,((Vector)DesignSeqSourceDBVec.elementAt(i)).elementAt(3).toString());
                            psInsDesignSeqTargetDB.setInt(5,Integer.parseInt(((Vector)DesignSeqSourceDBVec.elementAt(i)).elementAt(4).toString()));
                            psInsDesignSeqTargetDB.setDouble(6,Double.parseDouble(((Vector)DesignSeqSourceDBVec.elementAt(i)).elementAt(5).toString()));
                            psInsDesignSeqTargetDB.setDouble(7,Double.parseDouble(((Vector)DesignSeqSourceDBVec.elementAt(i)).elementAt(6).toString()));
                            BTrek.getMasterDB().preQueryToUpdateDB(psInsDesignSeqTargetDB);
                        }
                        copySeqFrame.setVisible(false);
                    } catch (SQLException sqle) {
                        try{
                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                        } catch (Exception ex){
                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                        }
                    }
                    }
                }
            }
        });
        copyCancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                copySeqFrame.setVisible(false);
            }
        });
    }
    
    private void showCopyFrame(){
        try{
            DesignDBVec = BTrek.getMasterDB().preQueryToVector(psDesignDB);
            //make sure that there is a designCode selected
            if(!(designTxt.getText().trim().equals(""))){
                //retrive the designCode with designSeq and show the copy frame
                String [] fileList = new File("designSeq/").list();
                Vector designCodeList = new Vector();
                
                for(int i=0; i < DesignDBVec.size(); i++){
                //a file with a least one character name and extension .dsq
                designCodeList.add(((Vector)DesignDBVec).elementAt(i).toString());
                }
                DefaultComboBoxModel CBM = new DefaultComboBoxModel(designCodeList);
                designSeqSCB.setModel(CBM);
            }
            copySeqFrame.setVisible(true);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(designCodeFrame, BTrek.getRBString("DDBErrCpSeq")+": \n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void createContent(){
        Container contentPane = designCodeFrame.getContentPane();
        JPanel TopMost = new JPanel();
        TopMost.setLayout(new BorderLayout());
        JPanel framePane = new JPanel();
        //leftPane -- designPanel
        framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        framePane.setLayout(new BorderLayout(H_GAP, V_GAP));
        
        JPanel rightPane = new JPanel();
        rightPane.setLayout(new BorderLayout(H_GAP, V_GAP));
        
        pictureL= new JLabel();
        pictureL.setOpaque(true);
        pictureL.setBackground(Color.WHITE);
        pictureL.setHorizontalAlignment(SwingConstants.CENTER);
        pictureL.setVerticalAlignment(SwingConstants.CENTER);
        
        JScrollPane pictureSclPane = new JScrollPane(pictureL);
        pictureSclPane.setPreferredSize(new Dimension(330,250));
        pictureSclPane.setMinimumSize(new Dimension(330,250));
        
        designCodePanel();
        editFormPanel();
        
        printButtonAction();
        newButtonAction();
        editButtonAction();
        delButtonAction();
        selectAction();
        
        rightPane.add(pictureSclPane, BorderLayout.CENTER);
        rightPane.add(editingPane, BorderLayout.SOUTH);
        // put designPanel on the left & editingPane on the right
        framePane.add(designPane, BorderLayout.CENTER);
        framePane.add(rightPane, BorderLayout.EAST);
        TopMost.add(framePane,BorderLayout.CENTER);
        // All the panel together
        contentPane.add(TopMost, BorderLayout.CENTER);
        enableEditForm(false);
    }
    
    private void designCodePanel(){
        designPane = new SimpleInternalFrame(BTrek.getRBString("DDBDesignCodeL"));
        JPanel designPaneContent = new JPanel();
        designPaneContent.setLayout(new BorderLayout());
        //create and show database table
        designCodeDBTable = new JTable();
        designCodeDBTableSclPane = new JScrollPane(designCodeDBTable);
        designCodeDBTableSclPane.setPreferredSize(new Dimension(mainDBTWidth,mainDBTHeight));
        designCodeDBTableSclPane.setMinimumSize(new Dimension(mainDBTWidth,mainDBTHeight));
        designCodeDBTableSclPane.setBorder(new EmptyBorder(0,0,0,0));
        designCodeDBTableSclPane.getViewport().setBackground(Color.WHITE);
        
        //set tab traversal
        designCodeDBTable = (JTable)(SMCUtility.setTabTraversal((Component)designCodeDBTable));
        
        exportButton = createExportButton();
        importButton = createImportButton();
        
        importButton = new JButton(BTrek.getRBString("ImportButton"));
        exportButton = new JButton(BTrek.getRBString("ExportButton"));
        
        ButtonBarBuilder OKCancelButtonBuilder = new ButtonBarBuilder();
        OKCancelButtonBuilder.addGridded(importButton);
        OKCancelButtonBuilder.addGlue();
        OKCancelButtonBuilder.addRelatedGap();
        OKCancelButtonBuilder.addGridded(exportButton);
        OKCancelButtonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        
        selectButton = new JButton(BTrek.getRBString("DDBSelButton"));
        JPanel buttonBarPane = ButtonBarFactory.buildCenteredBar(importButton,exportButton);
        buttonBarPane.setBorder(new EmptyBorder(5,5,5,5));
        buttonBarPane.setBackground(new Color(220,215,200));
        
        designPaneContent.add(designCodeDBTableSclPane, BorderLayout.CENTER);
        designPaneContent.add(buttonBarPane, BorderLayout.SOUTH);
        
        designPane.setContent(designPaneContent);
        
        try
        {
            psMoDB = BTrek.getMasterDB().getPreStat(MoDB);
            psDesignDB = BTrek.getMasterDB().getPreStat(DesignDB);
            psDelDesignSeqDB = BTrek.getMasterDB().getPreStat(DelDesignSeqDB);
            psDesignSeqSourceDB = BTrek.getMasterDB().getPreStat(DesignSeqSourceDB);
            psInsDesignSeqTargetDB = BTrek.getMasterDB().getPreStat(InsDesignSeqTargetDB);
        } 
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        displayDesigncode();
        Export_Button();
        Import_Button();
        //set table single selectionMode
        designCodeDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel rowSM = designCodeDBTable.getSelectionModel();
        
        rowSM.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                //Ignore extra messages.
                if (e.getValueIsAdjusting()){
                    return;
                }
                ListSelectionModel lsm = (ListSelectionModel)e.getSource();
                if (lsm.isSelectionEmpty()) {
                } else {
                    int selectedRow = lsm.getMinSelectionIndex();
                    int selRow = designCodeDBTable.getSelectedRow();
                    DesignNoValue = designCodeDBTable.getValueAt(selRow,0).toString();
                    printData(selectedRow,0,designCodeDBTable);
                }
            }
        });
    }
    
    private void editFormPanel(){
        editingPane = new JPanel();
        editingPane.setLayout(new BorderLayout());
        // -- create edit form -----------------------------
        editForm = new SimpleInternalFrame(BTrek.getRBString("EditFormTitle"));
        JPanel editFormContent = new JPanel();
        editFormContent.setLayout(new BoxLayout(editFormContent, BoxLayout.Y_AXIS));
        editFormContent.setBorder(BorderFactory.createEmptyBorder(5,10,10,10));
        // edit form components
        JLabel designNumL = new JLabel(BTrek.getRBString("DDBDesignCode")/*+ " " + BTrek.getRBString("AlphaNumericMsg")*/, JLabel.LEFT);
         JLabel subCodeL = new JLabel(BTrek.getRBString("ODBSubCodeL")/*+ " " + BTrek.getRBString("AlphaNumericMsg")*/, JLabel.LEFT);
        JLabel designDesL = new JLabel(BTrek.getRBString("DDBDesc"), JLabel.LEFT);
        JLabel buyersL = new JLabel(BTrek.getRBString("DDBCustomer"), JLabel.LEFT);
        JLabel fileLinkL = new JLabel(BTrek.getRBString("DDBPicFile"), JLabel.LEFT);
        designTxt = new JTextField(10);
        designTxt.setDocument(new JTextFieldLimit(10));
         subCodeTxt = new JTextField(10);
        subCodeTxt.setDocument(new JTextFieldLimit(10));
        designDescTxt = new JTextField(30);
        designDescTxt.setDocument(new JTextFieldLimit(100));
        buyersTxt = new JTextField(15);
        buyersTxt.setDocument(new JTextFieldLimit(50));
        picfileLinkTxt	= new JTextField(25);
        picfileLinkTxt.setDocument(new JTextFieldLimit(100));
        desfileLinkTxt	= new JTextField(15);
        desfileLinkTxt.setDocument(new JTextFieldLimit(100));
        
        browsePicButton= new JButton(BTrek.getRBString("BrowseButton"));
        browseDesButton= new JButton("Browse Desc");
        viewPicButton= new JButton("View Pic");
        
        okButton = new JButton(BTrek.getRBString("OKButton"));
        okButton.setMnemonic(KeyEvent.VK_F6);
        
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        cancelButton.setMnemonic(KeyEvent.VK_F7);
        
        SMCUtility.CheckTextFieldForComma(designTxt);
        SMCUtility.CheckTextFieldForComma(subCodeTxt);
        SMCUtility.CheckTextFieldForComma(designDescTxt);
        SMCUtility.CheckTextFieldForComma(buyersTxt);
        
        okButtonAction();
        cancelButtonAction();
        browseButtonAction();
        browse2ButtonAction();
        //add design number and text
        JPanel floor1 = new JPanel();
        floor1.setLayout(new BoxLayout(floor1, BoxLayout.X_AXIS));
        floor1.setBorder(BorderFactory.createEmptyBorder(1,0,0,0));
        JPanel designBox = new JPanel();
        designBox.setLayout(new BorderLayout());
        designBox.add(designNumL, BorderLayout.NORTH);
        designBox.add(designTxt, BorderLayout.WEST);
         designBox.add(Box.createHorizontalStrut(10));
        JPanel subBox = new JPanel();
        subBox.setLayout(new BorderLayout());
        subBox.add(subCodeL, BorderLayout.NORTH);
        subBox.add(subCodeTxt, BorderLayout.WEST);
        floor1.add(designBox);
        floor1.add(Box.createRigidArea(new Dimension(5,0)));
            floor1.add(subBox);
        //add description no and text
        //layout the components
        JPanel floor2 = new JPanel();
        floor2.setLayout(new BoxLayout(floor2, BoxLayout.X_AXIS));
        floor2.setBorder(BorderFactory.createEmptyBorder(1,0,0,0));
        
        JPanel descBox = new JPanel();
        descBox.setLayout(new BorderLayout());
        
        descBox.add(designDesL, BorderLayout.NORTH);
        descBox.add(designDescTxt, BorderLayout.WEST);
        floor2.add(descBox);
        //Buyer box added
        JPanel floor3 = new JPanel();
        floor3.setLayout(new BoxLayout(floor3, BoxLayout.X_AXIS));
        floor3.setBorder(BorderFactory.createEmptyBorder(1,0,0,0));
        
        JPanel attachBox = new JPanel();
        attachBox.setLayout(new BorderLayout());
        
        attachBox.add(buyersL, BorderLayout.NORTH);
        attachBox.add(buyersTxt, BorderLayout.WEST);
        floor3.add(attachBox);
        //FileLink
        JPanel floor4 = new JPanel();
        floor4.setLayout(new BoxLayout(floor4, BoxLayout.X_AXIS));
        floor4.setBorder(BorderFactory.createEmptyBorder(1,0,0,0));
        
        JPanel linkBox = new JPanel();
        linkBox.setLayout(new BoxLayout(linkBox, BoxLayout.X_AXIS));
        linkBox.add(picfileLinkTxt);
        linkBox.add(Box.createHorizontalStrut(10));
        linkBox.add(browsePicButton);
        
        JPanel filelinkBox = new JPanel();
        filelinkBox.setLayout(new BorderLayout());
        filelinkBox.add(fileLinkL, BorderLayout.NORTH);
        filelinkBox.add(linkBox, BorderLayout.WEST);
        floor4.add(filelinkBox);
        JPanel floor5 = ButtonBarFactory.buildLeftAlignedBar(okButton,
                cancelButton);
        floor5.setBorder(BorderFactory.createEmptyBorder(10,0,0,0));
        JPanel editinner= new JPanel();
        editinner.setLayout(new BoxLayout(editinner, BoxLayout.Y_AXIS));
        editinner.add(floor1);
        editinner.add(Box.createHorizontalStrut(10));
        editinner.add(floor2);
        editinner.add(Box.createHorizontalStrut(10));
        editinner.add(floor3);
        editinner.add(Box.createHorizontalStrut(10));
        editinner.add(floor4);
        editinner.add(Box.createHorizontalStrut(10));
        editinner.add(floor5);
        editFormContent.add(editinner);
        editForm.setContent(editFormContent);
        //put the text boxes and buttons in edit form
        // -- create database interactive buttons (new, edit & delete) -----
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        
        closeButton = createCloseButton();
        
        newButton = new JButton(BTrek.getRBString("NewButton"));
        editButton = new JButton(BTrek.getRBString("EditButton"));
        delButton = new JButton(BTrek.getRBString("DelButton"));
        
        setSeqButton = new JButton(BTrek.getRBString("DDBSetSeqButton"));
        saveAsButton = new JButton(BTrek.getRBString("DDBCpSeqButton"));
        
        setseqButtonAction();
        saveAsButtonAction();
        
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(newButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(delButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(editButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        buttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        
        JPanel buttonPane_2 = ButtonBarFactory.buildCenteredBar(saveAsButton,
                setSeqButton);
        buttonPane_2.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel buttonPane = new JPanel(new BorderLayout());
        buttonPane.add(buttonBuilder.getPanel(), BorderLayout.CENTER);
        buttonPane.add(buttonPane_2, BorderLayout.SOUTH);
        
        editingPane.add(editForm, BorderLayout.NORTH);
        editingPane.add(buttonPane, BorderLayout.CENTER);
    }
    
    public void setseqButtonAction() {
        setSeqButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                //close MainCode JInternalFrame
                try
                {
                    sdesign=designTxt.getText();
                    sdescription=designDescTxt.getText();
                    //frameName="DesignSeq";
                    exportImport.frameName="DesignSeq";
                    BTrek.get_empdata().createpasskeyFrame();
                } 
                catch (Exception ex){
                    JOptionPane.showMessageDialog(designCodeFrame, ex, BTrek.getRBString("Message"), 1);
                }
            }
        });
    }
    public void DisplayDesignSeqFrame()
    {
        if((sdesign.equals("")) && (sdescription.equals(""))){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("DDBErrSelMsg"), BTrek.getRBString("Message"), 1);
        } else{
            showDesignSeq(sdesign, sdescription);
        }
    }
    
 private JButton createExportButton() {
        JButton ExportButton = new JButton(BTrek.getRBString("ExportButton"));
        ExportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
               Export_Button();
            }
        });
        return ExportButton;
    }
    
     private JButton createImportButton() {
        JButton ImportButton = new JButton(BTrek.getRBString("ImportButton"));
        ImportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Import_Button();
            }
        });
        return ImportButton;
    }
    
     public void Export_Button() {
        exportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                BTrek.get_empdata().exportcode="5";
                BTrek.get_empdata().Export_maincode(BTrek.getRBString("DDBDesignCode"));
            }
        });
    }
     
     public void Import_Button() {
        importButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
               exportImport.frameName="ImportFrame"; 
               BTrek.get_empdata().createpasskeyFrame();
               BTrek.get_empdata().importcode="5";
            }
        });
    }
    public void saveAsButtonAction(){
        saveAsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showCopyFrame();
            }
        });
    }
    
    // Add OK button action
    public void okButtonAction(){
        okButton.addActionListener(new ActionListener()	{
            public void actionPerformed(ActionEvent e) {
                //close MainCode JInternalFrame
                try{
                    designTxt.setText(designTxt.getText().toUpperCase());
                    String st1=designTxt.getText();
                    String st2=designDescTxt.getText();
                    String st3=buyersTxt.getText();
                    String st4=picfileLinkTxt.getText();
                    String st5=desfileLinkTxt.getText();
                    
                    if(st1.equals("")) {
                        JOptionPane.showMessageDialog(null,BTrek.getRBString("DDBErrNoCode"), BTrek.getRBString("Message"), 1);
                    } else if(st1.indexOf("|") != -1){
                        JOptionPane.showMessageDialog(null,BTrek.getRBString("DDBErrCodeInvalid"), BTrek.getRBString("Message"), 1);
                    } else if(st2.equals("")) {
                        JOptionPane.showMessageDialog(null,BTrek.getRBString("DDBErrNoDesc"), BTrek.getRBString("Message"), 1);
                    }
                    else {
                        String S1= new String(designDescTxt.getText());
                        String S2= new String(designTxt.getText()+"-"+subCodeTxt.getText());
                        String S3= new String(buyersTxt.getText());
                        String S4= new String(picfileLinkTxt.getText());
                        String S5= new String(desfileLinkTxt.getText());
                         String S6= new String(designTxt.getText());
                          String S7= new String(subCodeTxt.getText());
                        if(setEditFlag) {
                            insertDesigncode(S1,S2,S3,S4,S5,S6,S7);
                            displayDesigncode();
                        } else {
                            updateDesigncode(S1,tableString1,S3,S4,S5);
                            displayDesigncode();
                        }
                        okButton.setEnabled(false);
                        cancelButton.setEnabled(false);
                        newButton.setEnabled(true);
                        editButton.setEnabled(true);
                        delButton.setEnabled(true);
                        
                        designTxt.setText("");
                         subCodeTxt.setText("");
                        designDescTxt.setText("");
                        buyersTxt.setText("");
                        picfileLinkTxt.setText("");
                        desfileLinkTxt.setText("");
                        
                        designDescTxt.setEditable(false);
                        enableEditForm(false);
                        designCodeDBTable.clearSelection();
                        designCodeDBTable.setEnabled(true);
                    }
                } catch (Exception ex)	{
                    JOptionPane.showMessageDialog(designCodeFrame, ex, BTrek.getRBString("Message"), 1);
                }
            }
        });
    }
    
    // Add cancel button action
    public void cancelButtonAction(){
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                //close MainCode JInternalFrame
                try{
                    designTxt.setText("");
                    subCodeTxt.setText("");
                    designDescTxt.setText("");
                    buyersTxt.setText("");
                    picfileLinkTxt.setText("");
                    desfileLinkTxt.setText("");
                    
                    newButton.setEnabled(true);
                    editButton.setEnabled(true);
                    delButton.setEnabled(true);
                    
                    okButton.setEnabled(false);
                    cancelButton.setEnabled(false);
                    
                    enableEditForm(false);
                    designCodeDBTable.clearSelection();
                    designCodeDBTable.setEnabled(true);
                    
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(designCodeFrame, ex, BTrek.getRBString("Message"), 1);
                }
            }
        });
    }
    
    public void printButtonAction(){
        ActionListener action = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PrintSMRT.printDesignCodePage();
            }
        };
        printButton.addActionListener(action);
    }
    
    // Action for new Button
    public void newButtonAction(){
        newButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                //close MainCode JInternalFrame
                try{
                    designDescTxt.setText("");
                    designTxt.setText("");
                     subCodeTxt.setText("");
                    buyersTxt.setText("");
                    picfileLinkTxt.setText("");
                    desfileLinkTxt.setText("");
                    enableEditForm(true);
                    editButton.setEnabled(false);
                    delButton.setEnabled(false);
                    setEditFlag=true;
                    designCodeDBTable.clearSelection();
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(designCodeFrame, ex, BTrek.getRBString("Message"), 1);
                }
            }
        });
    }
    
    // Action for edit Button
    public void editButtonAction(){
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                //close MainCode JInternalFrame
                try{
                    if((designTxt.getText().equals("") ==true)&&
                            (designDescTxt.getText().equals("")==true)) {
                        JOptionPane.showMessageDialog(null,BTrek.getRBString("DDBErrSelMsg"), BTrek.getRBString("Message"), 1);
                    } else {
                        designTxt.setText(gettabledata[0].toString());
                        designDescTxt.setText( gettabledata[1].toString());
                        buyersTxt.setText(gettabledata[2].toString());
                        picfileLinkTxt.setText(gettabledata[3].toString());
                        desfileLinkTxt.setText(gettabledata[4].toString());
                        
                        enableEditForm(true);
                        
                        newButton.setEnabled(false);
                        editButton.setEnabled(false);
                        delButton.setEnabled(false);
                        
                        enableEditForm(true);
                        setEditFlag=false;
                        designTxt.setEditable(false);
                         subCodeTxt.setEditable(false);
                    }
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(designCodeFrame, ex, BTrek.getRBString("Message"), 1);
                }
            }
        });
    }
    
    // Action for delete Button
    public void delButtonAction(){
        delButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                //close MainCode JInternalFrame
                try{
                    if((designTxt.getText().equals("") ==true)&&
                            (designDescTxt.getText().equals("")==true)) {
                        JOptionPane.showMessageDialog(null,BTrek.getRBString("DDBErrSelDelMsg"), BTrek.getRBString("Message"), 1);
                    } else {
                        try{
                            MoDBVec = BTrek.getMasterDB().preQueryToVector(psMoDB);
                            for(int k=0; k < MoDBVec.size(); k++){
                                if(DesignNoValue.equals(((Vector)MoDBVec).elementAt(k).toString())){
                                    JOptionPane.showMessageDialog(null,BTrek.getRBString("DDBErrCodeInUse"), BTrek.getRBString("Message"), 1);
                                    return;
                                }
                            }
                        } catch (SQLException sqle){
                            try{
                                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                            } catch (Exception ex){
                                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                            }
                        }
                        int n = JOptionPane.showConfirmDialog(null,
                                BTrek.getRBString("DDBDelCfmMsg")+"\n"+
                                designTxt.getText(), "Warning",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE);
                        if(n==0) {
                            deleteDesigncode(tableString1);
                            displayDesigncode();
                            designTxt.setText("");
                             subCodeTxt.setText("");
                             designDescTxt.setText("");
                            buyersTxt.setText("");
                            picfileLinkTxt.setText("");
                            desfileLinkTxt.setText("");
                        }
                    }
                } catch (Exception ex){
                    JOptionPane.showMessageDialog(designCodeFrame, ex, BTrek.getRBString("Message"), 1);
                }
            }
        });
    }
    // get the value at the selected row from the table
    
    private void printData(int numRows,int numCols,JTable table){
        
        javax.swing.table.TableModel model = table.getModel();
        int j=numCols;
        int k=numRows;
        for (int i=0; i <= 5; i++) {
            gettabledata[i]=(model.getValueAt(k, j));
            j++;
        }
        tableString1=new String(gettabledata[0].toString());
        tableString2=new String(gettabledata[1].toString());
        tableString3=new String(gettabledata[2].toString());
        tableString4=new String(gettabledata[3].toString());
        tableString5=new String(gettabledata[4].toString());
         tableString6=new String(gettabledata[5].toString());
        
        designTxt.setText(tableString1);
        designDescTxt.setText(tableString2);
        buyersTxt.setText(tableString3);
        picfileLinkTxt.setText(tableString4);
        subCodeTxt.setText(tableString5);
        String rootDir = BTrek.getDesignImagePath();
        String path = rootDir+tableString4;
        File file1 = new File(path);
        
        if (file1.exists()) {
            try{
                //Singapore Machinery: Testing
                iconset = new ImageIcon(path);
                pictureL.setIcon(iconset);
            }catch(Exception ioe){
                JOptionPane.showMessageDialog(null,ioe, BTrek.getRBString("Message"), 1);
            }
        } else{
            pictureL.setIcon(null);
        }
        desfileLinkTxt.setText(tableString5);
    }
    /**************************************************
     * execute SQL query to fetch all data from machine
     * database and display it in the table
     **************************************************/
    public void displayDesigncode(){
        String selMain = "SELECT DesignCode , DesignName Description, Customer, "+
                "PicFile,subcode, DescFile from DESIGN ORDER BY DesignCode";
        try{
            designCodeDBTM = new MyTableModel(BTrek.getMasterDB().queryToVector(selMain),designColName);
            TableSorter sorter = new TableSorter(designCodeDBTM);
            designCodeDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(designCodeDBTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        //force the tablesize to be big to able to scroll in scrollpane
        designCodeDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        designCodeDBTable.getTableHeader().setReorderingAllowed(false);
        
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {100,180,120,100,100};
        for(int i=0; i < widthSize.length; i++){
            column = designCodeDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    // delete from the database
    private void deleteDesigncode(String id) {
        String delMain =  "DELETE FROM DESIGN WHERE DesignCode=\'"+id+'\'';
        try{
            BTrek.getMasterDB().queryToUpdateDB(delMain);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        //delete the related designSeq
        File designSeqFile = new File("designSeq/"+id+".dsq");
        if(designSeqFile.exists()){
            designSeqFile.delete();
        }
    }
    
    // Update into database;
    private void updateDesigncode(String description,String designcode,
        String buyer,String fileLink,String desfileLink) {
        // to change time and date format
        Calendar rightNow = Calendar.getInstance();
        java.util.Date d = rightNow.getTime();
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        String timeformat = f.format(d);
        
        if(desfileLink.equals("")&&fileLink.equals("")) {
            fileLink="N.A";
            desfileLink="N.A";
        }
        
        String updateMain =  "UPDATE DESIGN "+
                "SET DesignName=N'"+description+"\',"+
                "Customer=N'"+buyer+"\',"+
                "PicFile=N'"+fileLink+"\',"+
                "DescFile=N'"+desfileLink+"\'"+
                "WHERE DesignCode=\'"+designcode+"\'";
        try{
            BTrek.getMasterDB().queryToUpdateDB(updateMain);
            MoDBVec = BTrek.getMasterDB().preQueryToVector(psMoDB);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
    }
    // Insert into database;
    
    private void insertDesigncode(String description,String designcode,
        String buyer,String fileLink,String desfileLink,String article, String subcode) {
        // to change time and date format
        Calendar rightNow = Calendar.getInstance();
        java.util.Date d = rightNow.getTime();
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        String timeformat = f.format(d);
        
        if(desfileLink.equals("")&&fileLink.equals("")) {
            fileLink="N.A";
            desfileLink="N.A";
        }
        String insertMain ="INSERT INTO DESIGN "+
                "(DesignCode, DesignName,Customer,EditTime,PicFile,DescFile,ARTICLEID,SUBCODE)"+
                "VALUES(N'"+
                designcode+"\',N'"+
                description+"\',N'"+
                buyer+"\',N'"+
                timeformat+"\',N'"+
                fileLink+"\',N'"+
                 desfileLink+"\',N'"+
                 article+"\',N'"+
                subcode+"\')";          
        try{
            BTrek.getMasterDB().queryToUpdateDB(insertMain);
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
    }
    
    public void enableEditForm(boolean enable){
        if(enable){
            designDescTxt.setEditable(true);
            designTxt.setEditable(true);
            subCodeTxt.setEditable(true);
            buyersTxt.setEditable(true);
            picfileLinkTxt.setEditable(true);
            desfileLinkTxt.setEditable(true);
            okButton.setEnabled(true);
            cancelButton.setEnabled(true);
            browsePicButton.setEnabled(true);
            browseDesButton.setEnabled(true);
            viewPicButton.setEnabled(true);
        } else{
            designDescTxt.setEditable(false);
            designTxt.setEditable(false);
            subCodeTxt.setEditable(false);
            buyersTxt.setEditable(false);
            picfileLinkTxt.setEditable(false);
            desfileLinkTxt.setEditable(false);
            okButton.setEnabled(false);
            cancelButton.setEnabled(false);
            browsePicButton.setEnabled(false);
            browseDesButton.setEnabled(false);
            viewPicButton.setEnabled(false);
            pictureL.setIcon(null);
        }
    }
    
    // Action for Browse Button to open file dialog
    public void browseButtonAction() {
        browsePicButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e)	{
                Component frame = designCodeFrame;
                while ((frame != null) && !(frame instanceof Frame))
                    frame = frame.getParent();
                
                JFrame frame1=((JFrame)frame);
                //System.out.println("got Parent");
                fc = new JFileChooser();
                int returnVal = fc.showDialog(frame1,BTrek.getRBString("DDBSelFile"));
                
                if (returnVal == JFileChooser.APPROVE_OPTION) {
                    File file = fc.getSelectedFile();
                    String link1=file.getName();
                    String link=file.getAbsolutePath();
                    picfileLinkTxt.setText(link1);
                    //   get the details
                    String name=picfileLinkTxt.getText();
                    iconset=setNewIcon(link);
                    pictureL.setIcon(iconset);
                } 
                fc.setSelectedFile(null);
            }
        });
    }
    
    // Action for Browse Button to open file dialog
    public void browse2ButtonAction() {
        browseDesButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                Component frame =designCodeFrame;
                
                while ((frame != null) && !(frame instanceof Frame))
                    frame = frame.getParent();
                JFrame frame1=((JFrame)frame);
                fc = new JFileChooser();
                
                int returnVal = fc.showDialog(frame1,BTrek.getRBString("DDBSelFile"));
                
                if (returnVal == JFileChooser.APPROVE_OPTION) {
                    
                    File file = fc.getSelectedFile();
                    String link1=file.getName();
                    String link=file.getAbsolutePath();
                    desfileLinkTxt.setText(link1);
                    desFileStringname=desfileLinkTxt.getText();
                    
                    String rootDir = BTrek.getDesignImagePath();
                    String outputFile = rootDir+link1;
                    System.out.println("path:"+ outputFile  );
                    int c;
                    try{
                        FileReader in = new FileReader(file);
                        FileWriter out = new FileWriter(outputFile);
                        while ((c = in.read()) != -1)
                            out.write(c);
                        
                        in.close();
                        out.close();
                    } catch(IOException ex){
                        System.out.println("FileViewer: " + file + ": I/O Exception");
                    }
                }
            }
        });
    }
    
    public ImageIcon setNewIcon( String linkname) {
        try {
            File inFile = new File(linkname);
            String newfileName = inFile.getName();
            File outFile = new File(BTrek.getDesignImagePath()+newfileName);
            //copy file
            SMCUtility.copyFile(inFile, outFile);
        } catch (Exception e) {
            System.err.println(e);
        }
        iconset = new ImageIcon(linkname);
        return iconset;
    }
    
    public void selectAction(){
        selectButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = designCodeDBTable.getSelectedRow();
                if(selectedRow >= 0){
                    BTrek.getMO().refreshDesignCB();
                    BTrek.getMO().setDesignInfo(designTxt.getText());
                    designCodeFrame.setVisible(false);
                } else{
                    JOptionPane.showMessageDialog(designCodeFrame, BTrek.getRBString("DDBErrSelMsg"), BTrek.getRBString("Message"), 1);
                }
            }
        });
    }
    
    private void clearEntry(){
        designTxt.setText("");
        subCodeTxt.setText("");
        designDescTxt.setText("");
        buyersTxt.setText("");
        picfileLinkTxt.setText("");
        desfileLinkTxt.setText("");
        designCodeDBTable.clearSelection();
        enableEditForm(false);
        newButton.setEnabled(true);
        editButton.setEnabled(true);
        delButton.setEnabled(true);
    }
    
    /************************************************
     * Create close button
     ************************************************/
    private JButton createCloseButton() {
        JButton CloseButton = new JButton(BTrek.getRBString("CloseButton"));
        CloseButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                closeFrame();
            }
        });
        return CloseButton;
    }
    
    private void closeFrame(){
        //close COM Port connection to stop reading RFID card
        cancelButton.doClick();
        designCodeFrame.setVisible(false);
        designCodeFrame.dispose();
        
        if(exportImport.passkeyFrame != null)
        exportImport.passkeyFrame.dispose(); 
        
        if(exportImport.importFrame != null)
        exportImport.importFrame.dispose(); 
    }
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame(){
        //call the generic show()
        selectButton.setEnabled(false);
        clearEntry();
        displayDesigncode();
        
        designCodeFrame.show();
        if(designCodeFrame.getState() == Frame.ICONIFIED){
            designCodeFrame.setState(Frame.NORMAL);
        }
        designCodeFrame.toFront();
    }
    
    public void showFrameSelect(){
        selectButton.setEnabled(true);
        clearEntry();
        designCodeFrame.show();
        if(designCodeFrame.getState() == Frame.ICONIFIED){
            designCodeFrame.setState(Frame.NORMAL);
        }
        designCodeFrame.toFront();
    }
    
    //find and selec the row of given designCodeValue
    public void selectDesign(String designCodeValue){
        int designCodeCol = 0;
        //find and select the row which the given designCodeValue lies
        String value;
        for(int i=0; i < designCodeDBTable.getRowCount(); i++){
            value = designCodeDBTable.getValueAt(i, designCodeCol).toString();
            if(value.equals(designCodeValue)){
                designCodeDBTable.setRowSelectionInterval(i,i);
                break;
            }
        }
    }
    
    public void showDesignSeq(String designCode, String designDesc){
       // if(designSeqFrame == null){
            designSeqFrame = new ModDesignSeq();
      //  }
        designSeqFrame.showFrame(designCode, designDesc);
    }
    
    public ModDesignSeq getDesignSeq(){
        if(designSeqFrame == null){
            designSeqFrame = new ModDesignSeq();
        }
        return designSeqFrame;
    }
    
    //added for print
    public Vector getTableData(){
        return designCodeDBTM.getAllData();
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
        BTrek.getDesignCode().setAlwaysOnTop(false);
        Image icon = null;
        try {     
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(DesignCode.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //System.out.println("IF actived");
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}


