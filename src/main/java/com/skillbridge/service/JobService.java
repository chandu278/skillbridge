package com.skillbridge.service;


import com.skillbridge.model.Company;
import com.skillbridge.model.Job;
import com.skillbridge.repository.CompanyRepository;
import com.skillbridge.repository.JobRepository;
import org.apache.el.stream.Optional;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.antlr.v4.runtime.tree.xpath.XPath.findAll;

@Service
public class JobService
{
    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    public JobService(JobRepository jobRepository, CompanyRepository companyRepository) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
    }

    public Job saveJob(Job job)
    {
      Company company = job.getCompany();

      if (company == null || company.getId() == null)
      {
            throw new RuntimeException("Company ID is required");
      }
      Company existingComany=companyRepository.findById(company.getId()).orElseThrow(() -> new RuntimeException("Company not found with id: " + company.getId()));
      job.setCompany(existingComany);
      return jobRepository.save(job);

    }

    public Job getJobById(Long id){
        return jobRepository.findById(id).orElseThrow(() -> new RuntimeException("Job not found"));
    }

    public void deleteJobById(Long id){
        if(jobRepository.existsById(id)){
            jobRepository.deleteById(id);
        }
        else{
            throw new RuntimeException("Job not found");
        }

    }

    public List<Job> getJobList(){

        return jobRepository.findAll();
    }

}
