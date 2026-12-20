package com.bank.cards.task;

import com.bank.cards.support.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Задание 9.2. Избранные карты: toggle + флаг в списке.
 */
@Tag("task-9-2")
@DisplayName("Задание 9.2: избранные карты")
class Task_9_2_FavoritesTest extends BaseIntegrationTest {

    @Test
    @Transactional
    @DisplayName("Первый toggle добавляет в избранное: 201 и favorite=true")
    void toggleOn() throws Exception {
        mockMvc.perform(post("/api/cards/2005/favorite").param("clientId", "1002"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.favorite").value(true));
    }

    @Test
    @Transactional
    @DisplayName("Повторный toggle убирает из избранного: 200 и favorite=false")
    void toggleOff() throws Exception {
        mockMvc.perform(post("/api/cards/2005/favorite").param("clientId", "1002"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.favorite").value(true));

        mockMvc.perform(post("/api/cards/2005/favorite").param("clientId", "1002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(false));
    }

    @Test
    @Transactional
    @DisplayName("После добавления список карт клиента показывает isFavorite")
    void listShowsFavoriteFlag() throws Exception {
        mockMvc.perform(post("/api/cards/2005/favorite").param("clientId", "1002"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/clients/1002/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.id == 2005)].isFavorite", hasItem(true)))
                .andExpect(jsonPath("$[?(@.id == 2004)].isFavorite", hasItem(false)));
    }

    @Test
    @Transactional
    @DisplayName("Toggle несуществующей карты — 404")
    void toggleUnknownCardIs404() throws Exception {
        mockMvc.perform(post("/api/cards/999999/favorite").param("clientId", "1001"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CARD_NOT_FOUND"));
    }
}
