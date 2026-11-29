package br.com.globrito.biocatalogo.database;

import br.com.globrito.biocatalogo.exception.PersistenciaException;
import org.h2.jdbcx.JdbcDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Prepara o banco H2 embarcado, sempre gravado em arquivo. */
public final class BancoDeDados {

    private static final String ARQUIVO_DO_ESQUEMA = "/schema.sql";

    private BancoDeDados() {
    }

    /** Abre (ou cria) o banco no caminho informado e garante que as tabelas existam. */
    public static DataSource inicializar(Path caminho) {
        JdbcDataSource fonteDeDados = new JdbcDataSource();
        // DB_CLOSE_DELAY=-1 mantém o banco aberto enquanto a aplicação estiver em execução
        fonteDeDados.setURL("jdbc:h2:file:" + caminho.toAbsolutePath() + ";DB_CLOSE_DELAY=-1");
        fonteDeDados.setUser("sa");
        fonteDeDados.setPassword("");
        criarTabelas(fonteDeDados);
        return fonteDeDados;
    }

    private static void criarTabelas(DataSource fonteDeDados) {
        try (Connection conexao = fonteDeDados.getConnection();
             Statement comando = conexao.createStatement()) {
            comando.execute(lerEsquema());
        } catch (SQLException erro) {
            throw new PersistenciaException("Falha ao preparar o banco de dados", erro);
        }
    }

    private static String lerEsquema() {
        try (InputStream entrada = BancoDeDados.class.getResourceAsStream(ARQUIVO_DO_ESQUEMA)) {
            if (entrada == null) {
                throw new PersistenciaException("Arquivo não encontrado: " + ARQUIVO_DO_ESQUEMA);
            }
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException erro) {
            throw new PersistenciaException("Falha ao ler " + ARQUIVO_DO_ESQUEMA, erro);
        }
    }
}
