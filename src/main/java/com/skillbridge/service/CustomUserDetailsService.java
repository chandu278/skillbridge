package com.skillbridge.service;


import com.skillbridge.model.User;
import com.skillbridge.repository.UserRepository;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;



import static org.springframework.security.core.userdetails.User.withUsername;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {

        User dbUser=userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

        return withUsername(dbUser.getEmail())
                .password(dbUser.getPassword())
                .roles(dbUser.getRole().name())
                .disabled(!dbUser.isEnabled())
                .build();
    }
}
