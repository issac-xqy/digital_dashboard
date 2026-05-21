package com.example.digital_dashboard.dto;

import java.util.List;

public class RegionData {
    private final List<NameValue> series;

    public RegionData(List<NameValue> series) {
        this.series = series;
    }

    public List<NameValue> getSeries() { return series; }
}
