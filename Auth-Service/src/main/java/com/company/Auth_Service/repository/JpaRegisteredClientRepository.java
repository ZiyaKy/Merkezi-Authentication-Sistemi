package com.company.Auth_Service.repository;

import com.company.Auth_Service.entity.Client;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.util.Assert;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

@RequiredArgsConstructor
public class JpaRegisteredClientRepository implements RegisteredClientRepository {

    private static final Logger log = LoggerFactory.getLogger(JpaRegisteredClientRepository.class);
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;


    @Override
    public void save(RegisteredClient registeredClient) {
        Assert.notNull(registeredClient, "registeredClient cannot be null");
        log.info("Yeni OAuth2 client kaydediliyor/güncelleniyor: {}", registeredClient.getClientId());

        Client existingClient = clientRepository.findByClientId(registeredClient.getClientId()).orElse(null);
        Client client = toEntity(registeredClient, existingClient);


        if (registeredClient.getClientSecret() != null &&
                (existingClient == null || !passwordEncoder.matches(registeredClient.getClientSecret(), existingClient.getClientSecret())) ) {
            log.debug("Client secret hash'leniyor: {}", registeredClient.getClientId());
            client.setClientSecret(passwordEncoder.encode(registeredClient.getClientSecret()));
        } else if (existingClient != null) {

            client.setClientSecret(existingClient.getClientSecret());
        }


        try {
            clientRepository.save(client);
            log.info("OAuth2 client başarıyla kaydedildi/güncellendi: {}", client.getClientId());
        } catch (Exception e) {
            log.error("OAuth2 client kaydedilirken/güncellenirken HATA oluştu! ClientID: {}", client.getClientId(), e);

            throw new RuntimeException("Client kaydedilemedi: " + e.getMessage(), e);
        }
    }


    @Override
    public RegisteredClient findById(String id) {
        Assert.hasText(id, "id cannot be empty");
        log.debug("Veritabanından ID ile OAuth2 client aranıyor: {}", id);
        try {
            return this.clientRepository.findById(id).map(this::toRegisteredClient).orElse(null);
        } catch (Exception e) {
            log.error("ID ({}) ile client aranırken HATA oluştu!", id, e);
            return null;
        }
    }


    @Override
    public RegisteredClient findByClientId(String clientId) {
        Assert.hasText(clientId, "clientId cannot be empty");
        log.debug("Veritabanından Client ID ile OAuth2 client aranıyor: {}", clientId);
        try {
            return this.clientRepository.findByClientId(clientId).map(this::toRegisteredClient).orElse(null);
        } catch (Exception e) {
            log.error("ClientID ({}) ile client aranırken HATA oluştu!", clientId, e);
            return null;
        }
    }

    // --- Dönüşüm Metotları ---


    private RegisteredClient toRegisteredClient(Client client) {
        log.trace("Client entity'si RegisteredClient'a dönüştürülüyor: {}", client.getClientId());


        Consumer<Set<ClientAuthenticationMethod>> clientAuthenticationMethodsConsumer = authenticationMethods ->
                client.getClientAuthenticationMethods().forEach(authenticationMethods::add);
        Consumer<Set<AuthorizationGrantType>> authorizationGrantTypesConsumer = grantTypes ->
                client.getAuthorizationGrantTypes().forEach(grantTypes::add);

        RegisteredClient.Builder builder = RegisteredClient.withId(client.getId())
                .clientId(client.getClientId())
                .clientIdIssuedAt(client.getClientIdIssuedAt())
                .clientSecret(client.getClientSecret())
                .clientSecretExpiresAt(client.getClientSecretExpiresAt())
                .clientName(client.getClientName())
                .clientAuthenticationMethods(clientAuthenticationMethodsConsumer)
                .authorizationGrantTypes(authorizationGrantTypesConsumer)
                .redirectUris(uris -> uris.addAll(client.getRedirectUris()))
                .postLogoutRedirectUris(uris -> uris.addAll(client.getPostLogoutRedirectUris()))
                .scopes(scopes -> scopes.addAll(client.getScopes()));


        builder.clientSettings(ClientSettings.builder()
                        .requireAuthorizationConsent(client.isRequireAuthorizationConsent())

                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofSeconds(client.getAccessTokenTimeToLiveSeconds()))
                        .refreshTokenTimeToLive(Duration.ofSeconds(client.getRefreshTokenTimeToLiveSeconds()))

                        .build());

        return builder.build();
    }


    private Client toEntity(RegisteredClient registeredClient, Client existingEntity) {
        log.trace("RegisteredClient nesnesi Client entity'sine dönüştürülüyor: {}", registeredClient.getClientId());
        Client entity = (existingEntity != null) ? existingEntity : new Client();


        if (existingEntity == null) {
            entity.setId(registeredClient.getId() != null ? registeredClient.getId() : UUID.randomUUID().toString());
            entity.setClientIdIssuedAt(registeredClient.getClientIdIssuedAt() != null ? registeredClient.getClientIdIssuedAt() : Instant.now());
        }

        entity.setClientId(registeredClient.getClientId());

        entity.setClientSecret(registeredClient.getClientSecret());
        entity.setClientSecretExpiresAt(registeredClient.getClientSecretExpiresAt());
        entity.setClientName(registeredClient.getClientName());
        entity.setClientAuthenticationMethods(registeredClient.getClientAuthenticationMethods());
        entity.setAuthorizationGrantTypes(registeredClient.getAuthorizationGrantTypes());
        entity.setRedirectUris(registeredClient.getRedirectUris());
        entity.setPostLogoutRedirectUris(registeredClient.getPostLogoutRedirectUris());
        entity.setScopes(registeredClient.getScopes());


        ClientSettings clientSettings = registeredClient.getClientSettings();
        entity.setRequireAuthorizationConsent(clientSettings.isRequireAuthorizationConsent());

        TokenSettings tokenSettings = registeredClient.getTokenSettings();
        entity.setAccessTokenTimeToLiveSeconds(tokenSettings.getAccessTokenTimeToLive().getSeconds());
        entity.setRefreshTokenTimeToLiveSeconds(tokenSettings.getRefreshTokenTimeToLive().getSeconds());

        return entity;
    }
}
