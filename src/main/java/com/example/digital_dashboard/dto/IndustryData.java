package com.example.digital_dashboard.dto;

import java.util.List;

public class IndustryData {
    private final List<String> categories;
    private final List<Integer> values;

    public IndustryData(List<String> categories, List<Integer> values) {
        this.categories = categories;
        this.values = values;
    }

    public List<String> getCategories() { return categories; }
    public List<Integer> getValues() { return values; }
}
