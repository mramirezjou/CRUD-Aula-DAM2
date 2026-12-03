package org.ModelView;

import org.Model.ModulsProfessionals;
import org.ModelController.ModulsProfessionalsController;

import java.util.Scanner;

public class ModulsProfessionalsView {

    private final Scanner input = new Scanner(System.in);
    private final ModulsProfessionalsController controller = new ModulsProfessionalsController();

    // Llegeix un enter amb nextLine() per no deixar salts de línia al buffer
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

    public void demanaModulsProfessionals() {
        System.out.println("Introdueix el nom del modul:");
        String nom = input.nextLine();

        int idProfessor = demanaEnter("Introdueix el id del professor:");

        controller.altaModul(new ModulsProfessionals(nom, idProfessor));
    }

    public void eliminarModulsProfessionals() {
        int id = demanaEnter("Introdueix el id del modul:");

        controller.baixaModul(new ModulsProfessionals(id));
    }

    public void consultarModulsProfessionals() {
        controller.llegirModul(new ModulsProfessionals());
    }

    public void actualitzarModulsProfessionals() {
        int idModul = demanaEnter("Introdueix el id del modul que vols actualitzar:");

        System.out.println("Introdueix el nom del modul:");
        String nom = input.nextLine();

        int idProfessor = demanaEnter("Introdueix el id del professor:");

        controller.actualitzaModul(new ModulsProfessionals(idModul, nom, idProfessor));
    }
}