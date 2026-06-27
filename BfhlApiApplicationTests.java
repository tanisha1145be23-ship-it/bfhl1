package com.bfhl.api;

import com.bfhl.api.dto.BfhlRequest;
import com.bfhl.api.dto.BfhlResponse;
import com.bfhl.api.service.BfhlServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BfhlApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BfhlServiceImpl bfhlService;

    // ── Example A ──────────────────────────────────────────────────────────────
    @Test
    void testExampleA_fullFlow() throws Exception {
        String body = "{\"data\": [\"a\", \"1\", \"334\", \"4\", \"R\", \"$\"]}";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.odd_numbers[0]").value("1"))
                .andExpect(jsonPath("$.even_numbers").isArray())
                .andExpect(jsonPath("$.alphabets").isArray())
                .andExpect(jsonPath("$.special_characters[0]").value("$"))
                .andExpect(jsonPath("$.sum").value("339"))
                .andExpect(jsonPath("$.concat_string").value("Ra"));
    }

    // ── Example B ──────────────────────────────────────────────────────────────
    @Test
    void testExampleB_fullFlow() throws Exception {
        String body = "{\"data\": [\"2\", \"a\", \"y\", \"4\", \"&\", \"-\", \"*\", \"5\", \"92\", \"b\"]}";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.sum").value("103"))
                .andExpect(jsonPath("$.concat_string").value("ByA"));
    }

    // ── Example C ──────────────────────────────────────────────────────────────
    @Test
    void testExampleC_fullFlow() throws Exception {
        String body = "{\"data\": [\"A\", \"ABCD\", \"DOE\"]}";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.odd_numbers").isEmpty())
                .andExpect(jsonPath("$.even_numbers").isEmpty())
                .andExpect(jsonPath("$.sum").value("0"))
                .andExpect(jsonPath("$.concat_string").value("EoDdCbAa"));
    }

    // ── Service unit tests ────────────────────────────────────────────────────

    @Test
    void testOddEvenSeparation() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("1", "2", "3", "4", "5"));
        BfhlResponse res = bfhlService.processData(req);
        assertEquals(List.of("1", "3", "5"), res.getOddNumbers());
        assertEquals(List.of("2", "4"), res.getEvenNumbers());
        assertEquals("15", res.getSum());
    }

    @Test
    void testAlphabetsUppercase() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("a", "b", "C"));
        BfhlResponse res = bfhlService.processData(req);
        assertEquals(List.of("A", "B", "C"), res.getAlphabets());
    }

    @Test
    void testSpecialCharacters() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("@", "#", "!"));
        BfhlResponse res = bfhlService.processData(req);
        assertEquals(List.of("@", "#", "!"), res.getSpecialCharacters());
    }

    @Test
    void testSumIsZeroForNoNumbers() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("a", "b", "&"));
        BfhlResponse res = bfhlService.processData(req);
        assertEquals("0", res.getSum());
    }

    @Test
    void testUserIdFormat() {
        BfhlRequest req = new BfhlRequest(List.of("1"));
        BfhlResponse res = bfhlService.processData(req);
        // user_id must match pattern: name_ddmmyyyy (all lowercase)
        assertTrue(res.getUserId().matches("[a-z_]+_\\d{8}"),
                "user_id format invalid: " + res.getUserId());
    }

    @Test
    void testIsSuccessTrue() {
        BfhlRequest req = new BfhlRequest(List.of("x"));
        BfhlResponse res = bfhlService.processData(req);
        assertTrue(res.isSuccess());
    }

    @Test
    void testEmptyDataArray() throws Exception {
        String body = "{\"data\": []}";
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.sum").value("0"));
    }

    @Test
    void testMissingDataField_returnsBadRequest() throws Exception {
        String body = "{}";
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    void testMalformedJson_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("NOT_JSON"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testNumbersReturnedAsStrings() {
        BfhlRequest req = new BfhlRequest(List.of("1", "2"));
        BfhlResponse res = bfhlService.processData(req);
        // All number lists must contain string values
        res.getOddNumbers().forEach(n -> assertNotNull(n));
        res.getEvenNumbers().forEach(n -> assertNotNull(n));
    }

    @Test
    void testConcatStringExampleA() {
        // a, R  →  reversed = R, a  →  alternating = R(upper), a(lower) = "Ra"
        BfhlRequest req = new BfhlRequest(Arrays.asList("a", "1", "334", "4", "R", "$"));
        BfhlResponse res = bfhlService.processData(req);
        assertEquals("Ra", res.getConcatString());
    }

    @Test
    void testMultiCharAlphaItems() {
        // "ABCD" → alphabets contains "ABCD" (treated as one item)
        BfhlRequest req = new BfhlRequest(List.of("ABCD"));
        BfhlResponse res = bfhlService.processData(req);
        assertTrue(res.getAlphabets().contains("ABCD"));
    }
}
