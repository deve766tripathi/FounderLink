package in.capgemini.investment_service.controller;

import in.capgemini.investment_service.dto.InvestmentRequestDTO;
import in.capgemini.investment_service.entity.Investment;
import in.capgemini.investment_service.response.ApiResponse;
import in.capgemini.investment_service.service.InvestmentService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/investments")
public class InvestmentController {

    @Autowired
    private InvestmentService service;

    // 🔐 Only INVESTOR
    @PostMapping
    @PreAuthorize("hasRole('INVESTOR')")
    public ApiResponse<Investment> create(@Valid @RequestBody InvestmentRequestDTO dto,
                                          Authentication auth) {

        return new ApiResponse<>(true, "Investment created",
                service.createInvestment(dto, auth));
    }

    @GetMapping("/startup/{id}")
    public ApiResponse<List<Investment>> getByStartup(@PathVariable Long id) {

        return new ApiResponse<>(true, "Fetched",
                service.getByStartup(id));
    }

    @GetMapping("/me")
    public ApiResponse<List<Investment>> myInvestments(Authentication auth) {

        return new ApiResponse<>(true, "My investments",
                service.getByInvestor(auth));
    }
}