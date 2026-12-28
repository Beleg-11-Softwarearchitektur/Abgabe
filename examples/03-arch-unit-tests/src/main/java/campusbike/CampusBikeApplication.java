package campusbike;

import de.campusbike.adapter.in.web.CampusBikeHttpServer;
import de.campusbike.adapter.out.persistence.PostgresCampusBikeRepository;
import de.campusbike.application.service.CampusBikeService;
import java.io.IOException;

public final class CampusBikeApplication {
    private CampusBikeApplication() {}

    public static void main(String[] args) throws IOException {
        String url = System.getenv().getOrDefault("DATABASE_URL", "jdbc:postgresql://localhost:5432/campusbike");
        String user = requiredEnvironment("DATABASE_USER");
        String password = requiredEnvironment("DATABASE_PASSWORD");
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

        PostgresCampusBikeRepository repository = new PostgresCampusBikeRepository(url, user, password);
        repository.initializeSchema();
        CampusBikeHttpServer server = new CampusBikeHttpServer(port, new CampusBikeService(repository));
        Runtime.getRuntime().addShutdownHook(new Thread(server::close));
        server.start();
        System.out.println("CampusBike API läuft auf Port " + server.port());
    }

    private static String requiredEnvironment(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException("Umgebungsvariable " + name + " ist erforderlich.");
        return value;
    }
}
