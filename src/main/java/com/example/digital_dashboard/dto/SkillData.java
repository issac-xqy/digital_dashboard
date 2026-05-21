package com.example.digital_dashboard.dto;

import java.util.List;

public class SkillData {
    private final List<String> skills;
    private final List<Integer> values;

    public SkillData(List<String> skills, List<Integer> values) {
        this.skills = skills;
        this.values = values;
    }

    public List<String> getSkills() { return skills; }
    public List<Integer> getValues() { return values; }
}
