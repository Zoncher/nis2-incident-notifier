package it.universita.pw.nis2.service;

import it.universita.pw.nis2.domain.Incident;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SignificanceService {
    public record Evaluation(boolean significant, String suggestedCategory,
                             List<String> reasons, int userPercent, int slaMinutes) {}

    public Evaluation assess(Incident i) {
        List<String> reasons = new ArrayList<>();
        int threshold = i.getAffectedService().getExpectedServiceMinutes();
        int affected = i.getUsersImpacted();
        int total = i.getAffectedService().getTotalUsers();
        if (total <= 0 || affected < 0 || affected > total) {
            throw new IllegalArgumentException("Numero di utenti non compatibile con il servizio");
        }
        // Le soglie sono ipotesi organizzative: non sostituiscono la valutazione legale NIS.
        if (i.getObservedOutageMinutes() > threshold) {
            reasons.add("IS-3: durata " + i.getObservedOutageMinutes() + " min > SL " + threshold + " min");
        }
        if (i.isConfirmedDisclosure()) reasons.add("IS-1: perdita di riservatezza esterna CONFERMATA");
        if (i.isConfirmedIntegrityLoss()) reasons.add("IS-2: perdita di integrita esterna CONFERMATA");
        if (i.isPotentialExfiltration() && !i.isConfirmedDisclosure()) {
            reasons.add("Possibile esfiltrazione: richiede verifica, NON conferma automaticamente IS-1");
        }
        boolean significant = i.getObservedOutageMinutes() > threshold || i.isConfirmedDisclosure() || i.isConfirmedIntegrityLoss();
        String category = i.isConfirmedDisclosure() ? "IS-1" : i.isConfirmedIntegrityLoss() ? "IS-2" :
                         i.getObservedOutageMinutes() > threshold ? "IS-3" : "NON_DETERMINATO";
        int userPercent = (int)Math.round(100.0 * affected / total);
        return new Evaluation(significant, category, reasons, userPercent, threshold);
    }
}
