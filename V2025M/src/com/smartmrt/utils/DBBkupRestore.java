/*********************************************************
 * Created by Singapore Machinery
 * Date: June 17, 2005
 *
 * Module that backup/restore Database
 *********************************************************/
package com.smartmrt.utils;

import java.util.Date;
import java.text.SimpleDateFormat;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;  //import all the JDBC classes
import java.sql.PreparedStatement;
import java.io.*;
import java.util.*;
import javax.swing.border.*;
import javax.swing.event.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.ButtonBarFactory;
import com.smartmrt.utils.*;
import com.smartmrt.BTrek;
import java.net.InetAddress;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;


public class DBBkupRestore {
    /***
     * backup  components
     ***/
    final static int DISPLAY_TIME = 1000;
    static JFrame displayFrame = null;
    static JLabel displayL;

    static javax.swing.Timer bkDisplayTimer;
    static Process bkprocess1;
    static Process bkprocess2;
    static String bkcommandLine1;
    static String bkcommandLine2;
    static public boolean bkupInProcessFlag = false;
    /***
     * restore components
     ***/
    static JFrame restoreFrame;
    static JList restoreList;
    static JTextField restoreDir;
    static JTextField restoreFile;
    static JTextField restoreBundleFile;
    static JCheckBox backupChkB;
    static JButton browseButton;
    static JButton restoreButton;
    static JScrollPane restoreSclPane;
    static String bkupFile;
    static javax.swing.Timer bkHoldTimer, rsDisplayTimer;
    static Process rsprocess, rsprocess2;
    static String rscommandLine, rscommandLine2;
    static String rsDBName, rsDBName2;
    static String BTrekDB_NAME,BTrekDBName_Master;
    static int stepCnt = 0;
    static String localPCIP,localPCName;
    
    public static void openDisplayFrame(){
        displayFrame.setVisible(true);
        displayFrame.toFront();
    }

    public static void closeDisplayFrame(){
        displayFrame.setVisible(false);
    }

    public static void setDisplayText(String displayTxt){
        displayL.setText(displayTxt);
        displayFrame.pack();
    }

    public static void createDisplayFrame(){
        try{
            displayFrame = new JFrame(BTrek.getRBString("DBBR_Restore_Bkup"));
            displayFrame.setUndecorated(true);

            displayL = new JLabel("");

            FormLayout layout = new FormLayout("10dlu, 180dlu, 180dlu,10dlu, 180dlu,",
                                                 " 10dlu,50dlu,"+
                                               "10dlu, P, 10dlu");

            PanelBuilder builder = new PanelBuilder(layout);
            CellConstraints cc = new CellConstraints();

            builder.add(displayL, cc.xy(3,2));
            displayL.setFont(displayL.getFont ().deriveFont (15.0f));
            JPanel mainPanel = new JPanel(new BorderLayout()){
                                   public void paintComponent(Graphics g){
                                       Graphics2D g2 = (Graphics2D)g;
                                       int width = getWidth();
                                       int height = getHeight();

                                       Paint gradientBG = new GradientPaint(0, 0, Color.MAGENTA,
                                                                            width, height, new Color(220,215,200));
                                       g2.setPaint(gradientBG);
                                       g2.fillRect(0, 0, width, height);
                                       super.paintComponent(g);
                                   }
                               };
            mainPanel.setBorder(new LineBorder(Color.BLACK));
            builder.getPanel().setOpaque(false);  // we promise to paint the entire background
            mainPanel.setOpaque(false);  // we promise to paint the entire background
            mainPanel.add(builder.getPanel(), BorderLayout.CENTER);

            Container contentPane = displayFrame.getContentPane();
            contentPane.add(mainPanel, BorderLayout.CENTER);
            displayFrame.pack();

            int frameWidth = displayFrame.getWidth();
            int frameHeight = displayFrame.getHeight();

            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int startX = (screenSize.width - frameWidth)/2;
            int startY = (screenSize.height - frameHeight)/2;
            displayFrame.setBounds(startX, startY, frameWidth, frameHeight);
            displayFrame.setAlwaysOnTop(true);
        } catch (Exception ex){
            System.err.println(ex);
        }
    }

//static final String  SETUP_FILE_NAME = BTrek.globalsetting();

static final String  SETUP_FILE_NAME = BTrek.applicationsetting();

public static String DB_NAME,MasterDB,MASTERDB_IP ,DB_IP,db_namestring;;

