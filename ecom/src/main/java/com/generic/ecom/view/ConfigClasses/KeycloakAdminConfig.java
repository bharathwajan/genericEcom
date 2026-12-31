package com.generic.ecom.view.ConfigClasses;

import jakarta.annotation.PostConstruct;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeycloakAdminConfig {

    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    @Bean
    public Keycloak keycloakAdminClient() {
        /*
        This bean is used in SignInAndLoginService to create a Keycloak instance for admin operations.
        It uses the client credentials grant type to authenticate with Keycloak.
         */
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .build();
    }

    private static String staticServerUrl;
    private static String staticRealm;
    private static String staticClientId;
    private static String staticClientSecret;

    @PostConstruct
    void init() {
        staticServerUrl = serverUrl;
        staticRealm = realm;
        staticClientId = clientId;
        staticClientSecret = clientSecret;
    }

    public static Keycloak createUserClient(String username, String password) {
        return KeycloakBuilder.builder()
                .serverUrl(staticServerUrl)
                .realm(staticRealm)
                .grantType(OAuth2Constants.PASSWORD)
                .clientId(staticClientId)
                .clientSecret(staticClientSecret)
                .username(username)
                .password(password)
                .build();
    }
}