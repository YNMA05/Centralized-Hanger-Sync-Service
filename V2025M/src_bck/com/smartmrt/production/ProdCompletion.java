// $Id: ProdCompletion.java,v 1.4 2006/01/19 00:56:06 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 11, 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software
 *********************************************************/
package com.smartmrt.production;
  
import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.sql.*;  //import all the JDBC classes
import java.util.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;

public class ProdCompletion extends JPanel
            implements ActionListener, ListSelectionListener, MouseListener
{
    // ----------- global variables --------
    JPanel ProdPanel;
    SimpleInternalFrame ProdFrame;

    ToolBarButton exitIconButton;
    JButton setSelectionButton, clearSelectionButton, confirmButton, closeButton;

    JToggleButton viewAllIconButton, viewMOIconButton;
    Vector prodDataVec;              //store all the production (list each ProdID)
    Vector prodMOVec = new Vector(); //store the prodMO only

    static String COMBINE_STR_VALUE = " - ";

    JTable ProdTable;
    JScrollPane ProdTableSclPane;

    JTextField searchDesignTxt;
    JButton searchDesignButton;

    MyTableModel currentTableModel;

    Vector colNameVec;

    static int tableWidth = 600;
    static int tableHeight = 400;

    int VIEW_OPTION_COLUMN = 12;

//    static String prodSelQuery = "SELECT P.MONo, M.DesignNo, "+
//                                 "P.DesignColor, C.RGB, P.DesignSize, MQ.OrderQtty, "+
//                                 "CAST(M.ShipmentDate as DATETIME), M.ShippingDest, "+
//                                 "CAST(P.StartDate as DATETIME) FROM "+
//                                 "Production P, MO M, MOQuantity MQ, MOColor MC, MOSize MS, Color_DB C "+
//                                 "WHERE P.MONo=M.MONo AND "+
//                                 "P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor AND P.DesignSize=MQ.Sizes AND "+
//                                 "P.DesignColor=C.Color AND "+
//                                 "MC.MONo=P.MONo AND MC.DesignColor=P.DesignColor AND "+
//                                 "MS.MONo=P.MONo AND MS.Sizes=P.DesignSize AND "+
//                                 "P.STATUS != 'COMP'"+
//                                 "ORDER BY M.DesignNo, P.MONo, MC.SeqNo, MS.SeqNo";
    
      static String prodSelQuery = "  SELECT P.MONo, P.DESIGNCODE, P.DesignColor, C.RGB, P.ARTICLESIZE,P.SETID, P.SETSIZE, P.DESIGNID,MQ.OrderQtty,\n" +
                                " CAST(M.ShipmentDate as DATETIME), M.ShippingDest, CAST(P.StartDate as DATETIME)\n" +
                                "  FROM Production P, MO M, MOQuantity MQ, Color_DB C WHERE \n" +
                                "  P.MONo=M.MONo AND P.MONo=MQ.MONo AND P.DesignColor=MQ.DesignColor \n" +
                                "  AND P.DesignSize=MQ.Sizes AND P.DesignColor=C.Color \n" +
                                "  AND P.STATUS != 'COMP'ORDER BY M.DesignNo, P.MONo,MQ.SEQNO";

    static String prodStatusUpdateQuery = "UPDATE ONLINE_GLOBALDB.dbo.Production SET Status='COMP' WHERE ProdID=?";
    static String prodIncompleteCntQuery = "SELECT COUNT(Status) FROM Production "+
                                           "WHERE MONo=? AND Status != 'COMP'";
    static String MOStatusUpdateQuery = "UPDATE ONLINE_GLOBALDB.dbo.MO SET Status='COMP' WHERE MONo=?";
    
    static String delStationAssignQuery = "DELETE FROM StationAssign WHERE ProdLine=? AND ProdID=?";
    
    static String selCurLoading = "SELECT TOP 1(CURLOADING) FROM STATIONASSIGN WHERE PRODID LIKE ? ORDER BY SEQNO";
    static String selStationAssign = "SELECT STATIONID FROM STATIONASSIGN WHERE ProdLine=? AND ProdID=? and SEQNO=1"; 
    String updateStation = "Update station set ISASSIGNED='N',CURDESIGNCODE='',LOADSTATION='N',CUROPCODE='' where STATIONID=? and CURDESIGNCODE=?";
    
    static PreparedStatement psProdSelQuery;
    static PreparedStatement psProdStatusUpdateQuery;
    static PreparedStatement psProdIncompleteCntQuery;
    static PreparedStatement psMOStatusUpdateQuery;
    static PreparedStatement psDelStationAssignQuery;
    static PreparedStatement psSelCurLoading;
    static PreparedStatement psSelStationAssign;
    static PreparedStatement psUpdateStation;

    public ProdCompletion(){
        super(new BorderLayout());

        colNameVec = new Vector();
        colNameVec.add(BTrek.getRBString("TCMONo"));
        colNameVec.add(BTrek.getRBString("TCMODesign"));
        colNameVec.add(BTrek.getRBString("TDsnColor"));
        colNameVec.add(" ");
        //colNameVec.add(BTrek.getRBString("TCCSDBSize"));
        colNameVec.add(BTrek.getRBString("TArticleSize"));
        
        colNameVec.add(BTrek.getRBString("SDBCodeShort"));
        colNameVec.add(BTrek.getRBString("SsizeDBCodeShort"));
        colNameVec.add("Design ID");
        colNameVec.add(BTrek.getRBString("TCNPOrderQty"));
        colNameVec.add(BTrek.getRBString("TCMOShipDateS"));
        colNameVec.add(BTrek.getRBString("TCMOShipDestS"));
        colNameVec.add(BTrek.getRBString("TCPAProdDate"));
        colNameVec.add(BTrek.getRBString("TCPCTComplete"));

        initPreparedStatement();

        ProdPanel = this;
        createContent();
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psProdSelQuery = BTrek.getMasterDB().getPreStat(prodSelQuery);
            psProdStatusUpdateQuery = BTrek.getMasterDB().getPreStat(prodStatusUpdateQuery);
            psProdIncompleteCntQuery = BTrek.getMasterDB().getPreStat(prodIncompleteCntQuery);
            psMOStatusUpdateQuery = BTrek.getMasterDB().getPreStat(MOStatusUpdateQuery);
            psDelStationAssignQuery = BTrek.getDB().getPreStat(delStationAssignQuery);
            psSelCurLoading = BTrek.getDB().getPreStat(selCurLoading);
            psSelStationAssign= BTrek.getDB().getPreStat(selStationAssign);
            psUpdateStation=BTrek.getDB().getPreStat(updateStation);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent(){
        ProdFrame = new SimpleInternalFrame(BTrek.getRBString("PCTFrameTitle"));

        viewAllIconButton = new JToggleButton(BTrek.getRBString("ViewAllButton"));
        viewAllIconButton.addActionListener(this);
        viewAllIconButton.setToolTipText(BTrek.getRBString("ViewAllMsg"));
        viewAllIconButton.setMargin(new Insets(0,4,0,4));
        viewAllIconButton.setSelected(true);

        viewMOIconButton = new JToggleButton(BTrek.getRBString("ViewMOButton"));
        viewMOIconButton.addActionListener(this);
        viewMOIconButton.setToolTipText("<HTML>"+BTrek.getRBString("ViewMOMsg")+"</HTML>");
        viewMOIconButton.setMargin(new Insets(0,4,0,4));

        //create the toolbar for the ProdFrame
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);

        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("PCTClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted
        // ---- group the view button together ---
        ButtonGroup viewButtonGrp = new ButtonGroup();
        viewButtonGrp.add(viewAllIconButton);
	viewButtonGrp.add(viewMOIconButton);        

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(viewMOIconButton);
        buttonBuilder.addFixedNarrow(viewAllIconButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixedNarrow(exitIconButton);

        JToolBar ProdToolbar = new ExtToolBar("ProdToolBar");
        ProdToolbar.add(buttonBuilder.getPanel());

        ProdFrame.setToolBar(ProdToolbar);
        ProdFrame.setContent(createProdPanel());

        ProdPanel.add(ProdFrame, BorderLayout.CENTER);
    }

    private JPanel createProdPanel(){
        // ---- initialise button -----
        setSelectionButton = new JButton(BTrek.getRBString("SetSelButton"));
        setSelectionButton.addActionListener(this);

        clearSelectionButton = new JButton(BTrek.getRBString("ClearSelButton"));
        clearSelectionButton.addActionListener(this);

        confirmButton = new JButton(BTrek.getRBString("ConfirmButton"));
        confirmButton.addActionListener(this);

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);

        searchDesignTxt = new JTextField();
        searchDesignButton = new JButton(BTrek.getRBString("SearchButton"));

        searchDesignTxt.addActionListener(this);
        searchDesignButton.addActionListener(this);
        // ---- create Prod search and view panel --------
        FormLayout ProdDisplayForm = new FormLayout("8dlu, P, 10dlu,P,2dlu,60dlu,2dlu,P,5dlu:G, P, 4dlu, P, 8dlu",
                                     "3dlu, P, 3dlu");
        PanelBuilder ProdDisplayBuilder = new PanelBuilder(ProdDisplayForm);
        CellConstraints cc = new CellConstraints();

        ProdDisplayBuilder.addTitle(BTrek.getRBString("PCTDetailTitle"), cc.xy(2,2));
        ProdDisplayBuilder.addLabel(BTrek.getRBString("DDBDesignCode"), cc.xy(4,2));
        ProdDisplayBuilder.add(searchDesignTxt, cc.xy(6,2));
        ProdDisplayBuilder.add(searchDesignButton, cc.xy(8,2));
        ProdDisplayBuilder.add(setSelectionButton, cc.xy(10,2));
        ProdDisplayBuilder.add(clearSelectionButton, cc.xy(12,2));
        // ---- create table ----------
        ProdTable = new JTable();
        ListSelectionModel ProdLSM = ProdTable.getSelectionModel();
        ProdLSM.addListSelectionListener(this);
        ProdTable.addMouseListener(this);
        ProdTableSclPane = new JScrollPane(ProdTable);
        ProdTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        ProdTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        ProdTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                   Color.LIGHT_GRAY));
        ProdTableSclPane.getViewport().setBackground(Color.WHITE);
        // ---------- create button bar --------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(confirmButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addGridded(closeButton);
        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(8,8,8,8));
        // ----------- put table and button together ---------
        JPanel ProdPane = new JPanel(new BorderLayout());
        ProdPane.add(ProdDisplayBuilder.getPanel(), BorderLayout.NORTH);
        ProdPane.add(ProdTableSclPane, BorderLayout.CENTER);
        ProdPane.add(buttonBar, BorderLayout.SOUTH);

        return ProdPane;
    }

    public void retriveProdTable(){
	try{
            prodDataVec = BTrek.getMasterDB().preQueryToVector(psProdSelQuery);
            //retrive the total completed production
            int RGBValue = 0;

            for(int i=0; i < prodDataVec.size(); i++){
                Vector rowElement = (Vector)prodDataVec.elementAt(i);
                int RGBCol = 3;

                //replace the RGB with the color class
                RGBValue = Integer.parseInt(rowElement.elementAt(RGBCol).toString());
                Color newColor = new Color(RGBValue);
                rowElement.setElementAt(newColor,RGBCol);
                //add at last element the checkbox to set production completion
                rowElement.add(new Boolean(false));
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }catch (Exception ex2){
            JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
        }
	}

   public void displayProdMOTable(){
	//keep the first MONo found and clear the entry with duplicated MO
    	String prevMO = "";
    	int MOColIndex = 0;
    	int ColorColIndex = 2;
    	int ColorPalColIndex = 3;
    	int SizeColIndex = 4;
    	int OrderQtyColIndex = 5;
		
	prodMOVec.clear(); //clear vector to store default PID for each MO
    	
    	Vector orderQtyVec = new Vector();
    	int totalQty = 0;

    	try{
	        for(int i=0; i <  prodDataVec.size(); i++){
	            //System.out.println("<<<<<<<<< Reading Row: "+i);
		    Vector curRow = (Vector)prodDataVec.elementAt(i);
	            //if found not the same design, clear it from the table
	            if(curRow.elementAt(MOColIndex).toString().equals(prevMO)){
	                //calculate total sum of quantity
	                totalQty +=Integer.parseInt(curRow.elementAt(OrderQtyColIndex).toString()); 
	            }
	            else{
                            if(i > 0){
                                    //add the total qty to vector to be replaced later
                                    orderQtyVec.add(new Integer(totalQty));
                            }	                
                            //set new quantity when found first entry of the MO
                            totalQty = Integer.parseInt(curRow.elementAt(OrderQtyColIndex).toString()); 
				
                            //store the chosen MO into prodInfoVec for display
                            Vector newRow = new Vector();
                            for(int k=0; k < curRow.size(); k++){
                                    //System.out.println(curRow.elementAt(k));
                                    if(k==ColorColIndex || k==SizeColIndex){
                                            newRow.add(COMBINE_STR_VALUE);
                                    }
                                    else if(k==ColorPalColIndex){
                                            newRow.add(Color.WHITE);
                                    }
                                    else{
                                            newRow.add(curRow.elementAt(k));
                                    }						
                            }
                            prodMOVec.add(newRow);
	            }
				//store new prev MO value
			    prevMO = ((Vector)prodDataVec.elementAt(i)).elementAt(MOColIndex).toString();
	        }
		orderQtyVec.add(new Integer(totalQty));
	        //add totol quantity
	        for(int i=0; i <  prodMOVec.size(); i++){
	        	((Vector)prodMOVec.elementAt(i)).setElementAt(orderQtyVec.elementAt(i), OrderQtyColIndex);
	        }
    	} catch (Exception ex){
    		JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
    	}
  		//contruct table using this data containing only MONo
		contructTable(prodMOVec);
	}

    //creating all table after
    public void displayProdTable(){
    	//contruct table using all the prodID
    	contructTable(prodDataVec);		
	}    	

	//contruct the table
    public void contructTable(Vector prodInfoVec){
        try{
            currentTableModel = new MyTableModel(prodInfoVec, colNameVec);
            currentTableModel.setStartEditColumn(VIEW_OPTION_COLUMN);
            ProdTable.setModel(currentTableModel);
        }catch (Exception ex2){
            JOptionPane.showMessageDialog(null, ex2, BTrek.getRBString("Message"), 1);
        }
        ProdTable.getTableHeader().setReorderingAllowed(false);
        ProdTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        //find the alternate color change row position of the Table
        Vector altPosVec = new Vector();
        String curMOValue = "";
        String nextMOValue = "";
        int MOCol = 0;
        for(int i=0; i < ProdTable.getRowCount(); i++){
            curMOValue = ProdTable.getValueAt(i, MOCol).toString();
            if(i == (ProdTable.getRowCount()-1)){
                nextMOValue = "";
            }
            else{
                nextMOValue = ProdTable.getValueAt(i+1, MOCol).toString();
            }

            if(!curMOValue.equals(nextMOValue)){
                altPosVec.add(new Integer(i));
            }
        }
        Vector centerColVec = new Vector();
        centerColVec.add(new Integer(2));
        centerColVec.add(new Integer(4));
        centerColVec.add(new Integer(8));
        centerColVec.add(new Integer(9));
        centerColVec.add(new Integer(10));

        boolean RGBFlag = true;

        ProdTable.setDefaultRenderer(String.class,
                                     new ProdTableCompleteCellRenderer(altPosVec, centerColVec, ProdTable, RGBFlag));
        ProdTable.setDefaultRenderer(Integer.class,
                                     new ProdTableCompleteCellRenderer(altPosVec, centerColVec, ProdTable, RGBFlag));
        ProdTable.setDefaultRenderer(Color.class,
                                     new ProdTableCompleteCellRenderer(altPosVec, centerColVec, ProdTable, RGBFlag));
        ProdTable.setDefaultRenderer(Boolean.class,
                                     new ProdTableCompleteCellRenderer(altPosVec, centerColVec, ProdTable, RGBFlag));
        ProdTable.setDefaultRenderer(java.util.Date.class,
                                     new SMRTDateRenderer());

        //adjust the width
        int [] width = {100,100,90,40,90,90,90,90,90,95,100,95,70};

        TableColumn column = null;
        for(int i=0; i < ProdTable.getColumnCount(); i++){
            column = ProdTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(width[i]);
        }
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
            BTrek.removeContent(ProdPanel);
        }
        else if (source == confirmButton){
            confirmAction();
        }
        else if (source == clearSelectionButton){
            clearSelection();
        }
        else if (source == setSelectionButton){
            setSelection();
        }
        else if((source == searchDesignTxt) || (source == searchDesignButton)){
        	SMCUtility.searchTable(searchDesignTxt.getText().trim(), 1, ProdTableSclPane);
        }
        else if(source == viewAllIconButton){
        	displayProdTable();
        }
        else if(source == viewMOIconButton){
        	displayProdMOTable();
        }
    }

    private void confirmAction(){
        String MOValue="";
	    String confirmTxt = BTrek.getRBString("PCTCfmMsg");
	    String confirmTitle = BTrek.getRBString("UpdConfirmTitle");
	    int optionType = JOptionPane.YES_NO_OPTION;
	    int msgType = JOptionPane.WARNING_MESSAGE;
	
	    int selectedValue = JOptionPane.showConfirmDialog(null,
	                        confirmTxt,
	                        confirmTitle,
	                        optionType,
	                        msgType);
            
	    if(selectedValue == 0){
	        Vector updateMOListVec = new Vector(); //keep the list of MO being updated
	        boolean notFoundFlag = true;
	        try{
	            //update all the selected production
	            for(int i=0; i < ProdTable.getRowCount(); i++){
	                if(((Boolean)ProdTable.getValueAt(i,VIEW_OPTION_COLUMN)).booleanValue()){
	                	if(viewMOIconButton.isSelected()){
	                		//System.out.println("ViewMO Selected!");
			               	//get all the ProdID under this MO
			               	String selMO = ProdTable.getValueAt(i,0).toString();
			               	for(int k=0; k < prodDataVec.size(); k++){
			               		Vector eachRow = (Vector)prodDataVec.elementAt(k);
			               		String existMO = eachRow.elementAt(0).toString();
			               		if(selMO.equals(existMO)){				               				                            //ProdID = MONo + Color + Size
			                        String combinesize="";
                                                if(eachRow.elementAt(5).toString().equals("")&&eachRow.elementAt(6).toString().equals(""))
                                                    combinesize = eachRow.elementAt(4).toString();
                                                else
                                                    combinesize = eachRow.elementAt(5).toString()+eachRow.elementAt(6).toString()+eachRow.elementAt(4).toString()
                                                            +eachRow.elementAt(1).toString()+eachRow.elementAt(7).toString();
                                                String prodIDValue = eachRow.elementAt(0).toString()+
			                                             eachRow.elementAt(2).toString()+
			                                             combinesize;//eachRow.elementAt(4).toString();
			                      	if(!SelCurLoading(prodIDValue)){
                                                    JOptionPane.showMessageDialog(null, BTrek.getRBString("PCTcurLoading"), BTrek.getRBString("Message"), 1);
                                                    return; 
                                                } 
                                                
                                                psSelStationAssign.setString(1, BTrek.getProductionLine());
                                                psSelStationAssign.setString(2, prodIDValue);
                                                Vector getProdAssign = BTrek.getDB().preQueryToVector(psSelStationAssign);
                                                for(int j=0;j<getProdAssign.size();j++)
                                                {
                                                    String stationNo= getProdAssign.elementAt(j).toString();
                                                    psUpdateStation.setString(1, stationNo);
                                                    psUpdateStation.setString(2, prodIDValue);
                                                    BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                                                }
                                                
			                        psProdStatusUpdateQuery.setString(1, prodIDValue);
			                        BTrek.getMasterDB().preQueryToUpdateDB(psProdStatusUpdateQuery);
			                        //clear up the station assignment when set to complete
			                        psDelStationAssignQuery.setString(1, BTrek.getProductionLine());
			                        psDelStationAssignQuery.setString(2, prodIDValue);
			                        BTrek.getDB().preQueryToUpdateDB(psDelStationAssignQuery);
			               		}
			               	}
	                	}
	                	else
                                {  //view all ProdID, selected directly from table
	                        //ProdID = MONo + Color + Size
                                    String combinesize="";
                                    if(ProdTable.getValueAt(i,5).toString().equals("")&&ProdTable.getValueAt(i,6).toString().equals(""))
                                        combinesize = ProdTable.getValueAt(i,4).toString();
                                    else
                                        combinesize = ProdTable.getValueAt(i,5).toString()+ProdTable.getValueAt(i,6).toString()
                                                +ProdTable.getValueAt(i,4).toString()+ProdTable.getValueAt(i,1).toString()+ProdTable.getValueAt(i,7).toString();
                                               
	                        String prodIDValue = ProdTable.getValueAt(i,0).toString()+
	                                             ProdTable.getValueAt(i,2).toString()+
	                                             combinesize;//ProdTable.getValueAt(i,4).toString();
	                        if(!SelCurLoading(prodIDValue)){
                                    JOptionPane.showMessageDialog(null, BTrek.getRBString("PCTcurLoading"), BTrek.getRBString("Message"), 1);
                                    return;
                                }
                                psSelStationAssign.setString(1, BTrek.getProductionLine());
                                psSelStationAssign.setString(2, prodIDValue);
                                Vector getProdAssign = BTrek.getDB().preQueryToVector(psSelStationAssign);
                                for(int j=0;j<getProdAssign.size();j++)
                                {
                                    String stationNo= getProdAssign.elementAt(j).toString();
                                    psUpdateStation.setString(1, stationNo);
                                    psUpdateStation.setString(2, prodIDValue);
                                    BTrek.getDB().preQueryToUpdateDB(psUpdateStation);
                                }
                                
	                        psProdStatusUpdateQuery.setString(1, prodIDValue);
	                        BTrek.getMasterDB().preQueryToUpdateDB(psProdStatusUpdateQuery);
	                        //clear up the station assignment when set to complete
	                        psDelStationAssignQuery.setString(1, BTrek.getProductionLine());
	                        psDelStationAssignQuery.setString(2, prodIDValue);
	                        BTrek.getDB().preQueryToUpdateDB(psDelStationAssignQuery);
	                	}
	                    // store all the MOs that are being updated
	                    MOValue = ProdTable.getValueAt(i,0).toString();
	                    if(updateMOListVec.size() == 0)
                            {
	                        updateMOListVec.add(MOValue);
	                    }
	                    else
                            {
	                        //check if the MO is already added: if so ignore, else add to the vector
	                        for(int k=0; k < updateMOListVec.size(); k++){
	                            if(updateMOListVec.elementAt(k).toString().equals(MOValue)){
	                                notFoundFlag = false;
	                            }
	                        }
	                        if(notFoundFlag){
	                            updateMOListVec.add(MOValue);
	                        }
	                        else
                                {
	                            //reset the flag
	                            notFoundFlag = true;
	                        }
	                    }
	                }
	            }
	            //System.out.println("MO Update: "+updateMOListVec);
	            //check if all the production under the MONo is completed
	            // if so, set the MO status to complete
	            for(int m=0; m < updateMOListVec.size(); m++){
	                psProdIncompleteCntQuery.setString(1, updateMOListVec.elementAt(m).toString());
	                Vector inCompleteCntVec = BTrek.getMasterDB().preQueryToVector(psProdIncompleteCntQuery);
                        
                        //System.out.println("MO "+updateMOListVec.elementAt(m).toString()+
	                //                   " has number of imcomplete production => "+inCompleteCntVec);
	                //if found that all is completed, then set the new status for MO as complete
	                if(inCompleteCntVec.elementAt(0).toString().equals("0"))
                        {
	                    psMOStatusUpdateQuery.setString(1, updateMOListVec.elementAt(m).toString());
                            Connection conn = null;
                            conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
                            //Connecting to Remote Server Database
                            Statement stmt = conn.createStatement();
                            ResultSet rs =stmt.executeQuery("Select count(*) from MOQUANTITY where MONO='"+MOValue+"'");
                            int count=0;
                            while (rs.next())
                            {
                                count = rs.getInt(1);
                            }
                            rs =stmt.executeQuery("Select count(*) from PRODUCTION where MONO='"+MOValue+"' and STATUS='COMP'");
                            int count1=0;
                            while (rs.next())
                            {
                                count1 = rs.getInt(1);
                            }
                            if(count==count1)
                            {
                                BTrek.getMasterDB().preQueryToUpdateDB(psMOStatusUpdateQuery);
                            }                            
                        }                            
	            }
	        } 
                catch (SQLException sqle) 
                {
	            try
                    {
	                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
	                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
	            } 
                    catch (Exception ex)
                    {
	                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
	            }
	        }
	        //reset to refresh tables
                retriveProdTable();
                if(viewMOIconButton.isSelected()){
                  displayProdMOTable();
                }
                else{
                  displayProdTable();
                }
	    }
    }

   private void clearSelection(){
        for (int i=0; i < ProdTable.getRowCount(); i++){
            ProdTable.setValueAt(new Boolean(false),i,VIEW_OPTION_COLUMN);
        }
    }

   private void setSelection(){
        int [] selRow = ProdTable.getSelectedRows();
        for(int i=0; i < selRow.length; i++){
            ProdTable.setValueAt(new Boolean(true),selRow[i],VIEW_OPTION_COLUMN);
        }
    }
    private boolean SelCurLoading(String ProdId) throws SQLException{
        String loading = "";
        boolean curLoading = true;
        psSelCurLoading.setString(1, ProdId);
        ResultSet result= psSelCurLoading.executeQuery();
        while(result.next()){
            loading = result.getString("CURLOADING");
        }
        if(loading.equals("Y")){
            curLoading = false;
        }
        return curLoading;
    }
    /********************************************
     * ListSelectionListenter -- Prod Table
     *
     ********************************************/
    public void valueChanged(ListSelectionEvent le){
        int selectedRow;
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();

        if(le.getValueIsAdjusting()) 
        {
            return;
        }
        if(lsm.isSelectionEmpty()) 
        {
        }
        else 
        {
            //Display the selected row in the edit form
            selectedRow = ProdTable.getSelectedRow();
            //show the selected entry in the ProdSearchCB
            //searchProdCB.setSelectedItem(ProdTable.getValueAt(selectedRow,1));
        }
    }

    /********************************************
     * MouseListenter -- Prod Table
     *
     ********************************************/

    public void mouseClicked(MouseEvent e){
        Object source = e.getSource();
    }
    public void mouseEntered(MouseEvent e){
    }

    public void mouseExited(MouseEvent e){
    }

    public void mousePressed(MouseEvent e){
    }

    public void mouseReleased(MouseEvent e){
    }

    /*******************************************
     * other methods
     *******************************************/

    public void showFrame(){
        searchDesignTxt.setText("");
        //reset to refresh tables
        retriveProdTable();
        if(viewMOIconButton.isSelected())
        {
            displayProdMOTable();
        }
        else
        {
            displayProdTable();
        }
    }

    //this is too allow direct comfirmation from external class
    public void directComfirmProdMO(String MOSel){
            //System.out.println("<<<<< directConfirm! "+MOSel);
            //refresh table
            retriveProdTable();
            //select view by Prod MO
            viewMOIconButton.setSelected(true);
            //refresh MO table
            displayProdMOTable();		

            //select MO according to MOSel
            for(int i=0; i < ProdTable.getRowCount(); i++){
                    String tableMO = ProdTable.getValueAt(i,0).toString();

                    if(MOSel.equals(tableMO)){ //if found the same MO, then select it and quit
                            //System.out.println("Found MO in the table: "+tableMO);
                            ProdTable.setValueAt(new Boolean(true), i, VIEW_OPTION_COLUMN);
                            break;				
                    }
            }		
            //execute confirmaction
            confirmAction();		
    }
}
