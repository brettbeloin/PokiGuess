package edu.neumont.pro150.pokemon.pokiguess.config;

import edu.neumont.pro150.pokemon.pokiguess.data.UserRepo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Who may do what. Uses Spring's built-in form login: the sign-in form POSTs to /account/signin,
 * Spring checks the password, and remembers the user with a session cookie. No JavaScript, no JWT.
 *
 *   /, /leaderboard, /account, /account/signup, css, images    anyone
 *   everything else (e.g. /game)                                must be signed in
 */
@Configuration
public class SecurityConfig {

   @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/game/**", "/leaderboard", "/account/signup",
                                 "/css/**", "/images/**", "/error").permitAll()
                .anyRequest().authenticated())              // everything else (e.g. /game) needs a login
            .formLogin(form -> form
                .loginPage("/")                      // GET shows your signin.html
                .loginProcessingUrl("/account/signin")      // the form POSTs here; Spring checks the password
                .defaultSuccessUrl("/game/select", true)               // success → back to index
                .failureUrl("/?error")               // wrong password → sign-in page with ?error
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/account/logout")
                .logoutSuccessUrl("/?logout"));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** How Spring finds a user when someone signs in. */
    @Bean
    public UserDetailsService users(UserRepo repo) {
        return username -> repo.findByUsername(username)
                .map(u -> org.springframework.security.core.userdetails.User
                        .withUsername(u.getUsername())
                        .password(u.getPasswordHash())
                        .roles(u.getRole())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("No user " + username));
    }}
