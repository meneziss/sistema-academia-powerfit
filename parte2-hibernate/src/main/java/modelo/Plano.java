package modelo;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

// virou classe abstrata (antes era interface) porque interface não pode ser entidade no JPA.
// todos os planos ficam na mesma tabela, a coluna "tipo" diz qual é o plano
@Entity
@Table(name = "plano")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Plano implements Identificavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // lado "Um" do relacionamento bidirecional: mappedBy aponta para o atributo "plano" da classe Aluno
    @OneToMany(mappedBy = "plano")
    private List<Aluno> alunos = new ArrayList<>();

    @Override
    public int getId() {
        return id;
    }

    public List<Aluno> getAlunos() {
        return alunos;
    }

    public abstract String getNome();

    public abstract double calcularMensalidade();

    @Override
    public String toString() {
        return "[" + id + "] " + getNome();
    }
}
