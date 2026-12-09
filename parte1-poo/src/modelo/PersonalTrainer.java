package modelo;

import excecao.DadoInvalidoException;

public class PersonalTrainer extends Funcionario {

    private static final double COMISSAO_POR_ALUNO = 80.00;

    // sem setter: só muda pelos métodos adicionarAluno e removerAluno
    private int quantidadeAlunos;

    public PersonalTrainer(String nome, String cpf, double salarioBase) throws DadoInvalidoException {
        super(nome, cpf, salarioBase);
    }

    public int getQuantidadeAlunos() {
        return quantidadeAlunos;
    }

    public void adicionarAluno() {
        quantidadeAlunos++;
    }

    public void removerAluno() throws DadoInvalidoException {
        if (quantidadeAlunos == 0) {
            throw new DadoInvalidoException("Este personal não tem alunos para remover.");
        }
        quantidadeAlunos--;
    }

    // salário base + R$ 80,00 por aluno particular
    @Override
    public double calcularSalario() {
        return getSalarioBase() + quantidadeAlunos * COMISSAO_POR_ALUNO;
    }

    @Override
    public String getTipo() {
        return "Personal Trainer, " + quantidadeAlunos + " aluno(s)";
    }
}
