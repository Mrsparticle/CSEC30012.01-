package com.fdu.werewolf.dto;

import com.fdu.werewolf.domain.Role;
import com.fdu.werewolf.domain.RoleTemplate;

public class RoleDTO {
    private Long roleId;
    private Long userId;
    private String roleName;
    private String campName;
    private String roleDescription;
    private Boolean alive;
    private Long templateId;
    private String templateName;
    private Integer playerCount;
    private String roleConfigJson;
    private Boolean isPublic;

    public static RoleDTO from(Role role) {
        if (role == null) {
            return null;
        }
        RoleDTO dto = new RoleDTO();
        dto.setRoleId(role.getRoleId());
        dto.setUserId(role.getUserId());
        dto.setRoleName(role.getRoleName());
        dto.setCampName(role.getCampName());
        dto.setRoleDescription(role.getRoleDescription());
        dto.setAlive(role.getAlive());
        return dto;
    }

    public static RoleDTO template(RoleTemplate template) {
        RoleDTO dto = new RoleDTO();
        dto.setTemplateId(template.getTemplateId());
        dto.setTemplateName(template.getTemplateName());
        dto.setPlayerCount(template.getPlayerCount());
        dto.setRoleConfigJson(template.getRoleConfigJson());
        dto.setIsPublic(template.getIsPublic());
        return dto;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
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

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public Integer getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(Integer playerCount) {
        this.playerCount = playerCount;
    }

    public String getRoleConfigJson() {
        return roleConfigJson;
    }

    public void setRoleConfigJson(String roleConfigJson) {
        this.roleConfigJson = roleConfigJson;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
}
