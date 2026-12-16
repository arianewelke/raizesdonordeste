package com.arianewelke.raizesdonordeste.service;

import com.arianewelke.raizesdonordeste.entity.Estoque;
import com.arianewelke.raizesdonordeste.entity.Produto;
import com.arianewelke.raizesdonordeste.entity.TipoMovimentacao;
import com.arianewelke.raizesdonordeste.exception.ApiException;
import com.arianewelke.raizesdonordeste.model.dto.AjusteEstoqueRequest;
import com.arianewelke.raizesdonordeste.model.dto.EstoqueResponse;
import com.arianewelke.raizesdonordeste.repository.EstoqueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;
    private final AuditoriaService auditoriaService;

    @Transactional
    public EstoqueResponse ajustar(Long unidadeId, Long produtoId, AjusteEstoqueRequest request, Long usuarioId) {
        Estoque estoque = estoqueRepository.findParaReserva(unidadeId, List.of(produtoId)).stream()
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "RECURSO_NAO_ENCONTRADO",
                        "Estoque deste produto nesta unidade não encontrado."));

        int saldoAntes = estoque.getSaldoFisico();
        int novoSaldo = request.tipo() == TipoMovimentacao.ENTRADA
                ? saldoAntes + request.quantidade()
                : saldoAntes - request.quantidade();

        if (novoSaldo < estoque.getReservado()) {
            throw new ApiException(HttpStatus.CONFLICT, "ESTOQUE_INSUFICIENTE",
                    "A saída deixaria o saldo abaixo da quantidade reservada (" + estoque.getReservado() + ").");
        }

        estoque.setSaldoFisico(novoSaldo);
        auditoriaService.registrar(usuarioId, "AJUSTE_ESTOQUE", "ESTOQUE", estoque.getEstoqueId(),
                "saldoFisico=" + saldoAntes,
                "saldoFisico=" + novoSaldo + ", tipo=" + request.tipo() + ", motivo=" + request.motivo());

        Produto produto = estoque.getProduto();
        return new EstoqueResponse(produto.getProdutoId(), produto.getNome(), estoque.getSaldoFisico(),
                estoque.getReservado(), estoque.getSaldoFisico() - estoque.getReservado(),
                estoque.isOfertadoNaUnidade());
    }
}
