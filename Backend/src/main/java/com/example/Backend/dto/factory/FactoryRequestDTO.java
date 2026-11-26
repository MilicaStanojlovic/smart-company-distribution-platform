package com.example.Backend.dto.factory;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@Getter
@Setter
@ToString(exclude = "images")
public class FactoryRequestDTO {
    private String name;
    private String address;
    private Long locationId;
    private List<String> existingPictures;
    private MultipartFile[] images;
}
