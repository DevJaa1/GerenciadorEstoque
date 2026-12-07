package com.estoque.usuario.service;

import com.estoque.usuario.dto.UsuarioUpdateRequest;
import com.estoque.usuario.entity.Usuario;
import com.estoque.usuario.repository.UsuarioRepositorio;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepositorio usuarioRepositorio,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario autenticarUsuario(String senha, String email) {
        Usuario usuarioAuth = usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email ou senha inválidos!"));

        if (!usuarioAuth.isContaAtiva()) {
            throw new RuntimeException("Conta se encontra desativada!");
        }

        boolean senhaValida = passwordEncoder.matches(senha, usuarioAuth.getSenhausuario());
        if (!senhaValida) {
            throw new RuntimeException("Email ou senha inválidos!");
        }

        return usuarioAuth;
    }

    @Transactional
    public Usuario cadastroUsuario(Usuario usucad) {
        if (usuarioRepositorio.existsByNome(usucad.getNome())) {
            throw new RuntimeException("Nome de usuário já cadastrado!");
        }
        if (usuarioRepositorio.existsByEmail(usucad.getEmail())) {
            throw new RuntimeException("Email já cadastrado!");
        }
        if (usuarioRepositorio.existsByLogin(usucad.getLogin())) {
            throw new RuntimeException("Login já cadastrado!");
        }

        if (usucad.getNome() != null) {
            usucad.setNome(usucad.getNome().toUpperCase());
        }

        usucad.setSenhausuario(passwordEncoder.encode(usucad.getSenhausuario()));
        return usuarioRepositorio.save(usucad);
    }

    @Transactional
    public Usuario buscarPorId(Long id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com o ID: " + id));
    }

    @Transactional
    public Usuario buscarUsuarioNome(String nome) {
        return usuarioRepositorio.findByNome(nome)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    @Transactional
    public List<Usuario> listarusuariosregistrados() {
        return usuarioRepositorio.findAll();
    }

    @Transactional
    public Usuario alterarSenha(String senhaAtual, String senhaNova, String email) {
        Usuario usuario = usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if (!usuario.isContaAtiva()) {
            throw new RuntimeException("Não é possível alterar senha de conta desativada!");
        }

        if (!passwordEncoder.matches(senhaAtual, usuario.getSenhausuario())) {
            throw new RuntimeException("Senha atual inválida!");
        }

        if (passwordEncoder.matches(senhaNova, usuario.getSenhausuario())) {
            throw new RuntimeException("Senha nova deve ser diferente da senha atual!");
        }

        usuario.setSenhausuario(passwordEncoder.encode(senhaNova));
        return usuarioRepositorio.save(usuario);
    }

    @Transactional
    public Usuario atualizarCadastro(UsuarioUpdateRequest attUsuario, Long id) {
        Usuario usu = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));

        if (attUsuario.email() != null &&
                !attUsuario.email().equalsIgnoreCase(usu.getEmail())) {
            if (usuarioRepositorio.existsByEmail(attUsuario.email())) {
                throw new IllegalArgumentException("Email já está em uso para outro usuário!");
            }
            usu.setEmail(attUsuario.email());
        }

        if (attUsuario.login() != null &&
                !attUsuario.login().equalsIgnoreCase(usu.getLogin())) {
            if (usuarioRepositorio.existsByLogin(attUsuario.login())) {
                throw new IllegalArgumentException("Este login já está em uso por outro usuário.");
            }
            usu.setLogin(attUsuario.login());
        }

        if (attUsuario.usuario() != null &&
                !attUsuario.usuario().equalsIgnoreCase(usu.getUsuario())) {
            if (usuarioRepositorio.existsByUsuario(attUsuario.usuario())) {
                throw new IllegalArgumentException("Este nome de usuário já está em uso por outro usuário.");
            }
            usu.setUsuario(attUsuario.usuario());
        }

        if (attUsuario.nome() != null && !attUsuario.nome().isBlank()) {
            usu.setNome(attUsuario.nome().toUpperCase());
        }

        if (attUsuario.contaAtiva() != null) {
            usu.setContaAtiva(attUsuario.contaAtiva());
        }

        return usuarioRepositorio.save(usu);
    }
}
