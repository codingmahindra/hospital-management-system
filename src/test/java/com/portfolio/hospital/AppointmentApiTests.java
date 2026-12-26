package com.portfolio.hospital;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AppointmentApiTests {
    private static final String SCHEDULER_PASSWORD=UUID.randomUUID().toString();
    private static final String READER_PASSWORD=UUID.randomUUID().toString();
    private static final String TEST_KEY;
    static {
        byte[] key=new byte[32];
        new SecureRandom().nextBytes(key);
        TEST_KEY=Base64.getEncoder().encodeToString(key);
    }
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @DynamicPropertySource static void config(DynamicPropertyRegistry registry){
        registry.add("DEMO_SCHEDULER_PASSWORD",()->SCHEDULER_PASSWORD);
        registry.add("DEMO_READER_PASSWORD",()->READER_PASSWORD);
        registry.add("JWT_SECRET",()->TEST_KEY);
    }
    private String token(String user,String password)throws Exception{
        String response=mvc.perform(post("/api/auth/token").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("username",user,"password",password))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer "+mapper.readTree(response).get("accessToken").asText();
    }
    private String scheduler()throws Exception{return token("scheduler",SCHEDULER_PASSWORD);}
    private String reader()throws Exception{return token("reader",READER_PASSWORD);}
    private static final String DIRECTORY="/api/appointments/directory";
    private static final String APPOINTMENTS="/api/appointments";
    private void register(String auth,String visitor,String doctor)throws Exception{
        mvc.perform(post(DIRECTORY+"/patients").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("code",visitor,"displayName","Demo visitor"))))
                .andExpect(status().isCreated());
        mvc.perform(post(DIRECTORY+"/doctors").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("code",doctor,"displayName","Demo doctor","specialty","General"))))
                .andExpect(status().isCreated());
    }
    private String appointment(String visitor,String doctor,LocalDateTime slot)throws Exception{
        return mapper.writeValueAsString(Map.of("visitorCode",visitor,"providerCode",doctor,"slot",slot.toString()));
    }
    @Test void duplicateProviderSlotReturnsConflict()throws Exception{
        String auth=scheduler(); register(auth,"TEST-P1","TEST-D1");
        String payload=appointment("TEST-P1","TEST-D1",LocalDate.now().plusDays(2).atTime(10,0));
        mvc.perform(post(APPOINTMENTS).header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated());
        mvc.perform(post(APPOINTMENTS).header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isConflict());
    }
    @Test void rejectsInvalidRequest()throws Exception{
        mvc.perform(post(APPOINTMENTS).header("Authorization",scheduler()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
    @Test void unknownAppointmentReturns404()throws Exception{
        mvc.perform(get(APPOINTMENTS+"/999999").header("Authorization",reader())).andExpect(status().isNotFound());
    }
    @Test void anonymousRequestIsUnauthorized()throws Exception{
        mvc.perform(get(APPOINTMENTS)).andExpect(status().isUnauthorized());
    }
    @Test void readerCannotWrite()throws Exception{
        mvc.perform(post(APPOINTMENTS).header("Authorization",reader()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }
    @Test void invalidPasswordIsUnauthorized()throws Exception{
        mvc.perform(post("/api/auth/token").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"scheduler\",\"password\":\"incorrect\"}")).andExpect(status().isUnauthorized());
    }
    @Test void unregisteredCodesAreRejected()throws Exception{
        mvc.perform(post(APPOINTMENTS).header("Authorization",scheduler()).contentType(MediaType.APPLICATION_JSON)
                .content(appointment("MISSING-P","MISSING-D",LocalDate.now().plusDays(2).atTime(11,0))))
                .andExpect(status().isBadRequest());
    }
    @Test void directoryRegistrationAndUpdate()throws Exception{
        String auth=scheduler(); register(auth,"TEST-P2","TEST-D2");
        mvc.perform(patch(DIRECTORY+"/doctors/TEST-D2").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"displayName\":\"Demo doctor updated\",\"specialty\":\"Cardiology\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.specialty").value("Cardiology"));
        mvc.perform(get(DIRECTORY+"/doctors/TEST-D2").header("Authorization",reader()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.displayName").value("Demo doctor updated"));
        mvc.perform(post(DIRECTORY+"/patients").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"TEST-P2\",\"displayName\":\"Duplicate\"}")).andExpect(status().isConflict());
    }
    @Test void readerCannotModifyDirectory()throws Exception{
        mvc.perform(post(DIRECTORY+"/patients").header("Authorization",reader()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"TEST-P3\",\"displayName\":\"Demo visitor\"}")).andExpect(status().isForbidden());
    }
    @Test void reportFiltersByDoctorAndDate()throws Exception{
        String auth=scheduler(); register(auth,"TEST-P4","TEST-D4");
        LocalDate date=LocalDate.now().plusDays(4);
        mvc.perform(post(APPOINTMENTS).header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content(appointment("TEST-P4","TEST-D4",date.atTime(12,0)))).andExpect(status().isCreated());
        mvc.perform(get(APPOINTMENTS+"/reports").header("Authorization",reader())
                .param("providerCode","TEST-D4").param("date",date.toString()).param("timing","upcoming"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.upcoming").value(1)).andExpect(jsonPath("$.past").value(0));
        mvc.perform(get(APPOINTMENTS+"/reports").header("Authorization",reader())
                .param("providerCode","TEST-D4").param("date",date.plusDays(1).toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }
    @Test void dashboardShellPublicButReportProtected()throws Exception{
        mvc.perform(get("/dashboard")).andExpect(status().isOk());
        mvc.perform(get(APPOINTMENTS+"/reports")).andExpect(status().isUnauthorized());
    }
    @Test void tamperedBearerTokenIsRejected()throws Exception{
        String auth=reader();
        int signatureStart=auth.lastIndexOf('.')+1;
        char original=auth.charAt(signatureStart);
        char replacement=original=='A'?'B':'A';
        String tampered=auth.substring(0,signatureStart)+replacement+auth.substring(signatureStart+1);
        mvc.perform(get(APPOINTMENTS).header("Authorization",tampered)).andExpect(status().isUnauthorized());
    }
    @Test void reportRejectsUnsupportedTimingFilter()throws Exception{
        mvc.perform(get(APPOINTMENTS+"/reports").header("Authorization",reader()).param("timing","unsupported"))
                .andExpect(status().isBadRequest());
    }
}
