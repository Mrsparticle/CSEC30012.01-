package com.fdu.werewolf.controller;

import com.fdu.werewolf.config.AuthInterceptor;
import com.fdu.werewolf.config.RequireLogin;
import com.fdu.werewolf.domain.GameRecord;
import com.fdu.werewolf.domain.RoundEvent;
import com.fdu.werewolf.dto.ApiResponse;
import com.fdu.werewolf.dto.EventRequest;
import com.fdu.werewolf.dto.FinishGameRequest;
import com.fdu.werewolf.dto.GameRecordDTO;
import com.fdu.werewolf.dto.GameRoomDTO;
import com.fdu.werewolf.dto.ReviewDTO;
import com.fdu.werewolf.dto.RoleDTO;
import com.fdu.werewolf.dto.RoleTemplateRequest;
import com.fdu.werewolf.dto.RoomRequest;
import com.fdu.werewolf.dto.UserDTO;
import com.fdu.werewolf.dto.VoteRequest;
import com.fdu.werewolf.dto.VoteResult;
import com.fdu.werewolf.service.GameService;
import com.fdu.werewolf.service.RoleService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
@RequireLogin
public class GameController {
    private final GameService gameService;
    private final RoleService roleService;

    public GameController(GameService gameService, RoleService roleService) {
        this.gameService = gameService;
        this.roleService = roleService;
    }

    @PostMapping("/rooms")
    @RequireLogin(roles = {"JUDGE", "ADMIN"})
    public ApiResponse<GameRoomDTO> createRoom(@RequestBody RoomRequest request, HttpSession session) {
        return ApiResponse.ok(gameService.createRoom(request, currentUserId(session)));
    }

    @PostMapping("/rooms/{roomCode}/join")
    public ApiResponse<GameRoomDTO> joinRoom(@PathVariable String roomCode, HttpSession session) {
        return ApiResponse.ok(gameService.joinRoom(roomCode, currentUserId(session)));
    }

    @GetMapping("/rooms")
    public ApiResponse<List<GameRoomDTO>> listWaitingRooms() {
        return ApiResponse.ok(gameService.listWaitingRooms());
    }

    @GetMapping("/rooms/my")
    public ApiResponse<List<GameRoomDTO>> listMyRooms(HttpSession session) {
        return ApiResponse.ok(gameService.listMyRooms(currentUserId(session)));
    }

    @GetMapping("/rooms/{roomId}")
    public ApiResponse<GameRoomDTO> getRoom(@PathVariable Long roomId) {
        return ApiResponse.ok(gameService.getRoom(roomId));
    }

    @GetMapping("/rooms/{roomId}/members")
    public ApiResponse<List<UserDTO>> members(@PathVariable Long roomId) {
        return ApiResponse.ok(gameService.findMembers(roomId));
    }

    @PostMapping("/rooms/{roomId}/assign-roles")
    @RequireLogin(roles = {"JUDGE", "ADMIN"})
    public ApiResponse<GameRecordDTO> assignRoles(@PathVariable Long roomId, HttpSession session) {
        GameRecord record = roleService.assignRoles(roomId, currentUserId(session));
        return ApiResponse.ok(gameService.getRecord(record.getRecordId(), true));
    }

    @GetMapping("/rooms/{roomId}/role")
    public ApiResponse<RoleDTO> myRole(@PathVariable Long roomId, HttpSession session) {
        return ApiResponse.ok(roleService.getPlayerRole(roomId, currentUserId(session)));
    }

    @PostMapping("/rooms/{roomId}/events")
    @RequireLogin(roles = {"JUDGE", "ADMIN"})
    public ApiResponse<RoundEvent> recordEvent(@PathVariable Long roomId, @RequestBody EventRequest request, HttpSession session) {
        return ApiResponse.ok(gameService.recordEvent(roomId, request, currentUserId(session)));
    }

    @PostMapping("/rooms/{roomId}/votes")
    @RequireLogin(roles = {"JUDGE", "ADMIN"})
    public ApiResponse<VoteResult> recordVote(@PathVariable Long roomId, @RequestBody VoteRequest request, HttpSession session) {
        return ApiResponse.ok(gameService.recordVote(roomId, request, currentUserId(session)));
    }

    @PostMapping("/rooms/{roomId}/finish")
    @RequireLogin(roles = {"JUDGE", "ADMIN"})
    public ApiResponse<GameRecordDTO> finish(@PathVariable Long roomId, @RequestBody FinishGameRequest request) {
        return ApiResponse.ok(gameService.finishGame(roomId, request));
    }

    @GetMapping("/records/{recordId}")
    public ApiResponse<ReviewDTO> record(@PathVariable Long recordId, HttpSession session) {
        return ApiResponse.ok(gameService.review(recordId, currentUserId(session), currentRole(session)));
    }

    @GetMapping("/templates")
    public ApiResponse<List<RoleDTO>> templates(HttpSession session) {
        return ApiResponse.ok(roleService.listTemplates(currentUserId(session)));
    }

    @PostMapping("/templates")
    @RequireLogin(roles = {"JUDGE", "ADMIN"})
    public ApiResponse<RoleDTO> createTemplate(@RequestBody RoleTemplateRequest request, HttpSession session) {
        return ApiResponse.ok(roleService.saveTemplate(request, currentUserId(session)));
    }

    @PutMapping("/templates/{templateId}")
    @RequireLogin(roles = {"JUDGE", "ADMIN"})
    public ApiResponse<RoleDTO> updateTemplate(@PathVariable Long templateId, @RequestBody RoleTemplateRequest request) {
        return ApiResponse.ok(roleService.updateTemplate(templateId, request));
    }

    private Long currentUserId(HttpSession session) {
        return (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
    }

    private String currentRole(HttpSession session) {
        return String.valueOf(session.getAttribute(AuthInterceptor.SESSION_ROLE_TYPE));
    }
}
