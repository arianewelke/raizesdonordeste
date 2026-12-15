package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.model.dto.PagamentoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PagamentoResponse;
import com.arianewelke.raizesdonordeste.service.PagamentoService;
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
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE','ATENDENTE','GERENTE')")
    public ResponseEntity<PagamentoResponse> pagar(@Valid @RequestBody PagamentoRequest request,
                                                   @AuthenticationPrincipal Jwt jwt) {
        PagamentoResponse resposta = pagamentoService.pagar(request, Long.valueOf(jwt.getSubject()));
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }
}
