package com.example.demo.security;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;


@Component
public class SecurityUserDetailsService implements UserDetailsService {

    

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
    	UserDetails internalUser = null;
    	 System.out.println("[UserDetailsService] loadUserByUsername() called with username: " + username);

        if("AUTHENTICATION-SERVICE".equals(username))
        {
        	System.out.println(" [UserDetailsService] Detected INTERNAL SERVICE user");	
        	// This is not a real user, so we don’t look in DB.
        	List<GrantedAuthority> authoritiesBySpring = new ArrayList<>();
        	
        	 authoritiesBySpring.add(new SimpleGrantedAuthority("INTERNAL_SERVICE"));
        	 internalUser = User.builder()
                     .username("AUTHENTICATION-SERVICE")
                     .password("")
                     .authorities(authoritiesBySpring)
                     .build();

             System.out.println(" [UserDetailsService] Returning internal user with authorities: " + internalUser.getAuthorities());
             
             

        }
		return internalUser;
        
            
        }
        
    }  
     
   
