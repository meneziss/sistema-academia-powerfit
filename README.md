# Sistema Academia PowerFit

Trabalho final da disciplina **Programação Orientada a Objeto com Banco de Dados**.
É um sistema de console em Java para a Academia PowerFit, com cadastro de alunos, funcionários, planos e mensalidades.

O trabalho foi feito em duas partes:

## Parte 1 – POO (sem banco)

Pasta [`parte1-poo`](parte1-poo).

Os dados ficam só em memória (somem quando o programa fecha). Aqui o foco é a orientação a objetos:
herança (`Pessoa` → `Aluno` / `Funcionario` → `InstrutorDeSalao`, `PersonalTrainer`, `GerenteDeUnidade`),
classe abstrata e polimorfismo nos planos (`PlanoMensal`, `PlanoTrimestral`, `PlanoAnual`),
interface `Identificavel`, repositório genérico (`Repositorio` / `RepositorioEmMemoria`) e exceções próprias.

Como rodar: abrir a pasta `parte1-poo` no VS Code e dar Run no `src/app/Principal.java`.
Ou pelo terminal:

```
cd parte1-poo
javac -d bin $(find src -name "*.java")
java -cp bin app.Principal
```

## Parte 2 – Persistência com JPA/Hibernate

Pasta [`parte2-hibernate`](parte2-hibernate).

Mesmo sistema, agora salvando tudo no MySQL com Hibernate. Projeto Maven (Java 17, Hibernate 6.6, mysql-connector-j).

Principais mapeamentos:
- `Plano` é entidade abstrata com herança `SINGLE_TABLE`
- `Aluno` → `Plano`: `@ManyToOne` (e `@OneToMany` do outro lado)
- `Aluno` → `Mensalidade`: `@OneToMany` com cascade
- `PersonalTrainer` ↔ `Aluno`: `@ManyToMany` com a tabela `personal_aluno`
- `Contato` é `@Embeddable` dentro de `Pessoa` (`@MappedSuperclass`)
- `StatusMensalidade` é um enum salvo como texto

Como rodar:
1. Ter o MySQL rodando em `localhost:3306`.
2. Em `src/main/resources/META-INF/persistence.xml`, colocar o usuário e a senha do seu MySQL (está `root`/`root`).
   O banco `academia` é criado sozinho na primeira execução e as tabelas são geradas pelo Hibernate.
3. Rodar:

```
cd parte2-hibernate
mvn compile exec:java
```
