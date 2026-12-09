package modelo;

import excecao.DadoInvalidoException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

// abstrata: todo funcionário pertence a um cargo específico.
// todos os cargos ficam na tabela funcionario, a coluna "cargo" diz qual é
@Entity
@Table(name = "funcionario")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "cargo")
public abstract class Funcionario extends Pessoa {

    @Column(name = "salario_base", nullable = false)
    private double salarioBase;

    // construtor vazio exigido pelo JPA
    protected Funcionario() {
    }

    public Funcionario(String nome, String cpf, Contato contato, double salarioBase) throws DadoInvalidoException {
        super(nome, cpf, contato);
        setSalarioBase(salarioBase);
    }

    public double getSalarioBase() {
        return salarioBase;
    }

    public void setSalarioBase(double salarioBase) throws DadoInvalidoException {
        if (salarioBase < 0) {
            throw new DadoInvalidoException("O salário base não pode ser negativo.");
        }
        this.salarioBase = salarioBase;
    }

    // cada cargo calcula o salário do seu jeito (polimorfismo)
    public abstract double calcularSalario();
}
