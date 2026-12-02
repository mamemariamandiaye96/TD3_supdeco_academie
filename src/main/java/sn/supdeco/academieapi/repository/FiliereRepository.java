package sn.supdeco.academieapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.academieapi.entity.Filiere;

public interface FiliereRepository extends JpaRepository<Filiere, Long> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
}
