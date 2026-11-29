package br.com.globrito.biocatalogo.dto;

import br.com.globrito.biocatalogo.model.Sequencia;
import br.com.globrito.biocatalogo.model.TipoSequencia;

import java.util.Map;

/** Representação de uma sequência devolvida pela API, incluindo as métricas calculadas. */
public record SequenciaResponse(long id, TipoSequencia tipo, String codigoAcesso, String descricao,
                                String residuos, long organismoId, Map<String, Object> metricas) {

    public static SequenciaResponse de(Sequencia sequencia) {
        return new SequenciaResponse(
                sequencia.getId(),
                sequencia.getTipo(),
                sequencia.getCodigoAcesso(),
                sequencia.getDescricao(),
                sequencia.getResiduos(),
                sequencia.getOrganismoId(),
                sequencia.calcularMetricas());
    }
}
