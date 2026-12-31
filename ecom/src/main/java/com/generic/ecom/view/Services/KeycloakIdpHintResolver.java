package com.generic.ecom.view.Services;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class KeycloakIdpHintResolver implements OAuth2AuthorizationRequestResolver {
    /*
    Hitting http://localhost:8082/oauth2/authorization/google redirects to Keycloak with ?kc_idp_hint=google -→ Keycloak immediately forwards the browser to Google's sign-in page.
    Hitting http://localhost:8082/oauth2/authorization/github redirects to Keycloak with ?kc_idp_hint=github -→ Keycloak immediately forwards the browser to GitHub's sign-in page.
     */
    private final DefaultOAuth2AuthorizationRequestResolver defaultResolver;

    public KeycloakIdpHintResolver(ClientRegistrationRepository clientRegistrationRepository) {
        this.defaultResolver = new DefaultOAuth2AuthorizationRequestResolver(
                clientRegistrationRepository, "/oauth2/authorization");
    }

    @Override
    public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
        return customizeRequest(request, extractIdpHint(request));
    }

    @Override
    public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
        return customizeRequest(request, extractIdpHint(request));
    }

    private String extractIdpHint(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri.endsWith("/oauth2/authorization/google")) {
            return "google";
        }
        if (uri.endsWith("/oauth2/authorization/github")) {
            return "github";
        }
        return request.getParameter("kc_idp_hint");
    }

    private OAuth2AuthorizationRequest customizeRequest(HttpServletRequest request, String idpHint) {
        if (idpHint == null || idpHint.isBlank()) {
            return defaultResolver.resolve(request);
        }

        // Delegate to the single "keycloak" client registration in application.yml
        OAuth2AuthorizationRequest baseRequest = defaultResolver.resolve(request, "keycloak");
        if (baseRequest == null) {
            return null;
        }

        Map<String, Object> extraParams = new HashMap<>(baseRequest.getAdditionalParameters());
        extraParams.put("kc_idp_hint", idpHint);

        return OAuth2AuthorizationRequest.from(baseRequest)
                .additionalParameters(extraParams)
                .build();
    }
}
