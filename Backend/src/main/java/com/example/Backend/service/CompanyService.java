package com.example.Backend.service;

import com.example.Backend.domain.*;
import com.example.Backend.domain.enums.RegistrationStatus;
import com.example.Backend.dto.common.RestPageImpl;
import com.example.Backend.dto.company.CompanyRegistrationDTO;
import com.example.Backend.dto.company.GetCompanyDTO;
import com.example.Backend.dto.location.LocationDTO;
import com.example.Backend.repository.CompanyRepository;
import com.example.Backend.repository.CustomerRepository;
import com.example.Backend.repository.LocationRepository;
import com.example.Backend.service.interfaces.ICompanyService;
import com.example.Backend.service.interfaces.IFileStorageService;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CompanyService implements ICompanyService {

    @Autowired
    private IFileStorageService fileStorageService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AuthService authService;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ModelMapper modelMapper;

    private final String UPLOAD_DIR = "uploads/";

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"companies", "companyLists", "ownerCompanies"}, allEntries = true)
    public Company createCompanyRequest(CompanyRegistrationDTO dto) throws IOException {

        Company company = new Company();
        company.setName(dto.getName());
        company.setAddress(dto.getAddress());

        Person customer = authService.getAuthenticatedUser();
        company.setOwnerId(customer.getId());

        if (dto.getLocationIds() != null && !dto.getLocationIds().isEmpty()) {
            List<Location> selectedLocations = locationRepository.findAllById(dto.getLocationIds());

            company.setOperatingLocations(selectedLocations);

            if (!selectedLocations.isEmpty()) {
                company.setCity(selectedLocations.get(0).getCity());
                company.setCountry(selectedLocations.get(0).getCountry());
            }
        }

        List<String> storedAgencyPictureNames = new ArrayList<>();
        if (dto.getImages() != null && dto.getImages().length > 0) {
            for (MultipartFile file : dto.getImages()) {
                if (!file.isEmpty()) {
                    String fileName = fileStorageService.storeFile(file);
                    storedAgencyPictureNames.add(fileName);
                }
            }
        }
        company.setPictures(storedAgencyPictureNames);

        List<String> storedAgencyDocumentNames = new ArrayList<>();
        if (dto.getDocuments() != null && dto.getDocuments().length > 0) {
            for (MultipartFile file : dto.getDocuments()) {
                if (!file.isEmpty()) {
                    String fileName = fileStorageService.storeFile(file);
                    storedAgencyDocumentNames.add(fileName);
                }
            }
        }
        company.setDocumentPaths(storedAgencyDocumentNames);

        return companyRepository.save(company);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(
            value = "companyLists",
            key = "'all-' + #pageable.pageNumber + '-' + #pageable.pageSize",
            condition = "#pageable.pageNumber < 2",
            unless = "#result.content.isEmpty()"
    )
    public Page<GetCompanyDTO> getAllCompanies(Pageable pageable) {

        Page<Company> companyPage = companyRepository.findAll(pageable);

        List<GetCompanyDTO> dtos = companyPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new RestPageImpl<>(dtos, pageable, companyPage.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(
            value = "companyLists",
            key = "'pending-' + #pageable.pageNumber + '-' + #pageable.pageSize",
            condition = "#pageable.pageNumber < 2",
            unless = "#result.content.isEmpty()"
    )
    public Page<GetCompanyDTO> getPendingCompanies(Pageable pageable) {

        Page<Company> companyPage = companyRepository.findByStatus(RegistrationStatus.PENDING, pageable);

        List<GetCompanyDTO> dtos = companyPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new RestPageImpl<>(dtos, pageable, companyPage.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "companies", key = "#id")
    public GetCompanyDTO getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company not found with ID: " + id));

        GetCompanyDTO getCompanyDTO = new GetCompanyDTO();
        getCompanyDTO.setId(company.getId());
        getCompanyDTO.setName(company.getName());
        getCompanyDTO.setCreatedAt(company.getCreatedAt());
        getCompanyDTO.setAddress(company.getAddress());
        getCompanyDTO.setCity(company.getCity());
        getCompanyDTO.setCountry(company.getCountry());
        getCompanyDTO.setOwnerId(company.getOwnerId());
        getCompanyDTO.setStatus(company.getStatus());

        List<LocationDTO> locationDTOs = company.getOperatingLocations().stream()
                .map(location -> modelMapper.map(location, LocationDTO.class))
                .collect(Collectors.toList());
        getCompanyDTO.setOperatingLocations(locationDTOs);

        if (company.getPictures() != null && !company.getPictures().isEmpty()) {
            List<String> urls = company.getPictures().stream()
                    .filter(fileName -> isImageFile(fileName))
                    .map(fileStorageService::getFileUrl)
                    .collect(Collectors.toList());
            getCompanyDTO.setPictures(urls);
        } else {
            getCompanyDTO.setPictures(null);
        }

        List<String> allFiles = new ArrayList<>();
        if (company.getDocumentPaths() != null) allFiles.addAll(company.getDocumentPaths());

        if (!allFiles.isEmpty()) {
            List<String> urls = allFiles.stream()
                    .filter(fileName -> fileName.toLowerCase().endsWith(".pdf"))
                    .map(fileStorageService::getFileUrl)
                    .collect(Collectors.toList());
            getCompanyDTO.setDocumentPaths(urls);
        } else {
            getCompanyDTO.setDocumentPaths(null);
        }

        return getCompanyDTO;
    }

    private boolean isImageFile(String fileName) {
        if (fileName == null) return false;
        String lowerName = fileName.toLowerCase();
        return lowerName.endsWith(".jpg") ||
                lowerName.endsWith(".jpeg") ||
                lowerName.endsWith(".png") ||
                lowerName.endsWith(".webp");
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "companies", key = "#id"),
            @CacheEvict(value = {"companyLists", "ownerCompanies"}, allEntries = true)
    })
    public Company approveCompany(Long id) {

        Company company =  companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company not found with ID: " + id));

        company.setStatus(RegistrationStatus.APPROVED);
        company.setRejectionReason(null);

        return companyRepository.save(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Caching(evict = {
            @CacheEvict(value = "companies", key = "#id"),
            @CacheEvict(value = {"companyLists", "ownerCompanies"}, allEntries = true)
    })
    public Company declineCompany(Long id, String reason) {

        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company not found with ID: " + id));

        company.setStatus(RegistrationStatus.DECLINED);
        company.setRejectionReason(reason);

        Company savedCompany = companyRepository.save(company);

        Customer owner = customerRepository.findById(company.getOwnerId())
                .orElseThrow(() -> new EntityNotFoundException("Owner not found for company"));

        String fullName = owner.getFirstName() + " " + owner.getLastName();

        emailService.sendCompanyRejectionEmail(
                owner.getUserAccount().getEmail(),
                fullName,
                company.getName(),
                reason
        );

        return savedCompany;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(
            value = "ownerCompanies",
            key = "#ownerId + '-' + #pageable.pageNumber + '-' + #pageable.pageSize",
            condition = "#pageable.pageNumber < 2",
            unless = "#result.content.isEmpty()")
    public Page<GetCompanyDTO> getCompaniesByOwner(Long ownerId, Pageable pageable) {

        Page<Company> companyPage = companyRepository.findAllByOwnerId(ownerId, pageable);

        List<GetCompanyDTO> dtos = companyPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new RestPageImpl<>(dtos, pageable, companyPage.getTotalElements());
    }

    private GetCompanyDTO convertToDTO(Company company) {
        GetCompanyDTO dto = new GetCompanyDTO();

        dto.setId(company.getId());
        dto.setName(company.getName());
        dto.setOwnerId(company.getOwnerId());
        dto.setAddress(company.getAddress());
        dto.setCity(company.getCity());
        dto.setCountry(company.getCountry());
        dto.setStatus(company.getStatus());

        if (company.getRejectionReason() != null) {
            dto.setRejectionReason(company.getRejectionReason());
        }

        if (company.getOperatingLocations() != null) {
            List<LocationDTO> locationDTOs = company.getOperatingLocations().stream()
                    .map(loc -> {
                        LocationDTO locDto = new LocationDTO();
                        locDto.setId(loc.getId());
                        locDto.setCity(loc.getCity());
                        locDto.setCountry(loc.getCountry());
                        locDto.setLatitude(loc.getLatitude());
                        locDto.setLongitude(loc.getLongitude());
                        return locDto;
                    })
                    .collect(Collectors.toList());
            dto.setOperatingLocations(locationDTOs);
        }

        if (company.getPictures() != null && !company.getPictures().isEmpty()) {
            List<String> urls = company.getPictures().stream()
                    .filter(fileName -> isImageFile(fileName))
                    .map(fileStorageService::getFileUrl)
                    .collect(Collectors.toList());
            dto.setPictures(urls);
        } else {
            dto.setPictures(null);
        }

        List<String> allFiles = new ArrayList<>();
        if (company.getDocumentPaths() != null) allFiles.addAll(company.getDocumentPaths());

        if (!allFiles.isEmpty()) {
            List<String> urls = allFiles.stream()
                    .filter(fileName -> fileName.toLowerCase().endsWith(".pdf"))
                    .map(fileStorageService::getFileUrl)
                    .collect(Collectors.toList());
            dto.setDocumentPaths(urls);
        } else {
            dto.setDocumentPaths(null);
        }

        return dto;
    }

    private int getStatusScore(RegistrationStatus status) {
        switch (status) {
            case APPROVED: return 1;
            case PENDING: return 2;
            case DECLINED: return 3;
            default: return 4;
        }
    }
}