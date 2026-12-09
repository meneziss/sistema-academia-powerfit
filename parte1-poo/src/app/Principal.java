package app;

import excecao.DadoInvalidoException;
import excecao.RegistroNaoEncontradoException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import modelo.Aluno;
import modelo.Funcionario;
import modelo.GerenteDeUnidade;
import modelo.InstrutorDeSalao;
import modelo.PersonalTrainer;
import modelo.Plano;
import modelo.PlanoAnual;
import modelo.PlanoMensal;
import modelo.PlanoTrimestral;
import repositorio.RepositorioEmMemoria;
import servico.AcademiaService;

public class Principal {

    private static final Scanner entrada = new Scanner(System.in);
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");

    public static void main(String[] args) {
        // para usar banco de dados no futuro, só trocar RepositorioEmMemoria por outra implementação
        AcademiaService academia = new AcademiaService(new RepositorioEmMemoria<>(), new RepositorioEmMemoria<>());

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
            }
        }
    }

    private static void cadastrarAluno(AcademiaService academia) throws DadoInvalidoException {
        String nome = lerTexto("Nome: ");
        String cpf = lerTexto("CPF: ");
        System.out.println("Planos: 1 - Mensal | 2 - Trimestral | 3 - Anual");
        int tipoPlano = lerInteiro("Plano: ");

        Plano plano;
        if (tipoPlano == 1) {
            plano = new PlanoMensal();
        } else if (tipoPlano == 2) {
            plano = new PlanoTrimestral();
        } else if (tipoPlano == 3) {
            plano = new PlanoAnual();
        } else {
            throw new DadoInvalidoException("Plano inválido.");
        }

        academia.cadastrarAluno(new Aluno(nome, cpf, plano));
        System.out.println("Aluno cadastrado com sucesso!");
    }

    private static void listarAlunos(AcademiaService academia) {
        List<Aluno> alunos = academia.listarAlunos();
        if (alunos.isEmpty()) {
            System.out.println("Nenhum aluno cadastrado.");
        }
        for (Aluno a : alunos) {
            System.out.println(a + " - mensalidade " + dinheiro(a.getPlano().calcularMensalidade()));
        }
    }

    private static void removerAluno(AcademiaService academia) throws RegistroNaoEncontradoException {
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
        double salarioBase = lerDecimal("Salário base: ");

        Funcionario funcionario;
        if (cargo == 1) {
            funcionario = new InstrutorDeSalao(nome, cpf, salarioBase);
        } else if (cargo == 2) {
            PersonalTrainer personal = new PersonalTrainer(nome, cpf, salarioBase);
            int quantidade = lerInteiro("Quantidade de alunos particulares: ");
            for (int i = 0; i < quantidade; i++) {
                personal.adicionarAluno();
            }
            funcionario = personal;
        } else {
            GerenteDeUnidade gerente = new GerenteDeUnidade(nome, cpf, salarioBase);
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
        }
    }

    // mesmo comando calcularSalario() para todos os cargos, sem if (polimorfismo)
    private static void mostrarFolhaPagamento(AcademiaService academia) {
        for (Funcionario f : academia.listarFuncionarios()) {
            System.out.println(f.getNome() + " - " + f.getTipo() + ": " + dinheiro(f.calcularSalario()));
        }
        System.out.println("Total da folha: " + dinheiro(academia.calcularFolhaPagamento()));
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
