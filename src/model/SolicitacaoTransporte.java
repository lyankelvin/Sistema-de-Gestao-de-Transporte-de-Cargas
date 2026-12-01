package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import exception.RegraNegocioException;
import interfaces.EstrategiaPrecificacao;

public class SolicitacaoTransporte {

    private int id;
    private final EmpresaContratante solicitante;
    private final String origem;
    private final String destino;
    private final Carga carga;
    private final LocalDateTime dataSolicitacao;
    private final LocalDate dataColetaDesejada;
    private final LocalDate prazoEntrega;
    private final String observacoes;
    private StatusSolicitacao status;

    /** Nova solicitação (ainda não gravada): nasce com status ENVIADA. */
    public SolicitacaoTransporte(EmpresaContratante solicitante, String origem, String destino,
                                 Carga carga, LocalDate dataColetaDesejada, LocalDate prazoEntrega,
                                 String observacoes) {
        this(0, solicitante, origem, destino, carga, LocalDateTime.now().withNano(0),
                dataColetaDesejada, prazoEntrega, observacoes, StatusSolicitacao.ENVIADA);
    }

    /** Solicitação reconstruída a partir do banco. */
    public SolicitacaoTransporte(int id, EmpresaContratante solicitante, String origem, String destino,
                                 Carga carga, LocalDateTime dataSolicitacao, LocalDate dataColetaDesejada,
                                 LocalDate prazoEntrega, String observacoes, StatusSolicitacao status) {
        this.id = id;
        this.solicitante = solicitante;
        this.origem = origem;
        this.destino = destino;
        this.carga = carga;
        this.dataSolicitacao = dataSolicitacao;
        this.dataColetaDesejada = dataColetaDesejada;
        this.prazoEntrega = prazoEntrega;
        this.observacoes = observacoes;
        this.status = status;
    }

    /** Lista os problemas encontrados nos dados (lista vazia = dados válidos). */
    public List<String> getErrosValidacao() {
        List<String> erros = new ArrayList<>();
        if (solicitante == null) erros.add("Empresa solicitante não informada.");
        if (vazio(origem)) erros.add("Origem é obrigatória.");
        if (vazio(destino)) erros.add("Destino é obrigatório.");
        if (carga == null || vazio(carga.getDescricao())) {
            erros.add("Descrição da carga é obrigatória.");
        } else {
            if (carga.getTipo() == null) erros.add("Tipo da carga é obrigatório.");
            if (carga.getPesoKg() <= 0) erros.add("Peso da carga deve ser maior que zero.");
            if (carga.getVolumeM3() <= 0) erros.add("Volume da carga deve ser maior que zero.");
        }
        if (dataColetaDesejada == null || dataColetaDesejada.isBefore(LocalDate.now())) {
            erros.add("Data de coleta não pode estar no passado.");
        } else if (prazoEntrega == null || prazoEntrega.isBefore(dataColetaDesejada)) {
            erros.add("Prazo de entrega não pode ser anterior à data de coleta.");
        }
        return erros;
    }

    public boolean validarDados() {
        return getErrosValidacao().isEmpty();
    }

    public double calcularPesoTotal() {
        return carga.getPesoKg();
    }

    public double calcularVolumeTotal() {
        return carga.getVolumeM3();
    }

    public Cotacao gerarCotacao(EstrategiaPrecificacao estrategia, double distanciaKm) {
        if (status == StatusSolicitacao.CONTRATADA) {
            throw new RegraNegocioException("Solicitação já contratada.");
        }
        List<String> erros = getErrosValidacao();
        if (!erros.isEmpty()) {
            throw new RegraNegocioException("Não é possível cotar a solicitação: "
                    + String.join(" ", erros));
        }
        Cotacao cotacao = new Cotacao(this, estrategia, distanciaKm);
        this.status = StatusSolicitacao.COTADA;
        return cotacao;
    }

    public void marcarComoContratada() {
        if (status != StatusSolicitacao.COTADA) {
            throw new RegraNegocioException("A solicitação precisa ter uma cotação antes da contratação.");
        }
        this.status = StatusSolicitacao.CONTRATADA;
    }

    private static boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public EmpresaContratante getSolicitante() { return solicitante; }
    public String getOrigem() { return origem; }
    public String getDestino() { return destino; }
    public Carga getCarga() { return carga; }
    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public LocalDate getDataColetaDesejada() { return dataColetaDesejada; }
    public LocalDate getPrazoEntrega() { return prazoEntrega; }
    public String getObservacoes() { return observacoes; }
    public StatusSolicitacao getStatus() { return status; }
}
