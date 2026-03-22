package controller;

import model.Categoria;
import model.Evento;
import model.Usuario;
import repository.EventoRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class SistemaController {

    private Usuario usuario;
    private List<Evento> eventos;
    private final EventoRepository repository = new EventoRepository();
    private final Scanner scanner = new Scanner(System.in);

    public void iniciar() {
        eventos = repository.carregar();
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   Sistema de Cadastro de Eventos 🎉       ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println(eventos.size() + " evento(s) carregado(s) do arquivo.\n");

        cadastrarUsuario();
        menuPrincipal();
    }

    // ─── Cadastro de usuário ───────────────────────────────────────────────
    private void cadastrarUsuario() {
        System.out.println("=== Cadastro de Usuário ===");
        System.out.print("Nome      : "); String nome     = scanner.nextLine().trim();
        System.out.print("Telefone  : "); String telefone = scanner.nextLine().trim();
        System.out.print("Cidade    : "); String cidade   = scanner.nextLine().trim();
        usuario = new Usuario(nome, telefone, cidade);
        System.out.println("\nBem-vindo(a), " + usuario.getNome() + "! ✅\n");
    }

    // ─── Menu principal ────────────────────────────────────────────────────
    private void menuPrincipal() {
        int opcao;
        do {
            System.out.println("\n╔═══════════════════════════╗");
            System.out.println("║        MENU PRINCIPAL      ║");
            System.out.println("╠═══════════════════════════╣");
            System.out.println("║ 1. Cadastrar evento        ║");
            System.out.println("║ 2. Listar eventos          ║");
            System.out.println("║ 3. Confirmar participação  ║");
            System.out.println("║ 4. Meus eventos            ║");
            System.out.println("║ 5. Cancelar participação   ║");
            System.out.println("║ 6. Meus dados              ║");
            System.out.println("║ 0. Sair                    ║");
            System.out.println("╚═══════════════════════════╝");
            System.out.print("Opção: ");
            opcao = lerInt();

            switch (opcao) {
                case 1 -> cadastrarEvento();
                case 2 -> listarEventos();
                case 3 -> confirmarParticipacao();
                case 4 -> meusEventos();
                case 5 -> cancelarParticipacao();
                case 6 -> System.out.println("\n" + usuario);
                case 0 -> System.out.println("\nAté logo! 👋");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ─── Cadastrar evento ──────────────────────────────────────────────────
    private void cadastrarEvento() {
        System.out.println("\n=== Cadastrar Evento ===");
        System.out.print("Nome      : "); String nome     = scanner.nextLine().trim();
        System.out.print("Endereço  : "); String endereco = scanner.nextLine().trim();

        Categoria categoria = escolherCategoria();

        System.out.print("Horário (dd/MM/yyyy HH:mm): ");
        String horarioStr = scanner.nextLine().trim();
        LocalDateTime horario;
        try {
            horario = LocalDateTime.parse(horarioStr, Evento.FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("Formato de data inválido. Evento não cadastrado.");
            return;
        }

        System.out.print("Descrição : "); String descricao = scanner.nextLine().trim();

        Evento evento = new Evento(nome, endereco, categoria, horario, descricao);
        eventos.add(evento);
        repository.salvar(eventos);
        System.out.println("Evento \"" + nome + "\" cadastrado com sucesso! ✅");
    }

    private Categoria escolherCategoria() {
        Categoria[] cats = Categoria.values();
        System.out.println("Categorias:");
        for (int i = 0; i < cats.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, cats[i]);
        }
        System.out.print("Escolha: ");
        int idx = lerInt() - 1;
        if (idx < 0 || idx >= cats.length) {
            System.out.println("Categoria inválida. Usando OUTRO.");
            return Categoria.OUTRO;
        }
        return cats[idx];
    }

    // ─── Listar eventos ────────────────────────────────────────────────────
    private void listarEventos() {
        if (eventos.isEmpty()) { System.out.println("\nNenhum evento cadastrado."); return; }

        List<Evento> ordenados = eventos.stream()
                .sorted(Comparator.comparing(Evento::getHorario))
                .toList();

        System.out.println("\n=== Eventos (ordenados por horário) ===");
        for (int i = 0; i < ordenados.size(); i++) {
            System.out.println("\n[" + (i + 1) + "]");
            System.out.println(ordenados.get(i));
        }
    }

    // ─── Confirmar participação ────────────────────────────────────────────
    private void confirmarParticipacao() {
        listarEventos();
        if (eventos.isEmpty()) return;

        System.out.print("\nNúmero do evento para confirmar: ");
        int idx = lerInt() - 1;
        List<Evento> ordenados = eventos.stream()
                .sorted(Comparator.comparing(Evento::getHorario)).toList();

        if (idx < 0 || idx >= ordenados.size()) { System.out.println("Número inválido."); return; }

        Evento e = ordenados.get(idx);
        if (e.jaOcorreu()) {
            System.out.println("Este evento já ocorreu. Não é possível confirmar presença.");
            return;
        }
        usuario.confirmarEvento(e.getNome());
        System.out.println("Presença confirmada em \"" + e.getNome() + "\"! 🎉");
    }

    // ─── Meus eventos ──────────────────────────────────────────────────────
    private void meusEventos() {
        List<String> confirmados = usuario.getEventosConfirmados();
        if (confirmados.isEmpty()) { System.out.println("\nVocê não confirmou presença em nenhum evento."); return; }

        System.out.println("\n=== Seus Eventos Confirmados ===");
        eventos.stream()
                .filter(e -> confirmados.contains(e.getNome()))
                .sorted(Comparator.comparing(Evento::getHorario))
                .forEach(e -> { System.out.println("\n" + e); });
    }

    // ─── Cancelar participação ─────────────────────────────────────────────
    private void cancelarParticipacao() {
        List<String> confirmados = usuario.getEventosConfirmados();
        if (confirmados.isEmpty()) { System.out.println("\nNenhum evento confirmado para cancelar."); return; }

        System.out.println("\nEventos confirmados:");
        for (int i = 0; i < confirmados.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + confirmados.get(i));
        }
        System.out.print("Número para cancelar: ");
        int idx = lerInt() - 1;
        if (idx < 0 || idx >= confirmados.size()) { System.out.println("Número inválido."); return; }
        String nome = confirmados.get(idx);
        usuario.cancelarEvento(nome);
        System.out.println("Participação em \"" + nome + "\" cancelada.");
    }

    // ─── Utilitário ────────────────────────────────────────────────────────
    private int lerInt() {
        try {
            int v = Integer.parseInt(scanner.nextLine().trim());
            return v;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}