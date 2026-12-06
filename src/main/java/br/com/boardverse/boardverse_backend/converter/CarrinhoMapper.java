package br.com.boardverse.boardverse_backend.converter;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import br.com.boardverse.boardverse_backend.config.ParametrosSistema;
import br.com.boardverse.boardverse_backend.database.model.CarrinhoEntity;
import br.com.boardverse.boardverse_backend.database.model.ItemCarrinhoEntity;
import br.com.boardverse.boardverse_backend.dto.carrinho.CarrinhoResponseDto;
import br.com.boardverse.boardverse_backend.dto.carrinho.ItemCarrinhoResponseDto;

@Component
public class CarrinhoMapper {

    public CarrinhoResponseDto toResponseDto(CarrinhoEntity carrinho) {
        List<ItemCarrinhoResponseDto> itens = carrinho.getItens().stream()
                .sorted(Comparator.comparing(ItemCarrinhoEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toItemDto)
                .toList();

        List<ItemCarrinhoResponseDto> ativos = itens.stream().filter(i -> !i.isExpirado()).toList();
        BigDecimal subtotal = ativos.stream().map(ItemCarrinhoResponseDto::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        int quantidade = ativos.stream().mapToInt(ItemCarrinhoResponseDto::getQuantidade).sum();
        boolean possuiExpirados = itens.stream().anyMatch(ItemCarrinhoResponseDto::isExpirado);

        Long minutosRestantes = null;
        boolean alerta = false;
        if (carrinho.getReservadoAte() != null && !ativos.isEmpty()) {
            minutosRestantes = Math.max(0, Duration.between(LocalDateTime.now(), carrinho.getReservadoAte()).toMinutes());
            alerta = minutosRestantes <= ParametrosSistema.AVISO_EXPIRACAO_CARRINHO_MINUTOS;
        }

        return CarrinhoResponseDto.builder()
                .clienteId(carrinho.getCliente().getId())
                .itens(itens)
                .subtotal(subtotal)
                .quantidadeItens(quantidade)
                .reservadoAte(ativos.isEmpty() ? null : carrinho.getReservadoAte())
                .minutosRestantes(minutosRestantes)
                .alertaExpiracao(alerta)
                .possuiItensExpirados(possuiExpirados)
                .podeFinalizar(!ativos.isEmpty() && !possuiExpirados)
                .build();
    }

    public ItemCarrinhoResponseDto toItemDto(ItemCarrinhoEntity item) {
        BigDecimal preco = item.getProduto().getPreco();
        return ItemCarrinhoResponseDto.builder()
                .itemId(item.getId())
                .produtoId(item.getProduto().getId())
                .tituloProduto(item.getProduto().getTitulo())
                .quantidade(item.getQuantidade())
                .precoUnitario(preco)
                .subtotal(preco.multiply(BigDecimal.valueOf(item.getQuantidade())))
                .expirado(item.isExpirado())
                .build();
    }
}
