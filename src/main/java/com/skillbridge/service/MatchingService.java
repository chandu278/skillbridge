package com.skillbridge.service;

import com.skillbridge.Enums.MatchStatus;
import com.skillbridge.Enums.ProficiencyLevel;
import com.skillbridge.model.*;
import com.skillbridge.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MatchingService {


    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;
    private final CandidateSkillRepository candidateSkill;
    private final JobSkillRepository jobSkill;
    private final MatchSkillDetailRepository matchSkillDetail;
    private final MatchResultRepo matchResultRepo;


    public MatchingService(
            CandidateSkillRepository candidateSkill,
            JobSkillRepository jobSkill,
            MatchSkillDetailRepository matchSkillDetail,
            MatchResultRepo matchResultRepo,
            CandidateRepository candidateRepository,
            JobRepository jobRepository) {

        this.candidateSkill = candidateSkill;
        this.jobSkill = jobSkill;
        this.matchSkillDetail = matchSkillDetail;
        this.matchResultRepo = matchResultRepo;
        this.candidateRepository = candidateRepository;
        this.jobRepository = jobRepository;
    }

    @Transactional
    public MatchResult calculateMatch(Long candidateId, Long jobId) {

        // 1. Fetch the candidate and job using their IDs.
        // If either does not exist, stop the matching process.

        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate not found with id: " + candidateId));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));

        // 2. Fetch all skills declared by the candidate
        // and all skills required by the job.

        List<CandidateSkill> cs = candidateSkill.findByCandidate_Id(candidateId);
        List<JobSkill> js = jobSkill.findByJob_Id(jobId);

        // 3. A job must have at least one required skill to calculate a match.

        if (js.isEmpty()) {
            throw new RuntimeException("Job has no required skills");
        }

        // 4. Check whether a match result already exists for this candidate and job.
        // Reuse it if found; otherwise, create a new MatchResult.

       Optional<MatchResult>existing=matchResultRepo.findByCandidate_IdAndJob_Id(candidateId, jobId);
       MatchResult matchResult=existing.orElseGet(MatchResult::new);
       matchResult.setCandidate(candidate);
       matchResult.setJob(job);

        // 5. Initialize the total required weight and total matching score.

        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal totalScore = BigDecimal.ZERO;

        // Store individual skill matching details before saving them.

        List<MatchSkillDetail> details = new ArrayList<>();

        // 6. Calculate the total weight of all skills required by the job.

        for (JobSkill jsk : js) {
            totalWeight = totalWeight.add(jsk.getWeight());
        }

        // 7. Ensure that the total weight of all required skills is exactly 100.
        // This keeps the matching score calculation consistent.

        if (totalWeight.compareTo(BigDecimal.valueOf(100)) != 0) {
            throw new RuntimeException("Total job skill weight must be equal to 100");
        }

        // 8. Process every skill required by the job individually.

        for (JobSkill requiredSkill : js) {

            CandidateSkill matchedSkill = null;

            // 9. Search the candidate's skills to find a matching required skill.
            // Compare skill IDs rather than skill names.

            for (CandidateSkill csk : cs) {
                if (csk.getSkill().getId().equals(requiredSkill.getSkill().getId())) {
                    matchedSkill = csk;
                    break;
                }
            }

            // 10. Initialize the candidate's proficiency, match status,
            // and scoring factor.
            // By default, assume the candidate does not have this skill.

            ProficiencyLevel candidateLevel = null;
            MatchStatus status = MatchStatus.MISSING;
            BigDecimal factor = BigDecimal.ZERO;

            // 11. If the candidate does not have the required skill,
            // mark it as MISSING and assign zero contribution.

            if (matchedSkill == null) {
                candidateLevel = null;
                status = MatchStatus.MISSING;
                factor = BigDecimal.ZERO;

            } else {

                // 12. Get the candidate's proficiency and the job's required proficiency.

                candidateLevel = matchedSkill.getProficiencyLevel();
                ProficiencyLevel requiredLevel = requiredSkill.getRequiredLevel();

                // 13. Compare proficiency levels using their numerical ranks.

                if (candidateLevel.getRank() >= requiredLevel.getRank()) {

                    // Candidate meets or exceeds the required proficiency.
                    status = MatchStatus.MATCHED;
                    factor = new BigDecimal("1.0");

                } else
                    {

                    // Candidate's proficiency is below the required level.
                    // Calculate how many levels the candidate is behind.

                    int level = requiredLevel.getRank() - candidateLevel.getRank();

                    if (level == 1) {

                        // Candidate is one level below the requirement.
                        status = MatchStatus.PARTIAL;
                        factor = new BigDecimal("0.7");

                    } else {

                        // Candidate is two levels below the requirement.
                        status = MatchStatus.PARTIAL;
                        factor = new BigDecimal("0.4");
                    }
                }
            }


            // 14. Convert the proficiency factor into a percentage.
            // Example: factor 0.7 becomes 70%.

            BigDecimal skillPercentage = factor.multiply(new BigDecimal("100"));

            // 15. Calculate how much this particular skill contributes
            // to the candidate's overall matching score.

            BigDecimal contribution = requiredSkill.getWeight().multiply(factor);

            // 16. Create a detailed record explaining how the candidate
            // performed against this particular job requirement.

            MatchSkillDetail detail = new MatchSkillDetail();

            detail.setMatchResult(matchResult);
            detail.setSkill(requiredSkill.getSkill());
            detail.setRequiredLevel(requiredSkill.getRequiredLevel().name());

            // Record the candidate's proficiency or MISSING if they lack the skill.

            if (matchedSkill == null) {
                detail.setCandidateLevel("MISSING");
            } else {
                detail.setCandidateLevel(candidateLevel.name());
            }

            // Store the calculated percentage and matching status.

            detail.setMatchPercentage(skillPercentage);
            detail.setStatus(status.name());

            // Collect this skill's details for persistence later.

            details.add(detail);

            // 17. Add this skill's weighted contribution to the overall score.

            totalScore = totalScore.add(contribution);
        }
        matchResult.setCalculatedAt(LocalDateTime.now());

        // 18. Calculate the final weighted matching percentage.
        // Divide the total earned score by the total required weight,
        // then convert the result into a percentage.

        BigDecimal finalScore = totalScore
                .divide(totalWeight, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);

        // 19. Store the final matching score in the MatchResult.

        matchResult.setMatchScore(finalScore);

        // 20. Save the MatchResult and its individual skill details.
        if(existing.isPresent())
        {
            matchSkillDetail.deleteByMatchResult_Id(matchResult.getId());
            matchSkillDetail.flush();
        }


        matchResultRepo.save(matchResult);

        matchSkillDetail.saveAll(details);

        return matchResult;
    }
    }