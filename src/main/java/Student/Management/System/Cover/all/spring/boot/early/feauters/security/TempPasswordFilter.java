package Student.Management.System.Cover.all.spring.boot.early.feauters.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class TempPasswordFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path=request.getRequestURI();  //identify the request path

        //allow login and change password endpoint without blocking
        if(path.contains("/auth/login")||path.contains("/auth/change/password")||path.contains("/auth/refresh")){
            filterChain.doFilter(request,response);
            return;
        }
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        if (authentication!=null && authentication.getPrincipal() instanceof CustomUserDetails cud){
            if (cud.getUser().isTempPassword()){
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);//403
                response.getWriter().write("{\"error\":\"must change the password first\"}");
                return;
            }

        }
        filterChain.doFilter(request,response);

    }
}
