package com.example.Backend.service.interfaces;
import org.springframework.web.multipart.MultipartFile;
public interface IFileStorageService {
    String storeFile(MultipartFile file);
    String getFileUrl(String fileName);
}
