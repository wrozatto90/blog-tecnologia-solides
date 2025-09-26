package com.blog.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {
  private final Path fileStorageLocation;

  public FileStorageService(@Value("${file.upload-dir:uploads}") String uploadDir) {
    this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
    try {
      Files.createDirectories(this.fileStorageLocation);
    } catch (Exception ex) {
      throw new RuntimeException("Could not create upload dir", ex);
    }
  }

  public String storeFile(MultipartFile file) {
    String fileName = StringUtils.cleanPath(System.currentTimeMillis() + "-" + file.getOriginalFilename());
    try {
      if(fileName.contains("..")) {
        throw new RuntimeException("Filename contains invalid path sequence " + fileName);
      }
      Path target = this.fileStorageLocation.resolve(fileName);
      Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
      return fileName;
    } catch (IOException ex) {
      throw new RuntimeException("Could not store file " + fileName, ex);
    }
  }

  public Path load(String filename) {
    return this.fileStorageLocation.resolve(filename).normalize();
  }
}
