package modelo;

import excecao.DadoInvalidoException;

// abstrata: todo funcionário pertence a um cargo específico
public abstract class Funcionario extends Pessoa {

    private double salarioBase;

    public Funcionario(String nome, String cpf, double salarioBase) throws DadoInvalidoException {
        super(nome, cpf);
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
