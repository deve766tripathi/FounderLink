package in.capgemini.team_service.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import in.capgemini.team_service.dto.TeamInviteDTO;
import in.capgemini.team_service.dto.TeamJoinDTO;
import in.capgemini.team_service.entity.TeamMember;
import in.capgemini.team_service.exception.DuplicateResourceException;
import in.capgemini.team_service.exception.ResourceNotFoundException;
import in.capgemini.team_service.messaging.TeamEvent;
import in.capgemini.team_service.messaging.TeamEventPublisher;
import in.capgemini.team_service.repository.TeamRepository;
import in.capgemini.team_service.service.TeamService;

@Service
public class TeamServiceImpl implements TeamService {

    private static final Logger logger = LoggerFactory.getLogger(TeamServiceImpl.class);

    @Autowired
    private TeamRepository repo;

    @Autowired
    private TeamEventPublisher teamEventPublisher;

    @Override
    @CacheEvict(value = "startup-teams", key = "#dto.startupId")
    public TeamMember invite(TeamInviteDTO dto, Authentication auth) {
        logger.info("Founder {} inviting {}", auth.getName(), dto.getUserEmail());

        if (repo.existsByStartupIdAndUserEmail(dto.getStartupId(), dto.getUserEmail())) {
            throw new DuplicateResourceException("User already part of team");
        }

        TeamMember member = new TeamMember();
        member.setStartupId(dto.getStartupId());
        member.setUserEmail(dto.getUserEmail());
        member.setRole(dto.getRole());

        TeamMember saved = repo.save(member);
        teamEventPublisher.publish(buildEvent(
                "TEAM_MEMBER_INVITED",
                auth.getName(),
                saved.getStartupId(),
                Map.of(
                        "memberId", saved.getId(),
                        "userEmail", saved.getUserEmail(),
                        "role", saved.getRole())));

        return saved;
    }

    @Override
    @CacheEvict(value = "startup-teams", key = "#dto.startupId")
    public TeamMember join(TeamJoinDTO dto, Authentication auth) {
        logger.info("User {} joining startup {}", auth.getName(), dto.getStartupId());

        if (repo.existsByStartupIdAndUserEmail(dto.getStartupId(), auth.getName())) {
            throw new DuplicateResourceException("Already joined this startup");
        }

        TeamMember member = new TeamMember();
        member.setStartupId(dto.getStartupId());
        member.setUserEmail(auth.getName());
        member.setRole("CO_FOUNDER");

        TeamMember saved = repo.save(member);
        teamEventPublisher.publish(buildEvent(
                "TEAM_MEMBER_JOINED",
                auth.getName(),
                saved.getStartupId(),
                Map.of(
                        "memberId", saved.getId(),
                        "userEmail", saved.getUserEmail(),
                        "role", saved.getRole())));

        return saved;
    }

    @Override
    @Cacheable(value = "startup-teams", key = "#startupId")
    public List<TeamMember> getTeam(Long startupId) {
        List<TeamMember> team = repo.findByStartupId(startupId);

        if (team.isEmpty()) {
            throw new ResourceNotFoundException("No team members found");
        }

        return team;
    }

    private TeamEvent buildEvent(
            String eventType,
            String performedBy,
            Long startupId,
            Map<String, Object> payload) {
        return new TeamEvent(eventType, performedBy, startupId, Instant.now(), payload);
    }
}
