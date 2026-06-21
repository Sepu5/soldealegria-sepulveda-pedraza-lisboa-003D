package com.soldealegria.personal_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO simple para representar los datos del evento que traemos de evento-service
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventoDTO {
    private Long idEvento;
    private String estadoEvento;
}
