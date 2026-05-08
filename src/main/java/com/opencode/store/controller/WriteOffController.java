package com.opencode.store.controller;

import com.opencode.store.service.StoreService;
import com.opencode.store.web.WriteOffForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/write-offs")
public class WriteOffController {

    private final StoreService storeService;

    public WriteOffController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public String writeOffs(Model model) {
        fillModel(model, storeService.buildWriteOffForm());
        return "writeoffs";
    }

    @PostMapping
    public String createWriteOff(@Valid WriteOffForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fillModel(model, form);
            return "writeoffs";
        }

        try {
            storeService.registerWriteOff(form);
            redirectAttributes.addFlashAttribute("message", "Списание сохранено");
            return "redirect:/write-offs";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            fillModel(model, form);
            model.addAttribute("pageError", exception.getMessage());
            return "writeoffs";
        }
    }

    private void fillModel(Model model, WriteOffForm form) {
        model.addAttribute("writeOffForm", form);
        model.addAttribute("writeOffs", storeService.getAllWriteOffs());
        model.addAttribute("itemViews", storeService.getAllItemViews());
        model.addAttribute("writeOffReasons", storeService.getWriteOffReasons());
    }
}
