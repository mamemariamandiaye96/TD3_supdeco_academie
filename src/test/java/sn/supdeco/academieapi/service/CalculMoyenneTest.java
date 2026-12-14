package sn.supdeco.academieapi.service;

import org.junit.jupiter.api.Test;
import sn.supdeco.academieapi.entity.Cours;
import sn.supdeco.academieapi.entity.Inscription;
import sn.supdeco.academieapi.util.CalculMoyenne;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CalculMoyenneTest {

    private Inscription creerInscription(int credits, String note) {
        Cours c = new Cours();
        c.setCredits(credits);
        Inscription i = new Inscription();
        i.setCours(c);
        if (note != null) {
            i.setNote(new BigDecimal(note));
        }
        return i;
    }

    @Test
    void calculeMoyennePondereeCorrectement() {
        List<Inscription> liste = List.of(
                creerInscription(4, "16.00"),
                creerInscription(2, "10.00")
        );
        Optional<BigDecimal> moyenne = CalculMoyenne.ponderee(liste);
        assertTrue(moyenne.isPresent());
        assertEquals(new BigDecimal("14.00"), moyenne.get());
    }

    @Test
    void ignoreLesInscriptionsSansNote() {
        List<Inscription> liste = List.of(
                creerInscription(4, "15.00"),
                creerInscription(3, null)
        );
        Optional<BigDecimal> moyenne = CalculMoyenne.ponderee(liste);
        assertTrue(moyenne.isPresent());
        assertEquals(new BigDecimal("15.00"), moyenne.get());
    }

    @Test
    void retourneVideSiAucuneNoteSaisie() {
        List<Inscription> liste = List.of(creerInscription(4, null));
        assertTrue(CalculMoyenne.ponderee(liste).isEmpty());
    }

    @Test
    void retourneVideSiListeVide() {
        assertTrue(CalculMoyenne.ponderee(List.of()).isEmpty());
    }
}
