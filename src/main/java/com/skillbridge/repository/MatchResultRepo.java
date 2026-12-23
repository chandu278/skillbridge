package com.skillbridge.repository;

import com.skillbridge.model.MatchResult;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchResultRepo extends JpaRepository<MatchResult,Long>
{
     boolean existsByCandidate_IdAndJob_Id(Long candidateId, Long jobId);

     List<MatchResult>findByCandidate_Id(Long candidateId);

     List<MatchResult> findByJob_Id(Long jobId);
     Optional<MatchResult> findByCandidate_IdAndJob_Id(
            Long candidateId,
            Long jobId
    );


}
