package it.universita.pw.nis2.dto;
import jakarta.validation.constraints.NotBlank;
public record ReclassificationInput(@NotBlank String newCode, @NotBlank String reason) {}
