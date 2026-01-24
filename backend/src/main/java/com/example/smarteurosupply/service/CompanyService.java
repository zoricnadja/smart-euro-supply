package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.company.CreateCompanyDTO;
import com.example.smarteurosupply.dto.company.CreatedCompanyDTO;
import com.example.smarteurosupply.model.City;
import com.example.smarteurosupply.model.Company;
import com.example.smarteurosupply.model.CompanyStatus;
import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.repository.CityRepository;
import com.example.smarteurosupply.repository.CompanyRepository;
import com.example.smarteurosupply.util.DocumentUtils;
import com.example.smarteurosupply.util.ImageUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@Service
public class CompanyService {
    @Value("${spring.app.company-dir}")
    private String companyImagesDir;
    @Value("${spring.app.company-proof-dir}")
    private String companyProofDir;

    private final CompanyRepository companyRepository;
    private final ModelMapper modelMapper;
    private final CityRepository cityRepository;

    @Autowired
    public CompanyService(CompanyRepository companyRepository, ModelMapper modelMapper, CityRepository cityRepository) {
        this.companyRepository = companyRepository;
        this.modelMapper = modelMapper;
        this.cityRepository = cityRepository;
    }

    public CreatedCompanyDTO createCompany(CreateCompanyDTO createCompanyDTO, List<MultipartFile> images, List<MultipartFile> proofDocuments) throws IOException {
        Company company = modelMapper.map(createCompanyDTO, Company.class);
        company.setId(null);

        City city = cityRepository.findById(createCompanyDTO.getCityId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid city ID"));

        company.setCity(city);
        company.setCountry(city.getCountry());
        company.setStatus(CompanyStatus.PENDING);

        // set owner to currently authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null || !(auth.getPrincipal() instanceof User currentUser)) {
            throw new IllegalArgumentException("Authenticated user required to create a company");
        }
        company.setOwner(currentUser);

        company = companyRepository.save(company);

        Path imagesPath = Path.of(companyImagesDir, company.getId().toString());
        Path proofPath = Path.of(companyProofDir, company.getId().toString());

        ImageUtils.saveImages(images, imagesPath, "");
        DocumentUtils.saveFiles(proofDocuments, proofPath);

        return modelMapper.map(company, CreatedCompanyDTO.class);
    }
}
