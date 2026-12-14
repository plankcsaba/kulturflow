package hu.kulturflow;

import hu.kulturflow.web.KulturFlowWebServer;

public class Main{
    public static void main(String[] args) throws Exception{
        String dbHost = System.getenv().getOrDefault("DB_HOST", "localhost");
        String dbPort = System.getenv().getOrDefault("DB_PORT", "5432");
        String dbName = System.getenv().getOrDefault("DB_NAME", "kulturflow");
        String dbUser = System.getenv().getOrDefault("DB_USER", "kulturflow_user");
        int appPort = Integer.parseInt(System.getenv().getOrDefault("APP_PORT", "8080"));

        System.out.println("KulturFlow modularis monolit elindult.");
        System.out.printf("Adatbazis konfiguracio: jdbc:postgresql://%s:%s/%s (user: %s)%n",
                dbHost, dbPort, dbName, dbUser);

        new KulturFlowWebServer().start(appPort);
        System.out.printf("Webes felulet elerheto: http://localhost:%d%n", appPort);
        Thread.currentThread().join();
    }
}