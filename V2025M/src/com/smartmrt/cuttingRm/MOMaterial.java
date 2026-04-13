// $Id: MOMaterial.java,v 1.5 2006/01/19 00:56:04 Singapore Machinery Exp $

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
import javax.swing.event.*;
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

public class MOMaterial extends JFrame
            implements ActionListener, WindowListener
{
    Object parentPane;

    JFrame MainFrame;

    static int tableWidth = 250;
    static int tableHeight = 150;

    Vector colNameVec = new Vector();
    Vector rowDataVec = null;

    JTextField MONoTxt;
    JTable MOMatTable;
    MyTableModel MOMatTableModel;

    JScrollPane MOMatTableSclPane;
    JButton addButton, removeButton, closeButton;

    //constructor

    public MOMaterial(){
        super(BTrek.getRBString("MOMPartTitle"));
        this.addWindowListener(this);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        MainFrame = this;

        initVar();
        createContent();
        pack();

        int frameWidth = MainFrame.getWidth();
        int frameHeight = MainFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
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
        colNameVec.add(BTrek.getRBString("MOMPartNo"));
        colNameVec.add(BTrek.getRBString("MOMPartL"));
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

        // --------- building Material part table ---------------

        MOMatTable = new JTable();
        MOMatTableSclPane = new JScrollPane(MOMatTable);
        MOMatTableSclPane.setPreferredSize(new Dimension(tableWidth,tableHeight));
        MOMatTableSclPane.setMinimumSize(new Dimension(tableWidth,tableHeight));
        MOMatTableSclPane.setBorder(new MatteBorder(1,0,1,0,
                                    Color.LIGHT_GRAY));
        MOMatTableSclPane.getViewport().setBackground(Color.WHITE);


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
        PanelBuilder MOMatBuilder = new PanelBuilder(MOMatLayout);
        MOMatBuilder.add(MOBuilder.getPanel(), cc.xy(1,1));
        MOMatBuilder.add(MOMatTableSclPane, cc.xy(1,2));
        MOMatBuilder.add(addRemoveButtonBar, cc.xy(1,3));
        MOMatBuilder.add(closeButtonBar, cc.xy(1,4));

        Container contentPane = MainFrame.getContentPane();
        contentPane.add(MOMatBuilder.getPanel());

    }

    private void displayTable(){
        MOMatTableModel = new MyTableModel(rowDataVec, colNameVec);
        MOMatTableModel.setStartEditColumn(1);
        MOMatTable.setModel(MOMatTableModel);
        MOMatTable.getTableHeader().setReorderingAllowed(false);

        //set the index column background to be grey
        TableColumnModel tcm = MOMatTable.getColumnModel();
        TableColumn tc = tcm.getColumn(0);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBackground(Color.LIGHT_GRAY); //grey color
        cell.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)cell);

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {50,200};
        for(int i=0; i < widthSize.length; i++){
            //System.out.println("inside if statement");
            column = MOMatTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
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
            int rowCount = MOMatTableModel.getRowCount();
            Vector newRow = new Vector();
            newRow.add(new Integer(rowCount+1));
            newRow.add("");

            MOMatTableModel.addRow(newRow);
        }
        else if(source == removeButton){
            int rowCount = MOMatTableModel.getRowCount();
            if(rowCount > 1)
                MOMatTableModel.removeLastRow();

        }

    }

    /********************
     * CLOSING FUNCTION
     ********************/
    private void closeFrame(){
        String value = null;
        String otherValue = null;

        for(int i=0; i < MOMatTableModel.getRowCount(); i++){

            //check for empty entry
            value = MOMatTableModel.getValueAt(i, 1).toString();
            value = value.trim();
            if(value.equals("")){
                //if one of the entry is empty,
                //prompt user's notification, but will not exit.
                String message = BTrek.getRBString("MOErrEmptyRow");;
                JOptionPane.showMessageDialog(MainFrame, message, BTrek.getRBString("Message"), 1);
                return;
            }

            //check for duplicate
            for(int j=0; j < MOMatTableModel.getRowCount(); j++){
                if(i != j){
                    otherValue = MOMatTableModel.getValueAt(j,1).toString();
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

        //if all the entry are good, allow close of the frame
        MainFrame.setVisible(false);
        String className = parentPane.getClass().getName();
        //System.out.println("Class Name in MOMat: "+className);
        if(className.equals("com.smartmrt.cuttingRm.MO")){
            BTrek.getMO().refreshMaterialPart();
            BTrek.getMO().readjustSubPart();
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
        //refreshTable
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
            Logger.getLogger(MOMaterial.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

}

