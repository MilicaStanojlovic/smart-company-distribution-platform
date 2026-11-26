package com.example.Backend.service.interfaces;

import com.example.Backend.domain.Company;
import com.example.Backend.dto.company.CompanyRegistrationDTO;
import com.example.Backend.dto.company.GetCompanyDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.List;

public interface ICompanyService {

    Company createCompanyRequest(CompanyRegistrationDTO dto) throws IOException;

    Page<GetCompanyDTO> getAllCompanies(Pageable pageable);

    Page<GetCompanyDTO> getPendingCompanies(Pageable pageable);

    GetCompanyDTO getCompanyById(Long id);

    Company approveCompany(Long id);

    Company declineCompany(Long id, String reason);

    Page<GetCompanyDTO> getCompaniesByOwner(Long ownerId, Pageable pageable);
}
