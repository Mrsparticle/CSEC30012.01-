package com.fdu.werewolf.domain;

import java.time.LocalDateTime;

public class PlayerGameStatus {
    private Long statusId;
    private Long recordId;
    private Long userId;
    private Long roleId;
    private Boolean alive;
    private Boolean win;
    private Integer deathRound;
    private String deathPhase;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void markDead(Integer roundNo, String phase) {
        this.alive = false;
        this.deathRound = roundNo;
        this.deathPhase = phase;
    }

    public Long getStatusId() {
        return statusId;
    }

    public void setStatusId(Long statusId) {
        this.statusId = statusId;
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Boolean getAlive() {
        return alive;
    }

    public void setAlive(Boolean alive) {
        this.alive = alive;
    }

    public Boolean getWin() {
        return win;
    }

    public void setWin(Boolean win) {
        this.win = win;
    }

    public Integer getDeathRound() {
        return deathRound;
    }

    public void setDeathRound(Integer deathRound) {
        this.deathRound = deathRound;
    }

    public String getDeathPhase() {
        return deathPhase;
    }

    public void setDeathPhase(String deathPhase) {
        this.deathPhase = deathPhase;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
