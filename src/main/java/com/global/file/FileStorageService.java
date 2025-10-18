package com.global.file;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileStorageService {

	@Value("${application.file.uploud.photos-output-path}")
	private String fileUploudpath;
	
	public String saveFile(
			@Nonnull MultipartFile sourceFile,
			@Nonnull Integer userId) {
		final String fileUploudSubPath = "user" + File.separator + userId;
		return uploudFile(sourceFile, fileUploudSubPath);
	}

	private String uploudFile(
			@Nonnull MultipartFile sourceFile, 
			@Nonnull String fileUploudSubPath) {
		final String finalUploudPath = fileUploudpath + File.separator + fileUploudSubPath;
		File targetFolder = new File(finalUploudPath);
		if (!targetFolder.exists()) {
			boolean folderCreated = targetFolder.mkdirs();
			if(!folderCreated) {
				log.warn("Failed to create the target folder");
				return null;
			}	
		}
		final String fileExtension = getFileExtension(sourceFile.getOriginalFilename());
		final String targetFilePath = finalUploudPath + File.separator + System.currentTimeMillis() + "." + fileExtension;
		Path targetPath = Paths.get(targetFilePath);
		try {
			Files.write(targetPath, sourceFile.getBytes());
			log.info("File saved to : "+ targetFilePath);
			return targetFilePath;
		} catch (Exception e) {
			log.error("File was not saved", e);
		}
		return null;
	}

	private String getFileExtension(String fileName) {
		if (fileName == null || fileName.isEmpty()) {
			return " ";
		}
		int lastDotIndex = fileName.lastIndexOf(".");
		if (lastDotIndex == -1) {
			return " ";
		}
		return fileName.substring(lastDotIndex + 1).toLowerCase();
	}

}
