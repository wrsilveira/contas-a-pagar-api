package br.com.desafio.contaspagar.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "importacao_csv_erro")
public class ImportacaoCsvErroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private UUID protocolo;

    @Column(name = "numero_linha", nullable = false)
    private int numeroLinha;

    @Column(nullable = false, length = 1000)
    private String mensagem;

    protected ImportacaoCsvErroEntity() {
    }

    public ImportacaoCsvErroEntity(UUID protocolo, int numeroLinha, String mensagem) {
        this.protocolo = protocolo;
        this.numeroLinha = numeroLinha;
        this.mensagem = mensagem;
    }

    public int getNumeroLinha() {
        return numeroLinha;
    }

    public String getMensagem() {
        return mensagem;
    }
}
