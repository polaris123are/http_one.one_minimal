package org.example.httpserver.response;

import org.example.httpserver.State_response;
import org.example.tcplistenner.request.header.Headers;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ResponseWriter {
    Response response;
    OutputStream outputStream;


    public ResponseWriter(Response response, OutputStream outputStream){

        this.outputStream=outputStream;
        this.response=response;

    }

    /*
    with  body
     */

    public void response(State_response state, Headers headers, byte[] body) throws IOException {
        response.write_first_line(state,this.outputStream);
        //set the the headers content size then send the message
        headers.setContent_length(body.length);
        response.setheaders(headers);
        response.write_headers(outputStream);
        response.write(body,outputStream);
    }




    /*
    no body
     */
    public void response(State_response state, Headers headers) throws IOException {
        response.write_first_line(state,this.outputStream);
        response.setheaders(headers);
        response.write_headers(outputStream);
    }


    public void proxyfrom(){
        return;
    }



    public void response_chuncked(State_response state, InputStream inputStream) throws IOException {
        response.write_first_line(state,outputStream);
        //we need to write the header
        response.setheaders(Response.get_chunking_response_Headers());
        response.write_headers(this.outputStream);
        response.write_chunked_body(this.outputStream,inputStream);
    }


    public void response_chuncked(State_response state,Headers headers,InputStream inputStream) throws IOException {
        int number_of_bytes;

        response.write_first_line(state,outputStream);
        //we need to write the header
        response.setheaders(headers);
        response.write_headers(this.outputStream);
        response.write_chunked_body(this.outputStream,inputStream);
    }

    public void response(byte[] data) throws IOException {
        response.write(data,this.outputStream);
    }


}
