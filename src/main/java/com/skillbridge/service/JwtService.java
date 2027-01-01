package com.skillbridge.service;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService
{

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private SecretKey getSigningKey()
    {
     byte[] key = Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(key);
    }

    public String generateToken(String email)
    {
       long  expiration=System.currentTimeMillis()+jwtExpiration;

       return Jwts.builder()
               .subject(email)
               .issuedAt(new Date())
               .expiration(new Date(expiration))
               .signWith(getSigningKey())
                .compact();
    }



    public boolean isTokenValid(String token, UserDetails userDetails)
    {


        Claims claims=extractAllClaims(token);
        String email=claims.getSubject();
        return  (email.equals(userDetails.getUsername()) && userDetails.isEnabled());

    }

    public String extractEmail(String token)
    {
        return extractAllClaims(token).getSubject();
    }


    private Claims extractAllClaims(String token)
    {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                        .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
