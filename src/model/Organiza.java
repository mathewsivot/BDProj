package model;

public class Organiza {
    private Integer idPessoaOrganizador;
    private Integer idEvento;
    private String nomeOrganizador;
    private String nomeEvento;

    public Integer getIdPessoaOrganizador() {
        return idPessoaOrganizador;
    }

    public void setIdPessoaOrganizador(Integer idPessoaOrganizador) {
        this.idPessoaOrganizador = idPessoaOrganizador;
    }

    public Integer getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(Integer idEvento) {
        this.idEvento = idEvento;
    }

    public String getNomeOrganizador() {
        return nomeOrganizador;
    }

    public void setNomeOrganizador(String nomeOrganizador) {
        this.nomeOrganizador = nomeOrganizador;
    }

    public String getNomeEvento() {
        return nomeEvento;
    }

    public void setNomeEvento(String nomeEvento) {
        this.nomeEvento = nomeEvento;
    }
}
