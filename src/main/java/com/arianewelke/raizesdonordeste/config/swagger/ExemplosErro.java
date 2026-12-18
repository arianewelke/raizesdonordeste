package com.arianewelke.raizesdonordeste.config.swagger;

public class ExemplosErro {
    public static final String NAO_AUTENTICADO = """
            {"error":"NAO_AUTENTICADO","message":"Token ausente, inválido ou expirado.","details":[],"timestamp":"2026-12-16T14:30:00Z","path":"/recurso"}
            """;

    public static final String ACESSO_NEGADO = """
            {"error":"ACESSO_NEGADO","message":"Você não tem permissão para executar esta ação.","details":[],"timestamp":"2026-12-16T14:30:00Z","path":"/recurso"}
            """;

    public static final String NAO_ENCONTRADO = """
            {"error":"RECURSO_NAO_ENCONTRADO","message":"Recurso não encontrado.","details":[],"timestamp":"2026-12-16T14:30:00Z","path":"/recurso/1"}
            """;

    public static final String VALIDACAO = """
            {"error":"VALIDACAO_INVALIDA","message":"Há campos inválidos na requisição.","details":[{"field":"quantidade","issue":"A quantidade deve ser maior que zero."}],"timestamp":"2026-12-16T14:30:00Z","path":"/recurso"}
            """;

    public static final String ESTOQUE_INSUFICIENTE = """
            {"error":"ESTOQUE_INSUFICIENTE","message":"Não há quantidade suficiente para um ou mais itens.","details":[{"field":"itens","issue":"Tapioca de queijo coalho: disponível 1"}],"timestamp":"2026-12-16T14:30:00Z","path":"/pedidos"}
            """;

    public static final String TRANSICAO_INVALIDA = """
            {"error":"TRANSICAO_INVALIDA","message":"Transição inválida: de CONFIRMADO para PRONTO.","details":[],"timestamp":"2026-12-16T14:30:00Z","path":"/pedidos/1/status"}
            """;

    public static final String PAGAMENTO_JA_REALIZADO = """
            {"error":"PAGAMENTO_JA_REALIZADO","message":"Este pedido já foi pago.","details":[],"timestamp":"2026-12-16T14:30:00Z","path":"/pagamentos"}
            """;

    public static final String CONFLITO = """
        {"error":"CONFLITO_RECURSO","message":"O recurso não pôde ser processado devido a um conflito com seu estado atual.","details":[{"field":"codigo","issue":"Já existe um registro cadastrado com este identificador."}],"timestamp":"2026-12-16T14:30:00Z","path":"/recurso"}
        """;

}
