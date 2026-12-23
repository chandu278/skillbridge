package com.skillbridge.model;

import com.skillbridge.Enums.ProficiencyLevel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "job_skills", uniqueConstraints = {
        @UniqueConstraint(name = "uk_job_skill_job_id_skill_id", columnNames = {"job_id", "skill_id"})
})
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobSkill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(name = "required_level", nullable = false)
    @Enumerated(EnumType.STRING)
    private ProficiencyLevel requiredLevel;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weight;
}
