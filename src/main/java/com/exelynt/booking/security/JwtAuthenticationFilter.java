package com.exelynt.booking.security;

import com.exelynt.booking.service.CustomUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {


    private final JwtService jwtService;

    private final CustomUserDetailsService userDetailsService;


    @Override
    protected void doFilterInternal(

            HttpServletRequest request,

            HttpServletResponse response,

            FilterChain filterChain

    ) throws ServletException, IOException {


        final String authHeader =
                request.getHeader("Authorization");


        // ============================================================
        // NO AUTHORIZATION HEADER
        // ============================================================

        if (authHeader == null
                || !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(
                    request,
                    response
            );

            return;
        }


        // ============================================================
        // EXTRACT JWT
        // ============================================================

        final String jwt =
                authHeader.substring(7);


        try {

            // ========================================================
            // EXTRACT USERNAME
            // ========================================================

            final String username =
                    jwtService.extractUsername(jwt);


            if (username == null
                    || username.isBlank()) {

                filterChain.doFilter(
                        request,
                        response
                );

                return;
            }


            // ========================================================
            // CHECK EXISTING AUTHENTICATION
            // ========================================================

            if (SecurityContextHolder
                    .getContext()
                    .getAuthentication() != null) {

                filterChain.doFilter(
                        request,
                        response
                );

                return;
            }


            // ========================================================
            // LOAD USER
            // ========================================================

            UserDetails userDetails =
                    userDetailsService
                            .loadUserByUsername(username);


            // ========================================================
            // VALIDATE JWT
            // ========================================================

            if (jwtService.isTokenValid(
                    jwt,
                    userDetails
            )) {


                UsernamePasswordAuthenticationToken authentication =

                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );


                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );


                SecurityContextHolder
                        .getContext()
                        .setAuthentication(
                                authentication
                        );
            }


        } catch (Exception exception) {

            /*
             * Invalid / expired JWT.
             *
             * Do not authenticate the request.
             * Spring Security will subsequently
             * handle the request as unauthenticated.
             */
            SecurityContextHolder
                    .clearContext();
        }


        filterChain.doFilter(
                request,
                response
        );
    }
}