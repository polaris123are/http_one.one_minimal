package org.example.tcplistenner.request;

import java.io.IOException;
import java.io.InputStream;

public class Chunk_Reader extends InputStream {

    int number_bytes;
    byte[] data;

    int readed=0;
    public Chunk_Reader(int number_bytes,byte[] data){
        this.number_bytes=number_bytes;
        this.data=data;
    }

    @Override
    public int read() throws IOException {
        if(readed>=data.length){
            return -1;
        }
        return this.data[readed++];
    }


    /*
    the element are garantes to be more than 8 bytes
     */
    @Override
    public int read(byte[] elements) throws IOException {

        int whats_left=data.length-readed;

        if(whats_left<=0){
            return -1;
        }

        if(whats_left<number_bytes){
            for(int i=0;i<whats_left;i++){
                elements[i]=data[readed+i];
            }
            readed=readed+whats_left;
            return whats_left;
        }

        for(int i=0;i<number_bytes;i++){
            elements[i]=data[readed+i];
        }
        readed=readed+number_bytes;
        return number_bytes;
    }

}