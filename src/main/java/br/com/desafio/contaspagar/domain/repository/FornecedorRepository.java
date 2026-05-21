package br.com.desafio.contaspagar.domain.repository;

import br.com.desafio.contaspagar.domain.model.Fornecedor;

import java.util.List;
import java.util.Optional;

public interface FornecedorRepository {

    Fornecedor salvar(Fornecedor fornecedor);

    Optional<Fornecedor> buscarPorId(Long id);

    List<Fornecedor> listarTodos();

    void excluir(Long id);

    boolean existePorId(Long id);
}
