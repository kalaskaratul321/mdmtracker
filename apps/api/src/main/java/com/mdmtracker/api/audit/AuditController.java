package com.mdmtracker.api.audit;

import com.mdmtracker.api.security.MdmPrincipal;
import com.mdmtracker.api.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit")
@Tag(name = "Audit")
@PreAuthorize(Roles.READ)
public class AuditController {

    private final AuditService audit;

    public AuditController(AuditService audit) {
        this.audit = audit;
    }

    @GetMapping
    @Operation(operationId = "listAuditEvents", summary = "Newest first, cursor-paginated")
    public AuditPage list(@AuthenticationPrincipal MdmPrincipal me,
                          @RequestParam(required = false) String q,
                          @RequestParam(required = false) String cursor,
                          @RequestParam(defaultValue = "50") int limit) {
        return audit.list(me, q, cursor, limit);
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    @Operation(operationId = "exportAuditCsv", summary = "CSV export (audited)",
            responses = @ApiResponse(responseCode = "200",
                    content = @Content(mediaType = "text/csv", schema = @Schema(type = "string"))))
    public ResponseEntity<byte[]> export(@AuthenticationPrincipal MdmPrincipal me,
                                         @RequestParam(required = false) String q) {
        byte[] body = toCsv(audit.export(me, q)).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("admin-audit.csv").build().toString())
                .body(body);
    }

    static String toCsv(List<AuditEventDto> rows) {
        var sb = new StringBuilder("﻿");
        line(sb, List.of("Actor", "Action", "Target", "Outcome", "Correlation", "UTC timestamp"));
        for (AuditEventDto e : rows) {
            line(sb, List.of(e.actor(), e.action(), Objects.toString(e.target(), ""), e.outcome(),
                    Objects.toString(e.correlation(), ""), DateTimeFormatter.ISO_INSTANT.format(e.created())));
        }
        return sb.toString();
    }

    private static void line(StringBuilder sb, List<String> cells) {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(cell(cells.get(i)));
        }
        sb.append("\r\n");
    }

    /** Quotes every cell and neutralises spreadsheet formulas (CSV injection). */
    static String cell(String value) {
        String text = value == null ? "" : value;
        if (!text.isEmpty() && "=+-@\t\r".indexOf(text.charAt(0)) >= 0) {
            text = "'" + text;
        }
        return '"' + text.replace("\"", "\"\"") + '"';
    }
}
