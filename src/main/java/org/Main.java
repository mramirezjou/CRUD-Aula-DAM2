package org;

import io.github.cdimascio.dotenv.Dotenv;
import org.BD.PostgresConnection;
import org.BD.Utils;
import org.ModelView.AlumneView;
import org.ModelView.ModulsProfessionalsView;
import org.ModelView.ProfesorsView;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    private static final String RUTA_BD = "src/main/java/org/BD/";

    // Deduim el tipus de BD de la URL de la connexio principal (URLSQL)
    public static String getDbType() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

        String dbType = dotenv.get("DB_TYPE");
        if (dbType != null && !dbType.isBlank()) {
            return dbType.trim().toLowerCase();
        }

        String url = dotenv.get("URLSQL");
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("Falta URLSQL al fitxer .env");
        }
        url = url.toLowerCase();
        if (url.startsWith("jdbc:mysql:")) return "mysql";
        if (url.startsWith("jdbc:oracle:")) return "oracle";
        if (url.startsWith("jdbc:postgresql:")) return "postgres";
        throw new IllegalStateException("No es pot deduir el tipus de BD de: " + url);
    }

    public static String getScriptCrud(String dbType) {
        switch (dbType) {
            case "oracle":
                return RUTA_BD + "crud.sql";
            case "postgres":
            case "postgresql":
                return RUTA_BD + "crudPostgres.sql";
            case "mysql":
                return RUTA_BD + "crudMysql.sql";
            default:
                throw new IllegalStateException("DB_TYPE no suportat: " + dbType);
        }
    }

    public static boolean existeixTaula(Connection connexio, String taula, String dbType) throws SQLException {
        DatabaseMetaData meta = connexio.getMetaData();
        String catalog = connexio.getCatalog();

        // Segons el SGBD/SO els noms es guarden en majuscules o minuscules: provem les variants
        for (String nom : new String[]{taula, taula.toLowerCase(), taula.toUpperCase()}) {
            try (ResultSet rs = meta.getTables(catalog, null, nom, new String[]{"TABLE"})) {
                if (rs.next()) return true;
            }
        }
        return false;
    }

    public static void executarCrud(Connection connexio, String dbType) throws Exception {
        String script = Files.readString(Path.of(getScriptCrud(dbType)));

        for (String sql : script.split(";")) {
            sql = sql.trim();

            if (!sql.isEmpty()) {
                try (Statement st = connexio.createStatement()) {
                    st.execute(sql);
                } catch (SQLException e) {
                    System.out.println("Error en aquesta sentència:");
                    System.out.println(sql);
                    throw e;
                }
            }
        }

        System.out.println("Taules creades correctament.");
    }

    // Crea (si cal) la taula Alumnes a la BD PostgreSQL, amb la columna moduls (array d'ids)
    public static void preparaAlumnes() {
        Connection con = PostgresConnection.getInstance().getConnection();
        if (con == null) {
            System.out.println("No s'ha pogut connectar a PostgreSQL (alumnes).");
            return;
        }

        try (Statement st = con.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS Alumnes (" +
                    "id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                    "nom VARCHAR(30), " +
                    "cognom VARCHAR(30), " +
                    "carrer VARCHAR(60), " +
                    "numero INTEGER, " +
                    "cp VARCHAR(10), " +
                    "progenitors TEXT[], " +
                    "moduls INTEGER[] DEFAULT '{}')");
            st.execute("ALTER TABLE Alumnes ADD COLUMN IF NOT EXISTS moduls INTEGER[] DEFAULT '{}'");
        } catch (SQLException e) {
            System.out.println("Error en preparar la taula Alumnes: " + e.getMessage());
        }
    }


    // Llegeix una opcio amb nextLine() i la valida (retorna -1 si no es un enter)
    private static int llegirEnter(Scanner input) {
        try {
            return Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void main(String[] args) {

        try (Connection connexio = Utils.getConnection()) {
            if (connexio != null && !connexio.isClosed()) {
                String dbType = getDbType();
                System.out.println("Connexió establerta amb èxit a la BD (" + dbType + ")!");

                if (!existeixTaula(connexio, "Professors", dbType)
                        || !existeixTaula(connexio, "ModulsProfessionals", dbType)) {
                    executarCrud(connexio, dbType);
                } else {
                    System.out.println("Les taules ja existeixen.");
                }
            }
        } catch (Exception e) {
            System.err.println("Error en preparar la BD: " + e.getMessage());
        }

        preparaAlumnes();

        Scanner input = new Scanner(System.in);
        int opcio1;
        int opcio2;
        boolean sortir = false;

        ProfesorsView vistaProfessors = new ProfesorsView();
        ModulsProfessionalsView vistaModulsProfessionals = new ModulsProfessionalsView();
        AlumneView vistaAlumne = new AlumneView();

        while (!sortir) {
            System.out.println("\n--- MENU PRINCIPAL ---");
            System.out.println("1. Gestionar professors");
            System.out.println("2. Gestionar moduls professionals");
            System.out.println("3. Gestionar alumnes");
            System.out.println("4. Sortir");
            System.out.print("Escull una opcio: ");

            opcio1 = llegirEnter(input);

            switch (opcio1) {
                case 1:
                    do {
                        System.out.println("\n--- GESTIONAR PROFESSORS ---");
                        System.out.println("1. Alta");
                        System.out.println("2. Llistar");
                        System.out.println("3. Actualitzar");
                        System.out.println("4. Eliminar");
                        System.out.println("5. Tornar al menu");
                        System.out.print("Escull una opcio: ");

                        opcio2 = llegirEnter(input);

                        switch (opcio2) {
                            case 1:
                                vistaProfessors.demanaProfessor();
                                break;
                            case 2:
                                System.out.println("Llistar professors");
                                vistaProfessors.llegirProfessor();
                                break;
                            case 3:
                                System.out.println("Actualitzar professors");
                                vistaProfessors.actualitzarProfessor();
                                break;
                            case 4:
                                System.out.println("Eliminar professors");
                                vistaProfessors.eliminaProfessor();
                                break;
                            case 5:
                                break;
                            default:
                                System.out.println("Opcio incorrecta");
                        }
                    } while (opcio2 != 5);
                    break;

                case 2:
                    do {
                        System.out.println("\n--- GESTIONAR MODULS PROFESSIONALS ---");
                        System.out.println("1. Alta");
                        System.out.println("2. Llistar");
                        System.out.println("3. Actualitzar");
                        System.out.println("4. Eliminar");
                        System.out.println("5. Tornar al menu");
                        System.out.print("Escull una opcio: ");

                        opcio2 = llegirEnter(input);

                        switch (opcio2) {
                            case 1:
                                vistaModulsProfessionals.demanaModulsProfessionals();
                                break;
                            case 2:
                                vistaModulsProfessionals.consultarModulsProfessionals();
                                break;
                            case 3:
                                vistaModulsProfessionals.actualitzarModulsProfessionals();
                                break;
                            case 4:
                                vistaModulsProfessionals.eliminarModulsProfessionals();
                                break;
                            case 5:
                                break;
                            default:
                                System.out.println("Opcio incorrecta");
                        }
                    } while (opcio2 != 5);
                    break;

                case 3:
                    do {
                        System.out.println("\n--- GESTIONAR ALUMNES ---");
                        System.out.println("1. Alta");
                        System.out.println("2. Llistar");
                        System.out.println("3. Actualitzar");
                        System.out.println("4. Eliminar");
                        System.out.println("5. Matricular");
                        System.out.println("6. Desmatricular");
                        System.out.println("7. Tornar al menu");
                        System.out.print("Escull una opcio: ");

                        opcio2 = llegirEnter(input);

                        switch (opcio2) {
                            case 1:
                                vistaAlumne.demanaAlumne();
                                break;
                            case 2:
                                vistaAlumne.llegirAlumne();
                                break;
                            case 3:
                                vistaAlumne.actualitzarAlumne();
                                break;
                            case 4:
                                vistaAlumne.eliminaAlumne();
                                break;
                            case 5:
                                vistaAlumne.matricularAlumne();
                                break;
                            case 6:
                                vistaAlumne.desmatricularAlumne();
                                break;
                            case 7:
                                break;
                            default:
                                System.out.println("Opcio incorrecta");
                        }
                    } while (opcio2 != 7);
                    break;

                case 4:
                    sortir = true;
                    System.out.println("Sortint del programa...");
                    break;

                default:
                    System.out.println("Opcio incorrecta");
            }
        }
    }
}