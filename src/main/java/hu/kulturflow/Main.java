package hu.kulturflow;

public class Main{
    public static void main(String[] args){
        String dbHost = System.getenv().getOrDefault("DB_HOST", "localhost");
        String dbPort = System.getenv().getOrDefault("DB_PORT", "5432");
        String dbName = System.getenv().getOrDefault("DB_NAME", "kulturflow");
        String dbUser = System.getenv().getOrDefault("DB_USER", "kulturflow_user");

        System.out.println("KulturFlow modularis monolit elindult.");
        System.out.printf("Adatbazis konfiguracio: jdbc:postgresql://%s:%s/%s (user: %s)%n",
                dbHost, dbPort, dbName, dbUser);
    }
}