package it.universita.pw.nis2.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record IncidentInput(
    @NotBlank String incidentCode,
    @NotNull LocalDateTime occurredAt,
    @NotNull LocalDateTime detectedAt,
    @NotNull Long affectedServiceId,
    @NotBlank String contactRole,
    @NotBlank String description,
    @NotNull @Min(0) Integer usersImpacted,
    @NotNull @Min(0) Integer observedOutageMinutes,
    boolean confirmedDisclosure,
    boolean confirmedIntegrityLoss,
    boolean potentialExfiltration,
    @NotBlank String currentClassification,
    String impactDescription,
    String mitigationActions,
    String rootCause,
    String recoveryActions,
    String crossBorderImpact,
    java.util.List<String> tcAcnTags
) {}
