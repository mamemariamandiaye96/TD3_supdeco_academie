package sn.supdeco.academieapi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.academieapi.entity.Etudiant;

import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByMatricule(String matricule);

    boolean existsByEmail(String email);

    @EntityGraph(attributePaths = {"filiere", "inscriptions", "inscriptions.cours"})
    Optional<Etudiant> findByMatricule(String matricule);

    @Override
    @EntityGraph(attributePaths = "filiere")
    Page<Etudiant> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "filiere")
    Page<Etudiant> findByFiliereCode(String filiereCode, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "filiere")
    Optional<Etudiant> findById(Long id);
}
