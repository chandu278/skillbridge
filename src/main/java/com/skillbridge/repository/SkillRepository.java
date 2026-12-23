package com.skillbridge.repository;

import com.skillbridge.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Long>
{
}
