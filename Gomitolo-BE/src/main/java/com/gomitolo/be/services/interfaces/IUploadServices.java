package com.gomitolo.be.services.interfaces;

import org.springframework.web.multipart.MultipartFile;

public interface IUploadServices {

	String saveImage(MultipartFile file) throws Exception;

	void deleteImage(String filename) throws Exception;

}
