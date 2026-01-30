//package org.shivam.config;
//
//import org.shivam.service.tenant.UserService;
//import org.shivam.service.tenant.impl.EPayUserDetailsService;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.crypto.factory.PasswordEncoderFactories;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//public class WebSecurityConfig {
//
//    @Bean
//    public UserDetailsService userDetailsService(UserService userService) {
//        return new EPayUserDetailsService(userService);
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
//    }
//
//    @Bean
//    public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
//                                                            PasswordEncoder passwordEncoder) {
//        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
//        authProvider.setUserDetailsService(userDetailsService);
//        authProvider.setPasswordEncoder(passwordEncoder);
//        return authProvider;
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
//        return config.getAuthenticationManager();
//    }
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationProvider authenticationProvider)
//            throws Exception {
//        http.csrf(csrf -> csrf.disable())
//                .authorizeHttpRequests(
//                        auth -> auth.requestMatchers("/**", "/api/v1/login", "/public/**", "/h2-console/**")
//                                .permitAll()
//                                .anyRequest()
//                                .authenticated())
//                .logout(logout -> logout.logoutUrl("/logout")
//                        .permitAll()
//                        .logoutSuccessHandler(((request, response, authentication) -> response.setStatus(200))))
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()))
//                .exceptionHandling(
//                        exception -> exception.authenticationEntryPoint((request, response, authException) -> {
//                            response.sendError(401, "Unauthorized");
//                        }))
//                .authenticationProvider(authenticationProvider); // Use the provided authenticationProvider
//
//        return http.build();
//    }
//
//}
