# Design Patterns com Java — dos clássicos (GoF) ao Spring Framework

Projeto desenvolvido para o desafio **Design Patterns com Java: Dos Clássicos (GoF) ao Spring Framework**, da trilha **Itaú - Java com Inteligência Artificial** na [DIO](https://www.dio.me/).

É uma API REST de cadastro de clientes em que o endereço é resolvido automaticamente a partir do CEP, usando a API pública [ViaCEP](https://viacep.com.br/).

## Padrões de projeto aplicados

| Padrão | Onde aparece | Ideia |
| --- | --- | --- |
| **Singleton** | Beans do Spring (`@Service`, `@Repository`, `@RestController`) | O Spring cria uma única instância de cada bean e a compartilha com quem precisar, sem `new` espalhado pelo código. |
| **Strategy** | `ClienteRepository` e `EnderecoRepository` (interfaces do Spring Data JPA) | Programamos para a interface; quem implementa salvar/buscar/deletar é o Spring Data. Trocar a implementação não muda quem usa. |
| **Facade** | `ClienteServiceImpl` | Uma porta de entrada simples (`inserir`, `atualizar`) que esconde a complexidade: validar o CEP, consultar o ViaCEP, reaproveitar endereço salvo e persistir o cliente. O controller só delega. |

## Melhoria própria

Além da estrutura do desafio, incluí tratamento de CEP no service:

- **Validação de formato:** CEP sem 8 dígitos responde `400 Bad Request` antes de qualquer chamada externa.
- **CEP inexistente:** se o ViaCEP não encontrar o CEP, a API responde `404 Not Found` em vez de salvar cliente com endereço vazio.
- **Reaproveitamento:** endereço já consultado fica salvo no banco e é reutilizado, evitando chamada repetida ao ViaCEP.

## Tecnologias

- Java 17
- Spring Boot 3 (Spring Web + Spring Data JPA)
- Banco H2 em memória
- Maven

## Como rodar

```bash
git clone https://github.com/igorgui1337/design-patterns-java-spring.git
cd design-patterns-java-spring
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Exemplos de uso

Cadastrar cliente (só nome e CEP; o endereço completo vem do ViaCEP):

```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome": "Igor", "endereco": {"cep": "30140071"}}'
```

Listar clientes:

```bash
curl http://localhost:8080/clientes
```

CEP inválido (responde 400):

```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome": "Igor", "endereco": {"cep": "123"}}'
```

## Estrutura

```
src/main/java/me/dio/designpatterns/
├── DesignPatternsApplication.java
├── controller/   ClienteRestController
├── model/        Cliente, Endereco
├── repository/   ClienteRepository, EnderecoRepository
└── service/      ClienteService, ViaCepService, impl/ClienteServiceImpl
```

## Autor

Igor Guilherme — [@igorgui1337](https://github.com/igorgui1337)
