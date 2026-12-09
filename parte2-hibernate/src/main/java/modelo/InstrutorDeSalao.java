package modelo;

import excecao.DadoInvalidoException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("INSTRUTOR")
public class InstrutorDeSalao extends Funcionario {

    private static final double BONUS_INSALUBRIDADE = 250.00;

    // construtor vazio exigido pelo JPA
    protected InstrutorDeSalao() {
    }

    public InstrutorDeSalao(String nome, String cpf, Contato contato, double salarioBase) throws DadoInvalidoException {
        super(nome, cpf, contato, salarioBase);
    }

    // salário base + R$ 250,00 de insalubridade
    @Override
    public double calcularSalario() {
        return getSalarioBase() + BONUS_INSALUBRIDADE;
    }

    @Override
    public String getTipo() {
        return "Instrutor de Salão";
    }
}
