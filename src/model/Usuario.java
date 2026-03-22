package model;

import java.util.ArrayList;
import java.util.List;

public class Usuario {
    private String nome;
    private String telefone;
    private String cidade;
    private List<String> eventosConfirmados;

    public Usuario(String nome, String email, String telefone) {
        this.nome = nome;
        this.telefone = telefone;
        this.cidade = cidade;
        this.eventosConfirmados = new ArrayList<>();
    }

    public String getNome() { return nome; }
    public String getTelefone() { return telefone; }
    public String getCidade() { return cidade; }
    public List<String> getEventosConfirmados() { return eventosConfirmados; }

    public void confirmarEvento(String nomeEvento) {
        if (!eventosConfirmados.contains(nomeEvento)) {
            eventosConfirmados.add(nomeEvento);
        }
    }

    public void cancelarEvento(String nomeEvento) {
        eventosConfirmados.remove(nomeEvento);
    }

    @Override
    public String toString() {
        return String.format("Nome: %s | Telefone: %s | Cidade: %s",
                nome, telefone, cidade);
    }
}
