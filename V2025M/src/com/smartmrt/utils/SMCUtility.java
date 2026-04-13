// $Id: SMCUtility.java,v 1.7 2006/03/15 07:54:02 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 5 May 2003
 *
 * SMC prototype
 *********************************************************/
package com.smartmrt.utils;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.util.Set.*;
import java.text.*;
import java.nio.channels.*;
import java.io.*;
import javax.swing.border.*;
import javax.swing.table.*;
import com.smartmrt.BTrek;
public class SMCUtility {

    /******
     * This function will search for a text in a JTable in JScrollPane,
     * and select it by row.
     *
     * INPUT: searchTxt: string to be searched
     *        searchCol: the column number to search in the JTable.
     *                   '0' is the first column.
     *        tableScrollPane: the JScrollPane object where the JTable lies
     ******/
    public final static int DEFAULT_REFRESH_RATE = 5000; // 5 sec
    public final static String DEFAULT_REFRESH_RATE_STR = "5 "+BTrek.getRBString("TimeSec");
    public final static String [] REFRESH_TIME = {"2 "+BTrek.getRBString("TimeSec"),
            "5 "+BTrek.getRBString("TimeSec"),
            "10 "+BTrek.getRBString("TimeSec"),
            "30 "+BTrek.getRBString("TimeSec"),
            "1 "+BTrek.getRBString("TimeMin"),
            "5 "+BTrek.getRBString("TimeMin"),
            "10 "+BTrek.getRBString("TimeMin")};

    public final static  Font HEADERFONT = new Font("SansSerif", Font.BOLD,12);

    public static InputVerifier alphaNumVerifier;
    public static InputVerifier NumVerifier;


    public static final int LEFT = 0;
    public static final int CENTER = 1;
    public static final int RIGHT = 2;	


    public static void initialiseVerifier(){
        alphaNumVerifier = new InputVerifier() {
                               public boolean verify(JComponent comp) {
                                   JTextField textField = (JTextField)comp;
                                   return checkAlphaNumeric(textField.getText());
                               }
                           };

        NumVerifier = new InputVerifier(){
                          public boolean verify(JComponent comp) {
                              JTextField textField = (JTextField)comp;
                              return checkNumeric(textField);
                          }
                      };
    }

    static boolean checkAlphaNumeric(String input){
        String inputStr = input.trim();
        int strSize = inputStr.length();
        char ch;
        boolean rtnFlag = true;
        //System.out.println("test CheckAlphaNumeric");
        for(int i = 0; i < strSize; i++){
            ch = inputStr.charAt(i);
            //System.out.println(String.valueOf(i+1) + ": "+ ch);
            if((ch >= 'a' && ch <= 'z') || (ch >='A' && ch <= 'Z')){
                //it is english alphabet - do nothing
            }
            else if( ch >= '0' && ch <= '9'){
                //it is number - do nothing
            }
            else{ //not the alphanumeric!
                rtnFlag = false;
                break;
            }
        }
        if(rtnFlag == false){
            Toolkit.getDefaultToolkit().beep();
        }
        return rtnFlag;
    }

    public static boolean checkNumeric(JTextField input){
        String inputStr = input.getText().trim();
        String rtnStr = "";
        int strSize = inputStr.length();
        char ch;
        boolean rtnFlag = true;
        //System.out.println("test CheckAlphaNumeric");
        for(int i = 0; i < strSize; i++){
            ch = inputStr.charAt(i);
            if( ch >= '0' && ch <= '9'){
                //it is number - do nothing
                rtnStr += String.valueOf(ch);
            }
            else{
                rtnFlag = false;
            }
        }
        if(rtnFlag == false){
            Toolkit.getDefaultToolkit().beep();
            input.setText(rtnStr);
        }
        return rtnFlag;
    }

    public static void CheckTextFieldForComma(final JTextField txt) {
         txt.addKeyListener(new KeyAdapter(){
            public void keyPressed(KeyEvent e){
             char ch=',';
                if(e.getKeyChar()==ch)
                {
                    JOptionPane.showMessageDialog(null, "Comma( , ) Not Allowed !", "Error Massage",JOptionPane.ERROR_MESSAGE);
                    int index=txt.getText().indexOf(",");
                    String s=txt.getText().substring(0, index);
                    txt.setText(s);
                }
            }
      });
    }
    
