package modelo;

// plano Trimestral: R$ 105.00 por mês (pagando 3 meses)
public class PlanoTrimestral implements Plano {

    @Override
    public String getNome() {
        return "Trimestral";
    }

    @Override
    public double calcularMensalidade() {
        return 105.00;
    }
}
