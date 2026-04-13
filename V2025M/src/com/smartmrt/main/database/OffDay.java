// $Id: OffDay.java,v 1.5 2006/01/19 00:56:05 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 5 May 2003
 *
 * SMC prototype
 *********************************************************/
 
package com.smartmrt.main.database;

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

public class OffDay extends JFrame
            implements ActionListener, MouseListener, TableModelListener
{ 
    //internal field
    //******** GUI variable
    JFrame holidayFrame;
    SimpleInternalFrame holidayPaneSIF;
    JPanel editPane;
    static int H_GAP = 8;
    static int V_GAP = 8;
    // Database variable
    static String selHoliday = "SELECT CAST(Holiday AS DATETIME), Description from OFFDAY order by Holiday";    
    static String insertHoliday = "INSERT INTO OFFDAY (Holiday, Description) VALUES (?,?)";
    static String delHoliday = "DELETE FROM OFFDAY WHERE Holiday=?";
    static String selOffDay = "SELECT DayOfWeek, Shift, OffDayFlag FROM PayCat ORDER BY OrderIndex, Shift";
    static String updOffDay = "UPDATE PayCat SET OffDayFlag=? WHERE DayOfWeek=? AND Shift=?";

    static PreparedStatement psSelect;
    static PreparedStatement psInsert;
    static PreparedStatement psDelete;
    static PreparedStatement psSelectOffDay;
    static PreparedStatement psUpdateOffDay;

    static Vector holidayVec;
    GregorianCalendar searchCalendar;
    GregorianCalendar reqCalendar;

    static int searchYear, searchMonth, searchDay;
    static int reqYear, reqMonth, reqDay;

    //table and its components to display respective database

    JScrollPane holidayDBSclPane;
    JTable holidayDBTable;
    JTable offDayTable;

    JTextField holidayTxt;
    JTextField holidayDescTxt;

    JButton addButton;
    JButton delButton;
    JButton offDayRefreshButton, offDaySaveButton;

    static int holidayDBTWidth = 250;
    static int holidayDBTHeight = 300;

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
    Vector holidayColName;
    //constructorholidayTxt
    public OffDay(){
        super(BTrek.getRBString("OFDBFrameTitle"));
        holidayFrame = this;
        searchCalendar = new GregorianCalendar();
        reqCalendar = new GregorianCalendar();
        holidayColName = new Vector();
        holidayColName.add(BTrek.getRBString("TCOFDBHoliday"));
        holidayColName.add(BTrek.getRBString("TCOFDBDesc"));
        //fetch holiday code database and display them in the table
        try {
            psSelect = BTrek.getMasterDB().getPreStat(selHoliday);
            psInsert = BTrek.getMasterDB().getPreStat(insertHoliday);
            psDelete = BTrek.getMasterDB().getPreStat(delHoliday);
            psSelectOffDay = BTrek.getMasterDB().getPreStat(selOffDay);
            psUpdateOffDay = BTrek.getMasterDB().getPreStat(updOffDay);
        } catch (Exception exception){
            JOptionPane.showMessageDialog(null,"OffDay: initialzed:\n"+exception, BTrek.getRBString("Message"), 1);
        }

        createContent();
        pack();

        setResizable(false);

        int frameWidth = holidayFrame.getWidth();
        int frameHeight = holidayFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        setBounds(startX, startY,
                  frameWidth,
                  frameHeight);
    }
    /**********************************************************************
     * holiday function call of this class that creates the GUI interface for
     * holiday code database access
     **********************************************************************/
    private void createContent (){
        /***************************************
         * Creating the components
         ***************************************/
        Container contentPane = holidayFrame.getContentPane();
        JPanel framePane = new JPanel(new BorderLayout(H_GAP, V_GAP));
        framePane.setBorder(BorderFactory.createEmptyBorder(V_GAP,H_GAP,V_GAP,H_GAP));
        //create Panel for holiday database table and the edit form
        framePane.add(createHolidayPanel(), BorderLayout.WEST);
        framePane.add(createHolidayEditPanel(), BorderLayout.CENTER);
        framePane.add(createOffDayPanel(), BorderLayout.EAST);
        
        contentPane.add(framePane, BorderLayout.CENTER);
    }
    /***************************************************
     * Creating HolidayCodePanel
     ***************************************************/
    private SimpleInternalFrame createHolidayPanel(){
        holidayPaneSIF = new SimpleInternalFrame(BTrek.getRBString("OFDBHoliday"));
        //create and show database table
        holidayDBTable = new JTable();
        holidayDBSclPane = new JScrollPane(holidayDBTable);
        holidayDBSclPane.setPreferredSize(new Dimension(holidayDBTWidth,holidayDBTHeight));
        holidayDBSclPane.setMinimumSize(new Dimension(holidayDBTWidth,holidayDBTHeight));
        holidayDBSclPane.setBorder(new EmptyBorder(0,0,0,0));
        holidayDBSclPane.getViewport().setBackground(Color.WHITE);
        holidayPaneSIF.setContent(holidayDBSclPane);
        //--------, display the table, set the table config and settings
        displayHoliday();
        SMCUtility.displaySetting(holidayDBTable);

        return holidayPaneSIF;
    }

    private JPanel createHolidayEditPanel(){
        editPane = new JPanel(new BorderLayout());
        editPane.add(createCalendarPanel(), BorderLayout.NORTH);
        editPane.add(createEditFormPanel(), BorderLayout.CENTER);
        // ----- add action listener ----------
        holidayDBTableAction();
        return editPane;
    }
    /*********************************************************
     * Creating editFormPanel
     *********************************************************/
    private JPanel createEditFormPanel(){
        // -- create edit form -----------------------------
        JPanel editForm = new JPanel(new BorderLayout());
        editForm.setBorder(new EmptyBorder(0,0,0,0));
        SimpleInternalFrame editFormSIF = new SimpleInternalFrame(BTrek.getRBString("OFDBEditForm"));
        holidayTxt = new JTextField();
        
        holidayTxt.addActionListener(this);
        holidayDescTxt = new JTextField();
        addButton = new JButton(BTrek.getRBString("AddButton"));
        addButton.addActionListener(this);
        delButton = new JButton(BTrek.getRBString("DelButton"));
        delButton.addActionListener(this);

        SMCUtility.CheckTextFieldForComma(holidayDescTxt);
        // ----------------- create the layout -----------------------------
        FormLayout layout = new FormLayout("3dlu, F:P:G, 3dlu",
                                           "3dlu, P, P, 2dlu, P, P, 5dlu, P, 3dlu");
        PanelBuilder formBuilder = new PanelBuilder(layout);
        CellConstraints cc = new CellConstraints();
        formBuilder.addLabel(BTrek.getRBString("OFDBHoliday"), cc.xy(2, 2));
        formBuilder.add(holidayTxt, cc.xy(2, 3));
        formBuilder.addLabel(BTrek.getRBString("OFDBDesc"), cc.xy(2, 5));
        formBuilder.add(holidayDescTxt, cc.xy(2, 6));
        formBuilder.add(ButtonBarFactory.buildLeftAlignedBar(addButton, delButton), cc.xy(2, 8));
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
    /**************************************************************
     * create OffDay Panel
     **************************************************************/
    private JPanel createOffDayPanel(){
        JPanel offDayForm = new JPanel(new BorderLayout());
        offDayForm.setBorder(new EmptyBorder(0,0,0,0));
        SimpleInternalFrame offDayFormSIF = new SimpleInternalFrame(BTrek.getRBString("OFDBOffDay"));
        // ------ creating table ---------------
        offDayTable = new JTable();
        JScrollPane offDaySclPane = new JScrollPane(offDayTable);
        offDaySclPane.setPreferredSize(new Dimension(holidayDBTWidth+60,holidayDBTHeight-50));
        offDaySclPane.setMinimumSize(new Dimension(holidayDBTWidth+60,holidayDBTHeight-50));
        offDaySclPane.setBorder(new EmptyBorder(0,0,0,0));
        offDaySclPane.getViewport().setBackground(Color.WHITE);
        // ----- creating button ---------------
        offDayRefreshButton = new JButton(BTrek.getRBString("RefreshButton"));
        offDayRefreshButton.addActionListener(this);
        offDaySaveButton = new JButton(BTrek.getRBString("SaveButton"));
        offDaySaveButton.addActionListener(this);

        ButtonBarBuilder buttonBuilder = new ButtonBarBuilder();
        buttonBuilder.addGridded(offDayRefreshButton);
        buttonBuilder.addGlue();
        buttonBuilder.addGridded(offDaySaveButton);

        JPanel buttonPanel = buttonBuilder.getPanel();
        buttonPanel.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,Color.LIGHT_GRAY),
                              new EmptyBorder(8,10,8,10)));
        // -------- put component together -------
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.add(offDaySclPane, BorderLayout.CENTER);
        contentPane.add(buttonPanel, BorderLayout.SOUTH);

        offDayFormSIF.setContent(contentPane);
        offDayForm.add(offDayFormSIF, BorderLayout.CENTER);

        displayOffDay();

        return offDayForm;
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
     * execute SQL query to fetch all data from holiday
     * database and display it in the table
     ************************************************/
    private void displayHoliday(){
        try{
            holidayVec = BTrek.getMasterDB().preQueryToVector(psSelect);
            MyTableModel newTableModel = new MyTableModel(holidayVec, holidayColName);
            holidayDBTable.setModel(newTableModel);
        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        holidayDBTable.setDefaultRenderer(java.util.Date.class, new SMRTDateRenderer(SwingConstants.CENTER));
        holidayDBTable.getTableHeader().setReorderingAllowed(false);
        //adjust the column width
        TableColumn column = null;
        int [] widthSize = {100,200};
        for(int i=0; i < widthSize.length; i++){
            column = holidayDBTable.getColumnModel().getColumn(i);            
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }
    }

    private void displayOffDay(){
        try{
            Vector offDayVec = BTrek.getMasterDB().preQueryToVector(psSelectOffDay);
            //check for number of shift
            int numShift = 0;
            for(int i=0; i < (offDayVec.size()-1); i++){
                numShift++;
                String DayOfWeekOne = ((Vector)offDayVec.elementAt(i)).elementAt(0).toString();
                String DayOfWeekTwo = ((Vector)offDayVec.elementAt(i+1)).elementAt(0).toString();
                if(!DayOfWeekOne.equals(DayOfWeekTwo)){
                    //System.out.println("Next DayOfWeek found");
                    //found next DayOfWeek, end of shift count
                    break;
                }
            }
            Vector colName = new Vector();
            colName.add(" ");
            colName.add(BTrek.getRBString("TCOFDBDay"));
            for(int i=0; i < numShift; i++){
                colName.add(BTrek.getRBString("TCWSShift")+" "+String.valueOf(i+1));
            }
            Vector dataVec = new Vector();
            boolean offDayFlag = false;
            int shiftIndex = 0;
            Vector newRow = null;
            Vector rowData = null;
            
            for(int i=0; i < offDayVec.size(); i++){
                rowData = (Vector)offDayVec.elementAt(i);
                if(shiftIndex == 0){
                    newRow = new Vector();
                    offDayFlag = false;
                    newRow.add(rowData.firstElement()); // DayOfWeek
                }
                //check for the offDay Flag on each shift (which shift is off!)
                if(rowData.lastElement().toString().trim().equals("Y")){
                    offDayFlag = true;
                    newRow.add(new Boolean(true));
                    shiftIndex++;
                }
                else{
                    newRow.add(new Boolean(false));
                    shiftIndex++;
                }
                if(shiftIndex == numShift){
                    newRow.add(0, new Boolean(offDayFlag)); // If DayOfWeek has a shift that is off
                    dataVec.add(newRow);
                    shiftIndex = 0;
                }
            }
            offDayTable.setModel(new MyTableModel(dataVec, colName));

        } catch (SQLException sqle) {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
        MyTableModel curTM = (MyTableModel)offDayTable.getModel();
        curTM.setEditableColumnInterval(0,0,true);
        curTM.setStartEditColumn(2);
        curTM.addTableModelListener(this);

        offDayTable.getTableHeader().setReorderingAllowed(false);
        offDayTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        offDayTable.setCellSelectionEnabled(true);
        offDayTable.setColumnSelectionAllowed(true);
        offDayTable.setRowSelectionAllowed(true);
        offDayTable.setRowHeight(20);

        //adjust the column width
        TableColumn column = null;

        for(int i=0; i < offDayTable.getColumnCount(); i++){
            column = offDayTable.getColumnModel().getColumn(i);
            if(i==0)
                column.setPreferredWidth(25); //offDay checkbox
            else if(i==1){
                column.setPreferredWidth(80); //DayOfWeek col
                DefaultTableCellRenderer colRenderer = new DefaultTableCellRenderer();
                colRenderer.setHorizontalAlignment(SwingConstants.CENTER);
                column.setCellRenderer((TableCellRenderer)colRenderer);
            }
            else
                column.setPreferredWidth(50); //Shift cols
        }
    }
    /********************************************
     ** Private Methods - for the calendar
     ********************************************/
    private JPanel createCalendarPanel() {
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
                if(isHoliday(displayedCalendar.getTime())){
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
            // display Sunday & Holiday in red font
            if(displayedCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY){
                dayLabel[i].setForeground(Color.red);
            }
            else if(isHoliday(displayedCalendar.getTime())){
                dayLabel[i].setForeground(Color.red);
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
            if(isHoliday(displayedCalendar.getTime())){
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
        holidayTxt.setText("");
        holidayDescTxt.setText("");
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
        holidayTxt.setText(returnDateFormatter.format(selectedDate));
        //set the description if it is a holiday
        findHoliday(selectedDate);
        updateCalendarDisplay();
    }
    //---------------- below are the action functions ---------------------
    /***********
     * put listener to the holidaycode database selection
     ***********/
    private void holidayDBTableAction(){
        //********** set action on holidayDB Table selection **************
        //set table single selectionMode
        holidayDBTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionModel holidayRowSM = holidayDBTable.getSelectionModel();
        holidayRowSM.addListSelectionListener(new ListSelectionListener() {
                                                  public void valueChanged(ListSelectionEvent le) {
                                                      int selectedRow;
                                                      ListSelectionModel lsm = (ListSelectionModel)le.getSource();
                                                      if (le.getValueIsAdjusting()) {
                                                          return;
                                                      }
                                                      if (lsm.isSelectionEmpty()) {
                                                          holidayTxt.setText("");
                                                          holidayDescTxt.setText("");
                                                      }
                                                      else {
                                                          //Display the selected row in the edit form
                                                          selectedRow = holidayDBTable.getSelectedRow();
                                                          int holidayCol = 0;
                                                          int holidayDescCol = 1;
                                                          java.util.Date selDateValue =  (java.util.Date)holidayDBTable.getValueAt(selectedRow,holidayCol);
                                                          setDate(selDateValue);
                                                      }
                                                  }
                                              });
    }

    private void dateInputAction(){
        String holidayValue = holidayTxt.getText();
        holidayValue = holidayValue.trim();
        try{
            if(!holidayValue.equals("")){
  
                java.util.Date inputDate = returnDateFormatter.parse(holidayValue);
                 setDate(inputDate);
            }
        } catch (ParseException pex){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("ErrInvalidDate"), BTrek.getRBString("Message"), 1);
        }
    }

    private void deleteAction(){
        //Display the selected row in the edit form
        int selectedRow = holidayDBTable.getSelectedRow();
        int holidayCol = 0;
        String holidayValue = holidayTxt.getText();
        holidayValue = holidayValue.trim();

        if (holidayValue.equals("")){
            JOptionPane.showMessageDialog(holidayFrame,
                                          BTrek.getRBString("OFDBErrSelDelMsg"), BTrek.getRBString("Message"), 1);
        }
        else {
            String confirmTxt = BTrek.getRBString("OFDBDelCfmMsg")+"\n"+holidayValue;
            String confirmTitle = BTrek.getRBString("DelConfirmTitle");
            int optionType = JOptionPane.YES_NO_OPTION;
            int msgType = JOptionPane.WARNING_MESSAGE;

            int selectedValue = JOptionPane.showConfirmDialog(holidayFrame,
                                confirmTxt,
                                confirmTitle,
                                optionType,
                                msgType);
            if(selectedValue == 0){
                try{
                    java.sql.Date delDate =  new java.sql.Date(selectedDate.getTime());
                    //set the preStatement value
                    psDelete.setDate(1,delDate);
                    BTrek.getMasterDB().preQueryToUpdateDB(psDelete);
                } catch (SQLException sqle){
                    try{
                        String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                        JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
                    }
                }
                displayHoliday();
            }
        }
        holidayDBTable.clearSelection();
    }

    private void addAction(){
        String dateStr = holidayTxt.getText();
        dateStr = dateStr.trim();
        try {
            // if the entry is empty set the date, display this month calendar
            if(dateStr.equals("")){
                setDate(todaysDate);
                holidayTxt.setText("");
                holidayDescTxt.setText("");
                JOptionPane.showMessageDialog(null, BTrek.getRBString("OFDBErrSelMsg"), BTrek.getRBString("Message"), 1);
            }
            else{
                componentDate = returnDateFormatter.parse(dateStr);
                java.sql.Date newDate = new java.sql.Date(componentDate.getTime());
                //set the preStatement value
                psInsert.setDate(1,newDate);
                psInsert.setString(2,holidayDescTxt.getText().trim());
                //send SQL query to insert
                BTrek.getMasterDB().preQueryToUpdateDB(psInsert);
                setDate(componentDate);
                //clear all the entry in the edit form
                holidayTxt.setText("");
                holidayDescTxt.setText("");
                //refetch the values to update the holiday code display
                displayHoliday();
                holidayDBTable.clearSelection();
            }
        } catch (ParseException pex){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("OFDBErrSelMsg"), BTrek.getRBString("Message"), 1);
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, "OffDay: AddAction: Error\n"+ex, BTrek.getRBString("Message"), 1);
        }
    }

    private void offDaySaveAction(){
        try{
            for(int i=0; i < offDayTable.getRowCount(); i++){
                psUpdateOffDay.setString(2, offDayTable.getValueAt(i,1).toString()); //get DayOfWeek Value
                for(int j=2; j < offDayTable.getColumnCount(); j++){
                    psUpdateOffDay.setInt(3, j-1);
                    if(((Boolean)offDayTable.getValueAt(i,j)).booleanValue())
                        psUpdateOffDay.setString(1, "Y");
                    else
                        psUpdateOffDay.setString(1, "N");

                    BTrek.getMasterDB().preQueryToUpdateDB(psUpdateOffDay);
                }
            }
            offDayTable.clearSelection();
        } catch (SQLException sqle){
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }
    }

    private void checkBoxAction(int row, int column){
        int selRow = offDayTable.getSelectedRow();
        int selCol = offDayTable.getSelectedColumn();
        if(row != selRow || column != selCol) //must be frome the selected cell, else quit
            return;
        if(selCol == 1) //not checkBox column!
            return;
        boolean isChecked = false;
        //if the selected column is checked
        if(((Boolean)offDayTable.getValueAt(selRow,selCol)).booleanValue()){
            if(selCol > 1){ //selected is the shift checkBox column
                // check the dayOfWeek checkBox
                offDayTable.setValueAt(new Boolean(true), selRow, 0);
            }
            else if(selCol == 0){ //selected is the dayOfWeek checkBox col
                // check all the shift fall under the
                for(int i=2; i < offDayTable.getColumnCount(); i++){
                    offDayTable.setValueAt(new Boolean(true), selRow, i);
                }
            }
        }
        else{ //if selected column is unchecked
            if(selCol > 1){ //selected is the shift checkBox column
                //check if all column are unchecked, then uncheck dayOfWeek
                for(int i=2; i < offDayTable.getColumnCount(); i++){
                    if(((Boolean)offDayTable.getValueAt(selRow, i)).booleanValue()){
                        isChecked = true;
                    }
                }
                if(!isChecked){
                    offDayTable.setValueAt(new Boolean(false), selRow, 0);
                }
            }
            else if(selCol == 0){ //selected is dayOfWeek checkBox col
                //unchecked the rest of the shift checkBox
                for(int i=2; i < offDayTable.getColumnCount(); i++){
                    offDayTable.setValueAt(new Boolean(false), selRow, i);
                }
            }
        }
    }
    // Listeners
    public void actionPerformed(ActionEvent evt) {
        BTrek.getOffDay().setAlwaysOnTop(false);
        Object source = evt.getSource();
        if (source == todayButton) {
            selectedDate = todaysCalendar.getTime();
            selectedCalendar.setTime(selectedDate);
            selectedYear = selectedCalendar.get(Calendar.YEAR);
            selectedMonth = selectedCalendar.get(Calendar.MONTH);
            selectedDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);
            holidayTxt.setText(returnDateFormatter.format(selectedDate));            
            displayedCalendar.setTime(selectedDate);
            //set the description if it is a holiday
            findHoliday(selectedDate);
            updateCalendarDisplay();
        }
        else if (source == clearButton) {
            clearSelection();
        }
        else if (source == addButton){
            addAction();
        }
        else if (source == delButton){
            deleteAction();
        }
        else if (source == holidayTxt){
            dateInputAction();
        }
        else if (source == offDayRefreshButton){
            displayOffDay();
        }
        else if (source == offDaySaveButton){
            offDaySaveAction();
        }
    }

    public void tableChanged(TableModelEvent e) {
        // calculate the total order quantity on orderTable_size
        if(e.getSource() == offDayTable.getModel()){
            checkBoxAction(e.getFirstRow(), e.getColumn());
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
            holidayTxt.setText(returnDateFormatter.format(selectedDate));
            //set the description if it is a holiday
            findHoliday(selectedDate);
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
                                             holidayFrame.setVisible(false);
                                             holidayFrame.dispose();
                                         }
                                     });
        return ExitButton;
    }

    private void findHoliday(java.util.Date reqDate){
        reqCalendar.setTime(reqDate);
        reqYear = reqCalendar.get(Calendar.YEAR);
        reqMonth = reqCalendar.get(Calendar.MONTH);
        reqDay = reqCalendar.get(Calendar.DAY_OF_MONTH);

        if(holidayDBTable.getRowCount() == 0){
            holidayDescTxt.setText("");
            addButton.setEnabled(true);
            delButton.setEnabled(false);
            return ;
        }
        for(int i=0; i < holidayDBTable.getRowCount(); i++){
            searchCalendar.setTime((java.util.Date)holidayDBTable.getValueAt(i,0));
            searchYear = searchCalendar.get(Calendar.YEAR);
            searchMonth = searchCalendar.get(Calendar.MONTH);
            searchDay = searchCalendar.get(Calendar.DAY_OF_MONTH);
            if(reqYear==searchYear && reqMonth==searchMonth && reqDay==searchDay){
                //System.out.println("Holiday: "+reqDate);
                holidayDBTable.setRowSelectionInterval(i,i);
                holidayDescTxt.setText(holidayDBTable.getValueAt(i,1).toString());
                addButton.setEnabled(false);
                delButton.setEnabled(true);
                return;
            }
        }
        holidayDescTxt.setText("");
        addButton.setEnabled(true);
        delButton.setEnabled(false);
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
            Logger.getLogger(OffDay.class.getName()).log(Level.SEVERE, null, ex);
        }
       setIconImage(icon);
        //call the generic show()
        displayHoliday();
        displayOffDay();

        addButton.setEnabled(true);
        delButton.setEnabled(false);

        holidayFrame.show();
        if(holidayFrame.getState() == Frame.ICONIFIED){
            holidayFrame.setState(Frame.NORMAL);
        }
        holidayFrame.toFront();
    }

    public boolean isHoliday(java.util.Date reqDate){
        reqCalendar.setTime(reqDate);
        reqYear = reqCalendar.get(Calendar.YEAR);
        reqMonth = reqCalendar.get(Calendar.MONTH);
        reqDay = reqCalendar.get(Calendar.DAY_OF_MONTH);

        if(holidayVec == null || holidayVec.size() == 0)
            return false;

        for(int i=0; i < holidayVec.size(); i++){
            searchCalendar.setTime((java.util.Date)((Vector)holidayVec.elementAt(i)).elementAt(0));
            searchYear = searchCalendar.get(Calendar.YEAR);
            searchMonth = searchCalendar.get(Calendar.MONTH);
            searchDay = searchCalendar.get(Calendar.DAY_OF_MONTH);

            if(reqYear==searchYear && reqMonth==searchMonth && reqDay==searchDay){
                //System.out.println("Holiday: "+reqDate);
                return true;
            }
        }
        return false;
    }
}
