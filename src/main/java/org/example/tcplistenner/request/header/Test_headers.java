package org.example.tcplistenner.request.header;
import org.example.tcplistenner.request.header.Headers;
import org.junit.Test;
import org.junit.*;

import static org.junit.Assert.*;

public class Test_headers {


    @Test
    public void parse_normal_header() throws Exception{

        Headers headers=new Headers();
        byte[] header="Host: localhost:42069\r\n\r\n".getBytes();
        headers.parse(header);

        assertNotNull(headers.field_names);
        assertEquals(headers.field_names.size(),1);
        assertEquals(headers.field_names.containsKey("host"),true);
        assertEquals(headers.field_names.get("host"),"localhost:42069");

    }

    @Test
    public void parse_header_with_space_in_field_name() throws Exception {

        Headers headers=new Headers();
        byte[] header="Host : localhost:42069\r\n\r\n".getBytes();

        assertThrows(Exception.class,()->headers.parse(header));

    }

    @Test
    public void parse_header_with_spaces_in_field_name() throws Exception {

        Headers headers=new Headers();
        byte[] header="Host: localhost:42069               \r\n\r\n".getBytes();
        int n=headers.parse(header);
        assertNotNull(headers.field_names);
        assertEquals(headers.field_names.size(),1);
        assertEquals(headers.field_names.containsKey("host"),true);
        assertEquals(headers.field_names.get("host"),"localhost:42069");
        assertEquals(n,40);

    }
    @Test
    public void parse_header_with_multiple_field_name() throws Exception {

        Headers headers=new Headers();
        byte[] header="Host:localhost:42069 \r\nHst:localhos:42068    \r\n\r\n".getBytes();
        int n=headers.parse(header);
        assertNotNull(headers.field_names);
        assertEquals(headers.field_names.size(),2);
        assertEquals(headers.field_names.containsKey("host"),true);
        assertEquals(headers.field_names.containsKey("hst"),true);
        assertEquals(headers.field_names.get("host"),"localhost:42069");
        assertEquals(headers.field_names.get("hst"),"localhos:42068");

    }


    @Test
    public void parse_header_with_non_allowed_special_caracter() throws Exception {

        Headers headers=new Headers();
        byte[] header="H©ost:localhost:42069 \r\nHst:localhos:42068    \r\n\r\n".getBytes();
        assertThrows(Exception.class,()-> headers.parse(header));

    }

    @Test
    public void parse_header_with_allowed_special_caracter_numbers() throws Exception {

        Headers headers=new Headers();
        byte[] header="Ho!!#st:localhost:42069 \r\nHst:localhos:42068    \r\n\r\n".getBytes();
        int n=headers.parse(header);
        assertNotNull(headers.field_names);
        assertEquals(headers.field_names.size(),2);
        assertEquals(headers.field_names.containsKey("ho!!#st"),true);
        assertEquals(headers.field_names.containsKey("hst"),true);
        assertEquals(headers.field_names.get("ho!!#st"),"localhost:42069");
        assertEquals(headers.field_names.get("hst"),"localhos:42068");

    }

    @Test
    public void parse_header_with_one_key_have_multipe_values() throws Exception {

        Headers headers=new Headers();
        byte[] header="Set-Person: lane-loves-go\r\nSet-Person: prime-loves-zig\r\nSet-Person: tj-loves-ocaml\r\n\r\n".getBytes();
        int n=headers.parse(header);
        assertNotNull(headers.field_names);
        assertEquals(headers.field_names.size(),1);
        assertEquals(headers.field_names.containsKey("set-person"),true);
        assertEquals(headers.field_names.get("set-person"),"lane-loves-go, prime-loves-zig, tj-loves-ocaml");

    }

}
