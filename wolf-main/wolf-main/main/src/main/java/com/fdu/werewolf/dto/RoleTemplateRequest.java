package com.fdu.werewolf.dto;

public class RoleTemplateRequest {
    private String templateName;
    private Integer playerCount;
    private String roleConfigJson;
    private Boolean isPublic = true;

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
