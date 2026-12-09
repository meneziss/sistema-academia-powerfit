package app;

import excecao.DadoInvalidoException;
import excecao.RegistroNaoEncontradoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;
import modelo.Aluno;
import modelo.Contato;
import modelo.Funcionario;
import modelo.GerenteDeUnidade;
import modelo.InstrutorDeSalao;
import modelo.Mensalidade;
import modelo.PersonalTrainer;
import modelo.Plano;
import repositorio.RepositorioJpa;
import servico.AcademiaService;

public class Principal {

    private static final Scanner entrada = new Scanner(System.in);
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    // esconde as mensagens de log do Hibernate no console (só mostra erros)
    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        LOG_HIBERNATE.setLevel(Level.SEVERE);

        // "academiaPU" é o nome da unidade de persistência configurada no persistence.xml
        EntityManagerFactory fabrica;
        try {
            fabrica = Persistence.createEntityManagerFactory("academiaPU");
        } catch (PersistenceException e) {
            System.out.println("Não foi possível conectar ao MySQL. Verifique se o servidor está ligado"
                    + " e se o usuário e a senha no persistence.xml estão certos.");
            return;
        }
        EntityManager em = fabrica.createEntityManager();

        // a única mudança aqui foi trocar RepositorioEmMemoria por RepositorioJpa
        AcademiaService academia = new AcademiaService(
                new RepositorioJpa<>(em, Aluno.class),
                new RepositorioJpa<>(em, Funcionario.class),
                new RepositorioJpa<>(em, Plano.class));
        academia.prepararPlanos();

