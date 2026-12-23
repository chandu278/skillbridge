package com.skillbridge.model;

import java.util.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="skills")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Skill
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="skill_name",nullable = false)
    private String skillName;

    @JsonIgnore
    @OneToMany(mappedBy = "skill")
    private List<CandidateSkill> candidateSkills = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "skill")
    private List<MatchSkillDetail> matchSkillDetails = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "skill")
    private List<JobSkill> jobSkills = new ArrayList<>();
}
