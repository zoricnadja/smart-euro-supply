package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.company.CreateCompanyDTO;
import com.example.smarteurosupply.dto.company.CreatedCompanyDTO;
import com.example.smarteurosupply.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/companies")
public class CompanyController {
    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }


    @PostMapping
    public ResponseEntity<CreatedCompanyDTO> createCompany(@Valid @RequestPart("data")CreateCompanyDTO createCompanyDTO,
                                                           @RequestPart(value = "images", required = false) List<MultipartFile> images,
                                                           @RequestPart(value = "proof", required = false) List<MultipartFile> proof) throws IOException {
        CreatedCompanyDTO createdCompanyDTO = companyService.createCompany(createCompanyDTO, images, proof);
        return new ResponseEntity<>(createdCompanyDTO, HttpStatus.CREATED);
    }
}
