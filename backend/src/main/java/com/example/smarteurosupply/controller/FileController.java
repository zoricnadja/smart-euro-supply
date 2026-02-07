package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.service.CompanyService;
import com.example.smarteurosupply.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

import com.example.smarteurosupply.repository.CompanyRepository;

import javax.naming.AuthenticationException;

@Slf4j
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final UserService userService;
    private final CompanyRepository companyRepository;
    private final CompanyService companyService;

    @GetMapping("/profiles/{username}")
    public void getProfileImage(
            @PathVariable String username,
            HttpServletResponse response) throws IOException {

        String filename = userService.getImageFilename(username);

        String internalPath = "/internal/files/profile_images/" + filename;
        response.setHeader("X-Accel-Redirect", internalPath);
        response.setHeader("Content-Type", getContentType(username));
        response.setHeader("Cache-Control", "public, max-age=86400");
    }

    @GetMapping("/warehouses/{warehouseId}/{filename}")
    public void getWarehouseImages(
            @PathVariable int warehouseId,
            @PathVariable String filename,
            HttpServletResponse response) {

        String internalPath = "/internal/files/warehouse_images/" + warehouseId + "/" + filename;
        response.setHeader("X-Accel-Redirect", internalPath);
        response.setHeader("Content-Type", getContentType(String.valueOf(warehouseId)));
        response.setHeader("Cache-Control", "public, max-age=86400");
    }

    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    @GetMapping("/vehicles/{vehicleId}/{filename}")
    public void getVehicleImages(
            @PathVariable int vehicleId,
            @PathVariable String filename,
            HttpServletResponse response) {

        String internalPath = "/internal/files/vehicle_images/" + vehicleId + "/" + filename;
        response.setHeader("X-Accel-Redirect", internalPath);
        response.setHeader("Content-Type", getContentType(filename));
        response.setHeader("Cache-Control", "public, max-age=86400");
    }


    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER', 'BUYER')")
    @GetMapping("/companies/{companyId}/{filename}")
    public void getCompanyImages(
            @PathVariable int companyId,
            @PathVariable String filename,
            HttpServletResponse response) throws AuthenticationException {

        companyService.authorizeCompany(companyId);

        String internalPath = "/internal/files/company_images/" + companyId + "/" + filename;
        response.setHeader("X-Accel-Redirect", internalPath);
        response.setHeader("Content-Type", getContentType(filename));
        response.setHeader("Cache-Control", "public, max-age=86400");
    }

    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER', 'BUYER')")
    @GetMapping("/companies/{companyId}/proofs/{filename}")
    public void getCompanyProofs(
            @PathVariable int companyId,
            @PathVariable String filename,
            HttpServletResponse response) throws AuthenticationException {
        companyService.authorizeCompany(companyId);

        String internalPath = "/internal/files/company_proof_documents/" + companyId + "/" + filename;
        response.setHeader("X-Accel-Redirect", internalPath);
        response.setHeader("Content-Type", getContentType(filename));
        response.setHeader("Cache-Control", "public, max-age=86400");
    }

    @GetMapping("/factories/{factoryId}/{filename}")
    public void getFactoryImages(
            @PathVariable int factoryId,
            @PathVariable String filename,
            HttpServletResponse response) {

        String internalPath = "/internal/files/factory_images/" + factoryId + "/" + filename;
        response.setHeader("X-Accel-Redirect", internalPath);
        response.setHeader("Content-Type", getContentType(filename));
        response.setHeader("Cache-Control", "public, max-age=86400");
    }

    @GetMapping("/products/{productId}/{filename}")
    public void getProductImage(
            @PathVariable long productId,
            @PathVariable String filename,
            HttpServletResponse response) {

        String internalPath = "/internal/files/product_images/" + productId + "/" + filename;
        response.setHeader("X-Accel-Redirect", internalPath);
        response.setHeader("Content-Type", getContentType(filename));
        response.setHeader("Cache-Control", "public, max-age=86400");
    }

    private String getContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            case "svg" -> "image/svg+xml";
            case "pdf" -> "application/pdf";
            case "doc" -> "application/msword";
            case "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls" -> "application/vnd.ms-excel";
            case "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            default -> "application/octet-stream";
        };
    }
}
