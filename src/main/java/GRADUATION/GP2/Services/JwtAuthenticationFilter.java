package GRADUATION.GP2.Services;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class  JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtilService jwtUtilService;
    private final CustomerWorkerService customerWorkerService;

    public JwtAuthenticationFilter(JwtUtilService jwtUtilService, CustomerWorkerService customerWorkerService) {
        this.jwtUtilService = jwtUtilService;
        this.customerWorkerService = customerWorkerService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();
        System.out.println("Request Path: " + path);

        // Allow unauthenticated access to specific public endpoints
        if (path.equals("/user/customer/signup")
                || path.equals("/user/worker/signup")
                || path.equals("/customer/forgetPassword")
                || path.equals("/worker/forgetPassword")
                || path.equals("/admin/encryptPassword")) {
            System.out.println("Public path accessed, skipping auth filter.");
            filterChain.doFilter(request, response);
            return;
        }

        // Check for Bearer token
        String authHeader = request.getHeader("Authorization");
        System.out.println("Auth Header: " + authHeader);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String jwt = authHeader.substring(7);
            System.out.println("Extracted JWT: " + jwt);

            try {
                if (jwtUtilService.validateToken(jwt)) {
                    String username = jwtUtilService.extractUsername(jwt);
                    System.out.println("Extracted Username: " + username);

                    List<String> roles = jwtUtilService.extractAuthorities(jwt);
                    System.out.println("Extracted Roles: " + roles);

                    List<GrantedAuthority> authorities = roles.stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList());

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(username, null, authorities);

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    System.out.println("Authentication set for user: " + username);
                } else {
                    System.out.println("Invalid JWT token.");
                }
            } catch (Exception e) {
                System.out.println("JWT processing error: " + e.getMessage());
            }
        } else {
            System.out.println("No valid Authorization header found.");
        }

        filterChain.doFilter(request, response);
    }
}
