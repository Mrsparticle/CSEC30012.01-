package com.fdu.werewolf.domain;

import java.time.LocalDateTime;

public class Role {
    private Long roleId;
    private Long roomId;
    private Long recordId;
    private Long userId;
    private String roleName;
    private String campName;
    private String roleDescription;
    private Boolean alive;
    private LocalDateTime createdAt;

    public boolean canActAtNight() {
        return Boolean.TRUE.equals(alive)
                && ("狼人".equals(roleName) || "预言家".equals(roleName) || "女巫".equals(roleName) || "守卫".equals(roleName));
    }

    public void markDead() {
        this.alive = false;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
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

    public String getRoleDescription() {
        return roleDescription;
    }

    public void setRoleDescription(String roleDescription) {
        this.roleDescription = roleDescription;
    }

    public Boolean getAlive() {
        return alive;
    }

    public void setAlive(Boolean alive) {
        this.alive = alive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
