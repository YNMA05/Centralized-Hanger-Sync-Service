// $Id: DateChooser.java,v 1.6 2006/02/06 01:46:19 Singapore Machinery Exp $

/*****
 * this is a imported code (credited to Michael D. Schliesman
 * mschliesman@geocities.com)
 *
 * modified by Singapore Machinery Phipatanasuphorn on 15 Feb 2004
 ******/

/*
 * @(#)JDateChooser.java	1.000 September 24, 2002
 *
 */

package com.smartmrt.utils;

import com.smartmrt.BTrek;
import com.jgoodies.swing.panels.SimpleInternalFrame;

import java.beans.*;
import java.util.*;
import java.text.SimpleDateFormat;

import java.awt.*;
import java.awt.event.*;

import java.io.Serializable;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.text.ParseException;

import javax.swing.*;
import javax.swing.event.*;
//import javax.swing.plaf.*;
import javax.swing.plaf.basic.*;
import javax.swing.border.*;

import javax.accessibility.*;

/**
 * A component that combines a text field and a popup calendar.
 * The user can select a date from the popup calendar, which appears at the
 * user's request. If you make the date chooser editable, then the date chooser
 * includes an editable field into which the user can type a value.
 *
 * <strong>Warning:</strong>
 * Serialized objects of this class will not be compatible with
 * future Swing releases. The current serialization support is
 * appropriate for short term storage or RMI between applications running
 * the same version of Swing.  As of 1.4, support for long term storage
 * of all JavaBeans<sup><font size="-2">TM</font></sup>
 * has been added to the <code>java.beans</code> package.
 * Please see {@link java.beans.XMLEncoder}.
 *
 * @beaninfo
 *   attribute: isContainer false
 * description: A combination of a text field and a popup calendar.
 */


/**
 * API ------------------------------------------------
 *    DateChooser() // no initial date
 *    DateChooser(int cols)   // number of col in textfield
 *    DateChooser(Date aDate) // with initial date
 *    DateChooser(Date aDate, int cols)  //with col and initial date
 *
 *    Date getDate()
 *    SimpleDateFormat getDateFormat()
 *    String getDateFormatPattern()
 *    int getMonthYearScrollRate()
 *    Font getPopupFont()
 *    Font getTextFont()
 *    boolean isEditable()
 *    void setDate(Date myDate)
 *    String getDateString() //return the date in String format
 *    void setDateFormat(SimpleDateFormat mySimpleFormat)
 *    void setDateFormatPattern(String pattern)
 *    void setEditable(boolean myEditable)
 *    void setMonthYearScrollRate(int myMonthYearScrollRate)
 *    void setPopupFont(Font myFont)
 *    void setTextFont(Font myFont)
 *    void clearSelection()  // created by Singapore Machinery
 *    void setSelectableComponent(AbstractButton jcom) //to allow external object to be set selected when this comp is active
 * -----------------------------------------------------
 **/


