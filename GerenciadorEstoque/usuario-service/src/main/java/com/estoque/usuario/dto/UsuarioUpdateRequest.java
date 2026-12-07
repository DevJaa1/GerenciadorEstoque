package com.estoque.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateRequest(
        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 a 100 caracteres")
        String nome,

        String usuario,

        String login,

        @Email(message = "E-mail inválido")
        String email,

        Boolean contaAtiva
) {
}
