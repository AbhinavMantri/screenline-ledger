package com.screenline.ledger.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ScreeningControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
}
