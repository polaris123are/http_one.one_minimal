package org.example.cmd;

import java.io.IOException;

public class Main{

    public static void main(String[] args) throws IOException {

        UdpSender udpSender=new UdpSender("127.0.0.1",42069);
        try{
            udpSender.startCLI();
        }catch (Exception e){
            System.out.println("error in the terminal ;;;;");
        }




    }



}
