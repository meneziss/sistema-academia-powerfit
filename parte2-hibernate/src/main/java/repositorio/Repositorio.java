package repositorio;

import excecao.RegistroNaoEncontradoException;
import java.util.List;
import modelo.Identificavel;

// interface que define o que dá para fazer com os dados (salvar, buscar, listar, remover).
// na primeira parte quem implementava era o RepositorioEmMemoria; agora é o RepositorioJpa,
// que salva no banco usando o Hibernate. O AcademiaService não precisou mudar por causa disso.
public interface Repositorio<T extends Identificavel> {

    // insere se o objeto é novo (id 0) ou atualiza se já existe
    void salvar(T objeto);

    T buscarPorId(int id) throws RegistroNaoEncontradoException;

    List<T> listarTodos();

    void remover(int id) throws RegistroNaoEncontradoException;
}
