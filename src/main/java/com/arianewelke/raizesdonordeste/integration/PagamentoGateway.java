package com.arianewelke.raizesdonordeste.integration;

public interface PagamentoGateway {
    ResultadoGateway processar(SolicitacaoGateway solicitacao);
}
