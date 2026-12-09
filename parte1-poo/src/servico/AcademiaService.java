package servico;

import excecao.DadoInvalidoException;
import excecao.RegistroNaoEncontradoException;
import java.util.List;
import modelo.Aluno;
import modelo.Funcionario;
import repositorio.Repositorio;

// regras de negócio da academia. Recebe os repositórios pelo construtor, então
// não depende de onde os dados ficam guardados (memória hoje, banco no futuro).
public class AcademiaService {

    private final Repositorio<Aluno> alunos;
    private final Repositorio<Funcionario> funcionarios;

    public AcademiaService(Repositorio<Aluno> alunos, Repositorio<Funcionario> funcionarios) {
        this.alunos = alunos;
        this.funcionarios = funcionarios;
    }

    public void cadastrarAluno(Aluno aluno) throws DadoInvalidoException {
        for (Aluno a : alunos.listarTodos()) {
            if (a.getCpf().equals(aluno.getCpf())) {
                throw new DadoInvalidoException("Já existe um aluno com o CPF " + aluno.getCpf() + ".");
            }
        }
        alunos.salvar(aluno);
    }

    public List<Aluno> listarAlunos() {
        return alunos.listarTodos();
    }

    public void removerAluno(int id) throws RegistroNaoEncontradoException {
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

    // soma o salário de todos os funcionários sem perguntar o cargo (polimorfismo)
    public double calcularFolhaPagamento() {
        double total = 0;
        for (Funcionario f : funcionarios.listarTodos()) {
            total += f.calcularSalario();
        }
        return total;
    }

    // soma a mensalidade de todos os alunos sem perguntar o plano (polimorfismo pela interface Plano)
    public double calcularReceitaMensal() {
        double total = 0;
        for (Aluno a : alunos.listarTodos()) {
            total += a.getPlano().calcularMensalidade();
        }
        return total;
    }
}
