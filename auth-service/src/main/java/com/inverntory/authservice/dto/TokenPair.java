package com.inverntory.authservice.dto;

public class TokenPair {
    private String accessToken;
    private String refreshToke;

    public TokenPair(String accessToken, String refreshToke) {
        this.accessToken = accessToken;
        this.refreshToke = refreshToke;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToke() {
        return refreshToke;
    }

    public void setRefreshToke(String refreshToke) {
        this.refreshToke = refreshToke;
    }
}
