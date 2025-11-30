package org.example.httpserver;

import org.example.httpserver.response.Response;
import org.example.httpserver.response.ResponseWriter;
import org.example.tcplistenner.request.Request;
import org.example.tcplistenner.request.header.Headers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) throws IOException {


        try {
            Server httpserver = new Server();

            Handler handler=(OutputStream outputestream, Request request, ResponseWriter responseWriter)->{

                System.out.println(request.getRequest_line().getRequesttarget());
                
                if(request.getRequest_line().getRequesttarget().equals("/yourproblem")){

                    String response="Your problem is not my problem\n";

                    responseWriter.response(State_response.NOT_FOUND, Response.get_default_headers(),response.getBytes());

                }else if(request.getRequest_line().getRequesttarget().equals("/myproblem")){

                    // in this case we wnat the server to find the html and we will load it to the server

                    String response="<html>\n" +
                            "  <head>\n" +
                            "    <title>400 Bad Request</title>\n" +
                            "  </head>\n" +
                            "  <body>\n" +
                            "    <h1>Bad Request</h1>\n" +
                            "    <p>Your request honestly kinda sucked.</p>\n" +
                            "  </body>\n" +
                            "</html>";


                    Headers headers=Response.get_default_headers();
                    System.out.println(headers.field_names.size());
                    headers.set_type("text/html");
                    responseWriter.response(State_response.SERVER_ERROR,headers,response.getBytes());

                }else if(request.getRequest_line().getRequesttarget().startsWith("/httpbin/")){

                    String url= request.getRequest_line().getRequesttarget();
                    String number= url.substring("/httpbin/".length());
                    System.out.println(number);
                    int integer=Integer.parseInt(number);
                    System.out.println(integer);


                    //setup connection for the getting data from somwhere
                    HttpClient client = HttpClient.newHttpClient();
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create("http://httpbin.org/stream/"+number))
                            .build();

                    HttpResponse<InputStream> response =
                            client.send(req, HttpResponse.BodyHandlers.ofInputStream());

                    InputStream stream = response.body();

                    // i need to send headers,and request line  first then i need to send the data
                    Headers headers_trailer=new Headers();
                    headers_trailer.set("X-Content-SHA256","");
                    headers_trailer.set("X-Content-Length","");

                    Headers headers=Response.get_chunking_response_Headers();
                    headers.add_new_trailer("X-Content-SHA256");
                    headers.add_new_trailer("X-Content-Length");


                    //write things
                    responseWriter.response_chuncked(State_response.OK,headers,stream);


                }else{
                    responseWriter.response(State_response.OK,Response.get_default_headers(),"All good, frfr\n".getBytes());
                }

            };

            httpserver.serve(80,handler);

            System.out.println("the server has been started");

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutdown signal received! Cleaning up...");
                // Close resources, stop threads, save state...
            }));

            while (true) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    httpserver.close();
                    break;
                }
            }

            //we wouldnt care about the server shuting down using signals

        }catch (Exception ex){
            System.out.println("there is an error");
        }

    }
}
