package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import exception.RegraNegocioException;

public class OrdemTransporte {

    private static final int HORA_SAIDA_PADRAO = 8;

    private int id;
    private final String numero;
    private final Contrato contrato;
    private LocalDate dataPlanejada;
    private LocalDateTime previsaoChegada;
    private Rota rota;
    private Alocacao alocacao;
    private StatusOrdemTransporte status;

    public OrdemTransporte(String numero, Contrato contrato) {
        if (numero == null || numero.trim().isEmpty()) {
            throw new RegraNegocioException("Número da ordem de transporte não informado.");
        }
        if (contrato == null) {
            throw new RegraNegocioException("Contrato não informado para criar a ordem de transporte.");
        }
        this.numero = numero;
        this.contrato = contrato;
    }

    /** Ordem reconstruída a partir do banco (sem alocação: só ordens planejadas são consultadas). */
    public OrdemTransporte(int id, String numero, Contrato contrato, LocalDate dataPlanejada,
                           LocalDateTime previsaoChegada, Rota rota, StatusOrdemTransporte status) {
        if (numero == null || numero.trim().isEmpty()) {
            throw new RegraNegocioException("Número da ordem de transporte não informado.");
        }
        if (contrato == null) {
            throw new RegraNegocioException("Contrato não informado para reconstruir a ordem de transporte.");
        }
        this.id = id;
        this.numero = numero;
        this.contrato = contrato;
        this.dataPlanejada = dataPlanejada;
        this.previsaoChegada = previsaoChegada;
        this.rota = rota;
        this.status = status;
    }

    /** Define rota, data de saída e previsão de chegada com base na solicitação contratada. */
    public void planejar() {
        if (contrato.getStatus() != StatusContrato.ATIVO) {
            throw new RegraNegocioException("Somente contratos ativos podem ter a operação planejada.");
        }
        Cotacao cotacao = contrato.getCotacao();
        SolicitacaoTransporte solicitacao = cotacao.getSolicitacao();
        if (!solicitacao.validarDados()) {
            throw new RegraNegocioException("Não é possível planejar a ordem: solicitação contém dados inválidos.");
        }
        this.rota = new Rota(solicitacao.getOrigem(), solicitacao.getDestino(), cotacao.getDistanciaKm());
        this.dataPlanejada = solicitacao.getDataColetaDesejada();
        this.previsaoChegada = calcularPrevisaoChegada();
        this.status = StatusOrdemTransporte.PLANEJADA;
    }

    public LocalDateTime calcularPrevisaoChegada() {
        return rota.calcularPrevisaoChegada(dataPlanejada.atTime(HORA_SAIDA_PADRAO, 0));
    }

    public void alocarRecursos(Alocacao nova) {
        if (status != StatusOrdemTransporte.PLANEJADA) {
            throw new RegraNegocioException("A ordem " + numero + " não está aguardando alocação.");
        }
        if (nova == null) {
            throw new RegraNegocioException("Alocação não informada para a ordem " + numero + ".");
        }
        Veiculo veiculo = nova.getVeiculo();
        Motorista motorista = nova.getMotorista();
        if (!veiculo.estaDisponivel()) {
            throw new RegraNegocioException("Veículo " + veiculo.getPlaca() + " indisponível (" + veiculo.getStatus() + ").");
        }
        if (!veiculo.suportaCarga(getCarga())) {
            throw new RegraNegocioException("Veículo " + veiculo.getPlaca() + " não suporta esta carga (peso, volume ou tipo).");
        }
        if (!motorista.estaDisponivel()) {
            throw new RegraNegocioException("Motorista " + motorista.getNome() + " indisponível.");
        }
        if (!motorista.habilitadoPara(veiculo)) {
            throw new RegraNegocioException("Motorista " + motorista.getNome()
                    + " sem habilitação válida para " + veiculo.getTipo()
                    + " (exige categoria " + veiculo.getCategoriaCnhExigida() + ").");
        }
        nova.confirmar();
        this.alocacao = nova;
        this.status = StatusOrdemTransporte.RECURSOS_ALOCADOS;
    }

    public Carga getCarga() {
        return contrato.getCotacao().getSolicitacao().getCarga();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumero() { return numero; }
    public Contrato getContrato() { return contrato; }
    public LocalDate getDataPlanejada() { return dataPlanejada; }
    public LocalDateTime getPrevisaoChegada() { return previsaoChegada; }
    public Rota getRota() { return rota; }
    public Alocacao getAlocacao() { return alocacao; }
    public StatusOrdemTransporte getStatus() { return status; }
}
