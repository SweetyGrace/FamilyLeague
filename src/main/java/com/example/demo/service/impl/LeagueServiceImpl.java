package com.example.demo.service.impl;

import com.example.demo.dto.league.LeagueRequestDTO;
import com.example.demo.dto.league.LeagueResponseDTO;
import com.example.demo.entity.League;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.LeagueRepository;
import com.example.demo.service.LeagueService;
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
public class LeagueServiceImpl implements LeagueService {

    private final LeagueRepository leagueRepository;

    @Override
    public LeagueResponseDTO createLeague(LeagueRequestDTO requestDTO) {
        log.info("Creating new league: {}", requestDTO.getName());

        if (leagueRepository.existsByCodeAndDeletedFalse(requestDTO.getCode())) {
            throw new BadRequestException("League code already exists: " + requestDTO.getCode());
        }

        League league = League.builder()
                .code(requestDTO.getCode())
                .name(requestDTO.getName())
                .description(requestDTO.getDescription())
                .sport(requestDTO.getSport())
                .country(requestDTO.getCountry())
                .logoUrl(requestDTO.getLogoUrl())
                .active(true)
                .build();

        League savedLeague = leagueRepository.save(league);
        log.info("League created successfully with ID: {}", savedLeague.getId());
        return mapToResponseDTO(savedLeague);
    }

    @Override
    public LeagueResponseDTO updateLeague(Long leagueId, LeagueRequestDTO requestDTO) {
        log.info("Updating league with ID: {}", leagueId);

        League league = leagueRepository.findByIdAndDeletedFalse(leagueId)
                .orElseThrow(() -> new ResourceNotFoundException("League not found with ID: " + leagueId));

        if (!league.getCode().equals(requestDTO.getCode()) &&
            leagueRepository.existsByCodeAndDeletedFalse(requestDTO.getCode())) {
            throw new BadRequestException("League code already exists: " + requestDTO.getCode());
        }

        league.setCode(requestDTO.getCode());
        league.setName(requestDTO.getName());
        league.setDescription(requestDTO.getDescription());
        league.setSport(requestDTO.getSport());
        league.setCountry(requestDTO.getCountry());
        league.setLogoUrl(requestDTO.getLogoUrl());

        League updatedLeague = leagueRepository.save(league);
        log.info("League updated successfully: {}", leagueId);
        return mapToResponseDTO(updatedLeague);
    }

    @Override
    @Transactional(readOnly = true)
    public LeagueResponseDTO getLeagueById(Long leagueId) {
        log.info("Fetching league with ID: {}", leagueId);
        League league = leagueRepository.findByIdAndDeletedFalse(leagueId)
                .orElseThrow(() -> new ResourceNotFoundException("League not found with ID: " + leagueId));
        return mapToResponseDTO(league);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeagueResponseDTO> getAllLeagues(Pageable pageable) {
        log.info("Fetching all leagues with pagination: {}", pageable);
        Page<League> leagues = leagueRepository.findAll(
            (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("deleted"), false),
            pageable
        );
        return leagues.map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeagueResponseDTO> searchLeagues(String query, Pageable pageable) {
        log.info("Searching leagues with query: {}", query);
        Page<League> leagues = leagueRepository.searchLeagues(query, pageable);
        return leagues.map(this::mapToResponseDTO);
    }

    @Override
    public void deleteLeague(Long leagueId) {
        log.info("Deleting league with ID: {}", leagueId);
        League league = leagueRepository.findByIdAndDeletedFalse(leagueId)
                .orElseThrow(() -> new ResourceNotFoundException("League not found with ID: " + leagueId));

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        league.markAsDeleted(currentUser);
        leagueRepository.save(league);
        log.info("League deleted successfully: {}", leagueId);
    }

    private LeagueResponseDTO mapToResponseDTO(League league) {
        return LeagueResponseDTO.builder()
                .id(league.getId())
                .code(league.getCode())
                .name(league.getName())
                .description(league.getDescription())
                .sport(league.getSport())
                .country(league.getCountry())
                .logoUrl(league.getLogoUrl())
                .active(league.getActive())
                .createdAt(league.getCreatedAt())
                .updatedAt(league.getUpdatedAt())
                .build();
    }
}
