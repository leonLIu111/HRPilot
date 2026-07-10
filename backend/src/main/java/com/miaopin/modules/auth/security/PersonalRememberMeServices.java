package com.miaopin.modules.auth.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;

public final class PersonalRememberMeServices extends TokenBasedRememberMeServices {

    public static final String COOKIE_NAME = "miaopin-remember";

    private final boolean secureCookie;

    public PersonalRememberMeServices(String key,
                                      UserDetailsService userDetailsService,
                                      int validitySeconds,
                                      boolean secureCookie) {
        super(key, userDetailsService, RememberMeTokenAlgorithm.SHA256);
        this.secureCookie = secureCookie;
        setMatchingAlgorithm(RememberMeTokenAlgorithm.SHA256);
        setCookieName(COOKIE_NAME);
        setTokenValiditySeconds(validitySeconds);
    }

    public void remember(HttpServletRequest request,
                         HttpServletResponse response,
                         Authentication authentication) {
        onLoginSuccess(request, response, authentication);
    }

    @Override
    protected void setCookie(String[] tokens,
                             int maxAge,
                             HttpServletRequest request,
                             HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(getCookieName(), encodeCookie(tokens))
                .maxAge(maxAge)
                .path("/")
                .secure(secureCookie || request.isSecure())
                .httpOnly(true)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
