package com.generic.ecom.controller;

import com.generic.ecom.DTOs.AuthResponseDTO;
import com.generic.ecom.model.Users;
import com.generic.ecom.view.Aspects.TrackTime;
import com.generic.ecom.view.security.SiginAndLoginService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class LoginAndSignIn {


    public final SiginAndLoginService siginAndLoginService; // views(service) layer

    public LoginAndSignIn(SiginAndLoginService siginAndLoginService) {
        this.siginAndLoginService = siginAndLoginService;
    }


    @PostMapping("/signIn")
    public ResponseEntity<AuthResponseDTO> signIn(@RequestBody Users user) {
        AuthResponseDTO response = siginAndLoginService.signIn(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @TrackTime // custom aspect to track the time taken by the method to execute
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody Users user, HttpServletRequest request){
        // spring security will have this endpoint exposed for us but we are overriding it for our own implementation
        // to override this endpoint we need to configure the filter chain also refer the securityConfig.java if we didn't override
        // the default filter chain spring will always its own implementation for login page.
        System.out.println("Login Request received");
        AuthResponseDTO response = siginAndLoginService.verify(user);
        return ResponseEntity.ok(response);
        // the authentication was handled by spring security where the username and password is send thriugh authentication tab in postman
        // even with implementation if someone send creds via authentication tab it will still work
        // but it wont work if some send userName password in body of the request
        // to make it work we had written a custom logic in verify method

    }
}
