package com.shopstream.orderservice.exception;

public class DownstreamHttpException extends RuntimeException {

    private final String service;
    private final int status;

    public DownstreamHttpException(String service, int status) {
        super("The " + service + " service answered with HTTP " + status);
        this.service = service;
        this.status = status;
    }

    public String getService() {
        return service;
    }

    public int getStatus() {
        return status;
    }
}
