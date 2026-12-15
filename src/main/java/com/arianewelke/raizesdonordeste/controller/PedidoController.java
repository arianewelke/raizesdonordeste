package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.model.dto.PedidoCriacaoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PedidoResponse;
import com.arianewelke.raizesdonordeste.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE','GERENTE', 'ATENDENTE')")
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoCriacaoRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        PedidoResponse resposta = pedidoService.criar(request, Long.valueOf(jwt.getSubject()));
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }
}
