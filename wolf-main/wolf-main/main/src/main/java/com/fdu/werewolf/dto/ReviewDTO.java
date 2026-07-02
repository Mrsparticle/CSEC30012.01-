package com.fdu.werewolf.dto;

import com.fdu.werewolf.domain.RoundEvent;

import java.util.ArrayList;
import java.util.List;

public class ReviewDTO {
    private GameRecordDTO record;
    private List<RoleDTO> roles = new ArrayList<>();
    private List<RoundEvent> events = new ArrayList<>();

    public GameRecordDTO getRecord() {
        return record;
    }

    public void setRecord(GameRecordDTO record) {
        this.record = record;
    }

    public List<RoleDTO> getRoles() {
        return roles;
    }

    public void setRoles(List<RoleDTO> roles) {
        this.roles = roles;
    }

    public List<RoundEvent> getEvents() {
        return events;
    }

    public void setEvents(List<RoundEvent> events) {
        this.events = events;
    }
}
