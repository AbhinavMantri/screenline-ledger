package com.screenline.ledger.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ScreeningControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void returnsBestMatchDecisionAndAmountReasonCode() throws Exception {
        mockMvc.perform(post("/api/v1/screen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" Asterion Harbor Holdings, Ltd. ","amount":1234.56,"currency":"USD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("BLOCK"))
                .andExpect(jsonPath("$.bestMatchId").value("WL-001"))
                .andExpect(jsonPath("$.similarity").value(1.0))
                .andExpect(jsonPath("$.reasonCodes[0]").value("MEDIUM_AMOUNT"))
                .andExpect(jsonPath("$.screenedName").value("asterion harbor holdings ltd"));
    }

    @Test
    void roundsSimilarityToTwoDecimalsForASingleCharacterSubstitution() throws Exception {
        mockMvc.perform(post("/api/v1/screen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asterion Harbor Holdings, Lxd.","amount":100,"currency":"USD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("BLOCK"))
                .andExpect(jsonPath("$.bestMatchId").value("WL-001"))
                .andExpect(jsonPath("$.similarity").value(0.96));
    }

    @Test
    void returnsNullBestMatchIdWhenNoWatchlistEntryMeetsCandidateThreshold() throws Exception {
        mockMvc.perform(post("/api/v1/screen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"zzzzzzzzzzzzzzzzzzzzzzzz","amount":100,"currency":"USD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("CLEAR"))
                .andExpect(jsonPath("$.bestMatchId").value(nullValue()));
    }

    @Test
    void returnsJsonBadRequestForBlankName() throws Exception {
        mockMvc.perform(post("/api/v1/screen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"   ","amount":100,"currency":"USD"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void returnsJsonBadRequestForNegativeAmount() throws Exception {
        mockMvc.perform(post("/api/v1/screen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asterion Harbor Holdings","amount":-1,"currency":"USD"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void storesScreeningAndReturnsItFromHistoryAndDetailEndpoints() throws Exception {
        mockMvc.perform(post("/api/v1/screen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asterion Harbor Holdings","amount":1234.56,"currency":"USD"}
                                """))
                .andExpect(status().isOk());

        String history = mockMvc.perform(get("/api/v1/screenings"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode latest = objectMapper.readTree(history).get(0);
        String id = latest.get("id").asText();

        assertEquals("asterion harbor holdings", latest.get("screenedName").asText());
        assertTrue(latest.hasNonNull("createdAt"));
        assertEquals("REVIEW", latest.get("decision").asText());
        assertEquals("MEDIUM_AMOUNT", latest.get("reasonCodes").get(0).asText());
        mockMvc.perform(get("/api/v1/screenings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.amount").value(1234.56))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.narrative").value(
                        "Screening resulted in REVIEW with a similarity score of 0.86 and reason codes MEDIUM_AMOUNT."));
    }

    @Test
    void returnsJsonNotFoundForUnknownScreeningId() throws Exception {
        mockMvc.perform(get("/api/v1/screenings/{id}", "00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(
                        "Screening not found: 00000000-0000-0000-0000-000000000000"));
    }
}
