/*
 * QtyLotAssign.java
 *
 * Created on January 21, 2010, 2:21 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package com.smartmrt.production;;

import com.smartmrt.BTrek;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.io.*;
import java.sql.*;  //import all the JDBC classes
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
/**
 *
 * @author SMC
 */
public class UnloadAssign extends JFrame implements ActionListener,WindowListener {
    JFrame UnloadAssignFrame;
    JButton exitbutton;
    Container mainpane = getContentPane();
    SimpleInternalFrame rightpane;
    JComboBox MONoCB,designCB,colorCB,sizeCB;
    JTextField designTxt;
    JTextField qtyTxt, cutLotTxt;
    JTextField bufStnTxt,outPcsTxt,inPcsTxt;
    JButton confirmButton,confirmcancelButton;
    JButton cancelButton;
    Vector MOVec = new Vector();
    Vector DesignVec = new Vector();
    Vector MOColorVec = new Vector();
    public static boolean updatecuramt=false; 
    static String prodID,opCode,seqNo;
    
    public static Vector unloadAssignVec =new Vector();
  //original is commented started on line 48 until line 53. fiza 230719  
    String selTicket = "SELECT B.HANGERID from HANGERDB B "+
                       "Where B.ProdLine=? and  B.MONO=? "+
                       "and B.DESIGNCODE=? and B.DESIGNCOLOR=? and B.DESIGNSIZE=? " ;
    
    static String MOSelQuery = "SELECT MONo, DesignNo "+
            "FROM mo WHERE MODate >=? AND MODate <? AND Status='PROD' ORDER BY MONo";
//    end of editing by fiza 230719
    static String MOSelByDesignQuery = "SELECT MONo, DesignNo "+
            "FROM mo WHERE MODate >=? AND MODate <? AND Status='PROD' AND DesignNo like ? ORDER BY MONo";
    
    static String ColorSelQuery = "SELECT DesignColor "+
            "FROM MOQUANTITY WHERE MONo=? ORDER BY DesignColor";
    
    static String SizeSelQuery = "SELECT Sizes "+
            "FROM MOQUANTITY WHERE MONo=? ORDER BY SeqNo";
    
    static String updLoadQtyQuery = "UPDATE Production SET LoadQty=?  "+
                                    "WHERE ProdID=? AND MONO=? AND DesignColor=? AND DesignSize=? AND DesignCode=? ";// AND ProdLine=?";

    String MONoCBQuery = "SELECT MONO FROM MO ORDER BY MONO";
    String designCodeCBQuery = "SELECT DesignCode FROM design ORDER BY DesignCode";
    String colorCBQuery = "SELECT Color FROM Color_DB ORDER BY Color";
    String sizeCBQuery = "SELECT Sizes FROM Size_DB ORDER BY Sizes";
    
    static PreparedStatement psSelTicket;
    static PreparedStatement psDesignCodeQuery;
    static PreparedStatement psMONoCBQuery;
    static PreparedStatement pscolorCBQuery;
    static PreparedStatement pssizeCBQuery;
   //original was edited line 78. change to normal by fiza 230719 
    static PreparedStatement psMOSelQuery;
    static PreparedStatement psMOSelByDesignQuery;
    static PreparedStatement psColorSelQuery;
    static PreparedStatement psSizeSelQuery;
    static PreparedStatement psUpdLoadQtyQuery;
    
    public UnloadAssign() {
        super(BTrek.getRBString("UnloadFrameTitle"));
        UnloadAssignFrame = this;
        this.addWindowListener(this);
        this.setResizable(false);
        initialiase();
        createContent();
        pack();
        setResizable(false);
	int frameWidth = UnloadAssignFrame.getWidth();
        int frameHeight = UnloadAssignFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }
    
