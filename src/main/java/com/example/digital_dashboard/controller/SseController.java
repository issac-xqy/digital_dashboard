package com.example.digital_dashboard.controller;

import com.example.digital_dashboard.common.ApiResponse;
import com.example.digital_dashboard.service.DataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "实时数据推送", description = "Server-Sent Events 实时推送数据更新")
public class SseController {

    private final DataService dataService;
    private final int intervalSeconds;
    // 虚拟线程已全局启用(spring.threads.virtual.enabled=true)，调度器仅负责定时触发
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().factory());

    public SseController(DataService dataService,
                         @Value("${sse.interval-seconds}") int intervalSeconds) {
        this.dataService = dataService;
        this.intervalSeconds = intervalSeconds;
    }

    @GetMapping(value = "/stream", produces = "text/event-stream;charset=UTF-8")
    @Operation(summary = "实时数据流", description = "每30秒推送全部仪表盘数据，使用 SSE 协议实现服务端主动推送")
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(0L);

        scheduler.scheduleAtFixedRate(() -> {
            try {
                Map<String, Object> data = Map.of(
                        "industry", dataService.getIndustryData(),
                        "personnel", dataService.getPersonnelData(),
                        "ageDistribution", dataService.getAgeDistribution(),
                        "skill", dataService.getSkillData(),
                        "playback", dataService.getPlaybackData(),
                        "region", dataService.getRegionData(),
                        "map", dataService.getMapData()
                );
                emitter.send(SseEmitter.event()
                        .name("dashboard-update")
                        .data(ApiResponse.success(data)));
            } catch (IOException e) {
                emitter.completeWithError(e);
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event()
                            .name("error")
                            .data(e.getMessage()));
                } catch (IOException ex) {
                    emitter.completeWithError(ex);
                }
            }
        }, 0, intervalSeconds, TimeUnit.SECONDS);

        emitter.onCompletion(() -> {});
        emitter.onError(e -> {});
        emitter.onTimeout(() -> {});

        return emitter;
    }
}
