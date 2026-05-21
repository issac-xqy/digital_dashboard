package com.example.digital_dashboard.dto;

import java.util.List;

public class MapData {
    private final List<NameValue> series;

    public MapData(List<NameValue> series) {
        this.series = series;
    }

    public List<NameValue> getSeries() { return series; }
}
