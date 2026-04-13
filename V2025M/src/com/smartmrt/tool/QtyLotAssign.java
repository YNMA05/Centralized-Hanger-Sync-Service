/*
 * QtyLotAssign.java
 *
 * Created on January 21, 2010, 2:21 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package com.smartmrt.tool;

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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author SMC
 */
public class QtyLotAssign extends JFrame implements ActionListener,WindowListener {
    JFrame QtyLotAssignFrame;
    JButton exitbutton;
    Container mainpane = getContentPane();
    SimpleInternalFrame rightpane;
    JComboBox MONoCB,designCB,colorCB,sizeCB;
    JTextField designTxt,setIDTxt,setsizeTxt,dsnTxt;
    JTextField qtyTxt, cutLotTxt;
    JButton searchTicketButton;
    JButton cancelButton;
    Vector MOVec = new Vector();
    Vector DesignVec = new Vector();
    Vector MOColorVec = new Vector();
    
    String selTicket = "SELECT B.HANGERID from HANGERDB B "+
                       "Where B.ProdLine=? and  B.MONO=? "+
                       "and B.DESIGNCODE=? and B.DESIGNCOLOR=? and B.DESIGNSIZE=? " ;
    
    static String MOSelQuery = "SELECT MONo, DesignNo "+
            "FROM mo WHERE MODate >=? AND MODate <? AND Status='PROD' ORDER BY MONo";
    
    static String MOSelByDesignQuery = "SELECT MONo, DesignNo "+
            "FROM mo WHERE MODate >=? AND MODate <? AND Status='PROD' AND DesignNo like ? ORDER BY MONo";
    
    static String ColorSelQuery = "SELECT DesignColor "+
            "FROM MOQUANTITY WHERE MONo=? ORDER BY DesignColor";
    
    static String SizeSelQuery = "SELECT ARTICLESIZE "+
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
    
    static PreparedStatement psMOSelQuery;
    static PreparedStatement psMOSelByDesignQuery;
    static PreparedStatement psColorSelQuery;
    static PreparedStatement psSizeSelQuery;
    static PreparedStatement psUpdLoadQtyQuery;
    
