package com.gestionformation.inscription;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import com.gestionformation.exception.ResourceNotFoundException;
import com.gestionformation.security.SecurityUtils;
import com.gestionformation.session.Session;
import com.gestionformation.session.SessionRepository;
import com.gestionformation.etudiant.Etudiant;
import com.gestionformation.etudiant.EtudiantRepository;
import com.gestionformation.paiement.Paiement;
import com.gestionformation.paiement.PaiementRepository;
import com.gestionformation.paiement.PaiementResponseDTO;
import com.gestionformation.paiement.PaiementMapper;

@Service
@Transactional
@RequiredArgsConstructor
public class InscriptionService {

    private final InscriptionRepository repository;
    private final InscriptionMapper     mapper;
    private final SecurityUtils securityUtils;
    private final SessionRepository sessionRepository;
    private final EtudiantRepository etudiantRepository;
    private final PaiementRepository paiementRepository;
    private final PaiementMapper paiementMapper;

    @Transactional(readOnly = true)
    public List<InscriptionResponseDTO> findAll() {
        if (securityUtils.isAdmin()) {
            return repository.findAll().stream()
                    .map(mapper::toResponseDTO).toList();
        }
        final String currentUser = securityUtils.getConnectedUsername();
        if (currentUser == null) return java.util.Collections.emptyList();
        return repository.findAll().stream()
                .filter(e ->
                    currentUser.equals(e.getCreatedBy())
                    || (e.getEtudiant() != null && currentUser.equals(e.getEtudiant().getUsername()))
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
                    currentUser.equals(e.getCreatedBy())
                    || (e.getEtudiant() != null && currentUser.equals(e.getEtudiant().getUsername()))
                ).count();
    }

    @Transactional(readOnly = true)
    public java.util.Map<String, Long> countByStatut() {
        if (securityUtils.isAdmin()) {
            return repository.findAll().stream()
                    .filter(e -> e.getStatut() != null)
                    .collect(java.util.stream.Collectors.groupingBy(
                            e -> e.getStatut().toString(),
                            java.util.stream.Collectors.counting()));
        }
        final String currentUser = securityUtils.getConnectedUsername();
        if (currentUser == null) return new java.util.HashMap<>();
        return repository.findAll().stream()
                .filter(e ->
                    currentUser.equals(e.getCreatedBy())
                    || (e.getEtudiant() != null && currentUser.equals(e.getEtudiant().getUsername()))
                )
                .filter(e -> e.getStatut() != null)
                .collect(java.util.stream.Collectors.groupingBy(
                        e -> e.getStatut().toString(),
                        java.util.stream.Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public InscriptionResponseDTO findById(Long id) {
        Inscription entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inscription not found with id: " + id));
        if (!securityUtils.isAdmin()) {
            final String currentUser = securityUtils.getConnectedUsername();
            if (currentUser != null) {
                boolean hasAccess =
                    entity.getCreatedBy() != null
                    && currentUser.equals(entity.getCreatedBy())
                    || (entity.getEtudiant() != null && currentUser.equals(entity.getEtudiant().getUsername()));
                if (!hasAccess) {
                    throw new org.springframework.security.access.AccessDeniedException(
                            "Accès refusé");
                }
            }
        }
        InscriptionResponseDTO dto = mapper.toResponseDTO(entity);
        return dto;
    }

    public InscriptionResponseDTO create(InscriptionCreateDTO dto) {
        Inscription entity = mapper.toEntity(dto);
        if (!securityUtils.isAdmin()) {
            entity.setCreatedBy(securityUtils.getConnectedUsername());
        }
        return mapper.toResponseDTO(repository.save(entity));
    }

    public InscriptionResponseDTO update(Long id, InscriptionUpdateDTO dto) {
        Inscription entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inscription not found with id: " + id));
        if (!securityUtils.isAdmin()) {
            final String currentUser = securityUtils.getConnectedUsername();
            if (currentUser != null) {
                boolean hasAccess =
                    entity.getCreatedBy() != null
                    && currentUser.equals(entity.getCreatedBy())
                    || (entity.getEtudiant() != null && currentUser.equals(entity.getEtudiant().getUsername()));
                if (!hasAccess) {
                    throw new org.springframework.security.access.AccessDeniedException(
                            "Vous ne pouvez modifier que vos propres données");
                }
            }
        }
        mapper.updateEntity(entity, dto);
        return mapper.toResponseDTO(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        Inscription entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inscription not found with id: " + id));
        if (!securityUtils.isAdmin()) {
            final String currentUser = securityUtils.getConnectedUsername();
            if (currentUser != null && !currentUser.equals(entity.getCreatedBy())) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "Vous ne pouvez supprimer que vos propres données");
            }
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<InscriptionResponseDTO> findBySessionId(Long sessionId) {
        return repository.findBySessionId(sessionId)
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InscriptionResponseDTO> findByEtudiantId(Long etudiantId) {
        return repository.findByEtudiantId(etudiantId)
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaiementResponseDTO findPaiementByInscriptionId(Long id) {
        Inscription entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inscription not found with id: " + id));
        if (entity.getPaiement() == null) {
            throw new ResourceNotFoundException(
                    "Paiement not found for inscription: " + id);
        }
        return paiementMapper.toResponseDTO(entity.getPaiement());
    }
}
