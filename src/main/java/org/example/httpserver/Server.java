package org.example.httpserver;
import org.example.httpserver.response.Response;

import org.example.httpserver.response.ResponseWriter;
import org.example.tcplistenner.Readerio;
import org.example.tcplistenner.SocketReader8Bytes;
import org.example.tcplistenner.request.Request;
import org.example.tcplistenner.request.header.Headers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;
import java.net.ServerSocket;
import java.net.Socket;

enum ServerState{
    STARTED,ENDED,RUNING
}


public class Server {


    ServerSocket listening_socket;
    ServerState state;


    public Server(){}



    /*
    start the server the server in a specific port
    create a socket ,
    and listen for new connection
    and then read data from those sockets
     */
    public void serve(int port,Handler handler) throws IOException {

        //CREATE A SOCKET SERVER
        listening_socket=new ServerSocket(port);

        ///listen for new connection in other thread so we dont block this because we want to listen for signals in the main thread
            Thread t=new Thread(()->{

                try {
                    listening(this.listening_socket,handler);
                }catch (Exception exception){

                }
                //this will block


            });

            t.start();

    }


    void listening(ServerSocket server,Handler handler) throws IOException {
        System.out.println("listening for new connections .....");
        while(true){

                Socket client=server.accept();
                Thread t=new Thread(()->{
                    try {
                        System.out.println(client.getInetAddress().getAddress().toString()+" connected");
                        Request request;
                        Readerio reader = new Readerio(client.getInputStream());
                        request=reader.read();
                        ByteArrayOutputStream writer=new ByteArrayOutputStream();

                        ResponseWriter responseWriter=new ResponseWriter(new Response(),client.getOutputStream());


                        handler.handdle(writer,request,responseWriter);//if there is an error we need to handle that if anything happen here thats 500

                        //
                        System.out.println("end of the response now we close the connection");

                        // after the message is sended i think i want to close
                        client.close();

                    }catch (IOException e) {
                        System.out.println(e.getMessage());
                        send_error(client);

                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                        send_error(client);
                    }finally {
                        //we need to close the connection
                        try {
                            client.close();
                        } catch (IOException e) {
                            //we might want to ignore this
                            throw new RuntimeException(e);
                        }
                    }


                });
                t.start();

        }
    }



    /*
    close the server
     */

    public void close() throws Exception{
        //we need to close the this server , so we need to close the listening thread , and the every thread that listen for new data
        try{
            listening_socket.close();
        }catch (Exception ex){
            System.out.println("problem when closing the listening socket");
            System.out.println("error:"+ex.getMessage());
        }

    }


    void send_error(Socket client){

        try{
            Response response=new Response();
            response.build_header(0);
            response.write_first_line(State_response.SERVER_ERROR,client.getOutputStream());
            response.write_headers(client.getOutputStream());
        }catch (Exception ex){
            System.out.println("there is an error");
            return ;
        }

    }


    void send_error_handler(Socket socket,HandlerError error){
        try{
            Response response=new Response();
            response.build_header(error.response.getBytes().length);
            response.write_first_line(error.state,socket.getOutputStream());
            response.write_headers(socket.getOutputStream());
            socket.getOutputStream().write(error.response.getBytes());
            socket.close();
        }catch (Exception ex){
            System.out.println("there is an error");
            return ;
        }

    }



    public void handle(Socket socket) throws Exception{
        // i want to return a response to the client , so i need the connection

        Response response=new Response();
        response.write_first_line(State_response.OK,socket.getOutputStream());
        response.write_headers(socket.getOutputStream());

        //then we need to close the connection
        socket.close();
    }




}
