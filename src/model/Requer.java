package model;

public class Requer {
    private Integer idEventoOrigem;
    private Integer numAtividadeOrigem;
    private Integer idEventoRequisito;
    private Integer numAtividadeRequisito;
    private String origemLabel;
    private String requisitoLabel;

    public Integer getIdEventoOrigem() {
        return idEventoOrigem;
    }

    public void setIdEventoOrigem(Integer idEventoOrigem) {
        this.idEventoOrigem = idEventoOrigem;
    }

    public Integer getNumAtividadeOrigem() {
        return numAtividadeOrigem;
    }

    public void setNumAtividadeOrigem(Integer numAtividadeOrigem) {
        this.numAtividadeOrigem = numAtividadeOrigem;
    }

    public Integer getIdEventoRequisito() {
        return idEventoRequisito;
    }

    public void setIdEventoRequisito(Integer idEventoRequisito) {
        this.idEventoRequisito = idEventoRequisito;
    }

    public Integer getNumAtividadeRequisito() {
        return numAtividadeRequisito;
    }

    public void setNumAtividadeRequisito(Integer numAtividadeRequisito) {
        this.numAtividadeRequisito = numAtividadeRequisito;
    }

    public String getOrigemLabel() {
        return origemLabel;
    }

    public void setOrigemLabel(String origemLabel) {
        this.origemLabel = origemLabel;
    }

    public String getRequisitoLabel() {
        return requisitoLabel;
    }

    public void setRequisitoLabel(String requisitoLabel) {
        this.requisitoLabel = requisitoLabel;
    }
}
