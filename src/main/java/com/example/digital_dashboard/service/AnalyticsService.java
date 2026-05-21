package com.example.digital_dashboard.service;

import com.example.digital_dashboard.config.AiConfig;
import com.example.digital_dashboard.config.AiConfig.Provider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class AnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsService.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    private final JdbcTemplate jdbc;
    private final AiConfig aiConfig;
    private final RestClient restClient;
    private final String systemPrompt;
    private final int maxTokens;
    private final double temperature;

    public AnalyticsService(JdbcTemplate jdbc, AiConfig aiConfig, RestClient restClient,
                            @Value("${ai.system-prompt}") String systemPrompt,
                            @Value("${ai.max-tokens}") int maxTokens,
                            @Value("${ai.temperature}") double temperature) {
        this.jdbc = jdbc;
        this.aiConfig = aiConfig;
        this.restClient = restClient;
        this.systemPrompt = systemPrompt;
        this.maxTokens = maxTokens;
        this.temperature = temperature;
    }

    public Map<String, Object> generateInsights() {
        if (!aiConfig.isConfigured()) {
            return ruleBasedInsights();
        }
        try {
            var type = aiConfig.getProviderType();
            if (type == Provider.OLLAMA || type == Provider.DEEPSEEK) {
                return callOpenAiCompatible();
            }
            return callClaude();
        } catch (Exception e) {
            log.warn("AI call failed, falling back to rules: {}", e.getMessage());
            return ruleBasedInsights();
        }
    }

    // ==================== Ollama / DeepSeek (OpenAI 兼容) ====================
    private Map<String, Object> callOpenAiCompatible() {
        var data = collectAllData();
        var prompt = buildPrompt(data);

        var request = restClient.post()
                .uri(aiConfig.getBaseUrl() + "/v1/chat/completions");

        // Ollama 不需要认证，DeepSeek 需要 Bearer token
        if (getDeepSeekKey() != null && !getDeepSeekKey().isBlank()) {
            request.header("Authorization", "Bearer " + getDeepSeekKey());
        }

        var response = request.body(Map.of(
                "model", aiConfig.getModel(),
                "max_tokens", maxTokens,
                "temperature", temperature,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", prompt)
                )
        )).retrieve().body(Map.class);

        if (response == null) throw new IllegalStateException("AI 返回空响应");
        return parseOpenAiResponse(response);
    }

    // ==================== Claude (Anthropic) ====================
    private Map<String, Object> callClaude() {
        var data = collectAllData();
        var prompt = buildPrompt(data);

        var response = restClient.post()
                .uri(aiConfig.getBaseUrl() + "/v1/messages")
                .header("x-api-key", getClaudeKey())
                .header("anthropic-version", "2023-06-01")
                .body(Map.of(
                        "model", aiConfig.getModel(),
                        "max_tokens", maxTokens,
                        "temperature", temperature,
                        "system", systemPrompt,
                        "messages", List.of(Map.of("role", "user", "content", prompt))
                ))
                .retrieve()
                .body(Map.class);

        if (response == null) throw new IllegalStateException("AI 返回空响应");
        return parseClaudeResponse(response);
    }

    // ==================== 响应解析 ====================
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseOpenAiResponse(Map<String, Object> response) {
        var choices = (List<Map<String, Object>>) response.get("choices");
        String text = "";
        if (choices != null && !choices.isEmpty()) {
            var msg = (Map<String, Object>) choices.getFirst().get("message");
            if (msg != null) text = (String) msg.get("content");
        }
        return buildResult(parseLines(text));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseClaudeResponse(Map<String, Object> response) {
        var content = (List<Map<String, Object>>) response.get("content");
        var text = new StringBuilder();
        if (content != null) {
            for (var block : content) {
                if ("text".equals(block.get("type"))) text.append(block.get("text"));
            }
        }
        return buildResult(parseLines(text.toString()));
    }

    private List<String> parseLines(String text) {
        return Arrays.stream(text.split("\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private Map<String, Object> buildResult(List<String> lines) {
        var insights = new ArrayList<String>();
        String suggestion = "";
        if (lines.size() > 1) {
            insights.addAll(lines.subList(0, Math.min(lines.size() - 1, 5)));
            suggestion = lines.getLast();
        } else if (lines.size() == 1) {
            insights.add(lines.getFirst());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", aiConfig.getModel() + " · " + insights.size() + " 条洞察");
        result.put("insights", insights.isEmpty() ? List.of("AI 分析中...") : insights);
        result.put("suggestion", suggestion.isEmpty() ? "持续关注数据变化" : suggestion);
        result.put("provider", aiConfig.getProviderType().name().toLowerCase());
        result.put("model", aiConfig.getModel());
        result.put("generatedAt", System.currentTimeMillis());
        return result;
    }

    // ==================== 数据收集 ====================
    private Map<String, Object> collectAllData() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("industry", jdbc.queryForList("SELECT category, `value` FROM industry_data ORDER BY id"));
        data.put("personnel", jdbc.queryForList("SELECT `month`, fans, visitors FROM personnel_data ORDER BY id"));
        data.put("ageDistribution", jdbc.queryForList("SELECT age_range, `value` FROM age_distribution ORDER BY id"));
        data.put("skill", jdbc.queryForList("SELECT skill, `value` FROM skill_data ORDER BY id"));
        data.put("playback", jdbc.queryForList("SELECT `month`, playbacks, shares FROM playback_data ORDER BY id"));
        data.put("region", jdbc.queryForList("SELECT region, `value` FROM region_data ORDER BY id"));
        data.put("map", jdbc.queryForList("SELECT province, `value` FROM map_data ORDER BY id"));
        return data;
    }

    private String buildPrompt(Map<String, Object> data) {
        try {
            return "以下是大学生就业数字大屏的7张数据表JSON，请分析并给出洞察：\n\n"
                    + mapper.writeValueAsString(data) + "\n\n"
                    + "从行业趋势、年龄结构、技能需求、地区分布、人员增长等角度分析。";
        } catch (Exception e) { return data.toString(); }
    }

    // ==================== Key 提取 (仅从环境变量) ====================
    private String getDeepSeekKey() { return System.getenv("DEEPSEEK_API_KEY"); }
    private String getClaudeKey() { return System.getenv("ANTHROPIC_API_KEY"); }

    // ==================== 规则引擎兜底 ====================
    private Map<String, Object> ruleBasedInsights() {
        List<String> insights = new ArrayList<>();
        insights.addAll(analyzeIndustry());
        insights.addAll(analyzeAge());
        insights.addAll(analyzePlayback());
        insights.addAll(analyzeSkill());
        insights.addAll(analyzeRegion());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", "规则引擎 · " + insights.size() + " 条洞察");
        result.put("insights", insights);
        result.put("suggestion", "接入 AI 可获更深度分析，设置 DEEPSEEK_API_KEY 环境变量");
        result.put("provider", "rule-engine");
        result.put("model", "none");
        result.put("generatedAt", System.currentTimeMillis());
        return result;
    }

    // === 规则引擎辅助方法 ===
    private List<String> analyzeIndustry() {
        var rows = jdbc.queryForList("SELECT category, `value` FROM industry_data ORDER BY `value` DESC");
        if (rows.size() < 2) return List.of();
        var top = rows.getFirst();
        return List.of("就业需求最旺盛是「" + top.get("category") + "」(" + top.get("value") + " 人)");
    }

    private List<String> analyzeAge() {
        var rows = jdbc.queryForList("SELECT age_range, `value` FROM age_distribution ORDER BY id");
        var young = rows.stream().filter(r -> r.get("age_range").toString().contains("20")).findFirst();
        var total = rows.stream().mapToInt(r -> ((Number) r.get("value")).intValue()).sum();
        if (young.isPresent() && ((Number) young.get().get("value")).intValue() * 100.0 / total > 30) {
            return List.of("20-29岁占比高，人才结构年轻化");
        }
        return List.of("年龄分布较为均衡");
    }

    private List<String> analyzePlayback() {
        var rows = jdbc.queryForList("SELECT playbacks FROM playback_data ORDER BY id");
        if (rows.size() < 2) return List.of();
        var a = ((Number) rows.getLast().get("playbacks")).intValue();
        var b = ((Number) rows.get(rows.size() - 2).get("playbacks")).intValue();
        var change = (a - b) * 100.0 / Math.max(b, 1);
        return List.of("播放量环比" + (change > 0 ? "增长 " : "下降 ") + String.format("%.1f", Math.abs(change)) + "%");
    }

    private List<String> analyzeSkill() {
        var rows = jdbc.queryForList("SELECT skill, `value` FROM skill_data ORDER BY `value`");
        if (rows.isEmpty()) return List.of();
        var top = rows.getLast();
        var bottom = rows.getFirst();
        return List.of("技能「" + top.get("skill") + "」最高，" + "「" + bottom.get("skill") + "」最低需加强");
    }

    private List<String> analyzeRegion() {
        var rows = jdbc.queryForList("SELECT region, `value` FROM region_data ORDER BY `value` DESC");
        if (rows.size() < 2) return List.of();
        var top = rows.getFirst();
        return List.of("人才集中在「" + top.get("region") + "」");
    }
}
