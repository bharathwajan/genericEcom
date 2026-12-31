//package com.generic.ecom.controller;
//
//import com.generic.ecom.model.Users;
//import com.generic.ecom.view.security.SiginAndLoginService;
//import com.generic.ecom.view.security.ecomUserDetailsService;
//import jakarta.servlet.http.HttpServletRequest;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.util.Map;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.isNull;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//// Example of slice testing
//
//@WebMvcTest(LoginAndSignIn.class)
//@AutoConfigureMockMvc(addFilters = false) // Add this annotation
//class LoginAndSignInTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private SiginAndLoginService siginAndLoginService;
//    @MockBean
//    private com.generic.ecom.view.security.JWTService jwtService;
//    @MockBean
//    private ecomUserDetailsService ecomUserDetailsService;
//
//    @Test
//    void signIn() throws Exception {q
//        Users user = new Users();
//        user.setUserName("testUser");
//        user.setPassword("testPassword");
//
//        Map<String, String> response = Map.of("status", "success");
//        when(siginAndLoginService.signIn(any(Users.class))).thenReturn(response);
//        // this is a mock service layer code which
//        // will be given when the test hits the signIn method , so the purpose here is to test the controller layer and not the service layer so we are mocking the service layer response
//
//        mockMvc.perform(post("/signIn")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"userName\":\"testUser\",\"password\":\"testPassword\"}"))
//                .andExpect(status().isOk())
//                .andExpect(content().json("{\"status\":\"success\"}"));
//    }
//
//    @Test
//    void login() throws Exception {
//        Users user = new Users();
//        user.setUserName("testUser");
//        user.setPassword("testPassword");
//
//        Map<String, String> response = Map.of("status", "verified");
//
//
//        when(siginAndLoginService.verify(any(Users.class), any(HttpServletRequest.class))).thenReturn(response);
//
//        mockMvc.perform(post("/login")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"userName\":\"testUser\",\"password\":\"testPassword\"}"))
//                .andExpect(status().isOk())
//                .andExpect(content().json("{\"status\":\"verified\"}"));
//    }
//}
