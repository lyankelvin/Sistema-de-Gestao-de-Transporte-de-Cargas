package model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import exception.RegraNegocioException;

class AlocacaoTest {

    @Test
    void validarReturnsTrueWhenVehicleAndDriverAreAvailableAndCompatible() {
        Alocacao alocacao = criarAlocacao(true, LocalDate.now().plusDays(1));

        assertTrue(alocacao.validar());
    }

    @Test
    void validarReturnsFalseWhenDriverIsOccupied() {
        Alocacao alocacao = criarAlocacao(false, LocalDate.now().plusDays(1));

        assertFalse(alocacao.validar());
    }

    @Test
    void validarReturnsFalseWhenDriversLicenseIsExpired() {
        Alocacao alocacao = criarAlocacao(true, LocalDate.now().minusDays(1));

        assertFalse(alocacao.validar());
    }

    @Test
    void confirmarAllocatesVehicleAndOccupiesDriver() {
        Alocacao alocacao = criarAlocacao(true, LocalDate.now().plusDays(1));

        alocacao.confirmar();

        assertTrue(alocacao.isAtiva());
        assertNotNull(alocacao.getDataAlocacao());
        assertFalse(alocacao.getVeiculo().estaDisponivel());
        assertFalse(alocacao.getMotorista().estaDisponivel());
    }

    @Test
    void confirmarThrowsWhenDriverIsOccupied() {
        Alocacao alocacao = criarAlocacao(false, LocalDate.now().plusDays(1));

        assertThrows(RegraNegocioException.class, alocacao::confirmar);
        assertFalse(alocacao.isAtiva());
        assertTrue(alocacao.getVeiculo().estaDisponivel());
    }

    @Test
    void confirmarThrowsWhenDriversLicenseIsExpired() {
        Alocacao alocacao = criarAlocacao(true, LocalDate.now().minusDays(1));

        assertThrows(RegraNegocioException.class, alocacao::confirmar);
        assertFalse(alocacao.isAtiva());
        assertTrue(alocacao.getVeiculo().estaDisponivel());
        assertTrue(alocacao.getMotorista().estaDisponivel());
    }

    private Alocacao criarAlocacao(boolean motoristaDisponivel, LocalDate validadeCnh) {
        Veiculo veiculo = new Van(1, "ABC1D23", "Van", 1000, 10,
                StatusVeiculo.DISPONIVEL, false);
        Motorista motorista = new Motorista(1, "Motorista", "123", "motorista@example.com",
                "11999999999", "12345678900", CategoriaCnh.B, validadeCnh, motoristaDisponivel);
        return new Alocacao(veiculo, motorista);
    }
}
