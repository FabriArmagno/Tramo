package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CorregirEmailRequest(
        @NotBlank @Email @Size(max = 160) String email
) {
}
