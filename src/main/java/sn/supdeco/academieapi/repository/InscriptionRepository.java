package sn.supdeco.academieapi.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.academieapi.entity.Inscription;

import java.util.List;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    boolean existsByEtudiantIdAndCoursId(Long etudiantId, Long coursId);

    @EntityGraph(attributePaths = {"cours"})
    List<Inscription> findByEtudiantId(Long etudiantId);
}
