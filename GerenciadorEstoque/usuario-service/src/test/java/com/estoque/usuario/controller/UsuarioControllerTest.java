package com.estoque.usuario.controller;

import com.estoque.usuario.config.SecurityConfig;
import com.estoque.usuario.entity.Usuario;
import com.estoque.usuario.service.JwtService;
import com.estoque.usuario.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UsuarioController.class)
@Import(SecurityConfig.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void deveRetornarTokenJwtNoLoginValido() throws Exception {
        Usuario user = new Usuario();
        user.setId(1L);
        user.setNome("ADMIN");
        user.setUsuario("admin");
        user.setLogin("admin");
        user.setEmail("admin@exemplo.com");
        user.setContaAtiva(true);

        when(usuarioService.autenticarUsuario("12345678", "admin@exemplo.com")).thenReturn(user);
        when(jwtService.gerarToken(user)).thenReturn("jwt-token-mock");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        mockMvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@exemplo.com\",\"senhausuario\":\"12345678\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-mock"))
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.usuario.email").value("admin@exemplo.com"));
    }

    @Test
    void deveRetornar401QuandoCredenciaisInvalidas() throws Exception {
        when(usuarioService.autenticarUsuario("errada", "admin@exemplo.com"))
                .thenThrow(new RuntimeException("Email ou senha inválidos!"));

        mockMvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@exemplo.com\",\"senhausuario\":\"errada\"}"))
                .andExpect(status().isUnauthorized());
    }
}
