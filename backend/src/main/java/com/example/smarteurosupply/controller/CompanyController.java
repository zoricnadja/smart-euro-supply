package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.company.*;
import com.example.smarteurosupply.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;

import javax.naming.AuthenticationException;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/companies")
public class CompanyController {
    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }


    @PreAuthorize("hasAnyAuthority('BUYER')")
    @PostMapping
    public ResponseEntity<CreatedCompanyDTO> createCompany(@Valid @RequestPart("data")CreateCompanyDTO createCompanyDTO,
                                                           @RequestPart(value = "images", required = false) List<MultipartFile> images,
                                                           @RequestPart(value = "proof", required = false) List<MultipartFile> proof) throws IOException {
        CreatedCompanyDTO createdCompanyDTO = companyService.createCompany(createCompanyDTO, images, proof);
        return new ResponseEntity<>(createdCompanyDTO, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyAuthority('BUYER','SUPER_MANAGER', 'MANAGER')")
    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponse> getCompanyById(@PathVariable Integer id, HttpServletRequest request) throws IOException, AuthenticationException {
        String imagesUrl = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/companies/" + id + "/";
        String proofUrl = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/companies/" + id + "/proofs/";
        companyService.authorizeCompany(id);
        CompanyResponse response = companyService.getCompanyDto(id, imagesUrl, proofUrl);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyAuthority('BUYER','SUPER_MANAGER', 'MANAGER')")
    @GetMapping
    public Page<CompanyResponse> getCompanies(@RequestParam(required = false) Boolean pending,
                                              Pageable pageable,
                                              HttpServletRequest request) throws IOException {
        String baseUrl = request.getScheme() + "://" + request.getServerName();
        return companyService.getPagedCompanies(pending, pageable, baseUrl);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    @PostMapping("/reviews")
    public ResponseEntity<Void> submitReview(@RequestBody CompanyReviewRequest companyReviewRequest, HttpServletRequest request) throws IOException {
        String baseUrl = request.getScheme() + "://" + request.getServerName();
        companyService.submitCompanyReview(companyReviewRequest, baseUrl);
        return ResponseEntity.ok().build();
    }


}
