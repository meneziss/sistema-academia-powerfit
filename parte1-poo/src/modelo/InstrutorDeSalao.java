package modelo;

import excecao.DadoInvalidoException;

public class InstrutorDeSalao extends Funcionario {

    private static final double BONUS_INSALUBRIDADE = 250.00;

    public InstrutorDeSalao(String nome, String cpf, double salarioBase) throws DadoInvalidoException {
        super(nome, cpf, salarioBase);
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
