

package com.smartmrt.connection.client;




import com.smartmrt.BTrek;
import com.smartmrt.utils.DBBkupRestore;
import java.io.*;
import java.awt.event.*;
import com.smartmrt.main.database.*;
import java.net.*;
import java.awt.BorderLayout;
import java.awt.Color;
//import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.InetAddress;
import java.net.Socket;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;

public class tcpClient extends JFrame implements  ActionListener {
   private int port;
 //  InetAddress address = InetAddress.getLocalHost(); 
   JFrame tcpclientframe;
  // String server = "";//InetAddress.getLocalHost().toString();
   Socket socket = null;
   ServerSocket server_socket;
   public BufferedReader input;
   PrintWriter output;
   //ObjectOutputStream output;
   int ERROR = 1, iii = 0, numEntries = 0, fileLength = 0;
   Container c ;
   JTextArea display ;
   JButton clear , status, refresh, add, update, delete, exit,connect;
   JPanel buttonPanel, textPanel, deckPanel,
            displayPanel, listPanel, addCard, updateCard, deleteCard,
            findCard  ;
   tcpClientSocket clientsocket;
   //private  CardLayout cardManager ;
   //private  BorderLayout borderManager ;
   JTextField enterBox,servertxt,porttxt;
   JLabel serverlabel,portlabel,emptyspace;
   boolean mouseflag=false;
   //private JLabel enterLabel;
   StringTokenizer tokens ;
   Timer refreshTimer;
   int previous_connectionstate=99;
   String messageTokens[]  = new String[ 16 ] ;
   String pData[] []  = new String [ 300 ] [ 9 ];
   boolean myDebug = true , initPass = true ;
   String ClientAddress,ClientPort;
   
  
   //StatusDisp statusDisp;  
   tcpClient tcpC ;
   
   public tcpClient() {
      super( "Client" ) ;
      tcpclientframe=this;
      
      setUp() ;
      //if(mouseflag==true){
       connect() ;
        try
      {
          BTrek.setInetAddress(InetAddress.getLocalHost().getHostAddress().toString()); 
          BTrek.setHostName(InetAddress.getLocalHost().getHostName().toString());
      }
      catch(Exception ex)
      {
          ex.getMessage();
      }
      // RunClient();
      //}
      //closeConnection() ;
   }
 
   public void setUp() {
       //tcpclientframe=new JFrame();
      c = tcpclientframe.getContentPane();
        
      update = new JButton( "Send" );
      if(mouseflag==true)
        connect = new JButton( "connect" );
      else
          connect = new JButton( "disconnect" );
      exit = new JButton( "Exit" );
      enterBox = new JTextField(20);
      servertxt= new JTextField(10);
      porttxt= new JTextField(10);
      serverlabel=new JLabel("IPAddress");
      portlabel=new JLabel("Port");
      emptyspace=new JLabel("   ");
      update.setBackground( Color.blue) ;
      update.setForeground( Color.white) ;
      connect .setBackground( Color.GRAY ) ;
      connect.setForeground( Color.BLACK ) ;
      exit.setBackground( Color.red ) ;
      exit.setForeground( Color.white ) ;
      buttonPanel = new JPanel() ;
      buttonPanel.add(enterBox);
      buttonPanel.add(update) ;
      buttonPanel.add(exit) ;
    //  buttonPanel.add(connect) ;
      c.add( buttonPanel , BorderLayout.SOUTH) ;
      
      JPanel buttonPane = new JPanel() ;
      buttonPane.add(serverlabel);
      buttonPane.add(servertxt);
      buttonPane.add(emptyspace);
      buttonPane.add(portlabel);
      buttonPane.add(porttxt);
      c.add( buttonPane , BorderLayout.NORTH) ;
     
      enterBox.addActionListener( this );
      exit.addActionListener( this );
      update.addActionListener( this );
      connect.addActionListener( this );
//      statusDisp  = new StatusDisp ( tcpC  ) ;
      display = new JTextArea();
      display.setEditable( true );
      c.add( new JScrollPane( display ),
             BorderLayout.CENTER );
      addWindowListener( new WindowHandler( this ) );
      setSize(400, 400 );
      setLocation( 450, 20 ) ;
    
      ActionListener refreshPerformer = new ActionListener() {
                                              public void actionPerformed(ActionEvent evt) {
                                                timertcpclient();    
                                             //   actionPerformed(update);
                                              }
                                          };
              refreshTimer = new javax.swing.Timer(100, refreshPerformer);
              refreshTimer.start();
     // show();
     
    }
   
