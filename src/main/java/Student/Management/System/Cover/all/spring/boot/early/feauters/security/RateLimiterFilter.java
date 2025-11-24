package Student.Management.System.Cover.all.spring.boot.early.feauters.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiterFilter implements Filter {
    private final Map<String,Deque<Instant>> requests=new ConcurrentHashMap<>();
    private final int maxRequests=20;
    private final long windowSeconds = 60;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request=(HttpServletRequest) servletRequest;//covert to get header
        String ip= Optional.ofNullable(request.getHeader("X-forwarded-for"))
                .orElse(request.getRemoteAddr());  //get client ip

        Deque<Instant> deque=requests.computeIfAbsent(ip,k->new ArrayDeque<>());
        Instant now=Instant.now();

        synchronized (deque){
            while (!deque.isEmpty()&&deque.peekFirst().plusSeconds(windowSeconds).isBefore(now));
            deque.pollFirst();
        }
        if (deque.size()>=maxRequests){
            HttpServletResponse response=(HttpServletResponse) servletResponse;
            response.setStatus(429); //Too much request
            response.getWriter().write("{\"Error\":\"too_ many_ request\"}");
            return;
        }
        deque.addLast(now);
        chain.doFilter(servletRequest,servletResponse);
    }

}
