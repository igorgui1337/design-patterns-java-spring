package me.dio.designpatterns.service.impl;

import me.dio.designpatterns.model.Cliente;
import me.dio.designpatterns.model.Endereco;
import me.dio.designpatterns.repository.ClienteRepository;
import me.dio.designpatterns.repository.EnderecoRepository;
import me.dio.designpatterns.service.ClienteService;
import me.dio.designpatterns.service.ViaCepService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

/**
 * Facade: uma porta de entrada simples para uma regra que,
 * por tras, envolve banco de dados e uma API externa.
 * O controller so chama inserir/atualizar; quem resolve o
 * endereco pelo CEP, valida e salva e esta classe.
 */
@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final EnderecoRepository enderecoRepository;
    private final ViaCepService viaCepService;

    public ClienteServiceImpl(ClienteRepository clienteRepository,
                              EnderecoRepository enderecoRepository,
                              ViaCepService viaCepService) {
        this.clienteRepository = clienteRepository;
        this.enderecoRepository = enderecoRepository;
        this.viaCepService = viaCepService;
    }

    @Override
    public List<Cliente> buscarTodos() {
        return clienteRepository.findAll();
    }

    @Override
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cliente nao encontrado: " + id));
    }

    @Override
    public Cliente inserir(Cliente cliente) {
        cliente.setEndereco(resolverEndereco(cliente));
        return clienteRepository.save(cliente);
    }

    @Override
    public Cliente atualizar(Long id, Cliente cliente) {
        Cliente existente = buscarPorId(id);
        existente.setNome(cliente.getNome());
        existente.setEndereco(resolverEndereco(cliente));
        return clienteRepository.save(existente);
    }

    @Override
    public void deletar(Long id) {
        clienteRepository.delete(buscarPorId(id));
    }

    /**
     * Melhoria propria em relacao ao projeto-base:
     * 1) valida o formato do CEP antes de qualquer chamada
     *    externa (8 digitos) e responde 400 se for invalido;
     * 2) se o ViaCEP nao encontrar o CEP, responde 404 em vez
     *    de salvar um cliente com endereco vazio;
     * 3) reaproveita o endereco ja salvo no banco quando o CEP
     *    ja foi consultado antes, evitando chamada repetida.
     */
    private Endereco resolverEndereco(Cliente cliente) {
        if (cliente.getEndereco() == null || cliente.getEndereco().getCep() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o CEP do cliente.");
        }

        String cep = cliente.getEndereco().getCep().replaceAll("\\D", "");
        if (!cep.matches("\\d{8}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "CEP invalido: informe 8 digitos.");
        }

        Optional<Endereco> salvo = enderecoRepository.findById(cep);
        if (salvo.isPresent()) {
            return salvo.get();
        }

        Endereco consultado = viaCepService.consultarCep(cep);
        if (consultado == null || consultado.getCep() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "CEP nao encontrado: " + cep);
        }

        consultado.setCep(cep);
        return enderecoRepository.save(consultado);
    }
}
