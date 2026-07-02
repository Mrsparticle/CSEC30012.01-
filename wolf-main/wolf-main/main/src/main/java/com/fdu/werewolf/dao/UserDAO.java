package com.fdu.werewolf.dao;

import com.fdu.werewolf.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserDAO {
    int insert(User user);

    User findByUsername(@Param("username") String username);

    User findById(@Param("userId") Long userId);

    int updateStatus(@Param("userId") Long userId, @Param("accountStatus") String accountStatus);

    int updateRole(@Param("userId") Long userId, @Param("roleType") String roleType);

    int updatePasswordHash(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);

    List<User> listWithFilter(@Param("keyword") String keyword,
                              @Param("roleType") String roleType,
                              @Param("accountStatus") String accountStatus,
                              @Param("offset") int offset,
                              @Param("size") int size);

    int countWithFilter(@Param("keyword") String keyword,
                        @Param("roleType") String roleType,
                        @Param("accountStatus") String accountStatus);

    int countActiveUsers();
}
