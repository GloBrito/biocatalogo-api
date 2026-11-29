package br.com.globrito.biocatalogo.database;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Converte a linha atual de um {@link ResultSet} em um objeto. */
@FunctionalInterface
public interface MapeadorDeLinha<T> {

    T mapear(ResultSet linha) throws SQLException;
}
