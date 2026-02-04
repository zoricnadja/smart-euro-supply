package com.example.smarteurosupply.init;

import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.UUID;

@Component
@AllArgsConstructor
public class SuperManagerInitializer implements CommandLineRunner {
    private final UserService userService;

    private final String managerEmail = "admin@admin.com";
    private final String managerUsername = "admin";

    @Override
    public void run(String... args) throws Exception {
        if (!userService.findAllSuperManagers().isEmpty()) {
            return;
        }

        String password = UUID.randomUUID().toString();

        User superManager = new User();
        superManager.setEmail(managerEmail);
        superManager.setUsername(managerUsername);
        superManager.setPassword(password);

        userService.createSuperManager(superManager);

        Path file = Path.of("supermanager‑credentials.txt");
        try (PrintWriter out = new PrintWriter(new FileWriter(file.toFile(), false))) {
            out.println(password);
        }

        System.out.println("Created Super Manager user and saved password to " + file.toAbsolutePath());
    }
}
