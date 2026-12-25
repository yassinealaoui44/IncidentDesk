package ma.itsm.incidentdesk.service.test;

import ma.itsm.incidentdesk.model.CriticalIncident;
import ma.itsm.incidentdesk.service.SlaService;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SlaServiceTest {

    private final SlaService slaService = new SlaService();

    @Test
    void testCalculateDeadline() {

        Instant createdAt = Instant.parse("2026-12-25T10:00:00Z");

        Instant expected = Instant.parse("2026-12-25T12:00:00Z");

        Instant actual = slaService.calculateDeadline(
                createdAt, new CriticalIncident()
        );

        assertEquals(expected, actual);
    }
}