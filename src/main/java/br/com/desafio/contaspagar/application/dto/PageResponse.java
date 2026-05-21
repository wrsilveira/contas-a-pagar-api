package br.com.desafio.contaspagar.application.dto;

import java.util.List;

public record PageResponse<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas
) {
    public static <T> PageResponse<T> of(List<T> conteudo, int pagina, int tamanho, long totalElementos) {
        int totalPaginas = tamanho == 0 ? 0 : (int) Math.ceil((double) totalElementos / tamanho);
        return new PageResponse<>(conteudo, pagina, tamanho, totalElementos, totalPaginas);
    }
}
