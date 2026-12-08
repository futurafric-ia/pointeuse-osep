package com.futurafric.pointeuse;

import com.futurafric.pointeuse.entity.DepartmentEntity;
import com.futurafric.pointeuse.entity.EmployeEntity;
import com.futurafric.pointeuse.repositories.DepartmentRepository;
import com.futurafric.pointeuse.repositories.EmployeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdmsAndRestApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeRepository employeRepository;

    @Test
    void fullSenseFace3aWorkflowWithSpecializedDtosAndMapStruct() throws Exception {
        // 1. Créer un service OSEP : la réponse ne contient QUE les données nécessaires (pas de champs d'audit)
        MvcResult deptRes = mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "DRH",
                                  "name": "Coordination RH"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.code").value("DRH"))
                .andExpect(jsonPath("$.createdBy").doesNotExist())
                .andExpect(jsonPath("$.createdDate").doesNotExist())
                .andReturn();
        Long deptId = extractId(deptRes.getResponse().getContentAsString());

        // Vérifier que l'audit JPA est bien enregistré en base de données
        DepartmentEntity savedDept = departmentRepository.findById(deptId).orElseThrow();
        assertThat(savedDept.getCreatedBy()).isEqualTo("SYSTEM");
        assertThat(savedDept.getCreatedDate()).isNotNull();

        // 2. Créer un horaire standard
        MvcResult schedRes = mockMvc.perform(post("/api/v1/schedules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Horaire OSEP",
                                  "startTime": "08:00:00",
                                  "endTime": "16:30:00",
                                  "graceMinutes": 15,
                                  "isDefault": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Long schedId = extractId(schedRes.getResponse().getContentAsString());

        // 3. Créer un employé : vue détaillée sans champs techniques d'audit
        MvcResult empRes = mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "matricule": "OSEP-001",
                                  "devicePin": "1024",
                                  "firstName": "Amadou",
                                  "lastName": "Diallo",
                                  "email": "a.diallo@osep.org",
                                  "departmentId": %d,
                                  "scheduleId": %d,
                                  "cardNumber": "00123456"
                                }
                                """.formatted(deptId, schedId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.departmentName").value("Coordination RH"))
                .andExpect(jsonPath("$.scheduleName").value("Horaire OSEP"))
                .andExpect(jsonPath("$.createdBy").doesNotExist())
                .andExpect(jsonPath("$.lastModifiedBy").doesNotExist())
                .andReturn();
        Long empId = extractId(empRes.getResponse().getContentAsString());

        EmployeEntity savedEmp = employeRepository.findById(empId).orElseThrow();
        assertThat(savedEmp.getCreatedBy()).isEqualTo("SYSTEM");
        assertThat(savedEmp.getLastModifiedBy()).isEqualTo("SYSTEM");

        // Vérifier la vue allégée sur la liste des employés (EmployeSummaryResponse)
        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].fullName").value("Amadou Diallo"))
                .andExpect(jsonPath("$.content[0].email").doesNotExist())
                .andExpect(jsonPath("$.content[0].cardNumber").doesNotExist());

        // 4. Handshake de la SenseFace 3A avec en-tête natif Accept: application/push + vérification DeviceResponse
        mockMvc.perform(get("/iclock/cdata")
                        .param("SN", "SENSEFACE3A_01")
                        .param("pushver", "2.4.1")
                        .header("Accept", "application/push"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("GET OPTION FROM: SENSEFACE3A_01")))
                .andExpect(content().string(containsString("Realtime=1")));

        mockMvc.perform(get("/iclock/ping")
                        .param("SN", "SENSEFACE3A_01")
                        .header("Accept", "application/push"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));

        mockMvc.perform(post("/iclock/registry")
                        .param("SN", "SENSEFACE3A_01")
                        .header("Accept", "application/push"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("RegistryCode=SENSEFACE3A_01")));

        mockMvc.perform(post("/iclock/push")
                        .param("SN", "SENSEFACE3A_01")
                        .header("Accept", "application/push"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SessionID=")))
                .andExpect(content().string(containsString("ServerVersion=3.1.2")));

        // Tester un pointage Push v3.1.2 temps réel (table=rtlog)
        mockMvc.perform(post("/iclock/cdata")
                        .param("SN", "SENSEFACE3A_01")
                        .param("table", "rtlog")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("time=2026-12-08 08:05:00\tpin=1024\tinoutstatus=0\tverifytype=15\n"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));

        mockMvc.perform(get("/api/v1/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].serialNumber").value("SENSEFACE3A_01"))
                .andExpect(jsonPath("$[0].online").value(true))
                .andExpect(jsonPath("$[0].attlogStamp").doesNotExist())
                .andExpect(jsonPath("$[0].ipAddress").doesNotExist());

        // 5. Créer un deuxième employé (PIN 9999) puis envoyer un lot ATTLOG (visage=15, empreinte=1, carte=4)
        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "matricule": "OSEP-002",
                                  "devicePin": "9999",
                                  "firstName": "Amina",
                                  "lastName": "Moussa",
                                  "departmentId": %d
                                }
                                """.formatted(deptId)))
                .andExpect(status().isCreated());

        String attlogBody = "1024\t2026-12-07 08:02:00\t0\t15\t0\t0\t0\n"
                + "1024\t2026-12-07 16:40:00\t1\t1\t0\t0\t0\n"
                + "9999\t2026-12-07 08:25:00\t0\t4\t0\t0\t0\n";

        mockMvc.perform(post("/iclock/cdata")
                        .param("SN", "SENSEFACE3A_01")
                        .param("table", "ATTLOG")
                        .param("Stamp", "1001")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(attlogBody))
                .andExpect(status().isOk())
                .andExpect(content().string("OK:3"));

        // 6. Vérifier la vue essentielle des pointages (PunchResponse : pas de champs techniques bruts)
        mockMvc.perform(get("/api/v1/punches").param("employeeId", empId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].employeeFullName").value("Amadou Diallo"))
                .andExpect(jsonPath("$.content[0].createdBy").doesNotExist())
                .andExpect(jsonPath("$.content[0].workCode").doesNotExist());

        // 7. Vérifier l'idempotence : renvoyer le même paquet doit retourner OK:0 sans doublon
        mockMvc.perform(post("/iclock/cdata")
                        .param("SN", "SENSEFACE3A_01")
                        .param("table", "ATTLOG")
                        .param("Stamp", "1001")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(attlogBody))
                .andExpect(status().isOk())
                .andExpect(content().string("OK:0"));

        // 8. Synchronisation employé -> file de commandes ADMS -> polling -> ACK
        mockMvc.perform(post("/api/v1/employees/{id}/sync-device", empId))
                .andExpect(status().isAccepted());

        MvcResult pollRes = mockMvc.perform(get("/iclock/getrequest").param("SN", "SENSEFACE3A_01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("DATA UPDATE USERINFO PIN=1024")))
                .andReturn();

        String pollBody = pollRes.getResponse().getContentAsString();
        Matcher m = Pattern.compile("C:(\\d+):").matcher(pollBody);
        assertThat(m.find()).isTrue();
        String cmdId = m.group(1);

        mockMvc.perform(post("/iclock/devicecmd")
                        .param("SN", "SENSEFACE3A_01")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("ID=" + cmdId + "&Return=0&CMD=DATA"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));

        // 8b. Vérifier que Push v3.1.2 génère DATA UPDATE user (au lieu de USERINFO)
        mockMvc.perform(get("/iclock/cdata")
                        .param("SN", "SENSEFACE3A_V3")
                        .param("pushver", "3.1.2")
                        .header("Accept", "application/push"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/employees/{id}/sync-device", empId))
                .andExpect(status().isAccepted());

        mockMvc.perform(get("/iclock/getrequest").param("SN", "SENSEFACE3A_V3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("DATA UPDATE user ")))
                .andExpect(content().string(containsString("Pin=1024")));

        // 10. Rapport journalier et export CSV
        mockMvc.perform(get("/api/v1/reports/daily")
                        .param("date", "2026-12-07")
                        .param("departmentId", deptId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].status").value("PRESENT"))
                .andExpect(jsonPath("$[1].status").value("INCOMPLETE"))
                .andExpect(jsonPath("$[1].lateMinutes").value(25));

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("from", "2026-12-07")
                        .param("to", "2026-12-07"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("text/csv")))
                .andExpect(content().string(containsString("OSEP-001")))
                .andExpect(content().string(containsString("OSEP-002")));

        // 11. Rapport mensuel : un mois futur ne compte aucun jour absent
        mockMvc.perform(get("/api/v1/reports/monthly")
                        .param("year", "2099")
                        .param("month", "1")
                        .param("departmentId", deptId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].daysAbsent").value(0));
    }

    private Long extractId(String json) {
        Matcher m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(json);
        if (!m.find()) {
            throw new IllegalStateException("ID absent du JSON: " + json);
        }
        return Long.parseLong(m.group(1));
    }
}
