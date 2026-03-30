package web;

import com.google.gson.reflect.TypeToken;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import dao.AtividadeDAO;
import dao.CategoriaDAO;
import dao.EventoDAO;
import dao.InscricaoDAO;
import dao.LocalEventoDAO;
import dao.OrganizadorDAO;
import dao.OrganizaDAO;
import dao.ParticipanteDAO;
import dao.PessoaDAO;
import dao.PrestigiaDAO;
import dao.RequerDAO;
import model.Atividade;
import model.Categoria;
import model.Evento;
import model.Inscricao;
import model.LocalEvento;
import model.Organizador;
import model.Organiza;
import model.Participante;
import model.Pessoa;
import model.Prestigia;
import model.Requer;
import util.DatabaseBootstrap;
import util.JsonUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Map;

public class ApiServer {
    private final PessoaDAO pessoaDAO = new PessoaDAO();
    private final LocalEventoDAO localEventoDAO = new LocalEventoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final EventoDAO eventoDAO = new EventoDAO();
    private final OrganizadorDAO organizadorDAO = new OrganizadorDAO();
    private final OrganizaDAO organizaDAO = new OrganizaDAO();
    private final ParticipanteDAO participanteDAO = new ParticipanteDAO();
    private final InscricaoDAO inscricaoDAO = new InscricaoDAO();
    private final AtividadeDAO atividadeDAO = new AtividadeDAO();
    private final PrestigiaDAO prestigiaDAO = new PrestigiaDAO();
    private final RequerDAO requerDAO = new RequerDAO();
    private final Path webRoot;
    private HttpServer server;

    public ApiServer(Path webRoot) {
        this.webRoot = webRoot;
    }

