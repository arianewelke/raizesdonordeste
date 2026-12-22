
package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.integration.GatewayTimeoutException;
import com.arianewelke.raizesdonordeste.integration.MockPagamentoGateway;
import com.arianewelke.raizesdonordeste.entity.SimulacaoPagamento;
import com.arianewelke.raizesdonordeste.integration.ResultadoGateway;
import com.arianewelke.raizesdonordeste.integration.SolicitacaoGateway;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MockPagamentoGatewayTest {

    private final MockPagamentoGateway gateway = new MockPagamentoGateway();

    @Test
    void deveAprovarPagamento() {
        SolicitacaoGateway solicitacao = criarSolicitacao(
                SimulacaoPagamento.APROVAR
        );

        ResultadoGateway resultado = gateway.processar(solicitacao);

        assertTrue(resultado.aprovado());
        assertNotNull(resultado.codigoTransacao());
        assertTrue(resultado.codigoTransacao().startsWith("MOCK-"));
        assertEquals("Pagamento aprovado.", resultado.mensagem());
    }

    @Test
    void deveRecusarPagamento() {
        SolicitacaoGateway solicitacao = criarSolicitacao(
                SimulacaoPagamento.RECUSAR
        );

        ResultadoGateway resultado = gateway.processar(solicitacao);

        assertFalse(resultado.aprovado());
        assertNull(resultado.codigoTransacao());
        assertEquals(
                "Pagamento recusado pelo emissor (simulação).",
                resultado.mensagem()
        );
    }

    @Test
    void deveLancarExcecaoQuandoOcorrerTimeout() {
        SolicitacaoGateway solicitacao = criarSolicitacao(
                SimulacaoPagamento.TIMEOUT
        );

        GatewayTimeoutException exception = assertThrows(
                GatewayTimeoutException.class,
                () -> gateway.processar(solicitacao)
        );

        assertEquals(
                "O gateway não respondeu no tempo limite.",
                exception.getMessage()
        );
    }

    @Test
    void deveAprovarPagamentoQuandoSimulacaoForNula() {
        SolicitacaoGateway solicitacao = criarSolicitacao(null);

        ResultadoGateway resultado = gateway.processar(solicitacao);

        assertTrue(resultado.aprovado());
        assertNotNull(resultado.codigoTransacao());
    }

    private SolicitacaoGateway criarSolicitacao(
            SimulacaoPagamento simulacao
    ) {
        return new SolicitacaoGateway(
                1L,
                new BigDecimal("25.00"),
                "chave-teste",
                simulacao
        );
    }
}
