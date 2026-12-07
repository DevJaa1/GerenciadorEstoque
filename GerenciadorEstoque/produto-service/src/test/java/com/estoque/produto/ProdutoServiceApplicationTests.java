package com.estoque.produto;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:produto_test_db;DB_CLOSE_DELAY=-1"
})
class ProdutoServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
