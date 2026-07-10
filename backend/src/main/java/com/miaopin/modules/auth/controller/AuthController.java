package com.miaopin.modules.auth.controller;

import com.miaopin.common.api.R;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.auth.config.AuthProperties;
import com.miaopin.modules.auth.dto.AuthUserResponse;
import com.miaopin.modules.auth.dto.LoginRequest;
import com.miaopin.modules.auth.security.PersonalRememberMeServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = "个人版登录")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String PERSONAL_ADMIN_ID = "personal-admin";
    private static final String ADMIN_ROLE = "ADMIN";

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final PersonalRememberMeServices rememberMeServices;
    private final CsrfTokenRepository csrfTokenRepository;
    private final AuthProperties authProperties;

    @Operation(summary = "账号密码登录")
    @PostMapping("/login")
    public R<AuthUserResponse> login(@Valid @RequestBody LoginRequest loginRequest,
                                     HttpServletRequest request,
                                     HttpServletResponse response) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            loginRequest.username().trim(),
                            loginRequest.password()
                    )
            );
        } catch (AuthenticationException exception) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "账号或密码不正确");
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        if (loginRequest.rememberMe()) {
            rememberMeServices.remember(request, response, authentication);
        } else {
            rememberMeServices.logout(request, response, authentication);
        }

        return R.ok(toResponse(authentication));
    }

    @Operation(summary = "获取当前登录用户")
    @GetMapping("/me")
    public R<AuthUserResponse> me(Authentication authentication,
                                  CsrfToken csrfToken,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        csrfToken.getToken();
        csrfTokenRepository.saveToken(csrfToken, request, response);
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken
                || !authentication.isAuthenticated()) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return R.ok(toResponse(authentication));
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public R<Void> logout(Authentication authentication,
                          HttpServletRequest request,
                          HttpServletResponse response) {
        rememberMeServices.logout(request, response, authentication);
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        csrfTokenRepository.saveToken(null, request, response);
        return R.ok("已退出登录", null);
    }

    private AuthUserResponse toResponse(Authentication authentication) {
        return new AuthUserResponse(
                PERSONAL_ADMIN_ID,
                authentication.getName(),
                authProperties.getDisplayName(),
                ADMIN_ROLE
        );
    }
}
