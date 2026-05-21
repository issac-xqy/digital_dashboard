package com.example.digital_dashboard.dto;

import java.util.List;

public class PersonnelData {
    private final List<String> months;
    private final List<Integer> fans;
    private final List<Integer> visitors;

    public PersonnelData(List<String> months, List<Integer> fans, List<Integer> visitors) {
        this.months = months;
        this.fans = fans;
        this.visitors = visitors;
    }

    public List<String> getMonths() { return months; }
    public List<Integer> getFans() { return fans; }
    public List<Integer> getVisitors() { return visitors; }
}
