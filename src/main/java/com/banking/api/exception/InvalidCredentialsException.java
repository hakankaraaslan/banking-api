package com.banking.api.exception;

public class InvalidCredentialsException extends RuntimeException {

    /** Same message for both cases, so that nobody can find out which emails are registered. */
    public InvalidCredentialsException() {
        super("Email or password is incorrect");
    }
}
