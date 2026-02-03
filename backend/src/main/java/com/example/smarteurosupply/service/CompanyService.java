package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.company.CompanyResponse;
import com.example.smarteurosupply.dto.company.CompanyReviewRequest;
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
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import javax.naming.AuthenticationException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@Service
public class CompanyService {
    @Value("${spring.app.company-dir}")
    private String companyImagesDir;
    @Value("${spring.app.company-proof-dir}")
    private String companyProofDir;

    private final CompanyRepository companyRepository;
    private final ModelMapper modelMapper;
    private final CityRepository cityRepository;
    private final EmailService emailService;
    private final TransactionTemplate transactionTemplate;

    @Autowired
    public CompanyService(CompanyRepository companyRepository, ModelMapper modelMapper, CityRepository cityRepository, EmailService emailService, TransactionTemplate transactionTemplate) {
        this.transactionTemplate = transactionTemplate;
        this.companyRepository = companyRepository;
        this.modelMapper = modelMapper;
        this.cityRepository = cityRepository;
        this.emailService = emailService;
    }

    @Transactional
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
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user required to create a company");
        }
        company.setOwner(currentUser);

        company = companyRepository.save(company);

        Path imagesPath = Path.of(companyImagesDir, company.getId().toString());
        Path proofPath = Path.of(companyProofDir, company.getId().toString());

        ImageUtils.saveImages(images, imagesPath, "");
        DocumentUtils.saveFiles(proofDocuments, proofPath);

        return modelMapper.map(company, CreatedCompanyDTO.class);
    }

    public List<String> getImages(int companyId, String url) throws IOException {
        Path dir = Path.of(companyImagesDir, String.valueOf(companyId));
        return ImageUtils.getImages(dir, url);
    }

    public List<String> getProofs(int companyId, String url) throws IOException {
        Path dir = Path.of(companyProofDir, String.valueOf(companyId));
        return ImageUtils.getImages(dir, url);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "companies", key = "#id")
    public CompanyResponse getCompanyDto(Integer id, String imagesUrl, String proofUrl) throws IOException, AuthenticationException {
        Company company = companyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Company not found"));
        return mapCompanyToResponse(company, imagesUrl, proofUrl);
    }

    @Transactional(readOnly = true)
    public Page<CompanyResponse> getPagedCompanies(Boolean pending, Pageable pageable, String baseUrl) throws IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new IllegalArgumentException("Authenticated user required");
        }

        User currentUser = (User) auth.getPrincipal();
        boolean isBuyer = currentUser.getRole() == com.example.smarteurosupply.model.user.UserRole.BUYER;

        Page<Company> companiesPage;

        if (isBuyer) {
            Long ownerId = currentUser.getId();
            if (pending == null) {
                companiesPage = companyRepository.findAllByOwnerId(ownerId, pageable);
            } else if (pending) {
                companiesPage = companyRepository.findAllByOwnerIdAndStatus(ownerId, CompanyStatus.PENDING, pageable);
            } else {
                // pending == false -> exclude pending
                companiesPage = companyRepository.findAllByOwnerIdAndStatusNot(ownerId, CompanyStatus.PENDING, pageable);
            }
        } else {
            // manager or super manager -> return all companies
            if (pending == null) {
                companiesPage = companyRepository.findAll(pageable);
            } else if (pending) {
                companiesPage = companyRepository.findAllByStatus(CompanyStatus.PENDING, pageable);
            } else {
                // pending == false -> return companies not pending
                companiesPage = companyRepository.findAllByStatusNot(CompanyStatus.PENDING, pageable);
            }
        }

        return companiesPage.map(company -> {
            String imagesUrl = baseUrl + "/api/v1/files/companies/" + company.getId() + "/";
            String proofUrl = baseUrl + "/api/v1/files/companies/" + company.getId() + "/proofs/";
            try {
                return mapCompanyToResponse(company, imagesUrl, proofUrl);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @CacheEvict(value = "companies", key = "#companyReviewRequest.companyId")
    public void submitCompanyReview(CompanyReviewRequest companyReviewRequest, String baseUrl){
        Company company = transactionTemplate.execute(status -> {
            Company comp = companyRepository.findById(companyReviewRequest.getCompanyId())
                    .orElseThrow(() -> new IllegalArgumentException("Company not found"));

            if (comp.getStatus() != CompanyStatus.PENDING) {
                throw new IllegalStateException("This company has already been reviewed.");
            }

            comp.setStatus(companyReviewRequest.getApproved() ? CompanyStatus.ACTIVE : CompanyStatus.DENIED);
            comp.setDenialReason(companyReviewRequest.getReason());

            return companyRepository.save(comp);
        });

        if (company != null && company.getOwner() != null && company.getOwner().getEmail() != null) {
            if (companyReviewRequest.getApproved()) {
                emailService.sendCompanyApprovedEmail(company.getOwner().getEmail(), baseUrl);
            } else {
                emailService.sendCompanyDeniedEmail(company.getOwner().getEmail(), companyReviewRequest.getReason(), baseUrl);
            }
        }
    }

    public void authorizeCompany(int companyId) throws AuthenticationException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new AuthenticationException("Authenticated user required");
        }

        User currentUser = (User) auth.getPrincipal();
        String roleName = currentUser.getRole() == null ? "" : currentUser.getRole().name();

        if ("BUYER".equals(roleName)) {
            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new EntityNotFoundException("Company not found"));

            if (company.getOwner() != null && company.getOwner().getId() != null
                    && !company.getOwner().getId().equals(currentUser.getId())) {
                throw new AuthorizationDeniedException("Access denied");
            }
        }
    }

    private CompanyResponse mapCompanyToResponse(Company company, String imagesBaseUrl, String proofBaseUrl) throws IOException {
        CompanyResponse resp = new CompanyResponse();
        resp.setId(company.getId());
        resp.setName(company.getName() == null ? "" : company.getName());
        resp.setAddress(company.getAddress() == null ? "" : company.getAddress());
        resp.setStatus(company.getStatus());
        resp.setLatitude((double) company.getLatitude());
        resp.setLongitude((double) company.getLongitude());
        resp.setDenialReason(company.getDenialReason());

        if (company.getCity() != null) resp.setCity(modelMapper.map(company.getCity(), com.example.smarteurosupply.dto.CityDTO.class));
        if (company.getCountry() != null) resp.setCountry(modelMapper.map(company.getCountry(), com.example.smarteurosupply.dto.CountryDTO.class));

        resp.setImageUrls(getImages(company.getId(), imagesBaseUrl));
        resp.setProofUrls(getProofs(company.getId(), proofBaseUrl));

        if (company.getOwner() != null) {
            resp.setOwnerId(company.getOwner().getId());
            resp.setOwnerUsername(company.getOwner().getUsername());
            resp.setOwnerEmail(company.getOwner().getEmail());
        }

        return resp;
    }
}
