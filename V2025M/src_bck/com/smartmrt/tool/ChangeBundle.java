// $Id: ChangeBundle.java,v 1.6 2006/07/05 01:50:13 Singapore Machinery Exp $
//ammend by su su on 16/07/2012 Tue for search by ticket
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
import java.util.*;
import java.io.*;
import java.sql.*;  //import all the JDBC classes
import com.jgoodies.swing.panels.SimpleInternalFrame;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class ChangeBundle extends JFrame implements ActionListener,WindowListener {

    JFrame ChangeBundleFrame;
    JButton changebutton;
    JButton exitbutton;
    JTextField oldfield = new JTextField(16);
    JTextField newfield = new JTextField(16);
    Container mainpane = getContentPane();
    SimpleInternalFrame topPane;
    SimpleInternalFrame leftpane;
    SimpleInternalFrame rightbottompane;
    SimpleInternalFrame rightpane;
    
    Vector storedOldBundle;
    String oldCardID;
    String newCardID;
    String inputID;
    String outputID;
    
    JComboBox MONoCB,designCB,colorCB,sizeCB;
    JTextField ticketNoTxt, bundleIDTxt;
    JButton searchTicketButton;
//    String selTicket = "SELECT B.BundleID "+
//                       "from BUNDLE B "+
//                       "Where B.ProdLine=? and  B.MONO=? "+
//                       "and B.DESIGNCODE=? and B.DESIGNCOLOR=? and B.DESIGNSIZE=? and " +
//                       "B.BUNDLENO=LB.BUNDLENO and  B.MONO=LB.MONO and B.DESIGNCODE=LB.DESIGNCODE and " +
//                       "B.DESIGNCOLOR=LB.DESIGNCOLOR and B.DESIGNSIZE=LB.DESIGNSIZE " ;
    
    String selTicket = "SELECT B.HANGERID from HANGERDB B \n" +
                        "Where B.ProdLine=? and  B.MONO=? \n" +
                        "and B.DESINGCODE=? and B.COLORCODE=? and B.SIZECODE=?";
    
    String MONoCBQuery = "SELECT MONO FROM MO ORDER BY MONO";
    String designCodeCBQuery = "SELECT DesignCode FROM design ORDER BY DesignCode";
    String colorCBQuery = "SELECT Color FROM Color_DB ORDER BY Color";
    String sizeCBQuery = "SELECT Sizes FROM Size_DB ORDER BY Sizes";
    String selectBundleno = "SELECT HANGERNO, MONO, COLORCODE, SIZECODE FROM HANGERDB WHERE HANGERID = ? ";
    static PreparedStatement psSelTicket;
    static PreparedStatement psDesignCodeQuery;
    static PreparedStatement psMONoCBQuery;
    static PreparedStatement pscolorCBQuery;
    static PreparedStatement pssizeCBQuery;
    static PreparedStatement psSelectBundleno;
    
    public ChangeBundle() {
        super(BTrek.getRBString("CBunFrameTitle"));
        ChangeBundleFrame = this;
        this.addWindowListener(this);
        this.setResizable(false);

//        BTrek.getSerialConnection().regCOMRecv(this);
        initialiase();
        createContent();
        pack();
    }
    
    private void initialiase(){
        //execute the prestatement
        try{
            psSelTicket = BTrek.getMasterDB().getPreStat(selTicket);
            psMONoCBQuery = BTrek.getMasterDB().getPreStat(MONoCBQuery);
            psDesignCodeQuery = BTrek.getMasterDB().getPreStat(designCodeCBQuery);
            pscolorCBQuery = BTrek.getMasterDB().getPreStat(colorCBQuery);
            pssizeCBQuery = BTrek.getMasterDB().getPreStat(sizeCBQuery);
            psSelectBundleno = BTrek.getMasterDB().getPreStat(selectBundleno);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent() {
        changebutton = new JButton(BTrek.getRBString("ReplaceButton"));
        changebutton.addActionListener(this);
        exitbutton = new JButton(BTrek.getRBString("CloseButton"));
        exitbutton.addActionListener(this);
        FormLayout mainformLayout = new FormLayout(
                                        "0dlu,100dlu,60dlu,4dlu,p,4dlu,100dlu,60dlu,0dlu",
                                        "0dlu,p,3dlu, "+
                                        "p,5dlu, p, 5dlu, p, 5dlu, p, 5dlu, p, 5dlu, p, 5dlu");
        
        PanelBuilder mainbuilder = new PanelBuilder(mainformLayout);
        CellConstraints cc = new CellConstraints();
        mainbuilder.add(changebutton, cc.xy(5,10));
        mainbuilder.add(exitbutton, cc.xy(8,14));
        rightbottompane();
        leftpane();		//create left internal frame
        //search by ticket      
        mainbuilder.add(rightbottompane, cc.xywh(2,10,2,1));
        mainbuilder.add(leftpane, cc.xywh(7,10,2,1));
        mainbuilder.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        mainpane.add(mainbuilder.getPanel());
    }
    
    private void rightpane() {
        rightpane = new SimpleInternalFrame(BTrek.getRBString("CBunSearchTicket"));
        MONoCB = new JComboBox();
        MONoCB.setMaximumRowCount(5);
        MONoCB.addActionListener(this);
        designCB = new JComboBox();
        designCB.setMaximumRowCount(5);
        designCB.addActionListener(this);
        colorCB = new JComboBox();
        colorCB.setMaximumRowCount(5);
        colorCB.addActionListener(this);
        sizeCB = new JComboBox();
        sizeCB.setMaximumRowCount(5);
        sizeCB.addActionListener(this);
        ticketNoTxt = new JTextField();
        ticketNoTxt.addActionListener(this);
        
        bundleIDTxt= new JTextField(16);
        
        searchTicketButton = new JButton(BTrek.getRBString("SearchButton"));
        searchTicketButton.addActionListener(this);
       
        FormLayout prodInfoForm = new FormLayout("5dlu, R:50dlu, 5dlu, 80dlu, 5dlu, "+  // first set
                "R:P, 5dlu, 75dlu, 5dlu, "+ 							// second set
                "R:P, 5dlu, 60dlu, 1dlu, F:14dlu, 5dlu, R:P, 2dlu,"+  // third set
                "15dlu, 1dlu, 60dlu, 55dlu",                          // fourth set
                "8dlu, F:P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P, 1dlu, P");
        
        PanelBuilder prodInfoBuilder = new PanelBuilder(prodInfoForm);
        CellConstraints cc = new CellConstraints();
                
        prodInfoBuilder.addLabel(BTrek.getRBString("MONo"), cc.xy(2,2));
        prodInfoBuilder.add(MONoCB, cc.xy(4,2));
        
        prodInfoBuilder.addLabel(BTrek.getRBString("MODesign"), cc.xy(6,2));
        prodInfoBuilder.add(designCB, cc.xy(8,2));
        
        prodInfoBuilder.addLabel(BTrek.getRBString("CSDBColor"), cc.xy(2,4));
        prodInfoBuilder.add(colorCB, cc.xy(4,4));

        prodInfoBuilder.addLabel(BTrek.getRBString("CSDBSize"), cc.xy(6,4));
        prodInfoBuilder.add(sizeCB, cc.xy(8,4));
        
        prodInfoBuilder.addLabel(BTrek.getRBString("MOTcktNo"), cc.xy(2,6));
        prodInfoBuilder.add(ticketNoTxt, cc.xy(4,6));
        
        prodInfoBuilder.add(searchTicketButton, cc.xy(6,6));
        
        JPanel rightpaneContent = new JPanel(prodInfoForm);
        rightpaneContent.setLayout(new BorderLayout());
        rightpaneContent.add(prodInfoBuilder.getPanel(),BorderLayout.NORTH);
        rightpane.setContent(rightpaneContent);
    }
    
    private void rightbottompane() {        
        rightbottompane = new SimpleInternalFrame(BTrek.getRBString("CBunOldIDEntry"));
        FormLayout rightbottompaneLayout = new FormLayout(
                                         "5dlu,p,4dlu,80dlu,5dlu",
                                         "5dlu,p,5dlu");
        PanelBuilder builder = new PanelBuilder(rightbottompaneLayout);
        builder.setDefaultDialogBorder();
        CellConstraints cc = new CellConstraints();
        builder.addLabel(BTrek.getRBString("CBunOldID"),	cc.xy(2,2));
        builder.add(oldfield,	cc.xy(4,2));
        JPanel rightbottompaneContent = new JPanel(rightbottompaneLayout);
        rightbottompaneContent.setLayout(new BorderLayout());
        rightbottompaneContent.add(builder.getPanel(),BorderLayout.CENTER);
        rightbottompane.setContent(rightbottompaneContent);
    }

    private void leftpane() {
        leftpane = new SimpleInternalFrame(BTrek.getRBString("CBunNewIDEntry"));
        FormLayout leftpaneLayout = new FormLayout(
                                        "5dlu,p,4dlu,80dlu,5dlu",
                                        "5dlu,p,5dlu");
        PanelBuilder builder = new PanelBuilder(leftpaneLayout);
        builder.setDefaultDialogBorder();
        CellConstraints cc = new CellConstraints();
        builder.addLabel(BTrek.getRBString("CBunNewID"),cc.xy(2,2));
        builder.add(newfield,	cc.xy(4,2));
        JPanel leftpaneContent = new JPanel(leftpaneLayout);
        leftpaneContent.setLayout(new BorderLayout());
        leftpaneContent.add(builder.getPanel(),BorderLayout.SOUTH);
        leftpane.setContent(leftpaneContent);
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
            
            resultDesignVec = BTrek.getMasterDB().preQueryToVector(psDesignCodeQuery);
            resultDesignModel = new DefaultComboBoxModel(resultDesignVec);
            designCB.setModel(resultDesignModel);
            designCB.setSelectedIndex(-1);
            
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
     
    private void refreshField()
    {
    oldfield.setText("");
    oldfield.requestFocus();
    }

    /**********************************************
     * searchTicket Button Action
     *********************************************/
    private void findTicketBundle(){
        String bundleID = new String();
        String ticketId= ticketNoTxt.getText();
        String monoValue = MONoCB.getSelectedItem().toString();
        String desCodeValue = designCB.getSelectedItem().toString();
        String colorValue = colorCB.getSelectedItem().toString();
        String sizeValue = sizeCB.getSelectedItem().toString();
        
        try{
                psSelTicket.setString(1, BTrek.getProductionLine());
                psSelTicket.setString(2, monoValue);
                psSelTicket.setString(3, desCodeValue);
                psSelTicket.setString(4, colorValue);
                psSelTicket.setString(5, sizeValue);

                Vector bundleIDVec = BTrek.getMasterDB().preQueryToVector(psSelTicket);
                
                oldfield.setText(bundleIDVec.elementAt(0).toString());
               
                }catch (SQLException sqle) {
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                } catch(Exception ex2){
                    JOptionPane.showMessageDialog(null,BTrek.getRBString("CBunErrNotFound"), BTrek.getRBString("Message"), 1);
                    oldfield.setText("");
                }
    } 
     
    public void showFrame() {
        setLocation (200,200);
        setVisible(true);
        //open COM Port connection to read RFID card
//        try {
//            if(!BTrek.getSerialConnection().isOpen()){
//                BTrek.getSerialConnection().openConnection();
//            }
//        } catch (Exception e) {
//            return;
//        }
    }

    public void actionPerformed(ActionEvent e) {
        BTrek.getChangeBundle().setAlwaysOnTop(false);
        Object source = e.getSource();
       
        if(source == searchTicketButton){
            if(MONoCB.getSelectedItem() == null){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("CBunErrNoMONo"), BTrek.getRBString("Message"), 1);
                return;
            }else if(designCB.getSelectedItem() == null){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("CBunErrNoDes"), BTrek.getRBString("Message"), 1);
                return;
            }else if(colorCB.getSelectedItem() == null){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("CBunErrNoColor"), BTrek.getRBString("Message"), 1);    
                return;
            }else if(sizeCB.getSelectedItem() == null){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("CBunErrNoSize"), BTrek.getRBString("Message"), 1);
                return;
            }else if((ticketNoTxt.getText()).equals("")){
                JOptionPane.showMessageDialog(null,BTrek.getRBString("CBunErrNoTicketID"), BTrek.getRBString("Message"), 1);
                return;    
            }else{
                findTicketBundle();
            }
        }else if(source == ticketNoTxt){
            searchTicketButton.doClick();
        }else if(source == changebutton){
            inputID = oldfield.getText();
            outputID = newfield.getText();
            errorcheck();
        }else if(source == exitbutton){
            closeFrame();
        }
    }

    //error checks
    //old ID empty
    //new ID empty
    //same ID
    //changing confirmation
    //old ID not in database
    private void errorcheck() {
        if (inputID.equals("")||outputID.equals("")) 	{
           if(inputID.equals(""))
            {
                String confirmTxt = BTrek.getRBString("CBunErrOldID");                
                JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("CBunWarnMsg"),JOptionPane.ERROR_MESSAGE);
            }
            else if(outputID.equals(""))
            {
                String confirmTxt = BTrek.getRBString("CBunErrNewID");
                JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("CBunWarnMsg"),JOptionPane.ERROR_MESSAGE);
            }
        }
        else
            if (inputID.equals(outputID)) {
                String confirmTxt = BTrek.getRBString("CBunErrSameID");
                                
                JOptionPane.showMessageDialog(null, confirmTxt,BTrek.getRBString("CBunWarnMsg"),JOptionPane.ERROR_MESSAGE);
                oldfield.setText("");
                newfield.setText("");
            }
            else {
                String confirmTxt = BTrek.getRBString("CBunRepCfmMsg");
                String confirmTitle = BTrek.getRBString("ReplaceConfirmTitle");
                int optionType = JOptionPane.OK_CANCEL_OPTION;
                int msgType = JOptionPane.INFORMATION_MESSAGE;

                int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,
                                    optionType, msgType);
                if(selectedValue == 0){

                    insert2Database();
                }
                oldfield.setText("");
                newfield.setText("");
            }
    }

    //	Select from database
    //	store to vector storedOldBundle
    //	change ID
    //	get mono, bundleno of new card
    //	delete new card bundleseq, bundleop_list
    //	delete new card bundle
    //	delete old card bundle
    //	insert into database
   private void insert2Database() {

        try {
//            oldCardID = SMCUtility.convDecToHex(oldfield.getText());	//convert to actual database value(HexAscii)
//            newCardID = SMCUtility.convDecToHex(newfield.getText());
            oldCardID = oldfield.getText();	//convert to actual database value(HexAscii)
            newCardID = newfield.getText();
            storedOldBundle = new Vector();
         //   int oldRFID = Integer.parseInt(oldCardID);
          //  String hex_old = Integer.toHexString(oldRFID);
         //   oldCardID = SMCUtility.convDecToHex("00"+hex_old);
         //   oldCardID = oldCardID.toUpperCase();
            
        //    int newRFID = Integer.parseInt(newCardID);
           // String hex_new = Integer.toHexString(newRFID);
         //   newCardID = SMCUtility.convDecToHex("00"+hex_new).toUpperCase();

            String samplequery = "Select MONO,HANGERID,SIZECODE,HANGERID,HANGERNO,PPH,DESINGCODE,DESINGCODE,"+
                                 "LOADTIME from HANGERDB where HANGERID='"+oldCardID+"'";	//Store old card table to vector
            storedOldBundle = BTrek.getMasterDB().queryToVector(samplequery);
            System.out.println("Value stored = " +storedOldBundle);

            if(storedOldBundle.size() == 0){
                String confirmTxt = BTrek.getRBString("CBunErrNoCardID");
                JOptionPane.showMessageDialog(null, confirmTxt, BTrek.getRBString("Message"), 1);				
			}

            else{
                String bundleno = "", prodid = "";
                psSelectBundleno.setString(1, newCardID);//clear new card ID inside database
               // psSelectBundleno.setString(2, BTrek.getProductionLine());
                ResultSet rs_bundleno = psSelectBundleno.executeQuery();
                while(rs_bundleno.next()){
                    bundleno = rs_bundleno.getString("HANGERNO");
                    prodid = rs_bundleno.getString("MONO")+rs_bundleno.getString("COLORCODE")+rs_bundleno.getString("SIZECODE");
                }rs_bundleno.close();
                
                BTrek.getTrackBundle().psdelBundle.setString(1, newCardID);
                //BTrek.getTrackBundle().psdelBundle.setString(2, BTrek.getProductionLine());
                BTrek.getMasterDB().preQueryToUpdateDB(BTrek.getTrackBundle().psdelBundle);
                
                BTrek.getTrackBundle().psdelbundleseq.setString(1, bundleno);
                BTrek.getTrackBundle().psdelbundleseq.setString(2, prodid);
              //  BTrek.getTrackBundle().psdelbundleseq.setString(3, BTrek.getProductionLine());
                BTrek.getMasterDB().preQueryToUpdateDB(BTrek.getTrackBundle().psdelbundleseq);
                
                BTrek.getTrackBundle().psdelallbundleseq.setString(1, bundleno);
                BTrek.getTrackBundle().psdelallbundleseq.setString(2, prodid);
               // BTrek.getTrackBundle().psdelallbundleseq.setString(3, BTrek.getProductionLine());
                BTrek.getMasterDB().preQueryToUpdateDB(BTrek.getTrackBundle().psdelallbundleseq);
                
                Vector row = (Vector)storedOldBundle.elementAt(0);	//save all the old bundle information
                row.setElementAt(new String(newCardID),3);	//replace only bundle ID
                String Replace_Tag = "UPDATE HANGERDB SET HANGERID='"+newCardID+"' WHERE HANGERID = '"+oldCardID+"'";
                BTrek.getMasterDB().queryToUpdateDB(Replace_Tag);
                String Replaceinsp_Tag = "UPDATE INSPECHANGER SET HANGERID='"+newCardID+"' WHERE HANGERID = '"+oldCardID+"' ";
                BTrek.getMasterDB().queryToUpdateDB(Replaceinsp_Tag);
                System.out.println("Replace = " +newCardID+" ,"+ oldCardID);
            }
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex2)
        {System.out.println(ex2);}
    }
    public void RFIDIn(String RFID_cardNo){
        if(oldfield.isFocusOwner()){
            oldfield.setText(SMCUtility.displayRFIDNo(RFID_cardNo));
        }
        else if(newfield.isFocusOwner()){
            newfield.setText(SMCUtility.displayRFIDNo(RFID_cardNo));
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
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(ChangeBundle.class.getName()).log(Level.SEVERE, null, ex);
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
        //close COM Port connection to stop reading RFID card
//        try {
//            BTrek.getSerialConnection().closeConnection();
//        } catch (Exception e) {
//            JOptionPane.showMessageDialog(null,"BundleReg: closeFrame -- close COM connection()\n"+e, BTrek.getRBString("Message"), 1);
//            return;
//        }
    }
}
