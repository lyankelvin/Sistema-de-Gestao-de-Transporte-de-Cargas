package model;

import java.time.LocalDateTime;

import exception.RegraNegocioException;

/** Associação de um veículo e um motorista a uma ordem de transporte. */
public class Alocacao {

    private final Veiculo veiculo;
    private final Motorista motorista;
    private LocalDateTime dataAlocacao;
    private boolean ativa;

    public Alocacao(Veiculo veiculo, Motorista motorista) {
        if (veiculo == null) {
            throw new RegraNegocioException("Veículo não informado para a alocação.");
        }
        if (motorista == null) {
            throw new RegraNegocioException("Motorista não informado para a alocação.");
        }
        this.veiculo = veiculo;
        this.motorista = motorista;
    }

    public boolean validar() {
        return veiculo.estaDisponivel() && motorista.estaDisponivel() && motorista.habilitadoPara(veiculo);
    }

    public void confirmar() {
        if (!veiculo.estaDisponivel()) {
            throw new RegraNegocioException("Veículo " + veiculo.getPlaca() + " não está disponível.");
        }
        if (!motorista.estaDisponivel()) {
            throw new RegraNegocioException("Motorista " + motorista.getNome() + " não está disponível.");
        }
        if (!motorista.possuiHabilitacaoValida()) {
            throw new RegraNegocioException("Motorista " + motorista.getNome() + " não possui CNH válida.");
        }
        if (!motorista.habilitadoPara(veiculo)) {
            throw new RegraNegocioException("Motorista " + motorista.getNome()
                    + " não possui categoria de CNH compatível com o veículo " + veiculo.getPlaca() + ".");
        }
        veiculo.alocar();
        motorista.ocupar();
        this.dataAlocacao = LocalDateTime.now().withNano(0);
        this.ativa = true;
    }

    public Veiculo getVeiculo() { return veiculo; }
    public Motorista getMotorista() { return motorista; }
    public LocalDateTime getDataAlocacao() { return dataAlocacao; }
    public boolean isAtiva() { return ativa; }
}
