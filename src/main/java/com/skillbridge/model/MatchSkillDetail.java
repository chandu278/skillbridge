package com.skillbridge.model;

import com.skillbridge.Enums.MatchStatus;
import com.skillbridge.Enums.ProficiencyLevel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "match_skill_details")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MatchSkillDetail
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "required_level", nullable = false)

    private String requiredLevel;

    @Column(name = "candidate_level", nullable = false)

    private String candidateLevel;

    @Column(name = "match_percentage", nullable = false)
    private BigDecimal matchPercentage;

    @Column(nullable = false)
    private String status;

    @ManyToOne
    @JoinColumn(name = "match_result_id", nullable = false)
    private MatchResult matchResult;

    @ManyToOne
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;
}
