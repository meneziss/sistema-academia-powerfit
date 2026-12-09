package repositorio;

import excecao.RegistroNaoEncontradoException;
import java.util.List;
import modelo.Identificavel;

// interface que define o que dá para fazer com os dados (salvar, buscar, listar, remover).
// hoje os dados ficam na memória, mas no futuro basta criar outra classe que implemente
// esta interface usando banco de dados, sem precisar mudar o resto do sistema.
public interface Repositorio<T extends Identificavel> {

    void salvar(T objeto);

    T buscarPorId(int id) throws RegistroNaoEncontradoException;

    List<T> listarTodos();

    void remover(int id) throws RegistroNaoEncontradoException;
}
