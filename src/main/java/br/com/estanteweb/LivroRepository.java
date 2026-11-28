package br.com.estanteweb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Missão 1.1: @Repository torna a classe um bean gerenciado pelo Spring
@Repository
public class LivroRepository {

    // Missão 1.1: o Spring injeta o JdbcTemplate que ele mesmo montou
    // a partir do application.properties (Semana 6)
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Missão 3.3: busca o acervo no banco e converte cada linha em Livro
    public List<Livro> listarTodos() {
        String sql = "SELECT * FROM livro";
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(sql);

        List<Livro> livros = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            livros.add(Livro.deMap(linha));
        }
        return livros;
    }

    // Missão 1.2: livros cujo título CONTÉM o termo.
    // Termo ausente ou em branco = acervo inteiro (sem WHERE).
    public List<Livro> buscarPorTitulo(String termo) {
        if (termo == null || termo.isBlank()) {
            return listarTodos();
        }

        // Os curingas % fazem parte do VALOR do parâmetro, nunca do comando:
        // o marcador ? fica sozinho no SQL e o driver cuida das aspas.
        String sql = "SELECT * FROM livro WHERE titulo LIKE ?";
        String padrao = "%" + termo.trim() + "%";
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(sql, padrao);

        List<Livro> encontrados = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            encontrados.add(Livro.deMap(linha));
        }
        return encontrados;
    }

    // Missão 3.2: filtros opcionais (título e/ou autor), um único comando montado por partes.
    // Cada filtro que chegou acrescenta UMA condição ao SQL e UM valor à lista,
    // sempre na mesma ordem: a n-ésima '?' do comando corresponde ao n-ésimo valor.
    public List<Livro> buscar(String termo, String autor) {
        StringBuilder sql = new StringBuilder("SELECT * FROM livro WHERE 1 = 1");
        List<Object> valores = new ArrayList<>();

        if (termo != null && !termo.isBlank()) {
            sql.append(" AND titulo LIKE ?");
            valores.add("%" + termo.trim() + "%");
        }
        if (autor != null && !autor.isBlank()) {
            sql.append(" AND autor LIKE ?");
            valores.add("%" + autor.trim() + "%");
        }

        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(sql.toString(), valores.toArray());

        List<Livro> encontrados = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            encontrados.add(Livro.deMap(linha));
        }
        return encontrados;
    }

    // Missão 2.1: a contagem agora é feita pelo próprio banco
    public int contarLivros(){
        String sql = "SELECT COUNT(*) FROM livro";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // Missão 4.1: o filtro é feito pelo banco, com parâmetro posicional (?)
    public List<Livro> listarAtePreco(double precoMaximo){
        String sql = "SELECT * FROM livro WHERE preco <= ?";
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(sql, precoMaximo);

        List<Livro> encontrados = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            encontrados.add(Livro.deMap(linha));
        }
        return encontrados;
    }

    // Missão 4.4 (desafio): soma dos preços de todo o acervo
    public double somarValorAcervo(){
        String sql = "SELECT SUM(preco) FROM livro";
        Double total = jdbcTemplate.queryForObject(sql, Double.class);
        // SUM devolve NULL quando a tabela está vazia
        return total != null ? total : 0.0;
    }

    // Busca um livro pelo id; devolve null quando não existe
    public Livro buscarPorId(Long id) {
        String sql = "SELECT * FROM livro WHERE id = ?";
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(sql, id);
        if (linhas.isEmpty()) {
            return null;
        }
        return Livro.deMap(linhas.get(0));
    }

    public void salvar(Livro livro) {
        jdbcTemplate.update(
                "INSERT INTO livro (titulo, autor, ano, preco) VALUES (?, ?, ?, ?)",
                livro.getTitulo(),
                livro.getAutor(),
                livro.getAno(),
                livro.getPreco());
    }

    public void atualizar(Livro livro) {
        jdbcTemplate.update(
                "UPDATE livro SET titulo = ?, autor = ?, ano = ?, preco = ? WHERE id = ?",
                livro.getTitulo(),
                livro.getAutor(),
                livro.getAno(),
                livro.getPreco(),
                livro.getId());
    }

    public void excluir(Long id) {
        jdbcTemplate.update("DELETE FROM livro WHERE id = ?", id);
    }
}
