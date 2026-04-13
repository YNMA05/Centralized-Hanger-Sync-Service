// $Id: ProdMultiDateChooser.java,v 1.4 2006/01/19 00:56:06 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 22 Jan 2004
 *
 * SMC prototype
 *********************************************************/
  
package com.smartmrt.production;
 
import com.smartmrt.BTrek;
import com.smartmrt.*;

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
import java.io.File;

/**
 * API ------------------------------------------------
 *    MultiDateChooser(JTextField compTxt, JComboBox shiftNumComboBox) // pass the field along
 *
 *    Date getDate()
 *    SimpleDateFormat getDateFormat()
 *    String getDateFormatPattern()
 *    int getMonthYearScrollRate()
 *    Font getPopupFont()
 *    Font getTextFont()
 *    Vector getSelDateVec()
 *    Vector getSelShiftVec()
 *
 *    boolean isEditable()
 *
 *    void setDate(Date myDate)
 *    void setDateFormat(SimpleDateFormat mySimpleFormat)
 *    void setDateFormatPattern(String pattern)
 *    void setMonthYearScrollRate(int myMonthYearScrollRate)
 *    void setPopupFont(Font myFont)
 *    void setTextFont(Font myFont)
 *    void setEditable(boolean myEditable)
 *    void setSelShift(String shift)
 *
 *    void clearSelection()  // created by Singapore Machinery
 *    void clearAllSelection()
 *    void selectWholeMonth()
 *    void refreshDataNUpdCalView()
 * -----------------------------------------------------
 **/


