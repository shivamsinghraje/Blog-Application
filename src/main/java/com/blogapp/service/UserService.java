package com.blogapp.service;

import com.blogapp.dto.RegisterDto;
import com.blogapp.dto.UserResDto;
import com.blogapp.entity.Role;
import com.blogapp.entity.User;
import com.blogapp.exception.ResourceNotFoundException;
import com.blogapp.repository.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public User register(RegisterDto dto) {
        return createUser(dto.getName(), dto.getEmail(), dto.getPassword(), Role.AUTHOR);
    }

    public User createUser(String name, String email, String rawPassword, Role role) {

        User user = new User();
        user.setName(name.trim());
        user.setEmail(normalize(email));
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(normalize(email));
    }

    // The logged-in user from the database or empty for anonymous visitors
    @Transactional(readOnly = true)
    public Optional<User> findCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        return userRepository.findByEmail(authentication.getName());
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with ID: " + id));
    }


    @Transactional(readOnly = true)
    public List<UserResDto> getAllUsers() {
        return userRepository.findAllOptions();
    }


    @Transactional(readOnly = true)
    public List<UserResDto> searchPublishedAuthors(String keyword) {

        String cleanKeyword = (keyword == null) ? "" : keyword.trim().toLowerCase();

        return userRepository.searchPublishedAuthors("%" + cleanKeyword + "%");
    }


    @Transactional(readOnly = true)
    public List<UserResDto> getAuthorsByIds(Collection<Long> ids) {

        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        return userRepository.findAllById(ids).stream()
                .sorted(Comparator.comparing(User::getName, String.CASE_INSENSITIVE_ORDER))
                .map(user -> new UserResDto(user.getId(), user.getName()))
                .toList();
    }

    // Spring Security calls this on login; the email is the username
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {

        User user = userRepository.findByEmail(normalize(email))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}