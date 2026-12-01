package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import exception.RegraNegocioException;

public class Contrato {

    private int id;
    private final String numero;
    private final Cotacao cotacao;
    private LocalDateTime dataContratacao;
    private final BigDecimal valorAcordado;
    private StatusContrato status;

    /** Novo contrato gerado a partir de uma cotação já gravada (relação 1 para 1). */
    public Contrato(Cotacao cotacao) {
        if (cotacao == null) {
            throw new RegraNegocioException("Cotação não informada para criar o contrato.");
        }
        this.id = 0;
        this.numero = String.format("CT-%05d", cotacao.getId());
        this.cotacao = cotacao;
        this.valorAcordado = cotacao.getValorFrete();
    }

    /** Contrato reconstruído a partir do banco. */
    public Contrato(int id, String numero, Cotacao cotacao, LocalDateTime dataContratacao,
                    BigDecimal valorAcordado, StatusContrato status) {
        if (cotacao == null) {
            throw new RegraNegocioException("Cotação não informada para reconstruir o contrato.");
        }
        this.id = id;
        this.numero = numero;
        this.cotacao = cotacao;
        this.dataContratacao = dataContratacao;
        this.valorAcordado = valorAcordado;
        this.status = status;
    }

    public void confirmar() {
        if (status != null || cotacao.getStatus() != StatusCotacao.ACEITA) {
            throw new RegraNegocioException("O contrato só pode ser confirmado uma vez e após aceitar a cotação.");
        }
        this.dataContratacao = LocalDateTime.now().withNano(0);
        this.status = StatusContrato.ATIVO;
    }

    /** Gera e planeja a ordem de transporte; o contrato passa a estar em execução. */
    public OrdemTransporte gerarOrdemTransporte() {
        if (status != StatusContrato.ATIVO) {
            throw new RegraNegocioException("Somente contratos ativos geram ordem de transporte.");
        }
        OrdemTransporte ordem = new OrdemTransporte(String.format("OT-%05d", id), this);
        ordem.planejar();
        this.status = StatusContrato.EM_EXECUCAO;
        return ordem;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumero() { return numero; }
    public Cotacao getCotacao() { return cotacao; }
    public LocalDateTime getDataContratacao() { return dataContratacao; }
    public BigDecimal getValorAcordado() { return valorAcordado; }
    public StatusContrato getStatus() { return status; }
}
