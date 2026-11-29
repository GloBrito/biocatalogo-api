package br.com.globrito.biocatalogo.dto;

/** Corpo recebido para criar ou atualizar uma sequência. */
public record SequenciaRequest(String tipo, String codigoAcesso, String descricao,
                               String residuos, Long organismoId) {
}
