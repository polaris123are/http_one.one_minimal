package org.example.httpserver;

public class HandlerError {

    public State_response state;
    public String response;

    public HandlerError(State_response state,String response){
        this.response=response;
        this.state=state;
    }


}
