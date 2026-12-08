package com.inventory.order.security;


import com.inventory.order.entities.Permission;
import com.inventory.order.entities.Role;
import com.inventory.order.entities.User;
import com.inventory.order.repositories.RoleRepository;
import com.inventory.order.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Component
public class DefaultUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    private Logger logger = LoggerFactory.getLogger(DefaultUserDetailsService.class);
    @Autowired
    private RoleRepository roleRepository;

    @Override
    @Transactional()
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.info("Fetch user by username = {}", username);

        User user = userRepository.findByUsernameWithRolesAndPermissions(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No user is registered with given username: " + username));


        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(getAuthorities(user))
                .disabled(!user.isEnabled())
                .accountLocked(user.isAccountLocked())
                .build();
    }

    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        logger.info("getAuthorities() : authorities : {}", user.getRoles());
        for (Role role : user.getRoles()) {
            for(Permission permission : role.getPermissions()){
                logger.info("Permission : {}", permission);
                authorities.add(new SimpleGrantedAuthority(permission.getName()));
            }
        }

        logger.debug("Total authorities for user {}: {}", user.getEmail(), authorities.size());
        return authorities;
    }
}

