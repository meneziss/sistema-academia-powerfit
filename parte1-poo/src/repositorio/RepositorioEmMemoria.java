package repositorio;

import excecao.RegistroNaoEncontradoException;
import java.util.ArrayList;
import java.util.List;
import modelo.Identificavel;

// guarda os dados numa lista enquanto o programa está rodando
public class RepositorioEmMemoria<T extends Identificavel> implements Repositorio<T> {

    private final List<T> dados = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public void salvar(T objeto) {
        objeto.setId(proximoId);
        proximoId++;
        dados.add(objeto);
    }

    @Override
    public T buscarPorId(int id) throws RegistroNaoEncontradoException {
        for (T objeto : dados) {
            if (objeto.getId() == id) {
                return objeto;
            }
        }
        throw new RegistroNaoEncontradoException("Nenhum registro encontrado com o id " + id + ".");
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(dados);
    }

    @Override
    public void remover(int id) throws RegistroNaoEncontradoException {
        dados.remove(buscarPorId(id));
    }
}
