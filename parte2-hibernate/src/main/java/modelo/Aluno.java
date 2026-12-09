package modelo;

import excecao.DadoInvalidoException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "aluno")
public class Aluno extends Pessoa {

    // lado "Muitos" do relacionamento com Plano: a chave estrangeira plano_id fica na tabela aluno
    @ManyToOne(optional = false)
    @JoinColumn(name = "plano_id", nullable = false)
    private Plano plano;

    // cascade ALL: salvar ou remover o aluno também salva ou remove as mensalidades dele.
    // orphanRemoval: mensalidade tirada da lista é apagada do banco
    @OneToMany(mappedBy = "aluno", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("vencimento")
    private List<Mensalidade> mensalidades = new ArrayList<>();

    // lado inverso do @ManyToMany: quem controla a tabela personal_aluno é o PersonalTrainer
    @ManyToMany(mappedBy = "alunos")
    private List<PersonalTrainer> personais = new ArrayList<>();

    // construtor vazio exigido pelo JPA
    protected Aluno() {
    }

    public Aluno(String nome, String cpf, Contato contato, Plano plano) throws DadoInvalidoException {
        super(nome, cpf, contato);
        setPlano(plano);
    }

    public Plano getPlano() {
        return plano;
    }

    // atualiza os dois lados do relacionamento bidirecional (aluno e lista do plano)
    public void setPlano(Plano plano) throws DadoInvalidoException {
        if (plano == null) {
            throw new DadoInvalidoException("O aluno precisa ter um plano.");
        }
        if (this.plano != null) {
            this.plano.getAlunos().remove(this);
        }
        this.plano = plano;
        plano.getAlunos().add(this);
    }

    // cria a mensalidade com o valor atual do plano e já coloca na lista do aluno
    public Mensalidade gerarMensalidade(LocalDate vencimento) {
        Mensalidade mensalidade = new Mensalidade(this, vencimento, plano.calcularMensalidade());
        mensalidades.add(mensalidade);
        return mensalidade;
    }

    public Mensalidade buscarMensalidade(int idMensalidade) throws DadoInvalidoException {
        for (Mensalidade m : mensalidades) {
            if (m.getId() == idMensalidade) {
                return m;
            }
        }
        throw new DadoInvalidoException("Este aluno não tem mensalidade com o id " + idMensalidade + ".");
    }

    // lista só para leitura: mensalidades só são criadas por gerarMensalidade()
    public List<Mensalidade> getMensalidades() {
        return List.copyOf(mensalidades);
    }

    public List<PersonalTrainer> getPersonais() {
        return personais;
    }

    @Override
    public String getTipo() {
        return "Aluno, plano " + plano.getNome();
    }
}
