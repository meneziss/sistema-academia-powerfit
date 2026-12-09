package excecao;

// lançada quando algum dado informado não respeita as regras do sistema
public class DadoInvalidoException extends Exception {

    public DadoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
