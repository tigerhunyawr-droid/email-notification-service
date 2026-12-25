package com.taimoor.notify.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
class NotificationControllerTest {

    private static final String API_KEY = "dev-secret-key-change-me";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sendInAppNotificationDeliversInAppOnly() throws Exception {
        mockMvc.perform(post("/api/v1/notifications")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":"ctrl-user-1","title":"Hi","body":"Hello",
                                 "channels":["IN_APP"]}"""))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.deliveredChannels[0]").value("IN_APP"))
                .andExpect(jsonPath("$.skippedChannels").isEmpty());
    }

    @Test
    void sendWithoutChannelsIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/notifications")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":"ctrl-user-2","title":"Hi","body":"Hello",
                                 "channels":[]}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unreadCountAndMarkAllRead() throws Exception {
        String userId = "ctrl-user-3";
        mockMvc.perform(post("/api/v1/notifications")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":"%s","title":"One","body":"Body",
                                 "channels":["IN_APP"]}""".formatted(userId)))
                .andExpect(status().isAccepted());
        mockMvc.perform(post("/api/v1/notifications")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":"%s","title":"Two","body":"Body",
                                 "channels":["IN_APP"]}""".formatted(userId)))
                .andExpect(status().isAccepted());

        mockMvc.perform(get("/api/v1/notifications/unread-count?userId=" + userId)
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(2));

        MvcResult list = mockMvc.perform(get(
                                "/api/v1/notifications?userId=" + userId + "&unreadOnly=true")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andReturn();
        String id = com.jayway.jsonpath.JsonPath.read(
                list.getResponse().getContentAsString(), "$.content[0].id");

        mockMvc.perform(patch("/api/v1/notifications/" + id + "/read")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));

        mockMvc.perform(post("/api/v1/notifications/mark-all-read?userId=" + userId)
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markedRead").value(1));
    }

    @Test
    void markMissingNotificationReadIsNotFound() throws Exception {
        mockMvc.perform(patch("/api/v1/notifications/00000000-0000-0000-0000-000000000000/read")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isNotFound());
    }
}
