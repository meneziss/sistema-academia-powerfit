package modelo;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// plano Trimestral: R$ 105.00 por mês (pagando 3 meses)
@Entity
@DiscriminatorValue("TRIMESTRAL")
public class PlanoTrimestral extends Plano {

    @Override
    public String getNome() {
        return "Trimestral";
    }

    @Override
    public double calcularMensalidade() {
        return 105.00;
    }
}
