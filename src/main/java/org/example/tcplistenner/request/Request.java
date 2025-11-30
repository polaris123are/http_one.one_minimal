package org.example.tcplistenner.request;

import org.example.tcplistenner.request.header.Headers;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;



public class Request {

    RequestLine request_line;
    public Headers headers;

    public byte[] body;

    int bodyreaded=0;

    String separator;


    public State state;

    public Request(){
        this.request_line=new RequestLine();
        separator="\r\n";
        this.headers=new Headers();
        this.state=State.INIT;
    }

    /*
    this will read the request line the first line  from the header
     */
    public int requestline_parse(String data_string) throws Exception{

        if(data_string.indexOf("\r\n")==-1){
            return 0;
        }


        String[] request_line = data_string.split("\r\n");

        String[] request_line_elements = request_line[0].split(" ");

        if(request_line_elements.length!=3){
            /*
            ther is an error here
             */
            throw new Exception("THE NUMBER OF ARGUMENT IS NOT WRITE ");
        }

        /*
        validate methode
        must all the caractere be in the capital letters
         */

        String methode=getmethode(request_line_elements[0]);
        /*
        validate version
         */

        String version=getversion(request_line_elements[2]);
        /*
        setting the requestline
         */

        setHttpversion(version);
        setRequesttarget(request_line_elements[1]);
        setMethode(methode);


        /*
        we need to take those bytes and transform them into a string;
         */

        return request_line[0].getBytes(StandardCharsets.UTF_8).length +"\r\n".getBytes().length;

    }



    public int parse(byte[] data) throws Exception {

        int parsed=0;
        int current=0;


        while(true) {

            if (state == State.INIT) {

                current = requestline_parse(new String(data,parsed,data.length));// how much we parsed

                if (current == 0) {
                    return 0;
                }

                this.state = State.ParsingHeaders;
                parsed=parsed+current;
                System.out.println("next state is ParsingHeaders data consumed is:" + parsed + "state is : " + this.state);


            } else if (state == State.ParsingHeaders) {

                System.out.println("starting next phase :ParsingHeaders ");

                current = headers.parse(Arrays.copyOfRange(data,parsed,data.length));

                if(current==0){
                    return parsed;
                }

                parsed=current+parsed;

                if (headers.done) {
                    System.out.println("the header is end "+headers.field_names.containsKey("content-length"));

                    if(headers.field_names.containsKey("content-length")){
                        this.state=State.ParsingBody;
                        System.out.println("next state is parsing body");
                        int size=Integer.parseInt(headers.field_names.get("content-length"));
                        System.out.println("size:"+size);
                        body=new byte[size];
                        continue;
                    }

                    this.state = State.DONE;
                    return parsed;
                }


            }else if(state==State.ParsingBody){

                int whatsleft=Integer.parseInt(headers.field_names.get("content-length"))-bodyreaded-(data.length-parsed);

                System.out.println("whatsleft"+whatsleft);

                if(whatsleft<0){
                    throw new Exception("the body is bigger than the content length");
                }

                //save ho ever we writed in the data into the body and add readed how much we readed
                System.arraycopy(data,parsed,body,bodyreaded,data.length-parsed);

                bodyreaded=data.length-parsed+bodyreaded;

                parsed=parsed+bodyreaded;


                if(bodyreaded==Integer.parseInt(headers.field_names.get("content-length"))){

                    System.out.println("done state");

                    this.state=State.DONE;
                }

                return parsed;
            }


        }





    }






    Boolean isCapitale(String methode){
        if(methode==methode.toUpperCase()){
            return true ;
        }
        return false;
    }


    String getmethode(String methode) throws Exception{
        if(!isCapitale(methode)){
            throw new Exception("al alphabets of the methode should be capitilazed");
        }

        if (!methode.matches("GET|POST|PUT|DELETE|HEAD|OPTIONS|PATCH|TRACE|CONNECT")) {
            throw new IllegalArgumentException("Invalid method or out of order");
        }

        return methode;
    }



    String getversion(String version)throws Exception{

        String[] data=version.split("/");

        if(data.length!=2){
            /*
            throw an error
             */
        }

        if(!data[0].equals("HTTP")){
            throw new Exception("error in the name of the protocole "+"this is the name that you provided:"+data[0] );
        }

        if(!data[1].equals("1.1")){
            throw  new Exception("error in the name of the version not supported yet:"+data[1]+" 1.1");
        }

        return data[1];

    }





    public void setHttpversion(String version){
        this.request_line.setHttpversion(version);
    }

    public void setMethode(String methode){
        this.request_line.setMethode(methode);
    }

    public void setRequesttarget(String source){
        this.request_line.setRequesttarget(source);
    }

    public void setRequest_line(RequestLine request_line) {
        this.request_line = request_line;
    }





    public RequestLine getRequest_line() {
        return request_line;
    }

}

