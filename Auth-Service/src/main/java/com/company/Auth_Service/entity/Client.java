package com.company.Auth_Service.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "oauth2_registered_client")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client {

    @Id
    @Column(length = 100) // varchar(100)
    private String id;

    private String clientId;
    private Instant clientIdIssuedAt;
    private String clientSecret;
    private Instant clientSecretExpiresAt;
    private String clientName;

    @Column(length = 1000)
    @Convert(converter = AuthMethodConverter.class)
    private Set<ClientAuthenticationMethod> clientAuthenticationMethods;

    @Column(length = 1000)
    @Convert(converter = GrantTypeConverter.class)
    private Set<AuthorizationGrantType> authorizationGrantTypes;

    @Column(length = 1000)
    @Convert(converter = StringListConverter.class)
    private Set<String> redirectUris;

    @Column(length = 1000)
    @Convert(converter = StringListConverter.class)
    private Set<String> postLogoutRedirectUris;

    @Column(length = 1000)
    @Convert(converter = StringListConverter.class)
    private Set<String> scopes;

    private boolean requireAuthorizationConsent;

    private long accessTokenTimeToLiveSeconds;
    private long refreshTokenTimeToLiveSeconds;


    @Converter
    public static class StringListConverter implements AttributeConverter<Set<String>, String> {
        @Override
        public String convertToDatabaseColumn(Set<String> list) {
            if (list == null || list.isEmpty()) {
                return null;
            }
            return String.join(",", list);
        }

        @Override
        public Set<String> convertToEntityAttribute(String dbData) {
            if (!StringUtils.hasText(dbData)) {
                return Set.of();
            }
            return StringUtils.commaDelimitedListToSet(dbData);
        }
    }

    /** Set<AuthorizationGrantType> -> String */
    @Converter
    public static class GrantTypeConverter implements AttributeConverter<Set<AuthorizationGrantType>, String> {
        @Override
        public String convertToDatabaseColumn(Set<AuthorizationGrantType> grantTypes) {
            if (grantTypes == null || grantTypes.isEmpty()) {
                return null;
            }
            return grantTypes.stream()
                    .map(AuthorizationGrantType::getValue)
                    .collect(Collectors.joining(","));
        }

        @Override
        public Set<AuthorizationGrantType> convertToEntityAttribute(String dbData) {
            if (!StringUtils.hasText(dbData)) {
                return Set.of();
            }
            return Arrays.stream(dbData.split(","))
                    .map(AuthorizationGrantType::new)
                    .collect(Collectors.toSet());
        }
    }

    /** Set<ClientAuthenticationMethod> -> String */
    @Converter
    public static class AuthMethodConverter implements AttributeConverter<Set<ClientAuthenticationMethod>, String> {
        @Override
        public String convertToDatabaseColumn(Set<ClientAuthenticationMethod> authMethods) {
            if (authMethods == null || authMethods.isEmpty()) {
                return null;
            }
            return authMethods.stream()
                    .map(ClientAuthenticationMethod::getValue)
                    .collect(Collectors.joining(","));
        }

        @Override
        public Set<ClientAuthenticationMethod> convertToEntityAttribute(String dbData) {
            if (!StringUtils.hasText(dbData)) {
                return Set.of();
            }
            return Arrays.stream(dbData.split(","))
                    .map(ClientAuthenticationMethod::new)
                    .collect(Collectors.toSet());
        }
    }
}