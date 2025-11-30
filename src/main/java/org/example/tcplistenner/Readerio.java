package org.example.tcplistenner;

import org.example.tcplistenner.request.Request;
import org.example.tcplistenner.request.RequestLine;
import org.example.tcplistenner.request.State;


import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;



/*
will take a stream , we use to simulate the socket , and we read from that stream , we can use a string , and others
 */

public class Readerio {


    /*
    will need to take somthing that i can use to read
     */
    InputStream stream;  //data that is provided priodically

    /*
    InputStream will read byte by byte (use this we need to use bytes)
    InputStreamReader will read caractere by caractere so he will read somtimes more than one depending (use this when you need to use chars )
    InputStreamBuffer will be able to optimise the reading of data,not to much io with the disk and can offer reading line by line (use this when you need to use strings )

    can you define a stream
     */

    public Readerio(InputStream stream){
        this.stream=stream;
    }


    public Request read() throws Exception {

        /*
        we dont want to save all the request as byte we want just
        a temp buffer that can take the bytes so we can parse them
        we need to read chunk by chunk and then we need to see
         */

        Request request=new Request();
        int max_size=1024;
        byte[] data=new byte[max_size];

        int current_index=0;//this represent the how much readed in data
        int len_buf=0;//this is represent how much i read in one read
        int parsing_index=0;//is the index where i should start parsing

        while(request.state!=State.DONE){
            current_index=stream.read(data,len_buf,max_size-len_buf);
            System.out.println(current_index);
            //we need to handle the end of file ;
            if(current_index==-1){
                //this means that the connection is interupted from the client
                //we need to close the connection
                //we need eather to close it here or when we handle the exeception
                throw new IOException("the connection is aborted ,terminated from the client ");
            }

            len_buf=current_index+len_buf;

            int number_of_parsed=request.parse(Arrays.copyOfRange(data,parsing_index,current_index));

            if(number_of_parsed==0){
                continue;
            }

            len_buf=len_buf-number_of_parsed;
            //we need to copy data from where the index end into
            System.arraycopy(data,parsing_index,data,0,len_buf);

        }

        return request;
    }


}
