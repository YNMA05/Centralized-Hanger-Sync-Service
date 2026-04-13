/*********************************************************
 * Created by Singapore Machinery
 * Date: July 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.inspection;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import javax.swing.*;
import java.util.*;
import java.util.Set.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class OpTable extends JFrame
{ //OperationSkill
    String stationID;
    Vector opTableVec;
    JPanel allStationPane;
    JTable OpTable;
    JScrollPane OpDBSclPane;
    //******** GUI variable
    JFrame OperationTableFrame;
    OpTable(Vector opVec, String station){
        opTableVec=opVec;
        stationID=station;
        allStationPane= new JPanel();
        OperationTableFrame= this;
        createContent();
        pack();

        int frameWidth = OperationTableFrame.getWidth();
        int frameHeight = OperationTableFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);

        setVisible(true);
    }

    /*********************************************
    *  Create components
    *********************************************/
    public void createContent()
    {
        Container contentPane = OperationTableFrame.getContentPane();
        JPanel framePane = new JPanel();
        framePane.setLayout(new BorderLayout());
        //create and show database table
        OpTable = new JTable();
        OpDBSclPane = new JScrollPane(OpTable);
        OpDBSclPane.setPreferredSize(new Dimension(400,400));
        OpDBSclPane.setBorder(new MatteBorder(0,1,1,1, Color.LIGHT_GRAY));
        OpDBSclPane.getViewport().setBackground(Color.WHITE);
        framePane.add(OpDBSclPane,BorderLayout.CENTER);
        displayTable(opTableVec, stationID);
        contentPane.add(framePane);
        OperationTableFrame.setTitle(BTrek.getRBString("OLTFrameTitle")+" "+stationID);
    }

    /*********************************************
    *  Display opTable
    *********************************************/
    public void displayTable(Vector op, String sta)
    {
        Vector colName= new Vector();
        colName.add(BTrek.getRBString("TCMODesign"));
        colName.add(BTrek.getRBString("TCODBOpCode"));
        colName.add(BTrek.getRBString("TCODBDesc"));
        OpTable.setModel(new MyTableModel(op, colName));
        OpTable.getTableHeader().setReorderingAllowed(false);
        //adjust the column width
        TableColumn column = null;
        TableColumnModel tcm = OpTable.getColumnModel();
        TableColumn tc = tcm.getColumn(1);

        int [] widthSize = {80,80,150};
        for(int i=0; i < widthSize.length; i++){
            column = OpTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]);
            if(i==0 || i==1){
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                tc.setCellRenderer((TableCellRenderer)colRenderer);
            }
        }
    }

    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/
    public void showFrame(Vector opVec, String station){
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(OpTable.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //call the generic show()
        opTableVec= opVec;
        stationID= station;

        displayTable(opTableVec, stationID);
        OperationTableFrame.setTitle(BTrek.getRBString("OLTFrameTitle")+" "+stationID);
        OperationTableFrame.show();

        if(OperationTableFrame.getState() == Frame.ICONIFIED){
            OperationTableFrame.setState(Frame.NORMAL);
        }
        OperationTableFrame.toFront();
    }
}
