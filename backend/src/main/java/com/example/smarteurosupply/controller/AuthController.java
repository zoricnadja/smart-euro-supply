package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.user.LoginRequest;
import com.example.smarteurosupply.dto.user.RegisterRequest;
import com.example.smarteurosupply.dto.user.UserResponse;
import com.example.smarteurosupply.dto.user.UserTokenState;
import com.example.smarteurosupply.mapper.UserMapper;
import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.model.user.UserRole;
import com.example.smarteurosupply.model.user.UserStatus;
import com.example.smarteurosupply.service.EmailService;
import com.example.smarteurosupply.service.UserService;
import com.example.smarteurosupply.util.TokenUtils;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.objenesis.instantiator.sun.MagicInstantiator;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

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

            //TODO edit
            if (isHtmlRequest()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.TEXT_HTML)
                        .body("""
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <title>Account Activation Success</title>
                        <style>
                            body { font-family: Arial, sans-serif; margin: 0; padding: 20px; text-align: center; }
                            .container { max-width: 600px; margin: 50px auto; }
                            .success { color: #28a745; padding: 20px; }
                            .button { display: inline-block; padding: 10px 20px; background-color: #007bff;\s
                                     color: white; text-decoration: none; border-radius: 5px; }
                        </style>
                    </head>
                    <body>
                        <div class="container">
                            <h1>Account Activation Successful</h1>
                            <p class="success">Your account has been successfully activated!</p>
                        </div>
                    </body>
                    </html>
                   \s""");
            }

            return ResponseEntity.ok(userMapper.toDto(user));

        } catch (ResponseStatusException e) {
            if (isHtmlRequest()) {
                String errorMessage = e.getReason();
                return ResponseEntity.ok()
                        .contentType(MediaType.TEXT_HTML)
                        .body("""
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <title>Account Activation Error</title>
                        <style>
                            body { font-family: Arial, sans-serif; margin: 0; padding: 20px; text-align: center; }
                            .container { max-width: 600px; margin: 50px auto; }
                            .error { color: #dc3545; padding: 20px; }
                            .button { display: inline-block; padding: 10px 20px; background-color: #6c757d;\s
                                     color: white; text-decoration: none; border-radius: 5px; margin: 10px; }
                        </style>
                    </head>
                    <body>
                        <div class="container">
                            <h1>Activation Error</h1>
                            <p class="error">%s</p>
                        </div>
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
                    <html>
                    <head>
                        <title>Account Activation Error</title>
                        <style>
                            body { font-family: Arial, sans-serif; margin: 0; padding: 20px; text-align: center; }
                            .container { max-width: 600px; margin: 50px auto; }
                            .error { color: #dc3545; padding: 20px; }
                            .button { display: inline-block; padding: 10px 20px; background-color: #6c757d;\s
                                     color: white; text-decoration: none; border-radius: 5px; margin: 10px; }
                        </style>
                    </head>
                    <body>
                        <div class="container">
                            <h1>Activation Error</h1>
                            <p class="error">Unable to activate account. Please try again later.</p>
                        </div>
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