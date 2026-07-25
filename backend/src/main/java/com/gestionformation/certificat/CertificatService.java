package com.gestionformation.certificat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import com.gestionformation.exception.ResourceNotFoundException;
import com.gestionformation.security.SecurityUtils;
import com.gestionformation.etudiant.Etudiant;
import com.gestionformation.etudiant.EtudiantRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class CertificatService {

    private final CertificatRepository repository;
    private final CertificatMapper     mapper;
    private final SecurityUtils securityUtils;
    private final EtudiantRepository etudiantRepository;

    @Transactional(readOnly = true)
    public List<CertificatResponseDTO> findAll() {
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
    public java.util.Map<String, Long> countByMention() {
        if (securityUtils.isAdmin()) {
            return repository.findAll().stream()
                    .filter(e -> e.getMention() != null)
                    .collect(java.util.stream.Collectors.groupingBy(
                            e -> e.getMention().toString(),
                            java.util.stream.Collectors.counting()));
        }
        final String currentUser = securityUtils.getConnectedUsername();
        if (currentUser == null) return new java.util.HashMap<>();
        return repository.findAll().stream()
                .filter(e ->
                    currentUser.equals(e.getCreatedBy())
                    || (e.getEtudiant() != null && currentUser.equals(e.getEtudiant().getUsername()))
                )
                .filter(e -> e.getMention() != null)
                .collect(java.util.stream.Collectors.groupingBy(
                        e -> e.getMention().toString(),
                        java.util.stream.Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public CertificatResponseDTO findById(Long id) {
        Certificat entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Certificat not found with id: " + id));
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
        CertificatResponseDTO dto = mapper.toResponseDTO(entity);
        return dto;
    }

    public CertificatResponseDTO create(CertificatCreateDTO dto) {
        Certificat entity = mapper.toEntity(dto);
        if (!securityUtils.isAdmin()) {
            entity.setCreatedBy(securityUtils.getConnectedUsername());
        }
        return mapper.toResponseDTO(repository.save(entity));
    }

    public CertificatResponseDTO update(Long id, CertificatUpdateDTO dto) {
        Certificat entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Certificat not found with id: " + id));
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
        Certificat entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Certificat not found with id: " + id));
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
    public List<CertificatResponseDTO> findByEtudiantId(Long etudiantId) {
        return repository.findByEtudiantId(etudiantId)
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }
}