        int opcao = -1;
        while (opcao != 0) {
            System.out.println();
            System.out.println("===== ACADEMIA POWERFIT =====");
            System.out.println("1 - Cadastrar aluno");
            System.out.println("2 - Listar alunos");
            System.out.println("3 - Remover aluno");
            System.out.println("4 - Cadastrar funcionário");
            System.out.println("5 - Listar funcionários");
            System.out.println("6 - Folha de pagamento");
            System.out.println("7 - Receita mensal das mensalidades");
            System.out.println("8 - Vincular aluno a um personal trainer");
            System.out.println("9 - Ver mensalidades de um aluno");
            System.out.println("10 - Gerar próxima mensalidade");
            System.out.println("11 - Registrar pagamento de mensalidade");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1:
                        cadastrarAluno(academia);
                        break;
                    case 2:
                        listarAlunos(academia);
                        break;
                    case 3:
                        removerAluno(academia);
                        break;
                    case 4:
                        cadastrarFuncionario(academia);
                        break;
                    case 5:
                        listarFuncionarios(academia);
                        break;
                    case 6:
                        mostrarFolhaPagamento(academia);
                        break;
                    case 7:
                        System.out.println("Receita mensal: " + dinheiro(academia.calcularReceitaMensal()));
                        break;
                    case 8:
                        vincularAlunoAoPersonal(academia);
                        break;
                    case 9:
                        mostrarMensalidades(academia.buscarAluno(lerInteiro("Id do aluno: ")));
                        break;
                    case 10:
                        gerarMensalidade(academia);
                        break;
                    case 11:
                        registrarPagamento(academia);
                        break;
                    case 0:
                        System.out.println("Saindo do sistema...");
                        break;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (DadoInvalidoException e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (RegistroNaoEncontradoException e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (PersistenceException e) {
                System.out.println("Erro ao acessar o banco de dados: " + e.getMessage());
            }
        }

        em.close();
        fabrica.close();
    }

    private static void cadastrarAluno(AcademiaService academia)
            throws DadoInvalidoException, RegistroNaoEncontradoException {
        String nome = lerTexto("Nome: ");
        String cpf = lerTexto("CPF: ");
        Contato contato = lerContato();
        System.out.println("Planos disponíveis:");
        for (Plano p : academia.listarPlanos()) {
            System.out.println("  " + p.getId() + " - " + p.getNome() + " (" + dinheiro(p.calcularMensalidade()) + " por mês)");
        }
        Plano plano = academia.buscarPlano(lerInteiro("Plano: "));

        academia.cadastrarAluno(new Aluno(nome, cpf, contato, plano));
        System.out.println("Aluno cadastrado com sucesso! Primeira mensalidade gerada.");
    }

    private static void listarAlunos(AcademiaService academia) {
        List<Aluno> alunos = academia.listarAlunos();
        if (alunos.isEmpty()) {
            System.out.println("Nenhum aluno cadastrado.");
        }
        for (Aluno a : alunos) {
            System.out.println(a + " - mensalidade " + dinheiro(a.getPlano().calcularMensalidade()));
            System.out.println("    Contato: " + a.getContato());
        }
    }

    private static void removerAluno(AcademiaService academia)
            throws RegistroNaoEncontradoException, DadoInvalidoException {
        int id = lerInteiro("Id do aluno: ");
        academia.removerAluno(id);
        System.out.println("Aluno removido.");
    }

    private static void cadastrarFuncionario(AcademiaService academia) throws DadoInvalidoException {
        System.out.println("Cargos: 1 - Instrutor de Salão | 2 - Personal Trainer | 3 - Gerente de Unidade");
        int cargo = lerInteiro("Cargo: ");
        if (cargo < 1 || cargo > 3) {
            throw new DadoInvalidoException("Cargo inválido.");
        }
        String nome = lerTexto("Nome: ");
        String cpf = lerTexto("CPF: ");
        Contato contato = lerContato();
        double salarioBase = lerDecimal("Salário base: ");

        Funcionario funcionario;
        if (cargo == 1) {
            funcionario = new InstrutorDeSalao(nome, cpf, contato, salarioBase);
        } else if (cargo == 2) {
            // os alunos do personal são ligados depois, pela opção 8
            funcionario = new PersonalTrainer(nome, cpf, contato, salarioBase);
        } else {
            GerenteDeUnidade gerente = new GerenteDeUnidade(nome, cpf, contato, salarioBase);
            gerente.setFaturamentoMensal(lerDecimal("Faturamento mensal da unidade: "));
            funcionario = gerente;
        }

        academia.cadastrarFuncionario(funcionario);
        System.out.println("Funcionário cadastrado com sucesso!");
    }

    private static void listarFuncionarios(AcademiaService academia) {
        List<Funcionario> funcionarios = academia.listarFuncionarios();
        if (funcionarios.isEmpty()) {
            System.out.println("Nenhum funcionário cadastrado.");
        }
        for (Funcionario f : funcionarios) {
            System.out.println(f);
            if (f instanceof PersonalTrainer) {
                for (Aluno a : ((PersonalTrainer) f).getAlunos()) {
                    System.out.println("    aluno: " + a.getNome());
                }
            }
        }
    }

    // mesmo comando calcularSalario() para todos os cargos, sem if (polimorfismo)
    private static void mostrarFolhaPagamento(AcademiaService academia) {
        for (Funcionario f : academia.listarFuncionarios()) {
            System.out.println(f.getNome() + " - " + f.getTipo() + ": " + dinheiro(f.calcularSalario()));
        }
        System.out.println("Total da folha: " + dinheiro(academia.calcularFolhaPagamento()));
    }

    private static void vincularAlunoAoPersonal(AcademiaService academia)
            throws RegistroNaoEncontradoException, DadoInvalidoException {
        int idPersonal = lerInteiro("Id do personal trainer: ");
        int idAluno = lerInteiro("Id do aluno: ");
        academia.vincularAlunoAoPersonal(idPersonal, idAluno);
        System.out.println("Aluno vinculado ao personal.");
    }

    private static void mostrarMensalidades(Aluno aluno) {
        System.out.println("Mensalidades de " + aluno.getNome() + ":");
        for (Mensalidade m : aluno.getMensalidades()) {
            String linha = "  [" + m.getId() + "] vencimento " + m.getVencimento().format(DATA)
                    + " - " + dinheiro(m.getValor()) + " - " + m.getStatus();
            if (m.getDataPagamento() != null) {
                linha += " em " + m.getDataPagamento().format(DATA);
            }
            System.out.println(linha);
        }
    }

    private static void gerarMensalidade(AcademiaService academia) throws RegistroNaoEncontradoException {
        Mensalidade m = academia.gerarProximaMensalidade(lerInteiro("Id do aluno: "));
        System.out.println("Mensalidade gerada com vencimento em " + m.getVencimento().format(DATA) + ".");
    }

    private static void registrarPagamento(AcademiaService academia)
            throws RegistroNaoEncontradoException, DadoInvalidoException {
        int idAluno = lerInteiro("Id do aluno: ");
        mostrarMensalidades(academia.buscarAluno(idAluno));
        int idMensalidade = lerInteiro("Id da mensalidade paga: ");
        academia.registrarPagamento(idAluno, idMensalidade);
        System.out.println("Pagamento registrado.");
    }

    private static Contato lerContato() {
        String telefone = lerTexto("Telefone: ");
        String email = lerTexto("E-mail: ");
        return new Contato(telefone, email);
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return entrada.nextLine().trim();
    }

    // repete a pergunta até o usuário digitar um número inteiro válido
    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    // aceita vírgula ou ponto como separador decimal
    private static double lerDecimal(String mensagem) {
        while (true) {
            try {
                return Double.parseDouble(lerTexto(mensagem).replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor numérico válido.");
            }
        }
    }

    private static String dinheiro(double valor) {
        return String.format(BRASIL, "R$ %,.2f", valor);
    }
}
