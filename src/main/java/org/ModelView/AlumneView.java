package org.ModelView;

import org.Model.Alumne;
import org.ModelController.AlumneController;

import java.util.ArrayList;
import java.util.Scanner;

public class AlumneView {

    private Scanner input = new Scanner(System.in);
    private AlumneController controller = new AlumneController();

    // Llegeix un enter per consola i repeteix la pregunta fins que sigui vàlid
    private int demanaEnter(String missatge) {
        while (true) {
            System.out.println(missatge);
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Valor incorrecte, ha de ser un enter.");
            }
        }
    }

    // Llegeix els progenitors separats per comes
    private ArrayList<String> demanaProgenitors() {
        System.out.println("Introdueix els progenitors separats per comes:");
        ArrayList<String> progenitors = new ArrayList<>();
        for (String p : input.nextLine().split(",")) {
            if (!p.trim().isEmpty()) {
                progenitors.add(p.trim());
            }
        }
        return progenitors;
    }

    public void demanaAlumne() {
        System.out.println("Introdueix el nom de l'alumne:");
        String nom = input.nextLine();

        System.out.println("Introdueix el cognom de l'alumne:");
        String cognom = input.nextLine();

        System.out.println("Introdueix el carrer:");
        String carrer = input.nextLine();

        int numero = demanaEnter("Introdueix el numero:");

        System.out.println("Introdueix el codi postal:");
        String cp = input.nextLine();

        ArrayList<String> progenitors = demanaProgenitors();

        Alumne alumne = new Alumne(nom, cognom, carrer, numero, cp, progenitors);

        controller.altaAlumne(alumne);
    }

    public void eliminaAlumne() {
        int id = demanaEnter("Introdueix l'id de l'alumne a eliminar:");

        Alumne alumne = new Alumne(id, null, null, null, 0, null, new ArrayList<>());

        controller.baixaAlumne(alumne);
    }

    public void actualitzarAlumne() {
        int id = demanaEnter("Introdueix l'id de l'alumne a actualitzar:");

        System.out.println("Introdueix el nou nom:");
        String nom = input.nextLine();

        System.out.println("Introdueix el nou cognom:");
        String cognom = input.nextLine();

        System.out.println("Introdueix el nou carrer:");
        String carrer = input.nextLine();

        int numero = demanaEnter("Introdueix el nou numero:");

        System.out.println("Introdueix el nou codi postal:");
        String cp = input.nextLine();

        ArrayList<String> progenitors = demanaProgenitors();

        Alumne alumne = new Alumne(id, nom, cognom, carrer, numero, cp, progenitors);

        controller.actualitzaAlumne(alumne);
    }

    public void llegirAlumne() {
        controller.llegirAlumne();
    }

    public void matricularAlumne() {
        int idAlumne = demanaEnter("Introdueix l'id de l'alumne a matricular:");
        int idModul = demanaEnter("Introdueix l'id del modul professional:");

        controller.matricularAlumne(idAlumne, idModul);
    }

    public void desmatricularAlumne() {
        int idAlumne = demanaEnter("Introdueix l'id de l'alumne a desmatricular:");
        int idModul = demanaEnter("Introdueix l'id del modul professional:");

        controller.desmatricularAlumne(idAlumne, idModul);
    }
}