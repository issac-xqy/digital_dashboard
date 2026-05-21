package com.example.digital_dashboard.service;

import com.example.digital_dashboard.dto.*;

import java.util.Map;

public interface DataService {
    IndustryData getIndustryData();
    PersonnelData getPersonnelData();
    AgeDistributionData getAgeDistribution();
    SkillData getSkillData();
    PlaybackData getPlaybackData();
    RegionData getRegionData();
    MapData getMapData();
    Map<String, Object> getAllRawData();
}
