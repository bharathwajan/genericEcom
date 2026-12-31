package com.generic.ecom.DTOs;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponseDTO(
        String message,
        String username,
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("expires_in") Long expiresIn,
        @JsonProperty("token_type") String tokenType
) {
    public static AuthResponseDTO registered(String username) {
        return new AuthResponseDTO("User registered successfully", username, null, null, null, null);
    }

    public static AuthResponseDTO authenticated(
            String username,
            String accessToken,
            String refreshToken,
            Long expiresIn,
            String tokenType
    ) {
        return new AuthResponseDTO("Login successful", username, accessToken, refreshToken, expiresIn, tokenType);
    }
}
