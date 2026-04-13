// $Id: QCDb.java,v 1.7 2006/03/15 07:54:01 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 17 July 2003
 *
 * Modified for cutting room
 * Date: 15 April 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software: Database QC Material/ Employee Work
 *********************************************************/

package com.smartmrt.QC;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;

import com.jgoodies.swing.panels.SimpleInternalFrame;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;

import java.io.*;
import java.sql.*;  //import all the JDBC classes

import javax.print.*;
import javax.print.attribute.*;
import javax.print.attribute.standard.*;
import java.awt.image.*;
import java.awt.print.*;

import java.awt.geom.*;

import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

import org.jfree.report.modules.parser.base.ReportGenerator;
import org.jfree.report.JFreeReport;
import org.jfree.report.modules.gui.base.PreviewFrame;

public class QCRejectDb extends JFrame implements WindowListener{
    
    JFrame MatEWFrame;
//    JFrame ColorPalletIFrame;
    
    //JPanel matPanel, ewPanel;
    SimpleInternalFrame matPanel, ewPanel;
    
    JTable matDBTable, ewDBTable;
    JScrollPane matDBSclPane, ewDBSclPane;
    String Gprodline,Gstnid,Gempid,Gbundleno,Gmono,Gdsncode,Gcolor,Gsize,
     Gopcode, Gopdesc,Gcuttinglot,Gmateriallot,Gmaterialcolor,Gmpartdesc,Gmpartno,
       Gmsubpartdesc,Gmsubpartno,Gppb,Gdatefrominspect,Gin_dsncode;
    java.util.Date todaydate = new java.util.Date();
    SimpleDateFormat returnDateFormatter = new SimpleDateFormat("yyyy/MM/dd");
   // SimpleDateFormat returnDateFormatter = new SimpleDateFormat("yyyy/MM/dd");
    String dateNow = returnDateFormatter.format(todaydate.getTime());
    java.util.Date componentDate;
    //database variable
    
    static String selMatDB = "SELECT MATREJECTCODE, DESCRIPTION FROM QCREJECTMAT ORDER BY MATREJECTCODE";
    static String selEwDB = "SELECT EWREJECTCODE, DESCRIPTION FROM QCREJECTEW ORDER BY EWREJECTCODE";
    static String insMatDB = "INSERT INTO QCREJECTMAT (MATREJECTCODE, DESCRIPTION) VALUES (?,?)";
    static String insEwDB = "INSERT INTO QCREJECTEW (EWREJECTCODE, DESCRIPTION) VALUES (?,?)";
    static String delMatDB = "DELETE FROM QCREJECTMAT WHERE MATREJECTCODE=?";
    static String delEwDB = "DELETE FROM QCREJECTEW WHERE EWREJECTCODE=?";
    static String updMatDB = "UPDATE QCREJECTMAT SET DESCRIPTION=? WHERE MATREJECTCODE=?";
    static String updEwDB = "UPDATE QCREJECTEW SET DESCRIPTION=? WHERE EWREJECTCODE=?";
    static String QCRejectMatRecDB = "SELECT DISTINCT MATREJECTCODE FROM QCREJECTMATREC";
    static String QCRejectEWRecDB = "SELECT DISTINCT EWREJECTCODE FROM QCREJECTEWREC";
    
    static PreparedStatement psSelMat;
    static PreparedStatement psSelEw;
    static PreparedStatement psInsMat;
    static PreparedStatement psInsEw;
    static PreparedStatement psDelMat;
    static PreparedStatement psDelEw;
    static PreparedStatement psUpdMat;
    static PreparedStatement psUpdEw;
    static PreparedStatement psQCRejectMatRecDB;
    static PreparedStatement psQCRejectEWRecDB;
    
    Vector QCRejectMatRecDBVec;
    Vector QCRejectEWRecDBVec;
    
    boolean matNewTrueEditFalseFlag;
    boolean ewNewTrueEditFalseFlag;
    
    //Display components
    
    static int H_GAP = 8;
    static int V_GAP = 8;
    
    static int matDBTWidth = 400;
    static int matDBTHeight = 250;
    static int ewDBTWidth = 400;
    static int ewDBTHeight = 250;
    
    
    JTextField matRejectTxt, ewRejectTxt,MQtytxt,WQtytxt;
    JTextField matRejectDescTxt, ewRejectDescTxt;
    JButton matOkButton, matCancelButton, ewOkButton, ewCancelButton;
    JButton matNewButton, matDelButton, matEditButton, ewNewButton, ewDelButton, ewEditButton;
    JButton printButton;
    JButton closeButton,updateButton;
    
    JColorChooser jcc; //colorchoose
    JLabel previewLabel; //preview bar
    
    
    //color chooser
    SMCColorChooser newCC;
    
    //constructor
    public QCRejectDb(){
        super(BTrek.getRBString("QCDBFrameTitle"));
        
        MatEWFrame = this;
        this.addWindowListener(this);
        
        createContent();
        pack();
        
        int frameWidth = MatEWFrame.getWidth();
        int frameHeight = MatEWFrame.getHeight();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                frameWidth,
                frameHeight);
        
