package com.example.Backend.dto.manager;

import com.example.Backend.domain.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ManagerListItem {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private AccountStatus status;
    private String profileImage;

}
