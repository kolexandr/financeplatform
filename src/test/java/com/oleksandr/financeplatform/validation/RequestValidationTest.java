package com.oleksandr.financeplatform.validation;

import com.oleksandr.financeplatform.dto.auth.RegisterUserRequest;
import com.oleksandr.financeplatform.dto.budget.BudgetRequest;
import com.oleksandr.financeplatform.dto.transaction.TransactionRequest;
import com.oleksandr.financeplatform.entity.TransactionType;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class RequestValidationTest {
    @Test
    void moneyRejectsRoundingOverflowAndNonPositiveValues() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            for (String value : new String[]{"0.001", "12.345", "100000000000000000.00", "0", "-1"}) {
                var amount = new BigDecimal(value);
                assertThat(validator.validate(new BudgetRequest(1L, amount, YearMonth.of(2026, 1)))).isNotEmpty();
                assertThat(validator.validate(new TransactionRequest(1L, "Bank", amount,
                        TransactionType.EXPENSE, LocalDate.of(2026, 1, 1), null))).isNotEmpty();
            }
            assertThat(validator.validate(new BudgetRequest(1L,
                    new BigDecimal("99999999999999999.99"), YearMonth.of(2026, 1)))).isEmpty();
        }
    }

    @Test
    void passwordLimitCountsUtf8Bytes() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertThat(validator.validate(new RegisterUserRequest("user@example.com", "é".repeat(36)))).isEmpty();
            assertThat(validator.validate(new RegisterUserRequest("user@example.com", "é".repeat(37)))).isNotEmpty();
            assertThat(validator.validate(new RegisterUserRequest("user@example.com", "a".repeat(72)))).isEmpty();
        }
    }
}
