package ma.itsm.incidentdesk.worker;

import ma.itsm.incidentdesk.model.Ticket;
import ma.itsm.incidentdesk.model.dto.SlaAlert;
import ma.itsm.incidentdesk.repository.SlaAlertRepository;
import ma.itsm.incidentdesk.repository.TicketRepository;
import ma.itsm.incidentdesk.service.SlaService;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SlaMonitorWorker implements Runnable, AutoCloseable {

    private final TicketRepository ticketRepository;
    private final SlaAlertRepository slaAlertRepository;
    private final SlaService slaService;

    private final ScheduledExecutorService executor;

    private boolean started = false;

    public SlaMonitorWorker(
            TicketRepository ticketRepository,
            SlaAlertRepository slaAlertRepository,
            SlaService slaService
    ) {
        this.ticketRepository = ticketRepository;
        this.slaAlertRepository = slaAlertRepository;
        this.slaService = slaService;

        this.executor =
                Executors.newSingleThreadScheduledExecutor(task -> {

                    Thread thread = new Thread(task, "sla-monitor");

                    thread.setDaemon(true);

                    return thread;
                });
    }

    public synchronized void start() {

        if (executor.isShutdown()) {
            throw new IllegalStateException(
                    "The monitoring worker has already been stopped"
            );
        }

        if (started) {
            return;
        }

        executor.scheduleWithFixedDelay(
                this,
                0,
                30,
                TimeUnit.SECONDS
        );

        started = true;
    }

    @Override
    public void run() {

        try {
            List<Ticket> tickets =
                    ticketRepository.findActiveTickets();

            Instant now = Instant.now();

            for (Ticket ticket : tickets) {

                if (Thread.currentThread().isInterrupted()) {
                    return;
                }

                try {
                    checkTicket(ticket, now);

                } catch (RuntimeException e) {

                    System.err.println(
                            "Error monitoring ticket "
                                    + ticket.getId()
                                    + ": "
                                    + e.getMessage()
                    );
                }
            }

        } catch (RuntimeException e) {
            System.err.println(
                    "SLA monitoring error: " + e.getMessage()
            );
        }
    }

    private void checkTicket(Ticket ticket, Instant now) {

        SlaAlert.AlertType type;
        String message;

        if (slaService.isOverdue(ticket, now)) {

            type = SlaAlert.AlertType.SLA_EXCEEDED;

            message = "Ticket #" + ticket.getId()
                    + " has exceeded its SLA deadline.";

        } else if (slaService.isAtRisk(ticket, now)) {

            type = SlaAlert.AlertType.SLA_AT_RISK;

            message = "Ticket #" + ticket.getId()
                    + " is approaching its SLA deadline.";

        } else {
            return;
        }

        SlaAlert alert = new SlaAlert(
                null,
                ticket.getId(),
                type,
                now,
                message
        );

        slaAlertRepository.saveIfAbsent(alert);
    }

    public synchronized void stop() {

        executor.shutdownNow();

        started = false;

        try {
            if (!executor.awaitTermination(
                    5, TimeUnit.SECONDS
            )) {
                System.err.println(
                        "SLA monitor did not stop within 5 seconds"
                );
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {
        stop();
    }
}