package org.example.httpserver.response;


import org.example.httpserver.State_response;
import org.example.tcplistenner.request.header.Headers;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Map;


public class Response {


    State_response state;
    Headers headers;

    //this will hold the difinition
    byte[] data;

    public Response(){

        headers=new Headers();
    }

    public void write_first_line(State_response code,OutputStream outputStream) throws IOException {

        String line="";

        switch (code){

            case OK -> {
                line= "HTTP/1.1 200 OK";

            }
            case NOT_FOUND -> {
                line= "HTTP/1.1 400 Bad Request";

            }

            case SERVER_ERROR -> {
                line= "HTTP/1.1 500 Internal Server Error";
            }

            default -> {
                line= "";
            }

        }
        line=line+"\r\n";

        outputStream.write(line.getBytes());

    }

    public void build_header(int content_length){
        headers.field_names.put("Connection","close");
        headers.field_names.put("Content_Length",String.valueOf(content_length));
        headers.field_names.put("Content-Type","text/plain");
        return;
    }


    public void setheaders(Headers headers){
        this.headers=headers;
    }
     public void write_headers(OutputStream outputStream) throws  IOException{

        String headers_string="";

        for (Map.Entry<String, String> element:headers.field_names.entrySet()) {
            headers_string=headers_string+element.getKey()+":"+element.getValue()+"\r\n";
        }

        headers_string=headers_string+"\r\n";

        outputStream.write(headers_string.getBytes());

    }


    static public Headers get_default_headers(){
        Headers headers_response=new Headers();
        headers_response.set("Connection","close");
        headers_response.set("content-length",String.valueOf(0));
        headers_response.set("Content-Type","text/plain");
        return headers_response;
    }



    public void write_chunked_body(OutputStream outputStream,InputStream stream) throws IOException {

        // i dont want the user to see those thing like write its own

        byte[] data=new byte[100];
        int current_read=0;

        while((current_read=stream.read(data))!=-1){
            String header=Integer.toHexString(current_read)+"\r\n";
            outputStream.write(header.getBytes());
            outputStream.write(data,0,current_read);
            outputStream.write("\r\n".getBytes());
        }

        write_chunked_end(outputStream);

    }

    public void  write_chunked_end(OutputStream outputStream) throws IOException {
            String end=Integer.toHexString(0)+"\r\n\r\n";
            outputStream.write(end.getBytes());
            System.out.println("we end sending chunking data");
    }


    public Headers get_headers_for_current_trailer(){

        if(this.headers.field_names.containsKey("trailers")){
            Headers trailer_header=new Headers();
            String trailers=headers.field_names.get("trailers");
            if(trailers.isEmpty()){
                return null;
            }
            String[] trailer_headers=trailers.split(",");
            for (String element:trailer_headers) {
                element=element.trim();
                trailer_header.set(element,"");
            }

            return trailer_header;
        }
        return null;
    }



    public void write_trailer_at_end_of_chunking(OutputStream outputStream,Headers trailerheaders) throws IOException {
        String trailers="";
        if(headers.field_names.containsKey("trailers")){
            trailers=headers.field_names.get("trailers");
            String[] trailer_headers=trailers.split(",");
            for (String element:trailer_headers) {
                element=element.trim();
                if(trailerheaders.field_names.containsKey(element)){
                    trailers=element+":"+trailerheaders.field_names.get(element)+"\r\n";
                    outputStream.write(trailers.getBytes());
                }
            }
        }
    }





    public static Headers get_chunking_response_Headers(){

        Headers headers=new Headers();
        headers.set("Transfer-Encoding","chunked");
        headers.set("Content-Type","text/plain");
        return headers;

    }






    public void write(byte[] data,OutputStream outputStream) throws IOException {
        outputStream.write(data);
    }





}



