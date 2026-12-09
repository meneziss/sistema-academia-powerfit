package modelo;

import excecao.DadoInvalidoException;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

// classe abstrata: não existe uma "Pessoa" genérica no sistema, só Aluno ou Funcionario.
// @MappedSuperclass: Pessoa não tem tabela, os campos dela vão para a tabela de cada subclasse
@MappedSuperclass
public abstract class Pessoa implements Identificavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 100)
    private String nome;

    // sem setter: o CPF não muda depois do cadastro
    @Column(nullable = false, unique = true, length = 14, updatable = false)
    private String cpf;

    @Embedded
    private Contato contato;

    // construtor vazio exigido pelo JPA
    protected Pessoa() {
    }

    public Pessoa(String nome, String cpf, Contato contato) throws DadoInvalidoException {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new DadoInvalidoException("O CPF é obrigatório.");
        }
        setNome(nome);
        this.cpf = cpf;
        this.contato = contato;
    }

    @Override
    public int getId() {
        return id;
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

    public Contato getContato() {
        return contato;
    }

    public void setContato(Contato contato) {
        this.contato = contato;
    }

    // cada subclasse diz qual é o seu tipo
    public abstract String getTipo();

    @Override
    public String toString() {
        return "[" + id + "] " + nome + " (CPF " + cpf + ") - " + getTipo();
    }
}
