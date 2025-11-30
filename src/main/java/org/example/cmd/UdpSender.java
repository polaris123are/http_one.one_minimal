package org.example.cmd;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Scanner;

public class UdpSender {
    Scanner consoleScanner;

    String serverip;
    int port;


    public UdpSender(String serverip,int port){
        consoleScanner=new Scanner(System.in);
        this.serverip=serverip;
        this.port=port;
    }


    public void startCLI() throws Exception{

        //create a socket
           DatagramSocket udpsocket=new DatagramSocket();
           InetAddress address = InetAddress.getByName(this.serverip);
           int port = this.port;

           udpsocket.connect(address,port);

           while(true){

               // iwant to read from the console lign by line
               System.out.print("udpsender>");
               String one_lign=consoleScanner.nextLine();
               if(one_lign.length()==0){
                   System.out.println("you can send empty messages");
                   continue;
               }
               // we need to send the data to the server
               byte[] message=one_lign.getBytes();
               udpsocket.send(new DatagramPacket(one_lign.getBytes(),0,message.length));

           }









    }





}
