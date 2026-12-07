package com.estoque.usuario.service;

import com.estoque.usuario.dto.UsuarioUpdateRequest;
import com.estoque.usuario.entity.Usuario;
import com.estoque.usuario.repository.UsuarioRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    private PasswordEncoder passwordEncoder;
    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        usuarioService = new UsuarioService(usuarioRepositorio, passwordEncoder);
    }

    @Test
    void deveCadastrarUsuarioComSenhaCriptografadaENomeEmMaiusculo() {
        Usuario novo = new Usuario();
        novo.setNome("Maria Souza");
        novo.setUsuario("mariasouza");
        novo.setLogin("maria");
        novo.setEmail("maria@exemplo.com");
        novo.setSenhausuario("senha1234");
        novo.setContaAtiva(true);

        when(usuarioRepositorio.existsByNome("Maria Souza")).thenReturn(false);
        when(usuarioRepositorio.existsByEmail("maria@exemplo.com")).thenReturn(false);
        when(usuarioRepositorio.existsByLogin("maria")).thenReturn(false);
        when(usuarioRepositorio.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario salvo = usuarioService.cadastroUsuario(novo);

        assertEquals("MARIA SOUZA", salvo.getNome());
        assertNotEquals("senha1234", salvo.getSenhausuario());
    }

    @Test
    void deveAutenticarUsuarioAtivoERejeitarContaDesativada() {
        Usuario ativo = new Usuario();
        ativo.setId(1L);
        ativo.setEmail("ana@exemplo.com");
        ativo.setSenhausuario(passwordEncoder.encode("segredo123"));
        ativo.setContaAtiva(true);

        when(usuarioRepositorio.findByEmail("ana@exemplo.com")).thenReturn(Optional.of(ativo));

        Usuario autenticado = usuarioService.autenticarUsuario("segredo123", "ana@exemplo.com");
        assertEquals(1L, autenticado.getId());

        ativo.setContaAtiva(false);
        assertThrows(RuntimeException.class, () -> usuarioService.autenticarUsuario("segredo123", "ana@exemplo.com"));
    }

    @Test
    void deveAtualizarCadastroSemAlterarSenha() {
        Usuario existente = new Usuario();
        existente.setId(5L);
        existente.setNome("CARLOS");
        existente.setUsuario("carlos");
        existente.setLogin("carlos.login");
        existente.setEmail("carlos@exemplo.com");
        existente.setContaAtiva(true);

        when(usuarioRepositorio.findById(5L)).thenReturn(Optional.of(existente));
        when(usuarioRepositorio.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioUpdateRequest req = new UsuarioUpdateRequest("Carlos Silva", null, null, null, false);
        Usuario atualizado = usuarioService.atualizarCadastro(req, 5L);

        assertEquals("CARLOS SILVA", atualizado.getNome());
        assertFalse(atualizado.isContaAtiva());
    }
}