public class DateChooser extends JComponent
    implements Serializable, ActionListener, MouseListener{
    /*
     * Flag which determines wether or not the text field is editable
     *
     * @see #isEditable
     * @see #setEditable
     */
    private boolean isEditable = true;

    /*
     * The rate at which the user scrolls through the months on the popup
     * calendar when the arrow button at the top of the popup calendar are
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
    private Date selectedDate;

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
    private JTextField componentTextField;
    private JButton componentButton;
    private int componentMargin = 0;
    private JDialog popupCalendar;
    private JButton todayButton, clearButton, closeButton;
    private JButton prevMonthButton, nextMonthButton;
    private JButton prevYearButton, nextYearButton;
    private javax.swing.Timer nextMonthTimer, prevMonthTimer;
    private javax.swing.Timer nextYearTimer, prevYearTimer;
    private JLabel monthButton;
    private SimpleDateFormat monthyearFormatter = new SimpleDateFormat("MMMM yyyy");
    private JPanel dayHeaderPanel, dayPanel;
    private JLabel[] dayLabel = new JLabel[42];
    private Date todaysDate, displayedDate, componentDate;
    private GregorianCalendar displayedCalendar, todaysCalendar, selectedCalendar;
    private int todaysYear, todaysMonth, todaysDay, selectedYear, selectedMonth, selectedDay;
    private HashMap dayMap = new HashMap();
    private HashMap monthMap = new HashMap();

    private AbstractButton selectableComp;

    // //// //// //// /////
    // Constructors
    // //// //// //// /////

    /*
     * Creates a <code>DateChooser</code> with no initial date.
     */
    public DateChooser() {

        layoutControl();
        layoutCalendarWindow();
    }

    /*
     * Creates a <code>DateChooser</code> with a text field containing
     * the specified number of columns.
     *
     * @param cols the number of columns in the text field
     */
    public DateChooser(int cols) {

        layoutControl();
        layoutCalendarWindow();
        componentTextField.setColumns(cols);
    }

    /*
     * Creates a <code>DateChooser</code> with a specified initially
     * selected date.
     *
     * @param aDate the date which is initially selected and appears
     * in the text field
     */
    public DateChooser(Date aDate) {

        layoutControl();
        layoutCalendarWindow();

        selectedDate = aDate;
        selectedCalendar.setTime(selectedDate);
        selectedYear = selectedCalendar.get(Calendar.YEAR);
        selectedMonth = selectedCalendar.get(Calendar.MONTH);
        selectedDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);
        displayedDate = aDate;
        displayedCalendar.setTime(displayedDate);
        updateCalendarDisplay();
        componentTextField.setText(returnDateFormatter.format(selectedDate));

    }

    /*
     * Creates a <code>DateChooser</code> with a specified initially
     * selected date and a text field containing the specified number
     * of columns.
     *
     * @param aDate the date which is initially selected and appears
     * in the text field
     * @param cols the number of columns in the text field
     */
    public DateChooser(Date aDate, int cols) {

        layoutControl();
        layoutCalendarWindow();

        selectedDate = aDate;
        selectedCalendar.setTime(selectedDate);
        selectedYear = selectedCalendar.get(Calendar.YEAR);
        selectedMonth = selectedCalendar.get(Calendar.MONTH);
        selectedDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);
        displayedDate = aDate;
        displayedCalendar.setTime(displayedDate);
        updateCalendarDisplay();
        componentTextField.setText(returnDateFormatter.format(selectedDate));
        componentTextField.setColumns(cols);

    }

    // //// //// //// /////
    // Public Methods
    // //// //// //// /////

    public Date getDate() {
        String dateStr = componentTextField.getText();
        dateStr = dateStr.trim();
        if(dateStr.equals("")){
            return null;
        }

        return selectedDate;

    }

    public String getDateString(){
        return componentTextField.getText();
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

    public boolean isEditable() {
        return isEditable;
    }

    public void setDate(Date myDate) {
        selectedDate = myDate;
        selectedCalendar.setTime(selectedDate);
        selectedYear = selectedCalendar.get(Calendar.YEAR);
        selectedMonth = selectedCalendar.get(Calendar.MONTH);
        selectedDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);
        componentTextField.setText(returnDateFormatter.format(selectedDate));
        displayedCalendar.setTime(selectedDate);
        updateCalendarDisplay();
    }

    public void setDateFormat(SimpleDateFormat mySimpleFormat) {
        returnDateFormatter = mySimpleFormat;
    }

    public void setDateFormatPattern(String pattern) {
        returnDateFormatter.applyPattern(pattern);
    }

    public void setEditable(boolean myEditable) {
        componentTextField.setEditable(myEditable);
        isEditable = myEditable;
    }

    public void setMonthYearScrollRate(int myMonthYearScrollRate) {
        monthYearScrollRate = myMonthYearScrollRate;
    }

    public void setPopupFont(Font myFont) {
        monthButton.setFont(myFont);
        todayButton.setFont(myFont);
        clearButton.setFont(myFont);
        closeButton.setFont(myFont);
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

    public void clearSelection(){
        componentTextField.setText(null);
        popupCalendar.setVisible(false);
        selectedYear = 0;
        selectedMonth = 0;
        selectedDay = 0;
        updateCalendarDisplay();
    }


    // //// //// //// /////
    // Listeners
    // //// //// //// /////

    public void actionPerformed(ActionEvent evt) {
        Object source = evt.getSource();
        if (source == componentButton) {

            if(isEditable){
                Point myOrigin = componentButton.getLocationOnScreen();
                Dimension buttonSize = componentButton.getSize();
                popupCalendar.pack();
                Dimension mySize = popupCalendar.getSize();
                myOrigin.translate((buttonSize.width - mySize.width), (buttonSize.height));
                popupCalendar.setLocation(myOrigin);

                // set the dateSelected to be the same date as what is written in the
                // componentTextField

                String dateStr = componentTextField.getText();
                dateStr = dateStr.trim();

                if(dateStr.equals("")){
                    componentDate = todaysDate;
                }
                else{
                    try{
                        componentDate = returnDateFormatter.parse(dateStr);
                    } catch (ParseException pex){
                        JOptionPane.showMessageDialog(null, BTrek.getRBString("ErrInvalidDate"), BTrek.getRBString("Message"), 1);
                        componentDate = todaysDate;
                    } catch (Exception ex){
                        JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
                        componentDate = todaysDate;
                    }
                }

                setDate(componentDate);

                popupCalendar.setVisible(true);
            }
        }
        else if (source == todayButton) {
            selectedDate = todaysCalendar.getTime();
            selectedCalendar.setTime(selectedDate);
            selectedYear = selectedCalendar.get(Calendar.YEAR);
            selectedMonth = selectedCalendar.get(Calendar.MONTH);
            selectedDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);
            componentTextField.setText(returnDateFormatter.format(selectedDate));
            popupCalendar.setVisible(false);
            displayedCalendar.setTime(selectedDate);
            updateCalendarDisplay();
        }
        else if (source == clearButton) {
            clearSelection();
        }
        else if (source == closeButton) {
            popupCalendar.setVisible(false);
        }
        else{

        }
        if(selectableComp != null){
            if(selectableComp.isShowing())
                selectableComp.setSelected(true);
        }
    }

    public void mousePressed(MouseEvent evt) {
        Object source = evt.getSource();
        if (dayMap.containsKey(source)) {
            selectedDate = (Date)dayMap.get(source);
            selectedCalendar.setTime(selectedDate);
            selectedYear = selectedCalendar.get(Calendar.YEAR);
            selectedMonth = selectedCalendar.get(Calendar.MONTH);
            selectedDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);
            componentTextField.setText(returnDateFormatter.format(selectedDate));
            popupCalendar.setVisible(false);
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

    // //// //// //// /////
    // Private Methods
    // //// //// //// /////

    private void layoutControl() {
        //The visible controls
        BorderLayout componentLayout = new BorderLayout(1,0);
        setLayout(componentLayout);
        componentTextField = new JTextField(12);
        add(componentTextField, BorderLayout.CENTER);

        String imagePath = BTrek.getIconPath()+"13x13/calendar.png";
        ImageIcon calIcon = new ImageIcon(imagePath);
        componentButton = new JButton(calIcon);
        componentButton.setMargin(new Insets(0, 0, 0, 0));
        componentButton.setMaximumSize(new Dimension(16,16));
        componentButton.addActionListener(this);
        componentButton.setFocusPainted(false);
        add(componentButton, BorderLayout.EAST);
        setBorder(BorderFactory.createEmptyBorder(componentMargin,componentMargin,componentMargin,componentMargin));
        addMouseListener(this);
    }

    private void layoutCalendarWindow() {
        todaysDate = new Date();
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

        displayedDate = new Date();
        displayedCalendar = new GregorianCalendar();
        displayedCalendar.setTime(displayedDate);

        popupCalendar = new JDialog((Frame)this.getTopLevelAncestor(), true);
        popupCalendar.setUndecorated(true);

        JPanel monthPanel = new JPanel(new BorderLayout());
        monthPanel.setBorder(BorderFactory.createEtchedBorder());
        //Icon leftButtonIcon = new ArrowIcon(SwingConstants.LEFT);
        //prevMonthButton = new JButton(leftButtonIcon);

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

        closeButton = new JButton(BTrek.getRBString("CloseButton"));
        closeButton.setMargin(new Insets(1, 2, 1, 2));
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(this);
        buttonPanel.add(closeButton);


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

        Container contentPane = popupCalendar.getContentPane();
        contentPane.add(mainPanel, BorderLayout.CENTER);

        popupCalendar.pack();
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

    public void addSelectableComponent(AbstractButton jcom){
        selectableComp = jcom;
    }

}
