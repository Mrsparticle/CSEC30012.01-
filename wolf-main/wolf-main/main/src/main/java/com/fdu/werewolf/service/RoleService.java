package com.fdu.werewolf.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fdu.werewolf.dao.GameRecordDAO;
import com.fdu.werewolf.dao.GameRoomDAO;
import com.fdu.werewolf.domain.GameRecord;
import com.fdu.werewolf.domain.GameRoom;
import com.fdu.werewolf.domain.PlayerGameStatus;
import com.fdu.werewolf.domain.Role;
import com.fdu.werewolf.domain.RoleTemplate;
import com.fdu.werewolf.domain.User;
import com.fdu.werewolf.dto.RoleDTO;
import com.fdu.werewolf.dto.RoleTemplateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class RoleService {
    private final GameRoomDAO gameRoomDAO;
    private final GameRecordDAO gameRecordDAO;
    private final ObjectMapper objectMapper;

    public RoleService(GameRoomDAO gameRoomDAO, GameRecordDAO gameRecordDAO, ObjectMapper objectMapper) {
        this.gameRoomDAO = gameRoomDAO;
        this.gameRecordDAO = gameRecordDAO;
        this.objectMapper = objectMapper;
    }

    public List<RoleDTO> listTemplates(Long userId) {
        return gameRoomDAO.listTemplates(userId).stream().map(RoleDTO::template).toList();
    }

    @Transactional
    public RoleDTO saveTemplate(RoleTemplateRequest request, Long createdBy) {
        RoleTemplate template = buildTemplate(null, request, createdBy);
        gameRoomDAO.insertTemplate(template);
        return RoleDTO.template(gameRoomDAO.getTemplate(template.getTemplateId()));
    }

    @Transactional
    public RoleDTO updateTemplate(Long templateId, RoleTemplateRequest request) {
        if (gameRoomDAO.getTemplate(templateId) == null) {
            throw new BusinessException(404, "角色模板不存在");
        }
        RoleTemplate template = buildTemplate(templateId, request, null);
        gameRoomDAO.updateTemplate(template);
        return RoleDTO.template(gameRoomDAO.getTemplate(templateId));
    }

    @Transactional
    public GameRecord assignRoles(Long roomId, Long judgeId) {
        GameRoom room = gameRoomDAO.findById(roomId);
        if (room == null) {
            throw new BusinessException(404, "房间不存在");
        }
        if (!judgeId.equals(room.getJudgeId())) {
            throw new BusinessException(403, "只有本房间法官可以分配角色");
        }
        if (!"WAITING".equals(room.getRoomStatus()) && !"FULL".equals(room.getRoomStatus())) {
            throw new BusinessException("房间状态不允许分配角色");
        }
        List<User> members = gameRoomDAO.findMembers(roomId);
        if (members.size() != room.getMaxPlayers()) {
            throw new BusinessException("房间人数未满，不能开始对局");
        }
        RoleTemplate template = gameRoomDAO.getTemplate(room.getTemplateId());
        if (template == null) {
            throw new BusinessException(404, "角色模板不存在");
        }
        List<RoleConfig> configs = parseAndValidate(template.getRoleConfigJson(), room.getMaxPlayers());
        List<RoleConfig> pool = new ArrayList<>();
        for (RoleConfig config : configs) {
            for (int i = 0; i < config.count; i++) {
                pool.add(config);
            }
        }
        Collections.shuffle(pool);

        GameRecord existing = gameRecordDAO.findByRoomId(roomId);
        if (existing != null && "PLAYING".equals(existing.getRecordStatus())) {
            throw new BusinessException("对局已经开始");
        }
        GameRecord record = new GameRecord();
        record.setRoomId(roomId);
        gameRecordDAO.insert(record);

        List<PlayerGameStatus> statuses = new ArrayList<>();
        for (int i = 0; i < members.size(); i++) {
            User user = members.get(i);
            RoleConfig config = pool.get(i);
            Role role = new Role();
            role.setRoomId(roomId);
            role.setRecordId(record.getRecordId());
            role.setUserId(user.getUserId());
            role.setRoleName(config.roleName);
            role.setCampName(config.campName);
            role.setRoleDescription(config.description);
            role.setAlive(true);
            gameRecordDAO.insertRole(role);

            PlayerGameStatus status = new PlayerGameStatus();
            status.setRecordId(record.getRecordId());
            status.setUserId(user.getUserId());
            status.setRoleId(role.getRoleId());
            status.setAlive(true);
            statuses.add(status);
        }
        gameRecordDAO.batchInsertPlayerStatuses(statuses);
        gameRoomDAO.updateStatus(roomId, "PLAYING");
        return gameRecordDAO.findById(record.getRecordId());
    }

    public RoleDTO getPlayerRole(Long roomId, Long userId) {
        GameRecord record = gameRecordDAO.findByRoomId(roomId);
        if (record == null) {
            throw new BusinessException("对局尚未开始");
        }
        Role role = gameRecordDAO.findRoleByRecordAndUser(record.getRecordId(), userId);
        if (role == null) {
            throw new BusinessException(404, "未找到你的角色");
        }
        return RoleDTO.from(role);
    }

    private RoleTemplate buildTemplate(Long templateId, RoleTemplateRequest request, Long createdBy) {
        if (request == null || !StringUtils.hasText(request.getTemplateName()) || request.getPlayerCount() == null
                || !StringUtils.hasText(request.getRoleConfigJson())) {
            throw new BusinessException("模板名称、人数和角色配置不能为空");
        }
        parseAndValidate(request.getRoleConfigJson(), request.getPlayerCount());
        RoleTemplate template = new RoleTemplate();
        template.setTemplateId(templateId);
        template.setTemplateName(request.getTemplateName().trim());
        template.setPlayerCount(request.getPlayerCount());
        template.setRoleConfigJson(request.getRoleConfigJson());
        template.setCreatedBy(createdBy);
        template.setIsPublic(request.getIsPublic() == null || request.getIsPublic());
        return template;
    }

    private List<RoleConfig> parseAndValidate(String json, int expectedCount) {
        try {
            List<Map<String, Object>> raw = objectMapper.readValue(json, new TypeReference<>() {
            });
            if (raw.isEmpty()) {
                throw new BusinessException("角色配置不能为空");
            }
            List<RoleConfig> configs = new ArrayList<>();
            int total = 0;
            for (Map<String, Object> item : raw) {
                RoleConfig config = new RoleConfig();
                config.roleName = stringValue(item.get("roleName"));
                config.campName = stringValue(item.get("campName"));
                config.description = stringValue(item.get("description"));
                Object countValue = item.get("count");
                config.count = countValue instanceof Number number ? number.intValue() : Integer.parseInt(String.valueOf(countValue));
                if (!StringUtils.hasText(config.roleName) || !StringUtils.hasText(config.campName) || config.count <= 0) {
                    throw new BusinessException("角色名称、阵营和数量必须合法");
                }
                total += config.count;
                configs.add(config);
            }
            if (total != expectedCount) {
                throw new BusinessException("角色数量总和必须等于玩家人数");
            }
            return configs;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("角色配置 JSON 格式错误");
        }
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static class RoleConfig {
        private String roleName;
        private String campName;
        private String description;
        private int count;
    }
}
