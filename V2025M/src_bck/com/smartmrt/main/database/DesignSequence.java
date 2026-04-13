// $Id: DesignSequence.java,v 1.1.1.1 2006/01/13 02:31:41 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery modified by Singapore Machinery
 * Date: 12 Jun 2003
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.main.database;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import java.io.*;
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
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class DesignSequence extends JFrame
{
    Point prevPoint = new Point(0,0);
    JFrame designSequenceFrame;
    JTable designSeqDBTable;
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

    static int designSeqDBTWidth = 200;
    static int designSeqDBTHeight = 300;
    static int opCodeDBTWidth = 200;
    static int opCodeDBTHeight = 300;

    String optableStr1,optableStr2,optableStr3,optableStr4,tableStr5,tableStr6;
    String seqtableStr1,seqtableStr2,seqtableStr3,seqtableStr4,seqtableStr5;

    int newSeqNo;

    JFormattedTextField sqnoTxt;	//,rateTxt; //,timeTxt;
    JTextField timeTxt, rateTxt;
    JButton insertButton, deleteButton,updateButton;
    JButton refresh_PR_SAM_Button;

    Vector vecRow,updateVec,vecTable;

    boolean bSelectedOpcodeRow;
    boolean bSelectedDesignSeqRow;
    boolean bSeqRowUpdated;
    boolean bSelectedDesigncodeRow;

    JScrollPane opCodeDBSclPane;

    boolean refresh_PR_SAM_Flag;
    //Global Variables
    //constructor
    public DesignSequence(){
	super(BTrek.getRBString("DSDBFrameTitle"));
		updateVec = new Vector(); // to add two vectors together
		vecTable= new Vector();
		
                designSequenceFrame = this;
	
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
	
		setVisible(true);
    }

    private void createContent (){
	Container contentPane = designSequenceFrame.getContentPane();

	JPanel framePane = new JPanel();
	framePane.setLayout(new GridLayout());

	framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
	designSeqPanel();
	opCodePanel();
	editFormPanel();

	JPanel rightPane = new JPanel();
	rightPane.setLayout(new BorderLayout(H_GAP, V_GAP));
	rightPane.setBorder(BorderFactory.createEmptyBorder(0,H_GAP,0,0));

	closeButton = new JButton(BTrek.getRBString("CloseButton"));
	rightPane.add(operationSimPane, BorderLayout.CENTER);
	rightPane.add(ButtonBarFactory.buildRightAlignedBar(closeButton), BorderLayout.SOUTH);

	framePane.add(designSeqSimPane);
	framePane.add(rightPane);

	contentPane.add(framePane);
	insertButtonAction();
	updateButtonAction();
	deleteButtonAction();
	closeButtonAction();
	refresh_PR_SAM_ButtonAction();
    }

    private void designSeqPanel(){
	designSeqPane = new JPanel();
	designSeqSimPane= new SimpleInternalFrame(BTrek.getRBString("DSDBDesignSeq"));
	designSeqPane.setLayout(new BorderLayout());
	//----------- create design info ----------------------
	designTxt = new JTextField(10);
	designDescTxt = new JTextField(20);

	designTxt.setEditable(false);
	designDescTxt.setEditable(false);

	FormLayout designInfo = new FormLayout("P, 2dlu, 60dlu, 5dlu, P, 2dlu, 90dlu",
					       "P");
	PanelBuilder designInfoBuilder = new PanelBuilder(designInfo);
	CellConstraints cc = new CellConstraints();
	designInfoBuilder.addLabel(BTrek.getRBString("DDBDesignCode"), cc.xy(1,1));
	designInfoBuilder.add(designTxt, cc.xy(3,1));
	designInfoBuilder.addLabel(BTrek.getRBString("DDBDesc"), cc.xy(5,1));
	designInfoBuilder.add(designDescTxt, cc.xy(7,1));
	designInfoBuilder.getPanel().setBorder(new EmptyBorder(5,10,5,10));
	//----------- done creating design info ----------------------
	// to set with maincodepanel
	JPanel Inser = new JPanel();
	Inser.setLayout(new BorderLayout());
	Inser.setBorder(BorderFactory.createMatteBorder(1,
							0,
							0,
							0,
							Color.LIGHT_GRAY));

	// create inner form so that empty border can be used as padding
	JPanel Inserset = new JPanel();
	Inserset.setLayout(new BorderLayout());
	// squence form components
	JLabel sqno = new JLabel(" "+BTrek.getRBString("DSDBSeq")+": ", JLabel.LEFT);
	JLabel rate = new JLabel(" "+BTrek.getRBString("DSDBRate")+":  ", JLabel.LEFT);
	JLabel time = new JLabel(" "+BTrek.getRBString("DSDBSAM")+":  ", JLabel.LEFT);

	NumberFormat format = NumberFormat.getInstance();
	format.setMinimumFractionDigits(3);
	format.setMaximumFractionDigits(3);

	sqnoTxt = new JFormattedTextField();
	rateTxt = new JTextField();
	timeTxt = new JTextField();
	sqnoTxt.setEditable(false);

	insertButton = new JButton(BTrek.getRBString("InsButton"));
	deleteButton = new JButton(BTrek.getRBString("DelButton"));
	updateButton = new JButton(BTrek.getRBString("UpdButton"));
	refresh_PR_SAM_Button = new JButton(BTrek.getRBString("DSDBRefreshPcsRateSAM"));
	updateButton.setEnabled(false);
	//layout the components
	FormLayout designSqFL = new FormLayout("5dlu:G, P,2dlu,20dlu,4dlu,"+
							"P,2dlu,60dlu,4dlu,"+
							"P,2dlu,60dlu,5dlu:G",
							"P");

	PanelBuilder designSqBuilder = new PanelBuilder(designSqFL);

	designSqBuilder.addLabel(BTrek.getRBString("DSDBSeq"), cc.xy(2,1));
	designSqBuilder.add(sqnoTxt, cc.xy(4,1));
	designSqBuilder.addLabel(BTrek.getRBString("DSDBRate"), cc.xy(6,1));
	designSqBuilder.add(rateTxt, cc.xy(8,1));
	designSqBuilder.addLabel(BTrek.getRBString("DSDBSAM"), cc.xy(10,1));
	designSqBuilder.add(timeTxt, cc.xy(12,1));
	designSqBuilder.getPanel().setBorder(new EmptyBorder(5,10,5,10));

	JPanel designsqPane = designSqBuilder.getPanel();
	JPanel buttonPane = ButtonBarFactory.buildCenteredBar(insertButton, deleteButton, updateButton);
	JPanel secButtonPane = ButtonBarFactory.buildCenteredBar(refresh_PR_SAM_Button);
	
	buttonPane.setBorder(new EmptyBorder(0,0,5,0));
	secButtonPane.setBorder(new EmptyBorder(0,0,5,0));

	//put the text boxes and buttons in edit form
	Inserset.add(designsqPane, BorderLayout.CENTER);
	Inserset.add(buttonPane, BorderLayout.SOUTH);
	Inser.add(Inserset, BorderLayout.CENTER);
	Inser.add(secButtonPane, BorderLayout.SOUTH);

	//create and show database table
	designSeqDBTable = new JTable();

	JScrollPane designSeqDBSclPane = new JScrollPane(designSeqDBTable);
	designSeqDBSclPane.setPreferredSize(new Dimension(designSeqDBTWidth,designSeqDBTHeight));
	designSeqDBSclPane.setMinimumSize(new Dimension(designSeqDBTWidth,designSeqDBTHeight));
	designSeqDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
	designSeqDBSclPane.getViewport().setBackground(Color.WHITE);

	designSeqPane.add(designInfoBuilder.getPanel(), BorderLayout.NORTH);
	designSeqPane.add(designSeqDBSclPane, BorderLayout.CENTER);
	designSeqPane.add(Inser, BorderLayout.SOUTH);

	designSeqSimPane.add(designSeqPane);

	displayDesignSeqDB();

	ListSelectionModel rowSM = designSeqDBTable.getSelectionModel();

	rowSM.addListSelectionListener(new ListSelectionListener() {

		public void valueChanged(ListSelectionEvent e) {
		    //Ignore extra messages.
		    if (e.getValueIsAdjusting()) return;

		    ListSelectionModel lsm = (ListSelectionModel)e.getSource();
		    if (lsm.isSelectionEmpty()) {
			bSelectedDesignSeqRow=false;
		    } else {
			int selectedRow = lsm.getMinSelectionIndex();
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
	    String designSeqFName = "designSeq/"+designTxt.getText()+".dsq";
	    //read the global setting file to initialise the database IP address
	    File designSeqFile = new File(designSeqFName);
	    String newLine = null;

	    vecTable.clear();

	    if(designSeqFile.exists()){
			FileReader fr     = new FileReader(designSeqFile);
			BufferedReader br = new BufferedReader(fr);
			int rowCnt = 1;
		
			while ((newLine = br.readLine()) != null) {
			    if(newLine.trim().equals("")){
				//System.out.println("\tEmpty line");
			    }
			    else{
				//read each line and store in the vector to be display in JTable
				StringTokenizer token = new StringTokenizer(newLine, "|");
				Integer indexValue = new Integer(rowCnt);
				String opCodeValue = token.nextToken().trim();
				String opDescValue = token.nextToken().trim();
				String pcsRateValue = BTrek.getDecimalConvert().PieceRateDecimal( token.nextToken().trim());
				String SAMValue = BTrek.getDecimalConvert().SAMDecimal( token.nextToken().trim());
				Vector newRow = new Vector();
				newRow.add(indexValue);
				newRow.add(opCodeValue);
				newRow.add(opDescValue);
				newRow.add(pcsRateValue);
				newRow.add(SAMValue);
				vecTable.add(newRow);
				rowCnt++;
			    }
			}
			br.close();
			fr.close();
	    }
	    //Vector of column name
	    Vector colname = new Vector();
	    colname.add(BTrek.getRBString("DSDBSeq"));
	    colname.add(BTrek.getRBString("ODBOpCode"));
	    colname.add(BTrek.getRBString("ODBDesc"));
	    colname.add(BTrek.getRBString("ODBPcsRate"));
	    colname.add(BTrek.getRBString("ODBSAM"));
		for(int i=0;i<vecTable.size();i++)
		{
			Vector datarow = (Vector)vecTable.elementAt(i);
			String PcsRate = datarow.elementAt(3).toString();
			String SAMRate = datarow.elementAt(4).toString();
			PcsRate = BTrek.getDecimalConvert().PieceRateDecimal(PcsRate);
			SAMRate = BTrek.getDecimalConvert().SAMDecimal(SAMRate);
			datarow.setElementAt(PcsRate,3);
			datarow.setElementAt(SAMRate,4);
		}
	    MyTableModel newTable = new MyTableModel(vecTable, colname);
	    designSeqDBTable.setModel(newTable);
	    // --- Singapore Machinery: disable reordering of columns
	    designSeqDBTable.getTableHeader().setReorderingAllowed(false);
	    calculateFields(newTable);
	} catch (Exception ex){
	    JOptionPane.showMessageDialog(designSequenceFrame,BTrek.getRBString("DSDBErrReadSeqMsg")+"\n"+ex, BTrek.getRBString("Message"), 1);
	}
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
       	int [] widthSize = {20,80,120,70,70};
	for(int i=0; i < 5; i++){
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
            Vector resultVec = BTrek.getMasterDB().queryToVector(selOpCode); //done
		   //Vector of column name
	    Vector colname = new Vector();
	    colname.add(BTrek.getRBString("ODBOpCode"));
	    colname.add(BTrek.getRBString("ODBDesc"));
	    colname.add(BTrek.getRBString("ODBPcsRate"));
	    colname.add(BTrek.getRBString("ODBSAM"));
		
            for(int k=0;k<resultVec.size();k++)
            {
                    String zeroStart = "0";
                    String PieceRate = ((Vector)resultVec.elementAt(k)).elementAt(2).toString();
                    String SAM = ((Vector)resultVec.elementAt(k)).elementAt(3).toString();

                    ((Vector)resultVec.elementAt(k)).setElementAt(BTrek.getDecimalConvert().PieceRateDecimal(PieceRate),2);
                    ((Vector)resultVec.elementAt(k)).setElementAt(BTrek.getDecimalConvert().SAMDecimal(SAM),3);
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
// 	//set the index column background to be grey
 	TableColumnModel tcm = operationCodeDBTable.getColumnModel();
 	TableColumn tc = tcm.getColumn(2);
 	DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
 	cell.setHorizontalAlignment(SwingConstants.RIGHT);
	tc.setCellRenderer((TableCellRenderer)cell);
	tc = tcm.getColumn(3);
 	DefaultTableCellRenderer cell1 = new DefaultTableCellRenderer();
 	cell1.setHorizontalAlignment(SwingConstants.RIGHT);
	tc.setCellRenderer((TableCellRenderer)cell);

	operationCodeDBTable.getTableHeader().setReorderingAllowed(false);
	//adjust the column width
	TableColumn column = null;
       	int [] widthSize = {80,120,80,80};
	for(int i=0; i < widthSize.length; i++){
	    column = operationCodeDBTable.getColumnModel().getColumn(i);
	    column.setPreferredWidth(widthSize[i]); //sport column is bigger
	}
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
			    }
			    else{
				JOptionPane.showMessageDialog(null,BTrek.getRBString("DSDBNoChangeMsg"), BTrek.getRBString("Message"), 1);
			    }
			}
	    });
    }

    // Action for delete Button
    public void deleteButtonAction(){
		deleteButton.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e) {
			    //close MainCode JFrame
			    if(bSelectedDesignSeqRow){
				bSeqRowUpdated=true;
				int[] selectedRows = designSeqDBTable.getSelectedRows();
				// ---- Singapore Machinery: Start: use code in Table to provoke remove row ----- //
				MyTableModel curModel = (MyTableModel)designSeqDBTable.getModel();
				for(int i=0; i < selectedRows.length; i++){
				    curModel.removeRow(selectedRows[i]-i);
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
							designSeqDBTable.setValueAt(operationCodeDBTable.getValueAt(indexCnt,2),i,3);
							designSeqDBTable.setValueAt(operationCodeDBTable.getValueAt(indexCnt,3),i,4);
							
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
        String getTableStr0, getTableStr1,getTableStr2,getTableStr3,getTableStr4;
        
        int vectorSize=vecTable.size();
	try{
	    //if vector size is zero (no entry) -> delete the design Seq file
	    String wrtFileName = "designSeq/"+designTxt.getText()+".dsq";
	    File wrtFile = new File(wrtFileName);

            boolean fileExistsFlag = wrtFile.exists();
		
            FileWriter fw = null;
            BufferedWriter bw = null;

            if(!fileExistsFlag){
                fw = new FileWriter(wrtFile);
                bw = new BufferedWriter(fw);
            }
	    
	    for(int i=0; i<vectorSize; i++)
            {
                ((Vector)vecTable.elementAt(i)).setElementAt(new Integer(i+1), 0);

                getTableStr0= new String(((Vector)vecTable.elementAt(i)).elementAt(0).toString());
                getTableStr1= new String(((Vector)vecTable.elementAt(i)).elementAt(1).toString());
                getTableStr2= new String(((Vector)vecTable.elementAt(i)).elementAt(2).toString());
                getTableStr3= new String(((Vector)vecTable.elementAt(i)).elementAt(3).toString());
                getTableStr4= new String(((Vector)vecTable.elementAt(i)).elementAt(4).toString());
                    if(!fileExistsFlag)
                    {
                        //insert separators!
                        String newEntry =
                            getTableStr1+"|"+
                            getTableStr2+"|"+
                            getTableStr3+"|"+
                            getTableStr4;

                        bw.write(newEntry);
                        bw.newLine();
                    }
	   }
            
            if(!fileExistsFlag){
                    bw.flush();
                    bw.close();
            }
                
	    displayDesignSeqDB();
	    designSeqDBTable.clearSelection();
	    operationCodeDBTable.clearSelection();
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
	rateTxt.setText(BTrek.getDecimalConvert().PieceRateDecimal((float)totalrate) );
       for (int k=0;k<rowcount ;k++){
	   totaltime += Double.parseDouble(ml.getValueAt(k,4).toString());
	}
	timeTxt.setText(BTrek.getDecimalConvert().SAMDecimal( (float)totaltime) );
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
	optableStr3 = BTrek.getDecimalConvert().PieceRateDecimal(optableStr3);
	optableStr4 = BTrek.getDecimalConvert().SAMDecimal(optableStr4);
	vecRow.addElement(optableStr3);
	vecRow.addElement(optableStr4);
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
	}
	else{
	    curModel.addRow(vecRow);
	}
	int seqNoIndex = SMCUtility.whichColumn(designSeqDBTable, BTrek.getRBString("DSDBSeq"));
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
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(DesignSequence.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
	//call the generic show()
	designTxt.setText(design);
	designDescTxt.setText(desc);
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
}

