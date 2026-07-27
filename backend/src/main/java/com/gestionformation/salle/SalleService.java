package com.gestionformation.salle;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import com.gestionformation.exception.ResourceNotFoundException;
import com.gestionformation.exception.DuplicateResourceException;
import com.gestionformation.security.SecurityUtils;
import com.gestionformation.batiment.Batiment;
import com.gestionformation.batiment.BatimentRepository;
import com.gestionformation.session.Session;
import com.gestionformation.session.SessionRepository;
import com.gestionformation.session.SessionResponseDTO;
import com.gestionformation.session.SessionMapper;

@Service
@Transactional
@RequiredArgsConstructor
public class SalleService {

    private final SalleRepository repository;
    private final SalleMapper     mapper;
    private final SecurityUtils securityUtils;
    private final BatimentRepository batimentRepository;
    private final SessionRepository sessionRepository;
    private final SessionMapper sessionMapper;

    @Transactional(readOnly = true)
    public List<SalleResponseDTO> findAll() {
        if (securityUtils.isAdmin()) {
            return repository.findAll().stream()
                    .map(mapper::toResponseDTO).toList();
        }
        final String currentUser = securityUtils.getConnectedUsername();
        if (currentUser == null) return java.util.Collections.emptyList();
        return repository.findAll().stream()
                .filter(e ->
                    e.getCreatedBy() == null
                    || currentUser.equals(e.getCreatedBy())
                )
                .map(mapper::toResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        if (securityUtils.isAdmin()) return repository.count();
        final String currentUser = securityUtils.getConnectedUsername();
        if (currentUser == null) return 0L;
        return repository.findAll().stream()
                .filter(e ->
                    e.getCreatedBy() == null
                    || currentUser.equals(e.getCreatedBy())
                ).count();
    }

    @Transactional(readOnly = true)
    public SalleResponseDTO findById(Long id) {
        Salle entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salle not found with id: " + id));
        if (!securityUtils.isAdmin()) {
            final String currentUser = securityUtils.getConnectedUsername();
            if (currentUser != null) {
                boolean hasAccess =
                    entity.getCreatedBy() == null
                    || currentUser.equals(entity.getCreatedBy());
                if (!hasAccess) {
                    throw new org.springframework.security.access.AccessDeniedException(
                            "Accès refusé");
                }
            }
        }
        SalleResponseDTO dto = mapper.toResponseDTO(entity);
        return dto;
    }

    public SalleResponseDTO create(SalleCreateDTO dto) {
        Salle entity = mapper.toEntity(dto);
        if (repository.existsByNumero(dto.getNumero())) {
            throw new DuplicateResourceException("numero déjà utilisé");
        }
        if (!securityUtils.isAdmin()) {
            entity.setCreatedBy(securityUtils.getConnectedUsername());
        }
        return mapper.toResponseDTO(repository.save(entity));
    }

    public SalleResponseDTO update(Long id, SalleUpdateDTO dto) {
        Salle entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salle not found with id: " + id));
        if (!securityUtils.isAdmin()) {
            final String currentUser = securityUtils.getConnectedUsername();
            if (currentUser != null) {
                boolean hasAccess =
                    entity.getCreatedBy() == null
                    || currentUser.equals(entity.getCreatedBy());
                if (!hasAccess) {
                    throw new org.springframework.security.access.AccessDeniedException(
                            "Vous ne pouvez modifier que vos propres données");
                }
            }
        }
        if (repository.existsByNumeroAndIdNot(dto.getNumero(), id)) {
            throw new DuplicateResourceException("numero déjà utilisé");
        }
        mapper.updateEntity(entity, dto);
        return mapper.toResponseDTO(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        Salle entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salle not found with id: " + id));
        if (!securityUtils.isAdmin()) {
            final String currentUser = securityUtils.getConnectedUsername();
            if (currentUser != null && !currentUser.equals(entity.getCreatedBy())) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "Vous ne pouvez supprimer que vos propres données");
            }
        }
        if (entity.getSessions() != null && !entity.getSessions().isEmpty()) {
            sessionRepository
                    .deleteAll(entity.getSessions());
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<SalleResponseDTO> findByBatimentId(Long batimentId) {
        return repository.findByBatimentId(batimentId)
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SessionResponseDTO> findSessionsBySalleId(Long id) {
        Salle entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salle not found with id: " + id));
        return entity.getSessions()
                .stream()
                .map(sessionMapper::toResponseDTO)
                .toList();
    }
}
