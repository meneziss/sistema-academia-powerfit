package modelo;

// plano Mensal: R$ 120.00 por mês (sem desconto)
public class PlanoMensal implements Plano {

    @Override
    public String getNome() {
        return "Mensal";
    }

    @Override
    public double calcularMensalidade() {
        return 120.00;
    }
}
