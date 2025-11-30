package org.example.tcplistenner.helpers;

public class ByteHelpers {




    /*
    return the position of a sequennce in of bytes in a bytes array
     */
    public static int Indexof(byte[] data,byte[] key){

        boolean found;
        int i=0;//start of the data
        int size_of_key=key.length;
        int size_of_data=data.length;

        if(key.length>data.length){
            return -1;
        }

        //remember the last element is not included , the first is

        while(i+size_of_key<=size_of_data){

            found=true;

            for(int j=0;j<size_of_key;j++){

                if(data[i+j]!=key[j]){
                        i++;
                        found=false;
                        break;
                    }

            }

            if(found){
                return i;
            }
        }

        return -1;

    }


}
