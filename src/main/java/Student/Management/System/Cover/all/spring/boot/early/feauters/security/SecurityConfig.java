package Student.Management.System.Cover.all.spring.boot.early.feauters.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtService jwtService;
    private final JwtAuthFilter jwtAuthFilter;
    private final RateLimiterFilter rateLimiterFilter;
    private final AuditLoggingFilter auditLoggingFilter;
    private final RefreshTokenService refreshTokenService;
    private final TempPasswordFilter tempPasswordFilter;

    public SecurityConfig(JwtService jwtService, JwtAuthFilter jwtAuthFilter, RateLimiterFilter rateLimiterFilter, AuditLoggingFilter auditLoggingFilter, RefreshTokenService refreshTokenService, TempPasswordFilter tempPasswordFilter) {
        this.jwtService = jwtService;
        this.jwtAuthFilter = jwtAuthFilter;
        this.rateLimiterFilter = rateLimiterFilter;
        this.auditLoggingFilter = auditLoggingFilter;
        this.refreshTokenService = refreshTokenService;
        this.tempPasswordFilter = tempPasswordFilter;
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http
                .csrf(csrf->csrf.disable())
                .sessionManagement(sess->sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth->auth
                        .requestMatchers(
                                "/auth/login",
                                "/auth/refresh",
                                "/auth/register/**",
                                "/departments/all/info/**",
                                "/admin/register/admin/**"  // 👈 Anyone can register admin
                        ).permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/head/**").hasRole("HOD")
                        .anyRequest().authenticated()
                );
        // order matters: rate limit -> audit -> jwt -> tempPassword
        http.addFilterBefore(rateLimiterFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(auditLoggingFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterAfter(tempPasswordFilter, JwtAuthFilter.class);

        return http.build();

    }
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

}

