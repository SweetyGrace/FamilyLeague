package com.example.demo.service.impl;

import com.example.demo.dto.team.TeamRequestDTO;
import com.example.demo.dto.team.TeamResponseDTO;
import com.example.demo.entity.Team;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.TeamRepository;
import com.example.demo.service.TeamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;

    @Override
    public TeamResponseDTO createTeam(TeamRequestDTO requestDTO) {
        log.info("Creating new team: {}", requestDTO.getName());

        if (teamRepository.existsByCodeAndDeletedFalse(requestDTO.getCode())) {
            throw new BadRequestException("Team code already exists: " + requestDTO.getCode());
        }

        Team team = Team.builder()
                .code(requestDTO.getCode())
                .name(requestDTO.getName())
                .shortName(requestDTO.getShortName())
                .city(requestDTO.getCity())
                .homeGround(requestDTO.getHomeGround())
                .foundedYear(requestDTO.getFoundedYear())
                .colorPrimary(requestDTO.getColorPrimary())
                .colorSecondary(requestDTO.getColorSecondary())
                .logoUrl(requestDTO.getLogoUrl())
                .coach(requestDTO.getCoach())
                .active(true)
                .build();

        Team savedTeam = teamRepository.save(team);
        log.info("Team created successfully with ID: {}", savedTeam.getId());
        return mapToResponseDTO(savedTeam);
    }

    @Override
    public TeamResponseDTO updateTeam(Long teamId, TeamRequestDTO requestDTO) {
        log.info("Updating team with ID: {}", teamId);

        Team team = teamRepository.findByIdAndDeletedFalse(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + teamId));

        if (!team.getCode().equals(requestDTO.getCode()) &&
            teamRepository.existsByCodeAndDeletedFalse(requestDTO.getCode())) {
            throw new BadRequestException("Team code already exists: " + requestDTO.getCode());
        }

        team.setCode(requestDTO.getCode());
        team.setName(requestDTO.getName());
        team.setShortName(requestDTO.getShortName());
        team.setCity(requestDTO.getCity());
        team.setHomeGround(requestDTO.getHomeGround());
        team.setFoundedYear(requestDTO.getFoundedYear());
        team.setColorPrimary(requestDTO.getColorPrimary());
        team.setColorSecondary(requestDTO.getColorSecondary());
        team.setLogoUrl(requestDTO.getLogoUrl());
        team.setCoach(requestDTO.getCoach());

        Team updatedTeam = teamRepository.save(team);
        log.info("Team updated successfully: {}", teamId);
        return mapToResponseDTO(updatedTeam);
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponseDTO getTeamById(Long teamId) {
        log.info("Fetching team with ID: {}", teamId);
        Team team = teamRepository.findByIdAndDeletedFalse(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + teamId));
        return mapToResponseDTO(team);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TeamResponseDTO> getAllTeams(Pageable pageable) {
        log.info("Fetching all teams with pagination: {}", pageable);
        Page<Team> teams = teamRepository.findAll(
            (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("deleted"), false),
            pageable
        );
        return teams.map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TeamResponseDTO> searchTeams(String query, Pageable pageable) {
        log.info("Searching teams with query: {}", query);
        Page<Team> teams = teamRepository.searchTeams(query, pageable);
        return teams.map(this::mapToResponseDTO);
    }

    @Override
    public void deleteTeam(Long teamId) {
        log.info("Deleting team with ID: {}", teamId);
        Team team = teamRepository.findByIdAndDeletedFalse(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + teamId));

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        team.markAsDeleted(currentUser);
        teamRepository.save(team);
        log.info("Team deleted successfully: {}", teamId);
    }

    private TeamResponseDTO mapToResponseDTO(Team team) {
        return TeamResponseDTO.builder()
                .id(team.getId())
                .code(team.getCode())
                .name(team.getName())
                .shortName(team.getShortName())
                .city(team.getCity())
                .homeGround(team.getHomeGround())
                .foundedYear(team.getFoundedYear())
                .colorPrimary(team.getColorPrimary())
                .colorSecondary(team.getColorSecondary())
                .logoUrl(team.getLogoUrl())
                .coach(team.getCoach())
                .createdAt(team.getCreatedAt())
                .updatedAt(team.getUpdatedAt())
                .build();
    }
}
