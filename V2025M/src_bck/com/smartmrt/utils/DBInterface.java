// $Id: DBInterface.java,v 1.6 2006/07/05 01:50:13 Singapore Machinery Exp $
 //jdbc:sqlserver://192.168.1.10:1433;database=ONLINEBTREKDB;user=sa;password=1234 by susu

package com.smartmrt.utils;

import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import java.io.*;

import java.sql.*;
import javax.swing.table.*;
import java.util.*;
import java.text.*;
import java.io.*;
import java.util.StringTokenizer;
import com.smartmrt.BTrek;

/**
 * This class encapsulates a JDBC database connection and, given a SQL query
 * as a string
 *
 * 3 type of query can be made
 * (1) Selection Query returning MyTableModel for the ease of JTable Entry
 * (2) Selection Query returning Vector formats for other use
 * (3) Updating Query (no returning value) ie insert, update or delete query
 *
 **/
public class DBInterface {
    Connection connection;  // Holds the connection to the database

    //     static String JDBCDRIVER = "com.mysql.jdbc.Driver";

    //     static String URLHEADER = "jdbc:mysql://";
    //     static String DB_IP;  // get from the globalsetting file
    //     static String DB_NAME = "/btrekdb";
    //     static String URL; // URL= URLHEADER + DB_IP + DB_NAME

    //     static String USERNAME = "root";
    //     static String PASSWD = "";


    //static String JDBCDRIVER = "org.firebirdsql.jdbc.FBDriver";
    static String JDBCDRIVER = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    //static String URLHEADER = "jdbc:firebirdsql:";
    static String URLHEADER = "jdbc:sqlserver://";
    static String DB_IP ;  // get from the globalsetting file
   // static String DB_IP ="192.168.1.5"; //remote sql database
    //static String PORTVALUE = "/3050:";
    static String PORTVALUE = ":1433;";
    public static String DB_NAME;
    public static String BUNDLE_DB_NAME;

    static String URL; // URL= URLHEADER + DB_IP + PORTVALUE + DB_NAME

    //static String USERNAME = "SYSDBA";
    //static String PASSWD = "masterkey";
//    static String USERNAME = "sa";
//    static String PASSWD = "apple2000";
    static String USERNAME = "sa";
    static String PASSWD = "1234";
   // static String PASSWD = "iinsql";
    
    //MSSQL Connection STring
    //static String MSSQLconnectionUrl = "jdbc:sqlserver://localhost:1433;" + 
    //"databaseName=BTREKML;user=sa;password=apple2000;";
    
     static final String SETUP_FILE_NAME = BTrek.applicationsetting();
//    static final String SETUP_FILE_NAME = BTrek.globalsetting();
  //  static final String SETUP_FILE_NAME = "setup/globalSetting.mrt";


