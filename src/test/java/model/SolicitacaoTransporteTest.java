package model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class SolicitacaoTransporteTest {

    @Test
    void getErrosValidacaoReturnsEmptyListForValidRequest() {
        SolicitacaoTransporte solicitacao = criarSolicitacaoValida();

        assertTrue(solicitacao.getErrosValidacao().isEmpty());
    }

    @Test
    void validarDadosReturnsTrueForValidRequest() {
        assertTrue(criarSolicitacaoValida().validarDados());
    }

    @Test
    void getErrosValidacaoReportsPickupDateInThePast() {
        LocalDate hoje = LocalDate.now();
        SolicitacaoTransporte solicitacao = criarSolicitacao(
                new EmpresaContratante(1, "Empresa", "123", "empresa@example.com", "11999999999", "Empresa Ltda."),
                "São Paulo", "Campinas",
                new Carga("Equipamentos", TipoCarga.GERAL, 100, 2),
                hoje.minusDays(1), hoje.plusDays(2));

        assertEquals(List.of("Data de coleta não pode estar no passado."),
                solicitacao.getErrosValidacao());
        assertFalse(solicitacao.validarDados());
    }

    @Test
    void getErrosValidacaoReportsDeliveryDeadlineBeforePickupDate() {
        LocalDate hoje = LocalDate.now();
        SolicitacaoTransporte solicitacao = criarSolicitacao(
                new EmpresaContratante(1, "Empresa", "123", "empresa@example.com", "11999999999", "Empresa Ltda."),
                "São Paulo", "Campinas",
                new Carga("Equipamentos", TipoCarga.GERAL, 100, 2),
                hoje.plusDays(1), hoje);

        assertEquals(List.of("Prazo de entrega não pode ser anterior à data de coleta."),
                solicitacao.getErrosValidacao());
        assertFalse(solicitacao.validarDados());
    }

    @Test
    void getErrosValidacaoReportsNegativeCargoWeight() {
        LocalDate hoje = LocalDate.now();
        SolicitacaoTransporte solicitacao = criarSolicitacao(
                new EmpresaContratante(1, "Empresa", "123", "empresa@example.com", "11999999999", "Empresa Ltda."),
                "São Paulo", "Campinas",
                new Carga("Equipamentos", TipoCarga.GERAL, -1, 2),
                hoje.plusDays(1), hoje.plusDays(2));

        assertEquals(List.of("Peso da carga deve ser maior que zero."),
                solicitacao.getErrosValidacao());
        assertFalse(solicitacao.validarDados());
    }

    @Test
    void getErrosValidacaoReportsMissingCargoType() {
        LocalDate hoje = LocalDate.now();
        SolicitacaoTransporte solicitacao = criarSolicitacao(
                new EmpresaContratante(1, "Empresa", "123", "empresa@example.com", "11999999999", "Empresa Ltda."),
                "São Paulo", "Campinas",
                new Carga("Equipamentos", null, 100, 2),
                hoje.plusDays(1), hoje.plusDays(2));

        assertEquals(List.of("Tipo da carga é obrigatório."), solicitacao.getErrosValidacao());
        assertFalse(solicitacao.validarDados());
    }

    @Test
    void getErrosValidacaoReportsMissingRequiredFields() {
        LocalDate hoje = LocalDate.now();
        SolicitacaoTransporte solicitacao = criarSolicitacao(
                null, "  ", "",
                new Carga("  ", TipoCarga.GERAL, 100, 2),
                hoje.plusDays(1), hoje.plusDays(2));

        assertAll(
                () -> assertEquals(4, solicitacao.getErrosValidacao().size()),
                () -> assertTrue(solicitacao.getErrosValidacao()
                        .contains("Empresa solicitante não informada.")),
                () -> assertTrue(solicitacao.getErrosValidacao().contains("Origem é obrigatória.")),
                () -> assertTrue(solicitacao.getErrosValidacao().contains("Destino é obrigatório.")),
                () -> assertTrue(solicitacao.getErrosValidacao()
                        .contains("Descrição da carga é obrigatória.")),
                () -> assertFalse(solicitacao.validarDados()));
    }

    private SolicitacaoTransporte criarSolicitacaoValida() {
        LocalDate hoje = LocalDate.now();
        return criarSolicitacao(
                new EmpresaContratante(1, "Empresa", "123", "empresa@example.com", "11999999999", "Empresa Ltda."),
                "São Paulo", "Campinas",
                new Carga("Equipamentos", TipoCarga.GERAL, 100, 2),
                hoje.plusDays(1), hoje.plusDays(2));
    }

    private SolicitacaoTransporte criarSolicitacao(EmpresaContratante solicitante, String origem,
                                                   String destino, Carga carga, LocalDate coleta,
                                                   LocalDate prazo) {
        return new SolicitacaoTransporte(solicitante, origem, destino, carga, coleta, prazo, "");
    }
}