     public static void CheckTextAreaForComma(final JTextArea txt) {
         txt.addKeyListener(new KeyAdapter(){
            public void keyPressed(KeyEvent e){
             char ch=',';
                if(e.getKeyChar()==ch)
                {
                    JOptionPane.showMessageDialog(null,"Comma( , ) Not Allowed !", "Error Massage",JOptionPane.ERROR_MESSAGE);
                    int index=txt.getText().indexOf(",");
                    String s=txt.getText().substring(0, index);
                    txt.setText(s);
                }
            }
            });
    }

    public static void searchTableExact(String searchTxt, int searchCol, JScrollPane tableScrollPane){
        searchTableSubFn(searchTxt, searchCol, tableScrollPane, true);
    }

    public static void searchTable(String searchTxt, int searchCol, JScrollPane tableScrollPane){
        searchTableSubFn(searchTxt, searchCol, tableScrollPane, false);
    }

    public static void searchTableSubFn(String searchTxt, int searchCol, JScrollPane tableScrollPane,
                                        boolean exact_flag){

        JViewport tableView = tableScrollPane.getViewport();
        JTable table = (JTable)tableView.getView();
        int row_cnt = table.getRowCount();
        int r_index; //row index
        String row_value;
        int compareIndex;

        for (r_index = 0; r_index < row_cnt; r_index++){
            row_value = String.valueOf(table.getValueAt(r_index, searchCol));

            //compareIndex = searchTxt.compareToIgnoreCase(row_value);
            compareIndex = searchTxt.compareTo(row_value);

            /*
            System.out.println("Compare: "+searchTxt+"  "+
                 row_value+"\t index="+compareIndex);
            */

            if(compareIndex == 0){
                table.setRowSelectionInterval(r_index, r_index);
                break;
            }
            else if(compareIndex < 0){
                if(!exact_flag){
                    table.setRowSelectionInterval(r_index, r_index);
                    break;
                }
            }
        }

        int JScrollHeight = (int)tableScrollPane.getHeight();

        Point currentViewPos = tableView.getViewPosition();
        Dimension viewSize = tableView.getViewSize();
        int viewHeight = (int)viewSize.getHeight();

        /*
        System.out.println(currentViewPos);
        System.out.println("ScrollPane Height: "+JScrollHeight);
        System.out.println("Viewpoint Height: "+viewHeight);
        */

        int rowHeight = table.getRowHeight();
        int selectRowYPos = rowHeight * r_index;
        //System.out.println("RowHeight: "+rowHeight+"  SelectedRowYPos: "+selectRowYPos);

        int scrollMarginHeight = 33;
        int scrollHeightLimit = viewHeight - JScrollHeight + scrollMarginHeight ;
        //System.out.println("ScrollLimit: "+scrollHeightLimit);
        if (scrollHeightLimit >= 0){
            if (selectRowYPos < scrollHeightLimit){
                tableView.setViewPosition(new Point(0,selectRowYPos));
            }
            else{
                tableView.setViewPosition(new Point(0,scrollHeightLimit));
            }
        }
        /************
         * just in case there is modification in margin, uncomment below to refresh Viewport
         * else leave it uncomment to speedup the function
         ************/
        //tableView.repaint();


    }

    /******
     * set common JTable displaySetting
     *  - table: cell not editable
     *  - table: set tab traversal
     *******/

    public static void displaySetting(JTable table){
        //table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        //set tab traversal
        table = (JTable)(SMCUtility.setTabTraversal((Component)table));

        //set selection fg color and bg color
        //table.setSelectionForeground( Color.white );
        //table.setSelectionBackground( Color.red );

    }

    /**************************************************************
     * Set Tab to be the Traversal Key from component to component
     * (Disable Internal Tab Traversal, esp. for JTable
     **************************************************************/
    public static Component setTabTraversal(Component c){

        Set set = c.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS);
        KeyStroke forward = KeyStroke.getKeyStroke(KeyEvent.VK_TAB,0);
        set = new HashSet(set);
        set.add(forward);

