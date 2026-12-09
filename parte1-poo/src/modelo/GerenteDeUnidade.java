package modelo;

import excecao.DadoInvalidoException;

public class GerenteDeUnidade extends Funcionario {

    private static final double PERCENTUAL_BONIFICACAO = 0.02;

    private double faturamentoMensal;

    public GerenteDeUnidade(String nome, String cpf, double salarioBase) throws DadoInvalidoException {
        super(nome, cpf, salarioBase);
    }

    public double getFaturamentoMensal() {
        return faturamentoMensal;
    }

    public void setFaturamentoMensal(double faturamentoMensal) throws DadoInvalidoException {
        if (faturamentoMensal < 0) {
            throw new DadoInvalidoException("O faturamento não pode ser negativo.");
        }
        this.faturamentoMensal = faturamentoMensal;
    }

    // salário base + 2% do faturamento da unidade
    @Override
    public double calcularSalario() {
        return getSalarioBase() + faturamentoMensal * PERCENTUAL_BONIFICACAO;
    }

    @Override
    public String getTipo() {
        return "Gerente de Unidade";
    }
}
