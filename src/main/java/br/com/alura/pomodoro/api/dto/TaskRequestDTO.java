package br.com.alura.pomodoro.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequestDTO(

        @NotBlank(message = "O titulo é obrigatorio")
        @Size(min = 3, max = 100, message = "O titulo deve ter entre 3 e 100 caracteres")
        String title,

        Boolean completed
) {
}
