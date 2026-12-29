package com.gomitolo.be.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.gomitolo.be.models.User;
import com.gomitolo.be.security.jwt.JwtService;

import tools.jackson.databind.ObjectMapper;

@Component
public class TestHelper {

    @Autowired
    private MockMvc mock;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JwtService jwtService;

    private String bearerToken(User user) {
        return "Bearer " + jwtService.generateAccessToken(user);
    }

    public ResultActions getAuth(String url, User user) throws Exception {
        return mock.perform(MockMvcRequestBuilders
                .get(url)
                .header("Authorization", bearerToken(user)));
    }

    public ResultActions patchAuth(String url, Object req, User user)
            throws Exception {
        return mock.perform(MockMvcRequestBuilders
                .patch(url)
                .header("Authorization", bearerToken(user))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));
    }
    
    public ResultActions postAuth(String url, Object req, User user)
            throws Exception {
        return mock.perform(MockMvcRequestBuilders
                .post(url)
                .header("Authorization", bearerToken(user))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));
    }
    
    public ResultActions post(String url, Object req) throws Exception{
        return mock.perform(MockMvcRequestBuilders
                            .post(url)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)));
    }
    
    public ResultActions patch(String url, Object req) throws Exception{
        return mock.perform(MockMvcRequestBuilders
                            .patch(url)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)));
    }
    
    public ResultActions delete(String url, Object params) throws Exception{
        return mock.perform(MockMvcRequestBuilders
                            .delete(url,params));
    }
    
    public ResultActions get(String url, Object params) throws Exception{
        return mock.perform(MockMvcRequestBuilders
                            .get(url,params));
    }
    
    public ResultActions get(String url) throws Exception{
        return mock.perform(MockMvcRequestBuilders
                            .get(url));
    }
    
    
}