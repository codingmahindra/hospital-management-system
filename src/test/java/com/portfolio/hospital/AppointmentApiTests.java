package com.portfolio.hospital;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Base64;
import java.security.SecureRandom;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AppointmentApiTests {
    private static final String SCHEDULER_PASSWORD = UUID.randomUUID().toString();
    private static final String READER_PASSWORD = UUID.randomUUID().toString();
    private static final String TEST_KEY = key();
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    static String key() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
    @DynamicPropertySource
    static void config(DynamicPropertyRegistry registry) {
        registry.add("DEMO_SCHEDULER_PASSWORD", () -> SCHEDULER_PASSWORD);
        registry.add("DEMO_READER_PASSWORD", () -> READER_PASSWORD);
        registry.add("JWT_SECRET", () -> TEST_KEY);
    }
    private String token(String user, String password) throws Exception {
        String payload = mapper.writeValueAsString(Map.of("username", user, "password", password));
        String response = mvc.perform(post("/api/auth/token").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + mapper.readTree(response).get("accessToken").asText();
    }
    @Test
    void duplicateProviderSlotReturnsConflict() throws Exception {
        String auth = token("scheduler", SCHEDULER_PASSWORD);
        String slot = LocalDateTime.now().plusDays(2).withMinute(0).withSecond(0).withNano(0).toString();
        String payload = mapper.writeValueAsString(Map.of("visitorCode", "DEMO-01", "providerCode", "PROVIDER-A", "slot", slot));
        mvc.perform(post("/api/appointments").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.visitorCode").value("DEMO-01"));
        mvc.perform(post("/api/appointments").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isConflict());
    }

    @Test void rejectsInvalidRequest() throws Exception {
        mvc.perform(post("/api/appointments").header("Authorization",token("scheduler", SCHEDULER_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
    }
    @Test void unknownAppointmentReturns404() throws Exception {
        mvc.perform(get("/api/appointments/999999").header("Authorization",token("reader", READER_PASSWORD)))
                .andExpect(status().isNotFound());
    }
    @Test void anonymousRequestIsUnauthorized() throws Exception {
        mvc.perform(get("/api/appointments")).andExpect(status().isUnauthorized());
    }
    @Test void readerCannotWrite() throws Exception {
        String auth = token("reader", READER_PASSWORD);
        mvc.perform(get("/api/appointments").header("Authorization",auth)).andExpect(status().isOk());
        mvc.perform(post("/api/appointments").header("Authorization",auth)
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
    }
    @Test void invalidPasswordIsUnauthorized() throws Exception {
        String payload = mapper.writeValueAsString(Map.of("username","reader","password",UUID.randomUUID().toString()));
        mvc.perform(post("/api/auth/token").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isUnauthorized());
    }
}
