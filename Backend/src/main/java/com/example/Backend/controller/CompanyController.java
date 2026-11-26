package com.example.Backend.controller;

import com.example.Backend.domain.Company;
import com.example.Backend.dto.company.CompanyRegistrationDTO;
import com.example.Backend.dto.company.GetCompanyDTO;
import com.example.Backend.dto.company.RejectionDTO;
import com.example.Backend.service.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "*")
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    @GetMapping
    public ResponseEntity<Page<GetCompanyDTO>> getAllCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(companyService.getAllCompanies(pageable));
    }

    @GetMapping("/pending")
    public ResponseEntity<Page<GetCompanyDTO>> getPendingCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(companyService.getPendingCompanies(pageable));
    }
    @GetMapping("/{id}")
    public ResponseEntity<GetCompanyDTO> getCompanyById(@PathVariable Long id) {
        return ResponseEntity.ok(companyService.getCompanyById(id));
    }

    @GetMapping("/my-companies/{ownerId}")
    public ResponseEntity<Page<GetCompanyDTO>> getMyCompanies(
            @PathVariable Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(companyService.getCompaniesByOwner(ownerId, pageable));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<Company> approveCompany(@PathVariable Long id) {
        return ResponseEntity.ok(companyService.approveCompany(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Company registerCompany(@ModelAttribute CompanyRegistrationDTO dto) throws IOException {
        return companyService.createCompanyRequest(dto);
    }

    @PutMapping("/{id}/decline")
    public ResponseEntity<Company> declineCompany(@PathVariable Long id, @RequestBody RejectionDTO rejectionDTO) {
        return ResponseEntity.ok(companyService.declineCompany(id, rejectionDTO.getReason()));
    }
}
