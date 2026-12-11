package com.mehraab.ecommerce.config;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.constants.SecurityConstants;
import com.mehraab.ecommerce.security.CustomUserDetailsService;
import com.mehraab.ecommerce.security.JwtAuthenticationFilter;
import com.mehraab.ecommerce.security.JwtService;
import com.mehraab.ecommerce.security.RequestIdFilter;
import com.mehraab.ecommerce.security.RestAccessDeniedHandler;
import com.mehraab.ecommerce.security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Stateless JWT security. Path rules separate the three API surfaces:
 * {@code /auth} public, {@code /admin} STAFF only (plus method-level permissions), {@code /store}
 * public catalog with customer-only account areas.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_DOCS = {
            "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
                                                   RestAuthenticationEntryPoint entryPoint,
                                                   RestAccessDeniedHandler accessDeniedHandler,
                                                   CorsConfigurationSource corsConfigurationSource) {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .headers(h -> h
                        .referrerPolicy(r -> r.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                        .contentTypeOptions(c -> { }))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers(PUBLIC_DOCS).permitAll()
                        .requestMatchers("/media/**").permitAll()
                        .requestMatchers(ApiPaths.AUTH + "/me").authenticated()
                        .requestMatchers(ApiPaths.AUTH + "/**").permitAll()
                        .requestMatchers(ApiPaths.ADMIN + "/**").hasAuthority(SecurityConstants.AUTHORITY_STAFF)
                        .requestMatchers(ApiPaths.STORE + "/account/**", ApiPaths.STORE + "/cart/**",
                                ApiPaths.STORE + "/wishlist/**")
                        .hasAuthority(SecurityConstants.AUTHORITY_CUSTOMER)
                        .requestMatchers(ApiPaths.STORE + "/**").permitAll()
                        .anyRequest().denyAll())
                .addFilterBefore(new RequestIdFilter(), org.springframework.security.web.session.DisableEncodeUrlFilter.class)
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(CustomUserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}
