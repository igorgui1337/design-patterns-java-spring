package me.dio.designpatterns.repository;

import me.dio.designpatterns.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Strategy: programamos para a interface.
 * Quem implementa salvar/buscar/deletar e o Spring Data JPA,
 * sem precisarmos escrever a implementacao na mao.
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
