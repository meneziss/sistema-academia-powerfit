package modelo;

import excecao.DadoInvalidoException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("GERENTE")
public class GerenteDeUnidade extends Funcionario {

    private static final double PERCENTUAL_BONIFICACAO = 0.02;

    @Column(name = "faturamento_mensal")
    private double faturamentoMensal;

    // construtor vazio exigido pelo JPA
    protected GerenteDeUnidade() {
    }

    public GerenteDeUnidade(String nome, String cpf, Contato contato, double salarioBase) throws DadoInvalidoException {
        super(nome, cpf, contato, salarioBase);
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
