package org.example.tcplistenner.request.header;

import org.example.tcplistenner.globale.Variables;
import org.example.tcplistenner.helpers.ByteHelpers;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class Headers {
    byte[] space=" ".getBytes();
    public Map<String,String> field_names;

    public boolean done=false;

    public Headers(){
        field_names=new HashMap<String,String>();
    }

    public void setContent_length(int size){
        field_names.put("content-length".toLowerCase(),String.valueOf(size));
    }
    public void add_new_trailer(String trailer){
        if(field_names.containsKey("trailer")){
            String values =field_names.get("trailer")+", "+trailer;
        }
        field_names.put("trailer",trailer);
    }

    public void set_type(String type){
        field_names.put("content-type",type);
    }

    public boolean set(String fieldname,String value)  {
        fieldname=fieldname.toLowerCase().trim().replace(" ","");
        try {
            validate_fieldname(fieldname);
        }catch (Exception exception){
            return false;
        }
        this.field_names.put(fieldname,value);
        return true;
    }




    /*
    * we could return bool that says if the header parsing is done
    * we could also return the number of byte parsed
    * in the case of bool then the we need to check if the
    * */


    public String  Get(String data) throws Exception{
        if(!this.field_names.containsKey(data.toLowerCase())){
            throw new Exception("this key not exist");
        }
        return this.field_names.get(data.toLowerCase());
    }



    public int parse(byte[] data) throws Exception{
        /*
        whats happen in the case of there is like 2 headers somthing like data\r\ndata\r\n
         */


        int readed=0;
        int result=0;

        /*
        i do not need to return nothing
        while there some data
         */
        while(!this.done){

            result=process_one_header(new String(data,readed,data.length-readed));

            System.out.println("out of processissing "+result );

            if(result==0){
                return 0;
            }


            readed=result+readed;

        }

        return readed;
    }


    /*
    if we parsed then its >0;
    if its not parsed then its just 0 ;
    we gonna parse one header by one header
     */
    int  process_one_header(String header) throws Exception {
        System.out.println(Arrays.toString(header.getBytes()));

        if(header.indexOf("\r\n")==-1){
            return 0;
        }

        if(header.indexOf("\r\n")==0){
            //we need to change the state here

            this.done=true;//this is eof end of header

            if(this.done && this.field_names.size()==0){
                throw  new Exception("empty header is not allowed");
            }
            return Variables.Separrator.getBytes().length;
        }

        String one_header=header.split(Variables.Separrator,2)[0];

        /*
        check if there is a :
         */
        if(one_header.indexOf(":")==-1) {
            throw new IllegalArgumentException("THERE A PROBLEM WITH THE STRUCTURE OF THE HEADER");
        }

        /*
        check if tHERE IS EXACTLY TWO ELEMENTS
         */
        String[] elements=one_header.split(":",2);

        if(elements[0].isEmpty()||elements[1].isEmpty()){
            throw new Exception("the key and the value need to have atleast one caractere");
        }

        if(elements[0].charAt(elements[0].length()-1)==' '){
            throw new Exception("there is a space afer the fiedname "+elements[0] );
        }

        //remove spaces at the begining and the end, remove tabs change it to lowercase
        String field_name=elements[0].trim().replace(" ","").replace("\t","").toLowerCase();

        //see if the key have the right caracters
        validate_fieldname(field_name);

        //do the same for the value
        String value=elements[1].trim().replace(" ","").replace("\t","");

        //check if already exist
        if(field_names.containsKey(field_name)){
            //if yes i want to combine this with the older field
            String current_data=field_names.get(field_name);
            value=current_data+", "+value;
        }

        //add element into the header
        this.field_names.put(field_name,value);

        //we need to return how much we processed
        return one_header.getBytes().length+Variables.Separrator.getBytes().length;
    }



    void validate_fieldname(String fieldname) throws Exception{


        // we need to say that this need to contain just the letters some special caracteres and numbers how we can write this
        if(fieldname.matches("[a-zA-Z0-9!#$%&'*+-.^_`|~]+")){
            return ;
        }

        throw new Exception("the fieldname do not contains the right caracters");

    }












}
