package modelo;

import excecao.DadoInvalidoException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("PERSONAL")
public class PersonalTrainer extends Funcionario {

    private static final double COMISSAO_POR_ALUNO = 80.00;

    // antes era só um contador (quantidadeAlunos), agora guarda os alunos de verdade.
    // um personal atende vários alunos e um aluno pode ter mais de um personal (N:M).
    // @JoinTable cria a tabela personal_aluno sem precisar de uma classe para ela
    @ManyToMany
    @JoinTable(name = "personal_aluno",
            joinColumns = @JoinColumn(name = "personal_id"),
            inverseJoinColumns = @JoinColumn(name = "aluno_id"))
    private List<Aluno> alunos = new ArrayList<>();

    // construtor vazio exigido pelo JPA
    protected PersonalTrainer() {
    }

    public PersonalTrainer(String nome, String cpf, Contato contato, double salarioBase) throws DadoInvalidoException {
        super(nome, cpf, contato, salarioBase);
    }

    public int getQuantidadeAlunos() {
        return alunos.size();
    }

    // lista só para leitura: só muda pelos métodos adicionarAluno e removerAluno
    public List<Aluno> getAlunos() {
        return List.copyOf(alunos);
    }

    // atualiza os dois lados do relacionamento
    public void adicionarAluno(Aluno aluno) throws DadoInvalidoException {
        if (alunos.contains(aluno)) {
            throw new DadoInvalidoException(aluno.getNome() + " já é aluno deste personal.");
        }
        alunos.add(aluno);
        aluno.getPersonais().add(this);
    }

    public void removerAluno(Aluno aluno) throws DadoInvalidoException {
        if (!alunos.remove(aluno)) {
            throw new DadoInvalidoException(aluno.getNome() + " não é aluno deste personal.");
        }
        aluno.getPersonais().remove(this);
    }

    // salário base + R$ 80,00 por aluno particular
    @Override
    public double calcularSalario() {
        return getSalarioBase() + alunos.size() * COMISSAO_POR_ALUNO;
    }

    @Override
    public String getTipo() {
        return "Personal Trainer, " + alunos.size() + " aluno(s)";
    }
}
