package com.skillbridge.repository;

import com.skillbridge.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long>
{

    boolean existsByCandidate_IdAndJob_Id(Long candidateId, Long jobId);

    List<Application> findByCandidate_Id(Long candidateId);

    List<Application> findByJob_Id(Long jobId);
}
