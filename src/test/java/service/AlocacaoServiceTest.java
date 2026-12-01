package service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import model.Alocacao;
import model.Carga;
import model.CategoriaCnh;
import model.Contrato;
import model.Cotacao;
import model.EmpresaContratante;
import model.Motorista;
import model.OrdemTransporte;
import model.PrecificacaoPorDistancia;
import model.SolicitacaoTransporte;
import model.StatusVeiculo;
import model.TipoCarga;
import model.Van;
import model.Veiculo;
import repository.MotoristaRepository;
import repository.OrdemTransporteRepository;
import repository.VeiculoRepository;

@ExtendWith(MockitoExtension.class)
class AlocacaoServiceTest {

    @Mock
    private OrdemTransporteRepository ordemRepository;

    @Mock
    private VeiculoRepository veiculoRepository;

    @Mock
    private MotoristaRepository motoristaRepository;

    private AlocacaoService service;

    @BeforeEach
    void setUp() {
        service = new AlocacaoService(ordemRepository, veiculoRepository, motoristaRepository);
    }

    @Test
    void alocarThrowsWhenVehicleIsInMaintenance() {
        OrdemTransporte ordem = criarOrdemPlanejada();
        Veiculo veiculo = criarVeiculo(StatusVeiculo.EM_MANUTENCAO);
        Motorista motorista = criarMotorista();

        try (MockedStatic<ConexaoSQLite> transacao = mockStatic(ConexaoSQLite.class)) {
            transacao.when(() -> ConexaoSQLite.<Alocacao>emTransacao(any()))
                    .thenAnswer(invocation -> invocation.<Supplier<Alocacao>>getArgument(0).get());

            assertThrows(RegraNegocioException.class, () -> service.alocar(ordem, veiculo, motorista));
        }

        verifyNoInteractions(ordemRepository, veiculoRepository, motoristaRepository);
    }

    @Test
    void alocarUpdatesOrderVehicleAndDriverOnSuccess() {
        OrdemTransporte ordem = criarOrdemPlanejada();
        Veiculo veiculo = criarVeiculo(StatusVeiculo.DISPONIVEL);
        Motorista motorista = criarMotorista();

        try (MockedStatic<ConexaoSQLite> transacao = mockStatic(ConexaoSQLite.class)) {
            transacao.when(() -> ConexaoSQLite.<Alocacao>emTransacao(any()))
                    .thenAnswer(invocation -> invocation.<Supplier<Alocacao>>getArgument(0).get());

            Alocacao alocacao = service.alocar(ordem, veiculo, motorista);

            assertTrue(alocacao.isAtiva());
            verify(ordemRepository).atualizar(ordem);
            verify(veiculoRepository).atualizarStatus(veiculo);
            verify(motoristaRepository).atualizarDisponibilidade(motorista);
        }
    }

    private OrdemTransporte criarOrdemPlanejada() {
        LocalDate hoje = LocalDate.now();
        EmpresaContratante empresa = new EmpresaContratante(
                1, "Empresa", "123", "empresa@example.com", "11999999999", "Empresa Ltda.");
        Carga carga = new Carga("Mercadoria", TipoCarga.GERAL, 100, 2);
        SolicitacaoTransporte solicitacao = new SolicitacaoTransporte(
                empresa, "São Paulo", "Campinas", carga, hoje.plusDays(1), hoje.plusDays(2), "");
        Cotacao cotacao = solicitacao.gerarCotacao(
                new PrecificacaoPorDistancia(new BigDecimal("2.50"), new BigDecimal("10.00")), 100);
        cotacao.aceitar();
        Contrato contrato = new Contrato(cotacao);
        contrato.confirmar();
        OrdemTransporte ordem = new OrdemTransporte("OT-00001", contrato);
        ordem.planejar();
        return ordem;
    }

    private Veiculo criarVeiculo(StatusVeiculo status) {
        return new Van(1, "ABC1D23", "Van", 1000, 10, status, false);
    }

    private Motorista criarMotorista() {
        return new Motorista(1, "Motorista", "123", "motorista@example.com",
                "11999999999", "12345678900", CategoriaCnh.B, LocalDate.now().plusDays(30), true);
    }
}
