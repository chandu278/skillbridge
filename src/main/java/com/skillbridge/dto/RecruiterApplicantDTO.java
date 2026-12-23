package com.skillbridge.dto;

import com.skillbridge.Enums.MatchStatus;
import com.skillbridge.model.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RecruiterApplicantDTO
{
    private Long applicationId;
    private Long candidateId;
    private String candidateName;
    private ApplicationStatus applicationStatus;
    private LocalDateTime applicationDate;
    private BigDecimal matchScore;
}
