package com.miaopin.modules.auth.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "miaopin.auth")
public class AuthProperties {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotBlank
    private String displayName = "个人管理员";

    @NotBlank
    private String rememberKey;

    @Min(3600)
    private int rememberSeconds = 604800;

    private boolean secureCookie;

    @Override
    public String toString() {
        return "AuthProperties{username='" + username + "', displayName='" + displayName
                + "', rememberSeconds=" + rememberSeconds
                + ", secureCookie=" + secureCookie + "}";
    }
}
