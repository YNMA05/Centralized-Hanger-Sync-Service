// $Id: MOSubPart.java,v 1.5 2006/01/19 00:56:04 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 15 April 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software: Menufacturing Order/Material Part Model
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

public class MOSubPart extends JFrame
            implements ActionListener, WindowListener
{
    Object parentPane;
    JFrame MainFrame;

    static int tableWidth = 600;
    static int tableHeight = 150;

    static int largestSubPart;

    Vector colNameVec = new Vector();
    Vector rowDataVec = new Vector();

    Vector MatVec = null;
    Vector SubPartVec = null;

    JTextField MONoTxt;
    JTable MOSubPartTable;
    MyTableModel MOSubPartTableModel;
    PanelBuilder MOMatBuilder;

    JScrollPane MOSubPartTableSclPane;
    JButton addButton, removeButton, closeButton;
    //constructor

    public MOSubPart(){
        super(BTrek.getRBString("MOSPartTitle"));
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        MainFrame = this;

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

    /**********************************************************************
     * main function call of this class that creates the GUI interface for
     * main code database access
     **********************************************************************/
    private void createContent (){
        // --------- building MO No display ---------------
        MONoTxt = new JTextField();
        MONoTxt.setEditable(false);

        FormLayout MOLayout = new FormLayout("P,4dlu,80dlu",
                                             "P");
        PanelBuilder MOBuilder = new PanelBuilder(MOLayout);
        CellConstraints cc = new CellConstraints();
        MOBuilder.setDefaultDialogBorder();
        MOBuilder.addLabel(BTrek.getRBString("MONoL"), cc.xy(1,1));
        MOBuilder.add(MONoTxt, cc.xy(3,1));
        // --------- building Sub part table ---------------
        MOSubPartTable = new JTable();
        MOSubPartTableSclPane = new JScrollPane(MOSubPartTable);
        MOSubPartTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        MOSubPartTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        MOSubPartTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                        Color.LIGHT_GRAY));
        MOSubPartTableSclPane.getViewport().setBackground(Color.WHITE);
        // --------- building add/remove entry and close button ---------------
        String addIconPath = BTrek.getIconPath()+"16x16/add.gif";
        ImageIcon addIcon = new ImageIcon(addIconPath);
        addButton = new JButton(addIcon);
        addButton.addActionListener(this);

        String removeIconPath = BTrek.getIconPath()+"16x16/remove.gif";
        ImageIcon removeIcon = new ImageIcon(removeIconPath);
        removeButton = new JButton(removeIcon);
        removeButton.addActionListener(this);

        EmptyBorder defaultBorder = new EmptyBorder(5,5,5,5);

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGlue();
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
        FormLayout MOMatLayout = new FormLayout("F:P:G",
                                                "P,F:P:G,P,P");
        MOMatBuilder = new PanelBuilder(MOMatLayout);
        MOMatBuilder.add(MOBuilder.getPanel(), cc.xy(1,1));
        MOMatBuilder.add(MOSubPartTableSclPane, cc.xy(1,2));
        MOMatBuilder.add(addRemoveButtonBar, cc.xy(1,3));
        MOMatBuilder.add(closeButtonBar, cc.xy(1,4));

        Container contentPane = MainFrame.getContentPane();
        contentPane.add(MOMatBuilder.getPanel());
    }

    private void setColRowVec(){
        colNameVec.clear();
        //find the largest number of the SubPart
        largestSubPart = 0;
        int numSubPart;
        //System.out.println("\nSubPartVec: "+SubPartVec);
        for(int i=0; i < SubPartVec.size(); i++){
            numSubPart = ((Vector)SubPartVec.elementAt(i)).size();
            //System.out.println("columnSize in row "+(i+1)+": "+numSubPart);
            if(largestSubPart < numSubPart){
                largestSubPart = numSubPart;
            }
        }
        //System.out.println("LargestSubPart: "+largestSubPart);
        colNameVec.add(BTrek.getRBString("MOMPartNo"));
        colNameVec.add(BTrek.getRBString("MOMPartL"));
        for(int i=0; i < largestSubPart; i++){
            colNameVec.add(String.valueOf(i+1));
        }
        rowDataVec.clear();
        //first create a valid data vector
        Vector newRow;
        for(int j=0; j < MatVec.size(); j++){
            newRow = (Vector)((Vector)MatVec.elementAt(j)).clone();
            for(int i=0; i < largestSubPart; i++){
                newRow.add("");
            }
            rowDataVec.add(newRow);
        }
        //replace with the actual data (variable size double vector)
        Vector currentRow;
        for(int j=0; j < SubPartVec.size(); j++){
            currentRow = (Vector)SubPartVec.elementAt(j);
            for(int i=0; i < currentRow.size(); i++){
                //replace with the actual data
                ((Vector)rowDataVec.elementAt(j)).setElementAt(currentRow.elementAt(i),i+2);
            }
        }
    }

    private void displayTable(){
        MOSubPartTableModel = new MyTableModel(rowDataVec, colNameVec);
        MOSubPartTableModel.setStartEditColumn(2);
        MOSubPartTable.setModel(MOSubPartTableModel);
        MOSubPartTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        MOSubPartTable.getTableHeader().setReorderingAllowed(false);

        //set the index column background to be grey
        TableColumnModel tcm = MOSubPartTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer cell_0 = new DefaultTableCellRenderer();
        cell_0.setBackground(Color.LIGHT_GRAY); //grey color
        cell_0.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)cell_0);

        tc = tcm.getColumn(1);
        DefaultTableCellRenderer cell_1 = new DefaultTableCellRenderer();
        cell_1.setBackground(Color.GRAY); //grey color
        cell_1.setForeground(Color.WHITE);
        tc.setCellRenderer((TableCellRenderer)cell_1);

        //adjust the column width
        TableColumn column = null;
        for(int i=0; i < MOSubPartTable.getColumnCount(); i++){
            //System.out.println("inside if statement");
            column = MOSubPartTable.getColumnModel().getColumn(i);
            if(i==0)
                column.setPreferredWidth(30);
            else
                column.setPreferredWidth(100);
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
            largestSubPart ++;
            colNameVec.add(String.valueOf(largestSubPart));
            for(int i=0; i < rowDataVec.size(); i++){
                ((Vector)rowDataVec.elementAt(i)).add("");
            }
            displayTable();
        }
        else if(source == removeButton){
            int colCount = MOSubPartTableModel.getColumnCount();
            if(largestSubPart > 1){
                colNameVec.removeElementAt(colCount-1);
                for(int i=0; i < rowDataVec.size(); i++){
                    ((Vector)rowDataVec.elementAt(i)).removeElementAt(colCount-1);
                }
                largestSubPart --;
                displayTable();
            }
        }
    }
    /********************
     * CLOSING FUNCTION
     ********************/
    private void closeFrame(){
        String value = null;
        String otherValue = null;
        boolean emptyflag = true;
        //validate the entry

        for(int i=0; i < MOSubPartTableModel.getRowCount(); i++){
            emptyflag = true; //reset empty for every row
            //check for duplicate in the same row
            for(int j=2; j < MOSubPartTableModel.getColumnCount(); j++){
                value = MOSubPartTableModel.getValueAt(i, j).toString();
                value = value.trim();
                if(!value.equals("")){
                    emptyflag = false;

                    for(int k=2; k < MOSubPartTableModel.getColumnCount(); k++){
                        if(j!=k){
                            otherValue = MOSubPartTableModel.getValueAt(i,k).toString();
                            otherValue = otherValue.trim();
                            if(value.equals(otherValue)){
                                //prompt user's notification if there is a duplicate.
                                String message = BTrek.getRBString("MOErrRepeatRow");
                                JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                                return;
                            }
                        }
                    }
                }
            }
            //check for empty entry in the row
            if(emptyflag){
                //if one of the entry is empty,
                //prompt user's notification, but will not exit.
                String message = BTrek.getRBString("MOErrEmptyRow");
                JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                return;
            }
        }
        //if all the entry are good, set the new SubPartVec and allow close of the frame
        SubPartVec.clear();
        Vector newRow;
        for(int i=0; i < MOSubPartTableModel.getRowCount(); i++){
            newRow = new Vector();
            for(int j=2; j < MOSubPartTableModel.getColumnCount(); j++){
                value = MOSubPartTableModel.getValueAt(i,j).toString();
                value = value.trim();
                if(!value.equals("")){
                    newRow.add(value);
                }
            }
            SubPartVec.add(newRow);
        }
        MainFrame.setVisible(false);
        String className = parentPane.getClass().getName();
        //System.out.println("Class Name in MOMat: "+className);
        if(className.equals("com.smartmrt.cuttingRm.MO")){
            BTrek.getMO().refreshMaterialPart();
        }
        else if(className.equals("com.smartmrt.cuttingRm.EditMO")){
            BTrek.getEditMO().refreshMaterialPart();
        }
    }
    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame(){
        //retrive and reset the data
        setColRowVec();
        //refreshTable
        displayTable();
        //call the generic show()
        MainFrame.show();
        if(MainFrame.getState() == Frame.ICONIFIED){
            MainFrame.setState(Frame.NORMAL);
        }
        MainFrame.toFront();
    }

    public void setData(String MONoValue, Vector MatData, Vector SubPartData){
        MONoTxt.setText(MONoValue);
        MatVec = MatData;
        SubPartVec = SubPartData;
        //System.out.println("\nMatVec: "+MatVec);
        //System.out.println("SubPartVec: "+SubPartVec);
    }

    public void setParent(Object parentPaneObj){
        parentPane = parentPaneObj;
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
            Logger.getLogger(MOSubPart.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //System.out.println("IF actived");
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}

