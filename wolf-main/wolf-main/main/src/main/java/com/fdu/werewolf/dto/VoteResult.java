package com.fdu.werewolf.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class VoteResult {
    private Map<Long, Integer> ticketCounts = new LinkedHashMap<>();
    private Long eliminatedUserId;
    private boolean tie;
    private String winnerCamp;

    public Map<Long, Integer> getTicketCounts() {
        return ticketCounts;
    }

    public void setTicketCounts(Map<Long, Integer> ticketCounts) {
        this.ticketCounts = ticketCounts;
    }

    public Long getEliminatedUserId() {
        return eliminatedUserId;
    }

    public void setEliminatedUserId(Long eliminatedUserId) {
        this.eliminatedUserId = eliminatedUserId;
    }

    public boolean isTie() {
        return tie;
    }

    public void setTie(boolean tie) {
        this.tie = tie;
    }

    public String getWinnerCamp() {
        return winnerCamp;
    }

    public void setWinnerCamp(String winnerCamp) {
        this.winnerCamp = winnerCamp;
    }
}
