package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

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
import model.Carga;
import model.Contrato;
import model.Cotacao;
import model.EmpresaContratante;
import model.PrecificacaoPorDistancia;
import model.SolicitacaoTransporte;
import model.StatusContrato;
import model.StatusCotacao;
import model.StatusSolicitacao;
import model.TipoCarga;
import repository.ContratoRepository;
import repository.CotacaoRepository;
import repository.SolicitacaoRepository;

@ExtendWith(MockitoExtension.class)
class ContratoServiceTest {

    @Mock
    private CotacaoRepository cotacaoRepository;

    @Mock
    private ContratoRepository contratoRepository;

    @Mock
    private SolicitacaoRepository solicitacaoRepository;

    private ContratoService service;

    @BeforeEach
    void setUp() {
        service = new ContratoService(cotacaoRepository, contratoRepository, solicitacaoRepository);
    }

    @Test
    void confirmarContratacaoAcceptsQuoteAndSavesActiveContract() {
        SolicitacaoTransporte solicitacao = criarSolicitacao();
        Cotacao cotacao = solicitacao.gerarCotacao(
                new PrecificacaoPorDistancia(new BigDecimal("2.50"), new BigDecimal("10.00")), 100);
        cotacao.setId(12);

        try (MockedStatic<ConexaoSQLite> transacao = mockStatic(ConexaoSQLite.class)) {
            transacao.when(() -> ConexaoSQLite.<Contrato>emTransacao(any()))
                    .thenAnswer(invocation -> invocation.<Supplier<Contrato>>getArgument(0).get());

            Contrato contrato = service.confirmarContratacao(cotacao);

            assertEquals(StatusCotacao.ACEITA, cotacao.getStatus());
            assertEquals(StatusContrato.ATIVO, contrato.getStatus());
            assertEquals(StatusSolicitacao.CONTRATADA, solicitacao.getStatus());
            assertNotNull(contrato.getDataContratacao());
            verify(cotacaoRepository).atualizarStatus(cotacao);
            verify(contratoRepository).salvar(contrato);
            verify(solicitacaoRepository).atualizarStatus(solicitacao);
        }
    }

    private SolicitacaoTransporte criarSolicitacao() {
        LocalDate hoje = LocalDate.now();
        EmpresaContratante empresa = new EmpresaContratante(
                1, "Empresa", "123", "empresa@example.com", "11999999999", "Empresa Ltda.");
        Carga carga = new Carga("Mercadoria", TipoCarga.GERAL, 100, 2);
        return new SolicitacaoTransporte(empresa, "São Paulo", "Campinas", carga,
                hoje.plusDays(1), hoje.plusDays(2), "");
    }
}
