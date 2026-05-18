package com.example.test_java_api.domains.Project.enums;

public enum ProjectStatus {

    UNDER_ANALYSIS(0, "Em análise"),
    ANALYSIS_DONE(1, "Análise realizada"),
    ANALYSIS_APPROVED(2, "Análise aprovada"),
    STARTED(3, "Iniciado"),
    PLANNED(4, "Planejado"),
    IN_PROGRESS(5, "Em andamento"),
    CLOSED(6, "Encerrado"),
    CANCELLED(7, "Cancelado");

    private final int code;
    private final String description;

    ProjectStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    // Buscar enum pelo código
    public static ProjectStatus fromCode(int code) {
        for (ProjectStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status code: " + code);
    }
}
