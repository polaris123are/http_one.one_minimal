package org.example.tcplistenner.request;
import org.example.tcplistenner.Readerio;
import org.junit.Test;
import org.junit.*;

import java.io.*;
import java.lang.reflect.Array;
import java.nio.charset.Charset;

import static org.junit.Assert.*;




public class Request_Test {




    @Test
    public void good_request() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        InputStream re=new Chunk_Reader(5,"GET / HTTP/1.1\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nAccept: */*\r\n\r\n".getBytes(Charset.defaultCharset()));
        Readerio reader=new Readerio(re);

        Request request=reader.read();

        /* all data are there */
        assertNotNull(request.getRequest_line());
        assertNotNull(request.getRequest_line().getHttpversion());
        assertNotNull(request.getRequest_line().getMethode());
        assertNotNull(request.getRequest_line().getRequesttarget());

        /* all data are right*/
        assertEquals("GET",request.getRequest_line().getMethode());
        assertEquals("1.1",request.getRequest_line().getHttpversion());
        assertEquals("/",request.getRequest_line().getRequesttarget());
        assertEquals("localhost:42069",request.headers.field_names.get("host"));
        assertEquals("curl/7.81.0",request.headers.field_names.get("user-agent"));
        assertEquals("*/*",request.headers.field_names.get("accept"));



    }

    @Test
    public void empty_headers_request() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        InputStream re=new Chunk_Reader(5,"GET / HTTP/1.1\r\n\r\nUser-Agent: curl/7.81.0\r\nAccept: */*\r\n\r\n".getBytes(Charset.defaultCharset()));
        Readerio reader=new Readerio(re);



       //when there is no header , the parser will interpret that as a end of the request so he wouldnt do anithing , we need to detect that the header do not exist
        assertThrows(Exception.class, ()->reader.read());

    }

    @Test
    public void malformed_header_request() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        InputStream re=new Chunk_Reader(5,"GET / HTTP/1.1\r\nHost :localhost:42069\r\nUser-Agent: curl/7.81.0\r\nAccept: */*\r\n\r\n".getBytes(Charset.defaultCharset()));
        Readerio reader=new Readerio(re);


        //the exception is for the malformated , and illigal things
        assertThrows(Exception.class,()->reader.read());


        //check for the exeception




    }

    @Test
    public void Duplicated_header_request() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        InputStream re=new Chunk_Reader(5,"GET / HTTP/1.1\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nUser-Agent: curl/7.82\r\n\r\n".getBytes(Charset.defaultCharset()));
        Readerio reader=new Readerio(re);

        Request request=reader.read();

        /* all data are there */
        assertNotNull(request.getRequest_line());
        assertNotNull(request.getRequest_line().getHttpversion());
        assertNotNull(request.getRequest_line().getMethode());
        assertNotNull(request.getRequest_line().getRequesttarget());

        /* all data are right*/
        assertEquals("GET",request.getRequest_line().getMethode());
        assertEquals("1.1",request.getRequest_line().getHttpversion());
        assertEquals("/",request.getRequest_line().getRequesttarget());
        assertEquals("localhost:42069",request.headers.field_names.get("host"));
        assertEquals("curl/7.81.0, curl/7.82",request.headers.field_names.get("user-agent"));


    }

    @Test
    public void test_if_body_works_request() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        InputStream re=new Chunk_Reader(5,"GET / HTTP/1.1\r\nContent-Length: 13\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nUser-Agent: curl/7.82\r\n\r\nhello world!\n".getBytes(Charset.defaultCharset()));
        Readerio reader=new Readerio(re);

        Request request=reader.read();

        /* all data are there */
        assertNotNull(request.getRequest_line());
        assertNotNull(request.getRequest_line().getHttpversion());
        assertNotNull(request.getRequest_line().getMethode());
        assertNotNull(request.getRequest_line().getRequesttarget());

        /* all data are right*/
        assertEquals("GET",request.getRequest_line().getMethode());
        assertEquals("1.1",request.getRequest_line().getHttpversion());
        assertEquals("/",request.getRequest_line().getRequesttarget());
        assertEquals("localhost:42069",request.headers.field_names.get("host"));
        assertEquals("curl/7.81.0, curl/7.82",request.headers.field_names.get("user-agent"));

        assertEquals("hello world!\n",new String(request.body));
    }


    @Test
    public void test_when_content_equals_zero_works_request() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        InputStream re=new Chunk_Reader(5,"GET / HTTP/1.1\r\nContent-Length: 0\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nUser-Agent: curl/7.82\r\n\r\n".getBytes(Charset.defaultCharset()));
        Readerio reader=new Readerio(re);

        Request request=reader.read();

        /* all data are there */
        assertNotNull(request.getRequest_line());
        assertNotNull(request.getRequest_line().getHttpversion());
        assertNotNull(request.getRequest_line().getMethode());
        assertNotNull(request.getRequest_line().getRequesttarget());

        /* all data are right*/
        assertEquals("GET",request.getRequest_line().getMethode());
        assertEquals("1.1",request.getRequest_line().getHttpversion());
        assertEquals("/",request.getRequest_line().getRequesttarget());
        assertEquals("localhost:42069",request.headers.field_names.get("host"));
        assertEquals("curl/7.81.0, curl/7.82",request.headers.field_names.get("user-agent"));

        assertEquals(0,request.body.length);
    }

    @Test
    public void content_length_is_smaller_than_body_request() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        InputStream re=new Chunk_Reader(5,"GET / HTTP/1.1\r\nContent-Length: 12\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nUser-Agent: curl/7.82\r\n\r\nhello world!\n".getBytes(Charset.defaultCharset()));
        Readerio reader=new Readerio(re);



        assertThrows(Exception.class,()->reader.read());
    }




    @Test
    public void out_of_order_request() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        Readerio reader=new Readerio(new ByteArrayInputStream("HTTP/1.1 GET /\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nAccept: */*\r\n\r\n".getBytes(Charset.defaultCharset())));
        assertThrows(IllegalArgumentException.class,()->reader.read()); //this will read all the byte in one time;

    }

    @Test
    public void Missing_End_Header_request() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        InputStream re=new Chunk_Reader(5,"GET / HTTP/1.1\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nUser-Agent: curl/7.82".getBytes(Charset.defaultCharset()));
        Readerio reader=new Readerio(re);



        //check for the exception
        //the exception is because we goona read intil all the request is send and then we will have a -1 when read wich means that we reach the eof
        assertThrows(Exception.class, ()->reader.read());

    }


    @Test
    public void fewer_arguments() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        Readerio reader=new Readerio(new ByteArrayInputStream("HTTP/1.1 /\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nAccept: */*\r\n\r\n".getBytes(Charset.defaultCharset())));

        assertThrows(Exception.class,()->reader.read());

    }

    @Test
    public void more_arguments() throws Exception{
        /*
            take a string and parse it and take from it the methode , the version and the recources
            also we need to see if its valid if its not conform the protocol structure then we need to throw and error
        */

        Readerio reader=new Readerio(new ByteArrayInputStream("HTTP/1.1 /\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nAccept: */*\r\n\r\n".getBytes(Charset.defaultCharset())));

        assertThrows(Exception.class,()->reader.read());

    }

}




