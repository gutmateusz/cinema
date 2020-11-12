package pl.gut.mateusz.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.impl.DefaultClaims;

import java.util.Date;

public class TestUtils {
    public static final String JWT_ADMIN = "Bearer " + getJwt("admin", "ROLE_ADMIN");
    public static final String JWT_CUSTOMER = "Bearer " + getJwt("test@gmail.com", "ROLE_CUSTOMER");
    public static final String JWT_SELLER = "Bearer " + getJwt("seller@gmail.com", "ROLE_SELLER");
    public static final String JWT_EMPLOYEE = "Bearer " + getJwt("employee@gmail.com", "ROLE_SELLER");
    public static String getJwt(String username, String roles) {
        final String secretKey = "root";

        Claims claims = new DefaultClaims();
        claims.setSubject(username);
        claims.setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24));
        claims.put("authorities", roles);

        return Jwts
                .builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secretKey)
                .compact();
    }
}
