package br.com.globrito.biocatalogo.http;

import br.com.globrito.biocatalogo.exception.ValidacaoException;

import java.util.Map;

/** Dados de uma requisição HTTP que interessam aos controladores. */
public record Requisicao(Map<String, String> parametros, String corpo, JsonMapper json) {

    /** Lê um parâmetro numérico do caminho, como o {id}. */
    public long parametroId(String nome) {
        String valor = parametros.get(nome);
        try {
            return Long.parseLong(valor);
        } catch (NumberFormatException erro) {
            throw new ValidacaoException("O parâmetro '" + nome + "' deve ser um número inteiro: " + valor);
        }
    }

    /** Converte o corpo JSON no tipo informado. */
    public <T> T corpoComo(Class<T> tipo) {
        return json.deJson(corpo, tipo);
    }
}
