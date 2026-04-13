/*********************************************************
 * Created by Singapore Machinery
 * Date: 08 Oct 2006
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.production;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;

import com.jgoodies.swing.panels.SimpleInternalFrame;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.util.Set.*;

import java.sql.*;  //import all the JDBC classes

import java.io.*;

import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import org.jfree.chart.*;
import java.util.Collections;
import java.io.FileWriter;   // Import the FileWriter class
import java.time.format.DateTimeFormatter;  
import java.time.LocalDateTime;  
import java.nio.file.*;
import java.io.PrintWriter;

public class OpCodeSelect extends JFrame 
	implements ActionListener, ListSelectionListener, WindowListener {

	
	JTable OpDBTable;
    JScrollPane OpDBSclPane;

	String MONoValue;
	JTextField  DesignDescTxt;//DesignCodeTxt,
        JComboBox DesignCodeCB;
	JTextField OpCodeTxt, OpDescTxt;	
	
    JButton confirmButton, cancelButton;

	static int DBTWidth = 320;
    static int DBTHeight = 250;

	String updLastOpCode = "UPDATE Production SET LastOpCode=? WHERE MONo=? AND DESIGNCODE=? "; 
        String selDesignSeq = "SELECT OPCODE,OPDESC FROM DESIGNSEQ WHERE DESIGNCODE =? ORDER BY SEQNO ASC"; 
        String seldesign = "SELECT DISTINCT MQ.ARTICLEID FROM MO M,MOQUANTITY MQ,BKPRODUCTION BK WHERE M.MONo=? " +
                    "AND MQ.MONO=BK.MONO AND M.MONO=BK.MONO AND BK.MONO=MQ.MONO AND MQ.ARTICLEID=BK.DESIGNNO";
	
	PreparedStatement psUpdLastOpCode;
        PreparedStatement psSelDesignSeq;
        PreparedStatement psseldesign;

	public OpCodeSelect(){
		super(BTrek.getRBString("ConfirmButton")+" "+BTrek.getRBString("TCODBOpCode"));
		this.addWindowListener(this);
		
		createContent();
        pack();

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
	
	private void createContent(){
        try{
            psUpdLastOpCode = BTrek.getMasterDB().getPreStat(updLastOpCode);
            psSelDesignSeq = BTrek.getMasterDB().getPreStat(selDesignSeq);
            psseldesign = BTrek.getMasterDB().getPreStat(seldesign);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
        
        
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = this.getContentPane();

		OpDBTable = new JTable();
        ListSelectionModel OpDBSM = OpDBTable.getSelectionModel();
        OpDBSM.addListSelectionListener(this);

    	OpDBSclPane = new JScrollPane(OpDBTable);
        OpDBSclPane.setPreferredSize(new Dimension(DBTWidth,DBTHeight));
        OpDBSclPane.setMinimumSize(new Dimension(DBTWidth,DBTHeight));
        OpDBSclPane.setBorder(BorderFactory.createMatteBorder(1,0,1,0, Color.LIGHT_GRAY));
        OpDBSclPane.getViewport().setBackground(Color.WHITE);

		//DesignCodeTxt = new JTextField();
                DesignCodeCB = new JComboBox();
		DesignDescTxt = new JTextField();
		OpCodeTxt = new JTextField();
		OpDescTxt = new JTextField();	
	
		//DesignCodeTxt.setEditable(false);
                DesignCodeCB.setEnabled(false);
                DesignCodeCB.addActionListener(this);
		DesignDescTxt.setEditable(false);
		OpCodeTxt.setEditable(false);
		OpDescTxt.setEditable(false);	
	
		confirmButton = new JButton(BTrek.getRBString("ConfirmButton"));
		cancelButton = new JButton(BTrek.getRBString("CancelButton"));
		confirmButton.addActionListener(this);
		cancelButton.addActionListener(this);

		FormLayout OpForm = new FormLayout("5dlu, R:P, 3dlu, 80dlu , 2dlu, 180dlu:G, 5dlu",
										   "5dlu, P, 5dlu, F:P:G, 5dlu, P, 5dlu, P, 5dlu");
		
		PanelBuilder OpFormBuilder = new PanelBuilder(OpForm);
        CellConstraints cc = new CellConstraints();
		
        OpFormBuilder.addLabel(BTrek.getRBString("MODesignCode"), cc.xy(2,2));
        //OpFormBuilder.add(DesignCodeTxt, cc.xy(4,2));
        OpFormBuilder.add(DesignCodeCB, cc.xy(4,2));
        OpFormBuilder.add(DesignDescTxt, cc.xy(6,2));
		OpFormBuilder.add(OpDBSclPane, cc.xywh(1,4,7,1));
		OpFormBuilder.addLabel(BTrek.getRBString("TCODBOpCode"), cc.xy(2,6));
        OpFormBuilder.add(OpCodeTxt, cc.xy(4,6));
        OpFormBuilder.add(OpDescTxt, cc.xy(6,6));
		OpFormBuilder.add(
			ButtonBarFactory.buildRightAlignedBar(confirmButton,cancelButton), 
			cc.xywh(2,8,5,1));

        contentPane.add(OpFormBuilder.getPanel(), BorderLayout.CENTER);
    }

	
private void displayTable(){
        Vector data = new Vector();

        Vector colName = new Vector();
        //colName.add(new String("No."));
        colName.add(BTrek.getRBString("TCODBOpCode"));
        colName.add(BTrek.getRBString("TCODBDesc"));

        try {

            		
               // psSelDesignSeq.setString(1,DesignCodeTxt.getText());
                psSelDesignSeq.setString(1,DesignCodeCB.getSelectedItem().toString());
                Vector DesignSeq_Vec = BTrek.getMasterDB().preQueryToVector(psSelDesignSeq);	
                
	    
                if(DesignSeq_Vec.size()>0){    
	    
	
                    for(int i=0; i < DesignSeq_Vec.size(); i++){
                            Vector newRow = new Vector();
	                    newRow.add(((Vector)DesignSeq_Vec.elementAt(i)).elementAt(0).toString());
                            newRow.add(((Vector)DesignSeq_Vec.elementAt(i)).elementAt(1).toString());
	
	                    data.add(newRow); //add new row into data vector
                    }
	
	        }
	        else{
	        	OpCodeTxt.setText("");
	        	OpDescTxt.setText("");
	        }

            MyTableModel myModel = new MyTableModel(data, colName);

            OpDBTable.setModel(myModel);

        } catch (Exception ex){
       		JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {50,200};
        for(int i=0; i < widthSize.length; i++){
            column = OpDBTable.getColumnModel().getColumn(i);
            if(i==0){
          		DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
        		colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        		column.setCellRenderer((TableCellRenderer)colRenderer);
			}            
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }

	}
//Fiza 171225	
 private void DebugLog(String strMsg) { //added by fiza 161121 //Edit by Yuha 16 01 2026
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
try {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");

        LocalDateTime now = LocalDateTime.now();
        String strDate = dtf.format(now);
        String strDateTime = dtf2.format(now);

        // Log folder
        String logDir = "D:\\V20Logs";
        Path logPath = Paths.get(logDir);

        // Create folder if not exist
        Files.createDirectories(logPath);

        // Log file per day
        String fileName = "DebugLog_" + strDate + ".txt";
        Path filePath = logPath.resolve(fileName);

        String fullMsg = strDateTime + "    " + strMsg + System.lineSeparator();

        Files.write(
            filePath,
            fullMsg.getBytes(),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );

    } catch (IOException e) {
        e.printStackTrace();
    }

    } //added by fiza 161121
private void confirmAction(){
	try{
		psUpdLastOpCode.setString(1, OpCodeTxt.getText());
	        psUpdLastOpCode.setString(2, MONoValue);
                psUpdLastOpCode.setString(3, DesignCodeCB.getSelectedItem().toString());
	        BTrek.getMasterDB().preQueryToUpdateDB(psUpdLastOpCode);
                DebugLog("OpCode updated in DB\n");
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
		BTrek.getMOProdReport().viewReport();
                DebugLog("OpCodeSelect.java(ConfirmButton),Test 3\n");
		closeFrame();
	}
	
    /********************************************
     * ActionListenter
     ********************************************/

    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();

        // -- Setup Menu --
            if(source == cancelButton){
                    closeFrame();
            }
            else if(source == confirmButton){
                    confirmAction();
                    DebugLog("OpCodeSelect.java(ConfirmButton),Test 1\n");
                    BTrek.getProdThruPut().designCodeTxt.setText(DesignCodeCB.getSelectedItem().toString());
                    DebugLog("OpCodeSelect.java(ConfirmButton),Test 2\n");
            }
            else if(source == DesignCodeCB){
                    displayTable();
            }
	}
	
    /********************************************
     * ListSelectionListenter -- Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        int selectedRow;

        ListSelectionModel lsm = (ListSelectionModel)le.getSource();

        if(le.getValueIsAdjusting()) {
            //System.out.println("values is changing");
            return;
        }
        if(lsm.isSelectionEmpty()) {
            //JOptionPane.showMessageDialog(null,"no row is selected");
        }
        else {
            if(lsm == OpDBTable.getSelectionModel()){
                if(OpDBTable.getSelectedRow() >=0){
                    int selRow = OpDBTable.getSelectedRow();
					OpCodeTxt.setText(OpDBTable.getValueAt(selRow, 0).toString());
					OpDescTxt.setText(OpDBTable.getValueAt(selRow, 1).toString());					
                }
            }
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
        this.setVisible(true);
        displayTable();
        if(this.getState() == Frame.ICONIFIED){
            this.setState(Frame.NORMAL);
        }
        this.toFront();
    }

    private void closeFrame(){
        //close COM Port connection to stop reading RFID card
        this.setVisible(false);
        this.dispose();
    }

    private void refreshComboBox(String MONo){
        Vector resultVec;
        DefaultComboBoxModel resultModel;
        try{
            //refresh design CB
            psseldesign.setString(1, MONo);
            resultVec = BTrek.getMasterDB().preQueryToVector(psseldesign);
            Vector getVec = new Vector();
            for(int i=0; i <resultVec.size();i++){
                getVec.add(resultVec.elementAt(i));
            }
            if(resultVec.size() == 0){
                getVec.add("");
            }
            resultModel = new DefaultComboBoxModel(getVec);
            DesignCodeCB.setModel(resultModel);
            //colorCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
//private void refreshComboBox(String MONo){
//        try{
//            //System.out.println("refreshing size combobox");
//            //refresh design CB
//            DefaultComboBoxModel sizeModel;
//            psseldesign.setString(1, MONo);
//            Vector dsnVec = BTrek.getMasterDB().preQueryToVector(psseldesign);
//            
//            //sizeVec = BTrek.getMasterDB().queryToVector(SIZEQUERY);
//            if(dsnVec.isEmpty()){
//                dsnVec.add(""); //not to produce a null entry
//            }
//            sizeModel = new DefaultComboBoxModel(dsnVec);
//            //DesignCodeCB = new JComboBox();
//            DesignCodeCB.setModel(sizeModel);
//        } catch (Exception ex){
//            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
//        }
//    }
	public void inputParameters(String MONo, String designC, String designD){
            
                MONoValue = MONo;
                DesignCodeCB.setEnabled(true);
                refreshComboBox(MONoValue);
                //DesignCodeTxt.setText(designC);
                DesignCodeCB.setSelectedItem(designC);
                DesignDescTxt.setText(designD);
                BTrek.getProdThruPut().designCodeTxt.setText(designC);
            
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
                Logger.getLogger(OpCodeSelect.class.getName()).log(Level.SEVERE, null, ex);
            }
             
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

}
