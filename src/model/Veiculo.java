package model;

import exception.RegraNegocioException;

/** Veículo da frota. Cada tipo concreto define seu nome, a CNH exigida e se é refrigerado. */
public abstract class Veiculo {

    private int id;
    private final String placa;
    private final String modelo;
    private final double capacidadeKg;
    private final double capacidadeM3;
    private StatusVeiculo status;

    protected Veiculo(int id, String placa, String modelo, double capacidadeKg,
                      double capacidadeM3, StatusVeiculo status) {
        this.id = id;
        this.placa = placa;
        this.modelo = modelo;
        this.capacidadeKg = capacidadeKg;
        this.capacidadeM3 = capacidadeM3;
        this.status = status;
    }

    /** Código do tipo (CAMINHAO, CARRETA, VAN); também é a chave usada pela VeiculoFactory. */
    public abstract String getTipo();

    public abstract CategoriaCnh getCategoriaCnhExigida();

    /** Característica própria do tipo (carroceria, implemento ou refrigeração). */
    public abstract String getCaracteristica();

    /** Gancho: indica se o veículo transporta carga refrigerada. */
    protected boolean suportaRefrigeracao() {
        return false;
    }

    public boolean suportaCarga(Carga carga) {
        if (carga == null) {
            throw new RegraNegocioException("Carga não informada para verificar compatibilidade.");
        }
        boolean tipoCompativel = carga.getTipo() != TipoCarga.REFRIGERADA || suportaRefrigeracao();
        return tipoCompativel && validarCapacidade(carga.getPesoKg(), carga.getVolumeM3());
    }

    protected boolean validarCapacidade(double pesoKg, double volumeM3) {
        return pesoKg <= capacidadeKg && volumeM3 <= capacidadeM3;
    }

    public boolean estaDisponivel() {
        return status == StatusVeiculo.DISPONIVEL;
    }

    public void alocar() {
        if (!estaDisponivel()) {
            throw new RegraNegocioException("Veículo " + placa + " não está disponível.");
        }
        status = StatusVeiculo.ALOCADO;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPlaca() { return placa; }
    public String getModelo() { return modelo; }
    public double getCapacidadeKg() { return capacidadeKg; }
    public double getCapacidadeM3() { return capacidadeM3; }
    public StatusVeiculo getStatus() { return status; }
}
