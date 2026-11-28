package br.com.estanteweb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class SugestaoRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void salvar(Sugestao sugestao) {
        jdbcTemplate.update(
                "INSERT INTO sugestao (nome_cliente, livro_sugerido) VALUES (?, ?)",
                sugestao.getNomeCliente(),
                sugestao.getLivroSugerido());
    }

    public List<Sugestao> listarTodas() {
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList("SELECT * FROM sugestao");
        List<Sugestao> sugestoes = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            sugestoes.add(Sugestao.deMap(linha));
        }
        return sugestoes;
    }

    // Missão 4.1: filtros opcionais por nome do cliente e/ou livro sugerido.
    // Na condição SQL vale o nome da COLUNA (nome_cliente, livro_sugerido).
    public List<Sugestao> buscar(String nomeCliente, String livroSugerido) {
        StringBuilder sql = new StringBuilder("SELECT * FROM sugestao WHERE 1 = 1");
        List<Object> valores = new ArrayList<>();

        if (nomeCliente != null && !nomeCliente.isBlank()) {
            sql.append(" AND nome_cliente LIKE ? ESCAPE '!'");
            valores.add("%" + escaparCuringas(nomeCliente.trim()) + "%");
        }
        if (livroSugerido != null && !livroSugerido.isBlank()) {
            sql.append(" AND livro_sugerido LIKE ? ESCAPE '!'");
            valores.add("%" + escaparCuringas(livroSugerido.trim()) + "%");
        }

        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(sql.toString(), valores.toArray());
        List<Sugestao> sugestoes = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            sugestoes.add(Sugestao.deMap(linha));
        }
        return sugestoes;
    }

    // Missão 4.3 (desafio): dentro de um LIKE, % e _ são curingas. Para que o usuário
    // possa buscar esses caracteres literalmente, cada um é precedido do caractere de
    // escape ('!', declarado em ESCAPE '!'). O próprio '!' é escapado PRIMEIRO,
    // senão o escape que acabamos de inserir seria escapado de novo.
    private String escaparCuringas(String termo) {
        return termo
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }

    public int contarSugestoes() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sugestao", Integer.class);
    }
}
