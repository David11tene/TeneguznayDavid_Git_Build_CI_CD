package ec.edu.espe.teneguznaydavid.service;

import ec.edu.espe.teneguznaydavid.dto.LoanResponse;
import ec.edu.espe.teneguznaydavid.exception.BusinessRuleException;
import ec.edu.espe.teneguznaydavid.exception.ValidationException;
import ec.edu.espe.teneguznaydavid.model.EquipmentLoan;
import ec.edu.espe.teneguznaydavid.repository.LoanRepository;

import java.util.UUID;

public class LoanService {
    private final LoanRepository loanRepository;
    private final EquipmentPolicyClient equipmentPolicyClient;

    public LoanService(LoanRepository loanRepository, EquipmentPolicyClient equipmentPolicyClient) {
        this.loanRepository = loanRepository;
        this.equipmentPolicyClient = equipmentPolicyClient;
    }

    public LoanResponse createLoan(String equipmentCode, String borrowerEmail, int loanDays) {

        if (equipmentCode == null || equipmentCode.trim().isEmpty()) {
            throw new ValidationException("Codigo de equipo no puede ser nulo ni vacio");
        }

        if (borrowerEmail == null || !borrowerEmail.contains("@")) {
            throw new ValidationException("Formato de email invalido");
        }

        if (loanDays < 1 || loanDays > 15) {
            throw new ValidationException("Dias fuera de rango debe ser entre 1 a 15 dias");
        }

        if (equipmentPolicyClient.isUserBlocked(borrowerEmail)) {
            throw new BusinessRuleException("Usuario bloqueado");
        }

        if (loanRepository.existsByEquipmentCode(equipmentCode)) {
            throw new BusinessRuleException("Equipo prestado");
        }

        // Crear la entidad
        EquipmentLoan loan = new EquipmentLoan(equipmentCode, borrowerEmail, loanDays);
        loan.setStatus("APPROVED");

        // Almacenar el préstamo
        EquipmentLoan savedLoan = loanRepository.save(loan);

        // Generar un código de aprobación
        String approvalCode = "APR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Retornar la respuesta
        return new LoanResponse(savedLoan.getId(), approvalCode);
    }
}
