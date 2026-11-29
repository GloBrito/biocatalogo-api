package br.com.globrito.biocatalogo.model;

/** Concentra em um só lugar a escolha da subclasse de {@link Sequencia}. */
public final class SequenciaFactory {

    private SequenciaFactory() {
    }

    public static Sequencia criar(TipoSequencia tipo, String codigoAcesso, String descricao,
                                  String residuos, Long organismoId) {
        return switch (Validador.obrigatorio(tipo, "tipo")) {
            case DNA -> new SequenciaDna(codigoAcesso, descricao, residuos, organismoId);
            case RNA -> new SequenciaRna(codigoAcesso, descricao, residuos, organismoId);
            case PROTEINA -> new SequenciaProteina(codigoAcesso, descricao, residuos, organismoId);
        };
    }
}
