package com.fdu.werewolf.dao;

import com.fdu.werewolf.domain.GameRoom;
import com.fdu.werewolf.domain.RoleTemplate;
import com.fdu.werewolf.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GameRoomDAO {
    int insert(GameRoom room);

    GameRoom findByCode(@Param("roomCode") String roomCode);

    GameRoom findByCodeForUpdate(@Param("roomCode") String roomCode);

    GameRoom findById(@Param("roomId") Long roomId);

    int addMember(@Param("roomId") Long roomId, @Param("userId") Long userId);

    List<User> findMembers(@Param("roomId") Long roomId);

    int countMembers(@Param("roomId") Long roomId);

    int updateStatus(@Param("roomId") Long roomId, @Param("roomStatus") String roomStatus);

    int updateCurrentPlayers(@Param("roomId") Long roomId, @Param("currentPlayers") int currentPlayers);

    List<GameRoom> listPublicWaiting();

    List<GameRoom> listMyRooms(@Param("userId") Long userId);

    RoleTemplate getTemplate(@Param("templateId") Long templateId);

    List<RoleTemplate> listTemplates(@Param("userId") Long userId);

    int insertTemplate(RoleTemplate template);

    int updateTemplate(RoleTemplate template);
}
