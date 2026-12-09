package modelo;

import excecao.DadoInvalidoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

// cobrança de um mês de um aluno. Guarda o valor do momento em que foi gerada,
// então se o preço do plano mudar depois, as mensalidades antigas não mudam
@Entity
@Table(name = "mensalidade")
public class Mensalidade implements Identificavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // lado "Muitos": aqui fica a chave estrangeira aluno_id
    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @Column(nullable = false)
    private LocalDate vencimento;

    @Column(nullable = false)
    private double valor;

    // STRING: salva o nome do enum (PENDENTE/PAGA) e não a posição (0/1)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusMensalidade status;

    @Column(name = "data_pagamento")
    private LocalDate dataPagamento;

    // construtor vazio exigido pelo JPA
    protected Mensalidade() {
    }

    // só o Aluno cria mensalidades (ver Aluno.gerarMensalidade)
    Mensalidade(Aluno aluno, LocalDate vencimento, double valor) {
        this.aluno = aluno;
        this.vencimento = vencimento;
        this.valor = valor;
        this.status = StatusMensalidade.PENDENTE;
    }

    public void pagar() throws DadoInvalidoException {
        if (status == StatusMensalidade.PAGA) {
            throw new DadoInvalidoException("Esta mensalidade já está paga.");
        }
        status = StatusMensalidade.PAGA;
        dataPagamento = LocalDate.now();
    }

    @Override
    public int getId() {
        return id;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public LocalDate getVencimento() {
        return vencimento;
    }

    public double getValor() {
        return valor;
    }

    public StatusMensalidade getStatus() {
        return status;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }
}
