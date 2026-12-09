package modelo;

import excecao.DadoInvalidoException;

public class Aluno extends Pessoa {

    private Plano plano;

    public Aluno(String nome, String cpf, Plano plano) throws DadoInvalidoException {
        super(nome, cpf);
        setPlano(plano);
    }

    public Plano getPlano() {
        return plano;
    }

    public void setPlano(Plano plano) throws DadoInvalidoException {
        if (plano == null) {
            throw new DadoInvalidoException("O aluno precisa ter um plano.");
        }
        this.plano = plano;
    }

    @Override
    public String getTipo() {
        return "Aluno, plano " + plano.getNome();
    }
}
