package pl.kamjer.ShoppingListRecipeService.config;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@AllArgsConstructor
@EnableWebSecurity
@Profile("!test")
public class SecurityConfig {

    private JwtAuthenticationProvider jwtAuthenticationProvider;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {
        JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(authenticationManager);
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authenticationProvider(jwtAuthenticationProvider)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers(HttpMethod.OPTIONS).permitAll()
                                .requestMatchers(HttpMethod.GET, "/recipe/admin/all").hasAnyAuthority("ADMIN", "SUPER_ADMIN")
                                .requestMatchers(HttpMethod.PATCH, "/recipe/*/published").hasAnyAuthority("ADMIN", "SUPER_ADMIN")
                                .requestMatchers(HttpMethod.POST, "/tags").hasAnyAuthority("ADMIN", "SUPER_ADMIN")
                                .requestMatchers(HttpMethod.PUT, "/tags/**").hasAnyAuthority("ADMIN", "SUPER_ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/tags/**").hasAnyAuthority("ADMIN", "SUPER_ADMIN")
                                .requestMatchers(HttpMethod.GET, "/recipe/user").authenticated()
                                .requestMatchers(HttpMethod.GET).permitAll()
                                .anyRequest().authenticated()
                );
        return http.build();
    }
}
