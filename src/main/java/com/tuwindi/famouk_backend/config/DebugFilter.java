package com.tuwindi.famouk_backend.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class DebugFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestURI = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        String origin = httpRequest.getHeader("Origin");
        String authorization = httpRequest.getHeader("Authorization");
        
        System.out.println("=== DEBUG FILTER ===");
        System.out.println("URI: " + requestURI);
        System.out.println("Method: " + method);
        System.out.println("Origin: " + origin);
        System.out.println("Authorization: " + authorization);
        
        // Continuer la chaîne de filtres
        chain.doFilter(request, response);
        
        System.out.println("Response Status: " + httpResponse.getStatus());
        System.out.println("=== END DEBUG ===");
    }
}