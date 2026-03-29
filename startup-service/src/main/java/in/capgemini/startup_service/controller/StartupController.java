package in.capgemini.startup_service.controller;

import in.capgemini.startup_service.dto.*;
import in.capgemini.startup_service.entities.*;
import in.capgemini.startup_service.response.ApiResponse;
import in.capgemini.startup_service.service.StartupService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/startup")
public class StartupController {

    @Autowired
    private StartupService startupService;

    // ✅ Create Startup
    @PostMapping("/create")
    @PreAuthorize("hasRole('FOUNDER')")
    public ApiResponse<Startup> createStartup(@Valid @RequestBody StartupRequestDTO dto,
                                              Authentication auth) {

        Startup startup = startupService.createStartup(dto, auth);

        return new ApiResponse<>(true, "Startup created successfully", startup);
    }

    // 💰 Invest
    @PostMapping("/invest/{startupId}")
    @PreAuthorize("hasRole('INVESTOR')")
    public ApiResponse<Investment> invest(@PathVariable Long startupId,
                                         @Valid @RequestBody InvestmentRequestDTO dto,
                                         Authentication auth) {

        Investment inv = startupService.invest(startupId, dto, auth);

        return new ApiResponse<>(true, "Investment successful", inv);
    }

    // 🤝 Join
    @PostMapping("/join/{startupId}")
    @PreAuthorize("hasRole('CO_FOUNDER')")
    public ApiResponse<CoFounder> join(@PathVariable Long startupId,
                                      @Valid @RequestBody CoFounderRequestDTO dto,
                                      Authentication auth) {

        CoFounder coFounder = startupService.join(startupId, dto, auth);

        return new ApiResponse<>(true, "Joined startup successfully", coFounder);
    }

    // 🔍 Get All
    @GetMapping("/all")
    public ApiResponse<List<Startup>> getAll() {

        List<Startup> startups = startupService.getAllStartups();

        return new ApiResponse<>(true, "Fetched all startups", startups);
    }
}