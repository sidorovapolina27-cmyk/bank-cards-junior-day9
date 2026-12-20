package com.bank.cards.task;

import com.bank.cards.support.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Задание 9.1. Выписка по карте за период.
 */
@Tag("task-9-1")
@DisplayName("Задание 9.1: GET /api/cards/{id}/statement")
class Task_9_1_StatementTest extends BaseIntegrationTest {

    @Test
    @Transactional
    @DisplayName("Выписка за январь 2026: карта, 3 операции, итоги")
    void januaryStatement() throws Exception {
        mockMvc.perform(get("/api/cards/2001/statement")
                        .param("from", "2026-01-01T00:00:00")
                        .param("to", "2026-01-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardId").value(2001))
                .andExpect(jsonPath("$.maskedPan").value("**** 1001"))
                .andExpect(jsonPath("$.cardHolderName").value("IVAN IVANOV"))
                .andExpect(jsonPath("$.productName").value("Карта Классическая"))
                .andExpect(jsonPath("$.currencyCode").value("RUB"))
                .andExpect(jsonPath("$.periodFrom").value("2026-01-01T00:00:00"))
                .andExpect(jsonPath("$.periodTo").value("2026-01-31T23:59:59"))
                .andExpect(jsonPath("$.transactions", hasSize(3)))
                .andExpect(jsonPath("$.transactions[0].id").value(3006))
                .andExpect(jsonPath("$.totalCredit").value(10000.00))
                .andExpect(jsonPath("$.totalDebit").value(3300.00))
                .andExpect(jsonPath("$.operationsCount").value(3));
    }

    @Test
    @Transactional
    @DisplayName("Период без операций: пустой список и нулевые итоги")
    void emptyPeriodStatement() throws Exception {
        mockMvc.perform(get("/api/cards/2001/statement")
                        .param("from", "2024-01-01T00:00:00")
                        .param("to", "2024-12-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactions", hasSize(0)))
                .andExpect(jsonPath("$.totalCredit").value(0))
                .andExpect(jsonPath("$.totalDebit").value(0))
                .andExpect(jsonPath("$.operationsCount").value(0));
    }

    @Test
    @Transactional
    @DisplayName("Перепутанные границы периода — 400 INVALID_PERIOD")
    void swappedPeriodIs400() throws Exception {
        mockMvc.perform(get("/api/cards/2001/statement")
                        .param("from", "2026-01-31T23:59:59")
                        .param("to", "2026-01-01T00:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PERIOD"));
    }

    @Test
    @Transactional
    @DisplayName("Выписка несуществующей карты — 404")
    void unknownCardIs404() throws Exception {
        mockMvc.perform(get("/api/cards/999999/statement")
                        .param("from", "2026-01-01T00:00:00")
                        .param("to", "2026-01-31T23:59:59"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CARD_NOT_FOUND"));
    }
}
