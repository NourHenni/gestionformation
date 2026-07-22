package com.gestionformation.formateurexterne;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import com.gestionformation.exception.ResourceNotFoundException;
import com.gestionformation.security.SecurityUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.gestionformation.security.EmailService;

@Service
@Transactional
@RequiredArgsConstructor
public class FormateurExterneService {

    private final FormateurExterneRepository repository;
    private final FormateurExterneMapper     mapper;
    private final SecurityUtils securityUtils;
    private final PasswordEncoder passwordEncoder;
    private final EmailService    emailService;

    @Transactional(readOnly = true)
    public List<FormateurExterneResponseDTO> findAll() {
        if (securityUtils.isAdmin()) {
            return repository.findAll().stream()
                    .map(mapper::toResponseDTO).toList();
        }

        String connectedRole = securityUtils.getConnectedRole();

        if ("FORMATEUREXTERNE".equals(connectedRole)) {
            Long userId = securityUtils.getConnectedUserId();
            return repository.findById(userId)
                    .map(mapper::toResponseDTO)
                    .map(List::of)
                    .orElse(List.of());
        }

        return repository.findAll().stream()
                .map(mapper::toResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    @Transactional(readOnly = true)
    public FormateurExterneResponseDTO findById(Long id) {
        if (!securityUtils.isAdmin()
                && !id.equals(securityUtils.getConnectedUserId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Accès refusé");
        }
        FormateurExterne entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "FormateurExterne not found with id: " + id));
        FormateurExterneResponseDTO dto = mapper.toResponseDTO(entity);
        return dto;
    }

    public FormateurExterneResponseDTO create(FormateurExterneCreateDTO dto) {
        FormateurExterne entity = mapper.toEntity(dto);

        // ✅ Générer un mot de passe aléatoire sécurisé
        String generatedPassword = generateSecurePassword();
        entity.setPassword(passwordEncoder.encode(generatedPassword));
        entity.setMustChangePassword(true);
        entity.setEnabled(true);

        FormateurExterne saved = repository.save(entity);

        // ✅ Envoyer les identifiants par email
        emailService.sendCredentialsEmail(
                saved.getEmail(),
                saved.getUsername(),
                generatedPassword,
                "FormateurExterne"
        );

        return mapper.toResponseDTO(saved);
    }

    private String generateSecurePassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$";
        java.security.SecureRandom random = new java.security.SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public FormateurExterneResponseDTO update(Long id, FormateurExterneUpdateDTO dto) {
        if (!securityUtils.isAdmin()
                && !id.equals(securityUtils.getConnectedUserId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Vous ne pouvez modifier que votre propre profil");
        }
        FormateurExterne entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "FormateurExterne not found with id: " + id));
        mapper.updateEntity(entity, dto);
        return mapper.toResponseDTO(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        if (!securityUtils.isAdmin()
                && !id.equals(securityUtils.getConnectedUserId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Vous ne pouvez supprimer que votre propre compte");
        }
        FormateurExterne entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "FormateurExterne not found with id: " + id));
        repository.deleteById(id);
    }
}
