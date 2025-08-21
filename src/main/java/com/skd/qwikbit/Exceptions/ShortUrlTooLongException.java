package com.skd.qwikbit.Exceptions;

public class ShortUrlTooLongException extends RuntimeException{
    public ShortUrlTooLongException(String message) {
        super(message);
    }
}
