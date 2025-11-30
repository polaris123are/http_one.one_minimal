package org.example.tcplistenner.helpers;

import org.junit.Test;
import org.junit.*;

import static org.junit.Assert.assertEquals;

public class ByteHelperTest {



    @Test
    public void normal_test_indexof(){
        String element1="\r\n";
        String element2="\r\n";
        int result=ByteHelpers.Indexof(element1.getBytes(),element2.getBytes());
        assertEquals(0,result);
    }

    @Test
    public void atbegining_test_indexof(){
        String element1="\r\nasdksajdhkajds";
        String element2="\r\n";
        int result=ByteHelpers.Indexof(element1.getBytes(),element2.getBytes());
        assertEquals(0,result);
    }

    @Test
    public void at_end_test_indexof(){
        String element1="asdksajdhkajds\r\n";
        String element2="\r\n";
        int result=ByteHelpers.Indexof(element1.getBytes(),element2.getBytes());
        assertEquals(14,result);
    }

    @Test
    public void in_the_middle_test_indexof(){
        String element2="\r\n";
        String element1="asdksa\r\njdhkajds";
        int result=ByteHelpers.Indexof(element1.getBytes(),element2.getBytes());
        assertEquals(6,result);
    }


    @Test
    public void do_not_equal_test_indexof(){
        String element2="\r\n";
        String element1="\r\nasdksajdhkajds";
        int result=ByteHelpers.Indexof(element1.getBytes(),element2.getBytes());
        assertEquals(0,result);
    }

    @Test
    public void key_bigger_than_data_test_indexof(){
        String element1="\r\n";
        String element2="\r\nasdksajdhkajds";
        int result=ByteHelpers.Indexof(element1.getBytes(),element2.getBytes());
        assertEquals(-1,result);
    }

    @Test
    public void key_one_byte_test_indexof(){
        String element2="n";
        String element1="asndksajdhkajds";
        int result=ByteHelpers.Indexof(element1.getBytes(),element2.getBytes());
        assertEquals(2,result);
    }





}
