package modelo;

// plano Anual: R$ 90.00 por mês (pagando 12 meses)
public class PlanoAnual implements Plano {

    @Override
    public String getNome() {
        return "Anual";
    }

    @Override
    public double calcularMensalidade() {
        return 90.00;
    }
}
