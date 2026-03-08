package com.example.huynhducdatb4.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OAuthService extends DefaultOAuth2UserService {
    private final UserService userService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // Load user from OAuth2 provider
        OAuth2User oAuth2User = super.loadUser(userRequest);
        
        // Extract email and name from OAuth2User attributes
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        
        // Create user if doesn't exist (with USER role)
        userService.saveOauthUser(email, name);
        
        // Load user from database with their roles
        var user = userService.findByUsername(name);
        
        // Get authorities from database (user roles)
        Collection<GrantedAuthority> authorities;
        if (user.isPresent()) {
            authorities = new HashSet<>(user.get().getAuthorities());
        } else {
            // Fallback (shouldn't happen after saveOauthUser)
            authorities = new HashSet<>(oAuth2User.getAuthorities());
        }
        
        // Return OAuth2User with authorities from database
        return new DefaultOAuth2User(
                authorities,
                oAuth2User.getAttributes(),
                "sub"
        );
    }
}