public class ProdMultiDateChooser extends JPanel
            implements ActionListener, MouseListener
{

    //internal field

    //******** GUI variable
    SimpleInternalFrame DCPaneSIF;

    GregorianCalendar searchCalendar;
    GregorianCalendar reqCalendar;

    static int searchYear, searchMonth, searchDay;
    static int reqYear, reqMonth, reqDay;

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
    private java.util.Date lastSelectedDate;

    /*
     * The format in which the lastSelected date will appear in the text field.
     *
     * @see #getDateFormat
     * @see #setDateFormat
     * @see #getDateFormatPattern
     * @see #setDateFormatPattern
     */
    private SimpleDateFormat returnDateFormatter = new SimpleDateFormat("yyyy-mm-dd");

    /*
     * Other non-accesored variables
     */

	private JLabel todayL;
    private JTextField componentTextField;
    private JPanel calendarPanel;
    private JButton prevMonthButton, nextMonthButton;
    private JButton prevYearButton, nextYearButton;
    private javax.swing.Timer nextMonthTimer, prevMonthTimer;
    private javax.swing.Timer nextYearTimer, prevYearTimer;
    private JLabel monthButton;
    private SimpleDateFormat monthyearFormatter = new SimpleDateFormat("MMMM yyyy");
    private SimpleDateFormat txtdate = new SimpleDateFormat("yyyyMMdd");
    private JPanel dayHeaderPanel, dayPanel;
    private JLabel[] dayLabel = new JLabel[42];
    private java.util.Date todaysDate, displayedDate, componentDate;
    private GregorianCalendar displayedCalendar, todaysCalendar, lastSelectedCalendar;
    private int todaysYear, todaysMonth, todaysDay, lastSelectedYear, lastSelectedMonth, lastSelectedDay;
    private HashMap dayMap = new HashMap();

    private Font originFont;
    private Font boldFont;

    private Vector selDateVec = new Vector();
    private Vector selShiftVec = new Vector();


    // ----- tmp for payroll day check -------
    private GregorianCalendar calVar = new GregorianCalendar();
    private GregorianCalendar calVar1 = new GregorianCalendar();
    int curDate = 0;
    int curMonth = 0;
    int curYear = 0;
    Vector payrollVec = new Vector();

    JComboBox shiftCB;

    // ------------- database Query -----------------
    static String isPayrollDayQuery = "SELECT DISTINCT(CurWkDate) FROM PREV_EWL "+
                                      "WHERE ProdLine=? AND Shift like ? AND CurWkDate >=? AND CurWkDate < ? AND "+
                                      "PieceCnt > 0";
    static PreparedStatement psIsPayrollDayQuery;

    //constructor
    public ProdMultiDateChooser(JTextField compTxt, JComboBox shiftComboBox){

        initPreparedStatement();

        shiftCB = shiftComboBox;

        if(compTxt != null){
            componentTextField = compTxt;
        }
        else{
            componentTextField = new JTextField();
        }
        setEditable(false);

        searchCalendar = new GregorianCalendar();
        reqCalendar = new GregorianCalendar();

        createContent();


        //setFont
        /*
        String defaultFontFamily = monthButton.getFont().getFontName();
        Font calendarFont = new Font(defaultFontFamily, Font.PLAIN, 12);
        setCalendarFont(calendarFont);
        */

        //System.out.println(this.getSize());
    }

    private void initPreparedStatement(){
        //execute the prestatement
        try{
            psIsPayrollDayQuery = BTrek.getDB().getPreStat(isPayrollDayQuery);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }

    // /////////////////
    // Public Methods
    // /////////////////

    public java.util.Date getDate() {
        return lastSelectedDate;
    }

    public SimpleDateFormat getDateFormat() {
        return returnDateFormatter;
    }

    public String getDateFormatPattern() {
        String myPattern = returnDateFormatter.toPattern();
        return myPattern;
    }

    public int getMonthYearScrollRate() {
        return monthYearScrollRate;
    }

    public Font getPopupFont() {
        Font myFont = monthButton.getFont();
        return myFont;
    }

    public Font getTextFont() {
        Font myFont = componentTextField.getFont();
        return myFont;
    }

    public Vector getSelDateVec() {
        return selDateVec;
    }

    public Vector getSelShiftVec() {
        return selShiftVec;
    }

    public boolean isEditable() {
        return isEditable;
    }

    public void setDate(java.util.Date myDate) {
        lastSelectedDate = myDate;
        lastSelectedCalendar.setTime(lastSelectedDate);
        lastSelectedYear = lastSelectedCalendar.get(Calendar.YEAR);
        lastSelectedMonth = lastSelectedCalendar.get(Calendar.MONTH);
        lastSelectedDay = lastSelectedCalendar.get(Calendar.DAY_OF_MONTH);
        componentTextField.setText(returnDateFormatter.format(lastSelectedDate));
        displayedCalendar.setTime(lastSelectedDate);
        displayedCalendar.set(Calendar.HOUR_OF_DAY, 0);
        displayedCalendar.set(Calendar.MINUTE, 0);
        displayedCalendar.set(Calendar.SECOND, 0);
        displayedCalendar.set(Calendar.MILLISECOND, 0);

        updateCalendarDisplay();
    }

    public void setDateFormat(SimpleDateFormat mySimpleFormat) {
        returnDateFormatter = mySimpleFormat;
    }

    public void setDateFormatPattern(String pattern) {
        returnDateFormatter.applyPattern(pattern);
    }

    public void setMonthYearScrollRate(int myMonthYearScrollRate) {
        monthYearScrollRate = myMonthYearScrollRate;
    }

    public void setPopupFont(Font myFont) {
        monthButton.setFont(myFont);
        Component[] dayHeaderLabels = dayHeaderPanel.getComponents();
        for (int i=0; i < dayHeaderLabels.length; i++) {
            dayHeaderLabels[i].setFont(myFont);
        }
        Component[] dayLabels = dayPanel.getComponents();
        for (int i=0; i < dayLabels.length; i++) {
            dayLabels[i].setFont(myFont);
        }
    }

    public void setTextFont(Font myFont) {
        componentTextField.setFont(myFont);
    }

    public void setEditable(boolean myEditable) {
        componentTextField.setEditable(myEditable);
        isEditable = myEditable;
    }

    public void clearSelection(){
        lastSelectedYear = 0;
        lastSelectedMonth = 0;
        lastSelectedDay = 0;
        updateCalendarDisplay();
        componentTextField.setText(BTrek.getRBString("ClearButton"));
    }

    public void clearAllSelection() {
        lastSelectedYear = 0;
        lastSelectedMonth = 0;
        lastSelectedDay = 0;

        selShiftVec.removeAllElements();
        selDateVec.removeAllElements();

        updateCalendarDisplay();
        componentTextField.setText(BTrek.getRBString("ClearAllButton"));
    }

    public void today(){
        //reset today
        todaysCalendar = new GregorianCalendar();
        displayedCalendar.setTime(todaysCalendar.getTime());
        displayedCalendar.set(Calendar.HOUR_OF_DAY, 0);
        displayedCalendar.set(Calendar.MINUTE, 0);
        displayedCalendar.set(Calendar.SECOND, 0);
        displayedCalendar.set(Calendar.MILLISECOND, 0);

        todaysCalendar.set(Calendar.HOUR_OF_DAY, 0);
        todaysCalendar.set(Calendar.MINUTE, 0);
        todaysCalendar.set(Calendar.SECOND, 0);
        todaysCalendar.set(Calendar.MILLISECOND, 0);

        if(todayL.getForeground().equals(Color.blue)){

		    lastSelectedDate = todaysCalendar.getTime();
		    lastSelectedCalendar.setTime(lastSelectedDate);
		    lastSelectedYear = lastSelectedCalendar.get(Calendar.YEAR);
		    lastSelectedMonth = lastSelectedCalendar.get(Calendar.MONTH);
		    lastSelectedDay = lastSelectedCalendar.get(Calendar.DAY_OF_MONTH);

			//clear all selected date and select only today
        	selShiftVec.removeAllElements();
        	selDateVec.removeAllElements();
            sortAndAdd(lastSelectedDate, shiftCB.getSelectedItem().toString());

            componentTextField.setText(returnDateFormatter.format(lastSelectedDate));
        }

        updateCalendarDisplay();
    }

    public void selectWholeMonth(){

        // get display calendar date
        GregorianCalendar selectedCalendar = new GregorianCalendar();
        selectedCalendar.setTime(displayedCalendar.getTime());
        //set to the first day of that month
        selectedCalendar.set(Calendar.DAY_OF_MONTH, 1);

        int daysInMonth = selectedCalendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        //find the day with previous data, and add to the selected list
        for(int i = 0; i < daysInMonth; i++){
            if(isPayrollDay(selectedCalendar.getTime())){

                //add the selected date if it is not already selected
                if(!isSelected(selectedCalendar.getTime())){
                    sortAndAdd(selectedCalendar.getTime(), shiftCB.getSelectedItem().toString());
                }
            }
            selectedCalendar.roll(Calendar.DAY_OF_MONTH, 1); //roll to next day
        }

        updateCalendarDisplay();
        componentTextField.setText(BTrek.getRBString("SelectAllButton"));
    }

    //re-retrive the data from database and refresh the calendar
    public void refreshDataNUpdCalView(){

        //no record save
        payrollVec.clear();

        // set new Start and End Date range for payroll date within the the
        //(year,month,date,hour,minute,second)
        calVar.set(curYear,curMonth,1,0,0,0);

        java.sql.Date startDate = new java.sql.Date(calVar.getTimeInMillis());
        calVar.add(Calendar.MONTH, 1);
        java.sql.Date endDate = new java.sql.Date(calVar.getTimeInMillis());
        

        try{

            //System.out.println("ProductinLine: "+BTrek.getProductionLine()+
            //		   "\tShift Num in Calendar: "+ shiftCB.getSelectedItem().toString());
            String shiftNumValue = shiftCB.getSelectedItem().toString();
            if(shiftNumValue.equals(BTrek.getRBString("AllShift"))){
                shiftNumValue = "%";
            }
            String d = new java.sql.Date(startDate.getTime()).toString();
            String y= d.substring(0, 4);   //get year eg.2013
            String mm= d.substring(5, 7); 
//            String dd= d.substring(8, 10); 
            BTrek.get_empdata().clearfile("D:\\","SMARTMRT", "SMC_Report_Payroll", y, mm,"R_multiple.txt");
//            BTrek.get_empdata().clearfile("D:\\","SMARTMRT", "SMC_EMPInspection", y, mm,"R_multiple.txt");
             calVar1.setTime(startDate);
            int count=1,counter=1;
             while (calVar1.getTime().before(endDate)) {
                java.sql.Date txtfiledate = new java.sql.Date(calVar1.getTimeInMillis());
                String d1 = new java.sql.Date(txtfiledate.getTime()).toString();
                String dd = d1.substring(8,10);
                String checkfile = txtdate.format(txtfiledate);
                String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\";
                String filename_recall = "C:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\";
                File dir=new File(filename+checkfile+".txt");
                if(dir.exists()){
                    payrollVec.add(calVar1.getTime());//
                    //need to check whether empty or not
                    if(BTrek.get_empdata().checkfileRow(filename+checkfile+".txt")<2)
                        BTrek.get_empdata().del_extrafile(filename_recall+checkfile+".dat","SMARTMRT", "SMC_Report_Payroll", y, mm, dd);
                    BTrek.get_empdata().multiplefile(filename+checkfile+".txt","SMARTMRT", "SMC_Report_Payroll", y, mm,count);
                    count++;
                }else{
                    BTrek.get_empdata().del_extrafile(filename_recall+checkfile+".dat","SMARTMRT", "SMC_Report_Payroll", y, mm, dd);
                }
                
       /*       String filename_bundlerecord = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\";
                String filename_bundlerecord_recall = "C:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\";
                File dir_BR=new File(filename_bundlerecord+checkfile+".txt");
                if(dir_BR.exists()){
                  //  payrollVec.add(calVar1.getTime());
                    BTrek.get_empdata().multiplefile(filename_bundlerecord+checkfile+".txt","SMARTMRT", "SMC_EMPInspection", y, mm,counter);
                    counter++;
                }else{
                    BTrek.get_empdata().del_extrafile(filename_bundlerecord_recall+checkfile+".dat","SMARTMRT", "SMC_EMPInspection", y, mm, dd);
                }*/
//                System.out.println(checkfile+","+calVar1.getTime());
                calVar1.add(Calendar.DATE, 1);
                
            }
            
            // retrive the record
        /*  psIsPayrollDayQuery.setString(1, BTrek.getProductionLine());
            psIsPayrollDayQuery.setString(2, shiftNumValue);
            psIsPayrollDayQuery.setDate(3, startDate);
            psIsPayrollDayQuery.setDate(4, endDate);
            payrollVec = BTrek.getDB().preQueryToVector(psIsPayrollDayQuery);
  
     */       
            
            
            //System.out.println("Search data for new Month: "+String.valueOf(curMonth+1)+"/"+curYear);
            //System.out.println(payrollVec);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(null, "ProdMultiDateChooser: refreshDataNUpdCalView()\n"+ex, BTrek.getRBString("Message"), 1);
        }

        updateCalendarDisplay();
    }

    /**********************************************************************
     * DC function call of this class that creates the GUI interface for
     * DC code database access
     **********************************************************************/
    private void createContent (){
        //System.out.println("createContent");

        /***************************************
         * Creating the components
         ***************************************/

        JPanel framePane = new JPanel(new BorderLayout());

        framePane.add(createCalendarPanel(), BorderLayout.CENTER);

        add(framePane, BorderLayout.CENTER);

    }

    // //// //// //// /////
    // Private Methods - for the calendar
    // //// //// //// /////

    private JPanel createCalendarPanel() {
        //System.out.println("createCalendarPanel");

        todaysDate = new java.util.Date();
        todaysCalendar = new GregorianCalendar();
        todaysCalendar.setTime(todaysDate);
        todaysYear = todaysCalendar.get(Calendar.YEAR);
        todaysMonth = todaysCalendar.get(Calendar.MONTH);
        todaysDay = todaysCalendar.get(Calendar.DAY_OF_MONTH);

        lastSelectedDate = null;
        lastSelectedCalendar = new GregorianCalendar();
        lastSelectedYear = 0;
        lastSelectedMonth = 0;
        lastSelectedDay = 0;

        displayedDate = new java.util.Date();
        displayedCalendar = new GregorianCalendar();
        displayedCalendar.setTime(displayedDate);
        displayedCalendar.set(Calendar.HOUR_OF_DAY, 0);
        displayedCalendar.set(Calendar.MINUTE, 0);
        displayedCalendar.set(Calendar.SECOND, 0);
        displayedCalendar.set(Calendar.MILLISECOND, 0);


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
        monthButton.setMinimumSize(new Dimension(100,20));
        monthButton.setPreferredSize(new Dimension(100,20));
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
        dayPanel.setBorder(BorderFactory.createCompoundBorder(
                               BorderFactory.createEmptyBorder(0, 0, 2, 0),
                               BorderFactory.createMatteBorder(1, 0, 0, 0, Color.black)));

        for (int i=0; i < dayLabel.length; i++) {
            dayLabel[i] = new JLabel("0", JLabel.RIGHT);
            dayLabel[i].setOpaque(true);
            dayLabel[i].setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
            dayLabel[i].addMouseListener(this);
            dayPanel.add(dayLabel[i]);
        }

        // ---- Singapore Machinery (create BoldFont from the original font)
        originFont = dayLabel[0].getFont();
        boldFont = originFont.deriveFont(Font.BOLD);

        updateCalendarDisplay();

        GridBagLayout bottomPanelGridBag = new GridBagLayout();
        JPanel bottomPanel = new JPanel(bottomPanelGridBag);
        bottomPanel.setBackground(Color.white);
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                                  BorderFactory.createMatteBorder(0,1,1,1,Color.gray),
                                  BorderFactory.createEmptyBorder(0,15,0,15)));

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

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.add(monthPanel);
        mainPanel.add(bottomPanel);

        calendarPanel = new JPanel(new BorderLayout());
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

                dayLabel[i].setFont(originFont);
                dayLabel[i].setText(String.valueOf(thisDay));

                //default for days of non-selected month
                dayLabel[i].setBackground(Color.white);
                dayLabel[i].setForeground(Color.lightGray);


                if(BTrek.getOffDay().isHoliday(displayedCalendar.getTime())){
                    dayLabel[i].setForeground(Color.yellow);
                }

                if (thisYear==todaysYear && thisMonth==todaysMonth && thisDay==todaysDay){
               		todayL = dayLabel[i]; //store today label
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

            dayLabel[i].setFont(originFont);
            dayLabel[i].setText(String.valueOf(thisDay));

            //default for days of the selected month
            dayLabel[i].setBackground(Color.white);
            dayLabel[i].setForeground(Color.black);

           
            // first display hideDay in black, then payroll day as bold & blue and then display Sunday & holiday in red font
            if(BTrek.getHideOffDay().isHideDay(displayedCalendar.getTime()) && !(BTrek.getOffDay().isHoliday(displayedCalendar.getTime()))&& displayedCalendar.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) //Yuha 27 03 24
            {
                dayLabel[i].setForeground(Color.black);
            }
            else if(BTrek.getHideOffDay().isHideDay(displayedCalendar.getTime()) && BTrek.getOffDay().isHoliday(displayedCalendar.getTime()) && displayedCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) //Yuha 27 03 24
            {          
                dayLabel[i].setForeground(Color.red);
            }
            else if(isPayrollDay(displayedCalendar.getTime())&& (!(BTrek.getHideOffDay().isHideDay(displayedCalendar.getTime())) || !(BTrek.getOffDay().isHoliday(displayedCalendar.getTime())))){
                //System.out.println("Payroll Date found: "+showDateTime(displayedCalendar.getTime()));

                dayLabel[i].setFont(boldFont);
                dayLabel[i].setForeground(Color.blue);
                if(isSelected(displayedCalendar.getTime())){
                    dayLabel[i].setBackground(Color.lightGray);
                }
            }
            else if(displayedCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY){
                dayLabel[i].setForeground(Color.red);
            }
            
/*
            // first display payroll day as bold & blue and then display Sunday & holiday in red font
            if(isPayrollDay(displayedCalendar.getTime())){
                //System.out.println("Payroll Date found: "+showDateTime(displayedCalendar.getTime()));

                dayLabel[i].setFont(boldFont);
                dayLabel[i].setForeground(Color.blue);
                if(isSelected(displayedCalendar.getTime())){
                    dayLabel[i].setBackground(Color.lightGray);
                }
            }
            else if(displayedCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY){
                dayLabel[i].setForeground(Color.red);
            }
            else if(BTrek.getOffDay().isHoliday(displayedCalendar.getTime())){
                dayLabel[i].setForeground(Color.red);
            }
*/
            
            if (thisYear==todaysYear && thisMonth==todaysMonth && thisDay==todaysDay) {
           		todayL = dayLabel[i]; //store today label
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

            dayLabel[i].setFont(originFont);
            dayLabel[i].setText(String.valueOf(thisDay));

            //default for days of non-selected month
            dayLabel[i].setBackground(Color.white);
            dayLabel[i].setForeground(Color.lightGray);

            if(BTrek.getOffDay().isHoliday(displayedCalendar.getTime())){
                dayLabel[i].setForeground(Color.yellow);
            }

            if (thisYear==todaysYear && thisMonth==todaysMonth && thisDay==todaysDay) {
           		todayL = dayLabel[i]; //store today label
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

    private void buildConstraints(GridBagConstraints gbc,
                                  int gx, int gy, int gw, int gh,
                                  int wx, int wy) {
        gbc.gridx = gx;
        gbc.gridy = gy;
        gbc.gridwidth = gw;
        gbc.gridheight = gh;
        gbc.weightx = wx;
        gbc.weighty = wy;
    }

    // //// //// //// /////
    // Listeners
    // //// //// //// /////

    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();

        // do nothing

    }

    public void mousePressed(MouseEvent evt) {
        Object source = evt.getSource();
        if (dayMap.containsKey(source)) {
            int indexVec = 0; //corresponding index of the lasted selected date in the selDateVec

            //check if the selected day is blue (exist the payroll)
            // -- if no, do nothing, else set the date as selected

            if(((JLabel)source).getForeground().equals(Color.blue)){

                lastSelectedDate = (java.util.Date)dayMap.get(source);
                lastSelectedCalendar.setTime(lastSelectedDate);
                lastSelectedYear = lastSelectedCalendar.get(Calendar.YEAR);
                lastSelectedMonth = lastSelectedCalendar.get(Calendar.MONTH);
                lastSelectedDay = lastSelectedCalendar.get(Calendar.DAY_OF_MONTH);

                //toggle the date between select and unselect
                if(((JLabel)source).getBackground().equals(Color.lightGray)){
                    //remove the selected date from the selected list
                    //System.out.println("Remove selected: "+lastSelectedDate);
                    indexVec = selDateVec.indexOf(lastSelectedDate);
                    //System.out.println("Found Selected Date "+lastSelectedDate+" prepare for removed from: "+selDateVec);

                    if(indexVec == -1){
                        //System.out.println("DeletedDate "+lastSelectedDate+" not found!");
                        JOptionPane.showMessageDialog(null,
                                                      "ProdMultiDateChooser: "+ BTrek.getRBString("errDate"), BTrek.getRBString("Message"), 1);
                    }
                    else{
                        //System.out.println("DeletedDate "+lastSelectedDate+" deleted successfully!");
                        selShiftVec.remove(indexVec);
                        selDateVec.remove(indexVec);
                    }
                }
                else{
                    //add the selected date to the list
                    //System.out.println("Add selected: "+lastSelectedDate);
                    sortAndAdd(lastSelectedDate, shiftCB.getSelectedItem().toString());
                }
                componentTextField.setText(returnDateFormatter.format(lastSelectedDate));
                updateCalendarDisplay();

            }

        } else if (source == prevMonthButton) {
            displayedCalendar.roll(Calendar.MONTH, -1);
            if (displayedCalendar.get(Calendar.MONTH)==Calendar.DECEMBER) {
                displayedCalendar.roll(Calendar.YEAR, -1);
            }
            clearAllSelection();
            updateCalendarDisplay();
            prevMonthTimer.start();
        } else if (source == nextMonthButton) {
            displayedCalendar.roll(Calendar.MONTH, 1);
            if (displayedCalendar.get(Calendar.MONTH)==Calendar.JANUARY) {
                displayedCalendar.roll(Calendar.YEAR, 1);
            }
            clearAllSelection();
            updateCalendarDisplay();
            nextMonthTimer.start();
        } else if (source == prevYearButton){
             clearAllSelection();
            displayedCalendar.roll(Calendar.YEAR, -1);
            updateCalendarDisplay();
            prevYearTimer.start();
        } else if (source == nextYearButton){
             clearAllSelection();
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
                        if (displayedCalendar.get(Calendar.MONTH)==Calendar.DECEMBER) {
                            displayedCalendar.roll(Calendar.YEAR, -1);
                        }
                        updateCalendarDisplay();
                    } else if (source == nextMonthTimer) {
                        displayedCalendar.roll(Calendar.MONTH, 1);
                        if (displayedCalendar.get(Calendar.MONTH)==Calendar.JANUARY) {
                            displayedCalendar.roll(Calendar.YEAR, 1);
                        }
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

    // check if the date is a selected date
    private boolean isSelected(java.util.Date reqDate){
        reqCalendar.setTime(reqDate);
        reqYear = reqCalendar.get(Calendar.YEAR);
        reqMonth = reqCalendar.get(Calendar.MONTH);
        reqDay = reqCalendar.get(Calendar.DAY_OF_MONTH);

        for(int i = 0; i < selDateVec.size(); i++){
            searchCalendar.setTime((java.util.Date)selDateVec.elementAt(i));
            searchYear = searchCalendar.get(Calendar.YEAR);
            searchMonth = searchCalendar.get(Calendar.MONTH);
            searchDay = searchCalendar.get(Calendar.DAY_OF_MONTH);

            if(reqYear==searchYear && reqMonth==searchMonth && reqDay==searchDay){
                return true;
            }
        }
        return false;
    }

    private void sortAndAdd(java.util.Date addDate, String addShift){
        //System.out.println("Sort and Add function -------------- ");

        boolean insertDone = false;
        //before add, check the date before insert
        for(int i=0; i < selDateVec.size(); i++){
            java.util.Date curDate = (java.util.Date)selDateVec.elementAt(i);
            if(addDate.getTime() < curDate.getTime()) {
                //if add date is earlier than the current date, then add at the current date index
                selDateVec.insertElementAt(addDate,i);
                selShiftVec.insertElementAt(addShift,i);
                insertDone = true;
                break;
            }
        }
        if(!insertDone){
            selDateVec.add(addDate);
            selShiftVec.add(addShift);
        }

        // 	for(int i = 0; i < selDateVec.size(); i++){
        // 	    System.out.println(showDateTime((java.util.Date)selDateVec.elementAt(i)));
        // 	}

    }
/*************************************************************************
 * Read Employees inspct
 **************************************************************************/

    // check if the input date is the day with employee work record -> payroll
    private boolean isPayrollDay(java.util.Date dayOfMonth){
        boolean payDayFound = false;

        //System.out.println(dayOfMonth);
        calVar.setTime(dayOfMonth);
        int reqPDDay = calVar.get(Calendar.DAY_OF_MONTH);
        int reqPDMonth = calVar.get(Calendar.MONTH);
        int reqPDYear = calVar.get(Calendar.YEAR);

        //no need to retrive from the data base again
        if(reqPDMonth != curMonth || reqPDYear != curYear){
            //no record save
            payrollVec.clear();

            // set new current month and year & search index
            curMonth = reqPDMonth;
            curYear = reqPDYear;

            // set new Start and End Date range for payroll date within the the
            //(year,month,date,hour,minute,second) and millisecond
            calVar.set(reqPDYear,reqPDMonth,1,0,0,0);
            calVar.set(Calendar.MILLISECOND,0);

            java.sql.Date startDate = new java.sql.Date(calVar.getTimeInMillis());
            calVar.add(Calendar.MONTH, 1);
            java.sql.Date endDate = new java.sql.Date(calVar.getTimeInMillis());

            try{

                //System.out.println("ProductinLine: "+BTrek.getProductionLine()+
                //		   "\tShift Num in Calendar: "+ shiftCB.getSelectedItem().toString());
                String shiftNumValue = shiftCB.getSelectedItem().toString();
                if(shiftNumValue.equals(BTrek.getRBString("AllShift"))){
                    shiftNumValue = "%";
                }

                //System.out.println("StartDate: "+startDate+
                //		   "\nEndDate: "+endDate);
            String d = new java.sql.Date(startDate.getTime()).toString();
            String y= d.substring(0, 4);   //get year eg.2013
            String mm= d.substring(5, 7); 
//            String dd = d.substring(8,10);
            BTrek.get_empdata().clearfile("D:\\","SMARTMRT", "SMC_Report_Payroll", y, mm,"R_multiple.txt");
            // BTrek.get_empdata().clearfile("D:\\","SMARTMRT", "SMC_EMPInspection", y, mm,"R_multiple.txt");
            calVar1.setTime(startDate);
            int count=1,counter=1;
            
            while (calVar1.getTime().before(endDate)) {
                java.sql.Date txtfiledate = new java.sql.Date(calVar1.getTimeInMillis());
                String d1 = new java.sql.Date(txtfiledate.getTime()).toString();
                String dd = d1.substring(8,10);
                String checkfile = txtdate.format(txtfiledate);
                String filename = "D:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\";
                String filename_recall = "C:\\SMARTMRT\\SMC_Report_Payroll\\"+y+"\\M-"+mm+"\\";
                File dir=new File(filename+checkfile+".txt");
                if(dir.exists()){
                    payrollVec.add(calVar1.getTime());
                    if(BTrek.get_empdata().checkfileRow(filename+checkfile+".txt")<2)
                        BTrek.get_empdata().del_extrafile(filename_recall+checkfile+".dat","SMARTMRT", "SMC_Report_Payroll", y, mm, dd);
                    BTrek.get_empdata().multiplefile(filename+checkfile+".txt","SMARTMRT", "SMC_Report_Payroll", y, mm,count);
                    count++;
                }else{
                    BTrek.get_empdata().del_extrafile(filename_recall+checkfile+".dat","SMARTMRT", "SMC_Report_Payroll", y, mm, dd);
                }
             /*   String filename_bundlerecord = "D:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\";
                String filename_bundlerecord_recall = "C:\\SMARTMRT\\SMC_EMPInspection\\"+y+"\\M-"+mm+"\\";
                File dir_BR=new File(filename_bundlerecord+checkfile+".txt");
                if(dir_BR.exists()){
                  //  payrollVec.add(calVar1.getTime());
                    BTrek.get_empdata().multiplefile(filename_bundlerecord+checkfile+".txt","SMARTMRT", "SMC_EMPInspection", y, mm,counter);
                    counter++;
                }else{
                    BTrek.get_empdata().del_extrafile(filename_bundlerecord_recall+checkfile+".dat","SMARTMRT", "SMC_EMPInspection", y, mm, dd);
                }
//                System.out.println(checkfile+","+calVar1.getTime());*/
                calVar1.add(Calendar.DATE, 1);
            }
                // retrive the record
    /*            psIsPayrollDayQuery.setString(1, BTrek.getProductionLine());
                psIsPayrollDayQuery.setString(2, shiftNumValue);
                psIsPayrollDayQuery.setDate(3, startDate);
                psIsPayrollDayQuery.setDate(4, endDate);
                payrollVec = BTrek.getDB().preQueryToVector(psIsPayrollDayQuery);*/
                //System.out.println("Search data for new Month: "+String.valueOf(curMonth+1)+"/"+curYear);
                //System.out.println("Payroll Vector: "+payrollVec);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null, "ProdMultiDateChooser: retrive payroll day\n"+ex, BTrek.getRBString("Message"), 1);
            }
        }

        // search if the input date is a payroll date within the same month
        for(int i=0; i < payrollVec.size(); i++){
            calVar.setTime((java.util.Date)payrollVec.elementAt(i));
            curDate = calVar.get(Calendar.DAY_OF_MONTH);

            //System.out.println("Search Current Date (for PayDay): "+showDateTime(calVar.getTime()));

            if(curDate == reqPDDay){
                payDayFound = true;
            }

        }
        //System.out.println("Done searching... ");

        //debugging
        return payDayFound;
        //return true;
    }

    /*************************
     * util function
     *************************/

    private String showDateTime(java.util.Date dateInput){
        GregorianCalendar date = new GregorianCalendar();
        date.setTime(dateInput);
        return (date.get(Calendar.DAY_OF_MONTH)+"/"+
                String.valueOf(date.get(Calendar.MONTH)+1)+"/"+
                date.get(Calendar.YEAR)+" "+
                date.get(Calendar.HOUR_OF_DAY)+":"+
                date.get(Calendar.MINUTE));
    }

}
