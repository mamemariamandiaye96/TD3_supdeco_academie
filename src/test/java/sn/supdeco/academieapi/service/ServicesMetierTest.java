package sn.supdeco.academieapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import sn.supdeco.academieapi.dto.CoursRequest;
import sn.supdeco.academieapi.dto.CoursResponse;
import sn.supdeco.academieapi.dto.InscriptionRequest;
import sn.supdeco.academieapi.entity.Cours;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.exception.ConflictException;
import sn.supdeco.academieapi.exception.ResourceNotFoundException;
import sn.supdeco.academieapi.repository.CoursRepository;
import sn.supdeco.academieapi.repository.EtudiantRepository;
import sn.supdeco.academieapi.repository.InscriptionRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicesMetierTest {

    @Mock private CoursRepository coursRepository;
    @Mock private EtudiantRepository etudiantRepository;
    @Mock private InscriptionRepository inscriptionRepository;

    @InjectMocks private CoursService coursService;
    @InjectMocks private InscriptionService inscriptionService;

    @Test
    void creerCoursReussitQuandCodeUnique() {
        when(coursRepository.existsByCode("GL999")).thenReturn(false);
        when(coursRepository.save(any(Cours.class))).thenAnswer(inv -> {
            Cours c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CoursResponse res = coursService.creer(new CoursRequest("GL999", "Test", 4));
        assertEquals("GL999", res.code());
        assertEquals(4, res.credits());
    }

    @Test
    void creerCoursEchoueAvecConflictSiCodeExiste() {
        when(coursRepository.existsByCode("GL101")).thenReturn(true);
        assertThrows(ConflictException.class,
                () -> coursService.creer(new CoursRequest("GL101", "Doublon", 4)));
    }

    @Test
    void trouverCoursInexistantLeveNotFound() {
        when(coursRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> coursService.trouver(999L));
    }

    @Test
    void inscrireEtudiantDejaInscritLeveConflict() {
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(new Etudiant()));
        when(coursRepository.findById(2L)).thenReturn(Optional.of(new Cours()));
        when(inscriptionRepository.existsByEtudiantIdAndCoursId(1L, 2L)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> inscriptionService.inscrire(new InscriptionRequest(1L, 2L)));
    }

    @Test
    void inscrireEtudiantInconnuLeveNotFound() {
        when(etudiantRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> inscriptionService.inscrire(new InscriptionRequest(99L, 1L)));
    }
}
