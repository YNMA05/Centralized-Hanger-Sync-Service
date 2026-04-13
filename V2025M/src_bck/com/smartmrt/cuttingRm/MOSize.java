// $Id: MOSize.java,v 1.5 2006/01/19 00:56:04 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 15 April 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software: Menufacturing Order/Size
 *********************************************************/
package com.smartmrt.cuttingRm;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class MOSize extends JFrame
            implements ActionListener, WindowListener
{
    Object parentPane;
    JFrame MainFrame;

    static int tableWidth = 1050;
    static int tableHeight = 450;

    Vector colNameVec = new Vector();
    Vector rowDataVec = null;

    JTextField MONoTxt;
    JTable MOSizeTable;
    MyTableModel MOSizeTableModel;

    JScrollPane MOSizeTableSclPane;
    JButton addButton, removeButton, closeButton,setid,setsize,artsize,design;

   // String SIZEQUERY = "SELECT Sizes FROM size_db ORDER BY Sizes";
    String SIZEQUERY = "SELECT DESCRIPTION FROM SETSIZEDB ORDER BY SETSIZE";
     String ArticleSIZEQUERY = "SELECT SIZEDESC FROM size_db ORDER BY Sizes";
     String SetIDQUERY = "SELECT DESCRIPTION FROM SETDB ORDER BY SETID";
     String ArticleQUERY = "SELECT DESIGNNAME FROM DESIGN";	//check in previous version 
     String construction = "SELECT Description FROM CONSTRUCTIONDB ORDER BY CONSTRUCTIONID ";
    String blend ="SELECT Description FROM BLENDDB ORDER BY BLENDID";
    String loom="SELECT Description FROM LOOMDB ORDER BY LOOMID";
    String jacquard="SELECT Description  FROM JaquardDB ORDER BY JaquardID";
    String finishwidth="SELECT Description FROM FinishWidthDB ORDER BY FinishWidthID";
    String process="SELECT DESCRIPTION FROM PROCESSDB";
    String dsn ="SELECT DESCRIPTION FROM DSNnameDB";
     
     
    int EditableRowIndex = 1;
    // ----- comboBox renderer --------
   Vector sizeVec,artsizeVec,SetIDVec,ArtVec,processVec,dsnVec,blendVec,constructionVec,loomVec,finishwVec,jacquardVec;
    DefaultComboBoxModel sizeModel;
   JComboBox sizeCB,artsizeCB,SetIDCB,ArtIDCB,sizecb1,dsnCB,processCB,blendCB,constructionCB,finishwCB,loomCB,jacquardCB;
    //constructor

    public MOSize(){
        super(BTrek.getRBString("MOSizeTitle"));
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        MainFrame = this;

        initVar();
        createContent();
        pack();

        int frameWidth = MainFrame.getWidth();
        int frameHeight = MainFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);

        setVisible(true);
    }
    /********************************************************
     * initialise local variables
     ********************************************************/
    private void initVar(){
        colNameVec.add(BTrek.getRBString("MOPartNo"));
        colNameVec.add(BTrek.getRBString("TCMOSetID"));
        colNameVec.add(BTrek.getRBString("SsizeDBCodeShort"));
        colNameVec.add(BTrek.getRBString("TArticleSize"));
        colNameVec.add(BTrek.getRBString("DDBDesignCode"));
        colNameVec.add("Process");
        colNameVec.add("Design");
        colNameVec.add("Blend");
        colNameVec.add("Construction"); 
        colNameVec.add("Jacquard");
        colNameVec.add("Loom");
        colNameVec.add("FinishWidth");
      
        
        refreshComboBox();
	refreshArticleSizeComboBox();
        refreshSetIDComboBox();
        refreshArticleComboBox();
        refreshprocessCB();
        refreshdesignCB();
        refreshblendCB();
        refreshconstructionCB();
        refreshjacquardCB();
        refreshloomCB();
        refreshfinishwCB();
            
           
           
//add							 
    }
    private void refreshSetIDComboBox(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            SetIDVec = BTrek.getMasterDB().queryToVector(SetIDQUERY);
            if(SetIDVec.size() == 0){
                SetIDVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(SetIDVec);
            SetIDCB = new JComboBox();
            SetIDCB.setModel(sizeModel);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    private void refreshComboBox(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            sizeVec = BTrek.getMasterDB().queryToVector(SIZEQUERY);
            if(sizeVec.size() == 0){
                sizeVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(sizeVec);
            sizeCB = new JComboBox();
            sizeCB.setModel(sizeModel);
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
private void refreshArticleSizeComboBox(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            artsizeVec = BTrek.getMasterDB().queryToVector(ArticleSIZEQUERY);
            if(artsizeVec.size() == 0){
                artsizeVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(artsizeVec);
            artsizeCB = new JComboBox();
            artsizeCB.setModel(sizeModel);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
     
     private void refreshArticleComboBox(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            ArtVec = BTrek.getMasterDB().queryToVector(ArticleQUERY);
            if(ArtVec.size() == 0){
                ArtVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(ArtVec);
            ArtIDCB = new JComboBox();     
            ArtIDCB.setModel(sizeModel);
          
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }	
        
      private void refreshprocessCB(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            processVec = BTrek.getMasterDB().queryToVector(process);
            if(processVec.size() == 0){
                processVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(processVec);
           processCB = new JComboBox();     
            processCB.setModel(sizeModel);
          
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }	
          
  private void refreshdesignCB(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            dsnVec = BTrek.getMasterDB().queryToVector(dsn);
            if(dsnVec.size() == 0){
                dsnVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(dsnVec);
           dsnCB = new JComboBox();     
            dsnCB.setModel(sizeModel);
          
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
  
  private void refreshblendCB(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            blendVec = BTrek.getMasterDB().queryToVector(blend);
            if(blendVec.size() == 0){
                blendVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(blendVec);
          blendCB = new JComboBox();     
            blendCB.setModel(sizeModel);
          
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
  
    private void refreshconstructionCB(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            constructionVec = BTrek.getMasterDB().queryToVector(construction);
            if(constructionVec.size() == 0){
                constructionVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(constructionVec);
          constructionCB = new JComboBox();     
            constructionCB.setModel(sizeModel);
          
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
   private void refreshjacquardCB(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            jacquardVec = BTrek.getMasterDB().queryToVector(jacquard);
            if(jacquardVec.size() == 0){
                jacquardVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(jacquardVec);
           jacquardCB = new JComboBox();     
            jacquardCB.setModel(sizeModel);
          
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    } 
    
  private void refreshloomCB(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            loomVec = BTrek.getMasterDB().queryToVector(loom);
            if(loomVec.size() == 0){
                loomVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(loomVec);
           loomCB = new JComboBox();     
            loomCB.setModel(sizeModel);
          
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
  
  
  private void refreshfinishwCB(){
        try{
            //System.out.println("refreshing size combobox");
            //refresh design CB
            finishwVec = BTrek.getMasterDB().queryToVector(finishwidth);
            if(finishwVec.size() == 0){
                finishwVec.add(""); //not to produce a null entry
            }
            sizeModel = new DefaultComboBoxModel(finishwVec);
           finishwCB = new JComboBox();     
            finishwCB.setModel(sizeModel);
          
            
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
  
  
  
  
    /**********************************************************************
     * main function call of this class that creates the GUI interface for
     * main code database access
     **********************************************************************/
    private void createContent (){
        // --------- building MO No display ---------------
        MONoTxt = new JTextField();
        MONoTxt.setEditable(false);
        
        
        FormLayout MOLayout = new FormLayout("P,4dlu,80dlu,4dlu,4dlu,4dlu,",
                                             "P");
        PanelBuilder MOBuilder = new PanelBuilder(MOLayout);
        CellConstraints cc = new CellConstraints();
        MOBuilder.setDefaultDialogBorder();
        MOBuilder.addLabel(BTrek.getRBString("MONoL"), cc.xy(1,1));
        MOBuilder.add(MONoTxt, cc.xy(3,1));
        
        // --------- building Material part table ---------------
        MOSizeTable = new JTable();
        MOSizeTableSclPane = new JScrollPane(MOSizeTable);
        MOSizeTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        MOSizeTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        MOSizeTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                     Color.LIGHT_GRAY));
        MOSizeTableSclPane.getViewport().setBackground(Color.WHITE);
        // --------- building add/remove entry and close button ---------------
        String addIconPath = BTrek.getIconPath()+"16x16/add.gif";
        ImageIcon addIcon = new ImageIcon(addIconPath);
        addButton = new JButton(addIcon);
        addButton.addActionListener(this);

        String removeIconPath = BTrek.getIconPath()+"16x16/remove.gif";
        ImageIcon removeIcon = new ImageIcon(removeIconPath);
        removeButton = new JButton(removeIcon);
        removeButton.addActionListener(this);
        setid = new JButton("SetID");
        setid.addActionListener(this);
        setsize = new JButton("SetSize");
        setsize.addActionListener(this);
        artsize = new JButton("Art_Size");
        artsize.addActionListener(this);
        design = new JButton("Article");
        design.addActionListener(this);
        EmptyBorder defaultBorder = new EmptyBorder(5,5,5,5);

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
       // buttonBuilder.addFixedNarrow(setid);
         //buttonBuilder.addRelatedGap();
        //  buttonBuilder.addFixedNarrow(setsize);
        // buttonBuilder.addRelatedGap();
        //  buttonBuilder.addFixedNarrow(artsize);
        /// buttonBuilder.addRelatedGap();
        //  buttonBuilder.addFixedNarrow(design);
        // buttonBuilder.addRelatedGap();
        buttonBuilder.addFixedNarrow(addButton);
        buttonBuilder.addRelatedGap();
        buttonBuilder.addFixedNarrow(removeButton);

        JPanel addRemoveButtonBar = buttonBuilder.getPanel();

        addRemoveButtonBar.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,
                                     Color.LIGHT_GRAY),
                                     defaultBorder));
        addRemoveButtonBar.setBackground(new Color(220,215,200));
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        JPanel closeButtonBar = ButtonBarFactory.buildRightAlignedBar(closeButton);
        closeButtonBar.setBorder(defaultBorder);
        // ---------- assemble all component ----------------
        FormLayout MOSizeLayout = new FormLayout("F:P:G",
                                  "P,F:P:G,P,P");
        PanelBuilder MOSizeBuilder = new PanelBuilder(MOSizeLayout);
        MOSizeBuilder.add(MOBuilder.getPanel(), cc.xy(1,1));
        MOSizeBuilder.add(MOSizeTableSclPane, cc.xy(1,2));
        MOSizeBuilder.add(addRemoveButtonBar, cc.xy(1,3));
        MOSizeBuilder.add(closeButtonBar, cc.xy(1,4));

        Container contentPane = MainFrame.getContentPane();
        contentPane.add(MOSizeBuilder.getPanel());
    }

    private void displayTable(){
        MOSizeTableModel = new MyTableModel(rowDataVec, colNameVec);
        MOSizeTableModel.setStartEditColumn(1);
        MOSizeTable.setModel(MOSizeTableModel);
        MOSizeTable.getTableHeader().setReorderingAllowed(false);
        //set the index column background to be grey
        TableColumnModel tcm = MOSizeTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBackground(Color.LIGHT_GRAY); //grey color
        cell.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)cell);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {50,150,150,150,150,150,150,150,150,150,150,150};
        for(int i=0; i < widthSize.length; i++){
            //System.out.println("inside if statement");
            column = MOSizeTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
            if(i==2){
                column.setCellEditor(new DefaultCellEditor(sizeCB));
            }
		 if(i==3) {
                column.setCellEditor(new DefaultCellEditor(artsizeCB));
            }
            if(i==1)
                 column.setCellEditor(new DefaultCellEditor(SetIDCB));
            if(i==4)
                column.setCellEditor(new DefaultCellEditor(ArtIDCB));
            if(i==5)
                column.setCellEditor(new DefaultCellEditor(processCB));
            if(i==6)
                column.setCellEditor(new DefaultCellEditor(dsnCB));
            
            if(i==7)
                column.setCellEditor(new DefaultCellEditor(blendCB));
            if(i==8)
                column.setCellEditor(new DefaultCellEditor(constructionCB));
            if(i==9)
                column.setCellEditor(new DefaultCellEditor(jacquardCB));
            if(i==10)
                column.setCellEditor(new DefaultCellEditor(loomCB));
            if(i==11)
                column.setCellEditor(new DefaultCellEditor(finishwCB));
        }
	
    }
    /********************************************
     * ActionListenter
     *
     ********************************************/
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        // -- Setup Menu --
        if(source == closeButton){
            closeFrame();
        }
        else if(source == addButton){
            int rowCount = MOSizeTableModel.getRowCount();
            Vector newRow = new Vector();
            newRow.add(new Integer(rowCount+1));
            newRow.add("");
            newRow.add("");
            newRow.add("");
            newRow.add("");
            newRow.add("");
            newRow.add("");
            newRow.add("");
            newRow.add(""); 
            newRow.add(""); 
            newRow.add("");
            newRow.add("");
                        
                        
	    MOSizeTableModel.addRow(newRow);
            MOSizeTableModel.setCellEditable(rowCount,1,true);    
	    MOSizeTableModel.setCellEditable(rowCount,2,true);  
            MOSizeTableModel.setCellEditable(rowCount,3,true);  
            MOSizeTableModel.setCellEditable(rowCount,4,true);
            MOSizeTableModel.setCellEditable(rowCount,5,true); 
            MOSizeTableModel.setCellEditable(rowCount,6,true); 
            MOSizeTableModel.setCellEditable(rowCount,7,true); 
            MOSizeTableModel.setCellEditable(rowCount,8,true); 
            MOSizeTableModel.setCellEditable(rowCount,9,true); 
            MOSizeTableModel.setCellEditable(rowCount,10,true); 
            MOSizeTableModel.setCellEditable(rowCount,11,true); 
        }
        else if(source == removeButton){
            int rowCount = MOSizeTableModel.getRowCount();
            if(rowCount > EditableRowIndex)
                MOSizeTableModel.removeLastRow();
        }
        
         else if(source == setid){
           BTrek.getSetDB().showFrame();
        }
        else if(source == setsize){
           BTrek.getSetSize().showFrame();
        }
        else if(source == artsize){
          BTrek.getSize().showFrame();  
        }
        else if(source == design){
            BTrek.getDesignCode().showFrame();
        }
    }
    /********************
     * CLOSING FUNCTION
     ********************/
    private void closeFrame(){
        String value = null;
        String otherValue = null;
        Object newObject;
         newObject = MOSizeTableModel.getValueAt(0, 1).toString()+MOSizeTableModel.getValueAt(0, 2).toString()
                +MOSizeTableModel.getValueAt(0, 3).toString()+MOSizeTableModel.getValueAt(0, 4).toString()+MOSizeTableModel.getValueAt(0, 6).toString();

        if(newObject == null){
            value = "";
        }
        else{
            value = newObject.toString();
            value = value.trim();
        }

        if(MOSizeTableModel.getRowCount() == 1 && value.equals("")){
            //if all the entry are good, allow close of the frame
            MainFrame.setVisible(false);
            BTrek.getMO().refreshSize();
            return;
        }

        //check for empty entry
        for(int i=0; i < MOSizeTableModel.getRowCount(); i++){
            //newObject = MOSizeTableModel.getValueAt(i, 1);
		newObject = MOSizeTableModel.getValueAt(i, 1).toString()+MOSizeTableModel.getValueAt(i, 2).toString()
                +MOSizeTableModel.getValueAt(i, 3).toString()+MOSizeTableModel.getValueAt(i, 4).toString()+MOSizeTableModel.getValueAt(0, 6).toString();
           																									
           // if(newObject == null){
	    if((MOSizeTableModel.getValueAt(i, 1).toString().equals("") || MOSizeTableModel.getValueAt(i, 2).toString().equals("")
                   || MOSizeTableModel.getValueAt(i, 3).toString().equals("") || MOSizeTableModel.getValueAt(i, 4).toString().equals("")|| MOSizeTableModel.getValueAt(i, 6).toString().equals(""))){
                //if one of the entry is empty,
                //prompt user's notification, but will not exit.
                String message = BTrek.getRBString("MOErrEmptyRow");
                JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                return;
            }
            else{
                value = newObject.toString();
                value = value.trim();
                //if(value.equals("")){
		if((MOSizeTableModel.getValueAt(i, 1).toString().equals("") || MOSizeTableModel.getValueAt(i, 2).toString().equals("")
                   || MOSizeTableModel.getValueAt(i, 3).toString().equals("") || MOSizeTableModel.getValueAt(i, 4).toString().equals("")
                                        || MOSizeTableModel.getValueAt(i, 6).toString().equals(""))){
                    //if one of the entry is empty,
                    //prompt user's notification, but will not exit.
                    String message = BTrek.getRBString("MOErrEmptyRow");
                    JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                    return;
                }
            }

            //check for duplicate
            for(int j=0; j < MOSizeTableModel.getRowCount(); j++){
                if(i != j){
                //    newObject = MOSizeTableModel.getValueAt(j,1);
		newObject = MOSizeTableModel.getValueAt(j, 1).toString()+MOSizeTableModel.getValueAt(j, 2).toString()
                +MOSizeTableModel.getValueAt(j, 3).toString()+MOSizeTableModel.getValueAt(j, 4).toString()+MOSizeTableModel.getValueAt(j, 6).toString();
                    if(newObject == null){
                        otherValue = "";
                    }
                    else{
                        otherValue = newObject.toString();
                        otherValue = otherValue.trim();
                    }
                    
                }
            }
        }

        //if all the entry are good, allow close of the frame
        MainFrame.setVisible(false);
        String className = parentPane.getClass().getName();
        //System.out.println("Class Name in MOMat: "+className);
        if(className.equals("com.smartmrt.cuttingRm.MO")){
            BTrek.getMO().refreshSize();
        }
        else if(className.equals("com.smartmrt.cuttingRm.EditMO")){
            BTrek.getEditMO().refreshSize();
        }
        EditableRowIndex = 1; //reset the editable row index to 1 (default)
    }

    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/

    public void showFrame(){
        //refreshTable && sizeComboBox
       refreshComboBox();
	refreshArticleSizeComboBox();
        refreshSetIDComboBox();
        refreshArticleComboBox();
        refreshprocessCB();
         refreshdesignCB();
         refreshblendCB();
         refreshconstructionCB();
         refreshjacquardCB();
         refreshloomCB();
         refreshfinishwCB();							  
        displayTable();
        //call the generic show()
        MainFrame.show();
        if(MainFrame.getState() == Frame.ICONIFIED){
            MainFrame.setState(Frame.NORMAL);
        }
        MainFrame.toFront();
    }

    public void setData(String MONoValue, Vector data){
        MONoTxt.setText(MONoValue);
        rowDataVec = data;
    }

    public void setParent(Object parentPaneObj){
        parentPane = parentPaneObj;
    }

    public void restrictEditRow(int rowIndex){
        EditableRowIndex = rowIndex;		
        MOSizeTableModel.setEditableRowInterval(0,(EditableRowIndex - 1), false); //disable edit
	}
    /**********************
     * Create InternalFrameEventListener
     **********************/
    public void windowOpened(WindowEvent e){
        //Called just after the listened-to internal frame has been shown for the first time.
        //System.out.println("IF opened");
    }

    public void windowClosing(WindowEvent e){
        //Called before it is closed
        //System.out.println("IF closing");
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
            Logger.getLogger(MOSize.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");
    }
    
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}

