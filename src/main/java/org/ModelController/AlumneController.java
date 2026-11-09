package org.ModelController;

import org.Model.Alumne;
import org.ModelDAO.AlumneDAO;
import org.ModelDAOImpl.AlumneDAOImpl;

import java.util.List;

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
    public void llegirAlumne() {alumneDAO.readAlumne();}

}
