package br.com.globrito.biocatalogo.repository.jdbc;

import br.com.globrito.biocatalogo.database.JdbcExecutor;
import br.com.globrito.biocatalogo.repository.VinculoRepository;

public class JdbcVinculoRepository implements VinculoRepository {

    private final JdbcExecutor jdbc;

    public JdbcVinculoRepository(JdbcExecutor jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void vincular(long estudoId, long sequenciaId) {
        // MERGE insere o par somente se ele ainda não existir
        jdbc.executar("MERGE INTO estudo_sequencia (estudo_id, sequencia_id) "
                + "KEY (estudo_id, sequencia_id) VALUES (?, ?)", estudoId, sequenciaId);
    }

    @Override
    public boolean desvincular(long estudoId, long sequenciaId) {
        return jdbc.executar("DELETE FROM estudo_sequencia WHERE estudo_id = ? AND sequencia_id = ?",
                estudoId, sequenciaId) > 0;
    }
}