        c.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, set);

        set = c.getFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS);
        KeyStroke backward = KeyStroke.getKeyStroke(KeyEvent.VK_TAB,InputEvent.SHIFT_MASK);
        set = new HashSet(set);
        set.add(backward);

        c.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, set);
        return c;
    }

    /*******
     * this function will create a global format for TitledBorder used in SMC project
     * Note: the function is similar to BorderFactory.createTitledBorder(String title).
     *       To use change BorderFactory to SMCUtility instead
     *       ie. SMCUtility.createTitledBorder("Table Name");
     *******/

    public static TitledBorder createTitledBorder(String title){
        TitledBorder newBorder;
        //newBorder = BorderFactory.createTitledBorder(title);

        newBorder = new TitledBorder(new EtchedBorder(),
                                     title,
                                     TitledBorder.DEFAULT_JUSTIFICATION,
                                     TitledBorder.CENTER,
                                     HEADERFONT);

        return newBorder;
    }

    public static int whichColumn(JTable table, String colName){
        int totalCol = table.getColumnCount();
        String actualColName;
        for (int i=0; i < totalCol; i++){
            actualColName = (String)table.getColumnName(i);
            if(actualColName.equals(colName)){
                return i;
            }
        }
        return -1;
    }

    /**********
     * convert String day, month & year to dd/month/year with error checking
     *********/

    public static String convertToDate(String day, String month, String year){

        String date;

        try {
            day = day.trim();
            month = month.trim();
            year = year.trim();

            //catch number errors
            int dayValue = Integer.parseInt(day);
            int monthValue = Integer.parseInt(month);
            int yearValue = Integer.parseInt(year);

            //check for valid date
            if(year.length() != 4){
                date = "Error: "+BTrek.getRBString("ErrInvalidYear");
                return date;
            }

            date = day+'/'+month+'/'+year;

            if(!isDateExisted(dayValue, monthValue, yearValue)){
                date = "Error: "+date+". "+BTrek.getRBString("ErrInvalidDate");
                return date;
            }


        } catch(NumberFormatException nume){
            System.out.println(nume);
            date = "Error: "+BTrek.getRBString("ErrNumFormat");
        } catch(Exception ex){
            System.out.println(ex);
            date = "Error: "+ex;
        }

        return date;
    }

    /******************
     * Function newDate converts day, month and year to a Date Object
     * to ease the use of preparedStatement setDate which take in
     * java.sql.Date input

     * input:  date (format: dd/MM/yyyy)
     *****************/

    public static java.sql.Date newDate(String dateInput)
    throws ParseException {

        //System.out.println(dateInput);
        SimpleDateFormat formatter= new SimpleDateFormat ("dd/MM/yyyy");
        java.util.Date dateParse = formatter.parse(dateInput);
        //System.out.println("util: "+dateParse);

        long dateMs = dateParse.getTime();
        //System.out.println(dateMs);

        java.sql.Date newDate = new java.sql.Date(dateMs);
        //System.out.println("SQL: "+newDate+"\n");
        return newDate;
    }

    /***********
     * checking if date exist in the calender
     ************/
    public static boolean isDateExisted(int day, int month, int year){
        int dd = day;
        int MM = month;
        int yyyy = year;

        if (dd < 1)
            return false;
        if (MM < 1 || MM >12)
            return false;
        if (yyyy < 1800) //limitation of 'long' variable, prevent overflow exception
            return false;

        //check for maximum date of the month
        switch (MM) {
        case 1: if(dd > 31) return false; break;
        case 2:
            //if Feb, check for leap year
            GregorianCalendar newCal = new GregorianCalendar();
            if(newCal.isLeapYear(yyyy)){
                if(dd > 29)
                    return false;
            }
            else{
                if(dd > 28)
                    return false;
            }
            break;
        case 3: if(dd > 31) return false; break;
        case 4: if(dd > 30) return false; break;
        case 5: if(dd > 31) return false; break;
        case 6: if(dd > 30) return false; break;
        case 7: if(dd > 31) return false; break;
        case 8: if(dd > 31) return false; break;
        case 9: if(dd > 30) return false; break;
        case 10: if(dd > 31) return false; break;
        case 11: if(dd > 30) return false; break;
        case 12: if(dd > 31) return false; break;
        }

        return true;
    }

    public static JButton normButton (String name){
        return normButton(name, 72);
    }

    public static JButton normButton (String name, int length){
        JButton newButton = new JButton(name);
        newButton.setPreferredSize(new Dimension(length,22));
        newButton.setMinimumSize(new Dimension(length,22));
        return newButton;
    }

    public static JButton slimButton (String name){
        return slimButton(name, 72);
    }

    public static JButton slimButton (String name, int length){
        JButton newButton = new JButton(name);
        newButton.setPreferredSize(new Dimension(length,22));
        newButton.setMinimumSize(new Dimension(length,22));
        return newButton;
    }

    public static JButton smallMarginButton (String name){
        return smallMarginButton(name, 30);
    }

    public static JButton smallMarginButton (String name, int length){
        JButton newButton = new JButton(name);
        newButton.setMargin(new Insets(2,2,2,2));
        newButton.setPreferredSize(new Dimension(length,20));
        newButton.setMinimumSize(new Dimension(length,20));
        return newButton;
    }

    //---- set the internal frame to the center of the desktop ----//
    public static void setCenter(JInternalFrame iframe, JDesktopPane dk){
        int desk_width = dk.getWidth();
        int desk_height = dk.getHeight();

        //System.out.println("setcenter (W/H): "+desk_width+"/"+desk_height);

        int iframe_width = iframe.getWidth();
        int iframe_height = iframe.getHeight();

        int x_offset = (desk_width - iframe_width)/2;
        int y_offset = (desk_height - iframe_height)/2;

        if (x_offset < 0){
            x_offset = 0;
        }
        if (y_offset < 0){
            y_offset = 0;
        }

        //System.out.println(iframe.getLocation());
        iframe.setLocation(x_offset, y_offset);
        //System.out.println(iframe.getLocation());
    }

    /****************
     * create JTable with cell margin
     ****************/
    public static JTable createJTable(){
        JTable newTable = new JTable();
        //newTable.setIntercellSpacing(new Dimension(4,2));
        TableColumnModel tmodel = newTable.getColumnModel();
        tmodel.setColumnMargin(6);
        //newTable.setShowGrid(false);
        newTable.setShowHorizontalLines(false);

        return newTable;
    }

    /******
     * convert the string refresh Rate to the actual time in milliseconds
     *******/
    public static int convertRefreshRate(String rateValue){
        int returnValue = 0;
        if(rateValue.equals(REFRESH_TIME[0])){
            returnValue = 2000;
        }else if(rateValue.equals(REFRESH_TIME[1])){
            returnValue = 5000;
        }else if(rateValue.equals(REFRESH_TIME[2])){
            returnValue = 10000;
        }else if(rateValue.equals(REFRESH_TIME[3])){
            returnValue = 30000;
        }else if(rateValue.equals(REFRESH_TIME[4])){
            returnValue = 60000;
        }else if(rateValue.equals(REFRESH_TIME[5])){
            returnValue = 300000;
        }else if(rateValue.equals(REFRESH_TIME[6])){
            returnValue = 600000;
        }else{
            System.out.println("Error: Timer No match, set to 1 min refresh rate");
            returnValue = 60000;
        }
        return returnValue;
    }

    public static JScrollPane configFixedCol(JTable table1, int numFixColumn) {
        JScrollPane pane = new JScrollPane(table1);
        // Build a second table with one column from the table1
        // and remove that column from table1.
        JTable table2 = new JTable(table1.getModel());
        table2.setRowSelectionAllowed(false);
        table2.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        TableColumnModel tcm1 = table1.getColumnModel();
        TableColumnModel tcm2 = new DefaultTableColumnModel();

        TableColumn col;
        for(int i=0; i < numFixColumn; i++){
            col = tcm1.getColumn(i);
            //col.setCellRenderer(table2.getTableHeader().getDefaultRenderer());
            tcm1.removeColumn(col);
            tcm2.addColumn(col);
        }
        table2.setColumnModel(tcm2);

        // Install new column model
        table2.setPreferredScrollableViewportSize(table2.getPreferredSize());
        // Put the second table in the row header
        pane.setRowHeaderView(table2);
        // Put the header of the second table in the top left corner
        JTableHeader th = table2.getTableHeader();
        th.setReorderingAllowed(false);
        th.setResizingAllowed(false);
        pane.setCorner(JScrollPane.UPPER_LEFT_CORNER, th);
        return pane;
    }

	//by pass the converter
    static public String displayRFIDNo(String RFID_HEX){
		return RFID_HEX;
	}

	  //OLD working code with converter between hex to dec
