package com.taskflow.api.exception;

public class TaskLimitReachedException extends RuntimeException {
    public TaskLimitReachedException(String message) {
        super(message);
    }
}
