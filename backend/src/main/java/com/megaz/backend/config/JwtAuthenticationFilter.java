package com.megaz.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends GenericFilterBean {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String requestURI = httpRequest.getRequestURI();
        String token = jwtTokenProvider.resolveToken(httpRequest);

        System.out.println("DEBUG FILTER: Processing Request to " + requestURI);
        if (token == null) {
            String authHeader = httpRequest.getHeader("Authorization");
            System.out.println("DEBUG FILTER: Token is NULL. Raw Auth Header: " + authHeader);
        } else {
            System.out.println("DEBUG FILTER: Token Found.");
        }

        if (token != null && jwtTokenProvider.validateToken(token)) {
            Authentication auth = jwtTokenProvider.getAuthentication(token);
            SecurityContextHolder.getContext().setAuthentication(auth);
            
            System.out.println("DEBUG FILTER: Authenticated User: " + auth.getName());
            System.out.println("DEBUG FILTER: Authorities: " + auth.getAuthorities());
        } else if (token != null) {
             System.out.println("DEBUG FILTER: Token Validation Failed!");
        }
        
        chain.doFilter(request, response);
    }
}