    /** The constructor method uses the arguments to create db Connection */
    public DBInterface()
    throws ClassNotFoundException, SQLException, FileNotFoundException, IOException, Exception
    {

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
                    String GlobalVarName = "";
                    String GlobalVarValue = "";

					try{

						//System.out.println("\t"+newLine);
	                    StringTokenizer token = new StringTokenizer(newLine, "=");
		            GlobalVarName = token.nextToken();                    
	                    GlobalVarName = GlobalVarName.trim();
	                    
	                    //System.out.println(GlobalVarName+"|"+GlobalVarValue);
	
	                    if(GlobalVarName.equals("DataServer_local_IPaddress")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
	
	                        DB_IP = GlobalVarValue;
	                    }
	                    else if(GlobalVarName.equals("DataServer_local_Name")){
							GlobalVarValue = token.nextToken();
							GlobalVarValue = GlobalVarValue.trim();
	
	                        DB_NAME = GlobalVarValue;
	                    }
//	                    else if(GlobalVarName.equals("PRODLINE_IP")){
//							GlobalVarValue = token.nextToken();
//							GlobalVarValue = GlobalVarValue.trim();
//	
//	                        BTrek.setIPAddress(GlobalVarValue); //set IPAddress for the productionline
//	                        System.out.println("\nProdLine IPAddress: "+GlobalVarValue+"\n");
//	                    }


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

            //URL = URLHEADER + DB_IP + DB_NAME;
            URL= URLHEADER + DB_IP + PORTVALUE + "database=" + DB_NAME+";"+ "user=" + USERNAME+";" + "password=" + PASSWD;
          //   URL= URLHEADER + DB_IP + PORTVALUE + "database=ONLINEBTREKDB;"+ "user=" + USERNAME+";" + "password=" + PASSWD;
            br.close();

        }
        else {
            System.out.println("Setup file ["+SETUP_FILE_NAME+"] not found -- exit");
            System.exit(1);
        }

        // Look up the JDBC driver by class name.  When the class loads, it
        // automatically registers itself with the DriverManager used in
        // the next step.
        Class driver = Class.forName(JDBCDRIVER);

        //connection = null;
        System.out.println("Attempt to connect to database: "+URL);

        // Now use that driver to connect to the database

        Properties props = new Properties();
        props.setProperty("user",USERNAME);
        props.setProperty("password",PASSWD);
        props.setProperty("lc_ctype", "UTF-8");
        //props.setProperty("lc_ctype", "UNICODE_FSS");

        //JOptionPane.showMessageDialog(null, URL);
        connection = DriverManager.getConnection(URL);
        //connection = DriverManager.getConnection(URL, USERNAME, PASSWD);
        
        //Firebird Connection
       
        connection = DriverManager.getConnection(URL, props);
       
        //MSSQL Connection
       
        //connection = DriverManager.getConnection(MSSQLconnectionUrl);
        
        System.out.println("\n Connection Established: "+connection+"\n");
        SysLinkServer(DB_IP);
    }
    public void setdbname(String dbname){
          DB_NAME=dbname;
    }
    public String getdbname(){
         return DB_NAME;
    }
    public String getURL()
    {
        return URL;
    }
    public String getUser()
    {
        return USERNAME;
    }
    public String getPass()
    {
        return PASSWD;
    }
    public void SysLinkServer(String IPAdd){
        try
        {
           PreparedStatement psexelocal; 
           String exelocal ="EXEC sp_addlinkedserver @server = N'"+IPAdd+"',@srvproduct=N'SQL Server';  "+
                            "EXEC sp_addlinkedsrvlogin @useself='FALSE', @rmtsrvname='"+IPAdd+"', @rmtuser='sa',  @rmtpassword='1234'";
         //  psexelocal= BTrek.getDB().getPreStat(exelocal);
           psexelocal=connection.prepareStatement(exelocal);
           psexelocal.executeUpdate();
        }
       
        catch(Exception ex)
        {
           System.err.println(ex.getMessage()); 
        }
    }
    public String getLocalIP(){
        return DB_IP;
    }
    
