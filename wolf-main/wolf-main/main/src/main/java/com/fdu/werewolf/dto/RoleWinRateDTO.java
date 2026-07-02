package com.fdu.werewolf.dto;

public class RoleWinRateDTO {
    private String roleName;
    private String campName;
    private Integer totalGames;
    private Integer winGames;
    private Double winRate;

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getCampName() {
        return campName;
    }

    public void setCampName(String campName) {
        this.campName = campName;
    }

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
}
