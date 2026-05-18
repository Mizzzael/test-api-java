package com.example.test_java_api.domains.Member.enums;

public enum MemberAssignment {

    EMPLOYEE(0, "Funcionário"),
    MANAGER(1, "Gerente");

    private final int code;
    private final String description;

    MemberAssignment(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static MemberAssignment fromCode(int code) {
        for (MemberAssignment assignment : values()) {
            if (assignment.code == code) {
                return assignment;
            }
        }
        throw new IllegalArgumentException("Invalid assignment code: " + code);
    }
}