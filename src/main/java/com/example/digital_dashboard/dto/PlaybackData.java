package com.example.digital_dashboard.dto;

import java.util.List;

public class PlaybackData {
    private final List<String> months;
    private final List<Integer> playbacks;
    private final List<Integer> shares;

    public PlaybackData(List<String> months, List<Integer> playbacks, List<Integer> shares) {
        this.months = months;
        this.playbacks = playbacks;
        this.shares = shares;
    }

    public List<String> getMonths() { return months; }
    public List<Integer> getPlaybacks() { return playbacks; }
    public List<Integer> getShares() { return shares; }
}
