package ec.edu.espe.teneguznaydavid.repository;

import ec.edu.espe.teneguznaydavid.model.EquipmentLoan;

public interface LoanRepository {
    EquipmentLoan save(EquipmentLoan loan);
    boolean existsByEquipmentCode(String equipmentCode);
}
