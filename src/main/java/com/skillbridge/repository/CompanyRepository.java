package com.skillbridge.repository;

import com.skillbridge.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long>
{


}
