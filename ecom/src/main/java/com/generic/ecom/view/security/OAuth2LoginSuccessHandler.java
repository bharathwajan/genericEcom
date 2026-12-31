package com.generic.ecom.view.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.generic.ecom.DAOs.UserRepo;
import com.generic.ecom.DTOs.AuthResponseDTO;
import com.generic.ecom.model.Users;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepo userRepo;
    private final OAuth2AuthorizedClientService authorizedClientService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OAuth2LoginSuccessHandler(UserRepo userRepo, OAuth2AuthorizedClientService authorizedClientService) {
        this.userRepo = userRepo;
        this.authorizedClientService = authorizedClientService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OidcUser oidcUser = (OidcUser) oauthToken.getPrincipal();

        String email = oidcUser.getEmail();
        String firstName = oidcUser.getGivenName() != null ? oidcUser.getGivenName() : "";
        String lastName = oidcUser.getFamilyName() != null ? oidcUser.getFamilyName() : "";

        userRepo.findByEmail(email).orElseGet(() -> {
            Users newUser = new Users();
            newUser.setUserName(email);
            newUser.setEmail(email);
            newUser.setFirstName(firstName);
            newUser.setLastName(lastName);
            newUser.setWalletBalance(BigDecimal.ZERO);
            return userRepo.save(newUser);
        });

        OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                oauthToken.getAuthorizedClientRegistrationId(),
                oauthToken.getName()
        );

        String accessToken = client.getAccessToken().getTokenValue();
        String refreshToken = client.getRefreshToken() != null ? client.getRefreshToken().getTokenValue() : null;
        Long expiresIn = client.getAccessToken().getExpiresAt() != null
                ? ChronoUnit.SECONDS.between(Instant.now(), client.getAccessToken().getExpiresAt())
                : 300L;

        AuthResponseDTO dto = AuthResponseDTO.authenticated(
                email,
                accessToken,
                refreshToken,
                expiresIn,
                "Bearer"
        );

        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(dto));
    }
}