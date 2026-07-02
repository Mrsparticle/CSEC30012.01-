package com.fdu.werewolf.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class VoteRequest {
    private Long recordId;
    private Integer roundNo;
    private Map<Long, Long> votes = new LinkedHashMap<>();

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Integer getRoundNo() {
        return roundNo;
    }

    public void setRoundNo(Integer roundNo) {
        this.roundNo = roundNo;
    }

    public Map<Long, Long> getVotes() {
        return votes;
    }

    public void setVotes(Map<Long, Long> votes) {
        this.votes = votes;
    }
}
