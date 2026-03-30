package main;

import web.ApiServer;

import java.nio.file.Path;

public class Exec {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("BDPROJ_PORT", "8080"));
        ApiServer server = new ApiServer(Path.of("web"));
        server.start(port);
        System.out.println("BDProj web app running at http://localhost:" + port);
    }
}
