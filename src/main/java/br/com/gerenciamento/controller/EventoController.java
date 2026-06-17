package br.com.gerenciamento.controller;

import br.com.gerenciamento.model.Evento;
import br.com.gerenciamento.model.Usuario;
import br.com.gerenciamento.repository.EventoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
public class EventoController {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private br.com.gerenciamento.repository.InscricaoRepository inscricaoRepository;

    // Diretório onde as imagens dos eventos serão salvas (absoluto)
    private final Path uploadDir = Paths.get("uploads", "eventos").toAbsolutePath();

    // Método auxiliar para verificar se o usuário logado é ADMIN
    private boolean isAdmin(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        return usuario != null && "ADMIN".equals(usuario.getRole());
    }

    // Método auxiliar para salvar imagem no disco
    private String salvarImagem(MultipartFile file) throws IOException {
        Files.createDirectories(uploadDir);

        String extensao = file.getOriginalFilename()
                .substring(file.getOriginalFilename().lastIndexOf("."));
        String nomeArquivo = UUID.randomUUID().toString() + extensao;

        Path destino = uploadDir.resolve(nomeArquivo);
        Files.copy(file.getInputStream(), destino);

        return nomeArquivo;
    }

    // Método auxiliar para apagar imagem do disco
    private void apagarImagem(String nomeArquivo) {
        if (nomeArquivo != null) {
            try {
                Files.deleteIfExists(uploadDir.resolve(nomeArquivo));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @GetMapping("/inserirEventos")
    public ModelAndView formularioEvento(HttpSession session) {
        if (!isAdmin(session)) {
            return new ModelAndView("redirect:/index");
        }
        ModelAndView mv = new ModelAndView("home/formEvento");
        mv.addObject("evento", new Evento());
        return mv;
    }

    @PostMapping("/salvarEvento")
    public String salvarEvento(Evento evento,
                               @RequestParam(value = "file", required = false) MultipartFile file,
                               HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/index";
        }

        try {
            if (file != null && !file.isEmpty()) {
                // Se está editando, apaga a imagem antiga
                if (evento.getId() != null) {
                    Evento existente = eventoRepository.findById(evento.getId()).orElse(null);
                    if (existente != null) {
                        apagarImagem(existente.getImagem());
                    }
                }
                evento.setImagem(salvarImagem(file));
            } else if (evento.getId() != null) {
                // Se não enviou imagem nova na edição, mantém a anterior
                Evento existente = eventoRepository.findById(evento.getId()).orElse(null);
                if (existente != null) {
                    evento.setImagem(existente.getImagem());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        eventoRepository.save(evento);
        return "redirect:/index";
    }

    // Trocar foto direto do card (ADMIN)
    @PostMapping("/trocarFotoEvento/{id}")
    public String trocarFotoEvento(@PathVariable("id") Long id,
                                   @RequestParam("file") MultipartFile file,
                                   HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/index";
        }

        Evento evento = eventoRepository.findById(id).orElse(null);
        if (evento == null) {
            return "redirect:/index";
        }

        try {
            if (file != null && !file.isEmpty()) {
                apagarImagem(evento.getImagem());
                evento.setImagem(salvarImagem(file));
                eventoRepository.save(evento);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return "redirect:/index";
    }

    @GetMapping("/editarEvento/{id}")
    public ModelAndView editarEvento(@PathVariable("id") Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return new ModelAndView("redirect:/index");
        }
        ModelAndView mv = new ModelAndView("home/formEvento");
        Evento evento = eventoRepository.findById(id).orElse(null);
        mv.addObject("evento", evento);
        return mv;
    }

    @GetMapping("/excluirEvento/{id}")
    public String excluirEvento(@PathVariable("id") Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/index";
        }

        Evento evento = eventoRepository.findById(id).orElse(null);
        if (evento != null) {
            apagarImagem(evento.getImagem());
        }

        eventoRepository.deleteById(id);
        return "redirect:/index";
    }

    @GetMapping("/participantesEvento/{id}")
    public ModelAndView listarParticipantes(@PathVariable("id") Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return new ModelAndView("redirect:/index");
        }

        Evento evento = eventoRepository.findById(id).orElse(null);
        if (evento == null) {
            return new ModelAndView("redirect:/index");
        }

        ModelAndView mv = new ModelAndView("home/participantes");
        mv.addObject("evento", evento);
        mv.addObject("inscricoes", inscricaoRepository.findByEventoId(id));
        mv.addObject("usuario", session.getAttribute("usuarioLogado"));
        return mv;
    }
}
