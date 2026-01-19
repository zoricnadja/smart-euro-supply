package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.user.LoginRequest;
import com.example.smarteurosupply.dto.user.RegisterRequest;
import com.example.smarteurosupply.dto.user.UserResponse;
import com.example.smarteurosupply.dto.user.UserTokenState;
import com.example.smarteurosupply.mapper.UserMapper;
import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.model.user.UserStatus;
import com.example.smarteurosupply.service.EmailService;
import com.example.smarteurosupply.service.UserService;
import com.example.smarteurosupply.util.TokenUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final TokenUtils tokenUtils;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final EmailService emailService;
    private final UserMapper userMapper;

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserTokenState> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = validateAndGetUser(authentication);
        String jwt = tokenUtils.generateToken(user);
        int expiresIn = tokenUtils.getExpiresIn();

        return ResponseEntity.ok(new UserTokenState(jwt, expiresIn));
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponse> register(
            @Valid @RequestPart("data") RegisterRequest request,
            @RequestPart("image") MultipartFile image,
            @RequestHeader(value = "X-Base-URL", defaultValue = "http://localhost:8080") String baseUrl) throws IOException {

        validateEmailNotExists(request.getEmail());
        validateUsernameNotExists(request.getUsername());

        User user = userService.registerUser(userMapper.toUser(request), image);
        sendActivationEmail(user, baseUrl);

        return new ResponseEntity<>(userMapper.toDto(user), HttpStatus.CREATED);
    }

    @GetMapping(value = "/activate/{token}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.TEXT_HTML_VALUE})
    public Object activateUser(@PathVariable String token) {
        try {
            User user = activateUserAccount(token);

            if (isHtmlRequest()) {
                return buildLoginRedirectResponse();
            }
            return ResponseEntity.ok(userMapper.toDto(user));

        } catch (ResponseStatusException e) {
            if (isHtmlRequest()) {
                return buildErrorHtmlResponse(e.getReason());
            }
            throw e;
        } catch (Exception e) {
            if (isHtmlRequest()) {
                return buildErrorHtmlResponse("Unable to activate account. Please try again later.");
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to activate account. Please try again later.");
        }
    }

    private @NonNull User validateAndGetUser(Authentication authentication) {
        User user = (User) authentication.getPrincipal();

        if (user.isDeleted()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User account has been deleted.");
        }
        if (user.isInactive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Your account is not activated. Please activate it using the link sent to your email.");
        }
        if (user.isSuspended()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Your account is suspended. You can no longer log in with this account.");
        }

        return user;
    }

    private void validateEmailNotExists(String email) {
        Optional<User> existingUser = userService.findByEmail(email);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            String message = user.isInactive()
                    ? "Account already exists and must be activated"
                    : "Email already exists";
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }

    private void validateUsernameNotExists(@NotBlank(message = "Username is required") String username) {
        Optional<User> existingUser = userService.findByUsername(username);
        if (existingUser.isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
    }

    private void sendActivationEmail(User user, String baseUrl) {
        try {
            emailService.sendActivationEmail(user.getEmail(), user.getActivationToken(), baseUrl);
        } catch (Exception e) {
            log.error("Failed to send activation email to {}: {}", user.getEmail(), e.getMessage(), e);
            // TODO: Implement admin notification system
        }
    }

    private User activateUserAccount(String token) {
        User user = (User) userService.findByActivationToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid verification token"));

        user.setStatus(UserStatus.ACTIVE);
        user.setActivationToken(null);
        userService.update(user, null);

        return user;
    }

    private boolean isHtmlRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            String acceptHeader = request.getHeader("Accept");
            return acceptHeader != null && acceptHeader.contains(MediaType.TEXT_HTML_VALUE);
        }
        return false;
    }

    private ResponseEntity<Void> buildLoginRedirectResponse() {
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .location(URI.create("http://localhost:4200/login"))
                .build();
    }

    private ResponseEntity<String> buildErrorHtmlResponse(String message) {
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(HtmlTemplates.ACTIVATION_PAGE.formatted("Activation Error", "Activation Error", message));
    }

    private static class HtmlTemplates {
        static final String ACTIVATION_PAGE = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                  <title>%s</title>
                  <style>
                    :root {
                      --primary-bg: #2c3e50;
                      --text: #222;
                      --surface: #ffffff;
                      --border: rgba(0, 0, 0, 0.08);
                      --shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
                      --radius: 10px;
                      --page-bg: #f4f4f4;
                    }
                    * { box-sizing: border-box; }
                    html, body { height: 100%%; }
                    body {
                      margin: 0;
                      font-family: system-ui, -apple-system, Segoe UI, Roboto, Helvetica, Arial, sans-serif;
                      background: var(--page-bg);
                      color: var(--text);
                      line-height: 1.5;
                      -webkit-font-smoothing: antialiased;
                    }
                    .activation-page {
                      min-height: 100vh;
                      display: grid;
                      place-items: start center;
                      padding: 120px 20px 40px;
                    }
                    .activation-card {
                      background: var(--surface);
                      border-radius: var(--radius);
                      box-shadow: var(--shadow);
                      border: 1px solid var(--border);
                      max-width: 680px;
                      width: 100%%;
                      padding: 28px 24px;
                      text-align: center;
                    }
                    .activation-header {
                      padding-bottom: 12px;
                      margin-bottom: 16px;
                      border-bottom: 1px solid var(--border);
                    }
                    .activation-header h2 {
                      margin: 0;
                      font-size: 1.6rem;
                      color: var(--primary-bg);
                      letter-spacing: 0.3px;
                    }
                    .activation-message {
                      max-width: 60ch;
                      margin: 0 auto;
                      font-size: 1.05rem;
                      color: var(--text);
                    }
                  </style>
                </head>
                <body>
                  <main class="activation-page" role="main">
                    <section class="activation-card" aria-labelledby="activation-title">
                      <div class="activation-header">
                        <h2 id="activation-title">%s</h2>
                      </div>
                      <p class="activation-message">%s</p>
                    </section>
                  </main>
                </body>
                </html>
                """;
    }
}