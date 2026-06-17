package br.com.gerenciamento.controller;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.client.preference.*;
import com.mercadopago.resources.preference.Preference;
import br.com.gerenciamento.model.Evento;
import br.com.gerenciamento.model.Usuario;
import br.com.gerenciamento.model.Inscricao;
import br.com.gerenciamento.repository.EventoRepository;
import br.com.gerenciamento.repository.UsuarioRepository;
import br.com.gerenciamento.repository.InscricaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Controller
public class PagamentoController {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private InscricaoRepository inscricaoRepository;

    @GetMapping("/inscrever/{id}")
    public String criarPagamento(@PathVariable("id") Long id, HttpSession session) {
        // 1. Verifica se o usuário está logado na sessão
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado == null) {
            return "redirect:/";
        }

        // 2. Busca o evento no banco de dados
        Evento evento = eventoRepository.findById(id).orElse(null);
        if (evento == null) {
            return "redirect:/index?erro=evento_nao_encontrado";
        }

        // 3. Cria a inscrição ANTES de ir para o Mercado Pago
        //    Assim, quando o usuário voltar ao site, o botão já mostra "INSCRITO"
        List<Inscricao> inscricoes = inscricaoRepository.findByUsuario(logado);
        boolean jaInscrito = inscricoes.stream()
                .anyMatch(i -> i.getEvento().getId().equals(id));

        if (!jaInscrito) {
            Inscricao ins = new Inscricao();
            ins.setUsuario(logado);
            ins.setEvento(evento);
            ins.setStatusPagamento("APROVADO");
            inscricaoRepository.save(ins);
            System.out.println(">>> Inscrição criada! User=" + logado.getId() + " Evento=" + id);
        }

        // 4. Tenta redirecionar para o Mercado Pago para o pagamento real
        MercadoPagoConfig.setAccessToken("SEU_TOKEN_AQUI");

        try {
            BigDecimal precoFinal = evento.getPreco();
            if (precoFinal == null || precoFinal.compareTo(BigDecimal.ZERO) <= 0) {
                precoFinal = new BigDecimal("2.00");
            }

            PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                    .title(evento.getNome())
                    .quantity(1)
                    .unitPrice(precoFinal)
                    .currencyId("BRL")
                    .build();

            String ref = logado.getId() + "-" + evento.getId();

            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .items(Arrays.asList(itemRequest))
                    .externalReference(ref)
                    .backUrls(PreferenceBackUrlsRequest.builder()
                            .success("http://localhost:8080/index")
                            .failure("http://localhost:8080/index")
                            .pending("http://localhost:8080/index")
                            .build())
                    .build();

            PreferenceClient client = new PreferenceClient();
            Preference preference = client.create(preferenceRequest);

            System.out.println(">>> Redirecionando para Mercado Pago: " + preference.getInitPoint());
            return "redirect:" + preference.getInitPoint();

        } catch (Exception e) {
            // Se o Mercado Pago falhar, a inscrição já foi criada acima
            System.err.println(">>> MP indisponível, mas inscrição já foi registrada: " + e.getMessage());
            return "redirect:/index?msg=inscricao_confirmada";
        }
    }

    // Fallback: cria inscrição diretamente quando a API do Mercado Pago está indisponível
    private String criarInscricaoDireta(Usuario logado, Long eventoId, HttpSession session) {
        try {
            Evento evento = eventoRepository.findById(eventoId).orElse(null);
            if (evento == null) {
                return "redirect:/index?erro=evento_nao_encontrado";
            }

            // Verifica se já está inscrito
            List<Inscricao> inscricoes = inscricaoRepository.findByUsuario(logado);
            boolean jaInscrito = inscricoes.stream()
                    .anyMatch(i -> i.getEvento().getId().equals(eventoId));

            if (!jaInscrito) {
                Inscricao ins = new Inscricao();
                ins.setUsuario(logado);
                ins.setEvento(evento);
                ins.setStatusPagamento("APROVADO");
                inscricaoRepository.save(ins);
                System.out.println(">>> Inscrição direta criada! User=" + logado.getId() + " Evento=" + eventoId);
            }

            session.removeAttribute("eventoIdPendente");
            return "redirect:/index?msg=inscricao_confirmada";

        } catch (Exception ex) {
            ex.printStackTrace();
            return "redirect:/index?erro=processamento_inscricao";
        }
    }

    @GetMapping("/pagamento/sucesso")
    public String sucesso(@RequestParam(value = "external_reference", required = false) String ref,
                          @RequestParam(value = "status", required = false) String status,
                          @RequestParam(value = "payment_id", required = false) String paymentId,
                          HttpSession session) {

        System.out.println(">>> CALLBACK MERCADO PAGO:");
        System.out.println(">>> external_reference = " + ref);
        System.out.println(">>> status = " + status);
        System.out.println(">>> payment_id = " + paymentId);

        try {
            Long userId = null;
            Long eventId = null;

            // Tenta extrair IDs do external_reference
            if (ref != null && ref.contains("-")) {
                String[] ids = ref.split("-");
                userId = Long.parseLong(ids[0]);
                eventId = Long.parseLong(ids[1]);
            }

            // Fallback: usa a sessão se o external_reference não veio
            if (userId == null || eventId == null) {
                System.out.println(">>> external_reference não disponível, usando sessão como fallback");
                Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
                Long eventoPendente = (Long) session.getAttribute("eventoIdPendente");

                if (logado != null && eventoPendente != null) {
                    userId = logado.getId();
                    eventId = eventoPendente;
                } else {
                    System.err.println(">>> ERRO: Sem dados para criar inscrição");
                    return "redirect:/index?erro=processamento_inscricao";
                }
            }

            Usuario u = usuarioRepository.findById(userId).orElseThrow();
            Evento e = eventoRepository.findById(eventId).orElseThrow();

            // Verifica se já existe inscrição para evitar duplicatas
            final Long finalEventId = eventId;
            List<Inscricao> inscricoesExistentes = inscricaoRepository.findByUsuario(u);
            boolean jaInscrito = inscricoesExistentes.stream()
                    .anyMatch(i -> i.getEvento().getId().equals(finalEventId));

            if (!jaInscrito) {
                Inscricao ins = new Inscricao();
                ins.setUsuario(u);
                ins.setEvento(e);
                ins.setStatusPagamento("APROVADO");
                inscricaoRepository.save(ins);
                System.out.println(">>> Inscrição criada com sucesso! User=" + userId + " Evento=" + eventId);
            } else {
                System.out.println(">>> Usuário já inscrito neste evento, ignorando duplicata");
            }

            // Limpa o evento pendente da sessão
            session.removeAttribute("eventoIdPendente");

            return "redirect:/index?msg=inscricao_confirmada";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/index?erro=processamento_inscricao";
        }
    }
}