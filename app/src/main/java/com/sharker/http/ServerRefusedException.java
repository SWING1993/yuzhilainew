package com.sharker.http;

public class ServerRefusedException extends Exception {

    public ServerRefusedException(String message) {
        super(message);
    }
}