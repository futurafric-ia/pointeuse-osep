package com.futurafric.pointeuse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PointeuseApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoadsAndSwaggerEndpointsWork() throws Exception {
        mockMvc.perform(get("/v3/api-docs/1-api-rh-osep"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("OSEP — API Gestion des Pointages (ZKTeco SenseFace 3A)"))
                .andExpect(jsonPath("$.paths['/api/v1/punches']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/employees']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/devices']").exists());

        mockMvc.perform(get("/v3/api-docs/2-protocole-adms-zkteco"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/iclock/cdata']").exists())
                .andExpect(jsonPath("$.paths['/iclock/getrequest']").exists());
    }
}
