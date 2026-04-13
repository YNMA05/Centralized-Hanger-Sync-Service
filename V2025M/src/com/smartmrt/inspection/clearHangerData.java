// $Id: clearHangerData.java,v 20.237 2022/08/15 11:15:00 Singapore Machinery Exp - Fiza
/*********************************************************
 * Created by Singapore Machinery
 * Date: Dec 15 2005
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Clear Hanger Data - use to display history of deleted hanger done by the Station
 *********************************************************/
 
package com.smartmrt.inspection;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.text.*;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import static com.smartmrt.inspection.EmpInsp.MONO;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.time.Day;
import org.jfree.data.time.Hour;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

public class clearHangerData extends JFrame
        implements ActionListener, WindowListener {
    JFrame clrHgrFrame;
    
    JTable ClrHgrDBTable;
    JScrollPane clrHgrSclPane;
    Vector bundleColName;
    static int BundleDBTWidth = 900,stringtointshift=0;
    static int BundleDBTHeight = 250;
    
    JButton searchButton, printButton, closeButton;
    
    JTextField StnIDTxt, TotalDltTxt;
    DateChooser WkDateDC;
    
    static SimpleDateFormat loadTimeFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    static String prodID, MONO = "", DESIGNCOLOR= "", DESIGNSIZE= "",empinspsetsizeid="",empinspsetid="",Designcode="";
    boolean bgraph,showframe_flag;
    boolean bTable;
    public boolean allstnstatus_flag, selectshift_flag=false;
    
    public clearHangerData(){
        super("Clear Hanger Record");
        clrHgrFrame = this;
        this.addWindowListener(this);
        
        //initialize table column names
        bundleColName = new Vector();
        bundleColName.add("HangerID");
        bundleColName.add("Load Time");
        bundleColName.add("Shift");
        bundleColName.add("MONO");
        bundleColName.add("Article Desc");
        bundleColName.add("Color");
        bundleColName.add("Sizes");
        bundleColName.add("OpDesc");
        bundleColName.add("EmpID");
        //bgraph = false;
        //createContent();
        pack();
        
        //intialiseDB();
        //displayHistory();
  
        int frameWidth = this.getWidth();
        int frameHeight = this.getHeight();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                frameWidth,
                frameHeight);
    }
    
    private JPanel searchPanel(){ //upper
        int numShift = BTrek.getWorkShift().getTotalShift();
        Vector shiftNumVec = new Vector();
        shiftNumVec.add("-1");
        shiftNumVec.add(BTrek.getRBString("AllShift"));
        for(int i=0; i < numShift; i++){
            shiftNumVec.add(String.valueOf(i+1));
        }
        //shiftCB = new JComboBox(shiftNumVec);
        //shiftCB.addActionListener(this);
        
        StnIDTxt = new JTextField();
        StnIDTxt.addActionListener(this);
        
        WkDateDC = new DateChooser();
        
        searchButton = new JButton(BTrek.getRBString("SearchButton"));
        searchButton.addActionListener(this);
            
        FormLayout searchForm = new FormLayout("5dlu, P, 2dlu ,80dlu, 5dlu,"+
                "P, 2dlu, 80dlu, 5dlu, F:P, 5dlu, F:P, 5dlu, P",
                "5dlu, P, 2dlu, P, 5dlu");
        
        CellConstraints cc = new CellConstraints();
        PanelBuilder searchFormBuilder = new PanelBuilder(searchForm);
        
        searchFormBuilder.addLabel("StationID", cc.xy(2,2));
        searchFormBuilder.add(StnIDTxt, cc.xy(4,2));
        searchFormBuilder.addLabel(BTrek.getRBString("Date"), cc.xy(6,2));
        searchFormBuilder.add(WkDateDC, cc.xy(8,2));
        
        //--------, display the table, set the table config and settings
        return searchFormBuilder.getPanel();
    }
    
    private JPanel historyPanel(){ //display table
        JPanel HistoryPanelContent = new JPanel();
        HistoryPanelContent.setLayout(new BorderLayout());
        
        //create and show database table
        ClrHgrDBTable = new JTable();
        
        clrHgrSclPane = new JScrollPane(ClrHgrDBTable);
        clrHgrSclPane.setPreferredSize(new Dimension(BundleDBTWidth,BundleDBTHeight));
        clrHgrSclPane.setMinimumSize(new Dimension(BundleDBTWidth,BundleDBTHeight));
        clrHgrSclPane.setBorder(new MatteBorder(1,1,1,1, Color.LIGHT_GRAY));
        clrHgrSclPane.getViewport().setBackground(Color.WHITE);
        SMCUtility.displaySetting(ClrHgrDBTable);
        
        HistoryPanelContent.add(clrHgrSclPane, BorderLayout.CENTER);
        
        return HistoryPanelContent;
    }
    private JPanel summaryPanel(){ //bottom
        TotalDltTxt = new JTextField();
        TotalDltTxt.setEditable(false);
        
        String printIconPath = BTrek.getIconPath()+"16x16/printer.png";
        ImageIcon printIcon = new ImageIcon(printIconPath);
        printButton = new JButton(printIcon);
        printButton.addActionListener(this);
        
        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);
        
        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addFixedNarrow(printButton);
        buttonBuilder.addUnrelatedGap();
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(closeButton);
        JPanel buttonBar = buttonBuilder.getPanel();
        buttonBar.setBorder(new EmptyBorder(5,5,5,5));
        
        FormLayout summaryForm = new FormLayout("5dlu, P, 2dlu ,60dlu, 5dlu,"+
                "P, 2dlu, 60dlu, 5dlu:G, P, 5dlu",
                "5dlu, P, 5dlu");
        
        CellConstraints cc = new CellConstraints();
        PanelBuilder summaryFormBuilder = new PanelBuilder(summaryForm);
        
        summaryFormBuilder.addLabel("Total Delete", cc.xy(2,2));
        summaryFormBuilder.add(TotalDltTxt, cc.xy(4,2));
        summaryFormBuilder.add(buttonBuilder.getPanel(), cc.xy(10,2));
        summaryFormBuilder.setBorder(BorderFactory.createMatteBorder(1,1,1,1,Color.LIGHT_GRAY));
        //--------, display the table, set the table config and settings
        return summaryFormBuilder.getPanel();
    }
    
    private void closeFrame(){
        clrHgrFrame.setVisible(false);
    }
    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        /*
        if(source == printButton){
            PrintSMRT.printEmpInsp();
        } else if(source == closeButton){
            closeFrame();
        } else if(source == searchButton){
            displayHistory();
        } else if(source == EmpIDTxt){
            searchButton.doClick();
        }
        */
    }
    public void showFrame(){
        //intialiseDB(); //connect bundle history database
        EWLUTIL.movetotxt_bundleRecord(false);
        clrHgrFrame.show();
        if(clrHgrFrame.getState() == Frame.ICONIFIED){
            clrHgrFrame.setState(Frame.NORMAL);
        }
        clrHgrFrame.toFront();
        
        if(allstnstatus_flag){
            MONO = "%";
            DESIGNCOLOR = "%";
            DESIGNSIZE = "%";
            allstnstatus_flag = false;
        }
        if(!showframe_flag){
            StnIDTxt.setText("");   //set stationID
            GregorianCalendar sel_Cal_flag = new GregorianCalendar();
            WkDateDC.setDate(sel_Cal_flag.getTime());
            MONO = "%";
            DESIGNCOLOR = "%";
            DESIGNSIZE = "%";
        }
        //displayHistory();
        //EmpInsp_stnid="%";
                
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
        BTrek.getEmpInsp().setAlwaysOnTop(false);
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(EmpInsp.class.getName()).log(Level.SEVERE, null, ex);
        }
      setIconImage(icon);
        //System.out.println("IF actived");
        
    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactived");
    }
}
