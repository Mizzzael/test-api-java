package com.example.test_java_api.domains.Project.enums;

public enum ProjectRisk {

    LOW(0, "Baixo"),
    MEDIUM(1, "Médio"),
    HIGH(2, "Alto");

    private final int code;
    private final String description;

    ProjectRisk(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static ProjectRisk fromCode(int code) {
        for (ProjectRisk risk : values()) {
            if (risk.code == code) {
                return risk;
            }
        }
        throw new IllegalArgumentException("Invalid risk code: " + code);
    }
}