package com.skillbridge.repository;

import com.skillbridge.model.MatchSkillDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchSkillDetailRepository extends JpaRepository<MatchSkillDetail, Long> {
    List<MatchSkillDetail> findByMatchResult_Id(Long matchResultId);

    List<MatchSkillDetail> findBySkill_Id(Long skillId);

    boolean existsByMatchResult_IdAndSkill_Id(Long matchResultId, Long skillId);


    @Modifying
    @Query("DELETE FROM MatchSkillDetail msd WHERE msd.matchResult.id = :id")
    void deleteByMatchResult_Id(@Param("id") Long id);
}
