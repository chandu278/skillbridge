package com.skillbridge.service;

import com.skillbridge.model.Company;
import com.skillbridge.repository.CompanyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompanyService {
    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public Company addCompany(Company company) {
        return companyRepository.save(company);
    }
    public List<Company> getCompanyList(){
        return companyRepository.findAll();
    }

    public Company getCompanyById(Long id){
        return companyRepository.findById(id).orElseThrow(() -> new RuntimeException("Company not found"));
    }
    public void deleteCompanyById(Long id){
        companyRepository.deleteById(id);
    }
}
