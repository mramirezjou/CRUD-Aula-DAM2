package org.ModelDAO;

import org.Model.ModulsProfessionals;

public interface ModulsProfessionalsDAO {
    void addDam2(ModulsProfessionals modulsProfessionals);

    void readDam2(ModulsProfessionals modulsProfessionals);

    void deleteDam2(ModulsProfessionals modulsProfessionals);
    void updateDam2(ModulsProfessionals modulsProfessionals);

    // Retorna el mòdul amb aquest id o null si no existeix
    ModulsProfessionals findById(int id);
}