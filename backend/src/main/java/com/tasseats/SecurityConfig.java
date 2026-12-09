package com.tasseats;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.beans.factory.annotation.Value;
@Configuration
class SecurityConfig {
 @Bean UserDetailsService users(@Value("${ADMIN_PASSWORD:}") String password) {
  if(password.isBlank()) return new InMemoryUserDetailsManager();
  return new InMemoryUserDetailsManager(User.withUsername("admin").password(PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(password)).roles("ADMIN").build());
 }
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
  return http.httpBasic(org.springframework.security.config.Customizer.withDefaults())
   .csrf(c -> c.ignoringRequestMatchers("/api/checkout").csrfTokenRepository(org.springframework.security.web.csrf.CookieCsrfTokenRepository.withHttpOnlyFalse()))
   .authorizeHttpRequests(a -> a.requestMatchers(HttpMethod.GET,"/","/index.html","/*.js","/*.css","/favicon.ico","/api/products").permitAll().requestMatchers(HttpMethod.POST,"/api/checkout").permitAll().requestMatchers("/api/admin/**").hasRole("ADMIN").anyRequest().denyAll()).build();
 }
}