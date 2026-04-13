//$Id: BKEndServerThread.java,v 1.4 2006/01/19 00:56:03 Singapore Machinery Exp $

/*****************************************************
 * Thread that listens to the incoming UDP message   *
 *****************************************************/

package com.smartmrt.connection.client;

import java.io.*;
import java.net.*;
import java.util.*;
import com.smartmrt.connection.client.FrontendClient;

public class BKEndServerThread extends Thread {

    protected DatagramSocket socket = null;
    String recvMsg;
    protected boolean RUNNING = true;

    public BKEndServerThread() throws IOException {
        this("BKEndServerThread");
    }

    public BKEndServerThread(String name) throws IOException {
        super(name);
        socket = new DatagramSocket(FrontendClient.LOCAL_PORT);
    }

    public void run() {

        while (RUNNING) {
            try {
                //buffer size for incoming message
                byte[] buf = new byte[25];

                // receive request
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);
                recvMsg = new String(packet.getData());
                FrontendClient.doRecv(recvMsg);
				System.out.println("RecvMsg: "+recvMsg);
            } catch (IOException e) {
                System.err.println("Recv Msg From CAN Error: "+e);
                RUNNING = false;
            }
        }
        socket.close();
	}

    public void serverStop()
    {
        RUNNING = false;                
        while(!socket.isClosed()){
        	socket.close();
        }

    }
}
