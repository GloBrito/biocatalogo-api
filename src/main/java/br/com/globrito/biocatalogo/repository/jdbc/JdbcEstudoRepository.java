package br.com.globrito.biocatalogo.repository.jdbc;

import br.com.globrito.biocatalogo.database.JdbcExecutor;
import br.com.globrito.biocatalogo.model.Estudo;
import br.com.globrito.biocatalogo.repository.EstudoRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class JdbcEstudoRepository extends JdbcCrudRepository<Estudo> implements EstudoRepository {

    public JdbcEstudoRepository(JdbcExecutor jdbc) {
        super(jdbc, "estudo");
    }

    @Override
    public List<Estudo> listarPorSequencia(long sequenciaId) {
        String sql = """
                SELECT e.* FROM estudo e
                JOIN estudo_sequencia es ON es.estudo_id = e.id
                WHERE es.sequencia_id = ?
                ORDER BY e.id
                """;
        return jdbc.consultar(sql, this::mapear, sequenciaId);
    }

    @Override
    protected Estudo mapear(ResultSet linha) throws SQLException {
        Estudo estudo = new Estudo(
                linha.getString("titulo"),
                linha.getString("descricao"),
                linha.getString("pesquisador_responsavel"),
                linha.getObject("data_inicio", LocalDate.class));
        estudo.setId(linha.getLong("id"));
        return estudo;
    }

    @Override
    protected String sqlInsercao() {
        return "INSERT INTO estudo (titulo, descricao, pesquisador_responsavel, data_inicio) "
                + "VALUES (?, ?, ?, ?)";
    }

    @Override
    protected String sqlAtualizacao() {
        return "UPDATE estudo SET titulo = ?, descricao = ?, pesquisador_responsavel = ?, "
                + "data_inicio = ? WHERE id = ?";
    }

    @Override
    protected List<Object> valores(Estudo estudo) {
        return Arrays.asList(
                estudo.getTitulo(),
                estudo.getDescricao(),
                estudo.getPesquisadorResponsavel(),
                estudo.getDataInicio());
    }
}
