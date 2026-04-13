// $Id: CreateHangerCard.java,v 1.2 2006/07/05 01:50:13 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 14 Jan 2006
 *
 *********************************************************/

package com.smartmrt.tool;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.util.*;
import java.io.*;
import java.sql.*;  //import all the JDBC classes

import com.jgoodies.looks.*;
import com.jgoodies.looks.plastic.*;
import com.jgoodies.looks.plastic.theme.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;


public class CreateHangerCard extends JDialog implements ActionListener,WindowListener {

    JDialog CreateHangerCardFrame;

    JButton refreshMOButton;
    JComboBox MOSearchCB;
    JRadioButton MORadioButton1, MORadioButton2;
    ButtonGroup radioTicket;
    DateChooser MOStartDateDC, MOEndDateDC;

    java.sql.Date MOStartDate = new java.sql.Date(0);
    java.sql.Date MOEndDate = new java.sql.Date(0);


	JTextField searchDesignTxt;
	JButton searchDesignButton;

	
    JComboBox MONoCB;
    JComboBox colorCB;
    JComboBox sizeCB;
    JTextField designTxt;
    JComboBox matPartCB;
    JTextField matColorTxt;
    JLabel RGBL;
    JLabel matRGBL;
    JComboBox matSubPartCB;
    JComboBox cutLotCB;
    JTextField matLotTxt;
    JTextField qtyTxt;
    JTextField hangerIDTxt;
    JTextField hangerRegCntTxt;
    JTextField pcsRegCntTxt;
    
    JComboBox TicketNoCB;
    JTextField TicketPcsTxt;

    JButton clearButton;
    JButton confirmButton, cancelButton;
    JButton TicketRegButton;

    JButton doneButton;
    JButton idvRegButton;
    JButton closeButton;

    JTable hangerListTable;
    MyTableModel hangerListTM;
    Vector hangerListColVec;

	//save the 1st Bundle Card read during loading for double check
	CheckHangerCardFrame chkFrame;


	//Save the last setting
	Object LastMONo = null;
	Object LastColor = null;
	Object LastSize = null;
	Object LastMPart = null;
	Object LastMSub = null;
	Object LastCutLot = null;


    Vector MOVec = new Vector();
    Vector DesignVec = new Vector();
    Vector MOColorVec = new Vector();
    Vector MOColorRGBVec = new Vector();
    Vector MatColorVec;
    Vector CutLotVec = new Vector();
    Vector MatLotVec = new Vector();


    static String MOSelQuery = "SELECT MONo, DesignNo "+
                               "FROM mo WHERE MODate >=? AND MODate <? AND Status='PROD' ORDER BY MONo";

    static String MOSelByDesignQuery = "SELECT MONo, DesignNo "+
                               		   "FROM mo WHERE MODate >=? AND MODate <? AND Status='PROD' AND DesignNo like ? ORDER BY MONo";


    static String ColorSelQuery = "SELECT MC.DesignColor, C.RGB "+
                                  "FROM MOColor MC, Color_DB C "+
                                  "WHERE MC.MONo=? AND MC.DesignColor=C.Color "+
                                  "ORDER BY DesignColor";

    static String SizeSelQuery = "SELECT Sizes "+
                                 "FROM MOSize WHERE MONo=? ORDER BY SeqNo";

    static String MatPartSelQuery = "SELECT Description "+
                                    "FROM MOMaterialPart WHERE MONo=? ORDER BY MPartNo";

    static String MatSubPartSelQuery = "SELECT Description "+
                                       "FROM MOMaterialSubPart WHERE MONo=? AND MPartNo=? ORDER BY MSubPart";

    static String MatColorSelQuery = "SELECT MaterialColor, C.RGB "+
                                     "FROM MOMaterialColor MC, COLOR_DB C "+
                                     "WHERE MC.MONo=? AND MC.MPartNo=? AND MC.MaterialColor=C.Color "+
                                     "ORDER BY DesignColor";

    static String CutLotSelQuery = "SELECT CuttingLot, MaterialLot "+
                                   "FROM CO WHERE MONo=? AND MPartNo=? ORDER BY CuttingLot";


    static String delOpListQuery = "DELETE FROM Bundle_OpList WHERE MONo=? AND "+
                                   "BundleNo=(SELECT BundleNo FROM Bundle WHERE BundleID=?)";

    static String delHangerSeqQuery = "DELETE FROM BundleSeq WHERE MONo=? AND "+
                                      "BundleNo=(SELECT BundleNo FROM Bundle WHERE BundleID=?)";

    static String delHangerQuery = "DELETE FROM Bundle WHERE BundleID=?";

	static String largestHangerNoQuery = "SELECT MAXBundleNo FROM MO WHERE MONo=?";
	
	static String updMaxBundleNoQuery = "UPDATE MO SET MAXBundleNo=MAXBundleNo+1 WHERE MONo=?";

    static String regHangerQuery = "INSERT INTO bundle "+
                                   "(BundleID, BundleNo, PPB, MONo, DesignColor, DesignSize, MPartNo, MPartDesc, TotalMPart, "+
                                   "CuttingLot,MSubPartNo, MSubPartDesc, TotalMSubPart, MaterialLot, "+
                                   "MaterialColor, LastLocation, DesignCode, ReworkBundle, LoadTime) VALUES "+
                                   "(?,?,?,?,?,?,?,?,?,"+
                                   "?,?,?,?,?,"+
                                   "?,'-',?,'N',?)";

	static String selCurBundleInfo = "SELECT BundleID, MONo, DesignCode, "+
									 "DesignColor, DesignSize, BundleNo, PPB, LoadTime "+
									 "FROM Bundle WHERE BundleID=?";

	//-- record the hanger loaded --
			
	static String insNewHangerLoadQuery = "INSERT INTO LoadHanger "+
		"(ProdLine, CurWkDate, MONo, DesignCode, DesignColor, DesignSize, PieceCnt, LoadTime, TicketNo, TicketPcsCnt) "+
		"VALUES (?,?,?,?,?,?,?,?,?,?)";	

	// -- show the ticket no --
	static String selTicketNoQuery = "SELECT TicketNo FROM Ticket WHERE MONo=?";
	static String selTicketPcsQuery = "SELECT PieceCnt FROM Ticket WHERE MONo=? AND TicketNo=?";


    static PreparedStatement psMOSelQuery;
    static PreparedStatement psMOSelByDesignQuery;
    static PreparedStatement psColorSelQuery;
    static PreparedStatement psSizeSelQuery;
    static PreparedStatement psMatPartSelQuery;
    static PreparedStatement psMatSubPartSelQuery;
    static PreparedStatement psMatColorSelQuery;
    static PreparedStatement psCutLotSelQuery;

    static PreparedStatement psDelOpListQuery;
    static PreparedStatement psDelHangerSeqQuery;
    static PreparedStatement psDelHangerQuery;

    static PreparedStatement psLargestHangerNoQuery;
  	static PreparedStatement psUpdMaxBundleNoQuery;
    static PreparedStatement psRegHangerQuery;
    static PreparedStatement psSelCurBundleInfo;

