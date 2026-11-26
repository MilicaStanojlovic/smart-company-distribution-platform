package com.example.Backend.dto.factory;

import com.example.Backend.dto.location.LocationDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FactoryResponseDTO implements Serializable {
    private Long id;
    private String name;
    private String address;
    private LocationDTO location;
    private List<String> pictures;
    private Boolean isOnline;
}
