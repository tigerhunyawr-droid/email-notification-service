package com.taimoor.notify.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class EmailControllerTest {

    private static final String API_KEY = "dev-secret-key-change-me";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void missingApiKeyIsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/emails")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"a@example.com","templateKey":"welcome",
                                 "variables":{"name":"Taimoor"}}"""))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidEmailIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/emails")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"not-an-email","templateKey":"welcome",
                                 "variables":{"name":"Taimoor"}}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));
    }

    @Test
    void unknownTemplateIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/emails")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"a@example.com","templateKey":"nope",
                                 "variables":{}}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid template request"));
    }

    @Test
    void sendWelcomeEmailReturnsAcceptedWithSentStatus() throws Exception {
        mockMvc.perform(post("/api/v1/emails")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"a@example.com","templateKey":"welcome",
                                 "variables":{"name":"Taimoor"}}"""))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("SENT"))
                .andExpect(jsonPath("$.attempts").value(1))
                .andExpect(jsonPath("$.recipient").value("a@example.com"));
    }

    @Test
    void getEmailByIdAndMissingEmail() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/emails")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"b@example.com","templateKey":"welcome",
                                 "variables":{"name":"Taimoor"}}"""))
                .andExpect(status().isAccepted())
                .andReturn();
        String id = com.jayway.jsonpath.JsonPath.read(
                created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/emails/" + id).header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recipient").value("b@example.com"));

        mockMvc.perform(get("/api/v1/emails/00000000-0000-0000-0000-000000000000")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isNotFound());
    }

    @Test
    void listEmailsFiltersByStatus() throws Exception {
        mockMvc.perform(get("/api/v1/emails?status=SENT")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }
}
