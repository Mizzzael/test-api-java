package com.example.test_java_api.domains.Project.helpers;

import com.example.test_java_api.domains.Project.enums.ProjectRisk;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
@AllArgsConstructor
public class RiskOfProjectHelper {
    public ProjectRisk getRiskByBudget(BigDecimal budget, LocalDate whenBegin, LocalDate whenNeedEnd) {
        BigDecimal smallRiskBudget = BigDecimal.valueOf(100000);
        BigDecimal mediumRiskBudget = BigDecimal.valueOf(500000);

        int smallRiskMonths = 3;
        int mediumRiskMonths = 6;

        long monthsDifference = ChronoUnit.MONTHS.between(whenBegin, whenNeedEnd);

        if (budget.intValue() <= smallRiskBudget.intValue() &&
            monthsDifference <= smallRiskMonths) {
            return ProjectRisk.LOW;
        } else if (budget.intValue() <= mediumRiskBudget.intValue() &&
            monthsDifference <= mediumRiskMonths) {
            return ProjectRisk.MEDIUM;
        }

        return ProjectRisk.HIGH;
    }
}
