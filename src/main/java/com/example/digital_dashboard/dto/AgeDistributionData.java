package com.example.digital_dashboard.dto;

import java.util.List;

public class AgeDistributionData {
    private final List<NameValue> series;

    public AgeDistributionData(List<NameValue> series) {
        this.series = series;
    }

    public List<NameValue> getSeries() { return series; }
}
