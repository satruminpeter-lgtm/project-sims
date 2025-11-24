package Student.Management.System.Cover.all.spring.boot.early.feauters.security;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final CustomerUserDetailsService userDetailsService;

    public JwtAuthFilter(JwtService jwtService, CustomerUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header=request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request,response);
            return;
        }

        String token=header.substring(7);
        try {
            if (jwtService.isTokenExpired(token)){
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"access_token_expired\"}");
                return;
            }
            String username=jwtService.extractSubject(token);
            if (username==null){
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            // Load user (optional: you can skip DB load if you trust JWT subject and roles)
            var userDetails=userDetailsService.loadUserByUsername(username);

            // Build authorities from token roles
            List<SimpleGrantedAuthority> authorities=jwtService.extractRoles(token)
                    .stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
            var auth=new UsernamePasswordAuthenticationToken(userDetails,null,authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }catch (JwtException ex){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"invalid_jwt\"}");
            return;
        } catch (Exception e) {
            // unexpected error: log it and return 500
            logger.error("JWT filter error", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"internal_error\"}");
            return;
        }
        filterChain.doFilter(request,response);
        return;
    }
}
