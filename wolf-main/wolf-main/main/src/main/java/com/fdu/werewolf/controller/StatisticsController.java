package com.fdu.werewolf.controller;

import com.fdu.werewolf.config.AuthInterceptor;
import com.fdu.werewolf.config.RequireLogin;
import com.fdu.werewolf.dto.ApiResponse;
import com.fdu.werewolf.dto.GlobalStatsDTO;
import com.fdu.werewolf.dto.PersonalStatsDTO;
import com.fdu.werewolf.dto.StatFilter;
import com.fdu.werewolf.service.StatisticsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/statistics")
@RequireLogin
public class StatisticsController {
    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/personal")
    public ApiResponse<PersonalStatsDTO> personal(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                                  @RequestParam(required = false) String roleName,
                                                  @RequestParam(required = false) String campName,
                                                  @RequestParam(required = false) String roomStatus,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "20") Integer size,
                                                  HttpSession session) {
        StatFilter filter = new StatFilter();
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
        filter.setRoleName(roleName);
        filter.setCampName(campName);
        filter.setRoomStatus(roomStatus);
        filter.setPage(page);
        filter.setSize(size);
        return ApiResponse.ok(statisticsService.calculatePersonalStats(currentUserId(session), filter));
    }

    @GetMapping("/global")
    @RequireLogin(roles = {"ADMIN"})
    public ApiResponse<GlobalStatsDTO> global() {
        return ApiResponse.ok(statisticsService.calculateGlobalStats());
    }

    private Long currentUserId(HttpSession session) {
        return (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
    }
}
