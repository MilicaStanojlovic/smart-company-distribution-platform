package com.example.Backend.controller;

import com.example.Backend.dto.manager.ManagerListItem;
import com.example.Backend.service.ManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/managers")
@CrossOrigin(origins = "*")
public class ManagerController {
    @Autowired
    private ManagerService managerService;


    @GetMapping
    public Page<ManagerListItem> searchManagers(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return managerService.search(q, page, size);
    }

    @PutMapping("/{managerId}/block")
    public void block(@PathVariable Long managerId) {
        managerService.blockManager(managerId);
    }


    @PutMapping("/{managerId}/unblock")
    public void unblock(@PathVariable Long managerId) {
        managerService.unblockManager(managerId);
    }

}
