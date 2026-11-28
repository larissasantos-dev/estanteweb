package br.com.estanteweb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SugestaoController {

    @Autowired
    private SugestaoRepository repositorioSugestao;

    @GetMapping("/sugestoes/nova")
    public String paginaNovaSugestao(@RequestParam(required = false) String nomeCliente, Model model){
        model.addAttribute("nomeCliente", nomeCliente);
        return "sugestao-nova";
    }

    @PostMapping("/sugestoes")
    public String receberSugestao(Model model,
                                  @RequestParam String nomeCliente, @RequestParam String livroSugerido){

        if(nomeCliente.isBlank() || livroSugerido.isBlank()){
            model.addAttribute("erro", "Obrigatório informar nome e livro");
            model.addAttribute("nomeCliente", nomeCliente);
            model.addAttribute("livroSugerido", livroSugerido);
            return "sugestao-nova";
        }

        repositorioSugestao.salvar(new Sugestao(nomeCliente, livroSugerido));

        return "redirect:/sugestoes?enviada=true";
    }

    @GetMapping("/sugestoes")
    public String listarSugestoes(@RequestParam(required = false) Boolean enviada,
                                  @RequestParam(required = false) String nomeCliente,
                                  @RequestParam(required = false) String livroSugerido,
                                  Model model){
        model.addAttribute("sugestoes", repositorioSugestao.buscar(nomeCliente, livroSugerido));
        model.addAttribute("nomeCliente", nomeCliente);
        model.addAttribute("livroSugerido", livroSugerido);
        model.addAttribute("enviada", enviada);
        return "sugestoes";
    }
}
