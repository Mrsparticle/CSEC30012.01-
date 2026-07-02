package com.fdu.werewolf.service;

import com.fdu.werewolf.dao.GameRecordDAO;
import com.fdu.werewolf.dao.UserDAO;
import com.fdu.werewolf.dto.GlobalStatsDTO;
import com.fdu.werewolf.dto.PersonalStatsDTO;
import com.fdu.werewolf.dto.StatFilter;
import org.springframework.stereotype.Service;

@Service
public class StatisticsService {
    private final GameRecordDAO gameRecordDAO;
    private final UserDAO userDAO;

    public StatisticsService(GameRecordDAO gameRecordDAO, UserDAO userDAO) {
        this.gameRecordDAO = gameRecordDAO;
        this.userDAO = userDAO;
    }

    public PersonalStatsDTO calculatePersonalStats(Long userId, StatFilter filter) {
        StatFilter safeFilter = filter == null ? new StatFilter() : filter;
        Integer total = zeroIfNull(gameRecordDAO.countPersonalGames(userId, safeFilter));
        Integer wins = zeroIfNull(gameRecordDAO.countPersonalWins(userId, safeFilter));
        PersonalStatsDTO dto = new PersonalStatsDTO();
        dto.setTotalGames(total);
        dto.setWinGames(wins);
        dto.setWinRate(total == 0 ? 0.0 : roundRate(wins, total));
        dto.setRoleStats(gameRecordDAO.queryPersonalRoleStats(userId, safeFilter));
        dto.setRecords(gameRecordDAO.queryRecordsWithFilter(userId, safeFilter));
        return dto;
    }

    public GlobalStatsDTO calculateGlobalStats() {
        GlobalStatsDTO dto = new GlobalStatsDTO();
        dto.setTotalGames(zeroIfNull(gameRecordDAO.countFinishedGames()));
        dto.setActiveUsers(userDAO.countActiveUsers());
        dto.setCampStats(gameRecordDAO.queryCampWinStats());
        dto.setRoleStats(gameRecordDAO.queryGlobalRoleStats());
        return dto;
    }

    private Integer zeroIfNull(Integer value) {
        return value == null ? 0 : value;
    }

    private double roundRate(int numerator, int denominator) {
        return Math.round((numerator * 1.0 / denominator) * 10000.0) / 10000.0;
    }
}
