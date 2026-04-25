package com.example.demo.service.impl;

import com.example.demo.dto.player.PlayerRequestDTO;
import com.example.demo.dto.player.PlayerResponseDTO;
import com.example.demo.entity.Player;
import com.example.demo.entity.Team;
import com.example.demo.enums.PlayerRole;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.PlayerRepository;
import com.example.demo.repository.TeamRepository;
import com.example.demo.service.PlayerService;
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
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;

    @Override
    public PlayerResponseDTO createPlayer(PlayerRequestDTO requestDTO) {
        log.info("Creating new player: {}", requestDTO.getName());

        Player player = Player.builder()
                .name(requestDTO.getName())
                .role(PlayerRole.valueOf(requestDTO.getRole()))
                .jerseyNumber(requestDTO.getJerseyNumber())
                .battingStyle(requestDTO.getBattingStyle())
                .bowlingStyle(requestDTO.getBowlingStyle())
                .nationality(requestDTO.getNationality())
                .dateOfBirth(requestDTO.getDateOfBirth())
                .photoUrl(requestDTO.getPhotoUrl())
                .description(requestDTO.getDescription())
                .build();

        if (requestDTO.getTeamId() != null) {
            Team team = teamRepository.findByIdAndDeletedFalse(requestDTO.getTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + requestDTO.getTeamId()));
            player.setTeam(team);
        }

        Player savedPlayer = playerRepository.save(player);
        log.info("Player created successfully with ID: {}", savedPlayer.getId());
        return mapToResponseDTO(savedPlayer);
    }

    @Override
    public PlayerResponseDTO updatePlayer(Long playerId, PlayerRequestDTO requestDTO) {
        log.info("Updating player with ID: {}", playerId);

        Player player = playerRepository.findByIdAndDeletedFalse(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found with ID: " + playerId));

        player.setName(requestDTO.getName());
        player.setRole(PlayerRole.valueOf(requestDTO.getRole()));
        player.setJerseyNumber(requestDTO.getJerseyNumber());
        player.setBattingStyle(requestDTO.getBattingStyle());
        player.setBowlingStyle(requestDTO.getBowlingStyle());
        player.setNationality(requestDTO.getNationality());
        player.setDateOfBirth(requestDTO.getDateOfBirth());
        player.setPhotoUrl(requestDTO.getPhotoUrl());
        player.setDescription(requestDTO.getDescription());

        if (requestDTO.getTeamId() != null) {
            Team team = teamRepository.findByIdAndDeletedFalse(requestDTO.getTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Team not found with ID: " + requestDTO.getTeamId()));
            player.setTeam(team);
        } else {
            player.setTeam(null);
        }

        Player updatedPlayer = playerRepository.save(player);
        log.info("Player updated successfully: {}", playerId);
        return mapToResponseDTO(updatedPlayer);
    }

    @Override
    @Transactional(readOnly = true)
    public PlayerResponseDTO getPlayerById(Long playerId) {
        log.info("Fetching player with ID: {}", playerId);
        Player player = playerRepository.findByIdAndDeletedFalse(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found with ID: " + playerId));
        return mapToResponseDTO(player);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PlayerResponseDTO> getAllPlayers(Pageable pageable) {
        log.info("Fetching all players with pagination: {}", pageable);
        Page<Player> players = playerRepository.findAll(
            (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("deleted"), false),
            pageable
        );
        return players.map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PlayerResponseDTO> searchPlayers(String query, Pageable pageable) {
        log.info("Searching players with query: {}", query);
        Page<Player> players = playerRepository.searchPlayers(query, pageable);
        return players.map(this::mapToResponseDTO);
    }

    @Override
    public void deletePlayer(Long playerId) {
        log.info("Deleting player with ID: {}", playerId);
        Player player = playerRepository.findByIdAndDeletedFalse(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found with ID: " + playerId));

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        player.markAsDeleted(currentUser);
        playerRepository.save(player);
        log.info("Player deleted successfully: {}", playerId);
    }

    private PlayerResponseDTO mapToResponseDTO(Player player) {
        PlayerResponseDTO.PlayerResponseDTOBuilder builder = PlayerResponseDTO.builder()
                .id(player.getId())
                .name(player.getName())
                .role(player.getRole() != null ? player.getRole().name() : null)
                .jerseyNumber(player.getJerseyNumber())
                .battingStyle(player.getBattingStyle())
                .bowlingStyle(player.getBowlingStyle())
                .nationality(player.getNationality())
                .dateOfBirth(player.getDateOfBirth())
                .photoUrl(player.getPhotoUrl())
                .description(player.getDescription())
                .createdAt(player.getCreatedAt())
                .updatedAt(player.getUpdatedAt());

        if (player.getTeam() != null) {
            builder.teamId(player.getTeam().getId())
                   .teamName(player.getTeam().getName())
                   .teamCode(player.getTeam().getCode());
        }

        return builder.build();
    }
}
