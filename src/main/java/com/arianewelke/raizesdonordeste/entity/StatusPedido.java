package com.arianewelke.raizesdonordeste.entity;

public enum StatusPedido {
    AGUARDANDO_PAGAMENTO, CONFIRMADO, EM_PREPARO, PRONTO, RETIRADO, CANCELADO;

    public StatusPedido proximo() {
        return switch (this) {
            case CONFIRMADO -> EM_PREPARO;
            case EM_PREPARO -> PRONTO;
            case PRONTO -> RETIRADO;
            default -> null;
        };
    }

    public boolean podeCancelar() {
        return this == AGUARDANDO_PAGAMENTO || this == CONFIRMADO;
    }
}