    private void initialiase(){
        //execute the prestatement
        try{
            psMONoCBQuery = BTrek.getMasterDB().getPreStat(MONoCBQuery);
            psDesignCodeQuery = BTrek.getMasterDB().getPreStat(designCodeCBQuery);
            pscolorCBQuery = BTrek.getMasterDB().getPreStat(colorCBQuery);
            pssizeCBQuery = BTrek.getMasterDB().getPreStat(sizeCBQuery);
            //original was commented line 112 n 113. edit by fiza 230719
            psMOSelQuery = BTrek.getMasterDB().getPreStat(MOSelQuery);
            psMOSelByDesignQuery = BTrek.getMasterDB().getPreStat(MOSelByDesignQuery);
            psColorSelQuery = BTrek.getMasterDB().getPreStat(ColorSelQuery);
            psSizeSelQuery = BTrek.getMasterDB().getPreStat(SizeSelQuery);
            psUpdLoadQtyQuery = BTrek.getMasterDB().getPreStat(updLoadQtyQuery); //original was commented. edit by fiza 230719
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent() {
        Container contentPane = UnloadAssignFrame.getContentPane();
        MONoCB = new JComboBox();
        MONoCB.setMaximumRowCount(5);
        MONoCB.addActionListener(this);
        designTxt = new JTextField();
        designTxt.setEditable(false);
        colorCB = new JComboBox();
        colorCB.setMaximumRowCount(5);
        colorCB.addActionListener(this);
        sizeCB = new JComboBox();
        sizeCB.setMaximumRowCount(5);
        sizeCB.addActionListener(this);
        
        qtyTxt = new JTextField();
        qtyTxt.setEditable(true);
        qtyTxt.addActionListener(this);
        
        cutLotTxt = new JTextField();
        cutLotTxt.setEditable(false);//orginal true
        cutLotTxt.addActionListener(this);
        
        bufStnTxt = new JTextField();
        bufStnTxt.setEditable(false);
        bufStnTxt.addActionListener(this);

        outPcsTxt = new JTextField();
        outPcsTxt.setEditable(true);
        outPcsTxt.addActionListener(this);
        
        inPcsTxt = new JTextField();
        inPcsTxt.setEditable(false);
        inPcsTxt.addActionListener(this);
        
        confirmButton = new JButton("Confirm");
        confirmButton.addActionListener(this);
        
        confirmcancelButton= new JButton("Cancel");
        confirmcancelButton.addActionListener(this);
//        FormLayout prodInfoForm = new FormLayout("5dlu, R:50dlu, 5dlu, 80dlu, 5dlu, "+  // first set
//                "R:P, 5dlu, 75dlu, 5dlu, "+ 							// second set
//                "R:P, 5dlu, 60dlu, 1dlu, F:14dlu, 5dlu, R:P, 2dlu,"+  // third set
//                "15dlu, 1dlu, 60dlu, 55dlu",                          // fourth set
//                "8dlu, F:P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P");
        
        FormLayout prodInfoForm = new FormLayout("10dlu, p, 5dlu, 80dlu"+ 							// second set
                ",10dlu",                          // fourth set
                "8dlu, F:P, 3dlu, P, 3dlu, P, 3dlu, P, 8dlu");
        PanelBuilder prodInfoBuilder = new PanelBuilder(prodInfoForm);
        CellConstraints cc = new CellConstraints();
                
        prodInfoBuilder.addLabel("Bufffer Stn No", cc.xy(2,2));
        prodInfoBuilder.add(bufStnTxt, cc.xy(4,2));
        
//        prodInfoBuilder.addLabel(BTrek.getRBString("MODesign"), cc.xy(6,2));
//        prodInfoBuilder.add(designTxt, cc.xy(8,2));
        
        prodInfoBuilder.addLabel("Unload Quantity", cc.xy(2,4));
        prodInfoBuilder.add(outPcsTxt, cc.xy(4,4));
//
//        prodInfoBuilder.addLabel(BTrek.getRBString("CSDBSize"), cc.xy(6,4));
//        prodInfoBuilder.add(sizeCB, cc.xy(8,4));
        
        prodInfoBuilder.addLabel("Buffer Balance", cc.xy(2,6));
        prodInfoBuilder.add(inPcsTxt, cc.xy(4,6));
        
        prodInfoBuilder.add(confirmButton, cc.xy(2,8));
        prodInfoBuilder.add(confirmcancelButton, cc.xy(4,8));
        
        prodInfoBuilder.setBorder(BorderFactory.createLineBorder(Color.BLACK,1,false));
        //mainpane.add(prodInfoBuilder.getPanel());
        contentPane.add(prodInfoBuilder.getPanel());
        

//        exitbutton = new JButton(BTrek.getRBString("CloseButton"));
//        exitbutton.addActionListener(this);
//        FormLayout mainformLayout = new FormLayout(
//                                        "0dlu,100dlu,60dlu,4dlu,p,4dlu,100dlu,60dlu,0dlu",
//                                        "0dlu,p,3dlu, "+
//                                        "p,5dlu, p, 5dlu, p, 5dlu, p, 5dlu, p, 5dlu, p, 5dlu");
//        
//        PanelBuilder mainbuilder = new PanelBuilder(mainformLayout);
//        CellConstraints cc = new CellConstraints();
//        mainbuilder.add(exitbutton, cc.xy(3,10));
//        rightpane();	//create right internal frame
//        mainbuilder.add(rightpane, cc.xywh(2,2,8,1));
//        mainbuilder.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
//        mainpane.add(mainbuilder.getPanel());
    }
    
    private void rightpane() {
       rightpane = new SimpleInternalFrame(BTrek.getRBString("QLAReg"));
        MONoCB = new JComboBox();
        MONoCB.setMaximumRowCount(5);
        MONoCB.addActionListener(this);
        designTxt = new JTextField();
        designTxt.setEditable(false);
        colorCB = new JComboBox();
        colorCB.setMaximumRowCount(5);
        colorCB.addActionListener(this);
        sizeCB = new JComboBox();
        sizeCB.setMaximumRowCount(5);
        sizeCB.addActionListener(this);
        
        qtyTxt = new JTextField();
        qtyTxt.setEditable(true);
        qtyTxt.addActionListener(this);
        
        cutLotTxt = new JTextField();
        cutLotTxt.setEditable(false);//orginal true
        cutLotTxt.addActionListener(this);
        
        bufStnTxt = new JTextField();
        bufStnTxt.setEditable(false);
        bufStnTxt.addActionListener(this);

        outPcsTxt = new JTextField();
        outPcsTxt.setEditable(true);
        outPcsTxt.addActionListener(this);
        
        inPcsTxt = new JTextField();
        inPcsTxt.setEditable(true);
        inPcsTxt.addActionListener(this);
        
        confirmButton = new JButton(BTrek.getRBString("RegButton"));
        confirmButton.addActionListener(this);
        
//        FormLayout prodInfoForm = new FormLayout("5dlu, R:50dlu, 5dlu, 80dlu, 5dlu, "+  // first set
//                "R:P, 5dlu, 75dlu, 5dlu, "+ 							// second set
//                "R:P, 5dlu, 60dlu, 1dlu, F:14dlu, 5dlu, R:P, 2dlu,"+  // third set
//                "15dlu, 1dlu, 60dlu, 55dlu",                          // fourth set
//                "8dlu, F:P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P");
        
        FormLayout prodInfoForm = new FormLayout("5dlu, R:50dlu, 5dlu, 80dlu, 5dlu, "+  // first set
                "R:P, 5dlu, 75dlu, 5dlu, "+ 							// second set
                "R:P",                          // fourth set
                "8dlu, F:P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P");
        PanelBuilder prodInfoBuilder = new PanelBuilder(prodInfoForm);
        CellConstraints cc = new CellConstraints();
                
        prodInfoBuilder.addLabel("Bufffer Stn", cc.xy(2,2));
        prodInfoBuilder.add(bufStnTxt, cc.xy(4,2));
        
//        prodInfoBuilder.addLabel(BTrek.getRBString("MODesign"), cc.xy(6,2));
//        prodInfoBuilder.add(designTxt, cc.xy(8,2));
        
        prodInfoBuilder.addLabel("Call OutPcs", cc.xy(2,4));
        prodInfoBuilder.add(outPcsTxt, cc.xy(4,4));
//
//        prodInfoBuilder.addLabel(BTrek.getRBString("CSDBSize"), cc.xy(6,4));
//        prodInfoBuilder.add(sizeCB, cc.xy(8,4));
        
        prodInfoBuilder.addLabel("In Pcs", cc.xy(2,6));
        prodInfoBuilder.add(inPcsTxt, cc.xy(4,6));
        
        prodInfoBuilder.add(confirmButton, cc.xy(4,10));
        
        JPanel rightpaneContent = new JPanel(prodInfoForm);
        rightpaneContent.setLayout(new BorderLayout());
        rightpaneContent.add(prodInfoBuilder.getPanel(),BorderLayout.NORTH);
        rightpane.setContent(rightpaneContent);
    }

    private void refreshCombo(){
         
        Vector resultMOVec, resultDesignVec, resultColorVec, resultSizeVec;
        DefaultComboBoxModel resultMOModel, resultDesignModel, resultColorModel, resultSizeModel;
        try{
            //refresh CB
            resultMOVec = BTrek.getMasterDB().preQueryToVector(psMONoCBQuery);
            resultMOModel = new DefaultComboBoxModel(resultMOVec);
            MONoCB.setModel(resultMOModel);
            MONoCB.setSelectedIndex(-1);
            
            resultColorVec = BTrek.getMasterDB().preQueryToVector(pscolorCBQuery);
            resultColorModel = new DefaultComboBoxModel(resultColorVec);
            colorCB.setModel(resultColorModel);
            colorCB.setSelectedIndex(-1);
            
            resultSizeVec = BTrek.getMasterDB().preQueryToVector(pssizeCBQuery);
            resultSizeModel = new DefaultComboBoxModel(resultSizeVec);
            sizeCB.setModel(resultSizeModel);
            sizeCB.setSelectedIndex(-1);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }  
    }
     
    private void refreshField(){
        qtyTxt.setText("0");
        cutLotTxt.setText("");
}
    /**********************************************
     * searchTicket Button Action
     *********************************************/
    
        private void saveQty(){
            int outQuantity = Integer.parseInt(outPcsTxt.getText().trim());
            int stnID= Integer.parseInt(bufStnTxt.getText().trim());
            int inPcsQty= Integer.parseInt(inPcsTxt.getText().trim());
            
            if(outQuantity>inPcsQty)
            {
                JOptionPane.showMessageDialog(null,"Out Quantity cannot be greater than In Quantity", BTrek.getRBString("Message"), 1);
                return;
            }
            else
            {
                Vector vecRow = new Vector();
                vecRow.add(seqNo);
                vecRow.add(opCode);
                vecRow.add(prodID);
                vecRow.add(stnID);
                vecRow.add(inPcsQty);
                vecRow.add(outQuantity);
                //added by fiza 230719 start from line 357 until 374
                
                for(int i=0; i< unloadAssignVec.size(); i++)
                {
                    Vector unloadAssignVecRow  = (Vector) unloadAssignVec.elementAt(i);
                    
                    String curSeq, curOpcode, curProdId; int curstnId, curInpcQty;
                    curSeq=curOpcode=curProdId=""; curstnId=curInpcQty=0;
                    
                    curSeq = unloadAssignVecRow.elementAt(0).toString();
                    curOpcode = unloadAssignVecRow.elementAt(1).toString();
                    curProdId = unloadAssignVecRow.elementAt(2).toString();
                    curstnId = Integer.parseInt(unloadAssignVecRow.elementAt(3).toString());
                    curInpcQty = Integer.parseInt(unloadAssignVecRow.elementAt(4).toString());
                    
                    if(seqNo.equals(curSeq) && opCode.equals(curOpcode) && prodID.equals(curProdId) && stnID == curstnId && inPcsQty == curInpcQty)
                        unloadAssignVec.remove(i);
                    
                    
                }
                //end of added by fiza 230719
                unloadAssignVec.add(vecRow);
                
                closeFrame();
            }   
           // BTrek.getProdAssign().showFrame();
    }
  
    public void showFrame() {
        refreshCombo();
        refreshField();
        setLocation (200,200);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == MONoCB){
                //display corresponding design
            int selIndex = MONoCB.getSelectedIndex();
            if(selIndex >= 0){
                designTxt.setText(DesignVec.elementAt(selIndex).toString());
                MONoChange();
            }
        }
        else if (source == confirmButton){
            updatecuramt=true;
            saveQty();
        }
        else if(source == exitbutton){
             updatecuramt=false;
            closeFrame();
        }
        else if(source==confirmcancelButton){
            updatecuramt=false;
            closeFrame();
        }
    }
    
    private void MONoChange(){
        retrieveColor();
        retrieveSize();
    }

    private void retrieveColor(){
        try{
            if(MONoCB.getSelectedIndex() > -1){
                psColorSelQuery.setString(1, MONoCB.getSelectedItem().toString());
                Vector colorSelVec = BTrek.getMasterDB().preQueryToVector(psColorSelQuery);
                DefaultComboBoxModel colorModel = new DefaultComboBoxModel(colorSelVec);
                colorCB.setModel(colorModel);  
            }
        } catch (Exception ex){ 
            JOptionPane.showMessageDialog(null, BTrek.getRBString("RetrieveColor")+"\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }
        
    private void retrieveSize(){
        try{
            if(MONoCB.getSelectedIndex() > -1){
                psSizeSelQuery.setString(1, MONoCB.getSelectedItem().toString());
                Vector sizeSelVec = BTrek.getMasterDB().preQueryToVector(psSizeSelQuery);
                
                DefaultComboBoxModel sizeModel = new DefaultComboBoxModel(sizeSelVec);
                sizeCB.setModel(sizeModel);
            }
        } catch (Exception ex){ 
            JOptionPane.showMessageDialog(null, BTrek.getRBString("RetrieveSize")+"\n" +ex, BTrek.getRBString("Message"), 1);
        }
    }    

    //error checks
    //old ID empty
    //new ID empty
    //same ID
    //changing confirmation
    //old ID not in database
    public void directLoad(String stnId,int curAmt,int outAmt,String prodid,String opcode,String seqno){
       //String curAmtStr=String.valueOf(curAmt);
        // modify the MONoCB to only MONOSel
      //  MOVec.clear();
      //  DesignVec.clear();
      //  MOVec.add(MONoSel);
      //  DesignVec.add(designSel);
        
     //   DefaultComboBoxModel MOModel = new DefaultComboBoxModel(MOVec);
     //   MONoCB.setModel(MOModel);
        //active the other Combobox
   //     MONoChange();
        
        prodID=prodid;
        opCode=opcode;
        seqNo=seqno;
        
        bufStnTxt.setText(stnId);
        inPcsTxt.setText(String.valueOf(curAmt));
        outPcsTxt.setText(String.valueOf(outAmt));
        
      //  colorCB.setSelectedItem(colorSel);
      //  sizeCB.setSelectedItem(sizeSel);
       // qtyTxt.setText(addqty);
        //cutLotTxt.setText("");
        //show frame
        //setVisible(true);
        //QtyLotAssignFrame.show();
       BTrek.getUnloadAssign().setAlwaysOnTop(true);
        //BTrek.getUnloadAssign().toFront();
        UnloadAssignFrame.toFront();
        UnloadAssignFrame.show();
        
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
        BTrek.getUnloadAssign().setAlwaysOnTop(false);
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(UnloadAssign.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
      //System.out.println("IF actived");
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }

    private void closeFrame(){
        setVisible(false);
    }
}

