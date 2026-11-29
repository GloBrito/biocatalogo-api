package br.com.globrito.biocatalogo.model;

import br.com.globrito.biocatalogo.exception.ValidacaoException;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Sequência biológica genérica. As subclasses representam cada tipo de molécula. */
public abstract class Sequencia extends EntidadeBase {

    private static final int TAMANHO_MAXIMO = 100_000;

    private final TipoSequencia tipo;
    private final String codigoAcesso;
    private final String descricao;
    private final String residuos;
    private final long organismoId;

    protected Sequencia(TipoSequencia tipo, String codigoAcesso, String descricao,
                        String residuos, Long organismoId) {
        this.tipo = tipo;
        this.codigoAcesso = Validador.textoObrigatorio(codigoAcesso, "codigoAcesso", 50);
        this.descricao = Validador.textoOpcional(descricao, "descricao", 500);
        this.residuos = normalizar(residuos, tipo);
        this.organismoId = Validador.obrigatorio(organismoId, "organismoId");
    }

    /**
     * Métricas calculadas a partir dos resíduos. Cada subclasse acrescenta
     * as que fazem sentido para a sua molécula.
     */
    public Map<String, Object> calcularMetricas() {
        Map<String, Object> metricas = new LinkedHashMap<>();
        metricas.put("comprimento", residuos.length());
        return metricas;
    }

    protected static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /** Remove espaços e quebras de linha, converte para maiúsculas e confere o alfabeto. */
    private static String normalizar(String residuos, TipoSequencia tipo) {
        String semEspacos = residuos == null ? null : residuos.replaceAll("\\s", "");
        String texto = Validador.textoObrigatorio(semEspacos, "residuos", TAMANHO_MAXIMO)
                .toUpperCase(Locale.ROOT);
        for (int posicao = 0; posicao < texto.length(); posicao++) {
            char simbolo = texto.charAt(posicao);
            if (!tipo.aceita(simbolo)) {
                throw new ValidacaoException("Símbolo '" + simbolo + "' inválido na posição "
                        + (posicao + 1) + " para " + tipo + ". Símbolos aceitos: " + tipo.getAlfabeto());
            }
        }
        return texto;
    }

    public TipoSequencia getTipo() {
        return tipo;
    }

    public String getCodigoAcesso() {
        return codigoAcesso;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getResiduos() {
        return residuos;
    }

    public long getOrganismoId() {
        return organismoId;
    }
}
