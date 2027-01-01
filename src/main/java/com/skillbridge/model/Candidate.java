package com.skillbridge.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Entity
@Table(name="candidates")
public class Candidate
{

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long  id;

    @Getter
    @Setter
    @Column(nullable=false, length=100)
    private String name;

    @Setter
    @Getter
    @Column(nullable=false,length=150)
    private String email;


    @OneToOne(mappedBy = "candidate", cascade = CascadeType.ALL)
    @JsonManagedReference
    private CandidateProfile candProfile;

    @JsonIgnore
    @OneToMany(mappedBy = "candidate")
    private List<CandidateSkill> candidateSkills = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "candidate")
    private List<Application> applications = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "candidate")
    private List<MatchResult> matchResults = new ArrayList<>();


    public void setCandProfile(CandidateProfile candProfile) {
        this.candProfile = candProfile;

        if (candProfile != null) {
            candProfile.setCandidate(this);
            System.out.println("Candidate assigned: " + candProfile.getCandidate().getName());
        }
    }







}
