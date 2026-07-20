package ec.edu.espe.teneguznaydavid.service;

import ec.edu.espe.teneguznaydavid.dto.LoanResponse;
import ec.edu.espe.teneguznaydavid.exception.BusinessRuleException;
import ec.edu.espe.teneguznaydavid.exception.ValidationException;
import ec.edu.espe.teneguznaydavid.model.EquipmentLoan;
import ec.edu.espe.teneguznaydavid.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoanServiceTest {

    private LoanRepository loanRepository;
    private EquipmentPolicyClient equipmentPolicyClient;
    private LoanService loanService;

    @BeforeEach
    void setUp() {
        loanRepository = mock(LoanRepository.class);
        equipmentPolicyClient = mock(EquipmentPolicyClient.class);
        loanService = new LoanService(loanRepository, equipmentPolicyClient);
    }

    @Test
    void testCreacionPrestamo_Exitosa() {
        // Arrange
        String equipmentCode = "EQI-TENEGUZNAY";
        String borrowerEmail = "david@espe.edu.ec";
        int loanDays = 10;

        when(equipmentPolicyClient.isUserBlocked(borrowerEmail)).thenReturn(false);
        when(loanRepository.existsByEquipmentCode(equipmentCode)).thenReturn(false);
        when(loanRepository.save(any(EquipmentLoan.class)))
                .thenAnswer(invocation -> {
            EquipmentLoan loan = invocation.getArgument(0);
            return loan;
        });

        // Act
        LoanResponse response = loanService.createLoan(equipmentCode, borrowerEmail, loanDays);

        // Assert
        // 1 respuesta obtenida
        assertNotNull(response);
        assertNotNull(response.getLoanId());
        
        // 2 código de aprobación
        assertNotNull(response.getApprovalCode());
        assertTrue(response.getApprovalCode().startsWith("APR-"));

        // 3 almacenamiento del préstamo.
        ArgumentCaptor<EquipmentLoan> loanCaptor = ArgumentCaptor.forClass(EquipmentLoan.class);
        verify(loanRepository).save(loanCaptor.capture());
        EquipmentLoan savedLoan = loanCaptor.getValue();

        assertEquals(equipmentCode, savedLoan.getEquipmentCode());
        assertEquals(borrowerEmail, savedLoan.getBorrowerEmail());
        assertEquals(loanDays, savedLoan.getLoanDays());
        assertEquals("APPROVED", savedLoan.getStatus());
    }


    @Test
    void testCreacionPrestamo_EmailInvalido() {
        // Arrange
        String equipmentCode = "EQ-TENEGUZNAY";
        String invalidEmail = "david.espe.edu.ec";
        int loanDays = 10;

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            loanService.createLoan(equipmentCode, invalidEmail, loanDays);
        });

        assertEquals("Formato de email invalido", exception.getMessage());
        verifyNoInteractions(loanRepository, equipmentPolicyClient);
    }


    @Test
    void testCreacionPrestamo_DiasFueraDeRango() {
        // Arrange
        String equipmentCode = "EQ-TENEGUZNAY";
        String borrowerEmail = "david@espe.edu.ec";
        int invalidLoanDays = 20;

        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            loanService.createLoan(equipmentCode, borrowerEmail, invalidLoanDays);
        });

        assertEquals("Dias fuera de rango debe ser entre 1 a 15 dias", exception.getMessage());
        verifyNoInteractions(loanRepository, equipmentPolicyClient);
    }

    @Test
    void testCreacionPrestamo_EquipoPrestado() {
        // Arrange
        String equipmentCode = "EQ-TENEGUZNAY";
        String borrowerEmail = "david@espe.edu.ec";
        int loanDays = 10;

        when(equipmentPolicyClient.isUserBlocked(borrowerEmail)).thenReturn(false);
        when(loanRepository.existsByEquipmentCode(equipmentCode)).thenReturn(true);

        // Act & Assert
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            loanService.createLoan(equipmentCode, borrowerEmail, loanDays);
        });

        assertEquals("Equipo prestado", exception.getMessage());
        verify(equipmentPolicyClient).isUserBlocked(borrowerEmail);
        verify(loanRepository).existsByEquipmentCode(equipmentCode);
        verify(loanRepository, never()).save(any(EquipmentLoan.class));
    }
}
