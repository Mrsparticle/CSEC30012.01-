package com.fdu.werewolf.dao;

import com.fdu.werewolf.domain.RoundEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoundEventDAO {
    int insert(RoundEvent event);

    int batchInsert(@Param("events") List<RoundEvent> events);

    List<RoundEvent> findByRecordId(@Param("recordId") Long recordId);

    List<RoundEvent> findByRound(@Param("recordId") Long recordId, @Param("roundNo") Integer roundNo);

    List<RoundEvent> findEventsForUser(@Param("recordId") Long recordId, @Param("userId") Long userId);

    List<RoundEvent> queryVoteEvents(@Param("recordId") Long recordId, @Param("roundNo") Integer roundNo);
}
