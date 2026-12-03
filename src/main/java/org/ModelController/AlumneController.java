package org.ModelController;

import org.Model.Alumne;
import org.ModelDAO.AlumneDAO;
import org.ModelDAOImpl.AlumneDAOImpl;

public class AlumneController {

    private final AlumneDAO alumneDAO = new AlumneDAOImpl();

    public void altaAlumne(Alumne alumne) {
        alumneDAO.addAlumne(alumne);
    }
    public void baixaAlumne(Alumne alumne) {
        alumneDAO.deleteAlumne(alumne);
    }
    public void actualitzaAlumne(Alumne alumne) {
        alumneDAO.updateAlumne(alumne);
    }
    public void llegirAlumne() {
        alumneDAO.readAlumne();
    }
    public void matricularAlumne(int idAlumne, int idModul) {
        alumneDAO.matricular(idAlumne, idModul);
    }
    public void desmatricularAlumne(int idAlumne, int idModul) {
        alumneDAO.desmatricular(idAlumne, idModul);
    }
}