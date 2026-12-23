package pe.edu.iesptecnojuliaca.codelab.controller;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.edu.iesptecnojuliaca.codelab.service.ContactoService;

@Controller
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @GetMapping("/contacto")
    public String ver(@RequestParam(required = false) String enviado, Model model) {
        model.addAttribute("enviado", enviado != null);
        model.addAttribute("nombre", "");
        model.addAttribute("correo", "");
        model.addAttribute("mensaje", "");
        return "contacto";
    }

    @PostMapping("/contacto")
    public String enviar(@RequestParam(required = false) String nombre,
                         @RequestParam(required = false) String correo,
                         @RequestParam(required = false) String mensaje,
                         Model model,
                         RedirectAttributes redirect) {
        Map<String, String> errores = contactoService.validar(nombre, correo, mensaje);

        if (errores.isEmpty()) {
            redirect.addFlashAttribute("nombreEnviado", nombre == null ? "" : nombre.trim());
            return "redirect:/contacto?enviado=1";
        }

        model.addAttribute("enviado", false);
        model.addAttribute("nombre", nombre == null ? "" : nombre);
        model.addAttribute("correo", correo == null ? "" : correo);
        model.addAttribute("mensaje", mensaje == null ? "" : mensaje);
        model.addAttribute("errores", errores);
        return "contacto";
    }
}