        //setVisible(true);
    }
    
    
    /**********************************************************************
     * main function call of this class that creates the GUI interface for
     * main code database access
     **********************************************************************/
    private void createContent(){
        
        // pre-compile the SQL prestatment
        try{
            psSelMat = BTrek.getMasterDB().getPreStat(selMatDB);
            psInsMat = BTrek.getMasterDB().getPreStat(insMatDB);
            psDelMat = BTrek.getMasterDB().getPreStat(delMatDB);
            psUpdMat = BTrek.getMasterDB().getPreStat(updMatDB);
            psSelEw = BTrek.getMasterDB().getPreStat(selEwDB);
            psInsEw = BTrek.getMasterDB().getPreStat(insEwDB);
            psDelEw = BTrek.getMasterDB().getPreStat(delEwDB);
            psUpdEw = BTrek.getMasterDB().getPreStat(updEwDB);
            psQCRejectMatRecDB = BTrek.getDB().getPreStat(QCRejectMatRecDB);
            psQCRejectEWRecDB = BTrek.getDB().getPreStat(QCRejectEWRecDB);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = MatEWFrame.getContentPane();
        JPanel matEwPane = new JPanel();
        matEwPane.setLayout(new GridLayout(1,3));
        matEwPane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,0,H_GAP));
        
        //created Reject Material and employee work panel
        matPanel();
        ewPanel();
        
        JPanel matBorderPane = new JPanel();
        matBorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,H_GAP));
        matBorderPane.setLayout(new BorderLayout());
        matBorderPane.add(matPanel, BorderLayout.CENTER);
        
        JPanel ewBorderPane = new JPanel();
        ewBorderPane.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        ewBorderPane.setLayout(new BorderLayout());
        ewBorderPane.add(ewPanel, BorderLayout.CENTER);
        
        matEwPane.add(matBorderPane);
        matEwPane.add(ewBorderPane);
        
        //created print button panel
        printButton = createPrintButton();
        
        //created close button panel
        closeButton = createCloseButton();
        updateButton= createUpdateButton();
        updateButton.setEnabled(false);
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(updateButton);
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);
        buttonBuilder.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        JPanel closePane = buttonBuilder.getPanel();
        
        
        closePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        
        JPanel framePane = new JPanel();
        framePane.setLayout(new BorderLayout());
        framePane.add(matEwPane, BorderLayout.CENTER);
        framePane.add(closePane, BorderLayout.SOUTH);
        
        contentPane.add(framePane, BorderLayout.CENTER);
        
        
        //after create all the components, set edit form disable
        enableMatRejectEditForm(false);
        enableEWRejectEditForm(false);
    }
    
    /***************************************************
     * Creating material Panel
     ***************************************************/
    private void matPanel(){
        
        matPanel = new SimpleInternalFrame(BTrek.getRBString("QCDBMat"));
        
        JPanel matPanelContent = new JPanel();
        matPanelContent.setLayout(new BorderLayout());
        
        //create and show database table
        matDBTable = new JTable();
        
        matDBSclPane = new JScrollPane(matDBTable);
        matDBSclPane.setPreferredSize(new Dimension(matDBTWidth,matDBTHeight));
        matDBSclPane.setMinimumSize(new Dimension(matDBTWidth,matDBTHeight));
        matDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        
        Border padding = new CompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,
                Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(10,15,10,15));
        
        matDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        matDBSclPane.getViewport().setBackground(Color.WHITE);
        
        //create labels and buttons
        matRejectTxt = new JTextField(15);
        matRejectTxt.setInputVerifier(SMCUtility.alphaNumVerifier);
        matRejectTxt.setDocument(new JTextFieldLimit(4));
        
        MQtytxt =  new JTextField(5);
        MQtytxt.setEditable(false);
        
        matRejectDescTxt = new JTextField();
        matRejectDescTxt.setDocument(new JTextFieldLimit(100));
        
        matOkButton = new JButton(BTrek.getRBString("OKButton"));
        matCancelButton = new JButton(BTrek.getRBString("CancelButton"));
        matNewButton = new JButton(BTrek.getRBString("NewButton"));
        matEditButton = new JButton(BTrek.getRBString("EditButton"));
        matDelButton = new JButton(BTrek.getRBString("DelButton"));
        
        FormLayout matFL = new FormLayout("105dlu, 5dlu, 15dlu, 60dlu,P,15dlu, 1dlu,P",
                "P,F:P:G,1dlu,P,P,5dlu,P");
        
        PanelBuilder matBuilder = new PanelBuilder(matFL);
        CellConstraints cc = new CellConstraints();
        
        String DBMatLabel = BTrek.getRBString("TCQCDBMat");
        matBuilder.addLabel(DBMatLabel, cc.xywh(1,1,5,1));
        matBuilder.addLabel(BTrek.getRBString("Qty"), cc.xy(5,1));
        matBuilder.add(MQtytxt, cc.xy(5,2));
        matBuilder.addLabel(BTrek.getRBString("TCQCDBMatDesc"), cc.xy(1,4));
        matBuilder.add(matRejectTxt, cc.xy(1,2));
        matBuilder.add(matRejectDescTxt, cc.xywh(1,5,3,1));
        matBuilder.add(ButtonBarFactory.buildLeftAlignedBar(matOkButton,matCancelButton), cc.xywh(1,7,5,1));
        JPanel matEditPaneInner = matBuilder.getPanel();
        matEditPaneInner.setBorder(new CompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,
                Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(10,10,10,10)));
        //buttonPane ---------------------------------------
        
        JPanel newEditDelButtonPane =
                ButtonBarFactory.buildCenteredBar(matNewButton,matEditButton,matDelButton);
        
        newEditDelButtonPane.setBackground(new Color(220,215,200));
        newEditDelButtonPane.setBorder(new CompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,
                Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(10,15,10,15)));
        
        JPanel matEditPane = new JPanel();
        //	colorEditPane.setLayout(new BoxLayout(colorEditPane, BoxLayout.Y_AXIS));
        matEditPane.setLayout(new BorderLayout());
        matEditPane.add(matEditPaneInner, BorderLayout.CENTER);
        matEditPane.add(newEditDelButtonPane, BorderLayout.SOUTH);
        
        matPanelContent.add(matDBSclPane, BorderLayout.CENTER);
        matPanelContent.add(matEditPane, BorderLayout.SOUTH);
        
        matPanel.setContent(matPanelContent);
        
        //display the database
        //and activate the button listeners
        displayMatReject();
        SMCUtility.displaySetting(matDBTable);
        //System.out.println("set matSelection");
        
        matRejectDBTableAction();
        matRejectNewAction();
        matRejectEditAction();
        matRejectDeleteAction();
        matRejectOkAction();
        matRejectCancelAction();
        //matRejectSelectionAction();
    }
    
    /***************************************************
     * Creating Empoyee Work Panel
     ***************************************************/
    private void ewPanel(){
        ewPanel = new SimpleInternalFrame(BTrek.getRBString("QCDBEw"));
        
        JPanel ewPanelContent = new JPanel();
        ewPanelContent.setLayout(new BorderLayout());
        
        //create and show database table
        ewDBTable = new JTable();
        
        ewDBSclPane = new JScrollPane(ewDBTable);
        ewDBSclPane.setPreferredSize(new Dimension(ewDBTWidth,ewDBTHeight));
        ewDBSclPane.setMinimumSize(new Dimension(ewDBTWidth,ewDBTHeight));
        ewDBSclPane.setAlignmentX(LEFT_ALIGNMENT);
        ewDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        ewDBSclPane.getViewport().setBackground(Color.WHITE);
        
        Border padding = new CompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,
                Color.LIGHT_GRAY), BorderFactory.createEmptyBorder(10,15,10,15));
        
        //create labels and buttons
        ewRejectTxt = new JTextField(15);
        ewRejectTxt.setInputVerifier(SMCUtility.alphaNumVerifier);
        ewRejectTxt.setDocument(new JTextFieldLimit(4));
        WQtytxt =  new JTextField(5);
        WQtytxt.setEditable(false);
        ewRejectDescTxt = new JTextField();
        ewRejectDescTxt.setDocument(new JTextFieldLimit(100));
        
        ewOkButton = new JButton(BTrek.getRBString("OKButton"));
        ewCancelButton = new JButton(BTrek.getRBString("CancelButton"));
        ewNewButton = new JButton(BTrek.getRBString("NewButton"));
        ewEditButton = new JButton(BTrek.getRBString("EditButton"));
        ewDelButton = new JButton(BTrek.getRBString("DelButton"));
        
        
        FormLayout ewFL = new FormLayout("105dlu, 5dlu, 15dlu, 60dlu,P,15dlu, 1dlu,P",
                "P,F:P:G,1dlu,P,P,5dlu,P");
