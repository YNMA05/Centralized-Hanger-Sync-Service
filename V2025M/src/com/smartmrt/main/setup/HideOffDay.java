// $Id: hideHolidayDay.java,v 1.5 2006/01/19 00:56:05 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 5 May 2003
 *
 * SMC prototype
 *********************************************************/

package com.smartmrt.main.setup;
     
import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
 
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.util.Set.*;
import java.text.*;

import java.sql.*;  //import all the JDBC classes

import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;


public class HideOffDay extends JFrame
            implements ActionListener, MouseListener, TableModelListener
{ //OffDay

    //internal field

    //******** GUI variable
    JFrame hideDayFrame;

    SimpleInternalFrame hideDayPaneSIF;
    SimpleInternalFrame hideDayForm;
    JPanel editPane;
    static int H_GAP = 8;
    static int V_GAP = 8;

    // Database variable
    static String selHideDate = "SELECT CAST(HideDate AS DATETIME), Description from HIDEDAY order by HideDate";
    static String insertHideDate = "INSERT INTO HIDEDAY (HideDate, Description) VALUES (?,?)";
    static String delHideDate = "DELETE FROM HIDEDAY WHERE HideDate=?";

    static PreparedStatement psSelect;
    static PreparedStatement psInsert;
    static PreparedStatement psDelete;


    static Vector hideDayVec;
    GregorianCalendar searchCalendar;
    GregorianCalendar reqCalendar;

    static int searchYear, searchMonth, searchDay;
    static int reqYear, reqMonth, reqDay;

    //table and its components to display respective database

    JScrollPane hideDayDBSclPane;
    JTable hideDayDBTable;
    JTable offDayTable;

    JTextField hideDayTxt;
    JTextField hideDayDescTxt;

    JButton hideButton;
    JButton unhideButton;
    

    static int hideDayDBTWidth = 250;
    static int hideDayDBTHeight = 300;

    // new/edit flag
    boolean newTrueEditFalseFlag;


    // **************************** calendar field *************************


    /*
     * Flag which determines wether or not the text field is editable
     *
     * @see #isEditable
     * @see #setEditable
     */
    private boolean isEditable = true;

    /*
     * The rate at which the user scrolls through the months on the
     * calendar when the arrow button at the top of the calendar are
     * held down.  Units are in months per second.
     *
     * @see #getMonthYearScrollRate
     * @see #setMonthYearScrollRate
     */
    private int monthYearScrollRate = 10;

    /*
     * The date which the user has selected.  Return null of the user chose
     * "CLEAR".
     *
     * @see #getDate
     * @see #setDate
     */
    private java.util.Date selectedDate;

    /*
     * The format in which the selected date will appear in the text field.
     *
     * @see #getDateFormat
     * @see #setDateFormat
     * @see #getDateFormatPattern
     * @see #setDateFormatPattern
     */
    private SimpleDateFormat returnDateFormatter = new SimpleDateFormat("dd/MM/yyyy");

    /*
     * Other non-accesored variables
     */
    private JPanel calendarPanel;
    private JButton todayButton, clearButton;
    private JButton prevMonthButton, nextMonthButton;
    private JButton prevYearButton, nextYearButton;
    private javax.swing.Timer nextMonthTimer, prevMonthTimer;
    private javax.swing.Timer nextYearTimer, prevYearTimer;
    private JLabel monthButton;
    private SimpleDateFormat monthyearFormatter = new SimpleDateFormat("MMMM yyyy");
    private JPanel dayHeaderPanel, dayPanel;
    private JLabel[] dayLabel = new JLabel[42];
    private java.util.Date todaysDate, displayedDate, componentDate;
    private GregorianCalendar displayedCalendar, todaysCalendar, selectedCalendar;
    private int todaysYear, todaysMonth, todaysDay, selectedYear, selectedMonth, selectedDay;
    private HashMap dayMap = new HashMap();


    Vector hideDayColName;

    //constructor
    public HideOffDay(){
        super(BTrek.getRBString("HDDBFrameTitle"));

        hideDayFrame = this;

        searchCalendar = new GregorianCalendar();
        reqCalendar = new GregorianCalendar();

        hideDayColName = new Vector();
        hideDayColName.add(BTrek.getRBString("TCHDDBHoliday"));
        hideDayColName.add(BTrek.getRBString("TCHDDBDesc"));

        


        //fetch hideDay code database and display them in the table
        try {
            psSelect = BTrek.getDB().getPreStat(selHideDate);
            psInsert = BTrek.getDB().getPreStat(insertHideDate);
            psDelete = BTrek.getDB().getPreStat(delHideDate);

        } catch (Exception exception){
            JOptionPane.showMessageDialog(null,"HideDay: initialzed:\n"+exception, BTrek.getRBString("Message"), 1);
        }

        createContent();
        pack();

        setResizable(false);

        int frameWidth = hideDayFrame.getWidth();
        int frameHeight = hideDayFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        //frame boundary (start_x, start_y, end_x, end_y)
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
        //System.out.println(this.getSize());
    }


    /**********************************************************************
     * holiday function call of this class that creates the GUI interface for
     * holiday code database access
     **********************************************************************/
    private void createContent (){
        //System.out.println("createContent");

        /***************************************
         * Creating the components
         ***************************************/

        Container contentPane = hideDayFrame.getContentPane();
        JPanel framePane = new JPanel(new BorderLayout(H_GAP, V_GAP));
        framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));

        //create Panel for hideDay database table and the edit form
        framePane.add(createHideDayPanel(), BorderLayout.WEST);
        framePane.add(createHideDayEditPanel(), BorderLayout.CENTER);
