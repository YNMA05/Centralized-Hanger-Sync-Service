// $Id: NewProd.java,v 1.4 2006/01/19 00:56:06 Singapore Machinery Exp $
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
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.swing.util.ToolBarButton;
import com.jgoodies.swing.ExtToolBar;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NewProd extends JPanel
            implements ActionListener, ListSelectionListener
{
    JPanel newProdPanel;
    SimpleInternalFrame newProdFrame;
    JSplitPane overallSpPane;
    ToolBarButton exitIconButton;
    JTextField searchDesignTxt;
    JButton searchDesignButton;
    JTextField MOTxt;
    JTextField designDescTxt;
    DateChooser MODateDC, shipDateDC;
    JButton designSearchButton, addButton, closeButton, addcolor;
    JTextField designCodeTxt, shipDestTxt;
    JTable prodTable;
    JTable MOTable;
    TableSorter sorter;
    JScrollPane MOSclPane;

    static final int tableWidth = 200;
    static final int tableHeight = 50;
    static String Prod_Line = BTrek.getProductionLine();

    Vector MOColName;
    Vector prodColName;
    Vector MOInfoVec;

    // --- Database Query -------------
    String MOSelQuery = "SELECT CAST(MODate AS DATETIME), MONo, "+
                        "CAST(ShipmentDate AS DATETIME), ShippingDest FROM MO "+
                        "WHERE Status='NEW' ORDER BY MONO";

    String prodOrderQuery = "SELECT C.Color, C.RGB, MQ.SETID, MQ.SETSIZE,MQ.ARTICLESIZE,"+
                            "MQ.ARTICLEID,MQ.DESIGNID,MQ.ORDERQTTY "+
                            "FROM Color_DB C, MOQuantity MQ, MO M "+
                            "WHERE MQ.MONo=? AND "+
                            "MQ.MONo=M.MONo AND "+
//                            "MQ.MONo=MC.MONo AND MQ.DesignColor=MC.DesignColor AND MC.DesignColor=C.Color AND "+
                            " MQ.DesignColor=C.Color  "+
                            " AND MQ.ORDERQTTY > 0 "+
                            "ORDER BY MQ.SeqNo";

    String addProdQuery = "INSERT INTO PRODUCTION "+
                          "(ProdID, MONo, DesignColor, DesignSize, LoadQty,"+
                          "StartDate, NumOfSection, STATUS, DesignCode,prodline,SETID,SETSIZE,ARTICLESIZE,DESIGNID) VALUES "+
                          "(?,?,?,?,0,"+
                          "?, 0,'NEW',?,'"+Prod_Line+"',?,?,?,?)";

    String updStatusQuery = "UPDATE MO SET STATUS='PROD' WHERE MONo=?";
    String findDesignDescQuery = "SELECT DesignName from Design where DesignCode=?";	 
    
    String prodinsetQuery = "INSERT INTO BKProduction(MONo, DesignNo, DesignDesc, "
                            + " DesignColor, RGB, DesignSize, OrderQtty, ProdID,SETID,SETSIZE,ARTICLESIZE,DESIGNID) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
    String designcolor_table = "SELECT RGB FROM COLOR_DB WHERE COLOR=? ";
    String MOquality_table = "SELECT ORDERQTTY FROM MOQuantity WHERE MONO=? AND DESIGNCOLOR=? AND SIZES=? ";
    
    String selProdid_BKprod = "SELECT PRODID FROM BKProduction WHERE PRODID=?";
    String selProdid_prod = "SELECT PRODID FROM Production WHERE PRODID=?";
    
    PreparedStatement psMOSelQuery;
    PreparedStatement psProdOrderQuery;
    PreparedStatement psAddProdQuery;
    PreparedStatement psUpdStatusQuery;
    PreparedStatement psFindDesignDescQuery;
    PreparedStatement psprodinsetQuery;
    PreparedStatement psdesigncolor_table;
    PreparedStatement psMOquality_table;
    PreparedStatement psselProdid_BKprod,psselProdid_prod;
    // constructor
    public NewProd()
    {
        super(new BorderLayout());

        initPreparedStatement();

        newProdPanel = this;

        MOColName = new Vector();
        MOColName.add(BTrek.getRBString("TCMODate"));
        MOColName.add(BTrek.getRBString("TCMONo"));
      //  MOColName.add(BTrek.getRBString("TCMODesign"));
        MOColName.add(BTrek.getRBString("TCMOShipDateS"));
        MOColName.add(BTrek.getRBString("TCMOShipDestS"));

        prodColName = new Vector();
        prodColName.add(BTrek.getRBString("TDsnColor"));
        prodColName.add(" ");
       // prodColName.add(BTrek.getRBString("TCCSDBSize"));
        prodColName.add(BTrek.getRBString("SDBCodeShort"));
        prodColName.add(BTrek.getRBString("SsizeDBCode"));
        prodColName.add(BTrek.getRBString("TArticleSize"));
        prodColName.add(BTrek.getRBString("DDBDesignCode"));
        prodColName.add("DesignID");
        prodColName.add(BTrek.getRBString("TCNPOrderQty"));

        createContent();
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psMOSelQuery = BTrek.getMasterDB().getPreStat(MOSelQuery);
            psProdOrderQuery = BTrek.getMasterDB().getPreStat(prodOrderQuery);
            psAddProdQuery = BTrek.getMasterDB().getPreStat(addProdQuery);
            psUpdStatusQuery = BTrek.getMasterDB().getPreStat(updStatusQuery);
            psFindDesignDescQuery = BTrek.getMasterDB().getPreStat(findDesignDescQuery);
            psprodinsetQuery =BTrek.getMasterDB().getPreStat(prodinsetQuery);
            psdesigncolor_table=BTrek.getMasterDB().getPreStat(designcolor_table);
            psMOquality_table=BTrek.getMasterDB().getPreStat(MOquality_table);
            psselProdid_BKprod = BTrek.getMasterDB().getPreStat(selProdid_BKprod);
            psselProdid_prod = BTrek.getMasterDB().getPreStat(selProdid_prod);
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent(){
        newProdFrame = new SimpleInternalFrame(BTrek.getRBString("NPFrameTitle"));
        //create the toolbar for the MOFrame
        String imagePath = BTrek.getIconPath()+"16x16/exit.gif";
        ImageIcon icon = new ImageIcon(imagePath);
        JToolBar newProdToolbar = new ExtToolBar("newProdToolBar");

        exitIconButton = new ToolBarButton(icon);
        exitIconButton.addActionListener(this);
        exitIconButton.setToolTipText(BTrek.getRBString("NPClose"));
        exitIconButton.setBorderPainted(false); //remove selection focus - border painted

        newProdToolbar.add(exitIconButton);

        newProdFrame.setToolBar(newProdToolbar);
        newProdFrame.setContent(createNewProdPanel());

        newProdPanel.add(newProdFrame, BorderLayout.CENTER);
    }

    private JPanel createNewProdPanel(){
        //intialize the variables
        JPanel overallPane = new JPanel(new BorderLayout());
        overallPane.add(createMOPane(), BorderLayout.WEST);
        overallPane.add(createAddProdPane(), BorderLayout.CENTER);
        return overallPane;
    }

    private JPanel createMOPane(){
        searchDesignTxt = new JTextField();
        searchDesignButton = new JButton(BTrek.getRBString("SearchButton"));

        searchDesignTxt.addActionListener(this);
        searchDesignButton.addActionListener(this);

        MOTable = new JTable();
        MOTable.getSelectionModel().addListSelectionListener(this);

        MOSclPane = new JScrollPane(MOTable);
        MOSclPane.setPreferredSize(new Dimension(400,tableHeight));
        MOSclPane.setMinimumSize(new Dimension(400,tableHeight));

        MOSclPane.getViewport().setBackground(Color.WHITE);

        FormLayout MOTableForm = new FormLayout("5dlu,P,2dlu,60dlu,2dlu,P,F:5dlu:G","4dlu,P,4dlu,F:P:G");
        PanelBuilder MOTableFormBuilder = new PanelBuilder(MOTableForm);
        CellConstraints cc = new CellConstraints();

        MOTableFormBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        MOTableFormBuilder.add(searchDesignTxt, cc.xy(4,2));
        MOTableFormBuilder.add(searchDesignButton, cc.xy(6,2));
	MOTableFormBuilder.add(MOSclPane, cc.xywh(1,4,7,1));

        MOTableFormBuilder.getPanel().setBorder(new MatteBorder(0,0,0,1, Color.LIGHT_GRAY));

        return MOTableFormBuilder.getPanel();
    }

    private JPanel createAddProdPane(){
        MOTxt = new JTextField();
        MOTxt.setEditable(false);
        MODateDC = new DateChooser();
        MODateDC.setEditable(false);

        designCodeTxt = new JTextField();
        designCodeTxt.setEditable(false);
        designDescTxt = new JTextField();
        designDescTxt.setEditable(false);
        shipDestTxt = new JTextField();
        shipDestTxt.setEditable(false);
        shipDateDC = new DateChooser();
        shipDateDC.setEditable(false);

        String viewIconPath = BTrek.getIconPath()+"16x16/viewdetail.png";
        ImageIcon viewIcon = new ImageIcon(viewIconPath);
        designSearchButton = new JButton(BTrek.getRBString("ViewButton"), viewIcon);
        designSearchButton.addActionListener(this);

        addButton = new JButton(BTrek.getRBString("NPAddButton"));
        addButton.addActionListener(this);
        
        addcolor = new JButton("Add Color to Production");
        addcolor.addActionListener(this);


        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        // ------------- creating MO Detail Form -------------
        FormLayout MODetailForm = new FormLayout(
                                      // 3 column info
                                      "R:P, 2dlu, F:65dlu, 2dlu, 0dlu, 5dlu,"+
                                      "R:P, 2dlu, F:65dlu, 2dlu, P",
                                      "P, 1dlu, P, 1dlu, P"  //4 row
                                  );

        PanelBuilder MODetailFormBuilder = new PanelBuilder(MODetailForm);
        CellConstraints cc = new CellConstraints();

        MODetailFormBuilder.addLabel(BTrek.getRBString("MONoL"), cc.xy(1,1));
        MODetailFormBuilder.add(MOTxt, cc.xy(3,1));
        MODetailFormBuilder.addLabel(BTrek.getRBString("MODesignCode"), cc.xy(7,1));
        MODetailFormBuilder.add(designCodeTxt, cc.xy(9,1));
        MODetailFormBuilder.add(ButtonBarFactory.buildCenteredBar(designSearchButton), cc.xy(11,1));

        MODetailFormBuilder.addLabel(BTrek.getRBString("MODateL"), cc.xy(1,3));
        MODetailFormBuilder.add(MODateDC, cc.xy(3,3));
        MODetailFormBuilder.addLabel(BTrek.getRBString("MODesignDesc"), cc.xy(7,3));
        MODetailFormBuilder.add(designDescTxt, cc.xywh(9,3,3,1));

        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipDate"), cc.xy(1,5));
        MODetailFormBuilder.add(shipDateDC, cc.xy(3,5));
        MODetailFormBuilder.addLabel(BTrek.getRBString("MOShipDest"), cc.xy(7,5));
        MODetailFormBuilder.add(shipDestTxt, cc.xywh(9,5,3,1));
        // -------------------- create the tables -------------
        prodTable = new JTable();
        prodTable.setEnabled(true);
        JScrollPane prodSclPane = new JScrollPane(prodTable);
        prodSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        prodSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        prodSclPane.getViewport().setBackground(Color.WHITE);
        // ----------- create Button Bars -----------------------
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
        buttonBuilder.addFixed(addButton);
        
        //buttonBuilder.addGlue();
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addFixed(addcolor);
        
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGridded(closeButton);
        // --------------- build the entire panel -------------
        FormLayout prodForm = new FormLayout("5dlu, F:P:G, 5dlu",
                                             "5dlu, P, 5dlu, F:P:G, 5dlu, P, 5dlu");
        PanelBuilder prodFormBuilder = new PanelBuilder(prodForm);
       // prodFormBuilder.add(MODetailFormBuilder.getPanel(), cc.xy(2,2));
        prodFormBuilder.add(prodSclPane, cc.xy(2,4));
        prodFormBuilder.add(buttonBuilder.getPanel(), cc.xy(2,6));
        return prodFormBuilder.getPanel();
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == exitIconButton || source == closeButton){
            BTrek.removeContent(newProdPanel);
        }
        else if(source == designSearchButton){
            String designCodeValue = designCodeTxt.getText();
            if(!designCodeValue.equals(""))
            {
                BTrek.getDesignCode().showFrame();
                BTrek.getDesignCode().selectDesign(designCodeValue);
            }
        }
        else if(source == addButton){
            addAction();
        }
        else if(source == addcolor){
            addcolor();
        }
	else if (source == searchDesignTxt || source == searchDesignButton)
        {
            //bring about the sort of the table on Design column - such that it is sorted with the smaller string on top			
            //sorter.sortByColumn(2);
            //SMCUtility.searchTable(searchDesignTxt.getText().trim(), 2, MOSclPane);            
            searchmo();
        }
    }

    /*******************************************
     * ListSelectionListener
     *******************************************/

    public void valueChanged(ListSelectionEvent le) {
        ListSelectionModel lsm = (ListSelectionModel)le.getSource();
        if (le.getValueIsAdjusting()) {
            return;
        }
        if (lsm.isSelectionEmpty()) {
            MODateDC.clearSelection();
            MOTxt.setText("");
            designCodeTxt.setText("");
            designDescTxt.setText("");
            shipDateDC.clearSelection();
            shipDestTxt.setText("");
            //re-display empty production
            displayProd();
        }
        else {
            int selRow = MOTable.getSelectedRow();
            //set the MO info in the production form
            MODateDC.setDate((java.util.Date)MOTable.getValueAt(selRow,0));
            MOTxt.setText((String)MOTable.getValueAt(selRow,1));
            designCodeTxt.setText((String)MOTable.getValueAt(selRow,1));
            shipDateDC.setDate((java.util.Date)MOTable.getValueAt(selRow,2));
            shipDestTxt.setText((String)MOTable.getValueAt(selRow,3));
            try{
                    psFindDesignDescQuery.setString(1,designCodeTxt.getText());
                    Vector designDescVec = BTrek.getMasterDB().preQueryToVector(psFindDesignDescQuery);
                    if(designDescVec.size() > 0){
                            designDescTxt.setText(designDescVec.elementAt(0).toString());
                    }
            } catch (Exception ex){
                    designDescTxt.setText("");
                    System.out.println(ex);
            }
            //display related production
            displayProd();
        }
    }

    private void displayMO(){
        try{
            MOInfoVec = BTrek.getMasterDB().preQueryToVector(psMOSelQuery);
            MyTableModel curTM = new MyTableModel(MOInfoVec, MOColName);
            sorter = new TableSorter(curTM);
            MOTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(MOTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayMO()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }

        MOTable.getTableHeader().setReorderingAllowed(false);
        MOTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer(SwingConstants.CENTER));

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {90,100,95,100};
        for(int i=0; i < widthSize.length; i++){
            column = MOTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]);

            if(i==4){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
    }

    private void displayProd(){
        int colorCol = 1;
        try{
            Vector prodInfoVec = null;
            if(MOTxt.getText().equals("")){
                prodInfoVec = new Vector();}
            else{
                psProdOrderQuery.setString(1, MOTxt.getText());
                prodInfoVec = BTrek.getMasterDB().preQueryToVector(psProdOrderQuery);

                int RGBValue = 0;
                for(int i=0; i < prodInfoVec.size(); i++){
                    RGBValue = Integer.parseInt(((Vector)prodInfoVec.elementAt(i)).elementAt(colorCol).toString());
                    Color newColor = new Color(RGBValue);
                    ((Vector)prodInfoVec.elementAt(i)).setElementAt(newColor,colorCol);
                }
            }
            MyTableModel curTM = new MyTableModel(prodInfoVec, prodColName);
            TableSorter sorter = new TableSorter(curTM);
            prodTable.setModel(sorter);
            sorter.addMouseListenerToHeaderInTable(prodTable);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: displayProd()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }

        prodTable.getTableHeader().setReorderingAllowed(false);
        prodTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer(SwingConstants.CENTER));

        TableColumnModel tcm = prodTable.getColumnModel();
        TableColumn tc = tcm.getColumn(colorCol);
        tc.setCellRenderer(new ColorRenderer(true));

        //adjust the column width
        int [] widthSize = {150,20,150,150,150,150,150,150};
        for(int i=0; i < widthSize.length; i++){
            tc = prodTable.getColumnModel().getColumn(i);
            tc.setPreferredWidth(widthSize[i]);

            if(i==0 || i==2){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
        displaydesc();
    }

   private boolean hitMAXCount(){
		boolean exceedMaxFlag = false;
		
		String curProdCntQuery = "SELECT COUNT(Status) FROM Production WHERE STATUS='NEW'";
		
		try{
			Vector prodCntVec = BTrek.getMasterDB().queryToVector(curProdCntQuery);
			if(prodCntVec.size() > 0){
				int prodCnt = Integer.parseInt(prodCntVec.elementAt(0).toString());
				if(prodCnt >= BTrek.MAXCOUNT){
					exceedMaxFlag = true;
				}
			}
			
		} catch (Exception ex){
			System.out.println(ex);
		}
		
		return exceedMaxFlag;
   }

    private void addAction(){
        // first, check if the mo is selected
        int colorCol = 1;
        if(MOTxt.getText().equals("")){
            // if not selected, do nothing -> quit the function
            return;
        }
        //check if the max count has exceeded, if so, do not allow adding
        if(hitMAXCount()){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("ErrMaxCount")+"\n"+
            BTrek.getRBString("PlsRemoveProd "), BTrek.getRBString("Message"), 2);
            return;				
        }

        String confirmTxt = BTrek.getRBString("NPAddCfmMsg")+
                            "\n"+BTrek.getRBString("MONo")+": "+MOTxt.getText();

        String confirmTitle = BTrek.getRBString("NPAddCfmTitle");
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;

        int selectedValue = JOptionPane.showConfirmDialog(null,
                            confirmTxt,
                            confirmTitle,
                            optionType,
                            msgType);

        if(selectedValue != 0){
            // return if selected not to add
            return;
        }
        try{
            GregorianCalendar curDate = new GregorianCalendar();
            curDate.set(Calendar.HOUR_OF_DAY, 0);
            curDate.set(Calendar.MINUTE, 0);
            curDate.set(Calendar.SECOND, 0);
            curDate.set(Calendar.MILLISECOND, 0);

          //  psAddProdQuery.setString(2, MOTxt.getText()); // MONo MOTable
            psAddProdQuery.setString(2, MOTxt.getText());
            psAddProdQuery.setDate(5, new java.sql.Date(curDate.getTimeInMillis())); // Today Date
            //psAddProdQuery.setString(6, designCodeTxt.getText()); // DesignCode

            String PIDValue = null;
            //create new production under the chosen mo
            for(int i=0; i < prodTable.getRowCount(); i++)
            {               
                String color=prodTable.getValueAt(i, 0).toString();
            String setid=prodTable.getValueAt(i, 2).toString();
            String setsize=prodTable.getValueAt(i, 3).toString();
            String articlesize=prodTable.getValueAt(i, 4).toString();
            String articleid=prodTable.getValueAt(i, 5).toString();
            String designid=prodTable.getValueAt(i, 6).toString();
            Connection conn = null;
            conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
            //Connecting to Remote Server Database
            Statement stmt = conn.createStatement();
            ResultSet rs =stmt.executeQuery("SELECT COLOR FROM COLOR_DB WHERE COLORDESC='"+prodTable.getValueAt(i, 0).toString()+"' ");
            while (rs.next())
            {
                color=rs.getString("COLOR");               
            }
            rs =stmt.executeQuery("SELECT SETID FROM SetDB WHERE DESCRIPTION='"+prodTable.getValueAt(i, 2).toString()+"' ");
            while (rs.next())
            {
                setid=rs.getString("SETID");
            }
            rs =stmt.executeQuery("SELECT SETSIZE FROM SETSIZEDB WHERE DESCRIPTION='"+prodTable.getValueAt(i, 3).toString()+"' ");
            while (rs.next())
            {
                setsize=rs.getString("SETSIZE");
            }
            rs =stmt.executeQuery("SELECT SIZES FROM SIZE_DB WHERE SIZEDESC='"+prodTable.getValueAt(i, 4).toString()+"' ");
            while (rs.next())
            {
                articlesize=rs.getString("SIZES");
            }
            rs =stmt.executeQuery("SELECT DESIGNCODE FROM DESIGN WHERE DESIGNNAME='"+prodTable.getValueAt(i, 5).toString()+"' ");
            while (rs.next())
            {
                articleid=rs.getString("DESIGNCODE");
            }
            rs =stmt.executeQuery("SELECT DSNnameID FROM DSNnameDB WHERE DESCRIPTION='"+prodTable.getValueAt(i, 6).toString()+"' ");
            while (rs.next())
            {
                designid=rs.getString("DSNnameID");
            }                 
            

            
                String CombineSize=setid+setsize+articlesize+articleid+designid;
                PIDValue = MOTxt.getText() + color + CombineSize;

                psAddProdQuery.setString(1, PIDValue); // PID
                psAddProdQuery.setString(3, color); // DesignColor
                psAddProdQuery.setString(4, CombineSize); // Size(Setid,setsize,articlesize,articleID
                psAddProdQuery.setString(7, setid); // setid
                psAddProdQuery.setString(8, setsize); // setsize
                psAddProdQuery.setString(9, articlesize); // articlesize
                psAddProdQuery.setString(6, articleid); // articleID
                psAddProdQuery.setString(10, designid); // articleID
                psselProdid_prod.setString(1, PIDValue);
                Vector prodVec = BTrek.getMasterDB().preQueryToVector(psselProdid_prod);
                if(prodVec.isEmpty())
                {                    
                    BTrek.getMasterDB().preQueryToUpdateDB(psAddProdQuery);
                }
                int orderquality_bkproduction=0, RGBValue = 0;
                psMOquality_table.setString(1, MOTxt.getText());
                psMOquality_table.setString(2, color);
                psMOquality_table.setString(3, CombineSize);
                ResultSet psquality_order = psMOquality_table.executeQuery();
                while(psquality_order.next()){
                    orderquality_bkproduction =Integer.parseInt(psquality_order.getString("ORDERQTTY"));
                }psquality_order.close();
                
                psdesigncolor_table.setString(1, color);
                //RGB
                ResultSet psrgb_order = psdesigncolor_table.executeQuery();
                while(psrgb_order.next()){
                    RGBValue =Integer.parseInt(psrgb_order.getString("RGB"));
                }psrgb_order.close();
                psFindDesignDescQuery.setString(1,articleid);
                Vector designDescVec = BTrek.getMasterDB().preQueryToVector(psFindDesignDescQuery);
                if(designDescVec.size() > 0){
                        designDescTxt.setText(designDescVec.elementAt(0).toString());
                }
                psprodinsetQuery.setString(1, MOTxt.getText());
                psprodinsetQuery.setString(2,articleid);
                psprodinsetQuery.setString(3,designDescTxt.getText());
                psprodinsetQuery.setString(4, color);//color
                psprodinsetQuery.setInt(5,RGBValue);
                psprodinsetQuery.setString(6,CombineSize);//size
                psprodinsetQuery.setInt(7,orderquality_bkproduction);
                psprodinsetQuery.setString(8, PIDValue);
                psprodinsetQuery.setString(9, setid);
                psprodinsetQuery.setString(10, setsize);
                psprodinsetQuery.setString(11, articlesize);
                 psprodinsetQuery.setString(12, designid);
            
                
                psselProdid_BKprod.setString(1, PIDValue);
                Vector bkVec = BTrek.getMasterDB().preQueryToVector(psselProdid_BKprod);
                if(bkVec.isEmpty())
                {
                    BTrek.getMasterDB().preQueryToUpdateDB(psprodinsetQuery);//                    
                }
            }
            // update the MO status to in production
            psUpdStatusQuery.setString(1, MOTxt.getText());
            BTrek.getMasterDB().preQueryToUpdateDB(psUpdStatusQuery);

            // refresh the MO/Prod display
            displayMO();
            displayProd();
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } 
        catch (Exception ex2){
            JOptionPane.showMessageDialog(null,"NewProd: addAction()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
    }
    
    
    private void addcolor()
    {
        int i=prodTable.getSelectedRow();
        int colorCol = 1;
        if(MOTxt.getText().equals(""))
        {
            // if not selected, do nothing -> quit the function
            return;
        }
        //check if the max count has exceeded, if so, do not allow adding
        if(hitMAXCount())
        {
            JOptionPane.showMessageDialog(null, BTrek.getRBString("ErrMaxCount")+"\n"+
            BTrek.getRBString("PlsRemoveProd "), BTrek.getRBString("Message"), 2);
            return;				
        }
        String confirmTxt = BTrek.getRBString("NPAddCfmMsg")+"\n"+BTrek.getRBString("SubMColorSize")+": "+prodTable.getValueAt(i, 0).toString();
        String confirmTitle = BTrek.getRBString("NPAddCfmTitle");
        int optionType = JOptionPane.YES_NO_OPTION;
        int msgType = JOptionPane.WARNING_MESSAGE;
        int selectedValue = JOptionPane.showConfirmDialog(null,confirmTxt,confirmTitle,optionType,msgType);
        if(selectedValue != 0)
        {
            // return if selected not to add
            return;
        }
        try{
            GregorianCalendar curDate = new GregorianCalendar();
            curDate.set(Calendar.HOUR_OF_DAY, 0);
            curDate.set(Calendar.MINUTE, 0);
            curDate.set(Calendar.SECOND, 0);
            curDate.set(Calendar.MILLISECOND, 0);

          //  psAddProdQuery.setString(2, MOTxt.getText()); // MONo MOTable
            psAddProdQuery.setString(2, MOTxt.getText());
            psAddProdQuery.setDate(5, new java.sql.Date(curDate.getTimeInMillis())); // Today Date
            //psAddProdQuery.setString(6, designCodeTxt.getText()); // DesignCode

            String PIDValue = null;
                
            
            
            String color=prodTable.getValueAt(i, 0).toString();
            String setid=prodTable.getValueAt(i, 2).toString();
            String setsize=prodTable.getValueAt(i, 3).toString();
            String articlesize=prodTable.getValueAt(i, 4).toString();
            String articleid=prodTable.getValueAt(i, 5).toString();
            String designid=prodTable.getValueAt(i, 6).toString();
            Connection conn = null;
            conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
            //Connecting to Remote Server Database
            Statement stmt = conn.createStatement();
            ResultSet rs =stmt.executeQuery("SELECT COLOR FROM COLOR_DB WHERE COLORDESC='"+prodTable.getValueAt(i, 0).toString()+"' ");
            while (rs.next())
            {
                color=rs.getString("COLOR");               
            }
            rs =stmt.executeQuery("SELECT SETID FROM SetDB WHERE DESCRIPTION='"+prodTable.getValueAt(i, 2).toString()+"' ");
            while (rs.next())
            {
                setid=rs.getString("SETID");
            }
            rs =stmt.executeQuery("SELECT SETSIZE FROM SETSIZEDB WHERE DESCRIPTION='"+prodTable.getValueAt(i, 3).toString()+"' ");
            while (rs.next())
            {
                setsize=rs.getString("SETSIZE");
            }
            rs =stmt.executeQuery("SELECT SIZES FROM SIZE_DB WHERE SIZEDESC='"+prodTable.getValueAt(i, 4).toString()+"' ");
            while (rs.next())
            {
                articlesize=rs.getString("SIZES");
            }
            rs =stmt.executeQuery("SELECT DESIGNCODE FROM DESIGN WHERE DESIGNNAME='"+prodTable.getValueAt(i, 5).toString()+"' ");
            while (rs.next())
            {
                articleid=rs.getString("DESIGNCODE");
            }
            rs =stmt.executeQuery("SELECT DSNnameID FROM DSNnameDB WHERE DESCRIPTION='"+prodTable.getValueAt(i, 6).toString()+"' ");
            while (rs.next())
            {
                designid=rs.getString("DSNnameID");
            }                 
            

            
                String CombineSize=setid+setsize+articlesize+articleid+designid;
                PIDValue = MOTxt.getText() + color + CombineSize;

                psAddProdQuery.setString(1, PIDValue); // PID
                psAddProdQuery.setString(3, color); // DesignColor
                psAddProdQuery.setString(4, CombineSize); // Size(Setid,setsize,articlesize,articleID
                psAddProdQuery.setString(7, setid); // setid
                psAddProdQuery.setString(8, setsize); // setsize
                psAddProdQuery.setString(9, articlesize); // articlesize
                psAddProdQuery.setString(6, articleid); // articleID
                psAddProdQuery.setString(10, designid); // articleID
                psselProdid_prod.setString(1, PIDValue);
                Vector prodVec = BTrek.getMasterDB().preQueryToVector(psselProdid_prod);
                if(prodVec.isEmpty())
                {                    
                    BTrek.getMasterDB().preQueryToUpdateDB(psAddProdQuery); 
//                    try
//                    {
//                    Connection conn = null;
//                    conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
//                    //Connecting to Remote Server Database
//                    Statement stmt = conn.createStatement();
//                    ResultSet rs =stmt.executeQuery("SELECT UNIQUE_PRODID from PRODUCTION where PRODID='"+PIDValue+"'");
//                    int count=0;
//                    while (rs.next())
//                    {
//                        count = rs.getInt(1);
//                    }
//                    stmt.executeUpdate("Update PRODUCTION set PRODID='"+count+"' where PRODID='"+PIDValue+"'");
//                    PIDValue=String.valueOf(count); 
//                    }
//                    catch(Exception ex)
//                    {
//                        JOptionPane.showMessageDialog(null,"Error : "+ex, BTrek.getRBString("Message"), 1);
//                    }
                }
                else
                {
                    JOptionPane.showMessageDialog(null,"Color Already in Production", BTrek.getRBString("Message"), 1);
                    return;
                }
                int orderquality_bkproduction=0, RGBValue = 0;
                psMOquality_table.setString(1, MOTxt.getText());
                psMOquality_table.setString(2, color);
                psMOquality_table.setString(3, CombineSize);
                ResultSet psquality_order = psMOquality_table.executeQuery();
                while(psquality_order.next())
                {
                    orderquality_bkproduction =Integer.parseInt(psquality_order.getString("ORDERQTTY"));
                }
                psquality_order.close();                
                psdesigncolor_table.setString(1, color);
                //RGB
                ResultSet psrgb_order = psdesigncolor_table.executeQuery();
                while(psrgb_order.next()){
                    RGBValue =Integer.parseInt(psrgb_order.getString("RGB"));
                }psrgb_order.close();
                psFindDesignDescQuery.setString(1,articleid);
                Vector designDescVec = BTrek.getMasterDB().preQueryToVector(psFindDesignDescQuery);
                if(designDescVec.size() > 0)
                {
                    designDescTxt.setText(designDescVec.elementAt(0).toString());
                }
                psprodinsetQuery.setString(1, MOTxt.getText());
                psprodinsetQuery.setString(2,articleid);
                psprodinsetQuery.setString(3,designDescTxt.getText());
                psprodinsetQuery.setString(4, color);//color
                psprodinsetQuery.setInt(5,RGBValue);
                psprodinsetQuery.setString(6,CombineSize);//size
                psprodinsetQuery.setInt(7,orderquality_bkproduction);
                psprodinsetQuery.setString(8, PIDValue);
                psprodinsetQuery.setString(9, setid);
                psprodinsetQuery.setString(10, setsize);
                psprodinsetQuery.setString(11, articlesize);
                psprodinsetQuery.setString(12, designid);                
                psselProdid_BKprod.setString(1, PIDValue);
                Vector bkVec = BTrek.getMasterDB().preQueryToVector(psselProdid_BKprod);
                if(bkVec.isEmpty())
                {
                    BTrek.getMasterDB().preQueryToUpdateDB(psprodinsetQuery);
                }
            // update the MO status to in production
            //psUpdStatusQuery.setString(1, MOTxt.getText());
            //BTrek.getMasterDB().preQueryToUpdateDB(psUpdStatusQuery);
            // refresh the MO/Prod display
            int j=-1;
            int k=0;
            for(i=0; i < prodTable.getRowCount(); i++)
            {      
                 color=prodTable.getValueAt(i, 0).toString();
             setid=prodTable.getValueAt(i, 2).toString();
             setsize=prodTable.getValueAt(i, 3).toString();
             articlesize=prodTable.getValueAt(i, 4).toString();
             articleid=prodTable.getValueAt(i, 5).toString();
             designid=prodTable.getValueAt(i, 6).toString();
            conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
            //Connecting to Remote Server Database
             stmt = conn.createStatement();
             rs =stmt.executeQuery("SELECT COLOR FROM COLOR_DB WHERE COLORDESC='"+prodTable.getValueAt(i, 0).toString()+"' ");
            while (rs.next())
            {
                color=rs.getString("COLOR");               
            }
            rs =stmt.executeQuery("SELECT SETID FROM SetDB WHERE DESCRIPTION='"+prodTable.getValueAt(i, 2).toString()+"' ");
            while (rs.next())
            {
                setid=rs.getString("SETID");
            }
            rs =stmt.executeQuery("SELECT SETSIZE FROM SETSIZEDB WHERE DESCRIPTION='"+prodTable.getValueAt(i, 3).toString()+"' ");
            while (rs.next())
            {
                setsize=rs.getString("SETSIZE");
            }
            rs =stmt.executeQuery("SELECT SIZES FROM SIZE_DB WHERE SIZEDESC='"+prodTable.getValueAt(i, 4).toString()+"' ");
            while (rs.next())
            {
                articlesize=rs.getString("SIZES");
            }
            rs =stmt.executeQuery("SELECT DESIGNCODE FROM DESIGN WHERE DESIGNNAME='"+prodTable.getValueAt(i, 5).toString()+"' ");
            while (rs.next())
            {
                articleid=rs.getString("DESIGNCODE");
            }
            rs =stmt.executeQuery("SELECT DSNnameID FROM DSNnameDB WHERE DESCRIPTION='"+prodTable.getValueAt(i, 6).toString()+"' ");
            while (rs.next())
            {
                designid=rs.getString("DSNnameID");
            }
                CombineSize=setid+setsize+articlesize+articleid+designid;
                PIDValue = MOTxt.getText() + color + CombineSize;
                psselProdid_prod.setString(1, PIDValue);
                prodVec = BTrek.getMasterDB().preQueryToVector(psselProdid_prod);
                if(!prodVec.isEmpty())
                {
                    j++;
                }
                k=i;
            }
            if(j==k)
            {
                psUpdStatusQuery.setString(1, MOTxt.getText());
                BTrek.getMasterDB().preQueryToUpdateDB(psUpdStatusQuery);
            }
            //displayMO();
            //displayProd();
        } catch (SQLException sqle) 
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
        catch (Exception ex2)
        {
            JOptionPane.showMessageDialog(null,"NewProd: addAction()\n"+ ex2, BTrek.getRBString("Message"), 1);
        }
    }
    
    private void searchmo()
    {
        String value = searchDesignTxt.getText();
        for (int row = 0; row <= MOTable.getRowCount() - 1; row++) 
        {
            if (value.equals(MOTable.getValueAt(row, 1))) 
            {
                MOTable.scrollRectToVisible(MOTable.getCellRect(row, 0, true));
                MOTable.setRowSelectionInterval(row, row);
            }
        }        
    }
    
    private void displaydesc()
    {
        try 
        {
            String color="";
            String setid="";
            String setsize="";
            String articlesize="";
            String articleid="";
            String designid="";
            for(int i=0; i < prodTable.getRowCount(); i++)
            {
                color=prodTable.getValueAt(i, 0).toString();
                setid=prodTable.getValueAt(i, 2).toString();
                setsize=prodTable.getValueAt(i, 3).toString();
                articlesize=prodTable.getValueAt(i, 4).toString();
                articleid=prodTable.getValueAt(i, 5).toString();
                designid=prodTable.getValueAt(i, 6).toString();
                Connection conn = null;
                conn = DriverManager.getConnection("jdbc:sqlserver://localhost; databaseName=ONLINE_GLOBALDB; user=sa; password=1234;");
                //Connecting to Remote Server Database
                Statement stmt = conn.createStatement();
                ResultSet rs =stmt.executeQuery("SELECT COLORDESC FROM COLOR_DB WHERE COLOR='"+color+"' ");
                while (rs.next())
                {
                    prodTable.setValueAt(rs.getString("COLORDESC"), i, 0);                    
                }
                rs =stmt.executeQuery("SELECT DESCRIPTION FROM SetDB WHERE SETID='"+setid+"' ");
                while (rs.next())
                {
                    prodTable.setValueAt(rs.getString("DESCRIPTION"), i, 2);
                }
                rs =stmt.executeQuery("SELECT DESCRIPTION FROM SETSIZEDB WHERE SETSIZE='"+setsize+"' ");
                while (rs.next())
                {
                    prodTable.setValueAt(rs.getString("DESCRIPTION"), i, 3);
                }
                rs =stmt.executeQuery("SELECT SIZEDESC FROM SIZE_DB WHERE SIZES='"+articlesize+"' ");
                while (rs.next())
                {
                    prodTable.setValueAt(rs.getString("SIZEDESC"), i, 4);
                }
                rs =stmt.executeQuery("SELECT DESIGNNAME FROM DESIGN WHERE DESIGNCODE='"+articleid+"' ");
                while (rs.next())
                {
                    prodTable.setValueAt(rs.getString("DESIGNNAME"), i, 5);
                }
                rs =stmt.executeQuery("SELECT DESCRIPTION FROM DSNnameDB WHERE DSNnameID='"+designid+"' ");
                while (rs.next())
                {
                    prodTable.setValueAt(rs.getString("DESCRIPTION"), i, 6);
                }                
            }
        } 
        catch (SQLException ex) 
        {
            JOptionPane.showMessageDialog(null,"NewProd: designdesc()\n"+ ex, BTrek.getRBString("Message"), 1);
        }
    }
    /*******************************************
     * other methods
     *******************************************/
    public void showFrame(){
    	searchDesignTxt.setText("");
        //reset to refresh tables
        displayMO();
        displayProd();
    }
}
