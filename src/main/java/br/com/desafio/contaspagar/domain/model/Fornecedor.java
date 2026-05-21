package br.com.desafio.contaspagar.domain.model;

public class Fornecedor {

    private Long id;
    private String nome;

    protected Fornecedor() {
    }

    public Fornecedor(String nome) {
        this.nome = validarNome(nome);
    }

    public Fornecedor(Long id, String nome) {
        this.id = id;
        this.nome = validarNome(nome);
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new br.com.desafio.contaspagar.domain.exception.DomainException("Nome do fornecedor é obrigatório");
        }
        return nome.trim();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void atualizarNome(String novoNome) {
        this.nome = validarNome(novoNome);
    }
}
