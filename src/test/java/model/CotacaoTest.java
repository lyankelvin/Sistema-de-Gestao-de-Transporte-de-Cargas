package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import exception.RegraNegocioException;
import interfaces.EstrategiaPrecificacao;

class CotacaoTest {

    @Test
    void aceitarChangesStatusWhenQuoteIsNotExpired() {
        Cotacao cotacao = criarCotacao(new PrecificacaoPorDistancia(
                new BigDecimal("2.50"), new BigDecimal("10.00")), 100);

        cotacao.aceitar();

        assertEquals(StatusCotacao.ACEITA, cotacao.getStatus());
    }

    @Test
    void aceitarThrowsWhenQuoteHasExpired() {
        SolicitacaoTransporte solicitacao = criarSolicitacao();
        EstrategiaPrecificacao estrategia = new PrecificacaoPorDistancia(
                new BigDecimal("2.50"), new BigDecimal("10.00"));
        Cotacao cotacaoExpirada = new Cotacao(7, solicitacao, estrategia,
                LocalDateTime.now().minusDays(8), LocalDate.now().minusDays(1),
                100, 1, new BigDecimal("260.00"), StatusCotacao.PENDENTE);

        assertThrows(RegraNegocioException.class, cotacaoExpirada::aceitar);
        assertEquals(StatusCotacao.PENDENTE, cotacaoExpirada.getStatus());
    }

    @Test
    void constructorRejectsMissingRequestOrPricingStrategy() {
        EstrategiaPrecificacao estrategia = new PrecificacaoPorDistancia(
                new BigDecimal("2.50"), new BigDecimal("10.00"));
        SolicitacaoTransporte solicitacao = criarSolicitacao();

        assertThrows(RegraNegocioException.class, () -> new Cotacao(null, estrategia, 100));
        assertThrows(RegraNegocioException.class, () -> new Cotacao(solicitacao, null, 100));
    }

    @Test
    void calcularValorUsesDistancePricingStrategy() {
        Cotacao cotacao = criarCotacao(new PrecificacaoPorDistancia(
                new BigDecimal("2.50"), new BigDecimal("10.00")), 100);

        assertEquals(0, cotacao.calcularValor().compareTo(new BigDecimal("260.00")));
    }

    @Test
    void calcularValorUsesWeightPricingStrategy() {
        Cotacao cotacao = criarCotacao(new PrecificacaoPorPeso(new BigDecimal("3.25"), 50), 100);

        assertEquals(0, cotacao.calcularValor().compareTo(new BigDecimal("3250.00")));
    }

    @Test
    void calcularValorUsesVolumePricingStrategy() {
        Cotacao cotacao = criarCotacao(new PrecificacaoPorVolume(new BigDecimal("12.50")), 100);

        assertEquals(0, cotacao.calcularValor().compareTo(new BigDecimal("31.25")));
    }

    private Cotacao criarCotacao(EstrategiaPrecificacao estrategia, double distanciaKm) {
        return new Cotacao(criarSolicitacao(), estrategia, distanciaKm);
    }

    private SolicitacaoTransporte criarSolicitacao() {
        LocalDate hoje = LocalDate.now();
        EmpresaContratante empresa = new EmpresaContratante(
                1, "Empresa", "123", "empresa@example.com", "11999999999", "Empresa Ltda.");
        Carga carga = new Carga("Equipamentos", TipoCarga.GERAL, 1000, 2.5);
        return new SolicitacaoTransporte(empresa, "São Paulo", "Campinas", carga,
                hoje.plusDays(1), hoje.plusDays(2), "");
    }
}
