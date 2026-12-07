package com.estoque.usuario.service;

import com.estoque.usuario.entity.Usuario;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtServiceTest {

    private static final String SECRET = "GerenciadorEstoqueJwtSecretKeyParaAssinaturaHS256ComMaisDe32Bytes2026";

    @Test
    void deveGerarEValidarTokenComClaimsDoUsuario() {
        JwtService jwtService = new JwtService(SECRET, 3600000L);

        Usuario usuario = new Usuario();
        usuario.setId(42L);
        usuario.setNome("JOÃO SILVA");
        usuario.setLogin("joao.silva");
        usuario.setEmail("joao@exemplo.com");

        String token = jwtService.gerarToken(usuario);
        assertNotNull(token);
        assertFalse(token.isBlank());

        Claims claims = jwtService.extrairClaims(token);
        assertEquals("joao@exemplo.com", claims.getSubject());
        assertEquals(42, ((Number) claims.get("userId")).intValue());
        assertEquals("JOÃO SILVA", claims.get("nome"));
        assertEquals("joao.silva", claims.get("login"));
    }
}
