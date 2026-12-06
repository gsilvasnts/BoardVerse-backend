package br.com.boardverse.boardverse_backend.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.converter.ClienteMapper;
import br.com.boardverse.boardverse_backend.database.enums.TipoEnderecoEnum;
import br.com.boardverse.boardverse_backend.database.model.*;
import br.com.boardverse.boardverse_backend.database.repository.BandeiraCartaoRepository;
import br.com.boardverse.boardverse_backend.database.repository.CidadeRepository;
import br.com.boardverse.boardverse_backend.database.repository.ClienteRepository;
import br.com.boardverse.boardverse_backend.dto.cartao.CartaoRequestDto;
import br.com.boardverse.boardverse_backend.dto.cartao.CartaoResponseDto;
import br.com.boardverse.boardverse_backend.dto.cliente.AlterarSenhaRequestDto;
import br.com.boardverse.boardverse_backend.dto.cliente.ClienteRequestDto;
import br.com.boardverse.boardverse_backend.dto.cliente.ClienteResponseDto;
import br.com.boardverse.boardverse_backend.dto.cliente.ClienteUpdateRequestDto;
import br.com.boardverse.boardverse_backend.dto.endereco.EnderecoRequestDto;
import br.com.boardverse.boardverse_backend.dto.endereco.EnderecoResponseDto;
import br.com.boardverse.boardverse_backend.dto.telefone.TelefoneRequestDto;
import br.com.boardverse.boardverse_backend.dto.telefone.TelefoneResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final CidadeRepository cidadeRepository;
    private final BandeiraCartaoRepository bandeiraCartaoRepository;
    private final ClienteMapper clienteMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ClienteResponseDto cadastrarCliente(ClienteRequestDto dto) {
        if (!dto.getSenha().equals(dto.getConfirmarSenha())) {
            throw new BadRequestException("A senha e a confirmação de senha não conferem");
        }
        if (clienteRepository.existsByCpf(dto.getCpf())) {
            throw new BadRequestException("CPF já cadastrado");
        }
        if (clienteRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("E-mail já cadastrado");
        }

        ClienteEntity cliente = ClienteEntity.builder()
                .genero(dto.getGenero())
                .nome(dto.getNome())
                .cpf(dto.getCpf())
                .dataNascimento(dto.getDataNascimento())
                .email(dto.getEmail())
                .senha(passwordEncoder.encode(dto.getSenha()))
                .ativo(true)
                .build();

        dto.getTelefones().forEach(t -> cliente.getTelefones().add(montarTelefone(cliente, t)));
        dto.getEnderecos().forEach(e -> cliente.getEnderecos().add(montarEndereco(cliente, e)));
        validarEnderecos(cliente.getEnderecos());

        if (dto.getCartoes() != null) {
            dto.getCartoes().forEach(c -> cliente.getCartoes().add(montarCartao(cliente, c)));
            normalizarCartaoPreferencial(cliente);
        }

        return clienteMapper.toResponseDto(clienteRepository.save(cliente));
    }

    @Transactional(readOnly = true)
    public ClienteResponseDto buscarPorId(Integer clienteId) {
        return clienteMapper.toResponseDto(buscarEntidadePorId(clienteId));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDto> listar(Integer id, String nome, String cpf, String email, Boolean ativo) {
        Specification<ClienteEntity> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> p = new ArrayList<>();
            if (id != null)
                p.add(cb.equal(root.get("id"), id));
            if (nome != null && !nome.isBlank())
                p.add(cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"));
            if (cpf != null && !cpf.isBlank())
                p.add(cb.equal(root.get("cpf"), cpf));
            if (email != null && !email.isBlank())
                p.add(cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%"));
            if (ativo != null)
                p.add(cb.equal(root.get("ativo"), ativo));
            return cb.and(p.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return clienteMapper.toResponseDtoList(clienteRepository.findAll(spec));
    }

    @Transactional
    public void atualizar(Integer clienteId, ClienteUpdateRequestDto dto) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);

        if (clienteRepository.existsByCpfAndIdNot(dto.getCpf(), clienteId)) {
            throw new BadRequestException("CPF já cadastrado");
        }
        if (clienteRepository.existsByEmailAndIdNot(dto.getEmail(), clienteId)) {
            throw new BadRequestException("E-mail já cadastrado");
        }

        cliente.setNome(dto.getNome());
        cliente.setGenero(dto.getGenero());
        cliente.setDataNascimento(dto.getDataNascimento());
        cliente.setCpf(dto.getCpf());
        cliente.setEmail(dto.getEmail());
        clienteRepository.save(cliente);
    }

    @Transactional
    public void inativar(Integer clienteId) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        cliente.setAtivo(false);
        clienteRepository.save(cliente);
    }

    @Transactional
    public void alterarSenha(Integer clienteId, AlterarSenhaRequestDto dto) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        if (!passwordEncoder.matches(dto.getSenhaAtual(), cliente.getSenha())) {
            throw new BadRequestException("A senha atual está incorreta");
        }
        if (!dto.getNovaSenha().equals(dto.getConfirmarNovaSenha())) {
            throw new BadRequestException("A nova senha e a confirmação não conferem");
        }
        cliente.setSenha(passwordEncoder.encode(dto.getNovaSenha()));
        clienteRepository.save(cliente);
    }

    @Transactional
    public TelefoneResponseDto adicionarTelefone(Integer clienteId, TelefoneRequestDto dto) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        TelefoneEntity telefone = montarTelefone(cliente, dto);
        cliente.getTelefones().add(telefone);
        clienteRepository.flush();
        return clienteMapper.toTelefoneDto(telefone);
    }

    @Transactional
    public TelefoneResponseDto atualizarTelefone(Integer clienteId, Integer telefoneId, TelefoneRequestDto dto) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        TelefoneEntity telefone = cliente.getTelefones().stream()
                .filter(t -> t.getId().equals(telefoneId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Telefone não encontrado"));
        telefone.setTipo(dto.getTipo());
        telefone.setDdd(dto.getDdd());
        telefone.setNumero(dto.getNumero());
        clienteRepository.save(cliente);
        return clienteMapper.toTelefoneDto(telefone);
    }

    @Transactional
    public void removerTelefone(Integer clienteId, Integer telefoneId) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        TelefoneEntity telefone = cliente.getTelefones().stream()
                .filter(t -> t.getId().equals(telefoneId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Telefone não encontrado"));
        if (cliente.getTelefones().size() == 1) {
            throw new BadRequestException("O cliente deve possuir ao menos um telefone");
        }
        cliente.getTelefones().remove(telefone);
        clienteRepository.save(cliente);
    }

    @Transactional(readOnly = true)
    public List<EnderecoResponseDto> listarEnderecos(Integer clienteId) {
        return buscarEntidadePorId(clienteId).getEnderecos().stream().map(clienteMapper::toEnderecoDto).toList();
    }

    @Transactional
    public EnderecoResponseDto adicionarEndereco(Integer clienteId, EnderecoRequestDto dto) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        EnderecoEntity endereco = montarEndereco(cliente, dto);
        cliente.getEnderecos().add(endereco);
        clienteRepository.flush();
        return clienteMapper.toEnderecoDto(endereco);
    }

    @Transactional
    public EnderecoResponseDto atualizarEndereco(Integer clienteId, Integer enderecoId, EnderecoRequestDto dto) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        EnderecoEntity endereco = buscarEndereco(cliente, enderecoId);

        EnderecoEntity atualizado = montarEndereco(cliente, dto);
        endereco.setApelido(atualizado.getApelido());
        endereco.setTipoResidencia(atualizado.getTipoResidencia());
        endereco.setTipoLogradouro(atualizado.getTipoLogradouro());
        endereco.setLogradouro(atualizado.getLogradouro());
        endereco.setNumero(atualizado.getNumero());
        endereco.setBairro(atualizado.getBairro());
        endereco.setCep(atualizado.getCep());
        endereco.setCidade(atualizado.getCidade());
        endereco.setPais(atualizado.getPais());
        endereco.setTipoEndereco(atualizado.getTipoEndereco());
        endereco.setObservacoes(atualizado.getObservacoes());

        validarEnderecos(cliente.getEnderecos());
        clienteRepository.save(cliente);
        return clienteMapper.toEnderecoDto(endereco);
    }

    @Transactional
    public void removerEndereco(Integer clienteId, Integer enderecoId) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        EnderecoEntity endereco = buscarEndereco(cliente, enderecoId);
        cliente.getEnderecos().remove(endereco);
        try {
            validarEnderecos(cliente.getEnderecos());
        } catch (BadRequestException ex) {
            cliente.getEnderecos().add(endereco);
            throw ex;
        }
        clienteRepository.save(cliente);
    }

    @Transactional(readOnly = true)
    public List<CartaoResponseDto> listarCartoes(Integer clienteId) {
        return buscarEntidadePorId(clienteId).getCartoes().stream().map(clienteMapper::toCartaoDto).toList();
    }

    @Transactional
    public CartaoResponseDto adicionarCartao(Integer clienteId, CartaoRequestDto dto) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        CartaoEntity cartao = montarCartao(cliente, dto);
        if (cliente.getCartoes().isEmpty()) {
            cartao.setPreferencial(true);
        } else if (cartao.isPreferencial()) {
            cliente.getCartoes().forEach(c -> c.setPreferencial(false));
        }
        cliente.getCartoes().add(cartao);
        clienteRepository.flush();
        return clienteMapper.toCartaoDto(cartao);
    }

    @Transactional
    public CartaoResponseDto atualizarCartao(Integer clienteId, Integer cartaoId, CartaoRequestDto dto) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        CartaoEntity cartao = buscarCartao(cliente, cartaoId);
        CartaoEntity novo = montarCartao(cliente, dto);
        cartao.setNumero(novo.getNumero());
        cartao.setNomeImpresso(novo.getNomeImpresso());
        cartao.setValidade(novo.getValidade());
        cartao.setBandeira(novo.getBandeira());
        if (Boolean.TRUE.equals(dto.getPreferencial())) {
            definirPreferencial(cliente, cartao);
        }
        clienteRepository.save(cliente);
        return clienteMapper.toCartaoDto(cartao);
    }

    @Transactional
    public void definirCartaoPreferencial(Integer clienteId, Integer cartaoId) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        definirPreferencial(cliente, buscarCartao(cliente, cartaoId));
        clienteRepository.save(cliente);
    }

    @Transactional
    public void removerCartao(Integer clienteId, Integer cartaoId) {
        ClienteEntity cliente = buscarEntidadePorId(clienteId);
        CartaoEntity cartao = buscarCartao(cliente, cartaoId);
        cliente.getCartoes().remove(cartao);
        if (cartao.isPreferencial() && !cliente.getCartoes().isEmpty()) {
            cliente.getCartoes().stream().findFirst().ifPresent(c -> c.setPreferencial(true));
        }
        clienteRepository.save(cliente);
    }

    public void validarEnderecos(java.util.Set<EnderecoEntity> enderecos) {
        boolean possuiCobranca = enderecos.stream().anyMatch(e -> e.getTipoEndereco() == TipoEnderecoEnum.COBRANCA);
        boolean possuiEntrega = enderecos.stream().anyMatch(e -> e.getTipoEndereco() == TipoEnderecoEnum.ENTREGA);
        boolean possuiResidencial = enderecos.stream().anyMatch(e -> e.getTipoEndereco() == TipoEnderecoEnum.RESIDENCIAL);

        if (!possuiCobranca) {
            throw new BadRequestException("Cliente deve possuir pelo menos um endereço de cobrança.");
        }
        if (!possuiEntrega) {
            throw new BadRequestException("Cliente deve possuir pelo menos um endereço de entrega.");
        }
        if (!possuiResidencial) {
            throw new BadRequestException("Cliente deve possuir um endereço residencial.");
        }
    }

    public ClienteEntity buscarEntidadePorId(Integer clienteId) {
        return clienteRepository.findById(clienteId)
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado"));
    }

    public EnderecoEntity buscarEnderecoDoCliente(ClienteEntity cliente, Integer enderecoId) {
        return buscarEndereco(cliente, enderecoId);
    }

    public CartaoEntity buscarCartaoDoCliente(ClienteEntity cliente, Integer cartaoId) {
        return buscarCartao(cliente, cartaoId);
    }

    public EnderecoEntity montarEnderecoAvulso(ClienteEntity cliente, EnderecoRequestDto dto) {
        return montarEndereco(cliente, dto);
    }

    public CartaoEntity montarCartaoAvulso(ClienteEntity cliente, CartaoRequestDto dto) {
        return montarCartao(cliente, dto);
    }

    private EnderecoEntity buscarEndereco(ClienteEntity cliente, Integer enderecoId) {
        return cliente.getEnderecos().stream().filter(e -> e.getId().equals(enderecoId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Endereço não encontrado"));
    }

    private CartaoEntity buscarCartao(ClienteEntity cliente, Integer cartaoId) {
        return cliente.getCartoes().stream().filter(c -> c.getId().equals(cartaoId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Cartão não encontrado"));
    }

    private TelefoneEntity montarTelefone(ClienteEntity cliente, TelefoneRequestDto dto) {
        return TelefoneEntity.builder()
                .tipo(dto.getTipo()).ddd(dto.getDdd()).numero(dto.getNumero()).cliente(cliente).build();
    }

    private EnderecoEntity montarEndereco(ClienteEntity cliente, EnderecoRequestDto dto) {
        CidadeEntity cidade = cidadeRepository
                .findByNomeIgnoreCaseAndEstado(dto.getCidade().trim(), dto.getEstado())
                .orElseGet(() -> cidadeRepository.save(
                        CidadeEntity.builder().nome(dto.getCidade().trim()).estado(dto.getEstado()).build()));

        return EnderecoEntity.builder()
                .apelido(dto.getApelido())
                .tipoResidencia(dto.getTipoResidencia())
                .tipoLogradouro(dto.getTipoLogradouro())
                .logradouro(dto.getLogradouro())
                .numero(dto.getNumero())
                .bairro(dto.getBairro())
                .cep(dto.getCep())
                .cidade(cidade)
                .pais(dto.getPais())
                .tipoEndereco(dto.getTipoEndereco())
                .observacoes(dto.getObservacoes())
                .cliente(cliente)
                .build();
    }

    private CartaoEntity montarCartao(ClienteEntity cliente, CartaoRequestDto dto) {
        BandeiraCartaoEntity bandeira = bandeiraCartaoRepository.findById(dto.getBandeiraId())
                .orElseThrow(() -> new BadRequestException("Bandeira de cartão não permitida"));
        return CartaoEntity.builder()
                .numero(dto.getNumero())
                .nomeImpresso(dto.getNomeImpresso())
                .validade(dto.getValidade())
                .bandeira(bandeira)
                .preferencial(Boolean.TRUE.equals(dto.getPreferencial()))
                .cliente(cliente)
                .build();
    }

    private void normalizarCartaoPreferencial(ClienteEntity cliente) {
        long preferenciais = cliente.getCartoes().stream().filter(CartaoEntity::isPreferencial).count();
        if (preferenciais > 1) {
            throw new BadRequestException("Apenas um cartão pode ser definido como preferencial");
        }
        if (preferenciais == 0 && !cliente.getCartoes().isEmpty()) {
            cliente.getCartoes().iterator().next().setPreferencial(true);
        }
    }

    private void definirPreferencial(ClienteEntity cliente, CartaoEntity preferencial) {
        cliente.getCartoes().forEach(c -> c.setPreferencial(c == preferencial));
    }
}