	static PreparedStatement psInsNewHangerLoadQuery;
	static PreparedStatement psSelTicketNoQuery;
	static PreparedStatement psSelTicketPcsQuery;

    public CreateHangerCard() {
        super(BTrek.getMainFrame(),BTrek.getRBString("SubMNewHanger"));
        CreateHangerCardFrame = this;
        this.addWindowListener(this);
        this.setResizable(false);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        
		//create the pop up RFID card check frame
		chkFrame = new CheckHangerCardFrame(this);

//        BTrek.getSerialConnection().regCOMRecv(this);

        initPreparedStatement();

        //create col name for the  Register List table
        hangerListColVec = new Vector();
        hangerListColVec.add(BTrek.getRBString("IndexNumber"));
        hangerListColVec.add(BTrek.getRBString("CHCardNo"));
        hangerListColVec.add(BTrek.getRBString("CHCardPcsCnt"));

        createContent();
        pack();

        setIdvRegButtonsEnable(false);
        setTicketRegButtonsEnable(false);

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
            psMOSelQuery = BTrek.getDB().getPreStat(MOSelQuery);
			psMOSelByDesignQuery = BTrek.getDB().getPreStat(MOSelByDesignQuery);

            psColorSelQuery = BTrek.getDB().getPreStat(ColorSelQuery);
            psSizeSelQuery = BTrek.getDB().getPreStat(SizeSelQuery);
            psMatPartSelQuery = BTrek.getDB().getPreStat(MatPartSelQuery);;
            psMatSubPartSelQuery = BTrek.getDB().getPreStat(MatSubPartSelQuery);;
            psMatColorSelQuery = BTrek.getDB().getPreStat(MatColorSelQuery);;
            psCutLotSelQuery = BTrek.getDB().getPreStat(CutLotSelQuery);

            psDelOpListQuery = BTrek.getDB().getPreStat(delOpListQuery);
            psDelHangerSeqQuery = BTrek.getDB().getPreStat(delHangerSeqQuery);
            psDelHangerQuery = BTrek.getDB().getPreStat(delHangerQuery);

            psLargestHangerNoQuery = BTrek.getDB().getPreStat(largestHangerNoQuery);
            psUpdMaxBundleNoQuery = BTrek.getDB().getPreStat(updMaxBundleNoQuery);
            psRegHangerQuery = BTrek.getDB().getPreStat(regHangerQuery);
			psSelCurBundleInfo = BTrek.getDB().getPreStat(selCurBundleInfo);

			psInsNewHangerLoadQuery = BTrek.getDB().getPreStat(insNewHangerLoadQuery);
			psSelTicketNoQuery = BTrek.getDB().getPreStat(selTicketNoQuery);
			psSelTicketPcsQuery = BTrek.getDB().getPreStat(selTicketPcsQuery);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent() {

        //-- search MO components --//
        String refreshIconPath = BTrek.getIconPath()+"16x16/refresh2.png";
        ImageIcon refreshIcon = new ImageIcon(refreshIconPath);
        refreshMOButton = new JButton(BTrek.getRBString("RefreshButton"),refreshIcon);
        refreshMOButton.addActionListener(this);

        MOSearchCB = new JComboBox(new String[]{
                                       BTrek.getRBString("MOOpen30Days"),
                                       BTrek.getRBString("MOOpen3Months"),
                                       BTrek.getRBString("MOOpen6Months")});
        MOSearchCB.setEditable(false);
        MOSearchCB.addActionListener(this);

        MORadioButton1 = new JRadioButton(BTrek.getRBString("Since"));
        MORadioButton2 = new JRadioButton(BTrek.getRBString("From"));
        radioTicket = new ButtonGroup();
        radioTicket.add(MORadioButton1);
        radioTicket.add(MORadioButton2);
        MORadioButton1.setSelected(true);

        MOStartDateDC = new DateChooser();
        MOEndDateDC = new DateChooser();
        MOStartDateDC.addSelectableComponent(MORadioButton2);
        MOEndDateDC.addSelectableComponent(MORadioButton2);

        //-- bundle details components --//

		searchDesignTxt = new JTextField();
		searchDesignButton = new JButton(BTrek.getRBString("SearchButton"));
		searchDesignTxt.addActionListener(this);
		searchDesignButton.addActionListener(this);

        MONoCB = new JComboBox();
        colorCB = new JComboBox();
        sizeCB = new JComboBox();
        designTxt = new JTextField();
        matPartCB = new JComboBox();
        matColorTxt = new JTextField();
        matSubPartCB = new JComboBox();
        cutLotCB = new JComboBox();
        cutLotCB.setEditable(true);
        matLotTxt = new JTextField();
        qtyTxt = new JTextField();
        TicketNoCB = new JComboBox();
        TicketNoCB.setEditable(true);
		TicketPcsTxt = new JTextField();
		
        qtyTxt.setInputVerifier(SMCUtility.NumVerifier);

        designTxt.setEditable(false);
        matLotTxt.setEditable(false);
        matColorTxt.setEditable(false);

        MONoCB.addActionListener(this);
        matPartCB.addActionListener(this);
        colorCB.addActionListener(this);
        cutLotCB.addActionListener(this);
        TicketNoCB.addActionListener(this);

        hangerRegCntTxt = new JTextField();
        hangerRegCntTxt.setEditable(false);
        pcsRegCntTxt = new JTextField();
        pcsRegCntTxt.setEditable(false);
        

        RGBL = new JLabel(" ");
        RGBL.setBorder(new LineBorder(Color.GRAY));
        RGBL.setOpaque(true);

        matRGBL = new JLabel(" ");
        matRGBL.setBorder(new LineBorder(Color.GRAY));
        matRGBL.setOpaque(true);

        //-- bottom button bar --//
        confirmButton = new JButton(BTrek.getRBString("ConfirmButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        confirmButton.addActionListener(this);
        cancelButton.addActionListener(this);

        clearButton = new JButton(BTrek.getRBString("ClearSelectButton"));
        clearButton.addActionListener(this);

        String regIconPath = BTrek.getIconPath()+"16x16/reg.png";
        ImageIcon regIcon = new ImageIcon(regIconPath);
        TicketRegButton = new JButton(BTrek.getRBString("CHCardGrpRegButton"), regIcon);
        TicketRegButton.addActionListener(this);

        doneButton = new JButton(BTrek.getRBString("DoneButton"));
        doneButton.addActionListener(this);

        idvRegButton = new JButton(BTrek.getRBString("CHCardIdvRegButton"), regIcon);
        idvRegButton.addActionListener(this);

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);

        //create empty table with colName
        hangerListTM = new MyTableModel(new Vector(), hangerListColVec);
        hangerListTable = new JTable(hangerListTM);

        hangerListTable.getTableHeader().setReorderingAllowed(false);
        hangerListTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {70,250,120};
        for(int i=0; i < widthSize.length; i++){
            column = hangerListTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger

            if(i==1){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else if(i==2){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }


        JScrollPane hangerListSclPane = new JScrollPane(hangerListTable);
        hangerListSclPane.getViewport().setBackground(Color.WHITE);
        hangerListSclPane.setPreferredSize(new Dimension(300,400));
        hangerListSclPane.setMinimumSize(new Dimension(300,400));



        // ---- create MO search and view panel --------
        FormLayout MOSearchForm = new FormLayout("10dlu, P, 8dlu, P, 3dlu, 80dlu, 3dlu, P, 3dlu 80dlu, 10dlu",
                                  "5dlu, P, 2dlu, P, 5dlu");
        PanelBuilder MOSearchBuilder = new PanelBuilder(MOSearchForm);
        CellConstraints cc = new CellConstraints();

        MOSearchBuilder.addTitle(BTrek.getRBString("MOOpenShowMO"), cc.xy(2,2));
        MOSearchBuilder.add(ButtonBarFactory.buildCenteredBar(refreshMOButton), cc.xy(2,4));
        MOSearchBuilder.add(MORadioButton1, cc.xy(4,2));
        MOSearchBuilder.add(MOSearchCB, cc.xy(6,2));
        MOSearchBuilder.add(MORadioButton2, cc.xy(4,4));
        MOSearchBuilder.add(MOStartDateDC, cc.xy(6,4));
        MOSearchBuilder.addLabel(BTrek.getRBString("To"), cc.xy(8,4));
        MOSearchBuilder.add(MOEndDateDC, cc.xy(10,4));


		// ---- create DesignSearch panel ----
		FormLayout searchDesignForm = new FormLayout("10dlu,P,2dlu,60dlu,2dlu,P,F:5dlu:G,10dlu","0dlu,P,2dlu,P");
        PanelBuilder searchDesignFormBuilder = new PanelBuilder(searchDesignForm);

		String searchDesignTitle = BTrek.getRBString("SearchButton") + " "+BTrek.getRBString("DDBDesignCode");
		searchDesignFormBuilder.addSeparator(searchDesignTitle, cc.xywh(2,2,6,1));
        searchDesignFormBuilder.addLabel(BTrek.getRBString("DDBDesignCode"), cc.xy(2,4));
        searchDesignFormBuilder.add(searchDesignTxt, cc.xy(4,4));
        searchDesignFormBuilder.add(searchDesignButton, cc.xy(6,4));


        // ---- create hanger detail selection panel --------
        FormLayout hangerForm = new FormLayout("10dlu, R:P, 2dlu, 80dlu, 8dlu, "+
                                               "R:P, 2dlu, 66dlu, 1dlu, F:14dlu, 8dlu,"+
                                               "R:P, 2dlu, 80dlu, 10dlu",
                                               "2dlu, P, 2dlu, F:P, 2dlu, P, 2dlu, F:P, 2dlu, P, 8dlu");

        PanelBuilder hangerFormBuilder = new PanelBuilder(hangerForm);

        hangerFormBuilder.addSeparator(BTrek.getRBString("CHCardInfo"), cc.xywh(2,2,13,1));
        hangerFormBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,4));
        hangerFormBuilder.add(MONoCB, cc.xy(4,4));

        hangerFormBuilder.addLabel(BTrek.getRBString("CSDBColor"), cc.xy(6,4));
        hangerFormBuilder.add(colorCB, cc.xy(8,4));
        hangerFormBuilder.add(RGBL, cc.xy(10,4));

        hangerFormBuilder.addLabel(BTrek.getRBString("CSDBSize"), cc.xy(12,4));
        hangerFormBuilder.add(sizeCB, cc.xy(14,4));

        hangerFormBuilder.addLabel(BTrek.getRBString("MODesign"), cc.xy(2,6));
        hangerFormBuilder.add(designTxt, cc.xy(4,6));

		hangerFormBuilder.addLabel(BTrek.getRBString("CHCardTicketNum"), cc.xy(6,6));
		hangerFormBuilder.add(TicketNoCB, cc.xywh(8,6,3,1));

		hangerFormBuilder.addLabel(BTrek.getRBString("CHCardTicketPcsCnt"), cc.xy(12,6));
		hangerFormBuilder.add(TicketPcsTxt, cc.xy(14,6));

        hangerFormBuilder.addLabel(BTrek.getRBString("MOCOPartDesc"), cc.xy(2,8));
        hangerFormBuilder.add(matPartCB, cc.xy(4,8));

        hangerFormBuilder.addLabel(BTrek.getRBString("MOCOMatColor"), cc.xy(6,8));
        hangerFormBuilder.add(matColorTxt, cc.xy(8,8));
        hangerFormBuilder.add(matRGBL, cc.xy(10,8));

        hangerFormBuilder.addLabel(BTrek.getRBString("MOCOSubPDesc"), cc.xy(12,8));
        hangerFormBuilder.add(matSubPartCB, cc.xy(14,8));

        hangerFormBuilder.addLabel(BTrek.getRBString("MOCONoS"), cc.xy(2,10));
        hangerFormBuilder.add(cutLotCB, cc.xy(4,10));

        hangerFormBuilder.addLabel(BTrek.getRBString("MOCOMatLotS"), cc.xy(6,10));
        hangerFormBuilder.add(matLotTxt, cc.xywh(8,10,3,1));

        hangerFormBuilder.addLabel(BTrek.getRBString("CHCardPcsCntL"), cc.xy(12,10));
        hangerFormBuilder.add(qtyTxt, cc.xy(14,10));

        // --- create side panel --------------
        FormLayout sideForm = new FormLayout("5dlu, R:P, 2dlu, F:40dlu:G,5dlu",
                                             "5dlu, P, 5dlu, P, 30dlu:G, "+
                                             "P, 2dlu, P, 5dlu, P, 5dlu, "+ //individual reg
                                             "P, 5dlu");


        JPanel clearButtonBar = ButtonBarFactory.buildLeftAlignedBar(clearButton);
        //regNCloseButtonBar.setBorder(new EmptyBorder(10,10,10,10));
        JPanel cfmNCancelButtonBar = ButtonBarFactory.buildLeftAlignedBar(confirmButton, cancelButton);
        //regNCloseButtonBar.setBorder(new EmptyBorder(10,10,10,10));
        JPanel TicketRegButtonBar = ButtonBarFactory.buildLeftAlignedBar(TicketRegButton);

        JPanel idvRegButtonBar = ButtonBarFactory.buildLeftAlignedBar(idvRegButton);
        JPanel doneButtonBar = ButtonBarFactory.buildLeftAlignedBar(doneButton);

        JPanel closeButtonBar = ButtonBarFactory.buildRightAlignedBar(closeButton);

        //cfmNCancelButtonBar.setBorder(new EmptyBorder(10,10,10,10));

        PanelBuilder sideFormBuilder = new PanelBuilder(sideForm);
        sideFormBuilder.addLabel(BTrek.getRBString("CHCardHangerCnt"), cc.xy(2,2));
        sideFormBuilder.add(hangerRegCntTxt, cc.xy(4,2));
        sideFormBuilder.addLabel(BTrek.getRBString("CHCardPcsCntLoaded"), cc.xy(2,4));
        sideFormBuilder.add(pcsRegCntTxt, cc.xy(4,4));
        
        sideFormBuilder.addSeparator(BTrek.getRBString("CHCardIdvRegButton"), cc.xywh(2,6,3,1));
        sideFormBuilder.add(idvRegButtonBar, cc.xywh(2,8,3,1));
        sideFormBuilder.add(doneButtonBar, cc.xywh(2,10,3,1));

        sideFormBuilder.add(closeButtonBar, cc.xywh(2,12,3,1));

        // --- combine all the panel --------------
        Container contentPane = CreateHangerCardFrame.getContentPane();

        FormLayout framePaneForm = new FormLayout("F:P:G,P","P, P, P, F:P:G");
        PanelBuilder framePaneBuilder = new PanelBuilder(framePaneForm);

        framePaneBuilder.add(MOSearchBuilder.getPanel(), cc.xywh(1,1,2,1));
        framePaneBuilder.add(searchDesignFormBuilder.getPanel(), cc.xywh(1,2,2,1));
        framePaneBuilder.add(hangerFormBuilder.getPanel(), cc.xywh(1,3,2,1));
        framePaneBuilder.add(hangerListSclPane, cc.xy(1,4));
        framePaneBuilder.add(sideFormBuilder.getPanel(), cc.xy(2,4));
		//framePaneBuilder.getPanel().setBorder(new LineBorder(Color.BLACK));

        contentPane.add(framePaneBuilder.getPanel(), BorderLayout.CENTER);
    }



    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if(source == closeButton){
            closeFrame();
        }
        else if(source == refreshMOButton){
            retrieveAll();
        }
        else if(source == MOSearchCB){
            MORadioButton1.setSelected(true);
            retrieveAll();

        }
        else if(source == MONoCB){
            //display corresponding design
            int selIndex = MONoCB.getSelectedIndex();
            if(selIndex >= 0){
                designTxt.setText(DesignVec.elementAt(selIndex).toString());
                MONoChange();
            }
        }
        else if(source == TicketNoCB){
        	retrieveTicketPcs();        	
        }
        else if(source == colorCB){
            try{
                int selIndex = colorCB.getSelectedIndex();
                if(selIndex >= 0){
                    //refresh color RGB
                    RGBL.setBackground(new Color(Integer.parseInt(MOColorRGBVec.elementAt(selIndex).toString())));

                    //refresh matColor and mat RGB
                    Vector selRowVec = (Vector)MatColorVec.elementAt(selIndex);
                    matColorTxt.setText(selRowVec.elementAt(0).toString());
                    matRGBL.setBackground(new Color(Integer.parseInt(selRowVec.elementAt(1).toString())));
                }
            } catch (Exception ex){
                System.out.println(ex);
            }
        }
        else if(source == cutLotCB){
            int selIndex = cutLotCB.getSelectedIndex();
            if(selIndex >= 0){
                matLotTxt.setText(MatLotVec.elementAt(selIndex).toString());
            }
            else{
                matLotTxt.setText("");
            }
        }
        else if(source == matPartCB){
            MatPartChange();
        }
        else if(source == TicketRegButton){
            setTicketRegButtonsEnable(true);
        }
        else if(source == confirmButton){
            hangerListTM.removeAllRows();
            setTicketRegButtonsEnable(false);
            hangerListTable.updateUI();
            hangerRegCntTxt.setText("");
            pcsRegCntTxt.setText("");
        }
        else if(source == cancelButton){
            hangerListTM.removeAllRows();
            setTicketRegButtonsEnable(false);
            hangerListTable.updateUI();
            hangerRegCntTxt.setText("");
            pcsRegCntTxt.setText("");

        }
        else if(source == clearButton){
            clearSelectedEntries();
        }
        else if(source == idvRegButton){
            setIdvRegButtonsEnable(true);
        }
        else if(source == doneButton){
        	insertTicketReg(); //insert group registration information
            hangerListTM.removeAllRows();
            setIdvRegButtonsEnable(false);
            hangerListTable.updateUI();
            hangerRegCntTxt.setText("");
			pcsRegCntTxt.setText("");
        }
  		else if (source == searchDesignTxt || source == searchDesignButton){
  			
  			try{
	  			String searchDesignStr = searchDesignTxt.getText().trim() + "%";
	  			
			    psMOSelByDesignQuery.setDate(1, MOStartDate);
	            psMOSelByDesignQuery.setDate(2, MOEndDate);
	            psMOSelByDesignQuery.setString(3, searchDesignStr);
	            Vector MOSelVec = BTrek.getDB().preQueryToVector(psMOSelByDesignQuery);
	
	            //System.out.println("retri the actual MO list");
	
	            if(MOSelVec == null){
	                MOSelVec = new Vector();
	            }
	
	            MOVec.clear();
	            DesignVec.clear();
	
	            //store the MONo and Design in separate vector for future reference
	            for(int i=0; i < MOSelVec.size(); i++){
	                MOVec.add(((Vector)MOSelVec.elementAt(i)).elementAt(0));
	                DesignVec.add(((Vector)MOSelVec.elementAt(i)).elementAt(1));
	            }
	
	            MOSelVec.clear();
	            MOSelVec = null; //clear the MOSelVec after used
	
	            DefaultComboBoxModel MOModel = new DefaultComboBoxModel(MOVec);
	            MONoCB.setModel(MOModel);
	            
	            
	            //activate change to call MONoChange listener
        		if(MONoCB.getItemCount() > 0){
	            	MONoCB.setSelectedIndex(0);
    		    }


		    } catch (SQLException sqle) {
		        try{
		            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
		            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
		        } catch (Exception ex){
		            JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
		        }
		
		    } catch (Exception ex2){
		        JOptionPane.showMessageDialog(CreateHangerCardFrame, "Error: NewHangerCard: SearchDesign\n:"+ex2, BTrek.getRBString("Message"), 1);
		    }
		}
    }

    private void clearSelectedEntries(){
        int[] selectedRows = hangerListTable.getSelectedRows();

        int deleteCnt = 0;

        for(int i=0; i < selectedRows.length; i++){
           int actualDelIndex =  selectedRows[i] - deleteCnt;
           hangerListTM.removeRow(actualDelIndex);
           deleteCnt++;
        }
        hangerListTM.resetIndex(0);
        hangerRegCntTxt.setText(String.valueOf(hangerListTable.getRowCount()));
    }

    private void setIdvRegButtonsEnable(boolean edit){
        doneButton.setEnabled(edit);
        idvRegButton.setEnabled(!edit);
        TicketRegButton.setEnabled(!edit);

        refreshMOButton.setEnabled(!edit);
        MOSearchCB.setEnabled(!edit);
        MORadioButton1.setEnabled(!edit);
        MORadioButton2.setEnabled(!edit);
        MOStartDateDC.setEditable(!edit);
        MOEndDateDC.setEditable(!edit);
		TicketNoCB.setEnabled(!edit);        

        MONoCB.setEnabled(!edit);
        colorCB.setEnabled(!edit);
        sizeCB.setEnabled(!edit);
        matPartCB.setEnabled(!edit);
        matSubPartCB.setEnabled(!edit);
        cutLotCB.setEnabled(!edit);
    }

    private void setTicketRegButtonsEnable(boolean edit){
        confirmButton.setEnabled(edit);
        cancelButton.setEnabled(edit);
        clearButton.setEnabled(edit);
        TicketRegButton.setEnabled(!edit);
        idvRegButton.setEnabled(!edit);

        refreshMOButton.setEnabled(!edit);
        MOSearchCB.setEnabled(!edit);
        MORadioButton1.setEnabled(!edit);
        MORadioButton2.setEnabled(!edit);
        MOStartDateDC.setEditable(!edit);
        MOEndDateDC.setEditable(!edit);

        MONoCB.setEnabled(!edit);
        colorCB.setEnabled(!edit);
        sizeCB.setEnabled(!edit);
        matPartCB.setEnabled(!edit);
        matSubPartCB.setEnabled(!edit);
        cutLotCB.setEnabled(!edit);
    }

    private void retrieveAll(){
        //System.out.println("Retrieve All");
        retrieveMO();

        //activate change to call MONoChange listener
        if(MONoCB.getItemCount() > 0){
            MONoCB.setSelectedIndex(0);
        }

    }


    private void MONoChange(){
        //System.out.println("MONoChange");
		retrieveTicketNo();
        retrieveMatPart(); //get the first MatPart selected first before retrieving Color
        retrieveColor();
        retrieveSize();
        retrieveMatColor();
        retrieveMatSubPart();
        retrieveCutLot();

        //refresh RGBL & RGBMatL
        if(MOColorVec.size() > 0){
            colorCB.setSelectedIndex(0);
        }

        //refresh Material Lot
        if(CutLotVec.size() > 0){
            cutLotCB.setSelectedIndex(0);
        }
    }

    private void MatPartChange(){
        //System.out.println("MatPartChange");
        retrieveMatColor();
        retrieveMatSubPart();
        retrieveCutLot();

        //refresh the mat color selection
        try{
            int selIndex = colorCB.getSelectedIndex();

            //refresh color RGB
            RGBL.setBackground(new Color(Integer.parseInt(MOColorRGBVec.elementAt(selIndex).toString())));

            //refresh matColor and mat RGB
            Vector selRowVec = (Vector)MatColorVec.elementAt(selIndex);
            matColorTxt.setText(selRowVec.elementAt(0).toString());
            matRGBL.setBackground(new Color(Integer.parseInt(selRowVec.elementAt(1).toString())));

            //refresh matLot
            selIndex = cutLotCB.getSelectedIndex();
            if(selIndex >= 0){
                matLotTxt.setText(MatLotVec.elementAt(selIndex).toString());
            }
            else{
                matLotTxt.setText("");
            }

        } catch (Exception ex){
            System.out.println(ex);
        }

    }


    private void retrieveMO(){
        try{
            if(MORadioButton1.isSelected()){

                int selIndex = MOSearchCB.getSelectedIndex();
                //System.out.println("Inside retr MO and MOSearchCB is selected at: "+selIndex);

                GregorianCalendar curDate = new GregorianCalendar();
                MOEndDate.setTime(curDate.getTimeInMillis());

                switch (selIndex){
                case 0: curDate.add(Calendar.DAY_OF_MONTH, -30); break;
                case 1: curDate.add(Calendar.MONTH, -3);
                    curDate.set(Calendar.DAY_OF_MONTH, 1);
                    break;
                case 2: curDate.add(Calendar.MONTH, -6);
                    curDate.set(Calendar.DAY_OF_MONTH, 1);
                    break;
                default: curDate.add(Calendar.DAY_OF_MONTH, -30); break;
                }
                //reset the time to the begining of the day for the start time
                curDate.set(Calendar.HOUR_OF_DAY, 0); //reset the time to 0:00
                curDate.set(Calendar.MINUTE, 0);
                MOStartDate.setTime(curDate.getTimeInMillis());
            }
            else{

                //System.out.println("Inside retr MO and data range is selected");

                if(MOStartDateDC.getDate() == null){
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("MOOpenErrNoStartDate"), BTrek.getRBString("Message"), 1);
                    return;
                }
                else if (MOEndDateDC.getDate() == null){
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("MOOpenErrNoEndDate"), BTrek.getRBString("Message"), 1);
                    return;
                }

                GregorianCalendar startDate = new GregorianCalendar();
                GregorianCalendar endDate = new GregorianCalendar();
                startDate.setTime(MOStartDateDC.getDate());
                endDate.setTime(MOEndDateDC.getDate());

                startDate.set(Calendar.HOUR_OF_DAY, 0); //reset the time to 0:00
                startDate.set(Calendar.MINUTE, 0);

                endDate.set(Calendar.HOUR_OF_DAY, 0); //reset the time to the next day at 0:00
                endDate.set(Calendar.MINUTE, 0);
                endDate.add(Calendar.DAY_OF_MONTH, +1);

                if(endDate.getTimeInMillis() < startDate.getTimeInMillis()){
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("MOOpenErrDateInvalid"), BTrek.getRBString("Message"), 1);
                    return;
                }
                MOStartDate.setTime(startDate.getTimeInMillis());
                MOEndDate.setTime(endDate.getTimeInMillis());
            }

