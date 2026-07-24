package com.gestionformation.facture;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import com.gestionformation.exception.ResourceNotFoundException;
import com.gestionformation.paiement.Paiement;
import com.gestionformation.paiement.PaiementRepository;
import com.gestionformation.paiement.PaiementResponseDTO;
import com.gestionformation.paiement.PaiementMapper;

@Service
@Transactional
@RequiredArgsConstructor
public class FactureService {

    private final FactureRepository repository;
    private final FactureMapper     mapper;
    private final PaiementRepository paiementRepository;
    private final PaiementMapper paiementMapper;

    @Transactional(readOnly = true)
    public List<FactureResponseDTO> findAll() {
        return repository.findAll().stream()
                .map(mapper::toResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    @Transactional(readOnly = true)
    public java.util.Map<String, Long> countByStatut() {
        return repository.findAll().stream()
                .filter(e -> e.getStatut() != null)
                .collect(java.util.stream.Collectors.groupingBy(
                        e -> e.getStatut().toString(),
                        java.util.stream.Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public FactureResponseDTO findById(Long id) {
        Facture entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Facture not found with id: " + id));
        FactureResponseDTO dto = mapper.toResponseDTO(entity);
        return dto;
    }

    public FactureResponseDTO create(FactureCreateDTO dto) {
        return mapper.toResponseDTO(repository.save(mapper.toEntity(dto)));
    }

    public FactureResponseDTO update(Long id, FactureUpdateDTO dto) {
        Facture entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Facture not found with id: " + id));
        mapper.updateEntity(entity, dto);
        return mapper.toResponseDTO(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException(
                "Facture not found with id: " + id);
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public PaiementResponseDTO findPaiementByFactureId(Long id) {
        Facture entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Facture not found with id: " + id));
        if (entity.getPaiement() == null) {
            throw new ResourceNotFoundException(
                    "Paiement not found for facture: " + id);
        }
        return paiementMapper.toResponseDTO(entity.getPaiement());
    }
}
