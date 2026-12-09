package excecao;

// lançada quando um registro procurado pelo id não existe
public class RegistroNaoEncontradoException extends Exception {

    public RegistroNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
