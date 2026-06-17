package br.com.gerenciamento.controller;

import br.com.gerenciamento.repository.UsuarioRepository;
import br.com.gerenciamento.repository.EventoRepository; // Importado
import br.com.gerenciamento.exception.ServiceExc;
import br.com.gerenciamento.model.Usuario;
import br.com.gerenciamento.model.Evento; // Importado
import br.com.gerenciamento.service.ServiceUsuario;
import br.com.gerenciamento.util.Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.security.NoSuchAlgorithmException;
import java.util.List; // Importado
import java.util.ArrayList;
import java.util.stream.Collectors;
import br.com.gerenciamento.repository.InscricaoRepository;
import br.com.gerenciamento.model.Inscricao;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EventoRepository eventoRepository; // Injetado para buscar eventos

    @Autowired
    private InscricaoRepository inscricaoRepository;

    @Autowired
    private ServiceUsuario serviceUsuario;

    @GetMapping("/")
    public ModelAndView landing() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("home/landing");
        return modelAndView;
    }

    @GetMapping("/login")
    public ModelAndView loginPage() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("login/login");
        modelAndView.addObject("usuario", new Usuario());
        return modelAndView;
    }

    @GetMapping("/colecao/corrida")
    public ModelAndView colecaoCorrida() {
        return new ModelAndView("colecao/corrida");
    }

    @GetMapping("/colecao/treino")
    public ModelAndView colecaoTreino() {
        return new ModelAndView("colecao/treino");
    }

    @GetMapping("/colecao/eventos")
    public ModelAndView colecaoEventos() {
        return new ModelAndView("colecao/eventos");
    }

    @GetMapping("/conquistas")
    public ModelAndView conquistas(HttpSession session) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("home/conquistas");
        modelAndView.addObject("usuario", session.getAttribute("usuarioLogado"));
        return modelAndView;
    }

    @GetMapping("/ranking")
    public ModelAndView ranking(HttpSession session) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("home/ranking");
        modelAndView.addObject("usuario", session.getAttribute("usuarioLogado"));
        return modelAndView;
    }

    @GetMapping("/eventos")
    public ModelAndView eventos(HttpSession session) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("home/eventos");

        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        List<Evento> eventos = eventoRepository.findAll();

        List<Long> eventosInscritosIds = new ArrayList<>();
        if (usuarioLogado != null) {
            List<Inscricao> inscricoes = inscricaoRepository.findByUsuario(usuarioLogado);
            eventosInscritosIds = inscricoes.stream()
                .map(i -> i.getEvento().getId())
                .collect(Collectors.toList());
        }

        modelAndView.addObject("usuario", usuarioLogado);
        modelAndView.addObject("eventos", eventos);
        modelAndView.addObject("eventosInscritosIds", eventosInscritosIds);
        return modelAndView;
    }

    @GetMapping("/index")
    public ModelAndView index(HttpSession session) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("home/index");
        
        // BUSCAMOS O USUÁRIO DA SESSÃO
        Usuario usuarioLogado = (Usuario) session.getAttribute("usuarioLogado");
        
        // BUSCAMOS A LISTA DE EVENTOS DO BANCO
        List<Evento> eventos = eventoRepository.findAll();
        
        // BUSCAMOS AS INSCRIÇÕES DO USUÁRIO
        List<Long> eventosInscritosIds = new ArrayList<>();
        if (usuarioLogado != null) {
            List<Inscricao> inscricoes = inscricaoRepository.findByUsuario(usuarioLogado);
            eventosInscritosIds = inscricoes.stream()
                .map(i -> i.getEvento().getId())
                .collect(Collectors.toList());
        }
        
        // PASSAMOS OS OBJETOS PARA O HTML
        modelAndView.addObject("usuario", usuarioLogado);
        modelAndView.addObject("eventos", eventos); // Lista de eventos enviada para o th:each
        modelAndView.addObject("eventosInscritosIds", eventosInscritosIds);
        return modelAndView;
    }

    @GetMapping("/cadastro")
    public ModelAndView cadastrar() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("usuario", new Usuario());
        modelAndView.setViewName("login/cadastro");
        return modelAndView;
    }

    @PostMapping("/salvarUsuario")
    public ModelAndView cadastrar(Usuario usuario) throws Exception {
        ModelAndView modelAndView = new ModelAndView();
        if(usuario.getRole() == null) {
            usuario.setRole("USER");
        }
        serviceUsuario.salvarUsuario(usuario);
        modelAndView.setViewName("redirect:/login");
        return modelAndView;
    }

    @PostMapping("/login")
    public ModelAndView login(@Valid Usuario usuario, BindingResult br,
                              HttpSession session) throws NoSuchAlgorithmException, ServiceExc {
        ModelAndView modelAndView = new ModelAndView();
        
        if(br.hasErrors()) {
            modelAndView.setViewName("login/login");
            return modelAndView;
        }

        Usuario userLogin = serviceUsuario.loginUser(usuario.getUser(), Util.md5(usuario.getSenha()));
        
        if(userLogin == null) {
            modelAndView.setViewName("login/login");
            modelAndView.addObject("usuario", new Usuario());
            modelAndView.addObject("msg","Usuário não encontrado. Tente novamente");
            return modelAndView;
        } else {
            session.setAttribute("usuarioLogado", userLogin);
            return new ModelAndView("redirect:/index");
        }
    }

    @PostMapping("/logout")
    public ModelAndView logout(HttpSession session) {
        session.invalidate();
        return new ModelAndView("redirect:/");
    }
}