    public QtyLotAssign() {
        super(BTrek.getRBString("QLAFrameTitle"));
        QtyLotAssignFrame = this;
        this.addWindowListener(this);
        this.setResizable(false);
        initialiase();
        createContent();
        pack();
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
    
    private void initialiase(){
        //execute the prestatement
        try{
            psMONoCBQuery = BTrek.getMasterDB().getPreStat(MONoCBQuery);
            psDesignCodeQuery = BTrek.getMasterDB().getPreStat(designCodeCBQuery);
            pscolorCBQuery = BTrek.getMasterDB().getPreStat(colorCBQuery);
            pssizeCBQuery = BTrek.getMasterDB().getPreStat(sizeCBQuery);
            
            psMOSelQuery = BTrek.getMasterDB().getPreStat(MOSelQuery);
            psMOSelByDesignQuery = BTrek.getMasterDB().getPreStat(MOSelByDesignQuery);
            psColorSelQuery = BTrek.getMasterDB().getPreStat(ColorSelQuery);
            psSizeSelQuery = BTrek.getMasterDB().getPreStat(SizeSelQuery);
            psUpdLoadQtyQuery = BTrek.getMasterDB().getPreStat(updLoadQtyQuery);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void createContent() {
        exitbutton = new JButton(BTrek.getRBString("CloseButton"));
        exitbutton.addActionListener(this);
        FormLayout mainformLayout = new FormLayout(
                                        "0dlu,100dlu,60dlu,4dlu,p,4dlu,100dlu,60dlu,0dlu",
                                        "0dlu,p,3dlu, "+
                                        "p,5dlu, p, 5dlu, p, 5dlu, p, 5dlu, p, 5dlu, p, 5dlu");
        
        PanelBuilder mainbuilder = new PanelBuilder(mainformLayout);
        CellConstraints cc = new CellConstraints();
        mainbuilder.add(exitbutton, cc.xy(8,14));
        rightpane();	//create right internal frame
        mainbuilder.add(rightpane, cc.xywh(2,2,8,1));
        mainbuilder.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        mainpane.add(mainbuilder.getPanel());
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
        setIDTxt= new JTextField(8);
        setIDTxt.setEditable(false);
        setsizeTxt= new JTextField(8);
        setsizeTxt.setEditable(false);
        dsnTxt= new JTextField(8);
        dsnTxt.setEditable(false);
        searchTicketButton = new JButton(BTrek.getRBString("RegButton"));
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
        prodInfoBuilder.add(designTxt, cc.xy(8,2));
        
        prodInfoBuilder.addLabel(BTrek.getRBString("TDsnColor"), cc.xy(2,4));
        prodInfoBuilder.add(colorCB, cc.xy(4,4));

        prodInfoBuilder.addLabel(BTrek.getRBString("TArticleSize"), cc.xy(6,4));
        prodInfoBuilder.add(sizeCB, cc.xy(8,4));
        
        prodInfoBuilder.add(setIDTxt, cc.xy(8,6));
        prodInfoBuilder.addLabel(BTrek.getRBString("SDBCodeShort"), cc.xy(6,6));
        prodInfoBuilder.add(setsizeTxt, cc.xy(8,8));
        prodInfoBuilder.addLabel(BTrek.getRBString("SsizeDBCodeShort"), cc.xy(6,8));
        
        prodInfoBuilder.addLabel(BTrek.getRBString("CNBunPcsCntL"), cc.xy(2,6));
        prodInfoBuilder.add(qtyTxt, cc.xy(4,6));
         prodInfoBuilder.addLabel("DesignID", cc.xy(2,8));
        prodInfoBuilder.add(dsnTxt, cc.xy(4,8));
        
        prodInfoBuilder.add(searchTicketButton, cc.xy(6,10));
        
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
    //Fiza start added 180122
   private void DebugLog(String strMsg) { //added by fiza 161121 //Edit by Yuha 16 01 2026
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
try {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");

        LocalDateTime now = LocalDateTime.now();
        String strDate = dtf.format(now);
        String strDateTime = dtf2.format(now);

        // Log folder
        String logDir = "D:\\V20Logs";
        Path logPath = Paths.get(logDir);

        // Create folder if not exist
        Files.createDirectories(logPath);

        // Log file per day
        String fileName = "DebugLog_" + strDate + ".txt";
        Path filePath = logPath.resolve(fileName);

        String fullMsg = strDateTime + "    " + strMsg + System.lineSeparator();

        Files.write(
            filePath,
            fullMsg.getBytes(),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );

    } catch (IOException e) {
        e.printStackTrace();
    }

    } //added by fiza 161121
    //Fiza end added 180122
    
        private void saveQty(){
            int quantity = Integer.parseInt(qtyTxt.getText().trim());
            //DebugLog("Add Quantity.java(Register),Register Load Quantity 1\n"); 
            String cutLot = "";
            cutLot = cutLotTxt.getText();
            //DebugLog("Add Quantity.java(Register), " +cutLot+ "\n");
            System.out.println ("Quantity= "+quantity);
            System.out.println ("CuttingLot= "+ cutLot);
                if (quantity <= 0){ 
                    JOptionPane.showMessageDialog(null, BTrek.getRBString("PlsEnterCorrectQty"), BTrek.getRBString("Message"), 1);
                    //DebugLog("Add Quantity.java(Register),Register Load Quantity 2\n");
                    refreshField();  
                    //DebugLog("Add Quantity.java(Register),Register Load Quantity 3\n");
                }
                else {
                    try{
                        String PIDValue;
                        String combinesize="";
                        if(setIDTxt.getText().equals("")&&setsizeTxt.getText().equals(""))
                            combinesize=  sizeCB.getSelectedItem().toString();
                        else
                            combinesize= setIDTxt.getText()+setsizeTxt.getText()+ sizeCB.getSelectedItem().toString()+designTxt.getText()+dsnTxt.getText();//DESCRIPTION CANNOT BE SAME
                        PIDValue = MONoCB.getSelectedItem().toString() + 
                                   colorCB.getSelectedItem().toString() +combinesize;
                                   //sizeCB.getSelectedItem().toString();
                        psUpdLoadQtyQuery.setString(2, PIDValue); // ProdID
                        //DebugLog("Add Quantity.java(Register),Register Load Quantity 4 "+PIDValue+ "\n");
                        psUpdLoadQtyQuery.setString(3, MONoCB.getSelectedItem().toString()); // MONO
                        //DebugLog("Add Quantity.java(Register),Register Load Quantity 5 \n");
                        psUpdLoadQtyQuery.setString(4, colorCB.getSelectedItem().toString()); // color
                        //DebugLog("Add Quantity.java(Register),Register Load Quantity 6 \n");
                        psUpdLoadQtyQuery.setString(5, combinesize); // size
                        //DebugLog("Add Quantity.java(Register),Register Load Quantity 7 "+combinesize+ "\n");
                        psUpdLoadQtyQuery.setString(6, designTxt.getText()); // designCode
                        //DebugLog("Add Quantity.java(Register),Register Load Quantity 8 \n");

                        psUpdLoadQtyQuery.setInt(1, quantity);// qty
                        //DebugLog("Add Quantity.java(Register),Register Load Quantity 9 "+quantity+ "\n");
                       // psUpdLoadQtyQuery.setString(2, cutLot);// cuttingLot
                        BTrek.getMasterDB().preQueryToUpdateDB(psUpdLoadQtyQuery);  
                        //DebugLog("Add Quantity.java(Register),Register Load Quantity 10\n");
                    }catch (Exception ex){
                            JOptionPane.showMessageDialog(null,"Insert \n"+ex, BTrek.getRBString("Message"), 1);
                        //DebugLog("Add Quantity.java(Register),Register Load Quantity 11 \n");
                    }
                    closeFrame();
                    
                    BTrek.getProdAssign().showFrame();
        }              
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
            else if (source == searchTicketButton){
                    saveQty();
            }
        else if(source == exitbutton){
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
    public void directLoad(String MONoSel, String designSel, String colorSel, String sizeSel,String addqty,String setid,String setsizeid,String dsn){
        // modify the MONoCB to only MONOSel
        MOVec.clear();
        DesignVec.clear();
        MOVec.add(MONoSel);
        DesignVec.add(designSel);
        
        DefaultComboBoxModel MOModel = new DefaultComboBoxModel(MOVec);
        MONoCB.setModel(MOModel);
        //active the other Combobox
        MONoChange();
        designTxt.setText(designSel);
        colorCB.setSelectedItem(colorSel);
        sizeCB.setSelectedItem(sizeSel);
        qtyTxt.setText(addqty);
        cutLotTxt.setText("");
        setIDTxt.setText(setid);
        setsizeTxt.setText(setsizeid);
        dsnTxt.setText(dsn);
        //show frame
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
            Logger.getLogger(QtyLotAssign.class.getName()).log(Level.SEVERE, null, ex);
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

