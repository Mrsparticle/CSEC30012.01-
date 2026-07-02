package com.fdu.werewolf.dto;

import java.util.ArrayList;
import java.util.List;

public class GlobalStatsDTO {
    private Integer totalGames;
    private Integer activeUsers;
    private List<CampWinRateDTO> campStats = new ArrayList<>();
    private List<RoleWinRateDTO> roleStats = new ArrayList<>();

    public Integer getTotalGames() {
        return totalGames;
    }

    public void setTotalGames(Integer totalGames) {
        this.totalGames = totalGames;
    }

    public Integer getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(Integer activeUsers) {
        this.activeUsers = activeUsers;
    }

    public List<CampWinRateDTO> getCampStats() {
        return campStats;
    }

    public void setCampStats(List<CampWinRateDTO> campStats) {
        this.campStats = campStats;
    }

    public List<RoleWinRateDTO> getRoleStats() {
        return roleStats;
    }

    public void setRoleStats(List<RoleWinRateDTO> roleStats) {
        this.roleStats = roleStats;
    }
}
