package model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import exception.RegraNegocioException;

class VeiculoTest {

    @Test
    void suportaCargaRejectsRefrigeratedCargoForVehicleWithoutRefrigeration() {
        Veiculo veiculo = criarVan(false);
        Carga cargaRefrigerada = new Carga("Alimentos", TipoCarga.REFRIGERADA, 100, 1);

        assertFalse(veiculo.suportaCarga(cargaRefrigerada));
    }

    @Test
    void suportaCargaAcceptsRefrigeratedCargoForRefrigeratedVehicle() {
        Veiculo veiculo = criarVan(true);
        Carga cargaRefrigerada = new Carga("Alimentos", TipoCarga.REFRIGERADA, 100, 1);

        assertTrue(veiculo.suportaCarga(cargaRefrigerada));
    }

    @Test
    void suportaCargaChecksVehicleCapacity() {
        Veiculo veiculo = criarVan(true);
        Carga cargaAcimaDaCapacidade = new Carga("Alimentos", TipoCarga.GERAL, 1001, 1);

        assertFalse(veiculo.suportaCarga(cargaAcimaDaCapacidade));
    }

    @Test
    void suportaCargaThrowsWhenCargoIsMissing() {
        Veiculo veiculo = criarVan(true);

        assertThrows(RegraNegocioException.class, () -> veiculo.suportaCarga(null));
    }

    private Veiculo criarVan(boolean possuiRefrigeracao) {
        return new Van(1, "ABC1D23", "Van", 1000, 10,
                StatusVeiculo.DISPONIVEL, possuiRefrigeracao);
    }
}
