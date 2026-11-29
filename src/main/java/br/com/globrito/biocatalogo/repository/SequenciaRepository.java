package br.com.globrito.biocatalogo.repository;

import br.com.globrito.biocatalogo.model.Sequencia;

import java.util.List;
import java.util.Optional;

public interface SequenciaRepository extends CrudRepository<Sequencia> {

    Optional<Sequencia> buscarPorCodigoAcesso(String codigoAcesso);

    List<Sequencia> listarPorOrganismo(long organismoId);

    List<Sequencia> listarPorEstudo(long estudoId);

    boolean existeDoOrganismo(long organismoId);
}
