package com.skillbridge.security;

import com.skillbridge.service.CustomUserDetailsService;
import com.skillbridge.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter
{
    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;
    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService customUserDetailsService)
    {
        this.jwtService = jwtService;
        this.customUserDetailsService = customUserDetailsService;
    }
    @Override
   protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException
    {

       String authHeader=request.getHeader("Authorization");

       if(authHeader!=null && authHeader.startsWith("Bearer ")) {
           String token = authHeader.substring(7);
           try {
               String email = jwtService.extractEmail(token);
               UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
               if (jwtService.isTokenValid(token, userDetails)) {

                   UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken
                           (
                                   userDetails, null, userDetails.getAuthorities());


                   SecurityContextHolder.getContext().setAuthentication(authentication);
               }
           } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
               SecurityContextHolder.clearContext();
           }
       }
           filterChain.doFilter(request,response);
    }
}