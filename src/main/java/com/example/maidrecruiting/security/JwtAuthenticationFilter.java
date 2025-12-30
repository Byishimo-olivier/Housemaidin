package com.example.maidrecruiting.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final com.example.maidrecruiting.service.UserDetailsServiceImpl userDetailsService;
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, com.example.maidrecruiting.service.UserDetailsServiceImpl userDetailsService) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = getJwtFromRequest(request);
            if (!StringUtils.hasText(token)) {
                log.debug("No JWT token found in request headers for {} {}", request.getMethod(), request.getRequestURI());
            } else {
                log.debug("JWT token found, validating... for {} {}", request.getMethod(), request.getRequestURI());
            }

            if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {
                String username = tokenProvider.getUsernameFromToken(token);
                log.debug("JWT validated, username={} for request {} {}", username, request.getMethod(), request.getRequestURI());
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else if (StringUtils.hasText(token)) {
                String tprefix = token.length() > 20 ? token.substring(0,20) + "..." : token;
                log.debug("JWT token present but failed validation (token-start={}) for request {} {}", tprefix, request.getMethod(), request.getRequestURI());
            }
        } catch (Exception ex) {
            log.warn("Exception while processing JWT authentication: {}", ex.getMessage());
            // don't rethrow so that unauthenticated requests still reach the security handlers
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearer = request.getHeader("Authorization");
        if (!StringUtils.hasText(bearer)) {
            log.debug("No Authorization header present for request {} {}", request.getMethod(), request.getRequestURI());
            return null;
        }
        if (bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        } else {
            String preview = bearer.length() > 40 ? bearer.substring(0, 20) + "..." + bearer.substring(bearer.length() - 10) : bearer;
            log.debug("Authorization header present but does not start with 'Bearer '. Header preview: {} for request {} {}", preview, request.getMethod(), request.getRequestURI());
            return null;
        }
    }
}
