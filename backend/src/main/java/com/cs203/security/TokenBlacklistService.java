package com.cs203.security;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

/**
 * Simple in-memory token blacklist service
 * In production, you'd want to use Redis or a database
 */
@Service
public class TokenBlacklistService {
    
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();
    
    public void blacklistToken(String token) {
        blacklistedTokens.add(token);
        System.out.println("Token blacklisted: " + token.substring(0, 20) + "...");
    }
    
    public boolean isTokenBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }
    
    public void clearBlacklist() {
        blacklistedTokens.clear();
    }
    
    public int getBlacklistSize() {
        return blacklistedTokens.size();
    }
}
