package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import database.ConexaoSQLite;
import exception.RegraNegocioException;
import model.Carga;
import model.Cotacao;
import model.EmpresaContratante;
import model.PrecificacaoPorDistancia;
import model.SolicitacaoTransporte;
import model.StatusSolicitacao;
import model.TipoCarga;
import repository.CotacaoRepository;
import repository.EmpresaRepository;
import repository.SolicitacaoRepository;

@ExtendWith(MockitoExtension.class)
class SolicitacaoServiceTest {

    @Mock
    private EmpresaRepository empresaRepository;

    @Mock
    private SolicitacaoRepository solicitacaoRepository;

    @Mock
    private CotacaoRepository cotacaoRepository;

    private SolicitacaoService service;

    @BeforeEach
    void setUp() {
        service = new SolicitacaoService(empresaRepository, solicitacaoRepository, cotacaoRepository);
    }

    @Test
    void registrarThrowsWhenRequestDataIsInvalid() {
        SolicitacaoTransporte solicitacao = criarSolicitacao("", "Campinas", -1);

        assertThrows(RegraNegocioException.class, () -> service.registrar(solicitacao));

        verifyNoInteractions(solicitacaoRepository);
    }

    @Test
    void registrarSavesAndReturnsRequestWhenDataIsValid() {
        SolicitacaoTransporte solicitacao = criarSolicitacao("São Paulo", "Campinas", 100);

        SolicitacaoTransporte registrada = service.registrar(solicitacao);

        assertSame(solicitacao, registrada);
        verify(solicitacaoRepository).salvar(solicitacao);
    }

    @Test
    void cotarSavesQuoteAndUpdatesRequestStatus() {
        SolicitacaoTransporte solicitacao = criarSolicitacao("São Paulo", "Campinas", 100);
        PrecificacaoPorDistancia estrategia = new PrecificacaoPorDistancia(
                new BigDecimal("2.50"), new BigDecimal("10.00"));

        try (MockedStatic<ConexaoSQLite> transacao = mockStatic(ConexaoSQLite.class)) {
            transacao.when(() -> ConexaoSQLite.<Cotacao>emTransacao(any()))
                    .thenAnswer(invocation -> invocation.<Supplier<Cotacao>>getArgument(0).get());

            Cotacao cotacao = service.cotar(solicitacao, estrategia, 100);

            assertSame(solicitacao, cotacao.getSolicitacao());
            assertEquals(StatusSolicitacao.COTADA, solicitacao.getStatus());
            verify(cotacaoRepository).salvar(cotacao);
            verify(solicitacaoRepository).atualizarStatus(solicitacao);
        }
    }

    private SolicitacaoTransporte criarSolicitacao(String origem, String destino, double pesoKg) {
        LocalDate hoje = LocalDate.now();
        EmpresaContratante empresa = new EmpresaContratante(
                1, "Empresa", "123", "empresa@example.com", "11999999999", "Empresa Ltda.");
        Carga carga = new Carga("Mercadoria", TipoCarga.GERAL, pesoKg, 2);
        return new SolicitacaoTransporte(empresa, origem, destino, carga,
                hoje.plusDays(1), hoje.plusDays(2), "");
    }
}
