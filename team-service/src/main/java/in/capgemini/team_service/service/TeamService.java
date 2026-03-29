package in.capgemini.team_service.service;

import in.capgemini.team_service.dto.*;
import in.capgemini.team_service.entity.TeamMember;

import org.springframework.security.core.Authentication;

import java.util.List;

public interface TeamService {

    TeamMember invite(TeamInviteDTO dto, Authentication auth);

    TeamMember join(TeamJoinDTO dto, Authentication auth);

    List<TeamMember> getTeam(Long startupId);
}