package com.skillbridge;

import com.skillbridge.model.Candidate;
import com.skillbridge.model.Company;
import com.skillbridge.model.Job;
import com.skillbridge.model.Skill;

import java.util.ArrayList;

public final class TestFixtures {
    private TestFixtures() {
    }

    public static Candidate candidate(Long id) {
        return new Candidate(id, "Ada Lovelace", "ada@example.com", null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    public static Company company(Long id) {
        return new Company(id, "SkillBridge", new ArrayList<>());
    }

    public static Job job(Long id, Company company) {
        return new Job(id, "Developer", company, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    public static Skill skill(Long id) {
        return new Skill(id, "Java", new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }
}
