package com.packt.modern.api.security;

import static com.packt.modern.api.security.Constants.API_URL_PREFIX;
import static com.packt.modern.api.security.Constants.API_V_1_ADDRESSES;
import static com.packt.modern.api.security.Constants.H2_URL_PREFIX;
import static com.packt.modern.api.security.Constants.PRODUCTS_URL;
import static com.packt.modern.api.security.Constants.TOKEN_URL;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.packt.modern.api.entity.RoleEnum;
import com.packt.modern.api.security.UNUSED.ApiAccessDeniedHandler; // Removed UNUSED
import com.packt.modern.api.security.UNUSED.ApiAuthenticationEntryPoint; // Removed UNUSED
import com.packt.modern.api.security.UNUSED.FilterChainFailureHandler; // Removed UNUSED
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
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
@Slf4j
public class SecurityConfig {

  private final UserDetailsService userService;
  private final PasswordEncoder bCryptPasswordEncoder;
  private final ApiAccessDeniedHandler accessDeniedHandler;
  private final ApiAuthenticationEntryPoint authenticationEntryPoint;
  private final FilterChainFailureHandler failureHandler;
  private final ObjectMapper mapper;

  // Removed @Value annotations for JWT keystore properties

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf
            .ignoringRequestMatchers(new AntPathRequestMatcher(API_URL_PREFIX))
            .ignoringRequestMatchers(new AntPathRequestMatcher(H2_URL_PREFIX))
        )
        .headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin)) // for H2 Console
        .cors(Customizer.withDefaults())
        .httpBasic(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(
                "/v3/api-docs/**",
                "/swagger-ui/**",
                "/swagger-ui.html"
            ).permitAll()
            .requestMatchers(HttpMethod.GET, PRODUCTS_URL).permitAll()
            .requestMatchers(new AntPathRequestMatcher(H2_URL_PREFIX)).permitAll()
            .requestMatchers(HttpMethod.POST, API_V_1_ADDRESSES).hasAuthority(RoleEnum.Const.ADMIN)
            .requestMatchers(HttpMethod.DELETE, API_V_1_ADDRESSES).hasAuthority(RoleEnum.Const.ADMIN)
            .anyRequest().authenticated()
        )
        .oauth2ResourceServer(oauth2ResourceServer -> oauth2ResourceServer.jwt(
            jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

    return http.build();
  }

  @Bean
  public JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(jwt -> {

      Map<String, Object> realmAccess = jwt.getClaim("realm_access");
      if (realmAccess == null) return List.of();

      @SuppressWarnings("unchecked")
      List<String> roles = (List<String>) realmAccess.get("roles");

      if (roles == null) return List.of();

      return roles.stream()
          .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
          .collect(Collectors.toList());
    });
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

  // Removed KeyStore related beans: keyStore(), jwtSigningKey(), jwtValidationKey(), jwtDecoder(RSAPublicKey rsaPublicKey)
}
