package pl.gut.mateusz.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class JWTAuthorizationFilter extends BasicAuthenticationFilter {

    public JWTAuthorizationFilter(AuthenticationManager authenticationManager) {
        super(authenticationManager);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        final String secretKey = "root";

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            SecurityContextHolder.getContext().setAuthentication(null);

            chain.doFilter(request, response);
            return;
        }

        Claims claims;
        try {
            claims = Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token.replace("Bearer ",
                    "")).getBody();
        } catch (ExpiredJwtException ex) {
            logger.error("Token expired", ex);
            SecurityContextHolder.getContext().setAuthentication(null);
            response.setStatus(401);
            return;
        }
        String authorities = claims.get("authorities", String.class);
        List<SimpleGrantedAuthority> authorityList = new ArrayList<>();

        if (authorities != null && !authorities.isEmpty()) {
            authorityList = Arrays.stream(authorities
                    .split(","))
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
        }
        String subject = claims.getSubject();

        if (subject != null && !subject.isEmpty()) {
            SecurityContextHolder.getContext()
                    .setAuthentication(new UsernamePasswordAuthenticationToken(subject, null, authorityList));
            chain.doFilter(request, response);

        } else {
            SecurityContextHolder.getContext().setAuthentication(null);
            response.setStatus(401);

        }
    }
}
