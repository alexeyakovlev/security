package com.yakovlev.security.service;

import com.yakovlev.security.model.Role;
import com.yakovlev.security.model.User;
import com.yakovlev.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SocialAppService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserRepository userRepository;
    private static final Logger logger = LoggerFactory.getLogger(SocialAppService.class);

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
        OAuth2User oAuth2User = delegate.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String userNameAttributeName = userRequest.getClientRegistration()
                .getProviderDetails()
                .getUserInfoEndpoint()
                .getUserNameAttributeName();

        Map<String, Object> attributes = oAuth2User.getAttributes();

        if ("github".equals(registrationId)) {
            return processGitHubUser(attributes, userNameAttributeName);
        }

        throw new OAuth2AuthenticationException("Unsupported provider: " + registrationId);
    }

    private OAuth2User processGitHubUser(Map<String, Object> attributes, String userNameAttributeName) {
        String githubId = String.valueOf(attributes.get("id"));
        String username = (String) attributes.get("login");
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String avatarUrl = (String) attributes.get("avatar_url");

        if (email == null || email.isEmpty()) {
            email = username + "@github.com";
        }
        String finalEmail = email;

        User user = userRepository.findByGithubId(githubId)
                .orElseGet(() -> {
                    User newUser = new  User();
                    newUser.setUsername(username);
                    newUser.setEmail(finalEmail);
                    newUser.setName(name);
                    newUser.setAvatarUrl(avatarUrl);
                    newUser.setRole(determineRole(username));
                    newUser.setCreatedAt(LocalDateTime.now());

                    User savedUser = userRepository.save(newUser);
                    logger.info("New user registered via GitHub: {}", username);
                    return savedUser;
                });

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        logger.info("User logged in via GitHub: {}", username);

        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        return new DefaultOAuth2User(authorities, attributes, userNameAttributeName);
    }

    private Role determineRole(String username) {
        if ("admin".equalsIgnoreCase(username) || username.contains("admin")) {
            return Role.ADMIN;
        }
        return Role.USER;
    }
}