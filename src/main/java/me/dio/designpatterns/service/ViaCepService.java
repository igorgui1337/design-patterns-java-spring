package me.dio.designpatterns.service;

import me.dio.designpatterns.model.Endereco;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Cliente da API publica ViaCEP (https://viacep.com.br).
 * Singleton: o Spring cria uma unica instancia deste bean
 * e a compartilha com quem precisar.
 */
@Service
public class ViaCepService {

    private final RestClient restClient = RestClient.create("https://viacep.com.br/ws");

    public Endereco consultarCep(String cep) {
        return restClient.get()
                .uri("/{cep}/json/", cep)
                .retrieve()
                .body(Endereco.class);
    }
}
