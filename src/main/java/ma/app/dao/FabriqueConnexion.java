package ma.app.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Fournit les connexions JDBC à partir de db.properties (classpath). Seule classe à changer pour un pool. */
public final class FabriqueConnexion {

    private static final String URL;
    private static final String UTILISATEUR;
    private static final String MOT_DE_PASSE;

    static {
        Properties props = new Properties();
        try (InputStream in = FabriqueConnexion.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties introuvable dans le classpath "
                        + "(copiez db.properties.example vers src/main/resources/db.properties)");
            }
            props.load(in);
            Class.forName(props.getProperty("driver", "com.mysql.cj.jdbc.Driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
        URL = props.getProperty("url");
        UTILISATEUR = props.getProperty("user");
        MOT_DE_PASSE = props.getProperty("password");
    }

    private FabriqueConnexion() {}

    public static Connection obtenir() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
