package modelo;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// plano Anual: R$ 90.00 por mês (pagando 12 meses)
@Entity
@DiscriminatorValue("ANUAL")
public class PlanoAnual extends Plano {

    @Override
    public String getNome() {
        return "Anual";
    }

    @Override
    public double calcularMensalidade() {
        return 90.00;
    }
}
