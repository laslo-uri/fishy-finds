package com.fishyfinds.isa.config;

import org.springframework.util.AntPathMatcher;
import org.springframework.web.util.UrlPathHelper;


import com.fishyfinds.isa.security.TokenUtils;
import com.fishyfinds.isa.security.auth.RestAuthenticationEntryPoint;
import com.fishyfinds.isa.security.auth.TokenAuthenticationFilter;
import com.fishyfinds.isa.service.users.CustomUserDetailsService;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Autowired
    private CustomUserDetailsService jwtUserDetailsService;

    @Autowired
    private RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Autowired
    private TokenUtils tokenUtils;

    // Replaces WebSecurityConfigurerAdapter.authenticationManagerBean() + configureGlobal(...)
    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(jwtUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }

    // Ant-style matchers keep the Spring Boot 2 path semantics (e.g. "/**/*.css").
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(restAuthenticationEntryPoint))
                .authorizeHttpRequests(auth -> auth
                        // Spring Boot 2 only checked the original request, not forwards/error dispatches
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        // Public auth / registration
                        .requestMatchers(antMatcher(HttpMethod.POST, "/api/signIn")).permitAll()
                        .requestMatchers(antMatcher(HttpMethod.POST, "/api/registerUser")).permitAll()
                        .requestMatchers(antMatcher("/api/verifyCustomerAccount")).permitAll()
                        .requestMatchers(antMatcher("/h2-console/**")).permitAll()
                        // Public catalog / browse APIs (guests)
                        .requestMatchers(antMatcher(HttpMethod.GET, "/api/search")).permitAll()
                        .requestMatchers(antMatcher(HttpMethod.GET, "/api/allBoats")).permitAll()
                        .requestMatchers(antMatcher(HttpMethod.GET, "/api/allBungalows")).permitAll()
                        .requestMatchers(antMatcher(HttpMethod.GET, "/api/allCourses")).permitAll()
                        .requestMatchers(antMatcher(HttpMethod.GET, "/api/getTermsByOfferId/**")).permitAll()
                        .requestMatchers(antMatcher(HttpMethod.GET, "/api/allAcceptedFeedbacksForOffer")).permitAll()
                        .requestMatchers(antMatcher(HttpMethod.POST, "/api/allAcceptedFeedbacksForOffer")).permitAll()
                        .requestMatchers(antMatcher(HttpMethod.GET, "/api/getActionsForOffer")).permitAll()
                        // Everything else under /api needs JWT
                        .requestMatchers(antMatcher("/api/**")).authenticated()
                        // Vue history-mode pages + static assets (any GET outside /api)
                        .requestMatchers(antMatcher(HttpMethod.GET, "/**")).permitAll()
                        .anyRequest().authenticated())
                .cors(Customizer.withDefaults())
                .addFilterBefore(new TokenAuthenticationFilter(tokenUtils, jwtUserDetailsService), BasicAuthenticationFilter.class)
                .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        // Skip security filter for static assets (performance); SPA HTML routes use permitAll above
        return web -> web.ignoring()
                .requestMatchers(antMatcher(HttpMethod.POST, "/api/signIn"))
                .requestMatchers(antMatchers(HttpMethod.GET,
                        "/webjars/**", "/*.html", "/favicon.ico", "/**/*.html",
                        "/**/*.css", "/**/*.js", "/images/**", "/**/*.ttf", "/*.css", "/upload/**",
                        "/components/**", "/bootstrap/**", "/openLayers-v6.14.1/**", "/js/**",
                        "/theme.css", "/index.css", "/profile.css", "/dropdown.css",
                        "/radio-toolbar.css", "/flat-table.css"));
    }

    private static RequestMatcher[] antMatchers(HttpMethod method, String... patterns) {
        RequestMatcher[] matchers =
                new RequestMatcher[patterns.length];
        for (int i = 0; i < patterns.length; i++) {
            matchers[i] = antMatcher(method, patterns[i]);
        }
        return matchers;
    }

    // Spring Security 7 removed AntPathRequestMatcher; these keep the same Ant-style matching.
    private static final AntPathMatcher ANT_PATHS = new AntPathMatcher();
    private static final UrlPathHelper URL_PATHS = new UrlPathHelper();

    private static RequestMatcher antMatcher(String pattern) {
        return antMatcher(null, pattern);
    }

    private static RequestMatcher antMatcher(HttpMethod method, String pattern) {
        return request -> (method == null || method.name().equals(request.getMethod()))
                && ANT_PATHS.match(pattern, URL_PATHS.getPathWithinApplication(request));
    }
}
