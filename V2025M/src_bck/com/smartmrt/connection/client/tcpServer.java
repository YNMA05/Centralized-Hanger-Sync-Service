/****************************************************************
 * This is tcpServer which created by smc
 ***/
package com.smartmrt.connection.client;

import com.smartmrt.BTrek;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.event.*;
import java.io.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;

public class tcpServer extends JFrame implements  ActionListener {
    int port;
    Timer refreshTimer;
    PrintWriter soutput;
    String cmdPortStr="";
    int previous_connectionstate=99;
    int previou_iconstatus = 99;
    Container c ;
    JTextArea display;
    JTextField entertxt;
    JButton  exit,update,connect;
    JPanel buttonPanel ;
    StringTokenizer tokens ;
    JFrame tcpSvrframe;
    tcpSocket handlesocket;
    String MasterPort,MasterAddress;
    InetAddress masterIp;
   // tcpSocket onlinecommandport;
  
    public  tcpServer() {
       super ( "Server" ) ;
       tcpSvrframe=this;
       setup() ;
       runsocket() ;
    }

     public  void setup() {
      c = tcpSvrframe.getContentPane();
      update = new JButton( "Send" );
      connect = new JButton( "connect" );
      entertxt = new JTextField(20);
      exit = new JButton( "Exit" );
      exit.setBackground( Color.red ) ;
      exit.setForeground( Color.white ) ;
      update.setBackground( Color.GREEN ) ;
      update.setForeground( Color.BLACK) ;
      connect .setBackground( Color.GRAY ) ;
      connect.setForeground( Color.BLACK ) ;
      buttonPanel = new JPanel() ;
      buttonPanel.add(entertxt);
      buttonPanel.add(update) ;
      buttonPanel.add(exit) ;
      c.add(buttonPanel , BorderLayout.SOUTH) ;
      entertxt.addActionListener( this );
      exit.addActionListener( this );
      update.addActionListener( this );
      
      display = new JTextArea(15,30);
      display.setLineWrap(true);
      display.setEditable(false);
      display.setText("Server Respone");
      addWindowListener( new WindowHandler( this ) );
      c.add( new JScrollPane( display ),
             BorderLayout.CENTER );
      setSize( 400, 400 );
      setLocation( 50, 20 ) ;
      ActionListener refreshPerformer = new ActionListener() {
                                              public void actionPerformed(ActionEvent evt) {
                                                timertcpserver();  
                                              //  iconstatus();
                                              }
                                          };
      refreshTimer = new javax.swing.Timer(100, refreshPerformer);
      refreshTimer.start();
    //  show();
     }
    
     public void ProcessCmdPort(String cmd)
     {
         if(cmd.equals("exit"))
              closeConnection();  
         
         if(cmd.equals("motor:on"))
         {
           String response="TestOK\r\n"; 
           sendData(response);
         }         
     }
     
     public void timertcpserver()
     {  
         if(handlesocket!=null)
         {
             String msg="";
             try {
                 Object obj;
                 obj = handlesocket.fifo.remove();
                 if(obj!=null)
                     msg = obj.toString();
             } catch (InterruptedException ex) {
                 Logger.getLogger(tcpServer.class.getName()).log(Level.SEVERE, null, ex);
             }
             if(!msg.isEmpty())
             {
                 if (msg.equals("\r"))
                 { 
                     msg+="\n";
                     ProcessCmdPort(cmdPortStr);
                     cmdPortStr = "";
                 }
                 else
                     cmdPortStr += msg;
                 display.append(msg);
             }

             //----------------------
             //Process the Buttons
             //----------------------
             if(previous_connectionstate!=handlesocket.connectionstate)
             {
                 switch(handlesocket.connectionstate)
                 {
                     case 0: 
                         exit.setBackground( Color.red) ;
                         exit.setForeground( Color.white ) ;
                         update.setEnabled(false);
                         break;
                     case 1: 
                         exit.setBackground( Color.blue) ;
                         exit.setForeground( Color.white ) ;
                         update.setEnabled(false);
                         break;
                     case 2: 
                         exit.setBackground( Color.YELLOW) ;
                         exit.setForeground( Color.BLACK ) ;
                         update.setEnabled(true);
                         break;
                 default:break;
                 }
             previous_connectionstate= handlesocket.connectionstate;
             }
         }
     }
     
    public String iconstatus(){
        String path ="";//BTrek.getIconPath()+"24x24/"+"user-online.png";
        String rootDir = BTrek.getIconPath()+"24x24/";
        if(handlesocket!=null)
         {
             if(previou_iconstatus!=handlesocket.iconstatus)
             {
                 switch(handlesocket.iconstatus)
                 {
                     case 0: 
                         path = rootDir+"user-online.png";
                         break;
                     case 1: 
                         path = rootDir+"user-offline.png";
                         break;
                     
                 default:break;
                 }
             previou_iconstatus= handlesocket.iconstatus;
             }
         }
        else
            path = rootDir+"user-offline.png";
        return path;
    }
     
