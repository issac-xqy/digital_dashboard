package com.example.digital_dashboard.controller;

import com.example.digital_dashboard.common.ApiResponse;
import com.example.digital_dashboard.dto.*;
import com.example.digital_dashboard.service.AnalyticsService;
import com.example.digital_dashboard.service.DataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "就业数据看板", description = "提供数字大屏所需的全部数据接口")
public class ApiController {

    private final DataService dataService;
    private final AnalyticsService analytics;

    public ApiController(DataService dataService, AnalyticsService analytics) {
        this.dataService = dataService;
        this.analytics = analytics;
    }

    @GetMapping("/industry-data")
    @Operation(summary = "就业行业分布", description = "返回各行业的就业人数数据，用于柱状图展示")
    public ApiResponse<IndustryData> industryData() {
        return ApiResponse.success(dataService.getIndustryData());
    }

    @GetMapping("/personnel-data")
    @Operation(summary = "人员变化趋势", description = "返回月度新增粉丝和游客数据，用于折线图展示")
    public ApiResponse<PersonnelData> personnelData() {
        return ApiResponse.success(dataService.getPersonnelData());
    }

    @GetMapping("/age-distribution")
    @Operation(summary = "年龄分布", description = "返回年龄范围分布数据，用于饼图展示")
    public ApiResponse<AgeDistributionData> ageDistribution() {
        return ApiResponse.success(dataService.getAgeDistribution());
    }

    @GetMapping("/skill-data")
    @Operation(summary = "技能掌握度", description = "返回各项技能的掌握百分比，用于水平柱状图展示")
    public ApiResponse<SkillData> skillData() {
        return ApiResponse.success(dataService.getSkillData());
    }

    @GetMapping("/playback-data")
    @Operation(summary = "播放量趋势", description = "返回月度播放量和转发量数据，用于面积图展示")
    public ApiResponse<PlaybackData> playbackData() {
        return ApiResponse.success(dataService.getPlaybackData());
    }

    @GetMapping("/region-data")
    @Operation(summary = "地区分布", description = "返回各城市数据分布，用于南丁格尔玫瑰图展示")
    public ApiResponse<RegionData> regionData() {
        return ApiResponse.success(dataService.getRegionData());
    }

    @GetMapping("/map-data")
    @Operation(summary = "全国分布地图", description = "返回各省大学生人数，用于中国地图热力图展示")
    public ApiResponse<MapData> mapData() {
        return ApiResponse.success(dataService.getMapData());
    }

    @GetMapping("/all-raw-data")
    @Operation(summary = "全部原始数据", description = "返回所有7张表的原始行数据，用于调试")
    public ApiResponse<Map<String, Object>> allRawData() {
        return ApiResponse.success(dataService.getAllRawData());
    }

    @GetMapping("/insights")
    @Operation(summary = "智能数据分析", description = "基于当前数据自动生成趋势洞察和建议")
    public ApiResponse<Map<String, Object>> insights() {
        return ApiResponse.success(analytics.generateInsights());
    }
}
