package model;

import java.time.LocalDate;

import exception.RegraNegocioException;

public class Motorista extends Pessoa {

    private final String cnh;
    private final CategoriaCnh categoriaCnh;
    private final LocalDate validadeCnh;
    private boolean disponivel;

    public Motorista(int id, String nome, String documento, String email, String telefone,
                     String cnh, CategoriaCnh categoriaCnh, LocalDate validadeCnh, boolean disponivel) {
        super(id, nome, documento, email, telefone);
        if (categoriaCnh == null) {
            throw new RegraNegocioException("Categoria da CNH do motorista não informada.");
        }
        this.cnh = cnh;
        this.categoriaCnh = categoriaCnh;
        this.validadeCnh = validadeCnh;
        this.disponivel = disponivel;
    }

    @Override
    public String getPerfil() {
        return "Motorista";
    }

    public boolean possuiHabilitacaoValida() {
        return cnh != null && !cnh.trim().isEmpty()
                && validadeCnh != null
                && !validadeCnh.isBefore(LocalDate.now());
    }

    public boolean habilitadoPara(Veiculo veiculo) {
        if (veiculo == null) {
            throw new RegraNegocioException("Veículo não informado para validar a habilitação.");
        }
        return possuiHabilitacaoValida()
                && categoriaCnh.ordinal() >= veiculo.getCategoriaCnhExigida().ordinal();
    }

    public boolean estaDisponivel() {
        return disponivel;
    }

    /** Marca o motorista como ocupado (usado ao confirmar uma alocação). */
    public void ocupar() {
        if (!disponivel) {
            throw new RegraNegocioException("Motorista " + getNome() + " não está disponível.");
        }
        disponivel = false;
    }

    public String getCnh() { return cnh; }
    public CategoriaCnh getCategoriaCnh() { return categoriaCnh; }
    public LocalDate getValidadeCnh() { return validadeCnh; }
}
