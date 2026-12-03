package org.ModelDAO;

import org.Model.Alumne;

public interface AlumneDAO {

    void addAlumne(Alumne alumne);
    void readAlumne();
    void deleteAlumne(Alumne alumne);
    void updateAlumne(Alumne alumne);
    void matricular(int idAlumne, int idModul);
    void desmatricular(int idAlumne, int idModul);

}