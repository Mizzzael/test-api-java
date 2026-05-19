package com.example.test_java_api.domains.User.enums;

public enum UserAssignment {

    EMPLOYEE(0, "Funcionário"),
    MANAGER(1, "Gerente");

    private final int code;
    private final String description;

    UserAssignment(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static UserAssignment fromCode(int code) {
        for (UserAssignment assignment : values()) {
            if (assignment.code == code) {
                return assignment;
            }
        }
        throw new IllegalArgumentException("Invalid assignment code: " + code);
    }
}