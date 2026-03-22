package repository;

import model.Evento;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class EventoRepository {
    private static final String ARQUIVO = "events.data";

    public void salvar(List<Evento> eventos) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO))) {
            for (Evento e : eventos) {
                writer.write(e.serializar());
                writer.newLine();
            }
        } catch (IOException ex) {
            System.out.println("Erro ao salvar eventos: " + ex.getMessage());
        }
    }

    public List<Evento> carregar() {
        List<Evento> eventos = new ArrayList<>();
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) return eventos;

        try (BufferedReader reader = new BufferedReader(new FileReader(ARQUIVO))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (!linha.isBlank()) {
                    Evento e = Evento.desserializar(linha);
                    if (e != null) eventos.add(e);
                }
            }
        } catch (IOException ex) {
            System.out.println("Erro ao carregar eventos: " + ex.getMessage());
        }
        return eventos;
    }
}