package evento.itch.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import evento.itch.model.Categoria;
import evento.itch.service.ICategoriaService;

@Controller
@RequestMapping("/categoria")
public class CategoriaController {

    @Autowired
    private ICategoriaService categoriaService;

    @GetMapping("/listacategoria")
    public String mostrarListaCategoria(Model model) {
        model.addAttribute("listaCategoria", categoriaService.buscarTodasLasCategorias());
        return "categoria/listaCategoria";
    }

    @GetMapping("/nuevacategoria")
    public String registrarCategoria(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "categoria/formCategoria";
    }

    @GetMapping("/editar/{id}")
    public String editarCategoria(@PathVariable("id") Long id, Model model) {
        model.addAttribute("categoria", categoriaService.buscarCategoriaPorId(id));
        return "categoria/formCategoria";
    }

    @PostMapping("/guardar")
    public String guardarCategoria(Categoria cate, RedirectAttributes attributes) {
        categoriaService.guardarCategoria(cate);
        attributes.addFlashAttribute("msg", "Categoría guardada correctamente (o reactivada).");
        return "redirect:/categoria/listacategoria";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarCategoria(@PathVariable("id") Long id, RedirectAttributes attributes) {
        categoriaService.eliminarCategoria(id);
        attributes.addFlashAttribute("msg", "Categoría desactivada (estatus = 0).");
        return "redirect:/categoria/listacategoria";
    }

    @GetMapping("/reactivar/{id}")
    public String reactivarCategoria(@PathVariable("id") Long id, RedirectAttributes attributes) {
        categoriaService.reactivarCategoria(id);
        attributes.addFlashAttribute("msg", "Categoría reactivada (estatus = 1).");
        return "redirect:/categoria/listacategoria";
    }
}