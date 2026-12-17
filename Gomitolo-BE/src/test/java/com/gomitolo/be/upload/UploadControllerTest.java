package com.gomitolo.be.upload;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.jayway.jsonpath.JsonPath;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UploadControllerTest {

	@Autowired
	private MockMvc mock;

	@Test
	@Order(1)
	public void uploadImage() throws Exception {

		MockMultipartFile file = new MockMultipartFile(
				"file", "foto.jpg", "image/jpeg", "contenuto finto immagine".getBytes());

		mock.perform(MockMvcRequestBuilders.multipart("/rest/upload/image").file(file))
				.andExpect(status().is2xxSuccessful())
				.andExpect(jsonPath("$.url", notNullValue()));
	}

	@Test
	@Order(2)
	public void uploadImageEmpty() throws Exception {

		MockMultipartFile file = new MockMultipartFile(
				"file", "vuoto.jpg", "image/jpeg", new byte[0]);

		mock.perform(MockMvcRequestBuilders.multipart("/rest/upload/image").file(file))
				.andExpect(status().is4xxClientError());
	}

	@Test
	@Order(3)
	public void deleteImage() throws Exception {

		MockMultipartFile file = new MockMultipartFile(
				"file", "daEliminare.jpg", "image/jpeg", "contenuto finto immagine".getBytes());

		String response = mock.perform(MockMvcRequestBuilders.multipart("/rest/upload/image").file(file))
				.andReturn().getResponse().getContentAsString();

		String url = JsonPath.read(response, "$.url");
		String filename = url.substring(url.lastIndexOf("/") + 1);

		mock.perform(MockMvcRequestBuilders.delete("/rest/upload/image/{filename}", filename))
				.andExpect(status().is2xxSuccessful())
				.andExpect(jsonPath("$.msg", notNullValue()));
	}

	@Test
	@Order(4)
	public void deleteImageNotFound() throws Exception {

		mock.perform(MockMvcRequestBuilders.delete("/rest/upload/image/{filename}", "non-esiste.jpg"))
				.andExpect(status().is4xxClientError());
	}

}
