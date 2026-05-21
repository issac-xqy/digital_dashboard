package com.example.digital_dashboard.service;

import com.example.digital_dashboard.dto.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class DataServiceImpl implements DataService {

    private final JdbcTemplate jdbc;

    public DataServiceImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private int jitter(int value) {
        double pct = (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.1;
        return (int) Math.round(value * (1.0 + pct));
    }

    /** 通用的 label/value 两列查询 */
    private List<Map<String, Object>> queryLabelValue(String table, String labelCol) {
        return jdbc.queryForList(
                "SELECT " + labelCol + ", `value` FROM " + table + " ORDER BY id");
    }

    /** 构建 NameValue 系列（饼图/地图通用） */
    private List<NameValue> buildNameValueList(List<Map<String, Object>> rows, String labelCol) {
        List<NameValue> list = new ArrayList<>();
        for (var r : rows) {
            list.add(new NameValue(
                    (String) r.get(labelCol),
                    jitter(((Number) r.get("value")).intValue())));
        }
        return list;
    }

    @Override
    public IndustryData getIndustryData() {
        var rows = jdbc.queryForList("SELECT category, `value` FROM industry_data ORDER BY id");
        List<String> categories = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (var r : rows) {
            categories.add((String) r.get("category"));
            values.add(jitter(((Number) r.get("value")).intValue()));
        }
        return new IndustryData(categories, values);
    }

    @Override
    public PersonnelData getPersonnelData() {
        var rows = jdbc.queryForList("SELECT `month`, fans, visitors FROM personnel_data ORDER BY id");
        List<String> months = new ArrayList<>();
        List<Integer> fans = new ArrayList<>();
        List<Integer> visitors = new ArrayList<>();
        for (var r : rows) {
            months.add((String) r.get("month"));
            fans.add(jitter(((Number) r.get("fans")).intValue()));
            visitors.add(jitter(((Number) r.get("visitors")).intValue()));
        }
        return new PersonnelData(months, fans, visitors);
    }

    @Override
    public AgeDistributionData getAgeDistribution() {
        return new AgeDistributionData(
                buildNameValueList(queryLabelValue("age_distribution", "age_range"), "age_range"));
    }

    @Override
    public SkillData getSkillData() {
        var rows = jdbc.queryForList("SELECT skill, `value` FROM skill_data ORDER BY id");
        List<String> skills = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (var r : rows) {
            skills.add((String) r.get("skill"));
            values.add(jitter(((Number) r.get("value")).intValue()));
        }
        return new SkillData(skills, values);
    }

    @Override
    public PlaybackData getPlaybackData() {
        var rows = jdbc.queryForList("SELECT `month`, playbacks, shares FROM playback_data ORDER BY id");
        List<String> months = new ArrayList<>();
        List<Integer> playbacks = new ArrayList<>();
        List<Integer> shares = new ArrayList<>();
        for (var r : rows) {
            months.add((String) r.get("month"));
            playbacks.add(jitter(((Number) r.get("playbacks")).intValue()));
            shares.add(jitter(((Number) r.get("shares")).intValue()));
        }
        return new PlaybackData(months, playbacks, shares);
    }

    @Override
    public RegionData getRegionData() {
        return new RegionData(
                buildNameValueList(queryLabelValue("region_data", "region"), "region"));
    }

    @Override
    public MapData getMapData() {
        return new MapData(
                buildNameValueList(queryLabelValue("map_data", "province"), "province"));
    }

    @Override
    public Map<String, Object> getAllRawData() {
        Map<String, Object> res = new HashMap<>();
        res.put("industryData", jdbc.queryForList("SELECT * FROM industry_data ORDER BY id"));
        res.put("personnelData", jdbc.queryForList("SELECT * FROM personnel_data ORDER BY id"));
        res.put("ageDistribution", jdbc.queryForList("SELECT * FROM age_distribution ORDER BY id"));
        res.put("skillData", jdbc.queryForList("SELECT * FROM skill_data ORDER BY id"));
        res.put("playbackData", jdbc.queryForList("SELECT * FROM playback_data ORDER BY id"));
        res.put("regionData", jdbc.queryForList("SELECT * FROM region_data ORDER BY id"));
        res.put("mapData", jdbc.queryForList("SELECT * FROM map_data ORDER BY id"));
        return res;
    }
}
