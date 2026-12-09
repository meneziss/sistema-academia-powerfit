package modelo;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// plano Mensal: R$ 120.00 por mês (sem desconto)
@Entity
@DiscriminatorValue("MENSAL")
public class PlanoMensal extends Plano {

    @Override
    public String getNome() {
        return "Mensal";
    }

    @Override
    public double calcularMensalidade() {
        return 120.00;
    }
}
