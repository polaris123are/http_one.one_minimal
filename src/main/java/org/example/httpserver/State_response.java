package org.example.httpserver;

public enum State_response{
    OK(200),
    NOT_FOUND(400),
    SERVER_ERROR(500);

    //here we define how this will be understanded

    private int code;
    State_response(int code){
        this.code=code;
    }

    public int getCode(){
        return this.code;
    }


}