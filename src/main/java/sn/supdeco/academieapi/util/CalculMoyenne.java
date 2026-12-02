package sn.supdeco.academieapi.util;

import sn.supdeco.academieapi.entity.Inscription;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

public final class CalculMoyenne {

    private CalculMoyenne() {
    }

    public static Optional<BigDecimal> ponderee(List<Inscription> inscriptions) {
        BigDecimal somme = BigDecimal.ZERO;
        int totalCredits = 0;

        for (Inscription i : inscriptions) {
            if (i.getNote() == null) {
                continue; // note non encore saisie
            }
            int credits = i.getCours().getCredits();
            somme = somme.add(i.getNote().multiply(BigDecimal.valueOf(credits)));
            totalCredits += credits;
        }

        if (totalCredits == 0) {
            return Optional.empty();
        }

        return Optional.of(somme.divide(BigDecimal.valueOf(totalCredits), 2, RoundingMode.HALF_UP));
    }
}
