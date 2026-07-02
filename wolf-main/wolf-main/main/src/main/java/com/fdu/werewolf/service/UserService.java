package com.fdu.werewolf.service;

import com.fdu.werewolf.dao.UserDAO;
import com.fdu.werewolf.domain.User;
import com.fdu.werewolf.dto.LoginRequest;
import com.fdu.werewolf.dto.LoginResult;
import com.fdu.werewolf.dto.RegisterRequest;
import com.fdu.werewolf.dto.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserDAO userDAO;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Transactional
    public UserDTO register(RegisterRequest request) {
        validateRegister(request);
        if (userDAO.findByUsername(request.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname().trim() : request.getUsername().trim());
        user.setRoleType(normalizeRole(request.getRoleType(), false));
        user.setAccountStatus("ENABLED");
        userDAO.insert(user);
        return UserDTO.from(userDAO.findById(user.getUserId()));
    }

    public LoginResult login(LoginRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
            throw new BusinessException("请输入用户名和密码");
        }
        User user = userDAO.findByUsername(request.getUsername().trim());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!user.isEnabled()) {
            throw new BusinessException(403, "账号已被禁用");
        }
        LoginResult result = new LoginResult();
        result.setUserId(user.getUserId());
        result.setUsername(user.getUsername());
        result.setNickname(user.getNickname());
        result.setRoleType(user.getRoleType());
        return result;
    }

    public User getUser(Long userId) {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    public List<UserDTO> listUsers(String keyword, String roleType, String accountStatus, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return userDAO.listWithFilter(blankToNull(keyword), blankToNull(roleType), blankToNull(accountStatus),
                        (safePage - 1) * safeSize, safeSize)
                .stream()
                .map(UserDTO::from)
                .toList();
    }

    @Transactional
    public void changeStatus(Long operatorId, Long targetUserId, String accountStatus) {
        if (operatorId.equals(targetUserId) && "DISABLED".equals(accountStatus)) {
            throw new BusinessException("不能禁用自己");
        }
        if (!"ENABLED".equals(accountStatus) && !"DISABLED".equals(accountStatus)) {
            throw new BusinessException("账号状态不合法");
        }
        userDAO.updateStatus(targetUserId, accountStatus);
        log.info("admin {} changed user {} status to {}", operatorId, targetUserId, accountStatus);
    }

    @Transactional
    public void changeRole(Long targetUserId, String roleType) {
        userDAO.updateRole(targetUserId, normalizeRole(roleType, true));
    }

    @Transactional
    public void resetPassword(Long targetUserId, String newPassword) {
        if (!StringUtils.hasText(newPassword) || newPassword.length() < 6) {
            throw new BusinessException("新密码至少 6 位");
        }
        userDAO.updatePasswordHash(targetUserId, passwordEncoder.encode(newPassword));
    }

    private void validateRegister(RegisterRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
            throw new BusinessException("请输入用户名和密码");
        }
        if (request.getUsername().trim().length() < 3) {
            throw new BusinessException("用户名至少 3 位");
        }
        if (request.getPassword().length() < 6) {
            throw new BusinessException("密码至少 6 位");
        }
    }

    private String normalizeRole(String roleType, boolean allowAdmin) {
        if (!StringUtils.hasText(roleType)) {
            return "PLAYER";
        }
        String value = roleType.trim().toUpperCase();
        if (!"PLAYER".equals(value) && !"JUDGE".equals(value) && !"ADMIN".equals(value)) {
            throw new BusinessException("用户角色不合法");
        }
        if ("ADMIN".equals(value) && !allowAdmin) {
            throw new BusinessException("公开注册不能创建管理员账号");
        }
        return value;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
