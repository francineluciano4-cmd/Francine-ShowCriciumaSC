package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Evento {
    private String nome;
    private String endereco;
    private Categoria categoria;
    private LocalDateTime horario;
    private String descricao;

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Evento(String nome, String endereco, Categoria categoria, LocalDateTime horario, String descricao) {
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
    }

    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public Categoria getCategoria() { return categoria; }
    public LocalDateTime getHorario() { return horario; }
    public String getDescricao() { return descricao; }

    public boolean estaOcorrendo() {
        LocalDateTime agora = LocalDateTime.now();
        return !horario.isAfter(agora) && horario.plusHours(2).isAfter(agora);
    }

    public boolean jaOcorreu() {
        return horario.plusHours(2).isBefore(LocalDateTime.now());
    }

    public boolean estaProximo() {
        return horario.isAfter(LocalDateTime.now());
    }

    // Serialização para arquivo
    public String serializar() {
        return nome + "|" + endereco + "|" + categoria.name() + "|"
                + horario.format(FORMATTER) + "|" + descricao;
    }

    public static Evento desserializar(String linha) {
        String[] partes = linha.split("\\|");
        if (partes.length < 5) return null;
        String nome = partes[0];
        String endereco = partes[1];
        Categoria categoria = Categoria.valueOf(partes[2]);
        LocalDateTime horario = LocalDateTime.parse(partes[3], FORMATTER);
        String descricao = partes[4];
        return new Evento(nome, endereco, categoria, horario, descricao);
    }

    @Override
    public String toString() {
        String status;
        if (estaOcorrendo()) status = "🔴 OCORRENDO AGORA";
        else if (jaOcorreu())  status = "✅ JÁ OCORREU";
        else                   status = "🕐 Em breve";

        return String.format(
                "  Nome       : %s\n" +
                        "  Endereço   : %s\n" +
                        "  Categoria  : %s\n" +
                        "  Horário    : %s\n" +
                        "  Descrição  : %s\n" +
                        "  Status     : %s",
                nome, endereco, categoria, horario.format(FORMATTER), descricao, status
        );
    }
}