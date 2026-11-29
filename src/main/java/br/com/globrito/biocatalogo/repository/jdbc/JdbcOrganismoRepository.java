package br.com.globrito.biocatalogo.repository.jdbc;

import br.com.globrito.biocatalogo.database.JdbcExecutor;
import br.com.globrito.biocatalogo.model.GrupoTaxonomico;
import br.com.globrito.biocatalogo.model.Organismo;
import br.com.globrito.biocatalogo.repository.OrganismoRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class JdbcOrganismoRepository extends JdbcCrudRepository<Organismo> implements OrganismoRepository {

    public JdbcOrganismoRepository(JdbcExecutor jdbc) {
        super(jdbc, "organismo");
    }

    @Override
    public Optional<Organismo> buscarPorNomeCientifico(String nomeCientifico) {
        return jdbc.consultarUm("SELECT * FROM organismo WHERE LOWER(nome_cientifico) = LOWER(?)",
                this::mapear, nomeCientifico);
    }

    @Override
    protected Organismo mapear(ResultSet linha) throws SQLException {
        Organismo organismo = new Organismo(
                linha.getString("nome_cientifico"),
                linha.getString("nome_comum"),
                GrupoTaxonomico.valueOf(linha.getString("grupo")));
        organismo.setId(linha.getLong("id"));
        return organismo;
    }

    @Override
    protected String sqlInsercao() {
        return "INSERT INTO organismo (nome_cientifico, nome_comum, grupo) VALUES (?, ?, ?)";
    }

    @Override
    protected String sqlAtualizacao() {
        return "UPDATE organismo SET nome_cientifico = ?, nome_comum = ?, grupo = ? WHERE id = ?";
    }

    @Override
    protected List<Object> valores(Organismo organismo) {
        return Arrays.asList(
                organismo.getNomeCientifico(),
                organismo.getNomeComum(),
                organismo.getGrupo().name());
    }
}
