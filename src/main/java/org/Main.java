package org;

import io.github.cdimascio.dotenv.Dotenv;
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

    public static String getDbType() {
        Dotenv dotenv = Dotenv.load();
        String dbType = dotenv.get("DB_TYPE");
        if (dbType == null || dbType.isBlank()) {
            throw new IllegalStateException("Falta DB_TYPE al fitxer .env (oracle, postgres o mysql)");
        }
        return dbType.trim().toLowerCase();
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

        // Oracle guarda els noms en majúscules; Postgres en minúscules
        String nomTaula = (dbType.equals("postgres") || dbType.equals("postgresql"))
                ? taula.toLowerCase()
                : taula.toUpperCase();

        try (ResultSet rs = meta.getTables(null, null, nomTaula, new String[]{"TABLE"})) {
            return rs.next();
        }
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


    public static void main(String[] args) {

        try (Connection connexio = Utils.getConnection()) {
            if (connexio != null && !connexio.isClosed()) {
                String dbType = getDbType();
                System.out.println("Connexió establerta amb èxit a la BD (" + dbType + ")!");

                if (!existeixTaula(connexio, "PROFESSORS", dbType)) {
                    executarCrud(connexio, dbType);
                } else {
                    System.out.println("Les taules ja existeixen.");
                }
            }
        } catch (Exception e) {
            System.err.println("Error en preparar la BD: " + e.getMessage());
        }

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

            opcio1 = input.nextInt();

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

                        opcio2 = input.nextInt();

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

                        opcio2 = input.nextInt();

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
                        System.out.println("6. Tornar al menu");
                        System.out.print("Escull una opcio: ");

                        opcio2 = input.nextInt();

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
                                //System.out.println("Matricular alumne");
                                System.out.println("No implementat de moment");
                                break;
                            case 6:
                                break;
                            default:
                                System.out.println("Opcio incorrecta");
                        }
                    } while (opcio2 != 6);
                    break;

                case 4:
                    sortir = true;
                    System.out.println("Sortint del programa...");
                    break;

                default:
                    System.out.println("Opcio incorrecta");
            }
        }

        input.close();
    }
}