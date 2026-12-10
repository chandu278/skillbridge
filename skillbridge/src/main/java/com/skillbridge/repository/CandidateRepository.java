package com.skillbridge.repository;

import com.skillbridge.model.Candidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.mapping.JpaPersistentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long>
{
    @Query("SELECT c FROM Candidate c WHERE c.name=:name")
    List<Candidate>findByName(@Param("name") String name);
    List<Candidate>findByNameContaining(String name);
    List<Candidate>findByNameStartingWith(String name);

    @Query("SELECT c FROM Candidate c WHERE c.name = :name OR c.email= :email")
    List<Candidate>findByNameOrEmail(@Param("name")String name,@Param("email") String email);


    @Query("SELECT c FROM Candidate c WHERE c.name = :name AND c.email= :email")
    List<Candidate>findByNameAndEmail(@Param("name")String name,@Param("email") String email);


    Page<Candidate> findAll(Pageable pageable);

}
