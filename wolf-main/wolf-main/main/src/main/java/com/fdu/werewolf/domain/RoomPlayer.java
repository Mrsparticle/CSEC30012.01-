package com.fdu.werewolf.domain;

import java.time.LocalDateTime;

public class RoomPlayer {
    private Long roomPlayerId;
    private Long roomId;
    private Long userId;
    private LocalDateTime joinedAt;

    public Long getRoomPlayerId() {
        return roomPlayerId;
    }

    public void setRoomPlayerId(Long roomPlayerId) {
        this.roomPlayerId = roomPlayerId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
