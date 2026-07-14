package com.inventory.management.web;

import com.inventory.management.dto.SupplierDto;
import com.inventory.management.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/suppliers")
@RequiredArgsConstructor
public class SupplierViewController {

    private final SupplierService supplierService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("suppliers", supplierService.getAll());
        return "suppliers/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("supplier", new SupplierDto.Request());
        model.addAttribute("isEdit", false);
        return "suppliers/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("supplier") SupplierDto.Request request,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "suppliers/form";
        }
        supplierService.create(request);
        redirectAttributes.addFlashAttribute("success", "Supplier created successfully.");
        return "redirect:/suppliers";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        var existing = supplierService.getById(id);
        var request = SupplierDto.Request.builder()
                .name(existing.getName())
                .email(existing.getEmail())
                .phone(existing.getPhone())
                .address(existing.getAddress())
                .build();
        model.addAttribute("supplier", request);
        model.addAttribute("supplierId", id);
        model.addAttribute("isEdit", true);
        return "suppliers/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("supplier") SupplierDto.Request request,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("supplierId", id);
            return "suppliers/form";
        }
        supplierService.update(id, request);
        redirectAttributes.addFlashAttribute("success", "Supplier updated successfully.");
        return "redirect:/suppliers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        supplierService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Supplier deleted.");
        return "redirect:/suppliers";
    }
}
