package modelo;

import excecao.DadoInvalidoException;

// classe abstrata: não existe uma "Pessoa" genérica no sistema, só Aluno ou Funcionario
public abstract class Pessoa implements Identificavel {

    private int id;
    private String nome;
    private final String cpf;

    public Pessoa(String nome, String cpf) throws DadoInvalidoException {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new DadoInvalidoException("O CPF é obrigatório.");
        }
        setNome(nome);
        this.cpf = cpf;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws DadoInvalidoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DadoInvalidoException("O nome é obrigatório.");
        }
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    // cada subclasse diz qual é o seu tipo
    public abstract String getTipo();

    @Override
    public String toString() {
        return "[" + id + "] " + nome + " (CPF " + cpf + ") - " + getTipo();
    }
}
