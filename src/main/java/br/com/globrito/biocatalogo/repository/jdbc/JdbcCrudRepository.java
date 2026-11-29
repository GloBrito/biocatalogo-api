package br.com.globrito.biocatalogo.repository.jdbc;

import br.com.globrito.biocatalogo.database.JdbcExecutor;
import br.com.globrito.biocatalogo.model.EntidadeBase;
import br.com.globrito.biocatalogo.repository.CrudRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementa o CRUD uma única vez. As subclasses informam apenas o que muda
 * em cada tabela: os comandos SQL, os valores gravados e a leitura das linhas.
 */
public abstract class JdbcCrudRepository<T extends EntidadeBase> implements CrudRepository<T> {

    protected final JdbcExecutor jdbc;
    private final String tabela;

    protected JdbcCrudRepository(JdbcExecutor jdbc, String tabela) {
        this.jdbc = jdbc;
        this.tabela = tabela;
    }

    @Override
    public T salvar(T entidade) {
        entidade.setId(jdbc.inserir(sqlInsercao(), valores(entidade).toArray()));
        return entidade;
    }

    @Override
    public Optional<T> buscarPorId(long id) {
        return jdbc.consultarUm("SELECT * FROM " + tabela + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<T> listar() {
        return jdbc.consultar("SELECT * FROM " + tabela + " ORDER BY id", this::mapear);
    }

    @Override
    public void atualizar(T entidade) {
        List<Object> parametros = new ArrayList<>(valores(entidade));
        parametros.add(entidade.getId());
        jdbc.executar(sqlAtualizacao(), parametros.toArray());
    }

    @Override
    public void remover(long id) {
        jdbc.executar("DELETE FROM " + tabela + " WHERE id = ?", id);
    }

    protected abstract T mapear(ResultSet linha) throws SQLException;

    protected abstract String sqlInsercao();

    protected abstract String sqlAtualizacao();

    /** Valores das colunas, na mesma ordem usada na inserção e na atualização. */
    protected abstract List<Object> valores(T entidade);
}
