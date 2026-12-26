package com.portfolio.hospital;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import java.time.LocalDateTime;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
class AppointmentApiTests {
    @Autowired MockMvc mvc;
    @Test void duplicateProviderSlotReturnsConflict() throws Exception {
        String slot = LocalDateTime.now().plusDays(2).withMinute(0).withSecond(0).withNano(0).toString();
        String payload = "{\"visitorCode\":\"DEMO-01\",\"providerCode\":\"PROVIDER-A\",\"slot\":\"" + slot + "\"}";
        mvc.perform(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.visitorCode").value("DEMO-01"));
        mvc.perform(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isConflict());
    }
    @Test void rejectsInvalidRequest() throws Exception {
        mvc.perform(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
    }
    @Test void unknownAppointmentReturns404() throws Exception {
        mvc.perform(get("/api/appointments/999999")).andExpect(status().isNotFound());
    }
}
