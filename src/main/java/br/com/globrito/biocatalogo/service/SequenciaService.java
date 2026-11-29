package br.com.globrito.biocatalogo.service;

import br.com.globrito.biocatalogo.dto.SequenciaRequest;
import br.com.globrito.biocatalogo.exception.ConflitoException;
import br.com.globrito.biocatalogo.exception.RecursoNaoEncontradoException;
import br.com.globrito.biocatalogo.exception.ValidacaoException;
import br.com.globrito.biocatalogo.model.Sequencia;
import br.com.globrito.biocatalogo.model.SequenciaFactory;
import br.com.globrito.biocatalogo.model.TipoSequencia;
import br.com.globrito.biocatalogo.model.Validador;
import br.com.globrito.biocatalogo.repository.OrganismoRepository;
import br.com.globrito.biocatalogo.repository.SequenciaRepository;

import java.util.List;

public class SequenciaService extends CrudService<Sequencia, SequenciaRequest> {

    private final SequenciaRepository sequencias;
    private final OrganismoRepository organismos;

    public SequenciaService(SequenciaRepository sequencias, OrganismoRepository organismos) {
        super(sequencias, "sequência");
        this.sequencias = sequencias;
        this.organismos = organismos;
    }

    public List<Sequencia> listarPorOrganismo(long organismoId) {
        if (organismos.buscarPorId(organismoId).isEmpty()) {
            throw new RecursoNaoEncontradoException("Não existe organismo com id " + organismoId);
        }
        return sequencias.listarPorOrganismo(organismoId);
    }

    @Override
    protected Sequencia montar(SequenciaRequest dados) {
        return SequenciaFactory.criar(
                Validador.valorDeEnum(TipoSequencia.class, dados.tipo(), "tipo"),
                dados.codigoAcesso(),
                dados.descricao(),
                dados.residuos(),
                dados.organismoId());
    }

    /** A sequência precisa de um organismo existente e de um código de acesso único. */
    @Override
    protected void validarGravacao(Sequencia sequencia) {
        if (organismos.buscarPorId(sequencia.getOrganismoId()).isEmpty()) {
            throw new ValidacaoException("Não existe organismo com id " + sequencia.getOrganismoId());
        }
        sequencias.buscarPorCodigoAcesso(sequencia.getCodigoAcesso())
                .filter(existente -> !existente.getId().equals(sequencia.getId()))
                .ifPresent(existente -> {
                    throw new ConflitoException("Já existe uma sequência com o código de acesso '"
                            + existente.getCodigoAcesso() + "'");
                });
    }
}
