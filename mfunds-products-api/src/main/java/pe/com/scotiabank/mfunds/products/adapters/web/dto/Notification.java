package pe.com.scotiabank.mfunds.products.adapters.web.dto;

import java.time.Instant;
import lombok.Builder;

@Builder
public record Notification(
    String code,
    String message,
    String description,
    String category,
    String severity,
    String uuid,
    Instant timestamp) {}

