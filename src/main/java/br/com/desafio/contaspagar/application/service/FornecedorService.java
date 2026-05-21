package br.com.desafio.contaspagar.application.service;

import br.com.desafio.contaspagar.application.dto.FornecedorRequest;
import br.com.desafio.contaspagar.application.dto.FornecedorResponse;
import br.com.desafio.contaspagar.application.exception.NotFoundException;
import br.com.desafio.contaspagar.domain.model.Fornecedor;
import br.com.desafio.contaspagar.domain.repository.FornecedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository) {
        this.fornecedorRepository = fornecedorRepository;
    }

    @Transactional
    public FornecedorResponse criar(FornecedorRequest request) {
        Fornecedor fornecedor = fornecedorRepository.salvar(new Fornecedor(request.nome()));
        return toResponse(fornecedor);
    }

    @Transactional(readOnly = true)
    public FornecedorResponse buscar(Long id) {
        return fornecedorRepository.buscarPorId(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Fornecedor não encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public List<FornecedorResponse> listar() {
        return fornecedorRepository.listarTodos().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public FornecedorResponse atualizar(Long id, FornecedorRequest request) {
        Fornecedor fornecedor = fornecedorRepository.buscarPorId(id)
                .orElseThrow(() -> new NotFoundException("Fornecedor não encontrado: " + id));
        fornecedor.atualizarNome(request.nome());
        return toResponse(fornecedorRepository.salvar(fornecedor));
    }

    @Transactional
    public void excluir(Long id) {
        if (!fornecedorRepository.existePorId(id)) {
            throw new NotFoundException("Fornecedor não encontrado: " + id);
        }
        fornecedorRepository.excluir(id);
    }

    public void validarExistencia(Long fornecedorId) {
        if (!fornecedorRepository.existePorId(fornecedorId)) {
            throw new NotFoundException("Fornecedor não encontrado: " + fornecedorId);
        }
    }

    private FornecedorResponse toResponse(Fornecedor fornecedor) {
        return new FornecedorResponse(fornecedor.getId(), fornecedor.getNome());
    }
}
