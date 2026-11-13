package it.universita.pw.nis2;

import it.universita.pw.nis2.domain.*;
import it.universita.pw.nis2.service.SignificanceService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SignificanceServiceTest {
    private Incident incident(int minutes) {
        CriticalService s = new CriticalService();s.setExpectedServiceMinutes(120);s.setTotalUsers(30);
        Incident i=new Incident();i.setAffectedService(s);i.setUsersImpacted(30);
        i.setObservedOutageMinutes(minutes); i.setCurrentClassification("IS-3");return i;
    }
    private final SignificanceService evaluator=new SignificanceService();
    @Test void justBelowThresholdDoesNotTrigger(){assertFalse(evaluator.assess(incident(119)).significant());}
    @Test void justAboveThresholdTriggers(){assertTrue(evaluator.assess(incident(121)).significant());}
    @Test void equalityToThresholdDoesNotTrigger(){assertFalse(evaluator.assess(incident(120)).significant());}
    @Test void possibleExfiltrationAloneIsNotConfirmation(){
        var i=incident(119);i.setPotentialExfiltration(true);assertFalse(evaluator.assess(i).significant());
    }
    @Test void confirmedDisclosureTriggers(){
        var i=incident(119);i.setConfirmedDisclosure(true);assertTrue(evaluator.assess(i).significant());
        assertEquals("IS-1",evaluator.assess(i).suggestedCategory());
    }
}
