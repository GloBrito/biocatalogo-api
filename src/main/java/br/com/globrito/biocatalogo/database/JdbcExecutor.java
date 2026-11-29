package br.com.globrito.biocatalogo.database;

import br.com.globrito.biocatalogo.exception.AplicacaoException;
import br.com.globrito.biocatalogo.exception.ConflitoException;
import br.com.globrito.biocatalogo.exception.PersistenciaException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reúne o código JDBC repetitivo: conexão, parâmetros, leitura e tratamento de erros. */
public class JdbcExecutor {

    /** Códigos SQLState iniciados por 23 indicam violação de integridade. */
    private static final String VIOLACAO_DE_INTEGRIDADE = "23";

    private final DataSource fonteDeDados;

    public JdbcExecutor(DataSource fonteDeDados) {
        this.fonteDeDados = fonteDeDados;
    }

    public <T> List<T> consultar(String sql, MapeadorDeLinha<T> mapeador, Object... parametros) {
        try (Connection conexao = fonteDeDados.getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencher(comando, parametros);
            try (ResultSet linhas = comando.executeQuery()) {
                List<T> resultado = new ArrayList<>();
                while (linhas.next()) {
                    resultado.add(mapeador.mapear(linhas));
                }
                return resultado;
            }
        } catch (SQLException erro) {
            throw traduzir(erro);
        }
    }

    public <T> Optional<T> consultarUm(String sql, MapeadorDeLinha<T> mapeador, Object... parametros) {
        return consultar(sql, mapeador, parametros).stream().findFirst();
    }

    /** Executa um comando de escrita e devolve a quantidade de linhas afetadas. */
    public int executar(String sql, Object... parametros) {
        try (Connection conexao = fonteDeDados.getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencher(comando, parametros);
            return comando.executeUpdate();
        } catch (SQLException erro) {
            throw traduzir(erro);
        }
    }

    /** Executa uma inserção e devolve o id gerado pelo banco. */
    public long inserir(String sql, Object... parametros) {
        try (Connection conexao = fonteDeDados.getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql, new String[]{"id"})) {
            preencher(comando, parametros);
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (!chaves.next()) {
                    throw new PersistenciaException("O banco não devolveu o id gerado");
                }
                return chaves.getLong(1);
            }
        } catch (SQLException erro) {
            throw traduzir(erro);
        }
    }

    private static void preencher(PreparedStatement comando, Object[] parametros) throws SQLException {
        for (int indice = 0; indice < parametros.length; indice++) {
            comando.setObject(indice + 1, parametros[indice]);
        }
    }

    private static AplicacaoException traduzir(SQLException erro) {
        if (erro.getSQLState() != null && erro.getSQLState().startsWith(VIOLACAO_DE_INTEGRIDADE)) {
            return new ConflitoException("A operação viola uma regra de integridade dos dados");
        }
        return new PersistenciaException("Falha ao acessar o banco de dados", erro);
    }
}
