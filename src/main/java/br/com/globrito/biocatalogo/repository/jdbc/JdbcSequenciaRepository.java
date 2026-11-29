package br.com.globrito.biocatalogo.repository.jdbc;

import br.com.globrito.biocatalogo.database.JdbcExecutor;
import br.com.globrito.biocatalogo.model.Sequencia;
import br.com.globrito.biocatalogo.model.SequenciaFactory;
import br.com.globrito.biocatalogo.model.TipoSequencia;
import br.com.globrito.biocatalogo.repository.SequenciaRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class JdbcSequenciaRepository extends JdbcCrudRepository<Sequencia> implements SequenciaRepository {

    public JdbcSequenciaRepository(JdbcExecutor jdbc) {
        super(jdbc, "sequencia");
    }

    @Override
    public Optional<Sequencia> buscarPorCodigoAcesso(String codigoAcesso) {
        return jdbc.consultarUm("SELECT * FROM sequencia WHERE LOWER(codigo_acesso) = LOWER(?)",
                this::mapear, codigoAcesso);
    }

    @Override
    public List<Sequencia> listarPorOrganismo(long organismoId) {
        return jdbc.consultar("SELECT * FROM sequencia WHERE organismo_id = ? ORDER BY id",
                this::mapear, organismoId);
    }

    @Override
    public List<Sequencia> listarPorEstudo(long estudoId) {
        String sql = """
                SELECT s.* FROM sequencia s
                JOIN estudo_sequencia es ON es.sequencia_id = s.id
                WHERE es.estudo_id = ?
                ORDER BY s.id
                """;
        return jdbc.consultar(sql, this::mapear, estudoId);
    }

    @Override
    public boolean existeDoOrganismo(long organismoId) {
        return jdbc.consultarUm("SELECT id FROM sequencia WHERE organismo_id = ? LIMIT 1",
                linha -> linha.getLong("id"), organismoId).isPresent();
    }

    @Override
    protected Sequencia mapear(ResultSet linha) throws SQLException {
        Sequencia sequencia = SequenciaFactory.criar(
                TipoSequencia.valueOf(linha.getString("tipo")),
                linha.getString("codigo_acesso"),
                linha.getString("descricao"),
                linha.getString("residuos"),
                linha.getLong("organismo_id"));
        sequencia.setId(linha.getLong("id"));
        return sequencia;
    }

    @Override
    protected String sqlInsercao() {
        return "INSERT INTO sequencia (tipo, codigo_acesso, descricao, residuos, organismo_id) "
                + "VALUES (?, ?, ?, ?, ?)";
    }

    @Override
    protected String sqlAtualizacao() {
        return "UPDATE sequencia SET tipo = ?, codigo_acesso = ?, descricao = ?, residuos = ?, "
                + "organismo_id = ? WHERE id = ?";
    }

    @Override
    protected List<Object> valores(Sequencia sequencia) {
        return Arrays.asList(
                sequencia.getTipo().name(),
                sequencia.getCodigoAcesso(),
                sequencia.getDescricao(),
                sequencia.getResiduos(),
                sequencia.getOrganismoId());
    }
}
