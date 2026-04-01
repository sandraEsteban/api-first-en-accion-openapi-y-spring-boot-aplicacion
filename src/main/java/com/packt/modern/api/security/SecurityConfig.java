package com.packt.modern.api.security;

import static com.packt.modern.api.security.Constants.API_URL_PREFIX;
import static com.packt.modern.api.security.Constants.AUTHORITY_PREFIX;
import static com.packt.modern.api.security.Constants.H2_URL_PREFIX;
import static com.packt.modern.api.security.Constants.PRODUCTS_URL;
import static com.packt.modern.api.security.Constants.REFRESH_URL;
import static com.packt.modern.api.security.Constants.ROLE_CLAIM;
import static com.packt.modern.api.security.Constants.SIGNUP_URL;
import static com.packt.modern.api.security.Constants.TOKEN_URL;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.packt.modern.api.entity.RoleEnum;
import com.packt.modern.api.security.UNUSED.ApiAccessDeniedHandler;
import com.packt.modern.api.security.UNUSED.ApiAuthenticationEntryPoint;
import com.packt.modern.api.security.UNUSED.FilterChainFailureHandler;
import java.io.IOException;
import java.io.InputStream;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * @author : github.com/sharmasourabh
 * @project : Chapter06 - Modern API Development with Spring and Spring Boot
 **/
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
@Getter
@Setter
public class SecurityConfig {

  private final Logger LOG = LoggerFactory.getLogger(getClass());
  private final UserDetailsService userService;
  private final PasswordEncoder bCryptPasswordEncoder;
  private final ApiAccessDeniedHandler accessDeniedHandler;
  private final ApiAuthenticationEntryPoint authenticationEntryPoint;
  private final FilterChainFailureHandler failureHandler;
  private final ObjectMapper mapper;

  @Value("${app.security.jwt.keystore-location}")
  private String keyStorePath;
  @Value("${app.security.jwt.keystore-password}")
  private String keyStorePassword;
  @Value("${app.security.jwt.key-alias}")
  private String keyAlias;
  @Value("${app.security.jwt.private-key-passphrase}")
  private String privateKeyPassphrase;

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf
            .ignoringRequestMatchers(new AntPathRequestMatcher(API_URL_PREFIX + "/**"))
            .ignoringRequestMatchers(new AntPathRequestMatcher(H2_URL_PREFIX + "/**"))
        )
        .headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin)) // for H2 Console
        .cors(Customizer.withDefaults())
        .httpBasic(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.POST, TOKEN_URL).permitAll()
            .requestMatchers(HttpMethod.DELETE, TOKEN_URL).permitAll()
            .requestMatchers(HttpMethod.POST, SIGNUP_URL).permitAll()
            .requestMatchers(HttpMethod.POST, REFRESH_URL).permitAll()
            .requestMatchers(HttpMethod.GET, PRODUCTS_URL).permitAll()
            .requestMatchers(new AntPathRequestMatcher(H2_URL_PREFIX + "/**")).permitAll()
            .requestMatchers(HttpMethod.POST, "/api/v1/addresses/**").hasAuthority(RoleEnum.Const.ADMIN)
            .requestMatchers(HttpMethod.DELETE, "/api/v1/addresses/**").hasAuthority(RoleEnum.Const.ADMIN)
            .anyRequest().authenticated()
        )
        .oauth2ResourceServer(oauth2ResourceServer -> oauth2ResourceServer.jwt(
            jwt -> jwt.jwtAuthenticationConverter(getJwtAuthenticationConverter())))
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

    return http.build();
  }

  private Converter<Jwt, AbstractAuthenticationToken> getJwtAuthenticationConverter() {
    JwtGrantedAuthoritiesConverter authorityConverter = new JwtGrantedAuthoritiesConverter();
    authorityConverter.setAuthorityPrefix(AUTHORITY_PREFIX);
    authorityConverter.setAuthoritiesClaimName(ROLE_CLAIM);
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(authorityConverter);
    return converter;
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("*"));
    configuration.setAllowedMethods(Arrays.asList("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH"));
    configuration.setAllowedHeaders(List.of("*"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  @Bean
  public KeyStore keyStore() {
    try {
      KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
      InputStream resourceAsStream = Thread.currentThread().getContextClassLoader()
          .getResourceAsStream(keyStorePath);
      if (resourceAsStream == null) {
        LOG.error("Keystore file not found: {}", keyStorePath);
        throw new IllegalArgumentException("Keystore file not found");
      }
      keyStore.load(resourceAsStream, keyStorePassword.toCharArray());
      return keyStore;
    } catch (IOException | CertificateException | NoSuchAlgorithmException | KeyStoreException e) {
      LOG.error("Unable to load keystore: {}", keyStorePath, e);
    }
    throw new IllegalArgumentException("Unable to load keystore");
  }

  @Bean
  public RSAPrivateKey jwtSigningKey(KeyStore keyStore) {
    try {
      Key key = keyStore.getKey(keyAlias, privateKeyPassphrase.toCharArray());
      if (key instanceof RSAPrivateKey) {
        return (RSAPrivateKey) key;
      }
    } catch (UnrecoverableKeyException | NoSuchAlgorithmException | KeyStoreException e) {
      LOG.error("Unable to load private key from keystore: {}", keyStorePath, e);
    }
    throw new IllegalArgumentException("Unable to load private key");
  }

  @Bean
  public RSAPublicKey jwtValidationKey(KeyStore keyStore) {
    try {
      Certificate certificate = keyStore.getCertificate(keyAlias);
      if (certificate == null) {
        throw new IllegalArgumentException("Certificate not found for alias: " + keyAlias);
      }
      PublicKey publicKey = certificate.getPublicKey();
      if (publicKey instanceof RSAPublicKey) {
        return (RSAPublicKey) publicKey;
      }
    } catch (KeyStoreException e) {
      LOG.error("Unable to load RSA public key from keystore: {}", keyStorePath, e);
    }
    throw new IllegalArgumentException("Unable to load RSA public key");
  }

  @Bean
  public JwtDecoder jwtDecoder(RSAPublicKey rsaPublicKey) {
    return NimbusJwtDecoder.withPublicKey(rsaPublicKey).build();
  }
}
