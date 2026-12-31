package com.generic.ecom.view.ConfigClasses;

import com.generic.ecom.view.Services.KeycloakIdpHintResolver;
import com.generic.ecom.view.security.OAuth2LoginSuccessHandler;
import com.generic.ecom.view.security.customFilters.IdempotencyFilter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.security.config.Customizer.withDefaults;

// think this file as a config file for the security purpose
// methods and uses


@Configuration
@EnableWebSecurity
public class SecurityConfig  {



    @Autowired
    private IdempotencyFilter idempotencyFilter;
    @Autowired
    private OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
    @Autowired
    private KeycloakIdpHintResolver KeycloakIdpHintResolver;


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        /*
        Bean to overide the default filter chain.
         */
        http.authorizeHttpRequests(request -> request.requestMatchers("/signIn","/healthCheck","/login")
                        .permitAll()
                        .anyRequest()
                        .authenticated()
                ).httpBasic(withDefaults())
                .csrf((csrf) -> csrf.disable())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(withDefaults()))
//                .addFilterBefore(JwtFilter, UsernamePasswordAuthenticationFilter.class) // since KeyCloak is going to handle it for us
                // Add it here, after authentication is confirmed
                .oauth2Login(oauth2 ->
                        oauth2.authorizationEndpoint(auth ->
                                        auth.authorizationRequestResolver(KeycloakIdpHintResolver))
                .successHandler(oAuth2LoginSuccessHandler))// this says what has to be done when a successfull response comes from the keyCloak
                .addFilterAfter(idempotencyFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
//        /*
//        This authentication bean is used to orchestrate the authentication process
//            * it uses the bean AuthenticationProvider to validate the user credentials and if the credentials are valid it will return an authenticated Authentication object
//         */
//        return config.getAuthenticationManager(); // since AuthenticationManager is an interface we need to return the implementation of it
//    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
//        return new WebSecurityCustomizer() {    --> this is calles ananomous class
//            @Override
//            public void customize(WebSecurity web) {
//                web.ignoring().requestMatchers("/signIn");
//            }
//        };
        return (webSecCust) -> webSecCust.ignoring().requestMatchers("/signIn","/healthCheck");  // this lambda implementation simplyfies the above lines
        // (web) create the class and the method inside it with @override and the contents after  --> will be pasted inside the method.
    }


}