    public void runsocket() {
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
                            if(GlobalVarName.equals("MasterAddress")){
                                                        GlobalVarValue = token.nextToken();
                                                        GlobalVarValue = GlobalVarValue.trim();

                               MasterAddress = GlobalVarValue;
                               masterIp =InetAddress.getByName(MasterAddress);
                            }
                            else if(GlobalVarName.equals("MasterPort")){
                                                        GlobalVarValue = token.nextToken();
                                                        GlobalVarValue = GlobalVarValue.trim();

                               MasterPort= GlobalVarValue;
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
       if(handlesocket==null)
         {
            handlesocket =new tcpSocket(masterIp,port) ;
            handlesocket.terminal=display;
         }
      /* if(onlinecommandport==null)
         {onlinecommandport =new tcpSocket(8000) ;
            handlesocket.terminal=display2;}*/
    }

    public void actionPerformed( ActionEvent e )    {
      if ( e.getSource() == exit )
      { closeConnection() ;}
     
      if (e.getSource() == update) {
          //refreshTimer.stop();
          sendData(entertxt.getText());
          entertxt.setText("");
          //refreshTimer.start();
      }
     
   }
    private void closeConnection() {
      try {
          handlesocket.Close();
         handlesocket.serverSocket.close();
         tcpSvrframe.dispose();
      }
      catch (IOException e) {
         display.append("\n" + e);
         //System.exit( 0 ) ;
         tcpSvrframe.dispose();
        
      }
   }
   public void sendData(String str) {
      soutput.println(str);
      soutput.flush() ;
   }
 public static void main(String args[]) {
       final tcpServer server = new tcpServer() ;
       server.addWindowListener(
         new WindowAdapter() {
            public void windowClosing( WindowEvent e )
            {
               server.closeConnection() ;
               System.exit( 0 );
            }
         }
      );
   }
 class WindowHandler extends WindowAdapter {
      tcpServer tcpS;

      public WindowHandler( tcpServer t ) { tcpS = t; }

      public void windowClosing( WindowEvent e ) { tcpS.closeConnection(); }
   }

  
 class tcpSocket implements Runnable {
   private Socket socket;
   private boolean connect=false;
   private boolean running=false;
   
   public BufferedReader input;
   private ObjectOutputStream output;
   private Thread t ;
   private int ip_port=0;
   public int connectionstate=0;
   public int iconstatus=0;
   public ServerSocket serverSocket;
   public FIFO fifo;
   char cbuf[]  = new char[ 128 ];

   public JTextArea terminal ;
   public boolean isconnect(){
      
       return connect;
   }
   
   //interface callback
   public Thread getthread()
   {
       return t;
       
   }
   public void sendsocket(String str){
       
       if(output!=null)
            try {
                output.writeObject(str);
            } catch (IOException ex) {
                Logger.getLogger(tcpServer.class.getName()).log(Level.SEVERE, null, ex);
            }
   }
   public void Close (){
      if(socket!=null)
      if( socket.isConnected()){
            try {
                connect=false;
                socket.close();
                input.close();
                soutput.close();
            } catch (IOException ex) {
                Logger.getLogger(tcpServer.class.getName()).log(Level.SEVERE, null, ex);
            }
      }
       running=false;
   }
  
    public tcpSocket(InetAddress server,int ipport) {
            try {
                fifo = new FIFO(512);
                ip_port = ipport;
                 serverSocket = new ServerSocket( ip_port, 100,
                         server);
                                        // InetAddress.getLocalHost());
            } catch (IOException ex) {
                Logger.getLogger(tcpServer.class.getName()).log(Level.SEVERE, null, ex);
            }
         t = new Thread(this);
         t.start();
    }
   
   public void run(){
       running = true;
       try{
           
            terminal.setText("Server wait to respond from client on port " +
	                 serverSocket.getLocalPort() + "\n");
           while(running){
            connect=false; 
            iconstatus=0;
            connectionstate=1;
            
            socket  = serverSocket.accept();
            socket.sendUrgentData(1);
            //Interface Queue;
            connectionstate=2;
            iconstatus=1;
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
           // output = new ObjectOutputStream(socket.getOutputStream());
            soutput = new PrintWriter(socket.getOutputStream(),true);
            soutput.println("IP address "+ socket.getLocalAddress());
            soutput.flush() ;
            connect=true;
            while(connect) 
             {
                   int result = input.read();
                   if (result!=-1)
                   {
                     fifo.add((char)result);  
                   }
                   Thread.sleep(100);
              } 
           }
       }catch (InterruptedException ex) {
             Logger.getLogger(tcpServer.class.getName()).log(Level.SEVERE, null, ex);
          }catch(IOException e) {
            display.append("\n" + e);
       }
     }
    }
 
}