    public void start(int port) throws IOException, SQLException {
        DatabaseBootstrap.ensureSchema();
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/health", exchange -> json(exchange, 200, Map.of("status", "ok")));
        server.createContext("/api/pessoas", restHandler(this::handlePessoas));
        server.createContext("/api/locais", restHandler(this::handleLocais));
        server.createContext("/api/categorias", restHandler(this::handleCategorias));
        server.createContext("/api/eventos", restHandler(this::handleEventos));
        server.createContext("/api/organizadores", restHandler(this::handleOrganizadores));
        server.createContext("/api/organiza", restHandler(this::handleOrganiza));
        server.createContext("/api/participantes", restHandler(this::handleParticipantes));
        server.createContext("/api/inscricoes", restHandler(this::handleInscricoes));
        server.createContext("/api/atividades", restHandler(this::handleAtividades));
        server.createContext("/api/prestigia", restHandler(this::handlePrestigia));
        server.createContext("/api/requer", restHandler(this::handleRequer));
        server.createContext("/", this::handleStatic);
        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private HttpHandler restHandler(RouteHandler handler) {
        return exchange -> {
            try {
                withCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                handler.handle(exchange);
            } catch (IllegalArgumentException exception) {
                json(exchange, 400, Map.of("error", exception.getMessage()));
            } catch (SQLException exception) {
                json(exchange, 500, Map.of("error", exception.getMessage()));
            } catch (Exception exception) {
                json(exchange, 500, Map.of("error", "Falha interna no servidor."));
            } finally {
                exchange.close();
            }
        };
    }

    private void handlePessoas(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/pessoas");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, pessoaDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Pessoa pessoa = readBody(exchange, Pessoa.class);
            pessoaDAO.inserir(pessoa);
            json(exchange, 201, pessoa);
            return;
        }
        if ("PUT".equals(method) && parts.length == 1) {
            Pessoa pessoa = readBody(exchange, Pessoa.class);
            pessoa.setIdPessoa(Integer.parseInt(parts[0]));
            pessoaDAO.atualizar(pessoa);
            json(exchange, 200, pessoa);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 1) {
            pessoaDAO.excluir(Integer.parseInt(parts[0]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleLocais(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/locais");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, localEventoDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            LocalEvento local = readBody(exchange, LocalEvento.class);
            localEventoDAO.inserir(local);
            json(exchange, 201, local);
            return;
        }
        if ("PUT".equals(method) && parts.length == 1) {
            LocalEvento local = readBody(exchange, LocalEvento.class);
            local.setIdLocal(Integer.parseInt(parts[0]));
            localEventoDAO.atualizar(local);
            json(exchange, 200, local);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 1) {
            localEventoDAO.excluir(Integer.parseInt(parts[0]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleCategorias(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/categorias");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, categoriaDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Categoria categoria = readBody(exchange, Categoria.class);
            categoriaDAO.inserir(categoria);
            json(exchange, 201, categoria);
            return;
        }
        if ("PUT".equals(method) && parts.length == 1) {
            Categoria categoria = readBody(exchange, Categoria.class);
            categoria.setIdCategoria(Integer.parseInt(parts[0]));
            categoriaDAO.atualizar(categoria);
            json(exchange, 200, categoria);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 1) {
            categoriaDAO.excluir(Integer.parseInt(parts[0]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleEventos(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/eventos");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, eventoDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Evento evento = readBody(exchange, Evento.class);
            eventoDAO.inserir(evento);
            json(exchange, 201, evento);
            return;
        }
        if ("PUT".equals(method) && parts.length == 1) {
            Evento evento = readBody(exchange, Evento.class);
            evento.setIdEvento(Integer.parseInt(parts[0]));
            eventoDAO.atualizar(evento);
            json(exchange, 200, evento);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 1) {
            eventoDAO.excluir(Integer.parseInt(parts[0]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleOrganizadores(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/organizadores");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, organizadorDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Organizador organizador = readBody(exchange, Organizador.class);
            organizadorDAO.inserir(organizador);
            json(exchange, 201, organizador);
            return;
        }
        if ("PUT".equals(method) && parts.length == 1) {
            Organizador organizador = readBody(exchange, Organizador.class);
            organizador.setIdPessoa(Integer.parseInt(parts[0]));
            organizadorDAO.atualizar(organizador);
            json(exchange, 200, organizador);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 1) {
            organizadorDAO.excluir(Integer.parseInt(parts[0]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleParticipantes(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/participantes");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, participanteDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Participante participante = readBody(exchange, Participante.class);
            participanteDAO.inserir(participante);
            json(exchange, 201, participante);
            return;
        }
        if ("PUT".equals(method) && parts.length == 1) {
            Participante participante = readBody(exchange, Participante.class);
            participante.setIdPessoa(Integer.parseInt(parts[0]));
            participanteDAO.atualizar(participante);
            json(exchange, 200, participante);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 1) {
            participanteDAO.excluir(Integer.parseInt(parts[0]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleOrganiza(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/organiza");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, organizaDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Organiza item = readBody(exchange, Organiza.class);
            organizaDAO.inserir(item);
            json(exchange, 201, item);
            return;
        }
        if ("PUT".equals(method) && parts.length == 2) {
            Organiza item = readBody(exchange, Organiza.class);
            organizaDAO.atualizar(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), item);
            json(exchange, 200, item);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 2) {
            organizaDAO.excluir(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleInscricoes(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/inscricoes");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, inscricaoDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Inscricao inscricao = readBody(exchange, Inscricao.class);
            inscricaoDAO.inserir(inscricao);
            json(exchange, 201, inscricao);
            return;
        }
        if ("PUT".equals(method) && parts.length == 1) {
            Inscricao inscricao = readBody(exchange, Inscricao.class);
            inscricao.setIdInscricao(Integer.parseInt(parts[0]));
            inscricaoDAO.atualizar(inscricao);
            json(exchange, 200, inscricao);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 1) {
            inscricaoDAO.excluir(Integer.parseInt(parts[0]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleAtividades(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/atividades");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, atividadeDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Atividade atividade = readBody(exchange, Atividade.class);
            atividadeDAO.inserir(atividade);
            json(exchange, 201, atividade);
            return;
        }
        if ("PUT".equals(method) && parts.length == 2) {
            Atividade atividade = readBody(exchange, Atividade.class);
            atividade.setIdEvento(Integer.parseInt(parts[0]));
            atividade.setNumAtividade(Integer.parseInt(parts[1]));
            atividadeDAO.atualizar(atividade);
            json(exchange, 200, atividade);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 2) {
            atividadeDAO.excluir(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handlePrestigia(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/prestigia");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, prestigiaDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Prestigia item = readBody(exchange, Prestigia.class);
            prestigiaDAO.inserir(item);
            json(exchange, 201, item);
            return;
        }
        if ("PUT".equals(method) && parts.length == 3) {
            Prestigia item = readBody(exchange, Prestigia.class);
            prestigiaDAO.atualizar(
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]),
                item
            );
            json(exchange, 200, item);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 3) {
            prestigiaDAO.excluir(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleRequer(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String[] parts = pathParts(exchange.getRequestURI(), "/api/requer");
        if ("GET".equals(method) && parts.length == 0) {
            json(exchange, 200, requerDAO.listar());
            return;
        }
        if ("POST".equals(method) && parts.length == 0) {
            Requer item = readBody(exchange, Requer.class);
            requerDAO.inserir(item);
            json(exchange, 201, item);
            return;
        }
        if ("PUT".equals(method) && parts.length == 4) {
            Requer item = readBody(exchange, Requer.class);
            requerDAO.atualizar(
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3]),
                item
            );
            json(exchange, 200, item);
            return;
        }
        if ("DELETE".equals(method) && parts.length == 4) {
            requerDAO.excluir(
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3])
            );
            json(exchange, 200, Map.of("deleted", true));
            return;
        }
        notFound(exchange);
    }

    private void handleStatic(HttpExchange exchange) throws IOException {
        try {
            String rawPath = exchange.getRequestURI().getPath();
            String relativePath = rawPath.equals("/") ? "index.html" : rawPath.substring(1);
            Path requested = resolveStaticPath(relativePath);
            if (!Files.exists(requested) || Files.isDirectory(requested)) {
                requested = webRoot.resolve("index.html");
            }
            byte[] data = Files.readAllBytes(requested);
            exchange.getResponseHeaders().set("Content-Type", contentType(requested));
            exchange.sendResponseHeaders(200, data.length);
            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(data);
            }
        } finally {
            exchange.close();
        }
    }

    private Path resolveStaticPath(String relativePath) {
        if (relativePath.startsWith("assets/")) {
            return webRoot.getParent().resolve(relativePath);
        }
        return webRoot.resolve(relativePath).normalize();
    }

    private String contentType(Path path) {
        String fileName = path.getFileName().toString();
        if (fileName.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (fileName.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        if (fileName.endsWith(".png") || !fileName.contains(".")) {
            return "image/png";
        }
        if (fileName.endsWith(".json")) {
            return "application/json; charset=utf-8";
        }
        return "text/html; charset=utf-8";
    }

    private void withCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private void json(HttpExchange exchange, int status, Object payload) throws IOException {
        withCors(exchange);
        byte[] data = JsonUtil.gson().toJson(payload).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, data.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(data);
        }
    }

    private <T> T readBody(HttpExchange exchange, Class<T> type) throws IOException {
        try (InputStream inputStream = exchange.getRequestBody()) {
            String body = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            return JsonUtil.gson().fromJson(body, type);
        }
    }

    private String[] pathParts(URI uri, String basePath) {
        String path = uri.getPath().substring(basePath.length());
        if (path.isBlank() || "/".equals(path)) {
            return new String[0];
        }
        return path.startsWith("/") ? path.substring(1).split("/") : path.split("/");
    }

    private void notFound(HttpExchange exchange) throws IOException {
        json(exchange, 404, Map.of("error", "Endpoint nao encontrado."));
    }

    @FunctionalInterface
    private interface RouteHandler {
        void handle(HttpExchange exchange) throws Exception;
    }
}
