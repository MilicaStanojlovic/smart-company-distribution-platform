package com.example.Backend.dto.factory;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FactoryOptionDTO implements Serializable {
    Long id;
    String name;
    String city;
}
