package org.example.httpserver;

import org.example.httpserver.response.ResponseWriter;
import org.example.tcplistenner.request.Request;

import java.io.IOException;
import java.io.OutputStream;

public interface Handler {
    void handdle(OutputStream outputStream, Request request, ResponseWriter responseWriter) throws IOException, InterruptedException;  //the request is because we maight need some data from the request , stream is because we goona write data to the stream



}
