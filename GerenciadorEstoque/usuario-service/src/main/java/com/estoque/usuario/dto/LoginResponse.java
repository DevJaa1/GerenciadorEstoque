package com.estoque.usuario.dto;

import com.estoque.usuario.entity.Usuario;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEmSegundos,
        UsuarioResumo usuario
) {
    public record UsuarioResumo(
            Long id,
            String nome,
            String usuario,
            String login,
            String email,
            boolean contaAtiva
    ) {
    }

    public static LoginResponse from(String token, long expiraEmSegundos, Usuario u) {
        return new LoginResponse(
                token,
                "Bearer",
                expiraEmSegundos,
                new UsuarioResumo(
                        u.getId(),
                        u.getNome(),
                        u.getUsuario(),
                        u.getLogin(),
                        u.getEmail(),
                        u.isContaAtiva()
                )
        );
    }
}
