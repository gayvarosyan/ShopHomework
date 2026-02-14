package com.example.shophomework.controller;

import com.example.shophomework.dto.CommentDTO;
import com.example.shophomework.dto.ProductDTO;
import com.example.shophomework.service.CategoryService;
import com.example.shophomework.service.CommentService;
import com.example.shophomework.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final CategoryService categoryService;
    private final ProductService productService;
    private final CommentService commentService;
    private final com.example.shophomework.service.UserService userService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "index";
    }

    @GetMapping("/category/{id}")
    public String categoryProducts(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.getCategoryById(id));
        model.addAttribute("products", productService.getProductsByCategory(id));
        model.addAttribute("uploadDir", uploadDir.replace(File.separator, "/"));
        return "category-products";
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model, Authentication authentication) {
        ProductDTO product = productService.getProductById(id);
        model.addAttribute("product", product);
        model.addAttribute("comments", commentService.getCommentsByProduct(id));
        model.addAttribute("comment", new CommentDTO());
        model.addAttribute("isAuthenticated", authentication != null);
        
        if (product.getPicName() != null && !product.getPicName().isEmpty()) {
            String imagePath = "/" + uploadDir.replace(File.separator, "/") + "/" + product.getPicName();
            model.addAttribute("imagePath", imagePath);
        }
        
        return "product-detail";
    }

    @PostMapping("/product/{id}/comment")
    public String addComment(@PathVariable Long id,
                            @Valid @ModelAttribute("comment") CommentDTO commentDTO,
                            BindingResult bindingResult,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        if (authentication == null) {
            redirectAttributes.addFlashAttribute("error", "You must be logged in to add a comment");
            return "redirect:/product/" + id;
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Validation failed");
            return "redirect:/product/" + id;
        }

        try {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            com.example.shophomework.entity.User user = userService.findByEmail(userDetails.getUsername());
            commentDTO.setProductId(id);
            commentService.createComment(commentDTO, user.getId());
            redirectAttributes.addFlashAttribute("success", "Comment added successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/product/" + id;
    }
}

