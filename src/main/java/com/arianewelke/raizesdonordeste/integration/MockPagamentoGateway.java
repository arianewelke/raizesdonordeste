package com.arianewelke.raizesdonordeste.integration;

import com.arianewelke.raizesdonordeste.entity.SimulacaoPagamento;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MockPagamentoGateway implements PagamentoGateway {

    @Override
    public ResultadoGateway processar(SolicitacaoGateway solicitacao) {
        SimulacaoPagamento cenario = solicitacao.simulacao() == null
                ? SimulacaoPagamento.APROVAR : solicitacao.simulacao();

        return switch (cenario) {
            case APROVAR -> new ResultadoGateway(true, "MOCK-" + UUID.randomUUID(), "Pagamento aprovado.");
            case RECUSAR -> new ResultadoGateway(false, null, "Pagamento recusado pelo emissor (simulação).");
            case TIMEOUT -> throw new GatewayTimeoutException("O gateway não respondeu no tempo limite.");
        };
    }
}
