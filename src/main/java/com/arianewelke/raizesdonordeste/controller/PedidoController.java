package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.entity.CanalPedido;
import com.arianewelke.raizesdonordeste.entity.StatusPedido;
import com.arianewelke.raizesdonordeste.entity.UsuarioPerfil;
import com.arianewelke.raizesdonordeste.model.dto.PaginaResponse;
import com.arianewelke.raizesdonordeste.model.dto.PedidoCriacaoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PedidoResponse;
import com.arianewelke.raizesdonordeste.model.dto.StatusRequest;
import com.arianewelke.raizesdonordeste.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping
    public PaginaResponse<PedidoResponse> listar(
            @RequestParam(required = false) CanalPedido canalPedido,
            @RequestParam(required = false) StatusPedido status,
            @RequestParam(required = false) Long unidadeId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @AuthenticationPrincipal Jwt jwt) {
        return pedidoService.listar(canalPedido, status, unidadeId,
                Math.max(page, 1), Math.min(Math.max(limit, 1), 100),
                Long.valueOf(jwt.getSubject()), perfilDe(jwt));
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return pedidoService.buscarPorId(id, Long.valueOf(jwt.getSubject()), perfilDe(jwt));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ATENDENTE','COZINHA','GERENTE')")
    public PedidoResponse avancarStatus(@PathVariable Long id,
                                        @Valid @RequestBody StatusRequest request,
                                        @AuthenticationPrincipal Jwt jwt) {
        return pedidoService.avancarStatus(id, request.status(), Long.valueOf(jwt.getSubject()), perfilDe(jwt));
    }

    @PostMapping("/{id}/cancelamento")
    @PreAuthorize("hasAnyRole('CLIENTE','ATENDENTE','GERENTE')")
    public PedidoResponse cancelar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return pedidoService.cancelar(id, Long.valueOf(jwt.getSubject()), perfilDe(jwt));
    }

    private UsuarioPerfil perfilDe(Jwt jwt) {
        return UsuarioPerfil.valueOf(jwt.getClaimAsString("perfil"));
    }
}
