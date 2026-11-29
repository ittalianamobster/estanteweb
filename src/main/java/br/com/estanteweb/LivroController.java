package br.com.estanteweb;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;

@Controller
public class LivroController {

    @Autowired
    private LivroRepository repository;

    @ResponseBody
    @GetMapping(value = "/livros", produces = "text/plain")
    public String listarLivros() {
        List<Livro> livros = repository.listarTodos();

        StringBuilder resposta = new StringBuilder("Acervo EstanteWeb: ");
        for (int i = 0; i < livros.size(); i++) {
            Livro l = livros.get(i);
            resposta.append(l.getTitulo())
                    .append(", de ")
                    .append(l.getAutor())
                    .append(" (R$ ")
                    .append(l.getPreco())
                    .append(")");
            if (i < livros.size() - 1) {
                resposta.append(" | ");
            }
        }
        return resposta.toString();
    }

    @ResponseBody
    @GetMapping("/livros/total")
    public String totalLivros() {
        return "O acervo tem " + repository.contarLivros() + " livros.";
    }

    @GetMapping("/livros/html")
    public String listarLivrosHtml(@RequestParam(required = false) String q,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) String ordem,
            Model model) {
        boolean temFiltro = (q != null && !q.isBlank()) || (autor != null && !autor.isBlank());

        if (temFiltro) {
            model.addAttribute("livros", repository.buscar(q, autor));
        } else if (ordem == null) {
            model.addAttribute("livros", repository.listarTodos());
        } else {
            model.addAttribute("livros", repository.listarOrdenadoPor(ordem));
        }
        model.addAttribute("q", q);
        model.addAttribute("autor", autor);
        return "livros";
    }

    @GetMapping("/livros/novo")
    public String formularioNovo() {
        return "livro-novo";
    }

    @GetMapping("/livros/{id}")
    public String detalhar(@PathVariable Long id, Model model) {
        Livro livro = buscarOu404(id);

        model.addAttribute("livro", livro);
        model.addAttribute("outros", repository.listarDoMesmoAutor(livro.getAutor(), id));
        return "livro";
    }

    @PostMapping("/livros")
    public String cadastrar(@RequestParam String titulo,
            @RequestParam String autor,
            @RequestParam int ano,
            @RequestParam double preco,
            Model model) {

        String erro = validar(titulo, autor, preco);

        if (erro != null) {
            model.addAttribute("erro", erro);
            model.addAttribute("titulo", titulo);
            model.addAttribute("autor", autor);
            model.addAttribute("ano", ano);
            model.addAttribute("preco", preco);
            return "livro-novo";
        }

        Livro livro = new Livro();
        livro.setTitulo(titulo);
        livro.setAutor(autor);
        livro.setAno(ano);
        livro.setPreco(preco);

        repository.salvar(livro);
        return "redirect:/livros/html";
    }

    @GetMapping(value = "/livros/busca", produces = "text/plain")
    public ResponseEntity<String> buscarPorPreco(@RequestParam(defaultValue = "999") double precoMaximo) {
        List<Livro> livros = repository.listarAtePreco(precoMaximo);

        if (livros.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Nenhum livro encontrado até R$ " + precoMaximo);
        }

        StringBuilder resposta = new StringBuilder("Acervo EstanteWeb: ");
        for (int i = 0; i < livros.size(); i++) {
            Livro l = livros.get(i);
            resposta.append(l.getTitulo())
                    .append(", de ")
                    .append(l.getAutor())
                    .append(" (R$ ")
                    .append(l.getPreco())
                    .append(")");
            if (i < livros.size() - 1) {
                resposta.append(" | ");
            }
        }

        return ResponseEntity.ok()
                .header("X-Total-Encontrados", String.valueOf(livros.size()))
                .body(resposta.toString());
    }

    @ResponseBody
    @GetMapping("/livros/valor-total")
    public String valorTotalAcervo() {
        return "Valor total do acervo: R$ " + repository.somarValorAcervo();
    }

    @ResponseBody
    @GetMapping("/livros/quem-acessa")
    public String quemAcessa(@RequestHeader("User-Agent") String userAgent) {
        return "Você acessou usando: " + userAgent;
    }

    private String validar(String titulo, String autor, double preco) {
        if (titulo.isBlank() || autor.isBlank()) {
            return "Título e autor não podem ficar em branco.";
        }
        if (preco <= 0) {
            return "O preço deve ser maior que zero.";
        }
        return null;
    }

    private Livro buscarOu404(Long id) {
        Livro livro = repository.buscarPorId(id);
        if (livro == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return livro;
    }

    @GetMapping("/livros/{id}/editar")
    public String formularioEditar(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        Livro livro = buscarOu404(id);
        model.addAttribute("id", livro.getId());
        model.addAttribute("titulo", livro.getTitulo());
        model.addAttribute("autor", livro.getAutor());
        model.addAttribute("ano", livro.getAno());
        model.addAttribute("preco", livro.getPreco());
        return "livro-editar";
    }

    @PostMapping("/livros/{id}/editar")
    public String editar(@PathVariable Long id,
            @RequestParam String titulo,
            @RequestParam String autor,
            @RequestParam int ano,
            @RequestParam double preco,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        buscarOu404(id);

        String erro = validar(titulo, autor, preco);
        if (erro != null) {
            model.addAttribute("erro", erro);
            model.addAttribute("id", id);
            model.addAttribute("titulo", titulo);
            model.addAttribute("autor", autor);
            model.addAttribute("ano", ano);
            model.addAttribute("preco", preco);
            return "livro-editar";
        }

        Livro livro = new Livro();
        livro.setId(id);
        livro.setTitulo(titulo);
        livro.setAutor(autor);
        livro.setAno(ano);
        livro.setPreco(preco);

        repository.atualizar(livro);
        return "redirect:/livros/" + id;
    }

    @GetMapping("/livros/{id}/remover")
    public String confirmarRemocao(@PathVariable Long id, Model model) {
        model.addAttribute("livro", buscarOu404(id));
        return "livro-remover";
    }

    @PostMapping("/livros/{id}/remover")
    public String remover(@PathVariable Long id) {
        buscarOu404(id);
        repository.remover(id);
        return "redirect:/livros/html";
    }
}