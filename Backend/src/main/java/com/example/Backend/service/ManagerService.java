package com.example.Backend.service;

import com.example.Backend.domain.Manager;
import com.example.Backend.domain.enums.AccountStatus;
import com.example.Backend.dto.common.RestPageImpl;
import com.example.Backend.dto.manager.ManagerListItem;
import com.example.Backend.repository.ManagerRepository;
import com.example.Backend.service.interfaces.IFileStorageService;
import com.example.Backend.service.interfaces.IManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
@Transactional
public class ManagerService implements IManagerService {

    @Autowired
    private ManagerRepository managerRepository;

    @Autowired
    private IFileStorageService fileStorageService;


    @Transactional(readOnly = true)
    @Cacheable(value = "managerSearch", key = "{#query, #page, #size}")
    @Override
    public Page<ManagerListItem> search(String query, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("id").descending());

        if (query == null || query.trim().length() < 2) {
            return new RestPageImpl<>(new ArrayList<>(), pageRequest, 0);
        }

        Page<ManagerListItem> managers = managerRepository.searchManagers(
                query.trim(),
                pageRequest
        );

        managers.forEach(manager -> {
            if (manager.getProfileImage() != null) {
                manager.setProfileImage(
                        fileStorageService.getFileUrl(manager.getProfileImage())
                );
            }
        });

        return new RestPageImpl<>(
                managers.getContent(),
                managers.getPageable(),
                managers.getTotalElements()
        );
    }


    @CacheEvict(value = "managerSearch", allEntries = true)
    @Override
    public void blockManager(Long managerId) {
        Manager manager = managerRepository.findById(managerId)
                .orElseThrow();

        manager.getUserAccount().setStatus(AccountStatus.BLOCKED);
        managerRepository.save(manager);
    }


    @CacheEvict(value = "managerSearch", allEntries = true)
    @Override
    public void unblockManager(Long managerId) {
        Manager manager = managerRepository.findById(managerId)
                .orElseThrow();

        manager.getUserAccount().setStatus(AccountStatus.ACTIVE);
        managerRepository.save(manager);
    }

}
