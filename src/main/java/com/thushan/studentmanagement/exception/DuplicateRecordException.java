package com.thushan.studentmanagement.exception;

public class DuplicateRecordException extends Exception {

    private static final long serialVersionUID = 1L;

    public DuplicateRecordException(String message) {
        super(message);
    }
}
