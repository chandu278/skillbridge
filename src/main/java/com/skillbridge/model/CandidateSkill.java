package com.skillbridge.model;

import com.skillbridge.Enums.ProficiencyLevel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name="candidate_skills")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CandidateSkill
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name="candidate_id", nullable=false)
    private Candidate candidate;

    @ManyToOne
    @JoinColumn(name ="skill_id", nullable=false)
    private Skill skill;

    @Column(name = "proficiency_level", nullable = false)
    @Enumerated(EnumType.STRING)
    private ProficiencyLevel proficiencyLevel;

    @Column(name = "years_of_experience")
    private BigDecimal yearsOfExperience;
}
