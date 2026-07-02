package com.fdu.werewolf.dao;

import com.fdu.werewolf.domain.GameRecord;
import com.fdu.werewolf.domain.PlayerGameStatus;
import com.fdu.werewolf.domain.Role;
import com.fdu.werewolf.dto.CampWinRateDTO;
import com.fdu.werewolf.dto.GameRecordDTO;
import com.fdu.werewolf.dto.RoleWinRateDTO;
import com.fdu.werewolf.dto.StatFilter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GameRecordDAO {
    int insert(GameRecord record);

    GameRecord findById(@Param("recordId") Long recordId);

    GameRecord findByRoomId(@Param("roomId") Long roomId);

    int updateResult(@Param("recordId") Long recordId, @Param("winnerCamp") String winnerCamp);

    int insertRole(Role role);

    int batchInsertRoles(@Param("roles") List<Role> roles);

    Role findRoleByRecordAndUser(@Param("recordId") Long recordId, @Param("userId") Long userId);

    List<Role> findRolesByRecord(@Param("recordId") Long recordId);

    int markRoleDead(@Param("recordId") Long recordId, @Param("userId") Long userId);

    int insertPlayerStatus(PlayerGameStatus status);

    int batchInsertPlayerStatuses(@Param("statuses") List<PlayerGameStatus> statuses);

    List<PlayerGameStatus> findPlayerStatuses(@Param("recordId") Long recordId);

    int markPlayerDead(@Param("recordId") Long recordId,
                       @Param("userId") Long userId,
                       @Param("deathRound") Integer deathRound,
                       @Param("deathPhase") String deathPhase);

    int updatePlayerWins(@Param("recordId") Long recordId, @Param("winnerCamp") String winnerCamp);

    List<GameRecordDTO> queryRecordsWithFilter(@Param("userId") Long userId, @Param("filter") StatFilter filter);

    List<RoleWinRateDTO> queryPersonalRoleStats(@Param("userId") Long userId, @Param("filter") StatFilter filter);

    Integer countPersonalGames(@Param("userId") Long userId, @Param("filter") StatFilter filter);

    Integer countPersonalWins(@Param("userId") Long userId, @Param("filter") StatFilter filter);

    Integer countFinishedGames();

    List<CampWinRateDTO> queryCampWinStats();

    List<RoleWinRateDTO> queryGlobalRoleStats();
}
