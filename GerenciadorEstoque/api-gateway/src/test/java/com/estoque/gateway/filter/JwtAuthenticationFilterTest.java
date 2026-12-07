package com.estoque.gateway.filter;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtAuthenticationFilterTest {

    private static final String SECRET = "GerenciadorEstoqueJwtSecretKeyParaAssinaturaHS256ComMaisDe32Bytes2026";
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);

    @Test
    void devePermitirLoginECadastroEOptionsSemToken() {
        MockServerWebExchange login = MockServerWebExchange.from(MockServerHttpRequest.post("/usuarios/login").build());
        MockServerWebExchange cadastro = MockServerWebExchange.from(MockServerHttpRequest.post("/usuarios").build());
        MockServerWebExchange options = MockServerWebExchange.from(MockServerHttpRequest.options("/produtos").build());

        GatewayFilterChain passChain = ex -> Mono.empty();
        filter.filter(login, passChain).block();
        filter.filter(cadastro, passChain).block();
        filter.filter(options, passChain).block();

        // Nenhuma das rotas públicas deve devolver 401
        assertEquals(null, login.getResponse().getStatusCode());
        assertEquals(null, cadastro.getResponse().getStatusCode());
        assertEquals(null, options.getResponse().getStatusCode());
    }

    @Test
    void deveBloquearRotaProtegidaSemTokenOuComTokenInvalido() {
        MockServerWebExchange semToken = MockServerWebExchange.from(MockServerHttpRequest.get("/produtos").build());
        MockServerWebExchange tokenInvalido = MockServerWebExchange.from(
                MockServerHttpRequest.get("/produtos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-invalido")
                        .build()
        );

        GatewayFilterChain chain = ex -> Mono.empty();
        filter.filter(semToken, chain).block();
        filter.filter(tokenInvalido, chain).block();

        assertEquals(HttpStatus.UNAUTHORIZED, semToken.getResponse().getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, tokenInvalido.getResponse().getStatusCode());
    }

    @Test
    void devePermitirRotaProtegidaComTokenValidoEPropagarHeaders() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String jwt = Jwts.builder()
                .subject("joao@exemplo.com")
                .claim("userId", 7L)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(key)
                .compact();

        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/produtos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                        .build()
        );
        AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            forwarded.set(ex);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertNotNull(forwarded.get());
        assertEquals("joao@exemplo.com", forwarded.get().getRequest().getHeaders().getFirst("X-User-Email"));
        assertEquals("7", forwarded.get().getRequest().getHeaders().getFirst("X-User-Id"));
    }
}
