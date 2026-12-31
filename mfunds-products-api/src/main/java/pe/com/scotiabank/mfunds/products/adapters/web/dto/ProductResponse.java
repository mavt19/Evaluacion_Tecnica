package pe.com.scotiabank.mfunds.products.adapters.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
    Integer id,
    String code,
    String name,
    String description,
    BigDecimal price,
    String category,
    @JsonProperty("reg_date") Instant regDate,
    @JsonProperty("mod_date") Instant modDate,
    Boolean state) {}

