package br.com.globrito.biocatalogo.repository;

/** Persistência do relacionamento N..N entre estudos e sequências. */
public interface VinculoRepository {

    /** Cria o vínculo. Repetir a operação não gera duplicidade. */
    void vincular(long estudoId, long sequenciaId);

    /** Remove o vínculo e informa se ele existia. */
    boolean desvincular(long estudoId, long sequenciaId);
}
