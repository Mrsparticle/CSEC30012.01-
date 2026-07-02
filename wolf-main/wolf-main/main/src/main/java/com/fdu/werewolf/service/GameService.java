package com.fdu.werewolf.service;

import com.fdu.werewolf.dao.GameRecordDAO;
import com.fdu.werewolf.dao.GameRoomDAO;
import com.fdu.werewolf.dao.RoundEventDAO;
import com.fdu.werewolf.domain.GameRecord;
import com.fdu.werewolf.domain.GameRoom;
import com.fdu.werewolf.domain.Role;
import com.fdu.werewolf.domain.RoleTemplate;
import com.fdu.werewolf.domain.RoundEvent;
import com.fdu.werewolf.dto.EventRequest;
import com.fdu.werewolf.dto.FinishGameRequest;
import com.fdu.werewolf.dto.GameRecordDTO;
import com.fdu.werewolf.dto.GameRoomDTO;
import com.fdu.werewolf.dto.ReviewDTO;
import com.fdu.werewolf.dto.RoomRequest;
import com.fdu.werewolf.dto.RoleDTO;
import com.fdu.werewolf.dto.UserDTO;
import com.fdu.werewolf.dto.VoteRequest;
import com.fdu.werewolf.dto.VoteResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GameService {
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final GameRoomDAO gameRoomDAO;
    private final GameRecordDAO gameRecordDAO;
    private final RoundEventDAO roundEventDAO;
    private final SecureRandom random = new SecureRandom();

    public GameService(GameRoomDAO gameRoomDAO, GameRecordDAO gameRecordDAO, RoundEventDAO roundEventDAO) {
        this.gameRoomDAO = gameRoomDAO;
        this.gameRecordDAO = gameRecordDAO;
        this.roundEventDAO = roundEventDAO;
    }

    @Transactional
    public GameRoomDTO createRoom(RoomRequest request, Long judgeId) {
        if (request == null || !StringUtils.hasText(request.getRoomName()) || request.getTemplateId() == null) {
            throw new BusinessException("房间名称和角色模板不能为空");
        }
        RoleTemplate template = requireTemplate(request.getTemplateId());
        int maxPlayers = request.getMaxPlayers() == null ? template.getPlayerCount() : request.getMaxPlayers();
        if (template.getPlayerCount() == null || template.getPlayerCount() != maxPlayers) {
            throw new BusinessException("模板人数必须与房间人数一致");
        }
        GameRoom room = new GameRoom();
        room.setRoomCode(generateRoomCode());
        room.setRoomName(request.getRoomName().trim());
        room.setMaxPlayers(maxPlayers);
        room.setCurrentPlayers(1);
        room.setRoomStatus(maxPlayers == 1 ? "FULL" : "WAITING");
        room.setJudgeId(judgeId);
        room.setTemplateId(template.getTemplateId());
        gameRoomDAO.insert(room);
        gameRoomDAO.addMember(room.getRoomId(), judgeId);
        GameRoomDTO dto = getRoom(room.getRoomId());
        dto.setTemplateName(template.getTemplateName());
        return dto;
    }

    @Transactional
    public GameRoomDTO joinRoom(String roomCode, Long userId) {
        if (!StringUtils.hasText(roomCode)) {
            throw new BusinessException("请输入房间码");
        }
        GameRoom room = gameRoomDAO.findByCodeForUpdate(roomCode.trim().toUpperCase());
        if (room == null) {
            throw new BusinessException(404, "房间不存在");
        }
        if (!"WAITING".equals(room.getRoomStatus()) && !"FULL".equals(room.getRoomStatus())) {
            throw new BusinessException("房间已开始或已结束");
        }
        gameRoomDAO.addMember(room.getRoomId(), userId);
        int memberCount = gameRoomDAO.countMembers(room.getRoomId());
        if (memberCount > room.getMaxPlayers()) {
            throw new BusinessException("房间人数已满");
        }
        gameRoomDAO.updateCurrentPlayers(room.getRoomId(), memberCount);
        gameRoomDAO.updateStatus(room.getRoomId(), memberCount >= room.getMaxPlayers() ? "FULL" : "WAITING");
        return getRoom(room.getRoomId());
    }

    public GameRoomDTO getRoom(Long roomId) {
        GameRoom room = requireRoom(roomId);
        GameRoomDTO dto = GameRoomDTO.from(room);
        RoleTemplate template = gameRoomDAO.getTemplate(room.getTemplateId());
        if (template != null) {
            dto.setTemplateName(template.getTemplateName());
        }
        GameRecord record = gameRecordDAO.findByRoomId(roomId);
        if (record != null) {
            dto.setRecordId(record.getRecordId());
        }
        dto.setMembers(gameRoomDAO.findMembers(roomId).stream().map(UserDTO::from).toList());
        return dto;
    }

    public List<GameRoomDTO> listWaitingRooms() {
        return gameRoomDAO.listPublicWaiting().stream().map(room -> {
            GameRoomDTO dto = GameRoomDTO.from(room);
            RoleTemplate template = gameRoomDAO.getTemplate(room.getTemplateId());
            if (template != null) {
                dto.setTemplateName(template.getTemplateName());
            }
            return dto;
        }).toList();
    }

    public List<GameRoomDTO> listMyRooms(Long userId) {
        return gameRoomDAO.listMyRooms(userId).stream().map(room -> {
            GameRoomDTO dto = GameRoomDTO.from(room);
            RoleTemplate template = gameRoomDAO.getTemplate(room.getTemplateId());
            if (template != null) {
                dto.setTemplateName(template.getTemplateName());
            }
            GameRecord record = gameRecordDAO.findByRoomId(room.getRoomId());
            if (record != null) {
                dto.setRecordId(record.getRecordId());
            }
            return dto;
        }).toList();
    }

    public List<UserDTO> findMembers(Long roomId) {
        requireRoom(roomId);
        return gameRoomDAO.findMembers(roomId).stream().map(UserDTO::from).toList();
    }

    @Transactional
    public RoundEvent recordEvent(Long roomId, EventRequest request, Long createdBy) {
        requireRoom(roomId);
        GameRecord record = requirePlayingRecord(roomId, request == null ? null : request.getRecordId());
        Integer roundNo = request.getRoundNo() == null ? 1 : request.getRoundNo();
        if (request.getActorId() != null) {
            Role actorRole = gameRecordDAO.findRoleByRecordAndUser(record.getRecordId(), request.getActorId());
            if (actorRole == null || !Boolean.TRUE.equals(actorRole.getAlive())) {
                throw new BusinessException("行动者不存在或已出局");
            }
        }
        RoundEvent event = new RoundEvent();
        event.setRecordId(record.getRecordId());
        event.setRoundNo(roundNo);
        event.setPhase(defaultString(request.getPhase(), "NIGHT"));
        event.setEventType(defaultString(request.getEventType(), "NIGHT_ACTION"));
        event.setActorId(request.getActorId());
        event.setTargetId(request.getTargetId());
        event.setCreatedBy(createdBy);
        event.setEventPayload(request.getEventPayload());
        event.setResultText(request.getResultText());
        roundEventDAO.insert(event);
        if (Boolean.TRUE.equals(request.getMarkTargetDead()) && request.getTargetId() != null) {
            markDead(record.getRecordId(), request.getTargetId(), roundNo, event.getPhase());
            String winner = checkWinCondition(record.getRecordId());
            if (winner != null) {
                finishRecord(record, winner);
            }
        }
        return event;
    }

    @Transactional
    public VoteResult recordVote(Long roomId, VoteRequest request, Long createdBy) {
        requireRoom(roomId);
        GameRecord record = requirePlayingRecord(roomId, request == null ? null : request.getRecordId());
        if (request.getVotes() == null || request.getVotes().isEmpty()) {
            throw new BusinessException("投票数据不能为空");
        }
        Integer roundNo = request.getRoundNo() == null ? 1 : request.getRoundNo();
        List<RoundEvent> events = new ArrayList<>();
        Map<Long, Integer> counts = new LinkedHashMap<>();
        for (Map.Entry<Long, Long> entry : request.getVotes().entrySet()) {
            Long voterId = entry.getKey();
            Long targetId = entry.getValue();
            if (targetId == null) {
                continue;
            }
            RoundEvent event = new RoundEvent();
            event.setRecordId(record.getRecordId());
            event.setRoundNo(roundNo);
            event.setPhase("DAY");
            event.setEventType("VOTE");
            event.setActorId(voterId);
            event.setTargetId(targetId);
            event.setCreatedBy(createdBy);
            event.setEventPayload("{\"vote\":\"day\"}");
            event.setResultText("玩家 " + voterId + " 投票给 " + targetId);
            events.add(event);
            counts.merge(targetId, 1, Integer::sum);
        }
        if (!events.isEmpty()) {
            roundEventDAO.batchInsert(events);
        }
        VoteResult result = new VoteResult();
        result.setTicketCounts(counts);
        if (!counts.isEmpty()) {
            int max = counts.values().stream().max(Integer::compareTo).orElse(0);
            List<Long> leaders = counts.entrySet().stream()
                    .filter(e -> e.getValue() == max)
                    .map(Map.Entry::getKey)
                    .toList();
            if (leaders.size() == 1) {
                Long eliminated = leaders.get(0);
                markDead(record.getRecordId(), eliminated, roundNo, "DAY");
                result.setEliminatedUserId(eliminated);
            } else {
                result.setTie(true);
            }
        }
        String winner = checkWinCondition(record.getRecordId());
        if (winner != null) {
            finishRecord(record, winner);
            result.setWinnerCamp(winner);
        }
        return result;
    }

    @Transactional
    public GameRecordDTO finishGame(Long roomId, FinishGameRequest request) {
        GameRecord record = requirePlayingRecord(roomId, request == null ? null : request.getRecordId());
        String winner = request == null ? null : request.getWinnerCamp();
        if (!StringUtils.hasText(winner)) {
            winner = checkWinCondition(record.getRecordId());
        }
        if (!StringUtils.hasText(winner)) {
            throw new BusinessException("当前未满足自动胜利条件，请手动选择获胜阵营");
        }
        finishRecord(record, winner);
        return getRecord(record.getRecordId(), true);
    }

    public GameRecordDTO getRecord(Long recordId, boolean revealAll) {
        GameRecord record = gameRecordDAO.findById(recordId);
        if (record == null) {
            throw new BusinessException(404, "对局记录不存在");
        }
        GameRecordDTO dto = GameRecordDTO.from(record);
        GameRoom room = gameRoomDAO.findById(record.getRoomId());
        if (room != null) {
            dto.setRoomName(room.getRoomName());
            dto.setRoomCode(room.getRoomCode());
        }
        if (revealAll || record.isFinished()) {
            dto.setRoles(gameRecordDAO.findRolesByRecord(recordId).stream().map(RoleDTO::from).toList());
        }
        return dto;
    }

    public ReviewDTO review(Long recordId, Long currentUserId, String roleType) {
        GameRecord record = gameRecordDAO.findById(recordId);
        if (record == null) {
            throw new BusinessException(404, "对局记录不存在");
        }
        boolean revealAll = record.isFinished() || "JUDGE".equals(roleType) || "ADMIN".equals(roleType);
        ReviewDTO dto = new ReviewDTO();
        dto.setRecord(getRecord(recordId, revealAll));
        if (revealAll) {
            dto.setRoles(gameRecordDAO.findRolesByRecord(recordId).stream().map(RoleDTO::from).toList());
            dto.setEvents(roundEventDAO.findByRecordId(recordId));
        } else {
            Role ownRole = gameRecordDAO.findRoleByRecordAndUser(recordId, currentUserId);
            if (ownRole != null) {
                dto.setRoles(List.of(RoleDTO.from(ownRole)));
            }
            dto.setEvents(roundEventDAO.findEventsForUser(recordId, currentUserId));
        }
        return dto;
    }

    public String checkWinCondition(Long recordId) {
        List<Role> roles = gameRecordDAO.findRolesByRecord(recordId);
        long wolfAlive = roles.stream()
                .filter(role -> Boolean.TRUE.equals(role.getAlive()))
                .filter(role -> "狼人阵营".equals(role.getCampName()))
                .count();
        long goodAlive = roles.stream()
                .filter(role -> Boolean.TRUE.equals(role.getAlive()))
                .filter(role -> !"狼人阵营".equals(role.getCampName()))
                .count();
        if (wolfAlive == 0 && !roles.isEmpty()) {
            return "好人阵营";
        }
        if (wolfAlive >= goodAlive && wolfAlive > 0) {
            return "狼人阵营";
        }
        return null;
    }

    public GameRoom requireRoom(Long roomId) {
        if (roomId == null) {
            throw new BusinessException("房间编号不能为空");
        }
        GameRoom room = gameRoomDAO.findById(roomId);
        if (room == null) {
            throw new BusinessException(404, "房间不存在");
        }
        return room;
    }

    private GameRecord requirePlayingRecord(Long roomId, Long recordId) {
        GameRecord record = recordId == null ? gameRecordDAO.findByRoomId(roomId) : gameRecordDAO.findById(recordId);
        if (record == null) {
            throw new BusinessException("对局尚未开始");
        }
        if (!"PLAYING".equals(record.getRecordStatus())) {
            throw new BusinessException("对局已结束");
        }
        return record;
    }

    private RoleTemplate requireTemplate(Long templateId) {
        RoleTemplate template = gameRoomDAO.getTemplate(templateId);
        if (template == null) {
            throw new BusinessException(404, "角色模板不存在");
        }
        return template;
    }

    private void markDead(Long recordId, Long userId, Integer roundNo, String phase) {
        gameRecordDAO.markRoleDead(recordId, userId);
        gameRecordDAO.markPlayerDead(recordId, userId, roundNo, phase);
    }

    private void finishRecord(GameRecord record, String winnerCamp) {
        gameRecordDAO.updateResult(record.getRecordId(), winnerCamp);
        gameRecordDAO.updatePlayerWins(record.getRecordId(), winnerCamp);
        gameRoomDAO.updateStatus(record.getRoomId(), "FINISHED");
    }

    private String generateRoomCode() {
        for (int attempt = 0; attempt < 20; attempt++) {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                builder.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            String code = builder.toString();
            if (gameRoomDAO.findByCode(code) == null) {
                return code;
            }
        }
        throw new BusinessException("生成房间码失败，请重试");
    }

    private String defaultString(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }
}
