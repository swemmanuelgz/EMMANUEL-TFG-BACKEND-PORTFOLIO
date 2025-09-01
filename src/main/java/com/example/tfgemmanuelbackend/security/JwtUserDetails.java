package com.example.tfgemmanuelbackend.security;

import io.jsonwebtoken.Claims;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

@Data
@AllArgsConstructor
public class JwtUserDetails {
    private final String email;
    private final Claims claims;

    public Integer getId() {
        return Integer.valueOf(claims.get("id").toString());
    }
}
