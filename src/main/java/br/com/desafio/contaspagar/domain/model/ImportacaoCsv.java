package br.com.desafio.contaspagar.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class ImportacaoCsv {

    public enum Status {
        PENDENTE,
        PROCESSANDO,
        CONCLUIDO,
        CONCLUIDO_COM_ERROS,
        FALHA
    }

    private UUID protocolo;
    private String nomeArquivo;
    private Status status;
    private int totalLinhas;
    private int linhasOk;
    private int linhasErro;
    private LocalDateTime criadoEm;
    private LocalDateTime finalizadoEm;

    protected ImportacaoCsv() {
    }

    public ImportacaoCsv(String nomeArquivo) {
        this.protocolo = UUID.randomUUID();
        this.nomeArquivo = nomeArquivo;
        this.status = Status.PENDENTE;
        this.criadoEm = LocalDateTime.now();
    }

    public ImportacaoCsv(UUID protocolo, String nomeArquivo, Status status,
                         int totalLinhas, int linhasOk, int linhasErro,
                         LocalDateTime criadoEm, LocalDateTime finalizadoEm) {
        this.protocolo = protocolo;
        this.nomeArquivo = nomeArquivo;
        this.status = status;
        this.totalLinhas = totalLinhas;
        this.linhasOk = linhasOk;
        this.linhasErro = linhasErro;
        this.criadoEm = criadoEm;
        this.finalizadoEm = finalizadoEm;
    }

    public void iniciarProcessamento(int totalLinhas) {
        this.status = Status.PROCESSANDO;
        this.totalLinhas = totalLinhas;
    }

    public void registrarSucesso() {
        this.linhasOk++;
    }

    public void registrarErro() {
        this.linhasErro++;
    }

    public void finalizar() {
        this.finalizadoEm = LocalDateTime.now();
        if (linhasErro > 0 && linhasOk > 0) {
            this.status = Status.CONCLUIDO_COM_ERROS;
        } else if (linhasErro > 0) {
            this.status = Status.FALHA;
        } else {
            this.status = Status.CONCLUIDO;
        }
    }

    public void marcarFalha() {
        this.status = Status.FALHA;
        this.finalizadoEm = LocalDateTime.now();
    }

    public UUID getProtocolo() {
        return protocolo;
    }

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public Status getStatus() {
        return status;
    }

    public int getTotalLinhas() {
        return totalLinhas;
    }

    public int getLinhasOk() {
        return linhasOk;
    }

    public int getLinhasErro() {
        return linhasErro;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getFinalizadoEm() {
        return finalizadoEm;
    }
}
