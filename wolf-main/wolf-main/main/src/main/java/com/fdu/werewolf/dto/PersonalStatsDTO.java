package com.fdu.werewolf.dto;

import java.util.ArrayList;
import java.util.List;

public class PersonalStatsDTO {
    private Integer totalGames;
    private Integer winGames;
    private Double winRate;
    private List<RoleWinRateDTO> roleStats = new ArrayList<>();
    private List<GameRecordDTO> records = new ArrayList<>();

    public Integer getTotalGames() {
        return totalGames;
    }

    public void setTotalGames(Integer totalGames) {
        this.totalGames = totalGames;
    }

    public Integer getWinGames() {
        return winGames;
    }

    public void setWinGames(Integer winGames) {
        this.winGames = winGames;
    }

    public Double getWinRate() {
        return winRate;
    }

    public void setWinRate(Double winRate) {
        this.winRate = winRate;
    }

    public List<RoleWinRateDTO> getRoleStats() {
        return roleStats;
    }

    public void setRoleStats(List<RoleWinRateDTO> roleStats) {
        this.roleStats = roleStats;
    }

    public List<GameRecordDTO> getRecords() {
        return records;
    }

    public void setRecords(List<GameRecordDTO> records) {
        this.records = records;
    }
}
