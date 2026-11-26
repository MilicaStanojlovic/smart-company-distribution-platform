package com.example.Backend.service.interfaces;

import com.example.Backend.dto.manager.ManagerListItem;
import org.springframework.data.domain.Page;

public interface IManagerService {
    Page<ManagerListItem> search(String query, int page, int size);
    void blockManager(Long managerId);
    void unblockManager(Long managerId);
}