//        framePane.add(createHideDayPanel(), BorderLayout.CENTER);

        contentPane.add(framePane, BorderLayout.CENTER);

    }

    /***************************************************
     * Creating hideDayCodePanel
     ***************************************************/
//    private SimpleInternalFrame createHideDayPanel(){
        private JPanel createHideDayPanel(){
        //System.out.println("createHideDayPanel");
//        JPanel hideDayForm = new JPanel(new BorderLayout());
//        hideDayForm.setBorder(new EmptyBorder(0,0,0,0));
        
        hideDayPaneSIF = new SimpleInternalFrame(BTrek.getRBString("HDDBHideDay"));

        //create and show database table
        hideDayDBTable = new JTable();

        hideDayDBSclPane = new JScrollPane(hideDayDBTable);
        hideDayDBSclPane.setPreferredSize(new Dimension(hideDayDBTWidth,hideDayDBTHeight));
        hideDayDBSclPane.setMinimumSize(new Dimension(hideDayDBTWidth,hideDayDBTHeight));
        hideDayDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        hideDayDBSclPane.getViewport().setBackground(Color.WHITE);
        
 

        hideDayPaneSIF.setContent(hideDayDBSclPane);
 //       hideDayForm.add(hideDayPaneSIF, BorderLayout.CENTER);

        //--------, display the table, set the table config and settings
        displayHideDay();
        SMCUtility.displaySetting(hideDayDBTable);

        return hideDayPaneSIF;
//        return hideDayForm;
    }

    private JPanel createHideDayEditPanel(){
        //System.out.println("createhideDayEditPanel");

        editPane = new JPanel(new BorderLayout());

        editPane.add(createCalendarPanel(), BorderLayout.NORTH);
        editPane.add(createEditFormPanel(), BorderLayout.CENTER);
        //editPane.add(createExitButtonPanel(), BorderLayout.SOUTH);

        // ----- add action listener ----------
        hideDayDBTableAction();
        return editPane;
    }

    /*********************************************************
     * Creating editFormPanel
     *********************************************************/
    private JPanel createEditFormPanel(){
        //System.out.println("createEditFormPanel");

        // -- create edit form -----------------------------
        JPanel editForm = new JPanel(new BorderLayout());
        editForm.setBorder(new EmptyBorder(0,0,0,0));

        SimpleInternalFrame editFormSIF = new SimpleInternalFrame(BTrek.getRBString("HDDBEditForm"));

        hideDayTxt = new JTextField();
        hideDayTxt.addActionListener(this);
        hideDayDescTxt = new JTextField();
        hideButton = new JButton(BTrek.getRBString("HideButton"));
        hideButton.addActionListener(this);
        unhideButton = new JButton(BTrek.getRBString("UnhideButton"));
        unhideButton.addActionListener(this);

        // ----------------- create the layout -----------------------------
        FormLayout layout = new FormLayout("3dlu, F:P:G, 3dlu",
                                           "3dlu, P, P, 2dlu, P, P, 5dlu, P, 3dlu");

        PanelBuilder formBuilder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();

        formBuilder.addLabel(BTrek.getRBString("HDDBHideDay"), cc.xy(2, 2));
        formBuilder.add(hideDayTxt, cc.xy(2, 3));
        formBuilder.addLabel(BTrek.getRBString("HDDBDesc"), cc.xy(2, 5));
        formBuilder.add(hideDayDescTxt, cc.xy(2, 6));
        formBuilder.add(ButtonBarFactory.buildLeftAlignedBar(hideButton, unhideButton), cc.xy(2, 8));

        //set the form in the center of the panel
        JPanel editFormCenter = new JPanel();
        editFormCenter.add(formBuilder.getPanel());

        editFormSIF.setContent(editFormCenter);

        editForm.add(editFormSIF, BorderLayout.CENTER);

        return editForm;
    }


    private JPanel createExitButtonPanel(){
        return ButtonBarFactory.buildRightAlignedBar(createExitButton());
    }



    /*******************************************************************
     *  Internal Functions/Procedures
     *
     *  1) Display Function and Configuration Functions on the
     *     display components
     *  2) ACTION functions for the table selection and buttions
     *  3) Other util functions ie createExitButtons
     *******************************************************************/


    /************************************************
     * execute SQL query to fetch all data from hideDay
     * database and display it in the table
     ************************************************/
    private void displayHideDay(){
        //System.out.println("-- > displayhideDay");

        try{
            //System.out.println("%%%%%%% Query to display hideDay!\n"+selhideDay);
            hideDayVec = BTrek.getDB().preQueryToVector(psSelect);
            MyTableModel newTableModel = new MyTableModel(hideDayVec, hideDayColName);
            hideDayDBTable.setModel(newTableModel);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }


        hideDayDBTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer(SwingConstants.CENTER));
        hideDayDBTable.getTableHeader().setReorderingAllowed(false);

        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {100,200};

        for(int i=0; i < widthSize.length; i++){
            column = hideDayDBTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }

        //set the focus on the searchText
        //hideDayDBTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        //System.out.println("--> done displayhideDay");

    }



    /********************************************
     ** Private Methods - for the calendar
     ********************************************/

    private JPanel createCalendarPanel() {
        //System.out.println("createCalendarPanel");

        todaysDate = new java.util.Date();
        todaysCalendar = new GregorianCalendar();
        todaysCalendar.setTime(todaysDate);
        todaysYear = todaysCalendar.get(Calendar.YEAR);
        todaysMonth = todaysCalendar.get(Calendar.MONTH);
        todaysDay = todaysCalendar.get(Calendar.DAY_OF_MONTH);

        selectedDate = null;
        selectedCalendar = new GregorianCalendar();
        selectedYear = 0;
        selectedMonth = 0;
        selectedDay = 0;

        displayedDate = new java.util.Date();
        displayedCalendar = new GregorianCalendar();
        displayedCalendar.setTime(displayedDate);

        calendarPanel = new JPanel(new BorderLayout());
        calendarPanel.setBorder(new EmptyBorder(0,0,10,0));

        JPanel monthPanel = new JPanel(new BorderLayout());
        monthPanel.setBorder(BorderFactory.createEtchedBorder());

        prevMonthButton = new JButton("<");
        prevMonthButton.setBorder(BorderFactory.createEmptyBorder(4,4,4,4));
        prevMonthButton.setPressedIcon(prevMonthButton.getIcon()) ;
        prevMonthButton.setFocusPainted(false);
        prevMonthButton.addMouseListener(this);
        prevMonthTimer = new javax.swing.Timer((1000/monthYearScrollRate), monthYearScrollListener);
        prevMonthTimer.setInitialDelay(1000);

        prevYearButton = new JButton("<<");
        prevYearButton.setBorder(BorderFactory.createEmptyBorder(4,4,4,4));
        prevYearButton.setPressedIcon(prevYearButton.getIcon()) ;
        prevYearButton.setFocusPainted(false);
        prevYearButton.addMouseListener(this);
        prevYearTimer = new javax.swing.Timer((1000/monthYearScrollRate), monthYearScrollListener);
        prevYearTimer.setInitialDelay(1000);

        JPanel selectPrevPanel = new JPanel(new BorderLayout());
        selectPrevPanel.add(prevYearButton, BorderLayout.WEST);
        selectPrevPanel.add(prevMonthButton, BorderLayout.CENTER);

        monthPanel.add(selectPrevPanel, BorderLayout.WEST);

        monthButton = new JLabel("SEPTEMBER 8888", JLabel.CENTER);
        monthButton.setMinimumSize(new Dimension(100,16));
        monthButton.setPreferredSize(new Dimension(100,16));
        monthButton.setBorder(null);
        monthButton.addMouseListener(this);
        monthPanel.add(monthButton, BorderLayout.CENTER);

        //Icon rightButtonIcon = new ArrowIcon(SwingConstants.RIGHT);
        //nextMonthButton = new JButton(rightButtonIcon);
        nextMonthButton = new JButton(">");
        nextMonthButton.setBorder(BorderFactory.createEmptyBorder(4,4,4,4));
        nextMonthButton.setPressedIcon(nextMonthButton.getIcon()) ;
        nextMonthButton.setFocusPainted(false);
        nextMonthButton.addMouseListener(this);
        nextMonthTimer = new javax.swing.Timer((1000/monthYearScrollRate), monthYearScrollListener);
        nextMonthTimer.setInitialDelay(1000);

        nextYearButton = new JButton(">>");
        nextYearButton.setBorder(BorderFactory.createEmptyBorder(4,4,4,4));
        nextYearButton.setPressedIcon(nextYearButton.getIcon()) ;
        nextYearButton.setFocusPainted(false);
        nextYearButton.addMouseListener(this);
        nextYearTimer = new javax.swing.Timer((1000/monthYearScrollRate), monthYearScrollListener);
        nextYearTimer.setInitialDelay(1000);

        JPanel selectNextPanel = new JPanel(new BorderLayout());
        selectNextPanel.add(nextMonthButton, BorderLayout.WEST);
        selectNextPanel.add(nextYearButton, BorderLayout.CENTER);

        monthPanel.add(selectNextPanel, BorderLayout.EAST);

        dayHeaderPanel = new JPanel(new GridLayout(1, 7, 2, 2));
        dayHeaderPanel.setBackground(Color.white);
        JLabel dayTitleLabel1 = new JLabel("S", JLabel.RIGHT);
        dayTitleLabel1.setBackground(Color.white);
        dayTitleLabel1.setForeground(Color.red);
        dayHeaderPanel.add(dayTitleLabel1);
        JLabel dayTitleLabel2 = new JLabel("M", JLabel.RIGHT);
        dayTitleLabel2.setBackground(Color.white);
        dayTitleLabel2.setForeground(Color.black);
        dayHeaderPanel.add(dayTitleLabel2);
        JLabel dayTitleLabel3 = new JLabel("T", JLabel.RIGHT);
        dayTitleLabel3.setBackground(Color.white);
        dayTitleLabel3.setForeground(Color.black);
        dayHeaderPanel.add(dayTitleLabel3);
        JLabel dayTitleLabel4 = new JLabel("W", JLabel.RIGHT);
        dayTitleLabel4.setBackground(Color.white);
        dayTitleLabel4.setForeground(Color.black);
        dayHeaderPanel.add(dayTitleLabel4);
        JLabel dayTitleLabel5 = new JLabel("T", JLabel.RIGHT);
        dayTitleLabel5.setBackground(Color.white);
        dayTitleLabel5.setForeground(Color.black);
        dayHeaderPanel.add(dayTitleLabel5);
        JLabel dayTitleLabel6 = new JLabel("F", JLabel.RIGHT);
        dayTitleLabel6.setBackground(Color.white);
        dayTitleLabel6.setForeground(Color.black);
        dayHeaderPanel.add(dayTitleLabel6);
        JLabel dayTitleLabel7 = new JLabel("S", JLabel.RIGHT);
        dayTitleLabel7.setBackground(Color.white);
        dayTitleLabel7.setForeground(Color.black);
        dayHeaderPanel.add(dayTitleLabel7);

        dayPanel = new JPanel(new GridLayout(6, 7, 2, 2));
        dayPanel.setBackground(Color.white);
        dayPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Color.black));

        for (int i=0; i < dayLabel.length; i++) {
            dayLabel[i] = new JLabel("0", JLabel.RIGHT);
            dayLabel[i].setOpaque(true);
            dayLabel[i].setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
            dayLabel[i].addMouseListener(this);
            dayPanel.add(dayLabel[i]);
        }

        updateCalendarDisplay();

        JPanel buttonPanel = new JPanel(new GridLayout(1,2,6,6));
        buttonPanel.setBackground(Color.white);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        todayButton = new JButton(BTrek.getRBString("TodayButton"));
        todayButton.setMargin(new Insets(1, 2, 1, 2));
        todayButton.setFocusPainted(false);
        todayButton.addActionListener(this);
        buttonPanel.add(todayButton);

        clearButton = new JButton(BTrek.getRBString("ClearButton"));
        clearButton.setMargin(new Insets(1, 2, 1, 2));
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(this);
        buttonPanel.add(clearButton);

        GridBagLayout bottomPanelGridBag = new GridBagLayout();
        JPanel bottomPanel = new JPanel(bottomPanelGridBag);
        bottomPanel.setBackground(Color.white);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0,15,0,15));
        GridBagConstraints bottomPanelConstraints = new GridBagConstraints();
        buildConstraints(bottomPanelConstraints, 0, 0, 1, 1, 1, 0);
        bottomPanelConstraints.fill = GridBagConstraints.HORIZONTAL;
        bottomPanelConstraints.anchor = GridBagConstraints.CENTER;
        bottomPanelGridBag.setConstraints(dayHeaderPanel, bottomPanelConstraints);
        bottomPanel.add(dayHeaderPanel);

        buildConstraints(bottomPanelConstraints, 0, 1, 1, 1, 1, 0);
        bottomPanelConstraints.fill = GridBagConstraints.HORIZONTAL;
        bottomPanelConstraints.anchor = GridBagConstraints.CENTER;
        bottomPanelGridBag.setConstraints(dayPanel, bottomPanelConstraints);
        bottomPanel.add(dayPanel);

        buildConstraints(bottomPanelConstraints, 0, 2, 1, 1, 0, 0);
        bottomPanelConstraints.fill = GridBagConstraints.BOTH;
        bottomPanelGridBag.setConstraints(buttonPanel, bottomPanelConstraints);
        bottomPanel.add(buttonPanel);

        GridBagLayout mainPanelGridBag = new GridBagLayout();
        JPanel mainPanel = new JPanel(mainPanelGridBag);
        //		mainPanel.setBorder(BorderFactory.createRaisedBevelBorder());
        mainPanel.setBorder(BorderFactory.createMatteBorder(1,1,1,1,Color.black));
        GridBagConstraints mainPanelConstraints = new GridBagConstraints();
        buildConstraints(mainPanelConstraints, 0, 0, 1, 1, 0, 0);
        mainPanelConstraints.fill = GridBagConstraints.BOTH;
        mainPanelGridBag.setConstraints(monthPanel, mainPanelConstraints);
        mainPanel.add(monthPanel);

        buildConstraints(mainPanelConstraints, 0, 1, 1, 1, 1, 0);
        mainPanelConstraints.fill = GridBagConstraints.HORIZONTAL;
        mainPanelConstraints.anchor = GridBagConstraints.CENTER;
        mainPanelGridBag.setConstraints(bottomPanel, mainPanelConstraints);
        mainPanel.add(bottomPanel);

        calendarPanel.add(mainPanel, BorderLayout.CENTER);

        //System.out.println("\t Done creating Calendar");

        return calendarPanel;
    }

    private void updateCalendarDisplay() {
        monthButton.setText(monthyearFormatter.format(displayedCalendar.getTime()));


        displayedCalendar.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfDisplayedMonth = displayedCalendar.get(Calendar.DAY_OF_WEEK);
        int daysInDisplayedMonth = displayedCalendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        // Singapore Machinery: roll back the year if the selected Month is January
        if(displayedCalendar.get(Calendar.MONTH) == Calendar.JANUARY){
            displayedCalendar.roll(Calendar.YEAR, -1);
        }

        displayedCalendar.roll(Calendar.MONTH, -1);

        int daysInPrevDisplayedMonth = displayedCalendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        displayedCalendar.set(Calendar.DAY_OF_MONTH, daysInPrevDisplayedMonth);

        dayMap.clear();

        if (firstDayOfDisplayedMonth > 1) {
            for (int i=(firstDayOfDisplayedMonth-2); i > (-1); i--) {
                dayMap.put(dayLabel[i],displayedCalendar.getTime());
                int thisYear = displayedCalendar.get(Calendar.YEAR);
                int thisMonth = displayedCalendar.get(Calendar.MONTH);
                int thisDay = displayedCalendar.get(Calendar.DAY_OF_MONTH);
                dayLabel[i].setText(String.valueOf(thisDay));

                if (thisYear==selectedYear && thisMonth==selectedMonth && thisDay==selectedDay){
                    dayLabel[i].setBackground(Color.lightGray);
                    dayLabel[i].setForeground(Color.white);
                }
                else {
                    dayLabel[i].setBackground(Color.white);
                    dayLabel[i].setForeground(Color.lightGray);
                }

                if(isHideDay(displayedCalendar.getTime())){
                    dayLabel[i].setForeground(Color.yellow);
                }

                if (thisYear==todaysYear && thisMonth==todaysMonth && thisDay==todaysDay){
                    dayLabel[i].setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Color.black));
                }
                else {
                    dayLabel[i].setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
                }
                displayedCalendar.roll(Calendar.DAY_OF_MONTH, -1);
            }
        }


        displayedCalendar.roll(Calendar.MONTH, 1);
        displayedCalendar.set(Calendar.DAY_OF_MONTH, 1);

        // Singapore Machinery: roll forward the year if the selected Month is January
        if(displayedCalendar.get(Calendar.MONTH) == Calendar.JANUARY){
            displayedCalendar.roll(Calendar.YEAR, 1);
        }

        for (int i=(firstDayOfDisplayedMonth-1); i < (firstDayOfDisplayedMonth+daysInDisplayedMonth-1); i++) {
            dayMap.put(dayLabel[i],displayedCalendar.getTime());
            int thisYear = displayedCalendar.get(Calendar.YEAR);
            int thisMonth = displayedCalendar.get(Calendar.MONTH);
            int thisDay = displayedCalendar.get(Calendar.DAY_OF_MONTH);
            dayLabel[i].setText(String.valueOf(thisDay));

            if (thisYear==selectedYear && thisMonth==selectedMonth && thisDay==selectedDay) {
                dayLabel[i].setBackground(Color.lightGray);
                dayLabel[i].setForeground(Color.white);
            }
            else {
                dayLabel[i].setBackground(Color.white);
                dayLabel[i].setForeground(Color.black);
            }

            //display sunday in red font and hideDay in green font
            if(displayedCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY){
                dayLabel[i].setForeground(Color.red);
            }

            else if(isHideDay(displayedCalendar.getTime())){
                dayLabel[i].setForeground(Color.green);
            }

            if (thisYear==todaysYear && thisMonth==todaysMonth && thisDay==todaysDay) {
                dayLabel[i].setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Color.black));
            }
            else {
                dayLabel[i].setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
            }
            displayedCalendar.roll(Calendar.DAY_OF_MONTH, 1);
        }
        // Singapore Machinery: roll forward the year if the selected Month is DECEMBER
        if(displayedCalendar.get(Calendar.MONTH) == Calendar.DECEMBER){
            displayedCalendar.roll(Calendar.YEAR, 1);
        }

        displayedCalendar.roll(Calendar.MONTH, 1);
        displayedCalendar.set(Calendar.DAY_OF_MONTH, 1);

        for (int i=(firstDayOfDisplayedMonth+daysInDisplayedMonth-1); i < dayLabel.length; i++) {
            dayMap.put(dayLabel[i],displayedCalendar.getTime());
            int thisYear = displayedCalendar.get(Calendar.YEAR);
            int thisMonth = displayedCalendar.get(Calendar.MONTH);
            int thisDay = displayedCalendar.get(Calendar.DAY_OF_MONTH);
            dayLabel[i].setText(String.valueOf(thisDay));
            if (thisYear==selectedYear && thisMonth==selectedMonth && thisDay==selectedDay) {
                dayLabel[i].setBackground(Color.lightGray);
                dayLabel[i].setForeground(Color.white);
            }
            else {
                dayLabel[i].setBackground(Color.white);
                dayLabel[i].setForeground(Color.lightGray);
            }

            if(isHideDay(displayedCalendar.getTime())){
                dayLabel[i].setForeground(Color.yellow);
            }

            if (thisYear==todaysYear && thisMonth==todaysMonth && thisDay==todaysDay) {
                dayLabel[i].setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Color.black));
            }
            else {
                dayLabel[i].setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
            }
            displayedCalendar.roll(Calendar.DAY_OF_MONTH, 1);
        }

        displayedCalendar.roll(Calendar.MONTH, -1);
        displayedCalendar.set(Calendar.DAY_OF_MONTH, 1);

        // Singapore Machinery: roll back the year if the selected Month is DECEMBER
        if(displayedCalendar.get(Calendar.MONTH) == Calendar.DECEMBER){
            displayedCalendar.roll(Calendar.YEAR, -1);
        }
    }

    private void buildConstraints(GridBagConstraints gbc, int gx, int gy, int gw, int gh, int wx, int wy) {
        gbc.gridx = gx;
        gbc.gridy = gy;
        gbc.gridwidth = gw;
        gbc.gridheight = gh;
        gbc.weightx = wx;
        gbc.weighty = wy;
    }

    public void clearSelection(){
        hideDayTxt.setText("");
        hideDayDescTxt.setText("");
        selectedYear = 0;
        selectedMonth = 0;
        selectedDay = 0;
        updateCalendarDisplay();
    }

    private void setDate(java.util.Date myDate) {
        selectedDate = myDate;
        selectedCalendar.setTime(selectedDate);
        selectedYear = selectedCalendar.get(Calendar.YEAR);
        selectedMonth = selectedCalendar.get(Calendar.MONTH);
        selectedDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);
        displayedCalendar.setTime(selectedDate);
        hideDayTxt.setText(returnDateFormatter.format(selectedDate));

        //set the description if it is a hideDay
        findHideDay(selectedDate);

        updateCalendarDisplay();
    }
    //---------------- below are the action functions ---------------------

    /***********
     * put listener to the holidaycode database selection
     ***********/
    private void hideDayDBTableAction(){

        //********** set action on hideDayDB Table selection **************

        //set table single selectionMode
        hideDayDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        ListSelectionModel hideDayRowSM = hideDayDBTable.getSelectionModel();
        hideDayRowSM.addListSelectionListener(new ListSelectionListener() {
                                                  public void valueChanged(ListSelectionEvent le) {
                                                      int selectedRow;
                                                      ListSelectionModel lsm = (ListSelectionModel)le.getSource();

                                                      if (le.getValueIsAdjusting()) {
                                                          // System.out.println("values is changing");
                                                          return;
                                                      }

                                                      if (lsm.isSelectionEmpty()) {
                                                          //JptionPane.showMessageDialog(null,"No rows selected");
                                                          hideDayTxt.setText("");
                                                          hideDayDescTxt.setText("");
                                                      }
                                                      else {
                                                          //Display the selected row in the edit form
                                                          selectedRow = hideDayDBTable.getSelectedRow();
                                                          //System.out.println("SelectedRow = "+ selectedRow);
                                                          //int hideDayCol = SMCUtility.whichColumn(hideDayDBTable, "hideDay");
                                                          //int hideDayDescCol = SMCUtility.whichColumn(hideDayDBTable, "Description");
                                                          int hideDayCol = 0;
                                                          int hideDayDescCol = 1;
                                                          java.util.Date selDateValue =  (java.util.Date)hideDayDBTable.getValueAt(selectedRow,hideDayCol);
                                                          setDate(selDateValue);
                                                      }
                                                  }
                                              });
    }

    private void dateInputAction(){

        String hideDayValue = hideDayTxt.getText();
        hideDayValue = hideDayValue.trim();

        try{
            if(!hideDayValue.equals("")){
                java.util.Date inputDate = returnDateFormatter.parse(hideDayValue);
                setDate(inputDate);
            }


        } catch (ParseException pex){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("ErrInvalidDate"), BTrek.getRBString("Message"), 1);
        }

    }


    private void unhideAction(){

        //Display the selected row in the edit form
        int selectedRow = hideDayDBTable.getSelectedRow();
        //int hideDayCol = SMCUtility.whichColumn(hideDayDBTable, "hideDay");
        int hideDayCol = 0;
        String hideDayValue = hideDayTxt.getText();

        hideDayValue = hideDayValue.trim();

        if (hideDayValue.equals("")){
            JOptionPane.showMessageDialog(hideDayFrame,
                                          BTrek.getRBString("HDDBErrSelUnhideMsg"), BTrek.getRBString("Message"), 1);
        }
        else {
            String confirmTxt = BTrek.getRBString("HDDBUnhideCfmMsg")+"\n"+hideDayValue;
            String confirmTitle = BTrek.getRBString("UnhideConfirmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;

            int selectedValue = JOptionPane.showConfirmDialog(hideDayFrame,
                                confirmTxt,
                                confirmTitle,
                                optionType,
                                msgType);
            if(selectedValue == 0){
                //System.out.println("\n*** Deleting entry:"+hideDay);
                try{
                    java.sql.Date delDate =  new java.sql.Date(selectedDate.getTime());

                    //set the preStatement value
                    psDelete.setDate(1,delDate);
                    BTrek.getDB().preQueryToUpdateDB(psDelete);
                } catch (SQLException sqle){
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                }
                displayHideDay();
            }
        }
        hideDayDBTable.clearSelection();
    }

    private void hideAction(){

        String dateStr = hideDayTxt.getText();
        dateStr = dateStr.trim();

        try {
            // if the entry is empty set the date, display this month calendar
            if(dateStr.equals("")){
                setDate(todaysDate);
                hideDayTxt.setText("");
                hideDayDescTxt.setText("");
                JOptionPane.showMessageDialog(null, BTrek.getRBString("HDDBErrSelMsg"), BTrek.getRBString("Message"), 1);
            }
            else{
                componentDate = returnDateFormatter.parse(dateStr);

                java.sql.Date newDate = new java.sql.Date(componentDate.getTime());
                //set the preStatement value
                psInsert.setDate(1,newDate);
                psInsert.setString(2,hideDayDescTxt.getText().trim());

                //send SQL query to insert
                //System.out.println("%%%%%%% Query to update!");
                BTrek.getDB().preQueryToUpdateDB(psInsert);

                setDate(componentDate);

                //clear all the entry in the edit form
                hideDayTxt.setText("");
                hideDayDescTxt.setText("");

                //refetch the values to update the hideDay code display
                displayHideDay();
                hideDayDBTable.clearSelection();

            }
        } catch (ParseException pex){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("HDDBErrSelMsg"), BTrek.getRBString("Message"), 1);
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("errHideday")+ "\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }


    // //// //// //// /////
    // Listeners
    // //// //// //// /////

    public void actionPerformed(ActionEvent evt) {
        BTrek.getHideOffDay().setAlwaysOnTop(false);
        Object source = evt.getSource();

        if (source == todayButton) {
            selectedDate = todaysCalendar.getTime();
            selectedCalendar.setTime(selectedDate);
            selectedYear = selectedCalendar.get(Calendar.YEAR);
            selectedMonth = selectedCalendar.get(Calendar.MONTH);
            selectedDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);
            hideDayTxt.setText(returnDateFormatter.format(selectedDate));
            displayedCalendar.setTime(selectedDate);

            //set the description if it is a hideDay
            findHideDay(selectedDate);

            updateCalendarDisplay();
        }
        else if (source == clearButton) {
            clearSelection();
        }
        else if (source == hideButton){
            hideAction();
        }
        else if (source == unhideButton){
            unhideAction();
        }
        else if (source == hideDayTxt){
            dateInputAction();
        }
        else{

        }
    }

    
    public void tableChanged(TableModelEvent e) {

        // calculate the total order quantity on orderTable_size
        if(e.getSource() == offDayTable.getModel()){
 //           checkBoxAction(e.getFirstRow(), e.getColumn());
        }
    }

    public void mousePressed(MouseEvent evt) {
        Object source = evt.getSource();
        if (dayMap.containsKey(source)) {
            selectedDate = (java.util.Date)dayMap.get(source);
            selectedCalendar.setTime(selectedDate);
            selectedYear = selectedCalendar.get(Calendar.YEAR);
            selectedMonth = selectedCalendar.get(Calendar.MONTH);
            selectedDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);
            hideDayTxt.setText(returnDateFormatter.format(selectedDate));

            //set the description if it is a hideDay
            findHideDay(selectedDate);

            updateCalendarDisplay();
        } else if (source == prevMonthButton) {
            displayedCalendar.roll(Calendar.MONTH, -1);
            if (displayedCalendar.get(Calendar.MONTH)==Calendar.DECEMBER) {displayedCalendar.roll(Calendar.YEAR, -1);}
            updateCalendarDisplay();
            prevMonthTimer.start();
        } else if (source == nextMonthButton) {
            displayedCalendar.roll(Calendar.MONTH, 1);
            if (displayedCalendar.get(Calendar.MONTH)==Calendar.JANUARY) {displayedCalendar.roll(Calendar.YEAR, 1);}
            updateCalendarDisplay();
            nextMonthTimer.start();
        } else if (source == prevYearButton){
            displayedCalendar.roll(Calendar.YEAR, -1);
            updateCalendarDisplay();
            prevYearTimer.start();
        } else if (source == nextYearButton){
            displayedCalendar.roll(Calendar.YEAR, 1);
            updateCalendarDisplay();
            nextYearTimer.start();
        } else {
            //			Empty
        }
    }

    public void mouseReleased(MouseEvent evt) {
        Object source = evt.getSource();
        if (source == prevMonthButton) {
            prevMonthTimer.stop();
        } else if (source == nextMonthButton) {
            nextMonthTimer.stop();
        } else if (source == prevYearButton) {
            prevYearTimer.stop();
        } else if (source == nextYearButton) {
            nextYearTimer.stop();
        } else {
            //			Empty
        }
    }

    public void mouseEntered(MouseEvent evt) {
        Object source = evt.getSource();
        //			Empty
    }

    public void mouseExited(MouseEvent evt) {
        Object source = evt.getSource();
        if (source == prevMonthButton) {
            prevMonthTimer.stop();
        } else if (source == nextMonthButton) {
            nextMonthTimer.stop();
        } else if (source == prevYearButton) {
            prevYearTimer.stop();
        } else if (source == nextYearButton) {
            nextYearTimer.stop();
        } else {
            // Empty
        }
    }

    public void mouseClicked(MouseEvent evt) {
        // Empty
    }



    ActionListener monthYearScrollListener = new ActionListener() {
                public void actionPerformed(ActionEvent evt) {
                    Object source = evt.getSource();
                    if (source == prevMonthTimer) {
                        displayedCalendar.roll(Calendar.MONTH, -1);
                        if (displayedCalendar.get(Calendar.MONTH)==Calendar.DECEMBER) {displayedCalendar.roll(Calendar.YEAR, -1);}
                        updateCalendarDisplay();
                    } else if (source == nextMonthTimer) {
                        displayedCalendar.roll(Calendar.MONTH, 1);
                        if (displayedCalendar.get(Calendar.MONTH)==Calendar.JANUARY) {displayedCalendar.roll(Calendar.YEAR, 1);}
                        updateCalendarDisplay();
                    } else if (source == prevYearTimer){
                        displayedCalendar.roll(Calendar.YEAR, -1);
                        updateCalendarDisplay();
                    } else if (source == nextYearTimer){
                        displayedCalendar.roll(Calendar.YEAR, 1);
                        updateCalendarDisplay();
                    } else{
                        //				Empty
                    }
                }
            };

    /************************************************
     * Create exit button
     ************************************************/
    private JButton createExitButton () {
        JButton ExitButton = new JButton(BTrek.getRBString("CloseButton"));
        ExitButton.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e) {
                                             hideDayFrame.setVisible(false);
                                             hideDayFrame.dispose();
                                         }
                                     });
        return ExitButton;
    }


    private void findHideDay(java.util.Date reqDate){

        reqCalendar.setTime(reqDate);
        reqYear = reqCalendar.get(Calendar.YEAR);
        reqMonth = reqCalendar.get(Calendar.MONTH);
        reqDay = reqCalendar.get(Calendar.DAY_OF_MONTH);


        if(hideDayDBTable.getRowCount() == 0){
            hideDayDescTxt.setText("");
            hideButton.setEnabled(true);
            unhideButton.setEnabled(false);
            return ;
        }

        for(int i=0; i < hideDayDBTable.getRowCount(); i++){
            searchCalendar.setTime((java.util.Date)hideDayDBTable.getValueAt(i,0));
            searchYear = searchCalendar.get(Calendar.YEAR);
            searchMonth = searchCalendar.get(Calendar.MONTH);
            searchDay = searchCalendar.get(Calendar.DAY_OF_MONTH);

            if(reqYear==searchYear && reqMonth==searchMonth && reqDay==searchDay){
                //System.out.println("hideDay: "+reqDate);
                hideDayDBTable.setRowSelectionInterval(i,i);
                hideDayDescTxt.setText(hideDayDBTable.getValueAt(i,1).toString());
                hideButton.setEnabled(false);
                unhideButton.setEnabled(true);
                return;
            }
        }

        hideDayDescTxt.setText("");
        hideButton.setEnabled(true);
        unhideButton.setEnabled(false);
    }

    /*************************************************
     * Overload the generic "show()" function for
     * JFrame.  Need to refresh all the database
     * tables as they may have been changed in previous
     * GUI, and clear the form
     *************************************************/

    public void showFrame(){
        Image icon = null;
        try {
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(HideOffDay.class.getName()).log(Level.SEVERE, null, ex);
        }
            
            setIconImage(icon);
        //call the generic show()
        displayHideDay();
//        displayOffDay();

        hideButton.setEnabled(true);
        unhideButton.setEnabled(false);

        hideDayFrame.show();
        if(hideDayFrame.getState() == Frame.ICONIFIED){
            hideDayFrame.setState(Frame.NORMAL);
        }
        hideDayFrame.toFront();
    //   BTrek.getMainFrame().toBack();
    }

    public boolean isHideDay(java.util.Date reqDate){

        reqCalendar.setTime(reqDate);
        reqYear = reqCalendar.get(Calendar.YEAR);
        reqMonth = reqCalendar.get(Calendar.MONTH);
        reqDay = reqCalendar.get(Calendar.DAY_OF_MONTH);


        if(hideDayVec == null || hideDayVec.size() == 0)
            return false;

        for(int i=0; i < hideDayVec.size(); i++){
            searchCalendar.setTime((java.util.Date)((Vector)hideDayVec.elementAt(i)).elementAt(0));
            searchYear = searchCalendar.get(Calendar.YEAR);
            searchMonth = searchCalendar.get(Calendar.MONTH);
            searchDay = searchCalendar.get(Calendar.DAY_OF_MONTH);

            if(reqYear==searchYear && reqMonth==searchMonth && reqDay==searchDay){
                //System.out.println("hideDay: "+reqDate);
                return true;
            }
        }

        return false;
    }

}
