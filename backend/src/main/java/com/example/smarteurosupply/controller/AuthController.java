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
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final TokenUtils tokenUtils;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final EmailService emailService;
    private final UserMapper userMapper;

    @Autowired
    public AuthController(TokenUtils tokenUtils, AuthenticationManager authenticationManager, UserService userService, EmailService emailService, UserMapper userMapper) {
        this.tokenUtils = tokenUtils;
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.emailService = emailService;
        this.userMapper = userMapper;
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserTokenState> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.getUsername(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = getUser(authentication);

        String jwt = tokenUtils.generateToken(user);
        int expiresIn = tokenUtils.getExpiresIn();

        return ResponseEntity.ok(new UserTokenState(jwt, expiresIn));
    }

    private static @NonNull User getUser(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        if (user.isDeleted()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "User account has been deleted.");
        }
        if (user.isInactive())
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Your account is not activated. Please activate it using the link sent to your email.");

        if (user.isSuspended())
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Your account is suspended. You can no longer log in with this account.");
        return user;
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponse> register(@Valid @RequestPart("data") RegisterRequest request,
                                                 @RequestPart("image") MultipartFile image,
                                                 @RequestHeader(value = "X-Base-URL", defaultValue = "http://localhost:8080") String baseUrl) throws IOException {
        Optional<User> existUser = this.userService.findByEmail(request.getEmail());
        if (existUser.isPresent()) {
            User user = existUser.get();
            if(user.isInactive())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists and must be activated");
            else
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        User user = this.userService.registerUser(userMapper.toUser(request), image);
        try{
            emailService.sendActivationEmail(user.getEmail(), user.getActivationToken(), baseUrl);
        } catch (Exception e) {
            logger.error("Something went wrong while trying to send activation email.");
            logger.error(e.getMessage());
            //todo notify admin?
        }
        return new ResponseEntity<>(userMapper.toDto(user), HttpStatus.CREATED);
    }

    @GetMapping(value = "/activate/{token}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.TEXT_HTML_VALUE})
    public Object activateUser(@PathVariable String token) {
        try {
            User user = (User) userService.findByActivationToken(token).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid verification token"));

            user.setStatus(UserStatus.ACTIVE);
            user.setActivationToken(null);
            userService.update(user, null);

            if (isHtmlRequest()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.TEXT_HTML)
                        .body("""
                             <!DOCTYPE html>
                             <html lang="en">
                             <head>
                               <meta charset="UTF-8" />
                               <meta
                                 name="viewport"
                                 content="width=device-width, initial-scale=1.0"
                               />
                               <title>Account Activation Successful</title>
                               <style>
                                 :root{
                                   --primary-bg:#2c3e50;
                                   --primary:#4894c7;
                                   --primary-hover:#2980b9;
                                   --text:#222;
                                   --text-muted:#555;
                                   --surface:#fff;
                                   --border:rgba(0,0,0,0.08);
                                   --shadow:0 2px 8px rgba(0,0,0,0.1);
                                   --radius:10px;
                                   --page-bg:#f4f4f4;
                                 }
                                 * { box-sizing: border-box; }
                                 html, body { height: 100%; }
                                 body {
                                   margin: 0;
                                   font-family: system-ui, -apple-system, Segoe UI, Roboto, Helvetica, Arial, sans-serif;
                                   color: var(--text);
                                   background: var(--page-bg);
                                   line-height: 1.5;
                                   -webkit-font-smoothing: antialiased;
                                   -moz-osx-font-smoothing: grayscale;
                                 }
                                 /* Optional: header parity with homepage, include if you render a header here
                                 .header {
                                   background: var(--primary-bg);
                                   color: #fff;
                                   padding: 20px;
                                   text-align: center;
                                 } */
                                 /* Page wrapper mirrors auth layout spacing */
                                 .activation-page {
                                   min-height: 100vh;
                                   display: grid;
                                   place-items: start center;
                                   padding: 120px 20px 40px; /* leaves room for fixed header if you add one */
                                   background: var(--page-bg);
                                 }
                                 .activation-card {
                                   background: var(--surface);
                                   border-radius: var(--radius);
                                   box-shadow: var(--shadow);
                                   border: 1px solid var(--border);
                                   width: min(680px, 92vw);
                                   padding: 28px 24px;
                                 }
                                 .activation-header {
                                   padding-bottom: 12px;
                                   border-bottom: 1px solid var(--border);
                                   margin-bottom: 16px;
                                   text-align: center;
                                 }
                                 .activation-header h2 {
                                   margin: 0;
                                   font-size: 1.6rem;
                                   color: var(--primary-bg);
                                   letter-spacing: 0.3px;
                                 }
                                 .activation-content {
                                   text-align: center;
                                 }
                                 .success-icon {
                                   display: inline-flex;
                                   align-items: center;
                                   justify-content: center;
                                   width: 72px;
                                   height: 72px;
                                   margin: 10px auto 12px;
                                   border-radius: 50%;
                                   background: #eaf7ef;
                                   color: #28a745;
                                 }
                                 /* Inline SVG inherits the color above */
                                 .success-icon svg {
                                   width: 40px;
                                   height: 40px;
                                   display: block;
                                 }
                                 .success-message {
                                   margin: 0 auto 18px;
                                   max-width: 60ch;
                                   color: var(--text);
                                   font-size: 1.05rem;
                                 }
                               </style>
                             </head>
                             <body>
                               <!-- Optional global header if needed
                               <header class="header">
                                 <h1>Laptop Webshop</h1>
                               </header>
                               <main class="activation-page" role="main">
                                 <section class="activation-card" aria-labelledby="activation-title">
                                   <div class="activation-header">
                                     <h2 id="activation-title">Account Activation Successful</h2>
                                   </div>
                                   <div class="activation-content">
                                     <div class="success-icon" aria-hidden="true">
                                       <svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true" focusable="false">
                                         <path d="M12 2a10 10 0 1 0 10 10A10.011 10.011 0 0 0 12 2Zm-1 15-5-5 1.414-1.414L11 14.172l6.586-6.586L19 9l-8 8Z"/>
                                       </svg>
                                     </div>
                                     <p class="success-message">
                                       Your account has been successfully activated.
                                     </p>
                                   </div>
                                 </section>
                               </main>
                             </body>
                             </html>
                   """);
            }

            return ResponseEntity.ok(userMapper.toDto(user));

        } catch (ResponseStatusException e) {
            if (isHtmlRequest()) {
                String errorMessage = e.getReason();
                return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .body("""
                    <!DOCTYPE html>
                    <html lang="en">
                    <head>
                      <meta charset="UTF-8" />
                      <title>Account Activation Error</title>
                      <style>
                        :root {
                          --primary-bg: #2c3e50;
                          --text: #222;
                          --surface: #ffffff;
                          --border: rgba(0, 0, 0, 0.08);
                          --shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
                          --radius: 10px;
                          --page-bg: #f4f4f4;
                          --error: #dc3545;
                          --error-soft: #fde8ea;
                        }
                        * { box-sizing: border-box; }
                        html, body { height: 100%%; }
                        body {
                          margin: 0;
                          font-family: system-ui, -apple-system, Segoe UI, Roboto, Helvetica, Arial, sans-serif;
                          background: var(--page-bg);
                          color: var(--text);
                          line-height: 1.5;
                          text-align: center;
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
                          max-width: 600px;
                          width: 100%%;
                          padding: 28px 24px;
                        }
                        .activation-header {
                          padding-bottom: 12px;
                          margin-bottom: 16px;
                          border-bottom: 1px solid var(--border);
                        }
                        .activation-header h1 {
                          margin: 0;
                          font-size: 1.6rem;
                          color: var(--primary-bg);
                          letter-spacing: 0.3px;
                        }
                        .error-message {
                          max-width: 60ch;
                          margin: 0 auto;
                          font-size: 1.05rem;
                          color: var(--text);
                        }
                      </style>
                    </head>
                    <body>
                      <main class="activation-page">
                        <section class="activation-card">
                          <div class="activation-header">
                            <h1>Activation Error</h1>
                          </div>
                          <p class="error-message">%s</p>
                        </section>
                      </main>
                    </body>
                    </html>
                   \s""".formatted(errorMessage));
            }
            throw e;
        } catch (Exception e) {
            if (isHtmlRequest()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.TEXT_HTML)
                        .body("""
                    <!DOCTYPE html>
                    <html lang="en">
                    <head>
                      <meta charset="UTF-8" />
                      <title>Account Activation Error</title>
                      <style>
                        :root {
                          --primary-bg: #2c3e50;
                          --text: #222;
                          --surface: #ffffff;
                          --border: rgba(0, 0, 0, 0.08);
                          --shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
                          --radius: 10px;
                          --page-bg: #f4f4f4;
                          --error: #dc3545;
                          --error-soft: #fde8ea;
                        }
                        * { box-sizing: border-box; }
                        html, body { height: 100%%; }
                        body {
                          margin: 0;
                          font-family: system-ui, -apple-system, Segoe UI, Roboto, Helvetica, Arial, sans-serif;
                          background: var(--page-bg);
                          color: var(--text);
                          line-height: 1.5;
                          text-align: center;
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
                          max-width: 600px;
                          width: 100%%;
                          padding: 28px 24px;
                        }
                        .activation-header {
                          padding-bottom: 12px;
                          margin-bottom: 16px;
                          border-bottom: 1px solid var(--border);
                        }
                        .activation-header h1 {
                          margin: 0;
                          font-size: 1.6rem;
                          color: var(--primary-bg);
                          letter-spacing: 0.3px;
                        }
                        .error-message {
                          max-width: 60ch;
                          margin: 0 auto;
                          font-size: 1.05rem;
                          color: var(--text);
                        }
                      </style>
                    </head>
                    <body>
                      <main class="activation-page">
                        <section class="activation-card">
                          <div class="activation-header">
                            <h1>Activation Error</h1>
                          </div>
                          <p class="error">Unable to activate account. Please try again later.</p>
                        </section>
                      </main>
                    </body>
                    </html>
                   \s""");
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to activate account. Please try again later.");
        }
    }

    private boolean isHtmlRequest() {
        if (RequestContextHolder.getRequestAttributes() != null) {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String acceptHeader = request.getHeader("Accept");
            return acceptHeader != null && acceptHeader.contains(MediaType.TEXT_HTML_VALUE);
        }
        return false;
    }
}