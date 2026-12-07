package com.estoque.usuario.controller;

import com.estoque.usuario.dto.LoginRequest;
import com.estoque.usuario.dto.LoginResponse;
import com.estoque.usuario.dto.UsuarioUpdateRequest;
import com.estoque.usuario.entity.Usuario;
import com.estoque.usuario.service.JwtService;
import com.estoque.usuario.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuService;
    private final JwtService jwtService;

    public UsuarioController(UsuarioService usuarioService, JwtService jwtService) {
        this.usuService = usuarioService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listaResponseEntity() {
        return ResponseEntity.ok(usuService.listarusuariosregistrados());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuService.buscarPorId(id));
    }

    @GetMapping("/buscar")
    public ResponseEntity<Usuario> buscarUsuarioPorNome(@RequestParam String nome) {
        return ResponseEntity.ok(usuService.buscarUsuarioNome(nome));
    }

    @PostMapping
    public ResponseEntity<?> cadastrarUsuario(@Valid @RequestBody Usuario usuarionovo) {
        try {
            Usuario usunovo = usuService.cadastroUsuario(usuarionovo);
            return ResponseEntity.status(HttpStatus.CREATED).body(usunovo);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUsuario(@Valid @RequestBody LoginRequest usuLogin) {
        try {
            Usuario usuarioAutenticado = usuService.autenticarUsuario(
                    usuLogin.senhausuario(),
                    usuLogin.email()
            );
            String token = jwtService.gerarToken(usuarioAutenticado);
            return ResponseEntity.ok(
                    LoginResponse.from(token, jwtService.getExpirationSeconds(), usuarioAutenticado)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("E-mail inválido ou senha incorreta");
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> atualizarCadastro(
            @Valid @RequestBody UsuarioUpdateRequest usuarioatt,
            @PathVariable Long id) {
        return ResponseEntity.ok(usuService.atualizarCadastro(usuarioatt, id));
    }
}
