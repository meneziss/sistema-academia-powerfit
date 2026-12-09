package modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

// objeto de valor: não tem tabela nem id próprio, as colunas ficam na tabela de quem usa (aluno ou funcionario)
@Embeddable
public class Contato {

    @Column(name = "telefone", length = 20)
    private String telefone;

    @Column(name = "email", length = 100)
    private String email;

    // construtor vazio exigido pelo JPA
    protected Contato() {
    }

    public Contato(String telefone, String email) {
        this.telefone = telefone;
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return "tel. " + telefone + ", " + email;
    }
}
