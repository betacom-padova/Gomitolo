package com.gomitolo.be.services.implementations;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.services.interfaces.IUploadServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UploadImpl implements IUploadServices {

	private final Path uploadPath;

	public UploadImpl(@Value("${app.upload.dir:uploads}") String uploadDir) {
		this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
		init();
	}

	// Creates the uploads folder if it doesn't exist yet
	private void init() {
		try {
			if (Files.notExists(uploadPath)) {
				Files.createDirectories(uploadPath);
			}
		} catch (IOException e) {
			throw new GomitoloException("upload-dir-error");
		}
	}

	@Override
	public String saveImage(MultipartFile file) throws Exception {
		log.debug("saveImage");

		if (file.isEmpty()) {
			throw new GomitoloException("upload-empty");
		}

		String originalName = file.getOriginalFilename().trim().replaceAll("\\s+", "_");

		String extension = Optional.of(originalName)
				.filter(name -> name.contains("."))
				.map(name -> name.substring(name.lastIndexOf(".")))
				.orElse("");

		// UUID in the name to avoid overwriting between uploads
		String baseName = extension.isEmpty() ? originalName : originalName.substring(0, originalName.lastIndexOf("."));
		String uniqueName = baseName + "-" + UUID.randomUUID().toString() + extension;

		Path destinationFile = uploadPath.resolve(uniqueName);

		try {
			Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new GomitoloException("upload-save-error");
		}

		return buildUrl(uniqueName);
	}

	@Override
	public void deleteImage(String filename) throws Exception {
		log.debug("deleteImage {}", filename);

		Path target = uploadPath.resolve(filename).normalize();

		
		if (!target.startsWith(uploadPath) || Files.notExists(target)) {
			throw new GomitoloException("upload-ntfnd");
		}

		try {
			Files.delete(target);
		} catch (IOException e) {
			throw new GomitoloException("upload-delete-error");
		}
	}

	// Builds the full url of the saved image
	private String buildUrl(String filename) {
		return ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/images/")
				.path(filename)
				.toUriString();
	}

}
