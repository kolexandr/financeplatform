package com.oleksandr.financeplatform.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {
    @Test
    void databaseConflictsDoNotLeakDatabaseDetails() {
        var response = new GlobalExceptionHandler().handleIntegrityViolation(
                new DataIntegrityViolationException("private SQL details"), new MockHttpServletRequest());
        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody().message()).isEqualTo("The operation conflicts with existing data");
    }
}
