package com.gomitolo.be.controllers;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.dto.output.UploadDTO;
import com.gomitolo.be.services.interfaces.IUploadServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/upload")
public class UploadController {

	private final IUploadServices uploadS;

	// consumes required, otherwise swagger doesn't recognize the upload as multipart
	@PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<UploadDTO> uploadImage(@RequestParam("file") MultipartFile file) throws Exception {

		String url = uploadS.saveImage(file);
		return ResponseEntity.ok(UploadDTO.builder()
				.url(url)
				.build());
	}

	@DeleteMapping("/image/{filename}")
	public ResponseEntity<ResponseDTO> deleteImage(@PathVariable String filename) throws Exception {

		uploadS.deleteImage(filename);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("delete successful")
				.build());
	}

}
