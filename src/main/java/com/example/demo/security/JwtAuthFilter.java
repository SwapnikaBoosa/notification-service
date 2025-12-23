package com.example.demo.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

	@Autowired
	private JwtService jwtService;

	@Autowired
	private SecurityUserDetailsService userDetailsService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
	        throws ServletException, IOException {

		//Get token from Authorization header
		final String authHeader = request.getHeader("Authorization");

		final String token;

		final String username;

		// If no header or not starting with Bearer -> skip this filter
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		// Extract token from header
		token = authHeader.substring(7);

		
		try {
			
			// Extract username (staffId) from token now username has staffId
			username = jwtService.extractUsername(token);

		} catch (Exception ex) {
			// invalid token
			filterChain.doFilter(request, response);
			return;
		}
		
		//If username found and no one is authenticated yet

		if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) 
		{
			UserDetails userDetails = userDetailsService.loadUserByUsername(username);

			//Validate the token with username
			if (jwtService.isTokenValid(token, userDetails.getUsername())) 
			{
				//Create authentication object (staffId + authorities)
				UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails,
				        null, userDetails.getAuthorities());

				//Set authentication in SecurityContext (Spring now knows the user is valid)
				SecurityContextHolder.getContext().setAuthentication(authToken);
				filterChain.doFilter(request, response);
				return;
			}
			
		}
		//not external jwt token i.e., internal service token
		//username-will have "AUTHENTICATION-SERVICE"
		else if( "AUTHENTICATION-SERVICE".equals(username))
		{ 
			UserDetails userDetails = userDetailsService.loadUserByUsername(username);
			//create authentication obj with the internal authority
			UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
					userDetails,
			        null,
			        userDetails.getAuthorities());
			SecurityContextHolder.getContext().setAuthentication(authToken);
			filterChain.doFilter(request, response);
			return;
		}
		
		//continue normally
		filterChain.doFilter(request, response);
	}
	
}