//    static public String displayRFIDNo(String RFID_HEX){
//
//        RFID_HEX = RFID_HEX.trim();
//        String return_RFID;
//        try{
//            if(RFID_HEX.length() == 8){
//                String inputStr = RFID_HEX;
//                String asciiHex = null;
//                int inputInt = 0;
//                long value = 0;
//
//                for(int i=0; i < 8; i++){
//                    asciiHex = inputStr.substring(0,1);
//                    inputStr = inputStr.substring(1);
//                    //System.out.println("extract: "+asciiHex+", remain: "+inputStr);
//                    inputInt = Integer.parseInt(asciiHex, 16); // radix 16 - Hex number representation
//                    //System.out.println("to char: "+inputInt);
//                    value = value*16 + inputInt;
//                }
//                //appending zero
//                String decValue = Long.toString(value);
//                for(int i=decValue.length() ; i < 10; i++){
//                    decValue = "0"+ decValue;
//                }
//                //System.out.println("*** convert back to: "+decValue);
//                return_RFID = String.valueOf(decValue);
//            }
//            else{
//                System.out.println(BTrek.getRBString("ErrRFIDSize"));
//                //return_RFID = RFID_HEX;
//                return_RFID = "";
//            }
//        } catch(Exception e){
//            System.out.println(BTrek.getRBString("ErrInvalidRFID")+e);
//            return_RFID = "";
//        }
//        return return_RFID;
//    }
//

	//by pass the converter
    static public String convDecToHex(String RFID_DEC){
		return RFID_DEC;
	}

	  //OLD working code with converter between dec to hex
