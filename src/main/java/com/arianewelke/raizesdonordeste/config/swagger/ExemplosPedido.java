package com.arianewelke.raizesdonordeste.config.swagger;

public final class ExemplosPedido {

    private ExemplosPedido() {
    }

    public static final String CANCELADO = """
            {"pedidoId":1,"status":"CANCELADO","canalPedido":"APP","unidadeId":1,"total":25.00,"criadoEm":"2026-12-17T12:00:00","expiraEm":"2026-12-17T12:15:00","itens":[{"produtoId":1,"produto":"Tapioca de queijo coalho","quantidade":2,"precoUnitario":12.50}]}
            """;

    public static final String EM_PREPARO = """
            {"pedidoId":1,"status":"EM_PREPARO","canalPedido":"APP","unidadeId":1,"total":25.00,"criadoEm":"2026-12-17T12:00:00","expiraEm":"2026-12-17T12:15:00","itens":[{"produtoId":1,"produto":"Tapioca de queijo coalho","quantidade":2,"precoUnitario":12.50}]}
            """;
}