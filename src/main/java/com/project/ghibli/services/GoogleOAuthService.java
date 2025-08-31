package com.project.ghibli.services;

import com.project.ghibli.model.User;
import com.project.ghibli.repository.UserRepo;
import com.project.ghibli.util.AuthProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleOAuthService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final UserRepo userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String clientSecret;

    @Value("${spring.security.oauth2.client.registration.google.redirect-uri}")
    private String redirectUri;

    @Value("${spring.security.oauth2.client.registration.google.scope}")
    private String scope;

    public String auth(String code) {
        try {
            // Exchange authorization code for tokens
            String tokenEndpoint = "https://oauth2.googleapis.com/token";

            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("code", code);
            params.add("client_id", clientId);
            params.add("client_secret", clientSecret);
            params.add("redirect_uri", redirectUri);
            params.add("grant_type", "authorization_code");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<MultiValueMap<String, String>> request =
                    new HttpEntity<>(params, headers);

            ResponseEntity<Map> tokenResponse =
                    restTemplate.postForEntity(tokenEndpoint, request, Map.class);

            if (tokenResponse.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("Failed to get token from Google");
            }

            System.out.println("tokenResponse " + tokenResponse.getBody());

            String idToken = (String) tokenResponse.getBody().get("id_token");
            String accessToken = (String) tokenResponse.getBody().get("access_token");

            // Get user info from id_token
            String userInfoUrl = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
            ResponseEntity<Map> userInfoResponse = restTemplate.getForEntity(userInfoUrl, Map.class);

            System.out.println("userInfoResponse " +  userInfoResponse);

            if (userInfoResponse.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("Failed to get user info from Google");
            }

            Map<String, Object> userInfo = userInfoResponse.getBody();
            System.out.println("userInfo " + userInfo);
            String email = (String) userInfo.get("email");
            String name = (String) userInfo.get("name");

            // Check if user already exists
            UserDetails userDetails;
            try {
                userDetails = userDetailsService.loadUserByUsername(email);
            } catch (Exception e) {
                // If not found, create new user
                User user = new User();
                user.setEmail(email);
                user.setName(name);
                user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                user.setProvider(AuthProvider.GOOGLE);
                userRepository.save(user);
                userDetails = userDetailsService.loadUserByUsername(email);
            }

            // Generate JWT token
            return jwtService.generate(userDetails.getUsername());

        } catch (Exception e) {
            log.error("Exception occurred while handling Google OAuth callback ", e);
            throw new RuntimeException("OAuth authentication failed", e);
        }
    }
}
