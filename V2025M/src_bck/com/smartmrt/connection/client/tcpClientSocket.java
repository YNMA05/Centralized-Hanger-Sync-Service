/****************************************************************
 * This is tcpClientSocket which created by smc
 ***/
package com.smartmrt.connection.client;
import java.io.*;
import java.awt.event.*;

import java.net.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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

public class tcpClientSocket extends JFrame implements  ActionListener {
   private int port = 7000;
 //  InetAddress address = InetAddress.getLocalHost(); 
   JFrame tcpClientSocketframe;
   String server = "";//InetAddress.getLocalHost().toString();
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
   tcpClientSocket.tcpClientSocketSocket clientsocket;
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
  
   //StatusDisp statusDisp;  
   tcpClientSocket tcpC ;
   
   public tcpClientSocket() {
      super( "Client" ) ;
      tcpClientSocketframe=this;
      
      setUp() ;
      //if(mouseflag==true){
       connect() ;
      // RunClient();
      //}
      //closeConnection() ;
   }
 
   public void setUp() {
       //tcpClientSocketframe=new JFrame();
      c = tcpClientSocketframe.getContentPane();
        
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
      buttonPanel.add(connect) ;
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
      addWindowListener( new tcpClientSocket.WindowHandler( this ) );
      setSize(400, 400 );
      setLocation( 450, 20 ) ;
    
      ActionListener refreshPerformer = new ActionListener() {
                                              public void actionPerformed(ActionEvent evt) {
                                                timertcpClientSocket();    
                                             //   actionPerformed(update);
                                              }
                                          };
              refreshTimer = new javax.swing.Timer(100, refreshPerformer);
              refreshTimer.start();
      show();
     
    }
   
    public void timertcpClientSocket()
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
      // connect to server
        if(clientsocket==null)
            clientsocket =new tcpClientSocket.tcpClientSocketSocket() ;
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
   private void closeConnection() {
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
      tcpClientSocketframe.dispose();
   }
   
   public static void main(String[] args) {
      final tcpClientSocket client = new tcpClientSocket() ;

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
      tcpClientSocket tcpC;

      public WindowHandler( tcpClientSocket t ) { tcpC = t; }

      public void windowClosing( WindowEvent e ) { tcpC.closeConnection(); }
   }
   
 class tcpClientSocketSocket implements Runnable {
     private Socket socket;
     public int connectionstate=0;
     public Timer threadtimer;
     public tcpClientSocketSocket() {
      while(true){
       try {
         InetAddress address = InetAddress.getLocalHost(); 
          //server  = address.getHostAddress() ;
        server = "192.168.1.24";//192.168.1.20";
         // server=servertxt.getText();
         // port=Integer.parseInt(porttxt.getText());
          servertxt.setText(server);
          porttxt.setText(Integer.toString(port));
          socket = new Socket(server, port);
          this.socket = socket;
          if(socket!=null)
              break;
        }catch (IOException e) {
            display.setText("error\n" + e);
            System.out.println("\n" + e);
            int selectedValue = JOptionPane.showConfirmDialog(null,
                                        "MRTONLINE Server is not running",
                                        "Warming!!!",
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
         /* InetAddress address = InetAddress.getLocalHost(); 
         // server  = address.getHostAddress() ;
         server = "127.0.0.1";
         // server=servertxt.getText();
         // port=Integer.parseInt(porttxt.getText());
          servertxt.setText(server);
          porttxt.setText(Integer.toString(port));
          socket = new Socket(server, port);*/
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
                String message = "";
                    message =    input.readLine();
               
                while (!message.toUpperCase().equals( "exit" ) ) {
                     try{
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
                        } catch (IOException e){
                            display.setText("NO CONNECTION " +
                           socket.getInetAddress() +
                           ":" + socket.getPort()+"");
                       }
                       
                    }
            
            } // End of while "FROM SERVER==> QUIT"
      }
      catch (IOException e) {
        display.append("\nerror on RunClient " + e);
      }
     } 
 }

}