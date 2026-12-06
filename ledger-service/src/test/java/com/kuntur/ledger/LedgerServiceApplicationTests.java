package com.kuntur.ledger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Smoke test: levanta el servicio completo en un puerto real y comprueba que el
 * health check de Actuator responde UP. Es la prueba ejecutable de que el módulo
 * compila, arranca y sirve HTTP (a diferencia de MockMvc, que no abre un puerto).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class LedgerServiceApplicationTests {

    @Autowired
    private RestTestClient client;

    @Test
    void healthDeberiaResponderUp() {
        client.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }
}