//    static public String convDecToHex(String RFID_DEC){
//        String RFID_HEX = "";
//        try{
//            int RFID_INT = Integer.parseInt(RFID_DEC);
//            RFID_HEX = (Integer.toString(RFID_INT, 16)).toUpperCase() ; //radix 16 - Hex
//
//            int sizeDiff = 8 - RFID_HEX.length();
//            if(sizeDiff > 0){
//                for(int i=0; i < sizeDiff; i++){
//                    RFID_HEX = "0"+RFID_HEX;
//                }
//            }
//            //System.out.println("RFID_HEX value: "+RFID_HEX);
//        } catch (Exception ex){
//            System.out.println("SMCUtility: Error in convDecToHex!\n"+ex);
//        }
//        return RFID_HEX;
//    }

    static public void copyFile(File in, File out) throws Exception {
        FileChannel sourceChannel = new
                                    FileInputStream(in).getChannel();
        FileChannel destinationChannel = new
                                         FileOutputStream(out).getChannel();
        sourceChannel.transferTo(0, sourceChannel.size(), destinationChannel);
        // or
        //  destinationChannel.transferFrom(sourceChannel, 0, sourceChannel.size());
        sourceChannel.close();
        destinationChannel.close();
    }

    static public JTextField createIntegerTextField(int column){
        JTextField curTxt = createIntegerTextField();
        curTxt.setColumns(column);
        return curTxt;
    }

    static public JTextField createIntegerTextField(){
        JTextField newTxt = new JTextField();
        newTxt.setInputVerifier(new InputVerifier() {
                                    public boolean verify(JComponent comp) {
                                        boolean returnValue = true;
                                        JTextField textField = (JTextField)comp;
                                        String content = textField.getText();
                                        if (content.length() != 0) {
                                            try {
                                                Integer.parseInt(textField.getText());
                                            } catch (NumberFormatException e) {
                                                //returnValue = false;
                                                try{
                                                    float fV = Float.parseFloat(textField.getText());
                                                    textField.setText(String.valueOf((int)fV));
                                                } catch (NumberFormatException ex){
                                                    textField.setText("");
                                                }
                                            }
                                        }
                                        return returnValue;
                                    }

                                    public boolean shouldYieldFocus(JComponent input) {
                                        boolean valid = super.shouldYieldFocus(input);
                                        if (!valid) {
                                            //getToolkit().beep();
                                        }
                                        return valid;
                                    }
                                });
        return newTxt;
    }

    static public JTextField createFloatTextField(int column){
        JTextField curTxt = createFloatTextField();
        curTxt.setColumns(column);
        return curTxt;
    }


    static public JTextField createFloatTextField(){
        JTextField newTxt = new JTextField();
        newTxt.setInputVerifier(new InputVerifier() {
                                    public boolean verify(JComponent comp) {
                                        boolean returnValue = true;
                                        JTextField textField = (JTextField)comp;
                                        String content = textField.getText();
                                        if (content.length() != 0) {
                                            try {
                                                Float.parseFloat(textField.getText());
                                            } catch (NumberFormatException e) {
                                                //returnValue = false;
                                                textField.setText("");
                                            }
                                        }
                                        return returnValue;
                                    }

                                    public boolean shouldYieldFocus(JComponent input) {
                                        boolean valid = super.shouldYieldFocus(input);
                                        if (!valid) {
                                            //getToolkit().beep();
                                        }
                                        return valid;
                                    }
                                });
        return newTxt;
    }

    static String unicodeString(String str, boolean escapeAscii){
        String ostr = new String();
        for(int i=0; i<str.length(); i++) {
            char ch = str.charAt(i);
            if (!escapeAscii && ((ch >= 0x0020) && (ch <= 0x007e)))
                ostr += ch ;
            else {
                ostr += "\\u" ;
                String hex = Integer.toHexString(str.charAt(i) & 0xFFFF);
                if (hex.length() == 2)
                    ostr += "00" ;
                ostr += hex.toUpperCase(Locale.ENGLISH);
            }
        }
        return (ostr);
    }


    static public Vector getDesignSeq(String designCode){
        Vector dSeqVec = new Vector();

        try{

            String designSeqFName = "designSeq/"+designCode+".dsq";
            //read the global setting file to initialise the database IP address
            File designSeqFile = new File(designSeqFName);
            String newLine = null;

            if(designSeqFile.exists()){
                FileReader fr     = new FileReader(designSeqFile);
                BufferedReader br = new BufferedReader(fr);

                int rowCnt = 1;

                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                    }
                    else{
                        //read each line and store in the vector to be display in JTable

                        StringTokenizer token = new StringTokenizer(newLine, "|");

                        Integer indexValue = new Integer(rowCnt);
                        String opCodeValue = token.nextToken().trim();
                        dSeqVec.add(opCodeValue);

                        rowCnt++;
                    }
                }

                br.close();
                fr.close();

            }
        } catch (Exception ex){
            System.out.println("GetDesignSeq in SMCUtility Error!");
        }
        return dSeqVec;
    }

    static public Vector getDesignSeq2(String designCode){
        Vector dSeqVec = new Vector();

        try{

			String designSeqFName = "designSeq/"+designCode+".dsq";
									
            //read the global setting file to initialise the database IP address
            File designSeqFile = new File(designSeqFName);
            String newLine = null;

            if(designSeqFile.exists()){
                FileReader fr     = new FileReader(designSeqFile);
                BufferedReader br = new BufferedReader(fr);

                while ((newLine = br.readLine()) != null) {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                    }
                    else{
                        //read each line and store in the vector to be display in JTable

                        StringTokenizer token = new StringTokenizer(newLine, "|");
                        String opCodeValue = token.nextToken().trim();
                        String opDescValue = token.nextToken().trim();
                        String pieceRateValue = token.nextToken().trim();
                        String SAMValue = token.nextToken().trim();
                        
                        Vector newRow = new Vector();
                        newRow.add(opCodeValue);
                        newRow.add(opDescValue);
                        newRow.add(pieceRateValue);
                        newRow.add(SAMValue);
                        dSeqVec.add(newRow);

                    }
                }

                br.close();
                fr.close();

            }
        } catch (Exception ex){
            System.out.println("GetDesignSeq in SMCUtility Error!");
        }
        return dSeqVec;
    }


    //using string sort for the column specified
    //assumed provided column is within data column size - no error checking
    static public Vector sortTableData(int column, Vector dataVec, boolean indexCol){
        Vector newVec = new Vector();

        String col1 = "";
        String col2 = "";
        boolean insFlag = false;

        while(dataVec.size() > 0){
            col1 = ((Vector)(dataVec.elementAt(0))).elementAt(column).toString();
            //System.out.println("First Element in dataVec: "+col1+"  cur Size: "+dataVec.size());

            insFlag = false;
            //compare and insert new row according to the order of sort
            for(int i=0; i < newVec.size(); i++){
                col2 = 	((Vector)(newVec.elementAt(i))).elementAt(column).toString();
                int compareValue = col2.compareTo(col1);
                if(compareValue > 0){
                    newVec.add(i, dataVec.remove(0));
                    insFlag = true;
                    //System.out.println("add before");
                    break;
                }
            }
            if(!insFlag){
                newVec.add(dataVec.remove(0));
                //System.out.println("add after");
            }

        }

        //reset indexCol
        if(indexCol){
            for(int i=0; i < newVec.size(); i++){
                ((Vector)(newVec.elementAt(i))).setElementAt(new Integer(i+1),0);
            }
        }

        return newVec;
    }


    //using string sort for the column specified
    //assumed provided column is within data column size - no error checking
    static public Vector setNullToZero(int column, Vector dataVec){
        for(int i=0; i < dataVec.size(); i++){
            if(((Vector)dataVec.elementAt(i)).elementAt(column) == null){
                ((Vector)dataVec.elementAt(i)).setElementAt(new Integer(0), column);
            }
        }

        return dataVec;
    }
		
	
	// pad the string with space according to size required with the required alignment
	    
    static public String stringPad(String inputStr, int size, int alignment){
    	String rtnStr = "";
    	
    	inputStr = inputStr.trim(); //clear the inputSize space first
    	
    	int strSize = inputStr.length();
    	String empSpace = " ";
    	
    	int diffSize = size - strSize;
    	
    	switch (alignment){
    		case LEFT:
    			if(diffSize > 0){ //add white space to the right
    				rtnStr += inputStr;
    				for(int i=0; i < diffSize; i++){
    					rtnStr += empSpace;
    				}					    				
    			}
    			else if(diffSize == 0){
    				rtnStr = inputStr;
    			}
    			else{
    				rtnStr = inputStr.substring(0,size);
    			}
    			
   		 		break;
    		
    		case CENTER:
    			int leftSpace = diffSize / 2;
    			int rightSpace = diffSize - leftSpace;
    			
    			if(diffSize > 0){ 
    				for(int i=0; i < leftSpace; i++){ //add white space to the left
    					rtnStr += empSpace;
    				}
    				
    				rtnStr += inputStr;
    				
    				for(int i=0; i < rightSpace; i++){ //add white space to the right
    					rtnStr += empSpace;
    				}    				
   				
    			}
    			else{
    				rtnStr = inputStr.substring(0,size);
    			}    		    		
    		
    			break;
    		
    		case RIGHT:
    			if(diffSize > 0){ //add white space to the left
    				for(int i=0; i < diffSize; i++){
    					rtnStr += empSpace;
    				}
    				rtnStr += inputStr;
   				
    			}
    			else if(diffSize == 0){
    				rtnStr = inputStr;
    			}
    			else{
    				rtnStr = inputStr.substring(0,size);
    			}    		
    			break;    		    		
    	}
    	
    	//return inputStr;
    	return rtnStr;
    }

}
