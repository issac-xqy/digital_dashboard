package com.example.digital_dashboard.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("获取就业行业数据 - 返回统一格式")
    void shouldReturnIndustryData() throws Exception {
        mockMvc.perform(get("/api/v1/industry-data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(jsonPath("$.data.categories").isArray())
                .andExpect(jsonPath("$.data.values").isArray())
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    @Test
    @DisplayName("获取人员变化数据 - 返回统一格式")
    void shouldReturnPersonnelData() throws Exception {
        mockMvc.perform(get("/api/v1/personnel-data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.months").isArray())
                .andExpect(jsonPath("$.data.fans").isArray())
                .andExpect(jsonPath("$.data.visitors").isArray());
    }

    @Test
    @DisplayName("获取年龄分布数据")
    void shouldReturnAgeDistribution() throws Exception {
        mockMvc.perform(get("/api/v1/age-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.series").isArray());
    }

    @Test
    @DisplayName("获取技能数据")
    void shouldReturnSkillData() throws Exception {
        mockMvc.perform(get("/api/v1/skill-data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.skills").isArray())
                .andExpect(jsonPath("$.data.values").isArray());
    }

    @Test
    @DisplayName("获取全部原始数据")
    void shouldReturnAllRawData() throws Exception {
        mockMvc.perform(get("/api/v1/all-raw-data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.industryData").isArray())
                .andExpect(jsonPath("$.data.mapData").isArray());
    }

    @Test
    @DisplayName("Actuator 健康检查端点可用")
    void shouldExposeHealthEndpoint() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
