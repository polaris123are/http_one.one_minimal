package org.example.tcplistenner.request;






public class RequestLine {
    String httpversion;
    String methode;
    String requesttarget;



    public RequestLine() {

    }

    public void setHttpversion(String httpversion) {
        this.httpversion = httpversion;
    }

    public void setMethode(String methode) {
        this.methode = methode;
    }

    public void setRequesttarget(String requesttarget) {
        this.requesttarget = requesttarget;
    }


    public String getHttpversion() {
        return httpversion;
    }

    public String getMethode() {
        return methode;
    }

    public String getRequesttarget() {
        return requesttarget;
    }
}