            psMOSelQuery.setDate(1, MOStartDate);
            psMOSelQuery.setDate(2, MOEndDate);
            Vector MOSelVec = BTrek.getDB().preQueryToVector(psMOSelQuery);

            //System.out.println("retri the actual MO list");

            if(MOSelVec == null){
                MOSelVec = new Vector();
            }

            MOVec.clear();
            DesignVec.clear();

            //store the MONo and Design in separate vector for future reference
            for(int i=0; i < MOSelVec.size(); i++){
                MOVec.add(((Vector)MOSelVec.elementAt(i)).elementAt(0));
                DesignVec.add(((Vector)MOSelVec.elementAt(i)).elementAt(1));
            }

            MOSelVec.clear();
            MOSelVec = null; //clear the MOSelVec after used

            DefaultComboBoxModel MOModel = new DefaultComboBoxModel(MOVec);
            MONoCB.setModel(MOModel);


        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void retrieveColor(){
        try{
            if(MONoCB.getSelectedIndex() > -1){
                psColorSelQuery.setString(1, MONoCB.getSelectedItem().toString());
                Vector colorSelVec = BTrek.getDB().preQueryToVector(psColorSelQuery);

                //System.out.println("colorSelVec: "+colorSelVec);

                if(colorSelVec == null){
                    colorSelVec = new Vector();
                }

                MOColorVec.clear();
                MOColorRGBVec.clear();

                //store the MONo and Design in separate vector for future reference
                for(int i=0; i < colorSelVec.size(); i++){
                    MOColorVec.add(((Vector)colorSelVec.elementAt(i)).elementAt(0));
                    MOColorRGBVec.add(((Vector)colorSelVec.elementAt(i)).elementAt(1));
                }

                colorSelVec.clear();
                colorSelVec = null; //clear the colorSelVec after used
                DefaultComboBoxModel colorModel = new DefaultComboBoxModel(MOColorVec);
                colorCB.setModel(colorModel);


            }

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void retrieveSize(){
        try{
            if(MONoCB.getSelectedIndex() > -1){
                psSizeSelQuery.setString(1, MONoCB.getSelectedItem().toString());
                Vector sizeSelVec = BTrek.getDB().preQueryToVector(psSizeSelQuery);

                DefaultComboBoxModel sizeModel = new DefaultComboBoxModel(sizeSelVec);
                sizeCB.setModel(sizeModel);
            }

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void retrieveMatPart(){
        try{
            if(MONoCB.getSelectedIndex() > -1){
                psMatPartSelQuery.setString(1, MONoCB.getSelectedItem().toString());
                Vector matPartSelVec = BTrek.getDB().preQueryToVector(psMatPartSelQuery);

                DefaultComboBoxModel matPartModel = new DefaultComboBoxModel(matPartSelVec);
                matPartCB.setModel(matPartModel);

            }

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void retrieveMatSubPart(){
        try{
            if( (MONoCB.getSelectedIndex() > -1) &&
                    (matPartCB.getSelectedIndex() > -1) ){

                psMatSubPartSelQuery.setString(1, MONoCB.getSelectedItem().toString());
                psMatSubPartSelQuery.setInt(2, (matPartCB.getSelectedIndex()+1));
                Vector matSubPartSelVec = BTrek.getDB().preQueryToVector(psMatSubPartSelQuery);

                DefaultComboBoxModel matSubPartModel = new DefaultComboBoxModel(matSubPartSelVec);
                matSubPartCB.setModel(matSubPartModel);

            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void retrieveMatColor(){
        try{
            if( (MONoCB.getSelectedIndex() > -1) &&
                    (matPartCB.getSelectedIndex() > -1) ){

                psMatColorSelQuery.setString(1, MONoCB.getSelectedItem().toString());
                psMatColorSelQuery.setInt(2, (matPartCB.getSelectedIndex()+1));
                MatColorVec = null; // free the previous vector reference before used
                MatColorVec = BTrek.getDB().preQueryToVector(psMatColorSelQuery);
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void retrieveCutLot(){
        try{
            if( (MONoCB.getSelectedIndex() > -1) &&
                    (matPartCB.getSelectedIndex() > -1) ){

                psCutLotSelQuery.setString(1, MONoCB.getSelectedItem().toString());
                psCutLotSelQuery.setInt(2, (matPartCB.getSelectedIndex()+1));
                Vector CLVec = BTrek.getDB().preQueryToVector(psCutLotSelQuery);

                //System.out.println("CLVec: "+CLVec);
                if(CLVec == null){
                    CLVec = new Vector();
                }

                CutLotVec.clear();
                MatLotVec.clear();

                //store the MONo and Design in separate vector for future reference
                for(int i=0; i < CLVec.size(); i++){
                    CutLotVec.add(((Vector)CLVec.elementAt(i)).elementAt(0));
                    MatLotVec.add(((Vector)CLVec.elementAt(i)).elementAt(1));
                }

                CLVec.clear();
                CLVec = null; //clear the CLVec after used
                DefaultComboBoxModel cutLotModel = new DefaultComboBoxModel(CutLotVec);
                cutLotCB.setModel(cutLotModel);

                if(CutLotVec.size() == 0){
                    matLotTxt.setText("");
                }


            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

	private void retrieveTicketNo(){
		try{
            if(MONoCB.getSelectedIndex() > -1){
				psSelTicketNoQuery.setString(1,MONoCB.getSelectedItem().toString());
                Vector ticketNoVec = BTrek.getDB().preQueryToVector(psSelTicketNoQuery);
			
				DefaultComboBoxModel ticketNoModel = new DefaultComboBoxModel(ticketNoVec);
				TicketNoCB.setModel(ticketNoModel);
				
				if(ticketNoVec.size() == 0){
					TicketPcsTxt.setText("0");
				}
				else{
					retrieveTicketPcs();
				}
			}
			
		} catch (Exception ex){
			JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
		}				
	}

	

	private void retrieveTicketPcs(){
		try{
            if(TicketNoCB.getSelectedIndex() > -1){
				psSelTicketPcsQuery.setString(1,MONoCB.getSelectedItem().toString());
            	psSelTicketPcsQuery.setString(2,TicketNoCB.getSelectedItem().toString());
                Vector ticketPcsVec = BTrek.getDB().preQueryToVector(psSelTicketPcsQuery);
			
				if(ticketPcsVec.size() == 0){
					TicketPcsTxt.setText("0");
				}
				else{
					TicketPcsTxt.setText(ticketPcsVec.elementAt(0).toString());
				}
			}
			
		} catch (Exception ex){
			JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
		}				
	}

	

    private void idvRegAction(String RFID_cardNo){
        boolean addFlag = false;

        //prompt to tap the Hanger to register
        try{

            if(!chkInputValidity()){
                return;
            }

            //insert the hander ID into the table before registering it

            String hangerIDValue = SMCUtility.displayRFIDNo(RFID_cardNo);
            //String hangerIDValue = RFID_cardNo;
            //search if the entry exists. If not, insert into the table
            boolean FoundFlag = false;
            for(int i=0; i < hangerListTable.getRowCount(); i++){
                String curHangerID = hangerListTable.getValueAt(i,1).toString();
                if(curHangerID.equals(hangerIDValue)){
                    FoundFlag = true;
                    break;
                }
            }

            if(FoundFlag){
                //if the hanger ID exists, quit
                //JOptionPane.showMessageDialog(CreateHangerCardFrame, "This Hanger ID has already registered");
                return;
            }


			String MONoValue = MONoCB.getSelectedItem().toString();			

            //delete any old record
            psDelOpListQuery.setString(1,MONoValue);
            psDelOpListQuery.setString(2, RFID_cardNo);

            psDelHangerSeqQuery.setString(1, MONoValue);
            psDelHangerSeqQuery.setString(2, RFID_cardNo);

            psDelHangerQuery.setString(1, RFID_cardNo);
            //create new record -----------------------------------

            //retrieve the largest Bundle No
            psLargestHangerNoQuery.setString(1, MONoCB.getSelectedItem().toString());
            Vector MAXNoVec = BTrek.getDB().preQueryToVector(psLargestHangerNoQuery);

            //System.out.println("find Max bundle Number under MONo: "+MONoCB.getSelectedItem().toString());
            //System.out.println("MAXNoVec: "+MAXNoVec);

            int maxNo = 0;

            if(MAXNoVec.elementAt(0) != null){
                maxNo = Integer.parseInt(MAXNoVec.elementAt(0).toString());
            }

            maxNo++; //increase BundleNo by one

			//System.out.println("New MaxSize:"+maxNo);

            //create new record in Bundle Table
            psRegHangerQuery.setString(1, RFID_cardNo);
            psRegHangerQuery.setInt(2, maxNo);
            psRegHangerQuery.setInt(3, Integer.parseInt(qtyTxt.getText()));
            psRegHangerQuery.setString(4, MONoValue);
            psRegHangerQuery.setString(5, colorCB.getSelectedItem().toString());
            psRegHangerQuery.setString(6, sizeCB.getSelectedItem().toString());
            psRegHangerQuery.setInt(7,(matPartCB.getSelectedIndex()+1));
            psRegHangerQuery.setString(8, matPartCB.getSelectedItem().toString());
            psRegHangerQuery.setInt(9, matPartCB.getItemCount());

            psRegHangerQuery.setString(10, cutLotCB.getEditor().getItem().toString());
            psRegHangerQuery.setInt(11, (matSubPartCB.getSelectedIndex()+1));
            psRegHangerQuery.setString(12, matSubPartCB.getSelectedItem().toString());
            psRegHangerQuery.setInt(13, matSubPartCB.getItemCount());
            psRegHangerQuery.setString(14, matLotTxt.getText());

            psRegHangerQuery.setString(15, matColorTxt.getText());
            psRegHangerQuery.setString(16, designTxt.getText());			
            psRegHangerQuery.setDate(17, new java.sql.Date(System.currentTimeMillis()));


			//update the MAXBundleNo in the MO table
			psUpdMaxBundleNoQuery.setString(1,MONoValue);

            BTrek.getDB().preQueryToUpdateDB(psDelOpListQuery);
            //System.out.println("After DelOpList");
            BTrek.getDB().preQueryToUpdateDB(psDelHangerSeqQuery);
            //System.out.println("After DelHangerSeq");
            BTrek.getDB().preQueryToUpdateDB(psDelHangerQuery);
            //System.out.println("After DelHanger");
            BTrek.getDB().preQueryToUpdateDB(psRegHangerQuery);
            //System.out.println("After RegHanger");
            BTrek.getDB().preQueryToUpdateDB(psUpdMaxBundleNoQuery);
            //System.out.println("UpdateMaxBundleNo");            

			psSelCurBundleInfo.setString(1, RFID_cardNo);
			Vector curBundleInfoVec = BTrek.getDB().preQueryToVector(psSelCurBundleInfo);
			
			//after creating - double check
			if(curBundleInfoVec.size() > 0){
				Vector curRow = (Vector)curBundleInfoVec.elementAt(0);
								
				String curMONo = curRow.elementAt(1).toString();
				int curBundleNo = Integer.parseInt(curRow.elementAt(5).toString());
				
				if((curMONo.equals(MONoCB.getSelectedItem().toString())) && 
				   (curBundleNo == maxNo)){ //add the correctly recorded value into the table
				
					System.out.println("Loaded New Bundle:"+
					" BundleID:"+curRow.elementAt(0)+
					" MONo:"+curRow.elementAt(1)+
					" DesignCode:"+curRow.elementAt(2)+
					" Color:"+curRow.elementAt(3)+
					" Size:"+curRow.elementAt(4)+
					" BundleNo:"+curRow.elementAt(5)+
					" PPB:"+curRow.elementAt(6)+
					" LoadTime:"+curRow.elementAt(7));

					
					Vector newRowData = new Vector();
                	newRowData.add(new Integer(hangerListTable.getRowCount()+1));
                	newRowData.add(hangerIDValue);
                	newRowData.add(qtyTxt.getText());

                	//set the loaded ticket
                	hangerListTM.addRow(newRowData);
                	hangerRegCntTxt.setText(String.valueOf(hangerListTable.getRowCount()));
                	
                	//set the loaded pcs
                	int pcsRegCntValue = 0;
                	for(int i=0; i < hangerListTable.getRowCount();i++){
						pcsRegCntValue += Integer.parseInt(hangerListTable.getValueAt(i,2).toString());
                	}
	               	pcsRegCntTxt.setText(String.valueOf(pcsRegCntValue));

                	addFlag = true;
                	
 
				}
				else{ 
					JOptionPane.showMessageDialog(CreateHangerCardFrame,  BTrek.getRBString("errLoading"), BTrek.getRBString("Message"), 1);
					System.out.println("Error loading new hanger ["+MONoValue+"]!!");					
				}
				
			} 
			else {
				JOptionPane.showMessageDialog(CreateHangerCardFrame, BTrek.getRBString("errLoading"), BTrek.getRBString("Message"), 1);
				System.out.println("Error2 loading new hanger ["+MONoValue+"]!!");	
			}

        } catch (NumberFormatException numErr){ 
            JOptionPane.showMessageDialog(CreateHangerCardFrame,  BTrek.getRBString("errNumber"), BTrek.getRBString("Message"), 1);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
            if(addFlag){
                hangerListTM.removeLastRow();
            }

        } catch (Exception ex2){
            JOptionPane.showMessageDialog(CreateHangerCardFrame, "NewHangerCard: idvRegAction()\n:"+ex2, BTrek.getRBString("Message"), 1);
            if(addFlag){
                hangerListTM.removeLastRow();
            }
        }
    }


	//store the recorded TicketNo and its information in the loadhanger table
	private void insertTicketReg(){
		
		try{
			
			//calculate number of piece loaded
			int totalPieceLoaded = 0;
			
			int rowCount = hangerListTable.getRowCount();
			
			if(rowCount > 0){ //start the registration is there is hanger to register.
				String MONoValue = MONoCB.getSelectedItem().toString();
	
				for(int i=0; i < rowCount; i++){
					totalPieceLoaded += Integer.parseInt(hangerListTable.getValueAt(i,2).toString());
				}
							
		        //add the hanger loaded into the loadHanger table
		     	psInsNewHangerLoadQuery.setString(1, BTrek.getProductionLine()); //ProdLine
		    	psInsNewHangerLoadQuery.setDate(2, BTrek.getWorkShift().getCurWkDate()); //CurWkDate
		    	psInsNewHangerLoadQuery.setString(3, MONoValue); //MONo
		    	psInsNewHangerLoadQuery.setString(4, designTxt.getText()); //DesignCode
		    	psInsNewHangerLoadQuery.setString(5, colorCB.getSelectedItem().toString()); //Color
				psInsNewHangerLoadQuery.setString(6, sizeCB.getSelectedItem().toString()); //Size		            	
		    	psInsNewHangerLoadQuery.setInt(7, totalPieceLoaded); //PieceCnt
		    	psInsNewHangerLoadQuery.setDate(8, new java.sql.Date(System.currentTimeMillis())); //LoadTime
		    	psInsNewHangerLoadQuery.setInt(9, Integer.parseInt(TicketNoCB.getEditor().getItem().toString())); //TicketNo
		    	psInsNewHangerLoadQuery.setInt(10, Integer.parseInt(TicketPcsTxt.getText())); //TicketPcsTxt
		    	
		    	
		    	BTrek.getDB().preQueryToUpdateDB(psInsNewHangerLoadQuery);
			} 
        } catch (NumberFormatException numErr){
            JOptionPane.showMessageDialog(CreateHangerCardFrame, BTrek.getRBString("errNumber "), BTrek.getRBString("Message"), 1);		            	
		} catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }

        } catch (Exception ex2){
            JOptionPane.showMessageDialog(CreateHangerCardFrame, "NewHangerCard: insertTicketReg()\n:"+ex2, BTrek.getRBString("Message"), 1);
        }
					
	}

    private boolean chkInputValidity(){
        SMCUtility.checkNumeric(qtyTxt); //resolve number format

        if(MONoCB.getSelectedIndex() < 0){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("MOErrNoMONum"), BTrek.getRBString("Message"), 1);
            return false;
        }
//        else if(cutLotCB.getSelectedIndex() < 0){
//            JOptionPane.showMessageDialog(null,BTrek.getRBString("MOCOErrNoCONo"));
//            return false;
//        }
        else if(qtyTxt.getText().trim().equals("")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("CHCardQtyErr"), BTrek.getRBString("Message"), 1);
            return false;
        }
        else if(qtyTxt.getText().trim().equals("0")){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("CHCardQtyZeroErr"), BTrek.getRBString("Message"), 1);
            return false;
        }

		try{
			Integer.parseInt(qtyTxt.getText().trim());
        } catch (NumberFormatException numErr){
            JOptionPane.showMessageDialog(CreateHangerCardFrame, BTrek.getRBString("errNumberQty"), BTrek.getRBString("Message"), 1);		            	
			return false;
        }

		try{
			Integer.parseInt(TicketNoCB.getEditor().getItem().toString());
        } catch (NumberFormatException numErr){ 
            JOptionPane.showMessageDialog(CreateHangerCardFrame, BTrek.getRBString("errNumberTckNo"), BTrek.getRBString("Message"), 1);		            	
			return false;
        }

        return true;
    }

    public void showFrame() {
    	searchDesignTxt.setText("");
        setVisible(true);
        retrieveAll();

		//if qty in the hanger is empty, set to default at 1
		if(qtyTxt.getText().trim().equals("")){
			qtyTxt.setText("1");
		}
		
 		
		//restore the last selection
		
		if(LastMONo != null)
			MONoCB.setSelectedItem(LastMONo);
		if(LastColor != null)
	    	colorCB.setSelectedItem(LastColor);
	    if(LastSize != null) 
			sizeCB.setSelectedItem(LastSize);
		if(LastMPart != null)
	        matPartCB.setSelectedItem(LastMPart);
	    if(LastMSub != null)    
	        matSubPartCB.setSelectedItem(LastMSub);
		if(LastCutLot != null)
	        cutLotCB.setSelectedItem(LastCutLot);
	    

//        //open COM Port connection to read RFID card
//        try {
//            if(!BTrek.getSerialConnection().isOpen()){
//                BTrek.getSerialConnection().openConnection();
//            }
//        } catch (Exception e) {
//            //JOptionPane.showMessageDialog(null,"BundleReg: showFrame() -- open COM connection\n"+e);
//            return;
//        }

    }

    private void closeFrame(){

		String confirmTxt = BTrek.getRBString("ExitConfirmTitle");
        String confirmTitle = BTrek.getRBString("ExitConfirmTitle");
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;

        int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                            optionType, msgType);
        if(selectedValue == 0){
	
			//check if the registration is completed
			// if not - complete the registration
			if(doneButton.isEnabled()){
				doneButton.doClick();
			}
	
	        setVisible(false);
	        
	        LastMONo = MONoCB.getSelectedItem();
	        LastColor = colorCB.getSelectedItem(); 
	        LastSize = sizeCB.getSelectedItem();
	        LastMPart = matPartCB.getSelectedItem();
	        LastMSub = matSubPartCB.getSelectedItem();
	        LastCutLot = cutLotCB.getSelectedItem();
	        
	        dispose();
	        
            //close COM Port connection to stop reading RFID card
//		    try {
///		        BTrek.getSerialConnection().closeConnection();
//		    } catch (Exception e) {
//		        //JOptionPane.showMessageDialog(null,"BundleReg: closeFrame -- close COM connection()\n"+e);
//		        return;
//		    }

	    }
	}
	
    public void RFIDIn(String RFID_cardNo){
    	if(doneButton.isEnabled()){
    		
    		//check if the card is a valid number. If invalid, skip
    		if(RFID_cardNo.equals("00000000")){
    			System.out.println("RFID read error!: ID found to be '00000000'!");
    		}
			else{
				if(chkFrame.getTmpID() == null){
					chkFrame.setTmpID(RFID_cardNo);
					chkFrame.showFrame();
				}
				else{
					//check if the bundleIDTmp is the same as the 2nd read
					if(chkFrame.getTmpID().equals(RFID_cardNo)){
			    		chkFrame.closeFrame();
			    		idvRegAction(RFID_cardNo); //if so, register the card	
					}
					else{
						chkFrame.setTmpID(RFID_cardNo);
						chkFrame.showFrame();
					}
				}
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
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }


}

class CheckHangerCardFrame extends JDialog 
	implements ActionListener, WindowListener {
	
	String tmpID;
	JButton closeButton;
	CreateHangerCard parentFrame;
	
	public CheckHangerCardFrame(CreateHangerCard pF){
        //super(BTrek.getMainFrame(),"");
        super(pF,"");
		parentFrame = pF;

		this.addWindowListener(this);
		tmpID = null;
		closeButton = new JButton("CloseButton");
		closeButton.addActionListener(this);
		
		FormLayout checkForm = new FormLayout("10dlu,R:P,10dlu","10dlu,P,4dlu,P,10dlu");
        PanelBuilder checkBuilder = new PanelBuilder(checkForm);
        CellConstraints cc = new CellConstraints();

        checkBuilder.addLabel(BTrek.getRBString("CNBunSecondTapMsg"), cc.xy(2,2));
        checkBuilder.add(closeButton, cc.xy(2,4));
        
        this.getContentPane().add(checkBuilder.getPanel());

        pack();

        setResizable(false);
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth);
        int startY = 0;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
        
	}
	
	/**********************
	 * action listener
	 **********************/
	
	public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if(source == closeButton){
            closeFrame();
        }
        
    }
    
    public void showFrame(){
    	this.setVisible(true);    	
    	this.toFront();
		parentFrame.toFront();
    }
    
    public void closeFrame(){
    	tmpID = null;   //clear the tmpID
    	this.setVisible(false); //close
 		parentFrame.toFront();
    }
    
    public String getTmpID(){
    	return tmpID;
    }
    
    public void setTmpID(String id){
    	tmpID = id;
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
                Logger.getLogger(CheckHangerCardFrame.class.getName()).log(Level.SEVERE, null, ex);
            }
               
            setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }


}

