package in.capgemini.team_service.controller;

import in.capgemini.team_service.dto.*;
import in.capgemini.team_service.entity.TeamMember;
import in.capgemini.team_service.response.ApiResponse;
import in.capgemini.team_service.service.TeamService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teams")
public class TeamController {

    @Autowired
    private TeamService service;

    // 🔐 Founder only
    @PostMapping("/invite")
    @PreAuthorize("hasRole('FOUNDER')")
    public ApiResponse<TeamMember> invite(@Valid @RequestBody TeamInviteDTO dto,
                                          Authentication auth) {

        return new ApiResponse<>(true, "Invitation sent",
                service.invite(dto, auth));
    }

    // 🔐 Co-founder
    @PostMapping("/join")
    @PreAuthorize("hasRole('CO_FOUNDER')")
    public ApiResponse<TeamMember> join(@Valid @RequestBody TeamJoinDTO dto,
                                       Authentication auth) {

        return new ApiResponse<>(true, "Joined team",
                service.join(dto, auth));
    }

    @GetMapping("/startup/{id}")
    public ApiResponse<List<TeamMember>> getTeam(@PathVariable Long id) {

        return new ApiResponse<>(true, "Team fetched",
                service.getTeam(id));
    }
}