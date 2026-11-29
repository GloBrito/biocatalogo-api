package br.com.globrito.biocatalogo.config;

import java.nio.file.Path;

/** Configurações lidas das variáveis de ambiente, com valores padrão. */
public record ConfiguracaoApp(int porta, Path caminhoBanco) {

    private static final String PORTA_PADRAO = "8080";
    private static final String BANCO_PADRAO = "data/biocatalogo";

    public static ConfiguracaoApp doAmbiente() {
        String porta = System.getenv().getOrDefault("APP_PORT", PORTA_PADRAO);
        String banco = System.getenv().getOrDefault("APP_DB_PATH", BANCO_PADRAO);
        try {
            return new ConfiguracaoApp(Integer.parseInt(porta), Path.of(banco));
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("APP_PORT deve ser um número inteiro: " + porta, erro);
        }
    }
}
