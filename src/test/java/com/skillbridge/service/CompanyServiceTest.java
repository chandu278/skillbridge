package com.skillbridge.service;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.Company;
import com.skillbridge.repository.CompanyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {
    @Mock
    private CompanyRepository companyRepository;
    @InjectMocks
    private CompanyService companyService;

    @Test
    void addCompanySavesAndReturnsCompany() {
        Company company = TestFixtures.company(null);
        when(companyRepository.save(company)).thenReturn(company);

        assertSame(company, companyService.addCompany(company));
        verify(companyRepository).save(company);
    }

    @Test
    void getCompanyListReturnsRepositoryResults() {
        List<Company> companies = List.of(TestFixtures.company(1L));
        when(companyRepository.findAll()).thenReturn(companies);

        assertSame(companies, companyService.getCompanyList());
        verify(companyRepository).findAll();
    }

    @Test
    void getCompanyByIdReturnsCompanyOrThrowsWhenMissing() {
        Company company = TestFixtures.company(1L);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.findById(2L)).thenReturn(Optional.empty());

        assertSame(company, companyService.getCompanyById(1L));
        assertEquals("Company not found",
                assertThrows(RuntimeException.class, () -> companyService.getCompanyById(2L)).getMessage());
    }

    @Test
    void deleteCompanyByIdDelegatesToRepository() {
        companyService.deleteCompanyById(3L);

        verify(companyRepository).deleteById(3L);
    }
}
