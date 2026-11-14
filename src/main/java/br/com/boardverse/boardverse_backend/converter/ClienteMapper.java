package br.com.boardverse.boardverse_backend.converter;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import br.com.boardverse.boardverse_backend.database.model.CartaoEntity;
import br.com.boardverse.boardverse_backend.database.model.ClienteEntity;
import br.com.boardverse.boardverse_backend.database.model.EnderecoEntity;
import br.com.boardverse.boardverse_backend.database.model.TelefoneEntity;
import br.com.boardverse.boardverse_backend.dto.cartao.CartaoResponseDto;
import br.com.boardverse.boardverse_backend.dto.cliente.ClienteResponseDto;
import br.com.boardverse.boardverse_backend.dto.endereco.EnderecoResponseDto;
import br.com.boardverse.boardverse_backend.dto.telefone.TelefoneResponseDto;

@Component
public class ClienteMapper {

    public ClienteResponseDto toResponseDto(ClienteEntity c) {
        return ClienteResponseDto.builder()
                .id(c.getId())
                .codigo(c.getCodigo())
                .genero(c.getGenero())
                .nome(c.getNome())
                .dataNascimento(c.getDataNascimento())
                .cpf(c.getCpf())
                .email(c.getEmail())
                .ranking(c.getRanking())
                .ativo(c.getAtivo())
                .telefones(c.getTelefones().stream()
                        .sorted(Comparator.comparing(TelefoneEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                        .map(this::toTelefoneDto).toList())
                .enderecos(c.getEnderecos().stream()
                        .sorted(Comparator.comparing(EnderecoEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                        .map(this::toEnderecoDto).toList())
                .cartoes(c.getCartoes().stream()
                        .sorted(Comparator.comparing(CartaoEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                        .map(this::toCartaoDto).toList())
                .build();
    }

    public List<ClienteResponseDto> toResponseDtoList(List<ClienteEntity> list) {
        return list.stream().map(this::toResponseDto).toList();
    }

    public TelefoneResponseDto toTelefoneDto(TelefoneEntity t) {
        return TelefoneResponseDto.builder()
                .id(t.getId()).tipo(t.getTipo()).ddd(t.getDdd()).numero(t.getNumero())
                .build();
    }

    public EnderecoResponseDto toEnderecoDto(EnderecoEntity e) {
        return EnderecoResponseDto.builder()
                .id(e.getId())
                .apelido(e.getApelido())
                .tipoResidencia(e.getTipoResidencia())
                .tipoLogradouro(e.getTipoLogradouro())
                .logradouro(e.getLogradouro())
                .numero(e.getNumero())
                .bairro(e.getBairro())
                .cep(e.getCep())
                .cidade(e.getCidade().getNome())
                .estado(e.getCidade().getEstado())
                .pais(e.getPais())
                .tipoEndereco(e.getTipoEndereco())
                .observacoes(e.getObservacoes())
                .build();
    }

    public CartaoResponseDto toCartaoDto(CartaoEntity c) {
        String numero = c.getNumero();
        String ultimos = numero.length() > 4 ? numero.substring(numero.length() - 4) : numero;
        return CartaoResponseDto.builder()
                .id(c.getId())
                .numeroMascarado("**** **** **** " + ultimos)
                .nomeImpresso(c.getNomeImpresso())
                .validade(c.getValidade())
                .bandeira(c.getBandeira().getNome())
                .preferencial(c.isPreferencial())
                .build();
    }
}