    public static void DBBkup(){
        //read the global setting file to initialise the database IP address
        showFrame();
        File setupFile = new File(SETUP_FILE_NAME);
        String newLine = new String();
        if(setupFile.exists()){
         try {
             FileReader   fr = new FileReader(setupFile);
            
             BufferedReader br = new BufferedReader(fr);
                try {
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
                        try
                        {      
                          //System.out.println("\t"+newLine);
                            StringTokenizer token = new StringTokenizer(newLine, "=");
                            GlobalVarName = token.nextToken();                    
                            GlobalVarName = GlobalVarName.trim(); 
                            if(GlobalVarName.equals("DataServer_local_Name")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();

                                DB_NAME = GlobalVarValue;
                            }
                            if(GlobalVarName.equals("DataServer_Master_Name")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();

                                MasterDB = GlobalVarValue;
                            }
                            if(GlobalVarName.equals("DataServer_Master_IPaddress")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();

                                MASTERDB_IP = GlobalVarValue;
                            }
                        } 
                        catch (Exception exToken)
                        {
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
                }  br.close(); 
                } catch (IOException ex) {
                    Logger.getLogger(DBBkupRestore.class.getName()).log(Level.SEVERE, null, ex);
                }
           
            } catch (FileNotFoundException ex) {
                Logger.getLogger(DBBkupRestore.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        SimpleDateFormat DateTimeFormatter = new SimpleDateFormat();

        String fileFormat = "yyyyMMddHHmmss";

        DateTimeFormatter.applyPattern(fileFormat);
        String bkupFile = BTrek.getDBBkUpPath();
        
        
        int month,yyyy;
        GregorianCalendar date = new GregorianCalendar();      
        month = date.get(Calendar.MONTH);
        yyyy = date.get(Calendar.YEAR);
        month = month+1;
        String monthstr = String.valueOf(month);
        if(monthstr.length()<2)
            monthstr="0"+monthstr;
        System.out.println("Current month is  " + monthstr + ","+yyyy);
         File dir=new File(bkupFile);
         if (!dir.exists())
         {
            dir.mkdir();
         } 
         File dir1=new File(bkupFile+"M_"+yyyy+monthstr);
         if (!dir1.exists())
         {
            dir1.mkdir();
         }
       //String[] list = dir.list();
         
         
        File[] foundFiles = dir.listFiles(new FilenameFilter() {
        public boolean accept(File dir2, String name) {
            return name.startsWith("M_");
             }
         });
        
//        for (File file : foundFiles) {
//            if(foundFiles.length > 3){
//                File[] secondFile = file.listFiles();
//                for(int i=0; i < secondFile.length; i++)
//                    secondFile[i].delete();
//               foundFiles[0].delete();
//               break;
//            }
//          //  System.out.println("getName: "+file);
//        } 
        
         bkupFile = bkupFile+"M_"+yyyy+monthstr;
        
        //check if the backup path is valid
        //if not, display error message and quit restore
        System.out.println("BackupDir: "+bkupFile);
        File bkdir = new File(bkupFile);

        if(!bkdir.exists()){
            JOptionPane.showMessageDialog(null, BTrek.getRBString("DBBR_DirNotExist"), BTrek.getRBString("Message"), 1);
            return;
        }
        //System.out.println("Path: "+bkupFile);

        if(!((bkupFile.endsWith("\\")) || (bkupFile.endsWith("/")) )){

            bkupFile = bkupFile + "/";
            //System.out.println("Path: (inside) / "+bkupFile);
        }
        String BackupDate = DateTimeFormatter.format(new Date(System.currentTimeMillis()));
        String ExecCreateDisk = " EXEC sp_addumpdevice 'disk', '"+DB_NAME+"_"+BackupDate+"', '"+bkupFile+""+DB_NAME+"_"+BackupDate+".bak'   ";
        String ExecBackupBTREKML = " BACKUP DATABASE "+DB_NAME+" TO DISK = '"+bkupFile+""+DB_NAME+"_"+BackupDate+".bak'  WITH INIT ";
        
        String ExecCreateDisk_Master = " EXEC sp_addumpdevice 'disk', '"+MasterDB+"_"+BackupDate+"', '"+bkupFile+""+MasterDB+"_"+BackupDate+".bak'   ";
        String ExecBackupBTREKML_Master = " BACKUP DATABASE "+MasterDB+" TO DISK = '"+bkupFile+""+MasterDB+"_"+BackupDate+".bak'   WITH INIT ";
        
        PreparedStatement psExecBackupBTREKML;
        PreparedStatement psExecBackupBTREKML_Master;   
        
        try
        {            
            psExecBackupBTREKML = BTrek.getDB().getPreStat(ExecBackupBTREKML);
            psExecBackupBTREKML_Master = BTrek.getMasterDB().getPreStat(ExecBackupBTREKML_Master);
            try {
                BTrek.getDB().preQueryToUpdateDB(psExecBackupBTREKML);
            } catch (SQLException ex) {
                Logger.getLogger(DBBkupRestore.class.getName()).log(Level.SEVERE, null, ex);
            }  

           if(MASTERDB_IP.equals(BTrek.getInetAddress()) ||MASTERDB_IP.equals("127.0.0.1") || MASTERDB_IP.toUpperCase().equals(BTrek.getHostName().toUpperCase()) || MASTERDB_IP.toLowerCase().equals("localhost")){
              try {
                BTrek.getMasterDB().preQueryToUpdateDB(psExecBackupBTREKML_Master);
              } catch (SQLException ex) {
                Logger.getLogger(DBBkupRestore.class.getName()).log(Level.SEVERE, null, ex);
              }
           }
        }
        catch (SQLException sqle)
        {
            try{
                String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
            } catch (Exception ex){
                JOptionPane.showMessageDialog(null,sqle.getErrorCode()+"\n"+sqle, BTrek.getRBString("Message"), 1);
            }
        }

        try
        {
            if(displayFrame == null){
                createDisplayFrame();
            }

            bkDisplayTimer = new javax.swing.Timer(DISPLAY_TIME, new ActionListener() {
               public void actionPerformed(ActionEvent evt) {
                   try
                   {
                       //System.out.println("Executing commandLine");
                       bkupInProcessFlag = true;
                       bkupInProcessFlag = false;

                       bkDisplayTimer.stop();
                       closeDisplayFrame();
 
                   } 
                   catch (Exception ex)
                   {
                       bkDisplayTimer.stop();
                       closeDisplayFrame();
                       System.err.println(ex);
                   }
               }
            });
            setDisplayText(BTrek.getRBString("DBBR_BackupWait"));
            openDisplayFrame();

            bkDisplayTimer.start();
        } 
        catch (Exception ex)
        {
            System.err.println(ex);
        }
        closeDisplayFrame();
    }
    private static void showFrame(){
        createDisplayFrame();
        setDisplayText(BTrek.getRBString("DBBR_BackupWait"));
        openDisplayFrame();
    }
    

    public static void DBRestore(){
        if(restoreFrame == null){
            createRestoreFrame();
        }
        //show the frame
        displayRestoreFrame();
    }

    private static void createRestoreFrame(){
        restoreFrame = new JFrame(BTrek.getRBString("DBBR_RestoreFrameTitle"));
        restoreFrame.setResizable(false);

        restoreList = new JList();
        restoreDir = new JTextField();
        restoreFile = new JTextField();

        backupChkB = new JCheckBox(BTrek.getRBString("DBBR_BkupBeforeRestore"));
        browseButton = new JButton(BTrek.getRBString("BrowseButton"));
        restoreButton = new JButton(BTrek.getRBString("RestoreButton"));

        //default appearance
        restoreFile.setEditable(true);
        restoreDir.setEditable(false);
        backupChkB.setSelected(true);

        browseButton.addActionListener(new ActionListener() {
                                           public void actionPerformed(ActionEvent evt) {
                                               openFileChooser();
                                           }
                                       });
        restoreButton.addActionListener(new ActionListener() {
                                            public void actionPerformed(ActionEvent evt) {
                                                restoreFrame.setAlwaysOnTop(false);
                                                restoreActivate();
                                            }
                                        });

        restoreList.addListSelectionListener(new ListSelectionListener() {
                        
                            public void valueChanged(ListSelectionEvent le){
                                int selectedRow;

                                if(le.getValueIsAdjusting()) {
                                    //System.out.println("values is changing");
                                    return;
                                }
                                else
                                {
                                    if(restoreList.getSelectedIndex() >=0){
                                    // if(browseButton1)

                                        //  textField.setEditable(true);
                                    //}
                                   
                                        String btrekDB = restoreList.getSelectedValue().toString().trim();
                                        restoreFile.setText(btrekDB);
                                    
                                   
                                        String btrekDB1 = restoreList.getSelectedValue().toString().trim();
                                      //  restoreFile1.setText(btrekDB1);
                                   
                                    //restoreBundleFile.setText("BUNDLE"+btrekDB.substring(7));
                                    }
                                }
                                }
                        });
        restoreSclPane = new JScrollPane(restoreList);

        FormLayout restoreFL = new FormLayout("5dlu, 200dlu, 6dlu, 150dlu, 3dlu, P, 5dlu",
                                              "5dlu,P,0dlu,P,1dlu,"+ //BackupDir
                                              "P,0dlu,P,2dlu,P,5dlu,"+    //BackupFile
                                              "P,F:80dlu:G,P,5dlu");	  //RestoreMsg & Button

        PanelBuilder restoreBuilder = new PanelBuilder(restoreFL);
        CellConstraints cc = new CellConstraints();

        //left components
        restoreBuilder.addSeparator(BTrek.getRBString("DBBR_BackupFileList"), cc.xy(2, 2));
        restoreBuilder.add(restoreSclPane, cc.xywh(2,4,1,11));

        restoreBuilder.addLabel(BTrek.getRBString("DBBR_BackupDir"), cc.xy(4,2));
        restoreBuilder.add(restoreDir, cc.xy(4,4));

        restoreBuilder.addLabel(BTrek.getRBString("DBBR_BackupFile"), cc.xy(4,6));
        restoreBuilder.add(restoreFile, cc.xy(4,8));
        restoreBuilder.add(browseButton, cc.xy(6,8));
        restoreBuilder.add(backupChkB, cc.xywh(4,12,3,1));

        restoreBuilder.add(ButtonBarFactory.buildRightAlignedBar(restoreButton), cc.xywh(4,14,3,1));

        restoreFrame.getContentPane().add(restoreBuilder.getPanel(), BorderLayout.CENTER);
        restoreFrame.pack();

        int frameWidth = restoreFrame.getWidth();
        int frameHeight = restoreFrame.getHeight();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int startX = (screenSize.width - frameWidth)/2;
        int startY = (screenSize.height - frameHeight)/2;
        restoreFrame.setBounds(startX, startY,
                               frameWidth,
                               frameHeight);

        //set the backup directory to the default path
        restoreDir.setText(BTrek.getDBBkUpPath());
    }

    private static void displayRestoreFrame(){
        try
        {
            restoreFrame.setIconImage(ImageIO.read(restoreFrame.getClass().getResource("/com/smartmrt/smartMRT.png")));
        } 
        catch (IOException ex)
        {
            Logger.getLogger(DBBkupRestore.class.getName()).log(Level.SEVERE, null, ex);
        }
        //check if the backup directory is valid
        File bkupDir = new File(restoreDir.getText());
       
        String [] bkupList;

        if(bkupDir.exists()){
            if(bkupDir.isDirectory()){
                BkUpFilter bkupDBFilter = new BkUpFilter();
                bkupList = bkupDir.list();                 
                restoreList.setListData(bkupList);
            }
            else{ //quit, if it is not a directory
                restoreDir.setText("");
                restoreFile.setText("");
            }
        }
        else{ //not valid backup Directory
            restoreDir.setText("");
            restoreFile.setText("");
        }
        //if backup directory is valid, check if the restore file exists
        restoreFrame.setVisible(true);
        restoreFrame.setAlwaysOnTop(true);
    }


private static void restoreActivate(){
        String bkupDir = restoreDir.getText();
        if(!((bkupDir.endsWith("\\")) ||
                (bkupDir.endsWith("/")) )){

            bkupDir = bkupDir+"\\";
        }
        File rsFile = new File(bkupDir + restoreFile.getText());
        
        
//      //seema
//        String fName= restoreFile.getText();
//        String[] split = fName.split("_");
//        String str1=split[0].trim();
//        String str2=split[1].trim();
//        db_namestring=str1+"_"+str2;
//        
//        //seema
        String db_datestring="";
//        db_datestring=split[2].substring(0, 14).trim();
//        StringTokenizer token = new StringTokenizer(rsFile.getName(), ".");   
        
        
        
        
        
       // int c = token.countTokens();
       // String s=token.nextToken("_");
        
        
        
//        db_namestring = token.nextToken();
//        db_namestring = db_namestring.trim(); 
//        if(db_namestring.equals(db_namestring))
//        {
            try{
                
                //seema
            String fName= restoreFile.getText();
            String[] split = fName.split("_");
            String str1=split[0].trim();
            String str2=split[1].trim();
            db_namestring=str1+"_"+str2;

            //seema
    //        String db_datestring="";
            db_datestring=split[2].substring(0, 14).trim();
            StringTokenizer token = new StringTokenizer(rsFile.getName(), ".");   
                
//                db_datestring=token.nextToken();
//                db_datestring=db_datestring.trim();
            }catch(Exception ex){
                JOptionPane.showMessageDialog(restoreFrame, BTrek.getRBString("ErrInvalidFileExt"), BTrek.getRBString("Message"), 1);return;
            
            }
      //  }
        System.out.println("GlobalVarName " + db_namestring+","+db_datestring);
        
        System.out.println("Backup Files: \n"+rsFile);
        System.out.println("Backup Files: \n"+rsFile.getName());
        System.out.println("Backup Files: \n"+bkupDir + restoreFile.getText()+"\n"+bkupDir +db_namestring+"_"+db_datestring+".bak");
        
        rsDBName = bkupDir +"ONLINE_LOCALDB"+"_"+db_datestring+".bak";
        rsDBName2 = bkupDir +"ONLINE_GLOBALDB"+"_"+db_datestring+".bak";
        
         if(!rsFile.getName().endsWith(".bak"))
         {
            JOptionPane.showMessageDialog(restoreFrame, BTrek.getRBString("ErrInvalidFileExt"), BTrek.getRBString("Message"), 1);return;}
             
         else if(!rsFile.exists()) 
         {            
            JOptionPane.showMessageDialog(restoreFrame, BTrek.getRBString("DBBR_ErrBkUpFileExist"), BTrek.getRBString("Message"), 1);
            return;
         }
        String confirmTxt = BTrek.getRBString("ClsAfterRestore")+"\n"+BTrek.getRBString("ToContinue");
        String confirmTitle = BTrek.getRBString("RestoreTitle");

        int optionType = JOptionPane.YES_NO_OPTION; 
        int msgType = JOptionPane.WARNING_MESSAGE;

        int selectedValue = JOptionPane.showConfirmDialog(null, confirmTxt, confirmTitle,optionType, msgType);
    
        if(selectedValue == 0){
        //successful check of valid entry - close the restore input frame and start the restoring process
        restoreFrame.setVisible(false);

        //back the current database if selected before restoring
        if(backupChkB.isSelected()){
            bkupInProcessFlag = true;

            DBBkup();

            bkHoldTimer = new javax.swing.Timer(DISPLAY_TIME, new ActionListener() {
                    public void actionPerformed(ActionEvent evt){
                        if(!bkupInProcessFlag){
                            //check back another DISPLAY_TIME till the backup finish before starting the actual restore
                            actualRestore(rsDBName,rsDBName2);
                            bkHoldTimer.stop();
                        }
                    }
                });

            bkHoldTimer.start();
        }
        else{
            actualRestore(rsDBName,rsDBName2);
        }

    }else{
        closeDisplayFrame();
    }
    }

    private static void actualRestore(String BTrekDBName,String BTrekDBName_mst)
    {
        //JOptionPane.showMessageDialog(restoreFrame, "Start to restore!");
        File setupFile = new File(SETUP_FILE_NAME);
        String newLine = new String();
        
        if(setupFile.exists())
        {
         try 
         {
            FileReader   fr = new FileReader(setupFile);
            
            BufferedReader br = new BufferedReader(fr);
            try 
            {
                while ((newLine = br.readLine()) != null) 
                {
                    //System.out.println(newLine);
                    if(newLine.trim().equals("")){
                        //System.out.println("\tEmpty line");
                    }
                    else if(newLine.charAt(0) == '/'){
                        //System.out.println("\tIgnore Comment Line");
                    }
                    else
                    {
                        String GlobalVarName = "";
                        String GlobalVarValue = "";

                        try
                        {	
                            //System.out.println("\t"+newLine);
                            StringTokenizer token = new StringTokenizer(newLine, "=");
                            GlobalVarName = token.nextToken();                    
                            GlobalVarName = GlobalVarName.trim(); 
                            if(GlobalVarName.equals("DataServer_local_Name"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();

                                DB_NAME = GlobalVarValue;
                            }
                            if(GlobalVarName.equals("DataServer_Master_Name"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();

                                MasterDB = GlobalVarValue;
                            }
                            if(GlobalVarName.equals("DataServer_local_IPaddress"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();

                                DB_IP = GlobalVarValue;
                            }
                            if(GlobalVarName.equals("DataServer_Master_IPaddress"))
                            {
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();

                                MASTERDB_IP = GlobalVarValue;
                            }
                        }
                        catch (Exception exToken)
                        {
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
            } 
            catch (IOException ex) 
            {
                Logger.getLogger(DBBkupRestore.class.getName()).log(Level.SEVERE, null, ex);
            }
         }
         catch (FileNotFoundException ex)
         {
                Logger.getLogger(DBBkupRestore.class.getName()).log(Level.SEVERE, null, ex);
         }
        }
        
        try
        {
            localPCIP= InetAddress.getLocalHost().getHostAddress().toString();
            localPCName= InetAddress.getLocalHost().getHostName().toString();
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
        }
        BTrekDB_NAME = BTrekDBName;
        BTrekDBName_Master=BTrekDBName_mst;
        
        
        if(MASTERDB_IP.equals(localPCIP) || MASTERDB_IP.equals("127.0.0.1") || MASTERDB_IP.toUpperCase().equals(localPCName.toUpperCase()) || MASTERDB_IP.toLowerCase().equals("localhost"))
            JOptionPane.showMessageDialog(null,BTrekDB_NAME+"\n"+BTrekDBName_Master, BTrek.getRBString("Message"), 1);
        else
            JOptionPane.showMessageDialog(null,BTrekDB_NAME, BTrek.getRBString("Message"), 1);
        
        //create the displayFrame
        try
        {
          if(displayFrame == null)
          {
              createDisplayFrame();
          }
          rsDisplayTimer = new javax.swing.Timer(DISPLAY_TIME, new ActionListener()
          {
                
              String ExecRestoreBTREKML = "Alter Database "+DB_NAME+" SET Single_User With ROLLBACK IMMEDIATE "+
                                          " RESTORE DATABASE "+DB_NAME+" FROM DISK = '"+BTrekDB_NAME+"' "+
                                          " WITH REPLACE, RECOVERY ; "+
                                          " Alter Database "+DB_NAME+" SET Multi_User With ROLLBACK IMMEDIATE ";

              String ExecRestoreBTREKML_Master = "Alter Database "+MasterDB+" SET Single_User With ROLLBACK IMMEDIATE "+

                                          " RESTORE DATABASE "+MasterDB+" FROM DISK = '"+BTrekDBName_Master+"' "+
                                          " WITH REPLACE, RECOVERY ; "+
                                          " Alter Database "+MasterDB+" SET Multi_User With ROLLBACK IMMEDIATE  ";

              PreparedStatement psExecRestoreBTREKML_Master;
              PreparedStatement psExecRestoreBTREKML;
              public void actionPerformed(ActionEvent evt)
              {
                      
                try
                {
                   Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                   Connection con =DriverManager.getConnection("jdbc:sqlserver://"+DB_IP+
                   ":1433;database=RestoreDB;user=sa;password=1234;");
                   psExecRestoreBTREKML=con.prepareStatement(ExecRestoreBTREKML); 

                   Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                   Connection conn =DriverManager.getConnection("jdbc:sqlserver://"+MASTERDB_IP+
                   ":1433;database=RestoreDB;user=sa;password=1234;");
                   psExecRestoreBTREKML_Master=con.prepareStatement(ExecRestoreBTREKML_Master); 

                   if(stepCnt == 0){
                       /**** need to make sure all connection to the database is shutdown***/
                       setDisplayText(BTrek.getRBString("DBBR_TerminateMsg"));
                       System.out.println(BTrek.getRBString("DBBR_TerminateMsg"));
                   }
                   else if(stepCnt == 5){
                       //force to display one more time - as the refresh doesn't work yet
                       setDisplayText(BTrek.getRBString("DBBR_RestoringNow"));
                   }
                   // provide 5 sec delay for all other connection to close before start to restore
                   else if(stepCnt == 6)
                   {
                       //shut down my own database connection
                        BTrek.close_DB_Access();
                        setDisplayText(BTrek.getRBString("DBBR_RestoringNow"));
                        System.out.println(BTrek.getRBString("DBBR_RestoringNow"));       
                        try
                        {
                           psExecRestoreBTREKML.executeUpdate();//}
                           if(MASTERDB_IP.equals(BTrek.getInetAddress()) ||MASTERDB_IP.equals("127.0.0.1") || MASTERDB_IP.toUpperCase().equals(BTrek.getHostName().toUpperCase()) || MASTERDB_IP.toLowerCase().equals("localhost")){
                          // if(MASTERDB_IP.equals(localPCIP) || MASTERDB_IP.toUpperCase().equals(localPCName.toUpperCase()) || MASTERDB_IP.toLowerCase().equals("localhost"))
                                psExecRestoreBTREKML_Master.executeUpdate();//}
                                System.out.print("Restore is successful");
                           }
                        } 
                        catch (SQLException sqle)
                        {
                            System.err.println(sqle);
                            String errorCode = "SQL"+String.valueOf(sqle.getErrorCode());
                            JOptionPane.showMessageDialog(null,BTrek.getRBString(errorCode), BTrek.getRBString("Message"), 1);
                        }
                        rsprocess.waitFor();
                        rsDisplayTimer.stop();
                        closeDisplayFrame();
                        JOptionPane.showMessageDialog(null, BTrek.getRBString("DBBR_ShutDown"), BTrek.getRBString("Message"), 1);
                        BTrek.selfTerminate();
                    }
                       stepCnt++;
                   } 
                   catch (Exception ex)
                   {
                       rsDisplayTimer.stop();
                       closeDisplayFrame();
                       System.err.println(ex);
                       JOptionPane.showMessageDialog(null, BTrek.getRBString("DBBR_ShutDown"), BTrek.getRBString("Message"), 1);
                       BTrek.gettcpclient().sendData("closeserver!");
                       System.exit(1);
                   }
               }
          });

          stepCnt = 0;
          setDisplayText(BTrek.getRBString("DBBR_PrepareRestore"));
          openDisplayFrame();
          rsDisplayTimer.start();
        } 
        catch (Exception ex)
        {
            System.err.println(ex);
        }
    }


    private static void openFileChooser()
    {
        JFileChooser fc = new JFileChooser(restoreDir.getText());

        int returnVal = fc.showDialog(restoreFrame,BTrek.getRBString("DBBR_Choose"));

        if (returnVal == JFileChooser.APPROVE_OPTION)
        {
            File cfile = fc.getSelectedFile();
            File cdir = fc.getCurrentDirectory();
            String selFileName = cfile.getName();
           
            restoreFile.setText(selFileName);
            restoreDir.setText(cdir.getAbsolutePath());
            displayRestoreFrame();
        }
        else
        {
            //System.out.println("Buyer cancelled by user.");
        }
    }
}
