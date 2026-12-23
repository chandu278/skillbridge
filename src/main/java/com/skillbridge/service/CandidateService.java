package com.skillbridge.service;


import com.skillbridge.model.Candidate;
import com.skillbridge.repository.CandidateRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CandidateService {
   private final CandidateRepository candRepo;

   public CandidateService(CandidateRepository candRepo) {
       this.candRepo = candRepo;
   }

    public Candidate addCandidate(Candidate candidate) {

        if (candidate.getCandProfile() != null) {
            candidate.getCandProfile().setCandidate(candidate);
        }

        return candRepo.save(candidate);
    }

    public List<Candidate> getCandidateList(){

       return candRepo.findAll();
    }
    public  Candidate findCandidateById(int candidateId){
       Candidate existing=candRepo.findById((long) candidateId).
               orElseThrow(()-> new RuntimeException("Candidate not found with id: " + candidateId));
       return existing;
    }

    public Candidate updateCandidate(int candidateId,Candidate updatedCandidate){
      Candidate existing=candRepo.findById((long)candidateId).orElse(null);
        if(existing==null){
            throw new RuntimeException("Candidate not found with id: " + candidateId);
        }
        existing.setName( updatedCandidate.getName() );
        existing.setEmail( updatedCandidate.getEmail() );
        return candRepo.save(existing);
    }


    public void deleteCandidate(int candidateId){
        Candidate existing=candRepo.findById((long)candidateId).orElse(null);
        if(existing==null){
            throw new RuntimeException("Candidate not found with id: " + candidateId);
        }
        candRepo.delete(existing);
    }

    public List<Candidate> findCandidateByName(String name){
       return candRepo.findByName(name);
    }

    public List<Candidate> findCandidateByNameContaining(String name) {
        return candRepo.findByNameContaining(name);
    }

    public List<Candidate>findCandidateByNameStartingWith(String name){
       return candRepo.findByNameStartingWith(name);

    }

    public List<Candidate> findCandidateByNameAndEmail(String name, String email) {
       return candRepo.findByNameAndEmail(name, email);

    }

    public List<Candidate> findCandidateByNameOrEmail(String name, String email) {
       return candRepo.findByNameOrEmail(name, email);

    }


    public Page<Candidate>getAllCandidates(Pageable pageable)
    {

        return candRepo.findAll(pageable);
    }
}
