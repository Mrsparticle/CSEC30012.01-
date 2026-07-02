package com.fdu.werewolf.dto;

import com.fdu.werewolf.domain.GameRecord;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GameRecordDTO {
    private Long recordId;
    private Long roomId;
    private String roomName;
    private String roomCode;
    private String winnerCamp;
    private String recordStatus;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<RoleDTO> roles = new ArrayList<>();

    public static GameRecordDTO from(GameRecord record) {
        if (record == null) {
            return null;
        }
        GameRecordDTO dto = new GameRecordDTO();
        dto.setRecordId(record.getRecordId());
        dto.setRoomId(record.getRoomId());
        dto.setWinnerCamp(record.getWinnerCamp());
        dto.setRecordStatus(record.getRecordStatus());
        dto.setStartTime(record.getStartTime());
        dto.setEndTime(record.getEndTime());
        return dto;
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getWinnerCamp() {
        return winnerCamp;
    }

    public void setWinnerCamp(String winnerCamp) {
        this.winnerCamp = winnerCamp;
    }

    public String getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(String recordStatus) {
        this.recordStatus = recordStatus;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public List<RoleDTO> getRoles() {
        return roles;
    }

    public void setRoles(List<RoleDTO> roles) {
        this.roles = roles;
    }
}
