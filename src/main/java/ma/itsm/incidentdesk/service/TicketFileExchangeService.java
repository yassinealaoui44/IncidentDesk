package ma.itsm.incidentdesk.service;

import ma.itsm.incidentdesk.model.*;
import ma.itsm.incidentdesk.model.dto.TicketImportRow;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

public class TicketFileExchangeService {

    private final IncidentService incidentService;

    public TicketFileExchangeService(
            IncidentService incidentService
    ) {
        this.incidentService = incidentService;
    }

    public record ImportResult(
            int importedCount,
            List<String> errors
    ) {
        public ImportResult {
            errors = List.copyOf(errors);
        }
    }

    public ImportResult importTickets(Path file) throws IOException {

        int importedCount = 0;
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader =
                     Files.newBufferedReader(
                             file,
                             StandardCharsets.UTF_8
                     )) {

            String header = reader.readLine();

            if (header == null) {
                errors.add("The CSV file is empty");
                return new ImportResult(0, errors);
            }

            if (header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }

            List<String> columns;

            try {
                columns = parseCsvLine(header);
            } catch (IllegalArgumentException e) {
                errors.add("Invalid CSV header: " + e.getMessage());
                return new ImportResult(0, errors);
            }

            if (columns.size() < 3
                    || !columns.get(0).equalsIgnoreCase("title")
                    || !columns.get(1).equalsIgnoreCase("description")
                    || !columns.get(2).equalsIgnoreCase("kind")) {

                errors.add(
                        "CSV must start with title,description,kind"
                );

                return new ImportResult(0, errors);
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                try {
                    List<String> values = parseCsvLine(line);

                    if (values.size() != columns.size()) {
                        throw new IllegalArgumentException(
                                "Incorrect number of columns"
                        );
                    }

                    TicketImportRow row = new TicketImportRow(
                            lineNumber,
                            values.get(0),
                            values.get(1),
                            values.get(2)
                    );

                    TicketKind kind = parseKind(row.kind());

                    incidentService.createTicket(
                            row.title(),
                            row.description(),
                            kind
                    );

                    importedCount++;

                } catch (IllegalArgumentException e) {

                    errors.add(
                            "Line " + lineNumber + ": " + e.getMessage()
                    );
                }
            }
        }

        return new ImportResult(importedCount, errors);
    }

    public int exportTickets(Path file) throws IOException {

        List<Ticket> tickets =
                incidentService.findAllTickets();

        try (BufferedWriter writer =
                     Files.newBufferedWriter(
                             file,
                             StandardCharsets.UTF_8
                     )) {

            writer.write(
                    "title,description,kind,id,status,priority," +
                            "createdAt,deadline,resolvedAt,technicianId"
            );

            writer.newLine();

            for (Ticket ticket : tickets) {

                writeCsvRow(
                        writer,
                        ticket.getTitle(),
                        ticket.getDescription(),
                        kindCode(ticket.getKind()),
                        valueOrEmpty(ticket.getId()),
                        ticket.getStatus().name(),
                        ticket.getPriority().name(),
                        valueOrEmpty(ticket.getCreatedAt()),
                        valueOrEmpty(ticket.getDeadline()),
                        valueOrEmpty(ticket.getResolvedAt()),
                        ticket.getTechnician() == null
                                ? ""
                                : valueOrEmpty(
                                ticket.getTechnician().getId()
                        )
                );
            }
        }

        return tickets.size();
    }

    private TicketKind parseKind(String kind) {

        return switch (kind.trim().toUpperCase(Locale.ROOT)) {

            case "CRITICAL_INCIDENT" ->
                    new CriticalIncident();

            case "SERVICE_REQUEST" ->
                    new ServiceRequest();

            case "SCHEDULED_MAINTENANCE" ->
                    new ScheduledMaintenance();

            default ->
                    throw new IllegalArgumentException(
                            "Unknown ticket kind: " + kind
                    );
        };
    }

    private String kindCode(TicketKind kind) {

        if (kind instanceof CriticalIncident) {
            return "CRITICAL_INCIDENT";
        }

        if (kind instanceof ServiceRequest) {
            return "SERVICE_REQUEST";
        }

        if (kind instanceof ScheduledMaintenance) {
            return "SCHEDULED_MAINTENANCE";
        }

        throw new IllegalArgumentException("Unknown ticket kind");
    }

    private List<String> parseCsvLine(String line) {

        List<String> values = new ArrayList<>();

        StringBuilder field = new StringBuilder();

        boolean quoted = false;
        boolean closedQuote = false;

        for (int i = 0; i < line.length(); i++) {

            char c = line.charAt(i);

            if (quoted) {

                if (c == '"') {

                    if (i + 1 < line.length()
                            && line.charAt(i + 1) == '"') {

                        field.append('"');
                        i++;

                    } else {
                        quoted = false;
                        closedQuote = true;
                    }

                } else {
                    field.append(c);
                }

            } else if (c == ',') {

                values.add(field.toString());
                field.setLength(0);
                closedQuote = false;

            } else if (closedQuote) {

                throw new IllegalArgumentException(
                        "Unexpected character after closing quote"
                );

            } else if (c == '"') {

                if (field.length() != 0) {
                    throw new IllegalArgumentException(
                            "Invalid quotation mark"
                    );
                }

                quoted = true;

            } else {
                field.append(c);
            }
        }

        if (quoted) {
            throw new IllegalArgumentException(
                    "Unclosed quotation mark"
            );
        }

        values.add(field.toString());

        return values;
    }

    private void writeCsvRow(
            BufferedWriter writer,
            String... values
    ) throws IOException {

        StringJoiner row = new StringJoiner(",");

        for (String value : values) {
            row.add(escapeCsv(value));
        }

        writer.write(row.toString());
        writer.newLine();
    }

    private String escapeCsv(String value) {

        if (value == null) {
            return "\"\"";
        }

        String singleLine = value
                .replace("\r\n", " ")
                .replace('\r', ' ')
                .replace('\n', ' ');

        return "\"" + singleLine.replace("\"", "\"\"") + "\"";
    }

    private String valueOrEmpty(Object value) {
        return value == null ? "" : value.toString();
    }
}