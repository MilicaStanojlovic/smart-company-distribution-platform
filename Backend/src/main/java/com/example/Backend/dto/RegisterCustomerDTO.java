package com.example.Backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterCustomerDTO  {
    public String firstName;
    public String lastName;
    public String email;
    public String password;
}