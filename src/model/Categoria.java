package model;

public enum Categoria {
    FESTA("Festa"),
    SHOW("Show"),
    ESPORTIVO("Evento Esportivo"),
    CULTURAL("Evento Cultural"),
    GASTRONOMICO("Evento Gastronômico"),
    TECNOLOGIA("Tecnologia"),
    OUTRO("Outro");

    private final String descricao;

    Categoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}


