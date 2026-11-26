package com.example.Backend.service.interfaces;

import com.example.Backend.dto.user.GetUserDTO;

public interface IPersonService {

    GetUserDTO getUserById(Long id);
}
