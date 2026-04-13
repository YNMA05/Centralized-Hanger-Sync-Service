// $Id: ModDesignSeq.java,v 1.4 2006/01/19 00:56:06 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery modified by Singapore Machinery
 * Date: 12 Jun 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.production;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import java.text.NumberFormat;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.*;
import javax.swing.border.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.smartmrt.main.database.MainCode;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class ModDesignSeq extends JFrame implements WindowListener
{
    Point prevPoint = new Point(0,0);
    public static JFrame designSequenceFrame;
    JTable designSeqDBTable;
    MyTableModel designSeqDBTM;
    JTable operationCodeDBTable;
    SimpleInternalFrame operationSimPane, designSeqSimPane, designSimPane;

    JButton closeButton;
    JPanel designSeqPane, operationCodePane, editPane;

    JTextField designTxt, designDescTxt;

    Object[] gettabledata= new Object[5];
    Object[] gettableSeqData= new Object[5];

    JDesktopPane desktop;

    static int H_GAP = 8;
    static int V_GAP = 8;

    static int designSeqDBTWidth = 500;
    static int designSeqDBTHeight = 300;
    static int opCodeDBTWidth = 400;
    static int opCodeDBTHeight = 300;
    public static String frameName="";
    String optableStr1,optableStr2,optableStr3,optableStr4,tableStr5,tableStr6;
    String seqtableStr1,seqtableStr2,seqtableStr3,seqtableStr4,seqtableStr5;
    int newSeqNo;

    JFormattedTextField sqnoTxt; //,rateTxt,timeTxt;
    JTextField rateTxt,timeTxt;
    JButton insertButton, deleteButton,updateButton;
    JButton upButton, downButton;
    JButton refresh_PR_SAM_Button;
    JButton printButton;

    boolean refresh_PR_SAM_Flag;

    Vector vecRow,updateVec,vecTable;
    Vector DesignSeqDirVec;

    boolean bSelectedOpcodeRow;
    boolean bSelectedDesignSeqRow;
    boolean bSeqRowUpdated;
    boolean bSelectedDesigncodeRow;
    
    private String Design_Code = "";

    JScrollPane opCodeDBSclPane;


    static String StQuery = "SELECT COUNT (*) FROM STATIONASSIGN "+
                            "WHERE PRODLINE=? AND DESIGNCODE=? AND OPCODE=? ";

    static String updPcsRateQuery = "UPDATE EWL SET PIECERATE=?, SAM=? "+
                                    "WHERE PRODLINE=? AND CURWKDATE=? AND SHIFT=? AND OPCODE=? ";
    
    static String InsDesignSeq = "INSERT INTO DESIGNSEQ(OPCODE,OPDESC,DESIGNCODE,DESIGNNAME,SEQNO,PIECERATE,SAM) "+
                                 " VALUES (?,?,?,?,?,?,?) ";
   
     static String DelDesignSeq = "DELETE FROM DESIGNSEQ WHERE DESIGNCODE = ? ";
     
     static String SelDesignSeq = "SELECT SEQNO,OPCODE,OPDESC,PIECERATE,SAM FROM DESIGNSEQ WHERE DESIGNCODE = ? ORDER BY SEQNO ASC";
     static String updateseql = "UPDATE DESIGNSEQ SET SEQNO= ?, OPDESC=? ,PIECERATE=? ,SAM=? WHERE DESIGNCODE =? AND OPCODE =? "; 
    
    static PreparedStatement psStQuery;
    static PreparedStatement psUpdPcsRateQuery;
    static PreparedStatement psInsDesignSeq;
    static PreparedStatement psDelDesignSeq;
    static PreparedStatement psSelDesignSeq;
    static PreparedStatement psupdateseql;
    //Global Variables

    //constructor
    public ModDesignSeq(){
        super(BTrek.getRBString("DSDBFrameTitle"));
        this.addWindowListener(this);
        updateVec = new Vector(); // to add two vectors together
        vecTable= new Vector();
        designSequenceFrame = this;

        initPreparedStatement();

        createContent();
        pack();

        int frameWidth = designSequenceFrame.getWidth();
        int frameHeight = designSequenceFrame.getHeight();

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
            psStQuery = BTrek.getDB().getPreStat(StQuery);
            psUpdPcsRateQuery = BTrek.getDB().getPreStat(updPcsRateQuery);            
            psInsDesignSeq = BTrek.getMasterDB().getPreStat(InsDesignSeq);  
            psDelDesignSeq = BTrek.getMasterDB().getPreStat(DelDesignSeq); 
            psSelDesignSeq = BTrek.getMasterDB().getPreStat(SelDesignSeq); 
            psupdateseql = BTrek.getMasterDB().getPreStat(updateseql); 
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent (){
        Container contentPane = designSequenceFrame.getContentPane();

        JPanel framePane = new JPanel();
        framePane.setLayout(new BorderLayout());

        framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        designSeqPanel();
        opCodePanel();
        editFormPanel();

        JPanel rightPane = new JPanel();
        rightPane.setLayout(new BorderLayout(H_GAP, V_GAP));
        rightPane.setBorder(BorderFactory.createEmptyBorder(0,H_GAP,0,0));

        closeButton = new JButton(BTrek.getRBString("CloseButton"));

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);

        rightPane.add(operationSimPane, BorderLayout.CENTER);
        rightPane.add(buttonBuilder.getPanel(), BorderLayout.SOUTH);

        framePane.add(designSeqSimPane, BorderLayout.CENTER);
        framePane.add(rightPane, BorderLayout.EAST);

        contentPane.add(framePane);
        insertButtonAction();
        updateButtonAction();
        deleteButtonAction();
        updownButtonAction();
        closeButtonAction();
        refresh_PR_SAM_ButtonAction();
        printButtonAction();
    }

    private void designSeqPanel(){
        designSeqPane = new JPanel();
        designSeqSimPane= new SimpleInternalFrame(BTrek.getRBString("DSDBDesignSeq"));
        designSeqPane.setLayout(new BorderLayout());
        //----------- create design info ----------------------
        designTxt = new JTextField();
        designTxt.setEditable(false);
        designDescTxt = new JTextField();
        designDescTxt.setEditable(false);
        FormLayout prodInfoForm = new FormLayout("5dlu, R:P, 4dlu, 70dlu, 5dlu, "+       // first set
                                  "R:P, 2dlu, 70dlu, 5dlu", // second set
                                  "3dlu, P, 1dlu, P, 3dlu");
        PanelBuilder prodInfoBuilder = new PanelBuilder(prodInfoForm);
        CellConstraints cc = new CellConstraints();

        prodInfoBuilder.addLabel(BTrek.getRBString("MODesignCode"), cc.xy(2,2));
        prodInfoBuilder.add(designTxt, cc.xy(4,2));

        prodInfoBuilder.addLabel(BTrek.getRBString("MODesignDesc"), cc.xy(2,4));
        prodInfoBuilder.add(designDescTxt, cc.xywh(4,4,5,1));
        //----------- done creating design info ----------------------
        // to set with maincodepanel
        JPanel Inser = new JPanel(new BorderLayout());
        Inser.setBorder(BorderFactory.createMatteBorder(1,
                        0,
                        0,
                        0,
                        Color.LIGHT_GRAY));
        // create inner form so that empty border can be used as padding
        JPanel Inserset = new JPanel();
        Inserset.setLayout(new BorderLayout());
        // squence form components
        NumberFormat format = NumberFormat.getInstance();
        format.setMinimumFractionDigits(3);
        format.setMaximumFractionDigits(3);

        sqnoTxt = new JFormattedTextField();
        rateTxt = new JFormattedTextField(format);
        timeTxt = new JFormattedTextField(format);
        sqnoTxt.setEditable(false);
        rateTxt.setEditable(false);
        timeTxt.setEditable(false);

        insertButton = new JButton(BTrek.getRBString("InsButton"));
        deleteButton = new JButton(BTrek.getRBString("DelButton"));
        updateButton = new JButton(BTrek.getRBString("UpdButton"));
        refresh_PR_SAM_Button = new JButton(BTrek.getRBString("DSDBRefreshPcsRateSAM"));

        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);

        updateButton.setEnabled(false);

        //layout the components
        FormLayout designsqPaneLayout = new FormLayout("5dlu:G, P, 2dlu, 20dlu, 4dlu, "+ // 1st set
                                        "P, 2dlu, 60dlu, 4dlu, "+         // 2nd set
                                        "P, 2dlu, 50dlu",          // 3rd set
                                        "4dlu, P, 4dlu");
        PanelBuilder designsqPane = new PanelBuilder(designsqPaneLayout);
        designsqPane.addLabel(BTrek.getRBString("DSDBSeq"), cc.xy(2,2));
        designsqPane.add(sqnoTxt, cc.xy(4,2));
        designsqPane.addLabel(BTrek.getRBString("DSDBRate"), cc.xy(6,2));
        designsqPane.add(rateTxt, cc.xy(8,2));
        designsqPane.addLabel(BTrek.getRBString("DSDBSAM"), cc.xy(10,2));
        designsqPane.add(timeTxt, cc.xy(12,2));

        JPanel buttonPane = ButtonBarFactory.buildRightAlignedBar(insertButton,
                            deleteButton,
                            updateButton);
        JPanel secButtonPane = ButtonBarFactory.buildCenteredBar(refresh_PR_SAM_Button);

        buttonPane.setBorder(new EmptyBorder(0,0,5,0));
        secButtonPane.setBorder(new EmptyBorder(0,0,5,0));
        upButton = new JButton(new ImageIcon(BTrek.getIconPath()+"16x16/upblue.png"));
        downButton = new JButton(new ImageIcon(BTrek.getIconPath()+"16x16/downblue.png"));

        upButton.setMargin(new Insets(2,2,2,2));
        downButton.setMargin(new Insets(2,2,2,2));
        upButton.setPreferredSize(new Dimension(40,20));
        upButton.setMinimumSize(new Dimension(40,20));
        downButton.setPreferredSize(new Dimension(40,20));
        downButton.setMinimumSize(new Dimension(40,20));

        ButtonStackBuilder upDownButtonBar = new ButtonStackBuilder();
        upDownButtonBar.addFixed(upButton);
        upDownButtonBar.addRelatedGap();
        upDownButtonBar.addFixed(downButton);
        upDownButtonBar.getPanel().setBorder(new EmptyBorder(10,10,10,10));

        //put the text boxes and buttons in edit form
        Inserset.add(designsqPane.getPanel(), BorderLayout.CENTER);
        Inserset.add(buttonPane, BorderLayout.SOUTH);
        Inser.add(Inserset, BorderLayout.CENTER);
        Inser.add(upDownButtonBar.getPanel(), BorderLayout.EAST);
        Inser.add(secButtonPane, BorderLayout.SOUTH);
        //create and show database table
        designSeqDBTable = new JTable();

        JScrollPane designSeqDBSclPane = new JScrollPane(designSeqDBTable);
        designSeqDBSclPane.setPreferredSize(new Dimension(designSeqDBTWidth,designSeqDBTHeight));
        designSeqDBSclPane.setMinimumSize(new Dimension(designSeqDBTWidth,designSeqDBTHeight));
        designSeqDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        designSeqDBSclPane.getViewport().setBackground(Color.WHITE);

        designSeqPane.add(prodInfoBuilder.getPanel(), BorderLayout.NORTH);
        designSeqPane.add(designSeqDBSclPane, BorderLayout.CENTER);
        designSeqPane.add(Inser, BorderLayout.SOUTH);

        designSeqSimPane.add(designSeqPane);

        ListSelectionModel rowSM = designSeqDBTable.getSelectionModel();
        rowSM.addListSelectionListener(new ListSelectionListener() {

                                           public void valueChanged(ListSelectionEvent e) {
                                               //Ignore extra messages.
                                               if (e.getValueIsAdjusting()) return;

                                               ListSelectionModel lsm = (ListSelectionModel)e.getSource();
                                               if (lsm.isSelectionEmpty()) {
                                                   //System.out.println("No rows are selected.");
                                                   bSelectedDesignSeqRow=false;
                                               } else {
                                                   int selectedRow = lsm.getMinSelectionIndex();
                                                   //	System.out.println("Row " + selectedRow
                                                   //                                 + " is now selected.");
                                                   bSelectedDesignSeqRow=true;
                                                   printSeqData(selectedRow,1,designSeqDBTable);
                                               }
                                           }
                                       });
    }

    private void opCodePanel(){
        operationSimPane= new SimpleInternalFrame(BTrek.getRBString("DSDBSelOpCode"));
        operationCodePane = new JPanel();
        operationCodePane.setLayout(new BorderLayout());
        //create and show database table
        operationCodeDBTable = new JTable();
        opCodeDBSclPane = new JScrollPane(operationCodeDBTable);
        opCodeDBSclPane.setPreferredSize(new Dimension(opCodeDBTWidth,opCodeDBTHeight));
        opCodeDBSclPane.setMinimumSize(new Dimension(opCodeDBTWidth,opCodeDBTHeight));
        opCodeDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        opCodeDBSclPane.getViewport().setBackground(Color.WHITE);
        operationCodePane.add(opCodeDBSclPane, BorderLayout.CENTER);
        operationSimPane.setContent(operationCodePane);
        operationCodeDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        operationCodeDBTable.addMouseListener(new MouseAdapter() {
                                                  public void mouseClicked(MouseEvent e) {
                                                      if (e.getClickCount()==2) {
                                                          tempTableBuffer();
                                                      }
                                                  }
                                              });
        ListSelectionModel rowselect = operationCodeDBTable.getSelectionModel();
        rowselect.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rowselect.addListSelectionListener(new ListSelectionListener()
                                           {
                                               public void valueChanged(ListSelectionEvent e) {
                                                   //Ignore extra messages.
                                                   if (e.getValueIsAdjusting()) return;
                                                   ListSelectionModel lsm = (ListSelectionModel)e.getSource();
                                                   if (lsm.isSelectionEmpty()) {
                                                       bSelectedOpcodeRow = false;
                                                   }
                                                   else
                                                   {
                                                       int selectedRow = lsm.getMinSelectionIndex();
                                                       bSelectedOpcodeRow = true;
                                                       printOperationData(selectedRow,0,operationCodeDBTable);
                                                   }
                                               }
                                           });
        displayOpCodeDB();
    }

    private void editFormPanel(){
        editPane = new JPanel();
        editPane.setLayout(new BorderLayout());
    }
    /************************************************
     * execute SQL query to fetch all data from main
     * database and display it in the table
     ************************************************/
    private void displayDesignSeqDB(){
        try{
            vecTable.clear();
            int rowCnt = 1;
            psStQuery.setString(1,BTrek.getProductionLine());
            psStQuery.setString(2,Design_Code);
            psSelDesignSeq.setString(1,Design_Code);
            Vector Sel_DesignSeqVec = BTrek.getMasterDB().preQueryToVector(psSelDesignSeq);

            for(int i=0; i < Sel_DesignSeqVec.size(); i++){ 
                Integer indexValue = new Integer(rowCnt);
                String opCodeValue = new String(((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(1).toString()); 
                String opDescValue = new String(((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(2).toString()); 
                String PieceRate = ((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(3).toString();
                String SAM = ((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(4).toString();
                ((Vector)Sel_DesignSeqVec.elementAt(i)).setElementAt(BTrek.getDecimalConvert().PieceRateDecimal(PieceRate),3);
                ((Vector)Sel_DesignSeqVec.elementAt(i)).setElementAt(BTrek.getDecimalConvert().SAMDecimal(SAM),4);
                Vector newRow = new Vector();
                newRow.add(indexValue);
                newRow.add(opCodeValue);
                newRow.add(opDescValue);
                newRow.add(BTrek.getDecimalConvert().PieceRateDecimal(PieceRate));
                newRow.add(BTrek.getDecimalConvert().SAMDecimal(SAM));
                //find out if the station is assigned for this design.
                psStQuery.setString(3,opCodeValue);
                Vector stCnt = BTrek.getDB().preQueryToVector(psStQuery);
                boolean stAssignedFlag = false;
                if(stCnt != null){
                    if(stCnt.size() != 0){
                        int stNum = Integer.parseInt(stCnt.elementAt(0).toString());
                            if(stNum > 0){
                                    stAssignedFlag = true;
                                }
                    }
                }
                newRow.add(new Boolean(stAssignedFlag));
                vecTable.add(newRow);
                rowCnt++;
            }
            //Vector of column name
            Vector colname = new Vector();
            colname.add(BTrek.getRBString("TCDSDBSeq"));
            colname.add(BTrek.getRBString("TCODBOpCode"));
            colname.add(BTrek.getRBString("TCODBDesc"));
            colname.add(BTrek.getRBString("TCODBPcsRate"));
            colname.add(BTrek.getRBString("TCODBSAM"));
            colname.add(BTrek.getRBString("TCMDSAssign"));
            designSeqDBTM = new MyTableModel(vecTable, colname);
            designSeqDBTable.setModel(designSeqDBTM);
            // --- Singapore Machinery: disable reordering of columns
            designSeqDBTable.getTableHeader().setReorderingAllowed(false);
            calculateFields(designSeqDBTM);
        } catch (Exception ex2){ 
            JOptionPane.showMessageDialog(designSequenceFrame,BTrek.getRBString("ErrReadSeq")+"\n"+ex2, BTrek.getRBString("Message"), 1);
        }
        // no reorder of column header
        designSeqDBTable.getTableHeader().setReorderingAllowed(false);
        //set the index column background to be grey
        TableColumnModel tcm = designSeqDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBackground(Color.LIGHT_GRAY); //grey color
        tc.setCellRenderer((TableCellRenderer)cell);
        //set right aligned
        tc = tcm.getColumn(3);
        cell = new DefaultTableCellRenderer();
        cell.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cell);
        //set right aligned
        tc = tcm.getColumn(4);
        cell = new DefaultTableCellRenderer();
        cell.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cell);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {40,80,120,70,70,30};
        for(int i=0; i < widthSize.length; i++){
            column = designSeqDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    
    private void displayDesignSeqDBPrinting(String dCode){
        try{
            String designCode=dCode;
            vecTable.clear();
            int rowCnt = 1;
            psStQuery.setString(1,BTrek.getProductionLine());
//            psStQuery.setString(2,Design_Code);
//            psSelDesignSeq.setString(1,Design_Code);
            
            psStQuery.setString(2,designCode);
            psSelDesignSeq.setString(1,designCode);
            Vector Sel_DesignSeqVec = BTrek.getMasterDB().preQueryToVector(psSelDesignSeq);

            for(int i=0; i < Sel_DesignSeqVec.size(); i++){ 
                Integer indexValue = new Integer(rowCnt);
                String opCodeValue = new String(((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(1).toString()); 
                String opDescValue = new String(((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(2).toString()); 
                String PieceRate = ((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(3).toString();
                String SAM = ((Vector)Sel_DesignSeqVec.elementAt(i)).elementAt(4).toString();
                ((Vector)Sel_DesignSeqVec.elementAt(i)).setElementAt(BTrek.getDecimalConvert().PieceRateDecimal(PieceRate),3);
                ((Vector)Sel_DesignSeqVec.elementAt(i)).setElementAt(BTrek.getDecimalConvert().SAMDecimal(SAM),4);
                Vector newRow = new Vector();
                newRow.add(indexValue);
                newRow.add(opCodeValue);
                newRow.add(opDescValue);
                newRow.add(BTrek.getDecimalConvert().PieceRateDecimal(PieceRate));
                newRow.add(BTrek.getDecimalConvert().SAMDecimal(SAM));
                //find out if the station is assigned for this design.
                psStQuery.setString(3,opCodeValue);
                Vector stCnt = BTrek.getDB().preQueryToVector(psStQuery);
                boolean stAssignedFlag = false;
                if(stCnt != null){
                    if(stCnt.size() != 0){
                        int stNum = Integer.parseInt(stCnt.elementAt(0).toString());
                            if(stNum > 0){
                                    stAssignedFlag = true;
                                }
                    }
                }
                newRow.add(new Boolean(stAssignedFlag));
                vecTable.add(newRow);
                rowCnt++;
            }
            //Vector of column name
            Vector colname = new Vector();
            colname.add(BTrek.getRBString("TCDSDBSeq"));
            colname.add(BTrek.getRBString("TCODBOpCode"));
            colname.add(BTrek.getRBString("TCODBDesc"));
            colname.add(BTrek.getRBString("TCODBPcsRate"));
            colname.add(BTrek.getRBString("TCODBSAM"));
            colname.add(BTrek.getRBString("TCMDSAssign"));
            designSeqDBTM = new MyTableModel(vecTable, colname);
            designSeqDBTable.setModel(designSeqDBTM);
            // --- Singapore Machinery: disable reordering of columns
            designSeqDBTable.getTableHeader().setReorderingAllowed(false);
            calculateFields(designSeqDBTM);
        } catch (Exception ex2){ 
            JOptionPane.showMessageDialog(designSequenceFrame,BTrek.getRBString("ErrReadSeq")+"\n"+ex2, BTrek.getRBString("Message"), 1);
        }
        // no reorder of column header
        designSeqDBTable.getTableHeader().setReorderingAllowed(false);
        //set the index column background to be grey
        TableColumnModel tcm = designSeqDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBackground(Color.LIGHT_GRAY); //grey color
        tc.setCellRenderer((TableCellRenderer)cell);
        //set right aligned
        tc = tcm.getColumn(3);
        cell = new DefaultTableCellRenderer();
        cell.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cell);
        //set right aligned
        tc = tcm.getColumn(4);
        cell = new DefaultTableCellRenderer();
        cell.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cell);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {40,80,120,70,70,30};
        for(int i=0; i < widthSize.length; i++){
            column = designSeqDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }
    /**************************************************
     * execute SQL query to fetch all data from machine
     * database and display it in the table
     **************************************************/
    private void displayOpCodeDB(){
        String selOpCode = "SELECT OpCode,Description,PieceRate,SAM from OPERATION ORDER BY OpCode";
        try{
            Vector resultVec = BTrek.getMasterDB().queryToVector(selOpCode);
            //Vector of column name
            Vector colname = new Vector();
            colname.add(BTrek.getRBString("TCODBOpCode"));
            colname.add(BTrek.getRBString("TCODBDesc"));
            colname.add(BTrek.getRBString("TCODBPcsRate"));
            colname.add(BTrek.getRBString("TCODBSAM"));
            for(int i=0;i<resultVec.size();i++)
            {
                String PieceRate = ((Vector)resultVec.elementAt(i)).elementAt(2).toString();
                String SAM = ((Vector)resultVec.elementAt(i)).elementAt(3).toString();
                ((Vector)resultVec.elementAt(i)).setElementAt(BTrek.getDecimalConvert().PieceRateDecimal(PieceRate),2);
                ((Vector)resultVec.elementAt(i)).setElementAt(BTrek.getDecimalConvert().SAMDecimal(SAM),3);
            }
            //to get MyTableModel that can be display in JTable
            MyTableModel newTable = new MyTableModel(resultVec, colname);
            TableSorter sorter = new TableSorter(newTable);
            operationCodeDBTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(operationCodeDBTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        //force the tablesize to be big to able to scroll in scrollpane
        TableColumnModel tcm = operationCodeDBTable.getColumnModel();
        TableColumn tc = tcm.getColumn(2);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cell);
        tc = tcm.getColumn(3);
        DefaultTableCellRenderer cell1 = new DefaultTableCellRenderer();
        cell1.setHorizontalAlignment(SwingConstants.RIGHT);
        tc.setCellRenderer((TableCellRenderer)cell);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {60,120,60,60};
        for(int i=0; i < widthSize.length; i++){
            column = operationCodeDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }

    public void updownButtonAction(){
        upButton.addActionListener(new ActionListener() {
                                       public void actionPerformed(ActionEvent e){
                                           MyTableModel MTM = (MyTableModel)designSeqDBTable.getModel();
                                           int selRow = designSeqDBTable.getSelectedRow();
                                           if(selRow > 0){
                                               MTM.moveRowUp(selRow);
                                               designSeqDBTable.setRowSelectionInterval((selRow-1), (selRow-1));
                                               MTM.resetIndex(0); //reset seqNo index
                                               bSeqRowUpdated=true;
                                               updateButton.setEnabled(true);
                                           }
                                       }
                                   });

        downButton.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e){
                                             MyTableModel MTM = (MyTableModel)designSeqDBTable.getModel();
                                             int selRow = designSeqDBTable.getSelectedRow();
                                             if((selRow > -1) && (selRow < (designSeqDBTable.getRowCount()-1))){
                                                 MTM.moveRowDown(selRow);
                                                 designSeqDBTable.setRowSelectionInterval((selRow+1), (selRow+1));
                                                 MTM.resetIndex(0); //reset seqNo index
                                                 bSeqRowUpdated=true;
                                                 updateButton.setEnabled(true);
                                             }
                                         }
                                     });
    }

    // Add InsertButton action
    public void insertButtonAction(){
        insertButton.addActionListener(new ActionListener() {
                                           public void actionPerformed(ActionEvent e) {
                                               tempTableBuffer();
                                           }
                                       });
    }
    // Add updateButton action
    public void updateButtonAction(){
        updateButton.addActionListener(new ActionListener(){
                                           public void actionPerformed(ActionEvent e) {
                                               if(bSeqRowUpdated){
                                                   updateAllDB();
                                                   updateButton.setEnabled(false);
                                                   if(BTrek.getProdAssign().isShowing()){
                                                       BTrek.getProdAssign().refreshNUpdate();
                                                   }
                                                   designSequenceFrame.setVisible(false);
                                               }
                                               else{
                                                   JOptionPane.showMessageDialog(null,BTrek.getRBString("MDSNoChange"), BTrek.getRBString("Message"), 1);
                                               }
                                           }
                                       });
    }

    // Action for delete Button
    public void deleteButtonAction(){
        deleteButton.addActionListener(new ActionListener()
                                       {
                                           public void actionPerformed(ActionEvent e) {
                                               //close MainCode JFrame
                                               if(bSelectedDesignSeqRow){
                                                   bSeqRowUpdated=true;
                                                   int[] selectedRows = designSeqDBTable.getSelectedRows();
                                                   //System.out.println("VecTable-size :"+vecTable.size());
                                                   // ---- Singapore Machinery: Start: use code in Table to provoke remove row ----- //
                                                   MyTableModel curModel = (MyTableModel)designSeqDBTable.getModel();
                                                   int deleteCnt = 0;
                                                   for(int i=0; i < selectedRows.length; i++){
                                                       int actualDelIndex =  selectedRows[i] - deleteCnt;
                                                       if(!(((Boolean)designSeqDBTable.getValueAt(actualDelIndex, 5)).booleanValue())){
                                                           //System.out.println("Deleted Index:"+selectedRows[i]+" Actual:"+ actualDelIndex);
                                                           curModel.removeRow(actualDelIndex);
                                                           deleteCnt++;
                                                       }
                                                   }
                                                   curModel.resetIndex(0);
                                                   // ---- Singapore Machinery: End: use code in Table to provoke remove row ----- //
                                                   calculateFields(designSeqDBTable.getModel());
                                                   updateButton.setEnabled(true);
                                               }
                                               else{
                                                   JOptionPane.showMessageDialog(null,BTrek.getRBString("DSDBErrSelMsg"), BTrek.getRBString("Message"), 1);
                                               }
                                           }
                                       });
       BTrek.gettcpclient().sendData("stationassign!");
    }

    public void refresh_PR_SAM_ButtonAction(){
        refresh_PR_SAM_Button.addActionListener(new ActionListener(){
                                                    public void actionPerformed(ActionEvent e) {
                                                        refresh_PR_SAM_Flag = true;
                                                        //refresh the pcsRate/SAM from current opcode database
                                                        for(int i=0; i < designSeqDBTable.getRowCount(); i++){
                                                            String curOpcode = designSeqDBTable.getValueAt(i,1).toString();
                                                            int RowCnt = operationCodeDBTable.getRowCount();
                                                            int indexCnt = 0;
                                                            boolean NotFound = true;
                                                            while(NotFound){
                                                                String opcode = operationCodeDBTable.getValueAt(indexCnt,0).toString();
                                                                if(curOpcode.equals(opcode)){
                                                                    //found matching -> replace PcsRate and SAM
                                                                    designSeqDBTable.setValueAt(operationCodeDBTable.getValueAt(indexCnt,2),
                                                                                                i,3);
                                                                    designSeqDBTable.setValueAt(operationCodeDBTable.getValueAt(indexCnt,3),
                                                                                                i,4);
                                                                    NotFound = false;
                                                                }
                                                                indexCnt++;
                                                                if(indexCnt == RowCnt){
                                                                    NotFound = false;
                                                                }
                                                            }
                                                        }
                                                        bSeqRowUpdated=true;
                                                        refresh_PR_SAM_Button.setEnabled(false);
                                                        updateButton.setEnabled(true);
                                                    }
                                                });
    }

    // Add updateButton action
    public void printButtonAction(){
        printButton.addActionListener(new ActionListener(){
                                          public void actionPerformed(ActionEvent e) {
                                             // PrintSMRT.printDesignSeqPage();
                                              
                                              String designCode=designTxt.getText();
                                              String designDesc=designDescTxt.getText();
                                              
                                              PrintSMRT.printDesignSeqPage(designCode,designDesc);
                                          }
                                      });
    }

    // Action for Close Button
    public void closeButtonAction () {
        closeButton.addActionListener(new ActionListener() {
                                          public void actionPerformed(ActionEvent e) {
                                              //close MainCode JFrame
                                              try{
                                                  designSequenceFrame.setVisible(false);
                                              } catch (Exception ex){
                                                  System.err.println(ex);
                                              }
                                          }
                                      });
    }

    // get the value at the selected row from the OpertaionCodeTable
    private void printOperationData(int numRows,int numCols,JTable table){
        javax.swing.table.TableModel model = table.getModel();
        int j=numCols;
        int k=numRows;
        try {

            for (int i=0; i < 4; i++){
                gettabledata[i]=(model.getValueAt(k, j));
                j++;
            }
            optableStr1=new String(gettabledata[0].toString());
            optableStr2=new String(gettabledata[1].toString());
            optableStr3=new String(gettabledata[2].toString());
            optableStr4=new String(gettabledata[3].toString());
        }
        catch (Exception ex){
            System.err.println(ex);
        }
    }

    // get the value at the selected row from the OpertaionCodeTable
    private void printSeqData(int numRows,int numCols,JTable table){
        javax.swing.table.TableModel model = table.getModel();
        int j=numCols;
        int k=numRows;
        {
            try{
                for (int i=0; i < 4; i++)
                {
                    gettableSeqData[i]=(model.getValueAt(k, j));
                    j++;
                }
                seqtableStr1=new String(gettableSeqData[0].toString());
                seqtableStr2=new String(gettableSeqData[1].toString());
                seqtableStr3=new String(gettableSeqData[2].toString());
            }
            catch (Exception ex){
                System.err.println(ex);
            }
        }
    }

    public void updateAllDB()
    {
        String Query = null;
        String OPCODE_Value,OPDESC_Value,PCSRATE_Value,SAM_Value;
        int vectorSize=vecTable.size();
        try{
            if(vectorSize == 0){
                psDelDesignSeq.setString(1,designTxt.getText());
                BTrek.getMasterDB().preQueryToUpdateDB(psDelDesignSeq);
            }
            else{
                boolean validFlag = true;
                int workShiftValue = BTrek.getWorkShift().getCurWkShift();
                psUpdPcsRateQuery.setString(3, BTrek.getProductionLine());
                psUpdPcsRateQuery.setDate(4, BTrek.getWorkShift().getCurWkDate());
                if(workShiftValue > 0){
                    psUpdPcsRateQuery.setInt(5, workShiftValue);
                }
                else{
                    validFlag = false;
                }
                // delete designseq before update                 
                psDelDesignSeq.setString(1,designTxt.getText());
                BTrek.getMasterDB().preQueryToUpdateDB(psDelDesignSeq);
                //insert designseq
                for(int i=0; i<vectorSize; i++){
                   ((Vector)vecTable.elementAt(i)).setElementAt(new Integer(i+1), 0);

                    OPCODE_Value= new String(((Vector)vecTable.elementAt(i)).elementAt(1).toString());
                    OPDESC_Value= new String(((Vector)vecTable.elementAt(i)).elementAt(2).toString());
                    PCSRATE_Value= new String(((Vector)vecTable.elementAt(i)).elementAt(3).toString());
                    SAM_Value= new String(((Vector)vecTable.elementAt(i)).elementAt(4).toString());                     
        
                    psInsDesignSeq.setString(1,OPCODE_Value);
                    psInsDesignSeq.setString(2,OPDESC_Value);
                    psInsDesignSeq.setString(3,designTxt.getText());
                    psInsDesignSeq.setString(4,designDescTxt.getText());
                    psInsDesignSeq.setInt(5,i);
                    psInsDesignSeq.setDouble(6,Double.parseDouble(PCSRATE_Value));
                    psInsDesignSeq.setDouble(7,Double.parseDouble(SAM_Value));
                    BTrek.getMasterDB().preQueryToUpdateDB(psInsDesignSeq);
                    //update EWL database
                    if(validFlag){
                        psUpdPcsRateQuery.setFloat(1, Float.parseFloat(PCSRATE_Value));
                        psUpdPcsRateQuery.setFloat(2, Float.parseFloat(SAM_Value));
                        psUpdPcsRateQuery.setString(6, OPCODE_Value);
                        BTrek.getDB().preQueryToUpdateDB(psUpdPcsRateQuery);
                    }
                }
            }
            displayDesignSeqDB();
        }
        catch (Exception ex){
            System.err.println(ex);
        }
    }

    private void calculateFields(TableModel ml)
    {
        if (ml == null){
            return;
        }

        double totalrate = 0.0;
        double totaltime = 0.0;

        int rowcount= designSeqDBTable.getRowCount();

        sqnoTxt.setValue(new Integer(rowcount));

        if(rowcount==0){
            rateTxt.setText("0");
            timeTxt.setText("0");
            return;
        }

        for (int j=0;j<rowcount ;j++){
            totalrate += Double.parseDouble(ml.getValueAt(j,3).toString());
        }
        rateTxt.setText(BTrek.getDecimalConvert().PieceRateDecimal( (float)totalrate));

        for (int k=0;k<rowcount ;k++){
            totaltime += Double.parseDouble(ml.getValueAt(k,4).toString());
        }
        timeTxt.setText(BTrek.getDecimalConvert().SAMDecimal((float)totaltime));
    }
    // create vector table to hold the information of the the table sequence before update

    private void tempTableBuffer()
    {
        String Query = null;
        
        int rows = designSeqDBTable.getRowCount();
        int cols = designSeqDBTable.getColumnCount();

        int selectedRow = designSeqDBTable.getSelectedRow();
        int selectedCol = designSeqDBTable.getSelectedColumn();
       
        vecRow = new Vector();

        newSeqNo=(rows+1);
        // --------------  modified by Singapore Machinery : Start --------------------//
        vecRow.addElement(new Integer(newSeqNo));
        vecRow.addElement(optableStr1);
        vecRow.addElement(optableStr2);
        vecRow.addElement(new Double(optableStr3));
        vecRow.addElement(new Double(optableStr4));
        vecRow.addElement(new Boolean(false));
        
        int seq = newSeqNo;

        //check if the value already existed in the table
        for(int i = 0; i < rows; i++){
            if(optableStr1.equals(designSeqDBTable.getValueAt(i, 1).toString())){
                JOptionPane.showMessageDialog(null, BTrek.getRBString("DSDBErrEntryExist")+"\n"+optableStr1, BTrek.getRBString("Message"), 1);
                return;
            }
        }
        MyTableModel curModel = (MyTableModel)designSeqDBTable.getModel();

        if(bSelectedDesignSeqRow){
           curModel.addRow(selectedRow, vecRow);
           System.out.println("TXXXT "+Design_Code + ", "+newSeqNo);
        }
        else{
            curModel.addRow(vecRow);
             System.out.println("TXXXXXXXXXXXXXXXXXXXXT "+Design_Code +", "+newSeqNo);
        }
        int seqNoIndex = 0;
        curModel.resetIndex(seqNoIndex);
        // --------------  modified by Singapore Machinery : End --------------------//
        designSeqDBTable.clearSelection();
        operationCodeDBTable.clearSelection();
        bSeqRowUpdated=true;

        calculateFields(curModel); //recalculate the total values
        updateButton.setEnabled(true);
    }

    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/

    public void showFrame(String design, String desc){
        //call the generic show()
        designTxt.setText(design);
       
        designDescTxt.setText(desc);

        Design_Code = designTxt.getText();
        displayDesignSeqDB();
        displayOpCodeDB();
        updateButton.setEnabled(false);//no change done yet

        designSequenceFrame.show();
        if(designSequenceFrame.getState() == Frame.ICONIFIED){
            designSequenceFrame.setState(Frame.NORMAL);
        }
        designSequenceFrame.toFront();
        refresh_PR_SAM_Flag = false;
        refresh_PR_SAM_Button.setEnabled(true);
    }

    //added for print
//    public Vector getTableData(){
//        return designSeqDBTM.getAllData();
//    }
    public Vector getTableData(String dCode){
        displayDesignSeqDBPrinting(dCode);
        return designSeqDBTM.getAllData();
    }
    public String getDesignCode(){
        return designTxt.getText();
    }
    public String getDesignDesc(){
        return designDescTxt.getText();
    }
    public String getTotalSeq(){
        return sqnoTxt.getText();
    }
    public String getTotalRate(){
        return rateTxt.getText();
    }
    public String getTotalTime(){
        return timeTxt.getText();
    }

    public String findDesiqnSeq(String designCode, String opCode){
        designTxt.setText(designCode);
        displayDesignSeqDB(); //refresh design table

        for(int i=0; i < designSeqDBTable.getRowCount(); i++){
            String curOpCode = designSeqDBTable.getValueAt(i, 1).toString();
            if(curOpCode.equals(opCode)){
                return String.valueOf(i+1);
            }
        }
        return "";
    }

    @Override
    public void windowOpened(WindowEvent e) {
       // throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void windowClosing(WindowEvent e) {
       // throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void windowClosed(WindowEvent e) {
        //throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void windowIconified(WindowEvent e) {
      //  throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void windowDeiconified(WindowEvent e) {
        //throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void windowActivated(WindowEvent e) {
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(MainCode.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void windowDeactivated(WindowEvent e) {
       // throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}

