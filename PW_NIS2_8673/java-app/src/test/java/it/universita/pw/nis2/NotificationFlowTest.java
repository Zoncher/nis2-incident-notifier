package it.universita.pw.nis2;

import it.universita.pw.nis2.domain.*;
import it.universita.pw.nis2.dto.*;
import it.universita.pw.nis2.repository.*;
import it.universita.pw.nis2.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest @Transactional
class NotificationFlowTest {
    @Autowired IncidentService incidentService;
    @Autowired NotificationService notifications;
    @Autowired CriticalServiceRepository services;
    @Autowired IncidentRepository incidents;
    private IncidentInput input(String impact,String mitigation,String root,String recovery,String cross,boolean disclosure){
        Long id=services.findAll().stream().filter(s->s.getServiceName().equals("Logistica e magazzino")).findFirst().orElseThrow().getId();
        return new IncidentInput("TEST-"+UUID.randomUUID(),LocalDateTime.of(2026,1,20,0,55),LocalDateTime.of(2026,1,20,9,30),
            id,"IT Manager","Simulazione ransomware",30,3330,disclosure,false,false,"IS-3",impact,mitigation,root,recovery,cross,null);
    }
    @Test void eachPhaseRequiresDifferentFields(){
        var i=incidentService.save(input(null,null,null,null,null,false),null);
        assertTrue(notifications.missing(i,"PRE").isEmpty());
        assertFalse(notifications.missing(i,"N72").isEmpty());
        assertFalse(notifications.missing(i,"FINAL").isEmpty());
        i.setDescription("");
        assertTrue(notifications.missing(i,"PRE").contains("description"));
        assertTrue(notifications.missing(i,"N72").contains("description"));
        assertTrue(notifications.missing(i,"FINAL").contains("description"));
    }
    @Test void invalidIntermediateAndFinalAreRejected(){
        var i=incidentService.save(input(null,null,null,null,null,false),null);
        notifications.createDocument(i.getId(),"PRE",NotificationService.SENT);
        assertThrows(IllegalArgumentException.class,()->notifications.createDocument(i.getId(),"N72",NotificationService.SENT));
        assertThrows(IllegalArgumentException.class,()->notifications.createDocument(i.getId(),"FINAL",NotificationService.SENT));
    }
    @Test void reclassificationPreservesPreviousNotificationSnapshot(){
        var i=incidentService.save(input("Impatto operativo","Isolamento","Da accertare","Backup","Nessuno",false),null);
        notifications.createDocument(i.getId(),"PRE",NotificationService.SENT);
        var d=notifications.createDocument(i.getId(),"N72",NotificationService.SENT);
        String oldHash=d.getSha256();String oldBody=d.getJsonPayload();
        i.setConfirmedDisclosure(true);incidents.save(i);
        var c=notifications.reclassify(i.getId(),new ReclassificationInput("IS-1","Nuova evidenza verificata nella simulazione"));
        assertEquals("IS-3",c.getPreviousCode());assertEquals("IS-1",c.getNewCode());
        var finalDocument=notifications.createDocument(i.getId(),"FINAL",NotificationService.SENT);
        assertTrue(finalDocument.getJsonPayload().contains("reclassificationHistory"));
        assertEquals(oldHash,notifications.document(d.getId()).getSha256());
        assertEquals(oldBody,notifications.document(d.getId()).getJsonPayload());
    }
    @Test void incompletePreNotificationIsRejected(){
        var i=incidentService.save(input(null,null,null,null,null,false),null);
        // Form HTTP di creazione richiede description; questo test verifica anche
        // il secondo controllo lato server al momento dell'invio simulato PRE.
        i.setDescription(""); incidents.save(i);
        assertThrows(IllegalArgumentException.class,()->notifications.createDocument(i.getId(),"PRE",NotificationService.SENT));
    }
    @Test void incompleteFinalIsRejectedAfterThe72HourStage(){
        var i=incidentService.save(input("Impatto operativo","Isolamento",null,null,null,false),null);
        notifications.createDocument(i.getId(),"PRE",NotificationService.SENT);
        notifications.createDocument(i.getId(),"N72",NotificationService.SENT);
        assertThrows(IllegalArgumentException.class,()->notifications.createDocument(i.getId(),"FINAL",NotificationService.SENT));
    }
}
