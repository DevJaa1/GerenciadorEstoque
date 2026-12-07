package com.estoque.movimentacao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MovimentacaoServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovimentacaoServiceApplication.class, args);
    }
}
