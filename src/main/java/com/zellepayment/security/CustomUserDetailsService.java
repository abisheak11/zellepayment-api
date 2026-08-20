package com.zellepayment.security;

import com.zellepayment.entity.Users;
import com.zellepayment.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UsersRepository usersRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String emailOrPhone) throws UsernameNotFoundException {
        log.info("Attempting to load user by identifier: {}", emailOrPhone);
        
        Users user = usersRepository.findByEmail(emailOrPhone)
                .orElseGet(() -> {
                    Users u = usersRepository.findByPhoneNumber(emailOrPhone);
                    if (u == null) {
                        log.error("User not found with email or phone: {}", emailOrPhone);
                        throw new UsernameNotFoundException("User not found with email or phone: " + emailOrPhone);
                    }
                    return u;
                });

        return UserPrincipal.create(user);
    }
}