    public void timertcpclient()
     {  
          
         if(clientsocket!=null){
           if(previous_connectionstate!=clientsocket.connectionstate)
             switch(clientsocket.connectionstate){
                 case 0: exit.setBackground( Color.red) ;
                         exit.setForeground( Color.white ) ;
                         update.setEnabled(false);
                         break;
                 case 1: exit.setBackground( Color.blue) ;
                        exit.setForeground( Color.white ) ;
                         update.setEnabled(false);
                        break;
                 case 2: exit.setBackground( Color.YELLOW) ;
                        exit.setForeground( Color.BLACK ) ;
                        update.setEnabled(true);
                        break;
                 default:break;
             }
             previous_connectionstate= clientsocket.connectionstate;
          
         }
     }
    private void connect() {
        //read from txt file
      try {
          String SETUP_FILE_NAME = BTrek.globalsetting();
       // String SETUP_FILE_NAME = "setup/globalSetting.mrt";
        File setupFile = new File(SETUP_FILE_NAME);
        String newLine = new String();
        if(setupFile.exists()){
            FileReader fr;
           
                fr = new FileReader(setupFile);
            
            BufferedReader br = new BufferedReader(fr);
                try {
                    while ((newLine = br.readLine()) != null) {
                        //System.out.println(newLine);
                        if(newLine.trim().equals("")){
                         //   System.out.println("\tEmpty line");
                        }
                        else if(newLine.charAt(0) == '/'){
                            //System.out.println("\tIgnore Comment Line");
                        }
                        else{
                            String GlobalVarName = "";
                            String GlobalVarValue = "";
                            StringTokenizer token = new StringTokenizer(newLine, "=");
                            GlobalVarName = token.nextToken();                    
                            GlobalVarName = GlobalVarName.trim();
                            if(GlobalVarName.equals("ClientAddress")){
                                                        GlobalVarValue = token.nextToken();
                                                        GlobalVarValue = GlobalVarValue.trim();

                                ClientAddress = GlobalVarValue;
                            }
                            else if(GlobalVarName.equals("ClientPort")){
                                                        GlobalVarValue = token.nextToken();
                                                        GlobalVarValue = GlobalVarValue.trim();

                               ClientPort= GlobalVarValue;
                               port = Integer.parseInt(GlobalVarValue);
                            }
                        }
                        }
                } catch (IOException ex) {
                    Logger.getLogger(tcpClient.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        } catch (FileNotFoundException ex) {
                Logger.getLogger(tcpClient.class.getName()).log(Level.SEVERE, null, ex);
        }
      // connect to server(open socket)
        if(clientsocket==null)
            clientsocket =new tcpClientSocket(ClientAddress,port) ;
   }
    public void sendData(String str) {
      output.println( str );
      output.flush() ;
   }
   private void RunClient() {
      try {
         input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
     // ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
         output = new PrintWriter(socket.getOutputStream(),true);
        
        while(true) {
            display.setText("Connected with server " +
             socket.getInetAddress() +
             ":" + socket.getPort()+"");
           // sendData("kkkk");
            String message = "";
            message = (String)input.readLine();
            
            display.append(message);
            System.out.print(message);
            
            while (!message.equals( "exit" ) ) {
              //  message =input.readLine();
              // display.setText(message);
               tokens = new StringTokenizer( "Server: "+message, ";" ) ;
              // if ( tokens.countTokens() >= 1 )   
               {
                  int ii = 0 ;
                  while( tokens.hasMoreTokens() )  {
                     messageTokens[ ii ] = tokens.nextToken().toString() ;
                     display.append("\n" + messageTokens[ ii ] ) ;
                     ii++ ;
                  }
               }
               message = input.readLine();
            } // End of while "FROM SERVER==> QUIT"
         }
      }
      catch (IOException e) {
        display.append("\nerror on RunClient " + e);
      }

   }
  public void actionPerformed( ActionEvent e )    {

      if ( e.getSource() == exit ) {
            closeConnection() ;
      }
     if ( e.getSource() == connect )
      {   
            mouseflag=true;
        
      }
     if (e.getSource() == update) {
           sendData(enterBox.getText());
           enterBox.setText("");
      }
   }
   public void mouseClicked(MouseEvent evt) {
       Object source = evt.getSource();
       if(source==connect){
            if (evt.getClickCount()==1) {
                mouseflag = true;
            }
       }
   }
   /** *****************************************************************************
    * The closeConnection method closes down on command from the server.
    ***************************************************************************** */
    public void closeConnection() {
      try {
         //sendData("exit") ;
         clientsocket.socket.close();
         clientsocket.connectionstate=0;
         input.close();
         output.close();
      }
      catch (IOException e) {
         display.append("\nerror on Close Connection " + e);
      }
      setVisible( false );
      tcpclientframe.dispose();
   }
   
   public static void main(String[] args) {
      final tcpClient client = new tcpClient() ;

      client.tcpC = client ;

      client.addWindowListener(
         new WindowAdapter() {
            public void windowClosing( WindowEvent e )
            {
               client.closeConnection() ;
               System.exit( 0 );
            }
         }
      );
   }

  public class WindowHandler extends WindowAdapter {
      tcpClient tcpC;

      public WindowHandler( tcpClient t ) { tcpC = t; }

      public void windowClosing( WindowEvent e ) { tcpC.closeConnection(); }
   }
   
 class tcpClientSocket implements Runnable {
     private Socket socket;
     public int connectionstate=0;
     public Timer threadtimer;
     public tcpClientSocket(String server,int Cport) {
      while(true){
       try {
        InetAddress address = InetAddress.getLocalHost(); 
          servertxt.setText(server);
          porttxt.setText(Integer.toString(Cport));
          socket = new Socket(server, Cport);
          this.socket = socket;
          if(socket!=null)
              break;
        }catch (IOException e) {
            display.setText("error\n" + e);
            System.out.println("\n" + e); 
            String Title = BTrek.getRBString("Warning");
            String details = BTrek.getRBString("NotRunning");
            int selectedValue = JOptionPane.showConfirmDialog(null,
                                        "MRT ONLINE Server is not running",
                                        "Warning",
                                        JOptionPane.OK_CANCEL_OPTION,
                                        JOptionPane.WARNING_MESSAGE);
            if(selectedValue!=0){
                System.exit(0);
            }
            //JOptionPane.showMessageDialog(null,"MRTONLINE Server is not running");
        }
       
      }
           
           Thread t =  new Thread(this);
           t.start();
           
       }
     public void run(){
      try {
         connectionstate = 1;
         input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
         connectionstate=2;
         output = new PrintWriter(socket.getOutputStream(),true);
         
            while(true) {
               // sendData(enterBox.getText());
               // enterBox.setText("");
                display.setText("Connected with server " +
                socket.getInetAddress() +
                ":" + socket.getPort()+"");
                String message = input.readLine();
           
              /*   while (!message.toUpperCase().equals( "exit" ) ) {
                    tokens = new StringTokenizer( "Server: "+message, ";" ) ;
                    if ( tokens.countTokens() >= 1 )   
                    {
                        int ii = 0 ;
                        while( tokens.hasMoreTokens() )  {
                            messageTokens[ ii ] = tokens.nextToken().toString() ;
                            display.append("\n" + messageTokens[ ii ] ) ;
                            ii++ ;
                         }
                    message = input.readLine();
                    }
                */
                    String newLine = message;
                    String card_number="",delay_number="";
                 //   while ((newLine != null)){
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
                            StringTokenizer token = new StringTokenizer(newLine, "=");
                            GlobalVarName = token.nextToken();                    
                            GlobalVarName = GlobalVarName.trim();
                            
                            if(GlobalVarName.equals("HangerInspect")){
                                try {
                                    GlobalVarValue = token.nextToken();
                                } catch (Exception nse) {
                                    System.out.println(nse);
                                }
                              //  JOptionPane.showMessageDialog(null,"Inspect Hanger", "Warning Message", 1);
                              //  GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                card_number = GlobalVarValue;
                                if(card_number.equals("E")){
                                    JOptionPane.showMessageDialog(null,"Please use SMARTMRT Hanger", "Warning Message", 1);
                                }else{
                                    BTrek.getTrackBundle().tcpinspectbundle(card_number);
                                    BTrek.getTrackBundle().showFrame();
                                }
                            }
                            if(GlobalVarName.equals("System resetting... Please wait")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                                delay_number = GlobalVarValue;
                                BTrek.getMotorCode().waitmotordelay(delay_number);
                            }
                            if(GlobalVarName.equals("GUIbackup")){
                                DBBkupRestore.DBBkup();
                            }
                            if(GlobalVarName.equals("Motorstop")){
                              Motoroff.closeDisplayFrame();
                            }
                            if(GlobalVarName.equals("ExitGUI!!!")){
                              DBBkupRestore.DBBkup();
                              System.exit(1);
                            }
                            /*if(GlobalVarName.equals("Ready...")){
                                GlobalVarValue = token.nextToken();
                                GlobalVarValue = GlobalVarValue.trim();
                               // delay_number = GlobalVarValue;
                                BTrek.getMotorCode().initPreStatment();
                            }*/
//                    if(message.equals("HangerInspect")){
//                        //System.out.println("inspection");
//                        BTrek.getTrackBundle().showFrame();
//                    }
                    }
              //  }
               //}
            } // End of while "FROM SERVER==> QUIT"
      }
      catch (IOException e) {
        display.append("\nerror on RunClient " + e);
      }
     } 
 }

}