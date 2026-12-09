package servico;

import excecao.DadoInvalidoException;
import excecao.RegistroNaoEncontradoException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Aluno;
import modelo.Funcionario;
import modelo.Mensalidade;
import modelo.PersonalTrainer;
import modelo.Plano;
import modelo.PlanoAnual;
import modelo.PlanoMensal;
import modelo.PlanoTrimestral;
import repositorio.Repositorio;

// regras de negócio da academia. Recebe os repositórios pelo construtor, então
// não depende de onde os dados ficam guardados.
public class AcademiaService {

    private final Repositorio<Aluno> alunos;
    private final Repositorio<Funcionario> funcionarios;
    private final Repositorio<Plano> planos;

    public AcademiaService(Repositorio<Aluno> alunos, Repositorio<Funcionario> funcionarios, Repositorio<Plano> planos) {
        this.alunos = alunos;
        this.funcionarios = funcionarios;
        this.planos = planos;
    }

    // na primeira vez que o sistema roda, a tabela plano está vazia e os 3 planos são cadastrados
    public void prepararPlanos() {
        if (planos.listarTodos().isEmpty()) {
            planos.salvar(new PlanoMensal());
            planos.salvar(new PlanoTrimestral());
            planos.salvar(new PlanoAnual());
        }
    }

    public List<Plano> listarPlanos() {
        return planos.listarTodos();
    }

    public Plano buscarPlano(int id) throws RegistroNaoEncontradoException {
        return planos.buscarPorId(id);
    }

    // ao matricular, o aluno já sai com a primeira mensalidade (vencendo hoje).
    // o persist do aluno salva a mensalidade junto por causa do cascade
    public void cadastrarAluno(Aluno aluno) throws DadoInvalidoException {
        for (Aluno a : alunos.listarTodos()) {
            if (a.getCpf().equals(aluno.getCpf())) {
                throw new DadoInvalidoException("Já existe um aluno com o CPF " + aluno.getCpf() + ".");
            }
        }
        aluno.gerarMensalidade(LocalDate.now());
        alunos.salvar(aluno);
    }

    public List<Aluno> listarAlunos() {
        return alunos.listarTodos();
    }

    public Aluno buscarAluno(int id) throws RegistroNaoEncontradoException {
        return alunos.buscarPorId(id);
    }

    // antes de apagar, tira o aluno dos personais dele (tabela personal_aluno).
    // as mensalidades são apagadas junto pelo cascade
    public void removerAluno(int id) throws RegistroNaoEncontradoException, DadoInvalidoException {
        Aluno aluno = alunos.buscarPorId(id);
        for (PersonalTrainer personal : new ArrayList<>(aluno.getPersonais())) {
            personal.removerAluno(aluno);
            funcionarios.salvar(personal);
        }
        aluno.getPlano().getAlunos().remove(aluno);
        alunos.remover(id);
    }

    public void cadastrarFuncionario(Funcionario funcionario) throws DadoInvalidoException {
        for (Funcionario f : funcionarios.listarTodos()) {
            if (f.getCpf().equals(funcionario.getCpf())) {
                throw new DadoInvalidoException("Já existe um funcionário com o CPF " + funcionario.getCpf() + ".");
            }
        }
        funcionarios.salvar(funcionario);
    }

    public List<Funcionario> listarFuncionarios() {
        return funcionarios.listarTodos();
    }

    public void vincularAlunoAoPersonal(int idPersonal, int idAluno)
            throws RegistroNaoEncontradoException, DadoInvalidoException {
        Funcionario funcionario = funcionarios.buscarPorId(idPersonal);
        if (!(funcionario instanceof PersonalTrainer)) {
            throw new DadoInvalidoException(funcionario.getNome() + " não é personal trainer.");
        }
        PersonalTrainer personal = (PersonalTrainer) funcionario;
        personal.adicionarAluno(alunos.buscarPorId(idAluno));
        funcionarios.salvar(personal);
    }

    // a próxima mensalidade vence um mês depois da última
    public Mensalidade gerarProximaMensalidade(int idAluno) throws RegistroNaoEncontradoException {
        Aluno aluno = alunos.buscarPorId(idAluno);
        List<Mensalidade> lista = aluno.getMensalidades();
        LocalDate vencimento = LocalDate.now();
        if (!lista.isEmpty()) {
            vencimento = lista.get(lista.size() - 1).getVencimento().plusMonths(1);
        }
        Mensalidade nova = aluno.gerarMensalidade(vencimento);
        alunos.salvar(aluno);
        return nova;
    }

    public void registrarPagamento(int idAluno, int idMensalidade)
            throws RegistroNaoEncontradoException, DadoInvalidoException {
        Aluno aluno = alunos.buscarPorId(idAluno);
        aluno.buscarMensalidade(idMensalidade).pagar();
        alunos.salvar(aluno);
    }

    // soma o salário de todos os funcionários sem perguntar o cargo (polimorfismo)
    public double calcularFolhaPagamento() {
        double total = 0;
        for (Funcionario f : funcionarios.listarTodos()) {
            total += f.calcularSalario();
        }
        return total;
    }

    // soma a mensalidade de todos os alunos sem perguntar o plano (polimorfismo pela classe Plano)
    public double calcularReceitaMensal() {
        double total = 0;
        for (Aluno a : alunos.listarTodos()) {
            total += a.getPlano().calcularMensalidade();
        }
        return total;
    }
}
