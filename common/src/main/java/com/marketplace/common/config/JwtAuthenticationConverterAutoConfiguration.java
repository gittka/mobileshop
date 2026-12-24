package com.marketplace.common.config;

import com.marketplace.common.security.JwtAuthenticationConverter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Import;

/**
 * Registers {@link JwtAuthenticationConverter} for services that run the OAuth2
 * resource-server flow (i.e. have {@code spring-security-oauth2-resource-server}
 * on their classpath). Kept separate from {@link MarketplaceCommonAutoConfiguration}
 * so services without that dependency — which make up the majority — do not fail
 * classloading the converter's {@code JwtAuthenticationToken} reference.
 */
@AutoConfiguration
@ConditionalOnClass(org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken.class)
@Import(JwtAuthenticationConverter.class)
public class JwtAuthenticationConverterAutoConfiguration {
}