//                new FormLayout("105dlu, 5dlu, 15dlu,P,15dlu, 1dlu, P",
//                "P,F:P:G,1dlu,P,P,5dlu,P");
        
        PanelBuilder ewBuilder = new PanelBuilder(ewFL);
        CellConstraints cc = new CellConstraints();
        
        String DBEwLabel = BTrek.getRBString("TCQCDBEw");
        ewBuilder.addLabel(DBEwLabel, cc.xywh(1,1,4,1));
        ewBuilder.addLabel(BTrek.getRBString("Qty"), cc.xy(5,1));
        ewBuilder.add(WQtytxt, cc.xy(5,2));
        ewBuilder.addLabel(BTrek.getRBString("QCDBEwDesc"), cc.xy(1,4));
        ewBuilder.add(ewRejectTxt, cc.xy(1,2));
        ewBuilder.add(ewRejectDescTxt, cc.xywh(1,5,3,1));
        ewBuilder.add(ButtonBarFactory.buildLeftAlignedBar(ewOkButton,ewCancelButton), cc.xywh(1,7,2,1));
        JPanel ewEditPaneInner = ewBuilder.getPanel();
        ewEditPaneInner.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10,10,10,10)));
        
        //buttonPane ---------------------------------------
        
        JPanel newEditDelButtonPane =
                ButtonBarFactory.buildCenteredBar(ewNewButton,ewEditButton,ewDelButton);
        
        newEditDelButtonPane.setBackground(new Color(220,215,200));
        newEditDelButtonPane.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1,0,1,0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10,15,10,15)));
        
        
        JPanel ewEditPane = new JPanel();
        ewEditPane.setLayout(new BorderLayout());
        ewEditPane.add(ewEditPaneInner, BorderLayout.CENTER);
        ewEditPane.add(newEditDelButtonPane, BorderLayout.SOUTH);
        
        ewPanelContent.add(ewDBSclPane, BorderLayout.CENTER);
        ewPanelContent.add(ewEditPane, BorderLayout.SOUTH);
        
        ewPanel.setContent(ewPanelContent);
        
        //display the database
        //and activate the button listeners
        displayEWReject();
        SMCUtility.displaySetting(ewDBTable);
        ewRejectDBTableAction();
        ewRejectNewAction();
        ewRejectEditAction();
        ewRejectDeleteAction();
        ewRejectOkAction();
        ewRejectCancelAction();
    }
    
    
    /*******************************************************************
     *  Internal Functions/Procedures
     *
     *  1) Display Function and Configuration Functions on the
     *     display components
     *  2) ACTION functions for the table selection and buttions
     *  3) Other util functions ie createCloseButtons, enableEditForm
     *******************************************************************/
    
    
    /************************************************
     * execute SQL query to fetch all data from main
     * database and display it in the table
     ************************************************/
    private void displayMatReject(){
        Vector data;
        
        Vector colName = new Vector();
        colName.add(BTrek.getRBString("TCQCDBMat"));
        colName.add(BTrek.getRBString("TCQCDBMatDesc"));
        
        try {
            
            data = BTrek.getMasterDB().preQueryToVector(psSelMat);
            MyTableModel myModel = new MyTableModel(data, colName);
            
            matDBTable.setModel(myModel);
            
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        
        //set the index column background to be grey
        TableColumnModel tcm = matDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        //colRenderer.setBackground(Color.LIGHT_GRAY); //grey color
        colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        
        matDBTable.getTableHeader().setReorderingAllowed(false);
        
        
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {110,230};
        for(int i=0; i < widthSize.length; i++){
            column = matDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
        
        //set the focus on the searchText
        //matDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
    }
    
    
    private void displayEWReject(){
        Vector data;
        Vector colNames = new Vector();
        colNames.add(BTrek.getRBString("TCQCDBEw"));
        colNames.add(BTrek.getRBString("TCQCDBEwDesc"));
        
        try {
            Vector newRow;
            data = BTrek.getMasterDB().preQueryToVector(psSelEw);
            
            
            MyTableModel newTableModel = new MyTableModel(data, colNames);
            ewDBTable.setModel(newTableModel);
            
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        
        //set the index column background to be grey
        TableColumnModel tcm = ewDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        //colRenderer.setBackground(Color.LIGHT_GRAY); //grey color
        colRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        tc.setCellRenderer((TableCellRenderer)colRenderer);
        
        ewDBTable.getTableHeader().setReorderingAllowed(false);
        
        
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {90,250};
        for(int i=0; i < widthSize.length; i++){
            column = ewDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
        
        //set the focus on the searchText
        //ewDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
    }
    
    /***************************************************
     * return data for material & Employee Work (added for print)
     ***************************************************/
    //
    public Vector getTableData(int attribute){
        Vector rtnVec = null;
        
        if (attribute==1){
            String SelMatQuery = "SELECT MATREJECTCODE, DESCRIPTION FROM QCREJECTMAT ORDER BY MATREJECTCODE";
            try{
                rtnVec = BTrek.getMasterDB().queryToVector(SelMatQuery);
            } catch (Exception ex){
                System.out.println(ex);
            }
        }else{
            String SelEwQuery = "SELECT EWREJECTCODE, DESCRIPTION FROM QCREJECTEW ORDER BY EWREJECTCODE";
            try{
                rtnVec = BTrek.getMasterDB().queryToVector(SelEwQuery);
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
        return rtnVec;
    }
    
    //---------------- below are the action functions ---------------------
    
    /**************************************************************************
     * put listener to the search text field to do active search on main Table
     **************************************************************************/
    private void matSearchAction(){
        
    }
    
    private void ewSearchAction(){
        
    }
    
    /***********
     * put listener to the maincode database selection
     ***********/
    private void matRejectDBTableAction(){
        //set table single selectionMode
        matDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        ListSelectionModel matRowSM = matDBTable.getSelectionModel();
        matRowSM.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent le) {
                int selectedRow;
                
                ListSelectionModel lsm = (ListSelectionModel)le.getSource();
                
                if (le.getValueIsAdjusting()) {
                    // System.out.println("values is changing");
                    return;
                }
                
                if (lsm.isSelectionEmpty()) {
                    //JptionPane.showMessageDialog(null,"No rows selected");
                    matRejectTxt.setText("");
                    matRejectDescTxt.setText("");
                } else {
                    //Display the selected row in the edit form
                    selectedRow = matDBTable.getSelectedRow();
                    //System.out.println("SelectedRow = "+ selectedRow);
                    //int matCol = SMCUtility.whichColumn(matDBTable, "mat Description");
                    //int palletCol = SMCUtility.whichColumn(matDBTable, "mat");
                    int matCol = 0;
                    int matDescCol = 1;
                    //System.out.println("matCol: "+matCol+"  palletCol: "+palletCol);
                    
                    
                    //get the text value of mat desc
                    matRejectTxt.setText(matDBTable.getValueAt(selectedRow,matCol).toString());
                    matRejectDescTxt.setText(matDBTable.getValueAt(selectedRow,matDescCol).toString());
                    
                }
            }
        });
        
    }
    
    public void matRejectNewAction(){
        matNewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enableMatRejectEditForm(true);
                matDBTable.clearSelection();
                matRejectTxt.setText("");
                matRejectDescTxt.setText("");
                matDelButton.setEnabled(false);
                matEditButton.setEnabled(false);
                
                //set the selection on the colorTxt
                matRejectTxt.requestFocus();
                
                //turn newAction Flag on
                matNewTrueEditFalseFlag = true;
            }
        });
    }
    
    public void matRejectDeleteAction(){
        matDelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                String matRejectCode = matRejectTxt.getText();
                matRejectCode = matRejectCode.trim();
                String matRejectDesc = matRejectDescTxt.getText();
                matRejectDesc = matRejectDesc.trim();
                
                if (matRejectDesc.equals("")){
                    JOptionPane.showMessageDialog(MatEWFrame,
                            BTrek.getRBString("QCDBMatErrSelDelMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    
    
                    try{
                        QCRejectMatRecDBVec = BTrek.getDB().preQueryToVector(psQCRejectMatRecDB);
                        
                        for(int k=0; k < QCRejectMatRecDBVec.size(); k++){
                            
                            if(matRejectCode.equals(((Vector)QCRejectMatRecDBVec).elementAt(k).toString())){
                                
                                JOptionPane.showMessageDialog(null,BTrek.getRBString("QCDBMatErrCodeInUse"), BTrek.getRBString("Message"), 1);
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
                    } catch (Exception ex2){
                        JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
                    }
                    
                    String confirmTxt = BTrek.getRBString("QCDBMatDelCfmMsg")+"\n"+matRejectCode;
                    String confirmTitle = BTrek.getRBString("DelConfirmTitle");
                    int optionType = JOptionPane.YES_NO_OPTION;
                    int msgType = JOptionPane.WARNING_MESSAGE;
                    
                    int selectedValue = JOptionPane.showConfirmDialog(MatEWFrame,
                            confirmTxt,
                            confirmTitle,
                            optionType,
                            msgType);
                    if(selectedValue == 0){
                        try{
                            psDelMat.setString(1, matRejectCode);
                            BTrek.getMasterDB().preQueryToUpdateDB(psDelMat);
                        } catch (SQLException sqle){
                            try{
                                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                            } catch (Exception ex){
                                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                            }
                        }
                        displayMatReject();
                    }
                }
                matDBTable.clearSelection();
            }
            
        });
        
    }
    
    public void matRejectEditAction(){
        matEditButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                String matRejectDesc = matRejectTxt.getText();
                matRejectDesc = matRejectDesc.trim();
                
                if(matRejectDesc.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("QCDBMatErrSelEditMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    enableMatRejectEditForm(true);
                    matRejectTxt.setEditable(false);
                    matDelButton.setEnabled(false);
                    matNewButton.setEnabled(false);
                    
                    //put the selection on the setPallet Button
                    
                    //turn newAction Flag on
                    matNewTrueEditFalseFlag = false;
                }
            }
        });
    }
    
    public void matRejectOkAction(){
        matOkButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                String matRejectCode = matRejectTxt.getText();
                String matRejectDesc = matRejectDescTxt.getText();
                matRejectCode = matRejectCode.trim();
                matRejectDesc = matRejectDesc.trim();
                
                //check if matDesc are empty or valid (no duplicate main code)
                if(matRejectCode.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("QCDBMatErrNoMat"), BTrek.getRBString("Message"), 1);
                } else if(matRejectDesc.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("QCDBMatErrNoMatDesc"), BTrek.getRBString("Message"), 1);
                }
                
                else {
                    try {
                        //System.out.println("%%%%%%% Query to update!");
                        if(matNewTrueEditFalseFlag){ // if editForm is set to new mode
                            //send SQL query to insert
                            psInsMat.setString(1,matRejectCode);
                            psInsMat.setString(2,matRejectDesc);
                            BTrek.getMasterDB().preQueryToUpdateDB(psInsMat);
                        } else{
                            //send SQL query to update
                            psUpdMat.setString(1,matRejectDesc);
                            psUpdMat.setString(2,matRejectCode);
                            BTrek.getMasterDB().preQueryToUpdateDB(psUpdMat);
                        }
                        
                        //clear all the entry in the edit form
                        matRejectTxt.setText("");
                        matRejectDescTxt.setText("");
                        
                        //turn on the other buttons
                        displayMatReject();
                        
                        enableMatRejectEditForm(false);
                        matDBTable.clearSelection();
                        matDelButton.setEnabled(true);
                        matEditButton.setEnabled(true);
                        matNewButton.setEnabled(true);
                        
                    } catch (SQLException sqle){
                        try{
                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                        } catch (Exception ex){
                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                        }
                    }
                    
                }
                
            }
        });
    }
    
    public void matRejectCancelAction(){
        matCancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enableMatRejectEditForm(false);
                matDBTable.clearSelection();
                matDelButton.setEnabled(true);
                matEditButton.setEnabled(true);
                matNewButton.setEnabled(true);
            }
        });
    }
    
    private void ewRejectDBTableAction(){
        //set table single selectionMode
        ewDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        ListSelectionModel ewRowSM = ewDBTable.getSelectionModel();
        ewRowSM.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent le) {
                int selectedRow;
                
                ListSelectionModel lsm = (ListSelectionModel)le.getSource();
                
                if (le.getValueIsAdjusting()) {
                    // System.out.println("values is changing");
                    return;
                }
                
                if (lsm.isSelectionEmpty()) {
                    //JptionPane.showMessageDialog(null,"No rows selected");
                    ewRejectTxt.setText("");
                    ewRejectDescTxt.setText("");
                } else {
                    //Display the selected row in the edit form
                    selectedRow = ewDBTable.getSelectedRow();
                    //System.out.println("SelectedRow = "+ selectedRow);
                    //int ewCol = SMCUtility.whichColumn(ewDBTable, "Employee Work");
                    int ewCol = 0;
                    int ewDescCol = 1;
                    //System.out.println("ew col: "+ewCol+" value: "+
                    //		   ewDBTable.getValueAt(selectedRow,ewCol).toString());
                    
                    //get the text value of ew desc
                    ewRejectTxt.setText(ewDBTable.getValueAt(selectedRow,ewCol).toString());
                    ewRejectDescTxt.setText(ewDBTable.getValueAt(selectedRow,ewDescCol).toString());
                }
            }
        });
    }
    
    public void ewRejectNewAction(){
        ewNewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enableEWRejectEditForm(true);
                ewDBTable.clearSelection();
                ewRejectTxt.setText("");
                ewRejectDescTxt.setText("");
                ewDelButton.setEnabled(false);
                
                //set the selection on the ewRejectTxt
                ewRejectTxt.requestFocus();
                
                //turn newAction Flag on
                ewNewTrueEditFalseFlag = true;
            }
        });
    }
    
    
    public void ewRejectEditAction(){
        ewEditButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                String ewRejectDesc = ewRejectTxt.getText();
                ewRejectDesc = ewRejectDesc.trim();
                
                if(ewRejectDesc.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("QCDBEwErrSelEditMsg"), BTrek.getRBString("Message"), 1);
                } else {
                    enableEWRejectEditForm(true);
                    ewRejectTxt.setEditable(false);
                    ewDelButton.setEnabled(false);
                    ewNewButton.setEnabled(false);
                    
                    //turn newAction Flag on
                    ewNewTrueEditFalseFlag = false;
                }
            }
        });
    }
    
    
    public void ewRejectDeleteAction(){
        ewDelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                String ewRejectCode = ewRejectTxt.getText();
                String ewRejectDesc = ewRejectDescTxt.getText();
                ewRejectCode = ewRejectCode.trim();
                ewRejectDesc = ewRejectDesc.trim();
                
                if (ewRejectCode.equals("")){
                    JOptionPane.showMessageDialog(MatEWFrame,
                            BTrek.getRBString("QCDBEwErrSelDelMsg"), BTrek.getRBString("Message"), 1);
                } else {
                     try{
                        QCRejectEWRecDBVec = BTrek.getDB().preQueryToVector(psQCRejectEWRecDB);
                        
                        for(int k=0; k < QCRejectEWRecDBVec.size(); k++){
                            
                            if(ewRejectCode.equals(((Vector)QCRejectEWRecDBVec).elementAt(k).toString())){
                                
                                JOptionPane.showMessageDialog(null,BTrek.getRBString("QCDBEwErrCodeInUse"), BTrek.getRBString("Message"), 1);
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
                    } catch (Exception ex2){
                        JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
                    }
                    
                    String confirmTxt = BTrek.getRBString("QCDBEwDelCfmMsg")+"\n"+ ewRejectCode;
                    String confirmTitle = BTrek.getRBString("DelConfirmTitle");
                    int optionType = JOptionPane.YES_NO_OPTION;
                    int msgType = JOptionPane.WARNING_MESSAGE;
                    
                    int selectedValue = JOptionPane.showConfirmDialog(MatEWFrame,
                            confirmTxt,
                            confirmTitle,
                            optionType,
                            msgType);
                    if(selectedValue == 0){
                        try{
                            psDelEw.setString(1, ewRejectCode);
                            BTrek.getMasterDB().preQueryToUpdateDB(psDelEw);
                        } catch (SQLException sqle){
                            try{
                                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                            } catch (Exception ex){
                                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                            }
                        }
                        displayEWReject();
                    }
                }
                ewDBTable.clearSelection();
            }
            
        });
    }
    
    public void ewRejectOkAction(){
        ewOkButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                String ewRejectCode = ewRejectTxt.getText();
                String ewRejectDesc = ewRejectDescTxt.getText();
                ewRejectCode = ewRejectCode.trim();
                ewRejectDesc = ewRejectDesc.trim();
                
                //check if ewDesc are empty or valid (no duplicate main code)
                if(ewRejectCode.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("QCDBEwErrNoEw"), BTrek.getRBString("Message"), 1);
                } else if(ewRejectDesc.equals("")){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("QCDBEwErrNoEwDesc"), BTrek.getRBString("Message"), 1);
                } else {
                    try {
                        
                        if(ewNewTrueEditFalseFlag){ // if editForm is set to new mode
                            //send SQL query to insert
                            psInsEw.setString(1,ewRejectCode);
                            psInsEw.setString(2,ewRejectDesc);
                            BTrek.getMasterDB().preQueryToUpdateDB(psInsEw);
                        } else{
                            //send SQL query to update
                            psUpdEw.setString(1,ewRejectDesc);
                            psUpdEw.setString(2,ewRejectCode);
                            BTrek.getMasterDB().preQueryToUpdateDB(psUpdEw);
                        }
                        
                        //clear all the entry in the edit form
                        ewRejectTxt.setText("");
                        ewRejectDescTxt.setText("");
                        //turn on the other buttons
                        displayEWReject();
                        
                        enableEWRejectEditForm(false);
                        ewDBTable.clearSelection();
                        ewDelButton.setEnabled(true);
                        ewNewButton.setEnabled(true);
                        
                    } catch (SQLException sqle){
                        try{
                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                        } catch (Exception ex){
                            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                        }
                    }
                    
                }
                
            }
        });
    }
    
    public void ewRejectCancelAction(){
        ewCancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enableEWRejectEditForm(false);
                ewDBTable.clearSelection();
                ewDelButton.setEnabled(true);
                ewNewButton.setEnabled(true);
            }
        });
    }
    
    
    
    /*******************************************************
     *  enable/disable edit form of the main database
     *
     *  Note: need all components to form before call
     *        else will cause null pointer exception
     ******************************************************/
    
    public void enableMatRejectEditForm(boolean enable){
        if(enable){
            matRejectTxt.setEditable(true);
            matRejectDescTxt.setEditable(true);
            
            matOkButton.setEnabled(true);
            matCancelButton.setEnabled(true);
        } else{
            matRejectTxt.setEditable(false);
            matRejectDescTxt.setEditable(false);
            
            matOkButton.setEnabled(false);
            matCancelButton.setEnabled(false);
        }
    }
    
    public void enableEWRejectEditForm(boolean enable){
        if(enable){
            ewRejectTxt.setEditable(true);
            ewRejectDescTxt.setEditable(true);
            ewOkButton.setEnabled(true);
            ewCancelButton.setEnabled(true);
        } else{
            ewRejectTxt.setEditable(false);
            ewRejectDescTxt.setEditable(false);
            ewOkButton.setEnabled(false);
            ewCancelButton.setEnabled(false);
        }
    }
    
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    
    public void showFrame(){
        //call the generic show()
        MatEWFrame.show();
        displayEWReject();
        displayMatReject();
        if(MatEWFrame.getState() == Frame.ICONIFIED){
            MatEWFrame.setState(Frame.NORMAL);
        }
        MatEWFrame.toFront();
    }
    
    /************************************************
     * Create Print button
     ************************************************/
    private JButton createPrintButton() {
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PrintSMRT.printRejectMatEW();
            }
        });
        return printButton;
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
    private JButton createUpdateButton() {
        JButton CloseButton = new JButton(BTrek.getRBString("UpdButton"));
        CloseButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    String insertrejectwrec = "INSERT INTO QCREJECTEWREC(PRODLINE,STATIONID,EMPID,"
                            + "BUNDLENO,MONO,DESIGNCODE,COLOR,SIZES,OPCODE,OPDESC,CUTTINGLOT,MATERIALLOT,"
                            + "MATERIALCOLOR, MPARTDESC, MPARTNO,MSUBPARTDESC,MSUBPARTNO,PPB,EWREJECTCODE,"
                            + "DESCRIPTION,CURWKDATE,REJECTEWQTY) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
                    String selrejectwrec = "Select * from QCREJECTEWREC Where prodline=? AND BUNDLENO=? ";
                    String updaterejectwrec ="UPDATE QCREJECTEWREC SET REJECTEWQTY=? Where STATIONID=? AND EMPID=?"
                            + " AND MONO=? AND SIZES=? AND OPCODE=? AND COLOR=? AND MATERIALCOLOR=? AND MPARTDESC=? ";
                    
                    String insertrejectmrec = "INSERT INTO QCREJECTMATREC(PRODLINE,"
                            + "BUNDLENO,MONO,DESIGNCODE,COLOR,SIZES,CUTTINGLOT,MATERIALLOT,"
                            + "MATERIALCOLOR, MPARTDESC, MPARTNO,MSUBPARTDESC,MSUBPARTNO,PPB,MATREJECTCODE,"
                            + "DESCRIPTION,CURWKDATE,REJECTMATQTY) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
                    String selrejectmrec = "Select * from QCREJECTMATREC Where prodline=? AND BUNDLENO=? ";
                    String updaterejectmrec = "UPDATE QCREJECTMATREC SET REJECTMATQTY=? Where MONO=? AND SIZES=? AND DESIGNCODE=? AND COLOR=? "
                            + "AND MATERIALCOLOR=? AND MPARTDESC=? ";
                    
                    PreparedStatement psinsertrejectwrec;
                    PreparedStatement psselrejectwrec;
                    PreparedStatement psupdaterejectwrec;
                    
                    PreparedStatement psinsertrejectmrec;
                    PreparedStatement psselrejectmrec;
                    PreparedStatement psupdaterejectmrec;
                    
                    psinsertrejectwrec=BTrek.getDB().getPreStat(insertrejectwrec);
                    psselrejectwrec=BTrek.getDB().getPreStat(selrejectwrec);
                    psupdaterejectwrec=BTrek.getDB().getPreStat(updaterejectwrec);
                    
                    psinsertrejectmrec=BTrek.getDB().getPreStat(insertrejectmrec);
                    psselrejectmrec=BTrek.getDB().getPreStat(selrejectmrec);
                    psupdaterejectmrec=BTrek.getDB().getPreStat(updaterejectmrec);
                   // SimpleDateFormat formatter = new SimpleDateFormat ("yyyy-MM-dd HH:mm:ss");
                    java.util.Date datenow = new java.util.Date();
                    java.sql.Date newDate = new java.sql.Date(datenow.getTime());
                   // java.util.Date curkdate;
                 if((!ewRejectTxt.getText().equals(""))&&(!WQtytxt.getText().equals(""))) {
                    String matchstationid="",matchempid="",matchmono="",matchcolor="",
                            matchsize="",matchopcode="",matchrejectcode="",matqcstnid="", matemp_id="";
                    int rejectwqty=1;
                    int w_txtqty =Integer.parseInt(WQtytxt.getText());
                    psselrejectwrec.setString(1, BTrek.getProductionLine());
                    psselrejectwrec.setString(2, Gbundleno);
                    ResultSet rs_selrejectwrec=psselrejectwrec.executeQuery();
                    while(rs_selrejectwrec.next()){
                        matchstationid = rs_selrejectwrec.getString("STATIONID");
                        matchempid = rs_selrejectwrec.getString("EMPID");
                        matchmono = rs_selrejectwrec.getString("MONO");
                        matchcolor = rs_selrejectwrec.getString("COLOR");
                        matchsize = rs_selrejectwrec.getString("SIZES");
                        matchopcode = rs_selrejectwrec.getString("OPCODE");
                        rejectwqty = Integer.parseInt(rs_selrejectwrec.getString("REJECTEWQTY"));//EWREJECTCODE
                        matchrejectcode = rs_selrejectwrec.getString("EWREJECTCODE");
                        matqcstnid = rs_selrejectwrec.getString("MATERIALCOLOR");//EWREJECTCODE
                        matemp_id = rs_selrejectwrec.getString("MPARTDESC");
                    }rs_selrejectwrec.close();
                
                   if((Gstnid.equals(matchstationid))&&(matchempid.equals(Gempid))&&(Gmono.equals(matchmono))
                       &&(matchcolor.equals(Gcolor))&&(matchsize.equals(Gsize))&&(Gopcode.equals(matchopcode))
                           &&(matchrejectcode.equals(ewRejectTxt.getText()))&&(matqcstnid.equals("M"))
                           &&(matemp_id.equals(""))){
                       rejectwqty = rejectwqty+w_txtqty;
                       psupdaterejectwrec.setInt(1, rejectwqty);
                       psupdaterejectwrec.setString(2, matchstationid);
                       psupdaterejectwrec.setString(3, matchempid);
                       psupdaterejectwrec.setString(4, matchmono);
                       psupdaterejectwrec.setString(7, matchcolor);
                       psupdaterejectwrec.setString(5, matchsize);
                       psupdaterejectwrec.setString(6, matchopcode);
                       psupdaterejectwrec.setString(8, matqcstnid);
                       psupdaterejectwrec.setString(9, matemp_id);
                       BTrek.getDB().preQueryToUpdateDB(psupdaterejectwrec);
                   }else{
                       psinsertrejectwrec.setString(1, BTrek.getProductionLine());
                       psinsertrejectwrec.setString(2, Gstnid);
                       psinsertrejectwrec.setString(3, Gempid);
                       psinsertrejectwrec.setString(4, Gbundleno);
                       psinsertrejectwrec.setString(5, Gmono);
                       psinsertrejectwrec.setString(6, Gdsncode);
                       psinsertrejectwrec.setString(7, Gcolor);
                       psinsertrejectwrec.setString(8, Gsize);
                       psinsertrejectwrec.setString(9, Gopcode);
                       psinsertrejectwrec.setString(10, Gopdesc);
                       psinsertrejectwrec.setString(11, Gcuttinglot);
                       psinsertrejectwrec.setString(12, Gmateriallot);
                       psinsertrejectwrec.setString(13, "M");
                       psinsertrejectwrec.setString(14, "");
                       psinsertrejectwrec.setString(15, Gmpartno);
                       psinsertrejectwrec.setString(16, Gmsubpartdesc);
                       psinsertrejectwrec.setString(17, Gmsubpartno);
                       psinsertrejectwrec.setString(18, Gppb);
                       psinsertrejectwrec.setString(19, ewRejectTxt.getText());
                       psinsertrejectwrec.setString(20, ewRejectDescTxt.getText());
                       psinsertrejectwrec.setDate(21, newDate);
                       psinsertrejectwrec.setString(22, WQtytxt.getText());
                       BTrek.getDB().preQueryToUpdateDB(psinsertrejectwrec);
                   }
                 }
                 
               //Rejectmaterial 
             if((!MQtytxt.getText().equals(""))&&(!matRejectTxt.getText().equals(""))) {
                String m_matchmono="",m_matchcolor="",m_matchsize="",m_matchdsncode="",
                        m_matchrejectcode="",m_qcstnid="",m_emp_id="";
                int rejectmqty=1;
                int m_txtqty =Integer.parseInt(MQtytxt.getText());
                psselrejectmrec.setString(1, BTrek.getProductionLine());
                psselrejectmrec.setString(2, Gbundleno);
                ResultSet rs_selrejectmrec=psselrejectmrec.executeQuery();
                while(rs_selrejectmrec.next()){
                    m_matchmono = rs_selrejectmrec.getString("MONO");
                    m_matchcolor = rs_selrejectmrec.getString("COLOR");
                    m_matchsize = rs_selrejectmrec.getString("SIZES");
                    m_matchdsncode = rs_selrejectmrec.getString("DESIGNCODE");
                    rejectmqty = Integer.parseInt(rs_selrejectmrec.getString("REJECTMATQTY"));//EWREJECTCODE
                    m_matchrejectcode = rs_selrejectmrec.getString("MATREJECTCODE");
                    m_qcstnid = rs_selrejectmrec.getString("MATERIALCOLOR");//EWREJECTCODE
                    m_emp_id = rs_selrejectmrec.getString("MPARTDESC");
                }rs_selrejectmrec.close();  
               
               
                   if((Gmono.equals(m_matchmono))&&(m_matchcolor.equals(Gcolor))&&(m_matchsize.equals(Gsize))
                           &&(m_matchdsncode.equals(Gdsncode))&&(m_matchrejectcode.equals(matRejectTxt.getText()))
                            &&(m_qcstnid.equals("M"))
                           &&(m_emp_id.equals(""))){
                       rejectmqty = rejectmqty+m_txtqty;
                       psupdaterejectmrec.setInt(1, rejectmqty);
                       psupdaterejectmrec.setString(2, m_matchmono);
                       psupdaterejectmrec.setString(3, m_matchsize);
                       psupdaterejectmrec.setString(5, m_matchcolor);
                       psupdaterejectmrec.setString(4, m_matchdsncode);
                       psupdaterejectmrec.setString(6, m_qcstnid);
                       psupdaterejectmrec.setString(7, m_emp_id);
                       BTrek.getDB().preQueryToUpdateDB(psupdaterejectmrec);
                   }else{
                       psinsertrejectmrec.setString(1, BTrek.getProductionLine());
                       psinsertrejectmrec.setString(2, Gbundleno);
                       psinsertrejectmrec.setString(3, Gmono);
                       psinsertrejectmrec.setString(4, Gdsncode);
                       psinsertrejectmrec.setString(5, Gcolor);
                       psinsertrejectmrec.setString(6, Gsize);
                       psinsertrejectmrec.setString(7, Gcuttinglot);
                       psinsertrejectmrec.setString(8, Gmateriallot);
                       psinsertrejectmrec.setString(9, "M");
                       psinsertrejectmrec.setString(10, "");
                       psinsertrejectmrec.setString(11, Gmpartno);
                       psinsertrejectmrec.setString(12, Gmsubpartdesc);
                       psinsertrejectmrec.setString(13, Gmsubpartno);//matRejectTxt  matRejectDescTxt
                       psinsertrejectmrec.setString(14, Gppb);
                       psinsertrejectmrec.setString(15, matRejectTxt.getText());
                       psinsertrejectmrec.setString(16, matRejectDescTxt.getText());
                       psinsertrejectmrec.setDate(17, newDate);
                       psinsertrejectmrec.setString(18, MQtytxt.getText());
                       BTrek.getDB().preQueryToUpdateDB(psinsertrejectmrec);
                   }
                 }
                WQtytxt.setEditable(false);
                MQtytxt.setEditable(false);
                updateButton.setEnabled(false);
                
                } catch (SQLException ex) {
                    Logger.getLogger(QCRejectDb.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
        return CloseButton;
    }
    
    private void closeFrame(){
        //close COM Port connection to stop reading RFID card
        ewCancelButton.doClick();
        matCancelButton.doClick();
        MatEWFrame.setVisible(false);
        MatEWFrame.dispose();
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
        BTrek.getQCRejectDb().setAlwaysOnTop(false);
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(QCRejectDb.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");
        
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
    public void update_reject(String prodline,String stnid,String empid,String bundleno,String mono,String dsncode,String color,String size,
        String opcode, String opdesc,String cuttinglot,String materiallot,String materialcolor,String mpartdesc,String mpartno,
        String msubpartdesc,String msubpartno,String ppb,java.util.Date datefrominspect){
        Gprodline=prodline;Gstnid =stnid; Gempid=empid;Gbundleno=bundleno;
        Gmono=mono;Gdsncode=dsncode;Gcolor=color; Gsize=size;
        Gopcode= opcode;Gopdesc =opdesc; Gcuttinglot=cuttinglot; Gmateriallot=materiallot;
        Gmaterialcolor=materialcolor;Gmpartdesc=mpartdesc;Gmpartno=mpartno;
        Gmsubpartdesc= msubpartdesc; Gmsubpartno=msubpartno;Gppb=ppb;
        componentDate=datefrominspect;
       // Gin_dsncode=in_dsncode;
        showFrame();
        WQtytxt.setEditable(true);
        MQtytxt.setEditable(true);
        updateButton.setEnabled(true);
        WQtytxt.setText(ppb);
        MQtytxt.setText(ppb);
        
    }
    
}