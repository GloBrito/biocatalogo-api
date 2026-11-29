package br.com.globrito.biocatalogo.model;

import java.util.Map;

/** Comportamento comum aos ácidos nucleicos (DNA e RNA). */
public abstract class SequenciaNucleotidica extends Sequencia {

    protected SequenciaNucleotidica(TipoSequencia tipo, String codigoAcesso, String descricao,
                                    String residuos, Long organismoId) {
        super(tipo, codigoAcesso, descricao, residuos, organismoId);
    }

    /** Percentual de guanina e citosina na sequência. */
    public double calcularConteudoGc() {
        long quantidadeGc = getResiduos().chars()
                .filter(base -> base == 'G' || base == 'C')
                .count();
        return arredondar(100.0 * quantidadeGc / getResiduos().length());
    }

    @Override
    public Map<String, Object> calcularMetricas() {
        Map<String, Object> metricas = super.calcularMetricas();
        metricas.put("conteudoGcPercentual", calcularConteudoGc());
        return metricas;
    }
}
