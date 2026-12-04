package com.taskflow.api.model;

import java.util.Locale;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum AccountRole {
    USER,
    ADMIN,
    DEVELOPER;

    @JsonCreator
    public static AccountRole fromJson(String value) {
        return valueOf(value.toUpperCase(Locale.ROOT));
    }
}
