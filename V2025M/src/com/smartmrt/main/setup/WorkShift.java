// $Id: WorkShift.java,v 1.5 2006/01/19 00:56:05 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 23 June 2004
 *
 *********************************************************/
 
package com.smartmrt.main.setup;

import com.jgoodies.forms.builder.ButtonBarBuilder;
import com.jgoodies.forms.builder.PanelBuilder;
import com.jgoodies.forms.layout.CellConstraints;
import com.jgoodies.forms.layout.FormLayout;
import com.smartmrt.BTrek;
//import com.smartmrt.connection.client.SendMsg;
import static com.smartmrt.main.setup.WorkShift.autologout_flag;
import com.smartmrt.utils.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.TableColumn;

public class WorkShift extends JFrame
            implements ActionListener
{

    //internal field

    private java.sql.Date curWkDateLocal = new java.sql.Date(0);
    private int curWkShiftLocal = -1;
    private String curWkDayOfWeekLocal = "NIL";
   // private SimpleDateFormat returnDateFormatter = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");
    static String date = "03/01/2012 12:51:00";
    private SimpleDateFormat returnDateFormatter = new SimpleDateFormat(date);
    private java.util.Date  componentDate;

    //******** GUI variable
    JFrame wkShiftFrame;
    JTable wkShiftTable;
    JTable wkShiftTable1;
    JButton editButton, addButton, removeButton, saveButton, closeButton;
    JToggleButton startStopButton;
    JCheckBox autorunChkBox, autoLogoutChkBox;
    JTextField Shift1hrtxt,Shift1mintxt,Shift2hrtxt,Shift2mintxt,Shift3hrtxt,Shift3mintxt;
    JTextField Shift4hrtxt,Shift4mintxt,Shift5hrtxt,Shift5mintxt;
    JTextField EShift1hrtxt,EShift1mintxt,EShift2hrtxt,EShift2mintxt,EShift3hrtxt,EShift3mintxt;
    JTextField EShift4hrtxt,EShift4mintxt,EShift5hrtxt,EShift5mintxt;
    
    JTextField Shift6hrtxt,Shift6mintxt,Shift7hrtxt,Shift7mintxt,Shift8hrtxt,Shift8mintxt;
    JTextField Shift9hrtxt,Shift9mintxt,Shift10hrtxt,Shift10mintxt;
    JTextField EShift6hrtxt,EShift6mintxt,EShift7hrtxt,EShift7mintxt,EShift8hrtxt,EShift8mintxt;
    JTextField EShift9hrtxt,EShift9mintxt,EShift10hrtxt,EShift10mintxt;
    boolean rerunNologout = false;
    int record_oldcurshift=0;
    JLabel nextday = new JLabel(BTrek.getRBString("WSNDMsg"));
    //JLabel nextday = new JLabel("(ND) - Select the check box if the time belongs to the next day "); //Fiza 241225
    boolean autoStartFlag = true,save_flag=true;

    static int wkShiftTWidth = 550;
    static int wkShiftTHeight = 250;

    // -------- time element --------------
    static long DAY_IN_MILLIS = 86400000; //24 hours
    static long WARNING_INTERVAL = 60000; //1 min
    static long PRE_END_SHIFT_TRIGGER = 3000; // 3 sec
    
    public static int NO_MSG = 0;
    public static int ENDSHIFT_MSG = 1;
    public static int ENDSHIFT_WARNING_MSG = 2;
    static WkShiftTimer wkShiftClk = null;
    static boolean autologout_flag = false;
    //follow the Calender convention, 1-Sunday, 2-Monday, ... 7-Saturday
    public static String [] DAY_OF_WEEK = {"HOLIDAY","SUN","MON","TUE","WED",
                                           "THU","FRI","SAT"};

    Vector colName;
    Vector tmpWkShiftData = new Vector();
    static java.util.Date defaultDate;


    //database query
//    static String selDB = "SELECT Shift, StartTime, "+
//                          "S_Rollover, EndTime, E_Rollover, EndOverTime, O_Rollover "+
//                          "FROM workshift WHERE IPAddress=? ORDER BY Shift";
    static String selDB = "SELECT Shift, StartTime, "+
                          "S_Rollover, EndTime, E_Rollover, EndOverTime, O_Rollover "+
                          "FROM workshift WHERE PRODLINE=? ORDER BY Shift";

    static String selTotalShift = "SELECT COUNT(DISTINCT(Shift)) FROM workshift";

    static String insDB = "INSERT INTO workshift "+
                          "(Shift, StartTime, S_Rollover, EndTime, E_Rollover, EndOverTime, O_Rollover, IPAddress, Prodline) "+
                          "VALUES (?,?,?,?,?,?,?,?,?)";

//    static String delDB = "DELETE FROM workshift WHERE IPAddress=?";
    static String delDB = "DELETE FROM workshift WHERE PRODLINE=?";

    static String insPayDB = "INSERT INTO PayCat "+
                             "(Shift, Normal, OverTime, DayOfWeek, OrderIndex, OffDayFlag) "+
                             "VALUES (?,1,1,?,?,'N')";

    static String delPayDB = "DELETE FROM PayCat WHERE Shift=?";

    static String updWkDateNTime = "UPDATE SETUP "+
                                   "SET CurWkDate=?, DayOfWeek=?, CurShift=?, EndShiftTime=? "+
                                   "WHERE IPAddress=?";
    static String checkcurshift = "SELECT CURSHIFT FROM SETUP ";
    static String showTime = "SELECT EndShiftTime FROM SETUP";
    static String chkHolidayDB = "SELECT COUNT(*) FROM offday WHERE Holiday=?";
    static String upbreaktime ="UPDATE BREAKTIME SET BREAK1HR=?, BREAK1MIN=?, BREAK2HR=?, BREAK2MIN=?, "
                            + "BREAK3HR=?, BREAK3MIN=?, BREAK4HR=?, BREAK4MIN=?, BREAK5HR=?, BREAK5MIN=?, "
                            + "BREAK6HR=?, BREAK6MIN=?, BREAK7HR=?, BREAK7MIN=?, BREAK8HR=?, BREAK8MIN=?, "
                            + "BREAK9HR=?, BREAK9MIN=?, BREAK10HR=?, BREAK10MIN=?, "
                            + "EBREAK1HR=?, EBREAK1MIN=?, EBREAK2HR=?, EBREAK2MIN=?, "
                            + "EBREAK3HR=?, EBREAK3MIN=?, EBREAK4HR=?, EBREAK4MIN=?, EBREAK5HR=?, EBREAK5MIN=?, "
                            + "EBREAK6HR=?, EBREAK6MIN=?, EBREAK7HR=?, EBREAK7MIN=?, EBREAK8HR=?, EBREAK8MIN=?, "
                            + "EBREAK9HR=?, EBREAK9MIN=?, EBREAK10HR=?, EBREAK10MIN=?";
    static String selbreaktime = "SELECT * FROM BREAKTIME";
    static String checkbreaktime = "SELECT BREAK1HR FROM BREAKTIME";
    static String insert_breaktime ="INSERT INTO BREAKTIME(BREAK1HR,BREAK1MIN,BREAK2HR,BREAK2MIN,BREAK3HR,BREAK3MIN,BREAK4HR,BREAK4MIN,BREAK5HR,BREAK5MIN,\n" +
                            "BREAK6HR,BREAK6MIN,BREAK7HR,BREAK7MIN,BREAK8HR,BREAK8MIN,BREAK9HR,BREAK9MIN,BREAK10HR,BREAK10MIN,\n" +
                            "EBREAK1HR,EBREAK1MIN,EBREAK2HR,EBREAK2MIN,EBREAK3HR,EBREAK3MIN,EBREAK4HR,EBREAK4MIN,EBREAK5HR,EBREAK5MIN,\n" +
                            "EBREAK6HR,EBREAK6MIN,EBREAK7HR,EBREAK7MIN,EBREAK8HR,EBREAK8MIN,EBREAK9HR,EBREAK9MIN,EBREAK10HR,EBREAK10MIN,PRODLINE) VALUES\n" +
                            "(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,\n" +
                            "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
    static PreparedStatement psSelect;
    static PreparedStatement psTotalShift;
    static PreparedStatement psInsert;
    static PreparedStatement psDelete;
    static PreparedStatement psInsertPay;
    static PreparedStatement psDeletePay;
    static PreparedStatement psUpdate;
    static PreparedStatement psHoliday;
    static PreparedStatement psshowTime;
    static PreparedStatement psupbreaktime;
    static PreparedStatement psselbreaktime;
    static PreparedStatement pscheckcurshift;
    static PreparedStatement pscheckbreaktime,psinsert_breaktime;
    public WorkShift(){
        super(BTrek.getRBString("WSFrameTitle"));
        wkShiftFrame = this;
        wkShiftFrame.setResizable(false);
        System.out.println("returnDateFormatter" + returnDateFormatter);
        GregorianCalendar calendar = new GregorianCalendar(1970,0,1,0,0);
        defaultDate = calendar.getTime();

        colName = new Vector();
        colName.add(BTrek.getRBString("TCWSShift"));
        colName.add(BTrek.getRBString("TCWSStartT"));
        colName.add("ND");
        colName.add(BTrek.getRBString("TCWSEndT"));
        colName.add("ND");
        colName.add(BTrek.getRBString("TCWSEndOT"));
        colName.add("ND");

        initPreStatement();
        createContent();
        pack();

        //center the frame to the screen
        int frameWidth = wkShiftFrame.getWidth();
        int frameHeight = wkShiftFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width - frameWidth)/2;
        int startY = ((screenSize.height - frameHeight)/2) - 15;

        if(startY < 0)
            startY = 0;

        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }

    private void initPreStatement(){
        //execute the prestatement
        try{
            psSelect = BTrek.getDB().getPreStat(selDB);
            psTotalShift = BTrek.getDB().getPreStat(selTotalShift);
            psInsert = BTrek.getDB().getPreStat(insDB);
            psDelete = BTrek.getDB().getPreStat(delDB);
            psInsertPay = BTrek.getMasterDB().getPreStat(insPayDB);
            psDeletePay = BTrek.getMasterDB().getPreStat(delPayDB);
            psUpdate = BTrek.getDB().getPreStat(updWkDateNTime);
            psHoliday = BTrek.getMasterDB().getPreStat(chkHolidayDB);
            psshowTime = BTrek.getDB().getPreStat(showTime);
            psupbreaktime  = BTrek.getDB().getPreStat(upbreaktime);
            psselbreaktime = BTrek.getDB().getPreStat(selbreaktime);
            pscheckcurshift = BTrek.getDB().getPreStat(checkcurshift);
            pscheckbreaktime= BTrek.getDB().getPreStat(checkbreaktime);
            psinsert_breaktime= BTrek.getDB().getPreStat(insert_breaktime);
           // rs.close();
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }

    }

    private void createContent(){
        /***************************************
         * Creating the components
         ***************************************/
         //Shift1hrtxt = SMCUtility.createIntegerTextField();
        Container contentPane = wkShiftFrame.getContentPane();
        JPanel framePane = new JPanel(new BorderLayout());
        contentPane.add(framePane, BorderLayout.CENTER);

        wkShiftTable = new JTable();
        JScrollPane wkShiftSclPane = new JScrollPane(wkShiftTable);
        wkShiftSclPane.setPreferredSize(new Dimension(wkShiftTWidth,wkShiftTHeight));
        wkShiftSclPane.setMinimumSize(new Dimension(wkShiftTWidth,wkShiftTHeight));
        wkShiftSclPane.setBorder(new EmptyBorder(0,0,0,0));
        wkShiftSclPane.getViewport().setBackground(Color.WHITE);
        
       

        // ----------- build button bar ---------------------
        String editIconPath = BTrek.getIconPath()+"16x16/edit.png";
        ImageIcon editIcon = new ImageIcon(editIconPath);
        editButton = new JButton(BTrek.getRBString("EditButton"), editIcon);
        editButton.addActionListener(this);

        String addIconPath = BTrek.getIconPath()+"16x16/add.gif";
        ImageIcon addIcon = new ImageIcon(addIconPath);
        addButton = new JButton(addIcon);
        addButton.addActionListener(this);

        String removeIconPath = BTrek.getIconPath()+"16x16/remove.gif";
        ImageIcon removeIcon = new ImageIcon(removeIconPath);
        removeButton = new JButton(removeIcon);
        removeButton.addActionListener(this);

        String saveIconPath = BTrek.getIconPath()+"16x16/save.png";
        ImageIcon saveIcon = new ImageIcon(saveIconPath);
        saveButton = new JButton(BTrek.getRBString("SaveButton"),saveIcon);
        saveButton.addActionListener(this);

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.addActionListener(this);

        String clkIconPath = BTrek.getIconPath()+"16x16/clk.gif";
        ImageIcon clkIcon = new ImageIcon(clkIconPath);
        String clk2IconPath = BTrek.getIconPath()+"16x16/clk2.gif";
        ImageIcon clk2Icon = new ImageIcon(clk2IconPath);
       
       // startStopButton = new JToggleButton(BTrek.getRBString("WSStartShiftButton"), clkIcon);
        startStopButton = new JToggleButton(BTrek.getRBString("WSStartShiftButton"));
        startStopButton.setSelectedIcon(clk2Icon);
        startStopButton.addActionListener(this);
       // startStopButton.setSize(75, 50);

        autorunChkBox = new JCheckBox(BTrek.getRBString("WSAutoRun"));
        autorunChkBox.addActionListener(this);        
        //autoLogoutChkBox = new JCheckBox(BTrek.getRBString("WSAutoRun"));
        autoLogoutChkBox = new JCheckBox(BTrek.getRBString("WSAutoLogout"));
        autoLogoutChkBox.addActionListener(this); 
        loadAutorunStatus();

       // ButtonBarBuilder topButtonBar = new ButtonBarBuilder();
      //  topButtonBar.addLabel("break", cc.xy(12,4));//addSeparator("brek");
       // topButtonBar.addGridded(editButton);
       // topButtonBar.addUnrelatedGap();
        //topButtonBar.addFixedNarrow(addButton);
        //topButtonBar.addRelatedGap();
        //topButtonBar.addFixedNarrow(removeButton);
       //topButtonBar.addGlue();
       // topButtonBar.addGridded(saveButton);*/
       //nextday = new JLabelField();
        
        Shift1hrtxt = SMCUtility.createIntegerTextField(); Shift1hrtxt.setDocument(new JTextFieldLimit(2));
        Shift1mintxt = SMCUtility.createIntegerTextField(); Shift1mintxt.setDocument(new JTextFieldLimit(2));
        EShift1hrtxt= SMCUtility.createIntegerTextField(); EShift1hrtxt.setDocument(new JTextFieldLimit(2));
        EShift1mintxt= SMCUtility.createIntegerTextField(); EShift1mintxt.setDocument(new JTextFieldLimit(2));
        
        Shift2hrtxt = SMCUtility.createIntegerTextField(); Shift2hrtxt.setDocument(new JTextFieldLimit(2));
        Shift2mintxt = SMCUtility.createIntegerTextField(); Shift2mintxt.setDocument(new JTextFieldLimit(2));
        EShift2hrtxt= SMCUtility.createIntegerTextField(); EShift2hrtxt.setDocument(new JTextFieldLimit(2));
        EShift2mintxt= SMCUtility.createIntegerTextField(); EShift2mintxt.setDocument(new JTextFieldLimit(2));
        
        Shift3hrtxt = SMCUtility.createIntegerTextField(); Shift3hrtxt.setDocument(new JTextFieldLimit(2));
        Shift3mintxt = SMCUtility.createIntegerTextField(); Shift3mintxt.setDocument(new JTextFieldLimit(2));
        EShift3hrtxt= SMCUtility.createIntegerTextField(); EShift3hrtxt.setDocument(new JTextFieldLimit(2));
        EShift3mintxt= SMCUtility.createIntegerTextField(); EShift3mintxt.setDocument(new JTextFieldLimit(2));
        
        Shift4hrtxt = SMCUtility.createIntegerTextField(); Shift4hrtxt.setDocument(new JTextFieldLimit(2));
        Shift4mintxt = SMCUtility.createIntegerTextField(); Shift4mintxt.setDocument(new JTextFieldLimit(2));
        EShift4hrtxt= SMCUtility.createIntegerTextField(); EShift4hrtxt.setDocument(new JTextFieldLimit(2));
        EShift4mintxt= SMCUtility.createIntegerTextField(); EShift4mintxt.setDocument(new JTextFieldLimit(2));
        
        Shift5hrtxt = SMCUtility.createIntegerTextField(); Shift5hrtxt.setDocument(new JTextFieldLimit(2));
        Shift5mintxt = SMCUtility.createIntegerTextField(); Shift5mintxt.setDocument(new JTextFieldLimit(2));
        EShift5hrtxt= SMCUtility.createIntegerTextField(); EShift5hrtxt.setDocument(new JTextFieldLimit(2));
        EShift5mintxt= SMCUtility.createIntegerTextField(); EShift5mintxt.setDocument(new JTextFieldLimit(2));
        
        Shift6hrtxt = SMCUtility.createIntegerTextField(); Shift6hrtxt.setDocument(new JTextFieldLimit(2));
        Shift6mintxt = SMCUtility.createIntegerTextField(); Shift6mintxt.setDocument(new JTextFieldLimit(2));
        EShift6hrtxt= SMCUtility.createIntegerTextField(); EShift6hrtxt.setDocument(new JTextFieldLimit(2));
        EShift6mintxt= SMCUtility.createIntegerTextField(); EShift6mintxt.setDocument(new JTextFieldLimit(2));
        
        Shift7hrtxt = SMCUtility.createIntegerTextField(); Shift7hrtxt.setDocument(new JTextFieldLimit(2));
        Shift7mintxt = SMCUtility.createIntegerTextField(); Shift7mintxt.setDocument(new JTextFieldLimit(2));
        EShift7hrtxt= SMCUtility.createIntegerTextField();  EShift7hrtxt.setDocument(new JTextFieldLimit(2));
        EShift7mintxt= SMCUtility.createIntegerTextField(); EShift7mintxt.setDocument(new JTextFieldLimit(2));
        
        Shift8hrtxt = SMCUtility.createIntegerTextField(); Shift8hrtxt.setDocument(new JTextFieldLimit(2));
        Shift8mintxt = SMCUtility.createIntegerTextField(); Shift8mintxt.setDocument(new JTextFieldLimit(2));
        EShift8hrtxt= SMCUtility.createIntegerTextField();  EShift8hrtxt.setDocument(new JTextFieldLimit(2));
        EShift8mintxt= SMCUtility.createIntegerTextField(); EShift8mintxt.setDocument(new JTextFieldLimit(2));
        
        Shift9hrtxt = SMCUtility.createIntegerTextField(); Shift9hrtxt.setDocument(new JTextFieldLimit(2));
        Shift9mintxt = SMCUtility.createIntegerTextField(); Shift9mintxt.setDocument(new JTextFieldLimit(2));
        EShift9hrtxt= SMCUtility.createIntegerTextField();  EShift9hrtxt.setDocument(new JTextFieldLimit(2));
        EShift9mintxt= SMCUtility.createIntegerTextField(); EShift9mintxt.setDocument(new JTextFieldLimit(2));
        
        Shift10hrtxt = SMCUtility.createIntegerTextField(); Shift10hrtxt.setDocument(new JTextFieldLimit(2));
        Shift10mintxt = SMCUtility.createIntegerTextField(); Shift10mintxt.setDocument(new JTextFieldLimit(2));
        EShift10hrtxt= SMCUtility.createIntegerTextField(); EShift10hrtxt.setDocument(new JTextFieldLimit(2));
        EShift10mintxt= SMCUtility.createIntegerTextField(); EShift10mintxt.setDocument(new JTextFieldLimit(2));
        
        
        
       FormLayout layout = new FormLayout("20dlu,15dlu, 16dlu, 5dlu, 16dlu, 15dlu, 10dlu, 15dlu, 15dlu, 5dlu, 16dlu,20dlu,20dlu, 20dlu, 10dlu, 16dlu, 5dlu, 16dlu, 15dlu, 15dlu, 5dlu, 16dlu,5dlu, 16dlu, R:P", //column
                                            "p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu,p, 1dlu,"+ //row: image path
                                            "P, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 4dlu");
       
       /*20dlu, right:pref, 4dlu, 60dlu, 15dlu, 8dlu, right:pref, 4dlu, 15dlu, 4dlu, 70dlu, 100dlu, R:P", //column
                                           "p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, "+ //row: production line
                                           "p, 1dlu ,p, 1dlu, p, 1dlu, "+ //row: System Calculation
                                           "p, 1dlu, p, 1dlu, p, 1dlu, "+
                                            "P, 1dlu, P, 2dlu, P, 1dlu, P, 1dlu, P, 1dlu, "+ //row: image path
                                            "P, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu
       /*2dlu, 72dlu, R:P, 15dlu, 80dlu, 35dlu, 68dlu, 6dlu, 15dlu, 80dlu, 4dlu, R:P", //column
                                            "P, 1dlu, P, 2dlu, P, 1dlu, P, 1dlu, P, 1dlu,"+ //row: image path
                                            "P, 1dlu, p, 1dlu, p, 1dlu, p, 1dlu, p, 4dlu
       */
       
       
        PanelBuilder topButtonBar = new PanelBuilder(layout);
       
        CellConstraints cc = new CellConstraints();
        topButtonBar.addSeparator(BTrek.getRBString("StatusBreak"), cc.xywh(3, 1, 7, 1));
        topButtonBar.addLabel(BTrek.getRBString("WSBreak"), cc.xy(1, 3));
        topButtonBar.addLabel(BTrek.getRBString("WSStartTS1"), cc.xy(3, 3));
        topButtonBar.addLabel(" "+BTrek.getRBString("-"), cc.xy(4, 3));
        topButtonBar.addLabel(BTrek.getRBString("WSTimeTS1"), cc.xy(5, 3));
        topButtonBar.addLabel(BTrek.getRBString("WSENDS"), cc.xy(9, 3));
        topButtonBar.addLabel(" "+BTrek.getRBString("-"), cc.xy(10, 3));
        topButtonBar.addLabel(BTrek.getRBString("WSTimeTS1"), cc.xy(11, 3));
        
        
        topButtonBar.addLabel(BTrek.getRBString("WSBreak"), cc.xy(14, 3));
        topButtonBar.addLabel(BTrek.getRBString("WSStartTS1"), cc.xy(16, 3));
        topButtonBar.addLabel(" "+BTrek.getRBString("-"), cc.xy(17, 3));
        topButtonBar.addLabel(BTrek.getRBString("WSTimeTS1"), cc.xy(18, 3));
        topButtonBar.addLabel(BTrek.getRBString("WSENDS"), cc.xy(22, 3));
        topButtonBar.addLabel(" "+BTrek.getRBString("-"), cc.xy(23, 3));
        topButtonBar.addLabel(BTrek.getRBString("WSTimeTS1"), cc.xy(24, 3));
        
             // Shift1hrtxt
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo1"), cc.xy(1, 5));
        topButtonBar.add(Shift1hrtxt, cc.xywh(3, 5,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(4, 5));
        topButtonBar.add(Shift1mintxt, cc.xywh(5, 5,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(7, 5));
        topButtonBar.add(EShift1hrtxt, cc.xywh(9, 5,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(10, 5));
        topButtonBar.add(EShift1mintxt, cc.xywh(11, 5,1,1));
        
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo2"), cc.xy(1, 9));
        topButtonBar.add(Shift2hrtxt, cc.xywh(3,9,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(4, 9));
        topButtonBar.add(Shift2mintxt, cc.xywh(5,9,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(7, 9));
        topButtonBar.add(EShift2hrtxt, cc.xywh(9,9,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(10,9));
        topButtonBar.add(EShift2mintxt, cc.xywh(11,9,1,1));
        
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo3"), cc.xy(1, 13));
        topButtonBar.add(Shift3hrtxt, cc.xywh(3,13,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(4, 13));
        topButtonBar.add(Shift3mintxt, cc.xywh(5,13,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(7, 13));
        topButtonBar.add(EShift3hrtxt, cc.xywh(9,13,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(10,13));
        topButtonBar.add(EShift3mintxt, cc.xywh(11,13,1,1));
        
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo4"), cc.xy(1, 17));
        topButtonBar.add(Shift4hrtxt, cc.xywh(3,17,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(4, 17));
        topButtonBar.add(Shift4mintxt, cc.xywh(5,17,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(7, 17));
        topButtonBar.add(EShift4hrtxt, cc.xywh(9,17,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(10,17));
        topButtonBar.add(EShift4mintxt, cc.xywh(11,17,1,1));
        
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo5"), cc.xy(1, 21));
        topButtonBar.add(Shift5hrtxt, cc.xywh(3,21,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(4, 21));
        topButtonBar.add(Shift5mintxt, cc.xywh(5,21,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(7,21));
        topButtonBar.add(EShift5hrtxt, cc.xywh(9,21,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(10,21));
        topButtonBar.add(EShift5mintxt, cc.xywh(11,21,1,1));
        
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo6"), cc.xy(14, 5));
        topButtonBar.add(Shift6hrtxt, cc.xywh(16, 5,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(17, 5));
        topButtonBar.add(Shift6mintxt, cc.xywh(18, 5,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(20, 5));
        topButtonBar.add(EShift6hrtxt, cc.xywh(22, 5,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(23, 5));
        topButtonBar.add(EShift6mintxt, cc.xywh(24, 5,1,1));
        
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo7"), cc.xy(14, 9));
        topButtonBar.add(Shift7hrtxt, cc.xywh(16,9,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(17, 9));
        topButtonBar.add(Shift7mintxt, cc.xywh(18,9,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(20, 9));
        topButtonBar.add(EShift7hrtxt, cc.xywh(22,9,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(23,9));
        topButtonBar.add(EShift7mintxt, cc.xywh(24,9,1,1));
        
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo8"), cc.xy(14, 13));
        topButtonBar.add(Shift8hrtxt, cc.xywh(16,13,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(17, 13));
        topButtonBar.add(Shift8mintxt, cc.xywh(18,13,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(20, 13));
        topButtonBar.add(EShift8hrtxt, cc.xywh(22,13,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(23,13));
        topButtonBar.add(EShift8mintxt, cc.xywh(24,13,1,1));
        
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo9"), cc.xy(14, 17));
        topButtonBar.add(Shift9hrtxt, cc.xywh(16,17,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(17, 17));
        topButtonBar.add(Shift9mintxt, cc.xywh(18,17,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(20, 17));
        topButtonBar.add(EShift9hrtxt, cc.xywh(22,17,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(23,17));
        topButtonBar.add(EShift9mintxt, cc.xywh(24,17,1,1));
        
        topButtonBar.addLabel(BTrek.getRBString("ShiftNo10"), cc.xy(14, 21));
        topButtonBar.add(Shift10hrtxt, cc.xywh(16,21,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(17, 21));
        topButtonBar.add(Shift10mintxt, cc.xywh(18,21,1,1));
        topButtonBar.addLabel(BTrek.getRBString("To"), cc.xy(20,21));
        topButtonBar.add(EShift10hrtxt, cc.xywh(22,21,1,1));
        topButtonBar.addLabel(" "+BTrek.getRBString("col"), cc.xy(23,21));
        topButtonBar.add(EShift10mintxt, cc.xywh(24,21,1,1));
        
        
        
       /* Container contentPane1 = wkShiftFrame.getContentPane();
        JPanel framePane1 = new JPanel(new BorderLayout());
        contentPane1.add(framePane1, BorderLayout.CENTER);

        wkShiftTable = new JTable();
        JScrollPane topButtonBar = new JScrollPane(wkShiftTable);
        topButtonBar.setPreferredSize(new Dimension(wkShiftTWidth,wkShiftTHeight));
        topButtonBar.setMinimumSize(new Dimension(wkShiftTWidth,wkShiftTHeight));
        topButtonBar.setBorder(new EmptyBorder(0,0,0,0));
        topButtonBar.getViewport().setBackground(Color.WHITE);*/

        ButtonBarBuilder bottomButtonBar = new ButtonBarBuilder();
        bottomButtonBar.addFixedNarrow(startStopButton);
        
        bottomButtonBar.addUnrelatedGap();
        bottomButtonBar.addFixedNarrow(autorunChkBox);
        bottomButtonBar.addUnrelatedGap();
        bottomButtonBar.addFixedNarrow(autoLogoutChkBox);
        bottomButtonBar.addGlue();
        bottomButtonBar.addGridded(saveButton);
        bottomButtonBar.addUnrelatedGap();
        bottomButtonBar.addGridded(closeButton);
        
        ButtonBarBuilder notePaneButton = new ButtonBarBuilder();
        notePaneButton.addGridded(editButton);
        notePaneButton.addUnrelatedGap();
        notePaneButton.addFixedNarrow(addButton);
        notePaneButton.addRelatedGap();
        notePaneButton.addFixedNarrow(removeButton);
        notePaneButton.addUnrelatedGap();
        notePaneButton.addFixedNarrow(new JLabel(BTrek.getRBString("WSNDMsg")));
        
         
        JPanel topBar = topButtonBar.getPanel();
        topBar.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                                           new EmptyBorder(10,10,10,10)));
         //topBar.setBackground(new Color(220,215,200));

        JPanel bottomBar = bottomButtonBar.getPanel();
        bottomBar.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                                               new EmptyBorder(10,10,10,10)));
        
       /* JPanel notePaneButtonBar = notePaneButton.getPanel();
        notePaneButtonBar.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                                               new EmptyBorder(10,10,10,10)));*/

        // ------- note -------------
        // JPanel notePane = new JPanel(new BorderLayout());
        JPanel notePane = notePaneButton.getPanel();
        notePane.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                                             // new EmptyBorder(5,10,5,10)));
                                            new EmptyBorder(10,10,10,10)));
       // notePane.add(new JLabel(BTrek.getRBString("WSNDMsg")),
      //               BorderLayout.WEST);

        // ------- add all the component together ---------
        JPanel buttonPane = new JPanel(new BorderLayout());
       // buttonPane.add(notePaneButtonBar, BorderLayout.NORTH);
        buttonPane.add(notePane, BorderLayout.NORTH);
        buttonPane.add(topBar, BorderLayout.CENTER);
        buttonPane.add(bottomBar, BorderLayout.SOUTH);

        framePane.add(wkShiftSclPane, BorderLayout.CENTER);
        
        framePane.add(buttonPane, BorderLayout.SOUTH);

         JSplitPane prodSplPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);//true,wkShiftSclPane,wkShiftSclPane1);//VERTICAL_SPLIT);
        prodSplPane.setOneTouchExpandable(true);
        prodSplPane.setDividerLocation(200);
        getContentPane().add(prodSplPane);
       prodSplPane.setTopComponent(wkShiftSclPane);
       prodSplPane.setBottomComponent(buttonPane);
    }

    private void loadAutorunStatus(){
        try{
            String SETUP_FILE_NAME = BTrek.globalsetting();
            //String SETUP_FILE_NAME = "setup/globalSetting.mrt";
            //read the global setting file to initialise the database IP address
            File setupFile = new File(SETUP_FILE_NAME);
            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);

                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                    }
                    else if(newLine.charAt(0) == '/'){
                        //System.out.println("\tIgnore Comment Line");
                    }
                    else{
                        //System.out.println("\t"+newLine);
                        String GlobalVarName = "";
                        String GlobalVarValue = "";
						try{

		                    StringTokenizer token = new StringTokenizer(newLine, "=");
	                        GlobalVarName = token.nextToken();    	                    
		                    GlobalVarName = GlobalVarName.trim();
		                    
		                    //System.out.println(GlobalVarName+"|"+GlobalVarValue);
		
		                    if(GlobalVarName.equals("WKSHIFT")){
								GlobalVarValue = token.nextToken();
			                    GlobalVarValue = GlobalVarValue.trim();
		    					
		    					if(GlobalVarValue.equals("AUTORUN")){
		                            System.out.println("------- AutoRun Mode On ---------");
		                            autorunChkBox.setSelected(true);
		                        }
		                        else{
		                            System.out.println("------- AutoRun Mode Off ---------");
		                            autorunChkBox.setSelected(false);
		                        }
		                    }
                                    
                                    if(GlobalVarName.equals("AUTOLOGOUT")){
                                            GlobalVarValue = token.nextToken();
			                    GlobalVarValue = GlobalVarValue.trim();
		    					
		    					if(GlobalVarValue.equals("TRUE")){
		                            //System.out.println("------- AutoRun Mode On ---------");
		                            autoLogoutChkBox.setSelected(true);
                                            autologout_flag = true;
		                        }
		                        else{
		                            //System.out.println("------- AutoRun Mode Off ---------");
		                            autoLogoutChkBox.setSelected(false);
                                            autologout_flag = false;
		                        }
		                    }


	                    } catch (Exception exToken){
	                    	System.err.println("loadImagePathNLang: "+exToken);
	                    	if(!GlobalVarName.equals("")){
		                    	JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal")+GlobalVarName+" ", BTrek.getRBString("Message"), 1);
	                    	}
	                    	else{
		                    	JOptionPane.showMessageDialog(null, BTrek.getRBString("errLoadGlobal"), BTrek.getRBString("Message"), 1);
	                    	}
	                    	System.exit(1);
	                    }


                    }

                }
                br.close();
                fr.close();
            }
        } catch (Exception ex){
            System.out.println(ex);
        }


    }

    private void saveAutorun(){
        try{
            //String SETUP_FILE_NAME = "setup/globalSetting.mrt";
            //String SETUP_FILE_NAME2 = "setup/globalSetting2.mrt";
            String SETUP_FILE_NAME = BTrek.globalsetting();
            String SETUP_FILE_NAME2 = BTrek.globalsetting2();
            //read the global setting file to initialise the database IP address
            File setupFile = new File(SETUP_FILE_NAME);
            File setupFile2 = new File(SETUP_FILE_NAME2);

            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);
                FileWriter fw     = new FileWriter(setupFile2);
                BufferedWriter bw = new BufferedWriter(fw);

                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                        bw.write(newLine);
                        bw.newLine();
                    }
                    else if(newLine.charAt(0) == '/'){
                        //System.out.println("\tIgnore Comment Line");
                        bw.write(newLine);
                        bw.newLine();
                    }
                    else{
                        //System.out.println("\t"+newLine);
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = token.nextToken();
                        GlobalVarName = GlobalVarName.trim();
                        //System.out.println(GlobalVarName+"|"+GlobalVarValue);

                        if(GlobalVarName.equals("WKSHIFT")){
                            if(autorunChkBox.isSelected()){
                                //System.out.println("------- AutoRun Mode On ---------");
                                bw.write(GlobalVarName+"=AUTORUN");
                                bw.newLine();
                            }
                            else{
                                //System.out.println("------- AutoRun Mode Off ---------");
                                bw.write(GlobalVarName+"=MANUAL");
                                bw.newLine();
                            }
                        }
                        else{
                            bw.write(newLine);
                            bw.newLine();
                        }
                    }

                }
                br.close();
                bw.flush();
                bw.close();

                setupFile.delete();
                setupFile2.renameTo(new File(SETUP_FILE_NAME));
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
    }

    private void saveAutoLogout(){
        try{
            //String SETUP_FILE_NAME = "setup/globalSetting.mrt";
            //String SETUP_FILE_NAME2 = "setup/globalSetting2.mrt";
            String SETUP_FILE_NAME = BTrek.globalsetting();
            String SETUP_FILE_NAME2 = BTrek.globalsetting2();
            //read the global setting file to initialise the database IP address
            File setupFile = new File(SETUP_FILE_NAME);
            File setupFile2 = new File(SETUP_FILE_NAME2);

            String newLine = new String();
            if(setupFile.exists()){
                FileReader fr     = new FileReader(setupFile);
                BufferedReader br = new BufferedReader(fr);
                FileWriter fw     = new FileWriter(setupFile2);
                BufferedWriter bw = new BufferedWriter(fw);

                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                        bw.write(newLine);
                        bw.newLine();
                    }
                    else if(newLine.charAt(0) == '/'){
                        //System.out.println("\tIgnore Comment Line");
                        bw.write(newLine);
                        bw.newLine();
                    }
                    else{
                        //System.out.println("\t"+newLine);
                        StringTokenizer token = new StringTokenizer(newLine, "=");
                        String GlobalVarName = token.nextToken();
                        GlobalVarName = GlobalVarName.trim();
                        //System.out.println(GlobalVarName+"|"+GlobalVarValue);

                        if(GlobalVarName.equals("AUTOLOGOUT")){
                            if(autoLogoutChkBox.isSelected()){
                                //System.out.println("------- AutoRun Mode On ---------");
                                bw.write(GlobalVarName+"=TRUE");
                                bw.newLine();
                                autologout_flag = true;
                            }
                            else{
                                //System.out.println("------- AutoRun Mode Off ---------");
                                bw.write(GlobalVarName+"=FALSE");
                                bw.newLine();
                                autologout_flag = false;
                            }
                        }
                        else{
                            bw.write(newLine);
                            bw.newLine();
                        }
                    }

                }
                br.close();
                bw.flush();
                bw.close();

                setupFile.delete();
                setupFile2.renameTo(new File(SETUP_FILE_NAME));
            }
        } catch (Exception ex){
            System.out.println(ex);
        }
    }

   
    private void displayWorkShift(){
       Vector data = null;
       // breaktime();
        String SBreak1hrtxt = null,SBreak1mintxt = null,SBreak2hrtxt= null,SBreak2mintxt = null,SBreak3hrtxt= null,SBreak3mintxt= null,
            SBreak4hrtxt= null,SBreak4mintxt= null,SBreak5hrtxt= null,SBreak5mintxt= null,
            EBreak1hrtxt= null,EBreak1mintxt= null,EBreak2hrtxt= null,EBreak2mintxt= null,EBreak3hrtxt= null,EBreak3mintxt= null,
             EBreak4hrtxt= null,EBreak4mintxt= null,EBreak5hrtxt= null,EBreak5mintxt= null,
             SBreak6hrtxt= null,SBreak6mintxt= null,SBreak7hrtxt= null,SBreak7mintxt= null,SBreak8hrtxt= null,SBreak8mintxt= null,
            SBreak9hrtxt= null,SBreak9mintxt= null,SBreak10hrtxt= null,SBreak10mintxt= null,
            EBreak6hrtxt= null,EBreak6mintxt= null,EBreak7hrtxt= null,EBreak7mintxt= null,EBreak8hrtxt= null,EBreak8mintxt= null,
            EBreak9hrtxt= null,EBreak9mintxt= null,EBreak10hrtxt= null,EBreak10mintxt= null;
        
        try {
            ResultSet rs = psselbreaktime.executeQuery();
            while(rs.next())
            {
                SBreak1hrtxt=rs.getString("BREAK1HR");
                SBreak1mintxt=rs.getString("BREAK1MIN");
                SBreak2hrtxt=rs.getString("BREAK2HR");
                SBreak2mintxt=rs.getString("BREAK2MIN");
                SBreak3hrtxt=rs.getString("BREAK3HR");
                SBreak3mintxt=rs.getString("BREAK3MIN");
                SBreak4hrtxt=rs.getString("BREAK4HR");
                SBreak4mintxt=rs.getString("BREAK4MIN");
                SBreak5hrtxt=rs.getString("BREAK5HR");
                SBreak5mintxt=rs.getString("BREAK5MIN");
                SBreak6hrtxt=rs.getString("BREAK6HR");
                SBreak6mintxt=rs.getString("BREAK6MIN");
                SBreak7hrtxt=rs.getString("BREAK7HR");
                SBreak7mintxt=rs.getString("BREAK7MIN");
                SBreak8hrtxt=rs.getString("BREAK8HR");
                SBreak8mintxt=rs.getString("BREAK8MIN");
                SBreak9hrtxt=rs.getString("BREAK9HR");
                SBreak9mintxt=rs.getString("BREAK9MIN");
                SBreak10hrtxt=rs.getString("BREAK10HR");
                SBreak10mintxt=rs.getString("BREAK10MIN");
                
                EBreak1hrtxt=rs.getString("EBREAK1HR");
                EBreak1mintxt=rs.getString("EBREAK1MIN");
                EBreak2hrtxt=rs.getString("EBREAK2HR");
                EBreak2mintxt=rs.getString("EBREAK2MIN");
                EBreak3hrtxt=rs.getString("EBREAK3HR");
                EBreak3mintxt=rs.getString("EBREAK3MIN");
                EBreak4hrtxt=rs.getString("EBREAK4HR");
                EBreak4mintxt=rs.getString("EBREAK4MIN");
                EBreak5hrtxt=rs.getString("EBREAK5HR");
                EBreak5mintxt=rs.getString("EBREAK5MIN");
                EBreak6hrtxt=rs.getString("EBREAK6HR");
                EBreak6mintxt=rs.getString("EBREAK6MIN");
                EBreak7hrtxt=rs.getString("EBREAK7HR");
                EBreak7mintxt=rs.getString("EBREAK7MIN");
                EBreak8hrtxt=rs.getString("EBREAK8HR");
                EBreak8mintxt=rs.getString("EBREAK8MIN");
                EBreak9hrtxt=rs.getString("EBREAK9HR");
                EBreak9mintxt=rs.getString("EBREAK9MIN");
                EBreak10hrtxt=rs.getString("EBREAK10HR");
                EBreak10mintxt=rs.getString("EBREAK10MIN");
            }
            rs.close();
            } catch (SQLException ex) {
            Logger.getLogger(WorkShift.class.getName()).log(Level.SEVERE, null, ex);
        }
        Shift1hrtxt.setText(SBreak1hrtxt);Shift1mintxt.setText(SBreak1mintxt);
        Shift2hrtxt.setText(SBreak2hrtxt);Shift2mintxt.setText(SBreak2mintxt);
        Shift3hrtxt.setText(SBreak3hrtxt);Shift3mintxt.setText(SBreak3mintxt);
        Shift4hrtxt.setText(SBreak4hrtxt);Shift4mintxt.setText(SBreak4mintxt);
        Shift5hrtxt.setText(SBreak5hrtxt);Shift5mintxt.setText(SBreak5mintxt);
        Shift6hrtxt.setText(SBreak6hrtxt);Shift6mintxt.setText(SBreak6mintxt);
        Shift7hrtxt.setText(SBreak7hrtxt);Shift7mintxt.setText(SBreak7mintxt);
        Shift8hrtxt.setText(SBreak8hrtxt);Shift8mintxt.setText(SBreak8mintxt);
        Shift9hrtxt.setText(SBreak9hrtxt);Shift9mintxt.setText(SBreak9mintxt);
        Shift10hrtxt.setText(SBreak10hrtxt);Shift10mintxt.setText(SBreak10mintxt);
       
        EShift1hrtxt.setText(EBreak1hrtxt);EShift1mintxt.setText(EBreak1mintxt);
        EShift2hrtxt.setText(EBreak2hrtxt);EShift2mintxt.setText(EBreak2mintxt);
        EShift3hrtxt.setText(EBreak3hrtxt);EShift3mintxt.setText(EBreak3mintxt);
        EShift4hrtxt.setText(EBreak4hrtxt);EShift4mintxt.setText(EBreak4mintxt);
        EShift5hrtxt.setText(EBreak5hrtxt);EShift5mintxt.setText(EBreak5mintxt);
        EShift6hrtxt.setText(EBreak6hrtxt);EShift6mintxt.setText(EBreak6mintxt);
        EShift7hrtxt.setText(EBreak7hrtxt);EShift7mintxt.setText(EBreak7mintxt);
        EShift8hrtxt.setText(EBreak8hrtxt);EShift8mintxt.setText(EBreak8mintxt);
        EShift9hrtxt.setText(EBreak9hrtxt);EShift9mintxt.setText(EBreak9mintxt);
        EShift10hrtxt.setText(EBreak10hrtxt);EShift10mintxt.setText(EBreak10mintxt);

        try{
         //  psSelect.setString(1,BTrek.getIPAddress());
            psSelect.setString(1,BTrek.getProductionLine());
            data = BTrek.getDB().preQueryToVector(psSelect);
            //System.out.println(data);
            if(Shift1hrtxt.getText().equals(""))
                Shift1hrtxt.setText("0");
            int S1hr = Integer.parseInt(Shift1hrtxt.getText().toString());
            if(S1hr>12)
                S1hr=S1hr-12;
            
          //  String S1hr =Shift1hrtxt.getText();
          //  DateFormat sdf = new SimpleDateFormat("H");
           // Date date1 = sdf.parse(S1hr); 
          //  System.out.print("HH::MM "+date1.toString());
            if(data.size() == 0){
                Vector rowData = new Vector();
                rowData.add(new Integer(1));
                rowData.add(defaultDate);
                rowData.add(new Boolean(false));
                rowData.add(defaultDate);
                rowData.add(new Boolean(false));
                rowData.add(defaultDate);
                rowData.add(new Boolean(false));
                data.add(rowData);
                //JOptionPane.showMessageDialog(wkShiftFrame, "Please save the shift time, as it is the first time you set it.");
            }
            else{

                //parse data to required format
                Vector rowData = null;
                int [] NDCol = {2,4,6};

                for(int i=0; i < data.size(); i++){
                    rowData = (Vector)data.elementAt(i);
                    for(int j=0; j < NDCol.length; j++){
                        if(rowData.elementAt(NDCol[j]).toString().trim().equals("Y"))
                            rowData.setElementAt(new Boolean(true), NDCol[j]);
                        else
                            rowData.setElementAt(new Boolean(false), NDCol[j]);
                    }
                }
            }
         
           
        } catch (Exception ex){
            JOptionPane.showMessageDialog(wkShiftFrame, ex, BTrek.getRBString("Message"), 1);
        }

        //store tmpWkShiftData

        tmpWkShiftData.clear();
        for(int i=0; i < data.size(); i++){
            Vector curRow = (Vector)data.elementAt(i);
            Vector newRow = new Vector();
            for(int j=0 ; j < curRow.size(); j++){
                newRow.add(curRow.elementAt(j));
            }
            tmpWkShiftData.add(newRow);
        }

        MyTableModel wkShiftTM = new MyTableModel(data, colName);
        wkShiftTM.setStartEditColumn(1);
        wkShiftTable.setModel(wkShiftTM);

        wkShiftTable.setCellSelectionEnabled(true);
        wkShiftTable.setColumnSelectionAllowed(true);
        wkShiftTable.setRowSelectionAllowed(true);
        wkShiftTable.setRowHeight(20);


        int [] timeCol = {1,3,5};
        for(int i=0; i < timeCol.length; i++){
            TableColumn col = wkShiftTable.getColumnModel().getColumn(timeCol[i]);
            col.setCellEditor(new TimeEditor());
            // If you want to make the cell appear like a spinner in its
            // non-editing state, also set the spinner renderer
             col.setCellRenderer(new SMRTTimeRenderer(new SimpleDateFormat ("hh:mm a"),
                                SwingConstants.CENTER));
          
            
          /*  DateFormat df = new SimpleDateFormat("HH");
            String formatdate="";
            try {
                formatdate = df.format(df.parse(wrkdate));
            } catch (ParseException ex) {
                Logger.getLogger(WorkShift.class.getName()).log(Level.SEVERE, null, ex);
            }
             System.out.print(wrkdate+"timeCol " +formatdate);*/
            
        }
          
        
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {60,100,25,100,25,100,25};
        for(int i=0; i < widthSize.length; i++){
            column = wkShiftTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
           
        }
    }
    
    


    /********************************************
     * ActionListenter
     *
     ********************************************/

    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        BTrek.getWorkShift().setAlwaysOnTop(false);
        // -- Setup Menu --
        if(source == closeButton){
            wkShiftFrame.setVisible(false);
        }
        else if(source == addButton){
            int rowCount = ((MyTableModel)wkShiftTable.getModel()).getRowCount();
            if(rowCount < 9){ //limit the total workShift to 9 shift maximum => prevent calculation error in
                //production report as shift query uses 'like' and cannot distinguish between shift 1 and 10
                //this is so as shift 100 is also part of shift 1 but overtime!
                Vector newRow = new Vector();
                newRow.add(new Integer(rowCount+1));
                newRow.add(defaultDate);
                newRow.add(new Boolean(false));
                newRow.add(defaultDate);
                newRow.add(new Boolean(false));
                newRow.add(defaultDate);
                newRow.add(new Boolean(false));

                ((MyTableModel)wkShiftTable.getModel()).addRow(newRow);
            }
        }
        else if(source == removeButton){
            int rowCount = ((MyTableModel)wkShiftTable.getModel()).getRowCount();
            if(rowCount > 1)
                ((MyTableModel)wkShiftTable.getModel()).removeLastRow();
        }
        else if(source == editButton){
            setFormEditable(true);
        }
        else if(source == startStopButton){
            if(startStopButton.isSelected()){
                startStopButton.setText(BTrek.getRBString("WSStopShiftButton"));
                startStopButton.setForeground(Color.RED);

                //execute shift Start
                startWkShift(true);
                save_flag=true;
            }
            else{
                startStopButton.setText(BTrek.getRBString("WSStartShiftButton"));
                startStopButton.setForeground(Color.BLACK);

                //execute shift stop
                startWkShift(false);
            }
        }
        else if(source == saveButton){
            saveAction();
        }
        else if(source == autorunChkBox){
            //System.out.println("CheckBox: ");
            saveAutorun();
        }
        else if(source == autoLogoutChkBox){
            saveAutoLogout();
        }
    }

    private void setFormEditable(boolean enable){
        
        editButton.setEnabled(!enable);
        addButton.setEnabled(enable);
        removeButton.setEnabled(enable);
        saveButton.setEnabled(enable);
        wkShiftTable.clearSelection();
        wkShiftTable.setEnabled(enable);
    }

    private void saveAction(){
        //check if input is valid, else don't save
        if(!checkInputValid()){
            return;
        }
        save_flag=false;
        GregorianCalendar curDate = new GregorianCalendar();
        try{
            //delete old workshift setup
//            psDelete.setString(1,BTrek.getIPAddress());
            psDelete.setString(1,BTrek.getProductionLine());
            BTrek.getDB().preQueryToUpdateDB(psDelete);

            //insert new workShift setup
            psInsert.setString(8,"127.0.0.1");
            psInsert.setString(9,BTrek.getProductionLine());
            for(int i=0; i < wkShiftTable.getRowCount(); i++){
                psInsert.setInt(1, ((Integer)wkShiftTable.getValueAt(i,0)).intValue());
                for(int j=1; j < 6; j=j+2){
                    //componentDate = returnDateFormatter.parse("01/01/1970 "+String.valueOf(wkShiftTable.getValueAt(i,j)).substring(11,19));
                    //java.sql.Date newDate = new java.sql.Date(componentDate.getTime());
                
                    //curDate.setTime((java.util.Date)wkShiftTable.getValueAt(i,j));
                    //curDate.set(1970,0,1); //reset the date to the same date, keeping the time
                    //JOptionPane.showMessageDialog(null,"01/01/1970 "+String.valueOf(wkShiftTable.getValueAt(i,j)).substring(11,19));
                    //psInsert.setDate(j+1, new java.sql.Date(curDate.getTimeInMillis()));
                    GregorianCalendar curWkDate = new GregorianCalendar();
                    SimpleDateFormat formatter_wk = new SimpleDateFormat ("dd/MM/yyyy");
                    String dateNow_wk = formatter_wk.format(curWkDate.getTime());
                    java.sql.Date sqlcur_date = new java.sql.Date (formatter_wk.parse(dateNow_wk).getTime());
                    
                    psInsert.setString(j+1, "01/01/1970 "+String.valueOf(wkShiftTable.getValueAt(i,j)).substring(11,19));
                   // Calendar currentDate = Calendar.getInstance();
                   // Date todaydate = new Date();
                    String hronly=String.valueOf(wkShiftTable.getValueAt(i,j)).substring(11,19);
                    SimpleDateFormat formatter = new SimpleDateFormat ("HH");
                    String dateNow = formatter.format(formatter.parse(hronly));
                    //String formatdate =  df.format(df.parse(date).getTime());
                    java.sql.Timestamp endShiftTime;
                 //psInsert.setString(j+1, endShiftTime+String.valueOf(wkShiftTable.getValueAt(i,j)).substring(11,19));
               //  System.out.println("DATE "+j+","+String.valueOf(wkShiftTable.getValueAt(i,j)).substring(11,19)+","+j+"\n");
               //  System.out.println("hronly "+dateNow+"\n");
                    if(((Boolean)wkShiftTable.getValueAt(i, j+1)).booleanValue())
                        psInsert.setString((j+2), "Y");
                    else
                        psInsert.setString((j+2), "N");
                }
                BTrek.getDB().preQueryToUpdateDB(psInsert);
            }

            //find the total Save shift
            Vector totalShiftValue = BTrek.getDB().preQueryToVector(psTotalShift);
            int TOTAL_WORK_SHIFT = Integer.parseInt(totalShiftValue.elementAt(0).toString());

            String selPayCat = "SELECT DISTINCT(shift) FROM paycat";
            Vector payCatShift = BTrek.getMasterDB().queryToVector(selPayCat);

            int TOTAL_PAY_SHIFT = payCatShift.size();
            //System.out.println("\nPayCatShift: "+TOTAL_PAY_SHIFT+
            //	       "\nWorkShift: "+TOTAL_WORK_SHIFT+"\n");

            //CHECK IF NEED TO ADJUST THE PAY CATEGORY ACCORDINGLY
            if(TOTAL_WORK_SHIFT > TOTAL_PAY_SHIFT){
                //need to insert new pay category w.r.t new shift(s)
                int numOfInsert = TOTAL_WORK_SHIFT - TOTAL_PAY_SHIFT;
                for(int i=1; i <= numOfInsert; i++){
                    for(int j=0; j < DAY_OF_WEEK.length; j++){
                        psInsertPay.setInt(1, (TOTAL_PAY_SHIFT + i)); //shift
                        psInsertPay.setString(2, DAY_OF_WEEK[j]);      //day of week
                        psInsertPay.setInt(3, j);                      //OrderIndex
                        BTrek.getMasterDB().preQueryToUpdateDB(psInsertPay);
                    }
                }
            }
            else if(TOTAL_WORK_SHIFT < TOTAL_PAY_SHIFT){
                //need to delete pay category w.r.t removed shift(s)
                int numOfDelete = TOTAL_PAY_SHIFT - TOTAL_WORK_SHIFT;
                for(int i=0; i < numOfDelete; i++){
                    psDeletePay.setInt(1, (TOTAL_PAY_SHIFT-i));
                    BTrek.getMasterDB().preQueryToUpdateDB(psDeletePay);
                }
            }
            
            psupbreaktime.setString(1,Shift1hrtxt.getText());
            psupbreaktime.setString(2,Shift1mintxt.getText());
            psupbreaktime.setString(3,Shift2hrtxt.getText());
            psupbreaktime.setString(4,Shift2mintxt.getText());
            psupbreaktime.setString(5,Shift3hrtxt.getText());
            psupbreaktime.setString(6,Shift3mintxt.getText());
            psupbreaktime.setString(7,Shift4hrtxt.getText());
            psupbreaktime.setString(8,Shift4mintxt.getText());
            psupbreaktime.setString(9,Shift5hrtxt.getText());
            psupbreaktime.setString(10,Shift5mintxt.getText());
            psupbreaktime.setString(11,Shift6hrtxt.getText());
            psupbreaktime.setString(12,Shift6mintxt.getText());
            psupbreaktime.setString(13,Shift7hrtxt.getText());
            psupbreaktime.setString(14,Shift7mintxt.getText());
            psupbreaktime.setString(15,Shift8hrtxt.getText());
            psupbreaktime.setString(16,Shift8mintxt.getText());
            psupbreaktime.setString(17,Shift9hrtxt.getText());
            psupbreaktime.setString(18,Shift9mintxt.getText());
            psupbreaktime.setString(19,Shift10hrtxt.getText());
            psupbreaktime.setString(20,Shift10mintxt.getText());
            psupbreaktime.setString(21,EShift1hrtxt.getText());
            psupbreaktime.setString(22,EShift1mintxt.getText());
            psupbreaktime.setString(23,EShift2hrtxt.getText());
            psupbreaktime.setString(24,EShift2mintxt.getText());
            psupbreaktime.setString(25,EShift3hrtxt.getText());
            psupbreaktime.setString(26,EShift3mintxt.getText());
            psupbreaktime.setString(27,EShift4hrtxt.getText());
            psupbreaktime.setString(28,EShift4mintxt.getText());
            psupbreaktime.setString(29,EShift5hrtxt.getText());
            psupbreaktime.setString(30,EShift5mintxt.getText());
            psupbreaktime.setString(31,EShift6hrtxt.getText());
            psupbreaktime.setString(32,EShift6mintxt.getText());
            psupbreaktime.setString(33,EShift7hrtxt.getText());
            psupbreaktime.setString(34,EShift7mintxt.getText());
            psupbreaktime.setString(35,EShift8hrtxt.getText());
            psupbreaktime.setString(36,EShift8mintxt.getText());
            psupbreaktime.setString(37,EShift9hrtxt.getText());
            psupbreaktime.setString(38,EShift9mintxt.getText());
            psupbreaktime.setString(39,EShift10hrtxt.getText());
            psupbreaktime.setString(40,EShift10mintxt.getText());
            BTrek.getDB().preQueryToUpdateDB(psupbreaktime);
             displayWorkShift();

        } catch (Exception ex){
            JOptionPane.showMessageDialog(wkShiftFrame, ex, BTrek.getRBString("Message"), 1);
        }
        

        //set form not editable
        setFormEditable(false);

        //redisplay the save value from database
       
    }
 
    private boolean checkInputValid(){

        if(wkShiftTable.getRowCount() == 0)
            return true;

        int numTimeElement = 3 * wkShiftTable.getRowCount();
        long [] shiftTime = new long [numTimeElement];

        int index = 0;
        int[] NDCol = {2,4,6};
        int[] timeCol = {1,3,5};

        GregorianCalendar curDate = new GregorianCalendar();

        //store all the time
        for(int i=0; i < wkShiftTable.getRowCount(); i++){
            for(int j=0; j < NDCol.length; j++){
                curDate.setTime((java.util.Date)wkShiftTable.getValueAt(i,timeCol[j]));
                curDate.set(1970,0,1); //reset the date to the same date, keeping the time

                shiftTime[index] = curDate.getTimeInMillis();
                //System.out.println("ShiftTime: "+shiftTime[index]+" index: "+index);
                if(((Boolean)wkShiftTable.getValueAt(i,NDCol[j])).booleanValue()){
                    shiftTime[index] += DAY_IN_MILLIS;
                    //System.out.println("ShiftTime (rollOver): "+shiftTime[index]+" index: "+index);
                }
                index++;
            }
        }

        String [] TimeDesc = {BTrek.getRBString("WSStartT"),
                              BTrek.getRBString("WSEndT"),
                              BTrek.getRBString("WSEndOT")};

        //compare time   start time 1 <= end time 1 <= end overtime 1 < start time 2 ....
        for(int k=0; k < (shiftTime.length - 1); k++){
            if(shiftTime[k] > shiftTime[k+1]){
                int timeOneShift = (k/3) + 1;
                int timeTwoShift = ((k+1)/3) + 1;
                int timeOne = k%3;
                int timeTwo = (k+1)%3;
                JOptionPane.showMessageDialog(wkShiftFrame,
                                              TimeDesc[timeOne]+" ["+BTrek.getRBString("WSShift")+" "+timeOneShift+
                                              "] "+BTrek.getRBString("WSEntryErr1Msg")+" "+
                                              TimeDesc[timeTwo]+" ["+BTrek.getRBString("WSShift")+" "+timeTwoShift+"]!", BTrek.getRBString("Message"), 1);
                return false;
            }
        }

        //duration of the start time of the 1 shift and end overtime of the last shift
        //cannot be greater than 1 day
        long timeDuration = shiftTime[shiftTime.length-1] - shiftTime[0];
        if(timeDuration > DAY_IN_MILLIS){
            JOptionPane.showMessageDialog(wkShiftFrame,
                                          BTrek.getRBString("WSOver1DayErr"), BTrek.getRBString("Message"), 1);
            return false;
        }

        return true;
    }

    private void startWkShift(boolean startFlag){
        if(startFlag){
            //no more editing of the workshift
            setFormEditable(false);
            editButton.setEnabled(false);

            if(wkShiftClk == null){
                wkShiftClk = new WkShiftTimer(this);
            }
            wkShiftClk.start();
//        	SendMsg.sendUpdateShift();


        }
        else{
            //enable edit button
            editButton.setEnabled(true);

            /******* stop the shift, update production line database and log all out from the terminals ********/
            wkShiftClk.stop();
            BTrek.getStatusBar().setCurWorkShift((java.util.Date)curWkDateLocal,-1,BTrek.getRBString("WSShStopMsg"),false);
            java.sql.Timestamp endShiftTime = new java.sql.Timestamp(System.currentTimeMillis());
            this.updateCurWkDateNTime((java.util.Date)curWkDateLocal,curWkDayOfWeekLocal,-1,endShiftTime);
            
//            SendMsg.sendUpdateShift();
            

            //stop the timer
            //will return
            // -- curWkDate (java.util.Date),
            // -- DayOfWeek (String)
            // -- curShift (Integer)
            // -- nextWakeupTime (Long) [Time in Millisecs]

        }
    }

    // wkDateShift is a vector used to store returned values
    // It should return 4 values
    // -- curWkDate (java.util.Date),
    // -- DayOfWeek (String) - including Holiday
    // -- curShift (Integer)
    // -- nextWakeupTime (Long) [Time in Millisecs]
    // -- EndShiftTime (java.sql.TimeStamp);

    // return MSG to be display: ENDSHIFT_MSG or ENDSHIFT_WARNING_MSG or NO_MSG
    //    if return = -1, there is a problem finding the current WorkDate!

    public int findCurWkDateNShift(Vector wkDateShift){
        try {
            //refresh to obtain the actual shift time
            displayWorkShift();
            

            int NUM_TIME_ELEMENT = 3;  //starttime, endtime, endovertime

            //starttime, endtime, endovertime
            int numTimeElement = NUM_TIME_ELEMENT * wkShiftTable.getRowCount();
            long [] shiftTime = new long [numTimeElement];

            int index = 0;
            int[] NDCol = {2,4,6};
            int[] timeCol = {1,3,5};

            GregorianCalendar curWkDate = new GregorianCalendar();
            curWkDate.add(Calendar.DAY_OF_MONTH, -1);
            int yearValue = curWkDate.get(Calendar.YEAR);
            int monthValue = curWkDate.get(Calendar.MONTH);
            int curWkDateValue = curWkDate.get(Calendar.DAY_OF_MONTH); //set to yesterday

            //store all the time
            for(int i=0; i < wkShiftTable.getRowCount(); i++){
                for(int j=0; j < NDCol.length; j++){
                    curWkDate.setTime((java.util.Date)wkShiftTable.getValueAt(i,timeCol[j]));
                    curWkDate.set(yearValue,monthValue,curWkDateValue); //set to yesterday

                    shiftTime[index] = curWkDate.getTimeInMillis();
                   // System.out.println("ShiftTime: "+curWkDate.getTime()+" index: "+index);
                    if(((Boolean)wkShiftTable.getValueAt(i,NDCol[j])).booleanValue()){
                        shiftTime[index] += DAY_IN_MILLIS;
                   //     System.out.println("ShiftTime (rollOver): "+shiftTime[index]+" index: "+index);
                    }
                    index++;
                }
            }


            //get current time
            GregorianCalendar timeNowCal = new GregorianCalendar();
//             System.out.println("\nCurrent Time21: "+timeNowCal.getTimeInMillis());
            Date datenow = new Date();
            SimpleDateFormat formatter = new SimpleDateFormat ("MM/dd/yyyy hh:mm:00.000 a");
            String dateNow = formatter.format(timeNowCal.getTime());
            datenow=formatter.parse(dateNow);
            timeNowCal.setTime(datenow); 
//            System.out.println("\nCurrent Time: "+timeNowCal.getTimeInMillis());
//            System.out.println("\nCurrent Time: "+formatter.format(timeNowCal.getTime()));
//            System.out.println("\nCurrent Time: "+formatter.format(timeNowCal.getTimeInMillis()));
            long timeNow = timeNowCal.getTimeInMillis();

            String [] TimeDesc = {BTrek.getRBString("WSStartT"),
                                  BTrek.getRBString("WSEndT"),
                                  BTrek.getRBString("WSEndOT")};

            for(int i=0; i < 2; i++){ // check yesterday and today day if it is curWkDate

                // find if the time fall for yesterdar workDate or today workDate
                //System.out.println("\n******* check if curWkDate is "+curWkDate.getTime()+"**********");

                int returnMsg = NO_MSG;
                Integer curShift = null;
                long nextWakeTime = 0;
                long timeTillEndShift = 0;

                for(int k=0; k < (shiftTime.length - 1); k++){ //check loop for workShift range
                    int timeOneShift = (k/NUM_TIME_ELEMENT) + 1; //workShift value
                    int timeTwoShift = ((k+1)/NUM_TIME_ELEMENT) + 1;
                    int timeOneIndex = k%NUM_TIME_ELEMENT;   //index 0,1,2: start time, end time, end over time
                    int timeTwoIndex = (k+1)% NUM_TIME_ELEMENT;

                    //System.out.println("     "+TimeDesc[timeOneIndex]+" [Shift "+timeOneShift+
                    //		   "], "+
                    //		   TimeDesc[timeTwoIndex]+" [Shift "+timeTwoShift+"]!");

                    // if both Time are the same, skip and start check on the next time
                    // ie.  startTime 7pm, endTime 7pm , endOverTime 8pm
                    //      then skip to check between endTime and endOverTime

                    // check which range the current time fall under
                    if(shiftTime[k] != shiftTime[k+1]){	//check time interval
                        if(timeNow >= shiftTime[k] && timeNow < shiftTime[k+1]){
                            try {
                                //found!, check which is the range
                                Vector curshiftVec = BTrek.getDB().preQueryToVector(pscheckcurshift);
                                String cur_shift = curshiftVec.elementAt(0).toString();
                                returnMsg = NO_MSG;
                                curShift = null;
                                nextWakeTime = shiftTime[k+1] - timeNow;
                                System.out.print( shiftTime[k+1]);
                                timeTillEndShift = nextWakeTime;
                                System.out.print("nextWakeTime: "+nextWakeTime);
                                switch(timeOneIndex){
                                case 0: //start time - end time range (normal working time)
                                      curShift = new Integer(timeOneShift);
                                     // Vector curshift= new Vector();                                      BTrek.gettcpclient().sendData("WarningMsg!");terrence
                                    //  StringTokenizer token = new StringTokenizer(cur_shift, "0");
                                    //  cur_shift=token.nextToken();
                                      //  BTrek.gettcpclient().sendData("logoutallstation!");
                                    //re-adjust the next wake up accordingly
                                    if(nextWakeTime > WARNING_INTERVAL){ //not yet warning
                                            nextWakeTime = nextWakeTime - WARNING_INTERVAL;
                                            if((!cur_shift.equals(curShift.toString()))&&(save_flag)){
                                            //BTrek.gettcpclient().sendData("logoutallstation!");
                                                try{
                                                    if(autoLogoutChkBox.isSelected()){
                                                        autologout_flag = true;
                                                        BTrek.getEmpLog().logoutAllEmp(curShift);}
                                                }catch(Exception ex){
                                                    System.err.print(ex);
                                                }
                                              //  System.out.println("case 0, nextWakeTime > WARNING_INTERVAL ");
                                        }
                                    }
                                    else if(nextWakeTime > PRE_END_SHIFT_TRIGGER){
                                        //warning internal//change to OT
                                        //end time
                                        returnMsg = ENDSHIFT_WARNING_MSG;
                                        nextWakeTime = nextWakeTime - PRE_END_SHIFT_TRIGGER;
                                        rerunNologout = true;
                                      //  System.out.println("case 0, nextWakeTime > PRE_END_SHIFT_TRIGGER ");
                                    }
                                    else{
                                        //ending workshift  (less than PRE_END_SHIFT_TRIGGER)
                                        returnMsg = ENDSHIFT_MSG;
                                       // System.out.println("case 0, else ");
                                        //add the nextWakeup time here if the wake up too early before the next shift
                                    }

                                    break;
                                case 1: //end time - end time range (overtime)
                                    curShift = new Integer(timeOneShift*100);

                                    //re-adjust the next wake up accordingly
                                    if(nextWakeTime > WARNING_INTERVAL){ //not yet warning
                                        nextWakeTime = nextWakeTime - WARNING_INTERVAL;
                                       System.out.println("case 1, nextWakeTime > WARNING_INTERVAL "+nextWakeTime);
                                                 
                                    }
                                    else if(nextWakeTime > PRE_END_SHIFT_TRIGGER){
                                        //warning internal
                                        rerunNologout = true;
                                        record_oldcurshift=curShift;
                                       //  System.out.println("logout all 100" +cur_shift+","+curShift.toString()+save_flag);
                                        returnMsg = ENDSHIFT_WARNING_MSG;
                                        nextWakeTime = nextWakeTime - PRE_END_SHIFT_TRIGGER;
                                        BTrek.gettcpclient().sendData("WarningMsg!");
//                                        if((cur_shift.equals(curShift.toString()))&&(save_flag)){
//                                             try{
//                                                 BTrek.getEmpLog().logoutAllEmp();
//                                                }catch(Exception ex){
//                                                    System.err.print(ex);
//                                                }
//                                        }
                                        System.out.println("case 1.2, nextWakeTime > PRE_END_SHIFT_TRIGGER "+nextWakeTime);
                                        //before 1 mins
                                    }
                                    else{
                                        //ending workshift  (less than PRE_END_SHIFT_TRIGGER)
                                        returnMsg = ENDSHIFT_MSG;
//                                          try{
//                                                 BTrek.getEmpLog().logoutAllEmp(curShift);
//                                                }catch(Exception ex){
//                                                    System.err.print(ex);
//                                                }
//                                      System.out.println("case 1.3, nextWakeTime > PRE_END_SHIFT_TRIGGER ");
                                        //add the nextWakeup time here if the wake up too early before the next shift
                                    }
                                    break;
                                case 2: //end overtime - start time (idle time between shifts)
                                    curShift = new Integer(-1);
    //                                if(rerunNologout){
    //                                    rerunNologout = false;
    //                                    try{
    //                                             BTrek.getEmpLog().logoutAllEmp();
    //                                            }catch(Exception ex){
    //                                                System.err.print(ex);
    //                                            }
    //                                }
                                  //  System.out.println("logout all 10000" +cur_shift+","+curShift.toString()+save_flag);
                                    // no message
                                    System.out.println("case 2");
                                    break;
                                }

                                // ----------- prepare return values -----------

                                // get day of week
                                String DayOfWeek = null;
                                //reset the time to zero before return
                                curWkDate.set(Calendar.HOUR_OF_DAY, 0);
                                curWkDate.set(Calendar.MINUTE, 0);
                                             
                                curWkDate.set(Calendar.SECOND, 0);
                                curWkDate.set(Calendar.MILLISECOND, 0);

                                if(isHoliday(curWkDate.getTime())){
                                    DayOfWeek = DAY_OF_WEEK[0];
                                }
                                else{
                                    DayOfWeek = DAY_OF_WEEK[curWkDate.get(Calendar.DAY_OF_WEEK)];
                                }

                                wkDateShift.clear();// ----------- prepare return values -----------
                                wkDateShift.add(curWkDate.getTime());
                                wkDateShift.add(DayOfWeek);
                                wkDateShift.add(curShift);
                                wkDateShift.add(new Long(nextWakeTime));
                               // long endShiftTime = System.currentTimeMillis()+timeTillEndShift;
                                long endShiftTime =  timeNowCal.getTimeInMillis()+timeTillEndShift;
                                wkDateShift.add(new java.sql.Timestamp(endShiftTime)); //endShiftTime

                                /*
                                System.out.println("- Found the curWorkDate & Shift -");
                                System.out.println(" CurWkDate: "+curWkDate.getTime());
                                System.out.println(" Day of Week: "+DayOfWeek);
                                System.out.println(" CurShift: "+curShift);
                                System.out.println(" NextWakeTime: "+nextWakeTime/3600000+":"+
                                                   (nextWakeTime%3600000)/60000+":"+
                                                   ((nextWakeTime%3600000)%60000)/1000);
                                System.out.println(" Message: "+returnMsg);
                                */
                                return returnMsg;
                            } catch (SQLException ex) {
                                Logger.getLogger(WorkShift.class.getName()).log(Level.SEVERE, null, ex);
                            }
                        }
                    }
                }

                for(int m=0; m < shiftTime.length; m++){
                    shiftTime[m] += DAY_IN_MILLIS;  //add one day to the shift time
                }

                // timeNow is between endOverTime of the last shift of previous workDate
                // and startTime of the first shift of the new workDate
                if(timeNow < shiftTime[0]){
                    nextWakeTime = shiftTime[0] - timeNow;
                    timeTillEndShift = nextWakeTime;


                    //reset the time to zero before return
                    curWkDate.set(Calendar.HOUR_OF_DAY, 0);
                    curWkDate.set(Calendar.MINUTE, 0);
                    curWkDate.set(Calendar.SECOND, 0);
                    curWkDate.set(Calendar.MILLISECOND, 0);

                    // get day of week
                    String DayOfWeek = null;
                    if(isHoliday(curWkDate.getTime())){
                        DayOfWeek = DAY_OF_WEEK[0];
                    }
                    else{
                        DayOfWeek = DAY_OF_WEEK[curWkDate.get(Calendar.DAY_OF_WEEK)];
                    }

                    wkDateShift.clear();//clear the vector
                    wkDateShift.add(curWkDate.getTime());
                    wkDateShift.add(DayOfWeek);
                    wkDateShift.add(new Integer(-1));
                    wkDateShift.add(new Long(nextWakeTime));
                   // long endShiftTime = System.currentTimeMillis()+timeTillEndShift;
                    long endShiftTime =  timeNowCal.getTimeInMillis()+timeTillEndShift;
                   
                    wkDateShift.add(new java.sql.Timestamp(endShiftTime)); //endShiftTime

                    /*
                    System.out.println("- Found the curWorkDate & Shift -");
                    System.out.println(" CurWkDate: "+curWkDate.getTime());
                    System.out.println(" Day of Week: "+DayOfWeek);
                    System.out.println(" CurShift: -1");
                    System.out.println(" NextWakeTime: "+nextWakeTime/3600000+":"+
                                       (nextWakeTime%3600000)/60000);
                    System.out.println(" Message: "+returnMsg);
                    */

                    returnMsg = NO_MSG;
                    return returnMsg;
                }

                //not found yesterday, re-adjust to today curWkDate
                curWkDate.add(Calendar.DAY_OF_MONTH, +1);

            }

            System.out.println("Error: cannot find workshift!!!!");

            
        } catch (ParseException ex) {
            Logger.getLogger(WorkShift.class.getName()).log(Level.SEVERE, null, ex);
        }
        return -1;
    }

    public void updateCurWkDateNTime(java.util.Date wkDate, String dayOfWeek, int curShift,
                                     java.sql.Timestamp endShiftTime){
        try{//java.util.Date wkDate
            curWkDateLocal = new java.sql.Date(wkDate.getTime());
           // System.out.print("curWkDateLocal : " +curWkDateLocal);
            curWkDayOfWeekLocal = dayOfWeek;
            curWkShiftLocal = curShift;
            
            psUpdate.setDate(1, curWkDateLocal);
            psUpdate.setString(2, curWkDayOfWeekLocal);
            psUpdate.setInt(3, curWkShiftLocal);
            psUpdate.setTimestamp(4, endShiftTime);
            psUpdate.setString(5, "127.0.0.1");
            BTrek.getDB().preQueryToUpdateDB(psUpdate);
            System.out.println("CurWkDateNTime updated in the database!");
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,BTrek.getRBString("WSDBErrMsg") +ex, BTrek.getRBString("Message"), 1);
        }
    }

    // it is assumed that the time element of the input chkDate is set to 0:00:00
    private boolean isHoliday(java.util.Date chkDate){
        try{
            psHoliday.setDate(1, new java.sql.Date(chkDate.getTime()));
            Vector returnValue = BTrek.getMasterDB().preQueryToVector(psHoliday);
            //System.out.println(returnValue);
            if(returnValue.elementAt(0).toString().equals("1")){
                return true;
            }

        } catch (Exception ex){
            System.out.println("Error in Check Holiday:\n"+ex);
        }

        return false;
    }

    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/

    public void showFrame(){
        check_breaktimetable();
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(WorkShift.class.getName()).log(Level.SEVERE, null, ex);
        }
              
            setIconImage(icon);
        //call the generic show()
        wkShiftFrame.show();
        if(wkShiftFrame.getState() == Frame.ICONIFIED){
            wkShiftFrame.setState(Frame.NORMAL);
        }
        wkShiftFrame.toFront();
        displayWorkShift();
        setFormEditable(false); 
        if(startStopButton.getText().toString().equals(BTrek.getRBString("WSStopShiftButton"))){
            editButton.setEnabled(false);}
    }
     private void check_breaktimetable(){
        try {
            // pscheckbreaktime,psinsert_breaktime
          Vector vbtime = new Vector();
          vbtime = BTrek.getDB().preQueryToVector(pscheckbreaktime);
          if(vbtime.size()<1){
            psinsert_breaktime.setString(1,Shift1hrtxt.getText());
            psinsert_breaktime.setString(2,Shift1mintxt.getText());
            psinsert_breaktime.setString(3,Shift2hrtxt.getText());
            psinsert_breaktime.setString(4,Shift2mintxt.getText());
            psinsert_breaktime.setString(5,Shift3hrtxt.getText());
            psinsert_breaktime.setString(6,Shift3mintxt.getText());
            psinsert_breaktime.setString(7,Shift4hrtxt.getText());
            psinsert_breaktime.setString(8,Shift4mintxt.getText());
            psinsert_breaktime.setString(9,Shift5hrtxt.getText());
            psinsert_breaktime.setString(10,Shift5mintxt.getText());
            psinsert_breaktime.setString(11,Shift6hrtxt.getText());
            psinsert_breaktime.setString(12,Shift6mintxt.getText());
            psinsert_breaktime.setString(13,Shift7hrtxt.getText());
            psinsert_breaktime.setString(14,Shift7mintxt.getText());
            psinsert_breaktime.setString(15,Shift8hrtxt.getText());
            psinsert_breaktime.setString(16,Shift8mintxt.getText());
            psinsert_breaktime.setString(17,Shift9hrtxt.getText());
            psinsert_breaktime.setString(18,Shift9mintxt.getText());
            psinsert_breaktime.setString(19,Shift10hrtxt.getText());
            psinsert_breaktime.setString(20,Shift10mintxt.getText());
            psinsert_breaktime.setString(21,EShift1hrtxt.getText());
            psinsert_breaktime.setString(22,EShift1mintxt.getText());
            psinsert_breaktime.setString(23,EShift2hrtxt.getText());
            psinsert_breaktime.setString(24,EShift2mintxt.getText());
            psinsert_breaktime.setString(25,EShift3hrtxt.getText());
            psinsert_breaktime.setString(26,EShift3mintxt.getText());
            psinsert_breaktime.setString(27,EShift4hrtxt.getText());
            psinsert_breaktime.setString(28,EShift4mintxt.getText());
            psinsert_breaktime.setString(29,EShift5hrtxt.getText());
            psinsert_breaktime.setString(30,EShift5mintxt.getText());
            psinsert_breaktime.setString(31,EShift6hrtxt.getText());
            psinsert_breaktime.setString(32,EShift6mintxt.getText());
            psinsert_breaktime.setString(33,EShift7hrtxt.getText());
            psinsert_breaktime.setString(34,EShift7mintxt.getText());
            psinsert_breaktime.setString(35,EShift8hrtxt.getText());
            psinsert_breaktime.setString(36,EShift8mintxt.getText());
            psinsert_breaktime.setString(37,EShift9hrtxt.getText());
            psinsert_breaktime.setString(38,EShift9mintxt.getText());
            psinsert_breaktime.setString(39,EShift10hrtxt.getText());
            psinsert_breaktime.setString(40,EShift10mintxt.getText());
            psinsert_breaktime.setString(41,BTrek.getProductionLine());
            BTrek.getDB().preQueryToUpdateDB(psinsert_breaktime);
          }
        } catch (SQLException ex) {
            Logger.getLogger(WorkShift.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void autoStartShift(){
        if(autoStartFlag){
            if(autorunChkBox.isSelected()){
                startStopButton.doClick();
            }
            autoStartFlag = false;
        }
    }

    public int getTotalShift(){
        //refresh shift and return number of shift
        //displayWorkShift();
        //return wkShiftTable.getRowCount();

        return tmpWkShiftData.size();
    }

    public java.sql.Date getCurWkDate(){
        //demo
//        GregorianCalendar curCal = new GregorianCalendar(2006, 7, 4, 0, 0, 0); //demo - 4 August 2006 (month-1)
//        java.sql.Date curDate = new java.sql.Date(curCal.getTimeInMillis()); //demo
//        return curDate; //demo

        //original
        return curWkDateLocal;

    }
    public int getCurWkShift(){
        return curWkShiftLocal;
    }
    public String getCurWkDayOfWeek(){
        return curWkDayOfWeekLocal;
    }

    //return the time left in minutes before the current shift end
    public int getShiftDueDuration(){
        
        
        //displayWorkShift(); //refresh the table first

        //System.out.println("TmpWkShiftVec: "+tmpWkShiftData);
        //System.out.println("CurTableVec: "+(Vector)(((MyTableModel)wkShiftTable.getModel()).getAllData()));


        int dueDuration = 0;
        GregorianCalendar timeVar = new GregorianCalendar();
        java.util.Date curTime_inDate = timeVar.getTime();
        long curTime = timeVar.getTimeInMillis();

        timeVar.setTime((java.util.Date)curWkDateLocal); //set CurWkDate

        int curDay = timeVar.get(Calendar.DAY_OF_MONTH);
        int curMonth = timeVar.get(Calendar.MONTH);
        int curYear = timeVar.get(Calendar.YEAR);

        SimpleDateFormat formatter = new SimpleDateFormat ("dd/MM/yy HH:mm:ss");

        if((curWkShiftLocal > 0) && (curWkShiftLocal < 100)){ //normal shift
            Vector curWkShiftRow = (Vector)tmpWkShiftData.elementAt(curWkShiftLocal-1);

            //set the end shift time - column 3
            //timeVar.setTime((java.util.Date)wkShiftTable.getValueAt((curWkShiftLocal-1),3));
            //timeVar.set(curYear, curMonth, curDay);
            //boolean rollOverFlag = ((Boolean)wkShiftTable.getValueAt((curWkShiftLocal-1), 4)).booleanValue();


            timeVar.setTime((java.util.Date)curWkShiftRow.elementAt(3));
            timeVar.set(curYear, curMonth, curDay);
            boolean rollOverFlag = ((Boolean)curWkShiftRow.elementAt(4)).booleanValue();

            if(rollOverFlag){
                timeVar.add(Calendar.DAY_OF_MONTH, 1); //roll to next day time
            }
            //System.out.println("curTime:"+formatter.format(curTime_inDate)+
            //	       " endTime:"+formatter.format(timeVar.getTime()) );
            dueDuration = (int)(timeVar.getTimeInMillis() - curTime)/60000;  //return in Minutes

        }
        else if(curWkShiftLocal >= 100){ //overTimeShift
            Vector curWkShiftRow = (Vector)tmpWkShiftData.elementAt((curWkShiftLocal/100)-1);

            //set the end shift time - column 5
            //timeVar.setTime((java.util.Date)wkShiftTable.getValueAt(((curWkShiftLocal/100)-1),5));
            //timeVar.set(curYear, curMonth, curDay);
            //boolean rollOverFlag = ((Boolean)wkShiftTable.getValueAt(((curWkShiftLocal/100)-1), 6)).booleanValue();

            timeVar.setTime((java.util.Date)curWkShiftRow.elementAt(5));
            timeVar.set(curYear, curMonth, curDay);
            boolean rollOverFlag = ((Boolean)curWkShiftRow.elementAt(6)).booleanValue();

            if(rollOverFlag){
                timeVar.add(Calendar.DAY_OF_MONTH, 1); //roll to next day time
            }

            //System.out.println("curTime:"+formatter.format(curTime_inDate)+
            //	       " endTime:"+formatter.format(timeVar.getTime()) );

            dueDuration = (int)(timeVar.getTimeInMillis() - curTime)/60000;  //return in Minutes
        }
        
       /*  for(int i=0; i < wkShiftTable.getRowCount(); i++){
              
                    String Starttime=String.valueOf(wkShiftTable.getValueAt(i,1)).substring(11,19);
                    String[] S_time =Starttime.split(":");
                    int Shourtest = Integer.parseInt(S_time[0]);
                    int S1mintest = Integer.parseInt(S_time[1]);
                    int S1hourtext=Integer.parseInt(Shift1hrtxt.getText());
                    int S2hourtext=Integer.parseInt(Shift2hrtxt.getText());
                    int S3hourtext=Integer.parseInt(Shift3hrtxt.getText());
                    int S4hourtext=Integer.parseInt(Shift4hrtxt.getText());
                    int S5hourtext=Integer.parseInt(Shift5hrtxt.getText());
                    int S6hourtext=Integer.parseInt(Shift6hrtxt.getText());
                    int S7hourtext=Integer.parseInt(Shift7hrtxt.getText());
                    int S8hourtext=Integer.parseInt(Shift8hrtxt.getText());
                    int S9hourtext=Integer.parseInt(Shift9hrtxt.getText());
                    int S10hourtext=Integer.parseInt(Shift10hrtxt.getText());
                    int S1mintext=Integer.parseInt(Shift1mintxt.getText());
                    int S2mintext=Integer.parseInt(Shift2mintxt.getText());
                    int S3mintext=Integer.parseInt(Shift3mintxt.getText());
                    int S4mintext=Integer.parseInt(Shift4mintxt.getText());
                    int S5mintext=Integer.parseInt(Shift5mintxt.getText());
                    int S6mintext=Integer.parseInt(Shift6mintxt.getText());
                    int S7mintext=Integer.parseInt(Shift7mintxt.getText());
                    int S8mintext=Integer.parseInt(Shift8mintxt.getText());
                    int S9mintext=Integer.parseInt(Shift9mintxt.getText());
                    int S10mintext=Integer.parseInt(Shift10mintxt.getText());
                    
                    String Endtime=String.valueOf(wkShiftTable.getValueAt(i,3)).substring(11,19);
                    String[] E_time =Endtime.split(":");
                    int Ehourtest = Integer.parseInt(E_time[0]);
                    int E1mintest = Integer.parseInt(E_time[1]);
                    int E1hourtext=Integer.parseInt(EShift1hrtxt.getText());
                    int E2hourtext=Integer.parseInt(EShift2hrtxt.getText());
                    int E3hourtext=Integer.parseInt(EShift3hrtxt.getText());
                    int E4hourtext=Integer.parseInt(EShift4hrtxt.getText());
                    int E5hourtext=Integer.parseInt(EShift5hrtxt.getText());
                    int E6hourtext=Integer.parseInt(EShift6hrtxt.getText());
                    int E7hourtext=Integer.parseInt(EShift7hrtxt.getText());
                    int E8hourtext=Integer.parseInt(EShift8hrtxt.getText());
                    int E9hourtext=Integer.parseInt(EShift9hrtxt.getText());
                    int E10hourtext=Integer.parseInt(EShift10hrtxt.getText());
                    int E1mintext=Integer.parseInt(EShift1mintxt.getText());
                    int E2mintext=Integer.parseInt(EShift2mintxt.getText());
                    int E3mintext=Integer.parseInt(EShift3mintxt.getText());
                    int E4mintext=Integer.parseInt(EShift4mintxt.getText());
                    int E5mintext=Integer.parseInt(EShift5mintxt.getText());
                    int E6mintext=Integer.parseInt(EShift6mintxt.getText());
                    int E7mintext=Integer.parseInt(EShift7mintxt.getText());
                    int E8mintext=Integer.parseInt(EShift8mintxt.getText());
                    int E9mintext=Integer.parseInt(EShift9mintxt.getText());
                    int E10mintext=Integer.parseInt(EShift10mintxt.getText());
                   
                    int Thour = 0,Tmin1 = 0,Tmin2 = 0,Tmin3 = 0,Tmin4 = 0,Tmin5 = 0; 
                    int Tmin6 = 0,Tmin7 = 0,Tmin8 = 0,Tmin9 = 0,Tmin10 = 0;
                    if((Shourtest<=S1hourtext)&&(E1hourtext<=Ehourtest)){
                        //if(S1mintest<S1mintext)
                            Thour = E1hourtext-S1hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin1 = E1mintext-S1mintext;
                            Tmin1 = Tmin1 +Thour;
                    }
                    if((Shourtest<=S2hourtext)&&(E2hourtext<=Ehourtest)){
                            Thour = E2hourtext-S2hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin2 = E2mintext-S2mintext;
                            Tmin2 = Tmin2 +Thour;
                    }
                    if((Shourtest<=S3hourtext)&&(E3hourtext<=Ehourtest)){
                            Thour = E3hourtext-S3hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin3 = E3mintext-S3mintext;
                            Tmin3 = Tmin3 +Thour;
                    }
                    if((Shourtest<=S4hourtext)&&(E4hourtext<=Ehourtest)){
                            Thour = E4hourtext-S4hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin4 = E4mintext-S4mintext;
                            Tmin4 = Tmin4 +Thour;
                    }
                    if((Shourtest<=S5hourtext)&&(E5hourtext<=Ehourtest)){
                            Thour = E5hourtext-S5hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin5 = E5mintext-S5mintext;
                            Tmin5 = Tmin5 +Thour;
                    }
                    if((Shourtest<=S6hourtext)&&(E6hourtext<=Ehourtest)){
                            Thour = E6hourtext-S6hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin6 = E6mintext-S6mintext;
                            Tmin6= Tmin6 +Thour;
                    }
                    if((Shourtest<=S7hourtext)&&(E7hourtext<=Ehourtest)){
                            Thour = E7hourtext-S7hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin7 = E7mintext-S7mintext;
                            Tmin7 = Tmin7 +Thour;
                    }
                    if((Shourtest<=S8hourtext)&&(E8hourtext<=Ehourtest)){
                            Thour = E8hourtext-S8hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin8 = E8mintext-S8mintext;
                            Tmin8 = Tmin8 +Thour;
                    }
                    if((Shourtest<=S9hourtext)&&(E9hourtext<=Ehourtest)){
                            Thour = E9hourtext-S9hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin9 = E9mintext-S9mintext;
                            Tmin9 = Tmin9 +Thour;
                    }
                    if((Shourtest<=S10hourtext)&&(E10hourtext<=Ehourtest)){
                            Thour = E10hourtext-S10hourtext;
                            if(Thour>0){
                                Thour=Thour*60;
                            }
                            Tmin10 = E10mintext-S10mintext;
                            Tmin10 = Tmin10 +Thour;
                    
                    }
                    System.out.println("DATE "+String.valueOf(wkShiftTable.getValueAt(i,1)).substring(11,19)+","+i+"\n");
                    System.out.println(i+" hourtest ="+Shourtest+",mintest="+Ehourtest+",hourtext="+S1hourtext+", E1hourtext"+E1hourtext+"\n");
                   dueDuration = dueDuration-(Tmin1+Tmin2+Tmin3+Tmin4+Tmin5+ 
                    Tmin6 +Tmin7+Tmin8+Tmin9+Tmin10); 
                    System.out.println(i+" Total hourtest ="+Thour+",Tmin="+dueDuration+"\n");
      }
        
        */
        //System.out.println("Due Time: "+dueDuration);
        return dueDuration;
    }
    
 
     /* for(int i=0; i < wkShiftTable.getRowCount(); i++){
                for(int j=1; j < 6; j=j+2){
                    String hronly=String.valueOf(wkShiftTable.getValueAt(i,j)).substring(11,19);
                    String[] hr1 =hronly.split(":");
                    int hourtest = Integer.parseInt(hr1[0]);
                    int mintest = Integer.parseInt(hr1[1]);
                    System.out.println("DATE "+j+","+String.valueOf(wkShiftTable.getValueAt(i,j)).substring(11,19)+","+j+"\n");
                    System.out.println("hourtest ="+hourtest+",mintest="+mintest+"\n");
                }
      }
 }*/
 

}


class WkShiftTimer implements Runnable {
    private Thread clockThread = null;
    WorkShift myWkShift = null;

    public WkShiftTimer(WorkShift WSID){
        myWkShift = WSID;
    }

    public void start() {
        if (clockThread == null) {
            clockThread = new Thread(this, "WkShiftTimer");
            clockThread.start();
        }
    }
    public void run() {
        Thread myThread = Thread.currentThread();

        while (clockThread == myThread) {
            //System.out.println("\n Running WkShiftTime ...................."+
            //	       "........................................... ");

            //start the timer
            Vector wkDateNShiftVec = new Vector();
            // Return
            // -- curWkDate (java.util.Date),
            // -- DayOfWeek (String) - including Holiday
            // -- curShift (Integer)
            // -- nextWakeupTime (Long) [Time in Millisecs]
            int warningMsg = myWkShift.findCurWkDateNShift(wkDateNShiftVec);
            
            java.util.Date curWorkDate= (java.util.Date)wkDateNShiftVec.elementAt(0);
            String dayOfWeek = (String)wkDateNShiftVec.elementAt(1);
            int curShiftNo = ((Integer)wkDateNShiftVec.elementAt(2)).intValue();
            long nextWakeUpTime = ((Long)wkDateNShiftVec.elementAt(3)).longValue();
            java.sql.Timestamp endShiftTime = (java.sql.Timestamp)wkDateNShiftVec.elementAt(4);
            String warnMSG = "";

            if(warningMsg == myWkShift.ENDSHIFT_WARNING_MSG){
                //broadcast end of shift warning
                System.out.println("\n ****  broadcast End of Shift Warning !! ***** \n");
                warnMSG = BTrek.getRBString("WSEndShiftWarningMsg");
//                SendMsg.sendEndShiftWarning();
            }
            else if(warningMsg == myWkShift.ENDSHIFT_MSG){
                //export database just before the end of the shift
                EWLUTIL.updCurEWL();		
				ExportEWL.ExportByDate(BTrek.getWorkShift().getCurWkDate());
				BTrek.getAllStationStatus().printAttend();

                //broadcast auto logout and execute auto logout
                System.out.println("\n ****  broadcast End of Shift - AutoLogout !! ***** \n");
                warnMSG = BTrek.getRBString("WSEndShiftLogoutMsg");
          //      BTrek.gettcpclient().sendData("logoutallstation!");
//                SendMsg.sendUpdateShift();
                
                //start autoback up at the end of the shift
                if(BTrek.getAutoBackup()){
					DBBkupRestore.DBBkup();
				}
                
                //Singapore Machinery -- no auto logout
//                if(BTrek.getEmpLog() != null){
//                    BTrek.getEmpLog().update();
//                    BTrek.getEmpLog().logoutAllEmp();
//                }
            }
            //set appropiate date & wkShift & day of week in production line database
            myWkShift.updateCurWkDateNTime(curWorkDate,dayOfWeek,curShiftNo,endShiftTime);

            boolean isHoliday = false;
            if(dayOfWeek.equals(myWkShift.DAY_OF_WEEK[0])){
                isHoliday = true;
            }

            //set appropiate date & wkShift & day of week in system
            BTrek.getStatusBar().setCurWorkShift(curWorkDate,curShiftNo,warnMSG,isHoliday);
            java.sql.Timestamp curWorkDateTS = new java.sql.Timestamp(curWorkDate.getTime());
           // Calendar currentDate = Calendar.getInstance();
    //SimpleDateFormat formatter = new SimpleDateFormat ("EEE,dd/MM/yyyy hh:mm:ss");
//    String dateNow = formatter.format(currentDate.getTime());
    
			System.out.println("Turn on Workshift:"+curWorkDateTS+" ShiftNo:"+curShiftNo+" EndShiftTime:"+endShiftTime);

			if(warningMsg == myWkShift.NO_MSG){ //at the start of the shift
			    
				if(curShiftNo > 0){
		            //clean up EWL empty and unused entries belonging to 2 days ago or longer
    	            //System.out.println("Cleaning EWL!");
        	        //EWLClean.cleanEWL();  

					//move old EWL entry into prev_EWL, after shift starts
					System.out.println("Moving Previous EWL");
					//EWLUTIL.moveEWL();
                                        EWLUTIL.movetotxt(false);
				}
			}
//                        if(curShiftNo<0){
//                            EWLUTIL.moveEWL();//prevent for double count
//                            EWLUTIL.movetotxt();
//                        }
                        if((BTrek.getWorkShift().rerunNologout)&&(curShiftNo<0)){
                            BTrek.getWorkShift().rerunNologout = false;
                            int curshift=BTrek.getWorkShift().record_oldcurshift;
                          //  System.out.println("logout all station and employee");
                            try{
                                if(autologout_flag){
                                     BTrek.getEmpLog().logoutAllEmp(curshift);}
                                    }catch(Exception ex){
                                        System.err.print(ex);
                                    }
                         //   EWLUTIL.moveEWL();//prevent for double
                            //EWLUTIL.movetotxt();
                        }


            try {
                Thread.sleep(nextWakeUpTime);
            } catch (InterruptedException e){
                // the VM doesn't want us to sleep anymore,
                // so get back to work
            }
        }
    }

    // overrides stop method, not Thread's
    public void stop() {
        clockThread = null;
    }
}


