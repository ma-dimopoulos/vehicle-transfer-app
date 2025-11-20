package gr.hua.dit.ds.vehicle_transfer_app.service;

import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found: " + username));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                // DISABLED IF: enabled=false OR active=false (soft deleted user)
                .disabled(!user.isEnabled() || !user.isActive())
                .authorities(
                        user.getRoles()
                                .stream()
                                .map(r -> r.getName())
                                .toArray(String[]::new)
                )
                .build();
    }
}