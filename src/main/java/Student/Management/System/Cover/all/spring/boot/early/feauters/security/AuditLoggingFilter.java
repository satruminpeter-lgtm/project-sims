package Student.Management.System.Cover.all.spring.boot.early.feauters.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

@Component
public class AuditLoggingFilter extends OncePerRequestFilter {
    private static final Logger audit= LoggerFactory.getLogger("AUIDIt");
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String path=request.getRequestURI();
        String method=request.getMethod();
        String ip= Optional.ofNullable(request.getHeader("X-Forwarede-For"))
                .orElse(request.getRemoteAddr());

        String user=Optional.ofNullable(request.getUserPrincipal()).map(Objects::toString).orElse("anomymous");

        audit.info("time={} ip={} method={} path={}", Instant.now(),ip,user,method,path);

        filterChain.doFilter(request,response);
    }
}
