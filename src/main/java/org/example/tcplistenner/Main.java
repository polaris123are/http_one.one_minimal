package org.example.tcplistenner;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws InterruptedException, IOException {

        /*
        starting the server
         */

        ServerSocket server=new ServerSocket(42069);

        /*
        waiting for client
         */

        System.out.println("server waiting for connection");

        while(true){
            Socket client=server.accept();
            SocketReader8Bytes reader=new SocketReader8Bytes(client);
            System.out.println(client.getInetAddress().getAddress().toString()+" connected");
            reader.run();
        }

    }
}