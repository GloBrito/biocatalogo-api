package br.com.globrito.biocatalogo;

import br.com.globrito.biocatalogo.config.ConfiguracaoApp;
import br.com.globrito.biocatalogo.controller.Controller;
import br.com.globrito.biocatalogo.controller.EstudoController;
import br.com.globrito.biocatalogo.controller.OrganismoController;
import br.com.globrito.biocatalogo.controller.SequenciaController;
import br.com.globrito.biocatalogo.controller.VinculoController;
import br.com.globrito.biocatalogo.database.BancoDeDados;
import br.com.globrito.biocatalogo.database.JdbcExecutor;
import br.com.globrito.biocatalogo.http.ApiServer;
import br.com.globrito.biocatalogo.http.JsonMapper;
import br.com.globrito.biocatalogo.http.Router;
import br.com.globrito.biocatalogo.repository.EstudoRepository;
import br.com.globrito.biocatalogo.repository.OrganismoRepository;
import br.com.globrito.biocatalogo.repository.SequenciaRepository;
import br.com.globrito.biocatalogo.repository.VinculoRepository;
import br.com.globrito.biocatalogo.repository.jdbc.JdbcEstudoRepository;
import br.com.globrito.biocatalogo.repository.jdbc.JdbcOrganismoRepository;
import br.com.globrito.biocatalogo.repository.jdbc.JdbcSequenciaRepository;
import br.com.globrito.biocatalogo.repository.jdbc.JdbcVinculoRepository;
import br.com.globrito.biocatalogo.service.EstudoService;
import br.com.globrito.biocatalogo.service.OrganismoService;
import br.com.globrito.biocatalogo.service.SequenciaService;
import br.com.globrito.biocatalogo.service.VinculoService;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

/** Ponto de entrada: cria os objetos, injeta as dependências e inicia o servidor. */
public final class App {

    private static final Logger LOG = Logger.getLogger(App.class.getName());

    private App() {
    }

    public static void main(String[] args) throws IOException {
        ConfiguracaoApp configuracao = ConfiguracaoApp.doAmbiente();
        JdbcExecutor jdbc = new JdbcExecutor(BancoDeDados.inicializar(configuracao.caminhoBanco()));

        OrganismoRepository organismos = new JdbcOrganismoRepository(jdbc);
        SequenciaRepository sequencias = new JdbcSequenciaRepository(jdbc);
        EstudoRepository estudos = new JdbcEstudoRepository(jdbc);
        VinculoRepository vinculos = new JdbcVinculoRepository(jdbc);

        OrganismoService organismoService = new OrganismoService(organismos, sequencias);
        SequenciaService sequenciaService = new SequenciaService(sequencias, organismos);
        EstudoService estudoService = new EstudoService(estudos);
        VinculoService vinculoService =
                new VinculoService(estudoService, sequenciaService, estudos, sequencias, vinculos);

        Router router = new Router(new JsonMapper());
        List<Controller> controladores = List.of(
                new OrganismoController(organismoService, sequenciaService),
                new SequenciaController(sequenciaService),
                new EstudoController(estudoService),
                new VinculoController(vinculoService));
        controladores.forEach(controlador -> controlador.registrarRotas(router));

        ApiServer servidor = new ApiServer(configuracao.porta(), router);
        Runtime.getRuntime().addShutdownHook(new Thread(servidor::parar));
        servidor.iniciar();

        LOG.info(() -> "API disponível em http://localhost:" + servidor.getPorta());
        LOG.info(() -> "Banco de dados em " + configuracao.caminhoBanco().toAbsolutePath() + ".mv.db");
    }
}
