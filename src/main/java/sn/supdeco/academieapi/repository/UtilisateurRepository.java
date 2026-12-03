package sn.supdeco.academieapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.academieapi.entity.Utilisateur;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByUsername(String username);
}
