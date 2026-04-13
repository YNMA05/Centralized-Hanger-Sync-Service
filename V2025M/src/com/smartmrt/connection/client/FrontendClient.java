// $Id: FrontendClient.java,v 1.4 2006/01/19 00:56:04 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: 22 Jan 2004
 *
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *********************************************************/

package com.smartmrt.connection.client;
import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.io.*;
import java.net.*;
import java.util.regex.*;
import java.util.*;
import java.awt.event.*;

public class FrontendClient 
{
    static InetAddress bkEnd_addr;
    static String bkEndAddress;
    static int BKEND_PORT = 60600;
    static int LOCAL_PORT =7000;
    static DatagramSocket socket2BkEnd;
    static BKEndServerThread BKEndListener;
    static String stationID;
    static String retMsgs;
    static javax.swing.Timer displayTimer;
    final static int DISPLAY_TIME = 1000;

    public FrontendClient(String backEndIPAddress) throws Exception 
    {
        try {
            bkEnd_addr = InetAddress.getByName(backEndIPAddress);
            bkEndAddress = backEndIPAddress;
            socket2BkEnd = new DatagramSocket();
            BKEndListener = new BKEndServerThread();
            BKEndListener.start();
            System.out.println("Listening to BackEnd Server at Port "+LOCAL_PORT);
        } 
        catch (Exception ex){
            System.err.println("FrontEndClient: create UPD socket error!\n"+ex);
            BKEndListener.serverStop();
            throw ex;
        }
    }

    static public void doSend(String outbuf){
        /***********************************************
         *   Send messages to BackEndServer
         *********************************************/
        try{
            // send request
            byte[] buf = outbuf.getBytes();
            DatagramPacket packet = new DatagramPacket(buf, buf.length,
                                    bkEnd_addr, BKEND_PORT);
            socket2BkEnd.send(packet);
            //System.out.println("sent ("+outbuf+") to BackEnd @ "+bkEndAddress);
        } 
        catch (IOException e)
        {
            System.err.println("Send Msg to BackEnd Error: "+e);
        }
    }

    static public void doSendBackEnd(String outbuf, String IPAddress){
        /***********************************************
         *   Send messages to BackEndServer
         *********************************************/
        try{
            // send request
            byte[] buf = outbuf.getBytes();
            InetAddress dest_addr = InetAddress.getByName(IPAddress);
            DatagramPacket packet = new DatagramPacket(buf, buf.length,
                                    dest_addr, BKEND_PORT);
            socket2BkEnd.send(packet);
            //System.out.println("sent ("+outbuf+") to BackEnd @ "+bkEndAddress);
        } catch (IOException e){
            System.err.println("Send Msg to BackEnd Error: "+e);
        }
    }

    static public void doSendFrontEnd(String outbuf, String IPAddress)
    {
        /***********************************************
         *   Send messages to BackEndServer
         *********************************************/
        try{
            // send request
            byte[] buf = outbuf.getBytes();
            InetAddress dest_addr = InetAddress.getByName(IPAddress);
            DatagramPacket packet = new DatagramPacket(buf, buf.length,
                                    dest_addr, LOCAL_PORT);
            socket2BkEnd.send(packet);
            //System.out.println("sent ("+outbuf+") to BackEnd @ "+bkEndAddress);
        } catch (IOException e){
            System.err.println("Send Msg to BackEnd Error: "+e);
        }
    }


    static public void doRecv(String inbuf){
        try{

            /*********************************************
             *   getting messages from BackEndServer
             *********************************************/
            inbuf = inbuf.trim();
            //System.out.println("received ("+inbuf+") from BackEnd");


            //------------------ parsing the input and execute appropiate action ---------

            // Create a pattern to match breaks
            Pattern p = Pattern.compile("[:]");
            // Split input with the pattern
            String[] result =
                p.split(inbuf);

            String messageID = result[0];
            retMsgs = messageID;
            stationID = result[1];
            String cardID = "";

            if(result.length >= 3){
                cardID = result[2];
            }

            int msgID = Integer.parseInt(messageID);
            msgID = msgID % 100;  //remove the handler check

            // -------- execute action according to the message ID --------
            switch(msgID){
            case 10:
                // employee login
                // refresh the EmployLogin GUI
                BTrek.getEmpLog().update();
                BTrek.getAllStationStatus().update();
                BTrek.getStationStatusByProduction().update();

                break;

            case 12:
                // employee logout
                // refresh the EmployLogin GUI
                BTrek.getEmpLog().update();
                BTrek.getAllStationStatus().update();
                BTrek.getStationStatusByProduction().update();

                break;

            case 32: //machine down
                BTrek.getAllStationStatus().update();
                BTrek.getStationStatusByProduction().update();
                BTrek.getHelpTerm().addStationAlert(stationID);
                break;

            case 37: //machine up
                System.out.println("Machine is up again!");
                BTrek.getAllStationStatus().update();
                BTrek.getStationStatusByProduction().update();

                break;

            case 39:
                // asking for help
                
                //check if the loading is pending, do not display help term as it will disrupt it
//                if(!BTrek.getCreateHangerCard().isShowing()){
//	                BTrek.getHelpTerm().addStationAlert(stationID);
//                }
            	break;

            case 90:
                // self-terminate
                displayTimer = new javax.swing.Timer(DISPLAY_TIME, new ActionListener() {
                                                         public void actionPerformed(ActionEvent evt) {
                                                             try{
                                                                 DBBkupRestore.closeDisplayFrame();
                                                                 displayTimer.stop();
                                                                 BTrek.selfTerminate();

                                                             } catch (Exception ex){
                                                                 DBBkupRestore.closeDisplayFrame();
                                                                 displayTimer.stop();
                                                                 System.err.println(ex);
                                                             }
                                                         }
                                                     });
                displayTimer.setInitialDelay(DISPLAY_TIME);
                DBBkupRestore.setDisplayText(BTrek.getRBString("SelfTerminate"));
                DBBkupRestore.openDisplayFrame();
                displayTimer.start();

                break;
            }

        } catch (Exception ex){
            System.err.println("Parse Message from BackEnd Error!\n"+ex);
        }


    }

    public void close(){
    	System.out.println("<< Close UDP Connection! >>");
        socket2BkEnd.close();
        BKEndListener.serverStop();
    }

}
