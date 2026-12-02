package sn.supdeco.academieapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.academieapi.entity.Cours;

import java.util.List;

public interface CoursRepository extends JpaRepository<Cours, Long> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    List<Cours> findByCredits(int credits);

    // Méthode conservée pour compatibilité avec le nom exact utilisé dans ton TD 2 (sans le 'e')
    default void deletById(Long id) {
        deleteById(id);
    }
}
