package com.fdu.werewolf.dto;

import com.fdu.werewolf.domain.GameRoom;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GameRoomDTO {
    private Long roomId;
    private String roomCode;
    private String roomName;
    private Integer maxPlayers;
    private Integer currentPlayers;
    private String roomStatus;
    private Long judgeId;
    private Long templateId;
    private String templateName;
    private Long recordId;
    private LocalDateTime createdAt;
    private List<UserDTO> members = new ArrayList<>();

    public static GameRoomDTO from(GameRoom room) {
        if (room == null) {
            return null;
        }
        GameRoomDTO dto = new GameRoomDTO();
        dto.setRoomId(room.getRoomId());
        dto.setRoomCode(room.getRoomCode());
        dto.setRoomName(room.getRoomName());
        dto.setMaxPlayers(room.getMaxPlayers());
        dto.setCurrentPlayers(room.getCurrentPlayers());
        dto.setRoomStatus(room.getRoomStatus());
        dto.setJudgeId(room.getJudgeId());
        dto.setTemplateId(room.getTemplateId());
        dto.setCreatedAt(room.getCreatedAt());
        return dto;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public Integer getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(Integer maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public Integer getCurrentPlayers() {
        return currentPlayers;
    }

    public void setCurrentPlayers(Integer currentPlayers) {
        this.currentPlayers = currentPlayers;
    }

    public String getRoomStatus() {
        return roomStatus;
    }

    public void setRoomStatus(String roomStatus) {
        this.roomStatus = roomStatus;
    }

    public Long getJudgeId() {
        return judgeId;
    }

    public void setJudgeId(Long judgeId) {
        this.judgeId = judgeId;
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

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<UserDTO> getMembers() {
        return members;
    }

    public void setMembers(List<UserDTO> members) {
        this.members = members;
    }
}
