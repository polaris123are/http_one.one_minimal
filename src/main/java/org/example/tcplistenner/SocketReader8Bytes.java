package org.example.tcplistenner;

import org.example.tcplistenner.request.Request;

import javax.sound.midi.SysexMessage;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Map;

public class SocketReader8Bytes implements Runnable{
    ArrayList<String> data;
    Socket connetions;
    public SocketReader8Bytes(Socket connection) {
        this.data=new ArrayList<>();
        this.connetions=connection;
    }

    void read(){

        try{
            InputStream inputstream=connetions.getInputStream(); // is the buffer  that the os will write data into


            Readerio reader=new Readerio(inputstream);
            Request request =reader.read();

            System.out.println("Request");
            System.out.println("metode:"+request.getRequest_line().getMethode());
            System.out.println("version:"+request.getRequest_line().getHttpversion());
            System.out.println("target:"+request.getRequest_line().getRequesttarget());
            System.out.println("Headers");
            for (Map.Entry<String, String> entry : request.headers.field_names.entrySet()) {
                System.out.println(entry.getKey()+":"+entry.getValue());
            }
            System.out.println("Body:");
            System.out.println(new String(request.body));

            connetions.close();
            System.out.println("the connection is closed ");

        }catch (IOException e){
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }


    @Override
    public void run() {
        read();
    }
}
