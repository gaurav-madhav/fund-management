package com.example.fundmgmt;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FundApiIntegrationTest {

    @Autowired MockMvc mvc;

    private int create(String url, String json) throws Exception {
        String body = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    @Test
    void reportNetsContributionsAgainstDistributions() throws Exception {
        int fundId = create("/api/funds", "{\"name\":\"Fund A\",\"description\":\"test\"}");
        int invId = create("/api/investors", "{\"name\":\"Ann\",\"email\":\"ann@example.com\"}");

        String txn = "{\"fundId\":%d,\"investorId\":%d,\"type\":\"%s\",\"amount\":%s,\"date\":\"2024-01-15\"}";
        create("/api/transactions", txn.formatted(fundId, invId, "CONTRIBUTION", "1000"));
        create("/api/transactions", txn.formatted(fundId, invId, "DISTRIBUTION", "300"));

        String report = mvc.perform(get("/api/funds/" + fundId + "/report"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertEquals(700.0, ((Number) JsonPath.read(report, "$.balance")).doubleValue(), 0.0001);

        String invReport = mvc.perform(get("/api/investors/" + invId + "/report"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertEquals(700.0, ((Number) JsonPath.read(invReport, "$.netPosition")).doubleValue(), 0.0001);
    }

    @Test
    void rejectsNonPositiveAmount() throws Exception {
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fundId\":1,\"investorId\":1,\"type\":\"CONTRIBUTION\",\"amount\":-5,\"date\":\"2024-01-15\"}"))
                .andExpect(status().isBadRequest());
    }
}