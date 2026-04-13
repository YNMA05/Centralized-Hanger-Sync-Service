// $Id: ChangeBundle.java,v 1.6 2006/07/05 01:50:13 Singapore Machinery Exp $

/*********************************************************
 * Created by ZhenXing
 * Date: 15 Sept 2004
 *
 *********************************************************/

package com.smartmrt.tool;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import java.util.*;
import java.io.*;
import java.sql.*;  //import all the JDBC classes
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class ViewLoadHanger extends JFrame implements ActionListener,WindowListener {
    JFrame ViewLoadHangerFrame;
    Container mainpane = getContentPane();

    Vector ByMONoColVec, ByProdColVec, ByGroupColVec;
    JButton exitButton, refreshButton;
    
    DateChooser viewDateDC;

    JTextField totalTicketLoadedTxt;
    JTextField totalPcsLoadedTxt;

    JRadioButton ByMONoRButton, ByProdRButton, ByGroupRButton;
    ButtonGroup RButtonTicket;

    
    JTable viewHangerTable;
    static int LoadHangerDBTWidth = 920;
    static int LoadHangerDBTHeight = 400;

    String selMONoQuery = "Select MONo, Sum(PieceCnt) "+
                    "From LoadHanger WHERE ProdLine=? AND CurWkDate=? "+
                    "Group by MONo";

    String selProdQuery = "Select MONo, DesignCode, DesignColor, DesignSize, Sum(PieceCnt) "+
                    "From LoadHanger WHERE ProdLine=? AND CurWkDate=? "+
                    "Group by MONo, DesignCode, DesignColor, DesignSize";

    String selTicketQuery = "Select MONo, DesignCode, DesignColor, DesignSize, "+
                    "TicketNo, TicketPcsCnt, LoadTime, PieceCnt "+
                    "From LoadHanger WHERE ProdLine=? AND CurWkDate=? ORDER BY LoadTime";

    PreparedStatement preSelMONoQuery;
    PreparedStatement preSelProdQuery;
    PreparedStatement preSelTicketQuery;

    public ViewLoadHanger() {
        super(BTrek.getRBString("ViewLoadHangerTitle"));
        ViewLoadHangerFrame = this;
        this.addWindowListener(this);

        ByGroupColVec = new Vector();
		ByGroupColVec.add(BTrek.getRBString("TCMCDBNum"));         
        ByGroupColVec.add(BTrek.getRBString("TCMONo"));
        ByGroupColVec.add(BTrek.getRBString("TCMODesign"));
        ByGroupColVec.add(BTrek.getRBString("TCCSDBColor"));
        ByGroupColVec.add(BTrek.getRBString("TCCSDBSize"));
        ByGroupColVec.add(BTrek.getRBString("TCTicketNo"));
        ByGroupColVec.add(BTrek.getRBString("TCTicketPcs"));        
        ByGroupColVec.add(BTrek.getRBString("TCLoadTime"));
        ByGroupColVec.add(BTrek.getRBString("TCSklTotalPcsCnt"));
        //create col name for the  load hanger table
        ByProdColVec = new Vector();
	ByProdColVec.add(BTrek.getRBString("TCMCDBNum"));         
        ByProdColVec.add(BTrek.getRBString("TCMONo"));
        ByProdColVec.add(BTrek.getRBString("TCMODesign"));
        ByProdColVec.add(BTrek.getRBString("TCCSDBColor"));
        ByProdColVec.add(BTrek.getRBString("TCCSDBSize"));
        ByProdColVec.add(BTrek.getRBString("TCSklTotalPcsCnt"));

        //create col name for the  load hanger table
        ByMONoColVec = new Vector();
	ByMONoColVec.add(BTrek.getRBString("TCMCDBNum"));         
        ByMONoColVec.add(BTrek.getRBString("TCMONo"));
        ByMONoColVec.add(BTrek.getRBString("TCSklTotalPcsCnt"));

        try{
                preSelMONoQuery = BTrek.getDB().getPreStat(selMONoQuery);
                preSelProdQuery = BTrek.getDB().getPreStat(selProdQuery);
                preSelTicketQuery = BTrek.getDB().getPreStat(selTicketQuery);
        } catch (Exception ex){
                System.out.println(ex);
        }
        createContent();
        pack();
        
        //set the frame at the center of the screen
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }


    private void createContent() {
        
        exitButton = new JButton(BTrek.getRBString("CloseButton"));
        exitButton.addActionListener(this);
        
        refreshButton = new JButton(BTrek.getRBString("RefreshButton"));
        refreshButton.addActionListener(this);

        viewDateDC = new DateChooser();
        viewDateDC.addSelectableComponent(refreshButton);        
        
        totalTicketLoadedTxt = new JTextField();
        totalTicketLoadedTxt.setHorizontalAlignment(JTextField.RIGHT);        
                
        totalPcsLoadedTxt = new JTextField();
        totalPcsLoadedTxt.setHorizontalAlignment(JTextField.RIGHT);        

        ByGroupRButton = new JRadioButton(BTrek.getRBString("VLH_ViewByGrp"));
        ByProdRButton = new JRadioButton(BTrek.getRBString("VLH_ViewByProd"));
	ByMONoRButton = new JRadioButton(BTrek.getRBString("VLH_ViewByMONo"));
        
        ByGroupRButton.setOpaque(false);
	ByProdRButton.setOpaque(false);
	ByMONoRButton.setOpaque(false);

        ByGroupRButton.addActionListener(this);
	ByProdRButton.addActionListener(this);
	ByMONoRButton.addActionListener(this);
        
        RButtonTicket = new ButtonGroup();
        RButtonTicket.add(ByGroupRButton);
        RButtonTicket.add(ByProdRButton);
        RButtonTicket.add(ByMONoRButton);
        ByGroupRButton.setSelected(true);
        // --- search Date --
        FormLayout searchDateLayout = new FormLayout(
                                        "5dlu,P,5dlu,P,5dlu,P,5dlu:G,P,5dlu,40dlu,10dlu,P,5dlu,40dlu,5dlu",
                                        "5dlu,P,5dlu,P");
        PanelBuilder searchDatebuilder = new PanelBuilder(searchDateLayout);
        CellConstraints cc = new CellConstraints();
        
        searchDatebuilder.addLabel(BTrek.getRBString("PCSelDay"), cc.xy(2,2));
        searchDatebuilder.add(viewDateDC, cc.xy(4,2));
	searchDatebuilder.add(refreshButton, cc.xy(6,2));
	searchDatebuilder.addLabel(BTrek.getRBString("VLH_TotalTicket"), cc.xy(8,2));
	searchDatebuilder.add(totalTicketLoadedTxt, cc.xy(10,2));
	searchDatebuilder.addLabel(BTrek.getRBString("VLH_TotalPcs"), cc.xy(12,2));
	searchDatebuilder.add(totalPcsLoadedTxt, cc.xy(14,2));
		
	//create the radio panel
	FormLayout radioBarLayout = new FormLayout("5dlu,P,10dlu,P,10dlu,P,5dlu","4dlu,P,4dlu");
	PanelBuilder radioBarBuilder = new PanelBuilder(radioBarLayout);
	radioBarBuilder.add(ByMONoRButton, cc.xy(2,2));
	radioBarBuilder.add(ByProdRButton, cc.xy(4,2));
	radioBarBuilder.add(ByGroupRButton, cc.xy(6,2));		
	radioBarBuilder.getPanel().setBackground(new Color(220,215,200));
        radioBarBuilder.getPanel().setBorder(BorderFactory.createMatteBorder(1,0,0,0,Color.LIGHT_GRAY));		
	searchDatebuilder.add(radioBarBuilder.getPanel(),cc.xywh(1,4,15,1));
		
        // -- view Hanger Table --
        viewHangerTable = new JTable();
        JScrollPane viewHangerSP = new JScrollPane(viewHangerTable);		
        viewHangerSP.getViewport().setBackground(Color.WHITE);

        viewHangerSP.setPreferredSize(new Dimension(LoadHangerDBTWidth,LoadHangerDBTHeight));
        viewHangerSP.setMinimumSize(new Dimension(LoadHangerDBTWidth,LoadHangerDBTHeight));

        //-- button pane
        JPanel buttonPane = ButtonBarFactory.buildRightAlignedBar(exitButton);
        buttonPane.setBorder(new EmptyBorder(5,5,5,5));

        FormLayout mainLayout = new FormLayout("F:P:G","P,F:P:G,P");
        PanelBuilder mainbuilder = new PanelBuilder(mainLayout);
        mainbuilder.add(searchDatebuilder.getPanel(), cc.xy(1,1));       
        mainbuilder.add(viewHangerSP, cc.xy(1,2));
        mainbuilder.add(buttonPane, cc.xy(1,3));
                
        mainpane.add(mainbuilder.getPanel());
    }


	private void displayMONoTable(){
		//retrive the selected date field
		java.util.Date curDate = viewDateDC.getDate();
		java.sql.Date submitDate = null;
		
		if(curDate == null){
			viewDateDC.setDate(new java.util.Date(BTrek.getWorkShift().getCurWkDate().getTime()));
			submitDate = BTrek.getWorkShift().getCurWkDate();
		}
		else{ //set the hour, min and sec to zero
			GregorianCalendar curCal = new GregorianCalendar();
			curCal.setTime(curDate);
			curCal.set(Calendar.HOUR_OF_DAY,0);
			curCal.set(Calendar.MINUTE,0);
			curCal.set(Calendar.SECOND,0);
			curCal.set(Calendar.MILLISECOND,0);
			submitDate = new java.sql.Date(curCal.getTimeInMillis());	
		}		

        try{
        	preSelMONoQuery.setString(1, BTrek.getProductionLine());
        	preSelMONoQuery.setDate(2, submitDate);

            MyTableModel loadHangerDBTM = new MyTableModel(BTrek.getDB().preQueryToVectorWithIndex(preSelMONoQuery), ByMONoColVec);
            viewHangerTable.setModel(loadHangerDBTM);

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }

        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
        }

        viewHangerTable.getTableHeader().setReorderingAllowed(false);
	viewHangerTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        //adjust the column width
        javax.swing.table.TableColumn column = null;
        int [] widthSize = {40,120,100};
        for(int i=0; i < widthSize.length; i++){
            column = viewHangerTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            
            if(i==1){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
        }
        calcTotalLoad();
        totalTicketLoadedTxt.setText("");
    }

	private void displayProdTable(){
		//retrive the selected date field
		java.util.Date curDate = viewDateDC.getDate();
		java.sql.Date submitDate = null;
		
		if(curDate == null){
			viewDateDC.setDate(new java.util.Date(BTrek.getWorkShift().getCurWkDate().getTime()));
			submitDate = BTrek.getWorkShift().getCurWkDate();
		}
		else{ //set the hour, min and sec to zero
			GregorianCalendar curCal = new GregorianCalendar();
			curCal.setTime(curDate);
			curCal.set(Calendar.HOUR_OF_DAY,0);
			curCal.set(Calendar.MINUTE,0);
			curCal.set(Calendar.SECOND,0);
			curCal.set(Calendar.MILLISECOND,0);
			submitDate = new java.sql.Date(curCal.getTimeInMillis());	
		}		
        try{
            preSelProdQuery.setString(1, BTrek.getProductionLine());
            preSelProdQuery.setDate(2, submitDate);

            //System.out.println("%%%%%%% Query to display Main!");
            MyTableModel loadHangerDBTM = new MyTableModel(BTrek.getDB().preQueryToVectorWithIndex(preSelProdQuery), ByProdColVec);
            viewHangerTable.setModel(loadHangerDBTM);

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }

        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
        }

        viewHangerTable.getTableHeader().setReorderingAllowed(false);
		viewHangerTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        //adjust the column width
        javax.swing.table.TableColumn column = null;
        int [] widthSize = {40,120,120,100,100,100};
        for(int i=0; i < widthSize.length; i++){
            column = viewHangerTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            
            if(i==1 || i==2 || i==3 || i==4){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }
        }
		calcTotalLoad();
		totalTicketLoadedTxt.setText("");
    }
    

	private void displayTicketTable(){
		//retrive the selected date field
		java.util.Date curDate = viewDateDC.getDate();
		java.sql.Date submitDate = null;
		
		if(curDate == null){
			viewDateDC.setDate(new java.util.Date(BTrek.getWorkShift().getCurWkDate().getTime()));
			submitDate = BTrek.getWorkShift().getCurWkDate();
		}
		else{ //set the hour, min and sec to zero
			GregorianCalendar curCal = new GregorianCalendar();
			curCal.setTime(curDate);
			curCal.set(Calendar.HOUR_OF_DAY,0);
			curCal.set(Calendar.MINUTE,0);
			curCal.set(Calendar.SECOND,0);
			curCal.set(Calendar.MILLISECOND,0);
			submitDate = new java.sql.Date(curCal.getTimeInMillis());	
		}		

        try{
        	preSelTicketQuery.setString(1, BTrek.getProductionLine());
        	preSelTicketQuery.setDate(2, submitDate);

            //System.out.println("%%%%%%% Query to display Main!");
            MyTableModel loadHangerDBTM = new MyTableModel(BTrek.getDB().preQueryToVectorWithIndex(preSelTicketQuery), ByGroupColVec);
            viewHangerTable.setModel(loadHangerDBTM);

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }

        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
        }

        viewHangerTable.getTableHeader().setReorderingAllowed(false);
	viewHangerTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        viewHangerTable.setDefaultRenderer(java.sql.Timestamp.class, new SMRTDateTimeRenderer());

        //adjust the column width
        javax.swing.table.TableColumn column = null;
        int [] widthSize = {40,120,120,100,100,80,80,150,100};
        for(int i=0; i < widthSize.length; i++){
            column = viewHangerTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            
            if(i==1 || i==2 || i==3 || i==4 || i==5){
                javax.swing.table.DefaultTableCellRenderer colRenderer = new javax.swing.table.DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((javax.swing.table.TableCellRenderer)colRenderer);
            }

        }

		calcTotalLoad();
		totalTicketLoadedTxt.setText(String.valueOf(viewHangerTable.getRowCount()));
    }
    
    /********************
     * calculate total loaded
     *********************/
	private void calcTotalLoad(){
		try{
			int totalLoad = 0;
			int lastCol = viewHangerTable.getColumnCount() - 1;
			
			for(int i=0; i < viewHangerTable.getRowCount(); i++){
				totalLoad += Integer.parseInt(viewHangerTable.getValueAt(i,lastCol).toString());
			}
			totalPcsLoadedTxt.setText(String.valueOf(totalLoad));
			
		} catch (Exception ex){
			System.out.println(ex);
		}		
	}

	private void displayTable(){
    	//refresh according to the radio button selection
    	if(ByMONoRButton.isSelected()){
        	displayMONoTable();    		
    	}
    	else if(ByProdRButton.isSelected()){
    		displayProdTable();
    	}
    	else if(ByGroupRButton.isSelected()){
    		displayTicketTable();
    	}
	}

	/*********
	 * ActionListener
	 **********/
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if(source == exitButton){
            closeFrame();
        }
        else if(source == refreshButton || source == ByGroupRButton || 
        		source == ByProdRButton || source == ByMONoRButton){
			displayTable();
        }
    }

    private void closeFrame(){
        setVisible(false);
    }


    public void showFrame() {
		displayTable();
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
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(ViewLoadHanger.class.getName()).log(Level.SEVERE, null, ex);
        }
            
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

}
