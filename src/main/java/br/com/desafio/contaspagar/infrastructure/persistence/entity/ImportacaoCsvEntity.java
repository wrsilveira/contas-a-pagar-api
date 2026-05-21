package br.com.desafio.contaspagar.infrastructure.persistence.entity;

import br.com.desafio.contaspagar.domain.model.ImportacaoCsv;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "importacao_csv")
public class ImportacaoCsvEntity {

    @Id
    @Column(name = "protocolo")
    private UUID protocolo;

    @Column(name = "nome_arquivo", nullable = false)
    private String nomeArquivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ImportacaoCsv.Status status;

    @Column(name = "total_linhas", nullable = false)
    private int totalLinhas;

    @Column(name = "linhas_ok", nullable = false)
    private int linhasOk;

    @Column(name = "linhas_erro", nullable = false)
    private int linhasErro;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "finalizado_em")
    private LocalDateTime finalizadoEm;

    public ImportacaoCsvEntity() {
    }

    public UUID getProtocolo() {
        return protocolo;
    }

    public void setProtocolo(UUID protocolo) {
        this.protocolo = protocolo;
    }

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public void setNomeArquivo(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public ImportacaoCsv.Status getStatus() {
        return status;
    }

    public void setStatus(ImportacaoCsv.Status status) {
        this.status = status;
    }

    public int getTotalLinhas() {
        return totalLinhas;
    }

    public void setTotalLinhas(int totalLinhas) {
        this.totalLinhas = totalLinhas;
    }

    public int getLinhasOk() {
        return linhasOk;
    }

    public void setLinhasOk(int linhasOk) {
        this.linhasOk = linhasOk;
    }

    public int getLinhasErro() {
        return linhasErro;
    }

    public void setLinhasErro(int linhasErro) {
        this.linhasErro = linhasErro;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public LocalDateTime getFinalizadoEm() {
        return finalizadoEm;
    }

    public void setFinalizadoEm(LocalDateTime finalizadoEm) {
        this.finalizadoEm = finalizadoEm;
    }
}
