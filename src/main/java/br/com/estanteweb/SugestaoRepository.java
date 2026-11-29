package br.com.estanteweb;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SugestaoRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void salvar(Sugestao sugestao) {
        String sql = "INSERT INTO sugestao (nome_cliente, livro_sugerido) VALUES (?, ?)";
        jdbcTemplate.update(sql, sugestao.getNomeCliente(), sugestao.getLivroSugerido());
    }

    public List<Sugestao> listarTodas() {
        String sql = "SELECT * FROM sugestao";
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(sql);

        List<Sugestao> sugestoes = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            sugestoes.add(Sugestao.deMap(linha));
        }
        return sugestoes;
    }

    public List<Sugestao> buscar(String nomeCliente, String livroSugerido) {
        StringBuilder sql = new StringBuilder("SELECT * FROM sugestao WHERE 1=1");
        List<Object> parametros = new ArrayList<>();

        if (nomeCliente != null && !nomeCliente.isBlank()) {
            sql.append(" AND nome_cliente LIKE ?");
            parametros.add("%" + nomeCliente.trim() + "%");
        }
        if (livroSugerido != null && !livroSugerido.isBlank()) {
            sql.append(" AND livro_sugerido LIKE ?");
            parametros.add("%" + livroSugerido.trim() + "%");
        }

        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(sql.toString(), parametros.toArray());

        List<Sugestao> sugestoes = new ArrayList<>();
        for (Map<String, Object> linha : linhas) {
            sugestoes.add(Sugestao.deMap(linha));
        }
        return sugestoes;
    }
}
