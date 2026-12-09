package repositorio;

import excecao.RegistroNaoEncontradoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import modelo.Identificavel;

// implementação do Repositorio usando JPA/Hibernate. É genérica: a mesma classe
// serve para Aluno, Funcionario e Plano, só muda a classe passada no construtor
public class RepositorioJpa<T extends Identificavel> implements Repositorio<T> {

    private final EntityManager em;
    private final Class<T> classe;

    public RepositorioJpa(EntityManager em, Class<T> classe) {
        this.em = em;
        this.classe = classe;
    }

    @Override
    public void salvar(T objeto) {
        executarEmTransacao(() -> {
            if (objeto.getId() == 0) {
                // objeto novo: INSERT (e o cascade salva junto os objetos ligados a ele)
                em.persist(objeto);
            } else if (!em.contains(objeto)) {
                em.merge(objeto);
            }
            // se o objeto já é gerenciado pelo EntityManager, as alterações
            // vão para o banco sozinhas no commit (UPDATE)
        });
    }

    @Override
    public T buscarPorId(int id) throws RegistroNaoEncontradoException {
        T objeto = em.find(classe, id);
        if (objeto == null) {
            throw new RegistroNaoEncontradoException("Nenhum registro encontrado com o id " + id + ".");
        }
        return objeto;
    }

    @Override
    public List<T> listarTodos() {
        String jpql = "SELECT o FROM " + classe.getSimpleName() + " o ORDER BY o.id";
        return em.createQuery(jpql, classe).getResultList();
    }

    @Override
    public void remover(int id) throws RegistroNaoEncontradoException {
        T objeto = buscarPorId(id);
        executarEmTransacao(() -> em.remove(objeto));
    }

    // abre a transação, executa e faz commit; se der erro desfaz tudo (rollback)
    private void executarEmTransacao(Runnable acao) {
        EntityTransaction transacao = em.getTransaction();
        try {
            transacao.begin();
            acao.run();
            transacao.commit();
        } catch (RuntimeException e) {
            if (transacao.isActive()) {
                transacao.rollback();
            }
            throw e;
        }
    }
}
