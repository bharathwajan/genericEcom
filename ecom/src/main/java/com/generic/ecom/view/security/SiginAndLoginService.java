package com.generic.ecom.view.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.generic.ecom.DTOs.AuthResponseDTO;
import com.generic.ecom.model.Users;
import com.generic.ecom.DAOs.UserRepo;
import com.generic.ecom.view.ConfigClasses.KeycloakAdminConfig;
import com.generic.ecom.view.ExceptionHandling.BusinessException;
import com.generic.ecom.view.ExceptionHandling.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.core.Response;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class SiginAndLoginService {
    /*
    This service is used to handle the login and sign in functionality.
     */

    private final Keycloak keycloak;
    private final UserRepo userRepo;
    private final RestClient restClient = RestClient.create();

    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    public SiginAndLoginService(Keycloak keycloak, UserRepo userRepo) {
        this.keycloak = keycloak;
        this.userRepo = userRepo;
    }

    public AuthResponseDTO signIn(Users user) {
        // 1. Create user in Keycloak
        UserRepresentation kcUser = new UserRepresentation();
        kcUser.setUsername(user.getUserName());
        kcUser.setEmail(user.getEmail());
        kcUser.setFirstName(user.getFirstName());
        kcUser.setLastName(user.getLastName());
        kcUser.setEnabled(true);
        kcUser.setEmailVerified(true);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(user.getPassword());
        credential.setTemporary(false);
        kcUser.setCredentials(List.of(credential));

        try (Response response = keycloak.realm(realm).users().create(kcUser)) {
            if (response.getStatus() == 409) {
                throw new BusinessException(400, ErrorCode.ACCOUNT_NOT_CREATED, "User already exists in Keycloak");
            }
            if (response.getStatus() != 201) {
                throw new BusinessException(500, ErrorCode.ACCOUNT_NOT_CREATED, "Failed to create user in Keycloak");
            }
        }
        // 2. Save shadow profile in local DB (never store password locally)
        user.setPassword(null);
        if (user.getWalletBalance() == null) {
            user.setWalletBalance(BigDecimal.ZERO);
        }
        userRepo.save(user);
        return AuthResponseDTO.registered(user.getUserName());
    }

    public AuthResponseDTO verify(Users user) {
        try (Keycloak userKeycloak = KeycloakAdminConfig.createUserClient(user.getUserName(), user.getPassword())) {
            AccessTokenResponse tokenResponse = userKeycloak.tokenManager().getAccessToken();
            return AuthResponseDTO.authenticated(
                    user.getUserName(),
                    tokenResponse.getToken(),
                    tokenResponse.getRefreshToken(),
                    tokenResponse.getExpiresIn(),
                    tokenResponse.getTokenType()
            );
        } catch (NotAuthorizedException e) {
            throw new BusinessException(401, ErrorCode.INVALID_CREDENTIALS, "Invalid username or password");
        }

    }

    private record KeycloakTokenResponse(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("refresh_token") String refreshToken,
            @JsonProperty("expires_in") Long expiresIn,
            @JsonProperty("token_type") String tokenType
    ) {}
}