    // Overloading constructor
    /** The constructor method uses the arguments to create db Connection */
    public DBInterface(boolean forBundleDB)
    throws ClassNotFoundException, SQLException, FileNotFoundException, IOException, Exception
    {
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
                    StringTokenizer token = new StringTokenizer(newLine, "=");
                    String GlobalVarName = token.nextToken();
                    String GlobalVarValue = token.nextToken();

                    GlobalVarName = GlobalVarName.trim();
                    GlobalVarValue = GlobalVarValue.trim();

                    //System.out.println(GlobalVarName+"|"+GlobalVarValue);

                    if(GlobalVarName.equals("DataServer_local_IPaddress")){
                       DB_IP = GlobalVarValue;
                    }
                    else if(GlobalVarName.equals("BUNDLEDB_NAME")){
                       // BUNDLE_DB_NAME = GlobalVarValue;
                        DB_NAME= GlobalVarValue;
                    }

                }

            }

            //URL = URLHEADER + DB_IP + DB_NAME;
           // URL= URLHEADER + DB_IP + PORTVALUE + BUNDLE_DB_NAME;
              URL= URLHEADER + DB_IP + PORTVALUE + "database=" + DB_NAME+";"+ "user=" + USERNAME+";" + "password=" + PASSWD;
            br.close();

        }
        else {
            System.out.println("Setup file ["+SETUP_FILE_NAME+"] not found -- exit");
            System.exit(1);
        }

        // Look up the JDBC driver by class name.  When the class loads, it
        // automatically registers itself with the DriverManager used in
        // the next step.
        Class driver = Class.forName(JDBCDRIVER);

        //connection = null;
        System.out.println("Attempt to connect to database: "+URL);

        // Now use that driver to connect to the database

        Properties props = new Properties();
        props.setProperty("user",USERNAME);
        props.setProperty("password",PASSWD);
        props.setProperty("lc_ctype", "UTF-8");
        //props.setProperty("lc_ctype", "UNICODE_FSS");

        //	connection = DriverManager.getConnection(URL, USERNAME, PASSWD);
        connection = DriverManager.getConnection(URL, props);
        System.out.println("\n Connection Established: "+connection+"\n");

    }


    // Overloading constructor
    /** The constructor method uses the arguments to create db Connection */
    public DBInterface(String driverClassName, String dbname,
                       String username, String password)
    throws ClassNotFoundException, SQLException, Exception
    {
        // Look up the JDBC driver by class name.  When the class loads, it
        // automatically registers itself with the DriverManager used in
        // the next step.
        Class driver = Class.forName(driverClassName);

        Properties props = new Properties();
        props.setProperty("user",USERNAME);
        props.setProperty("password",PASSWD);
        props.setProperty("lc_ctype", "UTF-8");
        //props.setProperty("lc_ctype", "UNICODE_FSS");


        //	connection = DriverManager.getConnection(URL, USERNAME, PASSWD);
        connection = DriverManager.getConnection(URL, props);

    }

    /**
     * This method takes a SQL query, passes it to the database, obtains the
     * results as a ResultSet, and returns a MyTableModel object that
     * holds the results in a form that the Swing JTable component can use.
     * Note: index column is added to the query result
     **/
    public MyTableModel queryToDisplayTable(String query)
    throws SQLException{
        return queryToDisplayTable(query , true);
    }

    public MyTableModel queryToDisplayTable(String query , boolean withIndex)
    throws SQLException{
        // If we've called close(), then we can't call this method
        if (connection == null)
            throw new IllegalStateException("Connection already closed.");

        // Create a Statement object that will be used to excecute the query.
        // The arguments specify that the returned ResultSet will be
        // scrollable, read-only, and insensitive to changes in the db.

        Statement statement =
            connection.createStatement();

        //----------- this will not let "select DISTINCT" work --------------
        //connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,
        //ResultSet.CONCUR_READ_ONLY);


        // Run the query, creating a ResultSet
        ResultSet r = statement.executeQuery(query);

        return convertRStoDTM(r, withIndex);
    }



    /**
     * This method takes a SQL query, passes it to the database, obtains the
     * results as a ResultSet, and returns the vector array of the data rows
     * Note: if there is more than one result columns, return as a vector of vectors
     *	     else return as a single vector
     **/
    public Vector queryToVector(String query)
    throws SQLException{
        // If we've called close(), then we can't call this method
        if (connection == null)
            throw new IllegalStateException("Connection already closed.");

        // Create a Statement object that will be used to excecute the query.
        // The arguments specify that the returned ResultSet will be
        // scrollable, read-only, and insensitive to changes in the db.
        Statement statement =
            connection.createStatement();

        //----------- this will not let "select DISTINCT" work --------------
        //connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,
        //			       ResultSet.CONCUR_READ_ONLY);


        // Run the query, creating a ResultSet
        ResultSet r = statement.executeQuery(query);

        return convertRStoVector(r);
    }

    /********
     * with index 
     ********/

    public Vector queryToVectorWithIndex(String query)
    throws SQLException{
        // If we've called close(), then we can't call this method
        if (connection == null)
            throw new IllegalStateException("Connection already closed.");

        // Create a Statement object that will be used to excecute the query.
        // The arguments specify that the returned ResultSet will be
        // scrollable, read-only, and insensitive to changes in the db.
        Statement statement =
            connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,
                                       ResultSet.CONCUR_READ_ONLY);
        // Run the query, creating a ResultSet
        ResultSet r = statement.executeQuery(query);

        return convertRStoVectorWithIndex(r);
    }


    /**
     * This method takes SQL query that update the database table
     * ie. insert, update, delete (SQL DML) and create (SQL DDL)
     **/
    public void queryToUpdateDB(String query)
    throws SQLException
    {
        // If we've called close(), then we can't call this method
        if (connection == null)
            throw new IllegalStateException("Connection already closed.");

        // Create a Statement object that will be used to excecute the query.
        Statement statement = connection.createStatement();
        // Run the query
        statement.executeUpdate(query);
    }

    /***
     * This method print out the metaData of the Table
     ***/

    public void printMetaData(String tableName)
    throws SQLException
    {
        // If we've called close(), then we can't call this method
        if (connection == null)
            throw new IllegalStateException("Connection already closed.");

        // Create a Statement object that will be used to excecute the query.
        // The arguments specify that the returned ResultSet will be
        // scrollable, read-only, and insensitive to changes in the db.
        Statement statement =
            connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,
                                       ResultSet.CONCUR_READ_ONLY);

        String query = "SELECT * FROM "+tableName;

        // Run the query, creating a ResultSet
        ResultSet r = statement.executeQuery(query);

        // Get metadata
        ResultSetMetaData rsmd = r.getMetaData();

        int cols = rsmd.getColumnCount();

        System.out.println(rsmd.getTableName(1)+
                           "\n-------------------");
        for(int i=1; i<=cols; i++){
            /*
            System.out.println("Column " + i);
            System.out.println("Name: " + rsmd.getColumnName(i));
            System.out.println("Table Name: " + rsmd.getTableName(i));
            System.out.println("Schema Name: " + rsmd.getSchemaName(i));
            System.out.println("Class: " + rsmd.getColumnClassName(i));
            System.out.println("Type: " + rsmd.getColumnType(i));
            System.out.println("Type Name: " + rsmd.getColumnTypeName(i));
            System.out.println("Auto Increment: " + rsmd.isAutoIncrement(i));
            System.out.println("Is nullable: ");
            switch (rsmd.isNullable(i)){
            case ResultSetMetaData.columnNoNulls:
            System.out.println("No Nulls");
            break;
            case ResultSetMetaData.columnNullable:
            System.out.println("Nullable");
            break;
            case ResultSetMetaData.columnNullableUnknown:
            System.out.println("Unknown");
            break;
            }
            System.out.println("");
            */

            System.out.println(ChkSize(rsmd.getColumnName(i))+"\t"+
                               rsmd.getColumnTypeName(i)+
                               AutoIncrement(rsmd.isAutoIncrement(i))+
                               Nullable(rsmd.isNullable(i)));

        }
        System.out.println();

    }
    private String ChkSize(String str){
        if(str.length() <=7)
            str = str+"\t";

        return str;
    }

    private String AutoIncrement(boolean b){
        if(b)
            return " (AutoIncrement)";

        return "";
    }

    private String Nullable(int i){
        switch (i){
        case ResultSetMetaData.columnNoNulls:
            return " (No Null)";
            //break;
        case ResultSetMetaData.columnNullable:
            return " (Nullable)";
            //break;
        case ResultSetMetaData.columnNullableUnknown:
            return "";
            //break;
        }

        return "";
    }



    /********************
     * This method takes in prepared SQL query format: SELECT * TABLE WHERE DATE=?
     * works for all SQL query as it is simply return sql prepared statement
     ********************/

    public PreparedStatement getPreStat (String query)
    throws SQLException{

        // If we've called close(), then we can't call this method
        if (connection == null)
            throw new IllegalStateException("Connection already closed.");

        PreparedStatement statement = connection.prepareStatement(query);
        return statement;
    }

    /**
     * This method takes a prepared SQL statment, execute, passes it to the database,
     * obtains the
     * results as a ResultSet, and returns a MyTableModel object that
     * holds the results in a form that the Swing JTable component can use.
     * Note: index column is added to the query result
     **/

    public MyTableModel preQueryToDisplayTable(PreparedStatement ps)
    throws SQLException{
        return preQueryToDisplayTable(ps, true);
    }

    public MyTableModel preQueryToDisplayTable(PreparedStatement ps, boolean withIndex)
    throws SQLException{
        // Run the query, creating a ResultSet
        ResultSet r = ps.executeQuery();
        return convertRStoDTM(r, withIndex);
    }

    /**
     * This method takes a prepared SQL statement that update the database table
     * ie. insert, update, delete (SQL DML) and create (SQL DDL)
     **/

    public void preQueryToUpdateDB(PreparedStatement ps)
    throws SQLException{

        // Run the query, creating a ResultSet
        ps.executeUpdate();
    }


    /**
     * This method takes a prepared SQL statement , passes it to the database, obtains the
     * results as a ResultSet, and returns the vector array of the data rows
     * Note: if there is more than one result columns, return as a vector of vectors
     *		 else return as a single vector
     **/
    public Vector preQueryToVector(PreparedStatement ps)
    throws SQLException{
        // Run the query, creating a ResultSet
        ResultSet r = ps.executeQuery();
        return convertRStoVector(r);
    }

    public Vector preQueryToVectorWithIndex(PreparedStatement ps)
    throws SQLException{
        // Run the query, creating a ResultSet
        ResultSet r = ps.executeQuery();
        return convertRStoVectorWithIndex(r);
    }



    /**
     * Call this method when done with the factory to close the DB connection
     **/
    public void close() {
       

        try { 
            connection.close(); 
             System.out.println("\n Connection Close: "+connection+"\n");
        } // Try to close the connection
        catch (Exception e) {
            System.err.println("connection close error "+e);
        }      // Do nothing on error At least we tried.
        connection = null;

    }

    /** Automatically close the connection when we're garbage collected */
    protected void finalize() { close(); }


    /*****************************
     *  convert ResultSet to MyTableModel for JTable display
     ****************************/
    private MyTableModel convertRStoDTM (ResultSet r)
    throws SQLException{
        return convertRStoDTM (r, true);
    }

    private MyTableModel convertRStoDTM (ResultSet r, boolean withIndex)
    throws SQLException{
        // Create and return a MyTableModel for the ResultSet
        ResultSetMetaData metaData = r.getMetaData();

        int numberOfColumns =  metaData.getColumnCount();


        Vector columnNames = new Vector();

        if (withIndex) {
            for(int j = 0; j <= numberOfColumns; j++) {
                if(j == 0)
                    columnNames.addElement("No."); //Empty columnName
                else
                    columnNames.addElement(metaData.getColumnLabel(j));
            }
        }
        else{
            //System.out.println("Without Index!");
            for(int j = 1; j <= numberOfColumns; j++) {
                columnNames.addElement(metaData.getColumnLabel(j));
            }
        }

        // Get all rows.
        Vector rows = new Vector();

        try {

            int index_cnt = 1;
            while (r.next()) {
                Vector newRow = new Vector();

                if(withIndex){
                    for (int i = 0; i <= numberOfColumns; i++) {
                        if(i == 0){
                            newRow.addElement(new Integer(index_cnt));
                            index_cnt++;
                        }
                        else{
                            newRow.addElement(r.getObject(i));
                        }
                    }
                }
                else{
                    for (int i = 1; i <= numberOfColumns; i++) {
                        newRow.addElement(r.getObject(i));
                    }
                }
                rows.addElement(newRow);
            }

        } catch(SQLException ex){
            throw ex;
        } catch(Exception ex2) {
            System.out.println(ex2);
        }

        //System.out.println("\n**********\n"+rows+"\n**********\n");

        MyTableModel newTableModel = new MyTableModel(rows, columnNames);
        return newTableModel;
    }

    /*****************************
     *  convert ResultSet to Vector (raw data from database)
     ****************************/
    private Vector convertRStoVector(ResultSet r)
    throws SQLException
    {
        Vector rows = new Vector();


        try{
            // Create and return a MyTableModel for the ResultSet
            ResultSetMetaData metaData = r.getMetaData();

            int numberOfColumns =  metaData.getColumnCount();


            // Get all rows.
            int index_cnt = 1;
            while (r.next()) {
                Vector newRow = new Vector();

                if(numberOfColumns == 1){
                    rows.addElement(r.getObject(1));
                }
                else {
                    for (int i = 1; i <= numberOfColumns; i++) {
                        newRow.addElement(r.getObject(i));
                    }
                    rows.addElement(newRow);
                }
            }

        } catch(SQLException ex){
            throw ex;
        } catch(Exception ex2) {
            System.out.println(ex2);
        }


        return rows;
    }

    /*****************************
     *  convert ResultSet to Vector (with index)
     ****************************/

    private Vector convertRStoVectorWithIndex(ResultSet r)
    throws SQLException
    {

        Vector rows = new Vector();

        try{

            // Create and return a MyTableModel for the ResultSet
            ResultSetMetaData metaData = r.getMetaData();

            int numberOfColumns =  metaData.getColumnCount();


            // Get all rows.
            int index_cnt = 1;
            while (r.next()) {
                Vector newRow = new Vector();
                for (int i = 0; i <= numberOfColumns; i++) {
                    if(i == 0){
                        newRow.addElement(new Integer(index_cnt));
                        index_cnt++;
                    }
                    else{
                        newRow.addElement(r.getObject(i));
                    }
                }
                rows.addElement(newRow);

            }

        } catch(SQLException ex){
            throw ex;
        } catch(Exception ex2){
            System.out.println(ex2);
        }

        return rows;
    }

    /**************************************
     * Special utililty function for database
     * to print out the description of all
     * the data tables in the Smart MRT
     **************************************/

    public void printAllTablesDesc(){
        String [] tableNames = {
                                   "MAIN",
                                   "MACHINE",
                                   "COLOR",
                                   "SIZE",
                                   "DESIGN",
                                   "OPERATION",
                                   "DESIGNSEQ",
                                   "STATIONASSIGN",
                                   "STATION",
                                   "EMP",
                                   "SKILLPAY",
                                   "PAYCAT",
                                   "WORKSHIFT",
                                   "OFFDAY",
                                   "SKILLPAY",
                                   "EMPLOGIN",
                                   "PO",
                                   "MO",
                                   "POITEM",
                                   "PRODUCTION",
                                   "BUNDLE",
                                   "BUNDLESEQ",
                                   "GENERALREJECT",
                                   "OPERATIONREWORK",
                                   "DEFECTENTRY",
                                   "REJECTENTRY",
                                   "REWORKENTRY"
                               };

        try {
            for (int i = 0; i < tableNames.length; i++){
                printMetaData(tableNames[i]);
            }
        } catch (Exception e){
            System.out.println(e);
        }
    }
}
